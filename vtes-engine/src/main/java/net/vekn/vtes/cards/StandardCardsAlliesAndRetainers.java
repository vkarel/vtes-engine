package net.vekn.vtes.cards;

import java.util.Map;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Ally and Retainer library cards.
 */
final class StandardCardsAlliesAndRetainers {

    private StandardCardsAlliesAndRetainers() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102217")
                .name("47th Street Royals")
                .type("Ally")
                .clan("Brujah")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100014")
                .name("Abyssal Hunter")
                .type("Ally")
                .clan("Lasombra")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Lasombra")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102286")
                .name("Aggressive Corpse")
                .type("Ally")
                .clan("Hecata")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100033")
                .name("Akhenaten, The Sun Pharaoh")
                .type("Ally")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("100039")
                .name("Alia, God's Messenger")
                .type("Ally")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100042")
                .name("Amam the Devourer")
                .type("Ally")
                .clan("Ministry")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100044")
                .name("Ambrosius, The Ferryman")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100051")
                .name("Ananasi Vampirephile")
                .type("Ally")
                .clan("Guruhi")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Guruhi")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("100080")
                .name("Arcane Appraiser")
                .type("Ally")
                .clan("Toreador")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Toreador")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100083")
                .name("Arcanum Investigator")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100090")
                .name("Arms Dealer")
                .type("Ally")
                .clan("Brujah")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100103")
                .name("Asanbonsam Ghoul")
                .type("Ally")
                .clan("Tzimisce")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100160")
                .name("Bima")
                .type("Ally")
                .clan("Ministry")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100170")
                .name("Black Spiral Buddy")
                .type("Ally")
                .clan("Gangrel antitribu")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102293")
                .name("Bone Shambler")
                .type("Ally")
                .clan("Hecata")
                .disciplines("obl")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obl"), hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("obl"),
                                hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100254")
                .name("Brigitte Gebauer")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100276")
                .name("Caiaphas Smith")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100286")
                .name("Camarilla Vitae Slave")
                .type("Retainer")
                .clan("Lasombra")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Lasombra")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100298")
                .name("Carlton Van Wyk")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100331")
                .name("Charigger, The Axe")
                .type("Retainer")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100335")
                .name("Charnas the Imp")
                .type("Retainer")
                .clan("Tremere")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100338")
                .name("Childling Muse")
                .type("Retainer")
                .clan("Malkavian")
                .poolCost(1)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> "Malkavian".equals(host.value(Attributes.CLAN).value()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 1, null)))
                        .assignable(allOf(isVampire(), hasClan("Malkavian")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102234")
                .name("City Star Taxi")
                .type("Ally")
                .clan("Ravnos")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100427")
                .name("Corpse Balloon")
                .type("Retainer")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100428")
                .name("Corpse Minion")
                .type("Retainer")
                .clan("Tremere")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100429")
                .name("Corrupt Construction")
                .type("Ally")
                .disciplines("vic")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100434")
                .name("Courier")
                .type("Ally")
                .clan("Nosferatu antitribu")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Nosferatu antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100475")
                .name("Cry Wolf")
                .type("Ally")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100476")
                .name("Crypt's Sons")
                .type("Retainer")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100484")
                .name("D'habi Revenant")
                .type("Retainer")
                .clan("Baali")
                .burnOption()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> "Baali".equals(host.value(Attributes.CLAN).value()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 2, null)))
                        .assignable(allOf(isVampire(), hasClan("Baali")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102235")
                .name("Dark Web Procurer")
                .type("Ally")
                .clan("Banu Haqim")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100500")
                .name("Dauntain Black Magician")
                .type("Ally")
                .clan("Malkavian antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100536")
                .name("Deviki Prasanta")
                .type("Ally")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100568")
                .name("Dog Pack")
                .type("Retainer")
                .clan("Gangrel")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102220")
                .name("Double Deuce")
                .type("Ally")
                .clan("Gangrel")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100579")
                .name("Draeven Softfoot")
                .type("Ally")
                .clan("Kiasyd")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Kiasyd")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102317")
                .name("Dread Mastiff")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasPath("Caine")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("ani"),
                                hasPath("Caine")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100593")
                .name("Duma Rafiki")
                .type("Retainer")
                .clan("Akunanse")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Akunanse")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102237")
                .name("ECTU Operative")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100607")
                .name("Eccentric Billionaire")
                .type("Ally")
                .clan("Toreador antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100626")
                .name("Elephant Guardian")
                .type("Retainer")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100634")
                .name("Emerald Legionnaire")
                .type("Ally")
                .clan("Harbinger of Skulls")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100661")
                .name("Escaped Mental Patient")
                .type("Ally")
                .clan("Malkavian antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100692")
                .name("Faithful Servant")
                .type("Retainer")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100719")
                .name("Felix \"Fix\" Hessian")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102249")
                .name("Feral Hound")
                .type("Retainer")
                .clan("Ravnos")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("ani"),
                                hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102322")
                .name("Fiorella, Empty One")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100776")
                .name("Fortune Teller")
                .type("Retainer")
                .clan("Ravnos")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102324")
                .name("Freakish Conglomeration")
                .type("Ally")
                .disciplines("obl tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100808")
                .name("Gargoyle Slave")
                .type("Ally")
                .clan("Tremere antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100817")
                .name("Ghoul Escort")
                .type("Retainer")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100818")
                .name("Ghoul Messenger")
                .type("Retainer")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100819")
                .name("Ghoul Retainer")
                .type("Retainer")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100821")
                .name("Ghouled Street Thug")
                .type("Ally")
                .clan("Pander")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Pander")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100823")
                .name("Gianna di Canneto")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100832")
                .name("Giulia Giovanni Abruzzina")
                .type("Ally")
                .clan("Giovanni")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100833")
                .name("Giuseppe, Gravedigger")
                .type("Retainer")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100844")
                .name("Goth Band")
                .type("Ally")
                .clan("Toreador antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102326")
                .name("Gravebound Drone")
                .type("Ally")
                .disciplines("obl")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasDiscipline("obl"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("obl"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100855")
                .name("Gregory Winter")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100858")
                .name("Grey Thorne")
                .type("Ally")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100867")
                .name("Guardian Ghoul")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100875")
                .name("Gypsies")
                .type("Ally")
                .clan("Gangrel")
                .poolCost(3)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100890")
                .name("Harzomatuili")
                .type("Ally")
                .poolCost(5)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAnyTitle(Title.CARDINAL, Title.REGENT)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(5)))));

        add(cards, CardBuilder.create("100891")
                .name("Hatch the Viper")
                .type("Retainer")
                .disciplines("pro ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pro", "ser")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pro", "ser")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102327")
                .name("Heartrender")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100911")
                .name("Hellhound")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("100912")
                .name("Herald of Topheth")
                .type("Ally")
                .clan("Baali")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Baali")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100914")
                .name("Hexaped")
                .type("Ally")
                .clan("Tremere antitribu")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100929")
                .name("High Top")
                .type("Ally")
                .clan("Ahrimane")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("100932")
                .name("Homunculus")
                .type("Retainer")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100956")
                .name("Ilomba")
                .type("Retainer")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("100966")
                .name("Impundulu")
                .type("Ally")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3)))));

        add(cards, CardBuilder.create("100978")
                .name("Infernal Familiar")
                .type("Retainer")
                .disciplines("tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100981")
                .name("Infernal Servitor")
                .type("Ally")
                .disciplines("dai")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"), isInfernal()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("100983")
                .name("Informant")
                .type("Ally")
                .clan("Ishtarri")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ishtarri")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101015")
                .name("J. S. Simmons, Esq.")
                .type("Retainer")
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 1, null)))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101017")
                .name("Jackal")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101018")
                .name("Jackie Therman")
                .type("Retainer")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101047")
                .name("Kherebutu")
                .type("Ally")
                .clan("Ministry")
                .poolCost(5)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(5)))));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101094")
                .name("Leonardo, Mortician")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101129")
                .name("Loyal Street Gang")
                .type("Ally")
                .clan("Brujah")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101148")
                .name("Malajit Chandramouli")
                .type("Retainer")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasNotSect(Sect.CAMARILLA)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101164")
                .name("Marijava Ghoul")
                .type("Retainer")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101165")
                .name("Marijava Thuggee")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101182")
                .name("Masquer")
                .type("Retainer")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101194")
                .name("Mehemet of the Ahl-i-Batin")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101197")
                .name("Member of the Entourage")
                .type("Ally")
                .clan("Daughter of Cacophony")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Daughter of Cacophony")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102239")
                .name("Michael Harris, the Incinerator")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101231")
                .name("Moise Kasavubu")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isImbued())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101249")
                .name("Mr. Winthrop")
                .type("Retainer")
                .unique()
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 1, null)))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101250")
                .name("Muddled Vampire Hunter")
                .type("Ally")
                .clan("Malkavian")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Malkavian")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101254")
                .name("Murder of Crows")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder("101254:strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .onStrikeResolve((game, combat, effect) -> {
                            View source = effect.sourceCardId()
                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                    .orElse(null);
                            if (source == null || !source.isInPlay() || source.isContested()) {
                                return;
                            }
                            effect.subjectId().ifPresent(ownerMinionId -> {
                                if (!combat.isCombatant(ownerMinionId)) {
                                    return;
                                }
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(ownerMinionId))
                                        .sourceKind(DamageSourceKind.RETAINER)
                                        .sourceEntityId(source.id())
                                        .sourceCardId("101254")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .build());
                            });
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101261")
                .name("Mylan Horseed")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101264")
                .name("Nar-Sheptha")
                .type("Retainer")
                .clan("Banu Haqim")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101270")
                .name("Neighborhood Watch Commander")
                .type("Ally")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101272")
                .name("Nephandus")
                .type("Ally")
                .clan("Tremere antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101273")
                .name("Nephren-Ka")
                .type("Ally")
                .clan("Ministry")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101293")
                .name("Nocturn")
                .type("Ally")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101317")
                .name("Ohoyo Hopoksia (Bastet)")
                .type("Ally")
                .clan("Ahrimane")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101320")
                .name("Omael Kuman")
                .type("Retainer")
                .clan("Banu Haqim")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101329")
                .name("Order of Hermes Cabal")
                .type("Ally")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("101333")
                .name("Ossian")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101337")
                .name("Outcast Mage")
                .type("Ally")
                .clan("Tremere")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101340")
                .name("Owl Companion")
                .type("Retainer")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101411")
                .name("Political Ally")
                .type("Ally")
                .clan("Ventrue")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ventrue")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101412")
                .name("Political Antagonist")
                .type("Ally")
                .clan("Ventrue antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ventrue antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101419")
                .name("Ponticulus")
                .type("Ally")
                .clan("Tremere")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101484")
                .name("Priestess of Sekhmet")
                .type("Retainer")
                .clan("Ministry")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101491")
                .name("Procurer")
                .type("Ally")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101519")
                .name("Puppeteer")
                .type("Ally")
                .disciplines("nec")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101527")
                .name("Qetu the Evil Doer")
                .type("Ally")
                .clan("Ministry")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101537")
                .name("Rafastio Ghoul")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101545")
                .name("Raptor")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101550")
                .name("Raven Spy")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(1)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 1, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 1, 0, 2, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101556")
                .name("Razor Bat")
                .type("Retainer")
                .clan("Gargoyle")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101563")
                .name("Reanimated Corpse")
                .type("Ally")
                .disciplines("thn")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101576")
                .name("Redcap Wilder")
                .type("Retainer")
                .disciplines("myt")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101600")
                .name("Remnant of the Endless Storm")
                .type("Ally")
                .poolCost(6)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasTitle(Title.MAGAJI)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(6)))));

        add(cards, CardBuilder.create("101602")
                .name("Renegade Garou")
                .type("Ally")
                .clan("Gangrel")
                .poolCost(5)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(5)))));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101605")
                .name("Repo Man")
                .type("Ally")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101612")
                .name("Resplendent Protector")
                .type("Retainer")
                .clan("Toreador")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Toreador")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101628")
                .name("Revenant")
                .type("Retainer")
                .clan("Tzimisce")
                .bloodCost(1)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 1, 0, 2, null)))
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101644")
                .name("Robert Carter")
                .type("Retainer")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101645")
                .name("Rock Cat")
                .type("Ally")
                .clan("Gargoyle")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("101650")
                .name("Rom Gypsy")
                .type("Ally")
                .clan("Ravnos")
                .poolCost(3)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102304")
                .name("Rotting Behemoth")
                .type("Ally")
                .clan("Hecata")
                .disciplines("obl")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obl"), hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("obl"),
                                hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3)))));

        add(cards, CardBuilder.create("101665")
                .name("Saatet-ta")
                .type("Ally")
                .clan("Ministry")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101675")
                .name("Samuel Haight")
                .type("Ally")
                .poolCost(5)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(5)))));

        add(cards, CardBuilder.create("101687")
                .name("Scapelli, The Family \"Mechanic\"")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102292")
                .name("Screamer")
                .type("Ally")
                .clan("Hecata")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101734")
                .name("Shade")
                .type("Retainer")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101737")
                .name("Shadow Court Satyr")
                .type("Ally")
                .clan("Gangrel antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101750")
                .name("Shaman")
                .type("Retainer")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101751")
                .name("Shambling Hordes")
                .type("Ally")
                .disciplines("nec")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3)))));

        add(cards, CardBuilder.create("102296")
                .name("Spectral Servitor")
                .type("Ally")
                .disciplines("obl")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101853")
                .name("Spiritual Protector")
                .type("Retainer")
                .clan("Giovanni")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(3)))));

        add(cards, CardBuilder.create("101873")
                .name("Stone Dog")
                .type("Retainer")
                .clan("Gargoyle")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101892")
                .name("Succubus")
                .type("Ally")
                .clan("Tremere antitribu")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("101910")
                .name("Survivalist")
                .type("Ally")
                .clan("Brujah antitribu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101914")
                .name("Swarm")
                .type("Retainer")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102360")
                .name("Szlachta Assistant")
                .type("Retainer")
                .clan("Tzimisce")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102361")
                .name("Szlachta Bodyguard")
                .type("Retainer")
                .clan("Tzimisce")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101930")
                .name("Talaq, The Immortal")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101937")
                .name("Tara, The Hollow One")
                .type("Ally")
                .clan("Ravnos")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ravnos")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("101943")
                .name("Tasha Morgan")
                .type("Retainer")
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 0, 1, null)))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("101961")
                .name("Terrorists")
                .type("Ally")
                .clan("Banu Haqim")
                .poolCost(2)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101963")
                .name("Thadius Zho")
                .type("Ally")
                .clan("Tremere")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tremere")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100259")
                .name("The Bruisers")
                .type("Ally")
                .clan("Brujah antitribu")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah antitribu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("100822")
                .name("The Ghouls of Plaza Morer\u00eda")
                .type("Ally")
                .clan("Banu Haqim")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("101063")
                .name("The Knights")
                .type("Ally")
                .clan("Brujah")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("101799")
                .name("The Slashers")
                .type("Ally")
                .clan("Brujah")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Brujah")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102363")
                .name("The Vozhd of Gravesend")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102364")
                .name("The Vozhd of Juiz de Fora")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102267")
                .name("The Vozhd of Sofia")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102365")
                .name("The Vozhd of Szczecin")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102047")
                .name("Tunnel Runner")
                .type("Ally")
                .clan("Akunanse")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Akunanse")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102048")
                .name("Tutu the Doubly Evil One")
                .type("Ally")
                .clan("Ministry")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Ministry")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102344")
                .name("Twisted Bloodhound")
                .type("Retainer")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasPath("Caine")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102053")
                .name("Tye Cooper")
                .type("Ally")
                .clan("Giovanni")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102065")
                .name("Underbridge Stray")
                .type("Ally")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102087")
                .name("Vagabond Mystic")
                .type("Ally")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102245")
                .name("Valerie Diaz, Antigen Commander")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102103")
                .name("Veneficti")
                .type("Ally")
                .clan("Baali")
                .poolCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Baali"), isInfernal()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102107")
                .name("Vengeful Spirit")
                .type("Retainer")
                .clan("Harbinger of Skulls")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102128")
                .name("Vivienne G\u00e9roux")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102141")
                .name("Walks-With-Might")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102144")
                .name("War Ghoul")
                .type("Ally")
                .clan("Tzimisce")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Tzimisce")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102173")
                .name("Wendell Delburton")
                .type("Ally")
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(3)))));

        add(cards, CardBuilder.create("102174")
                .name("Werewolf Pack")
                .type("Ally")
                .clan("Gangrel")
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Gangrel")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(4)))));

        add(cards, CardBuilder.create("102191")
                .name("Wolf Companion")
                .type("Retainer")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102202")
                .name("Young Bloods")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102210")
                .name("Zombie")
                .type("Retainer")
                .clan("Giovanni")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102367")
                .name("Aaron Fletcher, Silent Investor")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102372")
                .name("C\u00e3oera")
                .type("Ally")
                .clan("Nosferatu")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102380")
                .name("Father Anthony")
                .type("Ally")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(1)))));

        add(cards, CardBuilder.create("102382")
                .name("Iara")
                .type("Ally")
                .clan("Malkavian")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Malkavian")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));

        add(cards, CardBuilder.create("102386")
                .name("Mulher de Branco")
                .type("Ally")
                .clan("Hecata")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasClan("Hecata")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

        add(cards, CardBuilder.create("102389")
                .name("Ron Zertnert, S.A.D. Agent")
                .type("Ally")
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayPool(2)))));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
