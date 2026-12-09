package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 10F Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200284}, {@code 200436}, {@code 200532}, {@code 200574}, {@code 200624}, {@code 200629},
 * {@code 200678}, {@code 200724}, {@code 200736}, {@code 200776}, {@code 200785}, {@code 200795},
 * {@code 200835}, {@code 200923}, {@code 200937}, {@code 200957}, {@code 200958}, {@code 200975},
 * {@code 201006}, {@code 201030}).
 */
class VampireWave10FTest {

    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (Ranged Weapon, 2R)
    private static final String CARD_ANCILLA = "100065";          // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";       // Blood Doll (Master)
    private static final String CARD_DEEP_SONG = "100515";        // Deep Song ([ani] Action)
    private static final String CARD_LOST_CROWDS = "101125";      // Lost in Crowds ([obf] Action Modifier)
    private static final String CARD_SHADOW_PLAY = "101743";      // Shadow Play ([obt] 1 blood Action Modifier)
    private static final String CARD_WEREWOLF_PACK = "102174";    // Werewolf Pack (Non-mortal Werewolf Ally)
    private static final String CARD_MELEE_WEAPON = "102359";     // Normal Melee Weapon (strength + 1)
    private static final String VAMP_CAM_SMALL = "200080";        // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";           // Carmen (Sabbat, cap 5)

    @Test
    void cockRobinEsauGracisHarryIgnazioIlyanaAndJaroslavWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cockRobin = t.spawnVampire(t.alice(), "200284", 10);
        CardView esau = t.spawnVampire(t.alice(), "200436", 10);
        CardView gracis = t.spawnVampire(t.alice(), "200532", 7);
        CardView harry = t.spawnVampire(t.alice(), "200574", 6);
        CardView ignazio = t.spawnVampire(t.alice(), "200624", 9);
        CardView ilyana = t.spawnVampire(t.alice(), "200629", 5);
        CardView jaroslav = t.spawnVampire(t.alice(), "200678", 10);
        CardView meleeWeapon = t.attachInPlayCard(t.alice(), jaroslav, CARD_MELEE_WEAPON);

        CardView bobSmall = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 5);
        CardView bobSabbat1 = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobSabbat2 = t.spawnVampire(t.bob(), "200724", 5);
        CardView bobTorporVictim = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 0);
        bobTorporVictim.moveTo(Region.TORPOR);
        CardView bobWerewolf = t.spawnAlly(t.bob(), CARD_WEREWOLF_PACK, 4);

        CardView deepSong = t.spawnHandCard(t.alice(), CARD_DEEP_SONG);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Cock Robin (200284): once/turn automatically unlocks at end of first successful [ani] action (Deep Song bleed)
        t.playFirstUsableAction(t.alice(), cockRobin, deepSong);
        t.resolveCurrentActionUnblocked();
        assertThat(cockRobin.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Second [ani] action in the same turn does NOT unlock Cock Robin again
        CardView secondDeepSong = t.spawnHandCard(t.alice(), CARD_DEEP_SONG);
        cockRobin.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        t.playFirstUsableAction(t.alice(), cockRobin, secondDeepSong);
        t.resolveCurrentActionUnblocked();
        assertThat(cockRobin.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Esau (200436): coin flip on bleed (base bleed 2 + 1 on HEADS = 3)
        esau.set(VampireWave10FFactories.ESAU_FORCED_FLIP, "HEADS");
        ActionView esauBleed = t.declareBleed(t.alice(), esau);
        int esauBefore = esau.blood();
        assertThat(isProvidedUsable(t, esau, "200436:coin_flip_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200436:coin_flip_bleed", t.alice(), esau);
        assertThat(esau.blood()).isEqualTo(esauBefore - 1);
        assertThat(esauBleed.bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Gracis Nostinus (200532): younger vampire (bobSmall cap 3 < 7) failing to block locks at end of action
        ActionView gracisBleed = t.declareBleed(t.alice(), gracis);
        gracisBleed.set(Attributes.STEALTH, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobSmall);
        t.passAllActionImpulse(); // block fails (0 < 1) -> action resolves -> bobSmall locks!
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        bobSmall.set(Attributes.LOCKED, false);

        // Harry Reese (200574): +1 damage on damage-dealing strikes vs non-mortal ally (Werewolf Pack: 1 + 1 = 2)
        CombatView harryCombat = t.startStandaloneCombat(harry, bobWerewolf);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int wwBefore = bobWerewolf.optionalInteger(Attributes.LIFE, 0);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobWerewolf.optionalInteger(Attributes.LIFE, 0)).isEqualTo(wwBefore - 2);
        assertThat(harryCombat).isNotNull();

        // Ignazio Giovanni (200624): D enter combat with predator/prey vampire cap <= 6 (bobSmall cap 3)
        t.playAction(t.alice(), "200624:enter_combat_cap6", ignazio, ignazio,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Jaroslav Pascek (200678): +2 damage with melee weapons (base strength 1 + weapon 1 + Jaroslav 2 = 4)
        bobSabbat1.set(Attributes.BLOOD, 5);
        CombatView jaroCombat = t.startStandaloneCombat(jaroslav, bobSabbat1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int sabBefore = bobSabbat1.blood();
        t.chooseWeaponStrike(t.alice(), meleeWeapon);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(bobSabbat1.blood()).isEqualTo(sabBefore - 4);
        assertThat(jaroCombat).isNotNull();

        // Jaroslav Pascek (200678): D action inflicts 1 damage on each of prey's Sabbat vampires (bobSabbat1, bobSabbat2)
        bobSabbat1.set(Attributes.BLOOD, 5);
        bobSabbat2.set(Attributes.BLOOD, 5);
        t.playAction(t.alice(), "200678:damage_prey_sabbat", jaroslav, jaroslav,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSabbat1.blood()).isEqualTo(4);
        assertThat(bobSabbat2.blood()).isEqualTo(4);

        // Ilyana Ravidovich (200629): controller gets +2 votes in Blood Hunt called on Ilyana; +1 intercept ability
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, ilyana, ilyana,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorporVictim));
        t.resolveCurrentActionUnblocked();
        ReferendumView bhRef = t.currentReferendum();
        assertThat(bhRef).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(bhRef.totalVotesForPlayer(t.alice())).isEqualTo(2);
        assertThat(bhRef.totalVotesForPlayer(t.bob())).isZero();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());

        // Ilyana once/action burn 1 blood for +1 intercept
        t.enterMinionPhase(t.bob());
        ilyana.set(Attributes.LOCKED, false);
        ActionView bobBleed = t.declareBleed(t.bob(), bobSmall);
        bobBleed.set(Attributes.STEALTH, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), ilyana);
        t.passActionImpulseTo(t.alice());
        int ilyanaBefore = ilyana.blood();
        t.playAction(t.alice(), "200629:burn_intercept", ilyana, ilyana);
        assertThat(ilyana.blood()).isEqualTo(ilyanaBefore - 1);
        assertThat(bobBleed.intercept()).isEqualTo(1);
        bobBleed.failCurrentBlock();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void josephJulioKhalidKishaKurtAndLilleWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView khalid = t.spawnVampire(t.alice(), "200776", 9);
        CardView kisha = t.spawnVampire(t.alice(), "200785", 5);
        CardView kurt = t.spawnVampire(t.alice(), "200795", 8);
        CardView lille = t.spawnVampire(t.alice(), "200835", 9);
        CardView joseph = t.spawnVampire(t.alice(), "200724", 7);

        CardView julio = t.spawnVampire(t.bob(), "200736", 9);
        CardView obfCard = t.spawnHandCard(t.alice(), CARD_LOST_CROWDS);
        CardView extraHand = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.game().reconcile();

        // Julio Martinez (200736): verify Sabbat sect fix!
        assertThat(julio.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);

        // Kurt Densch (200795): unlock phase burn 1 blood to move top library card to bottom
        t.advanceToNextUnlock(t.alice());
        CardView libTop = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        CardView libSecond = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        assertThat(t.alice().library().getFirst().id()).isEqualTo(libTop.id());
        int kurtBefore = kurt.blood();
        assertThat(isProvidedUsable(t, kurt, "200795:unlock_bottom_library", t.alice())).isTrue();
        t.playAction(t.alice(), "200795:unlock_bottom_library", t.alice(), kurt);
        assertThat(kurt.blood()).isEqualTo(kurtBefore - 1);
        assertThat(t.alice().library().getFirst().id()).isEqualTo(libSecond.id());
        assertThat(t.alice().library().getLast().id()).isEqualTo(libTop.id());

        // Master phase: Khalid (200776) spends master action + discards [obf] card for +1 pool;
        // Lille Haake (200835) spends master action to discard a hand card
        t.enterMasterPhase(t.alice(), 2);
        int poolBefore = t.alice().pool();
        assertThat(isProvidedUsable(t, khalid, "200776:master_discard_obf_pool", t.alice())).isTrue();
        t.playAction(t.alice(), "200776:master_discard_obf_pool", t.alice(), khalid,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, obfCard));
        assertThat(obfCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(t.alice().masterActions()).isEqualTo(1);

        assertThat(isProvidedUsable(t, lille, "200835:master_discard_hand", t.alice())).isTrue();
        t.playAction(t.alice(), "200835:master_discard_hand", t.alice(), lille,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, extraHand));
        assertThat(extraHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().masterActions()).isZero();

        t.enterMinionPhase(t.alice());

        // Kisha Bhimji (200785): -1 stealth on non-hunt actions (bleed with +1 stealth -> 0; hunt stays 1)
        ActionView kishaBleed = t.declareBleed(t.alice(), kisha);
        kishaBleed.set(Attributes.STEALTH, 1);
        assertThat(kishaBleed.stealth()).isZero();
        t.resolveCurrentActionUnblocked();

        kisha.set(Attributes.LOCKED, false);
        kisha.set(Attributes.BLOOD, 3);
        t.playAction(t.alice(), StandardGameActions.HUNT, kisha, kisha);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Lille Haake (200835): +1 bleed vs Methuselah with ready Sabbat (Julio) -> 2;
        // Julio Martinez (200736): repeatable burn 1 blood for +1 intercept blocking Camarilla (Lille) while stealth > intercept
        lille.set(Attributes.STEALTH, 2);
        ActionView lilleBleed = t.declareBleed(t.alice(), lille);
        assertThat(lilleBleed.bleedAmount()).isEqualTo(2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), julio);
        int julioBefore = julio.blood();
        assertThat(isProvidedUsable(t, julio, "200736:burn_for_intercept", t.bob())).isTrue();
        t.playAction(t.bob(), "200736:burn_for_intercept", t.bob(), julio);
        t.playAction(t.bob(), "200736:burn_for_intercept", t.bob(), julio);
        assertThat(julio.blood()).isEqualTo(julioBefore - 2);
        assertThat(lilleBleed.intercept()).isEqualTo(2);
        assertThat(isProvidedUsable(t, julio, "200736:burn_for_intercept", t.bob())).isFalse();
        lilleBleed.failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Joseph O'Grady (200724): polling step burn 1 blood for +1 vote (once/referendum)
        t.playFirstUsableAction(t.alice(), khalid, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int josBefore = joseph.blood();
        int josVotesBefore = ref.totalVotesForMinion(joseph);
        assertThat(isProvidedUsable(t, joseph, "200724:polling_vote", t.alice())).isTrue();
        t.playAction(t.alice(), "200724:polling_vote", t.alice(), joseph);
        assertThat(joseph.blood()).isEqualTo(josBefore - 1);
        assertThat(ref.totalVotesForMinion(joseph)).isEqualTo(josVotesBefore + 1);
        assertThat(isProvidedUsable(t, joseph, "200724:polling_vote", t.alice())).isFalse();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
    }

    @Test
    void mariaMarkMatataMateuszMeneleMontanoAndNahirWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView maria = t.spawnVampire(t.alice(), "200923", 5);
        CardView mark = t.spawnVampire(t.alice(), "200937", 8);
        CardView matata = t.spawnVampire(t.alice(), "200957", 9);
        CardView mateusz = t.spawnVampire(t.alice(), "200958", 8);
        CardView magnum = t.attachInPlayCard(t.alice(), mateusz, CARD_MAGNUM);
        CardView menele = t.spawnVampire(t.alice(), "200975", 10);
        CardView montano = t.spawnVampire(t.alice(), "201006", 11);
        CardView nahir = t.spawnVampire(t.alice(), "201030", 10);
        CardView aliceUncontrolled = t.spawnUncontrolled(t.alice(), VAMP_CAM_SMALL, 0);
        CardView shadowPlay = t.spawnHandCard(t.alice(), CARD_SHADOW_PLAY);

        CardView bobWerewolf = t.spawnAlly(t.bob(), CARD_WEREWOLF_PACK, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        t.game().reconcile();

        // Maria Stone (ADV) (200923): unmerged strength 0 & inferior spi; MERGED strength 1 & superior SPI
        assertThat(maria.integerValue(Attributes.STRENGTH, 1).value()).isZero();
        assertThat(maria.optionalString(Disciplines.SPIRITUS)).contains(DisciplineLevel.INFERIOR.toString());
        maria.set(Attributes.MERGED, true);
        assertThat(maria.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        assertThat(maria.value(Disciplines.SPIRITUS).value()).isEqualTo(DisciplineLevel.SUPERIOR.toString());

        // Menele (200975): unlock phase move 2 blood to younger uncontrolled vampire
        t.advanceToNextUnlock(t.alice());
        int meneleBefore = menele.blood();
        assertThat(isProvidedUsable(t, menele, "200975:unlock_move_blood", t.alice())).isTrue();
        t.playAction(t.alice(), "200975:unlock_move_blood", t.alice(), menele,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceUncontrolled));
        assertThat(menele.blood()).isEqualTo(meneleBefore - 2);
        assertThat(aliceUncontrolled.blood()).isEqualTo(2);

        // Nahir (201030): master phase action + 1 pool -> research counter (+1 hand size even in torpor)
        t.enterMasterPhase(t.alice(), 2);
        int poolBefore = t.alice().pool();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        t.playAction(t.alice(), "201030:master_research_counter", t.alice(), nahir);
        t.playAction(t.alice(), "201030:master_research_counter", t.alice(), nahir);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(9);
        nahir.moveTo(Region.TORPOR);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(9); // still +2 in torpor!

        t.enterMinionPhase(t.alice());

        // Mark Decker (200937): base strength 2 -> 3 in combat with a werewolf
        CombatView markVsWw = t.startStandaloneCombat(mark, bobWerewolf);
        assertThat(markVsWw.effectiveStrength(mark.id())).isEqualTo(3);
        markVsWw.enterEndOfCombat();
        t.finishCombat();

        CombatView markVsVamp = t.startStandaloneCombat(mark, bobSabbat);
        assertThat(markVsVamp.effectiveStrength(mark.id())).isEqualTo(2);
        markVsVamp.enterEndOfCombat();
        t.finishCombat();

        // Matata (200957): 1 optional press each combat
        CombatView matataCombat = t.startStandaloneCombat(matata, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.pressFromEffect(t.alice(), "200957:combat", "200957:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(matataCombat.round()).isEqualTo(2);
        matataCombat.enterEndOfCombat();
        t.finishCombat();

        // Mateusz Gryzbowsky (200958): at long range, strikes inflict 1 less damage (.44 Magnum 2R -> 1)
        bobSabbat.set(Attributes.BLOOD, 5);
        CombatView matCombat = t.startStandaloneCombat(mateusz, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        matCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(bobSabbat.blood()).isEqualTo(4); // 2 - 1 = 1 damage

        // Montano (201006): [obt] cards cost -1 blood; burn 1 blood for +1 stealth on controlled minion (even in torpor!)
        Card shadowDef = shadowPlay.card();
        CardCostCalculator.EffectiveCost montCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), shadowDef, shadowPlay, GameActionType.MODIFIER, montano, t.alice(), null,
                        1, 0, 0, 0));
        assertThat(montCost.bloodCost()).isZero();

        montano.moveTo(Region.TORPOR);
        ActionView mariaBleed = t.declareBleed(t.alice(), maria);
        int montBefore = montano.blood();
        assertThat(isProvidedUsable(t, montano, "201006:burn_for_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobSabbat).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, montano, "201006:burn_for_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "201006:burn_for_stealth", t.alice(), montano);
        assertThat(montano.blood()).isEqualTo(montBefore - 1);
        assertThat(mariaBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
