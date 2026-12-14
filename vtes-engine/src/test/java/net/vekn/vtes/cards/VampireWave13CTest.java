package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsAaToAl;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 13C vampires (G2 &amp; G5 completion + Group 4 A–B):
 * {@code 200883}, {@code 201249}, {@code 200249}, {@code 200327}, {@code 200974},
 * {@code 200018}, {@code 200026}, {@code 200034}, {@code 200037}, {@code 200054},
 * {@code 201575}, {@code 200086}, {@code 200116}, {@code 200158}, {@code 200175}.
 */
class VampireWave13CTest {

    private static final String CARD_GEHENNA_DRAGONBOUND = "100581";
    private static final String CARD_GEHENNA_ARMY = "100011";
    private static final String CARD_MAGE_MEHEMET = "101194";
    private static final String CARD_RUTORS_HAND = "101664";
    private static final String CARD_THEFT_OF_VITAE = "101966";
    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_ANCILLA_EMP = "100065";
    private static final String CARD_KINE_RESOURCES = "101056";
    private static final String CARD_QUIETUS_MASTER = "101534";
    private static final String CARD_ACROBATICS = "100020";
    private static final String CARD_ALLY_BRIGITTE = "100254";
    private static final String CARD_RETAINER_RAVEN = "101550";

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, subject));
    }

    @Test
    void g2GargoylesAndG5CompletionWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 1 & 2. Luma, Stone Beauty (200883) & Saxum, Master of Slaves (201249): have Flight [flt]
        CardView luma = t.spawnVampire(alice, "200883", 5);
        CardView saxum = t.spawnVampire(alice, "201249", 6);
        assertThat(luma.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(saxum.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // 3. Carolina Vález (200249): immune to damage from allies and retainers (combat & non-combat)
        CardView carolina = t.spawnVampire(alice, "200249", 9);
        CardView bobAlly = t.spawnAlly(bob, CARD_ALLY_BRIGITTE, 3);
        CardView bobVamp = t.spawnVampire(bob, "200001", 4);
        CardView bobRetainer = t.attachInPlayCard(bob, bobVamp, CARD_RETAINER_RAVEN);
        t.game().reconcile();

        CombatView c = t.startStandaloneCombat(carolina, bobAlly);
        DamagePacket allyDmg = DamagePacket.builder()
                .packetId(1)
                .targetMinionId(carolina.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobAlly.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build();
        DamagePacket retainerDmg = DamagePacket.builder()
                .packetId(2)
                .targetMinionId(carolina.id())
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(bobRetainer.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        DamagePacket vampDmg = DamagePacket.builder()
                .packetId(3)
                .targetMinionId(carolina.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobVamp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToDamage(t.game(), c, allyDmg, carolina)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToDamage(t.game(), c, retainerDmg, carolina)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToDamage(t.game(), c, vampDmg, carolina)).isFalse();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(t.game(), carolina, bobAlly)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(t.game(), carolina, bobRetainer)).isTrue();
        assertThat(net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(t.game(), carolina, bobVamp)).isFalse();
        c.enterEndOfCombat();
        t.finishCombat();

        // 4. De Sade (200327): vampires must burn 1 blood to cast votes/ballots against his referendum
        CardView deSade = t.spawnVampire(alice, "200327", 9);
        CardView bobPrince = t.spawnVampire(bob, "201702", 8);
        CardView bobPrince2 = t.spawnVampire(bob, "200753", 7);
        CardView ancilla = t.spawnHandCard(alice, CARD_ANCILLA_EMP);
        t.enterMinionPhase(alice);
        t.playFirstUsableAction(alice, deSade, ancilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        ref.set(Attributes.IMPULSE_PLAYER, bob.id());
        t.castVotes(bob, bobPrince, VoteSide.AGAINST, 2);
        assertThat(bobPrince.blood()).isEqualTo(7);
        ref.set(Attributes.IMPULSE_PLAYER, bob.id());
        t.castVotes(bob, bobPrince2, VoteSide.FOR, 2);
        assertThat(bobPrince2.blood()).isEqualTo(7);
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView cur = t.game().view().currentReferendum().orElseThrow();
            PlayerView imp = t.game().view().player(cur.impulsePlayerId().orElseThrow());
            t.passReferendumImpulse(imp);
        }

        // 5. Mélusine d'Anjou (200974): burn 1 blood for -2 intercept on younger blocking vampire
        CardView melusine = t.spawnVampire(alice, "200974", 8);
        CardView bobOlder = t.spawnVampire(bob, "200135", 11); // Arika (cap 11 > 8)
        t.enterMinionPhase(alice);
        ActionView act = t.declareBleed(alice, melusine);
        // Younger blocker (cap 4 < 8) with 2 intercept -> eligible
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(bob, bobVamp);
        act.set(Attributes.INTERCEPT, 2);
        t.passActionImpulseTo(alice);
        assertThat(isProvidedUsable(t, melusine, "200974:reduce_intercept", melusine)).isTrue();
        int melBloodBefore = melusine.blood();
        int interceptBefore = act.intercept();
        t.playAction(alice, "200974:reduce_intercept", melusine, melusine);
        assertThat(melusine.blood()).isEqualTo(melBloodBefore - 1);
        assertThat(act.intercept()).isEqualTo(interceptBefore - 2);
        // Clean up and check older blocker is NOT eligible
        t.game().view().clearCurrentAction();
        t.game().removeEntity(act.id());
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        ActionView act2 = t.declareBleed(alice, melusine);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(bob, bobOlder);
        t.passActionImpulseTo(alice);
        assertThat(isProvidedUsable(t, melusine, "200974:reduce_intercept", melusine)).isFalse();
        assertThat(act2).isNotNull();
    }

    @Test
    void afifaAimeeAksinyaAlMuntaquimAndAliciaBarrowsWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();
        PlayerView carol = t.carol();

        // 6. Afifa, The Herald (200018): discard obligation if no Gehenna played; Gehenna -> prey burns 1 pool
        CardView afifa = t.spawnVampire(alice, "200018", 1);
        CardView helperVamp = t.spawnVampire(alice, "200001", 4);
        t.game().reconcile();

        t.enterDiscardPhase(alice);
        assertThat(isProvidedUsable(t, afifa, "200018:discard_burn_pool", alice)).isTrue();
        assertThat(isProvidedUsable(t, afifa, "200018:discard_burn_blood", alice)).isTrue();
        int helperBefore = helperVamp.blood();
        t.playAction(alice, "200018:discard_burn_blood", alice, afifa,
                Arg.of(Attributes.TARGET_MINION, helperVamp));
        assertThat(helperVamp.blood()).isEqualTo(helperBefore - 1);
        assertThat(isProvidedUsable(t, afifa, "200018:discard_burn_pool", alice)).isFalse();

        // Play a Gehenna event on next turn -> prey (Bob) burns 1 pool, discard obligation satisfied
        t.advanceToNextUnlock(alice);
        CardView dragonbound = t.spawnHandCard(alice, CARD_GEHENNA_DRAGONBOUND);
        t.enterDiscardPhase(alice);
        int bobPoolBefore = bob.pool();
        t.playFirstUsableAction(alice, alice, dragonbound);
        assertThat(bob.pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(isProvidedUsable(t, afifa, "200018:discard_burn_pool", alice)).isFalse();

        // 7. Aimee Laroux (200026): 1 pool + 4 transfers -> +1 [mel]; cannot play reaction cards
        CardView aimee = t.spawnVampire(alice, "200026", 2);
        assertThat(TimedMinionRestrictions.hasRestriction(aimee, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();
        assertThat(aimee.enumValue(Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.NONE);
        t.enterPhase(alice, Phase.INFLUENCE);
        alice.set(Attributes.TRANSFERS, 8);
        int poolBeforeMel = alice.pool();
        t.playAction(alice, "200026:gain_melpominee", alice, aimee);
        assertThat(alice.pool()).isEqualTo(poolBeforeMel - 1);
        assertThat(alice.transfers()).isEqualTo(4);
        assertThat(aimee.enumValue(Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        t.playAction(alice, "200026:gain_melpominee", alice, aimee);
        assertThat(aimee.enumValue(Disciplines.MELPOMINEE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        assertThat(isProvidedUsable(t, aimee, "200026:gain_melpominee", alice)).isFalse();

        // 8. Aksinya Daclau (200034): once/turn after blocks declined on bleed, discard Master to redirect
        CardView aksinya = t.spawnVampire(bob, "200034", 9);
        CardView bobMaster = t.spawnHandCard(bob, CARD_BLOOD_DOLL);
        CardView aliceBleeder = t.spawnVampire(alice, "200001", 4);
        t.enterMinionPhase(alice);
        ActionView bleedAct = t.declareBleed(alice, aliceBleeder);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passActionImpulseTo(bob);
        assertThat(isProvidedUsable(t, aksinya, "200034:redirect_bleed", aksinya)).isTrue();
        t.playAction(bob, "200034:redirect_bleed", aksinya, aksinya,
                Arg.of(Attributes.SOURCE_CARD, bobMaster),
                Arg.of(Attributes.TARGET_PLAYER, carol));
        assertThat(bobMaster.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bleedAct.targetPlayerId()).contains(carol.id());
        assertThat(isProvidedUsable(t, aksinya, "200034:redirect_bleed", aksinya)).isFalse();
        t.game().view().clearCurrentAction();
        t.game().removeEntity(bleedAct.id());

        // 9. Al-Muntaquim, The Avenger (200037): cannot use [cel], burn Caitiff -> +1 permanent bleed, Gehenna unlock
        CardView alMuntaquim = t.spawnVampire(alice, "200037", 8);
        alMuntaquim.set(Disciplines.CELERITY, DisciplineLevel.INFERIOR.name());
        assertThat(CardRequirements.isDisciplineUsageForbidden(t.game(), alMuntaquim, Disciplines.CELERITY))
                .isTrue();
        assertThat(CardRequirements.vampireWith("cel").test(t.game(), alMuntaquim)).isFalse();
        CardView caitiff = t.spawnVampire(alice, "200018", 1);
        t.advanceToNextUnlock(alice);
        int baseBleed = alMuntaquim.integerValue(Attributes.BLEED_AMOUNT, 1).value();
        t.playAction(alice, "200037:burn_caitiff_bleed", alice, alMuntaquim,
                Arg.of(Attributes.TARGET_MINION, caitiff));
        assertThat(caitiff.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(alMuntaquim.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(baseBleed + 1);
        alMuntaquim.set(Attributes.LOCKED, true);
        CardView gehenna2 = t.spawnHandCard(alice, CARD_GEHENNA_ARMY);
        t.enterDiscardPhase(alice);
        t.playFirstUsableAction(alice, alice, gehenna2);
        assertThat(isProvidedUsable(t, alMuntaquim, "200037:gehenna_unlock", alice)).isTrue();
        t.playAction(alice, "200037:gehenna_unlock", alice, alMuntaquim);
        assertThat(alMuntaquim.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 10. Alicia Barrows (200054): unlock with Edge -> inspect opponent hand & discard up to 2 Gehenna events
        CardView aliciaB = t.spawnVampire(alice, "200054", 9);
        CardView bobGe1 = t.spawnHandCard(bob, CARD_GEHENNA_DRAGONBOUND);
        CardView bobGe2 = t.spawnHandCard(bob, CARD_GEHENNA_DRAGONBOUND);
        CardView bobNonGe = t.spawnHandCard(bob, CARD_BLOOD_DOLL);
        t.advanceToNextUnlock(alice);
        assertThat(isProvidedUsable(t, aliciaB, "200054:edge_discard_gehenna", alice)).isFalse();
        t.game().view().setEdgeHolder(alice.id());
        assertThat(isProvidedUsable(t, aliciaB, "200054:edge_discard_gehenna", alice)).isTrue();
        t.playAction(alice, "200054:edge_discard_gehenna", alice, aliciaB,
                Arg.of(Attributes.TARGET_PLAYER, bob),
                Arg.of(Attributes.TARGET_CARD, bobGe1.id() + "," + bobGe2.id()));
        assertThat(bobGe1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobGe2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobNonGe.region()).isEqualTo(Region.HAND);
        assertThat(aliciaB.optionalString(CryptCardsAaToAl.ALICIA_REVEALED_HAND)).isPresent();
    }

    @Test
    void aliciaCortezAndrewStuartAntonioBabalawoAndBasirWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 11. Alicia Cortez (201575): post-action after successful directed action -> discard PA to lock younger target vampire
        CardView aliciaC = t.spawnVampire(alice, "201575", 8);
        CardView bobYoung = t.spawnVampire(bob, "200001", 4);
        CardView polCard = t.spawnHandCard(alice, CARD_KINE_RESOURCES);
        t.enterMinionPhase(alice);
        ActionView dirAct = t.declareBleed(alice, aliciaC);
        dirAct.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        dirAct.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        t.game().view().setWindow(net.vekn.vtes.enums.GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t, aliciaC, "201575:post_action_lock", alice)).isTrue();
        t.playAction(alice, "201575:post_action_lock", alice, aliciaC,
                Arg.of(Attributes.SOURCE_CARD, polCard),
                Arg.of(Attributes.TARGET_MINION, bobYoung));
        assertThat(polCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.game().view().clearCurrentAction();
        t.game().removeEntity(dirAct.id());

        // 12. Andrew Stuart (200086): playing [tha] card while top of library is [tha] cancels card & burns 1 blood
        CardView andrew = t.spawnVampire(alice, "200086", 5);
        for (CardView c : List.copyOf(alice.library())) {
            c.moveTo(Region.ASH_HEAP);
        }
        CardView topTha = t.spawnLibraryCard(alice, CARD_THEFT_OF_VITAE);
        topTha.set(Attributes.INDEX, 0);
        alice.reconcile();
        CardView rutor = t.spawnHandCard(alice, CARD_RUTORS_HAND);
        t.enterMinionPhase(alice);
        int andrewBloodBefore = andrew.blood();
        t.playFirstUsableAction(alice, andrew, rutor);
        assertThat(andrew.optionalString(CryptCardsAmToAz.ANDREW_LAST_REVEALED_CARD))
                .contains(CARD_THEFT_OF_VITAE);
        assertThat(andrew.blood()).isEqualTo(andrewBloodBefore - 1);
        assertThat(rutor.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();

        // 13. Antonio d'Erlette (200116): influence phase spend 4 transfers to put Mage ally into play
        CardView antonio = t.spawnVampire(alice, "200116", 5);
        CardView mehemet = t.spawnLibraryCard(alice, CARD_MAGE_MEHEMET);
        alice.reconcile();
        t.enterPhase(alice, Phase.INFLUENCE);
        alice.set(Attributes.TRANSFERS, 4);
        int poolBeforeMage = alice.pool();
        t.playAction(alice, "200116:search_mage_ally", alice, antonio,
                Arg.of(Attributes.TARGET_CARD, mehemet));
        assertThat(alice.transfers()).isZero();
        assertThat(mehemet.region()).isEqualTo(Region.READY);
        assertThat(mehemet.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(alice.pool()).isLessThan(poolBeforeMage);

        // 14. Babalawo Alafin (200158): unlock discard 2 identical cards -> other Methuselah -1 hand size until their unlock
        CardView alafin = t.spawnVampire(alice, "200158", 7);
        CardView dup1 = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        CardView dup2 = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        t.spawnLibraryCard(alice, CARD_ACROBATICS);
        t.spawnLibraryCard(alice, CARD_ACROBATICS);
        alice.reconcile();
        int bobHandSizeBefore = bob.effectiveHandSize();
        t.advanceToNextUnlock(alice);
        t.playAction(alice, "200158:unlock_discard_two", alice, alafin,
                Arg.of(Attributes.SOURCE_CARD, dup1),
                Arg.of(Attributes.TARGET_CARD, dup2));
        assertThat(dup1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(dup2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bob.effectiveHandSize()).isEqualTo(bobHandSizeBefore - 1);
        // Penalty auto-expires at start of Bob's next unlock phase via MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER
        t.advanceToNextUnlock(bob);
        assertThat(bob.effectiveHandSize()).isEqualTo(bobHandSizeBefore);

        // 15. Basir (200175): cannot block, cannot play reactions, gains 1 blood on Master: Discipline
        CardView basir = t.spawnVampire(alice, "200175", 1);
        basir.set(Attributes.BLOOD, 0);
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobYoung, basir)).isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(basir, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();
        CardView quiMaster = t.spawnHandCard(alice, CARD_QUIETUS_MASTER);
        t.enterMasterPhase(alice, 1);
        t.playFirstUsableAction(alice, alice, quiMaster, Arg.of(Attributes.TARGET_MINION, basir));
        assertThat(basir.blood()).isEqualTo(1);
    }
}
