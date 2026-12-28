package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations of the H–K Action Shard 4 stubs ({@code Hatchling},
 * {@code Hourglass of the Mind}, {@code Illusory Resources}, {@code Imperial Decree},
 * {@code Inquisition}, {@code Judgment: Death to the Brujah!},
 * {@code Khazar's Diary (Endless Night)}, {@code Kiss of Lachesis}, and {@code Leech}).
 */
public final class ActionShard4StubHelpersHtoK {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionShard4StubHelpersHtoK() {
    }

    // =========================================================================
    // 1. 100892 Hatchling
    // =========================================================================

    /**
     * Builds {@code Hatchling} ({@code 100892}): Gargoyle, 2 blood, +1 stealth undirected action
     * requiring a non-sterile Gargoyle. Puts this card into play as a non-unique ({@code [LSJ 20100221]})
     * 1-capacity Gargoyle of the acting Gargoyle's sect with basic Visceratika {@code [vis]} and
     * 1 blood from the bank; cannot act this turn; once per game during controller's unlock phase,
     * may burn 1 blood to gain Flight {@code [FLIGHT]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hatchling(String id) {
        return CardBuilder.create(id)
                .name("Hatchling")
                .type(CardTypes.ACTION)
                .clan("Gargoyle")
                .capacity(1)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    if (actor == null || card == null) {
                                        return;
                                    }
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.NON_CONTESTING, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.CLAN, Clan.GARGOYLE.displayName());
                                    card.set(Attributes.SECT, sect.name());
                                    card.set(Disciplines.VISCERATIKA, DisciplineLevel.INFERIOR);
                                    card.set(Attributes.BLOOD, 1);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.HATCHLING_FLIGHT_USED, false);
                                    card.moveTo(Region.READY);
                                    TimedMinionRestrictions.apply(
                                            card, MinionRestriction.CANNOT_ACT,
                                            EffectDuration.END_OF_TURN,
                                            action.actingPlayerId(), id);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                }))
                        .assignable(allOf(vampireOfClan(Clan.GARGOYLE), isNonSterile()))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":gain_flight")
                        .name("Hatchling: Burn 1 Blood to Gain Flight")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && s != null
                                        && s.optionalInteger(Attributes.BLOOD, 0) >= 1))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && !provider.optionalBoolean(Attributes.HATCHLING_FLIGHT_USED, false)
                                && subject != null
                                && provider.id().equals(subject.id()))
                        .evaluate((game, av) -> {
                            View hatchling = av.subject().orElse(null);
                            if (hatchling == null
                                    || !hatchling.isInPlay()
                                    || hatchling.isAnyContested()
                                    || hatchling.optionalBoolean(Attributes.HATCHLING_FLIGHT_USED, false)
                                    || hatchling.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(hatchling, 1);
                            hatchling.set(Attributes.HATCHLING_FLIGHT_USED, true);
                            hatchling.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 2. 100941 Hourglass of the Mind
    // =========================================================================

    /**
     * Builds {@code Hourglass of the Mind} ({@code 100941}): +1 stealth undirected action.
     * {@code [pot]} Draw up to 3 cards ({@code [LSJ 20060620]}) and discard down afterward;
     * {@code [tem]} Draw up to 4 cards without discarding, move 4 cards (or all hand cards if fewer)
     * to the top of your library in chosen order, and unlock this vampire;
     * {@code [TEM]} Attach to acting vampire (survives 0 counters), optional unlock-phase burn 2
     * blood to add 1 counter; while attached vampire is ready, controller gets +1 hand size per
     * counter (enforced in {@link PlayerView#handSize()}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hourglassOfTheMind(String id) {
        String putBackId = id + ":put_back_top";
        return CardBuilder.create(id)
                .name("Hourglass of the Mind")
                .type(CardTypes.ACTION)
                .disciplines("tem pot")
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    int toDraw = Math.min(3, ctrl.library().size());
                                    if (toDraw > 0) {
                                        GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), toDraw);
                                    }
                                }))
                        .assignable(vampireWith("pot"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    View actor = action.actingMinion();
                                    for (int i = 0; i < 4; i++) {
                                        if (ctrl.drawCard().isEmpty()) {
                                            break;
                                        }
                                    }
                                    if (actor != null && actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    ctrl.reconcile();
                                    int toReturn = Math.min(4, ctrl.hand().size());
                                    if (toReturn > 0) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                putBackId,
                                                ctrl.id(),
                                                ctrl.id(),
                                                action.id());
                                    } else {
                                        action.set(Attributes.FOLLOWUP_DONE, true);
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireWith("tem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> {
                                        c.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                        c.set(Attributes.COUNTERS, 0);
                                    });
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(putBackId)
                        .name("Hourglass of the Mind: Move Cards to Top of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose cards from your hand to move to the top of your library in order")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .minSelections(av -> Math.min(4, av.game().view().player(av.controllerId()).hand().size()))
                                .maxSelections(av -> Math.min(4, av.game().view().player(av.controllerId()).hand().size()))
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> chosenIds = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            List<CardView> chosenCards = new ArrayList<>();
                            for (UUID cid : chosenIds) {
                                if (game.hasView(cid) && game.getView(cid) instanceof CardView card
                                        && card.region() == Region.HAND
                                        && ctrl.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                    chosenCards.add(card);
                                }
                            }
                            if (!chosenCards.isEmpty()) {
                                List<CardView> existingLibrary = new ArrayList<>(ctrl.library());
                                int shift = chosenCards.size();
                                for (int i = 0; i < existingLibrary.size(); i++) {
                                    existingLibrary.get(i).set(Attributes.INDEX, i + shift);
                                }
                                for (int i = 0; i < chosenCards.size(); i++) {
                                    CardView card = chosenCards.get(i);
                                    card.set(Attributes.INDEX, i);
                                    card.moveTo(Region.LIBRARY);
                                }
                                List<CardView> remainingHand = ctrl.hand().stream()
                                        .filter(c -> c.region() == Region.HAND)
                                        .toList();
                                for (int i = 0; i < remainingHand.size(); i++) {
                                    remainingHand.get(i).set(Attributes.INDEX, i);
                                }
                                ctrl.reconcile();
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Hourglass of the Mind: Burn 2 Blood to Add 1 Counter")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && s != null
                                        && s.optionalInteger(Attributes.BLOOD, 0) >= 2))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":add_counter")
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            if (provider == null || host == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || host.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                return;
                            }
                            provider.markUsedThisTurn(id + ":add_counter");
                            StandardGameActions.payBlood(host, 2);
                            provider.set(Attributes.COUNTERS, provider.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 3. 100955 Illusory Resources
    // =========================================================================

    /**
     * Builds {@code Illusory Resources} ({@code 100955}): Unique, +1 stealth undirected action.
     * {@code [chi]} Put in play with 1 counter; {@code [CHI]} put in play with 2 counters.
     * During your unlock phase, a ready vampire with Chimerstry {@code [chi]} you control can move
     * 1 blood to this card as a counter. You can burn X counters from this card to reduce a bleed
     * against you by X.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder illusoryResources(String id) {
        BiPredicate<Game, View> readyChiVampWithBlood = (game, v) -> v != null
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && !v.isAnyContested()
                && vampireWith("chi").test(game, v)
                && v.optionalInteger(Attributes.BLOOD, 0) >= 1;
        return CardBuilder.create(id)
                .name("Illusory Resources")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .unique()
                .usesCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putIllusoryResourcesInPlay(game, action, 1)))
                        .assignable(vampireWith("chi"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> putIllusoryResourcesInPlay(game, action, 2)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Illusory Resources: Move 1 Blood to Add 1 Counter")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":add_counter")
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && readyChiVampWithBlood.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with Chimerstry you control to move 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && readyChiVampWithBlood.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(res -> {
                            if (!res.isInPlay() || res.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, res)
                                    || res.isUsedThisTurn(id + ":add_counter")) {
                                return;
                            }
                            UUID vampId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (vampId == null || !game.hasView(vampId)) {
                                return;
                            }
                            View vamp = game.getView(vampId);
                            if (!av.controllerId().equals(vamp.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || !readyChiVampWithBlood.test(game, vamp)) {
                                return;
                            }
                            res.markUsedThisTurn(id + ":add_counter");
                            StandardGameActions.payBlood(vamp, 1);
                            res.set(Attributes.COUNTERS, res.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_bleed")
                        .name("Illusory Resources: Burn X Counters to Reduce Bleed by X")
                        .reaction(ActionEffectDefinition.reaction()
                                .reducesBleed()
                                .onAttach((game, action, eff) -> {
                                    int amount = eff.optionalInteger(Attributes.AMOUNT, 0);
                                    if (amount > 0) {
                                        eff.set(Attributes.BLEED_AMOUNT, -amount);
                                    }
                                }))
                        .inPlayProvidedAbility()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many counters to burn from Illusory Resources to reduce the bleed")
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> Math.max(1, p.optionalInteger(Attributes.COUNTERS, 0)))
                                        .orElse(1))
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(res -> {
                            if (!res.isInPlay() || res.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, res)
                                    || !av.controllerId().equals(res.controllerId())) {
                                av.set(Attributes.AMOUNT, 0);
                                return;
                            }
                            int available = res.optionalInteger(Attributes.COUNTERS, 0);
                            int requested = av.optionalInteger(Attributes.AMOUNT, 0);
                            int burn = Math.min(available, Math.max(0, requested));
                            av.set(Attributes.AMOUNT, burn);
                            if (burn > 0) {
                                int remaining = available - burn;
                                res.set(Attributes.COUNTERS, remaining);
                                if (remaining <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, res);
                                }
                                game.reconcile();
                            }
                        })));
    }

    private static void putIllusoryResourcesInPlay(Game game, ActionView action, int counters) {
        ActionCardHelpers.putActionCardInPlayOnController(game, action, card -> card.set(Attributes.COUNTERS, counters));
        action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
    }

    // =========================================================================
    // 4. 100961 Imperial Decree
    // =========================================================================

    /**
     * Builds {@code Imperial Decree} ({@code 100961}): 1 blood, +1 stealth undirected action
     * requiring a ready Justicar or Inner Circle member. Put in play. Any Camarilla vampire may
     * take a D action to enter combat with a non-Camarilla vampire controlled by another Methuselah
     * ({@code [LSJ 20080604]}). Any vampire may burn this card as a D action (non-Camarilla
     * vampires get -1 stealth on that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder imperialDecree(String id) {
        BiPredicate<Game, View> nonCamarillaReadyVamp = allOf(
                isVampire(), isReady(), NOT_ANY_CONTESTED, hasNotSect(Sect.CAMARILLA));
        return CardBuilder.create(id)
                .name("Imperial Decree")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Imperial Decree: Enter Combat with Non-Camarilla Vampire")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .requiredSect(Sect.CAMARILLA)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null || !nonCamarillaReadyVamp.test(game, target)
                                            || action.actingPlayerId().equals(target.controllerId())) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(nonCamarillaReadyVamp))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> nonCamarillaReadyVamp.test(game, v)
                                        && !subject.controllerId().equals(v.controllerId()))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Imperial Decree: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .baseStealth((game, action) -> action == null
                                        || hasSect(Sect.CAMARILLA).test(game, action.actingMinion()) ? 0 : -1)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    // =========================================================================
    // 5. 100988 Inquisition
    // =========================================================================

    /**
     * Builds {@code Inquisition} ({@code 100988}): Sabbat, +1 stealth directed action. Choose one
     * or more Bishops in play (ready or torpor); controllers of the chosen Bishops may attempt to
     * block in addition to normally eligible blockers; each chosen Bishop loses their Bishop title
     * and takes 2 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inquisition(String id) {
        BiPredicate<Game, View> inPlayBishop = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.BISHOP;
        return CardBuilder.create(id)
                .name("Inquisition")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .additiveMultiTargetBlockers()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    List<UUID> targetIds = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    for (UUID tid : targetIds) {
                                        if (!game.hasView(tid)) {
                                            continue;
                                        }
                                        View bishop = game.getView(tid);
                                        if (!inPlayBishop.test(game, bishop)) {
                                            continue;
                                        }
                                        bishop.set(Attributes.TITLE, "");
                                        bishop.set(Attributes.CONTESTED_TITLE, false);
                                        MinionActionResolvers.inflictNonCombatDamage(game, actor, bishop, 2, false);
                                    }
                                    game.reconcile();
                                }))
                        .evaluate((game, av) -> {
                            List<UUID> chosen = ActionCardHelpers.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            Set<String> controllerIds = new LinkedHashSet<>();
                            for (UUID tid : chosen) {
                                if (game.hasView(tid)) {
                                    game.getView(tid).optionalId(Attributes.CONTROLLER)
                                            .map(UUID::toString)
                                            .ifPresent(controllerIds::add);
                                }
                            }
                            if (!controllerIds.isEmpty()) {
                                av.set(Attributes.TARGET_PLAYERS, String.join(",", controllerIds));
                            }
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose one or more Bishops in play")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .selections(1, 20)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inPlayBishop.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(inPlayBishop)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 6. 101029 Judgment: Death to the Brujah!
    // =========================================================================

    /**
     * Builds {@code Judgment: Death to the Brujah!} ({@code 101029}): 1 blood, +1 stealth
     * undirected action requiring a ready Prince or Justicar; once per game. Put in play. Any
     * vampire may take a D action to enter combat with a ready Brujah controlled by another
     * Methuselah. Any Methuselah may burn a controlled Brujah during their minion phase to burn
     * this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder judgmentDeathToTheBrujah(String id) {
        BiPredicate<Game, View> readyBrujah = allOf(
                isVampire(), isReady(), NOT_ANY_CONTESTED, hasClan(Clan.BRUJAH));
        BiPredicate<Game, View> inPlayBrujah = allOf(
                isVampire(), (g, v) -> v != null && v.isInPlay(), NOT_ANY_CONTESTED, hasClan(Clan.BRUJAH));
        return CardBuilder.create(id)
                .name("Judgment: Death to the Brujah!")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Judgment: Death to the Brujah! (Enter Combat with Brujah)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null || !readyBrujah.test(game, target)
                                            || action.actingPlayerId().equals(target.controllerId())) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(readyBrujah))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> readyBrujah.test(game, v)
                                        && !subject.controllerId().equals(v.controllerId()))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Judgment: Death to the Brujah! (Burn Controlled Brujah to Burn)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
                                (game, subject) -> game != null
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentAction().isEmpty()
                                        && game.view().currentCombat().isEmpty()
                                        && subject != null
                                        && game.views().anyMatch(v -> inPlayBrujah.test(game, v)
                                        && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Brujah you control to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inPlayBrujah.test(av.game(), v)
                                                && av.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)) {
                                return;
                            }
                            UUID brujahId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (brujahId == null || !game.hasView(brujahId)) {
                                return;
                            }
                            View brujah = game.getView(brujahId);
                            if (!inPlayBrujah.test(game, brujah)
                                    || !av.controllerId().equals(brujah.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return;
                            }
                            brujah.burn(Region.ASH_HEAP);
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 7. 101046 Khazar's Diary (Endless Night)
    // =========================================================================

    /**
     * Builds {@code Khazar's Diary (Endless Night)} ({@code 101046}): Giovanni, +1 stealth
     * undirected action. Put the Diary in play, or add 1 counter to a Diary already in play.
     * After a unique minion in play is burned, add 1 counter. While this card has 7 or more
     * counters, all Giovanni get superior Necromancy {@code [NEC]} (enforced in
     * {@link net.vekn.vtes.cards.CardRequirements}) and can put a minion from any ash heap into
     * play as a +1 stealth undirected action ({@code [LSJ 20080604]}, {@code [LSJ 20010627]},
     * {@code [ANK 20200420-3]}) to represent a 2-life / 0-strength / 1-bleed / +1-stealth wraith
     * ally that can act immediately ({@code [LSJ 20080426]}) and does not count as an ally burned
     * from play ({@code [PIB 20130128-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder khazarsDiary(String id) {
        BiPredicate<Game, View> existingDiary = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null));
        BiPredicate<Game, View> ashHeapMinion = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && v.optionalCard().map(c -> c.isCrypt()
                        || (c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.ALLY)))
                .orElse(false);

        return CardBuilder.create(id)
                .name("Khazar's Diary (Endless Night)")
                .type(CardTypes.ACTION)
                .clan("Giovanni")
                .usesCounters()
                .survivesZeroCounters()
                // Mode 1: Put this Diary in play
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Khazar's Diary: Put in Play")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.putActionCardInPlayOnController(
                                            game, action, card -> card.set(Attributes.COUNTERS, 0));
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                // Mode 2: Add 1 counter to a Diary in play (burning this card normally on action end)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Khazar's Diary: Add 1 Counter to a Diary in Play")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(d -> existingDiary.test(game, d))
                                        .ifPresent(diary -> {
                                            diary.set(Attributes.COUNTERS,
                                                    diary.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Khazar's Diary in play to add 1 counter")
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> existingDiary.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(existingDiary)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unique_minion_burned")
                        .name("Khazar's Diary: Unique Minion Burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(diary -> diary.isInPlay()
                                        && !diary.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, diary))
                                .ifPresent(diary -> {
                                    if (!context.wasMinion()) {
                                        return;
                                    }
                                    Region fromRegion = Optional.ofNullable(
                                                    context.metadata().get(TriggerContext.META_FROM_REGION))
                                            .map(r -> {
                                                try {
                                                    return Region.valueOf(r);
                                                } catch (IllegalArgumentException e) {
                                                    return null;
                                                }
                                            })
                                            .orElse(null);
                                    if (fromRegion != Region.READY
                                            && fromRegion != Region.TORPOR
                                            && fromRegion != Region.IN_PLAY) {
                                        return;
                                    }
                                    UUID burnedId = context.subjectId();
                                    if (burnedId == null || !game.hasView(burnedId)) {
                                        return;
                                    }
                                    View burned = game.getView(burnedId);
                                    boolean isUniqueMinion = burned.optionalCard()
                                            .map(c -> (c.isCrypt() || c.isUnique()) && !"100025".equals(c.id()))
                                            .orElse(false);
                                    if (isUniqueMinion) {
                                        diary.set(Attributes.COUNTERS,
                                                diary.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                        game.reconcile();
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recruit_wraith")
                        .name("Khazar's Diary: Put Minion from Ash Heap in Play as Wraith Ally")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":recruit_wraith")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(Clan.GIOVANNI)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View target = action.targetCard().orElse(null);
                                    if (target == null || !ashHeapMinion.test(game, target)) {
                                        return;
                                    }
                                    UUID prevOwnerId = target.optionalId(Attributes.OWNER).orElse(null);
                                    target.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    target.set(Attributes.KHAZAR_WRAITH_ALLY, true);
                                    target.set(Attributes.LIFE, 2);
                                    target.set(Attributes.STARTING_LIFE, 2);
                                    target.set(Attributes.STRENGTH, 0);
                                    target.set(Attributes.BLEED_AMOUNT, 1);
                                    target.set(Attributes.LOCKED, false);
                                    target.moveTo(Region.READY);
                                    target.syncProvidedGameActions();
                                    if (prevOwnerId != null && game.hasView(prevOwnerId)) {
                                        game.view().player(prevOwnerId).reconcile();
                                    }
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, target.id()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion card in any ash heap to put in play as a wraith ally")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> ashHeapMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(ashHeapMinion)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 7));
    }

    // =========================================================================
    // 8. 101061 Kiss of Lachesis
    // =========================================================================

    /**
     * Builds {@code Kiss of Lachesis} ({@code 101061}): 1 blood, +1 stealth action.
     * {@code [ser]} D burn a retainer or non-unique equipment;
     * {@code [tem]} D burn an ally (including Imbued), retainer, or non-unique equipment;
     * {@code [TEM]} Undirected ({@code [LSJ 20010627]}) move a non-unique equipment card from any
     * ash heap to this vampire (pay half printed cost rounded down if own ash heap, free otherwise;
     * requirements ignored, X = 0, enters at inferior discipline level).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kissOfLachesis(String id) {
        BiPredicate<Game, View> serTarget = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && (ActionCardHelpers.isRetainer(v)
                || (ActionCardHelpers.isEquipment(v)
                && !v.optionalCard().map(Card::isUnique).orElse(false)));
        BiPredicate<Game, View> temTarget = (game, v) -> serTarget.test(game, v)
                || (v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v)
                && (isAlly().test(game, v) || isImbued().test(game, v)));
        BiPredicate<Game, View> ashHeapNonUniqueEquip = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && v.optionalCard().map(c -> {
                    String type = c.get(Card.TYPE);
                    return type != null && type.contains(CardTypes.EQUIPMENT) && !c.isUnique();
                }).orElse(false);

        return CardBuilder.create(id)
                .name("Kiss of Lachesis")
                .type(CardTypes.ACTION)
                .disciplines("tem ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> serTarget.test(game, t))
                                        .ifPresent(t -> StandardGameActions.burnPermanentToAshHeap(game, t))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a retainer or non-unique equipment in play to burn")
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> serTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("ser"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(serTarget)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> temTarget.test(game, t))
                                        .ifPresent(t -> {
                                            if (isAlly().test(game, t) || isImbued().test(game, t)) {
                                                t.burn(Region.ASH_HEAP);
                                                game.reconcile();
                                            } else {
                                                StandardGameActions.burnPermanentToAshHeap(game, t);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally, retainer, or non-unique equipment in play to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> temTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(temTarget)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetCard().orElse(null);
                                    if (actor == null || !(target instanceof CardView equip)
                                            || !ashHeapNonUniqueEquip.test(game, equip)
                                            || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, equip, actor)) {
                                        return;
                                    }
                                    UUID prevOwnerId = equip.optionalId(Attributes.OWNER).orElse(null);
                                    PlayerView ctrl = action.actingPlayer();
                                    boolean fromOwnAshHeap = ctrl.id().equals(prevOwnerId);
                                    if (fromOwnAshHeap) {
                                        Card def = equip.optionalCard().orElse(null);
                                        int halfPool = def != null
                                                ? CardCostCalculator.parsePrintedCost(def, Card.POOL_COST) / 2
                                                : 0;
                                        int halfBlood = def != null
                                                ? CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST) / 2
                                                : 0;
                                        if (halfPool > ctrl.pool()
                                                || halfBlood > actor.optionalInteger(Attributes.BLOOD, 0)) {
                                            return;
                                        }
                                        if (halfPool > 0) {
                                            StandardGameActions.payPool(game, ctrl, halfPool);
                                        }
                                        if (halfBlood > 0) {
                                            StandardGameActions.payBlood(actor, halfBlood);
                                        }
                                    }
                                    equip.set(Attributes.CONTROLLER, ctrl.id());
                                    if (equip.optionalCard().map(c -> c.gameActions(game)
                                            .anyMatch(ga -> !ga.requiredDisciplines().isEmpty())).orElse(false)) {
                                        equip.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                                    }
                                    StandardCardFollowUpActions.applyPreContestEquipEffects(game, ctrl, equip);
                                    equip.moveTo(Region.IN_PLAY);
                                    actor.attachView(equip);
                                    equip.syncProvidedGameActions();
                                    if (prevOwnerId != null && game.hasView(prevOwnerId)) {
                                        game.view().player(prevOwnerId).reconcile();
                                    }
                                    ctrl.reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, equip.id()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-unique equipment card in any ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> ashHeapNonUniqueEquip.test(av.game(), v))
                                        .filter(v -> av.subject()
                                                .map(actor -> canAffordKissOfLachesisEquip(av.game(), actor, v))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> ashHeapNonUniqueEquip.test(game, v)
                                        && canAffordKissOfLachesisEquip(game, subject, v))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean canAffordKissOfLachesisEquip(Game game, View actor, View equip) {
        if (!LibraryCardSupport.canReceiveEquipmentOrRetainer(game, equip, actor)) {
            return false;
        }
        UUID ownerId = equip.optionalId(Attributes.OWNER).orElse(null);
        if (!actor.controllerId().equals(ownerId)) {
            return true;
        }
        Card def = equip.optionalCard().orElse(null);
        if (def == null) {
            return true;
        }
        int halfPool = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST) / 2;
        int halfBlood = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST) / 2;
        PlayerView ctrl = game.view().player(actor.controllerId());
        return ctrl != null
                && ctrl.pool() >= halfPool
                && actor.optionalInteger(Attributes.BLOOD, 0) >= halfBlood + 1;
    }

    // =========================================================================
    // 9. 101083 Leech
    // =========================================================================

    /**
     * Builds {@code Leech} ({@code 101083}): Requires a ready mortal, ghoul, or mage (including
     * Imbued, who are mortal allies). Directed action targeting a ready vampire controlled by
     * another Methuselah (even with 0 blood per {@code [RTR 20010711]}): steals 1 blood (becomes
     * +1 uncapped life on the acting ally), unlocks the acting ally, burns all attached Conviction
     * cards, and grants {@link Attributes#LEECH_POTENCE_UNTIL_UNLOCK} allowing the ally to play
     * cards requiring basic {@code [pot]} as a vampire until their next unlock phase
     * ({@code [ANK 20180111]}, {@code [LSJ 19980303]}, {@code [LSJ 20011217]},
     * {@code [LSJ 20020218]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leech(String id) {
        BiPredicate<Game, View> enemyReadyVamp = allOf(isVampire(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Leech")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || target == null
                                            || !enemyReadyVamp.test(game, target)
                                            || action.actingPlayerId().equals(target.controllerId())) {
                                        return;
                                    }
                                    int targetBlood = target.optionalInteger(Attributes.BLOOD, 0);
                                    if (targetBlood >= 1) {
                                        StandardGameActions.payBlood(target, 1);
                                        actor.set(Attributes.LIFE, actor.optionalInteger(Attributes.LIFE, 0) + 1);
                                    }
                                    if (actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    List<View> convictions = actor.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && att.optionalCard()
                                                    .map(c -> CardTypes.CONVICTION.equalsIgnoreCase(c.get(Card.TYPE))
                                                            || (c.get(Card.TYPE) != null
                                                            && c.get(Card.TYPE).contains(CardTypes.CONVICTION)))
                                                    .orElse(false))
                                            .toList();
                                    for (View conv : convictions) {
                                        StandardGameActions.burnPermanentToAshHeap(game, conv);
                                    }
                                    actor.set(Attributes.LEECH_POTENCE_UNTIL_UNLOCK, true);
                                    game.reconcile();
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(enemyReadyVamp))
                        .assignable(allOf(
                                isMinion(),
                                anyOf(isAlly(), isImbued()),
                                anyOf(hasTrait("mortal"), hasTrait("ghoul"), hasTrait("mage"), isImbued())))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> enemyReadyVamp.test(game, v)
                                        && !subject.controllerId().equals(v.controllerId()))))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
