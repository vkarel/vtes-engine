package net.vekn.vtes.cards;

import com.google.common.collect.ImmutableMap;

import java.util.HashMap;
import java.util.Map;

public final class StandardCards {
    private StandardCards() {
    }

    public static Cards create() {
        Map<String, Card> cards = new HashMap<>();
        return new CardsRepository(ImmutableMap.copyOf(cards));
    }
}
