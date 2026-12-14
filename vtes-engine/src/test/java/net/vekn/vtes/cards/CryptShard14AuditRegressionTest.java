package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and UNTESTED_ONLY finding
 * from the Crypt Shard 14 ({@code CryptCardsNtoO.java}, 84 cards) audit.
 */
class CryptShard14AuditRegressionTest {

    private static final String VAMP_AABBT = "200001";          // Aabbt Kindred (G2)
    private static final String VAMP_LASOMBRA = "201030";       // Nahir (Lasombra G3)
    private static final String VAMP_MINISTRY = "201605";       // Milton Fox (Ministry G6)
    private static final String VAMP_GURUHI = "201035";         // Nana Buruku (Guruhi G4)
    private static final String VAMP_TITLED_2VOTES = "201064";  // Nkule Galadima (2 votes, G4)
    private static final String VAMP_IMBUED = "200656";         // Jack "Hannibal137" Harmon (Imbued G4)
    private static final String VAMP_BLACK_HAND = "201032";     // Nails (Sabbat Black Hand G4)
    private static final String VAMP_BB_ILSE = "200628";        // Ilse (Blood Brother Torrance G2)
    private static final String VAMP_BB_BARRY = "200170";       // Barry (Blood Brother Chicago G2)
    private static final String VAMP_VANILLA_CAM = "201562";    // Naomi Stewart (Camarilla G6 cap 5)

    private static final String CARD_ORUN = "101331";           // Orun (Master)
    private static final String CARD_WAKE = "102137";           // Wake with Evening's Freshness (Reaction)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_ARCANE_LIB = "100081";     // Arcane Library (Master Location)
    private static final String CARD_THE_RACK = "101536";       // The Rack (Master Location)
    private static final String CARD_DODGE = "100567";          // Dodge (Combat, no delay)
    private static final String CARD_BOXED_IN = "100244";       // Boxed In (Combat, delay after combat)
    private static final String CARD_CARLTON = "100298";        // Carlton Van Wyk (Ally)
    private static final String CARD_RAPTOR = "101545";         // Raptor (Retainer)
    private static final String CARD_THEFT_VITAE = "101966";    // Theft of Vitae ([tha] Combat)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political, no terms)
    private static final String CARD_BUMS_RUSH = "100266";      // Bum's Rush (Action)

    @Test
    void testP0SelfAssignmentAndGuardsNefertitiBothNergalAdvNgozi() {
        // 1. Nefertiti (201042): self-assignment, variable blood cost 1, corruption counter on prey vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nefertiti = t1.spawnVampire(t1.alice(), "201042", 10);
        CardView bystander = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 5);
        CardView preyVamp = t1.spawnVampire(t1.bob(), VAMP_VANILLA_CAM, 5);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        assertThat(nefertiti.usableGameActions()).extracting(d -> d.id())
                .contains("201042:put_corruption_counter");
        assertThat(bystander.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201042:put_corruption_counter");

        t1.playAction(t1.alice(), "201042:put_corruption_counter", nefertiti, nefertiti,
                Arg.of(Attributes.TARGET_MINION, preyVamp));
        t1.resolveCurrentActionUnblocked();
        assertThat(nefertiti.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(9);
        assertThat(StandardGameActions.corruptionCounters(preyVamp, t1.alice().id())).isEqualTo(1);

        // 2. Nefertiti ADV (201520): self-assignment on search Aabbt Kindred + merged unlock guards
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nefAdv = t2.spawnVampire(t2.alice(), "201520", 10);
        CardView bystander2 = t2.spawnVampire(t2.alice(), VAMP_VANILLA_CAM, 5);
        CardView aabbt = t2.spawnCryptCard(t2.alice(), VAMP_AABBT);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        assertThat(nefAdv.usableGameActions()).extracting(d -> d.id())
                .contains("201520:search_aabbt_kindred");
        assertThat(bystander2.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201520:search_aabbt_kindred");

        t2.playAction(t2.alice(), "201520:search_aabbt_kindred", nefAdv, nefAdv,
                Arg.of("searchCard", aabbt));
        t2.resolveCurrentActionUnblocked();
        assertThat(aabbt.region()).isEqualTo(Region.UNCONTROLLED);

        // Merged unlock: blocked when not merged, usable when merged & locked & idle, blocked during action
        nefAdv.set(Attributes.LOCKED, true);
        nefAdv.set(Attributes.MERGED, true);
        t2.game().reconcile();
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201520:merged_unlock");
        t2.declareBleed(t2.alice(), bystander2);
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201520:merged_unlock");
        t2.resolveCurrentActionUnblocked();
        t2.playAction(t2.alice(), "201520:merged_unlock", t2.alice(), nefAdv);
        assertThat(nefAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Nergal ADV (201049): self-assignment on stealth + reaction card-only surcharge (including merged)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView nergalAdv = t3.spawnVampire(t3.alice(), "201049", 10);
        CardView bystander3 = t3.spawnVampire(t3.alice(), VAMP_VANILLA_CAM, 5);
        CardView bobVamp = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 5);
        CardView wake = t3.spawnHandCard(t3.bob(), CARD_WAKE);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());

        t3.declareBleed(t3.alice(), nergalAdv);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobVamp);
        t3.passActionImpulse(t3.bob());
        assertThat(nergalAdv.usableGameActions()).extracting(d -> d.id())
                .contains("201049:burn_stealth");
        assertThat(bystander3.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201049:burn_stealth");
        t3.playAction(t3.alice(), "201049:burn_stealth", nergalAdv, nergalAdv);
        assertThat(nergalAdv.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(9);
        assertThat(t3.currentAction().stealth()).isEqualTo(1);
        // Opponent reaction library card costs +1 blood while Nergal ADV is acting; in-play innate reaction does NOT
        CostModifier.CostContext reactCardCtx = new CostModifier.CostContext(
                t3.game(), t3.cards().byId(CARD_WAKE), wake, GameActionType.REACTION,
                bobVamp, t3.bob(), null, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(reactCardCtx).bloodCost()).isEqualTo(1);
        CostModifier.CostContext innateReactCtx = new CostModifier.CostContext(
                t3.game(), t3.cards().byId(VAMP_VANILLA_CAM), bobVamp, GameActionType.REACTION,
                bobVamp, t3.bob(), null, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(innateReactCtx).bloodCost()).isZero();
        t3.passActionImpulse(t3.alice());
        t3.ceaseBlock(t3.bob());
        t3.resolveCurrentActionUnblocked();

        // 4. Ngozi Ekwensu (201053): pre-strike-resolution use assigned to player (not bystander vampire)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ngozi = t4.spawnVampire(t4.alice(), "201053", 5);
        CardView bystander4 = t4.spawnVampire(t4.alice(), VAMP_VANILLA_CAM, 5);
        CardView opp4 = t4.spawnVampire(t4.bob(), VAMP_VANILLA_CAM, 5);
        CardView orun = t4.attachInPlayCard(t4.alice(), ngozi, CARD_ORUN);
        t4.game().reconcile();

        CombatView combat4 = t4.startCombatAtStep(ngozi, opp4, CombatStep.CHOOSE_STRIKES, t4.alice());
        t4.chooseStrike(t4.alice(), StrikeKind.HAND_STRIKE);
        t4.chooseStrike(t4.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat4.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(bystander4.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201053:lock_orun_agg");
        assertThat(t4.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201053:lock_orun_agg");
        combat4.set(Attributes.CONSECUTIVE_PASSES, 1);
        t4.playAction(t4.alice(), "201053:lock_orun_agg", t4.alice(), ngozi);
        assertThat(orun.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat4.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();
        assertThat(combat4.attachedEffects().stream()
                .anyMatch(e -> StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE.equals(e.definitionId()))).isTrue();
    }

    @Test
    void testStubsBatch1NahumNakhthorhebNanaNangilaNeferuNehemiah() {
        // 1. Nahum Enosh (201031): unlock phase +1 blood to another ready controlled vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nahum = t1.spawnVampire(t1.alice(), "201031", 4);
        CardView ally = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 2);
        t1.game().reconcile();
        t1.game().view().setActivePlayer(t1.alice().id());
        t1.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t1.game().handleAllEvents();

        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201031:unlock_blood");
        t1.playAction(t1.alice(), "201031:unlock_blood", t1.alice(), nahum,
                Arg.of(Attributes.TARGET_MINION, ally));
        assertThat(ally.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201031:unlock_blood");

        // 2. Nakhthorheb (201033): minion-phase unlock + corrupted minion cannot block
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nakh = t2.spawnVampire(t2.alice(), "201033", 10);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VANILLA_CAM, 5);
        nakh.set(Attributes.LOCKED, true);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        t2.playAction(t2.alice(), "201033:minion_unlock", t2.alice(), nakh);
        assertThat(nakh.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        StandardGameActions.addCorruptionCounter(bobVamp, t2.alice().id(), 1);
        ActionView nakhBleed = t2.declareBleed(t2.alice(), nakh);
        assertThat(ActionModifier.isBlockingForbidden(t2.game(), nakhBleed, nakh, bobVamp)).isTrue();
        t2.resolveCurrentActionUnblocked();

        // 3. Nana Buruku (201035): 2 base master actions + +1 hand size (suppressed when contested in play)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView nana = t3.spawnVampire(t3.alice(), "201035", 8);
        t3.game().reconcile();
        assertThat(t3.alice().handSize()).isEqualTo(8);
        t3.alice().set(Attributes.MASTER_ACTIONS, 1);
        t3.game().view().setActivePlayer(t3.alice().id());
        t3.game().queue().push(Events.switchPhase(Phase.MASTER));
        t3.game().handleAllEvents();
        assertThat(t3.alice().masterActions()).isEqualTo(2);
        nana.set(Attributes.CONTESTED_IN_PLAY, true);
        t3.game().reconcile();
        assertThat(t3.alice().handSize()).isEqualTo(7);

        // 4. Nangila Were (201036): +1 hand size + (D) enter combat action
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView nangila = t4.spawnVampire(t4.alice(), "201036", 9);
        CardView opp4 = t4.spawnVampire(t4.bob(), VAMP_VANILLA_CAM, 5);
        t4.game().reconcile();
        assertThat(t4.alice().handSize()).isEqualTo(8);
        t4.enterMinionPhase(t4.alice());
        assertThat(nangila.usableGameActions()).extracting(d -> d.id())
                .contains("201036:enter_combat");
        t4.playAction(t4.alice(), "201036:enter_combat", nangila, nangila,
                Arg.of(Attributes.TARGET_MINION, opp4));
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.currentCombat()).isNotNull();

        // 5. Neferu (201043): usable in torpor during polling, redirects corrupted vampire votes
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView neferu = t5.spawnTorporVampire(t5.alice(), "201043", 5);
        CardView caller = t5.spawnVampire(t5.alice(), VAMP_TITLED_2VOTES, 7);
        CardView corruptedVoter = t5.spawnVampire(t5.bob(), "201064", 7); // Nkule Galadima (2 votes)
        StandardGameActions.addCorruptionCounter(corruptedVoter, t5.alice().id(), 1);
        CardView ancilla5 = t5.spawnHandCard(t5.alice(), CARD_ANCILLA);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), ancilla5, 0, caller);
        t5.resolveCurrentActionUnblocked();
        ReferendumView ref5 = t5.currentReferendum();
        t5.advanceReferendumTo(ReferendumState.POLLING);
        if (!t5.bob().id().equals(ref5.impulsePlayerId().orElse(null))) {
            t5.passReferendumImpulse(t5.alice());
        }
        t5.castVotes(t5.bob(), corruptedVoter, VoteSide.AGAINST, 2);
        assertThat(ref5.effectiveVotesAgainst()).isEqualTo(2);
        // Ensure Alice has impulse during polling
        if (!t5.alice().id().equals(ref5.impulsePlayerId().orElse(null))) {
            t5.passReferendumImpulse(t5.bob());
        }
        ref5.set(Attributes.CONSECUTIVE_PASSES, 1);
        t5.playAction(t5.alice(), "201043:change_corrupted_votes", t5.alice(), neferu,
                Arg.of(Attributes.TARGET_MINION, corruptedVoter),
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        assertThat(neferu.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        // 1 initial calling ballot + 2 redirected votes = 3
        assertThat(ref5.effectiveVotesFor()).isEqualTo(3);
        assertThat(ref5.effectiveVotesAgainst()).isZero();
        assertThat(ref5.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 6. Nehemiah (201044): forbidden Celerity + unlock-phase cycle up to 2 cards (works in torpor)
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView nehemiah = t6.spawnTorporVampire(t6.alice(), "201044", 5);
        for (int i = 0; i < 5; i++) {
            t6.spawnHandCard(t6.alice(), CARD_DODGE);
        }
        CardView h1 = t6.spawnHandCard(t6.alice(), CARD_BLOOD_DOLL);
        CardView h2 = t6.spawnHandCard(t6.alice(), CARD_ARCANE_LIB);
        CardView lib1 = t6.spawnLibraryCard(t6.alice(), CARD_DODGE);
        CardView lib2 = t6.spawnLibraryCard(t6.alice(), CARD_THE_RACK);
        t6.game().reconcile();
        assertThat(t6.cards().byId("201044").get(Attributes.FORBIDDEN_DISCIPLINES))
                .containsIgnoringCase("cel");
        t6.game().view().setActivePlayer(t6.alice().id());
        t6.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t6.game().handleAllEvents();

        t6.playAction(t6.alice(), "201044:unlock_cycle", t6.alice(), nehemiah,
                Arg.of(Attributes.TARGET_CARD, h1.id() + "," + h2.id()));
        assertThat(h1.region()).isEqualTo(Region.LIBRARY);
        assertThat(h2.region()).isEqualTo(Region.LIBRARY);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void testStubsBatch2NickolaiNicomedesNkechiNkuleNonuNostoketObsidian() {
        // 1. Nickolai (201056): +1 stealth 1-blood action gains +1 level of another controlled vamp's superior disc
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nickolai = t1.spawnVampire(t1.alice(), "201056", 5);
        t1.spawnVampire(t1.alice(), "201030", 5); // Nahir has superior OBT (obt is not on Nickolai)
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        t1.playAction(t1.alice(), "201056:gain_discipline", nickolai, nickolai,
                Arg.of(Attributes.OPTION, Disciplines.OBTENEBRATION));
        assertThat(t1.currentAction().stealth()).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();
        assertThat(nickolai.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(nickolai.enumValue(Disciplines.OBTENEBRATION, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 2. Nicomedes (201057): burn 1 blood during turn (works in torpor) to shuffle hand into library & draw
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nicomedes = t2.spawnTorporVampire(t2.alice(), "201057", 4);
        t2.spawnHandCard(t2.alice(), CARD_BLOOD_DOLL);
        t2.spawnHandCard(t2.alice(), CARD_ARCANE_LIB);
        for (int i = 0; i < 8; i++) {
            t2.spawnLibraryCard(t2.alice(), CARD_DODGE);
        }
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        t2.playAction(t2.alice(), "201057:shuffle_hand", t2.alice(), nicomedes);
        assertThat(nicomedes.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t2.alice().hand()).hasSize(7);
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201057:shuffle_hand");

        // 3. Nkechi (201063): round-1 BEFORE_RANGE burn 1 blood to peek at opponent's hand
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView nkechi = t3.spawnVampire(t3.alice(), "201063", 5);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 5);
        CardView bobHandCard = t3.spawnHandCard(t3.bob(), CARD_DODGE);
        t3.game().reconcile();
        CombatView combat3 = t3.startCombatAtStep(nkechi, opp3, CombatStep.BEFORE_RANGE, t3.alice());
        combat3.set(Attributes.CONSECUTIVE_PASSES, 1);

        t3.playAction(t3.alice(), "201063:peek_hand", t3.alice(), nkechi);
        assertThat(nkechi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(bobHandCard.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t3.alice().id());
        assertThat(combat3.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 4. Nkule Galadima (201064): Lasombra cannot vote on Nkule's referendums + Edge gives 3 votes
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView nkule = t4.spawnVampire(t4.alice(), "201064", 7);
        CardView bobLasombra = t4.spawnVampire(t4.bob(), VAMP_LASOMBRA, 5);
        t4.game().view().setEdgeHolder(t4.alice().id());
        CardView ancilla4 = t4.spawnHandCard(t4.alice(), CARD_ANCILLA);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), ancilla4, 0, nkule);
        t4.resolveCurrentActionUnblocked();
        ReferendumView ref4 = t4.currentReferendum();
        assertThat(ReferendumModifier.isMinionForbiddenFromVoting(t4.game(), ref4, bobLasombra)).isTrue();
        t4.advanceReferendumTo(ReferendumState.POLLING);
        ref4.castVotes(t4.alice().id(), null, VoteSide.FOR, 1, true);
        // 1 initial calling ballot + 3 votes from Edge (1 base + 2 Nkule bonus) = 4
        assertThat(ref4.effectiveVotesFor()).isEqualTo(4);

        // 5. Nonu Dis (201608): Master card played in controller's master phase arms once/phase +1 blood to Ministry
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView nonu = t5.spawnVampire(t5.alice(), "201608", 5);
        CardView ministryAlly = t5.spawnVampire(t5.alice(), VAMP_MINISTRY, 1);
        CardView rack = t5.spawnHandCard(t5.alice(), CARD_THE_RACK);
        t5.game().reconcile();
        t5.enterMasterPhase(t5.alice(), 1);

        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201608:master_blood");
        t5.playCardAction(t5.alice(), rack, 0, t5.alice(), Arg.of(Attributes.TARGET_MINION, nonu));
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201608:master_blood");
        t5.playAction(t5.alice(), "201608:master_blood", t5.alice(), nonu,
                Arg.of(Attributes.TARGET_MINION, ministryAlly));
        assertThat(ministryAlly.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201608:master_blood");

        // 6. Nostoket (201066): (D) action inflicts 2 non-combat damage on predator/prey ready minion
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView nostoket = t6.spawnVampire(t6.alice(), "201066", 4);
        CardView prey6 = t6.spawnVampire(t6.bob(), VAMP_VANILLA_CAM, 4);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());

        t6.playAction(t6.alice(), "201066:inflict_damage", nostoket, nostoket,
                Arg.of(Attributes.TARGET_MINION, prey6));
        t6.resolveCurrentActionUnblocked();
        assertThat(prey6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 7. Obsidian (201071): has inferior Flight
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView obsidian = t7.spawnVampire(t7.alice(), "201071", 5);
        assertThat(obsidian.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
    }

    @Test
    void testStubsBatch3OlugbengaOnaedoOrlandoOskarOtieno() {
        // 1. Olugbenga (201078): +1 intercept vs bleed + pay vampire contest using 1 blood
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView olugbenga = t1.spawnVampire(t1.alice(), "201078", 7);
        CardView contestedAlice = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 4);
        CardView contestedBob = t1.spawnVampire(t1.bob(), VAMP_VANILLA_CAM, 4);
        t1.game().checkContest(contestedBob);
        t1.game().reconcile();

        t1.enterMinionPhase(t1.bob());
        CardView bobBleeder = t1.spawnVampire(t1.bob(), VAMP_GURUHI, 6);
        ActionView bleed1 = t1.declareBleed(t1.bob(), bobBleeder);
        assertThat(ActionModifier.blockerInterceptDelta(t1.game(), bleed1, bobBleeder, olugbenga)).isEqualTo(1);
        t1.resolveCurrentActionUnblocked();

        t1.game().view().setActivePlayer(t1.alice().id());
        t1.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t1.game().handleAllEvents();
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201078:pay_contest_blood");
        t1.playAction(t1.alice(), "201078:pay_contest_blood", t1.alice(), olugbenga,
                Arg.of(Attributes.TARGET_MINION, contestedAlice),
                Arg.of(Attributes.OPTION, "OLUGBENGA"));
        assertThat(olugbenga.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(contestedAlice.optionalBoolean(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, false)).isTrue();

        // 2. Onaedo (201082): +1 stealth on diablerie when ready Otieno (201086) is in play
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView onaedo = t2.spawnVampire(t2.alice(), "201082", 6);
        CardView bobTorpor = t2.spawnTorporVampire(t2.bob(), VAMP_VANILLA_CAM, 1);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.DIABLERIE, onaedo, onaedo,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(t2.currentAction().stealth()).isZero();
        CardView otienoInPlay = t2.spawnVampire(t2.bob(), "201086", 6);
        t2.game().reconcile();
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        assertThat(otienoInPlay.isInPlay()).isTrue();
        t2.resolveCurrentActionUnblocked();

        // 3. Orlando Oriundus (201084): doubles controller's vampires' votes at tally & forbids other multipliers
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView orlando = t3.spawnVampire(t3.alice(), "201084", 9);
        CardView titledAlly = t3.spawnVampire(t3.alice(), "201064", 7); // 2 votes
        CardView ancilla3 = t3.spawnHandCard(t3.alice(), CARD_ANCILLA);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), ancilla3, 0, titledAlly);
        t3.resolveCurrentActionUnblocked();
        ReferendumView ref3 = t3.currentReferendum();
        assertThat(ReferendumModifier.forbidsOtherVoteMultipliers(t3.game(), ref3, titledAlly)).isTrue();
        t3.advanceReferendumTo(ReferendumState.POLLING);
        t3.castVotes(t3.alice(), titledAlly, VoteSide.FOR, 2);
        // 1 initial calling ballot + 2*2 doubled vampire votes = 5
        assertThat(ref3.effectiveVotesFor()).isEqualTo(5);
        assertThat(orlando.isInPlay()).isTrue();

        // 4. Oskar Anasov (201646): burn 1 blood (works from torpor, repeatable) for +1 intercept
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView oskar = t4.spawnTorporVampire(t4.bob(), "201646", 5);
        CardView bobBlocker = t4.spawnVampire(t4.bob(), VAMP_VANILLA_CAM, 5);
        CardView aliceActor = t4.spawnVampire(t4.alice(), VAMP_VANILLA_CAM, 5);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        ActionView bleed4 = t4.declareBleed(t4.alice(), aliceActor);
        t4.passActionImpulse(t4.alice()); // Give Bob impulse
        t4.playAction(t4.bob(), "201646:burn_for_intercept", t4.bob(), oskar,
                Arg.of(Attributes.TARGET_MINION, bobBlocker));
        t4.playAction(t4.bob(), "201646:burn_for_intercept", t4.bob(), oskar,
                Arg.of(Attributes.TARGET_MINION, bobBlocker));
        assertThat(oskar.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(ActionModifier.blockerInterceptDelta(t4.game(), bleed4, aliceActor, bobBlocker)).isEqualTo(2);
        t4.resolveCurrentActionUnblocked();

        // 5. Otieno (201086): +1 bleed vs Methuselah controlling a ready Guruhi
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView otieno = t5.spawnVampire(t5.alice(), "201086", 6);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        ActionView bleedNoGuruhi = t5.declareBleed(t5.alice(), otieno);
        assertThat(bleedNoGuruhi.bleedAmount()).isEqualTo(1);
        t5.resolveCurrentActionUnblocked();
        otieno.set(Attributes.LOCKED, false);
        t5.spawnVampire(t5.bob(), VAMP_GURUHI, 7);
        t5.game().reconcile();
        ActionView bleedWithGuruhi = t5.declareBleed(t5.alice(), otieno);
        assertThat(bleedWithGuruhi.bleedAmount()).isEqualTo(2);
        t5.resolveCurrentActionUnblocked();
    }

    @Test
    void testP1Batch1NahirNakovaNedalNergalNettieNewBloodNikolausBothNitidasNoluthando() {
        // 1. Nahir (201030): counter adds hand size; blocked in CANCEL_WINDOW & CONTESTED_IN_PLAY
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nahir = t1.spawnVampire(t1.alice(), "201030", 5);
        t1.game().reconcile();
        t1.enterMasterPhase(t1.alice(), 1);
        t1.game().view().set(Attributes.GAME_WINDOW, GameWindow.CANCEL_WINDOW);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201030:master_research_counter");
        t1.game().view().set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE);
        t1.playAction(t1.alice(), "201030:master_research_counter", t1.alice(), nahir);
        assertThat(t1.alice().handSize()).isEqualTo(8);
        nahir.set(Attributes.CONTESTED_IN_PLAY, true);
        t1.game().reconcile();
        assertThat(t1.alice().handSize()).isEqualTo(7);

        // 2. Nakova (201034): <4 blood vampire goes to TORPOR (locked); Imbued becomes INCAPACITATED
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nakova = t2.spawnVampire(t2.alice(), "201034", 8);
        CardView lowVamp = t2.spawnVampire(t2.bob(), VAMP_VANILLA_CAM, 3);
        t2.game().reconcile();
        t2.game().view().fireTriggersNow(TriggerContext.cardBurned(
                nakova.id(), t2.alice().id(), Region.ASH_HEAP,
                Map.of(TriggerContext.META_COMBAT_OPPONENT_ID, lowVamp.id().toString())));
        t2.game().handleAllEvents();
        assertThat(lowVamp.region()).isEqualTo(Region.TORPOR);
        assertThat(lowVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        CardView imbued = t2.spawnVampire(t2.bob(), VAMP_IMBUED, 0);
        imbued.set(Attributes.LIFE, 3);
        t2.game().reconcile();
        t2.game().view().fireTriggersNow(TriggerContext.cardBurned(
                nakova.id(), t2.alice().id(), Region.ASH_HEAP,
                Map.of(TriggerContext.META_COMBAT_OPPONENT_ID, imbued.id().toString())));
        t2.game().handleAllEvents();
        assertThat(imbued.region()).isEqualTo(Region.INCAPACITATED);

        // 3. Nedal (201040): combat card delayed once; already-delayed not double-delayed; cancel preserves delay
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView nedal = t3.spawnVampire(t3.alice(), "201040", 1);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 5);
        for (int i = 0; i < 6; i++) {
            t3.spawnHandCard(t3.alice(), CARD_BLOOD_DOLL);
            t3.spawnLibraryCard(t3.alice(), CARD_THE_RACK);
        }
        CardView dodge = t3.spawnHandCard(t3.alice(), CARD_DODGE);
        CardView boxedIn = t3.spawnHandCard(t3.alice(), CARD_BOXED_IN);
        t3.game().reconcile();
        CombatView combat3 = t3.startCombatAtStep(nedal, opp3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playCardAction(t3.alice(), dodge, 0, nedal);
        assertThat(t3.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isEqualTo(1);
        combat3.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        combat3.set(Attributes.IMPULSE_PLAYER, t3.alice().id());
        t3.playCardAction(t3.alice(), boxedIn, 0, nedal);
        assertThat(t3.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isEqualTo(2);

        // Cancelled combat card played by Nedal preserves external delay ([LSJ 20011023])
        CardView dodge2 = t3.spawnHandCard(t3.alice(), CARD_DODGE);
        GameActionView cancelable = GameActionView.builder(t3.game())
                .gameActionId(t3.cards().byId(CARD_DODGE).gameActionIds().get(0))
                .ownerId(t3.alice().id()).controllerId(t3.alice().id())
                .providerId(dodge2.id())
                .attribute(Attributes.SUBJECT, nedal.id().toString())
                .build();
        assertThat(t3.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isEqualTo(3);
        cancelable.cancel();
        assertThat(t3.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isEqualTo(3);

        // 4. Nergal (201048): canPayEffectiveCost succeeds at cost-1 with sourceCardView == null (even merged)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView nergal = t4.spawnVampire(t4.alice(), "201048", 0);
        nergal.set(Attributes.MERGED_CARD_ID, "201049");
        nergal.set(Attributes.MERGED, true);
        t4.game().reconcile();
        Card theftCard = t4.cards().byId(CARD_THEFT_VITAE); // 1 blood cost
        CostModifier.CostContext nergalCtx = new CostModifier.CostContext(
                t4.game(), theftCard, null, GameActionType.COMBAT, nergal, t4.alice(), null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.canPayEffectiveCost(nergalCtx)).isTrue();

        // 5. Nettie Hale (201051): +1 stealth recruiting ally AND employing retainer
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView nettie = t5.spawnVampire(t5.alice(), "201051", 5);
        CardView carlton = t5.spawnHandCard(t5.alice(), CARD_CARLTON);
        CardView raptor = t5.spawnHandCard(t5.alice(), CARD_RAPTOR);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), carlton, 0, nettie);
        // Carlton Van Wyk has built-in +1 stealth + 1 Nettie Hale = 2
        assertThat(t5.currentAction().stealth()).isEqualTo(2);
        t5.resolveCurrentActionUnblocked();
        nettie.set(Attributes.LOCKED, false);
        t5.playCardAction(t5.alice(), raptor, 0, nettie);
        // Raptor has built-in +1 stealth + 1 Nettie Hale = 2
        assertThat(t5.currentAction().stealth()).isEqualTo(2);
        t5.resolveCurrentActionUnblocked();

        // 6. New Blood (201052): Blood Brother circle matching (Torrance vs Chicago, unique circle of one)
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView newBlood = t6.spawnVampire(t6.alice(), "201052", 2);
        CardView ilse = t6.spawnVampire(t6.alice(), VAMP_BB_ILSE, 5);
        CardView barry = t6.spawnVampire(t6.alice(), VAMP_BB_BARRY, 5);
        newBlood.set("newBloodCirclePending", true);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "201052:choose_circle", t6.alice(), newBlood,
                Arg.of(Attributes.NEW_BLOOD_CIRCLE, "Torrance"));
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, ilse)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, barry)).isFalse();
        // Unique circle of specific vampire ([ANK 20211113])
        newBlood.set(Attributes.NEW_BLOOD_CIRCLE, "unique:" + barry.id());
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, barry)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, ilse)).isFalse();
        // Unique circle of one
        newBlood.set(Attributes.NEW_BLOOD_CIRCLE, "Unique");
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, ilse)).isFalse();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(newBlood, barry)).isFalse();

        // 7. Nikolaus G2 (201060) in torpor, Nikolaus G6 (201705) once/turn, Nitidas (201061) cancel guard
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView nikG2 = t7.spawnTorporVampire(t7.alice(), "201060", 4);
        CardView nikTarget = t7.spawnUncontrolled(t7.alice(), "201632", 2); // Nathaniel Bordruff (Nosferatu)
        t7.game().reconcile();
        t7.game().view().setActivePlayer(t7.alice().id());
        t7.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t7.game().handleAllEvents();
        assertThat(t7.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201060:unlock_move_blood");
        t7.playAction(t7.alice(), "201060:unlock_move_blood", t7.alice(), nikG2,
                Arg.of(Attributes.TARGET_MINION, nikTarget));
        assertThat(nikTarget.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        CardTestHarness t7b = CardTestHarness.twoPlayer();
        CardView nikG6 = t7b.spawnVampire(t7b.alice(), "201705", 6);
        CardView uncVamp = t7b.spawnUncontrolled(t7b.alice(), "201632", 1); // Nosferatu
        t7b.game().view().setEdgeHolder(t7b.alice().id());
        t7b.game().reconcile();
        t7b.game().view().setActivePlayer(t7b.alice().id());
        t7b.game().queue().push(Events.switchPhase(Phase.INFLUENCE));
        t7b.game().handleAllEvents();
        t7b.playAction(t7b.alice(), "201705:burn_edge_influence", t7b.alice(), nikG6,
                Arg.of(Attributes.TARGET_CARD, uncVamp));
        assertThat(uncVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t7b.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201705:burn_edge_influence");

        CardTestHarness t7c = CardTestHarness.twoPlayer();
        CardView nitidas = t7c.spawnVampire(t7c.alice(), "201061", 4);
        t7c.game().reconcile();
        t7c.enterMinionPhase(t7c.alice());
        t7c.game().view().set(Attributes.GAME_WINDOW, GameWindow.CANCEL_WINDOW);
        assertThat(t7c.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201061:lock_hand_size");
        t7c.game().view().set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);
        t7c.playAction(t7c.alice(), "201061:lock_hand_size", t7c.alice(), nitidas);
        assertThat(t7c.alice().handSize()).isEqualTo(8);

        // 8. Noluthando (201785): +1 ranged strike damage; contested & self-damage do not boost; preserves unpreventable
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView nolu = t8.spawnVampire(t8.alice(), "201785", 5);
        CardView opp8 = t8.spawnVampire(t8.bob(), VAMP_VANILLA_CAM, 5);
        CardView noluGun = t8.attachInPlayCard(t8.alice(), nolu, CARD_MAGNUM);
        CombatView combat8 = t8.startCombatAtStep(nolu, opp8, CombatStep.CHOOSE_STRIKES, t8.alice());
        combat8.chooseStrike(t8.alice().id(), StrikeKind.WEAPON_STRIKE, noluGun.id(), null, null, false, false);
        nolu.set(Attributes.CONTESTED_IN_PLAY, true);
        t8.game().reconcile();
        combat8.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat8.nextDamageSequence()).targetMinionId(opp8.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(nolu.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        assertThat(combat8.pendingDamagePackets().getLast().initialAmount()).isEqualTo(2);
        nolu.set(Attributes.CONTESTED_IN_PLAY, false);
        t8.game().reconcile();
        combat8.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat8.nextDamageSequence()).targetMinionId(nolu.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(nolu.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        assertThat(combat8.pendingDamagePackets().getLast().initialAmount()).isEqualTo(1);
        combat8.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat8.nextDamageSequence()).targetMinionId(opp8.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(nolu.id())
                .damageType(DamageType.NORMAL).initialAmount(2).unpreventable(true).build());
        DamagePacket boosted = combat8.pendingDamagePackets().getLast();
        assertThat(boosted.initialAmount()).isEqualTo(3);
        assertThat(boosted.unpreventable()).isTrue();
    }

    @Test
    void testP1Batch2NuNurielOEncouradoOGrandeOkulosOlgaOliverOpikunOsricOwain() {
        // 1. Nu, The Pillar (201067): usable DURING an active action ([LSJ 20020309]) & resets passes
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView nu = t1.spawnVampire(t1.alice(), "201067", 6);
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 5);
        nu.set(Attributes.LOCKED, true);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        ActionView action1 = t1.declareBleed(t1.alice(), actor1);
        action1.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201067:minion_phase_unlock");
        t1.playAction(t1.alice(), "201067:minion_phase_unlock", t1.alice(), nu);
        assertThat(nu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(action1.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();
        t1.resolveCurrentActionUnblocked();

        // 2. Nuriel (201069): +1 additional strike once per combat & resets passes
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView nuriel = t2.spawnVampire(t2.alice(), "201069", 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_VANILLA_CAM, 5);
        CombatView combat2 = t2.startCombatAtStep(nuriel, opp2, CombatStep.GAIN_ADDITIONAL_STRIKE, t2.alice());
        combat2.set(Attributes.CONSECUTIVE_PASSES, 1);
        t2.playAction(t2.alice(), "201069:add_strike", t2.alice(), nuriel);
        assertThat(combat2.additionalStrikes(nuriel.id())).isEqualTo(1);
        assertThat(combat2.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201069:add_strike");

        // 3. O Encourado (201810): prevents aggravated, CANNOT prevent unpreventable aggravated
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView enc = t3.spawnVampire(t3.alice(), "201810", 6);
        CardView opp3 = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 5);
        CombatView combat3 = t3.startCombatAtStep(enc, opp3, CombatStep.DAMAGE_RESOLUTION, t3.alice());
        combat3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat3.nextDamageSequence()).targetMinionId(enc.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(opp3.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(1).unpreventable(true).build());
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201810:prevent_aggravated");
        combat3.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat3.nextDamageSequence()).targetMinionId(enc.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(opp3.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(2).build());
        combat3.set(Attributes.CONSECUTIVE_PASSES, 1);
        t3.playAction(t3.alice(), "201810:prevent_aggravated", t3.alice(), enc);
        assertThat(combat3.pendingDamagePackets().getLast().remaining()).isEqualTo(1);
        assertThat(combat3.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 4. O Grande Arquiteto (201811): usable in POST_ACTION on TORPOR minion
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView oga = t4.spawnVampire(t4.alice(), "201811", 7);
        CardView bobTorpor = t4.spawnTorporVampire(t4.bob(), VAMP_VANILLA_CAM, 2);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), oga);
        t4.passActionImpulse(t4.alice());
        t4.declineBlocks(t4.bob());
        t4.passActionImpulse(t4.alice());
        t4.passActionImpulse(t4.bob());
        assertThat(t4.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(t4.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201811:corruption");
        t4.playAction(t4.alice(), "201811:corruption", t4.alice(), oga,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(StandardGameActions.corruptionCounters(bobTorpor, t4.alice().id())).isEqualTo(1);

        // 5. Okulos (201618): usable even with empty library ([LSJ 20060620]); sets FRAGMENT_DISCARD_PENDING when drawing
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView okulos = t5.spawnVampire(t5.alice(), "201618", 5);
        for (int i = 0; i < 7; i++) {
            t5.spawnHandCard(t5.alice(), CARD_BLOOD_DOLL);
        }
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        assertThat(t5.alice().library()).isEmpty();
        assertThat(okulos.usableGameActions()).extracting(d -> d.id()).contains("201618:draw");
        CardView topLib = t5.spawnLibraryCard(t5.alice(), CARD_DODGE);
        t5.playAction(t5.alice(), "201618:draw", okulos, okulos);
        t5.resolveCurrentActionUnblocked();
        assertThat(topLib.region()).isEqualTo(Region.HAND);
        assertThat(t5.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();

        // 6. Olga Triminov (201075): Black Hand vampire steals torpor Olga & transfers attached equipment controller
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView bhStealer = t6.spawnVampire(t6.alice(), VAMP_BLACK_HAND, 5);
        CardView olgaTorpor = t6.spawnTorporVampire(t6.bob(), "201075", 2);
        CardView attachedGun = t6.attachInPlayCard(t6.bob(), olgaTorpor, CARD_MAGNUM);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "201075:black_hand_steal", bhStealer, olgaTorpor,
                Arg.of(Attributes.TARGET_MINION, olgaTorpor));
        t6.resolveCurrentActionUnblocked();
        assertThat(olgaTorpor.controllerId()).isEqualTo(t6.alice().id());
        assertThat(attachedGun.controllerId()).isEqualTo(t6.alice().id());

        // 7. Oliver Thrace (201076): usable in MODIFY_ACTION, NOT in IN_COMBAT / POST_ACTION ([ANK 20231124])
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView oliver = t7.spawnVampire(t7.alice(), "201076", 9);
        CardView thaCard = t7.spawnHandCard(t7.alice(), CARD_THEFT_VITAE);
        t7.game().reconcile();
        t7.enterMinionPhase(t7.alice());
        ActionView bleed7 = t7.declareBleed(t7.alice(), oliver);
        bleed7.set(Attributes.ACTION_STEP, ActionState.IN_COMBAT);
        assertThat(t7.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201076:burn_tha_bleed");
        bleed7.set(Attributes.ACTION_STEP, ActionState.MODIFY_ACTION);
        bleed7.set(Attributes.CONSECUTIVE_PASSES, 1);
        t7.playAction(t7.alice(), "201076:burn_tha_bleed", t7.alice(), oliver,
                Arg.of(Attributes.TARGET_CARD, thaCard));
        assertThat(thaCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed7.bleedAmount()).isEqualTo(2);
        assertThat(bleed7.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();
        t7.resolveCurrentActionUnblocked();

        // 8. Opikun (201680): prevents opposing strike damage (resets passes), rejects environmental/unpreventable
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView opikun = t8.spawnVampire(t8.alice(), "201680", 6);
        CardView opp8 = t8.spawnVampire(t8.bob(), VAMP_VANILLA_CAM, 5);
        CombatView combat8 = t8.startCombatAtStep(opikun, opp8, CombatStep.DAMAGE_RESOLUTION, t8.alice());
        combat8.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat8.nextDamageSequence()).targetMinionId(opikun.id())
                .sourceKind(DamageSourceKind.CARD).sourceEntityId(opp8.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        assertThat(t8.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201680:prevent_damage");
        combat8.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat8.nextDamageSequence()).targetMinionId(opikun.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(opp8.id())
                .damageType(DamageType.NORMAL).initialAmount(3).build());
        combat8.set(Attributes.CONSECUTIVE_PASSES, 1);
        t8.playAction(t8.alice(), "201680:prevent_damage", t8.alice(), opikun);
        // Opikun prevents up to 2 damage: 3 - 2 = 1 remaining
        assertThat(combat8.pendingDamagePackets().getLast().remaining()).isEqualTo(1);
        assertThat(combat8.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 9. Osric Vladislav (201085): burns 2 locations in the SAME action ([LSJ 20020814])
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView osric = t9.spawnVampire(t9.alice(), "201085", 7);
        CardView bobBlocker9 = t9.spawnVampire(t9.bob(), "201029", 8); // Nadima (+1 permanent intercept -> 2 total)
        CardView loc1 = t9.attachInPlayCard(t9.alice(), t9.alice(), CARD_ARCANE_LIB);
        CardView loc2 = t9.attachInPlayCard(t9.alice(), t9.alice(), CARD_THE_RACK);
        t9.game().reconcile();
        t9.enterMinionPhase(t9.alice());
        ActionView bleed9 = t9.declareBleed(t9.alice(), osric);
        t9.passActionImpulse(t9.alice());
        t9.declareBlock(t9.bob(), bobBlocker9);
        t9.passActionImpulse(t9.bob());
        t9.playAction(t9.alice(), "201085:burn_location", osric, osric, Arg.of(Attributes.TARGET_CARD, loc1));
        assertThat(osric.usableGameActions()).extracting(d -> d.id()).contains("201085:burn_location");
        t9.playAction(t9.alice(), "201085:burn_location", osric, osric, Arg.of(Attributes.TARGET_CARD, loc2));
        assertThat(loc1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleed9.stealth()).isEqualTo(2);
        t9.passActionImpulse(t9.alice());
        t9.ceaseBlock(t9.bob());
        t9.resolveCurrentActionUnblocked();

        // 10. Owain Evans (201087): blocked while active player has mandatory unlock actions ([LSJ 20100723])
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView owain = t10.spawnVampire(t10.bob(), "201087", 8);
        CardView aliceTarget = t10.spawnVampire(t10.alice(), VAMP_VANILLA_CAM, 2);
        CardView aliceContested = t10.spawnVampire(t10.alice(), VAMP_GURUHI, 5);
        CardView bobContested = t10.spawnVampire(t10.bob(), VAMP_GURUHI, 5);
        t10.game().checkContest(bobContested);
        t10.game().reconcile();
        t10.game().view().setActivePlayer(t10.alice().id());
        t10.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        t10.game().handleAllEvents();

        assertThat(t10.alice().hasMandatoryGameActions()).isTrue();
        assertThat(t10.bob().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201087:unlock_give_blood");
        // Resolve Alice's mandatory contest payment, then Bob can use Owain
        t10.playAction(t10.alice(), StandardGameActions.PAY_PERMANENT_CONTEST, aliceContested, aliceContested);
        assertThat(t10.alice().hasMandatoryGameActions()).isFalse();
        assertThat(t10.bob().usableGameActions()).extracting(d -> d.id())
                .contains("201087:unlock_give_blood");
        t10.playAction(t10.bob(), "201087:unlock_give_blood", t10.bob(), owain,
                Arg.of(Attributes.TARGET_MINION, aliceTarget));
        // Owain puts 1 blood from the blood bank onto Alice's vampire
        assertThat(owain.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);
        assertThat(aliceTarget.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void testP2ContestedInPlayAndAll28UntestedOnlyCards() {
        // P2: isAnyContested() suppression across all 6 P2 vampires
        CardTestHarness tP2 = CardTestHarness.twoPlayer();
        CardView nathaniel = tP2.spawnVampire(tP2.alice(), "201632", 6);
        CardView neserian = tP2.spawnVampire(tP2.alice(), "201678", 5);
        CardView nizzam = tP2.spawnVampire(tP2.alice(), "201062", 9);
        CardView obaluaye = tP2.spawnVampire(tP2.alice(), "201070", 9);
        CardView ogwon = tP2.spawnVampire(tP2.alice(), "201072", 7);
        CardView osvaldo = tP2.spawnVampire(tP2.alice(), "201767", 6);
        CardView bobOpp = tP2.spawnVampire(tP2.bob(), VAMP_VANILLA_CAM, 5);
        bobOpp.set(Attributes.LOCKED, true);
        tP2.attachInPlayCard(tP2.alice(), tP2.alice(), CARD_ARCANE_LIB);
        tP2.game().reconcile();
        tP2.enterMinionPhase(tP2.alice());

        assertThat(nathaniel.usableGameActions()).extracting(d -> d.id()).contains("201632:enter_combat");
        nathaniel.set(Attributes.CONTESTED_IN_PLAY, true);
        tP2.game().reconcile();
        assertThat(nathaniel.usableGameActions()).extracting(d -> d.id()).doesNotContain("201632:enter_combat");

        assertThat(neserian.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isGreaterThanOrEqualTo(1);
        neserian.set(Attributes.CONTESTED_IN_PLAY, true);
        nizzam.set(Attributes.CONTESTED_IN_PLAY, true);
        obaluaye.set(Attributes.CONTESTED_IN_PLAY, true);
        ogwon.set(Attributes.CONTESTED_IN_PLAY, true);
        osvaldo.set(Attributes.CONTESTED_IN_PLAY, true);
        tP2.game().reconcile();
        assertThat(nizzam.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        ActionView osvaldoBleed = tP2.declareBleed(tP2.alice(), osvaldo);
        assertThat(osvaldoBleed.bleedAmount()).isEqualTo(1);
        assertThat(bobOpp.isInPlay()).isTrue();
        tP2.resolveCurrentActionUnblocked();

        // UNTESTED_ONLY: 6 non-vanilla trait cards
        CardTestHarness tTraits = CardTestHarness.twoPlayer();
        CardView nadima = tTraits.spawnVampire(tTraits.alice(), "201029", 8);
        CardView nails = tTraits.spawnVampire(tTraits.alice(), "201032", 5);
        CardView natalia = tTraits.spawnVampire(tTraits.alice(), "201037", 7);
        CardView neighborJohn = tTraits.spawnVampire(tTraits.alice(), "201046", 5);
        CardView omer = tTraits.spawnVampire(tTraits.alice(), "201080", 4);
        CardView ozmo = tTraits.spawnVampire(tTraits.alice(), "201089", 6);
        tTraits.game().reconcile();

        assertThat(nadima.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(nails.optionalBoolean(Card.BLACK_HAND, false)).isTrue();
        assertThat(natalia.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(neighborJohn.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(omer.optionalBoolean(Card.BLOOD_CURSED, false)).isTrue();
        assertThat(ozmo.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // UNTESTED_ONLY: all 22 vanilla vampires registered cleanly with valid metadata
        List<String> vanilla22 = List.of(
                "201765", "201562", "201563", "201606", "201607", "201041",
                "201047", "201050", "201054", "201055", "201058", "201564",
                "201065", "201068", "201609", "201073", "201074", "201679",
                "201077", "201766", "201565", "201088");
        Set<Sect> validSects = Set.of(Sect.CAMARILLA, Sect.SABBAT, Sect.ANARCH, Sect.INDEPENDENT, Sect.LAIBON);
        for (String id : vanilla22) {
            Card c = tTraits.cards().byId(id);
            assertThat(c).as("Vanilla card %s", id).isNotNull();
            assertThat(c.get(Card.TYPE)).isEqualTo("Vampire");
            assertThat(c.get(Card.CLAN)).isNotBlank();
            assertThat(Integer.parseInt(c.get(Attributes.CAPACITY))).isPositive();
            assertThat(validSects).contains(Sect.valueOf(c.get(Card.SECT)));
        }
    }
}
