package net.vekn.vtes.effects.arguments;

import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.views.GameActionView;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * Unified {@link GameActionArgument} for selecting one or more game entities (players, minions,
 * or permanents/cards) from a server-evaluated set of legal entity UUIDs.
 */
public final class EntityChoiceArgument extends AbstractPromptArgument<ArgumentPromptSpec.EntityChoiceSpec> {

    private final String targetActionLabel;
    private final ClientLocalizedText targetActionLabelI18n;
    private final List<EntityType> entityTypes;
    private final List<Region> regions;
    private final Function<GameActionView, List<UUID>> candidatesSupplier;
    private final int minSelections;
    private final int maxSelections;
    private final Function<GameActionView, Integer> minSelectionsSupplier;
    private final Function<GameActionView, Integer> maxSelectionsSupplier;
    private final BiPredicate<GameActionView, List<UUID>> extraValidator;

    private EntityChoiceArgument(Builder builder) {
        super(builder.name, builder.description, builder.promptedPlayerSupplier);
        this.targetActionLabel = builder.targetActionLabel;
        this.targetActionLabelI18n = builder.targetActionLabelI18n;
        Objects.requireNonNull(builder.entityTypes, "entityTypes is null");
        this.entityTypes = List.copyOf(builder.entityTypes);
        if (this.entityTypes.isEmpty()) {
            throw new IllegalArgumentException("entityTypes must not be empty");
        }
        this.regions = builder.regions != null ? List.copyOf(builder.regions) : null;
        this.candidatesSupplier = Objects.requireNonNull(builder.candidatesSupplier, "candidatesSupplier is null");
        if (builder.minSelections < 0 || builder.maxSelections < builder.minSelections) {
            throw new IllegalArgumentException("Invalid selection cardinality bounds");
        }
        this.minSelections = builder.minSelections;
        this.maxSelections = builder.maxSelections;
        this.minSelectionsSupplier = builder.minSelectionsSupplier;
        this.maxSelectionsSupplier = builder.maxSelectionsSupplier;
        this.extraValidator = builder.extraValidator;
    }

    /**
     * Creates a new fluent builder for an {@link EntityChoiceArgument}.
     *
     * @param name target attribute/argument name, must not be null
     * @return a new builder
     */
    public static Builder builder(String name) {
        return new Builder(name);
    }

    /**
     * Starts a builder targeting an active in-play minion ({@link EntityType#MINION} /
     * {@link EntityType#CARD}) matching {@code filter}.
     *
     * @param name   target attribute/argument name, must not be null
     * @param filter optional candidate filter receiving {@code (game, candidateView)}, or {@code null}
     * @return pre-configured builder
     */
    public static Builder inPlayMinion(
            String name, BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> filter) {
        return builder(name)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.TORPOR)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && net.vekn.vtes.cards.CardRequirements.isMinion().test(av.game(), v)
                                && (filter == null || filter.test(av.game(), v)))
                        .map(net.vekn.vtes.views.View::id)
                        .toList());
    }

    /**
     * Starts a builder targeting an uncontested ready minion matching {@code filter}.
     *
     * @param name   target attribute/argument name, must not be null
     * @param filter optional candidate filter receiving {@code (game, candidateView)}, or {@code null}
     * @return pre-configured builder
     */
    public static Builder readyMinion(
            String name, BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> filter) {
        return builder(name)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInReadyRegion()
                                && !v.isAnyContested()
                                && net.vekn.vtes.cards.CardRequirements.isMinion().test(av.game(), v)
                                && (filter == null || filter.test(av.game(), v)))
                        .map(net.vekn.vtes.views.View::id)
                        .toList());
    }

    /**
     * Starts a builder targeting an in-play, uncontested card/permanent matching {@code filter}.
     *
     * @param name   target attribute/argument name, must not be null
     * @param filter optional candidate filter receiving {@code (game, candidateView)}, or {@code null}
     * @return pre-configured builder
     */
    public static Builder inPlayCard(
            String name, BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> filter) {
        return builder(name)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                .regions(Region.IN_PLAY, Region.READY, Region.TORPOR)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && (filter == null || filter.test(av.game(), v)))
                        .map(net.vekn.vtes.views.View::id)
                        .toList());
    }

    /**
     * Starts a builder targeting a non-ousted Methuselah matching {@code filter}.
     *
     * @param name   target attribute/argument name, must not be null
     * @param filter optional candidate filter receiving {@code (game, playerView)}, or {@code null}
     * @return pre-configured builder
     */
    public static Builder activePlayer(
            String name, BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.PlayerView> filter) {
        return builder(name)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted() && (filter == null || filter.test(av.game(), p)))
                        .map(net.vekn.vtes.views.View::id)
                        .toList());
    }

    @Override
    protected String defaultDescription() {
        return deriveDefaultDescription();
    }

    @Override
    public String targetActionLabel() {
        if (targetActionLabel != null && !targetActionLabel.isBlank()) {
            return targetActionLabel;
        }
        return targetActionLabelI18n != null ? targetActionLabelI18n.fallback() : null;
    }

    @Override
    public ClientLocalizedText targetActionLabelI18n() {
        return targetActionLabelI18n;
    }

    private String deriveDefaultDescription() {
        Set<Region> regionSet = regions != null ? Set.copyOf(regions) : Set.of();
        String singular;
        String plural;
        if (entityTypes.equals(List.of(EntityType.PLAYER))) {
            singular = "Methuselah";
            plural = "Methuselahs";
        } else if (entityTypes.contains(EntityType.MINION) && !entityTypes.contains(EntityType.PLAYER)) {
            if (regionSet.equals(Set.of(Region.TORPOR))) {
                singular = "minion in torpor";
                plural = "minions in torpor";
            } else if (regionSet.equals(Set.of(Region.UNCONTROLLED))) {
                singular = "uncontrolled vampire";
                plural = "uncontrolled vampires";
            } else if (regionSet.equals(Set.of(Region.READY))) {
                singular = "ready minion";
                plural = "ready minions";
            } else if (regionSet.equals(Set.of(Region.READY, Region.TORPOR))) {
                singular = "minion in play";
                plural = "minions in play";
            } else if (regionSet.equals(Set.of(Region.READY, Region.IN_PLAY))
                    || regionSet.equals(Set.of(Region.READY, Region.TORPOR, Region.IN_PLAY))) {
                singular = "minion or permanent in play";
                plural = "minions or permanents in play";
            } else {
                singular = "target minion";
                plural = "target minions";
            }
            if (net.vekn.vtes.views.Attributes.TARGET_MINION_2.equals(name())) {
                singular = "second " + singular;
            }
        } else if (entityTypes.equals(List.of(EntityType.CARD))) {
            if (regionSet.equals(Set.of(Region.HAND))) {
                singular = "card from your hand";
                plural = "cards from your hand";
            } else if (regionSet.equals(Set.of(Region.ASH_HEAP))) {
                singular = "card from ash heap";
                plural = "cards from ash heap";
            } else if (regionSet.equals(Set.of(Region.LIBRARY))) {
                singular = "card from your library";
                plural = "cards from your library";
            } else if (regionSet.equals(Set.of(Region.UNCONTROLLED))) {
                singular = "uncontrolled vampire";
                plural = "uncontrolled vampires";
            } else if (regionSet.equals(Set.of(Region.CRYPT))) {
                singular = "crypt card";
                plural = "crypt cards";
            } else if (regionSet.equals(Set.of(Region.IN_PLAY))) {
                singular = "card in play";
                plural = "cards in play";
            } else if (regionSet.equals(Set.of(Region.READY))) {
                singular = "ready card";
                plural = "ready cards";
            } else if (regionSet.equals(Set.of(Region.READY, Region.IN_PLAY))) {
                singular = "permanent in play";
                plural = "permanents in play";
            } else if (regionSet.equals(Set.of(Region.HAND, Region.LIBRARY, Region.ASH_HEAP))) {
                singular = "card from hand, library, or ash heap";
                plural = "cards from hand, library, or ash heap";
            } else if (regionSet.equals(Set.of(Region.LIBRARY, Region.ASH_HEAP))) {
                singular = "card from library or ash heap";
                plural = "cards from library or ash heap";
            } else if (regionSet.equals(Set.of(Region.HAND, Region.ASH_HEAP))) {
                singular = "card from hand or ash heap";
                plural = "cards from hand or ash heap";
            } else if (regionSet.equals(Set.of(Region.HAND, Region.LIBRARY))) {
                singular = "card from hand or library";
                plural = "cards from hand or library";
            } else if (regionSet.equals(Set.of(Region.CRYPT, Region.ASH_HEAP))) {
                singular = "vampire from crypt or ash heap";
                plural = "vampires from crypt or ash heap";
            } else {
                singular = "target card";
                plural = "target cards";
            }
            if (net.vekn.vtes.views.Attributes.TARGET_CARD_2.equals(name())) {
                singular = "second " + singular;
            }
        } else if (entityTypes.contains(EntityType.PLAYER) && entityTypes.contains(EntityType.MINION)) {
            singular = "Methuselah or minion";
            plural = "Methuselahs or minions";
        } else {
            singular = "target";
            plural = "targets";
        }
        return formatChoicePrompt(singular, plural);
    }

    private String formatChoicePrompt(String singular, String plural) {
        if (maxSelectionsSupplier != null || minSelectionsSupplier != null) {
            return minSelections == 0 ? "Choose 0 or more " + plural : "Choose " + plural;
        }
        if (minSelections == 1 && maxSelections == 1) {
            return "Choose " + withIndefiniteArticle(singular);
        }
        if (minSelections == 0 && maxSelections == 1) {
            return "Choose " + withIndefiniteArticle(singular) + " (optional)";
        }
        if (minSelections == maxSelections && minSelections > 1) {
            return "Choose " + minSelections + " " + plural;
        }
        if (minSelections == 0 && maxSelections > 1) {
            return "Choose up to " + maxSelections + " " + plural;
        }
        return "Choose " + minSelections + " to " + maxSelections + " " + plural;
    }

    private static String withIndefiniteArticle(String phrase) {
        if (phrase == null || phrase.isEmpty()) {
            return "a target";
        }
        char first = Character.toLowerCase(phrase.charAt(0));
        return ("aeiou".indexOf(first) >= 0 ? "an " : "a ") + phrase;
    }

    @Override
    public boolean validate(GameActionView actionView, ArgumentValue value) {
        if (!(value instanceof ArgumentValue.EntitiesValue(List<UUID> entityIds))) {
            return false;
        }
        return validateEntityIds(actionView, entityIds);
    }

    @Override
    public boolean isValid(GameActionView actionView, String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return validateEntityIds(actionView, List.of());
        }
        String[] parts = trimmed.split(",");
        List<UUID> parsed = new ArrayList<>(parts.length);
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                return false;
            }
            try {
                parsed.add(UUID.fromString(token));
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return validateEntityIds(actionView, parsed);
    }

    private boolean validateEntityIds(GameActionView actionView, List<UUID> chosenIds) {
        if (actionView == null || chosenIds == null) {
            return false;
        }
        Set<UUID> unique = new LinkedHashSet<>(chosenIds);
        if (unique.size() != chosenIds.size()) {
            return false;
        }
        ArgumentPromptSpec.EntityChoiceSpec spec = computeSpec(actionView);

        int count = chosenIds.size();
        if (count < spec.minSelections() || count > spec.maxSelections()) {
            return false;
        }
        Set<UUID> allowed = Set.copyOf(spec.candidateIds());
        for (UUID chosenId : chosenIds) {
            if (!allowed.contains(chosenId)) {
                return false;
            }
        }
        return extraValidator == null || extraValidator.test(actionView, chosenIds);
    }

    @Override
    protected ArgumentPromptSpec.EntityChoiceSpec computeSpec(GameActionView actionView) {
        java.util.concurrent.atomic.AtomicReference<List<UUID>> holder =
                new java.util.concurrent.atomic.AtomicReference<>();
        net.vekn.vtes.views.View evalSubject = null;
        String evalCardId = null;
        if (actionView != null && actionView.game().hasView(actionView.id())) {
            evalSubject = actionView.subject()
                    .orElseGet(actionView::controller);
            evalCardId = actionView.definition().cardId()
                    .or(() -> actionView.provider()
                            .flatMap(net.vekn.vtes.views.View::optionalCardId))
                    .orElse(null);
        }
        if (evalSubject != null) {
            net.vekn.vtes.cards.CardRequirements.evaluateWithPlayAsVampire(
                    actionView.game(),
                    evalSubject,
                    evalCardId,
                    actionView.definition().type(),
                    () -> {
                        holder.set(candidatesSupplier.apply(actionView));
                        return true;
                    });
        } else {
            holder.set(candidatesSupplier.apply(actionView));
        }
        List<UUID> raw = holder.get();
        List<UUID> deduplicated = raw != null
                ? List.copyOf(new LinkedHashSet<>(raw))
                : List.of();
        String argName = name();
        if ((net.vekn.vtes.views.Attributes.TARGET_MINION.equals(argName)
                || net.vekn.vtes.views.Attributes.TARGET_MINION_2.equals(argName)
                || net.vekn.vtes.views.Attributes.TARGET_MINIONS.equals(argName)
                || net.vekn.vtes.views.Attributes.TARGET_CARD.equals(argName)
                || net.vekn.vtes.views.Attributes.TARGET_CARD_2.equals(argName))
                && !deduplicated.isEmpty()) {
            deduplicated = deduplicated.stream()
                    .filter(id -> actionView.game().optionalView(id)
                            .map(v -> !net.vekn.vtes.cards.CardRequirements.isBlockedByTargetingImmunity(actionView, v))
                            .orElse(true))
                    .toList();
        }
        int effectiveMin = minSelections;
        if (minSelectionsSupplier != null) {
            Integer dynamicMin = minSelectionsSupplier.apply(actionView);
            if (dynamicMin != null) {
                effectiveMin = Math.max(0, dynamicMin);
            }
        }
        int effectiveMax = Math.max(effectiveMin, maxSelections);
        if (maxSelectionsSupplier != null) {
            Integer dynamicMax = maxSelectionsSupplier.apply(actionView);
            if (dynamicMax != null) {
                effectiveMax = Math.max(effectiveMin, dynamicMax);
            }
        }
        return new ArgumentPromptSpec.EntityChoiceSpec(
                entityTypes, regions, deduplicated, effectiveMin, effectiveMax,
                targetActionLabel(), targetActionLabelI18n);
    }

    /**
     * Fluent builder for {@link EntityChoiceArgument}.
     */
    public static final class Builder {
        private final String name;
        private String description;
        private String targetActionLabel;
        private ClientLocalizedText targetActionLabelI18n;
        private List<EntityType> entityTypes = List.of();
        private List<Region> regions;
        private Function<GameActionView, List<UUID>> candidatesSupplier;
        private int minSelections = 1;
        private int maxSelections = 1;
        private Function<GameActionView, Integer> minSelectionsSupplier;
        private Function<GameActionView, Integer> maxSelectionsSupplier;
        private Function<GameActionView, UUID> promptedPlayerSupplier;
        private BiPredicate<GameActionView, List<UUID>> extraValidator;

        private Builder(String name) {
            this.name = Objects.requireNonNull(name, "Argument name is null");
        }

        /**
         * Sets an explicit human-readable prompt description shown to the player when choosing.
         *
         * @param description human-readable prompt description
         * @return this builder
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * Sets an explicit plain-text verb/label displayed in local entity target menus (for
         * example, {@code "Discard"}, {@code "Enter combat"}, or {@code "Gain 1 blood"}).
         *
         * @param targetActionLabel concise target action label
         * @return this builder
         */
        public Builder targetActionLabel(String targetActionLabel) {
            this.targetActionLabel = targetActionLabel;
            return this;
        }

        /**
         * Sets a structured localized verb/label displayed in local entity target menus.
         *
         * @param targetActionLabelI18n structured localized target action label
         * @return this builder
         */
        public Builder targetActionLabel(ClientLocalizedText targetActionLabelI18n) {
            this.targetActionLabelI18n = targetActionLabelI18n;
            if (targetActionLabelI18n != null && targetActionLabelI18n.fallback() != null) {
                this.targetActionLabel = targetActionLabelI18n.fallback();
            }
            return this;
        }

        /**
         * Configures the expected entity types represented by this choice (e.g., {@code PLAYER},
         * {@code MINION}, {@code CARD}).
         *
         * @param types non-empty entity types
         * @return this builder
         */
        public Builder entityTypes(EntityType... types) {
            Objects.requireNonNull(types, "types is null");
            this.entityTypes = Arrays.asList(types);
            return this;
        }

        /**
         * Configures the expected entity types as a list.
         *
         * @param types non-empty list of entity types
         * @return this builder
         */
        public Builder entityTypes(List<EntityType> types) {
            this.entityTypes = Objects.requireNonNull(types, "types is null");
            return this;
        }

        /**
         * Configures optional expected regions for candidate entities (e.g., {@code TORPOR}, {@code READY}).
         *
         * @param regions optional region filter hints
         * @return this builder
         */
        public Builder regions(Region... regions) {
            Objects.requireNonNull(regions, "regions is null");
            this.regions = Arrays.asList(regions);
            return this;
        }

        /**
         * Configures the supplier computing legal candidate entity UUIDs from {@link GameActionView}.
         *
         * @param candidatesSupplier candidate UUID supplier
         * @return this builder
         */
        public Builder candidates(Function<GameActionView, List<UUID>> candidatesSupplier) {
            this.candidatesSupplier = Objects.requireNonNull(candidatesSupplier, "candidatesSupplier is null");
            return this;
        }

        /**
         * Configures minimum and maximum distinct entity selections (defaults to {@code 1..1}).
         *
         * @param min minimum distinct selections
         * @param max maximum distinct selections
         * @return this builder
         */
        public Builder selections(int min, int max) {
            if (min < 0 || max < min) {
                throw new IllegalArgumentException("Invalid selection bounds: " + min + ".." + max);
            }
            this.minSelections = min;
            this.maxSelections = max;
            return this;
        }

        /**
         * Configures a dynamic supplier computing the minimum distinct entity selections from the
         * live {@link GameActionView} (clamped to at least {@code 0}).
         *
         * @param supplier dynamic minimum selection supplier, must not be null
         * @return this builder
         */
        public Builder minSelections(Function<GameActionView, Integer> supplier) {
            this.minSelectionsSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Configures a dynamic supplier computing the maximum distinct entity selections from the
         * live {@link GameActionView} (clamped to at least {@code minSelections}).
         *
         * @param supplier dynamic maximum selection supplier, must not be null
         * @return this builder
         */
        public Builder maxSelections(Function<GameActionView, Integer> supplier) {
            this.maxSelectionsSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Overrides which player should answer the prompt instead of the action controller.
         *
         * @param supplier supplier returning the prompted player's entity UUID
         * @return this builder
         */
        public Builder promptedPlayer(Function<GameActionView, UUID> supplier) {
            this.promptedPlayerSupplier = Objects.requireNonNull(supplier, "supplier is null");
            return this;
        }

        /**
         * Adds a secondary validator applied after candidate membership checks pass.
         *
         * @param validator secondary selection validator
         * @return this builder
         */
        public Builder validator(BiPredicate<GameActionView, List<UUID>> validator) {
            this.extraValidator = Objects.requireNonNull(validator, "validator is null");
            return this;
        }

        /**
         * Builds the immutable {@link EntityChoiceArgument}.
         *
         * @return configured argument instance
         */
        public EntityChoiceArgument build() {
            return new EntityChoiceArgument(this);
        }
    }
}
