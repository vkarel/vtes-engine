package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;
import net.vekn.vtes.effects.arguments.*;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Domain helpers, target/allocation arguments, validators, and resolvers for political actions and referendums.
 */
public final class PoliticalReferendumActions {
    private PoliticalReferendumActions() {
    }

    /**
     * Parses an allocation string formatted as {@code "<uuid>=<amount>,..."} or
     * {@code "<uuid>:<amount>,..."} into an ordered map of target IDs to positive
     * amounts.
     *
     * @param raw the serialized allocation string
     * @return an unmodifiable ordered map of target UUIDs to positive integer
     * allocations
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
                PlayerView player = game.view().players().stream()
                        .filter(p -> entry.getKey().equals(p.id()))
                        .findFirst()
                        .orElse(null);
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
            PlayerView actorPlayer = game.view().player(actionView.controllerId());
            PlayerView target = game.view().players().stream()
                    .filter(p -> targetPlayerId.equals(p.id()))
                    .findFirst()
                    .orElse(null);
            return !actorPlayer.isOusted()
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
                PlayerView recipient = game.view().players().stream()
                        .filter(p -> entry.getKey().equals(p.id()))
                        .findFirst()
                        .orElse(null);
                if (recipient == null || recipient.isOusted()) {
                    return false;
                }
                sum += entry.getValue();
            }
            return sum == 3;
        };
    }

    /**
     * Creates a structured {@link EntityChoiceArgument} selecting a ready vampire who has cast
     * votes or ballots in the current referendum.
     *
     * @return configured {@link EntityChoiceArgument} for {@link Attributes#TARGET_MINION}
     */
    public static EntityChoiceArgument referendumVotedVampireTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready vampire who voted in this referendum")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    Optional<ReferendumView> referendum = game.view().currentReferendum();
                    if (referendum.isEmpty()) {
                        return List.of();
                    }
                    ReferendumView ref = referendum.get();
                    return game.views()
                            .filter(v -> isVampire().test(game, v)
                                    && isReady().test(game, v)
                                    && ref.hasMinionCastVotesOrBallots(v.id()))
                            .map(View::id)
                            .toList();
                })
                .build();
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
                    .map(game::getView)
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
                    .map(game::getView)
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
                            && hasClan(Clan.LASOMBRA).test(game, v)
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
                .description("Choose another Methuselah")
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
                .description("Choose a vampire in torpor")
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
                .description("Allocate pool among Methuselahs")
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
                .description("Choose a Methuselah with more pool than you")
                .entityTypes(EntityType.PLAYER)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    PlayerView actorPlayer = game.view().player(actionView.controllerId());
                    if (actorPlayer.isOusted()) {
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
                .description("Allocate pool from the chosen Methuselah")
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
                .description("Choose blood to burn for extra votes")
                .min(0)
                .max(actionView -> {
                    Game game = actionView.game();
                    return actionView.optionalId(Attributes.ACTING_MINION)
                            .map(game::getView)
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
                .description("Choose pool to gain instead of blood")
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
                .description("Allocate blood among your ready Lasombra and pool to yourself")
                .targetEntityTypes(EntityType.PLAYER, EntityType.MINION)
                .candidates(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    return caps != null ? List.copyOf(caps.keySet()) : List.of();
                })
                .perTargetMax(PoliticalReferendumActions::computeAmiciNoctisCaps)
                .exactTotal(actionView -> {
                    Map<UUID, Integer> caps = computeAmiciNoctisCaps(actionView);
                    if (caps == null) {
                        return -1;
                    }
                    ReferendumView referendum = actionView.game().view().currentReferendum().orElse(null);
                    if (referendum == null) {
                        return -1;
                    }
                    if (referendum.passedBy() <= 0) {
                        return referendum.optionalBoolean(Attributes.AUTO_PASSED, false) ? 0 : -1;
                    }
                    int capacity = caps.values().stream().mapToInt(Integer::intValue).sum();
                    return Math.min(referendum.passedBy(), capacity);
                })
                .minTargets(0)
                .minPerTarget(1)
                .unit("pool/blood")
                .build();
    }

    private static Map<UUID, Integer> computeAmiciNoctisCaps(GameActionView actionView) {
        Game game = actionView.game();
        ReferendumView referendum = game.view().currentReferendum().orElse(null);
        if (referendum == null
                || referendum.outcome().orElse(null) != ReferendumOutcome.PASSED
                || (referendum.passedBy() <= 0 && !referendum.optionalBoolean(Attributes.AUTO_PASSED, false))) {
            return null;
        }
        UUID actorPlayerId = actionView.controllerId();
        View actingMinion = actionView.optionalId(Attributes.ACTING_MINION)
                .map(game::getView)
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
                        && hasClan(Clan.LASOMBRA).test(game, v)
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
            PlayerView player = game.view().player(entry.getKey());
            if (!player.isOusted()) {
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
        moveMinionToUncontrolledInternal(game, targetMinion);
    }

    /**
     * Moves an in-play vampire or imbued to its owner's {@link Region#UNCONTROLLED} region, keeping
     * counters and attached cards while clearing locked state and restoring controller to owner
     * (used by {@code Exile [PRE]} {@code 100673}).
     *
     * @param game         the game state, must not be null
     * @param targetMinion the vampire or imbued view to move, ignored if null
     */
    public static void moveVampireOrImbuedToUncontrolled(Game game, View targetMinion) {
        Objects.requireNonNull(game, "Game is null");
        if (targetMinion == null || (!isVampire().test(game, targetMinion) && !isImbued().test(game, targetMinion))) {
            return;
        }
        moveMinionToUncontrolledInternal(game, targetMinion);
    }

    private static void moveMinionToUncontrolledInternal(Game game, View targetMinion) {
        UUID ownerId = targetMinion.ownerId();
        UUID previousControllerId = targetMinion.controllerId();
        PlayerView ownerPlayer = game.view().player(ownerId);
        PlayerView previousController = game.view().player(previousControllerId);

        if (targetMinion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !targetMinion.isAnyContested()) {
            net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                    game,
                    net.vekn.vtes.triggers.TriggerContext.minionLeaveReady(
                            targetMinion.id(), Region.UNCONTROLLED, previousControllerId));
        }
        targetMinion.set(Attributes.LOCKED, false);
        targetMinion.set(Attributes.CONTROLLER, ownerId);
        if (targetMinion.type() == EntityType.CARD) {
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
        Objects.requireNonNull(game, "game is null");
        List<View> temporaryMinions = game.views()
                .filter(v -> v.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isPresent())
                .toList();
        for (View minion : temporaryMinions) {
            UUID returnToId = minion.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).orElse(null);
            UUID stealerId = minion.optionalId(Attributes.TEMPORARY_CONTROL_STEALER).orElse(null);
            minion.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, (UUID) null);
            minion.set(Attributes.TEMPORARY_CONTROL_STEALER, (UUID) null);
            // [ANK 20210313]: If the stealer lost control before end of turn, do not return it.
            if (stealerId != null && !stealerId.equals(minion.optionalId(Attributes.CONTROLLER).orElse(null))) {
                continue;
            }
            PlayerView returnPlayer = returnToId != null ? game.view().player(returnToId) : null;
            PlayerView currentCtrl = game.view().player(minion.controllerId());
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
     * Serialized attribute key storing the UUID of the Methuselah who stole a minion via
     * {@code Ayelea, The Manipulator} ({@code 200152}), so end-of-turn countdown tracks the
     * stealing Methuselah's turns even if a third player later steals the minion.
     */
    public static final String AYELEA_STEALING_CONTROLLER = "ayeleaStealingController";

    /**
     * Counts down and returns any minions under end-of-turn temporary control (e.g., stolen by
     * {@code Ayelea, The Manipulator} {@code 200152}) when the active Methuselah's discard phase ends.
     *
     * @param game the game state, ignored if null
     */
    public static void returnEndOfTurnTemporaryControlMinions(Game game) {
        Objects.requireNonNull(game, "game is null");
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId == null) {
            return;
        }
        game.views()
                .filter(v -> v.optionalInteger(CryptCardsAmToAz.AYELEA_RETURN_TURNS, 0) > 0)
                .filter(v -> {
                    UUID thiefId = v.optionalId(AYELEA_STEALING_CONTROLLER)
                            .or(() -> v.optionalId(Attributes.CONTROLLER))
                            .orElse(null);
                    return activePlayerId.equals(thiefId);
                })
                .toList()
                .forEach(stolen -> {
                    int rem = stolen.optionalInteger(CryptCardsAmToAz.AYELEA_RETURN_TURNS, 0) - 1;
                    if (rem <= 0) {
                        UUID origId = stolen.optionalId(CryptCardsAmToAz.AYELEA_ORIGINAL_CONTROLLER).orElse(null);
                        UUID currentCtrlId = stolen.optionalId(Attributes.CONTROLLER).orElse(null);
                        stolen.set(CryptCardsAmToAz.AYELEA_ORIGINAL_CONTROLLER, (UUID) null);
                        stolen.set(AYELEA_STEALING_CONTROLLER, (UUID) null);
                        stolen.set(CryptCardsAmToAz.AYELEA_RETURN_TURNS, (String) null);
                        PlayerView origPlayer = origId != null && game.hasView(origId)
                                ? game.view().player(origId)
                                : null;
                        if (origPlayer == null || origPlayer.isOusted()) {
                            stolen.moveTo(Region.REMOVED);
                        } else {
                            stolen.set(Attributes.CONTROLLER, origId);
                            game.checkContest(stolen);
                            game.checkTitleContest(stolen);
                            origPlayer.reconcile();
                        }
                        if (currentCtrlId != null && !currentCtrlId.equals(origId) && game.hasView(currentCtrlId)) {
                            game.view().player(currentCtrlId).reconcile();
                        }
                    } else {
                        stolen.set(CryptCardsAmToAz.AYELEA_RETURN_TURNS, rem);
                    }
                });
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
                PlayerView recipient = game.view().player(entry.getKey());
                if (!recipient.isOusted() && share > 0) {
                    recipient.set(Attributes.POOL, recipient.pool() + share);
                    remaining -= share;
                }
            }
        } else {
            PlayerView caller = referendum.callingPlayer();
            if (!caller.isOusted()) {
                caller.set(Attributes.POOL, caller.pool() + gainedTotal);
            }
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
                PlayerView voter = game.view().player(voterId);
                if (!voter.isOusted()) {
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
                PlayerView caller = referendum.callingPlayer();
                if (!caller.isOusted()) {
                    caller.set(Attributes.POOL, caller.pool() + toPool);
                }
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
                PlayerView actorPlayer = game.view().player(actorPlayerId);
                if (!actorPlayer.isOusted()) {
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
     * Creates the {@link GameActionArgument} selecting a Sabbat vampire in the
     * acting
     * player's uncontrolled region for {@code Magnetic Authority [dom]/[pot]}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument magneticAuthorityTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose an uncontrolled Sabbat vampire you control")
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        UUID ctrlId = action.actingPlayerId();
        if (!superior) {
            effect.optionalId(Attributes.TARGET_MINION)
                    .map(game::getView)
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Set<UUID> anarchControllers = new LinkedHashSet<>();
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && hasSect(Sect.ANARCH).test(game, v))
                .toList()
                .forEach(anarch -> {
                    gainBloodCapped(anarch, 1);
                    anarch.optionalId(Attributes.CONTROLLER).ifPresent(anarchControllers::add);
                });
        for (UUID ctrlId : anarchControllers) {
            PlayerView ctrl = game.view().player(ctrlId);
            if (!ctrl.isOusted()) {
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
                .description("Choose a ready Sabbat vampire (capacity 7 or more)")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Optional<View> targetOpt = referendum.targetMinion();
        if (targetOpt.isEmpty()) {
            return;
        }
        Optional<View> cardOpt = referendum.optionalId(Attributes.SOURCE_CARD)
                .map(game::getView)
                .or(() -> referendum.optionalId(Attributes.ACTION)
                        .map(aid -> game.getView(aid, ActionView.class))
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
            referendum.callingPlayer().reconcile();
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
                .description("Choose an in-play location")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> CardRequirements.isLocationPermanent().test(actionView.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a standard Camarilla Clan Justicar
     * title political action (e.g. {@code Toreador Justicar}, {@code Malkavian Justicar})
     * choosing a ready Camarilla vampire of {@code clan} and attaching the card in play when passed.
     *
     * @param clan required vampire clan name, must not be null
     * @return configured political action builder
     */
    public static GameActionDefinitionBuilder clanJusticarAction(String clan) {
        Objects.requireNonNull(clan, "Clan is null");
        Clan parsedClan = Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
        BiPredicate<Game, View> eligibleCandidate = (game, v) -> v != null
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && isVampire().test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && hasClan(parsedClan).test(game, v);
        return GameActionDefinitionBuilder.create()
                .political(ReferendumDefinition.builder()
                        .bonusVoteClan(clan)
                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Camarilla " + clan + " vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleCandidate.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .resolvePassed((game, ref) -> {
                            View target = ref.targetMinion().orElse(null);
                            View card = ref.action()
                                    .flatMap(a -> a.optionalId(Attributes.SOURCE_CARD))
                                    .map(game::getView)
                                    .orElse(null);
                            if (target != null && card != null) {
                                card.moveTo(Region.IN_PLAY);
                                target.attachView(card);
                                game.reconcile();
                                game.checkContest(card);
                                game.checkTitleContest(target);
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isReadyAndUnlocked(),
                        (game, subject) -> game != null
                                && game.views().anyMatch(v -> eligibleCandidate.test(game, v))));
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
                .description("Choose an active Methuselah")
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Optional<View> locOpt = referendum.optionalId(Attributes.TARGET_CARD)
                .map(game::getView);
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        for (PlayerView player : activePlayers(game)) {
            int lockedCount = (int) game.views()
                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isAnyContested()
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
     * {@code Revolutionary Council}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAnarchsArgument() {
        java.util.function.Function<GameActionView, List<UUID>> anarchCandidates = actionView -> {
            UUID ctrlId = actionView.controllerId();
            return actionView.game().views()
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isAnyContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.optionalBoolean(Attributes.LOCKED, false)
                            && isVampire().test(actionView.game(), v)
                            && hasSect(Sect.ANARCH).test(actionView.game(), v))
                    .map(View::id)
                    .toList();
        };
        return EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 0)
                .maxSelections(av -> anarchCandidates.apply(av).size())
                .candidates(anarchCandidates)
                .build()
                .withDescription("Choose 0 or more ready unlocked Anarchs you control to lock");
    }

    private static int selectedRevolutionaryCouncilAnarchCount(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        String anarchRaw = actionView.optionalString(Attributes.TARGET_MINIONS).orElse("").trim();
        if (anarchRaw.isEmpty() || "NONE".equalsIgnoreCase(anarchRaw)) {
            return 0;
        }
        return parseDistinctUuids(anarchRaw).size();
    }

    /**
     * Creates the {@link GameActionArgument} allocating {@code 2X} points among
     * Methuselahs, locations, and equipment for {@code Revolutionary Council}
     * (skipped automatically when {@code X == 0}).
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument revolutionaryCouncilAllocationsArgument() {
        return AllocationArgument.builder(Attributes.ALLOCATIONS)
                .targetEntityTypes(EntityType.PLAYER, EntityType.CARD)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> (v instanceof PlayerView p && !p.isOusted())
                                    || CardRequirements.isLocationPermanent().test(game, v)
                                    || isInPlayEquipment(game, v))
                            .map(View::id)
                            .toList();
                })
                .exactTotal(av -> 2 * selectedRevolutionaryCouncilAnarchCount(av))
                .perTargetMax(actionView -> {
                    Game game = actionView.game();
                    Map<UUID, Integer> caps = new java.util.LinkedHashMap<>();
                    game.views()
                            .filter(v -> CardRequirements.isLocationPermanent().test(game, v)
                                    || isInPlayEquipment(game, v))
                            .forEach(v -> caps.put(v.id(), 1));
                    return caps;
                })
                .unit("points")
                .build()
                .withDescription("Allocate 2 points per locked Anarch among Methuselahs, locations, and equipment")
                .when(av -> selectedRevolutionaryCouncilAnarchCount(av) > 0);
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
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
            View target = game.getView(targetId);
            if (target instanceof PlayerView p && !p.isOusted()) {
                payPool(game, p, pts);
            } else if (target.isInPlay()) {
                burnPermanentToAshHeap(game, target);
            }
        }
    }

    /**
     * Creates the {@link GameActionArgument} selecting a Methuselah (optional if
     * an uncontested location is in play) for {@code Cold War}.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarPlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .selections(0, 1)
                .minSelections(actionView -> {
                    Game game = actionView.game();
                    boolean hasLocation = game.views()
                            .anyMatch(v -> CardRequirements.isLocationPermanent().test(game, v));
                    return hasLocation ? 0 : 1;
                })
                .candidates(actionView -> actionView.game().view().players().stream()
                        .filter(p -> !p.isOusted())
                        .map(View::id)
                        .toList())
                .build()
                .withDescription("Choose a Methuselah to burn 3 pool (or leave empty to choose a location)");
    }

    private static boolean coldWarHasChosenPlayer(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        String raw = actionView.optionalString(Attributes.TARGET_PLAYER).orElse("").trim();
        return !raw.isEmpty() && !"NONE".equalsIgnoreCase(raw);
    }

    /**
     * Creates the {@link GameActionArgument} selecting a location for {@code Cold War},
     * enforcing that at least one target is chosen and choosing both requires a Cardinal or Regent.
     * Skipped automatically when a non-Cardinal/Regent already chose a Methuselah.
     *
     * @return configured {@link GameActionArgument}
     */
    public static GameActionArgument coldWarLocationArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .minSelections(actionView -> coldWarHasChosenPlayer(actionView) ? 0 : 1)
                .candidates(actionView -> {
                    Game game = actionView.game();
                    return game.views()
                            .filter(v -> CardRequirements.isLocationPermanent().test(game, v))
                            .map(View::id)
                            .toList();
                })
                .build()
                .withDescription("Choose a location to burn")
                .when(actionView -> {
                    if (!coldWarHasChosenPlayer(actionView)) {
                        return true;
                    }
                    boolean isCardinalOrRegent = actionView.subject()
                            .map(s -> CardRequirements.hasAnyTitle(net.vekn.vtes.enums.Title.CARDINAL,
                                    net.vekn.vtes.enums.Title.REGENT).test(actionView.game(), s))
                            .orElse(false);
                    if (!isCardinalOrRegent) {
                        return false;
                    }
                    Game game = actionView.game();
                    return game.views().anyMatch(v -> CardRequirements.isLocationPermanent().test(game, v));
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        String playerArg = referendum.optionalString(Attributes.TARGET_PLAYER).orElse("").trim();
        if (!playerArg.isEmpty() && !"NONE".equalsIgnoreCase(playerArg)) {
            try {
                UUID pid = UUID.fromString(playerArg);
                PlayerView p = game.view().player(pid);
                if (!p.isOusted()) {
                    payPool(game, p, 3);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore
            }
        }
        String locArg = referendum.optionalString(Attributes.TARGET_CARD).orElse("").trim();
        if (!locArg.isEmpty() && !"NONE".equalsIgnoreCase(locArg)) {
            try {
                UUID lid = UUID.fromString(locArg);
                game.views()
                        .filter(v -> lid.equals(v.id()) && v.isInPlay() && !v.isAnyContested())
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
        java.util.function.Function<GameActionView, List<UUID>> activePlayers = actionView ->
                actionView.game().view().players().stream()
                        .filter(p -> !p.isOusted())
                        .map(View::id)
                        .toList();
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                .entityTypes(EntityType.PLAYER)
                .selections(1, 1)
                .maxSelections(av -> Math.max(1, activePlayers.apply(av).size()))
                .candidates(activePlayers)
                .build()
                .withDescription("Choose one or more Methuselahs to burn pool");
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        List<UUID> playerIds = referendum.optionalString(Attributes.TARGET_PLAYERS)
                .map(PoliticalReferendumActions::parseDistinctUuids)
                .orElse(List.of());
        for (UUID pid : playerIds) {
            PlayerView player = game.view().player(pid);
            if (player.isOusted()) {
                continue;
            }
            boolean hasCap8Plus = game.views()
                    .anyMatch(v -> pid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !v.isAnyContested()
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && isVampire().test(game, v)
                            && v.integerValue(Attributes.CAPACITY, 0).value() >= 8);
            payPool(game, player, hasCap8Plus ? 4 : 1);
        }
    }

    /**
     * Standard action ID for {@code Sabbat Threat} ({@code 101668}) mandatory unlock-phase pool burn.
     */
    public static final String SABBAT_THREAT_UNLOCK_BURN = "101668:unlock_burn";

    /**
     * Standard action ID for {@code Sabbat Threat} ({@code 101668}) burning the Edge to clear threat counters.
     */
    public static final String SABBAT_THREAT_BURN_EDGE = "101668:burn_edge";

    /**
     * Creates the mandatory unlock-phase action for {@code Sabbat Threat} ({@code 101668}):
     * burns 1 pool for each threat counter on the active Methuselah (once per turn).
     *
     * @return configured {@link GameActionDefinition}
     */
    public static GameActionDefinition sabbatThreatUnlockBurn() {
        return GameActionDefinitionBuilder.create(SABBAT_THREAT_UNLOCK_BURN)
                .name("Sabbat Threat: Burn Pool for Threat Counters")
                .use()
                .mandatory()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        (game, subject) -> game != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && !active.isUsedThisTurn(SABBAT_THREAT_UNLOCK_BURN)
                                && active.optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0) > 0))
                .evaluate((game, av) -> {
                    PlayerView active = game.view().player(av.controllerId());
                    if (active == null || active.isOusted() || active.isUsedThisTurn(SABBAT_THREAT_UNLOCK_BURN)) {
                        return;
                    }
                    active.markUsedThisTurn(SABBAT_THREAT_UNLOCK_BURN);
                    int counters = active.optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0);
                    if (counters > 0) {
                        payPool(game, active, counters);
                    }
                    game.reconcile();
                })
                .build();
    }

    /**
     * Creates the optional action for {@code Sabbat Threat} ({@code 101668}): burn the Edge to
     * remove all threat counters from the controlling Methuselah ({@code [TOM 19951214-1]}).
     *
     * @return configured {@link GameActionDefinition}
     */
    public static GameActionDefinition sabbatThreatBurnEdge() {
        return GameActionDefinitionBuilder.create(SABBAT_THREAT_BURN_EDGE)
                .name("Sabbat Threat: Burn Edge to Clear Threat Counters")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> game != null
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && subject instanceof PlayerView p
                        && !p.isOusted()
                        && p.optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0) > 0
                        && game.view().hasEdge(p.id()))
                .evaluate((game, av) -> {
                    PlayerView p = game.view().player(av.controllerId());
                    if (p == null || p.isOusted() || !game.view().hasEdge(p.id())) {
                        return;
                    }
                    game.view().clearEdge();
                    p.set(Attributes.SABBAT_THREAT_COUNTERS, (String) null);
                    game.reconcile();
                })
                .build();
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
}
