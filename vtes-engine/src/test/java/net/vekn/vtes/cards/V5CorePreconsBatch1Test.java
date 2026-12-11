package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Unit and integration tests for Batch V5-1A (11 non-Master library cards from the 5 Core V5 Precons).
 */
class V5CorePreconsBatch1Test {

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

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, Region region, int bloodOrLife) {
        Card card = t.env().cards().byId(cardId);
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        if (card.isVampire()) {
            entity.set(Attributes.BLOOD, Integer.toString(bloodOrLife));
        } else {
            entity.set(Attributes.LIFE, Integer.toString(bloodOrLife));
        }
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnLibraryCard(Table t, PlayerView owner, String cardId, Region region, int index) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(index));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static void chooseAction(Table t, UUID extId, PlayerView player, String actionId, UUID subjectId, UUID providerId) {
        ChooseGameAction.Builder builder = ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subjectId);
        if (providerId != null) {
            builder.providerId(providerId);
        }
        t.game().input().receive(extId, builder.build());
        t.game().handleAllEvents();
    }

    private static void provideArg(Table t, UUID extId, PlayerView player, String argName, String value) {
        UUID gaId = t.game().view().currentGameAction().orElseThrow().id();
        t.game().input().receive(extId, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .gameActionId(gaId)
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
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, prio, null);
        }
    }

    private static void passAllActionImpulses(Table t) {
        int guard = 0;
        while (t.game().view().currentAction()
                .filter(a -> a.state() != net.vekn.vtes.enums.ActionState.IN_COMBAT
                        && a.state() != net.vekn.vtes.enums.ActionState.POST_ACTION)
                .isPresent()
                && t.game().view().currentWindow() != GameWindow.POST_ACTION
                && t.game().view().currentWindow() != GameWindow.REFERENDUM_TERMS
                && guard++ < 10) {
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
    void magicOfTheSmithPreternaturalStrengthAndRevelationsResolve() {
        Table t = createTable();
        CardView rosalina = spawnMinion(t, t.alice(), "201567", Region.READY, 4);
        CardView magic = spawnLibraryCard(t, t.alice(), "101143", Region.HAND, 0);
        CardView magnum = spawnLibraryCard(t, t.alice(), "100001", Region.LIBRARY, 0);
        t.alice().set(Attributes.HAND_SIZE, "0");

        String supMagicId = t.env().cards().byId("101143").gameActions(t.game()).toList().get(1).id();
        chooseAction(t, t.aliceExt(), t.alice(), supMagicId, rosalina.id(), magic.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, magnum.id().toString());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(3);
        passAllActionImpulses(t);
        assertThat(t.alice().pool()).isEqualTo(18);
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnum.attachedToId()).contains(rosalina.id());

        t.alice().set(Attributes.HAND_SIZE, "7");
        CardView larissa = spawnMinion(t, t.alice(), "201553", Region.READY, 6);
        CardView pret = spawnLibraryCard(t, t.alice(), "101483", Region.HAND, 1);
        CardView torn = spawnLibraryCard(t, t.alice(), "101993", Region.HAND, 2);
        String infPretId = t.env().cards().byId("101483").gameActions(t.game()).toList().get(0).id();
        chooseAction(t, t.aliceExt(), t.alice(), infPretId, larissa.id(), pret.id());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        passAllActionImpulses(t);
        assertThat(larissa.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(larissa.usableGameActions().stream()
                .anyMatch(ga -> torn.card().gameActionIds().contains(ga.id()))).isFalse();

        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView bobHandCard = spawnLibraryCard(t, t.bob(), "100199", Region.HAND, 0);
        CardView rev1 = spawnLibraryCard(t, t.alice(), "101627", Region.HAND, 3);
        String infRevId = t.env().cards().byId("101627").gameActions(t.game()).toList().get(0).id();
        chooseAction(t, t.aliceExt(), t.alice(), infRevId, maila.id(), rev1.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, bobHandCard.id().toString());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(bobHandCard.region()).isEqualTo(Region.ASH_HEAP);

        maila.set(Attributes.LOCKED, false);
        CardView rev2 = spawnLibraryCard(t, t.alice(), "101627", Region.HAND, 4);
        String supRevId = t.env().cards().byId("101627").gameActions(t.game()).toList().get(1).id();
        chooseAction(t, t.aliceExt(), t.alice(), supRevId, maila.id(), rev2.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(rev2.region()).isEqualTo(Region.IN_PLAY);
        assertThat(rev2.attachedToId()).contains(t.bob().id());
    }

    @Test
    void freakDriveAndResistEarthsGraspWorkPostActionAndInCombat() {
        Table t = createTable();
        CardView roger = spawnMinion(t, t.alice(), "200153", Region.READY, 10);
        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView freak = spawnLibraryCard(t, t.alice(), "100788", Region.HAND, 0);
        CardView resist = spawnLibraryCard(t, t.alice(), "101610", Region.HAND, 1);

        CardView enemy = spawnMinion(t, t.bob(), "201553", Region.READY, 6);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, roger.id(), null);
        // Bob declares block so stealth is needed for Resist Earth's Grasp [PRO]
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(enemy.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        String supResistId = t.env().cards().byId("101610").gameActions(t.game()).toList().get(1).id();
        chooseAction(t, t.aliceExt(), t.alice(), supResistId, roger.id(), resist.id());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.CeaseBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulses(t);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        String infFreakId = t.env().cards().byId("100788").gameActions(t.game()).toList().get(0).id();
        chooseAction(t, t.aliceExt(), t.alice(), infFreakId, roger.id(), freak.id());
        passCancelWindow(t);
        passAllActionImpulses(t);
        assertThat(roger.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(roger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);

        CardView resist2 = spawnLibraryCard(t, t.alice(), "101610", Region.HAND, 2);
        CombatView combat = CombatView.createStandalone(t.game(), maila.id(), enemy.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_DETERMINE_RANGE);

        String infResistId = t.env().cards().byId("101610").gameActions(t.game()).toList().get(0).id();
        chooseAction(t, t.aliceExt(), t.alice(), infResistId, maila.id(), resist2.id());
        passCancelWindow(t);
        if (t.bob().id().equals(combat.impulsePlayerId().orElse(null))) {
            t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(t.bob().id()).build());
            t.game().handleAllEvents();
        }
        var mOpts = combat.availableManeuverGrants(maila.id());
        assertThat(mOpts).isNotEmpty();
        t.game().input().receive(t.aliceExt(), DeclareManeuver.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(mOpts.getFirst().sourceId())
                .grantId(mOpts.getFirst().grant().grantId())
                .targetRange(CombatRange.LONG).build());
        t.game().handleAllEvents();
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void hiddenStrengthRoundhouseBowlAndKevlarResolveInCombatAndActions() {
        Table t = createTable();
        CardView roger = spawnMinion(t, t.alice(), "201732", Region.READY, 10);
        CardView larissa = spawnMinion(t, t.alice(), "201553", Region.READY, 6);
        CardView enemy = spawnMinion(t, t.bob(), "201633", Region.READY, 6);
        CardView hidden = spawnLibraryCard(t, t.alice(), "100918", Region.HAND, 0);

        CombatView combat = CombatView.createStandalone(t.game(), roger.id(), enemy.id());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        combat.addPendingDamagePacket(new DamagePacket(
                1, roger.id(), DamageSourceKind.MINION, enemy.id(), null,
                DamageType.NORMAL, 4, 0, false, false));

        String supHiddenId = t.env().cards().byId("100918").gameActions(t.game()).toList().get(1).id();
        chooseAction(t, t.aliceExt(), t.alice(), supHiddenId, roger.id(), hidden.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.BLOOD_TO_BURN, "2");
        passCancelWindow(t);
        assertThat(roger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);
        assertThat(combat.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);

        combat.setStep(CombatStep.PRESS);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        var pOpts = combat.availablePressGrants(roger.id());
        assertThat(pOpts).isNotEmpty();

        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        CardView roundhouse = spawnLibraryCard(t, t.alice(), "102215", Region.HAND, 1);
        CombatView combat2 = CombatView.createStandalone(t.game(), larissa.id(), enemy.id());
        combat2.setStep(CombatStep.CHOOSE_STRIKES);
        combat2.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        String infRoundId = t.env().cards().byId("102215").gameActions(t.game()).toList().get(0).id();
        chooseAction(t, t.aliceExt(), t.alice(), infRoundId, larissa.id(), roundhouse.id());
        passCancelWindow(t);
        assertThat(combat2.actingDeclaredStrike()).isPresent();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        assertThat(combat2.pendingDamagePackets()).anySatisfy(p -> {
            assertThat(p.targetMinionId()).isEqualTo(enemy.id());
            assertThat(p.initialAmount()).isEqualTo(3);
        });

        CardView kevlar = spawnMinion(t, t.alice(), "101040", Region.IN_PLAY, 1);
        roger.attachView(kevlar);
        t.game().reconcile();
        combat2.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat2.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        combat2.addPendingDamagePacket(new DamagePacket(
                99, roger.id(), DamageSourceKind.MINION, enemy.id(), "100001",
                DamageType.NORMAL, 2, 0, false, false));
        chooseAction(t, t.aliceExt(), t.alice(), "101040:prevent_damage", t.alice().id(), kevlar.id());
        assertThat(combat2.pendingDamagePackets().stream()
                .filter(p -> p.packetId() == 99).findFirst().orElseThrow().remaining()).isEqualTo(0);

        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat2.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        CardView bowl = spawnMinion(t, t.bob(), "100243", Region.IN_PLAY, 1);
        enemy.attachView(bowl);
        t.game().reconcile();
        assertThat(enemy.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        larissa.set(Attributes.STEALTH, 2);
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, larissa.id(), null);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(enemy.id()).build());
        t.game().handleAllEvents();
        chooseAction(t, t.bobExt(), t.bob(), "100243:aus_intercept", t.bob().id(), bowl.id());
        assertThat(t.game().view().currentAction().orElseThrow().intercept()).isEqualTo(2);
    }

    @Test
    void underbridgeStrayAndToreadorJusticarResolve() {
        Table t = createTable();
        CardView maila = spawnMinion(t, t.alice(), "201633", Region.READY, 6);
        CardView silvian = spawnMinion(t, t.alice(), "201706", Region.READY, 4);
        silvian.set(Attributes.LOCKED, true);
        CardView stray = spawnMinion(t, t.alice(), "102065", Region.READY, 2);
        CardView enemy = spawnMinion(t, t.bob(), "201553", Region.READY, 6);

        CombatView combat = CombatView.createStandalone(t.game(), maila.id(), enemy.id());
        combat.setStep(CombatStep.PRESS);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        chooseAction(t, t.aliceExt(), t.alice(), "102065:press", t.alice().id(), stray.id());
        assertThat(stray.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        var pOpts = combat.availablePressGrants(maila.id());
        assertThat(pOpts).isNotEmpty();

        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        chooseAction(t, t.bobExt(), t.bob(), StandardGameActions.BLEED, enemy.id(), null);
        chooseAction(t, t.aliceExt(), t.alice(), "102065:unlock", t.alice().id(), stray.id());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, silvian.id().toString());
        assertThat(stray.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(silvian.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        Table t2 = createTable();
        CardView tor1 = spawnMinion(t2, t2.alice(), "201706", Region.READY, 4);
        CardView tor2 = spawnMinion(t2, t2.bob(), "201633", Region.READY, 6);
        CardView tj = spawnLibraryCard(t2, t2.alice(), "101990", Region.HAND, 0);
        String tjId = t2.env().cards().byId("101990").gameActions(t2.game()).findFirst().orElseThrow().id();
        chooseAction(t2, t2.aliceExt(), t2.alice(), tjId, tor1.id(), tj.id());
        passCancelWindow(t2);
        passAllActionImpulses(t2);
        provideArg(t2, t2.aliceExt(), t2.alice(), Attributes.TARGET_MINION, tor1.id().toString());

        ReferendumView ref = t2.game().view().currentReferendum().orElseThrow();
        assertThat(ref.availableVotesForMinion(tor1)).isEqualTo(1);
        assertThat(ref.availableVotesForMinion(tor2)).isEqualTo(2);
    }
}
