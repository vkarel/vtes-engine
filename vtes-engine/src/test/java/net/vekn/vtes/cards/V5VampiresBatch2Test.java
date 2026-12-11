package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for 5th Edition Vampires Batch 2 (final 7 V5 vampires):
 * Dominica ({@code 201671}), Elen Kamjian ({@code 201585}),
 * Eulogio Sánchez de los Reyes ({@code 201750}), Ilonka ({@code 201673}),
 * Marialena ({@code 201677}), Phaibun ({@code 201681}),
 * and Sakura, The Merciless ({@code 201771}).
 */
class V5VampiresBatch2Test {

    private static final String DOMINICA = "201671";
    private static final String ELEN_KAMJIAN = "201585";
    private static final String EULOGIO = "201750";
    private static final String ILONKA = "201673";
    private static final String MARIALENA = "201677";
    private static final String PHAIBUN = "201681";
    private static final String SAKURA = "201771";
    private static final String MARTINA = "201601";

    @Test
    void dominicaSearchesLibraryForMasterArchetypeAndMovesItToHandAtPlusOneStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView dominica = t.spawnVampire(t.alice(), DOMINICA, 3);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), "101791");
        }
        CardView nonArchetype = t.spawnLibraryCard(t.alice(), "101791"); // Skin of Rock (Combat)

        t.enterMinionPhase(t.alice());
        assertThat(t.game().gameActionDefinitions().byId("201671:search_archetype")
                .isUsable(t.game(), dominica, dominica)).isFalse();

        CardView perfectionist = t.spawnLibraryCard(t.alice(), "101388"); // Master: Archetype
        assertThat(t.game().gameActionDefinitions().byId("201671:search_archetype")
                .isUsable(t.game(), dominica, dominica)).isTrue();

        t.playAction(t.alice(), "201671:search_archetype", dominica, dominica,
                Arg.of(Attributes.TARGET_CARD, perfectionist));
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(perfectionist.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand()).contains(perfectionist);
        assertThat(nonArchetype.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void elenKamjianMustBleedAtPlusOneWhenControllerHasLockedMinionUnlessHuntingOrAlreadyBled() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView elen = t.spawnVampire(t.alice(), ELEN_KAMJIAN, 4);
        CardView ally = t.spawnVampire(t.alice(), MARTINA, 6);

        t.enterMinionPhase(t.alice());
        // No locked minion -> mandatory bleed is NOT active, Elen can hunt or bleed normally
        assertThat(t.game().gameActionDefinitions().byId("201585:mandatory_bleed")
                .isUsable(t.game(), elen, elen)).isFalse();

        // Lock another controlled minion -> Elen MUST perform her mandatory +1 bleed
        ally.set(Attributes.LOCKED, true);
        assertThat(t.game().gameActionDefinitions().byId("201585:mandatory_bleed")
                .isMandatory(t.game(), elen, elen)).isTrue();
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.HUNT, elen, elen))
                .isInstanceOf(EngineInvalidArgumentException.class);

        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "201585:mandatory_bleed", elen, elen);
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Once unlocked after performing her mandatory bleed, she is free to take any non-bleed action [LSJ 20090226]
        elen.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), StandardGameActions.HUNT, elen, elen);
        t.resolveCurrentActionUnblocked();

        // Next turn: if Elen has 0 blood, she must hunt instead of mandatory bleed
        t.enterUnlockPhase(t.alice());
        t.enterMinionPhase(t.alice());
        ally.set(Attributes.LOCKED, true);
        elen.set(Attributes.BLOOD, 0);
        assertThat(t.game().gameActionDefinitions().byId("201585:mandatory_bleed")
                .isUsable(t.game(), elen, elen)).isFalse();
        t.playAction(t.alice(), StandardGameActions.HUNT, elen, elen);
        t.resolveCurrentActionUnblocked();

        // Next turn: if Elen already bled when no minion was locked, then another minion locks, she is stuck [ANK 20211009-2]
        t.enterUnlockPhase(t.alice());
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), elen);
        t.resolveCurrentActionUnblocked();
        elen.set(Attributes.LOCKED, false);
        ally.set(Attributes.LOCKED, true);
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.HUNT, elen, elen))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void eulogioReordersTopFiveLibraryCardsAndUnlocksForOneBloodAtPlusOneStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView eulogio = t.spawnVampire(t.alice(), EULOGIO, 8);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), "101791");
        }
        CardView c0 = t.spawnLibraryCard(t.alice(), "101791");
        CardView c1 = t.spawnLibraryCard(t.alice(), "101790");
        CardView c2 = t.spawnLibraryCard(t.alice(), "101905");
        CardView c3 = t.spawnLibraryCard(t.alice(), "100237");
        CardView c4 = t.spawnLibraryCard(t.alice(), "100290");
        CardView c5 = t.spawnLibraryCard(t.alice(), "100585"); // 6th card stays at index 5

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201750:reorder_library", eulogio, eulogio);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Eulogio paid 1 blood (8 -> 7), unlocked, and opened the top-5 reorder prompt
        assertThat(eulogio.blood()).isEqualTo(7);
        assertThat(eulogio.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentGameAction()).isPresent();

        String newOrder = c4.id() + "," + c2.id() + "," + c0.id() + "," + c3.id() + "," + c1.id();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, newOrder);

        List<CardView> lib = t.alice().library();
        assertThat(lib).containsExactly(c4, c2, c0, c3, c1, c5);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void ilonkaLooksAtHandAndDiscardsOneRandomCardOncePerTurnAfterSuccessfulBleed() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bleeder = t.spawnVampire(t.alice(), MARTINA, 6);
        CardView ilonka = t.spawnVampire(t.bob(), ILONKA, 7);
        CardView hand1 = t.spawnHandCard(t.alice(), "101791");
        CardView hand2 = t.spawnHandCard(t.alice(), "101790");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), bleeder);
        t.resolveCurrentActionUnblocked();

        // Ilonka follow-up prompt opened for Bob (victim)
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("201673:bleed_response");

        t.provideArg(t.bob(), Attributes.OPTION, "DISCARD");
        assertThat(t.alice().hand()).hasSize(1);
        assertThat(t.alice().ashHeap()).hasSize(1);
        assertThat(List.of(hand1, hand2)).containsAnyOf(t.alice().ashHeap().getFirst());
        assertThat(ilonka.isUsedThisTurn("201673:discard")).isTrue();

        // Once per turn: a second successful bleed this turn does NOT open Ilonka's prompt again
        CardView bleeder2 = t.spawnVampire(t.alice(), DOMINICA, 3);
        t.declareBleed(t.alice(), bleeder2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(t.alice().hand()).hasSize(1);
    }

    @Test
    void marialenaBurnsOneBloodBeforeBlockResolutionWhenBlocked() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView marialena = t.spawnVampire(t.alice(), MARIALENA, 5);
        CardView blocker = t.spawnVampire(t.bob(), MARTINA, 6);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), marialena);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), blocker);
        t.passAllActionImpulse();

        // Before combat starts, Marialena already burned 1 blood (5 -> 4)
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(marialena.blood()).isEqualTo(4);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void phaibunCanDiscardRandomCardOncePerCombatToStrikeDodge() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView phaibun = t.spawnVampire(t.alice(), PHAIBUN, 5);
        CardView bob = t.spawnVampire(t.bob(), "201772", 7); // Serhat Gunde (has innate optional press)
        bob.set(Attributes.STRENGTH, 3);
        t.spawnHandCard(t.alice(), "101791");
        t.spawnHandCard(t.alice(), "101790");

        CombatView combat = t.startCombatAtStep(phaibun, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playAction(t.alice(), "201681:dodge", phaibun, phaibun);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Phaibun dodged Bob's 3-damage strike (took 0 damage) and discarded 1 card
        assertThat(phaibun.blood()).isEqualTo(5);
        assertThat(t.alice().ashHeap()).hasSize(1);

        // Press to continue into Round 2 -> Phaibun's dodge is once per combat (no longer usable)
        t.pressFromEffect(t.bob(), "201772:combat", "201772:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        assertThat(t.game().gameActionDefinitions().byId("201681:dodge")
                .isUsable(t.game(), phaibun, phaibun)).isFalse();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void sakuraCanBurnOneBloodToUnlockAfterSuccessfulPathOfDeathAndTheSoulAction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView sakura = t.spawnVampire(t.alice(), SAKURA, 7);
        sakura.syncProvidedGameActions();
        CardView dance = t.spawnHandCard(t.alice(), "102314"); // Dance of the Dead (Path of Death and the Soul)

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102314", sakura, dance);
        t.advanceActionTo(ActionState.POST_ACTION);

        // POST_ACTION window opens so Alice can use Sakura's unlock ability
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(sakura.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "201771:unlock", t.alice(), sakura);
        t.passActionImpulse(t.alice());

        assertThat(sakura.blood()).isEqualTo(6);
        assertThat(sakura.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(dance.region()).isEqualTo(Region.IN_PLAY);
    }
}
