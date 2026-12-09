package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;

/**
 * End-to-end tests for Batch AER-2 Ally cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerAlliesTest {

    private static CardView spawnVampireMatching(
            CardTestHarness t, String clan, String disc, String path, PlayerView owner) {
        Card card = t.env().cards().all().stream()
                .filter(c -> c.isVampire()
                        && (clan == null || clan.equalsIgnoreCase(c.get(Card.CLAN)))
                        && (disc == null || c.get(disc.toLowerCase()) != null || c.get(disc.toUpperCase()) != null)
                        && (path == null || path.equalsIgnoreCase(c.get(Card.PATH))))
                .findFirst()
                .orElseThrow();
        return t.spawnVampire(owner, card.id(), 6);
    }

    private static CardView spawnReadyAlly(
            CardTestHarness t, String cardId, int life, int strength, int bleed, PlayerView owner) {
        CardView ally = t.spawnAlly(owner, cardId, life);
        ally.set(Attributes.STRENGTH, strength);
        ally.set(Attributes.BLEED_AMOUNT, bleed);
        return ally;
    }

    @Test
    void politicalAllyHasThreeBleedAndCostsTwoPool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ventrue = spawnVampireMatching(t, "Ventrue", null, null, t.alice());
        CardView politicalAlly = t.spawnHandCard(t.alice(), "101411");

        t.playAction(t.alice(), "101411", ventrue, politicalAlly)
                .resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(18);
        assertThat(politicalAlly.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(politicalAlly.optionalInteger(Attributes.BLEED_AMOUNT, 0)).isEqualTo(3);
    }

    @Test
    void doubleDeuceHasStealthAndHealsInUnlockWhenDamaged() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView doubleDeuce = spawnReadyAlly(t, "102220", 2, 1, 1, t.alice());
        doubleDeuce.set(Attributes.STEALTH, 1);

        ActionView action = t.declareBleed(t.alice(), doubleDeuce);
        assertThat(action.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(19);

        // Unlock phase heal trigger: 2 life -> 3 life (max)
        t.pushAndHandle(Events.switchPhase(Phase.UNLOCK));
        assertThat(doubleDeuce.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void fortySeventhStreetRoyalsBurnsToReduceBleedByThree() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = spawnVampireMatching(t, null, null, null, t.alice());
        bleeder.set(Attributes.BLEED_AMOUNT, 4);
        CardView royals = spawnReadyAlly(t, "102217", 2, 1, 0, t.bob());

        t.declareBleed(t.alice(), bleeder);
        // Alice passes impulse so Bob has impulse to react, then Bob burns 47th Street Royals (-3 bleed)
        t.passActionImpulse(t.alice())
                .playAction(t.bob(), "102217:reduce_bleed", t.bob(), royals);

        assertThat(royals.region()).isEqualTo(Region.ASH_HEAP);

        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(19);
    }

    @Test
    void cityStarTaxiGrantsRavnosStealthAndCombatManeuverAndOneRStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnos = spawnVampireMatching(t, "Ravnos", null, null, t.alice());
        CardView taxi = spawnReadyAlly(t, "102234", 2, 0, 0, t.alice());
        CardView defender = spawnVampireMatching(t, null, null, null, t.bob());

        // 1. Lock City Star Taxi to give Ravnos +1 stealth on bleed when blocked
        ActionView action = t.declareBleed(t.alice(), ravnos);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), defender);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "102234:stealth", ravnos, taxi);

        assertThat(taxi.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // 2. City Star Taxi in combat has 1 optional maneuver and 1R strike
        taxi.set(Attributes.LOCKED, false);
        CombatView combat = t.startStandaloneCombat(taxi, defender);
        combat.setImpulsePlayer(t.alice().id());

        t.passCombatStep(); // BEFORE_RANGE -> DETERMINE_RANGE
        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(taxi.id())).isNotEmpty();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "102234:combat")
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION

        assertThat(defender.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void vagabondMysticCannotBlockVampiresAndLocksToHealDamagedAlly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vampire = spawnVampireMatching(t, null, null, null, t.alice());
        CardView mystic = spawnReadyAlly(t, "102087", 2, 0, 0, t.bob());
        CardView damagedRoyals = spawnReadyAlly(t, "102217", 1, 1, 0, t.bob());

        // Vagabond Mystic cannot block a vampire's bleed
        t.declareBleed(t.alice(), vampire);
        t.passActionImpulse(t.alice());

        assertThatThrownBy(() -> t.declareBlock(t.bob(), mystic))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.resolveCurrentActionUnblocked();

        // Lock Vagabond Mystic to heal damaged ally (+1 life)
        t.playAction(t.bob(), "102087:heal_ally", t.bob(), mystic, Arg.of(Attributes.TARGET_MINION, damagedRoyals));

        assertThat(mystic.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(damagedRoyals.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }

    @Test
    void heartrenderRemovesItselfToBurnNonWraithNonZombieAllyOrRetainer() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView heartrender = spawnReadyAlly(t, "102327", 1, 1, 1, t.alice());
        CardView bobMortal = spawnReadyAlly(t, "101411", 1, 0, 3, t.bob());
        CardView bobZombie = spawnReadyAlly(t, "102293", 1, 1, 1, t.bob());

        t.chooseAction(t.alice(), "102327:burn_ally_or_retainer", heartrender, heartrender);

        // Zombie cannot be targeted
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_CARD, bobZombie))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Mortal ally can be targeted; +1 stealth
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobMortal).passCancelWindow();

        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(heartrender.region()).isEqualTo(Region.REMOVED);
        assertThat(bobMortal.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void boneShamblerCannotHaveEquipmentOrRetainersAndGainsBleedBonuses() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hecata = spawnVampireMatching(t, "Hecata", null, null, t.alice());
        CardView shambler1 = spawnReadyAlly(t, "102293", 1, 1, 1, t.alice());
        shambler1.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
        CardView shambler2 = spawnReadyAlly(t, "102293", 1, 1, 1, t.alice());
        t.spawnHandCard(t.alice(), "101340");

        // Bone Shambler cannot employ Retainers
        assertThat(shambler1.usableGameActions()).noneMatch(a -> "101340".equals(a.id()));

        // Bone Shambler bleeds, locks another Bone Shambler (+1 bleed), and burns 1 Hecata blood (+1 bleed)
        ActionView action = t.declareBleed(t.alice(), shambler1);
        t.playAction(t.alice(), "102293:lock_shambler", shambler1, shambler1,
                Arg.of(Attributes.TARGET_MINION, shambler2))
                .playAction(t.alice(), "102293:burn_hecata_blood", shambler1, shambler1,
                        Arg.of(Attributes.TARGET_MINION, hecata));

        assertThat(shambler2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hecata.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(action.bleedAmount()).isEqualTo(3);

        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(17);
    }

    @Test
    void theVozhdOfSofiaBurnsAllyOrRetainerOnRecruitStrikesForThreeRAndDiscardsInUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = spawnVampireMatching(t, "Tzimisce", null, null, t.alice());
        CardView fodder = spawnReadyAlly(t, "101411", 1, 0, 3, t.alice());
        CardView sofia = t.spawnHandCard(t.alice(), "102267");
        CardView discardAlly = t.spawnHandCard(t.alice(), "101411");
        CardView defender = spawnVampireMatching(t, null, null, null, t.bob());

        // Recruit The Vozhd of Sofia and burn fodder ally
        t.playAction(t.alice(), "102267", tzimisce, sofia, Arg.of(Attributes.TARGET_CARD, fodder))
                .resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(17);
        assertThat(fodder.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sofia.region()).isEqualTo(Region.UNCONTROLLED);

        // Move Sofia to READY with 2 life remaining and test Unlock discard for +2 life
        sofia.moveTo(Region.READY);
        sofia.set(Attributes.LIFE, 2);
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        t.playAction(t.alice(), "102267:discard_for_life", t.alice(), sofia,
                Arg.of(Attributes.TARGET_CARD, discardAlly));

        assertThat(discardAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sofia.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Combat: Sofia has 3R special strike
        CombatView combat = t.startStandaloneCombat(sofia, defender);
        combat.setImpulsePlayer(t.alice().id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "102267:combat")
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .passCombatStep(); // DAMAGE_RESOLUTION

        assertThat(defender.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void theVozhdOfJuizDeForaBurnsOnRecruitPlaysBasicAniUsingLifeAndStealsBloodOncePerUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tzimisce = spawnVampireMatching(t, "Tzimisce", null, null, t.alice());
        CardView fodder = spawnReadyAlly(t, "101411", 1, 0, 3, t.alice());
        CardView vozhd = t.spawnHandCard(t.alice(), "102364");
        CardView ravenSpy = t.spawnHandCard(t.alice(), "101550");
        CardView govern = t.spawnHandCard(t.alice(), "100856");

        // Recruit Vozhd of Juiz de Fora and burn fodder ally
        t.playAction(t.alice(), "102364", tzimisce, vozhd, Arg.of(Attributes.TARGET_CARD, fodder))
                .resolveCurrentActionUnblocked();

        assertThat(t.alice().pool()).isEqualTo(17);
        assertThat(fodder.region()).isEqualTo(Region.ASH_HEAP);

        // Move Vozhd to READY (5 life) and verify play-as-vampire rules
        vozhd.moveTo(Region.READY);
        vozhd.set(Attributes.LOCKED, false);
        t.game().reconcile();

        // Not a vampire outside card play
        assertThat(CardRequirements.isVampire().test(t.game(), vozhd)).isFalse();
        // Can play basic [ani] Raven Spy, cannot play superior [ANI] Raven Spy or [dom] Govern the Unaligned
        var usableRavenSpyActions = t.usableActions(ravenSpy, vozhd);
        assertThat(usableRavenSpyActions).hasSize(1);
        assertThat(t.usableActions(govern, vozhd)).isEmpty();

        // Play Raven Spy (costs 1 blood -> paid from Vozhd's life: 5 -> 4)
        t.playAction(t.alice(), usableRavenSpyActions.getFirst().id(), vozhd, ravenSpy)
                .resolveCurrentActionUnblocked();

        assertThat(ravenSpy.isInPlay()).isTrue();
        assertThat(vozhd.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Damage Vozhd further to 2 life and move Tzimisce to TORPOR; test Unlock blood steal once
        vozhd.set(Attributes.LIFE, 2);
        tzimisce.moveTo(Region.TORPOR);
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        assertThat(t.alice().usableGameActions())
                .extracting(d -> d.id())
                .contains("102364:steal_blood");

        t.playAction(t.alice(), "102364:steal_blood", t.alice(), vozhd,
                Arg.of(Attributes.TARGET_MINION, tzimisce),
                Arg.of(Attributes.AMOUNT, "2"));

        assertThat(vozhd.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(tzimisce.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Cannot steal blood a second time during the same Unlock phase even though life (4) < 5
        assertThat(t.alice().usableGameActions())
                .extracting(d -> d.id())
                .doesNotContain("102364:steal_blood");
    }
}
