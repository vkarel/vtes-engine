package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryMasterHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.currentActionIsMinionCard;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isPollingReferendum;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Standalone Slice 3 Master card implementations and remediations for {@link MasterCardsCtoD}
 * ({@code 102313 Cursed Abattoir} through {@code 100590 Drop Point Network}).
 * <p>
 * Covers all 7 D-range stub implementations ({@code 100490}, {@code 100493}, {@code 102377},
 * {@code 100533}, {@code 100535}, {@code 100543}, {@code 100574}) and all 12 D-range audit
 * remediations ({@code 102313}, {@code 100491}, {@code 102299}, {@code 100506}, {@code 100522},
 * {@code 100526}, {@code 100545}, {@code 100546}, {@code 100548}, {@code 102378}, {@code 100588},
 * {@code 100590}).
 */
public final class MasterShard2StubHelpersD {

    /**
     * Follow-up game action ID opened when a Sabbat vampire marked by {@code Danse Macabre}
     * ({@code 100491}) resolves a successful action and may burn 1 blood to unlock.
     */
    public static final String DANSE_MACABRE_UNLOCK_ACTION = "100491:unlock";

    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_VENTRUE_ANTITRIBU = "Ventrue antitribu";
    private static final String OPTION_ADD = "ADD";
    private static final String OPTION_DECLINE = "DECLINE";
    private static final String OPTION_UNLOCK = "UNLOCK";
    private static final String PATH_DEATH_AND_THE_SOUL = "Death and the Soul";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String SUBTYPE_ZOMBIE = "Zombie";
    private static final String TYPE_ALLY = "Ally";
    private static final String TYPE_RETAINER = "Retainer";
    private static final String KIND_CONTROL_CHANGE = "CONTROL_CHANGE";
    private static final String KIND_COMBAT = "COMBAT";

    private MasterShard2StubHelpersD() {
    }

    /**
     * Builds {@code Cursed Abattoir} ({@code 102313}): unique Death and the Soul location;
     * after a zombie (ally or retainer) you control is burned, optionally add 1 counter via
     * follow-up prompt; during a bleed action, burn 1 counter to give a zombie ally you control
     * {@code +1} bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cursedAbattoir(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String addCounterId = id + ":add_counter";
        return CardBuilder.create(id)
                .name("Cursed Abattoir")
                .type(MasterCardHelpers.MASTER_TYPE)
                .path(PATH_DEATH_AND_THE_SOUL)
                .unique()
                .location()
                .usesCounters()
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(isReady(), isVampire(), hasPath(PATH_DEATH_AND_THE_SOUL)))))
                .providedGameAction(StandardGameActions.cursedAbattoirBleed())
                .providedGameAction(optionalCounterPromptAction(
                        addCounterId,
                        "Cursed Abattoir: Add 1 Counter",
                        "Choose whether to add 1 counter to Cursed Abattoir"))
                .trigger(TriggerDefinitionBuilder.create(id + ":zombie_burned")
                        .name("Cursed Abattoir: Optionally Gain Counter on Zombie Burn")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(abattoir -> isActiveInPlayPermanent(game, abattoir))
                                .ifPresent(abattoir -> {
                                    UUID burnedId = context.subjectId();
                                    UUID prevCtrl = context.previousControllerId().orElse(null);
                                    if (burnedId == null || !game.hasView(burnedId)
                                            || !abattoir.controllerId().equals(prevCtrl)) {
                                        return;
                                    }
                                    boolean isZombieAllyOrRetainer = game.getView(burnedId)
                                            .optionalCard()
                                            .map(c -> (MasterCardHelpers.hasCardType(c, TYPE_ALLY)
                                                    || MasterCardHelpers.hasCardType(c, TYPE_RETAINER))
                                                    && (c.hasSubtype(SUBTYPE_ZOMBIE)
                                                    || SUBTYPE_ZOMBIE.equalsIgnoreCase(c.get(Card.SUBTYPE))))
                                            .orElse(false);
                                    if (isZombieAllyOrRetainer) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                addCounterId,
                                                abattoir.controllerId(),
                                                abattoir.controllerId(),
                                                null,
                                                Map.of(Attributes.TARGET_CARD, abattoir.id().toString()));
                                    }
                                })));
    }

    /**
     * Builds {@code The Damned} ({@code 100490}): unique master, cost 1 pool; attach to any
     * in-play vampire (ready or in torpor) with capacity below 5; after each bleeding action the
     * attached vampire successfully performs, it burns 1 additional blood ({@code [ANK 20180206]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theDamned(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && MasterCardHelpers.capacityOf(v) < 5;
        return CardBuilder.create(id)
                .name("The Damned")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> game.views().anyMatch(v -> validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity below 5 for The Damned")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .trigger(TriggerDefinitionBuilder.create(id + ":post_bleed_burn")
                        .name("The Damned: Burn 1 Blood After Successful Bleed")
                        .onActionResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> handleTheDamnedActionResolved(game, trigger, context)));
    }

    /**
     * Builds {@code Danse Macabre} ({@code 100491}): choose a ready uncontested Sabbat vampire
     * you control, discard this card, and mark the vampire with turn-scoped
     * {@link Attributes#DANSE_MACABRE_UNLOCK}; once this turn, after resolving a successful action,
     * that vampire may burn 1 blood to unlock via {@link #DANSE_MACABRE_UNLOCK_ACTION}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder danseMacabre(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String unlockId = id + ":unlock";
        return CardBuilder.create(id)
                .name("Danse Macabre")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyVampireOfSect(Sect.SABBAT))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Sabbat vampire you control for Danse Macabre")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && av.controllerId().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && vampireOfSect(Sect.SABBAT).test(game, v))
                                    .ifPresent(v -> v.set(Attributes.DANSE_MACABRE_UNLOCK, true));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockId)
                        .name("Danse Macabre: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to unlock via Danse Macabre")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_UNLOCK, "Burn 1 blood to unlock"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Decline")))
                                .build())
                        .evaluate((game, av) -> resolveDanseMacabreUnlock(game, av)));
    }

    /**
     * Post-action hook invoked after an action resolves: if the action succeeded and the acting
     * vampire has an unconsumed {@link Attributes#DANSE_MACABRE_UNLOCK} marker, is ready,
     * uncontested, locked, and can pay 1 blood, opens the optional {@code 100491:unlock} prompt.
     *
     * @param game   current game instance
     * @param action resolved action view
     */
    public static void applyPostActionDanseMacabre(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        if (action.optionalBoolean("canceledBeforeResolution", false)
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
            return;
        }
        View actor = action.actingMinion();
        if (actor == null
                || !actor.optionalBoolean(Attributes.DANSE_MACABRE_UNLOCK, false)
                || actor.isAnyContested()
                || !isReady().test(game, actor)
                || !actor.optionalBoolean(Attributes.LOCKED, false)
                || !canPayBlood(1).test(game, actor)) {
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game,
                DANSE_MACABRE_UNLOCK_ACTION,
                actor.controllerId(),
                actor.id(),
                null);
    }

    /**
     * Builds {@code Dark Influences} ({@code 100493}): out-of-turn master, cost 2 pool; cancel a
     * minion card as it is played (cost not paid), ban that card definition ID from being played
     * again this turn via {@link Attributes#DARK_INFLUENCES_BANNED_CARDS}, and put this card in
     * play (where {@link GameView} intercepts the next card canceling another Methuselah's minion
     * card as it is played and burns Dark Influences instead).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder darkInfluences(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Dark Influences")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                currentActionIsMinionCard()))
                        .usable(canPayCardPool(2))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent() != null
                                    ? av.parent()
                                    : game.view().currentGameAction()
                                    .filter(ga -> !ga.id().equals(av.id()))
                                    .orElse(null);
                            if (parent != null) {
                                String canceledCardId = parent.definition().cardId()
                                        .or(() -> parent.provider().flatMap(v -> v.optionalString(Attributes.CARD_ID)))
                                        .orElse(null);
                                if (canceledCardId != null && !canceledCardId.isBlank()) {
                                    appendCsvToken(game.view(), Attributes.DARK_INFLUENCES_BANNED_CARDS, canceledCardId);
                                }
                            }
                            av.cancelParent();
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Dead Pool} ({@code 102299}): unique Lasombra master using counters; after a
     * vampire in combat with a Lasombra you control leaves the ready region, optionally add 1
     * counter via follow-up prompt; during a pre-resolution bleed action ({@code [ANK 20231124]})
     * or interactive referendum polling step, a controlled Lasombra may burn 1 counter for
     * {@code +2} bleed or {@code +2} minion votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deadPool(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String addCounterId = id + ":add_counter";
        return CardBuilder.create(id)
                .name("Dead Pool")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_LASOMBRA)
                .usesCounters()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(Clan.LASOMBRA)))
                .providedGameAction(optionalCounterPromptAction(
                        addCounterId,
                        "Dead Pool: Add 1 Counter",
                        "Choose whether to add 1 counter to Dead Pool"))
                .trigger(TriggerDefinitionBuilder.create(id + ":vampire_leave_ready")
                        .name("Dead Pool: Optionally Add 1 Counter When Opposing Vampire Leaves Ready in Combat")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> handleDeadPoolLeaveReady(game, trigger, context, addCounterId)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Dead Pool: Burn 1 Counter for +2 Bleed")
                        .use()
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isActingMinion(),
                                isBleedAction(),
                                inActionState(
                                        ActionState.DECLARED,
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED),
                                hasImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1)
                        .evaluate((game, av) -> resolveDeadPoolBleed(game, av)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Dead Pool: Burn 1 Counter for +2 Votes")
                        .use()
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReady(),
                                isPollingReferendum(),
                                hasImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                && game.view().currentReferendum()
                                .filter(ref -> !ref.isMinionAbstaining(subject.id()))
                                .isPresent())
                        .evaluate((game, av) -> resolveDeadPoolVotes(game, av)));
    }

    /**
     * Builds {@code Deal with the Devil} ({@code 100506}): discard your hand via
     * {@link PlayerView#discardCard(CardView)} and replace after discarding
     * ({@code [LSJ 20060620]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dealWithTheDevil(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Deal with the Devil")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<CardView> toDiscard = List.copyOf(player.hand());
                            for (CardView card : toDiscard) {
                                player.discardCard(card);
                            }
                            player.reconcile();
                        }));
    }

    /**
     * Builds {@code Demonstration} ({@code 100522}): unique Ventrue antitribu master, cost 1 pool;
     * lock during a political action referendum ({@code PRE_POLLING} or {@code POLLING}, non-auto-passed)
     * to cancel the votes and ballots of a chosen ready uncontested vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder demonstration(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Demonstration")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_VENTRUE_ANTITRIBU)
                .poolCost(1)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, controlsReadyClan(Clan.VENTRUE_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":silence")
                        .name("Demonstration: Lock to Cancel Vampire's Votes and Ballots")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING),
                                (game, subject) -> game != null && game.view().currentReferendum()
                                        .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                                        .isPresent(),
                                hasImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && !MasterCardHelpers.readyVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire whose votes and ballots to cancel")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> MasterCardHelpers.readyVampires(av.game()).stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> resolveDemonstrationSilence(game, av)));
    }

    /**
     * Builds {@code Depravity} ({@code 100526}): unique master, cost 1 pool; attach to a ready
     * uncontested vampire you control for {@code +1} strength, {@code +1} stealth on diablerie
     * actions, and prohibition on recruiting allies or employing retainers.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder depravity(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v);
        return CardBuilder.create(id)
                .name("Depravity")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .attributeEffect(Attributes.STRENGTH, 1)
                .actionModifier(LibraryActionModifiers.attachedStealthOnActionKind(ActionKind.DIABLERIE, 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> subject instanceof PlayerView p && game.views().anyMatch(
                                v -> p.id().equals(v.controllerId()) && validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control for Depravity")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> av.controllerId().equals(host.controllerId())
                                        && validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Destilaria Estrela da Paraíba} ({@code 102377}): unique Nosferatu location,
     * cost 1 pool; during an action directed at you or a card you control, lock this location to
     * give a Nosferatu you control {@code +1} intercept; if that Nosferatu blocks, you get
     * {@code +1} hand size during the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder destilariaEstrelaDaParaiba(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String combatCarryoverId = id + ":combat_hand_size";
        return CardBuilder.create(id)
                .name("Destilaria Estrela da Para\u00edba")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU)))
                .combatEffect(CombatEffectDefinition.builder(combatCarryoverId)
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                            effect.set(Attributes.COUNTERS, 1);
                            UUID ctrlId = subject.controllerId();
                            combat.addCombatHandSizeBonus(ctrlId, 1);
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl != null && !ctrl.isOusted() && ctrl.hand().size() < ctrl.effectiveHandSize()) {
                                game.queue().push(Events.drawToHandsize(ctrl.id()));
                            }
                        }))
                        .onCombatEnd((game, combat, effect) -> {
                            if (effect.optionalInteger(Attributes.COUNTERS, 0) > 0) {
                                effect.set(Attributes.COUNTERS, 0);
                                effect.subject().ifPresent(subject ->
                                        combat.addCombatHandSizeBonus(subject.controllerId(), -1));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Destilaria Estrela da Para\u00edba: Lock for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Destilaria Estrela da Para\u00edba")
                                .carryoversRequireSubjectBlock()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT,
                                        combatCarryoverId)))
                        .inPlayProvidedAbility()
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(isDirectedAtController(), isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isActiveInPlayPermanent(game, loc)
                                        && !loc.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Detection} ({@code 100533}): attach to any in-play Lasombra (ready or torpor);
     * host does not unlock as normal (compatible with Infernal per {@code [LSJ 20050114]}), may
     * burn 1 blood during controller's unlock phase to unlock, cannot cast votes or ballots, and
     * may burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder detection(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && vampireOfClan(Clan.LASOMBRA).test(game, v);
        return CardBuilder.create(id)
                .name("Detection")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.CANNOT_CAST_VOTES_OR_BALLOTS,
                        "Cannot cast votes or ballots from Detection"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game.views().anyMatch(v -> validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Lasombra for Detection")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Detection: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayBlood(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && subject.isInPlay()
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && subject.optionalBoolean(Attributes.LOCKED, false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            if (!isActiveInPlayPermanent(game, provider)
                                    || host == null
                                    || !host.isInPlay()
                                    || host.isAnyContested()
                                    || !provider.attachedToId().map(host.id()::equals).orElse(false)
                                    || !host.optionalBoolean(Attributes.LOCKED, false)
                                    || !canPayBlood(1).test(game, host)) {
                                return;
                            }
                            StandardGameActions.payBlood(host, 1);
                            host.set(Attributes.LOCKED, false);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Detection: Burn Detection")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(det -> StandardGameActions.burnPermanentToAshHeap(game, det))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    /**
     * Builds {@code Development} ({@code 100535}): trifle master; when drawing to replace this
     * card, controller may take a chosen card from their {@link Region#RESEARCH} area instead of
     * drawing from their library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder development(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Development")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate(StandardGameActions::discardPlayedMasterCard))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":research_draw")
                        .name("Development: Take Card from Research Area")
                        .use()
                        .optionalLibraryDrawSource()
                        .drawCauses(DrawCause.CARD_PLAY_REPLACEMENT)
                        .drawReplacementSelfDeclinable(true)
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && provider != null
                                && !player.researchArea().isEmpty()
                                && player.activeDrawContext()
                                .filter(ctx -> ctx.cause() == DrawCause.CARD_PLAY_REPLACEMENT
                                        && provider.id().equals(ctx.sourceCardId()))
                                .isPresent())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your research area to take instead of drawing from your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.RESEARCH)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).researchArea().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> resolveDevelopmentResearchDraw(game, av)));
    }

    /**
     * Builds {@code The Diamond Thunderbolt} ({@code 100543}): out-of-turn master playable on
     * your own turn when a vampire you control is about to change control or enter combat;
     * prevents the pending control change (when triggered on control change) and grants that
     * vampire {@code +1} blood (capped at capacity).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theDiamondThunderbolt(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("The Diamond Thunderbolt")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !eligibleDiamondThunderboltVampires(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose your vampire about to change control or enter combat for The Diamond Thunderbolt")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleDiamondThunderboltVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveDiamondThunderbolt(game, av)));
    }

    /**
     * Builds {@code Direct Intervention} ({@code 100545}): out-of-turn master, cost 1 pool;
     * cancel a minion card as it is played (cost not paid) and discard this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder directIntervention(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Direct Intervention")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                currentActionIsMinionCard()))
                        .usable(canPayCardPool(1))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Dirty Contract} ({@code 100546}): Samedi contract (burn option); choose any
     * Samedi and attach to any non-Nosferatu, non-Giovanni minion; the chosen Samedi can enter
     * combat with that minion as a {@code +1} stealth directed action requiring Samedi
     * ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dirtyContract(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return MasterCardHelpers.chosenVampireContract(
                id,
                "Dirty Contract",
                MasterCardHelpers.CLAN_SAMEDI,
                false,
                true,
                allOf(isVampire(), hasClan(Clan.SAMEDI)),
                allOf(isMinion(), anyOf(isReady(), isInTorpor()),
                        not(hasClan(Clan.NOSFERATU)), not(hasClan(Clan.GIOVANNI))),
                true);
    }

    /**
     * Builds {@code Dis Pater} ({@code 100548}): unique Giovanni master; once each action, when
     * a controlled ready Giovanni is about to successfully bleed your prey
     * ({@link ActionState#BLOCKS_DECLINED}, not diverted by Spying Mission), remove exactly 7
     * chosen cards from your ash heap from the game to give {@code +1} bleed and lock out
     * earlier-window effects via {@link Attributes#WOULD_BE_SUCCESSFUL_PHASE_ENTERED}
     * ({@code [LSJ 20050422]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder disPater(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Dis Pater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_GIOVANNI)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(Clan.GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Dis Pater: Remove 7 Ash Heap Cards for +1 Bleed")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                isBleedAction(),
                                inActionState(ActionState.BLOCKS_DECLINED),
                                hasImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable((game, provider, subject) -> isDisPaterUsable(game, provider, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose 7 cards from your ash heap to remove from the game for Dis Pater")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(7, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveDisPaterBleedBoost(game, av)));
    }

    /**
     * Builds {@code Dominion} ({@code 100574}): attach to any in-play Black Hand vampire (ready
     * or torpor, max 1 per vampire); vampires must burn 1 blood to attempt to block this Black
     * Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dominion(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && isBlackHand().test(game, v)
                && MasterLocationActions.countAttachedCards(v, id) < 1;
        return CardBuilder.create(id)
                .name("Dominion")
                .type(MasterCardHelpers.MASTER_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodCost(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (!isActiveInPlayPermanent(game, source)
                                || actor == null
                                || !actor.isInPlay()
                                || actor.isAnyContested()
                                || blocker == null
                                || !isVampire().test(game, blocker)) {
                            return 0;
                        }
                        return source.attachedToId().map(actor.id()::equals).orElse(false)
                                && isVampire().test(game, actor)
                                && isBlackHand().test(game, actor)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game.views().anyMatch(v -> validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Black Hand vampire for Dominion")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Double Spiral Corporation} ({@code 102378}): unique location; lock to discard
     * a chosen card from hand (when you have the opportunity outside cancel/nested actions); lock
     * during your influence phase for {@code +1} transfer; vampires can steal this location as a
     * directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder doubleSpiralCorporation(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Double Spiral Corporation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Double Spiral Corporation: Lock to Discard a Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                MasterShard2StubHelpersD::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && subject instanceof PlayerView p
                                && !p.hand().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card in your hand to discard with Double Spiral Corporation")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View loc = av.provider().orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            CardView chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                            && ctrl.id().equals(c.controllerId()))
                                    .orElse(null);
                            if (chosen == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            ctrl.discardCard(chosen);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Double Spiral Corporation: Lock for +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable(MasterShard2StubHelpersD::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> {
                            View loc = av.provider().orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                            game.reconcile();
                        }))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Double Spiral Corporation", isVampire(), null));
    }

    /**
     * Builds {@code Dreams of the Sphinx} ({@code 100588}): unique master, cost 1 pool, uses
     * counters; adds 1 counter each time locked and burns at 3 counters (including via state
     * check); lock for {@code +2} hand size until end of turn ({@code [LSJ 20100812]}), lock
     * during unlock phase with the Edge for {@code +1} pool, or lock to add 1 blood to a vampire
     * in your uncontrolled region ({@code [LSJ 20070516]}), guarded against cancel window and
     * out-of-opportunity plays ({@code [RTR 20040501]}, {@code [RBK 2-card-types]},
     * {@code [ANK 20200616]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dreamsOfTheSphinx(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Dreams of the Sphinx")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .usesCounters()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hand_size")
                        .name("Dreams of the Sphinx: +2 Hand Size")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                MasterShard2StubHelpersD::hasOpportunityForPlayerUse))
                        .usable(MasterShard2StubHelpersD::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> {
                            View card = av.provider().orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)) {
                                return;
                            }
                            ctrl.set(Attributes.TEMP_HAND_SIZE_EOT,
                                    ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 2);
                            LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx(game, card);
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Dreams of the Sphinx: Gain 1 Pool (Edge)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW))))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && Optional.of(subject.id()).equals(game.view().optionalId(Attributes.EDGE_HOLDER)))
                        .evaluate((game, av) -> {
                            View card = av.provider().orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)
                                    || !Optional.of(ctrl.id()).equals(game.view().optionalId(Attributes.EDGE_HOLDER))) {
                                return;
                            }
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx(game, card);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Dreams of the Sphinx: +1 Blood to Uncontrolled Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                MasterShard2StubHelpersD::hasOpportunityForPlayerUse))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && !uncontrolledVampireIds(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region to add 1 blood to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledVampireIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveDreamsOfTheSphinxAddBlood(game, av)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_at_three")
                        .name("Dreams of the Sphinx: Burn at 3 Counters")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActiveInPlayPermanent(game, card)
                                        && card.optionalInteger(Attributes.COUNTERS, 0) >= 3)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Drop Point Network} ({@code 100590}): master, cost 1 pool, requires a ready
     * Black Hand vampire; remove exactly 7 chosen cards in your ash heap from the game to search
     * your library for a minion card (fail-to-find safe), reveal it to all players, move it to
     * hand, shuffle library, and open follow-up prompt {@code 100590:discard} to choose 1 card
     * from hand to discard.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dropPointNetwork(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String discardPromptId = id + ":discard";
        return CardBuilder.create(id)
                .name("Drop Point Network")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand())),
                                (game, subject) -> subject instanceof PlayerView p && p.ashHeap().size() >= 7))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose 7 cards from your ash heap to remove from the game for Drop Point Network")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(7, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion card from your library for Drop Point Network (or none to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.libraryMatching(
                                        av.game(), av.controllerId(), MasterCardHelpers::isMinionLibraryCard))
                                .build())
                        .evaluate((game, av) -> resolveDropPointNetwork(game, av, discardPromptId)))
                .providedGameAction(GameActionDefinitionBuilder.create(discardPromptId)
                        .name("Drop Point Network: Discard a Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card in your hand to discard for Drop Point Network")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                            && ctrl.id().equals(c.controllerId()))
                                    .ifPresent(chosen -> {
                                        ctrl.discardCard(chosen);
                                        game.reconcile();
                                    });
                        }));
    }

    // =========================================================================
    // Private Card Resolvers & Shared Predicates
    // =========================================================================

    private static GameActionDefinitionBuilder optionalCounterPromptAction(
            String actionId, String actionName, String promptDescription) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description(promptDescription)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPTION_ADD, "Add 1 counter"),
                                new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String opt = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                    if (!OPTION_ADD.equals(opt)) {
                        return;
                    }
                    View target = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .or(av::provider)
                            .orElse(null);
                    if (isActiveInPlayPermanent(game, target)) {
                        target.set(Attributes.COUNTERS, target.optionalInteger(Attributes.COUNTERS, 0) + 1);
                        game.reconcile();
                    }
                });
    }

    private static void handleTheDamnedActionResolved(
            Game game, net.vekn.vtes.triggers.Trigger trigger, TriggerContext context) {
        View damned = trigger.source(game).orElse(null);
        if (!isActiveInPlayPermanent(game, damned)) {
            return;
        }
        String outcomeName = context.metadata().get(TriggerContext.META_ACTION_OUTCOME);
        if (!ActionOutcome.SUCCESSFUL.name().equals(outcomeName)) {
            return;
        }
        UUID actionId = context.subjectId();
        if (actionId == null || !game.hasView(actionId)
                || !(game.getView(actionId) instanceof ActionView action)) {
            return;
        }
        if (action.actionKind() != ActionKind.BLEED) {
            return;
        }
        UUID hostId = damned.attachedToId().orElse(null);
        if (hostId == null || !hostId.equals(action.actingMinionId())) {
            return;
        }
        View host = action.actingMinion();
        if (host != null && host.isInPlay() && host.optionalInteger(Attributes.BLOOD, 0) > 0) {
            StandardGameActions.payBlood(host, 1);
            game.reconcile();
        }
    }

    private static void resolveDanseMacabreUnlock(Game game, GameActionView av) {
        String opt = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
        if (!OPTION_UNLOCK.equals(opt)) {
            return;
        }
        View actor = av.subject().orElse(null);
        if (actor == null
                || !actor.optionalBoolean(Attributes.DANSE_MACABRE_UNLOCK, false)
                || actor.isAnyContested()
                || !isReady().test(game, actor)
                || !actor.optionalBoolean(Attributes.LOCKED, false)
                || !canPayBlood(1).test(game, actor)) {
            return;
        }
        StandardGameActions.payBlood(actor, 1);
        actor.set(Attributes.LOCKED, false);
        actor.set(Attributes.DANSE_MACABRE_UNLOCK, (String) null);
        game.reconcile();
    }

    private static void handleDeadPoolLeaveReady(
            Game game, net.vekn.vtes.triggers.Trigger trigger, TriggerContext context, String addCounterId) {
        UUID leavingId = context.subjectId();
        if (leavingId == null || !game.hasView(leavingId)) {
            return;
        }
        View leaving = game.getView(leavingId);
        if (!isVampire().test(game, leaving)) {
            return;
        }
        trigger.source(game)
                .filter(dp -> isActiveInPlayPermanent(game, dp))
                .ifPresent(dp -> game.view().currentCombat()
                        .filter(combat -> combat.isCombatant(leavingId))
                        .map(combat -> combat.opposingMinionId(leavingId))
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(opp -> dp.controllerId().equals(opp.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(opp -> hasClan(Clan.LASOMBRA).test(game, opp))
                        .ifPresent(ignored -> StandardGameActions.openFollowUpPrompt(
                                game,
                                addCounterId,
                                dp.controllerId(),
                                dp.controllerId(),
                                null,
                                Map.of(Attributes.TARGET_CARD, dp.id().toString()))));
    }

    private static void resolveDeadPoolBleed(Game game, GameActionView av) {
        View dp = av.provider().orElse(null);
        ActionView action = game.view().currentAction().orElse(null);
        if (!isActiveInPlayPermanent(game, dp) || action == null || action.actionKind() != ActionKind.BLEED) {
            return;
        }
        int counters = dp.optionalInteger(Attributes.COUNTERS, 0);
        if (counters < 1) {
            return;
        }
        dp.set(Attributes.COUNTERS, counters - 1);
        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 2);
        game.view().appendActionLogDetail(
                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                "+2 bleed");
        game.reconcile();
    }

    private static void resolveDeadPoolVotes(Game game, GameActionView av) {
        View dp = av.provider().orElse(null);
        View vamp = av.subject().orElse(null);
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        if (!isActiveInPlayPermanent(game, dp)
                || vamp == null
                || vamp.isAnyContested()
                || ref == null
                || ref.state() != ReferendumState.POLLING
                || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                || ref.isMinionAbstaining(vamp.id())) {
            return;
        }
        int counters = dp.optionalInteger(Attributes.COUNTERS, 0);
        if (counters < 1) {
            return;
        }
        dp.set(Attributes.COUNTERS, counters - 1);
        ref.addMinionBonusVotes(vamp.id(), 2);
        game.reconcile();
    }

    private static void resolveDemonstrationSilence(Game game, GameActionView av) {
        View demo = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        if (!isUnlockedActivePermanentControlledBy(game, demo, ctrl)
                || ref == null
                || ref.actionId().isEmpty()
                || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                || (ref.state() != ReferendumState.PRE_POLLING && ref.state() != ReferendumState.POLLING)) {
            return;
        }
        View target = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .orElse(null);
        if (target == null) {
            return;
        }
        demo.set(Attributes.LOCKED, true);
        ref.cancelMinionVotesAndAbstain(target.id(), "Demonstration");
        game.reconcile();
    }

    private static void resolveDevelopmentResearchDraw(Game game, GameActionView av) {
        PlayerView player = av.controller().as(PlayerView.class);
        Optional<UUID> chosenOpt = av.optionalId(Attributes.TARGET_CARD);
        if (chosenOpt.isPresent() && game.hasView(chosenOpt.get())) {
            CardView chosen = MasterCardHelpers.findCardView(game, chosenOpt.get()).orElse(null);
            if (chosen != null
                    && chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.RESEARCH
                    && player.id().equals(chosen.ownerId())) {
                chosen.set(Attributes.INDEX, player.hand().size());
                chosen.moveTo(Region.HAND);
                player.reconcile();
                game.reconcile();
                return;
            }
        }
        StandardGameActions.declineCurrentDrawReplacement(player, av);
    }

    private static List<UUID> eligibleDiamondThunderboltVampires(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        Set<UUID> candidates = new LinkedHashSet<>();
        GameView gv = game.view();
        String pendingKind = gv.optionalString(Attributes.DIAMOND_THUNDERBOLT_PENDING_KIND).orElse("");
        if (KIND_CONTROL_CHANGE.equalsIgnoreCase(pendingKind) || KIND_COMBAT.equalsIgnoreCase(pendingKind)) {
            gv.optionalId(Attributes.DIAMOND_THUNDERBOLT_PENDING_MINION)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> isControlledInPlayVampire(game, playerId, v))
                    .map(View::id)
                    .ifPresent(candidates::add);
        }
        gv.currentAction().ifPresent(action -> {
            if (action.state() == ActionState.ACTION_BLOCKED) {
                addIfControlledInPlayVampire(game, playerId, action.actingMinion(), candidates);
                action.blockingMinion().ifPresent(b -> addIfControlledInPlayVampire(game, playerId, b, candidates));
            } else if (action.state() == ActionState.BLOCKS_DECLINED
                    && action.actionKind() == ActionKind.ENTER_COMBAT) {
                addIfControlledInPlayVampire(game, playerId, action.actingMinion(), candidates);
                action.targetMinion().ifPresent(t -> addIfControlledInPlayVampire(game, playerId, t, candidates));
            }
        });
        return List.copyOf(candidates);
    }

    private static void resolveDiamondThunderbolt(Game game, GameActionView av) {
        UUID playerId = av.controllerId();
        List<UUID> eligible = eligibleDiamondThunderboltVampires(game, playerId);
        View target = av.optionalId(Attributes.TARGET_MINION)
                .filter(eligible::contains)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> isControlledInPlayVampire(game, playerId, v))
                .orElse(null);
        if (target != null) {
            GameView gv = game.view();
            boolean isControlChange = KIND_CONTROL_CHANGE.equalsIgnoreCase(
                    gv.optionalString(Attributes.DIAMOND_THUNDERBOLT_PENDING_KIND).orElse(""))
                    && gv.optionalId(Attributes.DIAMOND_THUNDERBOLT_PENDING_MINION)
                    .map(target.id()::equals)
                    .orElse(false);
            if (isControlChange) {
                target.set(Attributes.DIAMOND_THUNDERBOLT_PREVENTED_CONTROL_CHANGE, true);
            }
            StandardGameActions.gainBloodCapped(target, 1);
        }
        StandardGameActions.discardPlayedMasterCard(game, av);
        game.reconcile();
    }

    private static boolean isDisPaterUsable(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView player)
                || !player.id().equals(provider.controllerId())
                || player.ashHeap().size() < 7) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCKS_DECLINED
                || action.actionKind() != ActionKind.BLEED
                || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)
                || action.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(""))) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null
                || !actor.isInPlay()
                || actor.isAnyContested()
                || !isReady().test(game, actor)
                || !player.id().equals(actor.controllerId())
                || !vampireOfClan(Clan.GIOVANNI).test(game, actor)) {
            return false;
        }
        PlayerView prey = MasterCardHelpers.preyOf(game, player.id())
                .filter(p -> !p.isOusted())
                .orElse(null);
        return prey != null && Objects.equals(prey.id(), action.effectiveTargetPlayerId().orElse(null));
    }

    private static void resolveDisPaterBleedBoost(Game game, GameActionView av) {
        View card = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isDisPaterUsable(game, card, ctrl)) {
            return;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return;
        }
        if (!removeExactAshHeapCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7)) {
            return;
        }
        card.set(Attributes.OPTION, action.id().toString());
        action.set(Attributes.WOULD_BE_SUCCESSFUL_PHASE_ENTERED, true);
        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
        game.reconcile();
    }

    private static void resolveDreamsOfTheSphinxAddBlood(Game game, GameActionView av) {
        View card = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)) {
            return;
        }
        View target = av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v))
                .orElse(null);
        if (target == null) {
            return;
        }
        target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
        LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx(game, card);
        game.reconcile();
    }

    private static void resolveDropPointNetwork(Game game, GameActionView av, String discardPromptId) {
        PlayerView ctrl = game.view().player(av.controllerId());
        boolean paidAshHeap = removeExactAshHeapCards(
                game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7);
        if (paidAshHeap) {
            av.optionalId(Attributes.TARGET_CARD)
                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                    .filter(found -> found.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                            && ctrl.id().equals(found.ownerId())
                            && found.optionalCard().map(MasterCardHelpers::isMinionLibraryCard).orElse(false))
                    .ifPresent(found -> {
                        found.set(Attributes.INDEX, ctrl.hand().size());
                        found.moveTo(Region.HAND);
                        String revealedName = found.optionalCard().map(Card::name).orElse("minion card");
                        game.view().appendActionLogDetail(
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                "Revealed " + revealedName + " to all players");
                        ctrl.reconcile();
                    });
            ctrl.shuffle(ctrl.library());
        }
        StandardGameActions.discardPlayedMasterCard(game, av);
        if (paidAshHeap && !ctrl.hand().isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, discardPromptId, ctrl.id(), ctrl.id(), null);
        }
        game.reconcile();
    }

    private static boolean removeExactAshHeapCards(Game game, PlayerView ctrl, String csvIds, int required) {
        Set<UUID> seen = new LinkedHashSet<>();
        List<CardView> toRemove = new ArrayList<>();
        for (UUID uid : MasterCardHelpers.parseUuidList(csvIds)) {
            if (!seen.add(uid)) {
                continue;
            }
            MasterCardHelpers.findCardView(game, uid)
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrl.id().equals(c.ownerId()))
                    .ifPresent(toRemove::add);
        }
        if (toRemove.size() != required) {
            return false;
        }
        for (CardView card : toRemove) {
            card.moveTo(Region.REMOVED);
        }
        ctrl.reconcile();
        return true;
    }

    private static List<UUID> ashHeapIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream().map(View::id).toList();
    }

    private static List<UUID> uncontrolledVampireIds(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isControlledInPlayVampire(Game game, UUID playerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && playerId.equals(v.controllerId())
                && isVampire().test(game, v);
    }

    private static void addIfControlledInPlayVampire(Game game, UUID playerId, View v, Set<UUID> sink) {
        if (isControlledInPlayVampire(game, playerId, v)) {
            sink.add(v.id());
        }
    }

    private static void appendCsvToken(View target, String attribute, String token) {
        String existing = target.optionalString(attribute).orElse("");
        if (MasterCardHelpers.containsToken(existing, token)) {
            return;
        }
        target.set(attribute, existing.isBlank() ? token : existing + "," + token);
    }

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static boolean hasOpportunityForPlayerUse(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            CombatView combat = gv.currentCombat().get();
            return combat.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            ReferendumView ref = gv.currentReferendum().get();
            return ref.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            ActionView act = gv.currentAction().get();
            return act.impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(player.id()::equals).orElse(true);
    }
}
