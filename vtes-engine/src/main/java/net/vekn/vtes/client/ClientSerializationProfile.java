package net.vekn.vtes.client;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.views.Attributes;

import java.util.*;

/**
 * Immutable, declaratively configured attribute schema controlling which entity
 * attributes and default evaluation fallbacks are emitted by {@code ClientStateSerializer}.
 */
public final class ClientSerializationProfile {
    private static final ClientSerializationProfile STANDARD = createStandardProfile();

    private final Set<String> gameAttributes;
    private final Set<String> playerAttributes;
    private final Map<String, String> playerEvaluatedAttributes;
    private final Map<String, String> inPlayAttributes;
    private final Map<String, String> minionEvaluatedDefaults;
    private final Set<String> uncontrolledSelfAttributes;
    private final Set<String> uncontrolledOtherAttributes;
    private final Set<String> handAttributes;
    private final Set<String> ashHeapAttributes;
    private final Set<String> removedAttributes;
    private final Set<String> asIsPlayedAttributes;

    private ClientSerializationProfile(Builder builder) {
        this.gameAttributes = unmodifiableSet(builder.gameAttributes);
        this.playerAttributes = unmodifiableSet(builder.playerAttributes);
        this.playerEvaluatedAttributes = unmodifiableMap(builder.playerEvaluatedAttributes);
        this.inPlayAttributes = unmodifiableMap(builder.inPlayAttributes);
        this.minionEvaluatedDefaults = unmodifiableMap(builder.minionEvaluatedDefaults);
        this.uncontrolledSelfAttributes = unmodifiableSet(builder.uncontrolledSelfAttributes);
        this.uncontrolledOtherAttributes = unmodifiableSet(builder.uncontrolledOtherAttributes);
        this.handAttributes = unmodifiableSet(builder.handAttributes);
        this.ashHeapAttributes = unmodifiableSet(builder.ashHeapAttributes);
        this.removedAttributes = unmodifiableSet(builder.removedAttributes);
        this.asIsPlayedAttributes = unmodifiableSet(builder.asIsPlayedAttributes);
    }

    private static ClientSerializationProfile createStandardProfile() {
        Builder builder = builder()
                .gameAttribute(Attributes.GAME_NAME)
                .gameAttribute(Attributes.ROUND)
                .gameAttribute(Attributes.ACTIVE_PLAYER)
                .gameAttribute(Attributes.PHASE)
                .gameAttribute(Attributes.GAME_WINDOW)
                .gameAttribute(Attributes.PRIORITY_PLAYER)
                .gameAttribute(Attributes.GAME_ACTION)
                .gameAttribute(Attributes.CURRENT_ACTION)
                .gameAttribute(Attributes.CURRENT_ACTION_LOG_ID)
                .gameAttribute(Attributes.CURRENT_MASTER_LOG_ID)
                .gameAttribute(Attributes.CURRENT_REFERENDUM)
                .gameAttribute(Attributes.CURRENT_COMBAT)
                .gameAttribute(Attributes.EDGE_HOLDER)
                .gameAttribute(Attributes.EDGE_UNLOCK_USED)
                .gameAttribute(Attributes.WINNER)
                .playerAttribute(Attributes.PLAYER_NAME)
                .playerAttribute(Attributes.POOL)
                .playerAttribute(Attributes.PREDATOR)
                .playerAttribute(Attributes.PREY)
                .playerAttribute(Attributes.VICTORY_POINTS)
                .playerAttribute(Attributes.TRANSFERS)
                .playerAttribute(Attributes.MASTER_ACTIONS)
                .playerAttribute(Attributes.DISCARD_ACTIONS)
                .playerAttribute(Attributes.OUSTED)
                .playerEvaluatedAttribute(Attributes.HAND_SIZE, "0")
                .playerEvaluatedAttribute(Attributes.VOTES)
                .inPlayAttribute(Attributes.OWNER)
                .inPlayAttribute(Attributes.ATTACHED_TO)
                .inPlayAttribute(Attributes.EFFECT_LEVEL)
                .inPlayAttribute(Attributes.EFFECT_DISCIPLINES)
                .inPlayAttribute(Attributes.CONTESTED)
                .inPlayAttribute(Attributes.CONTESTED_IN_PLAY)
                .inPlayAttribute(Attributes.MERGED)
                .inPlayAttribute(Attributes.MERGED_CARD_ID)
                .inPlayAttribute(Attributes.LOCKED)
                .inPlayAttribute(Attributes.BLOOD)
                .inPlayAttribute(Attributes.CAPACITY)
                .inPlayAttribute(Attributes.LIFE)
                .inPlayAttribute(Attributes.COUNTERS)
                .inPlayAttribute(Attributes.STUN_COUNTERS)
                .inPlayAttribute(Attributes.CORRUPTION_COUNTERS)
                .inPlayAttribute(Attributes.CLAN)
                .inPlayAttribute(Attributes.SECT)
                .inPlayAttribute(Card.PATH)
                .inPlayAttribute(Attributes.TITLE)
                .inPlayAttribute(Attributes.CITY)
                .inPlayAttribute(Attributes.CONTESTED_TITLE)
                .inPlayAttribute(Attributes.BLEED_AMOUNT)
                .inPlayAttribute(Attributes.STEALTH)
                .inPlayAttribute(Attributes.INTERCEPT)
                .inPlayAttribute(Attributes.STRENGTH)
                .inPlayAttribute(Attributes.HUNT_AMOUNT)
                .inPlayAttribute(Attributes.VOTES)
                .minionEvaluatedDefault(Attributes.BLOOD, "0")
                .minionEvaluatedDefault(Attributes.LOCKED, "false")
                .minionEvaluatedDefault(Attributes.BLEED_AMOUNT, "1")
                .minionEvaluatedDefault(Attributes.STEALTH, "0")
                .minionEvaluatedDefault(Attributes.INTERCEPT, "0")
                .minionEvaluatedDefault(Attributes.STRENGTH, "1")
                .minionEvaluatedDefault(Attributes.HUNT_AMOUNT, "1")
                .uncontrolledSelfAttribute(Attributes.INDEX)
                .uncontrolledSelfAttribute(Attributes.BLOOD)
                .uncontrolledSelfAttribute(Attributes.CAPACITY)
                .uncontrolledSelfAttribute(Attributes.LIFE)
                .uncontrolledSelfAttribute(Attributes.STRENGTH)
                .uncontrolledSelfAttribute(Attributes.BLEED_AMOUNT)
                .uncontrolledSelfAttribute(Attributes.ATTACHED_TO)
                .uncontrolledSelfAttribute(Attributes.EFFECT_LEVEL)
                .uncontrolledSelfAttribute(Attributes.EFFECT_DISCIPLINES)
                .uncontrolledOtherAttribute(Attributes.INDEX)
                .uncontrolledOtherAttribute(Attributes.BLOOD)
                .uncontrolledOtherAttribute(Attributes.LIFE)
                .uncontrolledOtherAttribute(Attributes.STRENGTH)
                .uncontrolledOtherAttribute(Attributes.BLEED_AMOUNT)
                .uncontrolledOtherAttribute(Attributes.ATTACHED_TO)
                .uncontrolledOtherAttribute(Attributes.EFFECT_LEVEL)
                .uncontrolledOtherAttribute(Attributes.EFFECT_DISCIPLINES)
                .ashHeapAttribute(Attributes.INDEX)
                .asIsPlayedAttribute(Attributes.EFFECT_LEVEL);
        for (String discipline : Disciplines.ALL) {
            builder.inPlayAttribute(discipline);
        }
        return builder.build();
    }

    private static Set<String> unmodifiableSet(Collection<String> source) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(source));
    }

    private static Map<String, String> unmodifiableMap(Map<String, String> source) {
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }

    /**
     * Returns the default VTES client serialization profile.
     *
     * @return the shared standard profile
     */
    public static ClientSerializationProfile standard() {
        return STANDARD;
    }

    /**
     * Creates a new empty builder for configuring a custom {@link ClientSerializationProfile}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new builder pre-populated with all settings from this profile.
     *
     * @return a pre-populated builder copy
     */
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns the ordered set of game-level attribute keys serialized on {@link ClientGame}.
     *
     * @return unmodifiable set of game attribute keys
     */
    public Set<String> gameAttributes() {
        return gameAttributes;
    }

    /**
     * Returns the ordered set of plain player attribute keys serialized on {@link ClientPlayer}.
     *
     * @return unmodifiable set of plain player attribute keys
     */
    public Set<String> playerAttributes() {
        return playerAttributes;
    }

    /**
     * Returns the map of evaluated player attribute keys to optional default values serialized on
     * {@link ClientPlayer#evaluatedAttributes()}. Values in the returned map may be {@code null}.
     *
     * @return unmodifiable map of evaluated player attributes to default values
     */
    public Map<String, String> playerEvaluatedAttributes() {
        return playerEvaluatedAttributes;
    }

    /**
     * Returns the map of evaluated in-play attribute keys to optional default values serialized on
     * {@link ClientEntity#evaluatedAttributes()} for in-play entities. Values may be {@code null}.
     *
     * @return unmodifiable map of in-play attributes to default values
     */
    public Map<String, String> inPlayAttributes() {
        return inPlayAttributes;
    }

    /**
     * Returns the map of attribute keys to default fallback values applied specifically when
     * evaluating in-play attributes on minions. Values in the returned map may be {@code null}.
     *
     * @return unmodifiable map of minion evaluated attribute defaults
     */
    public Map<String, String> minionEvaluatedDefaults() {
        return minionEvaluatedDefaults;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for the viewing player's
     * own {@code UNCONTROLLED} cards.
     *
     * @return unmodifiable set of self uncontrolled attribute keys
     */
    public Set<String> uncontrolledSelfAttributes() {
        return uncontrolledSelfAttributes;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for other players' redacted
     * {@code UNCONTROLLED} cards.
     *
     * @return unmodifiable set of opponent uncontrolled attribute keys
     */
    public Set<String> uncontrolledOtherAttributes() {
        return uncontrolledOtherAttributes;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for cards in {@code HAND}.
     *
     * @return unmodifiable set of hand attribute keys
     */
    public Set<String> handAttributes() {
        return handAttributes;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for cards in {@code ASH_HEAP}.
     *
     * @return unmodifiable set of ash heap attribute keys
     */
    public Set<String> ashHeapAttributes() {
        return ashHeapAttributes;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for cards in {@code REMOVED}.
     *
     * @return unmodifiable set of removed attribute keys
     */
    public Set<String> removedAttributes() {
        return removedAttributes;
    }

    /**
     * Returns the ordered set of simple attribute keys serialized for cards in {@code AS_IS_PLAYED}.
     *
     * @return unmodifiable set of as-is-played attribute keys
     */
    public Set<String> asIsPlayedAttributes() {
        return asIsPlayedAttributes;
    }

    /**
     * Fluent builder for constructing {@link ClientSerializationProfile} instances.
     */
    public static final class Builder {
        private final Set<String> gameAttributes = new LinkedHashSet<>();
        private final Set<String> playerAttributes = new LinkedHashSet<>();
        private final Map<String, String> playerEvaluatedAttributes = new LinkedHashMap<>();
        private final Map<String, String> inPlayAttributes = new LinkedHashMap<>();
        private final Map<String, String> minionEvaluatedDefaults = new LinkedHashMap<>();
        private final Set<String> uncontrolledSelfAttributes = new LinkedHashSet<>();
        private final Set<String> uncontrolledOtherAttributes = new LinkedHashSet<>();
        private final Set<String> handAttributes = new LinkedHashSet<>();
        private final Set<String> ashHeapAttributes = new LinkedHashSet<>();
        private final Set<String> removedAttributes = new LinkedHashSet<>();
        private final Set<String> asIsPlayedAttributes = new LinkedHashSet<>();

        /**
         * Creates an empty builder for {@link ClientSerializationProfile}.
         */
        public Builder() {
        }

        private Builder(ClientSerializationProfile source) {
            this.gameAttributes.addAll(source.gameAttributes);
            this.playerAttributes.addAll(source.playerAttributes);
            this.playerEvaluatedAttributes.putAll(source.playerEvaluatedAttributes);
            this.inPlayAttributes.putAll(source.inPlayAttributes);
            this.minionEvaluatedDefaults.putAll(source.minionEvaluatedDefaults);
            this.uncontrolledSelfAttributes.addAll(source.uncontrolledSelfAttributes);
            this.uncontrolledOtherAttributes.addAll(source.uncontrolledOtherAttributes);
            this.handAttributes.addAll(source.handAttributes);
            this.ashHeapAttributes.addAll(source.ashHeapAttributes);
            this.removedAttributes.addAll(source.removedAttributes);
            this.asIsPlayedAttributes.addAll(source.asIsPlayedAttributes);
        }

        private static void replaceSet(Set<String> target, Collection<String> source, String fieldName) {
            Objects.requireNonNull(source, fieldName + " is null");
            target.clear();
            for (String attr : source) {
                target.add(Objects.requireNonNull(attr, "attribute key is null"));
            }
        }

        private static void replaceMap(Map<String, String> target, Map<String, String> source, String fieldName) {
            Objects.requireNonNull(source, fieldName + " is null");
            target.clear();
            for (Map.Entry<String, String> entry : source.entrySet()) {
                String key = Objects.requireNonNull(entry.getKey(), "attribute key is null");
                target.put(key, entry.getValue());
            }
        }

        /**
         * Replaces the configured game attribute keys.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder gameAttributes(Collection<String> attributes) {
            replaceSet(gameAttributes, attributes, "gameAttributes");
            return this;
        }

        /**
         * Adds a single game attribute key.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder gameAttribute(String attribute) {
            gameAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured plain player attribute keys.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder playerAttributes(Collection<String> attributes) {
            replaceSet(playerAttributes, attributes, "playerAttributes");
            return this;
        }

        /**
         * Adds a single plain player attribute key.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder playerAttribute(String attribute) {
            playerAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured evaluated player attributes and optional defaults.
         *
         * @param attributes map of attribute keys to default values (values may be null)
         * @return this builder
         */
        public Builder playerEvaluatedAttributes(Map<String, String> attributes) {
            replaceMap(playerEvaluatedAttributes, attributes, "playerEvaluatedAttributes");
            return this;
        }

        /**
         * Adds an evaluated player attribute key with a null default.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder playerEvaluatedAttribute(String attribute) {
            return playerEvaluatedAttribute(attribute, null);
        }

        /**
         * Adds an evaluated player attribute key with an optional fallback default.
         *
         * @param attribute    attribute key, must not be null
         * @param defaultValue fallback default when unset (nullable)
         * @return this builder
         */
        public Builder playerEvaluatedAttribute(String attribute, String defaultValue) {
            playerEvaluatedAttributes.put(Objects.requireNonNull(attribute, "attribute key is null"), defaultValue);
            return this;
        }

        /**
         * Replaces the configured in-play evaluated attributes and optional defaults.
         *
         * @param attributes map of attribute keys to default values (values may be null)
         * @return this builder
         */
        public Builder inPlayAttributes(Map<String, String> attributes) {
            replaceMap(inPlayAttributes, attributes, "inPlayAttributes");
            return this;
        }

        /**
         * Adds an in-play evaluated attribute key with a null default.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder inPlayAttribute(String attribute) {
            return inPlayAttribute(attribute, null);
        }

        /**
         * Adds an in-play evaluated attribute key with an optional fallback default.
         *
         * @param attribute    attribute key, must not be null
         * @param defaultValue fallback default when unset (nullable)
         * @return this builder
         */
        public Builder inPlayAttribute(String attribute, String defaultValue) {
            inPlayAttributes.put(Objects.requireNonNull(attribute, "attribute key is null"), defaultValue);
            return this;
        }

        /**
         * Replaces the configured minion-specific evaluated attribute defaults.
         *
         * @param defaults map of attribute keys to default values (values may be null)
         * @return this builder
         */
        public Builder minionEvaluatedDefaults(Map<String, String> defaults) {
            replaceMap(minionEvaluatedDefaults, defaults, "minionEvaluatedDefaults");
            return this;
        }

        /**
         * Adds or overrides a minion-specific evaluated attribute default value.
         *
         * @param attribute    attribute key, must not be null
         * @param defaultValue fallback default when unset (nullable)
         * @return this builder
         */
        public Builder minionEvaluatedDefault(String attribute, String defaultValue) {
            minionEvaluatedDefaults.put(Objects.requireNonNull(attribute, "attribute key is null"), defaultValue);
            return this;
        }

        /**
         * Replaces the configured attribute keys for the viewer's own uncontrolled cards.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder uncontrolledSelfAttributes(Collection<String> attributes) {
            replaceSet(uncontrolledSelfAttributes, attributes, "uncontrolledSelfAttributes");
            return this;
        }

        /**
         * Adds an attribute key for the viewer's own uncontrolled cards.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder uncontrolledSelfAttribute(String attribute) {
            uncontrolledSelfAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured attribute keys for other players' redacted uncontrolled cards.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder uncontrolledOtherAttributes(Collection<String> attributes) {
            replaceSet(uncontrolledOtherAttributes, attributes, "uncontrolledOtherAttributes");
            return this;
        }

        /**
         * Adds an attribute key for other players' redacted uncontrolled cards.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder uncontrolledOtherAttribute(String attribute) {
            uncontrolledOtherAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured simple attribute keys for cards in {@code HAND}.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder handAttributes(Collection<String> attributes) {
            replaceSet(handAttributes, attributes, "handAttributes");
            return this;
        }

        /**
         * Adds a simple attribute key for cards in {@code HAND}.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder handAttribute(String attribute) {
            handAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured simple attribute keys for cards in {@code ASH_HEAP}.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder ashHeapAttributes(Collection<String> attributes) {
            replaceSet(ashHeapAttributes, attributes, "ashHeapAttributes");
            return this;
        }

        /**
         * Adds a simple attribute key for cards in {@code ASH_HEAP}.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder ashHeapAttribute(String attribute) {
            ashHeapAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured simple attribute keys for cards in {@code REMOVED}.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder removedAttributes(Collection<String> attributes) {
            replaceSet(removedAttributes, attributes, "removedAttributes");
            return this;
        }

        /**
         * Adds a simple attribute key for cards in {@code REMOVED}.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder removedAttribute(String attribute) {
            removedAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Replaces the configured simple attribute keys for cards in {@code AS_IS_PLAYED}.
         *
         * @param attributes attribute keys, must not be null or contain nulls
         * @return this builder
         */
        public Builder asIsPlayedAttributes(Collection<String> attributes) {
            replaceSet(asIsPlayedAttributes, attributes, "asIsPlayedAttributes");
            return this;
        }

        /**
         * Adds a simple attribute key for cards in {@code AS_IS_PLAYED}.
         *
         * @param attribute attribute key, must not be null
         * @return this builder
         */
        public Builder asIsPlayedAttribute(String attribute) {
            asIsPlayedAttributes.add(Objects.requireNonNull(attribute, "attribute key is null"));
            return this;
        }

        /**
         * Builds and returns an immutable {@link ClientSerializationProfile}.
         *
         * @return the constructed profile
         */
        public ClientSerializationProfile build() {
            return new ClientSerializationProfile(this);
        }
    }
}
