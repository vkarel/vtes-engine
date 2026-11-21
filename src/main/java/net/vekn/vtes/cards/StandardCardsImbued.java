package net.vekn.vtes.cards;

import java.util.Map;

/**
 * Registry helper for standard Imbued crypt cards.
 */
final class StandardCardsImbued {

    private StandardCardsImbued() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200102")
                .name("Anna \"Dictatrix11\" Suljic (G4)")
                .type("Imbued")
                .clan("Martyr")
                .capacity(6)
                .group(4)
                .disciplines("mar red viz"));

        add(cards, CardBuilder.create("200181")
                .name("B\u00e9atrice \"Oracle171\" Tremblay (G4)")
                .type("Imbued")
                .clan("Innocent")
                .capacity(3)
                .group(4)
                .disciplines("inn ven"));

        add(cards, CardBuilder.create("200397")
                .name("Earl \"Shaka74\" Deams (G4)")
                .type("Imbued")
                .clan("Visionary")
                .capacity(6)
                .group(4)
                .disciplines("jud mar viz"));

        add(cards, CardBuilder.create("200432")
                .name("Erick \"Shophet125\" Franco (G4)")
                .type("Imbued")
                .clan("Judge")
                .capacity(4)
                .group(4)
                .disciplines("inn jud"));

        add(cards, CardBuilder.create("200479")
                .name("Fran\u00e7ois \"Warden\" Loehr (G4)")
                .type("Imbued")
                .clan("Judge")
                .capacity(3)
                .group(4)
                .disciplines("def jud"));

        add(cards, CardBuilder.create("200632")
                .name("Inez \"Nurse216\" Villagrande (G4)")
                .type("Imbued")
                .clan("Innocent")
                .capacity(3)
                .group(4)
                .disciplines("inn"));

        add(cards, CardBuilder.create("200656")
                .name("Jack \"Hannibal137\" Harmon (G4)")
                .type("Imbued")
                .clan("Defender")
                .capacity(4)
                .group(4)
                .disciplines("def jud"));

        add(cards, CardBuilder.create("200689")
                .name("Jennie \"Cassie247\" Orne (G4)")
                .type("Imbued")
                .clan("Visionary")
                .capacity(5)
                .group(4)
                .disciplines("inn jud viz"));

        add(cards, CardBuilder.create("200690")
                .name("Jennifer \"Flame61\" Vidisania (G4)")
                .type("Imbued")
                .clan("Avenger")
                .capacity(4)
                .group(4)
                .disciplines("ven viz"));

        add(cards, CardBuilder.create("200715")
                .name("John \"Cop90\" O'Malley (G4)")
                .type("Imbued")
                .clan("Avenger")
                .capacity(4)
                .group(4)
                .disciplines("jud ven"));

        add(cards, CardBuilder.create("200825")
                .name("Leaf \"Potter116\" Pankowski (G4)")
                .type("Imbued")
                .clan("Redeemer")
                .capacity(4)
                .group(4)
                .disciplines("inn red viz"));

        add(cards, CardBuilder.create("200846")
                .name("Liz \"Ticket312\" Thornton (G4)")
                .type("Imbued")
                .clan("Innocent")
                .capacity(2)
                .group(4)
                .disciplines("inn red"));

        add(cards, CardBuilder.create("200886")
                .name("Lupe \"Cabbie22\" Droin (G4)")
                .type("Imbued")
                .clan("Defender")
                .capacity(4)
                .group(4)
                .disciplines("def ven"));

        add(cards, CardBuilder.create("200907")
                .name("Maman Boumba (G4)")
                .type("Imbued")
                .clan("Martyr")
                .capacity(4)
                .group(4)
                .disciplines("inn mar"));

        add(cards, CardBuilder.create("200934")
                .name("Marion \"Teacher193\" Perks (G4)")
                .type("Imbued")
                .clan("Redeemer")
                .capacity(4)
                .group(4)
                .disciplines("red jud"));

        add(cards, CardBuilder.create("201103")
                .name("Paul \"Sixofswords29\" Moreton (G4)")
                .type("Imbued")
                .clan("Visionary")
                .capacity(4)
                .group(4)
                .disciplines("def viz"));

        add(cards, CardBuilder.create("201108")
                .name("Pedro Cortez (G4)")
                .type("Imbued")
                .clan("Avenger")
                .capacity(4)
                .group(4)
                .disciplines("mar ven"));

        add(cards, CardBuilder.create("201115")
                .name("Peter \"Outback295\" Rophail (G4)")
                .type("Imbued")
                .clan("Redeemer")
                .capacity(4)
                .group(4)
                .disciplines("red ven"));

        add(cards, CardBuilder.create("201386")
                .name("Travis \"Traveler72\" Miller (G4)")
                .type("Imbued")
                .clan("Martyr")
                .capacity(5)
                .group(4)
                .disciplines("mar def"));

        add(cards, CardBuilder.create("201481")
                .name("Xian \"DziDzat155\" Quan (G4)")
                .type("Imbued")
                .clan("Defender")
                .capacity(4)
                .group(4)
                .disciplines("def inn"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
