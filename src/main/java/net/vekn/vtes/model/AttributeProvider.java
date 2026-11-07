package net.vekn.vtes.model;

import java.util.Optional;

public interface AttributeProvider {
    String get(String key);

    default Optional<String> getOptional(String key) {
        return Optional.ofNullable(get(key));
    }
}
