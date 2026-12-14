package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;
import net.vekn.vtes.cards.crypt.CryptCardsC;

import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 11B Group 2 crypt vampires (20 special-text Group 2 vampires:
 * {@code 200135}, {@code 200155}, {@code 200162}, {@code 200170}, {@code 200172}, {@code 200173},
 * {@code 200179}, {@code 200199}, {@code 200206}, {@code 200210}, {@code 200220}, {@code 200232},
 * {@code 200235}, {@code 200245}, {@code 200258}, {@code 200272}, {@code 200273}, {@code 200275},
 * {@code 200289}, {@code 200291}).
 */
class VampireWave11BTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment)
    private static final String CARD_ALIA = "100039";               // Alia, God's Messenger (Ally)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_ARCANE_LIB = "100081";         // Arcane Library (Master Location, 2 pool)
    private static final String CARD_ARSON = "100094";              // Arson (Action)
    private static final String CARD_BARRENS = "100135";            // The Barrens (Location)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String VAMP_TOREADOR_SMALL = "200080";     // Andre LeRoux (Toreador, cap 3)
    private static final String VAMP_SABBAT = "200246";             // Carmen (Sabbat, cap 5)
    private static final String VAMP_PRINCE = "200753";             // Karen Suadela (Camarilla Prince, cap 7)

    @Test
    void arikaAzizBajazetBarryBartholomewBasilAndBeastWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView arika = t.spawnVampire(t.alice(), "200135", 11);
        CardView aziz = t.spawnVampire(t.alice(), "200155", 10);
        CardView bajazet = t.spawnVampire(t.alice(), "200162", 8);
        CardView barry = t.spawnVampire(t.alice(), "200170", 5);
        CardView bartholomew = t.spawnVampire(t.alice(), "200172", 8);
        CardView basil = t.spawnVampire(t.alice(), "200173", 1);
        CardView beast = t.spawnVampire(t.alice(), "200179", 7);

        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_TOREADOR_SMALL, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_ALIA, 3);
        CardView bobLocPay = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView bobLocBurn = t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIB);
        t.game().reconcile();

        // Bartholomew (200172): unlocked at start of Alice's turn -> +1 pool; locked -> +0 pool
        int alicePoolBefore = t.alice().pool();
        t.advanceToNextUnlock(t.alice());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);
        bartholomew.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(t.alice());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);

        // Arika (200135): prey's unlock phase prompts prey to pay 1 pool or burn each snapshotted location
        assertThat(arika.region()).isEqualTo(Region.READY);
        int bobPoolBeforeArika = t.bob().pool();
        t.advanceToNextUnlock(t.bob());
        t.playAction(t.bob(), "200135:resolve_location_tax", t.bob(), arika,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLocPay),
                CardTestHarness.Arg.of(CryptCardHelpers.ARIKA_CHOICE_ARG, "PAY_POOL"));
        t.playAction(t.bob(), "200135:resolve_location_tax", t.bob(), arika,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLocBurn),
                CardTestHarness.Arg.of(CryptCardHelpers.ARIKA_CHOICE_ARG, "BURN_LOCATION"));
        t.pushAndHandle(Events.checkGameState());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeArika - 1);
        assertThat(bobLocPay.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobLocBurn.region()).isEqualTo(Region.ASH_HEAP);

        // Aziz (200155): opposing vampire burned in combat -> +1 status counter -> +1 vote
        CombatView azizCombat = t.startStandaloneCombat(aziz, bobSabbat);
        bobSabbat.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(aziz.optionalInteger(CryptCardsAmToAz.AZIZ_STATUS_COUNTERS, 0)).isEqualTo(1);
        azizCombat.enterEndOfCombat();
        t.finishCombat();

        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), aziz, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, aziz)).isEqualTo(1);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Bajazet al-Nasir (200162): once/combat burn 1 blood for aggravated hand strikes this round
        CombatView bajazetCombat = t.startCombatAtStep(bajazet, bobPrince, CombatStep.BEFORE_STRIKES, t.alice());
        assertThat(bajazetCombat.handStrikeDamageType(bajazet.id())).isEqualTo(DamageType.NORMAL);
        int bajazetBefore = bajazet.blood();
        assertThat(isProvidedUsable(t, bajazet, "200162:agg_hand_strike", t.alice())).isTrue();
        t.playAction(t.alice(), "200162:agg_hand_strike", t.alice(), bajazet);
        assertThat(bajazet.blood()).isEqualTo(bajazetBefore - 1);
        assertThat(bajazetCombat.handStrikeDamageType(bajazet.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(isProvidedUsable(t, bajazet, "200162:agg_hand_strike", t.alice())).isFalse();
        bajazetCombat.enterEndOfCombat();
        t.finishCombat();

        // Barry (200170): +1 strength vs ally or younger vampire (0 vs older)
        CombatView barryVsAlly = t.startStandaloneCombat(barry, bobAlly);
        assertThat(barryVsAlly.effectiveStrength(barry.id())).isEqualTo(2);
        barryVsAlly.enterEndOfCombat();
        t.finishCombat();

        CombatView barryVsYoung = t.startStandaloneCombat(barry, bobSmall);
        assertThat(barryVsYoung.effectiveStrength(barry.id())).isEqualTo(2);
        barryVsYoung.enterEndOfCombat();
        t.finishCombat();

        CombatView barryVsOld = t.startStandaloneCombat(barry, bobPrince);
        assertThat(barryVsOld.effectiveStrength(barry.id())).isEqualTo(1);
        barryVsOld.enterEndOfCombat();
        t.finishCombat();

        // Basil (200173): older vampires get +1 strength in combat with Basil
        int bobPrinceBaseStr = bobPrince.integerValue(Attributes.STRENGTH, 1).value();
        CombatView basilCombat = t.startStandaloneCombat(bobPrince, basil);
        assertThat(basilCombat.effectiveStrength(bobPrince.id())).isEqualTo(bobPrinceBaseStr + 1);
        basilCombat.enterEndOfCombat();
        t.finishCombat();

        // Beast (200179): D enter combat with any ready minion controlled by another Methuselah
        t.playAction(t.alice(), "200179:enter_combat_any", beast, beast,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Negative checks placed last: Beast cannot equip equipment or play action cards
        beast.set(Attributes.LOCKED, false);
        assertThatThrownBy(() -> t.playFirstUsableAction(t.alice(), beast, aliceMagnum))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Beast");

        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView beast2 = t2.spawnVampire(t2.alice(), "200179", 7);
        CardView arson2 = t2.spawnHandCard(t2.alice(), CARD_ARSON);
        CardView bobLoc2 = t2.spawnInPlayCard(t2.bob(), CARD_BARRENS);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        assertThatThrownBy(() -> t2.playFirstUsableAction(t2.alice(), beast2, arson2,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc2)))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Beast");
    }

    @Test
    void bindusaraBlancheBlytheBronwenCaileanCalebrosAndCarlottaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bindusara = t.spawnVampire(t.alice(), "200199", 9);
        CardView blanche = t.spawnVampire(t.alice(), "200206", 4);
        CardView blythe = t.spawnVampire(t.alice(), "200210", 3);
        CardView bronwen = t.spawnVampire(t.alice(), "200220", 10);
        CardView cailean = t.spawnVampire(t.alice(), "200232", 10);
        CardView calebros = t.spawnVampire(t.alice(), "200235", 5);
        CardView carlotta = t.spawnVampire(t.alice(), "200245", 7);

        CardView libArcane = t.spawnLibraryCard(t.alice(), CARD_ARCANE_LIB);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceHandCard = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
            t.alice().reconcile();
        }
        CardView aliceAshCard = t.spawnAshHeapCard(t.alice(), CARD_BARRENS);

        CardView bobMalkOlder = t.spawnVampire(t.bob(), "200291", 8); // Cornelius Ottavio (Camarilla Malkavian, cap 8 > 5)
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Bindusara (200199): search library for Arcane Library, pay 2 pool, put in play
        int alicePoolBeforeBind = t.alice().pool();
        t.playAction(t.alice(), "200199:search_library_master", bindusara, bindusara,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libArcane));
        t.resolveCurrentActionUnblocked();
        assertThat(libArcane.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeBind - 2);

        // Blanche Hill (200206): once/turn optionally unlocks during POST_ACTION after successfully hunting
        t.playAction(t.alice(), StandardGameActions.HUNT, blanche, blanche);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(blanche.blood()).isEqualTo(5);
        assertThat(blanche.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, blanche, "200206:hunt_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200206:hunt_unlock", t.alice(), blanche);
        t.passActionImpulse(t.alice());
        assertThat(blanche.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Outside POST_ACTION / after once-per-turn use, Blanche cannot unlock even if locked again
        blanche.set(Attributes.LOCKED, true);
        assertThat(isProvidedUsable(t, blanche, "200206:hunt_unlock", t.alice())).isFalse();

        // Blythe Candeleria (200210): -1 strength vs Malkavian
        CombatView blytheCombat = t.startStandaloneCombat(blythe, bobMalkOlder);
        assertThat(blytheCombat.effectiveStrength(blythe.id())).isZero();
        blytheCombat.enterEndOfCombat();
        t.finishCombat();

        // Bronwen (200220): once/combat innate strike: dodge
        int bronwenBefore = bronwen.blood();
        CombatView bronwenCombat = t.startCombatAtStep(bronwen, bobMalkOlder, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrikeDefinition(t.alice(), StrikeKind.DODGE, "200220:combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bronwen.blood()).isEqualTo(bronwenBefore); // dodged!
        bronwenCombat.enterEndOfCombat();
        t.finishCombat();

        // Cailean (200232): before range, set range to LONG and skip Determine Range
        CombatView caileanCombat = t.startCombatAtStep(cailean, bobMalkOlder, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(isProvidedUsable(t, cailean, "200232:set_range", t.alice())).isTrue();
        t.playAction(t.alice(), "200232:set_range", t.alice(), cailean,
                CardTestHarness.Arg.of(Attributes.COMBAT_RANGE, CombatRange.LONG.name()));
        assertThat(caileanCombat.range()).isEqualTo(CombatRange.LONG);
        assertThat(caileanCombat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)).isTrue();
        assertThat(isProvidedUsable(t, cailean, "200232:set_range", t.alice())).isFalse();
        caileanCombat.enterEndOfCombat();
        t.finishCombat();

        // Carlotta Giovanni (200245): +1 stealth action costing 1 blood swaps hand card for library card in ash heap
        int carlottaBefore = carlotta.blood();
        t.playAction(t.alice(), "200245:exchange_hand_ash", carlotta, carlotta,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceHandCard),
                CardTestHarness.Arg.of(CryptCardsC.CARLOTTA_ASH_CARD, aliceAshCard));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(carlotta.blood()).isEqualTo(carlottaBefore - 1);
        assertThat(aliceHandCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceAshCard.region()).isEqualTo(Region.HAND);

        // Calebros, The Martyr (200235): older Camarilla vampire steals Prince of New York title; Calebros cannot block
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), CryptCardsC.CALEBROS_STEAL_TITLE_ACTION, bobMalkOlder, calebros);
        assertThat(ActionModifier.isBlockingForbidden(t.game(), t.currentAction(), bobMalkOlder, calebros))
                .isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(calebros.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(bobMalkOlder.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(bobMalkOlder.optionalString(Attributes.CITY).orElse("")).isEqualTo("New York");
    }

    @Test
    void celesteChristaniusChristineCicatrizConstanzaAndCorneliusWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView celeste = t.spawnVampire(t.alice(), "200258", 3);
        CardView christanius = t.spawnVampire(t.alice(), "200272", 6);
        CardView christine = t.spawnVampire(t.alice(), "200273", 2);
        CardView cicatriz = t.spawnVampire(t.alice(), "200275", 5);
        CardView constanza = t.spawnVampire(t.alice(), "200289", 8);
        CardView cornelius = t.spawnVampire(t.alice(), "200291", 8);

        CardView bobToreador = t.spawnVampire(t.bob(), VAMP_TOREADOR_SMALL, 3);
        CardView bobVentrue = t.spawnVampire(t.bob(), "200135", 11); // Arika (Ventrue)
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        t.game().reconcile();

        // Christanius Lionel (200272): +1 hand size while ready (7 -> 8)
        assertThat(christanius.region()).isEqualTo(Region.READY);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        // Cicatriz (200275): +1 discard phase action while ready
        assertThat(cicatriz.region()).isEqualTo(Region.READY);
        assertThat(t.alice().extraDiscardPhaseActions()).isEqualTo(1);

        t.enterMinionPhase(t.alice());

        // Céleste (200258): +1 bleed vs Methuselah controlling ready Toreador (1 -> 2)
        assertThat(bobToreador.region()).isEqualTo(Region.READY);
        t.declareBleed(t.alice(), celeste);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Constanza Vinti (200289): +2 bleed vs Methuselah controlling ready Ventrue (1 -> 3)
        assertThat(bobVentrue.region()).isEqualTo(Region.READY);
        t.declareBleed(t.alice(), constanza);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Cornelius Ottavio (200291): +1 base bleed (2) + 1 vs ready non-Camarilla vampire (total 3)
        t.declareBleed(t.alice(), cornelius);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Céleste (200258) & Christine Boscacci (200273): -1 intercept during bleed actions
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), bobSabbat);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bobSabbat, celeste))
                .isEqualTo(-1);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bobSabbat, christine))
                .isEqualTo(-1);
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
