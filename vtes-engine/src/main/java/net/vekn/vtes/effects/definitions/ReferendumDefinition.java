package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.effects.arguments.GameActionArgument;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Static definition describing a political referendum or Blood Hunt vote,
 * its terms-gathering arguments, and its passed/failed resolution callbacks.
 */
public interface ReferendumDefinition {

    /**
     * Returns the default internal terms-gathering {@link GameActionDefinition}
     * identifier derived from a referendum definition identifier.
     *
     * @param referendumId the referendum definition identifier, must not be null
     * @return default terms game action identifier ({@code referendumId + ":terms"})
     * @throws NullPointerException if {@code referendumId} is null
     */
    static String defaultTermsGameActionId(String referendumId) {
        Objects.requireNonNull(referendumId, "Referendum id is null");
        return referendumId + ":terms";
    }

    /**
     * Returns the unique identifier of this referendum definition.
     *
     * @return the referendum definition identifier
     */
    String id();

    /**
     * Returns the identifier of the internal {@link GameActionDefinition} used
     * to collect referendum terms from the calling Methuselah.
     *
     * @return the terms game action identifier
     */
    default String termsGameActionId() {
        return defaultTermsGameActionId(id());
    }

    /**
     * Returns the ordered list of terms arguments collected when entering this referendum.
     *
     * @return unmodifiable list of terms arguments
     */
    default List<GameActionArgument> terms() {
        return List.of();
    }

    /**
     * Returns the optional clan name whose ready vampires each gain {@code +1} vote during this
     * referendum (e.g. {@code <Clan> Justicar}, {@code Praxis Seizure: Istanbul},
     * {@code Praxis Seizure: Venice}), or {@code null} if none.
     *
     * @return clan name receiving {@code +1} vote during this referendum, or {@code null}
     */
    default String bonusVoteClan() {
        return null;
    }

    /**
     * Returns {@code true} if this definition registers a callback for when the referendum passes.
     *
     * @return {@code true} if a passed resolver is present
     */
    default boolean hasPassedResolver() {
        return false;
    }

    /**
     * Returns {@code true} if this definition registers a callback for when the referendum fails.
     *
     * @return {@code true} if a failed resolver is present
     */
    default boolean hasFailedResolver() {
        return false;
    }

    /**
     * Returns {@code true} if this referendum definition configures at least one passed or failed
     * outcome resolver rather than being a bare political stub.
     *
     * @return {@code true} when meaningful resolution behavior is configured
     */
    default boolean hasMeaningfulBehavior() {
        return hasPassedResolver() || hasFailedResolver();
    }

    /**
     * Executes any referendum-specific setup when the referendum is initialized
     * and enters {@link net.vekn.vtes.enums.ReferendumState#PRE_POLLING}.
     *
     * @param game       the current game instance
     * @param referendum the newly created referendum view
     */
    default void onStart(Game game, ReferendumView referendum) {
    }

    /**
     * Executes the referendum effect when the referendum resolves as
     * {@link net.vekn.vtes.enums.ReferendumOutcome#PASSED}.
     *
     * @param game       the current game instance
     * @param referendum the resolving referendum view
     */
    default void resolvePassed(Game game, ReferendumView referendum) {
    }

    /**
     * Executes any referendum-specific effect when the referendum resolves as
     * {@link net.vekn.vtes.enums.ReferendumOutcome#FAILED}.
     *
     * @param game       the current game instance
     * @param referendum the resolving referendum view
     */
    default void resolveFailed(Game game, ReferendumView referendum) {
    }

    /**
     * Executes any referendum-specific effect when the referendum resolves as
     * {@link net.vekn.vtes.enums.ReferendumOutcome#CANCELLED} (e.g., {@code Theo Bell (ADV)}).
     *
     * @param game       the current game instance
     * @param referendum the cancelled referendum view
     */
    default void resolveCancelled(Game game, ReferendumView referendum) {
    }

    /**
     * Creates a new empty {@link Builder} for constructing a {@link ReferendumDefinition}.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new {@link Builder} pre-initialized with a referendum definition identifier.
     *
     * @param id the referendum definition identifier, must not be null
     * @return a new builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder builder(String id) {
        return new Builder().id(id);
    }

    /**
     * Fluent builder for constructing immutable {@link ReferendumDefinition} instances.
     */
    final class Builder {
        private String id;
        private String termsGameActionId;
        private final List<GameActionArgument> terms = new ArrayList<>();
        private BiConsumer<Game, ReferendumView> startHandler;
        private BiConsumer<Game, ReferendumView> passedResolver;
        private BiConsumer<Game, ReferendumView> failedResolver;
        private BiConsumer<Game, ReferendumView> cancelledResolver;
        private String bonusVoteClan;

        private Builder() {
        }

        /**
         * Returns the configured referendum definition identifier, or {@code null} if unset.
         *
         * @return the referendum definition ID or {@code null}
         */
        public String id() {
            return id;
        }

        /**
         * Sets the identifier of this referendum definition.
         *
         * @param id the referendum definition ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(String id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Returns the configured terms game action identifier, or {@code null} if not explicitly overridden.
         *
         * @return the terms game action ID or {@code null}
         */
        public String termsGameActionId() {
            return termsGameActionId;
        }

        /**
         * Explicitly overrides the internal terms-gathering {@link GameActionDefinition} identifier.
         *
         * @param termsGameActionId the terms game action identifier, must not be null
         * @return this builder
         * @throws NullPointerException if {@code termsGameActionId} is null
         */
        public Builder termsGameActionId(String termsGameActionId) {
            this.termsGameActionId = Objects.requireNonNull(termsGameActionId, "TermsGameActionId is null");
            return this;
        }

        /**
         * Appends a terms argument definition collected when calling this referendum.
         *
         * @param term the terms argument, must not be null
         * @return this builder
         * @throws NullPointerException if {@code term} is null
         */
        public Builder term(GameActionArgument term) {
            this.terms.add(Objects.requireNonNull(term, "Term argument is null"));
            return this;
        }

        /**
         * Appends a terms argument with a value-only validation predicate.
         *
         * @param name      the term attribute name, must not be null
         * @param validator the validation predicate
         * @return this builder
         * @throws NullPointerException if {@code name} is null
         */
        public Builder termValidator(String name, Predicate<String> validator) {
            return term(GameActionArgument.validator(Objects.requireNonNull(name, "Term name is null"), validator));
        }

        /**
         * Appends a terms argument with an action-aware validation predicate.
         *
         * @param name      the term attribute name, must not be null
         * @param validator the action-aware validation predicate
         * @return this builder
         * @throws NullPointerException if {@code name} is null
         */
        public Builder termValidator(String name, BiPredicate<GameActionView, String> validator) {
            return term(GameActionArgument.validator(Objects.requireNonNull(name, "Term name is null"), validator));
        }

        /**
         * Appends a terms argument with name, evaluator callback, and action-aware validation predicate.
         *
         * @param name      the term attribute name, must not be null
         * @param evaluator the evaluation callback
         * @param validator the action-aware validation predicate
         * @return this builder
         * @throws NullPointerException if {@code name} is null
         */
        public Builder term(
                String name,
                Consumer<GameActionView> evaluator,
                BiPredicate<GameActionView, String> validator) {
            return term(GameActionArgument.of(Objects.requireNonNull(name, "Term name is null"), evaluator, validator));
        }

        /**
         * Appends a list of terms arguments collected when calling this referendum.
         *
         * @param terms the list of terms arguments, must not be null
         * @return this builder
         * @throws NullPointerException if {@code terms} or any element is null
         */
        public Builder terms(List<GameActionArgument> terms) {
            Objects.requireNonNull(terms, "Terms list is null");
            for (GameActionArgument arg : terms) {
                term(arg);
            }
            return this;
        }

        /**
         * Grants every ready vampire of {@code clan} {@code +1} vote during this referendum.
         *
         * @param clan the clan name receiving {@code +1} vote, may be {@code null} to clear
         * @return this builder
         */
        public Builder bonusVoteClan(String clan) {
            this.bonusVoteClan = clan;
            return this;
        }

        /**
         * Configures a callback executed when the referendum is initialized and enters
         * {@link net.vekn.vtes.enums.ReferendumState#PRE_POLLING}.
         *
         * @param startHandler the initialization callback, must not be null
         * @return this builder
         * @throws NullPointerException if {@code startHandler} is null
         */
        public Builder onStart(BiConsumer<Game, ReferendumView> startHandler) {
            this.startHandler = Objects.requireNonNull(startHandler, "Start handler is null");
            return this;
        }

        /**
         * Configures the callback executed when the referendum passes.
         *
         * @param resolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolver} is null
         */
        public Builder resolvePassed(BiConsumer<Game, ReferendumView> resolver) {
            this.passedResolver = Objects.requireNonNull(resolver, "Passed resolver is null");
            return this;
        }

        /**
         * Configures the callback operating directly on {@link ReferendumView} when the referendum passes.
         *
         * @param resolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolver} is null
         */
        public Builder resolvePassed(Consumer<ReferendumView> resolver) {
            Objects.requireNonNull(resolver, "Passed resolver is null");
            this.passedResolver = (game, referendum) -> resolver.accept(referendum);
            return this;
        }

        /**
         * Configures the callback executed when the referendum fails (tie or against wins).
         *
         * @param resolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolver} is null
         */
        public Builder resolveFailed(BiConsumer<Game, ReferendumView> resolver) {
            this.failedResolver = Objects.requireNonNull(resolver, "Failed resolver is null");
            return this;
        }

        /**
         * Configures the callback operating directly on {@link ReferendumView} when the referendum fails.
         *
         * @param resolver the resolution consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolver} is null
         */
        public Builder resolveFailed(Consumer<ReferendumView> resolver) {
            Objects.requireNonNull(resolver, "Failed resolver is null");
            this.failedResolver = (game, referendum) -> resolver.accept(referendum);
            return this;
        }

        /**
         * Configures the callback executed when the referendum is cancelled before resolution.
         *
         * @param resolver the cancellation consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolver} is null
         */
        public Builder resolveCancelled(BiConsumer<Game, ReferendumView> resolver) {
            this.cancelledResolver = Objects.requireNonNull(resolver, "Cancelled resolver is null");
            return this;
        }

        /**
         * Returns {@code true} if this builder configures at least one passed or failed outcome
         * resolver rather than being a bare political stub.
         *
         * @return {@code true} when meaningful resolution behavior is configured
         */
        public boolean hasMeaningfulBehavior() {
            return passedResolver != null || failedResolver != null;
        }

        /**
         * Builds and returns a new immutable {@link ReferendumDefinition} instance.
         *
         * @return the constructed referendum definition
         * @throws IllegalStateException if {@code id} has not been set or is blank
         */
        public ReferendumDefinition build() {
            if (id == null || id.isBlank()) {
                throw new IllegalStateException("Referendum definition id is null or blank");
            }
            final String defId = this.id;
            final String termsId = this.termsGameActionId != null
                    ? this.termsGameActionId
                    : defaultTermsGameActionId(defId);
            final List<GameActionArgument> termArgs = List.copyOf(this.terms);
            final BiConsumer<Game, ReferendumView> onStart = this.startHandler;
            final BiConsumer<Game, ReferendumView> passed = this.passedResolver;
            final BiConsumer<Game, ReferendumView> failed = this.failedResolver;
            final BiConsumer<Game, ReferendumView> cancelled = this.cancelledResolver;
            final String voteClan = this.bonusVoteClan;

            return new ReferendumDefinition() {
                @Override
                public String id() {
                    return defId;
                }

                @Override
                public String termsGameActionId() {
                    return termsId;
                }

                @Override
                public List<GameActionArgument> terms() {
                    return termArgs;
                }

                @Override
                public String bonusVoteClan() {
                    return voteClan;
                }

                @Override
                public void onStart(Game game, ReferendumView referendum) {
                    if (onStart != null) {
                        onStart.accept(game, referendum);
                    }
                }

                @Override
                public boolean hasPassedResolver() {
                    return passed != null;
                }

                @Override
                public boolean hasFailedResolver() {
                    return failed != null;
                }

                @Override
                public void resolvePassed(Game game, ReferendumView referendum) {
                    if (passed != null) {
                        passed.accept(game, referendum);
                    }
                }

                @Override
                public void resolveFailed(Game game, ReferendumView referendum) {
                    if (failed != null) {
                        failed.accept(game, referendum);
                    }
                }

                @Override
                public void resolveCancelled(Game game, ReferendumView referendum) {
                    if (cancelled != null) {
                        cancelled.accept(game, referendum);
                    }
                }
            };
        }
    }
}
