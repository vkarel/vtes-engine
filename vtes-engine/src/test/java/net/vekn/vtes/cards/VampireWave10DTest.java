package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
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
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 10D Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200943}, {@code 200966}, {@code 200976}, {@code 200987}, {@code 200992}, {@code 201075},
 * {@code 201076}, {@code 201087}, {@code 201125}, {@code 201142}, {@code 201170}, {@code 201232},
 * {@code 201257}, {@code 201258}, {@code 201291}, {@code 201325}, {@code 201335}, {@code 201338},
 * {@code 201354}, {@code 201356}).
 */
class VampireWave10DTest {

    private static final String CARD_ALIA = "100039";             // Alia, God's Messenger (Ally)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_CRYPTS_SONS = "100476";      // Crypt's Sons (Retainer)
    private static final String CARD_ENCHANT = "100640";        // Enchant Kindred ([pre] Action)
    private static final String CARD_MAJESTY = "101144";        // Majesty ([pre] Combat, 1 blood, S:CE)
    private static final String CARD_OUTCAST_MAGE = "101337";   // Outcast Mage (Ally, 2 pool)
    private static final String CARD_TASHA = "101943";          // Tasha Morgan (Retainer, 1 pool)
    private static final String CARD_TELEPATHIC = "101950";     // Telepathic Tracking ([aus] Combat)
    private static final String CARD_THEFT_VITAE = "101966";    // Theft of Vitae ([tha] Combat)
    private static final String VAMP_CAM_SMALL = "200080";      // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";         // Carmen (Sabbat, cap 5)
    private static final String VAMP_MINISTRY = "200414";       // Elizabeth Dimitros (Ministry)
    private static final String VAMP_HELENA = "200586";         // Helena (G3, cap 10)

    @Test
    void martinMaxwellMeneleMiguelMinaAndOlgaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView martin = t.spawnVampire(t.alice(), "200943", 3);
        CardView maxwell = t.spawnVampire(t.alice(), "200966", 9);
        CardView menele = t.spawnVampire(t.alice(), "200976", 7);
        CardView miguel = t.spawnVampire(t.alice(), "200987", 7);
        CardView aliceSabbat = t.spawnVampire(t.alice(), VAMP_SABBAT, 5);
        CardView mina = t.spawnVampire(t.alice(), "200992", 2);
        CardView teresita = t.spawnVampire(t.alice(), "201354", 7);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView olga = t.spawnVampire(t.bob(), "201075", 1);
        CardView enchant = t.spawnHandCard(t.alice(), CARD_ENCHANT);
        CardView majestyCardView = t.spawnHandCard(t.alice(), CARD_MAJESTY);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Martin Franckel (200943): -1 bleed vs Methuselah without ready Tremere or Tremere antitribu
        ActionView martinBleedNoTrem = t.declareBleed(t.alice(), martin);
        assertThat(martinBleedNoTrem.bleedAmount()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Once Bob controls a ready Tremere antitribu (Terrell Harding), Martin bleeds normally (1)
        martin.set(Attributes.LOCKED, false);
        CardView bobTremAnti = t.spawnVampire(t.bob(), "201356", 5);
        t.game().reconcile();
        ActionView martinBleedWithTrem = t.declareBleed(t.alice(), martin);
        assertThat(martinBleedWithTrem.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        bobTremAnti.moveTo(Region.TORPOR);
        t.game().reconcile();

        // Maxwell (200966): once/turn burn 1 blood for +1 stealth on [pre] action (Enchant Kindred) when blocked
        CardView bobBlocker = t.spawnVampire(t.bob(), "200001", 4);
        t.game().reconcile();
        t.playFirstUsableAction(t.alice(), maxwell, enchant);
        ActionView preAction = t.currentAction();
        assertThat(preAction).isNotNull();
        int stealthBefore = preAction.stealth();
        int maxwellBlood = maxwell.blood();
        assertThat(isProvidedUsable(t, maxwell, "200966:pre_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, maxwell, "200966:pre_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "200966:pre_stealth", t.alice(), maxwell);
        assertThat(maxwell.blood()).isEqualTo(maxwellBlood - 1);
        assertThat(preAction.stealth()).isEqualTo(stealthBefore + 1);
        assertThat(isProvidedUsable(t, maxwell, "200966:pre_stealth", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Maxwell (200966): untitled Camarilla +1 stealth political action to become Prince of Chicago
        maxwell.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "200966:become_prince_chicago", maxwell, maxwell);
        ActionView princeAct = t.currentAction();
        assertThat(princeAct.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ref.addMinionBonusVotes(maxwell.id(), 1);
        t.castVotes(t.alice(), maxwell, VoteSide.FOR, 1);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(maxwell.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(maxwell.optionalString(Attributes.CITY)).contains("Chicago");
        // Now titled: cannot call Prince of Chicago referendum again
        maxwell.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(maxwell, maxwell))
                .noneMatch(id -> "200966:become_prince_chicago".equals(id));

        // Menele (ADV) (200976): Helena ready -> minion cards cost -1 blood
        Card majestyDef = majestyCardView.card();
        CostModifier.CostContext ctxNoHelena = new CostModifier.CostContext(
                t.game(), majestyDef, majestyCardView, GameActionType.COMBAT, menele, t.alice(), null,
                1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(ctxNoHelena).bloodCost()).isEqualTo(1);
        CardView helena = t.spawnVampire(t.bob(), VAMP_HELENA, 10);
        t.game().reconcile();
        assertThat(CardCostCalculator.effectiveCost(ctxNoHelena).bloodCost()).isZero();

        // Menele (ADV) (200976): unmerged cannot use steal-2 strike; MERGED steals 2 blood at close range
        CombatView unmergedCombat = t.startStandaloneCombat(menele, bobSmall);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(unmergedCombat.legalStrikeCandidates(menele.id()))
                .noneMatch(c -> "200976:combat".equals(c.strikeDefinitionId()));
        unmergedCombat.enterEndOfCombat();
        t.finishCombat();

        menele.set(Attributes.MERGED, true);
        CombatView mergedCombat = t.startStandaloneCombat(menele, bobSmall);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(mergedCombat.legalStrikeCandidates(menele.id()))
                .anyMatch(c -> "200976:combat".equals(c.strikeDefinitionId()));
        int meneleBefore = menele.blood();
        int bobBefore = bobSmall.blood();
        t.chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "200976:combat");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobSmall.blood()).isEqualTo(bobBefore - 2);
        // Menele steals 2 blood (+2) and takes 1 hand strike damage (-1) -> net +1
        assertThat(menele.blood()).isEqualTo(meneleBefore + 1);
        helena.moveTo(Region.TORPOR);

        // Miguel Santo Domingo (200987): burns 1 blood to give another controlled acting Sabbat vampire +1 bleed
        ActionView sabbatBleed = t.declareBleed(t.alice(), aliceSabbat);
        int miguelBefore = miguel.blood();
        assertThat(isProvidedUsable(t, miguel, "200987:boost_sabbat_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200987:boost_sabbat_bleed", t.alice(), miguel);
        assertThat(miguel.blood()).isEqualTo(miguelBefore - 1);
        assertThat(sabbatBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Miguel cannot boost himself
        ActionView miguelSelfBleed = t.declareBleed(t.alice(), miguel);
        assertThat(isProvidedUsable(t, miguel, "200987:boost_sabbat_bleed", t.alice())).isFalse();
        assertThat(miguelSelfBleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Mina Grotius (200992): prey's vampire burned -> Mina gains 3 blood; once/action burn 1 blood for +1 bleed
        int minaBeforeBurn = mina.blood();
        bobSmall.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(mina.blood()).isEqualTo(minaBeforeBurn + 3);

        ActionView minaBleed = t.declareBleed(t.alice(), mina);
        int minaBloodBefore = mina.blood();
        assertThat(isProvidedUsable(t, mina, "200992:burn_for_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200992:burn_for_bleed", t.alice(), mina);
        assertThat(mina.blood()).isEqualTo(minaBloodBefore - 1);
        assertThat(minaBleed.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, mina, "200992:burn_for_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Olga Triminov (201075): Black Hand vampire (Teresita) steals Olga for 1 pool; non-Black Hand cannot
        martin.set(Attributes.LOCKED, false);
        assertThat(isProvidedMinionUsable(t, olga, "201075:black_hand_steal", martin)).isFalse();
        assertThat(isProvidedMinionUsable(t, olga, "201075:black_hand_steal", teresita)).isTrue();
        int alicePoolBefore = t.alice().pool();
        t.playAction(t.alice(), "201075:black_hand_steal", teresita, olga,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, olga));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(olga.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void oliverOwainPieterQuentinRebekahAndSandraWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView oliver = t.spawnVampire(t.alice(), "201076", 9);
        CardView owain = t.spawnVampire(t.alice(), "201087", 8);
        CardView pieter = t.spawnVampire(t.alice(), "201125", 4);
        CardView quentin = t.spawnVampire(t.alice(), "201142", 7);
        CardView rebekah = t.spawnVampire(t.alice(), "201170", 9);
        CardView sandra = t.spawnVampire(t.alice(), "201232", 1);

        CardView bobTremere = t.spawnVampire(t.bob(), "201125", 4);
        CardView bobPreVamp = t.spawnVampire(t.bob(), "200966", 5);
        CardView bobTorporOlder = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 0);
        bobTorporOlder.moveTo(Region.TORPOR);

        CardView thaCard = t.spawnHandCard(t.alice(), CARD_THEFT_VITAE);
        CardView ausCard = t.spawnHandCard(t.alice(), CARD_TELEPATHIC);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Owain Evans (201087): during Bob's unlock phase while Owain is ready, move 1 blood to Bob's vampire
        t.advanceToNextUnlock(t.bob());
        int bobPreBefore = bobPreVamp.blood();
        assertThat(isProvidedUsable(t, owain, "201087:unlock_give_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "201087:unlock_give_blood", t.alice(), owain,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPreVamp));
        assertThat(bobPreVamp.blood()).isEqualTo(bobPreBefore + 1);
        assertThat(isProvidedUsable(t, owain, "201087:unlock_give_blood", t.alice())).isFalse();

        // Quentin King III (ADV) (201142): unmerged unlock unusable; MERGED unlock moves 1 blood to ready older vampire
        t.advanceToNextUnlock(t.alice());
        assertThat(isProvidedUsable(t, quentin, "201142:merged_unlock_blood", t.alice())).isFalse();
        quentin.set(Attributes.MERGED, true);
        oliver.set(Attributes.BLOOD, 5);
        assertThat(isProvidedUsable(t, quentin, "201142:merged_unlock_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "201142:merged_unlock_blood", t.alice(), quentin,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, oliver));
        assertThat(oliver.blood()).isEqualTo(6);
        assertThat(isProvidedUsable(t, quentin, "201142:merged_unlock_blood", t.alice())).isFalse();

        t.enterMinionPhase(t.alice());

        // Oliver Thrace (201076): opposing vampire cannot declare S:CE
        CombatView oliverCombat = t.startStandaloneCombat(oliver, bobPreVamp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(oliverCombat.strikeRestrictionReason(bobPreVamp.id(),
                StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build())).isPresent();
        oliverCombat.enterEndOfCombat();
        t.finishCombat();

        // Oliver Thrace (201076): once/action burn [tha] card from hand for +1 bleed
        ActionView oliverBleed = t.declareBleed(t.alice(), oliver);
        assertThat(isProvidedUsable(t, oliver, "201076:burn_tha_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "201076:burn_tha_bleed", t.alice(), oliver,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, thaCard));
        assertThat(thaCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(oliverBleed.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, oliver, "201076:burn_tha_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Pieter van Dorn (201125): D action burns 1 blood from a ready Tremere
        int bobTremBefore = bobTremere.blood();
        t.playAction(t.alice(), "201125:burn_tremere_blood", pieter, pieter,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTremere));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTremere.blood()).isEqualTo(bobTremBefore - 1);

        // Quentin King III (ADV) [MERGED]: once/action burn 1 blood for +1 bleed
        ActionView quentinBleed = t.declareBleed(t.alice(), quentin);
        int qBefore = quentin.blood();
        assertThat(isProvidedUsable(t, quentin, "201142:merged_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "201142:merged_bleed", t.alice(), quentin);
        assertThat(quentin.blood()).isEqualTo(qBefore - 1);
        assertThat(quentinBleed.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, quentin, "201142:merged_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Rebekah (201170): polling step discard [aus] card from hand for +2 votes (once/referendum)
        t.playFirstUsableAction(t.alice(), rebekah, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);
        int rebVotesBefore = ref.totalVotesForMinion(rebekah);
        assertThat(isProvidedUsable(t, rebekah, "201170:polling_aus_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "201170:polling_aus_votes", t.alice(), rebekah,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ausCard));
        assertThat(ausCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.totalVotesForMinion(rebekah)).isEqualTo(rebVotesBefore + 2);
        assertThat(isProvidedUsable(t, rebekah, "201170:polling_aus_votes", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Sandra White (201232): diablerizing an older vampire burns 1 pool from victim's controller (Bob)
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, sandra, sandra,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorporOlder));
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void sebastienBothRalphSundownTabithaTammyTeresitaAndTerrellWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sebBase = t.spawnVampire(t.alice(), "201257", 8);
        CardView sebAdv = t.spawnVampire(t.alice(), "201258", 8);
        CardView ralph = t.spawnVampire(t.alice(), "201291", 6);
        CardView sundown = t.spawnVampire(t.alice(), "201325", 6);
        CardView tabitha = t.spawnVampire(t.alice(), "201335", 1);
        CardView aliceArchbishop = t.spawnVampire(t.alice(), VAMP_SABBAT, 5);
        aliceArchbishop.set(Attributes.TITLE, Title.ARCHBISHOP);
        CardView tammy = t.spawnVampire(t.alice(), "201338", 8);
        CardView terrell = t.spawnVampire(t.alice(), "201356", 5);

        CardView teresita = t.spawnVampire(t.bob(), "201354", 7);
        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        CardView bobCamYounger = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_OUTCAST_MAGE, 2);
        CardView bobRetainer = t.attachInPlayCard(t.bob(), bobSabbat, CARD_CRYPTS_SONS);

        CardView aliceAllyCard = t.spawnHandCard(t.alice(), CARD_OUTCAST_MAGE);
        CardView aliceRecruitAllyCard = t.spawnHandCard(t.alice(), CARD_ALIA);
        CardView aliceRetainerCard = t.spawnHandCard(t.alice(), CARD_TASHA);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Teresita, The Godmother (201354): verify Sabbat Black Hand Seraph sect fix
        assertThat(teresita.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);

        // Tabitha Fisk (201335): during unlock phase, controlled archbishop moves 1 blood to Tabitha
        t.advanceToNextUnlock(t.alice());
        int abBefore = aliceArchbishop.blood();
        int tabBefore = tabitha.blood();
        assertThat(isProvidedUsable(t, tabitha, "201335:unlock_archbishop_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "201335:unlock_archbishop_blood", t.alice(), tabitha,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceArchbishop));
        assertThat(aliceArchbishop.blood()).isEqualTo(abBefore - 1);
        assertThat(tabitha.blood()).isEqualTo(tabBefore + 1);
        assertThat(isProvidedUsable(t, tabitha, "201335:unlock_archbishop_blood", t.alice())).isFalse();

        t.enterMinionPhase(t.alice());

        // Sébastien Goulet (201257): allies & retainers cost -1 pool/blood; once/action burn 1 blood for +1 bleed
        Card allyDef = aliceAllyCard.card();
        CardCostCalculator.EffectiveCost allyCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), allyDef, aliceAllyCard, GameActionType.ACTION, sebBase, t.alice(), null,
                        0, CardCostCalculator.parsePrintedCost(allyDef, Card.POOL_COST), 0, 0));
        assertThat(allyCost.poolCost()).isEqualTo(
                Math.max(0, CardCostCalculator.parsePrintedCost(allyDef, Card.POOL_COST) - 1));

        Card retainerDef = aliceRetainerCard.card();
        CardCostCalculator.EffectiveCost retainerCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), retainerDef, aliceRetainerCard, GameActionType.ACTION, sebBase, t.alice(), null,
                        0, CardCostCalculator.parsePrintedCost(retainerDef, Card.POOL_COST), 0, 0));
        assertThat(retainerCost.poolCost()).isEqualTo(
                Math.max(0, CardCostCalculator.parsePrintedCost(retainerDef, Card.POOL_COST) - 1));

        ActionView sebBleed = t.declareBleed(t.alice(), sebBase);
        int sebBefore = sebBase.blood();
        assertThat(isProvidedUsable(t, sebBase, "201257:burn_for_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "201257:burn_for_bleed", t.alice(), sebBase);
        assertThat(sebBase.blood()).isEqualTo(sebBefore - 1);
        assertThat(sebBleed.bleedAmount()).isEqualTo(2);
        assertThat(isProvidedUsable(t, sebBase, "201257:burn_for_bleed", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Sébastien Goulet (ADV) (201258): +1 stealth on recruit and employ actions (base 1 + 1 = 2)
        t.playFirstUsableAction(t.alice(), sebAdv, aliceRecruitAllyCard);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        sebAdv.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(t.alice(), sebAdv, aliceRetainerCard);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Sébastien Goulet (ADV) [MERGED]: steal ally or retainer as +1 stealth D action
        sebAdv.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(sebAdv, sebAdv))
                .noneMatch(id -> "201258:merged_steal_ally_retainer".equals(id));
        sebAdv.set(Attributes.MERGED, true);
        t.playAction(t.alice(), "201258:merged_steal_ally_retainer", sebAdv, sebAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobAlly));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());

        sebAdv.set(Attributes.LOCKED, false);
        sebAdv.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t.playAction(t.alice(), "201258:merged_steal_ally_retainer", sebAdv, sebAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRetainer.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobRetainer.attachedTo()).isPresent();
        assertThat(bobRetainer.attachedTo().get().id()).isEqualTo(sebAdv.id());

        // Sir Ralph Hamilton (201291): +1 strength vs younger Camarilla vampire, normal vs Sabbat
        CombatView ralphVsCam = t.startStandaloneCombat(ralph, bobCamYounger);
        assertThat(ralphVsCam.effectiveStrength(ralph.id())).isEqualTo(2);
        ralphVsCam.enterEndOfCombat();
        t.finishCombat();

        CombatView ralphVsSab = t.startStandaloneCombat(ralph, bobSabbat);
        assertThat(ralphVsSab.effectiveStrength(ralph.id())).isEqualTo(1);
        ralphVsSab.enterEndOfCombat();
        t.finishCombat();

        // Sundown (201325): polling step burn 1 blood for +1 vote (once/referendum)
        t.playFirstUsableAction(t.alice(), aliceArchbishop, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int sundownBloodBefore = sundown.blood();
        int sundownVotesBefore = ref.totalVotesForMinion(sundown);
        assertThat(isProvidedUsable(t, sundown, "201325:polling_vote", t.alice())).isTrue();
        t.playAction(t.alice(), "201325:polling_vote", t.alice(), sundown);
        assertThat(sundown.blood()).isEqualTo(sundownBloodBefore - 1);
        assertThat(ref.totalVotesForMinion(sundown)).isEqualTo(sundownVotesBefore + 1);
        assertThat(isProvidedUsable(t, sundown, "201325:polling_vote", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Tammy Walenski (201338): 1 optional maneuver each combat
        CombatView tammyCombat = t.startCombatAtStep(tammy, bobSabbat, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuver(t.alice(), t.findCombatEffect("201338:combat").id(), "201338:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(tammyCombat.range()).isEqualTo(CombatRange.LONG);
        tammyCombat.enterEndOfCombat();
        t.finishCombat();

        // Teresita, The Godmother (201354): +1 intercept vs Camarilla vampire (Ralph), 0 vs Sabbat (Terrell)
        ActionView ralphBleed = t.declareBleed(t.alice(), ralph);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), teresita);
        assertThat(ralphBleed.intercept()).isEqualTo(1);
        t.passAllActionImpulse(); // blocked -> enters combat
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        teresita.set(Attributes.LOCKED, false);

        // Terrell Harding (201356): +1 stealth D action steals 1 blood from a younger vampire; Teresita 0 intercept vs Sabbat
        int terrellBefore = terrell.blood();
        int bobCamBefore = bobCamYounger.blood();
        t.playAction(t.alice(), "201356:steal_blood_younger", terrell, terrell,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobCamYounger));
        ActionView terrellAct = t.currentAction();
        assertThat(terrellAct.stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), teresita);
        assertThat(terrellAct.intercept()).isZero();
        t.passAllActionImpulse(); // block fails (0 < 1) -> action resolves!
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(bobCamYounger.blood()).isEqualTo(bobCamBefore - 1);
        assertThat(terrell.blood()).isEqualTo(terrellBefore + 1);

        // Sir Ralph Hamilton (201291): Ministries get +1 bleed when bleeding Ralph's controller (Alice)
        t.enterMinionPhase(t.bob());
        ActionView ministryBleed = t.declareBleed(t.bob(), bobMinistry);
        assertThat(ministryBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }

    private static boolean isProvidedMinionUsable(
            CardTestHarness t, CardView provider, String actionId, CardView minion) {
        return minion.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, minion));
    }
}
