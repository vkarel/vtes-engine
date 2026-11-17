package net.vekn.vtes.views;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionArgument;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameActionArgumentEvent;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;

/**
 * View projection representing an active or nested game action being executed or gathered on the stack.
 * Manages action definition binding, sequential argument collection, cancel window opening, and lifecycle states.
 */
public class GameActionView extends View {
    private GameActionDefinition definition;

    /**
     * Constructs a new game action view for the specified game and entity ID.
     *
     * @param game the game instance
     * @param entityId the UUID of the game action entity
     */
    public GameActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new builder for constructing a {@link GameActionView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new builder for constructing a {@link GameActionView} bound to a game.
     *
     * @param game the game instance
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Returns the bound {@link GameActionDefinition} defining this action's type, arguments, and evaluator.
     *
     * @return the game action definition
     * @throws EntityException if the definition has not been set
     */
    public GameActionDefinition definition() {
        if (definition == null) {
            throw new EntityException(game().id(), id(), "GameActionDefinition is missing");
        }
        return definition;
    }

    /**
     * Returns the {@link GameActionType} of this action.
     *
     * @return the action type
     */
    public GameActionType actionType() {
        return definition().type();
    }

    /**
     * Binds a {@link GameActionDefinition} to this action, advancing its state machine.
     *
     * @param definition the action definition, must not be null
     * @throws EntityException if {@code definition} is null
     */
    public void setDefinition(GameActionDefinition definition) {
        if (definition == null) {
            throw new EntityException(game().id(), id(), "GameActionDefinition is missing");
        }
        this.definition = definition;
        set(Attributes.GAME_ACTION_ID, definition.id());
        if (state() == GameActionState.INITIALIZING) {
            setState(GameActionState.GATHERING_ARGUMENTS);
        }
        advanceStateMachine();
    }

    /**
     * Returns the current lifecycle state of this action.
     *
     * @return the action state
     */
    public GameActionState state() {
        return optionalEnum(Attributes.ACTION_STATE, GameActionState.class, GameActionState.INITIALIZING);
    }

    /**
     * Sets the lifecycle state of this action.
     *
     * @param state the new action state, must not be null
     * @throws NullPointerException if {@code state} is null
     */
    public void setState(GameActionState state) {
        Objects.requireNonNull(state, "GameActionState is null");
        set(Attributes.ACTION_STATE, state);
    }

    /**
     * Returns the zero-based index of the argument currently being gathered.
     *
     * @return argument index
     */
    public int currentArgumentIndex() {
        return optionalInteger(Attributes.CURRENT_ARGUMENT_INDEX, 0);
    }

    /**
     * Returns the {@link GameActionArgument} currently expected by this action, if gathering arguments.
     *
     * @return optional current argument definition
     */
    public Optional<GameActionArgument> currentArgument() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return Optional.empty();
        }
        GameActionDefinition def = definition();
        int idx = currentArgumentIndex();
        if (idx >= 0 && idx < def.arguments().size()) {
            return Optional.of(def.arguments().get(idx));
        }
        return Optional.empty();
    }

    /**
     * Returns the name of the argument currently expected by this action.
     *
     * @return optional current argument name
     */
    public Optional<String> currentArgumentName() {
        return currentArgument().map(GameActionArgument::name);
    }

    /**
     * Returns the unmodifiable list of argument definitions remaining to be gathered.
     *
     * @return list of remaining argument definitions
     */
    public List<GameActionArgument> remainingArguments() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return List.of();
        }
        GameActionDefinition def = definition();
        int idx = currentArgumentIndex();
        if (idx >= def.arguments().size()) {
            return List.of();
        }
        return Collections.unmodifiableList(def.arguments().subList(idx, def.arguments().size()));
    }

    /**
     * Returns the list of argument names remaining to be gathered.
     *
     * @return list of remaining argument names
     */
    public List<String> remainingArgumentNames() {
        return remainingArguments().stream().map(GameActionArgument::name).toList();
    }

    /**
     * Returns {@code true} if this action is ready for evaluation or has already resolved.
     *
     * @return {@code true} if ready or resolved; {@code false} otherwise
     */
    public boolean isReady() {
        return state() == GameActionState.READY || state() == GameActionState.RESOLVED;
    }

    /**
     * Alias for {@link #isReady()}.
     *
     * @return {@code true} if complete
     */
    public boolean isComplete() {
        return isReady();
    }

    /**
     * Validates whether the specified argument name and value are valid for the currently expected argument.
     *
     * @param argumentName the argument name
     * @param value the serialized argument value
     * @return {@code true} if valid and expected, {@code false} otherwise
     */
    public boolean isValidArgument(String argumentName, String value) {
        if (argumentName == null || value == null) {
            return false;
        }
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return false;
        }
        Optional<GameActionArgument> currentArgOpt = currentArgument();
        if (currentArgOpt.isEmpty()) {
            return false;
        }
        GameActionArgument currentArg = currentArgOpt.get();
        if (!currentArg.name().equals(argumentName)) {
            return false;
        }
        return currentArg.validate(this, value);
    }

    /**
     * Validates whether the specified argument name and value are valid for the currently expected argument.
     *
     * @param argumentName the argument name
     * @param value the serialized argument value
     * @return {@code true} if valid and expected, {@code false} otherwise
     */
    public boolean validateArgument(String argumentName, String value) {
        return isValidArgument(argumentName, value);
    }

    /**
     * Validates and sets an argument value on this action, advancing the state machine if valid.
     *
     * @param argumentName the expected argument name, must not be null
     * @param value the serialized value, must not be null
     * @return {@code true} if the argument value was valid and used, {@code false} otherwise
     * @throws NullPointerException if {@code argumentName} or {@code value} is null
     * @throws IllegalStateException if this action is not currently gathering arguments or no further arguments are expected
     * @throws IllegalArgumentException if {@code argumentName} does not match the currently expected argument
     */
    public boolean handleArgument(String argumentName, String value) {
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        Objects.requireNonNull(value, "Value is null");
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            throw new IllegalStateException("GameAction is not gathering arguments. Current state: " + state());
        }
        Optional<GameActionArgument> currentArgOpt = currentArgument();
        if (currentArgOpt.isEmpty()) {
            throw new IllegalStateException("No further arguments expected for this action.");
        }
        GameActionArgument currentArg = currentArgOpt.get();
        String expectedArg = currentArg.name();
        if (!expectedArg.equals(argumentName)) {
            throw new IllegalArgumentException(
                    "Expected argument '" + expectedArg + "' but received '" + argumentName + "'");
        }
        if (!currentArg.validate(this, value)) {
            return false;
        }
        set(argumentName, value);
        set(Attributes.CURRENT_ARGUMENT_INDEX, currentArgumentIndex() + 1);
        advanceStateMachine();
        return true;
    }

    /**
     * Evaluates the action state machine, transitioning to {@link GameActionState#READY} (or opening a cancel window)
     * when all arguments have been gathered.
     */
    public void advanceStateMachine() {
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            return;
        }
        if (currentArgumentIndex() >= definition().arguments().size()) {
            if (actionType() == GameActionType.USE) {
                setState(GameActionState.READY);
                game().queue().push(Events.gameActionFinalize(id()));
            } else {
                game().view().openCancelWindow(this);
            }
        } else {
            evaluateCurrentArgument();
        }
    }

    /**
     * Marks this action as cancelled.
     */
    public void cancel() {
        setState(GameActionState.CANCELLED);
    }

    /**
     * Cancels the parent action of this action in the nested action stack, if present.
     */
    public void cancelParent() {
        GameActionView p = parent();
        if (p != null) {
            p.cancel();
        }
    }

    /**
     * Evaluates the currently active argument against this action.
     */
    public void evaluateCurrentArgument() {
        currentArgument().ifPresent(arg -> arg.evaluate(this));
    }

    @Override
    public View owner() {
        return game().getView(ownerId());
    }

    @Override
    public View controller() {
        return game().getView(controllerId());
    }

    /**
     * Returns the target entity identifier if set on this action.
     *
     * @return optional target UUID
     */
    public Optional<UUID> targetId() {
        return optionalId(Attributes.TARGET);
    }

    /**
     * Resolves and returns the target view if set on this action.
     *
     * @return optional target view
     */
    public Optional<View> target() {
        return targetId().map(game()::getView);
    }

    /**
     * Returns the UUID of the subject entity performing or affected by this action.
     *
     * @return optional subject UUID
     */
    public Optional<UUID> subjectId() {
        return optionalId(Attributes.SUBJECT);
    }

    /**
     * Resolves and returns the subject view.
     *
     * @return optional subject view
     */
    public Optional<View> subject() {
        return subjectId().map(game()::getView);
    }

    /**
     * Sets the subject entity identifier.
     *
     * @param subjectId the subject UUID
     */
    public void setSubject(UUID subjectId) {
        set(Attributes.SUBJECT, subjectId);
    }

    /**
     * Resolves and returns the parent {@link GameActionView} in the nested action stack, or {@code null} if root.
     *
     * @return the parent action view, or null
     */
    public GameActionView parent() {
        return optionalId(Attributes.PARENT)
                .map(id -> game().getView(id, GameActionView.class))
                .orElse(null);
    }

    /**
     * Sets the parent action identifier in the nested action stack.
     *
     * @param parentActionId the parent action UUID
     */
    public void setParent(UUID parentActionId) {
        set(Attributes.PARENT, parentActionId);
    }

    @Override
    public void reconcile() {
        super.reconcile();
        String gameActionId = mandatoryString(Attributes.GAME_ACTION_ID);
        try {
            this.definition = game().gameActionDefinitions().byId(gameActionId);
        } catch (NoSuchElementException e) {
            throw new EntityException(game().id(), id(),
                    "GameActionDefinition '" + gameActionId + "' not found", e);
        }
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME_ACTION);
    }

    /**
     * Fluent builder for constructing and registering {@link GameActionView} instances.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID ownerId;
        private UUID controllerId;
        private UUID parentId;
        private GameActionDefinition definition;
        private String gameActionId;
        private final Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link GameActionView}.
         */
        public Builder() {
        }

        /**
         * Sets the target game instance.
         *
         * @param game the game, must not be null
         * @return this builder
         * @throws NullPointerException if {@code game} is null
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets the action entity UUID.
         *
         * @param id the action entity UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(UUID id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Sets the owner player UUID.
         *
         * @param ownerId the owner player UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code ownerId} is null
         */
        public Builder ownerId(UUID ownerId) {
            this.ownerId = Objects.requireNonNull(ownerId, "OwnerId is null");
            return this;
        }

        /**
         * Sets the controller player UUID.
         *
         * @param controllerId the controller player UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code controllerId} is null
         */
        public Builder controllerId(UUID controllerId) {
            this.controllerId = Objects.requireNonNull(controllerId, "ControllerId is null");
            return this;
        }

        /**
         * Sets the parent action UUID for nested actions.
         *
         * @param parentId the parent action UUID
         * @return this builder
         */
        public Builder parentId(UUID parentId) {
            this.parentId = parentId;
            return this;
        }

        /**
         * Sets the action definition.
         *
         * @param definition the action definition, must not be null
         * @return this builder
         * @throws NullPointerException if {@code definition} is null
         */
        public Builder definition(GameActionDefinition definition) {
            this.definition = Objects.requireNonNull(definition, "GameActionDefinition is null");
            this.gameActionId = definition.id();
            return this;
        }

        /**
         * Sets the action definition identifier string.
         *
         * @param gameActionId the action definition ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code gameActionId} is null
         */
        public Builder gameActionId(String gameActionId) {
            this.gameActionId = Objects.requireNonNull(gameActionId, "GameActionId is null");
            return this;
        }

        /**
         * Sets an attribute on the action entity.
         *
         * @param name attribute name, must not be null
         * @param value attribute value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code name} or {@code value} is null
         */
        public Builder attribute(String name, Object value) {
            Objects.requireNonNull(name, "Attribute name is null");
            Objects.requireNonNull(value, "Attribute value is null");
            this.attributes.put(name, value.toString());
            return this;
        }

        /**
         * Builds, registers, and initializes the {@link GameActionView}.
         *
         * @return the constructed game action view
         * @throws IllegalStateException if {@code game} is null
         * @throws EntityException if action definition cannot be found
         */
        public GameActionView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            UUID entityId = id != null ? id : UUID.randomUUID();
            GameActionDefinition resolvedDef = definition;
            if (resolvedDef == null) {
                if (gameActionId == null || gameActionId.isEmpty()) {
                    throw new EntityException(game.id(), entityId, "GameActionDefinition is missing");
                }
                try {
                    resolvedDef = game.gameActionDefinitions().byId(gameActionId);
                } catch (NoSuchElementException e) {
                    throw new EntityException(game.id(), entityId,
                            "GameActionDefinition '" + gameActionId + "' not found", e);
                }
            }

            UUID resolvedOwner = ownerId != null ? ownerId : (controllerId != null ? controllerId : game.id());
            UUID resolvedController = controllerId != null ? controllerId : resolvedOwner;

            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.GAME_ACTION)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, resolvedOwner)
                    .attribute(Attributes.CONTROLLER, resolvedController)
                    .attribute(Attributes.GAME_ACTION_ID, resolvedDef.id())
                    .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                    .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0");

            if (parentId != null) {
                entityBuilder.attribute(Attributes.PARENT, parentId.toString());
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            GameActionView view = game.getView(entityId, GameActionView.class);
            view.setDefinition(resolvedDef);
            return view;
        }
    }
}
