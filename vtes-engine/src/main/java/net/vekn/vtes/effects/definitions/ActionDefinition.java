package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.*;

/**
 * Static definition describing the ongoing minion-action lifecycle characteristics and resolution
 * behavior of a declared minion action ({@link ActionView}).
 * <p>
 * Completely decoupled from {@link GameActionDefinition}, which governs only play/invocation and
 * argument gathering prior to action commit.
 */
public interface ActionDefinition {

    /**
     * Returns the unique identifier of this action definition.
     *
     * @return the action definition identifier
     */
    String id();

    /**
     * Returns the semantic {@link ActionKind} of this minion action.
     * Defaults to {@link ActionKind#OTHER}.
     *
     * @return the action kind
     */
    default ActionKind actionKind() {
        return ActionKind.OTHER;
    }

    /**
     * Returns the innate base stealth granted by this action when declared (e.g., {@code 1} for Hunt).
     *
     * @return base stealth amount, defaulting to {@code 0}
     */
    default int baseStealth() {
        return 0;
    }

    /**
     * Computes the dynamic base stealth for a specific {@link ActionView} instance.
     * Defaults to {@link #baseStealth()}.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return base stealth for {@code action}
     */
    default int baseStealth(Game game, ActionView action) {
        return baseStealth();
    }

    /**
     * Returns the innate base bleed bonus granted by this action when declared
     * (e.g., {@code 1} for Computer Hacking or {@code 2} for Govern the Unaligned).
     *
     * @return base bleed bonus, defaulting to {@code 0}
     */
    default int baseBleed() {
        return 0;
    }

    /**
     * Computes the dynamic innate bleed bonus for a specific {@link ActionView} instance.
     * Defaults to {@link #baseBleed()}.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return base bleed bonus for {@code action}
     */
    default int baseBleed(Game game, ActionView action) {
        return baseBleed();
    }

    /**
     * Returns {@code true} if committing this action locks the acting minion.
     * Defaults to {@code true}.
     *
     * @return {@code true} if the acting minion is locked on declaration
     */
    default boolean locksActingMinion() {
        return true;
    }

    /**
     * Returns {@code true} if this action puts a vampire into play (e.g., Liberation of London or
     * Govern the Unaligned at superior), used by stealth modifiers such as João Bilé.
     *
     * @return {@code true} if the action puts a vampire into play
     */
    default boolean putsVampireInPlay() {
        return false;
    }

    /**
     * Returns {@code true} if this action is an action to steal (take control of) a minion,
     * used by {@code Sound of a Breaking Oath} ({@code 101837}).
     *
     * @return {@code true} if the action steals a minion
     */
    default boolean stealsMinion() {
        return false;
    }

    /**
     * Returns {@code true} if this action adds/moves blood onto an uncontrolled vampire and is
     * therefore affected by {@code Blood Cult Awareness Network} ({@code 100198}, per
     * {@code [ANK 20240118-2]} / {@code [LSJ 20060414]}) without implying Sterile prohibition.
     *
     * @return {@code true} if affected by Blood Cult Awareness Network
     */
    default boolean affectsUncontrolledVampire() {
        return putsVampireInPlay();
    }

    /**
     * Returns {@code true} if this action is an action to burn a location (e.g., {@code Arson},
     * {@code Powerbase: Munich}'s burn action), used by location-burn cost modifiers such as
     * {@code Hiram "Hide" DeVries}.
     *
     * @return {@code true} if this action burns a location
     */
    default boolean burnsLocation() {
        return false;
    }

    /**
     * Returns the optional clan explicitly required to perform this action (e.g., provided actions
     * like {@code Kemintiri}'s Ventrue enter-combat action per {@code [LSJ 20080604]}).
     *
     * @return optional required clan name
     */
    default Optional<String> requiredClan() {
        return Optional.empty();
    }

    /**
     * Returns all clans explicitly accepted by a multi-clan action requirement (e.g.,
     * {@code Tremere} or {@code Tremere antitribu} on {@code Veneficorum Artum Sanguis} per
     * {@code [LSJ 20080604]}). Defaults to a singleton set of {@link #requiredClan()} if present.
     *
     * @return unmodifiable set of required clan names
     */
    default Set<String> requiredClans() {
        return requiredClan().map(Set::of).orElse(Set.of());
    }

    /**
     * Returns the optional sect explicitly required to perform this action (e.g., provided actions
     * like {@code Kai Simmons}'s Sabbat steal referendum per {@code [LSJ 20080604]}).
     *
     * @return optional required sect
     */
    default Optional<Sect> requiredSect() {
        return Optional.empty();
    }

    /**
     * Returns all sects explicitly accepted by a multi-sect action requirement (e.g.,
     * Independent or Anarch Banu Haqim on {@code Haqim's Law: Judgment} per {@code [LSJ 20080604]}).
     * Defaults to a singleton set of {@link #requiredSect()} if present.
     *
     * @return unmodifiable set of required sects
     */
    default Set<Sect> requiredSects() {
        return requiredSect().map(Set::of).orElse(Set.of());
    }

    /**
     * Returns {@code true} if this action explicitly requires a titled vampire (per {@code [LSJ 20080604]}).
     *
     * @return {@code true} when a title is required
     */
    default boolean requiresTitled() {
        return false;
    }

    /**
     * Returns {@code true} if this action definition implements meaningful rules behavior
     * (has a resolver, combat carryovers, or a built-in semantic action kind such as
     * {@code BLEED}, {@code HUNT}, {@code RESCUE}, {@code DIABLERIE}, or {@code ENTER_COMBAT})
     * rather than being a bare usability/requirement stub.
     *
     * @return {@code true} when meaningful runtime behavior is configured
     */
    default boolean hasMeaningfulBehavior() {
        ActionKind kind = actionKind();
        return hasResolver()
                || !combatCarryovers().isEmpty()
                || kind == ActionKind.BLEED
                || kind == ActionKind.HUNT
                || kind == ActionKind.RESCUE
                || kind == ActionKind.DIABLERIE
                || kind == ActionKind.ENTER_COMBAT;
    }

    /**
     * Determines whether an instance of this minion action is directed at another Methuselah.
     * Defaults to {@code true} for {@link ActionKind#BLEED} and {@link ActionKind#ENTER_COMBAT},
     * or when any captured target belongs to a player other than {@link ActionView#actingPlayerId()}.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return {@code true} if directed; {@code false} if undirected
     */
    default boolean isDirected(Game game, ActionView action) {
        ActionKind kind = actionKind();
        if (kind == ActionKind.POLITICAL) {
            return false;
        }
        if (kind == ActionKind.BLEED || kind == ActionKind.ENTER_COMBAT) {
            return true;
        }
        if (game == null || action == null) {
            return false;
        }
        UUID actingPlayerId = action.actingPlayerId();
        Optional<UUID> targetPlayer = action.targetPlayerId();
        if (targetPlayer.isPresent() && !targetPlayer.get().equals(actingPlayerId)) {
            return true;
        }
        for (String targetKey : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            Optional<UUID> targetId = action.optionalId(targetKey);
            if (targetId.isPresent()) {
                Optional<UUID> targetController = game.views()
                        .filter(v -> targetId.get().equals(v.id()))
                        .findFirst()
                        .flatMap(v -> v.optionalId(Attributes.CONTROLLER));
                if (targetController.isPresent() && !targetController.get().equals(actingPlayerId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if this definition registers a core resolution handler executed upon
     * a successful minion action outcome.
     *
     * @return {@code true} if a resolution handler is present
     */
    default boolean hasResolver() {
        return false;
    }

    /**
     * Resolves the core effect of a successful minion action represented by {@code action}.
     * Invoked only when the resolved action outcome is {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param game   the current game instance
     * @param action the ongoing minion action view being resolved
     */
    default void resolve(Game game, ActionView action) {
    }

    /**
     * Returns the optional {@link ReferendumDefinition} identifier associated with this action
     * (typically populated for {@link ActionKind#POLITICAL} actions).
     *
     * @return optional referendum definition ID
     */
    default Optional<String> referendumDefinitionId() {
        return Optional.empty();
    }

    /**
     * Returns combat carryover specifications promoted when this action initiates combat (either
     * via being blocked or via enter-combat resolution).
     *
     * @return unmodifiable list of combat carryover specifications
     */
    default List<CombatCarryoverSpec> combatCarryovers() {
        return List.of();
    }

    /**
     * Computes combat carryover specifications dynamically for a specific {@link ActionView}
     * instance (for example, multi-discipline Anarch cards whose combat carryovers depend on the
     * player's chosen disciplines). Defaults to {@link #combatCarryovers()}.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return unmodifiable list of combat carryover specifications
     */
    default List<CombatCarryoverSpec> combatCarryovers(Game game, ActionView action) {
        return combatCarryovers();
    }

    /**
     * Returns any variable (X) blood cost chosen or computed for this ongoing action.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return non-negative variable blood cost
     */
    default int variableBloodCost(Game game, ActionView action) {
        return 0;
    }

    /**
     * Returns any variable (X) pool cost chosen or computed for this ongoing action.
     *
     * @param game   the current game instance
     * @param action the active minion action view
     * @return non-negative variable pool cost
     */
    default int variablePoolCost(Game game, ActionView action) {
        return 0;
    }

    /**
     * Returns the {@link Region} in which the acting minion must remain for this action
     * to stay valid during asynchronous participant validation. Defaults to {@link Region#READY}.
     *
     * @return required actor region
     */
    default Region requiredActorRegion() {
        return Region.READY;
    }

    /**
     * Returns {@code true} if this action intentionally targets a card in {@link Region#ASH_HEAP}
     * (so asynchronous participant validation does not fail the action when the target resides in
     * an ash heap).
     *
     * @return {@code true} if ash-heap targets are valid
     */
    default boolean allowsAshHeapTarget() {
        return false;
    }

    /**
     * Returns {@code true} if vampires (but not allies or Imbued) may ignore normal prey/predator/
     * target blocking restrictions when blocking this action (e.g., {@code Lord of Serenity [for]}
     * {@code 101123}).
     *
     * @return {@code true} if vampires ignore blocking restrictions
     */
    default boolean vampiresIgnoreBlockingRestrictions() {
        return false;
    }

    /**
     * Returns {@code true} if controllers listed in {@code TARGET_PLAYERS} may attempt to block
     * in addition to the normally eligible prey/predator blockers (e.g., {@code Inquisition}
     * {@code 100988}).
     *
     * @return {@code true} if multi-target controllers are added to normal blockers
     */
    default boolean additiveMultiTargetBlockers() {
        return false;
    }

    /**
     * Returns the minimum vampire capacity explicitly required by this action
     * ({@code [LSJ 20080604]}), or {@code 0} if none.
     *
     * @return minimum required capacity, or {@code 0}
     */
    default int requiredMinCapacity() {
        return 0;
    }

    /**
     * Callback invoked immediately after a minion action is successfully blocked, before combat
     * starts (or before skipped combat completes).
     */
    @FunctionalInterface
    interface BlockedHandler {
        /**
         * Applies custom blocked-action behavior for {@code action}.
         *
         * @param game    the current game instance
         * @param action  the blocked minion action view
         * @param blocker the blocking minion view, may be {@code null}
         */
        void onBlocked(Game game, ActionView action, View blocker);
    }

    /**
     * Callback invoked when combat initiated by an action finishes.
     */
    @FunctionalInterface
    interface PostCombatHandler {
        /**
         * Applies custom post-combat behavior for {@code parentAction}.
         *
         * @param game         the current game instance
         * @param combat       the finishing combat view
         * @param parentAction the parent minion action view
         */
        void onPostCombat(Game game, CombatView combat, ActionView parentAction);
    }

    /**
     * Returns {@code true} if blocking this action skips normal combat and delegates
     * to special post-block handling (such as self-rescue from torpor).
     *
     * @return {@code true} when combat is skipped on block
     */
    default boolean skipsCombatOnBlock() {
        return false;
    }

    /**
     * Hook invoked when this action is successfully blocked, before combat starts.
     *
     * @param game    the current game instance
     * @param action  the blocked minion action view
     * @param blocker the blocking minion view, may be {@code null}
     */
    default void onBlocked(Game game, ActionView action, View blocker) {
    }

    /**
     * Hook invoked when combat created by this action finishes.
     *
     * @param game         the current game instance
     * @param combat       the finishing combat view
     * @param parentAction the parent minion action view
     */
    default void onPostCombat(Game game, CombatView combat, ActionView parentAction) {
    }

    /**
     * Creates a new empty {@link Builder} for constructing an {@link ActionDefinition}.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new {@link Builder} pre-initialized with an action definition identifier.
     *
     * @param id the action definition identifier, must not be null
     * @return a new builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder builder(String id) {
        return new Builder().id(id);
    }

    /**
     * Fluent builder for constructing immutable {@link ActionDefinition} instances.
     */
    final class Builder {
        private String id;
        private ActionKind actionKind = ActionKind.OTHER;
        private int baseStealth;
        private int baseBleed;
        private boolean locksActingMinion = true;
        private boolean putsVampireInPlay;
        private boolean stealsMinion;
        private boolean affectsUncontrolledVampire;
        private boolean burnsLocation;
        private String requiredClan;
        private Set<String> requiredClans = Set.of();
        private Sect requiredSect;
        private Set<Sect> requiredSects = Set.of();
        private boolean requiresTitled;
        private int requiredMinCapacity;
        private boolean allowsAshHeapTarget;
        private boolean vampiresIgnoreBlockingRestrictions;
        private boolean additiveMultiTargetBlockers;
        private Region requiredActorRegion = Region.READY;
        private boolean skipsCombatOnBlock;
        private String referendumDefinitionId;
        private BiPredicate<Game, ActionView> directedPredicate;
        private ToIntBiFunction<Game, ActionView> baseStealthFn;
        private ToIntBiFunction<Game, ActionView> baseBleedFn;
        private BiConsumer<Game, ActionView> resolver;
        private ToIntBiFunction<Game, ActionView> variableBloodCostFn;
        private ToIntBiFunction<Game, ActionView> variablePoolCostFn;
        private final List<CombatCarryoverSpec> combatCarryovers = new ArrayList<>();
        private BiFunction<Game, ActionView, List<CombatCarryoverSpec>> dynamicCombatCarryoversFn;
        private BlockedHandler blockedHandler;
        private PostCombatHandler postCombatHandler;

        private Builder() {
        }

        /**
         * Returns the configured action definition identifier, or {@code null} if not yet set.
         *
         * @return the action definition ID or {@code null}
         */
        public String id() {
            return id;
        }

        /**
         * Returns {@code true} if this builder configures meaningful runtime behavior rather than
         * being a bare usability/requirement stub.
         *
         * @return {@code true} when meaningful runtime behavior is configured
         */
        public boolean hasMeaningfulBehavior() {
            return resolver != null
                    || !combatCarryovers.isEmpty()
                    || dynamicCombatCarryoversFn != null
                    || actionKind == ActionKind.BLEED
                    || actionKind == ActionKind.HUNT
                    || actionKind == ActionKind.RESCUE
                    || actionKind == ActionKind.DIABLERIE
                    || actionKind == ActionKind.ENTER_COMBAT;
        }

        /**
         * Sets the identifier of this action definition.
         *
         * @param id the action definition ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(String id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Sets the semantic {@link ActionKind} of this minion action.
         *
         * @param actionKind the action kind, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionKind} is null
         */
        public Builder actionKind(ActionKind actionKind) {
            this.actionKind = Objects.requireNonNull(actionKind, "ActionKind is null");
            return this;
        }

        /**
         * Configures this action as {@link ActionKind#BLEED}.
         *
         * @return this builder
         */
        public Builder bleed() {
            return actionKind(ActionKind.BLEED);
        }

        /**
         * Configures this action as {@link ActionKind#BLEED} with an innate {@code bleedBonus}.
         *
         * @param bleedBonus innate base bleed bonus granted by this action
         * @return this builder
         */
        public Builder bleed(int bleedBonus) {
            return bleed().baseBleed(bleedBonus);
        }

        /**
         * Configures this action as an undirected {@link ActionKind#HUNT} with innate {@code +1} stealth.
         *
         * @return this builder
         */
        public Builder hunt() {
            return actionKind(ActionKind.HUNT)
                    .baseStealth(1)
                    .directed(false);
        }

        /**
         * Configures this action as {@link ActionKind#RESCUE}.
         *
         * @return this builder
         */
        public Builder rescue() {
            return actionKind(ActionKind.RESCUE);
        }

        /**
         * Configures this action as {@link ActionKind#DIABLERIE}.
         *
         * @return this builder
         */
        public Builder diablerie() {
            return actionKind(ActionKind.DIABLERIE);
        }

        /**
         * Configures this action as a directed {@link ActionKind#ENTER_COMBAT} action.
         *
         * @return this builder
         */
        public Builder enterCombat() {
            return actionKind(ActionKind.ENTER_COMBAT).directed(true);
        }

        /**
         * Registers a combat carryover specification promoted into the resulting combat.
         *
         * @param carryover combat carryover specification, must not be null
         * @return this builder
         * @throws NullPointerException if {@code carryover} is null
         */
        public Builder combatCarryover(CombatCarryoverSpec carryover) {
            this.combatCarryovers.add(Objects.requireNonNull(carryover, "CombatCarryoverSpec is null"));
            return this;
        }

        /**
         * Configures a dynamic supplier of combat carryover specifications evaluated against the
         * declared {@link ActionView} (appended to any static carryovers).
         *
         * @param supplier function returning combat carryover specs for the action, must not be null
         * @return this builder
         */
        public Builder combatCarryovers(BiFunction<Game, ActionView, List<CombatCarryoverSpec>> supplier) {
            this.dynamicCombatCarryoversFn = Objects.requireNonNull(supplier, "combatCarryovers supplier is null");
            return this;
        }

        /**
         * Sets the {@link ReferendumDefinition} identifier invoked when this action succeeds unblocked.
         *
         * @param referendumDefinitionId the referendum definition identifier, may be {@code null}
         * @return this builder
         */
        public Builder referendumDefinitionId(String referendumDefinitionId) {
            this.referendumDefinitionId = referendumDefinitionId;
            return this;
        }

        /**
         * Configures this action as an undirected {@link ActionKind#POLITICAL} action.
         *
         * @return this builder
         */
        public Builder political() {
            return actionKind(ActionKind.POLITICAL).directed(false);
        }

        /**
         * Configures this action as an undirected {@link ActionKind#POLITICAL} action bound to
         * {@code referendumDefinitionId}.
         *
         * @param referendumDefinitionId the referendum definition identifier, must not be null
         * @return this builder
         * @throws NullPointerException if {@code referendumDefinitionId} is null
         */
        public Builder political(String referendumDefinitionId) {
            return political().referendumDefinitionId(
                    Objects.requireNonNull(referendumDefinitionId, "ReferendumDefinitionId is null"));
        }

        /**
         * Sets the innate base stealth granted by this action on declaration.
         *
         * @param baseStealth base stealth value
         * @return this builder
         */
        public Builder baseStealth(int baseStealth) {
            this.baseStealth = baseStealth;
            return this;
        }

        /**
         * Marks this action as an action to burn a location (e.g., {@code Arson} or
         * {@code Powerbase: Munich}'s burn action).
         *
         * @return this builder
         */
        public Builder burnsLocation() {
            return burnsLocation(true);
        }

        /**
         * Configures whether this action is an action to burn a location.
         *
         * @param burnsLocation {@code true} if the action burns a location
         * @return this builder
         */
        public Builder burnsLocation(boolean burnsLocation) {
            this.burnsLocation = burnsLocation;
            return this;
        }

        /**
         * Configures a dynamic base stealth supplier for this action.
         *
         * @param fn function returning base stealth for the action instance, must not be null
         * @return this builder
         * @throws NullPointerException if {@code fn} is null
         */
        public Builder baseStealth(ToIntBiFunction<Game, ActionView> fn) {
            this.baseStealthFn = Objects.requireNonNull(fn, "baseStealth function is null");
            return this;
        }

        /**
         * Sets the innate base bleed bonus granted by this action on declaration.
         *
         * @param baseBleed base bleed bonus value
         * @return this builder
         */
        public Builder baseBleed(int baseBleed) {
            this.baseBleed = baseBleed;
            return this;
        }

        /**
         * Configures a dynamic innate bleed bonus supplier for this action.
         *
         * @param fn function returning the base bleed bonus for the action instance, must not be null
         * @return this builder
         */
        public Builder baseBleed(ToIntBiFunction<Game, ActionView> fn) {
            this.baseBleedFn = Objects.requireNonNull(fn, "baseBleed function is null");
            return this;
        }

        /**
         * Sets whether committing this action locks the acting minion.
         *
         * @param locksActingMinion {@code true} to lock the acting minion on declaration
         * @return this builder
         */
        public Builder locksActingMinion(boolean locksActingMinion) {
            this.locksActingMinion = locksActingMinion;
            return this;
        }

        /**
         * Configures a fixed directedness flag for this action.
         *
         * @param directed {@code true} if the action is always directed; {@code false} if undirected
         * @return this builder
         */
        public Builder directed(boolean directed) {
            this.directedPredicate = (game, action) -> directed;
            return this;
        }

        /**
         * Configures a dynamic predicate computing whether an instance of this action is directed.
         *
         * @param directedPredicate predicate evaluating directedness, must not be null
         * @return this builder
         * @throws NullPointerException if {@code directedPredicate} is null
         */
        public Builder directed(BiPredicate<Game, ActionView> directedPredicate) {
            this.directedPredicate = Objects.requireNonNull(directedPredicate, "DirectedPredicate is null");
            return this;
        }

        /**
         * Sets the resolution handler executed only when this minion action resolves as
         * {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
         *
         * @param actionResolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionResolver} is null
         */
        public Builder resolveAction(BiConsumer<Game, ActionView> actionResolver) {
            this.resolver = Objects.requireNonNull(actionResolver, "ActionResolver is null");
            return this;
        }

        /**
         * Sets the resolution handler operating directly on the ongoing {@link ActionView}
         * when the action resolves as {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
         *
         * @param actionResolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionResolver} is null
         */
        public Builder resolveAction(Consumer<ActionView> actionResolver) {
            Objects.requireNonNull(actionResolver, "ActionResolver is null");
            this.resolver = (game, action) -> actionResolver.accept(action);
            return this;
        }

        /**
         * Configures whether this action puts a vampire into play.
         *
         * @param putsVampireInPlay {@code true} if the action puts a vampire into play
         * @return this builder
         */
        public Builder putsVampireInPlay(boolean putsVampireInPlay) {
            this.putsVampireInPlay = putsVampireInPlay;
            return this;
        }

        /**
         * Marks this action as putting a vampire into play.
         *
         * @return this builder
         */
        public Builder putsVampireInPlay() {
            return putsVampireInPlay(true);
        }

        /**
         * Configures whether this action steals (takes control of) a minion.
         *
         * @param stealsMinion {@code true} if the action steals a minion
         * @return this builder
         */
        public Builder stealsMinion(boolean stealsMinion) {
            this.stealsMinion = stealsMinion;
            return this;
        }

        /**
         * Marks this action as an action to steal a minion.
         *
         * @return this builder
         */
        public Builder stealsMinion() {
            return stealsMinion(true);
        }

        /**
         * Configures a dynamic variable (X) blood cost supplier for this action.
         *
         * @param fn function returning the variable blood cost
         * @return this builder
         */
        public Builder variableBloodCost(ToIntBiFunction<Game, ActionView> fn) {
            this.variableBloodCostFn = Objects.requireNonNull(fn, "variableBloodCost function is null");
            return this;
        }

        /**
         * Configures a dynamic variable (X) pool cost supplier for this action.
         *
         * @param fn function returning the variable pool cost
         * @return this builder
         */
        public Builder variablePoolCost(ToIntBiFunction<Game, ActionView> fn) {
            this.variablePoolCostFn = Objects.requireNonNull(fn, "variablePoolCost function is null");
            return this;
        }

        /**
         * Configures the {@link Region} in which the acting minion must remain during the action.
         *
         * @param region required actor region, must not be null
         * @return this builder
         * @throws NullPointerException if {@code region} is null
         */
        public Builder requiredActorRegion(Region region) {
            this.requiredActorRegion = Objects.requireNonNull(region, "RequiredActorRegion is null");
            return this;
        }

        /**
         * Configures whether blocking this action skips combat.
         *
         * @param skipsCombatOnBlock {@code true} to skip combat when blocked
         * @return this builder
         */
        public Builder skipsCombatOnBlock(boolean skipsCombatOnBlock) {
            this.skipsCombatOnBlock = skipsCombatOnBlock;
            return this;
        }

        /**
         * Registers a handler invoked when this action is successfully blocked, before combat starts.
         *
         * @param handler the blocked-action callback, may be {@code null}
         * @return this builder
         */
        public Builder onBlocked(BlockedHandler handler) {
            this.blockedHandler = handler;
            return this;
        }

        /**
         * Registers a handler invoked when combat created by this action finishes.
         *
         * @param handler the post-combat callback, may be {@code null}
         * @return this builder
         */
        public Builder onPostCombat(PostCombatHandler handler) {
            this.postCombatHandler = handler;
            return this;
        }

        /**
         * Tags this action as explicitly requiring the specified {@link Clan} ({@code [LSJ 20080604]}).
         *
         * @param clan required clan, may be {@code null}
         * @return this builder
         */
        public Builder requiredClan(net.vekn.vtes.enums.Clan clan) {
            return requiredClan(clan != null ? clan.displayName() : null);
        }

        /**
         * Tags this action as explicitly requiring the specified clan ({@code [LSJ 20080604]}).
         *
         * @param clan required clan name, may be {@code null}
         * @return this builder
         */
        public Builder requiredClan(String clan) {
            this.requiredClan = clan;
            this.requiredClans = (clan == null || clan.isBlank()) ? Set.of() : Set.of(clan);
            return this;
        }

        /**
         * Tags this action as explicitly requiring any of the specified {@link Clan}s
         * ({@code [LSJ 20080604]}).
         *
         * @param clans one or more accepted clans
         * @return this builder
         */
        public Builder requiredClans(net.vekn.vtes.enums.Clan... clans) {
            if (clans == null || clans.length == 0) {
                this.requiredClan = null;
                this.requiredClans = Set.of();
            } else {
                String[] names = Arrays.stream(clans)
                        .filter(Objects::nonNull)
                        .map(net.vekn.vtes.enums.Clan::displayName)
                        .toArray(String[]::new);
                requiredClans(names);
            }
            return this;
        }

        /**
         * Tags this action as explicitly requiring any of the specified clans ({@code [LSJ 20080604]}).
         *
         * @param clans one or more accepted clan names
         * @return this builder
         */
        public Builder requiredClans(String... clans) {
            if (clans == null || clans.length == 0) {
                this.requiredClan = null;
                this.requiredClans = Set.of();
            } else {
                Set<String> set = new LinkedHashSet<>();
                for (String c : clans) {
                    if (c != null && !c.isBlank()) {
                        set.add(c);
                    }
                }
                this.requiredClans = Set.copyOf(set);
                this.requiredClan = set.isEmpty() ? null : set.iterator().next();
            }
            return this;
        }

        /**
         * Tags this action as explicitly requiring the specified sect ({@code [LSJ 20080604]}).
         *
         * @param sect required sect, may be {@code null}
         * @return this builder
         */
        public Builder requiredSect(Sect sect) {
            this.requiredSect = sect;
            this.requiredSects = sect != null ? Set.of(sect) : Set.of();
            return this;
        }

        /**
         * Tags this action as explicitly requiring any of the specified sects ({@code [LSJ 20080604]}).
         *
         * @param sects required sects (non-empty varargs)
         * @return this builder
         */
        public Builder requiredSects(Sect... sects) {
            if (sects == null || sects.length == 0) {
                this.requiredSect = null;
                this.requiredSects = Set.of();
            } else {
                Set<Sect> set = new java.util.LinkedHashSet<>();
                for (Sect s : sects) {
                    if (s != null) {
                        set.add(s);
                    }
                }
                this.requiredSects = Set.copyOf(set);
                this.requiredSect = set.size() == 1 ? set.iterator().next() : null;
            }
            return this;
        }

        /**
         * Tags this action as explicitly requiring a titled vampire ({@code [LSJ 20080604]}).
         *
         * @param required {@code true} if a title is required
         * @return this builder
         */
        public Builder requiresTitled(boolean required) {
            this.requiresTitled = required;
            return this;
        }

        /**
         * Tags this action as explicitly requiring at least the specified vampire capacity
         * ({@code [LSJ 20080604]}).
         *
         * @param minCapacity minimum capacity required ({@code <= 0} clears)
         * @return this builder
         */
        public Builder requiredMinCapacity(int minCapacity) {
            this.requiredMinCapacity = Math.max(0, minCapacity);
            return this;
        }

        /**
         * Marks this action as intentionally targeting a card in {@link Region#ASH_HEAP}.
         *
         * @return this builder
         */
        public Builder allowsAshHeapTarget() {
            this.allowsAshHeapTarget = true;
            return this;
        }

        /**
         * Marks this action as affecting an uncontrolled vampire (recognized by
         * {@code Blood Cult Awareness Network} per {@code [ANK 20240118-2]} without implying
         * Sterile prohibition).
         *
         * @return this builder
         */
        public Builder affectsUncontrolledVampire() {
            this.affectsUncontrolledVampire = true;
            return this;
        }

        /**
         * Allows vampires table-wide to ignore normal blocking restrictions against this action.
         *
         * @return this builder
         */
        public Builder vampiresIgnoreBlockingRestrictions() {
            this.vampiresIgnoreBlockingRestrictions = true;
            return this;
        }

        /**
         * Includes controllers of multi-target entities in addition to normal prey/predator blockers.
         *
         * @return this builder
         */
        public Builder additiveMultiTargetBlockers() {
            this.additiveMultiTargetBlockers = true;
            return this;
        }

        /**
         * Builds and returns a new immutable {@link ActionDefinition} instance.
         *
         * @return the constructed action definition
         * @throws IllegalStateException if the action definition identifier has not been specified
         */
        public ActionDefinition build() {
            if (id == null) {
                throw new IllegalStateException("Action definition id is null");
            }
            final String defId = this.id;
            final ActionKind kind = this.actionKind;
            final int stealth = this.baseStealth;
            final int bleed = this.baseBleed;
            final boolean locksActor = this.locksActingMinion;
            final boolean putsVampire = this.putsVampireInPlay;
            final boolean stealsMin = this.stealsMinion;
            final boolean affectsUncVamp = this.affectsUncontrolledVampire;
            final boolean burnsLoc = this.burnsLocation;
            final String reqClan = this.requiredClan;
            final Set<String> reqClans = this.requiredClans;
            final Sect reqSect = this.requiredSect;
            final Set<Sect> reqSects = this.requiredSects;
            final boolean reqTitled = this.requiresTitled;
            final int reqMinCap = this.requiredMinCapacity;
            final boolean ashHeapTargetAllowed = this.allowsAshHeapTarget;
            final boolean vampsIgnoreBlockRestrictions = this.vampiresIgnoreBlockingRestrictions;
            final boolean additiveMultiBlockers = this.additiveMultiTargetBlockers;
            final String refDefId = this.referendumDefinitionId;
            final BiPredicate<Game, ActionView> directed = this.directedPredicate;
            final ToIntBiFunction<Game, ActionView> dynamicStealth = this.baseStealthFn;
            final ToIntBiFunction<Game, ActionView> dynamicBleed = this.baseBleedFn;
            final BiConsumer<Game, ActionView> actionResolver = this.resolver;
            final ToIntBiFunction<Game, ActionView> varBlood = this.variableBloodCostFn;
            final ToIntBiFunction<Game, ActionView> varPool = this.variablePoolCostFn;
            final Region actorRegion = this.requiredActorRegion;
            final boolean skipCombat = this.skipsCombatOnBlock;
            final List<CombatCarryoverSpec> carryovers = List.copyOf(this.combatCarryovers);
            final BiFunction<Game, ActionView, List<CombatCarryoverSpec>> dynamicCarryovers = this.dynamicCombatCarryoversFn;
            final BlockedHandler onBlockedHandler = this.blockedHandler;
            final PostCombatHandler onPostCombatHandler = this.postCombatHandler;

            return new ActionDefinition() {
                @Override
                public String id() {
                    return defId;
                }

                @Override
                public ActionKind actionKind() {
                    return kind;
                }

                @Override
                public int baseStealth() {
                    return stealth;
                }

                @Override
                public int baseStealth(Game game, ActionView action) {
                    return dynamicStealth != null ? dynamicStealth.applyAsInt(game, action) : stealth;
                }

                @Override
                public int baseBleed() {
                    return bleed;
                }

                @Override
                public int baseBleed(Game game, ActionView action) {
                    return dynamicBleed != null ? dynamicBleed.applyAsInt(game, action) : bleed;
                }

                @Override
                public boolean locksActingMinion() {
                    return locksActor;
                }

                @Override
                public boolean putsVampireInPlay() {
                    return putsVampire;
                }

                @Override
                public boolean stealsMinion() {
                    return stealsMin;
                }

                @Override
                public boolean affectsUncontrolledVampire() {
                    return affectsUncVamp || putsVampire;
                }

                @Override
                public boolean burnsLocation() {
                    return burnsLoc;
                }

                @Override
                public Optional<String> requiredClan() {
                    return Optional.ofNullable(reqClan);
                }

                @Override
                public Set<String> requiredClans() {
                    return reqClans;
                }

                @Override
                public Optional<Sect> requiredSect() {
                    return Optional.ofNullable(reqSect);
                }

                @Override
                public Set<Sect> requiredSects() {
                    return reqSects;
                }

                @Override
                public boolean requiresTitled() {
                    return reqTitled;
                }

                @Override
                public Optional<String> referendumDefinitionId() {
                    return Optional.ofNullable(refDefId);
                }

                @Override
                public List<CombatCarryoverSpec> combatCarryovers() {
                    return carryovers;
                }

                @Override
                public List<CombatCarryoverSpec> combatCarryovers(Game game, ActionView action) {
                    if (dynamicCarryovers == null) {
                        return carryovers;
                    }
                    List<CombatCarryoverSpec> dyn = dynamicCarryovers.apply(game, action);
                    if (dyn == null || dyn.isEmpty()) {
                        return carryovers;
                    }
                    if (carryovers.isEmpty()) {
                        return List.copyOf(dyn);
                    }
                    List<CombatCarryoverSpec> combined = new ArrayList<>(carryovers.size() + dyn.size());
                    combined.addAll(carryovers);
                    combined.addAll(dyn);
                    return List.copyOf(combined);
                }

                @Override
                public boolean isDirected(Game game, ActionView action) {
                    if (directed != null) {
                        if (!directed.test(game, action)) {
                            return false;
                        }
                        // Per VTES rules [LSJ 20030214-2], an action targeting only the acting
                        // player or permanents controlled by the acting player is undirected.
                        if (game != null && action != null && isTargetingOwnControllerOnly(game, action)) {
                            return false;
                        }
                        return true;
                    }
                    return ActionDefinition.super.isDirected(game, action);
                }

                private boolean isTargetingOwnControllerOnly(Game game, ActionView action) {
                    UUID actingPlayerId = action.actingPlayerId();
                    boolean foundAnyTarget = false;
                    Optional<UUID> targetPlayerId = action.targetPlayerId();
                    if (targetPlayerId.isPresent()) {
                        foundAnyTarget = true;
                        if (!targetPlayerId.get().equals(actingPlayerId)) {
                            return false;
                        }
                    }
                    String[] targetAttrs = {
                            Attributes.TARGET_MINION,
                            Attributes.TARGET_CARD,
                            Attributes.TARGET
                    };
                    for (String attr : targetAttrs) {
                        Optional<UUID> targetId = action.optionalId(attr);
                        if (targetId.isPresent()) {
                            foundAnyTarget = true;
                            Optional<UUID> targetController = game.views()
                                    .filter(v -> targetId.get().equals(v.id()))
                                    .findFirst()
                                    .flatMap(v -> v.optionalId(Attributes.CONTROLLER));
                            if (targetController.isPresent() && !targetController.get().equals(actingPlayerId)) {
                                return false;
                            }
                        }
                    }
                    return foundAnyTarget;
                }

                @Override
                public boolean hasResolver() {
                    return actionResolver != null;
                }

                @Override
                public void resolve(Game game, ActionView action) {
                    Objects.requireNonNull(game, "game is null");
                    Objects.requireNonNull(action, "action is null");
                    if (actionResolver != null) {
                        actionResolver.accept(game, action);
                    }
                }

                @Override
                public int variableBloodCost(Game game, ActionView action) {
                    return varBlood != null ? Math.max(0, varBlood.applyAsInt(game, action)) : 0;
                }

                @Override
                public int variablePoolCost(Game game, ActionView action) {
                    return varPool != null ? Math.max(0, varPool.applyAsInt(game, action)) : 0;
                }

                @Override
                public Region requiredActorRegion() {
                    return actorRegion;
                }

                @Override
                public boolean allowsAshHeapTarget() {
                    return ashHeapTargetAllowed;
                }

                @Override
                public boolean vampiresIgnoreBlockingRestrictions() {
                    return vampsIgnoreBlockRestrictions;
                }

                @Override
                public boolean additiveMultiTargetBlockers() {
                    return additiveMultiBlockers;
                }

                @Override
                public int requiredMinCapacity() {
                    return reqMinCap;
                }

                @Override
                public boolean skipsCombatOnBlock() {
                    return skipCombat;
                }

                @Override
                public void onBlocked(Game game, ActionView action, View blocker) {
                    Objects.requireNonNull(game, "game is null");
                    Objects.requireNonNull(action, "action is null");
                    if (onBlockedHandler != null) {
                        onBlockedHandler.onBlocked(game, action, blocker);
                    }
                }

                @Override
                public void onPostCombat(Game game, CombatView combat, ActionView parentAction) {
                    Objects.requireNonNull(game, "game is null");
                    Objects.requireNonNull(combat, "combat is null");
                    if (onPostCombatHandler != null) {
                        onPostCombatHandler.onPostCombat(game, combat, parentAction);
                    }
                }
            };
        }
    }
}
