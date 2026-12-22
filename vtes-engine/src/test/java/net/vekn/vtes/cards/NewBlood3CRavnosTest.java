package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for New Blood III (Companion) — Ravnos (NB3C:PR) finish cards:
 * Kumpania (101068), Aranthebes, The Immortal (100079), Hide the Mind (100921),
 * Terror Frenzy (101960), and Black Market Cache (102351).
 */
class NewBlood3CRavnosTest {

    // Spider-Killer (Ravnos, Cap 10, aus cel ANI CHI FOR OBF)
    private static final String SPIDER_KILLER = "201309";
    // Matthias (Salubri, Cap 7, nec AUS FOR OBE)
    private static final String MATTHIAS = "200963";
    // Horatio (Tzimisce, Cap 2, vic)
    private static final String HORATIO = "200603";
    // Wendy Wade (Tzimisce, Cap 3, ani aus)
    private static final String WENDY = "201466";
    // Enhanced Senses ([aus] +1 intercept reaction)
    private static final String ENHANCED_SENSES = "100644";
    // Aid from Bats ([ani] 0-blood combat card)
    private static final String AID_FROM_BATS = "100029";
    // .44 Magnum (non-unique equipment)
    private static final String MAGNUM = "100001";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allNb3cRavnosCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101068", "100079", "100921", "101960", "102351")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void kumpaniaLocksForPlus1InterceptToCap5Ravnos() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spider = t.spawnVampire(t.alice(), SPIDER_KILLER, 10);
        CardView matthias = t.spawnVampire(t.bob(), MATTHIAS, 7);
        CardView kumpania = t.spawnHandCard(t.alice(), "101068");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), kumpania);
        assertThat(kumpania.region()).isEqualTo(Region.IN_PLAY);

        // Bob bleeds Alice at +1 stealth -> Alice's Spider-Killer blocks and locks Kumpania for +1 intercept
        t.enterMinionPhase(t.bob());
        matthias.set(Attributes.STEALTH, 1);
        t.chooseAction(t.bob(), StandardGameActions.BLEED, matthias);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        t.passActionImpulse(t.bob()); // -> SELECT_BLOCKERS (impulse -> Alice)
        bleed.declareBlock(t.alice().id(), spider.id());
        t.passActionImpulseTo(t.alice());
        assertThat(bleed.intercept()).isZero();
        assertThat(isUsable(t, "101068:intercept", spider, kumpania)).isTrue();
        t.playAction(t.alice(), "101068:intercept", spider, kumpania);
        assertThat(kumpania.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleed.intercept()).isEqualTo(1);
    }

    @Test
    void aranthebesReducesCap4BleedLocksForMinus1StealthAndShufflesIntoLibrary() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spider = t.spawnVampire(t.alice(), SPIDER_KILLER, 10);
        CardView horatio = t.spawnVampire(t.bob(), HORATIO, 2); // Cap 2 <= 4
        CardView matthias = t.spawnVampire(t.bob(), MATTHIAS, 7); // Cap 7 >= 5
        CardView aranthebes = t.spawnHandCard(t.alice(), "100079");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100079", spider, aranthebes);
        // 1 stealth from Aranthebes + 1 innate stealth from Spider-Killer = 2
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(aranthebes.region()).isEqualTo(Region.IN_PLAY);

        // 1. While unlocked, Bob's Cap <= 4 vampire (Horatio) gets -1 bleed against Alice (1 -> 0)
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), StandardGameActions.BLEED, horatio);
        ActionView horatioBleed = t.game().view().currentAction().orElseThrow();
        assertThat(horatioBleed.bleedAmount()).isZero();
        // 2. Lock Aranthebes to give predator's (Bob's) minion -1 stealth
        horatioBleed.set(Attributes.STEALTH, 2);
        assertThat(isUsable(t, "100079:stealth", t.alice(), aranthebes)).isTrue();
        t.playAction(t.alice(), "100079:stealth", t.alice(), aranthebes);
        assertThat(aranthebes.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(horatioBleed.stealth()).isEqualTo(1);
        // Now locked, bleed penalty no longer applies (0 -> 1)
        assertThat(horatioBleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 3. Cap >= 5 vampire (Matthias) shuffles Aranthebes into Alice's library as a directed action
        assertThat(isUsable(t, "100079:shuffle", horatio, aranthebes)).isFalse(); // Cap 2 < 5
        assertThat(isUsable(t, "100079:shuffle", matthias, aranthebes)).isTrue();
        t.playAction(t.bob(), "100079:shuffle", matthias, aranthebes);
        assertThat(t.game().view().currentAction().orElseThrow().effectiveTargetPlayerId())
                .contains(t.alice().id());
        t.resolveCurrentActionUnblocked();
        assertThat(aranthebes.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void hideTheMindCancelsAusCombatCardAtInfAndAusReactionAtSup() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spider = t.spawnVampire(t.alice(), SPIDER_KILLER, 10);
        CardView matthias = t.spawnVampire(t.bob(), MATTHIAS, 7);
        CardView hide1 = t.spawnHandCard(t.alice(), "100921");
        CardView hide2 = t.spawnHandCard(t.alice(), "100921");
        CardView enhancedSenses = t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        CardView anticipation = t.spawnHandCard(t.bob(), "102350");

        // 1. [OBF] Cancel [aus] reaction (Enhanced Senses) as it is played
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.BLEED, spider);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        bleed.set(Attributes.STEALTH, 1); // total stealth 2 > Matthias's innate 1 intercept
        t.passActionImpulse(t.alice()); // -> SELECT_BLOCKERS (impulse -> Bob)
        bleed.declareBlock(t.bob().id(), matthias.id());
        t.chooseAction(t.bob(), ENHANCED_SENSES, matthias, enhancedSenses);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isUsable(t, "100921_2", spider, hide1)).isTrue();
        t.chooseAction(t.alice(), "100921_2", spider, hide1);
        t.passCancelWindow();
        assertThat(enhancedSenses.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed.intercept()).isEqualTo(1); // only Matthias's innate 1 intercept
        t.resolveCurrentActionUnblocked();

        // 2. [obf] Cancel [aus] combat card (Anticipation [aus]) as it is played
        CombatView combat = CombatView.createStandalone(t.game(), spider.id(), matthias.id());
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseAction(t.bob(), "102350", matthias, anticipation);
        t.provideArg(t.bob(), Attributes.TARGET_CARD, "");
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(isUsable(t, "100921", spider, hide2)).isTrue();
        t.chooseAction(t.alice(), "100921", spider, hide2);
        t.passCancelWindow();
        assertThat(anticipation.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.declaredStrike(matthias.id())).isEmpty();
    }

    @Test
    void terrorFrenzyForbidsCloseManeuverContinuePressEquipmentAtInfAndRaisesCombatCostAtSup() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spider = t.spawnVampire(t.alice(), SPIDER_KILLER, 10);
        CardView wendy = t.spawnVampire(t.bob(), WENDY, 3);
        CardView blade = t.attachInPlayCard(t.bob(), wendy, "102359"); // Righteous Blade (equipment + continue press)
        CardView tf1 = t.spawnHandCard(t.alice(), "101960");
        CardView tf2 = t.spawnHandCard(t.alice(), "101960");
        CardView aid = t.spawnHandCard(t.bob(), AID_FROM_BATS);

        // 1. [ani] Round 1 BEFORE_RANGE -> forbids opposing equipment, maneuver to close, and press to continue
        CombatView combat = CombatView.createStandalone(t.game(), spider.id(), wendy.id());
        t.playAction(t.alice(), "101960", spider, tf1);
        assertThat(combat.isEquipmentForbidden(wendy.id())).isTrue();
        assertThat(combat.isManeuverToCloseForbidden(wendy.id())).isTrue();
        assertThat(combat.isPressToContinueForbidden(wendy.id())).isTrue();

        // Equipment strike is forbidden for Wendy
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThatThrownBy(() -> combat.chooseStrike(
                t.bob().id(), StrikeKind.WEAPON_STRIKE, blade.id(), null, null, false, false))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // 2. [ANI] Combat cards cost opposing vampire +1 blood (0-blood Aid from Bats costs 1 blood!)
        CombatView combat2 = CombatView.createStandalone(t.game(), spider.id(), wendy.id());
        t.playAction(t.alice(), "101960_2", spider, tf2);
        // Only one Terror Frenzy at superior per combat
        CardView tf3 = t.spawnHandCard(t.alice(), "101960");
        assertThat(isUsable(t, "101960_2", spider, tf3)).isFalse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        int wendyBloodBefore = wendy.optionalInteger(Attributes.BLOOD, 0);
        t.playAction(t.bob(), AID_FROM_BATS, wendy, aid);
        assertThat(wendy.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(wendyBloodBefore - 1);
    }

    @Test
    void blackMarketCacheStoresNonUniqueEquipmentReplacesDrawAndBurnsWhenEmpty() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), SPIDER_KILLER, 10);
        CardView magnum = t.spawnLibraryCard(t.alice(), MAGNUM);
        t.spawnLibraryCard(t.alice(), "100720"); // Femur of Toomler (unique -> ineligible)
        CardView fillerLib = t.spawnLibraryCard(t.alice(), "100644");
        CardView cache = t.spawnHandCard(t.alice(), "102351");
        // Fill Alice's hand to 7 cards (6 + cache = 7) so playing cache triggers 1 replacement draw
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), "100644");
        }

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), cache);
        // Resolution follow-up prompt ("102351:load") selects non-unique equipment after cancel window
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102351:load");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, magnum);
        assertThat(cache.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnum.region()).isEqualTo(Region.REMOVED);
        assertThat(cache.attachedViews()).anyMatch(v -> v.id().equals(magnum.id()));

        // Replacing Black Market Cache triggered replacement draw prompt ("102351:draw")
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102351:draw");
        // Choose Magnum from cache -> moves to Alice's hand and burns empty Black Market Cache!
        t.provideArg(t.alice(), Attributes.TARGET_CARD, magnum);
        assertThat(magnum.region()).isEqualTo(Region.HAND);
        assertThat(cache.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(fillerLib.region()).isEqualTo(Region.LIBRARY);
    }
}
