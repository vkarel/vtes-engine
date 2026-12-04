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
import net.vekn.vtes.exceptions.TraceContext;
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
     * Provided game action ID for {@code Fleshforge Chamber} (store Ghoul
     * ally/retainer from hand).
     */
    public static final String FLESHFORGE_STORE = "102354:store";

    private static final BiPredicate<Game, View> READY_MINION_ACTION = allOf(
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

    private static BiPredicate<Game, View> hasTransfers(int minTransfers) {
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
                            return capacity > 0 && canPayBlood(capacity).test(game, subject);
                        }))
                .evaluate((game, actionView) -> {
                    View card = requireUncontrolledSubject(actionView, "influenceOut");
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                    int capacity = card.optionalInteger(Attributes.CAPACITY, 0);
                    TraceContext.of(card, "influenceOut")
                            .argument("blood", blood)
                            .argument("capacity", capacity)
                            .require(() -> capacity > 0 && blood >= capacity,
                                    "Insufficient blood for influenceOut: blood=${blood}, capacity=${capacity}");
                    card.moveTo(Region.READY);
                    player.reconcile();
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

    private static void moveRescuedVampireToReady(Game game, View target) {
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
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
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
        if (game == null || action == null || blocker == null || !isVampire().test(game, blocker)) {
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
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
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
                        .ifPresent(diablerist -> diablerist.burn(Region.ASH_HEAP)))
                .build();
    }

    private static boolean isDisciplineCard(View cardView) {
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

    private static void completeDiablerie(Game game, View diablerist, View victim) {
        if (game == null || diablerist == null || victim == null) {
            return;
        }
        if (victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                || hasHostageCounters(victim)) {
            return;
        }
        int victimBlood = victim.optionalInteger(Attributes.BLOOD, 0);
        if (victimBlood > 0) {
            diablerist.set(Attributes.BLOOD, diablerist.optionalInteger(Attributes.BLOOD, 0) + victimBlood);
            victim.set(Attributes.BLOOD, 0);
        }
        UUID diableristCtrlId = diablerist.optionalId(Attributes.CONTROLLER).orElse(null);
        for (View attached : List.copyOf(victim.attachedViews())) {
            boolean isEquipment = attached.optionalCard()
                    .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false);
            if (isEquipment) {
                victim.detachView(attached);
                if (diableristCtrlId != null) {
                    attached.set(Attributes.CONTROLLER, diableristCtrlId);
                }
                diablerist.attachView(attached);
                game.checkContest(attached);
            }
        }
        victim.burn(Region.ASH_HEAP);
        diablerist.reconcile();
        if (diableristCtrlId != null) {
            PlayerView ctrlPlayer = resolvePlayerView(game, diableristCtrlId);
            if (ctrlPlayer != null) {
                ctrlPlayer.reconcile();
            }
        }
        if (!diablerist.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()
                && diablerist.isInPlay()
                && diableristCtrlId != null) {
            startBloodHuntReferendum(game, diablerist, diableristCtrlId);
        }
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
                game.registerEntity(builder.build());
                game.view().set(Attributes.GAME_ACTION, promptId);
                GameActionView promptView = game.getView(promptId, GameActionView.class);
                promptView.initGameAction();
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
        payPool(game, target, amount);
        action.set(Attributes.RESOLVED_BLEED_AMOUNT, amount);
        game.view().appendCurrentActionLogDetail(
                target.optionalString(Attributes.PLAYER_NAME).orElse("Target")
                        + " lost " + amount + " pool (bleed)");
        action.actingPlayer()
                .filter(actor -> !actor.isOusted())
                .ifPresent(actor -> game.view().setEdgeHolder(actor.id()));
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
                .assignable(isVampire())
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
        return archetypeMaster(false, false);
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
        return archetypeMaster(readyOnly, trifle, false);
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
        BiPredicate<Game, View> baseTarget = readyOnly
                ? allOf(isVampire(), isReady(), hasNoArchetype())
                : allOf(isVampire(), hasNoArchetype());
        BiPredicate<Game, View> validTarget = sabbatOnly
                ? allOf(baseTarget, hasSect(Sect.SABBAT))
                : baseTarget;
        Region[] regions = readyOnly
                ? new Region[] { Region.READY }
                : new Region[] { Region.READY, Region.TORPOR };
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(regions)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> validTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "archetypeMaster")
                                    .noSuchElement("Subject is missing for archetype master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    targetMinion.attachView(card);
                    card.syncProvidedGameActions();
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
                });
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
        BiPredicate<Game, View> validTarget = independentOnly
                ? allOf(isVampire(), hasClan("Salubri"), hasSect(Sect.INDEPENDENT), hasNoArchetype())
                : allOf(isVampire(), hasClan("Salubri"), hasNoArchetype());
        BiPredicate<Game, View> baseUsable = allOf(
                inPhase(Phase.MASTER),
                controlsMinionMatching(allOf(isReady(), hasClan("Salubri"))),
                controlsMinionMatching(validTarget));
        BiPredicate<Game, View> usable = poolCost > 0
                ? allOf(baseUsable, canPayPool(poolCost))
                : baseUsable;
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(usable)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> validTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "salubriArchetypeMaster")
                                    .noSuchElement("Subject is missing for Salubri archetype master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    targetMinion.attachView(card);
                    game.checkContest(card);
                    card.syncProvidedGameActions();
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
                });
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
        return GameActionDefinitionBuilder.create(SAULOTS_AVENGING_FIST_RUSH)
                .name("Enter Combat (Saulot's Avenging Fist)")
                .action(ActionDefinition.builder(SAULOTS_AVENGING_FIST_RUSH)
                        .enterCombat()
                        .directed(true)
                        .baseStealth((game, action) -> action.targetMinion()
                                .map(t -> hasClan("Tremere").test(game, t) ? 1 : 0)
                                .orElse(0))
                        .resolveAction((game, action) -> action.targetMinionId()
                                .ifPresent(tId -> CombatView.createFromAction(game, action, tId, false)))
                        .build())
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && isReady().test(game, v)
                                && !hasClan("Salubri").test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .filter(v -> !hasClan("Salubri").test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build());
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
        return GameActionDefinitionBuilder.create(SAULOTS_GUIDING_WISDOM_ABSTAIN)
                .name("Force Abstain (Saulot's Guiding Wisdom)")
                .use()
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isContested()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView ref = refOpt.get();
                    return game.views().anyMatch(v -> isVampire().test(game, v)
                            && isReady().test(game, v)
                            && !ref.isMinionAbstaining(v.id()));
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            Optional<ReferendumView> refOpt = game.view().currentReferendum();
                            if (refOpt.isEmpty()) {
                                return List.of();
                            }
                            ReferendumView ref = refOpt.get();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .filter(v -> !ref.isMinionAbstaining(v.id()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomAbstain")
                                    .noSuchElement("Subject is missing for Guiding Wisdom abstain")
                                    .build());
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    actor.set(Attributes.LOCKED, true);
                    game.view().currentReferendum().ifPresent(ref -> ref.cancelMinionVotesAndAbstain(targetId, "Saulot's Guiding Wisdom"));
                });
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
        return GameActionDefinitionBuilder.create(SAULOTS_GUIDING_WISDOM_END_COMBAT)
                .name("End Combat (Saulot's Guiding Wisdom)")
                .use()
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isContested()) {
                        return false;
                    }
                    Optional<CombatView> combatOpt = game.view().currentCombat();
                    if (combatOpt.isEmpty()) {
                        return false;
                    }
                    CombatView combat = combatOpt.get();
                    if (combat.step() != CombatStep.BEFORE_RANGE) {
                        return false;
                    }
                    UUID selfId = subject.id();
                    if (selfId.equals(combat.actingMinionId()) || selfId.equals(combat.defendingMinionId())) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    return controllerId != null
                            && (controllerId.equals(combat.actingPlayerId())
                                    || controllerId.equals(combat.defendingPlayerId()));
                })
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomEndCombat")
                                    .noSuchElement("Provider is missing for Guiding Wisdom end combat")
                                    .build());
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomEndCombat")
                                    .noSuchElement("Subject is missing for Guiding Wisdom end combat")
                                    .build());
                    provider.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    actor.set(Attributes.LOCKED, true);
                    game.view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
                });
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
        return GameActionDefinitionBuilder.create(SAULOTS_HEALING_TOUCH_HEAL)
                .name("Heal Minion (Saulot's Healing Touch)")
                .action(ActionDefinition.builder(SAULOTS_HEALING_TOUCH_HEAL)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            if (isVampire().test(game, target)) {
                                gainBloodCapped(target, 1);
                            } else {
                                int startingLife = target.optionalCard()
                                        .map(c -> c.get(Card.LIFE))
                                        .map(Conversions::toInteger)
                                        .orElse(0);
                                int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                                if (startingLife > 0 && currentLife < startingLife) {
                                    target.set(Attributes.LIFE, currentLife + 1);
                                }
                            }
                        }))
                        .build())
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                && isMinion().test(game, v)
                                && isReady().test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID selfId = actionView.subjectId().orElse(null);
                            return game.views()
                                    .filter(v -> !v.id().equals(selfId))
                                    .filter(v -> isMinion().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build());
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
        return GameActionDefinitionBuilder.create(CURMUDGEON_CHOOSE_TARGET)
                .name("Choose Curmudgeon Target")
                .use()
                .assignable(isVampire())
                .usable(allOf(isVampire(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE)))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalId(Attributes.CURMUDGEON_TARGET).isPresent()) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !isControlledBy(provider, controllerId)) {
                        return false;
                    }
                    PlayerView controller = game.view().player(controllerId);
                    UUID preyId = controller.optionalId(Attributes.PREY).orElse(null);
                    if (preyId == null || !preyId.equals(game.view().activePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isMinion().test(game, v)
                            && v.isInPlay());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            PlayerView controller = game.view().player(actionView.controllerId());
                            UUID preyId = controller.optionalId(Attributes.PREY).orElse(null);
                            if (preyId == null) {
                                return List.of();
                            }
                            return game.views()
                                    .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isMinion().test(game, v))
                                    .filter(View::isInPlay)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "curmudgeonChooseTarget")
                                    .noSuchElement("Provider is missing for Curmudgeon target choice")
                                    .build());
                    UUID targetMinionId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    card.set(Attributes.CURMUDGEON_TARGET, targetMinionId);
                });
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
        return GameActionDefinitionBuilder.create(DABBLER_CHOICE_ACTION)
                .name("Dabbler")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.DABBLER_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(DABBLER_OPTION_GAIN_BLOOD, DABBLER_OPTION_GAIN_BLOOD),
                                new ArgumentPromptSpec.OptionItem(DABBLER_OPTION_BURN_TO_UNLOCK,
                                        DABBLER_OPTION_BURN_TO_UNLOCK)))
                        .build())
                .evaluate((game, actionView) -> {
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "dabblerChoice")
                                    .noSuchElement("Subject is missing for Dabbler choice")
                                    .build());
                    String choice = actionView.optionalString(Attributes.DABBLER_CHOICE)
                            .orElse(DABBLER_OPTION_GAIN_BLOOD);
                    if (DABBLER_OPTION_BURN_TO_UNLOCK.equals(choice)
                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && actor.optionalBoolean(Attributes.LOCKED, false)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        payBlood(actor, 1);
                        actor.set(Attributes.LOCKED, false);
                    } else {
                        gainBloodCapped(actor, 1);
                    }
                })
                .build();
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
        if (action == null || sourceCard == null) {
            return;
        }
        Optional<Card> cardOpt = sourceCard.optionalCard();
        if (cardOpt.isEmpty()) {
            return;
        }
        Card card = cardOpt.get();
        Set<String> disciplines = new LinkedHashSet<>();
        String existing = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (!existing.isBlank()) {
            for (String token : existing.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty()) {
                    disciplines.add(trimmed);
                }
            }
        }
        boolean added = false;
        for (String discipline : Disciplines.ALL) {
            if (card.get(discipline) != null && disciplines.add(discipline)) {
                added = true;
            }
        }
        if (added) {
            action.set(Attributes.ACTION_DISCIPLINES_USED, String.join(",", disciplines));
        }
    }

    private static Optional<View> findUnusedAttachedArchetype(View minion, String cardId) {
        if (minion == null || cardId == null || !minion.isInPlay()) {
            return Optional.empty();
        }
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false))
                .findFirst();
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
        if (game == null || action == null) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        if (!actor.isInPlay() || actor.isContested()) {
            return;
        }
        actor.set(Attributes.SUCCEEDED_ACTION_THIS_TURN, true);

        boolean reactionCardPlayed = effects != null && effects.stream()
                .anyMatch(e -> e.definition().effectKind() == GameActionType.REACTION
                        && e.optionalId(Attributes.SOURCE_CARD).isPresent());
        if (!reactionCardPlayed) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_PERFECTIONIST).ifPresent(arch -> {
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                gainBloodCapped(actor, 1);
            });
        }

        if (action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) >= 1) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_CAVALIER).ifPresent(arch -> {
                if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && actor.optionalBoolean(Attributes.LOCKED, false)
                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    payBlood(actor, 1);
                    actor.set(Attributes.LOCKED, false);
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                }
            });
        }

        if (action.actionKind() == ActionKind.BLEED) {
            UUID actingPlayerId = action.actingPlayerId();
            UUID preyId = game.view().player(actingPlayerId).optionalId(Attributes.PREY).orElse(null);
            if (preyId != null && preyId.equals(action.targetPlayerId().orElse(null))) {
                findUnusedAttachedArchetype(actor, ARCHETYPE_CAPITALIST).ifPresent(arch -> {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    gainBloodCapped(actor, 1);
                });
                if ("201754".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                        && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                    gainBloodCapped(actor, 1);
                }
            }
            if ("201751".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer().orElse(null);
                if (actingPlayer != null && !actingPlayer.isOusted()) {
                    actingPlayer.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                            actingPlayer.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0) + 1);
                    if (actingPlayer.hand().size() < actingPlayer.effectiveHandSize()) {
                        game.queue().push(Events.drawToHandsize(actingPlayer.id()));
                    }
                }
            }
            if (!actor.isContested()
                    && "201801".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer().orElse(null);
                if (actingPlayer != null && !actingPlayer.isOusted()) {
                    actingPlayer.set(Attributes.BONUS_TRANSFERS_THIS_TURN,
                            actingPlayer.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0) + 1);
                }
            }
        }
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
        if (game == null || action == null) {
            return;
        }
        UUID actingMinionId = action.actingMinionId();
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ARCHETYPE_CURMUDGEON.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> actingMinionId.equals(v.optionalId(Attributes.CURMUDGEON_TARGET).orElse(null)))
                .toList()
                .forEach(arch -> arch.optionalId(Attributes.ATTACHED_TO)
                        .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                        .filter(host -> host.isInPlay() && !host.isContested())
                        .ifPresent(host -> {
                            arch.set(Attributes.LOCKED, true);
                            gainBloodCapped(host, 1);
                        }));

        if (blocker == null || !blocker.isInPlay() || blocker.isContested()) {
            return;
        }
        action.actingMinion()
                .filter(actor -> !actor.isContested())
                .filter(actor -> "201735".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(ignored -> payPool(game, game.view().player(blocker.controllerId()), 1));
        boolean politicalOrTitled = action.actionKind() == ActionKind.POLITICAL
                || action.actingMinion().map(m -> isTitled().test(game, m)).orElse(false);
        if (!politicalOrTitled) {
            return;
        }
        findUnusedAttachedArchetype(blocker, ARCHETYPE_REBEL).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(blocker, 1);
        });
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
        if (game == null) {
            return;
        }
        View acting = actingMinionId != null
                ? game.views().filter(v -> actingMinionId.equals(v.id())).findFirst().orElse(null)
                : null;
        View defending = defendingMinionId != null
                ? game.views().filter(v -> defendingMinionId.equals(v.id())).findFirst().orElse(null)
                : null;

        if (action != null
                && action.actionKind() == ActionKind.ENTER_COMBAT
                && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                && acting != null
                && acting.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !acting.isContested()) {
            findUnusedAttachedArchetype(acting, ARCHETYPE_BRAVO).ifPresent(arch -> {
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                gainBloodCapped(acting, 1);
            });
        }

        applyMonsterAfterCombat(acting, defending);
        applyMonsterAfterCombat(defending, acting);
        applySociopathAfterCombat(acting, defending);
        applySociopathAfterCombat(defending, acting);
    }

    private static void applyMonsterAfterCombat(View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isContested()
                || !self.optionalBoolean(Attributes.LOCKED, false)
                || self.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return;
        }
        boolean opponentNotReady = opponent == null
                || opponent.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY;
        if (!opponentNotReady) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_MONSTER).ifPresent(arch -> {
            payBlood(self, 1);
            self.set(Attributes.LOCKED, false);
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
        });
    }

    private static void applySociopathAfterCombat(View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isContested()) {
            return;
        }
        Region opponentRegion = opponent == null
                ? Region.ASH_HEAP
                : opponent.optionalEnum(Attributes.REGION, Region.class, null);
        boolean opponentTorporOrBurned = opponentRegion == Region.TORPOR || opponentRegion == Region.ASH_HEAP;
        if (!opponentTorporOrBurned) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_SOCIOPATH).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(self, 1);
        });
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
        if (game == null || self == null || !self.isInPlay() || self.isContested()) {
            return;
        }
        if (opponentStrikeKind != StrikeKind.DODGE && opponentStrikeKind != StrikeKind.COMBAT_ENDS) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_CREEP_SHOW).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(self, 1);
        });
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
        if (game == null || referendum == null || outcome == null) {
            return;
        }
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinion()
                    .filter(caller -> caller.isInPlay() && !caller.isContested())
                    .ifPresent(caller -> findUnusedAttachedArchetype(caller, ARCHETYPE_GURU).ifPresent(arch -> {
                        arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                        gainBloodCapped(caller, 1);
                    }));
        } else if (outcome == ReferendumOutcome.FAILED) {
            for (UUID minionId : referendum.minionsWhoVotedAgainst()) {
                game.views()
                        .filter(v -> minionId.equals(v.id()))
                        .findFirst()
                        .filter(minion -> minion.isInPlay() && !minion.isContested())
                        .ifPresent(minion -> findUnusedAttachedArchetype(minion, ARCHETYPE_TRADITIONALIST)
                                .ifPresent(arch -> {
                                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                                    gainBloodCapped(minion, 1);
                                }));
            }
        }
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201570".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> caller.set(Attributes.LOCKED, false));
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201698".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(ignored -> referendum.callingPlayer()
                            .filter(p -> !p.isOusted())
                            .ifPresent(p -> {
                                p.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                                        p.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) + 2);
                                if (p.hand().size() < p.effectiveHandSize()) {
                                    game.queue().push(Events.drawToHandsize(p.id()));
                                }
                            }));
        }
        if (outcome == ReferendumOutcome.FAILED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201799".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> {
                        caller.set(Attributes.LOCKED, true);
                        caller.set(Attributes.STUN_COUNTERS,
                                caller.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                    });
        }
        referendum.callingMinion()
                .filter(caller -> !caller.isContested())
                .filter(caller -> "201702".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(ignored -> {
                    for (UUID pid : referendum.playersWhoVotedAgainst()) {
                        payPool(game, game.view().player(pid), 1);
                    }
                });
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
        if (game == null || activePlayer == null) {
            return;
        }
        UUID playerId = activePlayer.id();
        List<View> attempted = game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false))
                .toList();
        if (attempted.size() != 1) {
            return;
        }
        View loneMinion = attempted.getFirst();
        if (loneMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || loneMinion.isContested()
                || !loneMinion.optionalBoolean(Attributes.SUCCEEDED_ACTION_THIS_TURN, false)) {
            return;
        }
        findUnusedAttachedArchetype(loneMinion, ARCHETYPE_LONER).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(loneMinion, 1);
        });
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
        if (game == null || action == null) {
            return;
        }
        applyVenceslavaPostAction(game, action);
        String raw = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (raw.isBlank()) {
            return;
        }
        long distinctCount = java.util.Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .count();
        if (distinctCount < 3) {
            return;
        }
        action.actingMinion()
                .filter(actor -> actor.isInPlay() && !actor.isContested())
                .ifPresent(actor -> findUnusedAttachedArchetype(actor, ARCHETYPE_DABBLER).ifPresent(arch -> {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && actor.optionalBoolean(Attributes.LOCKED, false)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        UUID promptId = UUID.randomUUID();
                        Entity.Builder promptBuilder = Entity.builder()
                                .id(promptId)
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, action.actingPlayerId())
                                .attribute(Attributes.CONTROLLER, action.actingPlayerId())
                                .attribute(Attributes.GAME_ACTION_ID, DABBLER_CHOICE_ACTION)
                                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                                .attribute(Attributes.SUBJECT, actor.id());
                        game.view().optionalId(Attributes.GAME_ACTION)
                                .ifPresent(parentId -> promptBuilder.attribute(Attributes.PARENT, parentId));
                        game.registerEntity(promptBuilder.build());
                        game.view().set(Attributes.GAME_ACTION, promptId);
                        game.getView(promptId, GameActionView.class).initGameAction();
                    } else {
                        gainBloodCapped(actor, 1);
                    }
                }));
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
        if (game == null || victim == null || game.views().noneMatch(GameView.class::isInstance)) {
            return;
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId == null || activePlayerId.equals(victim.id())) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ARCHETYPE_CONNIVER.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(arch -> {
                    UUID controllerId = arch.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || activePlayerId.equals(controllerId)) {
                        return;
                    }
                    PlayerView controller = game.view().player(controllerId);
                    if (!victim.id().equals(controller.optionalId(Attributes.PREY).orElse(null))) {
                        return;
                    }
                    arch.optionalId(Attributes.ATTACHED_TO)
                            .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                            .filter(host -> host.isInPlay() && !host.isContested())
                            .ifPresent(host -> {
                                arch.set(Attributes.LOCKED, true);
                                gainBloodCapped(host, 1);
                            });
                });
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
        return GameActionDefinitionBuilder.create()
                .masterOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        inWindow(GameWindow.CANCEL_WINDOW),
                        currentActionType(GameActionType.MASTER),
                        currentActionByOtherPlayer()))
                .evaluate((game, actionView) -> {
                    actionView.cancelParent();
                    actionView.subject().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    });
                });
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
        if (host == null || cardId == null || !host.isInPlay()) {
            return 0;
        }
        return (int) host.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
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
        if (game == null || playerId == null || cardId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Life in the City}
     * (Trifle Master adding 1 blood to any ready vampire).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lifeInTheCityMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        CardRequirements.existsViewMatching(allOf(isVampire(), isReady()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        gainBloodCapped(target, 1);
                    }
                    discardPlayedMasterCard(game, actionView);
                });
    }

    /**
     * Creates the provided game action definition for {@code Failsafe}
     * (if controller has fewer than 3 pool, use a master phase action to burn this
     * card and gain 4 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder failsafeBurnForPool() {
        return GameActionDefinitionBuilder.create(FAILSAFE_BURN_FOR_POOL)
                .name("Failsafe: Burn for 4 Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && player.masterActions() >= 1
                        && player.pool() < 3)
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.MASTER_ACTIONS, Math.max(0, player.masterActions() - 1));
                    player.set(Attributes.POOL, player.pool() + 4);
                    actionView.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        player.reconcile();
                    });
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Galaric's Legacy}
     * (Trifle Master placed on a ready non-titled, non-Anarch vampire you control
     * to make them Anarch).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder galaricsLegacyMaster() {
        BiPredicate<Game, View> validTarget = allOf(
                isVampire(),
                isReady(),
                not(isTitled()),
                not(hasSect(Sect.ANARCH)));
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> validTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    putPlayedMasterInPlay(game, actionView, target);
                });
    }

    /**
     * Creates the provided game action definition for {@code The Coven}
     * (lock to add 2 blood to a ready vampire you control).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theCovenAddBlood() {
        return GameActionDefinitionBuilder.create(THE_COVEN_ADD_BLOOD)
                .name("The Coven: Add 2 Blood")
                .use()
                .assignable(isPlayer())
                .usable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && controlsMinionMatching(allOf(isVampire(), isReady())).test(game, player))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v) && isReady().test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(coven -> coven.set(Attributes.LOCKED, true));
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 2);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Vessel}
     * (1 pool Trifle Master placed on a vampire, optionally burning a
     * {@code Blood Doll}).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vesselMaster() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        canPayPool(1),
                        CardRequirements.existsViewMatching(
                                allOf(isVampire(), CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR))))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.IN_PLAY)
                        .selections(0, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    putPlayedMasterInPlay(game, actionView, target);
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .filter(v -> CARD_BLOOD_DOLL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .ifPresent(doll -> {
                                doll.moveTo(Region.ASH_HEAP);
                                if (doll.optionalId(Attributes.CONTROLLER).isPresent()) {
                                    doll.controller().reconcile();
                                }
                            });
                });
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
        return GameActionDefinitionBuilder.create(VESSEL_BLOOD_TO_POOL)
                .name("Vessel: Move 1 Blood to Pool")
                .use()
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.VESSEL_USED_THIS_TURN, false)
                        && subject != null
                        && subject.isInPlay()
                        && provider.controllerId().equals(subject.controllerId())
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.VESSEL_USED_THIS_TURN, true);
                    actionView.subject().ifPresent(host -> {
                        payBlood(host, 1);
                        if (host.controller() instanceof PlayerView ctrl) {
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        }
                    });
                }));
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
        return GameActionDefinitionBuilder.create(VESSEL_POOL_TO_BLOOD)
                .name("Vessel: Move 1 Pool to Blood")
                .use()
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.VESSEL_USED_THIS_TURN, false)
                        && subject != null
                        && subject.isInPlay()
                        && provider.controllerId().equals(subject.controllerId())
                        && subject.controller() instanceof PlayerView ctrl
                        && ctrl.pool() >= 1
                        && subject.optionalInteger(Attributes.BLOOD, 0) < subject
                                .optionalInteger(Attributes.CAPACITY, 0))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.VESSEL_USED_THIS_TURN, true);
                    actionView.subject().ifPresent(host -> {
                        if (host.controller() instanceof PlayerView ctrl && ctrl.pool() >= 1) {
                            payPool(game, ctrl, 1);
                            gainBloodCapped(host, 1);
                        }
                    });
                }));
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
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(
                                        v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game,
                                                        v)
                                                && canPayBlood(1).test(game, v)
                                                && player.pool() >= countAttachedCards(v, CARD_VILLEIN))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            UUID controllerId = player.id();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> CardRequirements.anyOf(isReady(), inRegion(Region.TORPOR)).test(game,
                                            v))
                                    .filter(v -> canPayBlood(1).test(game, v))
                                    .filter(v -> player.pool() >= countAttachedCards(v, CARD_VILLEIN))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(2, blood);
                        })
                        .max(actionView -> {
                            int blood = actionView.optionalId(Attributes.TARGET_MINION)
                                    .map(id -> actionView.game().getView(id))
                                    .map(v -> v.optionalInteger(Attributes.BLOOD, 0))
                                    .orElse(0);
                            return Math.min(5, blood);
                        })
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int surcharge = countAttachedCards(target, CARD_VILLEIN);
                    if (surcharge > 0) {
                        payPool(game, player, surcharge);
                    }
                    int requested = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    int moved = Math.min(Math.min(5, Math.max(0, requested)),
                            target.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        payBlood(target, moved);
                        player.set(Attributes.POOL, player.pool() + moved);
                    }
                    putPlayedMasterInPlay(game, actionView, target);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Wash}
     * (out-of-turn Trifle cancelling a predator or prey's Master card and refunding
     * their master phase action immediately or at their next master phase).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wash() {
        return GameActionDefinitionBuilder.create()
                .masterOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        inWindow(GameWindow.CANCEL_WINDOW),
                        currentActionType(GameActionType.MASTER),
                        (game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView self)) {
                                return false;
                            }
                            UUID parentControllerId = game.view().currentGameAction()
                                    .map(GameActionView::controllerId)
                                    .orElse(null);
                            if (parentControllerId == null) {
                                return false;
                            }
                            UUID predId = self.optionalId(Attributes.PREDATOR).orElse(null);
                            UUID preyId = self.optionalId(Attributes.PREY).orElse(null);
                            return parentControllerId.equals(predId) || parentControllerId.equals(preyId);
                        }))
                .evaluate((game, actionView) -> {
                    Optional<GameActionView> parentOpt = actionView.parent() != null
                            ? Optional.of(actionView.parent())
                            : game.view().currentGameAction().filter(ga -> !ga.id().equals(actionView.id()));
                    actionView.cancelParent();
                    parentOpt.ifPresent(parent -> {
                        if (parent.controller() instanceof PlayerView targetPlayer) {
                            boolean inTheirMasterPhase = game.view().phase() == Phase.MASTER
                                    && targetPlayer.id().equals(game.view().activePlayerId());
                            if (inTheirMasterPhase) {
                                targetPlayer.set(Attributes.MASTER_ACTIONS, targetPlayer.masterActions() + 1);
                            } else {
                                int existing = targetPlayer.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN,
                                        0);
                                targetPlayer.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, existing + 1);
                            }
                        }
                    });
                    actionView.subject().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    });
                });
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
        return GameActionDefinitionBuilder.create(WIDER_VIEW_CYCLE_CRYPT)
                .name("Wider View: Cycle Crypt (1 Transfer)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.INFLUENCE), isActivePlayer(), hasTransfers(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !player.crypt().isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .regions(Region.UNCONTROLLED)
                        .selections(0, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class,
                                            null) == Region.UNCONTROLLED)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 1));
                    player.drawCryptCards(1);
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                            .ifPresent(card -> card.moveTo(Region.REMOVED));
                    player.reconcile();
                });
    }

    /**
     * Creates the provided game action definition for {@code Wider View}
     * (spend 4 transfers during Influence phase to burn this card and gain 2 pool).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder widerViewBurnForPool() {
        return GameActionDefinitionBuilder.create(WIDER_VIEW_BURN_FOR_POOL)
                .name("Wider View: Burn for 2 Pool (4 Transfers)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.INFLUENCE), isActivePlayer(), hasTransfers(4)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id()))
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 4));
                    player.set(Attributes.POOL, player.pool() + 2);
                    actionView.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        player.reconcile();
                    });
                });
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
        BiPredicate<Game, View> usability = inPhase(Phase.MASTER);
        if (poolCost > 0) {
            usability = usability.and(canPayPool(poolCost));
        }
        if (extraPlayRequirement != null) {
            usability = usability.and(extraPlayRequirement);
        }
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(usability)
                .evaluate((game, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    putPlayedMasterInPlay(game, actionView, player);
                });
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
        Objects.requireNonNull(clan, "Clan is null");
        return huntingGroundPlay(
                poolCost,
                CardRequirements.controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(clan))));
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
        return huntingGroundGainBlood(null);
    }

    private static boolean isControlledBy(View view, UUID playerId) {
        return view != null
                && playerId != null
                && view.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false);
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
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !eligibleHuntingGroundTargets(game, player, targetVampireRequirement).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                targetVampireRequirement))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                });
    }

    /**
     * Creates the unlock-phase action for Jungle Hunting Ground ({@code 101030})
     * that locks the
     * location to store 1 blood counter when it currently has fewer than 3 blood.
     *
     * @return configured add-blood action builder
     */
    public static GameActionDefinitionBuilder jungleHuntingGroundAddBlood() {
        return GameActionDefinitionBuilder.create()
                .name("Jungle Hunting Ground: Add Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) < 3)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int current = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || current >= 3) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, current + 1);
                }));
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
        BiPredicate<Game, View> laibonFilter = hasSect(Sect.LAIBON);
        return GameActionDefinitionBuilder.create()
                .name("Jungle Hunting Ground: Move Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && !eligibleHuntingGroundTargets(game, player, laibonFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                laibonFilter))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    int stored = provider.optionalInteger(Attributes.BLOOD, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || stored <= 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, 0);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, stored);
                });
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
        BiPredicate<Game, View> anarchFilter = hasSect(Sect.ANARCH);
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject instanceof PlayerView player
                        && isControlledBy(provider, player.id())
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED,
                                0) < countOtherPlayersNonDerivativeHuntingGrounds(game, player.id())
                        && !eligibleHuntingGroundTargets(game, player, anarchFilter).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                anarchFilter))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    int used = provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0);
                    int limit = countOtherPlayersNonDerivativeHuntingGrounds(game, actionView.controllerId());
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, actionView.controllerId())
                            || used >= limit) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, used + 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                });
    }

    private static List<UUID> eligibleHuntingGroundTargets(
            Game game,
            PlayerView player,
            BiPredicate<Game, View> extraFilter) {
        if (game == null || player == null) {
            return List.of();
        }
        UUID playerId = player.id();
        return game.views()
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false))
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v) && isReady().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                .filter(v -> extraFilter == null || extraFilter.test(game, v))
                .map(View::id)
                .toList();
    }

    private static int countOtherPlayersNonDerivativeHuntingGrounds(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(id -> !playerId.equals(id)).orElse(false))
                .filter(v -> v.optionalCard()
                        .map(card -> card.isHuntingGround() && !"101404".equals(card.id()))
                        .orElse(false))
                .count();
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

    private static void applyVenceslavaPostAction(Game game, ActionView action) {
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
            if (subject != null && Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
                String cardType = provider.optionalCard().map(c -> c.get(Card.TYPE)).orElse(null);
                if ("Equipment".equals(cardType) || "Retainer".equals(cardType)) {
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
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        card.optionalId(Attributes.CONTROLLER)
                .flatMap(id -> Optional.ofNullable(resolvePlayerView(game, id)))
                .filter(p -> !action.actingPlayerId().equals(p.id()))
                .ifPresent(PlayerView::reconcile);
    }

    private static int parseCardStat(Card card, String attr, int fallback) {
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

    private static PlayerView resolvePlayerView(Game game, UUID playerId) {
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
                rescue(),
                rescueSelf(),
                rescuePaySplit(),
                selfRescueBlockedDiablerie(),
                diablerie(),
                diablerieSearchDiscipline(),
                payTitleContest(),
                yieldTitleContest(),
                payPermanentContest(),
                yieldPermanentContest(),
                edgeUnlockPool(),
                endPhase(),
                passCancelPriority(),
                castVotes(),
                castBallot(),
                gameOfMalkavChoose(),
                dabblerChoice(),
                golcondaCancelPrompt(),
                fragmentDiscardDown(),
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
                gnaeusUnlockDamageDecision(),
                eyesOfTheWildIntercept(),
                truthInDarknessUnlock(),
                enchantingGazeFailBlock(),
                revelationOfTheSerpentUnlock(),
                pocketOutOfTimeQueueCombat(),
                showOfForceStrengthInf(),
                showOfForceStrengthSup(),
                anarchFreePressHunt(),
                rutorsHandDecision()));
        definitions.addAll(cards.gameActionDefinitions());
        return new GameActionDefinitionsRepository(definitions);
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
        defs.add(pocketOutOfTimeQueueCombatEffect());
        defs.add(showOfForceStrengthInfEffect());
        defs.add(showOfForceStrengthSupEffect());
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
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Allocations must not be blank");
        }
        Map<UUID, Integer> result = new LinkedHashMap<>();
        String[] entries = raw.split("[,;]");
        for (String entry : entries) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Empty allocation entry in: " + raw);
            }
            int sep = trimmed.indexOf('=');
            if (sep < 0) {
                sep = trimmed.indexOf(':');
            }
            if (sep <= 0 || sep == trimmed.length() - 1) {
                throw new IllegalArgumentException("Malformed allocation entry: " + trimmed);
            }
            UUID targetId = UUID.fromString(trimmed.substring(0, sep).trim());
            int amount = Integer.parseInt(trimmed.substring(sep + 1).trim());
            if (amount <= 0) {
                throw new IllegalArgumentException("Allocation amount must be positive for " + targetId);
            }
            if (result.put(targetId, amount) != null) {
                throw new IllegalArgumentException("Duplicate allocation target: " + targetId);
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Allocations must specify at least one target");
        }
        return Collections.unmodifiableMap(result);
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
        return playerPoolAllocationValidator(minTargets, game -> expectedTotal);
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
        Objects.requireNonNull(totalSupplier, "Total supplier is null");
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Game game = actionView.game();
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            if (allocations.size() < minTargets) {
                return false;
            }
            int expectedTotal = totalSupplier.applyAsInt(game);
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                PlayerView player = resolvePlayerView(game, entry.getKey());
                if (player == null || player.isOusted()) {
                    return false;
                }
                sum += entry.getValue();
            }
            return sum == expectedTotal;
        };
    }

    /**
     * Returns an argument validator requiring the selected target player to be
     * another active
     * Methuselah who strictly has more pool than the acting player.
     *
     * @return a target-player validator for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> playerWithMorePoolTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetPlayerId;
            try {
                targetPlayerId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Game game = actionView.game();
            PlayerView actorPlayer = resolvePlayerView(game, actionView.controllerId());
            PlayerView target = resolvePlayerView(game, targetPlayerId);
            return actorPlayer != null
                    && !actorPlayer.isOusted()
                    && target != null
                    && !target.isOusted()
                    && !target.id().equals(actorPlayer.id())
                    && target.pool() > actorPlayer.pool();
        };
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
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Optional<UUID> targetIdOpt = actionView.optionalId(Attributes.TARGET_PLAYER);
            if (targetIdOpt.isEmpty()) {
                return false;
            }
            UUID excludedTargetId = targetIdOpt.get();
            Game game = actionView.game();
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                if (entry.getKey().equals(excludedTargetId)) {
                    return false;
                }
                PlayerView recipient = resolvePlayerView(game, entry.getKey());
                if (recipient == null || recipient.isOusted()) {
                    return false;
                }
                sum += entry.getValue();
            }
            return sum == 3;
        };
    }

    /**
     * Returns an argument validator requiring the selected target minion to be a
     * ready vampire who
     * has cast votes or ballots in the current referendum.
     *
     * @return a target-minion validator for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> referendumVotedVampireTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetMinionId;
            try {
                targetMinionId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Game game = actionView.game();
            Optional<ReferendumView> referendum = game.view().currentReferendum();
            if (referendum.isEmpty() || !referendum.get().hasMinionCastVotesOrBallots(targetMinionId)) {
                return false;
            }
            return game.views()
                    .filter(v -> targetMinionId.equals(v.id()))
                    .anyMatch(v -> isVampire().test(game, v) && isReady().test(game, v));
        };
    }

    /**
     * Returns an argument validator for {@code Awe} requiring a non-negative
     * integer {@code X}
     * within the acting vampire's available blood counters.
     *
     * @return an amount validator for {@link Attributes#AMOUNT}
     */
    public static BiPredicate<GameActionView, String> aweBloodAmountValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() < 0) {
                return false;
            }
            Game game = actionView.game();
            Optional<View> actorOpt = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject);
            return actorOpt
                    .map(actor -> amount.get() <= actor.optionalInteger(Attributes.BLOOD, 0))
                    .orElse(false);
        };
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
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            Optional<Integer> amount = Conversions.optionalInteger(valueStr);
            if (amount.isEmpty() || amount.get() < 0) {
                return false;
            }
            ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
            if (referendum == null || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                return false;
            }
            int maxToPool = Math.min(2, referendum.passedBy());
            return amount.get() <= maxToPool;
        };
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
        return (actionView, raw) -> {
            if (actionView == null || raw == null || raw.isBlank()) {
                return false;
            }
            Game game = actionView.game();
            ReferendumView referendum = game.view().currentReferendum().orElse(null);
            if (referendum == null
                    || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                    || referendum.passedBy() <= 0) {
                return false;
            }
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(raw);
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actorPlayerId = actionView.controllerId();
            View actingMinion = actionView.optionalId(Attributes.ACTING_MINION)
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .or(actionView::subject)
                    .orElse(null);
            if (actingMinion == null
                    || !Optional.of(actorPlayerId).equals(actingMinion.optionalId(Attributes.CONTROLLER))) {
                return false;
            }
            int maxPoolGain = isTitled().test(game, actingMinion) ? 2 : 1;

            java.util.Set<UUID> readyLasombraIds = game.views()
                    .filter(v -> isVampire().test(game, v)
                            && isReady().test(game, v)
                            && hasClan("Lasombra").test(game, v)
                            && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                    .map(View::id)
                    .collect(java.util.stream.Collectors.toSet());

            int maxTotalCapacity = readyLasombraIds.size() + maxPoolGain;
            int expectedTotal = Math.min(referendum.passedBy(), maxTotalCapacity);
            int sum = 0;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                UUID targetId = entry.getKey();
                int amount = entry.getValue();
                if (targetId.equals(actorPlayerId)) {
                    if (amount > maxPoolGain) {
                        return false;
                    }
                } else if (readyLasombraIds.contains(targetId)) {
                    if (amount > 1) {
                        return false;
                    }
                } else {
                    return false;
                }
                sum += amount;
            }
            return sum == expectedTotal;
        };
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
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    UUID controllerId = actionView.controllerId();
                    return activePlayers(game).stream()
                            .filter(p -> !p.id().equals(controllerId))
                            .map(PlayerView::id)
                            .toList();
                })
                .build();
    }

    /**
     * Creates a typed {@link EntityChoiceArgument} selecting a vampire currently in
     * {@link Region#TORPOR}.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link EntityChoiceArgument}
     */
    public static GameActionArgument torporVampireArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.MINION)
                .regions(Region.TORPOR)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> isVampire().test(game, v) && inRegion(Region.TORPOR).test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build();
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
        return playerPoolAllocationArgument(argumentName, minTargets, game -> expectedTotal);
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
        Objects.requireNonNull(totalSupplier, "Total supplier is null");
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> activePlayers(actionView.game()).stream()
                        .map(PlayerView::id)
                        .toList())
                .exactTotal(actionView -> totalSupplier.applyAsInt(actionView.game()))
                .minTargets(minTargets)
                .minPerTarget(1)
                .unit("pool")
                .build();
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
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    PlayerView actorPlayer = resolvePlayerView(game, actionView.controllerId());
                    if (actorPlayer == null || actorPlayer.isOusted()) {
                        return List.of();
                    }
                    return activePlayers(game).stream()
                            .filter(p -> !p.id().equals(actorPlayer.id())
                                    && p.pool() > actorPlayer.pool())
                            .map(PlayerView::id)
                            .toList();
                })
                .build();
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
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Optional<UUID> excluded = actionView.optionalId(Attributes.TARGET_PLAYER);
                    if (excluded.isEmpty()) {
                        return List.of();
                    }
                    return activePlayers(actionView.game()).stream()
                            .filter(p -> !p.id().equals(excluded.get()))
                            .map(PlayerView::id)
                            .toList();
                })
                .exactTotal(actionView -> actionView.optionalId(Attributes.TARGET_PLAYER).isPresent() ? 3 : -1)
                .minTargets(1)
                .minPerTarget(1)
                .unit("pool")
                .build();
    }

    private static List<PlayerView> activePlayers(Game game) {
        List<PlayerView> cached = game.view().players();
        if (cached != null) {
            return cached.stream().filter(p -> !p.isOusted()).toList();
        }
        return game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .toList();
    }

    /**
     * Creates a typed {@link NumberRangeArgument} choosing {@code 0..blood} for
     * Awe.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument aweBloodAmountArgument(String argumentName) {
        return NumberRangeArgument.builder(argumentName)
                .min(0)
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
     * Creates a typed {@link NumberRangeArgument} choosing
     * {@code 0..min(2, passedBy)} pool for
     * superior Voter Captivation.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link NumberRangeArgument}
     */
    public static GameActionArgument voterCaptivationPoolAmountArgument(String argumentName) {
        return NumberRangeArgument.builder(argumentName)
                .min(0)
                .max(actionView -> {
                    ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
                    if (referendum == null || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
                        return -1;
                    }
                    return Math.min(2, referendum.passedBy());
                })
                .unit("pool")
                .build();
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
        return AllocationArgument.builder(argumentName)
                .targetEntityTypes(EntityType.PLAYER, EntityType.MINION)
                .candidates(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    return caps != null ? List.copyOf(caps.keySet()) : List.of();
                })
                .perTargetMax(StandardGameActions::computeAmiciNoctisCaps)
                .exactTotal(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    if (caps == null) {
                        return -1;
                    }
                    ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
                    if (referendum == null || referendum.passedBy() <= 0) {
                        return -1;
                    }
                    int capacity = caps.values().stream().mapToInt(Integer::intValue).sum();
                    return Math.min(referendum.passedBy(), capacity);
                })
                .minTargets(1)
                .minPerTarget(1)
                .unit("pool/blood")
                .build();
    }

    private static Map<UUID, Integer> computeAmiciNoctisCaps(GameActionView actionView) {
        Game game = actionView.game();
        ReferendumView referendum = game.view().currentReferendum().orElse(null);
        if (referendum == null
                || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                || referendum.passedBy() <= 0) {
            return null;
        }
        UUID actorPlayerId = actionView.controllerId();
        View actingMinion = actionView.optionalId(Attributes.ACTING_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .or(actionView::subject)
                .orElse(null);
        if (actingMinion == null
                || !Optional.of(actorPlayerId).equals(actingMinion.optionalId(Attributes.CONTROLLER))) {
            return null;
        }
        int maxPoolGain = isTitled().test(game, actingMinion) ? 2 : 1;
        Map<UUID, Integer> caps = new LinkedHashMap<>();
        caps.put(actorPlayerId, maxPoolGain);
        game.views()
                .filter(v -> isVampire().test(game, v)
                        && isReady().test(game, v)
                        && hasClan("Lasombra").test(game, v)
                        && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                .map(View::id)
                .forEach(id -> caps.put(id, 1));
        return caps;
    }

    /**
     * Creates a reusable {@link OptionChoiceArgument} prompting the player to
     * select a VTES clan.
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link OptionChoiceArgument}
     */
    public static GameActionArgument clanArgument(String argumentName) {
        return OptionChoiceArgument.clan(argumentName);
    }

    /**
     * Resolves a passing political referendum that burns allocated pool from chosen
     * Methuselahs.
     *
     * @param game       the game state, must not be null
     * @param referendum the resolving referendum, must not be null
     */
    public static void resolvePoolBurnAllocations(Game game, ReferendumView referendum) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        String raw = referendum.allocationsRaw()
                .orElseThrow(() -> new IllegalStateException("Referendum missing ALLOCATIONS attribute"));
        Map<UUID, Integer> allocations = parseAllocations(raw);
        List<String> losses = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            PlayerView player = resolvePlayerView(game, entry.getKey());
            if (player != null && !player.isOusted()) {
                payPool(game, player, entry.getValue());
                if (entry.getValue() > 0) {
                    losses.add(player.optionalString(Attributes.PLAYER_NAME).orElse("Player")
                            + " lost " + entry.getValue() + " pool");
                }
            }
        }
        if (!losses.isEmpty()) {
            game.view().appendCurrentActionLogDetail(String.join(", ", losses));
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        View targetMinion = referendum.targetMinion().orElse(null);
        if (targetMinion == null
                || targetMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !isVampire().test(game, targetMinion)) {
            return;
        }
        moveVampireToUncontrolled(game, targetMinion);
    }

    /**
     * Moves an in-play vampire to its owner's {@link Region#UNCONTROLLED} region, keeping blood
     * counters and attached cards while clearing locked state and restoring controller to owner.
     *
     * @param game         the game state, must not be null
     * @param targetMinion the vampire view to move, ignored if null
     */
    public static void moveVampireToUncontrolled(Game game, View targetMinion) {
        Objects.requireNonNull(game, "Game is null");
        if (targetMinion == null || !isVampire().test(game, targetMinion)) {
            return;
        }
        UUID ownerId = targetMinion.ownerId();
        UUID previousControllerId = targetMinion.optionalId(Attributes.CONTROLLER).orElse(ownerId);
        PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
        PlayerView previousController = resolvePlayerView(game, previousControllerId);

        targetMinion.set(Attributes.LOCKED, false);
        targetMinion.set(Attributes.CONTROLLER, ownerId);
        if (targetMinion.type() == EntityType.CARD && ownerPlayer != null) {
            targetMinion.set(Attributes.INDEX, ownerPlayer.uncontrolled().size());
        }
        targetMinion.moveTo(Region.UNCONTROLLED);

        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (previousController != null && !previousController.id().equals(ownerId)) {
            previousController.reconcile();
        }
    }

    /**
     * Returns any minions under temporary control (marked with
     * {@link Attributes#TEMPORARY_CONTROL_RETURN_TO}) to their previous controller at the end of
     * the turn, or removes them from the game if that Methuselah has been ousted.
     *
     * @param game the game state, ignored if null
     */
    public static void returnTemporaryControlMinions(Game game) {
        if (game == null) {
            return;
        }
        List<View> temporaryMinions = game.views()
                .filter(v -> v.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isPresent())
                .toList();
        for (View minion : temporaryMinions) {
            UUID returnToId = minion.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).orElse(null);
            minion.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, (UUID) null);
            PlayerView returnPlayer = returnToId != null ? resolvePlayerView(game, returnToId) : null;
            PlayerView currentCtrl = minion.optionalId(Attributes.CONTROLLER)
                    .map(id -> resolvePlayerView(game, id))
                    .orElse(null);
            if (returnPlayer == null || returnPlayer.isOusted()) {
                minion.moveTo(Region.REMOVED);
            } else {
                minion.set(Attributes.CONTROLLER, returnToId);
                game.checkContest(minion);
                returnPlayer.reconcile();
            }
            if (currentCtrl != null && (returnPlayer == null || !currentCtrl.id().equals(returnPlayer.id()))) {
                currentCtrl.reconcile();
            }
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        List<PlayerView> activePlayers = game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .toList();
        for (PlayerView player : activePlayers) {
            long minionCount = game.views()
                    .filter(v -> isMinion().test(game, v)
                            && Optional.of(player.id()).equals(v.optionalId(Attributes.CONTROLLER)))
                    .filter(v -> {
                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                        return r == Region.READY || r == Region.TORPOR;
                    })
                    .count();
            if (minionCount > 0) {
                payPool(game, player, (int) minionCount);
            }
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Optional<PlayerView> optTarget = referendum.targetPlayer();
        if (optTarget.isEmpty() || optTarget.get().isOusted()) {
            return;
        }
        PlayerView target = optTarget.get();
        int availableBefore = Math.max(0, target.pool());
        if (availableBefore > 0) {
            payPool(game, target, 3);
        }
        int gainedTotal = Math.min(3, availableBefore);
        if (gainedTotal <= 0) {
            return;
        }
        Optional<String> rawAllocations = referendum.allocationsRaw();
        if (rawAllocations.isPresent() && !rawAllocations.get().isBlank()) {
            Map<UUID, Integer> allocations = parseAllocations(rawAllocations.get());
            int remaining = gainedTotal;
            for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
                if (remaining <= 0) {
                    break;
                }
                int share = Math.min(entry.getValue(), remaining);
                PlayerView recipient = resolvePlayerView(game, entry.getKey());
                if (recipient != null && !recipient.isOusted() && share > 0) {
                    recipient.set(Attributes.POOL, recipient.pool() + share);
                    remaining -= share;
                }
            }
        } else {
            referendum.callingPlayer()
                    .filter(caller -> !caller.isOusted())
                    .ifPresent(caller -> caller.set(Attributes.POOL, caller.pool() + gainedTotal));
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        UUID callerId = effect.effectPlayerId().orElse(referendum.callingPlayerId());
        for (UUID voterId : referendum.playersWhoVotedForOnly()) {
            if (!voterId.equals(callerId)) {
                PlayerView voter = resolvePlayerView(game, voterId);
                if (voter != null && !voter.isOusted()) {
                    voter.set(Attributes.POOL, voter.pool() + 1);
                }
            }
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "Action is null");
        Objects.requireNonNull(effect, "Effect is null");
        UUID targetId = effect.mandatoryId(Attributes.TARGET_MINION);
        View target = game.getView(targetId);
        target.set(Attributes.LOCKED, true);
        game.view().currentReferendum().ifPresent(ref -> ref.cancelMinionVotesAndAbstain(target.id(), "Scalpel Tongue"));
        if (burnBlood) {
            payBlood(target, 1);
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
            return;
        }
        int passedBy = referendum.passedBy();
        if (passedBy <= 0) {
            return;
        }
        int toPool = 0;
        if (superior) {
            int maxPool = Math.min(2, passedBy);
            int requested = effect.optionalInteger(Attributes.AMOUNT, maxPool);
            toPool = Math.max(0, Math.min(maxPool, requested));
            if (toPool > 0) {
                int gain = toPool;
                referendum.callingPlayer()
                        .filter(p -> !p.isOusted())
                        .ifPresent(p -> p.set(Attributes.POOL, p.pool() + gain));
            }
        }
        int toBlood = passedBy - toPool;
        if (toBlood > 0) {
            referendum.callingMinion().ifPresent(actor -> gainBloodCapped(actor, toBlood));
        }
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(referendum, "Referendum is null");
        Objects.requireNonNull(effect, "Effect is null");
        if (referendum.outcome().orElse(null) != ReferendumOutcome.PASSED) {
            return;
        }
        String raw = effect.optionalString(Attributes.ALLOCATIONS)
                .orElseThrow(() -> new IllegalStateException("Amici Noctis missing ALLOCATIONS"));
        Map<UUID, Integer> allocations = parseAllocations(raw);
        UUID actorPlayerId = referendum.callingPlayerId();
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            UUID targetId = entry.getKey();
            int amount = entry.getValue();
            if (targetId.equals(actorPlayerId)) {
                PlayerView actorPlayer = resolvePlayerView(game, actorPlayerId);
                if (actorPlayer != null && !actorPlayer.isOusted()) {
                    actorPlayer.set(Attributes.POOL, actorPlayer.pool() + amount);
                }
            } else {
                game.views()
                        .filter(v -> targetId.equals(v.id())
                                && isVampire().test(game, v)
                                && isReady().test(game, v)
                                && Optional.of(actorPlayerId).equals(v.optionalId(Attributes.CONTROLLER)))
                        .findFirst()
                        .ifPresent(vampire -> gainBloodCapped(vampire, amount));
            }
        }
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
                rescueActionDefinition(),
                rescueSelfActionDefinition(),
                diablerieActionDefinition()));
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
        defs.add(eyesOfTheWildInterceptEffect());
        defs.add(truthInDarknessUnlockEffect());
        defs.add(enchantingGazeFailBlockEffect());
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
        if (game == null || action == null) {
            return;
        }
        action.sourceCard().ifPresent(card -> action.actingPlayer().ifPresent(player -> {
            card.set(Attributes.LOCKED, false);
            card.moveTo(Region.IN_PLAY);
            player.attachView(card);
            game.checkContest(card);
            player.reconcile();
        }));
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
        if (game == null || permanent == null || newController == null) {
            return;
        }
        UUID previousControllerId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        if (newController.id().equals(previousControllerId)) {
            return;
        }
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        if (previousController != null) {
            previousController.detachView(permanent);
        }
        permanent.set(Attributes.CONTROLLER, newController.id());
        permanent.moveTo(Region.IN_PLAY);
        newController.attachView(permanent);
        game.checkContest(permanent);
        if (previousController != null) {
            previousController.reconcile();
        }
        newController.reconcile();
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
        Objects.requireNonNull(cardId, "CardId is null");
        return GameActionDefinitionBuilder.create("burn_in_play:" + cardId)
                .name("Burn In-Play Card")
                .action(ActionDefinition.builder()
                        .directed((game, action) -> true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .ifPresent(target -> {
                                    UUID ownerId = target.optionalId(Attributes.OWNER).orElse(null);
                                    UUID ctrlId = target.optionalId(Attributes.CONTROLLER).orElse(null);
                                    target.moveTo(Region.ASH_HEAP);
                                    if (ownerId != null) {
                                        PlayerView owner = resolvePlayerView(game, ownerId);
                                        if (owner != null) {
                                            owner.reconcile();
                                        }
                                    }
                                    if (ctrlId != null && !ctrlId.equals(ownerId)) {
                                        PlayerView ctrl = resolvePlayerView(game, ctrlId);
                                        if (ctrl != null) {
                                            ctrl.reconcile();
                                        }
                                    }
                                })))
                .argumentValidator(Attributes.TARGET_CARD, burnPermanentTargetValidator(cardId))
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && Optional.of(cardId).equals(provider.optionalString(Attributes.CARD_ID)));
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
        Objects.requireNonNull(cardId, "CardId is null");
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && Optional.of(cardId).equals(v.optionalString(Attributes.CARD_ID)));
        };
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
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actingControllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> CardRequirements.isLocationPermanent().test(actionView.game(), v)
                            && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        };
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
        if (game == null || ally == null || newController == null) {
            return;
        }
        UUID previousControllerId = ally.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        ally.set(Attributes.CONTROLLER, newController.id());
        game.checkContest(ally);
        if (previousController != null && !previousController.id().equals(newController.id())) {
            previousController.reconcile();
        }
        newController.reconcile();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY} ally
     * controlled by a Methuselah other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> stealAllyTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actingControllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && isAlly().test(actionView.game(), v)
                            && !actingControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        };
    }

    /**
     * Usability predicate checking whether any {@link Region#READY} ally
     * controlled by another Methuselah exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherPlayerAlly() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isAlly().test(game, v)
                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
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
        if (game == null || retainer == null || newHostMinion == null || newController == null) {
            return;
        }
        UUID previousControllerId = retainer.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView previousController = previousControllerId != null
                ? resolvePlayerView(game, previousControllerId)
                : null;
        retainer.attachedToId()
                .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                .ifPresent(prevHost -> prevHost.detachView(retainer));
        retainer.set(Attributes.CONTROLLER, newController.id());
        newHostMinion.attachView(retainer);
        game.checkContest(retainer);
        if (previousController != null && !previousController.id().equals(newController.id())) {
            previousController.reconcile();
        }
        newController.reconcile();
    }

    /**
     * Validates that {@code TARGET_CARD} refers to a {@link Region#IN_PLAY}
     * retainer attached to a vampire other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> stealRetainerTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actingSubjectId = actionView.subjectId().orElse(null);
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isRetainerOnOtherVampire(actionView.game(), v, actingSubjectId));
        };
    }

    /**
     * Usability predicate checking whether any {@link Region#IN_PLAY} retainer is
     * attached to a vampire other than {@code subject}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasRetainerOnAnotherVampire() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> isRetainerOnOtherVampire(game, v, subject.id()));
    }

    private static boolean isRetainerOnOtherVampire(Game game, View view, UUID actingSubjectId) {
        if (game == null || view == null || !view.isInPlay()) {
            return false;
        }
        boolean isRetainerCard = view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Retainer".equals(card.get(Card.TYPE)))
                .orElse(false);
        if (!isRetainerCard) {
            return false;
        }
        return view.attachedToId()
                .flatMap(hostId -> game.views().filter(h -> hostId.equals(h.id())).findFirst())
                .filter(host -> !host.id().equals(actingSubjectId) && isVampire().test(game, host))
                .isPresent();
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a vampire in
     * {@link Region#READY} or {@link Region#TORPOR} other than the acting vampire.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> otherVampireInPlayTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            UUID actingSubjectId = actionView.subjectId().orElse(null);
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> {
                        Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                        return !v.id().equals(actingSubjectId)
                                && (reg == Region.READY || reg == Region.TORPOR)
                                && isVampire().test(actionView.game(), v);
                    });
        };
    }

    /**
     * Usability predicate checking whether any vampire other than {@code subject}
     * is in {@link Region#READY} or {@link Region#TORPOR}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherVampireInPlay() {
        return (game, subject) -> game != null && subject != null && game.views()
                .anyMatch(v -> {
                    Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return !v.id().equals(subject.id())
                            && (reg == Region.READY || reg == Region.TORPOR)
                            && isVampire().test(game, v);
                });
    }

    /**
     * Validates that {@code TARGET_PLAYER} refers to a non-ousted Methuselah
     * other than the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_PLAYER}
     */
    public static BiPredicate<GameActionView, String> otherMethuselahTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            if (targetId.equals(actionView.controllerId())) {
                return false;
            }
            PlayerView target = resolvePlayerView(actionView.game(), targetId);
            return target != null && !target.isOusted();
        };
    }

    /**
     * Resolves {@code Rewilding}: burns the targeted location permanent to its
     * owner's ash heap and burns 2 pool from its controller.
     *
     * @param game   the game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveRewildingAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .ifPresent(loc -> {
                    UUID ownerId = loc.optionalId(Attributes.OWNER).orElse(null);
                    UUID ctrlId = loc.optionalId(Attributes.CONTROLLER).orElse(null);
                    loc.moveTo(Region.ASH_HEAP);
                    if (ownerId != null) {
                        PlayerView owner = resolvePlayerView(game, ownerId);
                        if (owner != null) {
                            owner.reconcile();
                        }
                    }
                    if (ctrlId != null) {
                        PlayerView ctrl = resolvePlayerView(game, ctrlId);
                        if (ctrl != null) {
                            if (!ctrlId.equals(ownerId)) {
                                ctrl.reconcile();
                            }
                            if (!ctrl.isOusted()) {
                                payPool(game, ctrl, 2);
                            }
                        }
                    }
                });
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
        if (game == null || action == null || amount <= 0) {
            return;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        Optional<PlayerView> actorOpt = action.actingPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        PlayerView target = targetOpt.get();
        PlayerView actor = actorOpt.get();
        payPool(game, target, amount);
        actor.set(Attributes.POOL, actor.optionalInteger(Attributes.POOL, 0) + amount);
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
        if (game == null || action == null) {
            return;
        }
        Optional<PlayerView> playerOpt = action.actingPlayer();
        Optional<View> actorOpt = action.actingMinion();
        if (playerOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        PlayerView player = playerOpt.get();
        View actor = actorOpt.get();
        List<CardView> library = player.library();
        CardView foundEquipment = null;
        for (CardView cardView : library) {
            Card card = cardView.card();
            if ("Equipment".equalsIgnoreCase(card.get(Card.TYPE))) {
                foundEquipment = cardView;
                break;
            }
        }
        if (foundEquipment != null) {
            Card card = foundEquipment.card();
            int bloodCost = parseCardStat(card, Card.BLOOD_COST, 0);
            int poolCost = parseCardStat(card, Card.POOL_COST, 0);
            boolean canPayBlood = bloodCost <= 0 || actor.optionalInteger(Attributes.BLOOD, 0) >= bloodCost;
            boolean canPayPool = poolCost <= 0 || player.pool() >= poolCost;
            if (canPayBlood && canPayPool) {
                if (bloodCost > 0) {
                    payBlood(actor, bloodCost);
                }
                if (poolCost > 0) {
                    payPool(game, player, poolCost);
                }
                foundEquipment.moveTo(Region.IN_PLAY);
                actor.attachView(foundEquipment);
                game.checkContest(foundEquipment);
            }
        }
        List<CardView> remaining = new ArrayList<>(player.library());
        java.util.Collections.shuffle(remaining);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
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
        if (game == null || vampire == null || amount <= 0) {
            return;
        }
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (amount > blood) {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.ASH_HEAP, RegionChangeCause.AGGRAVATED_DAMAGE));
            return;
        }
        payBlood(vampire, amount);
        game.queue().push(Events.changeMinionRegion(
                vampire.id(), Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
    }

    private static GameActionDefinition gameOfMalkavChoose() {
        return GameActionDefinitionBuilder.create(GAME_OF_MALKAV_CHOOSE)
                .name("Game of Malkav: Choose Number")
                .use()
                .assignable(CardRequirements.isPlayer())
                .argumentValidator(Attributes.AMOUNT, "DONE"::equals)
                .build();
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
        if (game == null || actionView == null) {
            return;
        }
        UUID casterId = actionView.controllerId();
        List<PlayerView> participants = game.view().players().stream()
                .filter(p -> !p.isOusted())
                .toList();
        if (participants.isEmpty()) {
            return;
        }
        GameView gameView = game.view();
        gameView.set(Attributes.SECRET_CHOICE_ID, UUID.randomUUID());
        gameView.set(Attributes.SECRET_CHOICE_CARD_ID, "100800");
        gameView.set(Attributes.SECRET_CHOICE_CASTER, casterId);
        gameView.set(Attributes.SECRET_CHOICE_PLAYERS, String.join(",",
                participants.stream().map(p -> p.id().toString()).toList()));
        gameView.set(Attributes.SECRET_CHOICE_SUBMISSIONS, "");
        gameView.set(Attributes.SECRET_CHOICE_REVEALED, false);
        gameView.set(Attributes.SECRET_CHOICE_RESULTS, "");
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
        TraceContext context = TraceContext.of(actionView, "handleGameOfMalkavSubmission")
                .argument("playerId", playerId)
                .argument("value", value)
                .requireNonNull(game, "Game is null")
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(value, "Value is null")
                .enter();

        GameView gameView = game.view();
        context.require(() -> !gameView.optionalBoolean(Attributes.SECRET_CHOICE_REVEALED, false),
                "Game of Malkav has already been revealed");

        List<UUID> participants = new ArrayList<>();
        for (String token : gameView.optionalString(Attributes.SECRET_CHOICE_PLAYERS).orElse("").split(",")) {
            if (!token.isBlank()) {
                participants.add(UUID.fromString(token.trim()));
            }
        }
        context.require(() -> participants.contains(playerId), "Player is not a participant");

        Map<UUID, Integer> submissions = parseSecretChoiceSubmissions(
                gameView.optionalString(Attributes.SECRET_CHOICE_SUBMISSIONS).orElse(""));
        context.require(() -> !submissions.containsKey(playerId), "Player already submitted a choice");

        int choice;
        try {
            choice = Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw context.invalidArgument("Choice must be an integer").build();
        }
        UUID casterId = gameView.optionalId(Attributes.SECRET_CHOICE_CASTER).orElse(null);
        int max = playerId.equals(casterId) ? 6 : 5;
        context.require(() -> choice >= 1 && choice <= max,
                "Choice must be between 1 and " + max);

        submissions.put(playerId, choice);
        List<String> encodedSubmissions = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : submissions.entrySet()) {
            encodedSubmissions.add(entry.getKey() + "=" + entry.getValue());
        }
        gameView.set(Attributes.SECRET_CHOICE_SUBMISSIONS, String.join(",", encodedSubmissions));

        if (submissions.size() == participants.size()) {
            List<String> encodedResults = new ArrayList<>();
            for (UUID pid : participants) {
                int chosen = submissions.get(pid);
                boolean burned = false;
                for (UUID otherId : participants) {
                    if (!otherId.equals(pid) && submissions.get(otherId) == chosen - 1) {
                        burned = true;
                        break;
                    }
                }
                int delta = burned ? -chosen : chosen;
                PlayerView pv = resolvePlayerView(game, pid);
                if (pv != null && !pv.isOusted()) {
                    if (delta < 0) {
                        payPool(game, pv, -delta);
                    } else {
                        pv.set(Attributes.POOL, pv.pool() + delta);
                    }
                }
                encodedResults.add(pid + "=" + chosen + ":" + delta);
            }
            gameView.set(Attributes.SECRET_CHOICE_RESULTS, String.join(",", encodedResults));
            gameView.set(Attributes.SECRET_CHOICE_REVEALED, true);
            game.queue().push(Events.gameActionArgument(actionView.id(), Attributes.AMOUNT, "DONE", null));
        }
        context.leave();
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_SUBMISSIONS} into an ordered
     * player-to-choice map.
     *
     * @param raw comma-separated {@code playerId=choice} string
     * @return decoded submissions map
     */
    public static Map<UUID, Integer> parseSecretChoiceSubmissions(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=");
            if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
                result.put(UUID.fromString(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            }
        }
        return result;
    }

    /**
     * Decodes {@link Attributes#SECRET_CHOICE_RESULTS} into a map of player UUID to
     * {@code [chosenNumber, poolDelta]}.
     *
     * @param raw comma-separated {@code playerId=choice:delta} string
     * @return decoded results map
     */
    public static Map<UUID, int[]> parseSecretChoiceResults(String raw) {
        Map<UUID, int[]> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=");
            if (parts.length == 2) {
                String[] vals = parts[1].trim().split(":");
                if (vals.length == 2) {
                    result.put(
                            UUID.fromString(parts[0].trim()),
                            new int[] { Integer.parseInt(vals[0].trim()), Integer.parseInt(vals[1].trim()) });
                }
            }
        }
        return result;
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
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(inPhase(Phase.MASTER));
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        if (extraUsable != null) {
            builder.usable(extraUsable);
        }
        return builder.evaluate((game, actionView) -> Optional.ofNullable(actionView.controller())
                .ifPresent(player -> putPlayedMasterInPlay(game, actionView, player)));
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
        return GameActionDefinitionBuilder.create(actionId)
                .name(name + ": +1 Stealth")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.STEALTH, 1, "+1 stealth from " + name))
                .assignable(allOf(isVampire(), minionFilter))
                .usable(allOf(isActingMinion(), canGainStealth()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && (!requireSameController || provider.controllerId().equals(subject.controllerId())))
                .evaluate(av -> av.provider().ifPresent(provider -> provider.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Parthenon}:
     * lock during your master phase to get {@code +1} master phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder parthenonExtraMaster() {
        return GameActionDefinitionBuilder.create(PARTHENON_EXTRA_MASTER)
                .name("The Parthenon: +1 Master Phase Action")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        player.set(Attributes.MASTER_ACTIONS, player.masterActions() + 1);
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Slaughterhouse}:
     * lock to burn two cards from the top of your prey's library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder slaughterhouseBurnLibrary() {
        return GameActionDefinitionBuilder.create(SLAUGHTERHOUSE_BURN_LIBRARY)
                .name("The Slaughterhouse: Burn 2 Cards from Prey's Library")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.prey() != null
                        && !player.prey().library().isEmpty())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        PlayerView prey = player.prey();
                        if (prey != null) {
                            List<CardView> lib = new ArrayList<>(prey.library());
                            int burnCount = Math.min(2, lib.size());
                            int nextAshIdx = prey.ashHeap().size();
                            for (int i = 0; i < burnCount; i++) {
                                CardView top = lib.get(i);
                                top.set(Attributes.INDEX, nextAshIdx++);
                                top.moveTo(Region.ASH_HEAP);
                            }
                            List<CardView> remaining = prey.library();
                            for (int i = 0; i < remaining.size(); i++) {
                                remaining.get(i).set(Attributes.INDEX, i);
                            }
                            prey.reconcile();
                        }
                    }
                });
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
        return GameActionDefinitionBuilder.create(WASTE_MANAGEMENT_RETURN)
                .name("Waste Management Operation: Return Card to Bottom of Library")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.DISCARD),
                        inWindow(GameWindow.DISCARD_PHASE),
                        isActivePlayer(),
                        (g, s) -> s instanceof PlayerView pv && !pv.ashHeap().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.ashHeap().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    actionView.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        CardView card = game.getView(cardId, CardView.class);
                        int bottomIndex = player.library().size();
                        card.moveTo(Region.LIBRARY);
                        card.set(Attributes.INDEX, bottomIndex);
                        player.reconcile();
                        List<CardView> remainingAsh = player.ashHeap();
                        for (int i = 0; i < remainingAsh.size(); i++) {
                            remainingAsh.get(i).set(Attributes.INDEX, i);
                        }
                        player.reconcile();
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Dummy Corporation}:
     * burn this card if a minion is bleeding you to reduce the bleed amount by 2.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder dummyCorporationReduceBleed() {
        return GameActionDefinitionBuilder.create(DUMMY_CORPORATION_REDUCE_BLEED)
                .name("Dummy Corporation: Burn to Reduce Bleed by 2")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Dummy Corporation"))
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(card -> {
                    card.moveTo(Region.ASH_HEAP);
                    game.reconcile();
                }));
    }

    /**
     * Creates the {@link CostModifier} for {@code Therbold Realty}:
     * locations cost the controller 1 less blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier therboldRealtyCostModifier() {
        return ctx -> {
            if (ctx == null
                    || ctx.game() == null
                    || ctx.card() == null
                    || !ctx.card().isLocation()
                    || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID playerId = ctx.payingPlayer().id();
            boolean controlsActiveTherbold = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && playerId.equals(v.controllerId())
                            && CARD_THERBOLD_REALTY.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!controlsActiveTherbold) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing {@code The Rack}:
     * chooses a ready vampire you control when played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(allOf(isReady(), isVampire()))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                        putPlayedMasterInPlay(game, actionView, player);
                        actionView.subject().ifPresent(p -> p.set(Attributes.TARGET_MINION, targetId));
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Rack}:
     * during its controller's unlock phase, the chosen vampire can gain 2 blood
     * once per turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rackGainBlood() {
        return GameActionDefinitionBuilder.create(RACK_GAIN_BLOOD)
                .name("The Rack: Gain 2 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.RACK_USED_THIS_TURN, false)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return provider.optionalId(Attributes.TARGET_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .filter(v -> isReady().test(game, v) && subject.id().equals(v.controllerId()))
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.RACK_USED_THIS_TURN, true);
                    provider.optionalId(Attributes.TARGET_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .ifPresent(v -> gainBloodCapped(v, 2));
                }));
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
        return GameActionDefinitionBuilder.create(RACK_STEAL)
                .name("Steal The Rack")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .ifPresent(loc -> action.actingPlayer().ifPresent(player -> {
                                    transferPermanentControl(game, loc, player);
                                    loc.set(Attributes.TARGET_MINION, action.actingMinionId());
                                    loc.set(Attributes.RACK_USED_THIS_TURN, (String) null);
                                }))))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId()));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Channel 10}:
     * lock to give a minion you control {@code +2} intercept (not usable during the
     * first action in a minion phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder channel10Intercept() {
        return GameActionDefinitionBuilder.create(CHANNEL_10_INTERCEPT)
                .name("Channel 10: +2 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Channel 10"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId())
                        && game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) >= 2)
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * lock to give a vampire you control {@code +1} intercept for the current
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieIntercept() {
        return GameActionDefinitionBuilder.create(CLUB_ZOMBIE_INTERCEPT)
                .name("Club Zombie: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Club Zombie"))
                .assignable(isVampire())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Club Zombie}:
     * if unlocked at the start of your turn, a ready vampire you control gains 1
     * blood during your unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder clubZombieGainBlood() {
        return GameActionDefinitionBuilder.create(CLUB_ZOMBIE_GAIN_BLOOD)
                .name("Club Zombie: Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        controlsMinionMatching(allOf(isReady(), isVampire()))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, (String) null);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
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
        return GameActionDefinitionBuilder.create(CREEPSHOW_CASINO_STEALTH)
                .name("Creepshow Casino: +1 Stealth")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.STEALTH, 1, "+1 stealth from Creepshow Casino"))
                .assignable(isVampire())
                .usable(allOf(isActingMinion(), not(isDirectedAction())))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Crematorium}:
     * lock during your unlock phase to burn a vampire in torpor with no blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder crematoriumBurnVampire() {
        return GameActionDefinitionBuilder.create(CREMATORIUM_BURN_VAMPIRE)
                .name("Crematorium: Burn Vampire in Torpor")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && inRegion(Region.TORPOR).test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) == 0))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().test(actionView.game(), v)
                                        && inRegion(Region.TORPOR).test(actionView.game(), v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) == 0)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    UUID victimId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View victim = game.getView(victimId);
                    game.views()
                            .filter(v -> victimId.equals(v.attachedToId().orElse(null)))
                            .toList()
                            .forEach(att -> att.moveTo(Region.ASH_HEAP));
                    victim.moveTo(Region.ASH_HEAP);
                    game.reconcile();
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ecoterrorists}:
     * lock during your influence phase to add 1 blood to a Gangrel in your
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ecoterroristsAddBlood() {
        return GameActionDefinitionBuilder.create(ECOTERRORISTS_ADD_BLOOD)
                .name("Ecoterrorists: Put Blood on Uncontrolled Gangrel")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && hasClan("Gangrel").test(game, v)
                                && inRegion(Region.UNCONTROLLED).test(game, v)
                                && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isVampire().test(actionView.game(), v)
                                            && hasClan("Gangrel").test(actionView.game(), v)
                                            && inRegion(Region.UNCONTROLLED).test(actionView.game(), v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock to give a minion you control {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgIntercept() {
        return GameActionDefinitionBuilder.create(KRCG_INTERCEPT)
                .name("KRCG News Radio: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from KRCG News Radio"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code KRCG News Radio}:
     * lock and burn 1 pool from KRCG's controller to give a minion controlled by
     * another Methuselah {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder krcgInterceptOther() {
        return GameActionDefinitionBuilder.create(KRCG_INTERCEPT_OTHER)
                .name("KRCG News Radio: +1 Intercept (Burn 1 Pool)")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from KRCG News Radio"))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId())
                        && provider.controller() instanceof PlayerView owner
                        && owner.pool() >= 1)
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    if (provider.controller() instanceof PlayerView owner) {
                        owner.set(Attributes.POOL, Math.max(0, owner.pool() - 1));
                    }
                }));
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
        return GameActionDefinitionBuilder.create(MAUSOLEUM_VENICE_VOTES)
                .name("The Mausoleum, Venice: Cast Votes")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        hasActiveReferendum(),
                        inReferendumState(ReferendumState.POLLING)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id()))
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    boolean ventrueHqInPlay = game.views()
                            .anyMatch(v -> v.isInPlay()
                                    && !v.isContested()
                                    && CARD_VENTRUE_HEADQUARTERS
                                            .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                    int votes = ventrueHqInPlay ? 1 : 2;
                    VoteSide side = VoteSide.valueOf(
                            actionView.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                    game.view().currentReferendum().ifPresent(ref -> ref.castDirectVotes(
                            actionView.controller().id(), provider.id(), side, votes));
                }));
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
        return GameActionDefinitionBuilder.create(WMRH_INTERCEPT)
                .name("WMRH Talk Radio: +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from WMRH Talk Radio")
                        .onResolution((game, action, effectView) -> {
                            boolean blockedByTarget = action.outcome().orElse(null) == ActionOutcome.BLOCKED
                                    && effectView.subjectId().equals(action.blockingMinionId());
                            if (!blockedByTarget) {
                                effectView.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .ifPresent(wmrh -> {
                                            if (wmrh.controller() instanceof PlayerView owner) {
                                                owner.set(Attributes.POOL, Math.max(0, owner.pool() - 1));
                                            }
                                        });
                            }
                        }))
                .assignable(isMinion())
                .usable(allOf(isBlockingMinion(), canGainIntercept()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null)
                .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)));
    }

    /**
     * Creates the {@link CostModifier} for {@code Centralized Background Check}:
     * weapons cost an additional {@code 1} pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier centralizedBackgroundCheckCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.card().weaponDefinition().isEmpty()) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean active = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && CARD_CENTRALIZED_BACKGROUND_CHECK
                                    .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return active ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
        };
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
        ActionDefinition.Builder actionBuilder = ActionDefinition.builder()
                .directed(true)
                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                        .or(() -> action.optionalId(Attributes.PROVIDER))
                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                        .ifPresent(loc -> action.actingPlayer()
                                .ifPresent(player -> transferPermanentControl(game, loc, player))));
        if (dynamicStealth != null) {
            actionBuilder.baseStealth(dynamicStealth);
        }
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .action(actionBuilder)
                .assignable(actingFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && !provider.controllerId().equals(subject.controllerId()));
    }

    /**
     * Creates the {@link CostModifier.AlternateCostSource} for {@code The Line}:
     * lock to reduce the cost of an action card a vampire you control plays by
     * {@code 1} blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource theLineAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (!isEligibleForLine(context)) {
                    return 0;
                }
                return hasActiveUnlockedLocation(context.game(), context.payingPlayer().id(), CARD_THE_LINE) ? 1 : 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

    private static boolean isCardBeingPlayed(View sourceCard) {
        return sourceCard != null && !sourceCard.isInPlay();
    }

    private static boolean isActionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        return type != null && List.of(type.split("/")).contains("Action");
    }

    private static boolean isEligibleForLine(CostModifier.CostContext context) {
        return context != null
                && context.game() != null
                && context.payingPlayer() != null
                && context.payingMinion() != null
                && isVampire().test(context.game(), context.payingMinion())
                && isCardBeingPlayed(context.sourceCardView())
                && isActionCard(context.card())
                && context.actionType() == GameActionType.ACTION;
    }

    private static boolean hasActiveUnlockedLocation(Game game, UUID playerId, String cardId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && playerId.equals(v.controllerId())
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Line}'s
     * {@code PAY_COST} action:
     * lock to reduce the blood cost of an action card by {@code 1}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theLinePayBlood() {
        return GameActionDefinitionBuilder.create(THE_LINE_PAY_BLOOD)
                .name("The Line: Reduce Blood Cost by 1")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> subject.id()
                                    .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                            .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .filter(minion -> isVampire().test(game, minion))
                                    .isPresent())
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .filter(StandardGameActions::isCardBeingPlayed)
                            .flatMap(View::optionalCard)
                            .filter(StandardGameActions::isActionCard)
                            .isPresent();
                })
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    // TODO: Revisit when card cancellation integrates with PAY_COST — "this
                    // location is not locked if that card is canceled as it is played".
                    provider.set(Attributes.LOCKED, true);
                    CardCostCalculator.reduceRemainingCost(game, 1, 0);
                }));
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
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return canUseShard(context) ? 2 : 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return canUseShard(context) ? 2 : 0;
            }

            private boolean canUseShard(CostModifier.CostContext context) {
                return context != null
                        && context.game() != null
                        && context.payingPlayer() != null
                        && isCardBeingPlayed(context.sourceCardView())
                        && controlsEdge().test(context.game(), context.payingPlayer())
                        && hasActiveUnlockedLocation(context.game(), context.payingPlayer().id(),
                                CARD_THE_SHARD_LONDON);
            }
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} pool reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayPool() {
        return theShardPayAction(THE_SHARD_PAY_POOL, "The Shard, London: Reduce Pool Cost by 2", false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code The Shard, London}'s
     * {@code PAY_COST} blood reduction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theShardPayBlood() {
        return theShardPayAction(THE_SHARD_PAY_BLOOD, "The Shard, London: Reduce Blood Cost by 2", true);
    }

    private static GameActionDefinitionBuilder theShardPayAction(String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST), controlsEdge()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(StandardGameActions::isCardBeingPlayed)
                                .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    CardCostCalculator.reduceRemainingCost(game, blood ? 2 : 0, blood ? 0 : 2);
                }));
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
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView pv && pv.hand().size() >= 2))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID selfId = actionView.subjectId().orElse(null);
                            return actionView.controller() instanceof PlayerView player
                                    ? player.hand().stream()
                                            .map(View::id)
                                            .filter(id -> !id.equals(selfId))
                                            .toList()
                                    : List.of();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        putPlayedMasterInPlay(game, actionView, player);
                        actionView.subject().ifPresent(annex -> {
                            CardView stored = game.getView(targetId, CardView.class);
                            stored.moveTo(Region.REMOVED);
                            stored.set(Attributes.ATTACHED_TO, annex.id());
                            List<CardView> remaining = player.hand().stream()
                                    .filter(c -> !c.id().equals(targetId))
                                    .toList();
                            for (int i = 0; i < remaining.size(); i++) {
                                remaining.get(i).set(Attributes.INDEX, i);
                            }
                            player.reconcile();
                        });
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Storage Annex}:
     * during your master phase, exchange a card in your hand for the card on this
     * Storage Annex.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder storageAnnexExchange() {
        return GameActionDefinitionBuilder.create(STORAGE_ANNEX_EXCHANGE)
                .name("Storage Annex: Exchange Card with Hand")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView pv && !pv.hand().isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.STORAGE_ANNEX_USED_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views()
                                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && provider.id().equals(v.attachedToId().orElse(null))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(annex -> {
                    if (actionView.controller() instanceof PlayerView player) {
                        UUID handCardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                        CardView fromHand = game.getView(handCardId, CardView.class);
                        int handIdx = fromHand.index();
                        game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && annex.id().equals(v.attachedToId().orElse(null)))
                                .findFirst()
                                .ifPresent(stored -> {
                                    stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                    stored.moveTo(Region.HAND);
                                    stored.set(Attributes.INDEX, handIdx);
                                });
                        fromHand.moveTo(Region.REMOVED);
                        fromHand.set(Attributes.ATTACHED_TO, annex.id());
                        annex.set(Attributes.STORAGE_ANNEX_USED_THIS_TURN, true);
                        player.reconcile();
                    }
                }));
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
        return GameActionDefinitionBuilder.create(THREESTAR_ADD_BLOOD)
                .name("Threestar Cab Company: Add 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, provider.optionalInteger(Attributes.BLOOD, 0) + 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code Threestar Cab Company}:
     * lock during your unlock phase to move 1 blood from this card to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder threestarToPool() {
        return GameActionDefinitionBuilder.create(THREESTAR_TO_POOL)
                .name("Threestar Cab Company: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.BLOOD, Math.max(0, provider.optionalInteger(Attributes.BLOOD, 0) - 1));
                    if (actionView.controller() instanceof PlayerView player) {
                        player.set(Attributes.POOL, player.pool() + 1);
                    }
                }));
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
        return GameActionDefinitionBuilder.create(THREESTAR_TO_VAMPIRE)
                .name("Threestar Cab Company: Move 1 Blood to Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && !eligibleHuntingGroundTargets(game, player, null).isEmpty())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                null))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.HUNTING_GROUND_USED, 1);
                    provider.set(Attributes.BLOOD, Math.max(0, provider.optionalInteger(Attributes.BLOOD, 0) - 1));
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                }));
    }

    private static boolean isBlackHandVampire(View view) {
        return view != null
                && view.optionalCard()
                        .map(c -> Boolean.parseBoolean(c.get(Card.BLACK_HAND)))
                        .orElse(false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * during your unlock phase, a ready Black Hand vampire you control can gain 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneGainBlood() {
        return GameActionDefinitionBuilder.create(WEEPING_STONE_GAIN_BLOOD)
                .name("Weeping Stone: Gain 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.WEEPING_STONE_USED_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && game.views().anyMatch(v -> isReady().test(game, v)
                                && isVampire().test(game, v)
                                && isBlackHandVampire(v)
                                && subject.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID controllerId = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> isReady().test(actionView.game(), v)
                                            && isVampire().test(actionView.game(), v)
                                            && isBlackHandVampire(v)
                                            && controllerId.equals(v.controllerId()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    provider.set(Attributes.WEEPING_STONE_USED_THIS_TURN, true);
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    gainBloodCapped(target, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Weeping Stone}:
     * any Banu Haqim can burn this card as a directed action that costs 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder weepingStoneBurn() {
        return GameActionDefinitionBuilder.create(WEEPING_STONE_BURN)
                .name("Burn Weeping Stone")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingPlayer().ifPresent(player -> {
                                if (player.pool() >= 1) {
                                    player.set(Attributes.POOL, player.pool() - 1);
                                }
                            });
                            action.optionalId(Attributes.SOURCE_CARD)
                                    .or(() -> action.optionalId(Attributes.PROVIDER))
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .ifPresent(stone -> {
                                        stone.moveTo(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Charisma}:
     * attach to a ready vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder charismaPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> game.views().anyMatch(v -> isVampire().and(isReady()).test(game, v))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().and(isReady()).test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> putPlayedMasterInPlay(
                        game,
                        actionView,
                        game.getView(actionView.mandatoryId(Attributes.TARGET_MINION))));
    }

    /**
     * Creates the passive {@link CostModifier} for {@code Charisma}:
     * recruit ally actions cost the attached vampire {@code -1} blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier charismaCostModifier() {
        return ctx -> {
            if (ctx == null
                    || ctx.game() == null
                    || ctx.actionType() != GameActionType.ACTION
                    || ctx.card() == null
                    || !"Ally".equals(ctx.card().get(Card.TYPE))
                    || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID minionId = ctx.payingMinion().id();
            boolean hasCharisma = ctx.game().views()
                    .anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && minionId.equals(v.attachedToId().orElse(null))
                            && CARD_CHARISMA.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!hasCharisma) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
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
        return GameActionDefinitionBuilder.create(FRAGMENT_DRAW)
                .name("Fragment of the Book of Nod: Draw 2 Cards")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game != null && game.view().currentWindow() != GameWindow.CANCEL_WINDOW))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && !player.library().isEmpty())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    int toDraw = Math.min(2, player.library().size());
                    if (toDraw > 0) {
                        List<CardView> drawn = List.copyOf(player.library().subList(0, toDraw));
                        int nextHandIdx = player.hand().size();
                        for (CardView card : drawn) {
                            card.moveTo(Region.HAND);
                            card.set(Attributes.INDEX, nextHandIdx++);
                        }
                        List<CardView> remaining = player.library().stream()
                                .filter(c -> !drawn.contains(c))
                                .toList();
                        for (int i = 0; i < remaining.size(); i++) {
                            remaining.get(i).set(Attributes.INDEX, i);
                        }
                        player.reconcile();
                    }
                    if (player.hand().size() > player.handSize()) {
                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                    }
                }));
    }

    private static GameActionDefinition fragmentDiscardDown() {
        return GameActionDefinitionBuilder.create(FRAGMENT_DISCARD)
                .name("Fragment of the Book of Nod: Discard Down to Hand Size")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> subject instanceof PlayerView player
                        && player.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)
                        && player.hand().size() > player.handSize())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream().map(View::id).toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    UUID cardId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    CardView card = game.getView(cardId, CardView.class);
                    card.moveTo(Region.ASH_HEAP);
                    card.set(Attributes.INDEX, player.ashHeap().size());
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !c.id().equals(cardId))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                    if (player.hand().size() <= player.handSize()) {
                        player.set(Attributes.FRAGMENT_DISCARD_PENDING, (String) null);
                    }
                })
                .build();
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
        BiPredicate<Game, View> eligibleVampire = allOf(
                isVampire(),
                (g, v) -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR)
                            && v.integerValue(Attributes.CAPACITY, 0).value() >= 8;
                });
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> game.views().anyMatch(v -> eligibleVampire.test(game, v))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> eligibleVampire.test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (!(target.controller() instanceof PlayerView targetCtrl)) {
                        return;
                    }
                    if (targetCtrl.pool() >= 2) {
                        game.view().set(Attributes.PENDING_GOLCONDA_TARGET, target.id());
                        game.view().set(Attributes.PENDING_GOLCONDA_CONTROLLER, targetCtrl.id());
                    } else {
                        resolveGolcondaRemoval(game, target, targetCtrl);
                    }
                });
    }

    private static GameActionDefinition golcondaCancelPrompt() {
        return GameActionDefinitionBuilder.create(GOLCONDA_CANCEL_PROMPT)
                .name("Golconda: Inner Peace — Burn 2 Pool to Cancel")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> game != null
                        && game.view().optionalId(Attributes.PENDING_GOLCONDA_TARGET)
                                .map(id -> subject != null && id.equals(subject.id()))
                                .orElse(false))
                .argument(OptionChoiceArgument
                        .builder(Attributes.GOLCONDA_CANCEL_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL", "Burn 2 pool to cancel"),
                                new ArgumentPromptSpec.OptionItem("ALLOW", "Allow")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.GOLCONDA_CANCEL_CHOICE);
                    if (!(actionView.controller() instanceof PlayerView targetCtrl)) {
                        return;
                    }
                    if ("CANCEL".equals(choice) && targetCtrl.pool() >= 2) {
                        payPool(game, targetCtrl, 2);
                        return;
                    }
                    actionView.subject().ifPresent(target -> resolveGolcondaRemoval(game, target, targetCtrl));
                })
                .build();
    }

    private static void resolveGolcondaRemoval(Game game, View target, PlayerView targetCtrl) {
        int capacity = target.integerValue(Attributes.CAPACITY, 0).value();
        game.queue().pushFirst(Events.changeMinionRegion(target.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
        targetCtrl.set(Attributes.POOL, targetCtrl.pool() + capacity);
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
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        (game, subject) -> subject instanceof PlayerView player
                                && !eligibleGroomingDonors(game, player).isEmpty()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> eligibleGroomingDonors(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class)))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            Optional<UUID> donorId = actionView.optionalId(Attributes.TARGET_MINION);
                            if (donorId.isEmpty() || !(actionView.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            View donor = actionView.game().getView(donorId.get());
                            return eligibleGroomingTargets(actionView.game(), player, donor);
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 0)
                        .max(actionView -> actionView.optionalId(Attributes.TARGET_MINION)
                                .map(id -> actionView.game().getView(id))
                                .map(donor -> Math.min(3, donor.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(0))
                        .unit("blood")
                        .build())
                .evaluate((game, actionView) -> {
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0) {
                        return;
                    }
                    View donor = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    int available = donor.optionalInteger(Attributes.BLOOD, 0);
                    int moved = Math.min(amount, available);
                    if (moved > 0) {
                        donor.set(Attributes.BLOOD, available - moved);
                        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                    }
                });
    }

    private static List<UUID> eligibleGroomingDonors(Game game, PlayerView player) {
        return game.views()
                .filter(v -> player.id().equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isVampire().test(game, v))
                .filter(donor -> !eligibleGroomingTargets(game, player, donor).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleGroomingTargets(Game game, PlayerView player, View donor) {
        String donorClan = donor.optionalCard().map(c -> c.get(Card.CLAN)).orElse(null);
        int donorCap = donor.integerValue(Attributes.CAPACITY, 0).value();
        if (donorClan == null) {
            return List.of();
        }
        return player.uncontrolled().stream()
                .filter(v -> isVampire().test(game, v))
                .filter(v -> donorClan.equals(v.optionalCard().map(c -> c.get(Card.CLAN)).orElse(null)))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < donorCap)
                .map(View::id)
                .toList();
    }

    /**
     * Applies {@code Tension in the Ranks}: if an active uncontested
     * {@code Tension in the Ranks}
     * is in play, the controller of the burned/torpored ready minion burns
     * {@code 1} pool.
     *
     * @param game       current game instance
     * @param controller previous controller of the ready minion that was burned or
     *                   sent to torpor
     */
    public static void applyTensionInTheRanks(Game game, PlayerView controller) {
        if (game == null || controller == null || controller.isOusted()) {
            return;
        }
        boolean active = game.views()
                .anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && CARD_TENSION_IN_THE_RANKS
                                .equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (active) {
            payPool(game, controller, 1);
        }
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
        return GameActionDefinitionBuilder.create(TENSION_IN_THE_RANKS_BURN)
                .name("Burn Tension in the Ranks")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView player
                                && player.masterActions() >= 1
                                && player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Master".equals(card.get(Card.TYPE)))
                                                .orElse(false))
                                        .count() >= 2))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(2, 2)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Master".equals(card.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    String raw = actionView.mandatoryString(Attributes.TARGET_CARD);
                    List<UUID> chosenIds = java.util.Arrays.stream(raw.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(UUID::fromString)
                            .toList();
                    if (chosenIds.size() != 2 || player.masterActions() < 1) {
                        return;
                    }
                    player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                    int ashIdx = player.ashHeap().size();
                    for (UUID cardId : chosenIds) {
                        CardView card = game.getView(cardId, CardView.class);
                        card.moveTo(Region.ASH_HEAP);
                        card.set(Attributes.INDEX, ashIdx++);
                    }
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !chosenIds.contains(c.id()))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                    actionView.provider().ifPresent(
                            tension -> game.queue().pushFirst(Events.burnPermanent(tension.id(), Region.ASH_HEAP)));
                });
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
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))),
                        (game, subject) -> subject instanceof PlayerView player && !player.crypt().isEmpty()))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.crypt().isEmpty()) {
                        return;
                    }
                    List<CardView> crypt = List.copyOf(player.crypt());
                    CardView top = crypt.getFirst();
                    if (hasClan("Hecata").test(game, top)) {
                        top.moveTo(Region.UNCONTROLLED);
                        top.set(Attributes.BLOOD, 1);
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                    } else {
                        for (int i = 1; i < crypt.size(); i++) {
                            crypt.get(i).set(Attributes.INDEX, i - 1);
                        }
                        top.set(Attributes.INDEX, crypt.size() - 1);
                    }
                    player.reconcile();
                });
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
        if (game == null || action == null) {
            return;
        }
        game.views()
                .filter(v -> v.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET).isPresent())
                .toList()
                .forEach(v -> v.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, (UUID) null));

        View actor = action.actingMinion().orElse(null);
        if (actor == null || !isVampire().test(game, actor) || !CardRequirements.hasPath("Cathari").test(game, actor)) {
            return;
        }
        UUID controllerId = actor.controllerId();
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && CARD_FORWARD_MOMENTUM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(fm -> {
                    if (action.definition().actionKind() == ActionKind.BLEED) {
                        boolean successfulBleed = outcome == ActionOutcome.SUCCESSFUL
                                && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0;
                        int counters = fm.optionalInteger(Attributes.COUNTERS, 0);
                        int updated = successfulBleed ? counters + 1 : Math.max(0, counters - 1);
                        fm.set(Attributes.COUNTERS, updated > 0 ? String.valueOf(updated) : null);
                    }
                    if (actor.isInPlay() && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                        fm.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, actor.id());
                    }
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Forward Momentum}:
     * burn 2 counters from this card to unlock the Path of Cathari vampire who just
     * performed an action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder forwardMomentumUnlock() {
        return GameActionDefinitionBuilder.create(FORWARD_MOMENTUM_UNLOCK)
                .name("Forward Momentum: Burn 2 Counters to Unlock")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), inWindow(GameWindow.MINION_PHASE_ACTION),
                        isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 2
                        && provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(v -> v.isInPlay()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && subject.id().equals(v.controllerId()))
                                .isPresent())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters < 2) {
                        return;
                    }
                    provider.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .ifPresent(v -> {
                                int remaining = counters - 2;
                                provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                                v.set(Attributes.LOCKED, false);
                                provider.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, (UUID) null);
                            });
                }));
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
        return GameActionDefinitionBuilder.create(OXFORD_UNIVERSITY_VOTES)
                .name("Oxford University, England: Burn X Pool for +2X Votes")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.REFERENDUM_POLLING),
                        (game, subject) -> game != null
                                && game.view().currentReferendum().isPresent()
                                && subject instanceof PlayerView player
                                && player.pool() >= 1))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> actionView.controller() instanceof PlayerView player
                                ? Math.max(1, player.pool())
                                : 1)
                        .unit("pool")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || player.pool() < amount) {
                        return;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, amount);
                    refOpt.get().addPlayerBonusVotes(player.id(), 2 * amount);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}:
     * during your master phase, move 1 counter from your pool and add 1 counter
     * from the blood bank.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCacheAddCounters() {
        return GameActionDefinitionBuilder.create(RAVNOS_CACHE_ADD_COUNTERS)
                .name("Ravnos Cache: Add 2 Counters (1 Pool)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.RAVNOS_CACHE_USED_THIS_TURN, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.pool() < 1) {
                        return;
                    }
                    payPool(game, player, 1);
                    provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 2);
                    provider.set(Attributes.RAVNOS_CACHE_USED_THIS_TURN, true);
                }));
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
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return availableCounters(context);
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return availableCounters(context);
            }

            private int availableCounters(CostModifier.CostContext context) {
                if (!isEligibleForRavnosCache(context)) {
                    return 0;
                }
                return context.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && context.payingPlayer().id().equals(v.controllerId())
                                && CARD_RAVNOS_CACHE.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                        .sum();
            }
        };
    }

    private static boolean isEligibleForRavnosCache(CostModifier.CostContext context) {
        return context != null
                && context.game() != null
                && context.payingPlayer() != null
                && isCardBeingPlayed(context.sourceCardView())
                && context.card() != null
                && "Equipment".equals(context.card().get(Card.TYPE))
                && context.actionType() == GameActionType.ACTION;
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} pool payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayPool() {
        return ravnosCachePayAction(RAVNOS_CACHE_PAY_POOL, "Ravnos Cache: Pay Equipment Pool Cost", false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Cache}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCachePayBlood() {
        return ravnosCachePayAction(RAVNOS_CACHE_PAY_BLOOD, "Ravnos Cache: Pay Equipment Blood Cost", true);
    }

    private static GameActionDefinitionBuilder ravnosCachePayAction(String actionId, String name, boolean blood) {
        String remAttr = blood ? Attributes.BLOOD_COST_REMAINING : Attributes.POOL_COST_REMAINING;
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(remAttr, 0) > 0)
                                .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(StandardGameActions::isCardBeingPlayed)
                                .flatMap(View::optionalCard)
                                .filter(c -> "Equipment".equals(c.get(Card.TYPE)))
                                .isPresent())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> {
                            int counters = actionView.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(actionView.game())
                                    .map(pay -> pay.optionalInteger(remAttr, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    int remaining = counters - amount;
                    provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                    CardCostCalculator.reduceRemainingCost(game, blood ? amount : 0, blood ? 0 : amount);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for playing
     * {@code Ravnos Carnival}:
     * comes into play with 1 counter for each Ravnos you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPlay() {
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(
                        inPhase(Phase.MASTER),
                        canPayPool(1),
                        controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                .evaluate((game, actionView) -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, player);
                    int ravnosCount = (int) game.views()
                            .filter(v -> v.isInPlay()
                                    && player.id().equals(v.controllerId())
                                    && isVampire().and(hasClan("Ravnos")).test(game, v))
                            .count();
                    if (ravnosCount > 0) {
                        actionView.subject().ifPresent(card -> card.set(Attributes.COUNTERS, ravnosCount));
                    }
                });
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
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (context == null
                        || context.game() == null
                        || context.payingPlayer() == null
                        || context.payingMinion() == null
                        || !hasClan("Ravnos").test(context.game(), context.payingMinion())
                        || !isCardBeingPlayed(context.sourceCardView())
                        || !isActionCard(context.card())
                        || context.actionType() != GameActionType.ACTION) {
                    return 0;
                }
                return context.game().views()
                        .filter(v -> v.isInPlay()
                                && !v.isContested()
                                && context.payingPlayer().id().equals(v.controllerId())
                                && CARD_RAVNOS_CARNIVAL.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                        .sum();
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Ravnos Carnival}'s
     * {@code PAY_COST} blood payment.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ravnosCarnivalPayBlood() {
        return GameActionDefinitionBuilder.create(RAVNOS_CARNIVAL_PAY_BLOOD)
                .name("Ravnos Carnival: Pay Action Blood Cost")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.id())
                        && CardCostCalculator.findActivePayCostView(game)
                                .filter(pay -> subject.id()
                                        .equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                                .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                                .filter(pay -> pay.optionalId(Attributes.COST_TARGET_ACTION).isPresent())
                                .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                        .filter(minion -> hasClan("Ravnos").test(game, minion))
                                        .isPresent())
                                .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(StandardGameActions::isCardBeingPlayed)
                                .flatMap(View::optionalCard)
                                .filter(StandardGameActions::isActionCard)
                                .isPresent())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(actionView -> 1)
                        .max(actionView -> {
                            int counters = actionView.provider()
                                    .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                    .orElse(0);
                            int rem = CardCostCalculator.findActivePayCostView(actionView.game())
                                    .map(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0))
                                    .orElse(0);
                            return Math.max(1, Math.min(counters, rem));
                        })
                        .unit("counters")
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                    if (amount <= 0 || amount > counters) {
                        return;
                    }
                    // Keep "0" on Ravnos Carnival so GameEventHandler.handleCheckGameState
                    // auto-burns it
                    provider.set(Attributes.COUNTERS, counters - amount);
                    CardCostCalculator.reduceRemainingCost(game, amount, 0);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for
     * {@code The Rumor Mill, Tabloid Newspaper}:
     * lock during an action to choose a vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder rumorMillChoose() {
        return GameActionDefinitionBuilder.create(RUMOR_MILL_CHOOSE)
                .name("The Rumor Mill: Choose Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> game != null
                                && game.view().currentAction().isPresent()
                                && game.views().anyMatch(v -> isVampire().and(isReady()).test(game, v))))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.game().views()
                                .filter(v -> isVampire().and(isReady()).test(actionView.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    provider.set(Attributes.LOCKED, true);
                    game.view().currentAction()
                            .ifPresent(action -> action.set(Attributes.RUMOR_MILL_VAMPIRE, targetId));
                }));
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
        return GameActionDefinitionBuilder.create(RUMOR_MILL_INTERCEPT)
                .name("The Rumor Mill: Burn 1 Blood for +1 Intercept")
                .reaction(ActionEffectDefinition.reaction()
                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from The Rumor Mill, Tabloid Newspaper"))
                .assignable(isVampire())
                .usable(allOf(
                        isBlockingMinion(),
                        canGainIntercept(),
                        (game, subject) -> subject != null
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentAction()
                                        .flatMap(a -> a.optionalId(Attributes.RUMOR_MILL_VAMPIRE))
                                        .map(id -> id.equals(subject.id()))
                                        .orElse(false)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null)
                .evaluate((game, actionView) -> {
                    actionView.subject().ifPresent(
                            v -> v.set(Attributes.BLOOD, Math.max(0, v.optionalInteger(Attributes.BLOOD, 0) - 1)));
                    game.view().currentAction().ifPresent(a -> a.set(Attributes.RUMOR_MILL_VAMPIRE, (UUID) null));
                });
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
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_ADD_BLOOD)
                .name("Wasserschloss Anif: Move 1 Blood from Tremere")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.WASSERSCHLOSS_USED_THIS_TURN, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> isReady().and(isVampire()).and(hasClan("Tremere")).test(game, v)
                                && player.id().equals(v.controllerId())
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> pid.equals(v.controllerId())
                                            && isReady().and(isVampire()).and(hasClan("Tremere"))
                                                    .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    View tremere = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int blood = tremere.optionalInteger(Attributes.BLOOD, 0);
                    if (blood < 1) {
                        return;
                    }
                    tremere.set(Attributes.BLOOD, blood - 1);
                    provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 1);
                    provider.set(Attributes.WASSERSCHLOSS_USED_THIS_TURN, true);
                }));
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
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_TO_UNCONTROLLED)
                .name("Wasserschloss Anif: Move Counters to Uncontrolled Tremere")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), inWindow(GameWindow.INFLUENCE_PHASE),
                        isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && player.uncontrolled().stream()
                                .anyMatch(v -> isVampire().and(hasClan("Tremere")).test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? player.uncontrolled().stream()
                                        .filter(v -> isVampire().and(hasClan("Tremere")).test(actionView.game(), v))
                                        .map(View::id)
                                        .toList()
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters <= 0) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    provider.set(Attributes.LOCKED, true);
                    provider.set(Attributes.COUNTERS, (String) null);
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + counters);
                }));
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
        return GameActionDefinitionBuilder.create(WASSERSCHLOSS_BURN)
                .name("Burn Wasserschloss Anif, Austria")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth((g, a) -> a.actingMinion()
                                .filter(m -> hasClan("Malkavian").test(g, m))
                                .isPresent() ? 1 : 0)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .ifPresent(loc -> {
                                    loc.moveTo(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(isMinion())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from a vampire with Oblivion
     * you control to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToPool() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_TO_POOL)
                .name("Powerbase: Munich: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(v -> v.isInPlay()
                                && player.id().equals(v.controllerId())
                                && isVampire().and(CardRequirements.hasDiscipline("obl")).test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> v.isInPlay()
                                            && pid.equals(v.controllerId())
                                            && isVampire().and(CardRequirements.hasDiscipline("obl"))
                                                    .test(actionView.game(), v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    View vampire = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
                    if (blood < 1) {
                        return;
                    }
                    provider.set(Attributes.LOCKED, true);
                    vampire.set(Attributes.BLOOD, blood - 1);
                    player.set(Attributes.POOL, player.pool() + 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * during your master phase, lock to move 1 blood from your pool to a ready
     * vampire with Oblivion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichToVampire() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_TO_VAMPIRE)
                .name("Powerbase: Munich: Move 1 Pool to Vampire")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        canPayPool(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.views().anyMatch(
                                v -> isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl")).test(game, v)
                                        && player.id().equals(v.controllerId())))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(actionView -> {
                            UUID pid = actionView.controllerId();
                            return actionView.game().views()
                                    .filter(v -> pid.equals(v.controllerId())
                                            && isReady().and(isVampire()).and(CardRequirements.hasDiscipline("obl"))
                                                    .test(actionView.game(), v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    if (!(actionView.controller() instanceof PlayerView player) || player.pool() < 1) {
                        return;
                    }
                    View vampire = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    provider.set(Attributes.LOCKED, true);
                    payPool(game, player, 1);
                    gainBloodCapped(vampire, 1);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Powerbase: Munich}:
     * Independent vampires can burn this location as a directed action that costs 1
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerbaseMunichBurn() {
        return GameActionDefinitionBuilder.create(POWERBASE_MUNICH_BURN)
                .name("Burn Powerbase: Munich")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .variableBloodCost((g, a) -> 1)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .ifPresent(loc -> {
                                    loc.moveTo(Region.ASH_HEAP);
                                    game.reconcile();
                                })))
                .assignable(allOf(isVampire(), hasSect(Sect.INDEPENDENT)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null);
    }

    /**
     * Applies {@code Cursed Abattoir}: after a zombie (ally or retainer) you
     * control is burned,
     * add 1 counter to your active uncontested {@code Cursed Abattoir}.
     *
     * @param game         current game instance
     * @param burned       the burned permanent or minion view
     * @param controllerId controller of the burned zombie at the time it was burned
     */
    public static void applyCursedAbattoirOnBurn(Game game, View burned, UUID controllerId) {
        if (game == null || burned == null || controllerId == null) {
            return;
        }
        boolean isZombie = burned.optionalCard()
                .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
        if (!isZombie) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && CARD_CURSED_ABATTOIR.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .forEach(abattoir -> abattoir.set(
                        Attributes.COUNTERS,
                        abattoir.optionalInteger(Attributes.COUNTERS, 0) + 1));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Cursed Abattoir}:
     * during a bleed action, burn 1 counter to give a zombie ally you control
     * {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder cursedAbattoirBleed() {
        return GameActionDefinitionBuilder.create(CURSED_ABATTOIR_BLEED)
                .name("Cursed Abattoir: +1 Bleed")
                .modifier(ActionEffectDefinition.modifier()
                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Cursed Abattoir"))
                .assignable(allOf(
                        isAlly(),
                        (game, subject) -> subject != null && subject.optionalCard()
                                .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                .orElse(false)))
                .usable(allOf(
                        isActingMinion(),
                        (game, subject) -> game != null && game.view().currentAction()
                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                .orElse(false)))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                        && subject != null
                        && provider.controllerId().equals(subject.controllerId()))
                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                    int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                    if (counters < 1) {
                        return;
                    }
                    int remaining = counters - 1;
                    provider.set(Attributes.COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                }));
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for {@code Fleshforge Chamber}:
     * during your master phase, put a ghoul (ally or retainer) from your hand on
     * this location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fleshforgeStore() {
        return GameActionDefinitionBuilder.create(FLESHFORGE_STORE)
                .name("Fleshforge Chamber: Store Ghoul from Hand")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.MASTER),
                        inWindow(GameWindow.MASTER_PHASE),
                        isActivePlayer(),
                        (game, subject) -> subject instanceof PlayerView player
                                && !eligibleFleshforgeCards(player).isEmpty()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && provider.controllerId().equals(subject.id()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 1)
                        .candidates(actionView -> actionView.controller() instanceof PlayerView player
                                ? eligibleFleshforgeCards(player)
                                : List.of())
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(chamber -> {
                    if (!(actionView.controller() instanceof PlayerView player)) {
                        return;
                    }
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_CARD);
                    CardView stored = game.getView(targetId, CardView.class);
                    stored.moveTo(Region.REMOVED);
                    stored.set(Attributes.ATTACHED_TO, chamber.id());
                    List<CardView> remaining = player.hand().stream()
                            .filter(c -> !c.id().equals(targetId))
                            .toList();
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    player.reconcile();
                }));
    }

    private static List<UUID> eligibleFleshforgeCards(PlayerView player) {
        return player.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Ghoul".equalsIgnoreCase(card.get(Card.SUBTYPE))
                                && ("Ally".equals(card.get(Card.TYPE)) || "Retainer".equals(card.get(Card.TYPE))))
                        .orElse(false))
                .map(View::id)
                .toList();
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
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(action, "ActionView is null");
        TraceContext context = TraceContext.of(game, "StandardGameActions.resolveDeepSongSuperiorAction")
                .argument("action", action)
                .enter();
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION)
                .or(() -> action.optionalId(Attributes.TARGET))
                .orElseThrow(() -> context.invalidArgument("Deep Song [ANI] requires target vampire").build());
        View targetVampire = game.getView(targetMinionId);
        context.require(() -> isVampire().test(game, targetVampire)
                && targetVampire.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !targetVampire.isContested(),
                "Target for Deep Song [ANI] must be an uncontested ready vampire");
        targetVampire.set(Attributes.LOCKED, true);
        CombatView.createFromAction(game, action, targetMinionId, action.actingMinionId(), false);
        context.leave();
    }

    /**
     * Creates the {@link GameActionDefinition} allowing a Tzimisce vampire that
     * landed a successful {@code Fiendish Tongue} bleed this turn to burn 1 blood
     * during {@link Phase#DISCARD} to unlock.
     *
     * @return the {@code Fiendish Tongue} discard-phase unlock definition
     */
    public static GameActionDefinition fiendishTongueUnlock() {
        return GameActionDefinitionBuilder.create(FIENDISH_TONGUE_UNLOCK)
                .name("Fiendish Tongue: Unlock")
                .use()
                .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                .usable((game, subject) -> game != null && subject != null
                        && game.view().phase() == Phase.DISCARD
                        && subject.controllerId().equals(game.view().activePlayerId())
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && subject.optionalBoolean(Attributes.LOCKED, false)
                        && subject.optionalBoolean(Attributes.FIENDISH_TONGUE_UNLOCK_READY, false)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .evaluate((game, actionView) -> actionView.subject().ifPresent(vamp -> {
                    payBlood(vamp, 1);
                    vamp.set(Attributes.LOCKED, false);
                    vamp.set(Attributes.FIENDISH_TONGUE_UNLOCK_READY, (String) null);
                }))
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Propaganda [PRE]} prompting the target Methuselah to lock one of
     * their ready, unlocked minions.
     *
     * @return the {@code Propaganda [PRE]} lock-minion definition
     */
    public static GameActionDefinition propagandaLockMinion() {
        return GameActionDefinitionBuilder.create(PROPAGANDA_LOCK_MINION)
                .name("Propaganda: Lock a Ready Unlocked Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(valueStr.trim());
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID choosingPlayerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> choosingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && isMinion().test(actionView.game(), v));
                })
                .evaluate((game, actionView) -> {
                    View minion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    minion.set(Attributes.LOCKED, true);
                    actionView.optionalId(Attributes.ACTION).ifPresent(parentId -> {
                        game.views()
                                .filter(v -> parentId.equals(v.id()))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .findFirst()
                                .ifPresent(parent -> parent.set(Attributes.PROPAGANDA_LOCK_DONE, true));
                        game.queue().push(Events.resolveAction(parentId));
                    });
                })
                .build();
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
        if (game == null || action == null) {
            return;
        }
        if (action.optionalBoolean(Attributes.PROPAGANDA_LOCK_DONE, false)) {
            return;
        }
        resolveBleedAction(game, action);
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty()) {
            return;
        }
        PlayerView target = targetOpt.get();
        boolean hasReadyUnlocked = game.views()
                .anyMatch(v -> target.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && isMinion().test(game, v));
        if (hasReadyUnlocked) {
            openFollowUpPrompt(game, PROPAGANDA_LOCK_MINION, target.id(), target.id(), action.id());
        }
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
        if (game == null || action == null) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        if (actorOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        View target = targetOpt.get();
        boolean stole = false;
        if (isVampire().test(game, target)) {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood > 0) {
                target.set(Attributes.BLOOD, blood - 1);
                stole = true;
            }
        } else if (isAlly().test(game, target)) {
            int life = target.optionalInteger(Attributes.LIFE, 0);
            if (life > 0) {
                int remaining = life - 1;
                target.set(Attributes.LIFE, remaining);
                stole = true;
                if (remaining <= 0) {
                    UUID ownerId = target.optionalId(Attributes.OWNER).orElse(null);
                    target.moveTo(Region.ASH_HEAP);
                    if (ownerId != null) {
                        PlayerView owner = resolvePlayerView(game, ownerId);
                        if (owner != null) {
                            owner.reconcile();
                        }
                    }
                }
            }
        }
        if (stole) {
            gainBloodCapped(actor, 1);
        }
        if (superior && !hasAttachedCard(actor, CARD_TIER_OF_SOULS)) {
            action.sourceCard().ifPresent(card -> {
                card.moveTo(Region.IN_PLAY);
                actor.attachView(card);
                game.checkContest(card);
                action.actingPlayer().ifPresent(PlayerView::reconcile);
            });
        }
    }

    /**
     * Validates that {@code TARGET_MINION} refers to a {@link Region#READY}
     * minion controlled by the acting player's prey with at least 1 blood or life.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> preyMinionWithBloodOrLifeTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            PlayerView actorPlayer = resolvePlayerView(actionView.game(), actionView.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null) {
                return false;
            }
            UUID preyId = actorPlayer.prey().id();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isPreyMinionWithBloodOrLife(actionView.game(), v, preyId));
        };
    }

    /**
     * Usability predicate checking whether the acting player's prey controls any
     * {@link Region#READY} minion with at least 1 blood or life.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreyMinionWithBloodOrLife() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            PlayerView actorPlayer = resolvePlayerView(game, subject.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null) {
                return false;
            }
            UUID preyId = actorPlayer.prey().id();
            return game.views().anyMatch(v -> isPreyMinionWithBloodOrLife(game, v, preyId));
        };
    }

    private static boolean isPreyMinionWithBloodOrLife(Game game, View v, UUID preyId) {
        if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        if (isVampire().test(game, v)) {
            return v.optionalInteger(Attributes.BLOOD, 0) > 0;
        }
        if (isAlly().test(game, v)) {
            return v.optionalInteger(Attributes.LIFE, 0) > 0;
        }
        return false;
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
        Objects.requireNonNull(cardId, "CardId is null");
        if (game == null || controllerId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Checks all {@link Region#IN_PLAY} {@code Augury of Doom} cards and burns any
     * whose controller's prey is ousted or controls zero vampires in torpor.
     *
     * @param game the current game instance, may be {@code null}
     */
    public static void checkAuguryOfDoom(Game game) {
        if (game == null) {
            return;
        }
        List<View> auguries = game.views()
                .filter(v -> v.isInPlay()
                        && CARD_AUGURY_OF_DOOM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        for (View augury : auguries) {
            UUID ctrlId = augury.optionalId(Attributes.CONTROLLER).orElse(null);
            PlayerView ctrl = ctrlId != null ? resolvePlayerView(game, ctrlId) : null;
            PlayerView prey = ctrl != null ? ctrl.prey() : null;
            boolean preyHasTorpor = prey != null && !prey.isOusted()
                    && game.views().anyMatch(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                            && isVampire().test(game, v));
            if (!preyHasTorpor) {
                UUID ownerId = augury.optionalId(Attributes.OWNER).orElse(null);
                augury.moveTo(Region.ASH_HEAP);
                if (ownerId != null) {
                    PlayerView owner = resolvePlayerView(game, ownerId);
                    if (owner != null) {
                        owner.reconcile();
                    }
                }
                if (ctrl != null && !ctrl.id().equals(ownerId)) {
                    ctrl.reconcile();
                }
            }
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Hunting the Beast [AUS]} allowing the acting player to add 2 blood
     * to a Salubri in their uncontrolled region.
     *
     * @return the {@code Hunting the Beast [AUS]} add-blood definition
     */
    public static GameActionDefinition huntingTheBeastAddBlood() {
        return GameActionDefinitionBuilder.create(HUNTING_THE_BEAST_ADD_BLOOD)
                .name("Hunting the Beast: Add 2 Blood to Uncontrolled Salubri")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(valueStr.trim());
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID playerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                    && hasClan("Salubri").test(actionView.game(), v));
                })
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 2);
                })
                .build();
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
        if (game == null || combat == null || parentAction == null) {
            return;
        }
        String cardId = parentAction.optionalString(Attributes.CARD_ID).orElse(null);
        if (cardId == null) {
            return;
        }
        View actingVamp = parentAction.actingMinion().orElse(null);
        View opposingVamp = parentAction.targetMinion().orElse(null);
        if (actingVamp == null || opposingVamp == null) {
            return;
        }
        boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
        boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;

        if (CARD_ABUSE_OF_POWER.equals(cardId)) {
            if (actingReady != opposingReady) {
                opposingVamp.optionalId(Attributes.CONTROLLER)
                        .map(id -> resolvePlayerView(game, id))
                        .filter(p -> !p.isOusted())
                        .ifPresent(oppCtrl -> payPool(game, oppCtrl, 1));
            }
        } else if (CARD_PILLARS_FALL.equals(cardId)) {
            if (!opposingReady && !hasAttachedCard(actingVamp, CARD_PILLARS_FALL)) {
                parentAction.sourceCard().ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    actingVamp.attachView(card);
                    game.checkContest(card);
                    parentAction.actingPlayer().ifPresent(PlayerView::reconcile);
                });
            }
        } else if (CARD_HUNTING_THE_BEAST.equals(cardId)
                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        parentAction.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
            if (actingReady && !opposingReady) {
                UUID actorPlayerId = parentAction.actingPlayerId();
                boolean hasUncontrolledSalubri = game.views()
                        .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                && hasClan("Salubri").test(game, v));
                if (hasUncontrolledSalubri) {
                    openFollowUpPrompt(game, HUNTING_THE_BEAST_ADD_BLOOD, actorPlayerId, actorPlayerId,
                            parentAction.id());
                }
            }
        }
    }

    /**
     * Applies superior {@code Phantasmagoria [PRE]}: when the attached minion is
     * blocked, it burns 1 blood or life before block resolution.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the blocked action view, may be {@code null}
     */
    public static void applyPhantasmagoriaOnBlocked(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        long count = actor.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && CARD_PHANTASMAGORIA.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                v.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                .count();
        for (int i = 0; i < count; i++) {
            if (isVampire().test(game, actor)) {
                int blood = actor.optionalInteger(Attributes.BLOOD, 0);
                if (blood > 0) {
                    actor.set(Attributes.BLOOD, blood - 1);
                }
            } else if (isAlly().test(game, actor)) {
                int life = actor.optionalInteger(Attributes.LIFE, 0);
                if (life > 0) {
                    int remaining = life - 1;
                    actor.set(Attributes.LIFE, remaining);
                    if (remaining <= 0) {
                        UUID ownerId = actor.optionalId(Attributes.OWNER).orElse(null);
                        actor.moveTo(Region.ASH_HEAP);
                        if (ownerId != null) {
                            PlayerView owner = resolvePlayerView(game, ownerId);
                            if (owner != null) {
                                owner.reconcile();
                            }
                        }
                        break;
                    }
                }
            }
        }
    }

    /**
     * Validates that {@code TARGET_MINION} refers to any uncontested
     * {@link Region#READY} minion (used by {@code Phantasmagoria}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> attachToAnyMinionTargetValidator() {
        return minionTargetValidator(isReady());
    }

    /**
     * Usability predicate checking whether any uncontested {@link Region#READY}
     * minion exists in play.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAnyReadyMinion() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && isMinion().test(game, v));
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
        if (game == null || action == null) {
            return;
        }
        Optional<View> cardOpt = action.sourceCard();
        Optional<View> targetOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        if (cardOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View target = targetOpt.get();
        card.setEffectLevel(superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
    }

    private static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId) {
        openFollowUpPrompt(game, gameActionId, controllerId, subjectId, parentActionId, Map.of());
    }

    private static void openFollowUpPrompt(
            Game game,
            String gameActionId,
            UUID controllerId,
            UUID subjectId,
            UUID parentActionId,
            Map<String, String> extraAttributes) {
        UUID actionEntityId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(actionEntityId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, controllerId)
                .attribute(Attributes.CONTROLLER, controllerId)
                .attribute(Attributes.GAME_ACTION_ID, gameActionId)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0")
                .attribute(Attributes.SUBJECT, subjectId.toString());
        if (parentActionId != null) {
            builder.attribute(Attributes.ACTION, parentActionId.toString());
        }
        if (extraAttributes != null) {
            extraAttributes.forEach(builder::attribute);
        }
        game.registerEntity(builder.build());
        game.view().set(Attributes.GAME_ACTION, actionEntityId);
        game.getView(actionEntityId, GameActionView.class).initGameAction();
        game.reconcile();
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
        if (game == null || action == null) {
            return;
        }
        Optional<View> cardOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (cardOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = cardOpt.get();
        View actor = actorOpt.get();
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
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
        Objects.requireNonNull(cardId, "CardId is null");
        Objects.requireNonNull(city, "City is null");
        return GameActionDefinitionBuilder.create("fee_stake_burn:" + cardId)
                .name("Burn Fee Stake: " + city)
                .political(ReferendumDefinition.builder()
                        .id("fee_stake_burn:" + cardId)
                        .resolvePassed((game, referendum) -> game.views()
                                .filter(v -> v.isInPlay()
                                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .findFirst()
                                .ifPresent(target -> {
                                    UUID ownerId = target.optionalId(Attributes.OWNER).orElse(null);
                                    UUID ctrlId = target.optionalId(Attributes.CONTROLLER).orElse(null);
                                    target.moveTo(Region.ASH_HEAP);
                                    if (ownerId != null) {
                                        PlayerView owner = resolvePlayerView(game, ownerId);
                                        if (owner != null) {
                                            owner.reconcile();
                                        }
                                    }
                                    if (ctrlId != null && !ctrlId.equals(ownerId)) {
                                        PlayerView ctrl = resolvePlayerView(game, ctrlId);
                                        if (ctrl != null) {
                                            ctrl.reconcile();
                                        }
                                    }
                                })))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && cardId.equals(provider.optionalString(Attributes.CARD_ID).orElse(null)));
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
        if (minion == null || placingPlayerId == null || amount <= 0) {
            return;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        map.merge(placingPlayerId, amount, Integer::sum);
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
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
        if (minion == null || placingPlayerId == null) {
            return 0;
        }
        return parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""))
                .getOrDefault(placingPlayerId, 0);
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
        if (minion == null || placingPlayerId == null || amount <= 0) {
            return false;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        int current = map.getOrDefault(placingPlayerId, 0);
        if (current < amount) {
            return false;
        }
        int remaining = current - amount;
        if (remaining <= 0) {
            map.remove(placingPlayerId);
        } else {
            map.put(placingPlayerId, remaining);
        }
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
        return true;
    }

    private static Map<UUID, Integer> parsePlayerCountMap(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            int sep = trimmed.indexOf(':');
            if (sep <= 0 || sep >= trimmed.length() - 1) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed.substring(0, sep));
                int val = Integer.parseInt(trimmed.substring(sep + 1));
                if (val > 0) {
                    result.put(id, val);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code The Platinum Protocol [pro]} prompting the acting player to put 1
     * corruption counter on a minion controlled by the target Methuselah.
     *
     * @return the {@code The Platinum Protocol [pro]} corruption definition
     */
    public static GameActionDefinition platinumProtocolCorrupt() {
        return GameActionDefinitionBuilder.create(PLATINUM_PROTOCOL_CORRUPT)
                .name("The Platinum Protocol: Place Corruption Counter")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(valueStr.trim());
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID targetPlayerId = parentActionTargetPlayerId(actionView);
                    if (targetPlayerId == null) {
                        return false;
                    }
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && isMinion().test(actionView.game(), v));
                })
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    addCorruptionCounter(target, actionView.controllerId(), 1);
                    finishParentFollowUp(game, actionView);
                })
                .build();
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (!withPro || dealt <= 0) {
            return;
        }
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (targetOpt.isEmpty()) {
            return;
        }
        UUID targetPlayerId = targetOpt.get().id();
        boolean hasReadyMinion = game.views()
                .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isMinion().test(game, v));
        if (hasReadyMinion) {
            openFollowUpPrompt(game, PLATINUM_PROTOCOL_CORRUPT,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [obf]} prompting the acting player to lock a ready
     * unlocked minion controlled by the target Methuselah.
     *
     * @return the {@code Break the Bonds [obf]} lock-minion definition
     */
    public static GameActionDefinition breakTheBondsLock() {
        return GameActionDefinitionBuilder.create(BREAK_THE_BONDS_LOCK)
                .name("Break the Bonds: Lock Target Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(valueStr.trim());
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID targetPlayerId = parentActionTargetPlayerId(actionView);
                    if (targetPlayerId == null) {
                        return false;
                    }
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && isMinion().test(actionView.game(), v));
                })
                .evaluate((game, actionView) -> {
                    View minion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    minion.set(Attributes.LOCKED, true);
                    Optional<ActionView> parentOpt = resolveParentAction(game, actionView);
                    if (parentOpt.isPresent()
                            && parentOpt.get().optionalBoolean(Attributes.PENDING_BREAK_BONDS_BLOOD, false)) {
                        parentOpt.get().set(Attributes.PENDING_BREAK_BONDS_BLOOD, (String) null);
                        UUID actorPlayerId = actionView.controllerId();
                        boolean hasUncontrolled = game.views()
                                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && isVampire().test(game, v));
                        if (hasUncontrolled) {
                            openFollowUpPrompt(game, BREAK_THE_BONDS_BLOOD,
                                    actorPlayerId, actorPlayerId, parentOpt.get().id());
                            return;
                        }
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Break the Bonds [pre]} prompting the acting player to add 1 blood to
     * a vampire in their uncontrolled region.
     *
     * @return the {@code Break the Bonds [pre]} add-blood definition
     */
    public static GameActionDefinition breakTheBondsBlood() {
        return GameActionDefinitionBuilder.create(BREAK_THE_BONDS_BLOOD)
                .name("Break the Bonds: Add 1 Blood to Uncontrolled Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_CARD, uncontrolledVampireTargetValidator((g, v) -> true))
                .evaluate((game, actionView) -> {
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                    finishParentFollowUp(game, actionView);
                })
                .build();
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        UUID actorPlayerId = action.actingPlayerId();
        boolean canLock = withObf && action.targetPlayer().filter(p -> !p.isOusted())
                .map(tp -> game.views().anyMatch(v -> tp.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && isMinion().test(game, v)))
                .orElse(false);
        boolean canAddBlood = withPre && game.views()
                .anyMatch(v -> actorPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v));
        if (canLock) {
            if (canAddBlood) {
                action.set(Attributes.PENDING_BREAK_BONDS_BLOOD, true);
            }
            openFollowUpPrompt(game, BREAK_THE_BONDS_LOCK, actorPlayerId, actorPlayerId, action.id());
        } else if (canAddBlood) {
            openFollowUpPrompt(game, BREAK_THE_BONDS_BLOOD, actorPlayerId, actorPlayerId, action.id());
        }
    }

    /**
     * Resolves {@code Touch of Valeren}: restores up to 3 blood/life to
     * {@code TARGET_MINION}, capped at capacity (vampire) or starting life (ally).
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveTouchOfValerenAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .ifPresent(target -> {
                    if (isVampire().test(game, target)) {
                        gainBloodCapped(target, 3);
                    } else if (isAlly().test(game, target)) {
                        int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                        int startingLife = target.optionalString(Attributes.CARD_ID)
                                .map(game.cards()::byId)
                                .map(card -> CardCostCalculator.parsePrintedCost(card, Card.LIFE))
                                .filter(life -> life > 0)
                                .orElse(currentLife);
                        int newLife = Math.min(startingLife, currentLife + 3);
                        if (newLife > currentLife) {
                            target.set(Attributes.LIFE, newLife);
                        }
                    }
                });
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Shroud of Decay [obl]} prompting the target Methuselah to discard
     * up to 2 cards of their choice from hand.
     *
     * @return the {@code Shroud of Decay [obl]} discard definition
     */
    public static GameActionDefinition shroudOfDecayDiscard() {
        return GameActionDefinitionBuilder.create(SHROUD_OF_DECAY_DISCARD)
                .name("Shroud of Decay: Discard Card from Hand")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(valueStr.trim());
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID playerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND);
                })
                .evaluate((game, actionView) -> {
                    View card = game.getView(actionView.mandatoryId(Attributes.TARGET_CARD));
                    card.moveTo(Region.ASH_HEAP);
                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                    if (player != null) {
                        player.reconcile();
                    }
                    int remaining = actionView.optionalInteger(Attributes.SHROUD_DISCARD_REMAINING, 1) - 1;
                    Optional<ActionView> parentOpt = resolveParentAction(game, actionView);
                    if (remaining > 0 && player != null && !player.hand().isEmpty() && parentOpt.isPresent()) {
                        openFollowUpPrompt(game, SHROUD_OF_DECAY_DISCARD, player.id(), player.id(),
                                parentOpt.get().id(),
                                Map.of(Attributes.SHROUD_DISCARD_REMAINING, Integer.toString(remaining)));
                    } else {
                        finishParentFollowUp(game, actionView);
                    }
                })
                .build();
    }

    /**
     * ({@code > 0}), prompts the target Methuselah to discard up to 2 cards from
     * hand.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecayInferior(Game game, ActionView action) {
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        action.targetPlayer()
                .filter(p -> !p.isOusted() && !p.hand().isEmpty())
                .ifPresent(target -> {
                    int toDiscard = Math.min(2, target.hand().size());
                    openFollowUpPrompt(game, SHROUD_OF_DECAY_DISCARD, target.id(), target.id(),
                            action.id(), Map.of(Attributes.SHROUD_DISCARD_REMAINING, Integer.toString(toDiscard)));
                });
    }

    /**
     * Usability predicate checking whether the acting player's prey has at least
     * 7 cards in their {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasPreySevenAshHeapCards() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            PlayerView actorPlayer = resolvePlayerView(game, subject.controllerId());
            if (actorPlayer == null || actorPlayer.prey() == null || actorPlayer.prey().isOusted()) {
                return false;
            }
            return actorPlayer.prey().ashHeap().size() >= 7;
        };
    }

    /**
     * Resolves {@code Shroud of Decay [OBL]}: removes 7 cards from the acting
     * player's prey's ash heap from the game and burns 3 of the prey's pool.
     *
     * @param game   the current game instance, may be {@code null}
     * @param action the ongoing action view, may be {@code null}
     */
    public static void resolveShroudOfDecaySuperior(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        Optional<PlayerView> preyOpt = action.actingPlayer()
                .map(PlayerView::prey)
                .filter(p -> !p.isOusted());
        if (preyOpt.isEmpty()) {
            return;
        }
        PlayerView prey = preyOpt.get();
        List<CardView> ashCards = List.copyOf(prey.ashHeap());
        if (ashCards.size() < 7) {
            return;
        }
        for (int i = 0; i < 7; i++) {
            ashCards.get(i).moveTo(Region.REMOVED);
        }
        prey.reconcile();
        payPool(game, prey, 3);
    }

    /**
     * Creates the internal follow-up {@link GameActionDefinition} for
     * {@code Enthrall [OBF]/[PRE]} allowing the acting player to optionally burn
     * 1 blood from the acting vampire to draw 1 card from their crypt.
     *
     * @return the {@code Enthrall} crypt-draw choice definition
     */
    public static GameActionDefinition enthrallDrawCrypt() {
        return GameActionDefinitionBuilder.create(ENTHRALL_DRAW_CRYPT)
                .name("Enthrall: Burn 1 Blood to Draw from Crypt")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(
                        OptionChoiceArgument.builder(Attributes.ENTHRALL_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(actionView -> List.of(
                                        new ArgumentPromptSpec.OptionItem("YES", "Burn 1 blood to draw 1 crypt card"),
                                        new ArgumentPromptSpec.OptionItem("NO", "Decline")))
                                .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.ENTHRALL_CHOICE);
                    if ("YES".equalsIgnoreCase(choice)) {
                        resolveParentAction(game, actionView)
                                .flatMap(ActionView::actingMinion)
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(v -> {
                                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                                    if (player != null && !player.crypt().isEmpty()) {
                                        payBlood(v, 1);
                                        CardView topCrypt = player.crypt().getFirst();
                                        topCrypt.moveTo(Region.UNCONTROLLED);
                                        player.reconcile();
                                    }
                                });
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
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
        if (game == null || action == null || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        int dealt = resolveBleedAction(game, action);
        if (dealt <= 0) {
            return;
        }
        boolean canBurn = action.actingMinion()
                .map(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .orElse(false);
        boolean hasCrypt = action.actingPlayer()
                .map(p -> !p.crypt().isEmpty())
                .orElse(false);
        if (canBurn && hasCrypt) {
            openFollowUpPrompt(game, ENTHRALL_DRAW_CRYPT,
                    action.actingPlayerId(), action.actingPlayerId(), action.id());
        }
    }

    /**
     * Validates that {@code TARGET_CARD} refers to an Ally card in any player's
     * {@link Region#ASH_HEAP} (used by {@code Putrescent Sustenance}).
     *
     * @return argument validator predicate for {@link Attributes#TARGET_CARD}
     */
    public static BiPredicate<GameActionView, String> allyInAnyAshHeapTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> isAllyInAshHeap(actionView.game(), v));
        };
    }

    /**
     * Usability predicate checking whether any Ally card exists in any player's
     * {@link Region#ASH_HEAP}.
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasAllyInAnyAshHeap() {
        return (game, subject) -> game != null && game.views().anyMatch(v -> isAllyInAshHeap(game, v));
    }

    private static boolean isAllyInAshHeap(Game game, View view) {
        if (view.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        return view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Ally".equals(card.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Validates that {@code TARGET_MINION} for {@code Putrescent Sustenance}
     * refers to either the acting vampire or a {@link Region#READY} Zombie ally
     * controlled by the acting player.
     *
     * @return argument validator predicate for {@link Attributes#TARGET_MINION}
     */
    public static BiPredicate<GameActionView, String> putrescentBeneficiaryTargetValidator() {
        return (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            if (Optional.of(targetId).equals(actionView.subjectId())) {
                return true;
            }
            UUID controllerId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> v.region() == Region.READY
                            && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isAlly().test(actionView.game(), v)
                            && v.optionalCard()
                                    .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                    .orElse(false));
        };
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
        if (game == null || action == null || amount <= 0) {
            return;
        }
        Optional<View> ashAllyOpt = action.optionalId(Attributes.TARGET_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        Optional<View> beneficiaryOpt = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .or(action::actingMinion);
        if (ashAllyOpt.isEmpty() || beneficiaryOpt.isEmpty()) {
            return;
        }
        View ashAlly = ashAllyOpt.get();
        UUID ownerId = ashAlly.optionalId(Attributes.OWNER).orElse(null);
        ashAlly.moveTo(Region.REMOVED);
        if (ownerId != null) {
            PlayerView owner = resolvePlayerView(game, ownerId);
            if (owner != null) {
                owner.reconcile();
            }
        }
        View beneficiary = beneficiaryOpt.get();
        if (isVampire().test(game, beneficiary)) {
            gainBloodCapped(beneficiary, amount);
        } else if (isAlly().test(game, beneficiary)) {
            beneficiary.set(Attributes.LIFE, beneficiary.optionalInteger(Attributes.LIFE, 0) + amount);
        }
    }

    private static Optional<ActionView> resolveParentAction(Game game, GameActionView followUp) {
        return followUp.optionalId(Attributes.ACTION)
                .flatMap(parentId -> game.views()
                        .filter(v -> parentId.equals(v.id()))
                        .filter(ActionView.class::isInstance)
                        .map(ActionView.class::cast)
                        .findFirst());
    }

    private static UUID parentActionTargetPlayerId(GameActionView followUp) {
        return resolveParentAction(followUp.game(), followUp)
                .flatMap(ActionView::targetPlayer)
                .map(View::id)
                .orElse(null);
    }

    private static void finishParentFollowUp(Game game, GameActionView followUp) {
        followUp.optionalId(Attributes.ACTION).ifPresent(parentId -> {
            resolveParentAction(game, followUp)
                    .ifPresent(parent -> parent.set(Attributes.FOLLOWUP_DONE, true));
            game.queue().push(Events.resolveAction(parentId));
        });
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
        return GameActionDefinitionBuilder.create(BLOCK_COST_DECISION)
                .name("Pay Block Attempt Cost or Withdraw")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.BLOCK_COST_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> {
                            ActionView parent = resolveParentAction(actionView.game(), actionView).orElse(null);
                            View blocker = actionView.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(id -> actionView.game().views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                            List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                            if (parent != null && blocker != null
                                    && parent.canMinionPayBlockAttemptCost(blocker, costSpec)) {
                                items.add(new ArgumentPromptSpec.OptionItem("PAY", "Pay block attempt cost"));
                            }
                            items.add(new ArgumentPromptSpec.OptionItem("WITHDRAW", "Withdraw block attempt"));
                            return items;
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.BLOCK_COST_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView).orElse(null);
                    View blocker = actionView.optionalId(Attributes.TARGET_MINION)
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .orElse(null);
                    String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                    if (parent == null) {
                        return;
                    }
                    if ("PAY".equalsIgnoreCase(choice) && blocker != null
                            && parent.canMinionPayBlockAttemptCost(blocker, costSpec)) {
                        parent.payBlockAttemptCost(blocker, costSpec);
                    } else {
                        parent.withdrawBlockForUnpaidCost();
                    }
                })
                .build();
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
        if (game == null || action == null || costSpec == null || costSpec.isBlank()) {
            return;
        }
        action.addBlockAttemptCost(costSpec);
        if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
            action.blockingMinion().ifPresent(blocker -> {
                if (action.doesCostSpecApplyTo(blocker, costSpec)) {
                    UUID controllerId = action.currentBlockingPlayerId()
                            .or(() -> blocker.optionalId(Attributes.CONTROLLER))
                            .orElse(action.actingPlayerId());
                    openFollowUpPrompt(game, BLOCK_COST_DECISION, controllerId, controllerId, action.id(),
                            Map.of(Attributes.TARGET_MINION, blocker.id().toString(),
                                    Attributes.BLOCK_ATTEMPT_COSTS, costSpec));
                }
            });
        }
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
        return GameActionDefinitionBuilder.create(DAWN_OPERATION_DECISION)
                .name("Dawn Operation: Cancel Block Attempt or Continue")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.DAWN_OPERATION_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL_BLOCK", "Cancel block attempt"),
                                new ArgumentPromptSpec.OptionItem("CONTINUE", "Continue blocking")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.DAWN_OPERATION_CHOICE);
                    if ("CANCEL_BLOCK".equalsIgnoreCase(choice)) {
                        resolveParentAction(game, actionView)
                                .ifPresent(ActionView::withdrawBlockForUnpaidCost);
                    }
                })
                .build();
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
        return GameActionDefinitionBuilder.create(TRUE_LOVES_FACE_CANCEL)
                .name("True Love's Face: Burn 1 Pool to Cancel")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        canPayPool(1),
                        (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            boolean isTrueLovesFaceSup = game.view().currentGameAction()
                                    .map(ga -> "102041_2".equals(ga.definition().id()))
                                    .orElse(false);
                            boolean isBlockingController = game.view().currentAction()
                                    .flatMap(ActionView::currentBlockingPlayerId)
                                    .map(subject.id()::equals)
                                    .orElse(false);
                            return isTrueLovesFaceSup && isBlockingController;
                        }))
                .evaluate((game, actionView) -> {
                    PlayerView player = resolvePlayerView(game, actionView.controllerId());
                    if (player != null) {
                        payPool(game, player, 1);
                    }
                    actionView.cancelParent();
                })
                .build();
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
        if (game == null || action == null) {
            return;
        }
        action.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true);
        if (allowCancel && action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
            action.blockingMinion()
                    .filter(blocker -> isVampire().test(game, blocker))
                    .ifPresent(blocker -> {
                        UUID controllerId = action.currentBlockingPlayerId()
                                .or(() -> blocker.optionalId(Attributes.CONTROLLER))
                                .orElse(action.actingPlayerId());
                        openFollowUpPrompt(game, DAWN_OPERATION_DECISION, controllerId, controllerId, action.id());
                    });
        }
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
        return GameActionDefinitionBuilder.create(FEVER_PITCH_ATTACH_DECISION)
                .name("Fever Pitch: Attach to Acting Vampire")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.FEVER_PITCH_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("YES", "Put Fever Pitch on this vampire"),
                                new ArgumentPromptSpec.OptionItem("NO", "Decline (burn to ash heap)")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.FEVER_PITCH_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView).orElse(null);
                    if ("YES".equalsIgnoreCase(choice) && parent != null) {
                        View card = actionView.optionalId(Attributes.SOURCE_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .orElse(null);
                        View actor = parent.actingMinion().orElse(null);
                        if (card != null && actor != null && actor.isInPlay() && !actor.isContested()) {
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            parent.actingPlayer().ifPresent(PlayerView::reconcile);
                        }
                    }
                    if (parent != null) {
                        parent.set(Attributes.FOLLOWUP_DONE, true);
                        game.queue().push(Events.resolveAction(parent.id()));
                    }
                })
                .build();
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
        if (game == null || action == null || effects == null
                || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)
                || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) < 1) {
            return false;
        }
        View actor = action.actingMinion().orElse(null);
        if (actor == null || !actor.isInPlay() || actor.isContested()) {
            return false;
        }
        boolean alreadyHasFeverPitch = actor.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "102321".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (alreadyHasFeverPitch) {
            return false;
        }
        ActionEffectView fpEffect = effects.stream()
                .filter(e -> "102321".equals(e.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(e -> Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        || "102321_2".equals(e.actionEffectDefinitionId()))
                .findFirst()
                .orElse(null);
        if (fpEffect == null) {
            return false;
        }
        UUID sourceCardId = fpEffect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (sourceCardId == null) {
            return false;
        }
        openFollowUpPrompt(game, FEVER_PITCH_ATTACH_DECISION, action.actingPlayerId(), action.actingPlayerId(),
                action.id(), Map.of(Attributes.SOURCE_CARD, sourceCardId.toString()));
        return true;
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
        if (game == null || action == null || effect == null) {
            return;
        }
        action.set(Attributes.SPYING_MISSION_DIVERTED, true);
        UUID targetPlayerId = action.targetPlayerId().orElse(null);
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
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
        if (game == null || action == null || effect == null) {
            return;
        }
        game.view().set(Attributes.LOUP_PLAYED_THIS_TURN, true);
        PlayerView controller = action.actingPlayer().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (controller != null && card != null) {
            card.moveTo(Region.IN_PLAY);
            controller.attachView(card);
            game.checkContest(card);
            controller.reconcile();
        }
    }

    /**
     * Burns all in-play {@code Loup} cards to their owners' ash heaps (at end of
     * turn
     * or after a Toreador performs a successful action).
     *
     * @param game the current game instance
     */
    public static void burnAllInPlayLoups(Game game) {
        if (game == null) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay() && "102273".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(loup -> burnPermanentToAshHeap(game, loup));
    }

    /**
     * Burns all in-play {@code Loup} cards if {@code action}'s acting minion is a
     * Toreador.
     *
     * @param game   the current game instance
     * @param action the successful action view
     */
    public static void burnLoupOnSuccessfulToreadorAction(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        boolean isToreador = action.actingMinion()
                .map(actor -> CardRequirements.hasClan("Toreador").test(game, actor))
                .orElse(false);
        if (isToreador) {
            burnAllInPlayLoups(game);
        }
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
        if (game == null || action == null || effect == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        UUID targetPlayerId = action.targetPlayerId().orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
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
        if (game == null || action == null || effect == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .orElse(null);
        if (actor != null && card != null) {
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().ifPresent(PlayerView::reconcile);
        }
    }

    /**
     * Burns any in-play {@code Shadow Cloak} controlled by {@code playerId} during
     * their Unlock phase.
     *
     * @param game     the current game instance
     * @param playerId the unlocking player UUID
     */
    public static void burnShadowCloaksForPlayer(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "102281".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(cloak -> burnPermanentToAshHeap(game, cloak));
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
        if (game == null || action == null || effect == null) {
            return;
        }
        View hedonismVamp = effect.subject().orElse(null);
        View blocker = action.blockingMinion().orElse(null);
        if (hedonismVamp != null) {
            hedonismVamp.set(Attributes.LOCKED, true);
        }
        if (blocker != null) {
            blocker.set(Attributes.LOCKED, true);
        }
        if (queueCombat && hedonismVamp != null && blocker != null) {
            game.view().set(Attributes.QUEUED_COMBAT_ACTING, hedonismVamp.id());
            game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, blocker.id());
        }
        action.failCurrentBlock();
    }

    /**
     * Starts a standalone combat queued by {@code Hedonism [for]/[pre]} if present
     * and both
     * combatants are still ready and uncontested.
     *
     * @param game the current game instance
     */
    public static void launchQueuedCombatIfPresent(Game game) {
        if (game == null || game.view().currentCombatId().isPresent()) {
            return;
        }
        UUID actingId = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID defendingId = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
        if (actingId == null || defendingId == null) {
            return;
        }
        boolean actingReady = game.views().anyMatch(v -> actingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        boolean defendingReady = game.views().anyMatch(v -> defendingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        if (actingReady && defendingReady) {
            CombatView.createStandalone(game, actingId, defendingId);
        }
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
        if (game == null || action == null) {
            return;
        }
        action.actingMinion().ifPresent(actor -> payBlood(actor, 1));
        action.continueAfterBlock();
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
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && v.optionalBoolean(Attributes.LOCKED, false)
                                && isVampire().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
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
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && isVampire().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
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
        if (game == null || action == null || effects == null) {
            return;
        }
        boolean lockFailedBlockers = effects.stream().anyMatch(e -> "100687"
                .equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                && (Attributes.EFFECT_LEVEL_SUPERIOR.equals(e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        || "100687_2".equals(e.actionEffectDefinitionId())));
        if (lockFailedBlockers) {
            UUID currentBlockerId = action.blockingMinionId().orElse(null);
            for (UUID failedId : action.attemptedBlockerIds()) {
                if (failedId.equals(currentBlockerId)) {
                    continue;
                }
                game.views()
                        .filter(v -> failedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                        .findFirst()
                        .ifPresent(v -> v.set(Attributes.LOCKED, true));
            }
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting a Sabbat vampire in the
     * acting
     * player's uncontrolled region for {@code Magnetic Authority [dom]/[pot]}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument magneticAuthorityTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> {
                    UUID ctrlId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                    && isVampire().test(actionView.game(), v)
                                    && hasSect(Sect.SABBAT).test(actionView.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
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
        if (game == null || action == null || effect == null) {
            return;
        }
        UUID ctrlId = action.actingPlayerId();
        if (!superior) {
            effect.optionalId(Attributes.TARGET_MINION)
                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                            && isVampire().test(game, v)
                            && hasSect(Sect.SABBAT).test(game, v))
                    .ifPresent(v -> gainBlood(v, 2));
            return;
        }
        game.views()
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v)
                        && hasSect(Sect.SABBAT).test(game, v))
                .toList()
                .forEach(v -> gainBlood(v, 1));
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
        if (game == null || referendum == null) {
            return;
        }
        Set<UUID> anarchControllers = new LinkedHashSet<>();
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && isVampire().test(game, v)
                        && hasSect(Sect.ANARCH).test(game, v))
                .toList()
                .forEach(anarch -> {
                    gainBloodCapped(anarch, 1);
                    anarch.optionalId(Attributes.CONTROLLER).ifPresent(anarchControllers::add);
                });
        for (UUID ctrlId : anarchControllers) {
            PlayerView ctrl = resolvePlayerView(game, ctrlId);
            if (ctrl != null && !ctrl.isOusted()) {
                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
            }
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting a {@link Region#READY}
     * Sabbat vampire with capacity 7 or more for {@code Cardinal Benediction}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument cardinalBenedictionTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && isVampire().test(actionView.game(), v)
                                && hasSect(Sect.SABBAT).test(actionView.game(), v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() >= 7)
                        .map(View::id)
                        .toList())
                .build();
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
        if (game == null || referendum == null) {
            return;
        }
        Optional<View> targetOpt = referendum.targetMinion();
        if (targetOpt.isEmpty()) {
            return;
        }
        Optional<View> cardOpt = referendum.optionalId(Attributes.SOURCE_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                .or(() -> referendum.optionalId(Attributes.ACTION)
                        .flatMap(aid -> game.views()
                                .filter(v -> aid.equals(v.id()))
                                .filter(ActionView.class::isInstance)
                                .map(ActionView.class::cast)
                                .findFirst())
                        .flatMap(ActionView::sourceCard));
        cardOpt.ifPresent(card -> {
            View target = targetOpt.get();
            List<View> previousTitleCards = target.attachedViews().stream()
                    .filter(attached -> !attached.id().equals(card.id()))
                    .filter(attached -> attached.optionalCard()
                            .map(c -> c.attributeEffects().stream()
                                    .anyMatch(e -> Attributes.TITLE.equals(e.attribute())))
                            .orElse(false))
                    .toList();
            for (View previousTitleCard : previousTitleCards) {
                burnPermanentToAshHeap(game, previousTitleCard);
            }
            card.moveTo(Region.IN_PLAY);
            target.attachView(card);
            game.checkContest(card);
            referendum.callingPlayer().ifPresent(PlayerView::reconcile);
        });
    }

    /**
     * Creates a {@link GameActionArgument} selecting any {@link Region#IN_PLAY}
     * location permanent (used by {@code Disputed Territory}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument anyInPlayLocationTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> CardRequirements.isLocationPermanent().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Creates a {@link GameActionArgument} selecting any active (non-ousted)
     * Methuselah (used by {@code Disputed Territory}).
     *
     * @param argumentName target attribute name, must not be null
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument anyActivePlayerTargetArgument(String argumentName) {
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> activePlayers(actionView.game()).stream()
                        .map(PlayerView::id)
                        .toList())
                .build();
    }

    /**
     * Resolves a passed {@code Disputed Territory} referendum: transfers control
     * of the chosen location permanent to the chosen Methuselah.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveDisputedTerritory(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return;
        }
        Optional<View> locOpt = referendum.optionalId(Attributes.TARGET_CARD)
                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst());
        Optional<PlayerView> playerOpt = referendum.targetPlayer().filter(p -> !p.isOusted());
        if (locOpt.isPresent() && playerOpt.isPresent()) {
            transferPermanentControl(game, locOpt.get(), playerOpt.get());
        }
    }

    /**
     * Resolves a passed {@code Domain Challenge} referendum: each active
     * Methuselah burns 1 pool for each locked ready minion they control.
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveDomainChallenge(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return;
        }
        for (PlayerView player : activePlayers(game)) {
            int lockedCount = (int) game.views()
                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isContested()
                            && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && v.optionalBoolean(Attributes.LOCKED, false)
                            && isMinion().test(game, v))
                    .count();
            if (lockedCount > 0) {
                payPool(game, player, lockedCount);
            }
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting {@code X >= 0} ready
     * unlocked Anarchs controlled by the calling player for
     * {@code Revolutionary Council} ({@code "NONE"} or blank for {@code X = 0}).
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAnarchsArgument() {
        return GameActionArgument.validator(Attributes.TARGET_MINIONS, (actionView, valueStr) -> {
            if (actionView == null || valueStr == null) {
                return false;
            }
            String trimmed = valueStr.trim();
            if (trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed)) {
                return true;
            }
            List<UUID> ids = parseDistinctUuids(trimmed);
            if (ids.isEmpty()) {
                return false;
            }
            UUID ctrlId = actionView.controllerId();
            return ids.stream().allMatch(id -> actionView.game().views()
                    .filter(v -> id.equals(v.id()))
                    .anyMatch(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.optionalBoolean(Attributes.LOCKED, false)
                            && isVampire().test(actionView.game(), v)
                            && hasSect(Sect.ANARCH).test(actionView.game(), v)));
        });
    }

    /**
     * Creates the {@link GameActionArgument} allocating {@code 2X} points among
     * Methuselahs, locations, and equipment for {@code Revolutionary Council}
     * ({@code "NONE"} or blank when {@code X = 0}).
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAllocationsArgument() {
        return GameActionArgument.validator(Attributes.ALLOCATIONS, (actionView, valueStr) -> {
            if (actionView == null || valueStr == null) {
                return false;
            }
            String anarchRaw = actionView.optionalString(Attributes.TARGET_MINIONS).orElse("").trim();
            int x = (anarchRaw.isEmpty() || "NONE".equalsIgnoreCase(anarchRaw))
                    ? 0
                    : parseDistinctUuids(anarchRaw).size();
            String trimmed = valueStr.trim();
            if (x == 0) {
                return trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed);
            }
            if (trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed)) {
                return false;
            }
            Map<UUID, Integer> allocations;
            try {
                allocations = parseAllocations(trimmed);
            } catch (IllegalArgumentException e) {
                return false;
            }
            int total = allocations.values().stream().mapToInt(Integer::intValue).sum();
            if (total != 2 * x) {
                return false;
            }
            Game game = actionView.game();
            return allocations.keySet().stream().allMatch(targetId -> game.views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> (v instanceof PlayerView p && !p.isOusted())
                            || CardRequirements.isLocationPermanent().test(game, v)
                            || isInPlayEquipment(game, v)));
        });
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
        if (game == null || referendum == null) {
            return;
        }
        String anarchRaw = referendum.optionalString(Attributes.TARGET_MINIONS).orElse("").trim();
        if (!anarchRaw.isEmpty() && !"NONE".equalsIgnoreCase(anarchRaw)) {
            parseDistinctUuids(anarchRaw).forEach(id -> game.views()
                    .filter(v -> id.equals(v.id()))
                    .findFirst()
                    .ifPresent(v -> v.set(Attributes.LOCKED, true)));
        }
        String allocRaw = referendum.allocationsRaw().orElse("").trim();
        if (allocRaw.isEmpty() || "NONE".equalsIgnoreCase(allocRaw)) {
            return;
        }
        Map<UUID, Integer> allocations = parseAllocations(allocRaw);
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            UUID targetId = entry.getKey();
            int pts = entry.getValue();
            game.views().filter(v -> targetId.equals(v.id())).findFirst().ifPresent(target -> {
                if (target instanceof PlayerView p && !p.isOusted()) {
                    payPool(game, p, pts);
                } else if (target.isInPlay()) {
                    burnPermanentToAshHeap(game, target);
                }
            });
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting a Methuselah or
     * {@code "NONE"} for {@code Cold War}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarPlayerArgument() {
        return GameActionArgument.validator(Attributes.TARGET_PLAYER, (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            if ("NONE".equalsIgnoreCase(valueStr.trim())) {
                return true;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            PlayerView p = resolvePlayerView(actionView.game(), targetId);
            return p != null && !p.isOusted();
        });
    }

    /**
     * Creates the {@link GameActionArgument} selecting a location or
     * {@code "NONE"} for {@code Cold War}, enforcing that at least one target
     * is chosen and choosing both requires a Cardinal or Regent.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarLocationArgument() {
        return GameActionArgument.validator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            String playerArg = actionView.optionalString(Attributes.TARGET_PLAYER).orElse("NONE");
            boolean hasPlayer = !"NONE".equalsIgnoreCase(playerArg.trim());
            boolean hasLocation = !"NONE".equalsIgnoreCase(valueStr.trim());
            if (!hasPlayer && !hasLocation) {
                return false;
            }
            if (hasPlayer && hasLocation) {
                boolean isCardinalOrRegent = actionView.subject()
                        .map(s -> CardRequirements.hasAnyTitle(net.vekn.vtes.enums.Title.CARDINAL,
                                net.vekn.vtes.enums.Title.REGENT).test(actionView.game(), s))
                        .orElse(false);
                if (!isCardinalOrRegent) {
                    return false;
                }
            }
            if (!hasLocation) {
                return true;
            }
            UUID targetId;
            try {
                targetId = UUID.fromString(valueStr.trim());
            } catch (IllegalArgumentException e) {
                return false;
            }
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .anyMatch(v -> CardRequirements.isLocationPermanent().test(actionView.game(), v));
        });
    }

    /**
     * Resolves a passed {@code Cold War} referendum: burns 3 pool from the
     * chosen Methuselah (if any) and burns the chosen location (if any).
     *
     * @param game       the current game instance, may be {@code null}
     * @param referendum the passed referendum view, may be {@code null}
     */
    public static void resolveColdWar(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return;
        }
        String playerArg = referendum.optionalString(Attributes.TARGET_PLAYER).orElse("NONE");
        if (!"NONE".equalsIgnoreCase(playerArg.trim())) {
            try {
                UUID pid = UUID.fromString(playerArg.trim());
                PlayerView p = resolvePlayerView(game, pid);
                if (p != null && !p.isOusted()) {
                    payPool(game, p, 3);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore
            }
        }
        String locArg = referendum.optionalString(Attributes.TARGET_CARD).orElse("NONE");
        if (!"NONE".equalsIgnoreCase(locArg.trim())) {
            try {
                UUID lid = UUID.fromString(locArg.trim());
                game.views()
                        .filter(v -> lid.equals(v.id()) && v.isInPlay() && !v.isContested())
                        .findFirst()
                        .ifPresent(loc -> burnPermanentToAshHeap(game, loc));
            } catch (IllegalArgumentException ignored) {
                // ignore
            }
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting one or more active
     * Methuselahs for {@code Empires Fall}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument empiresFallPlayersArgument() {
        return GameActionArgument.validator(Attributes.TARGET_PLAYERS, (actionView, valueStr) -> {
            if (actionView == null || valueStr == null || valueStr.isBlank()) {
                return false;
            }
            List<UUID> ids = parseDistinctUuids(valueStr);
            if (ids.isEmpty()) {
                return false;
            }
            return ids.stream().allMatch(id -> {
                PlayerView p = resolvePlayerView(actionView.game(), id);
                return p != null && !p.isOusted();
            });
        });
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
        if (game == null || referendum == null) {
            return;
        }
        List<UUID> playerIds = referendum.optionalString(Attributes.TARGET_PLAYERS)
                .map(StandardGameActions::parseDistinctUuids)
                .orElse(List.of());
        for (UUID pid : playerIds) {
            PlayerView player = resolvePlayerView(game, pid);
            if (player == null || player.isOusted()) {
                continue;
            }
            boolean hasCap8Plus = game.views()
                    .anyMatch(v -> pid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && isVampire().test(game, v)
                            && v.integerValue(Attributes.CAPACITY, 0).value() >= 8);
            payPool(game, player, hasCap8Plus ? 4 : 1);
        }
    }

    private static List<UUID> parseDistinctUuids(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        Set<UUID> seen = new java.util.HashSet<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                return List.of();
            }
            try {
                UUID id = UUID.fromString(trimmed);
                if (!seen.add(id)) {
                    return List.of();
                }
                result.add(id);
            } catch (IllegalArgumentException e) {
                return List.of();
            }
        }
        return result;
    }

    private static boolean isInPlayEquipment(Game game, View view) {
        if (game == null || view == null || !view.isInPlay() || view.isContested()) {
            return false;
        }
        return view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Equipment".equals(card.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Detaches {@code permanent} from any parent view and moves it to its owner's
     * ash heap.
     *
     * @param game      the current game instance
     * @param permanent the in-play permanent card view to burn
     */
    public static void burnPermanentToAshHeap(Game game, View permanent) {
        UUID ownerId = permanent.optionalId(Attributes.OWNER).orElse(null);
        UUID ctrlId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID attachedToId = permanent.optionalId(Attributes.ATTACHED_TO).orElse(null);
        if (attachedToId != null) {
            game.views()
                    .filter(v -> attachedToId.equals(v.id()))
                    .findFirst()
                    .ifPresent(parent -> {
                        parent.detachView(permanent);
                        parent.reconcile();
                    });
        }
        permanent.moveTo(Region.ASH_HEAP);
        if (ownerId != null) {
            PlayerView owner = resolvePlayerView(game, ownerId);
            if (owner != null) {
                owner.reconcile();
            }
        }
        if (ctrlId != null && !ctrlId.equals(ownerId)) {
            PlayerView ctrl = resolvePlayerView(game, ctrlId);
            if (ctrl != null) {
                ctrl.reconcile();
            }
        }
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
        if (action == null || effect == null) {
            return;
        }
        effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
        int current = Math.max(0, action.bleedAmount());
        if (current > 0) {
            effect.set(Attributes.BLEED_AMOUNT, -current);
        }
    }

    private static ActionEffectDefinition eyesOfTheWildInterceptEffect() {
        return ActionEffectDefinition.reaction()
                .id(EYES_OF_THE_WILD_INTERCEPT)
                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Wild")
                .build();
    }

    private static GameActionDefinition eyesOfTheWildIntercept() {
        return GameActionDefinitionBuilder.create(EYES_OF_THE_WILD_INTERCEPT)
                .name("Eyes of the Wild: +1 Intercept")
                .reaction(eyesOfTheWildInterceptEffect())
                .assignable(isVampire())
                .usable(allOf(
                        CardRequirements.isReadyToReact(),
                        canPayBlood(1),
                        canGainIntercept(),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102222".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                .orElse(false)))
                .variableBloodCost((game, av) -> 1)
                .build();
    }

    private static ActionEffectDefinition truthInDarknessUnlockEffect() {
        return ActionEffectDefinition.reaction()
                .id(TRUTH_IN_DARKNESS_UNLOCK)
                .usableAfterBlocking()
                .onAttach((game, action, effect) -> effect.subject()
                        .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                .build();
    }

    private static GameActionDefinition truthInDarknessUnlock() {
        return GameActionDefinitionBuilder.create(TRUTH_IN_DARKNESS_UNLOCK)
                .name("Truth in Darkness: Unlock")
                .reaction(truthInDarknessUnlockEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.isLocked(),
                        canPayBlood(1),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102284".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())
                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                        e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))))
                                .orElse(false)))
                .variableBloodCost((game, av) -> 1)
                .build();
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
        if (game == null || action == null || effect == null) {
            return;
        }
        UUID subjectId = effect.subjectId().orElse(null);
        if (subjectId == null || !Optional.of(subjectId).equals(action.blockingMinionId())) {
            return;
        }
        View actingMinion = action.actingMinion().orElse(null);
        UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (actingMinion == null || sourceId == null) {
            return;
        }
        View card = game.views().filter(v -> sourceId.equals(v.id())).findFirst().orElse(null);
        if (card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        effect.effectPlayerId().ifPresent(pid -> card.set(Attributes.CONTROLLER, pid));
        card.set(Attributes.SUBJECT, subjectId);
        actingMinion.attachView(card);
        actingMinion.reconcile();
        effect.effectPlayerId().ifPresent(pid -> game.view().player(pid).reconcile());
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
        if (game == null || action == null || effect == null) {
            return;
        }
        View subject = effect.subject().orElse(null);
        if (subject == null) {
            return;
        }
        boolean thisMinionBlocked = action.outcome().orElse(ActionOutcome.FAILED) == ActionOutcome.BLOCKED
                && Optional.of(subject.id()).equals(action.blockingMinionId());
        if (thisMinionBlocked) {
            return;
        }
        subject.set(Attributes.LOCKED, true);
        if (!superior) {
            return;
        }
        boolean alreadyAttached = subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && "102353".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (alreadyAttached) {
            return;
        }
        UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (sourceId == null) {
            return;
        }
        View card = game.views().filter(v -> sourceId.equals(v.id())).findFirst().orElse(null);
        if (card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        subject.reconcile();
        effect.effectPlayerId().ifPresent(pid -> game.view().player(pid).reconcile());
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
        if (game == null || playerId == null) {
            return;
        }
        game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.SHADOW_SENTINEL_PLAYED, false))
                .forEach(v -> v.set(Attributes.SHADOW_SENTINEL_PLAYED, (String) null));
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
        if (game == null || view == null || controllerId == null) {
            return false;
        }
        if (view.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || view.isContested()
                || !view.optionalBoolean(Attributes.LOCKED, false)
                || !controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isAlly().test(game, view)) {
            return false;
        }
        boolean isWraithOrZombie = view.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(sub) || "Zombie".equalsIgnoreCase(sub);
                })
                .orElse(false);
        if (!isWraithOrZombie) {
            return false;
        }
        return game.view().currentAction()
                .map(a -> !a.isAwakeForAction(view.id()))
                .orElse(false);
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
        return EntityChoiceArgument.builder(argumentName)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> isEligibleShadowSentinelAlly(
                                actionView.game(), v, actionView.controllerId()))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Returns the total number of corruption counters on {@code minion} across all players.
     *
     * @param minion the minion view, may be {@code null}
     * @return total corruption counter count
     */
    public static int totalCorruptionCounters(View minion) {
        if (minion == null) {
            return 0;
        }
        return parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""))
                .values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Removes one corruption counter from {@code minion} if any are present.
     *
     * @param minion the target minion view, may be {@code null}
     * @return {@code true} if a corruption counter was removed
     */
    public static boolean removeOneCorruptionCounter(View minion) {
        if (minion == null) {
            return false;
        }
        Map<UUID, Integer> map = parsePlayerCountMap(minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse(""));
        if (map.isEmpty()) {
            return false;
        }
        UUID firstKey = map.keySet().iterator().next();
        int remaining = map.get(firstKey) - 1;
        if (remaining > 0) {
            map.put(firstKey, remaining);
        } else {
            map.remove(firstKey);
        }
        String serialized = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        minion.set(Attributes.CORRUPTION_COUNTERS, serialized.isEmpty() ? null : serialized);
        return true;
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
        if (game == null || playerId == null || cardId == null) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && playerId.equals(v.controllerId())
                && CardRequirements.isVampire().test(game, v)
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Fires {@code Gnaeus Aemilius Augustinus}'s unlock-phase prompt when {@code active}
     * controls a ready uncontested Gnaeus and has a non-ousted prey with a ready minion.
     *
     * @param game   the current game instance
     * @param active the active player entering unlock phase
     */
    public static void maybeTriggerGnaeusUnlock(Game game, PlayerView active) {
        if (game == null || active == null || active.isOusted()) {
            return;
        }
        boolean hasReadyGnaeus = game.views().anyMatch(v -> !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && active.id().equals(v.controllerId())
                && "201712".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasReadyGnaeus) {
            return;
        }
        PlayerView prey = active.optionalId(Attributes.PREY)
                .map(id -> game.view().player(id))
                .filter(p -> !p.isOusted())
                .orElse(null);
        if (prey == null) {
            return;
        }
        boolean preyHasReadyMinion = game.views().anyMatch(v -> !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && prey.id().equals(v.controllerId())
                && CardRequirements.isMinion().test(game, v));
        if (!preyHasReadyMinion) {
            return;
        }
        openFollowUpPrompt(game, GNAEUS_UNLOCK_DAMAGE, prey.id(), prey.id(), null, Map.of());
    }

    /**
     * Creates the {@code Gnaeus Aemilius Augustinus} unlock-phase prompt allowing the prey
     * to choose one ready minion they control to take 1 unpreventable damage.
     *
     * @return the {@link GameActionDefinition} for Gnaeus unlock damage
     */
    public static GameActionDefinition gnaeusUnlockDamageDecision() {
        return GameActionDefinitionBuilder.create(GNAEUS_UNLOCK_DAMAGE)
                .name("Gnaeus Aemilius Augustinus: Choose Ready Minion for 1 Unpreventable Damage")
                .use()
                .assignable(isPlayer())
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    try {
                        UUID targetId = UUID.fromString(valueStr.trim());
                        UUID ctrlId = actionView.controllerId();
                        return actionView.game().views()
                                .filter(v -> targetId.equals(v.id()))
                                .findFirst()
                                .filter(v -> !v.isContested()
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && ctrlId.equals(v.controllerId())
                                        && CardRequirements.isMinion().test(actionView.game(), v))
                                .isPresent();
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                })
                .evaluate((game, actionView) -> actionView.optionalId(Attributes.TARGET_MINION)
                        .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(minion -> {
                            if (CardRequirements.isVampire().test(game, minion)) {
                                int blood = minion.optionalInteger(Attributes.BLOOD, 0);
                                if (blood > 0) {
                                    minion.set(Attributes.BLOOD, blood - 1);
                                } else {
                                    minion.moveTo(Region.TORPOR);
                                }
                            } else {
                                int life = minion.optionalInteger(Attributes.LIFE, 0) - 1;
                                if (life <= 0) {
                                    minion.burn(Region.ASH_HEAP);
                                } else {
                                    minion.set(Attributes.LIFE, life);
                                }
                            }
                            game.reconcile();
                        }))
                .build();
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
        if (game == null || subject == null) {
            return false;
        }
        Optional<CombatView> combatOpt = game.view().currentCombat();
        if (combatOpt.isEmpty()) {
            return false;
        }
        CombatView combat = combatOpt.get();
        View scope = combat.parentAction().map(View.class::cast).orElse(combat);
        String raw = scope.optionalString(Attributes.FORM_OF_MIST_SUPERIOR_USED).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String subjectId = subject.id().toString();
        for (String token : raw.split(",")) {
            if (subjectId.equals(token.trim())) {
                return true;
            }
        }
        return false;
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
        if (game == null || subject == null || isFormOfMistSuperiorUsed(game, subject)) {
            return false;
        }
        return game.view().currentCombat()
                .flatMap(CombatView::parentAction)
                .filter(a -> subject.id().equals(a.actingMinionId())
                        && a.outcome().orElse(null) == ActionOutcome.BLOCKED)
                .isPresent();
    }

    /**
     * Records that {@code subjectId} has played {@code Form of Mist} at superior
     * during the current action (or current standalone combat).
     *
     * @param combat    the active combat view, may be {@code null}
     * @param subjectId the vampire UUID, may be {@code null}
     */
    public static void recordFormOfMistSuperiorUsed(CombatView combat, UUID subjectId) {
        if (combat == null || subjectId == null) {
            return;
        }
        View scope = combat.parentAction().map(View.class::cast).orElse(combat);
        String idStr = subjectId.toString();
        String existing = scope.optionalString(Attributes.FORM_OF_MIST_SUPERIOR_USED).orElse("");
        if (existing.isBlank()) {
            scope.set(Attributes.FORM_OF_MIST_SUPERIOR_USED, idStr);
            return;
        }
        for (String token : existing.split(",")) {
            if (idStr.equals(token.trim())) {
                return;
            }
        }
        scope.set(Attributes.FORM_OF_MIST_SUPERIOR_USED, existing + "," + idStr);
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
        if (combat == null || declared == null || !declared.continueActionAfterCombat()) {
            return;
        }
        ActionView parentAction = combat.parentAction().orElse(null);
        boolean canContinue = parentAction != null
                && striker != null
                && striker.id().equals(parentAction.actingMinionId())
                && parentAction.outcome().orElse(null) == ActionOutcome.BLOCKED
                && striker.optionalInteger(Attributes.BLOOD, 0) >= 1;
        if (canContinue) {
            combat.set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, true);
        } else {
            combat.setContinueActionAfterCombat(false);
        }
    }

    private static ActionEffectDefinition enchantingGazeFailBlockEffect() {
        return ActionEffectDefinition.modifier()
                .id(ENCHANTING_GAZE_FAIL_BLOCK)
                .onAttach((game, action, effect) -> {
                    int uses = action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0);
                    if (uses > 0) {
                        action.set(Attributes.ENCHANTING_GAZE_FAIL_USES, uses - 1);
                        action.blockingMinion().ifPresent(blocker -> {
                            if (burnCorruptionCounters(blocker, action.actingPlayerId(), 1)) {
                                action.failCurrentBlock();
                            }
                        });
                    }
                })
                .build();
    }

    private static GameActionDefinition enchantingGazeFailBlock() {
        return GameActionDefinitionBuilder.create(ENCHANTING_GAZE_FAIL_BLOCK)
                .name("Enchanting Gaze: Fail Block Attempt")
                .modifier(enchantingGazeFailBlockEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT),
                        CardRequirements.hasBlockingMinion(),
                        (game, subject) -> game != null && subject != null
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId())
                                                && a.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0) > 0
                                                && a.blockingMinion()
                                                        .map(b -> corruptionCounters(b, a.actingPlayerId()) >= 1)
                                                        .orElse(false))
                                        .isPresent()))
                .build();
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
        if (game == null || action == null || action.actionKind() != ActionKind.BLEED) {
            return;
        }
        Optional<View> actorOpt = action.actingMinion()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY);
        Optional<PlayerView> targetOpt = action.targetPlayer().filter(p -> !p.isOusted());
        if (actorOpt.isEmpty() || targetOpt.isEmpty()) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        UUID targetPlayerId = targetOpt.get().id();
        boolean hasEligibleTarget = game.views()
                .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && isMinion().test(game, v)
                        && corruptionCounters(v, actingPlayerId) >= 2);
        if (hasEligibleTarget) {
            openFollowUpPrompt(game, REVELATION_OF_THE_SERPENT_UNLOCK, actingPlayerId,
                    actorOpt.get().id(), null,
                    Map.of(Attributes.TARGET_PLAYER, targetPlayerId.toString()));
        }
    }

    private static GameActionDefinition revelationOfTheSerpentUnlock() {
        return GameActionDefinitionBuilder.create(REVELATION_OF_THE_SERPENT_UNLOCK)
                .name("Revelation of the Serpent: Burn 2 Corruption Counters to Unlock")
                .use()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                    if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    String trimmed = valueStr.trim();
                    if ("none".equalsIgnoreCase(trimmed) || "skip".equalsIgnoreCase(trimmed)) {
                        return true;
                    }
                    UUID targetId;
                    try {
                        targetId = UUID.fromString(trimmed);
                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                    UUID targetPlayerId = actionView.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (targetPlayerId == null) {
                        return false;
                    }
                    UUID actingPlayerId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> targetId.equals(v.id()))
                            .anyMatch(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && isMinion().test(actionView.game(), v)
                                    && corruptionCounters(v, actingPlayerId) >= 2);
                })
                .evaluate((game, actionView) -> {
                    String raw = actionView.optionalString(Attributes.TARGET_MINION).orElse("");
                    if (!"none".equalsIgnoreCase(raw.trim()) && !"skip".equalsIgnoreCase(raw.trim())) {
                        UUID targetId = UUID.fromString(raw.trim());
                        View target = game.getView(targetId);
                        if (burnCorruptionCounters(target, actionView.controllerId(), 2)) {
                            actionView.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                        }
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Returns {@code true} if a combat is currently queued on the {@link net.vekn.vtes.views.GameView}.
     *
     * @param game the current game instance, may be {@code null}
     * @return {@code true} when a queued combat is present
     */
    public static boolean hasQueuedCombat(Game game) {
        return game != null && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent();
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
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                        && c.isCombatant(subject.id())
                        && c.areBothCombatantsReadyAndStaying())
                .isPresent();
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
        return canStartNewRoundAtEndOfCombat(game, subject) && !hasQueuedCombat(game);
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
        if (game == null || combat == null) {
            return;
        }
        combat.cancelAfterCombatEffects();
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, combat.actingMinionId());
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, combat.defendingMinionId());
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, combat.parentActionId().orElse(null));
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
        if (game == null || action == null || game.view().currentCombatId().isPresent()) {
            return false;
        }
        UUID parentId = game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).orElse(null);
        if (!action.id().equals(parentId)) {
            return false;
        }
        UUID actingId = game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).orElse(null);
        UUID defendingId = game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).orElse(null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);
        if (actingId == null || defendingId == null) {
            return false;
        }
        boolean actingReady = game.views().anyMatch(v -> actingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        boolean defendingReady = game.views().anyMatch(v -> defendingId.equals(v.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested());
        if (actingReady && defendingReady) {
            CombatView.createFromAction(game, action, defendingId, true);
            return true;
        }
        return false;
    }

    private static CombatEffectDefinition pocketOutOfTimeQueueCombatEffect() {
        return CombatEffectDefinition.builder(POCKET_OUT_OF_TIME_QUEUE_COMBAT)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.END_OF_COMBAT)
                .initialUses(1)
                .onAttach((game, combat, effectView) -> {
                    effectView.subject().ifPresent(s -> payBlood(s, 1));
                    queueNextCombatFromEndOfCombat(game, combat);
                })
                .build();
    }

    private static GameActionDefinition pocketOutOfTimeQueueCombat() {
        return GameActionDefinitionBuilder.create(POCKET_OUT_OF_TIME_QUEUE_COMBAT)
                .name("Pocket Out of Time: Burn 1 Blood to Queue Combat")
                .combat(pocketOutOfTimeQueueCombatEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        StandardGameActions::canQueueCombatAtEndOfCombat,
                        (game, subject) -> game != null && subject != null && game.view().currentCombat()
                                .flatMap(CombatView::parentAction)
                                .filter(a -> subject.id().equals(a.actingMinionId())
                                        && a.optionalBoolean(Attributes.POCKET_OUT_OF_TIME_ACTIVE, false))
                                .isPresent()))
                .build();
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
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .map(c -> (c.id() + ":" + c.round())
                        .equals(subject.optionalString(Attributes.QUICKNESS_USED_COMBAT_ROUND).orElse("")))
                .orElse(false);
    }

    /**
     * Records that {@code subject} played {@code Quickness} in the current round
     * of {@code combat}.
     *
     * @param combat  the active combat view, may be {@code null}
     * @param subject the vampire view, may be {@code null}
     */
    public static void recordQuicknessUsedThisRound(CombatView combat, View subject) {
        if (combat == null || subject == null) {
            return;
        }
        subject.set(Attributes.QUICKNESS_USED_COMBAT_ROUND, combat.id() + ":" + combat.round());
    }

    private static CombatEffectDefinition showOfForceStrengthInfEffect() {
        return showOfForceStrengthEffect(SHOW_OF_FORCE_STRENGTH_INF, 1);
    }

    private static CombatEffectDefinition showOfForceStrengthSupEffect() {
        return showOfForceStrengthEffect(SHOW_OF_FORCE_STRENGTH_SUP, 2);
    }

    private static CombatEffectDefinition showOfForceStrengthEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .initialUses(1)
                .delta(Attributes.STRENGTH, amount, "+" + amount + " strength from Show of Force")
                .onAttach((game, combat, effectView) -> combat.set(Attributes.SHOW_OF_FORCE_USED, true))
                .build();
    }

    private static GameActionDefinition showOfForceStrengthInf() {
        return showOfForceStrengthAction(SHOW_OF_FORCE_STRENGTH_INF, showOfForceStrengthInfEffect(), false, 1);
    }

    private static GameActionDefinition showOfForceStrengthSup() {
        return showOfForceStrengthAction(SHOW_OF_FORCE_STRENGTH_SUP, showOfForceStrengthSupEffect(), true, 2);
    }

    private static GameActionDefinition showOfForceStrengthAction(
            String id,
            CombatEffectDefinition effectDef,
            boolean superior,
            int amount) {
        return GameActionDefinitionBuilder.create(id)
                .name("Show of Force: +" + amount + " Strength")
                .combat(effectDef)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> game != null && subject != null && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                        && c.round() == 1
                                        && !c.optionalBoolean(Attributes.SHOW_OF_FORCE_USED, false))
                                .flatMap(CombatView::parentAction)
                                .filter(a -> "101772".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        && subject.id().equals(a.actingMinionId())
                                        && (superior ? "101772_2" : "101772").equals(a.definition().id()))
                                .isPresent()))
                .build();
    }

    private static GameActionDefinition anarchFreePressHunt() {
        return GameActionDefinitionBuilder.create(ANARCH_FREE_PRESS_HUNT)
                .name("The Anarch Free Press: Lock to Add 1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argumentValidator(Attributes.ANARCH_FREE_PRESS_CHOICE, (actionView, valueStr) -> {
                    if (valueStr == null || valueStr.isBlank()) {
                        return false;
                    }
                    String trimmed = valueStr.trim();
                    return "YES".equalsIgnoreCase(trimmed) || "NO".equalsIgnoreCase(trimmed);
                })
                .evaluate((game, actionView) -> {
                    String choice = actionView.optionalString(Attributes.ANARCH_FREE_PRESS_CHOICE).orElse("NO").trim();
                    if ("YES".equalsIgnoreCase(choice)) {
                        actionView.optionalId(Attributes.TARGET_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(press -> press.isInPlay()
                                        && !press.isContested()
                                        && !press.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(press -> {
                                    press.set(Attributes.LOCKED, true);
                                    actionView.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .filter(actor -> actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .ifPresent(actor -> actor.set(Attributes.BLOOD,
                                                    actor.optionalInteger(Attributes.BLOOD, 0) + 1));
                                });
                    }
                    finishParentFollowUp(game, actionView);
                })
                .build();
    }

    /**
     * Creates the unlock-phase action for {@code Carfax Abbey}: feeds 1 ready
     * Anarch you control, or up to 2 different ready Anarchs if you control a
     * ready Baron.
     *
     * @return configured in-play {@code Carfax Abbey} unlock action builder
     */
    public static GameActionDefinitionBuilder carfaxAbbeyGainBlood() {
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || !(subject instanceof PlayerView player)
                            || !isControlledBy(provider, player.id())) {
                        return false;
                    }
                    int maxUses = controlsMinionMatching(
                            allOf(isReady(), isVampire(), CardRequirements.hasTitle(Title.BARON))).test(game, player)
                            ? 2 : 1;
                    return provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) < maxUses
                            && !eligibleHuntingGroundTargets(game, player, hasSect(Sect.ANARCH)).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> eligibleHuntingGroundTargets(
                                actionView.game(),
                                actionView.controller().as(PlayerView.class),
                                hasSect(Sect.ANARCH)))
                        .build())
                .evaluate((game, actionView) -> {
                    Optional<View> providerOpt = actionView.provider();
                    if (providerOpt.isEmpty()) {
                        return;
                    }
                    View provider = providerOpt.get();
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    int maxUses = controlsMinionMatching(
                            allOf(isReady(), isVampire(), CardRequirements.hasTitle(Title.BARON))).test(game, player)
                            ? 2 : 1;
                    int used = provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0);
                    if (!provider.isInPlay()
                            || provider.isContested()
                            || !isControlledBy(provider, player.id())
                            || used >= maxUses) {
                        return;
                    }
                    View target = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    if (target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        return;
                    }
                    provider.set(Attributes.HUNTING_GROUND_USED, used + 1);
                    target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
                    gainBloodCapped(target, 1);
                });
    }

    /**
     * Applies {@code Frontal Assault}: when a ready minion controlled by a player's
     * prey is burned or sent to torpor, that player gains 1 pool for each
     * uncontested {@code Frontal Assault} they control.
     *
     * @param game              the current game instance, may be {@code null}
     * @param removedController controller of the burned/torporized minion, may be {@code null}
     */
    public static void applyFrontalAssaultOnMinionRemoved(Game game, PlayerView removedController) {
        if (game == null || removedController == null) {
            return;
        }
        UUID removedCtrlId = removedController.id();
        for (View v : List.copyOf(game.views().toList())) {
            if (v.isInPlay()
                    && !v.isContested()
                    && "100794".equals(v.optionalString(Attributes.CARD_ID).orElse(null))) {
                UUID ctrlId = v.optionalId(Attributes.CONTROLLER).orElse(null);
                PlayerView ctrl = ctrlId != null ? resolvePlayerView(game, ctrlId) : null;
                if (ctrl != null && !ctrl.isOusted() && ctrl.prey() != null
                        && removedCtrlId.equals(ctrl.prey().id())) {
                    ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    ctrl.reconcile();
                }
            }
        }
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
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = action.sourceCard().orElse(null);
        if (actor == null || card == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        card.set(Attributes.EFFECT_LEVEL,
                superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR);
        actor.attachView(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
    }

    /**
     * Returns {@code true} if {@code minion} has one or more hostage counters
     * placed by {@code Carver's Meat Packing and Storage}.
     *
     * @param minion the minion view, may be {@code null}
     * @return {@code true} if hostage counters are present
     */
    public static boolean hasHostageCounters(View minion) {
        return minion != null && minion.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0;
    }

    /**
     * Applies {@code Carver's Meat Packing and Storage}: when a vampire with
     * capacity 3 or less goes to torpor while an uncontested {@code 100303} is in
     * play, places 1 hostage counter on that vampire.
     *
     * @param game   the current game instance, may be {@code null}
     * @param minion the vampire entering torpor, may be {@code null}
     */
    public static void applyCarversHostageOnTorpor(Game game, View minion) {
        if (game == null || minion == null || !isVampire().test(game, minion)) {
            return;
        }
        int capacity = minion.integerValue(Attributes.CAPACITY, 0).value();
        if (capacity > 3) {
            return;
        }
        boolean hasCarversInPlay = game.views()
                .anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && "100303".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (hasCarversInPlay) {
            minion.set(Attributes.HOSTAGE_COUNTERS,
                    minion.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) + 1);
        }
    }

    private static final Set<String> ANIMAL_RETAINER_CARD_IDS = Set.of(
            "100568", // Dog Pack
            "102317", // Dread Mastiff
            "100593", // Duma Rafiki
            "100626", // Elephant Guardian
            "102249", // Feral Hound
            "100956", // Ilomba
            "101017", // Jackal
            "101254", // Murder of Crows
            "101340", // Owl Companion
            "101545", // Raptor
            "101550", // Raven Spy
            "101914", // Swarm
            "102191"  // Wolf Companion
    );

    private static boolean isAnimalRetainer(Card card) {
        if (card == null || !"Retainer".equals(card.get(Card.TYPE))) {
            return false;
        }
        return "Animal".equalsIgnoreCase(card.get(Card.SUBTYPE))
                || ANIMAL_RETAINER_CARD_IDS.contains(card.id());
    }

    private static int startingAnimalRetainerLife(Game game, View subject, Card card) {
        int printedLife = CardCostCalculator.parsePrintedCost(card, Card.LIFE);
        if (printedLife > 0) {
            return printedLife;
        }
        return switch (card.id()) {
            case "100626" -> 3; // Elephant Guardian
            case "102317", "100593", "102191" -> 2; // Dread Mastiff, Duma Rafiki, Wolf Companion
            case "101550" -> hasSuperiorDiscipline("ani").test(game, subject) ? 2 : 1; // Raven Spy
            default -> 1;
        };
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
        if (game == null || actingMinion == null
                || Boolean.parseBoolean(actingMinion.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return List.of();
        }
        PlayerView controller = resolvePlayerView(game, actingMinion.controllerId());
        if (controller == null) {
            return List.of();
        }
        int availablePool = controller.pool();
        int availableBlood = actingMinion.optionalInteger(Attributes.BLOOD, 0);
        List<UUID> result = new ArrayList<>();
        for (View cardView : controller.hand()) {
            Card card = cardView.optionalCard().orElse(null);
            if (!isAnimalRetainer(card)) {
                continue;
            }
            if (card.isUnique() && game.views().anyMatch(v -> v.isInPlay()
                    && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
                continue;
            }
            int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
            int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
            if (availablePool >= extraPoolRequired + poolCost && availableBlood >= bloodCost) {
                result.add(cardView.id());
            }
        }
        return List.copyOf(result);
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
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        UUID targetCardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (actor == null || targetCardId == null
                || Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return;
        }
        View retainer = game.views().filter(v -> targetCardId.equals(v.id())).findFirst().orElse(null);
        if (retainer == null
                || retainer.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return;
        }
        Card card = retainer.optionalCard().orElse(null);
        if (!isAnimalRetainer(card)) {
            return;
        }
        PlayerView controller = resolvePlayerView(game, actor.controllerId());
        if (controller == null) {
            return;
        }
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        if (poolCost > 0) {
            payPool(game, controller, poolCost);
        }
        if (bloodCost > 0) {
            payBlood(actor, bloodCost);
        }
        retainer.set(Attributes.LIFE, startingAnimalRetainerLife(game, actor, card));
        retainer.moveTo(Region.IN_PLAY);
        actor.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        actor.reconcile();
        controller.reconcile();
        game.reconcile();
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
        if (game == null || action == null) {
            return;
        }
        View card = action.sourceCard().orElse(null);
        UUID targetMinionId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (card == null || targetMinionId == null) {
            return;
        }
        View target = game.views().filter(v -> targetMinionId.equals(v.id())).findFirst().orElse(null);
        if (target == null) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        target.attachView(card);
        target.reconcile();
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        game.reconcile();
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
        if (game == null || action == null) {
            return;
        }
        View actor = action.actingMinion().orElse(null);
        View card = action.sourceCard().orElse(null);
        if (actor == null || card == null) {
            return;
        }
        card.set(Attributes.LOCKED, true);
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        card.syncProvidedGameActions();
        actor.reconcile();
        action.actingPlayer().ifPresent(PlayerView::reconcile);
        game.reconcile();

        if (superior && actor.optionalInteger(Attributes.BLOOD, 0) >= 3) {
            openFollowUpPrompt(
                    game,
                    RUTORS_HAND_DECISION,
                    action.actingPlayerId(),
                    action.actingPlayerId(),
                    action.id(),
                    Map.of(Attributes.TARGET_MINION, actor.id().toString()));
        } else {
            applyNonCombatAggravatedDamage(game, actor, 1);
        }
    }

    /**
     * Builds the {@link #RUTORS_HAND_DECISION} follow-up prompt allowing the
     * controller of a vampire who resolved {@code Rutor's Hand [THA]} to burn 3
     * blood to be immune to its 1 aggravated damage, or take the aggravated damage.
     *
     * @return the {@code 101664:decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition rutorsHandDecision() {
        return GameActionDefinitionBuilder.create(RUTORS_HAND_DECISION)
                .name("Rutor's Hand [THA]: Burn 3 Blood or Take 1 Aggravated Damage")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(
                        Attributes.RUTORS_HAND_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("BURN_3_BLOOD", "Burn 3 blood (immune to damage)"),
                                new ArgumentPromptSpec.OptionItem("TAKE_DAMAGE", "Take 1 aggravated damage")))
                        .build())
                .evaluate((game, actionView) -> {
                    UUID actorId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    View actor = game.views().filter(v -> actorId.equals(v.id())).findFirst().orElse(null);
                    if (actor == null) {
                        return;
                    }
                    String choice = actionView.mandatoryString(Attributes.RUTORS_HAND_CHOICE);
                    if ("BURN_3_BLOOD".equalsIgnoreCase(choice)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 3) {
                        payBlood(actor, 3);
                    } else {
                        applyNonCombatAggravatedDamage(game, actor, 1);
                    }
                    game.reconcile();
                })
                .build();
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
        if (game == null || playerId == null) {
            return List.of();
        }
        PlayerView player = resolvePlayerView(game, playerId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(v -> v.optionalCard()
                        .map(c -> c.get(Card.TYPE))
                        .map(t -> t.contains("Combat"))
                        .orElse(false))
                .map(View::id)
                .toList();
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
        if (game == null || playerId == null || cardId == null) {
            return;
        }
        PlayerView player = resolvePlayerView(game, playerId);
        if (player == null) {
            return;
        }
        View card = game.views().filter(v -> cardId.equals(v.id())).findFirst().orElse(null);
        if (card == null
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return;
        }
        card.set(Attributes.INDEX, player.ashHeap().size());
        card.moveTo(Region.ASH_HEAP);
        List<View> remaining = new ArrayList<>(player.hand());
        remaining.removeIf(v -> cardId.equals(v.id()));
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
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
        if (game == null || controllerId == null) {
            return false;
        }
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null) {
            return false;
        }
        boolean isFrenzy = currentGa.provider()
                .flatMap(View::optionalCard)
                .map(Card::isFrenzy)
                .orElse(false);
        if (!isFrenzy) {
            return false;
        }
        java.util.function.Predicate<View> isControlledSalubri = v -> v != null
                && controllerId.equals(v.controllerId())
                && isVampire().test(game, v)
                && hasClan("Salubri").test(game, v);
        // 1. Explicit minion target argument
        UUID targetId = currentGa.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (targetId != null) {
            View target = game.views().filter(v -> targetId.equals(v.id())).findFirst().orElse(null);
            if (isControlledSalubri.test(target)) {
                return true;
            }
        }
        // 2. Subject minion itself is a controlled Salubri
        if (currentGa.subject().filter(isControlledSalubri).isPresent()) {
            return true;
        }
        // 3. Frenzy card played in combat against a controlled Salubri
        CombatView combat = game.view().currentCombat().orElse(null);
        UUID subjectId = currentGa.subjectId().orElse(null);
        if (combat != null && subjectId != null && combat.isCombatant(subjectId)) {
            UUID oppId = combat.opposingMinionId(subjectId);
            View opp = game.views().filter(v -> oppId.equals(v.id())).findFirst().orElse(null);
            return isControlledSalubri.test(opp);
        }
        return false;
    }

    /**
     * Applies {@code Priority Contract} ({@code 101487}) when an attached minion is
     * about to leave {@link Region#READY} (to torpor, ash heap, uncontrolled, or
     * removed when controller is ousted): burns the uncontested contract to its
     * owner's ash heap and grants its controller {@code +3} pool.
     *
     * @param game               the current game instance, may be {@code null}
     * @param leavingReadyMinion the ready minion leaving the ready region, may be
     *                           {@code null}
     */
    public static void applyPriorityContractOnLeaveReady(Game game, View leavingReadyMinion) {
        if (game == null || leavingReadyMinion == null) {
            return;
        }
        if (leavingReadyMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            return;
        }
        for (View attached : List.copyOf(leavingReadyMinion.attachedViews())) {
            if (!attached.isInPlay()
                    || attached.isContested()
                    || !"101487".equals(attached.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            PlayerView contractCtrl = resolvePlayerView(game, attached.controllerId());
            if (contractCtrl == null || contractCtrl.isOusted()) {
                continue;
            }
            leavingReadyMinion.detachView(attached);
            attached.revokeProvidedGameActions();
            attached.set(Attributes.PRIORITY_CONTRACT_HUNTER, (String) null);
            attached.set(Attributes.LOCKED, false);
            attached.moveTo(Region.ASH_HEAP);
            contractCtrl.set(Attributes.POOL, contractCtrl.pool() + 3);
            contractCtrl.reconcile();
            PlayerView owner = resolvePlayerView(game, attached.optionalId(Attributes.OWNER).orElse(null));
            if (owner != null && !owner.id().equals(contractCtrl.id())) {
                owner.reconcile();
            }
        }
    }
}
