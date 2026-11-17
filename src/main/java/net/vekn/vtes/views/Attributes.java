package net.vekn.vtes.views;

public interface Attributes {
    // Base
    String OWNER = "owner";
    String CONTROLLER = "controller";
    String REGION = "region";
    String CARD_ID = "cardId";

    // Card
    String INDEX = "index";

    // Permanent
    String ATTACHED_TO = "attachedTo";

    // Player
    String PLAYER_NAME = "name";
    String PLAYER_EXTERNAL_ID = "playerExternalId";
    String POOL = "pool";
    String HAND_SIZE = "handSize";
    String PREY = "prey";
    String PREDATOR = "predator";
    String VICTORY_POINTS = "victoryPoints";

    // Game
    String ROUND = "ROUND";
    String ACTIVE_PLAYER = "activePlayer";
    String PHASE = "phase";
    String GAME_WINDOW = "gameWindow";
    String GAME_ACTION = "gameAction";
    String PRIORITY_PLAYER = "priorityPlayer";
    String PREVIOUS_GAME_WINDOW = "previousGameWindow";

    // GameAction
    String PARENT = "parent";
    String ACTING_MINION = "actingMinion";
    String TARGET = "target";
    String TARGET_PLAYER = "targetPlayer";
    String TARGET_MINION = "targetMinion";
    String GAME_ACTION_ID = "gameActionId";
    String ACTION_STATE = "actionState";
    String CURRENT_ARGUMENT_INDEX = "currentArgumentIndex";
    String STEALTH = "stealth";
    String INTERCEPT = "intercept";
    String BLEED_AMOUNT = "bleedAmount";
    String DAMAGE = "damage";
    String BLOOD_COST = "bloodCost";
    String POOL_COST = "poolCost";

    // Minion
    String BLOOD = "blood";
    String CAPACITY = "capacity";
    String LOCKED = "locked";
    String MASTER_ACTIONS = "masterActions";
    String CLAN = "clan";
    String SECT = "sect";
    String TITLE = "title";
    String CONTESTED = "contested";
}
