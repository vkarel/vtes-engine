package net.vekn.vtes.cards.library.reaction;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Helper implementations and card-owned follow-up prompts for Reaction Shard 2
 * ({@link ReactionCardsLtoZ}, cards L–Z) keeping {@code ReactionCardsLtoZ} compact and below 300 KB.
 */
public final class ReactionShard2StubHelpers {

    /**
     * Follow-up action ID for {@code Loyalist} ({@code 101130}) letting the reacting Methuselah
     * choose how much blood (0–2) to move from a failing Sabbat acting vampire.
     */
    public static final String LOYALIST_MOVE_BLOOD = "101130:move_blood";

    /**
     * Follow-up action ID for {@code Revelation of Despair [SER]} ({@code 101623}) letting the
     * reacting Methuselah optionally burn corruption counters to steal the acting minion.
     */
    public static final String REVELATION_OF_DESPAIR_STEAL = "101623:steal_choice";

    /**
     * Follow-up action ID for {@code Savannah Runner [CEL]} ({@code 101683}) letting the reacting
     * Methuselah choose whether to lock the reacting Laibon or an unlocked Aye on them.
     */
    public static final String SAVANNAH_RUNNER_CHOOSE_LOCK = "101683:choose_lock";

    /**
     * Follow-up action ID for {@code Scobax [STR]} ({@code 101691}) letting the acting Methuselah
     * choose between burning 1 blood or life or letting the action fail.
     */
    public static final String SCOBAX_BURN_OR_FAIL = "101691:burn_or_fail";

    /**
     * Action-scoped once-per-action ability ID for {@code Speak with Spirits [SPI]} ({@code 101840})
     * allowing the reacting vampire to burn 1 blood for +1 intercept.
     */
    public static final String SPEAK_WITH_SPIRITS_INTERCEPT = "101840:burn_intercept";

    /**
     * Action effect ID backing {@link #SPEAK_WITH_SPIRITS_INTERCEPT}.
     */
    public static final String SPEAK_WITH_SPIRITS_INTERCEPT_EFF = "101840:burn_intercept_eff";

    /**
     * Follow-up action ID for {@code Winged Second} ({@code 102186}) letting the reacting
     * Methuselah choose to decline, make a hand strike, or strike with an equipped melee weapon.
     */
    public static final String WINGED_SECOND_CHOOSE_STRIKE = "102186:choose_strike";

    /**
     * Pre-built {@link ActionEffectDefinition} for {@code Speak with Spirits [SPI]}'s
     * once-per-action burn-1-blood-for-+1-intercept ability.
     */
    public static final ActionEffectDefinition SPEAK_WITH_SPIRITS_INTERCEPT_EFFECT =
            ActionEffectDefinition.reaction()
                    .id(SPEAK_WITH_SPIRITS_INTERCEPT_EFF)
                    .delta(Attributes.INTERCEPT, 1, "+1 intercept from Speak with Spirits")
                    .onAttach((game, action, effect) -> effect.subject().ifPresent(s -> {
                        StandardGameActions.payBlood(s, 1);
                        action.attachedEffects().stream()
                                .filter(e -> "101840".equals(e.optionalCardId().orElse(null))
                                        && Optional.of(s.id()).equals(e.subjectId())
                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                        && !e.optionalBoolean(Attributes.SPEAK_WITH_SPIRITS_USED, false))
                                .findFirst()
                                .ifPresent(e -> e.set(Attributes.SPEAK_WITH_SPIRITS_USED, true));
                    }))
                    .build();

    private static final String AYE_CARD_ID = "100121";

    private static final Set<String> BLEED_RETARGET_CHOSEN_PLAYER_CARDS = Set.of(
            "100518", // Deflection
            "101126", // Lost in Translation
            "101256", // Murmur of the False Will
            "101578", // Redirection
            "101949", // Telepathic Misdirection
            "102218"  // Bait and Switch
    );

    private static final Set<String> BLEED_RETARGET_PREDATORS_PREDATOR_CARDS = Set.of(
            "100534", // Determine
            "101259"  // My Enemy's Enemy
    );

    private ReactionShard2StubHelpers() {
    }

    /**
     * Predicate verifying that the active referendum is not automatically passing and that
     * {@code subject} is neither currently voting {@link VoteSide#FOR} nor forced to vote
     * {@link VoteSide#FOR} ({@code [LSJ 20031115]} — used by {@code Loyalist},
     * {@code Protected District}, and {@code Wrong and Crosswise}).
     *
     * @return usability predicate for against-only vote gain cards
     */
    public static BiPredicate<Game, View> notVotingForReferendum() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ReferendumView ref = game.view().currentReferendum().orElse(null);
            if (ref == null || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                return false;
            }
            if (ref.primaryVoteSideOfMinion(subject.id()) == VoteSide.FOR) {
                return false;
            }
            return ref.forcedVoteSide(subject.id()).orElse(null) != VoteSide.FOR;
        };
    }

    /**
     * Immediately forces {@code subjectId}'s votes and ballots to {@link VoteSide#AGAINST} in the
     * active referendum per {@code [LSJ 20031119]}.
     *
     * @param game      the current game instance
     * @param subjectId reacting minion UUID
     */
    public static void forceSubjectAgainstReferendum(Game game, UUID subjectId) {
        if (game == null || subjectId == null) {
            return;
        }
        game.view().currentReferendum()
                .ifPresent(ref -> ref.forceMinionVotesAndBallots(subjectId, VoteSide.AGAINST));
    }

    /**
     * Handles {@code Loyalist} ({@code 101130}) referendum failure: when the acting vampire is a
     * Sabbat vampire still in play with at least 1 blood and the reacting vampire is still in play,
     * opens the interactive 0–2 blood-transfer choice prompt.
     *
     * @param game the current game instance
     * @param ref  the resolved referendum view
     * @param eff  the attached {@code Loyalist} effect view
     */
    public static void maybePromptLoyalistMoveBlood(Game game, ReferendumView ref, ActionEffectView eff) {
        if (ref.outcome().filter(o -> o == ReferendumOutcome.FAILED).isEmpty()) {
            return;
        }
        View actor = ref.action().map(ActionView::actingMinion)
                .or(() -> ref.callingMinion())
                .orElse(null);
        View reactor = eff.subjectId()
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (actor == null || reactor == null || !actor.isInPlay() || !reactor.isInPlay()
                || !vampireOfSect(Sect.SABBAT).test(game, actor)) {
            return;
        }
        int maxMove = Math.min(2, actor.optionalInteger(Attributes.BLOOD, 0));
        if (maxMove <= 0) {
            return;
        }
        UUID ctrlId = eff.effectPlayerId().orElse(reactor.controllerId());
        StandardGameActions.openFollowUpPrompt(
                game,
                LOYALIST_MOVE_BLOOD,
                ctrlId,
                reactor.id(),
                null,
                Map.of(Attributes.TARGET_MINION, actor.id().toString()));
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Loyalist} ({@code 101130}) letting the
     * reacting Methuselah choose 0–2 blood to move from the Sabbat acting vampire to this vampire.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder loyalistMoveBloodAction() {
        return GameActionDefinitionBuilder.create(LOYALIST_MOVE_BLOOD)
                .name("Loyalist: Move Blood")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood to move from the acting vampire to this vampire")
                        .min(0)
                        .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(av.game()::hasView)
                                .map(av.game()::getView)
                                .map(a -> Math.min(2, Math.max(0, a.optionalInteger(Attributes.BLOOD, 0))))
                                .orElse(0))
                        .unit("blood")
                        .build())
                .evaluate((game, av) -> {
                    int chosen = Math.max(0, Math.min(2, av.optionalInteger(Attributes.AMOUNT, 0)));
                    if (chosen <= 0) {
                        return;
                    }
                    View reactor = av.subject().orElse(null);
                    View actor = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (actor != null && reactor != null && actor.isInPlay() && reactor.isInPlay()) {
                        int move = Math.min(chosen, actor.optionalInteger(Attributes.BLOOD, 0));
                        if (move > 0) {
                            StandardGameActions.payBlood(actor, move);
                            StandardGameActions.gainBloodCapped(reactor, move);
                        }
                    }
                });
    }

    /**
     * Tests whether {@code minion} is a Wraith ally (for {@code Nest of Eagles} {@code 101274}).
     *
     * @param game   the current game instance
     * @param minion candidate minion view
     * @return {@code true} if {@code minion} is a Wraith ally
     */
    public static boolean isWraith(Game game, View minion) {
        if (game == null || minion == null || !isAlly().test(game, minion)) {
            return false;
        }
        return minion.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return sub != null && sub.toLowerCase(Locale.ROOT).contains("wraith");
                })
                .orElse(false);
    }

    /**
     * Tests whether {@code subject}'s controller controls at least one other ready, locked,
     * block-eligible minion for {@code Netwar [chi]} ({@code 101275}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasOtherControlledUnlockBlockMinion() {
        return (game, subject) -> game != null && subject != null && game.views().anyMatch(v ->
                v.isInPlay()
                        && !v.isContested()
                        && !v.id().equals(subject.id())
                        && subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && StandardGameActions.canMinionAttemptUnlockBlock(game, v));
    }

    /**
     * Builds the target selection argument for {@code Netwar [chi]} ({@code 101275}) choosing
     * another ready, locked, block-eligible minion controlled by the reacting player.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument otherControlledUnlockBlockMinionChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose another ready locked minion you control to unlock and attempt to block")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    if (subj == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> v.isInPlay()
                                    && !v.isContested()
                                    && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && StandardGameActions.canMinionAttemptUnlockBlock(av.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Tests whether {@code subject} is legally eligible to attempt to block the current action
     * with {@code Open Dossier} ({@code 101322}), honoring both locked and unlocked vampires,
     * {@code [ANK 20181122-2]} (already attempting to block), {@code [LSJ 20010714-2]} (cannot
     * block), and {@code [ANK 20180623]} (normal prey/predator/target block opportunity).
     *
     * @param game    the current game instance
     * @param subject the reacting vampire
     * @return {@code true} if {@code subject} may legally play {@code Open Dossier}
     */
    public static boolean canAttemptOpenDossierBlock(Game game, View subject) {
        if (game == null || subject == null
                || !isReady().test(game, subject)
                || !canPayBlood(1).test(game, subject)
                || !isChosenForContractOnActingMinion(game, subject)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null
                || !Optional.of(ctrlId).equals(action.impulsePlayerId())
                || ctrlId.equals(action.actingPlayerId())) {
            return false;
        }
        if (action.state() == ActionState.BLOCK_ATTEMPT
                && Optional.of(subject.id()).equals(action.blockingMinionId())) {
            return true;
        }
        if (action.state() != ActionState.SELECT_BLOCKERS
                || action.blockingMinionId().isPresent()
                || action.hasDeclinedBlocks(ctrlId)
                || action.hasAttemptedBlock(subject.id())
                || action.isBlockingForbidden(subject)
                || !action.canMinionPayBlockAttemptCosts(subject)) {
            return false;
        }
        if (StandardGameActions.CARD_PROPAGANDA.equals(action.optionalCardId().orElse(null))
                && isTitled().test(game, subject)) {
            return false;
        }
        return Optional.of(ctrlId).equals(action.currentBlockingPlayerId())
                || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(subject));
    }

    /**
     * Tests whether {@code subject} has been chosen for an active in-play uncontested Contract
     * attached to the acting minion (supporting both {@link Attributes#PRIORITY_CONTRACT_HUNTER}
     * and {@link Attributes#OPTION}).
     *
     * @param game    the current game instance
     * @param subject the reacting vampire
     * @return {@code true} if chosen for a Contract on the acting minion
     */
    public static boolean isChosenForContractOnActingMinion(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        View actor = game.view().currentAction().map(ActionView::actingMinion).orElse(null);
        if (actor == null) {
            return false;
        }
        String sid = subject.id().toString();
        return actor.attachedViews().stream()
                .filter(att -> att.isInPlay() && !att.isContested())
                .filter(att -> att.optionalCard()
                        .map(c -> {
                            String sub = c.get(Card.SUBTYPE);
                            return sub != null && sub.toLowerCase(Locale.ROOT).contains("contract");
                        })
                        .orElse(false))
                .anyMatch(att -> subject.id().equals(att.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER).orElse(null))
                        || sid.equals(att.optionalString(Attributes.OPTION).orElse(null)));
    }

    /**
     * Predicate testing whether at least one ready uncontested vampire younger than {@code subject}
     * exists in play (for {@code Pulling Strings [dom]} {@code 101516}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasReadyYoungerVampire() {
        return (game, subject) -> game != null && subject != null && game.views().anyMatch(v ->
                v.isInPlay()
                        && !v.isContested()
                        && isReady().test(game, v)
                        && LibraryCardSupport.isYoungerVampire(game, v, subject));
    }

    /**
     * Handles {@code Revelation of Despair [SER]} ({@code 101623}): places 1 corruption counter on
     * the acting minion and, if the controller's counters equal or exceed the acting minion's
     * capacity or cost (including 0-cost allies), opens the optional steal choice prompt.
     *
     * @param game   the current game instance
     * @param action the blocked action view
     * @param eff    the attached {@code Revelation of Despair} effect view
     */
    public static void handleRevelationOfDespairSuperior(Game game, ActionView action, ActionEffectView eff) {
        View actor = action.actingMinion();
        if (actor == null) {
            return;
        }
        UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
        StandardGameActions.addCorruptionCounter(actor, ctrlId, 1);
        int total = corruptionCountersFor(actor, ctrlId);
        int threshold = ReactionCardHelpers.capacityOrCostOf(game, actor);
        if (threshold >= 0 && total >= threshold) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    REVELATION_OF_DESPAIR_STEAL,
                    ctrlId,
                    eff.subjectId().orElse(actor.id()),
                    null,
                    Map.of(Attributes.TARGET_MINION, actor.id().toString()));
        }
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Revelation of Despair [SER]} ({@code 101623})
     * letting the reacting Methuselah optionally burn corruption counters to steal the acting minion.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder revelationOfDespairStealAction() {
        return GameActionDefinitionBuilder.create(REVELATION_OF_DESPAIR_STEAL)
                .name("Revelation of Despair: Optional Steal")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn corruption counters on the acting minion to steal them")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and steal minion"),
                                new ArgumentPromptSpec.OptionItem("KEEP", "Keep corruption counters")))
                        .build())
                .evaluate((game, av) -> {
                    if (!"STEAL".equals(av.optionalString(Attributes.OPTION).orElse("KEEP"))) {
                        return;
                    }
                    View actor = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    UUID ctrlId = av.controllerId();
                    if (actor == null || !actor.isInPlay() || ctrlId == null) {
                        return;
                    }
                    int total = corruptionCountersFor(actor, ctrlId);
                    int threshold = ReactionCardHelpers.capacityOrCostOf(game, actor);
                    if (threshold >= 0 && total >= threshold) {
                        clearCorruptionCountersFor(actor, ctrlId);
                        StandardGameActions.transferPermanentControl(game, actor, game.view().player(ctrlId));
                    }
                });
    }

    /**
     * Handles {@code Savannah Runner [CEL]} ({@code 101683}) attach: unlocks the chosen ready
     * Laibon and either locks the only eligible lock source (the reacting Laibon or its sole
     * unlocked Aye) or opens {@link #SAVANNAH_RUNNER_CHOOSE_LOCK} when both the Laibon and at
     * least one Aye (or multiple Ayes) are unlocked.
     *
     * @param game the current game instance
     * @param eff  the attached {@code Savannah Runner} effect view
     */
    public static void applySavannahRunnerSuperior(Game game, ActionEffectView eff) {
        eff.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(target -> target.set(Attributes.LOCKED, false));
        View subj = eff.subject().orElse(null);
        if (subj == null) {
            return;
        }
        List<UUID> lockCandidates = savannahRunnerLockCandidates(game, subj);
        if (lockCandidates.size() == 1) {
            UUID onlyId = lockCandidates.getFirst();
            if (game.hasView(onlyId)) {
                game.getView(onlyId).set(Attributes.LOCKED, true);
            }
        } else if (lockCandidates.size() > 1) {
            UUID ctrlId = eff.effectPlayerId().orElse(subj.controllerId());
            StandardGameActions.openFollowUpPrompt(
                    game,
                    SAVANNAH_RUNNER_CHOOSE_LOCK,
                    ctrlId,
                    subj.id(),
                    null,
                    Map.of());
        }
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Savannah Runner [CEL]} ({@code 101683})
     * letting the reacting Methuselah choose whether to lock the reacting Laibon or an unlocked
     * Aye attached to them.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder savannahRunnerChooseLockAction() {
        return GameActionDefinitionBuilder.create(SAVANNAH_RUNNER_CHOOSE_LOCK)
                .name("Savannah Runner: Choose Laibon or Aye to Lock")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose whether to lock this Laibon or an unlocked Aye on them")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(s -> savannahRunnerLockCandidates(av.game(), s))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(v -> v.set(Attributes.LOCKED, true)));
    }

    private static List<UUID> savannahRunnerLockCandidates(Game game, View subj) {
        List<UUID> out = new ArrayList<>();
        if (!subj.optionalBoolean(Attributes.LOCKED, false)) {
            out.add(subj.id());
        }
        for (View att : subj.attachedViews()) {
            if (att.isInPlay()
                    && !att.isContested()
                    && !att.optionalBoolean(Attributes.LOCKED, false)
                    && AYE_CARD_ID.equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                out.add(att.id());
            }
        }
        return out;
    }

    /**
     * Handles {@code Scobax [STR]} ({@code 101691}): if the acting minion has at least 1 blood or
     * life, prompts the acting Methuselah to choose whether to burn 1 blood/life or let the action
     * fail; otherwise fails the action immediately.
     *
     * @param game   the current game instance
     * @param action the ongoing action view
     */
    public static void triggerScobaxBurnOrFail(Game game, ActionView action) {
        View actor = action.actingMinion();
        int available = actor == null ? 0
                : isVampire().test(game, actor)
                ? actor.optionalInteger(Attributes.BLOOD, 0)
                : actor.optionalInteger(Attributes.LIFE, 0);
        if (actor == null || available < 1) {
            action.failFromEffect();
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game, SCOBAX_BURN_OR_FAIL, action.actingPlayerId(), actor.id(), null, Map.of());
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Scobax [STR]} ({@code 101691}) letting
     * the acting Methuselah choose between burning 1 blood or life or letting the action fail.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder scobaxBurnOrFailAction() {
        return GameActionDefinitionBuilder.create(SCOBAX_BURN_OR_FAIL)
                .name("Scobax: Burn 1 Blood/Life or Action Fails")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether the acting minion burns 1 blood or life or the action fails")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BURN", "Burn 1 blood or life"),
                                new ArgumentPromptSpec.OptionItem("FAIL", "Let the action fail")))
                        .build())
                .evaluate((game, av) -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null) {
                        return;
                    }
                    View actor = action.actingMinion();
                    int available = actor == null ? 0
                            : isVampire().test(game, actor)
                            ? actor.optionalInteger(Attributes.BLOOD, 0)
                            : actor.optionalInteger(Attributes.LIFE, 0);
                    if ("BURN".equals(av.optionalString(Attributes.OPTION).orElse("FAIL"))
                            && actor != null && available >= 1) {
                        LibraryCardSupport.burnBloodOrLife(game, actor, 1);
                    } else {
                        action.failFromEffect();
                    }
                });
    }

    /**
     * Tests whether the active {@link GameWindow#CANCEL_WINDOW} card is a valid target for
     * {@code Scry the Hearthstone [VIS]} ({@code 101701}): an Action or Action Modifier card
     * played from hand requiring {@code [chi]} or {@code [obf]} during an action directed at
     * {@code subject}'s controller (or a card they control).
     *
     * @param game    the current game instance
     * @param subject the reacting vampire
     * @return {@code true} if the parent card can be canceled by {@code Scry the Hearthstone [VIS]}
     */
    public static boolean isScryTheHearthstoneCancelTarget(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        if (!LibraryCardSupport.cancelWindowCardMatches(
                game, subject, false, Set.of("Action", "Action Modifier"), Set.of("chi", "obf"))) {
            return false;
        }
        UUID ctrlId = subject.controllerId();
        if (parent.definition().type() == GameActionType.MODIFIER) {
            return game.view().currentAction()
                    .map(a -> isDirectedAtController().test(game, subject))
                    .orElse(false);
        }
        if (parent.definition().type() == GameActionType.ACTION) {
            if (ctrlId.equals(parent.optionalId(Attributes.TARGET_PLAYER).orElse(null))) {
                return true;
            }
            if (parent.optionalId(Attributes.TARGET_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .map(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .orElse(false)) {
                return true;
            }
            if (parent.optionalId(Attributes.TARGET_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .map(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .orElse(false)) {
                return true;
            }
            // Default prey targeting for directed bleed action cards without explicit TARGET_PLAYER
            return parent.optionalId(Attributes.TARGET_PLAYER).isEmpty()
                    && parent.optionalId(Attributes.TARGET_MINION).isEmpty()
                    && parent.optionalId(Attributes.TARGET_CARD).isEmpty()
                    && game.actionDefinitions().findById(parent.definition().id())
                    .map(def -> def.actionKind() == ActionKind.BLEED
                            && ctrlId.equals(game.view().player(parent.controllerId()).preyId()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Tests whether {@code subject} satisfies assignability for every reaction card played by
     * the current blocking minion during this action (for {@code Shilmulo Deception} {@code 101766}).
     *
     * @param game    the current game instance
     * @param subject the reacting vampire wishing to replace the blocker
     * @return {@code true} if {@code subject} could play every reaction card played by the blocker
     */
    public static boolean canPlayAllBlockerReactions(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        UUID blockerId = action.blockingMinionId().orElse(null);
        if (blockerId == null) {
            return false;
        }
        Set<String> playedCardIds = new LinkedHashSet<>();
        for (ActionEffectView eff : action.attachedEffects()) {
            if (eff.effectKind() == GameActionType.REACTION
                    && Optional.of(blockerId).equals(eff.subjectId())) {
                eff.optionalCardId().ifPresent(playedCardIds::add);
            }
        }
        String cancelledRaw = action.optionalString(Attributes.CANCELLED_PLAYED_CARDS).orElse("");
        if (!cancelledRaw.isBlank()) {
            String prefix = GameActionType.REACTION.name() + ":" + blockerId + ":";
            for (String token : cancelledRaw.split(",")) {
                String trimmed = token.trim();
                if (trimmed.startsWith(prefix)) {
                    playedCardIds.add(trimmed.substring(prefix.length()));
                }
            }
        }
        for (String cardId : playedCardIds) {
            Card card = game.cards().byId(cardId);
            if (card == null) {
                continue;
            }
            boolean playable = card.gameActionIds().stream()
                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .filter(def -> def.type() == GameActionType.REACTION)
                    .anyMatch(def -> def.isAssignable(game, subject));
            if (!playable) {
                return false;
            }
        }
        return true;
    }

    /**
     * Builds the once-per-action {@link GameActionDefinition} for
     * {@code Speak with Spirits [SPI]} ({@code 101840}) allowing the reacting vampire to burn
     * 1 blood for +1 intercept during the action.
     *
     * @return configured {@link GameActionDefinition}
     */
    public static GameActionDefinition speakWithSpiritsInterceptAction() {
        return GameActionDefinitionBuilder.create(SPEAK_WITH_SPIRITS_INTERCEPT)
                .name("Speak with Spirits: Burn 1 Blood for +1 Intercept")
                .reaction(SPEAK_WITH_SPIRITS_INTERCEPT_EFFECT)
                .assignable(isVampire())
                .usable(allOf(
                        isReadyToReact(),
                        hasRawBlood(1),
                        canGainIntercept(),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "101840".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())
                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                                && !e.optionalBoolean(Attributes.SPEAK_WITH_SPIRITS_USED, false)))
                                .orElse(false)))
                .build();
    }

    /**
     * Builds the {@link ActionModifier} for {@code Tainted Vitae} ({@code 101926}): while in play,
     * uncontested, and unsuppressed on the hunting vampire, requires 1 additional blood from the
     * attached vampire to announce a bleed action (if not canceled as played) directed at
     * {@code Tainted Vitae}'s controller.
     *
     * @return announcement blood-cost {@link ActionModifier}
     */
    public static ActionModifier taintedVitaeActionModifier() {
        return new ActionModifier() {
            @Override
            public int announcementBloodCost(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source == null || action == null || actingMinion == null
                        || !source.isInPlay()
                        || source.isContested()
                        || CombatModifier.isPermanentSuppressed(game, source)
                        || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                boolean isHost = source.attachedToId().map(actingMinion.id()::equals).orElse(false);
                boolean targetsController = Objects.equals(
                        source.controllerId(), action.targetPlayerId().orElse(null));
                return (isHost && targetsController) ? 1 : 0;
            }
        };
    }

    /**
     * Tests whether the active {@link GameWindow#CANCEL_WINDOW} card is a bleed-retargeting card
     * played from hand by a non-Laibon that would retarget the current bleed action to
     * {@code subject}'s controller (for {@code Terra Incognita} {@code 101959}).
     *
     * @param game    the current game instance
     * @param subject the reacting Laibon
     * @return {@code true} if the parent card can be canceled by {@code Terra Incognita}
     */
    public static boolean isTerraIncognitaRetargetTarget(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null
                || parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()
                || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || action.actionKind() != ActionKind.BLEED) {
            return false;
        }
        View actor = parent.subject().orElse(null);
        if (actor != null && hasSect(Sect.LAIBON).test(game, actor)) {
            return false;
        }
        String cardId = LibraryCardSupport.cancelWindowCard(parent).map(Card::id).orElse(null);
        if (cardId == null) {
            return false;
        }
        UUID ctrlId = subject.controllerId();
        if (BLEED_RETARGET_CHOSEN_PLAYER_CARDS.contains(cardId)) {
            return ctrlId.equals(parent.optionalId(Attributes.TARGET_PLAYER).orElse(null));
        }
        if (BLEED_RETARGET_PREDATORS_PREDATOR_CARDS.contains(cardId)) {
            PlayerView parentCtrl = game.view().player(parent.controllerId());
            if (parentCtrl == null) {
                return false;
            }
            PlayerView pred = parentCtrl.predator();
            return pred != null && ctrlId.equals(pred.predatorId());
        }
        return false;
    }

    /**
     * Tests whether any attached combat effect in {@code combat} has already ended combat after
     * strike resolution (mirrors {@code CombatView.hasResolvedEndCombatAfterStrike}).
     *
     * @param combat the active combat view
     * @return {@code true} if an end-combat-after-strike effect already fired
     */
    public static boolean hasResolvedEndCombatAfterStrike(CombatView combat) {
        return combat != null && combat.attachedEffects().stream()
                .anyMatch(e -> e.definition().endCombatAfterStrike() && e.usesRemaining() == 0);
    }

    /**
     * Handles {@code Winged Second} ({@code 102186}) strike resolution hook: if the combat did not
     * end early, the second minion is still ready, and the opposing minion did not dodge, opens the
     * interactive strike-choice prompt allowing the second's controller to decline, make a hand
     * strike, or strike with an equipped melee weapon.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Winged Second} combat effect view
     */
    public static void handleWingedSecondStrikeResolve(Game game, CombatView combat, CombatEffectView eff) {
        if (eff.isUsedInCombatRound("winged_second") || hasResolvedEndCombatAfterStrike(combat)) {
            return;
        }
        View second = eff.subject().orElse(null);
        UUID oppId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (second == null || !isReady().test(game, second) || oppId == null || !combat.isCombatant(oppId)) {
            return;
        }
        eff.markUsedInCombatRound("winged_second");
        DeclaredStrike oppStrike = combat.declaredStrike(oppId).orElse(null);
        if (oppStrike != null && oppStrike.kind() == StrikeKind.DODGE) {
            combat.recordCombatLog("EFFECT", second.id(), "Winged Second strike dodged");
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game,
                WINGED_SECOND_CHOOSE_STRIKE,
                second.controllerId(),
                second.id(),
                null,
                Map.of(Attributes.TARGET_MINION, oppId.toString()));
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Winged Second} ({@code 102186}) allowing
     * the second's controller to decline, make a hand strike, or strike with an equipped melee
     * weapon (as if at close range).
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder wingedSecondChooseStrikeAction() {
        return GameActionDefinitionBuilder.create(WINGED_SECOND_CHOOSE_STRIKE)
                .name("Winged Second: Choose Strike")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a strike for Winged Second (or decline)")
                        .options(av -> {
                            List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                            View second = av.subject().orElse(null);
                            int strength = second != null
                                    ? Math.max(1, second.integerValue(Attributes.STRENGTH, 1).value())
                                    : 1;
                            items.add(new ArgumentPromptSpec.OptionItem(
                                    "HAND", "Hand strike (" + strength + " normal damage)"));
                            if (second != null) {
                                for (View weapon : equippedMeleeWeapons(av.game(), second)) {
                                    String wName = weapon.optionalCard().map(Card::name).orElse("Melee Weapon");
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            "WEAPON:" + weapon.id(), "Melee weapon strike with " + wName));
                                }
                            }
                            items.add(new ArgumentPromptSpec.OptionItem("DECLINE", "Decline strike"));
                            return items;
                        })
                        .build())
                .evaluate((game, av) -> {
                    String option = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    if ("DECLINE".equals(option)) {
                        return;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    View second = av.subject().orElse(null);
                    UUID oppId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (combat == null || second == null || !isReady().test(game, second)
                            || oppId == null || !combat.isCombatant(oppId)) {
                        return;
                    }
                    int strength = Math.max(0, second.integerValue(Attributes.STRENGTH, 1).value());
                    int damageAmount;
                    DamageType damageType = DamageType.NORMAL;
                    String sourceCardId = "102186";
                    String logLabel;
                    if (option.startsWith("WEAPON:")) {
                        UUID weaponId;
                        try {
                            weaponId = UUID.fromString(option.substring("WEAPON:".length()));
                        } catch (IllegalArgumentException ignored) {
                            return;
                        }
                        View weapon = equippedMeleeWeapons(game, second).stream()
                                .filter(w -> weaponId.equals(w.id()))
                                .findFirst()
                                .orElse(null);
                        if (weapon == null) {
                            return;
                        }
                        WeaponDefinition wDef = weapon.optionalCard().flatMap(Card::weaponDefinition).orElse(null);
                        StrikeDefinition strike = wDef != null ? wDef.strike() : null;
                        if (strike != null && strike.fixedDamage().isPresent()) {
                            damageAmount = Math.max(0, strike.fixedDamage().getAsInt());
                        } else if (strike != null && strike.bonusDamage().isPresent()) {
                            damageAmount = Math.max(0, strength + strike.bonusDamage().getAsInt());
                        } else {
                            damageAmount = Math.max(1, strength);
                        }
                        if (strike != null && strike.damageType().isPresent()) {
                            damageType = strike.damageType().get();
                        }
                        sourceCardId = weapon.optionalString(Attributes.CARD_ID).orElse("102186");
                        logLabel = weapon.optionalCard().map(Card::name).orElse("melee weapon");
                    } else {
                        damageAmount = Math.max(1, strength);
                        logLabel = "hand strike";
                    }
                    if (damageAmount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(oppId)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(second.id())
                            .sourceCardId(sourceCardId)
                            .damageType(damageType)
                            .initialAmount(damageAmount)
                            .build());
                    combat.recordCombatLog("EFFECT", second.id(),
                            "Winged Second deals " + damageAmount + " "
                                    + damageType.name().toLowerCase(Locale.ROOT) + " damage (" + logLabel + ")");
                    if (combat.step() != CombatStep.DAMAGE_RESOLUTION && combat.hasUnpreventedDamage()) {
                        CombatStep returnStep = combat.step() == CombatStep.RESOLVE_STRIKES
                                ? CombatStep.GAIN_ADDITIONAL_STRIKE
                                : combat.step();
                        combat.set(Attributes.RETURN_COMBAT_STEP, returnStep);
                        combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                        combat.setImpulsePlayer(combat.actingPlayerId());
                        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
                    }
                });
    }

    private static List<View> equippedMeleeWeapons(Game game, View minion) {
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !CombatModifier.isPermanentSuppressed(game, v))
                .filter(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

    private static int corruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return 0;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(prefix)) {
                return Conversions.toInteger(trimmed.substring(prefix.length()));
            }
        }
        return 0;
    }

    private static void clearCorruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        List<String> kept = new ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith(prefix)) {
                kept.add(trimmed);
            }
        }
        minion.set(Attributes.CORRUPTION_COUNTERS, kept.isEmpty() ? null : String.join(",", kept));
    }

    /**
     * Builds a mode of {@code Obedience} ({@code 101309}) for either the blocked window
     * ({@link ActionState#ACTION_BLOCKED}) or the enter-combat-target window
     * ({@link ActionState#BLOCKS_DECLINED} on an {@link ActionKind#ENTER_COMBAT} action).
     * Enforces younger-vampire actor, no slave combat replacement ({@code [ANK 20171212]}),
     * combat actually occurring (no {@code skipsCombatOnBlock}), and immediate action end
     * with Non-Repeatable Action rules ({@code [LSJ 20070709] [RTR 20180719] [ANK 20200207]}).
     *
     * @param superior          {@code true} for {@code [DOM]} (do not unlock actor),
     *                          {@code false} for {@code [dom]} (unlock actor)
     * @param enterCombatTarget {@code true} for {@code BLOCKS_DECLINED} enter-combat target window,
     *                          {@code false} for {@code ACTION_BLOCKED} blocking window
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder obedienceAction(boolean superior, boolean enterCombatTarget) {
        ActionEffectDefinition.Builder effBuilder = ActionEffectDefinition.reaction();
        if (!enterCombatTarget) {
            effBuilder.onlyWhenBlocked();
        }
        effBuilder.onAttach((game, action, eff) -> {
            if (!superior) {
                View actor = action.actingMinion();
                if (actor != null && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                    actor.set(Attributes.LOCKED, false);
                }
            }
            action.endImmediatelyWithNra();
        });
        BiPredicate<Game, View> windowCheck = enterCombatTarget
                ? allOf(
                isReadyToReact(),
                inActionState(ActionState.BLOCKS_DECLINED),
                (game, subject) -> game != null && subject != null && game.view().currentAction()
                        .filter(a -> a.actionKind() == ActionKind.ENTER_COMBAT)
                        .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.TARGET_MINION)))
                        .filter(a -> LibraryCardSupport.isYoungerVampire(game, a.actingMinion(), subject))
                        .isPresent())
                : allOf(
                isReadyToReact(),
                isBlockingMinion(),
                (game, subject) -> game != null && subject != null && game.view().currentAction()
                        .filter(a -> a.optionalId(Attributes.SLAVE_INTERCEPTOR).isEmpty())
                        .filter(a -> !a.definition().skipsCombatOnBlock()
                                && !a.optionalBoolean(Attributes.SKIP_COMBAT_ON_BLOCK, false))
                        .filter(a -> LibraryCardSupport.isYoungerVampire(game, a.actingMinion(), subject))
                        .isPresent());
        return GameActionDefinitionBuilder.create()
                .reaction(effBuilder)
                .assignable(superior ? vampireWithSuperior("dom") : vampireWith("dom"))
                .usable(windowCheck);
    }

    /**
     * Builds the {@link ActionModifier} for attached {@code Undying Thirst} ({@code 102069}):
     * while any diablerizable vampire is in torpor and the attached vampire can legally commit
     * diablerie ({@code [LSJ 20050324-2]}), prohibits all non-diablerie actions — except that an
     * empty vampire may still choose either hunt or diablerie ({@code [LSJ 20081213-2]}).
     *
     * @return configured {@link ActionModifier}
     */
    public static ActionModifier undyingThirstActionModifier() {
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String actionDefId) {
                if (game == null || source == null || actingMinion == null || actionDefId == null) {
                    return Optional.empty();
                }
                if (!source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                    return Optional.empty();
                }
                if (!ActionModifier.hasActiveUndyingThirstRestriction(game, actingMinion)) {
                    return Optional.empty();
                }
                net.vekn.vtes.effects.definitions.ActionDefinition aDef = game.actionDefinitions()
                        .findById(actionDefId).orElse(null);
                if (aDef != null && aDef.actionKind() == ActionKind.DIABLERIE) {
                    return Optional.empty();
                }
                if (actingMinion.optionalInteger(Attributes.BLOOD, 0) <= 0
                        && aDef != null
                        && aDef.actionKind() == ActionKind.HUNT) {
                    return Optional.empty();
                }
                return Optional.of("Undying Thirst restricts this vampire to diablerie while a vampire in torpor can be diablerized");
            }
        };
    }
}
