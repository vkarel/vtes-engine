package net.vekn.vtes.effects.arguments;

/**
 * Canonical option and mode token strings shared across {@link OptionChoiceArgument} prompts
 * and game-action evaluators.
 */
public final class OptionTokens {

    /**
     * Canonical affirmative option token for binary yes/no prompts.
     */
    public static final String YES = "YES";

    /**
     * Canonical negative/decline option token for binary yes/no prompts.
     */
    public static final String NO = "NO";

    /**
     * Option token representing accepting an offer or optional effect.
     */
    public static final String ACCEPT = "ACCEPT";

    /**
     * Option token representing declining an optional effect or prompt.
     */
    public static final String DECLINE = "DECLINE";

    /**
     * Option token representing finishing an iterative choice loop.
     */
    public static final String DONE = "DONE";

    /**
     * Option token representing unlocking a minion or card.
     */
    public static final String UNLOCK = "UNLOCK";

    /**
     * Option token representing locking a minion or card.
     */
    public static final String LOCK = "LOCK";

    /**
     * Option token representing using a card ability or counter.
     */
    public static final String USE = "USE";

    /**
     * Option token representing keeping a card, counter, or resource.
     */
    public static final String KEEP = "KEEP";

    /**
     * Option token representing burning a card, permanent, or resource.
     */
    public static final String BURN = "BURN";

    /**
     * Option token representing paying a cost.
     */
    public static final String PAY = "PAY";

    /**
     * Option token representing adding a counter, blood, or card.
     */
    public static final String ADD = "ADD";

    /**
     * Option token representing gaining blood, pool, or counters.
     */
    public static final String GAIN = "GAIN";

    /**
     * Option token representing drawing one or more cards.
     */
    public static final String DRAW = "DRAW";

    /**
     * Option token representing moving counters, blood, or cards.
     */
    public static final String MOVE = "MOVE";

    /**
     * Option token representing equipping a card.
     */
    public static final String EQUIP = "EQUIP";

    /**
     * Option token representing inflicting or taking damage.
     */
    public static final String DAMAGE = "DAMAGE";

    /**
     * Option token representing bleed or +bleed mode.
     */
    public static final String BLEED = "BLEED";

    /**
     * Option token representing stealth or +stealth mode.
     */
    public static final String STEALTH = "STEALTH";

    /**
     * Option token representing intercept or +intercept mode.
     */
    public static final String INTERCEPT = "INTERCEPT";

    /**
     * Option token representing strength or +strength mode.
     */
    public static final String STRENGTH = "STRENGTH";

    /**
     * Option token representing votes or +votes mode.
     */
    public static final String VOTES = "VOTES";

    /**
     * Option token representing reducing votes (-vote mode).
     */
    public static final String MINUS_VOTE = "MINUS_VOTE";

    /**
     * Option token representing blood as a chosen resource.
     */
    public static final String BLOOD = "BLOOD";

    /**
     * Option token representing pool as a chosen resource.
     */
    public static final String POOL = "POOL";

    /**
     * Option token representing burning blood.
     */
    public static final String BURN_BLOOD = "BURN_BLOOD";

    /**
     * Option token representing burning a vampire.
     */
    public static final String BURN_VAMPIRE = "BURN_VAMPIRE";

    /**
     * Option token representing burning Carter.
     */
    public static final String BURN_CARTER = "BURN_CARTER";

    /**
     * Option token representing committing diablerie.
     */
    public static final String DIABLERIE = "DIABLERIE";

    /**
     * Option token representing making a vampire Anarch.
     */
    public static final String MAKE_ANARCH = "MAKE_ANARCH";

    /**
     * Option token representing keeping a card on top of a deck.
     */
    public static final String KEEP_TOP = "KEEP_TOP";

    /**
     * Option token representing moving a card to the bottom of a deck.
     */
    public static final String MOVE_BOTTOM = "MOVE_BOTTOM";

    /**
     * Option token representing moving a vampire to the ready region.
     */
    public static final String MOVE_TO_READY = "MOVE_TO_READY";

    /**
     * Option token representing assigning damage to Ilomba before its host.
     */
    public static final String ILOMBA_FIRST = "ILOMBA_FIRST";

    /**
     * Option token representing assigning damage to the host before Ilomba.
     */
    public static final String HOST_FIRST = "HOST_FIRST";

    /**
     * Option token representing Rock in rock-paper-scissors prompts.
     */
    public static final String ROCK = "ROCK";

    /**
     * Option token representing Paper in rock-paper-scissors prompts.
     */
    public static final String PAPER = "PAPER";

    /**
     * Option token representing Scissors in rock-paper-scissors prompts.
     */
    public static final String SCISSORS = "SCISSORS";

    private OptionTokens() {
    }
}
