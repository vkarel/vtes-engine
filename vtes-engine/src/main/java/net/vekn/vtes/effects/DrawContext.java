package net.vekn.vtes.effects;

import net.vekn.vtes.enums.DrawCause;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Serializable metadata describing a single pending or in-progress library draw or card replacement.
 * Persisted compactly inside {@link net.vekn.vtes.views.PlayerView} attributes so replacement
 * predicates and post-draw triggers know why the draw occurred and which card/minion initiated it.
 *
 * @param cause                reason the draw is occurring, must not be null
 * @param sourceCardId         optional entity UUID of the played or discarded card being replaced
 * @param sourceCardDefId      optional KRCG card definition ID of the card being replaced
 * @param playingMinionId      optional entity UUID of the minion that played the card being replaced
 * @param delayed              whether this replacement was promoted from a delayed replacement window
 * @param usedDisciplines      optional comma-separated discipline codes actually required by the played mode
 * @param playedByActingMinion {@code true} if the card being replaced was played by the acting minion
 *                             of an action (preserved across delayed replacement windows per {@code [PIB 20110718]})
 * @param cancelled            {@code true} if the card play being replaced was canceled before resolution
 *                             (used to suppress self-redraw effects such as {@code Steely Tenacity} per {@code [LSJ 20080630]})
 */
public record DrawContext(
        DrawCause cause,
        UUID sourceCardId,
        String sourceCardDefId,
        UUID playingMinionId,
        boolean delayed,
        String usedDisciplines,
        boolean playedByActingMinion,
        boolean cancelled) {

    /**
     * Validates non-null {@link DrawCause}.
     */
    public DrawContext {
        Objects.requireNonNull(cause, "DrawCause is null");
        usedDisciplines = (usedDisciplines == null || usedDisciplines.isBlank()) ? null : usedDisciplines.trim();
    }

    /**
     * Creates a {@link DrawContext} defaulting {@code cancelled} to {@code false}.
     *
     * @param cause                reason the draw is occurring, must not be null
     * @param sourceCardId         optional entity UUID of the played or discarded card being replaced
     * @param sourceCardDefId      optional KRCG card definition ID of the card being replaced
     * @param playingMinionId      optional entity UUID of the minion that played the card being replaced
     * @param delayed              whether this replacement was promoted from a delayed replacement window
     * @param usedDisciplines      optional comma-separated discipline codes actually required by the played mode
     * @param playedByActingMinion {@code true} if played by the acting minion of an action
     */
    public DrawContext(
            DrawCause cause,
            UUID sourceCardId,
            String sourceCardDefId,
            UUID playingMinionId,
            boolean delayed,
            String usedDisciplines,
            boolean playedByActingMinion) {
        this(cause, sourceCardId, sourceCardDefId, playingMinionId, delayed, usedDisciplines, playedByActingMinion, false);
    }

    /**
     * Creates a {@link DrawContext} defaulting {@code playedByActingMinion} to {@code false}.
     *
     * @param cause           reason the draw is occurring, must not be null
     * @param sourceCardId    optional entity UUID of the played or discarded card being replaced
     * @param sourceCardDefId optional KRCG card definition ID of the card being replaced
     * @param playingMinionId optional entity UUID of the minion that played the card being replaced
     * @param delayed         whether this replacement was promoted from a delayed replacement window
     * @param usedDisciplines optional comma-separated discipline codes actually required by the played mode
     */
    public DrawContext(
            DrawCause cause,
            UUID sourceCardId,
            String sourceCardDefId,
            UUID playingMinionId,
            boolean delayed,
            String usedDisciplines) {
        this(cause, sourceCardId, sourceCardDefId, playingMinionId, delayed, usedDisciplines, false);
    }

    /**
     * Creates a {@link DrawContext} without explicit used-discipline metadata.
     *
     * @param cause           reason the draw is occurring, must not be null
     * @param sourceCardId    optional entity UUID of the played or discarded card being replaced
     * @param sourceCardDefId optional KRCG card definition ID of the card being replaced
     * @param playingMinionId optional entity UUID of the minion that played the card being replaced
     * @param delayed         whether this replacement was promoted from a delayed replacement window
     */
    public DrawContext(DrawCause cause, UUID sourceCardId, String sourceCardDefId, UUID playingMinionId, boolean delayed) {
        this(cause, sourceCardId, sourceCardDefId, playingMinionId, delayed, null);
    }

    /**
     * Creates a non-delayed {@link DrawContext}.
     *
     * @param cause           reason the draw is occurring, must not be null
     * @param sourceCardId    optional entity UUID of the played or discarded card being replaced
     * @param sourceCardDefId optional KRCG card definition ID of the card being replaced
     * @param playingMinionId optional entity UUID of the minion that played the card being replaced
     */
    public DrawContext(DrawCause cause, UUID sourceCardId, String sourceCardDefId, UUID playingMinionId) {
        this(cause, sourceCardId, sourceCardDefId, playingMinionId, false, null);
    }

    /**
     * Returns a copy of this context marked as promoted from a delayed replacement window.
     *
     * @return delayed {@link DrawContext}
     */
    public DrawContext asDelayed() {
        return delayed ? this : new DrawContext(
                cause, sourceCardId, sourceCardDefId, playingMinionId, true, usedDisciplines, playedByActingMinion, cancelled);
    }

    /**
     * Returns a copy of this context marked as replacing a canceled card play.
     *
     * @return canceled {@link DrawContext}
     */
    public DrawContext asCancelled() {
        return cancelled ? this : new DrawContext(
                cause, sourceCardId, sourceCardDefId, playingMinionId, delayed, usedDisciplines, playedByActingMinion, true);
    }

    /**
     * Creates a context for replacing a card played from hand.
     *
     * @param sourceCardId    entity UUID of the played card, may be null
     * @param sourceCardDefId KRCG definition ID of the played card, may be null
     * @param playingMinionId entity UUID of the acting/playing minion, may be null
     * @return a new {@link DrawCause#CARD_PLAY_REPLACEMENT} context
     */
    public static DrawContext cardPlayReplacement(UUID sourceCardId, String sourceCardDefId, UUID playingMinionId) {
        return new DrawContext(DrawCause.CARD_PLAY_REPLACEMENT, sourceCardId, sourceCardDefId, playingMinionId, false, null);
    }

    /**
     * Creates a context for replacing a card played from hand, recording the discipline(s) actually
     * required by the played mode (for triggers such as {@code Yseult} {@code 201492} per
     * {@code [LSJ 20011204-3]}).
     *
     * @param sourceCardId    entity UUID of the played card, may be null
     * @param sourceCardDefId KRCG definition ID of the played card, may be null
     * @param playingMinionId entity UUID of the acting/playing minion, may be null
     * @param usedDisciplines comma-separated discipline codes actually used, may be null
     * @return a new {@link DrawCause#CARD_PLAY_REPLACEMENT} context
     */
    public static DrawContext cardPlayReplacement(
            UUID sourceCardId, String sourceCardDefId, UUID playingMinionId, String usedDisciplines) {
        return new DrawContext(
                DrawCause.CARD_PLAY_REPLACEMENT, sourceCardId, sourceCardDefId, playingMinionId, false, usedDisciplines, false);
    }

    /**
     * Creates a context for replacing a card played from hand, recording both the discipline(s)
     * actually used and whether the playing minion was the acting minion of an action.
     *
     * @param sourceCardId         entity UUID of the played card, may be null
     * @param sourceCardDefId      KRCG definition ID of the played card, may be null
     * @param playingMinionId      entity UUID of the acting/playing minion, may be null
     * @param usedDisciplines      comma-separated discipline codes actually used, may be null
     * @param playedByActingMinion {@code true} if played by the acting minion of an action
     * @return a new {@link DrawCause#CARD_PLAY_REPLACEMENT} context
     */
    public static DrawContext cardPlayReplacement(
            UUID sourceCardId,
            String sourceCardDefId,
            UUID playingMinionId,
            String usedDisciplines,
            boolean playedByActingMinion) {
        return new DrawContext(
                DrawCause.CARD_PLAY_REPLACEMENT,
                sourceCardId,
                sourceCardDefId,
                playingMinionId,
                false,
                usedDisciplines,
                playedByActingMinion);
    }

    /**
     * Creates a context for replacing a card discarded from hand.
     *
     * @param sourceCardId    entity UUID of the discarded card, may be null
     * @param sourceCardDefId KRCG definition ID of the discarded card, may be null
     * @return a new {@link DrawCause#DISCARD_REPLACEMENT} context
     */
    public static DrawContext discardReplacement(UUID sourceCardId, String sourceCardDefId) {
        return new DrawContext(DrawCause.DISCARD_REPLACEMENT, sourceCardId, sourceCardDefId, null);
    }

    /**
     * Creates a context for a generic hand-size refill draw.
     *
     * @return a new {@link DrawCause#HAND_SIZE_REFILL} context
     */
    public static DrawContext handSizeRefill() {
        return new DrawContext(DrawCause.HAND_SIZE_REFILL, null, null, null);
    }

    /**
     * Creates a context for an explicit library draw outside hand-size replacement.
     *
     * @return a new {@link DrawCause#DIRECT_LIBRARY_DRAW} context
     */
    public static DrawContext directLibraryDraw() {
        return new DrawContext(DrawCause.DIRECT_LIBRARY_DRAW, null, null, null);
    }

    /**
     * Returns whether this draw is a card replacement (as opposed to a direct library draw).
     *
     * @return {@code true} if {@link #cause()} is not {@link DrawCause#DIRECT_LIBRARY_DRAW}
     */
    public boolean isReplacement() {
        return cause != DrawCause.DIRECT_LIBRARY_DRAW;
    }

    /**
     * Encodes this context into a compact, serialization-safe string token.
     *
     * @return encoded token
     */
    public String encode() {
        String cardIdStr = sourceCardId != null ? sourceCardId.toString() : "";
        String defIdStr = sourceCardDefId != null ? sourceCardDefId.replace("|", "").replace(";", "") : "";
        String minionIdStr = playingMinionId != null ? playingMinionId.toString() : "";
        String delayedStr = delayed ? "1" : "";
        String discStr = usedDisciplines != null ? usedDisciplines.replace("|", "").replace(";", "") : "";
        if (cancelled) {
            return cause.name() + "|" + cardIdStr + "|" + defIdStr + "|" + minionIdStr + "|" + delayedStr + "|" + discStr
                    + "|" + (playedByActingMinion ? "1" : "") + "|1";
        }
        if (playedByActingMinion) {
            return cause.name() + "|" + cardIdStr + "|" + defIdStr + "|" + minionIdStr + "|" + delayedStr + "|" + discStr + "|1";
        }
        if (!discStr.isEmpty()) {
            return cause.name() + "|" + cardIdStr + "|" + defIdStr + "|" + minionIdStr + "|" + delayedStr + "|" + discStr;
        }
        return delayed
                ? cause.name() + "|" + cardIdStr + "|" + defIdStr + "|" + minionIdStr + "|" + delayedStr
                : cause.name() + "|" + cardIdStr + "|" + defIdStr + "|" + minionIdStr;
    }

    /**
     * Decodes a single {@link DrawContext} from its encoded representation.
     *
     * @param raw encoded string token, may be null or blank
     * @return decoded {@link DrawContext}, or empty if blank or malformed
     */
    public static Optional<DrawContext> decode(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 1 || parts[0].isBlank()) {
            return Optional.empty();
        }
        try {
            DrawCause parsedCause = DrawCause.valueOf(parts[0].trim());
            UUID cardId = parts.length > 1 && !parts[1].isBlank() ? UUID.fromString(parts[1].trim()) : null;
            String defId = parts.length > 2 && !parts[2].isBlank() ? parts[2].trim() : null;
            UUID minionId = parts.length > 3 && !parts[3].isBlank() ? UUID.fromString(parts[3].trim()) : null;
            boolean isDelayed = parts.length > 4 && "1".equals(parts[4].trim());
            String discs = parts.length > 5 && !parts[5].isBlank() ? parts[5].trim() : null;
            boolean acting = parts.length > 6 && "1".equals(parts[6].trim());
            boolean isCancelled = parts.length > 7 && "1".equals(parts[7].trim());
            return Optional.of(new DrawContext(parsedCause, cardId, defId, minionId, isDelayed, discs, acting, isCancelled));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Encodes an ordered list of {@link DrawContext} items into a semicolon-delimited string.
     *
     * @param contexts contexts to encode, may be null or empty
     * @return encoded string, or {@code null} if empty
     */
    public static String encodeList(List<DrawContext> contexts) {
        if (contexts == null || contexts.isEmpty()) {
            return null;
        }
        return contexts.stream()
                .filter(Objects::nonNull)
                .map(DrawContext::encode)
                .collect(Collectors.joining(";"));
    }

    /**
     * Decodes a semicolon-delimited list of {@link DrawContext} items.
     *
     * @param raw encoded string, may be null or blank
     * @return mutable list of decoded contexts in FIFO order
     */
    public static List<DrawContext> decodeList(String raw) {
        List<DrawContext> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(";")) {
            decode(entry).ifPresent(result::add);
        }
        return result;
    }
}
