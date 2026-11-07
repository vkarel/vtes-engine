package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardEffect;
import net.vekn.vtes.effects.GameActionArgument;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.events.GameActionArgumentEvent;
import net.vekn.vtes.messages.ProvideGameActionArgument;

public class GameActionView extends View {
    private final List<CardEffect> effects = new ArrayList<>();
    private GameActionDefinition definition;

    public GameActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    public GameActionDefinition definition() {
        return definition;
    }

    public void setDefinition(GameActionDefinition definition) {
        this.definition = definition;
        if (definition != null) {
            setActionName(definition.id());
            if (state() == GameActionState.INITIALIZING) {
                setState(GameActionState.GATHERING_ARGUMENTS);
            }
            advanceStateMachine();
        }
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
        if (definition == null || state() != GameActionState.GATHERING_ARGUMENTS) {
            return Optional.empty();
        }
        int idx = currentArgumentIndex();
        if (idx >= 0 && idx < definition.arguments().size()) {
            return Optional.of(definition.arguments().get(idx));
        }
        return Optional.empty();
    }

    public Optional<String> currentArgumentName() {
        return currentArgument().map(GameActionArgument::name);
    }

    public List<GameActionArgument> remainingArguments() {
        if (definition == null || state() != GameActionState.GATHERING_ARGUMENTS) {
            return List.of();
        }
        int idx = currentArgumentIndex();
        if (idx >= definition.arguments().size()) {
            return List.of();
        }
        return Collections.unmodifiableList(definition.arguments().subList(idx, definition.arguments().size()));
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

    public void handleArgument(String argumentName, Object value) {
        Objects.requireNonNull(argumentName, "ArgumentName is null");
        if (state() != GameActionState.GATHERING_ARGUMENTS) {
            throw new IllegalStateException("GameAction is not gathering arguments. Current state: " + state());
        }
        Optional<GameActionArgument> currentArgOpt = currentArgument();
        if (currentArgOpt.isEmpty()) {
            throw new IllegalStateException("No further arguments expected for this action.");
        }
        String expectedArg = currentArgOpt.get().name();
        if (!expectedArg.equals(argumentName)) {
            throw new IllegalArgumentException("Expected argument '" + expectedArg + "' but received '" + argumentName + "'");
        }
        if (value == null) {
            throw new IllegalArgumentException("Argument value for '" + argumentName + "' cannot be null");
        }
        if (value instanceof UUID uuid) {
            set(argumentName, uuid);
        } else if (value instanceof View v) {
            set(argumentName, v.id());
        } else {
            set(argumentName, value.toString());
        }
        game().queue().push(new GameActionArgumentEvent(id(), argumentName, value, false));
        set(Attributes.CURRENT_ARGUMENT_INDEX, currentArgumentIndex() + 1);
        advanceStateMachine();
    }

    public void advanceStateMachine() {
        if (definition == null || state() != GameActionState.GATHERING_ARGUMENTS) {
            return;
        }
        if (currentArgumentIndex() >= definition.arguments().size()) {
            setState(GameActionState.READY);
        } else {
            evaluateCurrentArgument();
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

    public List<CardEffect> effects() {
        return Collections.unmodifiableList(effects);
    }

    public void addEffect(CardEffect effect) {
        if (effect != null) {
            effects.add(effect);
            evaluateEffects();
        }
    }

    public void addEffects(List<CardEffect> newEffects) {
        if (newEffects != null && !newEffects.isEmpty()) {
            effects.addAll(newEffects);
            evaluateEffects();
        }
    }

    public void evaluateEffects() {
        for (CardEffect effect : effects) {
            if (effect.isApplicable(game(), this)) {
                effect.evaluate(game(), this);
            }
        }
    }

    public void applyEffects() {
        for (CardEffect effect : effects) {
            if (effect.isApplicable(game(), this)) {
                effect.apply(game(), this);
            }
        }
        setState(GameActionState.RESOLVED);
    }

    public GameActionView parent() {
        return optionalId(Attributes.PARENT)
                .map(id -> game().getView(id, GameActionView.class))
                .orElse(null);
    }

    public void setParent(UUID parentActionId) {
        set(Attributes.PARENT, parentActionId);
        if (parentActionId != null) {
            game().queue().push(new GameActionArgumentEvent(id(), Attributes.PARENT, parentActionId, true));
        }
    }

    public Optional<UUID> actingMinionId() {
        return optionalId(Attributes.ACTING_MINION);
    }

    public MinionView actingMinion() {
        return actingMinionId()
                .map(id -> game().getView(id, MinionView.class))
                .orElse(null);
    }

    public void setActingMinion(UUID minionId) {
        set(Attributes.ACTING_MINION, minionId);
        if (minionId != null) {
            game().queue().push(new GameActionArgumentEvent(id(), Attributes.ACTING_MINION, minionId, true));
        }
    }

    public void setActingMinion(MinionView minion) {
        setActingMinion(minion != null ? minion.id() : null);
    }

    public Optional<UUID> targetPlayerId() {
        return optionalId(Attributes.TARGET_PLAYER);
    }

    public PlayerView targetPlayer() {
        return targetPlayerId()
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    public void setTargetPlayer(UUID playerId) {
        set(Attributes.TARGET_PLAYER, playerId);
    }

    public void setTargetPlayer(PlayerView player) {
        setTargetPlayer(player != null ? player.id() : null);
    }

    public Optional<UUID> targetMinionId() {
        return optionalId(Attributes.TARGET_MINION);
    }

    public MinionView targetMinion() {
        return targetMinionId()
                .map(id -> game().getView(id, MinionView.class))
                .orElse(null);
    }

    public void setTargetMinion(UUID minionId) {
        set(Attributes.TARGET_MINION, minionId);
    }

    public void setTargetMinion(MinionView minion) {
        setTargetMinion(minion != null ? minion.id() : null);
    }

    public String actionName() {
        return optionalString(Attributes.ACTION_NAME).orElse("");
    }

    public void setActionName(String name) {
        set(Attributes.ACTION_NAME, name);
    }

    public int stealth() {
        return optionalInteger(Attributes.STEALTH, 0);
    }

    public void setStealth(int value) {
        set(Attributes.STEALTH, value);
    }

    public void modifyStealth(int delta) {
        setStealth(stealth() + delta);
    }

    public void addStealth(int delta) {
        modifyStealth(delta);
    }

    public int intercept() {
        return optionalInteger(Attributes.INTERCEPT, 0);
    }

    public void setIntercept(int value) {
        set(Attributes.INTERCEPT, value);
    }

    public void modifyIntercept(int delta) {
        setIntercept(intercept() + delta);
    }

    public void addIntercept(int delta) {
        modifyIntercept(delta);
    }

    public int bleedAmount() {
        return optionalInteger(Attributes.BLEED_AMOUNT, 0);
    }

    public void setBleedAmount(int value) {
        set(Attributes.BLEED_AMOUNT, value);
    }

    public void modifyBleedAmount(int delta) {
        setBleedAmount(bleedAmount() + delta);
    }

    public void addBleedAmount(int delta) {
        modifyBleedAmount(delta);
    }

    public int bloodCost() {
        return optionalInteger(Attributes.BLOOD_COST, 0);
    }

    public void setBloodCost(int value) {
        set(Attributes.BLOOD_COST, value);
    }

    public int poolCost() {
        return optionalInteger(Attributes.POOL_COST, 0);
    }

    public void setPoolCost(int value) {
        set(Attributes.POOL_COST, value);
    }

    public int damageAmount() {
        return optionalInteger(Attributes.DAMAGE, 0);
    }

    public int damage() {
        return damageAmount();
    }

    public void setDamageAmount(int value) {
        set(Attributes.DAMAGE, value);
    }

    public void setDamage(int value) {
        setDamageAmount(value);
    }

    public void modifyDamageAmount(int delta) {
        setDamageAmount(damageAmount() + delta);
    }

    public void addDamage(int delta) {
        modifyDamageAmount(delta);
    }

    @Override
    public void recalculate() {
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME_ACTION);
    }
}
