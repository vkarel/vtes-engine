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
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;

public class GameActionView extends View {
    private GameActionDefinition definition;

    public GameActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    public GameActionDefinition definition() {
        if (definition == null) {
            throw new EntityException(game().id(), id(), "GameActionDefinition is missing");
        }
        return definition;
    }

    public GameActionType actionType() {
        return definition().type();
    }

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

    public GameActionState state() {
        return optionalEnum(Attributes.ACTION_STATE, GameActionState.class, GameActionState.INITIALIZING);
    }

    public void setState(GameActionState state) {
        Objects.requireNonNull(state, "GameActionState is null");
        set(Attributes.ACTION_STATE, state);
    }

    public int currentArgumentIndex() {
        return optionalInteger(Attributes.CURRENT_ARGUMENT_INDEX, 0);
    }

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

    public Optional<String> currentArgumentName() {
        return currentArgument().map(GameActionArgument::name);
    }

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

    public List<String> remainingArgumentNames() {
        return remainingArguments().stream().map(GameActionArgument::name).toList();
    }

    public boolean isReady() {
        return state() == GameActionState.READY || state() == GameActionState.RESOLVED;
    }

    public boolean isComplete() {
        return isReady();
    }

    public void handleArgument(ProvideGameActionArgument message) {
        Objects.requireNonNull(message, "Message is null");
        handleArgument(message.argumentName(), message.value());
    }

    public void handleArgument(String argumentName, String value) {
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        Objects.requireNonNull(value, "Value is null");
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            throw new IllegalStateException("GameAction is not gathering arguments. Current state: " + state());
        }
        Optional<GameActionArgument> currentArgOpt = currentArgument();
        if (currentArgOpt.isEmpty()) {
            throw new IllegalStateException("No further arguments expected for this action.");
        }
        String expectedArg = currentArgOpt.get().name();
        if (!expectedArg.equals(argumentName)) {
            throw new IllegalArgumentException(
                    "Expected argument '" + expectedArg + "' but received '" + argumentName + "'");
        }
        set(argumentName, value);
        set(Attributes.CURRENT_ARGUMENT_INDEX, currentArgumentIndex() + 1);
        advanceStateMachine();
    }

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

    public void cancel() {
        setState(GameActionState.CANCELLED);
    }

    public void cancelParent() {
        GameActionView p = parent();
        if (p != null) {
            p.cancel();
        }
    }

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

    public GameActionView parent() {
        return optionalId(Attributes.PARENT)
                .map(id -> game().getView(id, GameActionView.class))
                .orElse(null);
    }

    public void setParent(UUID parentActionId) {
        set(Attributes.PARENT, parentActionId);
        if (parentActionId != null) {
            game().queue().push(new GameActionArgumentEvent(id(), Attributes.PARENT, parentActionId.toString()));
        }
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

    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID ownerId;
        private UUID controllerId;
        private UUID parentId;
        private GameActionDefinition definition;
        private String gameActionId;
        private final Map<String, String> attributes = new HashMap<>();

        public Builder() {
        }

        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        public Builder id(UUID id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        public Builder ownerId(UUID ownerId) {
            this.ownerId = Objects.requireNonNull(ownerId, "OwnerId is null");
            return this;
        }

        public Builder controllerId(UUID controllerId) {
            this.controllerId = Objects.requireNonNull(controllerId, "ControllerId is null");
            return this;
        }

        public Builder parentId(UUID parentId) {
            this.parentId = parentId;
            return this;
        }

        public Builder definition(GameActionDefinition definition) {
            this.definition = Objects.requireNonNull(definition, "GameActionDefinition is null");
            this.gameActionId = definition.id();
            return this;
        }

        public Builder gameActionId(String gameActionId) {
            this.gameActionId = Objects.requireNonNull(gameActionId, "GameActionId is null");
            return this;
        }

        public Builder attribute(String name, Object value) {
            Objects.requireNonNull(name, "Attribute name is null");
            Objects.requireNonNull(value, "Attribute value is null");
            this.attributes.put(name, value.toString());
            return this;
        }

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
