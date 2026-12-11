package net.vekn.vtes.views;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;

/**
 * View projection representing an applied combat card effect or action-to-combat carryover
 * attached to an active {@link CombatView}. Enforces mandatory structural invariants and
 * re-binds its static {@link CombatEffectDefinition} inside {@link #reconcile()}.
 */
public class CombatEffectView extends View {
    private CombatEffectDefinition definition;

    /**
     * Constructs a new combat effect view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the combat effect entity
     */
    public CombatEffectView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new fluent builder for constructing a {@link CombatEffectView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent builder for constructing a {@link CombatEffectView} bound to {@code game}.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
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
     * Returns the mandatory host {@link CombatView} UUID.
     *
     * @return the host combat UUID
     */
    public UUID combatId() {
        return mandatoryId(Attributes.ATTACHED_TO);
    }

    /**
     * Resolves and returns the mandatory host {@link CombatView}.
     *
     * @return the host combat view
     */
    public CombatView combat() {
        return game().getView(combatId(), CombatView.class);
    }

    /**
     * Returns the mandatory static {@link CombatEffectDefinition} identifier.
     *
     * @return the combat effect definition identifier
     */
    public String definitionId() {
        return mandatoryString(Attributes.COMBAT_EFFECT_DEFINITION_ID);
    }

    /**
     * Returns the resolved static {@link CombatEffectDefinition} bound during {@link #reconcile()}.
     *
     * @return the static combat effect definition
     */
    public CombatEffectDefinition definition() {
        if (definition == null) {
            definition = resolveDefinition();
        }
        return definition;
    }

    /**
     * Returns the mandatory persistence lifetime of this combat effect.
     *
     * @return combat effect duration
     */
    public CombatEffectDuration duration() {
        return mandatoryEnum(Attributes.COMBAT_DURATION, CombatEffectDuration.class);
    }

    /**
     * Returns the zero-based deterministic attachment order index of this effect.
     *
     * @return effect attachment order index
     */
    public int index() {
        return optionalInteger(Attributes.INDEX, 0);
    }

    /**
     * Returns remaining activations ({@code -1} indicates unlimited uses during {@link #duration()}).
     *
     * @return remaining activation count or {@code -1}
     */
    public int usesRemaining() {
        return optionalInteger(Attributes.USES_REMAINING, -1);
    }

    /**
     * Returns {@code true} if this effect still has unlimited ({@code < 0}) or positive remaining uses.
     *
     * @return {@code true} if usable
     */
    public boolean hasRemainingUses() {
        int remaining = usesRemaining();
        return remaining < 0 || remaining > 0;
    }

    /**
     * Consumes one activation when {@link #usesRemaining()} is finite. When
     * {@link #duration()} is {@link CombatEffectDuration#UNTIL_USED} and remaining uses reach
     * {@code 0}, this effect removes itself from the game immediately.
     *
     * @return {@code true} if the effect entity was removed upon exhaustion, {@code false} if still active
     * @throws EngineInvalidArgumentException if finite uses are already {@code 0}
     */
    public boolean consumeUse() {
        int current = usesRemaining();
        if (current < 0) {
            return false;
        }
        if (current == 0) {
            throw TraceContext.of(this, "consumeUse")
                    .argument("id", id())
                    .invalidArgument("Combat effect '${id}' has no remaining uses")
                    .build();
        }
        int next = current - 1;
        set(Attributes.USES_REMAINING, next);
        if (next == 0 && duration() == CombatEffectDuration.UNTIL_USED) {
            game().removeEntity(id());
            return true;
        }
        return false;
    }

    /**
     * Returns the optional UUID of the combatant minion associated with this effect.
     *
     * @return optional subject minion UUID
     */
    public Optional<UUID> subjectId() {
        return optionalId(Attributes.SUBJECT);
    }

    /**
     * Resolves and returns the optional subject {@link View} if present.
     *
     * @return optional subject view
     */
    public Optional<View> subject() {
        return subjectId().flatMap(id -> game().views().filter(v -> id.equals(v.id())).findFirst());
    }

    /**
     * Returns the optional UUID of the backing physical card entity.
     *
     * @return optional source card UUID
     */
    public Optional<UUID> sourceCardId() {
        return optionalId(Attributes.SOURCE_CARD);
    }

    /**
     * Returns the optional static card definition identifier.
     *
     * @return optional static card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns the optional play-mode level marker ({@code "inferior"} or {@code "superior"}).
     *
     * @return optional effect level
     */
    public Optional<String> effectLevel() {
        return optionalString(Attributes.EFFECT_LEVEL);
    }

    /**
     * Returns the optional target minion UUID captured when playing this effect.
     *
     * @return optional target minion UUID
     */
    public Optional<UUID> targetMinionId() {
        return optionalId(Attributes.TARGET_MINION);
    }

    /**
     * Returns the optional numeric amount parameter captured when playing this effect.
     *
     * @return optional numeric amount
     */
    public Optional<Integer> amount() {
        return optionalInteger(Attributes.AMOUNT);
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.definition = resolveDefinition();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.COMBAT_EFFECT);
    }

    private CombatEffectDefinition resolveDefinition() {
        String defId = mandatoryString(Attributes.COMBAT_EFFECT_DEFINITION_ID);
        TraceContext context = TraceContext.of(this, "resolveDefinition")
                .argument("combatEffectDefinitionId", defId);
        if (defId.isBlank()) {
            throw context.noSuchElement("CombatEffectDefinitionId attribute is blank").build();
        }
        try {
            return game().combatEffectDefinitions().byId(defId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("CombatEffectDefinition '${combatEffectDefinitionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Fluent builder for constructing, registering, and binding a {@link CombatEffectView}.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private UUID combatId;
        private String definitionId;
        private CombatEffectDuration duration;
        private int index;
        private Integer usesRemaining;
        private UUID subjectId;
        private UUID sourceCardId;
        private String cardId;
        private String effectLevel;
        private UUID targetMinionId;
        private Integer amount;

        private Builder() {
        }

        /**
         * Sets the owning {@link Game} instance.
         *
         * @param game the game instance, must not be null
         * @return this builder
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets a deterministic entity UUID (generated randomly if omitted).
         *
         * @param id entity UUID, may be null
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the mandatory host {@link CombatView} UUID.
         *
         * @param combatId host combat UUID, must not be null
         * @return this builder
         */
        public Builder combatId(UUID combatId) {
            this.combatId = combatId;
            return this;
        }

        /**
         * Sets the mandatory static {@link CombatEffectDefinition} identifier.
         *
         * @param definitionId definition identifier, must not be blank
         * @return this builder
         */
        public Builder definitionId(String definitionId) {
            this.definitionId = definitionId;
            return this;
        }

        /**
         * Sets the mandatory duration lifetime.
         *
         * @param duration effect duration, must not be null
         * @return this builder
         */
        public Builder duration(CombatEffectDuration duration) {
            this.duration = duration;
            return this;
        }

        /**
         * Sets the deterministic ordering index.
         *
         * @param index non-negative index
         * @return this builder
         */
        public Builder index(int index) {
            this.index = index;
            return this;
        }

        /**
         * Sets remaining activation count ({@code -1} for unlimited).
         *
         * @param usesRemaining activation count or {@code -1}
         * @return this builder
         */
        public Builder usesRemaining(int usesRemaining) {
            this.usesRemaining = usesRemaining;
            return this;
        }

        /**
         * Sets the optional subject minion UUID.
         *
         * @param subjectId subject minion UUID, may be null
         * @return this builder
         */
        public Builder subjectId(UUID subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        /**
         * Sets the optional physical backing card UUID.
         *
         * @param sourceCardId source card UUID, may be null
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the optional static card ID.
         *
         * @param cardId card definition ID, may be null
         * @return this builder
         */
        public Builder cardId(String cardId) {
            this.cardId = cardId;
            return this;
        }

        /**
         * Sets the optional play-mode level ({@code "inferior"} / {@code "superior"}).
         *
         * @param effectLevel level marker, may be null
         * @return this builder
         */
        public Builder effectLevel(String effectLevel) {
            this.effectLevel = effectLevel;
            return this;
        }

        /**
         * Sets the optional target minion UUID.
         *
         * @param targetMinionId target minion UUID, may be null
         * @return this builder
         */
        public Builder targetMinionId(UUID targetMinionId) {
            this.targetMinionId = targetMinionId;
            return this;
        }

        /**
         * Sets the optional numeric amount parameter.
         *
         * @param amount amount integer, may be null
         * @return this builder
         */
        public Builder amount(Integer amount) {
            this.amount = amount;
            return this;
        }

        /**
         * Builds, registers, and reconciles the {@link CombatEffectView}.
         *
         * @return newly created and registered {@link CombatEffectView}
         * @throws EngineInvalidArgumentException if mandatory invariants are missing
         */
        public CombatEffectView build() {
            TraceContext context = TraceContext.of(game, "CombatEffectView.Builder.build")
                    .requireNonNull(game, "Game is null")
                    .requireNonNull(combatId, "combatId is null")
                    .requireNonNull(definitionId, "definitionId is null")
                    .requireNonNull(duration, "duration is null")
                    .enter();
            context.require(() -> !definitionId.isBlank(), "definitionId must not be blank");

            UUID effectId = id != null ? id : UUID.randomUUID();
            int initialUses = usesRemaining != null ? usesRemaining : -1;

            Entity.Builder entityBuilder = Entity.builder()
                    .id(effectId)
                    .type(EntityType.COMBAT_EFFECT)
                    .attribute(Attributes.OWNER, game.id())
                    .attribute(Attributes.CONTROLLER, game.id())
                    .attribute(Attributes.ATTACHED_TO, combatId)
                    .attribute(Attributes.COMBAT_EFFECT_DEFINITION_ID, definitionId.trim())
                    .attribute(Attributes.COMBAT_DURATION, duration.name())
                    .attribute(Attributes.INDEX, index)
                    .attribute(Attributes.USES_REMAINING, initialUses);

            if (subjectId != null) {
                entityBuilder.attribute(Attributes.SUBJECT, subjectId);
            }
            if (sourceCardId != null) {
                entityBuilder.attribute(Attributes.SOURCE_CARD, sourceCardId);
            }
            if (cardId != null && !cardId.isBlank()) {
                entityBuilder.attribute(Attributes.CARD_ID, cardId.trim());
            }
            if (effectLevel != null && !effectLevel.isBlank()) {
                entityBuilder.attribute(Attributes.EFFECT_LEVEL, effectLevel.trim());
            }
            if (targetMinionId != null) {
                entityBuilder.attribute(Attributes.TARGET_MINION, targetMinionId);
            }
            if (amount != null) {
                entityBuilder.attribute(Attributes.AMOUNT, amount);
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);
            CombatEffectView view = game.getView(effectId, CombatEffectView.class);
            context.leave();
            return view;
        }
    }
}
