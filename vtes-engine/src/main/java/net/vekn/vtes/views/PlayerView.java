package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import com.google.common.base.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.GameActionMap;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerDefinitions;

/**
 * Player-level view managing player state including pool, hand, library, crypt,
 * ash heap,
 * victory points, predator/prey relationships, and card drawing.
 */
public class PlayerView extends View {
    private List<CardView> hand;
    private List<CardView> library;
    private List<CardView> ashHeap;
    private List<CardView> crypt;
    private List<CardView> uncontrolled;

    /**
     * Constructs a new player view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the player entity
     */
    public PlayerView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns the external client/user identifier associated with this player.
     *
     * @return external player UUID
     */
    public UUID playerExternalId() {
        return mandatoryId(Attributes.PLAYER_EXTERNAL_ID);
    }

    /**
     * Returns the UUID of this player's predator.
     *
     * @return predator player UUID
     */
    public UUID predatorId() {
        return mandatoryId(Attributes.PREDATOR);
    }

    /**
     * Returns the UUID of this player's prey.
     *
     * @return prey player UUID
     */
    public UUID preyId() {
        return mandatoryId(Attributes.PREY);
    }

    /**
     * Resolves and returns the {@link PlayerView} of this player's predator.
     *
     * @return predator player view, or null if unassigned
     */
    public PlayerView predator() {
        return optionalId(Attributes.PREDATOR)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    /**
     * Resolves and returns the {@link PlayerView} of this player's prey.
     *
     * @return prey player view, or null if unassigned
     */
    public PlayerView prey() {
        return optionalId(Attributes.PREY)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    /**
     * Computes the official cancel reaction priority order starting from this
     * player:
     * Prey -&gt; Predator -&gt; Grandprey -&gt; Grandpredator.
     *
     * @return unmodifiable list of players in cancel priority order
     */
    public List<PlayerView> cancelOrder() {
        List<PlayerView> order = new java.util.ArrayList<>();
        java.util.Set<UUID> visited = new java.util.HashSet<>();
        visited.add(id());

        // 1. Prey
        PlayerView pr = prey();
        if (pr != null && visited.add(pr.id())) {
            order.add(pr);
        }

        // 2. Predator
        PlayerView pred = predator();
        if (pred != null && visited.add(pred.id())) {
            order.add(pred);
        }

        // 3. Grandprey (prey of prey)
        if (pr != null) {
            PlayerView grandPrey = pr.prey();
            if (grandPrey != null && visited.add(grandPrey.id())) {
                order.add(grandPrey);
            }
        }

        // 4. Grandpredator (predator of predator)
        if (pred != null) {
            PlayerView grandPred = pred.predator();
            if (grandPred != null && visited.add(grandPred.id())) {
                order.add(grandPred);
            }
        }

        return Collections.unmodifiableList(order);
    }

    /**
     * Returns the player's accumulated victory points.
     *
     * @return victory point count
     */
    public Integer victoryPoints() {
        return optionalInteger(Attributes.VICTORY_POINTS, 0);
    }

    /**
     * Returns {@code true} if this player has been ousted from the game.
     *
     * @return {@code true} if ousted; {@code false} otherwise
     */
    public boolean isOusted() {
        return optionalBoolean(Attributes.OUSTED, false);
    }

    /**
     * Returns the player's current pool count.
     *
     * @return pool count
     */
    public int pool() {
        return optionalInteger(Attributes.POOL, 0);
    }

    /**
     * Returns the number of transfers available to this player during the influence
     * phase.
     *
     * @return transfers count
     */
    public int transfers() {
        return optionalInteger(Attributes.TRANSFERS, 0);
    }

    /**
     * Returns the player's effective maximum hand size, including active attribute
     * effects.
     *
     * @return effective hand size
     */
    public int handSize() {
        int capuchinBonus = game().views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "102126".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                .sum();
        int trophyLibraryBonus = (int) game().views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "102033".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalId(Attributes.ATTACHED_TO)
                        .flatMap(hostId -> game().views().filter(h -> hostId.equals(h.id())).findFirst())
                        .filter(h -> h.isInPlay() && !h.isContested())
                        .map(h -> id().equals(h.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .orElse(false))
                .count() * 2;
        return integerValue(Attributes.HAND_SIZE, 0).value()
                + optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0)
                + optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0)
                + capuchinBonus
                + trophyLibraryBonus;
    }

    /**
     * Returns the effective hand-size target for automatic draw-to-hand-size,
     * reduced by any pending delayed card replacements.
     *
     * @return effective target hand size ({@code >= 0})
     */
    public int effectiveHandSize() {
        int raptorPenalty = game().view().currentCombat()
                .map(combat -> {
                    UUID oppMinionId = null;
                    if (id().equals(combat.actingPlayerId())) {
                        oppMinionId = combat.defendingMinionId();
                    } else if (id().equals(combat.defendingPlayerId())) {
                        oppMinionId = combat.actingMinionId();
                    }
                    if (oppMinionId == null || !game().hasView(oppMinionId)) {
                        return 0;
                    }
                    return (int) game().getView(oppMinionId).attachedViews().stream()
                            .filter(v -> v.isInPlay()
                                    && !v.isContested()
                                    && "101545".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                            v.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                            .count();
                })
                .orElse(0);
        return Math.max(0, handSize() - delayedReplacementCount() - raptorPenalty);
    }

    /**
     * Records one card whose replacement is delayed until the controller's next
     * occurrence of {@code releasePhase}.
     *
     * @param releasePhase the phase at which replacement resumes, must not be null
     */
    public void addDelayedReplacement(Phase releasePhase) {
        if (releasePhase == null) {
            return;
        }
        java.util.Map<Phase, Integer> counts = parseDelayedReplacements();
        counts.merge(releasePhase, 1, Integer::sum);
        writeDelayedReplacements(counts);
    }

    /**
     * Removes one pending delayed card replacement for {@code releasePhase} (e.g., when
     * cancelling an action before its arguments are submitted).
     *
     * @param releasePhase the phase whose delayed replacement count should be decremented
     */
    public void removeDelayedReplacement(Phase releasePhase) {
        if (releasePhase == null) {
            return;
        }
        java.util.Map<Phase, Integer> counts = parseDelayedReplacements();
        Integer current = counts.get(releasePhase);
        if (current == null || current <= 0) {
            return;
        }
        if (current == 1) {
            counts.remove(releasePhase);
        } else {
            counts.put(releasePhase, current - 1);
        }
        writeDelayedReplacements(counts);
    }

    /**
     * Returns the total number of pending delayed card replacements across all
     * phases.
     *
     * @return pending delayed replacement count
     */
    public int delayedReplacementCount() {
        int phaseCount = parseDelayedReplacements().values().stream().mapToInt(Integer::intValue).sum();
        int actionCount = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        int combatCount = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        return phaseCount + actionCount + combatCount;
    }

    /**
     * Records one card whose replacement is delayed until the current minion action ends
     * (e.g. {@code Elder Intervention}).
     */
    public void addDelayedActionReplacement() {
        int current = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        set(Attributes.DELAYED_ACTION_REPLACEMENTS, current + 1);
    }

    /**
     * Releases and clears any card replacements delayed until the end of the current action.
     *
     * @return number of delayed action replacements released
     */
    public int releaseDelayedActionReplacements() {
        int current = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_ACTION_REPLACEMENTS, (String) null);
        return current;
    }

    /**
     * Records one card whose replacement is delayed until the current combat ends
     * (e.g. {@code Fake Out}, {@code Lucky Blow}).
     */
    public void addDelayedCombatReplacement() {
        int current = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        set(Attributes.DELAYED_COMBAT_REPLACEMENTS, current + 1);
    }

    /**
     * Releases and clears any card replacements delayed until the end of the current combat.
     *
     * @return number of delayed combat replacements released
     */
    public int releaseDelayedCombatReplacements() {
        int current = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_COMBAT_REPLACEMENTS, (String) null);
        return current;
    }

    /**
     * Releases and clears any delayed card replacements scheduled for
     * {@code phase}.
     *
     * @param phase the phase being entered, must not be null
     * @return number of delayed replacements released
     */
    public int releaseDelayedReplacements(Phase phase) {
        if (phase == null) {
            return 0;
        }
        java.util.Map<Phase, Integer> counts = parseDelayedReplacements();
        Integer released = counts.remove(phase);
        if (released == null || released <= 0) {
            return 0;
        }
        writeDelayedReplacements(counts);
        return released;
    }

    private java.util.Map<Phase, Integer> parseDelayedReplacements() {
        java.util.Map<Phase, Integer> result = new java.util.EnumMap<>(Phase.class);
        String raw = optionalString(Attributes.DELAYED_REPLACEMENTS).orElse("");
        if (raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=", 2);
            if (parts.length == 2) {
                try {
                    Phase p = Phase.valueOf(parts[0].trim());
                    int count = Integer.parseInt(parts[1].trim());
                    if (count > 0) {
                        result.merge(p, count, Integer::sum);
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return result;
    }

    private void writeDelayedReplacements(java.util.Map<Phase, Integer> counts) {
        if (counts.isEmpty()) {
            set(Attributes.DELAYED_REPLACEMENTS, (String) null);
            return;
        }
        String joined = counts.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey().name() + "=" + e.getValue())
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        set(Attributes.DELAYED_REPLACEMENTS, joined.isEmpty() ? null : joined);
    }

    /**
     * Returns the number of master action counters available to this player.
     *
     * @return master actions count
     */
    public int masterActions() {
        return optionalInteger(Attributes.MASTER_ACTIONS, 0);
    }

    /**
     * Returns the number of discard phase actions available to this player during
     * {@link net.vekn.vtes.enums.Phase#DISCARD}.
     *
     * @return discard actions count
     */
    public int discardActions() {
        return optionalInteger(Attributes.DISCARD_ACTIONS, 0);
    }

    /**
     * Returns the sorted list of cards currently in this player's library.
     *
     * @return list of library card views
     */
    public List<CardView> library() {
        return library != null ? library : fetchLibrary();
    }

    /**
     * Returns the sorted list of cards currently in this player's ash heap (discard
     * pile).
     *
     * @return list of ash heap card views
     */
    public List<CardView> ashHeap() {
        return ashHeap != null ? ashHeap : fetchAshHeap();
    }

    /**
     * Returns the sorted list of cards currently in this player's crypt.
     *
     * @return list of crypt card views
     */
    public List<CardView> crypt() {
        return crypt != null ? crypt : fetchCrypt();
    }

    /**
     * Returns the sorted list of cards currently in this player's uncontrolled
     * region.
     *
     * @return list of uncontrolled card views
     */
    public List<CardView> uncontrolled() {
        return uncontrolled != null ? uncontrolled : fetchUncontrolled();
    }

    @Override
    protected List<String> intrinsicGameActionIds() {
        return List.of(
                StandardGameActions.DRAW_CARD,
                StandardGameActions.DISCARD_CARD,
                StandardGameActions.INFLUENCE_DRAW_CRYPT,
                StandardGameActions.EDGE_UNLOCK_POOL,
                StandardGameActions.END_PHASE,
                StandardGameActions.PASS_CANCEL_PRIORITY);
    }

    @Override
    public List<AttributeEffect> allAttributeEffects() {
        List<AttributeEffect> all = new ArrayList<>(super.allAttributeEffects());
        all.addAll(readyMinionHandSizeEffects());
        return Collections.unmodifiableList(all);
    }

    @Override
    protected List<AttributeEffect> extraAttributeEffects() {
        return readyMinionHandSizeEffects();
    }

    private List<AttributeEffect> readyMinionHandSizeEffects() {
        if (game() == null) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>();
        List<View> attached = attachedViews();
        for (View v : game().views().toList()) {
            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !v.isContested()
                    && id().equals(v.controllerId())
                    && !attached.contains(v)) {
                for (AttributeEffect eff : v.providedAttributeEffects(this)) {
                    if (Attributes.HAND_SIZE.equals(eff.attribute())) {
                        effects.add(eff);
                    }
                }
                for (View att : v.attachedViews()) {
                    if (att.isContested()) {
                        continue;
                    }
                    for (AttributeEffect eff : att.providedAttributeEffects(v)) {
                        if (Attributes.HAND_SIZE.equals(eff.attribute())
                                && eff.appliesTo(Attributes.HAND_SIZE, att, v)) {
                            effects.add(new AttributeEffect() {
                                @Override
                                public String attribute() {
                                    return Attributes.HAND_SIZE;
                                }

                                @Override
                                public Value<String> alter(Value<String> current) {
                                    return eff.alter(v, current);
                                }

                                @Override
                                public Value<String> alter(View host, Value<String> current) {
                                    return eff.alter(v, current);
                                }
                            });
                        }
                    }
                }
            }
        }
        return effects;
    }

    @Override
    public List<GameActionDefinition> gameActions() {
        List<GameActionDefinition> base = super.gameActions();
        if (game() != null && game().view().currentWindow() == net.vekn.vtes.enums.GameWindow.CANCEL_WINDOW) {
            GameActionDefinition cancelDef = game().gameActionDefinitions()
                    .byId(StandardGameActions.TRUE_LOVES_FACE_CANCEL);
            if (cancelDef != null && cancelDef.isUsable(game(), this)) {
                List<GameActionDefinition> extended = new ArrayList<>(base);
                extended.add(cancelDef);
                return Collections.unmodifiableList(extended);
            }
        }
        return base;
    }

    /**
     * Returns all non-contested in-play permanents (minions, locations, equipment,
     * etc.)
     * and uncontrolled crypt cards currently controlled by this player.
     *
     * @return unmodifiable list of controlled permanent and uncontrolled card views
     */
    public List<View> controlledPermanents() {
        UUID selfId = id();
        return game().views()
                .filter(v -> Optional.of(selfId).equals(v.optionalId(Attributes.CONTROLLER)))
                .filter(v -> !v.isContested())
                .filter(v -> {
                    EntityType type = v.getEntity().type();
                    if (type != EntityType.CARD && type != EntityType.MINION && type != EntityType.PERMANENT) {
                        return false;
                    }
                    Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return reg == Region.READY
                            || reg == Region.TORPOR
                            || reg == Region.IN_PLAY
                            || reg == Region.UNCONTROLLED;
                })
                .toList();
    }

    /**
     * Returns {@code true} if this non-ousted player currently has at least one
     * usable
     * mandatory game action across their player-level actions, controlled
     * permanents/minions,
     * or hand cards.
     *
     * @return {@code true} if any mandatory game action is currently usable
     */
    public boolean hasMandatoryGameActions() {
        if (isOusted() || game().gameActionDefinitions() == null) {
            return false;
        }
        Game g = game();
        for (GameActionMap.GameActionEntry entry : gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (def.drawRole() != DrawActionRole.NONE) {
                continue;
            }
            View provider = resolveProvider(entry.providerId(), this);
            if (def.isMandatory(g, provider, this) && def.isUsable(g, provider, this)) {
                return true;
            }
        }
        List<View> permanents = controlledPermanents();
        for (View perm : permanents) {
            for (GameActionMap.GameActionEntry entry : perm.gameActionEntries()) {
                GameActionDefinition def = entry.definition();
                if (def.drawRole() != DrawActionRole.NONE) {
                    continue;
                }
                View provider = resolveProvider(entry.providerId(), perm);
                if (def.isMandatory(g, provider, perm) && def.isUsable(g, provider, perm)) {
                    return true;
                }
            }
        }
        List<View> contestedViews = game().views()
                .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.CONTROLLER)))
                .filter(View::isContested)
                .toList();
        for (View contested : contestedViews) {
            for (GameActionMap.GameActionEntry entry : contested.gameActionEntries()) {
                GameActionDefinition def = entry.definition();
                if (def.drawRole() != DrawActionRole.NONE) {
                    continue;
                }
                View provider = resolveProvider(entry.providerId(), contested);
                if (def.isMandatory(g, provider, contested) && def.isUsable(g, provider, contested)) {
                    return true;
                }
            }
        }
        for (CardView handCard : fetchHand()) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isEmpty()) {
                continue;
            }
            for (GameActionDefinition def : cardOpt.get().gameActions(g).toList()) {
                if (def.isAssignable(g, this)) {
                    if (def.isMandatory(g, handCard, this) && def.isUsable(g, handCard, this)) {
                        return true;
                    }
                } else {
                    for (View perm : permanents) {
                        if (def.isAssignable(g, perm)
                                && def.isMandatory(g, handCard, perm)
                                && def.isUsable(g, handCard, perm)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private View resolveProvider(UUID providerId, View fallback) {
        if (providerId == null || providerId.equals(fallback.id())) {
            return fallback;
        }
        return game().views()
                .filter(v -> providerId.equals(v.id()))
                .findFirst()
                .orElse(fallback);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.PLAYER);
    }

    /**
     * Queries and returns all cards currently residing in this player's hand.
     *
     * @return sorted list of hand cards
     */
    protected List<CardView> fetchHand() {
        return game().views().filter(myCardsInRegion(Region.HAND))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Queries and returns all cards currently residing in this player's library.
     *
     * @return sorted list of library cards
     */
    protected List<CardView> fetchLibrary() {
        return game().views().filter(myCardsInRegion(Region.LIBRARY))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Queries and returns all cards currently residing in this player's ash heap.
     *
     * @return sorted list of ash heap cards
     */
    protected List<CardView> fetchAshHeap() {
        return game().views().filter(myCardsInRegion(Region.ASH_HEAP))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Queries and returns all cards currently residing in this player's crypt.
     *
     * @return sorted list of crypt cards
     */
    protected List<CardView> fetchCrypt() {
        return game().views().filter(myCardsInRegion(Region.CRYPT))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Queries and returns all cards currently residing in this player's
     * uncontrolled region.
     *
     * @return sorted list of uncontrolled cards
     */
    protected List<CardView> fetchUncontrolled() {
        return game().views().filter(myCardsInRegion(Region.UNCONTROLLED))
                .filter(v -> v.optionalId(Attributes.ATTACHED_TO).isEmpty())
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Randomly shuffles the specified list of cards, updating their index
     * attributes.
     *
     * @param cards the cards to shuffle
     */
    public void shuffle(List<CardView> cards) {
        if (cards == null || cards.isEmpty()) {
            return;
        }
        List<CardView> modifiable = new ArrayList<>(cards);
        Collections.shuffle(modifiable);
        IntStream.range(0, modifiable.size()).forEach(i -> modifiable.get(i).set(Attributes.INDEX, i));
    }

    /**
     * Creates a predicate matching cards controlled by this player in the given
     * region.
     *
     * @param region the target region
     * @return predicate testing matching cards
     */
    protected Predicate<View> myCardsInRegion(Region region) {
        return view -> view.controllerId().equals(id()) && view.type().equals(EntityType.CARD)
                && view.region().equals(region);
    }

    /**
     * Returns the sorted list of cards currently in this player's hand.
     *
     * @return list of hand card views
     */
    public List<CardView> hand() {
        return hand != null ? hand : fetchHand();
    }

    /**
     * Draws the top card from the library into the player's hand and reconciles
     * cached view references.
     *
     * @return an {@link Optional} containing the drawn card view, or empty if the
     *         library was empty
     */
    public Optional<CardView> drawCard() {
        List<CardView> currentLibrary = library();
        if (currentLibrary.isEmpty()) {
            return Optional.empty();
        }
        int nextHandIndex = hand().size();
        CardView topCard = currentLibrary.getFirst();
        topCard.set(Attributes.REGION, Region.HAND);
        topCard.set(Attributes.INDEX, nextHandIndex);
        reconcile();
        return Optional.of(topCard);
    }

    /**
     * Discards a card identified by UUID from this player's hand into their ash
     * heap,
     * re-indexing remaining hand cards and reconciling cached view references.
     *
     * @param cardId the UUID of the card in hand to discard, must not be null
     * @return the discarded card view
     * @throws EngineInvalidArgumentException if {@code cardId} is null, is not a
     *                                        card entity,
     *                                        is not controlled by this player, or
     *                                        is not in hand
     * @throws EngineNoSuchElementException   if no card entity exists for
     *                                        {@code cardId}
     */
    public CardView discardCard(UUID cardId) {
        TraceContext.of(this, "discardCard")
                .argument("cardId", cardId)
                .requireNonNull(cardId, "CardId is null");
        return discardCard(game().getView(cardId, CardView.class));
    }

    /**
     * Discards the specified card from this player's hand into their ash heap,
     * re-indexing remaining hand cards contiguously and reconciling cached view
     * references.
     *
     * @param card the card view in hand to discard, must not be null
     * @return the discarded card view
     * @throws EngineInvalidArgumentException if {@code card} is null, is not
     *                                        controlled by
     *                                        this player, or is not currently in
     *                                        {@link Region#HAND}
     */
    public CardView discardCard(CardView card) {
        TraceContext context = TraceContext.of(this, "discardCard")
                .argument("card", card)
                .requireNonNull(card, "Card is null")
                .enter();
        context.require(() -> Optional.of(id()).equals(card.optionalId(Attributes.CONTROLLER)),
                "Card is not controlled by player");
        context.require(() -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND,
                "Card must be in HAND to discard");

        int nextAshHeapIndex = ashHeap().size();
        card.set(Attributes.INDEX, nextAshHeapIndex);
        card.moveTo(Region.ASH_HEAP);

        List<CardView> remainingHand = fetchHand();
        IntStream.range(0, remainingHand.size()).forEach(i -> remainingHand.get(i).set(Attributes.INDEX, i));
        reconcile();
        return context.leave(card);
    }

    /**
     * Draws the top card from the crypt into the player's uncontrolled region and
     * reconciles cached view references.
     *
     * @return an {@link Optional} containing the drawn crypt card view, or empty if
     *         the crypt was empty
     */
    public Optional<CardView> drawCryptCard() {
        List<CardView> currentCrypt = crypt();
        if (currentCrypt.isEmpty()) {
            return Optional.empty();
        }
        int nextUncontrolledIndex = uncontrolled().size();
        CardView topCard = currentCrypt.getFirst();
        topCard.set(Attributes.REGION, Region.UNCONTROLLED);
        topCard.set(Attributes.INDEX, nextUncontrolledIndex);
        reconcile();
        return Optional.of(topCard);
    }

    /**
     * Draws the top card from the crypt into the player's uncontrolled region and
     * reconciles cached view references.
     * Alias for {@link #drawCryptCard()}.
     *
     * @return an {@link Optional} containing the drawn crypt card view, or empty if
     *         the crypt was empty
     */
    public Optional<CardView> drawCrypt() {
        return drawCryptCard();
    }

    /**
     * Draws the specified number of cards from the crypt into the uncontrolled
     * region.
     *
     * @param count the number of cards to draw
     * @return the list of cards successfully drawn
     */
    public List<CardView> drawCryptCards(int count) {
        List<CardView> drawn = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            drawCryptCard().ifPresent(drawn::add);
        }
        return Collections.unmodifiableList(drawn);
    }

    @Override
    public void registerTriggers() {
        if (game() == null || !game().hasView(game().id())) {
            return;
        }
        GameView gameView = game().view();
        gameView.removeTriggersBySource(id());
        TriggerDefinitions triggerDefs = game().triggerDefinitions();
        if (isOusted() || triggerDefs == null) {
            return;
        }
        for (String defId : List.of(
                StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK,
                StandardTriggers.UNLOCK_PHASE_BEGIN_RESET_EDGE,
                StandardTriggers.UNLOCK_PHASE_END_CLEAR_HUNTING_GROUNDS,
                StandardTriggers.MASTER_PHASE_END_REFILL,
                StandardTriggers.INFLUENCE_PHASE_BEGIN_TRANSFERS,
                StandardTriggers.INFLUENCE_PHASE_BEGIN_READY_ALLIES,
                StandardTriggers.DISCARD_PHASE_BEGIN_ACTIONS,
                StandardTriggers.DISCARD_PHASE_END_CLEAR_TEMP_FLAGS)) {
            triggerDefs.findById(defId)
                    .ifPresent(def -> gameView.registerTrigger(Trigger.create(id(), id(), id(), def)));
        }
    }

    @Override
    public void reconcile() {
        super.reconcile();
        hand = fetchHand();
        library = fetchLibrary();
        ashHeap = fetchAshHeap();
        crypt = fetchCrypt();
        uncontrolled = fetchUncontrolled();
    }
}
