package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsAaToAl;
import net.vekn.vtes.cards.crypt.CryptCardsB;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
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
 * Integration tests for Wave 10A Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200017}, {@code 200044}, {@code 200051}, {@code 200052}, {@code 200057}, {@code 200061},
 * {@code 200072}, {@code 200078}, {@code 200103}, {@code 200115}, {@code 200118}, {@code 200166},
 * {@code 200171}, {@code 200184}, {@code 200213}, {@code 200252}, {@code 200274}, {@code 200302},
 * {@code 200316}, {@code 200317}).
 */
class VampireWave10ATest {

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Ranged Weapon Equipment)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_CARLTON = "100298";        // Carlton Van Wyk (Ally)
    private static final String CARD_TEMPTATION = "101954";     // Temptation ([ser] Action)
    private static final String VAMP_CAM_SMALL = "200080";      // Andre LeRoux (Toreador, cap 3)
    private static final String VAMP_SABBAT = "200246";         // Carmen (Sabbat, cap 5)
    private static final String VAMP_JUSTICAR = "200095";       // Angus the Unruled (Camarilla Justicar)
    private static final String VAMP_NOSFERATU = "201298";      // Slag (Nosferatu, cap 4)

    @Test
    void aeronAlejandroAlfredBaseAndAdvAmeliaAnastaszAndCasinoCombatWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aeron = t.spawnVampire(t.alice(), "200017", 9);
        CardView alejandro = t.spawnVampire(t.alice(), "200044", 5);
        CardView alfredBase = t.spawnVampire(t.alice(), "200051", 6);
        CardView alfredAdv = t.spawnVampire(t.alice(), "200052", 7);
        CardView amelia = t.spawnVampire(t.alice(), "200072", 5);
        CardView anastasz = t.spawnVampire(t.alice(), "200078", 8);
        CardView casino = t.spawnVampire(t.alice(), "200252", 9);
        CardView magnum = t.attachInPlayCard(t.alice(), casino, CARD_MAGNUM);
        CardView youngNos = t.spawnUncontrolled(t.alice(), VAMP_NOSFERATU, 0);
        CardView sabbatA = t.spawnVampire(t.alice(), VAMP_SABBAT, 5);
        CardView sabbatB = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView victim = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 6);
        CardView carlton = t.spawnAlly(t.bob(), CARD_CARLTON, 4);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Aeron (200017): close-range +1 environmental damage on strike resolution (1 hand + 1 env = 2) + 1 blood press
        CombatView aeronCombat = t.startStandaloneCombat(aeron, victim);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int victimBloodBefore = victim.blood();
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(victim.blood()).isEqualTo(victimBloodBefore - 2); // 1 hand + 1 close-range env
        int aeronBloodBefore = aeron.blood();
        t.pressFromEffect(t.alice(), "200017:combat", "200017:press", PressDirection.CONTINUE);
        assertThat(aeron.blood()).isEqualTo(aeronBloodBefore - 1);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(aeronCombat.round()).isEqualTo(2);
        aeronCombat.enterEndOfCombat();
        t.finishCombat();

        // Alejandro Aguirre (200044): lock before range in outside combat -> 1 unpreventable damage each
        victim.set(Attributes.BLOOD, 5);
        CombatView outsideCombat = t.startStandaloneCombat(sabbatA, victim);
        int sabbatABlood = sabbatA.blood();
        int victimBlood = victim.blood();
        assertThat(isProvidedUsable(t, alejandro, "200044:pre_range_damage", t.alice())).isTrue();
        t.playAction(t.alice(), "200044:pre_range_damage", t.alice(), alejandro);
        assertThat(alejandro.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE); // resolves pre-range unpreventable damage packets
        assertThat(sabbatA.blood()).isEqualTo(sabbatABlood - 1);
        assertThat(victim.blood()).isEqualTo(victimBlood - 1);
        outsideCombat.enterEndOfCombat();
        t.finishCombat();

        // Alfred Benezri (200051): -1 strength in combat with an ally (1 -> 0)
        CombatView allyCombat = t.startStandaloneCombat(alfredBase, carlton);
        assertThat(allyCombat.effectiveStrength(alfredBase.id())).isEqualTo(0);
        allyCombat.enterEndOfCombat();
        t.finishCombat();

        // Alfred Benezri (ADV) (200052): lock before range to end combat between two other Sabbat vampires
        t.startStandaloneCombat(sabbatA, sabbatB);
        assertThat(isProvidedUsable(t, alfredAdv, "200052:end_sabbat_combat", t.alice())).isTrue();
        t.playAction(t.alice(), "200052:end_sabbat_combat", t.alice(), alfredAdv);
        assertThat(alfredAdv.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Amelia, The Blood Red Tears (200072): after combat, opposing minion burns 1 blood
        victim.set(Attributes.BLOOD, 5);
        t.startStandaloneCombat(amelia, victim);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.resolveHandStrikeCombat(); // victim takes 1 combat damage + 1 post-combat burn = 2
        assertThat(victim.blood()).isEqualTo(3);

        // Anastasz di Zagreb (200078): ranged strike steal 1 blood
        anastasz.set(Attributes.BLOOD, 5);
        victim.set(Attributes.BLOOD, 4);
        CombatView anastCombat = t.startStandaloneCombat(anastasz, victim);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        anastCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t.chooseStrikeDefinition(t.alice(), StrikeKind.SPECIAL, "200078:combat");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(anastasz.blood()).isEqualTo(6);
        assertThat(victim.blood()).isEqualTo(3);

        // Casino Reeds (200252): +1 damage with ranged weapon even at close range (.44 Magnum 2R -> 3 damage)
        victim.set(Attributes.BLOOD, 5);
        CombatView casinoCombat = t.startStandaloneCombat(casino, victim);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(victim.blood()).isEqualTo(2);

        // Casino Reeds (200252): move up to 3 blood to younger uncontrolled Nosferatu
        int casinoBefore = casino.blood();
        t.playAction(t.alice(), "200252:transfer_blood", casino, casino,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, youngNos),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "3"));
        t.resolveCurrentActionUnblocked();
        assertThat(casino.blood()).isEqualTo(casinoBefore - 3);
        assertThat(youngNos.blood()).isEqualTo(3);
    }

    @Test
    void allonzoAnnabelleAntoninoAntonioBarbaroBarthAndBossCallihanWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView allonzo = t.spawnVampire(t.alice(), "200057", 6);
        CardView annabelle = t.spawnVampire(t.alice(), "200103", 9);
        CardView toreador = t.spawnVampire(t.alice(), VAMP_CAM_SMALL, 3);
        CardView antonino = t.spawnVampire(t.alice(), "200115", 6);
        CardView antonio = t.spawnVampire(t.alice(), "200118", 8);
        CardView barbaro = t.spawnVampire(t.alice(), "200166", 5);
        CardView barth = t.spawnVampire(t.bob(), "200171", 5);
        CardView bossAdv = t.spawnVampire(t.bob(), "200213", 5);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView temptation = t.spawnHandCard(t.alice(), CARD_TEMPTATION);
        CardView magnumHand = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();

        // Boss Callihan (ADV) (200213): sect is ANARCH, MERGED grants Baron
        assertThat(bossAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        bossAdv.set(Attributes.MERGED, true);
        assertThat(bossAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);

        t.enterMinionPhase(t.alice());

        // Allonzo Montoya (200057): +1 stealth on [ser] action (Temptation)
        t.playFirstUsableAction(t.alice(), allonzo, temptation);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Annabelle Triabell (200103): +1 stealth action costing 1 blood -> Toreador +1 bleed this turn & unlocks
        int annaBefore = annabelle.blood();
        t.playAction(t.alice(), "200103:toreador_bleed", annabelle, annabelle);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(annabelle.blood()).isEqualTo(annaBefore - 1);
        assertThat(annabelle.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        ActionView torBleed = t.declareBleed(t.alice(), toreador);
        assertThat(torBleed.bleedAmount()).isEqualTo(2);
        // Barth (200171): prey/predator cap <= 3 vampire gets -1 stealth while Barth is ready & unlocked (0 - 1 = 0 floored, test with +1 stealth)
        torBleed.set(Attributes.STEALTH, 1);
        assertThat(torBleed.stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Antonino (200115): +1 stealth on undirected hunt (base 1 + 1 = 2)
        antonino.set(Attributes.BLOOD, 4);
        t.playAction(t.alice(), StandardGameActions.HUNT, antonino, antonino);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Antonio Veradas (200118): +1 stealth equipping weapon (.44 Magnum base 1 + 1 = 2) + discard phase burn 1 blood to unlock
        t.playFirstUsableAction(t.alice(), antonio, magnumHand);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(antonio.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.enterDiscardPhase(t.alice());
        int antBlood = antonio.blood();
        assertThat(isProvidedUsable(t, antonio, "200118:discard_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200118:discard_unlock", t.alice(), antonio);
        assertThat(antonio.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(antonio.blood()).isEqualTo(antBlood - 1);

        // Barbaro Lucchese (200166): change clan to Tremere antitribu AND taint counter (2 -> infernal)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200166:change_clan", barbaro, barbaro);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(barbaro.optionalString(Attributes.CLAN)).contains("Tremere antitribu");

        barbaro.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "200166:taint_minion", barbaro, barbaro,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, barth));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(barth.optionalInteger(CryptCardsB.BARBARO_TAINT_COUNTERS, 0)).isEqualTo(1);
        assertThat(CardRequirements.isInfernal().test(t.game(), barth)).isFalse();

        // Second taint action (next turn / unlocked) turns Barth infernal
        barbaro.set(Attributes.LOCKED, false);
        barbaro.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
        barbaro.set(Attributes.USED_THIS_TURN, (String) null);
        t.playAction(t.alice(), "200166:taint_minion", barbaro, barbaro,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, barth));
        t.resolveCurrentActionUnblocked();
        assertThat(barth.optionalInteger(CryptCardsB.BARBARO_TAINT_COUNTERS, 0)).isEqualTo(0);
        assertThat(CardRequirements.isInfernal().test(t.game(), barth)).isTrue();

        // Boss Callihan (ADV) (200213): -1 intercept against Sabbat vampire (Antonio)
        antonio.set(Attributes.LOCKED, false);
        ActionView sabAct = t.declareBleed(t.alice(), antonio);
        bossAdv.set(Attributes.INTERCEPT, 2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bossAdv);
        assertThat(sabAct.intercept()).isEqualTo(1); // 2 - 1 vs Sabbat
        sabAct.failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Allonzo Montoya (200057): cannot block undirected actions (Bob's hunt)
        t.enterMinionPhase(t.bob());
        bobSabbat.set(Attributes.BLOOD, 3);
        t.playAction(t.bob(), StandardGameActions.HUNT, bobSabbat, bobSabbat);
        assertThat(t.currentAction().isBlockingForbidden(allonzo)).isTrue();
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void alonzoBeckettAdvChristopherAndCristosWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alonzo = t.spawnVampire(t.alice(), "200061", 6);
        CardView beckettAdv = t.spawnVampire(t.alice(), "200184", 8);
        CardView christopher = t.spawnVampire(t.alice(), "200274", 10);
        CardView cristos = t.spawnVampire(t.alice(), "200302", 5);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA);
        t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView libEquip = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        while (t.alice().hand().size() < 8) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.game().reconcile();

        // Beckett (ADV) (200184): +1 hand size with 1 Gehenna card in play (7 -> 8)
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        // Alonzo Guillen (200061) & Christopher Houghton (200274) during Unlock Phase
        t.enterUnlockPhase(t.alice());
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        assertThat(isProvidedUsable(t, alonzo, "200061:burn_edge_look", t.alice())).isTrue();
        t.playAction(t.alice(), "200061:burn_edge_look", t.alice(), alonzo,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(alonzo.optionalId(CryptCardsAaToAl.ALONZO_LAST_REVEALED_PLAYER))
                .contains(t.bob().id());

        assertThat(isProvidedUsable(t, christopher, "200274:mark_minion", t.alice())).isTrue();
        t.playAction(t.alice(), "200274:mark_minion", t.alice(), christopher,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));

        // Cristos Mantigo (200302): +1 stealth search library for equipment to hand, discard down to hand size (8)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200302:search_equipment", cristos, cristos,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libEquip));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(libEquip.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        assertThat(t.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(ga -> assertThat(ga.definition().id()).isEqualTo(StandardGameActions.FRAGMENT_DISCARD));
        CardView toDiscard = t.alice().hand().stream()
                .filter(c -> !c.id().equals(libEquip.id()))
                .findFirst()
                .orElseThrow();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, toDiscard);
        assertThat(t.alice().hand().size()).isEqualTo(8);
        assertThat(t.alice().optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isFalse();

        // Christopher Houghton (200274): once/combat burn 1 blood before range for first strike
        CombatView fsCombat = t.startStandaloneCombat(christopher, bobVamp);
        int chrisBefore = christopher.blood();
        t.playAction(t.alice(), "200274:first_strike", christopher, christopher);
        assertThat(christopher.blood()).isEqualTo(chrisBefore - 1);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(fsCombat.legalStrikeCandidates(christopher.id()))
                .anyMatch(s -> s.kind() == StrikeKind.HAND_STRIKE && s.firstStrike());
        fsCombat.enterEndOfCombat();
        t.finishCombat();

        // Christopher Houghton (200274): +2 intercept attempting to block marked bobVamp
        t.enterMinionPhase(t.bob());
        ActionView bobBleed = t.declareBleed(t.bob(), bobVamp);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), christopher);
        assertThat(bobBleed.intercept()).isEqualTo(2);
        bobBleed.failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Beckett (ADV) (200184): leaving ready region discards Alice's entire hand
        assertThat(t.alice().hand()).isNotEmpty();
        t.pushAndHandle(Events.changeMinionRegion(
                beckettAdv.id(), Region.TORPOR, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        assertThat(t.alice().hand()).isEmpty();
    }

    @Test
    void anastaszAlfredAdvMergedAndDanielleBaseAndAdvWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anastasz = t.spawnVampire(t.alice(), "200078", 8);
        CardView otherJusticar = t.spawnVampire(t.bob(), VAMP_JUSTICAR, 10);
        CardView alfredAdv = t.spawnVampire(t.alice(), "200052", 7);
        CardView danielleBase = t.spawnVampire(t.alice(), "200316", 0); // 0 blood for unlock refill
        CardView danielleAdv = t.spawnVampire(t.bob(), "200317", 7);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Alfred Benezri (ADV) [MERGED]: Archbishop title + Danielle (ADV) [MERGED]: Baron title
        alfredAdv.set(Attributes.MERGED, true);
        danielleAdv.set(Attributes.MERGED, true);
        assertThat(alfredAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(danielleAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);

        // Danielle Diron (200316): during unlock phase at 0 blood -> gains 2 blood
        t.advanceToNextUnlock(t.alice());
        assertThat(danielleBase.blood()).isEqualTo(2);

        // Open a referendum to verify Anastasz (-1 vote with another Justicar ready),
        // Alfred ADV [MERGED] (+1 vote for 1 blood), and Danielle ADV (+1 vote for 1 blood)
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), anastasz, ancilla);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);

        // Anastasz (Justicar = 3 votes) gets -1 because Angus the Unruled (Justicar) is ready -> 2 votes
        assertThat(otherJusticar.region()).isEqualTo(Region.READY);
        assertThat(ref.totalVotesForMinion(anastasz)).isEqualTo(2);

        // Alfred ADV [MERGED] burns 1 blood for +1 vote (Archbishop 2 -> 3)
        int alfredVotesBefore = ref.totalVotesForMinion(alfredAdv);
        assertThat(isProvidedUsable(t, alfredAdv, "200052:merged_vote", t.alice())).isTrue();
        t.playAction(t.alice(), "200052:merged_vote", t.alice(), alfredAdv);
        assertThat(ref.totalVotesForMinion(alfredAdv)).isEqualTo(alfredVotesBefore + 1);
        assertThat(alfredAdv.blood()).isEqualTo(6);

        // Danielle ADV burns 1 blood for +1 vote (Baron 2 -> 3), once per referendum (only on Bob's impulse)
        assertThat(isProvidedUsable(t, danielleAdv, "200317:polling_vote", t.bob())).isFalse();
        t.passReferendumImpulse(t.alice());
        int danVotesBefore = ref.totalVotesForMinion(danielleAdv);
        assertThat(isProvidedUsable(t, danielleAdv, "200317:polling_vote", t.bob())).isTrue();
        t.playAction(t.bob(), "200317:polling_vote", t.bob(), danielleAdv);
        assertThat(ref.totalVotesForMinion(danielleAdv)).isEqualTo(danVotesBefore + 1);
        assertThat(danielleAdv.blood()).isEqualTo(6);
        assertThat(isProvidedUsable(t, danielleAdv, "200317:polling_vote", t.bob())).isFalse();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
