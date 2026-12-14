package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsJ;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and systemic engine fix
 * identified in the Crypt Shard 9 ({@code CryptCardsJ.java}, 98 cards) audit.
 */
class CryptShard9AuditRegressionTest {

    // Crypt Shard 9 IDs
    private static final String VAMP_OZZY = "200651";
    private static final String VAMP_JACK = "200652";
    private static final String VAMP_JACK_DAWSON = "200653";
    private static final String VAMP_JACK_DAWSON_ADV = "200654";
    private static final String VAMP_JACK_DRAKE = "200655";
    private static final String IMB_JACK_HANNIBAL = "200656";
    private static final String VAMP_JACOB_FERMOR = "200663";
    private static final String VAMP_JACQUES_MOLAY = "200664";
    private static final String VAMP_JACQUES_ROUGE = "201523";
    private static final String VAMP_JAGGEDY_ANDY = "200665";
    private static final String VAMP_JALAL = "200666";
    private static final String VAMP_JALAN = "200667";
    private static final String VAMP_JAN_ADV = "200670";
    private static final String VAMP_JANE_SIMS = "200671";
    private static final String VAMP_JANEY_PICKMAN = "200673";
    private static final String VAMP_JANN_BERGER = "200675";
    private static final String VAMP_JANNI = "200676";
    private static final String VAMP_JARA = "200677";
    private static final String VAMP_JAROSLAV = "200678";
    private static final String VAMP_JASON_NEWBERRY = "201628";
    private static final String VAMP_JASON_WORLDS_VOICE = "200679";
    private static final String VAMP_JAVIER = "200680";
    private static final String VAMP_JAVIER_ADV = "200681";
    private static final String VAMP_JAYAKUMAR = "200682";
    private static final String VAMP_JAYNE = "200683";
    private static final String VAMP_JEAN_LISLE = "200685";
    private static final String VAMP_JENNA_CROSS = "200688";
    private static final String IMB_JENNIE = "200689";
    private static final String IMB_JENNIFER = "200690";
    private static final String VAMP_JEREMY_WIX = "200696";
    private static final String VAMP_JEREMY_MACNEIL_ADV = "200694";
    private static final String VAMP_JEREMY_TALBOT = "200695";
    private static final String VAMP_JERRY = "200697";
    private static final String VAMP_JEZEBELLE = "200702";
    private static final String VAMP_JIBADE = "200703";
    private static final String VAMP_JIBADE_ADV = "200704";
    private static final String VAMP_JIMMY_DUNN = "200705";
    private static final String VAMP_JOAQUIN = "200708";
    private static final String VAMP_JOAQUINA = "200709";
    private static final String VAMP_JOE_BOOT_HILL = "200710";
    private static final String VAMP_JOHAN_WREDE = "200711";
    private static final String VAMP_JOHANN_MATHESON = "200712";
    private static final String VAMP_JOHANNES_CASTELEIN = "200713";
    private static final String VAMP_JOHANNES_WORRINGEN = "200714";
    private static final String IMB_JOHN_COP90 = "200715";
    private static final String VAMP_JOSEF_VON_BAUREN = "200720";
    private static final String VAMP_JOSEPH_CAMBRIDGE = "200721";
    private static final String VAMP_JOSEPH_DIGIACCOMO = "200722";
    private static final String VAMP_JOSETTE = "200725";
    private static final String VAMP_JOSHUA = "200726";
    private static final String VAMP_JOST_WERNER = "200727";
    private static final String VAMP_JUANITA = "200730";
    private static final String VAMP_JUBAL = "200731";
    private static final String VAMP_JUGGLER = "200733";
    private static final String VAMP_JULIA_PRIMA = "200734";
    private static final String VAMP_JULIET_PARR = "201698";
    private static final String VAMP_JULIO_MARTINEZ = "200736";
    private static final String VAMP_JULIUS = "200737";
    private static final String VAMP_JUNIPER = "200738";
    private static final String VAMP_JURGEN = "201758";

    // Reference library & helper crypt cards
    private static final String VAMP_MINISTRY = "201593"; // Jenny Silver (Ministry, cap 5)
    private static final String VAMP_ANGELO = "200094";
    private static final String VAMP_NEW_BLOOD = "201052";
    private static final String VAMP_CAM_SMALL = "200657"; // Jack Tredegar (Camarilla, cap 2)
    private static final String VAMP_SABBAT_SMALL = "200662"; // Jacob Bragg (Sabbat, cap 3)
    private static final String VAMP_SERPENTIS = "200737"; // Julius (qui ser, cap 1)
    private static final String VAMP_BIG_SERPENTIS = "200596"; // Hesha Ruhadze (SER, cap 6)
    private static final String VAMP_SALVADOR = "201226"; // Salvador Garcia (cap 4)

    private static final String CARD_MAGNUM = "100001";
    private static final String CARD_IVORY_BOW = "101014";
    private static final String CARD_BOMB = "100233";
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_POWERBASE_MTL = "101439";
    private static final String CARD_SOCIETY_OF_LEOPOLD = "101822";
    private static final String CARD_AYE = "100120";
    private static final String CARD_RENEGADE_GAROU = "101602"; // Werewolf ally
    private static final String CARD_CARLTON = "100298"; // Mortal ally
    private static final String CARD_WAR_GHOUL = "102144"; // Monster ally (Ghoul)
    private static final String CARD_MURDER_OF_CROWS = "101254"; // Retainer
    private static final String CARD_PRAXIS_ATHENS = "101448"; // Praxis Seizure: Athens
    private static final String CARD_KRC = "100065"; // Ancilla Empowerment (zero-arg Political Action)
    private static final String CARD_DIRECT_INTERVENTION = "100545";
    private static final String CARD_DELAYING_TACTICS = "100519";
    private static final String CARD_SECURE_HAVEN = "101711";
    private static final String CARD_ROLLING_PUNCHES = "101649";
    private static final String CARD_ECSTASY = "100610";
    private static final String CARD_THE_JONES = "101023";
    private static final String CARD_ANTHELIOS = "100074"; // Gehenna Event
    private static final String CARD_TORN_SIGNPOST = "101993"; // [pot] combat 1 blood
    private static final String CARD_GOVERN = "100845"; // [dom] action 1 blood

    private static boolean hasSelfAction(CardView minion, String actionId) {
        return minion.gameActions().stream().anyMatch(def -> actionId.equals(def.id()));
    }

    private static boolean isProvidedUsable(CardTestHarness t, CardView provider, String actionId, View subject) {
        return provider.card().providedGameActions(t.game())
                .filter(d -> actionId.equals(d.id()))
                .anyMatch(d -> d.isUsable(t.game(), provider, subject));
    }

    // =========================================================================
    // 1. Both P0 Assignment Fixes: Jack Dawson (ADV) & Jayakumar
    // =========================================================================

    @Test
    void p0AssignmentFixesJackDawsonAdvAndJayakumar() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jackAdv = t.spawnVampire(t.alice(), VAMP_JACK_DAWSON_ADV, 8);
        CardView jayakumar = t.spawnVampire(t.alice(), VAMP_JAYAKUMAR, 6);
        CardView allyVamp = t.spawnVampire(t.alice(), VAMP_CAM_SMALL, 2);
        CardView oppVamp = t.spawnVampire(t.bob(), VAMP_SABBAT_SMALL, 3);
        CardView oppEquip = t.attachInPlayCard(t.bob(), oppVamp, CARD_MAGNUM);
        t.game().reconcile();

        // 200654 Jack Dawson (ADV): self-assigned via .gameAction, NOT leaked to other vampires
        assertThat(hasSelfAction(jackAdv, "200654:weapon_additional_strike")).isTrue();
        assertThat(hasSelfAction(allyVamp, "200654:weapon_additional_strike")).isFalse();
        assertThat(hasSelfAction(oppVamp, "200654:weapon_additional_strike")).isFalse();

        // 200682 Jayakumar: self-assigned via .gameAction, NOT leaked to other vampires
        assertThat(hasSelfAction(jayakumar, "200682:steal_equipment")).isTrue();
        assertThat(hasSelfAction(allyVamp, "200682:steal_equipment")).isFalse();
        assertThat(hasSelfAction(oppVamp, "200682:steal_equipment")).isFalse();

        // Jayakumar steals equipment, detaches from previous host, and NRA prevents repeating after unlock
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200682:steal_equipment", jayakumar, jayakumar,
                Arg.of(Attributes.TARGET_CARD, oppEquip));
        t.resolveCurrentActionUnblocked();
        assertThat(jayakumar.blood()).isEqualTo(4);
        assertThat(oppEquip.controllerId()).isEqualTo(t.alice().id());
        assertThat(oppEquip.optionalId(Attributes.ATTACHED_TO)).contains(jayakumar.id());
        assertThat(oppVamp.attachedViews()).doesNotContain(oppEquip);

        // Unlocking Jayakumar still cannot repeat 200682:steal_equipment in same turn (NRA)
        jayakumar.set(Attributes.LOCKED, false);
        t.attachInPlayCard(t.bob(), oppVamp, CARD_IVORY_BOW);
        t.game().reconcile();
        assertThat(jayakumar.gameActions().stream()
                .filter(d -> "200682:steal_equipment".equals(d.id()))
                .anyMatch(d -> d.isUsable(t.game(), jayakumar))).isFalse();

        // Resolution blood re-check: dropping below 2 blood mid-action fails to steal
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView jaya2 = t2.spawnVampire(t2.alice(), VAMP_JAYAKUMAR, 2);
        CardView bob2 = t2.spawnVampire(t2.bob(), VAMP_SABBAT_SMALL, 3);
        CardView eq2 = t2.attachInPlayCard(t2.bob(), bob2, CARD_MAGNUM);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "200682:steal_equipment", jaya2, jaya2, Arg.of(Attributes.TARGET_CARD, eq2));
        jaya2.set(Attributes.BLOOD, 1); // drops below 2 before resolution
        t2.resolveCurrentActionUnblocked();
        assertThat(eq2.controllerId()).isEqualTo(t2.bob().id());
    }

    // =========================================================================
    // 2. Stubs Part A (200655 .. 200690 + 201628)
    // =========================================================================

    @Test
    void stubsPartAJackDrakeToJenniferAndJasonNewberry() {
        // 200655 Jack Drake: younger vampire from uncontrolled burns 1 blood -> Anarch
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView drake = t.spawnVampire(t.alice(), VAMP_JACK_DRAKE, 8);
        CardView youngUnctrl = t.spawnUncontrolled(t.alice(), VAMP_CAM_SMALL, 2);
        CardView oppVamp = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        t.game().reconcile();
        youngUnctrl.moveTo(Region.READY);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, drake, "200655:younger_become_anarch", t.alice())).isTrue();
        t.playAction(t.alice(), "200655:younger_become_anarch", t.alice(), drake);
        assertThat(youngUnctrl.blood()).isEqualTo(1);
        assertThat(youngUnctrl.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);

        // 200656 Jack "Hannibal137" Harmon: optional maneuver in round 1 only
        CardView hannibal = t.spawnVampire(t.alice(), IMB_JACK_HANNIBAL, 4);
        CombatView cHan = t.startCombatAtStep(hannibal, oppVamp, CombatStep.DETERMINE_RANGE, t.alice());
        assertThat(cHan.availableManeuverGrants(hannibal.id())).isNotEmpty();
        cHan.set(Attributes.COMBAT_ROUND, 2);
        assertThat(cHan.availableManeuverGrants(hannibal.id())).isEmpty();
        cHan.enterEndOfCombat();
        t.finishCombat();

        // 200663 Jacob Fermor: controlled werewolf gets +1 bleed while ready, and 1 optional press per combat
        CardView fermor = t.spawnVampire(t.alice(), VAMP_JACOB_FERMOR, 5);
        CardView werewolf = t.spawnAlly(t.alice(), CARD_RENEGADE_GAROU, 3);
        t.enterMinionPhase(t.alice());
        ActionView wolfBleed = t.declareBleed(t.alice(), werewolf);
        assertThat(wolfBleed.bleedAmount()).isEqualTo(1); // Renegade Garou 0 base + 1 Jacob Fermor
        fermor.moveTo(Region.TORPOR);
        assertThat(wolfBleed.bleedAmount()).isEqualTo(0); // Jacob Fermor in torpor -> no bonus
        fermor.moveTo(Region.READY);
        t.resolveCurrentActionUnblocked();
        CombatView cFer = t.startCombatAtStep(fermor, oppVamp, CombatStep.PRESS, t.alice());
        assertThat(cFer.availablePressGrants(fermor.id())).isNotEmpty();
        cFer.enterEndOfCombat();
        t.finishCombat();

        // 200664 Jacques Molay: (D) enter combat with ally or younger vampire (not older)
        CardView molay = t.spawnVampire(t.alice(), VAMP_JACQUES_MOLAY, 9);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200664:enter_combat", molay, molay, Arg.of(Attributes.TARGET_MINION, oppVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 200665 Jaggedy Andy: after going to torpor, discard up to 2 cards at random and draw up [ANK 20211010]
        CardTestHarness tAndy = CardTestHarness.twoPlayer();
        CardView andy = tAndy.spawnVampire(tAndy.alice(), VAMP_JAGGEDY_ANDY, 1);
        CardView h1 = tAndy.spawnHandCard(tAndy.alice(), CARD_BLOOD_DOLL);
        tAndy.spawnLibraryCard(tAndy.alice(), CARD_MAGNUM);
        tAndy.spawnLibraryCard(tAndy.alice(), CARD_MAGNUM);
        tAndy.game().reconcile();
        // Only 1 card in hand -> discards 1 and draws up [ANK 20211010]
        tAndy.pushAndHandle(Events.changeMinionRegion(andy.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(h1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tAndy.alice().hand()).hasSize(2);

        // 200671 Jane Sims: non-combat cards cost +1 blood; combat cards cost +0 [PIB 20150924-2]
        CardView jane = t.spawnVampire(t.alice(), VAMP_JANE_SIMS, 4);
        Card governCard = t.game().cards().byId(CARD_GOVERN);
        Card signpostCard = t.game().cards().byId(CARD_TORN_SIGNPOST);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), governCard, null, GameActionType.ACTION, jane, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(2);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), signpostCard, null, GameActionType.COMBAT, jane, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(1);

        // 200673 Janey Pickman & 200685 Jean Lisle: pre-strike-resolution window [RTR 19960112]
        CardTestHarness tPre = CardTestHarness.twoPlayer();
        CardView janey = tPre.spawnVampire(tPre.alice(), VAMP_JANEY_PICKMAN, 6);
        CardView targetVamp = tPre.spawnVampire(tPre.bob(), VAMP_CAM_SMALL, 2);
        tPre.game().reconcile();
        CombatView cJaney = tPre.startCombatAtStep(janey, targetVamp, CombatStep.CHOOSE_STRIKES, tPre.alice());
        tPre.chooseStrike(tPre.alice(), StrikeKind.HAND_STRIKE);
        tPre.chooseStrike(tPre.bob(), StrikeKind.HAND_STRIKE);
        // Pre-strike-resolution window opened in RESOLVE_STRIKES for Janey Pickman!
        assertThat(cJaney.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(isProvidedUsable(tPre, janey, "200673:agg_hand", tPre.alice())).isTrue();
        tPre.playAction(tPre.alice(), "200673:agg_hand", tPre.alice(), janey);
        assertThat(janey.blood()).isEqualTo(5);
        assertThat(cJaney.handStrikeDamageType(janey.id())).isEqualTo(DamageType.AGGRAVATED);
        // Once per round -> no longer usable this round
        assertThat(isProvidedUsable(tPre, janey, "200673:agg_hand", tPre.alice())).isFalse();
        cJaney.enterEndOfCombat();
        tPre.finishCombat();

        // 200675 Jann Berger: [pot] cards cost 1 fewer blood; non-[pot] cards full cost
        CardView jann = t.spawnVampire(t.alice(), VAMP_JANN_BERGER, 10);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), signpostCard, null, GameActionType.COMBAT, jann, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(0);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), governCard, null, GameActionType.ACTION, jann, t.alice(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(1);

        // 200676 Janni: +1 weapon strike damage & (D) enter combat with a Ministry
        CardView janni = t.spawnVampire(t.alice(), VAMP_JANNI, 5);
        CardView janniMagnum = t.attachInPlayCard(t.alice(), janni, CARD_MAGNUM);
        CombatView cJanni = t.startCombatAtStep(janni, oppVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), janniMagnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        int oppDmg = cJanni.pendingDamagePackets().stream()
                .filter(p -> oppVamp.id().equals(p.targetMinionId()))
                .mapToInt(DamagePacket::initialAmount)
                .sum();
        assertThat(oppDmg).isEqualTo(3); // 2 from .44 Magnum + 1 Janni
        cJanni.enterEndOfCombat();
        t.finishCombat();
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200676:enter_combat", janni, janni, Arg.of(Attributes.TARGET_MINION, oppVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // 201628 Jason "Son" Newberry: +2 votes when casting AGAINST blood hunt referendums (total 3 with Primogen)
        CardTestHarness tBh = CardTestHarness.twoPlayer();
        CardView newberry = tBh.spawnVampire(tBh.alice(), VAMP_JASON_NEWBERRY, 7);
        CardView diablerist = tBh.spawnVampire(tBh.bob(), VAMP_CAM_SMALL, 2);
        CardView krcBh = tBh.spawnHandCard(tBh.bob(), CARD_KRC);
        tBh.game().reconcile();
        tBh.enterMinionPhase(tBh.bob());
        tBh.playFirstUsableAction(tBh.bob(), diablerist, krcBh);
        tBh.resolveCurrentActionUnblocked();
        ReferendumView bh = tBh.currentReferendum();
        bh.setBloodHunt(true);
        tBh.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bh.availableVotesForMinion(newberry, VoteSide.AGAINST)).isEqualTo(3); // 1 Primogen + 2
        assertThat(bh.availableVotesForMinion(newberry, VoteSide.FOR)).isEqualTo(1);

        // 200683 Jayne Jonestown: +1 hunt / -1 other stealth & unlock-phase move Society of Leopold
        CardTestHarness tJayne = CardTestHarness.twoPlayer();
        CardView jayne = tJayne.spawnVampire(tJayne.alice(), VAMP_JAYNE, 2);
        CardView hostA = tJayne.spawnVampire(tJayne.bob(), VAMP_CAM_SMALL, 2);
        CardView hostB = tJayne.spawnVampire(tJayne.bob(), VAMP_SABBAT_SMALL, 3);
        CardView society = tJayne.attachInPlayCard(tJayne.bob(), hostA, CARD_SOCIETY_OF_LEOPOLD);
        tJayne.game().reconcile();
        tJayne.enterUnlockPhase(tJayne.alice());
        assertThat(isProvidedUsable(tJayne, jayne, "200683:move_society_of_leopold", tJayne.alice())).isTrue();
        tJayne.playAction(tJayne.alice(), "200683:move_society_of_leopold", tJayne.alice(), jayne,
                Arg.of(Attributes.TARGET_MINION, hostB));
        assertThat(society.optionalId(Attributes.ATTACHED_TO)).contains(hostB.id());
        tJayne.enterMinionPhase(tJayne.alice());
        tJayne.playAction(tJayne.alice(), StandardGameActions.HUNT, jayne, jayne);
        ActionView jayneHunt = tJayne.currentAction();
        assertThat(jayneHunt.stealth()).isEqualTo(2); // 1 base hunt + 1 Jayne
        tJayne.resolveCurrentActionUnblocked();
        jayne.set(Attributes.LOCKED, false);
        ActionView jayneBleed = tJayne.declareBleed(tJayne.alice(), jayne);
        assertThat(jayneBleed.stealth()).isEqualTo(-1); // 0 base - 1 Jayne
        tJayne.resolveCurrentActionUnblocked();

        // 200688 Jenna Cross: blood-cost cards cost +1 blood, 0-blood cards +0, reduced-to-0 +0 [ANK 20200709]
        CardTestHarness tJenna = CardTestHarness.twoPlayer();
        CardView jenna = tJenna.spawnVampire(tJenna.alice(), VAMP_JENNA_CROSS, 4);
        tJenna.game().reconcile();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJenna.game(), governCard, null, GameActionType.ACTION, jenna, tJenna.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(2);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJenna.game(), governCard, null, GameActionType.ACTION, jenna, tJenna.alice(), null, 0, 0, 0, 0))
                .bloodCost()).isEqualTo(0);
        // When a cost reduction brings blood cost to 0 (e.g. Inner Essence), Jenna adds +0 [ANK 20200709]
        CardView jennaOpp = tJenna.spawnVampire(tJenna.bob(), VAMP_CAM_SMALL, 2);
        CombatView cJenna = tJenna.startCombatAtStep(jenna, jennaOpp, CombatStep.BEFORE_STRIKES, tJenna.alice());
        cJenna.attachEffect(
                StandardGameActions.ROUND_TREAT_AGGRAVATED_AS_NORMAL, jenna.id(), jenna.id(), null);
        cJenna.attachedEffects().getLast().set(Attributes.INNER_ESSENCE_DISCOUNT_READY, true);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJenna.game(), signpostCard, null, GameActionType.COMBAT, jenna, tJenna.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(0);
        // If still > 0 after reduction (2 - 1 = 1), Jenna DOES add +1 (1 + 1 = 2)!
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJenna.game(), signpostCard, null, GameActionType.COMBAT, jenna, tJenna.alice(), null, 2, 0, 0, 0))
                .bloodCost()).isEqualTo(2);
        cJenna.enterEndOfCombat();
        tJenna.finishCombat();

        // 200689 Jennie "Cassie247" Orne: opposing incapacitated Imbued recovers during Alice's unlock phase
        CardTestHarness tJen = CardTestHarness.twoPlayer();
        CardView jennie = tJen.spawnVampire(tJen.alice(), IMB_JENNIE, 5);
        CardView bobImbued = tJen.spawnVampire(tJen.bob(), IMB_JENNIFER, 0);
        bobImbued.set(Attributes.LIFE, 0);
        bobImbued.moveTo(Region.INCAPACITATED);
        StandardGameActions.addConviction(bobImbued, 2);
        tJen.game().reconcile();
        tJen.enterUnlockPhase(tJen.alice());
        assertThat(isProvidedUsable(tJen, jennie, "200689:recover_imbued", bobImbued)).isTrue();
        tJen.playAction(tJen.bob(), "200689:recover_imbued", bobImbued, jennie);
        assertThat(bobImbued.region()).isEqualTo(Region.READY);
        assertThat(bobImbued.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(StandardGameActions.convictionCount(bobImbued)).isEqualTo(0);

        // 200690 Jennifer "Flame61" Vidisania: weapons cost -1 pool/blood, +1 bleed, -1 stealth
        CardView jennifer = t.spawnVampire(t.alice(), IMB_JENNIFER, 4);
        Card magnumCard = t.game().cards().byId(CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnumCard, null, GameActionType.ACTION, jennifer, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);
        assertThat(jennifer.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(jennifer.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);
    }

    // =========================================================================
    // 3. Stubs Part B (200702 .. 200738)
    // =========================================================================

    @Test
    void stubsPartBJezebelleToJuniper() {
        // 200702 Jezebelle: +1 vote in Praxis Seizure called by another vampire when controller has no ready Prince
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView jezebelle = t.spawnVampire(t.alice(), VAMP_JEZEBELLE, 4);
        CardView bobCaller = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 2);
        CardView praxis = t.spawnHandCard(t.bob(), CARD_PRAXIS_ATHENS);
        t.game().reconcile();
        t.enterMinionPhase(t.bob());
        t.playFirstUsableAction(t.bob(), bobCaller, praxis);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(ref.availableVotesForMinion(jezebelle, VoteSide.FOR)).isEqualTo(1);
        // Once Alice controls a ready Prince, bonus drops to 0
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_JANN_BERGER, 10);
        t.game().reconcile();
        assertThat(ref.availableVotesForMinion(jezebelle, VoteSide.FOR)).isEqualTo(0);
        alicePrince.moveTo(Region.TORPOR); // Prince in torpor is not ready -> bonus returns!
        assertThat(ref.availableVotesForMinion(jezebelle, VoteSide.FOR)).isEqualTo(1);
        ref.cancel();
        t.game().handleAllEvents();

        // 200703 Jibade el-Bahrawi: +1 stealth recruiting/employing & allies/retainers cost -1 pool/blood
        CardTestHarness tJib = CardTestHarness.twoPlayer();
        CardView jibade = tJib.spawnVampire(tJib.alice(), VAMP_JIBADE, 9);
        CardView carltonCard = tJib.spawnHandCard(tJib.alice(), CARD_CARLTON);
        tJib.game().reconcile();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJib.game(), carltonCard.card(), carltonCard, GameActionType.ACTION, jibade, tJib.alice(), null, 0, 4, 0, 0))
                .poolCost()).isEqualTo(3);
        tJib.enterMinionPhase(tJib.alice());
        tJib.playFirstUsableAction(tJib.alice(), jibade, carltonCard);
        assertThat(tJib.currentAction().stealth()).isEqualTo(2); // 1 base on Carlton Van Wyk + 1 Jibade
        tJib.resolveCurrentActionUnblocked();

        // 200704 Jibade el-Bahrawi (ADV): ready non-combatant burns 1 blood & locks X Aye to prevent X damage
        // to any ally/retainer in combat, repeatable [LSJ 20040617]
        CardTestHarness tJibAdv = CardTestHarness.twoPlayer();
        CardView jibAdv = tJibAdv.spawnVampire(tJibAdv.alice(), VAMP_JIBADE_ADV, 9);
        CardView aye1 = tJibAdv.attachInPlayCard(tJibAdv.alice(), jibAdv, CARD_AYE);
        CardView aye2 = tJibAdv.attachInPlayCard(tJibAdv.alice(), jibAdv, CARD_AYE);
        CardView ally = tJibAdv.spawnAlly(tJibAdv.alice(), CARD_WAR_GHOUL, 4);
        CardView bobFighter = tJibAdv.spawnVampire(tJibAdv.bob(), VAMP_SABBAT_SMALL, 3);
        tJibAdv.game().reconcile();
        CombatView cAye = tJibAdv.startCombatAtStep(ally, bobFighter, CombatStep.DAMAGE_RESOLUTION, tJibAdv.alice());
        cAye.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cAye.nextDamageSequence())
                .targetMinionId(ally.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobFighter.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        assertThat(isProvidedUsable(tJibAdv, jibAdv, "200704:aye_prevent_damage", tJibAdv.alice())).isTrue();
        // Activation #1: prevent 1 damage by locking 1 Aye
        tJibAdv.playAction(tJibAdv.alice(), "200704:aye_prevent_damage", tJibAdv.alice(), jibAdv,
                Arg.of(Attributes.TARGET_MINION, ally), Arg.of(Attributes.AMOUNT, "1"));
        assertThat(jibAdv.blood()).isEqualTo(8);
        assertThat(List.of(aye1, aye2).stream().filter(a -> a.optionalBoolean(Attributes.LOCKED, false)).count())
                .isEqualTo(1);
        // Activation #2 in same combat [LSJ 20040617]: prevent 1 more damage by locking 2nd Aye
        assertThat(isProvidedUsable(tJibAdv, jibAdv, "200704:aye_prevent_damage", tJibAdv.alice())).isTrue();
        tJibAdv.playAction(tJibAdv.alice(), "200704:aye_prevent_damage", tJibAdv.alice(), jibAdv,
                Arg.of(Attributes.TARGET_MINION, ally), Arg.of(Attributes.AMOUNT, "1"));
        assertThat(jibAdv.blood()).isEqualTo(7);
        assertThat(List.of(aye1, aye2).stream().filter(a -> a.optionalBoolean(Attributes.LOCKED, false)).count())
                .isEqualTo(2);
        assertThat(cAye.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);
        cAye.enterEndOfCombat();
        tJibAdv.finishCombat();

        // 200710 Joe "Boot" Hill: +1 stealth (D) enter combat with werewolf + 1 optional maneuver in that combat
        CardTestHarness tJoe = CardTestHarness.twoPlayer();
        CardView joe = tJoe.spawnVampire(tJoe.alice(), VAMP_JOE_BOOT_HILL, 7);
        CardView bobWolf = tJoe.spawnAlly(tJoe.bob(), CARD_RENEGADE_GAROU, 3);
        CardView bobVamp = tJoe.spawnVampire(tJoe.bob(), VAMP_CAM_SMALL, 2);
        tJoe.game().reconcile();
        tJoe.enterMinionPhase(tJoe.alice());
        tJoe.playAction(tJoe.alice(), "200710:enter_combat_werewolf", joe, joe,
                Arg.of(Attributes.TARGET_MINION, bobWolf));
        assertThat(tJoe.currentAction().stealth()).isEqualTo(1);
        tJoe.resolveCurrentActionUnblocked();
        CombatView cWolf = tJoe.currentCombat();
        cWolf.setStep(CombatStep.DETERMINE_RANGE);
        assertThat(cWolf.availableManeuverGrants(joe.id())).isNotEmpty();
        cWolf.enterEndOfCombat();
        tJoe.finishCombat();
        // In a normal combat, Joe does NOT get the maneuver
        CombatView cNorm = tJoe.startCombatAtStep(joe, bobVamp, CombatStep.DETERMINE_RANGE, tJoe.alice());
        assertThat(cNorm.availableManeuverGrants(joe.id())).isEmpty();
        cNorm.enterEndOfCombat();
        tJoe.finishCombat();

        // 200711 Johan Wrede: while bleeding, any older vampire (even locked) burns 1 blood to reduce bleed by 1
        CardTestHarness tJohan = CardTestHarness.twoPlayer();
        CardView johan = tJohan.spawnVampire(tJohan.alice(), VAMP_JOHAN_WREDE, 1);
        CardView bobOlder = tJohan.spawnVampire(tJohan.bob(), VAMP_SABBAT_SMALL, 3);
        bobOlder.set(Attributes.LOCKED, true);
        CardView bobEqual = tJohan.spawnVampire(tJohan.bob(), VAMP_JAGGEDY_ANDY, 1);
        tJohan.game().reconcile();
        tJohan.enterMinionPhase(tJohan.alice());
        ActionView johanBleed = tJohan.declareBleed(tJohan.alice(), johan);
        assertThat(isProvidedUsable(tJohan, johan, "200711:older_vampire_reduce_bleed", bobOlder)).isTrue();
        assertThat(isProvidedUsable(tJohan, johan, "200711:older_vampire_reduce_bleed", bobEqual)).isFalse();
        tJohan.playAction(tJohan.bob(), "200711:older_vampire_reduce_bleed", bobOlder, johan);
        assertThat(bobOlder.blood()).isEqualTo(2);
        assertThat(johanBleed.bleedAmount()).isEqualTo(0);
        tJohan.resolveCurrentActionUnblocked();

        // 200713 Johannes Castelein: canceling political action card OR referendum burns 2 pool from canceler
        CardTestHarness tJoh = CardTestHarness.twoPlayer();
        CardView johannes = tJoh.spawnVampire(tJoh.alice(), VAMP_JOHANNES_CASTELEIN, 9);
        CardView krc1 = tJoh.spawnHandCard(tJoh.alice(), CARD_KRC);
        CardView krc2 = tJoh.spawnHandCard(tJoh.alice(), CARD_KRC);
        CardView di = tJoh.spawnHandCard(tJoh.bob(), CARD_DIRECT_INTERVENTION);
        CardView bobVoter = tJoh.spawnVampire(tJoh.bob(), VAMP_CAM_SMALL, 2);
        CardView dt = tJoh.spawnHandCard(tJoh.bob(), CARD_DELAYING_TACTICS);
        tJoh.game().reconcile();
        // Path A: Direct Intervention cancels Political Action played by Johannes -> Bob burns 1 (DI) + 2 (Johannes) = 3 pool
        tJoh.enterMinionPhase(tJoh.alice());
        tJoh.bob().set(Attributes.MASTER_ACTIONS, 1);
        int bobPoolBeforeDI = tJoh.bob().pool();
        String krcActionId = krc1.card().gameActions(tJoh.game()).findFirst().orElseThrow().id();
        tJoh.chooseAction(tJoh.alice(), krcActionId, johannes, krc1);
        tJoh.chooseAction(tJoh.bob(), di.card().gameActions(tJoh.game()).findFirst().orElseThrow().id(), tJoh.bob(), di);
        tJoh.passCancelWindow();
        assertThat(tJoh.bob().pool()).isEqualTo(bobPoolBeforeDI - 3);
        // Path B: Delaying Tactics cancels referendum called by Johannes -> Bob burns 2 pool
        johannes.set(Attributes.LOCKED, false);
        int bobPoolBeforeDT = tJoh.bob().pool();
        tJoh.playFirstUsableAction(tJoh.alice(), johannes, krc2);
        tJoh.resolveCurrentActionUnblocked();
        tJoh.advanceReferendumTo(ReferendumState.POLLING);
        tJoh.passReferendumImpulse(tJoh.alice());
        tJoh.playFirstUsableAction(tJoh.bob(), bobVoter, dt);
        assertThat(tJoh.bob().pool()).isEqualTo(bobPoolBeforeDT - 2);

        // 200715 John "Cop90" O'Malley: (D) 1 conviction enter combat with monster (not Mortal/Imbued)
        CardTestHarness tCop = CardTestHarness.twoPlayer();
        CardView cop = tCop.spawnVampire(tCop.alice(), IMB_JOHN_COP90, 4);
        StandardGameActions.addConviction(cop, 1);
        CardView bobGhoul = tCop.spawnAlly(tCop.bob(), CARD_WAR_GHOUL, 4);
        CardView bobMortal = tCop.spawnAlly(tCop.bob(), CARD_CARLTON, 3);
        CardView bobImb = tCop.spawnVampire(tCop.bob(), IMB_JENNIFER, 4);
        tCop.game().reconcile();
        assertThat(CardRequirements.isMonster().test(tCop.game(), bobGhoul)).isTrue();
        assertThat(CardRequirements.isMonster().test(tCop.game(), bobMortal)).isFalse();
        assertThat(CardRequirements.isMonster().test(tCop.game(), bobImb)).isFalse();
        tCop.enterMinionPhase(tCop.alice());
        tCop.playAction(tCop.alice(), "200715:enter_combat_monster", cop, cop,
                Arg.of(Attributes.TARGET_MINION, bobGhoul));
        tCop.resolveCurrentActionUnblocked();
        assertThat(StandardGameActions.convictionCount(cop)).isEqualTo(0);
        assertThat(tCop.game().view().currentCombat()).isPresent();
        tCop.currentCombat().enterEndOfCombat();
        tCop.finishCombat();

        // 200720 Josef von Bauren: discard-phase random discard repeatable with 2 discard actions [ANK 20190725]
        CardTestHarness tJos = CardTestHarness.threePlayer();
        CardView josef = tJos.spawnVampire(tJos.alice(), VAMP_JOSEF_VON_BAUREN, 11);
        CardView b1 = tJos.spawnHandCard(tJos.bob(), CARD_BLOOD_DOLL);
        CardView b2 = tJos.spawnHandCard(tJos.bob(), CARD_MAGNUM);
        tJos.spawnLibraryCard(tJos.bob(), CARD_IVORY_BOW);
        tJos.spawnLibraryCard(tJos.bob(), CARD_IVORY_BOW);
        tJos.game().reconcile();
        tJos.enterDiscardPhase(tJos.alice());
        tJos.alice().set(Attributes.DISCARD_ACTIONS, 2);
        josef.set(Attributes.JOSEF_FORCED_DISCARD_CARD, b1.id());
        tJos.playAction(tJos.alice(), "200720:discard_neighbor_random", tJos.alice(), josef,
                Arg.of(Attributes.TARGET_PLAYER, tJos.bob().id()));
        assertThat(b1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tJos.alice().discardActions()).isEqualTo(1);
        // Repeatable because controller has another discard phase action!
        josef.set(Attributes.JOSEF_FORCED_DISCARD_CARD, b2.id());
        assertThat(isProvidedUsable(tJos, josef, "200720:discard_neighbor_random", tJos.alice())).isTrue();
        tJos.playAction(tJos.alice(), "200720:discard_neighbor_random", tJos.alice(), josef,
                Arg.of(Attributes.TARGET_PLAYER, tJos.bob().id()));
        assertThat(b2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tJos.alice().discardActions()).isEqualTo(0);

        // 200721 Joseph Cambridge (+1 stealth political) & 200731 Jubal (+1 intercept vs Ministry)
        CardTestHarness tJC = CardTestHarness.twoPlayer();
        CardView cambridge = tJC.spawnVampire(tJC.alice(), VAMP_JOSEPH_CAMBRIDGE, 6);
        CardView jubal = tJC.spawnVampire(tJC.alice(), VAMP_JUBAL, 6);
        CardView bobMinistry = tJC.spawnVampire(tJC.bob(), VAMP_MINISTRY, 5);
        CardView krcJC = tJC.spawnHandCard(tJC.alice(), CARD_KRC);
        tJC.game().reconcile();
        tJC.enterMinionPhase(tJC.alice());
        tJC.playFirstUsableAction(tJC.alice(), cambridge, krcJC);
        assertThat(tJC.currentAction().stealth()).isEqualTo(2); // 1 political + 1 Joseph Cambridge
        tJC.resolveCurrentActionUnblocked();
        tJC.currentReferendum().cancel();
        tJC.game().handleAllEvents();
        tJC.enterMinionPhase(tJC.bob());
        tJC.declareBleed(tJC.bob(), bobMinistry);
        tJC.passActionImpulseTo(tJC.alice());
        tJC.declareBlock(tJC.alice(), jubal);
        assertThat(tJC.currentAction().intercept()).isEqualTo(1); // +1 vs Ministry
        tJC.currentAction().failCurrentBlock();
        tJC.resolveCurrentActionUnblocked();

        // 200738 Juniper: +1 stealth (D) steals ready ally from predator/prey (keeps READY, enforces NRA)
        CardTestHarness tJun = CardTestHarness.twoPlayer();
        CardView juniper = tJun.spawnVampire(tJun.alice(), VAMP_JUNIPER, 6);
        CardView bobAlly = tJun.spawnAlly(tJun.bob(), CARD_CARLTON, 3);
        CardView allyGun = tJun.attachInPlayCard(tJun.bob(), bobAlly, CARD_MAGNUM);
        tJun.game().reconcile();
        tJun.enterMinionPhase(tJun.alice());
        tJun.playAction(tJun.alice(), "200738:steal_neighbor_ally", juniper, juniper,
                Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(tJun.currentAction().stealth()).isEqualTo(1);
        tJun.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(tJun.alice().id());
        assertThat(bobAlly.region()).isEqualTo(Region.READY);
        assertThat(allyGun.controllerId()).isEqualTo(tJun.alice().id());
    }

    // =========================================================================
    // 4. All P1 & P2 Systemic Fixes + UNTESTED_ONLY Spot Checks
    // =========================================================================

    @Test
    void p1AndP2SystemicFixesAndUntestedSpotChecks() {
        // 200651 Ozzy Hyde-White: OZZY_DIE_RESULT clears at next unlock phase even while in torpor
        CardTestHarness tOz = CardTestHarness.twoPlayer();
        CardView ozzy = tOz.spawnVampire(tOz.alice(), VAMP_OZZY, 8);
        ozzy.set(CryptCardHelpers.OZZY_FORCED_ROLL, 1);
        tOz.advanceToNextUnlock(tOz.alice());
        assertThat(ozzy.optionalInteger(CryptCardsJ.OZZY_DIE_RESULT, 0)).isEqualTo(1);
        ozzy.moveTo(Region.TORPOR);
        tOz.advanceToNextUnlock(tOz.bob());
        tOz.advanceToNextUnlock(tOz.alice());
        assertThat(ozzy.optionalInteger(CryptCardsJ.OZZY_DIE_RESULT, 0)).isEqualTo(0);

        // 200652 Jack: usable in torpor [LSJ 20011022]
        CardTestHarness tJack = CardTestHarness.twoPlayer();
        CardView jackTorpor = tJack.spawnTorporVampire(tJack.alice(), VAMP_JACK, 6);
        jackTorpor.set(Attributes.LOCKED, false);
        CardView locCard = tJack.spawnHandCard(tJack.alice(), CARD_POWERBASE_MTL);
        tJack.game().reconcile();
        tJack.enterMasterPhase(tJack.alice(), 1);
        assertThat(isProvidedUsable(tJack, jackTorpor, "200652:lock_location_discount", tJack.alice())).isTrue();
        tJack.playAction(tJack.alice(), "200652:lock_location_discount", tJack.alice(), jackTorpor);
        assertThat(jackTorpor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tJack.game(), locCard.card(), locCard, GameActionType.MASTER, null, tJack.alice(), null, 0, 3, 0, 0))
                .poolCost()).isEqualTo(2);

        // 200653 Jack Dawson: replaces hand card on weapon equip, arms ONLY on UNCONTROLLED -> READY
        CardTestHarness tJD = CardTestHarness.twoPlayer();
        CardView jdUnctrl = tJD.spawnUncontrolled(tJD.alice(), VAMP_JACK_DAWSON, 8);
        for (int i = 0; i < 6; i++) {
            tJD.spawnHandCard(tJD.alice(), CARD_BLOOD_DOLL);
        }
        CardView jdGun = tJD.spawnHandCard(tJD.alice(), CARD_MAGNUM);
        tJD.spawnLibraryCard(tJD.alice(), CARD_BLOOD_DOLL);
        tJD.game().reconcile();
        jdUnctrl.moveTo(Region.READY);
        tJD.game().reconcile();
        assertThat(tJD.alice().hand()).hasSize(7);
        tJD.playAction(tJD.alice(), "200653:equip_weapon_on_ready", tJD.alice(), jdUnctrl,
                Arg.of(Attributes.TARGET_CARD, jdGun));
        assertThat(jdGun.optionalId(Attributes.ATTACHED_TO)).contains(jdUnctrl.id());
        assertThat(tJD.alice().hand()).hasSize(7); // Replaced!

        // 200667 Jalan-Aajav: normal-only prevention (Rolling with the Punches) works when agg treated as normal
        CardTestHarness tJalan = CardTestHarness.twoPlayer();
        CardView jalan = tJalan.spawnVampire(tJalan.alice(), VAMP_JALAN, 9);
        CardView attacker = tJalan.spawnVampire(tJalan.bob(), VAMP_SABBAT_SMALL, 3);
        CardView rolling = tJalan.spawnHandCard(tJalan.alice(), CARD_ROLLING_PUNCHES);
        tJalan.game().reconcile();
        CombatView cJalan = tJalan.startCombatAtStep(jalan, attacker, CombatStep.DAMAGE_RESOLUTION, tJalan.alice());
        cJalan.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cJalan.nextDamageSequence())
                .targetMinionId(jalan.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(attacker.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        tJalan.playAction(tJalan.alice(), "200667:agg_as_normal", tJalan.alice(), jalan);
        tJalan.playFirstUsableAction(tJalan.alice(), jalan, rolling);
        assertThat(cJalan.availablePreventionGrants(jalan.id())).isNotEmpty();
        cJalan.enterEndOfCombat();
        tJalan.finishCombat();

        // 200670 Jan Pieterzoon (ADV): canceling Gehenna Event marks Event played [ANK 20190104]
        CardTestHarness tJan = CardTestHarness.twoPlayer();
        CardView janAdv = tJan.spawnVampire(tJan.alice(), VAMP_JAN_ADV, 7);
        CardView bobGehenna = tJan.spawnHandCard(tJan.bob(), CARD_ANTHELIOS);
        tJan.game().reconcile();
        tJan.enterDiscardPhase(tJan.bob());
        String gehennaId = bobGehenna.card().gameActions(tJan.game())
                .filter(d -> d.type() == GameActionType.EVENT)
                .findFirst().orElseThrow().id();
        tJan.chooseAction(tJan.bob(), gehennaId, tJan.bob(), bobGehenna);
        tJan.chooseAction(tJan.alice(), "200670:cancel_gehenna", tJan.alice(), janAdv);
        assertThat(tJan.game().view().optionalBoolean(Attributes.EVENT_PLAYED_THIS_TURN, false)).isTrue();
        assertThat(tJan.bob().discardActions()).isEqualTo(0);
        assertThat(StandardGameActions.hasEventBeenPlayedThisGame(tJan.game(), CARD_ANTHELIOS)).isTrue();

        // 200677 Jara Drory: free peek sets PRIVATE_PEEK_VIEWER; swap excludes crypt cards
        CardTestHarness tJara = CardTestHarness.twoPlayer();
        CardView jara = tJara.spawnVampire(tJara.alice(), VAMP_JARA, 7);
        CardView bobHand = tJara.spawnHandCard(tJara.bob(), CARD_MAGNUM);
        CardView bobCryptAsh = tJara.spawnVampire(tJara.bob(), VAMP_CAM_SMALL, 2);
        bobCryptAsh.moveTo(Region.ASH_HEAP);
        tJara.game().reconcile();
        tJara.enterUnlockPhase(tJara.alice());
        jara.set(CryptCardsJ.JARA_FORCED_HAND_CARD, bobHand.id());
        tJara.playAction(tJara.alice(), "200677:unlock_look_predator", tJara.alice(), jara);
        assertThat(jara.blood()).isEqualTo(7); // Free peek!
        assertThat(bobHand.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(tJara.alice().id());
        // Only a crypt card in predator's ash heap -> swap action is NOT usable
        assertThat(isProvidedUsable(tJara, jara, "200677:unlock_swap_predator", tJara.alice())).isFalse();

        // 200678 Jaroslav Pascek: skips Sabbat vampire with Secure Haven [RTR 20080808]
        CardTestHarness tJaro = CardTestHarness.twoPlayer();
        CardView jaroslav = tJaro.spawnVampire(tJaro.alice(), VAMP_JAROSLAV, 10);
        CardView sabSafe = tJaro.spawnVampire(tJaro.bob(), VAMP_SABBAT_SMALL, 3);
        CardView sabOpen = tJaro.spawnVampire(tJaro.bob(), VAMP_SABBAT_SMALL, 3);
        tJaro.attachInPlayCard(tJaro.bob(), sabSafe, CARD_SECURE_HAVEN);
        tJaro.game().reconcile();
        tJaro.enterMinionPhase(tJaro.alice());
        tJaro.playAction(tJaro.alice(), "200678:damage_prey_sabbat", jaroslav, jaroslav,
                Arg.of(Attributes.TARGET_PLAYER, tJaro.bob().id()));
        tJaro.resolveCurrentActionUnblocked();
        assertThat(sabSafe.blood()).isEqualTo(3); // Protected by Secure Haven!
        assertThat(sabOpen.blood()).isEqualTo(2); // Took 1 damage

        // 200679 Jason, The World's Voice: +1 bleed disallowed in POST_ACTION [ANK 20231124]
        CardTestHarness tJason = CardTestHarness.twoPlayer();
        CardView jason = tJason.spawnVampire(tJason.alice(), VAMP_JASON_WORLDS_VOICE, 8);
        tJason.enterMinionPhase(tJason.alice());
        ActionView jasonBleed = tJason.declareBleed(tJason.alice(), jason);
        assertThat(isProvidedUsable(tJason, jason, "200679:burn_for_bleed", tJason.alice())).isTrue();
        jasonBleed.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        assertThat(isProvidedUsable(tJason, jason, "200679:burn_for_bleed", tJason.alice())).isFalse();
        jasonBleed.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        tJason.resolveCurrentActionUnblocked();

        // 200680 + 200681 Javier Montoya: base -1 rescue discount survives merge!
        CardTestHarness tJav = CardTestHarness.twoPlayer();
        CardView javMerged = tJav.spawnVampire(tJav.alice(), VAMP_JAVIER_ADV, 9);
        javMerged.set(Attributes.MERGED, true);
        javMerged.set(Attributes.MERGED_CARD_ID, VAMP_JAVIER);
        CardView torporFriend = tJav.spawnTorporVampire(tJav.alice(), VAMP_CAM_SMALL, 1);
        tJav.game().reconcile();
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(tJav.game(), javMerged, torporFriend))
                .isEqualTo(1);

        // 200694 Jeremy MacNeil (ADV): INDEPENDENT when unmerged, ANARCH Baron of Los Angeles when merged
        CardTestHarness tJM = CardTestHarness.twoPlayer();
        CardView jmAdv = tJM.spawnVampire(tJM.alice(), VAMP_JEREMY_MACNEIL_ADV, 8);
        tJM.game().reconcile();
        assertThat(jmAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        jmAdv.set(Attributes.MERGED, true);
        assertThat(jmAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(jmAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(jmAdv.value(Attributes.CITY).value()).isEqualTo("Los Angeles");

        // 200695 Jeremy Talbot: mandatory unlock action lets Edge +1 pool flip odd -> even parity first!
        CardTestHarness tJT = CardTestHarness.twoPlayer();
        CardView jt = tJT.spawnVampire(tJT.alice(), VAMP_JEREMY_TALBOT, 2);
        tJT.alice().set(Attributes.POOL, 29); // odd
        tJT.game().view().set(Attributes.EDGE_HOLDER, tJT.alice().id());
        tJT.advanceToNextUnlock(tJT.alice());
        assertThat(jt.blood()).isEqualTo(2); // did NOT auto-fire yet
        tJT.playAction(tJT.alice(), StandardGameActions.EDGE_UNLOCK_POOL, tJT.alice(), null);
        assertThat(tJT.alice().pool()).isEqualTo(30); // flipped to even!
        tJT.playAction(tJT.alice(), "200695:unlock_blood", tJT.alice(), jt);
        assertThat(jt.blood()).isEqualTo(3); // gained 1 blood!

        // 200696 Jeremy "Wix" & 200734 Julia Prima: NRA prevents second bleed after unlocking
        CardTestHarness tNra = CardTestHarness.twoPlayer();
        CardView wix = tNra.spawnVampire(tNra.alice(), VAMP_JEREMY_WIX, 5);
        CardView julia = tNra.spawnVampire(tNra.alice(), VAMP_JULIA_PRIMA, 7);
        tNra.enterMinionPhase(tNra.alice());
        tNra.playAction(tNra.alice(), "200696:bleed", wix, wix);
        tNra.resolveCurrentActionUnblocked();
        wix.set(Attributes.LOCKED, false);
        assertThat(wix.gameActions().stream().filter(d -> "200696:bleed".equals(d.id()))
                .anyMatch(d -> d.isUsable(tNra.game(), wix))).isFalse();
        tNra.playAction(tNra.alice(), "200734:bleed_any", julia, julia,
                Arg.of(Attributes.TARGET_PLAYER, tNra.bob().id()));
        tNra.resolveCurrentActionUnblocked();
        julia.set(Attributes.LOCKED, false);
        assertThat(julia.gameActions().stream().filter(d -> "200734:bleed_any".equals(d.id()))
                .anyMatch(d -> d.isUsable(tNra.game(), julia))).isFalse();

        // 200697 Jerry: includes New Blood (Chicago) even controlled by opponent; excludes Angelo!
        CardTestHarness tJerry = CardTestHarness.twoPlayer();
        CardView jerry = tJerry.spawnVampire(tJerry.alice(), VAMP_JERRY, 5);
        CardView newBlood = tJerry.spawnVampire(tJerry.bob(), VAMP_NEW_BLOOD, 1);
        newBlood.set(Card.SUBTYPE, "Chicago");
        CardView angelo = tJerry.spawnVampire(tJerry.alice(), VAMP_ANGELO, 2);
        tJerry.game().reconcile();
        tJerry.enterMasterPhase(tJerry.alice(), 1);
        assertThat(isProvidedUsable(tJerry, jerry, "200697:circle_move_blood", tJerry.alice())).isTrue();
        tJerry.playAction(tJerry.alice(), "200697:circle_move_blood", tJerry.alice(), jerry,
                Arg.of(Attributes.TARGET_MINION, jerry), Arg.of(CryptCardsJ.JERRY_RECIPIENT_MINION, newBlood));
        assertThat(jerry.blood()).isEqualTo(4);
        assertThat(newBlood.blood()).isEqualTo(2);
        // If only Jerry and Angelo are in play (New Blood in torpor), Jerry's ability is NOT usable
        newBlood.moveTo(Region.TORPOR);
        assertThat(angelo.isInPlay()).isTrue();
        assertThat(isProvidedUsable(tJerry, jerry, "200697:circle_move_blood", tJerry.alice())).isFalse();

        // 200705 Jimmy Dunn: non-contesting illusion does NOT burn real Jimmy [LSJ 19991110];
        // influencing out second Jimmy burns first without contesting [RTR 20180303]
        CardTestHarness tJim = CardTestHarness.twoPlayer();
        CardView jim1 = tJim.spawnVampire(tJim.alice(), VAMP_JIMMY_DUNN, 4);
        CardView illusion = tJim.spawnVampire(tJim.bob(), VAMP_JIMMY_DUNN, 4);
        illusion.set(Attributes.OPTION, "illusionRemoveAfterCombat");
        tJim.game().queue().push(Events.checkGameState());
        tJim.game().handleAllEvents();
        assertThat(jim1.region()).isEqualTo(Region.READY); // NOT burned by illusion!
        illusion.moveTo(Region.REMOVED);
        CardView jim2 = tJim.spawnUncontrolled(tJim.alice(), VAMP_JIMMY_DUNN, 4);
        tJim.game().view().set(Attributes.ACTIVE_PLAYER, tJim.alice().id());
        tJim.game().view().set(Attributes.PHASE, Phase.INFLUENCE);
        tJim.playAction(tJim.alice(), StandardGameActions.INFLUENCE_OUT, jim2, null);
        assertThat(jim1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(jim2.region()).isEqualTo(Region.READY);
        assertThat(jim2.isContested()).isFalse();

        // 200708 Joaquin Murietta: +1 damage at long range with .44 Magnum (gun), +0 with Ivory Bow (notGun)
        CardTestHarness tJoaq = CardTestHarness.twoPlayer();
        CardView joaquin = tJoaq.spawnVampire(tJoaq.alice(), VAMP_JOAQUIN, 9);
        CardView target = tJoaq.spawnVampire(tJoaq.bob(), VAMP_JANN_BERGER, 10);
        CardView bow = tJoaq.attachInPlayCard(tJoaq.alice(), joaquin, CARD_IVORY_BOW);
        tJoaq.game().reconcile();
        CombatView cBow = tJoaq.startCombatAtStep(joaquin, target, CombatStep.CHOOSE_STRIKES, tJoaq.alice());
        cBow.setRange(CombatRange.LONG);
        tJoaq.chooseWeaponStrike(tJoaq.alice(), bow);
        tJoaq.chooseStrike(tJoaq.bob(), StrikeKind.NONE);
        int bowDmg = cBow.pendingDamagePackets().stream()
                .filter(p -> target.id().equals(p.targetMinionId()))
                .mapToInt(DamagePacket::initialAmount)
                .sum();
        assertThat(bowDmg).isEqualTo(1); // Ivory Bow base 1 agg, NO +1 gun bonus!
        cBow.enterEndOfCombat();
        tJoaq.finishCombat();

        // 200709 Joaquina Amaya: +0 stealth activating equipped Bomb: Burn Location (not an equip action)
        CardTestHarness tJq = CardTestHarness.twoPlayer();
        CardView joaquina = tJq.spawnVampire(tJq.alice(), VAMP_JOAQUINA, 6);
        CardView bomb = tJq.attachInPlayCard(tJq.alice(), joaquina, CARD_BOMB);
        CardView bobLoc = tJq.spawnInPlayCard(tJq.bob(), CARD_POWERBASE_MTL);
        tJq.game().reconcile();
        tJq.enterMinionPhase(tJq.alice());
        tJq.playAction(tJq.alice(), CARD_BOMB + ":burn_location", joaquina, bomb,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        assertThat(tJq.currentAction().stealth()).isEqualTo(0);
        tJq.resolveCurrentActionUnblocked();

        // 200712 Johann Matheson: Ecstasy & The Jones cannot target Johann
        CardTestHarness tMat = CardTestHarness.twoPlayer();
        CardView johann = tMat.spawnVampire(tMat.alice(), VAMP_JOHANN_MATHESON, 4);
        CardView bobSer = tMat.spawnVampire(tMat.bob(), VAMP_BIG_SERPENTIS, 6);
        CardView ecstasy = tMat.spawnHandCard(tMat.bob(), CARD_ECSTASY);
        CardView theJones = tMat.spawnHandCard(tMat.bob(), CARD_THE_JONES);
        tMat.game().reconcile();
        tMat.enterMinionPhase(tMat.alice());
        tMat.declareBleed(tMat.alice(), johann);
        tMat.passActionImpulseTo(tMat.bob());
        assertThat(ecstasy.card().gameActions(tMat.game())
                .anyMatch(d -> d.isUsable(tMat.game(), ecstasy, bobSer))).isFalse();
        tMat.resolveCurrentActionUnblocked();
        CombatView cMat = tMat.startCombatAtStep(johann, bobSer, CombatStep.CHOOSE_STRIKES, tMat.bob());
        assertThat(theJones.card().gameActions(tMat.game())
                .anyMatch(d -> d.isUsable(tMat.game(), theJones, bobSer))).isFalse();
        cMat.enterEndOfCombat();
        tMat.finishCombat();

        // 200722 Joseph DiGiaccomo: does NOT unlock on pre-existing location; DOES unlock on re-played location
        CardTestHarness tDiG = CardTestHarness.twoPlayer();
        CardView preLoc = tDiG.spawnInPlayCard(tDiG.bob(), CARD_POWERBASE_MTL);
        CardView joseph = tDiG.spawnVampire(tDiG.alice(), VAMP_JOSEPH_DIGIACCOMO, 6);
        joseph.set(Attributes.LOCKED, true);
        tDiG.game().queue().push(Events.checkGameState());
        tDiG.game().handleAllEvents();
        assertThat(joseph.optionalBoolean(Attributes.LOCKED, false)).isTrue(); // Pre-existing does NOT unlock!
        preLoc.moveTo(Region.ASH_HEAP);
        preLoc.moveTo(Region.IN_PLAY); // Re-played location DOES unlock!
        assertThat(joseph.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 200725 Josette: transfers attached cards' controller & enforces NRA
        CardTestHarness tJosette = CardTestHarness.twoPlayer();
        CardView josette = tJosette.spawnVampire(tJosette.alice(), VAMP_JOSETTE, 8);
        CardView torpVamp = tJosette.spawnTorporVampire(tJosette.bob(), VAMP_CAM_SMALL, 2);
        CardView torpGun = tJosette.attachInPlayCard(tJosette.bob(), torpVamp, CARD_MAGNUM);
        tJosette.game().reconcile();
        tJosette.enterMinionPhase(tJosette.alice());
        tJosette.playAction(tJosette.alice(), "200725:steal_torpor", josette, josette,
                Arg.of(Attributes.TARGET_MINION, torpVamp));
        tJosette.resolveCurrentActionUnblocked();
        assertThat(torpVamp.controllerId()).isEqualTo(tJosette.alice().id());
        assertThat(torpGun.controllerId()).isEqualTo(tJosette.alice().id());
        josette.set(Attributes.LOCKED, false);
        tJosette.spawnTorporVampire(tJosette.bob(), VAMP_SABBAT_SMALL, 2);
        assertThat(josette.gameActions().stream().filter(d -> "200725:steal_torpor".equals(d.id()))
                .anyMatch(d -> d.isUsable(tJosette.game(), josette))).isFalse();

        // 200733 Juggler: dodge effect is single-use STRIKE duration, NOT offered on additional strike pass
        CardTestHarness tJug = CardTestHarness.twoPlayer();
        CardView juggler = tJug.spawnVampire(tJug.alice(), VAMP_JUGGLER, 7);
        CardView jugOpp = tJug.spawnVampire(tJug.bob(), VAMP_SABBAT_SMALL, 3);
        tJug.game().reconcile();
        CombatView cJug = tJug.startCombatAtStep(juggler, jugOpp, CombatStep.CHOOSE_STRIKES, tJug.alice());
        cJug.setRange(CombatRange.LONG);
        tJug.playAction(tJug.alice(), "200733:long_dodge_add_strike", juggler, juggler);
        tJug.chooseStrike(tJug.bob(), StrikeKind.NONE);
        // After strike pass 0 resolves, Juggler enters additional strike pass -> dodge must NOT be offered again!
        assertThat(cJug.legalStrikeCandidates(juggler.id()).stream()
                .noneMatch(s -> s.kind() == StrikeKind.DODGE)).isTrue();
        cJug.enterEndOfCombat();
        tJug.finishCombat();

        // 200736 Julio Martinez: enforces impulse and resets CONSECUTIVE_PASSES to 0
        CardTestHarness tJulM = CardTestHarness.twoPlayer();
        CardView camActor = tJulM.spawnVampire(tJulM.alice(), VAMP_JOST_WERNER, 6);
        camActor.set(Attributes.SECT, Sect.CAMARILLA);
        CardView julio = tJulM.spawnVampire(tJulM.bob(), VAMP_JULIO_MARTINEZ, 9);
        tJulM.enterMinionPhase(tJulM.alice());
        ActionView actJul = tJulM.declareBleed(tJulM.alice(), camActor);
        tJulM.passActionImpulseTo(tJulM.bob());
        tJulM.declareBlock(tJulM.bob(), julio);
        // Bob holds impulse in BLOCK_ATTEMPT
        actJul.set(Attributes.CONSECUTIVE_PASSES, 1);
        tJulM.playAction(tJulM.bob(), "200736:burn_for_intercept", tJulM.bob(), julio);
        assertThat(actJul.intercept()).isEqualTo(1);
        assertThat(actJul.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isEqualTo(0);
        actJul.failCurrentBlock();
        tJulM.resolveCurrentActionUnblocked();

        // 200737 Julius: burns immediately on MINION_ENTER_TORPOR without manual checkGameState
        CardTestHarness tJulius = CardTestHarness.twoPlayer();
        CardView julius = tJulius.spawnVampire(tJulius.alice(), VAMP_JULIUS, 1);
        tJulius.pushAndHandle(Events.changeMinionRegion(julius.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(julius.region()).isEqualTo(Region.ASH_HEAP);

        // 201698 Juliet Parr: does NOT grant +2 hand size if in torpor when referendum passes
        CardTestHarness tParr = CardTestHarness.twoPlayer();
        CardView parr = tParr.spawnVampire(tParr.alice(), VAMP_JULIET_PARR, 9);
        CardView krcParr = tParr.spawnHandCard(tParr.alice(), CARD_KRC);
        tParr.enterMinionPhase(tParr.alice());
        tParr.playFirstUsableAction(tParr.alice(), parr, krcParr);
        tParr.resolveCurrentActionUnblocked();
        tParr.advanceReferendumTo(ReferendumState.POLLING);
        tParr.castVotes(tParr.alice(), parr, VoteSide.FOR, 3);
        parr.moveTo(Region.TORPOR);
        tParr.passReferendumImpulse(tParr.alice());
        tParr.passReferendumImpulse(tParr.bob());
        assertThat(tParr.alice().optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0)).isEqualTo(0);

        // 201758 Jürgen, The Libertine: 1-life ally burns on block attempt & aborts block cleanly
        CardTestHarness tJur = CardTestHarness.twoPlayer();
        CardView jurgen = tJur.spawnVampire(tJur.alice(), VAMP_JURGEN, 8);
        CardView ally1Life = tJur.spawnAlly(tJur.bob(), CARD_CARLTON, 1);
        CardView ally2Life = tJur.spawnAlly(tJur.bob(), CARD_WAR_GHOUL, 2);
        tJur.game().reconcile();
        tJur.enterMinionPhase(tJur.alice());
        ActionView jurAct = tJur.declareBleed(tJur.alice(), jurgen);
        tJur.passActionImpulseTo(tJur.bob());
        tJur.declareBlock(tJur.bob(), ally1Life);
        // 1-life ally burned to ash heap and block attempt aborted back to SELECT_BLOCKERS!
        assertThat(ally1Life.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(jurAct.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        // 2-life ally pays 1 life (survives with 1 life) and enters BLOCK_ATTEMPT
        tJur.passActionImpulseTo(tJur.bob());
        tJur.declareBlock(tJur.bob(), ally2Life);
        assertThat(ally2Life.region()).isEqualTo(Region.READY);
        assertThat(ally2Life.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(jurAct.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        jurAct.failCurrentBlock();
        tJur.resolveCurrentActionUnblocked();

        // UNTESTED_ONLY spot checks (200727 Jost Werner, 200730 Juanita Santiago, 200714, 201523)
        CardTestHarness tSpot = CardTestHarness.twoPlayer();
        CardView jost = tSpot.spawnVampire(tSpot.alice(), VAMP_JOST_WERNER, 6);
        CardView juanita = tSpot.spawnVampire(tSpot.alice(), VAMP_JUANITA, 4);
        CardView worringen = tSpot.spawnVampire(tSpot.alice(), VAMP_JOHANNES_WORRINGEN, 6);
        CardView rouge = tSpot.spawnVampire(tSpot.alice(), VAMP_JACQUES_ROUGE, 6);
        tSpot.enterMinionPhase(tSpot.alice());
        ActionView jostBleed = tSpot.declareBleed(tSpot.alice(), jost);
        assertThat(jostBleed.stealth()).isEqualTo(1);
        tSpot.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isNonSterile().test(tSpot.game(), juanita)).isFalse();
        assertThat(worringen.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(worringen.value(Attributes.CITY).value()).isEqualTo("Amsterdam");
        assertThat(rouge.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(rouge.value(Attributes.CITY).value()).isEqualTo("Versailles");
    }
}
