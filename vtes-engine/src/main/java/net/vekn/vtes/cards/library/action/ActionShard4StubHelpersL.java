package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations of the L-range Action Shard 4 stubs ({@code Legion},
 * {@code Lifeless Tongues}, {@code Lock}, {@code Loki's Gift}, {@code Lord of Serenity}, and
 * {@code Lunatic Eruption}).
 */
public final class ActionShard4StubHelpersL {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionShard4StubHelpersL() {
    }

    // =========================================================================
    // 1. 101092 Legion
    // =========================================================================

    /**
     * Builds {@code Legion} ({@code 101092}): +1 stealth undirected action requiring a ready
     * vampire with capacity above 7. Attaches to acting vampire. Provides a +2 stealth undirected
     * {@code putsVampireInPlay} action for the non-Sterile host choosing a Master: Discipline card
     * from hand or ash heap to put in play as a 1-capacity, 0-blood, non-unique fledgling of the
     * host's clan and sect with 1 level of that Discipline (none for {@code Agent of Power}
     * {@code 100025} per {@code [LSJ 20071001-1]}), discarding the rest of the hand without
     * replacement; the fledgling cannot act, block, or play cards while its creator is not ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legion(String id) {
        BiPredicate<View, View> ownDisciplineCardInHandOrAshHeap = (actor, v) -> {
            if (actor == null || v == null) {
                return false;
            }
            Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
            if (region != Region.HAND && region != Region.ASH_HEAP) {
                return false;
            }
            UUID playerId = actor.controllerId();
            boolean belongsToPlayer = region == Region.HAND
                    ? playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                    : playerId.equals(v.optionalId(Attributes.OWNER).orElse(null));
            return belongsToPlayer && StandardGameActions.isDisciplineCard(v);
        };

        return CardBuilder.create(id)
                .name("Legion")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                }))
                        .assignable(allOf(isVampire(), hasMinCapacity(8)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":create_fledgling")
                        .name("Legion: Create Fledgling from Discipline Card")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":create_fledgling")
                                .baseStealth(2)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View chosen = action.targetCard().orElse(null);
                                    if (actor == null || chosen == null
                                            || !ownDisciplineCardInHandOrAshHeap.test(actor, chosen)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    String clan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElseGet(() -> actor.get(Card.CLAN));
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    chosen.set(Attributes.CONTROLLER, ctrl.id());
                                    chosen.set(Attributes.BECAME_VAMPIRE, true);
                                    chosen.set(Attributes.NON_CONTESTING, true);
                                    chosen.set(Attributes.LEGION_CREATOR_ID, actor.id());
                                    chosen.set(Attributes.CAPACITY, 1);
                                    chosen.set(Attributes.BLOOD, 0);
                                    chosen.set(Attributes.LOCKED, false);
                                    chosen.set(Attributes.SECT, sect.name());
                                    if (clan != null && !clan.isBlank()) {
                                        chosen.set(Attributes.CLAN, clan);
                                    }
                                    // [LSJ 20071001-1]: Agent of Power (100025) gets no disciplines.
                                    String chosenCardId = chosen.optionalString(Attributes.CARD_ID).orElse("");
                                    if (!"100025".equals(chosenCardId)) {
                                        chosen.optionalCard()
                                                .map(c -> c.get(Card.DISCIPLINE_GRANTED))
                                                .filter(d -> d != null && !d.isBlank())
                                                .map(DisciplineHelper::toDiscipline)
                                                .ifPresent(disc -> chosen.set(disc, DisciplineLevel.INFERIOR));
                                    }
                                    chosen.moveTo(Region.READY);
                                    chosen.syncProvidedGameActions();
                                    // Discard the rest of your hand without replacement.
                                    List<CardView> restOfHand = new ArrayList<>(ctrl.hand());
                                    for (CardView handCard : restOfHand) {
                                        if (!handCard.id().equals(chosen.id()) && handCard.region() == Region.HAND) {
                                            ctrl.discardCard(handCard);
                                        }
                                    }
                                    ctrl.reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, chosen.id()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Discipline card from your hand or ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> ownDisciplineCardInHandOrAshHeap.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                isNonSterile(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> ownDisciplineCardInHandOrAshHeap.test(subject, v))))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    // =========================================================================
    // 2. 101105 Lifeless Tongues
    // =========================================================================

    /**
     * Builds {@code Lifeless Tongues} ({@code 101105}): +1 stealth directed action targeting a
     * vampire in any Methuselah's ash heap; removes that vampire from the game and puts this card
     * in play under that Methuselah's control. During the acting vampire's unlock phase
     * ({@code [nec]}) or any unlock phase ({@code [NEC]}), the acting vampire's controller can
     * look at that Methuselah's hand. Any minion can burn this card as a +1 stealth D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lifelessTongues(String id) {
        BiPredicate<Game, View> ashHeapVampire = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && v.optionalCard().map(c -> c.isCrypt() && !c.isImbued()).orElse(false);

        return CardBuilder.create(id)
                .name("Lifeless Tongues")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .gameAction(lifelessTonguesPlayAction(
                        id, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("nec"), ashHeapVampire))
                .gameAction(lifelessTonguesPlayAction(
                        id, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("nec"), ashHeapVampire))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Lifeless Tongues: Look at Controller's Hand")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(id + ":peek")
                                    || subject == null) {
                                return false;
                            }
                            UUID viewerId = resolveLifelessTonguesViewer(game, provider);
                            if (viewerId == null || !viewerId.equals(subject.id())) {
                                return false;
                            }
                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            if (!superior) {
                                UUID activeId = game.view().activePlayerId();
                                if (!viewerId.equals(activeId)) {
                                    return false;
                                }
                            }
                            return provider.optionalId(Attributes.CONTROLLER).isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!card.isInPlay() || card.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, card)
                                    || card.isUsedThisTurn(id + ":peek")) {
                                return;
                            }
                            UUID viewerId = resolveLifelessTonguesViewer(game, card);
                            UUID targetPlayerId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (viewerId == null || targetPlayerId == null || !game.hasView(targetPlayerId)) {
                                return;
                            }
                            card.markUsedThisTurn(id + ":peek");
                            PlayerView targetPlayer = game.view().player(targetPlayerId);
                            for (CardView handCard : targetPlayer.hand()) {
                                handCard.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                            }
                            card.set(Attributes.PRIVATE_PEEK_VIEWER, viewerId);
                            card.set(Attributes.PRIVATE_PEEK_HAND_TARGET, targetPlayerId);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Lifeless Tongues: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    private static GameActionDefinitionBuilder lifelessTonguesPlayAction(
            String id,
            String level,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> ashHeapVampire) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .allowsAshHeapTarget()
                        .resolveAction((game, action) -> {
                            View target = action.targetCard().orElse(null);
                            View actor = action.actingMinion();
                            if (target == null || actor == null || !ashHeapVampire.test(game, target)) {
                                return;
                            }
                            UUID targetOwnerId = target.optionalId(Attributes.OWNER).orElse(null);
                            if (targetOwnerId == null || !game.hasView(targetOwnerId)) {
                                return;
                            }
                            target.moveTo(Region.REMOVED);
                            PlayerView targetPlayer = game.view().player(targetOwnerId);
                            targetPlayer.reconcile();
                            action.sourceCard().ifPresent(card -> {
                                card.setEffectLevel(level);
                                card.set(Attributes.LIFELESS_TONGUES_ACTOR_ID, actor.id());
                                card.set(Attributes.CONTROLLER, targetOwnerId);
                                card.moveTo(Region.IN_PLAY);
                                targetPlayer.attachView(card);
                                card.syncProvidedGameActions();
                                targetPlayer.reconcile();
                                game.reconcile();
                                game.view().fireTriggersNow(
                                        TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a vampire in any Methuselah's ash heap to remove from the game")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.game().views()
                                .filter(v -> ashHeapVampire.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(ashHeapVampire)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static UUID resolveLifelessTonguesViewer(Game game, View card) {
        UUID actorId = card.optionalId(Attributes.LIFELESS_TONGUES_ACTOR_ID).orElse(null);
        if (actorId != null && game.hasView(actorId)) {
            View actor = game.getView(actorId);
            if (actor.isInPlay()) {
                return actor.optionalId(Attributes.CONTROLLER).orElse(null);
            }
        }
        return card.optionalId(Attributes.OWNER).orElse(null);
    }

    // =========================================================================
    // 3. 101118 Lock
    // =========================================================================

    /**
     * Builds {@code Lock} ({@code 101118}): Defense power action. +1 stealth if undirected (when
     * targeting a minion you control), 0 stealth and directed when targeting another Methuselah's
     * minion. Attaches to any ready minion (max 1 per minion). Other Methuselahs' actions
     * targeting the host cost monsters +1 blood/life (enforced in {@code CardCostCalculator});
     * if host is a monster, burns 1 blood/life on attempting an action or block (enforced in
     * {@code ActionView}); host may burn this card as an undirected action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lock(String id) {
        BiPredicate<Game, View> targetMinion = allOf(
                isMinion(), isReady(), NOT_ANY_CONTESTED, notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Lock")
                .type(CardTypes.ACTION)
                .disciplines("def")
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null && action.targetMinion()
                                        .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                        .orElse(false))
                                .baseStealth((game, action) -> action == null || !action.isDirected() ? 1 : 0)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> targetMinion.test(game, t))
                                        .ifPresent(target -> {
                                            ActionCardHelpers.attachActionCardToView(game, action, target, null);
                                            action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to attach Lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> targetMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(imbuedWith("def"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetMinion)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Lock: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    // =========================================================================
    // 4. 101119 Loki's Gift
    // =========================================================================

    /**
     * Builds {@code Loki's Gift} ({@code 101119}): +1 stealth special hunt action (max 1 per
     * vampire). {@code [pro]} Hunt and attach to acting vampire; {@code [PRO]} D hunt, attach to
     * acting vampire, and burn 1 blood from any ready vampire (unaffected by hunt-amount modifiers
     * per {@code [ANK 20220809]}). Attached vampire can burn this card and 1 blood for +1 stealth;
     * at {@code [PRO]}, can also burn it during {@link ReferendumState#POLLING} of any referendum
     * (including Blood Hunts) for +2 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lokisGift(String id) {
        BiPredicate<Game, View> readyVamp = allOf(isVampire(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Loki's Gift")
                .type(CardTypes.ACTION)
                .disciplines("pro")
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .hunt()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveHuntAction(game, action);
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay() && notHasAttachedCard(id).test(game, actor)) {
                                        action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR));
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                        action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                    }
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .hunt()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveHuntAction(game, action);
                                    action.targetMinion()
                                            .filter(t -> readyVamp.test(game, t))
                                            .ifPresent(target -> ActionCardHelpers.burnUpToBlood(target, 1));
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay() && notHasAttachedCard(id).test(game, actor)) {
                                        action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR));
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                        action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to burn 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id), existsViewMatching(readyVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Loki's Gift: Burn Card and 1 Blood for +1 Stealth")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Loki's Gift")
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(actor, 1);
                                    }
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(View::isInPlay)
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                }))
                        .assignable(isVampire())
                        .usable((game, subject) -> subject != null
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Loki's Gift: Burn for +2 Votes")
                        .use()
                        .inPlayProvidedAbility()
                        .assignable(isVampire())
                        .usable((game, subject) -> game != null && subject != null
                                && isReady().test(game, subject)
                                && !subject.isAnyContested()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING
                                        && ref.impulsePlayerId().map(subject.controllerId()::equals).orElse(false))
                                .isPresent())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (provider == null || host == null || ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            ref.addMinionBonusVotes(host.id(), 2);
                            ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 5. 101123 Lord of Serenity
    // =========================================================================

    /**
     * Builds {@code Lord of Serenity} ({@code 101123}): 3 blood, +1 stealth action.
     * {@code [for]} Rescue 1 or 2 vampires from torpor (no blood paid for rescue per
     * {@code [ANK 20181017]}; vampires ignore normal prey/predator/target restrictions for
     * blocking); {@code [obe]} / {@code [OBE]} Attach to acting vampire, during your unlock phase
     * this vampire can gain 1 ({@code [obe]}) or 2 ({@code [OBE]}) blood, and vampires can burn
     * this card as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lordOfSerenity(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Lord of Serenity")
                .type(CardTypes.ACTION)
                .disciplines("obe for")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .rescue()
                                .directed(false)
                                .vampiresIgnoreBlockingRestrictions()
                                .resolveAction((game, action) -> {
                                    List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    int rescued = 0;
                                    for (UUID tid : targets) {
                                        if (game.hasView(tid)) {
                                            View vamp = game.getView(tid);
                                            if (torporVamp.test(game, vamp)) {
                                                StandardGameActions.moveRescuedVampireToReady(game, vamp);
                                                rescued++;
                                            }
                                        }
                                    }
                                    if (rescued == 0) {
                                        game.view().appendCurrentActionLogDetail(
                                                "Lord of Serenity [for] fizzles (targets are no longer in torpor)");
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose one or two vampires in torpor to rescue")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(readyWithBlood(3), existsViewMatching(torporVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 3, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("obe"), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 3, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("obe"), false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain_blood")
                        .name("Lord of Serenity: Gain Blood During Unlock Phase")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(id + ":unlock_gain_blood")
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            if (provider == null || host == null
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(id + ":unlock_gain_blood")) {
                                return;
                            }
                            provider.markUsedThisTurn(id + ":unlock_gain_blood");
                            int gain = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 1;
                            StandardGameActions.gainBloodCapped(host, gain);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Lord of Serenity: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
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
    // 6. 101132 Lunatic Eruption
    // =========================================================================

    /**
     * Builds {@code Lunatic Eruption} ({@code 101132}): 2 blood, D attach to any ready minion
     * (multiple copies allowed; >= 2 copies deadlocks non-hunt actions per {@code [LSJ 20041103]}).
     * During their minion phase, the attached minion must enter combat with a minion controlled by
     * their prey as a D action unless they must hunt ({@code [LSJ 20001127]},
     * {@code [LSJ 20090226]}). Any minion may burn this card as an action directed at the host's
     * controller ({@code [LSJ 20010328]}); at {@code [DEM]}, burning it inflicts 1 unpreventable
     * environmental damage on the acting minion. Both provided actions are non-cross-restricting
     * under NRA ({@code [LSJ 20100909]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lunaticEruption(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Lunatic Eruption")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .bloodCost(2)
                .gameAction(lunaticEruptionAttachAction(
                        id, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("dem"), readyMinion))
                .gameAction(lunaticEruptionAttachAction(
                        id, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("dem"), readyMinion))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Lunatic Eruption: Enter Combat with Prey's Minion")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (target == null || prey == null || prey.isOusted()
                                            || !readyMinion.test(game, target)
                                            || !prey.id().equals(target.controllerId())) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by your prey to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> readyMinion.test(av.game(), v)
                                                    && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    PlayerView ctrl = game.view().player(subject.controllerId());
                                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return false;
                                    }
                                    return game.views().anyMatch(v -> readyMinion.test(game, v)
                                            && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
                                }))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Lunatic Eruption: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed((game, action) -> action == null || action.sourceCard()
                                        .flatMap(View::attachedTo)
                                        .map(host -> !action.actingPlayerId().equals(host.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> {
                                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                    card.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            if (superior) {
                                                View actor = action.actingMinion();
                                                if (actor != null && actor.isInPlay()) {
                                                    MinionActionResolvers.inflictNonCombatDamage(
                                                            game, card, actor, 1, false);
                                                }
                                            }
                                        })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)));
    }

    private static GameActionDefinitionBuilder lunaticEruptionAttachAction(
            String id,
            String level,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> readyMinion) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyMinion.test(game, t))
                                .ifPresent(target -> {
                                    ActionCardHelpers.attachActionCardToView(
                                            game, action, target, c -> c.setEffectLevel(level));
                                    action.sourceCard().ifPresent(c -> game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, c.id())));
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready minion to attach Lunatic Eruption")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> readyMinion.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }
}
