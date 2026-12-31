package net.vekn.vtes.cards;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration and rules tests covering Imbued ally classification across all regions,
 * zero-life incapacitation, non-rescuability via standard rescue actions, and unlock-phase
 * conviction recovery back to the ready region with full life.
 */
class ImbuedRulesTest {

    private static final String IMB_INEZ = "200632";        // Inez (cap/life 3, inn)
    private static final String IMB_JENNIE = "200689";      // Jennie (cap/life 5, inn jud viz)
    private static final String VAMP_CAP_4 = "201047";      // Nepata (cap 4)
    private static final String CARD_CONV_REACT = "101557"; // React with Conviction
    private static final String CARD_CONV_SECOND = "101705";// Second Sight
    private static final String CARD_POWER_INSPIRE = "100991";

    @Test
    void imbuedIsConsideredAllyInEveryRegionAndNotMonster() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView imbued = t.spawnAlly(t.alice(), IMB_JENNIE, 5);

        for (Region region : new Region[]{
                Region.READY,
                Region.INCAPACITATED,
                Region.UNCONTROLLED,
                Region.CRYPT,
                Region.ASH_HEAP,
                Region.REMOVED,
                Region.CONTESTED
        }) {
            imbued.moveTo(region);
            assertThat(CardRequirements.isAlly().test(t.game(), imbued))
                    .as("Imbued should be considered an ally in region %s", region)
                    .isTrue();
            assertThat(CardRequirements.isImbued().test(t.game(), imbued))
                    .as("Imbued should still satisfy isImbued() in region %s", region)
                    .isTrue();
            assertThat(CardRequirements.isMonster().test(t.game(), imbued))
                    .as("Imbued should never be considered a monster in region %s", region)
                    .isFalse();
        }

        // Static Card.LIFE is derived from capacity for Imbued
        assertThat(imbued.optionalCard().map(c -> c.get(Card.LIFE)).orElse(null)).isEqualTo("5");
    }

    @Test
    void influenceOutInitializesImbuedLifeAndClearsBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennieUnctrl = t.spawnUncontrolled(t.alice(), IMB_JENNIE, 5);
        t.enterPhase(t.alice(), Phase.INFLUENCE);

        t.playAction(t.alice(), StandardGameActions.INFLUENCE_OUT, jennieUnctrl, jennieUnctrl);

        assertThat(jennieUnctrl.region()).isEqualTo(Region.READY);
        assertThat(jennieUnctrl.optionalInteger(Attributes.BLOOD, -1)).isZero();
        assertThat(jennieUnctrl.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        assertThat(jennieUnctrl.optionalInteger(Attributes.STARTING_LIFE, 0)).isEqualTo(5);
    }

    @Test
    void zeroLifeMovesImbuedToIncapacitatedLockedPreservingAttachments() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 5);
        CardView inspire = t.attachInPlayCard(t.alice(), jennie, CARD_POWER_INSPIRE);
        CardView conv = t.attachInPlayCard(t.alice(), jennie, CARD_CONV_REACT);
        StandardGameActions.addConviction(jennie, 2);

        // Even if a caller queues Region.ASH_HEAP with RegionChangeCause.ZERO_LIFE,
        // the engine redirects genuine Imbued to Region.INCAPACITATED (locked, attachments kept).
        jennie.set(Attributes.LIFE, 0);
        t.game().queue().push(Events.changeMinionRegion(
                jennie.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        while (!t.game().queue().isEmpty()) {
            t.game().handleEvent();
        }

        assertThat(jennie.region()).isEqualTo(Region.INCAPACITATED);
        assertThat(jennie.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(inspire.region()).isEqualTo(Region.IN_PLAY);
        assertThat(inspire.attachedToId()).contains(jennie.id());
        assertThat(conv.region()).isEqualTo(Region.IN_PLAY);
        assertThat(StandardGameActions.convictionCount(jennie)).isEqualTo(3);

        // Converted Zombie Ally (Pressing Flesh) still burns to ASH_HEAP on zero life
        CardView zombieImbued = t.spawnAlly(t.bob(), IMB_INEZ, 3);
        zombieImbued.set(Attributes.IMBUED_CONVERTED_TO_ALLY, true);
        zombieImbued.set(Attributes.LIFE, 0);
        t.game().queue().push(Events.changeMinionRegion(
                zombieImbued.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        while (!t.game().queue().isEmpty()) {
            t.game().handleEvent();
        }

        assertThat(zombieImbued.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void incapacitatedImbuedCannotBeRescuedByStandardRescueActions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_CAP_4, 4);
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 0);
        jennie.moveTo(Region.INCAPACITATED);
        jennie.set(Attributes.LOCKED, true);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Vampire cannot use standard RESCUE when only an Imbued is incapacitated (no vampire in torpor)
        assertThat(t.usableActionIds(vamp)).doesNotContain(StandardGameActions.RESCUE);
        // Incapacitated Imbued cannot use RESCUE_SELF or standard minion actions
        assertThat(t.usableActionIds(jennie)).doesNotContain(
                StandardGameActions.RESCUE_SELF,
                StandardGameActions.RESCUE,
                StandardGameActions.BLEED);

        // Even if another vampire IS in torpor, RESCUE candidates only include torpor vampires, never incapacitated Imbued
        CardView torporVamp = t.spawnVampire(t.bob(), VAMP_CAP_4, 2);
        torporVamp.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(t.usableActionIds(vamp)).contains(StandardGameActions.RESCUE);
        t.chooseAction(t.alice(), StandardGameActions.RESCUE, vamp, vamp);
        ClientGameUpdate rescueUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(rescueUpdate.prompts()).isNotNull();
        assertThat(rescueUpdate.prompts().argumentPrompt()).isNotNull();
        ArgumentPromptSpec.EntityChoiceSpec rescueSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) rescueUpdate.prompts().argumentPrompt().spec();
        assertThat(rescueSpec.candidateIds())
                .contains(torporVamp.id())
                .doesNotContain(jennie.id());
    }

    @Test
    void unlockPhaseBurnThreeConvictionsRecoversIncapacitatedImbuedWithFullLife() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jennie = t.spawnAlly(t.alice(), IMB_JENNIE, 0);
        jennie.set(Attributes.STARTING_LIFE, 5);
        jennie.moveTo(Region.INCAPACITATED);
        jennie.set(Attributes.LOCKED, true);
        // 2 conviction counters + 2 attached Conviction cards = 4 total conviction
        StandardGameActions.addConviction(jennie, 2);
        CardView conv1 = t.attachInPlayCard(t.alice(), jennie, CARD_CONV_REACT);
        CardView conv2 = t.attachInPlayCard(t.alice(), jennie, CARD_CONV_SECOND);
        t.game().reconcile();

        // Not usable during Minion phase
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActionIds(jennie))
                .doesNotContain(StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);

        // Not usable during opponent's Unlock phase
        t.enterPhase(t.bob(), Phase.UNLOCK);
        assertThat(t.usableActionIds(jennie))
                .doesNotContain(StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);

        // Usable during controller's Unlock phase and exposed in ClientStateSerializer
        t.enterPhase(t.alice(), Phase.UNLOCK);
        assertThat(t.usableActionIds(jennie))
                .contains(StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);

        ClientGameUpdate snapshot = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientEntity clientJennie = snapshot.entities().stream()
                .filter(e -> jennie.id().equals(e.id()))
                .findFirst()
                .orElseThrow();
        assertThat(clientJennie.usableGameActions())
                .anyMatch(a -> StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED.equals(a.actionId()));

        // Execute recovery: burns 3 convictions (2 counters + 1 attached Conviction card),
        // returns to READY with full starting life (5), remaining 1 conviction intact
        t.playAction(t.alice(), StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED, jennie, jennie);

        assertThat(jennie.region()).isEqualTo(Region.READY);
        assertThat(jennie.optionalInteger(Attributes.LIFE, 0)).isEqualTo(5);
        assertThat(StandardGameActions.convictionCount(jennie)).isEqualTo(1);
        assertThat(conv1.region() == Region.ASH_HEAP || conv2.region() == Region.ASH_HEAP).isTrue();
        assertThat(t.usableActionIds(jennie))
                .doesNotContain(StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);
    }

    @Test
    void unlockPhaseRecoveryUnavailableWithFewerThanThreeConvictions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView inez = t.spawnAlly(t.alice(), IMB_INEZ, 0);
        inez.moveTo(Region.INCAPACITATED);
        inez.set(Attributes.LOCKED, true);
        StandardGameActions.addConviction(inez, 2);
        t.game().reconcile();

        t.enterPhase(t.alice(), Phase.UNLOCK);
        assertThat(t.usableActionIds(inez))
                .doesNotContain(StandardGameActions.IMBUED_RECOVER_FROM_INCAPACITATED);
    }
}
