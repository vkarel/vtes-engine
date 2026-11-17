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
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;

public class PlayerView extends View {
    private List<CardView> hand;
    private List<CardView> library;
    private List<CardView> ashHeap;
    private List<CardView> crypt;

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

    public UUID playerExternalId() {
        return mandatoryId(Attributes.PLAYER_EXTERNAL_ID);
    }

    public UUID predatorId() {
        return mandatoryId(Attributes.PREDATOR);
    }

    public UUID preyId() {
        return mandatoryId(Attributes.PREY);
    }

    public PlayerView predator() {
        return optionalId(Attributes.PREDATOR)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    public PlayerView prey() {
        return optionalId(Attributes.PREY)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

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

    public Integer victoryPoints() {
        return optionalInteger(Attributes.VICTORY_POINTS, 0);
    }

    public int pool() {
        return optionalInteger(Attributes.POOL, 0);
    }

    public int handSize() {
        return optionalInteger(Attributes.HAND_SIZE, 0);
    }

    public int masterActions() {
        return optionalInteger(Attributes.MASTER_ACTIONS, 0);
    }

    public List<CardView> library() {
        return library != null ? library : fetchLibrary();
    }

    public List<CardView> ashHeap() {
        return ashHeap != null ? ashHeap : fetchAshHeap();
    }

    public List<CardView> crypt() {
        return crypt != null ? crypt : fetchCrypt();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.PLAYER);
    }

    protected List<CardView> fetchHand() {
        return game().views().filter(myCardsInRegion(Region.HAND))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    protected List<CardView> fetchLibrary() {
        return game().views().filter(myCardsInRegion(Region.LIBRARY))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    protected List<CardView> fetchAshHeap() {
        return game().views().filter(myCardsInRegion(Region.ASH_HEAP))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    protected List<CardView> fetchCrypt() {
        return game().views().filter(myCardsInRegion(Region.CRYPT))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(card -> card.index()))
                .toList();
    }

    public void shuffle(List<CardView> cards) {
        if (cards == null || cards.isEmpty()) {
            return;
        }
        List<CardView> modifiable = new ArrayList<>(cards);
        Collections.shuffle(modifiable);
        IntStream.range(0, modifiable.size()).forEach(i -> modifiable.get(i).set(Attributes.INDEX, i));
    }

    protected Predicate<View> myCardsInRegion(Region region) {
        return view -> view.controllerId().equals(id()) && view.type().equals(EntityType.CARD)
                && view.region().equals(region);
    }

    public List<CardView> hand() {
        return hand != null ? hand : fetchHand();
    }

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

    @Override
    public void reconcile() {
        super.reconcile();
        hand = fetchHand();
        library = fetchLibrary();
        ashHeap = fetchAshHeap();
        crypt = fetchCrypt();
    }
}
