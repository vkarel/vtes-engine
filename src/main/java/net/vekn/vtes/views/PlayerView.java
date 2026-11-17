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
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

/**
 * Player-level view managing player state including pool, hand, library, crypt, ash heap,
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
     * @param game the game instance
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
     * Computes the official cancel reaction priority order starting from this player:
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
     * Returns the player's current pool count.
     *
     * @return pool count
     */
    public int pool() {
        return optionalInteger(Attributes.POOL, 0);
    }

    /**
     * Returns the number of transfers available to this player during the influence phase.
     *
     * @return transfers count
     */
    public int transfers() {
        return optionalInteger(Attributes.TRANSFERS, 0);
    }

    /**
     * Returns the player's maximum hand size.
     *
     * @return hand size
     */
    public int handSize() {
        return optionalInteger(Attributes.HAND_SIZE, 0);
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
     * Returns the sorted list of cards currently in this player's library.
     *
     * @return list of library card views
     */
    public List<CardView> library() {
        return library != null ? library : fetchLibrary();
    }

    /**
     * Returns the sorted list of cards currently in this player's ash heap (discard pile).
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
     * Returns the sorted list of cards currently in this player's uncontrolled region.
     *
     * @return list of uncontrolled card views
     */
    public List<CardView> uncontrolled() {
        return uncontrolled != null ? uncontrolled : fetchUncontrolled();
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
     * Queries and returns all cards currently residing in this player's uncontrolled region.
     *
     * @return sorted list of uncontrolled cards
     */
    protected List<CardView> fetchUncontrolled() {
        return game().views().filter(myCardsInRegion(Region.UNCONTROLLED))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    /**
     * Randomly shuffles the specified list of cards, updating their index attributes.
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
     * Creates a predicate matching cards controlled by this player in the given region.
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
     * Draws the top card from the library into the player's hand and reconciles cached view references.
     *
     * @return an {@link Optional} containing the drawn card view, or empty if the library was empty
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
     * Draws the top card from the crypt into the player's uncontrolled region and reconciles cached view references.
     *
     * @return an {@link Optional} containing the drawn crypt card view, or empty if the crypt was empty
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
     * Draws the top card from the crypt into the player's uncontrolled region and reconciles cached view references.
     * Alias for {@link #drawCryptCard()}.
     *
     * @return an {@link Optional} containing the drawn crypt card view, or empty if the crypt was empty
     */
    public Optional<CardView> drawCrypt() {
        return drawCryptCard();
    }

    /**
     * Draws the specified number of cards from the crypt into the uncontrolled region.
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
    public void reconcile() {
        super.reconcile();
        hand = fetchHand();
        library = fetchLibrary();
        ashHeap = fetchAshHeap();
        crypt = fetchCrypt();
        uncontrolled = fetchUncontrolled();
    }
}
