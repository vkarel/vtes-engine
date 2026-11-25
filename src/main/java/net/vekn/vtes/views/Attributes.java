package net.vekn.vtes.views;

/**
 * String constant definitions for all attribute keys used across game entities and views.
 */
public interface Attributes {
    // Base attributes
    /** Attribute key for the owner player UUID. */
    String OWNER = "owner";
    /** Attribute key for the controller player UUID. */
    String CONTROLLER = "controller";
    /** Attribute key for the game region (e.g. HAND, LIBRARY, READY, ASH_HEAP). */
    String REGION = "region";
    /** Attribute key for the card definition ID string. */
    String CARD_ID = "cardId";

    // Card attributes
    /** Attribute key for the zero-based order index of a card within its region. */
    String INDEX = "index";

    // Permanent attributes
    /** Attribute key for the entity UUID that this permanent is attached to. */
    String ATTACHED_TO = "attachedTo";
    /** Attribute key for the play-mode effect level marker (e.g. inferior, superior). */
    String EFFECT_LEVEL = "effectLevel";
    /** Standard effect level marker value indicating inferior play mode. */
    String EFFECT_LEVEL_INFERIOR = "inferior";
    /** Standard effect level marker value indicating superior play mode. */
    String EFFECT_LEVEL_SUPERIOR = "superior";
    /** Attribute key for the current life counters on an ally or retainer. */
    String LIFE = "life";

    // Player attributes
    /** Attribute key for the player's display name. */
    String PLAYER_NAME = "name";
    /** Attribute key for the external client identifier of the player. */
    String PLAYER_EXTERNAL_ID = "playerExternalId";
    /** Attribute key for the player's pool count. */
    String POOL = "pool";
    /** Attribute key for the player's maximum hand size. */
    String HAND_SIZE = "handSize";
    /** Attribute key for the prey player UUID. */
    String PREY = "prey";
    /** Attribute key for the predator player UUID. */
    String PREDATOR = "predator";
    /** Attribute key for the player's accumulated victory points. */
    String VICTORY_POINTS = "victoryPoints";
    /** Attribute key for the player's remaining transfers during the influence phase. */
    String TRANSFERS = "transfers";
    /** Attribute key indicating whether the player has been ousted from the game. */
    String OUSTED = "ousted";

    // Game attributes
    /** Attribute key for the current round number. */
    String ROUND = "ROUND";
    /** Attribute key for the currently active player UUID. */
    String ACTIVE_PLAYER = "activePlayer";
    /** Attribute key for the current turn phase. */
    String PHASE = "phase";
    /** Attribute key for the current game window. */
    String GAME_WINDOW = "gameWindow";
    /** Attribute key for the active game action UUID. */
    String GAME_ACTION = "gameAction";
    /** Attribute key for the player UUID holding priority in the current window. */
    String PRIORITY_PLAYER = "priorityPlayer";
    /** Attribute key for the previous game window before opening a temporary window. */
    String PREVIOUS_GAME_WINDOW = "previousGameWindow";
    /** Attribute key for the currently ongoing minion action UUID. */
    String CURRENT_ACTION = "currentAction";
    /** Attribute key for the currently active referendum UUID. */
    String CURRENT_REFERENDUM = "currentReferendum";
    /** Attribute key for the Methuselah UUID currently controlling The Edge. */
    String EDGE_HOLDER = "edgeHolder";
    /** Attribute key indicating whether The Edge unlock-phase +1 pool bonus was already used this unlock phase. */
    String EDGE_UNLOCK_USED = "edgeUnlockUsed";

    // GameAction attributes
    /** Attribute key for the parent game action UUID in a nested action stack. */
    String PARENT = "parent";
    /** Attribute key for the provider entity UUID supplying or backing a game action. */
    String PROVIDER = "provider";
    /** Attribute key for the acting minion UUID. */
    String ACTING_MINION = "actingMinion";
    /** Attribute key for the general target entity UUID. */
    String TARGET = "target";
    /** Attribute key for the target player UUID. */
    String TARGET_PLAYER = "targetPlayer";
    /** Attribute key for the target minion UUID. */
    String TARGET_MINION = "targetMinion";
    /** Attribute key for the target card entity UUID. */
    String TARGET_CARD = "targetCard";
    /** Attribute key for the game action definition ID string. */
    String GAME_ACTION_ID = "gameActionId";
    /** Attribute key for the current action lifecycle state. */
    String ACTION_STATE = "actionState";
    /** Attribute key for the current argument index being gathered. */
    String CURRENT_ARGUMENT_INDEX = "currentArgumentIndex";
    /** Attribute key for the stealth modifier value. */
    String STEALTH = "stealth";
    /** Attribute key for the intercept modifier value. */
    String INTERCEPT = "intercept";
    /** Attribute key for the bleed amount. */
    String BLEED_AMOUNT = "bleedAmount";
    /** Attribute key for the transfer or general quantity amount. */
    String AMOUNT = "amount";
    /** Attribute key for the subject entity UUID performing or affected by an action. */
    String SUBJECT = "subject";
    /** Attribute key for the damage amount. */
    String DAMAGE = "damage";
    /** Attribute key for the blood cost. */
    String BLOOD_COST = "bloodCost";
    /** Attribute key for the pool cost. */
    String POOL_COST = "poolCost";

    // Action & ActionEffect attributes
    /** Attribute key for the {@link net.vekn.vtes.effects.ActionDefinition} identifier on an ongoing action. */
    String ACTION_DEFINITION_ID = "actionDefinitionId";
    /** Attribute key for the {@link net.vekn.vtes.effects.ActionEffectDefinition} identifier on an attached effect. */
    String ACTION_EFFECT_DEFINITION_ID = "actionEffectDefinitionId";
    /** Attribute key for the physical source card entity UUID backing an action or effect. */
    String SOURCE_CARD = "sourceCard";
    /** Attribute key for the acting Methuselah player UUID at action declaration time. */
    String ACTING_PLAYER = "actingPlayer";
    /** Attribute key for the comma-separated argument names captured on an action. */
    String ARGUMENTS = "arguments";
    /** Attribute key for the semantic kind of an ongoing minion action. */
    String ACTION_KIND = "actionKind";
    /** Attribute key indicating whether an action is directed at another Methuselah. */
    String DIRECTED = "directed";
    /** Attribute key for the current step of an ongoing minion action. */
    String ACTION_STEP = "actionStep";
    /** Attribute key for the resolved outcome of a minion action. */
    String ACTION_OUTCOME = "actionOutcome";
    /** Attribute key for the currently blocking minion UUID. */
    String BLOCKING_MINION = "blockingMinion";
    /** Attribute key for the monotonic block attempt counter of an action or reaction effect. */
    String BLOCK_ATTEMPT = "blockAttempt";
    /** Attribute key for comma-separated UUIDs of minions that failed or ceased blocking in the current target cycle. */
    String ATTEMPTED_BLOCKERS = "attemptedBlockers";
    /** Attribute key for comma-separated Methuselah UUIDs eligible to attempt blocks in order. */
    String BLOCKING_ORDER = "blockingOrder";
    /** Attribute key for comma-separated Methuselah UUIDs that have permanently declined to block in the current blocking cycle. */
    String DECLINED_BLOCK_PLAYERS = "declinedBlockPlayers";
    /** Attribute key for the Methuselah UUID currently invited to block or respond. */
    String CURRENT_BLOCKING_PLAYER = "currentBlockingPlayer";
    /** Attribute key for the Methuselah UUID currently holding action impulse. */
    String IMPULSE_PLAYER = "impulsePlayer";
    /** Attribute key for the number of consecutive impulse passes in the current action step. */
    String CONSECUTIVE_PASSES = "consecutivePasses";
    /** Attribute key for the monotonic sequence counter ordering attached action effects. */
    String EFFECT_SEQUENCE = "effectSequence";
    /** Attribute key classifying an attached action effect as MODIFIER or REACTION. */
    String EFFECT_KIND = "effectKind";
    /** Attribute key for the player UUID who played an attached action effect. */
    String EFFECT_PLAYER = "effectPlayer";
    /** Attribute key for the hunt blood gain amount. */
    String HUNT_AMOUNT = "huntAmount";
    /** Attribute key indicating that an attached action effect counts toward the once-per-action limited bleed modifier limit. */
    String LIMITED_BLEED = "limitedBleed";

    // Vote & Referendum attributes
    /** Attribute key for flat bonus votes granted to or possessed by a minion, player, or attached action effect. */
    String VOTES = "votes";
    /** Attribute key for the {@link net.vekn.vtes.effects.ReferendumDefinition} identifier on a referendum. */
    String REFERENDUM_DEFINITION_ID = "referendumDefinitionId";
    /** Attribute key for the Methuselah player UUID who called the referendum. */
    String CALLING_PLAYER = "callingPlayer";
    /** Attribute key for the minion UUID that called the referendum, if any. */
    String CALLING_MINION = "callingMinion";
    /** Attribute key for the parent ongoing minion {@link ActionView} UUID associated with a referendum or terms action. */
    String ACTION = "action";
    /** Attribute key for the current lifecycle state of an ongoing referendum. */
    String REFERENDUM_STATE = "referendumState";
    /** Attribute key for the resolved outcome of a referendum. */
    String REFERENDUM_OUTCOME = "referendumOutcome";
    /** Attribute key for total cast votes in favor (excluding the Priscus block). */
    String VOTES_FOR = "votesFor";
    /** Attribute key for total cast votes against (excluding the Priscus block). */
    String VOTES_AGAINST = "votesAgainst";
    /** Attribute key for total Priscus sub-referendum ballots cast in favor. */
    String BALLOTS_FOR = "ballotsFor";
    /** Attribute key for total Priscus sub-referendum ballots cast against. */
    String BALLOTS_AGAINST = "ballotsAgainst";
    /** Attribute key for the margin by which a passed referendum exceeded opposition votes. */
    String PASSED_BY = "passedBy";
    /** Attribute key indicating whether The Edge has been burned to cast a vote during the referendum. */
    String EDGE_BURNED = "edgeBurned";
    /** Attribute key storing serialized cast-vote entries for a referendum. */
    String CAST_VOTES = "castVotes";
    /** Attribute key storing serialized Priscus ballot entries for a referendum. */
    String CAST_BALLOTS = "castBallots";
    /** Attribute key storing comma-separated UUIDs of minions forced to abstain in a referendum. */
    String ABSTAINING_MINIONS = "abstainingMinions";
    /** Attribute key storing serialized allocation pairs ({@code "<uuid>=<amount>,..."}) for referendum terms or modifiers. */
    String ALLOCATIONS = "allocations";

    // Minion attributes
    /** Attribute key for the minion's current blood counters. */
    String BLOOD = "blood";
    /** Attribute key for the vampire's capacity. */
    String CAPACITY = "capacity";
    /** Attribute key for the locked/tapped boolean flag. */
    String LOCKED = "locked";
    /** Attribute key for remaining master action counters. */
    String MASTER_ACTIONS = "masterActions";
    /** Attribute key for the vampire's clan. */
    String CLAN = "clan";
    /** Attribute key for the minion's sect. */
    String SECT = "sect";
    /** Attribute key for the vampire's title. */
    String TITLE = "title";
    /** Attribute key for the contested state boolean flag. */
    String CONTESTED = "contested";
}
