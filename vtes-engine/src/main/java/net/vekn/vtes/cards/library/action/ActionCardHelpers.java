package net.vekn.vtes.cards.library.action;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Shared templates, predicates, and helpers for Action library cards.
 */
public final class ActionCardHelpers {

    private ActionCardHelpers() {
    }

static final String ACTION_COMBAT_TYPE = "Action / Combat";

static final String ACTION_REACT_TYPE = "Action / Reaction";

static final String ACTION_TYPE = "Action";

static final String BLOOD_BROTHER_CLAN = "Blood Brother";

static final String CHOIR_CARD_ID = "100345";

static final String EQUIPMENT_TYPE = "Equipment";

static final String ORUN_ID = "101331";

static final String RETAINER_TYPE = "Retainer";

static CardBuilder actionCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(ACTION_TYPE);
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
                .type(ACTION_TYPE);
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
                .type(ACTION_TYPE);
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
                .type(ACTION_TYPE);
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
                            .filter(v -> v.isInPlay() && !v.isContested())
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

static EntityChoiceArgument actorScopedCardArgument_ActionWave14(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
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
                .entityTypes(EntityType.CARD)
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
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                .ifPresent(v -> StandardGameActions.gainBlood(v, bloodAmount))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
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
                        && game.views().anyMatch(v -> targetFilter.test(subject, v))));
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
        int cap = capacityOf_Wave20(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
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
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id).toList())
                .build();
    }

static void attachActionCardToView(
            Game game, ActionView action, View host, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                host.attachView(card);
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.reconcile();
            }
        });
    }

static void attachPlayedActionToActor(Game game, ActionView action) {
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = actorOpt.get();
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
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
                .usable(maxOne ? allOf(base, notHasAttachedCard(cardId)) : base);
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
            if (!isVampire().test(game, v) || !isReady().test(game, v)) {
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
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target ->
                                        action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .argument(inPlayMinionArgument(validTarget))
                        .assignable(actorRequirement)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(validTarget))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name(name + ": Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(pid -> game.views().filter(v -> pid.equals(v.id())).findFirst())
                                            .flatMap(card -> card.optionalId(Attributes.ATTACHED_TO))
                                            .ifPresent(hostId -> action.set(Attributes.TARGET_MINION, hostId));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested() || subject == null) {
                                return false;
                            }
                            View host = provider.optionalId(Attributes.ATTACHED_TO)
                                    .flatMap(hid -> game.views().filter(v -> hid.equals(v.id())).findFirst())
                                    .orElse(null);
                            if (host == null || host.id().equals(subject.id())
                                    || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                return false;
                            }
                            return !otherPlayerOnly || !subject.controllerId().equals(host.controllerId());
                        }));
    }

static GameActionDefinitionBuilder burnCardAsDirectedAction(String cardId, String cardName) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_directed")
                .name("Burn " + cardName)
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> findActionSource(game, action)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .assignable(isMinion())
                .usable(isReadyAndUnlocked())
                .usable((game, provider, subject) -> provider != null && provider.isInPlay());
    }

static void burnChoirsForPreyPoolLoss(Game game, ActionView action, int poolPerChoir) {
        PlayerView ctrl = action.actingPlayer().orElse(null);
        if (ctrl == null) {
            return;
        }
        UUID selfSourceId = action.sourceCard().map(View::id).orElse(null);
        List<View> choirs = game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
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
                .flatMap(tid -> game.views().filter(v -> tid.equals(v.id())).findFirst())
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
                        .assignable(vampireWithSuperior("mel"))
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":influence_burn")
                        .name("Choir: Burn in Influence Phase")
                        .onPhaseBegin(Phase.INFLUENCE)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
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
                        && ORUN_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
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
        View actor = action.actingMinion().orElse(null);
        View target = action.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findView_Wave20(game, cid)).orElse(null);
        if (actor == null || !(target instanceof CardView card) || card.region() != Region.HAND) {
            return;
        }
        Card def = card.optionalCard().orElse(null);
        if (def != null) {
            int pCost = Math.max(0, CardCostCalculator.parsePrintedCost(def, Card.POOL_COST) - poolDiscount);
            int bCost = Math.max(0, CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST) - bloodDiscount);
            if (pCost > 0) {
                StandardGameActions.payPool(game, game.view().player(actor.controllerId()), pCost);
            }
            if (bCost > 0) {
                StandardGameActions.payBlood(actor, bCost);
            }
        }
        card.moveTo(Region.IN_PLAY);
        card.set(Attributes.CONTROLLER, actor.controllerId());
        actor.attachView(card);
        game.reconcile();
    }

static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && filter.test(subject, v));
    }

static BiPredicate<Game, View> existsActorScopedView_Wave16(BiPredicate<View, View> filter) {
        return (game, actor) -> game != null && actor != null
                && game.views().anyMatch(v -> filter.test(actor, v));
    }

static BiPredicate<Game, View> existsOtherReadyMinion(BiPredicate<View, View> filter) {
        return (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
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
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

static Optional<View> findView_Wave20(Game game, UUID id) {
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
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
                        .resolveAction((game, action) -> action.actingPlayer()
                                .ifPresent(p -> p.set(Attributes.POOL, p.pool() + poolGain))))
                .assignable(assignable)
                .usable(isReadyAndUnlocked()));
    }

static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

static void healAllyLife(View ally, int amount) {
        int starting = ally.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

static EntityChoiceArgument inPlayCardArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD, EntityType.PERMANENT, EntityType.MINION)
                .regions(Region.IN_PLAY, Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

static EntityChoiceArgument inPlayCardArgument_Wave16(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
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
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

static EntityChoiceArgument inPlayMinionArgument_Wave16(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

static void inflictDamage(Game game, View target, int amount) {
        if (isAlly().test(game, target)) {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

static boolean isActionDirectedAtControlledMinion(Game game, View subject) {
        return game.view().currentAction()
                .flatMap(ActionView::targetMinion)
                .map(t -> subject.controllerId().equals(t.controllerId()))
                .orElse(false);
    }

static boolean isAttachedReadyBearer(Game game, View provider, View subject) {
        return game != null
                && provider != null && provider.isInPlay() && !provider.isContested()
                && subject != null && isReady().test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

static boolean isControlledByPrey(View actor, View target) {
        if (actor == null || target == null || actor.game() == null) {
            return false;
        }
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        PlayerView prey = ctrl.prey();
        return prey != null && prey.id().equals(target.optionalId(Attributes.CONTROLLER).orElse(null));
    }

static boolean isDamagedAlly(Game game, View v) {
        if (v == null || !isAlly().test(game, v) || !isReady().test(game, v)) {
            return false;
        }
        int starting = v.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
        return v.optionalInteger(Attributes.LIFE, 0) < starting;
    }

static boolean isEquipment(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

static boolean isEquipment_ActionWave14(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> LibraryCardSupport.EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE))
                        && !Boolean.parseBoolean(c.get(Card.LOCATION))).orElse(false);
    }

static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

static int lockAllUnlockedOrun(View subject) {
        int count = 0;
        for (View v : subject.attachedViews()) {
            if (v.isInPlay()
                    && ORUN_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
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
        int circle = circleOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && hasClan(BLOOD_BROTHER_CLAN).test(game, v)
                        && circleOf(v) == circle)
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
                            .filter(v -> v.isInPlay() && !v.isContested())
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

static void putActionCardInPlayOnController(
            Game game, ActionView action, java.util.function.Consumer<CardView> customizer) {
        findActionSource(game, action).ifPresent(v -> {
            if (v instanceof CardView card) {
                card.moveTo(Region.IN_PLAY);
                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                card.set(Attributes.ATTACHED_TO, action.actingPlayerId());
                if (customizer != null) {
                    customizer.accept(card);
                }
                game.reconcile();
            }
        });
    }

static EntityChoiceArgument readyVampireTargetArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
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
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .ifPresent(target -> {
                                    StandardGameActions.moveRescuedVampireToReady(game, target);
                                    if (bonusBlood > 0) {
                                        StandardGameActions.gainBloodCapped(target, bonusBlood);
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                        existsViewMatching(torporFilter)));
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
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && capacityOf_Wave20(v) < cap)
                .toList();
    }
}
