package net.vekn.vtes.cards;

import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Reusable library of composable {@link BiPredicate} requirement checks for game action
 * assignability ({@link GameActionDefinition#isAssignable(Game, View)}) and usability
 * ({@link GameActionDefinition#isUsable(Game, View)}).
 */
public final class CardRequirements {

    private CardRequirements() {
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
        for (BiPredicate<Game, View> predicate : predicates) {
            Objects.requireNonNull(predicate, "predicate element is null");
        }
        return (game, subject) -> {
            for (BiPredicate<Game, View> predicate : predicates) {
                if (!predicate.test(game, subject)) {
                    return false;
                }
            }
            return true;
        };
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
     * Requires the subject to be a {@link EntityType#PLAYER} view with at least one card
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
     * @param minionRequirement predicate evaluated against each controlled minion view,
     *                          must not be null
     * @return controlled-minion requirement predicate
     */
    public static BiPredicate<Game, View> controlsMinionMatching(BiPredicate<Game, View> minionRequirement) {
        return controlsMinionsMatching(1, minionRequirement);
    }

    /**
     * Requires the subject player to control at least {@code minCount} distinct minions
     * matching {@code minionRequirement}.
     *
     * @param minCount          minimum number of matching controlled minions required
     * @param minionRequirement predicate evaluated against each controlled minion view,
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
     * Requires the subject to be a minion (crypt vampire/imbued, minion view, or ally).
     *
     * @return minion requirement predicate
     */
    public static BiPredicate<Game, View> isMinion() {
        return (game, subject) -> subject != null
                && (subject.type() == EntityType.MINION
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
                && subject.optionalCard()
                        .map(Card::isVampire)
                        .orElse(subject.type() == EntityType.MINION);
    }

    /**
     * Requires the subject to be an Imbued.
     *
     * @return imbued requirement predicate
     */
    public static BiPredicate<Game, View> isImbued() {
        return (game, subject) -> subject != null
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
        return (game, subject) -> subject != null && "Ally".equals(subject.get(Card.TYPE));
    }

    /**
     * Requires the subject to possess at least inferior proficiency in the given discipline
     * (accepts either full discipline names from {@link Disciplines} or 3-letter codes).
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasDiscipline(String discipline) {
        String key = resolveDisciplineKey(discipline);
        return (game, subject) -> subject != null
                && subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE)
                        .value() != DisciplineLevel.NONE;
    }

    /**
     * Requires the subject to possess superior proficiency in the given discipline
     * (accepts either full discipline names from {@link Disciplines} or 3-letter codes).
     *
     * @param discipline discipline name or 3-letter code, must not be null
     * @return superior discipline requirement predicate
     */
    public static BiPredicate<Game, View> hasSuperiorDiscipline(String discipline) {
        String key = resolveDisciplineKey(discipline);
        return (game, subject) -> subject != null
                && subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE)
                        .value() == DisciplineLevel.SUPERIOR;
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
     * Requires the subject to possess superior proficiency in at least one of the listed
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
                if (meetsDisciplineLevel(subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE).value(),
                        superiorOnly)) {
                    return true;
                }
            }
            return false;
        };
    }

    private static BiPredicate<Game, View> allDisciplinesAtLeast(boolean superiorOnly, String... disciplines) {
        Objects.requireNonNull(disciplines, "disciplines is null");
        String[] keys = Arrays.stream(disciplines).map(CardRequirements::resolveDisciplineKey).toArray(String[]::new);
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            for (String key : keys) {
                if (!meetsDisciplineLevel(subject.enumValue(key, DisciplineLevel.class, DisciplineLevel.NONE).value(),
                        superiorOnly)) {
                    return false;
                }
            }
            return true;
        };
    }

    private static boolean meetsDisciplineLevel(DisciplineLevel level, boolean superiorOnly) {
        return superiorOnly ? level == DisciplineLevel.SUPERIOR : level != DisciplineLevel.NONE;
    }

    /**
     * Requires the subject's evaluated clan to match the specified clan.
     *
     * @param clan required clan name, must not be null
     * @return clan requirement predicate
     */
    public static BiPredicate<Game, View> hasClan(String clan) {
        Objects.requireNonNull(clan, "clan is null");
        return (game, subject) -> subject != null && clan.equals(subject.value(Attributes.CLAN).value());
    }

    /**
     * Requires the subject's evaluated clan to match at least one of the specified clans.
     *
     * @param clans allowed clan names, must not be null
     * @return multi-clan requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyClan(String... clans) {
        Objects.requireNonNull(clans, "clans is null");
        return (game, subject) -> subject != null
                && Arrays.asList(clans).contains(subject.value(Attributes.CLAN).value());
    }

    /**
     * Requires the subject to belong to a clan other than the specified clan.
     *
     * @param clan excluded clan name, must not be null
     * @return negative clan requirement predicate
     */
    public static BiPredicate<Game, View> hasNotClan(String clan) {
        Objects.requireNonNull(clan, "clan is null");
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            String actual = subject.value(Attributes.CLAN).value();
            return actual != null && !clan.equals(actual);
        };
    }

    /**
     * Requires the subject's evaluated Path of Enlightenment to match the specified path.
     *
     * @param path required path name, must not be null
     * @return path requirement predicate
     */
    public static BiPredicate<Game, View> hasPath(String path) {
        Objects.requireNonNull(path, "path is null");
        return (game, subject) -> subject != null && path.equals(subject.value(Card.PATH).value());
    }

    /**
     * Requires the subject's evaluated Path of Enlightenment to match any of the specified paths.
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
        return (game, subject) -> subject != null
                && subject.enumValue(Attributes.SECT, Sect.class).value() == sect;
    }

    /**
     * Requires the subject's evaluated political sect to match any of the specified sects.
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
            Sect actual = subject.enumValue(Attributes.SECT, Sect.class).value();
            return actual != null && Arrays.asList(sects).contains(actual);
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
            Sect actual = subject.enumValue(Attributes.SECT, Sect.class).value();
            return actual != null && actual != sect;
        };
    }

    /**
     * Requires the subject's evaluated political title to match the specified title.
     *
     * @param title required title, must not be null
     * @return title requirement predicate
     */
    public static BiPredicate<Game, View> hasTitle(Title title) {
        Objects.requireNonNull(title, "title is null");
        return (game, subject) -> subject != null
                && subject.enumValue(Attributes.TITLE, Title.class).value() == title;
    }

    /**
     * Requires the subject's evaluated political title to match any of the specified titles.
     *
     * @param titles allowed titles, must not be null
     * @return multi-title requirement predicate
     */
    public static BiPredicate<Game, View> hasAnyTitle(Title... titles) {
        Objects.requireNonNull(titles, "titles is null");
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            Title actual = subject.enumValue(Attributes.TITLE, Title.class).value();
            return actual != null && Arrays.asList(titles).contains(actual);
        };
    }

    /**
     * Requires the subject to hold any political title.
     *
     * @return titled requirement predicate
     */
    public static BiPredicate<Game, View> isTitled() {
        return (game, subject) -> subject != null
                && subject.enumValue(Attributes.TITLE, Title.class).value() != null;
    }

    /**
     * Requires the subject to hold no political title.
     *
     * @return non-titled requirement predicate
     */
    public static BiPredicate<Game, View> isNonTitled() {
        return (game, subject) -> subject != null
                && subject.enumValue(Attributes.TITLE, Title.class).value() == null;
    }

    /**
     * Requires the subject's evaluated capacity to be greater than or equal to {@code minCapacity}.
     *
     * @param minCapacity minimum capacity threshold
     * @return minimum capacity requirement predicate
     */
    public static BiPredicate<Game, View> hasMinCapacity(int minCapacity) {
        return (game, subject) -> subject != null
                && subject.integerValue(Attributes.CAPACITY, 0).value() >= minCapacity;
    }

    /**
     * Requires the subject's evaluated capacity to be strictly positive and less than or equal to {@code maxCapacity}.
     *
     * @param maxCapacity maximum capacity threshold
     * @return maximum capacity requirement predicate
     */
    public static BiPredicate<Game, View> hasMaxCapacity(int maxCapacity) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            int capacity = subject.integerValue(Attributes.CAPACITY, 0).value();
            return capacity > 0 && capacity <= maxCapacity;
        };
    }

    /**
     * Requires a boolean faction/trait attribute to evaluate to {@code true} on the subject.
     *
     * @param traitAttribute trait attribute key, must not be null
     * @return trait requirement predicate
     */
    public static BiPredicate<Game, View> hasTrait(String traitAttribute) {
        Objects.requireNonNull(traitAttribute, "traitAttribute is null");
        return (game, subject) -> subject != null
                && subject.booleanValue(traitAttribute, false).value();
    }

    /**
     * Requires the subject to have the Black Hand trait.
     *
     * @return Black Hand requirement predicate
     */
    public static BiPredicate<Game, View> isBlackHand() {
        return hasTrait("blackHand");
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
        return hasTrait("infernal");
    }

    /**
     * Requires the subject to have the Red List trait.
     *
     * @return Red List requirement predicate
     */
    public static BiPredicate<Game, View> isRedList() {
        return hasTrait("redList");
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
                && !subject.isContested();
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
     * Requires the subject to be in {@link Region#READY}, not contested, and unlocked.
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
     * Requires the subject minion to have at least {@code cost} blood counters.
     *
     * @param cost required blood cost
     * @return blood cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayBlood(int cost) {
        return (game, subject) -> subject != null
                && subject.optionalInteger(Attributes.BLOOD, 0) >= cost;
    }

    /**
     * Requires the player (or controlling Methuselah of the subject) to have at least
     * {@code cost} pool counters.
     *
     * @param cost required pool cost
     * @return pool cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayPool(int cost) {
        return (game, subject) -> {
            if (subject == null) {
                return false;
            }
            if (subject.type() == EntityType.PLAYER) {
                return subject.as(PlayerView.class).pool() >= cost;
            }
            if (subject.optionalId(Attributes.CONTROLLER).isEmpty()) {
                return false;
            }
            return subject.controller().as(PlayerView.class).pool() >= cost;
        };
    }

    /**
     * Requires the subject Imbued minion to have at least {@code cost} conviction counters.
     *
     * @param cost required conviction cost
     * @return conviction cost requirement predicate
     */
    public static BiPredicate<Game, View> canPayConviction(int cost) {
        return (game, subject) -> subject != null
                && Math.max(subject.optionalInteger("conviction", 0),
                        subject.optionalInteger(Attributes.BLOOD, 0)) >= cost;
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
}
