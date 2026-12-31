package net.vekn.vtes.views;

import net.vekn.vtes.enums.MarkerLifetime;

/**
 * String constant definitions for all attribute keys used across game entities and views.
 */
public interface Attributes {
    // Base attributes
    /**
     * Attribute key for the owner player UUID.
     */
    String OWNER = "owner";
    /**
     * Attribute key for the controller player UUID.
     */
    String CONTROLLER = "controller";
    /**
     * Attribute key for the game region (e.g. HAND, LIBRARY, READY, ASH_HEAP).
     */
    String REGION = "region";
    /**
     * Attribute key for the card definition ID string.
     */
    String CARD_ID = "cardId";

    // Card attributes
    /**
     * Attribute key for the zero-based order index of a card within its region.
     */
    String INDEX = "index";

    // Permanent attributes
    /**
     * Attribute key for the entity UUID that this permanent is attached to.
     */
    String ATTACHED_TO = "attachedTo";
    /**
     * Attribute key for the play-mode effect level marker (e.g. inferior, superior).
     */
    String EFFECT_LEVEL = "effectLevel";
    /**
     * Standard effect level marker value indicating inferior play mode.
     */
    String EFFECT_LEVEL_INFERIOR = "inferior";
    /**
     * Standard effect level marker value indicating superior play mode.
     */
    String EFFECT_LEVEL_SUPERIOR = "superior";
    /**
     * Attribute key for comma-separated 3-letter discipline codes chosen for a played card mode (e.g. {@code dom} or {@code DOM,FOR}).
     */
    String EFFECT_DISCIPLINES = "effectDisciplines";
    /**
     * Attribute key for the current life counters on an ally or retainer.
     */
    String LIFE = "life";

    // Player attributes
    /**
     * Attribute key for the player's display name.
     */
    String PLAYER_NAME = "name";
    /**
     * Attribute key for the external client identifier of the player.
     */
    String PLAYER_EXTERNAL_ID = "playerExternalId";
    /**
     * Attribute key for the player's pool count.
     */
    String POOL = "pool";
    /**
     * Attribute key for the player's maximum hand size.
     */
    String HAND_SIZE = "handSize";
    /**
     * Attribute key for the prey player UUID.
     */
    String PREY = "prey";
    /**
     * Attribute key for the predator player UUID.
     */
    String PREDATOR = "predator";
    /**
     * Attribute key for the player's accumulated victory points.
     */
    String VICTORY_POINTS = "victoryPoints";
    /**
     * Attribute key for the player's remaining transfers during the influence phase.
     */
    String TRANSFERS = "transfers";
    /**
     * Attribute key for the player's remaining discard phase actions during the discard phase.
     */
    String DISCARD_ACTIONS = "discardActions";
    /**
     * Attribute key indicating whether the player has been ousted from the game.
     */
    String OUSTED = "ousted";

    // Game attributes
    /**
     * Attribute key for the current round number.
     */
    String ROUND = "round";
    /**
     * Attribute key for the currently active player UUID.
     */
    String ACTIVE_PLAYER = "activePlayer";
    /**
     * Attribute key for the current turn phase.
     */
    String PHASE = "phase";
    /**
     * Attribute key for the current game window.
     */
    String GAME_WINDOW = "gameWindow";
    /**
     * Attribute key for the active game action UUID.
     */
    String GAME_ACTION = "gameAction";
    /**
     * Attribute key for the player UUID holding priority in the current window.
     */
    String PRIORITY_PLAYER = "priorityPlayer";
    /**
     * Attribute key for the previous game window before opening a temporary window.
     */
    String PREVIOUS_GAME_WINDOW = "previousGameWindow";
    /**
     * Attribute key for the currently ongoing minion action UUID.
     */
    String CURRENT_ACTION = "currentAction";
    /**
     * Attribute key for the currently active referendum UUID.
     */
    String CURRENT_REFERENDUM = "currentReferendum";
    /**
     * Attribute key for the currently active combat UUID.
     */
    String CURRENT_COMBAT = "currentCombat";
    /**
     * Attribute key for the monotonic outbound message sequence counter.
     */
    String MESSAGE_SEQUENCE = "messageSequence";
    /**
     * Attribute key for the Methuselah UUID currently controlling The Edge.
     */
    String EDGE_HOLDER = "edgeHolder";
    /**
     * Attribute key indicating whether The Edge unlock-phase +1 pool bonus was already used this unlock phase.
     */
    String EDGE_UNLOCK_USED = "edgeUnlockUsed";
    /**
     * Attribute key for the number of transfers to grant on the next influence phase (ramps from 1 to 4).
     */
    String NEXT_INFLUENCE_TRANSFERS = "nextInfluenceTransfers";
    /**
     * Attribute key for the {@code GameMode} ruleset variant of the match.
     */
    String GAME_MODE = "gameMode";
    /**
     * Attribute key for the optional human-readable name assigned to a match.
     */
    String GAME_NAME = "gameName";

    // GameAction attributes
    /**
     * Attribute key for the parent game action UUID in a nested action stack.
     */
    String PARENT = "parent";
    /**
     * Attribute key for the provider entity UUID supplying or backing a game action.
     */
    String PROVIDER = "provider";
    /**
     * Attribute key for the acting minion UUID.
     */
    String ACTING_MINION = "actingMinion";
    /**
     * Attribute key for the general target entity UUID.
     */
    String TARGET = "target";
    /**
     * Attribute key for the target player UUID.
     */
    String TARGET_PLAYER = "targetPlayer";
    /**
     * Attribute key for the target minion UUID.
     */
    String TARGET_MINION = "targetMinion";
    /**
     * Attribute key for the target card entity UUID.
     */
    String TARGET_CARD = "targetCard";
    /**
     * Attribute key for the game action definition ID string.
     */
    String GAME_ACTION_ID = "gameActionId";
    /**
     * Attribute key for the current action lifecycle state.
     */
    String ACTION_STATE = "actionState";
    /**
     * Attribute key for the current argument index being gathered.
     */
    String CURRENT_ARGUMENT_INDEX = "currentArgumentIndex";
    /**
     * Attribute key storing JSON-serialized {@code ArgumentPromptSpec} for the active prompt.
     */
    String ARGUMENT_PROMPT_SPEC = "argumentPromptSpec";
    /**
     * Attribute key storing the entity UUID of the player prompted for the current argument.
     */
    String ARGUMENT_PROMPT_PLAYER = "argumentPromptPlayer";
    /**
     * Attribute key for the stealth modifier value.
     */
    String STEALTH = "stealth";
    /**
     * Attribute key for the intercept modifier value.
     */
    String INTERCEPT = "intercept";
    /**
     * Attribute key for the bleed amount.
     */
    String BLEED_AMOUNT = "bleedAmount";
    /**
     * Attribute key for the number of conviction counters on an Imbued minion.
     */
    String CONVICTION = "conviction";
    /**
     * Attribute key for the transfer or general quantity amount.
     */
    String AMOUNT = "amount";
    /**
     * Attribute key for the subject entity UUID performing or affected by an action.
     */
    String SUBJECT = "subject";
    /**
     * Attribute key for the damage amount.
     */
    String DAMAGE = "damage";
    /**
     * Attribute key for the blood cost.
     */
    String BLOOD_COST = "bloodCost";
    /**
     * Attribute key for the pool cost.
     */
    String POOL_COST = "poolCost";

    // Action & ActionEffect attributes
    /**
     * Attribute key for the {@link net.vekn.vtes.effects.definitions.ActionDefinition} identifier on an ongoing action.
     */
    String ACTION_DEFINITION_ID = "actionDefinitionId";
    /**
     * Attribute key for the {@link net.vekn.vtes.effects.definitions.ActionEffectDefinition} identifier on an attached effect.
     */
    String ACTION_EFFECT_DEFINITION_ID = "actionEffectDefinitionId";
    /**
     * Attribute key for the physical source card entity UUID backing an action or effect.
     */
    String SOURCE_CARD = "sourceCard";
    /**
     * Attribute key for the acting Methuselah player UUID at action declaration time.
     */
    String ACTING_PLAYER = "actingPlayer";
    /**
     * Attribute key for the comma-separated argument names captured on an action.
     */
    String ARGUMENTS = "arguments";
    /**
     * Attribute key for the semantic kind of an ongoing minion action.
     */
    String ACTION_KIND = "actionKind";
    /**
     * Attribute key indicating whether an action is directed at another Methuselah.
     */
    String DIRECTED = "directed";
    /**
     * Attribute key for the current step of an ongoing minion action.
     */
    String ACTION_STEP = "actionStep";
    /**
     * Attribute key for the resolved outcome of a minion action.
     */
    String ACTION_OUTCOME = "actionOutcome";
    /**
     * Attribute key for the currently blocking minion UUID.
     */
    String BLOCKING_MINION = "blockingMinion";
    /**
     * Attribute key for the monotonic block attempt counter of an action or reaction effect.
     */
    String BLOCK_ATTEMPT = "blockAttempt";
    /**
     * Attribute key for comma-separated UUIDs of minions that failed or ceased blocking in the current target cycle.
     */
    String ATTEMPTED_BLOCKERS = "attemptedBlockers";
    /**
     * Attribute key for comma-separated Methuselah UUIDs eligible to attempt blocks in order.
     */
    String BLOCKING_ORDER = "blockingOrder";
    /**
     * Attribute key for comma-separated Methuselah UUIDs that have permanently declined to block in the current blocking cycle.
     */
    String DECLINED_BLOCK_PLAYERS = "declinedBlockPlayers";
    /**
     * Attribute key for the Methuselah UUID currently invited to block or respond.
     */
    String CURRENT_BLOCKING_PLAYER = "currentBlockingPlayer";
    /**
     * Attribute key for the Methuselah UUID currently holding action impulse.
     */
    String IMPULSE_PLAYER = "impulsePlayer";
    /**
     * Attribute key for the number of consecutive impulse passes in the current action step.
     */
    String CONSECUTIVE_PASSES = "consecutivePasses";
    /**
     * Attribute key for the monotonic sequence counter ordering attached action effects.
     */
    String EFFECT_SEQUENCE = "effectSequence";
    /**
     * Attribute key classifying an attached action effect as MODIFIER or REACTION.
     */
    String EFFECT_KIND = "effectKind";
    /**
     * Attribute key for the player UUID who played an attached action effect.
     */
    String EFFECT_PLAYER = "effectPlayer";
    /**
     * Attribute key for the hunt blood gain amount.
     */
    String HUNT_AMOUNT = "huntAmount";
    /**
     * Attribute key indicating that an attached action effect counts toward the once-per-action limited bleed modifier limit.
     */
    String LIMITED_BLEED = "limitedBleed";

    // Vote & Referendum attributes
    /**
     * Attribute key for flat bonus votes granted to or possessed by a minion, player, or attached action effect.
     */
    String VOTES = "votes";
    /**
     * Attribute key for the {@link net.vekn.vtes.effects.definitions.ReferendumDefinition} identifier on a referendum.
     */
    String REFERENDUM_DEFINITION_ID = "referendumDefinitionId";
    /**
     * Attribute key for the Methuselah player UUID who called the referendum.
     */
    String CALLING_PLAYER = "callingPlayer";
    /**
     * Attribute key for the minion UUID that called the referendum, if any.
     */
    String CALLING_MINION = "callingMinion";
    /**
     * Attribute key for the parent ongoing minion {@link ActionView} UUID associated with a referendum or terms action.
     */
    String ACTION = "action";
    /**
     * Attribute key for the current lifecycle state of an ongoing referendum.
     */
    String REFERENDUM_STATE = "referendumState";
    /**
     * Attribute key for the resolved outcome of a referendum.
     */
    String REFERENDUM_OUTCOME = "referendumOutcome";
    /**
     * Attribute key for total cast votes in favor (excluding the Priscus block).
     */
    String VOTES_FOR = "votesFor";
    /**
     * Attribute key for total cast votes against (excluding the Priscus block).
     */
    String VOTES_AGAINST = "votesAgainst";
    /**
     * Attribute key for total Priscus sub-referendum ballots cast in favor.
     */
    String BALLOTS_FOR = "ballotsFor";
    /**
     * Attribute key for total Priscus sub-referendum ballots cast against.
     */
    String BALLOTS_AGAINST = "ballotsAgainst";
    /**
     * Attribute key for the margin by which a passed referendum exceeded opposition votes.
     */
    String PASSED_BY = "passedBy";
    /**
     * Attribute key indicating whether The Edge has been burned to cast a vote during the referendum.
     */
    String EDGE_BURNED = "edgeBurned";
    /**
     * Attribute key storing serialized cast-vote entries for a referendum.
     */
    String CAST_VOTES = "castVotes";
    /**
     * Attribute key storing serialized Priscus ballot entries for a referendum.
     */
    String CAST_BALLOTS = "castBallots";
    /**
     * Attribute key storing comma-separated UUIDs of minions forced to abstain in a referendum.
     */
    String ABSTAINING_MINIONS = "abstainingMinions";
    /**
     * Attribute key storing serialized allocation pairs ({@code "<uuid>=<amount>,..."}) for referendum terms or modifiers.
     */
    String ALLOCATIONS = "allocations";
    /**
     * Attribute key storing the chosen {@code FOR}/{@code AGAINST} side for referendum vote/ballot actions.
     */
    String VOTE_SIDE = "voteSide";

    // Minion attributes
    /**
     * Attribute key for the minion's current blood counters.
     */
    String BLOOD = "blood";
    /**
     * Attribute key for the minion's evaluated combat strength.
     */
    String STRENGTH = "strength";
    /**
     * Attribute key for the vampire's capacity.
     */
    String CAPACITY = "capacity";
    /**
     * Attribute key for the locked/tapped boolean flag.
     */
    String LOCKED = "locked";
    /**
     * Attribute key for remaining master action counters.
     */
    String MASTER_ACTIONS = "masterActions";
    /**
     * Attribute key for the vampire's clan.
     */
    String CLAN = "clan";
    /**
     * Attribute key for the minion's sect.
     */
    String SECT = "sect";
    /**
     * Attribute key for the vampire's title.
     */
    String TITLE = "title";
    /**
     * Attribute key for the contested state boolean flag.
     */
    String CONTESTED = "contested";
    /**
     * Temporary counter on a vampire marking that it has gained blood from a hunting ground this unlock phase.
     */
    String HUNTING_GROUND_BLOOD_GAINED = MarkerLifetime.UNLOCK_PHASE_END.key("huntingGroundBloodGained");
    /**
     * Temporary counter on an in-play hunting ground tracking activations during the current unlock phase.
     */
    String HUNTING_GROUND_USED = MarkerLifetime.UNLOCK_PHASE_END.key("huntingGroundUsed");

    // Combat & CombatEffect attributes
    /**
     * Attribute key for the defending minion UUID in an ongoing combat.
     */
    String DEFENDING_MINION = "defendingMinion";
    /**
     * Attribute key for the defending Methuselah player UUID in an ongoing combat.
     */
    String DEFENDING_PLAYER = "defendingPlayer";
    /**
     * Attribute key for the current 1-based combat round counter.
     */
    String COMBAT_ROUND = "combatRound";
    /**
     * Attribute key for the current {@link net.vekn.vtes.enums.CombatStep} of an ongoing combat.
     */
    String COMBAT_STEP = "combatStep";
    /**
     * Attribute key for the current {@link net.vekn.vtes.enums.CombatRange} of the combat round.
     */
    String COMBAT_RANGE = "combatRange";
    /**
     * Attribute key for the 0-based strike pass index within a round ({@code 0} standard, {@code 1+} additional).
     */
    String STRIKE_PASS = "strikePass";
    /**
     * Attribute key indicating whether the net press state causes combat to continue into another round.
     */
    String PRESS_CONTINUES = "pressContinues";
    /**
     * Attribute key indicating whether combat was terminated by a Strike: Combat Ends effect.
     */
    String COMBAT_ENDED_BY_STRIKE = "combatEndedByStrike";
    /**
     * Attribute key for remaining additional strikes granted to the acting minion this round.
     */
    String ACTING_ADDITIONAL_STRIKES = "actingAdditionalStrikes";
    /**
     * Attribute key for remaining additional strikes granted to the defending minion this round.
     */
    String DEFENDING_ADDITIONAL_STRIKES = "defendingAdditionalStrikes";
    /**
     * Attribute key for total additional strikes gained by the acting minion in the current round.
     */
    String ACTING_ADDITIONAL_STRIKES_GAINED_ROUND = "actingAdditionalStrikesGainedRound";
    /**
     * Attribute key for total additional strikes gained by the defending minion in the current round.
     */
    String DEFENDING_ADDITIONAL_STRIKES_GAINED_ROUND = "defendingAdditionalStrikesGainedRound";
    /**
     * Attribute key indicating whether the acting minion has already used a limited additional strike this round.
     */
    String ACTING_LIMITED_ADDITIONAL_STRIKE_USED = "actingLimitedAdditionalStrikeUsed";
    /**
     * Attribute key indicating whether the defending minion has already used a limited additional strike this round.
     */
    String DEFENDING_LIMITED_ADDITIONAL_STRIKE_USED = "defendingLimitedAdditionalStrikeUsed";
    /**
     * Attribute key indicating whether the acting minion's weapon strikes inflict no damage this round.
     */
    String ACTING_WEAPON_DAMAGE_SUPPRESSED_ROUND = "actingWeaponDamageSuppressedRound";
    /**
     * Attribute key indicating whether the defending minion's weapon strikes inflict no damage this round.
     */
    String DEFENDING_WEAPON_DAMAGE_SUPPRESSED_ROUND = "defendingWeaponDamageSuppressedRound";
    /**
     * Attribute key for the weapon or combat-effect UUID whose maneuver committed the acting minion's initial strike this round.
     */
    String ACTING_COMMITTED_STRIKE_SOURCE = "actingCommittedStrikeSource";
    /**
     * Attribute key for the weapon or combat-effect UUID whose maneuver committed the defending minion's initial strike this round.
     */
    String DEFENDING_COMMITTED_STRIKE_SOURCE = "defendingCommittedStrikeSource";
    /**
     * Attribute key on {@code CombatView} indicating whether this combat originated from a successful block.
     */
    String COMBAT_FROM_BLOCK = "combatFromBlock";
    /**
     * Attribute key on {@code CombatView} indicating that range was explicitly set before Determine Range this round.
     */
    String RANGE_SET_THIS_ROUND = "rangeSetThisRound";
    /**
     * Comma-separated UUIDs of Sniper Rifle cards equipped on the blocking minion at the time the block combat began.
     */
    String SNIPER_RIFLE_ELIGIBLE = "sniperRifleEligible";
    /**
     * Attribute key on {@code GameView} marking that a Flaming Candle has already been played or equipped this game.
     */
    String FLAMING_CANDLE_EQUIPPED = "flamingCandleEquipped";
    /**
     * Attribute key on a library card that has entered play as a vampire (e.g. Childe of the Revolution, The Embrace).
     */
    String BECAME_VAMPIRE = "becameVampire";
    /**
     * Attribute key on {@code GameView} marking that a Giant's Blood has already been played this game.
     */
    String GIANTS_BLOOD_PLAYED = "giantsBloodPlayed";
    /**
     * Attribute key on {@code GameView} marking that an Open War has already been played this game.
     */
    String OPEN_WAR_PLAYED = "openWarPlayed";
    /**
     * Attribute key indicating whether frenzy cards cannot be used on the acting minion this combat.
     */
    String ACTING_FRENZY_BLOCKED = "actingFrenzyBlocked";
    /**
     * Attribute key indicating whether frenzy cards cannot be used on the defending minion this combat.
     */
    String DEFENDING_FRENZY_BLOCKED = "defendingFrenzyBlocked";
    /**
     * Evaluated boolean attribute indicating a minion is immune to frenzy cards (vampire innate, equipment, path, etc.).
     */
    String FRENZY_IMMUNE = "frenzyImmune";
    /**
     * Attribute key for additive hand-strike damage bonus granted by combat effects (e.g. Rage of Apedemak).
     */
    String HAND_STRIKE_DAMAGE_BONUS = "handStrikeDamageBonus";
    /**
     * Attribute key indicating that a vampire cannot perform the hunt action (e.g. Pulled Fangs).
     */
    String CANNOT_HUNT = "cannotHunt";
    /**
     * Argument attribute key for the integer number of blood to burn (e.g. Martyr's Resilience, Contraband).
     */
    String BLOOD_TO_BURN = "bloodToBurn";
    /**
     * Argument attribute key for the chosen equipment card UUID (e.g. Contraband).
     */
    String EQUIPMENT_CARD = "equipmentCard";
    /**
     * Attribute key for the winning Methuselah player UUID once the game resolves.
     */
    String WINNER = "winner";
    /**
     * Argument attribute key for the Path of Enlightenment chosen during Sabbat influence.
     */
    String CHOSEN_PATH = "chosenPath";
    /**
     * Attribute key for the monotonic damage packet sequence counter within a combat.
     */
    String DAMAGE_SEQUENCE = "damageSequence";
    /**
     * Attribute key indicating whether the acting minion's resolving strike is a dodge.
     */
    String ACTING_DODGED = "actingDodged";
    /**
     * Attribute key indicating whether the defending minion's resolving strike is a dodge.
     */
    String DEFENDING_DODGED = "defendingDodged";
    /**
     * Attribute key for blood lost specifically to damage by the acting vampire in the current round.
     */
    String ACTING_BLOOD_LOST_TO_DAMAGE_ROUND = "actingBloodLostToDamageRound";
    /**
     * Attribute key for blood lost specifically to damage by the defending vampire in the current round.
     */
    String DEFENDING_BLOOD_LOST_TO_DAMAGE_ROUND = "defendingBloodLostToDamageRound";
    /**
     * Attribute key on {@code CombatView} indicating the acting vampire's torpor is deferred until combat ends ({@code Undead Persistence [for]}).
     */
    String ACTING_UNDEAD_PERSISTENCE = "actingUndeadPersistence";
    /**
     * Attribute key on {@code CombatView} indicating the defending vampire's torpor is deferred until combat ends ({@code Undead Persistence [for]}).
     */
    String DEFENDING_UNDEAD_PERSISTENCE = "defendingUndeadPersistence";
    /**
     * Attribute key on {@code CombatView} storing the {@code CombatStep} interrupted when a combatant became due for torpor.
     */
    String TORPOR_INTERRUPTED_STEP = "torporInterruptedStep";
    /**
     * Attribute key on {@code CombatView} marking whether at least one card was played during the current combat round.
     */
    String CARD_PLAYED_THIS_ROUND = "cardPlayedThisRound";
    /**
     * Attribute key on {@code CombatView} counting consecutive completed combat rounds with no cards played.
     */
    String ROUNDS_WITHOUT_CARD_PLAYED = "roundsWithoutCardPlayed";
    /**
     * Attribute key on {@code CombatView} storing a diablerist UUID awaiting a post-combat Blood Hunt referendum from {@code Amaranth}.
     */
    String AMARANTH_BLOOD_HUNT_DIABLERIST = "amaranthBloodHuntDiablerist";
    /**
     * Optional victim UUID stored on {@code CombatView} for a deferred Amaranth Blood Hunt.
     */
    String AMARANTH_BLOOD_HUNT_VICTIM = "amaranthBloodHuntVictim";
    /**
     * Evaluated integer attribute ({@code > 0}) indicating a minion does not unlock as normal during its next unlock phase after a successful hunt (e.g. {@code Eddie Gaines}).
     */
    String SKIP_UNLOCK_AFTER_HUNT = "skipUnlockAfterHunt";
    /**
     * Attribute key on a minion indicating it skips normal unlocking during its controller's next unlock phase.
     */
    String SKIP_NEXT_UNLOCK = "skipNextUnlock";
    /**
     * Attribute key recording the entity UUID of the most recently revealed hand card (e.g. {@code Gerard Rafin}).
     */
    String LAST_REVEALED_CARD = "lastRevealedCard";
    /**
     * Evaluated integer attribute ({@code > 0}) granting First Strike when striking with a gun (e.g. {@code Ruth McGinley}).
     */
    String GUN_FIRST_STRIKE = "gunFirstStrike";
    /**
     * Evaluated integer attribute ({@code > 0}) indicating Contracts cannot be placed on this vampire (e.g. {@code Iliana}).
     */
    String CONTRACTS_FORBIDDEN = "contractsForbidden";
    /**
     * Evaluated integer attribute granting bonus influence-phase transfers when this permanent is ready or in play at the start of its controller's influence phase (e.g. {@code Ingrid Rossler}, {@code Information Highway}).
     */
    String INFLUENCE_BONUS_TRANSFERS = "influenceBonusTransfers";
    /**
     * Attribute key on {@code CombatView} storing the opposing minion UUID scheduled to burn 1 blood/life after combat ends ({@code Oubliette [OBT]}).
     */
    String OUBLIETTE_PENDING_TARGET = "oubliettePendingTarget";
    /**
     * Attribute key on a {@code CombatEffectView} marking that {@code Inner Essence}'s once-per-combat {@code -1} blood combat card discount is still available.
     */
    String INNER_ESSENCE_DISCOUNT_READY = "innerEssenceDiscountReady";
    /**
     * Attribute key on an equipped {@code Molotov Cocktail} recording the combat round in which it was put in play.
     */
    String MOLOTOV_EQUIPPED_ROUND = "molotovEquippedRound";
    /**
     * Attribute key for total unprevented damage inflicted on the acting minion in the current round.
     */
    String ACTING_DAMAGE_INFLICTED_ROUND = "actingDamageInflictedRound";
    /**
     * Attribute key for total unprevented damage inflicted on the defending minion in the current round.
     */
    String DEFENDING_DAMAGE_INFLICTED_ROUND = "defendingDamageInflictedRound";
    /**
     * Attribute key for total unprevented damage inflicted on the acting minion in the previous round.
     */
    String ACTING_DAMAGE_INFLICTED_PREV_ROUND = "actingDamageInflictedPrevRound";
    /**
     * Attribute key for total unprevented damage inflicted on the defending minion in the previous round.
     */
    String DEFENDING_DAMAGE_INFLICTED_PREV_ROUND = "defendingDamageInflictedPrevRound";
    /**
     * Attribute key indicating whether the suspended parent action resumes unblocked when combat ends.
     */
    String CONTINUE_ACTION_AFTER_COMBAT = "continueActionAfterCombat";
    /**
     * Attribute key storing serialized pending minion region transitions to apply at end of combat.
     */
    String PENDING_REGION_CHANGES = "pendingRegionChanges";
    /**
     * Attribute key storing once-per-combat usage tokens for attached equipment, retainers, and abilities.
     */
    String COMBAT_USED_ACTIONS = "combatUsedActions";
    /**
     * Attribute key storing once-per-round usage tokens cleared at the end of each combat round.
     */
    String COMBAT_ROUND_USED_ACTIONS = "combatRoundUsedActions";
    /**
     * Attribute key storing weapon entity UUIDs already used to strike during the current combat round.
     */
    String USED_WEAPONS_ROUND = "usedWeaponsRound";
    /**
     * Attribute key storing weapon entity UUIDs already used to strike during the current combat.
     */
    String USED_WEAPONS_COMBAT = "usedWeaponsCombat";
    /**
     * Integer attribute effect preventing a permanent from unlocking normally during unlock phase (e.g. {@code Toreador Grand Ball}, {@code Puppet Master}, {@code Touch of Oblivion}, {@code Rötschreck}).
     */
    String DOES_NOT_UNLOCK = "doesNotUnlock";
    /**
     * Boolean attribute effect preventing a vampire from unlocking normally while in torpor (e.g. {@code Rowan Ring}, {@code Wooden Stake}).
     */
    String NO_UNLOCK_IN_TORPOR = "noUnlockInTorpor";
    /**
     * Attribute key storing serialized pending combat damage packets awaiting prevention and mending.
     */
    String PENDING_DAMAGE_PACKETS = "pendingDamagePackets";
    /**
     * Attribute key for the minion UUID that most recently used a maneuver in the current round.
     */
    String LAST_MANEUVER_MINION = "lastManeuverMinion";
    /**
     * Attribute key for the minion UUID that most recently used a press in the current round.
     */
    String LAST_PRESS_MINION = "lastPressMinion";
    /**
     * Attribute key for the {@link net.vekn.vtes.enums.CombatStep} to resume after damage resolution finishes.
     */
    String RETURN_COMBAT_STEP = "returnCombatStep";
    /**
     * Attribute key storing the serialized declared strike of the acting minion for the current strike pass.
     */
    String ACTING_DECLARED_STRIKE = "actingDeclaredStrike";
    /**
     * Attribute key storing the serialized declared strike of the defending minion for the current strike pass.
     */
    String DEFENDING_DECLARED_STRIKE = "defendingDeclaredStrike";
    /**
     * Attribute key for the card UUID scheduling a chained combat after the current combat ends.
     */
    String CHAINED_COMBAT_CARD = "chainedCombatCard";
    /**
     * Attribute key for the static combat effect definition identifier on an attached combat effect entity.
     */
    String COMBAT_EFFECT_DEFINITION_ID = "combatEffectDefinitionId";
    /**
     * Attribute key for the {@code CombatEffectDuration} lifetime of a combat effect.
     */
    String COMBAT_DURATION = "combatDuration";
    /**
     * Attribute key for remaining activations on a limited-use combat effect ({@code -1} when unlimited).
     */
    String USES_REMAINING = "usesRemaining";

    // Action log attributes
    /**
     * Attribute key for the monotonic action log sequence counter on the root game entity.
     */
    String ACTION_LOG_SEQUENCE = "actionLogSequence";
    /**
     * Attribute key for the {@code ACTION_LOG} entity UUID of the currently ongoing minion action.
     */
    String CURRENT_ACTION_LOG_ID = "currentActionLogId";
    /**
     * Attribute key for the {@code ACTION_LOG} entity UUID of the currently executing root master card.
     */
    String CURRENT_MASTER_LOG_ID = "currentMasterLogId";
    /**
     * Attribute key linking a {@code GAME_ACTION} entity to its corresponding {@code ACTION_LOG} entry UUID.
     */
    String ACTION_LOG_ID = "actionLogId";
    /**
     * Attribute key on a follow-up {@code GAME_ACTION} entity specifying the explicit parent {@code ACTION_LOG} UUID.
     */
    String PARENT_LOG_ID = "parentLogId";
    /**
     * Attribute key on a {@code GAME_ACTION} entity marking that gathered arguments were already formatted into its log entry.
     */
    String LOG_ARGS_ENRICHED = "logArgsEnriched";
    /**
     * Attribute key for the {@link net.vekn.vtes.enums.GameActionType} of an {@code ACTION_LOG} entry.
     */
    String ACTION_TYPE = "actionType";
    /**
     * Attribute key for the acting or subject minion display name on an {@code ACTION_LOG} entry.
     */
    String MINION_NAME = "minionName";
    /**
     * Attribute key for the human-readable card or action label on an {@code ACTION_LOG} entry.
     */
    String LOG_LABEL = "logLabel";
    /**
     * Attribute key for optional secondary detail (such as {@code inferior}/{@code superior}) on an {@code ACTION_LOG} entry.
     */
    String LOG_DETAIL = "logDetail";
    /**
     * Attribute key indicating whether the logged game action was cancelled in a cancel window.
     */
    String CANCELLED = "cancelled";
    /**
     * Comma-separated action keys that a minion cannot repeat for the remainder of the current turn (e.g. Change of Target).
     */
    String PROHIBITED_ACTIONS_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("prohibitedActionsThisTurn");
    /**
     * Attribute key marking that a blocked action has already completed its post-block reaction window.
     */
    String POST_BLOCK_DONE = "postBlockDone";
    /**
     * Attribute key for generic card counters placed on an in-play card (e.g., Weighted Walking Stick).
     */
    String COUNTERS = "counters";
    /**
     * Attribute key for stun counters on a locked minion that prevent its next unlock phase unlock (e.g., Coma).
     */
    String STUN_COUNTERS = "stunCounters";
    /**
     * Attribute key on a player storing remaining +1 stealth charges for future declared actions (e.g., Veil the Legions).
     */
    String FUTURE_ACTION_STEALTH_CHARGES = "futureActionStealthCharges";
    /**
     * Attribute key on {@code GameView} storing the active/latest secret-choice modal UUID.
     */
    String SECRET_CHOICE_ID = "secretChoiceId";
    /**
     * Attribute key on {@code GameView} storing the card ID backing the secret-choice modal.
     */
    String SECRET_CHOICE_CARD_ID = "secretChoiceCardId";
    /**
     * Attribute key on {@code GameView} storing the Methuselah UUID who initiated the secret choice.
     */
    String SECRET_CHOICE_CASTER = "secretChoiceCaster";
    /**
     * Attribute key on {@code GameView} storing comma-separated participant player UUIDs for the secret choice.
     */
    String SECRET_CHOICE_PLAYERS = "secretChoicePlayers";
    /**
     * Attribute key on {@code GameView} storing comma-separated {@code playerId=choice} secret submissions.
     */
    String SECRET_CHOICE_SUBMISSIONS = "secretChoiceSubmissions";
    /**
     * Attribute key on {@code GameView} indicating whether secret-choice submissions have been revealed.
     */
    String SECRET_CHOICE_REVEALED = "secretChoiceRevealed";
    /**
     * Attribute key on {@code GameView} storing comma-separated {@code playerId=choice:poolDelta} reveal results.
     */
    String SECRET_CHOICE_RESULTS = "secretChoiceResults";

    // Card cost payment attributes
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for remaining blood cost to pay.
     */
    String BLOOD_COST_REMAINING = "bloodCostRemaining";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for remaining pool cost to pay.
     */
    String POOL_COST_REMAINING = "poolCostRemaining";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for remaining conviction cost to pay.
     */
    String CONVICTION_COST_REMAINING = "convictionCostRemaining";
    /**
     * Attribute key on an {@code ActionView} indicating diablerie was canceled by a reaction (e.g. Crimson Fury, Reform Body).
     */
    String DIABLERIE_CANCELED = "diablerieCanceled";
    /**
     * Attribute key on an {@code ActionView} indicating the diablerist is also burned after diablerie succeeds (Crimson Fury superior).
     */
    String BURN_DIABLERIST_ON_SUCCESS = "burnDiableristOnSuccess";
    /**
     * Attribute key storing serialized {@code sourceMinionId:count} oath counters on a vampire ({@code The Oath}).
     */
    String OATH_COUNTERS = "oathCounters";
    /**
     * Attribute key on an in-play {@code King's Favor} card storing the acting vampire UUID that cannot block its beneficiary.
     */
    String KINGS_FAVOR_ACTING_VAMPIRE = "kingsFavorActingVampire";
    /**
     * Attribute key on an in-play {@code King's Favor} card storing the Guruhi beneficiary UUID.
     */
    String KINGS_FAVOR_BENEFICIARY = "kingsFavorBeneficiary";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for the source card entity UUID.
     */
    String COST_SOURCE_CARD = "costSourceCard";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for the paying minion entity UUID.
     */
    String COST_PAYING_MINION = "costPayingMinion";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for the paying player entity UUID.
     */
    String COST_PAYING_PLAYER = "costPayingPlayer";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for the target {@code ActionView} UUID.
     */
    String COST_TARGET_ACTION = "costTargetAction";
    /**
     * Attribute key on a {@code PAY_COST} {@code GameActionView} for the target {@code GameActionView} UUID.
     */
    String COST_TARGET_GAME_ACTION = "costTargetGameAction";
    /**
     * Attribute key marking that a {@code GameActionView} or {@code ActionView} has completed cost payment.
     */
    String COST_PAID = "costPaid";
    /**
     * Attribute key marking that a {@code GameActionView} or {@code ActionView} fizzled because cost could not be paid.
     */
    String COST_FIZZLED = "costFizzled";

    // Vampire ability state attributes
    /**
     * Attribute key on a minion card marking that it cannot perform political actions (e.g. Bela).
     */
    String CANNOT_PERFORM_POLITICAL_ACTIONS = "cannotPerformPoliticalActions";
    /**
     * Comma-separated vampire UUIDs forced to abstain in the current referendum (e.g. Kateline Nadasdy).
     */
    String ABSTAINING_VAMPIRES = "abstainingVampires";
    /**
     * Comma-separated {@code vampireId:abilityId} tokens tracking once-per-polling-step abilities on a referendum.
     */
    String POLLING_ABILITY_USED_BY = "pollingAbilityUsedBy";
    /**
     * Comma-separated extra clans a vampire mimics for card play requirements only (e.g. Gem Ghastly).
     */
    String PLAY_AS_CLAN = "playAsClan";
    /**
     * Discipline codes an ally mimics when playing discipline cards as a vampire (lowercase = inferior, uppercase = superior).
     */
    String PLAY_AS_VAMPIRE_DISCIPLINES = "playAsVampireDisciplines";
    /**
     * Attribute key marking that an ally's play-as-vampire discipline grant applies only to non-action cards (e.g. Spectral Servitor).
     */
    String PLAY_AS_VAMPIRE_NON_ACTION_ONLY = "playAsVampireNonActionOnly";
    /**
     * Synthetic capacity used by an ally when playing discipline cards as a vampire (e.g. The Vozhd of Juiz de Fora).
     */
    String PLAY_AS_VAMPIRE_CAPACITY = "playAsVampireCapacity";
    /**
     * Attribute key on an ally marking that it cannot gain life (life gained goes to blood bank, e.g. Aggressive Corpse).
     */
    String CANNOT_GAIN_LIFE = "cannotGainLife";
    /**
     * Comma-separated discipline codes (lowercase 3-letter) whose directed actions cannot target this minion (e.g. Aggressive Corpse).
     */
    String UNTARGETABLE_BY_DIRECTED_DISCIPLINES = "untargetableByDirectedDisciplines";
    /**
     * Round number in which The Vozhd of Juiz de Fora used its once-per-Unlock-phase blood steal ability.
     */
    String VOZHD_BLOOD_STEAL_ROUND = "vozhdBloodStealRound";
    /**
     * Attribute key on a vampire marking it cannot block titled vampires while untitled (e.g. João Bilé).
     */
    String CANNOT_BLOCK_TITLED_WHILE_UNTITLED = "cannotBlockTitledWhileUntitled";
    /**
     * Attribute key on a vampire granting +N stealth on actions that put vampires in play (e.g. João Bilé).
     */
    String STEALTH_ON_PUT_VAMPIRE_IN_PLAY = "stealthOnPutVampireInPlay";
    /**
     * Comma-separated clan names that a minion cannot block (e.g. Tyler McGill).
     */
    String CANNOT_BLOCK_CLAN = "cannotBlockClan";
    /**
     * Attribute key on a minion marking it cannot block vampires (e.g. Vagabond Mystic).
     */
    String CANNOT_BLOCK_VAMPIRES = "cannotBlockVampires";
    /**
     * Attribute key on a minion marking it cannot have or use equipment or retainers (e.g. Bone Shambler).
     */
    String CANNOT_HAVE_EQUIPMENT_OR_RETAINERS = "cannotHaveEquipmentOrRetainers";
    /**
     * Attribute key on a vampire granting +N votes after a Methuselah burns the Edge for a vote (e.g. Tyler McGill).
     */
    String BONUS_VOTES_AFTER_EDGE_BURNED = "bonusVotesAfterEdgeBurned";
    /**
     * Comma-separated clan names against which normal damage dealt by this minion becomes aggravated (e.g. Petra).
     */
    String AGGRAVATED_DAMAGE_AGAINST_CLAN = "aggravatedDamageAgainstClan";
    /**
     * Attribute key on a minion causing an opposing vampire using a continue press to burn N blood (e.g. Petra).
     */
    String BURN_BLOOD_ON_OPPONENT_CONTINUE_PRESS = "burnBloodOnOpponentContinuePress";
    /**
     * Attribute key on a vampire forbidding voting/balloting AGAINST blood hunt referendums (e.g. Troius).
     */
    String CANNOT_VOTE_AGAINST_BLOOD_HUNT = "cannotVoteAgainstBloodHunt";
    /**
     * Attribute key on a minion making the opposing combatant's controller play with an open hand (e.g. Harold Tanner).
     */
    String OPEN_OPPONENT_HAND_IN_COMBAT = "openOpponentHandInCombat";
    /**
     * Attribute key on {@code ReferendumView} marking that a Methuselah burned the Edge for a vote in this referendum.
     */
    String EDGE_BURNED_FOR_VOTE = "edgeBurnedForVote";
    /**
     * Attribute key on {@code ReferendumView} marking whether this referendum is a blood hunt referendum.
     */
    String BLOOD_HUNT = "bloodHunt";
    /**
     * Attribute key on a titled minion marking that its title is currently contested.
     */
    String CONTESTED_TITLE = "contestedTitle";
    /**
     * Attribute key on a titled minion marking that its unlock-phase title contest decision was resolved this turn.
     */
    String TITLE_CONTEST_RESOLVED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("titleContestResolvedThisTurn");
    /**
     * Attribute key on a minion storing its dynamic city for a claimed/contested city-bound title.
     */
    String CITY = "city";
    /**
     * Attribute key on a vampire marking it can recycle a played action card from ash heap to library after resolution (e.g. Epikasta Rigatos).
     */
    String RECYCLE_PLAYED_ACTION_TO_LIBRARY = "recyclePlayedActionToLibrary";
    /**
     * Attribute key on a vampire storing the exact card name of cancelled cards it can recycle to library (e.g. Victor Donaldson).
     */
    String RECYCLE_CANCELLED_CARD_NAME = "recycleCancelledCardName";
    /**
     * Attribute key on a vampire storing the UUID of an ash-heap card eligible to be recycled to library (expires on next action or discard-phase end per {@code [ANK 20180628]}).
     */
    String RECYCLABLE_ASH_HEAP_CARD = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("recyclableAshHeapCard");
    /**
     * Comma-separated {@code vampireId=playerId} entries overriding who chooses a vampire's votes/ballots in a referendum (e.g. Mustafa, The Heir).
     */
    String FORCED_VOTE_CONTROLLERS = "forcedVoteControllers";
    /**
     * Semicolon-separated {@code minionId=reason} entries explaining which card or effect forced a vampire's vote or abstention.
     */
    String FORCED_VOTE_REASONS = "forcedVoteReasons";
    /**
     * Newline-delimited combat log entries recording strikes, damage, range changes, preventions, and presses.
     */
    String COMBAT_LOG = "combatLog";
    /**
     * Attribute key on {@code Enhanced Coagulant} marking it is attached to an opposing vampire with the +1 blood discipline penalty.
     */
    String COAGULANT_PENALTY = "coagulantPenalty";
    /**
     * Attribute key on {@code Shilmulo Tarot} recording the round in which its unlock-phase store ability was used.
     */
    String SHILMULO_TAROT_STORED_ROUND = "shilmuloTarotStoredRound";
    /**
     * Attribute key storing the region of a permanent before it moved to {@code Region#CONTESTED}.
     */
    String PRE_CONTEST_REGION = "preContestRegion";
    /**
     * Attribute key marking a 2-player variant contested vampire that remains in play while contested.
     */
    String CONTESTED_IN_PLAY = "contestedInPlay";
    /**
     * Attribute key on a contested permanent marking that its unlock-phase contest decision was resolved this turn.
     */
    String PERMANENT_CONTEST_RESOLVED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("permanentContestResolvedThisTurn");
    /**
     * Attribute key on a vampire or equipment modifying the base 2-blood rescue cost.
     */
    String RESCUE_COST_MODIFIER = "rescueCostModifier";
    /**
     * Attribute key storing the blood amount chosen by the acting Methuselah to be paid by the acting vampire on rescue.
     */
    String RESCUE_ACTOR_BLOOD = "rescueActorBlood";
    /**
     * Attribute key storing the blocking vampire's diablerie choice when blocking a self-rescue action.
     */
    String DIABLERIE_CHOICE = "diablerieChoice";
    /**
     * Attribute key on a vampire marking that a Blood Hunt referendum cannot be called on it after diablerie.
     */
    String CANNOT_CALL_BLOOD_HUNT = "cannotCallBloodHunt";
    /**
     * Attribute key on a card marking it as a Master: Discipline card eligible for diablerie library search.
     */
    String DISCIPLINE_CARD = "disciplineCard";
    /**
     * Attribute key on an {@code ActionView} marking that the optional diablerie discipline search step finished.
     */
    String DIABLERIE_DISCIPLINE_RESOLVED = "diablerieDisciplineResolved";
    /**
     * Comma-separated UUIDs of torpor vampires on which this vampire has attempted diablerie during the current turn.
     */
    String DIABLERIE_TARGETS_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("diablerieTargetsThisTurn");
    /**
     * Attribute key on an attached archetype card marking that its once-per-turn effect has been used this turn.
     */
    String ARCHETYPE_USED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("archetypeUsedThisTurn");
    /**
     * Attribute key on an {@code ActionView} recording the positive blood cost paid for that action.
     */
    String PAID_BLOOD_COST = "paidBloodCost";
    /**
     * Attribute key on a minion marking that it has attempted at least one action during the current turn.
     */
    String ATTEMPTED_ACTION_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("attemptedActionThisTurn");
    /**
     * Attribute key on {@code GameView} marking that at least one non-mandatory minion action was performed this turn.
     */
    String NON_MANDATORY_ACTION_PERFORMED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("nonMandatoryActionPerformedThisTurn");
    /**
     * Attribute key on a minion marking that it has succeeded at an action during the current turn.
     */
    String SUCCEEDED_ACTION_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("succeededActionThisTurn");
    /**
     * Attribute key on {@code Curmudgeon} storing the UUID of the prey's chosen minion for the turn.
     */
    String CURMUDGEON_TARGET = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("curmudgeonTarget");
    /**
     * Comma-separated distinct discipline names used by the acting minion to play cards during an {@code ActionView}.
     */
    String ACTION_DISCIPLINES_USED = "actionDisciplinesUsed";
    /**
     * Choice argument key for the {@code Dabbler} archetype post-action prompt.
     */
    String DABBLER_CHOICE = "dabblerChoice";
    /**
     * Attribute key on a {@code PlayerView} marking that a Trifle Master card has already granted +1 master action this turn.
     */
    String TRIFLE_USED_THIS_TURN = MarkerLifetime.MASTER_PHASE_END.key("trifleUsedThisTurn");
    /**
     * Attribute key on {@code GameView} counting minion actions declared in the current minion phase (e.g. {@code Channel 10}).
     */
    String ACTIONS_THIS_MINION_PHASE = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("actionsThisMinionPhase");
    /**
     * Attribute key on {@code Club Zombie} marking that it was unlocked at the start of its controller's turn and may grant +1 blood in unlock phase.
     */
    String CLUB_ZOMBIE_ELIGIBLE_THIS_TURN = "clubZombieEligibleThisTurn";
    /**
     * Attribute key on {@code ActionView} recording the positive bleed amount resolved against the target.
     */
    String RESOLVED_BLEED_AMOUNT = "resolvedBleedAmount";
    /**
     * Attribute key on {@code Forward Momentum} storing the UUID of the Path of Cathari vampire eligible to unlock after an action.
     */
    String FORWARD_MOMENTUM_UNLOCK_TARGET = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("forwardMomentumUnlockTarget");
    /**
     * Argument key for {@code Golconda: Inner Peace} post-cancel choice ({@code CANCEL} or {@code ALLOW}).
     */
    String GOLCONDA_CANCEL_CHOICE = "golcondaCancelChoice";
    /**
     * Attribute key on {@code GameView} storing the target vampire UUID for a pending {@code Golconda: Inner Peace} prompt.
     */
    String PENDING_GOLCONDA_TARGET = "pendingGolcondaTarget";
    /**
     * Attribute key on {@code GameView} storing the controller player UUID for a pending {@code Golconda: Inner Peace} prompt.
     */
    String PENDING_GOLCONDA_CONTROLLER = "pendingGolcondaController";
    /**
     * Attribute key on {@code PlayerView} marking that {@code Fragment of the Book of Nod} still requires discarding down to hand size.
     */
    String FRAGMENT_DISCARD_PENDING = "fragmentDiscardPending";
    /**
     * Attribute key on {@code ReferendumView} storing comma-separated {@code playerId:amount} bonus vote entries.
     */
    String PLAYER_BONUS_VOTES = "playerBonusVotes";
    /**
     * Attribute key on {@code ActionView} storing the vampire UUID chosen by {@code The Rumor Mill, Tabloid Newspaper}.
     */
    String RUMOR_MILL_VAMPIRE = "rumorMillVampire";
    /**
     * Attribute key on a {@code PlayerView} storing bonus master phase actions granted for the next turn (e.g. {@code Wash}).
     */
    String BONUS_MASTER_ACTIONS_NEXT_TURN = "bonusMasterActionsNextTurn";
    /**
     * Attribute key on a Tzimisce vampire marking eligibility to burn 1 blood in discard phase to unlock ({@code Fiendish Tongue}).
     */
    String FIENDISH_TONGUE_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_OWNER.key("fiendishTongueUnlockReady");
    /**
     * Attribute key on an {@code ActionView} marking that {@code Propaganda [PRE]} already prompted/locked a minion.
     */
    String PROPAGANDA_LOCK_DONE = "propagandaLockDone";
    /**
     * Attribute key on a minion storing comma-separated {@code playerId:count} corruption counters ({@code The Platinum Protocol}).
     */
    String CORRUPTION_COUNTERS = "corruptionCounters";
    /**
     * Choice argument key for {@code Enthrall [OBF]/[PRE]} ({@code YES} or {@code NO} to burn 1 blood and draw from crypt).
     */
    String ENTHRALL_CHOICE = "enthrallChoice";
    /**
     * Attribute key on a {@code GameActionView} tracking remaining cards to discard for {@code Shroud of Decay [obl]}.
     */
    String SHROUD_DISCARD_REMAINING = "shroudDiscardRemaining";
    /**
     * Attribute key on an {@code ActionView} marking that post-bleed follow-up prompts have finished.
     */
    String FOLLOWUP_DONE = "followupDone";
    /**
     * Attribute key on an {@code ActionView} marking that {@code Break the Bonds [pre]} blood gain is queued after lock.
     */
    String PENDING_BREAK_BONDS_BLOOD = "pendingBreakBondsBlood";
    /**
     * Attribute key storing comma-separated minion UUIDs (e.g. {@code Revolutionary Council}).
     */
    String TARGET_MINIONS = "targetMinions";
    /**
     * Attribute key storing comma-separated Methuselah UUIDs (e.g. {@code Empires Fall}).
     */
    String TARGET_PLAYERS = "targetPlayers";
    /**
     * Attribute key on {@code ReferendumView} storing comma-separated allowed voter {@code Sect} names.
     */
    String ALLOWED_VOTER_SECTS = "allowedVoterSects";
    /**
     * Attribute key on {@code ReferendumView} storing comma-separated prohibited voter {@code Sect} names.
     */
    String PROHIBITED_VOTER_SECTS = "prohibitedVoterSects";
    /**
     * Attribute key on {@code PlayerView} storing delayed card replacement counts keyed by release {@code Phase}.
     */
    String DELAYED_REPLACEMENTS = "delayedReplacements";
    /**
     * Attribute key on {@code PlayerView} storing condition-gated delayed card replacement counts
     * encoded as comma-separated {@code conditionKey=count} pairs (e.g., {@code DIABLERIE=1},
     * {@code WHILE_IN_PLAY:<uuid>=1}).
     */
    String DELAYED_CONDITION_REPLACEMENTS = "delayedConditionReplacements";
    /**
     * Boolean/marker attribute on a vampire recording that it committed diablerie and therefore
     * ignores Gehenna effects such as {@code The Slow Withering} and {@code Blood Weakens} until
     * another Gehenna event is played.
     */
    String DIABLERIE_GEHENNA_IMMUNE = "diablerieGehennaImmune";
    /**
     * Attribute key on {@code ActionView} storing comma-separated block-attempt cost specs (e.g. {@code BLOOD_NO_OBL:1}).
     */
    String BLOCK_ATTEMPT_COSTS = "blockAttemptCosts";
    /**
     * Choice argument key for {@code block_cost_decision} ({@code PAY} or {@code WITHDRAW}).
     */
    String BLOCK_COST_CHOICE = "blockCostChoice";
    /**
     * Attribute key on {@code ReferendumView} storing comma-separated {@code path:penalty} non-Path vote penalties.
     */
    String NON_PATH_VOTE_PENALTIES = "nonPathVotePenalties";
    /**
     * Boolean flag on {@code ActionView}/{@code CombatView} upgrading normal combat damage on vampires to aggravated ({@code Dawn Operation}).
     */
    String ALL_VAMPIRE_DAMAGE_AGGRAVATED = "allVampireDamageAggravated";
    /**
     * Choice argument key for {@code Dawn Operation [for]} ({@code CONTINUE} or {@code CANCEL_BLOCK}).
     */
    String DAWN_OPERATION_CHOICE = "dawnOperationChoice";
    /**
     * Boolean flag on {@code ActionView} ending the action and locking the blocker before combat ({@code Mirror Walk [THA]}).
     */
    String SKIP_COMBAT_ON_BLOCK = "skipCombatOnBlock";
    /**
     * Boolean flag on {@code ActionView} preventing minions from unlocking during the action ({@code The Sleeping Mind [DOM]}).
     */
    String MINIONS_CANNOT_UNLOCK = "minionsCannotUnlock";
    /**
     * Boolean flag on {@code ActionView} marking a bleed diverted by {@code Spying Mission [OBF]}.
     */
    String SPYING_MISSION_DIVERTED = "spyingMissionDiverted";
    /**
     * Boolean flag on {@code GameView} tracking whether {@code Loup} was already played this turn.
     */
    String LOUP_PLAYED_THIS_TURN = "loupPlayedThisTurn";
    /**
     * Boolean flag on {@code ActionView} marking that the {@code POST_ACTION} modifier window has run.
     */
    String POST_ACTION_DONE = "postActionDone";
    /**
     * Choice argument key for {@code Fever Pitch [FOR]/[PRE]} post-bleed attach decision ({@code YES} or {@code NO}).
     */
    String FEVER_PITCH_CHOICE = "feverPitchChoice";
    /**
     * Attribute key on {@code GameView} storing the acting minion UUID for a queued standalone combat ({@code Hedonism [for]/[pre]}).
     */
    String QUEUED_COMBAT_ACTING = "queuedCombatActing";
    /**
     * Attribute key on {@code GameView} storing the defending minion UUID for a queued standalone combat ({@code Hedonism [for]/[pre]}).
     */
    String QUEUED_COMBAT_DEFENDING = "queuedCombatDefending";
    /**
     * Attribute key on {@code PlayerView} storing card replacements delayed until the current action ends.
     */
    String DELAYED_ACTION_REPLACEMENTS = "delayedActionReplacements";
    /**
     * Attribute key on {@code PlayerView} storing card replacements delayed until the current combat ends.
     */
    String DELAYED_COMBAT_REPLACEMENTS = "delayedCombatReplacements";
    /**
     * Integer counter on {@code PlayerView} tracking how many upcoming referendums pass automatically ({@code Malkavian Rider Clause}).
     */
    String AUTO_PASS_NEXT_REFERENDUM = "autoPassNextReferendum";
    /**
     * Boolean flag on a vampire {@code CardView} marking that {@code Shadow Sentinel} was played since its controller's last unlock phase.
     */
    String SHADOW_SENTINEL_PLAYED = "shadowSentinelPlayed";
    /**
     * UUID on {@code Larissa Moreira} tracking the bleed action in which her +1 bleed discard was used.
     */
    String LARISSA_BLEED_ACTION_ID = "larissaBleedActionId";
    /**
     * Round number in which {@code Maila} used her once-per-turn +1 stealth discard ability.
     */
    String MAILA_STEALTH_ROUND = "mailaStealthRound";
    /**
     * UUID on {@code Gathii} tracking the action in which his top-library reveal ability was used.
     */
    String GATHII_REVEAL_ACTION_ID = "gathiiRevealActionId";
    /**
     * Round number in which {@code Luciano Carvalho} moved an animal retainer during the discard phase.
     */
    String LUCIANO_MOVE_ROUND = "lucianoMoveRound";
    /**
     * Round number in which {@code Roger de Camden} granted a maneuver in combat.
     */
    String ROGER_MANEUVER_ROUND = "rogerManeuverRound";
    /**
     * Boolean flag on {@code ActionView} marking that the acting player's prey burned 1 or more pool during the action.
     */
    String PREY_POOL_BURNED_IN_ACTION = "preyPoolBurnedInAction";
    /**
     * Round number in which {@code Věnceslava, The Implacable} triggered her +1 pool gain.
     */
    String VENCESLAVA_POOL_ROUND = "venceslavaPoolRound";
    /**
     * Combat UUID on {@code Opikun} tracking the combat in which his once-per-combat damage prevention was used.
     */
    String OPIKUN_PREVENT_COMBAT_ID = "opikunPreventCombatId";
    /**
     * Integer attribute on {@code PlayerView} for temporary hand-size bonuses expiring at the player's next unlock phase.
     */
    String TEMP_HAND_SIZE_UNTIL_UNLOCK = "tempHandSizeUntilUnlock";
    /**
     * Integer attribute on {@code PlayerView} for temporary hand-size bonuses expiring at the player's next discard phase.
     */
    String TEMP_HAND_SIZE_UNTIL_DISCARD = "tempHandSizeUntilDiscard";
    /**
     * Second target minion UUID argument used by two-target actions such as {@code Toreador Grand Ball}.
     */
    String TARGET_MINION_2 = "targetMinion2";
    /**
     * Comma-separated player UUIDs on {@code ReferendumView} granted +1 vote per titled Camarilla vampire by {@code Elysium: The Palace of Versailles}.
     */
    String VERSAILLES_BONUS_PLAYERS = "versaillesBonusPlayers";
    /**
     * Vampire UUID on {@code Toreador Grand Ball} that does not unlock as normal during its controller's unlock phase.
     */
    String GRAND_BALL_LOCKED_VAMPIRE = "grandBallLockedVampire";
    /**
     * Vampire UUID on {@code Toreador Grand Ball} whose non-bleed actions cannot be blocked.
     */
    String GRAND_BALL_UNBLOCKABLE_VAMPIRE = "grandBallUnblockableVampire";
    /**
     * Boolean flag on {@code Visit from the Capuchin} skipping replacement counter burn when replacing itself on play.
     */
    String CAPUCHIN_SKIP_SELF_REPLACE = "capuchinSkipSelfReplace";
    /**
     * Boolean flag on {@code ActionView} marking an undirected Nosferatu action to unlock the actor on success via {@code Warsaw Station}.
     */
    String WARSAW_STATION_UNLOCK = "warsawStationUnlock";
    /**
     * Combat UUID on {@code Guardian Angel} tracking the combat in which its once-per-combat damage prevention was used.
     */
    String GUARDIAN_ANGEL_PREVENT_COMBAT_ID = "guardianAngelPreventCombatId";
    /**
     * Second target card UUID argument used by two-card-target actions such as {@code Lenelle, Mambo of Birmingham}.
     */
    String TARGET_CARD_2 = "targetCard2";
    /**
     * Combat UUID on {@code Flávio Gonçalves} tracking the combat in which his once-per-combat Dodge was used.
     */
    String FLAVIO_DODGE_COMBAT_ID = "flavioDodgeCombatId";
    /**
     * Round number in which {@code Mora, the Death Seer} moved a library card from ash heap to bottom of library.
     */
    String MORA_RECYCLE_ROUND = "moraRecycleRound";
    /**
     * Round number in which {@code "Mother" Anja Giovanni} unlocked another Hecata.
     */
    String ANJA_UNLOCK_ROUND = "anjaUnlockRound";
    /**
     * Round number in which {@code Tommaso Sforza} ended a combat involving a Wraith or Zombie ally.
     */
    String TOMMASO_END_COMBAT_ROUND = "tommasoEndCombatRound";
    /**
     * Round number in which {@code Aisling Sturbridge (G6)} used her once-per-turn post-action unlock.
     */
    String AISLING_UNLOCK_ROUND = "aislingUnlockRound";
    /**
     * Combat UUID on {@code Elie Sansaricq} tracking the combat in which he placed a corruption counter.
     */
    String ELIE_CORRUPTION_COMBAT_ID = "elieCorruptionCombatId";
    /**
     * Integer attribute on {@code PlayerView} for bonus transfers granted for the player's current turn.
     */
    String BONUS_TRANSFERS_THIS_TURN = "bonusTransfersThisTurn";
    /**
     * Action UUID on {@code Kaiser} tracking the action on which he used his once-per-action bleed reduction.
     */
    String KAISER_REDUCE_ACTION_ID = "kaiserReduceActionId";
    /**
     * Round number in which {@code Kali} used her once-per-turn location/equipment pool cost discount.
     */
    String KALI_DISCOUNT_ROUND = "kaliDiscountRound";
    /**
     * Combat UUID on {@code Maria Quitéria} tracking the combat in which she gained a limited additional strike.
     */
    String MARIA_ADDITIONAL_STRIKE_COMBAT_ID = "mariaAdditionalStrikeCombatId";
    /**
     * Round number in which {@code Bruxa Branca} used her once-per-turn +1 intercept.
     */
    String BRUXA_INTERCEPT_ROUND = "bruxaInterceptRound";
    /**
     * Round number in which {@code Gianni D'Angelo} gave another Camarilla vampire +1 intercept.
     */
    String GIANNI_INTERCEPT_ROUND = "gianniInterceptRound";
    /**
     * Round number in which {@code Katherine Wiese} locked a younger vampire on announcement.
     */
    String KATHERINE_LOCK_ROUND = "katherineLockRound";
    /**
     * Combat ID and round key on {@code O Encourado} tracking his once-per-round 1 aggravated damage prevention.
     */
    String ENCOURADO_PREVENT_ROUND = "encouradoPreventRound";
    /**
     * Round number in which {@code O Grande Arquiteto} placed a corruption counter after a directed action.
     */
    String ARQUITETO_CORRUPTION_ROUND = "arquitetoCorruptionRound";
    /**
     * Boolean flag on {@code Qadir al-Asmai} tracking his once-per-game unlock-phase weapon equip.
     */
    String QADIR_EQUIP_USED = "qadirEquipUsed";
    /**
     * Combat UUID on {@code Torque} tracking the combat in which he gained a limited additional strike.
     */
    String TORQUE_ADDITIONAL_STRIKE_COMBAT_ID = "torqueAdditionalStrikeCombatId";
    /**
     * Boolean flag on {@code GameActionView} marking whether it may be cancelled while gathering arguments.
     */
    String CANCELLABLE_DURING_ARGUMENTS = "cancellableDuringArguments";
    /**
     * Card UUID on {@code GameActionView} tracking a card moved from {@code HAND} to {@code AS_IS_PLAYED} on init.
     */
    String PLAYED_FROM_HAND_CARD = "playedFromHandCard";
    /**
     * Boolean flag on {@code GameActionView} tracking whether a master phase action was spent on init.
     */
    String MASTER_ACTION_SPENT = "masterActionSpent";
    /**
     * Boolean flag on {@code GameActionView} tracking whether a delayed replacement was added on init.
     */
    String DELAYED_REPLACEMENT_ADDED = "delayedReplacementAdded";
    /**
     * String attribute on {@code GameActionView} storing the resolved conditional delayed-replacement
     * bucket key added on init (e.g., {@code DIABLERIE} or {@code WHILE_IN_PLAY:<uuid>}).
     */
    String DELAYED_CONDITION_REPLACEMENT_KEY = "delayedConditionReplacementKey";
    /**
     * Boolean flag on {@code ActionView} delaying replacement of reaction cards until action end ({@code Consign to Oblivion}).
     */
    String DELAY_REACTION_REPLACEMENT = "delayReactionReplacement";
    /**
     * Semicolon-delimited timed minion restrictions formatted as {@code restriction|duration|sourcePlayerId|sourceCardId}.
     */
    String TIMED_RESTRICTIONS = "timedRestrictions";
    /**
     * Boolean flag on {@code CombatEffectView} marking that its strike resolved ({@code Pass Through Shadow}).
     */
    String STRIKE_RESOLVED = "strikeResolved";
    /**
     * Comma-delimited {@code minionId:amount} bonus votes on {@code ReferendumView}.
     */
    String MINION_BONUS_VOTES = "minionBonusVotes";
    /**
     * Boolean flag on {@code ActionEffectView} marking that a one-shot next-reaction cost modifier was consumed.
     */
    String NEXT_REACTION_COST_CONSUMED = "nextReactionCostConsumed";
    /**
     * Minion UUID of the combatant who struck with {@code Sword of the Archangel} in the current combat.
     */
    String SWORD_ARCHANGEL_STRUCK_BY = "swordArchangelStruckBy";
    /**
     * Boolean attribute on an attached {@code Puppet Master} indicating the controller's next unlock phase has arrived.
     */
    String PUPPET_MASTER_ARMED = "puppetMasterArmed";
    /**
     * UUID attribute on a minion recording the Methuselah to whom temporary control returns at end of turn.
     */
    String TEMPORARY_CONTROL_RETURN_TO = "temporaryControlReturnTo";
    /**
     * Boolean flag on a minion to unlock it at the start of the next discard phase ({@code Feral Hound [ani]}).
     */
    String UNLOCK_NEXT_DISCARD_PHASE = "unlockNextDiscardPhase";
    /**
     * Boolean flag on {@code GameView} enforcing that only one {@code Week of Nightmares} can be played per game.
     */
    String WEEK_OF_NIGHTMARES_PLAYED = "weekOfNightmaresPlayed";
    /**
     * Integer nightmare counter count on {@code Week of Nightmares} and Ravnos vampires.
     */
    String NIGHTMARE_COUNTERS = "nightmareCounters";
    /**
     * {@code "<round>:<playerId>"} marker on {@code GameView} enforcing once-per-unlock-phase counter move.
     */
    String WEEK_OF_NIGHTMARES_MOVED_TURN = "weekOfNightmaresMovedTurn";
    /**
     * Integer count of {@code Powerbase: Los Angeles} discard phase actions remaining this discard phase.
     */
    String POWERBASE_LA_DISCARD_USES = "powerbaseLaDiscardUses";
    /**
     * Integer count of pending Anarch unlocks earned from discarding an Anarch card via {@code Powerbase: Los Angeles}.
     */
    String POWERBASE_LA_UNLOCK_PENDING = "powerbaseLaUnlockPending";
    /**
     * Integer count of hand cards still to be moved to the bottom of the library via {@code Heart of Nizchetus}.
     */
    String HEART_OF_NIZCHETUS_PENDING_BOTTOM = "heartOfNizchetusPendingBottom";
    /**
     * Comma-separated vampire UUIDs that already played {@code Form of Mist} at superior during this action.
     */
    String FORM_OF_MIST_SUPERIOR_USED = "formOfMistSuperiorUsed";
    /**
     * Integer count of remaining superior {@code Enchanting Gaze} block-fail uses available during this action.
     */
    String ENCHANTING_GAZE_FAIL_USES = "enchantingGazeFailUses";
    /**
     * Boolean flag on {@code CombatView} deferring superior {@code Form of Mist} 1 blood burn and +1 stealth until combat resumes the action.
     */
    String FORM_OF_MIST_CONTINUE_PENDING = "formOfMistContinuePending";
    /**
     * Boolean flag on a ready minion marking it to unlock at the end of the current turn (e.g. {@code Border Skirmish}).
     */
    String UNLOCK_AT_END_OF_TURN = "unlockAtEndOfTurn";
    /**
     * Optional vampire UUID on {@code CombatView} scheduled to lock and enter torpor when combat finishes (from {@code Rötschreck}); cleared if combat restarts.
     */
    String ROTSCHRECK_PENDING_TARGET = "rotschreckPendingTarget";
    /**
     * Optional parent {@code ActionView} UUID on {@code GameView} for a combat queued during an action's combat.
     */
    String QUEUED_COMBAT_PARENT_ACTION = "queuedCombatParentAction";
    /**
     * Boolean flag on {@code ActionView} marking superior {@code Pocket Out of Time} active for all combats of this action.
     */
    String POCKET_OUT_OF_TIME_ACTIVE = "pocketOutOfTimeActive";
    /**
     * Choice argument key for {@code The Anarch Free Press} post-hunt blood trigger ({@code YES} or {@code NO}).
     */
    String ANARCH_FREE_PRESS_CHOICE = "anarchFreePressChoice";
    /**
     * Integer count of hostage counters on a vampire in torpor placed by {@code Carver's Meat Packing and Storage}.
     */
    String HOSTAGE_COUNTERS = "hostageCounters";
    /**
     * Choice argument key for {@code Rutor's Hand [THA]} ({@code BURN_3_BLOOD} or {@code TAKE_DAMAGE}).
     */
    String RUTORS_HAND_CHOICE = "rutorsHandChoice";
    /**
     * Generic option choice argument key for modal card effects and follow-up prompts.
     */
    String OPTION = "option";
    /**
     * Optional weapon UUID on {@code CombatView} restricting the acting minion's limited additional strike (e.g. {@code AK-47}).
     */
    String ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON = "actingRestrictedAdditionalStrikeWeapon";
    /**
     * Optional weapon UUID on {@code CombatView} restricting the defending minion's limited additional strike (e.g. {@code AK-47}).
     */
    String DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON = "defendingRestrictedAdditionalStrikeWeapon";
    /**
     * Optional melee weapon UUID chosen when playing {@code Anticipation [aus]} ({@code 102350}).
     */
    String ANTICIPATION_WEAPON = "anticipationWeapon";
    /**
     * Optional opposing minion UUID queued to be stunned after combat ends by superior {@code Kiss of Cathari} ({@code 102330}).
     */
    String KISS_OF_CATHARI_STUN_TARGET = "kissOfCathariStunTarget";
    /**
     * Boolean flag on {@code CombatView} forbidding the acting minion from pressing this round (e.g. {@code Target Vitals}).
     */
    String ACTING_CANNOT_PRESS_ROUND = "actingCannotPressRound";
    /**
     * Boolean flag on {@code CombatView} forbidding the defending minion from pressing this round (e.g. {@code Target Vitals}).
     */
    String DEFENDING_CANNOT_PRESS_ROUND = "defendingCannotPressRound";
    /**
     * Boolean flag on {@code ActionView} indicating {@code Yawp Court} ({@code 102199}) has been offered prior to referendum.
     */
    String YAWP_COURT_CHECKED = "yawpCourtChecked";
    /**
     * Boolean flag on {@code ActionView} indicating combat was initiated by {@code Yawp Court} before a referendum.
     */
    String YAWP_COURT_IN_COMBAT = "yawpCourtInCombat";
    /**
     * Minion UUID of the Sabbat vampire locked by {@code Yawp Court} ({@code 102199}) to enter combat with a political action caller.
     */
    String YAWP_COURT_DEFENDER = "yawpCourtDefender";
    /**
     * Boolean flag on {@code GameView} enforcing that only one {@code Día de los Muertos} ({@code 100541}) can be played per game.
     */
    String DIA_DE_LOS_MUERTOS_PLAYED = "diaDeLosMuertosPlayed";
    /**
     * Round number on {@code PlayerView} tracking an active {@code Día de los Muertos} ({@code 100541}) auto-pass for the first Sabbat referendum this turn.
     */
    String DIA_DE_LOS_MUERTOS_ROUND = "diaDeLosMuertosRound";
    /**
     * Boolean flag on {@code ReferendumView} marking a referendum that passes automatically with polling skipped (e.g. {@code Día de los Muertos}).
     */
    String AUTO_PASSED = "autoPassed";
    /**
     * Optional opposing minion UUID queued to take 1 unpreventable damage after combat ends from superior {@code Catatonic Fear} ({@code 100307}).
     */
    String CATATONIC_FEAR_TARGET = "catatonicFearTarget";
    /**
     * Minion UUID of the chosen ready Banu Haqim stored on an in-play {@code Priority Contract}.
     */
    String PRIORITY_CONTRACT_HUNTER = "priorityContractHunter";
    /**
     * Attribute key on {@code The Black Throne} marking that an eligible contract target left ready and the controller may lock it for 1 pool.
     */
    String BLACK_THRONE_CONTRACT_TRIGGERED = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("blackThroneContractTriggered");
    /**
     * Generic comma-separated usage keys on any {@link View} enforcing once-per-turn limits (cleared at unlock phase begin).
     */
    String USED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("usedThisTurn");
    /**
     * Generic {@code "<round>|<keys>"} usage marker on any {@link View} enforcing once-per-game-round limits.
     */
    String USED_IN_ROUND = "usedInRound";
    /**
     * Generic {@code "<actionId>|<keys>"} usage marker on any {@link View} enforcing once-per-action limits.
     */
    String USED_IN_ACTION = "usedInAction";
    /**
     * Generic {@code "<combatId>|<keys>"} usage marker on any {@link View} enforcing once-per-combat limits.
     */
    String USED_IN_COMBAT = "usedInCombat";
    /**
     * Generic {@code "<combatId>:<round>|<keys>"} usage marker on any {@link View} enforcing once-per-combat-round limits.
     */
    String USED_IN_COMBAT_ROUND = "usedInCombatRound";
    /**
     * Boolean flag on {@code ActionView} indicating that if the acting player would gain the Edge this action, it is burned instead (e.g. {@code Leverage}).
     */
    String BURN_EDGE_ON_GAIN_THIS_ACTION = "burnEdgeOnGainThisAction";
    /**
     * Boolean flag on {@code PlayerView} tracking whether this Methuselah has already used a Burn Option discard during the current unlock phase.
     */
    String BURN_OPTION_USED_UNLOCK = MarkerLifetime.UNLOCK_PHASE_END.key("burnOptionUsedUnlock");
    /**
     * Boolean flag on {@code PlayerView} tracking whether this Methuselah has already played an out-of-turn Master card before their next master phase.
     */
    String OUT_OF_TURN_MASTER_USED = MarkerLifetime.MASTER_PHASE_END.key("outOfTurnMasterUsed");
    /**
     * Boolean flag on {@code GameActionView} recording that this action set {@link #OUT_OF_TURN_MASTER_USED} so cancelling argument gathering can roll it back.
     */
    String OUT_OF_TURN_MASTER_FLAGGED = "outOfTurnMasterFlagged";
    /**
     * Optional Methuselah UUID on a ready Red List minion marking who spent a master phase action to mark it this turn.
     */
    String RED_LIST_MARKED_BY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("redListMarkedBy");
    /**
     * Optional UUID of a ready unlocked Slave minion locked during {@code ACTION_BLOCKED} to intercept combat on behalf of its master clan.
     */
    String SLAVE_INTERCEPTOR = "slaveInterceptor";
    /**
     * Boolean flag on {@code GameView} enforcing at most one Event card played per discard phase.
     */
    String EVENT_PLAYED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("eventPlayedThisTurn");
    /**
     * Comma-separated card IDs on {@code GameView} enforcing that each Event card can be played at most once per game.
     */
    String EVENTS_PLAYED_THIS_GAME = "eventsPlayedThisGame";
    /**
     * Boolean flag on an in-play vampire indicating it has merged its base and advanced versions.
     */
    String MERGED = "merged";
    /**
     * Card ID of the companion crypt card merged into this vampire.
     */
    String MERGED_CARD_ID = "mergedCardId";
    /**
     * Entity UUID of the companion crypt card merged into this vampire.
     */
    String MERGED_ENTITY_ID = "mergedEntityId";
    /**
     * Optional UUID on {@code GameActionView} referencing the vampire eligible to receive a Red List Trophy card.
     */
    String RED_LIST_TROPHY_TARGET = "redListTrophyTarget";
    /**
     * Boolean attribute effect indicating that a minion's innate hand strikes deal aggravated damage.
     */
    String AGGRAVATED_HAND_DAMAGE = "aggravatedHandDamage";
    /**
     * Optional UUID of the most recently burned minion during an action or combat.
     */
    String BURNED_MINION_ID = "burnedMinionId";
    /**
     * Optional UUID of the Methuselah who controlled the most recently burned minion during an action or combat.
     */
    String BURNED_MINION_CONTROLLER = "burnedMinionController";
    /**
     * Capacity of the most recently burned minion during an action or combat.
     */
    String BURNED_MINION_CAPACITY = "burnedMinionCapacity";
    /**
     * Boolean flag indicating whether the most recently burned minion during an action or combat was a vampire.
     */
    String BURNED_MINION_IS_VAMPIRE = "burnedMinionIsVampire";
    /**
     * Optional UUID of the minion credited with burning the most recently burned minion during an action or combat.
     */
    String BURNED_BY_MINION = "burnedByMinion";
    /**
     * Capacity of the vampire diablerized during the current action or combat (0 if no diablerie occurred).
     */
    String DIABLERIZED_CAPACITY = "diablerizedCapacity";
    /**
     * Positive blood amount most recently gained by an in-play minion (used by {@code Slake the Thirst}).
     */
    String LAST_BLOOD_GAINED = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("lastBloodGained");
    /**
     * Integer clot counter count on {@code Blade Clot} or on an affected minion.
     */
    String CLOT_COUNTERS = "clotCounters";
    /**
     * Boolean flag on {@code CombatView} indicating the acting minion inflicted hand or melee weapon damage this round.
     */
    String HAND_MELEE_DAMAGE_DEALT_BY_ACTING = "handMeleeDamageDealtByActing";
    /**
     * Boolean flag on {@code CombatView} indicating the defending minion inflicted hand or melee weapon damage this round.
     */
    String HAND_MELEE_DAMAGE_DEALT_BY_DEFENDING = "handMeleeDamageDealtByDefending";
    /**
     * Boolean flag on a Blood Hunt {@code ReferendumView} when its passed burn is deferred to {@code POST_REFERENDUM} for {@code Lay Low}.
     */
    String BLOOD_HUNT_BURN_PENDING = "bloodHuntBurnPending";
    /**
     * Boolean flag set on a Blood Hunt {@code ReferendumView} by a {@code BLOOD_HUNT_START} trigger to block the Blood Hunt from starting.
     */
    String BLOOD_HUNT_CANCELED = "bloodHuntCanceled";
    /**
     * Boolean attribute on a vampire card indicating a passed Blood Hunt sends it to torpor instead of burning it (e.g., {@code Genina, The Red Poet}).
     */
    String BLOOD_HUNT_TORPOR_INSTEAD_OF_BURN = "bloodHuntTorporInsteadOfBurn";
    /**
     * Integer count of initial votes in favor attached to a {@code ReferendumView} when it starts (e.g., {@code Styles Margs}).
     */
    String INITIAL_VOTES_FOR = "initialVotesFor";
    /**
     * Integer count of initial votes against attached to a {@code ReferendumView} when it starts.
     */
    String INITIAL_VOTES_AGAINST = "initialVotesAgainst";
    /**
     * Integer count of extra bleed actions granted to a minion this turn (e.g., {@code Taking the Skin: Minion}).
     */
    String EXTRA_BLEED_ACTIONS_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("extraBleedActionsThisTurn");
    /**
     * Optional Methuselah UUID on an attached {@code Draught of the Soul [AUS][QUI]} marking the burned vampire's controller.
     */
    String DRAUGHT_TARGET_PLAYER = "draughtTargetPlayer";
    /**
     * Boolean flag on {@code ReferendumView} forbidding minions with corruption counters from casting votes or ballots ({@code Velvet Tongue [SER]}).
     */
    String CORRUPTED_CANNOT_VOTE = "corruptedCannotVote";
    /**
     * Boolean flag on {@code ReferendumView} doubling the acting vampire's cast votes when tallying ({@code Hall of Hades' Court [TEM]}).
     */
    String DOUBLE_ACTING_VOTES = "doubleActingVotes";
    /**
     * Boolean flag on {@code ActionView} enforcing at most one Multiplier card on the acting vampire per action.
     */
    String MULTIPLIER_PLAYED = "multiplierPlayed";
    /**
     * Optional UUID of the Brujah antitribu who played {@code Unexpected Coalition} on this referendum.
     */
    String UNEXPECTED_COALITION_SUBJECT = "unexpectedCoalitionSubject";
    /**
     * Boolean flag on {@code ReferendumView} allowing capacity 5+ vampires to burn blood for votes ({@code Mob Rule}).
     */
    String MOB_RULE_ACTIVE = "mobRuleActive";
    /**
     * Optional UUID of a Contract card attached to one combatant targeting the other combatant in this combat.
     */
    String CONTRACT_CARD_ID = "contractCardId";
    /**
     * Optional UUID of the hunter minion chosen on a Contract card in this combat.
     */
    String CONTRACT_HUNTER_ID = "contractHunterId";
    /**
     * Optional UUID on a ready Banu Haqim recording the Contract card from a just-finished combat for {@code Provision of the Silsila}.
     */
    String PROVISION_SILSILA_CONTRACT_CARD = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("provisionSilsilaContractCard");
    /**
     * Optional discipline key elevated from inferior to superior until controller's next master phase ({@code Camarilla Vitae Slave}).
     */
    String VITAE_SLAVE_BOOSTED_DISCIPLINE = "vitaeSlaveBoostedDiscipline";
    /**
     * Boolean flag marking a retainer as immune to non-aggravated damage ({@code Masquer}, {@code Spiritual Protector}).
     */
    String IMMUNE_TO_NON_AGGRAVATED = "immuneToNonAggravated";
    /**
     * Boolean flag on a vampire marking that it unlocks at the end of the current turn ({@code Ghoul Messenger}).
     */
    String GHOUL_MESSENGER_UNLOCK_EOT = "ghoulMessengerUnlockEot";
    /**
     * Optional integer hand-size bonus applied during combat by {@code Nar-Sheptha} and restored when combat ends.
     */
    String NAR_SHEPTHA_HAND_BONUS = "narShepthaHandBonus";
    /**
     * Boolean flag on {@code Dr. Jest} ({@code 200375}) marking that he was unlocked at the start of his controller's turn.
     */
    String DR_JEST_ELIGIBLE = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("drJestEligible");
    /**
     * Boolean flag on {@code CombatView} indicating {@code Mariel, Lady Thunder} ({@code 200929}) ended combat and will deal 1 post-combat damage to combatants and their retainers.
     */
    String MARIEL_DAMAGE_AFTER_COMBAT = "marielDamageAfterCombat";
    /**
     * Boolean flag on {@code Smudge the Ignored} ({@code 201301}) marking that he has diablerized an older vampire for permanent +1 strength.
     */
    String SMUDGE_DIABLERIE_BONUS = "smudgeDiablerieBonus";
    /**
     * Boolean flag on {@code CombatView} marking that {@code Merrill Molitor} ({@code 200979}) has already treated 1 aggravated damage as normal in this combat.
     */
    String MERRILL_AGG_TREATED_NORMAL = "merrillAggTreatedNormal";
    /**
     * Boolean flag on {@code Azrael} ({@code 200156}) marking that he just hunted and may redirect 1 hunt blood to another controlled vampire.
     */
    String AZRAEL_HUNT_REDIRECT_READY = "azraelHuntRedirectReady";
    /**
     * Optional UUID of the controlled location bound to a {@code Grotesque} ({@code 200541}).
     */
    String GROTESQUE_LOCATION = "grotesqueLocation";
    /**
     * Optional UUID of the opposing minion from a just-ended Samedi combat for {@code Marie-Pierre} ({@code 200928}).
     */
    String MARIE_PIERRE_FOLLOWUP_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("mariePierreFollowupTarget");
    /**
     * Boolean flag on a Methuselah indicating {@code Matthew} ({@code 200961}) has activated his -1 pool Master discount for the next Master played this phase.
     */
    String MATTHEW_MASTER_DISCOUNT_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("matthewMasterDiscountReady");
    /**
     * Optional integer temporary hand-size bonus granted until end of turn (e.g. {@code Nitidas} {@code 201061}).
     */
    String TEMP_HAND_SIZE_EOT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("tempHandSizeEot");
    /**
     * Bonus discard-phase actions granted by ready uncontested permanents via {@link net.vekn.vtes.effects.AttributeEffect}.
     */
    String EXTRA_DISCARD_PHASE_ACTIONS = "extraDiscardPhaseActions";
    /**
     * Comma-separated discipline keys from {@link net.vekn.vtes.cards.Disciplines} that a card forbids its minion from using (e.g., True Brujah Celerity ban).
     */
    String FORBIDDEN_DISCIPLINES = "forbiddenDisciplines";
    /**
     * Comma-separated discipline keys from {@link net.vekn.vtes.cards.Disciplines} forbidden to the acting minion during an {@code ActionView} (e.g., {@code Arnulf Jormungandrsson}).
     */
    String FORBIDDEN_ACTION_DISCIPLINES = "forbiddenActionDisciplines";
    /**
     * Non-negative integer extra pool cost imposed on any other Methuselah contesting a unique card with this card's controller while ready (e.g., {@code Democritus}).
     */
    String CONTEST_TAX = "contestTax";
    /**
     * Boolean card marker indicating that while ready and uncontested, Master discipline cards may be played as trifles (e.g., {@code Reiner Stoschka}).
     */
    String MASTER_DISCIPLINE_CARDS_ARE_TRIFLES = "masterDisciplineCardsAreTrifles";
    /**
     * Boolean card marker indicating that while ready and uncontested, controlled vampires pay 0 blood for the Go Anarch action (e.g., {@code Brunhilde (ADV)}).
     */
    String FREE_GO_ANARCH = "freeGoAnarch";
    /**
     * Boolean weapon card marker indicating a ranged weapon is not a gun (e.g., {@code Flamethrower}, {@code Ivory Bow}).
     */
    String NOT_GUN = "notGun";
    /**
     * Positive integer normal damage dealt by an attached retainer to the opposing minion during normal strike resolution.
     */
    String RETAINER_COMBAT_DAMAGE = "retainerCombatDamage";
    /**
     * Boolean card marker restricting {@link #RETAINER_COMBAT_DAMAGE} to close range only.
     */
    String RETAINER_COMBAT_DAMAGE_CLOSE_ONLY = "retainerCombatDamageCloseOnly";
    /**
     * Optional positive integer starting life for a retainer card when employed at superior discipline level (e.g., {@code Raven Spy [ANI]}).
     */
    String SUPERIOR_LIFE = "superiorLife";
    /**
     * Boolean card marker indicating other Methuselahs cannot play Master cards targeting this card (e.g., {@code Mimir}).
     */
    String IMMUNE_TO_OTHER_PLAYER_MASTERS = "immuneToOtherPlayerMasters";
    /**
     * Boolean attached-card marker indicating other Methuselahs cannot target the attached host with actions (e.g., {@code Secure Haven}).
     */
    String HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS = "hostImmuneToOtherPlayerActions";
    /**
     * Boolean attached-card marker indicating other Methuselahs cannot target the attached host with actions while the host is ready (e.g., {@code Trophy: Safe Passage}).
     */
    String HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS_WHEN_READY = "hostImmuneToOtherPlayerActionsWhenReady";
    /**
     * Boolean card marker indicating a vampire satisfies all sect and title card requirements (e.g., {@code Vlad Tepes}).
     */
    String MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS = "meetsAllSectAndTitleRequirements";
    /**
     * Optional {@link net.vekn.vtes.enums.Title} name that a vampire counts as holding for card requirements (e.g., {@code Addison Payne} counts as {@code PRINCE}).
     */
    String COUNTS_AS_TITLE_FOR_REQUIREMENTS = "countsAsTitleForRequirements";
    /**
     * Boolean flag on {@code Bolesław Gutowski} ({@code 201528}) granting +1 strength for the current action after revealing a non-Bolesław crypt card.
     */
    String BOLESLAW_STRENGTH_BONUS = MarkerLifetime.ACTION_END.key("boleslawStrengthBonus");
    /**
     * Boolean flag on {@code Bolesław Gutowski} ({@code 201528}) marking that his once-per-action crypt reveal has been used during the current action.
     */
    String BOLESLAW_REVEAL_USED = MarkerLifetime.ACTION_END.key("boleslawRevealUsed");
    /**
     * Optional deterministic coin-flip override ({@code "HEADS"} or {@code "TAILS"}) on {@code Evan Klein} ({@code 201627}) for testing.
     */
    String EVAN_KLEIN_FORCED_FLIP = "evanKleinForcedFlip";
    /**
     * Optional UUID of the acting minion from a just-resolved bleed against {@code The Guardian}'s ({@code 201641}) controller.
     */
    String GUARDIAN_RETALIATE_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("guardianRetaliateTarget");
    /**
     * Boolean flag on a Methuselah marking that {@code Regina Blake} ({@code 201648}) paid 1 blood toward the next location card played.
     */
    String REGINA_LOCATION_DISCOUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("reginaLocationDiscount");
    /**
     * Optional UUID of the Methuselah just bled by {@code Richard de Worde} ({@code 201649}).
     */
    String RICHARD_BLEED_TARGET_PLAYER = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("richardBleedTargetPlayer");
    /**
     * Semicolon-delimited FIFO queue of pending {@link net.vekn.vtes.effects.DrawContext} entries on {@code PlayerView}.
     */
    String PENDING_DRAW_CONTEXTS = "pendingDrawContexts";
    /**
     * Semicolon-delimited tagged delayed {@link net.vekn.vtes.effects.DrawContext} entries ({@code bucket=encoded}) on {@code PlayerView}.
     */
    String DELAYED_DRAW_CONTEXTS = "delayedDrawContexts";
    /**
     * Currently active encoded {@link net.vekn.vtes.effects.DrawContext} being resolved by the draw replacement pipeline on {@code PlayerView}.
     */
    String ACTIVE_DRAW_CONTEXT = "activeDrawContext";
    /**
     * Integer count of explicit library draws queued via the draw replacement pipeline on {@code PlayerView}.
     */
    String PENDING_DIRECT_DRAWS = "pendingDirectDraws";
    /**
     * Semicolon-delimited replacement keys declined by the player for the currently active draw on {@code PlayerView}.
     */
    String DECLINED_DRAW_REPLACEMENTS = "declinedDrawReplacements";
    /**
     * Encoded selectable replacement choices ({@code value=label;;...}) on {@code PlayerView} for {@code CHOOSE_DRAW_REPLACEMENT}.
     */
    String PENDING_DRAW_REPLACEMENT_OPTIONS = "pendingDrawReplacementOptions";
    /**
     * Encoded replacement choice selected by the player from {@code CHOOSE_DRAW_REPLACEMENT} on {@code PlayerView}.
     */
    String CHOSEN_DRAW_REPLACEMENT = "chosenDrawReplacement";
    /**
     * Boolean flag on {@code GameActionView} indicating the player declined an optional draw replacement so the draw should continue to remaining candidates.
     */
    String DRAW_REPLACEMENT_DECLINED = "drawReplacementDeclined";
    /**
     * Boolean flag on {@code GameActionView} tracking whether a delayed action replacement was added on init.
     */
    String DELAYED_ACTION_REPLACEMENT_ADDED = "delayedActionReplacementAdded";
    /**
     * Boolean flag on {@code GameActionView} tracking whether a delayed combat replacement was added on init.
     */
    String DELAYED_COMBAT_REPLACEMENT_ADDED = "delayedCombatReplacementAdded";
    /**
     * Comma-separated player UUIDs on {@code CombatView} with active superior {@code Infernal Pursuit} ({@code 100980}) extra-draw-on-replace triggers.
     */
    String INFERNAL_PURSUIT_PLAYERS = "infernalPursuitPlayers";
    /**
     * Boolean flag on a permanent or vampire ({@code Learjet}, {@code Count Vladimir Rustovitch}, {@code Duality}) enabling an optional post-replace extra draw (with discard down afterward).
     */
    String EXTRA_DRAW_AFTER_REPLACE_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("extraDrawAfterReplaceReady");
    /**
     * Attribute key on {@code PlayerView} storing card replacements delayed while {@code Hagar Stone} is unlocked during controller's turn.
     */
    String DELAYED_HAGAR_REPLACEMENTS = "delayedHagarReplacements";
    /**
     * Boolean flag on {@code GameActionView} tracking whether a Hagar Stone delayed replacement was added on init.
     */
    String DELAYED_HAGAR_REPLACEMENT_ADDED = "delayedHagarReplacementAdded";
    /**
     * Integer attribute granting a temporary hand-size bonus to a combatant's controller while in combat.
     */
    String COMBAT_HAND_SIZE_BONUS = "combatHandSizeBonus";
    /**
     * Boolean attribute allowing a vampire to use Blood Sorcery ({@code [tha]}) strikes forbidden on round 1.
     */
    String ALLOWS_FIRST_ROUND_THA_STRIKE = "allowsFirstRoundThaStrike";
    /**
     * Boolean attribute marking a ready uncontested vampire that aligns non-abstaining Tremere votes with her own at referendum tally.
     */
    String ALIGNS_TREMERE_VOTES = "alignsTremereVotes";
    /**
     * Boolean attribute marking a ready uncontested vampire that counts as a member of any Blood Brother circle for {@code [san]}.
     */
    String WILDCARD_BLOOD_BROTHER_CIRCLE = "wildcardBloodBrotherCircle";
    /**
     * Boolean card marker indicating that when this retainer would lose life or be burned, its host burns blood/life instead (e.g., {@code Ilomba}).
     */
    String HOST_TAKES_RETAINER_LOSS = "hostTakesRetainerLoss";
    /**
     * Boolean card marker indicating that when a minion controlled by controller's prey would be burned, it is removed from the game instead and this card gains 1 counter (e.g., {@code Charigger, The Axe}).
     */
    String EXILE_PREY_BURNED_MINION_FOR_COUNTER = "exilePreyBurnedMinionForCounter";
    /**
     * Positive integer extra pool awarded to the predator when they oust their prey while controlling this card in play (e.g., {@code War of Ages}, {@code Khabar: Glory}).
     */
    String PREDATOR_OUST_POOL_BONUS = "predatorOustPoolBonus";
    /**
     * Boolean card marker indicating a card with {@link #PREDATOR_OUST_POOL_BONUS} burns itself when awarding the bonus (e.g., {@code War of Ages}).
     */
    String BURN_ON_PREDATOR_OUST = "burnOnPredatorOust";
    /**
     * Optional {@link net.vekn.vtes.enums.Sect} name: when the attached vampire is diablerized by a vampire of this sect, this attached card transfers to the diablerist (e.g., {@code Regent}).
     */
    String TRANSFER_ON_DIABLERIE_SECT = "transferOnDiablerieSect";
    /**
     * Boolean card marker on a diablerie action modifier indicating each ready vampire controlled by the beneficiary gains blood equal to the diablerized vampire's blood (e.g., {@code Ritual of the Bitter Rose}).
     */
    String DISTRIBUTE_DIABLERIE_BLOOD = "distributeDiablerieBlood";
    /**
     * Positive integer bleed bonus granted by burning this attached card when the host resolves a bleed against the card's recorded {@link #TARGET_PLAYER} (e.g., {@code Spying Mission}).
     */
    String BURN_ATTACHED_FOR_TARGET_BLEED_BONUS = "burnAttachedForTargetBleedBonus";
    /**
     * Comma-separated {@code cardId:minCount} attachment requirements for Burn Option eligibility checks (e.g., {@code Transcendent Laibon}).
     */
    String BURN_OPTION_REQUIRED_ATTACHMENTS = "burnOptionRequiredAttachments";
    /**
     * Integer taint counter count placed on a minion by {@code Barbaro Lucchese} ({@code 200166}).
     */
    String BARBARO_TAINT_COUNTERS = "barbaroTaintCounters";
    /**
     * Integer burn counter count placed on {@code Byzar} ({@code 200229}) when replacing burn events; at 3 counters he is removed from the game.
     */
    String BYZAR_BURN_COUNTERS = "byzarBurnCounters";
    /**
     * Boolean card marker indicating that when this controlled in-play vampire would be burned, it instead gains 1 burn counter and moves to torpor (removing from game at 3 counters, e.g., {@code Byzar}).
     */
    String BURN_REPLACES_WITH_TORPOR_AND_COUNTERS = "burnReplacesWithTorporAndCounters";
    /**
     * Boolean flag on an {@code ActionView} / {@code ReferendumView} preventing Camarilla vampires from casting votes or ballots (e.g., {@code Bruce de Guy}).
     */
    String BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES = MarkerLifetime.ACTION_END.key("bruceDeGuyBlockCamarillaVotes");
    /**
     * Boolean card marker indicating this minion cannot play reaction cards while ready and uncontested (e.g., {@code Basir}).
     */
    String CANNOT_PLAY_REACTION_CARDS = "cannotPlayReactionCards";
    /**
     * Boolean flag on a Methuselah marking that {@code Baldesar Rossellini} ({@code 200164}) is reducing the next location or equipment cost this turn by 1 blood or pool.
     */
    String BALDESAR_DISCOUNT_ARMED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("baldesarDiscountArmed");
    /**
     * Boolean flag on {@code César Holfield} ({@code 200261}) marking that he hunted during controller's minion phase this turn.
     */
    String CESAR_HUNTED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("cesarHuntedThisTurn");
    /**
     * Boolean flag on {@code Cedric} ({@code 200257}) marking that he successfully blocked a directed action and may burn 1 blood to unlock when the action ends.
     */
    String CEDRIC_BLOCKED_DIRECTED_ACTION = MarkerLifetime.ACTION_END.key("cedricBlockedDirectedAction");
    /**
     * UUID on {@code Count Jocalo} ({@code 200294}) recording the predator/prey Methuselah whose hand can be peeked after their discard-phase action.
     */
    String COUNT_JOCALO_PEEK_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("countJocaloPeekTarget");
    /**
     * String attribute on {@code Count Jocalo} ({@code 200294}) recording the last predator/prey player UUID whose hand was peeked.
     */
    String COUNT_JOCALO_LAST_PEEKED_PLAYER = "countJocaloLastPeekedPlayer";
    /**
     * Combat-scoped boolean flag on {@code Count Vladimir Rustovitch} ({@code 200296}) enabling an optional extra draw after replacing a combat card he played.
     */
    String VLADIMIR_EXTRA_DRAW_READY = MarkerLifetime.COMBAT_END.key("vladimirExtraDrawReady");
    /**
     * Serialized vampire attribute storing the minion UUID {@code Christopher Houghton} ({@code 200274}) marked during unlock.
     */
    String CHRISTOPHER_MARKED_MINION = "christopherMarkedMinion";
    /**
     * Boolean flag on a cancelled {@code GameActionView} indicating its card-play cost must still be paid (e.g., {@code Diana Iadanza}).
     */
    String COST_STILL_PAID = "costStillPaid";
    /**
     * Comma-separated {@code KIND:subjectId:cardId} entries on an {@code ActionView} recording cancelled reaction/modifier cards so they cannot be replayed ({@code [ANK 20190104]}).
     */
    String CANCELLED_PLAYED_CARDS = MarkerLifetime.ACTION_END.key("cancelledPlayedCards");
    /**
     * Comma-separated minion UUIDs on a {@code ReferendumView} that have already cast a vote or ballot (used to charge blood-to-vote-against at most once per {@code [ANK 20221019]}).
     */
    String REFERENDUM_BLOOD_VOTE_PAID = "referendumBloodVotePaid";
    /**
     * Boolean flag on an animal retainer converted into an Animal Ally by {@code Demdemeh} ({@code 200333}), granting +1 strength while it has 3+ life.
     */
    String DEMDEMEH_CONVERTED_ALLY = "demdemehConvertedAlly";
    /**
     * Integer original starting life remembered on a retainer converted into an ally (e.g., {@code Demdemeh} {@code [LSJ 20051116-1]}).
     */
    String STARTING_LIFE = "startingLife";
    /**
     * UUID of the vampire marked by {@code Donatello Giovanni} ({@code 200366}) during prey's unlock phase until controller's next unlock phase.
     */
    String DONATELLO_MARKED_VAMPIRE = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("donatelloMarkedVampire");
    /**
     * Boolean flag on {@code Dr. Solomon Grey} ({@code 200383}) ensuring his 1-pool enter-play cost is paid exactly once per play entry.
     */
    String SOLOMON_ENTER_PLAY_PAID = "solomonEnterPlayPaid";
    /**
     * Comma-separated {@code minionId=FOR|AGAINST} entries on a {@code ReferendumView} enforcing forced vote/ballot alignment for the rest of polling (e.g., {@code Ellison Humboldt}, {@code Michael Luther}).
     */
    String REFERENDUM_FORCED_SIDE_BY_MINION = "referendumForcedSideByMinion";
    /**
     * Comma-separated player UUIDs on a {@code ReferendumView} who have already burned a Political Action card from hand for a vote in this referendum.
     */
    String POLITICAL_CARD_VOTE_BURNED_PLAYERS = "politicalCardVoteBurnedPlayers";
    /**
     * Boolean flag on {@code Enkidu, The Noah} ({@code 200424}) marking that he successfully employed a retainer this turn (cleared by his end-of-turn unlock trigger).
     */
    String ENKIDU_EMPLOYED_RETAINER_THIS_TURN = "enkiduEmployedRetainerThisTurn";
    /**
     * Boolean flag on {@code Erlik} ({@code 200434}) marking that his enter-play pre-contest blood-distribution window is open ({@code [LSJ 20080526]}).
     */
    String ERLIK_ENTER_PLAY_PENDING = "erlikEnterPlayPending";
    /**
     * Boolean flag on {@code Gualtiero Ghiberti} ({@code 200542}) enforcing his once-per-player-turn Necromancy boost ({@code [ANK 20180719-4]}).
     */
    String GUALTIERO_USED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("gualtieroUsedThisTurn");
    /**
     * Integer bonus damage/blood-burn granted by {@code Gualtiero Ghiberti} ({@code 200542}) on an active action or combat strike.
     */
    String GUALTIERO_BONUS_DAMAGE = "gualtieroBonusDamage";
    /**
     * Boolean flag on {@code Grotesque} ({@code 200541}) marking that its mandatory enter-play location binding is pending.
     */
    String GROTESQUE_BIND_PENDING = "grotesqueBindPending";
    /**
     * Comma-separated younger vampire UUIDs who attempted and failed to block {@code Gwyedd} ({@code 200556})'s undirected action.
     */
    String GWYEDD_FAILED_BLOCKERS = MarkerLifetime.ACTION_END.key("gwyeddFailedBlockers");
    /**
     * Optional Methuselah UUID of the opposing minion's controller when {@code Hector Trelane} ({@code 200582}) commits Amaranth in combat ({@code [LSJ 20091210]}).
     */
    String HECTOR_AMARANTH_OPPONENT_PLAYER = "hectorAmaranthOpponentPlayer";
    /**
     * Boolean idempotency flag on {@code CombatView} indicating {@code Hector Trelane} ({@code 200582})'s 4-pool opponent reward has already been granted.
     */
    String HECTOR_COMBAT_POOL_GRANTED = "hectorCombatPoolGranted";
    /**
     * Boolean card marker indicating a minion cannot have or use equipment (e.g., {@code Helen Fairchild} {@code 200585}).
     */
    String CANNOT_HAVE_OR_USE_EQUIPMENT = "cannotHaveOrUseEquipment";
    /**
     * Boolean card marker indicating any other vampire contesting this vampire's title must yield during their unlock phase (e.g., {@code Hardestadt} {@code 200568}).
     */
    String TITLE_CONTEST_FORCE_YIELD = "titleContestForceYield";
    /**
     * Boolean flag on {@code Herbert Westin} ({@code 200591}) marking that he just performed a successful equip action and controller may draw 1 card.
     */
    String HERBERT_EQUIP_DRAW_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("herbertEquipDrawReady");
    /**
     * Optional Methuselah UUID on {@code Icarus, The Manchurian} ({@code 200619}) whose hand may be looked at after a successful bleed.
     */
    String ICARUS_BLEED_PEEK_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("icarusBleedPeekTarget");
    /**
     * Boolean flag on an attached card indicating it was stashed face-down under {@code Hukros} ({@code 200612}) and is playable by him as if from hand.
     */
    String HUKROS_STASHED_CARD = "hukrosStashedCard";
    /**
     * Optional Methuselah UUID on a card or game view recording a viewer allowed to privately inspect a revealed hidden card (e.g., {@code Harrod} {@code 200573}, {@code Hukros} {@code 200612}).
     */
    String PRIVATE_PEEK_VIEWER = "privatePeekViewer";
    /**
     * Optional Methuselah UUID on a card recording the target Methuselah whose hand was privately revealed to {@link #PRIVATE_PEEK_VIEWER} (e.g., {@code Icarus} {@code 200619}, {@code Iris Bennett} {@code 200641}).
     */
    String PRIVATE_PEEK_HAND_TARGET = "privatePeekHandTarget";
    /**
     * Integer counter of pending extra draws on {@code Ira Rivers} ({@code 200639}) triggered by playing cards requiring Auspex.
     */
    String IRA_EXTRA_DRAW_COUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("iraExtraDrawCount");
    /**
     * Scoped integer count of pending Master: Discipline searches on {@code Husamettin} ({@code 200614}).
     */
    String HUSAMETTIN_DISCIPLINE_SEARCH_COUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("husamettinDisciplineSearchCount");
    /**
     * Boolean flag on {@code Huldu, The Desecrator} ({@code 201757}) marking that her once-per-combat damage prevention has been used in the current combat.
     */
    String HULDU_COMBAT_PREVENT_USED = MarkerLifetime.COMBAT_END.key("hulduCombatPreventUsed");
    /**
     * Boolean flag on {@code Inez "Nurse216" Villagrande} ({@code 200632}) marking that her enter-play pre-contest Innocence power search is pending ({@code [LSJ 20080526]}).
     */
    String INEZ_ENTER_PLAY_PENDING = "inezEnterPlayPending";
    /**
     * Semicolon-delimited {@code actionId} / combat card UUIDs played by {@code Henry Taylor} ({@code 200590}) during the most recent resolving action.
     */
    String HENRY_COMBAT_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("henryCombatCards");
    /**
     * Boolean flag on {@code Ilonka} ({@code 201673}) indicating her controller has looked at the bleeding Methuselah's hand and is deciding whether to randomly discard a card.
     */
    String ILONKA_HAND_PEEKED = "ilonkaHandPeeked";
    /**
     * Optional Methuselah UUID of the bleeding player whose hand {@code Ilonka} ({@code 201673}) may peek after a successful bleed against her controller.
     */
    String ILONKA_PENDING_VICTIM_PLAYER = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ilonkaPendingVictimPlayer");
    /**
     * Optional Methuselah UUID of the bleeding player in {@code Ilonka}'s pending post-bleed prompt.
     */
    String ILONKA_PENDING_ACTOR_PLAYER = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ilonkaPendingActorPlayer");
    /**
     * Serialized boolean marker on {@code Ian Carfax} ({@code 201697}) when eligible to unlock after combat.
     */
    String IAN_CARFAX_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ianCarfaxUnlockReady");
    /**
     * Serialized UUID attribute on {@code Hecate} ({@code 200580}) naming the Methuselah she just bled.
     */
    String HECATE_BLEED_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("hecateBleedTarget");
    /**
     * Optional Methuselah UUID recording who canceled a {@code GameActionView} or {@code ReferendumView} (e.g., {@code Johannes Castelein} {@code 200713}).
     */
    String CANCELING_PLAYER = "cancelingPlayer";
    /**
     * Optional vampire UUID on {@code Jack Drake} ({@code 200655}) naming a younger vampire that just entered play from controller's uncontrolled region and may burn 1 blood to become Anarch.
     */
    String JACK_DRAKE_ANARCH_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackDrakeAnarchTarget");
    /**
     * Optional card UUID on {@code Jara Drory} ({@code 200677}) recording the card randomly peeked from predator's hand during unlock phase for optional 1-blood ash-heap swap.
     */
    String JARA_PEEKED_CARD = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("jaraPeekedCard");
    /**
     * Optional vampire UUID on {@code CombatView} recording the blocking vampire that must burn 1 blood after combat ends with {@code Jason, The World's Voice} ({@code 200679}).
     */
    String JASON_COMBAT_BLOCKER_BURN = MarkerLifetime.COMBAT_END.key("jasonCombatBlockerBurn");
    /**
     * Optional test-hook card UUID on {@code Josef von Bauren} ({@code 200720}) forcing deterministic random-discard selection.
     */
    String JOSEF_FORCED_DISCARD_CARD = "josefForcedDiscardCard";
    /**
     * Optional test-hook comma-separated card UUIDs on {@code Jaggedy Andy} ({@code 200665}) forcing deterministic random-discard selection on torpor.
     */
    String JAGGEDY_ANDY_FORCED_DISCARDS = "jaggedyAndyForcedDiscards";
    /**
     * Boolean flag on a hunting ground permanent indicating its effects are canceled until the end of the turn (e.g., {@code Klaus van der Veken} {@code 200788}).
     */
    String HUNTING_GROUND_CANCELLED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("huntingGroundCancelled");
    /**
     * Optional ally entity UUID on {@code ActionView} queued to burn at the end of the action because it blocked {@code Kamiri wa Itherero} ({@code 200749}) and combat occurred.
     */
    String KAMIRI_BURN_BLOCKING_ALLY = MarkerLifetime.ACTION_END.key("kamiriBurnBlockingAlly");
    /**
     * Optional vampire entity UUID on {@code ReferendumView} treated as Camarilla for voter-sect checks because it played a Camarilla-requiring referendum card via a play-as alias (e.g., {@code Closed Session} played by {@code Karl Schrekt} or merged {@code Kemintiri ADV}).
     */
    String CAMARILLA_ALIAS_VOTER = "camarillaAliasVoter";
    /**
     * Optional card UUID on {@code Kurt Densch} ({@code 200795}) recording the top library card peeked during his controller's unlock phase.
     */
    String KURT_DENSCH_PEEKED_CARD = MarkerLifetime.UNLOCK_PHASE_END.key("kurtDenschPeekedCard");
    /**
     * Boolean card marker indicating this vampire cannot receive any political title (e.g., {@code Lena Rowe} {@code 200830}).
     */
    String CANNOT_RECEIVE_TITLE = "cannotReceiveTitle";
    /**
     * Boolean card marker indicating this Imbued does not gain a conviction as normal when entering play (e.g., {@code Liz "Ticket312" Thornton} {@code 200846}).
     */
    String NO_ENTER_PLAY_CONVICTION = "noEnterPlayConviction";
    /**
     * Combat-round stamp {@code "<combatId>:<round>"} on a stolen equipment item locking it from use until the next combat round ({@code [LSJ 19980206]}).
     */
    String STOLEN_EQUIPMENT_ROUND = MarkerLifetime.COMBAT_END.key("stolenEquipmentRound");
    /**
     * Boolean flag on {@code ActionView} recording that the blocking minion actually transitioned from unlocked to locked for this successful block.
     */
    String BLOCKER_LOCKED_BY_BLOCK = MarkerLifetime.ACTION_END.key("blockerLockedByBlock");
    /**
     * Boolean card marker forbidding this minion from maneuvering to long range (e.g., {@code Lorrie Dunsirn} {@code 200859}).
     */
    String CANNOT_MANEUVER_TO_LONG = "cannotManeuverToLong";
    /**
     * Boolean card marker forbidding this minion from pressing to end combat (e.g., {@code Lorrie Dunsirn} {@code 200859}).
     */
    String CANNOT_PRESS_TO_END = "cannotPressToEnd";
    /**
     * Boolean card marker forbidding this minion from pressing to continue combat (e.g., {@code Mukhtar Bey} {@code 201021}).
     */
    String CANNOT_PRESS_TO_CONTINUE = "cannotPressToContinue";
    /**
     * Integer hand-size bonus on {@code PlayerView} granted by {@code Luc} ({@code 200866}) until controller's next unlock phase.
     */
    String LUC_HAND_SIZE_BONUS = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("lucHandSizeBonus");
    /**
     * Optional vampire UUID on {@code ReferendumView} silenced from casting votes or ballots by {@code Laszlo Mirac} ({@code 200815}).
     */
    String LASZLO_SILENCED_VAMPIRE = "laszloSilencedVampire";
    /**
     * Optional target Methuselah UUID on {@code Le Dinh Tho} ({@code 200824}) awaiting post-resolution hand-card discard choice.
     */
    String LE_DINH_THO_PENDING_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("leDinhThoPendingTarget");
    /**
     * Boolean card marker indicating controller and this vampire may play cards requiring any clan and/or sect as if she belonged to that clan/sect ({@code Mata Hari} {@code 200955}).
     */
    String PLAY_AS_ANY_CLAN_AND_SECT = "playAsAnyClanAndSect";
    /**
     * Combat-scoped boolean flag on {@code Merrill Molitor} ({@code 200979}) indicating the player armed his optional once-per-combat treat-1-aggravated-as-normal ability during damage resolution.
     */
    String MERRILL_AGG_ARMED = MarkerLifetime.COMBAT_END.key("merrillAggArmed");
    /**
     * Boolean flag on {@code Maris Streck} ({@code 200935}) marking that her top-5 library rearrangement follow-up is pending after her action resolves.
     */
    String MARIS_REARRANGE_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("marisRearrangePending");
    /**
     * Action-scoped boolean flag on {@code Maskini} ({@code 200953}) recording that he attempted and failed to block during the active action.
     */
    String MASKINI_FAILED_BLOCK = MarkerLifetime.ACTION_END.key("maskiniFailedBlock");
    /**
     * Boolean flag on {@code Marta} ({@code 200941}) marking that she just diablerized an older vampire and may optionally gain 1 blood.
     */
    String MARTA_DIABLERIE_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("martaDiablerieReady");
    /**
     * Boolean flag on {@code Maureen, Dark Priestess} ({@code 200964}) marking that a successful Baali/[dai] action resolved and controller may gain 1 pool.
     */
    String MAUREEN_POOL_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("maureenPoolReady");
    /**
     * Serialized CSV of combat card entity UUIDs played by {@code Marthe Dizier} ({@code 200942}) during the active combat.
     */
    String MARTHE_COMBAT_CARDS = "martheCombatCards";
    /**
     * Serialized CSV of recoverable ash-heap card entity UUIDs promoted when {@code Marthe Dizier} ({@code 200942}) finishes a combat.
     */
    String MARTHE_RECOVERABLE_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("martheRecoverableCards");
    /**
     * Boolean flag on {@code Matasuntha} ({@code 200956}) marking that she just successfully bled and controller may gain 1 pool.
     */
    String MATASUNTHA_POOL_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("matasunthaPoolReady");
    /**
     * Pending vote count of a titled vampire just burned by {@code Monty Coven} ({@code 201008}), cleared at discard phase end or next action declaration.
     */
    String MONTY_PENDING_TITLE_VOTES = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("montyPendingTitleVotes");
    /**
     * Persistent in-play counter on {@code Mugur Sabau} ({@code 201018}) tracking stacking +1 bleed bonuses from committed diableries.
     */
    String MUGUR_DIABLERIE_BLEED = "mugurDiablerieBleed";
    /**
     * Serialized CSV of up to 3 top library card UUIDs peeked by {@code Myrna Goldman} ({@code 201028}) during her controller's unlock phase.
     */
    String MYRNA_PEEKED_TOP3 = MarkerLifetime.UNLOCK_PHASE_END.key("myrnaPeekedTop3");
    /**
     * Boolean card marker granting controller 2 base master phase actions instead of 1 while ready (e.g., {@code Nana Buruku} {@code 201035}).
     */
    String TWO_BASE_MASTER_PHASE_ACTIONS = "twoBaseMasterPhaseActions";
    /**
     * Boolean flag on {@code GameActionView} marking that an external combat-card replacement delay (e.g., {@code Nedal, The Careless} {@code 201040}) was applied and persists even if cancelled.
     */
    String EXTERNAL_COMBAT_DELAY_APPLIED = "externalCombatDelayApplied";
    /**
     * Master-phase-scoped boolean flag on {@code Nonu Dis} ({@code 201608}) armed after controller plays a Master card during their master phase.
     */
    String NONU_DIS_BLOOD_READY = MarkerLifetime.MASTER_PHASE_END.key("nonuDisBloodReady");
    /**
     * Combat-scoped CSV of opposing controller's hand card UUIDs peeked by {@code Nkechi} ({@code 201063}) before range on round 1.
     */
    String NKECHI_PEEKED_HAND = MarkerLifetime.COMBAT_END.key("nkechiPeekedHand");
    /**
     * Action-scoped target vampire UUID granted intercept by {@code Oskar Anasov} ({@code 201646}).
     */
    String OSKAR_INTERCEPT_RECIPIENT = MarkerLifetime.ACTION_END.key("oskarInterceptRecipient");
    /**
     * Action-scoped cumulative intercept bonus granted by {@code Oskar Anasov} ({@code 201646}).
     */
    String OSKAR_INTERCEPT_BONUS = MarkerLifetime.ACTION_END.key("oskarInterceptBonus");
    /**
     * Serialized Blood Brother circle token chosen by {@code New Blood} ({@code 201052}).
     */
    String NEW_BLOOD_CIRCLE = "newBloodCircle";
    /**
     * Boolean flag on {@code Paulo de Castille} ({@code 201104}) armed after entering play during controller's influence phase.
     */
    String PAULO_BLOOD_READY = "pauloBloodReady";
    /**
     * Boolean flag on {@code Qufur am-Heru} ({@code 201143}) set when burned from play into ash heap, awaiting owner's next influence phase.
     */
    String QUFUR_RETURN_PENDING = "qufurReturnPending";
    /**
     * Boolean flag on {@code Qufur am-Heru} ({@code 201143}) active during owner's next influence phase after being burned from play.
     */
    String QUFUR_RETURN_ACTIVE = "qufurReturnActive";
    /**
     * Boolean flag on {@code Queen Anne (G6)} ({@code 201647}) armed after she diablerizes a vampire so she may optionally unlock.
     */
    String QUEEN_ANNE_G6_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("queenAnneG6UnlockReady");
    /**
     * Persistent flag on {@code Paolo Sardenzo} ({@code 201092}) marking whether pre-existing wraiths have been seeded when Paolo entered play.
     */
    String PAOLO_WRAITHS_SEEDED = "paoloWraithsSeeded";
    /**
     * Combat-scoped CSV of opposing controller's hand card UUIDs peeked by {@code Ryder} ({@code 201215}) before range on round 1.
     */
    String RYDER_PEEKED_HAND = MarkerLifetime.COMBAT_END.key("ryderPeekedHand");
    /**
     * Master-phase-scoped CSV of top library card UUIDs peeked by {@code Reverend Adams (ADV)} ({@code 201181}).
     */
    String REVEREND_ADAMS_ADV_PEEKED = MarkerLifetime.MASTER_PHASE_END.key("reverendAdamsAdvPeeked");
    /**
     * Unlock-phase-scoped boolean flag on {@code Rigby, Crusade Vanguard} ({@code 201190}) awaiting predator bishop blood choice.
     */
    String RIGBY_PENDING_BLOOD = MarkerLifetime.UNLOCK_PHASE_END.key("rigbyPendingBlood");
    /**
     * Temporary PAY_COST ID on {@code Regina Blake} ({@code 201648}) marking blood already contributed to the active PAY_COST view.
     */
    String REGINA_PAY_COST_ID = "reginaPayCostId";
    /**
     * Post-hunt boolean flag on {@code Rabbat, The Sewer Goddess} ({@code 201147}) allowing 1 hunt blood transfer to pool.
     */
    String RABBAT_HUNT_POOL_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("rabbatHuntPoolReady");
    /**
     * Final {@link net.vekn.vtes.enums.CombatRange} of the previous round stored on {@code CombatView} (e.g., {@code Seren Sukardi} {@code 201265}).
     */
    String PREV_ROUND_RANGE = "prevRoundRange";
    /**
     * Action-scoped boolean flag marking {@code Spleen, Georgio Gutterpunk} ({@code 201311}) pre-block-resolution blood burn has already fired.
     */
    String SPLEEN_PRE_BLOCK_BURNED = "spleenPreBlockBurned";
    /**
     * Action-scoped boolean flag marking that the acting minion equipped an electronic equipment card from controller's hand during this action ({@code Synner-G} {@code 201332}).
     */
    String SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND = "synnerGElectronicEquipFromHand";
    /**
     * Transient action UUID placed on an electronic equipment card when it leaves {@code HAND}/{@code AS_IS_PLAYED} for {@code IN_PLAY} so {@code attachView} can attribute it to the active action.
     */
    String EQUIPPED_FROM_HAND_ACTION_ID = "equippedFromHandActionId";
    /**
     * Action-scoped boolean flag marking {@code Schuyler} ({@code 201252}) prey ash-heap-to-library return has been used for this block.
     */
    String SCHUYLER_PREY_RETURN_USED = "schuylerPreyReturnUsed";
    /**
     * Turn-scoped boolean flag on {@code Sybren van Oosten} ({@code 201570}) armed when his referendum passes so controller may optionally unlock him.
     */
    String SYBREN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("sybrenUnlockReady");
    /**
     * Private card-ID / name reveal recorded on {@code Slag} ({@code 201298}) for controller without leaking to public action log.
     */
    String SLAG_PEEKED_CARD = "slagPeekedCard";
    /**
     * Private CSV of hand card UUIDs recorded on {@code Sennadurek} ({@code 201263}) when a Methuselah loses The Edge on another player's turn.
     */
    String SENNADUREK_REVEALED_HAND = "sennadurekRevealedHand";
    /**
     * Boolean flag on {@code Seterpenre} ({@code 201269}) armed when entering play (including contested per {@code [LSJ 20080526]}) awaiting up to 4 Discipline card placements.
     */
    String SETERPENRE_ENTER_PENDING = "seterpenreEnterPending";
    /**
     * Persistent in-play flag on {@code Seterpenre} ({@code 201269}) recording that his enter-play ability has been armed for the current play lifetime (cleared on leaving play).
     */
    String SETERPENRE_ENTER_SEEN = "seterpenreEnterSeen";
    /**
     * Transient boolean flag on {@code GameActionView} recording that playing an out-of-turn Master armed {@code Synesios} ({@code 201331}) so cancelling argument gathering can roll it back.
     */
    String SYNESIOS_OOT_ARMED = "synesiosOotArmed";
    /**
     * Turn-scoped boolean flag on {@code Synesios} ({@code 201331}) armed as controller plays an out-of-turn master card.
     */
    String SYNESIOS_OOT_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("synesiosOotReady");
    /**
     * Action-scoped boolean flag marking {@code Tears, The Dark Pierrot} ({@code 201351}) pre-combat 1-blood burn has fired.
     */
    String TEARS_BLOCKED_BURNED = "tearsBlockedBurned";
    /**
     * Referendum-scoped boolean flag marking {@code Terrifisto} ({@code 201358}) post-tally 2-damage ability has been used.
     */
    String TERRIFISTO_POST_TALLY_USED = "terrifistoPostTallyUsed";
    /**
     * Transient player UUID placed on an equipment card moving from {@code HAND}/{@code AS_IS_PLAYED} to {@code IN_PLAY} so {@code View.attachView} can trigger {@code Topaz} ({@code 201382}).
     */
    String EQUIPPED_FROM_HAND_CONTROLLER = "equippedFromHandController";
    /**
     * Turn-scoped equipment card UUID on {@code Topaz} ({@code 201382}) awaiting optional prey-hand equipment swap.
     */
    String TOPAZ_EQUIP_ORIGINAL_CARD = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("topazEquipOriginalCard");
    /**
     * Turn-scoped CSV of prey hand card UUIDs privately peeked by {@code Topaz} ({@code 201382}).
     */
    String TOPAZ_PEEKED_HAND = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("topazPeekedHand");
    /**
     * Turn-scoped Methuselah UUID on {@code Troglodytia} ({@code 201387}) armed after any Methuselah plays a master card.
     */
    String TROGLODYTIA_MASTER_PEEK_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("troglodytiaMasterPeekTarget");
    /**
     * Turn-scoped CSV of hand card UUIDs privately peeked by {@code Troglodytia} ({@code 201387}).
     */
    String TROGLODYTIA_PEEKED_HAND = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("troglodytiaPeekedHand");
    /**
     * Unlock-phase-scoped boolean flag on {@code Tiberius, The Scandalmonger} ({@code 201371}) enforcing once per unlock phase.
     */
    String TIBERIUS_PEEKED_UNLOCK = MarkerLifetime.UNLOCK_PHASE_END.key("tiberiusPeekedUnlock");
    /**
     * Unlock-phase-scoped top prey library card UUID privately peeked by {@code Tiberius, The Scandalmonger} ({@code 201371}).
     */
    String TIBERIUS_PEEKED_CARD = MarkerLifetime.UNLOCK_PHASE_END.key("tiberiusPeekedCard");
    /**
     * Referendum UUID stored on a Camarilla Banu Haqim marking it already used {@code Tegyrius (ADV)} ({@code 201353})'s +1 vote ability in that referendum.
     */
    String TEGYRIUS_ADV_VOTE_USED_REF = "tegyriusAdvVoteUsedRef";
    /**
     * Action-scoped boolean flag marking {@code The unnamed} ({@code 201411}) successfully bled and controller may optionally gain 2 pool.
     */
    String UNNAMED_BLEED_POOL_READY = "unnamedBleedPoolReady";
    /**
     * Round-scoped boolean flag on {@code CombatView} marking {@code Valerius Maior} ({@code 201421}) struck with a Blood Sorcery ({@code [tha]}) strike this round.
     */
    String VALERIUS_THA_STRUCK = "valeriusThaStruck";
    /**
     * Round-scoped minion UUID on {@code CombatView} restricting its limited additional strike to strikes requiring Blood Sorcery ({@code [tha]}).
     */
    String VALERIUS_THA_ONLY_STRIKE = "valeriusThaOnlyStrike";
    /**
     * Action-scoped boolean flag forbidding the acting minion from playing action modifier or combat cards requiring {@code [chi]} or {@code [obf]} ({@code Valerius Maior (ADV)} {@code 201422}, {@code [LSJ 20050607-1]}).
     */
    String VALERIUS_ADV_FORBID_CHI_OBF = "valeriusAdvForbidChiObf";
    /**
     * Boolean flag on {@code Victor Pelletier} ({@code 201440}) armed when entering play (before contest per {@code [LSJ 20080526]}) awaiting optional title purchase.
     */
    String VICTOR_PELLETIER_ENTER_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("victorPelletierEnterPending");
    /**
     * Persistent in-play flag on {@code Victor Pelletier} ({@code 201440}) recording his enter-play title offer was armed for the current play lifetime (cleared on leaving play).
     */
    String VICTOR_PELLETIER_ENTER_SEEN = "victorPelletierEnterSeen";
    /**
     * Boolean flag on a played library card marking that when it would be burned it must be moved to {@link net.vekn.vtes.enums.Region#REMOVED} instead ({@code Vestgeir} {@code 201437}).
     */
    String REMOVE_FROM_GAME_WHEN_BURNED = "removeFromGameWhenBurned";
    /**
     * Action-scoped boolean flag marking {@code Vasiliy Vasilevich} ({@code 201429}) successfully bled controller's prey for at least 1 pool.
     */
    String VASILIY_BLED_PREY = "vasiliyBledPrey";
    /**
     * Action-scoped boolean flag marking the acting minion equipped a vehicle from controller's hand during this action ({@code Vulture} {@code 201460}).
     */
    String VULTURE_VEHICLE_EQUIP_FROM_HAND = "vultureVehicleEquipFromHand";
    /**
     * Transient card entity UUID on {@code GameView} recording the played {@code Golconda: Inner Peace} card awaiting cancel-prompt resolution ({@code Victor Donaldson} {@code 201438}).
     */
    String PENDING_GOLCONDA_CARD_ID = "pendingGolcondaCardId";
    /**
     * Transient player UUID on {@code GameView} recording the Methuselah who played {@code Golconda: Inner Peace} awaiting cancel-prompt resolution ({@code Victor Donaldson} {@code 201438}).
     */
    String PENDING_GOLCONDA_PLAYER = "pendingGolcondaPlayer";
    /**
     * Action-scoped boolean flag marking {@code Xian "DziDzat155" Quan} ({@code 201481}) successfully blocked a monster during this action.
     */
    String XIAN_BLOCKED_MONSTER = "xianBlockedMonster";
    /**
     * Turn-scoped integer count of optional extra draws armed by {@code Yseult} ({@code 201492}) after replacing cards requiring Melpominee ({@code [mel]}).
     */
    String YSEULT_EXTRA_DRAWS_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("yseultExtraDrawsPending");
    /**
     * Action-scoped integer count of additional allies/retainers {@code Zhenga} ({@code 201506}) may recruit/employ from hand after her announced recruit/employ action succeeds.
     */
    String ZHENGA_EXTRA_DEPLOYS = "zhengaExtraDeploys";
    /**
     * Action-scoped Methuselah UUID recording who {@code Zygodat} ({@code 201511}) successfully bled for pool loss so she may optionally burn 2 cards from their library.
     */
    String ZYGODAT_BLED_PLAYER = "zygodatBledPlayer";
    /**
     * Action-scoped boolean flag forbidding any further action modifiers from being played on this action ({@code Approximation of Loyalty [PRE]} {@code 100078}).
     */
    String NO_MORE_ACTION_MODIFIERS = "noMoreActionModifiers";
    /**
     * Action-scoped comma-separated card entity UUIDs played by the acting minion during this action ({@code The Art of Memory} {@code 100097}).
     */
    String PLAYED_BY_ACTOR_CARDS = "playedByActorCards";
    /**
     * Action-scoped boolean flag marking {@code The Art of Memory} ({@code 100097}) retrieval pending on action success.
     */
    String ART_OF_MEMORY_PENDING = "artOfMemoryPending";
    /**
     * Attached-card attribute storing the blocking vampire's controller UUID targeted by {@code Bear-Baiting} ({@code 100144}) for {@code +2 bleed}.
     */
    String BEAR_BAITING_TARGET_PLAYER = "bearBaitingTargetPlayer";
    /**
     * In-play boolean flag marking a card temporarily acting as a combat ally that must be burned when combat ends or is canceled ({@code Blood Brother Ambush} {@code 100195}, {@code Conscripted Statue [VIS]} {@code 100412}).
     */
    String TEMP_COMBAT_ALLY = "tempCombatAlly";
    /**
     * Action-scoped boolean flag marking {@code Blood Brother Ambush} ({@code 100195}) active so combat begins immediately without further modifiers.
     */
    String BLOOD_BROTHER_AMBUSH_ACTIVE = "bloodBrotherAmbushActive";
    /**
     * Turn-scoped comma-separated clan names forbidden from blocking this vampire for the remainder of the turn ({@code Clan Loyalty} {@code 100354}).
     */
    String CLAN_LOYALTY_FORBIDDEN_CLANS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("clanLoyaltyForbiddenClans");
    /**
     * Action/combat-scoped minion UUID receiving 1 environmental damage during strike resolution at close range ({@code Conscripted Statue [vis]} {@code 100412}).
     */
    String CONSCRIPTED_STATUE_DAMAGE_TARGET = "conscriptedStatueDamageTarget";
    /**
     * Turn-scoped integer count on {@code PlayerView} auto-passing the next referendum called by a vampire controlled by this player this turn ({@code Cryptic Rider} {@code 100478}).
     */
    String AUTO_PASS_NEXT_REFERENDUM_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("autoPassNextReferendumThisTurn");
    /**
     * Action-scoped boolean flag marking {@code Din of the Damned} ({@code 100544}) active on this action (equipment/conviction grant no intercept; intercept reactions cost +1 blood/life).
     */
    String DIN_OF_THE_DAMNED_ACTIVE = "dinOfTheDamnedActive";
    /**
     * Referendum-scoped mode string ({@code "ALL"} for {@code [pre]} or {@code "OTHERS"} for {@code [PRE]}) for {@code Disarming Presence} ({@code 100550}).
     */
    String DISARMING_PRESENCE_MODE = "disarmingPresenceMode";
    /**
     * Referendum-scoped player UUID who played {@code Disarming Presence [PRE]} ({@code 100550}) so their own vampires are not locked when voting.
     */
    String DISARMING_PRESENCE_CONTROLLER = "disarmingPresenceController";
    /**
     * Attached-card boolean flag marking a face-down out-of-play political action card held by {@code Echo of Harmonies [MEL]} ({@code 100608}) that the host vampire may play as if from hand.
     */
    String ECHO_OF_HARMONIES_HELD = "echoOfHarmoniesHeld";
    /**
     * Action-scoped comma-separated player UUIDs who gained a victory point during this action ({@code Edge of the World} {@code 100613}).
     */
    String VP_GAINED_PLAYERS_THIS_ACTION = "vpGainedPlayersThisAction";
    /**
     * Action-scoped boolean flag ensuring at most one {@code Edge of the World} ({@code 100613}) is played each action.
     */
    String EDGE_OF_THE_WORLD_PLAYED = "edgeOfTheWorldPlayed";
    /**
     * Referendum-scoped Anarch minion UUID granted {@code +3 votes} by {@code Emissary} ({@code 100638}).
     */
    String EMISSARY_ANARCH = "emissaryAnarch";
    /**
     * Referendum-scoped boolean flag indicating the {@code Emissary} ({@code 100638}) Anarch's votes and ballots were cancelled by an older Camarilla vampire.
     */
    String EMISSARY_CANCELLED = "emissaryCancelled";
    /**
     * Turn-scoped minion UUID on {@code GameView} allowed to take an action out of turn during any Methuselah's minion phase after locking {@code Enkil Cog} ({@code 100645}).
     */
    String ENKIL_COG_ACTION_MINION = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("enkilCogActionMinion");
    /**
     * Action-scoped boolean flag allowing the acting vampire to burn 1 blood once this action to cancel an Auspex/Dementation reaction as played ({@code False Resonance [CHI]} {@code 100697}).
     */
    String FALSE_RESONANCE_CANCEL_AVAILABLE = "falseResonanceCancelAvailable";
    /**
     * Combat-scoped opposing minion UUID forbidden from using maneuvers during round 1 of combat ({@code Follow the Alpha} {@code 100756}).
     */
    String FOLLOW_THE_ALPHA_NO_MANEUVERS = "followTheAlphaNoManeuvers";
    /**
     * Action/combat-scoped boolean flag locking the resulting combat at close range and skipping Determine Range ({@code Gang Tactics} {@code 100802}).
     */
    String GANG_TACTICS_CLOSE_RANGE = "gangTacticsCloseRange";
    /**
     * Combat-scoped boolean flag tracking that a {@code Ghouled} ({@code 100820}) ally already used its once-per-combat basic {@code [pot]} strike card play.
     */
    String GHOULED_POT_STRIKE_USED = "ghouledPotStrikeUsed";
    /**
     * Action/combat-scoped integer bonus hand size granted to the acting player during the resulting combat ({@code Gift of Bellona [aus]} {@code 100825}).
     */
    String GIFT_OF_BELLONA_HAND_BONUS = "giftOfBellonaHandBonus";
    /**
     * Action/combat-scoped weapon card entity UUID that cannot be used during round 1 of the resulting combat ({@code Gift of Bellona [VAL]} {@code 100825}).
     */
    String GIFT_OF_BELLONA_DISABLED_WEAPON = "giftOfBellonaDisabledWeapon";
    /**
     * Action-duration boolean flag on a vampire being treated as a mortal ally ({@code The Grandest Trick} {@code 100849}).
     */
    String TREATED_AS_MORTAL_ALLY = "treatedAsMortalAlly";
    /**
     * Player-scoped UUID of the Blood Brother chosen by {@code Hay Ride} ({@code 100899}) who may play the stored action card from ash heap as the next action.
     */
    String HAY_RIDE_CHOSEN_BB = "hayRideChosenBb";
    /**
     * Player-scoped entity UUID of the action card in ash heap made playable by {@code Hay Ride} ({@code 100899}).
     */
    String HAY_RIDE_ACTION_CARD = "hayRideActionCard";
    /**
     * Action-scoped boolean marker indicating cards stowed on {@code Massassi's Honor} ({@code 101186}) may be played as if from hand by the chosen Osebo.
     */
    String MASSASSI_STOWED_CARD = "massassiStowedCard";
    /**
     * Game-scoped UUID of the Osebo chosen by {@code Massassi's Honor} ({@code 101186}) who must perform the follow-up action.
     */
    String MASSASSI_HONOR_ACTOR = "massassiHonorActor";
    /**
     * Game-scoped entity UUID of the in-play {@code Massassi's Honor} ({@code 101186}) card.
     */
    String MASSASSI_HONOR_CARD = "massassiHonorCard";
    /**
     * Game-scoped action definition/card key recorded by {@code Massassi's Honor} ({@code 101186}) for the follow-up action.
     */
    String MASSASSI_HONOR_ACTION_KEY = "massassiHonorActionKey";
    /**
     * Action-scoped integer count of combat rounds completed during this action (for {@code Momentary Delay} {@code 101236}).
     */
    String ACTION_COMBAT_ROUNDS = "actionCombatRounds";
    /**
     * Action-scoped integer snapshot of the acting minion's blood when the action began (for {@code Momentary Delay} {@code 101236}).
     */
    String ACTION_ACTOR_INITIAL_BLOOD = "actionActorInitialBlood";
    /**
     * Action-scoped boolean flag recording whether any combat during this action ended before the press step (for {@code Momentary Delay} {@code 101236}).
     */
    String ACTION_COMBAT_ENDED_BEFORE_PRESS = "actionCombatEndedBeforePress";
    /**
     * Action-scoped boolean flag allowing the acting minion to play non-action cards requiring basic {@code [dom]} as a vampire ({@code Mouthpiece [DOM]} {@code 101245}).
     */
    String MOUTHPIECE_DOM_GRANT = "mouthpieceDomGrant";
    /**
     * Action/combat-scoped boolean flag locking every round of combat at long range and skipping Determine Range ({@code Neutral Guard [obe]/[OBE]} {@code 101276}).
     */
    String NEUTRAL_GUARD_LONG_RANGE = "neutralGuardLongRange";
    /**
     * Action-scoped boolean flag preventing reaction cards requiring {@code [dom]} or {@code [pre]} from affecting this action ({@code Perfect Clarity [tha]/[THA]} {@code 101386}).
     */
    String PERFECT_CLARITY_IMMUNE = "perfectClarityImmune";
    /**
     * Action/combat-scoped boolean flag forbidding opposing combatants from playing combat cards requiring {@code [dom]} or {@code [pre]} ({@code Perfect Clarity [THA]} {@code 101386}).
     */
    String PERFECT_CLARITY_NO_COMBAT_DOM_PRE = "perfectClarityNoCombatDomPre";
    /**
     * Action-scoped entity UUID of the most recent non-canceled Chimerstry action modifier card played by the acting vampire ({@code Permanency [chi]} {@code 101389}).
     */
    String LAST_CHI_MODIFIER_CARD = "lastChiModifierCard";
    /**
     * Action-scoped entity UUID of a Chimerstry action card put in play during this action ({@code Permanency [CHI]} {@code 101389}).
     */
    String LAST_CHI_IN_PLAY_ACTION_CARD = "lastChiInPlayActionCard";
    /**
     * Action-scoped boolean flag suppressing the Blood Hunt referendum following a successful diablerie ({@code Rebirth} {@code 101565}).
     */
    String NO_BLOOD_HUNT = "noBloodHunt";
    /**
     * Action-scoped boolean flag setting round 1 of the resulting block combat to long range ({@code Squirrel Balance [cel]} {@code 101858}).
     */
    String SQUIRREL_BALANCE_LONG_RANGE = "squirrelBalanceLongRange";
    /**
     * Turn-scoped integer stealth bonus on a vampire applied to its next action this turn ({@code Tangle Atropos' Hand [TEM]} {@code 101935}).
     */
    String NEXT_ACTION_STEALTH_BONUS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("nextActionStealthBonus");
    /**
     * Serialized comma-separated {@code controllerUuid=count} map of transfusion counters on a minion ({@code Transfusion [THN]} {@code 102011}).
     */
    String TRANSFUSION_COUNTERS = "transfusionCounters";
    /**
     * Combat/action-scoped UUID of the opposing minion to whom the acting vampire dealt non-environmental combat damage ({@code Transfusion [THN]} {@code 102011}).
     */
    String TRANSFUSION_DAMAGED_OPPONENT = "transfusionDamagedOpponent";
    /**
     * Action-scoped comma-separated UUIDs of minions that successfully blocked this action (preserved across {@code continueAfterBlock()} for {@code Dogged Pursuit}, {@code Eyes of the Wild}, and {@code Forced Awakening}).
     */
    String BLOCKED_BY_MINIONS = MarkerLifetime.ACTION_END.key("blockedByMinions");
    /**
     * Integer count of pact counters placed on a minion by {@code Diabolic Lure} ({@code 100542}).
     */
    String PACT_COUNTERS = "pactCounters";
    /**
     * Turn-scoped integer stealth modifier on a minion applied to all actions it attempts until the end of the turn (e.g., {@code Ignis Fatuus [chi]} {@code 100948}).
     */
    String TURN_STEALTH_MODIFIER = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("turnStealthModifier");
    /**
     * Game-scoped comma-separated {@code <targetMinionUuid>:<combatEffectDefId>} specifications promoted onto the next queued combat when it launches (e.g., {@code Fast Reaction} {@code 100705}, {@code Follow the Blood} {@code 100757}).
     */
    String QUEUED_COMBAT_EFFECT_IDS = "queuedCombatEffectIds";
    /**
     * Game-scoped boolean indicating a queued action combat is NOT the result of a block (e.g., {@code Fast Reaction} {@code 100705}).
     */
    String QUEUED_COMBAT_NOT_FROM_BLOCK = "queuedCombatNotFromBlock";
    /**
     * Turn-scoped comma-separated political action keys prohibited for all minions controlled by a {@link PlayerView} for the remainder of the turn (e.g., {@code Delaying Tactics} {@code 100519}).
     */
    String PROHIBITED_POLITICAL_ACTIONS_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("prohibitedPoliticalActionsThisTurn");
    /**
     * Boolean flag on an {@link ActionEffectView} allowing its intercept bonus to persist across repeated block attempts by its subject minion during the same action (e.g., {@code Guardian Vigil [aus]} {@code 100868}, {@code [ANK 20181127]}).
     */
    String PERSISTENT_ACTION_INTERCEPT = "persistentActionIntercept";
    /**
     * Optional partner vampire UUID on an {@link ActionView} or {@link ActionEffectView} participating in a dual block attempt via {@code Coterie Tactics} ({@code 100432}).
     */
    String COTERIE_PARTNER_MINION = "coteriePartnerMinion";
    /**
     * Action-scoped comma-separated UUIDs of minions who participated in a successful {@code Coterie Tactics} ({@code 100432}) block and therefore count as having blocked for {@code POST_BLOCK} reactions ({@code [LSJ 20090309]}).
     */
    String COTERIE_BLOCKERS = MarkerLifetime.ACTION_END.key("coterieBlockers");
    /**
     * Serialized {@code minionUuid=delta,...} vote-bonus map on a standalone {@link ReferendumView} for reactions played during Blood Hunt or other standalone referendums.
     */
    String STANDALONE_REFERENDUM_VOTE_BONUS = "standaloneReferendumVoteBonus";
    /**
     * Serialized semicolon-separated {@code defId|subjectUuid|sourceCardUuid|cardId} entries on a standalone {@link ReferendumView} so referendum tally/resolved callbacks execute without a parent {@link ActionView}.
     */
    String STANDALONE_REFERENDUM_EFFECTS = "standaloneReferendumEffects";
    /**
     * Action-scoped boolean flag forcing {@link ActionView#huntAmount()} to {@code 0} regardless of subsequent {@code +hunt} modifiers (e.g., {@code Immaculate Vitae [QUI]} {@code 100957}).
     */
    String PREVENT_HUNT_BLOOD_GAIN = MarkerLifetime.ACTION_END.key("preventHuntBloodGain");
    /**
     * Action-scoped UUID of the reacting Anarch whose {@code Final Loosening [aus]} ({@code 100730}) replaces the acting vampire's blood gain so both vampires gain 1 blood instead.
     */
    String FINAL_LOOSENING_REPLACEMENT_SUBJECT = MarkerLifetime.ACTION_END.key("finalLooseningReplacementSubject");
    /**
     * Action-scoped boolean flag recording whether the current action has already had a {@code Block} attempt fail for {@code Familial Bond} ({@code 100699}).
     */
    String FAMILIAL_BOND_BLOCK_FAILED = MarkerLifetime.ACTION_END.key("familialBondBlockFailed");
    /**
     * Optional UUID of the reacting vampire stored on an attached {@code Immaculate Vitae} ({@code 100957}) card whom the host vampire cannot block.
     */
    String IMMACULATE_VITAE_REACTOR = "immaculateVitaeReactor";
    /**
     * Boolean flag on a minion marking that it is temporarily unlocked/woken during a standalone referendum or {@code CANCEL_WINDOW}.
     */
    String STANDALONE_AWAKE_MINION = "standaloneAwakeMinion";
    /**
     * Unlock-scoped boolean flag on a minion marking that it has already played {@code On the Qui Vive} ({@code 101321}) since its controller's last unlock phase.
     */
    String ON_THE_QUI_VIVE_PLAYED = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("onTheQuiVivePlayed");
    /**
     * Integer count on a {@link PlayerView} of played cards whose hand replacement is delayed until the end of the current turn (e.g., {@code Sonar} {@code 101824}).
     */
    String DELAYED_END_OF_TURN_REPLACEMENTS = "delayedEndOfTurnReplacements";
    /**
     * Boolean flag on a {@link GameActionView} marking that it registered an end-of-turn delayed replacement so canceling rolls it back.
     */
    String DELAYED_END_OF_TURN_REPLACEMENT_ADDED = "delayedEndOfTurnReplacementAdded";
    /**
     * Action-scoped boolean flag on an {@link ActionView} marking that the bleed burns no pool (regardless of later bleed increases) while still counting as a successful bleed and granting the Edge ({@code Strix [STR]} {@code 101887}, {@code [ANK 20200221]}).
     */
    String BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL = MarkerLifetime.ACTION_END.key("bleedBurnsNoPoolStillSuccessful");
    /**
     * Action-scoped UUID of the reacting vampire that played {@code Strix [STR]} ({@code 101887}), so post-bleed combat starts before {@code POST_ACTION} ({@code [ANK 20200221]}).
     */
    String STRIX_COMBAT_REACTOR = MarkerLifetime.ACTION_END.key("strixCombatReactor");
    /**
     * Combat-scoped boolean flag marking that {@code Legacy of Power} ({@code 101088}) was played and should send still-ready vampire combatants to torpor when combat finishes without a follow-up combat ({@code [RTR 20020501]}).
     */
    String LEGACY_OF_POWER_TORPOR = "legacyOfPowerTorpor";
    /**
     * Action/combat-scoped UUID of the vampire that played {@code Pseudo-Blindness [CHI]} ({@code 101506}), forbidding the opposing acting minion from playing {@code [chi]} or {@code [obf]} cards in the resulting block combat.
     */
    String PSEUDO_BLINDNESS_NO_CHI_OBF_MINION = "pseudoBlindnessNoChiObfMinion";
    /**
     * Serialized comma-separated {@code playerUuid=amount} map on a {@link ReferendumView} recording gross pool burned from each Methuselah during {@code resolvePassed} ({@code Poison Pill} {@code 101406}, {@code [ANK 20180813]}).
     */
    String REFERENDUM_GROSS_POOL_LOSS = "referendumGrossPoolLoss";
    /**
     * Boolean flag on an {@link ActionEffectView} marking that {@code Truth in Darkness [OBL]} ({@code 102284}) has already consumed its once-per-effect post-block unlock.
     */
    String TRUTH_IN_DARKNESS_UNLOCK_USED = "truthInDarknessUnlockUsed";
    /**
     * Boolean flag on an {@link ActionEffectView} marking that {@code Speak with Spirits [SPI]} ({@code 101840}) has already consumed its once-per-action blood-for-intercept activation.
     */
    String SPEAK_WITH_SPIRITS_USED = "speakWithSpiritsUsed";
    /**
     * Combat-scoped UUID of the acting minion's ally/vampire serving as a {@code Winged Second} ({@code 102186}) so it can strike and be targeted as a retainer.
     */
    String WINGED_SECOND_MINION = "wingedSecondMinion";
    /**
     * Serialized comma-separated {@code minionUuid=amount} map on a {@link ReferendumView} tracking cast votes that came from {@code VOTES_AGAINST}-only bonuses so flipping forced vote sides to {@code FOR} strips them and flipping back restores them ({@code [LSJ 20031115]}).
     */
    String REFERENDUM_CAST_AGAINST_ONLY_VOTES = "referendumCastAgainstOnlyVotes";
    /**
     * Comma-separated {@code subjectUuid:cardId} entries on a {@link CombatView} recording combat cards played (including canceled plays, {@code [ANK 20190104]}) during the current combat.
     */
    String COMBAT_PLAYED_CARDS = "combatPlayedCards";
    /**
     * Comma-separated {@code subjectUuid:cardId} entries on a {@link CombatView} recording combat cards played (including canceled plays) during the current combat round.
     */
    String ROUND_PLAYED_CARDS = "roundPlayedCards";
    /**
     * Comma-separated Methuselah player UUIDs on a {@link CombatView} whose hands are revealed open for the duration of the current combat (e.g., {@code Aura Reading [aus]}).
     */
    String COMBAT_OPEN_HAND_PLAYERS = "combatOpenHandPlayers";
    /**
     * Serialized comma-separated {@code playerUuid=bonus} map on a {@link CombatView} granting temporary combat-scoped hand-size bonuses (e.g., {@code Aura Reading [AUS]}).
     */
    String COMBAT_PLAYER_HAND_SIZE_BONUS = "combatPlayerHandSizeBonus";
    /**
     * Boolean flag on a {@link CombatView} set only when an {@code endCombatAfterStrike} strike actually resolves (never on declaration), fixing premature combat termination on opponent First Strike.
     */
    String END_COMBAT_AFTER_STRIKE_RESOLVED = "endCombatAfterStrikeResolved";
    /**
     * Total unprevented non-environmental opposing-minion strike damage inflicted on the acting minion during the current round (e.g., {@code Backstep}).
     */
    String ACTING_OPPOSING_STRIKE_DAMAGE_ROUND = "actingOpposingStrikeDamageRound";
    /**
     * Total unprevented non-environmental opposing-minion strike damage inflicted on the defending minion during the current round (e.g., {@code Backstep}).
     */
    String DEFENDING_OPPOSING_STRIKE_DAMAGE_ROUND = "defendingOpposingStrikeDamageRound";
    /**
     * Serialized comma-separated {@code scope:token=remaining} map on a {@link CombatView} tracking remaining prevention points for multi-point {@code ONCE_PER_ROUND} / {@code SINGLE_USE} prevention grants ({@code [ANK 20200318]}).
     */
    String EFFECT_PREVENTION_REMAINING = "effectPreventionRemaining";
    /**
     * Serialized {@code cardUuid:targetMinionUuid:penalty} entry on a {@link CombatView} scheduling {@code Bonecraft} ({@code 100238}) attachment after strike resolution when not dodged ({@code [LSJ 19990106-2]}).
     */
    String PENDING_BONECRAFT_ATTACH = "pendingBonecraftAttach";
    /**
     * Serialized comma-separated {@code minionUuid=bloodAmount} map on a {@link CombatView} storing blood burned by circle-mates via {@code Brother's Blood} ({@code 100257}) to heal or prevent destruction during the current damage resolution ({@code [LSJ 20100527]}).
     */
    String BROTHERS_BLOOD_MEND_BUDGET = "brothersBloodMendBudget";
    /**
     * Attribute key on a {@link CombatView} storing the diablerist vampire UUID awaiting burn-replacement during combat diablerie (e.g., {@code Amaranth}, {@code [LSJ 19970224]}).
     */
    String PENDING_COMBAT_DIABLERIE_ACTOR = "pendingCombatDiablerieActor";
    /**
     * Attribute key on a {@link CombatView} storing the victim vampire UUID awaiting burn-replacement during combat diablerie (e.g., {@code Amaranth}, {@code [LSJ 19970224]}).
     */
    String PENDING_COMBAT_DIABLERIE_VICTIM = "pendingCombatDiablerieVictim";

    /**
     * Attribute key on a vampire {@link CardView} marking that {@code Cobra Fangs [SER]} ({@code 100370}) will send it to torpor during its controller's next unlock phase.
     */
    String COBRA_FANGS_TORPOR_PENDING = "cobraFangsTorporPending";

    /**
     * Attribute key on an ally {@link CardView} marking that {@code Cobra Fangs} ({@code 100370}) will burn it after the current action resolves.
     */
    String COBRA_FANGS_BURN_AFTER_ACTION = "cobraFangsBurnAfterAction";

    /**
     * Attribute key on an in-play weapon {@link CardView} marking that {@code Cleave} ({@code 100358}) enhances it (+1 damage, bypasses non-aggravated immunity) until end of the current action and burns it when the action ends ({@code [LSJ 20060412]}).
     */
    String CLEAVE_ENHANCED_WEAPON = "cleaveEnhancedWeapon";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated weapon entity UUIDs whose damage is suppressed for the current round (e.g., {@code Darkling Trickery [MYT]} {@code 100496}).
     */
    String SUPPRESSED_WEAPON_IDS_ROUND = "suppressedWeaponIdsRound";

    /**
     * Attribute key on a {@link CombatView} storing {@code "victimId:controllerId"} for {@code Eye of Unforgiving Heaven} ({@code 100679}) so burning the striker during that strike's damage resolution grants its controller 2 pool.
     */
    String EYE_OF_HEAVEN_BURN_WATCH = "eyeOfHeavenBurnWatch";

    /**
     * Attribute key on {@link GameView} / {@link CombatView} marking that a queued follow-up combat from {@code Coordinate Attacks} ({@code 100423}) forbids the opposing minion from playing strike cards during round 1.
     */
    String QUEUED_COMBAT_NO_OPPOSING_STRIKE_CARDS_R1 = "queuedCombatNoOpposingStrikeCardsR1";

    /**
     * Attribute key on {@link GameView} / {@link CombatView} marking that a queued follow-up combat from {@code Coordinate Attacks [SAN]} ({@code 100423}) grants the acting vampire an optional maneuver during round 1.
     */
    String QUEUED_COMBAT_ACTING_MANEUVER_R1 = "queuedCombatActingManeuverR1";

    /**
     * Attribute key on a {@link CombatView} storing the minion UUID whose strike cards are forbidden during round 1 (from {@code Coordinate Attacks} {@code 100423}).
     */
    String COORDINATE_ATTACKS_RESTRICTED_MINION = "coordinateAttacksRestrictedMinion";

    /**
     * Attribute key on a {@link CardView} storing the UUID of the vampire who attached {@code Creeping Infection [THN]} ({@code 100443}) so that vampire gets {@code +1} bleed against the attached minion's controller.
     */
    String CREEPING_INFECTION_BLEED_ACTOR = "creepingInfectionBleedActor";

    /**
     * Attribute key on a {@link CardView} storing a card ID whose plays cost {@code +1} blood via {@code Chiram's Hold} ({@code 100343}).
     */
    String CHIRAMS_HOLD_CARD_ID = "chiramsHoldCardId";

    /**
     * Attribute key on a {@link CombatView} storing a comma-separated set of {@code subjectId:actionKey} tokens for mode-scoped once-per-combat plays (including canceled plays per {@code [ANK 20190104]}, e.g., {@code Crawling Chamber [VIS]} {@code 100439}).
     */
    String COMBAT_PLAYED_MODES = "combatPlayedModes";

    /**
     * Attribute key on an in-play {@link CardView} marking that it does not contest any other
     * card or title in play (e.g., {@code Horrid Reality} {@code 100935}, {@code Illusions of the Kindred} {@code 100954}).
     */
    String NON_CONTESTING = "nonContesting";

    /**
     * Attribute key on a {@link CombatEffectView} recording the 1-based combat round in which
     * the effect was attached (used by current-round-only press/strike/first-strike checks).
     */
    String PLAYED_ROUND = "playedRound";

    /**
     * Attribute key on a {@link CombatEffectView} storing comma-separated lowercase discipline codes
     * required by the played mode (used to stamp {@code DamagePacket.usedDisciplines} per {@code [LSJ 20011204-3]}).
     */
    String EFFECT_USED_DISCIPLINES = "effectUsedDisciplines";

    /**
     * Attribute key on a {@link CombatView} storing a next-round range lock ({@code "CLOSE"} or {@code "LONG"})
     * consumed at the start of the next combat round (e.g., {@code Grasp of the Python [SER]}, {@code Immortal Grapple [POT]}, {@code Lam Into [vic]}, {@code Fear of the Void Below}).
     */
    String NEXT_ROUND_RANGE_LOCK = "nextRoundRangeLock";

    /**
     * Attribute key on a {@link CombatView} marking that the next round skips {@link net.vekn.vtes.enums.CombatStep#DETERMINE_RANGE}
     * by pre-setting {@link #RANGE_SET_THIS_ROUND} ({@code [RTR 19970630] [PIB 20120214]}).
     */
    String NEXT_ROUND_SKIP_DETERMINE_RANGE = "nextRoundSkipDetermineRange";

    /**
     * Attribute key on a {@link CombatView} tracking cumulative blood/life lost to damage by the acting minion across the entire combat ({@code Imposing Phantasm} {@code 100962}).
     */
    String ACTING_BLOOD_LOST_TO_DAMAGE_COMBAT = "actingBloodLostToDamageCombat";

    /**
     * Attribute key on a {@link CombatView} tracking cumulative blood/life lost to damage by the defending minion across the entire combat ({@code Imposing Phantasm} {@code 100962}).
     */
    String DEFENDING_BLOOD_LOST_TO_DAMAGE_COMBAT = "defendingBloodLostToDamageCombat";

    /**
     * Attribute key on a {@link CombatView} storing a {@code gunUuid=count} map of strikes declared with each gun this combat ({@code Glaser Rounds} {@code 100836} per {@code [RTR 19941109]}).
     */
    String GUN_STRIKE_COUNTS_COMBAT = "gunStrikeCountsCombat";

    /**
     * Attribute key on a {@link CombatView} preserving the acting minion's last declared weapon entity UUID into {@link net.vekn.vtes.enums.CombatStep#DAMAGE_RESOLUTION} ({@code King of the Mountain [for]} {@code 101057}).
     */
    String LAST_DECLARED_ACTING_WEAPON = "lastDeclaredActingWeapon";

    /**
     * Attribute key on a {@link CombatView} preserving the defending minion's last declared weapon entity UUID into {@link net.vekn.vtes.enums.CombatStep#DAMAGE_RESOLUTION} ({@code King of the Mountain [for]} {@code 101057}).
     */
    String LAST_DECLARED_DEFENDING_WEAPON = "lastDeclaredDefendingWeapon";

    /**
     * Attribute key on a {@link CombatView} marking that subsequent "would end" combat effects are blocked ({@code Hunting the Quarry [cel]/[tha]} {@code 102329} per {@code [ANK 20191219]}).
     */
    String COMBAT_WOULD_END_BLOCKED = "combatWouldEndBlocked";

    /**
     * Attribute key on an illusionary vampire {@link CardView} from {@code Illusions of the Kindred} ({@code 100954}) marking that it must be removed from the game when combat/action ends ({@code [PIB 20110810]}).
     */
    String ILLUSION_REMOVE_AFTER_COMBAT = "illusionRemoveAfterCombat";

    /**
     * Attribute key on an attached {@code Infection [THN]} ({@code 100977}) card storing the UUID of the vampire that the attached host cannot block.
     */
    String INFECTION_CANNOT_BLOCK_ACTOR = "infectionCannotBlockActor";

    /**
     * Attribute key on an ally {@link CardView} saved by {@code Heaven's Gate [obe]/[OBE]} ({@code 100907}) storing the turn number during which the ally cannot act, block, or enter combat ({@code [ANK 20220429]}).
     */
    String HEAVENS_GATE_RESTRICTED_TURN = "heavensGateRestrictedTurn";

    /**
     * Attribute key on a {@link CombatView} storing a {@code minionUuid=round} map of the last round each combatant played {@code Haymaker} ({@code 100900}).
     */
    String HAYMAKER_PLAYED_ROUND = "haymakerPlayedRound";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated UUIDs of locked same-circle Blood Brothers eligible to swap in via {@code Free Fight} ({@code 100789}).
     */
    String FREE_FIGHT_PARTICIPANTS = "freeFightParticipants";

    /**
     * Attribute key on a {@link CombatView} storing the last round in which the {@code Free Fight} ({@code 100789}) before-range swap was used.
     */
    String FREE_FIGHT_SWAPPED_ROUND = "freeFightSwappedRound";

    /**
     * Attribute key on a {@link CombatView} storing the controller UUID who played {@code Free Fight} ({@code 100789}).
     */
    String FREE_FIGHT_CONTROLLER = "freeFightController";

    /**
     * Attribute key on a {@link CombatEffectView} tracking damage taken by the striker since playing {@code Kraken's Kiss} ({@code 101066} per {@code [LSJ 20010610]}).
     */
    String KRAKENS_KISS_DAMAGE_TAKEN = "krakensKissDamageTaken";

    /**
     * Attribute key on a {@link CombatEffectView} storing the target round ({@code playedRound + 1}) for {@code Liquefy the Mortal Coil [VIC]} ({@code 101111}) diablerie strike.
     */
    String LIQUEFY_DIABLERIE_ROUND = "liquefyDiablerieRound";

    /**
     * Attribute key on a {@link CombatEffectView} storing the target round ({@code playedRound + 1}) for {@code Forearm Block} ({@code 100763}) next-round-only First Strike.
     */
    String FOREARM_BLOCK_FIRST_STRIKE_ROUND = "forearmBlockFirstStrikeRound";

    /**
     * Attribute key on a {@link CombatEffectView} marking whether {@code Flesh of Marble [PRO]} ({@code 100749}) should keep 1 aggravated damage instead of 1 normal damage when both arrive simultaneously ({@code [LSJ 20021001]}).
     */
    String FLESH_OF_MARBLE_KEEP_AGG = "fleshOfMarbleKeepAgg";

    /**
     * Attribute key on a {@link CombatEffectView} marking that {@code Loving Agony [VAL]} ({@code 101128}) may optionally burn 1 blood to unlock anytime before combat ends ({@code [ANK 20180618]}).
     */
    String LOVING_AGONY_UNLOCK_READY = "lovingAgonyUnlockReady";

    /**
     * Attribute key on an {@link ActionView} storing comma-separated minion UUIDs immune to aggravated damage for the remainder of the action ({@code Jua Vema [FOR]} {@code 101027}).
     */
    String JUA_VEMA_ACTION_IMMUNE_AGG = "juaVemaActionImmuneAgg";

    /**
     * Attribute key on a {@link CombatView} marking that a {@code CombatEffectView} for {@code Illusions of the Kindred} ({@code 100954}) has a deferred illusion combat queued upon combat end ({@code [RTR 20020501]}).
     */
    String ILLUSIONS_OF_THE_KINDRED_PENDING = "illusionsOfTheKindredPending";

    /**
     * Attribute key on a {@link CombatView} storing the striker UUID who played {@code Form of Mist [PRO]} ({@code 100771}) and may optionally burn 1 blood after combat ends to continue the blocked action.
     */
    String FORM_OF_MIST_SUP_STRIKER = "formOfMistSupStriker";

    /**
     * Attribute key on a {@link CombatView} marking that {@code Inner Essence} ({@code 100986}) optional combat blood-cost discount is armed by player toggle (defaults to {@code true} when ready).
     */
    String INNER_ESSENCE_DISCOUNT_OPT_OUT = "innerEssenceDiscountOptOut";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated player IDs currently viewing their opponent's hand from {@code Lessons in the Steel} ({@code 101096}).
     */
    String LESSONS_IN_THE_STEEL_REVEALED_TO = "lessonsInTheSteelRevealedTo";

    /**
     * Attribute key on a {@link CombatView} recording the source entity UUID that declared the most recent maneuver (used by {@code Rigor Mortis [THN]} {@code 101636} per {@code [ANK 20230114]}).
     */
    String LAST_MANEUVER_SOURCE = "lastManeuverSource";

    /**
     * Attribute key on a {@link CombatView} tracking raw normal non-environmental strike damage dealt BY the acting minion this round (including prevented/immune damage; {@code Revelation of Wrath} {@code 101626}).
     */
    String ACTING_RAW_STRIKE_NORMAL_ROUND = "actingRawStrikeNormalRound";

    /**
     * Attribute key on a {@link CombatView} tracking raw aggravated non-environmental strike damage dealt BY the acting minion this round (including prevented/immune damage; {@code Revelation of Wrath} {@code 101626}).
     */
    String ACTING_RAW_STRIKE_AGG_ROUND = "actingRawStrikeAggRound";

    /**
     * Attribute key on a {@link CombatView} tracking raw normal non-environmental strike damage dealt BY the defending minion this round (including prevented/immune damage; {@code Revelation of Wrath} {@code 101626}).
     */
    String DEFENDING_RAW_STRIKE_NORMAL_ROUND = "defendingRawStrikeNormalRound";

    /**
     * Attribute key on a {@link CombatView} tracking raw aggravated non-environmental strike damage dealt BY the defending minion this round (including prevented/immune damage; {@code Revelation of Wrath} {@code 101626}).
     */
    String DEFENDING_RAW_STRIKE_AGG_ROUND = "defendingRawStrikeAggRound";

    /**
     * Attribute key on an attached {@code Magazine} ({@code 101142}) card storing the entity UUID of the ammo card placed on it.
     */
    String MAGAZINE_STORED_AMMO = "magazineStoredAmmo";

    /**
     * Attribute key on a {@link CombatView} storing {@code "targetId:cardId"} for deferred {@code Morphean Blow} ({@code 101244}) attachment after combat ends ({@code [RTR 20020501]}).
     */
    String MORPHEAN_BLOW_PENDING = "morpheanBlowPending";

    /**
     * Attribute key on a {@link CombatView} storing the opposing vampire UUID to gain 1 blood after combat ends from {@code Mercy for the Weak} ({@code 101204} per {@code [RTR 19970630]}).
     */
    String MERCY_FOR_THE_WEAK_PENDING_TARGET = "mercyForTheWeakPendingTarget";

    /**
     * Attribute key on a {@link CombatView} storing {@code "strikerId:cardId:effectLevel"} for deferred {@code Mummify} ({@code 101251}) torpor and attachment after combat ends ({@code [RTR 20020501]}).
     */
    String MUMMIFY_PENDING_ATTACH = "mummifyPendingAttach";

    /**
     * Attribute key on an attached {@code Putrefaction [THN]} ({@code 101525}) card marking that the host takes 1 unpreventable environmental damage on strike/action and may choose not to strike.
     */
    String PUTREFACTION_SUPERIOR_ACTIVE = "putrefactionSuperiorActive";

    /**
     * Attribute key on a {@link PlayerView} storing comma-separated card entity UUIDs whose play was canceled, suppressing self-replacement clauses such as {@code Roll} ({@code 101648} per {@code [LSJ 20080630]}).
     */
    String CANCELED_PLAYED_CARDS = "canceledPlayedCards";

    /**
     * Attribute key on a {@link GameView} storing comma-separated {@code "playerId:cardDefId"} tokens for once-per-game combat cards played (including canceled plays per {@code [ANK 20190104]}, e.g. {@code Reality Mirror} {@code 101561}).
     */
    String PLAYED_ONCE_PER_GAME_CARDS = "playedOncePerGameCards";

    /**
     * Attribute key on a {@link CombatView} / {@link ActionView} storing comma-separated {@code "victimId:thiefId"} pairs recording blood stolen or gained from {@code Taste of Vitae} for {@code The Oath} ({@code 101307}).
     */
    String OATH_ELIGIBLE_PAIRS = "oathEligiblePairs";

    /**
     * Attribute key on a {@link CombatView} marking that an in-play {@code Molotov Cocktail} ({@code 101235}) acts as equipment while attached in combat.
     */
    String MOLOTOV_IS_EQUIPMENT = "molotovIsEquipment";

    /**
     * Attribute key on a {@link CombatView} storing the minion UUID whose normal-speed strike is canceled by First Strike {@code Pounce} ({@code 101426} per {@code [LSJ 20011214]}).
     */
    String POUNCE_FIRST_STRIKE_CANCELED_MINION = "pounceFirstStrikeCanceledMinion";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated minion UUIDs queued for post-combat 1 blood/life burn by {@code Oubliette [OBT]} ({@code 101334}).
     */
    String OUBLIETTE_PENDING_TARGETS = "oubliettePendingTargets";

    /**
     * Attribute key on a {@link CombatView} recording comma-separated {@code "minionId:modeKey"}
     * tokens played (or canceled per {@code [ANK 20190104]}) in the current combat round
     * (e.g., {@code Sideslip [CEL]} {@code 101779}).
     */
    String ROUND_PLAYED_MODES = "roundPlayedModes";

    /**
     * Attribute key on a {@link CombatView} recording comma-separated {@code "minionId:cardId"}
     * tokens played (or canceled per {@code [ANK 20190104]}) during the current strike pass
     * (e.g., {@code Shoulder Drop} {@code 101771}).
     */
    String STRIKE_PASS_PLAYED_CARDS = "strikePassPlayedCards";

    /**
     * Attribute key on a minion tracking comma-separated card definition IDs of combat cards
     * played (or canceled per {@code [ANK 20190104]}) by that minion this turn
     * (e.g., {@code Street Cred} {@code 101882}).
     */
    String TURN_PLAYED_COMBAT_CARDS = MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL.key("turnPlayedCombatCards");

    /**
     * Attribute key on an {@link ActionView} and {@link CombatView} storing comma-separated
     * {@code "minionId:cardId"} pairs prohibited from being played again during this action
     * (e.g., {@code Shape Mastery [pro]} {@code 101754}).
     */
    String ACTION_PROHIBITED_COMBAT_CARDS = "actionProhibitedCombatCards";

    /**
     * Attribute key on a {@link CombatView} set to {@code true} when the acting minion inflicted
     * unprevented damage with a hand strike during the current strike pass ({@code Shoulder Drop}).
     */
    String HAND_DAMAGE_INFLICTED_PASS_ACTING = "handDamageInflictedPassActing";

    /**
     * Attribute key on a {@link CombatView} set to {@code true} when the defending minion inflicted
     * unprevented damage with a hand strike during the current strike pass ({@code Shoulder Drop}).
     */
    String HAND_DAMAGE_INFLICTED_PASS_DEFENDING = "handDamageInflictedPassDefending";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated {@code "cardId:targetId:level"}
     * entries for deferred {@code Scorpion's Touch} ({@code 101694}) attachment after the current
     * strike sub-phase finishes ({@code [PIB 20110830]}).
     */
    String SCORPIONS_TOUCH_PENDING_ATTACH = "scorpionsTouchPendingAttach";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated {@code "cardId:strikerId:targetId"}
     * entries for deferred {@code Serpent's Numbing Kiss [PRE][SER]} ({@code 101727}) post-combat
     * burn-1-blood, lock, and attachment ({@code [RTR 19970630]}, {@code [RTR 20020501]}).
     */
    String SERPENTS_NUMBING_KISS_PENDING = "serpentsNumbingKissPending";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated target vampire UUIDs to gain 1
     * capped blood after combat ends from {@code Save Face} ({@code 101684}).
     */
    String SAVE_FACE_PENDING = "saveFacePending";

    /**
     * Attribute key on an attached {@code Summon Spirit Beast} ({@code 101899}) retainer recording
     * {@code "CURRENT"} (burn at end of current minion phase), {@code "NEXT:<controllerId>"}
     * (burn after end of controller's next minion phase), or {@code "NEXT_AFTER:<controllerId>"}
     * (transitioning to {@code "NEXT:<controllerId>"} after the current minion phase).
     */
    String SUMMON_SPIRIT_BEAST_EXPIRY = "summonSpiritBeastExpiry";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated {@code "effectId:grantId"}
     * tokens whose paid prevention grant (e.g., {@code Superior Mettle [FOR]}) was already paid
     * during the current {@link CombatStep#DAMAGE_RESOLUTION} window so it can cover multiple
     * simultaneous packets without paying blood twice.
     */
    String PAID_PREVENTION_GRANTS_STEP = "paidPreventionGrantsStep";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated
     * {@code "usage|token|sourceEffectId"} entries for prevention grants activated during the
     * current {@link CombatStep#DAMAGE_RESOLUTION} step whose unused remainder must expire and
     * be consumed when that {@code DAMAGE_RESOLUTION} step completes (e.g., {@code SINGLE_USE}
     * multi-point / prevent-all grants and paid blood-cost grants).
     */
    String STEP_ACTIVE_PREVENTION_GRANTS = "stepActivePreventionGrants";

    /**
     * Boolean attribute on an in-play library card indicating it counts as equipment while in play
     * and does not count as a combat card (e.g., {@code Weighted Walking Stick} {@code 102169},
     * {@code Zip Gun} {@code 102208}, {@code Molotov Cocktail} {@code 101235}).
     */
    String ACTS_AS_EQUIPMENT_IN_PLAY = "actsAsEquipmentInPlay";

    /**
     * Boolean card marker indicating Ammo cards cannot be used with this gun weapon
     * (e.g., {@code Zip Gun} {@code 102208}).
     */
    String AMMO_FORBIDDEN = "ammoForbidden";

    /**
     * Boolean attribute on an attached {@code Withering [THN]} ({@code 102188}) card forbidding its
     * host minion from playing cards requiring Disciplines.
     */
    String WITHERING_NO_DISCIPLINES = "witheringNoDisciplines";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated {@code "cardId:targetId:superior"}
     * entries for deferred {@code Withering} ({@code 102188}) attachment after the current strike
     * sub-phase finishes ({@code [LSJ 20020211]}).
     */
    String WITHERING_PENDING_ATTACH = "witheringPendingAttach";

    /**
     * Attribute key on a {@link CombatView} storing comma-separated {@code "cardId:strikerId:targetId"}
     * entries for deferred {@code Unholy Penance [PRE]} ({@code 102072}) post-combat attachment
     * ({@code [RTR 20020501]}).
     */
    String UNHOLY_PENANCE_PENDING = "unholyPenancePending";

    /**
     * Optional UUID on an attached {@code Unholy Penance} ({@code 102072}) card identifying the
     * striking vampire who gets {@code +1} bleed against the host minion's controller.
     */
    String UNHOLY_PENANCE_OWNER = "unholyPenanceOwner";

    /**
     * Optional UUID on an attached {@code Tracker's Mark} ({@code 102003}) card identifying the
     * Salubri antitribu who played it (granting {@code +1} intercept vs. host and {@code D} enter
     * combat vs. Tremere/Baali).
     */
    String TRACKERS_MARK_MARKER = "trackersMarkMarker";

    /**
     * Boolean flag on a {@link CombatView} marking that {@code Undead Persistence [for]} ({@code 102060})
     * is active and enables the 3-round no-card-played stalemate rule (distinct from
     * {@code Undying Tenacity [for]} {@code 102068}).
     */
    String UNDEAD_PERSISTENCE_STALEMATE = "undeadPersistenceStalemate";

    /**
     * Comma-separated vampire UUIDs on {@link GameView} whose {@code Undead Persistence} /
     * {@code Undying Tenacity} torpor transition was deferred into a queued follow-up combat
     * ({@code [LSJ 20030214] [ANK 20190624]}).
     */
    String DEFERRED_UNDEAD_PERSISTENCE_TORPOR = "deferredUndeadPersistenceTorpor";

    /**
     * Comma-separated {@code "minionId:penalty"} tokens on {@link ActionView} tracking action-scoped
     * strength penalties applied by combat cards such as {@code Target Hand} ({@code 101938}).
     */
    String ACTION_STRENGTH_PENALTY_MINIONS = "actionStrengthPenaltyMinions";

    /**
     * Comma-separated minion UUIDs on {@link ActionView} (and standalone {@link CombatView})
     * restricted by {@code Target Leg} ({@code 101940}) to maneuvers and presses requiring
     * {@code [obf]}, {@code [tha]}, or {@code [FLIGHT]} for the remainder of the action.
     */
    String ACTION_TARGET_LEG_MINIONS = "actionTargetLegMinions";

    /**
     * Optional retainer entity UUID stored on a {@code Target Retainer} ({@code 101941})
     * {@link CombatEffectView} to redirect the striker's strike damage to that retainer.
     */
    String TARGET_RETAINER_ID = "targetRetainerId";

    /**
     * Optional next-round range choice ({@code "CLOSE"}, {@code "LONG"}, or {@code "NONE"}) stored
     * on a {@code Target Head} ({@code 101939}) {@link CombatEffectView} and applied if strike
     * damage is successfully inflicted.
     */
    String TARGET_HEAD_RANGE_CHOICE = "targetHeadRangeChoice";

    /**
     * Optional opposing weapon entity UUID chosen on a {@code Target Hand} ({@code 101938})
     * {@link CombatEffectView} to destroy if strike damage is successfully inflicted.
     */
    String TARGET_HAND_WEAPON_CHOICE = "targetHandWeaponChoice";

    /**
     * Boolean flag on a {@link CombatView} set while resolving simultaneous strikes in a sub-phase
     * so steal-blood strikes snapshot blood/life and flush net transfers simultaneously
     * ({@code [ANK 20200123] [LSJ 20041027]}).
     */
    String IN_SIMULTANEOUS_STRIKE_SUBPHASE = "inSimultaneousStrikeSubphase";

    /**
     * Semicolon-delimited pending simultaneous steal-blood transfers on {@link CombatView}
     * formatted as {@code "strikerId|targetId|amount|targetKind"}.
     */
    String PENDING_STEAL_BLOOD_QUEUE = "pendingStealBloodQueue";

    /**
     * Comma-separated {@code "viewerPlayerId:targetPlayerId"} tokens on {@link CombatView}
     * recording optional hand reveals via {@code Tortured Confession} ({@code 101996}).
     */
    String TORTURED_CONFESSION_REVEALED_HAND = "torturedConfessionRevealedHand";

    /**
     * Comma-separated weapon entity UUIDs on {@link CombatView} whose once-per-combat recoil damage
     * (e.g., {@code Zip Gun} {@code 102208} per {@code [LSJ 19970801]}) has already fired.
     */
    String ZIP_GUN_RECOIL_USED = "zipGunRecoilUsed";

    /**
     * Boolean flag on {@link CombatView} recording that {@code Weather Control} damage was already
     * enqueued during the current round's {@code BEFORE_RANGE} exit so premature combat end does
     * not double-fire it.
     */
    String WEATHER_CONTROL_ENQUEUED_ROUND = "weatherControlEnqueuedRound";

    /**
     * Monotonically increasing integer attachment sequence stamped on an attached view by
     * {@link View#attachView(View)} so competing attached overrides (such as sect overrides per
     * {@code [LSJ 20100811]}) resolve in deterministic attachment-recency order.
     */
    String ATTACHED_SEQUENCE = "attachedSequence";

    /**
     * Monotonically increasing counter on {@link GameView} used to allocate
     * {@link #ATTACHED_SEQUENCE} values.
     */
    String NEXT_ATTACH_SEQUENCE = "nextAttachSequence";

    /**
     * Integer counter count on {@code Seal of Veddartha} ({@code 101703}), cleared if moved to another minion.
     */
    String SEAL_OF_VEDDARTHA_COUNTERS = "sealOfVeddarthaCounters";

    /**
     * Boolean flag on {@code Shackles of Enkidu} ({@code 101733}) indicating it has been put on an
     * opposing vampire in combat and is actively locking/draining that bearer.
     */
    String SHACKLES_OF_ENKIDU_ACTIVATED = "shacklesOfEnkiduActivated";

    /**
     * Methuselah UUID on {@code Shackles of Enkidu} ({@code 101733}) recording the controller of the
     * shackles (remains the original equipping Methuselah when placed on an opposing vampire per
     * {@code [RTR 19960708]}).
     */
    String SHACKLES_OF_ENKIDU_CONTROLLER = "shacklesOfEnkiduController";

    /**
     * Discipline name ({@code "ani"}, {@code "obf"}, or {@code "pre"}) chosen when
     * {@code Vial of Zapathasura's Vitae} ({@code 102391}) is equipped.
     */
    String VIAL_ZAPATHASURA_DISCIPLINE = "vialZapathasuraDiscipline";

    /**
     * Boolean flag on a vampire marked by {@code Sword of Nuln} ({@code 101920}) indicating each point
     * of damage inflicted by the Sword requires double blood to mend ({@code [LSJ 20090901]}).
     */
    String SWORD_NULN_DAMAGE_PENDING = "swordNulnDamagePending";

    /**
     * Integer cumulative damage inflicted to the opposing vampire by {@code Wooden Stake} ({@code 102192})
     * during the current combat, formatted as {@code "targetId:amount"} per combat.
     */
    String WOODEN_STAKE_COMBAT_DAMAGE = "woodenStakeCombatDamage";

    /**
     * Boolean flag on {@link GameView} (turn-scoped) tracking whether the active player played at least
     * one Master card from hand during the current turn's Master phase ({@code Winchester Mansion} {@code 102184}).
     */
    String MASTER_PLAYED_FROM_HAND_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("masterPlayedFromHandThisTurn");

    /**
     * Boolean flag stamped on a vampire entity when burned from in-play ({@code READY}, {@code TORPOR},
     * or {@code INCAPACITATED}) to the Ash Heap ({@code Blessed Resilience} {@code 100181}, {@code [ANK 20210813]}).
     */
    String BURNED_FROM_PLAY = "burnedFromPlay";

    /**
     * Boolean flag on an attached card indicating it stays in {@link net.vekn.vtes.enums.Region#IN_PLAY}
     * even if its host minion moves to {@link net.vekn.vtes.enums.Region#UNCONTROLLED}
     * (e.g., {@code Brainwash} {@code 100245}, {@code [LSJ 20010211]}).
     */
    String REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED = "remainsInPlayWhenHostUncontrolled";

    /**
     * Boolean attribute indicating a vampire cannot have or use ranged weapons except {@code Ivory Bow}
     * ({@code Anachronism} {@code 100050}, {@code [LSJ 20060825]}).
     */
    String CANNOT_HAVE_OR_USE_RANGED_WEAPONS = "cannotHaveOrUseRangedWeapons";

    /**
     * Comma-separated UUIDs of vampires (turn-scoped) against whom this minion cannot block or play
     * reaction cards this turn ({@code Blind Spot} {@code 100188}).
     */
    String BLIND_SPOT_VAMPIRES = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("blindSpotVampires");

    /**
     * Methuselah UUID who temporarily stole a minion (used to clear {@link #TEMPORARY_CONTROL_RETURN_TO}
     * if control is lost before end of turn per {@code [ANK 20210313]}).
     */
    String TEMPORARY_CONTROL_STEALER = "temporaryControlStealer";

    /**
     * Integer snapshot of controlled ready-region minion count for {@code Alvusia} ({@code 100041})
     * so influence-phase counter gains never overwrite {@link #INDEX}.
     */
    String ALVUSIA_PREV_MINION_COUNT = "alvusiaPrevMinionCount";

    /**
     * Boolean turn-scoped flag on a {@link PlayerView} tracking whether an {@code Ashur Tablets}
     * ({@code 100106}) has already been played this turn (limit 1 per turn).
     */
    String ASHUR_TABLETS_PLAYED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("ashurTabletsPlayedThisTurn");

    /**
     * Chosen Blood Brother circle identifier stored on {@code Achilles' Heel} ({@code 100017}).
     */
    String ACHILLES_HEEL_CIRCLE = "achillesHeelCircle";

    /**
     * Named target Methuselah UUID on {@code Betrayer} ({@code 100156}).
     */
    String BETRAYER_TARGET_PLAYER = "betrayerTargetPlayer";

    /**
     * Secretly chosen uncontrolled vampire entity UUID on {@code Betrayer} ({@code 100156}).
     */
    String BETRAYER_SECRET_VAMP = "betrayerSecretVamp";

    /**
     * Integer counter count on {@code Bounty} ({@code 100242}).
     */
    String BOUNTY_COUNTERS = "bountyCounters";

    /**
     * Integer counter count on {@code Brothers Grimm} ({@code 100258}).
     */
    String BROTHERS_GRIMM_COUNTERS = "brothersGrimmCounters";

    /**
     * Boolean flag on a {@link CombatView} marking combat affected by
     * {@code Bar Último Trago, Campina Grande} ({@code 102371}).
     */
    String BAR_ULTIMO_TRAGO_COMBAT = "barUltimoTragoCombat";

    /**
     * Boolean flag on a {@code The British Museum, London} ({@code 102236}) entity tracking its
     * once-per-turn non-electronic/non-vehicle/non-weapon equip unlock.
     */
    String BRITISH_MUSEUM_USED_THIS_TURN = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("britishMuseumUsedThisTurn");

    /**
     * Combatant UUID on a {@link CombatView} marked by {@code Battle Frenzy} ({@code 100141}).
     */
    String BATTLE_FRENZY_TARGET = "battleFrenzyTarget";

    /**
     * Boolean turn-scoped marker on a Salubri antitribu vampire indicating it burned a ready
     * vampire or sent a vampire to torpor in combat or as a {@code (D)} action this turn and may
     * unlock after the minion phase via {@code Code of Samiel} ({@code 100372}).
     */
    String CODE_OF_SAMIEL_UNLOCK_ELIGIBLE = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("codeOfSamielUnlockEligible");

    /**
     * Boolean action-scoped flag set by {@code Contingency Planning} ({@code 100419}) capping
     * resolved bleed pool loss to at most {@code 1}.
     */
    String CONTINGENCY_PLANNING_BLEED_CAP = MarkerLifetime.ACTION_END.key("contingencyPlanningBleedCap");

    /**
     * Boolean turn-scoped marker on a Sabbat vampire chosen by {@code Danse Macabre} ({@code 100491})
     * granting a once-this-turn post-successful-action burn-1-blood-to-unlock opportunity.
     */
    String DANSE_MACABRE_UNLOCK = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("danseMacabreUnlock");

    /**
     * Comma-separated card definition IDs on {@link GameView} prohibited from being played again
     * this turn by {@code Dark Influences} ({@code 100493}).
     */
    String DARK_INFLUENCES_BANNED_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("darkInfluencesBannedCards");

    /**
     * Boolean action-scoped flag indicating a "when the action is/would be successful" effect
     * (such as {@code Dis Pater} {@code 100548}) has been played, locking out earlier-window
     * modifiers/reactions per {@code [LSJ 20050422]}.
     */
    String WOULD_BE_SUCCESSFUL_PHASE_ENTERED = MarkerLifetime.ACTION_END.key("wouldBeSuccessfulPhaseEntered");

    /**
     * Comma-separated {@code <vampireId>:<penalty>} vote penalties recorded by
     * {@code Camarilla Conclave} ({@code 102269}) on an {@link ActionView} or {@link ReferendumView}
     * so burning the 4th counter does not erase the penalty.
     */
    String CAMARILLA_CONCLAVE_PENALTIES = "camarillaConclavePenalties";

    /**
     * Transient minion UUID on {@link GameView} awaiting an optional {@code The Diamond Thunderbolt}
     * ({@code 100543}) interrupt before control change or combat entry.
     */
    String DIAMOND_THUNDERBOLT_PENDING_MINION = "diamondThunderboltPendingMinion";

    /**
     * Transient trigger kind ({@code "CONTROL_CHANGE"} or {@code "COMBAT"}) on {@link GameView}
     * paired with {@link #DIAMOND_THUNDERBOLT_PENDING_MINION}.
     */
    String DIAMOND_THUNDERBOLT_PENDING_KIND = "diamondThunderboltPendingKind";

    /**
     * Transient boolean flag on a vampire indicating a pending control change was prevented by
     * {@code The Diamond Thunderbolt} ({@code 100543}).
     */
    String DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE = "diamondThunderboltPreventedControlChange";

    /**
     * Static {@link net.vekn.vtes.cards.Card} metadata attribute naming the counter attribute
     * (e.g., {@code "counters"}, {@code "blood"}, {@code "pool"}) used by a location permanent
     * so {@code Church of the Order of St. Blaise} ({@code 100347}) can target it even at {@code 0}
     * ({@code [PIB 20110712-1]}).
     */
    String CARD_COUNTER_ATTRIBUTE = "cardCounterAttribute";

    /**
     * Transient Rock-Paper-Scissors choice ({@code ROCK}, {@code PAPER}, {@code SCISSORS}) stored on
     * {@code Cracking the Wall} ({@code 100438}) follow-up prompts.
     */
    String CRACKING_THE_WALL_HOST_CHOICE = "crackingTheWallHostChoice";

    /**
     * Boolean flag on {@code Curse of Nitocris} ({@code 100483}) marking a pending Edge-gain
     * control transfer prompt ({@code [LSJ 19971006]}).
     */
    String CURSE_OF_NITOCRIS_PENDING_TRANSFER = "curseOfNitocrisPendingTransfer";

    /**
     * Boolean attribute indicating a vampire cannot cast votes or ballots (e.g.,
     * {@code Detection} {@code 100533}).
     */
    String CANNOT_CAST_VOTES_OR_BALLOTS = "cannotCastVotesOrBallots";

    /**
     * Boolean marker on a card stored face-down under {@code The Erciyes Fragments}
     * ({@code 100656}) in {@link net.vekn.vtes.enums.Region#REMOVED}.
     */
    String ERCIYES_STORED_CARD = "erciyesStoredCard";

    /**
     * Boolean marker on a Ghoul ally/retainer card stored on {@code Fleshforge Chamber}
     * ({@code 102354}) in {@link net.vekn.vtes.enums.Region#REMOVED}.
     */
    String FLESHFORGE_STORED_CARD = "fleshforgeStoredCard";

    /**
     * High-bidder Methuselah UUID stored on an in-play {@code Extremis Boon} ({@code 100676}).
     */
    String EXTREMIS_BOON_HIGH_BIDDER = "extremisBoonHighBidder";

    /**
     * Transient current high bid amount stored on {@code Extremis Boon} ({@code 100676}) during bidding.
     */
    String EXTREMIS_BOON_CURRENT_BID = "extremisBoonCurrentBid";

    /**
     * Transient target Methuselah UUID awaiting {@code Extremis Boon} ({@code 100676}) intervention.
     */
    String EXTREMIS_BOON_TARGET = "extremisBoonTarget";

    /**
     * Comma-separated UUIDs of Methuselahs who passed during {@code Extremis Boon} ({@code 100676}) bidding.
     */
    String EXTREMIS_BOON_BID_PASSERS = "extremisBoonBidPassers";

    /**
     * Turn-scoped integer stealth bonus on a Malkavian granted by {@code Forest of Shadows}
     * ({@code 100766}, {@code [TOM 19960109]}).
     */
    String FOREST_OF_SHADOWS_TURN_STEALTH = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("forestOfShadowsTurnStealth");

    /**
     * Integer turn-counter stamp on {@link PlayerView} recording the player's own-turn index when
     * {@code Hanging Fermata} ({@code 100883}) was last played (cannot play two own turns in a row).
     */
    String HANGING_FERMATA_LAST_TURN = "hangingFermataLastTurn";

    /**
     * Boolean turn-scoped flag on {@link GameView} protecting {@code Choir} ({@code 100345}) from
     * burning during the current influence phase ({@code Hanging Fermata} {@code 100883}).
     */
    String HANGING_FERMATA_PROTECTED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("hangingFermataProtected");

    /**
     * Transient target vampire UUID on {@link GameView} during {@code Hostile Takeover} ({@code 100939}) auction.
     */
    String HOSTILE_TAKEOVER_TARGET = "hostileTakeoverTarget";

    /**
     * Transient current high bid amount on {@link GameView} during {@code Hostile Takeover} ({@code 100939}) auction.
     */
    String HOSTILE_TAKEOVER_HIGH_BID = "hostileTakeoverHighBid";

    /**
     * Transient current high-bidder player UUID on {@link GameView} during {@code Hostile Takeover} ({@code 100939}) auction.
     */
    String HOSTILE_TAKEOVER_HIGH_BIDDER = "hostileTakeoverHighBidder";

    /**
     * Comma-separated UUIDs of Methuselahs who passed during {@code Hostile Takeover} ({@code 100939}) auction.
     */
    String HOSTILE_TAKEOVER_PASSERS = "hostileTakeoverPassers";

    /**
     * Comma-separated UUIDs of Anarch minions already counted by an in-play {@code Hackerspace}
     * ({@code 100876}, {@code [ANK 20210410]}).
     */
    String HACKERSPACE_SEEN_ANARCHS = "hackerspaceSeenAnarchs";

    /**
     * Boolean attribute marking a vampire as Bahari (e.g., {@code Infamous Insurgent} {@code 100975},
     * {@code Lilith's Blessing} {@code 101108}).
     */
    String BAHARI = "bahari";

    /**
     * Boolean attribute marking a card or vampire as a member of the Mithraic Mysteries
     * ({@code The Mithraeum, London} {@code 102240}, {@code Mithraic Cultist} {@code 102241}).
     */
    String MITHRAIC_MYSTERIES = "mithraicMysteries";

    /**
     * Boolean attribute marking a card as Operation Antigen
     * ({@code Mobile HQ, Operation Antigen} {@code 102242}).
     */
    String OPERATION_ANTIGEN = "operationAntigen";

    /**
     * Comma-separated card definition IDs imprinted on {@code Inceptor} ({@code 100969}).
     */
    String INCEPTOR_CARDS = "inceptorCards";

    /**
     * Full discipline key chosen for {@code Infernal Pact} ({@code 100979}, {@code [LSJ 19980303]}).
     */
    String INFERNAL_PACT_DISCIPLINE = "infernalPactDiscipline";

    /**
     * Action-scoped serialized {@code minionUuid=delta,...} map of strength bonuses that survive
     * source permanent burning (e.g., {@code In Memory of the Two Lands} {@code 100967}).
     */
    String ACTION_STRENGTH_BONUSES = MarkerLifetime.ACTION_END.key("actionStrengthBonuses");

    /**
     * Strike-scoped integer strength bonus stored on a {@link CombatEffectView}
     * (e.g., {@code Island of Yiaros} {@code 101013}).
     */
    String STRIKE_STRENGTH_BONUS = "strikeStrengthBonus";

    /**
     * Temporary control return player UUID scheduled for the start of the stealer's next unlock
     * phase ({@code Malkavian Dementia} {@code 101150}, {@code [ANK 20200629-2]}).
     */
    String UNLOCK_RETURN_TO = "unlockReturnTo";

    /**
     * Stealer player UUID whose next unlock phase triggers {@link #UNLOCK_RETURN_TO}
     * ({@code Malkavian Dementia} {@code 101150}).
     */
    String UNLOCK_RETURN_ON_CONTROLLER = "unlockReturnOnController";

    /**
     * Integer global turn counter recorded when a vampire moved from uncontrolled to ready during
     * an influence phase ({@code New in Town} {@code 101278}, {@code Legendary Vampire} {@code 101091}).
     */
    String INFLUENCE_READY_TURN = "influenceReadyTurn";

    /**
     * Active Methuselah UUID whose influence phase moved this vampire to ready
     * ({@code New in Town} {@code 101278}, {@code Legendary Vampire} {@code 101091}).
     */
    String INFLUENCE_READY_PLAYER = "influenceReadyPlayer";

    /**
     * Persisted pool cost actually paid when recruiting an ally (used by {@code Khobar Towers, Al-Khubar}
     * {@code 101048} for X-cost allies per {@code [ANK 20170716]}).
     */
    String RECRUITED_POOL_COST = "recruitedPoolCost";

    /**
     * Persisted blood cost actually paid when recruiting an ally (used by {@code Khobar Towers, Al-Khubar}
     * {@code 101048} for X-cost allies per {@code [ANK 20170716]}).
     */
    String RECRUITED_BLOOD_COST = "recruitedBloodCost";

    /**
     * Game-scoped override UUID of the next Methuselah to take a turn after a {@code Last Stand}
     * ({@code 101074}, {@code [LSJ 20090731]}) oust ends the current turn.
     */
    String LAST_STAND_NEXT_PLAYER = "lastStandNextPlayer";

    /**
     * Fixed integer pool-burn value {@code X} snapshotted when {@code Leadership Vacuum}
     * ({@code 101078}) enters play (decoupled from counter count per {@code [ANK 20221024]}).
     */
    String LEADERSHIP_VACUUM_FIXED_X = "leadershipVacuumFixedX";

    /**
     * Transient UUID of a ready titled vampire burned/sent to torpor eligible for {@code Leadership Vacuum}
     * ({@code 101078}).
     */
    String LEADERSHIP_VACUUM_TARGET = "leadershipVacuumTarget";

    /**
     * Transient vote count snapshotted for {@link #LEADERSHIP_VACUUM_TARGET} ({@code Leadership Vacuum}
     * {@code 101078}, {@code [ANK 20211009]}).
     */
    String LEADERSHIP_VACUUM_VOTES = "leadershipVacuumVotes";

    /**
     * Transient UUID of an ally about to be burned in combat eligible for {@code Left for Dead}
     * ({@code 101084}).
     */
    String LEFT_FOR_DEAD_COMBAT_BURN_PENDING = "leftForDeadCombatBurnPending";

    /**
     * Boolean flag on a minion preventing it from unlocking as normal during its controller's unlock
     * phase ({@code Kindred Society Games} {@code 101054}, {@code Left for Dead} {@code 101084},
     * {@code Obsession} {@code 101311}, {@code Masquerade Endangered} {@code 101183}).
     */
    String SKIP_NORMAL_UNLOCK = "skipNormalUnlock";

    /**
     * Boolean flag on {@link GameView} or a card indicating transfers cannot move counters to or from
     * uncontrolled minions ({@code King's Rising} {@code 101059}).
     */
    String NO_UNCONTROLLED_TRANSFERS = "noUncontrolledTransfers";

    /**
     * UUID of a {@code The Line} ({@code 101110}) card locked to discount a played card, unlocked if
     * that card is canceled as played ({@code [ANK 20230620]}).
     */
    String THE_LINE_LOCKED_ID = "theLineLockedId";

    /**
     * Transient player UUID of a Methuselah whose pending oust may be prevented by {@code Life Boon}
     * ({@code 101103}).
     */
    String LIFE_BOON_PENDING_OUST = "lifeBoonPendingOust";

    /**
     * Debtor Methuselah UUID tracked on an in-play {@code Life Boon} ({@code 101103}) or
     * {@code Major Boon} ({@code 101145}).
     */
    String BOON_DEBTOR = "boonDebtor";

    /**
     * Creditor Methuselah UUID tracked on an in-play {@code Life Boon} ({@code 101103}) or
     * {@code Major Boon} ({@code 101145}).
     */
    String BOON_CREDITOR = "boonCreditor";

    /**
     * Integer count of half-victory-points (each unit = {@code 0.5 VP}) on a {@link PlayerView}
     * for {@code Life Boon} ({@code 101103}, {@code [RTR 19991206]}).
     */
    String HALF_VICTORY_POINTS = "halfVictoryPoints";

    /**
     * Transient UUID of a vampire going to torpor after combat eligible for {@code Minor Boon}
     * ({@code 101219}, {@code [RTR 19950509-2]}).
     */
    String MINOR_BOON_TORPOR_PENDING = "minorBoonTorporPending";

    /**
     * Transient UUID of a vampire who just gained blood from a successful hunt eligible for
     * {@code Masquerade Endangered} ({@code 101183}, {@code [LSJ 20050720-2]}).
     */
    String MASQUERADE_ENDANGERED_PENDING = "masqueradeEndangeredPending";

    /**
     * Integer blood gained recorded alongside {@link #MASQUERADE_ENDANGERED_PENDING}.
     */
    String MASQUERADE_ENDANGERED_AMOUNT = "masqueradeEndangeredAmount";

    /**
     * Boolean attribute on {@code Card} marking a once-per-game card recorded automatically on play
     * and cancellation ({@code [ANK 20190104]}).
     */
    String ONCE_PER_GAME = "oncePerGame";

    /**
     * Boolean attribute on {@code Card} marking a once-per-turn card recorded automatically on play
     * and cancellation ({@code [ANK 20190104]}).
     */
    String ONCE_PER_TURN = "oncePerTurn";

    /**
     * Turn-scoped comma-separated card IDs of once-per-turn Master cards already played this turn
     * (including canceled copies per {@code [ANK 20190104]}).
     */
    String PLAYED_ONCE_PER_TURN_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("playedOncePerTurnCards");

    /**
     * Action-scoped flag marking a minion action announced out of turn via {@code Madness Network}
     * ({@code 101139}).
     */
    String MADNESS_NETWORK_ACTING_OUT_OF_TURN = MarkerLifetime.ACTION_END.key("madnessNetworkActingOutOfTurn");

    /**
     * Transient serialized state for {@code Malkavian Game} ({@code 101153}), {@code Malkavian Prank}
     * ({@code 101155}), and {@code Malkavian Time Auction} ({@code 101158}).
     */
    String MALKAVIAN_SUBGAME_STATE = "malkavianSubgameState";

    /**
     * Integer count of torture counters placed on a vampire by {@code The Path of Lilith}
     * ({@code 101363}).
     */
    String TORTURE_COUNTERS = "tortureCounters";

    /**
     * Integer pool penalty paid for Scarce when influencing a vampire into the ready region during
     * the current influence phase ({@code The Path of Tears} {@code 101369}).
     */
    String INFLUENCE_SCARCE_PAID = "influenceScarcePaid";

    /**
     * Transient UUID of the vampire most recently moved from uncontrolled to ready during the
     * current influence phase ({@code The Path of Tears} {@code 101369}, {@code Proxy Kissed}
     * {@code 101504}).
     */
    String LAST_INFLUENCE_READY_VAMP = "lastInfluenceReadyVamp";

    /**
     * UUID of the opponent location entity proxy-contested by {@code Political Seizure}
     * ({@code 101416}, {@code [LSJ 19980223]}).
     */
    String PROXY_CONTEST_TARGET = "proxyContestTarget";

    /**
     * Boolean card-definition metadata flag indicating an in-play permanent with
     * {@link #COUNTERS} {@code <= 0} must NOT be auto-burned by state check (e.g.
     * {@code Powerbase: Madrid} {@code 101437}, {@code Powerbase: Rome} {@code 101441}).
     */
    String SURVIVES_ZERO_COUNTERS = "survivesZeroCounters";

    /**
     * Boolean card-definition metadata flag indicating an in-play permanent storing blood counters
     * in {@link #BLOOD} is burned when its blood reaches {@code 0} (e.g. {@code Powerbase: Barranquilla}
     * {@code 101431}, {@code Powerbase: Mexico City} {@code 101438}, {@code Powerbase: New York}
     * {@code 101440}, {@code Protracted Investment} {@code 101502}).
     */
    String BURNS_AT_ZERO_BLOOD = "burnsAtZeroBlood";

    /**
     * Integer master-phase action penalty applied at the start of a Methuselah's next master phase
     * (e.g. {@code Proxy Kissed} {@code 101504} played during own influence phase, {@code [PIB 20150524]}).
     */
    String NEXT_TURN_MASTER_ACTION_PENALTY = "nextTurnMasterActionPenalty";

    /**
     * Player-scoped comma-separated minion UUIDs that successfully bled this Methuselah for more
     * than 1 pool since their last turn ({@code Retribution} {@code 101619}, {@code [LSJ 20020429]}).
     */
    String RECENT_BLEED_GT1_MINIONS = "recentBleedGt1Minions";

    /**
     * Player-scoped comma-separated vampire UUIDs that committed diablerie since this Methuselah's
     * last turn ({@code Rogue} {@code 101647}, {@code [LSJ 20020429]}).
     */
    String RECENT_DIABLERIE_VAMPIRES = "recentDiablerieVampires";

    /**
     * Boolean flag marking a vampire card stored face-down on {@code Père Lachaise, France}
     * ({@code 101385}, {@code [LSJ 20040812]}).
     */
    String PERE_LACHAISE_STORED = "pereLachaiseStored";

    /**
     * Transient UUID of a vampire whose blood hunt referendum just passed and may be replaced by
     * {@code Redline} ({@code 101580}).
     */
    String REDLINE_PENDING_VAMP = "redlinePendingVamp";

    /**
     * UUID of a {@code Powerbase: Tshwane} ({@code 101443}) location locked to pay 1 pool of a card
     * cost, unlocked if that card is canceled as played ({@code [LSJ 20090705]}).
     */
    String TSHWANE_LOCKED_ID = "tshwaneLockedId";

    /**
     * Game-action UUID of the card play for which {@code Ravnos Cache} ({@code 101552}) was locked,
     * allowing its remaining counters to split across both blood and pool costs of that same
     * dual-cost equipment ({@code [RTR 19960112]}).
     */
    String RAVNOS_CACHE_LOCKED_FOR_GA = "ravnosCacheLockedForGa";

    /**
     * Action-scoped boolean flag marking a {@code Powerbase: Zürich} ({@code 101445}) action whose
     * Edge burn triggers immediately if blocked before any reaction cards.
     */
    String POWERBASE_ZURICH_ACTION = MarkerLifetime.ACTION_END.key("powerbaseZurichAction");

    /**
     * Turn-scoped serialized per-player state for {@code Porto de Santos} ({@code 102366})
     * sequential clockwise crypt selection prompts.
     */
    String PORTO_DE_SANTOS_QUEUE = "portoDeSantosQueue";

    /**
     * Boolean flag on a {@code Pentex™ Loves You!} ({@code 101383}) action grant storing the
     * chosen Sabbat vampire UUID authorized to burn 1 blood for {@code +1} bleed once this action.
     */
    String PENTEX_LOVES_YOU_TARGET = MarkerLifetime.ACTION_END.key("pentexLovesYouTarget");

    /**
     * Boolean flag marking that the {@code Pentex™ Loves You!} ({@code 101383}) {@code +1} bleed
     * option has already been used during the current action.
     */
    String PENTEX_LOVES_YOU_USED = MarkerLifetime.ACTION_END.key("pentexLovesYouUsed");

    /**
     * Game-level boolean flag indicating {@code Tajdid} ({@code 101927}) has resolved, lifting
     * the Blood Curse diablerie prohibition for all Banu Haqim (including those entering play later).
     */
    String TAJDID_ACTIVE = "tajdidActive";

    /**
     * Player-scoped comma-separated minion UUIDs that successfully bled this Methuselah since
     * their last turn ({@code The Treatment} {@code 102017}, {@code [LSJ 20020429]}).
     */
    String RECENT_BLEEDERS = "recentBleeders";

    /**
     * Turn number on which a minion entered play (used by {@code Toy Chest Test} {@code 102002},
     * {@code [LSJ 20020429]}).
     */
    String ENTERED_PLAY_TURN = "enteredPlayTurn";

    /**
     * Monotonic 1-based game turn counter stored on {@code GameView} and incremented on each
     * {@code nextTurn()} transition.
     */
    String TURN_NUMBER = "turnNumber";

    /**
     * Player-scoped turn number of the end of that Methuselah's most recent completed turn (used
     * by {@code Toy Chest Test} {@code 102002} to test "put into play since your last turn").
     */
    String LAST_TURN_NUMBER = "lastTurnNumber";

    /**
     * Boolean flag on a permanent/vampire recording that it has ever been contested while in play
     * ({@code Toy Chest Test} {@code 102002}).
     */
    String EVER_CONTESTED = "everContested";

    /**
     * Turn number of the controller's influence phase in which a vampire moved from uncontrolled
     * to ready ({@code Static Virtue} {@code 101862}).
     */
    String MOVED_TO_READY_INFLUENCE_TURN = "movedToReadyInfluenceTurn";

    /**
     * Player-scoped turn number of that Methuselah's most recent completed influence phase
     * ({@code Static Virtue} {@code 101862}).
     */
    String LAST_INFLUENCE_TURN = "lastInfluenceTurn";

    /**
     * Action-scoped boolean flag set by {@code Storm Sewers} ({@code 101878}) so resulting combat
     * skips Determine Range and starts at close range ({@code [PIB 20120214]}).
     */
    String STORM_SEWERS_CLOSE = MarkerLifetime.ACTION_END.key("stormSewersClose");

    /**
     * Action-scoped boolean flag set by {@code Two Wrongs} ({@code 102052}) so the next card that
     * would change the target of the bleed is automatically canceled as played ({@code [ANK 20260216]}).
     */
    String TWO_WRONGS_CANCEL_REDIRECT = MarkerLifetime.ACTION_END.key("twoWrongsCancelRedirect");

    /**
     * Action-scoped UUID of the vampire unlocked/blocking via {@code Special Report} ({@code 101841}).
     */
    String SPECIAL_REPORT_MINION = MarkerLifetime.ACTION_END.key("specialReportMinion");

    /**
     * Action-scoped boolean flag marking that {@code Special Report}'s once-this-action 1-pool for
     * {@code +1} intercept grant has been used.
     */
    String SPECIAL_REPORT_INTERCEPT_USED = MarkerLifetime.ACTION_END.key("specialReportInterceptUsed");

    /**
     * Game-level integer bonus for {@code Sunset Strip, Hollywood} ({@code 101904}) granting
     * {@code +1} stealth on hunts until the activating player's next unlock phase.
     */
    String SUNSET_STRIP_HUNT_STEALTH = "sunsetStripHuntStealth";

    /**
     * Game-level UUID of the player whose next unlock phase clears {@link #SUNSET_STRIP_HUNT_STEALTH}.
     */
    String SUNSET_STRIP_HUNT_OWNER = "sunsetStripHuntOwner";

    /**
     * Optional UUID of the uncontrolled vampire tracked by {@code Tomb of Rameses III} ({@code 101987}).
     */
    String TOMB_RAMESES_TARGET = "tombRamesesTarget";

    /**
     * Boolean flag on {@code Trophy: Chosen} ({@code 102027}) recording whether the host vampire
     * was already Black Hand when Chosen moved to it (granting Seraph).
     */
    String TROPHY_CHOSEN_WAS_BLACK_HAND = "trophyChosenWasBlackHand";

    /**
     * Chosen clan name persisted on {@code Trophy: Clan Respect} ({@code 102028}).
     */
    String TROPHY_CLAN_RESPECT = "trophyClanRespect";

    /**
     * Chosen discipline key persisted on {@code Trophy: Discipline} ({@code 102030}).
     */
    String TROPHY_DISCIPLINE = "trophyDiscipline";

    /**
     * Boolean flag marking a Master: Discipline card animated into a 1-cap clanless Sabbat vampire
     * by {@code Shock Troops} ({@code 101768}, {@code [LSJ 20071001-1]}).
     */
    String SHOCK_TROOPS_VAMPIRE = "shockTroopsVampire";

    /**
     * Turn number on which a {@code Shock Troops} vampire was created (must hunt on that turn).
     */
    String SHOCK_TROOPS_MUST_HUNT_TURN = "shockTroopsMustHuntTurn";

    /**
     * Boolean flag marking {@code Trophy: Progeny} ({@code 102035}) while converted into a 2-cap
     * non-unique vampire ({@code [LSJ 20020115]}, {@code [RTR 19990712]}, {@code [LSJ 20041201-2]}).
     */
    String PROGENY_VAMPIRE = "progenyVampire";

    /**
     * Boolean card-definition metadata marking a card (e.g., {@code Spontaneous Power} {@code 101855})
     * that counts as a Master: Discipline card only while in play (not in library/hand/ash heap).
     */
    String IN_PLAY_DISCIPLINE_CARD = "inPlayDisciplineCard";

    /**
     * Player-scoped integer unpaid pool debt from {@code Temptation of Greater Power} ({@code 101955}),
     * paid during the player's discard phase.
     */
    String TEMPTATION_DEBT = "temptationDebt";

    /**
     * Serialized bidding/trade workflow state for {@code Temptation of Greater Power} ({@code 101955})
     * and {@code Succubus Club} ({@code 101893}).
     */
    String TEMPTATION_BID_STATE = "temptationBidState";

    /**
     * Transient UUID payload {@code "diableristId:victimId"} for {@code Subdued by the Blood}
     * ({@code 101890}) pre-Blood-Hunt out-of-turn window.
     */
    String SUBDUED_BY_BLOOD_PENDING = "subduedByBloodPending";

    /**
     * UUID of a {@code The Shard, London} ({@code 102244}) or {@code Sunset Strip, Hollywood}
     * ({@code 101904}) location pre-locked for a card play, unlocked if that card is canceled.
     */
    String PRELOCKED_COST_LOCATION_ID = "prelockedCostLocationId";

    /**
     * Integer disease counter count (max {@code 1}) placed on a vampire by
     * {@code Vampiric Disease} ({@code 102088}).
     */
    String DISEASE_COUNTERS = "diseaseCounters";

    /**
     * Integer poison counter count accumulated on {@code Vicissitude Poisoning} ({@code 102117}).
     */
    String POISON_COUNTERS = "poisonCounters";

    /**
     * UUID of the Methuselah who placed {@code Vast Wealth} ({@code 102092}) so stolen minions
     * cannot use it ({@code [RTR 19951017]}).
     */
    String VAST_WEALTH_PLACER = "vastWealthPlacer";

    /**
     * Player-scoped boolean flag recording that this Methuselah has already played
     * {@code Vox Domini} ({@code 102132}) this game (persisted even on cancel per {@code [ANK 20190104]}).
     */
    String VOX_DOMINI_PLAYED = "voxDominiPlayed";

    /**
     * Action-scoped boolean flag set when the acting minion leaves {@link net.vekn.vtes.enums.Region#READY}
     * during an action so mid-action rescues (e.g. {@code Warsaw Station}) cannot continue the action
     * or referendum ({@code [LSJ 20090325-1]}, {@code [ANK 20220218]}).
     */
    String ACTOR_LEFT_READY_DURING_ACTION = MarkerLifetime.ACTION_END.key("actorLeftReadyDuringAction");

    /**
     * Combat-round-scoped integer storing the combat round number in which {@code Warning Sirens}
     * ({@code 102147}) granted this combatant an optional {@code Strike: dodge}.
     */
    String WARNING_SIRENS_DODGE_ROUND = "warningSirensDodgeRound";

    /**
     * Action-scoped UUID of the directed-action target granted {@code +1} intercept by
     * {@code Warning Sirens} ({@code 102147}).
     */
    String WARNING_SIRENS_INTERCEPT = MarkerLifetime.ACTION_END.key("warningSirensIntercept");

    /**
     * Transient UUID of the vampire that most recently gained blood from hunting, enabling
     * {@code XTC-Laced Blood} ({@code 102198}, {@code [LSJ 20050720-2]}).
     */
    String XTC_HUNT_WINDOW_VAMP = "xtcHuntWindowVamp";

    /**
     * Boolean attached-card marker indicating the host vampire must hunt during its controller's
     * minion phase even at full capacity ({@code XTC-Laced Blood} {@code 102198}).
     */
    String MANDATORY_HUNT_ATTACHED = "mandatoryHuntAttached";

    /**
     * Optional UUID of the opponent's location chosen by {@code Zoning Board} ({@code 102211})
     * until the end of the controller's minion phase.
     */
    String ZONING_BOARD_TARGET = "zoningBoardTarget";

    /**
     * Turn-scoped marker recording that a Ravnos vampire has already performed the
     * {@code Week of Nightmares} ({@code 102166}) special hunt this turn.
     */
    String WEEK_OF_NIGHTMARES_HUNT_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("weekOfNightmaresHuntUsed");

    /**
     * Boolean attribute indicating that this minion cannot take any actions.
     */
    String CANNOT_ACT = "cannotAct";

    /**
     * Boolean attribute indicating that this minion cannot play cards requiring superior Disciplines
     * (e.g., {@code Fata Amria} {@code 100706}).
     */
    String CANNOT_PLAY_SUPERIOR_DISCIPLINES = "cannotPlaySuperiorDisciplines";

    /**
     * Boolean attribute indicating that this vampire cannot perform the standard self-rescue action
     * from torpor (e.g., inferior {@code Mummify} {@code 101251}).
     */
    String CANNOT_RESCUE_SELF = "cannotRescueSelf";

    /**
     * UUID of the minion that recruited this ally into play (e.g., {@code Hexaped} {@code 100914}).
     */
    String RECRUITED_BY_MINION = "recruitedByMinion";

    /**
     * Boolean marker indicating this ally was recruited using the superior discipline level
     * (e.g., {@code Infernal Servitor} {@code 100981} recruited at {@code [DAI]}).
     */
    String RECRUITED_WITH_SUPERIOR = "recruitedWithSuperior";

    /**
     * Boolean marker restricting a play-as-vampire ally to non-ally cards only
     * ({@code Nocturn} {@code 101293}).
     */
    String PLAY_AS_VAMPIRE_NON_ALLY_ONLY = "playAsVampireNonAllyOnly";

    /**
     * Boolean marker enabling an ally to play basic cards of any attached {@code Master: Discipline}
     * as a vampire ({@code Bima} {@code 100160}, {@code [LSJ 20071006]}).
     */
    String PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE = "playAsVampireAttachedDiscipline";

    /**
     * Boolean marker restricting a play-as-vampire ally to at most one discipline card per turn
     * ({@code Ananasi Vampirephile} {@code 100051}).
     */
    String PLAY_AS_VAMPIRE_ONCE_PER_TURN = "playAsVampireOncePerTurn";

    /**
     * Sect name mimicked while an ally is playing discipline cards as a vampire
     * ({@code Grey Thorne} {@code 100858} as {@code ANARCH}, {@code [ANK 20180731-1]}).
     */
    String PLAY_AS_VAMPIRE_SECT = "playAsVampireSect";

    /**
     * Boolean card/entity marker indicating this ally/minion cannot block actions
     * ({@code Informant} {@code 100983}).
     */
    String CANNOT_BLOCK = "cannotBlock";

    /**
     * Boolean card/entity marker indicating this ally/minion cannot bleed
     * ({@code Caiaphas Smith} {@code 100276}).
     */
    String CANNOT_BLEED = "cannotBleed";

    /**
     * Action-scoped UUID of {@code Brigitte Gebauer} ({@code 100254}) locked to grant +1 bleed
     * (burns 1 life if blocked and combat occurs).
     */
    String BRIGITTE_BLEED_ALLY = MarkerLifetime.ACTION_END.key("brigitteBleedAlly");

    /**
     * Boolean marker on {@code Cry Wolf} ({@code 100475}) indicating it must enter combat as its
     * mandatory minion action ({@code [LSJ 20090226]}).
     */
    String CRY_WOLF_MUST_ENTER_COMBAT = "cryWolfMustEnterCombat";

    /**
     * Action-scoped flag recording that {@code Harzomatuili} ({@code 100890}) already burned 1 life
     * for +1 intercept during the current directed action.
     */
    String HARZOMATUILI_USED = MarkerLifetime.ACTION_END.key("harzomatuiliUsed");

    /**
     * Action-scoped flag recording that a {@code Neighborhood Watch Commander} ({@code 101270})
     * already dealt 1 damage for the current unsuccessful action (max 1 copy per action).
     */
    String NEIGHBORHOOD_WATCH_USED = MarkerLifetime.ACTION_END.key("neighborhoodWatchUsed");

    /**
     * Integer count of pathos counters on an ash-heap retainer brought into play by
     * {@code Ambrosius, The Ferryman} ({@code 100044}).
     */
    String AMBROSIUS_PATHOS_COUNTERS = "ambrosiusPathosCounters";

    /**
     * UUID of the recruiting Tremere antitribu linked to a Methuselah by {@code Hexaped}
     * ({@code 100914}) via a link counter.
     */
    String HEXAPED_LINK_RECRUITER = "hexapedLinkRecruiter";

    /**
     * Action-scoped UUID of {@code Iara} ({@code 102382}) redirecting a blocked minion into combat
     * with Iara instead of the acting minion.
     */
    String IARA_REDIRECT_COMBAT = MarkerLifetime.ACTION_END.key("iaraRedirectCombat");

    /**
     * Turn-scoped integer count of {@code Nocturn} ({@code 101293}) {@code [OBT]} recruits
     * performed by a vampire this turn (cumulative +1 blood cost per additional recruit).
     */
    String NOCTURN_REPEAT_COUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("nocturnRepeatCount");

    /**
     * Combat-round-1 boolean marker indicating {@code Ossian} ({@code 101333}) locks out
     * opposing strikes/maneuvers unless opponent has Auspex ({@code [LSJ 20050201]}).
     */
    String OSSIAN_BLOOD_SPENT_ROUND = "ossianBloodSpentRound";

    /**
     * Action-scoped boolean indicating {@code Aaron Fletcher, Silent Investor} ({@code 102367})
     * stored this face-down equipment card.
     */
    String AARON_STORED_EQUIPMENT = "aaronStoredEquipment";

    /**
     * Action-scoped UUID of an {@code Ohoyo Hopoksia (Bastet)} ({@code 101317}) locked to
     * intercept incoming combat on behalf of a minion controlled by her Methuselah.
     */
    String OHOYO_INTERCEPTOR = MarkerLifetime.ACTION_END.key("ohoyoInterceptor");

    /**
     * Transient boolean marker set on a location when its controller declined to burn
     * {@code Guardian Ghoul} ({@code 100867}) to prevent burning it.
     */
    String GUARDIAN_GHOUL_DECLINED = "guardianGhoulDeclined";

    /**
     * Turn-scoped marker indicating a minion was temporarily stolen by {@code Puppeteer}
     * ({@code 101519}) until end of turn, storing the original controller UUID.
     */
    String PUPPETEER_ORIGINAL_CONTROLLER = "puppeteerOriginalController";

    /**
     * Boolean attribute on an Ally card restricting its {@code PLAY_AS_VAMPIRE_DISCIPLINES}
     * ability to {@code Combat} cards only (e.g., {@code Reanimated Corpse} {@code 101563}).
     */
    String PLAY_AS_VAMPIRE_COMBAT_ONLY = "playAsVampireCombatOnly";

    /**
     * Boolean attribute on an Ally card enforcing that its multi-discipline
     * {@code PLAY_AS_VAMPIRE_DISCIPLINES} ("X or Y") ability can satisfy at most one discipline
     * requirement on a multi-discipline card ({@code [LSJ 20011217]}, {@code [LSJ 20090508]}).
     */
    String PLAY_AS_VAMPIRE_SINGLE_DISCIPLINE = "playAsVampireSingleDiscipline";

    /**
     * Boolean marker on a combat card stored out-of-play ({@link net.vekn.vtes.enums.Region#REMOVED})
     * on {@code Shadow Court Satyr} ({@code 101737}).
     */
    String SATYR_STORED_COMBAT_CARD = "satyrStoredCombatCard";

    /**
     * Integer count of pathos counters on {@code Reanimated Corpse} ({@code 101563}).
     */
    String REANIMATED_CORPSE_PATHOS = "reanimatedCorpsePathos";

    /**
     * Turn-scoped boolean flag on an acting minion who successfully recruited {@code Repo Man}
     * ({@code 101605}), unlocking them at the end of the turn if ready and uncontested.
     */
    String REPO_MAN_EOT_UNLOCK = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("repoManEotUnlock");

    /**
     * Combat-round-scoped comma-separated packet IDs to which {@code Valerie Diaz, Antigen Commander}
     * ({@code 102245}) granted immunity to non-aggravated damage.
     */
    String VALERIE_DIAZ_IMMUNE_PACKETS = "valerieDiazImmunePackets";

    /**
     * Action-scoped boolean flag set by pre-block hooks (e.g., {@code Ghoul Messenger} {@code 100818})
     * indicating that a successful block does not lock the blocking minion (without unlocking an
     * already-locked woken blocker).
     */
    String SKIPS_BLOCKER_LOCK_ON_BLOCK = "skipsBlockerLockOnBlock";

    /**
     * Game-action-scoped boolean marker preventing {@code Infernal Familiar} ({@code 100978}) from
     * adding duplicate investment counters when finalization re-enters after {@code PAY_COST}.
     */
    String INFERNAL_FAMILIAR_CHECKED = "infernalFamiliarChecked";

    /**
     * Combat-scoped UUID storing the original acting minion ID before {@code Nar-Sheptha}
     * ({@code 101264}) swapped roles, enabling immediate mid-combat reversion if burned/suppressed
     * ({@code [ANK 20211022]}).
     */
    String NAR_SHEPTHA_ORIGINAL_ACTING = "narShepthaOriginalActing";

    /**
     * Combat-scoped UUID storing the original defending minion ID before {@code Nar-Sheptha}
     * ({@code 101264}) swapped roles.
     */
    String NAR_SHEPTHA_ORIGINAL_DEFENDING = "narShepthaOriginalDefending";

    /**
     * Combat-scoped UUID of the {@code Nar-Sheptha} ({@code 101264}) retainer entity that swapped
     * the acting and defending minion roles for the current combat.
     */
    String NAR_SHEPTHA_SWAPPED_BY = "narShepthaSwappedBy";

    /**
     * Round-scoped {@code combatId:round} token stamped on an equipped weapon used by a
     * {@code Ghoul Retainer} ({@code 100819}) so neither the employing minion nor another retainer
     * can reuse that weapon during the same round.
     */
    String RETAINER_USED_WEAPON_ROUND = "retainerUsedWeaponRound";

    /**
     * Static card attribute specifying superior-level retainer combat damage (e.g., {@code Hatch
     * the Viper} {@code [PRO][SER]} dealing 2 damage instead of 1).
     */
    String RETAINER_COMBAT_SUPERIOR_DAMAGE = "retainerCombatSuperiorDamage";

    /**
     * Static card attribute restricting a retainer's automatic combat damage to hosts matching the
     * given clan (e.g., {@code "Gargoyle"} on {@code Razor Bat} and {@code Stone Dog}).
     */
    String RETAINER_COMBAT_HOST_CLAN = "retainerCombatHostClan";

    /**
     * Static card attribute restricting a retainer's automatic combat damage to combating the
     * acting minion only (e.g., {@code Elephant Guardian} {@code 100626}).
     */
    String RETAINER_COMBAT_VS_ACTING_ONLY = "retainerCombatVsActingOnly";

    /**
     * Round-scoped player choice on {@code Duma Rafiki} ({@code 100593}): {@code "DAMAGE"} or a
     * chosen opposing weapon UUID.
     */
    String DUMA_RAFIKI_CHOICE = "dumaRafikiChoice";

    /**
     * Round-scoped player choice on {@code Ghoul Retainer} ({@code 100819}): {@code "DAMAGE"} or a
     * chosen equipped weapon UUID.
     */
    String GHOUL_RETAINER_CHOICE = "ghoulRetainerChoice";

    /**
     * Game-level boolean marker indicating that a queued follow-up combat (e.g., {@code Psyche!})
     * is deferred until post-combat hand-size draw/discard adjustments complete ({@code [LSJ 20030530]}).
     */
    String DEFERRED_QUEUED_COMBAT = "deferredQueuedCombat";

    /**
     * Combat-round-scoped choice attribute storing whether {@code Ilomba} ({@code 100956}) or its
     * host resolves simultaneous damage first ({@code [LSJ 20090617-2]}).
     */
    String ILOMBA_DAMAGE_ORDER = "ilombaDamageOrder";

    /**
     * Turn-scoped boolean marker set on a permanent when it unlocks normally during its
     * controller's unlock phase.
     */
    String UNLOCKED_NORMALLY_THIS_TURN = "unlockedNormallyThisTurn";

    /**
     * Game-level boolean toggled by {@code Reversal of Fortunes} ({@code 101629}) reversing turn
     * order while keeping each Methuselah's prey to the left.
     */
    String PLAY_DIRECTION_REVERSED = "playDirectionReversed";

    /**
     * Minion-level cumulative integer counter incremented by {@code Sabbat Priest} ({@code 101667})
     * and {@code Camarilla Exemplary} ({@code 100284}): any vampire attempting to block this
     * vampire unconditionally burns this much blood ({@code [LSJ 19970707]} {@code [LSJ 19980225]}).
     */
    String BLOCK_ATTEMPT_BURN_BLOOD = "blockAttemptBurnBlood";

    /**
     * Game-level integer storing the {@link #ROUND} (turn number) in which the most recent
     * referendum resolved, used by {@code Tribunal Judgment} ({@code 102022}) ({@code [LSJ 20020429]}).
     */
    String LAST_REFERENDUM_TURN = "lastReferendumTurn";

    /**
     * Game-level CSV of {@code <minionUuid>:<votesCast>} entries from the most recent referendum,
     * used by {@code Tribunal Judgment} ({@code 102022}).
     */
    String LAST_REFERENDUM_VOTES = "lastReferendumVotes";

    /**
     * Player-level integer counter (max 2) for {@code Sabbat Threat} ({@code 101668}) threat counters.
     */
    String SABBAT_THREAT_COUNTERS = "sabbatThreatCounters";

    /**
     * Game-level boolean locked to {@code true} when {@code Veles' Hunt} ({@code 102099}) fails or
     * is canceled, preventing any further plays of {@code Veles' Hunt} for the rest of the game.
     */
    String VELES_HUNT_LOCKED = "velesHuntLocked";

    /**
     * Game-level CSV queue of player UUIDs awaiting ash-heap library card selection for
     * {@code Reinforcements} ({@code 101590}).
     */
    String REINFORCEMENTS_QUEUE = "reinforcementsQueue";

    /**
     * Game-level CSV queue of player UUIDs awaiting optional ready vampire choice for
     * {@code Reins of Power} ({@code 101591}).
     */
    String REINS_OF_POWER_QUEUE = "reinsOfPowerQueue";

    /**
     * Game-level CSV of {@code <playerUuid>:<capacity>} choices recorded during
     * {@code Reins of Power} ({@code 101591}).
     */
    String REINS_OF_POWER_CHOICES = "reinsOfPowerChoices";

    /**
     * Game-level CSV queue of vampire UUIDs awaiting optional Camarilla sect conversion prompts
     * from {@code Ravnos Acceptance} / {@code Revocation of Tyre} / {@code Giovanni Acceptance}.
     */
    String CLAN_ACCEPTANCE_QUEUE = "clanAcceptanceQueue";

    /**
     * Game-level integer set by {@code Political Flux} ({@code 101414}) overriding the standard
     * {@code 6} pool oust reward on the next predator oust (consumed on use).
     */
    String POLITICAL_FLUX_OUST_POOL = "politicalFluxOustPool";

    /**
     * Card-level integer tracking cumulative pool burned by the controller of
     * {@code First Tradition: The Masquerade} ({@code 100737}) (burns at 6 pool per {@code [LSJ 20031011]}).
     */
    String FIRST_TRADITION_PAID_POOL = "firstTraditionPaidPool";

    /**
     * Card-level integer tracking cumulative turns skipped by the controller of
     * {@code First Tradition: The Masquerade} ({@code 100737}) (burns at 3 turns per {@code [LSJ 20031011]}).
     */
    String FIRST_TRADITION_SKIPPED_TURNS = "firstTraditionSkippedTurns";

    /**
     * Minion-level evaluated boolean flag set via {@link net.vekn.vtes.effects.AttributeEffect} by
     * {@code Persona Non Grata} ({@code 101393}): host cannot gain a non-Anarch title.
     */
    String PERSONA_NON_GRATA_ACTIVE = "personaNonGrataActive";

    /**
     * Referendum-level integer penalty subtracted from each Priscus's sub-referendum ballots
     * (e.g., {@code Eat the Rich} {@code 100605}, {@code Free States Rant} {@code 100790}).
     */
    String PRISCUS_BALLOT_PENALTY = "priscusBallotPenalty";

    /**
     * Referendum-level integer bonus votes added when any Methuselah burns the Edge for votes
     * (e.g., {@code Eat the Rich} {@code 100605}, {@code Free States Rant} {@code 100790}).
     */
    String EDGE_VOTE_BONUS = "edgeVoteBonus";

    /**
     * Referendum-level boolean flag ignoring votes and ballots cast in favor by any Magaji
     * ({@code Overseer} {@code 101339}).
     */
    String IGNORE_MAGAJI_FOR_VOTES = "ignoreMagajiForVotes";

    /**
     * Action-level boolean flag forbidding action modifier cards during and after the referendum
     * ({@code Blood Siege} {@code 100210}).
     */
    String NO_ACTION_MODIFIERS = "noActionModifiers";

    /**
     * Action-level boolean flag preventing the acting minion from gaining blood during this action
     * ({@code The Eldest Command Undeath} {@code 100623}).
     */
    String CANNOT_GAIN_BLOOD_THIS_ACTION = "cannotGainBloodThisAction";

    /**
     * Player-level turn number on which this Methuselah last received a victory point
     * ({@code Lextalionis} {@code 101099} per {@code [LSJ 20020429]}).
     */
    String LAST_VP_GAINED_TURN = "lastVpGainedTurn";

    /**
     * Game-level turn number on which {@code My Kin Against the World} ({@code 101260}) was last called.
     */
    String MY_KIN_CALLED_TURN = "myKinCalledTurn";

    /**
     * Game-level CSV queue of permanent UUIDs awaiting repay-pool-cost-to-keep prompts
     * ({@code Jericho Founding} {@code 101022}, {@code Kindred Segregation} {@code 101053},
     * {@code Peace Treaty} {@code 101380}).
     */
    String REPAY_KEEP_QUEUE = "repayKeepQueue";

    /**
     * Game-level CSV queue of player UUIDs awaiting uncontrolled-vampire burn selection
     * ({@code Might of the Camarilla} {@code 101208}).
     */
    String MIGHT_OF_CAMARILLA_QUEUE = "mightOfCamarillaQueue";

    /**
     * Action-scoped boolean flag set when a vampire bearing {@code Blessing of Chaos}
     * ({@code 100182}) attempts to block, preventing the acting vampire from playing action
     * modifiers requiring {@code dem}/{@code chi}/{@code dom}/{@code pre} until end of action
     * ({@code [LSJ 20080818]}).
     */
    String BLESSING_OF_CHAOS_BLOCKED_ACTOR = MarkerLifetime.ACTION_END.key("blessingOfChaosBlockedActor");

    /**
     * Card-level CSV of chosen minion UUIDs tracked by {@code Blessing of the Name} ({@code 100185}).
     */
    String BLESSING_OF_THE_NAME_MINIONS = "blessingOfTheNameMinions";

    /**
     * Card-level CSV of chosen minion UUIDs tracked by {@code Bloodlust} ({@code 100222}).
     */
    String BLOODLUST_MINIONS = "bloodlustMinions";

    /**
     * Card-level UUID of the equipment card retrieved and equipped by {@code Bauble} ({@code 100142}).
     */
    String BAUBLE_EQUIPMENT = "baubleEquipment";

    /**
     * Card-level UUID of the minion initially equipped by {@code Bauble} ({@code 100142}).
     */
    String BAUBLE_EQUIPPED_MINION = "baubleEquippedMinion";

    /**
     * Card-level boolean flag on {@code Bauble} ({@code 100142}) set when the equipped minion
     * leaves its controller's controlled region.
     */
    String BAUBLE_LEFT_CONTROLLED = "baubleLeftControlled";

    /**
     * Card-level integer turn counter on {@code Bestow Vigor} ({@code 100155}) tracking how many
     * controller turn-ends remain before burning at the end of the controller's next turn.
     */
    String BESTOW_VIGOR_REMAINING_TURNS = "bestowVigorRemainingTurns";

    /**
     * Game-level CSV queue of player UUIDs awaiting ready-vampire selection for
     * {@code Baltimore Purge} ({@code 100128}).
     */
    String BALTIMORE_PURGE_QUEUE = "baltimorePurgeQueue";

    /**
     * Game-level CSV of vampire UUIDs queued to enter torpor simultaneously once all
     * {@code Baltimore Purge} ({@code 100128}) choices are collected ({@code [LSJ 20050111]}).
     */
    String BALTIMORE_PURGE_TORPOR_TARGETS = "baltimorePurgeTorporTargets";

    /**
     * Game-level maximum capacity allowed for {@code Baltimore Purge} ({@code 100128}) choices.
     */
    String BALTIMORE_PURGE_MAX_CAP = "baltimorePurgeMaxCap";

    /**
     * Game-level optional UUID of the controller choosing for all Methuselahs when controlling a
     * ready Lasombra during {@code Baltimore Purge} ({@code 100128}).
     */
    String BALTIMORE_PURGE_CHOOSER = "baltimorePurgeChooser";

    /**
     * Referendum-level boolean flag set by {@code Bujo} ({@code 100265}) suppressing the inherent
     * {@code +1} political action card vote ({@code [LSJ 20080219]}).
     */
    String BUJO_REFERENDUM_NO_CARD_VOTE = "bujoReferendumNoCardVote";

    /**
     * Card-level UUID of the chosen beneficiary minion on {@code Anima Gathering} ({@code 100068}).
     */
    String ANIMA_GATHERING_TARGET = "animaGatheringTarget";

    /**
     * Turn-scoped comma-separated clan names that a minion cannot block until end of turn
     * ({@code Destructive Secrets} {@code 100531}).
     */
    String CANNOT_BLOCK_CLAN_EOT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("cannotBlockClanEot");

    /**
     * Action-scoped boolean flag set by {@code Cheat the Fates [tem]/[TEM]} ({@code 100336})
     * forbidding non-Temporis blockers and forbidding the acting vampire from playing other cards
     * requiring 1 or more Disciplines during this action.
     */
    String CHEAT_THE_FATES_TEM_MODE = MarkerLifetime.ACTION_END.key("cheatTheFatesTemMode");

    /**
     * Turn-scoped boolean flag on {@link GameView} recording that {@code Dream World [PRE]}
     * ({@code 100587}) has already been played at superior this turn (including if canceled).
     */
    String DREAM_WORLD_SUPERIOR_PLAYED_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("dreamWorldSuperiorPlayedTurn");

    /**
     * Player-scoped comma-separated {@code <vampireId>:<victimClan>} records of diableries committed
     * since this Methuselah's last turn ({@code Community Justice} {@code 100387}, {@code [LSJ 20020429]}).
     */
    String RECENT_DIABLERIE_CLANS = "recentDiablerieClans";

    /**
     * Player-scoped comma-separated {@code <entityId>:<prevControllerId>} records of minions and
     * retainers burned from play since this Methuselah's last turn ({@code Compel the Spirit}
     * {@code 100388}, {@code Daemonic Possession} {@code 100486}, {@code [LSJ 20020429]}).
     */
    String RECENT_BURNED_FROM_PLAY = "recentBurnedFromPlay";

    /**
     * Player-scoped comma-separated vampire UUIDs that entered play since this Methuselah's last
     * minion phase ({@code Chameleon} {@code 100320}, excluding merges per {@code [PIB 20150728]}).
     */
    String RECENT_ENTERED_PLAY_MINIONS = "recentEnteredPlayMinions";

    /**
     * Game-level boolean flag set when a {@code Charming Lobby} ({@code 100334}) referendum passes,
     * causing the next referendum called by any vampire to pass automatically
     * ({@code [LSJ 19980107]}, {@code [PIB 20110719]}, {@code [TOM 19950921]}).
     */
    String CHARMING_LOBBY_AUTO_PASS_NEXT = "charmingLobbyAutoPassNext";

    /**
     * Turn-scoped boolean marker on a newly created vampire requiring it to hunt during this turn
     * ({@code Childe of the Revolution} {@code 102246}).
     */
    String MANDATORY_HUNT_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("mandatoryHuntThisTurn");

    /**
     * Group identifier on vampires brought into play by {@code Chain of Command} ({@code 100316})
     * marking that they must bleed and tracking group return to the bottom of the crypt.
     */
    String CHAIN_OF_COMMAND_GROUP = "chainOfCommandGroup";

    /**
     * Boolean flag on a {@code Chain of Command} ({@code 100316}) vampire recording that it has
     * attempted a bleed action since being commanded into play.
     */
    String CHAIN_OF_COMMAND_BLED = "chainOfCommandBled";

    /**
     * Combat-scoped integer hand-strike damage bonus ({@code +1} or {@code +2}) on the acting
     * vampire's round-1 initial hand strike from {@code Charge of the Buffalo [spi]/[SPI]}
     * ({@code 100330}, {@code [TOM 19960225]}).
     */
    String CHARGE_BUFFALO_HAND_BONUS = MarkerLifetime.COMBAT_END.key("chargeBuffaloHandBonus");

    /**
     * Action-scoped boolean flag set by {@code Charge of the Buffalo [spi]/[SPI]} ({@code 100330})
     * locking round-1 combat range to close and skipping {@code DETERMINE_RANGE} unless already set
     * ({@code [RTR 19970630]}, {@code [PIB 20120214]}).
     */
    String CHARGE_BUFFALO_CLOSE_RANGE = MarkerLifetime.ACTION_END.key("chargeBuffaloCloseRange");

    /**
     * Permanent game-long capacity delta (e.g., {@code -1} from {@code Dual Form [PRO]} {@code 100592},
     * floored at capacity {@code 1} per {@code [RTR 19990712]} and persisting across regions per
     * {@code [LSJ 20051103]}).
     */
    String PERMANENT_CAPACITY_DELTA = "permanentCapacityDelta";

    /**
     * Shared group UUID linking a vampire and its {@code Dual Form [PRO]} ({@code 100592}) copy/chain
     * so when any member leaves {@link net.vekn.vtes.enums.Region#READY} all other members burn
     * ({@code [LSJ 20050117]}).
     */
    String DUAL_FORM_GROUP = "dualFormGroup";

    /**
     * Turn-scoped boolean marker granting a vampire one additional minion-phase unlock from
     * {@code Dual Form [pro]} ({@code 100592}).
     */
    String DUAL_FORM_EXTRA_UNLOCK = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("dualFormExtraUnlock");

    /**
     * Card-level UUID of the ash-heap action card moved onto {@code Cold Amber's Hold} ({@code 100375}).
     */
    String COLD_AMBER_STORED_CARD = "coldAmberStoredCard";

    /**
     * Card-level printed card ID of the action card stored on {@code Cold Amber's Hold} ({@code 100375})
     * incurring {@code +1} blood cost for that Methuselah's vampires.
     */
    String COLD_AMBER_SURCHARGE_CARD_ID = "coldAmberSurchargeCardId";

    /**
     * Player-UUID marker on a minion to unlock it during that specific Methuselah's next discard
     * phase ({@code Chill of Oblivion [NEC]} {@code 100341}).
     */
    String UNLOCK_YOUR_NEXT_DISCARD_PHASE = "unlockYourNextDiscardPhase";

    /**
     * Turn-scoped boolean marker granting superior Dementation {@code [DEM]} until end of turn
     * ({@code Dive into Madness [dem]} {@code 100562}).
     */
    String DIVE_INTO_MADNESS_DEM_EOT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("diveIntoMadnessDemEot");

    /**
     * UUID of the vampire stored out of play by {@code Descent into Darkness} ({@code 100528}).
     */
    String DESCENT_OUT_OF_PLAY_HOST = "descentOutOfPlayHost";

    /**
     * Name of the prior {@link net.vekn.vtes.enums.Region} ({@code READY} or {@code TORPOR}) of a
     * vampire stored out of play by {@code Descent into Darkness} ({@code 100528}).
     */
    String DESCENT_PRIOR_REGION = "descentPriorRegion";

    /**
     * Combat-scoped {@code <vampireId>:<count>} records of aggravated damage points converted to
     * normal damage by {@code Death Pact} ({@code 100509}).
     */
    String DEATH_PACT_AGG_TO_NORMAL = MarkerLifetime.COMBAT_END.key("deathPactAggToNormal");

    /**
     * Action-scoped boolean flag marking a specific action mode as a Frenzy (e.g.,
     * {@code Deep Song [ANI]} {@code 100515} without marking {@code [ani]} bleed as Frenzy).
     */
    String ACTION_IS_FRENZY = MarkerLifetime.ACTION_END.key("actionIsFrenzy");

    /**
     * Turn-scoped boolean marker on a {@link PlayerView} prohibiting all controlled minions from
     * attempting bleed actions for the remainder of the turn ({@code Enticement} {@code 100650},
     * {@code [LSJ 20100527]}).
     */
    String PLAYER_CANNOT_BLEED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("playerCannotBleedThisTurn");

    /**
     * Boolean attribute evaluated via {@link View#booleanValue} preventing a minion from playing
     * cards from hand (or as-if-from-hand) while still allowing innate/in-play abilities
     * ({@code Fantasy World} {@code 100701}).
     */
    String CANNOT_PLAY_CARDS = "cannotPlayCards";

    /**
     * Boolean attribute evaluated via {@link View#booleanValue} preventing an in-play vampire from
     * gaining blood from any source (redirected to the blood bank; {@code Ex Nihilo} {@code 100669},
     * {@code [ANK 20221019-2]}).
     */
    String CANNOT_GAIN_BLOOD = "cannotGainBlood";

    /**
     * Action-scoped integer bonus votes granted to the acting vampire in the resulting blood hunt
     * referendum ({@code Fire on the Mountain} {@code 100735}).
     */
    String BLOOD_HUNT_ACTOR_BONUS_VOTES = "bloodHuntActorBonusVotes";

    /**
     * Integer pathos counter count on an equipment stolen from an ash heap by
     * {@code Grasp the Ghostly} ({@code 100851}); decremented during controller's unlock phase
     * and removed from the game at {@code 0} ({@code [LSJ 20060209]}).
     */
    String GRASP_THE_GHOSTLY_PATHOS = "graspTheGhostlyPathos";

    /**
     * Boolean marker on face-down Protean cards stored in {@link net.vekn.vtes.enums.Region#REMOVED}
     * on {@code Gift of Proteus} ({@code 100827}) playable as if from hand ({@code [PIB 20150428]}).
     */
    String GIFT_OF_PROTEUS_STORED = "giftOfProteusStored";

    /**
     * Turn-scoped integer stealth bonus granted by {@code Gear Up [pre]} ({@code 100813}).
     */
    String GEAR_UP_STEALTH_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("gearUpStealthTurn");

    /**
     * Integer strength bonus on a minion lasting until the controller's next unlock phase
     * ({@code Gear Up [vic]} {@code 100813}).
     */
    String GEAR_UP_STRENGTH_UNTIL_UNLOCK =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("gearUpStrengthUntilUnlock");

    /**
     * Action-scoped boolean flag marking that {@code Force of Will} ({@code 100759}) resolution
     * damage has already been applied (supporting {@code [LSJ 20010715]} ordering during
     * {@code POST_ACTION}).
     */
    String FORCE_OF_WILL_DAMAGE_APPLIED = "forceOfWillDamageApplied";

    /**
     * Action-scoped boolean flag marking an {@code Ensconced} ({@code 100648}) failed action that
     * entered non-block combat while keeping the action alive ({@code [LSJ 20070217]},
     * {@code [LSJ 20070214-2]}).
     */
    String ENSCONCED_FAILED_COMBAT = "ensconcedFailedCombat";

    /**
     * Action-scoped boolean flag marking an action ended before combat by a blocked-action effect
     * (e.g., {@code Mirror Walk [THA]}, {@code Red Herring}), distinguishing it from true
     * pre-resolution cancellation ({@code [ANK 20220331]}).
     */
    String ENDED_BEFORE_COMBAT = "endedBeforeCombat";

    /**
     * Lowercase discipline key chosen when playing {@code Field Training} ({@code 100725}).
     */
    String FIELD_TRAINING_DISCIPLINE = "fieldTrainingDiscipline";

    /**
     * UUID of the unique vampire brought back from an ash heap by {@code The Eternal Mask [SER]}
     * ({@code 100665}); cleared permanently if that vampire ever leaves play ({@code [LSJ 20040726]}).
     */
    String ETERNAL_MASK_TARGET_VAMPIRE = "eternalMaskTargetVampire";

    /**
     * UUID of the uncontrolled Gangrel tracked by {@code Gather} ({@code 100812}).
     */
    String GATHER_TARGET_VAMPIRE = "gatherTargetVampire";

    /**
     * UUID of the in-play location guarded by {@code Guard Duty} ({@code 100864}).
     */
    String GUARD_DUTY_LOCATION = "guardDutyLocation";

    /**
     * UUID of the ready minion chosen to intercept combat for {@code The Framing} ({@code 100786}).
     */
    String FRAMING_CHOSEN_MINION = "framingChosenMinion";

    /**
     * Action-scoped integer count of {@code [pro]} cards declared when playing
     * {@code Gift of Proteus} ({@code 100827}, {@code [PIB 20150428]}).
     */
    String GIFT_OF_PROTEUS_DECLARED_COUNT = "giftOfProteusDeclaredCount";

    /**
     * Global turn-scoped boolean flag on {@link GameView} recording that {@code Hive Mind}
     * ({@code 100931}) has already been played at inferior {@code [san]} this turn.
     */
    String HIVE_MIND_INF_PLAYED_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("hiveMindInfPlayedThisTurn");

    /**
     * Persistent per-entity boolean flag marking that a {@code Hatchling} ({@code 100892})
     * fledgling has already used its once-per-game Flight unlock ability.
     */
    String HATCHLING_FLIGHT_USED = "hatchlingFlightUsed";

    /**
     * Creator vampire UUID stored on a fledgling created by {@code Legion} ({@code 101092});
     * while the creator is not ready or is contested, the fledgling cannot act, block, or play cards.
     */
    String LEGION_CREATOR_ID = "legionCreatorId";

    /**
     * Boolean flag marking an in-play minion card animated as a wraith ally by
     * {@code Khazar's Diary (Endless Night)} ({@code 101046}, {@code [PIB 20130128-2]}).
     */
    String KHAZAR_WRAITH_ALLY = "khazarWraithAlly";

    /**
     * Boolean flag on an ally/Imbued allowing it to play cards requiring Potence {@code [pot]}
     * as a vampire until its controller's next unlock phase ({@code Leech} {@code 101083}).
     */
    String LEECH_POTENCE_UNTIL_UNLOCK =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("leechPotenceUntilUnlock");

    /**
     * Acting vampire UUID tracked on an in-play {@code Lifeless Tongues} ({@code 101105}) card
     * so its hand-peek ability follows that vampire's controller.
     */
    String LIFELESS_TONGUES_ACTOR_ID = "lifelessTonguesActorId";

    /**
     * Comma-separated candidate entity UUIDs stored on an action for multi-copy vampire merge
     * selection ({@code Epiphany} {@code 100655}, {@code Legacy} {@code 101085}).
     */
    String MERGE_CANDIDATES = "mergeCandidates";

    /**
     * Turn-scoped boolean marker on a minion indicating it has entered combat at least once during
     * the current turn (used by {@code Lunatic Eruption} {@code 101132} per {@code [LSJ 20090226]}).
     */
    String ENTERED_COMBAT_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("enteredCombatThisTurn");

    /**
     * Controller-unlock-scoped boolean marker granting aggravated hand strikes until the vampire's
     * controller's next unlock phase ({@code Mantle of the Bestial Majesty} {@code 101161}).
     */
    String MANTLE_BESTIAL_AGG_UNTIL_UNLOCK =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("mantleBestialAggUntilUnlock");

    /**
     * Controller-unlock-scoped integer strength bonus granted until the vampire's controller's next
     * unlock phase ({@code Mantle of the Bestial Majesty [PRO]} {@code 101161}).
     */
    String MANTLE_BESTIAL_STR_UNTIL_UNLOCK =
            MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("mantleBestialStrUntilUnlock");

    /**
     * Permanent additive strength bonus on a minion (surviving base-strength resets such as
     * {@code Erosion} {@code 100658}; used by {@code Masai Blood Milk} {@code 101176}).
     */
    String PERMANENT_STRENGTH_BONUS = "permanentStrengthBonus";

    /**
     * Turn number recorded when {@code Masai Blood Milk} ({@code 101176}) entered play so it burns
     * during the discard phase of the controller's next turn.
     */
    String MASAI_MILK_PLAYED_TURN = "masaiMilkPlayedTurn";

    /**
     * Turn-scoped boolean marker on a minion indicating it has completed at least one successful
     * action this turn (used by {@code Mustajib} {@code 101258}).
     */
    String PERFORMED_SUCCESSFUL_ACTION_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("performedSuccessfulActionThisTurn");

    /**
     * Persistent boolean flag forbidding a minion from performing any non-hunt action (used by
     * {@code Nosferatu Bestial} {@code 101297}).
     */
    String CANNOT_PERFORM_NON_HUNT_ACTIONS = "cannotPerformNonHuntActions";

    /**
     * Action-scoped maximum pool that may be burned by a bleed action after all bleed bonuses are
     * applied (excess pool is ignored without mutating {@link #BLEED_AMOUNT}; used by
     * {@code Night Moves} {@code 101283}).
     */
    String MAX_BLEED_POOL_BURN = "maxBleedPoolBurn";

    /**
     * Boolean marker on a {@link GameActionView} indicating {@code Minor Curse [MAL]}
     * ({@code 101220}) forced a {@link net.vekn.vtes.enums.Phase#DISCARD}-delayed replacement.
     */
    String MINOR_CURSE_DISCARD_DELAY = "minorCurseDiscardDelay";

    /**
     * Target vampire UUID stored on a combat initiated by {@code Monomancy} ({@code 101241}).
     */
    String MONOMANCY_TARGET_ID = "monomancyTargetId";

    /**
     * Source {@code Monomancy} ({@code 101241}) card UUID carried into combat so the target
     * vampire may optionally end round-1 combat before range and attach it.
     */
    String MONOMANCY_SOURCE_CARD_ID = "monomancySourceCardId";

    /**
     * Acting vampire UUID stored on an in-play {@code Nightmare Curse} ({@code 101284}) so it
     * burns when that vampire leaves the ready region.
     */
    String NIGHTMARE_CURSE_ACTOR_ID = "nightmareCurseActorId";

    /**
     * Source Blood Brother UUID stored on an in-play {@code Oppugnant Night} ({@code 101327}) so
     * circle matching continues even if the acting Blood Brother leaves play.
     */
    String OPPUGNANT_NIGHT_SOURCE_VAMP_ID = "oppugnantNightSourceVampId";

    /**
     * Combat-round number stored on a vampire granting {@code [FLIGHT]} for the remainder
     * of that combat round via {@code Patagia: Flaps Allowing Limited Flight} ({@code 101357}).
     */
    String PATAGIA_FLIGHT_ROUND = MarkerLifetime.COMBAT_END.key("patagiaFlightRound");

    /**
     * Turn-scoped integer stealth bonus on a {@link PlayerView} for vampires controlled by that
     * player (used by {@code Psychic Veil [obf]} {@code 101510}).
     */
    String PLAYER_VAMPIRES_STEALTH_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("playerVampiresStealthThisTurn");

    /**
     * Turn-scoped integer stealth bonus on a {@link PlayerView} for all minions controlled by that
     * player (used by {@code Psychic Veil [OBF]} {@code 101510}).
     */
    String PLAYER_MINIONS_STEALTH_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("playerMinionsStealthThisTurn");

    /**
     * Turn-scoped boolean marker on a {@link PlayerView} allowing them to look at all Methuselahs'
     * hands for the remainder of the turn (used by {@code Pulse of the Canaille [aus]} {@code 101517}).
     */
    String PEEK_ALL_HANDS_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("peekAllHandsThisTurn");

    /**
     * Comma-separated UUIDs of minions who have successfully bled for {@code >= 3} pool since this
     * {@link PlayerView}'s last turn ended (cleared at the end of this player's turn; used by
     * {@code Public Enemy} {@code 101512} per {@code [LSJ 20020429]}).
     */
    String BLED_FOR_3_SINCE_LAST_TURN = "bledFor3SinceLastTurn";

    /**
     * Original acting vampire UUID recorded on an in-play {@code Political Struggle} ({@code 101418}).
     */
    String POLITICAL_STRUGGLE_ACTOR_ID = "politicalStruggleActorId";

    /**
     * Permanent cumulative vote bonus granted to a vampire (e.g., {@code Political Struggle} {@code 101418}).
     */
    String PERMANENT_VOTE_BONUS = "permanentVoteBonus";

    /**
     * Persistent effect-level override ({@code INFERIOR} / {@code SUPERIOR}) stored on a
     * {@code Persistent Echo} ({@code 101392}) play-as-if-from-hand action.
     */
    String PERSISTENT_ECHO_PLAY_LEVEL = "persistentEchoPlayLevel";

    /**
     * Boolean override on a minion indicating Red List status was explicitly removed (e.g.,
     * {@code Priority Shift} {@code 101488}), overriding passive Red List attribute effects.
     */
    String RED_LIST_REMOVED_OVERRIDE = "redListRemovedOverride";

    /**
     * Boolean marker on an Imbued card converted into a Zombie Ally in play (e.g.,
     * {@code Pressing Flesh} {@code 101481} per {@code [LSJ 20100211]}).
     */
    String IMBUED_CONVERTED_TO_ALLY = "imbuedConvertedToAlly";

    /**
     * Per-combat boolean marker prefix recording that {@code Potio Martyrium} ({@code 101425}) has
     * already fired its 3 aggravated damage burst for a combatant.
     */
    String POTIO_MARTYRIUM_TRIGGERED = "potioMartyriumTriggered";

    /**
     * Boolean marker on a {@link GameActionView} indicating the played card was played via
     * {@code Persistent Echo} ({@code 101392}) and must ignore all replacement / delayed-replacement
     * rules ({@code [LSJ 20081126]}).
     */
    String PERSISTENT_ECHO_NO_REPLACEMENT = "persistentEchoNoReplacement";

    /**
     * Boolean marker on a {@link GameActionView} indicating {@code Phantasmagoria [PRE]} ({@code 102358})
     * pre-block burn has already been applied on the current block.
     */
    String PHANTASMAGORIA_PRE_BLOCK_BURNED = MarkerLifetime.ACTION_END.key("phantasmagoriaPreBlockBurned");

    /**
     * Boolean marker on a ready Toreador indicating {@code The Portrait} ({@code 101422}) revealed
     * a crypt card of capacity 7–10 and unlocked it to immediately perform its mandatory bleed at
     * {@code +1} bleed and {@code +1} stealth.
     */
    String PORTRAIT_BLEED_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("portraitBleedPending");

    /**
     * Comma-separated UUIDs of vampires who burned one of this {@link PlayerView}'s non-Red List
     * vampires since this player's last turn ended (cleared at end of this player's turn; used by
     * {@code Rubicon} {@code 101657} per {@code [LSJ 20020429]}).
     */
    String BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN = "burnedNonRedListVampSinceLastTurn";

    /**
     * Comma-separated UUIDs of Methuselahs who burned corruption counters during the current
     * {@link ActionView} (used by {@code Rise of the Fallen} {@code 101638}).
     */
    String CORRUPTION_BURNED_THIS_ACTION_PLAYERS = MarkerLifetime.ACTION_END.key("corruptionBurnedThisActionPlayers");

    /**
     * Comma-separated UUIDs of vampires protected from this card/action by {@code Resilient Mind}
     * ({@code 101609}, including {@code Form of Corruption} {@code 100770} per {@code [LSJ 20031223]}).
     */
    String RESILIENT_MIND_PROTECTED = "resilientMindProtected";

    /**
     * Stored master clan name on an in-play {@code Raw Recruit} ({@code 101554}) recording the
     * clan to which the acting slave Gargoyle was enslaved.
     */
    String RAW_RECRUIT_MASTER_CLAN = "rawRecruitMasterClan";

    /**
     * Stored sect name on an in-play {@code Raw Recruit} ({@code 101554}) recording the acting
     * slave Gargoyle's sect for the transformed Gargoyle.
     */
    String RAW_RECRUIT_SECT = "rawRecruitSect";

    /**
     * Prey {@link PlayerView} UUID recorded on an attached {@code The Return to Innocence}
     * ({@code 101620}) so it burns if that prey is ousted.
     */
    String RETURN_TO_INNOCENCE_PREY_ID = "returnToInnocencePreyId";

    /**
     * Boolean attribute forbidding a minion from performing directed actions (e.g. {@code Shadowed Eyes} {@code 101747}).
     */
    String CANNOT_PERFORM_DIRECTED_ACTIONS = "cannotPerformDirectedActions";

    /**
     * Boolean attribute forbidding a minion from using any ranged strikes (e.g. {@code Shadowed Eyes} {@code 101747}).
     */
    String CANNOT_USE_RANGED_STRIKES = "cannotUseRangedStrikes";

    /**
     * Boolean attribute forbidding a minion from playing Action cards from hand or as if from hand
     * (e.g. {@code Total Insanity [DEM]} {@code 101997}, {@code Set's Curse} {@code 101731}).
     */
    String CANNOT_PLAY_ACTION_CARDS = "cannotPlayActionCards";

    /**
     * Boolean attribute marking an in-play {@code Set's Curse} ({@code 101731}) functioning as a
     * 3-life, 2-strength, 0-bleed animal ally (cost 0 in play per {@code [LSJ 20080804]}).
     */
    String SETS_CURSE_ALLY = "setsCurseAlly";

    /**
     * Boolean attribute marking a crypt vampire brought into play via {@code Spell of Life}
     * ({@code 101845}) as a unique Mummy ally (2 strength, 1 bleed, life = capacity, enter-combat).
     */
    String SPELL_OF_LIFE_MUMMY_ALLY = "spellOfLifeMummyAlly";

    /**
     * Integer count of shattered counters on a {@link PlayerView} placed by {@code Shatter the Gate}
     * ({@code 101757}); burns 3 pool per counter during the player's unlock phase (survives caster oust).
     */
    String SHATTERED_COUNTERS = "shatteredCounters";

    /**
     * Boolean marker on a minion indicating it performed a successful bleed this turn (cleared at
     * end of discard phase; used by {@code Song of Pan} {@code 101826}).
     */
    String SUCCESSFULLY_BLED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("successfullyBledThisTurn");

    /**
     * Comma-separated UUIDs of vampires that successfully gained blood from hunting since this
     * {@link PlayerView}'s last turn ended (cleared on {@code nextTurn()}; used by
     * {@code Songs of the Distant Vitae} {@code 101828} per {@code [LSJ 20050720-2]} / {@code [LSJ 20020429]}).
     */
    String RECENT_SUCCESSFUL_HUNT_VAMPIRES = "recentSuccessfulHuntVampires";

    /**
     * Boolean marker on an {@link ActionView} marking the action unblockable (e.g. {@code Sunrise Service} {@code 101903}).
     */
    String ACTION_UNBLOCKABLE = "actionUnblockable";

    /**
     * Boolean marker on an {@link ActionView} / {@link ReferendumView} granting each ready Anarch
     * {@code +1} vote in the Blood Hunt referendum caused by {@code Stealing Years} ({@code 101866}).
     */
    String STEALING_YEARS_ANARCH_BONUS_VOTE = "stealingYearsAnarchBonusVote";

    /**
     * Contested card entity UUID stored on an in-play {@code Thanks for the Donation} ({@code 101964})
     * so the controller's prey pays its contest cost ({@code [RTR 20010711]}).
     */
    String THANKS_FOR_DONATION_TARGET = "thanksForDonationTarget";

    /**
     * Original controller {@link PlayerView} UUID stored on a minion temporarily stolen by
     * {@code Spirit Marionette [OBE]} ({@code 101848}) until the end of the next action.
     */
    String SPIRIT_MARIONETTE_RETURN_TO = "spiritMarionetteReturnTo";

    /**
     * Temporary controller {@link PlayerView} UUID stored on a minion stolen by
     * {@code Spirit Marionette [OBE]} ({@code 101848}).
     */
    String SPIRIT_MARIONETTE_STEALER = "spiritMarionetteStealer";

    /**
     * Boolean marker on a minion stolen by {@code Spirit Marionette [OBE]} ({@code 101848}) requiring
     * it to bleed the temporary controller's prey as its next action (unless it must hunt).
     */
    String SPIRIT_MARIONETTE_MANDATORY_BLEED = "spiritMarionetteMandatoryBleed";

    /**
     * Target {@link PlayerView} UUID whose hand is privately revealed to this peeking {@link PlayerView}
     * until end of turn (e.g. {@code SchreckNET} {@code 101690}, {@code Shattering [chi]} {@code 101759}).
     */
    String PEEKED_HAND_PLAYER_ID = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("peekedHandPlayerId");

    /**
     * Comma-separated top-of-library card UUIDs privately revealed to this peeking {@link PlayerView}
     * until end of turn (e.g. {@code Thin-Blooded Seer} {@code 101971}).
     */
    String PEEKED_TOP_LIBRARY_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("peekedTopLibraryCards");

    /**
     * Boolean marker on an {@link ActionView} indicating combat on the current block is canceled and
     * the acting anarch is unlocked ({@code Sowing Dissension} {@code 101838}).
     */
    String SOWING_DISSENSION_CANCEL_COMBAT = MarkerLifetime.ACTION_END.key("sowingDissensionCancelCombat");

    /**
     * Block-attempt number recorded on an {@link ActionView} for which {@code Truth of Blood}
     * ({@code 102045}) already discarded 2 random cards before {@code ACTION_BLOCKED}.
     */
    String TRUTH_OF_BLOOD_DISCARDED_ATTEMPT = MarkerLifetime.ACTION_END.key("truthOfBloodDiscardedAttempt");

    /**
     * Boolean marker on an {@link ActionView} indicating {@code Sunrise Service} ({@code 101903})
     * burn-to-make-unblockable has already been offered for this action declaration.
     */
    String SUNRISE_SERVICE_PROMPTED = MarkerLifetime.ACTION_END.key("sunriseServicePrompted");

    /**
     * Evaluated boolean attribute forbidding a minion from using equipment (strikes, maneuvers,
     * presses, prevention, attribute effects, and equipment actions) while allowing already-equipped
     * equipment to remain attached unburned (e.g., {@code The Wildebeest} {@code 102181}).
     */
    String CANNOT_USE_EQUIPMENT = "cannotUseEquipment";

    /**
     * Evaluated boolean attribute forbidding a minion from having retainers (e.g.,
     * {@code The Wildebeest} {@code 102181}).
     */
    String CANNOT_HAVE_RETAINERS = "cannotHaveRetainers";

    /**
     * Prompt-scoped boolean flag on a peeking {@link PlayerView} granting temporary private
     * visibility of all non-ousted Methuselahs' hands during a resolution follow-up prompt
     * (e.g., {@code Vaticination} {@code 102093}, cleared before replacement draw per
     * {@code [PIB 20121031]} without clobbering {@link #PEEK_ALL_HANDS_THIS_TURN}).
     */
    String PEEK_ALL_HANDS_PROMPT = "peekAllHandsPrompt";

    /**
     * Comma-separated clan names on a Blood Hunt {@link ReferendumView} restricting which
     * vampires may cast votes or ballots in favor of that Blood Hunt (e.g.,
     * {@code Warding the Beast [VAL]} {@code 102146}: {@code "Baali,Tremere,Tremere antitribu"}).
     */
    String BLOOD_HUNT_FOR_VOTES_ALLOWED_CLANS = "bloodHuntForVotesAllowedClans";

    /**
     * Transient UUID of an attached {@code Will of the Council} ({@code 102182}) card burned when
     * a Primogen plays a card requiring a Prince as if they were a Prince.
     */
    String WILL_OF_THE_COUNCIL_PRINCE_OVERRIDE = "willOfTheCouncilPrinceOverride";

    /**
     * Transient boolean marker on an in-play {@code Unleash Hell's Fury} ({@code 102076}) while it
     * is acting as a virtual 9-capacity 0-blood infernal vampire blocker during a block attempt.
     */
    String UNLEASH_HELLS_FURY_BLOCKER = MarkerLifetime.ACTION_END.key("unleashHellsFuryBlocker");

    /**
     * Counter on a {@link PlayerView} tracking how many {@code Web of Knives Recruit} ({@code 102165})
     * cards have burned a training counter during the current unlock phase (max 2 per unlock phase).
     */
    String WEB_OF_KNIVES_BURNED_THIS_UNLOCK = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER
            .key("webOfKnivesBurnedThisUnlock");

    /**
     * UUID of the acting vampire who placed {@code Unburdening the Bestial Soul [OBE]}
     * ({@code 102056}) on an attached minion (used during the host's unlock-phase upkeep).
     */
    String UNBURDENING_CASTER_ID = "unburdeningCasterId";

    /**
     * Turn-scoped boolean flag on a vampire marking that it attempted a hunt action during the
     * current turn's minion phase (for {@code Thirst} {@code 101974} per {@code [LSJ 20050727]}).
     */
    String HUNTED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("huntedThisTurn");

    /**
     * Permanent boolean flag on a {@link PlayerView} marking that the Methuselah burned a capacity
     * 6+ vampire to {@code Recalled to the Founder} ({@code 101566}) and ignores its effect for
     * the rest of the game.
     */
    String RECALLED_TO_FOUNDER_IMMUNE = "recalledToFounderImmune";

    /**
     * Comma-separated queue of remaining entity UUIDs for sequential Event follow-up prompts
     * (e.g., {@code Nightmares upon Nightmares} {@code 101285}, {@code Waiting Game} {@code 102136}).
     */
    String EVENT_FOLLOWUP_QUEUE = "eventFollowupQueue";

    /**
     * Boolean flag on a {@link CombatView} recording that {@code FBI Special Affairs Division}
     * ({@code 100709}) triggered because a defending ally was burned in combat with an acting vampire.
     */
    String FBI_SAD_TRIGGERED = "fbiSadTriggered";

    /**
     * Source card UUID of {@code FBI Special Affairs Division} ({@code 100709}) stored on a
     * {@link CombatView} for post-combat environmental damage attribution.
     */
    String FBI_SAD_SOURCE_ID = "fbiSadSourceId";

    /**
     * Boolean flag on a minion marking that it successfully performed an equip action while
     * {@code NRA PAC} ({@code 101305}) was in play and unlocks at the end of the turn
     * ({@code [LSJ 20080619]}).
     */
    String NRA_PAC_UNLOCK_EOT = "nraPacUnlockEot";

    /**
     * Turn-scoped boolean flag on {@link GameView} recording that the first combat between an
     * acting vampire and a blocking vampire has already occurred this turn ({@code NSA Trio}
     * {@code 101306}, {@code [LSJ 20050215]}).
     */
    String NSA_TRIO_FIRST_COMBAT_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("nsaTrioFirstCombatUsed");

    /**
     * Boolean flag on a {@link CombatView} marking it as the first combat between an acting
     * vampire and a blocking vampire this turn (for {@code NSA Trio} {@code 101306}).
     */
    String FIRST_BLOCK_VAMPIRE_COMBAT_THIS_TURN = "firstBlockVampireCombatThisTurn";

    /**
     * Boolean flag on a face-up library card put in play as a nameless, textless 2-life /
     * 2-strength / 1-bleed ghoul ally by {@code Absimiliard's Army} ({@code 100011}).
     */
    String ABSIMILIARD_GHOUL = "absimiliardGhoul";

    /**
     * Turn-scoped boolean flag on an imbued who performed a successful action while
     * {@code Edge Explosion} ({@code 100612}) was in play, allowing them to gain 1 conviction
     * from their ash heap once this turn.
     */
    String EDGE_EXPLOSION_CONVICTION_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL
            .key("edgeExplosionConvictionReady");

    /**
     * Boolean flag on an {@link ActionView} indicating that a successful Imbued Power-play
     * action must unlock the acting imbued at the end of the action.
     */
    String UNLOCK_IMBUED_AT_END_OF_ACTION = "unlockImbuedAtEndOfAction";

    /**
     * Integer count of surge counters on an imbued placed by {@code Surge} ({@code 101908});
     * burn any number to prevent non-aggravated damage, and all burn at end of action.
     */
    String SURGE_COUNTERS = "surgeCounters";

    /**
     * Action-scoped integer strength bonus granted to a mortal combatant by {@code Donate}
     * ({@code 100575}); cleared at the end of the action.
     */
    String DONATE_STRENGTH_BONUS = "donateStrengthBonus";
}
