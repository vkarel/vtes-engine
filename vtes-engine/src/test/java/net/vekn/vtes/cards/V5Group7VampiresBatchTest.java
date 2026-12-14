package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Tests for Batch V5-2B: all 18 active Group 7 V5 vampires
 * (201790, 201792, 201794, 201796, 201798, 201799, 201800, 201804, 201805,
 * 201810, 201811, 201812, 201813, 201815, 201816, 201820, 201821, 201822).
 */
class V5Group7VampiresBatchTest {

    @Test
    void bruxaBrancaOncePerTurnIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), "201800", 4);
        CardView bruxa = t.spawnVampire(t.bob(), "201790", 5);

        bleeder.set(Attributes.STEALTH, 1);
        ActionView action = t.declareBleed(t.alice(), bleeder);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bruxa);
        assertThat(action.intercept()).isEqualTo(0);

        var entry = t.bob().gameActionEntries().stream()
                .filter(e -> "201790:intercept".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.bob())).isTrue();

        t.chooseAction(t.bob(), entry.definition().id(), t.bob(), provider);
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), provider, t.bob())).isFalse();
    }

    @Test
    void caiqueDiscardsRandomCardOnCombatEntry() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caique = t.spawnVampire(t.alice(), "201792", 1);
        CardView opp = t.spawnVampire(t.bob(), "201800", 4);
        CardView hand1 = t.spawnHandCard(t.alice(), "100088");
        CardView hand2 = t.spawnHandCard(t.alice(), "100001");

        t.startStandaloneCombat(caique, opp);
        long ashCount = Stream.of(hand1, hand2)
                .filter(c -> c.region() == Region.ASH_HEAP)
                .count();
        assertThat(ashCount).isEqualTo(1);
    }

    @Test
    void dorinhaActionCardsCostExtraBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView dorinha = t.spawnVampire(t.alice(), "201794", 1);
        Card actionCard = t.cards().byId("100088"); // Armor of Terra (Action, bloodCost 1)

        var cost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), actionCard, null, GameActionType.ACTION, dorinha, t.alice(), null, 1, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(2);
    }

    @Test
    void eduardoPollingDiscardRandomForTwoVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView eduardo = t.spawnVampire(t.alice(), "201796", 8);
        CardView handCard = t.spawnHandCard(t.alice(), "100088");

        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(eduardo.id())
                .build();
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, t.alice().id());

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201796:polling_votes".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isTrue();

        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider);
        assertThat(handCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.availableVotesForMinion(eduardo)).isEqualTo(3);
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void gianniBurnBloodGivesCamarillaVampireIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), "201800", 4);
        CardView blocker = t.spawnVampire(t.bob(), "201799", 7); // Hellene (Camarilla)
        CardView gianni = t.spawnVampire(t.bob(), "201798", 5);

        bleeder.set(Attributes.STEALTH, 1);
        ActionView action = t.declareBleed(t.alice(), bleeder);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), blocker);

        var entry = t.bob().gameActionEntries().stream()
                .filter(e -> "201798:intercept".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.bob())).isTrue();

        t.chooseAction(t.bob(), entry.definition().id(), t.bob(), provider);
        assertThat(gianni.blood()).isEqualTo(4);
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), provider, t.bob())).isFalse();
    }

    @Test
    void hellenePanhardStunnedOnFailedReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hellene = t.spawnVampire(t.alice(), "201799", 7);
        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(hellene.id())
                .build();

        StandardGameActions.applyReferendumArchetypes(t.game(), ref, ReferendumOutcome.FAILED);
        assertThat(hellene.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hellene.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(1);
    }

    @Test
    void hopeBleedBurnBloodForStealthOrBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView hope = t.spawnVampire(t.alice(), "201800", 4);

        CardView bobBlocker = t.spawnVampire(t.bob(), "201799", 5);
        ActionView action = t.declareBleed(t.alice(), hope);
        var stealthEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201800:stealth".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var bleedEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201800:bleed".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();

        // Before block attempt: bleed boost is usable, stealth boost is NOT usable
        assertThat(bleedEntry.definition().isUsable(t.game(), t.game().getView(bleedEntry.providerId()), t.alice())).isTrue();
        assertThat(stealthEntry.definition().isUsable(t.game(), t.game().getView(stealthEntry.providerId()), t.alice())).isFalse();
        t.chooseAction(t.alice(), bleedEntry.definition().id(), t.alice(), t.game().getView(bleedEntry.providerId()));

        // Once per bleed action total [RBK wording-templates]: cannot ALSO use +1 stealth in same bleed
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(stealthEntry.definition().isUsable(t.game(), t.game().getView(stealthEntry.providerId()), t.alice())).isFalse();
        assertThat(hope.blood()).isEqualTo(3);
        assertThat(action.bleedAmount()).isEqualTo(2);
        t.declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();

        // Next turn: Hope can choose +1 stealth instead during a block attempt
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        bobBlocker.set(Attributes.LOCKED, false);
        ActionView action2 = t.declareBleed(t.alice(), hope);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker).passActionImpulse(t.bob());
        assertThat(stealthEntry.definition().isUsable(t.game(), t.game().getView(stealthEntry.providerId()), t.alice())).isTrue();
        t.chooseAction(t.alice(), stealthEntry.definition().id(), t.alice(), t.game().getView(stealthEntry.providerId()));
        assertThat(action2.stealth()).isEqualTo(1);
        assertThat(bleedEntry.definition().isUsable(t.game(), t.game().getView(bleedEntry.providerId()), t.alice())).isFalse();
    }

    @Test
    void katherineWieseAnnounceLockYoungerVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView katherine = t.spawnVampire(t.alice(), "201804", 8);
        CardView younger = t.spawnVampire(t.bob(), "201800", 4); // Cap 4 < 8
        CardView equalOrOlder = t.spawnVampire(t.bob(), "201796", 8); // Cap 8

        ActionView action = t.declareBleed(t.alice(), katherine);
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(action.bleedAmount()).isEqualTo(2);

        var lockEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201804:lock_younger".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(lockEntry.providerId());
        t.chooseAction(t.alice(), lockEntry.definition().id(), t.alice(), provider);

        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = lockEntry.definition().arguments().getFirst();
        assertThat(arg.validate(pending, equalOrOlder.id().toString())).isFalse();
        assertThat(arg.validate(pending, younger.id().toString())).isTrue();

        t.provideArg(t.alice(), Attributes.TARGET_MINION, younger);
        assertThat(katherine.blood()).isEqualTo(6);
        assertThat(younger.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(lockEntry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void luanaDoLagoGrantsPlusOneHandSize() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        t.spawnVampire(t.alice(), "201805", 7);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
    }

    @Test
    void oEncouradoPreventsOneAggravatedDamagePerRound() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView encourado = t.spawnVampire(t.alice(), "201810", 7);
        CardView opp = t.spawnVampire(t.bob(), "201800", 4);

        CombatView combat = t.startCombatAtStep(encourado, opp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        combat.addPendingDamagePacket(new DamagePacket(
                1, encourado.id(), DamageSourceKind.MINION, opp.id(),
                null, DamageType.AGGRAVATED, 2, 0));

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201810:prevent_aggravated".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isTrue();

        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider);
        assertThat(combat.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void oGrandeArquitetoPostActionCorruptionCounter() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView arquiteto = t.spawnVampire(t.alice(), "201811", 7);
        CardView bobsMinion = t.spawnVampire(t.bob(), "201800", 4);

        t.declareBleed(t.alice(), arquiteto);
        t.advanceActionTo(ActionState.POST_ACTION);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201811:corruption".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider)
                .provideArg(t.alice(), Attributes.TARGET_MINION, bobsMinion);

        assertThat(StandardGameActions.corruptionCounters(bobsMinion, t.alice().id())).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void padraicConroyBlocksOlderVampireDiscardsRandom() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView olderActor = t.spawnVampire(t.alice(), "201796", 8); // Cap 8 > 4
        CardView padraic = t.spawnVampire(t.bob(), "201812", 4);
        CardView bobsCard = t.spawnHandCard(t.bob(), "100088");

        ActionView action = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(olderActor.id())
                .actingPlayerId(t.alice().id())
                .build();
        CombatView.createFromAction(t.game(), action, padraic.id(), true);

        assertThat(bobsCard.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void qadirAlAsmaiUnlockPhaseEquipWeaponOncePerGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView qadir = t.spawnVampire(t.alice(), "201813", 6);
        CardView weapon1 = t.spawnHandCard(t.alice(), "100001"); // .44 Magnum
        t.spawnHandCard(t.alice(), "100001");

        t.enterUnlockPhase(t.alice());
        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201813:equip_weapon".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isTrue();

        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider)
                .provideArg(t.alice(), Attributes.TARGET_CARD, weapon1);

        assertThat(weapon1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(qadir.attachedViews()).contains(weapon1);
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void samiraCannotVoteOrBallotAgainstPrinceReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), "201799", 7); // Hellene (Prince)
        CardView samira = t.spawnVampire(t.bob(), "201815", 5); // Samira (Primogen: 1 vote)

        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(prince.id())
                .build();
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, t.bob().id());

        assertThat(ref.availableVotesForMinion(samira, VoteSide.FOR)).isEqualTo(1);
        assertThat(ref.availableVotesForMinion(samira, VoteSide.AGAINST)).isEqualTo(0);

        samira.set(Attributes.TITLE, Title.PRISCUS);
        assertThatThrownBy(() -> ref.castBallot(t.bob().id(), samira.id(), VoteSide.AGAINST))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void sydnelsonLocksToEndOtherMethuselahsCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sydnelson = t.spawnVampire(t.alice(), "201816", 6);
        CardView bobVamp1 = t.spawnVampire(t.bob(), "201800", 4);
        CardView bobVamp2 = t.spawnVampire(t.bob(), "201798", 5);

        CombatView combat = t.startStandaloneCombat(bobVamp1, bobVamp2);
        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201816:end_combat".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isTrue();

        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider);
        assertThat(sydnelson.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
    }

    @Test
    void torqueAdditionalStrikeAndTitledEnterCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), "201820", 7);
        CardView titledOpp = t.spawnVampire(t.bob(), "201799", 7); // Hellene (Prince)

        CombatView combat = t.startStandaloneCombat(torque, titledOpp);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        var torqueDef = t.game().gameActionDefinitions().findById("201820:additional_strike").orElseThrow();

        assertThat(torqueDef.isUsable(t.game(), torque)).isFalse(); // BEFORE_RANGE
        combat.setStep(CombatStep.BEFORE_STRIKES);
        t.game().view().setWindow(GameWindow.COMBAT_BEFORE_STRIKES);
        assertThat(torqueDef.isUsable(t.game(), torque)).isFalse();
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);
        assertThat(torqueDef.isUsable(t.game(), torque)).isFalse();

        combat.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
        assertThat(torqueDef.isUsable(t.game(), torque)).isTrue();

        t.playAction(t.alice(), "201820:additional_strike", torque, torque);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertThat(torqueDef.isUsable(t.game(), torque)).isFalse();

        // Cleanup combat and test titled vampire entering combat with Torque
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());

        // Another titled vampire controlled by Torque's own controller cannot enter combat with Torque
        CardView aliceTitled = t.spawnVampire(t.alice(), "201799", 7); // Hellene (Prince)
        t.enterMinionPhase(t.alice());
        boolean usableByOwnController = aliceTitled.gameActionEntries().stream()
                .filter(e -> "201820:enter_combat".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(t.game(), t.game().getView(e.providerId()), aliceTitled));
        assertThat(usableByOwnController).isFalse();

        t.enterMinionPhase(t.bob());

        var enterEntry = titledOpp.gameActionEntries().stream()
                .filter(e -> "201820:enter_combat".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(enterEntry.definition().isUsable(t.game(), t.game().getView(enterEntry.providerId()), titledOpp))
                .isTrue();
        t.playAction(t.bob(), enterEntry.definition().id(), titledOpp, t.game().getView(enterEntry.providerId()));
        assertThat(t.game().view().currentAction()).isPresent();
    }

    @Test
    void tubaraoPollingCryptRevealOlderGrantsVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tubarao = t.spawnVampire(t.alice(), "201821", 7); // Cap 7
        CardView olderCrypt = t.spawnCryptCard(t.alice(), "201796"); // Eduardo (Cap 8 > 7)
        t.spawnCryptCard(t.alice(), "201800"); // Hope (Cap 4)

        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(tubarao.id())
                .build();
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201821:polling_crypt".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var provider = t.game().getView(entry.providerId());
        t.chooseAction(t.alice(), entry.definition().id(), t.alice(), provider);

        assertThat(ref.availableVotesForPlayer(t.alice())).isEqualTo(0);
        assertThat(ref.availableVotesForMinion(tubarao)).isEqualTo(3); // Baron (2) + Tubarão bonus (1)
        assertThat(olderCrypt.optionalInteger(Attributes.INDEX, 0)).isEqualTo(2);
        assertThat(entry.definition().isUsable(t.game(), provider, t.alice())).isFalse();
    }

    @Test
    void valerieDuvalEnterCombatYoungerNonCamarilla() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView valerie = t.spawnVampire(t.alice(), "201822", 7); // Cap 7 Camarilla
        CardView validTarget = t.spawnVampire(t.bob(), "201812", 4); // Padraic (Cap 4 Anarch)
        CardView camTarget = t.spawnVampire(t.bob(), "201800", 4); // Hope (Cap 4 Camarilla)
        CardView olderTarget = t.spawnVampire(t.bob(), "201789", 8); // Ariete (Cap 8 Sabbat)

        t.chooseAction(t.alice(), "201822:enter_combat", valerie);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201822:enter_combat").orElseThrow()
                .arguments().getFirst();

        assertThat(arg.validate(pending, validTarget.id().toString())).isTrue();
        assertThat(arg.validate(pending, camTarget.id().toString())).isFalse();
        assertThat(arg.validate(pending, olderTarget.id().toString())).isFalse();

        t.provideArg(t.alice(), Attributes.TARGET_MINION, validTarget).passCancelWindow();
        assertThat(t.currentAction().targetMinionId()).contains(validTarget.id());
    }

    @Test
    void torqueDustUpAdditionalStrikeTasteOfVitaeSendsOpponentToTorpor() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torque = t.spawnVampire(t.alice(), "201820", 3); // Torque (Anarch, cel pot)
        CardView opp = t.spawnVampire(t.bob(), "201803", 3);
        CardView dustUp = t.spawnHandCard(t.alice(), "100597");
        CardView taste = t.spawnHandCard(t.alice(), "101945");

        CombatView combat = t.startStandaloneCombat(torque, opp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        // Pass 0: Torque plays Dust Up [pot] (action index 2) -> auto-declares 3-damage hand strike
        var dustUpActions = t.cards().byId("100597").gameActions(t.game()).map(def -> def.id()).toList();
        assertThat(dustUpActions).hasSize(3);
        t.playAction(t.alice(), dustUpActions.get(2), torque, dustUp);

        assertThat(combat.actingDeclaredStrike()).isPresent();
        assertThat(combat.impulsePlayerId()).contains(t.bob().id());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // DAMAGE_RESOLUTION: both pass -> Torque 2 blood, opp 0 blood -> GAIN_ADDITIONAL_STRIKE
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep();

        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(torque.blood()).isEqualTo(2);
        assertThat(opp.blood()).isZero();

        // Torque uses limited additional strike ability -> enters CHOOSE_STRIKES (pass 1)
        t.playAction(t.alice(), "201820:additional_strike", torque, torque)
                .passCombatStep();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);

        // Pass 1: Torque chooses plain hand strike (1 damage) -> opp marked for TORPOR -> END_OF_ROUND
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep();

        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(combat.isGoingToTorpor(opp.id())).isTrue();

        // Torque plays Taste of Vitae -> gains 3 blood (2 -> 5), then finish combat
        String tasteId = t.cards().byId("101945").gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(t.alice(), tasteId, torque, taste).finishCombat();

        assertThat(opp.region()).isEqualTo(Region.TORPOR);
        assertThat(opp.blood()).isZero();
        assertThat(torque.region()).isEqualTo(Region.READY);
        assertThat(torque.blood()).isEqualTo(5);
    }
}
