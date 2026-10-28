package net.vekn.vtes.views;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import com.google.common.base.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

public class PlayerView extends View {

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
        return optionalInteger(Attributes.VICTORY_POINTS);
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
        Collections.shuffle(cards);
        IntStream.range(0, cards.size()).forEach(i -> cards.get(i).set(Attributes.INDEX, i));
    }

    protected Predicate<View> myCardsInRegion(Region region) {
        return view -> view.controllerId().equals(id()) && view.type().equals(EntityType.CARD)
                && view.region().equals(region);
    }

    @Override
    protected void recalculate() {

    }
}
