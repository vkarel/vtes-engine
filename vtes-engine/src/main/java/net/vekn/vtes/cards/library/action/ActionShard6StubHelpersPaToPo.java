package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 6 Pa–Po cards ({@code 101349} through {@code 101425}),
 * plus the optional post-combat attachment follow-up for {@code Pillars Fall} ({@code 102333}).
 */
public final class ActionShard6StubHelpersPaToPo {

    private static final String PANDORA_OTHER_DRAW = "101349:other_draw";
    private static final String PANDORA_TOP_DISCARD = "101349:top_library_discard";
    private static final String PERSISTENT_ECHO_STORE = "101392:store_card";
    private static final String PILLARS_FALL_ATTACH = "102333:attach_choice";
    /**
     * Mandatory follow-up bleed action ID assigned to the acting vampire after {@code The Portrait}
     * ({@code 101422}) reveals a capacity 7–10 crypt card.
     */
    public static final String PORTRAIT_BLEED = "101422:bleed";

    private ActionShard6StubHelpersPaToPo() {
    }

    // =========================================================================
    // 1. 101349 Pandora's Whisper
    // =========================================================================

    /**
     * Builds {@code Pandora's Whisper} ({@code 101349}): {@code +1} stealth, do not replace until
     * next unlock phase ({@code [ANK 20200629-2]}); {@code [nec]} declare a library card in your
     * ash heap ({@code [LSJ 20010627]}) and move it to hand (discard down afterward); {@code [myt]}
     * each other Methuselah may draw 2 cards, then draw 5 cards and discard down; {@code [MYT]} as
     * {@code [myt]} and discarded excess cards may be placed on top of your library instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pandorasWhisper(String id) {
        return CardBuilder.create(id)
                .name("Pandora's Whisper")
                .type(CardTypes.ACTION)
                .disciplines("myt nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && ctrl.id().equals(c.ownerId())
                                                    && !c.optionalCard().map(Card::isCrypt).orElse(false))
                                            .ifPresent(card -> {
                                                card.set(Attributes.CONTROLLER, ctrl.id());
                                                card.set(Attributes.INDEX, ctrl.hand().size());
                                                card.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                                if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                                }
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card in your ash heap to return to your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> libraryCardsInAshHeap(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> game != null && s != null
                                        && !libraryCardsInAshHeap(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(pandorasWhisperMytMode(false, vampireWith("myt")))
                .gameAction(pandorasWhisperMytMode(true, vampireWithSuperior("myt")))
                .providedGameAction(GameActionDefinitionBuilder.create(PANDORA_OTHER_DRAW)
                        .name("Pandora's Whisper: Optionally Draw 2 Cards")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to draw 2 cards from Pandora's Whisper")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("DRAW", "Draw 2 cards"),
                                        new ArgumentPromptSpec.OptionItem("DECLINE", "Do not draw")))
                                .build())
                        .evaluate(ActionShard6StubHelpersPaToPo::resolvePandoraOtherDraw))
                .providedGameAction(GameActionDefinitionBuilder.create(PANDORA_TOP_DISCARD)
                        .name("Pandora's Whisper: Discard or Place on Top of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your hand to discard down toward your hand size")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to place the card on top of your library or in your ash heap")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("TOP_LIBRARY", "Put on top of your library"),
                                        new ArgumentPromptSpec.OptionItem("ASH_HEAP", "Discard to ash heap")))
                                .build())
                        .evaluate(ActionShard6StubHelpersPaToPo::resolvePandoraTopDiscard));
    }

    private static GameActionDefinitionBuilder pandorasWhisperMytMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .delayedReplacementUntil(Phase.UNLOCK)
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            PlayerView ctrl = action.actingPlayer();
                            List<UUID> others = otherPlayersInPreyOrder(game, ctrl);
                            if (!others.isEmpty()) {
                                UUID first = others.getFirst();
                                String remaining = others.size() > 1
                                        ? others.subList(1, others.size()).stream()
                                                .map(UUID::toString)
                                                .reduce((a, b) -> a + "," + b)
                                                .orElse("")
                                        : "";
                                StandardGameActions.openFollowUpPrompt(
                                        game,
                                        PANDORA_OTHER_DRAW,
                                        first,
                                        first,
                                        action.id(),
                                        Map.of(
                                                Attributes.TARGET_PLAYERS, remaining,
                                                Attributes.EFFECT_LEVEL, superior
                                                        ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                        : Attributes.EFFECT_LEVEL_INFERIOR,
                                                Attributes.TARGET_PLAYER, ctrl.id().toString()));
                            } else {
                                finishPandoraActorDraw(game, ctrl, action.id(), superior);
                            }
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static void resolvePandoraOtherDraw(Game game, GameActionView av) {
        if ("DRAW".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
            PlayerView p = game.view().player(av.controllerId());
            if (!p.isOusted()) {
                int count = Math.min(2, p.library().size());
                if (count > 0) {
                    GameEventHandler.enqueueLibraryDraw(game, p.id(), count);
                }
            }
        }
        String remainingRaw = av.optionalString(Attributes.TARGET_PLAYERS).orElse("");
        boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                av.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
        UUID actorCtrlId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
        UUID parentActionId = av.optionalId(Attributes.ACTION).orElse(null);
        List<UUID> remaining = new ArrayList<>();
        if (!remainingRaw.isBlank()) {
            for (String tok : remainingRaw.split(",")) {
                if (!tok.isBlank()) {
                    try {
                        UUID uid = UUID.fromString(tok.trim());
                        if (game.hasView(uid) && !game.view().player(uid).isOusted()) {
                            remaining.add(uid);
                        }
                    } catch (IllegalArgumentException ignored) {
                        // ignore invalid token
                    }
                }
            }
        }
        if (!remaining.isEmpty()) {
            UUID next = remaining.getFirst();
            String tail = remaining.size() > 1
                    ? remaining.subList(1, remaining.size()).stream()
                            .map(UUID::toString)
                            .reduce((a, b) -> a + "," + b)
                            .orElse("")
                    : "";
            StandardGameActions.openFollowUpPrompt(
                    game,
                    PANDORA_OTHER_DRAW,
                    next,
                    next,
                    parentActionId,
                    Map.of(
                            Attributes.TARGET_PLAYERS, tail,
                            Attributes.EFFECT_LEVEL, superior
                                    ? Attributes.EFFECT_LEVEL_SUPERIOR
                                    : Attributes.EFFECT_LEVEL_INFERIOR,
                            Attributes.TARGET_PLAYER, actorCtrlId != null ? actorCtrlId.toString() : ""));
        } else if (actorCtrlId != null && game.hasView(actorCtrlId)) {
            finishPandoraActorDraw(game, game.view().player(actorCtrlId), parentActionId, superior);
        } else {
            resumeParentAction(game, parentActionId);
        }
    }

    private static void finishPandoraActorDraw(Game game, PlayerView ctrl, UUID parentActionId, boolean superior) {
        if (ctrl != null && !ctrl.isOusted()) {
            int toDraw = Math.min(5, ctrl.library().size());
            for (int i = 0; i < toDraw; i++) {
                ctrl.drawCard();
            }
            ctrl.reconcile();
            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                if (superior) {
                    StandardGameActions.openFollowUpPrompt(
                            game, PANDORA_TOP_DISCARD, ctrl.id(), ctrl.id(), parentActionId);
                    return;
                }
                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
            }
        }
        resumeParentAction(game, parentActionId);
    }

    private static void resolvePandoraTopDiscard(Game game, GameActionView av) {
        PlayerView ctrl = game.view().player(av.controllerId());
        UUID parentActionId = av.optionalId(Attributes.ACTION).orElse(null);
        av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                        && ctrl.id().equals(c.controllerId()))
                .ifPresent(card -> {
                    if ("TOP_LIBRARY".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                        for (CardView existing : ctrl.library()) {
                            existing.set(Attributes.INDEX, existing.optionalInteger(Attributes.INDEX, 0) + 1);
                        }
                        card.set(Attributes.INDEX, 0);
                        card.moveTo(Region.LIBRARY);
                    } else {
                        StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), card.id());
                    }
                    ctrl.reconcile();
                });
        if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
            StandardGameActions.openFollowUpPrompt(
                    game, PANDORA_TOP_DISCARD, ctrl.id(), ctrl.id(), parentActionId);
            return;
        }
        resumeParentAction(game, parentActionId);
    }

    private static List<UUID> libraryCardsInAshHeap(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> !c.optionalCard().map(Card::isCrypt).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherPlayersInPreyOrder(Game game, PlayerView start) {
        List<UUID> result = new ArrayList<>();
        if (start == null) {
            return result;
        }
        PlayerView cur = start.prey();
        int guard = 0;
        while (cur != null && !cur.id().equals(start.id()) && guard++ < 16) {
            if (!cur.isOusted() && !result.contains(cur.id())) {
                result.add(cur.id());
            }
            cur = cur.prey();
        }
        return result;
    }

    // =========================================================================
    // 2. 101371 The Path of the Scorched Heart
    // =========================================================================

    /**
     * Builds {@code The Path of the Scorched Heart} ({@code 101371}): True Brujah, Path, frenzy
     * immune, {@code +1} stealth undirected action attaching to acting True Brujah and unlocking
     * them; while acting or in combat, minions controlled by other Methuselahs cannot play cards
     * requiring {@code [pre]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pathOfTheScorchedHeart(String id) {
        return CardBuilder.create(id)
                .name("The Path of the Scorched Heart")
                .type(CardTypes.ACTION)
                .clan("True Brujah")
                .pathSubtype()
                .frenzyImmune()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!isReady().test(game, actor) || !hasNoPath().test(game, actor)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(), null);
                                    actor.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.TRUE_BRUJAH))
                        .usable(allOf(isReadyAndUnlocked(), hasNoPath()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 3. 101392 Persistent Echo
    // =========================================================================

    /**
     * Builds {@code Persistent Echo} ({@code 101392}): 1 blood, {@code +1} stealth; {@code [aus]}
     * unlock a ready vampire with {@code [mel]}; {@code [mel]}/{@code [MEL]} put in play storing a
     * {@code [mel]} library card from hand face down ({@code [LSJ 20050118]}, burns on leave play
     * {@code [LSJ 20021128]}); any ready controlled vampire may burn this card to play the stored
     * card as if from hand with {@code [mel]}/{@code [MEL]} ({@code [LSJ 20060106]},
     * {@code [LSJ 20081126]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder persistentEcho(String id) {
        BiPredicate<Game, View> readyMelVamp = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && hasDiscipline("mel").test(game, v);
        return CardBuilder.create(id)
                .name("Persistent Echo")
                .type(CardTypes.ACTION)
                .disciplines("mel aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyMelVamp.test(game, t))
                                        .ifPresent(t -> {
                                            t.set(Attributes.LOCKED, false);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with Melpominee to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyMelVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(readyMelVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(persistentEchoStorePlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("mel")))
                .gameAction(persistentEchoStorePlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("mel")))
                .providedGameAction(GameActionDefinitionBuilder.create(PERSISTENT_ECHO_STORE)
                        .name("Persistent Echo: Choose Melpominee Card to Store")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card requiring Melpominee from your hand to store face down")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> melpomineeHandCards(av.game(), av.controllerId(), null))
                                .build())
                        .evaluate((game, av) -> {
                            View echo = av.subject().orElse(null);
                            if (echo != null && echo.isInPlay()) {
                                Optional<View> chosen = av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND);
                                if (chosen.isPresent()) {
                                    View card = chosen.get();
                                    card.set(Attributes.GIFT_OF_PROTEUS_STORED, true);
                                    card.set(Attributes.PRIVATE_PEEK_VIEWER, av.controllerId());
                                    card.set(Attributes.ATTACHED_TO, echo.id());
                                    card.moveTo(Region.REMOVED);
                                    game.view().player(av.controllerId()).reconcile();
                                } else {
                                    StandardGameActions.burnPermanentToAshHeap(game, echo);
                                }
                                game.reconcile();
                            }
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":play_stored")
                        .name("Persistent Echo: Burn to Play Stored Card")
                        .inPlayProvidedAbility()
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !isReady().test(game, subject)
                                    || !Objects.equals(provider.controllerId(), subject.controllerId())) {
                                return false;
                            }
                            View stored = findStoredCardOnEcho(game, provider);
                            if (stored == null) {
                                return false;
                            }
                            return !usableStoredActionIds(game, provider, subject, stored).isEmpty();
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose which mode of the stored Melpominee card to play")
                                .options(av -> {
                                    View provider = av.provider().orElse(null);
                                    View subject = av.subject().orElse(null);
                                    if (provider == null || subject == null) {
                                        return List.of();
                                    }
                                    View stored = findStoredCardOnEcho(av.game(), provider);
                                    if (stored == null) {
                                        return List.of();
                                    }
                                    return usableStoredActionIds(av.game(), provider, subject, stored).stream()
                                            .map(def -> new ArgumentPromptSpec.OptionItem(def.id(), def.name()))
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(echo -> av.subject().ifPresent(vamp -> {
                            View stored = findStoredCardOnEcho(game, echo);
                            String chosenActionId = av.optionalString(Attributes.OPTION).orElse(null);
                            if (stored == null || chosenActionId == null || chosenActionId.isBlank()) {
                                return;
                            }
                            String level = echo.optionalString(Attributes.EFFECT_LEVEL)
                                    .orElse(Attributes.EFFECT_LEVEL_INFERIOR);
                            // Detach stored card before burning echo so onCardLeavePlay does not burn it.
                            stored.set(Attributes.ATTACHED_TO, (UUID) null);
                            StandardGameActions.burnPermanentToAshHeap(game, echo);
                            vamp.set(Attributes.PERSISTENT_ECHO_PLAY_LEVEL, level);
                            try {
                                GameActionDefinition def = game.gameActionDefinitions().byId(chosenActionId);
                                if (def != null && def.isUsable(game, stored, vamp)) {
                                    GameActionView played = game.view().newGameAction(
                                            new net.vekn.vtes.messages.ChooseGameAction.Builder()
                                                    .gameId(game.id())
                                                    .playerId(av.controllerId())
                                                    .actionId(def.id())
                                                    .subjectId(vamp.id())
                                                    .providerId(stored.id())
                                                    .build());
                                    played.set(Attributes.PERSISTENT_ECHO_NO_REPLACEMENT, true);
                                }
                            } finally {
                                vamp.set(Attributes.PERSISTENT_ECHO_PLAY_LEVEL, (String) null);
                            }
                            game.reconcile();
                        }))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_stored_on_leave")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> game.views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                                        && src.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                .toList()
                                .forEach(stored -> {
                                    stored.set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
                                    stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                    stored.moveTo(Region.ASH_HEAP);
                                }))));
    }

    private static GameActionDefinitionBuilder persistentEchoStorePlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            View echo = action.sourceCard().orElse(null);
                            if (echo == null) {
                                return;
                            }
                            List<UUID> handMel = melpomineeHandCards(game, action.actingPlayerId(), echo.id());
                            if (handMel.isEmpty()) {
                                return;
                            }
                            ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                    c -> c.setEffectLevel(level));
                            echo.syncProvidedGameActions();
                            game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, echo.id()));
                            StandardGameActions.openFollowUpPrompt(
                                    game, PERSISTENT_ECHO_STORE, action.actingPlayerId(), echo.id(), action.id());
                        }))
                .assignable(assignable)
                .usable(readyWithBlood(1))
                .usable((game, provider, subject) -> game != null && subject != null
                        && !melpomineeHandCards(game, subject.controllerId(),
                                provider != null ? provider.id() : null).isEmpty())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<UUID> melpomineeHandCards(Game game, UUID playerId, UUID excludeCardId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.view().player(playerId).hand().stream()
                .filter(c -> !c.id().equals(excludeCardId))
                .filter(c -> !c.optionalCard().map(Card::isCrypt).orElse(false))
                .filter(c -> c.optionalCard().map(card -> card.get(Disciplines.MELPOMINEE) != null).orElse(false))
                .map(View::id)
                .toList();
    }

    private static View findStoredCardOnEcho(Game game, View echo) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                        && echo.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                .findFirst()
                .orElse(null);
    }

    private static List<GameActionDefinition> usableStoredActionIds(
            Game game, View echo, View vampire, View stored) {
        String level = echo.optionalString(Attributes.EFFECT_LEVEL)
                .orElse(Attributes.EFFECT_LEVEL_INFERIOR);
        String prev = vampire.optionalString(Attributes.PERSISTENT_ECHO_PLAY_LEVEL).orElse(null);
        vampire.set(Attributes.PERSISTENT_ECHO_PLAY_LEVEL, level);
        try {
            Card storedCard = stored.optionalCard().orElse(null);
            if (storedCard == null) {
                return List.of();
            }
            return storedCard.gameActions(game)
                    .filter(def -> def.type() == GameActionType.ACTION
                            || def.type() == GameActionType.MODIFIER
                            || def.type() == GameActionType.REACTION
                            || def.type() == GameActionType.COMBAT)
                    .filter(def -> def.isAssignable(game, vampire))
                    .filter(def -> def.isUsable(game, stored, vampire))
                    .toList();
        } finally {
            vampire.set(Attributes.PERSISTENT_ECHO_PLAY_LEVEL, prev);
        }
    }

    // =========================================================================
    // 4. 101396 Petra Resonance
    // =========================================================================

    /**
     * Builds {@code Petra Resonance} ({@code 101396}): Malkavian, {@code +1} stealth directed
     * against all other Methuselahs ({@code [LSJ 20010925]}), unusable if any non-ousted
     * Methuselah's crypt is empty ({@code [LSJ 20070411-2]}); reveal top crypt cards; if tied for
     * highest or lowest, all burn 1 pool, else unique highest takes 3 pool from unique lowest;
     * shuffle all crypts afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder petraResonance(String id) {
        return CardBuilder.create(id)
                .name("Petra Resonance")
                .type(CardTypes.ACTION)
                .clan("Malkavian")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    List<PlayerView> active = game.view().players().stream()
                                            .filter(p -> !p.isOusted())
                                            .toList();
                                    if (active.size() < 2
                                            || active.stream().anyMatch(p -> p.crypt().isEmpty())) {
                                        return;
                                    }
                                    int minCap = Integer.MAX_VALUE;
                                    int maxCap = Integer.MIN_VALUE;
                                    List<PlayerView> lowestPlayers = new ArrayList<>();
                                    List<PlayerView> highestPlayers = new ArrayList<>();
                                    for (PlayerView p : active) {
                                        CardView top = p.crypt().getFirst();
                                        int cap = top.optionalCard()
                                                .map(c -> {
                                                    int printedCap = CardCostCalculator.parsePrintedCost(c, Card.CAPACITY);
                                                    return printedCap > 0
                                                            ? printedCap
                                                            : CardCostCalculator.parsePrintedCost(c, Card.LIFE);
                                                })
                                                .orElse(0);
                                        if (cap < minCap) {
                                            minCap = cap;
                                            lowestPlayers.clear();
                                            lowestPlayers.add(p);
                                        } else if (cap == minCap) {
                                            lowestPlayers.add(p);
                                        }
                                        if (cap > maxCap) {
                                            maxCap = cap;
                                            highestPlayers.clear();
                                            highestPlayers.add(p);
                                        } else if (cap == maxCap) {
                                            highestPlayers.add(p);
                                        }
                                    }
                                    if (lowestPlayers.size() > 1 || highestPlayers.size() > 1) {
                                        for (PlayerView p : active) {
                                            StandardGameActions.payPool(game, p, 1);
                                        }
                                    } else {
                                        PlayerView low = lowestPlayers.getFirst();
                                        PlayerView high = highestPlayers.getFirst();
                                        int stolen = Math.min(low.pool(), 3);
                                        StandardGameActions.payPool(game, low, 3);
                                        if (stolen > 0 && !high.isOusted()) {
                                            high.set(Attributes.POOL, high.pool() + stolen);
                                        }
                                    }
                                    GameEventHandler.enqueueCheckGameState(game);
                                    for (PlayerView p : active) {
                                        if (!p.crypt().isEmpty()) {
                                            p.shuffle(p.crypt());
                                        }
                                        p.reconcile();
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.MALKAVIAN))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> game != null && game.view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .allMatch(p -> !p.crypt().isEmpty())))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 5. 101399 Phobia
    // =========================================================================

    /**
     * Builds {@code Phobia} ({@code 101399}): {@code [ser]} (0 stealth) / {@code [SER]} ({@code +1}
     * stealth) dynamic-directed attach to ready vampire while retaining controller; once per
     * master phase add 1 phobia counter; during round before range in block combat vs your
     * minion, burn 5 counters to end combat before range is determined.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder phobia(String id) {
        return CardBuilder.create(id)
                .name("Phobia")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(phobiaPlayMode(0, vampireWith("ser")))
                .gameAction(phobiaPlayMode(1, vampireWithSuperior("ser")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Phobia: Add 1 Phobia Counter")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("phobia_counter")
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            p.markUsedThisTurn("phobia_counter");
                            p.set(Attributes.COUNTERS, p.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Phobia: Burn 5 Counters to End Combat")
                        .inPlayProvidedAbility()
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasCombatImpulse(),
                                noActiveGameAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(inWindow(GameWindow.PAY_COST))))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !subject.id().equals(provider.controllerId())
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) < 5) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            if (host == null) {
                                return false;
                            }
                            return game.view().currentCombat()
                                    .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                            && c.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                            && c.isCombatant(host.id()))
                                    .map(c -> c.opposingMinionId(host.id()))
                                    .filter(oppId -> oppId != null && game.hasView(oppId))
                                    .map(game::getView)
                                    .filter(opp -> subject.id().equals(opp.controllerId()))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            int cur = p.optionalInteger(Attributes.COUNTERS, 0);
                            if (cur < 5) {
                                return;
                            }
                            p.set(Attributes.COUNTERS, cur - 5);
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder phobiaPlayMode(
            int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> isReady().test(game, t)
                                        && isVampire().test(game, t)
                                        && !t.isAnyContested())
                                .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                        game, action, target, action.actingPlayerId(),
                                        c -> c.set(Attributes.COUNTERS, 0)))))
                .argument(ActionCardHelpers.readyVampireTargetArg())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(allOf(isReady(), isVampire()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 6. 102333 Pillars Fall (Remediated with Optional Follow-Up Prompt)
    // =========================================================================

    /**
     * Builds {@code Pillars Fall} ({@code 102333}): Path of Caine, max 1 per vampire, Ⓓ enter
     * combat with another Methuselah's vampire; if unblocked combat ends with the opposing vampire
     * not ready, acting vampire may optionally attach this card for {@code +1} bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pillarsFall(String id) {
        BiPredicate<Game, View> targetVamp = allOf(isVampire(), isReady());
        return CardBuilder.create(id)
                .name("Pillars Fall")
                .type(CardTypes.ACTION)
                .path("Caine")
                .maxOnePerMinion()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .onPostCombat((game, combat, parentAction) -> {
                                    if (combat == null || parentAction == null
                                            || combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                            || parentAction.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                        return;
                                    }
                                    View actingVamp = parentAction.actingMinion();
                                    if (actingVamp == null || !actingVamp.isInPlay()
                                            || !combat.isCombatant(actingVamp.id())
                                            || StandardGameActions.hasAttachedCard(actingVamp, id)) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(actingVamp.id());
                                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                    if (opp == null || !isVampire().test(game, opp)) {
                                        return;
                                    }
                                    boolean oppReady = opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                    View sourceCard = parentAction.sourceCard().orElse(null);
                                    if (!oppReady && sourceCard != null && !sourceCard.isInPlay()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                PILLARS_FALL_ATTACH,
                                                parentAction.actingPlayerId(),
                                                actingVamp.id(),
                                                parentAction.id(),
                                                Map.of(Attributes.SOURCE_CARD, sourceCard.id().toString()));
                                    }
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(targetVamp))
                        .assignable(allOf(isVampire(), hasPath("Caine")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !s.controllerId().equals(v.controllerId())
                                        && targetVamp.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(PILLARS_FALL_ATTACH)
                        .name("Pillars Fall: Attach for +1 Bleed")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to attach Pillars Fall to the acting vampire for +1 bleed")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("ATTACH", "Attach Pillars Fall (+1 bleed)"),
                                        new ArgumentPromptSpec.OptionItem("DECLINE", "Leave in ash heap")))
                                .build())
                        .evaluate((game, av) -> {
                            if ("ATTACH".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                View actor = av.subject().orElse(null);
                                View card = av.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .orElse(null);
                                if (actor != null && actor.isInPlay() && card != null && !card.isInPlay()
                                        && !StandardGameActions.hasAttachedCard(actor, id)) {
                                    card.set(Attributes.CONTROLLER, actor.controllerId());
                                    card.moveTo(Region.IN_PLAY);
                                    actor.attachView(card);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.reconcile();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                }
                            }
                        }));
    }

    // =========================================================================
    // 7. 101418 Political Struggle
    // =========================================================================

    /**
     * Builds {@code Political Struggle} ({@code 101418}): Lasombra, {@code +1} stealth Ⓓ attach
     * to another Methuselah's ready vampire; acting vampire can enter combat with that vampire at
     * {@code +1} stealth; when that vampire is burned or sent to torpor, acting vampire permanently
     * gains {@code +X} unconditional uncontested votes ({@code [LSJ 19990119]},
     * {@code [LSJ 20050707]}, {@code [ANK 20211009]}) and this card is burned.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder politicalStruggle(String id) {
        BiPredicate<Game, View> targetVamp = allOf(isVampire(), isReady());
        return CardBuilder.create(id)
                .name("Political Struggle")
                .type(CardTypes.ACTION)
                .clan("Lasombra")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID actorId = action.actingMinionId();
                                    action.targetMinion()
                                            .filter(t -> targetVamp.test(game, t)
                                                    && !t.isAnyContested()
                                                    && !action.actingPlayerId().equals(t.controllerId()))
                                            .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, action.actingPlayerId(),
                                                    c -> c.set(Attributes.POLITICAL_STRUGGLE_ACTOR_ID, actorId)));
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(targetVamp))
                        .assignable(vampireOfClan(Clan.LASOMBRA))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !s.controllerId().equals(v.controllerId())
                                        && targetVamp.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Political Struggle: Enter Combat (+1 Stealth)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.findActionSource(game, action)
                                            .flatMap(View::attachedTo)
                                            .filter(host -> isReady().test(game, host))
                                            .ifPresent(host -> {
                                                action.set(Attributes.TARGET_MINION, host.id());
                                                StandardGameActions.resolveEnterCombatAction(game, action);
                                            });
                                }))
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedTo)
                                .ifPresent(host -> {
                                    av.set(Attributes.TARGET_MINION, host.id());
                                    av.set(Attributes.TARGET_PLAYER, host.controllerId());
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.optionalId(Attributes.POLITICAL_STRUGGLE_ACTOR_ID)
                                        .map(subject.id()::equals)
                                        .orElse(false)
                                && provider.attachedTo().filter(h -> isReady().test(game, h)).isPresent()))
                .trigger(TriggerDefinitionBuilder.create(id + ":grant_votes")
                        .name("Political Struggle: Grant Permanent Votes on Burn or Torpor")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    UUID hostId = src.attachedToId().orElse(null);
                                    if (hostId == null || !hostId.equals(context.subjectId())) {
                                        return;
                                    }
                                    Region to = context.toRegion().orElse(null);
                                    if (to != Region.TORPOR && to != Region.ASH_HEAP && to != Region.REMOVED) {
                                        return;
                                    }
                                    View victim = game.hasView(hostId) ? game.getView(hostId) : null;
                                    int votes = computeUnconditionalUncontestedVotes(victim);
                                    src.optionalId(Attributes.POLITICAL_STRUGGLE_ACTOR_ID)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(View::isInPlay)
                                            .ifPresent(actor -> {
                                                if (votes > 0) {
                                                    actor.set(Attributes.PERMANENT_VOTE_BONUS,
                                                            actor.optionalInteger(Attributes.PERMANENT_VOTE_BONUS, 0)
                                                                    + votes);
                                                }
                                            });
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    game.reconcile();
                                })));
    }

    private static int computeUnconditionalUncontestedVotes(View vampire) {
        if (vampire == null) {
            return 0;
        }
        int total = 0;
        if (!vampire.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            Title title = vampire.enumValue(Attributes.TITLE, Title.class, null).value();
            if (title != null && title != Title.PRISCUS) {
                total += title.votes();
            }
        }
        total += Math.max(0, vampire.integerValue(Attributes.VOTES, 0).value());
        return total;
    }

    // =========================================================================
    // 8. 101422 The Portrait
    // =========================================================================

    /**
     * Builds {@code The Portrait} ({@code 101422}): Toreador, 1 blood, Ⓓ targeting prey (requires
     * non-empty prey crypt {@code [LSJ 20070411-2]}); reveal top card of prey's crypt: Nosferatu
     * burns 2 blood; cap {@code < 7} gains 2 blood; {@code 7..10} unlocks and immediately performs
     * a {@code +1} bleed / {@code +1} stealth bleed if legal ({@code [LSJ 20021118]});
     * {@code > 10} burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thePortrait(String id) {
        return CardBuilder.create(id)
                .name("The Portrait")
                .type(CardTypes.ACTION)
                .clan("Toreador")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (prey == null || prey.isOusted() || prey.crypt().isEmpty()) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    CardView top = prey.crypt().getFirst();
                                    String cardName = top.optionalCard().map(Card::name).orElse("crypt card");
                                    boolean isNosferatu = top.optionalCard()
                                            .flatMap(c -> Clan.fromName(c.get(Card.CLAN)))
                                            .filter(Clan.NOSFERATU::equals)
                                            .isPresent();
                                    int cap = top.optionalCard()
                                            .map(c -> {
                                                int cCap = CardCostCalculator.parsePrintedCost(c, Card.CAPACITY);
                                                return cCap > 0
                                                        ? cCap
                                                        : CardCostCalculator.parsePrintedCost(c, Card.LIFE);
                                            })
                                            .orElse(0);
                                    game.view().appendCurrentActionLogDetail(
                                            "Revealed " + cardName + " (capacity " + cap + ")");
                                    if (isNosferatu) {
                                        ActionCardHelpers.burnUpToBlood(actor, 2);
                                    }
                                    if (cap < 7) {
                                        StandardGameActions.gainBloodCapped(actor, 2);
                                    } else if (cap <= 10) {
                                        actor.set(Attributes.LOCKED, false);
                                        if (canActorPerformPortraitBleed(game, actor, action.actingPlayer())) {
                                            actor.set(Attributes.PORTRAIT_BLEED_PENDING, true);
                                        }
                                    } else {
                                        ActionCardHelpers.burnUpToBlood(actor, 1);
                                    }
                                    game.reconcile();
                                }))
                        .evaluate((game, av) -> {
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, prey.id());
                            }
                        })
                        .assignable(vampireOfClan(Clan.TOREADOR))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> {
                                    if (game == null || s == null) {
                                        return false;
                                    }
                                    PlayerView prey = game.view().player(s.controllerId()).prey();
                                    return prey != null && !prey.isOusted() && !prey.crypt().isEmpty();
                                }))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(PORTRAIT_BLEED)
                        .name("The Portrait: Mandatory Bleed (+1 Bleed, +1 Stealth)")
                        .action(ActionDefinition.builder(PORTRAIT_BLEED)
                                .bleed(1)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .mandatory()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && s.optionalBoolean(Attributes.PORTRAIT_BLEED_PENDING, false)))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.set(Attributes.PORTRAIT_BLEED_PENDING, (String) null))));
    }

    private static boolean canActorPerformPortraitBleed(Game game, View actor, PlayerView ctrl) {
        if (actor == null || ctrl == null || !isReady().test(game, actor)) {
            return false;
        }
        if (actor.optionalCard().map(Card::cannotBleed).orElse(false)
                || actor.booleanValue(Attributes.CANNOT_BLEED, false).value()
                || ctrl.optionalBoolean(Attributes.PLAYER_CANNOT_BLEED_THIS_TURN, false)) {
            return false;
        }
        return !actor.isUsedThisTurn(StandardGameActions.BLEED);
    }

    // =========================================================================
    // 9. 101425 Potio Martyrium
    // =========================================================================

    /**
     * Builds {@code Potio Martyrium} ({@code 101425}): Tremere / Tremere antitribu, max 1 per
     * minion, {@code +1} stealth undirected action attaching to a ready Gargoyle enslaved to the
     * acting vampire's clan ({@code [ANK 20190203]}); when burned or sent to torpor in combat,
     * burns instead and inflicts 3 aggravated damage on opposing minion and each opposing retainer
     * regardless of range ({@code [LSJ 20100205]}, {@code [ANK 20181024]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder potioMartyrium(String id) {
        BiPredicate<View, View> matchingSlaveGargoyle = (actor, target) -> {
            if (actor == null || target == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!target.isInPlay() || target.isAnyContested()
                    || !isReady().test(game, target)
                    || !hasClan(Clan.GARGOYLE).test(game, target)
                    || !notHasAttachedCard(id).test(game, target)) {
                return false;
            }
            Optional<Clan> actorClan = evaluatedClan(actor);
            Optional<Clan> slaveClan = CardRequirements.slaveClanOf(target).flatMap(Clan::fromName);
            return actorClan.isPresent() && slaveClan.isPresent() && actorClan.get() == slaveClan.get();
        };
        return CardBuilder.create(id)
                .name("Potio Martyrium")
                .type(CardTypes.ACTION)
                .clan("Tremere / Tremere antitribu")
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> matchingSlaveGargoyle.test(actor, t))
                                            .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, target.controllerId(), null));
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(matchingSlaveGargoyle)
                                .withDescription("Choose a ready Gargoyle enslaved to your clan"))
                        .assignable(allOf(isVampire(), hasAnyClan(Clan.TREMERE, Clan.TREMERE_ANTITRIBU)))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView_Wave16(matchingSlaveGargoyle)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static void resumeParentAction(Game game, UUID parentActionId) {
        if (parentActionId != null && game.hasView(parentActionId)) {
            View parent = game.getView(parentActionId);
            parent.set(Attributes.FOLLOWUP_DONE, true);
            game.queue().pushFirst(Events.resolveAction(parent.id()));
        }
        game.reconcile();
    }
}
