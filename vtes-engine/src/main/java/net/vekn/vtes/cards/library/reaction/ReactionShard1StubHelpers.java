package net.vekn.vtes.cards.library.reaction;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Helper implementations and card-owned follow-up prompts for Reaction Shard 1
 * ({@link ReactionCardsAtoK}, cards A–K) keeping {@code ReactionCardsAtoK} compact and below 300 KB.
 */
public final class ReactionShard1StubHelpers {

    /**
     * Follow-up action ID for {@code Coterie Tactics} ({@code 100432}) choosing which of the two
     * co-blocking vampires remains the blocking vampire when the block succeeds.
     */
    public static final String COTERIE_TACTICS_CHOOSE_BLOCKER = "100432:choose_blocker";

    /**
     * Follow-up action ID for {@code Detect Authority [ani]} ({@code 100532}) letting the acting
     * Methuselah choose between burning 2 blood or letting the action fail.
     */
    public static final String DETECT_AUTHORITY_BURN_OR_FAIL = "100532:burn_or_fail";

    /**
     * Follow-up action ID for {@code Familial Bond} ({@code 100699}) letting the acting minion
     * choose to make the action fail when the Laibon's block attempt fails.
     */
    public static final String FAMILIAL_BOND_FAIL_CHOICE = "100699:fail_choice";

    /**
     * Follow-up action ID for {@code Familial Bond} ({@code 100699}) letting the reacting Laibon's
     * controller optionally lock after resolution to enter combat with the acting minion.
     */
    public static final String FAMILIAL_BOND_OPT_IN_COMBAT = "100699:opt_in_combat";

    /**
     * Follow-up action ID for {@code Hide the Heart [val]} ({@code 100920}) letting the acting
     * Methuselah choose between burning 1 blood or letting the action fail.
     */
    public static final String HIDE_THE_HEART_BURN_OR_FAIL = "100920:burn_or_fail";

    /**
     * Follow-up action ID for {@code Internal Recursion [tem]} ({@code 100998}) choosing the range
     * for the first round of the resulting combat before Determine Range.
     */
    public static final String INTERNAL_RECURSION_CHOOSE_RANGE = "100998:choose_range";

    private ReactionShard1StubHelpers() {
    }

    /**
     * Tests whether {@code subject} is eligible to play {@code Coterie Tactics} ({@code 100432})
     * right now (enforcing normal block-declaration eligibility on both vampires or allowing play
     * when {@code subject} is already attempting to block per {@code [ANK 20181122-2]}).
     *
     * @param game    the current game instance
     * @param subject the reacting vampire
     * @return {@code true} if {@code subject} has at least one eligible co-blocking partner
     */
    public static boolean canPlayCoterieTactics(Game game, View subject) {
        if (game == null || subject == null || !isReadyToReact().test(game, subject)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || action.optionalId(Attributes.COTERIE_PARTNER_MINION).isPresent()) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null
                || !Optional.of(ctrlId).equals(action.impulsePlayerId())
                || ctrlId.equals(action.actingPlayerId())) {
            return false;
        }
        boolean alreadyBlocking = action.state() == ActionState.BLOCK_ATTEMPT
                && Optional.of(subject.id()).equals(action.blockingMinionId());
        if (!alreadyBlocking) {
            if (action.state() != ActionState.SELECT_BLOCKERS
                    || action.blockingMinionId().isPresent()
                    || action.hasDeclinedBlocks(ctrlId)
                    || !canMinionJoinCoterieBlock(game, action, subject)) {
                return false;
            }
            boolean hasOpportunity = Optional.of(ctrlId).equals(action.currentBlockingPlayerId())
                    || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(subject));
            if (!hasOpportunity) {
                return false;
            }
        }
        return !eligibleCoteriePartners(game, subject).isEmpty();
    }

    /**
     * Returns all ready, unlocked, uncontested same-sect vampires controlled by {@code subject}'s
     * controller that can legally co-block the current action alongside {@code subject}.
     *
     * @param game    the current game instance
     * @param subject the reacting vampire
     * @return eligible partner vampire views
     */
    public static List<View> eligibleCoteriePartners(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return List.of();
        }
        Sect sect = subject.enumValue(Attributes.SECT, Sect.class, null).value();
        if (sect == null) {
            return List.of();
        }
        UUID ctrlId = subject.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> sect == v.enumValue(Attributes.SECT, Sect.class, null).value())
                .filter(v -> canMinionJoinCoterieBlock(game, action, v))
                .toList();
    }

    private static boolean canMinionJoinCoterieBlock(Game game, ActionView action, View candidate) {
        if (action.hasAttemptedBlock(candidate.id())
                || action.isBlockingForbidden(candidate)
                || !action.canMinionPayBlockAttemptCosts(candidate)) {
            return false;
        }
        return !(StandardGameActions.CARD_PROPAGANDA.equals(action.optionalCardId().orElse(null))
                && isTitled().test(game, candidate));
    }

    /**
     * Handles {@code Coterie Tactics} pre-combat block resolution: locks both co-blocking vampires,
     * records both in {@link Attributes#COTERIE_BLOCKERS} ({@code [LSJ 20090309]}), and opens the
     * follow-up prompt allowing their controller to choose which vampire becomes the blocking
     * vampire for combat.
     *
     * @param game   the current game instance
     * @param action the blocked action view
     * @param eff    the attached {@code Coterie Tactics} effect view
     */
    public static void handleCoterieTacticsBlockedBeforeCombat(Game game, ActionView action, ActionEffectView eff) {
        UUID subjectId = eff.subjectId().orElse(null);
        UUID partnerId = eff.optionalId(Attributes.COTERIE_PARTNER_MINION).orElse(null);
        action.set(Attributes.COTERIE_PARTNER_MINION, (UUID) null);
        if (subjectId == null || partnerId == null) {
            return;
        }
        UUID blockerId = action.blockingMinionId().orElse(null);
        if (!subjectId.equals(blockerId) && !partnerId.equals(blockerId)) {
            return;
        }
        View subject = game.hasView(subjectId) ? game.getView(subjectId) : null;
        View partner = game.hasView(partnerId) ? game.getView(partnerId) : null;
        if (subject != null) {
            subject.set(Attributes.LOCKED, true);
            action.recordCoterieBlocker(subjectId);
        }
        if (partner != null) {
            partner.set(Attributes.LOCKED, true);
            action.recordCoterieBlocker(partnerId);
        }
        if (subject != null && partner != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && partner.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            UUID ctrlId = eff.effectPlayerId().orElse(subject.controllerId());
            StandardGameActions.openFollowUpPrompt(
                    game,
                    COTERIE_TACTICS_CHOOSE_BLOCKER,
                    ctrlId,
                    subjectId,
                    null,
                    Map.of(Attributes.COTERIE_PARTNER_MINION, partnerId.toString()));
        }
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Coterie Tactics} ({@code 100432}) allowing
     * the defending Methuselah to choose which of the two locked vampires becomes the blocker.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder coterieTacticsChooseBlockerAction() {
        return GameActionDefinitionBuilder.create(COTERIE_TACTICS_CHOOSE_BLOCKER)
                .name("Coterie Tactics: Choose Blocking Vampire")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose which vampire becomes the blocking vampire")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            List<UUID> out = new ArrayList<>(2);
                            av.subjectId().ifPresent(out::add);
                            av.optionalId(Attributes.COTERIE_PARTNER_MINION).ifPresent(pid -> {
                                if (!out.contains(pid)) {
                                    out.add(pid);
                                }
                            });
                            return out;
                        })
                        .build())
                .evaluate((game, av) -> {
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    game.view().currentAction().ifPresent(action -> {
                        if (chosenId != null && game.hasView(chosenId)) {
                            action.set(Attributes.BLOCKING_MINION, chosenId);
                        }
                        if (action.state() == ActionState.RESOLVING) {
                            game.queue().pushFirst(Events.resolveAction(action.id()));
                        }
                    });
                });
    }

    /**
     * Handles {@code Detect Authority [ani]} ({@code 100532}) and {@code Hide the Heart [val]}
     * ({@code 100920}): if the acting minion is a vampire with at least {@code bloodToBurn} blood,
     * prompts the acting Methuselah to either burn the blood or let the action fail; otherwise the
     * action fails immediately via {@link ActionView#failFromEffect()}.
     *
     * @param game           the current game instance
     * @param action         the ongoing action
     * @param promptActionId card-owned follow-up action ID
     * @param bloodToBurn    blood required to keep the action from failing
     */
    public static void triggerBurnOrFailChoice(
            Game game, ActionView action, String promptActionId, int bloodToBurn) {
        View actor = action.actingMinion();
        if (actor == null
                || !isVampire().test(game, actor)
                || actor.optionalInteger(Attributes.BLOOD, 0) < bloodToBurn) {
            action.failFromEffect();
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game, promptActionId, action.actingPlayerId(), actor.id(), null, Map.of());
    }

    /**
     * Builds a card-owned follow-up prompt letting the acting Methuselah choose between burning
     * {@code bloodToBurn} blood or letting the ongoing action fail via {@link ActionView#failFromEffect()}.
     *
     * @param actionId    card-owned follow-up action ID
     * @param title       display name for the prompt
     * @param bloodToBurn blood amount to burn to prevent failure
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnOrFailPromptAction(
            String actionId, String title, int bloodToBurn) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(title)
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn " + bloodToBurn + " blood or let the action fail")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("BURN", "Burn " + bloodToBurn + " blood"),
                                new ArgumentPromptSpec.OptionItem("FAIL", "Let the action fail")))
                        .build())
                .evaluate((game, av) -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null) {
                        return;
                    }
                    String choice = av.optionalString(Attributes.OPTION).orElse("FAIL");
                    View actor = action.actingMinion();
                    if ("BURN".equals(choice)
                            && actor != null
                            && isVampire().test(game, actor)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= bloodToBurn) {
                        StandardGameActions.payBlood(actor, bloodToBurn);
                    } else {
                        action.failFromEffect();
                    }
                });
    }

    /**
     * Invoked from {@link ActionView} when a block attempt fails: if {@code blockerId} played
     * {@code Familial Bond} ({@code 100699}) during that failed block attempt, opens the acting
     * Methuselah's follow-up prompt to optionally make the action fail.
     *
     * @param game      the current game instance
     * @param action    the ongoing action
     * @param blockerId UUID of the minion whose block attempt just failed
     */
    public static void maybePromptFamilialBondOnBlockFailed(Game game, ActionView action, UUID blockerId) {
        if (game == null || action == null || blockerId == null) {
            return;
        }
        int currentAttempt = action.blockAttempt();
        boolean hasFamilialBond = action.attachedEffects().stream()
                .anyMatch(e -> "100699".equals(e.optionalCardId().orElse(null))
                        && Optional.of(blockerId).equals(e.subjectId())
                        && e.blockAttempt() == currentAttempt
                        && !e.optionalBoolean("familialFailPrompted", false));
        if (!hasFamilialBond) {
            return;
        }
        action.attachedEffects().stream()
                .filter(e -> "100699".equals(e.optionalCardId().orElse(null))
                        && Optional.of(blockerId).equals(e.subjectId())
                        && e.blockAttempt() == currentAttempt)
                .forEach(e -> e.set("familialFailPrompted", true));
        StandardGameActions.openFollowUpPrompt(
                game,
                FAMILIAL_BOND_FAIL_CHOICE,
                action.actingPlayerId(),
                action.actingMinionId(),
                null,
                Map.of());
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Familial Bond} ({@code 100699}) letting
     * the acting Methuselah choose to make the action fail when the block attempt fails.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder familialBondFailChoiceAction() {
        return GameActionDefinitionBuilder.create(FAMILIAL_BOND_FAIL_CHOICE)
                .name("Familial Bond: Choose Whether Action Fails")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to make the action fail after Familial Bond's block failed")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("CONTINUE", "Continue the action"),
                                new ArgumentPromptSpec.OptionItem("FAIL", "Make the action fail")))
                        .build())
                .evaluate((game, av) -> {
                    if ("FAIL".equals(av.optionalString(Attributes.OPTION).orElse("CONTINUE"))) {
                        game.view().currentAction().ifPresent(ActionView::failFromEffect);
                    }
                });
    }

    /**
     * Opens the optional post-resolution combat prompt for {@code Familial Bond} ({@code 100699})
     * when the action succeeds and both the reacting Laibon (ready and unlocked) and acting minion
     * (ready and uncontested) are eligible and no combat is already queued.
     *
     * @param game   the current game instance
     * @param action the resolving successful action
     * @param eff    the attached {@code Familial Bond} effect view
     */
    public static void maybePromptFamilialBondOptInCombat(Game game, ActionView action, ActionEffectView eff) {
        View reactor = eff.subject().orElse(null);
        View actor = action.actingMinion();
        if (reactor == null || actor == null
                || !isReadyAndUnlocked().test(game, reactor)
                || !isReady().test(game, actor)
                || game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()) {
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game,
                FAMILIAL_BOND_OPT_IN_COMBAT,
                reactor.controllerId(),
                reactor.id(),
                null,
                Map.of(Attributes.TARGET_MINION, actor.id().toString()));
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Familial Bond} ({@code 100699}) allowing
     * the reacting Laibon to optionally lock and enter combat with the acting minion after action
     * resolution.
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder familialBondOptInCombatAction() {
        return GameActionDefinitionBuilder.create(FAMILIAL_BOND_OPT_IN_COMBAT)
                .name("Familial Bond: Optional Lock to Enter Combat")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock this Laibon to enter combat with the acting minion")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("ENTER_COMBAT", "Lock and enter combat"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    if (!"ENTER_COMBAT".equals(av.optionalString(Attributes.OPTION).orElse("DECLINE"))) {
                        return;
                    }
                    View reactor = av.subject().orElse(null);
                    View actor = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (reactor != null && actor != null
                            && isReadyAndUnlocked().test(game, reactor)
                            && isReady().test(game, actor)
                            && game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isEmpty()) {
                        reactor.set(Attributes.LOCKED, true);
                        LibraryCardSupport.queueStandaloneCombat(game, reactor.id(), actor.id());
                        if (game.view().currentAction().isEmpty()) {
                            StandardGameActions.launchQueuedCombatIfPresent(game);
                        }
                    }
                });
    }

    /**
     * Queues {@code Fast Reaction} ({@code 100705}) combat cleanly after the current
     * {@link CombatStep#END_OF_COMBAT} finishes so the first combat finalizes properly, the parent
     * {@link ActionView} is never stranded, and post-combat continuation effects like
     * {@code Form of Mist} are cleared per {@code [LSJ 19980109] [RTR 20020501]}.
     *
     * @param game      the current game instance
     * @param av        the committed {@code Fast Reaction} game action view
     * @param id        card ID ({@code "100705"})
     * @param withPress {@code true} for superior {@code [AUS]}
     */
    public static void queueFastReactionCombat(Game game, GameActionView av, String id, boolean withPress) {
        View reactor = av.subject().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (reactor == null || combat == null) {
            return;
        }
        UUID actingId = combat.actingMinionId();
        reactor.set(Attributes.LOCKED, true);
        // [LSJ 19980109] [RTR 20020501]: Effects that end combat and continue the action are lost.
        combat.set(Attributes.CONTINUE_ACTION_AFTER_COMBAT, (String) null);
        combat.set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, (String) null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, reactor.id());
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, actingId);
        combat.parentActionId().ifPresent(pid -> game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, pid));
        game.view().set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);
        LibraryCardSupport.enqueueCombatEffectForNextCombat(game, actingId, id + ":no_strike_r1");
        if (withPress) {
            LibraryCardSupport.enqueueCombatEffectForNextCombat(game, reactor.id(), id + ":press");
        }
    }

    /**
     * Tests whether the active referendum's calling action requires a titled vampire (for
     * {@code Confusion of the Eye [OBF]} {@code 100406}).
     *
     * @param game   the current game instance
     * @param action the active political action view
     * @return {@code true} if the referendum requires a titled vampire to call it
     */
    public static boolean referendumRequiresTitledVampire(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        Card sourceCard = action.sourceCard()
                .flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(id -> game.cards() != null ? game.cards().byId(id) : null))
                .orElse(null);
        if (sourceCard != null) {
            String cardTitle = sourceCard.get(Card.TITLE);
            if (cardTitle != null && !cardTitle.isBlank()) {
                return true;
            }
        }
        View actor = action.actingMinion();
        if (actor == null || !isTitled().test(game, actor)) {
            return false;
        }
        Optional<GameActionDefinition> defOpt = game.gameActionDefinitions()
                .findById(action.actionDefinitionId());
        if (defOpt.isEmpty()) {
            return false;
        }
        String previousTitle = actor.get(Attributes.TITLE);
        String previousAlias = actor.get(Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS);
        String previousCountsAs = actor.get(Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS);
        actor.set(Attributes.TITLE, (String) null);
        actor.set(Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS, (String) null);
        actor.set(Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS, (String) null);
        try {
            return !defOpt.get().isAssignable(game, actor);
        } finally {
            actor.set(Attributes.TITLE, previousTitle);
            actor.set(Attributes.MEETS_ALL_SECT_AND_TITLE_REQUIREMENTS, previousAlias);
            actor.set(Attributes.COUNTS_AS_TITLE_FOR_REQUIREMENTS, previousCountsAs);
        }
    }

    /**
     * Builds the card-owned follow-up prompt for {@code Internal Recursion [tem]} ({@code 100998})
     * letting the blocking vampire set round-1 range via {@link CombatView#setRangeBeforeDetermine}
     * ({@code [RTR 19970630] [ANK 20180720] [PIB 20120214]}).
     *
     * @return configured follow-up {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder internalRecursionChooseRangeAction() {
        return GameActionDefinitionBuilder.create(INTERNAL_RECURSION_CHOOSE_RANGE)
                .name("Internal Recursion [tem]: Set Round 1 Range")
                .use()
                .assignable(isMinion())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose the range for the first round of combat")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("CLOSE", "Set range to Close"),
                                new ArgumentPromptSpec.OptionItem("LONG", "Set range to Long")))
                        .build())
                .evaluate((game, av) -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    UUID subjectId = av.subjectId().orElse(null);
                    if (combat == null || subjectId == null || combat.round() != 1) {
                        return;
                    }
                    CombatRange range = "LONG".equals(av.optionalString(Attributes.OPTION).orElse("CLOSE"))
                            ? CombatRange.LONG
                            : CombatRange.CLOSE;
                    combat.setRangeBeforeDetermine(subjectId, range, null);
                });
    }

    /**
     * Applies {@code Gestalt} ({@code 100815}) attach logic: burns 1 blood from each chosen ready
     * same-circle Blood Brother, sets the intercept amount, and at superior {@code [SAN]} grants
     * their disciplines while snapshotting each discipline's original level exactly once (preventing
     * discipline leaks on overlapping upgrades).
     *
     * @param game     the current game instance
     * @param eff      the attached {@code Gestalt} effect view
     * @param superior {@code true} for superior {@code [SAN]}
     */
    public static void applyGestaltOnAttach(Game game, ActionEffectView eff, boolean superior) {
        View subject = eff.subject().orElse(null);
        if (subject == null) {
            return;
        }
        String rawIds = eff.optionalString(Attributes.TARGET_MINIONS).orElse("");
        List<View> chosen = new ArrayList<>();
        for (String token : rawIds.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed);
                if (game.hasView(id)) {
                    View v = game.getView(id);
                    if (v.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        chosen.add(v);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // ignore invalid token
            }
        }
        eff.set(Attributes.AMOUNT, chosen.size());
        if (chosen.isEmpty()) {
            return;
        }
        for (View bb : chosen) {
            StandardGameActions.payBlood(bb, 1);
        }
        if (superior) {
            Map<String, String> originalLevels = new LinkedHashMap<>();
            for (View bb : chosen) {
                if (bb.id().equals(subject.id())) {
                    continue;
                }
                for (String disc : Disciplines.ALL) {
                    DisciplineLevel bbLvl = CardRequirements.effectiveDisciplineLevel(bb, disc);
                    DisciplineLevel curLvl = CardRequirements.effectiveDisciplineLevel(subject, disc);
                    if (bbLvl != null && bbLvl != DisciplineLevel.NONE
                            && (curLvl == null || bbLvl.ordinal() > curLvl.ordinal())) {
                        originalLevels.putIfAbsent(disc, curLvl != null ? curLvl.name() : "NONE");
                        subject.set(disc, bbLvl);
                    }
                }
            }
            if (!originalLevels.isEmpty()) {
                String encoded = originalLevels.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue())
                        .collect(java.util.stream.Collectors.joining(","));
                eff.set(Attributes.OPTION, encoded);
            }
        }
    }

    /**
     * Resolves {@code Final Loosening [aus]} ({@code 100730}) blood-gain replacement before the
     * action resolves (when the acting vampire would gain 1 or more blood, e.g., hunt or
     * blood-gaining action, both the acting vampire and reacting Anarch gain 1 blood instead).
     *
     * @param game   the current game instance
     * @param action the ongoing action
     * @param eff    the attached {@code Final Loosening [aus]} effect view
     */
    public static void applyFinalLooseningAus(Game game, ActionView action, ActionEffectView eff) {
        UUID subjectId = eff.subjectId().orElse(null);
        if (subjectId == null) {
            return;
        }
        action.set(Attributes.FINAL_LOOSENING_REPLACEMENT_SUBJECT, subjectId);
        if (action.actionKind() == ActionKind.HUNT) {
            action.set(Attributes.PREVENT_HUNT_BLOOD_GAIN, true);
        }
    }

    /**
     * Completes {@code Final Loosening [aus]} ({@code 100730}) blood-gain replacement when the
     * action succeeds: grants 1 blood to the acting vampire and 1 blood to the reacting Anarch.
     *
     * @param game   the current game instance
     * @param action the resolved successful action
     * @param eff    the attached {@code Final Loosening [aus]} effect view
     */
    public static void resolveFinalLooseningAusOnSuccess(Game game, ActionView action, ActionEffectView eff) {
        View actor = action.actingMinion();
        View reactor = eff.subject().orElse(null);
        if (actor != null && actor.isInPlay() && isVampire().test(game, actor)) {
            StandardGameActions.gainBloodCapped(actor, 1);
        }
        if (reactor != null && reactor.isInPlay() && isVampire().test(game, reactor)) {
            StandardGameActions.gainBloodCapped(reactor, 1);
        }
    }

    /**
     * Returns an {@link ActionModifier} for {@code Immaculate Vitae} ({@code 100957}): while
     * attached to a vampire, that host vampire cannot block the reacting vampire recorded in
     * {@link Attributes#IMMACULATE_VITAE_REACTOR}.
     *
     * @return blocking-prohibition {@link ActionModifier}
     */
    public static ActionModifier immaculateVitaeActionModifier() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (source == null || actor == null || candidateBlocker == null) {
                    return false;
                }
                return Optional.of(candidateBlocker.id()).equals(source.attachedToId())
                        && Optional.of(actor.id()).equals(source.optionalId(Attributes.IMMACULATE_VITAE_REACTOR));
            }
        };
    }

    /**
     * Inflicts preventable normal environmental damage onto {@code target} outside combat (e.g.,
     * {@code Final Loosening [for]} {@code 100730}), honoring source immunity and free passive
     * environmental damage prevention from attached armor/equipment before applying remaining damage.
     *
     * @param game       the current game instance
     * @param sourceCard optional card inflicting the damage
     * @param target     target minion view
     * @param amount     environmental damage amount
     */
    public static void applyPreventableEnvironmentalDamage(Game game, View sourceCard, View target, int amount) {
        if (game == null || target == null || amount <= 0) {
            return;
        }
        if (sourceCard != null
                && net.vekn.vtes.effects.CombatModifier.isImmuneToSourceDamage(game, target, sourceCard)) {
            return;
        }
        int remaining = amount;
        for (View att : target.attachedViews()) {
            if (!att.isInPlay() || att.isContested()) {
                continue;
            }
            Optional<Card> attCard = att.optionalCard();
            if (attCard.isEmpty()) {
                continue;
            }
            for (var cDef : attCard.get().definedCombatEffectDefinitions()) {
                for (var spec : cDef.preventionSpecs()) {
                    if (spec.bloodCost() == 0
                            && spec.allowedTypes().contains(DamageType.NORMAL)
                            && spec.allowedSources().contains(DamageSourceKind.CARD)) {
                        remaining = Math.max(0, remaining - spec.amount());
                    }
                }
            }
            if (remaining > 0
                    && attCard.get().providedGameActionIds().stream().anyMatch(gid -> gid.endsWith(":prevent_damage"))) {
                remaining = Math.max(0, remaining - 1);
            }
            if (remaining <= 0) {
                return;
            }
        }
        net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(
                game, sourceCard, target, remaining, false);
    }

    /**
     * Attaches {@code Immaculate Vitae} ({@code 100957}) immediately to the acting vampire and
     * records the reacting vampire's UUID in {@link Attributes#IMMACULATE_VITAE_REACTOR}.
     *
     * @param game   the current game instance
     * @param action the ongoing hunt action
     * @param eff    the attached {@code Immaculate Vitae} effect view
     */
    public static void attachImmaculateVitaeOnAttach(Game game, ActionView action, ActionEffectView eff) {
        View actor = action.actingMinion();
        if (actor == null) {
            return;
        }
        UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
        LibraryCardSupport.attachEffectCardTo(game, eff, actor, ctrlId);
        eff.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(card -> eff.subjectId()
                        .ifPresent(sid -> card.set(Attributes.IMMACULATE_VITAE_REACTOR, sid)));
    }
}
