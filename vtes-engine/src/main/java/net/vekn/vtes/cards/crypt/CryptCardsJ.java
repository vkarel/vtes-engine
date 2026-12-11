package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.jeremyTalbotUnlockBloodTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.ozzyUnlockRollTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsJ, 98 cards).
 */
public final class CryptCardsJ {

    private CryptCardsJ() {
    }

    /**
     * Registers part 1 of CryptCardsJ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200651")
                        .name("J. Oswald \"Ozzy\" Hyde-White (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dom pre AUS FOR OBF")
                        .attributeEffect(ozzyRollStrengthBonus())
                        .trigger(ozzyUnlockRollTrigger())
                        .actionModifier(ozzyDieRollModifier()));

        add(cards, CardBuilder.create("200652")
                        .name("Jack (G2)")
                        .type("Vampire")
                        .subtype("Torrance")
                        .clan("Blood Brother")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot san")
                        .sterile()
                        .strength(2)
                        .trigger(jackConsumeLocationDiscountTrigger())
                        .providedGameAction(jackLockLocationDiscount())
                        .costModifier(jackLocationCostModifier()));

        add(cards, CardBuilder.create("200656")
                        .name("Jack \"Hannibal137\" Harmon (G4)")
                        .type("Imbued")
                        .clan("Defender")
                        .capacity(4)
                        .group(4)
                        .disciplines("def jud"));

        add(cards, CardBuilder.create("200653")
                        .name("Jack Dawson (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec qui thn FOR OBF")
                        .trigger(jackDawsonEnterReadyEquipTrigger())
                        .trigger(jackDawsonInfluenceOutEquipTrigger())
                        .providedGameAction(jackDawsonEquipWeaponOnReady()));

        add(cards, CardBuilder.create("200654")
                        .name("Jack Dawson (G2 ADV)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec qui thn FOR OBF")
                        .advanced()
                        .combatModifier(firstStrikeVsWerewolf())
                        .providedGameAction(jackDawsonAdvWeaponAdditionalStrike()));

        add(cards, CardBuilder.create("200655")
                        .name("Jack Drake (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pre tha CEL POT")
                        .strength(2));

        add(cards, CardBuilder.create("200657")
                        .name("Jack Tredegar (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200658")
                        .name("Jackie (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("DEM"));

        add(cards, CardBuilder.create("200659")
                        .name("Jacko (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt CEL POT PRE")
                        .gameAction(jackoRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200660")
                        .name("Jackson Asher (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("200662")
                        .name("Jacob Bragg (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot"));

        add(cards, CardBuilder.create("200663")
                        .name("Jacob Fermor (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani tha PRO"));

        add(cards, CardBuilder.create("200661")
                        .name("Jacob, The Glitch (G3)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("THA")
                        .attributeEffect(jacobControlledCapacityBonus())
                        .providedGameAction(jacobPredatorHandWipe()));

        add(cards, CardBuilder.create("200664")
                        .name("Jacques Molay (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf val CEL POT PRE")
                        .strength(2));

        add(cards, CardBuilder.create("201523")
                        .name("Jacques Rouge (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .title(Title.BARON)
                        .city("Versailles")
                        .disciplines("ani pot pre OBF"));

        add(cards, CardBuilder.create("200665")
                        .name("Jaggedy Andy (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("200666")
                        .name("Jalal Sayad (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot CEL QUI")
                        .bloodCursed()
                        .trigger(jalalRematchTrigger())
                        .providedGameAction(jalalRematchCombat()));

        add(cards, CardBuilder.create("200667")
                        .name("Jalan-Aajav (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("ani CEL FOR POT PRO")
                        .blackHand()
                        .seraph()
                        .combatEffect(jalanOptionalPress())
                        .providedGameAction(CryptCardHelpers.roundTreatAggravatedAsNormal(
                                "200667:agg_as_normal",
                                "Jalan-Aajav: Burn 1 Blood to Treat Aggravated Damage as Normal This Round")));

        add(cards, CardBuilder.create("200668")
                        .name("Jamal (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("pot CEL OBF PRE PRO QUI")
                        .bloodCursed()
                        .redList()
                        .bleed(2)
                        .attributeEffect(strengthVsAllyOrCamarillaVampire("Jamal")));

        add(cards, CardBuilder.create("200669")
                        .name("Jan Pieterzoon (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre DOM FOR")
                        .bleed(2)
                        .attributeEffect(CryptCardHelpers.globalHandSizeEffect(-1, "Jan Pieterzoon")));

        add(cards, CardBuilder.create("200670")
                        .name("Jan Pieterzoon (G2 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre DOM FOR")
                        .advanced()
                        .referendumModifier(janPieterzoonAdvMergedGehennaVotes())
                        .providedGameAction(janPieterzoonAdvCancelGehenna()));

        add(cards, CardBuilder.create("200671")
                        .name("Jane Sims (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus pro VIC"));

        add(cards, CardBuilder.create("200672")
                        .name("Janet Langer (G5)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre MEL")
                        .actionModifier(selfBlockAttemptBloodCost(1)));

        add(cards, CardBuilder.create("200673")
                        .name("Janey Pickman (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI PRO"));

        add(cards, CardBuilder.create("200674")
                        .name("Janine (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200675")
                        .name("Jann Berger (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Monaco")
                        .disciplines("dem for CEL POT PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("200676")
                        .name("Janni (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for obf qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("200677")
                        .name("Jara Drory (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot ANI OBF")
                        .providedGameAction(jaraUnlockSwapPredatorCard()));

        add(cards, CardBuilder.create("200678")
                        .name("Jaroslav Pascek (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for obf CEL POT PRE")
                        .intercept(1)
                        .combatModifier(CryptCardHelpers.meleeWeaponDamageBonus(2))
                        .gameAction(jaroslavDamagePreySabbat()));

        add(cards, CardBuilder.create("201628")
                        .name("Jason \"Son\" Newberry (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pre AUS DOM OBF")
                        .bleed(2));

        add(cards, CardBuilder.create("200679")
                        .name("Jason, The World's Voice (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for AUS DEM OBF")
                        .trigger(jasonRecordBlockerTrigger())
                        .trigger(jasonBlockerBurnTrigger())
                        .providedGameAction(jasonBurnBloodForBleed()));

        add(cards, CardBuilder.create("200680")
                        .name("Javier Montoya (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Barcelona")
                        .disciplines("ani cel pre AUS THA")
                        .bleed(2)
                        .rescueOtherCostDelta(-1));

        add(cards, CardBuilder.create("200681")
                        .name("Javier Montoya (G2 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel AUS PRE THA")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Javier Montoya (ADV) [MERGED]"))
                        .attributeEffect(mergedCityEffect(
                                "Barcelona", "Javier Montoya (ADV) [MERGED]"))
                        .providedGameAction(javierAdvUnlockYoungerAnarch()));

        add(cards, CardBuilder.create("200682")
                        .name("Jayakumar (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi tha ANI FOR")
                        .providedGameAction(jayakumarStealEquipmentAction()));

        add(cards, CardBuilder.create("200683")
                        .name("Jayne Jonestown (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("PRE")
                        .redList());
    }

    /**
     * Registers part 2 of CryptCardsJ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200684")
                        .name("Jazz Wentworth (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for PRE")
                        .gameAction(jazzTakeEdgeAction()));

        add(cards, CardBuilder.create("200685")
                        .name("Jean Lisle (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot FOR OBF THN")
                        .gameAction(jeanLisleAggHand()));

        add(cards, CardBuilder.create("201674")
                        .name("Jean-Fran\u00e7ois (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("200686")
                        .name("Jefferson Foster (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("for tha AUS DOM"));

        add(cards, CardBuilder.create("200687")
                        .name("Jeffrey Mullins (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel OBF"));

        add(cards, CardBuilder.create("200688")
                        .name("Jenna Cross (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pot pre CEL")
                        .sterile());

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

        add(cards, CardBuilder.create("201593")
                        .name("Jenny Silver (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf PRE PRO"));

        add(cards, CardBuilder.create("200691")
                        .name("Jephta Hester (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus DOM FOR"));

        add(cards, CardBuilder.create("200692")
                        .name("Jeremiah Noble (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obt pre CEL POT"));

        add(cards, CardBuilder.create("200696")
                        .name("Jeremy \"Wix\" Wyzchovsky (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("200696:bleed")
                                .name("Jeremy \"Wix\" Wyzchovsky: Bleed (+1)")
                                .action(ActionDefinition.builder()
                                        .actionKind(ActionKind.BLEED)
                                        .bleed(1)
                                        .directed(true)
                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("200693")
                        .name("Jeremy MacNeil (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel chi AUS POT PRE"));

        add(cards, CardBuilder.create("200694")
                        .name("Jeremy MacNeil (G3 ADV)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("cel chi AUS POT PRE")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Los Angeles", "Jeremy MacNeil (MERGED: Baron of Los Angeles)"))
                        .gameAction(jeremyMacNeilEnterCombat()));

        add(cards, CardBuilder.create("200695")
                        .name("Jeremy Talbot (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem obf")
                        .trigger(jeremyTalbotUnlockBloodTrigger()));

        add(cards, CardBuilder.create("200697")
                        .name("Jerry (G2)")
                        .type("Vampire")
                        .subtype("Chicago")
                        .clan("Blood Brother")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot SAN")
                        .sterile()
                        .providedGameAction(jerryChicagoCircleMoveBlood()));

        add(cards, CardBuilder.create("200698")
                        .name("Jesse Menks (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Amsterdam")
                        .disciplines("ani AUS DOM FOR")
                        .trigger(jesseMenksGehennaUnlockTrigger()));

        add(cards, CardBuilder.create("200699")
                        .name("Jessica (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL OBT PRE"));

        add(cards, CardBuilder.create("200700")
                        .name("Jessica (G2 ADV)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL OBT PRE")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.ARCHBISHOP, "Jessica (ADV) [MERGED]"))
                        .attributeEffect(mergedCityEffect(
                                "Brussels", "Jessica (ADV) [MERGED]"))
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200701")
                        .name("Jes\u00fas Alcal\u00e1 (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel"));

        add(cards, CardBuilder.create("200702")
                        .name("Jezebelle (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro"));

        add(cards, CardBuilder.create("200703")
                        .name("Jibade el-Bahrawi (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE"));

        add(cards, CardBuilder.create("200704")
                        .name("Jibade el-Bahrawi (G4 ADV)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE")
                        .advanced());

        add(cards, CardBuilder.create("200705")
                        .name("Jimmy Dunn (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for CEL POT")
                        .trigger(jimmyDunnBurnOlderCopyTrigger()));

        add(cards, CardBuilder.create("200706")
                        .name("Jing Wei (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom tha"));

        add(cards, CardBuilder.create("200707")
                        .name("Jo\u00e3o Bil\u00e9 (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre DOM FOR")
                        .cannotBlockTitledWhileUntitled()
                        .stealthOnPutVampireInPlay(1));

        add(cards, CardBuilder.create("201595")
                        .name("Joaqu\u00edn de C\u00e1diz (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("for pro"));

        add(cards, CardBuilder.create("200708")
                        .name("Joaquin Murietta (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre qui AUS CEL")
                        .combatModifier(longRangeRangedWeaponDamageBonus(1))
                        .gameAction(joaquinRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200709")
                        .name("Joaquina Amaya (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CHI FOR")
                        .actionModifier(joaquinaEquipStealth()));

        add(cards, CardBuilder.create("200710")
                        .name("Joe \"Boot\" Hill (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for obf CEL QUI")
                        .blackHand()
                        .strength(2));

        add(cards, CardBuilder.create("200711")
                        .name("Johan Wrede (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("200712")
                        .name("Johann Matheson (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus chi")
                        .actionModifier(johannForbiddenCards())
                        .trigger(johannMathesonForbiddenAttachmentsTrigger()));

        add(cards, CardBuilder.create("200713")
                        .name("Johannes Castelein (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Amsterdam")
                        .disciplines("DEM DOM FOR PRE"));

        add(cards, CardBuilder.create("200714")
                        .name("Johannes Worringen (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Amsterdam")
                        .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("200715")
                        .name("John \"Cop90\" O'Malley (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("jud ven"));
    }

    /**
     * Registers part 3 of CryptCardsJ (28 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200716")
                        .name("John Paleologus (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Istanbul")
                        .disciplines("pot ANI AUS CEL VIC")
                        .providedGameAction(johnPaleologusUnlockBurnPreyPool()));

        add(cards, CardBuilder.create("200717")
                        .name("Jonathan Gursel (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre"));

        add(cards, CardBuilder.create("200718")
                        .name("Jorge De La Muerte, The Agent (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for nec OBF THN")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadySect(Sect.SABBAT, 1)));

        add(cards, CardBuilder.create("200719")
                        .name("Josef (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf obt"));

        add(cards, CardBuilder.create("200720")
                        .name("Josef von Bauren (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("cel ANI DEM OBF POT")
                        .bleed(2)
                        .stealth(1));

        add(cards, CardBuilder.create("200721")
                        .name("Joseph Cambridge (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani dom obf POT"));

        add(cards, CardBuilder.create("200722")
                        .name("Joseph DiGiaccomo (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for PRE")
                        .trigger(josephDiGiaccomoLocationUnlockTrigger()));

        add(cards, CardBuilder.create("200723")
                        .name("Joseph Fischer (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.ANARCH)
                        .disciplines("PRO"));

        add(cards, CardBuilder.create("200724")
                        .name("Joseph O'Grady (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel DOM FOR")
                        .strength(2)
                        .providedGameAction(josephPollingVote()));

        add(cards, CardBuilder.create("200725")
                        .name("Josette (G6)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre FOR OBF THN")
                        .gameAction(josetteStealTorporVampire()));

        add(cards, CardBuilder.create("200726")
                        .name("Joshua Tarnopolski (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot CEL PRE")
                        .costModifier(joshuaAllyRetainerDiscount())
                        .attributeEffect(joshuaSabbatStrengthBonus()));

        add(cards, CardBuilder.create("200727")
                        .name("Jost Werner (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani AUS PRE")
                        .stealth(1));

        add(cards, CardBuilder.create("200728")
                        .name("Jozz (G6)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec")
                        .scarce()
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200728", "Jozz: Enter Combat with Ally or Cap <= 2x Vampire", 0, 0,
                                (actor, target) -> isAlly().test(actor.game(), target)
                                        || (isVampire().test(actor.game(), target)
                                                && target.integerValue(Attributes.CAPACITY, 0).value()
                                                        <= 2 * actor.integerValue(Attributes.CAPACITY, 0).value()))));

        add(cards, CardBuilder.create("200729")
                        .name("Juan Cali (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for"));

        add(cards, CardBuilder.create("200730")
                        .name("Juanita Santiago (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pre spi")
                        .sterile());

        add(cards, CardBuilder.create("200731")
                        .name("Jubal (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("for pot ABO ANI"));

        add(cards, CardBuilder.create("200732")
                        .name("Judah (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani dom POT"));

        add(cards, CardBuilder.create("200733")
                        .name("Juggler (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot CEL DOM")
                        .combatEffect(jugglerManeuverCombatEffect())
                        .gameAction(jugglerLongRangeDodgeAndStrike()));

        add(cards, CardBuilder.create("200734")
                        .name("Julia Prima (G2)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus myt DOM OBT")
                        .gameAction(juliaBleedAnyMethuselahAction())
                        .gameAction(CryptCardHelpers.burnBloodForBleed(
                                "200734", "Julia Prima", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201801")
                        .name("Julia Sowinski (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obl pot DOM"));

        add(cards, CardBuilder.create("200735")
                        .name("Julian Sanders (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot CEL PRE")
                        .combatEffect(julianOncePerCombatPress()));

        add(cards, CardBuilder.create("201698")
                        .name("Juliet Parr (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("cel pot AUS DOM OBF")
                        .combatEffect(CombatEffectDefinition.builder("201698:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverGrant(ManeuverGrant.builder("201698:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())));

        add(cards, CardBuilder.create("200736")
                        .name("Julio Martinez (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("nec ANI DOM OBF POT")
                        .strength(2)
                        .providedGameAction(julioBurnBloodForInterceptVsCamarilla()));

        add(cards, CardBuilder.create("200737")
                        .name("Julius (G2)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("qui ser")
                        .trigger(juliusBurnInTorporTrigger()));

        add(cards, CardBuilder.create("200738")
                        .name("Juniper (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom pre FOR"));

        add(cards, CardBuilder.create("201758")
                        .name("J\u00fcrgen, The Libertine (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Mannheim")
                        .disciplines("obf AUS CEL PRE")
                        .path("Cathari")
                        .actionModifier(CryptCardHelpers.blockAttemptBloodOrLifeCost(1)));

        add(cards, CardBuilder.create("200740")
                        .name("Justine Chen, Innocent (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pre"));

        add(cards, CardBuilder.create("200739")
                        .name("Justine, Elder of Dallas (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("obf AUS DOM THA")
                        .actionModifier(justineSkipBlockLockSmallVampire())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "justineNoLockSmallBlocker", "Does not lock when blocking vampire capacity < 4")));
    }

/** Boolean flag indicating {@code Jack Dawson}'s ({@code 200653}) on-ready weapon equip trigger has already been armed. */
    private static final String JACK_DAWSON_EQUIP_HANDLED = "jackDawsonEquipHandled";

/** Boolean flag indicating {@code Jack Dawson} ({@code 200653}) may currently equip a weapon from hand after entering ready. */
    public static final String JACK_DAWSON_EQUIP_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackDawsonEquipReady");

/** Boolean flag tracking that {@code Jack Dawson} ({@code 200653}) was observed in the uncontrolled region. */
    private static final String JACK_DAWSON_WAS_UNCONTROLLED = "jackDawsonWasUncontrolled";

/** Player boolean flag granting a 1-pool Master location discount from locking {@code Jack} ({@code 200652}). */
    private static final String JACK_LOCATION_DISCOUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackLocationDiscount");

/** Minion attribute recording the opposing minion UUID for {@code Jalal Sayad}'s ({@code 200666}) post-combat rematch. */
    private static final String JALAL_REMATCH_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jalalRematchTarget");

/** Optional deterministic test override storing the chosen predator hand card UUID for {@code Jara Drory} ({@code 200677}). */
    public static final String JARA_FORCED_HAND_CARD = "jaraForcedHandCard";

/** Serialized vampire attribute storing the action UUID in which Jason used his +1 bleed ability. */
    private static final String JASON_BLEED_ACTION_ID = "jasonBleedActionId";

/** Serialized vampire attribute storing the blocking vampire UUID to burn 1 blood after Jason's combat. */
    private static final String JASON_BLOCKER_TO_BURN = "jasonBlockerToBurn";

/** Argument key storing the recipient Blood Brother UUID for {@code Jerry} ({@code 200697}). */
    public static final String JERRY_RECIPIENT_MINION = "jerryRecipientMinion";

/** Monotonic enter-play sequence attribute used to identify the older {@code Jimmy Dunn} ({@code 200705}) to burn instead of contesting. */
    private static final String JIMMY_DUNN_ENTER_SEQ = "jimmyDunnEnterSeq";

private static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

private static final String JOSEPH_USED_REF = "usedRef:200724";

private static final String JUGGLER_DODGE_USED_COMBAT = "jugglerDodgeUsedCombat";

/** Serialized boolean attribute marking a master location as already seen for {@code Joseph DiGiaccomo}. */
    private static final String LOCATION_ENTERED_TRACKED = "locationEnteredTracked";

/** Serialized vampire attribute storing Ozzy's current unlock d6 result (1..6). */
    public static final String OZZY_DIE_RESULT = "ozzyDieResult";

private static List<UUID> findAffordableWeaponsInHand(Game game, View jack) {
        PlayerView ctrl = game.view().player(jack.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int blood = jack.optionalInteger(Attributes.BLOOD, 0);
        int pool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> card.weaponDefinition().isPresent()
                        && CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST) <= blood
                        && CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) <= pool).orElse(false))
                .map(View::id)
                .toList();
    }

private static List<View> findChicagoCircleMembers(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.optionalCard().map(c -> c.hasSubtype("Chicago")).orElse(false)
                        || ActionModifier.isWildcardBloodBrotherCircle(v))
                .toList();
    }

private static List<UUID> findPredatorAshHeapCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView pred = ctrl != null ? ctrl.predator() : null;
        if (pred == null || pred.isOusted() || pred.id().equals(ctrlId)) {
            return List.of();
        }
        return pred.ashHeap().stream().map(CardView::id).toList();
    }

private static Optional<UUID> findWeaponUsedThisRound(CombatView combat, View jack) {
        if (combat == null || jack == null) {
            return Optional.empty();
        }
        Optional<UUID> declaredWeapon = combat.declaredStrike(jack.id())
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .filter(wid -> jack.attachedViews().stream()
                        .anyMatch(att -> wid.equals(att.id()) && att.isInPlay() && !att.isContested()));
        if (declaredWeapon.isPresent()) {
            return declaredWeapon;
        }
        return jack.attachedViews().stream()
                .filter(att -> att.isInPlay() && !att.isContested())
                .filter(att -> att.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .map(View::id)
                .filter(combat::hasUsedWeaponThisRound)
                .findFirst();
    }

private static List<UUID> findYoungerLockedAnarchs(Game game, View javier) {
        int javCap = javier.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> !v.id().equals(javier.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < javCap)
                .map(View::id)
                .toList();
    }

private static List<UUID> findYoungerNeighborVampires(Game game, View jeremy) {
        PlayerView ctrl = game.view().player(jeremy.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        int cap = jeremy.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(jeremy.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .filter(v -> {
                    UUID cid = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return cid != null && !cid.equals(ctrl.id()) && (cid.equals(preyId) || cid.equals(predId));
                })
                .map(View::id)
                .toList();
    }

private static CombatModifier firstStrikeVsWerewolf() {
        return new CombatModifier() {
            @Override
            public boolean hasFirstStrike(Game game, CombatView combat, View source, View striker, View opposing) {
                return source.id().equals(striker.id()) && CryptCardHelpers.isWerewolf(opposing);
            }
        };
    }

private static boolean isCancelWindowGehennaCard(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        return parent.provider().flatMap(View::optionalCard)
                .or(() -> parent.subject().flatMap(View::optionalCard))
                .map(Card::isGehenna)
                .orElse(false);
    }

private static TriggerDefinitionBuilder jackConsumeLocationDiscountTrigger() {
        return TriggerDefinitionBuilder.create("200652:consume_location_discount")
                .name("Jack: Consume Master Location Discount")
                .onCardPlayed()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jack -> {
                    Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                    UUID actingPlayerId = context.actingPlayerId().orElse(null);
                    if (playedCard == null || actingPlayerId == null
                            || !actingPlayerId.equals(jack.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !playedCard.isLocation()
                            || !"Master".equalsIgnoreCase(playedCard.get(Card.TYPE))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(actingPlayerId);
                    if (ctrl != null && ctrl.optionalBoolean(JACK_LOCATION_DISCOUNT, false)) {
                        ctrl.set(JACK_LOCATION_DISCOUNT, (String) null);
                    }
                }));
    }

/**
     * Builds the weapon additional-strike ability of {@code Jack Dawson (ADV)} ({@code 200654}):
     * burn 1 blood to get 1 limited additional strike, only usable to strike with a weapon he used
     * this round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackDawsonAdvWeaponAdditionalStrike() {
        String actionId = "200654:weapon_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jack Dawson (ADV): Burn 1 Blood for 1 Limited Additional Strike with Used Weapon")
                .combat(CombatEffectDefinition.builder("200654:weapon_add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(jackId -> {
                            View jack = game.hasView(jackId) ? game.getView(jackId) : null;
                            UUID usedWeaponId = findWeaponUsedThisRound(combat, jack).orElse(null);
                            if (jack == null
                                    || usedWeaponId == null
                                    || jack.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !combat.canGainLimitedAdditionalStrike(jackId)) {
                                return;
                            }
                            StandardGameActions.payBlood(jack, 1);
                            combat.addLimitedAdditionalStrike(jackId);
                            combat.set(combat.isActingMinion(jackId)
                                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, usedWeaponId);
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .filter(c -> c.canGainLimitedAdditionalStrike(subject.id()))
                                        .flatMap(c -> findWeaponUsedThisRound(c, subject))
                                        .isPresent()));
    }

private static TriggerDefinitionBuilder jackDawsonEnterReadyEquipTrigger() {
        return TriggerDefinitionBuilder.create("200653:enter_ready_arm_equip")
                .name("Jack Dawson: Arm Weapon Equip When Entering Ready From Uncontrolled")
                .onStateCheck()
                .includeUncontrolled()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jack -> {
                    Region r = jack.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        jack.set(JACK_DAWSON_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && !jack.isContested()
                            && jack.optionalBoolean(JACK_DAWSON_WAS_UNCONTROLLED, false)
                            && !jack.optionalBoolean(JACK_DAWSON_EQUIP_HANDLED, false)) {
                        jack.set(JACK_DAWSON_EQUIP_HANDLED, true);
                        jack.set(JACK_DAWSON_EQUIP_READY, true);
                    }
                }));
    }

/**
     * Builds the on-ready weapon equip ability of {@code Jack Dawson} ({@code 200653}): when moved
     * from uncontrolled to ready, controller may equip him with a weapon card from hand (paying
     * normal blood/pool cost).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackDawsonEquipWeaponOnReady() {
        return GameActionDefinitionBuilder.create("200653:equip_weapon_on_ready")
                .name("Jack Dawson: Equip Weapon from Hand on Entering Ready")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(j -> findAffordableWeaponsInHand(av.game(), j))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(JACK_DAWSON_EQUIP_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findAffordableWeaponsInHand(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jack -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(jack.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            if (ctrl == null || def == null) {
                                return;
                            }
                            int bloodCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
                            int poolCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
                            if (jack.optionalInteger(Attributes.BLOOD, 0) < bloodCost || ctrl.pool() < poolCost) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(jack, bloodCost);
                            }
                            if (poolCost > 0) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            weapon.moveTo(Region.READY);
                            jack.attachView(weapon);
                            game.checkContest(weapon);
                            jack.set(JACK_DAWSON_EQUIP_READY, (String) null);
                            game.reconcile();
                        })));
    }

private static TriggerDefinitionBuilder jackDawsonInfluenceOutEquipTrigger() {
        return TriggerDefinitionBuilder.create("200653:influence_out_arm_equip")
                .name("Jack Dawson: Arm Weapon Equip When Influenced Out")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(jack -> {
                            jack.set(JACK_DAWSON_EQUIP_HANDLED, true);
                            jack.set(JACK_DAWSON_EQUIP_READY, true);
                        }));
    }

/**
     * Builds the Master-location pool {@link CostModifier} paired with
     * {@link #jackLockLocationDiscount()} for {@code Jack} ({@code 200652}).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier jackLocationCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.card().isLocation()
                    || !"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                    || !ctx.payingPlayer().optionalBoolean(JACK_LOCATION_DISCOUNT, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the master-phase lock-for-location-discount ability of {@code Jack} ({@code 200652}):
     * lock Jack during controller's master phase to reduce the cost of the next Master: location
     * played this turn by 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackLockLocationDiscount() {
        return GameActionDefinitionBuilder.create("200652:lock_location_discount")
                .name("Jack: Lock to Reduce Next Master Location Cost by 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && subject.id().equals(game.view().activePlayerId())
                        && !game.view().player(subject.id()).optionalBoolean(JACK_LOCATION_DISCOUNT, false))
                .evaluate((game, av) -> av.provider().ifPresent(jack -> {
                    jack.set(Attributes.LOCKED, true);
                    PlayerView ctrl = game.view().player(jack.controllerId());
                    if (ctrl != null) {
                        ctrl.set(JACK_LOCATION_DISCOUNT, true);
                    }
                }));
    }

/**
     * Builds the round-1 unlimited additional strike ability of {@code Jacko} ({@code 200659}):
     * during the first round of each combat, 1 optional additional strike not counting against the
     * additional-strike limit.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackoRound1AdditionalStrike() {
        String actionId = "200659:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jacko: Gain 1 Optional Additional Strike (Not Counting Against Limit) in Round 1")
                .combat(CombatEffectDefinition.builder("200659:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(false)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                            if (!combat.isAdditionalStrikesForbidden(s)) {
                                combat.addAdditionalStrikes(s, 1);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentCombat().map(c -> c.round() == 1).orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(j -> j.markUsedInCombat(actionId)));
    }

/**
     * Builds the {@code +4} controlled capacity bonus of {@code Jacob, The Glitch} ({@code 200661}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect jacobControlledCapacityBonus() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.isInPlay()) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 2;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 4), "Jacob, The Glitch (+4 capacity while controlled)");
            }
        };
    }

/**
     * Builds the predator master-phase hand-discard ability provided by {@code Jacob, The Glitch}
     * ({@code 200661}): Jacob's controller's predator can spend a master phase action and discard
     * a master card from hand to force Jacob's controller to discard their hand and draw back up
     * to hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jacobPredatorHandWipe() {
        return GameActionDefinitionBuilder.create("200661:predator_hand_wipe")
                .name("Jacob, The Glitch: Spend Master Action & Discard Master Card to Force Prey to Redraw Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView pred = av.game().view().player(av.controllerId());
                            return pred == null ? List.of() : pred.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false))
                                    .map(CardView::id)
                                    .toList();
                        })
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !(subject instanceof PlayerView pred)
                            || game.view().phase() != Phase.MASTER
                            || !pred.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || pred.masterActions() < 1) {
                        return false;
                    }
                    PlayerView jacobCtrl = game.view().player(provider.controllerId());
                    if (jacobCtrl == null || jacobCtrl.isOusted()
                            || jacobCtrl.predator() == null
                            || !pred.id().equals(jacobCtrl.predator().id())) {
                        return false;
                    }
                    return pred.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(jacob -> {
                    PlayerView pred = game.view().player(av.controllerId());
                    PlayerView jacobCtrl = game.view().player(jacob.controllerId());
                    UUID discardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (pred == null || jacobCtrl == null || discardId == null || !game.hasView(discardId)) {
                        return;
                    }
                    pred.set(Attributes.MASTER_ACTIONS, Math.max(0, pred.masterActions() - 1));
                    game.getView(discardId).moveTo(Region.ASH_HEAP);
                    pred.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, pred.id());
                    for (CardView card : List.copyOf(jacobCtrl.hand())) {
                        card.moveTo(Region.ASH_HEAP);
                    }
                    jacobCtrl.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, jacobCtrl.id());
                }));
    }

/**
     * Builds the post-combat rematch ability of {@code Jalal Sayad} ({@code 200666}): once each
     * turn after combat ends, burn 1 blood to start a new combat with the opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jalalRematchCombat() {
        String actionId = "200666:rematch_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jalal Sayad: Burn 1 Blood to Start a New Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    UUID oppId = provider.optionalId(JALAL_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    return opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !opp.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jalal -> {
                    UUID oppId = jalal.optionalId(JALAL_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId) || jalal.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || opp.isContested()) {
                        return;
                    }
                    StandardGameActions.payBlood(jalal, 1);
                    jalal.markUsedThisTurn(actionId);
                    jalal.set(JALAL_REMATCH_TARGET, (UUID) null);
                    CombatView.createStandalone(game, jalal.id(), opp.id());
                }));
    }

private static TriggerDefinitionBuilder jalalRematchTrigger() {
        return CryptCardHelpers.readyRematchTargetTrigger("200666", "Jalal Sayad", JALAL_REMATCH_TARGET);
    }

/**
     * Builds the once-per-combat optional press combat effect of {@code Jalan-Aajav}
     * ({@code 200667}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder jalanOptionalPress() {
        return CombatEffectDefinition.builder("200667:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200667:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the Gehenna cancellation ability of {@code Jan Pieterzoon (ADV)} ({@code 200670}):
     * burn 3 blood to cancel a Gehenna card as it is played.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder janPieterzoonAdvCancelGehenna() {
        return GameActionDefinitionBuilder.create("200670:cancel_gehenna")
                .name("Jan Pieterzoon (ADV): Burn 3 Blood to Cancel Gehenna Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 3
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inWindow(GameWindow.CANCEL_WINDOW).test(game, subject)
                        && hasPriority().test(game, subject)
                        && isCancelWindowGehennaCard(game))
                .evaluate((game, av) -> av.provider().ifPresent(jan -> {
                    if (jan.optionalInteger(Attributes.BLOOD, 0) < 3) {
                        return;
                    }
                    StandardGameActions.payBlood(jan, 3);
                    av.cancelParent();
                }));
    }

private static ReferendumModifier janPieterzoonAdvMergedGehennaVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || !minion.optionalBoolean(Attributes.MERGED, false)) {
                    return 0;
                }
                Sect sect = minion.enumValue(Attributes.SECT, Sect.class, null).value();
                if ((sect == Sect.INDEPENDENT || sect == Sect.ANARCH)
                        && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalCard().map(Card::isGehenna).orElse(false))) {
                    return 3;
                }
                return 0;
            }
        };
    }

/**
     * Builds the unlock-phase predator hand/ash-heap swap ability of {@code Jara Drory}
     * ({@code 200677}): during your unlock phase, look at 1 card at random from your predator's
     * hand and burn 1 blood to exchange it with a chosen card from your predator's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jaraUnlockSwapPredatorCard() {
        String actionId = "200677:unlock_swap_predator";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jara Drory: Burn 1 Blood to Exchange Random Card in Predator's Hand with Predator's Ash Heap")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(j -> findPredatorAshHeapCards(av.game(), j.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                    return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())
                            && !pred.hand().isEmpty() && !pred.ashHeap().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jara -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ashCard -> {
                            PlayerView ctrl = game.view().player(jara.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            if (pred == null || pred.hand().isEmpty() || jara.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            List<CardView> predHand = pred.hand();
                            UUID forcedId = jara.optionalId(JARA_FORCED_HAND_CARD).orElse(null);
                            CardView handCard = predHand.stream()
                                    .filter(c -> forcedId != null && forcedId.equals(c.id()))
                                    .findFirst()
                                    .orElseGet(() -> predHand.get(ThreadLocalRandom.current().nextInt(predHand.size())));
                            StandardGameActions.payBlood(jara, 1);
                            jara.markUsedThisTurn(actionId);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, pred.hand().size());
                            ashCard.moveTo(Region.HAND);
                            pred.reconcile();
                        })));
    }

/**
     * Builds the Sabbat-damaging directed action of {@code Jaroslav Pascek} ({@code 200678}):
     * inflict 1 damage on each of your prey's Sabbat vampires.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jaroslavDamagePreySabbat() {
        String actionId = "200678:damage_prey_sabbat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jaroslav Pascek: Inflict 1 Damage on Each of Your Prey's Sabbat Vampires")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetPlayerId().ifPresent(preyId ->
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> CardRequirements.isVampire().test(game, v))
                                        .filter(v -> CardRequirements.hasSect(Sect.SABBAT).test(game, v))
                                        .toList()
                                        .forEach(sab -> CryptCardHelpers.applyOneDamageToMinion(game, sab)))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
                                return List.<UUID>of();
                            }
                            return List.of(ctrl.prey().id());
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                        }));
    }

private static TriggerDefinitionBuilder jasonBlockerBurnTrigger() {
        return TriggerDefinitionBuilder.create("200679:post_combat_blocker_burn")
                .name("Jason, The World's Voice: Blocking Vampire Burns 1 Blood After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jason -> {
                    View opp = CryptCardHelpers.opposingCombatant(game, jason, context);
                    if (opp == null) {
                        return;
                    }
                    UUID recordedBlocker = jason.optionalId(JASON_BLOCKER_TO_BURN).orElse(null);
                    if (recordedBlocker != null && recordedBlocker.equals(opp.id())) {
                        jason.set(JASON_BLOCKER_TO_BURN, (UUID) null);
                        if (opp.isInPlay()
                                && CardRequirements.isVampire().test(game, opp)
                                && opp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            StandardGameActions.payBlood(opp, 1);
                        }
                    }
                }));
    }

/**
     * Builds the once-per-action bleed boost of {@code Jason, The World's Voice} ({@code 200679}):
     * during a bleed action he performs before resolution, burn 1 blood for {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jasonBurnBloodForBleed() {
        return GameActionDefinitionBuilder.create("200679:burn_for_bleed")
                .name("Jason, The World's Voice: Burn 1 Blood for +1 Bleed (Once Per Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED
                            && !action.id().toString().equals(provider.optionalString(JASON_BLEED_ACTION_ID).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(jason -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (jason.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(jason, 1);
                                jason.set(JASON_BLEED_ACTION_ID, action.id().toString());
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

private static TriggerDefinitionBuilder jasonRecordBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200679:record_vampire_blocker")
                .name("Jason: Record Blocking Vampire for Post-Combat Blood Burn")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(jason -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && jason.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)) {
                                jason.set(JASON_BLOCKER_TO_BURN, blocker.id());
                            }
                        }));
    }

/**
     * Builds the minion-phase unlock ability of {@code Javier Montoya (ADV)} ({@code 200681}):
     * burn 1 blood during controller's minion phase to unlock a younger ready Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder javierAdvUnlockYoungerAnarch() {
        return GameActionDefinitionBuilder.create("200681:unlock_younger_anarch")
                .name("Javier Montoya (ADV): Burn 1 Blood to Unlock a Younger Ready Anarch")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View javier = av.provider().orElse(null);
                            if (javier == null) {
                                return List.of();
                            }
                            return findYoungerLockedAnarchs(av.game(), javier);
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && subject.id().equals(game.view().activePlayerId())
                        && !findYoungerLockedAnarchs(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(javier -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || javier.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(javier, 1);
                    target.set(Attributes.LOCKED, false);
                }));
    }

/**
     * Builds the directed steal-equipment action of {@code Jayakumar} ({@code 200682}): steal an
     * equipment as a Ⓓ action that costs 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jayakumarStealEquipmentAction() {
        String actionId = "200682:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jayakumar: Steal an Equipment (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View target = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || target == null) {
                                return;
                            }
                            StandardGameActions.payBlood(actor, 2);
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            target.set(Attributes.ATTACHED_TO, actor.id());
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> v.optionalCard().map(CryptCardHelpers::isEquipmentCard).orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalCard().map(CryptCardHelpers::isEquipmentCard).orElse(false))));
    }

/**
     * Builds the action of {@code Jazz Wentworth} ({@code 200684}): if The Edge is not controlled,
     * take a +1 stealth action to gain control of The Edge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jazzTakeEdgeAction() {
        return GameActionDefinitionBuilder.create("200684:take_edge")
                .name("Jazz Wentworth: Gain Control of The Edge (+1 Stealth)")
                .action(ActionDefinition.builder("200684:take_edge")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (game.view().optionalId(Attributes.EDGE_HOLDER).isEmpty()) {
                                game.view().set(Attributes.EDGE_HOLDER, action.actingPlayerId());
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, s) -> game != null && game.view().optionalId(Attributes.EDGE_HOLDER).isEmpty()));
    }

/**
     * Builds the once-per-round combat aggravated hand-strike ability of {@code Jean Lisle}
     * ({@code 200685}): burn 1 blood to make hand strikes aggravated for that round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jeanLisleAggHand() {
        String actionId = "200685:agg_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jean Lisle: Burn 1 Blood for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder(actionId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .variableBloodCost((game, av) -> 1)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                || c.step() == CombatStep.DETERMINE_RANGE
                                                || c.step() == CombatStep.BEFORE_STRIKES
                                                || c.step() == CombatStep.CHOOSE_STRIKES
                                                || c.step() == CombatStep.RESOLVE_STRIKES)
                                        .filter(c -> !(c.id() + ":" + c.round()).equals(
                                                subject.optionalString("usedRound:" + actionId).orElse(null)))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(c -> vamp.set("usedRound:" + actionId, c.id() + ":" + c.round()))));
    }

/**
     * Builds the enter-combat action of {@code Jeremy MacNeil (ADV)} ({@code 200694}): enter
     * combat with a younger vampire controlled by your predator or prey as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jeremyMacNeilEnterCombat() {
        String actionId = "200694:enter_combat_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jeremy MacNeil (ADV): Enter Combat with a Younger Predator or Prey Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(jeremy -> findYoungerNeighborVampires(av.game(), jeremy))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findYoungerNeighborVampires(game, actor).isEmpty()));
    }

/**
     * Builds the master-phase blood-transfer ability of {@code Jerry} ({@code 200697}): move 1
     * blood (repeatable for any amount) from one controlled ready Chicago Circle Blood Brother to
     * another controlled ready Chicago Circle Blood Brother.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jerryChicagoCircleMoveBlood() {
        return GameActionDefinitionBuilder.create("200697:circle_move_blood")
                .name("Jerry (Chicago Circle): Move 1 Blood Between Chicago Circle Blood Brothers")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Chicago Circle Blood Brother to move 1 blood from")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View jerry = av.provider().orElse(null);
                            if (jerry == null) {
                                return List.of();
                            }
                            return findChicagoCircleMembers(av.game(), jerry.controllerId()).stream()
                                    .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(JERRY_RECIPIENT_MINION)
                        .description("Choose a Chicago Circle Blood Brother to receive 1 blood")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View jerry = av.provider().orElse(null);
                            if (jerry == null) {
                                return List.of();
                            }
                            UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            return findChicagoCircleMembers(av.game(), jerry.controllerId()).stream()
                                    .filter(v -> !v.id().equals(srcId))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    List<View> circle = findChicagoCircleMembers(game, provider.controllerId());
                    return circle.size() >= 2
                            && circle.stream().anyMatch(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1);
                })
                .evaluate((game, av) -> {
                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    UUID dstId = av.optionalId(JERRY_RECIPIENT_MINION).orElse(null);
                    if (srcId == null || dstId == null || srcId.equals(dstId)
                            || !game.hasView(srcId) || !game.hasView(dstId)) {
                        return;
                    }
                    View src = game.getView(srcId);
                    View dst = game.getView(dstId);
                    if (src.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(src, 1);
                        StandardGameActions.gainBloodCapped(dst, 1);
                    }
                });
    }

private static TriggerDefinitionBuilder jesseMenksGehennaUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200698:gehenna_unlock")
                .name("Jesse Menks: Unlock When Controller Plays Gehenna Card")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(jesse -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            UUID actingPlayerId = context.actingPlayerId().orElse(null);
                            if (playedCard != null && playedCard.isGehenna()
                                    && actingPlayerId != null
                                    && actingPlayerId.equals(jesse.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                jesse.set(Attributes.LOCKED, false);
                            }
                        }));
    }

private static TriggerDefinitionBuilder jimmyDunnBurnOlderCopyTrigger() {
        return TriggerDefinitionBuilder.create("200705:burn_older_copy")
                .name("Jimmy Dunn: Burn Older Copy Instead of Contesting")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(jimmy -> {
                            int seq = jimmy.optionalInteger(JIMMY_DUNN_ENTER_SEQ, 0);
                            if (seq == 0) {
                                seq = game.view().optionalInteger(JIMMY_DUNN_ENTER_SEQ, 0) + 1;
                                game.view().set(JIMMY_DUNN_ENTER_SEQ, seq);
                                jimmy.set(JIMMY_DUNN_ENTER_SEQ, seq);
                            }
                            final int currentSeq = seq;
                            game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.id().equals(jimmy.id()))
                                    .filter(v -> "200705".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> {
                                        int otherSeq = v.optionalInteger(JIMMY_DUNN_ENTER_SEQ, 0);
                                        return otherSeq > 0 && otherSeq < currentSeq;
                                    })
                                    .toList()
                                    .forEach(older -> older.burn(Region.ASH_HEAP));
                        }));
    }

/**
     * Builds the round-1 limited additional strike ability of {@code Joaquin Murietta}
     * ({@code 200708}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder joaquinRound1AdditionalStrike() {
        String actionId = "200708:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Joaquin Murietta: Gain 1 Optional Additional Strike (Limited) in Round 1")
                .combat(CombatEffectDefinition.builder("200708:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentCombat().map(c -> c.round() == 1).orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(j -> j.markUsedInCombat(actionId)));
    }

private static ActionModifier joaquinaEquipStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && (action.actionKind() == ActionKind.EQUIP
                                || action.sourceCard().flatMap(View::optionalCard)
                                        .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                        ? 1
                        : 0;
            }
        };
    }

private static ActionModifier johannForbiddenCards() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return action.targetMinion()
                        .filter(t -> t.id().equals(source.id()))
                        .isPresent()
                        && action.optionalCardId()
                                .map(JOHANN_FORBIDDEN_CARDS::contains)
                                .orElse(false)
                        ? Optional.of("This card cannot target Johann Matheson")
                        : Optional.empty();
            }
        };
    }

private static TriggerDefinitionBuilder johannMathesonForbiddenAttachmentsTrigger() {
        return TriggerDefinitionBuilder.create("200712:burn_forbidden_attachments")
                .name("Johann Matheson: Burn Ecstasy, The Jones, and XTC-Laced Blood")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(johann -> {
                            for (View att : List.copyOf(johann.attachedViews())) {
                                if (att.isInPlay() && att.optionalString(Attributes.CARD_ID)
                                        .map(JOHANN_FORBIDDEN_CARDS::contains)
                                        .orElse(false)) {
                                    johann.detachView(att);
                                    att.burn(Region.ASH_HEAP);
                                }
                            }
                        }));
    }

/**
     * Builds the unlock-phase pool-burn ability of {@code John Paleologus} ({@code 200716}): if
     * ready during your unlock phase, burn 2 blood to burn 1 pool from your prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder johnPaleologusUnlockBurnPreyPool() {
        String actionId = "200716:unlock_burn_prey_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("John Paleologus: Burn 2 Blood to Burn 1 Pool from Prey")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(john -> {
                    if (john.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                        StandardGameActions.payBlood(john, 2);
                        john.markUsedThisTurn(actionId);
                        PlayerView ctrl = game.view().player(john.controllerId());
                        PlayerView prey = ctrl != null ? ctrl.prey() : null;
                        if (prey != null) {
                            StandardGameActions.payPool(game, prey, 1);
                        }
                    }
                }));
    }

private static TriggerDefinitionBuilder josephDiGiaccomoLocationUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200722:master_location_unlock")
                .name("Joseph DiGiaccomo: Unlock When Master Location Enters Play")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(joseph -> {
                            List<View> newMasterLocations = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.optionalBoolean(LOCATION_ENTERED_TRACKED, false))
                                    .filter(v -> v.optionalCard()
                                            .map(c -> c.isLocation() && "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false))
                                    .toList();
                            if (!newMasterLocations.isEmpty()) {
                                for (View loc : newMasterLocations) {
                                    loc.set(LOCATION_ENTERED_TRACKED, true);
                                }
                                joseph.set(Attributes.LOCKED, false);
                            }
                        }));
    }

/**
     * Builds the polling-step vote ability of {@code Joseph O'Grady} ({@code 200724}): once per
     * referendum, burn 1 blood for {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder josephPollingVote() {
        return CryptCardHelpers.pollingBurnBloodForVote(
                "200724:polling_vote",
                "Joseph O'Grady: Burn 1 Blood for +1 Vote (Once Per Referendum)",
                JOSEPH_USED_REF,
                false);
    }

/**
     * Builds the torpor-steal action of {@code Josette} ({@code 200725}): Ⓓ action costing 2 blood
     * to take control of a vampire in torpor (stays in torpor).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder josetteStealTorporVampire() {
        return GameActionDefinitionBuilder.create("200725:steal_torpor")
                .name("Josette: Steal a Vampire in Torpor (2 Blood)")
                .action(ActionDefinition.builder("200725:steal_torpor")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 2));
                            action.targetMinion().ifPresent(target -> {
                                target.set(Attributes.CONTROLLER, action.actingPlayerId());
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, subject) -> subject != null && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && isVampire().test(game, v)
                                        && !subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

/**
     * Builds the ally/retainer cost discount of {@code Joshua Tarnopolski} ({@code 200726}):
     * allies and retainers cost Joshua 1 less pool or blood to recruit or employ.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier joshuaAllyRetainerDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200726".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            if (!card.isAlly() && !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the conditional {@code +2} strength bonus of {@code Joshua Tarnopolski}
     * ({@code 200726}) in combat with a Sabbat vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect joshuaSabbatStrengthBonus() {
        return CryptCardHelpers.conditionalCombatStrength(
                2,
                "Joshua Tarnopolski (+2 strength vs Sabbat vampire)",
                (game, combat, host, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.hasSect(Sect.SABBAT).test(game, opp));
    }

/**
     * Builds the once-per-combat long-range dodge + limited additional strike ability of
     * {@code Juggler} ({@code 200733}): if range is long, burn 1 blood to strike: dodge and gain a
     * limited additional strike.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jugglerLongRangeDodgeAndStrike() {
        return GameActionDefinitionBuilder.create("200733:long_dodge_add_strike")
                .name("Juggler: Burn 1 Blood at Long Range to Strike: Dodge + Limited Additional Strike")
                .combat(CombatEffectDefinition.builder("200733:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200733:dodge", StrikeKind.DODGE)
                                .allowedRanges(CombatRange.LONG)
                                .build())
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(juggler -> {
                                    if (juggler.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(juggler, 1);
                                        juggler.set(JUGGLER_DODGE_USED_COMBAT, combat.id().toString());
                                        combat.addLimitedAdditionalStrike(juggler.id());
                                    }
                                })))
                .assignable(isVampire())
                .usable((game, subject) -> {
                    if (subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.isCombatant(subject.id())
                            && combat.range() == CombatRange.LONG
                            && (combat.step() == CombatStep.BEFORE_STRIKES
                                    || combat.step() == CombatStep.CHOOSE_STRIKES)
                            && !combat.id().toString().equals(
                                    subject.optionalString(JUGGLER_DODGE_USED_COMBAT).orElse(null));
                });
    }

/**
     * Builds the once-per-combat maneuver combat effect of {@code Juggler} ({@code 200733}): burn
     * 1 blood to get an optional maneuver.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder jugglerManeuverCombatEffect() {
        return CombatEffectDefinition.builder("200733:combat")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("200733:maneuver")
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build());
    }

/**
     * Builds the bleed-any-Methuselah directed action of {@code Julia Prima} ({@code 200734}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder juliaBleedAnyMethuselahAction() {
        String actionId = "200734:bleed_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Julia Prima: Bleed Any Methuselah")
                .action(ActionDefinition.builder(actionId)
                        .bleed()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View julia = av.subject().orElse(null);
                            if (julia == null) {
                                return List.of();
                            }
                            UUID ctrlId = julia.controllerId();
                            return av.game().view().players().stream()
                                    .filter(p -> !p.isOusted() && !p.id().equals(ctrlId))
                                    .map(PlayerView::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.controllerId()))));
    }

/**
     * Builds the innate once-per-combat optional press of {@code Julian Sanders} ({@code 200735}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder julianOncePerCombatPress() {
        return CombatEffectDefinition.builder("200735:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200735:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the repeatable intercept ability of {@code Julio Martinez} ({@code 200736}): burn 1
     * blood to get {@code +1} intercept when attempting to block a Camarilla vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder julioBurnBloodForInterceptVsCamarilla() {
        return GameActionDefinitionBuilder.create("200736:burn_for_intercept")
                .name("Julio Martinez: Burn 1 Blood for +1 Intercept Blocking Camarilla Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            || action.stealth() <= action.intercept()) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(julio -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (julio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(julio, 1);
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            }
                        })));
    }

private static TriggerDefinitionBuilder juliusBurnInTorporTrigger() {
        return TriggerDefinitionBuilder.create("200737:burn_in_torpor")
                .name("Julius: Burn If in Torpor")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        .ifPresent(julius -> julius.burn(Region.ASH_HEAP)));
    }

private static ActionModifier justineSkipBlockLockSmallVampire() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                return source.id().equals(blocker.id())
                        && action.actingMinion()
                                .filter(actor -> CardRequirements.isVampire().test(game, actor))
                                .map(actor -> actor.integerValue(Attributes.CAPACITY, 0).value() < 4)
                                .orElse(false);
            }
        };
    }

private static CombatModifier longRangeRangedWeaponDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && combat != null
                        && combat.range() == CombatRange.LONG
                        && weapon.weaponType() == WeaponDefinition.WeaponType.RANGED
                        ? delta
                        : 0;
            }
        };
    }

/**
     * Builds a {@code [MERGED]} city {@link AttributeEffect} setting {@link Attributes#CITY} to
     * {@code city} when the vampire is merged and uncontested.
     *
     * @param city city name
     * @param desc descriptive reason label
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect mergedCityEffect(String city, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of("")).alter(city, desc);
            }
        };
    }

private static ActionModifier ozzyDieRollModifier() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int roll = actingMinion.optionalInteger(OZZY_DIE_RESULT, 0);
                return (roll == 5 || roll == 6) ? -1 : 0;
            }

            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int roll = actingMinion.optionalInteger(OZZY_DIE_RESULT, 0);
                return (roll == 1 || roll == 2) ? 1 : 0;
            }
        };
    }

/**
     * Builds the conditional {@code +1} strength effect of {@code J. Oswald "Ozzy" Hyde-White}
     * ({@code 200651}), active when his unlock d6 roll is 5 or 6.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect ozzyRollStrengthBonus() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                int roll = host.optionalInteger(OZZY_DIE_RESULT, 0);
                if (roll != 5 && roll != 6) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Ozzy Hyde-White (roll 5-6: +1 strength)");
            }
        };
    }

private static ActionModifier selfBlockAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) ? cost : 0;
            }
        };
    }

private static AttributeEffect strengthVsAllyOrCamarillaVampire(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs ally or Camarilla vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && (CardRequirements.isAlly().test(game, opp)
                                || (CardRequirements.isVampire().test(game, opp)
                                        && CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp))));
    }
}
