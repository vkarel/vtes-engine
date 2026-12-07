package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import net.vekn.vtes.Game;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.currentActionByOtherPlayer;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasCardsInLibrary;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNoArchetype;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isCrypt;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

/**
 * Factory and registry of standard game actions defined by the VTES rules
 * engine.
 */
public final class StandardGameActions {
    /**
     * Standard game action identifier for drawing a card from the library.
     */
    public static final String DRAW_CARD = "standard_draw_card";

    /**
     * Standard game action identifier for discarding a card from hand to the ash
     * heap.
     */
    public static final String DISCARD_CARD = "standard_discard_card";

    /**
     * Game action identifier for concurrent secret number selection on
     * {@code Game of Malkav}.
     */
    public static final String GAME_OF_MALKAV_CHOOSE = "100800:choose";

    /**
     * Standard game action identifier for the internal {@code PAY_COST} window
     * holder.
     */
    public static final String PAY_COST = CardCostCalculator.PAY_COST_ACTION_ID;

    /**
     * Standard game action identifier for paying remaining card/action cost from
     * default sources.
     */
    public static final String PAY_REMAINING_COST = CardCostCalculator.PAY_REMAINING_COST_ACTION_ID;

    /**
     * Standard game action identifier for transferring pool to a vampire in the
     * uncontrolled region.
     */
    public static final String INFLUENCE_TO = "standard_influence_to";

    /**
     * Standard game action identifier for transferring blood from a vampire in the
     * uncontrolled region to pool.
     */
    public static final String INFLUENCE_FROM = "standard_influence_from";

    /**
     * Standard game action identifier for moving an uncontrolled vampire to the
     * ready region
     * once its blood counters meet or exceed its capacity.
     */
    public static final String INFLUENCE_OUT = "standard_influence_out";

    /**
     * Standard game action identifier for drawing one card from the crypt into the
     * uncontrolled region during the influence phase at a cost of 4 transfers and 1
     * pool.
     */
    public static final String INFLUENCE_DRAW_CRYPT = "standard_influence_draw_crypt";

    /**
     * Standard game action identifier for a ready Sabbat vampire burning 1 blood
     * during the influence phase to choose a Path of Enlightenment.
     */
    public static final String INFLUENCE_CHOOSE_PATH = "standard_influence_choose_path";

    /**
     * Standard game action identifier for bleeding a Methuselah with a ready crypt
     * minion.
     */
    public static final String BLEED = "standard_bleed";

    /**
     * Standard game action identifier for hunting to gain 1 blood with a ready
     * vampire.
     */
    public static final String HUNT = "standard_hunt";

    /**
     * Standard game action identifier for an untitled non-Anarch vampire to go
     * Anarch (+1 stealth, undirected, base cost 2 blood).
     */
    public static final String GO_ANARCH = "standard_go_anarch";

    /**
     * Standard game action identifier for rescuing a vampire from torpor.
     */
    public static final String RESCUE = "standard_rescue";

    /**
     * Default blood cost for rescuing a vampire from torpor.
     */
    public static final int DEFAULT_RESCUE_BLOOD_COST = 2;

    /**
     * Standard game action identifier for a vampire in torpor rescuing itself.
     */
    public static final String RESCUE_SELF = "standard_rescue_self";

    /**
     * Internal game action identifier for choosing how rescue blood cost is split
     * between
     * the acting vampire and the rescued vampire.
     */
    public static final String RESCUE_PAY_SPLIT = "standard_rescue_pay_split";

    /**
     * Internal game action identifier for choosing whether to commit diablerie
     * after blocking
     * a self-rescue action from torpor.
     */
    public static final String SELF_RESCUE_BLOCKED_DIABLERIE = "standard_self_rescue_blocked_diablerie";

    /**
     * Referendum definition identifier for a Blood Hunt referendum triggered by
     * diablerie.
     */
    public static final String BLOOD_HUNT_REFERENDUM = "standard_blood_hunt";

    /**
     * Option value representing committing diablerie on a blocked self-rescue.
     */
    public static final String CHOICE_DIABLERIE = "DIABLERIE";

    /**
     * Option value representing declining diablerie on a blocked self-rescue.
     */
    public static final String CHOICE_DECLINE = "DECLINE";

    /**
     * Standard game action identifier for committing diablerie on a vampire in
     * torpor.
     */
    public static final String DIABLERIE = "standard_diablerie";

    /**
     * Internal game action identifier for optionally searching the acting player's
     * library
     * for a Master: Discipline card when diablerizing an older vampire.
     */
    public static final String DIABLERIE_SEARCH_DISCIPLINE = "standard_diablerie_search_discipline";

    /**
     * Standard game action identifier for paying blood during the unlock phase to
     * continue contesting a title.
     */
    public static final String PAY_TITLE_CONTEST = "standard_pay_title_contest";

    /**
     * Standard game action identifier for yielding a contested title during the
     * unlock phase.
     */
    public static final String YIELD_TITLE_CONTEST = "standard_yield_title_contest";

    /**
     * Standard game action identifier for paying 1 pool during the unlock phase to
     * continue contesting a unique permanent.
     */
    public static final String PAY_PERMANENT_CONTEST = "standard_pay_permanent_contest";

    /**
     * Standard game action identifier for yielding a contested unique permanent
     * during the unlock phase (moving it to its owner's ash heap).
     */
    public static final String YIELD_PERMANENT_CONTEST = "standard_yield_permanent_contest";

    /**
     * Standard game action identifier for gaining 1 pool during the unlock phase
     * while controlling
     * The Edge (once per unlock phase, without burning The Edge).
     */
    public static final String EDGE_UNLOCK_POOL = "standard_edge_unlock_pool";

    /**
     * Standard game action identifier for burning 1 pool during the active player's
     * unlock phase to unlock a locked Infernal minion.
     */
    public static final String INFERNAL_UNLOCK = "standard_infernal_unlock";

    /**
     * Standard game action identifier for discarding and replacing a Burn Option
     * card from hand during any Methuselah's unlock phase when controlling no
     * eligible minion (once per unlock phase per Methuselah).
     */
    public static final String BURN_OPTION_DISCARD = "standard_burn_option_discard";

    /**
     * Standard game action identifier provided by a ready Red List minion allowing
     * the active Methuselah to spend 1 master phase action to mark it for the turn.
     */
    public static final String RED_LIST_MARK = "standard_red_list_mark";

    /**
     * Standard game action identifier provided by a marked Red List minion allowing
     * a ready unlocked vampire controlled by the marking Methuselah to enter combat
     * with it as a {@code +1} stealth directed action costing 1 blood (once per
     * vampire per turn).
     */
    public static final String RED_LIST_ENTER_COMBAT = "standard_red_list_enter_combat";

    /**
     * Standard game action identifier allowing a ready unlocked {@code Slave} minion
     * to lock during {@link ActionState#ACTION_BLOCKED} when a member of its master
     * clan is blocked, unlocking the acting vampire and entering combat with the
     * blocker instead.
     */
    public static final String SLAVE_INTERCEPT_COMBAT = "standard_slave_intercept_combat";

    /**
     * Internal follow-up action identifier opened when a vampire burns a Red List
     * minion in combat or diablerie, allowing its controller to search library,
     * ash heap, or hand for a Master {@code Trophy} card to attach to that vampire.
     */
    public static final String RED_LIST_SEARCH_TROPHY = "standard_red_list_search_trophy";

    /**
     * Standard influence-phase game action identifier for merging a base and an
     * {@code Advanced} version of the same vampire at a cost of 4 transfers and 1 pool.
     */
    public static final String MERGE_VAMPIRE = "standard_merge_vampire";

    /**
     * Standard game action identifier for ending the active player's current turn
     * phase
     * once no mandatory game actions remain unresolved.
     */
    public static final String END_PHASE = "standard_end_phase";

    /**
     * Standard game action identifier for passing cancel-window priority to the
     * next
     * Methuselah in cancel order (or closing the cancel window if all eligible
     * players
     * have passed).
     */
    public static final String PASS_CANCEL_PRIORITY = "standard_pass_cancel_priority";

    /**
     * Standard game action identifier for casting votes during an active
     * referendum's
     * {@link ReferendumState#POLLING} step (from a player, a controlled minion, or
     * burning The Edge).
     */
    public static final String CAST_VOTES = "standard_cast_votes";

    /**
     * Standard game action identifier for casting a Priscus sub-referendum ballot
     * during an
     * active referendum's {@link ReferendumState#POLLING} step.
     */
    public static final String CAST_BALLOT = "standard_cast_ballot";

    /** Card ID for {@code Bravo} archetype master card. */
    public static final String ARCHETYPE_BRAVO = "100247";
    /** Card ID for {@code Capitalist} archetype master card. */
    public static final String ARCHETYPE_CAPITALIST = "100292";
    /** Card ID for {@code Cavalier} archetype master card. */
    public static final String ARCHETYPE_CAVALIER = "100310";
    /** Card ID for {@code Conniver} archetype master card. */
    public static final String ARCHETYPE_CONNIVER = "100407";
    /** Card ID for {@code Creep Show} archetype master card. */
    public static final String ARCHETYPE_CREEP_SHOW = "100442";
    /** Card ID for {@code Curmudgeon} archetype master card. */
    public static final String ARCHETYPE_CURMUDGEON = "100482";
    /** Card ID for {@code Dabbler} archetype master card. */
    public static final String ARCHETYPE_DABBLER = "100485";
    /** Card ID for {@code Guru} archetype master card. */
    public static final String ARCHETYPE_GURU = "100872";
    /** Card ID for {@code Loner} archetype master card. */
    public static final String ARCHETYPE_LONER = "101121";
    /** Card ID for {@code Monster} archetype master card. */
    public static final String ARCHETYPE_MONSTER = "101242";
    /** Card ID for {@code Perfectionist} archetype master card. */
    public static final String ARCHETYPE_PERFECTIONIST = "101388";
    /** Card ID for {@code Rebel} archetype master card. */
    public static final String ARCHETYPE_REBEL = "101564";
    /** Card ID for {@code Sociopath} archetype master card. */
    public static final String ARCHETYPE_SOCIOPATH = "101823";
    /** Card ID for {@code Traditionalist} archetype master card. */
    public static final String ARCHETYPE_TRADITIONALIST = "102005";
    /**
     * Card ID for {@code Saulot's Avenging Fist} unique Salubri archetype master
     * card.
     */
    public static final String ARCHETYPE_SAULOTS_AVENGING_FIST = "102257";
    /**
     * Card ID for {@code Saulot's Guiding Wisdom} unique Salubri archetype master
     * card.
     */
    public static final String ARCHETYPE_SAULOTS_GUIDING_WISDOM = "102258";
    /**
     * Card ID for {@code Saulot's Healing Touch} unique Salubri archetype master
     * card.
     */
    public static final String ARCHETYPE_SAULOTS_HEALING_TOUCH = "102259";

    /**
     * Standard provided action ID for entering combat via
     * {@code Saulot's Avenging Fist}.
     */
    public static final String SAULOTS_AVENGING_FIST_RUSH = "standard_saulots_avenging_fist_rush";
    /**
     * Standard provided game action ID for forcing a vampire to abstain via
     * {@code Saulot's Guiding Wisdom}.
     */
    public static final String SAULOTS_GUIDING_WISDOM_ABSTAIN = "standard_saulots_guiding_wisdom_abstain";
    /**
     * Standard provided game action ID for ending combat before range via
     * {@code Saulot's Guiding Wisdom}.
     */
    public static final String SAULOTS_GUIDING_WISDOM_END_COMBAT = "standard_saulots_guiding_wisdom_end_combat";
    /**
     * Standard provided action ID for healing another minion via
     * {@code Saulot's Healing Touch}.
     */
    public static final String SAULOTS_HEALING_TOUCH_HEAL = "standard_saulots_healing_touch_heal";

    /**
     * Standard provided game action ID for choosing a {@code Curmudgeon} target
     * during the prey's unlock phase.
     */
    public static final String CURMUDGEON_CHOOSE_TARGET = "standard_curmudgeon_choose_target";
    /**
     * Standard game action ID for the {@code Dabbler} post-action choice prompt.
     */
    public static final String DABBLER_CHOICE_ACTION = "standard_dabbler_choice";
    /**
     * Choice option on {@link #DABBLER_CHOICE_ACTION} to gain 1 blood from the
     * blood bank.
     */
    public static final String DABBLER_OPTION_GAIN_BLOOD = "Gain 1 blood";
    /**
     * Choice option on {@link #DABBLER_CHOICE_ACTION} to burn 1 blood and unlock
     * the acting vampire.
     */
    public static final String DABBLER_OPTION_BURN_TO_UNLOCK = "Burn 1 blood to unlock";

    /** Card ID for {@code Blood Doll}. */
    public static final String CARD_BLOOD_DOLL = "100199";
    /** Card ID for {@code The Coven}. */
    public static final String CARD_THE_COVEN = "100435";
    /** Card ID for {@code Failsafe}. */
    public static final String CARD_FAILSAFE = "100691";
    /** Card ID for {@code Galaric's Legacy}. */
    public static final String CARD_GALARICS_LEGACY = "100798";
    /** Card ID for {@code Life in the City}. */
    public static final String CARD_LIFE_IN_THE_CITY = "101104";
    /** Card ID for {@code Vessel}. */
    public static final String CARD_VESSEL = "102113";
    /** Card ID for {@code Villein}. */
    public static final String CARD_VILLEIN = "102121";
    /** Card ID for {@code Wash}. */
    public static final String CARD_WASH = "102151";
    /** Card ID for {@code Wider View}. */
    public static final String CARD_WIDER_VIEW = "102180";

    /** Provided game action ID for {@code The Coven} (+2 blood). */
    public static final String THE_COVEN_ADD_BLOOD = "100435:add_blood";
    /** Provided game action ID for {@code Failsafe} (burn for +4 pool). */
    public static final String FAILSAFE_BURN_FOR_POOL = "100691:burn_for_pool";
    /** Provided game action ID for {@code Vessel} (move 1 blood to pool). */
    public static final String VESSEL_BLOOD_TO_POOL = "102113:blood_to_pool";
    /** Provided game action ID for {@code Vessel} (move 1 pool to blood). */
    public static final String VESSEL_POOL_TO_BLOOD = "102113:pool_to_blood";
    /**
     * Provided game action ID for {@code Wider View} (1 transfer to cycle crypt).
     */
    public static final String WIDER_VIEW_CYCLE_CRYPT = "102180:cycle_crypt";
    /**
     * Provided game action ID for {@code Wider View} (4 transfers to burn for +2
     * pool).
     */
    public static final String WIDER_VIEW_BURN_FOR_POOL = "102180:burn_for_pool";

    /** Card ID for {@code Therbold Realty}. */
    public static final String CARD_THERBOLD_REALTY = "101968";
    /**
     * Provided game action ID for {@code The Parthenon} (+1 master phase action).
     */
    public static final String PARTHENON_EXTRA_MASTER = "101355:use";
    /**
     * Provided game action ID for {@code The Slaughterhouse} (burn 2 cards from
     * prey's library).
     */
    public static final String SLAUGHTERHOUSE_BURN_LIBRARY = "101800:use";
    /**
     * Provided game action ID for {@code Waste Management Operation} (ash heap card
     * to bottom of library).
     */
    public static final String WASTE_MANAGEMENT_RETURN = "102153:use";
    /**
     * Provided game action ID for {@code Dummy Corporation} (burn to reduce bleed
     * by 2).
     */
    public static final String DUMMY_CORPORATION_REDUCE_BLEED = "100594:use";
    /**
     * Provided game action ID for {@code Anarch Railroad} (+1 stealth to an
     * Anarch).
     */
    public static final String ANARCH_RAILROAD_STEALTH = "100054:use";
    /**
     * Provided game action ID for {@code Backways} (+1 stealth to a Gangrel you
     * control).
     */
    public static final String BACKWAYS_STEALTH = "100126:use";
    /**
     * Provided game action ID for {@code Elysian Fields} (+1 stealth to a Lasombra
     * you control).
     */
    public static final String ELYSIAN_FIELDS_STEALTH = "100629:use";
    /**
     * Provided game action ID for {@code Twisted Forest} (+1 stealth to a Gangrel
     * antitribu you control).
     */
    public static final String TWISTED_FOREST_STEALTH = "102050:use";
    /** Provided game action ID for {@code The Rack} (+2 blood in unlock phase). */
    public static final String RACK_GAIN_BLOOD = "101536:use";
    /** Provided game action ID for {@code The Rack} (steal location). */
    public static final String RACK_STEAL = "101536:steal";

    /** Card ID for {@code Club Zombie}. */
    public static final String CARD_CLUB_ZOMBIE = "100367";
    /** Card ID for {@code The Hungry Coyote}. */
    public static final String CARD_THE_HUNGRY_COYOTE = "100945";
    /** Card ID for {@code Ventrue Headquarters}. */
    public static final String CARD_VENTRUE_HEADQUARTERS = "102109";
    /** Provided game action ID for {@code Channel 10} (+2 intercept). */
    public static final String CHANNEL_10_INTERCEPT = "100327:use";
    /** Provided game action ID for {@code Club Zombie} (+1 intercept). */
    public static final String CLUB_ZOMBIE_INTERCEPT = "100367:use";
    /**
     * Provided game action ID for {@code Club Zombie} (+1 blood in unlock phase).
     */
    public static final String CLUB_ZOMBIE_GAIN_BLOOD = "100367:gain_blood";
    /**
     * Provided game action ID for {@code Creepshow Casino} (+1 stealth on
     * undirected action).
     */
    public static final String CREEPSHOW_CASINO_STEALTH = "100444:use";
    /**
     * Provided game action ID for {@code Crematorium} (burn 0-blood vampire in
     * torpor).
     */
    public static final String CREMATORIUM_BURN_VAMPIRE = "100445:use";
    /**
     * Provided game action ID for {@code Ecoterrorists} (+1 blood to uncontrolled
     * Gangrel).
     */
    public static final String ECOTERRORISTS_ADD_BLOOD = "100609:use";
    /**
     * Provided game action ID for {@code KRCG News Radio} (+1 intercept for your
     * minion).
     */
    public static final String KRCG_INTERCEPT = "101067:use";
    /**
     * Provided game action ID for {@code KRCG News Radio} (+1 intercept for another
     * player's minion).
     */
    public static final String KRCG_INTERCEPT_OTHER = "101067:use_other";
    /** Provided game action ID for {@code The Mausoleum, Venice} (cast votes). */
    public static final String MAUSOLEUM_VENICE_VOTES = "101187:use";
    /** Provided game action ID for {@code WMRH Talk Radio} (+1 intercept). */
    public static final String WMRH_INTERCEPT = "102189:use";

    /** Card ID for {@code Centralized Background Check}. */
    public static final String CARD_CENTRALIZED_BACKGROUND_CHECK = "100315";
    /** Card ID for {@code Communal Haven: Temple}. */
    public static final String CARD_COMMUNAL_HAVEN_TEMPLE = "100386";
    /** Card ID for {@code The Line}. */
    public static final String CARD_THE_LINE = "101110";
    /** Card ID for {@code The Shard, London}. */
    public static final String CARD_THE_SHARD_LONDON = "102244";
    /**
     * Provided game action ID for {@code Circulatory System Outlet} (steal
     * location).
     */
    public static final String CIRCULATORY_SYSTEM_STEAL = "102374:steal";
    /**
     * Provided game action ID for {@code The Line} (reduce action card blood cost
     * by 1).
     */
    public static final String THE_LINE_PAY_BLOOD = "101110:pay_blood";
    /** Provided game action ID for {@code The Line} (steal location). */
    public static final String THE_LINE_STEAL = "101110:steal";
    /**
     * Provided game action ID for {@code The Shard, London} (reduce pool cost by
     * 2).
     */
    public static final String THE_SHARD_PAY_POOL = "102244:pay_pool";
    /**
     * Provided game action ID for {@code The Shard, London} (reduce blood cost by
     * 2).
     */
    public static final String THE_SHARD_PAY_BLOOD = "102244:pay_blood";
    /** Provided game action ID for {@code The Shard, London} (steal location). */
    public static final String THE_SHARD_STEAL = "102244:steal";
    /**
     * Provided game action ID for {@code Storage Annex} (exchange hand card with
     * stored card).
     */
    public static final String STORAGE_ANNEX_EXCHANGE = "101877:exchange";
    /**
     * Provided game action ID for {@code Threestar Cab Company} (add 1 blood to
     * card).
     */
    public static final String THREESTAR_ADD_BLOOD = "101980:add_blood";
    /**
     * Provided game action ID for {@code Threestar Cab Company} (move 1 blood to
     * pool).
     */
    public static final String THREESTAR_TO_POOL = "101980:to_pool";
    /**
     * Provided game action ID for {@code Threestar Cab Company} (move 1 blood to
     * ready vampire).
     */
    public static final String THREESTAR_TO_VAMPIRE = "101980:to_vampire";
    /**
     * Provided game action ID for {@code Weeping Stone} (+1 blood to Black Hand
     * vampire).
     */
    public static final String WEEPING_STONE_GAIN_BLOOD = "102167:use";
    /**
     * Provided game action ID for {@code Weeping Stone} (Banu Haqim burn for 1
     * pool).
     */
    public static final String WEEPING_STONE_BURN = "102167:burn";
    /** Card ID for {@code Charisma}. */
    public static final String CARD_CHARISMA = "100332";
    /** Card ID for {@code Tension in the Ranks}. */
    public static final String CARD_TENSION_IN_THE_RANKS = "101958";
    /** Card ID for {@code Forward Momentum}. */
    public static final String CARD_FORWARD_MOMENTUM = "102323";
    /**
     * Provided game action ID for {@code Fragment of the Book of Nod} (lock to draw
     * 2 cards).
     */
    public static final String FRAGMENT_DRAW = "100785:draw";
    /**
     * Internal follow-up game action ID for {@code Fragment of the Book of Nod}
     * (discard down to hand size).
     */
    public static final String FRAGMENT_DISCARD = "100785:discard";
    /**
     * Provided game action ID for {@code Fragment of the Book of Nod} (steal as
     * directed action).
     */
    public static final String FRAGMENT_STEAL = "100785:steal";
    /**
     * Internal follow-up game action ID for {@code Golconda: Inner Peace}
     * (post-cancel burn-2-pool prompt).
     */
    public static final String GOLCONDA_CANCEL_PROMPT = "100842:cancel_prompt";
    /**
     * Provided game action ID for {@code Tension in the Ranks} (burn by spending 1
     * master action & discarding 2 masters).
     */
    public static final String TENSION_IN_THE_RANKS_BURN = "101958:burn";
    /**
     * Provided game action ID for {@code Forward Momentum} (burn 2 counters to
     * unlock acting Path of Cathari vampire).
     */
    public static final String FORWARD_MOMENTUM_UNLOCK = "102323:unlock";
    /** Card ID for {@code Ravnos Cache}. */
    public static final String CARD_RAVNOS_CACHE = "101552";
    /** Card ID for {@code Ravnos Carnival}. */
    public static final String CARD_RAVNOS_CARNIVAL = "101553";
    /** Card ID for {@code Cursed Abattoir}. */
    public static final String CARD_CURSED_ABATTOIR = "102313";
    /** Card ID for {@code Fleshforge Chamber}. */
    public static final String CARD_FLESHFORGE_CHAMBER = "102354";
    /**
     * Provided game action ID for {@code Oxford University, England} (lock + burn X
     * pool for +2X votes).
     */
    public static final String OXFORD_UNIVERSITY_VOTES = "101341:votes";
    /**
     * Provided game action ID for {@code Ravnos Cache} (move 1 pool + 1 bank
     * counter to location).
     */
    public static final String RAVNOS_CACHE_ADD_COUNTERS = "101552:add";
    /** Card ID for {@code Deep Song}. */
    public static final String CARD_DEEP_SONG = "100515";
    /** Card ID for {@code Fiendish Tongue}. */
    public static final String CARD_FIENDISH_TONGUE = "100726";
    /** Card ID for {@code Propaganda}. */
    public static final String CARD_PROPAGANDA = "101495";
    /** Card ID for {@code Tier of Souls}. */
    public static final String CARD_TIER_OF_SOULS = "101984";
    /** Card ID for {@code Creeping Sabotage}. */
    public static final String CARD_CREEPING_SABOTAGE = "102213";
    /** Card ID for {@code Abuse of Power}. */
    public static final String CARD_ABUSE_OF_POWER = "102309";
    /** Card ID for {@code Augury of Doom}. */
    public static final String CARD_AUGURY_OF_DOOM = "102310";
    /** Card ID for {@code Pillars Fall}. */
    public static final String CARD_PILLARS_FALL = "102333";
    /** Card ID for {@code Hunting the Beast}. */
    public static final String CARD_HUNTING_THE_BEAST = "102356";
    /** Card ID for {@code Phantasmagoria}. */
    public static final String CARD_PHANTASMAGORIA = "102358";
    /**
     * Game action ID for {@code Fiendish Tongue} (Tzimisce burn 1 blood in discard
     * phase to unlock).
     */
    public static final String FIENDISH_TONGUE_UNLOCK = "100726:unlock";
    /**
     * Internal follow-up game action ID for {@code Propaganda [PRE]} (target
     * Methuselah locks a ready unlocked minion).
     */
    public static final String PROPAGANDA_LOCK_MINION = "101495:lock_minion";
    /**
     * Internal follow-up game action ID for {@code Hunting the Beast [AUS]} (add 2
     * blood to an uncontrolled Salubri).
     */
    public static final String HUNTING_THE_BEAST_ADD_BLOOD = "102356:add_blood";
    /** Card ID for {@code Fee Stake: Corte}. */
    public static final String CARD_FEE_STAKE_CORTE = "100713";
    /** Card ID for {@code Fee Stake: Los Angeles}. */
    public static final String CARD_FEE_STAKE_LA = "100714";
    /** Card ID for {@code Fee Stake: Perth}. */
    public static final String CARD_FEE_STAKE_PERTH = "100716";
    /** Card ID for {@code The Platinum Protocol}. */
    public static final String CARD_PLATINUM_PROTOCOL = "102232";
    /** Card ID for {@code Break the Bonds}. */
    public static final String CARD_BREAK_THE_BONDS = "102247";
    /** Card ID for {@code Touch of Valeren}. */
    public static final String CARD_TOUCH_OF_VALEREN = "102262";
    /** Card ID for {@code Shroud of Decay}. */
    public static final String CARD_SHROUD_OF_DECAY = "102295";
    /** Card ID for {@code Enthrall}. */
    public static final String CARD_ENTHRALL = "102320";
    /** Card ID for {@code Putrescent Sustenance}. */
    public static final String CARD_PUTRESCENT_SUSTENANCE = "102335";
    /**
     * Internal follow-up game action ID for {@code The Platinum Protocol [pro]}.
     */
    public static final String PLATINUM_PROTOCOL_CORRUPT = "102232:corrupt";
    /** Internal follow-up game action ID for {@code Break the Bonds [obf]}. */
    public static final String BREAK_THE_BONDS_LOCK = "102247:lock";
    /** Internal follow-up game action ID for {@code Break the Bonds [pre]}. */
    public static final String BREAK_THE_BONDS_BLOOD = "102247:blood";
    /** Internal follow-up game action ID for {@code Shroud of Decay [obl]}. */
    public static final String SHROUD_OF_DECAY_DISCARD = "102295:discard";
    /** Internal follow-up game action ID for {@code Enthrall [OBF]/[PRE]}. */
    public static final String ENTHRALL_DRAW_CRYPT = "102320:draw_crypt";
    /**
     * Internal decision game action ID when a newly played modifier adds a
     * block-attempt cost mid-block.
     */
    public static final String BLOCK_COST_DECISION = "block_cost_decision";
    /**
     * Combat carryover effect ID for {@code Beast Meld [ani][pro]} (prevent 1
     * damage in combat).
     */
    public static final String BEAST_MELD_PREVENT_CARRYOVER = "100146:prevent";
    /**
     * Internal decision game action ID for {@code Dawn Operation [for]} (optionally
     * cancel block attempt).
     */
    public static final String DAWN_OPERATION_DECISION = "100501:decision";
    /**
     * Cancel-window game action ID allowing the blocking player to burn 1 pool to
     * cancel {@code True Love's Face [OBF][PRE]}.
     */
    public static final String TRUE_LOVES_FACE_CANCEL = "102041:cancel";
    /**
     * Internal follow-up decision ID for attaching {@code Fever Pitch [FOR]/[PRE]}
     * after a successful bleed.
     */
    public static final String FEVER_PITCH_ATTACH_DECISION = "102321:attach_decision";
    /** Internal follow-up prompt ID for {@code Eulogio Sánchez de los Reyes} library reordering. */
    public static final String EULOGIO_REORDER_LIBRARY = MinionActionResolvers.EULOGIO_REORDER_LIBRARY;
    /** Internal follow-up prompt ID for {@code Ilonka} post-bleed hand reveal and random discard. */
    public static final String ILONKA_BLEED_RESPONSE = MinionActionResolvers.ILONKA_BLEED_RESPONSE;
    /**
     * Internal follow-up decision ID for {@code Rutor's Hand [THA]} allowing the
     * acting vampire to burn 3 blood to be immune to the 1 aggravated damage.
     */
    public static final String RUTORS_HAND_DECISION = "101664:decision";
    /**
     * GameAction ID for {@code Gnaeus Aemilius Augustinus} unlock-phase prey minion
     * damage choice.
     */
    public static final String GNAEUS_UNLOCK_DAMAGE = "201712:unlock_damage";
    /**
     * Provided modifier ID on attached {@code Shadow Cast [OBL]} (burn for +1
     * stealth against same Methuselah).
     */
    public static final String SHADOW_CAST_STEALTH = "102280:stealth";
    /**
     * Provided modifier ID on attached {@code Fever Pitch [FOR]/[PRE]} (burn during
     * bleed to fail a block attempt).
     */
    public static final String FEVER_PITCH_FAIL_BLOCK = "102321:fail_block";
    /**
     * Provided modifier ID on attached {@code Melange [AUS]} (burn during bleed for
     * +1 bleed).
     */
    public static final String MELANGE_BLEED = "101195:bleed";
    /**
     * Assigned reaction ID for {@code Eyes of the Wild} (burn 1 blood for +1
     * intercept during this action).
     */
    public static final String EYES_OF_THE_WILD_INTERCEPT = "102222:intercept";
    /**
     * Assigned post-block reaction ID for {@code Truth in Darkness [OBL]} (burn 1
     * blood to unlock).
     */
    public static final String TRUTH_IN_DARKNESS_UNLOCK = "102284:unlock";
    /**
     * Assigned modifier ID for {@code Enchanting Gaze [PRE][PRO]} (burn 1
     * corruption counter from blocking minion to fail their block attempt).
     */
    public static final String ENCHANTING_GAZE_FAIL_BLOCK = "102221:fail_block";
    /**
     * Internal follow-up action ID for {@code Revelation of the Serpent [PRE][PRO]}
     * (burn 2 corruption counters from a minion controlled by target Methuselah to
     * unlock).
     */
    public static final String REVELATION_OF_THE_SERPENT_UNLOCK = "102233:unlock";
    /**
     * Assigned combat ability ID for superior {@code Pocket Out of Time [TEM]}
     * (burn 1 blood in {@link CombatStep#END_OF_COMBAT} to queue another combat).
     */
    public static final String POCKET_OUT_OF_TIME_QUEUE_COMBAT = "101405:queue_combat";
    /**
     * Assigned combat ability ID for inferior {@code Show of Force [pot][pre]}
     * (gain +1 strength in round 1 before range is determined).
     */
    public static final String SHOW_OF_FORCE_STRENGTH_INF = "101772:strength_inf";
    /**
     * Assigned combat ability ID for superior {@code Show of Force [POT][PRE]}
     * (gain +2 strength in round 1 before range is determined).
     */
    public static final String SHOW_OF_FORCE_STRENGTH_SUP = "101772:strength_sup";
    /**
     * Internal follow-up action ID for {@code The Anarch Free Press}
     * (optionally lock after an Anarch successfully hunts to add 1 blood).
     */
    public static final String ANARCH_FREE_PRESS_HUNT = "100052:hunt";
    /**
     * Provided reaction ID on attached {@code Dogged Pursuit [ANI]} (burn for +1
     * intercept).
     */
    public static final String DOGGED_PURSUIT_INTERCEPT = "102353:intercept";
    /**
     * Internal follow-up action ID for {@code War Ghoul} enter-play sacrifice of a
     * controlled ally or retainer.
     */
    public static final String WAR_GHOUL_SACRIFICE = "102144:sacrifice";
    /**
     * Internal follow-up action ID for {@code Childe of the Revolution} optional
     * Discipline master card search from library, hand, or ash heap.
     */
    public static final String CHILDE_REVOLUTION_DISCIPLINE = "102246:discipline";
    /**
     * Internal follow-up action ID for {@code Rotting Behemoth} enter-play removal
     * of an ally or vampire from controller's ash heap (otherwise burns self).
     */
    public static final String ROTTING_BEHEMOTH_REMOVE = "102304:remove";
    /**
     * Internal follow-up action ID for superior {@code Paths in Two Worlds [OBL]}
     * optional burn-1-blood unlock after action resolution.
     */
    public static final String PATHS_IN_TWO_WORLDS_UNLOCK = "102300:unlock";
    /**
     * Internal follow-up action ID for {@code Split the Veil} moving a wraith or
     * zombie ally from controller's ash heap to ready region when its last counter burns.
     */
    public static final String SPLIT_THE_VEIL_RESURRECT = "102297:resurrect";
    /**
     * Internal follow-up action ID for {@code Cappadocian Crypt} optional post-action
     * lock to add 1 blood to a controlled Hecata vampire.
     */
    public static final String CAPPADOCIAN_CRYPT_BLOOD = "102298:add_blood";
    /**
     * Internal follow-up action ID for superior {@code Graverobbing [DOM]} optional
     * burn-2-blood to move the stolen vampire from torpor to controller's ready region.
     */
    public static final String GRAVEROBBING_READY = "100852:ready";
    /**
     * Internal follow-up action ID for superior {@code Gifts From Hereafter} allowing
     * the non-acting vampire to burn 1 blood to unlock the acting ally after resolution.
     */
    public static final String GIFTS_FROM_HEREAFTER_UNLOCK = "102325:unlock";
    /**
     * Built-in cancel action ID allowing the opposing player to discard 2 combat cards
     * to cancel {@code Target Vitals} ({@code 101942}) as it is played.
     */
    public static final String TARGET_VITALS_CANCEL = "101942:cancel";
    /**
     * Internal follow-up action ID for {@code Yawp Court} ({@code 102199}) optionally
     * locking Yawp Court and a ready unlocked Sabbat vampire to enter combat before a referendum.
     */
    public static final String YAWP_COURT_INTERCEPT = "102199:combat";
    /**
     * Internal follow-up action ID for {@code Privileged Position} ({@code 102334})
     * optionally locking after a referendum called by your vampire passes to burn 1 pool from prey.
     */
    public static final String PRIVILEGED_POSITION_BURN = "102334:burn_pool";
    /**
     * Internal follow-up action ID for {@code Waters of Duat} ({@code 102159}) optionally
     * searching library, hand, or ash heap for a Discipline master card to attach to the new vampire.
     */
    public static final String WATERS_OF_DUAT_DISCIPLINE = "102159:discipline";
    /**
     * Internal follow-up action ID for {@code Cave of Apples} ({@code 100311}) optionally
     * burning corruption counters to steal a minion once counters equal or exceed capacity/cost.
     */
    public static final String CAVE_OF_APPLES_STEAL = "100311:steal";
    /** Card ID for {@code Anarch Salon}. */
    public static final String CARD_ANARCH_SALON = "100056";
    /** Card ID for {@code Cardinal Benediction}. */
    public static final String CARD_CARDINAL_BENEDICTION = "100294";
    /** Card ID for {@code Disputed Territory}. */
    public static final String CARD_DISPUTED_TERRITORY = "100557";
    /** Card ID for {@code Domain Challenge}. */
    public static final String CARD_DOMAIN_CHALLENGE = "100570";
    /** Card ID for {@code Revolutionary Council}. */
    public static final String CARD_REVOLUTIONARY_COUNCIL = "101631";
    /** Card ID for {@code Cold War}. */
    public static final String CARD_COLD_WAR = "102312";
    /** Card ID for {@code Empires Fall}. */
    public static final String CARD_EMPIRES_FALL = "102318";
    /**
     * Provided game action ID for {@code Ravnos Cache} (lock to pay equipment pool
     * cost).
     */
    public static final String RAVNOS_CACHE_PAY_POOL = "101552:pay_pool";
    /**
     * Provided game action ID for {@code Ravnos Cache} (lock to pay equipment blood
     * cost).
     */
    public static final String RAVNOS_CACHE_PAY_BLOOD = "101552:pay_blood";
    /**
     * Provided game action ID for {@code Ravnos Carnival} (pay action card blood
     * cost for Ravnos).
     */
    public static final String RAVNOS_CARNIVAL_PAY_BLOOD = "101553:pay_blood";
    /**
     * Provided game action ID for {@code The Rumor Mill, Tabloid Newspaper} (lock
     * to choose a vampire).
     */
    public static final String RUMOR_MILL_CHOOSE = "101662:choose";
    /**
     * Provided game action ID for {@code The Rumor Mill, Tabloid Newspaper} (chosen
     * vampire burns 1 blood for +1 intercept).
     */
    public static final String RUMOR_MILL_INTERCEPT = "101662:intercept";
    /**
     * Provided game action ID for {@code Wasserschloss Anif, Austria} (Tremere
     * moves 1 blood to location).
     */
    public static final String WASSERSCHLOSS_ADD_BLOOD = "102152:add";
    /**
     * Provided game action ID for {@code Wasserschloss Anif, Austria} (influence
     * phase move counters to uncontrolled Tremere).
     */
    public static final String WASSERSCHLOSS_TO_UNCONTROLLED = "102152:transfer";
    /**
     * Provided game action ID for {@code Wasserschloss Anif, Austria} (burn
     * location, Malkavians +1 stealth).
     */
    public static final String WASSERSCHLOSS_BURN = "102152:burn";
    /**
     * Provided game action ID for {@code Powerbase: Munich} (move 1 blood from
     * Oblivion vampire to pool).
     */
    public static final String POWERBASE_MUNICH_TO_POOL = "102301:to_pool";
    /**
     * Provided game action ID for {@code Powerbase: Munich} (move 1 pool to ready
     * Oblivion vampire).
     */
    public static final String POWERBASE_MUNICH_TO_VAMPIRE = "102301:to_vampire";
    /**
     * Provided game action ID for {@code Powerbase: Munich} (Independent vampire
     * burns for 1 blood).
     */
    public static final String POWERBASE_MUNICH_BURN = "102301:burn";
    /**
     * Provided game action ID for {@code Cursed Abattoir} (burn 1 counter for +1
     * bleed on Zombie ally).
     */
    public static final String CURSED_ABATTOIR_BLEED = "102313:bleed";
    /**
     * Standard game action identifier for burning blood to gain votes during {@code Mob Rule} ({@code 101230}).
     */
    public static final String MOB_RULE_BURN_BLOOD = "101230:burn_blood";

    /**
     * Provided game action ID for {@code Fleshforge Chamber} (store Ghoul
     * ally/retainer from hand).
     */
    public static final String FLESHFORGE_STORE = "102354:store";

    static final BiPredicate<Game, View> READY_MINION_ACTION = allOf(
            inPhase(Phase.MINION),
            isActivePlayer(),
            isReadyAndUnlocked());

    private static BiPredicate<Game, View> hasAnyVampireInTorpor() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> isVampire().test(game, v)
                        && inRegion(Region.TORPOR).test(game, v)
                        && !hasHostageCounters(v));
    }

    /**
     * Returns {@code true} if {@code actor} has already attempted a
     * {@link #DIABLERIE} action
     * targeting {@code targetId} during the current turn.
     *
     * @param actor    the acting vampire view, may be {@code null}
     * @param targetId the target torpor vampire UUID, may be {@code null}
     * @return {@code true} if {@code actor} already targeted {@code targetId} this
     *         turn
     */
    public static boolean hasAttemptedDiablerieOnTargetThisTurn(View actor, UUID targetId) {
        if (actor == null || targetId == null) {
            return false;
        }
        String raw = actor.optionalString(Attributes.DIABLERIE_TARGETS_THIS_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String needle = targetId.toString();
        for (String token : raw.split(",")) {
            if (needle.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records that {@code actor} has attempted a {@link #DIABLERIE} action
     * targeting
     * {@code targetId} during the current turn.
     *
     * @param actor    the acting vampire view, may be {@code null}
     * @param targetId the target torpor vampire UUID, may be {@code null}
     */
    public static void recordDiablerieTargetThisTurn(View actor, UUID targetId) {
        if (actor == null || targetId == null || hasAttemptedDiablerieOnTargetThisTurn(actor, targetId)) {
            return;
        }
        String existing = actor.optionalString(Attributes.DIABLERIE_TARGETS_THIS_TURN).orElse("");
        String updated = existing.isBlank() ? targetId.toString() : existing + "," + targetId;
        actor.set(Attributes.DIABLERIE_TARGETS_THIS_TURN, updated);
    }

    private static BiPredicate<Game, View> hasEligibleDiablerieTargetInTorpor() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> isVampire().test(game, v)
                        && inRegion(Region.TORPOR).test(game, v)
                        && !hasHostageCounters(v)
                        && !hasAttemptedDiablerieOnTargetThisTurn(subject, v.id()));
    }

    private static GameActionArgument diablerieTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.MINION)
                .regions(Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    View actor = actionView.subject().orElse(null);
                    return game.views()
                            .filter(v -> isVampire().test(game, v)
                                    && inRegion(Region.TORPOR).test(game, v)
                                    && !hasHostageCounters(v)
                                    && !hasAttemptedDiablerieOnTargetThisTurn(actor, v.id()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private StandardGameActions() {
    }

    static BiPredicate<Game, View> hasTransfers(int minTransfers) {
        return (game, subject) -> {
            if (subject instanceof PlayerView player) {
                return player.transfers() >= minTransfers;
            }
            return subject != null
                    && subject.optionalId(Attributes.CONTROLLER).isPresent()
                    && subject.controller().as(PlayerView.class).transfers() >= minTransfers;
        };
    }

    private static BiPredicate<Game, View> hasDiscardActions(int minActions) {
        return (game, subject) -> subject instanceof PlayerView player
                && player.discardActions() >= minActions;
    }

    private static View requireUncontrolledSubject(GameActionView actionView, String actionName) {
        TraceContext actionContext = TraceContext.of(actionView, actionName);
        View card = actionView.subject()
                .orElseThrow(
                        () -> actionContext.noSuchElement("Subject is missing for " + actionName + " action").build());
        TraceContext cardContext = TraceContext.of(card, actionName);
        cardContext.require(() -> card.region() == Region.UNCONTROLLED,
                "Subject card must be in the uncontrolled region: ${this}");
        PlayerView player = actionView.controller().as(PlayerView.class);
        cardContext.require(() -> card.controllerId().equals(player.id()),
                "Subject card must be controlled by acting player: ${this}");
        return card;
    }

    /**
     * Creates the definition for the standard draw card game action.
     *
     * @return the {@link GameActionDefinition} for drawing a card
     */
    public static GameActionDefinition drawCard() {
        return GameActionDefinitionBuilder.create(DRAW_CARD)
                .name("Draw Card")
                .use()
                .standardDraw()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), hasCardsInLibrary()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                })
                .build();
    }

    /**
     * Returns a reusable argument validator requiring a non-blank UUID referencing
     * a {@link EntityType#CARD} controlled by the acting player in
     * {@link Region#HAND}.
     *
     * @return action-aware hand-card argument validation predicate
     */
    public static BiPredicate<GameActionView, String> handCardArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID cardId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(cardId);
                return target.type() == EntityType.CARD
                        && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                        && actionView.controllerId().equals(target.controllerId());
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Creates the definition for the standard discard card game action, usable by
     * the active
     * Methuselah during {@link Phase#DISCARD} while holding at least one discard
     * phase action and
     * at least one card in hand. Spends one discard phase action, moves the chosen
     * card from hand
     * to the ash heap, and immediately enqueues
     * {@link net.vekn.vtes.events.DrawToHandSizeEvent}.
     *
     * @return the {@link GameActionDefinition} for discarding a card from hand
     */
    public static GameActionDefinition discardCard() {
        return GameActionDefinitionBuilder.create(DISCARD_CARD)
                .name("Discard Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        hasDiscardActions(1),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && !player.hand().isEmpty()))
                .argument(handCardArgument(Attributes.TARGET_CARD))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (player.discardActions() > 0) {
                        player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    int pblaUses = player.optionalInteger(Attributes.POWERBASE_LA_DISCARD_USES, 0);
                    if (pblaUses > 0) {
                        player.set(Attributes.POWERBASE_LA_DISCARD_USES, pblaUses - 1);
                        View discarded = game.getView(cardId);
                        if (isAnarchCard(discarded)) {
                            player.set(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                    player.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING, 0) + 1);
                        }
                    }
                    player.discardCard(cardId);
                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
                })
                .build();
    }

    /**
     * Returns whether the given card view requires an Anarch or makes a vampire Anarch
     * (used by {@code Garibaldi-Meucci Museum} and {@code Powerbase: Los Angeles}).
     *
     * @param cardView the candidate card view, may be null
     * @return {@code true} if the card requires an Anarch or grants Anarch sect
     */
    public static boolean isAnarchCard(View cardView) {
        if (cardView == null) {
            return false;
        }
        return cardView.optionalCard()
                .map(card -> "Anarch".equalsIgnoreCase(card.get(Card.SECT))
                        || card.attributeEffects().stream()
                                .anyMatch(eff -> Attributes.SECT.equals(eff.attribute()))
                        || Set.of("100051", "100054", "100807").contains(card.id()))
                .orElse(false);
    }

    /**
     * Creates a reusable {@link EntityChoiceArgument} selecting a hand card
     * controlled by the
     * acting player.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument handCardArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(actionView -> {
                    UUID controllerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> v.type() == EntityType.CARD
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && controllerId.equals(v.controllerId()))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence to action, moving pool from
     * the player to an uncontrolled vampire at the cost of 1 transfer per pool.
     *
     * @return the {@link GameActionDefinition} for influence to
     */
    public static GameActionDefinition influenceTo() {
        return GameActionDefinitionBuilder.create(INFLUENCE_TO)
                .name("Influence To")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            return Math.min(player.transfers(), player.pool());
                        })
                        .unit("transfers")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        canPayPool(1),
                        hasTransfers(1)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceTo");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount;
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    payPool(game, player, amount);
                    card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + amount);
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence from action, moving blood
     * from
     * an uncontrolled vampire to player pool at the cost of 2 transfers per blood.
     *
     * @return the {@link GameActionDefinition} for influence from
     */
    public static GameActionDefinition influenceFrom() {
        return GameActionDefinitionBuilder.create(INFLUENCE_FROM)
                .name("Influence From")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(actionView -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            int currentBlood = actionView.subject()
                                    .map(card -> card.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(player.transfers() / 2, currentBlood);
                        })
                        .unit("blood")
                        .build())
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        canPayBlood(1),
                        hasTransfers(2)))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceFrom");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 1);
                    int transfersCost = amount * 2;
                    int currentBlood = card.optionalInteger(Attributes.BLOOD, 0);
                    player.set(Attributes.TRANSFERS, player.transfers() - transfersCost);
                    player.set(Attributes.POOL, player.pool() + amount);
                    card.set(Attributes.BLOOD, currentBlood - amount);
                })
                .build();
    }

    /**
     * Computes the extra pool cost imposed by the {@code Scarce} keyword when moving
     * {@code subject} from {@link Region#UNCONTROLLED} to {@link Region#READY}:
     * {@code 3} pool for each other in-play vampire of the same clan controlled by
     * the same Methuselah, or {@code 0} when {@code subject} is not scarce.
     *
     * @param game    the current game instance, may be null
     * @param subject the uncontrolled vampire being influenced out, may be null
     * @return additional pool cost due to the Scarce rule
     */
    public static int scarceInfluenceOutPoolCost(Game game, View subject) {
        if (game == null || subject == null || !CardRequirements.isScarce().test(game, subject)) {
            return 0;
        }
        String clan = subject.optionalString(Attributes.CLAN)
                .or(() -> subject.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse(null);
        if (clan == null || clan.isBlank()) {
            return 0;
        }
        UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (controllerId == null) {
            return 0;
        }
        long otherSameClanInPlay = game.views()
                .filter(v -> v.isInPlay()
                        && !v.id().equals(subject.id())
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v)
                        && hasClan(clan).test(game, v))
                .count();
        return (int) (otherSameClanInPlay * 3L);
    }

    /**
     * Creates the definition for the standard influence out game action, moving an
     * uncontrolled vampire
     * whose blood counters meet or exceed its capacity into the ready region.
     *
     * @return the {@link GameActionDefinition} for influence out
     */
    public static GameActionDefinition influenceOut() {
        return GameActionDefinitionBuilder.create(INFLUENCE_OUT)
                .name("Influence Out")
                .use()
                .assignable(isCrypt())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        (game, subject) -> {
                            int capacity = subject.optionalInteger(Attributes.CAPACITY, 0);
                            if (capacity <= 0 || !canPayBlood(capacity).test(game, subject)) {
                                return false;
                            }
                            int scarceCost = scarceInfluenceOutPoolCost(game, subject);
                            return scarceCost <= 0 || canPayPool(scarceCost).test(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceOut");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = card.optionalInteger(Attributes.CAPACITY, 0);
                    int scarceCost = scarceInfluenceOutPoolCost(game, card);
                    TraceContext.of(card, "influenceOut")
                            .argument("blood", blood)
                            .argument("capacity", capacity)
                            .argument("scarceCost", scarceCost)
                            .require(() -> capacity > 0 && blood >= capacity,
                                    "Insufficient blood for influenceOut: blood=${blood}, capacity=${capacity}")
                            .require(() -> scarceCost <= 0 || player.pool() >= scarceCost,
                                    "Insufficient pool for Scarce vampire: cost=${scarceCost}");
                    if (scarceCost > 0) {
                        payPool(game, player, scarceCost);
                    }
                    card.moveTo(Region.READY);
                    player.reconcile();
                    String vampName = card.optionalCard().map(Card::name).orElse("Vampire");
                    String detail = scarceCost > 0
                            ? vampName + " entered ready region (paid " + scarceCost + " pool for Scarce)"
                            : vampName + " entered ready region";
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            detail);
                })
                .build();
    }

    /**
     * Creates the definition for the standard unlock-phase action allowing the active
     * Methuselah to burn 1 pool to unlock a locked Infernal minion.
     *
     * @return the {@link GameActionDefinition} for unlocking an Infernal minion
     */
    public static GameActionDefinition infernalUnlock() {
        return GameActionDefinitionBuilder.create(INFERNAL_UNLOCK)
                .name("Infernal: Burn 1 Pool to Unlock")
                .use()
                .assignable(isMinion())
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        inRegion(Region.READY),
                        CardRequirements.isLocked(),
                        CardRequirements.isInfernal(),
                        canPayPool(1),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(INFERNAL_UNLOCK)))
                .evaluate((game, actionView) -> {
                    View minion = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "infernalUnlock")
                                    .noSuchElement("Subject minion is missing").build());
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    payPool(game, player, 1);
                    minion.set(Attributes.LOCKED, false);
                    minion.markUsedThisTurn(INFERNAL_UNLOCK);
                    String name = minion.optionalCard().map(Card::name).orElse("Minion");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Burned 1 pool to unlock Infernal " + name);
                })
                .build();
    }

    /**
     * Returns {@code true} when the controller of {@code cardView} controls no in-play
     * minion meeting the requirements of {@code cardView}, making the card eligible for
     * a {@code Burn Option} discard.
     *
     * @param game     the current game instance, may be null
     * @param cardView the Burn Option card view in hand, may be null
     * @return {@code true} if no controlled in-play minion satisfies the card's requirements
     */
    public static boolean hasNoEligibleMinionForBurnOption(Game game, View cardView) {
        if (game == null || cardView == null) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || !card.isBurnOption()) {
            return false;
        }
        UUID controllerId = cardView.optionalId(Attributes.CONTROLLER).orElse(null);
        if (controllerId == null) {
            return false;
        }
        List<View> minions = game.views()
                .filter(v -> v.isInPlay()
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isMinion().test(game, v))
                .toList();
        boolean sawMinionAction = false;
        for (String actionId : card.gameActionIds()) {
            if (BURN_OPTION_DISCARD.equals(actionId)) {
                continue;
            }
            GameActionDefinition def = game.gameActionDefinitions().byId(actionId);
            if (def == null || def.type() == GameActionType.MASTER) {
                continue;
            }
            sawMinionAction = true;
            for (View minion : minions) {
                if (def.type() == GameActionType.ACTION
                        && minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    continue;
                }
                if (def.isAssignable(game, minion)) {
                    return false;
                }
            }
        }
        if (sawMinionAction) {
            return true;
        }
        String clanReq = card.get(Card.CLAN);
        String sectReq = card.get(Card.SECT);
        String titleReq = card.get(Card.TITLE);
        boolean requiresSeraph = card.isWatchtower() || Boolean.parseBoolean(card.get(Card.SERAPH));
        boolean requiresBlackHand = Boolean.parseBoolean(card.get(Card.BLACK_HAND));
        boolean requiresInfernal = Boolean.parseBoolean(card.get(Card.INFERNAL));
        boolean requiresRedList = Boolean.parseBoolean(card.get(Card.RED_LIST));
        boolean isTranscendentLaibon = "102009".equals(card.id());
        for (View minion : minions) {
            if (minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                continue;
            }
            boolean matches = true;
            if (clanReq != null && !clanReq.isBlank() && !hasClan(clanReq).test(game, minion)) {
                matches = false;
            }
            if (matches && sectReq != null && !sectReq.isBlank()) {
                Sect sect = java.util.Arrays.stream(Sect.values())
                        .filter(s -> s.name().equalsIgnoreCase(sectReq) || s.toString().equalsIgnoreCase(sectReq))
                        .findFirst()
                        .orElse(null);
                if (sect != null && !hasSect(sect).test(game, minion)) {
                    matches = false;
                }
            }
            if (matches && titleReq != null && !titleReq.isBlank()) {
                Title title = java.util.Arrays.stream(Title.values())
                        .filter(t -> t.name().equalsIgnoreCase(titleReq) || t.toString().equalsIgnoreCase(titleReq))
                        .findFirst()
                        .orElse(null);
                if (title != null && !CardRequirements.hasTitle(title).test(game, minion)) {
                    matches = false;
                }
            }
            if (matches && requiresSeraph && !CardRequirements.isSeraph().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresBlackHand && !CardRequirements.isBlackHand().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresInfernal && !CardRequirements.isInfernal().test(game, minion)) {
                matches = false;
            }
            if (matches && requiresRedList && !CardRequirements.isRedList().test(game, minion)) {
                matches = false;
            }
            if (matches && isTranscendentLaibon) {
                long ayeCount = minion.attachedViews().stream()
                        .filter(a -> a.isInPlay() && "100119".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
                long orunCount = minion.attachedViews().stream()
                        .filter(a -> a.isInPlay() && "101334".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
                if (!hasSect(Sect.LAIBON).test(game, minion) || ayeCount < 3 || orunCount < 3) {
                    matches = false;
                }
            }
            if (matches) {
                return false;
            }
        }
        return true;
    }

    /**
     * Creates the definition for the standard Burn Option discard action, allowing any
     * Methuselah to discard and replace a Burn Option card from hand during any
     * Methuselah's unlock phase (once per unlock phase) when they control no minion
     * meeting the card's requirements.
     *
     * @return the {@link GameActionDefinition} for Burn Option discard
     */
    public static GameActionDefinition burnOptionDiscard() {
        return GameActionDefinitionBuilder.create(BURN_OPTION_DISCARD)
                .name("Burn Option: Discard and Replace")
                .use()
                .assignable((game, subject) -> subject != null
                        && subject.optionalCard().map(Card::isBurnOption).orElse(false))
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        inRegion(Region.HAND),
                        (game, subject) -> {
                            if (game == null || subject == null || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return false;
                            }
                            PlayerView player = game.view().player(ctrlId);
                            return !player.optionalBoolean(Attributes.BURN_OPTION_USED_UNLOCK, false)
                                    && hasNoEligibleMinionForBurnOption(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "burnOptionDiscard")
                                    .noSuchElement("Subject card is missing").build());
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int nextAshHeapIndex = player.ashHeap().size();
                    card.set(Attributes.INDEX, nextAshHeapIndex);
                    card.moveTo(Region.ASH_HEAP);
                    player.reconcile();
                    List<CardView> remainingHand = player.hand();
                    for (int i = 0; i < remainingHand.size(); i++) {
                        remainingHand.get(i).set(Attributes.INDEX, i);
                    }
                    player.set(Attributes.BURN_OPTION_USED_UNLOCK, true);
                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
                    String name = card.optionalCard().map(Card::name).orElse("Card");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Burn Option discarded " + name);
                })
                .build();
    }

    /**
     * Creates the definition for the Red List mark action provided by a ready Red
     * List minion during the active Methuselah's master phase (spends 1 master
     * phase action to mark the Red List minion for the current turn).
     *
     * @return the {@link GameActionDefinition} for marking a Red List minion
     */
    public static GameActionDefinition redListMark() {
        return GameActionDefinitionBuilder.create(RED_LIST_MARK)
                .name("Red List: Mark for Combat")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject instanceof PlayerView player
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && CardRequirements.isRedList().test(game, provider)
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() == GameWindow.MASTER_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && player.id().equals(game.view().activePlayerId())
                        && player.masterActions() >= 1
                        && !Optional.of(player.id()).equals(provider.optionalId(Attributes.RED_LIST_MARKED_BY)))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View target = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "redListMark")
                                    .noSuchElement("Red List provider is missing").build());
                    player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                    target.set(Attributes.RED_LIST_MARKED_BY, player.id());
                    String name = target.optionalCard().map(Card::name).orElse("Minion");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Marked Red List " + name + " for combat this turn");
                })
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for entering combat with a marked
     * Red List minion ({@code +1} stealth directed action costing 1 blood on resolution).
     *
     * @return the Red List enter-combat {@link ActionDefinition}
     */
    public static ActionDefinition redListEnterCombatActionDefinition() {
        return ActionDefinition.builder(RED_LIST_ENTER_COMBAT)
                .baseStealth(1)
                .directed(true)
                .resolveAction((game, action) -> {
                    View actor = action.actingMinion().orElse(null);
                    View target = action.sourceCardId()
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .orElse(null);
                    if (actor == null || target == null) {
                        return;
                    }
                    if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    payBlood(actor, 1);
                    actor.markUsedThisTurn(RED_LIST_ENTER_COMBAT);
                    CombatView.createFromAction(game, action, target.id(), false);
                })
                .build();
    }

    /**
     * Creates the definition for the Red List enter-combat action provided by a
     * marked Red List minion: a {@code +1} stealth directed action costing 1 blood
     * (usable once per vampire per turn) to enter combat with that Red List minion.
     *
     * @return the {@link GameActionDefinition} for entering combat with a marked Red List minion
     */
    public static GameActionDefinition redListEnterCombat() {
        return GameActionDefinitionBuilder.create(RED_LIST_ENTER_COMBAT)
                .name("Red List: Enter Combat")
                .action(redListEnterCombatActionDefinition())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedThisTurn(RED_LIST_ENTER_COMBAT)))
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && !provider.id().equals(subject.id())
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && CardRequirements.isRedList().test(game, provider)
                        && Optional.of(subject.controllerId())
                                .equals(provider.optionalId(Attributes.RED_LIST_MARKED_BY)))
                .build();
    }

    /**
     * Creates the definition for the {@code Slave} combat interception ability:
     * when a ready member of the slave's master clan controlled by the same
     * Methuselah is blocked, the controller may lock the ready unlocked slave
     * during {@link ActionState#ACTION_BLOCKED} to unlock the acting vampire and
     * have the slave enter combat with the blocker instead.
     *
     * @return the {@link GameActionDefinition} for Slave combat interception
     */
    public static GameActionDefinition slaveInterceptCombat() {
        return GameActionDefinitionBuilder.create(SLAVE_INTERCEPT_COMBAT)
                .name("Slave: Intercept Combat")
                .use()
                .assignable(CardRequirements.isSlave())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (game == null || subject == null || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.ACTION_BLOCKED
                                    || action.blockingMinionId().isEmpty()
                                    || action.optionalId(Attributes.SLAVE_INTERCEPTOR).isPresent()) {
                                return false;
                            }
                            UUID controllerId = subject.controllerId();
                            if (!controllerId.equals(action.actingPlayerId())
                                    || subject.id().equals(action.actingMinionId())
                                    || !Optional.of(controllerId).equals(action.impulsePlayerId())) {
                                return false;
                            }
                            Optional<String> masterClan = CardRequirements.slaveClanOf(subject);
                            return masterClan.isPresent()
                                    && action.actingMinion()
                                            .map(actor -> hasClan(masterClan.get()).test(game, actor))
                                            .orElse(false);
                        }))
                .evaluate((game, actionView) -> {
                    View slave = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "slaveInterceptCombat")
                                    .noSuchElement("Slave subject is missing").build());
                    ActionView action = game.view().currentAction()
                            .orElseThrow(() -> TraceContext.of(actionView, "slaveInterceptCombat")
                                    .noSuchElement("No active action").build());
                    slave.set(Attributes.LOCKED, true);
                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                    action.set(Attributes.SLAVE_INTERCEPTOR, slave.id());
                    String slaveName = slave.optionalCard().map(Card::name).orElse("Slave");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            slaveName + " locked to intercept combat for its master");
                })
                .build();
    }

    /**
     * Returns {@code true} if an Event card with {@code cardId} has already been
     * played earlier in this game (enforcing the once-per-game Event rule).
     *
     * @param game   the current game instance, may be null
     * @param cardId the Event card ID, may be null
     * @return {@code true} if already played this game
     */
    public static boolean hasEventBeenPlayedThisGame(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        String raw = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (cardId.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records {@code cardId} as having been played as an Event card in this game.
     *
     * @param game   the current game instance, may be null
     * @param cardId the Event card ID, may be null
     */
    public static void recordEventPlayedThisGame(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank() || hasEventBeenPlayedThisGame(game, cardId)) {
            return;
        }
        String existing = game.view().optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        game.view().set(Attributes.EVENTS_PLAYED_THIS_GAME, existing.isBlank() ? cardId : existing + "," + cardId);
    }

    /**
     * Returns the number of {@code Gehenna} Event cards currently in play.
     *
     * @param game the current game instance, may be null
     * @return count of in-play Gehenna Event cards
     */
    public static int gehennaEventsInPlayCount(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay() && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    /**
     * Applies a {@code Master: Discipline} skill card to {@code vampire}, granting
     * {@link DisciplineLevel#INFERIOR} if absent or upgrading {@code INFERIOR} to
     * {@link DisciplineLevel#SUPERIOR}, and attaching {@code masterCard} to {@code vampire}.
     * Returns {@code false} without modifying state if {@code vampire} already possesses
     * {@code discipline} at {@code SUPERIOR}.
     *
     * @param game       the current game instance, may be null
     * @param vampire    the target vampire view, may be null
     * @param masterCard the Master: Discipline card view to attach, may be null
     * @param discipline 3-letter code or full discipline name, may be null
     * @return {@code true} if the skill card was applied, {@code false} if rejected
     */
    public static boolean applyDisciplineMaster(Game game, View vampire, View masterCard, String discipline) {
        if (game == null || vampire == null || masterCard == null || discipline == null || discipline.isBlank()) {
            return false;
        }
        if (!CardRequirements.canReceiveDisciplineMaster(discipline).test(game, vampire)) {
            return false;
        }
        String normalized = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        DisciplineLevel current = vampire.enumValue(normalized, DisciplineLevel.class).value();
        DisciplineLevel next = current == DisciplineLevel.INFERIOR
                ? DisciplineLevel.SUPERIOR
                : DisciplineLevel.INFERIOR;
        vampire.set(normalized, next.toString());
        masterCard.moveTo(Region.IN_PLAY);
        vampire.attachView(masterCard);
        vampire.reconcile();
        masterCard.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .ifPresent(PlayerView::reconcile);
        return true;
    }

    /**
     * Opens the optional {@link #RED_LIST_SEARCH_TROPHY} follow-up prompt when
     * {@code killer} (an in-play vampire) burns a {@code Red List} minion
     * {@code victim} and {@code killer}'s controller has at least one Master
     * {@code Trophy} card in their library, ash heap, or hand.
     *
     * @param game   the current game instance, may be null
     * @param killer the vampire that burned the Red List minion, may be null
     * @param victim the burned Red List minion, may be null
     * @return {@code true} if the Trophy search prompt was opened
     */
    public static boolean openRedListTrophySearchIfApplicable(Game game, View killer, View victim) {
        if (game == null || killer == null || victim == null
                || game.view().currentGameAction().isPresent()
                || !isVampire().test(game, killer)
                || !killer.isInPlay()
                || !CardRequirements.isRedList().test(game, victim)) {
            return false;
        }
        UUID ctrlId = killer.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return false;
        }
        PlayerView controller = game.view().player(ctrlId);
        if (controller.isOusted()) {
            return false;
        }
        boolean hasTrophy = game.views().anyMatch(v -> isEligibleRedListTrophyCard(v, ctrlId));
        if (!hasTrophy) {
            return false;
        }
        UUID promptId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, ctrlId)
                .attribute(Attributes.CONTROLLER, ctrlId)
                .attribute(Attributes.GAME_ACTION_ID, RED_LIST_SEARCH_TROPHY)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.RED_LIST_TROPHY_TARGET, killer.id());
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
        return true;
    }

    private static boolean isEligibleRedListTrophyCard(View v, UUID controllerId) {
        if (v == null || controllerId == null || !controllerId.equals(v.optionalId(Attributes.OWNER).orElse(null))) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (region == Region.LIBRARY || region == Region.ASH_HEAP || region == Region.HAND)
                && (v.optionalCard().map(Card::isTrophy).orElse(false)
                        || v.booleanValue(Card.TROPHY, false).value());
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for searching
     * library, ash heap, or hand for a Master {@code Trophy} card after burning a
     * Red List minion (accepting a Trophy card UUID or {@code "none"}/{@code "skip"}).
     *
     * @return the Red List Trophy search {@link GameActionDefinition}
     */
    public static GameActionDefinition redListSearchTrophy() {
        return GameActionDefinitionBuilder.create(RED_LIST_SEARCH_TROPHY)
                .name("Red List: Search for Trophy")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    String trimmed = valueStr.trim();
                    if ("none".equalsIgnoreCase(trimmed) || "skip".equalsIgnoreCase(trimmed)) {
                        return true;
                    }
                    try {
                        UUID cardId = UUID.fromString(trimmed);
                        UUID ctrlId = actionView.controllerId();
                        return actionView.game().views()
                                .filter(v -> cardId.equals(v.id()))
                                .findFirst()
                                .map(v -> isEligibleRedListTrophyCard(v, ctrlId))
                                .orElse(false);
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                })
                .evaluate((game, actionView) -> {
                    String raw = actionView.optionalString(Attributes.TARGET_CARD).orElse("none").trim();
                    if ("none".equalsIgnoreCase(raw) || "skip".equalsIgnoreCase(raw)) {
                        return;
                    }
                    UUID cardId = UUID.fromString(raw);
                    UUID killerId = actionView.optionalId(Attributes.RED_LIST_TROPHY_TARGET).orElse(null);
                    View trophy = game.views().filter(v -> cardId.equals(v.id())).findFirst().orElse(null);
                    View killer = killerId == null ? null
                            : game.views().filter(v -> killerId.equals(v.id())).findFirst().orElse(null);
                    if (trophy == null || killer == null || !killer.isInPlay()) {
                        return;
                    }
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    Region sourceRegion = trophy.optionalEnum(Attributes.REGION, Region.class, null);
                    trophy.set(Attributes.CONTROLLER, player.id());
                    trophy.moveTo(Region.IN_PLAY);
                    killer.attachView(trophy);
                    killer.reconcile();
                    player.reconcile();
                    if (sourceRegion == Region.LIBRARY) {
                        shuffleLibrary(player);
                    } else if (sourceRegion == Region.HAND) {
                        GameEventHandler.enqueueDrawToHandSize(game, player.id());
                    }
                    String trophyName = trophy.optionalCard().map(Card::name).orElse("Trophy");
                    String killerName = killer.optionalCard().map(Card::name).orElse("Vampire");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Attached Trophy " + trophyName + " to " + killerName);
                })
                .build();
    }

    private static String normalizedVampireBaseName(View vampire) {
        if (vampire == null) {
            return "";
        }
        String name = vampire.optionalCard().map(Card::name).orElse("");
        return name.replaceAll("\\s*\\(G\\d+(?:\\s+ADV)?\\)\\s*$", "")
                .replaceAll("\\s*\\(ADV\\)\\s*$", "")
                .trim();
    }

    private static boolean isMergePartnerPair(Game game, View incoming, View inPlay, Set<Region> allowedIncomingRegions) {
        if (game == null || incoming == null || inPlay == null || incoming.id().equals(inPlay.id())) {
            return false;
        }
        Region incomingRegion = incoming.optionalEnum(Attributes.REGION, Region.class, null);
        if (incomingRegion == null || !allowedIncomingRegions.contains(incomingRegion)) {
            return false;
        }
        Region inPlayRegion = inPlay.optionalEnum(Attributes.REGION, Region.class, null);
        if ((inPlayRegion != Region.READY && inPlayRegion != Region.TORPOR)
                || inPlay.isContested()
                || inPlay.optionalBoolean(Attributes.MERGED, false)) {
            return false;
        }
        UUID ctrlId = inPlay.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID incomingOwner = incoming.optionalId(Attributes.OWNER)
                .or(() -> incoming.optionalId(Attributes.CONTROLLER))
                .orElse(null);
        if (ctrlId == null || !ctrlId.equals(incomingOwner)) {
            return false;
        }
        if (!isVampire().test(game, incoming) || !isVampire().test(game, inPlay)) {
            return false;
        }
        boolean incAdv = CardRequirements.isAdvanced().test(game, incoming);
        boolean inPlayAdv = CardRequirements.isAdvanced().test(game, inPlay);
        if (incAdv == inPlayAdv) {
            return false;
        }
        String base1 = normalizedVampireBaseName(incoming);
        String base2 = normalizedVampireBaseName(inPlay);
        return !base1.isEmpty() && base1.equalsIgnoreCase(base2);
    }

    private static boolean isMergePartnerPair(Game game, View uncontrolled, View inPlay) {
        return isMergePartnerPair(game, uncontrolled, inPlay, Set.of(Region.UNCONTROLLED));
    }

    /**
     * Merges an in-play vampire {@code inPlay} with its base/advanced counterpart
     * {@code incoming} according to official VTES merging rules:
     * <ul>
     *   <li>The {@code Advanced} card always sits on top and applies in full (capacity,
     *       disciplines, clan, sect, title, traits, and abilities).</li>
     *   <li>The base card sits underneath ({@link Attributes#MERGED_CARD_ID} /
     *       {@link Attributes#MERGED_ENTITY_ID}) so its special text abilities still apply
     *       while its capacity, disciplines, sect, clan, and title are ignored.</li>
     *   <li>Blood counters on {@code incoming} are burned; existing blood on {@code inPlay}
     *       is retained (capped at the advanced card's capacity).</li>
     * </ul>
     *
     * @param game     the current game instance, must not be null
     * @param inPlay   the controlled in-play vampire view, must not be null
     * @param incoming the counterpart crypt card view being merged in, must not be null
     */
    public static void performVampireMerge(Game game, View inPlay, View incoming) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(inPlay, "inPlay vampire is null");
        Objects.requireNonNull(incoming, "incoming vampire is null");
        Card inPlayCard = inPlay.optionalCard().orElse(null);
        Card incomingCard = incoming.optionalCard().orElse(null);
        if (inPlayCard == null || incomingCard == null) {
            return;
        }
        boolean inPlayIsAdv = CardRequirements.isAdvanced().test(game, inPlay);
        Card advCard = inPlayIsAdv ? inPlayCard : incomingCard;
        Card baseCard = inPlayIsAdv ? incomingCard : inPlayCard;

        // Blood counters on the incoming card being merged are burned
        incoming.set(Attributes.BLOOD, 0);

        // Advanced card always applies in full on top; base card goes underneath
        if (!inPlayIsAdv) {
            inPlay.set(Attributes.CARD_ID, advCard.id());
            incoming.set(Attributes.CARD_ID, baseCard.id());
            int newCap = inPlay.integerValue(Attributes.CAPACITY, 0).value();
            if (newCap > 0 && inPlay.optionalInteger(Attributes.BLOOD, 0) > newCap) {
                inPlay.set(Attributes.BLOOD, newCap);
            }
        }
        inPlay.set(Attributes.MERGED, true);
        inPlay.set(Attributes.MERGED_CARD_ID, baseCard.id());
        inPlay.set(Attributes.MERGED_ENTITY_ID, incoming.id());
        incoming.moveTo(Region.REMOVED);
        game.checkTitleContest(inPlay);
        inPlay.reconcile();
        inPlay.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .ifPresent(PlayerView::reconcile);
    }

    private static void shuffleCrypt(PlayerView player) {
        if (player == null) {
            return;
        }
        player.reconcile();
        List<CardView> cryptCards = new ArrayList<>(player.crypt());
        if (cryptCards.size() > 1) {
            java.util.Collections.shuffle(cryptCards);
            for (int i = 0; i < cryptCards.size(); i++) {
                cryptCards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }

    /**
     * Resolves {@code Legacy} ({@code 101085}): unlocks the acting unmerged advanced
     * vampire, searches the acting Methuselah's crypt, uncontrolled region, and/or ash
     * heap for their base version, merges them if found, and shuffles the crypt afterward.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveLegacyAction(Game game, ActionView action) {
        resolveSearchAndMergeAction(game, action, Set.of(Region.CRYPT, Region.UNCONTROLLED, Region.ASH_HEAP));
    }

    /**
     * Resolves {@code Epiphany} ({@code 100655}): unlocks the acting unmerged base
     * vampire, searches the acting Methuselah's crypt, uncontrolled region, or ash
     * heap for their advanced version, merges them if found, and shuffles the crypt afterward.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveEpiphanyAction(Game game, ActionView action) {
        resolveSearchAndMergeAction(game, action, Set.of(Region.CRYPT, Region.UNCONTROLLED, Region.ASH_HEAP));
    }

    private static void resolveSearchAndMergeAction(Game game, ActionView action, Set<Region> searchRegions) {
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        PlayerView player = action.actingPlayer().orElse(null);
        if (actor == null || player == null) {
            return;
        }
        if (actor.isInPlay()) {
            actor.set(Attributes.LOCKED, false);
        }
        View partner = game.views()
                .filter(v -> isMergePartnerPair(game, v, actor, searchRegions))
                .findFirst()
                .orElse(null);
        if (partner != null) {
            performVampireMerge(game, actor, partner);
        }
        shuffleCrypt(player);
    }

    /**
     * Returns an argument definition selecting an unlocked, unmerged vampire controlled
     * by the active Methuselah (used by {@code Gift of Experience} {@code 100826}).
     *
     * @param argName argument key
     * @return entity choice argument
     */
    public static EntityChoiceArgument controlledUnlockedUnmergedVampireArgument(String argName) {
        return EntityChoiceArgument.builder(argName)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID ctrlId = actionView.controllerId();
                    return game.views()
                            .filter(v -> v.isInPlay()
                                    && !v.isContested()
                                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && isVampire().test(game, v)
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && !v.optionalBoolean(Attributes.MERGED, false))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Resolves {@code Gift of Experience} ({@code 100826}): locks the chosen unlocked
     * unmerged vampire, searches the controller's crypt for its counterpart (advanced
     * if base chosen, or base if advanced chosen), merges them if found, and shuffles
     * the crypt afterward.
     *
     * @param game       the current game instance
     * @param actionView the resolving master game action view
     */
    public static void resolveGiftOfExperience(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        PlayerView player = actionView.controller().as(PlayerView.class);
        UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
        View target = game.views().filter(v -> targetId.equals(v.id())).findFirst().orElse(null);
        if (target == null || !target.isInPlay()) {
            return;
        }
        target.set(Attributes.LOCKED, true);
        View partner = game.views()
                .filter(v -> isMergePartnerPair(game, v, target, Set.of(Region.CRYPT)))
                .findFirst()
                .orElse(null);
        if (partner != null) {
            performVampireMerge(game, target, partner);
        }
        shuffleCrypt(player);
    }

    /**
     * Creates the standard influence-phase {@link GameActionDefinition} for merging
     * a base and an {@code Advanced} version of the same vampire (one in play, one
     * in the uncontrolled region) at a cost of 4 transfers and 1 pool, placing the
     * advanced version on top, retaining the base version's special text, and burning
     * any blood on the uncontrolled copy.
     *
     * @return the vampire merge {@link GameActionDefinition}
     */
    public static GameActionDefinition mergeVampire() {
        return GameActionDefinitionBuilder.create(MERGE_VAMPIRE)
                .name("Merge Advanced Vampire")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        inRegion(Region.UNCONTROLLED),
                        hasTransfers(4),
                        canPayPool(1),
                        (game, subject) -> game != null && subject != null
                                && game.views().anyMatch(v -> isMergePartnerPair(game, subject, v))))
                .evaluate((game, actionView) -> {
                    View uncontrolled = requireUncontrolledSubject(actionView, "mergeVampire");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View inPlay = game.views()
                            .filter(v -> isMergePartnerPair(game, uncontrolled, v))
                            .findFirst()
                            .orElseThrow(() -> TraceContext.of(uncontrolled, "mergeVampire")
                                    .noSuchElement("No matching in-play vampire to merge with").build());
                    TraceContext.of(uncontrolled, "mergeVampire")
                            .require(() -> player.transfers() >= 4, "Need 4 transfers to merge")
                            .require(() -> player.pool() >= 1, "Need 1 pool to merge");
                    player.set(Attributes.TRANSFERS, player.transfers() - 4);
                    payPool(game, player, 1);
                    performVampireMerge(game, inPlay, uncontrolled);
                    String name = inPlay.optionalCard().map(Card::name).orElse("Vampire");
                    game.view().appendActionLogDetail(
                            actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "Merged " + name + " (spent 4 transfers and 1 pool)");
                })
                .build();
    }

    /**
     * Creates the definition for the standard influence-phase crypt draw action,
     * allowing the
     * active player to spend 4 transfers and 1 pool to draw one card from their
     * crypt into their
     * uncontrolled region.
     *
     * @return the {@link GameActionDefinition} for drawing a crypt card during
     *         influence phase
     */
    public static GameActionDefinition influenceDrawCrypt() {
        return GameActionDefinitionBuilder.create(INFLUENCE_DRAW_CRYPT)
                .name("Draw Crypt Card")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.INFLUENCE),
                        isActivePlayer(),
                        canPayPool(1),
                        hasTransfers(4),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, player.transfers() - 4);
                    payPool(game, player, 1);
                    player.drawCryptCard();
                })
                .build();
    }

    /**
     * Creates the definition for the Sabbat influence-phase action allowing a
     * ready Sabbat vampire without a Path of Enlightenment to burn 1 blood and
     * choose one of the four Sabbat Paths.
     *
     * @return the {@link GameActionDefinition} for choosing a Sabbat path
     */
    public static GameActionDefinition influenceChoosePath() {
        return GameActionDefinitionBuilder.create(INFLUENCE_CHOOSE_PATH)
                .name("Choose Path")
                .use()
                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                .usable(allOf(
                        inPhase(Phase.INFLUENCE),
                        inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer(),
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> {
                            if (subject == null) {
                                return false;
                            }
                            String path = subject.value(Card.PATH).value();
                            return path == null || path.isBlank();
                        }))
                .argument(OptionChoiceArgument.builder(
                                Attributes.CHOSEN_PATH, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("Caine", "Path of Caine"),
                                new ArgumentPromptSpec.OptionItem("Cathari", "Path of Cathari"),
                                new ArgumentPromptSpec.OptionItem("Death and the Soul", "Path of Death and the Soul"),
                                new ArgumentPromptSpec.OptionItem(
                                        "Power and the Inner Voice", "Path of Power and the Inner Voice")))
                        .build())
                .evaluate((game, actionView) -> actionView.subject().ifPresent(subject -> {
                    String chosenPath = actionView.mandatoryString(Attributes.CHOSEN_PATH);
                    payBlood(subject, 1);
                    subject.set(Card.PATH, chosenPath);
                }))
                .build();
    }

    private static BiPredicate<GameActionView, String> torporVampireArgumentValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && inRegion(Region.TORPOR).test(actionView.game(), target)
                        && !hasHostageCounters(target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns {@code true} if the entity referenced by {@code attributeName} on
     * {@code action} has a {@link Attributes#CONTROLLER} different from the acting
     * player's ID.
     *
     * @param game          the game instance, may be {@code null}
     * @param action        the action view, may be {@code null}
     * @param attributeName attribute holding the target entity UUID
     * @return {@code true} if the target is controlled by another player
     */
    public static boolean isTargetControlledByOtherPlayer(Game game, ActionView action, String attributeName) {
        if (game == null || action == null || attributeName == null) {
            return false;
        }
        UUID actorController = action.actingPlayerId();
        Optional<UUID> targetId = action.optionalId(attributeName);
        if (targetId.isEmpty()) {
            return false;
        }
        return game.views()
                .filter(v -> targetId.get().equals(v.id()))
                .findFirst()
                .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                .map(targetController -> !targetController.equals(actorController))
                .orElse(false);
    }

    private static void resolveHuntAction(Game game, ActionView action) {
        if (action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        action.actingMinion().ifPresent(actor -> {
            int amount = action.huntAmount();
            if (amount > 0) {
                actor.set(Attributes.BLOOD, actor.optionalInteger(Attributes.BLOOD, 0) + amount);
                if (game != null) {
                    String actorName = actor.optionalCard().map(Card::name).orElse("Minion");
                    game.view().appendCurrentActionLogDetail(actorName + " gained " + amount + " blood (hunt)");
                }
                if (!actor.isContested()
                        && "200156".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
                    actor.set(Attributes.AZRAEL_HUNT_REDIRECT_READY, true);
                }
            }
            if (!actor.isContested()
                    && actor.integerValue(Attributes.SKIP_UNLOCK_AFTER_HUNT, 0).value() > 0) {
                actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
            }
            for (View attached : List.copyOf(actor.attachedViews())) {
                if ("102238".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                        && attached.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                        && attached instanceof CardView cv) {
                    cv.set(Attributes.ATTACHED_TO, (UUID) null);
                    cv.set(Attributes.COAGULANT_PENALTY, false);
                    cv.moveTo(Region.ASH_HEAP);
                }
            }
            if (game != null && hasSect(Sect.ANARCH).test(game, actor)) {
                UUID controllerId = actor.controllerId();
                game.views()
                        .filter(CardView.class::isInstance)
                        .map(CardView.class::cast)
                        .filter(c -> c.isInPlay()
                                && !c.isContested()
                                && !c.optionalBoolean(Attributes.LOCKED, false)
                                && controllerId.equals(c.controllerId())
                                && "100052".equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .ifPresent(press -> openFollowUpPrompt(
                                game,
                                ANARCH_FREE_PRESS_HUNT,
                                controllerId,
                                controllerId,
                                action.id(),
                                Map.of(
                                        Attributes.TARGET_CARD, press.id().toString(),
                                        Attributes.TARGET_MINION, actor.id().toString())));
            }
        });
    }

    /**
     * Computes the effective blood cost to rescue {@code target} (performed by
     * {@code actor}),
     * starting from {@link #DEFAULT_RESCUE_BLOOD_COST} (2) and applying
     * {@link Attributes#RESCUE_COST_MODIFIER}
     * on {@code actor} and (if distinct) {@code target}, floored at {@code 0}.
     *
     * @param game   the current game instance
     * @param actor  the acting vampire view, may be {@code null}
     * @param target the rescued vampire view, may be {@code null}
     * @return non-negative effective blood cost
     */
    public static int effectiveRescueCost(Game game, View actor, View target) {
        int cost = DEFAULT_RESCUE_BLOOD_COST;
        if (actor != null) {
            cost += actor.integerValue(Attributes.RESCUE_COST_MODIFIER, 0).value();
            if (target != null
                    && hasAttachedCard(actor, ARCHETYPE_SAULOTS_HEALING_TOUCH)
                    && !hasClan("Tremere").test(game, target)) {
                cost -= 2;
            }
            // Adelino Da Silva (201635): rescuing an older vampire from torpor costs -2 blood
            if (target != null
                    && !actor.isContested()
                    && "201635".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && target.integerValue(Attributes.CAPACITY, 0).value()
                            > actor.integerValue(Attributes.CAPACITY, 0).value()) {
                cost -= 2;
            }
        }
        if (target != null && (actor == null || !target.id().equals(actor.id()))) {
            cost += target.integerValue(Attributes.RESCUE_COST_MODIFIER, 0).value();
        }
        return Math.max(0, cost);
    }

    /**
     * Returns {@code true} if {@code minion} has an uncontested
     * {@link Region#IN_PLAY} attached card matching {@code cardId}.
     *
     * @param minion the host view, may be {@code null}
     * @param cardId card ID to check, must not be null
     * @return {@code true} if such an attached card is present
     */
    public static boolean hasAttachedCard(View minion, String cardId) {
        if (minion == null || cardId == null || !minion.isInPlay()) {
            return false;
        }
        return minion.attachedViews().stream()
                .anyMatch(v -> v.isInPlay() && !v.isContested()
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Moves a rescued vampire from torpor to {@link Region#READY} and reconciles its controller.
     *
     * @param game   the current game instance
     * @param target the rescued vampire view
     */
    public static void moveRescuedVampireToReady(Game game, View target) {
        target.moveTo(Region.READY);
        target.optionalId(Attributes.CONTROLLER).ifPresent(ctrlId -> game.views()
                .filter(v -> ctrlId.equals(v.id()))
                .filter(PlayerView.class::isInstance)
                .findFirst()
                .ifPresent(View::reconcile));
    }

    private static void completeRescueToReady(Game game, View actor, View target) {
        moveRescuedVampireToReady(game, target);
        if (actor != null
                && hasAttachedCard(actor, ARCHETYPE_SAULOTS_HEALING_TOUCH)
                && !hasClan("Tremere").test(game, target)) {
            gainBloodCapped(target, 1);
        }
        if (actor != null && target != null
                && target.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                && actor.integerValue(Attributes.CAPACITY, 0).value()
                        > target.integerValue(Attributes.CAPACITY, 0).value()) {
            target.set(Attributes.CLOT_COUNTERS, 0);
        }
        if (game != null && target != null) {
            String targetName = target.optionalCard().map(Card::name).orElse("Vampire");
            game.view().appendCurrentActionLogDetail(targetName + " rescued to ready");
        }
    }

    private static void resolveRescueAction(Game game, ActionView action) {
        Optional<View> actorOpt = action.actingMinion();
        Optional<View> targetOpt = action.targetMinion();
        if (actorOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        View target = targetOpt.get();
        if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
            return;
        }
        int cost = effectiveRescueCost(game, actor, target);
        if (cost == 0) {
            completeRescueToReady(game, actor, target);
            return;
        }
        int actorBlood = actor.optionalInteger(Attributes.BLOOD, 0);
        int targetBlood = target.optionalInteger(Attributes.BLOOD, 0);
        if (actorBlood + targetBlood < cost) {
            return;
        }
        int minActorPay = Math.max(0, cost - targetBlood);
        int maxActorPay = Math.min(cost, actorBlood);
        Optional<Integer> chosenActorPay = action.optionalInteger(Attributes.RESCUE_ACTOR_BLOOD);
        if (chosenActorPay.isPresent()) {
            int actorPay = Math.max(minActorPay, Math.min(maxActorPay, chosenActorPay.get()));
            int targetPay = cost - actorPay;
            if (actorPay > 0) {
                actor.set(Attributes.BLOOD, actorBlood - actorPay);
            }
            if (targetPay > 0) {
                target.set(Attributes.BLOOD, targetBlood - targetPay);
            }
            completeRescueToReady(game, actor, target);
            return;
        }
        if (minActorPay == maxActorPay) {
            int actorPay = minActorPay;
            int targetPay = cost - actorPay;
            if (actorPay > 0) {
                actor.set(Attributes.BLOOD, actorBlood - actorPay);
            }
            if (targetPay > 0) {
                target.set(Attributes.BLOOD, targetBlood - targetPay);
            }
            completeRescueToReady(game, actor, target);
            return;
        }

        UUID promptId = UUID.randomUUID();
        UUID actingPlayerId = action.actingPlayerId();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, actingPlayerId)
                .attribute(Attributes.CONTROLLER, actingPlayerId)
                .attribute(Attributes.GAME_ACTION_ID, RESCUE_PAY_SPLIT)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.ACTION, action.id())
                .attribute(Attributes.ACTING_MINION, actor.id())
                .attribute(Attributes.TARGET_MINION, target.id())
                .attribute(Attributes.AMOUNT, Integer.toString(cost));
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
    }

    private static void resolveRescueSelfAction(Game game, ActionView action) {
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        if (actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
            return;
        }
        int cost = effectiveRescueCost(game, actor, actor);
        int blood = actor.optionalInteger(Attributes.BLOOD, 0);
        if (blood < cost) {
            return;
        }
        if (cost > 0) {
            actor.set(Attributes.BLOOD, blood - cost);
        }
        moveRescuedVampireToReady(game, actor);
    }

    /**
     * Handles post-block diablerie choice when a self-rescue from torpor is
     * blocked.
     *
     * @param game    the current game instance
     * @param action  the blocked self-rescue action
     * @param blocker the blocking minion view, may be {@code null}
     * @return {@code true} if an interactive diablerie choice prompt was opened for
     *         the blocker's controller
     */
    public static boolean handleBlockedSelfRescue(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null
                || !isVampire().test(game, blocker)
                || CardRequirements.isBloodCursed().test(game, blocker)) {
            return false;
        }
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return false;
        }
        View victim = actorOpt.get();
        if (!isVampire().test(game, victim)
                || victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
            return false;
        }
        UUID blockerControllerId = blocker.optionalId(Attributes.CONTROLLER).orElse(null);
        if (blockerControllerId == null) {
            return false;
        }
        UUID promptId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, blockerControllerId)
                .attribute(Attributes.CONTROLLER, blockerControllerId)
                .attribute(Attributes.GAME_ACTION_ID, SELF_RESCUE_BLOCKED_DIABLERIE)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.ACTION, action.id())
                .attribute(Attributes.ACTING_MINION, blocker.id())
                .attribute(Attributes.TARGET_MINION, victim.id());
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
        return true;
    }

    /**
     * Starts a standalone Blood Hunt referendum targeting {@code diablerist}.
     *
     * @param game            the current game instance
     * @param diablerist      the vampire who committed diablerie
     * @param callingPlayerId the controller of {@code diablerist} who holds initial
     *                        referendum impulse
     * @return the created {@link ReferendumView}
     */
    public static ReferendumView startBloodHuntReferendum(Game game, View diablerist, UUID callingPlayerId) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(diablerist, "Diablerist is null");
        Objects.requireNonNull(callingPlayerId, "CallingPlayerId is null");
        ReferendumView referendum = ReferendumView.builder(game)
                .referendumDefinitionId(BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(callingPlayerId)
                .callingMinionId(diablerist.id())
                .argument(Attributes.TARGET_MINION, diablerist.id().toString())
                .build();
        referendum.setBloodHunt(true);
        game.view().set(Attributes.CURRENT_REFERENDUM, referendum.id());
        referendum.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        referendum.set(Attributes.IMPULSE_PLAYER, callingPlayerId);
        referendum.set(Attributes.CONSECUTIVE_PASSES, 0);
        game.view().setWindow(GameWindow.REFERENDUM_PRE_POLLING);
        return referendum;
    }

    /**
     * Creates the {@link ReferendumDefinition} for a Blood Hunt referendum
     * triggered by diablerie.
     *
     * @return the Blood Hunt {@link ReferendumDefinition}
     */
    public static ReferendumDefinition bloodHuntReferendumDefinition() {
        return ReferendumDefinition.builder(BLOOD_HUNT_REFERENDUM)
                .resolvePassed((game, referendum) -> referendum.targetMinion()
                        .filter(View::isInPlay)
                        .ifPresent(diablerist -> {
                            boolean deferForLayLow = hasSect(Sect.ANARCH).test(game, diablerist)
                                    && diablerist.optionalInteger(Attributes.BLOOD, 0) >= 1
                                    && diablerist.optionalId(Attributes.CONTROLLER)
                                            .map(ctrlId -> resolvePlayerView(game, ctrlId))
                                            .filter(p -> p != null && !p.isOusted())
                                            .map(p -> p.hand().stream().anyMatch(
                                                    c -> "101075".equals(c.optionalString(Attributes.CARD_ID).orElse(null))))
                                            .orElse(false);
                            if (deferForLayLow) {
                                referendum.set(Attributes.BLOOD_HUNT_BURN_PENDING, true);
                            } else {
                                diablerist.burn(Region.ASH_HEAP);
                            }
                        }))
                .build();
    }

    /**
     * Tests whether {@code cardView} represents a Discipline master card.
     *
     * @param cardView candidate card view, may be {@code null}
     * @return {@code true} if {@code cardView} is a Discipline master card
     */
    public static boolean isDisciplineCard(View cardView) {
        return cardView != null
                && cardView.optionalCard()
                        .map(c -> Boolean.parseBoolean(c.get(Attributes.DISCIPLINE_CARD)))
                        .orElse(false);
    }

    private static void shuffleLibrary(PlayerView player) {
        if (player == null) {
            return;
        }
        List<CardView> remaining = new ArrayList<>(player.library());
        java.util.Collections.shuffle(remaining);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    /**
     * Resolves an in-combat diablerie replacement effect (such as {@code Amaranth}),
     * canceling the victim's pending torpor transition, transferring its blood and
     * equipment to {@code diablerist}, burning {@code victim} to the Ash Heap, and
     * scheduling a Blood Hunt referendum on {@code diablerist} after combat ends.
     *
     * @param game       the current game instance, may be {@code null}
     * @param combat     the active combat view, may be {@code null}
     * @param diablerist the vampire committing diablerie, may be {@code null}
     * @param victim     the opposing vampire going to torpor, may be {@code null}
     */
    public static void performCombatDiablerie(Game game, CombatView combat, View diablerist, View victim) {
        if (game == null || combat == null || diablerist == null || victim == null) {
            return;
        }
        if (!combat.isGoingToTorpor(victim.id())
                || hasHostageCounters(victim)
                || CardRequirements.isBloodCursed().test(game, diablerist)) {
            return;
        }
        combat.recordPendingRegionChange(new net.vekn.vtes.effects.PendingRegionChange(
                victim.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
        executeDiablerieCore(game, diablerist, victim, false);
        UUID diableristCtrlId = diablerist.optionalId(Attributes.CONTROLLER).orElse(null);
        boolean hasArchon = diablerist.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "100084".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasArchon
                && !diablerist.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()
                && diablerist.isInPlay()
                && diableristCtrlId != null) {
            combat.set(Attributes.AMARANTH_BLOOD_HUNT_DIABLERIST, diablerist.id());
        }
    }

    private static void completeDiablerie(Game game, View diablerist, View victim) {
        if (game == null || diablerist == null || victim == null) {
            return;
        }
        ActionView activeAction = game.view().currentAction().orElse(null);
        if (activeAction != null && activeAction.optionalBoolean(Attributes.DIABLERIE_CANCELED, false)) {
            return;
        }
        if (victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                || hasHostageCounters(victim)) {
            return;
        }
        executeDiablerieCore(game, diablerist, victim, true);
        if (activeAction != null
                && activeAction.optionalBoolean(Attributes.BURN_DIABLERIST_ON_SUCCESS, false)
                && diablerist.isInPlay()) {
            burnPermanentToAshHeap(game, diablerist);
            game.reconcile();
        }
    }

    private static void executeDiablerieCore(Game game, View diablerist, View victim, boolean startBloodHuntNow) {
        int victimBlood = victim.optionalInteger(Attributes.BLOOD, 0);
        if (victimBlood > 0) {
            game.view().currentAction().ifPresent(activeAction -> {
                for (ActionEffectView eff : activeAction.attachedEffects()) {
                    if ("101642".equals(eff.optionalCardId().orElse(null))) {
                        UUID beneficiaryPlayerId = eff.effectPlayerId().orElse(activeAction.actingPlayerId());
                        game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && beneficiaryPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, v))
                                .forEach(v -> v.set(Attributes.BLOOD,
                                        v.optionalInteger(Attributes.BLOOD, 0) + victimBlood));
                    }
                }
            });
            diablerist.set(Attributes.BLOOD, diablerist.optionalInteger(Attributes.BLOOD, 0) + victimBlood);
            victim.set(Attributes.BLOOD, 0);
        }
        UUID diableristCtrlId = diablerist.optionalId(Attributes.CONTROLLER).orElse(null);
        for (View attached : List.copyOf(victim.attachedViews())) {
            boolean isEquipment = attached.optionalCard()
                    .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false);
            boolean isRegentForSabbat = "101587".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                    && hasSect(Sect.SABBAT).test(game, diablerist);
            if (isEquipment || isRegentForSabbat) {
                victim.detachView(attached);
                if (diableristCtrlId != null) {
                    attached.set(Attributes.CONTROLLER, diableristCtrlId);
                }
                diablerist.attachView(attached);
                game.checkContest(attached);
            }
        }
        UUID victimPrevCtrlId = victim.optionalId(Attributes.CONTROLLER).orElse(null);
        int victimCapacity = victim.integerValue(Attributes.CAPACITY, 0).value();
        // Smudge the Ignored (201301): after diablerizing an older vampire for the first time, +1 strength
        if (!diablerist.isContested()
                && "201301".equals(diablerist.optionalString(Attributes.CARD_ID).orElse(null))
                && victimCapacity > diablerist.integerValue(Attributes.CAPACITY, 0).value()) {
            diablerist.set(Attributes.SMUDGE_DIABLERIE_BONUS, true);
        }
        game.view().currentAction().ifPresent(activeAction -> {
            activeAction.set(Attributes.BURNED_MINION_ID, victim.id());
            if (victimPrevCtrlId != null) {
                activeAction.set(Attributes.BURNED_MINION_CONTROLLER, victimPrevCtrlId);
            }
            activeAction.set(Attributes.BURNED_MINION_CAPACITY, victimCapacity);
            activeAction.set(Attributes.BURNED_MINION_IS_VAMPIRE, true);
            activeAction.set(Attributes.BURNED_BY_MINION, diablerist.id());
            activeAction.set(Attributes.DIABLERIZED_CAPACITY, victimCapacity);
        });
        game.view().currentCombat().ifPresent(activeCombat -> {
            activeCombat.set(Attributes.BURNED_MINION_ID, victim.id());
            if (victimPrevCtrlId != null) {
                activeCombat.set(Attributes.BURNED_MINION_CONTROLLER, victimPrevCtrlId);
            }
            activeCombat.set(Attributes.BURNED_MINION_CAPACITY, victimCapacity);
            activeCombat.set(Attributes.BURNED_MINION_IS_VAMPIRE, true);
            activeCombat.set(Attributes.BURNED_BY_MINION, diablerist.id());
            activeCombat.set(Attributes.DIABLERIZED_CAPACITY, victimCapacity);
        });
        victim.burn(Region.ASH_HEAP);
        String diableristName = diablerist.optionalCard().map(Card::name).orElse("Vampire");
        String victimName = victim.optionalCard().map(Card::name).orElse("Vampire");
        String bloodSuffix = victimBlood > 0 ? " (+" + victimBlood + " blood)" : "";
        game.view().appendCurrentActionLogDetail(diableristName + " diablerized " + victimName + bloodSuffix);
        diablerist.reconcile();
        if (diableristCtrlId != null) {
            PlayerView ctrlPlayer = resolvePlayerView(game, diableristCtrlId);
            if (ctrlPlayer != null) {
                ctrlPlayer.reconcile();
            }
        }
        if (startBloodHuntNow) {
            boolean harlanNoBloodHunt = !victim.isContested()
                    && "200570".equals(victim.optionalString(Attributes.CARD_ID).orElse(null));
            boolean hasArchon = diablerist.attachedViews().stream()
                    .anyMatch(att -> att.isInPlay()
                            && !att.isContested()
                            && "100084".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!harlanNoBloodHunt
                    && !hasArchon
                    && !diablerist.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()
                    && diablerist.isInPlay()
                    && diableristCtrlId != null) {
                startBloodHuntReferendum(game, diablerist, diableristCtrlId);
            }
        }
        openRedListTrophySearchIfApplicable(game, diablerist, victim);
    }

    private static void resolveDiablerieAction(Game game, ActionView action) {
        Optional<View> targetOpt = action.targetMinion();
        Optional<View> actorOpt = action.actingMinion();
        if (targetOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View target = targetOpt.get();
        View actor = actorOpt.get();
        if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR) {
            return;
        }
        int victimCapacity = target.integerValue(Attributes.CAPACITY, 0).value();
        int actorCapacity = actor.integerValue(Attributes.CAPACITY, 0).value();
        if (victimCapacity > actorCapacity
                && !action.optionalBoolean(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, false)) {
            boolean hasDisciplineInLibrary = action.actingPlayer()
                    .map(player -> player.library().stream().anyMatch(StandardGameActions::isDisciplineCard))
                    .orElse(false);
            if (hasDisciplineInLibrary) {
                UUID promptId = UUID.randomUUID();
                UUID actingPlayerId = action.actingPlayerId();
                Entity.Builder builder = Entity.builder()
                        .id(promptId)
                        .type(EntityType.GAME_ACTION)
                        .attribute(Attributes.OWNER, actingPlayerId)
                        .attribute(Attributes.CONTROLLER, actingPlayerId)
                        .attribute(Attributes.GAME_ACTION_ID, DIABLERIE_SEARCH_DISCIPLINE)
                        .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                        .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                        .attribute(Attributes.ACTION, action.id())
                        .attribute(Attributes.ACTING_MINION, actor.id())
                        .attribute(Attributes.TARGET_MINION, target.id());
                game.view().optionalId(Attributes.GAME_ACTION)
                        .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));
                game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                        .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
                game.registerEntity(builder.build());
                game.view().set(Attributes.GAME_ACTION, promptId);
                GameActionView promptView = game.getView(promptId, GameActionView.class);
                promptView.initGameAction();
                game.view().recordActionLog(promptView);
                return;
            }
        }
        completeDiablerie(game, actor, target);
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard bleed action.
     *
     * @return the {@link ActionDefinition} for bleeding
     */
    public static ActionDefinition bleedActionDefinition() {
        return ActionDefinition.builder(BLEED)
                .bleed()
                .directed(true)
                .resolveAction(StandardGameActions::resolveBleedAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard hunt action (+1
     * stealth, undirected).
     *
     * @return the {@link ActionDefinition} for hunting
     */
    public static ActionDefinition huntActionDefinition() {
        return ActionDefinition.builder(HUNT)
                .hunt()
                .resolveAction((game, action) -> resolveHuntAction(game, action))
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard Go Anarch action
     * (+1 stealth, undirected, base cost 2 blood; changes the acting vampire's sect
     * to {@link Sect#ANARCH}).
     *
     * @return the {@link ActionDefinition} for Go Anarch
     */
    public static ActionDefinition goAnarchActionDefinition() {
        return ActionDefinition.builder(GO_ANARCH)
                .baseStealth(1)
                .directed(false)
                .variableBloodCost((game, action) -> 2)
                .resolveAction(StandardGameActions::resolveGoAnarchAction)
                .build();
    }

    private static void resolveGoAnarchAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.actingMinion()
                .filter(View::isInPlay)
                .ifPresent(actor -> {
                    actor.set(Attributes.SECT, Sect.ANARCH.name());
                    String actorName = actor.optionalCard().map(Card::name).orElse("Vampire");
                    game.view().appendCurrentActionLogDetail(actorName + " became an Anarch");
                    game.reconcile();
                });
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard rescue action
     * from torpor.
     *
     * @return the {@link ActionDefinition} for rescuing a vampire from torpor
     */
    public static ActionDefinition rescueActionDefinition() {
        return ActionDefinition.builder(RESCUE)
                .rescue()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .resolveAction(StandardGameActions::resolveRescueAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for rescuing oneself from
     * torpor.
     *
     * @return the {@link ActionDefinition} for self-rescue from torpor
     */
    public static ActionDefinition rescueSelfActionDefinition() {
        return ActionDefinition.builder(RESCUE_SELF)
                .rescue()
                .directed(false)
                .requiredActorRegion(Region.TORPOR)
                .skipsCombatOnBlock(true)
                .resolveAction(StandardGameActions::resolveRescueSelfAction)
                .build();
    }

    /**
     * Creates the ongoing {@link ActionDefinition} for the standard diablerie
     * action in torpor.
     *
     * @return the {@link ActionDefinition} for committing diablerie
     */
    public static ActionDefinition diablerieActionDefinition() {
        return ActionDefinition.builder(DIABLERIE)
                .diablerie()
                .directed((game, action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION))
                .baseStealth((game,
                        action) -> isTargetControlledByOtherPlayer(game, action, Attributes.TARGET_MINION) ? 0 : 1)
                .resolveAction(StandardGameActions::resolveDiablerieAction)
                .build();
    }

    /**
     * Resolves a bleed action against the target Methuselah, deducting
     * {@link ActionView#bleedAmount()}
     * pool (floored at {@code 0} bleed); any resulting oust is processed
     * asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing bleed action view, may be {@code null}
     * @return the positive bleed amount resolved against the target, or {@code 0}
     *         if none
     */
    public static int resolveBleedAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return 0;
        }
        if (action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
            return 0;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer();
        if (targetOpt.isEmpty() || targetOpt.get().isOusted()) {
            return 0;
        }
        PlayerView target = targetOpt.get();
        int amount = action.bleedAmount();
        if (amount <= 0) {
            return 0;
        }
        View spyingMission = action.actingMinion()
                .flatMap(actor -> actor.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isContested()
                                && "101857".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                && target.id().equals(att.optionalId(Attributes.TARGET_PLAYER).orElse(null)))
                        .findFirst())
                .orElse(null);
        if (spyingMission != null) {
            burnPermanentToAshHeap(game, spyingMission);
            amount += 2;
        }
        int targetPoolBefore = target.pool();
        payPool(game, target, amount);
        int poolLost = Math.min(targetPoolBefore, amount);
        if (poolLost > 0) {
            action.actingMinion()
                    .filter(actor -> CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasClan("Banu Haqim").test(game, actor))
                    .ifPresent(actor -> {
                        UUID ctrlId = actor.controllerId();
                        game.views()
                                .filter(v -> v.isInPlay()
                                        && !v.isContested()
                                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && "100037".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .forEach(alamut -> alamut.set(
                                        Attributes.COUNTERS,
                                        alamut.optionalInteger(Attributes.COUNTERS, 0) + poolLost));
                    });
        }
        action.set(Attributes.RESOLVED_BLEED_AMOUNT, amount);
        game.view().appendCurrentActionLogDetail(
                target.optionalString(Attributes.PLAYER_NAME).orElse("Target")
                        + " lost " + amount + " pool (bleed)");
        action.actingPlayer()
                .filter(actor -> !actor.isOusted())
                .ifPresent(actor -> {
                    if (action.optionalBoolean(Attributes.BURN_EDGE_ON_GAIN_THIS_ACTION, false)) {
                        game.view().clearEdge();
                    } else {
                        game.view().setEdgeHolder(actor.id());
                    }
                });
        return amount;
    }

    /**
     * Creates the definition for the standard Edge unlock-phase action granting
     * {@code +1} pool
     * to the active Methuselah once during their unlock phase without burning The
     * Edge.
     *
     * @return the {@link GameActionDefinition} for claiming The Edge unlock-phase
     *         pool
     */
    public static GameActionDefinition edgeUnlockPool() {
        return GameActionDefinitionBuilder.create(EDGE_UNLOCK_POOL)
                .name("Edge Unlock Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.UNLOCK),
                        isActivePlayer(),
                        controlsEdge(),
                        (game, subject) -> game != null && !game.view().isEdgeUnlockUsed()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    if (!game.view().hasEdge(player.id()) || game.view().isEdgeUnlockUsed()) {
                        return;
                    }
                    game.view().set(Attributes.EDGE_UNLOCK_USED, true);
                    player.set(Attributes.POOL, player.pool() + 1);
                })
                .build();
    }

    /**
     * Creates the definition for the standard end-phase action enabling the active
     * Methuselah to advance out of the current phase when no blocking windows or
     * mandatory game actions remain unresolved.
     *
     * @return the {@link GameActionDefinition} for ending the current phase
     */
    public static GameActionDefinition endPhase() {
        return GameActionDefinitionBuilder.create(END_PHASE)
                .name("End Phase")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().canEndCurrentPhase()))
                .evaluate((game, actionView) -> game.queue().push(Events.switchPhase()))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a vampire to pay the
     * required
     * blood cost to continue contesting its title against another contender.
     *
     * @return the {@link GameActionDefinition} for paying a title contest
     */
    public static GameActionDefinition payTitleContest() {
        return GameActionDefinitionBuilder.create(PAY_TITLE_CONTEST)
                .name("Pay Title Contest")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> isUnresolvedTitleContestDuringUnlock(game, subject)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= game.titleContestBloodCost(subject))
                .mandatory(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vampire -> {
                    int cost = game.titleContestBloodCost(vampire);
                    int currentBlood = vampire.optionalInteger(Attributes.BLOOD, 0);
                    vampire.set(Attributes.BLOOD, Math.max(0, currentBlood - cost));
                    vampire.set(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a vampire to yield a
     * contested
     * title, permanently losing the title and its benefits.
     *
     * @return the {@link GameActionDefinition} for yielding a contested title
     */
    public static GameActionDefinition yieldTitleContest() {
        return GameActionDefinitionBuilder.create(YIELD_TITLE_CONTEST)
                .name("Yield Contested Title")
                .use()
                .assignable(isVampire())
                .usable(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .mandatory(StandardGameActions::isUnresolvedTitleContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vampire -> {
                    vampire.set(Attributes.TITLE, "");
                    vampire.set(Attributes.CITY, "");
                    vampire.set(Attributes.CONTESTED_TITLE, false);
                    vampire.set(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    private static boolean isUnresolvedTitleContestDuringUnlock(Game game, View subject) {
        return game != null
                && subject != null
                && game.view().phase() == Phase.UNLOCK
                && isActivePlayer().test(game, subject)
                && subject.isInPlay()
                && !subject.isAnyContested()
                && subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !subject.optionalBoolean(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, false)
                && game.hasOtherTitleContender(subject);
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a controller to pay 1
     * pool
     * to continue contesting a unique permanent against another contender.
     *
     * @return the {@link GameActionDefinition} for paying a permanent contest
     */
    public static GameActionDefinition payPermanentContest() {
        return GameActionDefinitionBuilder.create(PAY_PERMANENT_CONTEST)
                .name("Pay Contest")
                .use()
                .assignable((game, subject) -> subject != null && subject.isAnyContested())
                .usable((game, subject) -> isUnresolvedPermanentContestDuringUnlock(game, subject)
                        && canPayPool(1).test(game, subject))
                .mandatory(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(perm -> {
                    PlayerView controller = game.getView(perm.controllerId(), PlayerView.class);
                    controller.set(Attributes.POOL, Math.max(0, controller.pool() - 1));
                    perm.set(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, true);
                }))
                .build();
    }

    /**
     * Creates the mandatory unlock-phase game action allowing a controller to yield
     * a
     * contested unique permanent, moving it directly to its owner's ash heap.
     *
     * @return the {@link GameActionDefinition} for yielding a permanent contest
     */
    public static GameActionDefinition yieldPermanentContest() {
        return GameActionDefinitionBuilder.create(YIELD_PERMANENT_CONTEST)
                .name("Yield Contest")
                .use()
                .assignable((game, subject) -> subject != null && subject.isAnyContested())
                .usable(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .mandatory(StandardGameActions::isUnresolvedPermanentContestDuringUnlock)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(perm -> {
                    UUID ownerId = perm.ownerId();
                    UUID controllerId = perm.controllerId();
                    perm.attachedToId()
                            .map(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst().orElse(null))
                            .ifPresent(host -> host.detachView(perm));
                    for (View attached : new ArrayList<>(perm.attachedViews())) {
                        perm.detachView(attached);
                        attached.set(Attributes.CONTESTED_IN_PLAY, false);
                        attached.set(Attributes.LOCKED, false);
                        attached.moveTo(Region.ASH_HEAP);
                        PlayerView attachedOwner = resolvePlayerView(game, attached.ownerId());
                        if (attachedOwner != null) {
                            attachedOwner.reconcile();
                        }
                    }
                    perm.set(Attributes.CONTESTED_IN_PLAY, false);
                    perm.set(Attributes.PRE_CONTEST_REGION, (String) null);
                    perm.set(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, (String) null);
                    perm.set(Attributes.LOCKED, false);
                    perm.set(Attributes.CONTESTED_TITLE, false);
                    perm.moveTo(Region.ASH_HEAP);
                    PlayerView owner = resolvePlayerView(game, ownerId);
                    if (owner != null) {
                        owner.reconcile();
                    }
                    PlayerView controller = resolvePlayerView(game, controllerId);
                    if (controller != null && !controller.id().equals(ownerId)) {
                        controller.reconcile();
                    }
                }))
                .build();
    }

    private static boolean isUnresolvedPermanentContestDuringUnlock(Game game, View subject) {
        return game != null
                && subject != null
                && game.view().phase() == Phase.UNLOCK
                && isActivePlayer().test(game, subject)
                && subject.isAnyContested()
                && !subject.optionalBoolean(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, false)
                && game.hasOtherPermanentContender(subject);
    }

    /**
     * Creates the definition for the standard pass-cancel-priority action enabling
     * the
     * Methuselah who holds priority during {@link GameWindow#CANCEL_WINDOW} to pass
     * priority to the next Methuselah in cancel order (or close the cancel window
     * when all
     * eligible players have passed).
     *
     * @return the {@link GameActionDefinition} for passing cancel priority
     */
    public static GameActionDefinition passCancelPriority() {
        return GameActionDefinitionBuilder.create(PASS_CANCEL_PRIORITY)
                .name("Pass Cancel Priority")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> game != null && game.view().currentGameAction()
                                .filter(ga -> ga.currentArgumentName().isEmpty())
                                .isPresent()))
                .evaluate((game, actionView) -> game.queue()
                        .pushFirst(Events.passCancelPriority(actionView.controllerId())))
                .build();
    }

    private static OptionChoiceArgument voteSideArgument() {
        return OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                        new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                .build();
    }

    private static int maxAvailableVotesForSubject(Game game, ReferendumView referendum, View subject) {
        if (game == null || referendum == null || subject == null) {
            return 0;
        }
        if (subject instanceof PlayerView player) {
            int playerVotes = referendum.availableVotesForPlayer(player);
            if (playerVotes > 0) {
                return playerVotes;
            }
            return referendum.canBurnEdgeForVote(player.id()) ? 1 : 0;
        }
        return referendum.availableVotesForMinion(subject);
    }

    /**
     * Creates the definition for the standard cast-votes action allowing the
     * Methuselah holding
     * referendum impulse during {@link ReferendumState#POLLING} to cast available
     * votes from a
     * player, a controlled minion, or by burning The Edge.
     *
     * @return the {@link GameActionDefinition} for casting votes
     */
    public static GameActionDefinition castVotes() {
        return GameActionDefinitionBuilder.create(CAST_VOTES)
                .name("Cast Votes")
                .type(GameActionType.REFERENDUM)
                .drawRole(DrawActionRole.NONE)
                .assignable(isMinion())
                .usable((game, subject) -> {
                    if (game == null || subject == null) {
                        return false;
                    }
                    if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView referendum = refOpt.get();
                    if (referendum.state() != ReferendumState.POLLING) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !Optional.of(controllerId).equals(referendum.impulsePlayerId())) {
                        return false;
                    }
                    if (referendum.isForcedToAbstain(subject.id())) {
                        return false;
                    }
                    if (TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS)) {
                        return false;
                    }
                    return maxAvailableVotesForSubject(game, referendum, subject) > 0;
                })
                .argument(voteSideArgument())
                .evaluate((game, actionView) -> {
                    ReferendumView referendum = game.view().currentReferendum().orElseThrow(
                            () -> new EngineNoSuchElementException("No active referendum for Cast Votes"));
                    View subject = actionView.subject().orElseThrow(
                            () -> new EngineNoSuchElementException("Missing subject for Cast Votes"));
                    VoteSide side = VoteSide.valueOf(actionView.mandatoryString(Attributes.VOTE_SIDE)
                            .trim().toUpperCase(java.util.Locale.ROOT));
                    if (side == VoteSide.AGAINST
                            && referendum.isBloodHunt()
                            && Boolean.parseBoolean(subject.get(Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT))) {
                        throw new net.vekn.vtes.exceptions.EngineInvalidArgumentException(
                                "Minion cannot cast votes against a blood hunt referendum", null);
                    }
                    int amount = referendum.availableVotesForMinion(subject);
                    game.queue().push(Events.castVotes(
                            actionView.controllerId(),
                            subject.id(),
                            side,
                            amount,
                            false));
                })
                .build();
    }

    /**
     * Creates the definition for the standard cast-ballot action allowing the
     * Methuselah holding
     * referendum impulse during {@link ReferendumState#POLLING} to cast a Priscus
     * sub-referendum
     * ballot with an eligible controlled Priscus vampire.
     *
     * @return the {@link GameActionDefinition} for casting a Priscus ballot
     */
    public static GameActionDefinition castBallot() {
        return GameActionDefinitionBuilder.create(CAST_BALLOT)
                .name("Cast Ballot")
                .type(GameActionType.REFERENDUM)
                .drawRole(DrawActionRole.NONE)
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (game == null || subject == null) {
                        return false;
                    }
                    if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView referendum = refOpt.get();
                    if (referendum.state() != ReferendumState.POLLING) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !Optional.of(controllerId).equals(referendum.impulsePlayerId())) {
                        return false;
                    }
                    if (referendum.isForcedToAbstain(subject.id())) {
                        return false;
                    }
                    if (TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS)) {
                        return false;
                    }
                    return referendum.availableBallotsForMinion(subject) > 0;
                })
                .argument(voteSideArgument())
                .evaluate((game, actionView) -> {
                    View subject = actionView.subject().orElseThrow(
                            () -> new EngineNoSuchElementException("Missing subject for Cast Ballot"));
                    VoteSide side = VoteSide.valueOf(actionView.mandatoryString(Attributes.VOTE_SIDE)
                            .trim().toUpperCase(java.util.Locale.ROOT));
                    ReferendumView referendum = game.view().currentReferendum().orElseThrow(
                            () -> new EngineNoSuchElementException("No active referendum for Cast Ballot"));
                    if (side == VoteSide.AGAINST
                            && referendum.isBloodHunt()
                            && Boolean.parseBoolean(subject.get(Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT))) {
                        throw new net.vekn.vtes.exceptions.EngineInvalidArgumentException(
                                "Minion cannot cast ballots against a blood hunt referendum", null);
                    }
                    game.queue().push(Events.castBallot(
                            actionView.controllerId(),
                            subject.id(),
                            side));
                })
                .build();
    }

    /**
     * Creates the definition for the standard bleed action performed by any ready
     * minion (vampire, imbued, or ally), automatically targeting the acting
     * Methuselah's prey.
     *
     * @return the {@link GameActionDefinition} for bleeding
     */
    public static GameActionDefinition bleed() {
        return GameActionDefinitionBuilder.create(BLEED)
                .name("Bleed")
                .action(bleedActionDefinition())
                .assignable(isMinion())
                .usable(READY_MINION_ACTION)
                .build();
    }

    /**
     * Creates the definition for the standard hunt action performed by a vampire
     * (+1 stealth, undirected, gains {@link ActionView#huntAmount()} blood).
     *
     * @return the {@link GameActionDefinition} for hunting
     */
    public static GameActionDefinition hunt() {
        return GameActionDefinitionBuilder.create(HUNT)
                .name("Hunt")
                .action(huntActionDefinition())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION.and((game, subject) -> subject != null
                        && !"true".equalsIgnoreCase(subject.value(Attributes.CANNOT_HUNT).value())))
                .mandatory((game, subject) -> subject != null && subject.optionalInteger(Attributes.BLOOD, 0) <= 0)
                .build();
    }

    /**
     * Creates the definition for the standard Go Anarch action performed by an
     * untitled non-Anarch vampire (+1 stealth, undirected, base cost 2 blood;
     * changes the acting vampire's sect to {@link Sect#ANARCH}).
     *
     * @return the {@link GameActionDefinition} for Go Anarch
     */
    public static GameActionDefinition goAnarch() {
        return GameActionDefinitionBuilder.create(GO_ANARCH)
                .name("Go Anarch")
                .action(goAnarchActionDefinition())
                .assignable(isVampire())
                .usable(READY_MINION_ACTION.and(allOf(
                        CardRequirements.isNonTitled(),
                        CardRequirements.hasNotSect(Sect.ANARCH),
                        canPayBlood(2))))
                .build();
    }

    /**
     * Creates the definition for the standard rescue action performed by a vampire,
     * moving a chosen vampire from {@link Region#TORPOR} to {@link Region#READY}.
     *
     * @return the {@link GameActionDefinition} for rescuing a vampire from torpor
     */
    public static GameActionDefinition rescue() {
        return GameActionDefinitionBuilder.create(RESCUE)
                .name("Rescue")
                .action(rescueActionDefinition())
                .argument(torporVampireArgument(Attributes.TARGET_MINION))
                .assignable(isVampire())
                .usable(allOf(READY_MINION_ACTION, hasAnyVampireInTorpor()))
                .build();
    }

    /**
     * Creates the definition for a vampire in {@link Region#TORPOR} rescuing
     * itself.
     *
     * @return the {@link GameActionDefinition} for self-rescue from torpor
     */
    public static GameActionDefinition rescueSelf() {
        return GameActionDefinitionBuilder.create(RESCUE_SELF)
                .name("Rescue Self from Torpor")
                .action(rescueSelfActionDefinition())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isActivePlayer(),
                        inRegion(Region.TORPOR),
                        (game, subject) -> subject != null && !subject.isContested() && !hasHostageCounters(subject),
                        (game, subject) -> subject.optionalInteger(Attributes.BLOOD, 0) >= effectiveRescueCost(game,
                                subject, subject)))
                .build();
    }

    /**
     * Internal game action prompting the acting Methuselah to split the rescue
     * blood cost
     * between the acting vampire and the rescued vampire.
     *
     * @return the {@link GameActionDefinition} for rescue blood split
     */
    public static GameActionDefinition rescuePaySplit() {
        return GameActionDefinitionBuilder.create(RESCUE_PAY_SPLIT)
                .name("Rescue Blood Split")
                .use()
                .usable((game, subject) -> false)
                .argument(NumberRangeArgument.builder(Attributes.RESCUE_ACTOR_BLOOD)
                        .min(actionView -> {
                            int cost = actionView.optionalInteger(Attributes.AMOUNT, DEFAULT_RESCUE_BLOOD_COST);
                            int targetBlood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.max(0, cost - targetBlood);
                        })
                        .max(actionView -> {
                            int cost = actionView.optionalInteger(Attributes.AMOUNT, DEFAULT_RESCUE_BLOOD_COST);
                            int actorBlood = actionView.optionalId(Attributes.ACTING_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(cost, actorBlood);
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, promptView) -> promptView.optionalId(Attributes.ACTION)
                        .map(id -> game.getView(id, ActionView.class))
                        .ifPresent(action -> {
                            action.set(Attributes.RESCUE_ACTOR_BLOOD,
                                    promptView.optionalInteger(Attributes.RESCUE_ACTOR_BLOOD, 0));
                            game.queue().pushFirst(Events.resolveAction(action.id()));
                        }))
                .build();
    }

    /**
     * Internal game action prompting the blocking vampire's controller whether to
     * commit
     * diablerie (and trigger a Blood Hunt) after blocking a self-rescue from
     * torpor.
     *
     * @return the {@link GameActionDefinition} for blocked self-rescue diablerie
     *         choice
     */
    public static GameActionDefinition selfRescueBlockedDiablerie() {
        return GameActionDefinitionBuilder.create(SELF_RESCUE_BLOCKED_DIABLERIE)
                .name("Diablerie After Blocking Self-Rescue")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.DIABLERIE_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(CHOICE_DIABLERIE, "Commit Diablerie"),
                                new ArgumentPromptSpec.OptionItem(CHOICE_DECLINE, "Decline")))
                        .build())
                .evaluate((game, promptView) -> promptView.optionalId(Attributes.ACTION)
                        .map(id -> game.getView(id, ActionView.class))
                        .ifPresent(action -> {
                            action.set(Attributes.POST_BLOCK_DONE, true);
                            String choice = promptView.optionalString(Attributes.DIABLERIE_CHOICE)
                                    .orElse(CHOICE_DECLINE);
                            if (CHOICE_DIABLERIE.equals(choice)) {
                                Optional<View> blockerOpt = promptView.optionalId(Attributes.ACTING_MINION)
                                        .map(game::getView);
                                Optional<View> victimOpt = promptView.optionalId(Attributes.TARGET_MINION)
                                        .map(game::getView);
                                if (blockerOpt.isPresent() && victimOpt.isPresent()) {
                                    completeDiablerie(game, blockerOpt.get(), victimOpt.get());
                                }
                            }
                            game.queue().pushFirst(Events.resolveAction(action.id()));
                        }))
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code War Ghoul} burning a controlled ally or retainer after entering play.
     *
     * @return the {@code War Ghoul} enter-play sacrifice definition
     */
    public static GameActionDefinition warGhoulSacrifice() {
        return GameActionDefinitionBuilder.create(WAR_GHOUL_SACRIFICE)
                .name("War Ghoul: Burn an Ally or Retainer You Control")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.READY, Region.UNCONTROLLED, Region.IN_PLAY)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isControlledAllyOrRetainerInPlay(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    View target = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                    burnAllyOrRetainer(game, target);
                    String targetName = target.optionalCard().map(Card::name).orElse("ally/retainer");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "burned " + targetName);
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Triggers {@code War Ghoul}'s enter-play sacrifice: if the controller has only
     * {@code warGhoul} itself among controlled allies/retainers, burns it immediately;
     * otherwise opens the {@link #WAR_GHOUL_SACRIFICE} follow-up prompt.
     *
     * @param game           the current game instance
     * @param warGhoul       the newly entered War Ghoul card view
     * @param controllerId   controller Methuselah UUID
     * @param parentActionId optional parent ongoing action UUID
     */
    public static void triggerWarGhoulEnterPlaySacrifice(
            Game game,
            View warGhoul,
            UUID controllerId,
            UUID parentActionId) {
        if (game == null || warGhoul == null || controllerId == null) {
            return;
        }
        List<View> candidates = game.views()
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isControlledAllyOrRetainerInPlay(game, v))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }
        if (candidates.size() == 1) {
            View only = candidates.getFirst();
            burnAllyOrRetainer(game, only);
            String name = only.optionalCard().map(Card::name).orElse("War Ghoul");
            game.view().appendCurrentActionLogDetail("burned " + name);
            return;
        }
        openFollowUpPrompt(game, WAR_GHOUL_SACRIFICE, controllerId, controllerId, parentActionId);
    }

    private static boolean isControlledAllyOrRetainerInPlay(Game game, View view) {
        if (view == null || view.isContested()) {
            return false;
        }
        Region r = view.optionalEnum(Attributes.REGION, Region.class, null);
        if (r != Region.READY && r != Region.UNCONTROLLED && r != Region.IN_PLAY) {
            return false;
        }
        return view.optionalCard()
                .map(c -> c.isAlly() || "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static void burnAllyOrRetainer(Game game, View target) {
        if (target == null) {
            return;
        }
        target.optionalId(Attributes.ATTACHED_TO)
                .filter(game::hasView)
                .ifPresent(hostId -> game.getView(hostId).detachView(target));
        target.burn(Region.ASH_HEAP);
        game.reconcile();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Childe of the Revolution} allowing the acting Methuselah to optionally
     * search their library (shuffling afterward), hand, or ash heap for a Discipline
     * master card and put it on the newly created vampire.
     *
     * @return the {@code Childe of the Revolution} Discipline search definition
     */
    public static GameActionDefinition childeRevolutionDiscipline() {
        return GameActionDefinitionBuilder.create(CHILDE_REVOLUTION_DISCIPLINE)
                .name("Childe of the Revolution: Search Discipline Master Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            List<UUID> ids = new ArrayList<>();
                            player.library().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            player.hand().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            player.ashHeap().stream().filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id).forEach(ids::add);
                            return ids;
                        })
                        .build())
                .evaluate((game, av) -> {
                    Optional<View> newVampOpt = av.subject();
                    boolean searchedLibrary = av.controller() instanceof PlayerView p
                            && p.library().stream().anyMatch(StandardGameActions::isDisciplineCard);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(StandardGameActions::isDisciplineCard)
                            .ifPresent(discCard -> newVampOpt.ifPresent(newVamp -> {
                                discCard.moveTo(Region.IN_PLAY);
                                newVamp.attachView(discCard);
                                game.checkContest(discCard);
                                String discName = discCard.optionalCard().map(Card::name).orElse("Discipline");
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "attached " + discName);
                            }));
                    if (searchedLibrary && av.controller() instanceof PlayerView player) {
                        shuffleLibrary(player);
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Resolves {@code Childe of the Revolution} ({@code 102246}): puts the card in play
     * as a 1-capacity non-unique Anarch vampire of the acting vampire's clan (with 0 blood,
     * so it must hunt this turn) and opens {@link #CHILDE_REVOLUTION_DISCIPLINE} if any
     * Discipline master card exists in library, hand, or ash heap.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveChildeOfTheRevolutionAction(Game game, ActionView action) {
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = actorOpt.get();
        String actorClan = actor.get(Card.CLAN);
        card.set(Attributes.BECAME_VAMPIRE, true);
        card.set(Attributes.CAPACITY, 1);
        card.set(Attributes.BLOOD, 0);
        card.set(Attributes.LOCKED, false);
        card.set(Attributes.SECT, Sect.ANARCH.name());
        if (actorClan != null && !actorClan.isBlank()) {
            card.set(Attributes.CLAN, actorClan);
        }
        card.moveTo(Region.READY);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        game.reconcile();
        game.view().appendCurrentActionLogDetail(
                "entered play as 1-cap Anarch"
                        + (actorClan != null && !actorClan.isBlank() ? " " + actorClan : "")
                        + " vampire");

        action.actingPlayer().ifPresent(player -> {
            boolean hasDisc = player.library().stream().anyMatch(StandardGameActions::isDisciplineCard)
                    || player.hand().stream().anyMatch(StandardGameActions::isDisciplineCard)
                    || player.ashHeap().stream().anyMatch(StandardGameActions::isDisciplineCard);
            if (hasDisc) {
                openFollowUpPrompt(game, CHILDE_REVOLUTION_DISCIPLINE, player.id(), card.id(), action.id());
            }
        });
    }

    /**
     * Returns UUIDs of ready unlocked Anarch vampires controlled by {@code player} that
     * can recruit or employ at least one ally or retainer currently in {@code player}'s hand
     * via {@code Piper} ({@code 101401}).
     *
     * @param game   the current game instance
     * @param player the Methuselah playing {@code Piper}
     * @return eligible Anarch vampire UUIDs
     */
    public static List<UUID> piperEligibleAnarchs(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        UUID ctrlId = player.id();
        return game.views()
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().and(isReadyAndUnlocked()).and(hasSect(Sect.ANARCH)).test(game, v))
                .filter(anarch -> !piperEligibleHandCards(game, player, anarch).isEmpty())
                .map(View::id)
                .toList();
    }

    /**
     * Returns UUIDs of Ally or Retainer cards in {@code player}'s hand whose normal
     * recruitment/employment requirements and printed costs can be met by {@code anarch}
     * via {@code Piper} ({@code 101401}).
     *
     * @param game   the current game instance
     * @param player the Methuselah playing {@code Piper}
     * @param anarch the chosen ready unlocked Anarch vampire
     * @return eligible hand card UUIDs
     */
    public static List<UUID> piperEligibleHandCards(Game game, PlayerView player, View anarch) {
        if (game == null || player == null || anarch == null) {
            return List.of();
        }
        boolean forbidRetainer = Boolean.parseBoolean(anarch.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS));
        List<UUID> eligible = new ArrayList<>();
        for (View handCard : player.hand()) {
            Card staticCard = handCard.optionalCard().orElse(null);
            if (staticCard == null) {
                continue;
            }
            boolean isAlly = staticCard.isAlly();
            boolean isRetainer = "Retainer".equalsIgnoreCase(staticCard.get(Card.TYPE));
            if (!isAlly && (!isRetainer || forbidRetainer)) {
                continue;
            }
            int bloodCost = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
            int poolCost = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
            if (anarch.optionalInteger(Attributes.BLOOD, 0) < bloodCost || player.pool() < poolCost) {
                continue;
            }
            boolean assignable = staticCard.gameActions(game)
                    .filter(def -> def.type() == GameActionType.ACTION)
                    .anyMatch(def -> def.isAssignable(game, anarch));
            if (assignable) {
                eligible.add(handCard.id());
            }
        }
        return eligible;
    }

    /**
     * Resolves {@code Piper} ({@code 101401}): locks the chosen ready unlocked Anarch and
     * has that Anarch immediately recruit or employ the chosen Ally or Retainer from hand
     * (paying printed costs directly, not as an action).
     *
     * @param game       the current game instance
     * @param actionView the committed {@code Piper} master game action view
     */
    public static void resolvePiperMaster(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        PlayerView player = actionView.controller().as(PlayerView.class);
        View anarch = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
        View card = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
        Card staticCard = card.optionalCard().orElse(null);
        if (staticCard == null) {
            return;
        }
        anarch.set(Attributes.LOCKED, true);
        int bloodCost = CardCostCalculator.parsePrintedCost(staticCard, Card.BLOOD_COST);
        int poolCost = CardCostCalculator.parsePrintedCost(staticCard, Card.POOL_COST);
        if (bloodCost > 0) {
            payBlood(anarch, bloodCost);
        }
        if (poolCost > 0) {
            payPool(game, player, poolCost);
        }
        if (staticCard.isAlly()) {
            int life = parseCardStat(staticCard, Card.LIFE, 1);
            int strength = parseCardStat(staticCard, Card.STRENGTH, 0);
            int bleed = parseCardStat(staticCard, Card.BLEED, 0);
            int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
            int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);
            card.set(Attributes.LIFE, life);
            card.set(Attributes.STRENGTH, strength);
            card.set(Attributes.BLEED_AMOUNT, bleed);
            if (stealth != 0) {
                card.set(Attributes.STEALTH, stealth);
            }
            if (intercept != 0) {
                card.set(Attributes.INTERCEPT, intercept);
            }
            card.set(Attributes.INDEX, player.uncontrolled().size());
            card.moveTo(Region.UNCONTROLLED);
            game.checkContest(card);
            player.reconcile();
            game.view().appendActionLogDetail(
                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                    "recruited " + staticCard.name() + " (" + life + " life)");
            if ("102144".equals(staticCard.id())) {
                triggerWarGhoulEnterPlaySacrifice(game, card, player.id(), null);
            }
        } else if ("Retainer".equalsIgnoreCase(staticCard.get(Card.TYPE))) {
            int life = parseCardStat(staticCard, Card.LIFE, 1);
            if (life > 0) {
                card.set(Attributes.LIFE, life);
            }
            card.moveTo(Region.IN_PLAY);
            anarch.attachView(card);
            game.checkContest(card);
            player.reconcile();
            game.view().appendActionLogDetail(
                    actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                    "employed " + staticCard.name() + (life > 0 ? " (" + life + " life)" : ""));
        }
    }

    /**
     * Tests whether {@code card} is a wraith or zombie ally/retainer (by subtype or name).
     *
     * @param card candidate static card, may be {@code null}
     * @return {@code true} if {@code card} is a wraith or zombie
     */
    public static boolean isWraithOrZombieCard(Card card) {
        if (card == null) {
            return false;
        }
        String subtype = card.get(Card.SUBTYPE);
        return "Wraith".equalsIgnoreCase(subtype)
                || "Zombie".equalsIgnoreCase(subtype)
                || "Zombie".equalsIgnoreCase(card.name());
    }

    /**
     * Triggers {@code Rotting Behemoth}'s enter-play effect: if the controller has at
     * least one ally or vampire in their ash heap, opens {@link #ROTTING_BEHEMOTH_REMOVE}
     * (0..1 selection); otherwise burns {@code behemoth} immediately.
     *
     * @param game           the current game instance
     * @param behemoth       the newly entered Rotting Behemoth card view
     * @param controllerId   controller Methuselah UUID
     * @param parentActionId optional parent ongoing action UUID
     */
    public static void triggerRottingBehemothEnterPlay(
            Game game,
            View behemoth,
            UUID controllerId,
            UUID parentActionId) {
        if (game == null || behemoth == null || controllerId == null) {
            return;
        }
        PlayerView player = resolvePlayerView(game, controllerId);
        if (player == null) {
            return;
        }
        boolean hasAshHeapMinion = player.ashHeap().stream()
                .anyMatch(v -> v.optionalCard()
                        .map(c -> c.isAlly() || c.isVampire())
                        .orElse(false));
        if (!hasAshHeapMinion) {
            behemoth.burn(Region.ASH_HEAP);
            game.reconcile();
            game.view().appendCurrentActionLogDetail("burned Rotting Behemoth (no ash heap minion)");
            return;
        }
        openFollowUpPrompt(game, ROTTING_BEHEMOTH_REMOVE, controllerId, behemoth.id(), parentActionId);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Rotting Behemoth}: remove an ally or vampire from controller's ash heap
     * from the game, or burn {@code Rotting Behemoth} if none chosen.
     *
     * @return the {@code Rotting Behemoth} enter-play removal definition
     */
    public static GameActionDefinition rottingBehemothRemove() {
        return GameActionDefinitionBuilder.create(ROTTING_BEHEMOTH_REMOVE)
                .name("Rotting Behemoth: Remove Ally or Vampire from Ash Heap (or Burn Self)")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.ashHeap().stream()
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isAlly() || c.isVampire())
                                            .orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    Optional<View> removedOpt = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView);
                    if (removedOpt.isPresent()) {
                        View target = removedOpt.get();
                        target.moveTo(Region.REMOVED);
                        String name = target.optionalCard().map(Card::name).orElse("minion");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "removed " + name + " from game");
                    } else {
                        av.subject().ifPresent(behemoth -> {
                            behemoth.burn(Region.ASH_HEAP);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Rotting Behemoth");
                        });
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Paths in Two Worlds [OBL]} allowing the acting vampire to optionally burn
     * 1 blood to unlock after action resolution.
     *
     * @return the {@code Paths in Two Worlds [OBL]} optional unlock definition
     */
    public static GameActionDefinition pathsInTwoWorldsUnlock() {
        return GameActionDefinitionBuilder.create(PATHS_IN_TWO_WORLDS_UNLOCK)
                .name("Paths in Two Worlds: Burn 1 Blood to Unlock")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("UNLOCK", "Burn 1 blood to unlock"),
                                new ArgumentPromptSpec.OptionItem("KEEP_LOCKED", "Stay locked")))
                        .build())
                .evaluate((game, av) -> {
                    if ("UNLOCK".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        av.subject()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(vamp -> {
                                    payBlood(vamp, 1);
                                    vamp.set(Attributes.LOCKED, false);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned 1 blood and unlocked");
                                });
                    }
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Split the Veil}
     * moving a wraith or zombie ally from controller's ash heap to ready region with its
     * starting life (inferior mode).
     *
     * @return the {@code Split the Veil} resurrection definition
     */
    public static GameActionDefinition splitTheVeilResurrect() {
        return GameActionDefinitionBuilder.create(SPLIT_THE_VEIL_RESURRECT)
                .name("Split the Veil: Move Wraith or Zombie Ally from Ash Heap to Ready")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            if (!(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.ashHeap().stream()
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isAlly() && isWraithOrZombieCard(c))
                                            .orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = av.controller().as(PlayerView.class);
                    View ally = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                    Card staticCard = ally.optionalCard().orElse(null);
                    int life = parseCardStat(staticCard, Card.LIFE, 1);
                    int strength = parseCardStat(staticCard, Card.STRENGTH, 0);
                    int bleed = parseCardStat(staticCard, Card.BLEED, 0);
                    int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
                    int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);
                    ally.set(Attributes.LIFE, life);
                    ally.set(Attributes.STRENGTH, strength);
                    ally.set(Attributes.BLEED_AMOUNT, bleed);
                    if (stealth != 0) {
                        ally.set(Attributes.STEALTH, stealth);
                    }
                    if (intercept != 0) {
                        ally.set(Attributes.INTERCEPT, intercept);
                    }
                    if (staticCard != null && Disciplines.ALL.stream().anyMatch(d -> staticCard.get(d) != null)) {
                        ally.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                    }
                    ally.set(Attributes.LOCKED, false);
                    ally.moveTo(Region.READY);
                    game.checkContest(ally);
                    player.reconcile();
                    String allyName = staticCard != null ? staticCard.name() : "ally";
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "moved " + allyName + " to ready (" + life + " life)");
                    if (staticCard != null && "102304".equals(staticCard.id())) {
                        triggerRottingBehemothEnterPlay(game, ally, player.id(), null);
                    }
                })
                .build();
    }

    /**
     * Checks after a successful action resolves whether {@code Cappadocian Crypt}
     * ({@code 102298}) can trigger (action required Hecata or Oblivion {@code [obl]}),
     * opening the optional {@link #CAPPADOCIAN_CRYPT_BLOOD} follow-up prompt.
     *
     * @param game    the current game instance
     * @param action  the resolved action view
     * @param outcome the action outcome
     */
    public static void applyPostActionCappadocianCrypt(Game game, ActionView action, ActionOutcome outcome) {
        if (game == null || action == null || outcome != ActionOutcome.SUCCESSFUL) {
            return;
        }
        boolean requiresHecataOrObl = false;
        Card sourceCard = action.optionalCardId()
                .map(id -> game.cards().byId(id))
                .orElse(null);
        if (sourceCard != null) {
            String clan = sourceCard.get(Card.CLAN);
            if (clan != null && clan.toLowerCase(java.util.Locale.ROOT).contains("hecata")) {
                requiresHecataOrObl = true;
            }
            if (sourceCard.get(Disciplines.OBLIVION) != null) {
                requiresHecataOrObl = true;
            }
        }
        if (!requiresHecataOrObl) {
            String defId = action.definition().id();
            try {
                GameActionDefinition gaDef = game.gameActionDefinitions().byId(defId);
                if (gaDef.requiredDisciplines().stream()
                        .anyMatch(d -> "obl".equalsIgnoreCase(d) || Disciplines.OBLIVION.equalsIgnoreCase(d))) {
                    requiresHecataOrObl = true;
                }
            } catch (java.util.NoSuchElementException ignored) {
                // Non-matching action definition ID
            }
        }
        if (!requiresHecataOrObl) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102298".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .ifPresent(crypt -> {
                    UUID ctrlId = crypt.controllerId();
                    boolean hasHecata = game.views().anyMatch(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isVampire().test(game, v)
                            && hasClan("Hecata").test(game, v)
                            && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game, v));
                    if (hasHecata) {
                        openFollowUpPrompt(game, CAPPADOCIAN_CRYPT_BLOOD, ctrlId, crypt.id(), action.id());
                    }
                });
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Cappadocian Crypt} ({@code 102298}) optionally locking the location to add
     * 1 blood to a controlled Hecata vampire.
     *
     * @return the {@code Cappadocian Crypt} post-action blood gain definition
     */
    public static GameActionDefinition cappadocianCryptBlood() {
        return GameActionDefinitionBuilder.create(CAPPADOCIAN_CRYPT_BLOOD)
                .name("Cappadocian Crypt: Lock to Add 1 Blood to a Hecata")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(av.game(), v))
                                    .filter(v -> hasClan("Hecata").test(av.game(), v))
                                    .filter(v -> CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(av.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> av.subject().ifPresent(crypt -> {
                            if (crypt.isInPlay() && !crypt.optionalBoolean(Attributes.LOCKED, false)) {
                                crypt.set(Attributes.LOCKED, true);
                                gainBloodCapped(target, 1);
                                String name = target.optionalCard().map(Card::name).orElse("Hecata");
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        name + " gained 1 blood");
                            }
                        })))
                .build();
    }

    /**
     * Checks whether an unlocked in-play {@code Yawp Court} ({@code 102199}) can trigger
     * before a successful political action's referendum, opening {@link #YAWP_COURT_INTERCEPT}.
     *
     * @param game   the current game instance
     * @param action the successful political action view
     * @return {@code true} if a Yawp Court prompt was opened
     */
    public static boolean openYawpCourtIfApplicable(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        UUID actingMinionId = action.actingMinionId();
        View yawp = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102199".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> {
                    UUID ctrlId = v.controllerId();
                    return game.views().anyMatch(m -> ctrlId.equals(m.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !m.id().equals(actingMinionId)
                            && isVampire().test(game, m)
                            && hasSect(Sect.SABBAT).test(game, m)
                            && isReadyAndUnlocked().test(game, m));
                })
                .findFirst()
                .orElse(null);
        if (yawp == null) {
            return false;
        }
        action.set(Attributes.YAWP_COURT_CHECKED, true);
        openFollowUpPrompt(game, YAWP_COURT_INTERCEPT, yawp.controllerId(), yawp.id(), action.id());
        return true;
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Yawp Court}
     * ({@code 102199}) optionally locking Yawp Court and a ready unlocked Sabbat vampire
     * to enter combat with a political action's acting vampire before the referendum.
     *
     * @return the {@code Yawp Court} pre-referendum combat prompt definition
     */
    public static GameActionDefinition yawpCourtIntercept() {
        return GameActionDefinitionBuilder.create(YAWP_COURT_INTERCEPT)
                .name("Yawp Court: Lock Sabbat Vampire to Enter Combat Before Referendum")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            UUID actingMinionId = av.optionalId(Attributes.ACTION)
                                    .filter(av.game()::hasView)
                                    .map(id -> av.game().getView(id, ActionView.class).actingMinionId())
                                    .orElse(null);
                            return av.game().views()
                                    .filter(m -> ctrlId.equals(m.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(m -> !m.id().equals(actingMinionId))
                                    .filter(m -> isVampire().test(av.game(), m))
                                    .filter(m -> hasSect(Sect.SABBAT).test(av.game(), m))
                                    .filter(m -> isReadyAndUnlocked().test(av.game(), m))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    ActionView action = av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .orElse(null);
                    if (action == null) {
                        return;
                    }
                    View sabbat = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    View yawp = av.subject().orElse(null);
                    if (sabbat != null && yawp != null
                            && yawp.isInPlay() && !yawp.optionalBoolean(Attributes.LOCKED, false)
                            && isReadyAndUnlocked().test(game, sabbat)) {
                        yawp.set(Attributes.LOCKED, true);
                        sabbat.set(Attributes.LOCKED, true);
                        action.set(Attributes.YAWP_COURT_IN_COMBAT, true);
                        CombatView combat = CombatView.createFromAction(game, action, sabbat.id(), false);
                        combat.set(Attributes.YAWP_COURT_DEFENDER, sabbat.id());
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "locked Yawp Court and " + sabbat.optionalCard().map(Card::name).orElse("Sabbat")
                                        + " to enter combat");
                    } else {
                        action.resumeAfterYawpCourt(true);
                    }
                })
                .build();
    }

    /**
     * Checks whether an unlocked in-play {@code Privileged Position} ({@code 102334})
     * controlled by {@code callingPlayerId} can trigger after a referendum called by a
     * vampire they control passes, opening {@link #PRIVILEGED_POSITION_BURN}.
     *
     * @param game            the current game instance
     * @param callingPlayerId the calling Methuselah UUID
     * @param callingMinionId the calling minion UUID, may be null
     */
    public static void openPrivilegedPositionIfApplicable(Game game, UUID callingPlayerId, UUID callingMinionId) {
        if (game == null || callingPlayerId == null || callingMinionId == null || !game.hasView(callingMinionId)) {
            return;
        }
        View caller = game.getView(callingMinionId);
        if (!isVampire().test(game, caller)
                || !callingPlayerId.equals(caller.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return;
        }
        PlayerView player = resolvePlayerView(game, callingPlayerId);
        if (player == null || player.isOusted()) {
            return;
        }
        PlayerView prey = player.prey();
        if (prey == null || prey.isOusted()) {
            return;
        }
        View privPos = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "102334".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && callingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .findFirst()
                .orElse(null);
        if (privPos != null) {
            openFollowUpPrompt(game, PRIVILEGED_POSITION_BURN, callingPlayerId, privPos.id(), null);
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Privileged Position}
     * ({@code 102334}) optionally locking after a passed referendum called by your vampire to
     * burn 1 pool from your prey.
     *
     * @return the {@code Privileged Position} post-referendum burn prompt definition
     */
    public static GameActionDefinition privilegedPositionBurn() {
        return GameActionDefinitionBuilder.create(PRIVILEGED_POSITION_BURN)
                .name("Privileged Position: Lock to Burn 1 Pool From Prey")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BURN", "Lock Privileged Position (prey burns 1 pool)"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Do not lock")))
                        .build())
                .evaluate((game, av) -> {
                    if (!"BURN".equals(av.optionalString(Attributes.OPTION).orElse("PASS"))) {
                        return;
                    }
                    View privPos = av.subject().orElse(null);
                    PlayerView player = resolvePlayerView(game, av.controllerId());
                    if (privPos != null && player != null && !player.isOusted()
                            && privPos.isInPlay() && !privPos.isContested()
                            && !privPos.optionalBoolean(Attributes.LOCKED, false)) {
                        PlayerView prey = player.prey();
                        if (prey != null && !prey.isOusted()) {
                            privPos.set(Attributes.LOCKED, true);
                            payPool(game, prey, 1);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "locked Privileged Position; prey burned 1 pool");
                        }
                    }
                })
                .build();
    }

    /**
     * Resolves {@code Waters of Duat} ({@code 102159}), putting the card in play as a 1-capacity
     * non-unique Ministry vampire with 0 blood (must hunt this turn) and offering an optional
     * search of library (shuffled afterward), hand, and/or ash heap for a Discipline master card.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveWatersOfDuat(Game game, ActionView action) {
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View card = action.sourceCard().orElse(null);
        PlayerView player = action.actingPlayer().orElse(null);
        if (card == null || player == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, player.id());
        card.set(Attributes.BECAME_VAMPIRE, true);
        card.set(Attributes.CAPACITY, 1);
        card.set(Attributes.BLOOD, 0);
        card.set(Attributes.LOCKED, false);
        card.set(Attributes.CLAN, "Ministry");
        card.moveTo(Region.READY);
        player.reconcile();
        game.reconcile();
        game.view().appendCurrentActionLogDetail("entered play as 1-cap Ministry vampire");

        boolean hasDisciplineChoice = game.views().anyMatch(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                && isDisciplineCard(v));
        if (hasDisciplineChoice) {
            openFollowUpPrompt(game, WATERS_OF_DUAT_DISCIPLINE, player.id(), card.id(), action.id());
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Waters of Duat}
     * ({@code 102159}) optionally attaching a Discipline master card from library, hand, or ash heap.
     *
     * @return the {@code Waters of Duat} discipline search prompt definition
     */
    public static GameActionDefinition watersOfDuatDiscipline() {
        return GameActionDefinitionBuilder.create(WATERS_OF_DUAT_DISCIPLINE)
                .name("Waters of Duat: Attach Discipline Master Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID ctrlId = av.controllerId();
                            return av.game().views()
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> {
                                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                        return r == Region.LIBRARY || r == Region.HAND || r == Region.ASH_HEAP;
                                    })
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    View newVamp = av.subject().orElse(null);
                    PlayerView player = resolvePlayerView(game, av.controllerId());
                    View discCard = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (newVamp != null && player != null && discCard != null) {
                        boolean fromLibrary = discCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY;
                        discCard.set(Attributes.CONTROLLER, player.id());
                        discCard.set(Attributes.LOCKED, false);
                        discCard.moveTo(Region.IN_PLAY);
                        newVamp.attachView(discCard);
                        newVamp.reconcile();
                        player.reconcile();
                        if (fromLibrary) {
                            shuffleLibrary(player);
                        }
                    }
                    game.reconcile();
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Resolves {@code Cave of Apples} ({@code 100311}) directed corruption action, placing 1
     * corruption counter on the prey's targeted ally or younger vampire and offering an optional
     * steal prompt if the acting player's corruption counters equal or exceed capacity/cost.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     */
    public static void resolveCaveOfApplesAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        View target = action.targetMinion().orElse(null);
        PlayerView actingPlayer = action.actingPlayer().orElse(null);
        if (target == null || actingPlayer == null) {
            return;
        }
        MinionActionResolvers.addCorruptionCounter(target, actingPlayer.id(), 1);
        int counters = corruptionCounters(target, actingPlayer.id());
        int threshold = isVampire().test(game, target)
                ? target.integerValue(Attributes.CAPACITY, 0).value()
                : allyPrintedCost(target);
        if (counters >= threshold) {
            openFollowUpPrompt(game, CAVE_OF_APPLES_STEAL, actingPlayer.id(), target.id(), action.id());
        }
    }

    private static int allyPrintedCost(View ally) {
        if (ally == null) {
            return 0;
        }
        return ally.optionalCard().map(c -> parseNonNegativeInt(c.get(Card.POOL_COST))
                + parseNonNegativeInt(c.get(Card.BLOOD_COST))
                + parseNonNegativeInt(c.get(Card.CONVICTION_COST))).orElse(0);
    }

    private static int parseNonNegativeInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for {@code Cave of Apples}
     * ({@code 100311}) optionally burning corruption counters to steal a minion.
     *
     * @return the {@code Cave of Apples} steal prompt definition
     */
    public static GameActionDefinition caveOfApplesSteal() {
        return GameActionDefinitionBuilder.create(CAVE_OF_APPLES_STEAL)
                .name("Cave of Apples: Burn Corruption Counters to Steal Minion")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and steal minion"),
                                new ArgumentPromptSpec.OptionItem("PASS", "Keep corruption counters")))
                        .build())
                .evaluate((game, av) -> {
                    if (!"STEAL".equals(av.optionalString(Attributes.OPTION).orElse("PASS"))) {
                        return;
                    }
                    View target = av.subject().orElse(null);
                    PlayerView player = resolvePlayerView(game, av.controllerId());
                    if (target == null || player == null || player.isOusted()) {
                        return;
                    }
                    int count = corruptionCounters(target, player.id());
                    int threshold = isVampire().test(game, target)
                            ? target.integerValue(Attributes.CAPACITY, 0).value()
                            : allyPrintedCost(target);
                    if (count >= threshold && burnCorruptionCounters(target, player.id(), count)) {
                        transferPermanentControl(game, target, player);
                    }
                })
                .build();
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing {@code expectedTotal} pool burn
     * points across at least {@code minTargets} non-ousted Methuselahs other than the calling
     * Methuselah (e.g., {@code Reckless Agitation}).
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct other Methuselahs required
     * @param expectedTotal exact total points to allocate
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument otherPlayersPoolAllocationArgument(
            String argumentName, int minTargets, int expectedTotal) {
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> actionView.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !actionView.controllerId().equals(p.id()))
                        .map(PlayerView::id)
                        .toList())
                .exactTotal(actionView -> expectedTotal)
                .minTargets(minTargets)
                .minPerTarget(1)
                .unit("pool")
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Gifts From Hereafter} allowing the playing vampire to burn 1 blood to
     * unlock the acting wraith or zombie ally after action resolution.
     *
     * @return the {@code Gifts From Hereafter} optional unlock definition
     */
    public static GameActionDefinition giftsFromHereafterUnlock() {
        return GameActionDefinitionBuilder.create(GIFTS_FROM_HEREAFTER_UNLOCK)
                .name("Gifts From Hereafter: Burn 1 Blood to Unlock Acting Ally")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("UNLOCK", "Burn 1 blood to unlock acting ally"),
                                new ArgumentPromptSpec.OptionItem("KEEP_LOCKED", "Keep acting ally locked")))
                        .build())
                .evaluate((game, av) -> {
                    if ("UNLOCK".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        View vamp = av.subject().orElse(null);
                        View ally = av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .orElse(null);
                        if (vamp != null && ally != null
                                && vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                            payBlood(vamp, 1);
                            ally.set(Attributes.LOCKED, false);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 1 blood to unlock acting ally");
                        }
                    }
                })
                .build();
    }

    /**
     * Creates the cancel-window {@link GameActionDefinition} allowing the opposing
     * Methuselah to discard 2 combat cards from hand to cancel {@code Target Vitals}
     * ({@code 101942}) as it is played.
     *
     * @return the {@code Target Vitals} discard-to-cancel definition
     */
    public static GameActionDefinition targetVitalsCancel() {
        return GameActionDefinitionBuilder.create(TARGET_VITALS_CANCEL)
                .name("Cancel Target Vitals (Discard 2 Combat Cards)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            GameActionView currentGa = game.view().currentGameAction().orElse(null);
                            if (currentGa == null
                                    || !"101942".equals(currentGa.definition().cardId().orElse(null))) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null) {
                                return false;
                            }
                            UUID oppMinionId = currentGa.subjectId().orElse(null);
                            if (oppMinionId == null || !combat.isCombatant(oppMinionId)) {
                                return false;
                            }
                            UUID myMinionId = combat.opposingMinionId(oppMinionId);
                            if (!game.hasView(myMinionId)
                                    || !player.id().equals(game.getView(myMinionId).controllerId())) {
                                return false;
                            }
                            long combatCards = player.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> card.get(Card.TYPE) != null
                                                    && card.get(Card.TYPE).contains("Combat"))
                                            .orElse(false))
                                    .count();
                            return combatCards >= 2;
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(2, 2)
                        .candidates(av -> av.controller() instanceof PlayerView player
                                ? player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> card.get(Card.TYPE) != null
                                                        && card.get(Card.TYPE).contains("Combat"))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList()
                                : List.of())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView player = av.controller().as(PlayerView.class);
                    String raw = av.mandatoryString(Attributes.TARGET_CARD);
                    for (String token : raw.split(",")) {
                        String trimmed = token.trim();
                        if (!trimmed.isEmpty()) {
                            UUID id = UUID.fromString(trimmed);
                            if (game.hasView(id)) {
                                game.getView(id).moveTo(Region.ASH_HEAP);
                            }
                        }
                    }
                    player.reconcile();
                    // Target Vitals ruling: any blood cost surcharge (e.g. Terror Frenzy [ANI]) is still paid
                    if (av.parent() != null) {
                        View sourceView = av.parent().provider().orElse(null);
                        Card card = sourceView != null ? sourceView.optionalCard().orElse(null) : null;
                        View payingMinion = av.parent().subject().orElse(null);
                        PlayerView payingPlayer = av.parent().controller() instanceof PlayerView p ? p : null;
                        CostModifier.CostContext ctx = new CostModifier.CostContext(
                                game, card, sourceView, GameActionType.COMBAT,
                                payingMinion, payingPlayer, null, 0, 0, 0, 0);
                        CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(ctx);
                        if (cost.bloodCost() > 0 && payingMinion != null) {
                            payBlood(payingMinion, cost.bloodCost());
                        }
                    }
                    av.cancelParent();
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for superior
     * {@code Graverobbing [DOM]} optionally burning 2 blood (unreduced by card cost
     * reducers) to move the stolen vampire from torpor to controller's ready region.
     *
     * @return the {@code Graverobbing [DOM]} move-to-ready follow-up definition
     */
    public static GameActionDefinition graverobbingReady() {
        return GameActionDefinitionBuilder.create(GRAVEROBBING_READY)
                .name("Graverobbing: Burn 2 Blood to Move Stolen Vampire to Ready")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("MOVE_TO_READY", "Burn 2 blood to move to ready"),
                                new ArgumentPromptSpec.OptionItem("KEEP_IN_TORPOR", "Keep in torpor")))
                        .build())
                .evaluate((game, av) -> {
                    if ("MOVE_TO_READY".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        View actor = av.subject().orElse(null);
                        View target = av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .orElse(null);
                        if (actor != null
                                && target != null
                                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && actor.optionalInteger(Attributes.BLOOD, 0) >= 2
                                && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                            payBlood(actor, 2);
                            target.set(Attributes.LOCKED, false);
                            target.moveTo(Region.READY);
                            game.reconcile();
                            String name = target.optionalCard().map(Card::name).orElse("vampire");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 2 blood to move " + name + " to ready");
                        }
                    }
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, ActionView.class))
                            .ifPresent(action -> {
                                action.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(action.id()));
                            });
                })
                .build();
    }

    /**
     * Internal game action prompting the acting Methuselah to optionally search
     * their
     * library for a Master: Discipline card to put on the diablerist when the
     * victim's
     * capacity is greater than the diablerist's capacity.
     *
     * @return the {@link GameActionDefinition} for diablerie discipline library
     *         search
     */
    public static GameActionDefinition diablerieSearchDiscipline() {
        return GameActionDefinitionBuilder.create(DIABLERIE_SEARCH_DISCIPLINE)
                .name("Diablerie: Search Discipline Card")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            View controller = actionView.controller();
                            if (!(controller instanceof PlayerView player)) {
                                return List.of();
                            }
                            return player.library().stream()
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, promptView) -> promptView.optionalId(Attributes.ACTION)
                        .map(id -> game.getView(id, ActionView.class))
                        .ifPresent(action -> {
                            Optional<View> actorOpt = promptView.optionalId(Attributes.ACTING_MINION)
                                    .map(game::getView);
                            promptView.optionalId(Attributes.TARGET_CARD)
                                    .map(game::getView)
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .filter(card -> card.optionalEnum(Attributes.REGION, Region.class,
                                            null) == Region.LIBRARY)
                                    .ifPresent(card -> actorOpt.ifPresent(actor -> {
                                        card.moveTo(Region.IN_PLAY);
                                        actor.attachView(card);
                                        game.checkContest(card);
                                    }));
                            if (promptView.controller() instanceof PlayerView player) {
                                shuffleLibrary(player);
                            }
                            action.set(Attributes.DIABLERIE_DISCIPLINE_RESOLVED, true);
                            game.queue().pushFirst(Events.resolveAction(action.id()));
                        }))
                .build();
    }

    /**
     * Creates the definition for the standard diablerie action performed by a
     * vampire
     * against a vampire in {@link Region#TORPOR}.
     *
     * @return the {@link GameActionDefinition} for committing diablerie
     */
    public static GameActionDefinition diablerie() {
        return GameActionDefinitionBuilder.create(DIABLERIE)
                .name("Diablerie")
                .action(diablerieActionDefinition())
                .argument(diablerieTargetArgument(Attributes.TARGET_MINION))
                .assignable(allOf(isVampire(), CardRequirements.isNotBloodCursed()))
                .usable(allOf(READY_MINION_ACTION, hasEligibleDiablerieTargetInTorpor()))
                .build();
    }

    /**
     * Creates an {@link AttributeEffect} that increases a vampire's proficiency in
     * {@code discipline} by one level.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @param sourceName optional card or effect source name included in
     *                   descriptions
     * @return the discipline level {@link AttributeEffect}
     */
    public static AttributeEffect disciplineLevelEffect(String discipline, String sourceName) {
        Objects.requireNonNull(discipline, "Discipline is null");
        String disciplineName = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        String suffix = (sourceName != null && !sourceName.isBlank()) ? " from " + sourceName : "";
        return EnumAttributeEffect.of(
                disciplineName,
                DisciplineLevel.class,
                level -> level != null ? level.addLevel() : DisciplineLevel.INFERIOR,
                "+1 " + disciplineName + " level" + suffix);
    }

    /**
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master
     * card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines
     * other than
     * Maleficia and Striga) a second effect adding 1 capacity.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @return unmodifiable list of attribute effects provided by the card in play
     */
    public static List<AttributeEffect> disciplineMasterEffects(String discipline) {
        return disciplineMasterEffects(discipline, null);
    }

    /**
     * Creates the ongoing in-play {@link AttributeEffect}s for a Discipline Master
     * card:
     * one effect adding 1 level of {@code discipline}, and (for all disciplines
     * other than
     * Maleficia and Striga) a second effect adding 1 capacity.
     *
     * @param discipline the discipline name or 3-letter code, must not be null
     * @param sourceName optional card name included in effect descriptions
     * @return unmodifiable list of attribute effects provided by the card in play
     */
    public static List<AttributeEffect> disciplineMasterEffects(String discipline, String sourceName) {
        Objects.requireNonNull(discipline, "Discipline is null");
        String disciplineName = discipline.length() == 3 ? DisciplineHelper.toDiscipline(discipline) : discipline;
        String suffix = (sourceName != null && !sourceName.isBlank()) ? " from " + sourceName : "";
        List<AttributeEffect> effects = new ArrayList<>();
        effects.add(disciplineLevelEffect(disciplineName, sourceName));
        if (!Disciplines.MALEFICIA.equals(disciplineName) && !Disciplines.STRIGA.equals(disciplineName)) {
            effects.add(NumericAttributeEffect.delta(
                    Attributes.CAPACITY,
                    1,
                    "+1 " + Attributes.CAPACITY + suffix));
        }
        return Collections.unmodifiableList(effects);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a standard Discipline
     * Master card
     * targeting a single vampire that does not yet have the superior level of
     * {@code discipline}.
     * On evaluation, the card is moved into play and attached to
     * {@code targetMinion}.
     *
     * @param discipline the discipline name or 3-letter code granted by this card,
     *                   must not be null
     * @return a configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder disciplineMaster(String discipline) {
        Objects.requireNonNull(discipline, "Discipline is null");
        BiPredicate<Game, View> validTarget = allOf(isVampire(), not(hasSuperiorDiscipline(discipline)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> validTarget.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "disciplineMaster")
                                    .noSuchElement("Subject is missing for discipline master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    if (card.providedAttributeEffects(targetMinion).isEmpty()) {
                        String sourceName = card.optionalCard().map(Card::name).orElse(null);
                        disciplineMasterEffects(discipline, sourceName).forEach(card::addAttributeEffect);
                    }
                    targetMinion.attachView(card);
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on any controlled vampire (ready or in torpor) that does not already
     * have an archetype.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster() {
        return ArchetypeMasterActions.archetypeMaster();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on a controlled vampire without an existing archetype.
     *
     * @param readyOnly {@code true} if the target vampire must be in
     *                  {@link Region#READY}
     * @param trifle    {@code true} if the card is a Trifle (refunds 1 master
     *                  action on play)
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster(boolean readyOnly, boolean trifle) {
        return ArchetypeMasterActions.archetypeMaster(readyOnly, trifle);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on a controlled vampire without an existing archetype.
     *
     * @param readyOnly  {@code true} if the target vampire must be in
     *                   {@link Region#READY}
     * @param trifle     {@code true} if the card is a Trifle (refunds 1 master
     *                   action on play)
     * @param sabbatOnly {@code true} if the target vampire must belong to
     *                   {@link Sect#SABBAT}
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster(boolean readyOnly, boolean trifle, boolean sabbatOnly) {
        return ArchetypeMasterActions.archetypeMaster(readyOnly, trifle, sabbatOnly);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a unique Salubri
     * {@code Archetype}
     * Master card placed on a controlled Salubri vampire without an existing
     * archetype.
     *
     * @param poolCost        pool cost to play the card (0 if free)
     * @param independentOnly {@code true} if the target Salubri must be
     *                        {@link Sect#INDEPENDENT}
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder salubriArchetypeMaster(int poolCost, boolean independentOnly) {
        return ArchetypeMasterActions.salubriArchetypeMaster(poolCost, independentOnly);
    }

    /**
     * Creates the provided action definition for {@code Saulot's Avenging Fist},
     * allowing the
     * attached Salubri to enter combat with a non-Salubri vampire as a directed
     * action (+1 stealth
     * if targeting a Tremere).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsAvengingFistRush() {
        return ArchetypeMasterActions.saulotsAvengingFistRush();
    }

    /**
     * Creates the provided game action definition for
     * {@code Saulot's Guiding Wisdom}, allowing
     * the attached Salubri to lock during any referendum to force a vampire to
     * abstain.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsGuidingWisdomAbstain() {
        return ArchetypeMasterActions.saulotsGuidingWisdomAbstain();
    }

    /**
     * Creates the provided game action definition for
     * {@code Saulot's Guiding Wisdom}, allowing
     * the attached Salubri to lock once per turn before range is determined to end
     * a combat
     * involving another minion controlled by its Methuselah.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsGuidingWisdomEndCombat() {
        return ArchetypeMasterActions.saulotsGuidingWisdomEndCombat();
    }

    /**
     * Creates the provided action definition for {@code Saulot's Healing Touch},
     * allowing the
     * attached Salubri to add 1 blood or life to another ready minion (not to
     * exceed starting life)
     * as a +1 stealth undirected action.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsHealingTouchHeal() {
        return ArchetypeMasterActions.saulotsHealingTouchHeal();
    }

    /**
     * Creates the provided game action definition for {@code Curmudgeon} allowing
     * its
     * controller to choose a minion controlled by their prey during the prey's
     * unlock phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder curmudgeonChooseTarget() {
        return ArchetypeMasterActions.curmudgeonChooseTarget();
    }

    /**
     * Creates the standard game action definition for the {@code Dabbler}
     * post-action prompt
     * letting the controller choose between gaining 1 blood or burning 1 blood to
     * unlock.
     *
     * @return the {@link GameActionDefinition} for the Dabbler choice prompt
     */
    public static GameActionDefinition dabblerChoice() {
        return ArchetypeMasterActions.dabblerChoice();
    }

    /**
     * Records any card disciplines printed on {@code sourceCard} onto
     * {@code action}
     * in {@link Attributes#ACTION_DISCIPLINES_USED} for {@code Dabbler}.
     *
     * @param action     the active {@link ActionView}, may be {@code null}
     * @param sourceCard the card view played during the action, may be {@code null}
     */
    public static void recordActionDisciplines(ActionView action, View sourceCard) {
        ArchetypeMasterActions.recordActionDisciplines(action, sourceCard);
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when a minion action
     * resolves
     * successfully ({@code Perfectionist}, {@code Cavalier}, and
     * {@code Capitalist}), and marks
     * {@link Attributes#SUCCEEDED_ACTION_THIS_TURN} for {@code Loner}.
     *
     * @param game    the current game instance
     * @param action  the successfully resolved minion action
     * @param effects attached action effects from {@code action}
     */
    public static void applySuccessfulActionArchetypes(
            Game game, ActionView action, List<ActionEffectView> effects) {
        ArchetypeMasterActions.applySuccessfulActionArchetypes(game, action, effects);
    }

    /**
     * Applies {@code Archetype} triggers fired when a minion action is blocked
     * before combat
     * begins ({@code Rebel} and {@code Curmudgeon}).
     *
     * @param game    the current game instance
     * @param action  the blocked minion action
     * @param blocker the blocking minion view, may be {@code null}
     */
    public static void applyBlockedActionArchetypes(Game game, ActionView action, View blocker) {
        ArchetypeMasterActions.applyBlockedActionArchetypes(game, action, blocker);
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when combat ends
     * ({@code Bravo}, {@code Monster}, and {@code Sociopath}).
     *
     * @param game              the current game instance
     * @param actingMinionId    UUID of the acting combatant
     * @param defendingMinionId UUID of the defending combatant
     * @param action            optional parent action (still
     *                          {@link ActionState#IN_COMBAT} or null)
     */
    public static void applyPostCombatArchetypes(
            Game game, UUID actingMinionId, UUID defendingMinionId, ActionView action) {
        ArchetypeMasterActions.applyPostCombatArchetypes(game, actingMinionId, defendingMinionId, action);
    }

    /**
     * Applies once-per-turn {@code Creep Show} archetype triggers when an opposing
     * minion in combat
     * plays a {@link StrikeKind#DODGE} or {@link StrikeKind#COMBAT_ENDS} strike.
     *
     * @param game               the current game instance
     * @param self               the minion opposing the strike
     * @param opponent           the minion playing the strike
     * @param opponentStrikeKind the resolved strike kind of {@code opponent}
     */
    public static void applyStrikeArchetypes(
            Game game, View self, View opponent, StrikeKind opponentStrikeKind) {
        ArchetypeMasterActions.applyStrikeArchetypes(game, self, opponent, opponentStrikeKind);
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when a referendum
     * resolves
     * ({@code Guru} when the calling vampire's referendum passes, and
     * {@code Traditionalist}
     * when a vampire casts votes or ballots against a referendum that fails).
     *
     * @param game       the current game instance
     * @param referendum the resolved referendum
     * @param outcome    the referendum outcome ({@link ReferendumOutcome#PASSED} or
     *                   {@link ReferendumOutcome#FAILED})
     */
    public static void applyReferendumArchetypes(
            Game game, ReferendumView referendum, ReferendumOutcome outcome) {
        ArchetypeMasterActions.applyReferendumArchetypes(game, referendum, outcome);
    }

    /**
     * Applies the {@code Loner} archetype trigger at the start of
     * {@code activePlayer}'s
     * {@link Phase#INFLUENCE} if exactly one controlled minion attempted an action
     * this turn,
     * succeeded, and is ready.
     *
     * @param game         the current game instance
     * @param activePlayer the active Methuselah entering {@link Phase#INFLUENCE}
     */
    public static void applyInfluencePhaseArchetypes(Game game, PlayerView activePlayer) {
        ArchetypeMasterActions.applyInfluencePhaseArchetypes(game, activePlayer);
    }

    /**
     * Applies the once-per-turn {@code Dabbler} archetype trigger after an action
     * resolves
     * (successful or not) during which the acting vampire used 3 or more distinct
     * disciplines
     * to play cards.
     *
     * @param game   the current game instance
     * @param action the resolved action
     */
    public static void applyPostActionArchetypes(Game game, ActionView action) {
        ArchetypeMasterActions.applyPostActionArchetypes(game, action);
    }

    /**
     * Applies {@code Conniver} archetype triggers when {@code victim} loses pool
     * during a turn
     * that is neither the {@code Conniver} controller's turn nor {@code victim}'s
     * turn.
     *
     * @param game   the current game instance
     * @param victim the Methuselah who lost pool
     */
    public static void applyPreyPoolLossArchetypes(Game game, PlayerView victim) {
        ArchetypeMasterActions.applyPreyPoolLossArchetypes(game, victim);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for the Sudden Reversal Master
     * card
     * (out-of-turn cancellation of another player's Master card).
     * Usable only during a {@link GameWindow#CANCEL_WINDOW} for a non-cancelled
     * {@link GameActionType#MASTER} action played by another player while the
     * reacting
     * player holds priority and has a remaining master phase action.
     * On evaluation, cancels the parent game action and moves the Sudden Reversal
     * card to
     * the ash heap.
     *
     * @return a configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder suddenReversal() {
        return MasterLocationActions.suddenReversal();
    }

    /**
     * Counts in-play, uncontested cards with {@code cardId} currently attached to
     * {@code host}.
     *
     * @param host   the host view, may be {@code null}
     * @param cardId card ID to match, may be {@code null}
     * @return count of matching attached cards
     */
    public static int countAttachedCards(View host, String cardId) {
        return MasterLocationActions.countAttachedCards(host, cardId);
    }

    /**
     * Counts all in-play, uncontested cards with {@code cardId} controlled by
     * {@code playerId}.
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId controller player UUID, may be {@code null}
     * @param cardId   card ID to match, may be {@code null}
     * @return count of matching controlled cards in play
     */
    public static int countControlledCardsInPlay(Game game, UUID playerId, String cardId) {
        return MasterLocationActions.countControlledCardsInPlay(game, playerId, cardId);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Life in the City}
     * (Trifle Master adding 1 blood to any ready vampire).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lifeInTheCityMaster() {
        return MasterLocationActions.lifeInTheCityMaster();
    }

    /**
     * Creates the provided game action definition for {@code Failsafe}
     * (if controller has fewer than 3 pool, use a master phase action to burn this
     * card and gain 4 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder failsafeBurnForPool() {
        return MasterLocationActions.failsafeBurnForPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Galaric's Legacy}
     * (Trifle Master placed on a ready non-titled, non-Anarch vampire you control
     * to make them Anarch).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder galaricsLegacyMaster() {
        return MasterLocationActions.galaricsLegacyMaster();
    }

    /**
     * Creates the provided game action definition for {@code The Coven}
     * (lock to add 2 blood to a ready vampire you control).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theCovenAddBlood() {
        return MasterLocationActions.theCovenAddBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Vessel}
     * (1 pool Trifle Master placed on a vampire, optionally burning a
     * {@code Blood Doll}).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselMaster() {
        return MasterLocationActions.vesselMaster();
    }

    /**
     * Creates the provided game action definition for {@code Vessel} moving 1 blood
     * from the
     * attached vampire to its controller's pool during that controller's unlock
     * phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselBloodToPool() {
        return MasterLocationActions.vesselBloodToPool();
    }

    /**
     * Creates the provided game action definition for {@code Vessel} moving 1 pool
     * from the
     * attached vampire's controller to the vampire during that controller's unlock
     * phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselPoolToBlood() {
        return MasterLocationActions.vesselPoolToBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Villein}
     * (Trifle Master placed on a controlled vampire to move 2 to 5 blood to pool,
     * costing +1 pool per existing {@code Villein} on that vampire and surcharging
     * future {@code Minion Tap}s).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder villeinMaster() {
        return MasterLocationActions.villeinMaster();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Wash}
     * (out-of-turn Trifle cancelling a predator or prey's Master card and refunding
     * their master phase action immediately or at their next master phase).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wash() {
        return MasterLocationActions.wash();
    }

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 1 transfer during Influence phase to draw 1 crypt card and remove an
     * uncontrolled
     * crypt card from the game).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewCycleCrypt() {
        return MasterLocationActions.widerViewCycleCrypt();
    }

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 4 transfers during Influence phase to burn this card and gain 2 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewBurnForPool() {
        return MasterLocationActions.widerViewBurnForPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing a Location Hunting
     * Ground Master card
     * from hand into play attached to the controlling player, deducting
     * {@code poolCost} and checking
     * an optional {@code extraPlayRequirement}.
     *
     * @param poolCost             pool cost paid when playing the card ({@code 0}
     *                             if free)
     * @param extraPlayRequirement additional requirement on play (e.g. controlling
     *                             a ready vampire of a
     *                             specific clan or path), or {@code null} if none
     * @return configured Master play action builder
     */
    public static GameActionDefinitionBuilder huntingGroundPlay(
            int poolCost,
            BiPredicate<Game, View> extraPlayRequirement) {
        return MasterLocationActions.huntingGroundPlay(poolCost, extraPlayRequirement);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing a Clan Hunting
     * Ground Master card
     * from hand into play, requiring the Methuselah to pay {@code poolCost} and
     * control a ready
     * vampire of {@code clan}.
     *
     * @param clan     required clan name, must not be null
     * @param poolCost pool cost paid when playing the card
     * @return configured Master play action builder
     */
    public static GameActionDefinitionBuilder clanHuntingGroundPlay(String clan, int poolCost) {
        return MasterLocationActions.clanHuntingGroundPlay(clan, poolCost);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for the standard in-play
     * Hunting Ground unlock-phase
     * action granting 1 blood (capped at capacity) to any ready controlled vampire
     * that has not yet
     * gained blood from a hunting ground during this unlock phase.
     *
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood() {
        return MasterLocationActions.huntingGroundGainBlood();
    }

    static boolean isControlledBy(View view, UUID playerId) {
        return MasterLocationActions.isControlledBy(view, playerId);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Hunting Ground
     * unlock-phase
     * action granting 1 blood (capped at capacity) to an eligible ready controlled
     * vampire satisfying
     * {@code targetVampireRequirement} that has not yet gained blood from a hunting
     * ground this turn.
     *
     * @param targetVampireRequirement additional requirement tested against the
     *                                 recipient vampire, or
     *                                 {@code null} to allow any ready controlled
     *                                 vampire
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood(BiPredicate<Game, View> targetVampireRequirement) {
        return MasterLocationActions.huntingGroundGainBlood(targetVampireRequirement);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Hunting Ground
     * unlock-phase action granting {@code bloodAmount} blood (capped at capacity)
     * to an eligible ready controlled vampire satisfying {@code targetVampireRequirement}.
     *
     * @param targetVampireRequirement additional requirement tested against the recipient vampire, or {@code null}
     * @param bloodAmount              amount of blood to gain
     * @return configured in-play Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder huntingGroundGainBlood(
            BiPredicate<Game, View> targetVampireRequirement,
            int bloodAmount) {
        return MasterLocationActions.huntingGroundGainBlood(targetVampireRequirement, bloodAmount);
    }

    /**
     * Creates the unlock-phase action for Jungle Hunting Ground ({@code 101030})
     * that locks the
     * location to store 1 blood counter when it currently has fewer than 3 blood.
     *
     * @return configured add-blood action builder
     */
    public static GameActionDefinitionBuilder jungleHuntingGroundAddBlood() {
        return MasterLocationActions.jungleHuntingGroundAddBlood();
    }

    /**
     * Creates the unlock-phase action for Jungle Hunting Ground ({@code 101030})
     * that locks the
     * location to move all stored blood (capped at capacity) to an eligible ready
     * Laibon vampire.
     *
     * @return configured move-blood action builder
     */
    public static GameActionDefinitionBuilder jungleHuntingGroundMoveBlood() {
        return MasterLocationActions.jungleHuntingGroundMoveBlood();
    }

    /**
     * Creates the unlock-phase action for Poacher's Hunting Ground
     * ({@code 101404}), allowing the
     * controlling Methuselah to give 1 blood (capped at capacity) to up to
     * {@code X} ready Anarch
     * vampires per unlock phase, where {@code X} is the number of non-derivative
     * hunting grounds
     * currently controlled by other Methuselahs.
     *
     * @return configured Poacher's Hunting Ground unlock action builder
     */
    public static GameActionDefinitionBuilder poachersHuntingGroundGainBlood() {
        return MasterLocationActions.poachersHuntingGroundGainBlood();
    }

    static List<UUID> eligibleHuntingGroundTargets(
            Game game,
            PlayerView player,
            BiPredicate<Game, View> extraFilter) {
        return MasterLocationActions.eligibleHuntingGroundTargets(game, player, extraFilter);
    }

    /**
     * Deducts {@code amount} blood counters from {@code minion} (floored at
     * {@code 0}).
     *
     * @param minion the minion paying blood, may be {@code null}
     * @param amount the positive amount of blood to pay
     */
    public static void payBlood(View minion, int amount) {
        if (minion == null || amount <= 0) {
            return;
        }
        if (CardRequirements.paysBloodWithLife(minion)) {
            int remaining = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - amount);
            minion.set(Attributes.LIFE, remaining);
            if (remaining <= 0 && minion.isInPlay()) {
                minion.moveTo(Region.ASH_HEAP);
                minion.game().reconcile();
            }
            return;
        }
        int current = minion.optionalInteger(Attributes.BLOOD, 0);
        minion.set(Attributes.BLOOD, Math.max(0, current - amount));
    }

    /**
     * Returns the total conviction available on an Imbued minion, summing explicit
     * {@link Attributes#CONVICTION} counters and attached in-play {@code Conviction} cards.
     *
     * @param minion the minion view to inspect, may be {@code null}
     * @return non-negative conviction count
     */
    public static int convictionCount(View minion) {
        if (minion == null) {
            return 0;
        }
        int counters = Math.max(0, minion.optionalInteger(Attributes.CONVICTION, 0));
        int attachedConvictions = (int) minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Conviction".equals(c.get(Card.TYPE)))
                        .orElse(false))
                .count();
        return counters + attachedConvictions;
    }

    /**
     * Adds {@code amount} conviction counters to an Imbued minion.
     *
     * @param minion the Imbued minion, may be {@code null}
     * @param amount positive number of conviction counters to add
     */
    public static void addConviction(View minion, int amount) {
        if (minion == null || amount <= 0) {
            return;
        }
        int current = Math.max(0, minion.optionalInteger(Attributes.CONVICTION, 0));
        minion.set(Attributes.CONVICTION, current + amount);
    }

    /**
     * Deducts {@code amount} conviction from an Imbued minion, spending explicit
     * {@link Attributes#CONVICTION} counters first and burning attached in-play
     * {@code Conviction} cards to the ash heap for any remaining cost.
     *
     * @param minion the Imbued minion paying conviction, may be {@code null}
     * @param amount positive conviction cost to pay
     */
    public static void payConviction(View minion, int amount) {
        if (minion == null || amount <= 0) {
            return;
        }
        int remaining = amount;
        int currentCounters = Math.max(0, minion.optionalInteger(Attributes.CONVICTION, 0));
        if (currentCounters > 0) {
            int spentFromCounters = Math.min(currentCounters, remaining);
            minion.set(Attributes.CONVICTION, currentCounters - spentFromCounters);
            remaining -= spentFromCounters;
        }
        if (remaining > 0) {
            List<View> attachedConvictions = minion.attachedViews().stream()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .filter(v -> v.optionalCard()
                            .map(c -> "Conviction".equals(c.get(Card.TYPE)))
                            .orElse(false))
                    .toList();
            for (View conv : attachedConvictions) {
                if (remaining <= 0) {
                    break;
                }
                burnPermanentToAshHeap(minion.game(), conv);
                remaining--;
            }
            if (minion.game() != null) {
                minion.game().reconcile();
            }
        }
    }

    /**
     * Deducts {@code amount} blood counters from the {@code actionView}'s subject
     * minion.
     *
     * @param actionView the committed game action view, may be {@code null}
     * @param amount     the positive amount of blood to pay
     */
    public static void paySubjectBlood(GameActionView actionView, int amount) {
        if (actionView == null || amount <= 0) {
            return;
        }
        actionView.subject().ifPresent(subject -> payBlood(subject, amount));
    }

    /**
     * Deducts {@code amount} pool counters from {@code player}. Any resulting oust
     * when pool drops to
     * {@code 0} or less is handled asynchronously by
     * {@link net.vekn.vtes.events.CheckGameStateEvent}.
     *
     * @param game   the game instance, may be {@code null}
     * @param player the player paying pool, may be {@code null}
     * @param amount the positive amount of pool to pay
     */
    public static void payPool(Game game, PlayerView player, int amount) {
        if (player == null || player.isOusted() || amount <= 0) {
            return;
        }
        player.set(Attributes.POOL, player.pool() - amount);
        if (game != null) {
            game.view().currentAction().ifPresent(action -> {
                UUID preyId = game.view().player(action.actingPlayerId())
                        .optionalId(Attributes.PREY)
                        .orElse(null);
                if (player.id().equals(preyId)) {
                    action.set(Attributes.PREY_POOL_BURNED_IN_ACTION, true);
                }
            });
        }
    }

    static void applyVenceslavaPostAction(Game game, ActionView action) {
        if (!action.optionalBoolean(Attributes.PREY_POOL_BURNED_IN_ACTION, false)) {
            return;
        }
        View actor = action.actingMinion()
                .filter(m -> m.isInPlay() && !m.isContested())
                .filter(m -> "201776".equals(m.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
        if (actor == null) {
            return;
        }
        PlayerView actingPlayer = action.actingPlayer().orElse(null);
        if (actingPlayer == null || actingPlayer.isOusted()) {
            return;
        }
        int currentRound = game.view().optionalInteger(Attributes.ROUND, 0);
        if (actor.optionalInteger(Attributes.VENCESLAVA_POOL_ROUND, -1) == currentRound) {
            return;
        }
        actor.set(Attributes.VENCESLAVA_POOL_ROUND, currentRound);
        actingPlayer.set(Attributes.POOL, actingPlayer.pool() + 1);
    }

    /**
     * Grants {@code amount} blood counters to {@code view} (no-op if non-positive).
     *
     * @param view   the minion or uncontrolled vampire gaining blood, may be
     *               {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void gainBlood(View view, int amount) {
        if (view == null || amount <= 0) {
            return;
        }
        view.set(Attributes.BLOOD, view.optionalInteger(Attributes.BLOOD, 0) + amount);
    }

    /**
     * Deducts {@code amount} blood counters from the {@code action}'s acting
     * minion.
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of blood to pay
     */
    public static void payActingMinionBlood(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        action.actingMinion().ifPresent(minion -> payBlood(minion, amount));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID matching the
     * currently
     * declared blocking minion on the active {@link ActionView}, optionally
     * restricted
     * to minions controlled by the reacting player.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be
     *                       controlled by
     *                       the reacting player
     * @return action-aware blocking minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(boolean ownControlOnly) {
        return blockingMinionTargetValidator(ownControlOnly, (game, target) -> true);
    }

    /**
     * Returns an argument validator requiring a non-blank UUID matching the
     * currently
     * declared blocking minion on the active {@link ActionView}, optionally
     * restricted
     * to minions controlled by the reacting player and satisfying
     * {@code requirement}.
     *
     * @param ownControlOnly {@code true} to require the blocking minion to be
     *                       controlled by
     *                       the reacting player
     * @param requirement    additional requirement predicate tested against the
     *                       blocking
     *                       minion, must not be null
     * @return action-aware blocking minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> blockingMinionTargetValidator(
            boolean ownControlOnly,
            BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, "requirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                Optional<UUID> activeBlockerId = game.view().currentAction()
                        .flatMap(ActionView::blockingMinionId);
                if (!Optional.of(targetId).equals(activeBlockerId)) {
                    return false;
                }
                View target = game.getView(targetId);
                if (ownControlOnly && !target.optionalId(Attributes.CONTROLLER)
                        .map(actionView.controllerId()::equals)
                        .orElse(false)) {
                    return false;
                }
                return requirement.test(game, target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Tests whether {@code candidate} is a locked, ready minion eligible to unlock
     * and
     * attempt a normal (or passive cross-table) block against the active
     * {@link ActionView} right now.
     *
     * @param game      the game instance
     * @param candidate the locked candidate blocking minion view
     * @return {@code true} if {@code candidate} may unlock and attempt to block
     */
    public static boolean canMinionAttemptUnlockBlock(Game game, View candidate) {
        if (game == null || candidate == null
                || !isMinion().test(game, candidate)
                || !isReady().test(game, candidate)
                || !CardRequirements.isLocked().test(game, candidate)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.SELECT_BLOCKERS
                || action.blockingMinionId().isPresent()) {
            return false;
        }
        UUID controllerId = candidate.optionalId(Attributes.CONTROLLER).orElse(null);
        if (controllerId == null
                || !Optional.of(controllerId).equals(action.impulsePlayerId())
                || controllerId.equals(action.actingPlayerId())
                || action.hasDeclinedBlocks(controllerId)
                || action.hasAttemptedBlock(candidate.id())
                || action.isBlockingForbidden(candidate)) {
            return false;
        }
        return Optional.of(controllerId).equals(action.currentBlockingPlayerId())
                || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(candidate));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a locked
     * minion
     * controlled by the reacting player that can unlock and attempt to block right
     * now and
     * satisfies {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the target
     *                          minion,
     *                          must not be null
     * @return action-aware unlock-and-block target validation predicate
     */
    public static BiPredicate<GameActionView, String> unlockAndBlockTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, "minionRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                View target = game.getView(targetId);
                return target.optionalId(Attributes.CONTROLLER)
                        .map(actionView.controllerId()::equals)
                        .orElse(false)
                        && canMinionAttemptUnlockBlock(game, target)
                        && minionRequirement.test(game, target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a minion
     * ({@link net.vekn.vtes.cards.CardRequirements#isMinion()}) satisfying
     * {@code minionRequirement}.
     *
     * @param minionRequirement additional requirement tested against the minion
     *                          target, must not be null
     * @return action-aware minion target validation predicate
     */
    public static BiPredicate<GameActionView, String> minionTargetValidator(
            BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, "minionRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isMinion().test(actionView.game(), target)
                        && minionRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire controlled by
     * the acting player that also satisfies {@code vampireRequirement}.
     *
     * @param vampireRequirement additional requirement tested against the vampire
     *                           target, must not be null
     * @return action-aware controlled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> controlledVampireTargetValidator(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                UUID controllerId = actionView.controllerId();
                return target.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                        && isVampire().test(actionView.game(), target)
                        && vampireRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a strictly positive integer amount no
     * greater than
     * the current blood counters on the {@link Attributes#TARGET_MINION} gathered
     * earlier in
     * {@code actionView} (for cards like Minion Tap).
     *
     * @return action-aware Minion Tap amount validation predicate
     */
    public static BiPredicate<GameActionView, String> minionTapAmountValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() <= 0) {
                return false;
            }
            Optional<UUID> targetId = actionView.optionalId(Attributes.TARGET_MINION);
            if (targetId.isEmpty()) {
                return false;
            }
            try {
                View target = actionView.game().getView(targetId.get());
                return amount.get() <= target.optionalInteger(Attributes.BLOOD, 0);
            } catch (EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Moves the played library card backing a non-permanent Master
     * {@link GameActionView} from
     * {@link Region#AS_IS_PLAYED} to the owner's {@link Region#ASH_HEAP} and
     * reconciles owner/controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     */
    public static void discardPlayedMasterCard(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        resolvePlayedCard(actionView).ifPresent(card -> {
            UUID ownerId = card.optionalId(Attributes.OWNER).orElse(null);
            UUID controllerId = card.optionalId(Attributes.CONTROLLER).orElse(null);
            PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
            PlayerView controllerPlayer = resolvePlayerView(game, controllerId);
            if (ownerPlayer != null) {
                card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
            }
            card.moveTo(Region.ASH_HEAP);
            if (ownerPlayer != null) {
                ownerPlayer.reconcile();
            }
            if (controllerPlayer != null && !controllerPlayer.id().equals(ownerId)) {
                controllerPlayer.reconcile();
            }
        });
    }

    /**
     * Moves the played library card backing a permanent Master
     * {@link GameActionView} into
     * {@link Region#IN_PLAY}, attaches it to {@code host}, checks unique card
     * contest status, and
     * reconciles the controller.
     *
     * @param game       the game instance, may be {@code null}
     * @param actionView the resolved Master game action view, may be {@code null}
     * @param host       the host minion or player view receiving this permanent,
     *                   may be {@code null}
     */
    public static void putPlayedMasterInPlay(Game game, GameActionView actionView, View host) {
        if (game == null || actionView == null || host == null) {
            return;
        }
        resolvePlayedCard(actionView).ifPresent(card -> {
            card.moveTo(Region.IN_PLAY);
            host.attachView(card);
            game.checkContest(card);
            card.optionalId(Attributes.CONTROLLER)
                    .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                    .ifPresent(PlayerView::reconcile);
        });
    }

    /**
     * Resolves a successful Equip Equipment or Employ Retainer minion action by
     * deducting the
     * blood/pool cost on success, setting optional {@code effectLevel} and
     * {@link Attributes#LIFE},
     * moving the card to {@link Region#IN_PLAY}, attaching it to the acting minion,
     * checking
     * unique card contest status, and reconciling affected players.
     *
     * @param game        the game instance, may be {@code null}
     * @param action      the ongoing minion action view, may be {@code null}
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param life        retainer starting life counters ({@code 0} if
     *                    none/equipment)
     * @param effectLevel play-mode effect level marker to persist on the card, or
     *                    {@code null}
     */
    public static void resolveEquipOrEmployAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actingMinion = actorOpt.get();
        if (Boolean.parseBoolean(actingMinion.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return;
        }
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        if (life > 0) {
            card.set(Attributes.LIFE, life);
        }
        card.moveTo(Region.IN_PLAY);
        actingMinion.attachView(card);
        game.checkContest(card);
        String actorName = actingMinion.optionalCard().map(Card::name).orElse("Minion");
        String cardName = card.optionalCard().map(Card::name).orElse("card");
        boolean isRetainer = card.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
        String verb = isRetainer ? "employed " : "equipped ";
        String lifeSuffix = life > 0 ? " (" + life + " life)" : "";
        game.view().appendCurrentActionLogDetail(actorName + " " + verb + cardName + lifeSuffix);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        card.optionalId(Attributes.CONTROLLER)
                .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                .filter(p -> !action.actingPlayerId().equals(p.id()))
                .ifPresent(PlayerView::reconcile);
    }

    /**
     * Returns a provider usability predicate restricting an in-hand card's action
     * to the
     * {@link Region#HAND} region so recruitment or play-from-hand actions never
     * appear on
     * copies already in play or uncontrolled.
     *
     * @return hand-region provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate handProviderUsable() {
        return (game, provider, subject) -> {
            if (provider == null) {
                return false;
            }
            if (subject != null) {
                String cardType = provider.optionalCard().map(c -> c.get(Card.TYPE)).orElse(null);
                if (Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                        && ("Equipment".equals(cardType) || "Retainer".equals(cardType))) {
                    return false;
                }
                if ("Equipment".equals(cardType)
                        && "102326".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return false;
                }
                if (("Ally".equals(cardType) || "Retainer".equals(cardType))
                        && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                && !att.isContested()
                                && "100526".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
                    return false;
                }
            }
            Region region = provider.optionalEnum(Attributes.REGION, Region.class, null);
            if (region == Region.HAND) {
                return true;
            }
            if (region != Region.REMOVED || subject == null || game == null
                    || !hasClan("Tzimisce").test(game, subject)) {
                return false;
            }
            return provider.attachedToId()
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .filter(chamber -> chamber.isInPlay()
                            && !chamber.isContested()
                            && CARD_FLESHFORGE_CHAMBER.equals(chamber.optionalString(Attributes.CARD_ID).orElse(null))
                            && chamber.controllerId().equals(subject.controllerId()))
                    .isPresent();
        };
    }

    /**
     * Returns a provider usability predicate restricting an in-play permanent's own
     * ability
     * strictly to that uncontested in-play entity acting for itself.
     *
     * @return uncontested in-play self provider usability predicate
     */
    public static GameActionDefinitionBuilder.ProviderPredicate inPlaySelfProviderUsable() {
        return (game, provider, subject) -> provider != null
                && subject != null
                && provider.id().equals(subject.id())
                && provider.isInPlay()
                && !provider.isContested();
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code min..actingMinion.blood}
     * for variable-X blood-cost recruit actions such as {@code Reanimated Corpse}.
     *
     * @param argumentName target attribute name, must not be null
     * @param min          minimum allowed blood expenditure (inclusive)
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument variableBloodCostArgument(String argumentName, int min) {
        return NumberRangeArgument.builder(argumentName)
                .min(min)
                .max(actionView -> {
                    Game game = actionView.game();
                    return actionView.optionalId(Attributes.ACTING_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .or(actionView::subject)
                            .map(actor -> actor.optionalInteger(Attributes.BLOOD, 0))
                            .orElse(-1);
                })
                .unit("blood")
                .build();
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success.
     *
     * @param bloodCost   blood cost deducted from the acting minion on success
     * @param poolCost    pool cost deducted from the acting player on success
     * @param entersReady {@code true} if the ally enters {@link Region#READY}
     *                    immediately,
     *                    {@code false} for the normal {@link Region#UNCONTROLLED}
     *                    region
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady) {
        return recruitAllyActionDefinition(bloodCost, poolCost, entersReady, null, null, null, null);
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting an Ally card from hand
     * (undirected,
     * {@code +1} stealth) paying fixed blood and/or pool costs on success and
     * optionally overriding
     * base life/strength/bleed (for superior discipline play modes).
     *
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} if the ally enters {@link Region#READY}
     *                         immediately,
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional override for starting life, or {@code null}
     *                         to use card life
     * @param strengthOverride optional override for base strength, or {@code null}
     *                         to use card strength
     * @param bleedOverride    optional override for base bleed, or {@code null} to
     *                         use card bleed
     * @param effectLevel      optional play-mode effect level marker to persist, or
     *                         {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitAllyActionDefinition(
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        return ActionDefinition.builder()
                .baseStealth(1)
                .directed(false)
                .resolveAction((game, action) -> resolveRecruitAllyAction(
                        game, action, bloodCost, poolCost, entersReady,
                        lifeOverride, strengthOverride, bleedOverride, effectLevel));
    }

    /**
     * Creates an {@link ActionDefinition} for recruiting a variable-{@code X} blood
     * cost Ally card
     * from hand (undirected, {@code +1} stealth).
     *
     * @param entersReady {@code true} if the ally enters {@link Region#READY}
     *                    immediately
     * @param effectLevel optional play-mode effect level marker to persist, or
     *                    {@code null}
     * @return configured recruit ally action definition builder
     */
    public static ActionDefinition.Builder recruitVariableBloodAllyActionDefinition(
            boolean entersReady,
            String effectLevel) {
        return ActionDefinition.builder()
                .baseStealth(1)
                .directed(false)
                .variableBloodCost((game, action) -> Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0)))
                .resolveAction((game, action) -> {
                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                    resolveRecruitAllyAction(game, action, x, 0, entersReady, null, null, null, effectLevel);
                });
    }

    /**
     * Resolves a successful Recruit Ally minion action by deducting costs,
     * initializing basic ally
     * attributes ({@link Attributes#LIFE}, {@link Attributes#STRENGTH},
     * {@link Attributes#BLEED_AMOUNT},
     * plus optional passive {@link Attributes#STEALTH}/{@link Attributes#INTERCEPT}
     * and
     * {@code effectLevel}), moving the card to {@link Region#READY} or
     * {@link Region#UNCONTROLLED},
     * checking uniqueness contesting, and reconciling affected players.
     *
     * @param game             the game instance, may be {@code null}
     * @param action           the ongoing minion action view, may be {@code null}
     * @param bloodCost        blood cost deducted from the acting minion on success
     * @param poolCost         pool cost deducted from the acting player on success
     * @param entersReady      {@code true} to enter {@link Region#READY},
     *                         {@code false} for {@link Region#UNCONTROLLED}
     * @param lifeOverride     optional starting life override, or {@code null}
     * @param strengthOverride optional base strength override, or {@code null}
     * @param bleedOverride    optional base bleed override, or {@code null}
     * @param effectLevel      optional play-mode effect level marker, or
     *                         {@code null}
     */
    public static void resolveRecruitAllyAction(
            Game game,
            ActionView action,
            int bloodCost,
            int poolCost,
            boolean entersReady,
            Integer lifeOverride,
            Integer strengthOverride,
            Integer bleedOverride,
            String effectLevel) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        if (effectLevel != null) {
            card.setEffectLevel(effectLevel);
        }
        Card staticCard = card.optionalCard().orElse(null);
        int life = lifeOverride != null ? lifeOverride : parseCardStat(staticCard, Card.LIFE, 1);
        int strength = strengthOverride != null ? strengthOverride : parseCardStat(staticCard, Card.STRENGTH, 0);
        int bleed = bleedOverride != null ? bleedOverride : parseCardStat(staticCard, Card.BLEED, 0);
        int stealth = parseCardStat(staticCard, Card.STEALTH, 0);
        int intercept = parseCardStat(staticCard, Card.INTERCEPT, 0);

        card.set(Attributes.LIFE, life);
        card.set(Attributes.STRENGTH, strength);
        card.set(Attributes.BLEED_AMOUNT, bleed);
        if (stealth != 0) {
            card.set(Attributes.STEALTH, stealth);
        }
        if (intercept != 0) {
            card.set(Attributes.INTERCEPT, intercept);
        }

        if (entersReady) {
            card.moveTo(Region.READY);
        } else {
            card.optionalId(Attributes.CONTROLLER)
                    .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                    .ifPresent(ctrl -> card.set(Attributes.INDEX, ctrl.uncontrolled().size()));
            card.moveTo(Region.UNCONTROLLED);
        }
        action.actingMinion().ifPresent(actor -> actor.markUsedThisTurn("recruit_ally"));
        game.checkContest(card);
        String allyName = card.optionalCard().map(Card::name).orElse("Ally");
        game.view().appendCurrentActionLogDetail("recruited " + allyName + " (" + life + " life)");
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        card.optionalId(Attributes.CONTROLLER)
                .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                .filter(p -> !action.actingPlayerId().equals(p.id()))
                .ifPresent(PlayerView::reconcile);
    }

    static int parseCardStat(Card card, String attr, int fallback) {
        if (card == null) {
            return fallback;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return Integer.parseInt(raw.trim());
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's
     * enter-combat
     * {@code Ⓓ} action, strictly usable only by that uncontested ready Ally in
     * play.
     *
     * @param vampiresOnly      {@code true} if the ally can only enter combat with
     *                          a ready vampire
     * @param extraTargetFilter optional extra requirement on the target minion, or
     *                          {@code null}
     * @param lifeCost          optional life burned by the acting ally when the
     *                          action succeeds
     * @param baseStealth       innate stealth bonus on this enter-combat action
     * @return configured enter-combat game action builder
     */
    public static GameActionDefinitionBuilder allyEnterCombatAction(
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter,
            int lifeCost,
            int baseStealth) {
        BiPredicate<Game, View> usability = allOf(
                inPhase(Phase.MINION),
                isActivePlayer(),
                isReadyAndUnlocked(),
                (game, subject) -> subject != null
                        && (lifeCost <= 0 || subject.optionalInteger(Attributes.LIFE, 0) >= lifeCost)
                        && !eligibleAllyCombatTargets(game, subject, vampiresOnly, extraTargetFilter).isEmpty());
        return GameActionDefinitionBuilder.create()
                .name("Enter Combat")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(baseStealth)
                        .enterCombat()
                        .resolveAction((game, action) -> resolveAllyEnterCombatAction(game, action, lifeCost)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> actionView.subject()
                                .map(subj -> eligibleAllyCombatTargets(
                                        actionView.game(), subj, vampiresOnly, extraTargetFilter))
                                .orElse(List.of()))
                        .build())
                .assignable(isAlly())
                .usable(usability)
                .usable(inPlaySelfProviderUsable());
    }

    private static List<UUID> eligibleAllyCombatTargets(
            Game game,
            View actingAlly,
            boolean vampiresOnly,
            BiPredicate<Game, View> extraTargetFilter) {
        if (game == null || actingAlly == null) {
            return List.of();
        }
        UUID controllerId = actingAlly.optionalId(Attributes.CONTROLLER).orElse(null);
        return game.views()
                .filter(v -> !v.id().equals(actingAlly.id()))
                .filter(v -> isMinion().test(game, v))
                .filter(v -> isReady().test(game, v) && !v.isContested())
                .filter(v -> controllerId == null
                        || !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> !vampiresOnly || isVampire().test(game, v))
                .filter(v -> extraTargetFilter == null || extraTargetFilter.test(game, v))
                .map(View::id)
                .toList();
    }

    private static void resolveAllyEnterCombatAction(Game game, ActionView action, int lifeCost) {
        if (lifeCost > 0) {
            Optional<View> actorOpt = action.actingMinion();
            if (actorOpt.isEmpty()) {
                return;
            }
            View ally = actorOpt.get();
            int nextLife = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - lifeCost);
            ally.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                ally.burn(Region.ASH_HEAP);
                return;
            }
        }
        resolveEnterCombatAction(game, action);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an in-play Ally's action to
     * gain
     * {@code amount} life (undirected), strictly usable only by that uncontested
     * ready Ally.
     *
     * @param amount      positive life gained on resolution
     * @param baseStealth innate stealth bonus on the action
     * @return configured gain-life game action builder
     */
    public static GameActionDefinitionBuilder allyGainLifeAction(int amount, int baseStealth) {
        return GameActionDefinitionBuilder.create()
                .name("Gain Life")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(baseStealth)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(ally -> {
                            if (amount > 0) {
                                ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + amount);
                            }
                        })))
                .assignable(isAlly())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable(inPlaySelfProviderUsable());
    }

    /**
     * Creates a {@link TriggerDefinitionBuilder} for an Ally's unlock-phase
     * self-heal trigger,
     * gaining {@code amount} life capped at its printed starting {@link Card#LIFE}
     * when currently
     * below starting life at the start of its controller's {@link Phase#UNLOCK}.
     *
     * @param amount positive maximum life healed per unlock phase
     * @return configured trigger definition builder
     */
    public static TriggerDefinitionBuilder allyUnlockPhaseHealTrigger(int amount) {
        return TriggerDefinitionBuilder.create()
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(ally -> ally.isInPlay() && !ally.isContested())
                        .ifPresent(ally -> {
                            int maxLife = ally.optionalCard()
                                    .map(card -> parseCardStat(card, Card.LIFE, 0))
                                    .orElse(0);
                            int currentLife = ally.optionalInteger(Attributes.LIFE, 0);
                            if (maxLife > 0 && currentLife < maxLife && amount > 0) {
                                ally.set(Attributes.LIFE, Math.min(maxLife, currentLife + amount));
                            }
                        }));
    }

    private static Optional<View> resolvePlayedCard(GameActionView actionView) {
        return actionView.provider()
                .filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))
                .or(() -> actionView.provider().filter(v -> v.type() == EntityType.CARD))
                .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD));
    }

    static PlayerView resolvePlayerView(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return null;
        }
        return game.views()
                .filter(v -> playerId.equals(v.id()))
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .findFirst()
                .orElse(null);
    }

    /**
     * Grants {@code amount} pool counters from the blood bank to the
     * {@code action}'s acting player
     * if still active (non-ousted).
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of pool to gain
     */
    public static void gainActingPlayerPool(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        action.actingPlayer()
                .filter(player -> !player.isOusted())
                .ifPresent(player -> player.set(Attributes.POOL, player.pool() + amount));
    }

    /**
     * Adds {@code amount} blood counters from the blood bank to {@code action}'s
     * {@link Attributes#TARGET_CARD} if it remains in {@link Region#UNCONTROLLED}
     * controlled
     * by the acting player.
     *
     * @param action the ongoing action view, may be {@code null}
     * @param amount the positive amount of blood to add
     */
    public static void addBloodToUncontrolledTarget(ActionView action, int amount) {
        if (action == null || amount <= 0) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        action.targetCard()
                .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(target -> target.optionalId(Attributes.CONTROLLER).map(actingPlayerId::equals).orElse(false))
                .ifPresent(target -> gainBlood(target, amount));
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player that also
     * satisfies
     * {@code vampireRequirement}.
     *
     * @param vampireRequirement additional predicate tested against the
     *                           uncontrolled vampire target,
     *                           must not be null
     * @return action-aware uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> uncontrolledVampireTargetValidator(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                UUID controllerId = actionView.controllerId();
                return target.optionalId(Attributes.CONTROLLER).map(controllerId::equals).orElse(false)
                        && isVampire().test(actionView.game(), target)
                        && inRegion(Region.UNCONTROLLED).test(actionView.game(), target)
                        && vampireRequirement.test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a
     * vampire in
     * {@link Region#UNCONTROLLED} controlled by the acting player whose evaluated
     * capacity is
     * strictly less than the acting minion's evaluated capacity.
     *
     * @return action-aware younger uncontrolled vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerUncontrolledVampireTargetValidator() {
        BiPredicate<GameActionView, String> uncontrolledVampire = uncontrolledVampireTargetValidator(isVampire());
        return (actionView, valueStr) -> {
            if (!uncontrolledVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire.
     *
     * @return action-aware ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> readyVampireTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID targetId = UUID.fromString(valueStr.trim());
                View target = actionView.game().getView(targetId);
                return isVampire().test(actionView.game(), target)
                        && isReady().test(actionView.game(), target);
            } catch (IllegalArgumentException | EngineNoSuchElementException e) {
                return false;
            }
        };
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing a ready
     * vampire whose
     * evaluated capacity is strictly less than the acting minion's evaluated
     * capacity.
     *
     * @return action-aware younger ready vampire target validation predicate
     */
    public static BiPredicate<GameActionView, String> youngerReadyVampireTargetValidator() {
        BiPredicate<GameActionView, String> readyVampire = readyVampireTargetValidator();
        return (actionView, valueStr) -> {
            if (!readyVampire.test(actionView, valueStr)) {
                return false;
            }
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            if (actorOpt.isEmpty()) {
                return false;
            }
            View target = actionView.game().getView(UUID.fromString(valueStr.trim()));
            int targetCap = target.integerValue(Attributes.CAPACITY, 0).value();
            int actorCap = actorOpt.get().integerValue(Attributes.CAPACITY, 0).value();
            return targetCap < actorCap;
        };
    }

    /**
     * Returns a block restriction predicate forbidding the minion identified by
     * {@link Attributes#TARGET_MINION} on the attached effect from blocking the
     * host action.
     *
     * @return block restriction predicate matching {@link Attributes#TARGET_MINION}
     */
    public static BlockRestrictionPredicate forbidTargetMinionBlock() {
        return (game, action, effectView, candidateMinion) -> effectView.optionalId(Attributes.TARGET_MINION)
                .map(candidateMinion.id()::equals)
                .orElse(false);
    }

    /**
     * Returns an attach callback recording the currently declared blocking minion
     * onto
     * {@link Attributes#TARGET_MINION} of the attached effect so block restriction
     * enforcement
     * immediately fails the current block attempt and prevents re-blocking.
     *
     * @return attach callback causing the active block attempt to fail
     */
    public static ActionEffectConsumer failCurrentBlockOnAttach() {
        return (game, action, effectView) -> action.blockingMinionId()
                .ifPresent(blockerId -> effectView.set(Attributes.TARGET_MINION, blockerId));
    }

    /**
     * Returns an action-context condition matching only while the current block
     * attempt equals the
     * attached effect's {@link net.vekn.vtes.views.ActionEffectView#blockAttempt()}
     * and a blocker is active.
     *
     * @return active block-attempt condition predicate
     */
    public static ActionContextCondition currentBlockAttemptActive() {
        return (game, action, effectView) -> action.blockAttempt() == effectView.blockAttempt()
                && action.blockingMinionId().isPresent();
    }

    /**
     * Returns an argument validator requiring a non-blank UUID referencing an
     * active, non-ousted
     * {@link PlayerView} distinct from the reacting controller, the current acting
     * player, and the
     * current target player.
     *
     * @return action-aware bleed redirection target player validator
     */
    public static BiPredicate<GameActionView, String> bleedRedirectTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            try {
                UUID candidateId = UUID.fromString(valueStr.trim());
                Game game = actionView.game();
                PlayerView candidate = game.getView(candidateId, PlayerView.class);
                if (candidate.isOusted() || candidateId.equals(actionView.controllerId())) {
                    return false;
                }
                Optional<ActionView> currentAction = game.view().currentAction();
                if (currentAction.isPresent()) {
                    ActionView act = currentAction.get();
                    if (candidateId.equals(act.actingPlayerId())
                            || Optional.of(candidateId).equals(act.targetPlayerId())) {
                        return false;
                    }
                }
                return true;
            } catch (IllegalArgumentException | EngineNoSuchElementException | EngineInvalidArgumentException e) {
                return false;
            }
        };
    }

    /**
     * Returns an attach callback for bleed-redirection reactions that optionally
     * locks the reacting
     * minion and changes the bleed action's target player to
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @param lockReactingMinion {@code true} to lock the reacting minion on attach
     * @return attach callback redirecting the bleed target
     */
    public static ActionEffectConsumer redirectBleedOnAttach(boolean lockReactingMinion) {
        return (game, action, effectView) -> {
            if (lockReactingMinion) {
                effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            }
            action.changeTargetPlayer(effectView.mandatoryId(Attributes.TARGET_PLAYER));
        };
    }

    /**
     * Returns an attach callback that locks the reacting minion and redirects the
     * active bleed
     * action to the reacting Methuselah's predator's predator.
     *
     * @return attach callback redirecting the bleed to predator's predator
     */
    public static ActionEffectConsumer redirectBleedToPredatorsPredatorOnAttach() {
        return (game, action, effectView) -> {
            effectView.subject().ifPresent(subject -> subject.set(Attributes.LOCKED, true));
            UUID reactingPlayerId = effectView.subject()
                    .flatMap(subject -> subject.optionalId(Attributes.CONTROLLER))
                    .or(() -> effectView.optionalId(Attributes.EFFECT_PLAYER))
                    .orElseThrow(() -> TraceContext.of(effectView, "redirectBleedToPredatorsPredatorOnAttach")
                            .noSuchElement("Reacting player is missing")
                            .build());
            PlayerView reactingPlayer = game.getView(reactingPlayerId, PlayerView.class);
            PlayerView predator = game.getView(reactingPlayer.predatorId(), PlayerView.class);
            action.changeTargetPlayer(predator.predatorId());
        };
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game
     * actions
     * and all game actions defined on standard cards.
     *
     * @return the initialized standard game actions repository
     */
    public static GameActionDefinitions create() {
        return create(StandardCards.create());
    }

    /**
     * Creates a {@link GameActionDefinitions} registry populated with standard game
     * actions
     * and all game actions defined by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are
     *              included, must not be null
     * @return the initialized game actions repository
     */
    public static GameActionDefinitions create(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<GameActionDefinition> definitions = new ArrayList<>(List.of(
                drawCard(),
                discardCard(),
                influenceTo(),
                influenceFrom(),
                influenceOut(),
                influenceDrawCrypt(),
                influenceChoosePath(),
                bleed(),
                hunt(),
                goAnarch(),
                rescue(),
                rescueSelf(),
                rescuePaySplit(),
                selfRescueBlockedDiablerie(),
                diablerie(),
                diablerieSearchDiscipline(),
                warGhoulSacrifice(),
                childeRevolutionDiscipline(),
                rottingBehemothRemove(),
                pathsInTwoWorldsUnlock(),
                splitTheVeilResurrect(),
                cappadocianCryptBlood(),
                graverobbingReady(),
                giftsFromHereafterUnlock(),
                targetVitalsCancel(),
                yawpCourtIntercept(),
                privilegedPositionBurn(),
                watersOfDuatDiscipline(),
                caveOfApplesSteal(),
                payTitleContest(),
                yieldTitleContest(),
                payPermanentContest(),
                yieldPermanentContest(),
                edgeUnlockPool(),
                infernalUnlock(),
                burnOptionDiscard(),
                redListMark(),
                redListEnterCombat(),
                redListSearchTrophy(),
                slaveInterceptCombat(),
                mergeVampire(),
                endPhase(),
                passCancelPriority(),
                castVotes(),
                castBallot(),
                MinionActionResolvers.gameOfMalkavChoose(),
                dabblerChoice(),
                MasterLocationActions.golcondaCancelPrompt(),
                MasterLocationActions.fragmentDiscardDown(),
                payCostDefinition(),
                payRemainingCostDefinition(),
                fiendishTongueUnlock(),
                propagandaLockMinion(),
                huntingTheBeastAddBlood(),
                platinumProtocolCorrupt(),
                breakTheBondsLock(),
                breakTheBondsBlood(),
                shroudOfDecayDiscard(),
                enthrallDrawCrypt(),
                blockCostDecision(),
                dawnOperationDecision(),
                trueLovesFaceCancel(),
                feverPitchAttachDecision(),
                MinionActionResolvers.eulogioReorderLibraryPrompt(),
                MinionActionResolvers.ilonkaBleedResponsePrompt(),
                gnaeusUnlockDamageDecision(),
                ActionModifierReactionHelpers.eyesOfTheWildIntercept(),
                ActionModifierReactionHelpers.truthInDarknessUnlock(),
                CombatContinuationActions.enchantingGazeFailBlock(),
                CombatContinuationActions.revelationOfTheSerpentUnlock(),
                CombatContinuationActions.pocketOutOfTimeQueueCombat(),
                CombatContinuationActions.showOfForceStrengthInf(),
                CombatContinuationActions.showOfForceStrengthSup(),
                CombatContinuationActions.anarchFreePressHunt(),
                mobRuleBurnBloodAction(),
                rutorsHandDecision()));
        definitions.addAll(cards.gameActionDefinitions());
        return new GameActionDefinitionsRepository(definitions);
    }

    private static GameActionDefinition mobRuleBurnBloodAction() {
        return GameActionDefinitionBuilder.create(MOB_RULE_BURN_BLOOD)
                .name("Mob Rule: Burn Blood for Votes")
                .use()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject().map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0))).orElse(1))
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasMinCapacity(5)))
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> game != null && game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING)
                                .filter(ref -> ref.optionalBoolean(Attributes.MOB_RULE_ACTIVE, false))
                                .isPresent()))
                .evaluate((game, av) -> {
                    View subject = av.subject().orElse(null);
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                    if (subject == null || ref == null || amount <= 0) {
                        return;
                    }
                    int actual = Math.min(amount, subject.optionalInteger(Attributes.BLOOD, 0));
                    if (actual <= 0) {
                        return;
                    }
                    payBlood(subject, actual);
                    int cap = subject.integerValue(Attributes.CAPACITY, 0).value();
                    int votesPerBlood = cap > 7 ? 2 : 1;
                    ref.addMinionBonusVotes(subject.id(), actual * votesPerBlood);
                })
                .build();
    }

    private static GameActionDefinition payCostDefinition() {
        return GameActionDefinitionBuilder.create()
                .id(PAY_COST)
                .name("Pay Cost")
                .type(GameActionType.PAY_COST)
                .assignable((game, subject) -> false)
                .usable((game, subject) -> false)
                .build();
    }

    private static GameActionDefinition payRemainingCostDefinition() {
        return GameActionDefinitionBuilder.create()
                .id(PAY_REMAINING_COST)
                .name("Pay Remaining Cost")
                .type(GameActionType.USE)
                .assignable(isPlayer())
                .usable((game, subject) -> {
                    if (game == null || subject == null
                            || game.view().currentWindow() != GameWindow.PAY_COST) {
                        return false;
                    }
                    Optional<GameActionView> payCostOpt = CardCostCalculator.findActivePayCostView(game);
                    if (payCostOpt.isEmpty()) {
                        return false;
                    }
                    GameActionView payCost = payCostOpt.get();
                    UUID payingPlayerId = payCost.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null);
                    return subject.id().equals(payingPlayerId)
                            && CardCostCalculator.canPayRemainingFromDefault(game, payCost);
                })
                .evaluate((game, actionView) -> CardCostCalculator.findActivePayCostView(game)
                        .ifPresent(payCost -> CardCostCalculator.payRemainingOnly(game, payCost)))
                .build();
    }

    /**
     * Creates a {@link ReferendumDefinitions} registry populated with all
     * referendum definitions
     * declared on {@link StandardCards}.
     *
     * @return the initialized standard referendum definitions repository
     */
    public static ReferendumDefinitions referendumDefinitions() {
        return referendumDefinitions(StandardCards.create());
    }

    /**
     * Creates a {@link ReferendumDefinitions} registry populated with all
     * referendum definitions
     * declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level referendum definitions are
     *              included, must not be null
     * @return the initialized referendum definitions repository
     */
    public static ReferendumDefinitions referendumDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<ReferendumDefinition> definitions = new ArrayList<>();
        definitions.add(bloodHuntReferendumDefinition());
        definitions.addAll(cards.referendumDefinitions());
        return new ReferendumDefinitionsRepository(definitions);
    }

    /**
     * Creates a {@link CombatEffectDefinitions} registry populated with all combat
     * effect
     * definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard combat effect definitions repository
     */
    public static CombatEffectDefinitions combatEffectDefinitions() {
        return combatEffectDefinitions(StandardCards.create());
    }

    /**
     * Creates a {@link CombatEffectDefinitions} registry populated with all combat
     * effect
     * definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level combat effect definitions are
     *              included, must not be null
     * @return the initialized combat effect definitions repository
     */
    public static CombatEffectDefinitions combatEffectDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<CombatEffectDefinition> defs = new ArrayList<>(cards.combatEffectDefinitions());
        defs.add(CombatContinuationActions.pocketOutOfTimeQueueCombatEffect());
        defs.add(CombatContinuationActions.showOfForceStrengthInfEffect());
        defs.add(CombatContinuationActions.showOfForceStrengthSupEffect());
        return new CombatEffectDefinitionsRepository(defs);
    }

    /**
     * Resolves a successful enter-combat minion action (such as Bum's Rush) by
     * validating its
     * target minion in {@link Region#READY} and opening a {@link CombatView} with
     * the parent action
     * suspended in {@link ActionState#IN_COMBAT}.
     *
     * @param game   the current game instance, must not be null
     * @param action the resolved enter-combat action view, must not be null
     */
    public static void resolveEnterCombatAction(Game game, ActionView action) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "ActionView is null");
        TraceContext context = TraceContext.of(game, "StandardGameActions.resolveEnterCombatAction")
                .argument("action", action)
                .enter();
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION)
                .or(() -> action.optionalId(Attributes.TARGET))
                .orElseThrow(() -> context.invalidArgument("Enter-combat action requires target minion").build());
        View targetMinion = game.getView(targetMinionId);
        context.require(() -> isMinion().test(game, targetMinion)
                && targetMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !targetMinion.isContested(),
                "Target minion for enter-combat action must be an uncontested minion in READY region");
        CombatView.createFromAction(game, action, targetMinionId, false);
        context.leave();
    }

    /**
     * Returns the count of active (non-ousted) players currently in {@code game}.
     *
     * @param game the game instance, may be {@code null}
     * @return active player count ({@code 0} if {@code game} is null)
     */
    public static int activePlayerCount(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .count();
    }

    /**
     * Adds blood counters to {@code minion} capped at its current evaluated
     * capacity, delegating to {@link MinionView#gainBlood(int)} or
     * {@link CardView#gainBlood(int)} when applicable.
     *
     * @param minion the minion receiving blood, must not be null
     * @param amount the requested amount of blood to gain
     * @return the actual amount of blood gained
     */
    public static int gainBloodCapped(View minion, int amount) {
        Objects.requireNonNull(minion, "Minion is null");
        if (amount <= 0) {
            return 0;
        }
        if (minion instanceof MinionView minionView) {
            return minionView.gainBlood(amount);
        }
        if (minion instanceof CardView cardView && cardView.isInPlay() && cardView.capacity() > 0) {
            return cardView.gainBlood(amount);
        }
        int currentBlood = minion.optionalInteger(Attributes.BLOOD, 0);
        int capacity = minion.integerValue(Attributes.CAPACITY, 0).value();
        int availableRoom = Math.max(0, capacity - currentBlood);
        int gained = Math.min(amount, availableRoom);
        if (gained > 0) {
            minion.set(Attributes.BLOOD, currentBlood + gained);
        }
        return gained;
    }

    /**
     * Parses an allocation string formatted as {@code "<uuid>=<amount>,..."} or
     * {@code "<uuid>:<amount>,..."} into an ordered map of target IDs to positive
     * amounts.
     *
     * @param raw the serialized allocation string
     * @return an unmodifiable ordered map of target UUIDs to positive integer
     *         allocations
     * @throws IllegalArgumentException if the string is blank, malformed, contains
     *                                  duplicate targets,
     *                                  or specifies non-positive integer amounts
     */
    public static Map<UUID, Integer> parseAllocations(String raw) {
        return PoliticalReferendumActions.parseAllocations(raw);
    }

    /**
     * Returns an argument validator checking pool-burn allocations across active
     * players.
     *
     * @param minTargets    minimum number of distinct active players required
     * @param expectedTotal exact sum of points required across those players
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> playerPoolAllocationValidator(
            int minTargets, int expectedTotal) {
        return PoliticalReferendumActions.playerPoolAllocationValidator(minTargets, expectedTotal);
    }

    /**
     * Returns an argument validator checking pool-burn allocations across active
     * players where the
     * total points to allocate depend on current game state.
     *
     * @param minTargets    minimum number of distinct active players required
     * @param totalSupplier function computing the required total points from the
     *                      active game
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> playerPoolAllocationValidator(
            int minTargets, ToIntFunction<Game> totalSupplier) {
        return PoliticalReferendumActions.playerPoolAllocationValidator(minTargets, totalSupplier);
    }

    /**
     * Returns an argument validator requiring the selected target player to be
     * another active
     * Methuselah who strictly has more pool than the acting player.
     *
     * @return a target-player validator for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> playerWithMorePoolTargetValidator() {
        return PoliticalReferendumActions.playerWithMorePoolTargetValidator();
    }

    /**
     * Returns an argument validator for {@code Parity Shift} pool allocations
     * requiring at least one
     * active recipient distinct from the chosen {@link Attributes#TARGET_PLAYER}
     * totaling {@code 3}
     * pool.
     *
     * @return an allocation validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> parityShiftAllocationValidator() {
        return PoliticalReferendumActions.parityShiftAllocationValidator();
    }

    /**
     * Returns an argument validator requiring the selected target minion to be a
     * ready vampire who
     * has cast votes or ballots in the current referendum.
     *
     * @return a target-minion validator for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> referendumVotedVampireTargetValidator() {
        return PoliticalReferendumActions.referendumVotedVampireTargetValidator();
    }

    /**
     * Returns an argument validator for {@code Awe} requiring a non-negative
     * integer {@code X}
     * within the acting vampire's available blood counters.
     *
     * @return an amount validator for {@link Attributes#AMOUNT}
     */
    public static BiPredicate<GameActionView, String> aweBloodAmountValidator() {
        return PoliticalReferendumActions.aweBloodAmountValidator();
    }

    /**
     * Returns an argument validator for superior {@code Voter Captivation}
     * {@code [PRE]} requiring a
     * non-negative integer count of pool counters to move (at most
     * {@code min(2, passedBy)}).
     *
     * @return an amount validator for {@link Attributes#AMOUNT}
     */
    public static BiPredicate<GameActionView, String> voterCaptivationPoolAmountValidator() {
        return PoliticalReferendumActions.voterCaptivationPoolAmountValidator();
    }

    /**
     * Returns an argument validator for {@code Amici Noctis} allocations among
     * ready Lasombra
     * controlled by the acting player (at most 1 blood each) and the acting
     * player's pool (at most
     * 1 pool, or 2 pool if the acting Lasombra is titled).
     *
     * @return an argument validator for {@link Attributes#ALLOCATIONS}
     */
    public static BiPredicate<GameActionView, String> amiciNoctisAllocationValidator() {
        return PoliticalReferendumActions.amiciNoctisAllocationValidator();
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting any active, non-ousted
     * opponent player (distinct from the acting Methuselah), for cards such as
     * Kindred Spirits that allow cross-table bleeds.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument anyOpponentPlayerTargetArgument(String argumentName) {
        return PoliticalReferendumActions.anyOpponentPlayerTargetArgument(argumentName);
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting a vampire currently in
     * {@link Region#TORPOR}.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument torporVampireArgument(String argumentName) {
        return PoliticalReferendumActions.torporVampireArgument(argumentName);
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing an exact fixed pool
     * total across at
     * least {@code minTargets} non-ousted Methuselahs (such as Kine Resources
     * Contested).
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct active players required
     * @param expectedTotal exact sum of points required across chosen players
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument playerPoolAllocationArgument(
            String argumentName, int minTargets, int expectedTotal) {
        return PoliticalReferendumActions.playerPoolAllocationArgument(argumentName, minTargets, expectedTotal);
    }

    /**
     * Creates a typed {@link AllocationArgument} distributing a game-derived pool
     * total across at
     * least {@code minTargets} non-ousted Methuselahs.
     *
     * @param argumentName  target attribute name, must not be null
     * @param minTargets    minimum number of distinct active players required
     * @param totalSupplier function computing required total points from the active
     *                      game
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument playerPoolAllocationArgument(
            String argumentName, int minTargets, ToIntFunction<Game> totalSupplier) {
        return PoliticalReferendumActions.playerPoolAllocationArgument(argumentName, minTargets, totalSupplier);
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting another active
     * Methuselah who
     * strictly has more pool than the acting player (such as Parity Shift).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument playerWithMorePoolTargetArgument(String argumentName) {
        return PoliticalReferendumActions.playerWithMorePoolTargetArgument(argumentName);
    }

    /**
     * Creates a typed {@link AllocationArgument} for Parity Shift distributing
     * {@code 3} pool across
     * active Methuselahs distinct from the already-selected
     * {@link Attributes#TARGET_PLAYER}.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument parityShiftAllocationArgument(String argumentName) {
        return PoliticalReferendumActions.parityShiftAllocationArgument(argumentName);
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing {@code 0..blood} for
     * Awe.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument aweBloodAmountArgument(String argumentName) {
        return PoliticalReferendumActions.aweBloodAmountArgument(argumentName);
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code 0..min(2, passedBy)} pool for
     * superior Voter Captivation.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument voterCaptivationPoolAmountArgument(String argumentName) {
        return PoliticalReferendumActions.voterCaptivationPoolAmountArgument(argumentName);
    }

    /**
     * Creates a typed {@link AllocationArgument} for Amici Noctis distributing
     * blood among ready
     * Lasombra controlled by the acting player (max 1 each) and pool to the acting
     * player (max 1,
     * or 2 if the acting Lasombra is titled).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link AllocationArgument}
     */
    public static GameActionArgument amiciNoctisAllocationArgument(String argumentName) {
        return PoliticalReferendumActions.amiciNoctisAllocationArgument(argumentName);
    }

    /**
     * Creates a reusable {@link OptionChoiceArgument} prompting the player to
     * select a VTES clan.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link OptionChoiceArgument}
     */
    public static GameActionArgument clanArgument(String argumentName) {
        return PoliticalReferendumActions.clanArgument(argumentName);
    }

    /**
     * Resolves a passing political referendum that burns allocated pool from chosen
     * Methuselahs.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolvePoolBurnAllocations(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolvePoolBurnAllocations(game, referendum);
    }

    /**
     * Resolves {@code Banishment}, moving the chosen younger ready vampire to the
     * uncontrolled
     * region while keeping blood counters and attached cards with it (locked status
     * cleared).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveBanishment(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveBanishment(game, referendum);
    }

    /**
     * Moves an in-play vampire to its owner's {@link Region#UNCONTROLLED} region, keeping blood
     * counters and attached cards while clearing locked state and restoring controller to owner.
     *
     * @param game         the game state, must not be null
     * @param targetMinion the vampire view to move, ignored if null
     */
    public static void moveVampireToUncontrolled(Game game, View targetMinion) {
        PoliticalReferendumActions.moveVampireToUncontrolled(game, targetMinion);
    }

    /**
     * Returns any minions under temporary control (marked with
     * {@link Attributes#TEMPORARY_CONTROL_RETURN_TO}) to their previous controller at the end of
     * the turn, or removes them from the game if that Methuselah has been ousted.
     *
     * @param game the game state, ignored if null
     */
    public static void returnTemporaryControlMinions(Game game) {
        PoliticalReferendumActions.returnTemporaryControlMinions(game);
    }

    /**
     * Resolves {@code Ancilla Empowerment}, forcing each active Methuselah to burn
     * 1 pool for each
     * minion he or she controls in ready or torpor regions.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveAncillaEmpowerment(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveAncillaEmpowerment(game, referendum);
    }

    /**
     * Resolves {@code Parity Shift}, burning 3 pool from the chosen Methuselah and
     * distributing up
     * to that pool according to {@link Attributes#ALLOCATIONS} (or to the calling
     * Methuselah if no
     * explicit allocations were supplied).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolveParityShift(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveParityShift(game, referendum);
    }

    /**
     * Resolves {@code Bribes}'s tally payout: each other active Methuselah who cast
     * at least one
     * vote or ballot in favor of and none against the referendum gains 1 pool.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     * @param effect     the attached {@code Bribes} effect, must not be null
     */
    public static void resolveBribesTally(
            Game game, ReferendumView referendum, ActionEffectView effect) {
        PoliticalReferendumActions.resolveBribesTally(game, referendum, effect);
    }

    /**
     * Resolves {@code Scalpel Tongue}: locks the chosen minion, cancels its cast
     * votes and ballots
     * (forcing it to abstain), and optionally burns 1 blood at superior level.
     *
     * @param game      the game state, must not be null
     * @param action    the active political action view, must not be null
     * @param effect    the attached {@code Scalpel Tongue} effect, must not be null
     * @param burnBlood {@code true} at superior {@code [CEL][PRE]} to burn 1 blood
     *                  from target
     */
    public static void resolveScalpelTongue(
            Game game, ActionView action, ActionEffectView effect, boolean burnBlood) {
        PoliticalReferendumActions.resolveScalpelTongue(game, action, effect, burnBlood);
    }

    /**
     * Resolves {@code Voter Captivation} for the calling vampire: at inferior
     * {@code [pre]}, gains
     * {@code passedBy} blood (capped at capacity); at superior {@code [PRE]}, moves
     * up to 2 of
     * those counters to the controlling Methuselah's pool and gains the remainder
     * as capped blood.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolved post-referendum view, must not be null
     * @param effect     the attached {@code Voter Captivation} effect, must not be
     *                   null
     * @param superior   {@code true} when played at superior {@code [PRE]}
     */
    public static void resolveVoterCaptivation(
            Game game,
            ReferendumView referendum,
            ActionEffectView effect,
            boolean superior) {
        PoliticalReferendumActions.resolveVoterCaptivation(game, referendum, effect, superior);
    }

    /**
     * Resolves {@code Amici Noctis}, distributing {@code passedBy} counters from
     * the blood bank
     * among ready Lasombra controlled by the actor (up to 1 blood each, capped at
     * capacity) and
     * the acting player's pool (up to 1, or 2 if the acting Lasombra is titled).
     *
     * @param game       the game state, must not be null
     * @param referendum the resolved post-referendum view, must not be null
     * @param effect     the attached {@code Amici Noctis} effect, must not be null
     */
    public static void resolveAmiciNoctis(
            Game game, ReferendumView referendum, ActionEffectView effect) {
        PoliticalReferendumActions.resolveAmiciNoctis(game, referendum, effect);
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion
     * action definitions
     * and all ongoing action definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard ongoing action definitions repository
     */
    public static ActionDefinitions actionDefinitions() {
        return actionDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionDefinitions} registry populated with standard minion
     * action definitions
     * and all ongoing action definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level action definitions are
     *              included, must not be null
     * @return the initialized ongoing action definitions repository
     */
    public static ActionDefinitions actionDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<ActionDefinition> definitions = new ArrayList<>(List.of(
                bleedActionDefinition(),
                huntActionDefinition(),
                goAnarchActionDefinition(),
                rescueActionDefinition(),
                rescueSelfActionDefinition(),
                diablerieActionDefinition(),
                redListEnterCombatActionDefinition()));
        definitions.addAll(cards.actionDefinitions());
        return new ActionDefinitionsRepository(definitions);
    }

    /**
     * Creates an {@link ActionEffectDefinitions} registry populated with all
     * attached effect
     * definitions declared on {@link StandardCards}.
     *
     * @return the initialized standard action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions() {
        return actionEffectDefinitions(StandardCards.create());
    }

    /**
     * Creates an {@link ActionEffectDefinitions} registry populated with all
     * attached effect
     * definitions declared by the cards in {@code cards}.
     *
     * @param cards card repository whose card-level effect definitions are
     *              included, must not be null
     * @return the initialized action effect definitions repository
     */
    public static ActionEffectDefinitions actionEffectDefinitions(Cards cards) {
        Objects.requireNonNull(cards, "Cards is null");
        List<ActionEffectDefinition> defs = new ArrayList<>(cards.actionEffectDefinitions());
        defs.add(ActionModifierReactionHelpers.eyesOfTheWildInterceptEffect());
        defs.add(ActionModifierReactionHelpers.truthInDarknessUnlockEffect());
        defs.add(CombatContinuationActions.enchantingGazeFailBlockEffect());
        return new ActionEffectDefinitionsRepository(defs);
    }

    /**
     * Resolves a minion action that places its played action card into the acting
     * player's
     * {@link Region#IN_PLAY} region as an unlocked permanent (such as Army of
     * Rats).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing minion action view, may be {@code null}
     */
    public static void putPlayedActionCardInPlay(Game game, ActionView action) {
        MinionActionResolvers.putPlayedActionCardInPlay(game, action);
    }

    /**
     * Transfers control of an in-play permanent (such as a stolen location) to
     * {@code newController},
     * updating its {@link Attributes#CONTROLLER}, re-attaching it to
     * {@code newController}, and
     * reconciling both affected players so triggers and provided actions re-bind
     * cleanly.
     *
     * @param game          the current game instance, may be {@code null}
     * @param permanent     the in-play permanent view, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferPermanentControl(Game game, View permanent, PlayerView newController) {
        MinionActionResolvers.transferPermanentControl(game, permanent, newController);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} provided by an in-play
     * permanent (such as
     * Army of Rats) that allows any ready, unlocked minion to take a {@code (D)}
     * action directed at
     * the permanent's controller to burn that permanent.
     *
     * @param cardId card identifier of the permanent providing this burn action,
     *               must not be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnInPlayCardAction(String cardId) {
        return MinionActionResolvers.burnInPlayCardAction(cardId);
    }

    /**
     * Validates that {@code targetCardIdStr} refers to an uncontested
     * {@link Region#IN_PLAY} permanent
     * matching {@code cardId}.
     *
     * @param cardId expected card identifier, must not be null
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> burnPermanentTargetValidator(String cardId) {
        return MinionActionResolvers.burnPermanentTargetValidator(cardId);
    }

    /**
     * Validates that {@code TARGET_CARD} refers to an {@link Region#IN_PLAY}
     * {@code location}
     * permanent controlled by a Methuselah other than the acting player (used by
     * Dominate Kine).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> stealLocationTargetValidator() {
        return MinionActionResolvers.stealLocationTargetValidator();
    }

    /**
     * Transfers control of an in-play ally to {@code newController}, preserving its
     * current region, life, and locked state, checking contest status, and
     * reconciling both the previous and new controllers.
     *
     * @param game          the game instance, may be {@code null}
     * @param ally          the ally view being stolen, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferAllyControl(Game game, View ally, PlayerView newController) {
        MinionActionResolvers.transferAllyControl(game, ally, newController);
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY} ally
     * controlled by a Methuselah other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> stealAllyTargetValidator() {
        return MinionActionResolvers.stealAllyTargetValidator();
    }

    /**
     * Usability predicate checking whether any {@link Region#READY} ally
     * controlled by another Methuselah exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherPlayerAlly() {
        return MinionActionResolvers.hasOtherPlayerAlly();
    }

    /**
     * Transfers control of an in-play retainer to {@code newController} and
     * attaches it to {@code newHostMinion}, preserving its region and life,
     * checking contest status, and reconciling affected players.
     *
     * @param game          the game instance, may be {@code null}
     * @param retainer      the retainer view being stolen, may be {@code null}
     * @param newHostMinion the minion gaining the retainer, may be {@code null}
     * @param newController the player gaining control, may be {@code null}
     */
    public static void transferRetainerControl(
            Game game,
            View retainer,
            View newHostMinion,
            PlayerView newController) {
        MinionActionResolvers.transferRetainerControl(game, retainer, newHostMinion, newController);
    }

    /**
     * Validates that {@code TARGET_CARD} refers to a {@link Region#IN_PLAY}
     * retainer attached to a vampire other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> stealRetainerTargetValidator() {
        return MinionActionResolvers.stealRetainerTargetValidator();
    }

    /**
     * Usability predicate checking whether any {@link Region#IN_PLAY} retainer is
     * attached to a vampire other than {@code subject}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasRetainerOnAnotherVampire() {
        return MinionActionResolvers.hasRetainerOnAnotherVampire();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a vampire in
     * {@link Region#READY} or {@link Region#TORPOR} other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> otherVampireInPlayTargetValidator() {
        return MinionActionResolvers.otherVampireInPlayTargetValidator();
    }

    /**
     * Usability predicate checking whether any vampire other than {@code subject}
     * is in {@link Region#READY} or {@link Region#TORPOR}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherVampireInPlay() {
        return MinionActionResolvers.hasOtherVampireInPlay();
    }

    /**
     * Validates that {@code TARGET_PLAYER} refers to a non-ousted Methuselah
     * other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> otherMethuselahTargetValidator() {
        return MinionActionResolvers.otherMethuselahTargetValidator();
    }

    /**
     * Resolves {@code Rewilding}: burns the targeted location permanent to its
     * owner's ash heap and burns 2 pool from its controller.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveRewildingAction(Game game, ActionView action) {
        MinionActionResolvers.resolveRewildingAction(game, action);
    }

    /**
     * Resolves a pool-steal action (such as {@code Line Brawl [cel]}), burning
     * {@code amount} pool from the targeted Methuselah and adding {@code amount}
     * pool to the acting player.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     * @param amount number of pool to steal
     */
    public static void resolveStealPoolAction(Game game, ActionView action, int amount) {
        MinionActionResolvers.resolveStealPoolAction(game, action, amount);
    }

    /**
     * Resolves {@code Vast Wealth}: scans the acting player's library top-down for
     * the first
     * {@code Equipment} card, pays its blood/pool cost if affordable, equips it
     * onto the acting
     * minion, and shuffles the remaining library.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing Vast Wealth equip action, may be {@code null}
     */
    public static void resolveVastWealthEquip(Game game, ActionView action) {
        MinionActionResolvers.resolveVastWealthEquip(game, action);
    }

    /**
     * Applies {@code amount} points of non-combat aggravated damage to
     * {@code vampire} (e.g.
     * Daring the Dawn): burns 1 blood per point while blood remains (or burns the
     * vampire if a point
     * cannot be paid from blood), and sends a surviving vampire to
     * {@link Region#TORPOR}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param vampire the vampire taking aggravated damage, may be {@code null}
     * @param amount  positive points of aggravated damage
     */
    public static void applyNonCombatAggravatedDamage(Game game, View vampire, int amount) {
        MinionActionResolvers.applyNonCombatAggravatedDamage(game, vampire, amount);
    }

    /**
     * Initiates a concurrent secret-number prompt for {@code Game of Malkav}
     * ({@code "100800"})
     * across all non-ousted Methuselahs.
     *
     * @param game       the current game instance
     * @param actionView the played Master {@code Game of Malkav} action view
     */
    public static void resolveGameOfMalkav(Game game, GameActionView actionView) {
        MinionActionResolvers.resolveGameOfMalkav(game, actionView);
    }

    /**
     * Records a Methuselah's secret number submission for {@code Game of Malkav}
     * and reveals/resolves
     * all choices simultaneously once every active participant has submitted.
     *
     * @param game       the current game instance, must not be null
     * @param actionView the active {@code "100800:choose"} game action view, must
     *                   not be null
     * @param playerId   the submitting Methuselah UUID, must not be null
     * @param value      the submitted number string, must not be null
     */
    public static void handleGameOfMalkavSubmission(
            Game game, GameActionView actionView, UUID playerId, String value) {
        MinionActionResolvers.handleGameOfMalkavSubmission(game, actionView, playerId, value);
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_SUBMISSIONS} into an ordered
     * player-to-choice map.
     *
     * @param raw comma-separated {@code playerId=choice} string
     * @return decoded submissions map
     */
    public static Map<UUID, Integer> parseSecretChoiceSubmissions(String raw) {
        return MinionActionResolvers.parseSecretChoiceSubmissions(raw);
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_RESULTS} into a map of player UUID to
     * {@code [chosenNumber, poolDelta]}.
     *
     * @param raw comma-separated {@code playerId=choice:delta} string
     * @return decoded results map
     */
    public static Map<UUID, int[]> parseSecretChoiceResults(String raw) {
        return MinionActionResolvers.parseSecretChoiceResults(raw);
    }

    /**
     * Creates a standard Master play {@link GameActionDefinitionBuilder} for a
     * location card
     * that puts the played card into play under the acting player's control,
     * checking card-aware
     * pool cost (e.g. {@code Therbold Realty}) and optional extra playability
     * requirements.
     *
     * @param poolCost    printed pool cost of the location (0 if free)
     * @param extraUsable optional additional playability predicate, may be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder locationPlay(int poolCost, BiPredicate<Game, View> extraUsable) {
        return MasterLocationActions.locationPlay(poolCost, extraUsable);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a location that locks
     * during an
     * action to grant {@code +1} stealth to a matching acting vampire.
     *
     * @param actionId              unique provided game action ID
     * @param name                  human-readable action name
     * @param minionFilter          predicate matching eligible vampires
     * @param requireSameController {@code true} if the vampire must be controlled
     *                              by the location's controller
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder locationStealthUse(
            String actionId,
            String name,
            BiPredicate<Game, View> minionFilter,
            boolean requireSameController) {
        return MasterLocationActions.locationStealthUse(actionId, name, minionFilter, requireSameController);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Parthenon}:
     * lock during your master phase to get {@code +1} master phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder parthenonExtraMaster() {
        return MasterLocationActions.parthenonExtraMaster();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Slaughterhouse}:
     * lock to burn two cards from the top of your prey's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder slaughterhouseBurnLibrary() {
        return MasterLocationActions.slaughterhouseBurnLibrary();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Waste Management Operation}:
     * during your discard phase, lock to move a card from your ash heap to the
     * bottom of your library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasteManagementReturn() {
        return MasterLocationActions.wasteManagementReturn();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Dummy Corporation}:
     * burn this card if a minion is bleeding you to reduce the bleed amount by 2.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dummyCorporationReduceBleed() {
        return MasterLocationActions.dummyCorporationReduceBleed();
    }

    /**
     * Creates the {@link CostModifier} for {@code Therbold Realty}:
     * locations cost the controller 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier therboldRealtyCostModifier() {
        return MasterLocationActions.therboldRealtyCostModifier();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing {@code The Rack}:
     * chooses a ready vampire you control when played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackPlay() {
        return MasterLocationActions.rackPlay();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Rack}:
     * during its controller's unlock phase, the chosen vampire can gain 2 blood
     * once per turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackGainBlood() {
        return MasterLocationActions.rackGainBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for stealing {@code The Rack}
     * as a
     * directed action, transferring control and binding the acting vampire as the
     * new target.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackSteal() {
        return MasterLocationActions.rackSteal();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Channel 10}:
     * lock to give a minion you control {@code +2} intercept (not usable during the
     * first action in a minion phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder channel10Intercept() {
        return MasterLocationActions.channel10Intercept();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * lock to give a vampire you control {@code +1} intercept for the current
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieIntercept() {
        return MasterLocationActions.clubZombieIntercept();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * if unlocked at the start of your turn, a ready vampire you control gains 1
     * blood during your unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieGainBlood() {
        return MasterLocationActions.clubZombieGainBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Creepshow Casino}:
     * lock as a vampire you control announces an undirected action to give
     * {@code +1} stealth,
     * even if stealth is not yet needed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder creepshowCasinoStealth() {
        return MasterLocationActions.creepshowCasinoStealth();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Crematorium}:
     * lock during your unlock phase to burn a vampire in torpor with no blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder crematoriumBurnVampire() {
        return MasterLocationActions.crematoriumBurnVampire();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ecoterrorists}:
     * lock during your influence phase to add 1 blood to a Gangrel in your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ecoterroristsAddBlood() {
        return MasterLocationActions.ecoterroristsAddBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock to give a minion you control {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgIntercept() {
        return MasterLocationActions.krcgIntercept();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock and burn 1 pool from KRCG's controller to give a minion controlled by
     * another Methuselah {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgInterceptOther() {
        return MasterLocationActions.krcgInterceptOther();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Mausoleum, Venice}:
     * lock during the polling step of a political action to get {@code +1} vote,
     * with an additional {@code +1} vote if {@code Ventrue Headquarters} is not in
     * play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mausoleumVeniceVotes() {
        return MasterLocationActions.mausoleumVeniceVotes();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code WMRH Talk Radio}:
     * lock to give a minion {@code +1} intercept; if that minion does not block the
     * action,
     * burn 1 pool from WMRH's controller after action resolution.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wmrhIntercept() {
        return MasterLocationActions.wmrhIntercept();
    }

    /**
     * Creates the {@link CostModifier} for {@code Centralized Background Check}:
     * weapons cost an additional {@code 1} pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier centralizedBackgroundCheckCostModifier() {
        return MasterLocationActions.centralizedBackgroundCheckCostModifier();
    }

    /**
     * Creates a reusable directed steal-location
     * {@link GameActionDefinitionBuilder}.
     *
     * @param actionId       unique provided game action ID
     * @param name           human-readable action name
     * @param actingFilter   predicate matching eligible acting minions
     * @param dynamicStealth optional dynamic stealth function, may be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder stealLocationAction(
            String actionId,
            String name,
            BiPredicate<Game, View> actingFilter,
            java.util.function.ToIntBiFunction<Game, ActionView> dynamicStealth) {
        return MasterLocationActions.stealLocationAction(actionId, name, actingFilter, dynamicStealth);
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for {@code The Line}:
     * lock to reduce the cost of an action card a vampire you control plays by
     * {@code 1} blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource theLineAlternateCostSource() {
        return MasterLocationActions.theLineAlternateCostSource();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Line}'s
     * {@code PAY_COST} action:
     * lock to reduce the blood cost of an action card by {@code 1}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theLinePayBlood() {
        return MasterLocationActions.theLinePayBlood();
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code The Shard, London}:
     * if you have the Edge, lock to reduce the cost of a card you play by {@code 2}
     * pool or blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource theShardAlternateCostSource() {
        return MasterLocationActions.theShardAlternateCostSource();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} pool reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayPool() {
        return MasterLocationActions.theShardPayPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} blood reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayBlood() {
        return MasterLocationActions.theShardPayBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing
     * {@code Storage Annex}:
     * puts a card from hand face down (in {@link Region#REMOVED}) attached to this
     * location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder storageAnnexPlay() {
        return MasterLocationActions.storageAnnexPlay();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Storage Annex}:
     * during your master phase, exchange a card in your hand for the card on this
     * Storage Annex.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder storageAnnexExchange() {
        return MasterLocationActions.storageAnnexExchange();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your master phase to move 1 blood from the blood bank to this
     * card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarAddBlood() {
        return MasterLocationActions.threestarAddBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your unlock phase to move 1 blood from this card to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarToPool() {
        return MasterLocationActions.threestarToPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your unlock phase to move 1 blood from this card to a ready
     * vampire you control
     * (respecting the once-per-turn hunting ground limit).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarToVampire() {
        return MasterLocationActions.threestarToVampire();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * during your unlock phase, a ready Black Hand vampire you control can gain 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneGainBlood() {
        return MasterLocationActions.weepingStoneGainBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * any Banu Haqim can burn this card as a directed action that costs 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneBurn() {
        return MasterLocationActions.weepingStoneBurn();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Charisma}:
     * attach to a ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder charismaPlay() {
        return MasterLocationActions.charismaPlay();
    }

    /**
     * Creates the passive {@link CostModifier} for {@code Charisma}:
     * recruit ally actions cost the attached vampire {@code -1} blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier charismaCostModifier() {
        return MasterLocationActions.charismaCostModifier();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Fragment of the Book of Nod}:
     * lock whenever (except during {@link GameWindow#CANCEL_WINDOW}) to draw 2
     * cards
     * and discard down to hand size afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fragmentDraw() {
        return MasterLocationActions.fragmentDraw();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Golconda: Inner Peace}:
     * choose a ready or torpor vampire with capacity {@code >= 8}; after the
     * standard
     * cancel window, their controller may burn 2 pool to cancel it, otherwise the
     * vampire
     * is removed from the game and their controller gains pool equal to its
     * capacity.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder golcondaPlay() {
        return MasterLocationActions.golcondaPlay();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Grooming the Protégé}:
     * move {@code 0} to {@code 3} blood from a ready vampire you control to a
     * younger
     * vampire of the same clan in your uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder groomingTheProtegePlay() {
        return MasterLocationActions.groomingTheProtegePlay();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Tension in the Ranks}:
     * any Methuselah can use a master phase action and discard two master cards to
     * burn this card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tensionInTheRanksBurn() {
        return MasterLocationActions.tensionInTheRanksBurn();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Family Gathering}:
     * reveal the top card of your crypt; if it is a Hecata, draw it to your
     * uncontrolled
     * region and add 1 blood to it, otherwise move it to the bottom of your crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder familyGatheringPlay() {
        return MasterLocationActions.familyGatheringPlay();
    }

    /**
     * Applies {@code Forward Momentum} after an action resolves:
     * updates counters on successful vs. unsuccessful bleeds by Path of Cathari
     * vampires,
     * and records the acting Path of Cathari vampire as eligible to unlock for 2
     * counters.
     *
     * @param game    current game instance
     * @param action  resolved action view
     * @param outcome final outcome of the action
     */
    public static void applyPostActionForwardMomentum(Game game, ActionView action, ActionOutcome outcome) {
        MasterLocationActions.applyPostActionForwardMomentum(game, action, outcome);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Forward Momentum}:
     * burn 2 counters from this card to unlock the Path of Cathari vampire who just
     * performed an action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder forwardMomentumUnlock() {
        return MasterLocationActions.forwardMomentumUnlock();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Oxford University, England}:
     * lock and burn {@code X} pool during the polling step of a political action to
     * get {@code +2X} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oxfordUniversityVotes() {
        return MasterLocationActions.oxfordUniversityVotes();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}:
     * during your master phase, move 1 counter from your pool and add 1 counter
     * from the blood bank.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCacheAddCounters() {
        return MasterLocationActions.ravnosCacheAddCounters();
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code Ravnos Cache}:
     * minions you control can lock this location to use its counters to pay some or
     * all
     * of the blood or pool cost of equipment they equip.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource ravnosCacheAlternateCostSource() {
        return MasterLocationActions.ravnosCacheAlternateCostSource();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} pool payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayPool() {
        return MasterLocationActions.ravnosCachePayPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayBlood() {
        return MasterLocationActions.ravnosCachePayBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing
     * {@code Ravnos Carnival}:
     * comes into play with 1 counter for each Ravnos you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPlay() {
        return MasterLocationActions.ravnosCarnivalPlay();
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for
     * {@code Ravnos Carnival}:
     * Ravnos you control can use its counters to pay some or all of the blood cost
     * of action cards they play.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource ravnosCarnivalAlternateCostSource() {
        return MasterLocationActions.ravnosCarnivalAlternateCostSource();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Carnival}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPayBlood() {
        return MasterLocationActions.ravnosCarnivalPayBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * lock during an action to choose a vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillChoose() {
        return MasterLocationActions.rumorMillChoose();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * the chosen vampire can burn 1 blood to get {@code +1} intercept during that
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillIntercept() {
        return MasterLocationActions.rumorMillIntercept();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * during your master phase, a Tremere you control can move 1 blood to this
     * card.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossAddBlood() {
        return MasterLocationActions.wasserschlossAddBlood();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * lock during your influence phase to move all counters to a Tremere in your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossToUncontrolled() {
        return MasterLocationActions.wasserschlossToUncontrolled();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Wasserschloss Anif, Austria}:
     * any minion can burn this card as a directed action; Malkavians get {@code +1}
     * stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wasserschlossBurn() {
        return MasterLocationActions.wasserschlossBurn();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from a vampire with Oblivion
     * you control to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToPool() {
        return MasterLocationActions.powerbaseMunichToPool();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from your pool to a ready
     * vampire with Oblivion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToVampire() {
        return MasterLocationActions.powerbaseMunichToVampire();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * Independent vampires can burn this location as a directed action that costs 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichBurn() {
        return MasterLocationActions.powerbaseMunichBurn();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Cursed Abattoir}:
     * during a bleed action, burn 1 counter to give a zombie ally you control
     * {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder cursedAbattoirBleed() {
        return MasterLocationActions.cursedAbattoirBleed();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Fleshforge Chamber}:
     * during your master phase, put a ghoul (ally or retainer) from your hand on
     * this location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fleshforgeStore() {
        return MasterLocationActions.fleshforgeStore();
    }

    /**
     * Resolves {@code Deep Song [ANI]}: locks the targeted ready vampire and
     * opens combat with the target vampire treated as the acting minion and the
     * {@code Deep Song} vampire as the defending minion.
     *
     * @param game   the current game instance, must not be null
     * @param action the resolved action view, must not be null
     */
    public static void resolveDeepSongSuperiorAction(Game game, ActionView action) {
        MinionActionResolvers.resolveDeepSongSuperiorAction(game, action);
    }

    /**
     * Creates the {@link GameActionDefinition} allowing a Tzimisce vampire that
     * landed a successful {@code Fiendish Tongue} bleed this turn to burn 1 blood
     * during {@link Phase#DISCARD} to unlock.
     *
     * @return the {@code Fiendish Tongue} discard-phase unlock definition
     */
    public static GameActionDefinition fiendishTongueUnlock() {
        return MinionActionResolvers.fiendishTongueUnlock();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Propaganda [PRE]} prompting the target Methuselah to lock one of
     * their ready, unlocked minions.
     *
     * @return the {@code Propaganda [PRE]} lock-minion definition
     */
    public static GameActionDefinition propagandaLockMinion() {
        return MinionActionResolvers.propagandaLockMinion();
    }

    /**
     * Resolves {@code Propaganda [PRE]}: resolves the bleed, then if the target
     * Methuselah controls any ready, unlocked minion, opens a prompt for the
     * target Methuselah to choose which one to lock.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolvePropagandaSuperiorAction(Game game, ActionView action) {
        MinionActionResolvers.resolvePropagandaSuperiorAction(game, action);
    }

    /**
     * Resolves {@code Tier of Souls}: steals 1 blood or life from the targeted
     * minion controlled by the acting player's prey, and at superior attaches
     * {@code Tier of Souls} to the acting vampire if they do not already have one.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} for {@code [ANI]}, {@code false} for
     *                 {@code [ani]}
     */
    public static void resolveTierOfSoulsAction(Game game, ActionView action, boolean superior) {
        MinionActionResolvers.resolveTierOfSoulsAction(game, action, superior);
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY}
     * minion controlled by the acting player's prey with at least 1 blood or life.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> preyMinionWithBloodOrLifeTargetValidator() {
        return MinionActionResolvers.preyMinionWithBloodOrLifeTargetValidator();
    }

    /**
     * Usability predicate checking whether the acting player's prey controls any
     * {@link Region#READY} minion with at least 1 blood or life.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreyMinionWithBloodOrLife() {
        return MinionActionResolvers.hasPreyMinionWithBloodOrLife();
    }

    /**
     * Counts the number of {@link Region#IN_PLAY} copies of {@code cardId}
     * currently controlled by {@code controllerId}.
     *
     * @param game         the current game instance, may be {@code null}
     * @param controllerId controller player UUID, may be {@code null}
     * @param cardId       card identifier to count, must not be null
     * @return count of controlled in-play copies
     */
    public static int countControlledInPlayCopies(Game game, UUID controllerId, String cardId) {
        return MinionActionResolvers.countControlledInPlayCopies(game, controllerId, cardId);
    }

    /**
     * Checks all {@link Region#IN_PLAY} {@code Augury of Doom} cards and burns any
     * whose controller's prey is ousted or controls zero vampires in torpor.
     *
     * @param game the current game instance, may be {@code null}
     */
    public static void checkAuguryOfDoom(Game game) {
        MinionActionResolvers.checkAuguryOfDoom(game);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Hunting the Beast [AUS]} allowing the acting player to add 2 blood
     * to a Salubri in their uncontrolled region.
     *
     * @return the {@code Hunting the Beast [AUS]} add-blood definition
     */
    public static GameActionDefinition huntingTheBeastAddBlood() {
        return MinionActionResolvers.huntingTheBeastAddBlood();
    }

    /**
     * Applies post-combat effects for Batch B action cards ({@code Abuse of Power},
     * {@code Pillars Fall}, and {@code Hunting the Beast [AUS]}) when combat
     * created by {@code parentAction} ends.
     *
     * @param game         the current game instance, may be {@code null}
     * @param combat       the finishing combat view, may be {@code null}
     * @param parentAction the parent action view, may be {@code null}
     */
    public static void applyPostCombatActionEffects(Game game, CombatView combat, ActionView parentAction) {
        MinionActionResolvers.applyPostCombatActionEffects(game, combat, parentAction);
    }

    /**
     * Applies superior {@code Phantasmagoria [PRE]}: when the attached minion is
     * blocked, it burns 1 blood or life before block resolution.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the blocked action view, may be {@code null}
     */
    public static void applyPhantasmagoriaOnBlocked(Game game, ActionView action) {
        MinionActionResolvers.applyPhantasmagoriaOnBlocked(game, action);
    }

    /**
     * Validates that {@code TARGET_MINION} refers to any uncontested
     * {@link Region#READY} minion (used by {@code Phantasmagoria}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> attachToAnyMinionTargetValidator() {
        return MinionActionResolvers.attachToAnyMinionTargetValidator();
    }

    /**
     * Usability predicate checking whether any uncontested {@link Region#READY}
     * minion exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAnyReadyMinion() {
        return MinionActionResolvers.hasAnyReadyMinion();
    }

    /**
     * Resolves {@code Phantasmagoria}: moves the card to {@link Region#IN_PLAY},
     * records its {@link Attributes#EFFECT_LEVEL}, attaches it to the targeted
     * minion while keeping control with the acting player, and reconciles.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} for {@code [PRE]}, {@code false} for
     *                 {@code [pre]}
     */
    public static void resolvePhantasmagoriaAction(Game game, ActionView action, boolean superior) {
        MinionActionResolvers.resolvePhantasmagoriaAction(game, action, superior);
    }

    /**
     * Opens a follow-up prompt action for the given controller and subject.
     *
     * @param game           the current game instance
     * @param gameActionId   the follow-up {@link GameActionDefinition} ID
     * @param controllerId   the player UUID who responds to the prompt
     * @param subjectId      the subject entity UUID
     * @param parentActionId optional parent {@link ActionView} UUID, or {@code null}
     */
    public static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId) {
        MinionActionResolvers.openFollowUpPrompt(game, gameActionId, controllerId, subjectId, parentActionId);
    }

    /**
     * Opens a follow-up prompt action with additional initial entity attributes.
     *
     * @param game            the current game instance
     * @param gameActionId    the follow-up {@link GameActionDefinition} ID
     * @param controllerId    the player UUID who responds to the prompt
     * @param subjectId       the subject entity UUID
     * @param parentActionId  optional parent {@link ActionView} UUID, or {@code null}
     * @param extraAttributes extra attributes copied onto the spawned {@link GameActionView}
     */
    public static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId,
            Map<String, String> extraAttributes) {
        MinionActionResolvers.openFollowUpPrompt(game, gameActionId, controllerId, subjectId, parentActionId, extraAttributes);
    }

    /**
     * Resolves playing a {@code Fee Stake} card: moves it to
     * {@link Region#IN_PLAY},
     * attaches it to the acting Anarch vampire, checks contest status, and
     * reconciles the acting player.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveAttachFeeStakeAction(Game game, ActionView action) {
        MinionActionResolvers.resolveAttachFeeStakeAction(game, action);
    }

    /**
     * Creates the {@code +1} stealth political action provided by an in-play
     * {@code Fee Stake} card allowing vampires to call a referendum to burn it.
     *
     * @param cardId card identifier of the Fee Stake card, must not be null
     * @param city   city name of the Baron title, must not be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder feeStakeBurnPoliticalAction(String cardId, String city) {
        return MinionActionResolvers.feeStakeBurnPoliticalAction(cardId, city);
    }

    /**
     * Adds {@code amount} corruption counters belonging to {@code placingPlayerId}
     * onto {@code minion}.
     *
     * @param minion          the target minion view, may be {@code null}
     * @param placingPlayerId player UUID placing the counters, may be {@code null}
     * @param amount          number of counters to add (positive)
     */
    public static void addCorruptionCounter(View minion, UUID placingPlayerId, int amount) {
        MinionActionResolvers.addCorruptionCounter(minion, placingPlayerId, amount);
    }

    /**
     * Returns the number of corruption counters placed on {@code minion} by
     * {@code placingPlayerId}.
     *
     * @param minion          the minion view, may be {@code null}
     * @param placingPlayerId player UUID, may be {@code null}
     * @return corruption counter count
     */
    public static int corruptionCounters(View minion, UUID placingPlayerId) {
        return MinionActionResolvers.corruptionCounters(minion, placingPlayerId);
    }

    /**
     * Burns {@code amount} corruption counters placed by {@code placingPlayerId}
     * from {@code minion} if at least that many are present.
     *
     * @param minion          the target minion view, may be {@code null}
     * @param placingPlayerId player UUID who placed the counters, may be {@code null}
     * @param amount          positive number of counters to burn
     * @return {@code true} if {@code amount} counters were burned; {@code false} otherwise
     */
    public static boolean burnCorruptionCounters(View minion, UUID placingPlayerId, int amount) {
        return MinionActionResolvers.burnCorruptionCounters(minion, placingPlayerId, amount);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code The Platinum Protocol [pro]} prompting the acting player to put 1
     * corruption counter on a minion controlled by the target Methuselah.
     *
     * @return the {@code The Platinum Protocol [pro]} corruption definition
     */
    public static GameActionDefinition platinumProtocolCorrupt() {
        return MinionActionResolvers.platinumProtocolCorrupt();
    }

    /**
     * Resolves {@code The Platinum Protocol}: resolves the bleed and, if
     * {@code [pro]}
     * was used and the bleed succeeded ({@code > 0}), prompts the acting player to
     * put 1 corruption counter on a minion controlled by the target Methuselah.
     *
     * @param game    the current game instance, may be {@code null}
     * @param action  the ongoing action view, may be {@code null}
     * @param withPro {@code true} if {@code [pro]} was used
     */
    public static void resolvePlatinumProtocolAction(Game game, ActionView action, boolean withPro) {
        MinionActionResolvers.resolvePlatinumProtocolAction(game, action, withPro);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [obf]} prompting the acting player to lock a ready
     * unlocked minion controlled by the target Methuselah.
     *
     * @return the {@code Break the Bonds [obf]} lock-minion definition
     */
    public static GameActionDefinition breakTheBondsLock() {
        return MinionActionResolvers.breakTheBondsLock();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [pre]} prompting the acting player to add 1 blood to
     * a vampire in their uncontrolled region.
     *
     * @return the {@code Break the Bonds [pre]} add-blood definition
     */
    public static GameActionDefinition breakTheBondsBlood() {
        return MinionActionResolvers.breakTheBondsBlood();
    }

    /**
     * Resolves {@code Break the Bonds}: resolves the bleed and, on success
     * ({@code > 0}), triggers any {@code [obf]} lock and/or {@code [pre]}
     * uncontrolled blood gain prompts.
     *
     * @param game    the current game instance, may be {@code null}
     * @param action  the ongoing action view, may be {@code null}
     * @param withObf {@code true} if {@code [obf]} was used
     * @param withPre {@code true} if {@code [pre]} was used
     */
    public static void resolveBreakTheBondsAction(
            Game game,
            ActionView action,
            boolean withObf,
            boolean withPre) {
        MinionActionResolvers.resolveBreakTheBondsAction(game, action, withObf, withPre);
    }

    /**
     * Resolves {@code Touch of Valeren}: restores up to 3 blood/life to
     * {@code TARGET_MINION}, capped at capacity (vampire) or starting life (ally).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveTouchOfValerenAction(Game game, ActionView action) {
        MinionActionResolvers.resolveTouchOfValerenAction(game, action);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Shroud of Decay [obl]} prompting the target Methuselah to discard
     * up to 2 cards of their choice from hand.
     *
     * @return the {@code Shroud of Decay [obl]} discard definition
     */
    public static GameActionDefinition shroudOfDecayDiscard() {
        return MinionActionResolvers.shroudOfDecayDiscard();
    }

    /**
     * ({@code > 0}), prompts the target Methuselah to discard up to 2 cards from
     * hand.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecayInferior(Game game, ActionView action) {
        MinionActionResolvers.resolveShroudOfDecayInferior(game, action);
    }

    /**
     * Usability predicate checking whether the acting player's prey has at least
     * 7 cards in their {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreySevenAshHeapCards() {
        return MinionActionResolvers.hasPreySevenAshHeapCards();
    }

    /**
     * Resolves {@code Shroud of Decay [OBL]}: removes 7 cards from the acting
     * player's prey's ash heap from the game and burns 3 of the prey's pool.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecaySuperior(Game game, ActionView action) {
        MinionActionResolvers.resolveShroudOfDecaySuperior(game, action);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Enthrall [OBF]/[PRE]} allowing the acting player to optionally burn
     * 1 blood from the acting vampire to draw 1 card from their crypt.
     *
     * @return the {@code Enthrall} crypt-draw choice definition
     */
    public static GameActionDefinition enthrallDrawCrypt() {
        return MinionActionResolvers.enthrallDrawCrypt();
    }

    /**
     * Resolves {@code Enthrall [OBF]/[PRE]}: resolves the bleed and, on success
     * ({@code > 0}), prompts the acting player to optionally burn 1 blood to draw
     * 1 card from their crypt.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveEnthrallSuperior(Game game, ActionView action) {
        MinionActionResolvers.resolveEnthrallSuperior(game, action);
    }

    /**
     * Validates that {@code TARGET_CARD} refers to an Ally card in any player's
     * {@link Region#ASH_HEAP} (used by {@code Putrescent Sustenance}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> allyInAnyAshHeapTargetValidator() {
        return MinionActionResolvers.allyInAnyAshHeapTargetValidator();
    }

    /**
     * Usability predicate checking whether any Ally card exists in any player's
     * {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAllyInAnyAshHeap() {
        return MinionActionResolvers.hasAllyInAnyAshHeap();
    }

    /**
     * Validates that {@code TARGET_MINION} for {@code Putrescent Sustenance}
     * refers to either the acting vampire or a {@link Region#READY} Zombie ally
     * controlled by the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> putrescentBeneficiaryTargetValidator() {
        return MinionActionResolvers.putrescentBeneficiaryTargetValidator();
    }

    /**
     * Resolves {@code Putrescent Sustenance}: removes the targeted ash-heap ally
     * from the game
     * and gives {@code amount} blood (or life, if a Zombie ally) to the
     * beneficiary.
     *
     * @param game   the current game instance
     * @param action the resolving action view
     * @param amount blood or life to grant
     */
    public static void resolvePutrescentSustenanceAction(Game game, ActionView action, int amount) {
        MinionActionResolvers.resolvePutrescentSustenanceAction(game, action, amount);
    }

    static void finishParentFollowUp(Game game, GameActionView followUp) {
        ActionModifierReactionHelpers.finishParentFollowUp(game, followUp);
    }

    /**
     * Internal choice game action opened when a newly attached modifier introduces
     * a
     * block-attempt cost while a minion is already attempting to block, letting the
     * defending player pay the cost or withdraw the block attempt.
     *
     * @return the {@code block_cost_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition blockCostDecision() {
        return ActionModifierReactionHelpers.blockCostDecision();
    }

    /**
     * Adds a block-attempt cost specification to {@code action}. If {@code action}
     * is
     * currently in {@link net.vekn.vtes.enums.ActionState#BLOCK_ATTEMPT} with a
     * declared
     * blocker to whom {@code costSpec} applies, opens {@link #BLOCK_COST_DECISION}
     * for the
     * blocking minion's controller to pay the cost or withdraw the block attempt.
     *
     * @param game     the current game instance
     * @param action   the ongoing action view
     * @param costSpec the block-attempt cost specification (e.g.
     *                 {@code BLOOD_NO_OBL:1})
     */
    public static void applyBlockAttemptCost(Game game, ActionView action, String costSpec) {
        ActionModifierReactionHelpers.applyBlockAttemptCost(game, action, costSpec);
    }

    /**
     * Internal choice game action opened when {@code Dawn Operation [for]} is
     * played
     * while a vampire is attempting to block, letting the blocking player cancel
     * their
     * block attempt or continue blocking.
     *
     * @return the {@code 100501:decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition dawnOperationDecision() {
        return ActionModifierReactionHelpers.dawnOperationDecision();
    }

    /**
     * Cancel-window game action allowing the blocking minion's controller to burn 1
     * pool
     * during {@link GameWindow#CANCEL_WINDOW} to cancel
     * {@code True Love's Face [OBF][PRE]}
     * as it is played.
     *
     * @return the {@code 102041:cancel} {@link GameActionDefinition}
     */
    public static GameActionDefinition trueLovesFaceCancel() {
        return ActionModifierReactionHelpers.trueLovesFaceCancel();
    }

    /**
     * Applies {@code Dawn Operation}: upgrades all combat damage inflicted on
     * vampires
     * during the resulting combat to aggravated, and if {@code allowCancel} is
     * {@code true}
     * while a vampire is attempting to block, opens
     * {@link #DAWN_OPERATION_DECISION}.
     *
     * @param game        the current game instance
     * @param action      the ongoing action view
     * @param allowCancel {@code true} for inferior {@code [for]}, {@code false} for
     *                    superior {@code [FOR]}
     */
    public static void applyDawnOperation(Game game, ActionView action, boolean allowCancel) {
        ActionModifierReactionHelpers.applyDawnOperation(game, action, allowCancel);
    }

    /**
     * Internal choice game action opened after a successful bleed with
     * {@code Fever Pitch [FOR]/[PRE]}
     * when the acting vampire does not already have a {@code Fever Pitch} attached,
     * letting the
     * acting player attach it or let it go to the ash heap.
     *
     * @return the {@code 102321:attach_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition feverPitchAttachDecision() {
        return ActionModifierReactionHelpers.feverPitchAttachDecision();
    }

    /**
     * Checks whether {@code Fever Pitch [FOR]/[PRE]} should prompt the acting
     * player to attach
     * after a successful bleed ({@code RESOLVED_BLEED_AMOUNT >= 1}).
     *
     * @param game    the current game instance
     * @param action  the resolving action view
     * @param effects the attached action effects
     * @return {@code true} if {@link #FEVER_PITCH_ATTACH_DECISION} was opened
     */
    public static boolean maybePromptFeverPitchAttach(Game game, ActionView action, List<ActionEffectView> effects) {
        return ActionModifierReactionHelpers.maybePromptFeverPitchAttach(game, action, effects);
    }

    /**
     * Returns {@code true} when {@code Elen Kamjian} ({@code 201585}) is subject to her mandatory
     * {@code +1 bleed} condition.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject candidate minion view, may be {@code null}
     * @return {@code true} when Elen Kamjian's mandatory bleed condition applies
     */
    public static boolean isElenMandatoryBleedCondition(Game game, View subject) {
        return MinionActionResolvers.isElenMandatoryBleedCondition(game, subject);
    }

    /**
     * Opens {@link #ILONKA_BLEED_RESPONSE} if {@code victimId} controls a ready {@code Ilonka}
     * ({@code 201673}) after a successful bleed against {@code victimId}.
     *
     * @param game           the current game instance, may be {@code null}
     * @param victimId       the bled Methuselah UUID, may be {@code null}
     * @param actingPlayerId the acting Methuselah UUID, may be {@code null}
     * @return {@code true} if the follow-up prompt was opened
     */
    public static boolean maybePromptIlonkaBleedResponse(Game game, UUID victimId, UUID actingPlayerId) {
        return MinionActionResolvers.maybePromptIlonkaBleedResponse(game, victimId, actingPlayerId);
    }

    /**
     * Diverts a bleed via {@code Spying Mission [OBF]}: marks the bleed as diverted
     * (0 pool burned,
     * unsuccessful) and attaches {@code Spying Mission} to the acting vampire
     * targeting the
     * bleed's target Methuselah.
     *
     * @param game   the current game instance
     * @param action the ongoing bleed action view
     * @param effect the attached {@code Spying Mission} effect view
     */
    public static void applySpyingMissionDivert(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.applySpyingMissionDivert(game, action, effect);
    }

    /**
     * Puts {@code Loup} into play attached to the acting player and marks
     * {@link Attributes#LOUP_PLAYED_THIS_TURN} on {@link GameView}.
     *
     * @param game   the current game instance
     * @param action the ongoing action view
     * @param effect the attached {@code Loup} effect view
     */
    public static void applyLoup(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.applyLoup(game, action, effect);
    }

    /**
     * Burns all in-play {@code Loup} cards to their owners' ash heaps (at end of
     * turn
     * or after a Toreador performs a successful action).
     *
     * @param game the current game instance
     */
    public static void burnAllInPlayLoups(Game game) {
        ActionModifierReactionHelpers.burnAllInPlayLoups(game);
    }

    /**
     * Burns all in-play {@code Loup} cards if {@code action}'s acting minion is a
     * Toreador.
     *
     * @param game   the current game instance
     * @param action the successful action view
     */
    public static void burnLoupOnSuccessfulToreadorAction(Game game, ActionView action) {
        ActionModifierReactionHelpers.burnLoupOnSuccessfulToreadorAction(game, action);
    }

    /**
     * Attaches {@code Shadow Cast [OBL]} in {@link Region#IN_PLAY} to the acting
     * vampire,
     * recording the target Methuselah of the directed action.
     *
     * @param game   the current game instance
     * @param action the successful directed action view
     * @param effect the attached {@code Shadow Cast} effect view
     */
    public static void attachShadowCast(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.attachShadowCast(game, action, effect);
    }

    /**
     * Attaches {@code Shadow Cloak [OBL]} in {@link Region#IN_PLAY} to the acting
     * vampire.
     *
     * @param game   the current game instance
     * @param action the successful action view
     * @param effect the attached {@code Shadow Cloak} effect view
     */
    public static void attachShadowCloak(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.attachShadowCloak(game, action, effect);
    }

    /**
     * Burns any in-play {@code Shadow Cloak} controlled by {@code playerId} during
     * their Unlock phase.
     *
     * @param game     the current game instance
     * @param playerId the unlocking player UUID
     */
    public static void burnShadowCloaksForPlayer(Game game, UUID playerId) {
        ActionModifierReactionHelpers.burnShadowCloaksForPlayer(game, playerId);
    }

    /**
     * Applies {@code Hedonism}: fails the current block attempt and prevents that
     * minion from
     * attempting to block again, locks both the {@code Hedonism} vampire and the
     * blocking minion,
     * and if {@code queueCombat} is {@code true}, queues a standalone combat
     * between them after
     * the current action resolves.
     *
     * @param game        the current game instance
     * @param action      the ongoing action view
     * @param effect      the attached {@code Hedonism} effect view
     * @param queueCombat {@code true} for inferior {@code [for]/[pre]},
     *                    {@code false} for superior
     */
    public static void applyHedonism(Game game, ActionView action, ActionEffectView effect, boolean queueCombat) {
        ActionModifierReactionHelpers.applyHedonism(game, action, effect, queueCombat);
    }

    /**
     * Starts a standalone combat queued by {@code Hedonism [for]/[pre]} if present
     * and both
     * combatants are still ready and uncontested.
     *
     * @param game the current game instance
     */
    public static void launchQueuedCombatIfPresent(Game game) {
        ActionModifierReactionHelpers.launchQueuedCombatIfPresent(game);
    }

    /**
     * Applies {@code Go-getter [OBF]}: burns 1 blood from the acting Ravnos
     * (already paid via card
     * cost or here) and continues the blocked action as if unblocked.
     *
     * @param game   the current game instance
     * @param action the blocked action view in
     *               {@link net.vekn.vtes.enums.ActionState#POST_BLOCK}
     * @param effect the attached {@code Go-getter} effect view
     */
    public static void applyGoGetterContinue(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.applyGoGetterContinue(game, action, effect);
    }

    /**
     * Creates a {@link GameActionArgument} selecting any ready, uncontested, locked
     * vampire
     * (used by {@code The Sleeping Mind [dom]}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument lockedReadyVampireTargetArgument(String argumentName) {
        return ActionModifierReactionHelpers.lockedReadyVampireTargetArgument(argumentName);
    }

    /**
     * Creates a {@link GameActionArgument} selecting any ready, uncontested vampire
     * (used by {@code Telepathic Vote Counting [AUS]} and
     * {@code Seeds of Terror [OBF]/[PRE]}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument readyVampireTargetArgument(String argumentName) {
        return ActionModifierReactionHelpers.readyVampireTargetArgument(argumentName);
    }

    /**
     * Applies pre-resolution effects from attached modifiers/reactions before
     * action
     * resolution runs (e.g., locking failed blockers for
     * {@code Faceless Night [OBF]}).
     *
     * @param game    the current game instance
     * @param action  the resolving action view
     * @param effects the attached action effects
     */
    public static void applyPreResolutionEffects(Game game, ActionView action, List<ActionEffectView> effects) {
        ActionModifierReactionHelpers.applyPreResolutionEffects(game, action, effects);
    }

    /**
     * Creates the {@link GameActionArgument} selecting a Sabbat vampire in the
     * acting
     * player's uncontrolled region for {@code Magnetic Authority [dom]/[pot]}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument magneticAuthorityTargetArgument() {
        return PoliticalReferendumActions.magneticAuthorityTargetArgument();
    }

    /**
     * Resolves {@code Magnetic Authority}: inferior adds 2 blood to the chosen
     * uncontrolled Sabbat vampire; superior adds 1 blood to each uncontrolled
     * Sabbat vampire controlled by the acting player.
     *
     * @param game     the current game instance
     * @param action   the ongoing political action view
     * @param effect   the attached {@code Magnetic Authority} effect view
     * @param superior {@code true} for {@code [DOM]/[POT]}, {@code false} for
     *                 {@code [dom]/[pot]}
     */
    public static void resolveMagneticAuthority(
            Game game,
            ActionView action,
            ActionEffectView effect,
            boolean superior) {
        PoliticalReferendumActions.resolveMagneticAuthority(game, action, effect, superior);
    }

    /**
     * Resolves a passed {@code Anarch Salon} referendum: each ready Anarch
     * vampire gains 1 blood (capped at capacity) and each Methuselah controlling
     * at least one ready Anarch gains 1 pool.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveAnarchSalon(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveAnarchSalon(game, referendum);
    }

    /**
     * Creates the {@link GameActionArgument} selecting a {@link Region#READY}
     * Sabbat vampire with capacity 7 or more for {@code Cardinal Benediction}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument cardinalBenedictionTargetArgument() {
        return PoliticalReferendumActions.cardinalBenedictionTargetArgument();
    }

    /**
     * Resolves a passed {@code Cardinal Benediction} referendum: attaches the
     * card to the chosen Sabbat vampire in {@link Region#IN_PLAY} to represent
     * the Cardinal title.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveCardinalBenediction(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveCardinalBenediction(game, referendum);
    }

    /**
     * Creates a {@link GameActionArgument} selecting any {@link Region#IN_PLAY}
     * location permanent (used by {@code Disputed Territory}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument anyInPlayLocationTargetArgument(String argumentName) {
        return PoliticalReferendumActions.anyInPlayLocationTargetArgument(argumentName);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a Camarilla Clan Justicar title political action.
     *
     * @param clan required vampire clan name, must not be null
     * @return configured political action builder
     */
    public static GameActionDefinitionBuilder clanJusticarAction(String clan) {
        return PoliticalReferendumActions.clanJusticarAction(clan);
    }

    /**
     * Creates a {@link GameActionArgument} selecting any active (non-ousted)
     * Methuselah (used by {@code Disputed Territory}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument anyActivePlayerTargetArgument(String argumentName) {
        return PoliticalReferendumActions.anyActivePlayerTargetArgument(argumentName);
    }

    /**
     * Resolves a passed {@code Disputed Territory} referendum: transfers control
     * of the chosen location permanent to the chosen Methuselah.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveDisputedTerritory(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveDisputedTerritory(game, referendum);
    }

    /**
     * Resolves a passed {@code Domain Challenge} referendum: each active
     * Methuselah burns 1 pool for each locked ready minion they control.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveDomainChallenge(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveDomainChallenge(game, referendum);
    }

    /**
     * Creates the {@link GameActionArgument} selecting {@code X >= 0} ready
     * unlocked Anarchs controlled by the calling player for
     * {@code Revolutionary Council} ({@code "NONE"} or blank for {@code X = 0}).
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAnarchsArgument() {
        return PoliticalReferendumActions.revolutionaryCouncilAnarchsArgument();
    }

    /**
     * Creates the {@link GameActionArgument} allocating {@code 2X} points among
     * Methuselahs, locations, and equipment for {@code Revolutionary Council}
     * ({@code "NONE"} or blank when {@code X = 0}).
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAllocationsArgument() {
        return PoliticalReferendumActions.revolutionaryCouncilAllocationsArgument();
    }

    /**
     * Resolves a passed {@code Revolutionary Council} referendum: locks each
     * chosen Anarch, burns pool from allocated Methuselahs, and burns allocated
     * locations and equipment.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveRevolutionaryCouncil(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveRevolutionaryCouncil(game, referendum);
    }

    /**
     * Creates the {@link GameActionArgument} selecting a Methuselah or
     * {@code "NONE"} for {@code Cold War}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarPlayerArgument() {
        return PoliticalReferendumActions.coldWarPlayerArgument();
    }

    /**
     * Creates the {@link GameActionArgument} selecting a location or
     * {@code "NONE"} for {@code Cold War}, enforcing that at least one target
     * is chosen and choosing both requires a Cardinal or Regent.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarLocationArgument() {
        return PoliticalReferendumActions.coldWarLocationArgument();
    }

    /**
     * Resolves a passed {@code Cold War} referendum: burns 3 pool from the
     * chosen Methuselah (if any) and burns the chosen location (if any).
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveColdWar(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveColdWar(game, referendum);
    }

    /**
     * Creates the {@link GameActionArgument} selecting one or more active
     * Methuselahs for {@code Empires Fall}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument empiresFallPlayersArgument() {
        return PoliticalReferendumActions.empiresFallPlayersArgument();
    }

    /**
     * Resolves a passed {@code Empires Fall} referendum: each chosen Methuselah
     * burns 1 pool, plus 3 additional pool if they control a ready vampire with
     * capacity 8 or more.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveEmpiresFall(Game game, ReferendumView referendum) {
        PoliticalReferendumActions.resolveEmpiresFall(game, referendum);
    }

    /**
     * Returns {@code true} if {@code view} is an uncontested in-play Equipment permanent
     * (excluding cards that count as locations rather than equipment in play, such as Living Manse).
     *
     * @param game the current game state
     * @param view candidate permanent view
     * @return {@code true} if {@code view} counts as in-play equipment
     */
    public static boolean isInPlayEquipment(Game game, View view) {
        return ActionModifierReactionHelpers.isInPlayEquipment(game, view);
    }

    /**
     * Detaches {@code permanent} from any parent view and moves it to its owner's
     * ash heap.
     *
     * @param game      the current game instance
     * @param permanent the in-play permanent card view to burn
     */
    public static void burnPermanentToAshHeap(Game game, View permanent) {
        ActionModifierReactionHelpers.burnPermanentToAshHeap(game, permanent);
    }

    /**
     * Locks the reacting vampire and records a dynamic bleed reduction equal to the
     * action's
     * current {@link ActionView#bleedAmount()} so the bleed becomes {@code 0} while
     * still allowing
     * subsequent bleed increases (e.g. {@code Visions of Zapathasura [OBF][PRE]}).
     *
     * @param game   the current game instance
     * @param action the ongoing bleed action
     * @param effect the attached reaction effect view
     */
    public static void reduceBleedToZeroOnAttach(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.reduceBleedToZeroOnAttach(game, action, effect);
    }

    /**
     * Attaches {@code Melange [AUS]} to the acting minion when the reacting vampire
     * blocks,
     * preserving the reacting player as controller and recording the reacting
     * vampire in
     * {@link Attributes#SUBJECT}.
     *
     * @param game   the current game instance
     * @param action the blocked action view
     * @param effect the attached {@code Melange} effect view
     */
    public static void attachMelangeOnBlock(Game game, ActionView action, ActionEffectView effect) {
        ActionModifierReactionHelpers.attachMelangeOnBlock(game, action, effect);
    }

    /**
     * Resolves {@code Dogged Pursuit}: locks the reacting vampire if it did not
     * block this action,
     * and at superior {@code [ANI]} attaches the card to the vampire when not
     * blocked (max 1).
     *
     * @param game     the current game instance
     * @param action   the resolving action view
     * @param effect   the attached {@code Dogged Pursuit} effect view
     * @param superior {@code true} for superior {@code [ANI]}
     */
    public static void applyDoggedPursuitResolution(
            Game game, ActionView action, ActionEffectView effect, boolean superior) {
        ActionModifierReactionHelpers.applyDoggedPursuitResolution(game, action, effect, superior);
    }

    /**
     * Clears {@link Attributes#SHADOW_SENTINEL_PLAYED} on all minions controlled by
     * {@code playerId}
     * at the start of their unlock phase.
     *
     * @param game     the current game instance
     * @param playerId controller player UUID
     */
    public static void clearShadowSentinelForPlayer(Game game, UUID playerId) {
        ActionModifierReactionHelpers.clearShadowSentinelForPlayer(game, playerId);
    }

    /**
     * Returns {@code true} if {@code view} is a ready, locked, uncontested Wraith
     * or Zombie ally
     * controlled by {@code controllerId} that is not already awake for the current
     * action.
     *
     * @param game         the current game instance
     * @param view         the candidate ally view
     * @param controllerId controller player UUID
     * @return {@code true} if eligible to wake via {@code Shadow Sentinel [OBL]}
     */
    public static boolean isEligibleShadowSentinelAlly(Game game, View view, UUID controllerId) {
        return ActionModifierReactionHelpers.isEligibleShadowSentinelAlly(game, view, controllerId);
    }

    /**
     * Creates a {@link GameActionArgument} selecting a locked ready Wraith or
     * Zombie ally
     * controlled by the reacting player (used by {@code Shadow Sentinel [OBL]}).
     *
     * @param argumentName target argument name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument lockedReadyWraithOrZombieAllyTargetArgument(String argumentName) {
        return ActionModifierReactionHelpers.lockedReadyWraithOrZombieAllyTargetArgument(argumentName);
    }

    /**
     * Returns the total number of corruption counters on {@code minion} across all players.
     *
     * @param minion the minion view, may be {@code null}
     * @return total corruption counter count
     */
    public static int totalCorruptionCounters(View minion) {
        return MinionActionResolvers.totalCorruptionCounters(minion);
    }

    /**
     * Removes one corruption counter from {@code minion} if any are present.
     *
     * @param minion the target minion view, may be {@code null}
     * @return {@code true} if a corruption counter was removed
     */
    public static boolean removeOneCorruptionCounter(View minion) {
        return MinionActionResolvers.removeOneCorruptionCounter(minion);
    }

    /**
     * Returns {@code true} if {@code playerId} controls at least one uncontested in-play
     * vampire matching {@code cardId}.
     *
     * @param game     the current game instance
     * @param playerId controller player UUID
     * @param cardId   crypt card ID
     * @return {@code true} when such a vampire is in play and uncontested
     */
    public static boolean hasInPlayVampire(Game game, UUID playerId, String cardId) {
        return CombatContinuationActions.hasInPlayVampire(game, playerId, cardId);
    }

    /**
     * Fires {@code Gnaeus Aemilius Augustinus}'s unlock-phase prompt when {@code active}
     * controls a ready uncontested Gnaeus and has a non-ousted prey with a ready minion.
     *
     * @param game   the current game instance
     * @param active the active player entering unlock phase
     */
    public static void maybeTriggerGnaeusUnlock(Game game, PlayerView active) {
        CombatContinuationActions.maybeTriggerGnaeusUnlock(game, active);
    }

    /**
     * Creates the {@code Gnaeus Aemilius Augustinus} unlock-phase prompt allowing the prey
     * to choose one ready minion they control to take 1 unpreventable damage.
     *
     * @return the {@link GameActionDefinition} for Gnaeus unlock damage
     */
    public static GameActionDefinition gnaeusUnlockDamageDecision() {
        return CombatContinuationActions.gnaeusUnlockDamageDecision();
    }

    /**
     * Returns {@code true} if {@code subject} has already played {@code Form of Mist}
     * at superior during the current action (or current standalone combat).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if superior {@code Form of Mist} was already used by {@code subject}
     */
    public static boolean isFormOfMistSuperiorUsed(Game game, View subject) {
        return CombatContinuationActions.isFormOfMistSuperiorUsed(game, subject);
    }

    /**
     * Returns {@code true} if {@code subject} is the acting vampire in a blocked
     * action's combat and can burn 1 blood to continue the action with superior
     * {@code Form of Mist}.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if continuing the action is legal
     */
    public static boolean canContinueWithFormOfMistSuperior(Game game, View subject) {
        return CombatContinuationActions.canContinueWithFormOfMistSuperior(game, subject);
    }

    /**
     * Records that {@code subjectId} has played {@code Form of Mist} at superior
     * during the current action (or current standalone combat).
     *
     * @param combat    the active combat view, may be {@code null}
     * @param subjectId the vampire UUID, may be {@code null}
     */
    public static void recordFormOfMistSuperiorUsed(CombatView combat, UUID subjectId) {
        CombatContinuationActions.recordFormOfMistSuperiorUsed(combat, subjectId);
    }

    /**
     * Resolves superior {@code Form of Mist [PRO]}: when the acting vampire chose to
     * continue the action after combat ends ({@code continueActionAfterCombat}) and
     * was blocked, burns 1 blood and grants {@code +1 stealth} to the parent action;
     * otherwise clears {@code continueActionAfterCombat} so combat ends normally.
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param striker  the striking vampire view
     * @param source   the strike source view
     * @param declared the declared strike
     * @param opposing the opposing declared strike
     */
    public static void resolveFormOfMistSuperiorStrike(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        CombatContinuationActions.resolveFormOfMistSuperiorStrike(game, combat, striker, source, declared, opposing);
    }

    /**
     * Triggers the optional superior {@code Revelation of the Serpent [PRE][PRO]}
     * follow-up prompt after a successful bleed if the target Methuselah controls
     * at least one ready minion with at least 2 of the acting player's corruption
     * counters.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the resolved bleed action view, may be {@code null}
     * @param effect the attached action effect view, may be {@code null}
     */
    public static void triggerRevelationOfTheSerpentUnlock(Game game, ActionView action, ActionEffectView effect) {
        CombatContinuationActions.triggerRevelationOfTheSerpentUnlock(game, action, effect);
    }

    /**
     * Returns {@code true} if a combat is currently queued on the {@link net.vekn.vtes.views.GameView}.
     *
     * @param game the current game instance, may be {@code null}
     * @return {@code true} when a queued combat is present
     */
    public static boolean hasQueuedCombat(Game game) {
        return CombatContinuationActions.hasQueuedCombat(game);
    }

    /**
     * Returns {@code true} if {@code subject} is in an active combat at
     * {@link CombatStep#END_OF_COMBAT} and both combatants remain ready and
     * staying in the ready region (eligible to start a new round).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the combatant view, may be {@code null}
     * @return {@code true} when a new round can be started from {@code END_OF_COMBAT}
     */
    public static boolean canStartNewRoundAtEndOfCombat(Game game, View subject) {
        return CombatContinuationActions.canStartNewRoundAtEndOfCombat(game, subject);
    }

    /**
     * Returns {@code true} if {@code subject} can queue a new combat from
     * {@link CombatStep#END_OF_COMBAT} (both combatants ready/staying and no
     * combat is already queued).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the combatant view, may be {@code null}
     * @return {@code true} when a new combat can be queued
     */
    public static boolean canQueueCombatAtEndOfCombat(Game game, View subject) {
        return CombatContinuationActions.canQueueCombatAtEndOfCombat(game, subject);
    }

    /**
     * Queues a new combat between the current combat's acting and defending
     * minions when {@code combat} ends, canceling any pending after-combat
     * action-continuation effects (such as superior {@code Form of Mist}).
     *
     * @param game   the current game instance, may be {@code null}
     * @param combat the active combat view, may be {@code null}
     */
    public static void queueNextCombatFromEndOfCombat(Game game, CombatView combat) {
        CombatContinuationActions.queueNextCombatFromEndOfCombat(game, combat);
    }

    /**
     * Launches a queued combat belonging to {@code action} if present and both
     * combatants are still ready and uncontested, leaving {@code action} in
     * {@link ActionState#IN_COMBAT}.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the suspended parent action view, may be {@code null}
     * @return {@code true} if a new combat was launched for {@code action}
     */
    public static boolean launchQueuedCombatForActionIfPresent(Game game, ActionView action) {
        return CombatContinuationActions.launchQueuedCombatForActionIfPresent(game, action);
    }

    /**
     * Returns {@code true} if {@code subject} has already played {@code Quickness}
     * in the current round of the active combat.
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the vampire being checked, may be {@code null}
     * @return {@code true} if {@code Quickness} was already played this round
     */
    public static boolean isQuicknessUsedThisRound(Game game, View subject) {
        return CombatContinuationActions.isQuicknessUsedThisRound(game, subject);
    }

    /**
     * Records that {@code subject} played {@code Quickness} in the current round
     * of {@code combat}.
     *
     * @param combat  the active combat view, may be {@code null}
     * @param subject the vampire view, may be {@code null}
     */
    public static void recordQuicknessUsedThisRound(CombatView combat, View subject) {
        CombatContinuationActions.recordQuicknessUsedThisRound(combat, subject);
    }

    /**
     * Creates the unlock-phase action for {@code Carfax Abbey}: feeds 1 ready
     * Anarch you control, or up to 2 different ready Anarchs if you control a
     * ready Baron.
     *
     * @return configured in-play {@code Carfax Abbey} unlock action builder
     */
    public static GameActionDefinitionBuilder carfaxAbbeyGainBlood() {
        return CombatContinuationActions.carfaxAbbeyGainBlood();
    }

    /**
     * Resolves {@code Heroic Might}: puts the card in play attached to the acting
     * vampire and records its discipline level ({@code inferior} or
     * {@code superior}).
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} if played at superior Potence
     */
    public static void resolveAttachHeroicMight(Game game, ActionView action, boolean superior) {
        CombatContinuationActions.resolveAttachHeroicMight(game, action, superior);
    }

    /**
     * Returns {@code true} if {@code minion} has one or more hostage counters
     * placed by {@code Carver's Meat Packing and Storage}.
     *
     * @param minion the minion view, may be {@code null}
     * @return {@code true} if hostage counters are present
     */
    public static boolean hasHostageCounters(View minion) {
        return CombatContinuationActions.hasHostageCounters(minion);
    }

    /**
     * Returns entity UUIDs of animal retainer cards in {@code actingMinion}'s
     * controller's hand that can be employed via
     * {@code Biothaumaturgic Experiment [tha]} (ignoring clan/sect/discipline
     * requirements, paying normal blood/pool cost plus {@code extraPoolRequired}).
     *
     * @param game              the current game instance, may be {@code null}
     * @param actingMinion      the acting minion view, may be {@code null}
     * @param extraPoolRequired additional pool cost required for the action card
     *                          itself
     * @return list of eligible hand card entity UUIDs
     */
    public static List<UUID> eligibleAnimalRetainersInHand(
            Game game, View actingMinion, int extraPoolRequired) {
        return CombatContinuationActions.eligibleAnimalRetainersInHand(game, actingMinion, extraPoolRequired);
    }

    /**
     * Resolves {@code Biothaumaturgic Experiment [tha]}: employs the chosen animal
     * retainer from the acting player's hand onto the acting vampire, ignoring
     * requirements and paying its printed blood/pool cost as normal.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveBiothaumaturgicExperimentInferior(Game game, ActionView action) {
        CombatContinuationActions.resolveBiothaumaturgicExperimentInferior(game, action);
    }

    /**
     * Resolves {@code Biothaumaturgic Experiment [THA]}: puts the card in play
     * attached to the chosen minion controlled by the acting player (+1 strength
     * and 1 optional maneuver each combat).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveBiothaumaturgicExperimentSuperior(Game game, ActionView action) {
        CombatContinuationActions.resolveBiothaumaturgicExperimentSuperior(game, action);
    }

    /**
     * Resolves {@code Rutor's Hand}: attaches the card to the acting vampire
     * locked, then applies 1 unpreventable environmental aggravated damage — or, at
     * superior {@code [THA]} when the vampire has at least 3 blood, opens
     * {@link #RUTORS_HAND_DECISION} allowing the controller to burn 3 blood to be
     * immune to that aggravated damage.
     *
     * @param game     the current game instance, may be {@code null}
     * @param action   the ongoing action view, may be {@code null}
     * @param superior {@code true} if played at superior Blood Sorcery/Thaumaturgy
     */
    public static void resolveRutorsHand(Game game, ActionView action, boolean superior) {
        CombatContinuationActions.resolveRutorsHand(game, action, superior);
    }

    /**
     * Builds the {@link #RUTORS_HAND_DECISION} follow-up prompt allowing the
     * controller of a vampire who resolved {@code Rutor's Hand [THA]} to burn 3
     * blood to be immune to its 1 aggravated damage, or take the aggravated damage.
     *
     * @return the {@code 101664:decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition rutorsHandDecision() {
        return CombatContinuationActions.rutorsHandDecision();
    }

    /**
     * Returns entity UUIDs of combat cards (including hybrid cards whose type
     * includes {@code Combat}) currently in {@code playerId}'s hand.
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId Methuselah entity UUID, may be {@code null}
     * @return list of matching hand card entity UUIDs
     */
    public static List<UUID> eligibleCombatCardsInHand(Game game, UUID playerId) {
        return CombatContinuationActions.eligibleCombatCardsInHand(game, playerId);
    }

    /**
     * Discards {@code cardId} from {@code playerId}'s hand directly to their ash
     * heap without drawing a replacement card (used when discarding as a cost, e.g.
     * {@code Haqim's Law: Retribution}).
     *
     * @param game     the current game instance, may be {@code null}
     * @param playerId Methuselah entity UUID, may be {@code null}
     * @param cardId   hand card entity UUID to discard, may be {@code null}
     */
    public static void discardCardFromHandWithoutDraw(Game game, UUID playerId, UUID cardId) {
        CombatContinuationActions.discardCardFromHandWithoutDraw(game, playerId, cardId);
    }

    /**
     * Returns {@code true} if the current {@link GameWindow#CANCEL_WINDOW} contains
     * a {@link Card#isFrenzy() frenzy} card being played on a Salubri controlled by
     * {@code controllerId} (for {@code Meditative Grove}).
     *
     * @param game         the current game instance, may be {@code null}
     * @param controllerId Methuselah entity UUID controlling {@code Meditative Grove}
     * @return {@code true} if a frenzy card is being played on a controlled Salubri
     */
    public static boolean isFrenzyPlayedOnControlledSalubri(Game game, UUID controllerId) {
        return CombatContinuationActions.isFrenzyPlayedOnControlledSalubri(game, controllerId);
    }
}
