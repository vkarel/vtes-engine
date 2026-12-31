package net.vekn.vtes.cards.library.event;

import net.vekn.vtes.cards.Card;

import java.util.Map;

import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Event library card registrations (40 cards, alphabetical).
 */
public final class EventCards {

    private EventCards() {
    }

    /**
     * Registers part 1 of EventCards (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, EventCardsWave4.absimiliardsArmy("100011"));

        add(cards, EventCardsWave2.antheliosTheRedStar("100074"));

        add(cards, EventCardsWave2.becomingOfEnnoia("100148"));

        add(cards, EventCardsWave1.theBitterAndSweetStory("100163"));

        add(cards, EventCardsWave1.bloodCultAwarenessNetwork("100198"));

        add(cards, EventCardsWave2.bloodTrade("100215"));

        add(cards, EventCardsWave4.bloodWeakens("100217"));

        add(cards, EventCardsWave1.breakTheCode("100248"));

        add(cards, EventCardsWave2.conquestOfHumanity("100409"));

        add(cards, EventCardsWave3.drMarisaFletcherCdc("100577"));

        add(cards, EventCardsWave2.dragonbound("100581"));

        add(cards, EventCardsWave4.edgeExplosion("100612"));

        add(cards, EventCardsWave1.fallOfTheCamarilla("100695"));

        add(cards, EventCardsWave1.fallOfTheSabbat("100696"));

        add(cards, EventCardsWave3.fbiSpecialAffairsDivision("100709"));

        add(cards, EventCardsWave1.theFourthCycle("100781"));

        add(cards, EventCardsWave3.fueledByHeartsBlood("100796"));

        add(cards, EventCardsWave3.hungerMoon("100944"));

        add(cards, EventCardsWave3.inconnuTutelage("100970"));

        add(cards, EventCardsWave1.narrowMinds("101265"));

        add(cards, EventCardsWave2.theNewInquisition("101279"));

        add(cards, EventCardsWave2.nightmaresUponNightmares("101285"));

        add(cards, EventCardsWave3.nraPac("101305"));

        add(cards, EventCardsWave3.nsaTrio("101306"));

        add(cards, EventCardsWave3.portAuthority("101420"));

        add(cards, EventCardsWave2.recalledToTheFounder("101566"));

        add(cards, EventCardsWave4.restrictedVitae("101614"));

        add(cards, EventCardsWave4.riseOfTheNephtali("101639"));

        add(cards, EventCardsWave4.theRising("101640"));

        add(cards, EventCardsWave3.scourgeOfTheEnochians("101697"));

        add(cards, EventCardsWave1.theSlowWithering("101807"));

        add(cards, EventCardsWave2.thirst("101974"));

        add(cards, EventCardsWave1.torpidBlood("101994"));

        add(cards, EventCardsWave2.theUncoiling("102057"));

        add(cards, EventCardsWave1.theUnmasking("102079"));
    }

    /**
     * Registers part 2 of EventCards (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, EventCardsWave1.urbanJungle("102085"));

        add(cards, EventCardsWave4.veilOfDarkness("102095"));

        add(cards, EventCardsWave2.waitingGame("102136"));

        add(cards, EventCardsWave3.whiteNightsMassacre("102178"));

        add(cards, EventCardsWave1.wormwood("102194"));
    }
}
