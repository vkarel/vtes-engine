package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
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
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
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
import static net.vekn.vtes.cards.CardRequirements.canPayConviction;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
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
                        .disciplines("def jud")
                        .combatEffect(jackHannibalRound1Maneuver()));

        add(cards, CardBuilder.create("200653")
                        .name("Jack Dawson (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel nec qui thn FOR OBF")
                        .trigger(jackDawsonEnterReadyEquipTrigger())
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
                        .gameAction(jackDawsonAdvWeaponAdditionalStrike()));

        add(cards, CardBuilder.create("200655")
                        .name("Jack Drake (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("pre tha CEL POT")
                        .strength(2)
                        .providedGameAction(jackDrakeBecomeAnarch()));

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
                        .disciplines("ani tha PRO")
                        .actionModifier(jacobFermorWerewolfBleedBonus())
                        .combatEffect(jacobFermorOptionalPress()));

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
                        .strength(2)
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200664", "Jacques Molay: Enter Combat with Ally or Younger Vampire", 0, 0,
                                (actor, target) -> isAlly().test(actor.game(), target)
                                        || (isVampire().test(actor.game(), target)
                                                && target.integerValue(Attributes.CAPACITY, 0).value()
                                                        < actor.integerValue(Attributes.CAPACITY, 0).value()))));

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
                        .disciplines("pot")
                        .trigger(jaggedyAndyTorporDiscardTrigger()));

        add(cards, CardBuilder.create("200666")
                        .name("Jalal Sayad (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot CEL QUI")
                        .bloodCursed()
                        .gameAction(jalalRematchCombat()));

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
                        .disciplines("ani aus pro VIC")
                        .costModifier(janeSimsNonCombatBloodSurcharge()));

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
                        .disciplines("for ANI PRO")
                        .providedGameAction(CryptCardHelpers.preStrikeAggravatedHandAction(
                                "200673:agg_hand",
                                "Janey Pickman: Burn 1 Blood for Aggravated Hand Strikes This Round")));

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
                        .bleed(2)
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("200675", "pot", false)));

        add(cards, CardBuilder.create("200676")
                        .name("Janni (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel for obf qui")
                        .bloodCursed()
                        .combatModifier(janniWeaponDamageBonus())
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "200676", "Janni: Enter Combat with a Ministry", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && CardRequirements.hasClan("Ministry").test(actor.game(), target))));

        add(cards, CardBuilder.create("200677")
                        .name("Jara Drory (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot ANI OBF")
                        .providedGameAction(jaraUnlockLookPredatorCard())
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
                        .bleed(2)
                        .referendumModifier(jasonNewberryBloodHuntVotes()));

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
                        .trigger(jasonClearBlockerOnActionEndTrigger())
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
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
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
                        .gameAction(jayakumarStealEquipmentAction()));

        add(cards, CardBuilder.create("200683")
                        .name("Jayne Jonestown (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("PRE")
                        .redList()
                        .actionModifier(jayneStealthModifier())
                        .providedGameAction(jayneMoveSocietyOfLeopold()));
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
                        .providedGameAction(CryptCardHelpers.preStrikeAggravatedHandAction(
                                "200685:agg_hand",
                                "Jean Lisle: Burn 1 Blood for Aggravated Hand Strikes This Round")));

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
                        .sterile()
                        .costModifier(jennaCrossBloodSurcharge()));

        add(cards, CardBuilder.create("200689")
                        .name("Jennie \"Cassie247\" Orne (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(5)
                        .group(4)
                        .disciplines("inn jud viz")
                        .providedGameAction(jennieRecoverImbuedAction()));

        add(cards, CardBuilder.create("200690")
                        .name("Jennifer \"Flame61\" Vidisania (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("ven viz")
                        .bleed(2)
                        .stealth(-1)
                        .costModifier(jenniferWeaponCostDiscount()));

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
                                        .resolveAction((game, action) -> {
                                            action.actingMinion().markUsedThisTurn("200696:bleed");
                                            StandardGameActions.resolveBleedAction(game, action);
                                        }))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isContested()
                                                && !subject.isUsedThisTurn("200696:bleed")
                                                && !subject.isUsedThisTurn("bleed_action")))));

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
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel chi AUS POT PRE")
                        .advanced()
                        .attributeEffect(jeremyMacNeilAdvMergedSect())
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
                        .providedGameAction(CryptCardHelpers.jeremyTalbotUnlockBloodAction()));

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
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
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
                        .disciplines("ani for pro")
                        .referendumModifier(jezebelleDeclarePrinceVote()));

        add(cards, CardBuilder.create("200703")
                        .name("Jibade el-Bahrawi (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE")
                        .actionModifier(jibadeRecruitEmployPutInPlayStealth())
                        .costModifier(CryptCardHelpers.allyRetainerCostDiscount(1)));

        add(cards, CardBuilder.create("200704")
                        .name("Jibade el-Bahrawi (G4 ADV)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus CEL DEM FOR PRE")
                        .advanced()
                        .providedGameAction(jibadeAdvPreventAllyOrRetainerDamage()));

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
                        .strength(2)
                        .combatEffect(joeBootHillWerewolfManeuver())
                        .gameAction(joeBootHillEnterCombatWerewolf()));

        add(cards, CardBuilder.create("200711")
                        .name("Johan Wrede (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha")
                        .providedGameAction(johanWredeOlderVampireReduceBleed()));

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
                        .disciplines("jud ven")
                        .gameAction(johnCop90EnterCombatMonster()));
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
                        .stealth(1)
                        .providedGameAction(josefDiscardPhaseRandomDiscard()));

        add(cards, CardBuilder.create("200721")
                        .name("Joseph Cambridge (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("ani dom obf POT")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200722")
                        .name("Joseph DiGiaccomo (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom for PRE"));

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
                        .costModifier(CryptCardHelpers.allyRetainerCostDiscount(1))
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
                        .disciplines("for pot ABO ANI")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, true, false, "Ministry")));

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
                        .trigger(juliusBurnOnEnterTorporTrigger())
                        .trigger(juliusBurnInTorporTrigger()));

        add(cards, CardBuilder.create("200738")
                        .name("Juniper (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani dom pre FOR")
                        .gameAction(juniperStealNeighborAlly()));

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
    public static final String JACK_DAWSON_EQUIP_HANDLED = "jackDawsonEquipHandled";

/** Boolean flag indicating {@code Jack Dawson} ({@code 200653}) may currently equip a weapon from hand after entering ready. */
    public static final String JACK_DAWSON_EQUIP_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackDawsonEquipReady");

/** Boolean flag tracking that {@code Jack Dawson} ({@code 200653}) was observed in the uncontrolled region. */
    private static final String JACK_DAWSON_WAS_UNCONTROLLED = "jackDawsonWasUncontrolled";

/** Player boolean flag granting a 1-pool Master location discount from locking {@code Jack} ({@code 200652}). */
    private static final String JACK_LOCATION_DISCOUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackLocationDiscount");

/** Optional deterministic test override storing the chosen predator hand card UUID for {@code Jara Drory} ({@code 200677}). */
    public static final String JARA_FORCED_HAND_CARD = "jaraForcedHandCard";

/** Serialized vampire attribute storing the action UUID in which Jason used his +1 bleed ability. */
    private static final String JASON_BLEED_ACTION_ID = "jasonBleedActionId";

/** Serialized vampire attribute storing the blocking vampire UUID to burn 1 blood after Jason's combat. */
    private static final String JASON_BLOCKER_TO_BURN = "jasonBlockerToBurn";

/** Argument key storing the recipient Blood Brother UUID for {@code Jerry} ({@code 200697}). */
    public static final String JERRY_RECIPIENT_MINION = "jerryRecipientMinion";

/** Monotonic enter-play sequence attribute used to identify the older {@code Jimmy Dunn} ({@code 200705}) to burn instead of contesting. */
    public static final String JIMMY_DUNN_ENTER_SEQ = "jimmyDunnEnterSeq";

/** Game-level monotonic sequence counter for {@code Jimmy Dunn} ({@code 200705}) play entries. */
    public static final String JIMMY_DUNN_SEQ_COUNTER = "jimmyDunnSeqCounter";

private static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

private static final String JOSEPH_USED_REF = "usedRef:200724";

private static final String JUGGLER_DODGE_USED_COMBAT = "jugglerDodgeUsedCombat";

/** Serialized boolean attribute marking a master location as already seen for {@code Joseph DiGiaccomo}. */
    public static final String LOCATION_ENTERED_TRACKED = "locationEnteredTracked";

/** Serialized vampire attribute storing Ozzy's current unlock d6 result (1..6), cleared at controller's next unlock phase. */
    public static final String OZZY_DIE_RESULT = MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER.key("ozzyDieResult");

    private static List<UUID> findAffordableWeaponsInHand(Game game, View jack) {
        PlayerView ctrl = game.view().player(jack.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int blood = jack.optionalInteger(Attributes.BLOOD, 0);
        int pool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    if (card.weaponDefinition().isEmpty()) {
                        return false;
                    }
                    // Verify weapon equip assignability/requirements on Jack (clan, sect, discipline, etc.)
                    List<net.vekn.vtes.effects.definitions.GameActionDefinition> actions = card.gameActions(game).toList();
                    boolean assignable = actions.isEmpty() || actions.stream()
                            .anyMatch(a -> a.type() == GameActionType.ACTION && a.isAssignable(game, jack));
                    if (!assignable) {
                        return false;
                    }
                    CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(
                            new CostModifier.CostContext(
                                    game,
                                    card,
                                    c,
                                    GameActionType.ACTION,
                                    jack,
                                    ctrl,
                                    null,
                                    CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST),
                                    CardCostCalculator.parsePrintedCost(card, Card.POOL_COST),
                                    0,
                                    0));
                    return cost.bloodCost() <= blood && cost.poolCost() <= pool;
                }).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<View> findChicagoCircleMembers(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Blood Brother").test(game, v))
                .filter(v -> CryptCardHelpers.isSubtype(v, "Chicago"))
                .toList();
    }

    private static List<UUID> findPredatorAshHeapCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView pred = ctrl != null ? ctrl.predator() : null;
        if (pred == null || pred.isOusted() || pred.id().equals(ctrlId)) {
            return List.of();
        }
        return pred.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(CardView::id)
                .toList();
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
        if (parent == null || parent.state() == GameActionState.CANCELLED) {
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
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && !findAffordableWeaponsInHand(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jack -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(jack.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            if (ctrl == null || def == null
                                    || !findAffordableWeaponsInHand(game, jack).contains(weapon.id())) {
                                return;
                            }
                            CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(
                                    new CostModifier.CostContext(
                                            game,
                                            def,
                                            weapon,
                                            GameActionType.ACTION,
                                            jack,
                                            ctrl,
                                            null,
                                            CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST),
                                            CardCostCalculator.parsePrintedCost(def, Card.POOL_COST),
                                            0,
                                            0));
                            int bloodCost = cost.bloodCost();
                            int poolCost = cost.poolCost();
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
                            ctrl.reconcile();
                            game.reconcile();
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        })));
    }

/**
     * Builds the Master-location pool {@link CostModifier} paired with
     * {@link #jackLockLocationDiscount()} for {@code Jack} ({@code 200652}).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier jackLocationCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || source.isContested() || ctx == null || ctx.card() == null
                        || ctx.payingPlayer() == null
                        || !ctx.payingPlayer().id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (!ctx.card().isLocation()
                        || !"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                        || !ctx.payingPlayer().optionalBoolean(JACK_LOCATION_DISCOUNT, false)) {
                    return CostDelta.ZERO;
                }
                return CostDelta.pool(-1);
            }
        };
    }

/**
     * Builds the master-phase lock-for-location-discount ability of {@code Jack} ({@code 200652}):
     * lock Jack (even in torpor per {@code [LSJ 20011022]}) during controller's master phase to
     * reduce the cost of the next Master: location played this turn by 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackLockLocationDiscount() {
        return GameActionDefinitionBuilder.create("200652:lock_location_discount")
                .name("Jack: Lock to Reduce Next Master Location Cost by 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Region r = provider.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r != Region.READY && r != Region.TORPOR) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && !ctrl.optionalBoolean(JACK_LOCATION_DISCOUNT, false);
                })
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
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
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
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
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
                    if (pred == null || jacobCtrl == null || discardId == null || !game.hasView(discardId)
                            || pred.masterActions() < 1) {
                        return;
                    }
                    View discarded = game.getView(discardId);
                    if (discarded.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !discarded.optionalCard()
                                    .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false)) {
                        return;
                    }
                    pred.set(Attributes.MASTER_ACTIONS, Math.max(0, pred.masterActions() - 1));
                    discarded.moveTo(Region.ASH_HEAP);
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
     * Builds the end-of-combat rematch ability of {@code Jalal Sayad} ({@code 200666}): once each
     * turn at {@link CombatStep#END_OF_COMBAT}, burn 1 blood to start a new combat with the
     * opposing minion via {@link StandardGameActions#queueNextCombatFromEndOfCombat} (obeying
     * {@code [LSJ 19980109]} and {@code [RTR 20020501]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jalalRematchCombat() {
        String actionId = "200666:rematch_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jalal Sayad: Burn 1 Blood to Start a New Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        canPayBlood(1),
                        StandardGameActions::canQueueCombatAtEndOfCombat,
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(jalal -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || jalal.isUsedThisTurn(actionId)
                            || jalal.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !StandardGameActions.canQueueCombatAtEndOfCombat(game, jalal)) {
                        return;
                    }
                    StandardGameActions.payBlood(jalal, 1);
                    jalal.markUsedThisTurn(actionId);
                    StandardGameActions.queueNextCombatFromEndOfCombat(game, combat);
                }));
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
    /**
     * Step 1 of {@code Jara Drory} ({@code 200677}): free unlock-phase action to look at 1 random
     * card from controller's predator's hand, privately revealing it to controller and arming
     * {@link #jaraUnlockSwapPredatorCard()}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jaraUnlockLookPredatorCard() {
        String actionId = "200677:unlock_look_predator";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jara Drory: Look at 1 Random Card in Predator's Hand")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                    return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())
                            && !pred.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jara -> {
                    PlayerView ctrl = game.view().player(jara.controllerId());
                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                    if (pred == null || pred.hand().isEmpty() || jara.isUsedThisTurn(actionId)) {
                        return;
                    }
                    List<CardView> predHand = pred.hand();
                    UUID forcedId = jara.optionalId(JARA_FORCED_HAND_CARD).orElse(null);
                    CardView handCard = predHand.stream()
                            .filter(c -> forcedId != null && forcedId.equals(c.id()))
                            .findFirst()
                            .orElseGet(() -> predHand.get(ThreadLocalRandom.current().nextInt(predHand.size())));
                    jara.set(JARA_FORCED_HAND_CARD, (UUID) null);
                    jara.markUsedThisTurn(actionId);
                    jara.set(Attributes.JARA_PEEKED_CARD, handCard.id());
                    handCard.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                }));
    }

    /**
     * Step 2 of {@code Jara Drory} ({@code 200677}): optional unlock-phase action after looking at
     * a random card in predator's hand to burn 1 blood and exchange that peeked card with a
     * non-crypt card in predator's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jaraUnlockSwapPredatorCard() {
        String actionId = "200677:unlock_swap_predator";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jara Drory: Burn 1 Blood to Exchange Peeked Predator Hand Card with Predator's Ash Heap")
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
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID peekedId = provider.optionalId(Attributes.JARA_PEEKED_CARD).orElse(null);
                    if (peekedId == null || !game.hasView(peekedId)) {
                        return false;
                    }
                    View peeked = game.getView(peekedId);
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                    return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())
                            && peeked.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && pred.id().equals(peeked.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !findPredatorAshHeapCards(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jara -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ashCard -> {
                            PlayerView ctrl = game.view().player(jara.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            UUID peekedId = jara.optionalId(Attributes.JARA_PEEKED_CARD).orElse(null);
                            if (pred == null || peekedId == null || !game.hasView(peekedId)
                                    || jara.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !findPredatorAshHeapCards(game, jara.controllerId()).contains(ashCard.id())) {
                                return;
                            }
                            View handCard = game.getView(peekedId);
                            if (handCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                                return;
                            }
                            StandardGameActions.payBlood(jara, 1);
                            jara.markUsedThisTurn(actionId);
                            jara.set(Attributes.JARA_PEEKED_CARD, (UUID) null);
                            handCard.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, pred.hand().size());
                            ashCard.moveTo(Region.HAND);
                            pred.reconcile();
                        })));
    }

/**
     * Builds the Sabbat-damaging directed action of {@code Jaroslav Pascek} ({@code 200678}):
     * inflict 1 damage on each of your prey's Sabbat vampires (respecting targeting immunity per
     * {@code [RTR 20080808]}).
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
                                        .filter(v -> !CardRequirements.isMinionImmuneToOtherPlayerAction(
                                                action.actingPlayerId(), v))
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

    private static TriggerDefinitionBuilder jasonClearBlockerOnActionEndTrigger() {
        return TriggerDefinitionBuilder.create("200679:clear_blocker_on_action_end")
                .name("Jason: Clear Recorded Blocker When Action Ends")
                .onActionResolved()
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(jason -> {
                    if (jason.optionalId(JASON_BLOCKER_TO_BURN).isPresent()) {
                        jason.set(JASON_BLOCKER_TO_BURN, (UUID) null);
                    }
                }));
    }

/**
     * Builds the once-per-action bleed boost of {@code Jason, The World's Voice} ({@code 200679}):
     * during a bleed action he performs before Action Resolution (per {@code [ANK 20231124]}),
     * burn 1 blood for {@code +1} bleed.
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
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !provider.id().equals(action.actingMinionId())
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || action.id().toString().equals(provider.optionalString(JASON_BLEED_ACTION_ID).orElse(null))) {
                        return false;
                    }
                    ActionState st = action.state();
                    return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            || st == ActionState.MODIFY_ACTION
                            || st == ActionState.SELECT_BLOCKERS
                            || st == ActionState.BLOCK_ATTEMPT
                            || st == ActionState.BLOCKS_DECLINED;
                })
                .evaluate((game, av) -> av.provider().ifPresent(jason -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (jason.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(jason, 1);
                        jason.set(JASON_BLEED_ACTION_ID, action.id().toString());
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    }
                }));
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
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    Optional<CombatView> combat = game.view().currentCombat();
                    if (combat.isPresent() && !Optional.of(subject.id()).equals(combat.get().impulsePlayerId())) {
                        return false;
                    }
                    Optional<ReferendumView> ref = game.view().currentReferendum();
                    if (ref.isPresent() && !Optional.of(subject.id()).equals(ref.get().impulsePlayerId())) {
                        return false;
                    }
                    Optional<ActionView> act = game.view().currentAction();
                    if (combat.isEmpty() && ref.isEmpty() && act.isPresent()
                            && !Optional.of(subject.id()).equals(act.get().impulsePlayerId())) {
                        return false;
                    }
                    return !findYoungerLockedAnarchs(game, provider).isEmpty();
                })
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
                            View actor = action.actingMinion();
                            PlayerView ctrl = action.actingPlayer();
                            View target = action.targetCard().orElse(null);
                            if (actor == null || target == null
                                    || actor.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || !target.isInPlay()
                                    || target.isContested()) {
                                return;
                            }
                            actor.markUsedThisTurn(actionId);
                            StandardGameActions.payBlood(actor, 2);
                            target.attachedTo().ifPresent(prevHost -> prevHost.detachView(target));
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            target.set(Attributes.ATTACHED_TO, actor.id());
                            actor.attachView(target);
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
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v -> v.isInPlay()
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
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        }))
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
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && !findYoungerNeighborVampires(game, actor).isEmpty()));
    }

/**
     * Builds the master-phase blood-transfer ability of {@code Jerry} ({@code 200697}): move 1
     * blood (repeatable for any amount) from any ready Chicago Circle Blood Brother to any other
     * ready Chicago Circle Blood Brother (including {@code New Blood} choosing Chicago, excluding
     * {@code Angelo}).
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
                        .candidates(av -> findChicagoCircleMembers(av.game()).stream()
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .map(View::id)
                                .toList())
                        .build())
                .argument(EntityChoiceArgument.builder(JERRY_RECIPIENT_MINION)
                        .description("Choose a Chicago Circle Blood Brother to receive 1 blood")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            return findChicagoCircleMembers(av.game()).stream()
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
                            || !Objects.equals(subject.id(), game.view().activePlayerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    List<View> circle = findChicagoCircleMembers(game);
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
                    List<UUID> validIds = findChicagoCircleMembers(game).stream().map(View::id).toList();
                    if (!validIds.contains(srcId) || !validIds.contains(dstId)) {
                        return;
                    }
                    View src = game.getView(srcId);
                    View dst = game.getView(dstId);
                    int srcBlood = src.optionalInteger(Attributes.BLOOD, 0);
                    if (srcBlood >= 1) {
                        src.set(Attributes.BLOOD, srcBlood - 1);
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
                            GameActionType actionType = context.gameActionType().orElse(null);
                            if (actionType == GameActionType.USE) {
                                return;
                            }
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
                        .filter(v -> !"illusionRemoveAfterCombat".equals(v.optionalString(Attributes.OPTION).orElse(null)))
                        .ifPresent(jimmy -> {
                            int seq = jimmy.optionalInteger(JIMMY_DUNN_ENTER_SEQ, 0);
                            if (seq == 0) {
                                seq = game.view().optionalInteger(JIMMY_DUNN_SEQ_COUNTER, 0) + 1;
                                game.view().set(JIMMY_DUNN_SEQ_COUNTER, seq);
                                jimmy.set(JIMMY_DUNN_ENTER_SEQ, seq);
                            }
                            final int currentSeq = seq;
                            game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.id().equals(jimmy.id()))
                                    .filter(v -> "200705".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> !"illusionRemoveAfterCombat".equals(
                                            v.optionalString(Attributes.OPTION).orElse(null)))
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
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(combat::canGainLimitedAdditionalStrike)
                                .ifPresent(combat::addLimitedAdditionalStrike)))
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
                                || action.sourceCard()
                                        .filter(sc -> !sc.isInPlay())
                                        .flatMap(View::optionalCard)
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
     * to take control of a vampire in torpor (stays in torpor, transfers attached cards' controller,
     * checks contests, and enforces NRA).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder josetteStealTorporVampire() {
        String actionId = "200725:steal_torpor";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Josette: Steal a Vampire in Torpor (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null
                                    || actor.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                    || target.isContested()) {
                                return;
                            }
                            actor.markUsedThisTurn(actionId);
                            StandardGameActions.payBlood(actor, 2);
                            UUID newCtrlId = action.actingPlayerId();
                            target.set(Attributes.CONTROLLER, newCtrlId);
                            for (View attached : List.copyOf(target.attachedViews())) {
                                attached.set(Attributes.CONTROLLER, newCtrlId);
                                game.checkContest(attached);
                            }
                            game.checkContest(target);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .filter(v -> !v.isContested())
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
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                                && !v.isContested()
                                                && isVampire().test(game, v)
                                                && !subject.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))));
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
     * limited additional strike (dodge is single-use per strike and remains usable even if Juggler
     * cannot gain a limited additional strike).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jugglerLongRangeDodgeAndStrike() {
        return GameActionDefinitionBuilder.create("200733:long_dodge_add_strike")
                .name("Juggler: Burn 1 Blood at Long Range to Strike: Dodge + Limited Additional Strike")
                .combat(CombatEffectDefinition.builder("200733:dodge_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .initialUses(1)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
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
                                        if (combat.strikePass() == 0
                                                && combat.canGainLimitedAdditionalStrike(juggler.id())) {
                                            combat.addLimitedAdditionalStrike(juggler.id());
                                        }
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
                            && combat.step() == CombatStep.CHOOSE_STRIKES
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
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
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
                                && !subject.isContested()
                                && !subject.isUsedThisTurn("bleed_action")
                                && !subject.isUsedThisTurn(actionId)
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
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() != ActionState.BLOCK_ATTEMPT
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || !action.blockingMinionId().map(provider.id()::equals).orElse(false)
                            || action.stealth() <= action.intercept()) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null
                            && CardRequirements.isVampire().test(game, actor)
                            && CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(julio -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (julio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(julio, 1);
                        action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

    private static TriggerDefinitionBuilder juliusBurnOnEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("200737:burn_on_enter_torpor")
                .name("Julius: Burn Immediately on Entering Torpor")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .filter(v -> Objects.equals(v.id(), context.subjectId()))
                        .ifPresent(julius -> julius.burn(Region.ASH_HEAP)));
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
                View actor = action.actingMinion();
                return source.id().equals(blocker.id())
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() < 4;
            }
        };
    }

private static CombatModifier longRangeRangedWeaponDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, View weaponView, WeaponDefinition weapon) {
                if (!source.id().equals(striker.id())
                        || combat == null
                        || combat.range() != CombatRange.LONG
                        || weapon.weaponType() != WeaponDefinition.WeaponType.RANGED) {
                    return 0;
                }
                boolean notGun = weaponView != null
                        && weaponView.optionalCard()
                                .map(c -> Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                                .orElse(false);
                return notGun ? 0 : delta;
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

    /**
     * Builds the round-1 optional combat maneuver of {@code Jack "Hannibal137" Harmon}
     * ({@code 200656}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder jackHannibalRound1Maneuver() {
        return CombatEffectDefinition.builder("200656:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200656:round1_maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv && cv.round() == 1)
                        .build());
    }

    /**
     * Builds the optional Anarch-conversion ability of {@code Jack Drake} ({@code 200655}): when
     * controller puts a younger vampire into play from uncontrolled, that vampire may burn 1 blood
     * to become Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jackDrakeBecomeAnarch() {
        return GameActionDefinitionBuilder.create("200655:younger_become_anarch")
                .name("Jack Drake: Younger Vampire Burns 1 Blood to Become Anarch")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID targetId = provider.optionalId(Attributes.JACK_DRAKE_ANARCH_TARGET).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return false;
                    }
                    View target = game.getView(targetId);
                    return target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !target.isContested()
                            && provider.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                            && !CardRequirements.hasSect(Sect.ANARCH).test(game, target)
                            && target.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && target.integerValue(Attributes.CAPACITY, 0).value()
                                    < provider.integerValue(Attributes.CAPACITY, 0).value();
                })
                .evaluate((game, av) -> av.provider().ifPresent(drake -> {
                    UUID targetId = drake.optionalId(Attributes.JACK_DRAKE_ANARCH_TARGET).orElse(null);
                    drake.set(Attributes.JACK_DRAKE_ANARCH_TARGET, (UUID) null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !target.isContested()
                            && target.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(target, 1);
                        target.set(Attributes.SECT, Sect.ANARCH);
                    }
                }));
    }

    /**
     * Builds the {@code +1} bleed modifier for controlled werewolves of {@code Jacob Fermor}
     * ({@code 200663}) while Jacob is ready.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier jacobFermorWerewolfBleedBonus() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || actingMinion == null
                        || !Objects.equals(source.controllerId(), actingMinion.controllerId())
                        || !CryptCardHelpers.isWerewolf(actingMinion)) {
                    return 0;
                }
                return 1;
            }
        };
    }

    /**
     * Builds the once-per-combat optional press of {@code Jacob Fermor} ({@code 200663}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder jacobFermorOptionalPress() {
        return CombatEffectDefinition.builder("200663:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200663:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the torpor random-discard trigger of {@code Jaggedy Andy} ({@code 200665}): after
     * Andy goes to torpor, controller discards 2 cards at random (or as many as possible per
     * {@code [ANK 20211010]}) and draws up afterward.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder jaggedyAndyTorporDiscardTrigger() {
        return TriggerDefinitionBuilder.create("200665:torpor_random_discard")
                .name("Jaggedy Andy: Discard 2 Cards at Random After Going to Torpor")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .filter(v -> Objects.equals(v.id(), context.subjectId()))
                        .ifPresent(andy -> {
                            PlayerView ctrl = game.view().player(andy.controllerId());
                            if (ctrl == null || ctrl.isOusted()) {
                                return;
                            }
                            List<CardView> hand = new ArrayList<>(ctrl.hand());
                            int toDiscard = Math.min(2, hand.size());
                            String forcedRaw = andy.optionalString(Attributes.JAGGEDY_ANDY_FORCED_DISCARDS).orElse("");
                            andy.set(Attributes.JAGGEDY_ANDY_FORCED_DISCARDS, (String) null);
                            List<UUID> forcedIds = new ArrayList<>();
                            if (!forcedRaw.isBlank()) {
                                for (String token : forcedRaw.split(",")) {
                                    if (!token.isBlank()) {
                                        try {
                                            forcedIds.add(UUID.fromString(token.trim()));
                                        } catch (IllegalArgumentException ignored) {
                                            // ignore malformed test hook token
                                        }
                                    }
                                }
                            }
                            for (int i = 0; i < toDiscard && !hand.isEmpty(); i++) {
                                CardView picked = null;
                                if (i < forcedIds.size()) {
                                    UUID want = forcedIds.get(i);
                                    for (CardView c : hand) {
                                        if (want.equals(c.id())) {
                                            picked = c;
                                            break;
                                        }
                                    }
                                }
                                if (picked == null) {
                                    picked = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                }
                                hand.remove(picked);
                                picked.moveTo(Region.ASH_HEAP);
                            }
                            ctrl.reconcile();
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                        }));
    }

    /**
     * Builds the non-combat card blood surcharge of {@code Jane Sims} ({@code 200671}): non-combat
     * cards cost Jane {@code +1} blood (checking {@code actionType != COMBAT} to honor
     * {@code [PIB 20150924-2]} for multi-type cards).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier janeSimsNonCombatBloodSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isContested() || context == null
                        || context.payingMinion() == null
                        || !source.id().equals(context.payingMinion().id())
                        || context.card() == null
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || context.actionType() == null
                        || context.actionType() == GameActionType.COMBAT) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

    /**
     * Builds the {@code +1} weapon strike damage modifier of {@code Janni} ({@code 200676}).
     *
     * @return configured {@link CombatModifier}
     */
    private static CombatModifier janniWeaponDamageBonus() {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id()) ? 1 : 0;
            }
        };
    }

    /**
     * Builds the {@code +2} against-blood-hunt votes modifier of {@code Jason "Son" Newberry}
     * ({@code 201628}).
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier jasonNewberryBloodHuntVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonusForSide(
                    Game game, ReferendumView referendum, View source, View minion, VoteSide side) {
                if (source.id().equals(minion.id())
                        && referendum.isBloodHunt()
                        && side == VoteSide.AGAINST) {
                    return 2;
                }
                return 0;
            }
        };
    }

    /**
     * Builds the hunt ({@code +1}) / non-hunt ({@code -1}) stealth modifier of
     * {@code Jayne Jonestown} ({@code 200683}).
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier jayneStealthModifier() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return action.actionKind() == ActionKind.HUNT ? 1 : -1;
            }
        };
    }

    /**
     * Builds the unlock-phase {@code Society of Leopold} ({@code 101822}) relocation ability of
     * {@code Jayne Jonestown} ({@code 200683}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jayneMoveSocietyOfLeopold() {
        String actionId = "200683:move_society_of_leopold";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jayne Jonestown: Move Society of Leopold to a Ready Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findJayneSocietyTargets(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && Objects.equals(subject.id(), game.view().activePlayerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && !findJayneSocietyTargets(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jayne -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    View society = findInPlaySocietyOfLeopold(game);
                    if (society == null || targetId == null || !game.hasView(targetId)
                            || jayne.isUsedThisTurn(actionId)) {
                        return;
                    }
                    View target = game.getView(targetId);
                    if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || target.isContested()
                            || !CardRequirements.isVampire().test(game, target)) {
                        return;
                    }
                    jayne.markUsedThisTurn(actionId);
                    society.attachedTo().ifPresent(prev -> prev.detachView(society));
                    society.set(Attributes.ATTACHED_TO, target.id());
                    target.attachView(society);
                    game.reconcile();
                }));
    }

    private static View findInPlaySocietyOfLeopold(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "101822".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
    }

    private static List<UUID> findJayneSocietyTargets(Game game) {
        View society = findInPlaySocietyOfLeopold(game);
        if (society == null) {
            return List.of();
        }
        UUID currentHost = society.attachedToId().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !v.id().equals(currentHost))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the conditional blood surcharge of {@code Jenna Cross} ({@code 200688}): cards that
     * cost blood cost Jenna {@code +1} blood, evaluated after reductions to honor
     * {@code [ANK 20200709]}.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier jennaCrossBloodSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta postReductionDelta(
                    View source, CostContext context, int currentBlood, int currentPool) {
                if (source == null || source.isContested() || context == null
                        || context.payingMinion() == null
                        || !source.id().equals(context.payingMinion().id())
                        || context.card() == null
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || currentBlood <= 0) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

    /**
     * Builds the table-wide Imbued recovery ability of {@code Jennie "Cassie247" Orne}
     * ({@code 200689}): any incapacitated Imbued may burn 2 conviction during any Methuselah's
     * unlock phase to move to the ready region and gain 1 life (capped at starting capacity).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jennieRecoverImbuedAction() {
        return GameActionDefinitionBuilder.create("200689:recover_imbued")
                .name("Jennie \"Cassie247\" Orne: Burn 2 Conviction to Recover Incapacitated Imbued")
                .use()
                .allowOutOfTurn()
                .assignable(isImbued())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.INCAPACITATED
                        && !subject.isContested()
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty()
                        && StandardGameActions.convictionCount(subject) >= 2)
                .evaluate((game, av) -> av.subject().ifPresent(imbued -> {
                    if (imbued.optionalEnum(Attributes.REGION, Region.class, null) != Region.INCAPACITATED
                            || StandardGameActions.convictionCount(imbued) < 2) {
                        return;
                    }
                    StandardGameActions.payConviction(imbued, 2);
                    imbued.moveTo(Region.READY);
                    int startingLife = imbued.integerValue(Attributes.CAPACITY, 0).value();
                    int currentLife = imbued.optionalInteger(Attributes.LIFE, 0);
                    int updatedLife = startingLife > 0
                            ? Math.min(startingLife, currentLife + 1)
                            : currentLife + 1;
                    imbued.set(Attributes.LIFE, updatedLife);
                    game.reconcile();
                }));
    }

    /**
     * Builds the weapon cost discount of {@code Jennifer "Flame61" Vidisania} ({@code 200690}):
     * weapons cost Jennifer 1 less pool or blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier jenniferWeaponCostDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isContested() || context == null
                        || context.payingMinion() == null
                        || !source.id().equals(context.payingMinion().id())
                        || context.card() == null
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())
                        || context.card().weaponDefinition().isEmpty()) {
                    return CostDelta.ZERO;
                }
                if (context.baseBloodCost() + context.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                if (context.basePoolCost() + context.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} Anarch sect effect of {@code Jeremy MacNeil (ADV)}
     * ({@code 200694}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect jeremyMacNeilAdvMergedSect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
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
                return (value != null ? value : Value.of(Sect.INDEPENDENT.name()))
                        .alter(Sect.ANARCH.name(), "Jeremy MacNeil (MERGED: Anarch)");
            }
        };
    }

    /**
     * Builds the conditional declare-a-prince vote bonus of {@code Jezebelle} ({@code 200702}):
     * if controller does not control a ready Prince, Jezebelle gets {@code +1} vote in any
     * referendum to declare a Prince called by another vampire.
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier jezebelleDeclarePrinceVote() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || minion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || minion.isContested()
                        || !isDeclarePrinceReferendum(referendum)) {
                    return 0;
                }
                View caller = referendum.callingMinion().orElse(null);
                if (caller == null
                        || caller.id().equals(minion.id())
                        || !CardRequirements.isVampire().test(game, caller)) {
                    return 0;
                }
                UUID ctrlId = minion.controllerId();
                boolean controlsReadyPrince = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.hasActualTitle(Title.PRINCE).test(game, v));
                return controlsReadyPrince ? 0 : 1;
            }
        };
    }

    private static boolean isDeclarePrinceReferendum(ReferendumView referendum) {
        if (referendum == null || referendum.isBloodHunt()) {
            return false;
        }
        Card card = referendum.action()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .orElse(null);
        if (card == null) {
            return false;
        }
        if (card.name() != null && card.name().startsWith("Praxis Seizure")) {
            return true;
        }
        return card.attributeEffects().stream()
                .anyMatch(e -> Attributes.TITLE.equals(e.attribute())
                        && Title.PRINCE.name().equals(e.alter(Value.of("")).value()));
    }

    /**
     * Builds the {@code +1} stealth modifier of {@code Jibade el-Bahrawi} ({@code 200703}) when
     * recruiting, employing, or taking an action to put a vampire in play.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier jibadeRecruitEmployPutInPlayStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean putsVamp = action.definition() != null && action.definition().putsVampireInPlay();
                return (putsVamp || ActionModifier.isRecruitOrEmployAction(game, action)) ? 1 : 0;
            }
        };
    }

    /**
     * Builds the repeatable combat damage prevention ability of {@code Jibade el-Bahrawi (ADV)}
     * ({@code 200704}, {@code [LSJ 20040617]}): if ready, burn 1 blood and lock X Aye on Jibade
     * to prevent X damage to any ally or retainer in combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jibadeAdvPreventAllyOrRetainerDamage() {
        return GameActionDefinitionBuilder.create("200704:aye_prevent_damage")
                .name("Jibade el-Bahrawi (ADV): Burn 1 Blood & Lock X Aye to Prevent X Damage to Ally or Retainer")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an ally or retainer in combat with unprevented damage")
                        .entityTypes(EntityType.MINION, EntityType.PERMANENT, EntityType.CARD)
                        .candidates(av -> findJibadePreventableTargets(av.game()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how many Aye to lock (and damage to prevent)")
                        .min(1)
                        .max(av -> {
                            View jibade = av.provider().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (jibade == null || targetId == null) {
                                return 1;
                            }
                            int unlockedAye = findUnlockedAyeOn(jibade).size();
                            int remDmg = remainingDamageOnTarget(av.game(), targetId);
                            return Math.max(1, Math.min(unlockedAye, remDmg));
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.DAMAGE_RESOLUTION
                            && !findUnlockedAyeOn(provider).isEmpty()
                            && !findJibadePreventableTargets(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jibade -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    int amount = av.optionalInteger(Attributes.AMOUNT, 0);
                    if (combat == null || targetId == null || amount < 1
                            || jibade.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    List<View> unlockedAye = findUnlockedAyeOn(jibade);
                    int actual = Math.min(amount, Math.min(unlockedAye.size(), remainingDamageOnTarget(game, targetId)));
                    if (actual < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(jibade, 1);
                    for (int i = 0; i < actual; i++) {
                        unlockedAye.get(i).set(Attributes.LOCKED, true);
                    }
                    int left = actual;
                    for (DamagePacket pkt : List.copyOf(combat.pendingDamagePackets())) {
                        if (left <= 0) {
                            break;
                        }
                        if (targetId.equals(pkt.targetMinionId()) && pkt.remaining() > 0 && !pkt.unpreventable()) {
                            int apply = Math.min(left, pkt.remaining());
                            combat.applyExternalPrevention(pkt.packetId(), apply);
                            left -= apply;
                        }
                    }
                }));
    }

    private static List<View> findUnlockedAyeOn(View jibade) {
        return jibade.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
    }

    private static List<UUID> findJibadePreventableTargets(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return List.of();
        }
        List<UUID> targets = new ArrayList<>();
        for (DamagePacket pkt : combat.pendingDamagePackets()) {
            if (pkt.remaining() <= 0 || pkt.unpreventable() || pkt.targetMinionId() == null) {
                continue;
            }
            UUID tid = pkt.targetMinionId();
            if (targets.contains(tid) || !game.hasView(tid)) {
                continue;
            }
            View t = game.getView(tid);
            boolean isAllyOrRetainer = CardRequirements.isAlly().test(game, t)
                    || t.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
            if (isAllyOrRetainer) {
                targets.add(tid);
            }
        }
        return targets;
    }

    private static int remainingDamageOnTarget(Game game, UUID targetId) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || targetId == null) {
            return 0;
        }
        return combat.pendingDamagePackets().stream()
                .filter(p -> targetId.equals(p.targetMinionId()) && p.remaining() > 0 && !p.unpreventable())
                .mapToInt(DamagePacket::remaining)
                .sum();
    }

    /**
     * Builds the {@code +1} stealth werewolf enter-combat action of {@code Joe "Boot" Hill}
     * ({@code 200710}), granting 1 optional maneuver during the resulting combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static CombatEffectDefinition.Builder joeBootHillWerewolfManeuver() {
        return CombatEffectDefinition.builder("200710:werewolf_combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200710:werewolf_maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat != null
                                && combat.optionalBoolean("joeBootHillWerewolfCombat", false))
                        .build());
    }

    private static GameActionDefinitionBuilder joeBootHillEnterCombatWerewolf() {
        String actionId = "200710:enter_combat_werewolf";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Joe \"Boot\" Hill: Enter Combat with a Werewolf (+1 Stealth, 1 Optional Maneuver)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveEnterCombatAction(game, action);
                            game.view().currentCombat()
                                    .ifPresent(combat -> combat.set("joeBootHillWerewolfCombat", true));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !actor.controllerId().equals(
                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(CryptCardHelpers::isWerewolf)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !actor.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && CryptCardHelpers.isWerewolf(v))));
    }

    /**
     * Builds the bleed-reduction ability provided by {@code Johan Wrede} ({@code 200711}): while
     * Johan is bleeding, any older ready vampire (controlled by any Methuselah, even if locked)
     * may burn 1 blood to reduce the bleed amount by 1.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder johanWredeOlderVampireReduceBleed() {
        return GameActionDefinitionBuilder.create("200711:older_vampire_reduce_bleed")
                .name("Johan Wrede: Burn 1 Blood on Older Vampire to Reduce Bleed by 1")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || subject.id().equals(provider.id())
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject.integerValue(Attributes.CAPACITY, 0).value()
                                    <= provider.integerValue(Attributes.CAPACITY, 0).value()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !provider.id().equals(action.actingMinionId())
                            || action.bleedAmount() <= 0) {
                        return false;
                    }
                    ActionState st = action.state();
                    return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            || st == ActionState.MODIFY_ACTION
                            || st == ActionState.SELECT_BLOCKERS
                            || st == ActionState.BLOCK_ATTEMPT
                            || st == ActionState.BLOCKS_DECLINED;
                })
                .evaluate((game, av) -> av.subject().ifPresent(older -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || older.optionalInteger(Attributes.BLOOD, 0) < 1
                            || action.bleedAmount() <= 0) {
                        return;
                    }
                    StandardGameActions.payBlood(older, 1);
                    action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                }));
    }

    /**
     * Builds the monster-hunting directed action of {@code John "Cop90" O'Malley} ({@code 200715}):
     * enter combat with a monster as a directed action costing 1 conviction.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder johnCop90EnterCombatMonster() {
        String actionId = "200715:enter_combat_monster";
        return GameActionDefinitionBuilder.create(actionId)
                .name("John \"Cop90\" O'Malley: Enter Combat with a Monster (1 Conviction)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (StandardGameActions.convictionCount(actor) < 1) {
                                return;
                            }
                            actor.markUsedThisTurn(actionId);
                            StandardGameActions.payConviction(actor, 1);
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !actor.controllerId().equals(
                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> CardRequirements.isMonster().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isImbued())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayConviction(1),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !v.isContested()
                                                && !actor.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && CardRequirements.isMonster().test(game, v))));
    }

    /**
     * Builds the discard-phase random-hand-discard ability of {@code Josef von Bauren}
     * ({@code 200720}): spend 1 discard phase action (repeatable if multiple discard phase actions
     * are available per {@code [ANK 20190725]}) to discard 1 random card from predator or prey's
     * hand (victim draws up afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder josefDiscardPhaseRandomDiscard() {
        return GameActionDefinitionBuilder.create("200720:discard_neighbor_random")
                .name("Josef von Bauren: Use Discard Phase Action to Randomly Discard from Predator or Prey")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.provider()
                                .map(j -> findJosefNeighborTargets(av.game(), j.controllerId()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !(subject instanceof PlayerView ctrl)
                            || !ctrl.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.DISCARD
                            || !Objects.equals(ctrl.id(), game.view().activePlayerId())
                            || ctrl.discardActions() < 1
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    return !findJosefNeighborTargets(game, ctrl.id()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(josef -> {
                    PlayerView ctrl = game.view().player(josef.controllerId());
                    UUID targetPlayerId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (ctrl == null || ctrl.discardActions() < 1 || targetPlayerId == null
                            || !findJosefNeighborTargets(game, ctrl.id()).contains(targetPlayerId)) {
                        return;
                    }
                    PlayerView victim = game.view().player(targetPlayerId);
                    if (victim == null || victim.hand().isEmpty()) {
                        return;
                    }
                    ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() - 1);
                    List<CardView> victimHand = victim.hand();
                    UUID forcedId = josef.optionalId(Attributes.JOSEF_FORCED_DISCARD_CARD).orElse(null);
                    josef.set(Attributes.JOSEF_FORCED_DISCARD_CARD, (UUID) null);
                    CardView chosen = victimHand.stream()
                            .filter(c -> forcedId != null && forcedId.equals(c.id()))
                            .findFirst()
                            .orElseGet(() -> victimHand.get(ThreadLocalRandom.current().nextInt(victimHand.size())));
                    chosen.moveTo(Region.ASH_HEAP);
                    victim.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, victim.id());
                }));
    }

    private static List<UUID> findJosefNeighborTargets(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> targets = new ArrayList<>();
        PlayerView pred = ctrl.predator();
        if (pred != null && !pred.isOusted() && !pred.id().equals(ctrlId) && !pred.hand().isEmpty()) {
            targets.add(pred.id());
        }
        PlayerView prey = ctrl.prey();
        if (prey != null && !prey.isOusted() && !prey.id().equals(ctrlId)
                && !targets.contains(prey.id()) && !prey.hand().isEmpty()) {
            targets.add(prey.id());
        }
        return targets;
    }

    /**
     * Builds the {@code +1} stealth neighbor-ally theft action of {@code Juniper} ({@code 200738}):
     * steal an ally controlled by controller's predator or prey as a {@code +1} stealth directed
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder juniperStealNeighborAlly() {
        String actionId = "200738:steal_neighbor_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Juniper: Steal Ally Controlled by Predator or Prey (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isContested()) {
                                return;
                            }
                            actor.markUsedThisTurn(actionId);
                            UUID newCtrlId = action.actingPlayerId();
                            target.set(Attributes.CONTROLLER, newCtrlId);
                            target.moveTo(Region.READY);
                            for (View attached : List.copyOf(target.attachedViews())) {
                                attached.set(Attributes.CONTROLLER, newCtrlId);
                                game.checkContest(attached);
                            }
                            game.checkContest(target);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(j -> findJuniperNeighborAllies(av.game(), j))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && !findJuniperNeighborAllies(game, actor).isEmpty()));
    }

    private static List<UUID> findJuniperNeighborAllies(Game game, View juniper) {
        PlayerView ctrl = game.view().player(juniper.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        UUID predId = ctrl.predator() != null && !ctrl.predator().isOusted() ? ctrl.predator().id() : null;
        UUID preyId = ctrl.prey() != null && !ctrl.prey().isOusted() ? ctrl.prey().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isAlly().test(game, v))
                .filter(v -> {
                    UUID cid = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return cid != null && !cid.equals(ctrl.id()) && (cid.equals(predId) || cid.equals(preyId));
                })
                .map(View::id)
                .toList();
    }
}
