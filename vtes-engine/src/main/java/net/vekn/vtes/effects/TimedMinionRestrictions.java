package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.Predicate;

/**
 * Helper for serializing, querying, and expiring timed {@link MinionRestriction} entries on
 * minion views via {@link Attributes#TIMED_RESTRICTIONS}.
 */
public final class TimedMinionRestrictions {

    /**
     * Standard set of restrictions for "silence" effects (cannot block, play reaction cards, or
     * cast votes/ballots), as used by cards such as Expulsion.
     */
    public static final Set<MinionRestriction> SILENCE_RESTRICTIONS = Collections.unmodifiableSet(
            EnumSet.of(
                    MinionRestriction.CANNOT_BLOCK,
                    MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                    MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS));

    private TimedMinionRestrictions() {
    }

    /**
     * A single serialized restriction entry attached to a minion.
     *
     * @param restriction    the behavioral restriction
     * @param duration       how long the restriction persists
     * @param sourcePlayerId optional UUID of the Methuselah whose effect applied the restriction
     * @param sourceCardId   optional card definition ID of the card that applied the restriction
     */
    public record Entry(
            MinionRestriction restriction,
            EffectDuration duration,
            UUID sourcePlayerId,
            String sourceCardId) {

        /**
         * Serializes this entry as {@code restriction|duration|sourcePlayerId|sourceCardId}.
         *
         * @return serialized token
         */
        public String serialize() {
            return restriction.name()
                    + "|" + duration.name()
                    + "|" + (sourcePlayerId != null ? sourcePlayerId : "")
                    + "|" + (sourceCardId != null ? sourceCardId : "");
        }

        /**
         * Parses a serialized entry token.
         *
         * @param token serialized token, may be null or blank
         * @return parsed entry, or empty if malformed
         */
        public static Optional<Entry> parse(String token) {
            if (token == null || token.isBlank()) {
                return Optional.empty();
            }
            String[] parts = token.split("\\|", -1);
            if (parts.length < 2) {
                return Optional.empty();
            }
            try {
                MinionRestriction r = MinionRestriction.valueOf(parts[0].trim());
                EffectDuration d = EffectDuration.valueOf(parts[1].trim());
                UUID playerId = parts.length > 2 && !parts[2].isBlank()
                        ? UUID.fromString(parts[2].trim())
                        : null;
                String cardId = parts.length > 3 && !parts[3].isBlank()
                        ? parts[3].trim()
                        : null;
                return Optional.of(new Entry(r, d, playerId, cardId));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
    }

    /**
     * Applies a single timed restriction to {@code minion}, deduplicating identical entries.
     *
     * @param minion         target minion view, ignored if null
     * @param restriction    restriction to apply, must not be null
     * @param duration       persistence duration, must not be null
     * @param sourcePlayerId optional UUID of the applying Methuselah
     * @param sourceCardId   optional card ID of the applying card
     */
    public static void apply(
            View minion,
            MinionRestriction restriction,
            EffectDuration duration,
            UUID sourcePlayerId,
            String sourceCardId) {
        if (minion == null) {
            return;
        }
        Objects.requireNonNull(restriction, "restriction must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        List<Entry> list = new ArrayList<>(entries(minion));
        Entry entry = new Entry(restriction, duration, sourcePlayerId, sourceCardId);
        if (!list.contains(entry)) {
            list.add(entry);
            writeEntries(minion, list);
        }
    }

    /**
     * Applies all {@code restrictions} to {@code minion} with the same duration and source metadata.
     *
     * @param minion         target minion view, ignored if null
     * @param restrictions   restrictions to apply
     * @param duration       persistence duration, must not be null
     * @param sourcePlayerId optional UUID of the applying Methuselah
     * @param sourceCardId   optional card ID of the applying card
     */
    public static void applyAll(
            View minion,
            Collection<MinionRestriction> restrictions,
            EffectDuration duration,
            UUID sourcePlayerId,
            String sourceCardId) {
        if (minion == null || restrictions == null || restrictions.isEmpty()) {
            return;
        }
        for (MinionRestriction restriction : restrictions) {
            apply(minion, restriction, duration, sourcePlayerId, sourceCardId);
        }
    }

    /**
     * Applies all {@link #SILENCE_RESTRICTIONS} to {@code minion} for {@code duration}.
     *
     * @param minion         target minion view, ignored if null
     * @param duration       persistence duration, must not be null
     * @param sourcePlayerId optional UUID of the applying Methuselah
     * @param sourceCardId   optional card ID of the applying card
     */
    public static void applySilence(
            View minion,
            EffectDuration duration,
            UUID sourcePlayerId,
            String sourceCardId) {
        applyAll(minion, SILENCE_RESTRICTIONS, duration, sourcePlayerId, sourceCardId);
    }

    /**
     * Returns all parsed {@link Entry} instances currently active on {@code minion}.
     *
     * @param minion minion view, may be null
     * @return immutable list of active restriction entries
     */
    public static List<Entry> entries(View minion) {
        if (minion == null) {
            return List.of();
        }
        String raw = minion.optionalString(Attributes.TIMED_RESTRICTIONS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<Entry> result = new ArrayList<>();
        for (String token : raw.split(";")) {
            Entry.parse(token).ifPresent(result::add);
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns {@code true} if {@code minion} currently has an active {@code restriction}.
     *
     * @param minion      minion view, may be null
     * @param restriction restriction to check, may be null
     * @return {@code true} if active
     */
    public static boolean hasRestriction(View minion, MinionRestriction restriction) {
        if (minion == null || restriction == null) {
            return false;
        }
        if (!minion.isAnyContested()) {
            if (restriction == MinionRestriction.CANNOT_PLAY_REACTION_CARDS) {
                if (minion.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()) {
                    return true;
                }
                String cardId = minion.optionalString(Attributes.CARD_ID).orElse(null);
                if ("200026".equals(cardId)) {
                    return true;
                }
            } else if (restriction == MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS
                    && minion.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()) {
                return true;
            } else if (restriction == MinionRestriction.CANNOT_BLOCK
                    && minion.booleanValue(Attributes.CANNOT_BLOCK, false).value()) {
                return true;
            } else if (restriction == MinionRestriction.CANNOT_PLAY_CARDS
                    && minion.booleanValue(Attributes.CANNOT_PLAY_CARDS, false).value()) {
                return true;
            }
        }
        return entries(minion).stream().anyMatch(e -> e.restriction() == restriction);
    }

    /**
     * Removes all restriction entries on {@code minion} matching {@code sourceCardId}.
     *
     * @param minion       minion view, may be null
     * @param sourceCardId source card ID to remove, ignored if null or blank
     */
    public static void removeBySourceCard(View minion, String sourceCardId) {
        if (minion == null || sourceCardId == null || sourceCardId.isBlank()) {
            return;
        }
        prune(minion, e -> sourceCardId.equals(e.sourceCardId()));
    }

    /**
     * Expires all {@link EffectDuration#END_OF_ACTION} entries across {@code game}.
     *
     * @param game active game, ignored if null
     */
    public static void expireForActionEnd(Game game) {
        expireWhere(game, (v, e) -> e.duration() == EffectDuration.END_OF_ACTION);
    }

    /**
     * Expires all {@link EffectDuration#END_OF_COMBAT} entries across {@code game}.
     *
     * @param game active game, ignored if null
     */
    public static void expireForCombatEnd(Game game) {
        expireWhere(game, (v, e) -> e.duration() == EffectDuration.END_OF_COMBAT);
    }

    /**
     * Expires all {@link EffectDuration#END_OF_TURN} entries across {@code game}.
     *
     * @param game active game, ignored if null
     */
    public static void expireForTurnEnd(Game game) {
        expireWhere(game, (v, e) -> e.duration() == EffectDuration.END_OF_TURN);
    }

    /**
     * Expires {@link EffectDuration#UNTIL_SOURCE_NEXT_UNLOCK} entries applied by
     * {@code unlockingPlayerId} and {@link EffectDuration#UNTIL_TARGET_NEXT_UNLOCK} entries on
     * minions controlled by {@code unlockingPlayerId}.
     *
     * @param game              active game, ignored if null
     * @param unlockingPlayerId UUID of the Methuselah whose unlock phase is beginning
     */
    public static void expireForPlayerUnlock(Game game, UUID unlockingPlayerId) {
        if (game == null || unlockingPlayerId == null) {
            return;
        }
        expireWhere(game, (v, e) ->
                (e.duration() == EffectDuration.UNTIL_SOURCE_NEXT_UNLOCK
                        && unlockingPlayerId.equals(e.sourcePlayerId()))
                        || (e.duration() == EffectDuration.UNTIL_TARGET_NEXT_UNLOCK
                        && unlockingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))));
    }

    @FunctionalInterface
    private interface ViewEntryPredicate {
        boolean test(View view, Entry entry);
    }

    private static void expireWhere(Game game, ViewEntryPredicate predicate) {
        if (game == null) {
            return;
        }
        List<View> affected = game.views()
                .filter(v -> v.optionalString(Attributes.TIMED_RESTRICTIONS).isPresent())
                .toList();
        for (View view : affected) {
            prune(view, e -> predicate.test(view, e));
        }
    }

    private static void prune(View minion, Predicate<Entry> shouldRemove) {
        List<Entry> current = entries(minion);
        if (current.isEmpty()) {
            return;
        }
        List<Entry> remaining = new ArrayList<>();
        boolean changed = false;
        for (Entry entry : current) {
            if (shouldRemove.test(entry)) {
                changed = true;
            } else {
                remaining.add(entry);
            }
        }
        if (changed) {
            writeEntries(minion, remaining);
        }
    }

    private static void writeEntries(View minion, List<Entry> list) {
        if (list.isEmpty()) {
            minion.set(Attributes.TIMED_RESTRICTIONS, (String) null);
        } else {
            String serialized = list.stream()
                    .map(Entry::serialize)
                    .reduce((a, b) -> a + ";" + b)
                    .orElse(null);
            minion.set(Attributes.TIMED_RESTRICTIONS, serialized);
        }
    }
}
