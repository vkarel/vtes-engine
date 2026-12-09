package net.vekn.vtes.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Classifies why a Methuselah is drawing or replacing a card from their library.
 * Used by the card draw replacement pipeline to determine which replacement effects
 * and post-draw triggers apply to a given draw.
 */
public enum DrawCause {

    /**
     * Replacing a card that was played from hand.
     */
    CARD_PLAY_REPLACEMENT,

    /**
     * Replacing a card discarded from hand (e.g. during the discard phase).
     */
    DISCARD_REPLACEMENT,

    /**
     * General refill up to effective hand size (e.g. initial hand draw or hand-size increase).
     */
    HAND_SIZE_REFILL,

    /**
     * Explicit library draw outside hand-size replacement (e.g. Dreams of the Sphinx,
     * Fragment of the Book of Nod, Heart of Nizchetus, or extra-draw triggers).
     */
    DIRECT_LIBRARY_DRAW;

    /**
     * Default set of draw causes intercepted by replacement-only effects
     * (i.e. effects worded "when you replace a card").
     */
    public static final Set<DrawCause> DEFAULT_REPLACEMENT_CAUSES = Set.copyOf(
            EnumSet.of(CARD_PLAY_REPLACEMENT, DISCARD_REPLACEMENT, HAND_SIZE_REFILL));

    /**
     * Complete set of all draw causes, used by effects worded
     * "if you would draw a card from your library" (e.g. Black Market Cache, Shilmulo Tarot).
     */
    public static final Set<DrawCause> ALL_CAUSES = Set.copyOf(EnumSet.allOf(DrawCause.class));
}
