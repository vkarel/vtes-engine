package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.WellKnownCards;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared templates, predicates, and helpers for Action library cards.
 */
public final class ActionCardHelpers {

    private ActionCardHelpers() {
    }




    static final String CHOIR_CARD_ID = "100345";

    static CardBuilder actionCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(CardTypes.ACTION);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    static CardBuilder actionCard(
            String id, String name, String disciplines, String clan, int bloodCost,
            boolean unique, boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.ACTION);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (unique) {
            b.unique();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    static CardBuilder actionCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            int poolCost,
            boolean unique,
            boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.ACTION);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (unique) {
            b.unique();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    static CardBuilder actionCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            int poolCost,
            boolean burnOption) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(CardTypes.ACTION);
        if (disciplines != null && !disciplines.isBlank()) {
            builder.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            builder.clan(clan);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        if (burnOption) {
            builder.burnOption();
        }
        return builder;
    }

    static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT, EntityType.MINION)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static EntityChoiceArgument actorScopedCardArgument_ActionWave14(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static EntityChoiceArgument actorScopedMinionArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static void addBlood(View minion, int amount) {
        if (amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    static GameActionDefinitionBuilder addBloodToUncontrolledAction(
            int bloodAmount, BiPredicate<Game, View> assignable, BiPredicate<View, View> targetFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                            && targetFilter.test(actor, v))
                                    .ifPresent(v -> StandardGameActions.gainBlood(v, bloodAmount));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an eligible vampire in your uncontrolled region")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> targetFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                        && game.views().anyMatch(v -> targetFilter.test(subject, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    static void addBloodUpToCapacity(View minion, int amount) {
        if (amount <= 0) {
            return;
        }
        int cur = minion.optionalInteger(Attributes.BLOOD, 0);
        int cap = capacityOf_Wave20(minion);
        int next = cap > 0 ? Math.min(cap, cur + amount) : cur + amount;
        minion.set(Attributes.BLOOD, Math.max(cur, next));
    }

    static List<View> allyOrYoungerReadyMinions(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        int cap = capacityOf_Wave20(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && (isAlly().test(game, v)
                        || (isVampire().test(game, v) && capacityOf_Wave20(v) < cap)))
                .toList();
    }

    static EntityChoiceArgument anyReadyMinionArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    static void attachActionCardToView(
            Game game, ActionView action, View host, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.set(Attributes.CONTROLLER, host.controllerId());
                card.moveTo(Region.IN_PLAY);
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                card.syncProvidedGameActions();
                game.checkContest(card);
                game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
                game.reconcile();
            }
        });
    }

    static void attachPlayedActionToActor(Game game, ActionView action) {
        Optional<View> sourceOpt = action.sourceCard();
        if (sourceOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = action.actingMinion();
        if (actor == null || !actor.isInPlay() || actor.isAnyContested()
                || !isReady().test(game, actor)) {
            return;
        }
        String cid = card.optionalString(Attributes.CARD_ID).orElse(null);
        if (cid != null && card.optionalCard().map(c -> "true".equals(c.get(Card.MAX_ONE_PER_MINION))).orElse(false)
                && !notHasAttachedCard(cid).test(game, actor)) {
            return;
        }
        card.set(Attributes.CONTROLLER, actor.controllerId());
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        card.syncProvidedGameActions();
        game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
        action.actingPlayer().reconcile();
        game.reconcile();
    }

    static GameActionDefinitionBuilder attachSelfWithLevelAction(
            String cardId, int stealth, int bloodCost, String level,
            BiPredicate<Game, View> assignable, boolean maxOne) {
        BiPredicate<Game, View> base = bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked();
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            action.sourceCard().ifPresent(c -> c.setEffectLevel(level));
                            attachPlayedActionToActor(game, action);
                        }))
                .assignable(assignable)
                .usable(maxOne ? allOf(base, notHasAttachedCard(cardId)) : base)
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Blood Hunt} ({@code 100202}) or {@code War Party} ({@code 102145}): +1 stealth
     * directed action attaching this card to an untitled/eligible vampire; vampires may enter combat
     * with the attached vampire as a +1 stealth directed action.
     *
     * @param id               KRCG card identifier
     * @param name             printed card name
     * @param actorRequirement requirement on the acting vampire
     * @param excludedTitles   titles that cannot be targeted
     * @param otherPlayerOnly  {@code true} for {@code Blood Hunt} (only another Methuselah's vampires)
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bountyHuntAction(
            String id,
            String name,
            BiPredicate<Game, View> actorRequirement,
            List<Title> excludedTitles,
            boolean otherPlayerOnly) {
        BiPredicate<Game, View> validTarget = (game, v) -> {
            if (v == null || v.isAnyContested() || !isVampire().test(game, v) || !isReady().test(game, v)) {
                return false;
            }
            Title title = v.enumValue(Attributes.TITLE, Title.class, null).value();
            return title == null || !excludedTitles.contains(title);
        };
        return actionCard(id, name, null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> validTarget.test(game, target))
                                        .ifPresent(target -> action.sourceCard().ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.view().fireTriggersNow(
                                                    net.vekn.vtes.triggers.TriggerContext.of(
                                                            net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY,
                                                            card.id()));
                                            game.view().appendCurrentActionLogDetail(
                                                    "Attached " + name + " to "
                                                            + target.optionalCard().map(Card::name).orElse("vampire"));
                                            game.reconcile();
                                        }))))
                        .argument(inPlayMinionArgument(validTarget)
                                .withDescription("Choose an eligible ready vampire to receive " + name))
                        .assignable(actorRequirement)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(validTarget)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name(name + ": Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                            .ifPresent(hostId -> action.set(Attributes.TARGET_MINION, hostId));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .evaluate((game, av) -> av.provider()
                                .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(host -> {
                                    av.set(Attributes.TARGET_MINION, host.id());
                                    if (host.controllerId() != null) {
                                        av.set(Attributes.TARGET_PLAYER, host.controllerId());
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null) {
                                return false;
                            }
                            View host = provider.optionalId(Attributes.ATTACHED_TO)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (host == null || host.id().equals(subject.id())
                                    || host.isAnyContested()
                                    || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || net.vekn.vtes.cards.CardRequirements.oathCountersFrom(subject, host.id()) >= 2) {
                                return false;
                            }
                            return !otherPlayerOnly || !subject.controllerId().equals(host.controllerId());
                        }));
    }

    static GameActionDefinitionBuilder burnCardAsDirectedAction(String cardId, String cardName) {
        return burnCardAsDirectedAction(cardId, cardName, isMinion(), false);
    }

    static GameActionDefinitionBuilder burnCardByVampireAsDirectedAction(String cardId, String cardName) {
        return burnCardAsDirectedAction(cardId, cardName, isVampire(), false);
    }

    static GameActionDefinitionBuilder burnCardByHostVampireAsDirectedAction(String cardId, String cardName) {
        return burnCardAsDirectedAction(cardId, cardName, isVampire(), true);
    }

    private static GameActionDefinitionBuilder burnCardAsDirectedAction(
            String cardId, String cardName, BiPredicate<Game, View> assignable, boolean hostOnly) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_directed")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder(cardId + ":burn_directed")
                        .directed(true)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .evaluate((game, av) -> av.provider().ifPresent(src -> {
                    av.set(Attributes.TARGET_CARD, src.id());
                    UUID targetCtrlId = src.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (targetCtrlId != null) {
                        av.set(Attributes.TARGET_PLAYER, targetCtrlId);
                    }
                }))
                .assignable(assignable)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && (!hostOnly || Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    static void burnChoirsForPreyPoolLoss(Game game, ActionView action, int poolPerChoir) {
        PlayerView ctrl = action.actingPlayer();
        UUID selfSourceId = action.sourceCard().map(View::id).orElse(null);
        List<View> choirs = game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && CHOIR_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && ctrl.id().equals(v.controllerId())
                        && !v.id().equals(selfSourceId))
                .toList();
        int totalLoss = choirs.size() * poolPerChoir;
        if (totalLoss > 0 && ctrl.prey() != null && !ctrl.prey().isOusted()) {
            StandardGameActions.payPool(game, ctrl.prey(), totalLoss);
        }
        for (View choir : choirs) {
            StandardGameActions.burnPermanentToAshHeap(game, choir);
        }
    }

    static void burnTargetCard(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(target -> target.isInPlay() && !target.isAnyContested())
                .ifPresent(target -> {
                    if (isMinion().test(game, target)) {
                        game.queue().push(Events.changeMinionRegion(
                                target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, target);
                    }
                });
    }

    static void burnUpToBlood(View vampire, int amount) {
        int available = vampire.optionalInteger(Attributes.BLOOD, 0);
        int burn = Math.min(amount, available);
        if (burn > 0) {
            StandardGameActions.payBlood(vampire, burn);
        }
    }

    static void capBleedAmount(ActionView action, int maxBleed) {
        int bleed = action.bleedAmount();
        if (bleed > maxBleed) {
            action.set(Attributes.BLEED_AMOUNT,
                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - (bleed - maxBleed));
        }
    }

    static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    static int capacityOf_Wave20(View minion) {
        return minion.integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Builds {@code Choir} ({@code 100345}): +1 stealth; {@code [mel]} put in play (burn during
     * controller's influence phase); {@code [MEL]} D prey burns 2 pool for each other copy of
     * Choir you control and burn all those copies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder choir(String id) {
        return actionCard(id, "Choir", "mel", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(MinionActionResolvers::putPlayedActionCardInPlay))
                        .assignable(vampireWith("mel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> burnChoirsForPreyPoolLoss(game, action, 2)))
                        .evaluate((game, av) -> {
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, prey.id());
                            }
                        })
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":influence_burn")
                        .name("Choir: Burn in Influence Phase")
                        .onPhaseEnd(Phase.INFLUENCE)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .filter(src -> !game.view().optionalBoolean(Attributes.HANGING_FERMATA_PROTECTED, false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    static int circleOf(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

    static int countUnlockedOrun(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && WellKnownCards.ORUN.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .count();
    }

    static List<UUID> cryptMatchingIds(
            Game game, UUID playerId, java.util.function.Predicate<Card> filter) {
        return game.view().player(playerId).crypt().stream()
                .filter(c -> c.optionalCard().map(filter::test).orElse(false))
                .map(View::id)
                .toList();
    }

    static void damageRetainer(Game game, View ret, int dmg) {
        int remaining = ret.optionalInteger(Attributes.LIFE, 0) - dmg;
        if (remaining <= 0) {
            StandardGameActions.burnPermanentToAshHeap(game, ret);
        } else {
            ret.set(Attributes.LIFE, remaining);
        }
    }

    static void equipOrEmployFromHand(Game game, ActionView action, int poolDiscount, int bloodDiscount) {
        View actor = action.actingMinion();
        View target = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (actor == null || !(target instanceof CardView card) || card.region() != Region.HAND) {
            return;
        }
        if (game.wouldSelfContest(actor.controllerId(), card)
                || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, card, actor)) {
            return;
        }
        Card def = card.optionalCard().orElse(null);
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (def != null) {
            int rawPool = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
            int rawBlood = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
            // Exclusive pool-OR-blood discount when both poolDiscount and bloodDiscount are positive
            int pCost;
            int bCost;
            if (poolDiscount > 0 && bloodDiscount > 0) {
                if (rawPool > 0 && rawBlood > 0) {
                    // Prefer whichever reduces more (or pool if blood cannot be reduced more than pool)
                    if (Math.min(rawBlood, bloodDiscount) > Math.min(rawPool, poolDiscount)) {
                        pCost = rawPool;
                        bCost = Math.max(0, rawBlood - bloodDiscount);
                    } else {
                        pCost = Math.max(0, rawPool - poolDiscount);
                        bCost = rawBlood;
                    }
                } else if (rawPool > 0) {
                    pCost = Math.max(0, rawPool - poolDiscount);
                    bCost = rawBlood;
                } else {
                    pCost = rawPool;
                    bCost = Math.max(0, rawBlood - bloodDiscount);
                }
            } else {
                pCost = Math.max(0, rawPool - poolDiscount);
                bCost = Math.max(0, rawBlood - bloodDiscount);
            }
            if (pCost > ctrl.pool() || bCost > actor.optionalInteger(Attributes.BLOOD, 0)) {
                return;
            }
            if (pCost > 0) {
                StandardGameActions.payPool(game, ctrl, pCost);
            }
            if (bCost > 0) {
                StandardGameActions.payBlood(actor, bCost);
            }
            String type = def.get(Card.TYPE);
            if (type != null && type.contains(CardTypes.RETAINER)) {
                int life = CardCostCalculator.parsePrintedCost(def, Card.LIFE);
                if (life > 0) {
                    card.set(Attributes.LIFE, life);
                    card.set(Attributes.STARTING_LIFE, life);
                }
            }
        }
        card.set(Attributes.CONTROLLER, actor.controllerId());
        net.vekn.vtes.effects.standard.StandardCardFollowUpActions.applyPreContestEquipEffects(game, ctrl, card);
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        card.syncProvidedGameActions();
        ctrl.reconcile();
        game.reconcile();
        game.view().fireTriggersNow(
                net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
        if (ctrl.hand().size() < ctrl.effectiveHandSize()) {
            game.queue().push(Events.drawToHandsize(actor.controllerId()));
        }
    }

    static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && filter.test(subject, v));
    }

    static BiPredicate<Game, View> existsActorScopedView_Wave16(BiPredicate<View, View> filter) {
        return (game, actor) -> game != null && actor != null
                && game.views().anyMatch(v -> filter.test(actor, v));
    }

    static BiPredicate<Game, View> existsOtherReadyMinion(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.id().equals(subject.id())
                && filter.test(subject, v));
    }

    static Optional<View> findActionSource(Game game, ActionView action) {
        return action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .flatMap(cid -> findView_Wave20(game, cid));
    }

    static Optional<View> findView(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    static Optional<View> findView_Wave20(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    static void gainPool(PlayerView player, int amount) {
        Objects.requireNonNull(player, "player is null");
        if (amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    /**
     * Builds a simple +1 stealth pool-gain action ({@code Art Scam} {@code 100099} or
     * {@code Dark Mirror of the Mind} {@code 100494}).
     *
     * @param id         KRCG card identifier
     * @param name       printed card name
     * @param clan       optional required clan, or {@code null}
     * @param assignable acting minion requirement
     * @param poolGain   pool gained on success
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gainPoolAction(
            String id, String name, String clan, BiPredicate<Game, View> assignable, int poolGain) {
        CardBuilder b = actionCard(id, name, null, 0);
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        return b.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            PlayerView p = action.actingPlayer();
                            p.set(Attributes.POOL, p.pool() + poolGain);
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked()));
    }

    static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

    static void healAllyLife(View ally, int amount) {
        if (ally == null || amount <= 0
                || ally.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || ally.isAnyContested()) {
            return;
        }
        int starting = allyStartingLife(ally);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

    static int allyStartingLife(View ally) {
        int persisted = ally.optionalInteger(Attributes.STARTING_LIFE, 0);
        if (persisted > 0) {
            return persisted;
        }
        return ally.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
    }

    static EntityChoiceArgument inPlayCardArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT, EntityType.MINION)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    static EntityChoiceArgument inPlayCardArgument_Wave16(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.PERMANENT)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    static EntityChoiceArgument inPlayMinionArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    static EntityChoiceArgument inPlayMinionArgument_Wave16(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    static void inflictDamage(Game game, View target, int amount) {
        if (game == null || target == null || amount <= 0) {
            return;
        }
        net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(
                game, null, target, amount, false);
    }

    static boolean isActionDirectedAtControlledMinion(Game game, View subject) {
        return game.view().currentAction()
                .filter(ActionView::isDirected)
                .flatMap(a -> a.targetMinion()
                        .or(() -> a.targetCard().filter(v -> isMinion().test(game, v))))
                .map(t -> subject.controllerId().equals(t.controllerId()))
                .orElse(false);
    }

    static boolean isAttachedReadyBearer(Game game, View provider, View subject) {
        return game != null
                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                && subject != null && isReady().test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    static boolean isControlledByPrey(View actor, View target) {
        if (actor == null || target == null || actor.game() == null) {
            return false;
        }
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        PlayerView prey = ctrl.prey();
        return prey != null && !prey.isOusted() && !prey.id().equals(ctrl.id())
                && prey.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    static boolean isDamagedAlly(Game game, View v) {
        if (v == null || v.isAnyContested() || !isAlly().test(game, v) || !isReady().test(game, v)) {
            return false;
        }
        int starting = allyStartingLife(v);
        return starting > 0 && v.optionalInteger(Attributes.LIFE, 0) < starting;
    }

    static boolean isEquipment(View v) {
        return v != null && v.isInPlay() && !v.isAnyContested()
                && (v.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)
                || v.optionalCard().map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false));
    }

    static boolean isNonLocationEquipment(View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        if (v.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)) {
            return true;
        }
        return v.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE))
                        && !c.isLocation())
                .orElse(false);
    }

    static boolean isEquipment_ActionWave14(View v) {
        return isNonLocationEquipment(v);
    }

    static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isAnyContested()
                && v.optionalCard().map(c -> CardTypes.RETAINER.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

    static int lockAllUnlockedOrun(View subject) {
        return lockUnlockedOrun(subject, Integer.MAX_VALUE);
    }

    static int lockUnlockedOrun(View subject, int maxToLock) {
        int count = 0;
        for (View v : subject.attachedViews()) {
            if (count >= maxToLock) {
                break;
            }
            if (v.isInPlay()
                    && !v.isAnyContested()
                    && WellKnownCards.ORUN.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && !v.optionalBoolean(Attributes.LOCKED, false)) {
                v.set(Attributes.LOCKED, true);
                count++;
            }
        }
        return count;
    }

    static EntityChoiceArgument otherActivePlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                        .map(View::id)
                        .toList())
                .build();
    }

    static EntityChoiceArgument otherPlayerArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted() && !p.id().equals(av.controllerId()))
                        .map(View::id).toList())
                .build();
    }

    static List<View> otherReadyCircleBloodBrothers(Game game, View subject) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && hasClan(Clan.BLOOD_BROTHER).test(game, v)
                        && net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .toList();
    }

    static EntityChoiceArgument otherReadyMinionArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(v -> !v.id().equals(actor.id()))
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static int parseInt(String s, int fallback) {
        if (s == null || s.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    result.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore invalid UUID token
                }
            }
        }
        return result;
    }

    static void moveCardToTopOfLibrary(PlayerView player, CardView card) {
        if (player == null || card == null) {
            return;
        }
        int minIdx = player.library().stream()
                .filter(c -> !c.id().equals(card.id()))
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .min()
                .orElse(1);
        card.set(Attributes.INDEX, minIdx - 1);
        card.moveTo(Region.LIBRARY);
        player.reconcile();
    }

    static void putActionCardInPlayOnController(
            Game game, ActionView action, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                PlayerView ctrl = game.view().player(action.actingPlayerId());
                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                card.moveTo(Region.IN_PLAY);
                ctrl.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                card.syncProvidedGameActions();
                game.checkContest(card);
                game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.of(
                        net.vekn.vtes.triggers.TriggerType.CARD_ENTER_PLAY, card.id()));
                game.reconcile();
            }
        });
    }

    static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                && isReady().test(av.game(), v)
                                && isVampire().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

    static GameActionDefinitionBuilder rescueTorporAction(
            int bloodCost, int bonusBlood, BiPredicate<Game, View> assignable, BiPredicate<Game, View> torporFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .rescue()
                        .baseStealth(1)
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && !t.isAnyContested())
                                .ifPresent(target -> {
                                    net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                                            .completeRescueToReady(game, action.actingMinion(), target);
                                    if (bonusBlood > 0) {
                                        StandardGameActions.gainBloodCapped(target, bonusBlood);
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire in torpor to rescue")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> torporFilter.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked(),
                        existsViewMatching(torporFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    static EntityChoiceArgument youngerReadyVampireArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.subject()
                        .map(s -> youngerReadyVampires(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    static List<View> youngerReadyVampires(Game game, View subject) {
        int cap = capacityOf_Wave20(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && capacityOf_Wave20(v) < cap)
                .toList();
    }
}
