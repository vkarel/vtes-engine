package net.vekn.vtes.views;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.AttributeSupplier;
import net.vekn.vtes.model.Entity;

public abstract class View implements AttributeProvider {
    private final Game game;
    private final UUID entityId;

    protected View(Game game, UUID entityId) {
        this.game = game;
        this.entityId = entityId;
        if (!typeAssert())
            throw new EntityException(game.id(), entityId, String.format("not of type %s", this.getClass().getName()));
    }

    public UUID id() {
        return entityId;
    }

    public EntityType type() {
        return getEntity().type();
    }

    void markDirty() {
        game.markDirty(entityId);
    }

    protected Game game() {
        return game;
    }

    void set(String attribute, String value) {
        String current = get(attribute);
        if (!Objects.equals(current, value)) {
            getEntity().set(attribute, value);
            markDirty();
        }
    }

    void set(String attribute, int value) {
        set(attribute, String.valueOf(value));
    }

    void set(String attribute, UUID value) {
        set(attribute, value.toString());
    }

    public <U extends View> U as(Class<U> javaClass) {
        if (javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        throw new EntityException(game.id(), entityId, String.format("Cannot cast to %s", javaClass.getName()));
    }

    public Region region() {
        return withCatch(attributeNonEmpty(Attributes.REGION).asEnum(Region.class), Attributes.REGION).get();
    }

    public String cardId() {
        return withCatch(attributeNonEmpty(Attributes.CARD_ID), Attributes.CARD_ID).get();
    }

    public UUID ownerId() {
        return withCatch(attributeNonEmpty(Attributes.OWNER).asId(), Attributes.OWNER).get();
    }

    public UUID controllerId() {
        return withCatch(attributeNonEmpty(Attributes.CONTROLLER).asId(), Attributes.CONTROLLER).get();
    }

    public abstract View owner();

    public abstract View controller();

    protected Entity getEntity() {
        return game.getEntity(entityId);
    }

    @Override
    public String get(String attribute) {
        return getEntity().get(attribute);
    }

    protected Card card() {
        return game.cards().byId(cardId());
    }

    protected Integer mandatoryInteger(String attribute) {
        return withCatch(attributeNonEmpty(attribute).asInteger(), attribute).get();
    }

    protected Integer optionalInteger(String attribute) {
        return withCatch(attributeDefault(attribute, "0").asInteger(), attribute).get();
    }

    protected UUID mandatoryId(String attribute) {
        return withCatch(attributeNonEmpty(attribute).asId(), attribute).get();
    }

    protected AttributeSupplier<String> attribute(String attribute) {
        return AttributeSupplier.from(() -> getEntity().get(attribute));
    }

    protected AttributeSupplier<String> attributeNonEmpty(String attribute) {
        return attribute(attribute).throwIfEmpty();
    }

    protected AttributeSupplier<String> attributeDefault(String attribute, String defaultValue) {
        return attribute(attribute).onEmpty(() -> defaultValue);
    }

    protected <T> AttributeSupplier<T> withCatch(AttributeSupplier<T> getter, String attribute) {
        return getter
                .onCatch(
                        ValueFormatException.class,
                        e -> {
                            throw new EntityException(game.id(), entityId,
                                    String.format("Conversion failed for attribute '%s'", attribute), e);
                        })
                .onCatch(
                        NullPointerException.class,
                        npe -> {
                            throw new EntityException(game.id(), entityId,
                                    String.format("Exception during evaluating attribute '%s'", attribute), npe);
                        });
    }

    protected <T> Function<ValueFormatException, T> valueFormatExceptionMapper(String attribute) {
        return e -> {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute), e);
        };
    }

    protected abstract boolean typeAssert();

    protected abstract void recalculate();
}
