package net.vekn.vtes.cards;

import com.google.common.collect.ImmutableMap;

import java.util.HashMap;
import java.util.Map;

public final class StandardCards {
    private StandardCards() {
    }

    public static Cards create() {
        Map<String, Card> cards = new HashMap<>();
        cards.put("20001", test1());
        return new CardsRepository(ImmutableMap.copyOf(cards));
    }

    private static Card test1() {
        return CardBuilder.create("20001").name("test1").clan("Brujah").build();
    }
}
