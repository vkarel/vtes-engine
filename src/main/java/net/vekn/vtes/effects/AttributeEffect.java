package net.vekn.vtes.effects;

import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

@FunctionalInterface
public interface AttributeEffect {
    Value<String> alter(Value<String> current);

    default String attribute() {
        return null;
    }

    default boolean test(View host) {
        return true;
    }

    default boolean appliesTo(String attribute, View host) {
        String target = attribute();
        return (target == null || target.equals(attribute)) && test(host);
    }

    default boolean appliesTo(String attribute) {
        return appliesTo(attribute, null);
    }
}

