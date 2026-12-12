package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end tests for Batch AER-1 Equipment and Retainer cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerEquipmentAndRetainersTest {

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

    private static void passCancelWindowIfOpen(Table t) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 6) {
            UUID priorityId = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElse(null);
            if (priorityId == null) {
                break;
            }
            UUID extId = priorityId.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(extId, ChooseGameAction.builder()
                    .gameId(t.game().id()).playerId(priorityId)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).subjectId(priorityId).build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void shilmuloTarotStoresTopTwoOnEquipOneInUnlockAndAllowsDrawingStoredCard() {
        Table t = createTable();
        // Ravnos vampire: 200083 (or any Ravnos) -> let's use a card with clan Ravnos
        Card ravnosCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Ravnos".equalsIgnoreCase(c.get(Card.CLAN)))
                .findFirst()
                .orElseThrow();
        Entity ravnosE = EntityUtils.card(ravnosCard.id(), Region.READY, t.alice().id(), t.alice().id());
        ravnosE.set(Attributes.BLOOD, "5");
        Entity tarotE = EntityUtils.card("101767", Region.HAND, t.alice().id(), t.alice().id());
        Entity lib1 = EntityUtils.card("100135", Region.LIBRARY, t.alice().id(), t.alice().id());
        lib1.set(Attributes.INDEX, "0");
        Entity lib2 = EntityUtils.card("100114", Region.LIBRARY, t.alice().id(), t.alice().id());
        lib2.set(Attributes.INDEX, "1");
        Entity lib3 = EntityUtils.card("100312", Region.LIBRARY, t.alice().id(), t.alice().id());
        lib3.set(Attributes.INDEX, "2");
        t.game().registerEntity(ravnosE);
        t.game().registerEntity(tarotE);
        t.game().registerEntity(lib1);
        t.game().registerEntity(lib2);
        t.game().registerEntity(lib3);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101767").subjectId(ravnosE.id()).providerId(tarotE.id()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        View tarotView = t.game().getView(tarotE.id());
        assertThat(tarotView.isInPlay()).isTrue();
        assertThat(tarotView.attachedViews()).hasSize(2);
        assertThat(t.alice().library()).hasSize(1);

        // Unlock phase: store 1 more card (lib3)
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        t.game().view().set(Attributes.ROUND, 2);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101767:store").subjectId(t.alice().id()).providerId(tarotE.id()).build());
        t.game().handleAllEvents();
        assertThat(tarotView.attachedViews()).hasSize(3);
        assertThat(t.alice().library()).isEmpty();

        // Trigger a library draw via the draw replacement pipeline -> choose stored lib1 instead of library
        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(t.game(), t.alice().id());
        t.game().handleAllEvents();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id()).isEqualTo("101767:draw");
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(lib1.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(lib1.id(), CardView.class).region()).isEqualTo(Region.HAND);
        assertThat(tarotView.attachedViews()).hasSize(2);
    }

    @Test
    void unlicensedTaxicabGrantsStealthOnHuntAndBurnsWhenBlockedByPrince() {
        Table t = createTable();
        Card vampCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && c.get(Card.TITLE) == null)
                .findFirst()
                .orElseThrow();
        Card princeCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Prince".equalsIgnoreCase(c.get(Card.TITLE)))
                .findFirst()
                .orElseThrow();

        Entity actorE = EntityUtils.card(vampCard.id(), Region.READY, t.alice().id(), t.alice().id());
        actorE.set(Attributes.BLOOD, "1");
        Entity taxiE = EntityUtils.card("102078", Region.IN_PLAY, t.alice().id(), t.alice().id());
        taxiE.set(Attributes.ATTACHED_TO, actorE.id().toString());
        Entity princeE = EntityUtils.card(princeCard.id(), Region.READY, t.bob().id(), t.bob().id());
        t.game().registerEntity(actorE);
        t.game().registerEntity(taxiE);
        t.game().registerEntity(princeE);
        t.game().reconcile();

        // Start a Hunt action: Unlicensed Taxicab gives +1 stealth
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(actorE.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(2);

        // Pass acting impulse, Prince declares block with 2 intercept vs 2 stealth
        princeE.set(Attributes.INTERCEPT, "2");
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(princeE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(taxiE.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void enhancedCoagulantDealsUnpreventableDamageAttachesPenaltyAndBurnsOnHunt() {
        Table t = createTable();
        Card vampCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && c.get(Card.BLOOD_COST) == null)
                .findFirst()
                .orElseThrow();
        Entity attackerE = EntityUtils.card(vampCard.id(), Region.READY, t.alice().id(), t.alice().id());
        attackerE.set(Attributes.BLOOD, "5");
        Entity defenderE = EntityUtils.card(vampCard.id(), Region.READY, t.bob().id(), t.bob().id());
        defenderE.set(Attributes.BLOOD, "5");
        Entity coagulantE = EntityUtils.card("102238", Region.IN_PLAY, t.alice().id(), t.alice().id());
        coagulantE.set(Attributes.ATTACHED_TO, attackerE.id().toString());
        t.game().registerEntity(attackerE);
        t.game().registerEntity(defenderE);
        t.game().registerEntity(coagulantE);
        t.game().reconcile();

        CombatView combat = CombatView.builder()
                .game(t.game())
                .actingMinionId(attackerE.id())
                .defendingMinionId(defenderE.id())
                .actingPlayerId(t.alice().id())
                .defendingPlayerId(t.bob().id())
                .step(CombatStep.CHOOSE_STRIKES)
                .range(CombatRange.CLOSE)
                .build();
        t.game().view().set(Attributes.CURRENT_COMBAT, combat.id());
        combat.setImpulsePlayer(t.alice().id());

        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(coagulantE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        // 3 unpreventable damage packet + attached to defender as penalty
        assertThat(combat.pendingDamagePackets()).anySatisfy(pkt -> {
            assertThat(pkt.initialAmount()).isEqualTo(3);
            assertThat(pkt.unpreventable()).isTrue();
            assertThat(pkt.targetMinionId()).isEqualTo(defenderE.id());
        });
        assertThat(combat.availablePreventionGrants(defenderE.id())).isEmpty();
        assertThat(coagulantE.get(Attributes.ATTACHED_TO)).isEqualTo(defenderE.id().toString());
        assertThat(coagulantE.get(Attributes.COAGULANT_PENALTY)).isEqualTo("true");

        // Discipline card costs defender +1 blood
        Card discCard = t.env().cards().all().stream()
                .filter(c -> Disciplines.ALL.stream().anyMatch(d -> c.get(d) != null))
                .findFirst()
                .orElseThrow();
        var effCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(),
                discCard,
                null,
                GameActionType.ACTION,
                t.game().getView(defenderE.id()),
                t.bob(),
                null,
                1,
                0,
                0,
                0));
        assertThat(effCost.bloodCost()).isEqualTo(2);

        // End combat and let Bob's vampire successfully hunt -> burns Enhanced Coagulant
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId(StandardGameActions.HUNT).subjectId(defenderE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(coagulantE.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void owlCompanionOpensOpponentsHandInCombat() {
        Table t = createTable();
        Card vampCard = t.env().cards().all().stream()
                .filter(Card::isVampire)
                .findFirst()
                .orElseThrow();
        Entity attackerE = EntityUtils.card(vampCard.id(), Region.READY, t.alice().id(), t.alice().id());
        Entity defenderE = EntityUtils.card(vampCard.id(), Region.READY, t.bob().id(), t.bob().id());
        Entity owlE = EntityUtils.card("101340", Region.IN_PLAY, t.alice().id(), t.alice().id());
        owlE.set(Attributes.ATTACHED_TO, attackerE.id().toString());
        Entity bobHandCard = EntityUtils.card("100114", Region.HAND, t.bob().id(), t.bob().id());
        t.game().registerEntity(attackerE);
        t.game().registerEntity(defenderE);
        t.game().registerEntity(owlE);
        t.game().registerEntity(bobHandCard);
        t.game().reconcile();

        CombatView combat = CombatView.builder()
                .game(t.game())
                .actingMinionId(attackerE.id())
                .defendingMinionId(defenderE.id())
                .actingPlayerId(t.alice().id())
                .defendingPlayerId(t.bob().id())
                .build();
        t.game().view().set(Attributes.CURRENT_COMBAT, combat.id());

        ClientGameUpdate aliceView = t.env().clientStateSerializer().project(t.game(), t.alice().id(), ClientSerializationMode.ALL);
        assertThat(aliceView.entities()).anyMatch(e -> e.id().equals(bobHandCard.id()));
    }

    @Test
    void szlachtaAssistantBurnsToReduceTzimisceGhoulAllyCostByTwo() {
        Table t = createTable();
        Card tzimisceCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Tzimisce".equalsIgnoreCase(c.get(Card.CLAN)))
                .findFirst()
                .orElseThrow();
        Entity actorE = EntityUtils.card(tzimisceCard.id(), Region.READY, t.alice().id(), t.alice().id());
        actorE.set(Attributes.BLOOD, "5");
        Entity assistantE = EntityUtils.card("102360", Region.IN_PLAY, t.alice().id(), t.alice().id());
        assistantE.set(Attributes.ATTACHED_TO, actorE.id().toString());
        // 102267 The Vozhd of Sofia: Ghoul Ally requiring Tzimisce, costs 3 pool
        Entity vozhdE = EntityUtils.card("102267", Region.HAND, t.alice().id(), t.alice().id());
        t.game().registerEntity(actorE);
        t.game().registerEntity(assistantE);
        t.game().registerEntity(vozhdE);
        t.game().reconcile();

        int startingPool = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102267").subjectId(actorE.id()).providerId(vozhdE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(vozhdE.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // PAY_COST is open because Szlachta Assistant is a usable alternate payment action
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102360:reduce_cost").subjectId(t.alice().id()).providerId(assistantE.id()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(assistantE.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        // 3 pool - 2 reduction = 1 pool paid
        assertThat(t.alice().pool()).isEqualTo(startingPool - 1);
    }

    @Test
    void szlachtaBodyguardLocksToPreventOneDamageAndBurnsToFailDirectedAction() {
        Table t = createTable();
        Card tzimisceCard = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Tzimisce".equalsIgnoreCase(c.get(Card.CLAN)))
                .findFirst()
                .orElseThrow();
        Entity actorE = EntityUtils.card(tzimisceCard.id(), Region.READY, t.alice().id(), t.alice().id());
        actorE.set(Attributes.BLOOD, "5");
        Entity defenderE = EntityUtils.card(tzimisceCard.id(), Region.READY, t.bob().id(), t.bob().id());
        defenderE.set(Attributes.BLOOD, "5");
        Entity bodyguardE = EntityUtils.card("102361", Region.IN_PLAY, t.bob().id(), t.bob().id());
        bodyguardE.set(Attributes.ATTACHED_TO, defenderE.id().toString());
        t.game().registerEntity(actorE);
        t.game().registerEntity(defenderE);
        t.game().registerEntity(bodyguardE);
        t.game().reconcile();

        CombatView combat = CombatView.builder()
                .game(t.game())
                .actingMinionId(actorE.id())
                .defendingMinionId(defenderE.id())
                .actingPlayerId(t.alice().id())
                .defendingPlayerId(t.bob().id())
                .step(CombatStep.DAMAGE_RESOLUTION)
                .build();
        t.game().view().set(Attributes.CURRENT_COMBAT, combat.id());
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(defenderE.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(actorE.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102361:prevent").subjectId(t.bob().id()).providerId(bodyguardE.id()).build());
        t.game().handleAllEvents();

        assertThat(bodyguardE.get(Attributes.LOCKED)).isEqualTo("true");
        assertThat(combat.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);

        // Clean up combat and test burning Szlachta Bodyguard to fail a directed action (Bum's Rush) targeting defenderE
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(combat.id());
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);
        Entity bumsRushE = EntityUtils.card("100266", Region.HAND, t.alice().id(), t.alice().id());
        t.game().registerEntity(bumsRushE);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100266").subjectId(actorE.id()).providerId(bumsRushE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(defenderE.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);

        assertThat(t.game().view().currentAction()).isPresent();
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102361:fail_action").subjectId(t.bob().id()).providerId(bodyguardE.id()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(bodyguardE.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }
}
