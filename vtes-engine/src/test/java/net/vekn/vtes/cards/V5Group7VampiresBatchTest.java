package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Tests for Batch V5-2B: all 18 active Group 7 V5 vampires
 * (201790, 201792, 201794, 201796, 201798, 201799, 201800, 201804, 201805,
 * 201810, 201811, 201812, 201813, 201815, 201816, 201820, 201821, 201822).
 */
class V5Group7VampiresBatchTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
    }

    private static Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity entity = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, Integer.toString(blood));
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnCard(Table t, PlayerView owner, String cardId, Region region, int index) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(index));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static void chooseAction(Table t, UUID ext, PlayerView player, String actionId,
            UUID subjectId, UUID providerId) {
        t.game().input().receive(ext, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subjectId != null ? subjectId : player.id())
                .providerId(providerId)
                .build());
        t.game().handleAllEvents();
    }

    private static void provideArg(Table t, UUID ext, PlayerView player, String argName, String value) {
        t.game().input().receive(ext, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
        t.game().handleAllEvents();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            PlayerView pv = prio.equals(t.alice().id()) ? t.alice() : t.bob();
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, pv.id(), null);
        }
    }

    private static void passAllActionImpulses(Table t) {
        int guard = 0;
        while (t.game().view().currentAction()
                .filter(a -> a.state() != ActionState.IN_COMBAT
                        && a.state() != ActionState.POST_ACTION
                        && a.state() != ActionState.REFERENDUM)
                .isPresent()
                && t.game().view().currentWindow() != GameWindow.POST_ACTION
                && t.game().view().currentWindow() != GameWindow.REFERENDUM_TERMS
                && guard++ < 15) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                passCancelWindow(t);
                continue;
            }
            UUID impulse = t.game().view().impulsePlayerId().orElse(null);
            if (impulse == null) {
                break;
            }
            UUID ext = impulse.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(t.game().id())
                    .playerId(impulse)
                    .build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void bruxaBrancaOncePerTurnIntercept() {
        Table t = createTable();
        CardView bleeder = spawnMinion(t, t.alice(), "201800", 4);
        CardView bruxa = spawnMinion(t, t.bob(), "201790", 5);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, bleeder.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(bruxa.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.intercept()).isEqualTo(0);

        var entry = t.bob().gameActionEntries().stream()
                .filter(e -> "201790:intercept".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.bob())).isTrue();

        chooseAction(t, t.bobExt(), t.bob(), entry.definition().id(), t.bob().id(), entry.providerId());
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.bob())).isFalse();
    }

    @Test
    void caiqueDiscardsRandomCardOnCombatEntry() {
        Table t = createTable();
        CardView caique = spawnMinion(t, t.alice(), "201792", 1);
        CardView opp = spawnMinion(t, t.bob(), "201800", 4);
        CardView hand1 = spawnCard(t, t.alice(), "100088", Region.HAND, 0);
        CardView hand2 = spawnCard(t, t.alice(), "100001", Region.HAND, 1);

        CombatView.createStandalone(t.game(), caique.id(), opp.id());
        long ashCount = java.util.stream.Stream.of(hand1, hand2)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .count();
        assertThat(ashCount).isEqualTo(1);
    }

    @Test
    void dorinhaActionCardsCostExtraBlood() {
        Table t = createTable();
        CardView dorinha = spawnMinion(t, t.alice(), "201794", 1);
        Card actionCard = t.env().cards().byId("100088"); // Armor of Terra (Action, bloodCost 1)

        var cost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), actionCard, null, GameActionType.ACTION, dorinha, t.alice(), null, 1, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(2);
    }

    @Test
    void eduardoPollingDiscardRandomForTwoVotes() {
        Table t = createTable();
        CardView eduardo = spawnMinion(t, t.alice(), "201796", 8);
        CardView handCard = spawnCard(t, t.alice(), "100088", Region.HAND, 0);

        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(eduardo.id())
                .build();
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201796:polling_votes".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());
        assertThat(handCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.availableVotesForPlayer(t.alice())).isEqualTo(2);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isFalse();
    }

    @Test
    void gianniBurnBloodGivesCamarillaVampireIntercept() {
        Table t = createTable();
        CardView bleeder = spawnMinion(t, t.alice(), "201800", 4);
        CardView blocker = spawnMinion(t, t.bob(), "201799", 7); // Hellene (Camarilla)
        CardView gianni = spawnMinion(t, t.bob(), "201798", 5);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, bleeder.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        var entry = t.bob().gameActionEntries().stream()
                .filter(e -> "201798:intercept".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.bob())).isTrue();

        chooseAction(t, t.bobExt(), t.bob(), entry.definition().id(), t.bob().id(), entry.providerId());
        assertThat(gianni.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.bob())).isFalse();
    }

    @Test
    void hellenePanhardStunnedOnFailedReferendum() {
        Table t = createTable();
        CardView hellene = spawnMinion(t, t.alice(), "201799", 7);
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
        Table t = createTable();
        CardView hope = spawnMinion(t, t.alice(), "201800", 4);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, hope.id(), null);
        ActionView action = t.game().view().currentAction().orElseThrow();

        var stealthEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201800:stealth".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        var bleedEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201800:bleed".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();

        chooseAction(t, t.aliceExt(), t.alice(), stealthEntry.definition().id(),
                t.alice().id(), stealthEntry.providerId());
        chooseAction(t, t.aliceExt(), t.alice(), bleedEntry.definition().id(),
                t.alice().id(), bleedEntry.providerId());

        assertThat(hope.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.bleedAmount()).isEqualTo(2);
    }

    @Test
    void katherineWieseAnnounceLockYoungerVampire() {
        Table t = createTable();
        CardView katherine = spawnMinion(t, t.alice(), "201804", 8);
        CardView younger = spawnMinion(t, t.bob(), "201800", 4); // Cap 4 < 8
        CardView equalOrOlder = spawnMinion(t, t.bob(), "201796", 8); // Cap 8 (not younger)

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, katherine.id(), null);
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(action.bleedAmount()).isEqualTo(2);

        var lockEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201804:lock_younger".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        chooseAction(t, t.aliceExt(), t.alice(), lockEntry.definition().id(),
                t.alice().id(), lockEntry.providerId());
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = lockEntry.definition().arguments().getFirst();
        assertThat(arg.validate(pending, equalOrOlder.id().toString())).isFalse();
        assertThat(arg.validate(pending, younger.id().toString())).isTrue();

        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, younger.id().toString());
        assertThat(katherine.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(younger.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(lockEntry.definition().isUsable(t.game(), t.game().getView(lockEntry.providerId()), t.alice()))
                .isFalse();
    }

    @Test
    void luanaDoLagoGrantsPlusOneHandSize() {
        Table t = createTable();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        spawnMinion(t, t.alice(), "201805", 7);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
    }

    @Test
    void oEncouradoPreventsOneAggravatedDamagePerRound() {
        Table t = createTable();
        CardView encourado = spawnMinion(t, t.alice(), "201810", 7);
        CardView opp = spawnMinion(t, t.bob(), "201800", 4);

        CombatView combat = CombatView.createStandalone(t.game(), encourado.id(), opp.id());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        t.game().view().setWindow(GameWindow.COMBAT_DAMAGE_RESOLUTION);
        combat.addPendingDamagePacket(new DamagePacket(
                1, encourado.id(), DamageSourceKind.MINION, opp.id(),
                null, DamageType.AGGRAVATED, 2, 0));

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201810:prevent_aggravated".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());
        assertThat(combat.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isFalse();
    }

    @Test
    void oGrandeArquitetoPostActionCorruptionCounter() {
        Table t = createTable();
        CardView arquiteto = spawnMinion(t, t.alice(), "201811", 7);
        CardView bobsMinion = spawnMinion(t, t.bob(), "201800", 4);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, arquiteto.id(), null);
        passAllActionImpulses(t);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201811:corruption".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, bobsMinion.id().toString());

        assertThat(StandardGameActions.corruptionCounters(bobsMinion, t.alice().id())).isEqualTo(1);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isFalse();
    }

    @Test
    void padraicConroyBlocksOlderVampireDiscardsRandom() {
        Table t = createTable();
        CardView olderActor = spawnMinion(t, t.alice(), "201796", 8); // Cap 8 > 4
        CardView padraic = spawnMinion(t, t.bob(), "201812", 4);
        CardView bobsCard = spawnCard(t, t.bob(), "100088", Region.HAND, 0);

        ActionView action = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(olderActor.id())
                .actingPlayerId(t.alice().id())
                .build();
        CombatView.createFromAction(t.game(), action, padraic.id(), true);

        assertThat(bobsCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void qadirAlAsmaiUnlockPhaseEquipWeaponOncePerGame() {
        Table t = createTable();
        CardView qadir = spawnMinion(t, t.alice(), "201813", 6);
        CardView weapon1 = spawnCard(t, t.alice(), "100001", Region.HAND, 0); // .44 Magnum
        spawnCard(t, t.alice(), "100001", Region.HAND, 1);

        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);

        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201813:equip_weapon".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, weapon1.id().toString());

        assertThat(weapon1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(qadir.attachedViews()).contains(weapon1);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isFalse();
    }

    @Test
    void samiraCannotVoteOrBallotAgainstPrinceReferendum() {
        Table t = createTable();
        CardView prince = spawnMinion(t, t.alice(), "201799", 7); // Hellene (Prince)
        CardView samira = spawnMinion(t, t.bob(), "201815", 5); // Samira (Primogen: 1 vote)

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
        Table t = createTable();
        CardView sydnelson = spawnMinion(t, t.alice(), "201816", 6);
        CardView bobVamp1 = spawnMinion(t, t.bob(), "201800", 4);
        CardView bobVamp2 = spawnMinion(t, t.bob(), "201798", 5);

        CombatView combat = CombatView.createStandalone(t.game(), bobVamp1.id(), bobVamp2.id());
        var entry = t.alice().gameActionEntries().stream()
                .filter(e -> "201816:end_combat".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());
        assertThat(sydnelson.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
    }

    @Test
    void torqueAdditionalStrikeAndTitledEnterCombat() {
        Table t = createTable();
        CardView torque = spawnMinion(t, t.alice(), "201820", 7);
        CardView titledOpp = spawnMinion(t, t.bob(), "201799", 7); // Hellene (Prince)

        CombatView combat = CombatView.createStandalone(t.game(), torque.id(), titledOpp.id());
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

        chooseAction(t, t.aliceExt(), t.alice(), "201820:additional_strike", torque.id(), torque.id());
        passCancelWindow(t);
        assertThat(combat.additionalStrikes(torque.id())).isEqualTo(1);
        assertThat(torqueDef.isUsable(t.game(), torque)).isFalse();

        // Cleanup combat and test titled vampire entering combat with Torque
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        var enterEntry = titledOpp.gameActionEntries().stream()
                .filter(e -> "201820:enter_combat".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        chooseAction(t, t.bobExt(), t.bob(), enterEntry.definition().id(),
                titledOpp.id(), enterEntry.providerId());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction()).isPresent();
    }

    @Test
    void tubaraoPollingCryptRevealOlderGrantsVote() {
        Table t = createTable();
        CardView tubarao = spawnMinion(t, t.alice(), "201821", 7); // Cap 7
        CardView olderCrypt = spawnCard(t, t.alice(), "201796", Region.CRYPT, 0); // Eduardo (Cap 8 > 7)
        spawnCard(t, t.alice(), "201800", Region.CRYPT, 1); // Hope (Cap 4)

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
        chooseAction(t, t.aliceExt(), t.alice(), entry.definition().id(), t.alice().id(), entry.providerId());

        assertThat(ref.availableVotesForPlayer(t.alice())).isEqualTo(1);
        assertThat(olderCrypt.optionalInteger(Attributes.INDEX, 0)).isEqualTo(2);
        assertThat(entry.definition().isUsable(t.game(), t.game().getView(entry.providerId()), t.alice())).isFalse();
    }

    @Test
    void valerieDuvalEnterCombatYoungerNonCamarilla() {
        Table t = createTable();
        CardView valerie = spawnMinion(t, t.alice(), "201822", 7); // Cap 7 Camarilla
        CardView validTarget = spawnMinion(t, t.bob(), "201812", 4); // Padraic (Cap 4 Anarch)
        CardView camTarget = spawnMinion(t, t.bob(), "201800", 4); // Hope (Cap 4 Camarilla)
        CardView olderTarget = spawnMinion(t, t.bob(), "201789", 8); // Ariete (Cap 8 Sabbat)

        chooseAction(t, t.aliceExt(), t.alice(), "201822:enter_combat", valerie.id(), null);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201822:enter_combat").orElseThrow()
                .arguments().getFirst();

        assertThat(arg.validate(pending, validTarget.id().toString())).isTrue();
        assertThat(arg.validate(pending, camTarget.id().toString())).isFalse();
        assertThat(arg.validate(pending, olderTarget.id().toString())).isFalse();

        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, validTarget.id().toString());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().targetMinionId()).contains(validTarget.id());
    }

    @Test
    void torqueDustUpAdditionalStrikeTasteOfVitaeSendsOpponentToTorpor() {
        Table t = createTable();
        CardView torque = spawnMinion(t, t.alice(), "201820", 3); // Torque (Anarch, cel pot), 3 blood
        CardView opp = spawnMinion(t, t.bob(), "201803", 3); // 3 blood, 1 strength
        CardView dustUp = spawnCard(t, t.alice(), "100597", Region.HAND, 0);
        CardView taste = spawnCard(t, t.alice(), "101945", Region.HAND, 1);

        CombatView combat = CombatView.createStandalone(t.game(), torque.id(), opp.id());
        // Advance BEFORE_RANGE -> DETERMINE_RANGE -> BEFORE_STRIKES -> CHOOSE_STRIKES
        for (int i = 0; i < 6; i++) {
            UUID impulsePlayer = combat.impulsePlayerId().orElseThrow();
            var ext = impulsePlayer.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(impulsePlayer).build());
            t.game().handleAllEvents();
        }
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // Pass 0: Torque plays Dust Up [pot] (action index 2) -> +2 hand strike damage (1 + 2 = 3)
        var dustUpActions = t.env().cards().byId("100597").gameActions(t.game())
                .map(def -> def.id())
                .toList();
        assertThat(dustUpActions).hasSize(3);
        chooseAction(t, t.aliceExt(), t.alice(), dustUpActions.get(2), torque.id(), dustUp.id());
        passCancelWindow(t);

        CombatEffectView dustUpEffect = combat.attachedEffects().stream()
                .filter(e -> "100597".equals(e.cardId()))
                .findFirst()
                .orElseThrow();

        // Torque chooses Dust Up's hand strike; opponent chooses plain hand strike
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.HAND_STRIKE)
                .sourceCardId(dustUpEffect.id())
                .strikeDefinitionId(dustUpEffect.definitionId())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE)
                .build());
        t.game().handleAllEvents();

        // DAMAGE_RESOLUTION: both pass -> Torque 2 blood, opp 0 blood -> GAIN_ADDITIONAL_STRIKE
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(torque.blood()).isEqualTo(2);
        assertThat(opp.blood()).isZero();

        // Torque uses limited additional strike ability
        chooseAction(t, t.aliceExt(), t.alice(), "201820:additional_strike", torque.id(), torque.id());
        passCancelWindow(t);

        // Bob passes impulse, then Alice passes impulse -> enters CHOOSE_STRIKES (pass 1)
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.strikePass()).isEqualTo(1);

        // Pass 1: Torque chooses plain hand strike (1 damage); opponent is skipped -> DAMAGE_RESOLUTION
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.HAND_STRIKE)
                .build());
        t.game().handleAllEvents();

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Opponent took unmended damage at 0 blood -> marked for TORPOR, enters END_OF_ROUND
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(combat.isGoingToTorpor(opp.id())).isTrue();

        // Torque plays Taste of Vitae -> gains 3 blood (2 -> 5)
        String tasteId = t.env().cards().byId("101945").gameActions(t.game())
                .findFirst().orElseThrow().id();
        chooseAction(t, t.aliceExt(), t.alice(), tasteId, torque.id(), taste.id());
        passCancelWindow(t);
        assertThat(torque.blood()).isEqualTo(5);

        // Finish END_OF_ROUND and END_OF_COMBAT
        for (int i = 0; i < 4; i++) {
            UUID impulsePlayer = combat.impulsePlayerId().orElseThrow();
            var ext = impulsePlayer.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(impulsePlayer).build());
            t.game().handleAllEvents();
        }
        assertThat(opp.region()).isEqualTo(Region.TORPOR);
        assertThat(opp.blood()).isZero();
        assertThat(torque.region()).isEqualTo(Region.READY);
        assertThat(torque.blood()).isEqualTo(5);
    }
}
