package net.vekn.vtes.effects;

import net.vekn.vtes.views.Value;

@FunctionalInterface
public interface AttributeEffect {
    Value<String> alter(Value<String> current);

    default String attribute() {
        return null;
    }

    default boolean appliesTo(String attribute) {
        String target = attribute();
        return target == null || target.equals(attribute);
    }
}

