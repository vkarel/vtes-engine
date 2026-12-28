package net.vekn.vtes.cards;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;

/**
 * Reusable library of composable {@link BiPredicate} requirement checks for
 * game action
 * assignability ({@link GameActionDefinition#isAssignable(Game, View)}) and
 * usability
 * ({@link GameActionDefinition#isUsable(Game, View)}).
 */
public final class CardRequirements {

    private record PlayAsVampireContext(
            UUID allyId,
            Set<String> inferiorDisciplines,
            Set<String> superiorDisciplines,
            int capacity,
            Sect sect) {
    }

    private static final ThreadLocal<PlayAsVampireContext> PLAY_AS_VAMPIRE_CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<CardPlayClanMatcher.CardPlayContext> ACTIVE_CARD_PLAY = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SUPPRESS_WILL_OF_THE_COUNCIL = new ThreadLocal<>();
    private static final ThreadLocal<String> ACTIVE_GAME_ACTION_DEF_ID = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SUPPRESS_PLAY_AS_ALIASES = new ThreadLocal<>();

    /**
     * Evaluates {@code evaluator} with play-as-clan/title aliases suppressed (used for non-normal
     * card plays such as {@code Piper}, {@code Concealed Weapon}, and {@code The Summoning} per
     * {@code [LSJ 20050119]}).
     *
     * @param evaluator predicate evaluation to run, must not be null
     * @return evaluation result
     */
    public static boolean evaluateWithoutPlayAsAliases(BooleanSupplier evaluator) {
        Objects.requireNonNull(evaluator, "evaluator is null");
        Boolean prev = SUPPRESS_PLAY_AS_ALIASES.get();
        SUPPRESS_PLAY_AS_ALIASES.set(Boolean.TRUE);
        try {
            return evaluator.getAsBoolean();
        } finally {
            if (prev == null) {
                SUPPRESS_PLAY_AS_ALIASES.remove();
            } else {
                SUPPRESS_PLAY_AS_ALIASES.set(prev);
            }
        }
    }

    private CardRequirements() {
    }

    /**
     * Returns {@code true} if {@code view} is an ally configured to play discipline
     * cards as a vampire
     * (via {@link Attributes#PLAY_AS_VAMPIRE_DISCIPLINES}).
     *
     * @param view candidate view, may be {@code null}
     * @return {@code true} if {@code view} can play discipline cards as a vampire
     */
    public static boolean hasPlayAsVampireDisciplines(View view) {
        if (view == null
                || (!"Ally".equals(view.get(Card.TYPE))
                && !view.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false))) {
            return false;
        }
        String raw = view.get(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES);
        if (raw != null && !raw.isBlank()) {
            return true;
        }
        if ("100981".equals(view.optionalString(Attributes.CARD_ID).orElse(null))
                && view.optionalBoolean(Attributes.RECRUITED_WITH_SUPERIOR, false)) {
            return true;
        }
        for (View att : view.attachedViews()) {
            if (!att.isInPlay()
                    || att.isAnyContested()
                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(view.game(), att)) {
                continue;
            }
            String attId = att.optionalString(Attributes.CARD_ID).orElse(null);
            if ("101481".equals(attId) || "101526".equals(attId)) {
                return true;
            }
        }
        return "true".equalsIgnoreCase(view.get(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE))
                || view.booleanValue(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, false).value();
    }

    /**
     * Returns {@code true} if {@code target} cannot be targeted by
     * {@code actionView} due to
     * targeting immunity attributes such as
     * {@link Attributes#UNTARGETABLE_BY_DIRECTED_DISCIPLINES}
     * (e.g., Aggressive Corpse's immunity to directed actions requiring
     * {@code [dom]} or {@code [pre]}).
     *
     * @param actionView the action being declared or validated, may be {@code null}
     * @param target     the candidate target entity view, may be {@code null}
     * @return {@code true} if targeting {@code target} is forbidden
     */
    public static boolean isBlockedByTargetingImmunity(
            net.vekn.vtes.views.GameActionView actionView,
            View target) {
        if (actionView == null || target == null || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        if (net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersKtoR
                .forbidsGameActionTargetingBearer(actionView.game(), actionView, target)) {
            return true;
        }
        var def = actionView.definition();
        if (def.type() == net.vekn.vtes.enums.GameActionType.MASTER
                && hasCardFlag(target, Attributes.IMMUNE_TO_OTHER_PLAYER_MASTERS)
                && !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return true;
        }
        if (def.type() == net.vekn.vtes.enums.GameActionType.ACTION
                && isMinionImmuneToOtherPlayerAction(actionView.controllerId(), target)) {
            return true;
        }
        // Reality [chi] (101560): attached vampire cannot be the target of directed actions.
        if (def.type() == net.vekn.vtes.enums.GameActionType.ACTION
                && target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(actionView.game(), att)
                        && "101560".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            boolean isRealityDirected;
            try {
                isRealityDirected = actionView.game().actionDefinitions().byId(def.id())
                        .isDirected(actionView.game(), null);
            } catch (NoSuchElementException e) {
                isRealityDirected = false;
            }
            if (isRealityDirected || !actionView.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                return true;
            }
        }
        // Draeven Softfoot (100579): cards requiring Chimerstry [chi] cannot target him.
        if ("100579".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(actionView.game(), target)
                && requiresChimerstry(def.requiredDisciplines())) {
            return true;
        }
        // Veneficti (102103): cannot be the target of a directed action performed by an ally
        // or a vampire with capacity 6 or less.
        if (def.type() == net.vekn.vtes.enums.GameActionType.ACTION
                && "102103".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(actionView.game(), target)) {
            boolean isVenefictiDirected;
            try {
                isVenefictiDirected = actionView.game().actionDefinitions().byId(def.id())
                        .isDirected(actionView.game(), null);
            } catch (NoSuchElementException e) {
                isVenefictiDirected = false;
            }
            if (isVenefictiDirected) {
                View actor = actionView.subject().orElse(null);
                if (actor != null && (isAlly().test(actionView.game(), actor)
                        || (isVampire().test(actionView.game(), actor)
                        && hasMaxCapacity(6).test(actionView.game(), actor)))) {
                    return true;
                }
            }
        }
        String immuneRaw = target.get(Attributes.UNTARGETABLE_BY_DIRECTED_DISCIPLINES);
        // True Faith (102040): attached host is immune to directed actions requiring [dom] or [pre].
        boolean hasTrueFaith = target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(actionView.game(), att)
                && "102040".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if ((immuneRaw == null || immuneRaw.isBlank()) && !hasTrueFaith) {
            return false;
        }
        if (def.type() != net.vekn.vtes.enums.GameActionType.ACTION) {
            return false;
        }
        boolean directed;
        try {
            directed = actionView.game().actionDefinitions().byId(def.id()).isDirected(actionView.game(), null);
        } catch (NoSuchElementException e) {
            directed = false;
        }
        if (!directed) {
            return false;
        }
        java.util.List<String> requiredDiscs = def.requiredDisciplines();
        if (requiredDiscs == null || requiredDiscs.isEmpty()) {
            return false;
        }
        Set<String> immuneCodes = new HashSet<>();
        if (immuneRaw != null && !immuneRaw.isBlank()) {
            for (String token : immuneRaw.split("[,\\s]+")) {
                if (!token.isBlank()) {
                    immuneCodes.add(token.trim().toLowerCase(java.util.Locale.ROOT));
                }
            }
        }
        if (hasTrueFaith) {
            immuneCodes.add("dom");
            immuneCodes.add("pre");
            immuneCodes.add(Disciplines.DOMINATE.toLowerCase(java.util.Locale.ROOT));
            immuneCodes.add(Disciplines.PRESENCE.toLowerCase(java.util.Locale.ROOT));
        }
        for (String req : requiredDiscs) {
            if (req != null && immuneCodes.contains(req.trim().toLowerCase(java.util.Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resolution-time {@link ActionView} overload of {@link #isBlockedByTargetingImmunity(net.vekn.vtes.views.GameActionView, View)}
     * for multi-target actions (such as {@code Edged Illusion [CHI]} {@code [RTR 20080808]}) that
     * must have no effect on untargetable minions.
     *
     * @param action resolving minion action view, may be {@code null}
     * @param target candidate affected minion view, may be {@code null}
     * @return {@code true} if {@code target} cannot be targeted by {@code action}
     */
    public static boolean isBlockedByTargetingImmunity(
            net.vekn.vtes.views.ActionView action,
            View target) {
        if (action == null || target == null || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        Game game = action.game();
        if (isMinionImmuneToOtherPlayerAction(action.actingPlayerId(), target)) {
            return true;
        }
        java.util.List<String> requiredDiscs = action.effectDisciplines();
        if (requiredDiscs.isEmpty() && game.gameActionDefinitions() != null) {
            requiredDiscs = game.gameActionDefinitions()
                    .findById(action.definition().id())
                    .map(net.vekn.vtes.effects.definitions.GameActionDefinition::requiredDisciplines)
                    .orElse(java.util.List.of());
        }
        if ("100579".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && requiresChimerstry(requiredDiscs)) {
            return true;
        }
        if ("102103".equals(target.optionalString(Attributes.CARD_ID).orElse(null))
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, target)
                && action.isDirected()) {
            View actor = action.actingMinion();
            if (actor != null && (isAlly().test(game, actor)
                    || (isVampire().test(game, actor) && hasMaxCapacity(6).test(game, actor)))) {
                return true;
            }
        }
        String immuneRaw = target.get(Attributes.UNTARGETABLE_BY_DIRECTED_DISCIPLINES);
        boolean hasTrueFaith = target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "102040".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (((immuneRaw == null || immuneRaw.isBlank()) && !hasTrueFaith)
                || !action.isDirected()
                || requiredDiscs.isEmpty()) {
            return false;
        }
        Set<String> immuneCodes = new HashSet<>();
        if (immuneRaw != null && !immuneRaw.isBlank()) {
            for (String token : immuneRaw.split("[,\\s]+")) {
                if (!token.isBlank()) {
                    immuneCodes.add(token.trim().toLowerCase(java.util.Locale.ROOT));
                }
            }
        }
        if (hasTrueFaith) {
            immuneCodes.add("dom");
            immuneCodes.add("pre");
            immuneCodes.add(Disciplines.DOMINATE.toLowerCase(java.util.Locale.ROOT));
            immuneCodes.add(Disciplines.PRESENCE.toLowerCase(java.util.Locale.ROOT));
        }
        for (String req : requiredDiscs) {
            if (req != null && immuneCodes.contains(req.trim().toLowerCase(java.util.Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code requiredDisciplines} includes Chimerstry ({@code chi}).
     *
     * @param requiredDisciplines list of required discipline codes, may be null
     * @return {@code true} if Chimerstry is required
     */
    public static boolean requiresChimerstry(java.util.Collection<String> requiredDisciplines) {
        if (requiredDisciplines == null || requiredDisciplines.isEmpty()) {
            return false;
        }
        for (String req : requiredDisciplines) {
            if (req != null
                    && ("chi".equalsIgnoreCase(req.trim())
                    || Disciplines.CHIMERSTRY.equalsIgnoreCase(req.trim()))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if playing a card requiring {@code requiredDisciplines} is forbidden by
     * {@code Draeven Softfoot} ({@code 100579}) because an active uncontested, unsuppressed Draeven
     * is currently acting, blocking, or in combat.
     *
     * @param game                current game, may be null
     * @param requiredDisciplines required discipline codes, may be null
     * @return {@code true} if forbidden by Draeven Softfoot
     */
    public static boolean isBlockedByDraevenChimerstryBan(
            Game game, java.util.Collection<String> requiredDisciplines) {
        if (game == null || !requiresChimerstry(requiredDisciplines)) {
            return false;
        }
        java.util.function.Predicate<View> isActiveDraeven = v -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                && "100579".equals(v.optionalString(Attributes.CARD_ID).orElse(null));
        ActionView action = game.view().currentAction().orElse(null);
        if (action != null) {
            if (isActiveDraeven.test(action.actingMinion())) {
                return true;
            }
            if (action.blockingMinion().filter(isActiveDraeven).isPresent()) {
                return true;
            }
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat != null) {
            View act = game.hasView(combat.actingMinionId()) ? game.getView(combat.actingMinionId()) : null;
            View def = game.hasView(combat.defendingMinionId()) ? game.getView(combat.defendingMinionId()) : null;
            return isActiveDraeven.test(act) || isActiveDraeven.test(def);
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code view} pays blood costs using life (such as an
     * ally playing
     * discipline cards as a vampire).
     *
     * @param view candidate minion view, may be {@code null}
     * @return {@code true} if blood costs are paid from {@link Attributes#LIFE}
     */
    public static boolean paysBloodWithLife(View view) {
        if (view == null) {
            return false;
        }
        if (hasPlayAsVampireDisciplines(view)) {
            return true;
        }
        String type = view.get(Card.TYPE);
        return "Ally".equalsIgnoreCase(type) || "Imbued".equalsIgnoreCase(type);
    }

    /**
     * Evaluates {@code evaluator} under a temporary play-as-vampire context when
     * {@code subject} is an
     * ally with {@link Attributes#PLAY_AS_VAMPIRE_DISCIPLINES} and {@code cardId}
     * is a card with at least
     * one matching discipline.
     *
     * @param game      current game instance, may be {@code null}
     * @param subject   candidate minion view, may be {@code null}
     * @param cardId    card ID of the action being evaluated, may be {@code null}
     * @param evaluator predicate evaluation to run, must not be null
     * @return evaluation result
     */
    public static boolean evaluateWithPlayAsVampire(
            Game game,
            View subject,
            String cardId,
            BooleanSupplier evaluator) {
        return evaluateWithPlayAsVampire(game, subject, cardId, null, evaluator);
    }

    /**
     * Evaluates {@code evaluator} under a temporary play-as-vampire context when
     * {@code subject} is an
     * ally with {@link Attributes#PLAY_AS_VAMPIRE_DISCIPLINES} and {@code cardId}
     * is an eligible card
     * with at least one matching discipline (skipping action/master modes when
     * {@link Attributes#PLAY_AS_VAMPIRE_NON_ACTION_ONLY} is set).
     *
     * @param game       current game instance, may be {@code null}
     * @param subject    candidate minion view, may be {@code null}
     * @param cardId     card ID of the action being evaluated, may be {@code null}
     * @param actionType action type being evaluated, or {@code null} if unknown
     * @param evaluator  predicate evaluation to run, must not be null
     * @return evaluation result
     */
    /**
     * Evaluates {@code evaluator} within the active card-play and game-action-definition context
     * (used by {@link #canPayBlood(int)} and {@link #canPayPool(int)} so mode-aware alternate
     * cost sources such as {@code Fatuus Mastery} inspect the exact played discipline mode).
     *
     * @param game              current game instance
     * @param subject           acting subject view
     * @param cardId            raw card ID being played, or {@code null}
     * @param actionType        action type being evaluated, or {@code null}
     * @param gameActionDefId   game action definition ID being evaluated, or {@code null}
     * @param evaluator         predicate evaluation to run, must not be null
     * @return evaluation result
     */
    public static boolean evaluateWithPlayAsVampire(
            Game game,
            View subject,
            String cardId,
            net.vekn.vtes.enums.GameActionType actionType,
            String gameActionDefId,
            BooleanSupplier evaluator) {
        String prevDefId = ACTIVE_GAME_ACTION_DEF_ID.get();
        if (gameActionDefId != null && !gameActionDefId.isBlank()) {
            ACTIVE_GAME_ACTION_DEF_ID.set(gameActionDefId);
        }
        try {
            return evaluateWithPlayAsVampire(game, subject, cardId, actionType, evaluator);
        } finally {
            if (prevDefId == null) {
                ACTIVE_GAME_ACTION_DEF_ID.remove();
            } else {
                ACTIVE_GAME_ACTION_DEF_ID.set(prevDefId);
            }
        }
    }

    public static boolean evaluateWithPlayAsVampire(
            Game game,
            View subject,
            String cardId,
            net.vekn.vtes.enums.GameActionType actionType,
            BooleanSupplier evaluator) {
        Objects.requireNonNull(evaluator, "evaluator is null");
        if (game == null || subject == null || cardId == null || cardId.isBlank()) {
            return evaluator.getAsBoolean();
        }
        Card card;
        try {
            card = game.cards().byId(cardId);
        } catch (NoSuchElementException e) {
            return evaluator.getAsBoolean();
        }
        CardPlayClanMatcher.CardPlayContext prevCardPlay = ACTIVE_CARD_PLAY.get();
        ACTIVE_CARD_PLAY.set(new CardPlayClanMatcher.CardPlayContext(subject.id(), card, actionType));
        try {
            return evaluateWithPlayAsVampireInternal(game, subject, card, actionType, evaluator);
        } finally {
            if (prevCardPlay == null) {
                ACTIVE_CARD_PLAY.remove();
            } else {
                ACTIVE_CARD_PLAY.set(prevCardPlay);
            }
        }
    }

    private static boolean evaluateWithPlayAsVampireInternal(
            Game game,
            View subject,
            Card card,
            net.vekn.vtes.enums.GameActionType actionType,
            BooleanSupplier evaluator) {
        // Shadow Court Satyr (101737): once each combat, can play a combat card stored on itself
        // as if from hand as a vampire (including disciplineless vampire combat cards per [LSJ 20080717],
        // or choosing 1 basic discipline on a split-discipline card per [LSJ 20021210-2]).
        if ("101737".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                && actionType == net.vekn.vtes.enums.GameActionType.COMBAT
                && !subject.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject)
                && !subject.isUsedInCombat("101737:use_card")
                && game != null
                && game.hasView(game.id())
                && game.view().currentCombat().map(c -> c.isCombatant(subject.id())).orElse(false)
                && subject.attachedViews().stream().anyMatch(att ->
                att.optionalBoolean(Attributes.SATYR_STORED_COMBAT_CARD, false)
                        && card.id().equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            Set<String> satyrCardDiscs = new HashSet<>();
            for (String d : Disciplines.ALL) {
                if (card.get(d) != null) {
                    satyrCardDiscs.add(d);
                }
            }
            PlayAsVampireContext prev = PLAY_AS_VAMPIRE_CONTEXT.get();
            try {
                if (satyrCardDiscs.isEmpty()) {
                    PLAY_AS_VAMPIRE_CONTEXT.set(new PlayAsVampireContext(
                            subject.id(), Set.of(), Set.of(), 0, Sect.INDEPENDENT));
                    return evaluator.getAsBoolean();
                }
                for (String disc : satyrCardDiscs) {
                    PLAY_AS_VAMPIRE_CONTEXT.set(new PlayAsVampireContext(
                            subject.id(), Set.of(disc), Set.of(), 0, Sect.INDEPENDENT));
                    if (evaluator.getAsBoolean()) {
                        return true;
                    }
                }
                return false;
            } finally {
                if (prev == null) {
                    PLAY_AS_VAMPIRE_CONTEXT.remove();
                } else {
                    PLAY_AS_VAMPIRE_CONTEXT.set(prev);
                }
            }
        }
        if (!hasPlayAsVampireDisciplines(subject)) {
            if (!game.hasView(game.id())) {
                return evaluator.getAsBoolean();
            }
            boolean ghouledPotStrike = actionType == net.vekn.vtes.enums.GameActionType.COMBAT
                    && card.get(Disciplines.POTENCE) != null
                    && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isContested()
                    && "100820".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    && game.view().currentCombat()
                    .map(c -> !c.optionalBoolean(Attributes.GHOULED_POT_STRIKE_USED, false))
                    .orElse(false);
            // Mouthpiece [DOM] (101245): acting minion can play non-action cards requiring basic [dom] as a vampire.
            boolean mouthpieceDom = actionType != net.vekn.vtes.enums.GameActionType.ACTION
                    && card.get(Disciplines.DOMINATE) != null
                    && game.view().currentAction()
                    .filter(a -> subject.id().equals(a.actingMinionId())
                            && a.optionalBoolean(Attributes.MOUTHPIECE_DOM_GRANT, false))
                    .isPresent();
            // Bestow Vigor (100155): attached minion may play combat cards requiring Fortitude [for] as a vampire with basic [for].
            boolean bestowVigorFor = actionType == net.vekn.vtes.enums.GameActionType.COMBAT
                    && card.get(Disciplines.FORTITUDE) != null
                    && card.get(Card.TYPE) != null && card.get(Card.TYPE).contains("Combat")
                    && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                    && !att.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                    && "100155".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
            // Leech (101083): Imbued (mortal ally) may play cards requiring basic Potence [pot]
            // as a vampire until its next unlock phase ([ANK 20180111] [LSJ 20011217]).
            boolean leechPot = card.get(Disciplines.POTENCE) != null
                    && subject.optionalBoolean(Attributes.LEECH_POTENCE_UNTIL_UNLOCK, false);
            if (!ghouledPotStrike && !mouthpieceDom && !bestowVigorFor && !leechPot) {
                return evaluator.getAsBoolean();
            }
            Set<String> grantedBasic = new java.util.LinkedHashSet<>();
            if (ghouledPotStrike || leechPot) {
                grantedBasic.add(Disciplines.POTENCE);
            }
            if (mouthpieceDom) {
                grantedBasic.add(Disciplines.DOMINATE);
            }
            if (bestowVigorFor) {
                grantedBasic.add(Disciplines.FORTITUDE);
            }
            PlayAsVampireContext prev = PLAY_AS_VAMPIRE_CONTEXT.get();
            PLAY_AS_VAMPIRE_CONTEXT.set(new PlayAsVampireContext(
                    subject.id(), Set.copyOf(grantedBasic), Set.of(), 0, null));
            try {
                return evaluator.getAsBoolean();
            } finally {
                if (prev == null) {
                    PLAY_AS_VAMPIRE_CONTEXT.remove();
                } else {
                    PLAY_AS_VAMPIRE_CONTEXT.set(prev);
                }
            }
        }
        if (("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN))
                || subject.booleanValue(Attributes.PLAY_AS_VAMPIRE_ONCE_PER_TURN, false).value())
                && subject.isUsedThisTurn("playAsVampire")) {
            return evaluator.getAsBoolean();
        }
        if (("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_NON_ALLY_ONLY))
                || subject.booleanValue(Attributes.PLAY_AS_VAMPIRE_NON_ALLY_ONLY, false).value())
                && "Ally".equalsIgnoreCase(card.get(Card.TYPE))) {
            return evaluator.getAsBoolean();
        }
        if ("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_COMBAT_ONLY))) {
            if (actionType != net.vekn.vtes.enums.GameActionType.COMBAT) {
                return evaluator.getAsBoolean();
            }
            String cardType = card.get(Card.TYPE);
            if (cardType == null || !cardType.contains("Combat")) {
                return evaluator.getAsBoolean();
            }
        }
        if ("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_NON_ACTION_ONLY))) {
            if (actionType == net.vekn.vtes.enums.GameActionType.ACTION
                    || actionType == net.vekn.vtes.enums.GameActionType.MASTER) {
                return evaluator.getAsBoolean();
            }
            String cardType = card.get(Card.TYPE);
            if ("Action".equals(cardType)
                    || "Political Action".equals(cardType)
                    || "Ally".equals(cardType)
                    || "Equipment".equals(cardType)
                    || "Retainer".equals(cardType)
                    || "Master".equals(cardType)) {
                return evaluator.getAsBoolean();
            }
        }
        Set<String> cardDisciplines = new HashSet<>();
        for (String d : Disciplines.ALL) {
            if (card.get(d) != null) {
                cardDisciplines.add(d);
            }
        }
        if (cardDisciplines.isEmpty()) {
            return evaluator.getAsBoolean();
        }
        Set<String> inferior = new HashSet<>();
        Set<String> superior = new HashSet<>();
        String raw = subject.get(Attributes.PLAY_AS_VAMPIRE_DISCIPLINES);
        if (raw == null || raw.isBlank()) {
            if ("100981".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                    && subject.optionalBoolean(Attributes.RECRUITED_WITH_SUPERIOR, false)) {
                raw = "dai,obf";
            } else if (subject.optionalBoolean(Attributes.LEECH_POTENCE_UNTIL_UNLOCK, false)) {
                // Leech (101083): ally/Imbued may play [pot] cards as a vampire until next unlock
                // ([ANK 20180111] non-stacking, [LSJ 20020218] non-combinable with other play-as-vampire).
                raw = "pot";
            }
        }
        if (raw != null && !raw.isBlank()) {
            for (String token : raw.split("[,\\s]+")) {
                if (token.isBlank()) {
                    continue;
                }
                String key = resolveDisciplineKey(token);
                inferior.add(key);
                if (token.equals(token.toUpperCase()) && !token.equals(token.toLowerCase())) {
                    superior.add(key);
                }
            }
        }
        // Pressing Flesh (101481) grants basic [for] play-as-Independent-vampire;
        // Putrescent Servitude (101526) grants basic [pot] play-as-vampire (non-stacking).
        for (View att : subject.attachedViews()) {
            if (!att.isInPlay()
                    || att.isAnyContested()
                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)) {
                continue;
            }
            String attId = att.optionalString(Attributes.CARD_ID).orElse(null);
            if ("101481".equals(attId)) {
                inferior.add(Disciplines.FORTITUDE);
            } else if ("101526".equals(attId)) {
                inferior.add(Disciplines.POTENCE);
            }
        }
        if ("true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE))
                || subject.booleanValue(Attributes.PLAY_AS_VAMPIRE_ATTACHED_DISCIPLINE, false).value()) {
            for (View att : subject.attachedViews()) {
                if (!att.isInPlay()
                        || att.isAnyContested()
                        || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)) {
                    continue;
                }
                Card attCard = att.optionalCard().orElse(null);
                if (attCard != null && "Master".equals(attCard.get(Card.TYPE))
                        && (attCard.hasSubtype("Discipline")
                        || "true".equalsIgnoreCase(attCard.get(Attributes.DISCIPLINE_CARD))
                        || attCard.get(Card.DISCIPLINE_MASTER) != null)) {
                    String dmCode = attCard.get(Card.DISCIPLINE_MASTER);
                    if (dmCode != null && !dmCode.isBlank()) {
                        inferior.add(resolveDisciplineKey(dmCode.trim()));
                    }
                    for (String d : Disciplines.ALL) {
                        if (attCard.attributeEffects().stream().anyMatch(e -> d.equals(e.attribute()))) {
                            inferior.add(d);
                        }
                    }
                }
            }
        }
        boolean matchesAny = cardDisciplines.stream().anyMatch(inferior::contains);
        if (!matchesAny) {
            return evaluator.getAsBoolean();
        }
        int cap = subject.optionalInteger(Attributes.PLAY_AS_VAMPIRE_CAPACITY, 0);
        Sect pavSect = null;
        String rawPavSect = subject.get(Attributes.PLAY_AS_VAMPIRE_SECT);
        if ((rawPavSect == null || rawPavSect.isBlank())
                && ("100858".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                || "102128".equals(subject.optionalString(Attributes.CARD_ID).orElse(null)))) {
            rawPavSect = Sect.ANARCH.name();
        }
        if (rawPavSect != null && !rawPavSect.isBlank()) {
            try {
                pavSect = Sect.valueOf(rawPavSect.trim().toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                pavSect = null;
            }
        }
        // [LSJ 20020503] [LSJ 20060126]: Allies without a specified sect count as Independent when playing as a vampire.
        if (pavSect == null) {
            pavSect = Sect.INDEPENDENT;
        }
        boolean singleDisciplineOnly = "true".equalsIgnoreCase(subject.get(Attributes.PLAY_AS_VAMPIRE_SINGLE_DISCIPLINE))
                || subject.optionalBoolean(Attributes.LEECH_POTENCE_UNTIL_UNLOCK, false);
        PlayAsVampireContext prev = PLAY_AS_VAMPIRE_CONTEXT.get();
        try {
            if (singleDisciplineOnly && inferior.size() > 1) {
                // [LSJ 20011217] [LSJ 20090508]: "X or Y" play-as-vampire can satisfy at most one discipline per card.
                for (String disc : inferior) {
                    if (!cardDisciplines.contains(disc)) {
                        continue;
                    }
                    Set<String> supForDisc = superior.contains(disc) ? Set.of(disc) : Set.of();
                    PLAY_AS_VAMPIRE_CONTEXT.set(new PlayAsVampireContext(
                            subject.id(), Set.of(disc), supForDisc, cap, pavSect));
                    if (evaluator.getAsBoolean()) {
                        return true;
                    }
                }
                return false;
            }
            PLAY_AS_VAMPIRE_CONTEXT.set(new PlayAsVampireContext(subject.id(), inferior, superior, cap, pavSect));
            return evaluator.getAsBoolean();
        } finally {
            if (prev == null) {
                PLAY_AS_VAMPIRE_CONTEXT.remove();
            } else {
                PLAY_AS_VAMPIRE_CONTEXT.set(prev);
            }
        }
    }

    private static PlayAsVampireContext activePlayAsVampire(View subject) {
        if (subject == null) {
            return null;
        }
        PlayAsVampireContext ctx = PLAY_AS_VAMPIRE_CONTEXT.get();
        return ctx != null && subject.id().equals(ctx.allyId()) ? ctx : null;
    }

    private static final ThreadLocal<Boolean> IN_TREATY_OF_LAIBACH_EVAL = ThreadLocal.withInitial(() -> Boolean.FALSE);

    /**
     * Computes the effective {@link DisciplineLevel} of {@code subject} for {@code key}.
     *
     * @param subject the minion view
     * @param key     full discipline key from {@link Disciplines}
     * @return effective discipline level (never {@code null})
     */
    public static DisciplineLevel effectiveDisciplineLevel(View subject, String key) {
        PlayAsVampireContext ctx = activePlayAsVampire(subject);
        if (ctx != null) {
            if (ctx.superiorDisciplines().contains(key)) {
                return DisciplineLevel.SUPERIOR;
            }
            if (ctx.inferiorDisciplines().contains(key)) {
                return DisciplineLevel.INFERIOR;
            }
        }
        if (subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return DisciplineLevel.NONE;
        }
        // Patagia: Flaps Allowing Limited Flight (101357): round-scoped [FLIGHT] grant.
        if (Disciplines.FLIGHT.equals(key)) {
            int patagiaRound = subject.optionalInteger(Attributes.PATAGIA_FLIGHT_ROUND, 0);
            if (patagiaRound > 0
                    && subject.game().view().currentCombat()
                            .map(c -> c.round() == patagiaRound)
                            .orElse(false)) {
                DisciplineLevel baseFlight = subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE).value();
                return baseFlight == DisciplineLevel.SUPERIOR ? DisciplineLevel.SUPERIOR : DisciplineLevel.INFERIOR;
            }
        }
        // Persistent Echo (101392): play stored card as if having basic [mel] or superior [MEL].
        if (Disciplines.MELPOMINEE.equals(key)) {
            String echoLevel = subject.optionalString(Attributes.PERSISTENT_ECHO_PLAY_LEVEL).orElse(null);
            if (Attributes.EFFECT_LEVEL_SUPERIOR.equals(echoLevel)) {
                return DisciplineLevel.SUPERIOR;
            }
            if (Attributes.EFFECT_LEVEL_INFERIOR.equals(echoLevel)) {
                DisciplineLevel baseMel = subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE).value();
                return baseMel == DisciplineLevel.SUPERIOR ? DisciplineLevel.SUPERIOR : DisciplineLevel.INFERIOR;
            }
        }
        // Khazar's Diary (Endless Night) (101046): while any Diary in play has 7+ counters,
        // all Giovanni vampires in play get superior Necromancy [NEC].
        if (Disciplines.NECROMANCY.equals(key)
                && subject.game() != null
                && subject.game().hasView(subject.game().id())
                && subject.isInPlay()
                && !subject.isAnyContested()
                && isVampire().test(subject.game(), subject)
                && hasClan(Clan.GIOVANNI).test(subject.game(), subject)) {
            Game g = subject.game();
            boolean diaryActive = g.views().anyMatch(v -> v.isInPlay()
                    && !v.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(g, v)
                    && "101046".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && v.optionalInteger(Attributes.COUNTERS, 0) >= 7);
            if (diaryActive) {
                return DisciplineLevel.SUPERIOR;
            }
        }
        // Treaty of Laibach (102018) [LSJ 20080205]: Ministry have [tha] equal to [ser] and
        // Tremere have [ser] equal to [tha] (both raising and lowering!).
        if (!Boolean.TRUE.equals(IN_TREATY_OF_LAIBACH_EVAL.get())
                && (Disciplines.BLOOD_SORCERY.equals(key) || Disciplines.SERPENTIS.equals(key))
                && subject.game() != null
                && subject.game().hasView(subject.game().id())) {
            Game g = subject.game();
            boolean treatyActive = g.views().anyMatch(v -> v.isInPlay()
                    && !v.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(g, v)
                    && "102018".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (treatyActive && isVampire().test(g, subject)) {
                String mappedKey = null;
                if (Disciplines.BLOOD_SORCERY.equals(key) && hasClan(Clan.MINISTRY).test(g, subject)) {
                    mappedKey = Disciplines.SERPENTIS;
                } else if (Disciplines.SERPENTIS.equals(key) && hasClan(Clan.TREMERE).test(g, subject)) {
                    mappedKey = Disciplines.BLOOD_SORCERY;
                }
                if (mappedKey != null) {
                    IN_TREATY_OF_LAIBACH_EVAL.set(Boolean.TRUE);
                    try {
                        return effectiveDisciplineLevel(subject, mappedKey);
                    } finally {
                        IN_TREATY_OF_LAIBACH_EVAL.set(Boolean.FALSE);
                    }
                }
            }
        }
        DisciplineLevel base = subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE).value();
        if (Disciplines.DEMENTATION.equals(key)
                && subject.optionalBoolean(Attributes.DIVE_INTO_MADNESS_DEM_EOT, false)) {
            return DisciplineLevel.SUPERIOR;
        }
        if (base == DisciplineLevel.INFERIOR
                && csvContainsIgnoreCase(
                subject.optionalString(Attributes.VITAE_SLAVE_BOOSTED_DISCIPLINE).orElse(null), key)) {
            return DisciplineLevel.SUPERIOR;
        }
        // Ian Forestal (200616): each attached Master: Discipline gives him the superior level of that Discipline
        if (!subject.isContested()
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200616".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            if (base == DisciplineLevel.SUPERIOR) {
                return DisciplineLevel.SUPERIOR;
            }
            boolean hasMasterDiscForKey = subject.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isContested())
                    .anyMatch(att -> att.optionalCard()
                            .filter(Card::isDisciplineMaster)
                            .map(c -> c.get(Card.DISCIPLINE_GRANTED))
                            .filter(g -> g != null && !g.isBlank())
                            .map(CardRequirements::resolveDisciplineKey)
                            .map(key::equals)
                            .orElse(false));
            if (hasMasterDiscForKey) {
                return DisciplineLevel.SUPERIOR;
            }
        }
        return base;
    }

    private static boolean isMergedKemintiriAdv(View subject) {
        return subject != null
                && !subject.isContested()
                && subject.optionalBoolean(Attributes.MERGED, false)
                && "200770".equals(subject.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Returns {@code true} if the current thread is evaluating assignability/usability for a
     * library minion card (non-Master, non-Event, non-crypt) being played by {@code subject}.
     * Used to scope minion-card-play aliases such as merged {@code Kemintiri (G2 ADV)} so they
     * never leak into Master cards, in-play checks, or other cards' effects
     * ({@code [LSJ 20050128-2]}, {@code [LSJ 20050721]}, {@code [RTR 20070707]}).
     */
    private static boolean isActiveMinionCardPlayBy(View subject) {
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        return activePlay != null && activePlay.isMinionCardBy(subject);
    }

    /**
     * Returns {@code true} if {@code subject} is currently immune to Gehenna Event cards
     * (e.g., {@code Karen Suadela} {@code 200753} while she holds the {@link Title#PRINCE} title,
     * per {@code [LSJ 20100121]} and {@code [LSJ 20081120-2]}).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject candidate minion view, may be {@code null}
     * @return {@code true} if Gehenna events do not affect {@code subject}
     */
    public static boolean isImmuneToGehennaEvents(Game game, View subject) {
        if (subject == null || !subject.isInPlay() || subject.isContested()) {
            return false;
        }
        if ("200753".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return !subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    && subject.enumValue(Attributes.TITLE, Title.class).value() == Title.PRINCE;
        }
        return false;
    }

    private static boolean isMergedAlAshradAdv(View subject) {
        return subject != null
                && !subject.isContested()
                && subject.optionalBoolean(Attributes.MERGED, false)
                && "200036".equals(subject.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static final ThreadLocal<UUID> BLOCK_AS_ALLY_CANDIDATE = new ThreadLocal<>();

    /**
     * Evaluates {@code check} while treating {@code candidateId} as an ally instead of a vampire
     * exclusively for block-restriction eligibility ({@code Sonja Blue} {@code 201306},
     * {@code [LSJ 20050224-1]} / {@code [LSJ 20060503]}).
     *
     * @param candidateId candidate blocker UUID, must not be null
     * @param check       block-restriction predicate invocation
     * @return result of {@code check}
     */
    public static boolean withBlockAsAllyCandidate(
            UUID candidateId, java.util.function.BooleanSupplier check) {
        Objects.requireNonNull(candidateId, "candidateId is null");
        Objects.requireNonNull(check, "check is null");
        UUID previous = BLOCK_AS_ALLY_CANDIDATE.get();
        BLOCK_AS_ALLY_CANDIDATE.set(candidateId);
        try {
            return check.getAsBoolean();
        } finally {
            if (previous == null) {
                BLOCK_AS_ALLY_CANDIDATE.remove();
            } else {
                BLOCK_AS_ALLY_CANDIDATE.set(previous);
            }
        }
    }

    private static boolean isTegyriusAllegianceCamarilla(View subject) {
        return subject != null
                && !subject.isAnyContested()
                && subject.optionalInteger(
                net.vekn.vtes.cards.crypt.CryptCardsT.TEGYRIUS_ALLEGIANCE_COUNTERS, 0) > 0
                && "Banu Haqim".equals(subject.value(Attributes.CLAN).value());
    }

    private static boolean isMatteusFleshSculptor(View subject) {
        if (subject == null
                || !subject.isInPlay()
                || subject.isContested()
                || !"200960".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        return activePlay != null
                && activePlay.actionType() == net.vekn.vtes.enums.GameActionType.ACTION
                && subject.id().equals(activePlay.subjectId())
                && activePlay.card() != null
                && !activePlay.card().isCrypt()
                && "Action".equalsIgnoreCase(activePlay.card().get(Card.TYPE));
    }

    private static boolean matchesPlayAsAnyClanAndSect(View subject, CardPlayClanMatcher.CardPlayContext activePlay) {
        if (subject == null
                || !subject.isInPlay()
                || subject.isContested()
                || Boolean.TRUE.equals(SUPPRESS_PLAY_AS_ALIASES.get())
                || !hasCardFlag(subject, Attributes.PLAY_AS_ANY_CLAN_AND_SECT)) {
            return false;
        }
        if (activePlay == null
                || activePlay.card() == null
                || activePlay.card().isCrypt()
                || activePlay.actionType() == net.vekn.vtes.enums.GameActionType.USE) {
            return false;
        }
        String type = activePlay.card().get(Card.TYPE);
        boolean isMasterOrEvent = "Master".equalsIgnoreCase(type) || "Event".equalsIgnoreCase(type);
        return isMasterOrEvent
                ? activePlay.subjectId().equals(subject.controllerId())
                : subject.id().equals(activePlay.subjectId());
    }

    private static boolean isPetaniquaAdvWerewolfRecruit(View subject) {
        if (subject == null
                || !subject.isInPlay()
                || subject.isAnyContested()
                || !"201113".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        return activePlay != null && activePlay.isAllyWithSubtypeBy(subject, "Werewolf");
    }

    private static boolean isWinterlichChangelingRecruit(Game game, View subject) {
        if (subject == null
                || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || subject.isAnyContested()
                || (game != null && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject))
                || !"201471".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        return activePlay != null && activePlay.isAllyWithSubtypeBy(subject, "Changeling");
    }

    private static boolean canPlayBasicNecromancyViaPhagian(Game game, View subject, String disciplineKey) {
        if (game == null
                || subject == null
                || !Disciplines.NECROMANCY.equals(disciplineKey)
                || !subject.isInPlay()
                || subject.isAnyContested()
                || !isVampire().test(game, subject)) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        if (activePlay == null
                || activePlay.card() == null
                || activePlay.card().isCrypt()
                || activePlay.actionType() == net.vekn.vtes.enums.GameActionType.USE
                || !subject.id().equals(activePlay.subjectId())) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return false;
        }
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "201119".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Tests whether {@code actualClan} matches {@code requiredClan}, normalizing case and
     * official legacy/V5 clan name aliases ({@code Banu Haqim}/{@code Assamite},
     * {@code Ministry}/{@code Followers of Set}).
     *
     * @param requiredClan required clan name, may be null
     * @param actualClan   evaluated clan name, may be null
     * @return {@code true} when both refer to the same canonical VTES clan
     */
    public static boolean clansMatch(String requiredClan, String actualClan) {
        if (requiredClan == null || actualClan == null) {
            return false;
        }
        Optional<Clan> req = Clan.fromName(requiredClan);
        Optional<Clan> act = Clan.fromName(actualClan);
        if (req.isPresent() && act.isPresent()) {
            return req.get() == act.get();
        }
        return requiredClan.trim().equalsIgnoreCase(actualClan.trim());
    }

    private static boolean isNormalCardPlayFor(
            View subject, CardPlayClanMatcher.CardPlayContext activePlay, boolean allowControllerMaster) {
        if (subject == null || activePlay == null
                || Boolean.TRUE.equals(SUPPRESS_PLAY_AS_ALIASES.get())
                || activePlay.card() == null
                || activePlay.card().isCrypt()) {
            return false;
        }
        boolean isMaster = "Master".equals(activePlay.card().get(Card.TYPE));
        if (isMaster) {
            return allowControllerMaster
                    && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && activePlay.subjectId().equals(subject.controllerId());
        }
        return subject.id().equals(activePlay.subjectId());
    }

    private static boolean isVictorGerard(Game game, View subject) {
        return subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject))
                && "201439".equals(subject.optionalString(Attributes.CARD_ID).orElse(null))
                && isNormalCardPlayFor(subject, ACTIVE_CARD_PLAY.get(), true);
    }

    private static boolean isVladMeetsSectOrTitle(Game game, View subject) {
        return subject != null
                && !subject.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject))
                && hasCardFlag(subject, Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS)
                && isNormalCardPlayFor(subject, ACTIVE_CARD_PLAY.get(), false);
    }

    /**
     * Combines multiple predicates using logical AND (short-circuiting).
     *
     * @param predicates the requirement predicates to combine, must not be null
     * @return combined AND predicate
     */
    @SafeVarargs
    public static BiPredicate<Game, View> allOf(BiPredicate<Game, View>... predicates) {
        Objects.requireNonNull(predicates, "predicates is null");
        java.util.LinkedHashSet<String> collectedDisciplines = new java.util.LinkedHashSet<>();
        for (BiPredicate<Game, View> predicate : predicates) {
            Objects.requireNonNull(predicate, "predicate element is null");
            collectedDisciplines.addAll(extractDisciplines(predicate));
        }
        BiPredicate<Game, View> composite = (game, subject) -> {
            for (BiPredicate<Game, View> predicate : predicates) {
                if (!predicate.test(game, subject)) {
                    return false;
                }
            }
            return true;
        };
        return collectedDisciplines.isEmpty()
                ? composite
                : new DisciplineTaggedPredicate(composite, java.util.List.copyOf(collectedDisciplines));
    }

    /**
     * Combines multiple predicates using logical OR (short-circuiting).
     *
     * @param predicates the requirement predicates to combine, must not be null
     * @return combined OR predicate
     */
    @SafeVarargs
    public static BiPredicate<Game, View> anyOf(BiPredicate<Game, View>... predicates) {
        Objects.requireNonNull(predicates, "predicates is null");
        for (BiPredicate<Game, View> predicate : predicates) {
            Objects.requireNonNull(predicate, "predicate element is null");
        }
        return (game, subject) -> {
            for (BiPredicate<Game, View> predicate : predicates) {
                if (predicate.test(game, subject)) {
                    return true;
                }
            }
            return false;
        };
    }

    /**
     * Negates a requirement predicate.
     *
     * @param predicate the predicate to negate, must not be null
     * @return negated predicate
     */
    public static BiPredicate<Game, View> not(BiPredicate<Game, View> predicate) {
        Objects.requireNonNull(predicate, "predicate is null");
        return predicate.negate();
    }

    /**
     * Requires the subject to be a {@link EntityType#PLAYER} view.
     *
     * @return player requirement predicate
     */
    public static BiPredicate<Game, View> isPlayer() {
        return (game, subject) -> subject != null && subject.type() == EntityType.PLAYER;
    }

    /**
     * Requires the subject to be a {@link EntityType#PLAYER} view with at least one
     * card remaining in its hand.
     *
     * @return non-empty hand requirement predicate
     */
    public static BiPredicate<Game, View> hasCardsInHand() {
        return (game, subject) -> subject != null
                && subject.type() == EntityType.PLAYER
                && !subject.as(PlayerView.class).hand().isEmpty();
    }

    /**
     * Requires the subject to be a {@link EntityType#PLAYER} view with at least one
     * card
     * remaining in its library.
     *
     * @return non-empty library requirement predicate
     */
    public static BiPredicate<Game, View> hasCardsInLibrary() {
        return (game, subject) -> subject != null
                && subject.type() == EntityType.PLAYER
                && !subject.as(PlayerView.class).library().isEmpty();
    }

    /**
     * Requires the subject player to control at least one minion matching
     * {@code minionRequirement}.
     *
     * @param minionRequirement predicate evaluated against each controlled minion
     *                          view,
     *                          must not be null
     * @return controlled-minion requirement predicate
     */
    public static BiPredicate<Game, View> controlsMinionMatching(BiPredicate<Game, View> minionRequirement) {
        return controlsMinionsMatching(1, minionRequirement);
    }

    /**
     * Requires the subject player to control at least {@code minCount} distinct
     * minions
     * matching {@code minionRequirement}.
     *
     * @param minCount          minimum number of matching controlled minions
     *                          required
     * @param minionRequirement predicate evaluated against each controlled minion
     *                          view,
     *                          must not be null
     * @return controlled-minions count requirement predicate
     */
    public static BiPredicate<Game, View> controlsMinionsMatching(int minCount,
                                                                  BiPredicate<Game, View> minionRequirement) {
        Objects.requireNonNull(minionRequirement, "minionRequirement is null");
        BiPredicate<Game, View> minionCheck = isMinion();
        return (game, subject) -> {
            if (game == null || subject == null || subject.type() != EntityType.PLAYER) {
                return false;
            }
            if (minCount <= 0) {
                return true;
            }
            long count = game.views()
                    .filter(v -> minionCheck.test(game, v)
                            && v.optionalId(Attributes.CONTROLLER)
                            .map(subject.id()::equals)
                            .orElse(false)
                            && minionRequirement.test(game, v))
                    .limit(minCount)
                    .count();
            return count >= minCount;
        };
    }

    /**
     * Requires the subject to be a minion (crypt vampire/imbued, minion view, or
     * ally).
     *
     * @return minion requirement predicate
     */
    public static BiPredicate<Game, View> isMinion() {
        return (game, subject) -> subject != null
                && (subject.type() == EntityType.MINION
                || (subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                && isInPlayOrTorporRegion(subject))
                || subject.optionalCard()
                .map(c -> c.isCrypt() || "Ally".equals(c.get(Card.TYPE)))
                .orElse(false));
    }

    /**
     * Requires the subject to be a crypt card (Vampire or Imbued).
     *
     * @return crypt requirement predicate
     */
    public static BiPredicate<Game, View> isCrypt() {
        return (game, subject) -> subject != null
                && subject.optionalCard()
                .map(Card::isCrypt)
                .orElse(subject.type() == EntityType.MINION || subject.type() == EntityType.UNCONTROLLED);
    }

    /**
     * Requires the subject to be a Vampire.
     *
     * @return vampire requirement predicate
     */
    public static BiPredicate<Game, View> isVampire() {
        return (game, subject) -> subject != null
                && !subject.id().equals(BLOCK_AS_ALLY_CANDIDATE.get())
                && !subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                && !subject.optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)
                && !subject.optionalBoolean(Attributes.SETS_CURSE_ALLY, false)
                && !subject.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)
                && (activePlayAsVampire(subject) != null
                || subject.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)
                || (subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                && isBecameVampireActiveRegion(subject))
                || subject.optionalCard()
                .map(Card::isVampire)
                .orElse(subject.type() == EntityType.MINION));
    }

    private static boolean isInPlayOrTorporRegion(View view) {
        Region r = view.optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR || r == Region.IN_PLAY;
    }

    private static boolean isBecameVampireActiveRegion(View view) {
        Region r = view.optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR || r == Region.UNCONTROLLED || r == Region.IN_PLAY;
    }

    /**
     * Requires the subject to be an Imbued.
     *
     * @return imbued requirement predicate
     */
    public static BiPredicate<Game, View> isImbued() {
        return (game, subject) -> subject != null
                && !subject.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false)
                && subject.optionalCard()
                .map(Card::isImbued)
                .orElse(false);
    }

    /**
     * Requires the subject to be an Ally.
     *
     * @return ally requirement predicate
     */
    public static BiPredicate<Game, View> isAlly() {
        return (game, subject) -> subject != null
                && (subject.id().equals(BLOCK_AS_ALLY_CANDIDATE.get())
                || subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                || subject.optionalBoolean(Attributes.TEMP_COMBAT_ALLY, false)
                || subject.optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)
                || subject.optionalBoolean(Attributes.SETS_CURSE_ALLY, false)
                || subject.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)
                || subject.optionalBoolean(Attributes.IMBUED_CONVERTED_TO_ALLY, false)
                || "Ally".equals(subject.get(Card.TYPE)));
    }

    /**
     * Returns {@code true} if {@code view} is a Wraith (either via static {@link Card#SUBTYPE},
     * dynamic entity {@link Card#SUBTYPE} such as {@code Death Pact}/{@code Shell Break} retainers,
     * or {@link Attributes#KHAZAR_WRAITH_ALLY}).
     *
     * @param view entity view to inspect, may be {@code null}
     * @return {@code true} if {@code view} has the Wraith subtype
     */
    public static boolean isWraith(View view) {
        if (view == null) {
            return false;
        }
        if (view.optionalBoolean(Attributes.KHAZAR_WRAITH_ALLY, false)) {
            return true;
        }
        String entitySubtype = view.optionalEntityString(Card.SUBTYPE).orElse("");
        if (containsTokenIgnoreCase(entitySubtype, CardSubtypes.WRAITH)) {
            return true;
        }
        String staticSubtype = view.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return containsTokenIgnoreCase(staticSubtype, CardSubtypes.WRAITH);
    }

    private static boolean containsTokenIgnoreCase(String csv, String target) {
        if (csv == null || csv.isBlank() || target == null || target.isBlank()) {
            return false;
        }
        for (String part : csv.split("[,/\\s]+")) {
            if (target.equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code minion}'s own printed special abilities are suppressed by an
     * active attached {@code Seeds of Corruption} ({@code 101713}), without locking out the
     * minion's standard actions or cards.
     *
     * @param game   active game, may be {@code null}
     * @param minion minion view to inspect, may be {@code null}
     * @return {@code true} when minion special abilities are suppressed
     */
    public static boolean isMinionSpecialAbilitiesSuppressed(Game game, View minion) {
        if (game == null || minion == null) {
            return false;
        }
        return minion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "101713".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Returns {@code true} if {@code card} (or the specific played {@code def}) requires the given
     * 3-letter discipline code (case-insensitive, e.g. {@code "ani"} or {@code "aus"}).
     *
     * @param card           card definition, may be {@code null}
     * @param def            specific game action definition being played, may be {@code null}
     * @param disciplineCode 3-letter discipline code or canonical key, may be {@code null}
     * @return {@code true} if the card or played mode requires that discipline
     */
    public static boolean cardRequiresDiscipline(
            Card card,
            net.vekn.vtes.effects.definitions.GameActionDefinition def,
            String disciplineCode) {
        if (disciplineCode == null || disciplineCode.isBlank()) {
            return false;
        }
        String targetKey = resolveDisciplineKey(disciplineCode);
        if (def != null && !def.requiredDisciplines().isEmpty()) {
            for (String req : def.requiredDisciplines()) {
                if (targetKey.equalsIgnoreCase(resolveDisciplineKey(req))) {
                    return true;
                }
            }
            return false;
        }
        if (card == null) {
            return false;
        }
        String raw = card.get(targetKey);
        return raw != null && !raw.isBlank() && !"NONE".equalsIgnoreCase(raw.trim());
    }

    /**
     * Returns {@code true} if {@code view} is an active in-play, uncontested, non-vampire card
     * whose printed discipline requirements include {@code disciplineCode}.
     *
     * @param view           in-play card view, may be {@code null}
     * @param disciplineCode 3-letter discipline code or canonical key, may be {@code null}
     * @return {@code true} if {@code view} is an in-play non-vampire card requiring that discipline
     */
    public static boolean requiresDisciplineInPlay(View view, String disciplineCode) {
        if (view == null || !view.isInPlay() || view.isAnyContested()
                || isVampire().test(view.game(), view)) {
            return false;
        }
        return view.optionalCard()
                .map(c -> cardRequiresDiscipline(c, null, disciplineCode))
                .orElse(false);
    }

    /**
     * Requires the subject to possess at least inferior proficiency in the given
     * discipline
     * (accepts either full discipline names from {@link Disciplines} or 3-letter
     * codes).
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasDiscipline(String discipline) {
        String key = resolveDisciplineKey(discipline);
        BiPredicate<Game, View> pred = (game, subject) -> subject != null
                && !isDisciplineUsageForbidden(game, subject, key)
                && (effectiveDisciplineLevel(subject, key) != DisciplineLevel.NONE
                || canPlayCardsAsSuperiorDiscipline(game, subject, key)
                || canPlayCardsAsBasicDiscipline(game, subject)
                || canPlayBasicNecromancyViaPhagian(game, subject, key)
                || net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                .canPlayBasicTemporisViaAmulet(game, subject, key)
                || isPetaniquaAdvWerewolfRecruit(subject)
                || isWinterlichChangelingRecruit(game, subject));
        return new DisciplineTaggedPredicate(pred, java.util.List.of(formatDisciplineCode(discipline, false)));
    }

    /**
     * Requires the subject to <em>actually possess</em> at least inferior proficiency in the given
     * discipline, excluding card-play substitution effects such as {@code Ian Forestal} or
     * {@code Infernal Familiar} (per {@code [LSJ 19980303]}).
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return actual-discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasActualDiscipline(String discipline) {
        String key = resolveDisciplineKey(discipline);
        return (game, subject) -> subject != null
                && !isDisciplineUsageForbidden(game, subject, key)
                && effectiveDisciplineLevel(subject, key) != DisciplineLevel.NONE;
    }

    /**
     * Requires the subject to possess superior proficiency in the given discipline
     * (accepts either full discipline names from {@link Disciplines} or 3-letter
     * codes).
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return superior discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasSuperiorDiscipline(String discipline) {
        String key = resolveDisciplineKey(discipline);
        BiPredicate<Game, View> pred = (game, subject) -> subject != null
                && !isDisciplineUsageForbidden(game, subject, key)
                && (effectiveDisciplineLevel(subject, key) == DisciplineLevel.SUPERIOR
                || canPlayCardsAsSuperiorDiscipline(game, subject, key)
                || isHavenAffinityBlockingCombat(game, subject, key)
                || isTremereConvocationCombatTha(game, subject, key)
                || isPetaniquaAdvWerewolfRecruit(subject)
                || isWinterlichChangelingRecruit(game, subject));
        return new DisciplineTaggedPredicate(pred, java.util.List.of(formatDisciplineCode(discipline, true)));
    }

    private static boolean isTremereConvocationCombatTha(Game game, View subject, String disciplineKey) {
        if (game == null || subject == null || !Disciplines.BLOOD_SORCERY.equals(disciplineKey)
                || !game.hasView(game.id())) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext acp = ACTIVE_CARD_PLAY.get();
        if (acp != null && acp.actionType() != null
                && acp.actionType() != net.vekn.vtes.enums.GameActionType.COMBAT) {
            return false;
        }
        if (acp == null && game.view().currentCombat().isEmpty()) {
            return false;
        }
        if (effectiveDisciplineLevel(subject, Disciplines.BLOOD_SORCERY) != DisciplineLevel.INFERIOR) {
            return false;
        }
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                && "102020".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean isHavenAffinityBlockingCombat(Game game, View subject, String disciplineKey) {
        if (game == null || subject == null || disciplineKey == null || !game.hasView(game.id())) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext acp = ACTIVE_CARD_PLAY.get();
        if (acp != null && acp.actionType() != null
                && acp.actionType() != net.vekn.vtes.enums.GameActionType.COMBAT) {
            return false;
        }
        if (effectiveDisciplineLevel(subject, disciplineKey) == null) {
            return false;
        }
        if (!hasClan(Clan.TZIMISCE).test(game, subject)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || !combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                || !subject.id().equals(combat.defendingMinionId())) {
            return false;
        }
        return subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "100895".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Tests whether {@code subject} is forbidden from using cards requiring {@code disciplineKey}
     * due to a card-declared {@link Attributes#FORBIDDEN_DISCIPLINES} restriction, an active
     * action's {@link Attributes#FORBIDDEN_ACTION_DISCIPLINES} restriction, or an active
     * {@link net.vekn.vtes.effects.CombatModifier}.
     *
     * @param game          current game instance, may be null
     * @param subject       candidate minion view, may be null
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @return {@code true} if {@code subject} cannot use cards requiring {@code disciplineKey}
     */
    public static boolean isDisciplineUsageForbidden(Game game, View subject, String disciplineKey) {
        if (subject == null || disciplineKey == null || subject.isAnyContested()
                || (game != null && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, subject))) {
            return false;
        }
        if (cardForbidsDiscipline(subject.optionalCard().orElse(null), disciplineKey)
                || cardForbidsDiscipline(subject.optionalMergedCard().orElse(null), disciplineKey)) {
            return true;
        }
        if (game != null) {
            net.vekn.vtes.views.ActionView currentAction = game.view().currentAction().orElse(null);
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            if (currentAction != null
                    && currentAction.optionalBoolean(Attributes.VALERIUS_ADV_FORBID_CHI_OBF, false)
                    && subject.id().equals(currentAction.actingMinionId())
                    && (Disciplines.CHIMERSTRY.equalsIgnoreCase(disciplineKey)
                    || Disciplines.OBFUSCATE.equalsIgnoreCase(disciplineKey))
                    && (activePlay == null
                    || activePlay.actionType() == null
                    || activePlay.actionType() == net.vekn.vtes.enums.GameActionType.MODIFIER
                    || activePlay.actionType() == net.vekn.vtes.enums.GameActionType.COMBAT)) {
                return true;
            }
            if (net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                    .isConcoctionDisciplineForbidden(game, subject)) {
                return true;
            }
            net.vekn.vtes.views.CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null) {
                boolean evaluatingModifierOrUnspecified = activePlay == null
                        || activePlay.actionType() == null
                        || activePlay.actionType() == net.vekn.vtes.enums.GameActionType.MODIFIER;
                if (currentAction != null
                        && evaluatingModifierOrUnspecified
                        && subject.id().equals(currentAction.actingMinionId())
                        && csvContainsIgnoreCase(
                        currentAction.optionalString(Attributes.FORBIDDEN_ACTION_DISCIPLINES).orElse(null),
                        disciplineKey)) {
                    return true;
                }
            } else if (net.vekn.vtes.effects.CombatModifier.isDisciplineUsageForbidden(
                    game, combat, subject, disciplineKey)) {
                return true;
            }
        }
        return false;
    }

    private static boolean cardForbidsDiscipline(Card card, String disciplineKey) {
        return card != null && csvContainsIgnoreCase(card.get(Attributes.FORBIDDEN_DISCIPLINES), disciplineKey);
    }

    private static boolean csvContainsIgnoreCase(String csv, String target) {
        if (csv == null || csv.isBlank() || target == null) {
            return false;
        }
        for (String token : csv.split(",")) {
            if (target.equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Extracts ordered 3-letter discipline codes (lowercase for inferior, uppercase
     * for superior)
     * tagged onto a predicate built with {@link #hasDiscipline},
     * {@link #hasSuperiorDiscipline},
     * or {@link #allOf}.
     *
     * @param predicate predicate to inspect, may be {@code null}
     * @return unmodifiable list of discipline codes (empty when none)
     */
    public static java.util.List<String> extractDisciplines(BiPredicate<Game, View> predicate) {
        return predicate instanceof DisciplineTaggedPredicate tagged ? tagged.disciplines() : java.util.List.of();
    }

    /**
     * Requires the subject to possess at least one of the listed disciplines
     * (multi-discipline choice requirement).
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return multi-discipline choice requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyDiscipline(String... disciplines) {
        return anyDisciplineAtLeast(false, disciplines);
    }

    /**
     * Requires the subject to possess superior proficiency in at least one of the
     * listed
     * disciplines (superior multi-discipline choice requirement).
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return superior multi-discipline choice requirement predicate
     */
    public static BiPredicate<Game, View> hasAnySuperiorDiscipline(String... disciplines) {
        return anyDisciplineAtLeast(true, disciplines);
    }

    /**
     * Requires the subject to possess all of the listed disciplines simultaneously
     * (combo-discipline requirement).
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return combo-discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasAllDisciplines(String... disciplines) {
        return allDisciplinesAtLeast(false, disciplines);
    }

    /**
     * Requires the subject to possess superior proficiency in all of the listed
     * disciplines simultaneously (superior combo-discipline requirement).
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return superior combo-discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasAllSuperiorDisciplines(String... disciplines) {
        return allDisciplinesAtLeast(true, disciplines);
    }

    private static BiPredicate<Game, View> anyDisciplineAtLeast(boolean superiorOnly, String... disciplines) {
        Objects.requireNonNull(disciplines, "disciplines is null");
        String[] keys = Arrays.stream(disciplines).map(CardRequirements::resolveDisciplineKey).toArray(String[]::new);
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            for (String key : keys) {
                if ((meetsDisciplineLevel(effectiveDisciplineLevel(subject, key), superiorOnly)
                        || canPlayCardsAsSuperiorDiscipline(game, subject, key)
                        || (superiorOnly && isHavenAffinityBlockingCombat(game, subject, key))
                        || (superiorOnly && isTremereConvocationCombatTha(game, subject, key)))
                        && (game == null || !isDisciplineUsageForbidden(game, subject, key))) {
                    return true;
                }
            }
            return !superiorOnly && canPlayCardsAsBasicDiscipline(game, subject);
        };
    }

    private static BiPredicate<Game, View> allDisciplinesAtLeast(boolean superiorOnly, String... disciplines) {
        Objects.requireNonNull(disciplines, "disciplines is null");
        String[] keys = Arrays.stream(disciplines).map(CardRequirements::resolveDisciplineKey).toArray(String[]::new);
        java.util.List<String> taggedCodes = Arrays.stream(disciplines)
                .map(d -> formatDisciplineCode(d, superiorOnly))
                .toList();
        BiPredicate<Game, View> pred = (game, subject) -> {
            if (subject == null) {
                return false;
            }
            int missing = 0;
            boolean inceptorUsed = false;
            for (String key : keys) {
                boolean hasActual = meetsDisciplineLevel(effectiveDisciplineLevel(subject, key), superiorOnly)
                        || (superiorOnly && isHavenAffinityBlockingCombat(game, subject, key))
                        || (superiorOnly && isTremereConvocationCombatTha(game, subject, key))
                        || canPlayViaInfernalPact(game, subject, key);
                if (!hasActual) {
                    if (!inceptorUsed && canPlayViaInceptor(game, subject, key)) {
                        inceptorUsed = true;
                    } else {
                        missing++;
                    }
                }
            }
            if (missing == 0) {
                return true;
            }
            // [LSJ 20020218]: Inceptor does not stack with Infernal Familiar / Ian Forestal.
            return !superiorOnly && !inceptorUsed && missing == 1 && canPlayCardsAsBasicDiscipline(game, subject);
        };
        return taggedCodes.isEmpty() ? pred : new DisciplineTaggedPredicate(pred, taggedCodes);
    }

    private static boolean canPlayCardsAsSuperiorDiscipline(Game game, View subject, String disciplineKey) {
        return canPlayViaInfernalPact(game, subject, disciplineKey)
                || canPlayViaInceptor(game, subject, disciplineKey);
    }

    private static boolean canPlayViaInfernalPact(Game game, View subject, String disciplineKey) {
        if (subject == null || disciplineKey == null || subject.isAnyContested()) {
            return false;
        }
        return subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att))
                && "100979".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                && disciplineKey.equalsIgnoreCase(
                att.optionalString(Attributes.INFERNAL_PACT_DISCIPLINE)
                        .or(() -> att.optionalString(Attributes.OPTION))
                        .orElse("")));
    }

    private static boolean canPlayViaInceptor(Game game, View subject, String disciplineKey) {
        if (subject == null || disciplineKey == null || subject.isAnyContested()) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext acp = ACTIVE_CARD_PLAY.get();
        if (acp == null || acp.card() == null || acp.card().isCrypt()) {
            return false;
        }
        String playedCardId = acp.card().id();
        if (playedCardId == null || playedCardId.isBlank()) {
            return false;
        }
        return subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att))
                && "100969".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                && csvContainsIgnoreCase(att.optionalString(Attributes.INCEPTOR_CARDS).orElse(null), playedCardId));
    }

    /**
     * Computes a vampire's effective capacity when targeted or evaluated by an opponent's card,
     * including stacking {@code +2} capacity per active uncontested {@code Orun} ({@code 101331})
     * attached to a Laibon vampire ({@code [LSJ 20051110]} / {@code [LSJ 20051204]} / {@code [ANK 20221208]}).
     *
     * @param game               current game instance
     * @param vampire            target vampire view
     * @param actingControllerId controller UUID of the card/effect inspecting capacity
     * @return effective capacity (base capacity + Orun bonus when inspected by an opponent)
     */
    public static int effectiveCapacityForCardController(Game game, View vampire, UUID actingControllerId) {
        if (vampire == null) {
            return 0;
        }
        if (vampire.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)) {
            return 9;
        }
        int base = vampire.integerValue(Attributes.CAPACITY, 0).value();
        if (game == null || actingControllerId == null
                || Objects.equals(actingControllerId, vampire.optionalId(Attributes.CONTROLLER).orElse(null))
                || !hasSect(Sect.LAIBON).test(game, vampire)) {
            return base;
        }
        int oruns = (int) vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101331".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        return base + (2 * oruns);
    }

    private static boolean canPlayCardsAsBasicDiscipline(Game game, View subject) {
        if (subject == null || subject.isAnyContested()) {
            return false;
        }
        CardPlayClanMatcher.CardPlayContext acp = ACTIVE_CARD_PLAY.get();
        if (acp != null && acp.card() != null && !acp.card().isCrypt()
                && !activeInfernalFamiliars(game, subject).isEmpty()) {
            return true;
        }
        return subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && "200616".equals(subject.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static final ThreadLocal<Boolean> SUPPRESS_INFERNAL_FAMILIAR = new ThreadLocal<>();

    /**
     * Evaluates {@code evaluator} with {@code Infernal Familiar} ({@code 100978}) discipline
     * substitution temporarily suppressed, allowing callers to determine whether a played card's
     * chosen mode actually required {@code Infernal Familiar} ({@code [RTR 20020501]} /
     * {@code [LSJ 20100517]}).
     *
     * @param evaluator predicate supplier to evaluate
     * @return result of {@code evaluator} without Infernal Familiar substitution
     */
    public static boolean evaluateWithoutInfernalFamiliar(BooleanSupplier evaluator) {
        Boolean prev = SUPPRESS_INFERNAL_FAMILIAR.get();
        SUPPRESS_INFERNAL_FAMILIAR.set(Boolean.TRUE);
        try {
            return evaluator.getAsBoolean();
        } finally {
            if (prev == null) {
                SUPPRESS_INFERNAL_FAMILIAR.remove();
            } else {
                SUPPRESS_INFERNAL_FAMILIAR.set(prev);
            }
        }
    }

    /**
     * Returns all active, uncontested, unsuppressed {@code Infernal Familiar} ({@code 100978})
     * retainers attached to a ready, uncontested vampire that is allowed to have/use retainers.
     *
     * @param game    the active game, may be null
     * @param subject candidate employing vampire view
     * @return list of active {@code Infernal Familiar} views on {@code subject}
     */
    public static java.util.List<View> activeInfernalFamiliars(Game game, View subject) {
        if (Boolean.TRUE.equals(SUPPRESS_INFERNAL_FAMILIAR.get())
                || subject == null
                || subject.isAnyContested()
                || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !isVampire().test(game, subject)
                || subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
            return java.util.List.of();
        }
        return subject.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att))
                        && "100978".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
    }

    private static boolean meetsDisciplineLevel(DisciplineLevel level, boolean superiorOnly) {
        return superiorOnly ? level == DisciplineLevel.SUPERIOR : level != DisciplineLevel.NONE;
    }

    /**
     * Resolves {@code subject}'s evaluated {@link Clan} from {@link Attributes#CLAN}
     * (incorporating all direct, attached, and global {@link net.vekn.vtes.effects.AttributeEffect}s).
     *
     * @param subject candidate view, may be {@code null}
     * @return optional evaluated {@link Clan}
     */
    public static Optional<Clan> evaluatedClan(View subject) {
        if (subject == null) {
            return Optional.empty();
        }
        return Clan.fromName(subject.value(Attributes.CLAN).value());
    }

    /**
     * Requires the subject's evaluated clan (or an active card-play clan override) to match
     * the specified {@link Clan}.
     *
     * @param clan required clan, must not be null
     * @return clan requirement predicate
     */
    public static BiPredicate<Game, View> hasClan(Clan clan) {
        Objects.requireNonNull(clan, "clan is null");
        return (game, subject) -> matchesClan(game, subject, clan, true);
    }

    private static boolean matchesClan(Game game, View subject, Clan clan, boolean requireActivePlayForPlayAs) {
        if (subject == null) {
            return false;
        }
        if (evaluatedClan(subject).filter(clan::equals).isPresent()) {
            return true;
        }
        return matchesCardPlayClanOverride(game, subject, clan, requireActivePlayForPlayAs);
    }

    private static boolean matchesCardPlayClanOverride(
            Game game, View subject, Clan clan, boolean requireActivePlayForPlayAs) {
        CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
        if (matchesCardPlayClanMatchers(game, subject, clan, activePlay)) {
            return true;
        }
        if (!requireActivePlayForPlayAs) {
            return matchesPlayAsClan(subject, clan)
                    || matchesPlayAsAnyClanAndSect(subject, activePlay);
        }
        if (activePlay != null
                && !Boolean.TRUE.equals(SUPPRESS_PLAY_AS_ALIASES.get())
                && !subject.isAnyContested()
                && activePlay.card() != null
                && !activePlay.card().isCrypt()
                && cardDeclaresClan(activePlay.card(), clan)) {
            boolean isMaster = "Master".equals(activePlay.card().get(Card.TYPE));
            if (isMaster
                    ? activePlay.subjectId().equals(subject.controllerId())
                    : subject.id().equals(activePlay.subjectId())) {
                return matchesPlayAsClan(subject, clan)
                        || matchesPlayAsAnyClanAndSect(subject, activePlay);
            }
        }
        return false;
    }

    private static boolean matchesCardPlayClanMatchers(
            Game game, View subject, Clan clan, CardPlayClanMatcher.CardPlayContext activePlay) {
        Card primary = subject.optionalCard().orElse(null);
        if (primary != null) {
            for (CardPlayClanMatcher matcher : primary.cardPlayClanMatchers()) {
                if (matcher.matches(game, subject, clan, activePlay)) {
                    return true;
                }
            }
        }
        Card merged = subject.optionalMergedCard().orElse(null);
        if (merged != null && (primary == null || !merged.id().equals(primary.id()))) {
            for (CardPlayClanMatcher matcher : merged.cardPlayClanMatchers()) {
                if (matcher.matches(game, subject, clan, activePlay)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean cardDeclaresClan(Card card, Clan clan) {
        if (card == null || clan == null) {
            return false;
        }
        String raw = card.get(Card.CLAN);
        if (raw == null || raw.isBlank()) {
            return false;
        }
        for (String token : raw.split("[/,]")) {
            if (Clan.fromName(token).filter(clan::equals).isPresent()) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesPlayAsClan(View subject, Clan clan) {
        if (subject == null
                || !subject.isInPlay()
                || subject.isAnyContested()
                || Boolean.TRUE.equals(SUPPRESS_PLAY_AS_ALIASES.get())) {
            return false;
        }
        String playAs = subject.get(Attributes.PLAY_AS_CLAN);
        if (playAs == null || playAs.isBlank()) {
            return false;
        }
        for (String token : playAs.split(",")) {
            if (Clan.fromName(token).filter(clan::equals).isPresent()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Requires the subject to satisfy a card's clan requirement, matching either
     * its evaluated actual clan ({@link #evaluatedClan(View)}) or any card-play clan
     * override ({@link Card#cardPlayClanMatchers()}, {@link Attributes#PLAY_AS_CLAN},
     * {@link Attributes#PLAY_AS_ANY_CLAN_AND_SECT}).
     *
     * @param clan required clan, must not be null
     * @return clan-requirement predicate for playing cards
     */
    public static BiPredicate<Game, View> meetsClanRequirement(Clan clan) {
        Objects.requireNonNull(clan, "clan is null");
        return (game, subject) -> matchesClan(game, subject, clan, false);
    }

    /**
     * Requires the subject's evaluated clan (or active card-play clan override) to match
     * at least one of the specified {@link Clan}s.
     *
     * @param clans allowed clans, must not be null
     * @return multi-clan requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyClan(Clan... clans) {
        Objects.requireNonNull(clans, "clans is null");
        List<Clan> allowed = List.of(clans);
        return (game, subject) -> {
            if (subject == null || allowed.isEmpty()) {
                return false;
            }
            Optional<Clan> actual = evaluatedClan(subject);
            if (actual.isPresent() && allowed.contains(actual.get())) {
                return true;
            }
            for (Clan candidate : allowed) {
                if (matchesCardPlayClanOverride(game, subject, candidate, true)) {
                    return true;
                }
            }
            return false;
        };
    }

    /**
     * Requires the subject to belong to a clan other than the specified {@link Clan}.
     *
     * @param clan excluded clan, must not be null
     * @return negative clan requirement predicate
     */
    public static BiPredicate<Game, View> hasNotClan(Clan clan) {
        Objects.requireNonNull(clan, "clan is null");
        return (game, subject) -> evaluatedClan(subject).filter(actual -> actual != clan).isPresent();
    }

    /**
     * Requires the subject's evaluated Path of Enlightenment to match the specified
     * path.
     *
     * @param path required path name, must not be null
     * @return path requirement predicate
     */
    public static BiPredicate<Game, View> hasPath(String path) {
        Objects.requireNonNull(path, "path is null");
        return (game, subject) -> subject != null && path.equals(subject.value(Card.PATH).value());
    }

    /**
     * Requires the subject's evaluated Path of Enlightenment to match any of the
     * specified paths.
     *
     * @param paths allowed path names, must not be null
     * @return multi-path requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyPath(String... paths) {
        Objects.requireNonNull(paths, "paths is null");
        return (game, subject) -> subject != null
                && Arrays.asList(paths).contains(subject.value(Card.PATH).value());
    }

    /**
     * Requires the subject's evaluated political sect to match the specified sect.
     *
     * @param sect required sect, must not be null
     * @return sect requirement predicate
     */
    public static BiPredicate<Game, View> hasSect(Sect sect) {
        Objects.requireNonNull(sect, "sect is null");
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (isTegyriusAllegianceCamarilla(subject)) {
                return sect == Sect.CAMARILLA;
            }
            if (isVladMeetsSectOrTitle(game, subject)) {
                return true;
            }
            if (net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsSect(subject, sect)) {
                return true;
            }
            if (sect == Sect.CAMARILLA
                    && ((isMergedKemintiriAdv(subject) && isActiveMinionCardPlayBy(subject))
                    || isVictorGerard(game, subject))) {
                return true;
            }
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            if ((activePlay != null && cardDeclaresSect(activePlay.card(), sect)
                    && matchesPlayAsAnyClanAndSect(subject, activePlay))
                    || isPetaniquaAdvWerewolfRecruit(subject)
                    || isWinterlichChangelingRecruit(game, subject)) {
                return true;
            }
            if (subject.optionalCard().map(Card::isAlly).orElse(false)) {
                PlayAsVampireContext pav = activePlayAsVampire(subject);
                if (pav != null && pav.sect() == sect) {
                    return true;
                }
                // [ANK 20230417]: Library Card.SECT on an ally is a recruit requirement, NOT an in-play sect.
                String rawEntitySect = subject.optionalEntityString(Attributes.SECT).orElse(null);
                return rawEntitySect != null && sect.name().equalsIgnoreCase(rawEntitySect.trim());
            }
            return subject.enumValue(Attributes.SECT, Sect.class).value() == sect;
        };
    }

    private static boolean cardDeclaresSect(Card card, Sect sect) {
        if (card == null || sect == null) {
            return false;
        }
        String raw = card.get(Card.SECT);
        if (raw == null || raw.isBlank()) {
            // Many sect-restricted library cards (e.g. Hand Intervention 100881) enforce sect
            // in their usable() predicate without duplicating Card.SECT metadata.
            return true;
        }
        for (String token : raw.split("[/,]")) {
            if (sect.name().equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Requires the subject's evaluated political sect to match any of the specified
     * sects.
     *
     * @param sects allowed sects, must not be null
     * @return multi-sect requirement predicate
     */
    public static BiPredicate<Game, View> hasAnySect(Sect... sects) {
        Objects.requireNonNull(sects, "sects is null");
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            java.util.List<Sect> allowed = Arrays.asList(sects);
            if (isTegyriusAllegianceCamarilla(subject)) {
                return allowed.contains(Sect.CAMARILLA);
            }
            if (isVladMeetsSectOrTitle(game, subject)) {
                return true;
            }
            if (allowed.stream().anyMatch(s ->
                    net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsSect(subject, s))) {
                return true;
            }
            if (allowed.contains(Sect.CAMARILLA)
                    && ((isMergedKemintiriAdv(subject) && isActiveMinionCardPlayBy(subject))
                    || isVictorGerard(game, subject))) {
                return true;
            }
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            if ((activePlay != null && allowed.stream().anyMatch(s -> cardDeclaresSect(activePlay.card(), s))
                    && matchesPlayAsAnyClanAndSect(subject, activePlay))
                    || isWinterlichChangelingRecruit(game, subject)) {
                return true;
            }
            if (subject.optionalCard().map(Card::isAlly).orElse(false)) {
                PlayAsVampireContext pav = activePlayAsVampire(subject);
                if (pav != null && pav.sect() != null) {
                    return allowed.contains(pav.sect());
                }
                String rawEntitySect = subject.optionalEntityString(Attributes.SECT).orElse(null);
                if (rawEntitySect == null || rawEntitySect.isBlank()) {
                    return false;
                }
                return allowed.stream().anyMatch(s -> s.name().equalsIgnoreCase(rawEntitySect.trim()));
            }
            Sect actual = subject.enumValue(Attributes.SECT, Sect.class).value();
            return actual != null && allowed.contains(actual);
        };
    }

    /**
     * Requires the subject to belong to a sect other than the specified sect.
     *
     * @param sect excluded sect, must not be null
     * @return negative sect requirement predicate
     */
    public static BiPredicate<Game, View> hasNotSect(Sect sect) {
        Objects.requireNonNull(sect, "sect is null");
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (isTegyriusAllegianceCamarilla(subject)) {
                return sect != Sect.CAMARILLA;
            }
            if (subject.optionalCard().map(Card::isAlly).orElse(false)) {
                PlayAsVampireContext pav = activePlayAsVampire(subject);
                if (pav != null && pav.sect() != null) {
                    return pav.sect() != sect;
                }
                String rawEntitySect = subject.optionalEntityString(Attributes.SECT).orElse(null);
                if (rawEntitySect == null || rawEntitySect.isBlank()) {
                    return false;
                }
                return !sect.name().equalsIgnoreCase(rawEntitySect.trim());
            }
            Sect actual = subject.enumValue(Attributes.SECT, Sect.class).value();
            return actual != null && actual != sect;
        };
    }

    /**
     * Requires the subject's evaluated political title to match the specified
     * title.
     *
     * @param title required title, must not be null
     * @return title requirement predicate
     */
    public static BiPredicate<Game, View> hasTitle(Title title) {
        Objects.requireNonNull(title, "title is null");
        return (game, subject) -> {
            if (subject == null || subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                return false;
            }
            if (!subject.isAnyContested()
                    && (countsAsTitleForRequirements(subject, title)
                    || (title == Title.PRINCE && isVictorGerard(game, subject)
                    && subject.enumValue(Attributes.TITLE, Title.class).value() == Title.BARON))) {
                return true;
            }
            if (isVladMeetsSectOrTitle(game, subject)) {
                return true;
            }
            if (net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsTitle(subject, title)) {
                return true;
            }
            if (title == Title.JUSTICAR
                    && isMergedKemintiriAdv(subject) && isActiveMinionCardPlayBy(subject)) {
                return true;
            }
            if (title == Title.PRINCE && hasWillOfTheCouncilPrincePlay(game, subject)) {
                return true;
            }
            if ((title == Title.ARCHBISHOP || title == Title.CARDINAL)
                    && isMatteusFleshSculptor(subject)
                    && (game == null || game.view().currentReferendum().isEmpty())) {
                return true;
            }
            if (title == Title.INNER_CIRCLE && isMergedAlAshradAdv(subject)) {
                return true;
            }
            return subject.enumValue(Attributes.TITLE, Title.class).value() == title;
        };
    }

    /**
     * Requires the subject's evaluated political title to match any of the
     * specified titles.
     *
     * @param titles allowed titles, must not be null
     * @return multi-title requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyTitle(Title... titles) {
        Objects.requireNonNull(titles, "titles is null");
        return (game, subject) -> {
            if (subject == null || subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                return false;
            }
            java.util.List<Title> allowed = Arrays.asList(titles);
            if (!subject.isAnyContested()
                    && (allowed.stream().anyMatch(t -> countsAsTitleForRequirements(subject, t))
                    || (allowed.contains(Title.PRINCE) && isVictorGerard(game, subject)
                    && subject.enumValue(Attributes.TITLE, Title.class).value() == Title.BARON))) {
                return true;
            }
            if (isVladMeetsSectOrTitle(game, subject)) {
                return true;
            }
            if (allowed.stream().anyMatch(t ->
                    net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsTitle(subject, t))) {
                return true;
            }
            if (allowed.contains(Title.JUSTICAR)
                    && isMergedKemintiriAdv(subject) && isActiveMinionCardPlayBy(subject)) {
                return true;
            }
            if (allowed.contains(Title.PRINCE) && hasWillOfTheCouncilPrincePlay(game, subject)) {
                return true;
            }
            if ((allowed.contains(Title.ARCHBISHOP) || allowed.contains(Title.CARDINAL))
                    && isMatteusFleshSculptor(subject)
                    && (game == null || game.view().currentReferendum().isEmpty())) {
                return true;
            }
            if (allowed.contains(Title.INNER_CIRCLE) && isMergedAlAshradAdv(subject)) {
                return true;
            }
            Title actual = subject.enumValue(Attributes.TITLE, Title.class).value();
            return actual != null && allowed.contains(actual);
        };
    }

    /**
     * Requires the subject to actually hold one of the specified political titles
     * (ignoring card-play requirement aliases such as {@link Attributes#COUNTS_AS_TITLE_FOR_REQUIREMENTS}).
     * Use this for in-play targeting, Master card conditions, and passive bonuses rather than
     * minion card-play requirements.
     *
     * @param titles allowed actual titles, must not be null
     * @return actual-title predicate
     */
    public static BiPredicate<Game, View> hasActualTitle(Title... titles) {
        Objects.requireNonNull(titles, "titles is null");
        java.util.List<Title> allowed = Arrays.asList(titles);
        return (game, subject) -> {
            if (subject == null
                    || subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                    || hasTwoNoConfidence(subject)) {
                return false;
            }
            if (allowed.contains(Title.INNER_CIRCLE) && isMergedAlAshradAdv(subject)) {
                return true;
            }
            Title actual = subject.enumValue(Attributes.TITLE, Title.class).value();
            return actual != null && allowed.contains(actual);
        };
    }

    /**
     * Requires the subject to actually hold any uncontested political title (ignoring
     * card-play requirement aliases such as {@link Attributes#MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS}
     * and {@code vidalMeetsAnyTitle}, while including real merged titles and respecting
     * {@code No Confidence} {@code [LSJ 20080602]}).
     *
     * @return actual-titled requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyActualTitle() {
        return (game, subject) -> subject != null
                && !subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !hasTwoNoConfidence(subject)
                && (isMergedKemintiriAdv(subject)
                || isMergedAlAshradAdv(subject)
                || subject.enumValue(Attributes.TITLE, Title.class).value() != null);
    }

    /**
     * Requires the subject to hold any political title.
     *
     * @return titled requirement predicate
     */
    public static BiPredicate<Game, View> isTitled() {
        return (game, subject) -> subject != null
                && !subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !hasTwoNoConfidence(subject)
                && (isVladMeetsSectOrTitle(game, subject)
                || net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsAnyTitle(subject)
                || isMergedKemintiriAdv(subject)
                || isMergedAlAshradAdv(subject)
                || subject.enumValue(Attributes.TITLE, Title.class).value() != null);
    }

    /**
     * Returns {@code true} if {@code subject} currently has two or more in-play {@code No Confidence}
     * ({@code 101290}) cards attached, suppressing title benefits per {@code [LSJ 20080602]}.
     *
     * @param subject vampire view to inspect
     * @return {@code true} when title benefits are suppressed by No Confidence
     */
    public static boolean hasTwoNoConfidence(View subject) {
        if (subject == null) {
            return false;
        }
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "101290".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count() >= 2;
    }

    private static boolean hasCardFlag(View view, String attribute) {
        if (view == null) {
            return false;
        }
        return view.optionalCard().map(c -> Boolean.parseBoolean(c.get(attribute))).orElse(false)
                || view.optionalMergedCard().map(c -> Boolean.parseBoolean(c.get(attribute))).orElse(false);
    }

    private static boolean countsAsTitleForRequirements(View view, Title title) {
        if (view == null || title == null) {
            return false;
        }
        String name = title.name();
        return view.optionalCard()
                .map(c -> name.equalsIgnoreCase(c.get(Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS)))
                .orElse(false)
                || view.optionalMergedCard()
                .map(c -> name.equalsIgnoreCase(c.get(Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS)))
                .orElse(false);
    }

    /**
     * Requires the subject to hold no political title.
     *
     * @return non-titled requirement predicate
     */
    public static BiPredicate<Game, View> isNonTitled() {
        return (game, subject) -> subject != null
                && !isMergedKemintiriAdv(subject)
                && !isMergedAlAshradAdv(subject)
                && (subject.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                || subject.enumValue(Attributes.TITLE, Title.class).value() == null);
    }

    /**
     * Requires the subject's evaluated capacity to be greater than or equal to
     * {@code minCapacity}.
     *
     * @param minCapacity minimum capacity threshold
     * @return minimum capacity requirement predicate
     */
    public static BiPredicate<Game, View> hasMinCapacity(int minCapacity) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            PlayAsVampireContext ctx = activePlayAsVampire(subject);
            int capacity = ctx != null && ctx.capacity() > 0
                    ? ctx.capacity()
                    : subject.integerValue(Attributes.CAPACITY, 0).value();
            return capacity >= minCapacity;
        };
    }

    /**
     * Requires the subject's evaluated capacity to be strictly positive and less
     * than or equal to {@code maxCapacity}.
     *
     * @param maxCapacity maximum capacity threshold
     * @return maximum capacity requirement predicate
     */
    public static BiPredicate<Game, View> hasMaxCapacity(int maxCapacity) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            PlayAsVampireContext ctx = activePlayAsVampire(subject);
            int capacity = ctx != null && ctx.capacity() > 0
                    ? ctx.capacity()
                    : subject.integerValue(Attributes.CAPACITY, 0).value();
            return capacity > 0 && capacity <= maxCapacity;
        };
    }

    /**
     * Requires a boolean faction/trait attribute to evaluate to {@code true} on the
     * subject.
     *
     * @param traitAttribute trait attribute key, must not be null
     * @return trait requirement predicate
     */
    public static BiPredicate<Game, View> hasTrait(String traitAttribute) {
        Objects.requireNonNull(traitAttribute, "traitAttribute is null");
        return (game, subject) -> subject != null
                && (subject.booleanValue(traitAttribute, false).value()
                || net.vekn.vtes.cards.crypt.CryptCardHelpers.vidalMeetsTrait(subject, traitAttribute));
    }

    /**
     * Requires the subject to have the Black Hand trait.
     *
     * @return Black Hand requirement predicate
     */
    public static BiPredicate<Game, View> isBlackHand() {
        return (game, subject) -> hasTrait("blackHand").test(game, subject)
                || (game != null && subject != null
                && isVampire().test(game, subject)
                && hasSect(Sect.SABBAT).test(game, subject)
                && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && "101258".equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

    /**
     * Requires the subject to have the Seraph trait.
     *
     * @return Seraph requirement predicate
     */
    public static BiPredicate<Game, View> isSeraph() {
        return hasTrait("seraph");
    }

    /**
     * Requires the subject to have the Infernal trait.
     *
     * @return Infernal requirement predicate
     */
    public static BiPredicate<Game, View> isInfernal() {
        return (game, subject) -> subject != null
                && (subject.optionalBoolean(Attributes.UNLEASH_HELLS_FURY_BLOCKER, false)
                || hasTrait("infernal").test(game, subject));
    }

    /**
     * Returns {@code true} if {@code subject} is a ready uncontested Primogen with an active
     * attached {@code Will of the Council} ({@code 102182}) and is evaluating/playing a minion
     * card requiring a Prince (or currently holds {@link Attributes#WILL_OF_THE_COUNCIL_PRINCE_OVERRIDE}).
     *
     * @param game    current game instance, may be null
     * @param subject candidate minion view, may be null
     * @return {@code true} if Will of the Council satisfies a Prince card-play requirement
     */
    /**
     * Evaluates {@code evaluator} with {@code Will of the Council} ({@code 102182}) Prince
     * card-play substitution temporarily suppressed, allowing play-time hooks to detect whether
     * a card required burning Will of the Council to be legally played.
     *
     * @param evaluator predicate to evaluate
     * @return result of {@code evaluator}
     */
    public static boolean evaluateWithoutWillOfTheCouncil(java.util.function.BooleanSupplier evaluator) {
        Boolean prev = SUPPRESS_WILL_OF_THE_COUNCIL.get();
        SUPPRESS_WILL_OF_THE_COUNCIL.set(Boolean.TRUE);
        try {
            return evaluator.getAsBoolean();
        } finally {
            if (prev == null) {
                SUPPRESS_WILL_OF_THE_COUNCIL.remove();
            } else {
                SUPPRESS_WILL_OF_THE_COUNCIL.set(prev);
            }
        }
    }

    public static boolean hasWillOfTheCouncilPrincePlay(Game game, View subject) {
        if (Boolean.TRUE.equals(SUPPRESS_WILL_OF_THE_COUNCIL.get())
                || subject == null || !subject.isInPlay() || subject.isAnyContested()) {
            return false;
        }
        if (subject.optionalBoolean(Attributes.WILL_OF_THE_COUNCIL_PRINCE_OVERRIDE, false)) {
            return true;
        }
        boolean isPrimogen = subject.enumValue(Attributes.TITLE, Title.class).value() == Title.PRIMOGEN
                || countsAsTitleForRequirements(subject, Title.PRIMOGEN);
        if (!isActiveMinionCardPlayBy(subject) || !isPrimogen) {
            return false;
        }
        return findAttachedWillOfTheCouncil(game, subject).isPresent();
    }

    /**
     * Finds an active, uncontested, unsuppressed {@code Will of the Council} ({@code 102182})
     * attached to {@code subject}.
     *
     * @param game    current game instance, may be null
     * @param subject candidate host minion, may be null
     * @return optional active Will of the Council view
     */
    public static Optional<View> findAttachedWillOfTheCouncil(Game game, View subject) {
        if (subject == null) {
            return Optional.empty();
        }
        return subject.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att))
                        && "102182".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst();
    }

    /**
     * Requires the subject to have the Red List trait.
     *
     * @return Red List requirement predicate
     */
    public static BiPredicate<Game, View> isRedList() {
        return (game, subject) -> subject != null
                && !subject.optionalBoolean(Attributes.RED_LIST_REMOVED_OVERRIDE, false)
                && hasTrait("redList").test(game, subject);
    }

    /**
     * Requires the subject not to have the sterile trait.
     *
     * @return non-sterile requirement predicate
     */
    public static BiPredicate<Game, View> isNonSterile() {
        return (game, subject) -> subject != null && !subject.booleanValue("sterile", false).value();
    }

    /**
     * Requires the subject to have the Sterile trait.
     *
     * @return Sterile requirement predicate
     */
    public static BiPredicate<Game, View> isSterile() {
        return hasTrait(Card.STERILE);
    }

    /**
     * Requires the subject to have the Scarce trait.
     *
     * @return Scarce requirement predicate
     */
    public static BiPredicate<Game, View> isScarce() {
        return hasTrait(Card.SCARCE);
    }

    /**
     * Requires the subject to have the Blood Cursed trait.
     *
     * @return Blood Cursed requirement predicate
     */
    public static BiPredicate<Game, View> isBloodCursed() {
        return hasTrait(Card.BLOOD_CURSED);
    }

    /**
     * Requires the subject NOT to have the Blood Cursed trait (eligible to commit diablerie).
     *
     * @return non-Blood-Cursed requirement predicate
     */
    public static BiPredicate<Game, View> isNotBloodCursed() {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (game != null && game.hasView(game.id())
                    && game.view().optionalBoolean(Attributes.TAJDID_ACTIVE, false)
                    && hasClan(Clan.BANU_HAQIM).test(game, subject)) {
                return true;
            }
            return !subject.booleanValue(Card.BLOOD_CURSED, false).value();
        };
    }

    /**
     * Returns the slave master clan for {@code subject} if it is a Slave minion.
     *
     * @param subject the minion view, may be null
     * @return optional master clan name
     */
    public static Optional<String> slaveClanOf(View subject) {
        if (subject == null || subject.optionalBoolean("slaveFreed", false)) {
            return Optional.empty();
        }
        return subject.optionalString(Card.SLAVE_CLAN)
                .filter(s -> !s.isBlank())
                .or(() -> subject.optionalCard().flatMap(Card::slaveClan));
    }

    /**
     * Requires the subject to be a Slave minion.
     *
     * @return Slave requirement predicate
     */
    public static BiPredicate<Game, View> isSlave() {
        return (game, subject) -> slaveClanOf(subject).isPresent();
    }

    /**
     * Enforces the VTES {@code Slave} directed-action rule: returns {@code true} for
     * non-slave minions, and for slave minions requires that their controller currently
     * controls at least one ready member of their master clan.
     *
     * @return slave directed-action eligibility predicate
     */
    public static BiPredicate<Game, View> slaveMayTakeDirectedAction() {
        return (game, subject) -> {
            Optional<String> masterClanOpt = slaveClanOf(subject);
            if (masterClanOpt.isEmpty()) {
                return true;
            }
            if (game == null || subject == null) {
                return false;
            }
            UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
            if (controllerId == null) {
                return false;
            }
            Optional<Clan> masterClan = Clan.fromName(masterClanOpt.get());
            if (masterClan.isEmpty()) {
                return false;
            }
            Clan requiredMasterClan = masterClan.get();
            return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !v.isContested()
                    && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && isMinion().test(game, v)
                    && hasClan(requiredMasterClan).test(game, v));
        };
    }

    /**
     * Requires the subject minion to have at least one attached {@code Vehicle} equipment card.
     *
     * @return attached-vehicle requirement predicate
     */
    public static BiPredicate<Game, View> hasAttachedVehicle() {
        return (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && v.optionalCard().map(Card::isVehicle).orElse(false));
    }

    /**
     * Requires the subject card/entity to have the {@code Trophy} keyword.
     *
     * @return trophy predicate
     */
    public static BiPredicate<Game, View> isTrophy() {
        return (game, subject) -> subject != null && subject.optionalCard().map(Card::isTrophy).orElse(false);
    }

    /**
     * Requires the subject card/entity to have the {@code Gehenna} keyword.
     *
     * @return Gehenna predicate
     */
    public static BiPredicate<Game, View> isGehenna() {
        return (game, subject) -> subject != null && subject.optionalCard().map(Card::isGehenna).orElse(false);
    }

    /**
     * Requires at least one {@code Gehenna} Event card to currently be in play.
     *
     * @return Gehenna-in-play predicate
     */
    public static BiPredicate<Game, View> hasGehennaEventInPlay() {
        return (game, subject) -> game != null && game.views()
                .anyMatch(v -> v.isInPlay() && v.optionalCard().map(Card::isGehenna).orElse(false));
    }

    /**
     * Requires the subject to be an {@code Advanced} vampire.
     *
     * @return advanced vampire predicate
     */
    public static BiPredicate<Game, View> isAdvanced() {
        return (game, subject) -> subject != null
                && (subject.optionalCard().map(Card::isAdvanced).orElse(false)
                || subject.booleanValue(Card.ADVANCED, false).value());
    }

    /**
     * Requires the subject to be a {@code Merged} vampire.
     *
     * @return merged vampire predicate
     */
    public static BiPredicate<Game, View> isMerged() {
        return (game, subject) -> subject != null && subject.optionalBoolean(Attributes.MERGED, false);
    }

    /**
     * Requires {@code subject} to be a vampire eligible to receive a {@code Master: Discipline}
     * skill card for {@code discipline} (i.e. does not already possess that discipline at
     * {@link DisciplineLevel#SUPERIOR}).
     *
     * @param discipline 3-letter discipline code or full name
     * @return discipline-master eligibility predicate
     */
    public static BiPredicate<Game, View> canReceiveDisciplineMaster(String discipline) {
        String normalized = discipline != null && discipline.length() == 3
                ? DisciplineHelper.toDiscipline(discipline)
                : discipline;
        return (game, subject) -> game != null
                && subject != null
                && normalized != null
                && isVampire().test(game, subject)
                && effectiveDisciplineLevel(subject, normalized) != DisciplineLevel.SUPERIOR;
    }

    /**
     * Requires {@code subject} to be permitted to have a Contract card placed on them
     * (rejecting minions with {@link Attributes#CONTRACTS_FORBIDDEN} such as {@code Iliana}).
     *
     * @return contract-eligibility requirement predicate
     */
    public static BiPredicate<Game, View> canReceiveContract() {
        return (game, subject) -> subject != null
                && subject.integerValue(Attributes.CONTRACTS_FORBIDDEN, 0).value() <= 0;
    }

    /**
     * Requires the current game phase to match {@code phase}.
     *
     * @param phase required turn phase, must not be null
     * @return phase requirement predicate
     */
    public static BiPredicate<Game, View> inPhase(Phase phase) {
        Objects.requireNonNull(phase, "phase is null");
        return (game, subject) -> game != null && game.view().phase() == phase;
    }

    /**
     * Requires the current game phase to match at least one of the listed phases.
     *
     * @param phases allowed turn phases, must not be null
     * @return multi-phase requirement predicate
     */
    public static BiPredicate<Game, View> inAnyPhase(Phase... phases) {
        Objects.requireNonNull(phases, "phases is null");
        return (game, subject) -> game != null && Arrays.asList(phases).contains(game.view().phase());
    }

    /**
     * Requires the current game window to match {@code window}.
     *
     * @param window required game window, must not be null
     * @return window requirement predicate
     */
    public static BiPredicate<Game, View> inWindow(GameWindow window) {
        Objects.requireNonNull(window, "window is null");
        return (game, subject) -> game != null && game.view().currentWindow() == window;
    }

    /**
     * Requires the current game window not to match any of the given {@code windows}.
     *
     * @param windows disallowed game windows, must not be null
     * @return negated window requirement predicate
     */
    public static BiPredicate<Game, View> notInWindow(GameWindow... windows) {
        Objects.requireNonNull(windows, "windows is null");
        List<GameWindow> excluded = List.of(windows);
        return (game, subject) -> game != null && !excluded.contains(game.view().currentWindow());
    }

    /**
     * Requires no currently open stack {@link GameActionView} in the game.
     *
     * @return no-active-game-action requirement predicate
     */
    public static BiPredicate<Game, View> noActiveGameAction() {
        return (game, subject) -> game != null && game.view().currentGameAction().isEmpty();
    }

    /**
     * Requires the game not to be in a {@link GameWindow#CANCEL_WINDOW} or
     * {@link GameWindow#PAY_COST} interrupt window and to have no open stack
     * {@link GameActionView}.
     *
     * @return non-interrupt-window requirement predicate
     */
    public static BiPredicate<Game, View> notInInterruptWindow() {
        return allOf(notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST), noActiveGameAction());
    }

    /**
     * Requires the subject not to be contested (neither in {@link Region#CONTESTED}
     * nor marked {@link Attributes#CONTESTED_IN_PLAY}).
     *
     * @return uncontested subject requirement predicate
     */
    public static BiPredicate<Game, View> notAnyContested() {
        return (game, subject) -> subject != null && !subject.isAnyContested();
    }

    /**
     * Requires the subject not to have consumed the given once-per-turn usage {@code key}.
     *
     * @param key usage key, must not be null
     * @return keyed once-per-turn subject usage predicate
     */
    public static BiPredicate<Game, View> notUsedThisTurn(String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, subject) -> subject != null && !subject.isUsedThisTurn(key);
    }

    /**
     * Requires the subject not to have consumed the given once-per-round usage {@code key}.
     *
     * @param key usage key, must not be null
     * @return keyed once-per-round subject usage predicate
     */
    public static BiPredicate<Game, View> notUsedInRound(String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, subject) -> subject != null && !subject.isUsedInRound(key);
    }

    /**
     * Requires the subject to reside in the specified {@link Region}.
     *
     * @param region required region, must not be null
     * @return region requirement predicate
     */
    public static BiPredicate<Game, View> inRegion(Region region) {
        Objects.requireNonNull(region, "region is null");
        return (game, subject) -> subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == region;
    }

    /**
     * Requires the subject to be in {@link Region#READY} and not contested.
     *
     * @return ready requirement predicate
     */
    public static BiPredicate<Game, View> isReady() {
        return (game, subject) -> subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested();
    }

    /**
     * Requires the subject to be in {@link Region#TORPOR} and not contested.
     *
     * @return torpor requirement predicate
     */
    public static BiPredicate<Game, View> isInTorpor() {
        return (game, subject) -> subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !subject.isAnyContested();
    }

    /**
     * Requires the subject not to be locked.
     *
     * @return unlocked requirement predicate
     */
    public static BiPredicate<Game, View> isUnlocked() {
        return (game, subject) -> subject != null && !subject.optionalBoolean(Attributes.LOCKED, false);
    }

    /**
     * Requires the subject to be currently locked.
     *
     * @return locked requirement predicate
     */
    public static BiPredicate<Game, View> isLocked() {
        return (game, subject) -> subject != null && subject.optionalBoolean(Attributes.LOCKED, false);
    }

    /**
     * Requires the subject to be in {@link Region#READY}, not contested, and
     * unlocked.
     *
     * @return ready and unlocked requirement predicate
     */
    public static BiPredicate<Game, View> isReadyAndUnlocked() {
        return (game, subject) -> subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && !subject.optionalBoolean(Attributes.LOCKED, false);
    }

    /**
     * Requires the subject to have at least {@code minBlood} blood counters (without invoking
     * card-play cost modifiers).
     *
     * @param minBlood minimum required blood counters
     * @return blood-counter requirement predicate
     */
    public static BiPredicate<Game, View> hasBlood(int minBlood) {
        return (game, subject) -> subject != null
                && !subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                && subject.optionalInteger(Attributes.BLOOD, 0) >= minBlood;
    }

    /**
     * Requires the subject minion to have at least {@code amount} raw blood (or life when
     * paying blood with life) on itself, completely ignoring card-cost reducers per
     * {@code [ANK 20210226]} (for card text effects such as "Burn 1 blood to...").
     *
     * @param amount required raw blood to burn
     * @return raw blood requirement predicate
     */
    public static BiPredicate<Game, View> hasRawBlood(int amount) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (amount <= 0) {
                return true;
            }
            if (subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                    && !canPlayCardsAsBasicDiscipline(game, subject)) {
                return false;
            }
            int available = paysBloodWithLife(subject)
                    ? subject.optionalInteger(Attributes.LIFE, 0)
                    : subject.optionalInteger(Attributes.BLOOD, 0);
            return available >= amount;
        };
    }

    /**
     * Requires the subject minion to be able to pay both the card's printed blood cost
     * (subject to card-cost reducers) AND an additional un-reducible effect blood burn
     * (e.g., {@code Mole's Tunneling [SPI]} per {@code [ANK 20210226]}).
     *
     * @param cardBloodCost   printed blood cost of the card (subject to cost reductions)
     * @param effectBloodBurn un-reducible effect blood burn amount
     * @return combined affordability predicate
     */
    public static BiPredicate<Game, View> canPayCardBloodAndBurnRawBlood(int cardBloodCost, int effectBloodBurn) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if ((cardBloodCost > 0 || effectBloodBurn > 0)
                    && subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                    && !canPlayCardsAsBasicDiscipline(game, subject)) {
                return false;
            }
            int available = paysBloodWithLife(subject)
                    ? subject.optionalInteger(Attributes.LIFE, 0)
                    : subject.optionalInteger(Attributes.BLOOD, 0);
            if (available < effectBloodBurn) {
                return false;
            }
            if (game == null) {
                return available >= cardBloodCost + effectBloodBurn;
            }
            PlayerView payingPlayer = subject.type() == EntityType.PLAYER
                    ? subject.as(PlayerView.class)
                    : subject.optionalId(Attributes.CONTROLLER)
                    .map(id -> game.getView(id, PlayerView.class))
                    .orElse(null);
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            Card activeCard = activePlay != null && subject.id().equals(activePlay.subjectId())
                    ? activePlay.card()
                    : null;
            net.vekn.vtes.enums.GameActionType activeType = activePlay != null
                    && subject.id().equals(activePlay.subjectId())
                    ? activePlay.actionType()
                    : null;
            CostContext cardCtx = new CostContext(
                    game, activeCard, null, activeType, subject, payingPlayer, null,
                    cardBloodCost, 0, 0, 0);
            if (!CardCostCalculator.canPayEffectiveCost(cardCtx)) {
                return false;
            }
            int effectiveCardBlood = CardCostCalculator.effectiveCost(cardCtx).bloodCost();
            return available >= effectiveCardBlood + effectBloodBurn;
        };
    }

    /**
     * Requires the subject minion to have at least {@code cost} blood counters.
     *
     * @param cost required blood cost
     * @return blood cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayBlood(int cost) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (cost > 0 && subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                    && !canPlayCardsAsBasicDiscipline(game, subject)) {
                return false;
            }
            if (game == null) {
                int available = paysBloodWithLife(subject)
                        ? subject.optionalInteger(Attributes.LIFE, 0)
                        : subject.optionalInteger(Attributes.BLOOD, 0);
                return available >= cost;
            }
            PlayerView payingPlayer = subject.type() == EntityType.PLAYER
                    ? subject.as(PlayerView.class)
                    : subject.optionalId(Attributes.CONTROLLER)
                    .map(id -> game.getView(id, PlayerView.class))
                    .orElse(null);
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            Card activeCard = activePlay != null && subject.id().equals(activePlay.subjectId())
                    ? activePlay.card()
                    : null;
            net.vekn.vtes.enums.GameActionType activeType = activePlay != null
                    && subject.id().equals(activePlay.subjectId())
                    ? activePlay.actionType()
                    : null;
            String activeDefId = ACTIVE_GAME_ACTION_DEF_ID.get();
            net.vekn.vtes.effects.definitions.GameActionDefinition activeDef =
                    activeDefId != null && game.gameActionDefinitions() != null
                            ? game.gameActionDefinitions().findById(activeDefId).orElse(null)
                            : null;
            CostContext ctx = new CostContext(
                    game, activeCard, null, activeType, subject, payingPlayer, null,
                    cost, 0, 0, 0, 0, 0, activeDef);
            return CardCostCalculator.canPayEffectiveCost(ctx);
        };
    }

    /**
     * Requires the player (or controlling Methuselah of the subject) to have at
     * least
     * {@code cost} pool counters, accounting for active cost modifiers and
     * alternate cost sources.
     *
     * @param cost required pool cost
     * @return pool cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayPool(int cost) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            PlayerView payingPlayer;
            if (subject.type() == EntityType.PLAYER) {
                payingPlayer = subject.as(PlayerView.class);
            } else if (subject.optionalId(Attributes.CONTROLLER).isEmpty()) {
                return false;
            } else {
                payingPlayer = subject.controller().as(PlayerView.class);
            }
            if (game == null) {
                return payingPlayer.pool() >= cost;
            }
            CardPlayClanMatcher.CardPlayContext activePlay = ACTIVE_CARD_PLAY.get();
            Card activeCard = activePlay != null && subject.id().equals(activePlay.subjectId())
                    ? activePlay.card()
                    : null;
            net.vekn.vtes.enums.GameActionType activeType = activePlay != null
                    && subject.id().equals(activePlay.subjectId())
                    ? activePlay.actionType()
                    : null;
            View payingMinion = subject.type() == EntityType.PLAYER ? null : subject;
            CostContext ctx = new CostContext(
                    game, activeCard, null, activeType, payingMinion, payingPlayer, null,
                    0, cost, 0, 0);
            return CardCostCalculator.canPayEffectiveCost(ctx);
        };
    }

    /**
     * Requires the player (or controlling Methuselah of the subject) to have at
     * least
     * {@code cost} pool counters when playing {@code provider} card, accounting for
     * card-specific cost modifiers (such as {@code Therbold Realty}) and alternate
     * cost sources.
     *
     * @param cost printed pool cost of the provider card
     * @return card-aware pool cost requirement predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate canPayCardPool(int cost) {
        return (game, provider, subject) -> {
            if (subject == null) {
                return false;
            }
            PlayerView payingPlayer;
            if (subject.type() == EntityType.PLAYER) {
                payingPlayer = subject.as(PlayerView.class);
            } else if (subject.optionalId(Attributes.CONTROLLER).isEmpty()) {
                return false;
            } else {
                payingPlayer = subject.controller().as(PlayerView.class);
            }
            if (game == null) {
                return payingPlayer.pool() >= cost;
            }
            Card card = provider != null
                    ? provider.optionalCard().orElse(null)
                    : subject.optionalCard().orElse(null);
            View sourceView = provider != null ? provider : subject;
            CostContext ctx = new CostContext(
                    game, card, sourceView, null, null, payingPlayer, null,
                    0, cost, 0, 0);
            return CardCostCalculator.canPayEffectiveCost(ctx);
        };
    }

    /**
     * Requires the subject Imbued minion to have at least {@code cost} conviction
     * counters.
     *
     * @param cost required conviction cost
     * @return conviction cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayConviction(int cost) {
        return (game, subject) -> subject != null
                && net.vekn.vtes.effects.standard.StandardGameActions.convictionCount(subject) >= cost;
    }

    /**
     * Requires the current top-of-stack game action to exist, not be cancelled, and
     * match the specified {@link GameActionType}.
     *
     * @param actionType required game action type, must not be null
     * @return current action type requirement predicate
     */
    public static BiPredicate<Game, View> currentActionType(GameActionType actionType) {
        Objects.requireNonNull(actionType, "actionType is null");
        return (game, subject) -> game != null && game.view().currentGameAction()
                .filter(action -> action.state() != GameActionState.CANCELLED)
                .map(action -> action.actionType() == actionType)
                .orElse(false);
    }

    /**
     * Requires the current top-of-stack game action to be controlled by a player
     * other than the subject player (or the subject's controller).
     *
     * @return other-player current action requirement predicate
     */
    public static BiPredicate<Game, View> currentActionByOtherPlayer() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().currentGameAction()
                    .map(action -> !playerId.equals(action.controllerId()))
                    .orElse(false);
        };
    }

    /**
     * Requires the subject player (or the subject's controller) to currently hold
     * cancel or reaction priority in the game.
     *
     * @return priority player requirement predicate
     */
    public static BiPredicate<Game, View> hasPriority() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().priorityPlayerId()
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the subject player (or the subject's controller) to be the currently
     * active player in the game.
     *
     * @return active-player requirement predicate
     */
    public static BiPredicate<Game, View> isActivePlayer() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().optionalId(Attributes.ACTIVE_PLAYER)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the subject player (or the subject's controller) to have at least
     * 1 master phase action remaining.
     *
     * @return master action requirement predicate
     */
    public static BiPredicate<Game, View> hasMasterAction() {
        return hasMasterActions(1);
    }

    /**
     * Requires the subject player (or the subject's controller) to have at least
     * {@code minCount} master phase actions remaining.
     *
     * @param minCount minimum required master phase actions
     * @return master actions count requirement predicate
     */
    public static BiPredicate<Game, View> hasMasterActions(int minCount) {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null
                    && game.getView(playerId, PlayerView.class).masterActions() >= minCount;
        };
    }

    /**
     * Requires an active ongoing minion action to be present on
     * {@link net.vekn.vtes.views.GameView#currentAction()}.
     *
     * @return active-action requirement predicate
     */
    public static BiPredicate<Game, View> hasActiveAction() {
        return (game, subject) -> game != null && game.view().currentAction().isPresent();
    }

    /**
     * Requires an active ongoing minion action still at its announcement step
     * ({@link ActionState#AS_THE_ACTION_IS_ANNOUNCED}).
     *
     * @return action-announced requirement predicate
     */
    public static BiPredicate<Game, View> asActionIsAnnounced() {
        return (game, subject) -> game != null && game.view().currentAction()
                .map(action -> action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED)
                .orElse(false);
    }

    /**
     * Requires an active ongoing minion action whose current {@link ActionState}
     * matches any
     * value in {@code states}.
     *
     * @param states allowed action states, must not be null
     * @return action state requirement predicate
     */
    public static BiPredicate<Game, View> inActionState(ActionState... states) {
        Objects.requireNonNull(states, "states is null");
        for (ActionState state : states) {
            Objects.requireNonNull(state, "state element is null");
        }
        return (game, subject) -> game != null && game.view().currentAction()
                .map(ActionView::state)
                .map(actual -> Arrays.asList(states).contains(actual))
                .orElse(false);
    }

    /**
     * Requires an active ongoing minion action of the specified {@link ActionKind}.
     *
     * @param kind required action kind, must not be null
     * @return action kind requirement predicate
     */
    public static BiPredicate<Game, View> isActionKind(ActionKind kind) {
        Objects.requireNonNull(kind, "kind is null");
        return (game, subject) -> game != null && game.view().currentAction()
                .map(action -> action.actionKind() == kind)
                .orElse(false);
    }

    /**
     * Requires the active ongoing minion action to be a bleed action.
     *
     * @return bleed action requirement predicate
     */
    public static BiPredicate<Game, View> isBleedAction() {
        return isActionKind(ActionKind.BLEED);
    }

    /**
     * Requires the active ongoing minion action to be a hunt action.
     *
     * @return hunt action requirement predicate
     */
    public static BiPredicate<Game, View> isHuntAction() {
        return isActionKind(ActionKind.HUNT);
    }

    /**
     * Requires the active ongoing minion action to be a political action.
     *
     * @return political action requirement predicate
     */
    public static BiPredicate<Game, View> isPoliticalAction() {
        return isActionKind(ActionKind.POLITICAL);
    }

    /**
     * Requires the active ongoing minion action to be a rescue action.
     *
     * @return rescue action requirement predicate
     */
    public static BiPredicate<Game, View> isRescueAction() {
        return isActionKind(ActionKind.RESCUE);
    }

    /**
     * Requires the active ongoing minion action to be a diablerie action.
     *
     * @return diablerie action requirement predicate
     */
    public static BiPredicate<Game, View> isDiablerieAction() {
        return isActionKind(ActionKind.DIABLERIE);
    }

    /**
     * Requires the active ongoing minion action to be directed at another
     * Methuselah.
     *
     * @return directed action requirement predicate
     */
    public static BiPredicate<Game, View> isDirectedAction() {
        return (game, subject) -> game != null && game.view().currentAction()
                .map(ActionView::isDirected)
                .orElse(false);
    }

    /**
     * Requires the active ongoing minion action to be undirected.
     *
     * @return undirected action requirement predicate
     */
    public static BiPredicate<Game, View> isUndirectedAction() {
        return (game, subject) -> game != null && game.view().currentAction()
                .map(action -> !action.isDirected())
                .orElse(false);
    }

    /**
     * Requires the active ongoing minion action to be directed specifically at the
     * subject's
     * player (or controller), including controllers of targeted minions or
     * permanents.
     *
     * @return directed-at-controller requirement predicate
     */
    public static BiPredicate<Game, View> isDirectedAtController() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            if (game == null || playerId == null) {
                return false;
            }
            return game.view().currentAction()
                    .filter(ActionView::isDirected)
                    .flatMap(ActionView::effectiveTargetPlayerId)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the subject player (or controller) to currently hold impulse on the
     * active
     * referendum (when one is open) or ongoing minion action, while no
     * {@link GameWindow#CANCEL_WINDOW}
     * or open stack {@code GameAction} is blocking impulse.
     *
     * @return impulse requirement predicate
     */
    public static BiPredicate<Game, View> hasImpulse() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            if (game == null || playerId == null) {
                return false;
            }
            if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                    || game.view().currentGameAction().isPresent()) {
                return false;
            }
            Optional<ReferendumView> currentRef = game.view().currentReferendum();
            if (currentRef.isPresent()) {
                return currentRef.get()
                        .impulsePlayerId()
                        .map(playerId::equals)
                        .orElse(false);
            }
            return game.view().currentAction()
                    .flatMap(ActionView::impulsePlayerId)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires an active {@link ReferendumView} in the game.
     *
     * @return active referendum requirement predicate
     */
    public static BiPredicate<Game, View> hasActiveReferendum() {
        return (game, subject) -> game != null && game.view().currentReferendum().isPresent();
    }

    /**
     * Requires an active {@link ReferendumView} backed by a parent political
     * {@link ActionView}.
     *
     * @return active political referendum requirement predicate
     */
    public static BiPredicate<Game, View> hasActivePoliticalReferendum() {
        return (game, subject) -> game != null && game.view().currentReferendum()
                .flatMap(ReferendumView::actionId)
                .isPresent();
    }

    /**
     * Requires an active {@link ReferendumView} in {@link ReferendumState#POLLING} that is not
     * marked {@link Attributes#AUTO_PASSED}.
     *
     * @return interactive polling referendum requirement predicate
     */
    public static BiPredicate<Game, View> isPollingReferendum() {
        return (game, subject) -> game != null && game.view().currentReferendum()
                .filter(r -> r.state() == ReferendumState.POLLING
                        && !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                .isPresent();
    }

    /**
     * Requires an active {@link ReferendumView} whose current
     * {@link ReferendumState} matches
     * any value in {@code states}.
     *
     * @param states allowed referendum states, must not be null
     * @return referendum state requirement predicate
     */
    public static BiPredicate<Game, View> inReferendumState(ReferendumState... states) {
        Objects.requireNonNull(states, "states is null");
        for (ReferendumState state : states) {
            Objects.requireNonNull(state, "state element is null");
        }
        return (game, subject) -> game != null && game.view().currentReferendum()
                .map(ReferendumView::state)
                .map(actual -> Arrays.asList(states).contains(actual))
                .orElse(false);
    }

    /**
     * Requires the active referendum's resolved outcome to be
     * {@link ReferendumOutcome#PASSED}.
     *
     * @return referendum passed requirement predicate
     */
    public static BiPredicate<Game, View> referendumPassed() {
        return (game, subject) -> game != null && game.view().currentReferendum()
                .flatMap(ReferendumView::outcome)
                .map(ReferendumOutcome.PASSED::equals)
                .orElse(false);
    }

    /**
     * Requires the active referendum's resolved outcome to be
     * {@link ReferendumOutcome#FAILED}.
     *
     * @return referendum failed requirement predicate
     */
    public static BiPredicate<Game, View> referendumFailed() {
        return (game, subject) -> game != null && game.view().currentReferendum()
                .flatMap(ReferendumView::outcome)
                .map(ReferendumOutcome.FAILED::equals)
                .orElse(false);
    }

    /**
     * Requires the subject player (or subject's controller) to currently control
     * The Edge.
     *
     * @return Edge control requirement predicate
     */
    public static BiPredicate<Game, View> controlsEdge() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().hasEdge(playerId);
        };
    }

    /**
     * Requires an active referendum in {@link ReferendumState#POLLING} where at
     * least one
     * ready vampire has cast votes or Priscus ballots.
     *
     * @return voted-vampire existence requirement predicate
     */
    public static BiPredicate<Game, View> hasReferendumVotedVampire() {
        BiPredicate<Game, View> readyVampire = allOf(isVampire(), isReady());
        return (game, subject) -> {
            if (game == null) {
                return false;
            }
            ReferendumView ref = game.view().currentReferendum().orElse(null);
            if (ref == null || ref.state() != ReferendumState.POLLING) {
                return false;
            }
            return game.views()
                    .anyMatch(v -> readyVampire.test(game, v) && ref.hasMinionCastVotesOrBallots(v.id()));
        };
    }

    /**
     * Requires at least one active (non-ousted) opponent Methuselah with strictly
     * more pool
     * than the subject player (or subject's controller).
     *
     * @return richer-opponent existence requirement predicate
     */
    public static BiPredicate<Game, View> existsOtherPlayerWithMorePool() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            if (game == null || playerId == null) {
                return false;
            }
            PlayerView controller = game.views()
                    .filter(v -> playerId.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .findFirst()
                    .orElse(null);
            if (controller == null || controller.isOusted()) {
                return false;
            }
            int controllerPool = controller.pool();
            return game.views()
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .anyMatch(p -> !p.isOusted() && !p.id().equals(playerId) && p.pool() > controllerPool);
        };
    }

    /**
     * Requires at least one ready vampire in the game whose evaluated capacity is
     * strictly less
     * than the subject vampire's evaluated capacity.
     *
     * @return younger-ready-vampire existence requirement predicate
     */
    public static BiPredicate<Game, View> hasYoungerReadyVampire() {
        BiPredicate<Game, View> readyVampire = allOf(isVampire(), isReady());
        return (game, subject) -> {
            if (game == null || subject == null || !isVampire().test(game, subject)) {
                return false;
            }
            int actorCapacity = subject.integerValue(Attributes.CAPACITY, 0).value();
            return game.views()
                    .anyMatch(v -> readyVampire.test(game, v)
                            && v.integerValue(Attributes.CAPACITY, 0).value() < actorCapacity);
        };
    }

    /**
     * Requires at least {@code minPlayers} non-ousted {@link PlayerView} players in
     * the game.
     *
     * @param minPlayers minimum count of active players required
     * @return minimum active player count requirement predicate
     */
    public static BiPredicate<Game, View> hasAtLeastActivePlayers(int minPlayers) {
        return (game, subject) -> game != null && game.views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted())
                .count() >= minPlayers;
    }

    /**
     * Requires the subject view to be the acting minion of the active
     * {@link ActionView}.
     *
     * @return acting minion requirement predicate
     */
    public static BiPredicate<Game, View> isActingMinion() {
        return (game, subject) -> game != null && subject != null && game.view().currentAction()
                .map(ActionView::actingMinionId)
                .map(subject.id()::equals)
                .orElse(false);
    }

    /**
     * Requires the subject player (or controller) to be the
     * {@link ActionView#actingPlayerId()}
     * on the active ongoing minion action.
     *
     * @return acting-player requirement predicate
     */
    public static BiPredicate<Game, View> isActingPlayer() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().currentAction()
                    .map(ActionView::actingPlayerId)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the subject minion to have been woken for the currently active
     * ongoing minion action (e.g., via On the Qui Vive, Wake with Evening's
     * Freshness, or Forced Awakening).
     *
     * @return awake-for-current-action requirement predicate
     */
    public static BiPredicate<Game, View> isAwakeForCurrentAction() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            if (game.view().currentAction()
                    .map(action -> action.isAwakeForAction(subject.id()))
                    .orElse(false)) {
                return true;
            }
            if (game.view().currentReferendum()
                    .filter(ref -> ref.action().isEmpty())
                    .map(ref -> ref.isAwakeForStandaloneReferendum(subject.id()))
                    .orElse(false)) {
                return true;
            }
            return subject.optionalBoolean(Attributes.STANDALONE_AWAKE_MINION, false);
        };
    }

    /**
     * Requires the subject minion to be in {@link Region#READY}, uncontested, and
     * either unlocked or woken for the currently active action.
     *
     * @return ready-to-react requirement predicate
     */
    public static BiPredicate<Game, View> isReadyToReact() {
        return allOf(isReady(), anyOf(isUnlocked(), isAwakeForCurrentAction()));
    }

    /**
     * Requires the subject view to be the currently declared blocking minion of the
     * active {@link ActionView} (or a co-blocker via {@code Coterie Tactics} during
     * {@link ActionState#POST_BLOCK} per {@code [LSJ 20090309]}).
     *
     * @return blocking minion requirement predicate
     */
    public static BiPredicate<Game, View> isBlockingMinion() {
        return (game, subject) -> game != null && subject != null && game.view().currentAction()
                .map(action -> action.blockingMinionId().map(subject.id()::equals).orElse(false)
                        || (action.state() == ActionState.POST_BLOCK && action.isCoterieBlocker(subject.id())))
                .orElse(false);
    }

    /**
     * Requires the currently declared blocking minion on the active
     * {@link ActionView} to be
     * controlled by the same player as {@code subject} (or by {@code subject} if it
     * is a
     * {@link EntityType#PLAYER}).
     *
     * @return blocking-minion-controlled-by-controller requirement predicate
     */
    public static BiPredicate<Game, View> blockingMinionControlledByController() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().currentAction()
                    .flatMap(ActionView::blockingMinion)
                    .flatMap(blocker -> blocker.optionalId(Attributes.CONTROLLER))
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the active {@link ActionView} to currently have a declared blocking
     * minion.
     *
     * @return active-blocker requirement predicate
     */
    public static BiPredicate<Game, View> hasBlockingMinion() {
        return (game, subject) -> game != null && game.view().currentAction()
                .flatMap(ActionView::blockingMinionId)
                .isPresent();
    }

    /**
     * Requires the active {@link ActionView} to have no currently declared blocking
     * minion.
     *
     * @return no-blocker requirement predicate
     */
    public static BiPredicate<Game, View> hasNoBlockingMinion() {
        return (game, subject) -> game != null && game.view().currentAction()
                .map(action -> action.blockingMinionId().isEmpty())
                .orElse(false);
    }

    /**
     * Requires the subject player (or controller) to be the
     * {@link ActionView#currentBlockingPlayerId()}
     * on the active action.
     *
     * @return current-blocking-player requirement predicate
     */
    public static BiPredicate<Game, View> isCurrentBlockingPlayer() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().currentAction()
                    .flatMap(ActionView::currentBlockingPlayerId)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires the subject minion to be eligible to declare a block right now:
     * active action in
     * {@link ActionState#SELECT_BLOCKERS}, no blocker declared, controller has not
     * declined blocks
     * and holds impulse as either the Tier-1 current blocking player or via a
     * passive cross-table
     * block ability during Tier-2, ready &amp; unlocked (or woken), not previously
     * attempted, and
     * not forbidden from blocking by active effects.
     *
     * @return block declaration eligibility predicate
     */
    public static BiPredicate<Game, View> canDeclareBlock() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.SELECT_BLOCKERS),
                hasNoBlockingMinion(),
                hasImpulse(),
                isMinion(),
                isReady());
        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            UUID controllerId = resolvePlayerId(subject);
            ActionView action = game.view().currentAction().orElse(null);
            if (controllerId == null || action == null || controllerId.equals(action.actingPlayerId())) {
                return false;
            }
            if (!isReadyToReact().test(game, subject)
                    && !ActionView.canBlockLockedWithoutWake(game, action, subject)) {
                return false;
            }
            if (action.hasDeclinedBlocks(controllerId)
                    || action.hasAttemptedBlock(subject.id())
                    || action.isBlockingForbidden(subject)) {
                return false;
            }
            return Optional.of(controllerId).equals(action.currentBlockingPlayerId())
                    || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(subject));
        };
    }

    /**
     * Requires the subject minion to be eligible to play a card-driven cross-table
     * block strictly outside normal blocks: active action in Tier-2
     * {@link ActionState#SELECT_BLOCKERS}, no blocker declared, controller is a
     * non-normal, non-acting, non-declined player holding impulse, minion is ready
     * to react, not previously attempted, and not forbidden from blocking.
     *
     * @return cross-table block reaction eligibility predicate
     */
    public static BiPredicate<Game, View> canDeclareCrossTableBlock() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.SELECT_BLOCKERS),
                hasNoBlockingMinion(),
                hasImpulse(),
                isMinion(),
                isReadyToReact());
        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            UUID controllerId = resolvePlayerId(subject);
            ActionView action = game.view().currentAction().orElse(null);
            if (controllerId == null
                    || action == null
                    || controllerId.equals(action.actingPlayerId())
                    || !action.isCrossTableBlockWindowOpen()
                    || action.isNormalBlockingPlayer(controllerId)
                    || action.hasDeclinedBlocks(controllerId)
                    || action.hasAttemptedBlock(subject.id())
                    || action.isBlockingForbidden(subject)
                    || !action.canMinionPayBlockAttemptCosts(subject)) {
                return false;
            }
            if (net.vekn.vtes.effects.standard.StandardGameActions.CARD_PROPAGANDA
                    .equals(action.optionalCardId().orElse(null))
                    && isTitled().test(game, subject)) {
                return false;
            }
            int libraryBurnCost = net.vekn.vtes.effects.ActionModifier.blockAttemptLibraryBurnCost(
                    game, action, action.actingMinion(), subject);
            if (libraryBurnCost > 0) {
                PlayerView ctrl = game.view().player(controllerId);
                if (ctrl != null) {
                    int replacementNeeded = ctrl.hand().size() <= ctrl.handSize() ? 1 : 0;
                    if (ctrl.library().size() < libraryBurnCost + replacementNeeded) {
                        return false;
                    }
                }
            }
            return true;
        };
    }

    /**
     * Requires the subject acting minion to be allowed to gain stealth: holds
     * impulse during a {@link ActionState#BLOCK_ATTEMPT} with a blocking minion
     * whose intercept is at least the acting minion's stealth.
     *
     * @return gain-stealth requirement predicate
     */
    public static BiPredicate<Game, View> canGainStealth() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.BLOCK_ATTEMPT),
                isActingMinion(),
                hasImpulse(),
                hasBlockingMinion());

        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null && action.intercept() >= action.stealth();
        };
    }

    /**
     * Requires an active {@link ActionState#BLOCK_ATTEMPT} with a blocking minion whose
     * intercept is at least the acting minion's stealth while the acting player holds
     * impulse (supporting stealth-granting abilities activated by the acting player or
     * non-acting permanents such as locations, retainers, allies, or other vampires).
     *
     * @return grant-stealth requirement predicate
     */
    public static BiPredicate<Game, View> canGrantStealth() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.BLOCK_ATTEMPT),
                hasBlockingMinion(),
                hasImpulse(),
                isActingPlayer());
        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null && action.intercept() >= action.stealth();
        };
    }

    /**
     * Requires the subject blocking minion to be allowed to gain intercept: holds
     * impulse during a {@link ActionState#BLOCK_ATTEMPT} while acting minion stealth
     * strictly exceeds current blocking intercept.
     *
     * @return gain-intercept requirement predicate
     */
    public static BiPredicate<Game, View> canGainIntercept() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.BLOCK_ATTEMPT),
                isBlockingMinion(),
                hasImpulse());
        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null && action.stealth() > action.intercept();
        };
    }

    /**
     * Requires an active block attempt whose current stealth strictly exceeds
     * blocking
     * intercept, while a non-acting player holds impulse (supporting
     * intercept-granting
     * reactions played by any defending or non-involved Methuselah's minion).
     *
     * @return grant-intercept requirement predicate
     */
    public static BiPredicate<Game, View> canGrantIntercept() {
        BiPredicate<Game, View> base = allOf(
                hasActiveAction(),
                inActionState(ActionState.BLOCK_ATTEMPT),
                hasBlockingMinion(),
                hasImpulse(),
                not(isActingPlayer()));
        return (game, subject) -> {
            if (!base.test(game, subject)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null && action.stealth() > action.intercept();
        };
    }

    /**
     * Requires an active action where {@code subject} (acting minion) has not yet
     * committed a
     * modifier card with static {@code cardId}.
     *
     * @param cardId static modifier card identifier, must not be null
     * @return once-per-action modifier requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedModifierInAction(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> game != null && subject != null && game.view().currentAction()
                .map(action -> !action.hasPlayedModifier(subject.id(), cardId))
                .orElse(false);
    }

    /**
     * Requires an active action where {@code subject} (reacting minion) has not yet
     * committed a
     * reaction card with static {@code cardId}.
     *
     * @param cardId static reaction card identifier, must not be null
     * @return once-per-action reaction requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedReactionInAction(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> game != null && subject != null && game.view().currentAction()
                .map(action -> !action.hasPlayedReaction(subject.id(), cardId))
                .orElse(false);
    }

    /**
     * Requires an active ongoing minion action whose acting minion exists and
     * satisfies
     * {@code requirement}.
     *
     * @param requirement predicate tested against the acting minion, must not be
     *                    null
     * @return acting-minion requirement predicate
     */
    public static BiPredicate<Game, View> actingMinionMatches(BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, "requirement is null");
        return (game, subject) -> game != null && game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(acting -> requirement.test(game, acting))
                .orElse(false);
    }

    /**
     * Requires an active ongoing minion action whose acting minion is a vampire
     * with evaluated
     * capacity strictly less than {@code subject}'s evaluated capacity.
     *
     * @return younger-acting-vampire requirement predicate
     */
    public static BiPredicate<Game, View> actingMinionIsYoungerVampire() {
        return (game, subject) -> game != null && subject != null && game.view().currentAction()
                .map(ActionView::actingMinion)
                .filter(acting -> isVampire().test(game, acting))
                .map(acting -> acting.integerValue(Attributes.CAPACITY, 0).value() < subject
                        .integerValue(Attributes.CAPACITY, 0).value())
                .orElse(false);
    }

    /**
     * Requires an active ongoing minion action to have at least one active,
     * non-ousted Methuselah
     * eligible as a new bleed redirection target (distinct from both the acting
     * player and the
     * current target player).
     *
     * @return bleed-redirect target availability requirement predicate
     */
    /**
     * Tests whether {@code candidate} is a legal Methuselah target for redirecting the active
     * bleed {@code action} ({@code [LSJ 19980105] [PIB 20130711]}): rejects when {@code Spying Mission}
     * has already diverted the bleed, rejects ousted players, the acting player, the current target,
     * and any Methuselah rejected by {@link net.vekn.vtes.effects.ActionModifier#validateActionAnnouncement}.
     *
     * @param game      the current game instance
     * @param action    the active bleed action view
     * @param candidate the candidate target Methuselah view
     * @return {@code true} if {@code candidate} may receive the redirected bleed
     */
    public static boolean isValidBleedRedirectTarget(Game game, ActionView action, PlayerView candidate) {
        if (game == null || action == null || candidate == null || candidate.isOusted()) {
            return false;
        }
        if (action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
            return false;
        }
        UUID candidateId = candidate.id();
        if (candidateId.equals(action.actingPlayerId())
                || Optional.of(candidateId).equals(action.targetPlayerId())) {
            return false;
        }
        UUID previousTarget = action.targetPlayerId().orElse(null);
        action.set(Attributes.TARGET_PLAYER, candidateId);
        try {
            return net.vekn.vtes.effects.ActionModifier.validateActionAnnouncement(
                    game, action, action.actingMinion(), action.actingPlayerId()).isEmpty();
        } finally {
            action.set(Attributes.TARGET_PLAYER, previousTarget);
        }
    }

    public static BiPredicate<Game, View> hasBleedRedirectTarget() {
        return (game, subject) -> {
            if (game == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
                return false;
            }
            return game.views()
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .anyMatch(p -> isValidBleedRedirectTarget(game, action, p));
        };
    }

    /**
     * Requires an active ongoing minion action initiated by a minion controlled by
     * the reacting
     * controller's predator, with at least three non-ousted Methuselahs remaining
     * so the predator's
     * predator is a distinct active player.
     *
     * @return predator's-predator bleed redirect requirement predicate
     */
    public static BiPredicate<Game, View> canRedirectToPredatorsPredator() {
        return (game, subject) -> {
            UUID controllerId = resolvePlayerId(subject);
            if (game == null || controllerId == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            Optional<PlayerView> controllerOpt = game.views()
                    .filter(v -> controllerId.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .findFirst();
            if (controllerOpt.isEmpty()) {
                return false;
            }
            UUID predatorId = controllerOpt.get().optionalId(Attributes.PREDATOR).orElse(null);
            if (predatorId == null || !predatorId.equals(action.actingPlayerId())) {
                return false;
            }
            Optional<PlayerView> predatorOpt = game.views()
                    .filter(v -> predatorId.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .findFirst()
                    .filter(p -> !p.isOusted());
            if (predatorOpt.isEmpty()) {
                return false;
            }
            UUID predatorsPredatorId = predatorOpt.get().optionalId(Attributes.PREDATOR).orElse(null);
            return predatorsPredatorId != null
                    && !predatorsPredatorId.equals(controllerId)
                    && !predatorsPredatorId.equals(predatorId)
                    && game.views()
                    .filter(v -> predatorsPredatorId.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .anyMatch(p -> isValidBleedRedirectTarget(game, action, p));
        };
    }

    /**
     * Requires an active ongoing minion action during which no {@code (limited)}
     * bleed-increasing
     * modifier has yet been played.
     *
     * @return limited-bleed-modifier requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedLimitedBleedModifier() {
        return (game, subject) -> game != null && game.view().currentAction()
                .map(action -> !action.hasPlayedLimitedBleedModifier())
                .orElse(false);
    }

    /**
     * Requires the acting player (or controller of {@code subject}) to have at
     * least one
     * vampire in {@link Region#UNCONTROLLED} matching {@code vampireRequirement}.
     *
     * @param vampireRequirement additional predicate tested against each
     *                           uncontrolled vampire,
     *                           must not be null
     * @return uncontrolled-vampire requirement predicate
     */
    public static BiPredicate<Game, View> hasUncontrolledVampireMatching(
            BiPredicate<Game, View> vampireRequirement) {
        Objects.requireNonNull(vampireRequirement, "vampireRequirement is null");
        BiPredicate<Game, View> vampireCheck = isVampire();
        BiPredicate<Game, View> uncontrolledCheck = inRegion(Region.UNCONTROLLED);
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            if (game == null || playerId == null) {
                return false;
            }
            return game.views()
                    .filter(v -> v.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false))
                    .filter(v -> vampireCheck.test(game, v) && uncontrolledCheck.test(game, v))
                    .anyMatch(v -> vampireRequirement.test(game, v));
        };
    }

    /**
     * Requires the acting player (or controller of {@code subject}) to have at
     * least one
     * vampire in {@link Region#UNCONTROLLED} whose evaluated capacity is strictly
     * less than
     * {@code subject}'s evaluated capacity.
     *
     * @return younger uncontrolled-vampire requirement predicate
     */
    public static BiPredicate<Game, View> hasYoungerUncontrolledVampire() {
        BiPredicate<Game, View> vampireCheck = isVampire();
        BiPredicate<Game, View> uncontrolledCheck = inRegion(Region.UNCONTROLLED);
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            if (game == null || subject == null || playerId == null) {
                return false;
            }
            int actorCapacity = subject.integerValue(Attributes.CAPACITY, 0).value();
            return game.views()
                    .filter(v -> v.optionalId(Attributes.CONTROLLER).map(playerId::equals).orElse(false))
                    .filter(v -> vampireCheck.test(game, v) && uncontrolledCheck.test(game, v))
                    .anyMatch(v -> v.integerValue(Attributes.CAPACITY, 0).value() < actorCapacity);
        };
    }

    /**
     * Requires the subject player (or controller) to have at least one card
     * remaining in its crypt.
     *
     * @return non-empty crypt requirement predicate
     */
    public static BiPredicate<Game, View> hasCardsInCrypt() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null
                    && !game.getView(playerId, PlayerView.class).crypt().isEmpty();
        };
    }

    /**
     * Requires at least one view in the game to satisfy {@code requirement}.
     *
     * @param requirement predicate tested against every view in the game, must not
     *                    be null
     * @return global view-existence requirement predicate
     */
    public static BiPredicate<Game, View> existsViewMatching(BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, "requirement is null");
        return (game, subject) -> game != null && game.views().anyMatch(v -> requirement.test(game, v));
    }

    /**
     * Requires {@code subject} not to currently have any attached card matching
     * static {@code cardId}.
     *
     * @param cardId static card identifier to forbid duplicates of, must not be
     *               null
     * @return no-duplicate-attached-card requirement predicate
     */
    public static BiPredicate<Game, View> notHasAttachedCard(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> subject != null && subject.attachedViews().stream()
                .noneMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Requires the current top-of-stack game action to exist, not be cancelled, be
     * a minion library
     * card type ({@link GameActionType#ACTION}, {@link GameActionType#MODIFIER},
     * {@link GameActionType#REACTION}, or {@link GameActionType#COMBAT}), and have
     * its provider or
     * subject card currently residing in {@link Region#AS_IS_PLAYED}.
     *
     * @return played minion-card requirement predicate
     */
    public static BiPredicate<Game, View> currentActionIsMinionCard() {
        return (game, subject) -> game != null && game.view().currentGameAction()
                .filter(action -> action.state() != GameActionState.CANCELLED)
                .filter(action -> switch (action.actionType()) {
                    case ACTION, MODIFIER, REACTION, COMBAT -> true;
                    default -> false;
                })
                .filter(action -> isPlayedLibraryCard(action.provider().orElse(null))
                        || isPlayedLibraryCard(action.subject().orElse(null)))
                .isPresent();
    }

    private static boolean isPlayedLibraryCard(View view) {
        return view != null
                && view.type() == EntityType.CARD
                && view.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED;
    }

    /**
     * Requires an active combat encounter to be present on
     * {@link net.vekn.vtes.views.GameView#currentCombat()}.
     *
     * @return active-combat requirement predicate
     */
    public static BiPredicate<Game, View> hasActiveCombat() {
        return (game, subject) -> game != null && game.view().currentCombat().isPresent();
    }

    /**
     * Requires an active combat whose current {@link CombatStep} matches any value
     * in {@code steps}.
     *
     * @param steps allowed combat steps, must not be null or contain null elements
     * @return combat step requirement predicate
     */
    public static BiPredicate<Game, View> inCombatStep(CombatStep... steps) {
        Objects.requireNonNull(steps, "steps is null");
        for (CombatStep step : steps) {
            Objects.requireNonNull(step, "CombatStep element is null");
        }
        return (game, subject) -> game != null && game.view().currentCombat()
                .map(CombatView::step)
                .map(actual -> Arrays.asList(steps).contains(actual))
                .orElse(false);
    }

    /**
     * Requires an active combat at the specified engagement {@link CombatRange}.
     *
     * @param range required engagement range, must not be null
     * @return combat range requirement predicate
     */
    public static BiPredicate<Game, View> atCombatRange(CombatRange range) {
        Objects.requireNonNull(range, "range is null");
        return (game, subject) -> game != null && game.view().currentCombat()
                .map(combat -> combat.range() == range)
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be one of the two active combatants in the
     * current combat.
     *
     * @return combatant participation requirement predicate
     */
    public static BiPredicate<Game, View> isCombatant() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.isCombatant(subject.id()))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be the acting combatant in the current combat.
     *
     * @return acting-combatant requirement predicate
     */
    public static BiPredicate<Game, View> isActingCombatant() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.isActingMinion(subject.id()))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be the defending combatant in the current combat.
     *
     * @return defending-combatant requirement predicate
     */
    public static BiPredicate<Game, View> isDefendingCombatant() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.isDefendingMinion(subject.id()))
                .orElse(false);
    }

    /**
     * Requires the subject player (or controller of {@code subject}) to hold combat
     * impulse
     * in the active combat encounter.
     *
     * @return combat-impulse requirement predicate
     */
    public static BiPredicate<Game, View> hasCombatImpulse() {
        return (game, subject) -> {
            UUID playerId = resolvePlayerId(subject);
            return game != null && playerId != null && game.view().currentCombat()
                    .flatMap(CombatView::impulsePlayerId)
                    .map(playerId::equals)
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to currently be marked going to
     * {@link Region#TORPOR}
     * in an active combat.
     *
     * @return not-going-to-torpor requirement predicate
     */
    public static BiPredicate<Game, View> notGoingToTorpor() {
        return (game, subject) -> game != null && subject != null
                && !game.view().currentCombat()
                .map(combat -> combat.isGoingToTorpor(subject.id()))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to currently reside uncontested in
     * {@link Region#READY} and not
     * have any pending transition out of the ready region at end of combat.
     *
     * @return not-leaving-ready-region requirement predicate
     */
    public static BiPredicate<Game, View> notLeavingReadyRegion() {
        return (game, subject) -> game != null
                && subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isContested()
                && !game.view().currentCombat()
                .map(combat -> combat.isLeavingReadyRegion(subject.id()))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be an active combatant whose opposing minion is
     * currently
     * marked going to {@link Region#TORPOR}.
     *
     * @return opposing-going-to-torpor requirement predicate
     */
    public static BiPredicate<Game, View> opposingMinionGoingToTorpor() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> combat.isGoingToTorpor(combat.opposingMinionId(subject.id())))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to have at least one pending unprevented
     * {@link DamagePacket}
     * in the active combat (optionally filtered to {@code types} if non-empty).
     *
     * @param types optional damage type filter (empty matches any type)
     * @return pending-damage requirement predicate
     */
    public static BiPredicate<Game, View> hasPendingDamage(DamageType... types) {
        Objects.requireNonNull(types, "types is null");
        for (DamageType type : types) {
            Objects.requireNonNull(type, "DamageType element is null");
        }
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .filter(packet -> packet.remaining() > 0
                                && !packet.unpreventable()
                                && subject.id().equals(packet.targetMinionId()))
                        .anyMatch(packet -> types.length == 0
                                || Arrays.asList(types).contains(packet.damageType())))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to have at least one pending unprevented
     * {@link DamagePacket} in the active combat that can be prevented by a card
     * requiring Fortitude (excludes {@code unpreventable} and {@code fortitudeUnpreventable}
     * packets per {@code [LSJ 20050628]}).
     *
     * @param types optional damage type filter (empty matches any type)
     * @return Fortitude-preventable pending-damage requirement predicate
     */
    public static BiPredicate<Game, View> hasPendingFortitudePreventableDamage(DamageType... types) {
        Objects.requireNonNull(types, "types is null");
        for (DamageType type : types) {
            Objects.requireNonNull(type, "DamageType element is null");
        }
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .filter(packet -> packet.remaining() > 0
                                && !packet.unpreventable()
                                && !packet.fortitudeUnpreventable()
                                && subject.id().equals(packet.targetMinionId()))
                        .anyMatch(packet -> types.length == 0
                                || Arrays.asList(types).contains(packet.damageType())))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to have at least one pending unprevented
     * {@link DamagePacket} from {@code sourceKind} (optionally filtered to {@code types}).
     *
     * @param sourceKind required damage source kind, must not be null
     * @param types      optional damage type filter (empty matches any type)
     * @return source-filtered pending-damage requirement predicate
     */
    public static BiPredicate<Game, View> hasPendingDamageFromSource(
            DamageSourceKind sourceKind, DamageType... types) {
        Objects.requireNonNull(sourceKind, "sourceKind is null");
        Objects.requireNonNull(types, "types is null");
        for (DamageType type : types) {
            Objects.requireNonNull(type, "DamageType element is null");
        }
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .filter(packet -> packet.remaining() > 0
                                && !packet.unpreventable()
                                && packet.sourceKind() == sourceKind
                                && subject.id().equals(packet.targetMinionId()))
                        .anyMatch(packet -> types.length == 0
                                || Arrays.asList(types).contains(packet.damageType())))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to have at least one pending unprevented
     * {@link DamagePacket}
     * inflicted by the opposing minion ({@link DamageSourceKind#MINION}).
     *
     * @return opposing-minion-damage requirement predicate
     */
    public static BiPredicate<Game, View> hasOpposingMinionDamage() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .anyMatch(packet -> packet.remaining() > 0
                                && !packet.unpreventable()
                                && subject.id().equals(packet.targetMinionId())
                                && packet.sourceKind() == DamageSourceKind.MINION))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be an active combatant that currently has at
     * least one legal
     * strike candidate matching {@code kind}.
     *
     * @param kind required strike kind, must not be null
     * @return playable-strike-kind requirement predicate
     */
    public static BiPredicate<Game, View> hasPlayableStrikeKind(StrikeKind kind) {
        Objects.requireNonNull(kind, "StrikeKind is null");
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> combat.legalStrikeCandidates(subject.id()).stream()
                        .anyMatch(candidate -> candidate.kind() == kind))
                .orElse(false);
    }

    /**
     * Requires {@code subject} to be an active combatant whose opposing minion has
     * lost at least
     * 1 blood specifically to damage during the current combat round.
     *
     * @return opposing-blood-lost-to-damage requirement predicate
     */
    public static BiPredicate<Game, View> opposingMinionLostBloodToDamageThisRound() {
        return (game, subject) -> game != null && subject != null && game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> combat.bloodLostToDamageThisRound(combat.opposingMinionId(subject.id())) > 0)
                .orElse(false);
    }

    /**
     * Requires the currently ongoing minion action to be controlled by
     * {@code subject}'s
     * controller's predator (used by Instinctive Reaction).
     *
     * @return predator-acting requirement predicate
     */
    public static BiPredicate<Game, View> isPredatorActing() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            UUID controllerId = resolvePlayerId(subject);
            if (controllerId == null) {
                return false;
            }
            Optional<PlayerView> controllerOpt = game.views()
                    .filter(v -> controllerId.equals(v.id()))
                    .filter(PlayerView.class::isInstance)
                    .map(PlayerView.class::cast)
                    .findFirst();
            Optional<ActionView> actionOpt = game.view().currentAction();
            if (controllerOpt.isEmpty() || actionOpt.isEmpty()) {
                return false;
            }
            return actionOpt.get().actingPlayerId().equals(controllerOpt.get().predatorId());
        };
    }

    /**
     * Requires {@code subject} not to have already played a combat card with
     * {@code cardId}
     * in the current combat (used by Carrion Crows).
     *
     * @param cardId card identifier to check for uniqueness in the current combat,
     *               must not be null
     * @return combat card uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatCardInCombat(String cardId) {
        Objects.requireNonNull(cardId, "CardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasPlayedCombatCardInCombat(subject.id(), cardId))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to have already played (or had canceled per
     * {@code [ANK 20190104]}) a combat card with {@code cardId} during the current
     * combat round (e.g., {@code Angel's Gift}, {@code Blood of Acid}).
     *
     * @param cardId card identifier to check for uniqueness in the current round,
     *               must not be null
     * @return combat card round-uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatCardInRound(String cardId) {
        Objects.requireNonNull(cardId, "CardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasPlayedCombatCardInRound(subject.id(), cardId))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to have already played (or had canceled per
     * {@code [ANK 20190104]}) the mode-specific combat action {@code modeKey} during the current
     * combat (used when only one Discipline level of a card is once-per-combat, e.g.,
     * {@code Crawling Chamber [VIS]} {@code 100439}).
     *
     * @param modeKey mode-specific action identifier (e.g., {@code "100439:VIS"}), must not be null
     * @return combat mode uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatModeInCombat(String modeKey) {
        Objects.requireNonNull(modeKey, "modeKey is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasPlayedCombatModeInCombat(subject.id(), modeKey))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to have already played (or had canceled per
     * {@code [ANK 20190104]}) the mode-specific combat action {@code modeKey} during the current
     * combat round (e.g., {@code Sideslip [CEL]} {@code 101779}).
     *
     * @param modeKey mode-specific action identifier, must not be null
     * @return combat mode round-uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatModeInRound(String modeKey) {
        Objects.requireNonNull(modeKey, "modeKey is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasPlayedCombatModeInRound(subject.id(), modeKey))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to have already played (or had canceled per
     * {@code [ANK 20190104]}) a combat card with {@code cardId} during the current strike pass
     * (e.g., {@code Shoulder Drop} {@code 101771}).
     *
     * @param cardId static card identifier, must not be null
     * @return strike-pass card uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatCardInStrikePass(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasPlayedCombatCardInStrikePass(subject.id(), cardId))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} not to have already played (or had canceled per
     * {@code [ANK 20190104]}) a combat card with {@code cardId} during the current turn
     * (e.g., {@code Street Cred} {@code 101882}).
     *
     * @param cardId static card identifier, must not be null
     * @return turn-scoped combat card uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatCardInTurn(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            String raw = subject.optionalString(Attributes.TURN_PLAYED_COMBAT_CARDS).orElse("");
            for (String token : raw.split(",")) {
                if (cardId.equals(token.trim())) {
                    return false;
                }
            }
            return true;
        };
    }

    /**
     * Requires no minion in the active combat to have played (or had canceled per
     * {@code [ANK 20190104]}) a combat card with {@code cardId} during this combat
     * (e.g., {@code Save Face} {@code 101684}).
     *
     * @param cardId static card identifier, must not be null
     * @return combat-wide uniqueness requirement predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatCardByAnyoneInCombat(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.hasAnyMinionPlayedCombatCardInCombat(cardId))
                    .orElse(false);
        };
    }

    /**
     * Requires {@code subject} in an active combat to be eligible for a limited
     * additional strike
     * this round (no additional strikes gained yet this round).
     *
     * @return limited additional strike eligibility predicate
     */
    public static BiPredicate<Game, View> canGainLimitedAdditionalStrike() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(combat -> combat.isCombatant(subject.id())
                        && combat.canGainLimitedAdditionalStrike(subject.id()))
                .orElse(false);
    }

    /**
     * Requires {@code subject} in an active combat to be eligible for an
     * unrestricted additional strike
     * this round (not already locked out by a limited additional strike).
     *
     * @return additional strike eligibility predicate
     */
    public static BiPredicate<Game, View> canGainAdditionalStrike() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(combat -> combat.isCombatant(subject.id())
                        && combat.canGainAdditionalStrike(subject.id()))
                .orElse(false);
    }

    /**
     * Requires the current combat to be at {@code range}.
     *
     * @param range required combat engagement range, must not be null
     * @return combat range requirement predicate
     */
    public static BiPredicate<Game, View> inCombatRange(net.vekn.vtes.enums.CombatRange range) {
        Objects.requireNonNull(range, "CombatRange is null");
        return (game, subject) -> game != null
                && game.view().currentCombat()
                .map(combat -> combat.range() == range)
                .orElse(false);
    }

    /**
     * Requires the current combat to be in {@code round} (1-based).
     *
     * @param round required 1-based combat round number
     * @return combat round requirement predicate
     */
    public static BiPredicate<Game, View> inCombatRound(int round) {
        return (game, subject) -> game != null
                && game.view().currentCombat()
                .map(combat -> combat.round() == round)
                .orElse(false);
    }

    /**
     * Returns a predicate testing whether {@code subject} is permanently or dynamically immune to
     * frenzy cards (via innate vampire text, attached equipment, attached paths/permanents, or
     * ongoing effects setting {@link Attributes#FRENZY_IMMUNE}).
     *
     * @return frenzy-immunity requirement predicate
     */
    public static BiPredicate<Game, View> isFrenzyImmune() {
        return (game, subject) -> subject != null
                && Boolean.parseBoolean(subject.value(Attributes.FRENZY_IMMUNE, Boolean.FALSE.toString()).value());
    }

    /**
     * Requires {@code subject} not to be immune to frenzy cards (checking both evaluated
     * {@link Attributes#FRENZY_IMMUNE} across innate/equipment/attached effects and combat-scoped
     * frenzy blocks when in combat).
     *
     * @return can-be-affected-by-frenzy requirement predicate
     */
    public static BiPredicate<Game, View> canBeAffectedByFrenzy() {
        return (game, subject) -> {
            if (game == null || subject == null || isFrenzyImmune().test(game, subject)) {
                return false;
            }
            return game.view().currentCombat()
                    .map(combat -> !combat.isCombatant(subject.id()) || !combat.isFrenzyBlocked(subject.id()))
                    .orElse(true);
        };
    }

    /**
     * Requires {@code subject} not to be blocked from or immune to frenzy cards in the current
     * combat.
     *
     * @return frenzy-not-blocked requirement predicate
     */
    public static BiPredicate<Game, View> notFrenzyBlockedInCombat() {
        return canBeAffectedByFrenzy();
    }

    /**
     * Requires the opposing combatant in the current combat not to be immune to or blocked from
     * frenzy cards.
     *
     * @return opposing-combatant-frenzy-eligible requirement predicate
     */
    public static BiPredicate<Game, View> opposingCombatantCanBeAffectedByFrenzy() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> !combat.isFrenzyBlocked(combat.opposingMinionId(subject.id())))
                .orElse(false);
    }

    /**
     * Requires the opposing combatant in the current combat to be a vampire.
     *
     * @return opposing-vampire requirement predicate
     */
    public static BiPredicate<Game, View> opposingCombatantIsVampire() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .filter(combat -> combat.isCombatant(subject.id()))
                .map(combat -> isVampire().test(game, game.getView(combat.opposingMinionId(subject.id()))))
                .orElse(false);
    }

    /**
     * Requires {@code view} to be an in-play permanent backed by a card marked as a
     * {@code location}.
     *
     * @return in-play location permanent requirement predicate
     */
    public static BiPredicate<Game, View> isLocationPermanent() {
        return (game, view) -> view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && view.optionalCard().map(Card::isLocation).orElse(false);
    }

    /**
     * Requires {@code subject} to have an attached {@link Card#isArchetype()
     * archetype} card.
     *
     * @return archetype-attached requirement predicate
     */
    public static BiPredicate<Game, View> hasArchetype() {
        return (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .anyMatch(v -> v.optionalCard().map(Card::isArchetype).orElse(false));
    }

    /**
     * Requires {@code subject} not to currently have an attached
     * {@link Card#isArchetype() archetype} card.
     *
     * @return no-archetype-attached requirement predicate
     */
    public static BiPredicate<Game, View> hasNoArchetype() {
        return not(hasArchetype());
    }

    /**
     * Requires {@code subject} to have an attached {@code "Path"} Master card in play.
     *
     * @return path-attached requirement predicate
     */
    public static BiPredicate<Game, View> hasPath() {
        return (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && v.optionalCard().map(c -> c.hasSubtype("Path")).orElse(false));
    }

    /**
     * Requires {@code subject} not to currently have an attached {@code "Path"} Master card
     * (VTES rule: a vampire can have only one Path card).
     *
     * @return no-path-attached requirement predicate
     */
    public static BiPredicate<Game, View> hasNoPath() {
        return not(hasPath());
    }

    /**
     * Requires {@code subject} to be a vampire possessing at least inferior proficiency
     * in {@code discipline}, preserving discipline-tag metadata for {@link #extractDisciplines}.
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return composite vampire + discipline requirement predicate
     */
    public static BiPredicate<Game, View> vampireWith(String discipline) {
        return allOf(isVampire(), hasDiscipline(discipline));
    }

    /**
     * Requires {@code subject} to be a vampire possessing superior proficiency in
     * {@code discipline}, preserving discipline-tag metadata for {@link #extractDisciplines}.
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return composite vampire + superior discipline requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithSuperior(String discipline) {
        return allOf(isVampire(), hasSuperiorDiscipline(discipline));
    }

    /**
     * Requires {@code subject} to be a vampire possessing at least inferior proficiency
     * in all of {@code disciplines}.
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return composite vampire + all-disciplines requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithAll(String... disciplines) {
        return allOf(isVampire(), hasAllDisciplines(disciplines));
    }

    /**
     * Requires {@code subject} to be a vampire possessing superior proficiency in
     * all of {@code disciplines}.
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return composite vampire + all-superior-disciplines requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithAllSuperior(String... disciplines) {
        return allOf(isVampire(), hasAllSuperiorDisciplines(disciplines));
    }

    /**
     * Requires {@code subject} to be a vampire possessing at least inferior proficiency
     * in at least one of {@code disciplines}.
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return composite vampire + any-discipline requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithAny(String... disciplines) {
        return allOf(isVampire(), hasAnyDiscipline(disciplines));
    }

    /**
     * Requires {@code subject} to be a vampire possessing superior proficiency in
     * at least one of {@code disciplines}.
     *
     * @param disciplines discipline names or 3-letter codes, must not be null
     * @return composite vampire + any-superior-discipline requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithAnySuperior(String... disciplines) {
        return allOf(isVampire(), hasAnySuperiorDiscipline(disciplines));
    }

    /**
     * Requires {@code subject} to be a vampire of the given {@link Clan}.
     *
     * @param clan required clan, must not be null
     * @return composite vampire + clan requirement predicate
     */
    public static BiPredicate<Game, View> vampireOfClan(Clan clan) {
        return allOf(isVampire(), hasClan(clan));
    }

    /**
     * Requires {@code subject} to be a vampire belonging to the given {@code sect}.
     *
     * @param sect required sect, must not be null
     * @return composite vampire + sect requirement predicate
     */
    public static BiPredicate<Game, View> vampireOfSect(Sect sect) {
        return allOf(isVampire(), hasSect(sect));
    }

    /**
     * Requires {@code subject} to be a vampire holding one of the specified {@code titles}.
     *
     * @param titles one or more acceptable titles, must not be null or empty
     * @return composite vampire + title requirement predicate
     */
    public static BiPredicate<Game, View> vampireWithTitle(Title... titles) {
        Objects.requireNonNull(titles, "titles is null");
        if (titles.length == 1) {
            return allOf(isVampire(), hasTitle(titles[0]));
        }
        return allOf(isVampire(), hasAnyTitle(titles));
    }

    /**
     * Requires {@code subject} to be an Imbued possessing at least inferior proficiency
     * in the given virtue {@code discipline}, preserving discipline-tag metadata.
     *
     * @param discipline virtue name or 3-letter code, must not be null
     * @return composite Imbued + virtue requirement predicate
     */
    public static BiPredicate<Game, View> imbuedWith(String discipline) {
        return allOf(isImbued(), hasDiscipline(discipline));
    }

    /**
     * Requires a Methuselah subject to control at least one ready vampire of {@link Clan}.
     *
     * @param clan required clan, must not be null
     * @return player requirement predicate checking control of a ready clan vampire
     */
    public static BiPredicate<Game, View> controlsReadyClan(Clan clan) {
        return controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(clan)));
    }

    /**
     * Requires a Methuselah subject to control at least one ready vampire of {@code sect}.
     *
     * @param sect required sect, must not be null
     * @return player requirement predicate checking control of a ready sect vampire
     */
    public static BiPredicate<Game, View> controlsReadyVampireOfSect(Sect sect) {
        return controlsMinionMatching(allOf(isReady(), isVampire(), hasSect(sect)));
    }

    /**
     * Requires {@code subject} to be ready, unlocked, and able to pay {@code cost} blood.
     *
     * @param cost required blood cost
     * @return composite ready-unlocked + blood-cost requirement predicate
     */
    public static BiPredicate<Game, View> readyWithBlood(int cost) {
        return allOf(isReadyAndUnlocked(), canPayBlood(cost));
    }

    /**
     * Requires {@code subject} to be ready, unlocked, and able to pay {@code cost} pool.
     *
     * @param cost required pool cost
     * @return composite ready-unlocked + pool-cost requirement predicate
     */
    public static BiPredicate<Game, View> readyWithPool(int cost) {
        return allOf(isReadyAndUnlocked(), canPayPool(cost));
    }

    /**
     * Requires {@code subject} to be ready to react and able to pay {@code cost} blood.
     *
     * @param cost required blood cost
     * @return composite ready-to-react + blood-cost requirement predicate
     */
    public static BiPredicate<Game, View> readyToReactWithBlood(int cost) {
        return allOf(isReadyToReact(), canPayBlood(cost));
    }

    /**
     * Requires the action {@code provider} to be non-null, in play, and uncontested.
     *
     * @return in-play uncontested provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerInPlay() {
        return (game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isAnyContested();
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, and unlocked.
     *
     * @return unlocked in-play provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerUnlocked() {
        return (game, provider, subject) -> provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, and controlled
     * by {@code subject} (or by {@code subject}'s controller when {@code subject} is a minion).
     *
     * @return controller-matched in-play provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerControlledBySubject() {
        return (game, provider, subject) -> {
            if (provider == null || subject == null || !provider.isInPlay() || provider.isAnyContested()
                    || (game != null && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider))) {
                return false;
            }
            UUID subjectPlayerId = resolvePlayerId(subject);
            return subjectPlayerId != null
                    && subjectPlayerId.equals(provider.optionalId(Attributes.CONTROLLER).orElse(null));
        };
    }

    /**
     * Requires the acting Methuselah (or subject's controller) NOT to currently control any in-play
     * or contested copy of {@code cardId} (e.g. {@code Visit from the Capuchin} {@code [PIB 20121031]}).
     *
     * @param cardId KRCG card ID to disallow duplicates of
     * @return predicate returning {@code true} when no copy is currently controlled
     */
    public static BiPredicate<Game, View> doesNotControlCardId(String cardId) {
        Objects.requireNonNull(cardId, "cardId is null");
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            UUID playerId = resolvePlayerId(subject);
            if (playerId == null) {
                return false;
            }
            return game.views().noneMatch(v -> (v.isInPlay() || v.isAnyContested())
                    && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        };
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, unlocked, and controlled
     * by {@code subject} (or by {@code subject}'s controller when {@code subject} is a minion).
     *
     * @return unlocked controller-matched in-play provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerUnlockedControlledBySubject() {
        return (game, provider, subject) -> providerUnlocked().test(game, provider, subject)
                && providerControlledBySubject().test(game, provider, subject);
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, and attached directly
     * to {@code subject}.
     *
     * @return attached-to-subject in-play provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerAttachedToSubject() {
        return (game, provider, subject) -> {
            if (provider == null
                    || subject == null
                    || !provider.isInPlay()
                    || provider.isAnyContested()
                    || (game != null && net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider))
                    || !subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                return false;
            }
            Card providerCard = provider.optionalCard().orElse(null);
            if (providerCard != null && "Retainer".equalsIgnoreCase(providerCard.get(Card.TYPE))) {
                if (subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                    return false;
                }
                if (!providerCard.isRetainerTorporActive()
                        && (subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || subject.isAnyContested())) {
                    return false;
                }
            }
            return true;
        };
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, unsuppressed, and attached
     * directly to {@code subject}, allowing torpor hosts (for retainers explicitly active in
     * torpor such as {@code Swarm} or {@code Charnas the Imp}).
     *
     * @return attached-to-in-play-subject provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerAttachedToInPlaySubject() {
        return (game, provider, subject) -> provider != null
                && subject != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && (game == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider))
                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null));
    }

    /**
     * Requires the action {@code provider} to be in play, uncontested, unlocked, and attached
     * directly to {@code subject}.
     *
     * @return unlocked attached-to-subject in-play provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerUnlockedAttachedToSubject() {
        return (game, provider, subject) -> providerUnlocked().test(game, provider, subject)
                && providerAttachedToSubject().test(game, provider, subject);
    }

    /**
     * Requires the action {@code provider} not to have consumed its default once-per-turn usage slot.
     *
     * @return once-per-turn provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedThisTurn() {
        return (game, provider, subject) -> provider != null && !provider.isUsedThisTurn();
    }

    /**
     * Requires the action {@code provider} not to have consumed the given once-per-turn usage {@code key}.
     *
     * @param key non-blank usage key
     * @return keyed once-per-turn provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedThisTurn(
            String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, provider, subject) -> provider != null && !provider.isUsedThisTurn(key);
    }

    /**
     * Requires the action {@code provider} not to have consumed the given once-per-round usage {@code key}.
     *
     * @param key non-blank usage key
     * @return keyed once-per-round provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedInRound(
            String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, provider, subject) -> provider != null && !provider.isUsedInRound(key);
    }

    /**
     * Requires the action {@code provider} not to have consumed the given once-per-combat-round
     * usage {@code key}.
     *
     * @param key usage key, must not be null
     * @return keyed once-per-combat-round provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedInCombatRound(
            String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, provider, subject) -> provider != null && !provider.isUsedInCombatRound(key);
    }

    /**
     * Requires the action {@code provider} not to have consumed the given once-per-combat
     * usage {@code key}.
     *
     * @param key usage key, must not be null
     * @return keyed once-per-combat provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedInCombat(
            String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, provider, subject) -> provider != null && !provider.isUsedInCombat(key);
    }

    /**
     * Requires the action {@code provider} not to have consumed the given once-per-action
     * usage {@code key}.
     *
     * @param key usage key, must not be null
     * @return keyed once-per-action provider usage predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotUsedInAction(
            String key) {
        Objects.requireNonNull(key, "key is null");
        return (game, provider, subject) -> provider != null && !provider.isUsedInAction(key);
    }

    /**
     * Combines multiple {@link net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate}
     * checks using short-circuiting logical AND.
     *
     * @param predicates provider predicates to combine, must not be null
     * @return combined AND provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerAllOf(
            net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate... predicates) {
        Objects.requireNonNull(predicates, "predicates is null");
        for (var predicate : predicates) {
            Objects.requireNonNull(predicate, "predicate element is null");
        }
        return (game, provider, subject) -> {
            for (var predicate : predicates) {
                if (!predicate.test(game, provider, subject)) {
                    return false;
                }
            }
            return true;
        };
    }

    /**
     * Lifts a subject-oriented {@link BiPredicate} so that it evaluates against the action
     * {@code provider} view instead of {@code subject}.
     *
     * @param requirement predicate evaluated as {@code requirement.test(game, provider)}, must not be null
     * @return provider-oriented predicate delegating to {@code requirement}
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerMatches(
            BiPredicate<Game, View> requirement) {
        Objects.requireNonNull(requirement, "requirement is null");
        return (game, provider, subject) -> provider != null && requirement.test(game, provider);
    }

    /**
     * Requires the action {@code provider} to reside in {@link Region#READY} and not be contested.
     *
     * @return ready uncontested provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerReady() {
        return (game, provider, subject) -> provider != null
                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !provider.isContested();
    }

    /**
     * Requires the action {@code provider} to reside in {@link Region#READY}, be uncontested,
     * and be controlled by {@code subject} (or by {@code subject}'s controller when {@code subject}
     * is a minion).
     *
     * @return ready controller-matched provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerReadyControlledBySubject() {
        return providerAllOf(providerReady(), providerControlledBySubject());
    }

    /**
     * Requires the action {@code provider} to reside in {@link Region#READY}, be uncontested,
     * unlocked, and controlled by {@code subject} (or by {@code subject}'s controller).
     *
     * @return ready unlocked controller-matched provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerReadyUnlockedControlledBySubject() {
        return providerAllOf(providerReady(), providerUnlockedControlledBySubject());
    }

    /**
     * Requires the action {@code provider} to be non-null and not contested (neither in
     * {@link Region#CONTESTED} nor marked {@link Attributes#CONTESTED_IN_PLAY}).
     *
     * @return non-contested provider predicate
     */
    public static net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder.ProviderPredicate providerNotAnyContested() {
        return (game, provider, subject) -> provider != null && !provider.isAnyContested();
    }

    private static UUID resolvePlayerId(View subject) {
        if (subject == null) {
            return null;
        }
        if (subject.type() == EntityType.PLAYER) {
            return subject.id();
        }
        return subject.optionalId(Attributes.CONTROLLER).orElse(null);
    }

    private static String resolveDisciplineKey(String discipline) {
        Objects.requireNonNull(discipline, "discipline is null");
        if (discipline.length() == 3) {
            return DisciplineHelper.toDiscipline(discipline);
        }
        return discipline;
    }

    /**
     * Returns {@code true} if the specified {@link net.vekn.vtes.views.GameActionView} is being
     * played using any of {@code disciplines} (specified as 3-letter codes such as {@code "aus"}
     * or full discipline names such as {@link Disciplines#AUSPEX}).
     * <p>
     * Inspects {@link View#effectDisciplines()} first (covering both single-discipline modes and
     * multi-discipline opt-out cards whose discipline set is chosen during argument gathering),
     * then {@code definition().requiredDisciplines()}, and finally the played card's printed
     * disciplines only when neither action-level list is populated.
     *
     * @param gameAction  the game action being evaluated (for example, in {@code CANCEL_WINDOW})
     * @param disciplines target discipline codes or full names to match
     * @return {@code true} if {@code gameAction} uses at least one matching discipline
     */
    public static boolean gameActionUsesAnyDiscipline(
            net.vekn.vtes.views.GameActionView gameAction,
            java.util.Collection<String> disciplines) {
        if (gameAction == null || disciplines == null || disciplines.isEmpty()) {
            return false;
        }
        Set<String> targetKeys = new java.util.HashSet<>();
        for (String d : disciplines) {
            if (d != null && !d.isBlank()) {
                targetKeys.add(resolveDisciplineKey(d.trim()).toLowerCase(java.util.Locale.ROOT));
            }
        }
        java.util.List<String> activeDisciplines = gameAction.effectDisciplines();
        if (activeDisciplines.isEmpty()) {
            activeDisciplines = gameAction.definition().requiredDisciplines();
        }
        if (!activeDisciplines.isEmpty()) {
            for (String used : activeDisciplines) {
                if (used != null && !used.isBlank()
                        && targetKeys.contains(resolveDisciplineKey(used.trim()).toLowerCase(java.util.Locale.ROOT))) {
                    return true;
                }
            }
            return false;
        }
        Card card = gameAction.provider().flatMap(View::optionalCard)
                .or(() -> gameAction.subject().flatMap(View::optionalCard))
                .orElse(null);
        if (card == null) {
            return false;
        }
        for (String d : disciplines) {
            if (d != null && !d.isBlank()) {
                String key = resolveDisciplineKey(d.trim());
                if (card.get(key) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String formatDisciplineCode(String discipline, boolean superior) {
        String key = resolveDisciplineKey(discipline);
        String abbr = DisciplineHelper.toAbbreviation(
                key, superior ? DisciplineLevel.SUPERIOR : DisciplineLevel.INFERIOR);
        if (abbr != null && !abbr.isBlank()) {
            return abbr;
        }
        String fallback = discipline.length() >= 3 ? discipline.substring(0, 3) : discipline;
        return superior ? fallback.toUpperCase(java.util.Locale.ROOT) : fallback.toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Tests whether {@code target} is protected by an attached permanent granting immunity to
     * actions from other Methuselahs (such as {@code Secure Haven}), used both by single-target
     * argument validation and by multi-target actions such as {@code Jaroslav Pascek}
     * ({@code 200678}, {@code [RTR 20080808]}).
     *
     * @param actingPlayerId UUID of the Methuselah controlling the acting minion
     * @param target         candidate target minion view
     * @return {@code true} if {@code target} cannot be affected by {@code actingPlayerId}'s action
     */
    public static boolean isMinionImmuneToOtherPlayerAction(UUID actingPlayerId, View target) {
        if (actingPlayerId == null || target == null || !target.isInPlay() || target.isAnyContested()) {
            return false;
        }
        if (actingPlayerId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        return target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && (att.game() == null || !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(att.game(), att))
                && (hasCardFlag(att, Attributes.HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS)
                || (hasCardFlag(att, Attributes.HOST_IMMUNE_TO_OTHER_PLAYER_ACTIONS_WHEN_READY)
                && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)));
    }

    /**
     * Predicate matching any monster ({@code [ANK 20200203-2]} / {@code [LSJ 20060515]}): any
     * vampire, or any ally that is neither Imbued, Mortal, nor Animal.
     *
     * @return predicate returning {@code true} when the view is a monster
     */
    public static BiPredicate<Game, View> isMonster() {
        return (game, view) -> {
            if (game == null || view == null) {
                return false;
            }
            if (isVampire().test(game, view)) {
                return true;
            }
            boolean isRetainer = view.optionalCard()
                    .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false);
            if ((!isAlly().test(game, view) && !isRetainer) || isImbued().test(game, view)) {
                return false;
            }
            String sub = view.optionalString(Card.SUBTYPE)
                    .or(() -> view.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                    .orElse("");
            if (sub.isBlank()) {
                return false;
            }
            return !net.vekn.vtes.cards.crypt.CryptCardHelpers.isSubtype(view, "Mortal")
                    && !net.vekn.vtes.cards.crypt.CryptCardHelpers.isSubtype(view, "Hunter")
                    && !net.vekn.vtes.cards.crypt.CryptCardHelpers.isSubtype(view, "Animal");
        };
    }

    /**
     * Returns the number of oath counters placed on {@code target} by {@code sourceVampireId}
     * (stored in {@link Attributes#OATH_COUNTERS}).
     *
     * @param target          vampire view carrying oath counters, may be {@code null}
     * @param sourceVampireId UUID of the vampire that placed the oath counters, may be {@code null}
     * @return non-negative oath counter count
     */
    public static int oathCountersFrom(View target, UUID sourceVampireId) {
        if (target == null || sourceVampireId == null) {
            return 0;
        }
        String raw = target.optionalString(Attributes.OATH_COUNTERS).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        int total = 0;
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", 2);
            if (parts.length == 2) {
                try {
                    if (sourceVampireId.equals(UUID.fromString(parts[0].trim()))) {
                        int count = Integer.parseInt(parts[1].trim());
                        if (count > 0) {
                            total += count;
                        }
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return total;
    }

    private record DisciplineTaggedPredicate(
            BiPredicate<Game, View> delegate,
            java.util.List<String> disciplines) implements BiPredicate<Game, View> {

        @Override
        public boolean test(Game game, View subject) {
            return delegate.test(game, subject);
        }
    }
}
