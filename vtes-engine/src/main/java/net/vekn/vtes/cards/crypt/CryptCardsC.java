package net.vekn.vtes.cards.crypt;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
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
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.christopherClearMarkedMinionTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsC, 99 cards).
 */
public final class CryptCardsC {

    private CryptCardsC() {
    }

    /**
     * Registers part 1 of CryptCardsC (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201661")
                        .name("\"Coach\" Tyrone Soros (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre"));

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

        add(cards, CardBuilder.create("200231")
                        .name("Cagliostro, The Grand Copht (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot OBF PRE SER")
                        .trigger(cagliostroRecordBlockerTrigger())
                        .trigger(cagliostroPostCombatCorruptionTrigger())
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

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
                        .providedGameAction(caileanSetRange()));

        add(cards, CardBuilder.create("201792")
                        .name("Caique (G7)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("dom")
                        .trigger(caiqueCombatStartDiscardTrigger()));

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
                        .actionModifier(calebrosCannotBlockStealTitle())
                        .providedGameAction(calebrosStealPrinceTitle()));

        add(cards, CardBuilder.create("200236")
                        .name("Caliban (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI AUS VIC"));

        add(cards, CardBuilder.create("200237")
                        .name("Callirus (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani CHI FOR")
                        .providedGameAction(callirusUnlockBurnAttached()));

        add(cards, CardBuilder.create("200238")
                        .name("Calvin Cleaver (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .gameAction(calvinAddBloodToAnarchAction())
                        .providedGameAction(calvinAnarchAddBloodToCalvinAction()));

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
                        .trigger(carlakReferendumBloodTrigger())
                        .combatEffect(carlakOptionalPress()));

        add(cards, CardBuilder.create("200245")
                        .name("Carlotta Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom obf NEC POT")
                        .gameAction(carlottaExchangeHandAsh()));

        add(cards, CardBuilder.create("201625")
                        .name("Carmelita Neillson (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS")
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("200246")
                        .name("Carmen (G5)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom THA")
                        .blackHand()
                        .actionModifier(carmenNonCamarillaEquipStealthAura()));

        add(cards, CardBuilder.create("200247")
                        .name("Carmine Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("ani pre DOM NEC POT PRO")
                        .providedGameAction(carmineLockAllyStealth()));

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
                        .providedGameAction(carnaBurnRetainerUnlock()));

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
                        .combatModifier(immuneToAllyAndRetainerDamage()));

        add(cards, CardBuilder.create("200250")
                        .name("Caroline Bishops (G4)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for pot")
                        .actionModifier(cannotBlockNonSectVampires(Sect.CAMARILLA)));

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
                        .referendumModifier(carterCallerPrimogenVotes()));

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
                        .combatModifier(CryptCardHelpers.rangedStrikeDamageBonus(1))
                        .gameAction(casinoTransferBloodAction()));

        add(cards, CardBuilder.create("200254")
                        .name("Cassandra Langely, The Waif (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dem"));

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
                        .actionModifier(castellanInterceptModifier()));

        add(cards, CardBuilder.create("200255")
                        .name("Castiel (G3)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VAL")
                        .providedGameAction(castielCombatEquipMelee()));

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
    }

    /**
     * Registers part 2 of CryptCardsC (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200257")
                        .name("Cedric (G4)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pot vis FOR")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .trigger(cedricBlockedDirectedTrigger())
                        .providedGameAction(cedricPostBlockUnlock()));

        add(cards, CardBuilder.create("201626")
                        .name("Cedrick Calhoun (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot ANI DOM OBF")
                        .trigger(cedrickCalhounFailedOrCancelledTrigger())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "cedrickTorporOnFailedRef", "Goes to torpor if referendum he calls is cancelled or fails")));

        add(cards, CardBuilder.create("200259")
                        .name("C\u00e9leste Lamontagne (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for ANI PRO")
                        .actionModifier(celesteLamontagneGehennaIntercept())
                        .combatEffect(celesteLamontagneCombatEffect().build()));

        add(cards, CardBuilder.create("200258")
                        .name("C\u00e9leste, The Voice of a Secret (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("mel pre")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.BLEED, -1))
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Toreador", 1)));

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
                        .disciplines("obf")
                        .trigger(cesarTrackHuntTrigger())
                        .trigger(cesarGehennaBurnBloodTrigger()));

        add(cards, CardBuilder.create("200262")
                        .name("Cesewayo (G4)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani AUS CEL DOM POT THA")
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "200262", "Cesewayo", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200263")
                        .name("Cesewayo (G4 ADV)")
                        .type("Vampire")
                        .clan("Osebo")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani AUS CEL DOM POT THA")
                        .advanced()
                        .providedGameAction(cesewayoAdvLockAyeUnlock())
                        .referendumModifier(cesewayoAdvMergedVotes()));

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
                        .costModifier(chalcedonyGargoyleDiscount()));

        add(cards, CardBuilder.create("200265")
                        .name("Chandler Hungerford (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("PRO")
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, true, true, "Gangrel")));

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
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("201513")));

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
                        .attributeEffect(strengthVsTitledVampire("Chas Giovanni Tello"))
                        .providedGameAction(chasCancelAction()));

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
                        .combatEffect(chaundiceCombatEffect().build()));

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
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "200270", "Chavi Oraczko", 1, 1, UsageLimit.UNLIMITED)));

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

        add(cards, CardBuilder.create("200272")
                        .name("Christanius Lionel, The Mad Chronicler (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot ANI OBF")
                        .attributeEffect(Attributes.HAND_SIZE, 1));

        add(cards, CardBuilder.create("200273")
                        .name("Christine Boscacci (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom vic")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.BLEED, -1)));

        add(cards, CardBuilder.create("200274")
                        .name("Christopher Houghton (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot AUS CEL DOM PRE PRO")
                        .actionModifier(christopherMarkedMinionIntercept())
                        .gameAction(christopherFirstStrikeAbility())
                        .providedGameAction(christopherUnlockMarkMinion())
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
                        .strength(2)
                        .gameAction(chunHeiAdditionalStrike()));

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

        add(cards, CardBuilder.create("200277")
                        .name("Claudia (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obt")
                        .blackHand());

        add(cards, CardBuilder.create("200278")
                        .name("Claudio Severino (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .costModifier(claudioOpposingCombatSurcharge())
                        .providedGameAction(claudioUnlockBurnPool()));

        add(cards, CardBuilder.create("200279")
                        .name("Claudio Severino (G5 ADV)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS DOM THA")
                        .advanced()
                        .providedGameAction(claudioAdvDiscardThaForPool())
                        .gameAction(claudioAdvMergedStealth()));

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
                        .trigger(cockRobinAnimalismUnlockTrigger()));

        add(cards, CardBuilder.create("201743")
                        .name("Coco Thorn (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obf")
                        .path("Cathari"));
    }

    /**
     * Registers part 3 of CryptCardsC (29 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("200288")
                        .name("Conrad Adoula (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel DOM OBT POT")
                        .costModifier(conradAdoulaReactionCostModifier()));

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
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Ventrue", 2)));

        add(cards, CardBuilder.create("200290")
                        .name("Corine Marc\u00f3n (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani AUS VIC")
                        .strength(2));

        add(cards, CardBuilder.create("200291")
                        .name("Cornelius Ottavio (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre qui AUS OBF")
                        .bleed(2)
                        .actionModifier(corneliusNonCamarillaBleed()));

        add(cards, CardBuilder.create("200292")
                        .name("Count Germaine (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf CEL FOR POT PRE")
                        .combatEffect(countGermaineCombatEffect().build())
                        .gameAction(countGermaineEnterCombatToreador()));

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
                        .attributeEffect(countGermaineAdvMergedSect())
                        .combatEffect(countGermaineAdvPressCombatEffect().build())
                        .actionModifier(countGermaineAdvBleed()));

        add(cards, CardBuilder.create("200294")
                        .name("Count Jocalo (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("NEC OBF PRE SER THA")
                        .bleed(2)
                        .attributeEffect(Attributes.HAND_SIZE, 1)
                        .trigger(countJocaloDiscardActionTrigger())
                        .trigger(countJocaloEventActionTrigger())
                        .providedGameAction(countJocaloPeekHand()));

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
                        .attributeEffect(strengthVsWerewolf("Count Vladimir Rustovitch"))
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
                                        && provider.optionalBoolean(Attributes.VLADIMIR_EXTRA_DRAW_READY, false)
                                        && game.view().currentCombat()
                                                .filter(c -> c.isCombatant(provider.id()))
                                                .isPresent()
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                        && subject instanceof PlayerView player
                                        && player.id().equals(provider.controllerId())
                                        && !player.library().isEmpty())
                                .evaluate((game, av) -> av.provider().ifPresent(vladimir -> {
                                    vladimir.set(Attributes.VLADIMIR_EXTRA_DRAW_READY, (String) null);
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
                        .providedGameAction(countZaroffCancelBloodHunt()));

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

        add(cards, CardBuilder.create("200302")
                        .name("Cristos Mantigo (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dom obf pre")
                        .gameAction(cristosSearchEquipmentAction()));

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
                        .gameAction(crusherDodgeStrike()));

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

        add(cards, CardBuilder.create("200305")
                        .name("Cybele (G4)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI DAI OBF PRE SER THA")
                        .infernal()
                        .trigger(cybeleExtraMasterActionTrigger())
                        .gameAction(cybeleBleedAction())
                        .actionModifier(cybeleBleedBonus()));

        add(cards, CardBuilder.create("200306")
                        .name("Cynthia Ingold (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for pre SPI")
                        .sterile()
                        .attributeEffect(CryptCardHelpers.strengthVsCamarillaVampire("Cynthia Ingold")));

        add(cards, CardBuilder.create("200307")
                        .name("Cyscek (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI AUS OBF VIC")
                        .stealth(1)
                        .trigger(cyscekGehennaEdgeTrigger()));
    }

    /** UUID attribute on {@code Cagliostro} ({@code 200231}) recording the blocking minion for post-combat corruption counter. */
    private static final String CAGLIOSTRO_BLOCKER_ID = MarkerLifetime.ACTION_END.key("cagliostroBlockerId");

    private static final String CAILEAN_USED_ROUND = MarkerLifetime.COMBAT_END.key("caileanUsedRound");

/** Action ID for stealing the Prince of New York title from {@code Calebros} ({@code 200235}). */
    public static final String CALEBROS_STEAL_TITLE_ACTION = "200235:steal_prince_ny";

/** Argument key storing the ash-heap library card chosen by {@code Carlotta Giovanni} ({@code 200245}). */
    public static final String CARLOTTA_ASH_CARD = "carlottaAshCard";

    /** Serialized vampire attribute storing the minion UUID Christopher Houghton marked during unlock. */
    public static final String CHRISTOPHER_MARKED_MINION = Attributes.CHRISTOPHER_MARKED_MINION;

/** Serialized vampire attribute flag marking {@code Cock Robin} ({@code 200284}) once-per-turn unlock used. */
    private static final String COCK_ROBIN_UNLOCK_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("cockRobinUnlockUsed");

/** Serialized boolean marker on {@code Crusher} tracking once-per-combat dodge usage. */
    private static final String CRUSHER_DODGE_USED = MarkerLifetime.COMBAT_END.key("crusherDodgeUsed");

/** Action definition ID for Cybele's ({@code 200305}) 1-blood {@code +2} bleed action. */
    public static final String CYBELE_BLEED_ACTION = "200305:bleed";

    private static TriggerDefinitionBuilder cagliostroPostCombatCorruptionTrigger() {
        return TriggerDefinitionBuilder.create("200231:post_combat_corruption")
                .name("Cagliostro: +1 Corruption Counter on Blocker After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cag -> {
                            View opp = CryptCardHelpers.opposingCombatant(game, cag, context);
                            if (opp == null) {
                                return;
                            }
                            boolean fromBlock = context.combatId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .map(c -> c.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false))
                                    .orElse(true);
                            UUID blockerId = cag.optionalId(CAGLIOSTRO_BLOCKER_ID).orElse(null);
                            cag.set(CAGLIOSTRO_BLOCKER_ID, (UUID) null);
                            if (fromBlock && opp.id().equals(blockerId) && opp.isInPlay() && cag.controllerId() != null) {
                                StandardGameActions.addCorruptionCounter(opp, cag.controllerId(), 1);
                            }
                        }));
    }

private static TriggerDefinitionBuilder cagliostroRecordBlockerTrigger() {
        return TriggerDefinitionBuilder.create("200231:record_blocker")
                .name("Cagliostro: Record Blocking Minion for Post-Combat Corruption")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(cag -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && cag.id().equals(action.actingMinionId())) {
                                cag.set(CAGLIOSTRO_BLOCKER_ID, blocker.id());
                            }
                        }));
    }

/**
     * Builds the pre-range setting ability of {@code Cailean} ({@code 200232}): each round of
     * combat before range is determined, set range to {@code CLOSE} or {@code LONG} and skip the
     * Determine Range step.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder caileanSetRange() {
        return GameActionDefinitionBuilder.create("200232:set_range")
                .name("Cailean: Set Combat Range Before Determine Range")
                .use()
                .allowOutOfTurn()
                .argument(OptionChoiceArgument.builder(Attributes.COMBAT_RANGE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose combat range (Close or Long)")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(CombatRange.CLOSE.name(), "Close"),
                                new ArgumentPromptSpec.OptionItem(CombatRange.LONG.name(), "Long")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            || combat.optionalBoolean(Attributes.RANGE_SET_THIS_ROUND, false)) {
                        return false;
                    }
                    String roundKey = combat.id() + ":" + combat.round();
                    return !roundKey.equals(provider.optionalString(CAILEAN_USED_ROUND).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(cailean -> {
    CombatView combat = game.view().mandatoryCurrentCombat();
                            CombatRange range = av.optionalString(Attributes.COMBAT_RANGE)
                                    .map(CombatRange::valueOf)
                                    .orElse(CombatRange.CLOSE);
                            cailean.set(CAILEAN_USED_ROUND, combat.id() + ":" + combat.round());
                            combat.setRangeBeforeDetermine(cailean.id(), range, null);
                        }));
    }

    private static TriggerDefinitionBuilder caiqueCombatStartDiscardTrigger() {
        return TriggerDefinitionBuilder.create("201792:combat_start_discard")
                .name("Caique: Controller Discards 1 Random Card on Entering Combat")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(caique -> {
                            boolean inCombat = context.actingMinionId().map(caique.id()::equals).orElse(false)
                                    || context.defendingMinionId().map(caique.id()::equals).orElse(false);
                            if (!inCombat) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(caique.controllerId());
                            List<CardView> hand = ctrl.hand();
                            if (!hand.isEmpty()) {
                                CardView chosen = hand.get(
                                        java.util.concurrent.ThreadLocalRandom.current().nextInt(hand.size()));
                                StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), chosen.id());
                                ctrl.enqueueDrawContext(DrawContext.discardReplacement(
                                        chosen.id(), chosen.optionalString(Attributes.CARD_ID).orElse(null)));
                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            }
                        }));
    }

private static ActionModifier calebrosCannotBlockStealTitle() {
        return cannotBlockActionDefinition(CALEBROS_STEAL_TITLE_ACTION);
    }

/**
     * Builds the title-stealing directed action provided by {@code Calebros, The Martyr}
     * ({@code 200235}): while Calebros is Prince of New York, any older Camarilla vampire
     * controlled by another Methuselah may steal the Prince of New York title from him as a
     * directed action Calebros cannot block.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder calebrosStealPrinceTitle() {
        return GameActionDefinitionBuilder.create(CALEBROS_STEAL_TITLE_ACTION)
                .name("Calebros: Older Camarilla Vampire Steals Prince of New York Title")
                .action(ActionDefinition.builder(CALEBROS_STEAL_TITLE_ACTION)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(CALEBROS_STEAL_TITLE_ACTION);
                            resolveActionProvider(game, action).ifPresent(calebros -> {
                                if (calebros.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !calebros.isContested()
                                        && !calebros.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                        && calebros.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                                        && "New York".equalsIgnoreCase(
                                                calebros.optionalString(Attributes.CITY).orElse(""))) {
                                    String city = calebros.optionalString(Attributes.CITY).orElse("New York");
                                    calebros.set(Attributes.TITLE, "");
                                    calebros.set(Attributes.CITY, "");
                                    calebros.set(Attributes.CONTESTED_TITLE, (String) null);
                                    actor.set(Attributes.CONTESTED_TITLE, (String) null);
                                    actor.set(Attributes.TITLE, Title.PRINCE);
                                    actor.set(Attributes.CITY, city);
                                    game.checkTitleContest(actor);
                                    game.reconcile();
                                }
                            });
                        }))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            || provider.enumValue(Attributes.TITLE, Title.class, null).value() != Title.PRINCE
                            || !"New York".equalsIgnoreCase(provider.optionalString(Attributes.CITY).orElse(""))
                            || subject == null
                            || subject.id().equals(provider.id())
                            || subject.isUsedThisTurn(CALEBROS_STEAL_TITLE_ACTION)
                            || provider.controllerId().equals(subject.controllerId())) {
                        return false;
                    }
                    return CardRequirements.isVampire().test(game, subject)
                            && subject.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA
                            && subject.integerValue(Attributes.CAPACITY, 0).value()
                                    > provider.integerValue(Attributes.CAPACITY, 0).value();
                });
    }

    /**
     * Builds the unlock-phase card-burning ability of {@code Callirus} ({@code 200237}): burn 1
     * blood to burn one card on him (once per unlock phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder callirusUnlockBurnAttached() {
        String actionId = "200237:unlock_burn_attached";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Callirus: Burn 1 Blood to Burn One Card Attached to Callirus")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.provider()
                                .map(c -> c.attachedViews().stream()
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && provider.attachedViews().stream().anyMatch(v -> v.isInPlay() && !v.isContested()))
                .evaluate((game, av) -> av.provider().ifPresent(callirus -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(att -> att.isInPlay()
                                && !att.isContested()
                                && callirus.attachedViews().stream().anyMatch(a -> a.id().equals(att.id())))
                        .ifPresent(att -> {
                            if (callirus.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            callirus.markUsedThisTurn(actionId);
                            StandardGameActions.payBlood(callirus, 1);
                            att.burn();
                            game.reconcile();
                        })));
    }

private static ActionModifier cannotBlockActionDefinition(String actionDefId) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && action != null
                        && actionDefId.equals(action.actionDefinitionId());
            }
        };
    }

private static ActionModifier cannotBlockNonSectVampires(Sect requiredSect) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && !CardRequirements.hasSect(requiredSect).test(game, actor);
            }
        };
    }

/**
     * Builds the once-per-combat optional press combat effect of {@code Carlak} ({@code 200244}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder carlakOptionalPress() {
        return CombatEffectDefinition.builder("200244:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200244:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    private static TriggerDefinitionBuilder carlakReferendumBloodTrigger() {
        return TriggerDefinitionBuilder.create("200244:referendum_against_blood")
                .name("Carlak: Gain 1 Blood per Methuselah Casting Only Votes Against")
                .onReferendumPreResolve()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(carlak -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            if (ref == null || !context.wasTallied() || game.view().players() == null) {
                                return;
                            }
                            int opposingVoters = 0;
                            for (PlayerView pv : game.view().players()) {
                                int votesFor = ref.votesCastByPlayer(pv.id(), VoteSide.FOR);
                                int votesAgainst = ref.votesCastByPlayer(pv.id(), VoteSide.AGAINST);
                                if (votesFor == 0 && votesAgainst >= 1) {
                                    opposingVoters++;
                                }
                            }
                            if (opposingVoters > 0) {
                                StandardGameActions.gainBloodCapped(carlak, opposingVoters);
                            }
                        }));
    }

    /**
     * Builds the hand/ash-heap exchange action of {@code Carlotta Giovanni} ({@code 200245}):
     * {@code +1} stealth action costing 1 blood to exchange 1 card from controller's hand for 1
     * library card in controller's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder carlottaExchangeHandAsh() {
        String actionId = "200245:exchange_hand_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Carlotta Giovanni: Exchange 1 Card in Hand for 1 Library Card in Ash Heap (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            View handCard = action.targetCard().orElse(null);
                            View ashCard = action.optionalId(CARLOTTA_ASH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (handCard == null || ashCard == null
                                    || !ctrl.id().equals(handCard.ownerId())
                                    || !ctrl.id().equals(ashCard.ownerId())
                                    || handCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                                    || ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                    || !ashCard.optionalCard().map(c -> !c.isCrypt()).orElse(false)) {
                                return;
                            }
                            StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), handCard.id());
                            ashCard.set(Attributes.INDEX, ctrl.hand().size());
                            ashCard.moveTo(Region.HAND);
                            ctrl.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            return ctrl != null ? ctrl.hand().stream().map(CardView::id).toList() : List.of();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(CARLOTTA_ASH_CARD)
                        .description("Choose a library card from your ash heap to return to hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> findLibraryCardsInAshHeap(av.game(), av.controllerId()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> {
                            if (actor == null || actor.isUsedThisTurn(actionId)) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null
                                    && !ctrl.hand().isEmpty()
                                    && !findLibraryCardsInAshHeap(game, actor.controllerId()).isEmpty();
                        }));
    }

    private static ActionModifier carmenNonCamarillaEquipStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && ActionModifier.isEquipAction(game, action)
                        && Objects.equals(actingMinion.controllerId(), source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase retainer-burning ability of {@code Carna, The Princess Witch}
     * ({@code 200248}): during your unlock phase, burn one of her retainers to gain 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder carnaBurnRetainerUnlock() {
        String actionId = "200248:unlock_burn_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Carna: Burn One of Her Retainers to Gain 2 Blood")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(CryptCardsC::findAttachedRetainers)
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !findAttachedRetainers(provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(carna -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(retainer -> retainer.isInPlay()
                                && !retainer.isContested()
                                && findAttachedRetainers(carna).contains(retainer.id()))
                        .ifPresent(retainer -> {
                            carna.markUsedThisTurn(actionId);
                            retainer.burn(Region.ASH_HEAP);
                            StandardGameActions.gainBloodCapped(carna, 2);
                        })));
    }

private static ReferendumModifier carterCallerPrimogenVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || referendum.callingMinionId().filter(minion.id()::equals).isEmpty()) {
                    return 0;
                }
                UUID ctrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId == null) {
                    return 0;
                }
                return (int) game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.id().equals(minion.id()))
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN)
                        .count();
            }
        };
    }

/**
     * Builds the blood-transfer action of {@code Casino Reeds} ({@code 200252}): move up to 3
     * blood from Casino to a younger Nosferatu in your uncontrolled region as an action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder casinoTransferBloodAction() {
        String actionId = "200252:transfer_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Casino Reeds: Move Up to 3 Blood to a Younger Uncontrolled Nosferatu")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View casino = action.actingMinion();
                            casino.markUsedThisTurn(actionId);
                            UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || !Objects.equals(casino.controllerId(), target.controllerId())) {
                                return;
                            }
                            int requested = action.optionalInteger(Attributes.AMOUNT, 3);
                            int move = Math.min(Math.max(1, Math.min(3, requested)),
                                    casino.optionalInteger(Attributes.BLOOD, 0));
                            if (move > 0) {
                                StandardGameActions.payBlood(casino, move);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + move);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject().map(casino -> findYoungerUncontrolledNosferatu(av.game(), casino))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.subject()
                                .map(c -> Math.max(1, Math.min(3, c.optionalInteger(Attributes.BLOOD, 0))))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, actor) -> actor != null
                                && !actor.isUsedThisTurn(actionId)
                                && !findYoungerUncontrolledNosferatu(game, actor).isEmpty()));
    }

    /**
     * Builds the blocker intercept modifier of {@code Castellan} ({@code 201668}): {@code +1}
     * intercept attempting to block directed actions and {@code -1} intercept attempting to block
     * undirected actions while ready.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier castellanInterceptModifier() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (source == null || blocker == null || action == null
                        || !source.id().equals(blocker.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()) {
                    return 0;
                }
                return action.isDirected() ? 1 : -1;
            }
        };
    }

    /**
     * Builds the pre-range melee-weapon equipping ability of {@code Castiel} ({@code 200255}):
     * if Castiel is in combat and does not have a melee weapon before range is determined, equip a
     * melee weapon from your hand (normal requirements and non-action cost modifiers apply per
     * {@code [LSJ 20100725]} / {@code [ANK 20230824]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder castielCombatEquipMelee() {
        return GameActionDefinitionBuilder.create("200255:combat_equip_melee")
                .name("Castiel: Equip Melee Weapon from Hand Before Range")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(c -> findAffordableMeleeWeapons(av.game(), c))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId())
                            && !combat.isEquipmentForbidden(provider.id())
                            && !hasAttachedMeleeWeapon(provider)
                            && !findAffordableMeleeWeapons(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(castiel -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(castiel.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            if (ctrl == null || def == null
                                    || weapon.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                                    || !ctrl.id().equals(weapon.ownerId())
                                    || !isMeleeWeaponAssignableTo(game, castiel, def)) {
                                return;
                            }
                            CardCostCalculator.EffectiveCost cost = castielMeleeWeaponEffectiveCost(
                                    game, castiel, ctrl, weapon, def);
                            if (castiel.optionalInteger(Attributes.BLOOD, 0) < cost.bloodCost()
                                    || ctrl.pool() < cost.poolCost()) {
                                return;
                            }
                            if (cost.bloodCost() > 0) {
                                StandardGameActions.payBlood(castiel, cost.bloodCost());
                            }
                            if (cost.poolCost() > 0) {
                                StandardGameActions.payPool(game, ctrl, cost.poolCost());
                            }
                            weapon.moveTo(Region.READY);
                            castiel.attachView(weapon);
                            game.checkContest(weapon);
                            ctrl.reconcile();
                            game.reconcile();
                            net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            game.view().currentCombat().ifPresent(combat -> combat.recordImpulsePlay(ctrl.id()));
                        })));
    }

private static TriggerDefinitionBuilder cedrickCalhounFailedOrCancelledTrigger() {
        return TriggerDefinitionBuilder.create("201626:failed_or_cancelled_ref_torpor")
                .name("Cedrick Calhoun: Go to Torpor If Called Political Referendum Fails or Is Cancelled")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(cedrick -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            ReferendumOutcome outcome = context.referendumOutcome().orElse(null);
                            if (ref != null
                                    && ref.actionId().isPresent()
                                    && (outcome == ReferendumOutcome.FAILED || outcome == ReferendumOutcome.CANCELLED)
                                    && ref.callingMinionId().filter(cedrick.id()::equals).isPresent()) {
                                game.queue().push(Events.changeMinionRegion(
                                        cedrick.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }

/**
     * Builds the innate combat effect of {@code Céleste Lamontagne} ({@code 200259}): she can
     * strike: combat ends in combat with a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder celesteLamontagneCombatEffect() {
        return CombatEffectDefinition.builder("200259:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("200259:werewolf_sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId != null && game.hasView(oppId)
                                    && CryptCardHelpers.isWerewolf(game.getView(oppId))) {
                                combat.enterEndOfCombat();
                            }
                        })
                        .build())
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null
                            || !Objects.equals(striker.id(), effect.subjectId().orElse(null))) {
                        return Optional.empty();
                    }
                    boolean matchesCelesteSce = Objects.equals(effect.id(), candidate.sourceCardId())
                            || "200259:combat".equals(candidate.strikeDefinitionId())
                            || "200259:werewolf_sce".equals(candidate.strikeDefinitionId());
                    if (!matchesCelesteSce) {
                        return Optional.empty();
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId)
                            || !CryptCardHelpers.isWerewolf(game.getView(oppId))) {
                        return Optional.of("Céleste Lamontagne can only strike: combat ends against a werewolf");
                    }
                    return Optional.empty();
                });
    }

    private static ActionModifier celesteLamontagneGehennaIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor)
                        || actor.controllerId() == null) {
                    return 0;
                }
                UUID actorCtrl = actor.controllerId();
                boolean controlsGehenna = game.views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalCard().map(Card::isGehenna).orElse(false));
                return controlsGehenna ? 1 : 0;
            }
        };
    }

    /**
     * Builds the Gargoyle card cost discount of {@code Chalcedony} ({@code 200264}): cards
     * requiring a Gargoyle cost Chalcedony 1 fewer blood or pool while ready.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier chalcedonyGargoyleDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !source.id().equals(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                if (!"Gargoyle".equalsIgnoreCase(ctx.card().get(Card.CLAN))) {
                    return CostDelta.ZERO;
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the out-of-turn action-cancellation ability provided by {@code Chas Giovanni Tello}
     * ({@code 200268}): as Chas announces an action, any other Methuselah can discard 1 master
     * card as an out-of-turn master to have the action fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder chasCancelAction() {
        return GameActionDefinitionBuilder.create("200268:cancel_action")
                .name("Chas Giovanni Tello: Discard Master Card Out-of-Turn to Fail Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(s -> findMasterCardsInHand(av.game(), s.id()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    PlayerView p = game.view().player(subject.id());
                    if (p == null
                            || p.isOusted()
                            || p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)
                            || p.masterActions() < 1) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !provider.id().equals(action.actingMinionId())
                            || action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED) {
                        return false;
                    }
                    return !findMasterCardsInHand(game, subject.id()).isEmpty();
                })
                .evaluate((game, av) -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    View sub = av.subject().orElse(null);
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (cardId == null || !game.hasView(cardId) || sub == null || action == null) {
                        return;
                    }
                    PlayerView p = game.view().player(sub.id());
                    View masterCard = game.getView(cardId);
                    if (p == null
                            || p.masterActions() < 1
                            || masterCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                            || !p.id().equals(masterCard.ownerId())) {
                        return;
                    }
                    p.set(Attributes.MASTER_ACTIONS, p.masterActions() - 1);
                    p.set(Attributes.OUT_OF_TURN_MASTER_USED, true);
                    p.discardCard((CardView) masterCard);
                    p.enqueueDrawContext(DrawContext.discardReplacement(
                            masterCard.id(), masterCard.optionalString(Attributes.CARD_ID).orElse(null)));
                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, p.id());
                    action.failAction();
                });
    }

/**
     * Builds the innate combat damage prevention of {@code Chaundice} ({@code 200269}): twice each
     * combat, prevent 2 non-aggravated damage from the opposing minion's strikes.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder chaundiceCombatEffect() {
        return CombatEffectDefinition.builder("200269:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200269:prevent_1")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("200269:prevent_2")
                        .amount(2)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the once-per-combat pre-range first-strike ability of {@code Christopher Houghton}
     * ({@code 200274}): burn 1 blood before range is determined to strike with first strike that
     * round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder christopherFirstStrikeAbility() {
        String actionId = "200274:first_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Christopher Houghton: Burn 1 Blood Before Range for First Strike This Round")
                .combat(CombatEffectDefinition.builder("200274:fs_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.BEFORE_RANGE),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(chris -> {
                    StandardGameActions.payBlood(chris, 1);
                    chris.markUsedInCombat(actionId);
                }));
    }

private static ActionModifier christopherMarkedMinionIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && blocker.optionalId(CHRISTOPHER_MARKED_MINION)
                                .map(actor.id()::equals)
                                .orElse(false)
                        ? 2
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase minion-marking ability of {@code Christopher Houghton}
     * ({@code 200274}): during your unlock phase, choose a ready minion to get {@code +2}
     * intercept attempting to block it until your next unlock phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder christopherUnlockMarkMinion() {
        String actionId = "200274:mark_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Christopher Houghton: Choose Ready Minion for +2 Intercept Until Next Unlock")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && CardRequirements.isMinion().test(game, v)))
                .evaluate((game, av) -> av.provider().ifPresent(chris -> av.optionalId(Attributes.TARGET_MINION)
                        .ifPresent(targetId -> {
                            chris.set(CHRISTOPHER_MARKED_MINION, targetId);
                            chris.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the discard-phase pool-gain ability of {@code Claudio Severino (ADV)}
     * ({@code 200279}): while Claudio is ready, spend 1 discard phase action to discard a card
     * requiring Blood Sorcery [tha] to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder claudioAdvDiscardThaForPool() {
        String actionId = "200279:discard_tha_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino (ADV): Discard [tha] Card for 1 Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> card.get(Disciplines.BLOOD_SORCERY) != null)
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.DISCARD).test(game, subject)
                            || !inWindow(GameWindow.DISCARD_PHASE).test(game, subject)
                            || !isActivePlayer().test(game, subject)
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1
                            && ctrl.hand().stream().anyMatch(c -> c.optionalCard()
                                    .map(card -> card.get(Disciplines.BLOOD_SORCERY) != null)
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(claudio -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(id -> game.getView(id, CardView.class))
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(claudio.controllerId());
                            int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                            if (remaining >= 1) {
                                ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                                ctrl.discardCard(card);
                                ctrl.set(Attributes.POOL, ctrl.optionalInteger(Attributes.POOL, 0) + 1);
                                ctrl.enqueueDrawContext(DrawContext.discardReplacement(
                                        card.id(), card.optionalString(Attributes.CARD_ID).orElse(null)));
                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            }
                        })));
    }

    /**
     * Builds the {@code [MERGED]} stealth ability of {@code Claudio Severino (ADV)}
     * ({@code 200279}): burn 1 blood to get +1 stealth (when merged, repeatable).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder claudioAdvMergedStealth() {
        String actionId = "200279:merged_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino (MERGED): Burn 1 Blood for +1 Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        canGainStealth(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalBoolean(Attributes.MERGED, false)))
                .evaluate((game, av) -> av.subject().ifPresent(claudio -> {
                    StandardGameActions.payBlood(claudio, 1);
                    game.view().currentAction().ifPresent(a -> {
                        a.set(Attributes.STEALTH, a.optionalInteger(Attributes.STEALTH, 0) + 1);
                        a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    });
                }));
    }

/**
     * Builds the opposing combat-card blood surcharge {@link CostModifier} of
     * {@code Claudio Severino} ({@code 200278}): combat cards cost an opposing vampire an
     * additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier claudioOpposingCombatSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null
                        || ctx.card() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (!CardRequirements.isVampire().test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                boolean isCombatCard = ctx.card().get(Card.TYPE) != null
                        && ctx.card().get(Card.TYPE).contains("Combat");
                if (!isCombatCard) {
                    return CostDelta.ZERO;
                }
                CombatView combat = ctx.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
                return source.id().equals(oppId) ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the mandatory unlock-phase pool-burn ability of {@code Claudio Severino}
     * ({@code 200278}): during your unlock phase, burn 1 pool if there are no Gehenna cards in
     * play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder claudioUnlockBurnPool() {
        String actionId = "200278:unlock_burn_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino: Burn 1 Pool (No Gehenna in Play)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && !CardRequirements.hasGehennaEventInPlay().test(game, provider))
                .evaluate((game, av) -> av.provider().ifPresent(claudio -> {
                    claudio.markUsedThisTurn(actionId);
                    StandardGameActions.payPool(game, game.view().player(claudio.controllerId()), 1);
                }));
    }

private static TriggerDefinitionBuilder cockRobinAnimalismUnlockTrigger() {
        return TriggerDefinitionBuilder.create("200284:animalism_unlock")
                .name("Cock Robin: Once-Per-Turn Unlock After First Successful [ani] Action")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(cockRobin -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && cockRobin.id().equals(action.actingMinionId())
                                    && !cockRobin.optionalBoolean(COCK_ROBIN_UNLOCK_USED, false)
                                    && ActionModifier.actionCardRequiresDiscipline(game, action, Disciplines.ANIMALISM)) {
                                cockRobin.set(COCK_ROBIN_UNLOCK_USED, true);
                                cockRobin.set(Attributes.LOCKED, false);
                            }
                        }));
    }

/**
     * Builds the cost modifier of {@code Conrad Adoula} ({@code 200288}): while Conrad is acting,
     * reaction cards cost younger vampires 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier conradAdoulaReactionCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (ctx.card() == null || ctx.card().isCrypt()) {
                    return CostDelta.ZERO;
                }
                boolean isReaction = ctx.actionType() != null
                        ? ctx.actionType() == GameActionType.REACTION
                        : "Reaction".equalsIgnoreCase(ctx.card().get(Card.TYPE));
                if (!isReaction || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                    return CostDelta.ZERO;
                }
                ActionView action = ctx.game().view().currentAction().orElse(null);
                if (action == null) {
                    return CostDelta.ZERO;
                }
                View actor = action.actingMinion();
                if (actor == null || !source.id().equals(actor.id())) {
                    return CostDelta.ZERO;
                }
                int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                int payerCap = ctx.payingMinion().integerValue(Attributes.CAPACITY, 0).value();
                return payerCap < actorCap ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

private static ActionModifier corneliusNonCamarillaBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasNonCam = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return hasNonCam ? 1 : 0;
            }
        };
    }

    private static ActionModifier countGermaineAdvBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean matches = game.views().anyMatch(v -> {
                    if (v.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || v.isContested()
                            || !targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !CardRequirements.isVampire().test(game, v)
                            || !CardRequirements.hasAnyActualTitle().test(game, v)) {
                        return false;
                    }
                    Sect sect = v.enumValue(Attributes.SECT, Sect.class, null).value();
                    return sect != null && sect != Sect.INDEPENDENT && sect != Sect.ANARCH;
                });
                return matches ? 2 : 0;
            }
        };
    }

    /**
     * Builds the {@code [MERGED]} sect override of {@code Count Germaine (ADV)} ({@code 200293}):
     * while merged, Germaine is an Anarch instead of Independent (unless later explicitly changed).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect countGermaineAdvMergedSect() {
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
            public Value<String> alter(View view, Value<String> value) {
                if (view != null
                        && !view.isContested()
                        && "200293".equals(view.optionalString(Attributes.CARD_ID).orElse(null))
                        && view.optionalBoolean(Attributes.MERGED, false)) {
                    String rawSect = view.optionalString(Attributes.SECT).orElse(null);
                    if (rawSect == null || Sect.INDEPENDENT.name().equalsIgnoreCase(rawSect)) {
                        return value.alter(Sect.ANARCH.name(), "Count Germaine (ADV) [MERGED]: Anarch");
                    }
                }
                return value;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} combat press of {@code Count Germaine (ADV)} ({@code 200293}):
     * while merged, Germaine gets 1 optional press each combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder countGermaineAdvPressCombatEffect() {
        return CombatEffectDefinition.builder("200293:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200293:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> minion != null
                                && !minion.isContested()
                                && minion.optionalBoolean(Attributes.MERGED, false))
                        .build());
    }

/**
     * Builds the innate combat effect of {@code Count Germaine} ({@code 200292}): minions opposing
     * Germaine in combat cannot use weapons.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder countGermaineCombatEffect() {
        return CombatEffectDefinition.builder("200292:combat")
                .duration(CombatEffectDuration.COMBAT)
                .opponentWeaponsForbidden(true)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.WEAPON_STRIKE) {
                        return Optional.empty();
                    }
                    UUID germaineId = effect.subjectId().orElse(null);
                    if (germaineId != null && !germaineId.equals(striker.id())) {
                        return Optional.of("Minions opposing Count Germaine cannot use weapons");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the directed combat action of {@code Count Germaine} ({@code 200292}): enter combat
     * with any ready Toreador controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder countGermaineEnterCombatToreador() {
        String actionId = "200292:enter_combat_toreador";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Count Germaine: Enter Combat with Another Methuselah's Toreador")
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
                        .candidates(av -> av.subject()
                                .map(g -> CryptCardHelpers.findOtherPlayersReadyByClan(av.game(), g.controllerId(), "Toreador"))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)
                                && !CryptCardHelpers.findOtherPlayersReadyByClan(game, subject.controllerId(), "Toreador").isEmpty()));
    }

/**
     * Builds the blood-hunt cancel ability of {@code Count Zaroff} ({@code 200297}): burn 1 pool
     * to cancel a blood hunt called on Zaroff and move him to the uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder countZaroffCancelBloodHunt() {
        String actionId = "200297:cancel_blood_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Count Zaroff: Burn 1 Pool to Cancel Blood Hunt and Move to Uncontrolled")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().player(subject.id()).pool() < 1
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.isBloodHunt()
                            && (ref.state() == ReferendumState.PRE_POLLING
                                    || ref.state() == ReferendumState.POLLING)
                            && ref.optionalId(Attributes.TARGET_MINION)
                                    .map(provider.id()::equals)
                                    .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(zaroff -> {
                    PlayerView ctrl = game.view().player(zaroff.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    game.view().currentReferendum().ifPresent(ReferendumView::cancel);
                    zaroff.set(Attributes.LOCKED, false);
                    zaroff.set(Attributes.INDEX, (String) null);
                    zaroff.moveTo(Region.UNCONTROLLED);
                    ctrl.reconcile();
                    game.reconcile();
                }));
    }

    /**
     * Builds the library-search action of {@code Cristos Mantigo} ({@code 200302}): +1 stealth
     * action searching your library for an equipment card, moving it to your hand, discarding down
     * to your hand size via interactive prompt, and shuffling your library afterward.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder cristosSearchEquipmentAction() {
        String actionId = "200302:search_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Cristos Mantigo: Search Library for Equipment to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View cristos = action.actingMinion();
                            cristos.markUsedThisTurn(actionId);
                            PlayerView ctrl = game.view().player(cristos.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            UUID cardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId != null && game.hasView(cardId)) {
                                View equip = game.getView(cardId);
                                if (equip.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                        && ctrl.id().equals(equip.ownerId())) {
                                    equip.set(Attributes.INDEX, ctrl.hand().size());
                                    equip.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                    if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    }
                                }
                            }
                            ctrl.shuffle(ctrl.library());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(cristos -> {
                            PlayerView ctrl = av.game().view().player(cristos.controllerId());
                            return ctrl == null ? List.<UUID>of() : ctrl.library().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false))
                                    .map(CardView::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null || actor.isUsedThisTurn(actionId)) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.library().stream()
                                    .anyMatch(c -> c.optionalCard()
                                            .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false));
                        }));
    }

    /**
     * Builds the once-per-combat 1-blood dodge strike of {@code Crusher} ({@code 200304}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder crusherDodgeStrike() {
        return GameActionDefinitionBuilder.create("200304:dodge")
                .name("Crusher: Burn 1 Blood for Strike: Dodge (Once Each Combat)")
                .combat(CombatEffectDefinition.builder("200304:dodge_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200304:dodge_strike", StrikeKind.DODGE)
                                .allowedRanges(Set.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build())
                        .onAttach((game, combat, effect) ->
                                effect.subject().ifPresent(crusher -> crusher.set(CRUSHER_DODGE_USED, true))))
                .variableBloodCost((game, av) -> 1)
                .assignable(isVampire())
                .usable((game, provider, subject) -> subject != null
                        && provider != null
                        && provider.id().equals(subject.id())
                        && !subject.isContested()
                        && canPayBlood(1).test(game, subject)
                        && !subject.optionalBoolean(CRUSHER_DODGE_USED, false)
                        && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES && c.isCombatant(subject.id()))
                                .isPresent());
    }

/**
     * Builds the innate bleed action of {@code Cybele} ({@code 200305}): bleed with {@code +2}
     * bleed as a directed action costing 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder cybeleBleedAction() {
        return GameActionDefinitionBuilder.create(CYBELE_BLEED_ACTION)
                .name("Cybele: Bleed with +2 Bleed (Cost 1 Blood)")
                .action(ActionDefinition.builder(CYBELE_BLEED_ACTION)
                        .bleed()
                        .directed(true)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(CYBELE_BLEED_ACTION);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(CYBELE_BLEED_ACTION)
                                && !subject.isUsedThisTurn("bleed_action")));
    }

private static ActionModifier cybeleBleedBonus() {
        return CryptCardHelpers.actionDefBleedBonus(CYBELE_BLEED_ACTION, 2, true);
    }

/**
     * Builds the master-phase trigger of {@code Cybele} ({@code 200305}): if Cybele is ready and
     * unlocked at the start of her controller's master phase, controller gets {@code +1} master
     * phase action.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition cybeleExtraMasterActionTrigger() {
        return TriggerDefinitionBuilder.create("200305:master_action")
                .onPhaseBegin(Phase.MASTER)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(cybele -> {
                    if (cybele.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || cybele.isContested()
                            || cybele.optionalBoolean(Attributes.LOCKED, false)
                            || !cybele.controllerId().equals(
                                    game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(cybele.controllerId());
                    if (ctrl != null) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.optionalInteger(Attributes.MASTER_ACTIONS, 1) + 1);
                    }
                }))
                .build();
    }

private static TriggerDefinitionBuilder cyscekGehennaEdgeTrigger() {
        return TriggerDefinitionBuilder.create("200307:gehenna_edge_and_burn_pool")
                .name("Cyscek: Gain The Edge and Caster Burns 1 Pool on Gehenna Event")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cyscek -> {
                            Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                            if (playedCard == null || !playedCard.isGehenna()
                                    || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                                return;
                            }
                            if (cyscek.controllerId() != null) {
                                game.view().setEdgeHolder(cyscek.controllerId());
                            }
                            context.actingPlayerId()
                                    .map(game.view()::player)
                                    .filter(caster -> !caster.isOusted())
                                    .ifPresent(caster -> StandardGameActions.payPool(game, caster, 1));
                        }));
    }

    private static List<UUID> findAffordableMeleeWeapons(Game game, View castiel) {
        PlayerView ctrl = game.view().player(castiel.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int availBlood = castiel.optionalInteger(Attributes.BLOOD, 0);
        int availPool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .filter(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                        .filter(card -> isMeleeWeaponAssignableTo(game, castiel, card))
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .filter(c -> {
                    CardCostCalculator.EffectiveCost cost = castielMeleeWeaponEffectiveCost(
                            game, castiel, ctrl, c, c.card());
                    return cost.bloodCost() <= availBlood && cost.poolCost() <= availPool;
                })
                .map(CardView::id)
                .toList();
    }

    private static boolean isMeleeWeaponAssignableTo(Game game, View minion, Card card) {
        if (card.gameActionIds().isEmpty()) {
            return true;
        }
        return card.gameActionIds().stream()
                .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                .filter(Objects::nonNull)
                .filter(def -> def.type() == GameActionType.ACTION)
                .findFirst()
                .map(def -> def.isAssignable(game, minion))
                .orElse(true);
    }

    private static CardCostCalculator.EffectiveCost castielMeleeWeaponEffectiveCost(
            Game game, View castiel, PlayerView ctrl, View weaponView, Card card) {
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game,
                card,
                weaponView,
                GameActionType.USE,
                castiel,
                ctrl,
                null,
                CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST),
                CardCostCalculator.parsePrintedCost(card, Card.POOL_COST),
                0,
                0,
                0,
                0);
        return CardCostCalculator.effectiveCost(ctx);
    }

private static List<UUID> findAttachedRetainers(View host) {
        return host.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findLibraryCardsInAshHeap(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(CardView::id)
                .toList();
    }

private static List<UUID> findMasterCardsInHand(Game game, UUID playerId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findYoungerUncontrolledNosferatu(Game game, View casino) {
        int cap = casino.integerValue(Attributes.CAPACITY, 0).value();
        UUID ctrlId = casino.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Nosferatu").test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .map(View::id)
                .toList();
    }

private static boolean hasAttachedMeleeWeapon(View minion) {
        return minion.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .anyMatch(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false));
    }

    private static CombatModifier immuneToAllyAndRetainerDamage() {
        return new CombatModifier() {
            @Override
            public boolean isImmuneToDamage(
                    Game game, CombatView combat, View source, DamagePacket packet, View target) {
                if (!source.id().equals(target.id())) {
                    return false;
                }
                if (packet.sourceKind() == DamageSourceKind.RETAINER) {
                    return true;
                }
                UUID dmgSrcId = packet.sourceEntityId();
                return dmgSrcId != null && game.hasView(dmgSrcId)
                        && isAllyOrRetainerSource(game, game.getView(dmgSrcId));
            }

            @Override
            public boolean isImmuneToSourceDamage(Game game, View source, View target, View damageSource) {
                return source.id().equals(target.id()) && isAllyOrRetainerSource(game, damageSource);
            }
        };
    }

    private static boolean isAllyOrRetainerSource(Game game, View source) {
        if (source == null) {
            return false;
        }
        if (CardRequirements.isAlly().test(game, source)) {
            return true;
        }
        if (source.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false)) {
            return true;
        }
        if (source instanceof CombatEffectView effect) {
            if (effect.subject().map(s -> isAllyOrRetainerSource(game, s)).orElse(false)) {
                return true;
            }
            if (effect.sourceCardId().filter(game::hasView)
                    .map(id -> isAllyOrRetainerSource(game, game.getView(id)))
                    .orElse(false)) {
                return true;
            }
        }
        return source.optionalId(Attributes.ATTACHED_TO)
                .filter(game::hasView)
                .map(game::getView)
                .map(host -> CardRequirements.isAlly().test(game, host))
                .orElse(false);
    }

    private static AttributeEffect strengthVsTitledVampire(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs titled vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.hasAnyActualTitle().test(game, opp));
    }

    private static AttributeEffect strengthVsWerewolf(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs werewolf (" + cardName + ")",
                (game, combat, self, opp) -> CryptCardHelpers.isWerewolf(opp));
    }

    /**
     * Builds the self action of {@code Calvin Cleaver} ({@code 200238}): add 1 blood to a ready
     * Anarch vampire as a {@code +1} stealth action (directed if targeting another Methuselah's
     * Anarch).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder calvinAddBloodToAnarchAction() {
        String actionId = "200238:add_blood_to_anarch";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Calvin Cleaver: Add 1 Blood to an Anarch (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed((game, action) -> game != null && action != null
                                && action.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .map(target -> !Objects.equals(
                                                action.actingMinion().controllerId(), target.controllerId()))
                                        .orElse(false))
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(t -> t.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !t.isContested()
                                            && CardRequirements.isVampire().test(game, t)
                                            && CardRequirements.hasSect(Sect.ANARCH).test(game, t))
                                    .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 1));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready Anarch vampire to gain 1 blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyAnarchVampires(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isContested()
                                && !actor.isUsedThisTurn(actionId)
                                && !findReadyAnarchVampires(game).isEmpty()));
    }

    /**
     * Builds the provided action of {@code Calvin Cleaver} ({@code 200238}): once each player's
     * turn ({@code [ANK 20180719-4]}), a ready Anarch vampire may add 1 blood to Calvin as a
     * {@code +1} stealth action (directed if acting Anarch is controlled by another Methuselah).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder calvinAnarchAddBloodToCalvinAction() {
        String actionId = "200238:anarch_add_blood_to_calvin";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Calvin Cleaver: Anarch Adds 1 Blood to Calvin (+1 Stealth, Once/Turn)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed((game, action) -> game != null && action != null
                                && resolveActionProvider(game, action)
                                        .map(calvin -> !Objects.equals(
                                                action.actingMinion().controllerId(), calvin.controllerId()))
                                        .orElse(false))
                        .onBlocked((game, action, blocker) ->
                                resolveActionProvider(game, action).ifPresent(calvin -> calvin.markUsedThisTurn(actionId)))
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            resolveActionProvider(game, action).ifPresent(calvin -> {
                                calvin.markUsedThisTurn(actionId);
                                if (calvin.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !calvin.isContested()) {
                                    StandardGameActions.gainBloodCapped(calvin, 1);
                                }
                            });
                        }))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && !subject.isContested()
                        && !subject.isUsedThisTurn(actionId)
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && CardRequirements.isVampire().test(game, subject)
                        && CardRequirements.hasSect(Sect.ANARCH).test(game, subject));
    }

    private static List<UUID> findReadyAnarchVampires(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                .map(View::id)
                .toList();
    }

    private static Optional<View> resolveActionProvider(Game game, ActionView action) {
        return action.sourceCard()
                .or(() -> action.optionalId(Attributes.PROVIDER)
                        .filter(game::hasView)
                        .map(game::getView));
    }

    /**
     * Builds the stealth-granting ability of {@code Carmine Giovanni} ({@code 200247}): Carmine
     * can lock (even while in torpor per {@code [LSJ 20011022]}) to give any acting ally {@code +1}
     * stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder carmineLockAllyStealth() {
        String actionId = "200247:lock_ally_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Carmine Giovanni: Lock to Give Acting Ally +1 Stealth")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null) {
                        return false;
                    }
                    ActionState state = action.state();
                    if (state != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && state != ActionState.MODIFY_ACTION
                            && state != ActionState.SELECT_BLOCKERS
                            && state != ActionState.BLOCK_ATTEMPT) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return actor != null && CardRequirements.isAlly().test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(carmine -> {
                    if (!carmine.isInPlay() || carmine.isContested()
                            || carmine.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    carmine.set(Attributes.LOCKED, true);
                    game.view().currentAction().ifPresent(a -> {
                        a.set(Attributes.STEALTH, a.optionalInteger(Attributes.STEALTH, 0) + 1);
                        a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    });
                }));
    }

    /**
     * Builds the block-recording trigger of {@code Cedric} ({@code 200257}): marks Cedric when he
     * successfully blocks a directed action so he may burn 1 blood to unlock when the action ends.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder cedricBlockedDirectedTrigger() {
        return TriggerDefinitionBuilder.create("200257:record_blocked_directed")
                .name("Cedric: Record Successful Block of Directed Action")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cedric -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && action.isDirected() && blocker != null
                                    && cedric.id().equals(blocker.id())) {
                                cedric.set(Attributes.CEDRIC_BLOCKED_DIRECTED_ACTION, true);
                            }
                        }));
    }

    /**
     * Builds the post-action unlock ability of {@code Cedric} ({@code 200257}): after successfully
     * blocking a directed action, when the action ends (after combat, if any), burn 1 blood from
     * Cedric to unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder cedricPostBlockUnlock() {
        String actionId = "200257:post_block_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Cedric: Burn 1 Blood to Unlock After Blocking Directed Action")
                .use()
                .postActionUse()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(Attributes.CEDRIC_BLOCKED_DIRECTED_ACTION, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.POST_ACTION
                                        && Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(cedric -> {
                    if (cedric.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || cedric.isContested()
                            || cedric.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    cedric.set(Attributes.CEDRIC_BLOCKED_DIRECTED_ACTION, (String) null);
                    StandardGameActions.payBlood(cedric, 1);
                    cedric.set(Attributes.LOCKED, false);
                }));
    }

    /**
     * Builds the hunt-tracking trigger of {@code César Holfield} ({@code 200261}): records that
     * César successfully hunted this turn.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder cesarTrackHuntTrigger() {
        return TriggerDefinitionBuilder.create("200261:track_hunt")
                .name("César Holfield: Track Hunt Action This Turn")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cesar -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context)
                                    && action != null
                                    && action.actionKind() == ActionKind.HUNT
                                    && cesar.id().equals(action.actingMinionId())) {
                                cesar.set(Attributes.CESAR_HUNTED_THIS_TURN, true);
                            }
                        }));
    }

    /**
     * Builds the end-of-minion-phase Gehenna blood-burn trigger of {@code César Holfield}
     * ({@code 200261}): if any Gehenna event is in play and César did not hunt, he burns 1 blood.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder cesarGehennaBurnBloodTrigger() {
        return TriggerDefinitionBuilder.create("200261:gehenna_burn_blood")
                .name("César Holfield: Burn 1 Blood at End of Minion Phase If Gehenna Event in Play and Did Not Hunt")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(cesar -> {
                            if (cesar.optionalBoolean(Attributes.CESAR_HUNTED_THIS_TURN, false)) {
                                return;
                            }
                            boolean hasGehennaEvent = game.views().anyMatch(v -> v.isInPlay()
                                    && !v.isContested()
                                    && v.optionalCard()
                                            .map(c -> c.isGehenna() && "Event".equalsIgnoreCase(c.get(Card.TYPE)))
                                            .orElse(false));
                            if (hasGehennaEvent && cesar.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(cesar, 1);
                            }
                        }));
    }

    /**
     * Builds the unlock ability of {@code Cesewayo (ADV)} ({@code 200263}): during an action
     * directed at his controller, Cesewayo may lock an {@code Aye} ({@code 100120}) on him to
     * unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder cesewayoAdvLockAyeUnlock() {
        String actionId = "200263:lock_aye_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Cesewayo (ADV): Lock an Aye on Him to Unlock During Action Directed at You")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an unlocked Aye attached to Cesewayo to lock")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.provider().map(CryptCardsC::findUnlockedAyes).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || !Optional.of(subject.id()).equals(action.effectiveTargetPlayerId())) {
                        return false;
                    }
                    ActionState state = action.state();
                    if (state == ActionState.RESOLVING || state == ActionState.RESOLVED) {
                        return false;
                    }
                    return !findUnlockedAyes(provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(cesewayo -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(aye -> aye.isInPlay()
                                && !aye.isContested()
                                && !aye.optionalBoolean(Attributes.LOCKED, false)
                                && "100120".equals(aye.optionalString(Attributes.CARD_ID).orElse(null))
                                && cesewayo.attachedViews().stream().anyMatch(a -> a.id().equals(aye.id())))
                        .ifPresent(aye -> {
                            aye.set(Attributes.LOCKED, true);
                            cesewayo.set(Attributes.LOCKED, false);
                        })));
    }

    private static List<UUID> findUnlockedAyes(View host) {
        return host.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code [MERGED]} vote bonus of {@code Cesewayo (ADV)} ({@code 200263}): while
     * merged, Cesewayo gets {@code +2} additional votes.
     *
     * @return configured {@link ReferendumModifier}
     */
    private static ReferendumModifier cesewayoAdvMergedVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && source.optionalBoolean(Attributes.MERGED, false)
                        ? 2
                        : 0;
            }
        };
    }

    /**
     * Builds the once-per-combat uncounted additional-strike ability of {@code Chun Hei}
     * ({@code 201638}): burn 1 blood during {@link CombatStep#GAIN_ADDITIONAL_STRIKE} to gain 1
     * additional strike that does not count against the once-per-round additional strike limit.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder chunHeiAdditionalStrike() {
        String actionId = "201638:additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Chun Hei: Burn 1 Blood for 1 Additional Strike (Does Not Count Against Limit)")
                .combat(CombatEffectDefinition.builder("201638:additional_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(false)
                        .onAttach((game, combat, effect) ->
                                effect.subjectId().ifPresent(s -> combat.addAdditionalStrikes(s, 1))))
                .variableBloodCost((game, av) -> 1)
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.GAIN_ADDITIONAL_STRIKE),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(chun -> chun.markUsedInCombat(actionId)));
    }

    /**
     * Builds the discard-phase hand-peek arming trigger of {@code Count Jocalo} ({@code 200294})
     * when Jocalo's controller's predator or prey discards a card during the discard phase.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder countJocaloDiscardActionTrigger() {
        return TriggerDefinitionBuilder.create("200294:arm_peek_on_discard")
                .name("Count Jocalo: Arm Hand Peek After Predator or Prey Discard Phase Action")
                .onCardDiscarded()
                .effect((game, trigger, context) -> {
                    if (game.view().phase() != Phase.DISCARD) {
                        return;
                    }
                    trigger.source(game)
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested())
                            .ifPresent(jocalo -> context.actingPlayerId()
                                    .ifPresent(actorId -> armCountJocaloPeekIfPredatorOrPrey(game, jocalo, actorId)));
                });
    }

    /**
     * Builds the discard-phase event-play hand-peek arming trigger of {@code Count Jocalo}
     * ({@code 200294}) when Jocalo's controller's predator or prey plays an event during the
     * discard phase.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder countJocaloEventActionTrigger() {
        return TriggerDefinitionBuilder.create("200294:arm_peek_on_event")
                .name("Count Jocalo: Arm Hand Peek After Predator or Prey Plays Event in Discard Phase")
                .onCardPlayed()
                .effect((game, trigger, context) -> {
                    if (game.view().phase() != Phase.DISCARD
                            || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                        return;
                    }
                    trigger.source(game)
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested())
                            .ifPresent(jocalo -> context.actingPlayerId()
                                    .ifPresent(actorId -> armCountJocaloPeekIfPredatorOrPrey(game, jocalo, actorId)));
                });
    }

    private static void armCountJocaloPeekIfPredatorOrPrey(Game game, View jocalo, UUID actingPlayerId) {
        PlayerView ctrl = game.view().player(jocalo.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return;
        }
        if (Objects.equals(ctrl.predatorId(), actingPlayerId)
                || Objects.equals(ctrl.preyId(), actingPlayerId)) {
            jocalo.set(Attributes.COUNT_JOCALO_PEEK_TARGET, actingPlayerId);
        }
    }

    /**
     * Builds the private hand-peek ability of {@code Count Jocalo} ({@code 200294}): after your
     * predator or prey uses a discard phase action (and draws any replacement card), look at that
     * Methuselah's hand. Logs only hand size to avoid leaking private card names.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder countJocaloPeekHand() {
        String actionId = "200294:peek_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Count Jocalo: Look at Predator or Prey's Hand")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && provider.optionalId(Attributes.COUNT_JOCALO_PEEK_TARGET)
                                .map(game.view()::player)
                                .filter(target -> !target.isOusted())
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(jocalo -> {
                    UUID targetId = jocalo.optionalId(Attributes.COUNT_JOCALO_PEEK_TARGET).orElse(null);
                    jocalo.set(Attributes.COUNT_JOCALO_PEEK_TARGET, (UUID) null);
                    if (targetId == null) {
                        return;
                    }
                    PlayerView target = game.view().player(targetId);
                    if (target == null || target.isOusted()) {
                        return;
                    }
                    jocalo.set(Attributes.COUNT_JOCALO_LAST_PEEKED_PLAYER, targetId);
                    int handCount = target.hand().size();
                    game.view().appendCurrentActionLogDetail(
                            "Count Jocalo looks at opponent's hand (" + handCount + " card(s))");
                }));
    }
}
