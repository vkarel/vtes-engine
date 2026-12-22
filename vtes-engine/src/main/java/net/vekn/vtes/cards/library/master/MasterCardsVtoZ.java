package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;

import java.util.Map;

import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (36 cards, alphabetical: V–Z).
 *
 * <p>Delegates all 36 card definitions to {@link MasterShard7StubHelpersV} (15 cards:
 * {@code 102088}–{@code 102134}) and {@link MasterShard7StubHelpersWtoZ} (21 cards:
 * {@code 102142}–{@code 102212}).
 */
public final class MasterCardsVtoZ {

    private MasterCardsVtoZ() {
    }

    /**
     * Registers part 1 of MasterCardsVtoZ (35 cards: {@code 102088}–{@code 102211}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        MasterShard7StubHelpersV.register(cards);
        add(cards, MasterShard7StubHelpersWtoZ.wallStreetNight("102142"));
        add(cards, MasterShard7StubHelpersWtoZ.warningSirens("102147"));
        add(cards, MasterShard7StubHelpersWtoZ.warsawStation("102149"));
        add(cards, MasterShard7StubHelpersWtoZ.warzoneHuntingGround("102150"));
        add(cards, MasterShard7StubHelpersWtoZ.wash("102151"));
        add(cards, MasterShard7StubHelpersWtoZ.wasserschlossAnifAustria("102152"));
        add(cards, MasterShard7StubHelpersWtoZ.wasteManagementOperation("102153"));
        add(cards, MasterShard7StubHelpersWtoZ.watchtowerChosenAreCalled("102155"));
        add(cards, MasterShard7StubHelpersWtoZ.watchtowerFourRideForth("102156"));
        add(cards, MasterShard7StubHelpersWtoZ.watchtowerTheWolvesFeed("102158"));
        add(cards, MasterShard7StubHelpersWtoZ.weekOfNightmares("102166"));
        add(cards, MasterShard7StubHelpersWtoZ.weepingStone("102167"));
        add(cards, MasterShard7StubHelpersWtoZ.whispersOfTheNictuku("102176"));
        add(cards, MasterShard7StubHelpersWtoZ.widerView("102180"));
        add(cards, MasterShard7StubHelpersWtoZ.wmrhTalkRadio("102189"));
        add(cards, MasterShard7StubHelpersWtoZ.xtcLacedBlood("102198"));
        add(cards, MasterShard7StubHelpersWtoZ.yawpCourt("102199"));
        add(cards, MasterShard7StubHelpersWtoZ.yorubaShrine("102201"));
        add(cards, MasterShard7StubHelpersWtoZ.zillahsValley("102207"));
        add(cards, MasterShard7StubHelpersWtoZ.zoningBoard("102211"));
    }

    /**
     * Registers part 2 of MasterCardsVtoZ (1 card: {@code 102212}).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, MasterShard7StubHelpersWtoZ.zooHuntingGround("102212"));
    }

    @SuppressWarnings("unused")
    private static void addCard(Map<String, Card> cards, CardBuilder builder) {
        add(cards, builder);
    }
}
