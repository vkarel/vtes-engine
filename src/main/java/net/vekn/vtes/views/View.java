package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;

public abstract class View implements AttributeProvider {
    private final Game game;
    private final UUID entityId;
    private final List<View> attachedViews = new ArrayList<>();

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

    public void set(String attribute, String value) {
        String current = get(attribute);
        if (!Objects.equals(current, value)) {
            getEntity().set(attribute, value);
            markDirty();
        }
    }

    public void set(String attribute, int value) {
        set(attribute, String.valueOf(value));
    }

    public void set(String attribute, boolean value) {
        set(attribute, String.valueOf(value));
    }

    public void set(String attribute, UUID value) {
        set(attribute, value.toString());
    }

    public <E extends Enum<E>> void set(String attribute, E value) {
        set(attribute, value.name());
    }

    public <U extends View> U as(Class<U> javaClass) {
        if (javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        throw new EntityException(game.id(), entityId, String.format("Cannot cast to %s", javaClass.getName()));
    }

    public Region region() {
        return mandatoryEnum(Attributes.REGION, Region.class);
    }

    public String cardId() {
        return mandatoryString(Attributes.CARD_ID);
    }

    public UUID ownerId() {
        return mandatoryId(Attributes.OWNER);
    }

    public UUID controllerId() {
        return mandatoryId(Attributes.CONTROLLER);
    }

    public abstract View owner();

    public abstract View controller();

    public List<View> attachedViews() {
        return Collections.unmodifiableList(attachedViews);
    }

    public Optional<UUID> attachedToId() {
        return optionalId(Attributes.ATTACHED_TO);
    }

    public Optional<View> attachedTo() {
        return attachedToId().map(game::getView);
    }

    public void attachView(View view) {
        Objects.requireNonNull(view, "View is null");
        view.set(Attributes.ATTACHED_TO, id());
        if (!attachedViews.contains(view)) {
            attachedViews.add(view);
        }
    }

    public void detachView(View view) {
        Objects.requireNonNull(view, "View is null");
        if (Optional.of(id()).equals(view.optionalId(Attributes.ATTACHED_TO))) {
            view.set(Attributes.ATTACHED_TO, (String) null);
        }
        attachedViews.remove(view);
    }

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

    public List<GameActionDefinition> gameActions() {
        card().gameActions(game())
                .filter(ga -> false);
        return null;
    }

    private <T> T convert(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute));
        }
        try {
            return converter.apply(raw);
        } catch (ValueFormatException e) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute), e);
        }
    }

    private <T> Optional<T> convertOptional(String attribute, Function<String, T> converter) {
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(converter.apply(raw));
        } catch (ValueFormatException e) {
            throw new EntityException(game.id(), entityId,
                    String.format("Conversion failed for attribute '%s'", attribute), e);
        }
    }

    public String mandatoryString(String attribute) {
        return convert(attribute, Function.identity());
    }

    public Integer mandatoryInteger(String attribute) {
        return convert(attribute, Conversions::toInteger);
    }

    public UUID mandatoryId(String attribute) {
        return convert(attribute, Conversions::toId);
    }

    public <E extends Enum<E>> E mandatoryEnum(String attribute, Class<E> enumClass) {
        return convert(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    public Boolean mandatoryBoolean(String attribute) {
        return convert(attribute, Boolean::valueOf);
    }

    public Optional<String> optionalString(String attribute) {
        return convertOptional(attribute, Function.identity());
    }

    public Optional<Integer> optionalInteger(String attribute) {
        return convertOptional(attribute, Conversions::toInteger);
    }

    public Optional<UUID> optionalId(String attribute) {
        return convertOptional(attribute, Conversions::toId);
    }

    public <E extends Enum<E>> Optional<E> optionalEnum(String attribute, Class<E> enumClass) {
        return convertOptional(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    public Optional<Boolean> optionalBoolean(String attribute) {
        return convertOptional(attribute, Boolean::valueOf);
    }

    public String optionalString(String attribute, String defaultValue) {
        return optionalString(attribute).orElse(defaultValue);
    }

    public Integer optionalInteger(String attribute, int defaultValue) {
        return optionalInteger(attribute).orElse(defaultValue);
    }

    public UUID optionalId(String attribute, UUID defaultValue) {
        return optionalId(attribute).orElse(defaultValue);
    }

    public <E extends Enum<E>> E optionalEnum(String attribute, Class<E> enumClass, E defaultValue) {
        return optionalEnum(attribute, enumClass).orElse(defaultValue);
    }

    public Boolean optionalBoolean(String attribute, boolean defaultValue) {
        return optionalBoolean(attribute).orElse(defaultValue);
    }

    protected abstract boolean typeAssert();

    public void reconcile() {
        attachedViews.clear();
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .forEach(attachedViews::add);
    }
}
