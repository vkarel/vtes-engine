package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10AFactories;
import net.vekn.vtes.effects.VampireWave10BFactories;
import net.vekn.vtes.effects.VampireWave10EFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10HFactories;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.effects.VampireWave11CFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13BFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8CFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9AFactories;
import net.vekn.vtes.effects.VampireWave9BFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.*;

/**
 * Crypt cards (Vampires & Imbued) sorted C–F (ignoring leading "The ").
 */
public final class CryptCardsCtoF {

    private CryptCardsCtoF() {
    }

    /**
     * Registers part 1 of CryptCardsCtoF (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200230")
                        .name("C.J. (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro FOR"));

        add(cards, CardBuilder.create("201791")
                        .name("Ca\u00e7ador de Raposas (G7)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Belo Horizonte")
                        .path("Caine")
                        .disciplines("ANI OBF THA"));

        // Cagliostro, The Grand Copht (200231): +1 discard action (VampireLifecycleRules); if blocked & combat occurs, +1 corruption counter on blocker after combat
                add(cards, CardBuilder.create("200231")
                        .name("Cagliostro, The Grand Copht (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot OBF PRE SER")
                        .trigger(CryptActionTriggers.cagliostroRecordBlockerTrigger())
                        .trigger(CryptCombatTriggers.cagliostroPostCombatCorruptionTrigger())
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        // Cailean (200232): before range, set range for the round and skip Determine Range
                add(cards, CardBuilder.create("200232")
                        .name("Cailean (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Detroit")
                        .disciplines("dom ANI OBF POT PRE")
                        .providedGameAction(VampireWave11BFactories.caileanSetRange()));

        add(cards, CardBuilder.create("201792")
                        .name("Caique (G7)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("dom")
                        .trigger(CryptCombatEffects.caiqueCombatStartDiscardTrigger()));

        add(cards, CardBuilder.create("200233")
                        .name("Caitlin (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus dom ANI PRO"));

        add(cards, CardBuilder.create("200234")
                        .name("Calebos (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel ANI OBF POT")
                        .strength(2));

        // Calebros, The Martyr (200235): older Camarilla vampire controlled by another Methuselah may steal Prince of New York title (unblockable by Calebros)
                add(cards, CardBuilder.create("200235")
                        .name("Calebros, The Martyr (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("New York")
                        .disciplines("obf pot ANI")
                        .actionModifier(CryptActionModifiers.calebrosCannotBlockStealTitle())
                        .providedGameAction(VampireWave11BFactories.calebrosStealPrinceTitle()));

        add(cards, CardBuilder.create("200236")
                        .name("Caliban (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI AUS VIC"));

        // Callirus (200237): unlock phase burn 1 blood to burn 1 card on him
                add(cards, CardBuilder.create("200237")
                        .name("Callirus (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani CHI FOR")
                        .providedGameAction(VampireWave13AFactories.callirusUnlockBurnAttached()));

        add(cards, CardBuilder.create("200238")
                        .name("Calvin Cleaver (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro"));

        add(cards, CardBuilder.create("200239")
                        .name("Cameron (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot"));

        add(cards, CardBuilder.create("200240")
                        .name("Camille Devereux, The Raven (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani FOR PRO"));

        add(cards, CardBuilder.create("200241")
                        .name("Cao Nguyen (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("SER"));

        // The Capuchin (200242): +2 hand size while ready; if burned -> owner's uncontrolled & +3 transfers next influence phase
        add(cards, CardBuilder.create("200242")
                        .name("The Capuchin (G5)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DOM FOR NEC THA THN")
                        .bleed(2)
                        .intercept(1)
                        .attributeEffect(Attributes.HAND_SIZE, 2)
                        .trigger(CryptCardHelpers.capuchinBurnedReturnTrigger()));

        add(cards, CardBuilder.create("200243")
                        .name("Cardano (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Boston")
                        .disciplines("ani aus cel DOM FOR THA"));

        // Carlak (200244): referendum blood gain trigger + 1 optional press each combat
                add(cards, CardBuilder.create("200244")
                        .name("Carlak (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Prague")
                        .disciplines("dom pot CEL PRE")
                        .trigger(CryptReferendumTriggers.carlakReferendumBloodTrigger())
                        .combatEffect(VampireWave9FFactories.carlakOptionalPress()));

        // Carlotta Giovanni (200245): +1 stealth action costing 1 blood to exchange 1 card in hand for 1 library card in ash heap
                add(cards, CardBuilder.create("200245")
                        .name("Carlotta Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom obf NEC POT")
                        .gameAction(VampireWave11BFactories.carlottaExchangeHandAsh()));

        add(cards, CardBuilder.create("201625")
                        .name("Carmelita Neillson (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS")
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        // Carmen (200246): non-Camarilla controlled vampires +1 stealth on equip actions via VampireSpecialRules
                add(cards, CardBuilder.create("200246")
                        .name("Carmen (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom THA")
                        .blackHand()
                        .actionModifier(CryptBleedStealthModifiers.carmenNonCamarillaEquipStealthAura()));

        add(cards, CardBuilder.create("200247")
                        .name("Carmine Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ani pre DOM NEC POT PRO"));

        // Carna, The Princess Witch (200248): unlock phase burn one of her retainers for +2 blood; +1 intercept
                add(cards, CardBuilder.create("200248")
                        .name("Carna, The Princess Witch (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS DOM THA")
                        .intercept(1)
                        .providedGameAction(VampireWave10EFactories.carnaBurnRetainerUnlock()));

        add(cards, CardBuilder.create("200249")
                        .name("Carolina V\u00e1lez (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Montreal")
                        .disciplines("aus DOM OBT POT PRE")
                        .combatModifier(CryptCombatEffects.immuneToAllyAndRetainerDamage()));

        // Caroline Bishops (200250): cannot block non-Camarilla vampires
                add(cards, CardBuilder.create("200250")
                        .name("Caroline Bishops (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot")
                        .actionModifier(CryptActionModifiers.cannotBlockNonSectVampires(Sect.CAMARILLA)));

        add(cards, CardBuilder.create("200251")
                        .name("Carter (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("201793")
                        .name("Carter Vanderweyden (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pro AUS DOM OBF")
                        .referendumModifier(CryptReferendumModifiers.carterCallerPrimogenVotes()));

        add(cards, CardBuilder.create("201521")
                        .name("Casey Snyder (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Columbus")
                        .disciplines("ani cel for PRO"));

                add(cards, CardBuilder.create("200252")
                        .name("Casino Reeds (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Seattle")
                        .disciplines("cel dem ANI OBF POT")
                        .combatModifier(CryptCombatEffects.rangedStrikeDamageBonus(1))
                        .gameAction(VampireWave10AFactories.casinoTransferBloodAction()));

        add(cards, CardBuilder.create("200254")
                        .name("Cassandra Langely, The Waif (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem"));

        // Cassandra, Magus Prime (200253): +1 hand size while ready; +1 strength
        add(cards, CardBuilder.create("200253")
                        .name("Cassandra, Magus Prime (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel pre AUS DOM THA")
                        .strength(2)
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("201668")
                        .name("Castellan (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom AUS FOR")
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.INTERCEPT, 1, "Castellan (+1 directed)",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(ActionView::isDirected)
                                                .isPresent()))
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.INTERCEPT, -1, "Castellan (-1 undirected)",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> !a.isDirected())
                                                .isPresent())));

        // Castiel (200255): before range without melee weapon, equip melee weapon from hand
                add(cards, CardBuilder.create("200255")
                        .name("Castiel (G3)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VAL")
                        .providedGameAction(VampireWave10HFactories.castielCombatEquipMelee()));

        add(cards, CardBuilder.create("201540")
                        .name("Catalina Vega (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Buenos Aires")
                        .disciplines("for AUS CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200256")
                        .name("Catherine du Bois (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for obf pre DOM"));

        add(cards, CardBuilder.create("200257")
                        .name("Cedric (G4)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot vis FOR")
                        .slave("Tremere"));

        add(cards, CardBuilder.create("201626")
                        .name("Cedrick Calhoun (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot ANI DOM OBF")
                        .trigger(CryptReferendumTriggers.cedrickCalhounFailedOrCancelledTrigger())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "cedrickTorporOnFailedRef", "Goes to torpor if referendum he calls is cancelled or fails")));

        // Céleste Lamontagne (200259): S:CE vs werewolf; +1 intercept vs Camarilla controlling Gehenna
                add(cards, CardBuilder.create("200259")
                        .name("C\u00e9leste Lamontagne (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI PRO")
                        .actionModifier(CryptInterceptModifiers.celesteLamontagneGehennaIntercept())
                        .combatEffect(VampireWave13BFactories.celesteLamontagneCombatEffect().build()));

        // Céleste, The Voice of a Secret (200258): +1 bleed vs controller of ready Toreador; -1 intercept during bleed actions
                add(cards, CardBuilder.create("200258")
                        .name("C\u00e9leste, The Voice of a Secret (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel pre")
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.BLEED, -1))
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Toreador", 1)));

        add(cards, CardBuilder.create("200260")
                        .name("Celine Chevalier (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ser"));

        add(cards, CardBuilder.create("200261")
                        .name("C\u00e9sar Holfield (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("200263")
                        .name("Cesewayo (G4 ADV)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani AUS CEL DOM POT THA")
                        .advanced());

        add(cards, CardBuilder.create("200262")
                        .name("Cesewayo (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani AUS CEL DOM POT THA")
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "200262", "Cesewayo", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200264")
                        .name("Chalcedony (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("FOR POT THA VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .costModifier(VampireWave8CFactories.chalcedonyGargoyleDiscount()));

        add(cards, CardBuilder.create("200265")
                        .name("Chandler Hungerford (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("PRO")
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.INTERCEPT,
                                1,
                                "Chandler Hungerford",
                                host -> host.isInPlay()
                                        && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .filter(actor -> !host.id().equals(actor.id())
                                                        && hasClan("Gangrel").test(host.game(), actor))
                                                .isPresent())));

        add(cards, CardBuilder.create("200266")
                        .name("Charice Fontaigne (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot AUS DOM"));

        add(cards, CardBuilder.create("201513")
                        .name("Charles Delmare (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel DOM OBT POT")
                        .combatEffect(VampireWave9AFactories.optionalPressEachCombat("201513")));

        add(cards, CardBuilder.create("200267")
                        .name("Charlie Tyne (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pro ser"));

                add(cards, CardBuilder.create("200268")
                        .name("Chas Giovanni Tello (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("DOM POT")
                        .attributeEffect(CryptCombatEffects.strengthVsTitledVampire("Chas Giovanni Tello"))
                        .providedGameAction(VampireWave11FFactories.chasCancelAction()));

        // Chaundice (200269): twice/combat prevent 2 non-aggravated strike damage; Flight; Tremere antitribu slave
                add(cards, CardBuilder.create("200269")
                        .name("Chaundice (G4)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("vic FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere antitribu")
                        .combatEffect(VampireWave13BFactories.chaundiceCombatEffect().build()));

        // Chavi Oraczko (200270): +1 hand size while ready via VampireSpecialRules
                add(cards, CardBuilder.create("200270")
                        .name("Chavi Oraczko (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec ANI CHI FOR")
                        .redList()
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                                "200270", "Chavi Oraczko", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201541")
                        .name("Chelsea Blake (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel for pre DOM"));

        add(cards, CardBuilder.create("200271")
                        .name("Chester DuBois (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for obf ANI POT"));

        // Christanius Lionel, The Mad Chronicler (200272): +1 hand size while ready (via VampireLifecycleRules)
                add(cards, CardBuilder.create("200272")
                        .name("Christanius Lionel, The Mad Chronicler (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot ANI OBF")
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        // Christine Boscacci (200273): -1 intercept during bleed actions
                add(cards, CardBuilder.create("200273")
                        .name("Christine Boscacci (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom vic")
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.BLEED, -1)));

        // Christopher Houghton (200274): once/combat burn 1 blood before range for first strike; unlock mark minion for +2 intercept
                add(cards, CardBuilder.create("200274")
                        .name("Christopher Houghton (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot AUS CEL DOM PRE PRO")
                        .actionModifier(CryptInterceptModifiers.christopherMarkedMinionIntercept())
                        .gameAction(VampireWave10AFactories.christopherFirstStrikeAbility())
                        .providedGameAction(VampireWave10AFactories.christopherUnlockMarkMinion())
                        .trigger(christopherClearMarkedMinionTrigger()));

        add(cards, CardBuilder.create("201542")
                        .name("Chrysanthemum (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("201638")
                        .name("Chun Hei (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("CEL POT PRE")
                        .strength(2));

        // Cicatriz (200275): +1 discard phase action while ready (via VampireLifecycleRules)
                add(cards, CardBuilder.create("200275")
                        .name("Cicatriz (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani obf pot")
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        add(cards, CardBuilder.create("201669")
                        .name("Clara Hjortsh\u00f8j (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus dom PRO"));

        add(cards, CardBuilder.create("200276")
                        .name("Clarissa Steinburgen (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf"));
    }

    /**
     * Registers part 2 of CryptCardsCtoF (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200277")
                        .name("Claudia (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obt")
                        .blackHand());

        add(cards, CardBuilder.create("200279")
                        .name("Claudio Severino (G5 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .advanced()
                        .providedGameAction(VampireWave9AFactories.claudioAdvDiscardThaForPool())
                        .providedGameAction(VampireWave9AFactories.claudioAdvMergedStealth()));

        add(cards, CardBuilder.create("200278")
                        .name("Claudio Severino (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .costModifier(VampireWave9AFactories.claudioOpposingCombatSurcharge())
                        .providedGameAction(VampireWave9AFactories.claudioUnlockBurnPool()));

        add(cards, CardBuilder.create("200280")
                        .name("Claus Wegener (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for tha DOM"));

        add(cards, CardBuilder.create("200281")
                        .name("Claven (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dem obf"));

        add(cards, CardBuilder.create("200282")
                        .name("Clea Auguste d'Holford (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser OBF POT"));

        add(cards, CardBuilder.create("200283")
                        .name("Clifton Derrik (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel"));

        // Cock Robin (200284): once/turn unlocks after successful [ani] action; +1 strength
                add(cards, CardBuilder.create("200284")
                        .name("Cock Robin (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("aus for ANI OBF POT")
                        .strength(2)
                        .trigger(CryptActionTriggers.cockRobinAnimalismUnlockTrigger()));

        add(cards, CardBuilder.create("201743")
                        .name("Coco Thorn (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obf")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200285")
                        .name("Cohn Rose (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre THA"));

        add(cards, CardBuilder.create("201543")
                        .name("Colette (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom AUS OBF"));

        add(cards, CardBuilder.create("200286")
                        .name("Colin Flynn (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel"));

        add(cards, CardBuilder.create("200287")
                        .name("The Colonel (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dem obf AUS")
                        .blackHand());

        add(cards, CardBuilder.create("201514")
                        .name("Conchita Morales (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("201744")
                        .name("Concordia (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("for pot DOM PRE")
                        .path("Power and the Inner Voice"));

        // Conrad Adoula (200288): while acting, reaction cards cost younger vampires +1 blood
                add(cards, CardBuilder.create("200288")
                        .name("Conrad Adoula (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel DOM OBT POT")
                        .costModifier(VampireWave13BFactories.conradAdoulaReactionCostModifier()));

        // Constanza Vinti (200289): +2 bleed vs controller of ready Ventrue (via VampireActionRules)
                add(cards, CardBuilder.create("200289")
                        .name("Constanza Vinti (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rome")
                        .disciplines("CEL DOM POT")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Ventrue", 2)));

        add(cards, CardBuilder.create("200290")
                        .name("Corine Marc\u00f3n (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani AUS VIC")
                        .strength(2));

        // Cornelius Ottavio (200291): +1 bleed; +1 additional bleed vs controller of ready non-Camarilla vampire (via VampireActionRules)
                add(cards, CardBuilder.create("200291")
                        .name("Cornelius Ottavio (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre qui AUS OBF")
                        .bleed(2)
                        .actionModifier(CryptBleedStealthModifiers.corneliusNonCamarillaBleed()));

        // Count Germaine (ADV) (200293): Independent; +2 bleed vs titled non-Indep/Anarch; [MERGED] Anarch + 1 press
                add(cards, CardBuilder.create("200293")
                        .name("Count Germaine (G4 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf CEL FOR POT PRE")
                        .advanced()
                        .redList()
                        .attributeEffect(VampireWave13BFactories.countGermaineAdvMergedSect())
                        .combatEffect(VampireWave13BFactories.countGermaineAdvPressCombatEffect().build())
                        .actionModifier(CryptBleedStealthModifiers.countGermaineAdvBleed()));

        // Count Germaine (200292): opposing minions cannot use weapons; D enter combat with other player's Toreador
                add(cards, CardBuilder.create("200292")
                        .name("Count Germaine (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf CEL FOR POT PRE")
                        .combatEffect(VampireWave13BFactories.countGermaineCombatEffect().build())
                        .providedGameAction(VampireWave13BFactories.countGermaineEnterCombatToreador()));

        add(cards, CardBuilder.create("200294")
                        .name("Count Jocalo (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("NEC OBF PRE SER THA")
                        .bleed(2));

        add(cards, CardBuilder.create("200295")
                        .name("Count Ormonde (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pre ser OBF"));

        add(cards, CardBuilder.create("200296")
                        .name("Count Vladimir Rustovitch (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pot pro ANI AUS VIC fli")
                        .attributeEffect(CryptCombatEffects.strengthVsWerewolf("Count Vladimir Rustovitch"))
                        .trigger(CryptCardHelpers.vladimirCombatReplaceTrigger())
                        .providedGameAction(GameActionDefinitionBuilder.create("200296:extra_draw")
                                .name("Count Vladimir Rustovitch: Draw 1 Additional Card (Discard Down)")
                                .use()
                                .allowOutOfTurn()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !provider.isContested()
                                        && provider.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)
                                        && subject instanceof PlayerView player
                                        && player.id().equals(provider.controllerId())
                                        && !player.library().isEmpty())
                                .evaluate((game, av) -> av.provider().ifPresent(vladimir -> {
                                    vladimir.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                                }))));

        add(cards, CardBuilder.create("200297")
                        .name("Count Zaroff (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf")
                        .providedGameAction(VampireWave9EFactories.countZaroffCancelBloodHunt()));

        add(cards, CardBuilder.create("200298")
                        .name("Courtland Leighton (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pre"));

        add(cards, CardBuilder.create("200299")
                        .name("Creamy Jade (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel vic PRE"));

        add(cards, CardBuilder.create("200300")
                        .name("Cristobal Ghiberti (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec"));

        add(cards, CardBuilder.create("200301")
                        .name("Cristofero Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot"));

        // Cristos Mantigo (200302): +1 stealth search library for equipment to hand, discard down to hand size, shuffle
                add(cards, CardBuilder.create("200302")
                        .name("Cristos Mantigo (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dom obf pre")
                        .gameAction(VampireWave10AFactories.cristosSearchEquipmentAction()));

        add(cards, CardBuilder.create("201745")
                        .name("Crossbreaker (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ANI OBF POT THA")
                        .path("Caine")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201745:agg_hands")
                                .name("Crossbreaker: Burn 1 Blood for Aggravated Hand Strikes")
                                .combat(CombatEffectDefinition.builder("201745:agg_hands")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.RESOLVE_STRIKES,
                                                CombatStep.DAMAGE_RESOLUTION)
                                        .aggravatedHandDamage(true)
                                        .onAttach((game, combat, effect) ->
                                                effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                                .variableBloodCost((game, av) -> 1)
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        (game, subject) -> subject != null
                                                && !subject.isContested()
                                                && !subject.isUsedInCombatRound("201745:agg_hands")))
                                .evaluate((game, av) -> av.subject()
                                        .ifPresent(s -> s.markUsedInCombatRound("201745:agg_hands")))));

        add(cards, CardBuilder.create("200303")
                        .name("Crow (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("for pro tha ANI"));

        // Crusher (200304): once/combat dodge strike costing 1 blood; +1 strength
        add(cards, CardBuilder.create("200304")
                        .name("Crusher (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for CEL POT PRE")
                        .strength(2)
                        .gameAction(VampireWave13DFactories.crusherDodgeStrike()));

        add(cards, CardBuilder.create("201582")
                        .name("Crystal Lynn (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("OBF PRE PRO"));

        add(cards, CardBuilder.create("201746")
                        .name("Cyan Sin (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel")
                        .path("Cathari"));

        // Cybele (200305): unlocked at start of master phase -> +1 master action; D bleed +2 costing 1 blood
                add(cards, CardBuilder.create("200305")
                        .name("Cybele (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI DAI OBF PRE SER THA")
                        .infernal()
                        .trigger(VampireWave13BFactories.cybeleExtraMasterActionTrigger())
                        .providedGameAction(VampireWave13BFactories.cybeleBleedAction())
                        .actionModifier(CryptBleedStealthModifiers.cybeleBleedBonus()));

                add(cards, CardBuilder.create("200306")
                        .name("Cynthia Ingold (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pre SPI")
                        .sterile()
                        .attributeEffect(CryptCombatEffects.strengthVsCamarillaVampire("Cynthia Ingold")));

        // Cyscek (200307): ready after Gehenna event -> gain Edge + caster burns 1 pool
                add(cards, CardBuilder.create("200307")
                        .name("Cyscek (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI AUS OBF VIC")
                        .stealth(1)
                        .trigger(CryptCardPlayedTriggers.cyscekGehennaEdgeTrigger()));

        add(cards, CardBuilder.create("201729")
                        .name("Dafina Hanganu (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Constanza")
                        .disciplines("for DOM OBL POT")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "201729", "Dafina Hanganu: Enter Combat with Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        // Daliah (200308): after entering combat, gain 1 blood
                add(cards, CardBuilder.create("200308")
                        .name("Daliah (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus pot VIC")
                        .combatEffect(VampireWave13BFactories.daliahCombatEffect().build()));

        add(cards, CardBuilder.create("200309")
                        .name("Daliyah (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf PRO"));

        // Damaskenos, Herald of Leandro (200310): Prince of Cairo / Malkavian Justicar Ministry blood burn
                add(cards, CardBuilder.create("200310")
                        .name("Damaskenos, Herald of Leandro (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot DOM")
                        .trigger(CryptStateCheckTriggers.damaskenosTitleBurnMinistryTrigger()));

        add(cards, CardBuilder.create("200311")
                        .name("Dame Hollerton (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("myt DOM OBT"));

        add(cards, CardBuilder.create("201747")
                        .name("Damian (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Pittsburgh")
                        .disciplines("for pre DOM OBL POT")
                        .path("Power and the Inner Voice")
                        .attributeEffect(VampireWave8EFactories.damianCardinalBleedEffect()));

        add(cards, CardBuilder.create("200312")
                        .name("Dan Murdock (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf")
                        .gameAction(VampireWave8AFactories.danMurdockSearchGiantsBlood()));

        add(cards, CardBuilder.create("200314")
                        .name("Dancin' Dana (G1 ADV)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.ANARCH)
                        .disciplines("dom obf AUS CEL")
                        .advanced()
                        .mergedCombatHandSizeBonus(1)
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "dancinDanaCombatHandSize", "[MERGED] +1 hand size in combat")));

        add(cards, CardBuilder.create("200313")
                        .name("Dancin' Dana (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .strength(2));

        add(cards, CardBuilder.create("200315")
                        .name("Dani (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani"));

        // Danielle Diron (ADV) (200317): polling burn 1 blood for +1 vote once/referendum; MERGED Baron of Berlin
                add(cards, CardBuilder.create("200317")
                        .name("Danielle Diron (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel chi for ANI PRO")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Danielle Diron (MERGED: Baron of Berlin)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Berlin", "Danielle Diron (MERGED: Baron of Berlin)"))
                        .providedGameAction(VampireWave10AFactories.danielleAdvPollingVote()));

        // Danielle Diron (200316): 1 vote (titled); unlock phase at 0 blood -> +2 blood via VampireSpecialRules
                add(cards, CardBuilder.create("200316")
                        .name("Danielle Diron (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("chi for ANI PRO")
                        .trigger(danielleDironUnlockBloodTrigger()));

                add(cards, CardBuilder.create("200318")
                        .name("Danny Larkshill (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf obt pot PRE SER")
                        .attributeEffect(CryptCombatEffects.strengthVsYoungerVampire("Danny Larkshill")));

        add(cards, CardBuilder.create("200319")
                        .name("Danylo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for pro san")
                        .sterile()
                        .providedGameAction(VampireWave9BFactories.danyloSearchLocationAction()));

        add(cards, CardBuilder.create("201639")
                        .name("Daria (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani AUS OBF")
                        .trigger(CryptActionTriggers.dariaDirectedBloodCostTrigger())
                        .providedGameAction(VampireWave8EFactories.dariaLockForNosferatuStealth()));

        add(cards, CardBuilder.create("201583")
                        .name("Dario Ziggler (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani pro tha FOR"));

        add(cards, CardBuilder.create("201640")
                        .name("Darius Shirazi (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf AUS DOM")
                        .providedGameAction(VampireWave9BFactories.dariusStealEquipmentAction()));

        // Darius Styx (200320): D action look at 1 random card from another Methuselah's hand; if equipment or retainer, put on Darius
                add(cards, CardBuilder.create("200320")
                        .name("Darius Styx (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani tha CHI FOR PRO")
                        .gameAction(VampireWave11CFactories.dariusLookHandStealAction()));

        // Dark Selina (200321): +1 stealth during political actions via VampireSpecialRules
                add(cards, CardBuilder.create("200321")
                        .name("Dark Selina (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("dom for CEL POT PRE")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200322")
                        .name("Darlene Killian (G5)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani spi")
                        .sterile()
                        .costModifier(VampireWave9AFactories.darleneAllyRetainerSurcharge()));

        add(cards, CardBuilder.create("200323")
                        .name("Darrell Boyce, Consul (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("CEL OBF PRO"));

        add(cards, CardBuilder.create("200324")
                        .name("Darva Felispa (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot"));
    }

    /**
     * Registers part 3 of CryptCardsCtoF (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        // Darvag, The Butcher of Rus (200325): D burn a location
                add(cards, CardBuilder.create("200325")
                        .name("Darvag, The Butcher of Rus (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot pro ANI VIC")
                        .blackHand()
                        .providedGameAction(VampireWave13BFactories.darvagBurnLocationAction()));

        add(cards, CardBuilder.create("200326")
                        .name("David Morgan, The Scourge (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot")
                        .attributeEffect(CryptCardHelpers.intDeltaEffect(
                                Attributes.INTERCEPT,
                                1,
                                "David Morgan, The Scourge",
                                host -> host.isInPlay()
                                        && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .filter(actor -> isVampire().test(host.game(), actor)
                                                        && actor.integerValue(Attributes.CAPACITY, 0).value() <= 2)
                                                .isPresent())));

        add(cards, CardBuilder.create("200327")
                        .name("De Sade (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Paris")
                        .disciplines("AUS DOM FOR PRE")
                        .referendumModifier(CryptReferendumModifiers.callerVampiresMustBurnBloodToVoteAgainst()));

                add(cards, CardBuilder.create("200328")
                        .name("Dedefra (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec obf SER")
                        .attributeEffect(CryptCombatEffects.strengthVsCamarillaVampire("Dedefra")));

        add(cards, CardBuilder.create("200329")
                        .name("Dela Eden (G3)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .disciplines("cel dom AUS FOR VAL")
                        .strength(2));

        add(cards, CardBuilder.create("200330")
                        .name("Delilah Easton (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        // Delilah Monroe (200331): -1 intercept against older vampires
                add(cards, CardBuilder.create("200331")
                        .name("Delilah Monroe (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre MEL")
                        .actionModifier(CryptInterceptModifiers.interceptVsOlderVampire(-1)));

        // Delizbieta of the Dark Eyes (200332): +1 intercept on actions directed at controlled Ravnos
                add(cards, CardBuilder.create("200332")
                        .name("Delizbieta of the Dark Eyes (G3)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CHI FOR PRE")
                        .actionModifier(CryptInterceptModifiers.interceptDirectedAtControlledClan("Ravnos", 1)));

        add(cards, CardBuilder.create("200333")
                        .name("Demdemeh (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus pre ANI CEL FOR VIC"));

        add(cards, CardBuilder.create("200334")
                        .name("Demetrius Slater (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pre"));

        add(cards, CardBuilder.create("200335")
                        .name("Democritus (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("aus cel for DOM PRE")
                        .bleed(2)
                        .contestTax(1));

        add(cards, CardBuilder.create("200336")
                        .name("Denette Stensen (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("200337")
                        .name("DeSalle (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("CEL POT PRE")
                        .stealth(1));

        add(cards, CardBuilder.create("200338")
                        .name("Desiree Narayan, Anarch Historian (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel for nec CHI"));

        add(cards, CardBuilder.create("200339")
                        .name("Devin Bisley (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic ANI AUS"));

        add(cards, CardBuilder.create("201748")
                        .name("Devorah (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot PRE")
                        .path("Cathari")
                        .attributeEffect(intDeltaEffect(Attributes.STEALTH, 1, "Devorah",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p && p.pool() <= 5)));

        add(cards, CardBuilder.create("200340")
                        .name("Devyn (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani chi pre"));

        add(cards, CardBuilder.create("200341")
                        .name("Dhita Choudhair (G6)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus ANI CHI"));

        // Diana Iadanza (201694): during her referendum, burn 1 blood to cancel a reaction card as played; +1 bleed
        add(cards, CardBuilder.create("201694")
                        .name("Diana Iadanza (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("AUS CEL FOR PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave13DFactories.dianaCancelReferendumReaction()));

        add(cards, CardBuilder.create("200342")
                        .name("Diana Vick (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre"));

        add(cards, CardBuilder.create("200343")
                        .name("Didi Meyers (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel obf DOM"));

        add(cards, CardBuilder.create("200344")
                        .name("Diego Giovanni (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani CHI DOM NEC POT")
                        .providedGameAction(VampireWave9AFactories.diegoBurnLocationAction()));

        add(cards, CardBuilder.create("200345")
                        .name("Dieter Kleist (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus"));

        add(cards, CardBuilder.create("200346")
                        .name("Dimple (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf"));

        // Dirk (200347): titled vampires get +1 intercept attempting to block Dirk
                add(cards, CardBuilder.create("200347")
                        .name("Dirk (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre")
                        .actionModifier(CryptInterceptModifiers.titledBlockersInterceptDelta(1)));

        // Djeneba (201782): in combat, strike cards cost the opposing minion +1 blood or life; +1 stealth
        add(cards, CardBuilder.create("201782")
                        .name("Djeneba (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI AUS DOM FOR")
                        .stealth(1)
                        .costModifier(VampireWave13DFactories.djenebaStrikeCardCostModifier()));

        add(cards, CardBuilder.create("200348")
                        .name("Djuhah, The Bronze Bow (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pre OBF QUI")
                        .blackHand()
                        .seraph());

        add(cards, CardBuilder.create("200349")
                        .name("Dmitra Ilyanova (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("obf CEL FOR POT PRE")
                        .providedGameAction(VampireWave9BFactories.dmitraDistributeBloodPolitical()));

        // Dmitri Borodin (200350): once/combat burn 1 blood prevent all strike damage; action burn 1 blood +1 stealth
                add(cards, CardBuilder.create("200350")
                        .name("Dmitri Borodin (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS CEL NEC QUI")
                        .bloodCursed()
                        .combatEffect(VampireWave13BFactories.dmitriBorodinCombatEffect().build())
                        .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                                "200350", "Dmitri Borodin", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201670")
                        .name("Doc Martina (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre ANI OBF")
                        .attributeEffect(Attributes.RESCUE_COST_MODIFIER, -1));

        add(cards, CardBuilder.create("201584")
                        .name("Doctor Morocco (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel obf pre PRO"));

        // Doctor Streck (200351): after successful bleed, target Methuselah discards 1 card at random
                add(cards, CardBuilder.create("200351")
                        .name("Doctor Streck (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot CEL OBF PRE")
                        .trigger(CryptActionTriggers.doctorStreckRandomDiscardTrigger()));

        add(cards, CardBuilder.create("200352")
                        .name("Dodd (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom pre CEL"));

        add(cards, CardBuilder.create("200353")
                        .name("Dolie (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ani"));

        add(cards, CardBuilder.create("200354")
                        .name("Dollface (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("200355")
                        .name("Dolphin Black (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DEM OBF"));

        add(cards, CardBuilder.create("200356")
                        .name("Domenic Giovanni (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec POT"));

        add(cards, CardBuilder.create("201671")
                        .name("Dominica (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(3)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201671:search_archetype")
                                .name("Dominica: Search Library for Master Archetype Card")
                                .action(ActionDefinition.builder("201671:search_archetype")
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                            if (actorPlayer == null) {
                                                return;
                                            }
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                                    .filter(v -> actorPlayer.id().equals(v.ownerId()))
                                                    .ifPresent(card -> {
                                                        card.set(Attributes.INDEX, actorPlayer.hand().size());
                                                        card.moveTo(Region.HAND);
                                                        actorPlayer.reconcile();
                                                        actorPlayer.shuffle(actorPlayer.library());
                                                        game.reconcile();
                                                        String name = card.optionalCard()
                                                                .map(c -> c.get(Card.NAME))
                                                                .orElse("archetype");
                                                        game.view().appendCurrentActionLogDetail(
                                                                "Dominica reveals " + name + " and moves it to hand");
                                                    });
                                        }))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.LIBRARY)
                                        .candidates(av -> {
                                            UUID ctrlId = av.controllerId();
                                            return av.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                            && ctrlId.equals(v.ownerId())
                                                            && v.optionalCard()
                                                                    .filter(c -> "Master".equals(c.get(Card.TYPE))
                                                                            && c.isArchetype())
                                                                    .isPresent())
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        inPhase(Phase.MINION),
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                        && subject.controllerId().equals(v.ownerId())
                                                        && v.optionalCard()
                                                                .filter(c -> "Master".equals(c.get(Card.TYPE))
                                                                        && c.isArchetype())
                                                                .isPresent())))));

        // Dominique (ADV) (200358): unlock phase burn controlled location to gain X pool = printed cost; MERGED Anarch Baron of Paris
                add(cards, CardBuilder.create("200358")
                        .name("Dominique (G2 ADV)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom vic AUS FOR")
                        .advanced()
                        .attributeEffect(VampireWave11CFactories.dominiqueAdvMergedAnarchSect())
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.BARON, "Dominique (ADV) [MERGED: Baron of Paris]"))
                        .attributeEffect(VampireWave11CFactories.dominiqueAdvMergedCityParis())
                        .providedGameAction(VampireWave11CFactories.dominiqueAdvBurnLocationForPool()));

        // Dominique (200357): D action place vandal counter on a location; burn when counters reach printed cost (or 1 if costless)
                add(cards, CardBuilder.create("200357")
                        .name("Dominique (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom vic AUS FOR")
                        .gameAction(VampireWave11CFactories.dominiqueVandalLocationAction()));

                add(cards, CardBuilder.create("200359")
                        .name("Dominique Santo Paulo (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre AUS CEL")
                        .blackHand()
                        .attributeEffect(CryptCombatEffects.strengthVsClan(
                                1, "Dominique Santo Paulo", "Nosferatu", "Nosferatu antitribu")));

        add(cards, CardBuilder.create("200360")
                        .name("Don Caravelli (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL POT PRE")
                        .providedGameAction(VampireWave9BFactories.donCaravelliGivePress()));

        add(cards, CardBuilder.create("200361")
                        .name("Don Cerro (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for pre pro CEL POT"));

        add(cards, CardBuilder.create("200362")
                        .name("Don Cruez, The Idealist (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("ani dom pro CEL POT PRE")
                        .combatEffect(VampireAbilityFactories.oncePerCombatBloodManeuver("200362", 1)));

                add(cards, CardBuilder.create("200363")
                        .name("Don Michael Antonio Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("DOM NEC POT")
                        .attributeEffect(CryptCombatEffects.strengthAfterRoundOne("Don Michael Antonio Giovanni"))
                        .combatEffect(VampireWave13BFactories.donMichaelCombatEffect().build()));

        // Dónal O'Connor (200364): any vampire blocking Dónal burns 1 blood before combat begins
                add(cards, CardBuilder.create("200364")
                        .name("D\u00f3nal O'Connor (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Dublin")
                        .disciplines("CEL DOM POT")
                        .trigger(CryptActionTriggers.donalBlockerBurnsBloodTrigger()));

        add(cards, CardBuilder.create("201695")
                        .name("D\u00f3nal O'Connor (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Dublin")
                        .disciplines("CEL DOM POT")
                        .gameAction(VampireWave8EFactories.donalMinionPhaseUnlock()));

        // Donald Cargill (200365): burns 1 blood after predator's referendum passes
                add(cards, CardBuilder.create("200365")
                        .name("Donald Cargill (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .trigger(CryptReferendumTriggers.donaldCargillPreResolveTrigger())
                        .trigger(CryptReferendumTriggers.donaldCargillPostResolveTrigger()));

        add(cards, CardBuilder.create("200366")
                        .name("Donatello Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus pot pre DOM"));

        add(cards, CardBuilder.create("200367")
                        .name("Donatien (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("cel pot AUS PRE")
                        .bleed(2)
                        .trigger(CryptActionTriggers.donatienFailedBleederTrigger())
                        .gameAction(VampireWave11FFactories.donatienBleedFailedBleederAction()));

        add(cards, CardBuilder.create("201544")
                        .name("Donny Kowalczyk (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Pittsburgh")
                        .disciplines("cel dom obf AUS"));

        add(cards, CardBuilder.create("200368")
                        .name("Dorian Strack (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel AUS"));

        add(cards, CardBuilder.create("201794")
                        .name("Dorinha, a Confusa (G7)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obl")
                        .costModifier(ctx -> {
                            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                                    || ctx.payingMinion().isContested()) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            if (!"201794".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            return "Action".equals(ctx.card().get(Card.TYPE))
                                    ? CostModifier.CostDelta.blood(1)
                                    : CostModifier.CostDelta.ZERO;
                        }));

        add(cards, CardBuilder.create("200369")
                        .name("Doris McMillon (G2)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("val"));

        add(cards, CardBuilder.create("200370")
                        .name("Dorka (G6)")
                        .type("Vampire")
                        .subtype("Budapest")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for san vic")
                        .sterile());

        add(cards, CardBuilder.create("200371")
                        .name("Dovey Ebfwe (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for PRE SPI")
                        .blackHand()
                        .sterile());

        add(cards, CardBuilder.create("201545")
                        .name("The Dowager (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot ANI OBF")
                        .actionModifier(CryptInterceptModifiers.interceptOnDirected(1, false)));

        // Doyle Fincher (200372): discard phase add 1 blood to damaged prey vampire and Doyle
                add(cards, CardBuilder.create("200372")
                        .name("Doyle Fincher (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for obf ANI PRO")
                        .bleed(2)
                        .providedGameAction(VampireWave13BFactories.doyleFincherDiscardAction()));

        add(cards, CardBuilder.create("200373")
                        .name("Dr. Allan Woodstock (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus for PRO"));

        add(cards, CardBuilder.create("200374")
                        .name("Dr. Douglas Netchurch (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem dom AUS OBF"));
    }

    /**
     * Registers part 4 of CryptCardsCtoF (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200375")
                        .name("Dr. Jest (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus dom for pre OBF")
                        .providedGameAction(VampireWave8AFactories.drJestUnlockDiscard())
                        .trigger(drJestUnlockEligibilityTrigger()));

        add(cards, CardBuilder.create("200376")
                        .name("Dr. John Casey (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha"));

        // Dr. John Dee (200377): Ventrue cannot S:CE; polling discard [tha] card for +2 votes
                add(cards, CardBuilder.create("200377")
                        .name("Dr. John Dee (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("London")
                        .disciplines("chi ANI AUS DOM THA")
                        .combatEffect(VampireWave13BFactories.drJohnDeeCombatEffect().build())
                        .providedGameAction(VampireWave13BFactories.drJohnDeeDiscardThaForVotes()));

        // Dr. Julius Sutphen (ADV) (200379): Sabbat; directed action burn 1 blood for +1 stealth; MERGED Archbishop + +1 strength vs Camarilla
                add(cards, CardBuilder.create("200379")
                        .name("Dr. Julius Sutphen (G3 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt POT")
                        .advanced()
                        .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                                Title.ARCHBISHOP, "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                        .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                                "Atlanta", "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                        .attributeEffect(VampireWave10BFactories.juliusAdvMergedCamarillaStrength())
                        .providedGameAction(VampireWave10BFactories.juliusAdvBurnBloodForStealth()));

        // Dr. Julius Sutphen (200378): younger vampires must burn 1 blood to attempt to block
                add(cards, CardBuilder.create("200378")
                        .name("Dr. Julius Sutphen (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom obt POT")
                        .actionModifier(CryptActionModifiers.youngerBlockersAttemptBloodCost(1)));

        add(cards, CardBuilder.create("200380")
                        .name("Dr. Lawrence Mayhew (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for AUS CHI"));

        // Dr. Morrow (200381): graft counter -1 stealth via VampireSpecialRules
                add(cards, CardBuilder.create("200381")
                        .name("Dr. Morrow, The Skindoctor (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VIC")
                        .blackHand()
                        .providedGameAction(VampireWave9BFactories.drMorrowGraftAction()));

        add(cards, CardBuilder.create("200382")
                        .name("Dr. Oliver Genet (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot DOM NEC")
                        .costModifier(VampireWave8CFactories.oliverGenetDiscount()));

        // Dr. Solomon Grey (200383): burn 1 pool on entering play
                add(cards, CardBuilder.create("200383")
                        .name("Dr. Solomon Grey (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre")
                        .trigger(CryptStateCheckTriggers.solomonGreyEnterPlayPoolTrigger()));

        add(cards, CardBuilder.create("201546")
                        .name("Dr. Stephen Norton (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus OBF"));

        add(cards, CardBuilder.create("200384")
                        .name("Dr. Sutton Gassaway (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus FOR PRO"));

        add(cards, CardBuilder.create("200385")
                        .name("The Dracon (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI AUS POT THA VIC")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .bleed(2)
                        .strength(3)
                        .combatModifier(CryptCombatEffects.rangedStrikeDamageBonus(1))
                        .combatModifier(CryptCombatEffects.rangedStrikeStealBloodBonus(1))
                        .costModifier(VampireWave13FFactories.theDraconVicDiscount()));

        // Dragos (200386): does not burn blood to pay the cost of combat cards he plays
                add(cards, CardBuilder.create("200386")
                        .name("Dragos (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic ANI AUS")
                        .costModifier(VampireWave11CFactories.dragosCombatCostModifier()));

        add(cards, CardBuilder.create("200387")
                        .name("Dre, Leader of the Cold Dawn (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot"));

        add(cards, CardBuilder.create("200388")
                        .name("Droescher One-Eye (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani vic"));

        add(cards, CardBuilder.create("200389")
                        .name("Drozodny (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre AUS DEM OBF")
                        .providedGameAction(VampireWave9BFactories.drozodnyRetrievePoliticalAction()));

        // Drusilla Euphemia (200390): D 2-blood action take control of ready Ventrue until end of turn
                add(cards, CardBuilder.create("200390")
                        .name("Drusilla Euphemia (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem vic AUS OBF")
                        .providedGameAction(VampireWave13BFactories.drusillaStealVentrueAction()));

        add(cards, CardBuilder.create("200391")
                        .name("Duality (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani AUS VIC")
                        .trigger(CryptCardHelpers.dualityVicissitudeReplaceTrigger())
                        .providedGameAction(GameActionDefinitionBuilder.create("200391:extra_draw")
                                .name("Duality: Draw 1 Additional Card (Discard Down)")
                                .use()
                                .allowOutOfTurn()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !provider.isContested()
                                        && provider.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)
                                        && subject instanceof PlayerView player
                                        && player.id().equals(provider.controllerId())
                                        && !player.library().isEmpty())
                                .evaluate((game, av) -> av.provider().ifPresent(duality -> {
                                    duality.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                                }))));

        add(cards, CardBuilder.create("200392")
                        .name("Duck (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot"));

        add(cards, CardBuilder.create("200393")
                        .name("Durga Syn (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus dom for CHI OBF THA"));

        add(cards, CardBuilder.create("201795")
                        .name("Durok (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom ANI CEL PRO")
                        .actionModifier(CryptInterceptModifiers.interceptDirectedAtControlledCardOrMinion(1)));

        // Dylan (ADV) (200395): +1 stealth when bleeding (via VampireActionRules); +1 strength; Red List; Infernal
                add(cards, CardBuilder.create("200395")
                        .name("Dylan (G2 ADV)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dai dom pro FOR")
                        .advanced()
                        .infernal()
                        .redList()
                        .strength(2)
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.BLEED, 1)));

        add(cards, CardBuilder.create("200394")
                        .name("Dylan (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dom for pro")
                        .bleed(2));

        add(cards, CardBuilder.create("200397")
                        .name("Earl \"Shaka74\" Deams (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(6)
                        .group(4)
                        .disciplines("jud mar viz"));

        add(cards, CardBuilder.create("200396")
                        .name("Earl (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pot"));

        add(cards, CardBuilder.create("200398")
                        .name("Ebanezer Roush (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro ANI OBF POT")
                        .gameAction(VampireWave8AFactories.ebanezerRush()));

                add(cards, CardBuilder.create("200399")
                        .name("Echo (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL OBF POT")
                        .attributeEffect(CryptCombatEffects.strengthVsRedList("Echo")));

        add(cards, CardBuilder.create("200400")
                        .name("Eddie Gaines (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem pot")
                        .attributeEffect(Attributes.SKIP_UNLOCK_AFTER_HUNT, 1));

        // Edith Blount (200401): if Enid Blount is ready & controlled, 1 optional maneuver + 1 optional press each combat
                add(cards, CardBuilder.create("200401")
                        .name("Edith Blount (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot vic")
                        .combatEffect(VampireWave10BFactories.edithBlountCombatGrants()));

        add(cards, CardBuilder.create("201796")
                        .name("Eduardo, o Or\u00e1culo Mascarado (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS DOM FOR OBF")
                        .providedGameAction(GameActionDefinitionBuilder.create("201796:polling_votes")
                                .name("Eduardo: Discard Random Card for +2 Votes")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    ReferendumView ref = game.view().currentReferendum()
                                            .filter(r -> r.state() == ReferendumState.POLLING)
                                            .orElse(null);
                                    if (ref == null || ref.hasUsedPollingAbility(provider.id(), "201796:polling_votes")) {
                                        return false;
                                    }
                                    return !game.view().player(subject.id()).hand().isEmpty();
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(eduardo -> {
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                                    if (playerId == null || ref == null) {
                                        return;
                                    }
                                    List<CardView> hand = game.view().player(playerId).hand();
                                    if (hand.isEmpty()) {
                                        return;
                                    }
                                    CardView chosen = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                    chosen.moveTo(Region.ASH_HEAP);
                                    ref.addPlayerBonusVotes(playerId, 2);
                                    ref.markPollingAbilityUsed(eduardo.id(), "201796:polling_votes");
                                }))));

        // Edward Neally (200402): master action for +1 EOT hand size; +1 stealth D action (1 blood) to look at prey's hand
                add(cards, CardBuilder.create("200402")
                        .name("Edward Neally (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre DOM FOR")
                        .providedGameAction(VampireWave10BFactories.edwardNeallyMasterHandSize())
                        .gameAction(VampireWave10BFactories.edwardNeallyLookPreyHand()));

        // Edward Vignes (200403): burn [dom] card from hand to cause directed action at Edward to fail
                add(cards, CardBuilder.create("200403")
                        .name("Edward Vignes (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for DOM PRE")
                        .providedGameAction(VampireWave10BFactories.edwardVignesBurnDomToFailAction()));

        add(cards, CardBuilder.create("200404")
                        .name("Effie Lowery (G4)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI SPI")
                        .sterile());

        add(cards, CardBuilder.create("201730")
                        .name("Egidia Arr\u00fa (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro DOM OBL POT")
                        .strength(2));

        // Egothha (200405): unlock phase prey burns top library card; if Master, Egothha gains 1 blood (via VampireLifecycleRules)
                add(cards, CardBuilder.create("200405")
                        .name("Egothha (G2)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS FOR NEC")
                        .trigger(egothhaPreyLibraryBurnTrigger()));

        add(cards, CardBuilder.create("200406")
                        .name("Ehrich Weiss (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("201749")
                        .name("El Monse\u00f1or (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom OBL")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("201585")
                        .name("Elen Kamjian (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("CEL POT")
                        .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, 1, "Elen Kamjian",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.game() != null
                                        && host.game().view().currentAction()
                                                .filter(a -> host.id().equals(a.actingMinionId())
                                                        && "201585:mandatory_bleed".equals(a.definition().id()))
                                                .isPresent()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201585:mandatory_bleed")
                                .name("Elen Kamjian: Mandatory Bleed (+1 Bleed)")
                                .action(ActionDefinition.builder("201585:mandatory_bleed")
                                        .bleed()
                                        .directed(true)
                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inPhase(Phase.MINION),
                                        (game, subject) -> StandardGameActions.isElenMandatoryBleedCondition(game, subject)
                                                && !subject.isUsedThisTurn("bleed_action")))
                                .mandatory((game, subject) -> StandardGameActions.isElenMandatoryBleedCondition(game, subject)
                                        && !subject.isUsedThisTurn("bleed_action"))
                                .evaluate((game, av) -> av.subject()
                                        .ifPresent(s -> s.markUsedThisTurn("201585:mandatory_bleed")))));

        add(cards, CardBuilder.create("200407")
                        .name("Elena Gutierrez (G3)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre"));

        add(cards, CardBuilder.create("200408")
                        .name("Elena Mendoza Vasquez (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt AUS THA"));

        add(cards, CardBuilder.create("201797")
                        .name("Elie Sansaricq (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("dom tha OBF PRE PRO")
                        .trigger(CryptCombatTriggers.elieCombatDamageTrigger()));

                add(cards, CardBuilder.create("200409")
                        .name("Elihu (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dai for POT PRE")
                        .infernal()
                        .combatModifier(CryptCombatEffects.meleeWeaponDamageBonus(2))
                        .combatModifier(CryptCombatEffects.meleeWeaponUndodgeable()));

        add(cards, CardBuilder.create("200410")
                        .name("Elimelech the Twice-Damned (G5)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(11)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro AUS DEM DOM FOR OBF")
                        .blackHand()
                        .seraph()
                        .bleed(2)
                        .strength(2)
                        .combatModifier(CryptCombatEffects.firstStrikeAlways()));

        add(cards, CardBuilder.create("200411")
                        .name("Eliott Sinclair, Virtuoso Thespian (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel PRE")
                        .strength(2));

        // Elisabetta Romano (200412): +1 bleed vs Methuselah controlling a ready Ministry (via VampireActionRules)
                add(cards, CardBuilder.create("200412")
                        .name("Elisabetta Romano (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pro qui tha")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Ministry", 1)));

        add(cards, CardBuilder.create("201586")
                        .name("Elisha Tucker (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Pittsburgh")
                        .disciplines("cel obf pro PRE"));

        add(cards, CardBuilder.create("200413")
                        .name("Elizabeth Conde (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre CEL FOR"));

        // Elizabeth Dimitros (200414): Hesha Ruhadze cannot block Elizabeth
                add(cards, CardBuilder.create("200414")
                        .name("Elizabeth Dimitros (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf SER")
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByCardIds("200594", "201591")));

        add(cards, CardBuilder.create("200415")
                        .name("Elizabeth Westcott (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel vic AUS"));

        add(cards, CardBuilder.create("200416")
                        .name("Ellen Fence, the Tracker (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("aus CEL OBF PRO")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200416", "Ellen Fence: Enter Combat with Locked Predator/Prey Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target)
                                        && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, target))));

        // Ellison Humboldt (200417): Princes cannot block; once/referendum burn 1 blood to force ready Prince's votes/ballots
                add(cards, CardBuilder.create("200417")
                        .name("Ellison Humboldt (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pro ANI OBF POT PRE")
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByUncontestedTitle(Title.PRINCE))
                        .providedGameAction(VampireWave10HFactories.ellisonForcePrinceVotes()));

        add(cards, CardBuilder.create("200418")
                        .name("Ember Wright (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom"));

        add(cards, CardBuilder.create("200419")
                        .name("Emerson Bridges (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Washington")
                        .disciplines("pot DOM FOR PRE"));

        add(cards, CardBuilder.create("200420")
                        .name("Emerson Wilkershire III (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200421")
                        .name("Emily Carson (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pre DOM")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200421:unlock")
                                .name("Emily Carson: Burn Edge to Unlock")
                                .type(GameActionType.USE)
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        inPhase(Phase.DISCARD),
                                        inWindow(GameWindow.DISCARD_PHASE),
                                        (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                                .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                                .filter(ctrlId -> game.view().edgeHolderId().map(ctrlId::equals).orElse(false))
                                                .isPresent()))
                                .evaluate((game, av) -> {
                                    game.view().clearEdge();
                                    av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                })));

        add(cards, CardBuilder.create("200422")
                        .name("Enam (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cordoba")
                        .disciplines("cel obf pre QUI")
                        .bloodCursed());

        // Enid Blount (200423): if Edith Blount is ready & controlled, Edith may burn 1 blood for +1 stealth
                add(cards, CardBuilder.create("200423")
                        .name("Enid Blount (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre vic")
                        .providedGameAction(VampireWave10BFactories.enidBlountEdithStealth()));

        add(cards, CardBuilder.create("200424")
                        .name("Enkidu, The Noah (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI CEL OBF POT PRO")
                        .redList()
                        .strength(3));

        // Enzo Giovanni (ADV) (200426): polling step burn 1 blood for +4 votes against; MERGED failed referendum burns 1 prey pool
                add(cards, CardBuilder.create("200426")
                        .name("Enzo Giovanni, Pentex Board of Directors (G2 ADV)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pre tha DOM NEC POT")
                        .advanced()
                        .trigger(CryptReferendumTriggers.enzoAdvFailedReferendumPreyBurnTrigger())
                        .providedGameAction(VampireWave11CFactories.enzoAdvBurnForAgainstVotes()));

        // Enzo Giovanni, Pentex Board of Directors (200425): +1 intercept vs non-Prince/Justicar/Inner Circle political actions
                add(cards, CardBuilder.create("200425")
                        .name("Enzo Giovanni, Pentex Board of Directors (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot tha DOM NEC")
                        .actionModifier(CryptInterceptModifiers.enzoPoliticalNonHighTitleIntercept())
                        .allowsCrossTableBlock((game, action, minion) ->
                                action != null
                                        && action.actionKind() == ActionKind.POLITICAL
                                        && action.actingMinion()
                                                .filter(actor -> !minion.controllerId().equals(actor.controllerId()))
                                                .filter(actor -> CardRequirements.isVampire().test(game, actor))
                                                .isPresent()));
    }

    /**
     * Registers part 5 of CryptCardsCtoF (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200427")
                        .name("Epikasta Rigatos (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("New York")
                        .disciplines("cel AUS DOM PRE")
                        .recyclePlayedActionToLibrary()
                        .providedGameAction(GameActionDefinitionBuilder.create("200427:recycle_action")
                                .name("Epikasta Rigatos: Move Action Card to Library")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)
                                                .flatMap(cardId -> game.views().filter(v -> cardId.equals(v.id())).findFirst())
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                                .filter(c -> subject.id().equals(c.ownerId()))
                                                .isPresent())
                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                    UUID cardId = provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).orElse(null);
                                    provider.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                                    if (cardId == null) {
                                        return;
                                    }
                                    game.views().filter(v -> cardId.equals(v.id())).findFirst().ifPresent(card -> {
                                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                            PlayerView owner = game.getView(card.ownerId(), PlayerView.class);
                                            card.moveTo(Region.LIBRARY);
                                            owner.reconcile();
                                            owner.shuffle(owner.library());
                                        }
                                    });
                                }))));

        // Erebus (200428): Wraith allies and retainers cost 1 fewer blood or pool
                add(cards, CardBuilder.create("200428")
                        .name("Erebus (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dem AUS FOR NEC")
                        .costModifier(VampireWave10BFactories.erebusWraithDiscount()));

        add(cards, CardBuilder.create("200429")
                        .name("Eric Kressida (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel AUS DOM PRO THA"));

        add(cards, CardBuilder.create("200430")
                        .name("Eric Milliner (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot"));

        // Erichtho (200431): Mage allies and retainers cost 1 fewer blood or pool
                add(cards, CardBuilder.create("200431")
                        .name("Erichtho (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .costModifier(VampireWave10BFactories.erichthoMageDiscount()));

        add(cards, CardBuilder.create("200432")
                        .name("Erick \"Shophet125\" Franco (G4)")
                        .type("Imbued")
                        .clan("Judge")
                        .capacity(4)
                        .group(4)
                        .disciplines("inn jud"));

                add(cards, CardBuilder.create("200433")
                        .name("Erinyi (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .attributeEffect(CryptCombatEffects.strengthVsClan(-1, "Erinyi", "Gangrel antitribu")));

        // Erlik (200434): as enters play, distribute up to 5 blood to uncontrolled Harbingers of Skulls; +1 bleed; +1 hand size (via VampireSpecialRules)
                add(cards, CardBuilder.create("200434")
                        .name("Erlik (G3)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS CEL FOR NEC THN")
                        .bleed(2)
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .providedGameAction(VampireWave10HFactories.erlikEnterPlayDistribute()));

        add(cards, CardBuilder.create("200435")
                        .name("Ermenegildo, The Rake (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot DOM OBT")
                        .blackHand());

        // Esau (200436): when declaring bleed, burn 1 blood to flip a coin (heads -> +1 bleed); +1 bleed
                add(cards, CardBuilder.create("200436")
                        .name("Esau (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS DEM DOM OBF PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave10FFactories.esauCoinFlipBleed()));

        add(cards, CardBuilder.create("200437")
                        .name("Esoara (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for pot DOM"));

        // Ethan Locke (200438): D action steal a Discipline master card from another vampire if Ethan does not possess superior of that Discipline
                add(cards, CardBuilder.create("200438")
                        .name("Ethan Locke (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Toronto")
                        .disciplines("aus cel pot DOM THA")
                        .gameAction(VampireWave11CFactories.ethanStealDisciplineAction()));

        // Étienne Fauberge (200439): directed actions at Étienne cost +1 blood
                add(cards, CardBuilder.create("200439")
                        .name("\u00c9tienne Fauberge (G3)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CEL CHI FOR")
                        .actionModifier(CryptActionModifiers.directedTargetExtraBloodCheck(
                                "Actions directed at Étienne Fauberge cost 1 additional blood"))
                        .trigger(CryptActionTriggers.directedTargetExtraBloodCostTrigger(
                                "200439", "Étienne Fauberge"))
                        .combatModifier(CryptCombatEffects.aggravatedHandVsClans("Baali", "Ministry")));

        // Etrius (200440): +1 stealth D action steal up to 3 blood from a Tremere vampire; +2 bleed
                add(cards, CardBuilder.create("200440")
                        .name("Etrius (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("pro AUS DOM OBF THA")
                        .bleed(3)
                        .gameAction(VampireWave11CFactories.etriusStealBloodTremereAction()));

        // Eugene (200441): once each combat strike: dodge
                add(cards, CardBuilder.create("200441")
                        .name("Eugene (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("AUS CEL FOR PRE")
                        .providedGameAction(VampireWave13BFactories.eugeneDodgeAction()));

        add(cards, CardBuilder.create("200442")
                        .name("Eugenio Estevez (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for AUS THA"));

        add(cards, CardBuilder.create("201750")
                        .name("Eulogio S\u00e1nchez de los Reyes (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("AUS DOM OBL THA")
                        .path("Death and the Soul")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201750:reorder_library")
                                .name("Eulogio: Reorder Top 5 Library Cards and Unlock (1 Blood)")
                                .action(ActionDefinition.builder("201750:reorder_library")
                                        .baseStealth(1)
                                        .directed(false)
                                        .variableBloodCost((game, action) -> 1)
                                        .resolveAction((game, action) -> {
                                            View actor = action.actingMinion().orElse(null);
                                            if (actor != null) {
                                                actor.set(Attributes.LOCKED, false);
                                            }
                                            PlayerView actorPlayer = action.actingPlayer().orElse(null);
                                            if (actor != null && actorPlayer != null && actorPlayer.library().size() >= 2) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game,
                                                        StandardGameActions.EULOGIO_REORDER_LIBRARY,
                                                        actorPlayer.id(),
                                                        actor.id(),
                                                        action.id(),
                                                        Map.of());
                                            }
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(isReadyAndUnlocked(), inPhase(Phase.MINION), canPayBlood(1)))));

        // Eurayle Gelasia Mylonas (200443): unlock a minion as an action (+2 stealth if yours)
                add(cards, CardBuilder.create("200443")
                        .name("Eurayle Gelasia Mylonas (G4)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre AUS OBE")
                        .scarce()
                        .providedGameAction(VampireWave13BFactories.eurayleUnlockMinionAction())
                        .actionModifier(CryptBleedStealthModifiers.eurayleUnlockOwnMinionStealth()));

        add(cards, CardBuilder.create("200444")
                        .name("Evan Klein (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dem pre OBF"));

        add(cards, CardBuilder.create("201627")
                        .name("Evan Klein (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom pre OBF")
                        .actionModifier(CryptActionModifiers.evanKleinCoinFlip())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "evanKleinCoinFlip", "Directed actions targeting Evan flip a coin; tails fails the action")));

        add(cards, CardBuilder.create("200445")
                        .name("Evan Rogers (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("200446")
                        .name("Evangeline (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("200447")
                        .name("Evil Jensen (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel nec pot FOR PRE"));

        // Eze, The Demon Prince (200448): +1 vote + once/turn mandatory unlock after non-hunt action
                add(cards, CardBuilder.create("200448")
                        .name("Eze, The Demon Prince (G3)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(11)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus ANI NEC POT PRE THA")
                        .referendumModifier(CryptReferendumModifiers.flatVoteBonus(1))
                        .trigger(CryptActionTriggers.ezeNonHuntUnlockTrigger()));

        add(cards, CardBuilder.create("200449")
                        .name("Ezekiel, Lord of Montreal (G3)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot PRE SER")
                        .blackHand());

        // Ezmerelda (200450): unlock phase remove Ezmerelda from game to gain 11 pool; +1 bleed
                add(cards, CardBuilder.create("200450")
                        .name("Ezmerelda (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom tha ANI CHI FOR PRE")
                        .bleed(2)
                        .providedGameAction(VampireWave11CFactories.ezmereldaRemoveForPool()));

        add(cards, CardBuilder.create("200451")
                        .name("Ezra Hawthorne (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        // Fabrizia Contreraz (200452): Sabbat Archbishop; -2 votes while prey controls no ready Camarilla
                add(cards, CardBuilder.create("200452")
                        .name("Fabrizia Contreraz (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Miami")
                        .disciplines("dem pot")
                        .referendumModifier(CryptReferendumModifiers.fabriziaNoCamarillaPreyPenalty()));

        add(cards, CardBuilder.create("200453")
                        .name("Fahd al-Zawba'a (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel for pre"));

        // Fairuza (200454): -1 bleed vs Methuselah with ready minion via VampireSpecialRules
                add(cards, CardBuilder.create("200454")
                        .name("Fairuza (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pre CEL")
                        .providedGameAction(VampireWave9EFactories.fairuzaBurnPreyMinionAction())
                        .actionModifier(CryptBleedStealthModifiers.fairuzaTargetHasReadyMinionPenalty()));

        // Fakir al Sidi (200455): polling burn 3 blood before votes/ballots to fail; 1 optional press each combat
                add(cards, CardBuilder.create("200455")
                        .name("Fakir al Sidi (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("abo ANI FOR PRE PRO THA")
                        .bleed(2)
                        .strength(2)
                        .combatEffect(VampireWave13BFactories.fakirAlSidiCombatEffect().build())
                        .providedGameAction(VampireWave13BFactories.fakirAlSidiFailReferendum()));

        // Falhu Shibaba (200456): any Laibon may take a D action (1 blood) to lock Falhu and skip next unlock
                add(cards, CardBuilder.create("200456")
                        .name("Falhu Shibaba (G3)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani CEL CHI FOR PRE")
                        .providedGameAction(VampireWave10BFactories.falhuShibabaLockAction()));

        add(cards, CardBuilder.create("201587")
                        .name("Farah Sarroub (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Detroit")
                        .disciplines("aus obf CEL THA"));

        add(cards, CardBuilder.create("200457")
                        .name("Faruq (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pot ANI PRO")
                        .combatEffect(CombatEffectDefinition.builder("200457:strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Faruq"))
                        .gameAction(GameActionDefinitionBuilder.create("200457:enter_combat")
                                .name("Faruq: Enter Combat with a Banu Haqim")
                                .action(ActionDefinition.builder("200457:enter_combat")
                                        .directed(true)
                                        .enterCombat()
                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                "200457:strength"))
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .assignable(isVampire())
                                .usable((game, subject) -> game != null
                                        && subject != null
                                        && !subject.isContested()
                                        && isReadyAndUnlocked().test(game, subject)
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isReady().test(game, v)
                                                && hasClan("Banu Haqim").test(game, v)
                                                && !subject.controllerId().equals(v.controllerId())))
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                        allOf(isReady(), hasClan("Banu Haqim"))))));

        add(cards, CardBuilder.create("201588")
                        .name("Faruq Abd al-Qadir (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel obf POT PRE PRO")
                        .strength(2));

        // Father Juan Carlos (200458): during bleed burn 1 blood for -1 bleed and +1 stealth
                add(cards, CardBuilder.create("200458")
                        .name("Father Juan Carlos (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel pot tha PRE")
                        .providedGameAction(VampireWave13BFactories.fatherJuanCarlosBleedStealth()));

        add(cards, CardBuilder.create("200459")
                        .name("Fatima al-Faqadi (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for CEL OBF QUI")
                        .bloodCursed()
                        .providedGameAction(VampireWave11FFactories.fatimaBeforeRangeEquipWeapon()));

        add(cards, CardBuilder.create("200460")
                        .name("Federico di Padua (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani AUS OBF POT")
                        .combatEffect(VampireWave9AFactories.federicoFirstRoundManeuver()));

        add(cards, CardBuilder.create("200461")
                        .name("Felicia Mostrom (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre AUS CEL"));

        // Feo Ramos (200462): during controller's unlock phase, older opponent Sabbat vampire can burn 1 blood to lock Feo
                add(cards, CardBuilder.create("200462")
                        .name("Feo Ramos (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus")
                        .providedGameAction(VampireWave10BFactories.feoRamosOpponentLock()));

        add(cards, CardBuilder.create("200463")
                        .name("Fergus Alexander (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pro")
                        .gameAction(VampireAbilityFactories.enterCombatAction(
                                "200463", "Fergus Alexander: Enter Combat with Locked Sabbat Vampire", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target)
                                        && hasSect(Sect.SABBAT).test(actor.game(), target))));

        // Ferox, The Rock Lord (ADV) (200465): opposing combatant cannot play [nec]/[tha] (via VampireLifecycleRules); cannot diablerize; MERGED +1 intercept on directed actions; Flight
                add(cards, CardBuilder.create("200465")
                        .name("Ferox, The Rock Lord (G2 ADV)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .advanced()
                        .actionModifier(CryptActionModifiers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie"))
                        .actionModifier(CryptInterceptModifiers.interceptOnDirected(1, true))
                        .combatModifier(CryptCombatEffects.forbidOpposingCombatantDisciplines(
                                Disciplines.NECROMANCY, Disciplines.BLOOD_SORCERY)));

        // Ferox, The Rock Lord (200464): D enter combat with Nosferatu; younger vampires burn 1 blood to block & cannot commit diablerie; Flight
                add(cards, CardBuilder.create("200464")
                        .name("Ferox, The Rock Lord (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .actionModifier(CryptActionModifiers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie"))
                        .actionModifier(CryptActionModifiers.youngerBlockersAttemptBloodCost(1))
                        .gameAction(VampireWave11CFactories.feroxEnterCombatNosferatuAction()));

        // Fida'i (200466): does not unlock as normal (DOES_NOT_UNLOCK); unlock by burning 1 blood from a ready controlled Banu Haqim (cap >= 7)
                add(cards, CardBuilder.create("200466")
                        .name("Fida'i (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel qui")
                        .bloodCursed()
                        .nonUnique()
                        .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                        .providedGameAction(VampireWave11GFactories.fidaiUnlockByElderBanuHaqim()));

        // Fidus, The Shrunken Beast (200467): +1 stealth on undirected actions (via VampireActionRules); -1 strength; Flight
                add(cards, CardBuilder.create("200467")
                        .name("Fidus, The Shrunken Beast (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for tha vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .strength(0)
                        .actionModifier(CryptBleedStealthModifiers.stealthOnUndirected(1)));

        add(cards, CardBuilder.create("201616")
                        .name("Fiorenza Savona (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus for DOM PRE"));

        add(cards, CardBuilder.create("200468")
                        .name("Fish (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("pre ANI POT"));

        add(cards, CardBuilder.create("200469")
                        .name("Flavia, Avenging Angel (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("CEL OBF QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201547")
                        .name("Fl\u00e1vio Gon\u00e7alves (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("S\u00e3o Paulo")
                        .disciplines("aus for CEL PRE")
                        .gameAction(GameActionDefinitionBuilder.create("201547:dodge")
                                .name("Fl\u00e1vio Gon\u00e7alves: Strike: Dodge (once each combat)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("201547:dodge_strike", StrikeKind.DODGE)
                                                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.FLAVIO_DODGE_COMBAT_ID, combat.id()))))
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> subject != null
                                        && !subject.isContested()
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                        && !c.id().equals(subject.optionalId(Attributes.FLAVIO_DODGE_COMBAT_ID)
                                                                .orElse(null)))
                                                .isPresent())));

        // Fleurdumal (200470): if blocked, burn 1 blood before combat for opposing controller open hand
                add(cards, CardBuilder.create("200470")
                        .name("Fleurdumal (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Miami")
                        .disciplines("cel tha AUS DEM PRE")
                        .providedGameAction(VampireWave10HFactories.fleurdumalOpenHand()));

        add(cards, CardBuilder.create("200471")
                        .name("Florentina Lengauer (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus OBF"));

        add(cards, CardBuilder.create("200472")
                        .name("Fode Kourouma (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani aus pre POT"));

        add(cards, CardBuilder.create("201751")
                        .name("Fotini Katsikaris (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot AUS DOM OBF")
                        .path("Cathari"));

        add(cards, CardBuilder.create("200473")
                        .name("Foureyes (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot"));

        add(cards, CardBuilder.create("200474")
                        .name("Francesca Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pot"));

                add(cards, CardBuilder.create("200475")
                        .name("Francis Milliner (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre vic NEC POT")
                        .attributeEffect(CryptCombatEffects.strengthVsClan(
                                1, "Francis Milliner", "Toreador", "Toreador antitribu")));

        add(cards, CardBuilder.create("200476")
                        .name("Francisco Domingo de Polonia (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("New York")
                        .disciplines("pro DOM OBT POT PRE")
                        .gameAction(VampireAbilityFactories.burnBloodForBleed(
                                "200476", "Francisco Domingo de Polonia", 1, 1, UsageLimit.ONCE_PER_TURN)));

                add(cards, CardBuilder.create("200477")
                        .name("Franciscus (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .trigger(CryptCombatTriggers.franciscusCombatDamageTrigger()));

        add(cards, CardBuilder.create("200479")
                        .name("Fran\u00e7ois \"Warden\" Loehr (G4)")
                        .type("Imbued")
                        .clan("Judge")
                        .capacity(3)
                        .group(4)
                        .disciplines("def jud"));

        // François Villon (200478): +1 stealth D action steal up to 2 blood from a younger vampire; +1 bleed
                add(cards, CardBuilder.create("200478")
                        .name("Fran\u00e7ois Villon (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Paris")
                        .disciplines("chi obf pot AUS CEL PRE")
                        .bleed(2)
                        .gameAction(VampireWave11CFactories.francoisStealBloodYoungerAction()));
    }

    /**
     * Registers part 6 of CryptCardsCtoF (9 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart6(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201696")
                        .name("Fran\u00e7ois Villon (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Paris")
                        .disciplines("ani obf pot AUS CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200480")
                        .name("Frank Litzpar (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pot OBF"));

        add(cards, CardBuilder.create("200481")
                        .name("Frank Weisshadel (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pot tha"));

        add(cards, CardBuilder.create("201752")
                        .name("Frau Sch\u00e4del (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for OBL THA")
                        .path("Death and the Soul")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnRecruitOrEmploy(1, false)));

        // Freddy Gage (200482): Titled vampires +1 bleed against controller via VampireSpecialRules
                add(cards, CardBuilder.create("200482")
                        .name("Freddy Gage (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot")
                        .actionModifier(CryptBleedStealthModifiers.defensiveTitledBleedAura(1)));

        add(cards, CardBuilder.create("200483")
                        .name("Frederick the Weak (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200484")
                        .name("Fr\u00e8re Marc (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for PRO THA"));

                add(cards, CardBuilder.create("200485")
                        .name("Frondator (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom tha AUS")
                        .rescueOtherCostDelta(-1));

        add(cards, CardBuilder.create("200486")
                        .name("Fustuk (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pot FOR VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere antitribu")
                        .providedGameAction(VampireWave9BFactories.fustukLockToUnlockTremereAntitribu()));
    }
}
