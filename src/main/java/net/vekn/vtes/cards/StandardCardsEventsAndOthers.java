package net.vekn.vtes.cards;

import java.util.Map;

/**
 * Registry helper for standard Event, Power, Conviction, and other miscellaneous cards.
 */
final class StandardCardsEventsAndOthers {
    private StandardCardsEventsAndOthers() {
    }

    /**
     * Registers standard Event and miscellaneous cards into the provided map.
     *
     * @param cards the target map
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100007").name("Abjure").type("Power").disciplines("red"));
        add(cards, CardBuilder.create("100011").name("Absimiliard's Army").type("Event"));
        add(cards, CardBuilder.create("100074").name("Anthelios, The Red Star").type("Event"));
        add(cards, CardBuilder.create("100148").name("Becoming of Ennoia").type("Event"));
        add(cards, CardBuilder.create("100198").name("Blood Cult Awareness Network").type("Event"));
        add(cards, CardBuilder.create("100215").name("Blood Trade").type("Event"));
        add(cards, CardBuilder.create("100217").name("Blood Weakens").type("Event"));
        add(cards, CardBuilder.create("100248").name("Break the Code").type("Event"));
        add(cards, CardBuilder.create("100322").name("Champion").type("Power").disciplines("def"));
        add(cards, CardBuilder.create("100409").name("Conquest of Humanity").type("Event"));
        add(cards, CardBuilder.create("100551").name("Discern").type("Power").disciplines("jud"));
        add(cards, CardBuilder.create("100575").name("Donate").type("Power").disciplines("mar"));
        add(cards, CardBuilder.create("100577").name("Dr. Marisa Fletcher, CDC").type("Event"));
        add(cards, CardBuilder.create("100581").name("Dragonbound").type("Event"));
        add(cards, CardBuilder.create("100612").name("Edge Explosion").type("Event"));
        add(cards, CardBuilder.create("100709").name("FBI Special Affairs Division").type("Event"));
        add(cards, CardBuilder.create("100695").name("Fall of the Camarilla").type("Event"));
        add(cards, CardBuilder.create("100696").name("Fall of the Sabbat").type("Event"));
        add(cards, CardBuilder.create("100764").name("Foresee").type("Power").disciplines("viz"));
        add(cards, CardBuilder.create("100796").name("Fueled by Heart's Blood").type("Event"));
        add(cards, CardBuilder.create("100919").name("Hide").type("Power").disciplines("inn"));
        add(cards, CardBuilder.create("100944").name("Hunger Moon").type("Event"));
        add(cards, CardBuilder.create("100953").name("Illuminate").type("Power").disciplines("inn"));
        add(cards, CardBuilder.create("100970").name("Inconnu Tutelage").type("Event"));
        add(cards, CardBuilder.create("100991").name("Inspire").type("Power").disciplines("inn"));
        add(cards, CardBuilder.create("101305").name("NRA PAC").type("Event"));
        add(cards, CardBuilder.create("101306").name("NSA Trio").type("Event"));
        add(cards, CardBuilder.create("101265").name("Narrow Minds").type("Event"));
        add(cards, CardBuilder.create("101285").name("Nightmares upon Nightmares").type("Event"));
        add(cards, CardBuilder.create("101420").name("Port Authority").type("Event"));
        add(cards, CardBuilder.create("101492").name("Project").type("Power").disciplines("mar"));
        add(cards, CardBuilder.create("101557").name("React with Conviction").type("Conviction"));
        add(cards, CardBuilder.create("101566").name("Recalled to the Founder").type("Event"));
        add(cards, CardBuilder.create("101592").name("Rejuvenate").type("Power").disciplines("def"));
        add(cards, CardBuilder.create("101611").name("Respire").type("Power").disciplines("red"));
        add(cards, CardBuilder.create("101614").name("Restricted Vitae").type("Event"));
        add(cards, CardBuilder.create("101639").name("Rise of the Nephtali").type("Event"));
        add(cards, CardBuilder.create("101697").name("Scourge of the Enochians").type("Event"));
        add(cards, CardBuilder.create("101705").name("Second Sight").type("Conviction"));
        add(cards, CardBuilder.create("101752").name("Shame").type("Power").disciplines("red"));
        add(cards, CardBuilder.create("101886").name("Strike with Conviction").type("Conviction"));
        add(cards, CardBuilder.create("101908").name("Surge").type("Power").disciplines("ven"));
        add(cards, CardBuilder.create("100163").name("The Bitter and Sweet Story").type("Event"));
        add(cards, CardBuilder.create("100781").name("The Fourth Cycle").type("Event"));
        add(cards, CardBuilder.create("101279").name("The New Inquisition").type("Event"));
        add(cards, CardBuilder.create("101640").name("The Rising").type("Event"));
        add(cards, CardBuilder.create("101807").name("The Slow Withering").type("Event"));
        add(cards, CardBuilder.create("102057").name("The Uncoiling").type("Event"));
        add(cards, CardBuilder.create("102079").name("The Unmasking").type("Event"));
        add(cards, CardBuilder.create("101974").name("Thirst").type("Event"));
        add(cards, CardBuilder.create("101994").name("Torpid Blood").type("Event"));
        add(cards, CardBuilder.create("102085").name("Urban Jungle").type("Event"));
        add(cards, CardBuilder.create("102095").name("Veil of Darkness").type("Event"));
        add(cards, CardBuilder.create("102120").name("Vigilance").type("Power").disciplines("jud"));
        add(cards, CardBuilder.create("102136").name("Waiting Game").type("Event"));
        add(cards, CardBuilder.create("102178").name("White Nights Massacre").type("Event"));
        add(cards, CardBuilder.create("102194").name("Wormwood").type("Event"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
