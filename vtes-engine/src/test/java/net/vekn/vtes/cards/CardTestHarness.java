package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.messages.*;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Shared integration-test harness for VTES card and rules tests.
 * <p>
 * Caches a single immutable {@link Environment} backed by {@link StandardCards#create()}
 * across tests in the JVM and provides concise, fluent helpers for spawning entities,
 * switching phases, playing masters and actions, resolving blocking/impulse windows,
 * and driving combat steps.
 */
public final class CardTestHarness {
    private static final int DEFAULT_POOL = 20;
    private static final int DEFAULT_HAND_SIZE = 7;
    private static final int IMPULSE_GUARD = 24;

    private static final Cards SHARED_CARDS = StandardCards.create();
    private static final Environment SHARED_ENV = Environment.builder()
            .cards(SHARED_CARDS)
            .views(Views.instance())
            .gameActionDefinitions(StandardGameActions.create(SHARED_CARDS))
            .actionDefinitions(StandardGameActions.actionDefinitions(SHARED_CARDS))
            .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(SHARED_CARDS))
            .referendumDefinitions(StandardGameActions.referendumDefinitions(SHARED_CARDS))
            .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(SHARED_CARDS))
            .build();

    private final Environment env;
    private final Game game;
    private final PlayerView alice;
    private final UUID aliceExt;
    private final PlayerView bob;
    private final UUID bobExt;
    private final PlayerView carol;
    private final UUID carolExt;

    /**
     * Named game-action argument pair supplied when playing cards or abilities through the harness.
     *
     * @param name  argument attribute key (e.g. {@link Attributes#TARGET_MINION})
     * @param value serialized argument value
     */
    public record Arg(String name, String value) {
        /**
         * Creates an argument pair from a string value.
         *
         * @param name  argument key, must not be null
         * @param value argument value, must not be null
         * @return argument record
         */
        public static Arg of(String name, String value) {
            return new Arg(
                    Objects.requireNonNull(name, "Argument name is null"),
                    Objects.requireNonNull(value, "Argument value is null"));
        }

        /**
         * Creates an argument pair from an entity UUID.
         *
         * @param name argument key, must not be null
         * @param id   target entity UUID, must not be null
         * @return argument record
         */
        public static Arg of(String name, UUID id) {
            return new Arg(
                    Objects.requireNonNull(name, "Argument name is null"),
                    Objects.requireNonNull(id, "Argument entity id is null").toString());
        }

        /**
         * Creates an argument pair from a {@link View}'s entity UUID.
         *
         * @param name argument key, must not be null
         * @param view target view, must not be null
         * @return argument record
         */
        public static Arg of(String name, View view) {
            return of(name, Objects.requireNonNull(view, "Argument view is null").id());
        }
    }

    private CardTestHarness(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView carol,
            UUID carolExt) {
        this.env = env;
        this.game = game;
        this.alice = alice;
        this.aliceExt = aliceExt;
        this.bob = bob;
        this.bobExt = bobExt;
        this.carol = carol;
        this.carolExt = carolExt;
    }

    /**
     * Returns the JVM-shared immutable {@link Cards} catalog built by {@link StandardCards#create()}.
     *
     * @return shared standard card catalog
     */
    public static Cards sharedCards() {
        return SHARED_CARDS;
    }

    /**
     * Returns the JVM-shared immutable {@link Environment} backed by {@link #sharedCards()}.
     *
     * @return shared engine environment
     */
    public static Environment sharedEnvironment() {
        return SHARED_ENV;
    }

    /**
     * Creates a three-player table ({@code Alice -> Bob -> Carol -> Alice}) initialized in
     * {@link Phase#MINION} with {@code Alice} as active player, 20 pool each, and hand size 7.
     *
     * @return initialized three-player harness
     */
    public static CardTestHarness threePlayer() {
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID carolExt = UUID.randomUUID();
        Entity aliceE = playerEntity("Alice", gameId, aliceExt);
        Entity bobE = playerEntity("Bob", gameId, bobExt);
        Entity carolE = playerEntity("Carol", gameId, carolExt);

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, carolE.id().toString());
        bobE.set(Attributes.PREY, carolE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        carolE.set(Attributes.PREY, aliceE.id().toString());
        carolE.set(Attributes.PREDATOR, bobE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(SHARED_ENV)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(carolE)
                .build();
        game.reconcile();

        return new CardTestHarness(
                SHARED_ENV,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(carolE.id(), PlayerView.class),
                carolExt);
    }

    /**
     * Creates a two-player table ({@code Alice <-> Bob}) initialized in {@link Phase#MINION}
     * with {@code Alice} as active player, 20 pool each, and hand size 7.
     *
     * @return initialized two-player harness
     */
    public static CardTestHarness twoPlayer() {
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = playerEntity("Alice", gameId, aliceExt);
        Entity bobE = playerEntity("Bob", gameId, bobExt);

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(SHARED_ENV)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();

        return new CardTestHarness(
                SHARED_ENV,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                null,
                null);
    }

    private static Entity playerEntity(String name, UUID gameId, UUID extId) {
        Entity e = EntityUtils.player(name, gameId, extId);
        e.set(Attributes.POOL, String.valueOf(DEFAULT_POOL));
        e.set(Attributes.HAND_SIZE, String.valueOf(DEFAULT_HAND_SIZE));
        return e;
    }

    /**
     * Returns the shared {@link Environment}.
     *
     * @return engine environment
     */
    public Environment env() {
        return env;
    }

    /**
     * Returns the shared {@link Cards} catalog.
     *
     * @return standard cards repository
     */
    public Cards cards() {
        return SHARED_CARDS;
    }

    /**
     * Returns the {@link Game} under test.
     *
     * @return active game instance
     */
    public Game game() {
        return game;
    }

    /**
     * Returns player Alice.
     *
     * @return Alice's player view
     */
    public PlayerView alice() {
        return alice;
    }

    /**
     * Returns player Bob (Alice's prey).
     *
     * @return Bob's player view
     */
    public PlayerView bob() {
        return bob;
    }

    /**
     * Returns player Carol (Bob's prey / Alice's predator on a 3-player table, or {@code null} on a 2-player table).
     *
     * @return Carol's player view, or {@code null} in two-player mode
     */
    public PlayerView carol() {
        return carol;
    }

    /**
     * Returns Alice's external sender UUID.
     *
     * @return Alice external UUID
     */
    public UUID aliceExt() {
        return aliceExt;
    }

    /**
     * Returns Bob's external sender UUID.
     *
     * @return Bob external UUID
     */
    public UUID bobExt() {
        return bobExt;
    }

    /**
     * Returns Carol's external sender UUID, or {@code null} on a two-player table.
     *
     * @return Carol external UUID, or {@code null}
     */
    public UUID carolExt() {
        return carolExt;
    }

    /**
     * Resolves the external sender UUID corresponding to {@code playerId}.
     *
     * @param playerId player entity UUID, must not be null
     * @return external sender UUID
     * @throws IllegalArgumentException if {@code playerId} does not belong to this table
     */
    public UUID extFor(UUID playerId) {
        Objects.requireNonNull(playerId, "PlayerId is null");
        if (playerId.equals(alice.id())) {
            return aliceExt;
        }
        if (playerId.equals(bob.id())) {
            return bobExt;
        }
        if (carol != null && playerId.equals(carol.id())) {
            return carolExt;
        }
        throw new IllegalArgumentException("Unknown playerId: " + playerId);
    }

    /**
     * Resolves the external sender UUID corresponding to {@code player}.
     *
     * @param player player view, must not be null
     * @return external sender UUID
     */
    public UUID extFor(PlayerView player) {
        return extFor(Objects.requireNonNull(player, "Player is null").id());
    }

    /**
     * Returns the {@link PlayerView} for {@code playerId}.
     *
     * @param playerId player entity UUID, must not be null
     * @return player view
     */
    public PlayerView player(UUID playerId) {
        return game.view().player(Objects.requireNonNull(playerId, "PlayerId is null"));
    }

    // -------------------------------------------------------------------------
    // Phase transitions
    // -------------------------------------------------------------------------

    /**
     * Sets {@code activePlayer}, switches the game to {@code phase} and its base {@link GameWindow},
     * and reconciles the game.
     *
     * @param activePlayer Methuselah whose turn is active, must not be null
     * @param phase        target turn phase, must not be null
     * @return this harness
     */
    public CardTestHarness enterPhase(PlayerView activePlayer, Phase phase) {
        Objects.requireNonNull(activePlayer, "Active player is null");
        Objects.requireNonNull(phase, "Phase is null");
        game.view().set(Attributes.ACTIVE_PLAYER, activePlayer.id());
        game.view().setPhase(phase);
        GameWindow window = switch (phase) {
            case UNLOCK -> GameWindow.UNLOCK_PHASE;
            case MASTER -> GameWindow.MASTER_PHASE;
            case MINION -> GameWindow.MINION_PHASE_ACTION;
            case INFLUENCE -> GameWindow.INFLUENCE_PHASE;
            case DISCARD -> GameWindow.DISCARD_PHASE;
        };
        game.view().setWindow(window);
        game.handleAllEvents();
        game.reconcile();
        return this;
    }

    /**
     * Enters {@link Phase#UNLOCK} for {@code activePlayer}.
     *
     * @param activePlayer Methuselah whose unlock phase begins
     * @return this harness
     */
    public CardTestHarness enterUnlockPhase(PlayerView activePlayer) {
        return enterPhase(activePlayer, Phase.UNLOCK);
    }

    /**
     * Transitions {@code activePlayer} through {@link Phase#DISCARD} into a fresh {@link Phase#UNLOCK},
     * ensuring phase-change and unlock-phase triggers fire even when already in {@link Phase#UNLOCK}.
     *
     * @param activePlayer Methuselah whose next unlock phase begins
     * @return this harness
     */
    public CardTestHarness advanceToNextUnlock(PlayerView activePlayer) {
        Objects.requireNonNull(activePlayer, "Active player is null");
        game.view().set(Attributes.ACTIVE_PLAYER, activePlayer.id());
        game.view().setPhase(Phase.DISCARD);
        game.view().setPhase(Phase.UNLOCK);
        game.handleAllEvents();
        game.reconcile();
        return this;
    }

    /**
     * Enters {@link Phase#MASTER} for {@code activePlayer} and grants {@code masterActions}.
     *
     * @param activePlayer  Methuselah whose master phase begins
     * @param masterActions number of master phase actions available
     * @return this harness
     */
    public CardTestHarness enterMasterPhase(PlayerView activePlayer, int masterActions) {
        enterPhase(activePlayer, Phase.MASTER);
        activePlayer.set(Attributes.MASTER_ACTIONS, masterActions);
        game.reconcile();
        return this;
    }

    /**
     * Enters {@link Phase#MINION} for {@code activePlayer}.
     *
     * @param activePlayer Methuselah whose minion phase begins
     * @return this harness
     */
    public CardTestHarness enterMinionPhase(PlayerView activePlayer) {
        return enterPhase(activePlayer, Phase.MINION);
    }

    /**
     * Enters {@link Phase#DISCARD} for {@code activePlayer}.
     *
     * @param activePlayer Methuselah whose discard phase begins
     * @return this harness
     */
    public CardTestHarness enterDiscardPhase(PlayerView activePlayer) {
        return enterPhase(activePlayer, Phase.DISCARD);
    }

    // -------------------------------------------------------------------------
    // Entity spawning
    // -------------------------------------------------------------------------

    /**
     * Spawns a ready, unlocked vampire in {@link Region#READY} with the specified {@code blood}.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG vampire card ID
     * @param blood  starting blood counters
     * @return spawned vampire view
     */
    public CardView spawnVampire(PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.LOCKED, "false");
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a locked vampire in {@link Region#TORPOR} with the specified {@code blood}.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG vampire card ID
     * @param blood  starting blood counters
     * @return spawned torpor vampire view
     */
    public CardView spawnTorporVampire(PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.TORPOR, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.LOCKED, "true");
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a crypt card in {@link Region#UNCONTROLLED} with the specified {@code blood}.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG crypt card ID
     * @param blood  starting blood counters
     * @return spawned uncontrolled card view
     */
    public CardView spawnUncontrolled(PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.UNCONTROLLED, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.INDEX, String.valueOf(owner.uncontrolled().size()));
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a ready, unlocked ally in {@link Region#READY} with the specified {@code life}.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG ally card ID
     * @param life   starting life counters
     * @return spawned ally view
     */
    public CardView spawnAlly(PlayerView owner, String cardId, int life) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.LIFE, String.valueOf(life));
        e.set(Attributes.LOCKED, "false");
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a library card in {@code owner}'s {@link Region#HAND} at the next sequential hand index.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG card ID
     * @return spawned hand card view
     */
    public CardView spawnHandCard(PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(owner.hand().size()));
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a library card in {@code owner}'s {@link Region#LIBRARY} at the next sequential index.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG card ID
     * @return spawned library card view
     */
    public CardView spawnLibraryCard(PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.LIBRARY, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(owner.library().size()));
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a crypt card in {@code owner}'s {@link Region#CRYPT} at the next sequential index.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG crypt card ID
     * @return spawned crypt card view
     */
    public CardView spawnCryptCard(PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.CRYPT, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(owner.crypt().size()));
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a card in {@code owner}'s {@link Region#ASH_HEAP} at the next sequential index.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG card ID
     * @return spawned ash-heap card view
     */
    public CardView spawnAshHeapCard(PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.ASH_HEAP, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(owner.ashHeap().size()));
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns a standalone permanent in {@link Region#IN_PLAY} controlled by {@code owner}.
     *
     * @param owner  owning and controlling Methuselah
     * @param cardId KRCG card ID
     * @return spawned in-play card view
     */
    public CardView spawnInPlayCard(PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.IN_PLAY, owner.id(), owner.id());
        game.registerEntity(e);
        game.reconcile();
        return game.getView(e.id(), CardView.class);
    }

    /**
     * Spawns an in-play permanent controlled by {@code owner}, attaches it to {@code host},
     * synchronizes its provided game actions, and reconciles.
     *
     * @param owner  owning and controlling Methuselah
     * @param host   host view (minion or player) to attach to
     * @param cardId KRCG card ID
     * @return spawned and attached card view
     */
    public CardView attachInPlayCard(PlayerView owner, View host, String cardId) {
        CardView card = spawnInPlayCard(owner, cardId);
        host.attachView(card);
        card.syncProvidedGameActions();
        game.reconcile();
        return card;
    }

    // -------------------------------------------------------------------------
    // Game actions, arguments, and cancel/cost windows
    // -------------------------------------------------------------------------

    /**
     * Sends a {@link ChooseGameAction} without an explicit provider and processes all queued events.
     *
     * @param player   acting Methuselah
     * @param actionId game action definition ID
     * @param subject  subject view (player or minion)
     * @return this harness
     */
    public CardTestHarness chooseAction(PlayerView player, String actionId, View subject) {
        game.input().receive(extFor(player), ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subject.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Sends a {@link ChooseGameAction} with an explicit provider and processes all queued events.
     *
     * @param player   acting Methuselah
     * @param actionId game action definition ID
     * @param subject  subject view (player or minion)
     * @param provider provider card/entity view
     * @return this harness
     */
    public CardTestHarness chooseAction(PlayerView player, String actionId, View subject, View provider) {
        game.input().receive(extFor(player), ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subject.id())
                .providerId(provider.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Supplies a string argument to the currently active game action and processes all queued events.
     *
     * @param player  Methuselah providing the argument
     * @param argName argument key
     * @param value   argument string value
     * @return this harness
     */
    public CardTestHarness provideArg(PlayerView player, String argName, String value) {
        game.input().receive(extFor(player), ProvideGameActionArgument.builder()
                .gameId(game.id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Supplies an entity UUID argument to the currently active game action and processes all queued events.
     *
     * @param player  Methuselah providing the argument
     * @param argName argument key
     * @param id      entity UUID
     * @return this harness
     */
    public CardTestHarness provideArg(PlayerView player, String argName, UUID id) {
        return provideArg(player, argName, Objects.requireNonNull(id, "Argument entity id is null").toString());
    }

    /**
     * Supplies a view's entity UUID argument to the currently active game action.
     *
     * @param player  Methuselah providing the argument
     * @param argName argument key
     * @param view    target view
     * @return this harness
     */
    public CardTestHarness provideArg(PlayerView player, String argName, View view) {
        return provideArg(player, argName, Objects.requireNonNull(view, "Argument view is null").id());
    }

    /**
     * Checks whether the action identified by {@code actionId} is assignable to {@code subject}
     * and usable with {@code provider} in the current game state.
     *
     * @param provider providing card/permanent view, may be {@code null}
     * @param actionId game action definition ID
     * @param subject  acting subject view
     * @return {@code true} if assignable and usable
     */
    public boolean isProvidedUsable(View provider, String actionId, View subject) {
        GameActionDefinition def = game.gameActionDefinitions().byId(actionId);
        return def.isAssignable(game, subject) && def.isUsable(game, provider, subject);
    }

    /**
     * Checks whether {@code subject} has an assigned action entry for {@code actionId} provided
     * by {@code provider} that is currently usable.
     *
     * @param provider providing card/permanent view
     * @param actionId game action definition ID
     * @param subject  acting subject view
     * @return {@code true} if assigned from {@code provider} and currently usable
     */
    public boolean isAssignedProvidedUsable(View provider, String actionId, View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(game, provider, subject));
    }

    /**
     * Returns the list of currently usable game action IDs assigned directly to {@code subject}.
     *
     * @param subject subject view to inspect
     * @return list of usable game action definition IDs
     */
    public List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream()
                .map(GameActionDefinition::id)
                .toList();
    }

    /**
     * Passes priority for every player while {@link GameWindow#CANCEL_WINDOW} is active on {@code game}.
     *
     * @param game target game instance
     */
    public static void passAllCancelPriority(Game game) {
        int guard = 0;
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()
                && guard++ < IMPULSE_GUARD) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            game.handleAllEvents();
        }
    }

    /**
     * Passes all priority in {@link GameWindow#CANCEL_WINDOW} and pays remaining default costs in
     * {@link GameWindow#PAY_COST} until neither window is active.
     *
     * @return this harness
     */
    public CardTestHarness passCancelWindow() {
        int guard = 0;
        while ((game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                || game.view().currentWindow() == GameWindow.PAY_COST)
                && guard++ < IMPULSE_GUARD) {
            if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                UUID prio = game.view().priorityPlayerId().orElse(null);
                if (prio == null) {
                    break;
                }
                game.queue().push(Events.passCancelPriority(prio));
                game.handleAllEvents();
            } else if (game.view().currentWindow() == GameWindow.PAY_COST) {
                UUID prio = game.view().priorityPlayerId().orElse(alice.id());
                game.input().receive(extFor(prio), ChooseGameAction.builder()
                        .gameId(game.id())
                        .playerId(prio)
                        .actionId(StandardGameActions.PAY_REMAINING_COST)
                        .subjectId(prio)
                        .build());
                game.handleAllEvents();
            }
        }
        return this;
    }

    /**
     * Plays a Master card from hand using its primary card ID action, supplies any required arguments,
     * and passes cancel/cost windows so the master resolves immediately.
     *
     * @param player Methuselah playing the master card
     * @param card   master card view in hand
     * @param args   optional arguments in prompt order
     * @return this harness
     */
    public CardTestHarness playMaster(PlayerView player, CardView card, Arg... args) {
        return playAction(player, card.card().id(), player, card, args);
    }

    /**
     * Plays any card or ability action (Master, Action, Modifier, Reaction, Combat, or Use),
     * supplies optional arguments in order, and passes cancel/cost windows.
     *
     * @param player   Methuselah choosing the action
     * @param actionId game action definition ID
     * @param subject  subject view (player or minion)
     * @param provider provider card/permanent view (may be {@code null} for innate actions)
     * @param args     optional arguments in prompt order
     * @return this harness
     */
    public CardTestHarness playAction(
            PlayerView player, String actionId, View subject, View provider, Arg... args) {
        if (provider == null) {
            chooseAction(player, actionId, subject);
        } else {
            chooseAction(player, actionId, subject, provider);
        }
        for (Arg arg : args) {
            provideArg(player, arg.name(), arg.value());
        }
        return passCancelWindow();
    }

    /**
     * Returns all {@link GameActionDefinition}s on {@code provider}'s card that are assignable
     * and currently usable for {@code subject}.
     *
     * @param provider provider card view
     * @param subject  subject view (player or minion)
     * @return list of usable game action definitions
     */
    public List<GameActionDefinition> usableActions(View provider, View subject) {
        return provider.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> card.gameActions(game)
                        .filter(def -> def.isAssignable(game, subject) && def.isUsable(game, provider, subject))
                        .toList())
                .orElse(List.of());
    }

    /**
     * Plays the {@code actionIndex}-th game action defined on {@code card}, supplies any required
     * arguments, and passes cancel/cost windows.
     *
     * @param player      Methuselah choosing the action
     * @param card        provider card view
     * @param actionIndex zero-based index into {@code card.card().gameActionIds()}
     * @param subject     subject view (player or minion)
     * @param args        optional arguments in prompt order
     * @return this harness
     */
    public CardTestHarness playCardAction(
            PlayerView player, CardView card, int actionIndex, View subject, Arg... args) {
        String actionId = card.card().gameActionIds().get(actionIndex);
        return playAction(player, actionId, subject, card, args);
    }

    /**
     * Plays the first currently usable action defined on {@code provider} for {@code subject},
     * supplies any arguments, and passes cancel/cost windows.
     *
     * @param player   Methuselah choosing the action
     * @param subject  subject view (player or minion)
     * @param provider provider card view
     * @param args     optional arguments in prompt order
     * @return this harness
     */
    public CardTestHarness playFirstUsableAction(
            PlayerView player, View subject, View provider, Arg... args) {
        String actionId = usableActions(provider, subject).getFirst().id();
        return playAction(player, actionId, subject, provider, args);
    }

    /**
     * Declares an innate {@link StandardGameActions#BLEED} action for {@code actingMinion}
     * and passes cancel/cost windows.
     *
     * @param player       acting Methuselah
     * @param actingMinion ready unlocked minion
     * @return the opened {@link ActionView}
     */
    public ActionView declareBleed(PlayerView player, View actingMinion) {
        playAction(player, StandardGameActions.BLEED, actingMinion, null);
        return currentAction();
    }

    /**
     * Declares a bleed by {@code actingMinion}, blocks it with {@code blockingMinion}, and
     * passes action impulses until combat starts.
     *
     * @param actingPlayer   acting Methuselah
     * @param actingMinion   ready unlocked acting minion
     * @param blockerPlayer  blocking Methuselah
     * @param blockingMinion ready unlocked blocking minion
     * @return the opened {@link CombatView}
     */
    public CombatView bleedAndBlock(
            PlayerView actingPlayer, View actingMinion, PlayerView blockerPlayer, View blockingMinion) {
        declareBleed(actingPlayer, actingMinion);
        passActionImpulse(actingPlayer);
        declareBlock(blockerPlayer, blockingMinion);
        passActionImpulse(blockerPlayer);
        passAllActionImpulse();
        return currentCombat();
    }

    // -------------------------------------------------------------------------
    // Action impulse & blocking
    // -------------------------------------------------------------------------

    /**
     * Returns the currently active {@link ActionView}.
     *
     * @return current action view
     */
    public ActionView currentAction() {
        return game.view().currentAction().orElseThrow();
    }

    /**
     * Sends {@link PassActionImpulse} for {@code player} and handles events.
     *
     * @param player Methuselah holding action impulse
     * @return this harness
     */
    public CardTestHarness passActionImpulse(PlayerView player) {
        game.input().receive(extFor(player), PassActionImpulse.builder()
                .gameId(game.id())
                .playerId(player.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * If another Methuselah currently holds action impulse, passes their impulse until
     * {@code targetPlayer} holds impulse (or the action ends).
     *
     * @param targetPlayer desired impulse holder
     * @return this harness
     */
    public CardTestHarness passActionImpulseTo(PlayerView targetPlayer) {
        int guard = 0;
        while (game.view().currentAction().isPresent() && guard++ < IMPULSE_GUARD) {
            ActionView act = game.view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null || imp.equals(targetPlayer.id())) {
                break;
            }
            if (act.state() == ActionState.SELECT_BLOCKERS && act.canPlayerDeclineBlocks(imp)) {
                declineBlocks(player(imp));
            } else {
                passActionImpulse(player(imp));
            }
        }
        return this;
    }

    /**
     * Declares a block attempt by {@code blockingMinion} controlled by {@code blockerPlayer}.
     *
     * @param blockerPlayer  blocking Methuselah
     * @param blockingMinion ready unlocked candidate blocker
     * @return this harness
     */
    public CardTestHarness declareBlock(PlayerView blockerPlayer, View blockingMinion) {
        game.input().receive(extFor(blockerPlayer), DeclareBlock.builder()
                .gameId(game.id())
                .playerId(blockerPlayer.id())
                .minionId(blockingMinion.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares that the acting minion's current block attempt succeeds ({@link DeclareBlocked})
     * and handles queued events.
     *
     * @param actingPlayer acting Methuselah conceding the block
     * @return this harness
     */
    public CardTestHarness declareBlocked(PlayerView actingPlayer) {
        game.input().receive(extFor(actingPlayer), DeclareBlocked.builder()
                .gameId(game.id())
                .playerId(actingPlayer.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Ceases the current block attempt ({@link CeaseBlock}) for {@code blockerPlayer}
     * and handles queued events.
     *
     * @param blockerPlayer blocking Methuselah ceasing the block attempt
     * @return this harness
     */
    public CardTestHarness ceaseBlock(PlayerView blockerPlayer) {
        game.input().receive(extFor(blockerPlayer), CeaseBlock.builder()
                .gameId(game.id())
                .playerId(blockerPlayer.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declines blocking on the current action for {@code player}.
     *
     * @param player Methuselah declining to block
     * @return this harness
     */
    public CardTestHarness declineBlocks(PlayerView player) {
        game.input().receive(extFor(player), DeclineBlocks.builder()
                .gameId(game.id())
                .playerId(player.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Passes action impulses (without calling {@link #declineBlocks}) until the current action
     * resolves, opens a follow-up prompt, opens a referendum, or enters combat.
     *
     * @return this harness
     */
    public CardTestHarness passAllActionImpulse() {
        int guard = 0;
        while (game.view().currentAction().isPresent()
                && game.view().currentCombat().isEmpty()
                && game.view().currentGameAction().isEmpty()
                && game.view().currentReferendum().isEmpty()
                && guard++ < IMPULSE_GUARD) {
            ActionView act = game.view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.state() == ActionState.SELECT_BLOCKERS && act.canPlayerDeclineBlocks(imp)) {
                declineBlocks(player(imp));
            } else if (act.state() == ActionState.BLOCK_ATTEMPT && act.blockingMinionId().isPresent()) {
                if (imp.equals(act.actingPlayerId()) && act.intercept() >= act.stealth()) {
                    declareBlocked(player(imp));
                } else if (act.canPlayerCeaseBlock(imp)) {
                    ceaseBlock(player(imp));
                } else {
                    passActionImpulse(player(imp));
                }
            } else {
                passActionImpulse(player(imp));
            }
            passCancelWindow();
        }
        return this;
    }

    /**
     * Passes action impulses and declines blocks until the current action resolves,
     * enters combat, opens a referendum, or opens a follow-up prompt ({@code currentGameAction}).
     *
     * @return this harness
     */
    public CardTestHarness resolveCurrentActionUnblocked() {
        int guard = 0;
        while (game.view().currentAction().isPresent()
                && game.view().currentCombat().isEmpty()
                && game.view().currentGameAction().isEmpty()
                && game.view().currentReferendum().isEmpty()
                && guard++ < IMPULSE_GUARD) {
            ActionView act = game.view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.canPlayerDeclineBlocks(imp)) {
                declineBlocks(player(imp));
            } else if (act.state() == ActionState.BLOCK_ATTEMPT
                    && act.blockingMinionId().isPresent()
                    && imp.equals(act.actingPlayerId())
                    && act.intercept() >= act.stealth()) {
                declareBlocked(player(imp));
            } else {
                passActionImpulse(player(imp));
            }
            passCancelWindow();
        }
        return this;
    }

    /**
     * Passes action impulses and declines blocks until the current action reaches {@code target}.
     *
     * @param target desired {@link ActionState}
     * @return current action view at {@code target}
     * @throws IllegalStateException if the action ends or does not reach {@code target}
     */
    public ActionView advanceActionTo(ActionState target) {
        int guard = 0;
        while (game.view().currentAction().isPresent()
                && game.view().currentAction().orElseThrow().state() != target
                && guard++ < IMPULSE_GUARD) {
            ActionView act = game.view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.canPlayerDeclineBlocks(imp)) {
                declineBlocks(player(imp));
            } else if (act.state() == ActionState.BLOCK_ATTEMPT
                    && act.blockingMinionId().isPresent()
                    && imp.equals(act.actingPlayerId())
                    && act.intercept() >= act.stealth()) {
                declareBlocked(player(imp));
            } else {
                passActionImpulse(player(imp));
            }
            passCancelWindow();
        }
        ActionView act = game.view().currentAction()
                .orElseThrow(() -> new IllegalStateException("Action ended before reaching " + target));
        if (act.state() != target) {
            throw new IllegalStateException("Expected action state " + target + " but was " + act.state());
        }
        return act;
    }

    // -------------------------------------------------------------------------
    // Referendum helpers
    // -------------------------------------------------------------------------

    /**
     * Returns the currently active {@link ReferendumView}.
     *
     * @return current referendum view
     */
    public ReferendumView currentReferendum() {
        return game.view().currentReferendum().orElseThrow();
    }

    /**
     * Sends {@link PassReferendumImpulse} for {@code player} and handles events.
     *
     * @param player Methuselah holding referendum impulse
     * @return this harness
     */
    public CardTestHarness passReferendumImpulse(PlayerView player) {
        game.input().receive(extFor(player), PassReferendumImpulse.builder()
                .gameId(game.id())
                .playerId(player.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Passes referendum impulses until the current referendum reaches {@code target}.
     *
     * @param target desired {@link ReferendumState}
     * @return current referendum view at {@code target}
     * @throws IllegalStateException if the referendum ends or does not reach {@code target}
     */
    public ReferendumView advanceReferendumTo(ReferendumState target) {
        int guard = 0;
        while (game.view().currentReferendum().isPresent()
                && game.view().currentReferendum().orElseThrow().state() != target
                && guard++ < IMPULSE_GUARD) {
            UUID imp = game.view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            passReferendumImpulse(player(imp));
            passCancelWindow();
        }
        ReferendumView ref = game.view().currentReferendum()
                .orElseThrow(() -> new IllegalStateException("Referendum ended before reaching " + target));
        if (ref.state() != target) {
            throw new IllegalStateException("Expected referendum state " + target + " but was " + ref.state());
        }
        return ref;
    }

    /**
     * Casts {@code amount} votes from {@code source} on {@code side} during polling.
     *
     * @param player voting Methuselah
     * @param source voting minion or source view
     * @param side   {@link VoteSide#FOR} or {@link VoteSide#AGAINST}
     * @param amount number of votes to cast
     * @return this harness
     */
    public CardTestHarness castVotes(PlayerView player, View source, VoteSide side, int amount) {
        game.input().receive(extFor(player), CastVotes.builder()
                .gameId(game.id())
                .playerId(player.id())
                .sourceId(source.id())
                .side(side)
                .amount(amount)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Advances the active referendum to {@link ReferendumState#POLLING}, casts votes from
     * {@code votingMinion} (if provided), and passes all remaining referendum impulses until
     * the referendum closes.
     *
     * @param voter        voting Methuselah (may be {@code null} to cast no votes)
     * @param votingMinion voting minion (may be {@code null} to cast no votes)
     * @param side         vote side
     * @param amount       number of votes to cast, or {@code < 0} to cast all votes available to {@code votingMinion}
     * @return this harness
     */
    public CardTestHarness resolveReferendum(
            PlayerView voter, View votingMinion, VoteSide side, int amount) {
        if (game.view().currentReferendum().isEmpty()) {
            return this;
        }
        ReferendumView ref = currentReferendum();
        if (ref.state() == ReferendumState.PRE_POLLING) {
            ref = advanceReferendumTo(ReferendumState.POLLING);
        }
        if (voter != null && votingMinion != null && amount != 0) {
            int guard = 0;
            while (game.view().currentReferendum().isPresent()
                    && game.view().currentReferendum().orElseThrow().state() == ReferendumState.POLLING
                    && !game.view().currentReferendum().orElseThrow().impulsePlayerId()
                    .map(voter.id()::equals).orElse(false)
                    && guard++ < IMPULSE_GUARD) {
                UUID imp = game.view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
                if (imp == null) {
                    break;
                }
                passReferendumImpulse(player(imp));
            }
            int votes = amount < 0 ? ref.totalVotesForMinion(votingMinion) : amount;
            if (votes > 0) {
                castVotes(voter, votingMinion, side, votes);
            }
        }
        int guard = 0;
        while (game.view().currentReferendum().isPresent() && guard++ < IMPULSE_GUARD) {
            UUID imp = game.view().currentReferendum().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            passReferendumImpulse(player(imp));
            passCancelWindow();
        }
        return this;
    }

    /**
     * Advances the active referendum to polling, casts all votes available to {@code votingMinion}
     * {@link VoteSide#FOR}, and passes all remaining referendum impulses until the referendum closes.
     *
     * @param voter        voting Methuselah
     * @param votingMinion voting minion
     * @return this harness
     */
    public CardTestHarness resolveReferendumFor(PlayerView voter, View votingMinion) {
        return resolveReferendum(voter, votingMinion, VoteSide.FOR, -1);
    }

    // -------------------------------------------------------------------------
    // Combat helpers
    // -------------------------------------------------------------------------

    /**
     * Opens a standalone {@link CombatView} between {@code acting} and {@code defending}.
     *
     * @param acting    acting minion in combat
     * @param defending defending minion in combat
     * @return initialized combat view
     */
    public CombatView startStandaloneCombat(View acting, View defending) {
        return CombatView.createStandalone(game, acting.id(), defending.id());
    }

    /**
     * Opens a standalone {@link CombatView} at {@link CombatRange#CLOSE} positioned directly at
     * {@code step} with {@code impulsePlayer} holding combat impulse.
     *
     * @param acting        acting minion in combat
     * @param defending     defending minion in combat
     * @param step          initial combat step (e.g. {@link CombatStep#CHOOSE_STRIKES})
     * @param impulsePlayer Methuselah holding initial combat impulse
     * @return initialized combat view
     */
    public CombatView startCombatAtStep(
            View acting, View defending, CombatStep step, PlayerView impulsePlayer) {
        CombatView combat = CombatView.createStandalone(game, acting.id(), defending.id());
        combat.setStep(step);
        combat.setRange(CombatRange.CLOSE);
        combat.set(Attributes.IMPULSE_PLAYER, impulsePlayer.id());
        game.view().setWindow(step.window());
        return combat;
    }

    /**
     * Returns the currently active {@link CombatView}.
     *
     * @return current combat view
     */
    public CombatView currentCombat() {
        return game.view().currentCombat().orElseThrow();
    }

    /**
     * Sends {@link PassCombatImpulse} for {@code player} and handles events.
     *
     * @param player Methuselah holding combat impulse
     * @return this harness
     */
    public CardTestHarness passCombatImpulse(PlayerView player) {
        game.input().receive(extFor(player), PassCombatImpulse.builder()
                .gameId(game.id())
                .playerId(player.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * If the opposing Methuselah currently holds combat impulse, passes their impulse so
     * {@code targetPlayer} holds impulse.
     *
     * @param targetPlayer desired combat impulse holder
     * @return this harness
     */
    public CardTestHarness passCombatImpulseTo(PlayerView targetPlayer) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return this;
        }
        UUID imp = combat.impulsePlayerId().orElse(null);
        if (imp != null && !imp.equals(targetPlayer.id())) {
            passCombatImpulse(player(imp));
        }
        return this;
    }

    /**
     * Passes combat impulses until the active {@link CombatStep} changes or combat closes.
     *
     * @return this harness
     */
    public CardTestHarness passCombatStep() {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return this;
        }
        CombatStep initial = combat.step();
        int guard = 0;
        while (game.view().currentCombat().isPresent()
                && game.view().currentCombat().orElseThrow().step() == initial
                && guard++ < 8) {
            UUID imp = game.view().currentCombat().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            passCombatImpulse(player(imp));
            passCancelWindow();
        }
        return this;
    }

    /**
     * Advances combat step-by-step until {@code target} step is reached.
     *
     * @param target target combat step
     * @return this harness
     * @throws IllegalStateException if combat ends or does not reach {@code target}
     */
    public CardTestHarness advanceCombatTo(CombatStep target) {
        int guard = 0;
        while (game.view().currentCombat().isPresent()
                && game.view().currentCombat().orElseThrow().step() != target
                && guard++ < IMPULSE_GUARD) {
            passCombatStep();
        }
        CombatView combat = game.view().currentCombat()
                .orElseThrow(() -> new IllegalStateException("Combat ended before reaching " + target));
        if (combat.step() != target) {
            throw new IllegalStateException("Expected combat step " + target + " but was " + combat.step());
        }
        return this;
    }

    /**
     * Declares a basic strike ({@link StrikeKind#HAND_STRIKE}, {@link StrikeKind#NONE}, etc.).
     *
     * @param player striking Methuselah
     * @param kind   strike kind
     * @return this harness
     */
    public CardTestHarness chooseStrike(PlayerView player, StrikeKind kind) {
        game.input().receive(extFor(player), ChooseStrike.builder()
                .gameId(game.id())
                .playerId(player.id())
                .kind(kind)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares a {@link StrikeKind#WEAPON_STRIKE} using {@code weaponCard}.
     *
     * @param player     striking Methuselah
     * @param weaponCard equipped weapon card view
     * @return this harness
     */
    public CardTestHarness chooseWeaponStrike(PlayerView player, View weaponCard) {
        game.input().receive(extFor(player), ChooseStrike.builder()
                .gameId(game.id())
                .playerId(player.id())
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(weaponCard.id())
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares a {@link StrikeKind#WEAPON_STRIKE} using {@code weaponCard} and an explicit
     * {@code strikeDefinitionId}.
     *
     * @param player             striking Methuselah
     * @param weaponCard         equipped weapon card view
     * @param strikeDefinitionId strike definition identifier
     * @return this harness
     */
    public CardTestHarness chooseWeaponStrike(
            PlayerView player, View weaponCard, String strikeDefinitionId) {
        game.input().receive(extFor(player), ChooseStrike.builder()
                .gameId(game.id())
                .playerId(player.id())
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(weaponCard.id())
                .strikeDefinitionId(strikeDefinitionId)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares a card-backed strike (such as a special strike, dodge, or combat-ends card)
     * supplying both {@code sourceCard} and {@code strikeDefinitionId}.
     *
     * @param player             striking Methuselah
     * @param kind               strike kind
     * @param sourceCard         card providing the strike
     * @param strikeDefinitionId strike definition identifier
     * @return this harness
     */
    public CardTestHarness chooseCardStrike(
            PlayerView player, StrikeKind kind, View sourceCard, String strikeDefinitionId) {
        game.input().receive(extFor(player), ChooseStrike.builder()
                .gameId(game.id())
                .playerId(player.id())
                .kind(kind)
                .sourceCardId(sourceCard.id())
                .strikeDefinitionId(strikeDefinitionId)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares damage prevention on {@code packetId} during {@link CombatStep#DAMAGE_RESOLUTION},
     * passing combat impulse to {@code player} first if needed.
     *
     * @param player   Methuselah preventing damage
     * @param packetId target damage packet ID
     * @param sourceId combat effect or permanent UUID granting prevention
     * @param grantId  prevention grant identifier
     * @param amount   damage amount to prevent
     * @return this harness
     */
    public CardTestHarness preventDamage(
            PlayerView player, int packetId, UUID sourceId, String grantId, int amount) {
        passCombatImpulseTo(player);
        game.input().receive(extFor(player), PreventDamage.builder()
                .gameId(game.id())
                .playerId(player.id())
                .packetId(packetId)
                .sourceId(sourceId)
                .grantId(grantId)
                .amount(amount)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Resolves an entire combat by choosing {@link StrikeKind#HAND_STRIKE} during
     * {@link CombatStep#CHOOSE_STRIKES} and passing combat impulse in all other steps
     * until combat closes.
     *
     * @return this harness
     */
    public CardTestHarness resolveHandStrikeCombat() {
        int guard = 0;
        while (game.view().currentCombat().isPresent() && guard++ < 36) {
            CombatView combat = game.view().currentCombat().orElseThrow();
            UUID imp = combat.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            PlayerView holder = player(imp);
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                chooseStrike(holder, StrikeKind.HAND_STRIKE);
            } else if (combat.step() == CombatStep.PRESS && combat.hasUnfulfilledMandatoryPressForPlayer(imp)) {
                UUID minionId = combat.combatantForPlayer(imp);
                combat.attachedEffects().stream()
                        .filter(e -> java.util.Optional.of(minionId).equals(e.subjectId()))
                        .flatMap(e -> e.definition().pressGrants().stream()
                                .filter(net.vekn.vtes.effects.combat.PressGrant::isMandatory)
                                .map(grant -> java.util.Map.entry(e.id(), grant)))
                        .findFirst()
                        .ifPresent(entry -> {
                            net.vekn.vtes.effects.combat.PressGrant grant = entry.getValue();
                            game.input().receive(extFor(holder), net.vekn.vtes.messages.DeclarePress.builder()
                                    .gameId(game.id())
                                    .playerId(holder.id())
                                    .sourceId(entry.getKey())
                                    .grantId(grant.grantId())
                                    .direction(grant.direction() == net.vekn.vtes.enums.PressDirection.END
                                            ? net.vekn.vtes.enums.PressDirection.END
                                            : net.vekn.vtes.enums.PressDirection.CONTINUE)
                                    .build());
                            game.handleAllEvents();
                        });
            } else {
                passCombatImpulse(holder);
            }
            passCancelWindow();
        }
        return this;
    }

    /**
     * Declares a strike backed by a specific {@code strikeDefinitionId} (e.g. a combat-effect
     * {@link StrikeKind#COMBAT_ENDS} strike).
     *
     * @param player             striking Methuselah
     * @param kind               strike kind
     * @param strikeDefinitionId strike definition identifier
     * @return this harness
     */
    public CardTestHarness chooseStrikeDefinition(
            PlayerView player, StrikeKind kind, String strikeDefinitionId) {
        game.input().receive(extFor(player), ChooseStrike.builder()
                .gameId(game.id())
                .playerId(player.id())
                .kind(kind)
                .strikeDefinitionId(strikeDefinitionId)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Declares a maneuver using an explicit {@code sourceId} and {@code grantId}.
     *
     * @param player      Methuselah holding combat impulse
     * @param sourceId    combat effect or weapon entity UUID
     * @param grantId     maneuver grant identifier
     * @param targetRange desired combat range
     * @return this harness
     */
    public CardTestHarness maneuver(
            PlayerView player, UUID sourceId, String grantId, CombatRange targetRange) {
        passCombatImpulseTo(player);
        game.input().receive(extFor(player), DeclareManeuver.builder()
                .gameId(game.id())
                .playerId(player.id())
                .sourceId(sourceId)
                .grantId(grantId)
                .targetRange(targetRange)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Finds the active {@link CombatEffectView} matching {@code cardId} for {@code subject}
     * and declares a maneuver from it.
     *
     * @param player      Methuselah declaring the maneuver
     * @param subject     beneficiary combatant minion
     * @param cardId      KRCG card ID of the effect source
     * @param grantId     maneuver grant identifier
     * @param targetRange desired combat range
     * @return this harness
     */
    public CardTestHarness maneuverFromCard(
            PlayerView player, View subject, String cardId, String grantId, CombatRange targetRange) {
        UUID effectId = findCombatEffectByCard(subject, cardId).id();
        return maneuver(player, effectId, grantId, targetRange);
    }

    /**
     * Declares a press using an explicit {@code sourceId} and {@code grantId}.
     *
     * @param player    Methuselah declaring the press
     * @param sourceId  combat effect or weapon entity UUID
     * @param grantId   press grant identifier
     * @param direction {@link PressDirection#CONTINUE} or {@link PressDirection#END}
     * @return this harness
     */
    public CardTestHarness press(
            PlayerView player, UUID sourceId, String grantId, PressDirection direction) {
        passCombatImpulseTo(player);
        game.input().receive(extFor(player), DeclarePress.builder()
                .gameId(game.id())
                .playerId(player.id())
                .sourceId(sourceId)
                .grantId(grantId)
                .direction(direction)
                .build());
        game.handleAllEvents();
        return this;
    }

    /**
     * Finds the active {@link CombatEffectView} matching {@code cardId} for {@code subject}
     * and declares a press from it.
     *
     * @param player    Methuselah declaring the press
     * @param subject   beneficiary combatant minion
     * @param cardId    KRCG card ID of the effect source
     * @param grantId   press grant identifier
     * @param direction {@link PressDirection#CONTINUE} or {@link PressDirection#END}
     * @return this harness
     */
    public CardTestHarness pressFromCard(
            PlayerView player, View subject, String cardId, String grantId, PressDirection direction) {
        UUID effectId = findCombatEffectByCard(subject, cardId).id();
        return press(player, effectId, grantId, direction);
    }

    /**
     * Finds the active {@link CombatEffectView} matching {@code definitionId} and declares a press from it.
     *
     * @param player       Methuselah declaring the press
     * @param definitionId combat effect definition ID (e.g. {@code "102228:press"})
     * @param grantId      press grant identifier
     * @param direction    {@link PressDirection#CONTINUE} or {@link PressDirection#END}
     * @return this harness
     */
    public CardTestHarness pressFromEffect(
            PlayerView player, String definitionId, String grantId, PressDirection direction) {
        UUID effectId = currentCombat().attachedEffects().stream()
                .filter(e -> definitionId.equals(e.definition().id()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No combat effect with definitionId " + definitionId))
                .id();
        return press(player, effectId, grantId, direction);
    }

    /**
     * Finds an attached {@link CombatEffectView} on the current combat matching {@code definitionId}.
     *
     * @param definitionId combat effect definition ID
     * @return matching combat effect view
     */
    public CombatEffectView findCombatEffect(String definitionId) {
        return currentCombat().attachedEffects().stream()
                .filter(e -> definitionId.equals(e.definitionId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No combat effect with definitionId " + definitionId));
    }

    /**
     * Finds the first pending {@link DamagePacket} targeting {@code targetMinion}.
     *
     * @param targetMinion minion receiving pending damage
     * @return matching damage packet
     */
    public DamagePacket damagePacketFor(View targetMinion) {
        return currentCombat().pendingDamagePackets().stream()
                .filter(p -> targetMinion.id().equals(p.targetMinionId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No pending damage packet for minion " + targetMinion.id()));
    }

    /**
     * Finds an attached {@link CombatEffectView} on the current combat matching {@code subject} and {@code cardId}.
     *
     * @param subject beneficiary minion
     * @param cardId  KRCG card ID
     * @return matching combat effect view
     */
    public CombatEffectView findCombatEffectByCard(View subject, String cardId) {
        return currentCombat().attachedEffects().stream()
                .filter(e -> cardId.equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                        && e.subjectId().map(subject.id()::equals).orElse(false))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No combat effect for cardId=" + cardId + " subject=" + subject.id()));
    }

    /**
     * Resolves any currently open mandatory discard-down-to-hand-size
     * ({@link StandardGameActions#FRAGMENT_DISCARD}) prompts for {@code player},
     * avoiding discarding any card in {@code keep} when other hand cards exist.
     *
     * @param player Methuselah discarding down to hand size
     * @param keep   optional hand cards to preserve while discarding others
     * @return this harness
     */
    public CardTestHarness discardDownToHandSize(PlayerView player, CardView... keep) {
        java.util.Set<UUID> keepIds = new java.util.HashSet<>();
        if (keep != null) {
            for (CardView cv : keep) {
                if (cv != null) {
                    keepIds.add(cv.id());
                }
            }
        }
        int guard = 0;
        while (game.view().currentGameAction().isPresent()
                && StandardGameActions.FRAGMENT_DISCARD.equals(
                game.view().currentGameAction().orElseThrow().definition().id())
                && player.id().equals(game.view().currentGameAction().orElseThrow().controllerId())
                && guard++ < IMPULSE_GUARD) {
            CardView toDiscard = player.hand().stream()
                    .filter(c -> !keepIds.contains(c.id()))
                    .findFirst()
                    .orElseGet(() -> player.hand().getLast());
            provideArg(player, Attributes.TARGET_CARD, toDiscard);
        }
        return this;
    }

    /**
     * Passes remaining combat impulses through {@link CombatStep#END_OF_ROUND} and
     * {@link CombatStep#END_OF_COMBAT} until combat closes.
     *
     * @return this harness
     */
    public CardTestHarness finishCombat() {
        int guard = 0;
        while (game.view().currentCombat().isPresent() && guard++ < IMPULSE_GUARD) {
            passCombatStep();
        }
        return this;
    }

    // -------------------------------------------------------------------------
    // Synthetic cancel windows & events
    // -------------------------------------------------------------------------

    /**
     * Opens a synthetic {@link GameWindow#CANCEL_WINDOW} simulating {@code cardOwner} playing
     * {@code card} as {@code actionId} with {@code subject}, giving priority to {@code priorityPlayer}.
     *
     * @param cardOwner      Methuselah playing the card
     * @param subject        subject of the played game action
     * @param card           provider card view
     * @param actionId       game action definition ID being played
     * @param priorityPlayer Methuselah given initial cancel priority
     * @return UUID of the synthetic {@code GAME_ACTION} entity
     */
    public UUID openSyntheticCancelWindow(
            PlayerView cardOwner, View subject, View card, String actionId, PlayerView priorityPlayer) {
        Entity ga = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.GAME_ACTION_ID, actionId)
                .attribute(Attributes.OWNER, cardOwner.id())
                .attribute(Attributes.CONTROLLER, cardOwner.id())
                .attribute(Attributes.SUBJECT, subject.id())
                .attribute(Attributes.PROVIDER, card.id())
                .build();
        game.registerEntity(ga);
        game.view().set(Attributes.GAME_ACTION, ga.id());
        game.view().set(Attributes.PRIORITY_PLAYER, priorityPlayer.id());
        game.view().setWindow(GameWindow.CANCEL_WINDOW);
        game.reconcile();
        return ga.id();
    }

    /**
     * Pushes {@code event} onto the game queue and processes all resulting events.
     *
     * @param event event to enqueue
     * @return this harness
     */
    public CardTestHarness pushAndHandle(GameEvent event) {
        game.queue().push(Objects.requireNonNull(event, "GameEvent is null"));
        game.handleAllEvents();
        return this;
    }
}
