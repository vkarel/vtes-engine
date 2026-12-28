package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Domain helpers and follow-up decision prompts for action modifiers, reactions, and pre-resolution hooks.
 */
public final class ActionModifierReactionHelpers {
    private ActionModifierReactionHelpers() {
    }

    static ActionView resolveParentAction(Game game, GameActionView followUp) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(followUp, "followUp is null");
        UUID parentId = followUp.mandatoryId(Attributes.ACTION);
        return game.getView(parentId, ActionView.class);
    }

    static UUID parentActionTargetPlayerId(GameActionView followUp) {
        return resolveParentAction(followUp.game(), followUp)
                .targetPlayer()
                .map(View::id)
                .orElse(null);
    }

    static void finishParentFollowUp(Game game, GameActionView followUp) {
        ActionView parent = resolveParentAction(game, followUp);
        parent.set(Attributes.FOLLOWUP_DONE, true);
        game.queue().push(Events.resolveAction(parent.id()));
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
                            ActionView parent = resolveParentAction(actionView.game(), actionView);
                            View blocker = actionView.game().getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                            String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                            List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                            if (parent.canMinionPayBlockAttemptCost(blocker, costSpec)) {
                                items.add(new ArgumentPromptSpec.OptionItem("PAY", "Pay block attempt cost"));
                            }
                            items.add(new ArgumentPromptSpec.OptionItem("WITHDRAW", "Withdraw block attempt"));
                            return items;
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.BLOCK_COST_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView);
                    View blocker = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    String costSpec = actionView.optionalString(Attributes.BLOCK_ATTEMPT_COSTS).orElse("");
                    if ("PAY".equalsIgnoreCase(choice)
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (costSpec == null || costSpec.isBlank()) {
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
                        .description("Choose whether to cancel the block attempt or continue")
                        .options(actionView -> List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL_BLOCK", "Cancel block attempt"),
                                new ArgumentPromptSpec.OptionItem("CONTINUE", "Continue blocking")))
                        .build())
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.DAWN_OPERATION_CHOICE);
                    if ("CANCEL_BLOCK".equalsIgnoreCase(choice)) {
                        resolveParentAction(game, actionView).withdrawBlockForUnpaidCost();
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
                    PlayerView player = game.view().player(actionView.controllerId());
                    payPool(game, player, 1);
                    actionView.cancelParent();
                })
                .build();
    }

    /**
     * Cancel-window game action ID allowing the blocking minion to burn 1 blood/life ({@code [aus]})
     * or 2 blood/life ({@code [AUS]}) to cancel {@code Crocodile's Tongue} ({@code 100450}) as played.
     */
    public static final String CROCODILES_TONGUE_CANCEL = "100450:cancel";

    /**
     * Optional follow-up decision ID for {@code Forced March [CEL][FOR]} ({@code 100761}) allowing
     * the acting vampire to burn 1 blood to unlock after a successful action.
     */
    public static final String FORCED_MARCH_UNLOCK_DECISION = "100761:unlock_decision";

    /**
     * Optional follow-up decision ID for {@code Deadly Secrets [OBF]} ({@code 102376}) allowing the
     * controller to draw 1 card after a successful political action whose referendum passed.
     */
    public static final String DEADLY_SECRETS_DRAW_DECISION = "102376:draw_decision";

    /**
     * Mandatory unlock-phase game action ID resolving {@code Blade Clot} ({@code 100174}) clot counters
     * on controlled minions (vampire chooses torpor vs. burn; ally burns).
     */
    public static final String BLADE_CLOT_RESOLVE = "100174:clot_resolve";

    /**
     * Follow-up retrieval prompt ID for {@code The Art of Memory} ({@code 100097}) after a successful action.
     */
    public static final String ART_OF_MEMORY_RETRIEVE = "100097:retrieve";

    /**
     * Combat effect definition ID granting the temporary {@code Blood Brother Ambush} ({@code 100195})
     * ally its {@code 2R} damage strike.
     */
    public static final String BLOOD_BROTHER_AMBUSH_STRIKE = "100195:strike";

    /**
     * Combat effect definition ID granting the temporary {@code Conscripted Statue [VIS]} ({@code 100412})
     * ally its optional press during combat.
     */
    public static final String CONSCRIPTED_STATUE_PRESS = "100412:press";

    /**
     * Interactive pool-burning bid prompt ID for {@code Business Pressure} ({@code 100274}).
     */
    public static final String BUSINESS_PRESSURE_BID = "100274:bid";

    /**
     * Referendum action ID allowing an older ready unlocked Camarilla vampire to lock and cancel
     * the {@code Emissary} ({@code 100638}) Anarch's votes and ballots.
     */
    public static final String EMISSARY_CANCEL_VOTES = "100638:cancel_votes";

    /**
     * Cancel-window action ID allowing the acting vampire with superior {@code False Resonance [CHI]}
     * ({@code 100697}) to burn 1 blood once this action to cancel an Auspex/Dementation reaction as played.
     */
    public static final String FALSE_RESONANCE_ACTIVATE_CANCEL = "100697:activate_cancel";

    /**
     * Post-combat prompt ID for {@code Follow the Alpha} ({@code 100756}) allowing a controller to play
     * the card from hand and lock another ready unlocked Gangrel antitribu to enter combat with the
     * still-ready opposing minion.
     */
    public static final String FOLLOW_THE_ALPHA_PLAY = "100756:play";

    /**
     * Cancel-window game action allowing the blocking minion's controller to have the blocking
     * minion burn 1 blood/life ({@code [aus]}) or 2 blood/life ({@code [AUS]}) to cancel
     * {@code Crocodile's Tongue} ({@code 100450}) as it is played.
     *
     * @return the {@code 100450:cancel} {@link GameActionDefinition}
     */
    public static GameActionDefinition crocodilesTongueCancel() {
        return GameActionDefinitionBuilder.create(CROCODILES_TONGUE_CANCEL)
                .name("Crocodile's Tongue: Burn Blood/Life to Cancel")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            String gaDefId = game.view().currentGameAction()
                                    .map(ga -> ga.definition().id())
                                    .orElse(null);
                            int cost = "100450_2".equals(gaDefId) ? 2 : ("100450".equals(gaDefId) ? 1 : 0);
                            if (cost <= 0) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return false;
                            }
                            View blocker = action.blockingMinion().orElse(null);
                            if (blocker == null || !subject.id().equals(blocker.controllerId())) {
                                return false;
                            }
                            int available = isVampire().test(game, blocker)
                                    ? blocker.optionalInteger(Attributes.BLOOD, 0)
                                    : blocker.optionalInteger(Attributes.LIFE, 0);
                            return available >= cost;
                        }))
                .evaluate((game, actionView) -> {
                    String parentDefId = actionView.parent() != null
                            ? actionView.parent().definition().id()
                            : null;
                    int cost = "100450_2".equals(parentDefId) ? 2 : 1;
                    game.view().currentAction()
                            .flatMap(ActionView::blockingMinion)
                            .ifPresent(blocker -> net.vekn.vtes.cards.library.LibraryCardSupport
                                    .burnBloodOrLife(game, blocker, cost));
                    actionView.cancelParent();
                })
                .build();
    }

    /**
     * Optional follow-up prompt for {@code Forced March [CEL][FOR]} ({@code 100761}): after a
     * successful action, the acting vampire may burn 1 blood to unlock.
     *
     * @return the {@code 100761:unlock_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition forcedMarchUnlockDecision() {
        return GameActionDefinitionBuilder.create(FORCED_MARCH_UNLOCK_DECISION)
                .name("Forced March: Burn 1 Blood to Unlock")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood to unlock this vampire")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("UNLOCK", "Burn 1 blood to unlock"),
                                new ArgumentPromptSpec.OptionItem("KEEP_LOCKED", "Do not burn blood")))
                        .build())
                .evaluate((game, av) -> {
                    if ("UNLOCK".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        av.subject()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(v -> {
                                    StandardGameActions.payBlood(v, 1);
                                    v.set(Attributes.LOCKED, false);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned 1 blood to unlock");
                                });
                    }
                })
                .build();
    }

    /**
     * Optional follow-up prompt for {@code Deadly Secrets [OBF]} ({@code 102376}): after action
     * resolution of a passed referendum, the controller may draw 1 card.
     *
     * @return the {@code 102376:draw_decision} {@link GameActionDefinition}
     */
    public static GameActionDefinition deadlySecretsDrawDecision() {
        return GameActionDefinitionBuilder.create(DEADLY_SECRETS_DRAW_DECISION)
                .name("Deadly Secrets: Draw 1 Card")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to draw 1 card")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("DRAW", "Draw 1 card"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Do not draw")))
                        .build())
                .evaluate((game, av) -> {
                    if ("DRAW".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, av.controllerId(), 1);
                    }
                })
                .build();
    }

    /**
     * Mandatory unlock-phase game action resolving {@code Blade Clot} ({@code 100174}) clot counters
     * on controlled minions: vampires choose go-to/stay-in torpor or burn ({@code [LSJ 20080612-3]});
     * allies must burn.
     *
     * @return the {@code 100174:clot_resolve} {@link GameActionDefinition}
     */
    public static GameActionDefinition bladeClotResolveAction() {
        return GameActionDefinitionBuilder.create(BLADE_CLOT_RESOLVE)
                .name("Blade Clot: Resolve Clot Counter (Torpor or Burn)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a controlled minion with a clot counter to resolve")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay()
                                        && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && v.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                                        && !v.isUsedThisTurn(BLADE_CLOT_RESOLVE))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether the minion goes to torpor or is burned")
                        .options(av -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(av.game()::hasView)
                                    .map(av.game()::getView)
                                    .orElse(null);
                            if (target != null && isVampire().test(av.game(), target)) {
                                return List.of(
                                        new ArgumentPromptSpec.OptionItem("TORPOR", "Go to / stay in torpor"),
                                        new ArgumentPromptSpec.OptionItem("BURN", "Burn vampire"));
                            }
                            return List.of(new ArgumentPromptSpec.OptionItem("BURN", "Burn ally"));
                        })
                        .build())
                .usable(allOf(
                        isPlayer(),
                        inPhase(net.vekn.vtes.enums.Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        isActivePlayer(),
                        noActiveGameAction(),
                        (game, subject) -> game.views().anyMatch(v -> v.isInPlay()
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0
                                && !v.isUsedThisTurn(BLADE_CLOT_RESOLVE))))
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(target -> {
                            target.markUsedThisTurn(BLADE_CLOT_RESOLVE);
                            String choice = av.optionalString(Attributes.OPTION).orElse("TORPOR");
                            if (!isVampire().test(game, target) || "BURN".equalsIgnoreCase(choice)) {
                                target.burn(Region.ASH_HEAP);
                            } else if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                target.moveTo(Region.TORPOR);
                            }
                            game.reconcile();
                        }))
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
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
                .argument(OptionChoiceArgument.yesNo(
                        Attributes.FEVER_PITCH_CHOICE,
                        "Choose whether to attach Fever Pitch or decline",
                        "Put Fever Pitch on this vampire",
                        "Decline (burn to ash heap)"))
                .evaluate((game, actionView) -> {
                    String choice = actionView.mandatoryString(Attributes.FEVER_PITCH_CHOICE);
                    ActionView parent = resolveParentAction(game, actionView);
                    if (OptionChoiceArgument.isYes(choice)) {
                        View card = game.getView(actionView.mandatoryId(Attributes.SOURCE_CARD));
                        View actor = game.getView(parent.actingMinionId());
                        if (actor.isInPlay() && !actor.isContested()) {
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            card.syncProvidedGameActions();
                            game.view().player(parent.actingPlayerId()).reconcile();
                        }
                    }
                    parent.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().push(Events.resolveAction(parent.id()));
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (effects == null
                || action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)
                || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) < 1) {
            return false;
        }
        View actor = action.actingMinion();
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
        if (sourceCardId == null || !game.hasView(sourceCardId)
                || game.getView(sourceCardId).optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        action.set(Attributes.SPYING_MISSION_DIVERTED, true);
        action.forbidFurtherActionModifiers();
        UUID targetPlayerId = action.effectiveTargetPlayerId().orElse(null);
        View actor = action.actingMinion();
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .map(game::getView)
                .orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.CONTROLLER, actor.controllerId());
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().reconcile();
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        game.view().set(Attributes.LOUP_PLAYED_THIS_TURN, true);
        PlayerView controller = action.actingPlayer();
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .map(game::getView)
                .orElse(null);
        if (card != null) {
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
        Objects.requireNonNull(game, "game is null");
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        boolean isToreador = CardRequirements.hasClan(Clan.TOREADOR).test(game, action.actingMinion());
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        View actor = action.actingMinion();
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .map(game::getView)
                .orElse(null);
        UUID targetPlayerId = action.effectiveTargetPlayerId()
                .filter(pid -> !pid.equals(actor != null ? actor.controllerId() : null))
                .orElse(null);
        if (actor != null && card != null && targetPlayerId != null) {
            card.set(Attributes.CONTROLLER, actor.controllerId());
            card.set(Attributes.TARGET_PLAYER, targetPlayerId);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            card.syncProvidedGameActions();
            action.actingPlayer().reconcile();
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        View actor = action.actingMinion();
        View card = effect.optionalId(Attributes.SOURCE_CARD)
                .map(game::getView)
                .orElse(null);
        if (actor != null && card != null) {
            card.set(Attributes.CONTROLLER, actor.controllerId());
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            action.actingPlayer().reconcile();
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(playerId, "playerId is null");
        game.views()
                .filter(v -> v.isInPlay()
                        && "102281".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && playerId.equals(v.attachedTo()
                        .map(View::controllerId)
                        .orElseGet(() -> v.optionalId(Attributes.CONTROLLER).orElse(null))))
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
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
            game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, action.id());
            game.view().set("queuedCombatAfterAction", true);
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
        Objects.requireNonNull(game, "game is null");
        if (game.view().currentCombatId().isPresent()) {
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
            CombatView combat = CombatView.createStandalone(game, actingId, defendingId);
            attachQueuedCombatEffects(game, combat);
        }
    }

    /**
     * Attaches any combat effect definitions queued in {@link Attributes#QUEUED_COMBAT_EFFECT_IDS}
     * (formatted as comma-separated {@code <targetMinionUuid>:<combatEffectDefId>} entries) to
     * {@code combat} and clears the queue attribute.
     *
     * @param game   the current game instance
     * @param combat the newly launched combat view
     */
    public static void attachQueuedCombatEffects(Game game, CombatView combat) {
        if (game == null || combat == null) {
            return;
        }
        String raw = game.view().optionalString(Attributes.QUEUED_COMBAT_EFFECT_IDS).orElse("");
        game.view().set(Attributes.QUEUED_COMBAT_EFFECT_IDS, (String) null);
        if (raw.isBlank()) {
            return;
        }
        for (String entry : raw.split(",")) {
            int sep = entry.indexOf('|');
            if (sep <= 0 || sep >= entry.length() - 1) {
                continue;
            }
            try {
                UUID targetId = UUID.fromString(entry.substring(0, sep).trim());
                String defId = entry.substring(sep + 1).trim();
                if (!defId.isEmpty()) {
                    net.vekn.vtes.cards.library.LibraryCardSupport.attachCombatEffect(game, combat, defId, targetId);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore malformed entry
            }
        }
    }

    /**
     * Tests whether locked minion {@code candidate} may play an unlock-and-attempt-block reaction
     * right now (either during {@link ActionState#SELECT_BLOCKERS} with no blocker declared, or
     * during {@link ActionState#BLOCK_ATTEMPT} when {@code candidate} is already the declared
     * blocking minion via a wake effect per {@code [ANK 20181122-2]}).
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
        if (action == null) {
            return false;
        }
        UUID controllerId = candidate.optionalId(Attributes.CONTROLLER).orElse(null);
        if (controllerId == null
                || !Optional.of(controllerId).equals(action.impulsePlayerId())
                || controllerId.equals(action.actingPlayerId())) {
            return false;
        }
        // [ANK 20181122-2]: Also usable by a locked (woken) vampire who is already attempting to block.
        if (action.state() == ActionState.BLOCK_ATTEMPT
                && Optional.of(candidate.id()).equals(action.blockingMinionId())) {
            return true;
        }
        if (action.state() != ActionState.SELECT_BLOCKERS
                || action.blockingMinionId().isPresent()) {
            return false;
        }
        if (action.hasDeclinedBlocks(controllerId)
                || action.hasAttemptedBlock(candidate.id())
                || action.isBlockingForbidden(candidate)
                || !action.canMinionPayBlockAttemptCosts(candidate)) {
            return false;
        }
        if (StandardGameActions.CARD_PROPAGANDA.equals(action.optionalCardId().orElse(null))
                && CardRequirements.isTitled().test(game, candidate)) {
            return false;
        }
        // [ANK 20260317]: Forced-block reaction cards replace BEFORE burning top of library
        // for Parijat-style library burn costs, so library must cover replacement draw + burn.
        int libraryBurnCost = net.vekn.vtes.effects.ActionModifier.blockAttemptLibraryBurnCost(
                game, action, action.actingMinion(), candidate);
        if (libraryBurnCost > 0) {
            PlayerView ctrl = game.view().player(controllerId);
            if (ctrl != null) {
                int replacementNeeded = ctrl.hand().size() <= ctrl.handSize() ? 1 : 0;
                if (ctrl.library().size() < libraryBurnCost + replacementNeeded) {
                    return false;
                }
            }
        }
        return Optional.of(controllerId).equals(action.currentBlockingPlayerId())
                || (action.isCrossTableBlockWindowOpen() && action.allowsPassiveCrossTableBlock(candidate));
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        payBlood(action.actingMinion(), 1);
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
                .description("Choose a locked ready vampire")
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
                .description("Choose a ready vampire")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (effects == null || action.optionalBoolean("facelessNightPreResApplied", false)) {
            return;
        }
        List<ActionEffectView> facelessEffects = effects.stream()
                .filter(e -> "100687".equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                        && (Attributes.EFFECT_LEVEL_SUPERIOR.equals(e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                        || "100687_2".equals(e.actionEffectDefinitionId())))
                .toList();
        if (!facelessEffects.isEmpty()) {
            action.set("facelessNightPreResApplied", true);
            int minStartIdx = facelessEffects.stream()
                    .mapToInt(e -> e.optionalInteger("facelessNightBlockerStart", 0))
                    .min()
                    .orElse(0);
            UUID currentBlockerId = action.blockingMinionId().orElse(null);
            List<UUID> attempted = action.attemptedBlockerIds();
            for (int i = Math.max(0, minStartIdx); i < attempted.size(); i++) {
                UUID failedId = attempted.get(i);
                if (failedId.equals(currentBlockerId)) {
                    continue;
                }
                game.views()
                        .filter(v -> failedId.equals(v.id()) && v.isInPlay() && !v.isContested()
                                // [LSJ 20100210]: Unleash Hell's Fury is not locked if Faceless Night was played.
                                && !"102076".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .ifPresent(v -> v.set(Attributes.LOCKED, true));
            }
        }
    }

    static boolean isInPlayEquipment(Game game, View view) {
        if (game == null || view == null || !view.isInPlay() || view.isContested()) {
            return false;
        }
        return view.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> "Equipment".equals(card.get(Card.TYPE)) && !card.isLocation())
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
        boolean wasInPlay = permanent.isInPlay();
        // Ilomba (100956): if Ilomba would be burned while its ready uncontested host is not also
        // burning, host burns 1 blood/life instead (or burns/incapacitates if it cannot).
        if (wasInPlay
                && !permanent.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, permanent)
                && permanent.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.HOST_TAKES_RETAINER_LOSS)))
                .orElse(false)
                && permanent.attachedTo().isPresent()) {
            View host = permanent.attachedTo().get();
            if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !host.isAnyContested()
                    && !host.optionalBoolean("ilombaHostCurrentlyBurning", false)) {
                boolean hostIsVamp = isVampire().test(game, host);
                if (hostIsVamp) {
                    int cur = host.optionalInteger(Attributes.BLOOD, 0);
                    if (cur >= 1) {
                        host.set(Attributes.BLOOD, cur - 1);
                    } else {
                        burnPermanentToAshHeap(game, host);
                    }
                } else {
                    int cur = host.optionalInteger(Attributes.LIFE, 0);
                    int next = Math.max(0, cur - 1);
                    host.set(Attributes.LIFE, next);
                    if (next <= 0) {
                        boolean isImbued = host.optionalCard().map(Card::isImbued).orElse(false);
                        if (isImbued) {
                            game.queue().push(Events.changeMinionRegion(
                                    host.id(), Region.INCAPACITATED, RegionChangeCause.ZERO_LIFE));
                        } else {
                            burnPermanentToAshHeap(game, host);
                        }
                    }
                }
                return;
            }
        }
        // Guardian Ghoul (100867): burn Guardian Ghoul to prevent a location you control from being burned.
        if (wasInPlay
                && permanent.optionalCard().map(Card::isLocation).orElse(false)
                && !permanent.optionalBoolean(Attributes.GUARDIAN_GHOUL_DECLINED, false)
                && game.gameActionDefinitions().findById("100867:prevent_location_burn").isPresent()) {
            UUID locCtrlId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
            PlayerView locCtrl = locCtrlId != null && game.hasView(locCtrlId)
                    ? game.view().player(locCtrlId)
                    : null;
            if (locCtrl != null && !locCtrl.isOusted()) {
                View guardian = game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                                && locCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && "100867".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .orElse(null);
                if (guardian != null) {
                    StandardGameActions.openFollowUpPrompt(
                            game, "100867:prevent_location_burn", locCtrlId, permanent.id(), guardian.id());
                    return;
                }
            }
        }
        // Consume the Dead [REACTION] (100417): intercept non-diablerie burn of a minion or retainer.
        if (wasInPlay
                && maybeInterceptConsumeTheDead(game, permanent, "DIRECT")) {
            return;
        }
        if (wasInPlay) {
            recordBurnedFromPlayForSpiritTracking(game, permanent);
        }
        boolean wasReadyMinion = permanent.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !permanent.isAnyContested()
                && isMinion().test(game, permanent);
        UUID ownerId = permanent.optionalId(Attributes.OWNER).orElse(null);
        UUID ctrlId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        boolean wasMinion = isMinion().test(game, permanent);
        boolean wasVampire = isVampire().test(game, permanent);
        net.vekn.vtes.triggers.TriggerContext burnContext = wasInPlay
                ? net.vekn.vtes.events.GameEventHandler.buildCardBurnedContext(
                game, permanent, ctrlId, Region.ASH_HEAP, wasMinion, wasVampire)
                : null;
        List<net.vekn.vtes.triggers.Trigger> selfBurnTriggers = burnContext != null
                ? game.view().matchingTriggers(burnContext).stream()
                .filter(t -> permanent.id().equals(t.sourceId()) && t.definition().matchSubject())
                .toList()
                : List.of();
        // Dispatch MINION_LEAVE_READY before recursively burning attached cards so attached
        // UNCONTESTED_IN_PLAY triggers (e.g. Priority Contract 101487 on an ally) still fire.
        if (wasReadyMinion) {
            net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                    game, net.vekn.vtes.triggers.TriggerContext.minionLeaveReady(
                            permanent.id(), Region.ASH_HEAP, ctrlId));
        }
        // Dispatch CARD_LEAVE_PLAY before moving to ASH_HEAP (matching handleBurnCard) so
        // in-play self-triggers (e.g. Path of Lilith, Regarhagan's Hold, Père Lachaise) fire.
        if (wasInPlay) {
            net.vekn.vtes.events.GameEventHandler.dispatchTriggersNow(
                    game, net.vekn.vtes.triggers.TriggerContext.of(
                            net.vekn.vtes.triggers.TriggerType.CARD_LEAVE_PLAY, permanent.id()));
        }
        Region burnDest = net.vekn.vtes.events.GameEventHandler.maybeExilePreyBurnedMinionForCharigger(
                game, ctrlId, wasMinion, Region.ASH_HEAP);
        if (burnDest == Region.ASH_HEAP) {
            net.vekn.vtes.cards.library.action.ActionShard2StubHelpersD
                    .reattachDeathPactOnHostBurnIfApplicable(game, permanent);
        }
        View reattachCharnas = (wasMinion && burnDest == Region.ASH_HEAP)
                ? net.vekn.vtes.events.GameEventHandler.maybeDetachAndPromptCharnasReattach(game, permanent)
                : null;
        UUID pendingPromptSubjectId = game.view().currentGameAction()
                .flatMap(GameActionView::subjectId)
                .orElse(null);
        // [LSJ 20021128]: Burning an in-play permanent also recursively burns cards attached to it
        // (e.g., Elder Michaelis's Hold's chosen action modifier, Magazine -> stored ammo),
        // skipping any attached card currently awaiting an async leave-ready prompt (Priority Contract)
        // or Charnas the Imp awaiting optional reattach.
        permanent.set("ilombaHostCurrentlyBurning", true);
        try {
            for (View attached : List.copyOf(permanent.attachedViews())) {
                if (attached.id().equals(pendingPromptSubjectId)
                        || (reattachCharnas != null && attached.id().equals(reattachCharnas.id()))) {
                    continue;
                }
                if (attached.type() == EntityType.CARD) {
                    burnPermanentToAshHeap(game, attached);
                } else {
                    permanent.detachView(attached);
                }
            }
        } finally {
            permanent.set("ilombaHostCurrentlyBurning", (String) null);
        }
        net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersTtoZ
                .onVialOfZapathasuraBurned(game, permanent);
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
        boolean wasUncontestedHighMuseum = wasInPlay
                && !permanent.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, permanent)
                && "100926".equals(permanent.optionalString(Attributes.CARD_ID).orElse(null));
        permanent.moveTo(burnDest);
        if (burnContext != null) {
            net.vekn.vtes.events.GameEventHandler.dispatchCardBurnedTriggers(
                    game, permanent.id(), selfBurnTriggers, burnContext);
        }
        // Harzomatuili (100890): if burning this permanent removes the active blocking minion, fail the block.
        game.view().currentAction().ifPresent(act -> act.failBlockIfBlockerLeftPlay(permanent.id()));
        if (game.view().currentCombat().isPresent()) {
            CombatView activeCombat = game.view().currentCombat().get();
            activeCombat.syncNarShepthaSwap();
            if (activeCombat.optionalBoolean("combatHadHandSizeEffect", false)
                    || activeCombat.hasCombatHandSizeEffect()) {
                net.vekn.vtes.events.GameEventHandler.syncCombatHandSizes(game);
            }
        }
        if (wasUncontestedHighMuseum && ctrlId != null && game.hasView(ctrlId)) {
            PlayerView ctrl = game.view().player(ctrlId);
            if (ctrl != null && !ctrl.isOusted()) {
                StandardGameActions.payPool(game, ctrl, 4);
                net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
            }
        }
        if (attachedToId != null && permanent.optionalId(
                net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT.SAN_NICOLAS_LAST_BEARER).isPresent()) {
            net.vekn.vtes.cards.library.equipment.EquipmentShard2StubHelpersStoT
                    .applySanNicolasBurnDamageIfApplicable(game, permanent, attachedToId);
        }
        if (ownerId != null) {
            game.view().player(ownerId).reconcile();
        }
        if (ctrlId != null && !ctrlId.equals(ownerId)) {
            game.view().player(ctrlId).reconcile();
        }
    }

    /**
     * Records {@link Attributes#BURNED_FROM_PLAY} and {@link GameView#recordRecentBurnedFromPlay}
     * when a genuine vampire, ally, or retainer card burns from play to {@link Region#ASH_HEAP}
     * (excluding cards that represented something else in play, per {@code [LSJ 20071014]}).
     *
     * @param game   the current game instance
     * @param entity the in-play entity burning to {@link Region#ASH_HEAP}
     */
    public static void recordBurnedFromPlayForSpiritTracking(Game game, View entity) {
        if (game == null || entity == null || !game.hasView(game.id())) {
            return;
        }
        if (entity.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                || entity.optionalBoolean(Attributes.PROGENY_VAMPIRE, false)
                || entity.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
            return;
        }
        boolean genuineVampire = isVampire().test(game, entity)
                && entity.optionalCard().map(Card::isVampire).orElse(false);
        boolean genuineAlly = isAlly().test(game, entity)
                && entity.optionalCard().map(Card::isAlly).orElse(false);
        boolean genuineRetainer = entity.optionalCard()
                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Retainer"))
                .orElse(false)
                && (entity.get(Card.TYPE) == null || entity.get(Card.TYPE).contains("Retainer"));
        if (genuineVampire || genuineAlly || genuineRetainer) {
            entity.set(Attributes.BURNED_FROM_PLAY, true);
            UUID prevCtrlId = entity.optionalId(Attributes.CONTROLLER)
                    .or(() -> entity.optionalId(Attributes.OWNER))
                    .orElse(null);
            GameView.recordRecentBurnedFromPlay(game, entity.id(), prevCtrlId);
        }
    }

    /**
     * Checks whether any non-ousted Methuselah holding {@code Consume the Dead} ({@code 100417})
     * in hand controls a ready uncontested Nagaraja able to intercept a non-diablerie burn of
     * {@code entity} (minion or retainer) outside combatant combat-burn windows, opening
     * {@code 100417:burn_prompt} if so.
     *
     * @param game     the current game instance
     * @param entity   the in-play minion or retainer being burned
     * @param burnMode {@code "DIRECT"}, {@code "BURN_EVENT"}, or {@code "MINION_REGION"}
     * @return {@code true} if {@code 100417:burn_prompt} was opened and normal burning is deferred
     */
    public static boolean maybeInterceptConsumeTheDead(Game game, View entity, String burnMode) {
        if (game == null || entity == null || !game.hasView(game.id())
                || game.gameActionDefinitions() == null
                || game.gameActionDefinitions().findById("100417:burn_prompt").isEmpty()) {
            return false;
        }
        if (!entity.isInPlay() || entity.isAnyContested()
                || entity.optionalBoolean("burningByDiablerie", false)
                || entity.optionalBoolean("consumeTheDeadResuming", false)) {
            return false;
        }
        boolean minion = isMinion().test(game, entity);
        boolean retainer = !minion && entity.optionalCard()
                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains("Retainer"))
                .orElse(false);
        if (!minion && !retainer) {
            return false;
        }
        if (minion && game.view().currentCombat()
                .map(c -> c.isCombatant(entity.id()) && c.step() != CombatStep.END_OF_COMBAT)
                .orElse(false)) {
            return false;
        }
        if (minion && game.view().currentCombat()
                .map(c -> entity.id().equals(c.optionalId(Attributes.PENDING_COMBAT_DIABLERIE_VICTIM).orElse(null))
                        || entity.id().equals(c.optionalId(Attributes.AMARANTH_BLOOD_HUNT_VICTIM).orElse(null)))
                .orElse(false)) {
            return false;
        }
        if (minion && game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.DIABLERIE
                        && Optional.of(entity.id()).equals(a.targetMinionId())
                        && !a.optionalBoolean(Attributes.DIABLERIE_CANCELED, false))
                .isPresent()) {
            return false;
        }
        Set<String> declined = new HashSet<>();
        String declinedRaw = entity.optionalString("consumeTheDeadDeclinedBy").orElse("");
        if (!declinedRaw.isBlank()) {
            for (String tok : declinedRaw.split(",")) {
                if (!tok.isBlank()) {
                    declined.add(tok.trim());
                }
            }
        }
        List<PlayerView> players = game.view().players();
        if (players == null || players.isEmpty()) {
            return false;
        }
        UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        int startIdx = 0;
        if (activeId != null) {
            for (int i = 0; i < players.size(); i++) {
                if (activeId.equals(players.get(i).id())) {
                    startIdx = i;
                    break;
                }
            }
        }
        for (int offset = 0; offset < players.size(); offset++) {
            PlayerView pv = players.get((startIdx + offset) % players.size());
            if (pv.isOusted() || declined.contains(pv.id().toString())) {
                continue;
            }
            boolean hasCardInHand = pv.hand().stream()
                    .anyMatch(c -> "100417".equals(c.optionalString(Attributes.CARD_ID).orElse(null)));
            if (!hasCardInHand) {
                continue;
            }
            boolean hasReadyNagaraja = game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !v.isAnyContested()
                    && pv.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    && isVampire().test(game, v)
                    && hasClan(Clan.NAGARAJA).test(game, v));
            if (hasReadyNagaraja) {
                if (entity.optionalString("consumeTheDeadBurnMode").isEmpty()) {
                    entity.set("consumeTheDeadBurnMode", burnMode);
                }
                ActionView resolvingAction = game.view().currentAction()
                        .filter(a -> a.state() == ActionState.RESOLVING)
                        .orElse(null);
                if (resolvingAction != null && !resolvingAction.optionalBoolean("actionBodyResolved", false)) {
                    resolvingAction.set("actionBodyResolved", true);
                }
                StandardGameActions.openFollowUpPrompt(
                        game, "100417:burn_prompt", pv.id(), entity.id(),
                        resolvingAction != null ? resolvingAction.id() : null);
                return true;
            }
        }
        return false;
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
        int current = Math.max(0, action.bleedAmount());
        if (current > 0) {
            effect.set(Attributes.BLEED_AMOUNT, -current);
        }
    }

    static ActionEffectDefinition eyesOfTheWildInterceptEffect() {
        return ActionEffectDefinition.reaction()
                .id(EYES_OF_THE_WILD_INTERCEPT)
                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eyes of the Wild")
                .onAttach((game, action, effect) -> effect.subject().ifPresent(s -> payBlood(s, 1)))
                .build();
    }

    static GameActionDefinition eyesOfTheWildIntercept() {
        return GameActionDefinitionBuilder.create(EYES_OF_THE_WILD_INTERCEPT)
                .name("Eyes of the Wild: +1 Intercept")
                .reaction(eyesOfTheWildInterceptEffect())
                .assignable(isVampire())
                .usable(allOf(
                        CardRequirements.isReadyToReact(),
                        CardRequirements.hasRawBlood(1),
                        canGainIntercept(),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102222".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                .orElse(false)))
                .build();
    }

    static ActionEffectDefinition truthInDarknessUnlockEffect() {
        return ActionEffectDefinition.reaction()
                .id(TRUTH_IN_DARKNESS_UNLOCK)
                .usableAfterBlocking()
                .onAttach((game, action, effect) -> effect.subject().ifPresent(s -> {
                    StandardGameActions.payBlood(s, 1);
                    s.set(Attributes.LOCKED, false);
                    action.attachedEffects().stream()
                            .filter(e -> "102284".equals(e.optionalCardId().orElse(null))
                                    && Optional.of(s.id()).equals(e.subjectId())
                                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                    && !e.optionalBoolean(Attributes.TRUTH_IN_DARKNESS_UNLOCK_USED, false))
                            .findFirst()
                            .ifPresent(e -> e.set(Attributes.TRUTH_IN_DARKNESS_UNLOCK_USED, true));
                }))
                .build();
    }

    static GameActionDefinition truthInDarknessUnlock() {
        return GameActionDefinitionBuilder.create(TRUTH_IN_DARKNESS_UNLOCK)
                .name("Truth in Darkness: Unlock")
                .reaction(truthInDarknessUnlockEffect())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.isLocked(),
                        hasRawBlood(1),
                        (game, subject) -> game != null && subject != null && game.view().currentAction()
                                .map(a -> a.attachedEffects().stream()
                                        .anyMatch(e -> "102284".equals(e.optionalCardId().orElse(null))
                                                && Optional.of(subject.id()).equals(e.subjectId())
                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                                && !e.optionalBoolean(Attributes.TRUTH_IN_DARKNESS_UNLOCK_USED, false)))
                                .orElse(false)))
                .build();
    }

    /**
     * Attaches {@code Melange [AUS]} to the acting minion when the reacting vampire
     * blocks, preserving the reacting player as controller and recording the reacting
     * vampire in {@link Attributes#SUBJECT}. Enforces {@code [ANK 20220805]} (card must
     * still be in {@link Region#ASH_HEAP}) and {@code actingMinion.isInPlay()}.
     *
     * @param game   the current game instance
     * @param action the blocked action view
     * @param effect the attached {@code Melange} effect view
     */
    public static void attachMelangeOnBlock(Game game, ActionView action, ActionEffectView effect) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        UUID subjectId = effect.subjectId().orElse(null);
        if (subjectId == null || !Optional.of(subjectId).equals(action.blockingMinionId())) {
            return;
        }
        View actingMinion = action.actingMinion();
        UUID sourceId = effect.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (actingMinion == null || !actingMinion.isInPlay() || sourceId == null || !game.hasView(sourceId)) {
            return;
        }
        View card = game.getView(sourceId);
        // [ANK 20220805]: Melange must still be in the ash heap to move into play.
        if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return;
        }
        card.moveTo(Region.IN_PLAY);
        effect.effectPlayerId().ifPresent(pid -> card.set(Attributes.CONTROLLER, pid));
        card.set(Attributes.SUBJECT, subjectId);
        actingMinion.attachView(card);
        card.syncProvidedGameActions();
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effect, "effect is null");
        View subject = effect.subject().orElse(null);
        if (subject == null) {
            return;
        }
        boolean thisMinionBlocked = action.hasMinionBlocked(subject.id());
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
        View card = game.getView(sourceId);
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(playerId, "playerId is null");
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
        return !CardRequirements.isAwakeForCurrentAction().test(game, view);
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
                .description("Choose a locked ready Wraith or Zombie ally you control")
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.game().views()
                        .filter(v -> isEligibleShadowSentinelAlly(
                                actionView.game(), v, actionView.controllerId()))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Returns {@code true} if the current {@link GameWindow#CANCEL_WINDOW} parent action is a
     * reaction card requiring Auspex ({@code [aus]}) or Dementation ({@code [dem]}).
     *
     * @param game current game instance
     * @return {@code true} when a reaction card requiring {@code [aus]} or {@code [dem]} is being played
     */
    public static boolean isCancelWindowAusOrDemReaction(Game game) {
        if (game == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        GameActionView ga = game.view().currentGameAction().orElse(null);
        if (ga == null || ga.definition().type() != GameActionType.REACTION) {
            return false;
        }
        Card card = ga.provider().flatMap(View::optionalCard).orElse(null);
        if (card == null) {
            return false;
        }
        List<String> reqs = ga.definition().requiredDisciplines();
        if (reqs != null && !reqs.isEmpty()) {
            return reqs.stream().anyMatch(d -> "aus".equalsIgnoreCase(d)
                    || Disciplines.AUSPEX.equalsIgnoreCase(d)
                    || "dem".equalsIgnoreCase(d)
                    || Disciplines.DEMENTATION.equalsIgnoreCase(d));
        }
        return card.get(Disciplines.AUSPEX) != null || card.get(Disciplines.DEMENTATION) != null;
    }

    /**
     * Follow-up prompt for {@code The Art of Memory} ({@code 100097}): moves one card played by the
     * acting vampire during this successful action from the controller's ash heap to hand and marks
     * discard-down if hand size is exceeded.
     *
     * @return the {@code 100097:retrieve} {@link GameActionDefinition}
     */
    public static GameActionDefinition artOfMemoryRetrievePrompt() {
        return GameActionDefinitionBuilder.create(ART_OF_MEMORY_RETRIEVE)
                .name("The Art of Memory: Retrieve Card from Ash Heap")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card played by the acting vampire during this action to move from your ash heap to your hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(1, 1)
                        .candidates(av -> {
                            String raw = av.optionalString(Attributes.PLAYED_BY_ACTOR_CARDS).orElse("");
                            if (raw.isBlank()) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            List<UUID> result = new ArrayList<>();
                            for (String token : raw.split(",")) {
                                String trimmed = token.trim();
                                if (trimmed.isEmpty()) {
                                    continue;
                                }
                                UUID cid = UUID.fromString(trimmed);
                                if (ctrl.ashHeap().stream().anyMatch(c -> cid.equals(c.id()))) {
                                    result.add(cid);
                                }
                            }
                            return result;
                        })
                        .build())
                .evaluate((game, av) -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (cardId != null && game.hasView(cardId) && ctrl != null) {
                        CardView card = game.getView(cardId, CardView.class);
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                && ctrl.id().equals(card.optionalId(Attributes.OWNER).orElse(null))) {
                            card.moveTo(Region.HAND);
                            card.set(Attributes.INDEX, ctrl.hand().size());
                            ctrl.reconcile();
                            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                        }
                    }
                })
                .build();
    }

    /**
     * Opens {@link #ART_OF_MEMORY_RETRIEVE} if any card played by the acting minion during {@code action}
     * is currently in the acting player's ash heap.
     *
     * @param game   current game instance
     * @param action resolved successful action view
     */
    public static void openArtOfMemoryRetrieveIfApplicable(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        PlayerView ctrl = action.actingPlayer();
        if (ctrl == null || ctrl.isOusted()) {
            return;
        }
        List<UUID> eligible = action.cardsPlayedByActor().stream()
                .filter(cid -> ctrl.ashHeap().stream().anyMatch(c -> cid.equals(c.id())))
                .toList();
        if (eligible.isEmpty()) {
            return;
        }
        String csv = eligible.stream().map(UUID::toString).collect(java.util.stream.Collectors.joining(","));
        openFollowUpPrompt(game, ART_OF_MEMORY_RETRIEVE, ctrl.id(), ctrl.id(), action.id(),
                Map.of(Attributes.PLAYED_BY_ACTOR_CARDS, csv));
    }

    /**
     * Combat effect definition granting the temporary {@code Blood Brother Ambush} ({@code 100195})
     * ally its {@code 2R} damage strike.
     *
     * @return the {@code 100195:strike} {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition bloodBrotherAmbushStrikeEffect() {
        return CombatEffectDefinition.builder(BLOOD_BROTHER_AMBUSH_STRIKE)
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        BLOOD_BROTHER_AMBUSH_STRIKE,
                        StrikeKind.SPECIAL,
                        2,
                        DamageType.NORMAL,
                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                        false))
                .build();
    }

    /**
     * Combat effect definition granting the temporary {@code Conscripted Statue [VIS]} ({@code 100412})
     * ally an optional press during combat.
     *
     * @return the {@code 100412:press} {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition conscriptedStatuePressEffect() {
        return CombatEffectDefinition.builder(CONSCRIPTED_STATUE_PRESS)
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder(CONSCRIPTED_STATUE_PRESS)
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .build();
    }

    /**
     * Opens interactive {@code Business Pressure} ({@code 100274}) pool-burning vote bidding in
     * clockwise order starting with {@code actingPlayerId}.
     *
     * @param game           current game instance
     * @param action         active political action view
     * @param actingPlayerId acting Methuselah UUID
     * @param superior       {@code true} for {@code [PRE]} (+3 votes/pool for acting Methuselah), {@code false} for {@code [pre]} (+2 for all)
     */
    public static void startBusinessPressureBidding(
            Game game, ActionView action, UUID actingPlayerId, boolean superior) {
        if (game == null || action == null || actingPlayerId == null) {
            return;
        }
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        if (ref == null) {
            return;
        }
        List<UUID> order = ref.impulseOrder();
        if (order.isEmpty()) {
            return;
        }
        UUID first = order.contains(actingPlayerId) ? actingPlayerId : order.getFirst();
        openFollowUpPrompt(game, BUSINESS_PRESSURE_BID, first, first, action.id(), Map.of(
                "bpActingPlayer", actingPlayerId.toString(),
                "bpSuperior", String.valueOf(superior),
                "bpPasses", "0"));
    }

    /**
     * Interactive pool-burning bid action for {@code Business Pressure} ({@code 100274}): lets each
     * Methuselah burn {@code 0..pool} pool for {@code +2} votes per pool ({@code +3} for the acting
     * Methuselah at {@code [PRE]}), cycling with give-and-take until every Methuselah passes consecutively.
     *
     * @return the {@code 100274:bid} {@link GameActionDefinition}
     */
    public static GameActionDefinition businessPressureBidAction() {
        return GameActionDefinitionBuilder.create(BUSINESS_PRESSURE_BID)
                .name("Business Pressure: Burn Pool for Votes")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much pool to burn for votes (0 to pass)")
                        .min(0)
                        .max(av -> {
                            PlayerView p = av.game().view().player(av.controllerId());
                            return p != null ? Math.max(0, p.pool()) : 0;
                        })
                        .unit("pool")
                        .build())
                .evaluate((game, av) -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null) {
                        return;
                    }
                    int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                    UUID bidderId = av.controllerId();
                    UUID actingId = av.optionalId("bpActingPlayer").orElse(null);
                    boolean superior = av.optionalBoolean("bpSuperior", false);
                    int passes = av.optionalInteger("bpPasses", 0);
                    PlayerView bidder = game.view().player(bidderId);
                    if (amount > 0 && bidder != null && !bidder.isOusted()) {
                        int actual = Math.min(amount, bidder.pool());
                        if (actual > 0) {
                            payPool(game, bidder, actual);
                            int perPool = (superior && bidderId.equals(actingId)) ? 3 : 2;
                            ref.addPlayerBonusVotes(bidderId, actual * perPool);
                            passes = 0;
                        } else {
                            passes++;
                        }
                    } else {
                        passes++;
                    }
                    List<UUID> order = ref.impulseOrder();
                    if (order.isEmpty() || passes >= order.size()) {
                        return;
                    }
                    int idx = order.indexOf(bidderId);
                    UUID next = order.get(idx < 0 ? 0 : (idx + 1) % order.size());
                    UUID actionId = av.optionalId(Attributes.ACTION).orElse(null);
                    Map<String, String> nextAttrs = new LinkedHashMap<>();
                    if (actingId != null) {
                        nextAttrs.put("bpActingPlayer", actingId.toString());
                    }
                    nextAttrs.put("bpSuperior", String.valueOf(superior));
                    nextAttrs.put("bpPasses", String.valueOf(passes));
                    openFollowUpPrompt(game, BUSINESS_PRESSURE_BID, next, next, actionId, nextAttrs);
                })
                .build();
    }

    /**
     * Referendum action for {@code Emissary} ({@code 100638}): any Methuselah controlling a ready
     * unlocked Camarilla vampire older than the {@code Emissary} Anarch may lock that vampire to
     * cancel the Anarch's votes and ballots in this referendum.
     *
     * @return the {@code 100638:cancel_votes} {@link GameActionDefinition}
     */
    public static GameActionDefinition emissaryCancelVotesAction() {
        return GameActionDefinitionBuilder.create(EMISSARY_CANCEL_VOTES)
                .name("Emissary: Lock Older Camarilla Vampire to Cancel Votes")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || (ref.state() != ReferendumState.PRE_POLLING && ref.state() != ReferendumState.POLLING)
                                    || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    || ref.optionalBoolean(Attributes.EMISSARY_CANCELLED, false)) {
                                return false;
                            }
                            UUID anarchId = ref.optionalId(Attributes.EMISSARY_ANARCH).orElse(null);
                            if (anarchId == null || !game.hasView(anarchId)) {
                                return false;
                            }
                            int anarchCap = game.getView(anarchId).integerValue(Attributes.CAPACITY, 0).value();
                            return game.views().anyMatch(v -> isEligibleEmissaryCanceller(game, v, subject.id(), anarchCap));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready unlocked Camarilla vampire older than the Emissary Anarch to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            ReferendumView ref = av.game().view().currentReferendum().orElse(null);
                            UUID anarchId = ref != null ? ref.optionalId(Attributes.EMISSARY_ANARCH).orElse(null) : null;
                            if (anarchId == null || !av.game().hasView(anarchId)) {
                                return List.of();
                            }
                            int anarchCap = av.game().getView(anarchId).integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> isEligibleEmissaryCanceller(av.game(), v, av.controllerId(), anarchCap))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (ref != null && targetId != null && game.hasView(targetId)) {
                        View cam = game.getView(targetId);
                        cam.set(Attributes.LOCKED, true);
                        ref.set(Attributes.EMISSARY_CANCELLED, true);
                    }
                })
                .build();
    }

    private static boolean isEligibleEmissaryCanceller(Game game, View v, UUID controllerId, int anarchCap) {
        return v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && v.integerValue(Attributes.CAPACITY, 0).value() > anarchCap;
    }

    /**
     * Cancel-window action for superior {@code False Resonance [CHI]} ({@code 100697}): once this
     * action, the acting vampire can burn 1 blood (not reduced by card cost modifiers per
     * {@code [ANK 20210226]}) to cancel a reaction card requiring Auspex or Dementation as played.
     *
     * @return the {@code 100697:activate_cancel} {@link GameActionDefinition}
     */
    public static GameActionDefinition falseResonanceActivateCancelAction() {
        return GameActionDefinitionBuilder.create(FALSE_RESONANCE_ACTIVATE_CANCEL)
                .name("False Resonance: Burn 1 Blood to Cancel Reaction")
                .use()
                .assignable(isPlayer())
                .usable(allOf(
                        isPlayer(),
                        inWindow(GameWindow.CANCEL_WINDOW),
                        hasPriority(),
                        (game, subject) -> {
                            if (game == null || subject == null || !isCancelWindowAusOrDemReaction(game)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || !subject.id().equals(action.actingPlayerId())
                                    || !action.optionalBoolean(Attributes.FALSE_RESONANCE_CANCEL_AVAILABLE, false)) {
                                return false;
                            }
                            View actor = action.actingMinion();
                            return actor != null
                                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !actor.isContested()
                                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1;
                        }))
                .evaluate((game, av) -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action != null) {
                        View actor = action.actingMinion();
                        if (actor != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            payBlood(actor, 1);
                            action.set(Attributes.FALSE_RESONANCE_CANCEL_AVAILABLE, false);
                            av.cancelParent();
                        }
                    }
                })
                .build();
    }

    /**
     * Opens {@link #FOLLOW_THE_ALPHA_PLAY} when a combat involving a Gangrel antitribu ends with a
     * still-ready opposing minion and no queued combat, if the Gangrel antitribu's controller holds
     * {@code Follow the Alpha} ({@code 100756}) in hand and controls another ready unlocked Gangrel antitribu.
     *
     * @param game              current game instance
     * @param actingMinionId    first combatant UUID
     * @param defendingMinionId second combatant UUID
     * @param parentAction      optional parent action view, may be {@code null}
     * @return {@code true} if a prompt was opened (suspending further post-combat continuation)
     */
    public static boolean openFollowTheAlphaIfApplicable(
            Game game, UUID actingMinionId, UUID defendingMinionId, ActionView parentAction) {
        if (game == null || actingMinionId == null || defendingMinionId == null) {
            return false;
        }
        if (game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()
                && game.view().optionalId(Attributes.QUEUED_COMBAT_DEFENDING).isPresent()) {
            return false;
        }
        View first = game.hasView(actingMinionId) ? game.getView(actingMinionId) : null;
        View second = game.hasView(defendingMinionId) ? game.getView(defendingMinionId) : null;
        if (first == null || second == null) {
            return false;
        }
        if (tryOpenFollowTheAlphaForSide(game, first, second, parentAction)) {
            return true;
        }
        return tryOpenFollowTheAlphaForSide(game, second, first, parentAction);
    }

    private static boolean tryOpenFollowTheAlphaForSide(
            Game game, View gangrelCombatant, View opposing, ActionView parentAction) {
        if (!hasClan(Clan.GANGREL_ANTITRIBU).test(game, gangrelCombatant)) {
            return false;
        }
        if (opposing.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || opposing.isContested()) {
            return false;
        }
        UUID ctrlId = gangrelCombatant.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null) {
            return false;
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null || ctrl.isOusted()) {
            return false;
        }
        CardView cardInHand = ctrl.hand().stream()
                .filter(c -> "100756".equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
        if (cardInHand == null) {
            return false;
        }
        boolean hasOtherGangrel = game.views().anyMatch(v -> isEligibleFollowTheAlphaMinion(
                game, v, ctrlId, gangrelCombatant.id()));
        if (!hasOtherGangrel) {
            return false;
        }
        Map<String, String> attrs = new LinkedHashMap<>();
        attrs.put("ftaOpposing", opposing.id().toString());
        attrs.put("ftaOriginalGangrel", gangrelCombatant.id().toString());
        attrs.put(Attributes.SOURCE_CARD, cardInHand.id().toString());
        openFollowUpPrompt(game, FOLLOW_THE_ALPHA_PLAY, ctrlId, ctrlId,
                parentAction != null ? parentAction.id() : null, attrs);
        return true;
    }

    private static boolean isEligibleFollowTheAlphaMinion(
            Game game, View v, UUID controllerId, UUID originalGangrelId) {
        return !v.id().equals(originalGangrelId)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && hasClan(Clan.GANGREL_ANTITRIBU).test(game, v);
    }

    /**
     * Post-combat prompt for {@code Follow the Alpha} ({@code 100756}): lets the controller play
     * {@code Follow the Alpha} from hand, locking another ready unlocked Gangrel antitribu to enter
     * combat with the still-ready opposing minion (opposing minion cannot use maneuvers in round 1).
     *
     * @return the {@code 100756:play} {@link GameActionDefinition}
     */
    public static GameActionDefinition followTheAlphaPlayAction() {
        return GameActionDefinitionBuilder.create(FOLLOW_THE_ALPHA_PLAY)
                .name("Follow the Alpha: Enter Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to play Follow the Alpha and enter combat with the opposing minion")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("PLAY", "Play Follow the Alpha"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Decline")))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready unlocked Gangrel antitribu you control to lock and enter combat")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> {
                            if (!"PLAY".equals(av.optionalString(Attributes.OPTION).orElse(null))) {
                                return List.of();
                            }
                            UUID orig = av.optionalId("ftaOriginalGangrel").orElse(null);
                            return av.game().views()
                                    .filter(v -> isEligibleFollowTheAlphaMinion(
                                            av.game(), v, av.controllerId(), orig))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    String opt = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    UUID opposingId = av.optionalId("ftaOpposing").orElse(null);
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    UUID cardId = av.optionalId(Attributes.SOURCE_CARD).orElse(null);
                    UUID parentActionId = av.optionalId(Attributes.ACTION).orElse(null);
                    if ("PLAY".equals(opt) && chosenId != null && opposingId != null
                            && game.hasView(chosenId) && game.hasView(opposingId)) {
                        PlayerView ctrl = game.view().player(av.controllerId());
                        if (cardId != null && game.hasView(cardId)) {
                            CardView card = game.getView(cardId, CardView.class);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
                                card.moveTo(Region.ASH_HEAP);
                                if (ctrl != null) {
                                    card.set(Attributes.INDEX, ctrl.ashHeap().size());
                                    ctrl.reconcile();
                                    game.queue().push(Events.drawToHandsize(ctrl.id()));
                                }
                            }
                        }
                        View chosen = game.getView(chosenId);
                        chosen.set(Attributes.LOCKED, true);
                        CombatView nextCombat;
                        if (parentActionId != null && game.hasView(parentActionId)) {
                            ActionView parentAction = game.getView(parentActionId, ActionView.class);
                            nextCombat = CombatView.createFromAction(game, parentAction, chosenId, opposingId, false);
                        } else {
                            nextCombat = CombatView.createStandalone(game, chosenId, opposingId);
                        }
                        nextCombat.set(Attributes.FOLLOW_THE_ALPHA_NO_MANEUVERS, opposingId);
                        return;
                    }
                    if (parentActionId != null && game.hasView(parentActionId)) {
                        game.queue().push(Events.resolveAction(parentActionId));
                    }
                })
                .build();
    }

    /**
     * Collects dynamically surfaced minion-level game action definitions that are active on
     * {@code subject} in the current game state (e.g., {@code Enchanting Gaze}, {@code Into Thin Air}
     * intercept burn, {@code Masca} optional limited additional strike, {@code Rant!} vote burn).
     *
     * @param game    the current game instance, may be {@code null}
     * @param subject the minion or card view in play, may be {@code null}
     * @return list of currently usable dynamic game action definitions (empty when none)
     */
    public static List<GameActionDefinition> dynamicMinionActions(Game game, View subject) {
        if (game == null || subject == null || game.gameActionDefinitions() == null) {
            return List.of();
        }
        List<GameActionDefinition> result = null;
        Optional<ActionView> actionOpt = game.view().currentAction();
        if (actionOpt.isPresent()) {
            ActionView action = actionOpt.get();
            if (action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0) > 0) {
                var def = game.gameActionDefinitions()
                        .findById(StandardGameActions.ENCHANTING_GAZE_FAIL_BLOCK).orElse(null);
                if (def != null && def.isUsable(game, subject)) {
                    result = new ArrayList<>(2);
                    result.add(def);
                }
            }
            if (action.optionalBoolean("intoThinAirInterceptAvailable", false)) {
                var def = game.gameActionDefinitions()
                        .findById("101001:burn_intercept").orElse(null);
                if (def != null && def.isUsable(game, subject)) {
                    if (result == null) {
                        result = new ArrayList<>(2);
                    }
                    result.add(def);
                }
            }
            if (action.attachedEffects().stream().anyMatch(e ->
                    "101840".equals(e.optionalCardId().orElse(null))
                            && Optional.of(subject.id()).equals(e.subjectId())
                            && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                            e.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                            && !e.optionalBoolean(Attributes.SPEAK_WITH_SPIRITS_USED, false))) {
                var def = game.gameActionDefinitions()
                        .findById("101840:burn_intercept").orElse(null);
                if (def != null && def.isUsable(game, subject)) {
                    if (result == null) {
                        result = new ArrayList<>(2);
                    }
                    result.add(def);
                }
            }
        }
        Optional<CombatView> combatOpt = game.view().currentCombat();
        if (combatOpt.isPresent()) {
            CombatView combat = combatOpt.get();
            if (combat.step() == CombatStep.GAIN_ADDITIONAL_STRIKE
                    && combat.attachedEffects().stream()
                    .anyMatch(e -> "101177:add_strike".equals(e.definitionId())
                            && Optional.of(subject.id()).equals(e.subjectId()))) {
                var def = game.gameActionDefinitions()
                        .findById("101177:masca_strike").orElse(null);
                if (def != null && def.isUsable(game, subject)) {
                    if (result == null) {
                        result = new ArrayList<>(2);
                    }
                    result.add(def);
                }
            }
        }
        Optional<ReferendumView> refOpt = game.view().currentReferendum();
        if (refOpt.isPresent()) {
            ReferendumView ref = refOpt.get();
            if (ref.optionalBoolean("rantActive", false)) {
                var def = game.gameActionDefinitions()
                        .findById("101541:rant_vote").orElse(null);
                if (def != null && def.isUsable(game, subject)) {
                    if (result == null) {
                        result = new ArrayList<>(2);
                    }
                    result.add(def);
                }
            }
        }
        return result != null ? result : List.of();
    }
}
