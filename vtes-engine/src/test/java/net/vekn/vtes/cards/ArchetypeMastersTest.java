package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.*;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArchetypeMastersTest {

    private static final List<String> ALL_ARCHETYPE_IDS = List.of(
            "100247", // Bravo
            "100292", // Capitalist
            "100310", // Cavalier
            "100407", // Conniver
            "100442", // Creep Show
            "100482", // Curmudgeon
            "100485", // Dabbler
            "100872", // Guru
            "101121", // Loner
            "101242", // Monster
            "101388", // Perfectionist
            "101564", // Rebel
            "101823", // Sociopath
            "102005", // Traditionalist
            "102257", // Saulot's Avenging Fist
            "102258", // Saulot's Guiding Wisdom
            "102259"  // Saulot's Healing Touch
    );

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View aliceVamp,
            View bobVamp) {
    }

    private TwoPlayerFixture createFixture() {
        Cards standard = StandardCards.create();
        java.util.Map<String, Card> cardMap = new java.util.HashMap<>();
        for (String id : ALL_ARCHETYPE_IDS) {
            cardMap.put(id, standard.byId(id));
        }
        // Standard vampires and test action/reaction cards
        cardMap.put("200001", standard.byId("200001")); // Aabbt Kindred (cap 4)
        cardMap.put("200002", standard.byId("200002"));
        cardMap.put("990400", CardBuilder.create("990400")
                .name("Test Prince")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .title(net.vekn.vtes.enums.Title.PRINCE)
                .build());
        cardMap.put("990401", CardBuilder.create("990401")
                .name("Test Paid Action")
                .type("Action")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder("990401").directed(false).build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isActivePlayer(),
                                CardRequirements.isReadyAndUnlocked(),
                                CardRequirements.canPayBlood(1))))
                .build());
        cardMap.put("990402", CardBuilder.create("990402")
                .name("Test Reaction")
                .type("Reaction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction("990402").build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.isReadyToReact()))
                .build());
        cardMap.put("990403", CardBuilder.create("990403")
                .name("Test Rush")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder("990403")
                                .enterCombat()
                                .resolveAction((g, a) -> {
                                    UUID tId = a.targetMinionId().orElseThrow();
                                    CombatView.createFromAction(g, a, tId, false);
                                })
                                .build())
                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(net.vekn.vtes.enums.EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && CardRequirements.isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isActivePlayer(),
                                CardRequirements.isReadyAndUnlocked())))
                .build());
        cardMap.put("990410", CardBuilder.create("990410")
                .name("Dom Action").type("Action").disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder("990410").directed(false).build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isActivePlayer(),
                                CardRequirements.isReadyAndUnlocked())))
                .build());
        cardMap.put("990411", CardBuilder.create("990411")
                .name("Pre Mod").type("Action Modifier").disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier("990411").evenIfNotNeeded().delta(Attributes.STEALTH, 1, "+1 stealth").build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.isReady()))
                .build());
        cardMap.put("990412", CardBuilder.create("990412")
                .name("Obf Mod").type("Action Modifier").disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier("990412").evenIfNotNeeded().delta(Attributes.STEALTH, 1, "+1 stealth").build())
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.isReady()))
                .build());
        cardMap.put("990413", CardBuilder.create("990413")
                .name("Test Ally").type("Ally")
                .life(3)
                .build());

        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .views(Views.instance())
                .build();
        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(net.vekn.vtes.enums.EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .build();
        GameView gv = game.view();
        gv.set(Attributes.PHASE, Phase.MASTER);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();
        Entity aE = EntityUtils.player("Alice", aliceExtId);
        Entity bE = EntityUtils.player("Bob", bobExtId);
        aE.set(Attributes.POOL, "20");
        aE.set(Attributes.MASTER_ACTIONS, "1");
        bE.set(Attributes.POOL, "20");
        bE.set(Attributes.MASTER_ACTIONS, "1");
        game.registerEntity(aE);
        game.registerEntity(bE);

        PlayerView alice = game.getView(aE.id(), PlayerView.class);
        PlayerView bob = game.getView(bE.id(), PlayerView.class);
        aliceExtId = alice.playerExternalId();
        bobExtId = bob.playerExternalId();
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());

        Entity avE = EntityUtils.card("200001", Region.READY, alice.id());
        avE.set(Attributes.BLOOD, "2");
        Entity bvE = EntityUtils.card("990400", Region.READY, bob.id());
        bvE.set(Attributes.BLOOD, "4");
        game.registerEntity(avE);
        game.registerEntity(bvE);

        gv.setActivePlayer(alice.id());
        game.reconcile();
        return new TwoPlayerFixture(game, alice, aliceExtId, bob, bobExtId,
                game.getView(avE.id()), game.getView(bvE.id()));
    }

    private static void drain(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void passAllCancel(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID priorityId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityId));
            drain(game);
        }
    }

    private void playArchetype(TwoPlayerFixture f, PlayerView player, UUID extId, String cardId, View target) {
        Entity cardE = EntityUtils.card(cardId, Region.HAND, player.id());
        cardE.set(Attributes.INDEX, "0");
        f.game().registerEntity(cardE);
        player.reconcile();

        f.game().input().receive(extId, ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(player.id())
                .actionId(cardId).subjectId(cardE.id()).build());
        f.game().input().receive(extId, ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(player.id())
                .argumentName(Attributes.TARGET_MINION).value(target.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
    }

    @Test
    void shouldMarkAllFifteenArchetypeCardsAndEnforceOneArchetypePerVampire() {
        Cards standard = StandardCards.create();
        for (String id : ALL_ARCHETYPE_IDS) {
            Card card = standard.byId(id);
            assertThat(card.isArchetype()).as("Card %s (%s) isArchetype", card.name(), id).isTrue();
        }
        assertThat(standard.byId("101647").isArchetype()).as("Rogue is not an archetype").isFalse();

        TwoPlayerFixture f = createFixture();
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_PERFECTIONIST, f.aliceVamp());
        assertThat(CardRequirements.hasArchetype().test(f.game(), f.aliceVamp())).isTrue();

        // Playing a second archetype on the same vampire is not allowed when no other vampire lacks an archetype
        Entity secondArch = EntityUtils.card(StandardGameActions.ARCHETYPE_BRAVO, Region.HAND, f.alice().id());
        secondArch.set(Attributes.INDEX, "0");
        f.game().registerEntity(secondArch);
        f.alice().set(Attributes.MASTER_ACTIONS, 1);
        f.alice().reconcile();

        assertThat(f.game().getView(secondArch.id()).usableGameActions()).isEmpty();
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .actionId(StandardGameActions.ARCHETYPE_BRAVO).subjectId(secondArch.id()).build());
            drain(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldRefundMasterActionForRebelTrifleAndGrantBloodBeforeCombatWhenBlockingTitledVampire() {
        TwoPlayerFixture f = createFixture();
        assertThat(f.alice().masterActions()).isEqualTo(1);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_REBEL, f.aliceVamp());
        // Rebel is Trifle -> master action refunded
        assertThat(f.alice().masterActions()).isEqualTo(1);

        // Bob (titled Prince) bleeds Alice; Alice blocks with Rebel (aliceVamp)
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).minionId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), net.vekn.vtes.messages.DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());

        // Combat has started, and Rebel already gained 1 blood BEFORE combat (2 -> 3)
        assertThat(f.game().view().currentCombat()).isPresent();
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void shouldTriggerPerfectionistOnlyWhenNoReactionCardPlayedOncePerTurn() {
        TwoPlayerFixture f = createFixture();
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_PERFECTIONIST, f.aliceVamp());
        f.game().view().setPhase(Phase.MINION);

        // 1. Reaction card played -> Perfectionist does NOT trigger
        Entity reactCard = EntityUtils.card("990402", Region.HAND, f.bob().id());
        reactCard.set(Attributes.INDEX, "0");
        f.game().registerEntity(reactCard);
        f.bob().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("990402").providerId(reactCard.id()).subjectId(f.bobVamp().id()).build());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 2. Second action with NO reaction cards -> Perfectionist triggers (+1 blood: 2 -> 3)
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        // Perfectionist (101388) [ANK 20210309-3]: optional prompt before POST_ACTION
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.OPTION).value("GAIN").build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 3. Third action in same turn -> Perfectionist already used this turn (stays 3)
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void shouldTriggerCavalierWhenActionCostsBloodToBurnOneBloodAndUnlock() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 3);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_CAVALIER, f.aliceVamp());
        f.game().view().setPhase(Phase.MINION);

        Entity paidAction = EntityUtils.card("990401", Region.HAND, f.alice().id());
        paidAction.set(Attributes.INDEX, "0");
        f.game().registerEntity(paidAction);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990401").providerId(paidAction.id()).subjectId(f.aliceVamp().id()).build());
        passAllCancel(f.game());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        // [ANK 20210309-3]: Cavalier opens optional unlock choice prompt; accept UNLOCK
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.OPTION).value("UNLOCK").build());
        drain(f.game());

        // Paid 1 for action + 1 for Cavalier -> 1 blood left and unlocked
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void shouldTriggerBravoAndMonsterAfterCombatEnds() {
        // Bravo on Alice's vampire entering combat, Monster on Bob's vampire when Alice's is sent to torpor
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 1);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_BRAVO, f.aliceVamp());

        f.game().view().setActivePlayer(f.bob().id());
        f.bobVamp().set(Attributes.LOCKED, true);
        // Monster requires ready vampire -> cannot target torpor; here bobVamp is READY
        playArchetype(f, f.bob(), f.bobExtId(), StandardGameActions.ARCHETYPE_MONSTER, f.bobVamp());
        f.bobVamp().set(Attributes.LOCKED, false);

        f.game().view().setActivePlayer(f.alice().id());
        f.game().view().setPhase(Phase.MINION);

        Entity rushCard = EntityUtils.card("990403", Region.HAND, f.alice().id());
        rushCard.set(Attributes.INDEX, "0");
        f.game().registerEntity(rushCard);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990403").providerId(rushCard.id()).subjectId(f.aliceVamp().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Bob declines block -> Rush enters combat
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        // Both hand strike -> 1 damage each; Alice has 1 blood (so 0 blood left, still ready!), Bob has 4 -> 3 blood
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        while (f.game().view().currentCombat().isPresent()) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        // Bravo triggers for Alice because Alice's vampire entered combat and is still READY (0 -> 1 blood)
        assertThat(f.aliceVamp().region()).isEqualTo(Region.READY);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Now test Monster: Bob's locked vampire blocks Alice's bleed and sends Alice's 1-blood vampire to TORPOR
        f.aliceVamp().set(Attributes.LOCKED, false);
        f.aliceVamp().set(Attributes.BLOOD, 1);
        f.bobVamp().set(Attributes.BLOOD, 3);
        f.bobVamp().set(Attributes.STRENGTH, 2);
        f.bobVamp().set(Attributes.LOCKED, false);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        CombatView combat2 = f.game().view().currentCombat().orElseThrow();
        while (combat2.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat2.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        while (f.game().view().currentCombat().isPresent()) {
            UUID imp = combat2.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        // Monster is optional ([ANK 20210309-3]): Bob chooses to burn 1 blood to unlock.
        f.game().input().receive(f.bobExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .argumentName(Attributes.OPTION)
                .argumentValue(new ArgumentValue.OptionsValue(List.of("UNLOCK"))).build());
        drain(f.game());

        // Alice went to TORPOR -> Monster burns 1 blood from Bob (3 - 1 dmg - 1 Monster = 1) and unlocks Bob!
        assertThat(f.aliceVamp().region()).isEqualTo(Region.TORPOR);
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(f.bobVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void capitalistIsSabbatOnlyAndGainsBloodOnSuccessfulBleedAgainstPrey() {
        TwoPlayerFixture f = createFixture();
        // Alice's default vampire is Camarilla (200001) -> cannot play Capitalist
        Entity capFail = EntityUtils.card(StandardGameActions.ARCHETYPE_CAPITALIST, Region.HAND, f.alice().id());
        capFail.set(Attributes.INDEX, "0");
        f.game().registerEntity(capFail);
        f.alice().reconcile();
        assertThat(f.game().getView(capFail.id()).usableGameActions()).isEmpty();

        // Give Alice a Sabbat vampire
        Entity sabbatVampE = EntityUtils.card("200001", Region.READY, f.alice().id());
        sabbatVampE.set(Attributes.SECT, net.vekn.vtes.enums.Sect.SABBAT.name());
        sabbatVampE.set(Attributes.BLOOD, "2");
        sabbatVampE.set(Attributes.CAPACITY, "4");
        f.game().registerEntity(sabbatVampE);
        f.alice().reconcile();
        View sabbatVamp = f.game().getView(sabbatVampE.id());

        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_CAPITALIST, sabbatVamp);

        // Bleed Bob (Alice's prey)
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(sabbatVamp.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Capitalist gains +1 blood (2 -> 3)
        assertThat(sabbatVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Once per turn: unlock and bleed again -> no second blood gain
        sabbatVamp.set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(sabbatVamp.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        assertThat(sabbatVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void conniverGainsBloodOnlyWhenPreyLosesPoolOnThirdPlayersTurn() {
        TwoPlayerFixture f = createFixture();
        Entity carolE = EntityUtils.player("Carol", f.game().id());
        carolE.set(Attributes.POOL, "20");
        carolE.set(Attributes.PREDATOR, f.bob().id().toString());
        carolE.set(Attributes.PREY, f.alice().id().toString());
        f.game().registerEntity(carolE);
        PlayerView carol = f.game().getView(carolE.id(), PlayerView.class);
        f.bob().set(Attributes.PREY, carol.id().toString());
        f.alice().set(Attributes.PREDATOR, carol.id().toString());
        f.game().view().reconcile();

        f.aliceVamp().set(Attributes.BLOOD, 1);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_CONNIVER, f.aliceVamp());
        View conniverCard = f.aliceVamp().attachedViews().stream()
                .filter(v -> StandardGameActions.ARCHETYPE_CONNIVER.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow();

        // On Alice's turn, Bob losing pool does NOT trigger Conniver
        f.bob().set(Attributes.POOL, 29);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(conniverCard.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // On Bob's turn, Bob losing pool does NOT trigger Conniver
        f.game().view().set(Attributes.ACTIVE_PLAYER, f.bob().id());
        f.bob().set(Attributes.POOL, 28);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // On Carol's turn, Bob (Alice's prey) losing pool opens Conniver's optional lock choice
        f.game().view().set(Attributes.ACTIVE_PLAYER, carol.id());
        f.bob().set(Attributes.POOL, 27);
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.OPTION).value("LOCK").build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(conniverCard.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void creepShowIsTrifleSabbatAndTriggersOnDodgeOrCombatEnds() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.SECT, net.vekn.vtes.enums.Sect.SABBAT.name());
        f.aliceVamp().set(Attributes.BLOOD, 2);
        f.alice().set(Attributes.MASTER_ACTIONS, 1);

        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_CREEP_SHOW, f.aliceVamp());
        // Trifle refunds the master action
        assertThat(f.alice().masterActions()).isEqualTo(1);

        // Enter combat via Rush and have Bob choose DODGE
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        Entity rushCard = EntityUtils.card("990403", Region.HAND, f.alice().id());
        rushCard.set(Attributes.INDEX, "0");
        f.game().registerEntity(rushCard);
        f.alice().reconcile();
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990403").providerId(rushCard.id()).subjectId(f.aliceVamp().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).kind(StrikeKind.DODGE).build());
        drain(f.game());

        // Creep Show gave Alice's vampire +1 blood (2 -> 3)
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void curmudgeonChoosesPreyMinionInUnlockAndGainsBloodWhenBlocked() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 2);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_CURMUDGEON, f.aliceVamp());
        View curmudgeonCard = f.aliceVamp().attachedViews().stream()
                .filter(v -> StandardGameActions.ARCHETYPE_CURMUDGEON.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow();

        // Switch to Bob's (prey's) UNLOCK phase
        f.game().view().set(Attributes.ACTIVE_PLAYER, f.bob().id());
        f.game().view().setPhase(Phase.UNLOCK);
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.CURMUDGEON_CHOOSE_TARGET);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CURMUDGEON_CHOOSE_TARGET)
                .subjectId(f.aliceVamp().id())
                .providerId(curmudgeonCard.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        assertThat(curmudgeonCard.optionalId(Attributes.CURMUDGEON_TARGET)).contains(f.bobVamp().id());

        // Bob's chosen minion bleeds Alice and Alice blocks it
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).minionId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), net.vekn.vtes.messages.DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        // [ANK 20210309-3]: Curmudgeon opens optional lock choice prompt; accept LOCK
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.OPTION).value("LOCK").build());
        drain(f.game());

        // Curmudgeon locked and gave Alice's vampire +1 blood (2 -> 3)
        assertThat(curmudgeonCard.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void dabblerPromptsChoiceAfterActionUsingThreeDisciplinesAndUnlocks() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 3);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_DABBLER, f.aliceVamp());

        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        Entity actCard = EntityUtils.card("990410", Region.HAND, f.alice().id());
        actCard.set(Attributes.INDEX, "0");
        Entity mod1 = EntityUtils.card("990411", Region.HAND, f.alice().id());
        mod1.set(Attributes.INDEX, "1");
        Entity mod2 = EntityUtils.card("990412", Region.HAND, f.alice().id());
        mod2.set(Attributes.INDEX, "2");
        f.game().registerEntity(actCard);
        f.game().registerEntity(mod1);
        f.game().registerEntity(mod2);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990410").providerId(actCard.id()).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        // Play mod1 during AS_THE_ACTION_IS_ANNOUNCED (Alice has impulse)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990411").providerId(mod1.id()).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        // Play mod2 during BLOCKS_DECLINED (Alice has impulse)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990412").providerId(mod2.id()).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        passAllCancel(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Dabbler choice prompt should now be active
        assertThat(f.game().view().currentGameAction()).isPresent();
        assertThat(f.game().view().currentGameAction().get().definition().id())
                .isEqualTo(StandardGameActions.DABBLER_CHOICE_ACTION);

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.DABBLER_CHOICE)
                .value(StandardGameActions.DABBLER_OPTION_BURN_TO_UNLOCK).build());
        drain(f.game());

        // Burned 1 blood (3 -> 2) and unlocked!
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(f.aliceVamp().optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void guruAndTraditionalistTriggerOnReferendumOutcome() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.SECT, net.vekn.vtes.enums.Sect.SABBAT.name());
        f.aliceVamp().set(Attributes.BLOOD, 2);
        f.bobVamp().set(Attributes.BLOOD, 2);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_GURU, f.aliceVamp());
        f.game().view().set(Attributes.ACTIVE_PLAYER, f.bob().id());
        f.bob().set(Attributes.MASTER_ACTIONS, 1);
        playArchetype(f, f.bob(), f.bobExtId(), StandardGameActions.ARCHETYPE_TRADITIONALIST, f.bobVamp());
        f.game().view().set(Attributes.ACTIVE_PLAYER, f.alice().id());

        // Create a referendum called by Alice's vampire that PASSES -> Guru triggers (+1 blood)
        UUID bhTargetId = UUID.randomUUID();
        f.game().registerEntity(Entity.builder()
                .id(bhTargetId)
                .type(net.vekn.vtes.enums.EntityType.MINION)
                .attribute(Attributes.OWNER, f.bob().id())
                .attribute(Attributes.CONTROLLER, f.bob().id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 2)
                .build());
        ActionView action1 = ActionView.builder(f.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(f.aliceVamp().id())
                .actingPlayerId(f.alice().id())
                .build();
        net.vekn.vtes.views.ReferendumView refPass = net.vekn.vtes.views.ReferendumView.builder(f.game())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .actionId(action1.id())
                .callingPlayerId(f.alice().id())
                .callingMinionId(f.aliceVamp().id())
                .argument(Attributes.TARGET_MINION, bhTargetId.toString())
                .build();
        refPass.set(Attributes.CAST_VOTES,
                "MINION:" + f.aliceVamp().id() + ":" + f.alice().id() + ":FOR:2");
        refPass.set(Attributes.VOTES_FOR, 2);
        refPass.set(Attributes.VOTES_AGAINST, 1);
        refPass.set(Attributes.REFERENDUM_STATE, net.vekn.vtes.enums.ReferendumState.RESOLVING);
        f.game().view().set(Attributes.CURRENT_REFERENDUM, refPass.id());
        f.game().queue().push(Events.resolveReferendum(refPass.id()));
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Create a referendum where Bob's vampire votes AGAINST and it FAILS -> Traditionalist triggers (+1 blood)
        net.vekn.vtes.views.ReferendumView refFail = net.vekn.vtes.views.ReferendumView.builder(f.game())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(f.alice().id())
                .callingMinionId(f.aliceVamp().id())
                .build();
        refFail.set(Attributes.CAST_VOTES,
                "MINION:" + f.bobVamp().id() + ":" + f.bob().id() + ":AGAINST:1");
        refFail.set(Attributes.REFERENDUM_STATE, net.vekn.vtes.enums.ReferendumState.RESOLVING);
        f.game().view().set(Attributes.CURRENT_REFERENDUM, refFail.id());
        f.game().queue().push(Events.resolveReferendum(refFail.id()));
        drain(f.game());
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void lonerGainsBloodInInfluencePhaseOnlyWhenSoleActor() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 2);
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_LONER, f.aliceVamp());

        // Succeed at a bleed with only aliceVamp acting
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        // Advance to Influence phase -> Loner gives +1 blood (2 -> 3)
        f.game().queue().push(Events.switchPhase(Phase.INFLUENCE));
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Next turn: a second minion also attempts an action -> Loner does NOT trigger
        f.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drain(f.game());
        Entity otherVamp = EntityUtils.card("200001", Region.READY, f.alice().id());
        otherVamp.set(Attributes.BLOOD, "2");
        otherVamp.set(Attributes.CAPACITY, "4");
        otherVamp.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, "true");
        f.game().registerEntity(otherVamp);
        f.aliceVamp().set(Attributes.ATTEMPTED_ACTION_THIS_TURN, true);
        f.aliceVamp().set(Attributes.SUCCEEDED_ACTION_THIS_TURN, true);
        f.game().queue().push(Events.switchPhase(Phase.INFLUENCE));
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void sociopathIsSabbatOnlyAndGainsBloodWhenSendingOpponentToTorpor() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.SECT, net.vekn.vtes.enums.Sect.SABBAT.name());
        f.aliceVamp().set(Attributes.BLOOD, 2);
        f.aliceVamp().set(Attributes.STRENGTH, 2);
        f.bobVamp().set(Attributes.BLOOD, 1);

        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_SOCIOPATH, f.aliceVamp());

        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        Entity rushCard = EntityUtils.card("990403", Region.HAND, f.alice().id());
        rushCard.set(Attributes.INDEX, "0");
        f.game().registerEntity(rushCard);
        f.alice().reconcile();
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("990403").providerId(rushCard.id()).subjectId(f.aliceVamp().id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        while (f.game().view().currentCombat().isPresent()) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }

        // Bob went to TORPOR -> Alice's Sociopath gained +1 blood (2 - 1 dmg + 1 Sociopath = 2)
        assertThat(f.bobVamp().region()).isEqualTo(Region.TORPOR);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void saulotsAvengingFistGrantsStrengthAndRushWithTremereStealth() {
        TwoPlayerFixture f = createFixture();
        // Non-Salubri cannot play Saulot's Avenging Fist
        Entity fistFail = EntityUtils.card(StandardGameActions.ARCHETYPE_SAULOTS_AVENGING_FIST, Region.HAND, f.alice().id());
        fistFail.set(Attributes.INDEX, "0");
        f.game().registerEntity(fistFail);
        f.alice().reconcile();
        assertThat(f.game().getView(fistFail.id()).usableGameActions()).isEmpty();

        // Give Alice a Salubri vampire and Bob a Tremere vampire
        Entity salubriE = EntityUtils.card("200001", Region.READY, f.alice().id());
        salubriE.set(Attributes.CLAN, "Salubri");
        salubriE.set(Attributes.BLOOD, "3");
        salubriE.set(Attributes.CAPACITY, "5");
        salubriE.set(Attributes.STRENGTH, "1");
        f.game().registerEntity(salubriE);
        f.alice().reconcile();
        View salubri = f.game().getView(salubriE.id());

        f.bobVamp().set(Attributes.CLAN, "Tremere");

        int poolBefore = f.alice().pool();
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_SAULOTS_AVENGING_FIST, salubri);
        assertThat(f.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(salubri.integerValue(Attributes.STRENGTH, 0).value()).isEqualTo(2);

        View fistCard = salubri.attachedViews().stream()
                .filter(v -> StandardGameActions.ARCHETYPE_SAULOTS_AVENGING_FIST.equals(
                        v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow();

        // Rush Tremere -> +1 stealth directed action
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.SAULOTS_AVENGING_FIST_RUSH)
                .providerId(fistCard.id()).subjectId(salubri.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());

        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.optionalBoolean(Attributes.DIRECTED, false)).isTrue();
        assertThat(action.optionalInteger(Attributes.STEALTH, 0)).isEqualTo(1);
    }

    @Test
    void saulotsGuidingWisdomGrantsTitleAbstainAndEndCombatBeforeRange() {
        TwoPlayerFixture f = createFixture();
        // Camarilla Salubri cannot receive Guiding Wisdom (requires Independent Salubri)
        Entity salubriE = EntityUtils.card("200001", Region.READY, f.alice().id());
        salubriE.set(Attributes.CLAN, "Salubri");
        salubriE.set(Attributes.SECT, net.vekn.vtes.enums.Sect.INDEPENDENT.name());
        salubriE.set(Attributes.BLOOD, "3");
        salubriE.set(Attributes.CAPACITY, "5");
        f.game().registerEntity(salubriE);
        f.alice().reconcile();
        View salubri = f.game().getView(salubriE.id());

        int poolBefore = f.alice().pool();
        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_SAULOTS_GUIDING_WISDOM, salubri);
        assertThat(f.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(salubri.enumValue(Attributes.TITLE, net.vekn.vtes.enums.Title.class, null).value())
                .isEqualTo(net.vekn.vtes.enums.Title.VOTES_2);

        View wisdomCard = salubri.attachedViews().stream()
                .filter(v -> StandardGameActions.ARCHETYPE_SAULOTS_GUIDING_WISDOM.equals(
                        v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow();

        // 1. Referendum: salubri has 2 votes and can lock to force Bob's Prince to abstain
        ActionView dummyAction = ActionView.builder(f.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(f.bobVamp().id())
                .actingPlayerId(f.bob().id())
                .build();
        net.vekn.vtes.views.ReferendumView ref = net.vekn.vtes.views.ReferendumView.builder(f.game())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .actionId(dummyAction.id())
                .callingPlayerId(f.bob().id())
                .callingMinionId(f.bobVamp().id())
                .build();
        ref.set(Attributes.REFERENDUM_STATE, net.vekn.vtes.enums.ReferendumState.POLLING);
        f.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        assertThat(ref.availableVotesForMinion(salubri)).isEqualTo(2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.SAULOTS_GUIDING_WISDOM_ABSTAIN)
                .providerId(wisdomCard.id()).subjectId(salubri.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.bobVamp().id().toString()).build());
        drain(f.game());

        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.isMinionAbstaining(f.bobVamp().id())).isTrue();

        // 2. Combat BEFORE_RANGE involving Alice's other vampire -> unlock salubri, end combat once per turn
        f.game().view().clearCurrentReferendum();
        salubri.set(Attributes.LOCKED, false);
        CombatView combat = CombatView.builder(f.game())
                .actingMinionId(f.aliceVamp().id())
                .actingPlayerId(f.alice().id())
                .defendingMinionId(f.bobVamp().id())
                .defendingPlayerId(f.bob().id())
                .step(CombatStep.BEFORE_RANGE)
                .build();
        f.game().view().set(Attributes.CURRENT_COMBAT, combat.id());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.SAULOTS_GUIDING_WISDOM_END_COMBAT)
                .providerId(wisdomCard.id()).subjectId(salubri.id()).build());
        drain(f.game());

        assertThat(salubri.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(wisdomCard.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)).isTrue();
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        while (f.game().view().currentCombat().isPresent()) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            UUID ext = imp.equals(f.alice().id()) ? f.aliceExtId() : f.bobExtId();
            f.game().input().receive(ext, PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(imp).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentCombat()).isEmpty();
    }

    @Test
    void saulotsHealingTouchReducesRescueCostGrantsBloodAndHealsOtherMinion() {
        TwoPlayerFixture f = createFixture();
        Entity salubriE = EntityUtils.card("200001", Region.READY, f.alice().id());
        salubriE.set(Attributes.CLAN, "Salubri");
        salubriE.set(Attributes.BLOOD, "1");
        salubriE.set(Attributes.CAPACITY, "5");
        f.game().registerEntity(salubriE);
        f.alice().reconcile();
        View salubri = f.game().getView(salubriE.id());

        playArchetype(f, f.alice(), f.aliceExtId(), StandardGameActions.ARCHETYPE_SAULOTS_HEALING_TOUCH, salubri);
        View touchCard = salubri.attachedViews().stream()
                .filter(v -> StandardGameActions.ARCHETYPE_SAULOTS_HEALING_TOUCH.equals(
                        v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow();

        // Put Alice's non-Tremere vampire in TORPOR with 0 blood
        f.aliceVamp().moveTo(Region.TORPOR);
        f.aliceVamp().set(Attributes.BLOOD, 0);
        assertThat(StandardGameActions.effectiveRescueCost(f.game(), salubri, f.aliceVamp())).isEqualTo(0);

        // Rescuing a Tremere still costs 2 blood
        f.bobVamp().set(Attributes.CLAN, "Tremere");
        assertThat(StandardGameActions.effectiveRescueCost(f.game(), salubri, f.bobVamp())).isEqualTo(2);

        // Execute rescue of non-Tremere with 0 blood on both -> succeeds and rescued vampire gains +1 blood!
        f.game().view().setPhase(Phase.MINION);
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.RESCUE).subjectId(salubri.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().region()).isEqualTo(Region.READY);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Heal action adds 1 life (capped at starting life 3) to an ally at +1 stealth
        Entity allyE = EntityUtils.card("990413", Region.READY, f.alice().id());
        allyE.set(Attributes.LIFE, "1");
        f.game().registerEntity(allyE);
        f.alice().reconcile();
        View ally = f.game().getView(allyE.id());

        salubri.set(Attributes.LOCKED, false);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.SAULOTS_HEALING_TOUCH_HEAL)
                .providerId(touchCard.id()).subjectId(salubri.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(ally.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());

        ActionView healAction = f.game().view().currentAction().orElseThrow();
        assertThat(healAction.optionalBoolean(Attributes.DIRECTED, true)).isFalse();
        assertThat(healAction.optionalInteger(Attributes.STEALTH, 0)).isEqualTo(1);

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());

        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }
}
