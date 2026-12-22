package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsB;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit and integration tests for the unified card draw replacement pipeline:
 * <ul>
 *     <li>{@link DrawContext} serialization round-trip</li>
 *     <li>Multi-replacement choice via {@link StandardGameActions#CHOOSE_DRAW_REPLACEMENT}
 *         and decline chaining between optional replacements</li>
 *     <li>Mandatory ({@code Visit from the Capuchin}) vs. optional ({@code Black Market Cache})
 *         precedence and {@link DrawCause#DIRECT_LIBRARY_DRAW} isolation</li>
 *     <li>Delayed self-replacing cards ({@code Roll}, {@code Steely Tenacity})</li>
 *     <li>{@link GameEventHandler#enqueueLibraryDraw} triggering {@code Blackhorse Tanner}
 *         and library-draw replacements even at/above hand size</li>
 *     <li>{@code Agaitas} {@link DrawCause#CARD_PLAY_REPLACEMENT} scoping</li>
 * </ul>
 */
class DrawReplacementPipelineTest {

    private static final String ANSON = "200105";
    private static final String RAVNOS = "201800"; // Sreelekha (Ravnos)
    private static final String MAGNUM = "100001"; // .44 Magnum
    private static final String ENHANCED_SENSES = "100644";
    private static final String BLOOD_DOLL = "100199";

    private static CardView spawnRemoved(CardTestHarness t, net.vekn.vtes.views.PlayerView owner, String cardId) {
        CardView card = t.spawnLibraryCard(owner, cardId);
        card.moveTo(Region.REMOVED);
        t.game().reconcile();
        return card;
    }

    @Test
    void drawContextRoundTripsThroughCompactCodec() {
        UUID cardId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();
        DrawContext c1 = DrawContext.cardPlayReplacement(cardId, "101648", minionId);
        DrawContext c2 = DrawContext.discardReplacement(cardId, "100644");
        DrawContext c3 = DrawContext.handSizeRefill();
        DrawContext c4 = DrawContext.directLibraryDraw();

        String encoded = DrawContext.encodeList(List.of(c1, c2, c3, c4));
        List<DrawContext> decoded = DrawContext.decodeList(encoded);

        assertThat(decoded).containsExactly(c1, c2, c3, c4);
        assertThat(c1.isReplacement()).isTrue();
        assertThat(c4.isReplacement()).isFalse();
    }

    @Test
    void multipleOptionalReplacementsOpenChoicePromptAndChainOnDecline() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ravnos = t.spawnVampire(t.alice(), RAVNOS, 6);
        ravnos.set(Attributes.CLAN, "Ravnos");

        // Put Black Market Cache (with 1 stored Magnum) and Shilmulo Tarot (with 1 stored card) in play
        CardView cache = t.spawnInPlayCard(t.alice(), "102351");
        CardView cachedEquip = spawnRemoved(t, t.alice(), MAGNUM);
        cache.attachView(cachedEquip);

        CardView tarot = t.attachInPlayCard(t.alice(), ravnos, "101767");
        CardView tarotStored = spawnRemoved(t, t.alice(), BLOOD_DOLL);
        tarot.attachView(tarotStored);

        CardView libTop = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView libNext = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        // 1. Trigger a direct library draw -> BOTH Black Market Cache and Shilmulo Tarot apply -> CHOOSE_DRAW_REPLACEMENT
        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id());
        t.game().handleAllEvents();

        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CHOOSE_DRAW_REPLACEMENT);

        // Choose Black Market Cache, then decline inside 102351:draw -> pipeline cleanly chains to Shilmulo Tarot!
        String cacheKey = StandardMinionLifecycleActions.formatDrawReplacementKey("102351:draw", cache.id());
        t.provideArg(t.alice(), Attributes.OPTION, cacheKey);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102351:draw");

        t.provideArg(t.alice(), Attributes.TARGET_CARD, "");
        // Declining Black Market Cache must NOT bypass Shilmulo Tarot: 101767:draw opens next!
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("101767:draw");

        // Choose tarotStored from Shilmulo Tarot -> moves to Alice's hand (8 > 7), discard down to 7
        t.provideArg(t.alice(), Attributes.TARGET_CARD, tarotStored);
        assertThat(tarotStored.region()).isEqualTo(Region.HAND);
        assertThat(libTop.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().pendingDirectDraws()).isZero();
        t.discardDownToHandSize(t.alice(), tarotStored);
        assertThat(t.alice().hand()).hasSize(7);

        // Re-store a card on Shilmulo Tarot so both are active again, then pick STANDARD_DRAW directly
        CardView tarotStored2 = spawnRemoved(t, t.alice(), BLOOD_DOLL);
        tarot.attachView(tarotStored2);
        t.game().reconcile();

        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CHOOSE_DRAW_REPLACEMENT);

        t.provideArg(t.alice(), Attributes.OPTION, StandardGameActions.STANDARD_DRAW_OPTION);
        assertThat(libTop.region()).isEqualTo(Region.HAND);
        assertThat(libNext.region()).isEqualTo(Region.LIBRARY);
        assertThat(cachedEquip.region()).isEqualTo(Region.REMOVED);
        assertThat(tarotStored2.region()).isEqualTo(Region.REMOVED);
    }

    @Test
    void mandatoryCapuchinOverridesOptionalOnReplaceButNotOnDirectLibraryDraw() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), ANSON, 8);

        // Visit from the Capuchin (mandatory replacement) with 2 counters
        CardView cap = t.spawnInPlayCard(t.alice(), "102126");
        cap.set(Attributes.COUNTERS, 2);

        // Black Market Cache (optional library draw replacement) with 1 cached equipment
        CardView cache = t.spawnInPlayCard(t.alice(), "102351");
        CardView cachedEquip = spawnRemoved(t, t.alice(), MAGNUM);
        cache.attachView(cachedEquip);

        CardView libCard = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        // Base handSize 7 + 2 Capuchin = 9; give Alice 8 cards in hand (1 below effective hand size)
        for (int i = 0; i < 8; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        // 1. Card-play replacement -> mandatory Capuchin runs immediately (burns counter 2 -> 1), no prompt!
        CardView playedOther = t.spawnAshHeapCard(t.alice(), ENHANCED_SENSES);
        t.alice().enqueueDrawContext(net.vekn.vtes.effects.DrawContext.cardPlayReplacement(
                playedOther.id(), ENHANCED_SENSES, null, null));
        GameEventHandler.enqueueDrawToHandSize(t.game(), t.alice().id());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(cap.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // 2. Direct library draw -> Capuchin does NOT intercept DIRECT_LIBRARY_DRAW; Black Market Cache DOES!
        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102351:draw");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cachedEquip);
        assertThat(cachedEquip.region()).isEqualTo(Region.HAND);
        assertThat(cap.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
    }

    @Test
    void rollDelaysUntilAfterCombatAndOffersReturnToHandWhenMinionReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView flier = t.spawnVampire(t.alice(), ANSON, 6);
        flier.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        CardView opp = t.spawnVampire(t.bob(), ANSON, 6);
        CardView libCard = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        CardView roll = t.spawnHandCard(t.alice(), "101648");

        t.startCombatAtStep(flier, opp, CombatStep.DETERMINE_RANGE, t.alice());
        t.playCardAction(t.alice(), roll, 0, flier);

        // Roll's replacement is delayed until after combat
        assertThat(roll.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);

        // Resolve strikes (at LONG range after Roll's immediate maneuver) and end combat while flier is still ready
        t.passCombatStep(); // DETERMINE_RANGE -> BEFORE_STRIKES
        t.passCombatStep(); // BEFORE_STRIKES -> CHOOSE_STRIKES
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CHOOSE_DRAW_REPLACEMENT);

        String rollKey = StandardMinionLifecycleActions.formatDrawReplacementKey("101648:replace_self", roll.id());
        t.provideArg(t.alice(), Attributes.OPTION, rollKey);
        assertThat(roll.region()).isEqualTo(Region.HAND);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void steelyTenacityDelaysUntilAfterActionAndAllowsReturningSelfOrDrawingFromLibrary() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), ANSON, 6);
        anarch.set(Attributes.SECT, Sect.ANARCH);
        anarch.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        CardView libCard = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        CardView steely = t.spawnHandCard(t.alice(), "101869");

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), steely, 1, anarch); // [dom] bleed action
        // Replacement is delayed until after this action
        assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);

        // Resolve unblocked -> action ends -> CHOOSE_DRAW_REPLACEMENT offers Steely Tenacity return
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CHOOSE_DRAW_REPLACEMENT);

        String steelyKey = StandardMinionLifecycleActions.formatDrawReplacementKey(
                "101869:replace_self", steely.id());
        t.provideArg(t.alice(), Attributes.OPTION, steelyKey);
        assertThat(steely.region()).isEqualTo(Region.HAND);
        assertThat(libCard.region()).isEqualTo(Region.LIBRARY);
    }

    @Test
    void directLibraryDrawTriggersBlackhorseTannerAndSkipsAgaitasCardPlayReplacement() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView blackhorse = t.spawnVampire(t.alice(), "200204", 7);
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 6);
        CardView aliceLib = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView bobLib = t.spawnLibraryCard(t.bob(), BLOOD_DOLL);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        // Arm Agaitas (card-play replacement only!)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);

        // Direct library draw must draw from Alice's own library (NOT Agaitas) and trigger Blackhorse Tanner!
        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id());
        t.game().handleAllEvents();

        assertThat(aliceLib.region()).isEqualTo(Region.HAND);
        assertThat(bobLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(blackhorse.optionalId(CryptCardsB.BLACKHORSE_LAST_DRAWN))
                .contains(aliceLib.id());
    }

    @Test
    void infernalPursuitSuperiorDrawsExtraAndDiscardsDownOnEveryReplacementInCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cel = t.spawnVampire(t.alice(), ANSON, 6);
        cel.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        CardView opp = t.spawnVampire(t.bob(), ANSON, 6);

        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib3 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib4 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView filler1 = t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 4; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        CardView pursuit = t.spawnHandCard(t.alice(), "100980"); // Infernal Pursuit
        CardView blur = t.spawnHandCard(t.alice(), "100227");    // Blur (combat [cel])

        t.startCombatAtStep(cel, opp, CombatStep.BEFORE_STRIKES, t.alice());
        // Playing Infernal Pursuit [CEL]: replaces itself (lib1) + draws extra (lib2) -> hand 8 > 7 -> FRAGMENT_DISCARD
        t.playCardAction(t.alice(), pursuit, 1, cel);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, filler1);
        assertThat(t.alice().hand()).hasSize(7);

        // Playing a second combat card (Blur) in GAIN_ADDITIONAL_STRIKE also triggers replacement (lib3) + extra (lib4) + discard down
        t.currentCombat().setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.currentCombat().set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(net.vekn.vtes.enums.GameWindow.COMBAT_ADDITIONAL_STRIKES);
        t.playCardAction(t.alice(), blur, 0, cel);
        assertThat(lib3.region()).isEqualTo(Region.HAND);
        assertThat(lib4.region()).isEqualTo(Region.HAND);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib3);
        assertThat(t.alice().hand()).hasSize(7);
    }

    @Test
    void learjetOffersOptionalExtraDrawAndDiscardDownAfterActingMinionReplacesCard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), ANSON, 6);
        actor.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        CardView learjet = t.attachInPlayCard(t.alice(), actor, "101080");

        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        CardView bonding = t.spawnHandCard(t.alice(), "100236"); // Bonding [dom] (+1 bleed)

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.playCardAction(t.alice(), bonding, 0, actor);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(learjet.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();

        t.playAction(t.alice(), "101080:extra_draw", t.alice(), learjet);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
        assertThat(t.alice().hand()).hasSize(7);
    }

    @Test
    void vladimirDualityAndSkidmarkUseDrawReplacementPipeline() {
        // 1. Count Vladimir Rustovitch (200296): extra draw & discard down after replacing a combat card
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView vlad = t.spawnVampire(t.alice(), "200296", 9);
            CardView opp = t.spawnVampire(t.bob(), ANSON, 6);
            CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
            CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
            for (int i = 0; i < 6; i++) {
                t.spawnHandCard(t.alice(), ENHANCED_SENSES);
            }
            CardView chiropteran = t.spawnHandCard(t.alice(), "100344"); // Chiropteran Marauder [vic] combat

            assertThat(vlad.optionalEnum(Disciplines.FLIGHT, DisciplineLevel.class, null))
                    .isEqualTo(DisciplineLevel.INFERIOR);
            t.startCombatAtStep(vlad, opp, CombatStep.DETERMINE_RANGE, t.alice());
            t.playCardAction(t.alice(), chiropteran, 0, vlad);
            assertThat(lib1.region()).isEqualTo(Region.HAND);
            assertThat(vlad.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();

            t.playAction(t.alice(), "200296:extra_draw", t.alice(), vlad);
            assertThat(lib2.region()).isEqualTo(Region.HAND);
            assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                    .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
            t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
            assertThat(t.alice().hand()).hasSize(7);
        }

        // 2. Duality (200391): extra draw & discard down after replacing a [vic] card Duality played
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView duality = t.spawnVampire(t.alice(), "200391", 6);
            CardView opp = t.spawnVampire(t.bob(), ANSON, 6);
            CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
            CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
            for (int i = 0; i < 6; i++) {
                t.spawnHandCard(t.alice(), ENHANCED_SENSES);
            }
            CardView chiropteran = t.spawnHandCard(t.alice(), "100344"); // [vic] combat

            t.startCombatAtStep(duality, opp, CombatStep.DETERMINE_RANGE, t.alice());
            t.playCardAction(t.alice(), chiropteran, 0, duality);
            assertThat(lib1.region()).isEqualTo(Region.HAND);
            assertThat(duality.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();

            t.playAction(t.alice(), "200391:extra_draw", t.alice(), duality);
            assertThat(lib2.region()).isEqualTo(Region.HAND);
            assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                    .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
            t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
            assertThat(t.alice().hand()).hasSize(7);
        }

        // 3. Skidmark (201295): cards played while Skidmark is acting are not replaced until the action ends
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView skidmark = t.spawnVampire(t.alice(), "201295", 5);
            skidmark.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
            CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
            for (int i = 0; i < 6; i++) {
                t.spawnHandCard(t.alice(), ENHANCED_SENSES);
            }
            CardView bonding = t.spawnHandCard(t.alice(), "100236");

            t.enterMinionPhase(t.alice());
            t.declareBleed(t.alice(), skidmark);
            t.playCardAction(t.alice(), bonding, 0, skidmark);
            // Delayed until Skidmark's action ends
            assertThat(lib1.region()).isEqualTo(Region.LIBRARY);
            assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);

            t.resolveCurrentActionUnblocked();
            assertThat(lib1.region()).isEqualTo(Region.HAND);
            assertThat(t.alice().delayedReplacementCount()).isZero();
        }
    }

    @Test
    void fragmentOfTheBookOfNodRoutesThroughDrawReplacementPipelineBeforeDiscardDown() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), ANSON, 8);
        CardView fragment = t.spawnInPlayCard(t.alice(), "100782");
        CardView cache = t.spawnInPlayCard(t.alice(), "102351");
        CardView cachedEquip = spawnRemoved(t, t.alice(), MAGNUM);
        cache.attachView(cachedEquip);

        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.FRAGMENT_DRAW, t.alice(), fragment);

        // First of Fragment's 2 draws is intercepted by Black Market Cache BEFORE discard-down opens!
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo("102351:draw");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cachedEquip);

        // Draw #2 drew lib1 from library (now 9 cards in hand) -> FRAGMENT_DISCARD opens!
        assertThat(cachedEquip.region()).isEqualTo(Region.HAND);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);

        // Discard 2 cards down to hand size 7
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cachedEquip);
        assertThat(t.alice().hand()).hasSize(7);
        assertThat(t.game().view().currentGameAction()).isEmpty();
    }

    @Test
    void heartOfNizchetusNeverTriggersDiscardToHandSizeDuringResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), ANSON, 8);
        CardView heart = t.attachInPlayCard(t.alice(), vamp, "100903");
        CardView barrens = t.spawnInPlayCard(t.alice(), "100135");
        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "100903:draw", t.alice(), heart,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));

        // Alice temporarily holds 9 cards (> 7) and MUST NOT be prompted to discard to hand size
        assertThat(t.alice().hand()).hasSize(9);
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isEqualTo(2);

        // No other action (e.g. The Barrens) can interleave while Heart of Nizchetus return is pending
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> t.chooseAction(t.alice(), "100135:use", t.alice(), barrens))
                .isInstanceOf(net.vekn.vtes.exceptions.EngineInvalidArgumentException.class)
                .hasMessageContaining("Heart of Nizchetus");

        t.playAction(t.alice(), "100903:bottom", t.alice(), heart,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, lib1));
        t.playAction(t.alice(), "100903:bottom", t.alice(), heart,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, lib2));
        assertThat(t.alice().hand()).hasSize(7);
        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isZero();
    }

    @Test
    void exceedingMaxHandSizeAfterAnyGameActionAutomaticallyForcesDiscardDownUntilCompliant() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), ANSON, 8);
        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        t.game().reconcile();

        // Queue 2 direct library draws WITHOUT setting FRAGMENT_DISCARD_PENDING -> hand becomes 9 > 7
        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id(), 2);
        t.game().handleAllEvents();

        // Engine automatically opens non-cancellable discard-down prompt and repeats until hand size == 7
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand()).hasSize(9);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        assertThat(t.game().view().currentGameAction().orElseThrow().isCancellableDuringArguments()).isFalse();

        // First discard: 9 -> 8 -> still > 7, so prompt automatically repeats
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
        assertThat(lib1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand()).hasSize(8);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);

        // Second discard: 8 -> 7 -> compliant, prompt closes cleanly
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib2);
        assertThat(lib2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand()).hasSize(7);
        assertThat(t.game().view().currentGameAction()).isEmpty();
    }

    @Test
    void delayedReplacementReducesEffectiveHandSizeForExtraDrawsAndHagarStone() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hagar = t.spawnVampire(t.alice(), "200560", 6); // +1 hand size (7 -> 8); unlocked delays replacements
        CardView lib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView lib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        CardView master = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        t.game().reconcile();

        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        assertThat(t.alice().hand()).hasSize(8);

        // Play Blood Doll while Hagar is unlocked -> hand 8 -> 7, effectiveHandSize 8 -> 7 (temporary -1!)
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), master, CardTestHarness.Arg.of(Attributes.TARGET_MINION, hagar));
        assertThat(t.alice().hand()).hasSize(7);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        assertThat(lib1.region()).isEqualTo(Region.LIBRARY);

        // Extra draw while unreplaced card is pending -> hand becomes 8 > effectiveHandSize(7) -> MUST discard down to 7!
        GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id(), 1);
        t.game().handleAllEvents();
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand()).hasSize(8);
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, lib1);
        assertThat(t.alice().hand()).hasSize(7);

        // Locking Hagar removes the temporary -1 -> effectiveHandSize returns to 8 and draws lib2!
        hagar.set(Attributes.LOCKED, true);
        t.pushAndHandle(net.vekn.vtes.events.Events.checkGameState());
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand()).hasSize(8);

        // Unlock Hagar and play another card -> ending turn fires Hagar's TURN_END trigger to release delayed replacement!
        hagar.set(Attributes.LOCKED, false);
        CardView lib3 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView master2 = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        t.alice().discardCard(lib2.id());
        t.game().reconcile();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), master2, CardTestHarness.Arg.of(Attributes.TARGET_MINION, hagar));
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        assertThat(lib3.region()).isEqualTo(Region.LIBRARY);

        t.pushAndHandle(net.vekn.vtes.events.Events.endOfTurn(t.alice().id()));
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        assertThat(lib3.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().hand()).hasSize(8);
    }

    @Test
    void cancelingDelayedReplacementCardCancelsDelayClauseAndReplacesNormally() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView lucitaAdv = t.spawnVampire(t.alice(), "200875", 8);
        CardView bobSmall = t.spawnVampire(t.bob(), "200080", 3);
        bobSmall.set(Attributes.LOCKED, true);
        CardView wake = t.spawnHandCard(t.bob(), "102137"); // Wake with Evening's Freshness (delay until UNLOCK)
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        CardView bobLib = t.spawnLibraryCard(t.bob(), ENHANCED_SENSES);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), lucitaAdv);
        t.passActionImpulse(t.alice());

        // Bob plays Wake with Evening's Freshness -> Lucita (ADV) cancels it in CANCEL_WINDOW
        String wakeActionId = t.game().cards().byId("102137")
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.chooseAction(t.bob(), wakeActionId, bobSmall, wake);
        t.playAction(t.alice(), "200875:cancel_reaction", lucitaAdv, lucitaAdv);

        // [LSJ 20080630]: cancel also cancels "Do not replace until your next unlock phase" -> replaced immediately!
        assertThat(t.bob().effectiveHandSize()).isEqualTo(7);
        assertThat(bobLib.region()).isEqualTo(Region.HAND);
        assertThat(t.bob().hand()).hasSize(7);
    }

    @Test
    void threeLayerDrawPipelineComposesLayer1Layer2aLayer2bAndLayer3Cleanly() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vlad = t.spawnVampire(t.alice(), "200296", 9);      // Layer 2b: extra draw on combat card replace
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 6);   // Layer 2a: prey library source on card play replace
        CardView blackhorse = t.spawnVampire(t.alice(), "200204", 7); // Layer 3: track own-library draws into hand
        CardView ravnos = t.spawnVampire(t.alice(), RAVNOS, 6);
        ravnos.set(Attributes.CLAN, "Ravnos");
        CardView learjet = t.attachInPlayCard(t.alice(), vlad, "101080"); // Layer 2b: extra draw on acting minion replace
        CardView tarot = t.attachInPlayCard(t.alice(), ravnos, "101767"); // Layer 2a: stored card source on any library draw
        CardView tarotStored = spawnRemoved(t, t.alice(), BLOOD_DOLL);
        tarot.attachView(tarotStored);

        CardView opp = t.spawnVampire(t.bob(), ANSON, 6);
        CardView bobPreyLib = t.spawnLibraryCard(t.bob(), MAGNUM);
        CardView aliceLib1 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        CardView aliceLib2 = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        CardView chiropteran = t.spawnHandCard(t.alice(), "100344"); // [vic] combat card
        t.game().reconcile();

        // Arm Agaitas (Layer 2a mandatory draw source for CARD_PLAY_REPLACEMENT)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);

        // Vladimir acts, gets blocked, enters combat, and plays Chiropteran Marauder
        t.declareBleed(t.alice(), vlad);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), opp);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob());
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        t.playCardAction(t.alice(), chiropteran, 0, vlad);

        // Layer 2a (Agaitas) drew bobPreyLib face-up from prey's library -> fromOwnLibrary=false so Blackhorse does NOT arm!
        assertThat(bobPreyLib.region()).isEqualTo(Region.HAND);
        assertThat(bobPreyLib.controllerId()).isEqualTo(t.alice().id());
        assertThat(aliceLib1.region()).isEqualTo(Region.LIBRARY);
        assertThat(blackhorse.optionalId(CryptCardsB.BLACKHORSE_LAST_DRAWN)).isEmpty();

        // Layer 2b (Vladimir AND Learjet) BOTH stack and unlock on top of the Layer 2a Agaitas draw!
        assertThat(vlad.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();
        assertThat(learjet.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)).isTrue();

        // Take Vladimir's extra draw -> Layer 2a (Shilmulo Tarot) opens; decline it to draw aliceLib1 from own library
        t.playAction(t.alice(), "200296:extra_draw", t.alice(), vlad);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("101767:draw");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, "");
        // Own-library extra draw arms Layer 3 Blackhorse Tanner and opens discard-down (8 > 7)
        assertThat(aliceLib1.region()).isEqualTo(Region.HAND);
        assertThat(blackhorse.optionalId(CryptCardsB.BLACKHORSE_LAST_DRAWN)).contains(aliceLib1.id());
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, aliceLib1);
        assertThat(t.alice().hand()).hasSize(7);

        // Take Learjet's extra draw -> Layer 2a (Shilmulo Tarot) opens again; take tarotStored instead of own library
        t.playAction(t.alice(), "101080:extra_draw", t.alice(), learjet);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("101767:draw");
        t.provideArg(t.alice(), Attributes.TARGET_CARD, tarotStored);
        assertThat(tarotStored.region()).isEqualTo(Region.HAND);
        assertThat(aliceLib2.region()).isEqualTo(Region.LIBRARY);
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.FRAGMENT_DISCARD);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, tarotStored);
        assertThat(t.alice().hand()).hasSize(7);
    }

    @Test
    void layer1MandatoryCapuchinOverridesLayer2aMandatoryAgaitas() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 6);
        CardView cap = t.spawnInPlayCard(t.alice(), "102126");
        cap.set(Attributes.COUNTERS, 2); // handSize 7 + 2 = 9
        CardView bobPreyLib = t.spawnLibraryCard(t.bob(), MAGNUM);
        CardView aliceLib = t.spawnLibraryCard(t.alice(), ENHANCED_SENSES);
        for (int i = 0; i < 8; i++) {
            t.spawnHandCard(t.alice(), ENHANCED_SENSES);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), ENHANCED_SENSES);
        }
        CardView master = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);
        t.playMaster(t.alice(), master, CardTestHarness.Arg.of(Attributes.TARGET_MINION, agaitas));

        // Layer 1 mandatory Visit from the Capuchin overrides Layer 2a mandatory Agaitas (burns counter 2 -> 1)
        assertThat(cap.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(bobPreyLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(aliceLib.region()).isEqualTo(Region.LIBRARY);
    }
}
