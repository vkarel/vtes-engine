package net.vekn.vtes.cards;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 13E Group 5 vampires (15 vampires:
 * {@code 200030}, {@code 200060}, {@code 200104}, {@code 200157}, {@code 200410},
 * {@code 200508}, {@code 200531}, {@code 200668}, {@code 200754}, {@code 200855},
 * {@code 200856}, {@code 200956}, {@code 200984}, {@code 200986}, {@code 200991}).
 */
class VampireWave13ETest {

    private static final String CARD_ANCILLA_EMP = "100065";
    private static final String CARD_BARRENS = "100135";
    private static final String CARD_MAGNUM = "100001";
    private static final String CARD_RAVEN_SPY = "101550";
    private static final String CARD_THEFT_OF_VITAE = "101966";
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_ALLY_CARLTON = "100298";
    private static final String VAMP_ANARCH = "200308";       // Daliah (Anarch)
    private static final String VAMP_CAMARILLA = "200080";    // Andre LeRoux (Camarilla)
    private static final String VAMP_SABBAT = "200246";       // Carmen (Sabbat)
    private static final String VAMP_PRINCE = "200753";       // Karen Suadela (Camarilla Prince)
    private static final String VAMP_TREMERE = "200253";      // Cassandra, Magus Prime (Tremere)

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, subject));
    }

    @Test
    void aishaAlonsoAnnazirBabaYagaElimelechGeraldGracetiusAndJamalWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 1. Aisha az-Zahra (200030): locked during polling -> burn 1 blood for +1 vote per ready Anarch (2)
        CardView aisha = t.spawnVampire(alice, "200030", 9);
        CardView aliceAnarch2 = t.spawnVampire(alice, VAMP_ANARCH, 4);
        CardView aliceCaller = t.spawnVampire(alice, VAMP_PRINCE, 7);
        aisha.set(Attributes.LOCKED, true);
        CardView ancilla = t.spawnHandCard(alice, CARD_ANCILLA_EMP);
        t.enterMinionPhase(alice);
        t.playFirstUsableAction(alice, aliceCaller, ancilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        int aishaBefore = aisha.blood();
        assertThat(isProvidedUsable(t, aisha, "200030:polling_anarch_votes", alice)).isTrue();
        t.playAction(alice, "200030:polling_anarch_votes", alice, aisha);
        assertThat(aisha.blood()).isEqualTo(aishaBefore - 1);
        assertThat(ref.availableVotesForMinion(aisha)).isEqualTo(2);
        assertThat(isProvidedUsable(t, aisha, "200030:polling_anarch_votes", alice)).isFalse();
        assertThat(aliceAnarch2.region()).isEqualTo(Region.READY);

        // 6. Gerald Windham (200508): while untitled, +1 vote per ready titled vampire controlled by OTHER Methuselahs
        CardView gerald = t.spawnVampire(alice, "200508", 9);
        CardView bobPrince = t.spawnVampire(bob, VAMP_PRINCE, 7);
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, gerald)).isEqualTo(1);
        gerald.set(Attributes.TITLE, Title.PRINCE.name());
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, gerald)).isZero();
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            PlayerView imp = t.game().view().player(cur.impulsePlayerId().orElseThrow());
            t.passReferendumImpulse(imp);
        }

        // 2. Alonso Petrodon (200060): after bleeding successfully, 1 unpreventable damage to each anarch controlled by bleed target
        CardView alonso = t.spawnVampire(alice, "200060", 10);
        CardView bobAnarch = t.spawnVampire(bob, VAMP_ANARCH, 4);
        int bobAnarchBefore = bobAnarch.blood();
        int bobPrinceBefore = bobPrince.blood();
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        t.declareBleed(alice, alonso);
        t.resolveCurrentActionUnblocked();
        assertThat(bobAnarch.blood()).isEqualTo(bobAnarchBefore - 1);
        assertThat(bobPrince.blood()).isEqualTo(bobPrinceBefore);

        // 3. Annazir (200104): D action burns a location or steals an equipment
        CardView annazir = t.spawnVampire(alice, "200104", 9);
        CardView bobBarrens = t.spawnInPlayCard(bob, CARD_BARRENS);
        CardView bobMagnum = t.attachInPlayCard(bob, bobPrince, CARD_MAGNUM);
        t.game().reconcile();
        t.playAction(alice, "200104:burn_loc_or_steal_equip", annazir, annazir,
                Arg.of(Attributes.TARGET_CARD, bobBarrens));
        t.resolveCurrentActionUnblocked();
        assertThat(bobBarrens.region()).isEqualTo(Region.ASH_HEAP);
        t.advanceToNextUnlock(alice);
        annazir.set(Attributes.LOCKED, false); // Infernal vampires do not auto-unlock
        t.enterMinionPhase(alice);
        t.playAction(alice, "200104:burn_loc_or_steal_equip", annazir, annazir,
                Arg.of(Attributes.TARGET_CARD, bobMagnum));
        t.resolveCurrentActionUnblocked();
        assertThat(bobMagnum.attachedToId()).contains(annazir.id());
        assertThat(bobMagnum.controllerId()).isEqualTo(alice.id());

        // 4. Baba Yaga (200157): once/turn unlock after employ retainer; once/round burn 1 blood for agg hand strikes
        CardView baba = t.spawnVampire(alice, "200157", 11);
        CardView raven = t.spawnHandCard(alice, CARD_RAVEN_SPY);
        t.playFirstUsableAction(alice, baba, raven);
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.POST_ACTION);
        assertThat(baba.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, baba, "200157:recruit_employ_unlock", alice)).isTrue();
        t.playAction(alice, "200157:recruit_employ_unlock", alice, baba);
        t.resolveCurrentActionUnblocked();
        assertThat(baba.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        CombatView babaCombat = t.startCombatAtStep(baba, bobPrince, CombatStep.BEFORE_STRIKES, alice);
        assertThat(babaCombat.handStrikeDamageType(baba.id())).isEqualTo(DamageType.NORMAL);
        int babaBefore = baba.blood();
        t.playAction(alice, "200157:agg_hand_strike", alice, baba);
        assertThat(baba.blood()).isEqualTo(babaBefore - 1);
        assertThat(babaCombat.handStrikeDamageType(baba.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(isProvidedUsable(t, baba, "200157:agg_hand_strike", alice)).isFalse();
        babaCombat.enterEndOfCombat();
        t.finishCombat();

        // 5. Elimelech the Twice-Damned (200410): innate first strike
        CardView elimelech = t.spawnVampire(alice, "200410", 11);
        CombatView eliCombat = t.startStandaloneCombat(elimelech, bobPrince);
        assertThat(net.vekn.vtes.effects.CombatModifier.hasInnateFirstStrike(t.game(), eliCombat, elimelech, bobPrince)).isTrue();
        eliCombat.enterEndOfCombat();
        t.finishCombat();

        // 7. Gracetius (200531): while controller has The Edge, can wake
        CardView gracetius = t.spawnVampire(alice, "200531", 10);
        gracetius.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(bob);
        t.enterMinionPhase(bob);
        ActionView bobBleed = t.declareBleed(bob, bobPrince);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(alice);
        t.game().view().setEdgeHolder(bob.id());
        assertThat(isProvidedUsable(t, gracetius, "200531:wake_edge", gracetius)).isFalse();
        t.game().view().setEdgeHolder(alice.id());
        assertThat(isProvidedUsable(t, gracetius, "200531:wake_edge", gracetius)).isTrue();
        t.playAction(alice, "200531:wake_edge", gracetius, gracetius);
        assertThat(CardRequirements.isAwakeForCurrentAction().test(t.game(), gracetius)).isTrue();
        t.game().view().clearCurrentAction();
        t.game().removeEntity(bobBleed.id());

        // 8. Jamal (200668): Independent; +1 strength vs ally or Camarilla vampire (0 vs Sabbat)
        CardView jamal = t.spawnVampire(alice, "200668", 10);
        assertThat(jamal.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        CardView bobAlly = t.spawnAlly(bob, CARD_ALLY_CARLTON, 3);
        CardView bobSabbat = t.spawnVampire(bob, VAMP_SABBAT, 5);
        CombatView jVsAlly = t.startStandaloneCombat(jamal, bobAlly);
        assertThat(jVsAlly.effectiveStrength(jamal.id())).isEqualTo(2);
        jVsAlly.enterEndOfCombat();
        t.finishCombat();
        CombatView jVsCam = t.startStandaloneCombat(jamal, bobPrince);
        assertThat(jVsCam.effectiveStrength(jamal.id())).isEqualTo(2);
        jVsCam.enterEndOfCombat();
        t.finishCombat();
        CombatView jVsSab = t.startStandaloneCombat(jamal, bobSabbat);
        assertThat(jVsSab.effectiveStrength(jamal.id())).isEqualTo(1);
        jVsSab.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void karifLordFiannaLordTremereMatasunthaMictlantecuhtliMiguelAndMimirWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 9. Karif al Numair (200754): during your turn (even in torpor), lock/unlock another ready Black Hand vampire
        CardView karif = t.spawnVampire(alice, "200754", 10);
        CardView elimelech = t.spawnVampire(alice, "200410", 11);
        karif.moveTo(Region.TORPOR);
        elimelech.set(Attributes.LOCKED, true);
        t.enterMinionPhase(alice);
        assertThat(isProvidedUsable(t, karif, "200754:toggle_black_hand", alice)).isTrue();
        t.playAction(alice, "200754:toggle_black_hand", alice, karif,
                Arg.of(Attributes.TARGET_MINION, elimelech));
        assertThat(elimelech.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(isProvidedUsable(t, karif, "200754:toggle_black_hand", alice)).isFalse();

        // 10. Lord Fianna (200855): allies cannot block Lord Fianna
        CardView fianna = t.spawnVampire(alice, "200855", 8);
        CardView bobAlly = t.spawnAlly(bob, CARD_ALLY_CARLTON, 3);
        CardView bobVamp = t.spawnVampire(bob, VAMP_CAMARILLA, 3);
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, fianna, bobAlly)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, fianna, bobVamp)).isFalse();

        // 11. Lord Tremere (200856): [tha] cards cost -1 blood; minion phase lock/unlock another ready Tremere
        CardView lordTremere = t.spawnVampire(alice, "200856", 11);
        CardView otherTremere = t.spawnVampire(alice, VAMP_TREMERE, 10);
        CardView thaCard = t.spawnHandCard(alice, CARD_THEFT_OF_VITAE);
        CostModifier.CostContext thaCtx = new CostModifier.CostContext(
                t.game(), t.env().cards().byId(CARD_THEFT_OF_VITAE), thaCard,
                GameActionType.ACTION, lordTremere, alice, null, 2, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(thaCtx).bloodCost()).isEqualTo(1);
        otherTremere.set(Attributes.LOCKED, true);
        t.playAction(alice, "200856:toggle_tremere", alice, lordTremere,
                Arg.of(Attributes.TARGET_MINION, otherTremere));
        assertThat(otherTremere.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 12. Matasuntha (200956): after minion in combat leaves ready region, gain 1 pool
        CardView matasuntha = t.spawnVampire(alice, "200956", 10);
        CombatView mataCombat = t.startStandaloneCombat(matasuntha, bobVamp);
        bobVamp.moveTo(Region.TORPOR);
        mataCombat.enterEndOfCombat();
        t.finishCombat();
        int alicePoolBefore = alice.pool();
        assertThat(isProvidedUsable(t, matasuntha, "200956:combat_gain_pool", alice)).isTrue();
        t.playAction(alice, "200956:combat_gain_pool", alice, matasuntha);
        assertThat(alice.pool()).isEqualTo(alicePoolBefore + 1);
        assertThat(isProvidedUsable(t, matasuntha, "200956:combat_gain_pool", alice)).isFalse();
        bobVamp.moveTo(Region.READY);

        // 13. Mictlantecuhtli (200984): immune to weapon damage; after diablerie, each other ready vampire gains 1 blood
        CardView mictlan = t.spawnVampire(alice, "200984", 10);
        CardView bobMagnum = t.attachInPlayCard(bob, bobVamp, CARD_MAGNUM);
        CombatView micCombat = t.startStandaloneCombat(mictlan, bobVamp);
        micCombat.setDeclaredStrike(bobVamp.id(), new DeclaredStrike(
                StrikeKind.WEAPON_STRIKE, bobMagnum.id(), null, CARD_MAGNUM + ":strike", false, false));
        DamagePacket weaponPkt = DamagePacket.builder()
                .packetId(1)
                .targetMinionId(mictlan.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToDamage(t.game(), micCombat, weaponPkt, mictlan)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(t.game(), mictlan, bobMagnum)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(t.game(), mictlan, bobVamp)).isFalse();
        micCombat.enterEndOfCombat();
        t.finishCombat();
        fianna.set(Attributes.BLOOD, 5);
        bobVamp.moveTo(Region.TORPOR);
        t.game().reconcile();
        t.enterMinionPhase(alice);
        t.playAction(alice, StandardGameActions.DIABLERIE, mictlan, null, Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(fianna.blood()).isEqualTo(6);
        if (t.game().view().currentReferendum().isPresent()) {
            t.resolveReferendum(null, null, VoteSide.AGAINST, 0);
        }

        // 14. Miguel Cordovera (200986): during predator's minion phase, burn 1 pool to unlock & take control until end of minion phase
        CardView miguel = t.spawnVampire(bob, "200986", 6);
        miguel.set(Attributes.LOCKED, true);
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        int predPoolBefore = alice.pool();
        assertThat(isProvidedUsable(t, miguel, "200986:predator_borrow", alice)).isTrue();
        t.playAction(alice, "200986:predator_borrow", alice, miguel);
        assertThat(alice.pool()).isEqualTo(predPoolBefore - 1);
        assertThat(miguel.controllerId()).isEqualTo(alice.id());
        assertThat(miguel.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // End Alice's minion phase -> Miguel returns to Bob's control
        t.chooseAction(alice, StandardGameActions.END_PHASE, alice);
        assertThat(miguel.controllerId()).isEqualTo(bob.id());

        // 15. Mimir (200991): other Methuselahs cannot play master cards targeting Mimir
        CardView bobMimir = t.spawnVampire(bob, "200991", 10);
        CardView bloodDoll = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        t.advanceToNextUnlock(alice);
        t.enterMasterPhase(alice, 1);
        t.chooseAction(alice, CARD_BLOOD_DOLL, alice, bloodDoll);
        GameActionView masterPlay = t.game().view().currentGameAction().orElseThrow();
        assertThat(CardRequirements.isBlockedByTargetingImmunity(masterPlay, bobMimir)).isTrue();
        assertThat(CardRequirements.isBlockedByTargetingImmunity(masterPlay, fianna)).isFalse();
    }
}
