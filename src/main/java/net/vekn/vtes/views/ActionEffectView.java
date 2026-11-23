package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;

/**
 * View projection representing an applied action modifier or reaction effect attached to an
 * active {@link ActionView}. Stores serialized card/definition references and gathered arguments
 * without any region attribute, re-binding its static {@link GameActionDefinition} in
 * {@link #reconcile()}.
 */
public class ActionEffectView extends View {
    private GameActionDefinition definition;

    /**
     * Constructs a new action effect view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the action effect entity
     */
    public ActionEffectView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new builder for constructing an {@link ActionEffectView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new builder for constructing an {@link ActionEffectView} bound to a game.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Returns the bound {@link GameActionDefinition} backing this applied effect, resolving and
     * caching it lazily if needed without mutating underlying entity attributes.
     *
     * @return the resolved game action definition
     * @throws EngineNoSuchElementException if {@link Attributes#GAME_ACTION_ID} is absent, blank,
     *                                      or cannot be found in the game's definitions repository
     */
    public GameActionDefinition definition() {
        if (this.definition == null) {
            this.definition = resolveDefinition();
        }
        return this.definition;
    }

    /**
     * Returns the mandatory {@link GameActionDefinition} identifier backing this effect.
     *
     * @return the game action definition ID
     * @throws EngineNoSuchElementException if {@link Attributes#GAME_ACTION_ID} is absent
     */
    public String gameActionId() {
        return mandatoryString(Attributes.GAME_ACTION_ID);
    }

    /**
     * Returns the optional static card identifier associated with this effect.
     *
     * @return optional static card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns the classification of this effect ({@link GameActionType#MODIFIER} or
     * {@link GameActionType#REACTION}).
     *
     * @return the effect kind, defaulting to {@link GameActionType#MODIFIER}
     */
    public GameActionType effectKind() {
        return optionalEnum(Attributes.EFFECT_KIND, GameActionType.class, GameActionType.MODIFIER);
    }

    /**
     * Returns the optional UUID of the acting or reacting minion entity that played this effect.
     *
     * @return optional subject minion UUID
     */
    public Optional<UUID> subjectId() {
        return optionalId(Attributes.SUBJECT);
    }

    /**
     * Resolves and returns the acting or reacting subject view that played this effect.
     *
     * @return optional subject view
     */
    public Optional<View> subject() {
        return subjectId().map(game()::getView);
    }

    /**
     * Returns the optional UUID of the Methuselah player who played this effect.
     *
     * @return optional effect player UUID
     */
    public Optional<UUID> effectPlayerId() {
        return optionalId(Attributes.EFFECT_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} of the Methuselah who played this effect.
     *
     * @return optional effect player view
     */
    public Optional<PlayerView> effectPlayer() {
        return effectPlayerId().map(id -> game().getView(id, PlayerView.class));
    }

    /**
     * Returns the action's block attempt number to which this effect is scoped.
     *
     * @return zero-based block attempt number, defaulting to {@code 0}
     */
    public int blockAttempt() {
        return optionalInteger(Attributes.BLOCK_ATTEMPT, 0);
    }

    /**
     * Returns the monotonic play-order sequence index of this effect on its host action.
     *
     * @return deterministic play-order index, defaulting to {@code 0}
     */
    public int index() {
        return optionalInteger(Attributes.INDEX, 0);
    }

    /**
     * Returns {@code true} if this attached effect counts against the action's {@code (limited)}
     * bleed modifier limit.
     *
     * @return {@code true} if this effect is a limited bleed modifier
     */
    public boolean isLimitedBleed() {
        if (optionalBoolean(Attributes.LIMITED_BLEED, false)) {
            return true;
        }
        return optionalString(Attributes.GAME_ACTION_ID)
                .filter(id -> !id.isBlank())
                .map(id -> definition().isLimitedBleed())
                .orElse(false);
    }

    /**
     * Resolves and returns the host {@link ActionView} to which this effect is attached.
     *
     * @return optional host action view
     */
    public Optional<ActionView> action() {
        return attachedTo()
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns attribute effects contributed by this applied action effect view to a host view.
     * Resolves direct effects on this view together with {@link GameActionDefinition#actionAttributeEffects()},
     * filtering by play-mode {@link Attributes#EFFECT_LEVEL}, requiring an active blocking minion for
     * {@link GameActionType#MODIFIER} {@link Attributes#INTERCEPT} effects, and scoping
     * {@link GameActionType#REACTION} {@link Attributes#INTERCEPT} effects to matching
     * {@link Attributes#BLOCK_ATTEMPT} and {@link Attributes#BLOCKING_MINION} on {@link ActionView}.
     * Permanent in-play card attribute effects are intentionally excluded.
     *
     * @param host the host view receiving effects
     * @return unmodifiable list of active attribute effects for {@code host}
     */
    @Override
    public List<AttributeEffect> providedAttributeEffects(View host) {
        List<AttributeEffect> candidates = new ArrayList<>(attributeEffects());
        if (optionalString(Attributes.GAME_ACTION_ID).isPresent()) {
            candidates.addAll(definition().actionAttributeEffects());
        }
        List<AttributeEffect> active = new ArrayList<>();
        for (AttributeEffect effect : candidates) {
            if (!effect.matchesEffectLevel(this)) {
                continue;
            }
            if (Attributes.INTERCEPT.equals(effect.attribute()) && host instanceof ActionView action) {
                Optional<UUID> blockingMinionId = action.optionalId(Attributes.BLOCKING_MINION);
                if (blockingMinionId.isEmpty()) {
                    continue;
                }
                if (effectKind() != GameActionType.MODIFIER) {
                    int currentAttempt = action.optionalInteger(Attributes.BLOCK_ATTEMPT, 0);
                    if (currentAttempt <= 0 || blockAttempt() != currentAttempt) {
                        continue;
                    }
                    Optional<UUID> subject = subjectId();
                    if (subject.isPresent() && !subject.equals(blockingMinionId)) {
                        continue;
                    }
                }
            }
            active.add(effect);
        }
        return Collections.unmodifiableList(active);
    }

    @Override
    public void reconcile() {
        super.reconcile();
        if (optionalString(Attributes.GAME_ACTION_ID).isPresent()) {
            this.definition = resolveDefinition();
        } else {
            this.definition = null;
        }
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.ACTION_EFFECT);
    }

    private GameActionDefinition resolveDefinition() {
        TraceContext context = TraceContext.of(this, "resolveDefinition");
        String actionDefId = optionalString(Attributes.GAME_ACTION_ID)
                .filter(id -> !id.isBlank())
                .orElseThrow(() -> context.noSuchElement("GameActionId attribute is missing").build());
        context.argument("gameActionId", actionDefId);
        try {
            return game().gameActionDefinitions().byId(actionDefId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("GameActionDefinition '${gameActionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Fluent builder for constructing, registering, and attaching {@link ActionEffectView}
     * instances to an active {@link ActionView}.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID actionId;
        private String gameActionId;
        private String cardId;
        private GameActionType effectKind = GameActionType.MODIFIER;
        private UUID subjectId;
        private UUID effectPlayerId;
        private String effectLevel;
        private int blockAttempt;
        private int index;
        private boolean limitedBleed;
        private final Map<String, String> attributes = new HashMap<>();

        /**
         * Constructs a new builder for {@link ActionEffectView}.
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
         * Sets the explicit UUID of the action effect entity.
         *
         * @param id the entity UUID
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the UUID of the host {@link ActionView} to attach this effect to.
         *
         * @param actionId the host action entity UUID
         * @return this builder
         */
        public Builder actionId(UUID actionId) {
            this.actionId = actionId;
            return this;
        }

        /**
         * Sets the {@link GameActionDefinition} identifier string for this effect.
         *
         * @param gameActionId the game action definition ID
         * @return this builder
         */
        public Builder gameActionId(String gameActionId) {
            this.gameActionId = gameActionId;
            return this;
        }

        /**
         * Sets the optional static card identifier associated with this effect.
         *
         * @param cardId the static card ID, or {@code null}
         * @return this builder
         */
        public Builder cardId(String cardId) {
            this.cardId = cardId;
            return this;
        }

        /**
         * Sets the effect classification ({@link GameActionType#MODIFIER} or
         * {@link GameActionType#REACTION}).
         *
         * @param effectKind the effect kind, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effectKind} is null
         */
        public Builder effectKind(GameActionType effectKind) {
            this.effectKind = Objects.requireNonNull(effectKind, "EffectKind is null");
            return this;
        }

        /**
         * Sets the UUID of the acting or reacting minion playing this effect.
         *
         * @param subjectId the subject minion UUID, or {@code null}
         * @return this builder
         */
        public Builder subjectId(UUID subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        /**
         * Sets the UUID of the player who played this effect.
         *
         * @param effectPlayerId the player UUID, or {@code null}
         * @return this builder
         */
        public Builder effectPlayerId(UUID effectPlayerId) {
            this.effectPlayerId = effectPlayerId;
            return this;
        }

        /**
         * Sets the play-mode effect level marker (e.g., {@link Attributes#EFFECT_LEVEL_INFERIOR}
         * or {@link Attributes#EFFECT_LEVEL_SUPERIOR}).
         *
         * @param effectLevel the effect level marker, or {@code null}
         * @return this builder
         */
        public Builder effectLevel(String effectLevel) {
            this.effectLevel = effectLevel;
            return this;
        }

        /**
         * Sets the action block attempt number to which this effect is scoped.
         *
         * @param blockAttempt the block attempt number
         * @return this builder
         */
        public Builder blockAttempt(int blockAttempt) {
            this.blockAttempt = blockAttempt;
            return this;
        }

        /**
         * Sets the monotonic play-order index of this effect on its host action.
         *
         * @param index the sequence index
         * @return this builder
         */
        public Builder index(int index) {
            this.index = index;
            return this;
        }

        /**
         * Configures whether this effect counts toward the host action's {@code (limited)}
         * bleed modifier limit.
         *
         * @param limitedBleed {@code true} if subject to the limited bleed restriction
         * @return this builder
         */
        public Builder limitedBleed(boolean limitedBleed) {
            this.limitedBleed = limitedBleed;
            return this;
        }

        /**
         * Adds a serialized attribute (such as a gathered modifier/reaction argument) to store on
         * the constructed effect entity.
         *
         * @param name  the attribute name, must not be null
         * @param value the attribute value, must not be null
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
         * Builds, registers, attaches, and reconciles the {@link ActionEffectView}.
         *
         * @return the constructed and attached action effect view
         * @throws IllegalStateException          if {@code game} is null
         * @throws EngineInvalidArgumentException if {@code actionId} is null or does not resolve to
         *                                        an {@link ActionView}
         * @throws EngineNoSuchElementException   if {@code actionId} or {@code gameActionId} cannot
         *                                        be resolved
         */
        public ActionEffectView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            TraceContext context = TraceContext.of(game, "ActionEffectView.Builder.build")
                    .argument("actionId", actionId)
                    .argument("gameActionId", gameActionId)
                    .requireNonNull(actionId, "ActionId is null");
            if (gameActionId == null || gameActionId.isBlank()) {
                throw context.noSuchElement("GameActionDefinition is missing").build();
            }
            try {
                game.gameActionDefinitions().byId(gameActionId);
            } catch (NoSuchElementException e) {
                throw context.noSuchElement("GameActionDefinition '${gameActionId}' not found")
                        .cause(e)
                        .build();
            }

            ActionView hostAction = game.getView(actionId, ActionView.class);
            UUID entityId = id != null ? id : UUID.randomUUID();

            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.ACTION_EFFECT)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, game.id())
                    .attribute(Attributes.CONTROLLER, game.id())
                    .attribute(Attributes.GAME_ACTION_ID, gameActionId)
                    .attribute(Attributes.EFFECT_KIND, effectKind)
                    .attribute(Attributes.BLOCK_ATTEMPT, blockAttempt)
                    .attribute(Attributes.INDEX, index);

            if (cardId != null) {
                entityBuilder.attribute(Attributes.CARD_ID, cardId);
            }
            if (subjectId != null) {
                entityBuilder.attribute(Attributes.SUBJECT, subjectId);
            }
            if (effectPlayerId != null) {
                entityBuilder.attribute(Attributes.EFFECT_PLAYER, effectPlayerId);
            }
            if (effectLevel != null) {
                entityBuilder.attribute(Attributes.EFFECT_LEVEL, effectLevel);
            }
            if (limitedBleed) {
                entityBuilder.attribute(Attributes.LIMITED_BLEED, true);
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            ActionEffectView view = game.getView(entityId, ActionEffectView.class);
            hostAction.attachView(view);
            view.reconcile();
            return view;
        }
    }
}
