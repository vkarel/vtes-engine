package net.vekn.vtes.effects.arguments;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardTestHarness;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.*;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TypedGameActionArgumentsTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static Environment createEnv() {
        Cards cards = StandardCards.create();
        return Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .build();
    }

    private static void drain(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static Entity minionEntity(String name, UUID ownerId, String cardId, Region region, int blood) {
        return Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, ownerId)
                .attribute(Attributes.CONTROLLER, ownerId)
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .build();
    }

    @Test
    void shouldRoundTripPolymorphicPromptSpecsAndProvideArgumentValues() throws Exception {
        UUID e1 = UUID.randomUUID();
        UUID e2 = UUID.randomUUID();
        List<ArgumentPromptSpec> specs = List.of(
                new ArgumentPromptSpec.NumberRangeSpec(1, 4, 1, "transfers"),
                new ArgumentPromptSpec.EntityChoiceSpec(
                        List.of(EntityType.MINION, EntityType.CARD),
                        List.of(Region.READY),
                        List.of(e1, e2),
                        1,
                        1),
                new ArgumentPromptSpec.AllocationSpec(
                        List.of(EntityType.PLAYER),
                        List.of(e1, e2),
                        4,
                        4,
                        2,
                        null,
                        1,
                        3,
                        Map.of(e1, 3, e2, 2),
                        "pool"),
                new ArgumentPromptSpec.OptionChoiceSpec(
                        ArgumentPromptSpec.OptionDomain.CLAN,
                        List.of(new ArgumentPromptSpec.OptionItem("TOREADOR", "Toreador")),
                        1,
                        1));

        for (ArgumentPromptSpec spec : specs) {
            String json = MAPPER.writeValueAsString(spec);
            assertThat(MAPPER.readValue(json, ArgumentPromptSpec.class)).isEqualTo(spec);
        }

        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        List<ArgumentValue> values = List.of(
                new ArgumentValue.NumberValue(3),
                new ArgumentValue.EntitiesValue(List.of(e1)),
                new ArgumentValue.AllocationValue(Map.of(e1, 2, e2, 2)),
                new ArgumentValue.OptionsValue(List.of("TOREADOR")));

        for (ArgumentValue val : values) {
            ProvideGameActionArgument msg = ProvideGameActionArgument.builder()
                    .gameId(gameId)
                    .playerId(playerId)
                    .gameActionId(actionId)
                    .argumentName("arg")
                    .argumentValue(val)
                    .build();
            String json = MAPPER.writeValueAsString(msg);
            GameMessage parsed = MAPPER.readValue(json, GameMessage.class);
            assertThat(parsed).isInstanceOf(ProvideGameActionArgument.class);
            ProvideGameActionArgument restored = (ProvideGameActionArgument) parsed;
            assertThat(restored.argumentValue()).isEqualTo(val);
            assertThat(restored.value()).isEqualTo(val.toCanonicalString());
        }
    }

    @Test
    void shouldEvaluateSerializeSurviveSnapshotAndValidateInfluenceToNumberRange() {
        Environment env = createEnv();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();

        Entity gameEntity = EntityUtils.createTestGame();
        Entity alice = EntityUtils.player("Alice", gameEntity.id(), aliceExt);
        alice.set(Attributes.TRANSFERS, "4");
        alice.set(Attributes.POOL, "30");
        Entity bob = EntityUtils.player("Bob", gameEntity.id(), bobExt);
        alice.set(Attributes.PREY, bob.id().toString());
        bob.set(Attributes.PREY, alice.id().toString());
        gameEntity.set(Attributes.ACTIVE_PLAYER, alice.id().toString());
        gameEntity.set(Attributes.PHASE, Phase.INFLUENCE.name());

        Entity cryptCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, "200016")
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.BLOOD, 0)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .entity(cryptCard)
                .build();
        game.reconcile();

        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(alice.id())
                .actionId(StandardGameActions.INFLUENCE_TO)
                .subjectId(cryptCard.id())
                .build());
        drain(game);

        // Snapshot reconstitution preserves evaluated NumberRangeSpec
        Game reloaded = new Game.Builder()
                .environment(env)
                .id(game.id())
                .fromJson(game.toJson())
                .build();
        reloaded.reconcile();

        ClientStateSerializer serializer = ClientStateSerializer.builder().build();
        ClientGameUpdate update = serializer.project(
                reloaded, reloaded.getView(alice.id(), PlayerView.class), ClientSerializationMode.ALL);
        ClientArgumentPrompt prompt = update.prompts().argumentPrompt();
        assertThat(prompt).isNotNull();
        assertThat(prompt.argumentName()).isEqualTo(Attributes.AMOUNT);
        assertThat(prompt.spec()).isEqualTo(new ArgumentPromptSpec.NumberRangeSpec(1, 4, 1, "transfers"));

        // Out-of-range typed value throws EngineInvalidArgumentException and preserves prompt
        assertThatThrownBy(() -> {
            reloaded.input().receive(aliceExt, ProvideGameActionArgument.builder()
                    .gameId(reloaded.id())
                    .playerId(alice.id())
                    .gameActionId(prompt.gameActionId())
                    .argumentName(Attributes.AMOUNT)
                    .argumentValue(new ArgumentValue.NumberValue(9))
                    .build());
            drain(reloaded);
        }).isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(reloaded.view().currentGameAction().orElseThrow().argumentPromptSpec()).isPresent();

        // Valid NumberValue succeeds
        reloaded.input().receive(aliceExt, ProvideGameActionArgument.builder()
                .gameId(reloaded.id())
                .playerId(alice.id())
                .gameActionId(prompt.gameActionId())
                .argumentName(Attributes.AMOUNT)
                .argumentValue(new ArgumentValue.NumberValue(3))
                .build());
        drain(reloaded);

        View reloadedCard = reloaded.getView(cryptCard.id());
        assertThat(reloadedCard.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(reloaded.getView(alice.id(), PlayerView.class).transfers()).isEqualTo(1);
    }

    @Test
    void shouldEvaluateCollapsedEntityChoiceForPlayersAndPermanents() {
        Environment env = createEnv();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();

        Entity gameEntity = EntityUtils.createTestGame();
        Entity alice = EntityUtils.player("Alice", gameEntity.id(), aliceExt);
        Entity bob = EntityUtils.player("Bob", gameEntity.id(), bobExt);
        alice.set(Attributes.PREY, bob.id().toString());
        bob.set(Attributes.PREY, alice.id().toString());
        gameEntity.set(Attributes.ACTIVE_PLAYER, alice.id().toString());
        gameEntity.set(Attributes.PHASE, Phase.MINION.name());

        Entity aliceVampire = minionEntity("AliceVamp", alice.id(), "200122", Region.READY, 4);
        Entity torporVamp = minionEntity("TorporVamp", alice.id(), "200022", Region.TORPOR, 0);
        Entity kindredCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, "101055")
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 0)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .entity(aliceVampire)
                .entity(torporVamp)
                .entity(kindredCard)
                .build();
        game.reconcile();
        game.view().setActivePlayer(alice.id());
        game.view().setPhase(Phase.MINION);

        // Standard BLEED auto-targets prey without prompting for TARGET_PLAYER and skips CANCEL_WINDOW
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(alice.id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(aliceVampire.id())
                .build());
        drain(game);
        assertThat(game.view().currentGameAction()).isEmpty();
        net.vekn.vtes.views.ActionView bleedAction = game.view().currentAction().orElseThrow();
        assertThat(bleedAction.targetPlayerId()).contains(bob.id());
        bleedAction.fail();
        drain(game);
        aliceVampire.set(Attributes.LOCKED, "false");
        game.view().setPhase(Phase.MINION);

        // Player selection exception (Kindred Spirits 101055)
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(alice.id())
                .actionId("101055")
                .providerId(kindredCard.id())
                .subjectId(aliceVampire.id())
                .build());
        drain(game);

        GameActionView kindredGa = game.view().currentGameAction().orElseThrow();
        assertThat(kindredGa.argumentPromptSpec()).contains(new ArgumentPromptSpec.EntityChoiceSpec(
                List.of(EntityType.PLAYER), null, List.of(bob.id()), 1, 1));
        kindredGa.cancel();
        game.removeGameAction(kindredGa);
        game.view().setPhase(Phase.MINION);

        // Minion/permanent selection (RESCUE from TORPOR)
        game.input().receive(aliceExt, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(alice.id())
                .actionId(StandardGameActions.RESCUE)
                .subjectId(aliceVampire.id())
                .build());
        drain(game);

        ClientArgumentPrompt rescuePrompt = ClientStateSerializer.builder().build()
                .project(game, game.getView(alice.id(), PlayerView.class), ClientSerializationMode.ALL)
                .prompts()
                .argumentPrompt();
        assertThat(rescuePrompt.spec()).isEqualTo(new ArgumentPromptSpec.EntityChoiceSpec(
                List.of(EntityType.MINION),
                List.of(Region.TORPOR),
                List.of(torporVamp.id()),
                1,
                1));

        // Reject entity outside candidateIds
        assertThatThrownBy(() -> {
            game.input().receive(aliceExt, ProvideGameActionArgument.builder()
                    .gameId(game.id())
                    .playerId(alice.id())
                    .gameActionId(rescuePrompt.gameActionId())
                    .argumentName(Attributes.TARGET_MINION)
                    .argumentValue(new ArgumentValue.EntitiesValue(List.of(aliceVampire.id())))
                    .build());
            drain(game);
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldEvaluateKineResourcesAndTwoStepParityShiftAllocationsAndClanOption() {
        Environment env = createEnv();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID carolExt = UUID.randomUUID();

        Entity gameEntity = EntityUtils.createTestGame();
        Entity alice = EntityUtils.player("Alice", gameEntity.id(), aliceExt);
        alice.set(Attributes.POOL, "10");
        Entity bob = EntityUtils.player("Bob", gameEntity.id(), bobExt);
        bob.set(Attributes.POOL, "20");
        Entity carol = EntityUtils.player("Carol", gameEntity.id(), carolExt);
        carol.set(Attributes.POOL, "15");
        alice.set(Attributes.PREY, bob.id().toString());
        bob.set(Attributes.PREY, carol.id().toString());
        carol.set(Attributes.PREY, alice.id().toString());
        gameEntity.set(Attributes.ACTIVE_PLAYER, alice.id().toString());
        gameEntity.set(Attributes.PHASE, Phase.MINION.name());

        Entity actingVamp = minionEntity("PrinceVamp", alice.id(), "200107", Region.READY, 4);
        Entity krcCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, "101056")
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity parityCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, "101353")
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 1)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .entity(carol)
                .entity(actingVamp)
                .entity(krcCard)
                .entity(parityCard)
                .build();
        game.reconcile();
        game.view().setActivePlayer(alice.id());
        game.view().setPhase(Phase.MINION);

        // Kine Resources Contested terms prompt
        GameActionView krcTerms = GameActionView.builder(game)
                .ownerId(alice.id())
                .controllerId(alice.id())
                .gameActionId("101056:terms")
                .build();
        ArgumentPromptSpec.AllocationSpec krcSpec = (ArgumentPromptSpec.AllocationSpec)
                krcTerms.argumentPromptSpec().orElseThrow();
        assertThat(krcSpec.targetEntityTypes()).containsExactly(EntityType.PLAYER);
        assertThat(krcSpec.candidateIds()).containsExactlyInAnyOrder(alice.id(), bob.id(), carol.id());
        assertThat(krcSpec.minTotal()).isEqualTo(4);
        assertThat(krcSpec.maxTotal()).isEqualTo(4);
        assertThat(krcSpec.minTargets()).isEqualTo(2);
        assertThat(krcSpec.maxTargets()).isNull();
        assertThat(krcSpec.minPerTarget()).isEqualTo(1);
        assertThat(krcSpec.maxPerTarget()).isNull();
        assertThat(krcSpec.perTargetMax()).isNull();
        assertThat(krcSpec.unit()).isEqualTo("pool");
        assertThat(krcTerms.handleArgument(
                Attributes.ALLOCATIONS,
                new ArgumentValue.AllocationValue(Map.of(bob.id(), 4)))).isFalse();
        assertThat(krcTerms.handleArgument(
                Attributes.ALLOCATIONS,
                new ArgumentValue.AllocationValue(Map.of(bob.id(), 2, carol.id(), 2)))).isTrue();
        krcTerms.cancel();
        game.removeGameAction(krcTerms);

        // Two-step Parity Shift terms: step 1 targetPlayer -> step 2 AllocationSpec excludes chosen targetPlayer
        GameActionView parityTerms = GameActionView.builder(game)
                .ownerId(alice.id())
                .controllerId(alice.id())
                .gameActionId("101353:terms")
                .build();
        ArgumentPromptSpec.EntityChoiceSpec step1 = (ArgumentPromptSpec.EntityChoiceSpec)
                parityTerms.argumentPromptSpec().orElseThrow();
        assertThat(step1.entityTypes()).containsExactly(EntityType.PLAYER);
        assertThat(step1.regions()).isNull();
        assertThat(step1.candidateIds()).containsExactlyInAnyOrder(bob.id(), carol.id());
        assertThat(step1.minSelections()).isEqualTo(1);
        assertThat(step1.maxSelections()).isEqualTo(1);

        assertThat(parityTerms.handleArgument(
                Attributes.TARGET_PLAYER,
                new ArgumentValue.EntitiesValue(List.of(bob.id())))).isTrue();

        assertThat(parityTerms.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
        ArgumentPromptSpec.AllocationSpec step2 = (ArgumentPromptSpec.AllocationSpec)
                parityTerms.argumentPromptSpec().orElseThrow();
        assertThat(step2.targetEntityTypes()).containsExactly(EntityType.PLAYER);
        assertThat(step2.candidateIds()).containsExactlyInAnyOrder(alice.id(), carol.id());
        assertThat(step2.minTotal()).isEqualTo(3);
        assertThat(step2.maxTotal()).isEqualTo(3);
        assertThat(step2.minTargets()).isEqualTo(1);
        assertThat(step2.maxTargets()).isNull();
        assertThat(step2.minPerTarget()).isEqualTo(1);
        assertThat(step2.maxPerTarget()).isNull();
        assertThat(step2.perTargetMax()).isNull();
        assertThat(step2.unit()).isEqualTo("pool");
        assertThat(parityTerms.handleArgument(
                Attributes.ALLOCATIONS,
                new ArgumentValue.AllocationValue(Map.of(alice.id(), 2, carol.id(), 1)))).isTrue();
        parityTerms.cancel();
        game.removeGameAction(parityTerms);

        // OptionChoiceArgument.clan
        GameActionArgument clanArg = StandardGameActions.clanArgument(Attributes.CLAN);
        GameActionView clanAction = GameActionView.builder(game)
                .ownerId(alice.id())
                .controllerId(alice.id())
                .gameActionId(StandardGameActions.INFLUENCE_OUT)
                .build();
        clanAction.setState(GameActionState.GATHERING_ARGUMENTS);
        clanArg.evaluate(clanAction);

        ArgumentPromptSpec.OptionChoiceSpec clanSpec = (ArgumentPromptSpec.OptionChoiceSpec)
                clanAction.argumentPromptSpec().orElseThrow();
        assertThat(clanSpec.domain()).isEqualTo(ArgumentPromptSpec.OptionDomain.CLAN);
        assertThat(clanSpec.options()).hasSize(Clan.values().length);
        assertThat(clanArg.validate(clanAction, new ArgumentValue.OptionsValue(List.of("TOREADOR")))).isTrue();
        assertThat(clanArg.isValid(clanAction, "Brujah")).isTrue();
        assertThat(clanArg.validate(clanAction, new ArgumentValue.OptionsValue(List.of("NOT_A_CLAN")))).isFalse();
    }

    @Test
    void burnInPlayValidatorTargetActionsDeriveEntityChoiceSpecForArmyOfRatsAndTierOfSouls() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), "200122", 5);
        CardView bobVamp = t.spawnVampire(t.bob(), "200122", 5);
        CardView armyOfRats = t.spawnInPlayCard(t.bob(), "100093");
        CardView tierOfSouls = t.spawnInPlayCard(t.bob(), "101984");
        tierOfSouls.set(Attributes.ATTACHED_TO, bobVamp.id());
        t.game().reconcile();
        ClientStateSerializer serializer = ClientStateSerializer.builder().build();

        // Burn Army of Rats (100093) derives EntityChoiceSpec with Army of Rats as single candidate
        t.chooseAction(t.alice(), "burn_in_play:100093", aliceVamp, armyOfRats);
        GameActionView ratsGa = t.game().view().currentGameAction().orElseThrow();
        ArgumentPromptSpec.EntityChoiceSpec ratsSpec = (ArgumentPromptSpec.EntityChoiceSpec)
                ratsGa.argumentPromptSpec().orElseThrow();
        assertThat(ratsSpec.entityTypes()).containsExactly(EntityType.CARD);
        assertThat(ratsSpec.minSelections()).isEqualTo(1);
        assertThat(ratsSpec.maxSelections()).isEqualTo(1);
        assertThat(ratsSpec.candidateIds()).containsExactly(armyOfRats.id());

        ClientGameUpdate ratsUpdate = serializer.project(
                t.game(), t.alice(), ClientSerializationMode.ALL);
        assertThat(ratsUpdate.prompts().argumentPrompt().spec()).isEqualTo(ratsSpec);

        assertThat(ratsGa.handleArgument(
                Attributes.TARGET_CARD,
                new ArgumentValue.EntitiesValue(List.of(armyOfRats.id())))).isTrue();
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(armyOfRats.region()).isEqualTo(Region.ASH_HEAP);

        // Burn Tier of Souls (101984) derives EntityChoiceSpec with attached Tier of Souls as candidate
        aliceVamp.set(Attributes.LOCKED, false);
        t.chooseAction(t.alice(), "burn_in_play:101984", aliceVamp, tierOfSouls);
        GameActionView tierGa = t.game().view().currentGameAction().orElseThrow();
        ArgumentPromptSpec.EntityChoiceSpec tierSpec = (ArgumentPromptSpec.EntityChoiceSpec)
                tierGa.argumentPromptSpec().orElseThrow();
        assertThat(tierSpec.entityTypes()).containsExactly(EntityType.CARD);
        assertThat(tierSpec.minSelections()).isEqualTo(1);
        assertThat(tierSpec.maxSelections()).isEqualTo(1);
        assertThat(tierSpec.candidateIds()).containsExactly(tierOfSouls.id());

        assertThat(tierGa.handleArgument(
                Attributes.TARGET_CARD,
                new ArgumentValue.EntitiesValue(List.of(tierOfSouls.id())))).isTrue();
        t.passCancelWindow();
        t.resolveCurrentActionUnblocked();
        assertThat(tierOfSouls.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void minionTapAndAnarchFreePressEmitStructuredNumberRangeAndOptionChoiceSpecs() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.game().view().set(Attributes.PHASE, Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        CardView aliceVamp = t.spawnVampire(t.alice(), "200122", 5);
        CardView minionTap = t.spawnHandCard(t.alice(), "101217");

        // Minion Tap step 1: EntityChoiceSpec (derived), step 2: NumberRangeSpec (1..5 blood)
        t.chooseAction(t.alice(), "101217", t.alice(), minionTap);
        GameActionView tapGa = t.game().view().currentGameAction().orElseThrow();
        ArgumentPromptSpec.EntityChoiceSpec tapTargetSpec = (ArgumentPromptSpec.EntityChoiceSpec)
                tapGa.argumentPromptSpec().orElseThrow();
        assertThat(tapTargetSpec.candidateIds()).containsExactly(aliceVamp.id());

        assertThat(tapGa.handleArgument(
                Attributes.TARGET_MINION,
                new ArgumentValue.EntitiesValue(List.of(aliceVamp.id())))).isTrue();
        ArgumentPromptSpec.NumberRangeSpec tapAmountSpec = (ArgumentPromptSpec.NumberRangeSpec)
                tapGa.argumentPromptSpec().orElseThrow();
        assertThat(tapAmountSpec).isEqualTo(new ArgumentPromptSpec.NumberRangeSpec(1, 5, 1, "blood"));
        assertThat(tapGa.handleArgument(Attributes.AMOUNT, new ArgumentValue.NumberValue(3))).isTrue();
        t.passCancelWindow();
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(t.alice().pool()).isEqualTo(23);

        // The Anarch Free Press hunt follow-up emits OptionChoiceSpec (YES / NO)
        GameActionView pressGa = GameActionView.builder(t.game())
                .ownerId(t.alice().id())
                .controllerId(t.alice().id())
                .gameActionId(StandardGameActions.ANARCH_FREE_PRESS_HUNT)
                .build();
        pressGa.setState(GameActionState.GATHERING_ARGUMENTS);
        pressGa.evaluateCurrentArgument();
        ArgumentPromptSpec.OptionChoiceSpec pressSpec = (ArgumentPromptSpec.OptionChoiceSpec)
                pressGa.argumentPromptSpec().orElseThrow();
        assertThat(pressSpec.domain()).isEqualTo(ArgumentPromptSpec.OptionDomain.CUSTOM);
        assertThat(pressSpec.options().stream().map(ArgumentPromptSpec.OptionItem::value).toList())
                .containsExactly("YES", "NO");
        assertThat(pressGa.handleArgument(
                Attributes.ANARCH_FREE_PRESS_CHOICE,
                new ArgumentValue.OptionsValue(List.of("NO")))).isTrue();
    }

    @Test
    void entityChoiceSpecCarriesTargetActionLabelOverridesFromArgumentDefinitions() {
        CardTestHarness t = CardTestHarness.threePlayer();
        t.game().view().set(Attributes.PHASE, Phase.DISCARD);
        t.game().view().set(Attributes.GAME_WINDOW, net.vekn.vtes.enums.GameWindow.DISCARD_PHASE);
        t.alice().set(Attributes.DISCARD_ACTIONS, 1);
        CardView handCard = t.spawnHandCard(t.alice(), "101217");

        t.chooseAction(t.alice(), StandardGameActions.DISCARD_CARD, t.alice());
        ClientArgumentPrompt discardPrompt = ClientStateSerializer.builder().build()
                .project(t.game(), t.alice(), ClientSerializationMode.ALL)
                .prompts()
                .argumentPrompt();

        assertThat(discardPrompt).isNotNull();
        assertThat(discardPrompt.spec()).isInstanceOf(ArgumentPromptSpec.EntityChoiceSpec.class);
        ArgumentPromptSpec.EntityChoiceSpec discardSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) discardPrompt.spec();
        assertThat(discardSpec.candidateIds()).containsExactly(handCard.id());
        assertThat(discardSpec.targetActionLabel()).isEqualTo("Discard");
        assertThat(discardSpec.targetActionLabelI18n()).isEqualTo(
                net.vekn.vtes.client.ClientLocalizedText.of("targetAction.discard", "Discard"));

        // Direct EntityChoiceArgument builder targetActionLabel also serializes cleanly
        EntityChoiceArgument customArg = EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(ga -> List.of(handCard.id()))
                .targetActionLabel("Gain 1 blood")
                .build();
        GameActionView customGa = t.game().view().currentGameAction().orElseThrow();
        customArg.evaluate(customGa);
        ArgumentPromptSpec.EntityChoiceSpec customSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) customGa.argumentPromptSpec().orElseThrow();
        assertThat(customSpec.targetActionLabel()).isEqualTo("Gain 1 blood");
        assertThat(customSpec.targetActionLabelI18n()).isNull();
    }

    @Test
    void uncontrolledAddBloodActionsSerializeDescriptiveTargetActionLabels() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView elder = t.spawnVampire(t.alice(), "200848", 9); // Lucian (DOM PRE)
        CardView youngerUnc = t.spawnUncontrolled(t.alice(), "200080", 0); // Andre LeRoux (cap 3)
        CardView govern = t.spawnHandCard(t.alice(), "100845"); // Govern the Unaligned
        CardView enchant = t.spawnHandCard(t.alice(), "100640"); // Enchant Kindred
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        GameActionDefinition governSup = t.game().cards().byId("100845").gameActions(t.game()).toList().get(1);
        t.chooseAction(t.alice(), governSup.id(), elder, govern);

        ClientArgumentPrompt governPrompt = ClientStateSerializer.builder().build()
                .project(t.game(), t.alice(), ClientSerializationMode.ALL)
                .prompts()
                .argumentPrompt();
        assertThat(governPrompt).isNotNull();
        ArgumentPromptSpec.EntityChoiceSpec governSpec =
                (ArgumentPromptSpec.EntityChoiceSpec) governPrompt.spec();
        assertThat(governSpec.candidateIds()).containsExactly(youngerUnc.id());
        assertThat(governSpec.targetActionLabel()).isEqualTo("Add 3 blood to this vampire");
        assertThat(governSpec.targetActionLabelI18n()).isEqualTo(
                net.vekn.vtes.client.ClientLocalizedText.of(
                        "targetAction.addBloodToVampire",
                        java.util.Map.of("amount", 3),
                        "Add 3 blood to this vampire"));

        GameActionDefinition enchantSup = t.game().cards().byId("100640").gameActions(t.game()).toList().get(1);
        assertThat(enchantSup.arguments().getFirst().targetActionLabel())
                .isEqualTo("Add 2 blood to this vampire");
        assertThat(enchantSup.arguments().getFirst().targetActionLabelI18n()).isEqualTo(
                net.vekn.vtes.client.ClientLocalizedText.of(
                        "targetAction.addBloodToVampire",
                        java.util.Map.of("amount", 2),
                        "Add 2 blood to this vampire"));

        GameActionDefinition scoutingSup = t.game().cards().byId("101698").gameActions(t.game()).toList().get(1);
        assertThat(scoutingSup.arguments().getFirst().targetActionLabel())
                .isEqualTo("Add 2 blood to this vampire");

        GameActionDefinition fourthTrad = t.game().cards().byId("100782").gameActions(t.game()).findFirst().orElseThrow();
        assertThat(fourthTrad.arguments().getFirst().targetActionLabel())
                .isEqualTo("Add 3 blood to this vampire");

        GameActionDefinition thing = t.game().cards().byId("101972").gameActions(t.game()).findFirst().orElseThrow();
        assertThat(thing.arguments().getFirst().targetActionLabel())
                .isEqualTo("Add 2 blood to this vampire");

        assertThat(enchant.region()).isEqualTo(Region.HAND);
    }

    @Test
    void yesNoFactoriesAndPredicatesUnifyOptionTokens() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        GameActionView ga = GameActionView.builder(t.game())
                .ownerId(t.alice().id())
                .controllerId(t.alice().id())
                .gameActionId(StandardGameActions.ANARCH_FREE_PRESS_HUNT)
                .build();

        OptionChoiceArgument yesNo = OptionChoiceArgument.yesNo(
                Attributes.OPTION,
                "Take the Edge?",
                "Take the Edge",
                "Decline");
        assertThat(yesNo.name()).isEqualTo(Attributes.OPTION);
        assertThat(yesNo.description()).isEqualTo("Take the Edge?");
        yesNo.evaluate(ga);

        ArgumentPromptSpec.OptionChoiceSpec spec = (ArgumentPromptSpec.OptionChoiceSpec)
                ga.argumentPromptSpec().orElseThrow();
        assertThat(spec.domain()).isEqualTo(ArgumentPromptSpec.OptionDomain.CUSTOM);
        assertThat(spec.options()).containsExactly(
                new ArgumentPromptSpec.OptionItem(OptionTokens.YES, "Take the Edge"),
                new ArgumentPromptSpec.OptionItem(OptionTokens.NO, "Decline"));
        assertThat(yesNo.validate(ga, new ArgumentValue.OptionsValue(List.of(OptionTokens.YES)))).isTrue();
        assertThat(yesNo.validate(ga, new ArgumentValue.OptionsValue(List.of("yes")))).isTrue();
        assertThat(yesNo.validate(ga, new ArgumentValue.OptionsValue(List.of(OptionTokens.NO)))).isTrue();
        assertThat(yesNo.validate(ga, new ArgumentValue.OptionsValue(List.of("MAYBE")))).isFalse();

        OptionChoiceArgument prompted = OptionChoiceArgument.yesNoBuilder(Attributes.OPTION, "Yes", "No")
                .description("Answer truthfully")
                .promptedPlayer(av -> t.bob().id())
                .build();
        prompted.evaluate(ga);
        assertThat(ga.optionalId(Attributes.ARGUMENT_PROMPT_PLAYER)).contains(t.bob().id());

        assertThat(OptionChoiceArgument.isYes(OptionTokens.YES)).isTrue();
        assertThat(OptionChoiceArgument.isYes("  yes ")).isTrue();
        assertThat(OptionChoiceArgument.isYes(OptionTokens.NO)).isFalse();
        assertThat(OptionChoiceArgument.isYes((String) null)).isFalse();

        assertThat(OptionChoiceArgument.isYes(ga, Attributes.OPTION)).isFalse();
        assertThat(OptionChoiceArgument.isYes(ga, Attributes.OPTION, true)).isTrue();
        ga.set(Attributes.OPTION, OptionTokens.YES);
        assertThat(OptionChoiceArgument.isYes(ga, Attributes.OPTION)).isTrue();
        ga.set(Attributes.OPTION, OptionTokens.NO);
        assertThat(OptionChoiceArgument.isYes(ga, Attributes.OPTION, true)).isFalse();
        assertThat(OptionChoiceArgument.isYes(null, Attributes.OPTION, true)).isTrue();
    }
}
