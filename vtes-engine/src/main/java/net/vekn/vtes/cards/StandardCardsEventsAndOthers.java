package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Event, Power, and Conviction library cards.
 */
final class StandardCardsEventsAndOthers {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsEventsAndOthers::registerPart1,
            StandardCardsEventsAndOthers::registerPart2);

    private StandardCardsEventsAndOthers() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        StandardCards.runRegistrars(cards, PARTS);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100007")
                .name("Abjure")
                .type("Power")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("red"))));

        add(cards, CardBuilder.create("100011")
                .name("Absimiliard's Army")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100074")
                .name("Anthelios, The Red Star")
                .type("Event")
                .gehenna()
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100148")
                .name("Becoming of Ennoia")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100198")
                .name("Blood Cult Awareness Network")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100215")
                .name("Blood Trade")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100217")
                .name("Blood Weakens")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100248")
                .name("Break the Code")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100322")
                .name("Champion")
                .type("Power")
                .disciplines("def")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("def"))
                        .usable(allOf(isReady(), canPayConviction(2)))));

        add(cards, CardBuilder.create("100409")
                .name("Conquest of Humanity")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100551")
                .name("Discern")
                .type("Power")
                .disciplines("jud")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("jud"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100575")
                .name("Donate")
                .type("Power")
                .disciplines("mar")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(imbuedWith("mar"))
                        .usable(allOf(isReady(), canPayConviction(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("mar"))
                        .usable(allOf(isReady(), canPayConviction(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("mar"))
                        .usable(canPayConviction(1))));

        add(cards, CardBuilder.create("100577")
                .name("Dr. Marisa Fletcher, CDC")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100581")
                .name("Dragonbound")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100612")
                .name("Edge Explosion")
                .type("Event")
                .gehenna()
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100709")
                .name("FBI Special Affairs Division")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100695")
                .name("Fall of the Camarilla")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100696")
                .name("Fall of the Sabbat")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100764")
                .name("Foresee")
                .type("Power")
                .disciplines("viz")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("viz"))
                        .usable(canPayConviction(1))));

        add(cards, CardBuilder.create("100796")
                .name("Fueled by Heart's Blood")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100919")
                .name("Hide")
                .type("Power")
                .disciplines("inn")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(imbuedWith("inn"))
                        .usable(allOf(isReady(), canPayConviction(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("inn"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("100944")
                .name("Hunger Moon")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100953")
                .name("Illuminate")
                .type("Power")
                .disciplines("inn")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(imbuedWith("inn"))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100970")
                .name("Inconnu Tutelage")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100991")
                .name("Inspire")
                .type("Power")
                .disciplines("inn")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(imbuedWith("inn"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101305")
                .name("NRA PAC")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101306")
                .name("NSA Trio")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101265")
                .name("Narrow Minds")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101285")
                .name("Nightmares upon Nightmares")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101420")
                .name("Port Authority")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101492")
                .name("Project")
                .type("Power")
                .disciplines("mar")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(imbuedWith("mar"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101557")
                .name("React with Conviction")
                .type("Conviction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(isImbued())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101566")
                .name("Recalled to the Founder")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101592")
                .name("Rejuvenate")
                .type("Power")
                .disciplines("def")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(imbuedWith("def"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101611")
                .name("Respire")
                .type("Power")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(imbuedWith("red"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(imbuedWith("red"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("101614")
                .name("Restricted Vitae")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101639")
                .name("Rise of the Nephtali")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101697")
                .name("Scourge of the Enochians")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101705")
                .name("Second Sight")
                .type("Conviction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(isImbued())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101752")
                .name("Shame")
                .type("Power")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("red"))
                        .usable(canPayConviction(2))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101886")
                .name("Strike with Conviction")
                .type("Conviction")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(isImbued())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101908")
                .name("Surge")
                .type("Power")
                .disciplines("ven")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("ven"))
                        .usable(canPayConviction(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("ven"))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("100163")
                .name("The Bitter and Sweet Story")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("100781")
                .name("The Fourth Cycle")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101279")
                .name("The New Inquisition")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101640")
                .name("The Rising")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101807")
                .name("The Slow Withering")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102057")
                .name("The Uncoiling")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102079")
                .name("The Unmasking")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101974")
                .name("Thirst")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("101994")
                .name("Torpid Blood")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102085")
                .name("Urban Jungle")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102095")
                .name("Veil of Darkness")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102120")
                .name("Vigilance")
                .type("Power")
                .disciplines("jud")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .assignable(imbuedWith("jud"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(imbuedWith("jud"))
                        .usable(allOf(isReady(), isLocked(), canPayConviction(1)))));

        add(cards, CardBuilder.create("102136")
                .name("Waiting Game")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102178")
                .name("White Nights Massacre")
                .type("Event")
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));

        add(cards, CardBuilder.create("102194")
                .name("Wormwood")
                .type("Event")
                .gehenna()
                .gameAction(GameActionDefinitionBuilder.create()
                        .event()
                        .assignable(isPlayer())));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
