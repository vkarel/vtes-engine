package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Tests for Batch V5-2A: remaining 14 active Group 6 V5 vampires
 * (201787, 201788, 201789, 201793, 201795, 201797, 201801, 201802,
 * 201803, 201808, 201809, 201818, 201819, 201823).
 */
class V5Group6VampiresBatchTest {

    @Test
    void addisonPaynePlaysPrinceCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView addison = t.spawnVampire(t.alice(), "201787", 8);

        assertThat(CardRequirements.hasTitle(Title.PRIMOGEN).test(t.game(), addison)).isTrue();
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), addison)).isTrue();
        assertThat(CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(t.game(), addison)).isTrue();

        addison.set(Attributes.CONTESTED, true);
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), addison)).isFalse();
    }

    @Test
    void aislingSturbridgePostActionUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aisling = t.spawnVampire(t.alice(), "201788", 7);
        CardView thaCard1 = t.spawnHandCard(t.alice(), "101223"); // Mirror Walk [tha]
        CardView thaCard2 = t.spawnHandCard(t.alice(), "101386"); // Perfect Clarity [tha]

        t.declareBleed(t.alice(), aisling);
        t.advanceActionTo(ActionState.POST_ACTION);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        var unlockEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201788:unlock".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.chooseAction(t.alice(), unlockEntry.definition().id(), t.alice(),
                t.game().getView(unlockEntry.providerId()))
                .provideArg(t.alice(), Attributes.TARGET_CARD, thaCard1);

        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(thaCard1.region()).isEqualTo(Region.ASH_HEAP);

        // Pass remaining POST_ACTION impulse to close first bleed; once per turn prevents second use
        t.passActionImpulse(t.alice()).declareBleed(t.alice(), aisling);
        t.passAllActionImpulse();

        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.POST_ACTION);
        assertThat(thaCard2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void arieteEnterCombatNonSabbat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ariete = t.spawnVampire(t.alice(), "201789", 8);
        CardView nonSabbatTarget = t.spawnVampire(t.bob(), "201795", 7); // Durok (Anarch)
        CardView sabbatTarget = t.spawnVampire(t.bob(), "201808", 7); // Maria Quitéria (Sabbat)

        t.chooseAction(t.alice(), "201789:enter_combat", ariete);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201789:enter_combat").orElseThrow()
                .arguments().getFirst();
        assertThat(arg.validate(pending, nonSabbatTarget.id().toString())).isTrue();
        assertThat(arg.validate(pending, sabbatTarget.id().toString())).isFalse();

        t.provideArg(t.alice(), Attributes.TARGET_MINION, nonSabbatTarget).passCancelWindow();
        assertThat(t.currentAction().targetMinionId()).contains(nonSabbatTarget.id());
    }

    @Test
    void carterVanderweydenReferendumBonusVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView carter = t.spawnVampire(t.alice(), "201793", 7); // Primogen (1 base vote)
        t.spawnVampire(t.alice(), "201787", 8); // Addison Payne (Primogen)
        t.spawnVampire(t.alice(), "201788", 7); // Aisling Sturbridge (Primogen)
        CardView otherCaller = t.spawnVampire(t.alice(), "201801", 5); // Julia Sowinski (Primogen)

        ReferendumView carterCalls = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(carter.id())
                .build();
        assertThat(carterCalls.totalVotesForMinion(carter)).isEqualTo(4);

        ReferendumView juliaCalls = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(otherCaller.id())
                .build();
        assertThat(juliaCalls.totalVotesForMinion(carter)).isEqualTo(1);
    }

    @Test
    void durokInterceptDirectedAtOwnCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), "201801", 5);
        CardView durok = t.spawnVampire(t.bob(), "201795", 7);
        CardView bobsMinion = t.spawnVampire(t.bob(), "201803", 5);

        ActionView directedAtBobMinion = ActionView.builder(t.game())
                .actionDefinitionId("201789:enter_combat")
                .actingMinionId(actor.id())
                .actingPlayerId(t.alice().id())
                .build();
        directedAtBobMinion.set(Attributes.DIRECTED, true);
        directedAtBobMinion.set(Attributes.TARGET_MINION, bobsMinion.id());
        directedAtBobMinion.set(Attributes.BLOCKING_MINION, durok.id());
        assertThat(directedAtBobMinion.intercept()).isEqualTo(1);

        ActionView bleedAtBob = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(actor.id())
                .actingPlayerId(t.alice().id())
                .build();
        bleedAtBob.set(Attributes.DIRECTED, true);
        bleedAtBob.set(Attributes.TARGET_PLAYER, t.bob().id());
        bleedAtBob.set(Attributes.BLOCKING_MINION, durok.id());
        assertThat(bleedAtBob.intercept()).isEqualTo(0);
    }

    @Test
    void elieSansaricqInflictsDamageAddsCorruptionCounter() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elie = t.spawnVampire(t.alice(), "201797", 7);
        CardView victim = t.spawnVampire(t.bob(), "201803", 5);

        CombatView combat = CombatView.builder(t.game())
                .actingMinionId(elie.id())
                .defendingMinionId(victim.id())
                .range(CombatRange.CLOSE)
                .step(CombatStep.RESOLVE_STRIKES)
                .build();

        combat.recordDamageInflicted(victim.id(), 1);
        assertThat(StandardGameActions.corruptionCounters(victim, t.alice().id())).isEqualTo(1);

        combat.recordDamageInflicted(victim.id(), 2);
        assertThat(StandardGameActions.corruptionCounters(victim, t.alice().id())).isEqualTo(1);
    }

    @Test
    void juliaSowinskiSuccessfulBleedGrantsBonusTransfer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView julia = t.spawnVampire(t.alice(), "201801", 5);

        t.declareBleed(t.alice(), julia);
        t.passAllActionImpulse();

        assertThat(t.alice().optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0)).isEqualTo(1);

        t.pushAndHandle(Events.switchPhase(Phase.INFLUENCE));
        // Round 1 first player gets 1 base transfer + 1 from Julia = 2
        assertThat(t.alice().optionalInteger(Attributes.TRANSFERS, 0)).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0)).isEqualTo(0);
    }

    @Test
    void kaiserReducesBleedOncePerAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), "201801", 5);
        t.spawnVampire(t.bob(), "201802", 8); // Kaiser
        CardView disc1 = t.spawnHandCard(t.bob(), "101223");
        CardView disc2 = t.spawnHandCard(t.bob(), "101386");

        ActionView action = t.declareBleed(t.alice(), bleeder);
        action.set(Attributes.BLEED_AMOUNT, 2); // base 1 + 2 = 3
        t.passActionImpulse(t.alice()); // hand impulse to Bob so Bob can reduce the bleed

        var reduceEntry = t.bob().gameActionEntries().stream()
                .filter(e -> "201802:reduce_bleed".equals(e.definition().id()))
                .findFirst().orElseThrow();
        var provider = t.game().getView(reduceEntry.providerId());
        assertThat(reduceEntry.definition().isUsable(t.game(), provider, t.bob())).isTrue();

        t.chooseAction(t.bob(), reduceEntry.definition().id(), t.bob(), provider)
                .provideArg(t.bob(), Attributes.TARGET_CARD, disc1);

        assertThat(action.bleedAmount()).isEqualTo(2);
        assertThat(disc1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(reduceEntry.definition().isUsable(t.game(), provider, t.bob())).isFalse();
        assertThat(disc2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void kaliReducesLocationOrEquipmentPoolCost() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), "201803", 5); // Kali
        CardView locationInHand = t.spawnHandCard(t.alice(), "100632"); // Elysium: Versailles (pool cost 2)
        CardView discardFodder1 = t.spawnHandCard(t.alice(), "101223");
        CardView discardFodder2 = t.spawnHandCard(t.alice(), "101386");

        t.enterMasterPhase(t.alice(), 1)
                .chooseAction(t.alice(), locationInHand.card().gameActionIds().getFirst(), t.alice(), locationInHand);
        // Pass CANCEL_WINDOW only (stopping in PAY_COST to use Kali's cost-reduction ability)
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID prio = t.game().view().priorityPlayerId().orElseThrow();
            t.pushAndHandle(Events.passCancelPriority(prio));
        }

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        var payBefore = CardCostCalculator.findActivePayCostView(t.game()).orElseThrow();
        assertThat(payBefore.optionalInteger(Attributes.POOL_COST_REMAINING, 0)).isEqualTo(2);

        var kaliEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201803:reduce_cost".equals(e.definition().id()))
                .findFirst().orElseThrow();
        var provider = t.game().getView(kaliEntry.providerId());
        assertThat(kaliEntry.definition().isUsable(t.game(), provider, t.alice())).isTrue();

        t.chooseAction(t.alice(), kaliEntry.definition().id(), t.alice(), provider);

        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(locationInHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(kaliEntry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
        long ashCount = Stream.of(discardFodder1, discardFodder2)
                .filter(c -> c.region() == Region.ASH_HEAP)
                .count();
        assertThat(ashCount).isEqualTo(1);
    }

    @Test
    void mariaQuiteriaLimitedAdditionalStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView maria = t.spawnVampire(t.alice(), "201808", 7);
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);

        CombatView combat = t.startStandaloneCombat(maria, opp);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        var mariaDef = t.game().gameActionDefinitions().findById("201808:additional_strike").orElseThrow();

        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse(); // BEFORE_RANGE
        combat.setStep(CombatStep.BEFORE_STRIKES);
        t.game().view().setWindow(GameWindow.COMBAT_BEFORE_STRIKES);
        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse();

        combat.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
        assertThat(mariaDef.isUsable(t.game(), maria)).isTrue();

        t.playAction(t.alice(), "201808:additional_strike", maria, maria);
        assertThat(combat.additionalStrikes(maria.id())).isEqualTo(1);
        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse();
    }

    @Test
    void melCannotBlockCityTitledVampires() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), "201814", 6); // Rey, Prince
        CardView archbishop = t.spawnVampire(t.alice(), "201807", 7); // Marcela, Archbishop
        CardView primogen = t.spawnVampire(t.alice(), "201801", 5); // Julia, Primogen
        CardView untitled = t.spawnVampire(t.alice(), "201795", 7); // Durok, untitled
        CardView mel = t.spawnVampire(t.bob(), "201809", 7); // Mel

        for (CardView forbiddenActor : new CardView[] { prince, archbishop }) {
            ActionView act = ActionView.builder(t.game())
                    .actionDefinitionId(StandardGameActions.BLEED)
                    .actingMinionId(forbiddenActor.id())
                    .actingPlayerId(t.alice().id())
                    .build();
            act.set(Attributes.TARGET_PLAYER, t.bob().id());
            assertThat(act.isBlockingForbidden(mel)).isTrue();
        }
        for (CardView allowedActor : new CardView[] { primogen, untitled }) {
            ActionView act = ActionView.builder(t.game())
                    .actionDefinitionId(StandardGameActions.BLEED)
                    .actingMinionId(allowedActor.id())
                    .actingPlayerId(t.alice().id())
                    .build();
            act.set(Attributes.TARGET_PLAYER, t.bob().id());
            assertThat(act.isBlockingForbidden(mel)).isFalse();
        }
    }

    @Test
    void tharmasBloodManeuver() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tharmas = t.spawnVampire(t.alice(), "201818", 6);
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);

        CombatView combat = t.startCombatAtStep(tharmas, opp, CombatStep.DETERMINE_RANGE, t.alice());
        var tharmasGrant = combat.availableManeuverGrants(tharmas.id()).stream()
                .filter(g -> "201818:maneuver".equals(g.grant().grantId()))
                .findFirst().orElseThrow();

        int bloodBefore = tharmas.blood();
        combat.declareManeuver(t.alice().id(), tharmasGrant.sourceId(), "201818:maneuver", CombatRange.LONG);
        assertThat(tharmas.blood()).isEqualTo(bloodBefore - 1);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.availableManeuverGrants(tharmas.id()))
                .noneMatch(g -> "201818:maneuver".equals(g.grant().grantId()));
    }

    @Test
    void thomasArturoLocksTitledVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView thomas = t.spawnVampire(t.alice(), "201819", 6);
        CardView ownTitled = t.spawnVampire(t.alice(), "201801", 5);
        CardView oppUntitled = t.spawnVampire(t.bob(), "201803", 5);
        CardView oppTitled = t.spawnVampire(t.bob(), "201809", 7);

        t.chooseAction(t.alice(), "201819:lock_titled", thomas);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201819:lock_titled").orElseThrow()
                .arguments().getFirst();
        assertThat(arg.validate(pending, ownTitled.id().toString())).isFalse();
        assertThat(arg.validate(pending, oppUntitled.id().toString())).isFalse();
        assertThat(arg.validate(pending, oppTitled.id().toString())).isTrue();

        t.provideArg(t.alice(), Attributes.TARGET_MINION, oppTitled).passCancelWindow();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        assertThat(thomas.blood()).isEqualTo(5);
        assertThat(oppTitled.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void vritraStealsLocationWhenOpponentHasMore() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vritra = t.spawnVampire(t.alice(), "201823", 7);
        CardView bobLoc1 = t.spawnInPlayCard(t.bob(), "102149"); // Warsaw Station
        CardView aliceLoc = t.spawnInPlayCard(t.alice(), "100632"); // Elysium: Palace of Versailles

        var stealDef = t.game().gameActionDefinitions().findById("201823:steal_location").orElseThrow();
        assertThat(stealDef.isUsable(t.game(), vritra)).isFalse();
        assertThat(aliceLoc.controllerId()).isEqualTo(t.alice().id());

        CardView bobLoc2 = t.spawnInPlayCard(t.bob(), "100035"); // Al's Army Apparatus
        assertThat(stealDef.isUsable(t.game(), vritra)).isTrue();

        t.playAction(t.alice(), "201823:steal_location", vritra, null, Arg.of(Attributes.TARGET_CARD, bobLoc1))
                .passAllActionImpulse();

        assertThat(vritra.blood()).isEqualTo(6);
        assertThat(bobLoc1.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobLoc2.controllerId()).isEqualTo(t.bob().id());
    }
}
