package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsHtoI;
import net.vekn.vtes.cards.crypt.CryptCardsJ;

import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 11G Group 2 crypt vampires (10 Group 2 Part 1 special-text vampires:
 * {@code 200466}, {@code 200477}, {@code 200614}, {@code 200616}, {@code 200653}, {@code 200654},
 * {@code 200670}, {@code 200705}, {@code 200770}, {@code 200788}).
 */
class VampireWave11GTest {

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (weapon, 2 pool)
    private static final String CARD_POTENCE = "101424";        // Potence (Master: Discipline)
    private static final String CARD_CONTRACT = "100420";       // Contract (Master)
    private static final String CARD_GEHENNA_EVENT = "100148";  // Becoming of Ennoia (Gehenna Event)
    private static final String CARD_HUNTING_GROUND = "100015"; // Academic Hunting Ground
    private static final String CARD_WEREWOLF = "100170";       // Black Spiral Buddy (Werewolf ally)
    private static final String CARD_ANCILLA_EMP = "100065";    // Ancilla Empowerment (Political Action)
    private static final String VAMP_BANU_ELDER = "200035";     // Al-Ashrad (Banu Haqim, cap 9)
    private static final String VAMP_BANU_YOUNG = "200666";     // Jalal Sayad (Banu Haqim, cap 6)
    private static final String VAMP_SABBAT_SMALL = "200003";   // Aaron Duggan (cap 2)

    @Test
    void fidaiFranciscusHusamettinAndIanForestalWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView fidai = t.spawnVampire(t.alice(), "200466", 2);
        CardView elderBanu = t.spawnVampire(t.alice(), VAMP_BANU_ELDER, 9);
        CardView youngBanu = t.spawnVampire(t.alice(), VAMP_BANU_YOUNG, 6);
        CardView husamettin = t.spawnVampire(t.alice(), "200614", 8);
        CardView ian = t.spawnVampire(t.alice(), "200616", 8);

        // Fill hand to 7 so library cards stay in library
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_CONTRACT);
        }
        CardView potenceInLib = t.spawnLibraryCard(t.alice(), CARD_POTENCE);
        CardView bobVictim = t.spawnVampire(t.bob(), VAMP_SABBAT_SMALL, 2);
        CardView bobContract = t.spawnInPlayCard(t.bob(), CARD_CONTRACT);
        bobVictim.attachView(bobContract);
        t.game().reconcile();

        // Fida'i (200466): does NOT unlock as normal during controller's unlock phase;
        // ready Banu Haqim with capacity >= 7 can burn 1 blood to unlock Fida'i (cap 6 cannot)
        fidai.set(Attributes.LOCKED, true);
        elderBanu.set(Attributes.LOCKED, true);
        t.enterUnlockPhase(t.alice());
        assertThat(elderBanu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(fidai.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        int elderBloodBefore = elderBanu.blood();
        t.playAction(t.alice(), "200466:unlock_fidai", t.alice(), fidai,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, elderBanu));
        assertThat(fidai.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(elderBanu.blood()).isEqualTo(elderBloodBefore - 1);
        assertThat(youngBanu.integerValue(Attributes.CAPACITY, 0).value()).isLessThan(7);

        // Husamettin (200614): after burning a vampire with a contract on them, search library for Master: Discipline
        CombatView hCombat = t.startStandaloneCombat(husamettin, bobVictim);
        t.pushAndHandle(Events.burnPermanent(bobVictim.id(), Region.ASH_HEAP));
        hCombat.enterEndOfCombat();
        t.game().reconcile();
        assertThat(husamettin.optionalInteger(CryptCardsHtoI.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0))
                .isEqualTo(1);
        t.playAction(t.alice(), "200614:search_discipline", t.alice(), husamettin,
                CardTestHarness.Arg.of(CryptCardsHtoI.HUSAMETTIN_DISCIPLINE_CARD, potenceInLib));
        assertThat(potenceInLib.region()).isEqualTo(Region.IN_PLAY);
        assertThat(husamettin.attachedViews()).anyMatch(v -> v.id().equals(potenceInLib.id()));
        assertThat(CardRequirements.hasDiscipline("pot").test(t.game(), husamettin)).isTrue();
        assertThat(husamettin.optionalInteger(CryptCardsHtoI.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0)).isZero();

        // Ian Forestal (200616): plays Discipline cards as basic; Master: Discipline on him grants superior
        assertThat(CardRequirements.hasDiscipline("pot").test(t.game(), ian)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("pot").test(t.game(), ian)).isFalse();
        assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(t.game(), ian)).isTrue();
        CardView ianPotence = t.spawnHandCard(t.alice(), CARD_POTENCE);
        assertThat(StandardGameActions.applyDisciplineMaster(t.game(), ian, ianPotence, "pot")).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("pot").test(t.game(), ian)).isTrue();

        // Franciscus (200477): burned without going to torpor if taking > 3 damage in a single combat
        CardView franciscus = t.spawnVampire(t.alice(), "200477", 5);
        CardView bobAttacker = t.spawnVampire(t.bob(), VAMP_BANU_YOUNG, 6);
        CombatView fCombat = t.startStandaloneCombat(franciscus, bobAttacker);
        fCombat.recordDamageInflicted(franciscus.id(), 3);
        assertThat(fCombat.pendingRegionChange(franciscus.id())).isEmpty();
        fCombat.recordDamageInflicted(franciscus.id(), 1);
        assertThat(fCombat.pendingRegionChange(franciscus.id()))
                .isPresent()
                .get()
                .satisfies(chg -> assertThat(chg.targetRegion()).isEqualTo(Region.ASH_HEAP));
        fCombat.enterEndOfCombat();
    }

    @Test
    void jackDawsonBaseAndAdvWork() {
        // Jack Dawson (200653): when moved from uncontrolled to ready, equip weapon from hand paying normal cost
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView jack = t.spawnUncontrolled(t.alice(), "200653", 8);
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();
        t.pushAndHandle(Events.checkGameState());
        t.enterPhase(t.alice(), Phase.INFLUENCE);

        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), StandardGameActions.INFLUENCE_OUT, jack, null);
        assertThat(jack.region()).isEqualTo(Region.READY);
        assertThat(jack.optionalBoolean(CryptCardsJ.JACK_DAWSON_EQUIP_READY, false)).isTrue();

        t.playAction(t.alice(), "200653:equip_weapon_on_ready", t.alice(), jack,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, magnum));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(jack.attachedViews()).anyMatch(v -> v.id().equals(magnum.id()));
        assertThat(jack.optionalBoolean(CryptCardsJ.JACK_DAWSON_EQUIP_READY, false)).isFalse();

        // Jack Dawson (ADV) (200654): first strike vs werewolf + burn 1 blood for 1 limited additional strike with weapon used this round
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView jackAdv = t2.spawnVampire(t2.alice(), "200654", 8);
        CardView jackGun = t2.attachInPlayCard(t2.alice(), jackAdv, CARD_MAGNUM);
        CardView bobWolf = t2.spawnAlly(t2.bob(), CARD_WEREWOLF, 3);
        t2.game().reconcile();

        CombatView combat = t2.startStandaloneCombat(jackAdv, bobWolf);
        assertThat(net.vekn.vtes.effects.CombatModifier.hasInnateFirstStrike(t2.game(), combat, jackAdv, bobWolf)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.hasInnateFirstStrike(t2.game(), combat, jackAdv, jackAdv)).isFalse();

        // Advance to CHOOSE_STRIKES, strike with .44 Magnum, then use Jack ADV's additional strike in GAIN_ADDITIONAL_STRIKE
        combat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        combat.set(Attributes.IMPULSE_PLAYER, t2.alice().id());
        t2.chooseWeaponStrike(t2.alice(), jackGun);
        combat.set(Attributes.COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        combat.set(Attributes.IMPULSE_PLAYER, t2.alice().id());
        int jackBloodBefore = jackAdv.blood();
        t2.playAction(t2.alice(), "200654:weapon_additional_strike", jackAdv, jackAdv);
        assertThat(jackAdv.blood()).isEqualTo(jackBloodBefore - 1);
        assertThat(combat.additionalStrikes(jackAdv.id())).isEqualTo(1);
        assertThat(combat.limitedAdditionalStrikeUsed(jackAdv.id())).isTrue();
        assertThat(combat.optionalId(Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON))
                .contains(jackGun.id());
        combat.enterEndOfCombat();
    }

    @Test
    void janAdvJimmyDunnKemintiriAdvAndKlausWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView janAdv = t.spawnVampire(t.alice(), "200670", 7);
        CardView kemintiriAdv = t.spawnVampire(t.alice(), "200770", 10);
        CardView klaus = t.spawnVampire(t.alice(), "200788", 9);
        CardView jimmy1 = t.spawnVampire(t.alice(), "200705", 4);
        CardView bobGehenna = t.spawnHandCard(t.bob(), CARD_GEHENNA_EVENT);
        CardView bobHg = t.spawnInPlayCard(t.bob(), CARD_HUNTING_GROUND);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BANU_YOUNG, 6);
        bobVamp.set(Attributes.BLOOD, 3);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();
        t.pushAndHandle(Events.checkGameState());

        // Verify corrected printed sects
        assertThat(janAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        assertThat(kemintiriAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);

        // Jimmy Dunn (200705): cannot be contested; second Jimmy entering play burns the first Jimmy instead
        CardView jimmy2 = t.spawnVampire(t.bob(), "200705", 4);
        boolean contested = t.game().checkContest(jimmy2);
        t.pushAndHandle(Events.checkGameState());
        assertThat(contested).isFalse();
        assertThat(jimmy1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(jimmy2.region()).isEqualTo(Region.READY);
        assertThat(jimmy2.isContested()).isFalse();

        // Jan Pieterzoon (ADV) (200670): burn 3 blood to cancel a Gehenna card as it is played
        t.enterDiscardPhase(t.bob());
        String gehennaActionId = bobGehenna.card().gameActions(t.game())
                .filter(d -> d.type() == GameActionType.EVENT)
                .findFirst()
                .orElseThrow()
                .id();
        t.chooseAction(t.bob(), gehennaActionId, t.bob(), bobGehenna);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.alice().id());

        int janBloodBefore = janAdv.blood();
        t.chooseAction(t.alice(), "200670:cancel_gehenna", t.alice(), janAdv);
        assertThat(janAdv.blood()).isEqualTo(janBloodBefore - 3);
        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(bobGehenna.region()).isEqualTo(Region.ASH_HEAP);

        // Jan Pieterzoon (ADV) [MERGED]: +3 votes while Independent or Anarch and any Gehenna card is in play
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), alicePol, 0, klaus);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        janAdv.set(Attributes.MERGED, true);
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, janAdv)).isZero();
        CardView inPlayGehenna = t.spawnInPlayCard(t.alice(), CARD_GEHENNA_EVENT);
        assertThat(inPlayGehenna.isInPlay()).isTrue();
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, janAdv)).isEqualTo(3);

        // Kemintiri (ADV) (200770) [MERGED]: 3 votes (titled) + meets Camarilla, Ventrue, and Justicar requirements
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, kemintiriAdv)).isZero();
        assertThat(CardRequirements.isTitled().test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasTitle(Title.JUSTICAR).test(t.game(), kemintiriAdv)).isFalse();

        kemintiriAdv.set(Attributes.MERGED, true);
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, kemintiriAdv)).isEqualTo(3);
        assertThat(CardRequirements.isTitled().test(t.game(), kemintiriAdv)).isTrue();
        // Per [LSJ 20050128-2] & [RTR 20070707], merged Kemintiri (ADV) is NOT seen as Camarilla,
        // Ventrue, or Justicar outside playing a minion card, but CAN play minion cards requiring them.
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasTitle(Title.JUSTICAR).test(t.game(), kemintiriAdv)).isFalse();
        assertThat(CardRequirements.hasActualTitle(Title.JUSTICAR).test(t.game(), kemintiriAdv)).isFalse();
        // Playing a Justicar or Ventrue minion card succeeds via active minion card play scoping
        assertThat(t.game().cards().byId("100364").gameActions(t.game())
                .anyMatch(def -> def.isAssignable(t.game(), kemintiriAdv))).isTrue(); // Closed Session (Justicar)
        assertThat(t.game().cards().byId("100619").gameActions(t.game())
                .anyMatch(def -> def.isAssignable(t.game(), kemintiriAdv))).isTrue(); // Elder Kindred Network (Ventrue)
        t.resolveReferendumFor(t.alice(), klaus);

        // Klaus van der Veken (200788): cancel one of prey's hunting grounds during prey's unlock phase
        t.enterUnlockPhase(t.bob());
        assertThat(bobHg.optionalInteger(Attributes.HUNTING_GROUND_USED, 0)).isZero();
        t.playAction(t.alice(), "200788:cancel_prey_hunting_ground", t.alice(), klaus,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobHg));
        assertThat(bobHg.optionalInteger(Attributes.HUNTING_GROUND_USED, 0)).isEqualTo(1);
        // Bob can no longer use the cancelled hunting ground this unlock phase
        String hgGainActionId = bobHg.card().providedGameActions(t.game()).findFirst().orElseThrow().id();
        assertThatThrownBy(() -> t.playAction(t.bob(), hgGainActionId, bobVamp, bobHg))
                .isInstanceOf(RuntimeException.class);
    }
}
