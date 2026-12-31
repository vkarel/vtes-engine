package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Wave 3 Event card implementations (10 action, hunt, combat, and discard-hook Event cards)
 * together with their resolution-time follow-up decision definitions.
 */
public final class EventCardsWave3 {

    /**
     * Follow-up prompt ID for {@code White Nights Massacre} ({@code 102178}): choose one vampire
     * in torpor to burn.
     */
    public static final String WNM_CHOOSE_TORPOR = "102178:choose_torpor";

    /**
     * Follow-up prompt ID for {@code White Nights Massacre} ({@code 102178}): choose a ready
     * unlocked werewolf ally you control to lock in order to burn all vampires in torpor.
     */
    public static final String WNM_LOCK_WEREWOLF = "102178:lock_werewolf";

    private static final String OPT_BURN_NONE = "BURN_NONE";
    private static final String OPT_BURN_ONE = "BURN_ONE";
    private static final String OPT_LOCK_WEREWOLF_BURN_ALL = "LOCK_WEREWOLF_BURN_ALL";
    private static final String OPT_DISCARD_WNM_BURN_ALL = "DISCARD_WNM_BURN_ALL";

    private EventCardsWave3() {
    }

    /**
     * Returns all follow-up decision {@link GameActionDefinition}s required by Wave 3 Event cards.
     *
     * @return immutable list of follow-up game action definitions
     */
    public static List<GameActionDefinition> followUpDefinitions() {
        return List.of(
                wnmChooseTorpor(),
                wnmLockWerewolf());
    }

    /**
     * Builds {@code Dr. Marisa Fletcher, CDC} ({@code 100577}):
     * {@code Government. During your unlock phase, add two counters to this card from the blood
     * bank. When a vampire with capacity less than X is blocked while hunting, where X is the
     * number of counters on this card, burn that vampire and all the counters on this card.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder drMarisaFletcherCdc(String id) {
        return CardBuilder.create(id)
                .name("Dr. Marisa Fletcher, CDC")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counters")
                        .name("Dr. Marisa Fletcher, CDC: Add 2 Counters")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, p)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isActiveInPlay()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            int next = provider.optionalInteger(Attributes.COUNTERS, 0) + 2;
                            provider.set(Attributes.COUNTERS, next);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "added 2 counters (now " + next + ")");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code FBI Special Affairs Division} ({@code 100709}):
     * {@code Government. If an ally is burned in combat with an acting vampire, add 1 counter to
     * this card and inflict 2 unpreventable environmental damage on the acting vampire after the
     * combat ends. If this card has 4 counters, burn it.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder fbiSpecialAffairsDivision(String id) {
        return CardBuilder.create(id)
                .name("FBI Special Affairs Division")
                .type(CardTypes.EVENT)
                .trigger(TriggerDefinitionBuilder.create(id + ":ally_burned_in_combat")
                        .name("FBI Special Affairs Division: Track Burned Ally in Combat")
                        .onCardBurned()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    UUID burnedId = context.subjectId();
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (burnedId == null || combat == null || !game.hasView(burnedId)) {
                                        return;
                                    }
                                    // [ANK 20180913-2]: ally must be the defending combatant against an acting vampire
                                    if (!burnedId.equals(combat.defendingMinionId())) {
                                        return;
                                    }
                                    View burned = game.getView(burnedId);
                                    View acting = game.hasView(combat.actingMinionId())
                                            ? game.getView(combat.actingMinionId())
                                            : null;
                                    if (!isAlly().test(game, burned)
                                            || acting == null
                                            || !isVampire().test(game, acting)) {
                                        return;
                                    }
                                    if (combat.optionalBoolean(Attributes.FBI_SAD_TRIGGERED, false)) {
                                        return;
                                    }
                                    combat.set(Attributes.FBI_SAD_TRIGGERED, true);
                                    combat.set(Attributes.FBI_SAD_SOURCE_ID, card.id());
                                    int next = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                    card.set(Attributes.COUNTERS, next);
                                    boolean burnedSelf = next >= 4;
                                    if (burnedSelf) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    }
                                    game.view().recordActionStatusLog(
                                            card.controllerId(),
                                            card.id(),
                                            id + ":ally_burned_in_combat",
                                            "FBI Special Affairs Division",
                                            "added 1 counter (" + next + "/4)"
                                                    + (burnedSelf ? " — burned" : ""));
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Fueled by Heart's Blood} ({@code 100796}):
     * {@code Gehenna. Do not replace until a vampire commits diablerie. This card comes into play
     * with 10 counters. After another Gehenna event is played, burn 1 counter from this card.
     * Blood hunts cannot be called on vampires with capacity greater than the number of counters
     * on this card who diablerize a younger vampire.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder fueledByHeartsBlood(String id) {
        return CardBuilder.create(id)
                .name("Fueled by Heart's Blood")
                .type(CardTypes.EVENT)
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .delayedReplacementUntilCondition(EventCardHelpers.COND_DIABLERIE)
                        .assignable(isPlayer())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> card.set(Attributes.COUNTERS, 10))));
    }

    /**
     * Builds {@code Hunger Moon} ({@code 100944}):
     * {@code If a vampire successfully hunts, move 1 blood from that vampire to this card after
     * resolution. Burn this card if it has 5 blood.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder hungerMoon(String id) {
        return CardBuilder.create(id)
                .name("Hunger Moon")
                .type(CardTypes.EVENT)
                .trigger(TriggerDefinitionBuilder.create(id + ":hunt_resolved")
                        .name("Hunger Moon: Move 1 Blood After Successful Hunt")
                        .type(TriggerType.HUNT_RESOLVED)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    // [LSJ 20050720-2]: if vampire gains 0 blood, hunt is not successful
                                    if (context.huntBloodGained() <= 0 || context.subjectId() == null
                                            || !game.hasView(context.subjectId())) {
                                        return;
                                    }
                                    View hunter = game.getView(context.subjectId());
                                    if (!hunter.isInReadyRegion()
                                            || !isVampire().test(game, hunter)
                                            || hunter.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(hunter, 1);
                                    int nextBlood = card.optionalInteger(Attributes.BLOOD, 0) + 1;
                                    card.set(Attributes.BLOOD, nextBlood);
                                    boolean burned = nextBlood >= 5;
                                    if (burned) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    }
                                    String name = hunter.optionalCard().map(Card::name).orElse("Vampire");
                                    game.view().recordActionStatusLog(
                                            card.controllerId(),
                                            card.id(),
                                            id + ":hunt_resolved",
                                            "Hunger Moon",
                                            "moved 1 blood from " + name + " (" + nextBlood + "/5)"
                                                    + (burned ? " — Hunger Moon burned" : ""));
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Inconnu Tutelage} ({@code 100970}):
     * {@code Inconnu. A Methuselah may spend four transfers and remove a vampire in his or her
     * uncontrolled region from the game to search for any card in his or her library and put it
     * in his or her hand (discarding and shuffling afterward).}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder inconnuTutelage(String id) {
        return CardBuilder.create(id)
                .name("Inconnu Tutelage")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":tutor")
                        .name("Inconnu Tutelage: Spend 4 Transfers & Remove Uncontrolled Vampire to Search Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.INFLUENCE).test(game, p)
                                && inWindow(GameWindow.INFLUENCE_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && p.transfers() >= 4
                                && game.view().currentGameAction().isEmpty()
                                && !p.library().isEmpty()
                                && p.uncontrolled().stream().anyMatch(v -> isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in your uncontrolled region to remove from the game")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    if (p == null) {
                                        return List.of();
                                    }
                                    return p.uncontrolled().stream()
                                            .filter(v -> isVampire().test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your library to put into your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    if (p == null) {
                                        return List.of();
                                    }
                                    return p.library().stream().map(View::id).toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            View libCard = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || player == null || player.transfers() < 4
                                    || vamp == null || !vamp.isInRegion(Region.UNCONTROLLED)
                                    || libCard == null || !libCard.isInRegion(Region.LIBRARY)) {
                                return;
                            }
                            player.set(Attributes.TRANSFERS, player.transfers() - 4);
                            vamp.moveTo(Region.REMOVED);
                            libCard.moveTo(Region.HAND);
                            libCard.set(Attributes.INDEX, player.hand().size());
                            CryptCardHelpers.shuffleLibrary(player);
                            player.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "spent 4 transfers, removed an uncontrolled vampire, searched library");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code NRA PAC} ({@code 101305}):
     * {@code Government. Any minion who successfully performs an equip action unlocks at the end
     * of the turn.}
     * <p>
     * Enforced directly in {@link GameEventHandler} upon successful {@link ActionKind#EQUIP}
     * resolution ({@code [LSJ 20061218]}, {@code [LSJ 20080619]}).
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder nraPac(String id) {
        return CardBuilder.create(id)
                .name("NRA PAC")
                .type(CardTypes.EVENT)
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code NSA Trio} ({@code 101306}):
     * {@code Government. During the first combat between an acting vampire and a blocking vampire
     * each turn, neither combatant may end combat as a strike in the first round. A Methuselah may
     * use a discard phase action to burn this card if his or her minions attempted no actions in
     * the current turn.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder nsaTrio(String id) {
        return CardBuilder.create(id)
                .name("NSA Trio")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("NSA Trio: Use Discard Phase Action to Burn")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject instanceof PlayerView p
                                && inPhase(Phase.DISCARD).test(game, p)
                                && inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && p.discardActions() >= 1
                                && game.view().currentGameAction().isEmpty()
                                && game.view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0) == 0)
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay()
                                    || player == null || player.discardActions() < 1) {
                                return;
                            }
                            player.set(Attributes.DISCARD_ACTIONS, player.discardActions() - 1);
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned NSA Trio (no minion actions attempted this turn)");
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Port Authority} ({@code 101420}):
     * {@code Government. When a Methuselah uses a discard phase action to discard a card, he or
     * she doesn't draw to replace that card until his or her next unlock phase.}
     * <p>
     * Enforced directly in {@code StandardMinionLifecycleActions.discardCard()}
     * ({@code [ANK 20200629-2]}, {@code [LSJ 20091208]}).
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder portAuthority(String id) {
        return CardBuilder.create(id)
                .name("Port Authority")
                .type(CardTypes.EVENT)
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code Scourge of the Enochians} ({@code 101697}):
     * {@code During your discard phase, you can burn a vampire with capacity 2 or less, and your
     * predator takes control of this card (even if you do not burn a vampire).}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder scourgeOfTheEnochians(String id) {
        return CardBuilder.create(id)
                .name("Scourge of the Enochians")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pass_to_predator")
                        .name("Scourge of the Enochians: Pass Control to Predator")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isScourgeDiscardUsable(game, provider, subject))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            PlayerView predator = player != null ? player.predator() : null;
                            if (provider == null || !provider.isActiveInPlay()
                                    || predator == null || predator.isOusted()) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            provider.set(Attributes.CONTROLLER, predator.id());
                            provider.syncProvidedGameActions();
                            game.reconcile();
                            String predatorName = predator.optionalString(Attributes.PLAYER_NAME).orElse("predator");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "passed control to " + predatorName);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_and_pass")
                        .name("Scourge of the Enochians: Burn Capacity 2 or Less Vampire & Pass to Predator")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isScourgeDiscardUsable(game, provider, subject)
                                && !scourgeEligibleVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity 2 or less to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> scourgeEligibleVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            PlayerView predator = player != null ? player.predator() : null;
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (provider == null || !provider.isActiveInPlay()
                                    || predator == null || predator.isOusted()
                                    || target == null || (!target.isInReadyRegion() && !target.isInTorpor())) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            String vampName = target.optionalCard().map(Card::name).orElse("Vampire");
                            game.queue().push(Events.changeMinionRegion(
                                    target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            provider.set(Attributes.CONTROLLER, predator.id());
                            provider.syncProvidedGameActions();
                            game.reconcile();
                            String predatorName = predator.optionalString(Attributes.PLAYER_NAME).orElse("predator");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned " + vampName + " and passed control to " + predatorName);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer()));
    }

    /**
     * Builds {@code White Nights Massacre} ({@code 102178}):
     * {@code Transient. During your next discard phase, you must burn this card, and you may
     * either burn a vampire in torpor or, by locking a ready werewolf ally you control or
     * discarding a White Nights Massacre from your hand, burn all vampires in torpor.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder whiteNightsMassacre(String id) {
        return CardBuilder.create(id)
                .name("White Nights Massacre")
                .type(CardTypes.EVENT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":massacre")
                        .name("White Nights Massacre: Burn Card & Optionally Burn Torpor Vampires")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView p
                                && p.id().equals(provider.controllerId())
                                && inPhase(Phase.DISCARD).test(game, p)
                                && inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                                && isActivePlayer().test(game, p)
                                && game.view().currentGameAction().isEmpty())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to resolve White Nights Massacre")
                                .options(av -> {
                                    Game g = av.game();
                                    PlayerView p = g.view().player(av.controllerId());
                                    boolean hasTorpor = !torporVampires(g).isEmpty();
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPT_BURN_NONE, "Burn White Nights Massacre only"));
                                    if (hasTorpor) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                OPT_BURN_ONE, "Burn one vampire in torpor"));
                                        if (p != null && g.views().anyMatch(v ->
                                                EventCardHelpers.isReadyUnlockedWerewolfAlly(g, v, p.id()))) {
                                            items.add(new ArgumentPromptSpec.OptionItem(
                                                    OPT_LOCK_WEREWOLF_BURN_ALL,
                                                    "Lock a ready werewolf ally to burn all vampires in torpor"));
                                        }
                                        if (p != null && p.hand().stream().anyMatch(c -> c.hasCardId("102178"))) {
                                            items.add(new ArgumentPromptSpec.OptionItem(
                                                    OPT_DISCARD_WNM_BURN_ALL,
                                                    "Discard a White Nights Massacre from hand to burn all vampires in torpor"));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            PlayerView player = game.view().player(av.controllerId());
                            if (provider == null || !provider.isActiveInPlay() || player == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            String opt = av.optionalString(Attributes.OPTION).orElse(OPT_BURN_NONE);
                            if (OPT_BURN_ONE.equals(opt) && !torporVampires(game).isEmpty()) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, WNM_CHOOSE_TORPOR, player.id(), player.id(), null, Map.of());
                            } else if (OPT_LOCK_WEREWOLF_BURN_ALL.equals(opt)
                                    && game.views().anyMatch(v ->
                                    EventCardHelpers.isReadyUnlockedWerewolfAlly(game, v, player.id()))) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, WNM_LOCK_WEREWOLF, player.id(), player.id(), null, Map.of());
                            } else if (OPT_DISCARD_WNM_BURN_ALL.equals(opt)) {
                                CardView wnmInHand = player.hand().stream()
                                        .filter(c -> c.hasCardId("102178"))
                                        .findFirst()
                                        .orElse(null);
                                if (wnmInHand != null) {
                                    player.discardCard(wnmInHand.id());
                                    player.enqueueDrawContext(DrawContext.discardReplacement(
                                            wnmInHand.id(), "102178"));
                                    GameEventHandler.enqueueDrawToHandSize(game, player.id());
                                    int burned = burnAllTorporVampires(game);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "discarded White Nights Massacre and burned " + burned
                                                    + " vampire(s) in torpor");
                                }
                            } else {
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned White Nights Massacre");
                            }
                            game.reconcile();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())
                        // Wait until controller's NEXT discard phase before becoming mandatory
                        .evaluate((game, av) -> av.provider().ifPresent(View::markUsedThisTurn)));
    }

    // -------------------------------------------------------------------------
    // Follow-Up Decision Definitions
    // -------------------------------------------------------------------------

    private static GameActionDefinition wnmChooseTorpor() {
        return GameActionDefinitionBuilder.create(WNM_CHOOSE_TORPOR)
                .name("White Nights Massacre: Burn a Vampire in Torpor")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire in torpor to burn")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> torporVampires(av.game()))
                        .build())
                .evaluate((game, av) -> {
                    View target = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (target == null || !target.isInTorpor()) {
                        return;
                    }
                    String name = target.optionalCard().map(Card::name).orElse("Vampire");
                    game.queue().push(Events.changeMinionRegion(
                            target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "burned " + name + " in torpor");
                    game.reconcile();
                })
                .build();
    }

    private static GameActionDefinition wnmLockWerewolf() {
        return GameActionDefinitionBuilder.create(WNM_LOCK_WEREWOLF)
                .name("White Nights Massacre: Lock Werewolf Ally to Burn All Torpor Vampires")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready werewolf ally you control to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> EventCardHelpers.isReadyUnlockedWerewolfAlly(
                                        av.game(), v, av.controllerId()))
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    View wolf = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (wolf == null
                            || !EventCardHelpers.isReadyUnlockedWerewolfAlly(game, wolf, av.controllerId())) {
                        return;
                    }
                    wolf.set(Attributes.LOCKED, true);
                    int burned = burnAllTorporVampires(game);
                    String wolfName = wolf.optionalCard().map(Card::name).orElse("Werewolf");
                    game.view().appendActionLogDetail(
                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                            "locked " + wolfName + " and burned " + burned + " vampire(s) in torpor");
                    game.reconcile();
                })
                .build();
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    private static boolean isScourgeDiscardUsable(Game game, View provider, View subject) {
        if (provider == null || !provider.isActiveInPlay() || provider.isUsedThisTurn()
                || !(subject instanceof PlayerView p)
                || !p.id().equals(provider.controllerId())
                || !inPhase(Phase.DISCARD).test(game, p)
                || !inWindow(GameWindow.DISCARD_PHASE).test(game, p)
                || !isActivePlayer().test(game, p)
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        PlayerView predator = p.predator();
        return predator != null && !predator.isOusted();
    }

    private static List<UUID> scourgeEligibleVampires(Game game) {
        return game.views()
                .filter(v -> (v.isInReadyRegion() || v.isInTorpor())
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() <= 2)
                .map(View::id)
                .toList();
    }

    private static List<UUID> torporVampires(Game game) {
        return game.views()
                .filter(v -> v.isInTorpor()
                        && !v.isAnyContested()
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static int burnAllTorporVampires(Game game) {
        List<UUID> targets = torporVampires(game);
        for (UUID id : targets) {
            game.queue().push(Events.changeMinionRegion(
                    id, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
        }
        return targets.size();
    }
}
