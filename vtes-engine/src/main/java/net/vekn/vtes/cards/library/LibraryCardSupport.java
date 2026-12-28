package net.vekn.vtes.cards.library;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared helper methods and constants used across multiple library card type subpackages.
 */
public final class LibraryCardSupport {

    private LibraryCardSupport() {
    }

    /**
     * Shared library card helper (BOTH_RANGES).
     */
    public static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    /**
     * Shared library card helper (CLOSE_ONLY).
     */
    public static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);


    /**
     * Shared library card helper (actorScopedMinionArgument).
     */
    public static EntityChoiceArgument actorScopedMinionArgument(BiPredicate<View, View> filter) {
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

    /**
     * Shared library card helper (addBlood).
     */
    public static void addBlood(View minion, int amount) {
        if (minion != null && amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    /**
     * Shared library card helper (applyUnpreventableDamage).
     */
    public static void applyUnpreventableDamage(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            int cur = minion.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= amount) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                minion.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        } else {
            burnBloodOrLife(game, minion, amount);
        }
    }

    /**
     * Shared library card helper (ashHeapLibraryCardIds).
     */
    public static List<UUID> ashHeapLibraryCardIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Shared library card helper (attachCombatEffect).
     */
    public static void attachCombatEffect(Game game, CombatView combat, String defId, UUID subjectId) {
        CombatEffectDefinition def = game.combatEffectDefinitions().byId(defId);
        CombatEffectView promoted = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(def.initialUses())
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .build();
        combat.reconcile();
        def.onAttach(game, combat, promoted);
    }

    /**
     * Shared library card helper (attachEffectCardTo).
     */
    public static void attachEffectCardTo(Game game, ActionEffectView eff, View host, UUID controllerId) {
        eff.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView_ReactionWave18(game, cid))
                .ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    card.set(Attributes.CONTROLLER, controllerId);
                    card.set(Attributes.ATTACHED_TO, host.id());
                    game.reconcile();
                });
    }

    /**
     * Shared library card helper (burnBloodOrLife).
     */
    public static void burnBloodOrLife(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            int cur = minion.optionalInteger(Attributes.BLOOD, 0);
            int burn = Math.min(cur, amount);
            if (burn > 0) {
                StandardGameActions.payBlood(minion, burn);
            }
        } else {
            int cur = minion.optionalInteger(Attributes.LIFE, 0);
            int next = Math.max(0, cur - amount);
            minion.set(Attributes.LIFE, next);
            if (next == 0) {
                Region zeroLifeDest = isImbued().test(game, minion) ? Region.INCAPACITATED : Region.ASH_HEAP;
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), zeroLifeDest, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    /**
     * Shared library card helper (burnPool).
     */
    public static void burnPool(Game game, PlayerView player, int amount) {
        if (player != null && amount > 0) {
            int next = Math.max(0, player.pool() - amount);
            player.set(Attributes.POOL, next);
            if (next == 0) {
                game.queue().push(Events.playerOusted(player.id()));
            }
        }
    }

    /**
     * Shared library card helper (burnUpToBlood).
     */
    public static void burnUpToBlood(View vampire, int amount) {
        int cur = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (cur > 0) {
            vampire.set(Attributes.BLOOD, Math.max(0, cur - amount));
        }
    }

    /**
     * Shared library card helper (cancelWindowCard).
     */
    public static Optional<Card> cancelWindowCard(GameActionView parent) {
        if (parent == null) {
            return Optional.empty();
        }
        Optional<UUID> playedFromHand = parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD);
        if (playedFromHand.isPresent() && parent.game().hasView(playedFromHand.get())) {
            return parent.game().getView(playedFromHand.get()).optionalCard();
        }
        return parent.provider()
                .filter(p -> !parent.subjectId().map(p.id()::equals).orElse(false))
                .flatMap(View::optionalCard);
    }

    /**
     * Shared library card helper (cancelWindowCardMatches).
     */
    public static boolean cancelWindowCardMatches(
            Game game, View subject, boolean requireYoungerActor,
            Set<String> allowedTypes, Set<String> requiredAnyDisciplines) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        Card card = cancelWindowCard(parent).orElse(null);
        if (card == null) {
            return false;
        }
        if (requireYoungerActor) {
            View actor = parent.subject().orElse(null);
            if (!isYoungerVampire(game, actor, subject)) {
                return false;
            }
        }
        boolean typeMatch = allowedTypes.isEmpty()
                || allowedTypes.stream().anyMatch(t -> matchesParentCardCategory(parent, card, t));
        if (!typeMatch) {
            return false;
        }
        if (requiredAnyDisciplines.isEmpty()) {
            return true;
        }
        return CardRequirements.gameActionUsesAnyDiscipline(parent, requiredAnyDisciplines);
    }

    /**
     * Shared library card helper (capacityOf).
     */
    public static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    /**
     * Shared library card helper (discOption).
     */
    public static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effect,
            String discCode,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effect)
                .assignable(superior ? vampireWithSuperior(discCode) : vampireWith(discCode))
                .usable(StandardGameActions.handProviderUsable());
        BiPredicate<Game, View> usable = bloodCost > 0 ? canPayBlood(bloodCost) : null;
        if (extraUsable != null) {
            usable = usable == null ? extraUsable : allOf(usable, extraUsable);
        }
        if (usable != null) {
            b.usable(usable);
        }
        return b;
    }

    /**
     * Shared library card helper (discardPlayedHandCard).
     */
    public static void discardPlayedHandCard(Game game, GameActionView av) {
        av.provider().ifPresent(card -> {
            Region region = card.optionalEnum(Attributes.REGION, Region.class, null);
            if (region == Region.HAND || region == Region.AS_IS_PLAYED) {
                card.moveTo(Region.ASH_HEAP);
                game.reconcile();
            }
        });
    }

    /**
     * Shared library card helper (existsActorScopedView).
     */
    public static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, actor) -> game != null && actor != null
                && game.views().anyMatch(v -> filter.test(actor, v));
    }

    /**
     * Shared library card helper (findUnlockedAttachedByCardId).
     */
    public static Optional<View> findUnlockedAttachedByCardId(View host, String cardId) {
        if (host == null) {
            return Optional.empty();
        }
        return host.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .findFirst();
    }

    /**
     * Shared library card helper (findView).
     */
    public static Optional<View> findView(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    /**
     * Shared library card helper (findView_ActionWave14).
     */
    public static Optional<View> findView_ActionWave14(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    /**
     * Shared library card helper (findView_ReactionWave18).
     */
    public static Optional<View> findView_ReactionWave18(Game game, UUID id) {
        Objects.requireNonNull(game, "game is null");
        return id == null ? Optional.empty() : Optional.of(game.getView(id));
    }

    /**
     * Shared library card helper (handStrikeDefinition).
     */
    public static StrikeDefinition handStrikeDefinition(String defId, String cardId, int bonusDamage) {
        return StrikeDefinition.builder(defId, StrikeKind.HAND_STRIKE)
                .allowedRanges(CLOSE_ONLY)
                .bonusDamage(bonusDamage)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                            + combat.handStrikeDamageBonus(striker.id()) + bonusDamage);
                    if (dmg > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(cardId)
                                .damageType(combat.handStrikeDamageType(striker.id()))
                                .initialAmount(dmg)
                                .build());
                    }
                })
                .build();
    }

    /**
     * Shared library card helper (hasCardType).
     */
    public static boolean hasCardType(Card c, String expectedType) {
        String type = c.get(Card.TYPE);
        if (type == null || expectedType == null) {
            return false;
        }
        for (String token : type.split("/")) {
            if (token.trim().equalsIgnoreCase(expectedType.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Shared library card helper (hasDisciplineLevel).
     *
     * @param minion   candidate minion view
     * @param disc     discipline name or 3-letter code
     * @param superior {@code true} to require superior proficiency
     * @return {@code true} if {@code minion} actually possesses the required level
     */
    public static boolean hasDisciplineLevel(View minion, String disc, boolean superior) {
        if (minion == null || disc == null || disc.isBlank()) {
            return false;
        }
        String fullName = DisciplineHelper.toDiscipline(disc.toLowerCase());
        String key = fullName != null ? fullName : disc;
        DisciplineLevel lvl = CardRequirements.effectiveDisciplineLevel(minion, key);
        if (lvl == null || lvl == DisciplineLevel.NONE) {
            return false;
        }
        return !superior || lvl == DisciplineLevel.SUPERIOR;
    }

    /**
     * Shared library card helper (inPlayMinionArgument).
     */
    public static EntityChoiceArgument inPlayMinionArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Shared library card helper (isActionSucceeded).
     */
    public static BiPredicate<Game, View> isActionSucceeded() {
        return (game, s) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.SUCCESSFUL)
                .orElse(false);
    }

    /**
     * Shared library card helper (isAttachedReadyBearer).
     */
    public static boolean isAttachedReadyBearer(Game game, View provider, View subject) {
        if (game == null
                || provider == null || !provider.isInPlay() || provider.isAnyContested()
                || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                || subject == null || !isReady().test(game, subject)
                || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
            return false;
        }
        boolean isNonLocationEquipment = provider.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)) && !c.isLocation())
                .orElse(false);
        return !isNonLocationEquipment
                || (!subject.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                && !subject.booleanValue(Attributes.CANNOT_USE_EQUIPMENT, false).value());
    }

    /**
     * Returns {@code true} if {@code view} currently counts as Equipment in play, excluding
     * Equipment-Locations ({@code [LSJ 20080114]}) and typeless attached cards such as
     * {@code Enhanced Coagulant} ({@code [ANK 20220818]}).
     *
     * @param view candidate in-play view, may be null
     * @return {@code true} when {@code view} is in play and counts as Equipment
     */
    public static boolean isInPlayEquipment(View view) {
        return view != null
                && view.isInPlay()
                && !view.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                && view.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)) && !c.isLocation())
                .orElse(false);
    }

    /**
     * Enforces {@code [RTR 19960112]} when control of an Equipment-Location changes (e.g.
     * {@code Ankara Citadel}, {@code Dartmoor}, {@code Inveraray}, {@code Living Manse},
     * {@code Local 1111}, {@code Palatial Estate}): relocates it to a controlled minion of
     * {@code newControllerId} if not already on one, or burns it if {@code newControllerId}
     * controls no minions.
     *
     * @param game            active game
     * @param location        the equipment-location view
     * @param newControllerId new controlling Methuselah player UUID
     */
    public static void relocateEquipmentLocationOnControlChange(Game game, View location, UUID newControllerId) {
        if (game == null || location == null || newControllerId == null || !location.isInPlay()) {
            return;
        }
        boolean isEquipLocation = location.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)) && c.isLocation())
                .orElse(false);
        if (!isEquipLocation) {
            return;
        }
        location.set(Attributes.CONTROLLER, newControllerId);
        Optional<View> currentHost = location.attachedToId()
                .filter(game::hasView)
                .map(game::getView);
        if (currentHost.isPresent()
                && newControllerId.equals(currentHost.get().optionalId(Attributes.CONTROLLER).orElse(null))
                && currentHost.get().isInPlay()) {
            return;
        }
        currentHost.ifPresent(h -> h.detachView(location));
        Optional<View> replacement = game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && newControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .findFirst();
        if (replacement.isPresent()) {
            replacement.get().attachView(location);
            game.reconcile();
        } else {
            StandardGameActions.burnPermanentToAshHeap(game, location);
        }
    }

    /**
     * Shared library card helper (isYoungerVampire).
     */
    public static boolean isYoungerVampire(Game game, View candidate, View reference) {
        if (candidate == null || reference == null) {
            return false;
        }
        return isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value()
                < reference.integerValue(Attributes.CAPACITY, 0).value();
    }

    /**
     * Shared library card helper (matchesParentCardCategory).
     */
    public static boolean matchesParentCardCategory(GameActionView parent, Card card, String category) {
        return switch (category) {
            case "Action" -> parent.actionType() == GameActionType.ACTION
                    && parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()
                    && parent.provider().flatMap(View::optionalCard).isPresent();
            case "Action Modifier" -> parent.actionType() == GameActionType.MODIFIER
                    && parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent();
            case "Combat" -> parent.actionType() == GameActionType.COMBAT
                    && parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent();
            case "Reaction" -> parent.actionType() == GameActionType.REACTION
                    && parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent();
            case "Master" -> parent.actionType() == GameActionType.MASTER
                    && parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent();
            default -> hasCardType(card, category);
        };
    }

    /**
     * Returns the number of oath counters placed on {@code target} by {@code sourceVampireId}.
     *
     * @param target          vampire view carrying oath counters, may be {@code null}
     * @param sourceVampireId UUID of the vampire that placed the oath counters, may be {@code null}
     * @return non-negative oath counter count
     */
    public static int oathCountersFrom(View target, UUID sourceVampireId) {
        return CardRequirements.oathCountersFrom(target, sourceVampireId);
    }

    /**
     * Shared library card helper (parseOathCounters).
     */
    public static Map<UUID, Integer> parseOathCounters(String raw) {
        Map<UUID, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split(":", 2);
            if (parts.length == 2) {
                try {
                    UUID id = UUID.fromString(parts[0].trim());
                    int count = Integer.parseInt(parts[1].trim());
                    if (count > 0) {
                        map.merge(id, count, Integer::sum);
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return map;
    }

    /**
     * Shared library card helper (parseUuidCsv).
     */
    public static List<UUID> parseUuidCsv(String raw) {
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
                    // Skip invalid token
                }
            }
        }
        return result;
    }

    /**
     * Shared library card helper (payActionBloodCost).
     */
    public static void payActionBloodCost(ActionView action, int cost) {
        if (cost > 0) {
            StandardGameActions.payBlood(action.actingMinion(), cost);
        }
    }

    /**
     * Shared library card helper (queueStandaloneCombat).
     */
    public static void queueStandaloneCombat(Game game, UUID actingId, UUID defendingId) {
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, actingId);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, defendingId);
    }

    /**
     * Queues a combat effect definition to be attached to {@code targetMinionId} as soon as the
     * next queued combat launches (used by {@code Follow the Blood} and {@code Fast Reaction}).
     *
     * @param game           the current game instance
     * @param targetMinionId beneficiary or target combatant UUID
     * @param effectDefId    combat effect definition ID
     */
    public static void enqueueCombatEffectForNextCombat(Game game, UUID targetMinionId, String effectDefId) {
        if (game == null || targetMinionId == null || effectDefId == null || effectDefId.isBlank()) {
            return;
        }
        String token = targetMinionId + "|" + effectDefId.trim();
        String existing = game.view().optionalString(Attributes.QUEUED_COMBAT_EFFECT_IDS).orElse("");
        game.view().set(Attributes.QUEUED_COMBAT_EFFECT_IDS, existing.isBlank() ? token : existing + "," + token);
    }

    /**
     * Shared library card helper (referendumVotingWindow).
     */
    public static BiPredicate<Game, View> referendumVotingWindow() {
        return allOf(
                hasActiveReferendum(),
                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING),
                (game, subject) -> game.view().currentReferendum()
                        .map(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                        .orElse(false));
    }

    /**
     * Shared library card helper (reflexCancelFrenzyAction) with zero blood cost.
     *
     * @param discipline required discipline code (e.g. {@code "abo"})
     * @return configured reflex frenzy-cancellation builder
     */
    public static GameActionDefinitionBuilder reflexCancelFrenzyAction(String discipline) {
        return reflexCancelFrenzyAction(discipline, 0);
    }

    /**
     * Shared library card helper building a {@code [REFLEX]} reaction canceling a frenzy card
     * played on this vampire as it is played.
     *
     * @param discipline required discipline code (e.g. {@code "abo"})
     * @param bloodCost  printed blood cost required to play this reflex (0 if free)
     * @return configured reflex frenzy-cancellation builder
     */
    public static GameActionDefinitionBuilder reflexCancelFrenzyAction(String discipline, int bloodCost) {
        BiPredicate<Game, View> frenzyOnSelf = (game, subject) -> {
            GameActionView ga = game.view().currentGameAction().orElse(null);
            Card frenzyCard = ga != null ? cancelWindowCard(ga).orElse(null) : null;
            if (ga == null || frenzyCard == null || !frenzyCard.isFrenzy()) {
                return false;
            }
            if (subject == null) {
                return false;
            }
            if (game.view().currentCombat()
                    .map(c -> c.isFrenzyCancelForbidden(subject.id()))
                    .orElse(false)) {
                return false;
            }
            if (Optional.of(subject.id()).equals(ga.subjectId())
                    || Optional.of(subject.id()).equals(ga.optionalId(Attributes.TARGET_MINION))) {
                return true;
            }
            // [LSJ 20051113]: Combat frenzy cards played by opposing combatant (e.g. Terror Frenzy)
            // target the opposing minion implicitly via CombatView.
            return ga.definition().type() == GameActionType.COMBAT
                    && game.view().currentCombat()
                    .filter(c -> ga.subjectId()
                            .map(casterId -> subject.id().equals(c.opposingMinionId(casterId)))
                            .orElse(false))
                    .isPresent();
        };
        BiPredicate<Game, View> usability = bloodCost > 0
                ? allOf(isReady(), canPayBlood(bloodCost), frenzyOnSelf)
                : allOf(isReady(), frenzyOnSelf);
        return GameActionDefinitionBuilder.create()
                .reaction()
                .reflex()
                .assignable(vampireWith(discipline))
                .usable(StandardGameActions.handProviderUsable())
                .usable(usability)
                .evaluate((game, av) -> {
                    // [RBK cancel-a-card] [ANK 20260216]: Non-action frenzy cards (combat, master,
                    // modifier, reaction) canceled as played still have their costs paid.
                    GameActionView parent = av.parent();
                    if (parent != null && parent.definition().type() != GameActionType.ACTION) {
                        parent.set(Attributes.COST_STILL_PAID, true);
                    }
                    av.cancelParent();
                    av.provider().ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        card.optionalId(Attributes.OWNER)
                                .map(game.view()::player)
                                .ifPresent(PlayerView::reconcile);
                    });
                });
    }

    /**
     * Shared library card helper (retrieveAshHeapLibraryCard).
     */
    public static void retrieveAshHeapLibraryCard(Game game, ActionView action) {
        UUID actingPlayerId = action.actingPlayerId();
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> findView_ActionWave14(game, cid))
                .ifPresent(card -> {
                    View chosen = null;
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && actingPlayerId.equals(card.optionalId(Attributes.OWNER).orElse(null))) {
                        chosen = card;
                    } else {
                        // [LSJ 20050228]: If the originally targeted copy left the ash heap,
                        // another copy of the same named card still in the ash heap may be fetched.
                        String wantedCardId = card.optionalString(Attributes.CARD_ID).orElse(null);
                        if (wantedCardId != null) {
                            chosen = action.actingPlayer().ashHeap().stream()
                                    .filter(c -> wantedCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .findFirst()
                                    .orElse(null);
                        }
                    }
                    if (chosen != null) {
                        PlayerView ctrl = action.actingPlayer();
                        chosen.set(Attributes.CONTROLLER, actingPlayerId);
                        chosen.set(Attributes.INDEX, ctrl.hand().size());
                        chosen.moveTo(Region.HAND);
                        ctrl.reconcile();
                        if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                            ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                        }
                        game.view().appendCurrentActionLogDetail(
                                "Retrieved " + chosen.optionalCard().map(Card::name).orElse("library card")
                                        + " from ash heap to hand");
                    }
                });
    }

    /**
     * Shared library card helper (shuffleIntoOwnerLibrary).
     */
    public static void shuffleIntoOwnerLibrary(Game game, View card) {
        UUID attachedTo = card.optionalId(Attributes.ATTACHED_TO).orElse(null);
        if (attachedTo != null && game.hasView(attachedTo)) {
            game.getView(attachedTo).detachView(card);
        }
        PlayerView owner = game.view().player(card.ownerId());
        card.set(Attributes.CONTROLLER, owner.id());
        card.set(Attributes.LOCKED, false);
        for (String attr : List.of(
                Attributes.LIFE,
                Attributes.BLOOD,
                Attributes.STRENGTH,
                Attributes.BLEED_AMOUNT,
                Attributes.STEALTH,
                Attributes.INTERCEPT,
                Attributes.USED_THIS_TURN,
                Attributes.COUNTERS,
                Attributes.STARTING_LIFE,
                Attributes.RECRUITED_BY_MINION,
                Attributes.RECRUITED_WITH_SUPERIOR,
                Attributes.PROHIBITED_ACTIONS_THIS_TURN)) {
            if (card.optionalEntityString(attr).isPresent()) {
                card.set(attr, (String) null);
            }
        }
        card.moveTo(Region.LIBRARY);
        owner.reconcile();
        owner.shuffle(owner.library());
        game.reconcile();
    }

    /**
     * Shared library card helper (startingLifeOf).
     */
    public static int startingLifeOf(View v) {
        return v.optionalCard()
                .map(c -> Conversions.toInteger(c.get(Card.LIFE)))
                .orElse(0);
    }

    /**
     * Transfers an in-play equipment or retainer to {@code newHost}; refuses the transfer
     * (leaving the card where it is) if {@code newHost} cannot legally hold it.
     *
     * @param game    the active game
     * @param card    the equipment or retainer view
     * @param newHost the destination minion view
     */
    public static void transferEquipmentOrRetainer(Game game, View card, View newHost) {
        transferEquipmentOrRetainer(game, card, newHost, false);
    }

    /**
     * Checks whether {@code newHost} can legally receive {@code card} (equipment or retainer),
     * enforcing movement prohibitions (e.g., {@code Vial of Zapathasura's Vitae}), equipment/retainer
     * prohibition flags, ranged weapon prohibitions, and Vehicle uniqueness ({@code [LSJ 19980831]}).
     *
     * @param game    the active game
     * @param card    the equipment or retainer view
     * @param newHost the destination minion view
     * @return {@code true} if {@code newHost} can legally hold {@code card}
     */
    public static boolean canReceiveEquipmentOrRetainer(Game game, View card, View newHost) {
        return canReceiveEquipmentOrRetainer(game, card, newHost, Set.of());
    }

    /**
     * Checks whether {@code newHost} can legally receive {@code card}, ignoring any cards in
     * {@code leavingHostIds} that are simultaneously being moved away from {@code newHost}
     * (e.g., simultaneous Vehicle swaps via {@code Heidelberg Castle, Germany}).
     *
     * @param game           the active game
     * @param card           the equipment or retainer view
     * @param newHost        the destination minion view
     * @param leavingHostIds card IDs simultaneously leaving {@code newHost}
     * @return {@code true} if {@code newHost} can legally hold {@code card}
     */
    public static boolean canReceiveEquipmentOrRetainer(
            Game game, View card, View newHost, Set<UUID> leavingHostIds) {
        if (card == null || newHost == null) {
            return false;
        }
        // Vial of Zapathasura's Vitae (102391): "This card cannot be moved or stolen to another minion."
        if ("102391".equals(card.optionalString(Attributes.CARD_ID).orElse(null))
                && card.optionalId(Attributes.ATTACHED_TO).filter(prev -> !prev.equals(newHost.id())).isPresent()) {
            return false;
        }
        boolean isEquip = card.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false)
                || card.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false);
        boolean isRetainer = card.optionalCard()
                .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER))
                .orElse(false);
        boolean isLocation = card.optionalCard().map(Card::isLocation).orElse(false);
        boolean isVehicle = card.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                .orElse(false);
        boolean forbiddenByAnachronism = isEquip
                && newHost.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()
                && card.optionalCard()
                .map(net.vekn.vtes.effects.standard.StandardCardFollowUpActions::isRangedWeaponOtherThanIvoryBow)
                .orElse(false);
        boolean isMaxOnePerMinion = card.optionalCard().map(Card::isMaxOnePerMinion).orElse(false);
        String cardDefId = card.optionalString(Attributes.CARD_ID).orElse(null);
        boolean forbidden = ((isEquip || isRetainer)
                && newHost.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value())
                || (isRetainer && newHost.booleanValue(Attributes.CANNOT_HAVE_RETAINERS, false).value())
                || forbiddenByAnachronism
                || (isEquip && !isLocation
                && (newHost.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || "102326".equals(newHost.optionalString(Attributes.CARD_ID).orElse(null))))
                || (isVehicle && newHost.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !att.id().equals(card.id())
                && (leavingHostIds == null || !leavingHostIds.contains(att.id()))
                && att.optionalCard().map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE))).orElse(false)))
                || (isMaxOnePerMinion && cardDefId != null && newHost.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !att.id().equals(card.id())
                && (leavingHostIds == null || !leavingHostIds.contains(att.id()))
                && cardDefId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
        return !forbidden;
    }

    /**
     * Transfers an in-play equipment or retainer to {@code newHost}. When {@code burnIfForbidden}
     * is {@code true} (for forced combat transfers such as {@code Wooden Stake} per
     * {@code [LSJ 19980831]}), burns {@code card} to the Ash Heap if {@code newHost} cannot hold
     * it; otherwise refuses the transfer and leaves {@code card} untouched.
     *
     * @param game            the active game
     * @param card            the equipment or retainer view
     * @param newHost         the destination minion view
     * @param burnIfForbidden whether to burn {@code card} if {@code newHost} cannot legally hold it
     */
    public static void transferEquipmentOrRetainer(Game game, View card, View newHost, boolean burnIfForbidden) {
        if (newHost == null) {
            return;
        }
        // Vial of Zapathasura's Vitae (102391): "This card cannot be moved or stolen to another minion."
        if ("102391".equals(card.optionalString(Attributes.CARD_ID).orElse(null))
                && card.optionalId(Attributes.ATTACHED_TO).filter(prev -> !prev.equals(newHost.id())).isPresent()) {
            return;
        }
        if (!canReceiveEquipmentOrRetainer(game, card, newHost, Set.of())) {
            if (burnIfForbidden) {
                // [LSJ 19980831]: Forced equipment transfer to a minion that cannot have it burns the equipment.
                StandardGameActions.burnPermanentToAshHeap(game, card);
            }
            return;
        }
        UUID oldCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID newCtrlId = newHost.controllerId();
        card.optionalId(Attributes.ATTACHED_TO)
                .flatMap(hid -> findView_ActionWave14(game, hid))
                .ifPresent(oldHost -> oldHost.detachView(card));
        card.set(Attributes.CONTROLLER, newCtrlId);
        card.moveTo(Region.IN_PLAY);
        newHost.attachView(card);
        game.checkContest(card);
        if (oldCtrlId != null) {
            game.view().player(oldCtrlId).reconcile();
        }
        if (!Objects.equals(oldCtrlId, newCtrlId)) {
            game.view().player(newCtrlId).reconcile();
        }
    }

    /**
     * Shared library card helper (youngerUncontrolledClanIds).
     */
    public static List<UUID> youngerUncontrolledClanIds(Game game, View actor, Clan requiredClan) {
        if (game == null || actor == null || requiredClan == null) {
            return List.of();
        }
        int actorCap = capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> hasClan(requiredClan).test(game, c))
                .filter(c -> capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
    }

    /**
     * Shared library card helper (youngerVampireChoice).
     */
    public static EntityChoiceArgument youngerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && subj != null && isYoungerVampire(av.game(), v, subj))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    /**
     * Returns {@code true} if {@code attachedCard} can legally be moved onto {@code newHost}
     * (used by {@code Shadow of Taint} {@code 101739}): checks in-play/uncontested status,
     * {@link Card#MAX_ONE_PER_MINION}, equipment/retainer prohibitions, and card type compatibility.
     *
     * @param game         active game, may be {@code null}
     * @param attachedCard card currently attached to a minion, may be {@code null}
     * @param newHost      candidate destination minion, may be {@code null}
     * @return {@code true} if moving {@code attachedCard} onto {@code newHost} is legal
     */
    public static boolean canMoveAttachedCardToHost(Game game, View attachedCard, View newHost) {
        if (game == null || attachedCard == null || newHost == null
                || !attachedCard.isInPlay() || attachedCard.isAnyContested()
                || !newHost.isInPlay() || newHost.isAnyContested()
                || !isMinion().test(game, newHost)) {
            return false;
        }
        if (attachedCard.attachedToId().map(newHost.id()::equals).orElse(false)) {
            return false;
        }
        Card staticCard = attachedCard.optionalCard().orElse(null);
        if (staticCard == null) {
            return false;
        }
        if ("true".equalsIgnoreCase(staticCard.get(Card.MAX_ONE_PER_MINION))
                && !notHasAttachedCard(staticCard.id()).test(game, newHost)) {
            return false;
        }
        String type = staticCard.get(Card.TYPE);
        boolean isEquipOrRetainer = type != null
                && (type.contains("Equipment") || type.contains("Retainer"));
        if (isEquipOrRetainer && !canReceiveEquipmentOrRetainer(game, attachedCard, newHost)) {
            return false;
        }
        return true;
    }

    /**
     * Returns {@code true} if {@code parentAction} in {@code CANCEL_WINDOW} represents playing a
     * card from hand (or as if from hand per {@code [LSJ 20060106]}) that would be put on a
     * targeted minion (used by {@code Treat the Sick Mind [OBE]} {@code 102016}).
     *
     * @param game         active game, may be {@code null}
     * @param parentAction cancel-window parent game action view, may be {@code null}
     * @return {@code true} if the played card would be placed on a minion
     */
    public static boolean isCardPutOnMinion(Game game, GameActionView parentAction) {
        if (game == null || parentAction == null) {
            return false;
        }
        Card card = cancelWindowCard(parentAction).orElse(null);
        if (card == null || card.isCrypt()) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        // Equipment, Retainer, Discipline Masters, and cards that attach to a targeted minion
        if (type.contains("Equipment") || type.contains("Retainer") || card.isDisciplineMaster()) {
            return true;
        }
        if (type.contains("Master")) {
            return parentAction.optionalId(Attributes.TARGET_MINION).isPresent()
                    || parentAction.optionalId(Attributes.TARGET).isPresent();
        }
        // Action cards that put themselves on a minion (attach / provide abilities / have attribute effects / maxOnePerMinion)
        if (type.contains("Action") && !type.contains("Political Action")) {
            return !card.providedGameActions(game).toList().isEmpty()
                    || !card.attributeEffects().isEmpty()
                    || !card.triggers(game).toList().isEmpty()
                    || !card.actionModifiers().isEmpty()
                    || "true".equalsIgnoreCase(card.get(Card.MAX_ONE_PER_MINION));
        }
        return false;
    }
}
