package net.vekn.vtes.cards;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.crypt.CryptCardsT;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression tests covering all 71 non-PASS cards audited in Crypt Shard 18
 * ({@link CryptCardsT}: 11 P0, 15 STUB, 20 P1, 5 P2, and 20 UNTESTED_ONLY cards).
 */
class CryptShard18AuditRegressionTest {

    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_MINION_TAP = "101217";
    private static final String CARD_BASTARD_SWORD = "100139";
    private static final String CARD_MAGNUM = "100001";
    private static final String CARD_LEATHER_JACKET = "101081";
    private static final String CARD_CONVICTION = "101557";
    private static final String CARD_RETAINER = "100286";
    private static final String CARD_ALLY_1_LIFE = "100042";
    private static final String CARD_GEHENNA = "100011";
    private static final String CARD_WASH = "102151";
    private static final String CARD_TOY_CHEST_TEST = "102002";
    private static final String CARD_HUNTING_GROUND = "100015"; // Academic Hunting Ground (location)
    private static final String CARD_HAY_RIDE = "100899"; // Sanguinus card
    private static final String CARD_KRC = "101056"; // Kine Resources Contested

    private static final String VAMP_SALUBRI = "201666"; // Aniel (Salubri, cap 6)
    private static final String VAMP_VICTORIA_ASH = "201444"; // Victoria Ash (cap 6)
    private static final String VAMP_IMBUED = "200102"; // Anna "Dictatrix11" Suljic (Imbued, cap 6)
    private static final String VAMP_LAIBON = "200008"; // Abiku (Laibon, cap 6)
    private static final String VAMP_MALKAVIAN = "201532"; // Andi Liu (Malkavian, cap 6)
    private static final String VAMP_SABBAT_CAP2 = "200003"; // Aaron Duggan (Sabbat, cap 2)
    private static final String VAMP_CAM_PRINCE = "201341"; // Tara (Camarilla Prince, cap 6)
    private static final String VAMP_BANU_IND = "201340"; // Tansu Bekir (Independent Banu Haqim, cap 4)
    private static final String VAMP_VENTRUE_CAP5 = "201372"; // Timothy Crowley (Camarilla Prince, cap 7)
    private static final String VAMP_ARCHBISHOP = "201358"; // Terrifisto (Sabbat Archbishop, cap 10)
    private static final String VAMP_INNER_CIRCLE = "201312"; // Stanislava (Inner Circle, cap 11)
    private static final String VAMP_NOSFERATU = "201371"; // Tiberius (Nosferatu, cap 5)

    private static boolean hasUsableAction(View subject, String actionId) {
        return subject.usableGameActions().stream().anyMatch(e -> actionId.equals(e.id()));
    }

    private static void startBleed(CardTestHarness t, PlayerView player, CardView actor) {
        t.playAction(player, StandardGameActions.BLEED, actor, actor);
    }

    private static void blockAction(
            CardTestHarness t, PlayerView actingPlayer, PlayerView blockingPlayer, CardView blocker) {
        t.passActionImpulse(actingPlayer);
        t.declareBlock(blockingPlayer, blocker);
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()
                && guard++ < 10) {
            ActionView act = t.currentAction();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.state() == ActionState.BLOCK_ATTEMPT
                    && imp.equals(actingPlayer.id())
                    && act.intercept() >= act.stealth()) {
                t.declareBlocked(actingPlayer);
            } else {
                t.passActionImpulse(t.player(imp));
            }
        }
    }

    @Test
    void testP0ProvidedToSelfGameActionsAndMetadata() {
        // 1. T.J. (201334): Independent sect + torpor-usable referendum cancel for Camarilla titled caller
        CardTestHarness tjT = CardTestHarness.twoPlayer();
        CardView tj = tjT.spawnVampire(tjT.alice(), "201334", 3);
        CardView camPrince = tjT.spawnVampire(tjT.bob(), VAMP_CAM_PRINCE, 6);
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(tjT.game(), tj)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(tjT.game(), tj)).isFalse();
        tj.moveTo(Region.TORPOR);
        tj.set(Attributes.LOCKED, false); // unlocked in torpor ([LSJ 20011022])
        tjT.game().reconcile();
        ReferendumView tjRef = ReferendumView.builder(tjT.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(tjT.bob().id())
                .callingMinionId(camPrince.id())
                .build();
        tjT.game().view().set(Attributes.CURRENT_REFERENDUM, tjRef.id());
        tjRef.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        tjT.game().reconcile();
        assertThat(hasUsableAction(tjT.alice(), "201334:cancel_referendum")).isTrue();
        tjT.playAction(tjT.alice(), "201334:cancel_referendum", tjT.alice(), tj);
        assertThat(tj.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(tj.blood()).isEqualTo(1);
        assertThat(tjT.game().view().currentReferendum()).isEmpty();

        // T.J. with < 2 blood cannot cancel ([ANK 20200508-2])
        tj.set(Attributes.LOCKED, false);
        ReferendumView tjRef2 = ReferendumView.builder(tjT.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(tjT.bob().id())
                .callingMinionId(camPrince.id())
                .build();
        tjT.game().view().set(Attributes.CURRENT_REFERENDUM, tjRef2.id());
        tjRef2.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        assertThat(hasUsableAction(tjT.alice(), "201334:cancel_referendum")).isFalse();

        // 2. Talbot (201336): .gameAction ownership, Imbued targeting, own-minion exclusion, hand-size replacement
        CardTestHarness talT = CardTestHarness.twoPlayer();
        CardView talbot = talT.spawnVampire(talT.alice(), "201336", 7);
        CardView otherAlice = talT.spawnVampire(talT.alice(), "201571", 5);
        CardView bobImbued = talT.spawnVampire(talT.bob(), VAMP_IMBUED, 4);
        bobImbued.set(Attributes.LIFE, 4);
        CardView masterInHand = talT.spawnHandCard(talT.alice(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 7; i++) {
            talT.spawnHandCard(talT.alice(), CARD_LEATHER_JACKET); // hand size 8 -> after discard = 7 (no draw!)
        }
        talT.spawnLibraryCard(talT.alice(), CARD_MAGNUM);
        talT.enterMinionPhase(talT.alice());
        talT.game().reconcile();
        assertThat(hasUsableAction(talbot, "201336:discard_master_rush")).isTrue();
        assertThat(hasUsableAction(otherAlice, "201336:discard_master_rush")).isFalse();
        int libBefore = talT.alice().library().size();
        talT.playAction(talT.alice(), "201336:discard_master_rush", talbot, talbot,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, masterInHand),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobImbued));
        assertThat(talT.alice().library().size()).isEqualTo(libBefore); // hand >= handSize -> no forced over-draw
        assertThat(talT.currentAction().stealth()).isEqualTo(1);
        talT.resolveCurrentActionUnblocked();
        assertThat(talT.game().view().currentCombat())
                .as("window=%s action=%s ga=%s",
                        talT.game().view().currentWindow(),
                        talT.game().view().currentAction().map(ActionView::state),
                        talT.game().view().currentGameAction().map(g -> g.definition().id()))
                .isPresent();

        // 3 & 4. Tariq base (201344) & ADV (201345): .gameAction ownership, influenceOut cap ([ANK 20190522]),
        // real performVampireMerge ([ANK 20180523]), CANNOT_CALL_BLOOD_HUNT retained, innate strike attached vs Imbued/Ally
        CardTestHarness tarT = CardTestHarness.twoPlayer();
        CardView tariqUnctrl = tarT.spawnUncontrolled(tarT.alice(), "201344", 7);
        CardView bystander = tarT.spawnVampire(tarT.alice(), "201571", 5);
        CardView bobImb = tarT.spawnVampire(tarT.bob(), VAMP_IMBUED, 1);
        bobImb.set(Attributes.LIFE, 1);
        CardView bobAlly = tarT.spawnAlly(tarT.bob(), CARD_ALLY_1_LIFE, 1);
        CardView bobVampTarget = tarT.spawnVampire(tarT.bob(), "201357", 4);
        assertThat(bobVampTarget.isInPlay()).isTrue();
        tarT.enterPhase(tarT.alice(), Phase.INFLUENCE);
        tarT.playAction(tarT.alice(), StandardGameActions.INFLUENCE_OUT, tariqUnctrl, tariqUnctrl);
        // [ANK 20190522]: immediately capped from 7 blood to capacity 3 upon entering play
        assertThat(tariqUnctrl.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3);
        assertThat(tariqUnctrl.blood()).isEqualTo(3);
        tarT.enterMinionPhase(tarT.alice());
        tarT.game().reconcile();
        assertThat(hasUsableAction(tariqUnctrl, "201344:enter_combat")).isTrue();
        assertThat(hasUsableAction(bystander, "201344:enter_combat")).isFalse();

        CardView tariqAdv = tarT.spawnVampire(tarT.alice(), "201345", 3);
        tariqAdv.set(Attributes.SECT, Sect.ANARCH.name()); // pre-merge Anarch status
        StandardMinionLifecycleActions.performVampireMerge(tarT.game(), tariqAdv, tariqUnctrl);
        assertThat(tariqAdv.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(7);
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(tarT.game(), tariqAdv)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(tarT.game(), tariqAdv)).isFalse();
        assertThat(tariqAdv.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()).isTrue();
        // Verify 201345:combat actually attaches to CombatView and incapacitates 1-life Imbued & burns 1-life Ally
        CombatView cImb = tarT.startCombatAtStep(tariqAdv, bobImb, CombatStep.CHOOSE_STRIKES, tarT.alice());
        assertThat(cImb.attachedEffects().stream().anyMatch(e -> "201345:combat".equals(e.definition().id()))).isTrue();
        cImb.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        tarT.chooseStrikeDefinition(tarT.alice(), StrikeKind.SPECIAL, "201345:combat");
        tarT.chooseStrike(tarT.bob(), StrikeKind.NONE);
        tarT.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobImb.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.INCAPACITATED);
        cImb.enterEndOfCombat();
        tarT.finishCombat();

        CombatView cAlly = tarT.startCombatAtStep(tariqAdv, bobAlly, CombatStep.CHOOSE_STRIKES, tarT.alice());
        cAlly.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        tarT.chooseStrikeDefinition(tarT.alice(), StrikeKind.SPECIAL, "201345:combat");
        tarT.chooseStrike(tarT.bob(), StrikeKind.NONE);
        tarT.advanceCombatTo(CombatStep.PRESS);
        assertThat(bobAlly.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        cAlly.enterEndOfCombat();
        tarT.finishCombat();

        // 5. Tereza Rostas (201355): .gameAction ownership
        CardTestHarness terT = CardTestHarness.twoPlayer();
        CardView tereza = terT.spawnVampire(terT.alice(), "201355", 8);
        CardView otherA = terT.spawnVampire(terT.alice(), "201571", 5);
        terT.game().view().setEdgeHolder(terT.bob().id());
        terT.enterMinionPhase(terT.alice());
        terT.game().reconcile();
        assertThat(hasUsableAction(tereza, "201355:steal_edge")).isTrue();
        assertThat(hasUsableAction(otherA, "201355:steal_edge")).isFalse();

        // 6. Terry (201359): innate CombatEffect PressGrant attaches ONLY to Terry
        CardTestHarness terryT = CardTestHarness.twoPlayer();
        CardView terry = terryT.spawnVampire(terryT.alice(), "201359", 5);
        CardView otherAliceT = terryT.spawnVampire(terryT.alice(), "201571", 5);
        CardView bobV = terryT.spawnVampire(terryT.bob(), "201357", 4);
        CombatView cOther = terryT.startStandaloneCombat(otherAliceT, bobV);
        assertThat(cOther.attachedEffects().stream().anyMatch(e -> "201359:combat".equals(e.definition().id()))).isFalse();
        cOther.enterEndOfCombat();
        terryT.finishCombat();
        CombatView cTerry = terryT.startStandaloneCombat(terry, bobV);
        assertThat(cTerry.attachedEffects().stream().anyMatch(e -> "201359:combat".equals(e.definition().id()))).isTrue();
        cTerry.enterEndOfCombat();
        terryT.finishCombat();

        // 7. Themistocles (201361): .gameAction ownership + can burn OWN location
        CardTestHarness themT = CardTestHarness.twoPlayer();
        CardView themistocles = themT.spawnVampire(themT.alice(), "201361", 8);
        CardView otherThem = themT.spawnVampire(themT.alice(), "201571", 5);
        CardView ownLoc = themT.spawnInPlayCard(themT.alice(), CARD_HUNTING_GROUND);
        themT.enterMinionPhase(themT.alice());
        themT.game().reconcile();
        assertThat(hasUsableAction(themistocles, "201361:burn_location")).isTrue();
        assertThat(hasUsableAction(otherThem, "201361:burn_location")).isFalse();
        themT.playAction(themT.alice(), "201361:burn_location", themistocles, themistocles,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ownLoc));
        themT.resolveCurrentActionUnblocked();
        assertThat(ownLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 8. Theo Bell (201362): .gameAction ownership + blood-hunt prevention trigger
        CardTestHarness theoT = CardTestHarness.twoPlayer();
        CardView theo = theoT.spawnVampire(theoT.alice(), "201362", 7);
        CardView prince = theoT.spawnVampire(theoT.alice(), VAMP_CAM_PRINCE, 6);
        CardView bobVictim = theoT.spawnVampire(theoT.bob(), "201357", 4);
        theoT.enterMinionPhase(theoT.alice());
        theoT.game().reconcile();
        assertThat(hasUsableAction(theo, "201362:enter_combat")).isTrue();
        assertThat(hasUsableAction(prince, "201362:enter_combat")).isFalse();
        assertThat(StandardGameActions.startBloodHuntReferendum(theoT.game(), theo, theoT.alice().id(), bobVictim))
                .isNull();

        // 9. Theron (201364): .gameAction ownership + replaces original clan (not additive!)
        CardTestHarness thrT = CardTestHarness.twoPlayer();
        CardView theron = thrT.spawnVampire(thrT.alice(), "201364", 8);
        CardView otherThr = thrT.spawnVampire(thrT.alice(), "201571", 5);
        CardView bobSab2 = thrT.spawnVampire(thrT.bob(), VAMP_SABBAT_CAP2, 2); // Lasombra cap 2
        thrT.enterMinionPhase(thrT.alice());
        thrT.game().reconcile();
        assertThat(hasUsableAction(theron, "201364:put_derangement")).isTrue();
        assertThat(hasUsableAction(otherThr, "201364:put_derangement")).isFalse();
        bobSab2.set(CryptCardsT.THERON_DERANGEMENT_COUNTERS, 2);
        assertThat(CardRequirements.hasClan("Malkavian antitribu").test(thrT.game(), bobSab2)).isTrue();
        assertThat(CardRequirements.hasClan("Lasombra").test(thrT.game(), bobSab2)).isFalse();

        // 10. Thomas Steed, The Angry (201367): .gameAction ownership
        CardTestHarness steedT = CardTestHarness.twoPlayer();
        CardView steed = steedT.spawnVampire(steedT.alice(), "201367", 4);
        CardView otherSteed = steedT.spawnVampire(steedT.alice(), "201571", 5);
        steedT.spawnLibraryCard(steedT.alice(), CARD_BASTARD_SWORD);
        steedT.enterMinionPhase(steedT.alice());
        steedT.game().reconcile();
        assertThat(hasUsableAction(steed, "201367:search_melee_weapon")).isTrue();
        assertThat(hasUsableAction(otherSteed, "201367:search_melee_weapon")).isFalse();

        // 11. Thomasso Ghiberti (201369): Sect.INDEPENDENT + unlock-phase Laibon blood transfer
        CardTestHarness thomT = CardTestHarness.twoPlayer();
        CardView thomasso = thomT.spawnVampire(thomT.alice(), "201369", 2);
        CardView laibon = thomT.spawnVampire(thomT.alice(), VAMP_LAIBON, 5);
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(thomT.game(), thomasso)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.LAIBON).test(thomT.game(), thomasso)).isFalse();
        thomT.enterUnlockPhase(thomT.alice());
        thomT.game().reconcile();
        assertThat(hasUsableAction(thomT.alice(), "201369:unlock_laibon_blood")).isTrue();
        thomT.playAction(thomT.alice(), "201369:unlock_laibon_blood", thomT.alice(), thomasso,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, laibon));
        assertThat(laibon.blood()).isEqualTo(4);
        assertThat(thomasso.blood()).isEqualTo(3);
        assertThat(hasUsableAction(thomT.alice(), "201369:unlock_laibon_blood")).isFalse();
    }

    @Test
    void testStubCardsPart1() {
        // 1. Tanginé (201339): Salubri strike restriction + directed 1-damage action vs minion & retainer
        CardTestHarness tanT = CardTestHarness.twoPlayer();
        CardView tangine = tanT.spawnVampire(tanT.alice(), "201339", 7);
        CardView salubri = tanT.spawnVampire(tanT.bob(), VAMP_SALUBRI, 6);
        CardView nonSalubri = tanT.spawnVampire(tanT.bob(), "201357", 4);
        CardView retainer = tanT.spawnInPlayCard(tanT.bob(), CARD_RETAINER);
        retainer.set(Attributes.LIFE, 1);
        nonSalubri.attachView(retainer);
        CombatView cSal = tanT.startStandaloneCombat(tangine, salubri);
        assertThat(CombatModifier.strikeDeclarationProhibitionReason(
                tanT.game(), cSal, tangine,
                new StrikeCandidate(StrikeKind.HAND_STRIKE, null, null, null, false, Set.of(CombatRange.CLOSE))))
                .isPresent();
        assertThat(CombatModifier.strikeDeclarationProhibitionReason(
                tanT.game(), cSal, tangine,
                new StrikeCandidate(StrikeKind.DODGE, null, null, null, false, Set.of(CombatRange.CLOSE, CombatRange.LONG))))
                .isEmpty();
        cSal.enterEndOfCombat();
        tanT.finishCombat();

        tanT.enterMinionPhase(tanT.alice());
        tanT.game().reconcile();
        assertThat(hasUsableAction(tangine, "201339:inflict_damage")).isTrue();
        tanT.playAction(tanT.alice(), "201339:inflict_damage", tangine, tangine,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, retainer));
        tanT.resolveCurrentActionUnblocked();
        assertThat(retainer.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 2. Tarautas (201342): Blood Doll & Minion Tap cost +1 pool while ready
        CardTestHarness tauT = CardTestHarness.twoPlayer();
        CardView tarautas = tauT.spawnVampire(tauT.alice(), "201342", 4);
        Card bloodDoll = tauT.game().cards().byId(CARD_BLOOD_DOLL);
        Card minionTap = tauT.game().cards().byId(CARD_MINION_TAP);
        CostModifier.CostContext bdCtx = new CostModifier.CostContext(
                tauT.game(), bloodDoll, null, GameActionType.MASTER, null, tauT.bob(), null, 0, 0, 0, 0, 0, 0);
        CostModifier.CostContext mtCtx = new CostModifier.CostContext(
                tauT.game(), minionTap, null, GameActionType.MASTER, null, tauT.bob(), null, 0, 0, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(bdCtx).poolCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(mtCtx).poolCost()).isEqualTo(1);
        tarautas.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(bdCtx).poolCost()).isEqualTo(0);

        // 3. Tatiana Stepanova, Alastor (201348): playAsClan Brujah & Gangrel
        CardTestHarness tatT = CardTestHarness.twoPlayer();
        CardView tatiana = tatT.spawnVampire(tatT.alice(), "201348", 7);
        assertThat(CardRequirements.meetsClanRequirement("Brujah").test(tatT.game(), tatiana)).isTrue();
        assertThat(CardRequirements.meetsClanRequirement("Gangrel").test(tatT.game(), tatiana)).isTrue();
        assertThat(CardRequirements.meetsClanRequirement("Ventrue").test(tatT.game(), tatiana)).isFalse();

        // 4. Tears, The Dark Pierrot (201351): blocked bleed burns 1 blood before combat begins; hunt does not
        CardTestHarness tearT = CardTestHarness.twoPlayer();
        CardView tears = tearT.spawnVampire(tearT.alice(), "201351", 6);
        CardView bobBlocker = tearT.spawnVampire(tearT.bob(), "201357", 4);
        tearT.enterMinionPhase(tearT.alice());
        startBleed(tearT, tearT.alice(), tears);
        blockAction(tearT, tearT.alice(), tearT.bob(), bobBlocker);
        assertThat(tears.blood()).isEqualTo(5);
        tearT.currentCombat().enterEndOfCombat();
        tearT.finishCombat();

        // 5. Tegyrius, Vizier (G6) (201654): +2 votes while Victoria Ash is in controller's ready region
        CardTestHarness teg6T = CardTestHarness.twoPlayer();
        CardView teg6 = teg6T.spawnVampire(teg6T.alice(), "201654", 10);
        ReferendumView ref6 = ReferendumView.builder(teg6T.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(teg6T.alice().id())
                .callingMinionId(teg6.id())
                .build();
        teg6T.game().view().set(Attributes.CURRENT_REFERENDUM, ref6.id());
        assertThat(ref6.totalVotesForMinion(teg6)).isEqualTo(2); // base VOTES_2
        CardView victoria = teg6T.spawnVampire(teg6T.alice(), VAMP_VICTORIA_ASH, 6);
        assertThat(ref6.totalVotesForMinion(teg6)).isEqualTo(4); // VOTES_2 + 2
        victoria.moveTo(Region.TORPOR);
        assertThat(ref6.totalVotesForMinion(teg6)).isEqualTo(2);

        // 6. Terrifisto (201358): post-tally burn 1 blood -> 2 damage to ready vampire who voted against
        CardTestHarness terrT = CardTestHarness.twoPlayer();
        CardView terrifisto = terrT.spawnVampire(terrT.alice(), "201358", 10);
        CardView bobVoter = terrT.spawnVampire(terrT.bob(), VAMP_CAM_PRINCE, 6);
        ReferendumView terrRef = ReferendumView.builder(terrT.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(terrT.alice().id())
                .callingMinionId(terrifisto.id())
                .build();
        terrT.game().view().set(Attributes.CURRENT_REFERENDUM, terrRef.id());
        terrRef.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        terrRef.set(Attributes.IMPULSE_PLAYER, terrT.bob().id());
        terrRef.castVotes(terrT.bob().id(), bobVoter.id(), VoteSide.AGAINST, 2, false);
        terrRef.enterPostReferendum();
        terrT.game().reconcile();
        assertThat(hasUsableAction(terrifisto, "201358:post_tally_damage")).isTrue();
        terrT.playAction(terrT.alice(), "201358:post_tally_damage", terrifisto, terrifisto,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVoter));
        assertThat(terrifisto.blood()).isEqualTo(9);
        assertThat(bobVoter.blood()).isEqualTo(4); // 2 damage inflicted
        assertThat(hasUsableAction(terrifisto, "201358:post_tally_damage")).isFalse();

        // 7. Theo Bell (G6) (201613): enter combat with a minion as a D action
        CardTestHarness theo6T = CardTestHarness.twoPlayer();
        CardView theo6 = theo6T.spawnVampire(theo6T.alice(), "201613", 8);
        CardView bobM = theo6T.spawnVampire(theo6T.bob(), "201357", 4);
        theo6T.enterMinionPhase(theo6T.alice());
        theo6T.game().reconcile();
        assertThat(hasUsableAction(theo6, "201613:enter_combat")).isTrue();
        theo6T.playAction(theo6T.alice(), "201613:enter_combat", theo6, theo6,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobM));
        theo6T.resolveCurrentActionUnblocked();
        assertThat(theo6T.game().view().currentCombat()).isPresent();

        // 8. Thucimia (201370): +1 hand size passive + bleed -2 hand size until next unlock for +1 bleed
        CardTestHarness thuT = CardTestHarness.twoPlayer();
        CardView thucimia = thuT.spawnVampire(thuT.alice(), "201370", 10);
        assertThat(thuT.alice().handSize()).isEqualTo(8);
        thuT.enterMinionPhase(thuT.alice());
        startBleed(thuT, thuT.alice(), thucimia);
        int baseBleed = thuT.currentAction().bleedAmount();
        thuT.playAction(thuT.alice(), "201370:bleed_hand_size_boost", thuT.alice(), thucimia);
        assertThat(thuT.currentAction().bleedAmount()).isEqualTo(baseBleed + 1);
        assertThat(thuT.alice().handSize()).isEqualTo(6);
        thuT.resolveCurrentActionUnblocked();
        thuT.enterUnlockPhase(thuT.alice());
        assertThat(thuT.alice().handSize()).isEqualTo(8);
    }

    @Test
    void testStubCardsPart2() {
        // 1. Titus Camille (201374): steal equipment from prey's minion
        CardTestHarness titT = CardTestHarness.twoPlayer();
        CardView titus = titT.spawnVampire(titT.alice(), "201374", 8);
        CardView bobMinion = titT.spawnVampire(titT.bob(), "201357", 4);
        CardView magnum = titT.spawnInPlayCard(titT.bob(), CARD_MAGNUM);
        bobMinion.attachView(magnum);
        titT.enterMinionPhase(titT.alice());
        titT.game().reconcile();
        assertThat(hasUsableAction(titus, "201374:steal_equipment")).isTrue();
        titT.playAction(titT.alice(), "201374:steal_equipment", titus, titus,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, magnum));
        titT.resolveCurrentActionUnblocked();
        assertThat(magnum.attachedToId()).contains(titus.id());
        assertThat(magnum.controllerId()).isEqualTo(titT.alice().id());

        // 2. Toby (201376): usable locked AND in torpor AND out of turn for acting anarch before resolution
        CardTestHarness tobyT = CardTestHarness.twoPlayer();
        CardView toby = tobyT.spawnVampire(tobyT.alice(), "201376", 5);
        CardView bobAnarch = tobyT.spawnVampire(tobyT.bob(), "201689", 3); // Trung Chau Pham (Anarch)
        toby.moveTo(Region.TORPOR);
        toby.set(Attributes.LOCKED, true);
        tobyT.enterMinionPhase(tobyT.bob());
        startBleed(tobyT, tobyT.bob(), bobAnarch);
        tobyT.game().reconcile();
        assertThat(hasUsableAction(tobyT.alice(), "201376:anarch_bleed_boost")).isTrue();
        int bleedBefore = tobyT.currentAction().bleedAmount();
        tobyT.playAction(tobyT.alice(), "201376:anarch_bleed_boost", tobyT.alice(), toby);
        assertThat(toby.blood()).isEqualTo(4);
        assertThat(tobyT.currentAction().bleedAmount()).isEqualTo(bleedBefore + 1);

        // 3. Tomaine (201379): prey +1 hand size when Tomaine ready and prey controls ready Sabbat vampire
        CardTestHarness tomT = CardTestHarness.twoPlayer();
        CardView tomaine = tomT.spawnVampire(tomT.alice(), "201379", 6);
        assertThat(tomT.bob().handSize()).isEqualTo(7);
        CardView bobSabbat = tomT.spawnVampire(tomT.bob(), "201357", 4);
        assertThat(tomT.bob().handSize()).isEqualTo(8);
        tomaine.moveTo(Region.TORPOR);
        assertThat(tomT.bob().handSize()).isEqualTo(7);
        assertThat(bobSabbat.isInPlay()).isTrue();

        // 4. Topaz (201382): equip from hand -> look at prey hand & swap equipment (bypassing cost/reqs)
        CardTestHarness topT = CardTestHarness.twoPlayer();
        CardView topaz = topT.spawnVampire(topT.alice(), "201382", 7);
        CardView origEquip = topT.spawnHandCard(topT.alice(), CARD_LEATHER_JACKET);
        CardView preyMagnum = topT.spawnHandCard(topT.bob(), CARD_MAGNUM);
        topT.spawnLibraryCard(topT.bob(), CARD_BLOOD_DOLL);
        // Simulate equip from hand (also covers Concealed Weapon non-normal HAND -> IN_PLAY equip)
        origEquip.moveTo(Region.IN_PLAY);
        topaz.attachView(origEquip);
        topT.game().reconcile();
        assertThat(hasUsableAction(topT.alice(), "201382:prey_equip_swap")).isTrue();
        topT.playAction(topT.alice(), "201382:prey_equip_swap", topT.alice(), topaz,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, preyMagnum));
        assertThat(origEquip.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(preyMagnum.attachedToId()).contains(topaz.id());
        assertThat(preyMagnum.controllerId()).isEqualTo(topT.alice().id());

        // 5. Travis "Traveler72" Miller (201386): +1 stealth burn announced conviction -> +2 blood to uncontrolled imbued
        CardTestHarness travT = CardTestHarness.twoPlayer();
        CardView travis = travT.spawnVampire(travT.alice(), "201386", 5);
        travis.set(Attributes.LIFE, 5);
        CardView conv = travT.spawnInPlayCard(travT.alice(), CARD_CONVICTION);
        travis.attachView(conv);
        CardView unctrlImb = travT.spawnUncontrolled(travT.alice(), VAMP_IMBUED, 1);
        travT.enterMinionPhase(travT.alice());
        travT.game().reconcile();
        assertThat(hasUsableAction(travis, "201386:transfer_blood_uncontrolled_imbued")).isTrue();
        travT.playAction(travT.alice(), "201386:transfer_blood_uncontrolled_imbued", travis, travis,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, conv),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, unctrlImb));
        assertThat(travT.currentAction().stealth()).isEqualTo(1);
        travT.resolveCurrentActionUnblocked();
        assertThat(conv.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(unctrlImb.blood()).isEqualTo(3);

        // 6. Troglodytia (201387): after any Methuselah plays Master card, may look at hand ([ANK 20180512])
        CardTestHarness trogT = CardTestHarness.twoPlayer();
        CardView trog = trogT.spawnVampire(trogT.alice(), "201387", 10);
        CardView bobMaster = trogT.spawnHandCard(trogT.bob(), CARD_BLOOD_DOLL);
        CardView bobHandCard = trogT.spawnHandCard(trogT.bob(), CARD_MAGNUM);
        trogT.game().reconcile();
        trogT.game().view().fireTriggersNow(TriggerContext.cardPlayed(
                bobMaster.id(), CARD_BLOOD_DOLL, trogT.bob().id(), trogT.bob().id(), null,
                "master_play", GameActionType.MASTER));
        assertThat(hasUsableAction(trogT.alice(), "201387:peek_master_hand")).isTrue();
        trogT.playAction(trogT.alice(), "201387:peek_master_hand", trogT.alice(), trog);
        assertThat(trog.optionalString(Attributes.TROGLODYTIA_PEEKED_HAND).orElse(""))
                .contains(bobHandCard.id().toString());
        assertThat(trog.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(trogT.alice().id());
        // Verify Wash reference card exists
        assertThat(trogT.game().cards().byId(CARD_WASH)).isNotNull();

        // 7. Tryphosa (201390): Malkavian bleeds get +1 stealth & +1 blood cost only on success ([PIB 20121031])
        CardTestHarness tryT = CardTestHarness.twoPlayer();
        CardView tryphosa = tryT.spawnVampire(tryT.alice(), "201390", 10);
        CardView bobMalk = tryT.spawnVampire(tryT.bob(), VAMP_MALKAVIAN, 6);
        tryT.enterMinionPhase(tryT.bob());
        startBleed(tryT, tryT.bob(), bobMalk);
        assertThat(tryT.currentAction().stealth()).isEqualTo(1);
        int bobMalkBloodBefore = bobMalk.blood();
        tryT.resolveCurrentActionUnblocked();
        assertThat(bobMalk.blood()).isEqualTo(bobMalkBloodBefore - 1);
        // Blocked bleed does NOT pay the extra blood ([PIB 20121031])
        bobMalk.set(Attributes.LOCKED, false);
        int bloodBeforeBlocked = bobMalk.blood();
        startBleed(tryT, tryT.bob(), bobMalk);
        tryphosa.set(Attributes.INTERCEPT, 2);
        blockAction(tryT, tryT.bob(), tryT.alice(), tryphosa);
        assertThat(bobMalk.blood()).isEqualTo(bloodBeforeBlocked);
    }

    @Test
    void testP1AndP2CardsBatch1() {
        // Tabitha Fisk (201335): suppressed guard + actual Archbishop check
        CardTestHarness tabT = CardTestHarness.twoPlayer();
        CardView tabitha = tabT.spawnVampire(tabT.alice(), "201335", 2);
        CardView arch = tabT.spawnVampire(tabT.alice(), VAMP_ARCHBISHOP, 8);
        tabT.enterUnlockPhase(tabT.alice());
        tabT.game().reconcile();
        assertThat(hasUsableAction(tabT.alice(), "201335:unlock_archbishop_blood")).isTrue();
        tabitha.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(hasUsableAction(tabT.alice(), "201335:unlock_archbishop_blood")).isFalse();
        assertThat(arch.isInPlay()).isTrue();

        // Talley, The Hound (201337): +1 intercept when TARGET_MINION_2 is another controlled minion ([RTR 20080808])
        CardTestHarness talleyT = CardTestHarness.twoPlayer();
        CardView talley = talleyT.spawnVampire(talleyT.bob(), "201337", 6);
        CardView otherBob = talleyT.spawnVampire(talleyT.bob(), "201357", 4);
        CardView aliceActor = talleyT.spawnVampire(talleyT.alice(), "201571", 5);
        talleyT.enterMinionPhase(talleyT.alice());
        startBleed(talleyT, talleyT.alice(), aliceActor);
        ActionView act = talleyT.currentAction();
        act.set(Attributes.TARGET_MINION_2, otherBob.id());
        assertThat(ActionModifier.blockerInterceptDelta(talleyT.game(), act, aliceActor, talley)).isEqualTo(1);

        // Tarbaby Jack (201343): transfer bonus skipped when contested-in-play
        CardTestHarness tbT = CardTestHarness.twoPlayer();
        CardView tarbaby = tbT.spawnVampire(tbT.alice(), "201343", 8);
        assertThat(StandardTriggers.permanentInfluenceTransferBonus(tbT.game(), tbT.alice())).isEqualTo(1);
        tarbaby.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(StandardTriggers.permanentInfluenceTransferBonus(tbT.game(), tbT.alice())).isEqualTo(0);

        // Tegyrius G2 (201352): non-additive Camarilla override + self usable
        CardTestHarness teg2T = CardTestHarness.twoPlayer();
        CardView teg2 = teg2T.spawnVampire(teg2T.alice(), "201352", 9);
        CardView banu = teg2T.spawnVampire(teg2T.alice(), VAMP_BANU_IND, 4);
        teg2T.enterMinionPhase(teg2T.alice());
        teg2T.game().reconcile();
        assertThat(hasUsableAction(teg2, "201352:put_allegiance")).isTrue();
        banu.set(CryptCardsT.TEGYRIUS_ALLEGIANCE_COUNTERS, 1);
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(teg2T.game(), banu)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(teg2T.game(), banu)).isFalse();
        assertThat(CardRequirements.hasNotSect(Sect.CAMARILLA).test(teg2T.game(), banu)).isFalse();

        // Tegyrius ADV (201353): once per referendum, AUTO_PASSED rejected, self usable, merged Justicar loses title off-sect
        CardTestHarness tegAdvT = CardTestHarness.twoPlayer();
        CardView tegAdv = tegAdvT.spawnVampire(tegAdvT.alice(), "201353", 9);
        tegAdv.set(Attributes.MERGED, true);
        assertThat(tegAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.JUSTICAR);
        ReferendumView refAdv = ReferendumView.builder(tegAdvT.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(tegAdvT.alice().id())
                .callingMinionId(tegAdv.id())
                .build();
        tegAdvT.game().view().set(Attributes.CURRENT_REFERENDUM, refAdv.id());
        refAdv.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        refAdv.set(Attributes.IMPULSE_PLAYER, tegAdvT.alice().id());
        tegAdvT.game().reconcile();
        assertThat(hasUsableAction(tegAdv, "201353:camarilla_banu_vote")).isTrue();
        tegAdvT.playAction(tegAdvT.alice(), "201353:camarilla_banu_vote", tegAdv, tegAdv);
        assertThat(hasUsableAction(tegAdv, "201353:camarilla_banu_vote")).isFalse(); // once per referendum!
        tegAdv.set(Attributes.SECT, Sect.ANARCH.name());
        assertThat(tegAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // Terrell Harding (201356): target leaving ready before resolution skips steal
        CardTestHarness terrellT = CardTestHarness.twoPlayer();
        CardView terrell = terrellT.spawnVampire(terrellT.alice(), "201356", 5);
        CardView bobYoung = terrellT.spawnVampire(terrellT.bob(), "201357", 4);
        terrellT.enterMinionPhase(terrellT.alice());
        terrellT.playAction(terrellT.alice(), "201356:steal_blood_younger", terrell, terrell,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobYoung));
        bobYoung.moveTo(Region.TORPOR);
        terrellT.resolveCurrentActionUnblocked();
        assertThat(terrell.blood()).isEqualTo(5);

        // Theo Bell ADV (201363): canceled referendum sends caller to torpor
        CardTestHarness theoAdvT = CardTestHarness.twoPlayer();
        CardView ic = theoAdvT.spawnVampire(theoAdvT.alice(), VAMP_INNER_CIRCLE, 11);
        CardView bobTheoAdv = theoAdvT.spawnVampire(theoAdvT.bob(), "201363", 7);
        theoAdvT.spawnInPlayCard(theoAdvT.alice(), CARD_GEHENNA);
        theoAdvT.enterMinionPhase(theoAdvT.alice());
        theoAdvT.game().reconcile();
        theoAdvT.playAction(theoAdvT.alice(), "201363:gehenna_burn_referendum", ic, bobTheoAdv);
        theoAdvT.resolveCurrentActionUnblocked();
        ReferendumView theoRef = theoAdvT.game().view().currentReferendum().orElseThrow();
        theoRef.cancel(theoAdvT.bob().id());
        theoAdvT.game().handleAllEvents();
        assertThat(ic.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // Thetmes (201365): handStrikeDamageType NORMAL when suppressed via Stanislava/contested-in-play
        CardTestHarness thetT = CardTestHarness.twoPlayer();
        CardView thetmes = thetT.spawnVampire(thetT.alice(), "201365", 10);
        CardView bobVamp = thetT.spawnVampire(thetT.bob(), "201357", 4);
        CombatView cThet = thetT.startStandaloneCombat(thetmes, bobVamp);
        assertThat(cThet.handStrikeDamageType(thetmes.id())).isEqualTo(DamageType.AGGRAVATED);
        thetmes.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(cThet.handStrikeDamageType(thetmes.id())).isEqualTo(DamageType.NORMAL);
        cThet.enterEndOfCombat();
        thetT.finishCombat();

        // Thomas Arturo (201819): rejects untitled vampire with card-play alias
        CardTestHarness artT = CardTestHarness.twoPlayer();
        CardView arturo = artT.spawnVampire(artT.alice(), "201819", 6);
        CardView aliasUntitled = artT.spawnVampire(artT.bob(), "201357", 4);
        aliasUntitled.set(Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS, true);
        artT.enterMinionPhase(artT.alice());
        artT.game().reconcile();
        assertThat(hasUsableAction(arturo, "201819:lock_titled")).isFalse();

        // Thomas De Lutrius (201366): contested-in-play does not burn pool on torpor
        CardTestHarness tdlT = CardTestHarness.twoPlayer();
        CardView tdl = tdlT.spawnVampire(tdlT.alice(), "201366", 4);
        int poolBefore = tdlT.alice().pool();
        tdl.set(Attributes.CONTESTED_IN_PLAY, true);
        tdlT.pushAndHandle(Events.changeMinionRegion(tdl.id(), Region.TORPOR,
                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        assertThat(tdlT.alice().pool()).isEqualTo(poolBefore);

        // Tiberius (201371): once-per-unlock-phase enforced
        CardTestHarness tibT = CardTestHarness.twoPlayer();
        CardView tiberius = tibT.spawnVampire(tibT.alice(), "201371", 5);
        CardView topPrey = tibT.spawnLibraryCard(tibT.bob(), CARD_MAGNUM);
        tibT.enterUnlockPhase(tibT.alice());
        tibT.game().reconcile();
        assertThat(hasUsableAction(tibT.alice(), "201371:peek_prey_library")).isTrue();
        tibT.playAction(tibT.alice(), "201371:peek_prey_library", tibT.alice(), tiberius);
        assertThat(tiberius.optionalId(Attributes.TIBERIUS_PEEKED_CARD)).contains(topPrey.id());
        assertThat(hasUsableAction(tibT.alice(), "201371:peek_prey_library")).isFalse();

        // Tobias Smith (201375): re-validates candidate at resolution (titled target no longer becomes Bishop)
        CardTestHarness tobT = CardTestHarness.twoPlayer();
        CardView tobias = tobT.spawnVampire(tobT.alice(), "201375", 7);
        CardView sabCap6 = tobT.spawnVampire(tobT.alice(), "201351", 6); // Tears (Sabbat cap 6 untitled)
        tobT.enterMinionPhase(tobT.alice());
        tobT.playAction(tobT.alice(), "201375:grant_bishop", tobias, tobias,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sabCap6));
        sabCap6.set(Attributes.TITLE, Title.CARDINAL);
        tobT.resolveCurrentActionUnblocked();
        assertThat(sabCap6.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.CARDINAL);

        // Tom (201378): surcharge skipped when contested-in-play
        CardTestHarness tomST = CardTestHarness.twoPlayer();
        CardView tom = tomST.spawnVampire(tomST.alice(), "201378", 3);
        Card hayRide = tomST.game().cards().byId(CARD_HAY_RIDE);
        CostModifier.CostContext tomCtx = new CostModifier.CostContext(
                tomST.game(), hayRide, null, GameActionType.COMBAT, tom, tomST.alice(), null, 0, 0, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(tomCtx).bloodCost()).isEqualTo(1);
        tom.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardCostCalculator.effectiveCost(tomCtx).bloodCost()).isEqualTo(0);
    }

    @Test
    void testP1AndP2CardsBatch2() {
        // Tommaso Sforza (201728): requires combat impulse
        CardTestHarness tmsT = CardTestHarness.twoPlayer();
        CardView tommaso = tmsT.spawnVampire(tmsT.alice(), "201728", 7);
        CardView zombie = tmsT.spawnAlly(tmsT.alice(), "102293", 2);
        CardView enemy = tmsT.spawnVampire(tmsT.bob(), "201357", 4);
        CombatView cTms = tmsT.startStandaloneCombat(zombie, enemy);
        cTms.setStep(CombatStep.BEFORE_RANGE);
        cTms.set(Attributes.IMPULSE_PLAYER, tmsT.bob().id());
        tmsT.game().reconcile();
        assertThat(hasUsableAction(tmsT.alice(), "201728:end_combat")).isFalse();
        cTms.set(Attributes.IMPULSE_PLAYER, tmsT.alice().id());
        assertThat(hasUsableAction(tmsT.alice(), "201728:end_combat")).isTrue();
        cTms.enterEndOfCombat();
        tmsT.finishCombat();

        // Tori Longwood (201383): locks in TORPOR when did not act ([LSJ 20011022]); stays unlocked if acted
        CardTestHarness toriT = CardTestHarness.twoPlayer();
        CardView tori = toriT.spawnVampire(toriT.alice(), "201383", 4);
        tori.moveTo(Region.TORPOR);
        tori.set(Attributes.LOCKED, false);
        toriT.game().view().set(Attributes.ACTIVE_PLAYER, toriT.alice().id());
        toriT.game().view().set(Attributes.PHASE, Phase.MINION);
        toriT.game().view().fireTriggersNow(TriggerContext.phaseEnd(Phase.MINION, toriT.alice().id()));
        assertThat(tori.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Torque (201820): dynamic actual-title check in usable for 201820:enter_combat
        CardTestHarness torqT = CardTestHarness.twoPlayer();
        CardView torque = torqT.spawnVampire(torqT.bob(), "201820", 7);
        CardView aliceUntitled = torqT.spawnVampire(torqT.alice(), "201571", 5);
        torqT.enterMinionPhase(torqT.alice());
        torqT.game().reconcile();
        assertThat(hasUsableAction(aliceUntitled, "201820:enter_combat")).isFalse();
        aliceUntitled.set(Attributes.TITLE, Title.PRINCE);
        assertThat(hasUsableAction(aliceUntitled, "201820:enter_combat")).isTrue();
        assertThat(torque.isInPlay()).isTrue();

        // Torvus Bloodbeard (201384): clearEdge() + strength 2
        CardTestHarness torvT = CardTestHarness.twoPlayer();
        CardView torvus = torvT.spawnVampire(torvT.alice(), "201384", 9);
        assertThat(torvus.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        torvus.set(Attributes.LOCKED, true);
        torvT.game().view().setEdgeHolder(torvT.alice().id());
        torvT.enterMinionPhase(torvT.alice());
        torvT.playAction(torvT.alice(), "201384:edge_unlock", torvT.alice(), torvus);
        assertThat(torvus.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(torvT.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();

        // Toy (201385): actionDefinitionProhibitionReason + Toy Chest Test (102002) excludes Toy
        CardTestHarness toyT = CardTestHarness.twoPlayer();
        CardView toy = toyT.spawnVampire(toyT.bob(), "201385", 2);
        CardView sabCap5 = toyT.spawnVampire(toyT.alice(), "201351", 6);
        CardView tctCard = toyT.spawnHandCard(toyT.alice(), CARD_TOY_CHEST_TEST);
        assertThat(ActionModifier.actionDefinitionProhibitionReason(
                toyT.game(), toy, StandardGameActions.BLEED)).isPresent();
        toyT.enterMasterPhase(toyT.alice(), 1);
        toyT.game().reconcile();
        var tctDef = tctCard.card().gameActions(toyT.game()).findFirst().orElseThrow();
        assertThat(tctDef.isUsable(toyT.game(), tctCard, toyT.alice()))
                .isFalse(); // only Toy is cap < 4 -> not usable!
        CardView otherSab2 = toyT.spawnVampire(toyT.bob(), VAMP_SABBAT_CAP2, 2);
        toyT.game().reconcile();
        assertThat(tctDef.isUsable(toyT.game(), tctCard, toyT.alice()))
                .isTrue();
        toyT.playAction(toyT.alice(), tctDef.id(), toyT.alice(), tctCard,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, otherSab2));
        assertThat(otherSab2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(sabCap5.isInPlay()).isTrue();

        // Troius (201388): direct ReferendumView.castVotes/castBallot AGAINST Blood Hunt blocked + availableVotes==0
        CardTestHarness troiT = CardTestHarness.twoPlayer();
        CardView troius = troiT.spawnVampire(troiT.alice(), "201388", 8);
        assertThat(troius.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        CardView diablerist = troiT.spawnVampire(troiT.bob(), "201357", 4);
        ReferendumView bh = ReferendumView.builder(troiT.game())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(troiT.alice().id())
                .build();
        bh.setBloodHunt(true);
        bh.set(Attributes.TARGET_MINION, diablerist.id());
        troiT.game().view().set(Attributes.CURRENT_REFERENDUM, bh.id());
        bh.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        bh.set(Attributes.IMPULSE_PLAYER, troiT.alice().id());
        assertThat(bh.availableVotesForMinion(troius, VoteSide.FOR)).isEqualTo(2);
        assertThat(bh.availableVotesForMinion(troius, VoteSide.AGAINST)).isEqualTo(0);
        assertThatThrownBy(() -> bh.castVotes(troiT.alice().id(), troius.id(), VoteSide.AGAINST, 2, false))
                .isInstanceOf(RuntimeException.class);

        // Tubarão (201821): ignores Imbued crypt card (no vote bonus) and records LAST_REVEALED_CARD
        CardTestHarness tubT = CardTestHarness.twoPlayer();
        CardView tubarao = tubT.spawnVampire(tubT.alice(), "201821", 7);
        tubarao.set(Attributes.CAPACITY, 4); // drop cap below Imbued's 6 to verify isVampire() check
        CardView topImbued = tubT.spawnCryptCard(tubT.alice(), VAMP_IMBUED);
        ReferendumView tubRef = ReferendumView.builder(tubT.game())
                .referendumDefinitionId(CARD_KRC)
                .callingPlayerId(tubT.alice().id())
                .callingMinionId(tubarao.id())
                .build();
        tubT.game().view().set(Attributes.CURRENT_REFERENDUM, tubRef.id());
        tubRef.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        tubT.playAction(tubT.alice(), "201821:polling_crypt", tubT.alice(), tubarao);
        assertThat(tubRef.availableVotesForMinion(tubarao)).isEqualTo(2); // NO +1 for Imbued
        assertThat(tubT.game().view().optionalId(Attributes.LAST_REVEALED_CARD)).contains(topImbued.id());

        // Tupdog (201393): does NOT burn in torpor; rush excludes own minions
        CardTestHarness tupT = CardTestHarness.twoPlayer();
        CardView tupdog = tupT.spawnVampire(tupT.alice(), "201393", 1);
        CardView ownAllyVamp = tupT.spawnVampire(tupT.alice(), "201571", 5);
        tupT.enterMinionPhase(tupT.alice());
        tupT.game().reconcile();
        assertThat(hasUsableAction(tupdog, "201393:enter_combat_any")).isFalse(); // no opponent minions
        assertThat(ownAllyVamp.isInPlay()).isTrue();
        tupdog.moveTo(Region.TORPOR);
        tupT.game().view().fireTriggersNow(TriggerContext.phaseEnd(Phase.MINION, tupT.alice().id()));
        assertThat(tupdog.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // Tusk (201395) & Tusk ADV (201396): contested-in-play guard
        CardTestHarness tuskT = CardTestHarness.twoPlayer();
        CardView tusk = tuskT.spawnVampire(tuskT.alice(), "201395", 6);
        tuskT.spawnLibraryCard(tuskT.alice(), CARD_MAGNUM);
        tuskT.game().reconcile();
        assertThat(hasUsableAction(tuskT.alice(), "201395:peek_library")).isTrue();
        tusk.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(hasUsableAction(tuskT.alice(), "201395:peek_library")).isFalse();

        CardTestHarness tuskAdvT = CardTestHarness.twoPlayer();
        CardView tuskAdv = tuskAdvT.spawnVampire(tuskAdvT.bob(), "201396", 6);
        tuskAdvT.enterMinionPhase(tuskAdvT.bob());
        startBleed(tuskAdvT, tuskAdvT.bob(), tuskAdv);
        tuskAdvT.spawnLibraryCard(tuskAdvT.bob(), CARD_MAGNUM);
        tuskAdvT.game().reconcile();
        tuskAdvT.currentAction().set(Attributes.ACTION_STEP, ActionState.DECLARED);
        assertThat(hasUsableAction(tuskAdv, "201396:burn_top_stealth")).isTrue();
        tuskAdv.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(hasUsableAction(tuskAdv, "201396:burn_top_stealth")).isFalse();

        // Tyler (201397): burn_for_bleed rejected during POST_ACTION ([ANK 20231124])
        CardTestHarness tylT = CardTestHarness.twoPlayer();
        CardView tyler = tylT.spawnVampire(tylT.alice(), "201397", 9);
        tylT.enterMinionPhase(tylT.alice());
        startBleed(tylT, tylT.alice(), tyler);
        tylT.game().reconcile();
        assertThat(hasUsableAction(tylT.alice(), "201397:burn_for_bleed")).isTrue();
        tylT.currentAction().set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        assertThat(hasUsableAction(tylT.alice(), "201397:burn_for_bleed")).isFalse();

        // Tyler McGill (201398): CANNOT_BLOCK_CLAN respects dynamic clan & contested-in-play
        CardTestHarness mcgT = CardTestHarness.twoPlayer();
        CardView mcgill = mcgT.spawnVampire(mcgT.bob(), "201398", 4);
        CardView nosf = mcgT.spawnVampire(mcgT.alice(), VAMP_NOSFERATU, 5);
        mcgT.enterMinionPhase(mcgT.alice());
        startBleed(mcgT, mcgT.alice(), nosf);
        assertThat(mcgT.currentAction().isBlockingForbidden(mcgill)).isTrue();
        mcgill.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(mcgT.currentAction().isBlockingForbidden(mcgill)).isFalse();
    }

    @Test
    void testAll20UntestedOnlyCardsMetadata() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> vanillaIds = List.of(
                "201571", // Tamoszius (G6)
                "201340", // Tansu Bekir (G2) - Blood cursed
                "201341", // Tara (G5) - Prince of San Diego
                "201346", // Tarrence Moore (G5)
                "201347", // Tatiana Romanov (G1) - Prince of Houston, +1 bleed
                "201349", // Tatu Sawosa (G4) - Laibon, +1 strength
                "201350", // Tayshawn Kearns (G3)
                "201817", // Tereza Rossi (G6) - Archbishop of Curitiba, Path, +1 strength
                "201357", // Terrence (G2)
                "201360", // Thelonius (G2)
                "201368", // Thomas Thorne (G1)
                "201372", // Timothy Crowley (G1) - Prince of Dallas
                "201373", // Titi Camara (G5) - Laibon
                "201377", // Tock (G3)
                "201380", // Tommy (G2)
                "201381", // Tony (G3)
                "201572", // Trevon Parker (G6)
                "201689", // Trung Chau Pham (G7) - Anarch
                "201391", // Tsigane (G2) - Banned
                "201392"  // Tsunda (G4) - Laibon Magaji
        );
        for (String id : vanillaIds) {
            Card c = t.game().cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
        }
        assertThat(t.game().cards().byId("201340").get(Card.BLOOD_CURSED)).isEqualTo("true");
        assertThat(t.game().cards().byId("201341").get(Attributes.CITY)).isEqualTo("San Diego");
        assertThat(t.game().cards().byId("201347").get(Attributes.BLEED_AMOUNT)).isEqualTo("2");
        assertThat(t.game().cards().byId("201349").get(Attributes.STRENGTH)).isEqualTo("2");
        assertThat(t.game().cards().byId("201817").get(Card.PATH)).isEqualTo("Power and the Inner Voice");
        assertThat(t.game().cards().byId("201817").get(Attributes.STRENGTH)).isEqualTo("2");
        assertThat(t.game().cards().byId("201372").get(Attributes.CITY)).isEqualTo("Dallas");
        assertThat(t.game().cards().byId("201391").get(Card.BANNED)).isEqualTo("true");
        assertThat(t.game().cards().byId("201392").get(Card.TITLE)).isEqualTo(Title.MAGAJI.name());
        assertThat(VAMP_VENTRUE_CAP5).isNotBlank();
    }
}
