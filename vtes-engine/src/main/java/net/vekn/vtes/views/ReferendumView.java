package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.events.ResolveReferendumEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.utils.Conversions;

import java.util.*;

/**
 * View projection representing an active political referendum or Blood Hunt vote
 * ({@link EntityType#REFERENDUM}).
 * <p>
 * Persists all referendum terms, cast vote and Priscus ballot entries, vote totals,
 * pass margin, Edge-burn status, abstaining minions, and clockwise polling impulse
 * strictly inside serialized {@link Entity} attributes so save/reload fidelity holds
 * at every referendum step ({@link ReferendumState#PRE_POLLING},
 * {@link ReferendumState#POLLING}, {@link ReferendumState#RESOLVING}, and
 * {@link ReferendumState#POST_REFERENDUM}).
 */
public class ReferendumView extends View {
    private static final List<String> STANDARD_TERM_ARGUMENTS = List.of(
            Attributes.TARGET,
            Attributes.TARGET_PLAYER,
            Attributes.TARGET_MINION,
            Attributes.TARGET_CARD,
            Attributes.ALLOCATIONS,
            Attributes.AMOUNT);

    private ReferendumDefinition definition;

    private enum VoteKind {
        MINION,
        PLAYER,
        EDGE
    }

    private record VoteEntry(VoteKind kind, UUID sourceId, UUID playerId, VoteSide side, int amount) {
        String encode() {
            return kind.name() + ":" + sourceId + ":" + playerId + ":" + side.name() + ":" + amount;
        }
    }

    private record BallotEntry(UUID minionId, UUID playerId, VoteSide side) {
        String encode() {
            return minionId + ":" + playerId + ":" + side.name();
        }
    }

    /**
     * Constructs a new referendum view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the referendum entity
     */
    public ReferendumView(Game game, UUID entityId) {
        super(game, entityId);
    }

    /**
     * Creates a new fluent builder for constructing a {@link ReferendumView}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent builder for constructing a {@link ReferendumView} bound to {@code game}.
     *
     * @param game the game instance, must not be null
     * @return a new builder
     */
    public static Builder builder(Game game) {
        return new Builder().game(game);
    }

    /**
     * Instantiates, registers, and initializes a {@link ReferendumView} from a completed
     * terms-gathering {@link GameActionView} and its {@link ReferendumDefinition}, linking
     * any active parent {@link ActionView}, copying all declared terms, setting
     * {@link Attributes#CURRENT_REFERENDUM} on {@link GameView}, and entering
     * {@link ReferendumState#PRE_POLLING} with impulse on the calling Methuselah.
     *
     * @param game             the game instance, must not be null
     * @param readyTermsAction the completed terms-gathering game action view, must not be null
     * @param refDef           the static referendum definition, must not be null
     * @return the initialized referendum view
     * @throws EngineInvalidArgumentException if calling player controller is missing
     */
    public static ReferendumView createFrom(
            Game game,
            GameActionView readyTermsAction,
            ReferendumDefinition refDef) {
        Objects.requireNonNull(game, "Game is null");
        TraceContext context = TraceContext.of(game, "ReferendumView.createFrom")
                .argument("readyTermsAction", readyTermsAction)
                .argument("refDef", refDef)
                .requireNonNull(readyTermsAction, "GameActionView is null")
                .requireNonNull(refDef, "ReferendumDefinition is null")
                .enter();

        UUID callingPlayerId = readyTermsAction.optionalId(Attributes.CONTROLLER)
                .orElseThrow(() -> context.invalidArgument("Calling player controller is missing").build());
        UUID actionId = readyTermsAction.optionalId(Attributes.ACTION)
                .or(() -> game.view().currentAction()
                        .filter(a -> a.state() == ActionState.REFERENDUM)
                        .map(ActionView::id))
                .orElse(null);
        ActionView parentAction = actionId != null ? findActionView(game, actionId).orElse(null) : null;
        UUID callingMinionId = readyTermsAction.optionalId(Attributes.ACTING_MINION)
                .or(readyTermsAction::subjectId)
                .or(() -> Optional.ofNullable(parentAction).map(ActionView::actingMinionId))
                .orElse(null);
        UUID sourceCardId = readyTermsAction.optionalId(Attributes.SOURCE_CARD)
                .or(() -> Optional.ofNullable(parentAction).flatMap(ActionView::sourceCardId))
                .orElse(null);
        String cardId = Optional.ofNullable(parentAction)
                .flatMap(ActionView::optionalCardId)
                .or(() -> sourceCardId != null
                        ? findView(game, sourceCardId).flatMap(v -> v.optionalString(Attributes.CARD_ID))
                        : Optional.empty())
                .orElse(null);

        Builder builder = builder(game)
                .referendumDefinitionId(refDef.id())
                .callingPlayerId(callingPlayerId);
        if (callingMinionId != null) {
            builder.callingMinionId(callingMinionId);
        }
        if (actionId != null) {
            builder.actionId(actionId);
        }
        if (sourceCardId != null) {
            builder.sourceCardId(sourceCardId);
        }
        if (cardId != null) {
            builder.cardId(cardId);
        }

        Set<String> copiedArgs = new LinkedHashSet<>();
        for (GameActionArgument arg : readyTermsAction.definition().arguments()) {
            String argName = arg.name();
            readyTermsAction.optionalString(argName).ifPresent(val -> {
                copiedArgs.add(argName);
                builder.argument(argName, val);
            });
        }
        for (String extraArg : STANDARD_TERM_ARGUMENTS) {
            if (!copiedArgs.contains(extraArg)) {
                readyTermsAction.optionalString(extraArg).ifPresent(val -> {
                    copiedArgs.add(extraArg);
                    builder.argument(extraArg, val);
                });
            }
        }

        ReferendumView referendum = builder.build();
        game.view().set(Attributes.CURRENT_REFERENDUM, referendum.id());
        referendum.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        referendum.set(Attributes.IMPULSE_PLAYER, callingPlayerId);
        referendum.set(Attributes.CONSECUTIVE_PASSES, 0);
        refDef.onStart(game, referendum);
        PlayerView callerPlayer = findPlayerView(game, callingPlayerId).orElse(null);
        boolean callerIsControlledVampire = callerPlayer != null
                && callingMinionId != null
                && game.hasView(callingMinionId)
                && CardRequirements.isVampire().test(game, game.getView(callingMinionId))
                && callingPlayerId.equals(game.getView(callingMinionId).optionalId(Attributes.CONTROLLER).orElse(null));
        boolean diaAutoPass = callerIsControlledVampire
                && callerPlayer.optionalInteger(Attributes.DIA_DE_LOS_MUERTOS_ROUND, -1)
                == game.view().optionalInteger(Attributes.ROUND, 0)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, game.getView(callingMinionId));
        int autoPassThisTurn = callerPlayer != null
                ? callerPlayer.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN, 0)
                : 0;
        int autoPassNext = callerPlayer != null
                ? callerPlayer.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM, 0)
                : 0;
        boolean malkavianAutoPass = callerIsControlledVampire && autoPassNext > 0;
        boolean turnAutoPass = callerIsControlledVampire && autoPassThisTurn > 0;
        boolean charmingLobbyAutoPass = callingMinionId != null
                && game.hasView(callingMinionId)
                && !referendum.isBloodHunt()
                && CardRequirements.isVampire().test(game, game.getView(callingMinionId))
                && game.view().optionalBoolean(Attributes.CHARMING_LOBBY_AUTO_PASS_NEXT, false);
        if (diaAutoPass || turnAutoPass || malkavianAutoPass || charmingLobbyAutoPass) {
            if (diaAutoPass) {
                callerPlayer.set(Attributes.DIA_DE_LOS_MUERTOS_ROUND, (String) null);
            } else if (charmingLobbyAutoPass) {
                game.view().set(Attributes.CHARMING_LOBBY_AUTO_PASS_NEXT, (String) null);
            } else if (turnAutoPass) {
                callerPlayer.set(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN,
                        autoPassThisTurn > 1 ? String.valueOf(autoPassThisTurn - 1) : null);
            } else {
                callerPlayer.set(Attributes.AUTO_PASS_NEXT_REFERENDUM,
                        autoPassNext > 1 ? String.valueOf(autoPassNext - 1) : null);
            }
            referendum.set(Attributes.AUTO_PASSED, true);
            referendum.set(Attributes.REFERENDUM_OUTCOME, ReferendumOutcome.PASSED);
            referendum.set(Attributes.PASSED_BY, 0);
            referendum.set(Attributes.REFERENDUM_STATE, ReferendumState.RESOLVING);
            referendum.set(Attributes.IMPULSE_PLAYER, (UUID) null);
            referendum.set(Attributes.CONSECUTIVE_PASSES, 0);
            referendum.syncGameWindow();
            game.queue().push(Events.resolveReferendum(referendum.id()));
            return context.leave(referendum);
        }
        referendum.syncGameWindow();
        return context.leave(referendum);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns the mandatory {@link ReferendumDefinition} backing this referendum, resolving lazily
     * if needed without mutating serialized entity attributes.
     *
     * @return the resolved referendum definition
     * @throws EngineNoSuchElementException if {@link Attributes#REFERENDUM_DEFINITION_ID} is
     *                                      absent, blank, or not found in the repository
     */
    public ReferendumDefinition definition() {
        if (this.definition == null) {
            this.definition = resolveDefinition();
        }
        return this.definition;
    }

    /**
     * Returns the mandatory {@link ReferendumDefinition} identifier backing this referendum.
     *
     * @return the referendum definition ID
     * @throws EngineNoSuchElementException if absent
     */
    public String referendumDefinitionId() {
        return mandatoryString(Attributes.REFERENDUM_DEFINITION_ID);
    }

    /**
     * Returns the mandatory UUID of the Methuselah who called this referendum.
     *
     * @return the calling player UUID
     * @throws EngineNoSuchElementException if {@link Attributes#CALLING_PLAYER} is absent
     */
    public UUID callingPlayerId() {
        return mandatoryId(Attributes.CALLING_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} of the Methuselah who called this referendum.
     *
     * @return the calling player view
     * @throws EngineNoSuchElementException if {@link Attributes#CALLING_PLAYER} is absent or no matching player exists
     */
    public PlayerView callingPlayer() {
        return game().view().player(callingPlayerId());
    }

    /**
     * Returns the optional UUID of the minion that called this referendum.
     *
     * @return optional calling minion UUID
     */
    public Optional<UUID> callingMinionId() {
        return optionalId(Attributes.CALLING_MINION);
    }

    /**
     * Resolves and returns the calling minion view, if any.
     *
     * @return optional calling minion view
     */
    public Optional<View> callingMinion() {
        return callingMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the optional UUID of the parent ongoing {@link ActionView} associated with this referendum.
     *
     * @return optional parent action UUID
     */
    public Optional<UUID> actionId() {
        return optionalId(Attributes.ACTION);
    }

    /**
     * Resolves and returns the parent {@link ActionView}, if any.
     *
     * @return optional parent action view
     */
    public Optional<ActionView> action() {
        return actionId().flatMap(id -> findActionView(game(), id));
    }

    /**
     * Returns the optional UUID of the physical source card backing this referendum.
     *
     * @return optional source card UUID
     */
    public Optional<UUID> sourceCardId() {
        return optionalId(Attributes.SOURCE_CARD);
    }

    /**
     * Resolves and returns the physical source card view, if any.
     *
     * @return optional source card view
     */
    public Optional<View> sourceCard() {
        return sourceCardId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the optional static card identifier associated with this referendum.
     *
     * @return optional static card ID
     */
    public Optional<String> optionalCardId() {
        return optionalString(Attributes.CARD_ID);
    }

    /**
     * Returns the current {@link ReferendumState} of this referendum.
     *
     * @return current referendum state, defaulting to {@link ReferendumState#PRE_POLLING}
     */
    public ReferendumState state() {
        return optionalEnum(Attributes.REFERENDUM_STATE, ReferendumState.class, ReferendumState.PRE_POLLING);
    }

    /**
     * Returns the resolved {@link ReferendumOutcome}, if determined.
     *
     * @return optional referendum outcome
     */
    public Optional<ReferendumOutcome> outcome() {
        return optionalEnum(Attributes.REFERENDUM_OUTCOME, ReferendumOutcome.class);
    }

    /**
     * Returns the optional UUID of the Methuselah currently holding referendum impulse.
     *
     * @return optional impulse player UUID
     */
    public Optional<UUID> impulsePlayerId() {
        return optionalId(Attributes.IMPULSE_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} currently holding referendum impulse, if any.
     *
     * @return optional impulse player view
     */
    public Optional<PlayerView> impulsePlayer() {
        return impulsePlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the consecutive impulse pass count in the current referendum step.
     *
     * @return consecutive pass count
     */
    public int consecutivePasses() {
        return optionalInteger(Attributes.CONSECUTIVE_PASSES, 0);
    }

    /**
     * Returns total standard votes cast in favor (excluding the Priscus block).
     *
     * @return cast votes in favor
     */
    public int castVotesFor() {
        return optionalInteger(Attributes.VOTES_FOR, 0);
    }

    /**
     * Returns total standard votes cast against (excluding the Priscus block).
     *
     * @return cast votes against
     */
    public int castVotesAgainst() {
        return optionalInteger(Attributes.VOTES_AGAINST, 0);
    }

    /**
     * Returns total Priscus sub-referendum ballots cast in favor.
     *
     * @return ballots in favor
     */
    public int ballotsFor() {
        return optionalInteger(Attributes.BALLOTS_FOR, 0);
    }

    /**
     * Returns total Priscus sub-referendum ballots cast against.
     *
     * @return ballots against
     */
    public int ballotsAgainst() {
        return optionalInteger(Attributes.BALLOTS_AGAINST, 0);
    }

    /**
     * Returns the margin by which a passed referendum exceeded opposing votes ({@code 0} when failed/cancelled/unresolved).
     *
     * @return passed vote margin
     */
    public int passedBy() {
        return optionalInteger(Attributes.PASSED_BY, 0);
    }

    /**
     * Returns {@code true} if The Edge has already been burned to cast a vote during this referendum.
     *
     * @return {@code true} if The Edge was burned in this referendum
     */
    public boolean isEdgeBurned() {
        return optionalBoolean(Attributes.EDGE_BURNED, false);
    }

    /**
     * Returns the ordered list of term argument names captured on this referendum.
     *
     * @return unmodifiable list of term argument names
     */
    public List<String> argumentNames() {
        return parseCsv(optionalString(Attributes.ARGUMENTS).orElse(null));
    }

    /**
     * Returns the optional serialized value of the named referendum term argument.
     *
     * @param name the term attribute name, must not be null
     * @return optional serialized term value
     * @throws EngineInvalidArgumentException if {@code name} is null
     */
    public Optional<String> argument(String name) {
        TraceContext.of(this, "argument")
                .argument("name", name)
                .requireNonNull(name, "Argument name is null");
        return optionalString(name);
    }

    /**
     * Returns the optional target Methuselah UUID stored in {@link Attributes#TARGET_PLAYER},
     * ignoring blank or {@code "NONE"} sentinel values.
     *
     * @return optional target player UUID
     */
    public Optional<UUID> targetPlayerId() {
        Optional<String> rawOpt = optionalString(Attributes.TARGET_PLAYER);
        if (rawOpt.isEmpty()) {
            return Optional.empty();
        }
        String trimmed = rawOpt.get().trim();
        if (trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed)) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(trimmed));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Resolves and returns the target {@link PlayerView}, if any.
     *
     * @return optional target player view
     */
    public Optional<PlayerView> targetPlayer() {
        return targetPlayerId().flatMap(id -> findPlayerView(game(), id));
    }

    /**
     * Returns the optional target minion UUID stored in {@link Attributes#TARGET_MINION}.
     *
     * @return optional target minion UUID
     */
    public Optional<UUID> targetMinionId() {
        return optionalId(Attributes.TARGET_MINION);
    }

    /**
     * Resolves and returns the target minion view, if any.
     *
     * @return optional target minion view
     */
    public Optional<View> targetMinion() {
        return targetMinionId().flatMap(id -> findView(game(), id));
    }

    /**
     * Returns the optional serialized allocation string stored in {@link Attributes#ALLOCATIONS}.
     *
     * @return optional serialized allocations string
     */
    public Optional<String> allocationsRaw() {
        return optionalString(Attributes.ALLOCATIONS);
    }

    /**
     * Returns the list of minion UUIDs forced to abstain during this referendum.
     *
     * @return unmodifiable list of abstaining minion UUIDs
     */
    public List<UUID> abstainingMinionIds() {
        List<UUID> combined = new ArrayList<>(parseUuidCsv(optionalString(Attributes.ABSTAINING_MINIONS).orElse(null)));
        for (UUID id : parseUuidCsv(optionalString(Attributes.ABSTAINING_VAMPIRES).orElse(null))) {
            if (!combined.contains(id)) {
                combined.add(id);
            }
        }
        return Collections.unmodifiableList(combined);
    }

    /**
     * Tests whether {@code minionId} has been forced to abstain during this referendum.
     *
     * @param minionId the minion UUID to check
     * @return {@code true} if {@code minionId} is abstaining
     */
    public boolean isMinionAbstaining(UUID minionId) {
        return minionId != null && abstainingMinionIds().contains(minionId);
    }

    /**
     * Computes the total voting power currently controlled by {@code minion} in this referendum,
     * combining title votes (with {@link Title#PRINCE} granting 2 votes), minion-level
     * {@link Attributes#VOTES} effects, and attached action-effect vote bonuses, floored at {@code 0}.
     * Returns {@code 0} if {@code minion} is not in {@link Region#READY}, is contested, or is abstaining.
     *
     * @param minion the candidate minion view
     * @return total votes granted by {@code minion}
     */
    public int totalVotesForMinion(View minion) {
        if (minion == null || game() == null || !CardRequirements.isMinion().test(game(), minion)) {
            return 0;
        }
        if (minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY || minion.isAnyContested()) {
            return 0;
        }
        if (isMinionAbstaining(minion.id())) {
            return 0;
        }
        if (optionalBoolean(Attributes.EMISSARY_CANCELLED, false)
                && Optional.of(minion.id()).equals(optionalId(Attributes.EMISSARY_ANARCH))) {
            return 0;
        }
        if (!isMinionEligibleToVote(minion)) {
            return 0;
        }
        int titleVotes = 0;
        if (CardRequirements.isVampire().test(game(), minion)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !CardRequirements.hasTwoNoConfidence(minion)) {
            Title title = minion.enumValue(Attributes.TITLE, Title.class, null).value();
            if (title != null) {
                titleVotes = title.votes();
                if (definition().id().startsWith("fee_stake_burn:")
                        && title != Title.BARON
                        && title != Title.VOTES_1
                        && title != Title.VOTES_2
                        && titleVotes > 0) {
                    titleVotes = Math.max(0, titleVotes - 1);
                }
                // Rastacourere (101546) [LSJ 20041202] [ANK 20180307-1]: title is worth 1 less vote
                // during referendums (does not affect Prisci sub-referendum or Priscii votes).
                if (title != Title.PRISCUS && titleVotes > 0) {
                    int rastaPenalty = (int) minion.attachedViews().stream()
                            .filter(att -> att.isInPlay()
                                    && !att.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                                    && "101546".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                            .count();
                    titleVotes = Math.max(0, titleVotes - rastaPenalty);
                }
            }
        }
        int minionVotes = minion.integerValue(Attributes.VOTES, 0).value();
        int bonusVotes = actionEffectVoteBonus(minion.id());
        int edgeBurnedBonus = optionalBoolean(Attributes.EDGE_BURNED, false)
                && !minion.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), minion)
                ? minion.optionalInteger(Attributes.BONUS_VOTES_AFTER_EDGE_BURNED, 0)
                : 0;
        int nonPathPenalty = nonPathVotePenaltyForMinion(minion);
        String bonusClan = definition().bonusVoteClan();
        int clanJusticarBonus = Clan.fromName(bonusClan)
                .map(c -> CardRequirements.hasClan(c).test(game(), minion) ? 1 : 0)
                .orElse(0);
        int versaillesBonus = 0;
        if (CardRequirements.isTitled().test(game(), minion)
                && CardRequirements.hasSect(net.vekn.vtes.enums.Sect.CAMARILLA).test(game(), minion)) {
            UUID ctrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId != null) {
                String encoded = optionalString(Attributes.VERSAILLES_BONUS_PLAYERS).orElse("");
                if (!encoded.isBlank()) {
                    String ctrlStr = ctrlId.toString();
                    for (String token : encoded.split(",")) {
                        if (ctrlStr.equals(token.trim())) {
                            versaillesBonus++;
                        }
                    }
                }
            }
        }
        int modifierVoteBonus = net.vekn.vtes.effects.ReferendumModifier.minionVoteBonus(game(), this, minion);
        int stealingYearsBonus = (isBloodHunt()
                && optionalBoolean(Attributes.STEALING_YEARS_ANARCH_BONUS_VOTE, false)
                && CardRequirements.isReady().test(game(), minion)
                && CardRequirements.hasSect(Sect.ANARCH).test(game(), minion))
                ? 1
                : 0;
        modifierVoteBonus += stealingYearsBonus;
        int unexpectedCoalitionBonus = CardRequirements.hasClan(Clan.BRUJAH_ANTITRIBU).test(game(), minion)
                ? unexpectedCoalitionSubjects().size()
                : 0;
        int auraBonus = Optional.of(minion.id()).equals(callingMinionId())
                ? minion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isContested()
                        && "100112".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .mapToInt(att -> att.optionalInteger(Attributes.COUNTERS, 0))
                .sum()
                : 0;
        int thoseWhoEndureBonus = action()
                .filter(a -> a.optionalBoolean("thoseWhoEndureJudgeVotes", false)
                        && minion.id().equals(a.actingMinionId()))
                .isPresent() ? 2 : 0;
        int bujoBonus = action()
                .filter(a -> "100265".equals(a.optionalCardId().orElse(null))
                        && minion.id().equals(a.actingMinionId()))
                .isPresent() ? 3 : 0;
        int charmingLobbyBonus = action()
                .filter(a -> "100334".equals(a.optionalCardId().orElse(null))
                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        a.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        && minion.id().equals(a.actingMinionId()))
                .isPresent() ? 2 : 0;
        int camarillaConclavePenalty = camarillaConclavePenaltyForMinion(minion.id());
        return Math.max(0,
                titleVotes + minionVotes + bonusVotes + minionBonusVotes(minion.id())
                        + edgeBurnedBonus + clanJusticarBonus
                        + versaillesBonus + modifierVoteBonus
                        + unexpectedCoalitionBonus + auraBonus + thoseWhoEndureBonus + bujoBonus
                        + charmingLobbyBonus
                        - nonPathPenalty - camarillaConclavePenalty);
    }

    /**
     * Records a {@code Camarilla Conclave} ({@code 102269}) {@code -1 vote} penalty against
     * {@code minionId} on the given {@link ActionView} or {@link ReferendumView} so burning the
     * card's final counter does not erase the penalty.
     *
     * @param scope    target {@link ActionView} or {@link ReferendumView}, may be {@code null}
     * @param minionId penalized vampire UUID, may be {@code null}
     * @param penalty  positive vote penalty to add
     */
    public static void addCamarillaConclavePenalty(View scope, UUID minionId, int penalty) {
        if (scope == null || minionId == null || penalty <= 0) {
            return;
        }
        String existing = scope.optionalString(Attributes.CAMARILLA_CONCLAVE_PENALTIES).orElse("");
        String entry = minionId + ":" + penalty;
        scope.set(Attributes.CAMARILLA_CONCLAVE_PENALTIES, existing.isBlank() ? entry : existing + "," + entry);
    }

    private int camarillaConclavePenaltyForMinion(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        int total = sumUuidPenaltyCsv(optionalString(Attributes.CAMARILLA_CONCLAVE_PENALTIES).orElse(""), minionId);
        total += action()
                .map(a -> sumUuidPenaltyCsv(a.optionalString(Attributes.CAMARILLA_CONCLAVE_PENALTIES).orElse(""), minionId))
                .orElse(0);
        return total;
    }

    private static int sumUuidPenaltyCsv(String raw, UUID minionId) {
        if (raw == null || raw.isBlank() || minionId == null) {
            return 0;
        }
        String prefix = minionId + ":";
        int sum = 0;
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    sum += Integer.parseInt(trimmed.substring(prefix.length()).trim());
                } catch (NumberFormatException ignored) {
                    // Ignore malformed entries
                }
            }
        }
        return sum;
    }

    /**
     * Records a vote penalty applied to all vampires who do not follow {@code pathName}
     * during this referendum (e.g. {@code Absolute Tyranny [POT][PRE]}).
     *
     * @param pathName the required Path name, must not be null or blank
     * @param penalty  the positive vote penalty to subtract
     */
    public void addNonPathVotePenalty(String pathName, int penalty) {
        if (pathName == null || pathName.isBlank() || penalty <= 0) {
            return;
        }
        String entry = pathName.trim() + ":" + penalty;
        String existing = optionalString(Attributes.NON_PATH_VOTE_PENALTIES).orElse("");
        set(Attributes.NON_PATH_VOTE_PENALTIES, existing.isBlank() ? entry : existing + "," + entry);
    }

    /**
     * Returns the total vote penalty from {@link Attributes#NON_PATH_VOTE_PENALTIES}
     * applicable to {@code minion} (0 for non-vampires or followers of the required Path).
     *
     * @param minion the candidate minion view
     * @return total non-negative vote penalty
     */
    public int nonPathVotePenaltyForMinion(View minion) {
        if (minion == null || game() == null || !CardRequirements.isVampire().test(game(), minion)) {
            return 0;
        }
        String raw = optionalString(Attributes.NON_PATH_VOTE_PENALTIES).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        int totalPenalty = 0;
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", 2);
            if (parts.length == 2) {
                String pathName = parts[0].trim();
                try {
                    int penalty = Integer.parseInt(parts[1].trim());
                    if (penalty > 0 && !CardRequirements.hasPath(pathName).test(game(), minion)) {
                        totalPenalty += penalty;
                    }
                } catch (NumberFormatException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return totalPenalty;
    }

    /**
     * Returns the number of votes already cast by {@code minionId} in this referendum.
     *
     * @param minionId the minion UUID
     * @return votes cast by {@code minionId}
     */
    public int votesCastByMinion(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        return parseCastVotes().stream()
                .filter(entry -> entry.kind() == VoteKind.MINION && minionId.equals(entry.sourceId()))
                .mapToInt(VoteEntry::amount)
                .sum();
    }

    /**
     * Returns the remaining uncast votes currently available from {@code minion}.
     *
     * @param minion the minion view
     * @return remaining available votes for {@code minion}
     */
    public int availableVotesForMinion(View minion) {
        if (minion == null) {
            return 0;
        }
        return Math.max(0, totalVotesForMinion(minion) - votesCastByMinion(minion.id()));
    }

    /**
     * Computes the remaining available votes for {@code minion} when casting on {@code side},
     * including any {@link Attributes#VOTES_AGAINST}-only bonuses when {@code side} is
     * {@link VoteSide#AGAINST}.
     *
     * @param minion the voting minion view
     * @param side   the vote side being cast
     * @return remaining available votes for {@code minion} on {@code side}
     */
    public int availableVotesForMinion(View minion, VoteSide side) {
        if (isForbiddenFromVotingAgainst(minion, side) || isForbiddenFromVotingFor(minion, side)) {
            return 0;
        }
        if (requiresBloodToVoteAgainst(minion, side) && minion.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return 0;
        }
        if (minion == null || side == null) {
            return availableVotesForMinion(minion);
        }
        int sideBonus = game() != null
                ? net.vekn.vtes.effects.ReferendumModifier.minionVoteBonusForSide(game(), this, minion, side)
                : 0;
        int againstOnlyBonus = side == VoteSide.AGAINST ? actionEffectAgainstOnlyVoteBonus(minion.id()) : 0;
        return Math.max(0, totalVotesForMinion(minion) + sideBonus + againstOnlyBonus - votesCastByMinion(minion.id()));
    }

    /**
     * Returns {@code true} if {@code minionId} cast at least one vote or Priscus ballot
     * {@link VoteSide#AGAINST} this referendum (e.g., {@code Terrifisto} {@code 201358}).
     *
     * @param minionId the candidate minion UUID
     * @return {@code true} if the minion cast votes or ballots against this referendum
     */
    public boolean hasMinionVotedOrCastBallotAgainst(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        boolean votedAgainst = parseCastVotes().stream()
                .anyMatch(e -> e.kind() == VoteKind.MINION
                        && minionId.equals(e.sourceId())
                        && e.side() == VoteSide.AGAINST
                        && e.amount() > 0);
        if (votedAgainst) {
            return true;
        }
        return parseCastBallots().stream()
                .anyMatch(b -> minionId.equals(b.minionId()) && b.side() == VoteSide.AGAINST);
    }

    private boolean isForbiddenFromVotingAgainst(View minion, VoteSide side) {
        if (minion == null || side != VoteSide.AGAINST || game() == null || minion.isAnyContested()) {
            return false;
        }
        if (isBloodHunt()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), minion)
                && minion.booleanValue(Attributes.CANNOT_VOTE_AGAINST_BLOOD_HUNT, false).value()) {
            return true;
        }
        return net.vekn.vtes.effects.ReferendumModifier.isMinionForbiddenFromVotingAgainst(game(), this, minion);
    }

    private boolean isForbiddenFromVotingFor(View minion, VoteSide side) {
        if (minion == null || side != VoteSide.FOR || game() == null || minion.isAnyContested()) {
            return false;
        }
        String allowedCsv = optionalString(Attributes.BLOOD_HUNT_FOR_VOTES_ALLOWED_CLANS).orElse(null);
        if (isBloodHunt() && allowedCsv != null && !allowedCsv.isBlank()
                && CardRequirements.isVampire().test(game(), minion)) {
            for (String clan : allowedCsv.split(",")) {
                String trimmed = clan.trim();
                if (!trimmed.isEmpty() && Clan.fromName(trimmed)
                        .map(c -> CardRequirements.hasClan(c).test(game(), minion))
                        .orElse(false)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private boolean requiresBloodToVoteAgainst(View minion, VoteSide side) {
        if (minion == null || side != VoteSide.AGAINST || game() == null) {
            return false;
        }
        if (minion.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()) {
            return false;
        }
        // Reality [chi] (101560): attached vampire cannot cast votes or ballots.
        if (minion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                && "101560".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return false;
        }
        if (optionalBoolean(Attributes.CORRUPTED_CANNOT_VOTE, false)
                && net.vekn.vtes.effects.standard.StandardGameActions.totalCorruptionCounters(minion) > 0) {
            return false;
        }
        if (!CardRequirements.isVampire().test(game(), minion)) {
            return false;
        }
        return net.vekn.vtes.effects.ReferendumModifier.requiresBloodToVoteAgainst(game(), this, minion);
    }

    /**
     * Computes the total player-level votes controlled directly by {@code player}
     * (from {@link Attributes#VOTES} / attached effects on {@link PlayerView}), floored at {@code 0}.
     *
     * @param player the player view
     * @return total player-level votes
     */
    public int totalVotesForPlayer(PlayerView player) {
        Objects.requireNonNull(player, "player is null");
        if (player.isOusted()) {
            return 0;
        }
        return Math.max(0, player.integerValue(Attributes.VOTES, 0).value()
                + playerBonusVotes(player.id()));
    }

    /**
     * Grants additional Methuselah-level votes to {@code playerId} for this referendum
     * (e.g. {@code Oxford University, England}).
     *
     * @param playerId player UUID receiving bonus votes, must not be null
     * @param amount   number of bonus votes to add (positive)
     */
    public void addPlayerBonusVotes(UUID playerId, int amount) {
        Objects.requireNonNull(playerId, "playerId is null");
        if (amount <= 0) {
            return;
        }
        Map<UUID, Integer> bonuses = parsePlayerBonusVotes();
        bonuses.merge(playerId, amount, Integer::sum);
        String serialized = bonuses.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.PLAYER_BONUS_VOTES, serialized.isEmpty() ? null : serialized);
    }

    /**
     * Grants additional minion-level votes to {@code minionId} for this referendum
     * (e.g. {@code Power Structure}).
     *
     * @param minionId minion UUID receiving bonus votes
     * @param amount   number of bonus votes to add (positive)
     */
    public void addMinionBonusVotes(UUID minionId, int amount) {
        if (minionId == null || amount <= 0) {
            return;
        }
        Map<UUID, Integer> bonuses = parseVoteBonuses(Attributes.MINION_BONUS_VOTES);
        bonuses.merge(minionId, amount, Integer::sum);
        String serialized = bonuses.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.MINION_BONUS_VOTES, serialized.isEmpty() ? null : serialized);
    }

    private int minionBonusVotes(UUID minionId) {
        return minionId != null ? parseVoteBonuses(Attributes.MINION_BONUS_VOTES).getOrDefault(minionId, 0) : 0;
    }

    private int playerBonusVotes(UUID playerId) {
        return playerId != null ? parseVoteBonuses(Attributes.PLAYER_BONUS_VOTES).getOrDefault(playerId, 0) : 0;
    }

    private Map<UUID, Integer> parsePlayerBonusVotes() {
        return parseVoteBonuses(Attributes.PLAYER_BONUS_VOTES);
    }

    private Map<UUID, Integer> parseVoteBonuses(String attribute) {
        Map<UUID, Integer> result = new java.util.LinkedHashMap<>();
        String raw = optionalString(attribute).orElse("");
        if (raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            int sep = trimmed.indexOf(':');
            if (sep <= 0 || sep >= trimmed.length() - 1) {
                continue;
            }
            try {
                UUID pid = UUID.fromString(trimmed.substring(0, sep));
                int val = Integer.parseInt(trimmed.substring(sep + 1));
                result.put(pid, val);
            } catch (RuntimeException ignored) {
                // Skip malformed entry
            }
        }
        return result;
    }

    /**
     * Returns the number of player-level votes already cast directly by {@code playerId}
     * (excluding minion votes and Edge burns).
     *
     * @param playerId the player UUID
     * @return player-level votes cast by {@code playerId}
     */
    public int votesCastByPlayer(UUID playerId) {
        if (playerId == null) {
            return 0;
        }
        return parseCastVotes().stream()
                .filter(entry -> entry.kind() == VoteKind.PLAYER && playerId.equals(entry.sourceId()))
                .mapToInt(VoteEntry::amount)
                .sum();
    }

    /**
     * Returns the distinct UUIDs of players who have cast at least one vote on {@code side}.
     *
     * @param side the vote side to inspect, may be {@code null}
     * @return set of player UUIDs that cast at least one vote on {@code side}
     */
    public Set<UUID> playersCastingVotes(VoteSide side) {
        if (side == null) {
            return Set.of();
        }
        Set<UUID> result = new LinkedHashSet<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.side() == side && entry.amount() > 0) {
                result.add(entry.playerId());
            }
        }
        for (BallotEntry ballot : parseCastBallots()) {
            if (ballot.side() == side) {
                result.add(ballot.playerId());
            }
        }
        return Collections.unmodifiableSet(result);
    }

    /**
     * Returns the remaining uncast player-level votes currently available to {@code player}.
     *
     * @param player the player view
     * @return remaining available player-level votes
     */
    public int availableVotesForPlayer(PlayerView player) {
        Objects.requireNonNull(player, "player is null");
        return Math.max(0, totalVotesForPlayer(player) - votesCastByPlayer(player.id()));
    }

    /**
     * Tests whether {@code playerId} can currently burn The Edge to cast 1 vote in this referendum.
     *
     * @param playerId the Methuselah UUID to check
     * @return {@code true} if in {@link ReferendumState#POLLING}, The Edge has not been burned
     * this referendum, and {@code playerId} holds The Edge
     */
    public boolean canBurnEdgeForVote(UUID playerId) {
        return playerId != null
                && state() == ReferendumState.POLLING
                && !isEdgeBurned()
                && Optional.of(playerId).equals(game().view().optionalId(Attributes.EDGE_HOLDER));
    }

    /**
     * Computes total Priscus sub-referendum ballots granted by {@code minion}
     * ({@code 1} for a ready, uncontested, non-abstaining vampire with {@link Title#PRISCUS};
     * {@code 0} otherwise).
     *
     * @param minion the candidate minion view
     * @return total ballots granted by {@code minion}
     */
    public int totalBallotsForMinion(View minion) {
        if (minion == null || game() == null || !CardRequirements.isVampire().test(game(), minion)) {
            return 0;
        }
        if (minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY || minion.isAnyContested()) {
            return 0;
        }
        if (isMinionAbstaining(minion.id())) {
            return 0;
        }
        if (optionalBoolean(Attributes.EMISSARY_CANCELLED, false)
                && Optional.of(minion.id()).equals(optionalId(Attributes.EMISSARY_ANARCH))) {
            return 0;
        }
        if (!isMinionEligibleToVote(minion)) {
            return 0;
        }
        Title title = minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                ? null
                : minion.enumValue(Attributes.TITLE, Title.class, null).value();
        int baseBallots = title != null ? Math.max(0, title.ballots()) : 0;
        int priscusPenalty = baseBallots > 0 ? optionalInteger(Attributes.PRISCUS_BALLOT_PENALTY, 0) : 0;
        int bonusBallots = net.vekn.vtes.effects.ReferendumModifier.minionBallotBonus(game(), this, minion);
        return Math.max(0, baseBallots - priscusPenalty + bonusBallots);
    }

    /**
     * Restricts this referendum so that only vampires belonging to one of {@code allowedSects}
     * may cast votes or Priscus ballots. If an allowed-sect restriction is already active,
     * the effective allowed set becomes the intersection of both sets.
     *
     * @param allowedSects the sects permitted to cast votes or ballots, must not be null
     */
    public void restrictVoterSects(Sect... allowedSects) {
        Objects.requireNonNull(allowedSects, "Allowed sects is null");
        Set<Sect> next = new LinkedHashSet<>();
        for (Sect s : allowedSects) {
            if (s != null) {
                next.add(s);
            }
        }
        String existingRaw = optionalString(Attributes.ALLOWED_VOTER_SECTS).orElse("");
        if (!existingRaw.isBlank()) {
            Set<Sect> existing = parseSects(existingRaw);
            next.retainAll(existing);
            set(Attributes.ALLOWED_VOTER_SECTS, next.isEmpty() ? "NONE" : joinSects(next));
        } else {
            set(Attributes.ALLOWED_VOTER_SECTS, next.isEmpty() ? "NONE" : joinSects(next));
        }
    }

    /**
     * Prohibits vampires belonging to {@code sect} from casting votes or Priscus ballots
     * during this referendum.
     *
     * @param sect the sect to prohibit, must not be null
     */
    public void prohibitVoterSect(Sect sect) {
        Objects.requireNonNull(sect, "Sect is null");
        Set<Sect> prohibited = parseSects(optionalString(Attributes.PROHIBITED_VOTER_SECTS).orElse(""));
        prohibited.add(sect);
        set(Attributes.PROHIBITED_VOTER_SECTS, joinSects(prohibited));
    }

    /**
     * Returns {@code true} if {@code minion} is not excluded by dynamic sect-based voter
     * restrictions ({@link Attributes#ALLOWED_VOTER_SECTS} /
     * {@link Attributes#PROHIBITED_VOTER_SECTS}) on this referendum.
     *
     * @param minion the candidate minion view
     * @return {@code true} if {@code minion} is eligible to cast votes or ballots
     */
    public boolean isMinionEligibleToVote(View minion) {
        if (minion == null || game() == null) {
            return false;
        }
        if (minion.booleanValue(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, false).value()) {
            return false;
        }
        // Reality [chi] (101560): attached vampire cannot cast votes or ballots.
        if (minion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), att)
                && "101560".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return false;
        }
        if (optionalBoolean(Attributes.CORRUPTED_CANNOT_VOTE, false)
                && net.vekn.vtes.effects.standard.StandardGameActions.totalCorruptionCounters(minion) > 0) {
            return false;
        }
        if (!CardRequirements.isVampire().test(game(), minion)) {
            return true;
        }
        if (net.vekn.vtes.effects.ReferendumModifier.isMinionForbiddenFromVoting(game(), this, minion)) {
            return false;
        }
        boolean bruceBlocksCamarilla = optionalBoolean(Attributes.BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES, false)
                || action()
                .map(a -> a.optionalBoolean(Attributes.BRUCE_DE_GUY_BLOCK_CAMARILLA_VOTES, false))
                .orElse(false);
        if (bruceBlocksCamarilla && CardRequirements.hasSect(Sect.CAMARILLA).test(game(), minion)) {
            return false;
        }
        String allowedRaw = optionalString(Attributes.ALLOWED_VOTER_SECTS).orElse("");
        if (!allowedRaw.isBlank()) {
            if ("NONE".equalsIgnoreCase(allowedRaw.trim())) {
                return false;
            }
            Set<Sect> allowed = parseSects(allowedRaw);
            boolean matchesAllowed = allowed.stream()
                    .anyMatch(s -> CardRequirements.hasSect(s).test(game(), minion));
            if (!matchesAllowed
                    && allowed.contains(Sect.CAMARILLA)
                    && optionalId(Attributes.CAMARILLA_ALIAS_VOTER)
                    .filter(minion.id()::equals)
                    .isPresent()) {
                matchesAllowed = true;
            }
            if (!matchesAllowed) {
                return false;
            }
        }
        String prohibitedRaw = optionalString(Attributes.PROHIBITED_VOTER_SECTS).orElse("");
        if (!prohibitedRaw.isBlank()) {
            Set<Sect> prohibited = parseSects(prohibitedRaw);
            boolean matchesProhibited = prohibited.stream()
                    .anyMatch(s -> CardRequirements.hasSect(s).test(game(), minion));
            if (matchesProhibited) {
                return false;
            }
        }
        return true;
    }

    private static Set<Sect> parseSects(String raw) {
        Set<Sect> result = new LinkedHashSet<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty() && !"NONE".equalsIgnoreCase(trimmed)) {
                try {
                    result.add(Sect.valueOf(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // ignore unknown sect tokens
                }
            }
        }
        return result;
    }

    private static String joinSects(Set<Sect> sects) {
        return sects.stream().map(Sect::name).reduce((a, b) -> a + "," + b).orElse("");
    }

    /**
     * Returns the number of ballots already cast by {@code minionId} in the Priscus sub-referendum.
     *
     * @param minionId the minion UUID
     * @return ballots cast by {@code minionId}
     */
    public int ballotsCastByMinion(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        return (int) parseCastBallots().stream()
                .filter(entry -> minionId.equals(entry.minionId()))
                .count();
    }

    /**
     * Returns the remaining uncast Priscus sub-referendum ballots available from {@code minion}.
     *
     * @param minion the minion view
     * @return remaining available ballots for {@code minion}
     */
    public int availableBallotsForMinion(View minion) {
        if (minion == null) {
            return 0;
        }
        return Math.max(0, totalBallotsForMinion(minion) - ballotsCastByMinion(minion.id()));
    }

    /**
     * Returns the 3 votes awarded to {@link VoteSide#FOR} if the Priscus sub-referendum currently
     * favors passing ({@code ballotsFor() > ballotsAgainst()}), or {@code 0} otherwise.
     *
     * @return {@code 3} if Prisci favor {@link VoteSide#FOR}; {@code 0} otherwise
     */
    public int priscusVotesFor() {
        return ballotsFor() > ballotsAgainst() ? 3 : 0;
    }

    /**
     * Returns the 3 votes awarded to {@link VoteSide#AGAINST} if the Priscus sub-referendum currently
     * opposes passing ({@code ballotsAgainst() > ballotsFor()}), or {@code 0} otherwise.
     *
     * @return {@code 3} if Prisci favor {@link VoteSide#AGAINST}; {@code 0} otherwise
     */
    public int priscusVotesAgainst() {
        return ballotsAgainst() > ballotsFor() ? 3 : 0;
    }

    /**
     * Returns initial votes in favor attached to this referendum (e.g., by {@code BLOOD_HUNT_START} triggers).
     *
     * @return non-negative initial votes in favor
     */
    public int initialVotesFor() {
        return Math.max(0, optionalInteger(Attributes.INITIAL_VOTES_FOR, 0));
    }

    /**
     * Returns initial votes against attached to this referendum (e.g., by {@code BLOOD_HUNT_START} triggers).
     *
     * @return non-negative initial votes against
     */
    public int initialVotesAgainst() {
        return Math.max(0, optionalInteger(Attributes.INITIAL_VOTES_AGAINST, 0));
    }

    /**
     * Adds {@code amount} initial votes in favor to this referendum.
     *
     * @param amount positive vote amount to add
     */
    public void addInitialVotesFor(int amount) {
        if (amount > 0) {
            set(Attributes.INITIAL_VOTES_FOR, initialVotesFor() + amount);
        }
    }

    /**
     * Adds {@code amount} initial votes against to this referendum.
     *
     * @param amount positive vote amount to add
     */
    public void addInitialVotesAgainst(int amount) {
        if (amount > 0) {
            set(Attributes.INITIAL_VOTES_AGAINST, initialVotesAgainst() + amount);
        }
    }

    /**
     * Marks this candidate Blood Hunt referendum as blocked from starting during {@code BLOOD_HUNT_START}.
     */
    public void cancelBloodHuntStart() {
        set(Attributes.BLOOD_HUNT_CANCELED, true);
    }

    /**
     * Returns {@code true} if a {@code BLOOD_HUNT_START} trigger blocked this Blood Hunt from starting.
     *
     * @return {@code true} when canceled before start
     */
    public boolean isBloodHuntCanceled() {
        return optionalBoolean(Attributes.BLOOD_HUNT_CANCELED, false);
    }

    /**
     * Returns total effective votes in favor, combining the {@code +1} inherent vote from a
     * calling political action (when {@link #actionId()} is present), initial votes in favor,
     * standard cast votes, and any winning Priscus 3-vote block.
     *
     * @return effective votes in favor
     */
    public int effectiveVotesFor() {
        boolean isBujo = optionalBoolean(Attributes.BUJO_REFERENDUM_NO_CARD_VOTE, false)
                || action().map(a -> "100265".equals(a.optionalCardId().orElse(null))).orElse(false);
        int politicalActionVote = (actionId().isPresent() && !isBujo) ? 1 : 0;
        return Math.max(0, politicalActionVote + initialVotesFor() + castVotesFor() + priscusVotesFor()
                + doubledActingVotesForSide(VoteSide.FOR)
                + multipliedMinionVotesDeltaForSide(VoteSide.FOR)
                - nonPathPenaltyExcessForSide(VoteSide.FOR)
                - unexpectedCoalitionVoidedBonus(VoteSide.FOR)
                - cancelledEmissaryVotesForSide(VoteSide.FOR));
    }

    /**
     * Returns total votes cast by {@code playerId} on {@code side} in this referendum.
     *
     * @param playerId Methuselah entity UUID
     * @param side     vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     * @return cumulative votes cast by {@code playerId} on {@code side}
     */
    public int votesCastByPlayer(UUID playerId, VoteSide side) {
        if (playerId == null || side == null) {
            return 0;
        }
        return parseCastVotes().stream()
                .filter(e -> playerId.equals(e.playerId()) && e.side() == side)
                .mapToInt(VoteEntry::amount)
                .sum();
    }

    /**
     * Returns total effective votes against, combining standard cast votes and any winning
     * Priscus 3-vote block.
     *
     * @return effective votes against
     */
    public int effectiveVotesAgainst() {
        return Math.max(0, initialVotesAgainst() + castVotesAgainst() + priscusVotesAgainst()
                + doubledActingVotesForSide(VoteSide.AGAINST)
                + multipliedMinionVotesDeltaForSide(VoteSide.AGAINST)
                - nonPathPenaltyExcessForSide(VoteSide.AGAINST)
                - unexpectedCoalitionVoidedBonus(VoteSide.AGAINST)
                - cancelledEmissaryVotesForSide(VoteSide.AGAINST));
    }

    private int cancelledEmissaryVotesForSide(VoteSide side) {
        if (!optionalBoolean(Attributes.EMISSARY_CANCELLED, false)) {
            return 0;
        }
        UUID anarchId = optionalId(Attributes.EMISSARY_ANARCH).orElse(null);
        if (anarchId == null) {
            return 0;
        }
        return parseCastVotes().stream()
                .filter(e -> e.kind() == VoteKind.MINION
                        && anarchId.equals(e.sourceId())
                        && e.side() == side)
                .mapToInt(VoteEntry::amount)
                .sum();
    }

    private int nonPathPenaltyExcessForSide(VoteSide side) {
        if (optionalString(Attributes.NON_PATH_VOTE_PENALTIES).orElse("").isBlank()) {
            return 0;
        }
        Map<UUID, Integer> totalCastByMinion = new LinkedHashMap<>();
        Map<UUID, Integer> sideCastByMinion = new LinkedHashMap<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.kind() == VoteKind.MINION && entry.sourceId() != null) {
                totalCastByMinion.merge(entry.sourceId(), entry.amount(), Integer::sum);
                if (entry.side() == side) {
                    sideCastByMinion.merge(entry.sourceId(), entry.amount(), Integer::sum);
                }
            }
        }
        int reduction = 0;
        for (Map.Entry<UUID, Integer> e : sideCastByMinion.entrySet()) {
            UUID minionId = e.getKey();
            int sideCast = e.getValue();
            if (sideCast <= 0 || !game().hasView(minionId)) {
                continue;
            }
            View minion = game().getView(minionId);
            if (nonPathVotePenaltyForMinion(minion) <= 0) {
                continue;
            }
            int available = totalVotesForMinion(minion);
            int totalCast = totalCastByMinion.getOrDefault(minionId, sideCast);
            int excess = Math.max(0, totalCast - available);
            reduction += Math.min(sideCast, excess);
        }
        return reduction;
    }

    private int multipliedMinionVotesDeltaForSide(VoteSide side) {
        int bonus = 0;
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.kind() == VoteKind.MINION && entry.side() == side
                    && entry.sourceId() != null && game().hasView(entry.sourceId())) {
                View minion = game().getView(entry.sourceId());
                int mult = net.vekn.vtes.effects.ReferendumModifier.voteMultiplier(game(), this, minion);
                if (mult > 1) {
                    bonus += entry.amount() * (mult - 1);
                }
            }
        }
        return bonus;
    }

    private int doubledActingVotesForSide(VoteSide side) {
        if (!optionalBoolean(Attributes.DOUBLE_ACTING_VOTES, false)) {
            return 0;
        }
        UUID actingId = action().map(ActionView::actingMinionId).or(this::callingMinionId).orElse(null);
        if (actingId == null) {
            return 0;
        }
        if (game().hasView(actingId)
                && net.vekn.vtes.effects.ReferendumModifier.forbidsOtherVoteMultipliers(
                game(), this, game().getView(actingId))) {
            return 0;
        }
        return parseCastVotes().stream()
                .filter(e -> e.kind() == VoteKind.MINION && actingId.equals(e.sourceId()) && e.side() == side)
                .mapToInt(VoteEntry::amount)
                .sum();
    }

    /**
     * Records a Brujah antitribu subject playing {@code Unexpected Coalition} ({@code 102070})
     * in this referendum (supports multiple stacking copies from distinct Brujah antitribu).
     *
     * @param subjectId Brujah antitribu minion UUID
     */
    public void addUnexpectedCoalitionSubject(UUID subjectId) {
        if (subjectId == null) {
            return;
        }
        String raw = optionalString(Attributes.UNEXPECTED_COALITION_SUBJECT).orElse("");
        if (raw.isBlank()) {
            set(Attributes.UNEXPECTED_COALITION_SUBJECT, subjectId.toString());
        } else {
            set(Attributes.UNEXPECTED_COALITION_SUBJECT, raw + "," + subjectId);
        }
    }

    private List<UUID> unexpectedCoalitionSubjects() {
        String raw = optionalString(Attributes.UNEXPECTED_COALITION_SUBJECT).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    ids.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed token
                }
            }
        }
        return ids;
    }

    private int unexpectedCoalitionVoidedBonus(VoteSide side) {
        List<UUID> subjects = unexpectedCoalitionSubjects();
        if (subjects.isEmpty() || state() != ReferendumState.RESOLVING) {
            return 0;
        }
        int brokenCopies = 0;
        for (UUID subjectId : subjects) {
            VoteSide subjectSide = primaryVoteSideOfMinion(subjectId);
            boolean coalitionBroken = subjectSide == null;
            if (!coalitionBroken) {
                for (VoteEntry e : parseCastVotes()) {
                    if (e.kind() == VoteKind.MINION && e.sourceId() != null && e.side() != subjectSide
                            && game().hasView(e.sourceId())
                            && CardRequirements.hasClan(Clan.BRUJAH_ANTITRIBU).test(game(), game().getView(e.sourceId()))) {
                        coalitionBroken = true;
                        break;
                    }
                }
            }
            if (!coalitionBroken) {
                for (BallotEntry b : parseCastBallots()) {
                    if (b.minionId() != null && b.side() != subjectSide
                            && game().hasView(b.minionId())
                            && CardRequirements.hasClan(Clan.BRUJAH_ANTITRIBU).test(game(), game().getView(b.minionId()))) {
                        coalitionBroken = true;
                        break;
                    }
                }
            }
            if (coalitionBroken) {
                brokenCopies++;
            }
        }
        if (brokenCopies == 0) {
            return 0;
        }
        Map<UUID, Integer> brujahCastOnSide = new LinkedHashMap<>();
        for (VoteEntry e : parseCastVotes()) {
            if (e.kind() == VoteKind.MINION && e.sourceId() != null && e.side() == side && e.amount() > 0
                    && game().hasView(e.sourceId())
                    && CardRequirements.hasClan(Clan.BRUJAH_ANTITRIBU).test(game(), game().getView(e.sourceId()))) {
                brujahCastOnSide.merge(e.sourceId(), e.amount(), Integer::sum);
            }
        }
        int voided = 0;
        for (Map.Entry<UUID, Integer> entry : brujahCastOnSide.entrySet()) {
            UUID bid = entry.getKey();
            int castOnThisSide = entry.getValue();
            int castTotal = votesCastByMinion(bid);
            View bView = game().getView(bid);
            int maxWithCoalition = bView.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    ? totalVotesForMinion(bView)
                    : castTotal;
            int maxWithoutBroken = Math.max(0, maxWithCoalition - brokenCopies);
            int totalExcess = Math.max(0, castTotal - maxWithoutBroken);
            // Attribute voided excess strictly up to votes actually cast on this side (no double voiding).
            if (totalExcess > 0) {
                int castOnOtherSide = Math.max(0, castTotal - castOnThisSide);
                int voidedOnSide = side == VoteSide.FOR
                        ? Math.min(castOnThisSide, totalExcess)
                        : Math.max(0, Math.min(castOnThisSide, totalExcess - Math.min(castOnOtherSide, totalExcess)));
                voided += voidedOnSide;
            }
        }
        return voided;
    }

    /**
     * Returns the primary {@link VoteSide} on which {@code minionId} cast votes or Priscus ballots,
     * or {@code null} if {@code minionId} abstained.
     *
     * @param minionId minion UUID to inspect
     * @return {@link VoteSide#FOR}, {@link VoteSide#AGAINST}, or {@code null}
     */
    public VoteSide primaryVoteSideOfMinion(UUID minionId) {
        if (minionId == null) {
            return null;
        }
        for (VoteEntry e : parseCastVotes()) {
            if (e.kind() == VoteKind.MINION && minionId.equals(e.sourceId()) && e.amount() > 0) {
                return e.side();
            }
        }
        for (BallotEntry b : parseCastBallots()) {
            if (minionId.equals(b.minionId())) {
                return b.side();
            }
        }
        return null;
    }

    /**
     * Tests whether {@code minionId} has cast at least one vote or Priscus ballot in this referendum.
     *
     * @param minionId the minion UUID to check
     * @return {@code true} if {@code minionId} has cast votes or ballots
     */
    public boolean hasMinionCastVotesOrBallots(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        return parseCastVotes().stream().anyMatch(entry -> entry.kind() == VoteKind.MINION && minionId.equals(entry.sourceId()))
                || parseCastBallots().stream().anyMatch(entry -> minionId.equals(entry.minionId()));
    }

    /**
     * Cancels all votes and ballots already cast by {@code minionId} in this referendum,
     * marks {@code minionId} as abstaining for the remainder of the referendum, and recomputes
     * serialized vote and ballot totals.
     *
     * @param minionId the target minion UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code minionId} is null
     */
    public void cancelMinionVotesAndAbstain(UUID minionId) {
        cancelMinionVotesAndAbstain(minionId, null);
    }

    /**
     * Cancels all votes and ballots already cast by {@code minionId} in this referendum,
     * marks {@code minionId} as abstaining for the remainder of the referendum, records
     * the optional human-readable {@code reason}, and recomputes serialized vote and ballot totals.
     *
     * @param minionId the target minion UUID, must not be null
     * @param reason   optional card or effect name that forced the abstention
     * @throws EngineInvalidArgumentException if {@code minionId} is null
     */
    public void cancelMinionVotesAndAbstain(UUID minionId, String reason) {
        TraceContext.of(this, "cancelMinionVotesAndAbstain")
                .argument("minionId", minionId)
                .requireNonNull(minionId, "MinionId is null");
        List<UUID> abstaining = new ArrayList<>(parseUuidCsv(optionalString(Attributes.ABSTAINING_MINIONS).orElse(null)));
        if (!abstaining.contains(minionId)) {
            abstaining.add(minionId);
            setUuidCsv(Attributes.ABSTAINING_MINIONS, abstaining);
        }
        if (reason != null && !reason.isBlank()) {
            recordForcedVoteReason(minionId, reason);
        }
        List<VoteEntry> remainingVotes = parseCastVotes().stream()
                .filter(entry -> !(entry.kind() == VoteKind.MINION && minionId.equals(entry.sourceId())))
                .toList();
        writeCastVotes(remainingVotes);

        List<BallotEntry> remainingBallots = parseCastBallots().stream()
                .filter(entry -> !minionId.equals(entry.minionId()))
                .toList();
        writeCastBallots(remainingBallots);
    }

    /**
     * Returns active (non-ousted) Methuselah UUIDs who cast at least one vote or ballot
     * {@link VoteSide#FOR} and cast zero votes or ballots {@link VoteSide#AGAINST}
     * (used by cards such as Bribes).
     *
     * @return unmodifiable list of qualifying player UUIDs in clockwise order from the caller
     */
    public List<UUID> playersWhoVotedForOnly() {
        Set<UUID> votedFor = new LinkedHashSet<>();
        Set<UUID> votedAgainst = new LinkedHashSet<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.side() == VoteSide.FOR) {
                votedFor.add(entry.playerId());
            } else {
                votedAgainst.add(entry.playerId());
            }
        }
        for (BallotEntry entry : parseCastBallots()) {
            if (entry.side() == VoteSide.FOR) {
                votedFor.add(entry.playerId());
            } else {
                votedAgainst.add(entry.playerId());
            }
        }
        List<UUID> result = new ArrayList<>();
        for (UUID activeId : impulseOrder()) {
            if (votedFor.contains(activeId) && !votedAgainst.contains(activeId)) {
                result.add(activeId);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns distinct minion UUIDs that cast at least one vote or ballot {@link VoteSide#FOR}
     * this referendum (used by {@code Benefit Performance}).
     *
     * @return unmodifiable list of minion UUIDs in cast order
     */
    public List<UUID> minionsWhoVotedFor() {
        Set<UUID> result = new LinkedHashSet<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.kind() == VoteKind.MINION && entry.side() == VoteSide.FOR && entry.sourceId() != null) {
                result.add(entry.sourceId());
            }
        }
        for (BallotEntry entry : parseCastBallots()) {
            if (entry.side() == VoteSide.FOR && entry.minionId() != null) {
                result.add(entry.minionId());
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns distinct minion UUIDs that cast at least one vote or ballot {@link VoteSide#AGAINST}
     * this referendum (used by {@code Traditionalist}).
     *
     * @return unmodifiable list of minion UUIDs in cast order
     */
    public List<UUID> minionsWhoVotedAgainst() {
        Set<UUID> result = new LinkedHashSet<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.kind() == VoteKind.MINION && entry.side() == VoteSide.AGAINST && entry.sourceId() != null) {
                result.add(entry.sourceId());
            }
        }
        for (BallotEntry entry : parseCastBallots()) {
            if (entry.side() == VoteSide.AGAINST && entry.minionId() != null) {
                result.add(entry.minionId());
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns the ordered distinct UUIDs of Methuselahs who cast (or controlled a minion casting)
     * votes or ballots {@link VoteSide#AGAINST} this referendum.
     *
     * @return unmodifiable list of opposing Methuselah UUIDs
     */
    public List<UUID> playersWhoVotedAgainst() {
        Set<UUID> result = new LinkedHashSet<>();
        for (VoteEntry entry : parseCastVotes()) {
            if (entry.side() == VoteSide.AGAINST) {
                if (entry.playerId() != null) {
                    result.add(entry.playerId());
                }
                if (entry.kind() == VoteKind.MINION && entry.sourceId() != null && game() != null) {
                    game().views().filter(v -> entry.sourceId().equals(v.id())).findFirst()
                            .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                            .ifPresent(result::add);
                }
            }
        }
        for (BallotEntry entry : parseCastBallots()) {
            if (entry.side() == VoteSide.AGAINST) {
                if (entry.playerId() != null) {
                    result.add(entry.playerId());
                }
                if (entry.minionId() != null && game() != null) {
                    game().views().filter(v -> entry.minionId().equals(v.id())).findFirst()
                            .flatMap(v -> v.optionalId(Attributes.CONTROLLER))
                            .ifPresent(result::add);
                }
            }
        }
        return List.copyOf(result);
    }

    /**
     * Read-only view projection of a standard or Edge vote entry cast during this referendum.
     *
     * @param kind     vote source category ({@code MINION}, {@code PLAYER}, or {@code EDGE})
     * @param sourceId voting minion or player entity UUID
     * @param playerId Methuselah player UUID who cast the votes
     * @param side     vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     * @param amount   number of votes cast
     */
    public record CastVote(String kind, UUID sourceId, UUID playerId, VoteSide side, int amount) {
    }

    /**
     * Read-only view projection of a Priscus sub-referendum ballot cast during this referendum.
     *
     * @param minionId Priscus vampire entity UUID
     * @param playerId Methuselah player UUID who cast the ballot
     * @param side     ballot side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     */
    public record CastBallotEntry(UUID minionId, UUID playerId, VoteSide side) {
    }

    /**
     * Returns an unmodifiable chronological list of all standard and Edge votes cast in this
     * referendum.
     *
     * @return unmodifiable list of cast vote entries
     */
    public List<CastVote> castVotes() {
        return parseCastVotes().stream()
                .map(entry -> new CastVote(
                        entry.kind().name(),
                        entry.sourceId(),
                        entry.playerId(),
                        entry.side(),
                        entry.amount()))
                .toList();
    }

    /**
     * Returns an unmodifiable chronological list of all Priscus sub-referendum ballots cast in
     * this referendum.
     *
     * @return unmodifiable list of cast ballot entries
     */
    public List<CastBallotEntry> castBallots() {
        return parseCastBallots().stream()
                .map(entry -> new CastBallotEntry(entry.minionId(), entry.playerId(), entry.side()))
                .toList();
    }

    /**
     * Returns the clockwise list of active (non-ousted) Methuselah UUIDs starting from
     * {@link #callingPlayerId()}.
     *
     * @return unmodifiable list of active Methuselah UUIDs in referendum impulse order
     */
    public List<UUID> impulseOrder() {
        return Collections.unmodifiableList(activePlayersClockwiseFrom(callingPlayerId()));
    }

    /**
     * Casts {@code amount} votes on {@code side} using a controlled minion, player vote pool,
     * or by burning The Edge during {@link ReferendumState#POLLING}. Casting votes resets
     * consecutive passes to {@code 0} while keeping impulse on {@code playerId}.
     *
     * @param playerId the Methuselah casting votes, must not be null
     * @param sourceId the minion or player UUID supplying votes, or {@code null} when {@code burnEdge} is {@code true}
     * @param side     the vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}), must not be null
     * @param amount   number of votes to cast ({@code >= 1}; must be {@code 1} when {@code burnEdge} is {@code true})
     * @param burnEdge {@code true} to burn The Edge for 1 vote instead of spending minion/player votes
     * @throws EngineInvalidArgumentException if window, state, impulse, source ownership, or vote capacity fails
     */
    public void castVotes(UUID playerId, UUID sourceId, VoteSide side, int amount, boolean burnEdge) {
        TraceContext context = TraceContext.of(this, "castVotes")
                .argument("playerId", playerId)
                .argument("sourceId", sourceId)
                .argument("side", side)
                .argument("amount", amount)
                .argument("burnEdge", burnEdge)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(side, "VoteSide is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ReferendumState.POLLING,
                "Cannot cast votes outside POLLING");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold referendum impulse");
        context.require(() -> amount >= 1, "Vote amount must be at least 1");
        if (optionalBoolean(Attributes.MOB_RULE_ACTIVE, false)) {
            set(Attributes.MOB_RULE_ACTIVE, false);
        }

        List<VoteEntry> entries = new ArrayList<>(parseCastVotes());
        if (burnEdge) {
            context.require(() -> amount == 1, "Burning The Edge grants exactly 1 vote");
            context.require(() -> canBurnEdgeForVote(playerId),
                    "Player cannot burn The Edge for a vote");
            game().view().set(Attributes.EDGE_HOLDER, (UUID) null);
            set(Attributes.EDGE_BURNED, true);
            TriggerContext edgeCtx = TriggerContext.edgeBurnedForVote(id(), playerId);
            for (Trigger trigger : game().view().matchingTriggers(edgeCtx)) {
                game().view().trigger(trigger.id())
                        .filter(t -> t.definition().condition().test(game(), t))
                        .ifPresent(t -> t.definition().effect().execute(game(), t, edgeCtx));
            }
            int edgeVotes = 1
                    + optionalInteger(Attributes.EDGE_VOTE_BONUS, 0)
                    + (hasReadyUncontestedVampire(playerId, "201616") ? 1 : 0)
                    + (hasReadyUncontestedVampire(playerId, "201448") ? 1 : 0)
                    + net.vekn.vtes.effects.ReferendumModifier.edgeVoteBonus(game(), this, playerId);
            entries.add(new VoteEntry(VoteKind.EDGE, playerId, playerId, side, edgeVotes));
        } else {
            context.require(() -> sourceId != null, "Vote source ID is required when not burning The Edge");
            if (sourceId.equals(playerId)) {
                PlayerView player = game().getView(playerId, PlayerView.class);
                context.require(() -> availableVotesForPlayer(player) >= amount,
                        "Insufficient available player votes");
                entries.add(new VoteEntry(VoteKind.PLAYER, playerId, playerId, side, amount));
            } else {
                View minion = game().getView(sourceId);
                context.require(() -> CardRequirements.isMinion().test(game(), minion),
                        "Vote source is not a minion");
                UUID effectiveVoter = forcedVoteController(sourceId)
                        .orElseGet(() -> minion.optionalId(Attributes.CONTROLLER).orElse(null));
                context.require(() -> playerId.equals(effectiveVoter),
                        "Player does not control voting minion");
                Optional<VoteSide> forcedSide = forcedVoteSide(sourceId);
                context.require(() -> forcedSide.isEmpty() || forcedSide.get() == side,
                        "Minion is forced to cast votes " + forcedSide.orElse(null));
                VoteSide priorSide = primaryVoteSideOfMinion(sourceId);
                context.require(() -> priorSide == null || priorSide == side,
                        "Minion must cast all votes and ballots on the same side");
                boolean alreadyCast = hasMinionCastVoteOrBallot(sourceId);
                boolean needsBlood = !alreadyCast && requiresBloodToVoteAgainst(minion, side);
                context.require(() -> !needsBlood || minion.optionalInteger(Attributes.BLOOD, 0) >= 1,
                        "Vampire must burn 1 blood to vote against this referendum");
                int available = availableVotesForMinion(minion, side);
                context.require(() -> available > 0 && amount == available,
                        "Minion must cast all available votes (" + available + ") on one side");
                if (needsBlood) {
                    StandardGameActions.payBlood(minion, 1);
                }
                markMinionCastVoteOrBallot(sourceId);
                String disarmMode = optionalString(Attributes.DISARMING_PRESENCE_MODE).orElse(null);
                if (disarmMode != null && CardRequirements.isVampire().test(game(), minion)) {
                    boolean exempt = "OTHERS".equals(disarmMode)
                            && Optional.ofNullable(minion.optionalId(Attributes.CONTROLLER).orElse(null))
                            .equals(optionalId(Attributes.DISARMING_PRESENCE_CONTROLLER));
                    if (!exempt) {
                        minion.set(Attributes.LOCKED, true);
                    }
                }
                entries.add(new VoteEntry(VoteKind.MINION, sourceId, playerId, side, amount));
            }
        }

        writeCastVotes(entries);
        VoteEntry latest = entries.getLast();
        recordVoteActionLog(playerId, latest.kind(), sourceId, side, latest.amount());
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, playerId);
        syncGameWindow();
        context.leave();
    }

    /**
     * Records direct votes from a non-minion source (such as Ventrue Headquarters) during
     * {@link ReferendumState#POLLING}.
     *
     * @param playerId the Methuselah casting votes, must not be null
     * @param sourceId the permanent entity UUID supplying the votes, must not be null
     * @param side     the vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}), must not be null
     * @param amount   number of votes to cast ({@code >= 1})
     */
    public void castDirectVotes(UUID playerId, UUID sourceId, VoteSide side, int amount) {
        TraceContext context = TraceContext.of(this, "castDirectVotes")
                .argument("playerId", playerId)
                .argument("sourceId", sourceId)
                .argument("side", side)
                .argument("amount", amount)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(sourceId, "SourceId is null")
                .requireNonNull(side, "VoteSide is null")
                .enter();
        context.require(() -> state() == ReferendumState.POLLING,
                "Cannot cast votes outside POLLING");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold referendum impulse");
        context.require(() -> amount >= 1, "Vote amount must be at least 1");
        if (optionalBoolean(Attributes.MOB_RULE_ACTIVE, false)) {
            set(Attributes.MOB_RULE_ACTIVE, false);
        }

        List<VoteEntry> entries = new ArrayList<>(parseCastVotes());
        entries.add(new VoteEntry(VoteKind.PLAYER, sourceId, playerId, side, amount));
        writeCastVotes(entries);
        recordVoteActionLog(playerId, VoteKind.PLAYER, sourceId, side, amount);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, playerId);
        syncGameWindow();
        context.leave();
    }

    /**
     * Casts 1 Priscus sub-referendum ballot on {@code side} using {@code minionId} during
     * {@link ReferendumState#POLLING}, resetting consecutive passes to {@code 0} while keeping
     * impulse on {@code playerId}.
     *
     * @param playerId the Methuselah casting the ballot, must not be null
     * @param minionId the Priscus minion UUID, must not be null
     * @param side     the ballot side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST}), must not be null
     * @throws EngineInvalidArgumentException if window, state, impulse, control, or ballot capacity fails
     */
    public void castBallot(UUID playerId, UUID minionId, VoteSide side) {
        TraceContext context = TraceContext.of(this, "castBallot")
                .argument("playerId", playerId)
                .argument("minionId", minionId)
                .argument("side", side)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(minionId, "MinionId is null")
                .requireNonNull(side, "VoteSide is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> state() == ReferendumState.POLLING,
                "Cannot cast ballot outside POLLING");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold referendum impulse");

        View minion = game().getView(minionId);
        context.require(() -> CardRequirements.isMinion().test(game(), minion),
                "Ballot source is not a minion");
        UUID effectiveVoter = forcedVoteController(minionId)
                .orElseGet(() -> minion.optionalId(Attributes.CONTROLLER).orElse(null));
        context.require(() -> playerId.equals(effectiveVoter),
                "Player does not control Priscus minion");
        Optional<VoteSide> forcedSide = forcedVoteSide(minionId);
        context.require(() -> forcedSide.isEmpty() || forcedSide.get() == side,
                "Minion is forced to cast ballots " + forcedSide.orElse(null));
        VoteSide priorSide = primaryVoteSideOfMinion(minionId);
        context.require(() -> priorSide == null || priorSide == side,
                "Minion must cast all votes and ballots on the same side");
        boolean alreadyCast = hasMinionCastVoteOrBallot(minionId);
        boolean needsBlood = !alreadyCast && requiresBloodToVoteAgainst(minion, side);
        context.require(() -> !isForbiddenFromVotingAgainst(minion, side),
                "Minion is forbidden from casting ballots against this referendum");
        context.require(() -> !isForbiddenFromVotingFor(minion, side),
                "Vampire is forbidden from casting ballots in favor of this Blood Hunt");
        context.require(() -> !needsBlood || minion.optionalInteger(Attributes.BLOOD, 0) >= 1,
                "Vampire must burn 1 blood to cast ballot against this referendum");
        context.require(() -> availableBallotsForMinion(minion) >= 1,
                "Minion has no available Priscus ballot");
        if (needsBlood) {
            StandardGameActions.payBlood(minion, 1);
        }
        markMinionCastVoteOrBallot(minionId);

        List<BallotEntry> entries = new ArrayList<>(parseCastBallots());
        entries.add(new BallotEntry(minionId, playerId, side));
        writeCastBallots(entries);
        recordBallotActionLog(playerId, minionId, side);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, playerId);
        syncGameWindow();
        context.leave();
    }

    private boolean hasMinionCastVoteOrBallot(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        String raw = optionalString(Attributes.REFERENDUM_BLOOD_VOTE_PAID).orElse("");
        return !raw.isBlank() && java.util.Arrays.asList(raw.split(",")).contains(minionId.toString());
    }

    private void markMinionCastVoteOrBallot(UUID minionId) {
        if (minionId == null || hasMinionCastVoteOrBallot(minionId)) {
            return;
        }
        String raw = optionalString(Attributes.REFERENDUM_BLOOD_VOTE_PAID).orElse("");
        set(Attributes.REFERENDUM_BLOOD_VOTE_PAID,
                raw.isBlank() ? minionId.toString() : raw + "," + minionId);
    }

    /**
     * Resolves (or lazily creates for standalone referendums such as a Blood Hunt)
     * the parent {@link ActionLogView} UUID under which referendum votes, ballots,
     * terms, and outcomes are recorded.
     *
     * @return parent {@link ActionLogView} UUID, or {@code null} if no game view is present
     */
    public UUID resolveLogTargetId() {
        if (game().views().noneMatch(GameView.class::isInstance)) {
            return null;
        }
        Optional<UUID> existing = optionalId(Attributes.ACTION_LOG_ID);
        if (existing.isPresent()) {
            return existing.get();
        }
        GameView gv = game().view();
        Optional<UUID> activeParent = gv.optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .or(() -> gv.optionalId(Attributes.CURRENT_MASTER_LOG_ID));
        if (activeParent.isPresent()) {
            set(Attributes.ACTION_LOG_ID, activeParent.get());
            return activeParent.get();
        }
        UUID caller = optionalId(Attributes.CALLING_PLAYER)
                .or(() -> optionalId(Attributes.CONTROLLER))
                .orElse(null);
        if (caller == null) {
            return null;
        }
        String label = isBloodHunt()
                ? "Blood Hunt"
                : optionalCardId()
                .map(id -> game().cards().byId(id))
                .map(Card::name)
                .orElse(definition().id());
        String targetDetail = targetMinion()
                .flatMap(View::optionalCard)
                .map(Card::name)
                .map(name -> "target: " + name)
                .orElse(null);
        UUID rootId = gv.recordChildActionLog(
                null,
                caller,
                callingMinionId().orElse(null),
                GameActionType.REFERENDUM,
                definition().id(),
                label,
                optionalCardId().orElse(null),
                targetDetail);
        if (rootId != null) {
            set(Attributes.ACTION_LOG_ID, rootId);
        }
        return rootId;
    }

    private void recordVoteActionLog(UUID playerId, VoteKind kind, UUID sourceId, VoteSide side, int amount) {
        UUID parentLogId = resolveLogTargetId();
        if (parentLogId == null) {
            return;
        }
        String tally = "(" + effectiveVotesFor() + " for, " + effectiveVotesAgainst() + " against)";
        String voteWord = amount == 1 ? " vote " : " votes ";
        if (kind == VoteKind.EDGE) {
            game().view().recordChildActionLog(
                    parentLogId,
                    playerId,
                    null,
                    GameActionType.REFERENDUM,
                    "referendum_burn_edge",
                    "Burned The Edge",
                    null,
                    amount + voteWord + side.name() + " " + tally);
            return;
        }
        UUID minionId = kind == VoteKind.MINION ? sourceId : null;
        String sourcePrefix = "";
        if (kind == VoteKind.PLAYER && sourceId != null && !sourceId.equals(playerId)) {
            sourcePrefix = game().views()
                    .filter(v -> sourceId.equals(v.id()))
                    .findFirst()
                    .flatMap(View::optionalCard)
                    .map(c -> c.name() + ": ")
                    .orElse("");
        }
        game().view().recordChildActionLog(
                parentLogId,
                playerId,
                minionId,
                GameActionType.REFERENDUM,
                "referendum_vote",
                "Cast votes",
                null,
                sourcePrefix + amount + voteWord + side.name() + " " + tally);
    }

    private void recordBallotActionLog(UUID playerId, UUID minionId, VoteSide side) {
        UUID parentLogId = resolveLogTargetId();
        if (parentLogId == null) {
            return;
        }
        game().view().recordChildActionLog(
                parentLogId,
                playerId,
                minionId,
                GameActionType.REFERENDUM,
                "referendum_ballot",
                "Cast Priscus ballot",
                null,
                "1 ballot " + side.name());
    }

    /**
     * Passes referendum impulse around {@link #impulseOrder()}. Once every active Methuselah
     * passes consecutively:
     * <ul>
     *   <li>From {@link ReferendumState#PRE_POLLING}: enters {@link ReferendumState#POLLING}.</li>
     *   <li>From {@link ReferendumState#POLLING}: enters {@link ReferendumState#RESOLVING} and queues
     *       {@link ResolveReferendumEvent}.</li>
     *   <li>From {@link ReferendumState#POST_REFERENDUM}: completes cleanup and resumes parent
     *       action resolution.</li>
     * </ul>
     *
     * @param playerId the player passing impulse, must not be null
     * @throws EngineInvalidArgumentException if window, state, or impulse validation fails
     */
    public void passImpulse(UUID playerId) {
        TraceContext context = TraceContext.of(this, "passImpulse")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null")
                .enter();
        requireNoOpenGameActionOrCancelWindow(context);
        ReferendumState current = state();
        context.require(() -> current == ReferendumState.PRE_POLLING
                        || current == ReferendumState.POLLING
                        || current == ReferendumState.POST_REFERENDUM,
                "Cannot pass referendum impulse in state ${this.referendumState}");
        context.require(() -> Optional.of(playerId).equals(impulsePlayerId()),
                "Player does not hold referendum impulse");

        List<UUID> order = impulseOrder();
        int passes = consecutivePasses() + 1;
        set(Attributes.CONSECUTIVE_PASSES, passes);
        if (passes < order.size()) {
            int idx = order.indexOf(playerId);
            UUID next = order.isEmpty() ? callingPlayerId() : order.get(idx < 0 ? 0 : (idx + 1) % order.size());
            set(Attributes.IMPULSE_PLAYER, next);
            syncGameWindow();
            context.leave();
            return;
        }

        switch (current) {
            case PRE_POLLING -> {
                PlayerView caller = callingPlayer();
                int autoPassThisTurn = caller.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN, 0);
                boolean callerIsControlledVampire = callingMinionId()
                        .filter(game()::hasView)
                        .map(game()::getView)
                        .map(v -> CardRequirements.isVampire().test(game(), v)
                                && caller.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .orElse(false);
                int autoPass = caller.optionalInteger(Attributes.AUTO_PASS_NEXT_REFERENDUM, 0);
                if (autoPassThisTurn > 0 && callerIsControlledVampire) {
                    caller.set(Attributes.AUTO_PASS_NEXT_REFERENDUM_THIS_TURN,
                            autoPassThisTurn > 1 ? String.valueOf(autoPassThisTurn - 1) : null);
                    set(Attributes.AUTO_PASSED, true);
                    set(Attributes.REFERENDUM_OUTCOME, ReferendumOutcome.PASSED);
                    set(Attributes.PASSED_BY, 0);
                    set(Attributes.REFERENDUM_STATE, ReferendumState.RESOLVING);
                    set(Attributes.IMPULSE_PLAYER, (UUID) null);
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    syncGameWindow();
                    game().queue().push(Events.resolveReferendum(id()));
                } else if (autoPass > 0 && callerIsControlledVampire) {
                    caller.set(Attributes.AUTO_PASS_NEXT_REFERENDUM, autoPass > 1 ? String.valueOf(autoPass - 1) : null);
                    set(Attributes.AUTO_PASSED, true);
                    set(Attributes.REFERENDUM_OUTCOME, ReferendumOutcome.PASSED);
                    set(Attributes.PASSED_BY, 0);
                    set(Attributes.REFERENDUM_STATE, ReferendumState.RESOLVING);
                    set(Attributes.IMPULSE_PLAYER, (UUID) null);
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    syncGameWindow();
                    game().queue().push(Events.resolveReferendum(id()));
                } else {
                    set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
                    set(Attributes.CONSECUTIVE_PASSES, 0);
                    set(Attributes.IMPULSE_PLAYER, order.isEmpty() ? callingPlayerId() : order.getFirst());
                    syncGameWindow();
                }
            }
            case POLLING -> enterResolving(null);
            case POST_REFERENDUM -> completeAndCleanup();
            default -> {
                // Unreachable per guard above
            }
        }
        context.leave();
    }

    /**
     * Hook invoked when an {@link ActionEffectView} attaches while this referendum is active,
     * resetting consecutive passes and resynchronizing the window.
     *
     * @param effectView the newly attached effect view, must not be null
     */
    public void onEffectAttached(ActionEffectView effectView) {
        Objects.requireNonNull(effectView, "ActionEffectView is null");
        ReferendumState current = state();
        if (current == ReferendumState.PRE_POLLING
                || current == ReferendumState.POLLING
                || current == ReferendumState.POST_REFERENDUM) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            syncGameWindow();
        }
    }

    /**
     * Cancels an active referendum during {@link ReferendumState#PRE_POLLING} or
     * {@link ReferendumState#POLLING} (e.g., via Delaying Tactics), transitioning to
     * {@link ReferendumState#RESOLVING} with {@link ReferendumOutcome#CANCELLED} and queueing
     * {@link ResolveReferendumEvent}.
     */
    public void cancel() {
        cancel(null);
    }

    /**
     * Cancels an active referendum during {@link ReferendumState#PRE_POLLING} or
     * {@link ReferendumState#POLLING}, recording {@code cancelingPlayerId} when known (used by
     * effects such as {@code Johannes Castelein} {@code 200713} that punish the Methuselah
     * canceling the referendum).
     *
     * @param cancelingPlayerId optional UUID of the Methuselah canceling the referendum
     */
    public void cancel(UUID cancelingPlayerId) {
        cancel(cancelingPlayerId, true);
    }

    /**
     * Cancels an active referendum during {@link ReferendumState#PRE_POLLING} or
     * {@link ReferendumState#POLLING}, recording {@code cancelingPlayerId} and specifying whether
     * any parent action's acting minion should be unlocked (true for {@code Delaying Tactics},
     * false for {@code Telepathic Vote Counting [aus]}).
     *
     * @param cancelingPlayerId  optional UUID of the Methuselah canceling the referendum
     * @param unlockActingMinion {@code true} to unlock the acting minion on cleanup
     */
    public void cancel(UUID cancelingPlayerId, boolean unlockActingMinion) {
        ReferendumState current = state();
        if (current == ReferendumState.PRE_POLLING || current == ReferendumState.POLLING) {
            if (!unlockActingMinion) {
                set("cancelSkipActorUnlock", true);
            }
            if (cancelingPlayerId != null) {
                set(Attributes.CANCELING_PLAYER, cancelingPlayerId);
                // Johannes Castelein (200713): if a referendum he calls is canceled,
                // the Methuselah canceling it burns 2 pool.
                View caller = callingMinion().orElse(null);
                if (caller != null && caller.isInPlay() && !caller.isContested()
                        && "200713".equals(caller.optionalString(Attributes.CARD_ID).orElse(null))
                        && game() != null) {
                    findPlayerView(game(), cancelingPlayerId)
                            .filter(canceler -> !canceler.isOusted())
                            .ifPresent(canceler -> {
                                net.vekn.vtes.effects.standard.StandardGameActions.payPool(game(), canceler, 2);
                                GameEventHandler.enqueueCheckGameState(game());
                            });
                }
            }
            enterResolving(ReferendumOutcome.CANCELLED);
        }
    }

    /**
     * Fails an active referendum during {@link ReferendumState#PRE_POLLING} or
     * {@link ReferendumState#POLLING} (e.g., via {@code Yoruba Shrine}), transitioning to
     * {@link ReferendumState#RESOLVING} with {@link ReferendumOutcome#FAILED} and queueing
     * {@link ResolveReferendumEvent}.
     */
    public void failFromEffect() {
        ReferendumState current = state();
        if (current == ReferendumState.PRE_POLLING || current == ReferendumState.POLLING) {
            enterResolving(ReferendumOutcome.FAILED);
        }
    }

    /**
     * Enters {@link ReferendumState#POST_REFERENDUM} after referendum resolution executes,
     * resetting passes and placing impulse on the calling Methuselah.
     */
    public void enterPostReferendum() {
        set(Attributes.REFERENDUM_STATE, ReferendumState.POST_REFERENDUM);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        set(Attributes.IMPULSE_PLAYER, callingPlayerId());
        syncGameWindow();
    }

    /**
     * Completes a non-cancelled referendum after {@link ReferendumState#POST_REFERENDUM} closes,
     * cleaning up the referendum entity, clearing {@link Attributes#CURRENT_REFERENDUM}, and
     * advancing any parent political {@link ActionView} to {@link ActionOutcome#SUCCESSFUL}
     * resolution.
     */
    public void completeAndCleanup() {
        if (optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false)) {
            set(Attributes.BLOOD_HUNT_BURN_PENDING, false);
            targetMinion()
                    .filter(View::isInPlay)
                    .ifPresent(diablerist -> diablerist.burn(Region.ASH_HEAP));
        }
        Optional<ActionView> parentAction = action();
        boolean refPassed = outcome().orElse(null) == ReferendumOutcome.PASSED;
        int refPassedBy = passedBy();
        if (refPassed) {
            if (parentAction.filter(a -> "100334".equals(a.optionalCardId().orElse(null))).isPresent()) {
                game().view().set(Attributes.CHARMING_LOBBY_AUTO_PASS_NEXT, true);
            }
            // Condemnation: Mute [DAI] (100400): attached vampire burns 1 blood after a referendum passes.
            game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && "100400".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                            v.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                    .toList()
                    .forEach(mute -> mute.attachedTo()
                            .filter(host -> (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    || host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                    && !host.isAnyContested()
                                    && host.optionalInteger(Attributes.BLOOD, 0) > 0)
                            .ifPresent(host -> StandardGameActions.payBlood(host, 1)));
        }
        cleanupReferendumEntity();
        if (parentAction.isPresent()) {
            ActionView parent = parentAction.get();
            parent.set("lastReferendumPassed", refPassed);
            parent.set("lastReferendumPassedBy", refPassedBy);
            parent.enterResolving(ActionOutcome.SUCCESSFUL);
        } else {
            restoreMinionPhaseWindowIfReferendum();
            GameEventHandler.enqueueCheckGameState(game());
        }
    }

    /**
     * Ends this referendum unsuccessfully and immediately ends any parent political action without
     * unlocking the acting minion or returning the political action card to hand (e.g.,
     * {@code Promise of 1528} per {@code [RTR 20180719] [ANK 20200207]}).
     */
    public void endUnsuccessfullyAndCleanup() {
        Optional<ActionView> parentAction = action();
        cleanupReferendumEntity();
        if (parentAction.isPresent()) {
            parentAction.get().endImmediatelyUnsuccessfully();
        } else {
            restoreMinionPhaseWindowIfReferendum();
            GameEventHandler.enqueueCheckGameState(game());
        }
    }

    /**
     * Finalizes a cancelled referendum (e.g., via Delaying Tactics): unlocks any parent action's
     * acting minion, returns any played political action card in {@link Region#AS_IS_PLAYED} to its
     * owner's hand, cleans up the referendum entity, and marks any parent {@link ActionView}
     * {@link ActionOutcome#FAILED}.
     */
    public void finishCancelledAndCleanup() {
        Optional<ActionView> parentAction = action();
        boolean skipActorUnlock = optionalBoolean("cancelSkipActorUnlock", false);
        if (parentAction.isPresent()) {
            ActionView actionView = parentAction.get();
            View actingMinion = actionView.actingMinion();
            if (!skipActorUnlock) {
                actingMinion.set(Attributes.LOCKED, false);
            }
            boolean playedPoliticalCard = false;
            View sourceCard = actionView.sourceCard().orElse(null);
            if (sourceCard != null
                    && sourceCard.type() == EntityType.CARD
                    && sourceCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED
                    && sourceCard.optionalCard()
                    .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false)) {
                playedPoliticalCard = true;
                sourceCard.optionalId(Attributes.OWNER)
                        .flatMap(id -> findPlayerView(game(), id))
                        .ifPresent(ownerPlayer -> {
                            sourceCard.set(Attributes.INDEX, ownerPlayer.hand().size());
                            sourceCard.moveTo(Region.HAND);
                            ownerPlayer.reconcile();
                        });
            }
            if (optionalBoolean("delayingTacticsCancel", false)) {
                // [RTR 19970630]: The acting minion is still considered to have taken a political action this turn.
                String actorExisting = actingMinion.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
                String actorKey = actionView.optionalString(Attributes.CARD_ID)
                        .orElseGet(() -> actionView.definition().id());
                List<String> actorTokens = new ArrayList<>();
                if (!actorExisting.isBlank()) {
                    for (String t : actorExisting.split(",")) {
                        String trimmed = t.trim();
                        if (!trimmed.isEmpty()) {
                            actorTokens.add(trimmed);
                        }
                    }
                }
                if (!actorTokens.contains(actorKey)) {
                    actorTokens.add(actorKey);
                }
                if (!actorTokens.contains("__POLITICAL_ACTION__")) {
                    actorTokens.add("__POLITICAL_ACTION__");
                }
                actingMinion.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, String.join(",", actorTokens));

                // Minions controlled by the acting Methuselah cannot perform the same political action again this turn.
                // [LSJ 20020201]: For referendums provided by an in-play card, only that copy is barred.
                PlayerView actingPlayer = actionView.actingPlayer();
                String playerKey = playedPoliticalCard
                        ? actionView.optionalString(Attributes.CARD_ID).orElse(actorKey)
                        : (sourceCard != null && sourceCard.isInPlay()
                        ? sourceCard.id().toString()
                        : actorKey);
                String playerExisting = actingPlayer.optionalString(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN).orElse("");
                if (playerExisting.isBlank()) {
                    actingPlayer.set(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN, playerKey);
                } else if (!java.util.Arrays.asList(playerExisting.split(",")).contains(playerKey)) {
                    actingPlayer.set(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN, playerExisting + "," + playerKey);
                }
            }
            cleanupReferendumEntity();
            actionView.enterResolving(ActionOutcome.FAILED);
        } else {
            cleanupReferendumEntity();
            restoreMinionPhaseWindowIfReferendum();
            GameEventHandler.enqueueCheckGameState(game());
        }
    }

    /**
     * Updates this referendum cleanly when {@code oustedPlayerId} is ousted mid-referendum:
     * tears down the referendum (and fails any parent action) if the calling player was ousted;
     * otherwise rotates impulse back to the calling player if the ousted player held impulse.
     *
     * @param oustedPlayerId the UUID of the player who was just ousted, must not be null
     */
    public void handlePlayerOusted(UUID oustedPlayerId) {
        Objects.requireNonNull(oustedPlayerId, "OustedPlayerId is null");
        ReferendumState current = state();
        if (current != ReferendumState.PRE_POLLING
                && current != ReferendumState.POLLING
                && current != ReferendumState.POST_REFERENDUM) {
            return;
        }
        if (oustedPlayerId.equals(callingPlayerId())) {
            Optional<ActionView> parentAction = action();
            cleanupReferendumEntity();
            if (parentAction.isPresent()) {
                parentAction.get().enterResolving(ActionOutcome.FAILED);
            } else {
                restoreMinionPhaseWindowIfReferendum();
            }
            return;
        }
        if (Optional.of(oustedPlayerId).equals(impulsePlayerId())) {
            set(Attributes.CONSECUTIVE_PASSES, 0);
            set(Attributes.IMPULSE_PLAYER, callingPlayerId());
            syncGameWindow();
        }
    }

    private void cleanupReferendumEntity() {
        UUID refId = id();
        set(Attributes.REFERENDUM_STATE, ReferendumState.RESOLVED);
        if (Optional.of(refId).equals(game().view().optionalId(Attributes.CURRENT_REFERENDUM))) {
            game().view().set(Attributes.CURRENT_REFERENDUM, (UUID) null);
        }
        if (game().views().anyMatch(v -> refId.equals(v.id()))) {
            game().removeEntity(refId);
        }
    }

    private void restoreMinionPhaseWindowIfReferendum() {
        GameWindow currentWindow = game().view().currentWindow();
        if (currentWindow == GameWindow.REFERENDUM_TERMS
                || currentWindow == GameWindow.REFERENDUM_PRE_POLLING
                || currentWindow == GameWindow.REFERENDUM_POLLING
                || currentWindow == GameWindow.REFERENDUM_POST) {
            game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        }
    }

    private void enterResolving(ReferendumOutcome outcomeOrNull) {
        if (outcomeOrNull == null) {
            applyAstridThomasAlignment();
        } else {
            set(Attributes.REFERENDUM_OUTCOME, outcomeOrNull);
        }
        set(Attributes.REFERENDUM_STATE, ReferendumState.RESOLVING);
        set(Attributes.IMPULSE_PLAYER, (UUID) null);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        ResolveReferendumEvent event = Events.resolveReferendum(id());
        if (game().queue().stream().noneMatch(event::equals)) {
            game().queue().pushFirst(event);
        }
    }

    /**
     * Forces {@code targetMinionId} to cast all of its votes and ballots on {@code side}, changing
     * any already-cast votes/ballots and casting any remaining uncast votes on {@code side}
     * (used by {@code Ellison Humboldt} {@code 200417} and {@code Michael Luther} {@code 200982}).
     *
     * @param targetMinionId target voting minion UUID
     * @param side           forced vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     */
    public void forceMinionVotesAndBallots(UUID targetMinionId, VoteSide side) {
        if (targetMinionId == null || side == null || !game().hasView(targetMinionId)) {
            return;
        }
        recordForcedVoteSide(targetMinionId, side);
        View target = game().getView(targetMinionId);
        List<VoteEntry> votes = parseCastVotes();
        List<VoteEntry> updatedVotes = new ArrayList<>(votes.size() + 1);
        int castByMinion = 0;
        for (VoteEntry entry : votes) {
            if (entry.kind() == VoteKind.MINION && targetMinionId.equals(entry.sourceId())) {
                updatedVotes.add(new VoteEntry(entry.kind(), entry.sourceId(), entry.playerId(), side, entry.amount()));
                castByMinion += entry.amount();
            } else {
                updatedVotes.add(entry);
            }
        }
        int sideBonus = game() != null
                ? net.vekn.vtes.effects.ReferendumModifier.minionVoteBonusForSide(game(), this, target, side)
                : 0;
        int againstOnlyBonus = side == VoteSide.AGAINST ? actionEffectAgainstOnlyVoteBonus(targetMinionId) : 0;
        int totalAllowed = Math.max(0, totalVotesForMinion(target) + sideBonus + againstOnlyBonus);
        int previouslyStrippedAgainstOnly = castAgainstOnlyVotes(targetMinionId);
        if (side == VoteSide.FOR) {
            int maxForCast = Math.max(0, totalVotesForMinion(target) + sideBonus);
            int stripped = Math.max(0, castByMinion - maxForCast);
            if (stripped > 0) {
                trimMinionVoteEntries(updatedVotes, targetMinionId, stripped);
                castByMinion -= stripped;
                recordCastAgainstOnlyVotes(targetMinionId, previouslyStrippedAgainstOnly + stripped);
            }
        } else if (previouslyStrippedAgainstOnly > 0) {
            recordCastAgainstOnlyVotes(targetMinionId, 0);
        }
        int remaining = Math.max(0, totalAllowed - castByMinion);
        if (remaining > 0) {
            UUID ctrlId = target.optionalId(Attributes.CONTROLLER).orElse(callingPlayerId());
            updatedVotes.add(new VoteEntry(VoteKind.MINION, targetMinionId, ctrlId, side, remaining));
        }
        writeCastVotes(updatedVotes);

        List<BallotEntry> ballots = parseCastBallots();
        boolean ballotsChanged = false;
        List<BallotEntry> updatedBallots = new ArrayList<>(ballots.size() + 1);
        for (BallotEntry ballot : ballots) {
            if (targetMinionId.equals(ballot.minionId()) && ballot.side() != side) {
                updatedBallots.add(new BallotEntry(ballot.minionId(), ballot.playerId(), side));
                ballotsChanged = true;
            } else {
                updatedBallots.add(ballot);
            }
        }
        int remainingBallots = availableBallotsForMinion(target);
        if (remainingBallots > 0) {
            UUID ctrlId = target.optionalId(Attributes.CONTROLLER).orElse(callingPlayerId());
            for (int i = 0; i < remainingBallots; i++) {
                updatedBallots.add(new BallotEntry(targetMinionId, ctrlId, side));
            }
            ballotsChanged = true;
        }
        if (ballotsChanged) {
            writeCastBallots(updatedBallots);
        }
    }

    /**
     * Returns the forced {@link VoteSide} imposed on {@code minionId} during this referendum, if any.
     *
     * @param minionId candidate minion UUID
     * @return forced vote side, or {@link Optional#empty()}
     */
    public Optional<VoteSide> forcedVoteSide(UUID minionId) {
        if (minionId == null) {
            return Optional.empty();
        }
        String raw = optionalString(Attributes.REFERENDUM_FORCED_SIDE_BY_MINION).orElse("");
        if (raw.isBlank()) {
            return Optional.empty();
        }
        String prefix = minionId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    return Optional.of(VoteSide.valueOf(trimmed.substring(prefix.length())));
                } catch (IllegalArgumentException ignored) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Forces {@code minionId} to cast votes and ballots only on {@code side} for this referendum
     * and rewrites any votes or ballots already cast by {@code minionId} to {@code side} (e.g.,
     * {@code Kindred Manipulation 101051}, {@code Igoli's Loyalty 100950}).
     *
     * @param minionId target vampire UUID, must not be null
     * @param side     forced vote side, must not be null
     */
    public void setForcedVoteSideAndRewriteExisting(UUID minionId, VoteSide side) {
        Objects.requireNonNull(minionId, "minionId is null");
        Objects.requireNonNull(side, "side is null");
        recordForcedVoteSide(minionId, side);
        List<VoteEntry> votes = new ArrayList<>(parseCastVotes());
        boolean votesChanged = false;
        int castByMinion = 0;
        UUID minionCtrlId = game().hasView(minionId)
                ? game().getView(minionId).optionalId(Attributes.CONTROLLER).orElse(callingPlayerId())
                : callingPlayerId();
        for (int i = 0; i < votes.size(); i++) {
            VoteEntry e = votes.get(i);
            if (e.kind() == VoteKind.MINION && minionId.equals(e.sourceId())) {
                castByMinion += e.amount();
                if (e.side() != side) {
                    votes.set(i, new VoteEntry(e.kind(), e.sourceId(), e.playerId(), side, e.amount()));
                    votesChanged = true;
                }
            }
        }
        if (game().hasView(minionId)) {
            View target = game().getView(minionId);
            int previouslyStripped = castAgainstOnlyVotes(minionId);
            if (side == VoteSide.FOR) {
                int forSideBonus = net.vekn.vtes.effects.ReferendumModifier.minionVoteBonusForSide(
                        game(), this, target, VoteSide.FOR);
                int maxForAllowed = Math.max(0, totalVotesForMinion(target) + forSideBonus);
                int excess = Math.max(0, castByMinion - maxForAllowed);
                if (excess > 0) {
                    trimMinionVoteEntries(votes, minionId, excess);
                    recordCastAgainstOnlyVotes(minionId, previouslyStripped + excess);
                    votesChanged = true;
                }
            } else if (side == VoteSide.AGAINST && previouslyStripped > 0) {
                int againstAllowed = Math.max(0, totalVotesForMinion(target)
                        + net.vekn.vtes.effects.ReferendumModifier.minionVoteBonusForSide(
                        game(), this, target, VoteSide.AGAINST)
                        + actionEffectAgainstOnlyVoteBonus(minionId));
                int restore = Math.min(previouslyStripped, Math.max(0, againstAllowed - castByMinion));
                if (restore > 0) {
                    votes.add(new VoteEntry(VoteKind.MINION, minionId, minionCtrlId, VoteSide.AGAINST, restore));
                    votesChanged = true;
                }
                recordCastAgainstOnlyVotes(minionId, 0);
            }
        }
        if (votesChanged) {
            writeCastVotes(votes);
        }
        List<BallotEntry> ballots = new ArrayList<>(parseCastBallots());
        boolean ballotsChanged = false;
        for (int i = 0; i < ballots.size(); i++) {
            BallotEntry b = ballots.get(i);
            if (minionId.equals(b.minionId()) && b.side() != side) {
                ballots.set(i, new BallotEntry(b.minionId(), b.playerId(), side));
                ballotsChanged = true;
            }
        }
        if (ballotsChanged) {
            writeCastBallots(ballots);
        }
    }

    private void recordForcedVoteSide(UUID minionId, VoteSide side) {
        Map<String, String> map = new LinkedHashMap<>();
        String raw = optionalString(Attributes.REFERENDUM_FORCED_SIDE_BY_MINION).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                int eq = entry.indexOf('=');
                if (eq > 0) {
                    map.put(entry.substring(0, eq).trim(), entry.substring(eq + 1).trim());
                }
            }
        }
        map.put(minionId.toString(), side.name());
        String encoded = map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.REFERENDUM_FORCED_SIDE_BY_MINION, encoded);
    }

    /**
     * Tests whether {@code playerId} can currently burn a Political Action card from hand for 1 vote
     * during {@link ReferendumState#POLLING} (core VEKN rule: once per referendum, excluding the
     * caller if the referendum was called with a Political Action card).
     *
     * @param playerId candidate Methuselah UUID
     * @return {@code true} if {@code playerId} may burn a Political Action card for a vote
     */
    public boolean canBurnPoliticalCardForVote(UUID playerId) {
        if (playerId == null || state() != ReferendumState.POLLING
                || optionalBoolean(Attributes.AUTO_PASSED, false)
                || !Optional.of(playerId).equals(impulsePlayerId())) {
            return false;
        }
        String burned = optionalString(Attributes.POLITICAL_CARD_VOTE_BURNED_PLAYERS).orElse("");
        if (!burned.isBlank() && java.util.Arrays.asList(burned.split(",")).contains(playerId.toString())) {
            return false;
        }
        if (playerId.equals(callingPlayerId()) && actionId().isPresent() && game().hasView(actionId().get())) {
            ActionView parent = game().getView(actionId().get(), ActionView.class);
            boolean calledWithPoliticalCard = parent.sourceCard()
                    .flatMap(View::optionalCard)
                    .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false);
            if (calledWithPoliticalCard) {
                return false;
            }
        }
        PlayerView player = game().view().player(playerId);
        return player != null && !player.isOusted() && player.hand().stream()
                .anyMatch(c -> c.optionalCard()
                        .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false));
    }

    /**
     * Marks {@code playerId} as having burned a Political Action card for a vote in this referendum
     * and grants {@code 1} base player vote plus {@code +1} per ready uncontested {@code Fiorenza Savona}
     * ({@code 201616}) controlled by {@code playerId}.
     *
     * @param playerId Methuselah UUID burning the Political Action card
     * @return total player votes granted
     */
    public int recordBurnPoliticalCardForVote(UUID playerId) {
        String burned = optionalString(Attributes.POLITICAL_CARD_VOTE_BURNED_PLAYERS).orElse("");
        set(Attributes.POLITICAL_CARD_VOTE_BURNED_PLAYERS,
                burned.isBlank() ? playerId.toString() : burned + "," + playerId);
        int bonus = hasReadyUncontestedVampire(playerId, "201616") ? 1 : 0;
        int votes = 1 + bonus;
        addPlayerBonusVotes(playerId, votes);
        set(Attributes.CONSECUTIVE_PASSES, 0);
        return votes;
    }

    private boolean hasReadyUncontestedVampire(UUID playerId, String cardId) {
        return game().views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game(), v)
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    /**
     * Applies {@code Astrid Thomas} ({@code 200148}): when results are tallied during a referendum,
     * any Tremere who are not abstaining cast their votes and ballots with Astrid (unless Astrid
     * abstains or cast no votes).
     */
    private void applyAstridThomasAlignment() {
        Optional<UUID> astridOpt = game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> v.booleanValue(Attributes.ALIGNS_TREMERE_VOTES, false).value())
                .map(View::id)
                .findFirst();
        if (astridOpt.isEmpty()) {
            return;
        }
        UUID astridId = astridOpt.get();
        if (isMinionAbstaining(astridId)) {
            return;
        }
        List<VoteEntry> votes = parseCastVotes();
        List<BallotEntry> ballots = parseCastBallots();
        int astridFor = 0;
        int astridAgainst = 0;
        for (VoteEntry entry : votes) {
            if (entry.kind() == VoteKind.MINION && astridId.equals(entry.sourceId())) {
                if (entry.side() == VoteSide.FOR) {
                    astridFor += entry.amount();
                } else {
                    astridAgainst += entry.amount();
                }
            }
        }
        for (BallotEntry ballot : ballots) {
            if (astridId.equals(ballot.minionId())) {
                if (ballot.side() == VoteSide.FOR) {
                    astridFor += 1;
                } else {
                    astridAgainst += 1;
                }
            }
        }
        if (astridFor == 0 && astridAgainst == 0) {
            return;
        }
        VoteSide astridSide = astridFor >= astridAgainst ? VoteSide.FOR : VoteSide.AGAINST;
        boolean votesChanged = false;
        List<VoteEntry> updatedVotes = new ArrayList<>(votes.size());
        for (VoteEntry entry : votes) {
            if (entry.kind() == VoteKind.MINION
                    && !astridId.equals(entry.sourceId())
                    && entry.side() != astridSide
                    && !isMinionAbstaining(entry.sourceId())
                    && isTremereVampire(entry.sourceId())) {
                updatedVotes.add(new VoteEntry(entry.kind(), entry.sourceId(), entry.playerId(), astridSide, entry.amount()));
                votesChanged = true;
            } else {
                updatedVotes.add(entry);
            }
        }
        if (votesChanged) {
            writeCastVotes(updatedVotes);
        }
        boolean ballotsChanged = false;
        List<BallotEntry> updatedBallots = new ArrayList<>(ballots.size());
        for (BallotEntry ballot : ballots) {
            if (!astridId.equals(ballot.minionId())
                    && ballot.side() != astridSide
                    && !isMinionAbstaining(ballot.minionId())
                    && isTremereVampire(ballot.minionId())) {
                updatedBallots.add(new BallotEntry(ballot.minionId(), ballot.playerId(), astridSide));
                ballotsChanged = true;
            } else {
                updatedBallots.add(ballot);
            }
        }
        if (ballotsChanged) {
            writeCastBallots(updatedBallots);
        }
    }

    private boolean isTremereVampire(UUID minionId) {
        if (minionId == null || !game().hasView(minionId)) {
            return false;
        }
        View v = game().getView(minionId);
        return CardRequirements.isVampire().test(game(), v)
                && CardRequirements.hasClan(Clan.TREMERE).test(game(), v);
    }

    private void syncGameWindow() {
        if (game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            return;
        }
        switch (state()) {
            case PRE_POLLING -> game().view().setWindow(GameWindow.REFERENDUM_PRE_POLLING);
            case POLLING -> game().view().setWindow(GameWindow.REFERENDUM_POLLING);
            case POST_REFERENDUM -> game().view().setWindow(GameWindow.REFERENDUM_POST);
            default -> {
                // RESOLVING and RESOLVED do not override the game window directly
            }
        }
    }

    /**
     * Records a vote bonus for {@code minionId} during a standalone referendum (such as a Blood Hunt
     * with no parent {@link ActionView}).
     *
     * @param minionId beneficiary minion UUID
     * @param delta    vote delta to add
     */
    public void addStandaloneVoteBonus(UUID minionId, int delta) {
        if (minionId == null || delta == 0) {
            return;
        }
        Map<String, Integer> map = new LinkedHashMap<>();
        String raw = optionalString(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                int eq = entry.indexOf('=');
                if (eq > 0) {
                    try {
                        map.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                    } catch (NumberFormatException ignored) {
                        // ignore malformed entry
                    }
                }
            }
        }
        String key = minionId.toString();
        map.put(key, map.getOrDefault(key, 0) + delta);
        String encoded = map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS, encoded);
    }

    /**
     * Records a wake marker on {@code minionId} for this standalone referendum so a locked minion
     * can play reaction cards during a Blood Hunt or other standalone referendum.
     *
     * @param minionId minion UUID woken for this standalone referendum
     */
    public void wakeMinionForStandaloneReferendum(UUID minionId) {
        if (minionId == null) {
            return;
        }
        String existing = optionalString(Attributes.STANDALONE_AWAKE_MINION).orElse("");
        String token = minionId.toString();
        if (existing.isBlank()) {
            set(Attributes.STANDALONE_AWAKE_MINION, token);
        } else if (!java.util.Arrays.asList(existing.split(",")).contains(token)) {
            set(Attributes.STANDALONE_AWAKE_MINION, existing + "," + token);
        }
    }

    /**
     * Tests whether {@code minionId} has been woken for this standalone referendum.
     *
     * @param minionId candidate minion UUID
     * @return {@code true} if woken for this standalone referendum
     */
    public boolean isAwakeForStandaloneReferendum(UUID minionId) {
        if (minionId == null) {
            return false;
        }
        String raw = optionalString(Attributes.STANDALONE_AWAKE_MINION).orElse("");
        return !raw.isBlank() && java.util.Arrays.asList(raw.split(",")).contains(minionId.toString());
    }

    /**
     * Records an {@link ActionEffectDefinition} played during a standalone referendum so its
     * referendum-tally and referendum-resolved callbacks execute when this referendum resolves.
     *
     * @param defId        action effect definition ID, must not be null
     * @param subjectId    optional subject minion UUID
     * @param sourceCardId optional source card UUID
     * @param cardId       optional card catalog ID
     */
    public void recordStandaloneEffect(String defId, UUID subjectId, UUID sourceCardId, String cardId) {
        if (defId == null || defId.isBlank()) {
            return;
        }
        String token = defId.trim() + "|"
                + (subjectId != null ? subjectId : "") + "|"
                + (sourceCardId != null ? sourceCardId : "") + "|"
                + (cardId != null ? cardId : "");
        String existing = optionalString(Attributes.STANDALONE_REFERENDUM_EFFECTS).orElse("");
        set(Attributes.STANDALONE_REFERENDUM_EFFECTS, existing.isBlank() ? token : existing + ";" + token);
    }

    /**
     * Parses recorded standalone referendum effect entries.
     *
     * @return list of 4-element arrays {@code [defId, subjectUuidOrEmpty, sourceCardUuidOrEmpty, cardIdOrEmpty]}
     */
    public List<String[]> standaloneEffectEntries() {
        String raw = optionalString(Attributes.STANDALONE_REFERENDUM_EFFECTS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<String[]> result = new ArrayList<>();
        for (String entry : raw.split(";")) {
            if (!entry.isBlank()) {
                String[] parts = entry.split("\\|", -1);
                if (parts.length >= 1 && !parts[0].isBlank()) {
                    result.add(new String[]{
                            parts[0].trim(),
                            parts.length > 1 ? parts[1].trim() : "",
                            parts.length > 2 ? parts[2].trim() : "",
                            parts.length > 3 ? parts[3].trim() : ""
                    });
                }
            }
        }
        return result;
    }

    private int standaloneVoteBonus(UUID minionId) {
        String raw = optionalString(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS).orElse("");
        if (raw.isBlank() || minionId == null) {
            return 0;
        }
        String prefix = minionId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    return Integer.parseInt(trimmed.substring(prefix.length()));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private int actionEffectVoteBonus(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        int bonus = standaloneVoteBonus(minionId);
        Optional<ActionView> actionOpt = action();
        if (actionOpt.isEmpty()) {
            return bonus;
        }
        ActionView hostAction = actionOpt.get();
        for (ActionEffectView effect : hostAction.attachedEffects()) {
            Optional<UUID> targetMinion = effect.optionalId(Attributes.TARGET_MINION).or(effect::subjectId);
            if (!Optional.of(minionId).equals(targetMinion)) {
                continue;
            }
            bonus += effect.optionalInteger(Attributes.VOTES, 0);
            for (AttributeEffect attrEffect : effect.providedAttributeEffects(hostAction)) {
                if (Attributes.VOTES.equals(attrEffect.attribute())
                        && attrEffect.appliesTo(Attributes.VOTES, effect, hostAction)) {
                    Value<String> altered = attrEffect.alter(Value.of(String.valueOf(bonus), "Votes"));
                    bonus = Conversions.toInteger(altered.value());
                }
            }
        }
        return bonus;
    }

    /**
     * Records a {@link Attributes#VOTES_AGAINST}-only vote bonus for {@code minionId} during a
     * standalone referendum (e.g., {@code Loyalist} {@code 101130} during a Blood Hunt).
     *
     * @param minionId beneficiary minion UUID
     * @param delta    against-only vote delta to add
     */
    public void addStandaloneAgainstOnlyVoteBonus(UUID minionId, int delta) {
        if (minionId == null || delta == 0) {
            return;
        }
        Map<String, Integer> map = new LinkedHashMap<>();
        String raw = optionalString(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                int eq = entry.indexOf('=');
                if (eq > 0) {
                    try {
                        map.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                    } catch (NumberFormatException ignored) {
                        // ignore malformed entries
                    }
                }
            }
        }
        map.merge("against:" + minionId, delta, Integer::sum);
        String encoded = map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS, encoded);
    }

    private int standaloneAgainstOnlyVoteBonus(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        String raw = optionalString(Attributes.STANDALONE_REFERENDUM_VOTE_BONUS).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String prefix = "against:" + minionId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    return Integer.parseInt(trimmed.substring(prefix.length()));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private void trimMinionVoteEntries(List<VoteEntry> votes, UUID minionId, int amountToTrim) {
        int remaining = amountToTrim;
        for (int i = votes.size() - 1; i >= 0 && remaining > 0; i--) {
            VoteEntry e = votes.get(i);
            if (e.kind() == VoteKind.MINION && minionId.equals(e.sourceId())) {
                if (e.amount() <= remaining) {
                    remaining -= e.amount();
                    votes.remove(i);
                } else {
                    votes.set(i, new VoteEntry(e.kind(), e.sourceId(), e.playerId(), e.side(), e.amount() - remaining));
                    remaining = 0;
                }
            }
        }
    }

    private int castAgainstOnlyVotes(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        String raw = optionalString(Attributes.REFERENDUM_CAST_AGAINST_ONLY_VOTES).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String prefix = minionId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    return Integer.parseInt(trimmed.substring(prefix.length()));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private void recordCastAgainstOnlyVotes(UUID minionId, int amount) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String raw = optionalString(Attributes.REFERENDUM_CAST_AGAINST_ONLY_VOTES).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                int eq = entry.indexOf('=');
                if (eq > 0) {
                    try {
                        map.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                    } catch (NumberFormatException ignored) {
                        // ignore malformed entries
                    }
                }
            }
        }
        if (amount <= 0) {
            map.remove(minionId.toString());
        } else {
            map.put(minionId.toString(), amount);
        }
        String encoded = map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.REFERENDUM_CAST_AGAINST_ONLY_VOTES, encoded.isEmpty() ? null : encoded);
    }

    /**
     * Records gross pool burned from {@code playerId} during this referendum's passed resolution
     * (used by {@code Poison Pill} {@code 101406} per {@code [ANK 20180813]}).
     *
     * @param playerId affected Methuselah UUID
     * @param amount   positive pool burned
     */
    public void recordReferendumGrossPoolLoss(UUID playerId, int amount) {
        if (playerId == null || amount <= 0) {
            return;
        }
        Map<String, Integer> map = new LinkedHashMap<>();
        String raw = optionalString(Attributes.REFERENDUM_GROSS_POOL_LOSS).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                int eq = entry.indexOf('=');
                if (eq > 0) {
                    try {
                        map.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                    } catch (NumberFormatException ignored) {
                        // ignore malformed entries
                    }
                }
            }
        }
        map.merge(playerId.toString(), amount, Integer::sum);
        String encoded = map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        set(Attributes.REFERENDUM_GROSS_POOL_LOSS, encoded);
    }

    /**
     * Returns the gross pool burned from {@code playerId} during this referendum's passed resolution.
     *
     * @param playerId Methuselah UUID
     * @return non-negative gross pool loss recorded during {@code resolvePassed}
     */
    public int referendumGrossPoolLoss(UUID playerId) {
        if (playerId == null) {
            return 0;
        }
        String raw = optionalString(Attributes.REFERENDUM_GROSS_POOL_LOSS).orElse("");
        if (raw.isBlank()) {
            return 0;
        }
        String prefix = playerId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                try {
                    return Integer.parseInt(trimmed.substring(prefix.length()));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private int actionEffectAgainstOnlyVoteBonus(UUID minionId) {
        if (minionId == null) {
            return 0;
        }
        Optional<ActionView> actionOpt = action();
        if (actionOpt.isEmpty()) {
            return standaloneAgainstOnlyVoteBonus(minionId);
        }
        ActionView hostAction = actionOpt.get();
        int bonus = 0;
        for (ActionEffectView effect : hostAction.attachedEffects()) {
            Optional<UUID> targetMinion = effect.optionalId(Attributes.TARGET_MINION).or(effect::subjectId);
            if (!Optional.of(minionId).equals(targetMinion)) {
                continue;
            }
            bonus += effect.optionalInteger(Attributes.VOTES_AGAINST, 0);
            for (AttributeEffect attrEffect : effect.providedAttributeEffects(hostAction)) {
                if (Attributes.VOTES_AGAINST.equals(attrEffect.attribute())
                        && attrEffect.appliesTo(Attributes.VOTES_AGAINST, effect, hostAction)) {
                    Value<String> altered = attrEffect.alter(Value.of(String.valueOf(bonus), "VotesAgainst"));
                    bonus = Conversions.toInteger(altered.value());
                }
            }
        }
        return bonus;
    }

    /**
     * Returns {@code true} if this referendum is a blood hunt referendum.
     *
     * @return {@code true} for blood hunt referendums
     */
    public boolean isBloodHunt() {
        return optionalBoolean(Attributes.BLOOD_HUNT, false);
    }

    /**
     * Marks whether this referendum is a blood hunt referendum.
     *
     * @param bloodHunt {@code true} if blood hunt referendum
     */
    public void setBloodHunt(boolean bloodHunt) {
        set(Attributes.BLOOD_HUNT, bloodHunt);
    }

    /**
     * Returns {@code true} if {@code vampireId} has been forced to abstain in this referendum.
     *
     * @param vampireId the vampire entity UUID
     * @return {@code true} if forced to abstain
     */
    public boolean isForcedToAbstain(UUID vampireId) {
        if (vampireId == null) {
            return false;
        }
        String raw = optionalString(Attributes.ABSTAINING_VAMPIRES).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        String target = vampireId.toString();
        for (String token : raw.split(",")) {
            if (target.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Marks {@code vampireId} as forced to abstain in this referendum.
     *
     * @param vampireId the vampire entity UUID, must not be null
     */
    public void forceAbstain(UUID vampireId) {
        forceAbstain(vampireId, null);
    }

    /**
     * Marks {@code vampireId} as forced to abstain in this referendum and records the optional reason.
     *
     * @param vampireId the vampire entity UUID, must not be null
     * @param reason    optional card or effect name that forced the abstention
     */
    public void forceAbstain(UUID vampireId, String reason) {
        Objects.requireNonNull(vampireId, "vampireId is null");
        if (reason != null && !reason.isBlank()) {
            recordForcedVoteReason(vampireId, reason);
        }
        // Per [LSJ 20100311], forcing a vampire to abstain also cancels already-cast votes and ballots.
        cancelMinionVotesAndAbstain(vampireId, reason);
        if (isForcedToAbstain(vampireId)) {
            return;
        }
        String existing = optionalString(Attributes.ABSTAINING_VAMPIRES).orElse("");
        set(Attributes.ABSTAINING_VAMPIRES, existing.isBlank() ? vampireId.toString() : existing + "," + vampireId);
    }

    /**
     * Returns {@code true} if {@code vampireId} has already used {@code abilityId} during this
     * referendum's polling step.
     *
     * @param vampireId the vampire entity UUID
     * @param abilityId the ability identifier
     * @return {@code true} if already used
     */
    public boolean hasUsedPollingAbility(UUID vampireId, String abilityId) {
        if (vampireId == null || abilityId == null || abilityId.isBlank()) {
            return false;
        }
        String token = vampireId + ":" + abilityId.trim();
        String raw = optionalString(Attributes.POLLING_ABILITY_USED_BY).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String entry : raw.split(",")) {
            if (token.equals(entry.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Records that {@code vampireId} has used {@code abilityId} during this referendum's polling step.
     *
     * @param vampireId the vampire entity UUID, must not be null
     * @param abilityId the ability identifier, must not be blank
     */
    public void markPollingAbilityUsed(UUID vampireId, String abilityId) {
        Objects.requireNonNull(vampireId, "vampireId is null");
        if (abilityId == null || abilityId.isBlank() || hasUsedPollingAbility(vampireId, abilityId)) {
            return;
        }
        String token = vampireId + ":" + abilityId.trim();
        String existing = optionalString(Attributes.POLLING_ABILITY_USED_BY).orElse("");
        set(Attributes.POLLING_ABILITY_USED_BY, existing.isBlank() ? token : existing + "," + token);
    }

    /**
     * Returns the Methuselah UUID forced to choose votes/ballots for {@code vampireId} in this
     * referendum, if overridden (e.g. Mustafa, The Heir).
     *
     * @param vampireId the vampire entity UUID
     * @return optional overriding player UUID
     */
    public Optional<UUID> forcedVoteController(UUID vampireId) {
        if (vampireId == null) {
            return Optional.empty();
        }
        String raw = optionalString(Attributes.FORCED_VOTE_CONTROLLERS).orElse("");
        if (raw.isBlank()) {
            return Optional.empty();
        }
        String prefix = vampireId + "=";
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.startsWith(prefix)) {
                return Optional.ofNullable(Conversions.toId(trimmed.substring(prefix.length())));
            }
        }
        return Optional.empty();
    }

    /**
     * Overrides the Methuselah who chooses how {@code vampireId} casts votes and ballots in this
     * referendum.
     *
     * @param vampireId          the vampire entity UUID, must not be null
     * @param controllerPlayerId the Methuselah UUID who chooses votes/ballots, must not be null
     */
    public void setForcedVoteController(UUID vampireId, UUID controllerPlayerId) {
        setForcedVoteController(vampireId, controllerPlayerId, null);
    }

    /**
     * Overrides the Methuselah who chooses how {@code vampireId} casts votes and ballots in this
     * referendum and records the optional reason.
     *
     * @param vampireId          the vampire entity UUID, must not be null
     * @param controllerPlayerId the Methuselah UUID who chooses votes/ballots, must not be null
     * @param reason             optional card or effect name that forced the vote controller
     */
    public void setForcedVoteController(UUID vampireId, UUID controllerPlayerId, String reason) {
        Objects.requireNonNull(vampireId, "vampireId is null");
        Objects.requireNonNull(controllerPlayerId, "controllerPlayerId is null");
        String prefix = vampireId + "=";
        List<String> updated = new ArrayList<>();
        String raw = optionalString(Attributes.FORCED_VOTE_CONTROLLERS).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(",")) {
                String trimmed = entry.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith(prefix)) {
                    updated.add(trimmed);
                }
            }
        }
        updated.add(prefix + controllerPlayerId);
        set(Attributes.FORCED_VOTE_CONTROLLERS, String.join(",", updated));
        if (reason != null && !reason.isBlank()) {
            recordForcedVoteReason(vampireId, reason);
        }
    }

    /**
     * Records a human-readable reason (such as a card or ability name) explaining why
     * {@code minionId}'s vote or abstention was forced in this referendum.
     *
     * @param minionId the affected minion UUID, must not be null
     * @param reason   human-readable card or effect name, ignored if null or blank
     */
    public void recordForcedVoteReason(UUID minionId, String reason) {
        Objects.requireNonNull(minionId, "minionId is null");
        if (reason == null || reason.isBlank()) {
            return;
        }
        String sanitized = reason.trim().replace(";", ",").replace("=", ":");
        String prefix = minionId + "=";
        List<String> updated = new ArrayList<>();
        String raw = optionalString(Attributes.FORCED_VOTE_REASONS).orElse("");
        if (!raw.isBlank()) {
            for (String entry : raw.split(";")) {
                String trimmed = entry.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith(prefix)) {
                    updated.add(trimmed);
                }
            }
        }
        updated.add(prefix + sanitized);
        set(Attributes.FORCED_VOTE_REASONS, String.join(";", updated));
    }

    /**
     * Returns an unmodifiable map of minion UUIDs to human-readable reasons explaining why their
     * vote or abstention was forced in this referendum.
     *
     * @return map of minion UUID to forced-vote reason
     */
    public Map<UUID, String> forcedVoteReasons() {
        String raw = optionalString(Attributes.FORCED_VOTE_REASONS).orElse("");
        if (raw.isBlank()) {
            return Map.of();
        }
        Map<UUID, String> reasons = new LinkedHashMap<>();
        for (String entry : raw.split(";")) {
            String trimmed = entry.trim();
            int eq = trimmed.indexOf('=');
            if (eq > 0 && eq < trimmed.length() - 1) {
                UUID id = Conversions.toId(trimmed.substring(0, eq));
                String reason = trimmed.substring(eq + 1).trim();
                if (id != null && !reason.isEmpty()) {
                    reasons.put(id, reason);
                }
            }
        }
        return Collections.unmodifiableMap(reasons);
    }

    /**
     * Returns {@code true} if {@code vampireId} has already cast any votes or ballots in this
     * referendum.
     *
     * @param vampireId the vampire entity UUID
     * @return {@code true} if the vampire has already voted
     */
    public boolean hasVampireVoted(UUID vampireId) {
        if (vampireId == null) {
            return false;
        }
        for (VoteEntry entry : parseCastVotes()) {
            if (vampireId.equals(entry.sourceId())) {
                return true;
            }
        }
        for (BallotEntry entry : parseCastBallots()) {
            if (vampireId.equals(entry.minionId())) {
                return true;
            }
        }
        return false;
    }

    private List<VoteEntry> parseCastVotes() {
        String raw = optionalString(Attributes.CAST_VOTES).orElse(null);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<VoteEntry> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(":");
            if (parts.length == 5) {
                VoteKind kind = VoteKind.valueOf(parts[0]);
                UUID sourceId = Conversions.toId(parts[1]);
                UUID playerId = Conversions.toId(parts[2]);
                VoteSide side = VoteSide.valueOf(parts[3]);
                int amount = Conversions.toInteger(parts[4]);
                result.add(new VoteEntry(kind, sourceId, playerId, side, amount));
            }
        }
        return Collections.unmodifiableList(result);
    }

    private void writeCastVotes(List<VoteEntry> entries) {
        boolean ignoreMagajiFor = optionalBoolean(Attributes.IGNORE_MAGAJI_FOR_VOTES, false);
        int forTotal = 0;
        int againstTotal = 0;
        for (VoteEntry entry : entries) {
            if (entry.side() == VoteSide.FOR) {
                if (ignoreMagajiFor && entry.kind() == VoteKind.MINION
                        && game() != null && game().hasView(entry.sourceId())
                        && CardRequirements.vampireWithTitle(Title.MAGAJI).test(game(), game().getView(entry.sourceId()))) {
                    continue;
                }
                forTotal += entry.amount();
            } else {
                againstTotal += entry.amount();
            }
        }
        if (entries.isEmpty()) {
            set(Attributes.CAST_VOTES, (String) null);
        } else {
            set(Attributes.CAST_VOTES, String.join(",", entries.stream().map(VoteEntry::encode).toList()));
        }
        set(Attributes.VOTES_FOR, forTotal);
        set(Attributes.VOTES_AGAINST, againstTotal);
    }

    private List<BallotEntry> parseCastBallots() {
        String raw = optionalString(Attributes.CAST_BALLOTS).orElse(null);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<BallotEntry> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split(":");
            if (parts.length == 3) {
                UUID minionId = Conversions.toId(parts[0]);
                UUID playerId = Conversions.toId(parts[1]);
                VoteSide side = VoteSide.valueOf(parts[2]);
                result.add(new BallotEntry(minionId, playerId, side));
            }
        }
        return Collections.unmodifiableList(result);
    }

    private void writeCastBallots(List<BallotEntry> entries) {
        boolean ignoreMagajiFor = optionalBoolean(Attributes.IGNORE_MAGAJI_FOR_VOTES, false);
        int forTotal = 0;
        int againstTotal = 0;
        for (BallotEntry entry : entries) {
            if (entry.side() == VoteSide.FOR) {
                if (ignoreMagajiFor
                        && game() != null && game().hasView(entry.minionId())
                        && CardRequirements.vampireWithTitle(Title.MAGAJI).test(game(), game().getView(entry.minionId()))) {
                    continue;
                }
                forTotal++;
            } else {
                againstTotal++;
            }
        }
        if (entries.isEmpty()) {
            set(Attributes.CAST_BALLOTS, (String) null);
        } else {
            set(Attributes.CAST_BALLOTS, String.join(",", entries.stream().map(BallotEntry::encode).toList()));
        }
        set(Attributes.BALLOTS_FOR, forTotal);
        set(Attributes.BALLOTS_AGAINST, againstTotal);
    }

    private List<UUID> activePlayersClockwiseFrom(UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && visited.add(cursor)) {
            Optional<PlayerView> playerOpt = findPlayerView(game(), cursor);
            if (playerOpt.isEmpty()) {
                break;
            }
            PlayerView player = playerOpt.get();
            if (!player.isOusted()) {
                result.add(cursor);
            }
            cursor = player.optionalId(Attributes.PREY).orElse(null);
        }
        game().views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted() && !result.contains(p.id()))
                .map(View::id)
                .forEach(result::add);
        return result;
    }

    private void requireNoOpenGameActionOrCancelWindow(TraceContext context) {
        context.require(() -> game().view().currentWindow() != GameWindow.CANCEL_WINDOW,
                "Cannot advance referendum while cancel window is open");
        context.require(() -> game().view().currentGameAction().isEmpty(),
                "Cannot advance referendum while a game action is on the stack");
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null) {
            return Optional.empty();
        }
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<PlayerView> findPlayerView(Game game, UUID id) {
        return findView(game, id)
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast);
    }

    private static Optional<ActionView> findActionView(Game game, UUID id) {
        return findView(game, id)
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast);
    }

    private static List<String> parseCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return Collections.unmodifiableList(values);
    }

    private static List<UUID> parseUuidCsv(String raw) {
        List<String> tokens = parseCsv(raw);
        if (tokens.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>(tokens.size());
        for (String token : tokens) {
            ids.add(Conversions.toId(token));
        }
        return Collections.unmodifiableList(ids);
    }

    private void setUuidCsv(String attribute, List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            set(attribute, (String) null);
        } else {
            set(attribute, String.join(",", ids.stream().map(UUID::toString).toList()));
        }
    }

    private ReferendumDefinition resolveDefinition() {
        String refDefId = mandatoryString(Attributes.REFERENDUM_DEFINITION_ID);
        TraceContext context = TraceContext.of(this, "resolveDefinition")
                .argument("referendumDefinitionId", refDefId);
        if (refDefId.isBlank()) {
            throw context.noSuchElement("ReferendumDefinitionId attribute is blank").build();
        }
        try {
            return game().referendumDefinitions().byId(refDefId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("ReferendumDefinition '${referendumDefinitionId}' not found")
                    .cause(e)
                    .build();
        }
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.definition = resolveDefinition();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.REFERENDUM);
    }

    /**
     * Fluent builder for constructing and registering {@link ReferendumView} entities.
     */
    public static final class Builder {
        private Game game;
        private UUID id;
        private String referendumDefinitionId;
        private UUID callingPlayerId;
        private UUID callingMinionId;
        private UUID actionId;
        private UUID sourceCardId;
        private String cardId;
        private final List<String> argumentOrder = new ArrayList<>();
        private final Map<String, String> attributes = new java.util.HashMap<>();

        /**
         * Constructs a new builder for {@link ReferendumView}.
         */
        public Builder() {
        }

        /**
         * Sets the target game instance.
         *
         * @param game the game, must not be null
         * @return this builder
         * @throws NullPointerException if {@code game} is null
         */
        public Builder game(Game game) {
            this.game = Objects.requireNonNull(game, "Game is null");
            return this;
        }

        /**
         * Sets an explicit UUID for the referendum entity.
         *
         * @param id the entity UUID
         * @return this builder
         */
        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        /**
         * Sets the mandatory {@link ReferendumDefinition} identifier.
         *
         * @param referendumDefinitionId the referendum definition ID
         * @return this builder
         */
        public Builder referendumDefinitionId(String referendumDefinitionId) {
            this.referendumDefinitionId = referendumDefinitionId;
            return this;
        }

        /**
         * Sets the mandatory UUID of the calling Methuselah.
         *
         * @param callingPlayerId the calling player UUID
         * @return this builder
         */
        public Builder callingPlayerId(UUID callingPlayerId) {
            this.callingPlayerId = callingPlayerId;
            return this;
        }

        /**
         * Sets the optional UUID of the calling minion.
         *
         * @param callingMinionId the calling minion UUID
         * @return this builder
         */
        public Builder callingMinionId(UUID callingMinionId) {
            this.callingMinionId = callingMinionId;
            return this;
        }

        /**
         * Sets the optional parent {@link ActionView} UUID.
         *
         * @param actionId the parent action entity UUID
         * @return this builder
         */
        public Builder actionId(UUID actionId) {
            this.actionId = actionId;
            return this;
        }

        /**
         * Sets the optional physical source card entity UUID.
         *
         * @param sourceCardId the source card UUID
         * @return this builder
         */
        public Builder sourceCardId(UUID sourceCardId) {
            this.sourceCardId = sourceCardId;
            return this;
        }

        /**
         * Sets the optional static card identifier backing this referendum.
         *
         * @param cardId the static card ID
         * @return this builder
         */
        public Builder cardId(String cardId) {
            this.cardId = cardId;
            return this;
        }

        /**
         * Records a gathered referendum term name and serialized value on the constructed entity.
         *
         * @param name  the term attribute name, must not be null
         * @param value the term attribute value, must not be null
         * @return this builder
         * @throws NullPointerException if {@code name} or {@code value} is null
         */
        public Builder argument(String name, Object value) {
            Objects.requireNonNull(name, "Argument name is null");
            Objects.requireNonNull(value, "Argument value is null");
            if (!argumentOrder.contains(name)) {
                argumentOrder.add(name);
            }
            attributes.put(name, value.toString());
            return this;
        }

        /**
         * Builds, registers, and reconciles the {@link ReferendumView} entity in the game.
         *
         * @return the registered referendum view
         * @throws IllegalStateException          if {@code game} is null
         * @throws EngineNoSuchElementException   if {@code referendumDefinitionId}, {@code callingPlayerId},
         *                                        or the calling player entity cannot be found
         * @throws EngineInvalidArgumentException if {@code callingPlayerId} does not reference a player
         */
        public ReferendumView build() {
            if (game == null) {
                throw new IllegalStateException("Game is null");
            }
            TraceContext context = TraceContext.of(game, "ReferendumView.Builder.build")
                    .argument("referendumDefinitionId", referendumDefinitionId)
                    .argument("callingPlayerId", callingPlayerId);
            if (referendumDefinitionId == null || referendumDefinitionId.isBlank()) {
                throw context.noSuchElement("ReferendumDefinition is missing").build();
            }
            try {
                game.referendumDefinitions().byId(referendumDefinitionId);
            } catch (NoSuchElementException e) {
                throw context.noSuchElement("ReferendumDefinition '${referendumDefinitionId}' not found")
                        .cause(e)
                        .build();
            }
            if (callingPlayerId == null) {
                throw context.noSuchElement("Calling player ID is missing for ReferendumView").build();
            }
            game.getView(callingPlayerId, PlayerView.class);

            UUID entityId = id != null ? id : UUID.randomUUID();
            Entity.Builder entityBuilder = Entity.builder()
                    .id(entityId)
                    .type(EntityType.REFERENDUM)
                    .attributes(attributes)
                    .attribute(Attributes.OWNER, game.id())
                    .attribute(Attributes.CONTROLLER, game.id())
                    .attribute(Attributes.REFERENDUM_DEFINITION_ID, referendumDefinitionId)
                    .attribute(Attributes.CALLING_PLAYER, callingPlayerId)
                    .attribute(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING)
                    .attribute(Attributes.CONSECUTIVE_PASSES, 0)
                    .attribute(Attributes.VOTES_FOR, 0)
                    .attribute(Attributes.VOTES_AGAINST, 0)
                    .attribute(Attributes.BALLOTS_FOR, 0)
                    .attribute(Attributes.BALLOTS_AGAINST, 0)
                    .attribute(Attributes.PASSED_BY, 0)
                    .attribute(Attributes.EDGE_BURNED, false);

            if (callingMinionId != null) {
                entityBuilder.attribute(Attributes.CALLING_MINION, callingMinionId);
            }
            if (actionId != null) {
                entityBuilder.attribute(Attributes.ACTION, actionId);
            }
            if (sourceCardId != null) {
                entityBuilder.attribute(Attributes.SOURCE_CARD, sourceCardId);
            }
            if (cardId != null) {
                entityBuilder.attribute(Attributes.CARD_ID, cardId);
            }
            if (!argumentOrder.isEmpty()) {
                entityBuilder.attribute(Attributes.ARGUMENTS, String.join(",", argumentOrder));
            }

            Entity entity = entityBuilder.build();
            game.registerEntity(entity);

            ReferendumView view = game.getView(entityId, ReferendumView.class);
            view.reconcile();
            return view;
        }
    }
}
