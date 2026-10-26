package net.vekn.vtes.views;

import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;

public abstract class View<T extends View<T>> {
    public static final String CARD_ID = "cardId";

    private final Game game;
    private final UUID entityId;

    protected View(Game game, UUID entityId) {
        this.game = game;
        this.entityId = entityId;
        if(!typeAssert())
            throw new EntityException(game.id(), entityId, String.format("not of type %s", this.getClass().getName()));
        copyBaseAttributes();
    }

    public <U extends View<U>> U as(Class<U> javaClass) {
        if(javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        throw new EntityException(game.id(), entityId, String.format("Cannot cast to %s", javaClass.getName()));
    }

    protected Integer getInteger(String attribute) {
        return convertedGet(Conversions::toInteger, attribute);
    }

    protected <U extends Enum<U>> U getEnum(String attribute, Class<U> enumClass) {
        return convertedGet(value -> Conversions.toEnum(value, enumClass), attribute);
    }

    protected UUID getId(String attribute) {
        return convertedGet(Conversions::toId, attribute);
    }

    protected <U> U convertedGet(Function<String, U> conversion, String attribute) {
        try {
            return conversion.apply(get(attribute));
        }
        catch(ValueFormatException e) {
            throw new EntityException(game.id(), entityId, String.format("Conversion failed for attribute %s", attribute), e);
        }
    }
  
    protected Entity getEntity() {
        return game.getEntity(entityId);
    }

    protected String get(String attribute) {
        return getEntity().get(attribute);
    }

    protected Card card() {
        return game.cards().byId(getEntity().get(CARD_ID));
    }

    protected abstract void copyBaseAttributes();

    protected abstract boolean typeAssert();
}
