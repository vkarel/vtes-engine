package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsHtoI;
import net.vekn.vtes.cards.crypt.CryptCardsJ;

import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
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
 * Integration tests for Wave 10H Group 3 crypt vampires (15 special-text Group 3 vampires:
 * {@code 200040}, {@code 200041}, {@code 200094}, {@code 200128}, {@code 200255}, {@code 200417},
 * {@code 200434}, {@code 200470}, {@code 200575}, {@code 200586}, {@code 200587}, {@code 200639},
 * {@code 200677}, {@code 200698}, {@code 200909}).
 */
class VampireWave10HTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_GEHENNA_EVENT = "100011";      // Absimiliard's Army (Gehenna Event)
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BARRENS = "100135";            // The Barrens (Location)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_DEFLECTION = "100518";         // Deflection ([dom] Reaction, 1 blood)
    private static final String CARD_PROTRACTED_INV = "101502";     // Protracted Investment (Master, Investment)
    private static final String CARD_SUCCUBUS = "101892";           // Succubus (Demon Ally)
    private static final String CARD_TASHA_MORGAN = "101943";       // Tasha Morgan (Retainer)
    private static final String CARD_TELEPATHIC_MIS = "101949";     // Telepathic Misdirection ([aus] Reaction, 1 blood)
    private static final String CARD_THEFT_OF_VITAE = "101966";     // Theft of Vitae ([tha] steal blood strike)
    private static final String CARD_SWORD_ARCHANGEL = "100139";    // Bastard Sword (Melee Weapon, 1 pool, unrestricted)
    private static final String VAMP_SABBAT = "200246";             // Carmen (Sabbat, cap 5)
    private static final String VAMP_PRINCE = "200753";             // Karen Suadela (Camarilla Prince, 2 votes)
    private static final String VAMP_HARBINGER = "200992";          // Mina Grotius (Harbinger of Skulls)

    @Test
    void alanBaseAndAdvAngeloArdanCastielAndEllisonWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alan = t.spawnVampire(t.alice(), "200040", 6);
        CardView alanAdv = t.spawnVampire(t.alice(), "200041", 6);
        CardView angelo = t.spawnVampire(t.alice(), "200094", 7);
        CardView ardan = t.spawnVampire(t.alice(), "200128", 7);
        CardView castiel = t.spawnVampire(t.alice(), "200255", 6);
        CardView ellison = t.spawnVampire(t.alice(), "200417", 5);

        CardView aliceInvCard = t.spawnHandCard(t.alice(), CARD_PROTRACTED_INV);
        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView aliceTheft = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE);
        CardView aliceSword = t.spawnHandCard(t.alice(), CARD_SWORD_ARCHANGEL);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceTasha = t.spawnHandCard(t.alice(), CARD_TASHA_MORGAN);

        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobBarrens = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView bobInv = t.spawnInPlayCard(t.bob(), CARD_PROTRACTED_INV);
        bobInv.set(Attributes.BLOOD, 5);
        t.game().reconcile();

        // Alan Sovereign (200040): playing an Investment card adds +1 blood counter (Protracted Investment: 5 -> 6)
        t.enterMasterPhase(t.alice(), 2);
        t.playFirstUsableAction(t.alice(), t.alice(), aliceInvCard);
        assertThat(aliceInvCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(aliceInvCard.blood()).isEqualTo(6);

        // Alan Sovereign (ADV) (200041) [MERGED]: master phase move 1 counter from any investment to Alice's pool (once/turn)
        assertThat(isProvidedUsable(t, alanAdv, "200041:merged_master_withdraw", t.alice())).isFalse();
        alanAdv.set(Attributes.MERGED, true);
        int poolBeforeMerged = t.alice().pool();
        assertThat(isProvidedUsable(t, alanAdv, "200041:merged_master_withdraw", t.alice())).isTrue();
        t.playAction(t.alice(), "200041:merged_master_withdraw", t.alice(), alanAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobInv));
        assertThat(bobInv.blood()).isEqualTo(4);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeMerged + 1);
        assertThat(isProvidedUsable(t, alanAdv, "200041:merged_master_withdraw", t.alice())).isFalse();

        // Alan Sovereign (ADV) (200041): during PAY_COST for a controlled equip action, pay pool cost from controlled investment
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), alan, aliceMagnum);
        int poolBeforeEquip = t.alice().pool();
        assertThat(isProvidedUsable(t, alanAdv, "200041:equip_from_investment", t.alice())).isFalse();
        t.passActionImpulseTo(t.bob());
        t.passActionImpulse(t.bob()); // Bob declines block -> BLOCKS_DECLINED
        t.passActionImpulse(t.alice()); // Alice passes BLOCKS_DECLINED
        t.passActionImpulse(t.bob()); // Bob passes BLOCKS_DECLINED -> enters PAY_COST for Magnum (2 pool)
        assertThat(t.game().view().currentWindow()).isEqualTo(net.vekn.vtes.enums.GameWindow.PAY_COST);
        assertThat(isProvidedUsable(t, alanAdv, "200041:equip_from_investment", t.alice())).isTrue();
        t.playAction(t.alice(), "200041:equip_from_investment", t.alice(), alanAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceInvCard));
        assertThat(aliceInvCard.blood()).isEqualTo(5);
        assertThat(t.alice().pool()).isEqualTo(poolBeforeEquip - 1);
        assertThat(aliceMagnum.region()).isEqualTo(Region.IN_PLAY);

        // Angelo (200094): wildcard Blood Brother circle + directed action burns location
        assertThat(ActionModifier.isWildcardBloodBrotherCircle(angelo)).isTrue();
        assertThat(ActionModifier.isWildcardBloodBrotherCircle(alan)).isFalse();
        t.playAction(t.alice(), "200094:burn_location", angelo, angelo,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobBarrens));
        t.resolveCurrentActionUnblocked();
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobBarrens.region()).isEqualTo(Region.ASH_HEAP);

        // Ardan Lane (200128): steals +1 extra blood on [tha] blood-stealing strikes (Theft of Vitae [THA]: 2 -> 3)
        ardan.set(Attributes.BLOOD, 3);
        int bobSabbatBloodBefore = bobSabbat.blood();
        CombatView ardanCombat = t.startCombatAtStep(ardan, bobSabbat, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), aliceTheft.card().gameActions(t.game()).toList().get(1).id(), ardan, aliceTheft);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "101966:sup");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobSabbat.blood()).isEqualTo(bobSabbatBloodBefore - 3);
        assertThat(ardan.blood()).isEqualTo(5); // 3 + 3 stolen - 1 hand strike damage
        ardanCombat.enterEndOfCombat();
        t.finishCombat();

        // Castiel (200255): in combat before range without melee weapon, equip melee weapon from hand paying printed cost
        CombatView castielCombat = t.startCombatAtStep(castiel, bobSabbat, CombatStep.BEFORE_RANGE, t.alice());
        int poolBeforeSword = t.alice().pool();
        assertThat(isProvidedUsable(t, castiel, "200255:combat_equip_melee", t.alice())).isTrue();
        t.playAction(t.alice(), "200255:combat_equip_melee", t.alice(), castiel,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceSword));
        assertThat(aliceSword.region()).isEqualTo(Region.READY);
        assertThat(castiel.attachedViews()).anyMatch(v -> v.id().equals(aliceSword.id()));
        assertThat(t.alice().pool()).isEqualTo(poolBeforeSword - 1);
        assertThat(isProvidedUsable(t, castiel, "200255:combat_equip_melee", t.alice())).isFalse();
        castielCombat.enterEndOfCombat();
        t.finishCombat();

        // Ellison Humboldt (200417): Princes cannot block Ellison + once/referendum (even in torpor) force Prince's votes
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, ellison, bobPrince)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, ellison, bobSabbat)).isFalse();

        ellison.set(Attributes.BLOOD, 2);
        ellison.moveTo(Region.TORPOR);
        t.game().reconcile();
        t.playFirstUsableAction(t.alice(), alanAdv, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        // Bob's Prince casts 2 votes AGAINST; Ellison in torpor burns 1 blood to force Bob's Prince to vote FOR!
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        int votesForBeforeEllison = ref.effectiveVotesFor();
        assertThat(ref.effectiveVotesAgainst()).isEqualTo(2);
        t.passReferendumImpulse(t.bob());

        assertThat(isProvidedUsable(t, ellison, "200417:force_prince_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200417:force_prince_votes", t.alice(), ellison,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince),
                CardTestHarness.Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(ellison.blood()).isEqualTo(1);
        assertThat(ref.effectiveVotesFor()).isEqualTo(votesForBeforeEllison + 2);
        assertThat(ref.effectiveVotesAgainst()).isZero();
        assertThat(isProvidedUsable(t, ellison, "200417:force_prince_votes", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Negative check placed last: Angelo cannot employ a retainer (blocked before announcement)
        angelo.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(aliceTasha, angelo)).isEmpty();
        assertThatThrownBy(() -> t.playCardAction(t.alice(), aliceTasha, 0, angelo))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Angelo");
    }

    @Test
    void erlikFleurdumalHartmutHelenaBaseAndAdvWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView erlik = t.spawnVampire(t.alice(), "200434", 10);
        CardView fleurdumal = t.spawnVampire(t.alice(), "200470", 8);
        CardView hartmut = t.spawnVampire(t.alice(), "200575", 10);
        CardView helena = t.spawnVampire(t.alice(), "200586", 10);
        CardView helenaAdv = t.spawnVampire(t.alice(), "200587", 10);

        CardView uncHarbinger = t.spawnUncontrolled(t.alice(), VAMP_HARBINGER, 0);
        CardView aliceAncilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView aliceTelepathic = t.spawnHandCard(t.alice(), CARD_TELEPATHIC_MIS);
        CardView aliceDeflection = t.spawnHandCard(t.alice(), CARD_DEFLECTION);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobDemon = t.spawnAlly(t.bob(), CARD_SUCCUBUS, 3);
        t.game().reconcile();

        // Erlik (200434): +1 hand size (7 -> 8) and distribute up to 5 blood to uncontrolled Harbingers of Skulls
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        erlik.set(Attributes.ERLIK_ENTER_PLAY_PENDING, true);
        t.enterMinionPhase(t.alice());
        assertThat(isProvidedUsable(t, erlik, "200434:enter_play_distribute", t.alice())).isTrue();
        t.playAction(t.alice(), "200434:enter_play_distribute", t.alice(), erlik,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncHarbinger),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "3"));
        assertThat(erlik.blood()).isEqualTo(7);
        assertThat(uncHarbinger.blood()).isEqualTo(3);

        t.playAction(t.alice(), "200434:enter_play_distribute", t.alice(), erlik,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncHarbinger),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));
        assertThat(erlik.blood()).isEqualTo(5);
        assertThat(uncHarbinger.blood()).isEqualTo(5);
        assertThat(isProvidedUsable(t, erlik, "200434:enter_play_distribute", t.alice())).isFalse();

        // Fleurdumal (200470): when blocked, burn 1 blood before range to force opposing controller open hand
        CombatView fleurCombat = t.startCombatAtStep(fleurdumal, bobSabbat, CombatStep.BEFORE_RANGE, t.alice());
        fleurCombat.set(Attributes.COMBAT_FROM_BLOCK, true);
        int fleurBloodBefore = fleurdumal.blood();
        assertThat(isProvidedUsable(t, fleurdumal, "200470:open_hand_combat", t.alice())).isTrue();
        t.playAction(t.alice(), "200470:open_hand_combat", t.alice(), fleurdumal);
        assertThat(fleurdumal.blood()).isEqualTo(fleurBloodBefore - 1);
        assertThat(fleurCombat.optionalBoolean(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, false)).isTrue();
        assertThat(isProvidedUsable(t, fleurdumal, "200470:open_hand_combat", t.alice())).isFalse();
        fleurCombat.enterEndOfCombat();
        t.finishCombat();

        // Hartmut Stover (200575): vampires casting votes AGAINST his referendum burn 1 blood; discard phase burn Edge for +1 pool
        t.playFirstUsableAction(t.alice(), hartmut, aliceAncilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int princeBloodBeforeVote = bobPrince.blood();
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.AGAINST, 2);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(bobPrince.blood()).isEqualTo(princeBloodBeforeVote - 1);

        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        int alicePoolBeforeEdge = t.alice().pool();
        assertThat(isProvidedUsable(t, hartmut, "200575:discard_edge_pool", t.alice())).isTrue();
        t.playAction(t.alice(), "200575:discard_edge_pool", t.alice(), hartmut);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeEdge + 1);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        // Helena (ADV) (200587): no blood cost for [aus]/[dom] reactions; MERGED +1 [dai]/[obt] & immune to demon damage
        CardCostCalculator.EffectiveCost ausCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), aliceTelepathic.card(), aliceTelepathic, GameActionType.REACTION,
                        helenaAdv, t.alice(), null, 1, 0, 0, 0));
        CardCostCalculator.EffectiveCost domCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), aliceDeflection.card(), aliceDeflection, GameActionType.REACTION,
                        helenaAdv, t.alice(), null, 1, 0, 0, 0));
        assertThat(ausCost.bloodCost()).isZero();
        assertThat(domCost.bloodCost()).isZero();

        assertThat(helenaAdv.enumValue(Disciplines.DAIMOINON, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(helenaAdv.enumValue(Disciplines.OBTENEBRATION, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.NONE);

        helenaAdv.set(Attributes.MERGED, true);
        assertThat(helenaAdv.enumValue(Disciplines.DAIMOINON, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(helenaAdv.enumValue(Disciplines.OBTENEBRATION, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        CombatView demonCombat = t.startStandaloneCombat(bobDemon, helenaAdv);
        demonCombat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(demonCombat.nextDamageSequence())
                .targetMinionId(helenaAdv.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobDemon.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        assertThat(demonCombat.pendingDamagePackets()).isEmpty();
        demonCombat.enterEndOfCombat();
        t.finishCombat();

        // Helena (200586): locked & ready burns 1 blood to wake for blocking / [aus] reactions
        t.enterMinionPhase(t.bob());
        helena.set(Attributes.LOCKED, true);
        int helenaBloodBefore = helena.blood();
        t.declareBleed(t.bob(), bobSabbat);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "200586:wake_aus", helena, helena);
        assertThat(helena.blood()).isEqualTo(helenaBloodBefore - 1);
        assertThat(CardRequirements.isAwakeForCurrentAction().test(t.game(), helena)).isTrue();
        t.declareBlock(t.alice(), helena);
        t.passActionImpulseTo(t.bob());
        t.declareBlocked(t.bob());
        t.passActionImpulse(t.alice());
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void iraJaraJesseAndMarcelWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ira = t.spawnVampire(t.alice(), "200639", 7);
        CardView jara = t.spawnVampire(t.alice(), "200677", 7);
        CardView jesse = t.spawnVampire(t.alice(), "200698", 5);
        CardView marcel = t.spawnVampire(t.alice(), "200909", 9);

        CardView aliceGehenna = t.spawnHandCard(t.alice(), CARD_GEHENNA_EVENT);
        CardView aliceTelepathic = t.spawnHandCard(t.alice(), CARD_TELEPATHIC_MIS);
        // Fill Alice's hand to 7 cards (effectiveHandSize) and populate 2 library cards for Ira's draw/discard test
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);

        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobAncilla = t.spawnHandCard(t.bob(), CARD_ANCILLA_EMP);
        CardView bobHandCard = t.spawnHandCard(t.bob(), CARD_MAGNUM);
        CardView bobAshCard = t.spawnHandCard(t.bob(), CARD_BARRENS);
        bobAshCard.moveTo(Region.ASH_HEAP);
        t.game().reconcile();

        // Jara Drory (200677): unlock phase free random peek, then optional burn 1 blood to swap with predator's ash heap
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        jara.set(CryptCardsJ.JARA_FORCED_HAND_CARD, bobHandCard.id());
        int jaraBloodBefore = jara.blood();
        assertThat(isProvidedUsable(t, jara, "200677:unlock_look_predator", t.alice())).isTrue();
        t.playAction(t.alice(), "200677:unlock_look_predator", t.alice(), jara);
        assertThat(jara.blood()).isEqualTo(jaraBloodBefore);
        assertThat(isProvidedUsable(t, jara, "200677:unlock_swap_predator", t.alice())).isTrue();
        t.playAction(t.alice(), "200677:unlock_swap_predator", t.alice(), jara,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobAshCard));
        assertThat(jara.blood()).isEqualTo(jaraBloodBefore - 1);
        assertThat(bobHandCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobAshCard.region()).isEqualTo(Region.HAND);
        assertThat(isProvidedUsable(t, jara, "200677:unlock_swap_predator", t.alice())).isFalse();

        // Jesse Menks (200698) & Marcel de Breau (200909): playing Gehenna Event unlocks Jesse & grants Marcel +1 pool (with Edge)
        t.enterDiscardPhase(t.alice());
        jesse.set(Attributes.LOCKED, true);
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        int alicePoolBeforeMarcel = t.alice().pool();
        t.playFirstUsableAction(t.alice(), t.alice(), aliceGehenna);
        assertThat(jesse.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(isProvidedUsable(t, marcel, "200909:gehenna_edge_pool", t.alice())).isTrue();
        t.playAction(t.alice(), "200909:gehenna_edge_pool", t.alice(), marcel);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBeforeMarcel + 1);
        assertThat(isProvidedUsable(t, marcel, "200909:gehenna_edge_pool", t.alice())).isFalse();

        // Ira Rivers (200639): +1 intercept vs political actions + draw 1 extra card & discard down after playing [aus] card
        t.enterMinionPhase(t.bob());
        // Refill Alice's hand to 7 cards (effective hand size) so Ira's extra draw exceeds hand size and discards 1
        while (t.alice().hand().size() < t.alice().effectiveHandSize()) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        t.playFirstUsableAction(t.bob(), bobPrince, bobAncilla);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), bobPrince, ira))
                .isEqualTo(1);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), ira);
        t.currentAction().set(Attributes.STEALTH, 2);
        t.passActionImpulseTo(t.alice());

        int libBeforeIra = t.alice().library().size();
        int ashBeforeIra = t.alice().ashHeap().size();
        t.playFirstUsableAction(t.alice(), ira, aliceTelepathic);
        assertThat(ira.optionalBoolean(CryptCardsHtoI.IRA_EXTRA_DRAW_READY, false)).isTrue();
        assertThat(isProvidedUsable(t, ira, "200639:aus_extra_draw", t.alice())).isTrue();

        t.playAction(t.alice(), "200639:aus_extra_draw", t.alice(), ira);
        assertThat(t.alice().library().size()).isLessThan(libBeforeIra);
        t.discardDownToHandSize(t.alice());
        assertThat(t.alice().hand().size()).isEqualTo(t.alice().effectiveHandSize());
        assertThat(t.alice().ashHeap().size()).isGreaterThan(ashBeforeIra);
        assertThat(isProvidedUsable(t, ira, "200639:aus_extra_draw", t.alice())).isFalse();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
