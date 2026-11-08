package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;

import com.google.common.base.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;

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
        return game().getView(predatorId(), PlayerView.class);
    }

    public PlayerView prey() {
        return game().getView(preyId(), PlayerView.class);
    }

    public Integer victoryPoints() {
        return optionalInteger(Attributes.VICTORY_POINTS, 0);
    }

    public int pool() {
        return optionalInteger(Attributes.POOL, 0);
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

    public void initialize() {
        reconcile();
        // shuffle cards before the game starts
        shuffle(crypt);
        shuffle(library);
        reconcile();

        // set initial values
        set(Attributes.VICTORY_POINTS, 0);
        set(Attributes.POOL, 30);
    }

    public void initialize(Deck deck) {
        Objects.requireNonNull(deck, "Deck is null");
        if (!game().deckValidator().validate(deck, game().cards())) {
            throw new EntityException(game().id(), id(), "Invalid deck");
        }

        int cryptIndex = 0;
        int libraryIndex = 0;
        for (Map.Entry<String, Integer> entry : deck.cards().entrySet()) {
            String cardId = entry.getKey();
            int count = entry.getValue();
            Card card = game().cards().byId(cardId);
            boolean isCrypt = card.isCrypt();
            Region region = isCrypt ? Region.CRYPT : Region.LIBRARY;

            for (int i = 0; i < count; i++) {
                int index = isCrypt ? cryptIndex++ : libraryIndex++;
                Entity cardEntity = Entity.builder()
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, id())
                        .attribute(Attributes.CONTROLLER, id())
                        .attribute(Attributes.CARD_ID, cardId)
                        .attribute(Attributes.REGION, region)
                        .attribute(Attributes.INDEX, index)
                        .build();
                game().registerEntity(cardEntity);
            }
        }

        initialize();
    }

    public List<GameActionDefinition> availableActions() {
        GameView gameView = game().getView(game().id(), GameView.class);
        GameWindow currentWindow = gameView.currentWindow();
        UUID activePlayerId = gameView.activePlayerId();
        if (!id().equals(activePlayerId)
                && currentWindow != GameWindow.REACTION_WINDOW
                && currentWindow != GameWindow.COMBAT_ROUND) {
            return List.of();
        }
        List<GameActionDefinition> result = new ArrayList<>();
        List<CardView> currentHand = hand != null ? hand : fetchHand();
        for (CardView cardView : currentHand) {
            result.addAll(cardView.availableActions());
        }
        return Collections.unmodifiableList(result);
    }

    public List<CardView> hand() {
        return hand != null ? hand : fetchHand();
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
