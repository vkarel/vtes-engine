package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.arguments.AllocationArgument;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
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
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.danielleDironUnlockBloodTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.drJestUnlockEligibilityTrigger;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsD, 105 cards).
 */
public final class CryptCardsD {

    private CryptCardsD() {
    }

    /**
     * Registers part 1 of CryptCardsD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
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
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201729", "Dafina Hanganu: Enter Combat with Minion", 0, 0,
                                (actor, target) -> isMinion().test(actor.game(), target))));

        add(cards, CardBuilder.create("200308")
                        .name("Daliah (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.ANARCH)
                        .disciplines("ani aus pot VIC")
                        .combatEffect(daliahCombatEffect().build()));

        add(cards, CardBuilder.create("200309")
                        .name("Daliyah (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf PRO"));

        add(cards, CardBuilder.create("200310")
                        .name("Damaskenos, Herald of Leandro (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel pot DOM")
                        .trigger(damaskenosTitleBurnMinistryTrigger()));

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
                        .attributeEffect(damianCardinalBleedEffect()));

        add(cards, CardBuilder.create("200312")
                        .name("Dan Murdock (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf")
                        .gameAction(danMurdockSearchGiantsBlood()));

        add(cards, CardBuilder.create("200313")
                        .name("Dancin' Dana (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel obf AUS")
                        .strength(2));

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
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "dancinDanaCombatHandSize", "[MERGED] +1 hand size in combat")));

        add(cards, CardBuilder.create("200315")
                        .name("Dani (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani"));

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

        add(cards, CardBuilder.create("200317")
                        .name("Danielle Diron (G3 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel chi for ANI PRO")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Danielle Diron (MERGED: Baron of Berlin)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Berlin", "Danielle Diron (MERGED: Baron of Berlin)"))
                        .providedGameAction(danielleAdvPollingVote()));

        add(cards, CardBuilder.create("200318")
                        .name("Danny Larkshill (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf obt pot PRE SER")
                        .attributeEffect(strengthVsYoungerVampire("Danny Larkshill")));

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
                        .gameAction(danyloSearchLocationAction()));

        add(cards, CardBuilder.create("201639")
                        .name("Daria (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani AUS OBF")
                        .costModifier(dariaDirectedActionBloodCost())
                        .providedGameAction(dariaLockForNosferatuStealth()));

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
                        .gameAction(dariusStealEquipmentAction()));

        add(cards, CardBuilder.create("200320")
                        .name("Darius Styx (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani tha CHI FOR PRO")
                        .gameAction(dariusLookHandStealAction()));

        add(cards, CardBuilder.create("200321")
                        .name("Dark Selina (G5)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("dom for CEL POT PRE")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("200322")
                        .name("Darlene Killian (G5)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani spi")
                        .sterile()
                        .costModifier(darleneAllyRetainerSurcharge()));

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

        add(cards, CardBuilder.create("200325")
                        .name("Darvag, The Butcher of Rus (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot pro ANI VIC")
                        .blackHand()
                        .gameAction(darvagBurnLocationAction()));

        add(cards, CardBuilder.create("200326")
                        .name("David Morgan, The Scourge (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot")
                        .actionModifier(davidMorganIntercept()));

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
                        .referendumModifier(CryptCardHelpers.callerVampiresMustBurnBloodToVoteAgainst()));

        add(cards, CardBuilder.create("200328")
                        .name("Dedefra (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec obf SER")
                        .attributeEffect(CryptCardHelpers.strengthVsCamarillaVampire("Dedefra")));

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

        add(cards, CardBuilder.create("200331")
                        .name("Delilah Monroe (G2)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre MEL")
                        .actionModifier(interceptVsOlderVampire(-1)));

        add(cards, CardBuilder.create("200332")
                        .name("Delizbieta of the Dark Eyes (G3)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CHI FOR PRE")
                        .actionModifier(interceptDirectedAtControlledClan("Ravnos", 1)));

        add(cards, CardBuilder.create("200333")
                        .name("Demdemeh (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus pre ANI CEL FOR VIC")
                        .providedGameAction(demdemehConvertAnimalRetainer()));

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
                        .stealth(1)
                        .providedGameAction(desalleSabbatBlockerIntercept()));
    }

    /**
     * Registers part 2 of CryptCardsD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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
                        .providedGameAction(dianaCancelReferendumReaction()));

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
                        .gameAction(diegoBurnLocationAction()));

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

        add(cards, CardBuilder.create("200347")
                        .name("Dirk (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pre")
                        .actionModifier(titledBlockersInterceptDelta(1)));

        add(cards, CardBuilder.create("201782")
                        .name("Djeneba (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(9)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf ANI AUS DOM FOR")
                        .stealth(1)
                        .costModifier(djenebaStrikeCardCostModifier()));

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
                        .gameAction(dmitraDistributeBloodPolitical()));

        add(cards, CardBuilder.create("200350")
                        .name("Dmitri Borodin (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS CEL NEC QUI")
                        .bloodCursed()
                        .combatEffect(dmitriBorodinCombatEffect().build())
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "200350", "Dmitri Borodin", 1, 1, UsageLimit.UNLIMITED)));

        add(cards, CardBuilder.create("201670")
                        .name("Doc Martina (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("for pre ANI OBF")
                        .rescueOtherCostDelta(-1));

        add(cards, CardBuilder.create("201584")
                        .name("Doctor Morocco (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel obf pre PRO"));

        add(cards, CardBuilder.create("200351")
                        .name("Doctor Streck (G3)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot CEL OBF PRE")
                        .trigger(doctorStreckRandomDiscardTrigger()));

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
                                            action.actingMinion().markUsedThisTurn("201671:search_archetype");
                                            PlayerView actorPlayer = action.actingPlayer();
                                            action.optionalId(Attributes.TARGET_CARD)
                                                    .map(game::getView)
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                                    .filter(v -> actorPlayer.id().equals(v.ownerId()))
                                                    .ifPresent(card -> {
                                                        card.set(Attributes.INDEX, actorPlayer.hand().size());
                                                        card.moveTo(Region.HAND);
                                                        actorPlayer.reconcile();
                                                        String name = card.optionalCard()
                                                                .map(c -> c.get(Card.NAME))
                                                                .orElse("archetype");
                                                        game.view().appendCurrentActionLogDetail(
                                                                "Dominica reveals " + name + " and moves it to hand");
                                                    });
                                            actorPlayer.shuffle(actorPlayer.library());
                                            game.reconcile();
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
                                        isActivePlayer(),
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null
                                                && !subject.isContested()
                                                && !subject.isUsedThisTurn("201671:search_archetype")
                                                && game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                                && subject.controllerId().equals(v.ownerId())
                                                                && v.optionalCard()
                                                                        .filter(c -> "Master".equals(c.get(Card.TYPE))
                                                                                && c.isArchetype())
                                                                        .isPresent())))));

        add(cards, CardBuilder.create("200357")
                        .name("Dominique (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom vic AUS FOR")
                        .gameAction(dominiqueVandalLocationAction()));

        add(cards, CardBuilder.create("200358")
                        .name("Dominique (G2 ADV)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom vic AUS FOR")
                        .advanced()
                        .attributeEffect(dominiqueAdvMergedAnarchSect())
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.BARON, "Dominique (ADV) [MERGED: Baron of Paris]"))
                        .attributeEffect(dominiqueAdvMergedCityParis())
                        .providedGameAction(dominiqueAdvBurnLocationForPool()));

        add(cards, CardBuilder.create("200359")
                        .name("Dominique Santo Paulo (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre AUS CEL")
                        .blackHand()
                        .attributeEffect(CryptCardHelpers.strengthVsClan(
                                1, "Dominique Santo Paulo", "Nosferatu", "Nosferatu antitribu")));

        add(cards, CardBuilder.create("200360")
                        .name("Don Caravelli (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL POT PRE")
                        .providedGameAction(donCaravelliGivePress()));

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
                        .combatEffect(oncePerCombatBloodManeuver("200362", 1)));

        add(cards, CardBuilder.create("200363")
                        .name("Don Michael Antonio Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("DOM NEC POT")
                        .attributeEffect(strengthAfterRoundOne("Don Michael Antonio Giovanni"))
                        .combatEffect(donMichaelCombatEffect().build()));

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
                        .trigger(donalBlockerBurnsBloodTrigger()));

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
                        .gameAction(donalMinionPhaseUnlock()));

        add(cards, CardBuilder.create("200365")
                        .name("Donald Cargill (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus")
                        .trigger(donaldCargillPreResolveTrigger())
                        .trigger(donaldCargillPostResolveTrigger()));
    }

    /**
     * Registers part 3 of CryptCardsD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200366")
                        .name("Donatello Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus pot pre DOM")
                        .providedGameAction(donatelloMarkVampire())
                        .trigger(donatelloBleedAttemptDrainTrigger()));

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
                        .trigger(donatienFailedBleederTrigger())
                        .gameAction(donatienBleedFailedBleederAction()));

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
                        .costModifier(dorinhaActionCardSurcharge()));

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
                        .sterile()
                        .gameAction(dorkaEnterCombatAction()));

        add(cards, CardBuilder.create("200371")
                        .name("Dovey Ebfwe (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for PRE SPI")
                        .blackHand()
                        .sterile()
                        .actionModifier(doveyEmployRetainerStealth()));

        add(cards, CardBuilder.create("201545")
                        .name("The Dowager (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus pot ANI OBF")
                        .actionModifier(CryptCardHelpers.interceptOnDirected(1, false)));

        add(cards, CardBuilder.create("200372")
                        .name("Doyle Fincher (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for obf ANI PRO")
                        .bleed(2)
                        .providedGameAction(doyleFincherDiscardAction()));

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

        add(cards, CardBuilder.create("200375")
                        .name("Dr. Jest (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus dom for pre OBF")
                        .providedGameAction(drJestUnlockDiscard())
                        .trigger(drJestUnlockEligibilityTrigger()));

        add(cards, CardBuilder.create("200376")
                        .name("Dr. John Casey (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha"));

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
                        .combatEffect(drJohnDeeCombatEffect().build())
                        .gameAction(drJohnDeeDiscardThaForVotes()));

        add(cards, CardBuilder.create("200378")
                        .name("Dr. Julius Sutphen (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("dom obt POT")
                        .actionModifier(CryptCardHelpers.youngerBlockersAttemptBloodCost(1)));

        add(cards, CardBuilder.create("200379")
                        .name("Dr. Julius Sutphen (G3 ADV)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt POT")
                        .advanced()
                        .attributeEffect(CryptCardHelpers.mergedTitleEffect(
                                Title.ARCHBISHOP, "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                        .attributeEffect(CryptCardHelpers.mergedCityEffect(
                                "Atlanta", "Dr. Julius Sutphen (MERGED: Archbishop of Atlanta)"))
                        .attributeEffect(juliusAdvMergedCamarillaStrength())
                        .providedGameAction(juliusAdvBurnBloodForStealth()));

        add(cards, CardBuilder.create("200380")
                        .name("Dr. Lawrence Mayhew (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for AUS CHI"));

        add(cards, CardBuilder.create("200381")
                        .name("Dr. Morrow, The Skindoctor (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("for AUS VIC")
                        .blackHand()
                        .gameAction(drMorrowGraftAction()));

        add(cards, CardBuilder.create("200382")
                        .name("Dr. Oliver Genet (G6)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot DOM NEC")
                        .costModifier(oliverGenetDiscount()));

        add(cards, CardBuilder.create("200383")
                        .name("Dr. Solomon Grey (G5)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre")
                        .trigger(solomonGreyEnterPlayPoolTrigger()));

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
                        .combatModifier(CryptCardHelpers.rangedStrikeDamageBonus(1))
                        .combatModifier(rangedStrikeStealBloodBonus(1))
                        .costModifier(theDraconVicDiscount()));

        add(cards, CardBuilder.create("200386")
                        .name("Dragos (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("vic ANI AUS")
                        .costModifier(dragosCombatCostModifier()));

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
                        .gameAction(drozodnyRetrievePoliticalAction()));

        add(cards, CardBuilder.create("200390")
                        .name("Drusilla Euphemia (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dem vic AUS OBF")
                        .gameAction(drusillaStealVentrueAction()));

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
                                        && game.view().currentGameAction().isEmpty()
                                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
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
                        .disciplines("ani aus dom for CHI OBF THA")
                        .actionModifier(durgaSynNoLockBlocker())
                        .gameAction(durgaSynStealEquipmentStrike()));

        add(cards, CardBuilder.create("201795")
                        .name("Durok (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("aus dom ANI CEL PRO")
                        .actionModifier(interceptDirectedAtControlledCardOrMinion(1)));

        add(cards, CardBuilder.create("200394")
                        .name("Dylan (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus cel dom for pro")
                        .bleed(2));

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
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.BLEED, 1)));
    }

/** Boolean flag on {@code Damaskenos} ({@code 200310}) recording that his Malkavian-Justicar blood burn has fired. */
    private static final String DAMASKENOS_JUSTICAR_FIRED = "damaskenosJusticarFired";

/** Boolean flag on {@code Damaskenos} ({@code 200310}) recording that his Prince-of-Cairo blood burn has fired. */
    private static final String DAMASKENOS_PRINCE_CAIRO_FIRED = "damaskenosPrinceCairoFired";

    /** Serialized vampire attribute storing the referendum UUID in which Danielle (ADV) used her polling ability. */
    private static final String DANIELLE_ADV_USED_REF = "usedRef:200317";

    /** Serialized vampire attribute storing the referendum UUID in which Dr. John Dee used his polling ability. */
    private static final String DR_JOHN_DEE_USED_REF = "usedRef:200377";

/** Optional serialized card UUID on {@code Darius Styx} ({@code 200320}) to deterministically select the peeked hand card in tests. */
    public static final String DARIUS_FORCED_CARD = "dariusForcedCard";

private static final String DONALD_PREDATOR_REF = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("donaldPredatorRef");

/** Minion CSV attribute on {@code Donatien} ({@code 200367}) recording Methuselah UUIDs who attempted an unsuccessful bleed since controller's last turn. */
    private static final String DONATIEN_FAILED_BLEEDERS = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("donatienFailedBleeders");

private static final String GIANTS_BLOOD_ID = "100824";

/** Serialized integer attribute storing graft counters placed by {@code Dr. Morrow}. */
    public static final String GRAFT_COUNTERS = "graftCounters";

    /** Serialized boolean attribute on {@code Dr. Solomon Grey} once his enter-play pool burn fires. */
    private static final String SOLOMON_ENTER_PLAY_PAID = Attributes.SOLOMON_ENTER_PLAY_PAID;

/** Serialized integer counting vandal counters placed on a location by {@code Dominique} ({@code 200357}). */
    public static final String VANDAL_COUNTERS = "vandalCounters";

/**
     * Appends {@code id} to a serialized CSV attribute on {@code target} if not already present.
     *
     * @param target    entity view holding the CSV attribute
     * @param attribute serialized attribute key
     * @param id        UUID to append
     */
    public static void appendUuidToCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        String token = id.toString();
        String cur = target.optionalString(attribute).orElse("");
        if (!cur.contains(token)) {
            target.set(attribute, cur.isEmpty() ? token : cur + "," + token);
        }
    }

private static void burnBloodFromReadyMinistry(Game game, int amount) {
        game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Ministry").test(game, v))
                .toList()
                .forEach(min -> {
                    int burn = Math.min(amount, min.optionalInteger(Attributes.BLOOD, 0));
                    if (burn > 0) {
                        StandardGameActions.payBlood(min, burn);
                    }
                });
    }

/**
     * Builds the innate combat effect of {@code Daliah} ({@code 200308}): after Daliah enters
     * combat, she gains 1 blood from the blood bank (capped at capacity).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder daliahCombatEffect() {
        return CombatEffectDefinition.builder("200308:combat")
                .duration(CombatEffectDuration.COMBAT)
                .onAttach((game, combat, effect) -> effect.subject()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(daliah -> StandardGameActions.gainBloodCapped(daliah, 1)));
    }

    private static TriggerDefinitionBuilder damaskenosTitleBurnMinistryTrigger() {
        return TriggerDefinitionBuilder.create("200310:title_burn_ministry")
                .name("Damaskenos: Burn Blood From Ready Ministry on Prince of Cairo or Malkavian Justicar")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(dam -> {
                            boolean titleContested = dam.optionalBoolean(Attributes.CONTESTED_TITLE, false);
                            Title title = titleContested
                                    ? null
                                    : dam.enumValue(Attributes.TITLE, Title.class, null).value();
                            String city = dam.value(Attributes.CITY).value();
                            boolean isPrinceOfCairo = title == Title.PRINCE
                                    && city != null && "Cairo".equalsIgnoreCase(city.trim());
                            if (!isPrinceOfCairo) {
                                if (dam.optionalBoolean(DAMASKENOS_PRINCE_CAIRO_FIRED, false)) {
                                    dam.set(DAMASKENOS_PRINCE_CAIRO_FIRED, (String) null);
                                }
                            } else if (!dam.optionalBoolean(DAMASKENOS_PRINCE_CAIRO_FIRED, false)) {
                                dam.set(DAMASKENOS_PRINCE_CAIRO_FIRED, true);
                                burnBloodFromReadyMinistry(game, 1);
                            }
                            boolean isMalkJusticar = title == Title.JUSTICAR
                                    && CardRequirements.hasClan("Malkavian").test(game, dam);
                            if (!isMalkJusticar) {
                                if (dam.optionalBoolean(DAMASKENOS_JUSTICAR_FIRED, false)) {
                                    dam.set(DAMASKENOS_JUSTICAR_FIRED, (String) null);
                                }
                            } else if (!dam.optionalBoolean(DAMASKENOS_JUSTICAR_FIRED, false)) {
                                dam.set(DAMASKENOS_JUSTICAR_FIRED, true);
                                burnBloodFromReadyMinistry(game, 2);
                            }
                        }));
    }

/**
     * Builds the cardinal bleed bonus of {@code Damian} ({@code 201747}): +1 bleed while
     * controller controls a ready Cardinal.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect damianCardinalBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null
                        || host.isContested()
                        || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID ctrlId = host.controllerId();
                boolean hasReadyCardinal = host.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && isVampire().test(host.game(), v)
                                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.CARDINAL);
                if (!hasReadyCardinal) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 bleed while controlling ready Cardinal (Damian)");
            }
        };
    }

/**
     * Builds the action of {@code Dan Murdock} ({@code 200312}): search library for
     * {@code Giant's Blood} ({@code 100824}) and take it into hand, then shuffle library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder danMurdockSearchGiantsBlood() {
        String actionId = "200312:search_giants_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dan Murdock: Search Library for Giant's Blood")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            PlayerView player = action.actingPlayer();
                            Optional<CardView> gb = player.library().stream()
                                    .filter(c -> GIANTS_BLOOD_ID.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .findFirst();
                            gb.ifPresent(card -> {
                                card.set(Attributes.INDEX, player.hand().size());
                                card.moveTo(Region.HAND);
                            });
                            player.reconcile();
                            player.shuffle(player.library());
                            if (player.hand().size() > player.effectiveHandSize()) {
                                player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                            player.reconcile();
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)));
    }

/**
     * Builds the polling ability of {@code Danielle Diron (ADV)} ({@code 200317}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder danielleAdvPollingVote() {
        return CryptCardHelpers.pollingBurnBloodForVote(
                "200317:polling_vote",
                "Danielle Diron (ADV): Burn 1 Blood for +1 Vote",
                DANIELLE_ADV_USED_REF,
                false);
    }

/**
     * Builds the search-location action of {@code Danylo} ({@code 200319}): search your library
     * for a location (excluding locquipments), reveal it, and move it to your hand as an action
     * costing 1 pool (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder danyloSearchLocationAction() {
        String actionId = "200319:search_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Danylo: Search Library for a Location (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .variablePoolCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            PlayerView ctrl = action.actingPlayer();
                            action.targetCard().ifPresent(card -> {
                                if (card instanceof CardView cv
                                        && cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                        && ctrl.id().equals(cv.ownerId())) {
                                    cv.set(Attributes.INDEX, ctrl.hand().size());
                                    cv.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                    if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    }
                                }
                            });
                            ctrl.shuffle(ctrl.library());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .library().stream()
                                .filter(CryptCardsD::isPureLocationCard)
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
                                && game.view().player(actor.controllerId()).pool() >= 1
                                && game.view().player(actor.controllerId()).library().stream()
                                        .anyMatch(CryptCardsD::isPureLocationCard)));
    }

    private static CostModifier dariaDirectedActionBloodCost() {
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
                        || source.isContested()
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                ActionView action = ctx.game().view().currentAction().orElse(null);
                if (action != null && source.id().equals(action.actingMinionId()) && action.isDirected()) {
                    return CostDelta.blood(1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the lock-for-stealth ability of {@code Daria} ({@code 201639}): lock Daria (even in
     * torpor per {@code [LSJ 20011022]}) to give another acting Nosferatu vampire {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dariaLockForNosferatuStealth() {
        return GameActionDefinitionBuilder.create("201639:lock_stealth")
                .name("Daria: Lock to Give Another Nosferatu +1 Stealth")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> a.intercept() >= a.stealth())
                                .map(ActionView::actingMinion)
                                .filter(actor -> !actor.id().equals(provider.id()))
                                .filter(actor -> isVampire().test(game, actor))
                                .filter(actor -> hasClan("Nosferatu").test(game, actor))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(daria -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    daria.set(Attributes.LOCKED, true);
                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

/**
     * Builds the directed hand-peek-and-steal action of {@code Darius Styx} ({@code 200320}): look
     * at 1 random card from another Methuselah's hand; if it is an equipment or retainer card, put
     * it on Darius ignoring requirements and cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dariusLookHandStealAction() {
        String actionId = "200320:look_hand_steal";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Darius Styx: Look at Random Card in Methuselah's Hand")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View darius = action.actingMinion();
                            darius.markUsedThisTurn(actionId);
                            UUID targetPlayerId = action.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (targetPlayerId == null || !game.hasView(targetPlayerId)) {
                                return;
                            }
                            PlayerView targetPlayer = game.view().player(targetPlayerId);
                            if (targetPlayer == null || targetPlayer.isOusted() || targetPlayer.hand().isEmpty()) {
                                return;
                            }
                            List<CardView> hand = targetPlayer.hand();
                            CardView picked = darius.optionalId(DARIUS_FORCED_CARD)
                                    .flatMap(forcedId -> hand.stream()
                                            .filter(c -> forcedId.equals(c.id()))
                                            .findFirst())
                                    .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                            darius.set(DARIUS_FORCED_CARD, (UUID) null);
                            Optional<Card> cardOpt = picked.optionalCard();
                            if (cardOpt.isEmpty()) {
                                return;
                            }
                            Card card = cardOpt.get();
                            boolean isRetainer = "Retainer".equalsIgnoreCase(card.get(Card.TYPE));
                            boolean isEquipOrRetainer = "Equipment".equalsIgnoreCase(card.get(Card.TYPE))
                                    || isRetainer;
                            if (!isEquipOrRetainer) {
                                return;
                            }
                            // [TOM 19950407]: Equipment/retainers that cannot legally be placed on Darius are burned without cost.
                            if (Boolean.parseBoolean(darius.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                    || (!isRetainer && violatesMinionEquipmentLimit(darius, picked))) {
                                StandardGameActions.discardCardFromHandWithoutDraw(game, targetPlayerId, picked.id());
                                return;
                            }
                            UUID dariusCtrlId = darius.controllerId();
                            picked.set(Attributes.CONTROLLER, dariusCtrlId);
                            if (isRetainer) {
                                int life = Math.max(1, CardCostCalculator.parsePrintedCost(card, Card.LIFE));
                                picked.set(Attributes.LIFE, life);
                            }
                            picked.moveTo(Region.IN_PLAY);
                            darius.attachView(picked);
                            game.checkContest(picked);
                            targetPlayer.reconcile();
                            PlayerView dariusCtrl = game.view().player(dariusCtrlId);
                            if (dariusCtrl != null) {
                                dariusCtrl.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            UUID actorCtrlId = actor.controllerId();
                            return av.game().view().players().stream()
                                    .filter(p -> !p.isOusted()
                                            && !p.id().equals(actorCtrlId)
                                            && !p.hand().isEmpty())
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
                                && !subject.isUsedThisTurn(actionId)
                                && game.view().players().stream().anyMatch(p -> !p.isOusted()
                                        && !p.id().equals(subject.controllerId())
                                        && !p.hand().isEmpty())));
    }

/**
     * Builds the steal-equipment action of {@code Darius Shirazi} ({@code 201640}): steal a
     * non-electronic, non-vehicle, non-weapon equipment as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dariusStealEquipmentAction() {
        String actionId = "201640:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Darius Shirazi: Steal Non-Electronic, Non-Vehicle, Non-Weapon Equipment")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.markUsedThisTurn(actionId);
                            PlayerView ctrl = action.actingPlayer();
                            View target = action.targetCard().orElse(null);
                            if (target == null || !target.isInPlay() || target.isContested()) {
                                return;
                            }
                            detachFromCurrentHost(game, target);
                            if (Boolean.parseBoolean(actor.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                    || violatesMinionEquipmentLimit(actor, target)) {
                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                return;
                            }
                            UUID prevCtrlId = target.optionalId(Attributes.CONTROLLER).orElse(null);
                            target.set(Attributes.CONTROLLER, ctrl.id());
                            actor.attachView(target);
                            game.checkContest(target);
                            if (prevCtrlId != null && !prevCtrlId.equals(ctrl.id())) {
                                PlayerView prevCtrl = game.view().player(prevCtrlId);
                                if (prevCtrl != null) {
                                    prevCtrl.reconcile();
                                }
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isDariusStealTarget(actor.controllerId(), v))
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
                                && game.views().anyMatch(v -> isDariusStealTarget(actor.controllerId(), v))));
    }

/**
     * Builds the ally/retainer blood surcharge {@link CostModifier} of {@code Darlene Killian}
     * ({@code 200322}): allies and retainers cost Darlene 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier darleneAllyRetainerSurcharge() {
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
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.card().isCrypt()
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                boolean isAllyOrRetainer = ctx.card().isAlly()
                        || "Retainer".equalsIgnoreCase(ctx.card().get(Card.TYPE));
                return isAllyOrRetainer ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the blocker intercept modifier of {@code David Morgan, The Scourge} ({@code 200326}):
     * {@code +1} intercept attempting to block a vampire with capacity 2 or less while ready.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier davidMorganIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() <= 2
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the directed burn-location action of {@code Darvag, The Butcher of Rus}
     * ({@code 200325}): burn a location in play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder darvagBurnLocationAction() {
        String actionId = "200325:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Darvag, The Butcher of Rus: Burn a Location")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .ifPresent(loc -> {
                                        loc.burn();
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.subject()
                                .map(actor -> findOpposingInPlayLocations(av.game(), actor.controllerId()))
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
                                && !findOpposingInPlayLocations(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds the referendum reaction-cancel ability of {@code Diana Iadanza} ({@code 201694}):
     * during a referendum she calls, Diana can burn 1 blood to cancel a reaction card as it is
     * played (cost is still paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dianaCancelReferendumReaction() {
        return GameActionDefinitionBuilder.create("201694:cancel_referendum_reaction")
                .name("Diana Iadanza: Burn 1 Blood to Cancel Reaction Card During Her Referendum")
                .use()
                .reflex()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)) {
                        return false;
                    }
                    ReferendumView referendum = game.view().currentReferendum().orElse(null);
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (referendum == null || pending == null || pending.state() == GameActionState.CANCELLED) {
                        return false;
                    }
                    boolean dianaCalled = referendum.callingMinionId()
                            .map(provider.id()::equals)
                            .orElse(false);
                    if (!dianaCalled) {
                        return false;
                    }
                    Card pendingCard = pending.provider().flatMap(View::optionalCard).orElse(null);
                    if (pendingCard == null || pendingCard.isCrypt()) {
                        return false;
                    }
                    return pending.definition().type() == GameActionType.REACTION;
                })
                .evaluate((game, av) -> av.provider().ifPresent(diana -> {
                    if (diana.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(diana, 1);
                        GameActionView parent = av.parent();
                        if (parent != null) {
                            parent.set(Attributes.COST_STILL_PAID, true);
                        }
                        av.cancelParent();
                    }
                }));
    }

/**
     * Builds the directed burn-location action of {@code Diego Giovanni} ({@code 200344}): burn a
     * location as a Ⓓ action that costs 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder diegoBurnLocationAction() {
        String actionId = "200344:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Diego Giovanni: Burn a Location (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed((game, action) -> game != null && action != null
                                && action.targetCard()
                                        .map(t -> !Objects.equals(action.actingMinion().controllerId(), t.controllerId()))
                                        .orElse(true))
                        .variableBloodCost((game, action) -> 2)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetCard()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .ifPresent(target -> {
                                        target.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> findInPlayLocations(av.game()))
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
                                && !findInPlayLocations(game).isEmpty()));
    }

/**
     * Builds the combat strike-card cost surcharge modifier of {@code Djeneba} ({@code 201782}):
     * in combat, strike cards cost the opposing minion +1 blood or life.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier djenebaStrikeCardCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || context == null || context.game() == null
                        || context.actionType() != GameActionType.COMBAT
                        || context.payingMinion() == null
                        || context.card() == null
                        || context.card().isCrypt()) {
                    return CostDelta.ZERO;
                }
                if (source.isContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return CostDelta.ZERO;
                }
                if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                Game game = context.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(context.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                UUID oppId = combat.opposingMinionId(context.payingMinion().id());
                if (!source.id().equals(oppId)) {
                    return CostDelta.ZERO;
                }
                List<net.vekn.vtes.effects.definitions.GameActionDefinition> combatDefs = context.card()
                        .gameActions(game)
                        .filter(d -> d.combatEffectDefinition().isPresent())
                        .toList();
                if (combatDefs.isEmpty()) {
                    return CostDelta.ZERO;
                }
                boolean allStrikes = combatDefs.stream()
                        .allMatch(d -> d.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .isPresent());
                boolean anyStrike = combatDefs.stream()
                        .anyMatch(d -> d.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .isPresent());
                if (!anyStrike) {
                    return CostDelta.ZERO;
                }
                if (!allStrikes && combat.step() != CombatStep.CHOOSE_STRIKES) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

/**
     * Builds the referendum action of {@code Dmitra Ilyanova} ({@code 200349}): call a referendum
     * to distribute 4 blood from the blood bank among one or more ready vampires as a +1 stealth
     * political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dmitraDistributeBloodPolitical() {
        String actionId = "200349:distribute_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dmitra Ilyanova: Call Referendum to Distribute 4 Blood (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .political()
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().markUsedThisTurn(actionId)))
                .political(ReferendumDefinition.builder("200349:ref")
                        .term(AllocationArgument.builder(Attributes.ALLOCATIONS)
                                .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .exactTotal(av -> 4)
                                .minTargets(1)
                                .minPerTarget(1)
                                .unit("blood")
                                .build())
                        .resolvePassed((game, ref) -> {
                            ref.callingMinionId().filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(caller -> caller.markUsedThisTurn(actionId));
                            String raw = ref.optionalString(Attributes.ALLOCATIONS).orElse("");
                            Map<UUID, Integer> alloc = StandardGameActions.parseAllocations(raw);
                            for (Map.Entry<UUID, Integer> entry : alloc.entrySet()) {
                                if (game.hasView(entry.getKey()) && entry.getValue() > 0) {
                                    View vamp = game.getView(entry.getKey());
                                    if (vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !vamp.isContested()
                                            && isVampire().test(game, vamp)) {
                                        StandardGameActions.gainBloodCapped(vamp, entry.getValue());
                                    }
                                }
                            }
                        }))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedThisTurn(actionId)));
    }

/**
     * Builds the once-per-combat strike-damage prevention of {@code Dmitri Borodin}
     * ({@code 200350}): burn 1 blood to prevent all damage from an opposing minion's strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder dmitriBorodinCombatEffect() {
        return CombatEffectDefinition.builder("200350:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("200350:prevent_all")
                        .amount(99)
                        .bloodCost(1)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    private static TriggerDefinitionBuilder doctorStreckRandomDiscardTrigger() {
        return TriggerDefinitionBuilder.create("200351:bleed_random_discard")
                .name("Doctor Streck: Bled Methuselah Discards 1 Card at Random")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(streck -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !streck.id().equals(action.actingMinionId())
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            action.targetPlayerId().ifPresent(targetPid -> {
                                PlayerView targetPlayer = game.view().player(targetPid);
                                if (targetPlayer != null && !targetPlayer.isOusted() && !targetPlayer.hand().isEmpty()) {
                                    List<CardView> targetHand = targetPlayer.hand();
                                    CardView victim = targetHand
                                            .get(ThreadLocalRandom.current().nextInt(targetHand.size()));
                                    StandardGameActions.discardCardFromHandWithoutDraw(game, targetPid, victim.id());
                                    targetPlayer.enqueueDrawContext(DrawContext.discardReplacement(
                                            victim.id(), victim.optionalString(Attributes.CARD_ID).orElse(null)));
                                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, targetPid);
                                }
                            });
                        }));
    }

    /**
     * Builds the unlock-phase location-burning ability of {@code Dominique (ADV)} ({@code 200358}):
     * once per unlock phase, burn a controlled location to gain pool equal to its printed cost
     * (pool + blood cost).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dominiqueAdvBurnLocationForPool() {
        String actionId = "200358:burn_location_for_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dominique (ADV): Burn a Location to Gain Pool Equal to Its Cost")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View dom = av.provider().orElse(null);
                            if (dom == null) {
                                return List.of();
                            }
                            UUID ctrlId = dom.controllerId();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || !subject.id().equals(game.view().activePlayerId())
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    UUID ctrlId = provider.controllerId();
                    return game.views().anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalCard().map(Card::isLocation).orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(dom -> {
                    UUID locId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (locId == null || !game.hasView(locId)) {
                        return;
                    }
                    View loc = game.getView(locId);
                    if (!loc.isInPlay()
                            || loc.isContested()
                            || !Objects.equals(dom.controllerId(), loc.controllerId())
                            || !loc.optionalCard().map(Card::isLocation).orElse(false)) {
                        return;
                    }
                    dom.markUsedThisTurn(actionId);
                    int poolGain = loc.optionalCard()
                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                                    + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST))
                            .orElse(0);
                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                    PlayerView ctrl = game.view().player(dom.controllerId());
                    if (ctrl != null && poolGain > 0) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + poolGain);
                    }
                }));
    }

/**
     * Builds the {@code [MERGED]} Anarch sect attribute effect of {@code Dominique (ADV)}
     * ({@code 200358}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect dominiqueAdvMergedAnarchSect() {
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
                return (value != null ? value : Value.of(Sect.SABBAT.name()))
                        .alter(Sect.ANARCH.name(), "Dominique (ADV) [MERGED: Anarch]");
            }
        };
    }

/**
     * Builds the {@code [MERGED]} Paris city attribute effect of {@code Dominique (ADV)}
     * ({@code 200358}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect dominiqueAdvMergedCityParis() {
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
                return (value != null ? value : Value.of(""))
                        .alter("Paris", "Dominique (ADV) [MERGED: Baron of Paris]");
            }
        };
    }

/**
     * Builds the directed vandal-counter action of {@code Dominique} ({@code 200357}): place a
     * vandal counter on a location; if the location has vandal counters equal to or exceeding its
     * printed pool cost (or 1 if it has no cost), burn the location.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dominiqueVandalLocationAction() {
        String actionId = "200357:vandal_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dominique: Put a Vandal Counter on a Location")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            UUID locId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (locId == null || !game.hasView(locId)) {
                                return;
                            }
                            View loc = game.getView(locId);
                            if (!loc.isInPlay() || !loc.optionalCard().map(Card::isLocation).orElse(false)) {
                                return;
                            }
                            int counters = loc.optionalInteger(VANDAL_COUNTERS, 0) + 1;
                            loc.set(VANDAL_COUNTERS, counters);
                            int cost = loc.optionalCard()
                                    .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                                            + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST))
                                    .orElse(0);
                            int threshold = Math.max(1, cost);
                            if (counters >= threshold) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            UUID actorCtrlId = actor.controllerId();
                            return av.game().views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .filter(v -> !actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .map(View::id)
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
                                && !subject.isUsedThisTurn(actionId)
                                && game.views().anyMatch(v ->
                                        v.isInPlay()
                                                && !v.isContested()
                                                && v.optionalCard().map(Card::isLocation).orElse(false)
                                                && !subject.controllerId().equals(
                                                        v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

/**
     * Builds the combat press-grant ability of {@code Don Caravelli} ({@code 200360}): once each
     * combat involving another vampire you control, during the press step, Don can burn 1 blood
     * to give that vampire 1 press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder donCaravelliGivePress() {
        String actionId = "200360:give_press";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Don Caravelli: Burn 1 Blood to Give Controlled Vampire 1 Press")
                .combat(CombatEffectDefinition.builder("200360:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("200360:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedInCombat(actionId)
                        && subject != null
                        && !subject.id().equals(provider.id())
                        && provider.controllerId().equals(subject.optionalId(Attributes.CONTROLLER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(don -> {
                    StandardGameActions.payBlood(don, 1);
                    don.markUsedInCombat(actionId);
                }));
    }

/**
     * Builds the combat restrictions of {@code Don Michael Antonio Giovanni} ({@code 200363}):
     * Michael cannot strike: combat ends or press to end combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder donMichaelCombatEffect() {
        return CombatEffectDefinition.builder("200363:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressToEndForbidden(true)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.COMBAT_ENDS) {
                        return Optional.empty();
                    }
                    UUID michaelId = effect.subjectId().orElse(null);
                    if (michaelId != null && michaelId.equals(striker.id())) {
                        return Optional.of("Don Michael Antonio Giovanni cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

    private static TriggerDefinitionBuilder donalBlockerBurnsBloodTrigger() {
        return TriggerDefinitionBuilder.create("200364:blocker_burns_blood")
                .name("Dónal O'Connor: Blocking Vampire Burns 1 Blood Before Combat")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(donal -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action != null && blocker != null
                                    && !action.optionalBoolean("donalBlockBloodBurned", false)
                                    && donal.id().equals(action.actingMinionId())
                                    && CardRequirements.isVampire().test(game, blocker)
                                    && blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                action.set("donalBlockBloodBurned", true);
                                StandardGameActions.payBlood(blocker, 1);
                            }
                        }));
    }

    /**
     * Builds the minion-phase unlock ability of {@code Dónal O'Connor} ({@code 201695}): during
     * controller's minion phase (even in torpor per {@code [LSJ 20011022]}), burn 1 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder donalMinionPhaseUnlock() {
        return GameActionDefinitionBuilder.create("201695:unlock")
                .name("D\u00f3nal O'Connor: Burn 1 Blood to Unlock")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isActivePlayer(),
                        CardRequirements.not(CardRequirements.hasActiveAction()),
                        CardRequirements.not(CardRequirements.hasActiveCombat()),
                        (game, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isContested()
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW))
                .evaluate((game, av) -> av.subject().ifPresent(donal -> {
                    StandardGameActions.payBlood(donal, 1);
                    donal.set(Attributes.LOCKED, false);
                }));
    }

private static TriggerDefinitionBuilder donaldCargillPostResolveTrigger() {
        return TriggerDefinitionBuilder.create("200365:predator_referendum_burn_blood")
                .name("Donald Cargill: Burn 1 Blood After Predator's Referendum Passes")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(donald -> {
                            UUID recorded = donald.optionalId(DONALD_PREDATOR_REF).orElse(null);
                            donald.set(DONALD_PREDATOR_REF, (UUID) null);
                            if (recorded != null
                                    && recorded.equals(context.subjectId())
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && donald.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(donald, 1);
                            }
                        }));
    }

private static TriggerDefinitionBuilder donaldCargillPreResolveTrigger() {
        return TriggerDefinitionBuilder.create("200365:predator_referendum_pre_resolve")
                .name("Donald Cargill: Track Passing Predator Referendum Before Resolution")
                .onReferendumPreResolve()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(donald -> {
                            ReferendumView ref = CryptCardHelpers.resolveReferendum(game, context);
                            if (ref == null || context.referendumOutcome().orElse(null) != ReferendumOutcome.PASSED) {
                                return;
                            }
                            UUID ctrlId = donald.optionalId(Attributes.CONTROLLER).orElse(null);
                            PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                            if (ctrl != null && !ctrl.isOusted()
                                    && ctrl.predator() != null
                                    && ref.callingPlayerId().equals(ctrl.predator().id())) {
                                donald.set(DONALD_PREDATOR_REF, ref.id());
                            }
                        }));
    }

/**
     * Builds the retaliatory directed bleed action of {@code Donatien} ({@code 200367}): bleed any
     * Methuselah who has attempted an unsuccessful bleeding action since controller's last turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder donatienBleedFailedBleederAction() {
        String actionId = "200367:bleed_failed_bleeder";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Donatien: Bleed a Methuselah Who Attempted an Unsuccessful Bleed")
                .action(ActionDefinition.builder(actionId)
                        .bleed()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(d -> findDonatienTargets(av.game(), d))
                                .orElse(List.of()))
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
                                && !findDonatienTargets(game, subject).isEmpty()));
    }

private static TriggerDefinitionBuilder donatienFailedBleederTrigger() {
        return TriggerDefinitionBuilder.create("200367:record_failed_bleeder")
                .name("Donatien: Record Methuselah Attempting Unsuccessful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(donatien -> {
                            ActionOutcome outcome = context.actionOutcome().orElse(null);
                            if (outcome != ActionOutcome.BLOCKED && outcome != ActionOutcome.FAILED) {
                                return;
                            }
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            UUID actingPlayerId = action.actingPlayerId();
                            if (actingPlayerId != null) {
                                appendUuidToCsv(
                                        donatien, DONATIEN_FAILED_BLEEDERS, actingPlayerId);
                            }
                        }));
    }

/**
     * Builds the discard-phase blood-addition action of {@code Doyle Fincher} ({@code 200372}):
     * if any of your prey's ready vampires are not at full capacity, move 1 blood from the blood
     * bank to one of those vampires and 1 blood from the blood bank to Doyle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder doyleFincherDiscardAction() {
        String actionId = "200372:discard_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Doyle Fincher: Add 1 Blood to Damaged Prey Vampire and Doyle")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(doyle -> findPreyDamagedReadyVampires(av.game(), doyle.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject instanceof PlayerView pv
                        && pv.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.DISCARD
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && !provider.isUsedThisTurn(actionId)
                        && !findPreyDamagedReadyVampires(game, pv.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(doyle -> {
                    View target = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (target == null || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                        return;
                    }
                    doyle.markUsedThisTurn(actionId);
                    StandardGameActions.gainBloodCapped(target, 1);
                    StandardGameActions.gainBloodCapped(doyle, 1);
                }));
    }

    /**
     * Builds the unlock-phase ability of {@code Dr. Jest} ({@code 200375}): if Dr. Jest was
     * unlocked at the start of your turn (even in torpor per {@code [LSJ 20011022]}), make your
     * prey discard 1 random card and redraw to hand size via the draw pipeline.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder drJestUnlockDiscard() {
        String actionId = "200375:unlock_discard";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dr. Jest: Prey Discards 1 Random Card and Redraws")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.DR_JEST_ELIGIBLE, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && !game.view().player(subject.id()).prey().hand().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jest -> {
                    jest.set(Attributes.DR_JEST_ELIGIBLE, (String) null);
                    PlayerView prey = game.view().player(jest.controllerId()).prey();
                    List<CardView> hand = prey.hand();
                    if (!hand.isEmpty()) {
                        CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                        StandardGameActions.discardCardFromHandWithoutDraw(game, prey.id(), victim.id());
                        prey.enqueueDrawContext(DrawContext.discardReplacement(
                                victim.id(), victim.optionalString(Attributes.CARD_ID).orElse(null)));
                        net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, prey.id());
                    }
                }));
    }

/**
     * Builds the anti-Ventrue S:CE combat effect of {@code Dr. John Dee} ({@code 200377}):
     * Ventrue in combat with John cannot strike: combat ends.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder drJohnDeeCombatEffect() {
        return CombatEffectDefinition.builder("200377:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (striker == null || candidate.kind() != StrikeKind.COMBAT_ENDS) {
                        return Optional.empty();
                    }
                    UUID johnId = effect.subjectId().orElse(null);
                    if (johnId != null
                            && !johnId.equals(striker.id())
                            && CardRequirements.isVampire().test(game, striker)
                            && CardRequirements.hasClan("Ventrue").test(game, striker)) {
                        return Optional.of("Ventrue in combat with Dr. John Dee cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the polling-step vote ability of {@code Dr. John Dee} ({@code 200377}): once per
     * referendum ({@code [ANK 20220705]}), discard a card requiring Blood Sorcery {@code [tha]}
     * from hand to get {@code +2} votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder drJohnDeeDiscardThaForVotes() {
        return GameActionDefinitionBuilder.create("200377:discard_tha_votes")
                .name("Dr. John Dee: Discard [tha] Card for +2 Votes")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(john -> findHandCardsRequiringDiscipline(
                                        av.game(), john.controllerId(), Disciplines.BLOOD_SORCERY))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null
                                    || subject.isContested()
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || ref.state() != ReferendumState.POLLING
                                    || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    || !Optional.of(subject.controllerId()).equals(ref.impulsePlayerId())) {
                                return false;
                            }
                            if (ref.id().toString().equals(subject.optionalString(DR_JOHN_DEE_USED_REF).orElse(null))) {
                                return false;
                            }
                            return !findHandCardsRequiringDiscipline(
                                    game, subject.controllerId(), Disciplines.BLOOD_SORCERY).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(john -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    CardView card = av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .orElse(null);
                    if (ref == null || card == null || card.region() != Region.HAND) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(john.controllerId());
                    StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), card.id());
                    ctrl.enqueueDrawContext(DrawContext.discardReplacement(
                            card.id(), card.optionalString(Attributes.CARD_ID).orElse(null)));
                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    john.set(DR_JOHN_DEE_USED_REF, ref.id().toString());
                    ref.addMinionBonusVotes(john.id(), 2);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    game.reconcile();
                }));
    }

    /**
     * Builds the graft-counter action of {@code Dr. Morrow, The Skindoctor} ({@code 200381}):
     * put 1 graft counter on an ally as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder drMorrowGraftAction() {
        String actionId = "200381:graft_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Dr. Morrow: Put 1 Graft Counter on an Ally")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            action.targetMinion().ifPresent(ally -> ally.set(
                                    GRAFT_COUNTERS, ally.optionalInteger(GRAFT_COUNTERS, 0) + 1));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isReadyOpposingAlly(av.game(), actor.controllerId(), v))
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
                                && game.views().anyMatch(v -> isReadyOpposingAlly(game, actor.controllerId(), v))));
    }

/**
     * Builds the combat-card blood-cost waiver {@link CostModifier} of {@code Dragos}
     * ({@code 200386}): Dragos does not burn blood to pay the cost of combat cards he plays.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier dragosCombatCostModifier() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !source.id().equals(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                if (ctx.card() != null && ctx.card().isCrypt()) {
                    return CostDelta.ZERO;
                }
                boolean isCombatCard = ctx.actionType() == GameActionType.COMBAT
                        || (ctx.card() != null && ctx.card().get(Card.TYPE) != null
                                && ctx.card().get(Card.TYPE).contains("Combat"));
                if (!isCombatCard) {
                    return CostDelta.ZERO;
                }
                int totalBlood = ctx.baseBloodCost() + ctx.variableBloodCost();
                return totalBlood > 0 ? CostDelta.blood(-totalBlood) : CostDelta.ZERO;
            }
        };
    }

    /**
     * Builds the Action-card blood surcharge of {@code Dorinha, a Confusa} ({@code 201794}):
     * action cards played from hand cost Dorinha 1 additional blood while ready.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier dorinhaActionCardSurcharge() {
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
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.card().isCrypt()
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                if (ctx.actionType() != null && ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                String type = ctx.card().get(Card.TYPE);
                if (type == null || type.isBlank()) {
                    return CostDelta.ZERO;
                }
                for (String segment : type.split("/")) {
                    if ("Action".equalsIgnoreCase(segment.trim())) {
                        return CostDelta.blood(1);
                    }
                }
                return CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the retrieve-political-card action of {@code Drozodny} ({@code 200389}): move a
     * political action card from your ash heap to your hand as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder drozodnyRetrievePoliticalAction() {
        String actionId = "200389:retrieve_political";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Drozodny: Move Political Action Card from Ash Heap to Hand (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            PlayerView ctrl = action.actingPlayer();
                            action.targetCard().ifPresent(card -> {
                                if (card instanceof CardView cv
                                        && cv.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.ASH_HEAP
                                        && ctrl.id().equals(cv.ownerId())) {
                                    cv.set(Attributes.INDEX, ctrl.hand().size());
                                    cv.moveTo(Region.HAND);
                                    ctrl.reconcile();
                                    if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    }
                                }
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject().map(actor -> av.game().view().player(actor.controllerId())
                                .ashHeap().stream()
                                .filter(CryptCardsD::isPoliticalActionCard)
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
                                && game.view().player(actor.controllerId()).ashHeap().stream()
                                        .anyMatch(CryptCardsD::isPoliticalActionCard)));
    }

    /**
     * Builds the directed Ventrue-theft action of {@code Drusilla Euphemia} ({@code 200390}):
     * take control of a ready Ventrue until the end of the turn as a directed action costing 2
     * blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder drusillaStealVentrueAction() {
        String actionId = "200390:steal_ventrue";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Drusilla Euphemia: Take Control of Ready Ventrue Until End of Turn (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .variableBloodCost((game, action) -> 2)
                        .resolveAction((game, action) -> {
                            View drusilla = action.actingMinion();
                            drusilla.markUsedThisTurn(actionId);
                            View target = action.targetMinion().orElse(null);
                            if (target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isContested()) {
                                return;
                            }
                            UUID newCtrl = drusilla.controllerId();
                            UUID oldCtrl = target.controllerId();
                            if (newCtrl != null && !newCtrl.equals(oldCtrl)) {
                                if (target.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()
                                        && oldCtrl != null) {
                                    target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, oldCtrl);
                                }
                                target.set(Attributes.CONTROLLER, newCtrl);
                                game.checkContest(target);
                                game.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(d -> CryptCardHelpers.findOtherPlayersReadyByClan(av.game(), d.controllerId(), "Ventrue"))
                                .orElse(List.of()))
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
                                && !CryptCardHelpers.findOtherPlayersReadyByClan(game, subject.controllerId(), "Ventrue").isEmpty()));
    }

private static List<UUID> findDonatienTargets(Game game, View donatien) {
        UUID ctrlId = donatien.controllerId();
        List<UUID> recorded = CryptCardHelpers.parseUuidCsv(donatien.optionalString(DONATIEN_FAILED_BLEEDERS).orElse(""));
        List<UUID> out = new ArrayList<>();
        for (UUID pid : recorded) {
            if (pid.equals(ctrlId)) {
                continue;
            }
            PlayerView p = game.view().player(pid);
            if (p != null && !p.isOusted()) {
                out.add(pid);
            }
        }
        return out;
    }

private static List<UUID> findHandCardsRequiringDiscipline(Game game, UUID controllerId, String disciplineKey) {
        if (controllerId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(controllerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> {
                            String req = card.get(disciplineKey);
                            return req != null && !req.isBlank();
                        })
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    private static List<UUID> findInPlayLocations(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findOpposingInPlayLocations(Game game, UUID actorCtrlId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    private static void detachFromCurrentHost(Game game, View attached) {
        attached.optionalId(Attributes.ATTACHED_TO)
                .filter(game::hasView)
                .map(game::getView)
                .ifPresent(oldHost -> oldHost.detachView(attached));
    }

    private static boolean violatesMinionEquipmentLimit(View minion, View equip) {
        Card card = equip.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        if (card.isVehicle()) {
            boolean hasVehicle = minion.attachedViews().stream()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .anyMatch(v -> v.optionalCard().map(Card::isVehicle).orElse(false));
            if (hasVehicle) {
                return true;
            }
        }
        String cid = card.id();
        if ("101073".equals(cid)) { // Laptop Computer: max 1 per minion ([TOM 19950407])
            return minion.attachedViews().stream()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .anyMatch(v -> cid.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }
        return false;
    }

private static List<UUID> findPreyDamagedReadyVampires(Game game, UUID controllerId) {
        PlayerView ctrl = controllerId != null ? game.view().player(controllerId) : null;
        if (ctrl == null || ctrl.preyId() == null) {
            return List.of();
        }
        UUID preyId = ctrl.preyId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) < v.integerValue(Attributes.CAPACITY, 0).value())
                .map(View::id)
                .toList();
    }

    private static ActionModifier interceptDirectedAtControlledCardOrMinion(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean directedAtControlled = action.targetMinion()
                        .filter(t -> isControlledTarget(t, ctrlId))
                        .isPresent()
                        || action.targetCard()
                                .filter(t -> isControlledTarget(t, ctrlId))
                                .isPresent()
                        || action.optionalId(Attributes.TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(t -> isControlledTarget(t, ctrlId))
                                .isPresent();
                return directedAtControlled ? delta : 0;
            }
        };
    }

    private static boolean isControlledTarget(View target, UUID ctrlId) {
        if (target == null || !ctrlId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        return target.isInPlay()
                || target.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED;
    }

    private static ActionModifier interceptDirectedAtControlledClan(String clan, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean matches = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .filter(t -> CardRequirements.isVampire().test(game, t))
                        .filter(t -> CardRequirements.hasClan(clan).test(game, t))
                        .isPresent();
                return matches ? delta : 0;
            }
        };
    }

private static ActionModifier interceptVsOlderVampire(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > blocker.integerValue(Attributes.CAPACITY, 0).value()
                        ? delta
                        : 0;
            }
        };
    }

private static boolean isDariusStealTarget(UUID actorCtrlId, View v) {
        if (v == null || !v.isInPlay() || v.isContested()) {
            return false;
        }
        if (actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        Card card = v.optionalCard().orElse(null);
        if (card == null || !CryptCardHelpers.isEquipmentCard(card)) {
            return false;
        }
        return card.weaponDefinition().isEmpty() && !card.isVehicle() && !card.isElectronic();
    }

private static boolean isPoliticalActionCard(View v) {
        return v.optionalCard()
                .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

private static boolean isPureLocationCard(View v) {
        return v.optionalCard()
                .map(c -> c.isLocation() && !CryptCardHelpers.isEquipmentCard(c))
                .orElse(false);
    }

private static boolean isReadyOpposingAlly(Game game, UUID actorCtrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isAlly().test(game, v);
    }

/**
     * Builds the directed-action stealth ability of {@code Dr. Julius Sutphen (ADV)}
     * ({@code 200379}): during a directed action, burn 1 blood to get {@code +1} stealth.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder juliusAdvBurnBloodForStealth() {
        return GameActionDefinitionBuilder.create("200379:directed_stealth")
                .name("Dr. Julius Sutphen (ADV): Burn 1 Blood for +1 Stealth (Directed Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentAction()
                                .filter(ActionView::isDirected)
                                .filter(a -> provider.id().equals(a.actingMinionId()))
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .filter(a -> a.intercept() >= a.stealth())
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(julius -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (julius.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(julius, 1);
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

/**
     * Builds the {@code [MERGED]} conditional strength bonus of {@code Dr. Julius Sutphen (ADV)}
     * ({@code 200379}): {@code +1} strength in combat with a Camarilla vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect juliusAdvMergedCamarillaStrength() {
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
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)
                        || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return value;
                }
                View opp = game.getView(oppId);
                if (!CardRequirements.isVampire().test(game, opp)
                        || opp.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Dr. Julius Sutphen (MERGED: +1 strength vs Camarilla)");
            }
        };
    }

/**
     * Builds the Ally/Retainer Necromancy/Giovanni cost discount of {@code Dr. Oliver Genet}
     * ({@code 200382}): allies and retainers requiring Necromancy or Giovanni cost Oliver 1 fewer
     * blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier oliverGenetDiscount() {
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
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.card().isCrypt()
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                String type = ctx.card().get(Card.TYPE);
                if (type == null || (!type.contains("Ally") && !type.contains("Retainer"))) {
                    return CostDelta.ZERO;
                }
                boolean matchesNec = ctx.card().get(Disciplines.NECROMANCY) != null
                        && !ctx.card().get(Disciplines.NECROMANCY).isBlank();
                boolean matchesGio = "Giovanni".equalsIgnoreCase(ctx.card().get(Card.CLAN));
                if (!matchesNec && !matchesGio) {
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
     * Builds an innate {@link CombatEffectDefinition.Builder} granting 1 optional maneuver once per
     * combat for {@code bloodCost} blood (e.g. {@code Don Cruez, The Idealist}).
     *
     * @param cardId    vampire KRCG card ID
     * @param bloodCost blood cost per maneuver
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder oncePerCombatBloodManeuver(String cardId, int bloodCost) {
        return CombatEffectDefinition.builder(cardId + ":combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder(cardId + ":maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(bloodCost)
                        .build());
    }

    private static CombatModifier rangedStrikeStealBloodBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int stealBloodStrikeBonus(
                    Game game, View source, View striker, View strikeSource, String strikeId) {
                if (!source.id().equals(striker.id())) {
                    return 0;
                }
                if (strikeId != null && !strikeId.isBlank()) {
                    Optional<CombatEffectDefinition> directDef = game.combatEffectDefinitions().findById(strikeId);
                    if (directDef.isPresent()) {
                        boolean ranged = directDef.get().strikeDefinition()
                                .map(sd -> sd.allowedRanges().contains(CombatRange.LONG))
                                .orElse(false);
                        return ranged ? delta : 0;
                    }
                }
                Card card = CryptCardHelpers.resolveStrikeCard(game, strikeSource, strikeId);
                boolean ranged = card != null && card.gameActions(game)
                        .anyMatch(d -> d.combatEffectDefinition()
                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                .map(sd -> (strikeId == null || strikeId.isBlank()
                                        || strikeId.equals(card.id())
                                        || strikeId.equals(sd.id())
                                        || strikeId.startsWith(d.combatEffectDefinition().get().id()))
                                        && sd.allowedRanges().contains(CombatRange.LONG))
                                .orElse(false));
                return ranged ? delta : 0;
            }
        };
    }

    private static TriggerDefinitionBuilder solomonGreyEnterPlayPoolTrigger() {
        return TriggerDefinitionBuilder.create("200383:enter_play_burn_pool")
                .name("Dr. Solomon Grey: Burn 1 Pool on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED)
                        .filter(v -> !v.optionalBoolean(SOLOMON_ENTER_PLAY_PAID, false))
                        .ifPresent(sol -> {
                            sol.set(SOLOMON_ENTER_PLAY_PAID, true);
                            UUID ctrlId = sol.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId != null) {
                                PlayerView ctrl = game.view().player(ctrlId);
                                if (ctrl != null && !ctrl.isOusted()) {
                                    StandardGameActions.payPool(game, ctrl, 1);
                                }
                            }
                        }));
    }

private static AttributeEffect strengthAfterRoundOne(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength after round 1 (" + cardName + ")",
                (game, combat, self, opp) -> combat.round() > 1);
    }

private static AttributeEffect strengthVsYoungerVampire(String cardName) {
        return CryptCardHelpers.combatStrengthDelta(1, "+1 strength vs younger vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && opp.integerValue(Attributes.CAPACITY, 0).value()
                                < self.integerValue(Attributes.CAPACITY, 0).value());
    }

/**
     * Builds the Vicissitude {@code [vic]} blood-cost discount of {@code The Dracon}
     * ({@code 200385}): cards requiring {@code [vic]} cost The Dracon 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier theDraconVicDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || context == null || context.payingMinion() == null || context.card() == null) {
                    return CostDelta.ZERO;
                }
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || !source.id().equals(context.payingMinion().id())
                        || context.card().isCrypt()
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                return context.card().get(Disciplines.VICISSITUDE) != null
                        ? CostDelta.blood(-1)
                        : CostDelta.ZERO;
            }
        };
    }

    private static ActionModifier titledBlockersInterceptDelta(int delta) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, blocker)
                        && CardRequirements.hasAnyActualTitle().test(game, blocker)
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Builds the unlock-phase animal-retainer-to-ally conversion ability of {@code Demdemeh}
     * ({@code 200333}): if any Gehenna events are in play during controller's unlock phase, move
     * an animal retainer on Demdemeh to controller's ready region as a 1-strength, 1-bleed Animal
     * ally (+1 strength while at 3+ life), preserving current &amp; starting life per
     * {@code [LSJ 20051116-1]/[LSJ 20081213-3]}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder demdemehConvertAnimalRetainer() {
        String actionId = "200333:convert_animal_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Demdemeh: Convert Animal Retainer to Animal Ally")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an animal retainer attached to Demdemeh")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.provider()
                                .map(CryptCardsD::findAttachedAnimalRetainers)
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && hasUncontestedGehennaEventInPlay(game)
                        && !findAttachedAnimalRetainers(provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(demdemeh -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(ret -> ret.isInPlay()
                                && !ret.isContested()
                                && findAttachedAnimalRetainers(demdemeh).contains(ret.id()))
                        .ifPresent(ret -> {
                            int currentLife = Math.max(1, ret.optionalInteger(Attributes.LIFE,
                                    ret.optionalCard()
                                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.LIFE))
                                            .orElse(1)));
                            int startingLife = ret.optionalCard()
                                    .map(c -> Math.max(1, CardCostCalculator.parsePrintedCost(c, Card.LIFE)))
                                    .orElse(currentLife);
                            demdemeh.detachView(ret);
                            ret.set(Card.TYPE, "Ally");
                            ret.set(Card.SUBTYPE, "Animal");
                            ret.set(Attributes.LIFE, currentLife);
                            ret.set(Attributes.STARTING_LIFE, startingLife);
                            ret.set(Attributes.STRENGTH, 1);
                            ret.set(Attributes.BLEED_AMOUNT, 1);
                            ret.set(Attributes.DEMDEMEH_CONVERTED_ALLY, true);
                            ret.set(Attributes.CONTROLLER, demdemeh.controllerId());
                            ret.set(Attributes.LOCKED, false);
                            ret.moveTo(Region.READY);
                            game.reconcile();
                        })));
    }

    private static List<UUID> findAttachedAnimalRetainers(View host) {
        return host.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && LibraryCombatHelpers.isAnimalRetainerCard(v))
                .map(View::id)
                .toList();
    }

    private static boolean hasUncontestedGehennaEventInPlay(Game game) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && v.optionalCard()
                        .map(c -> c.isGehenna() && "Event".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false));
    }

    /**
     * Builds the Sabbat blocker intercept ability of {@code DeSalle} ({@code 200337}): during an
     * action DeSalle attempts, each Sabbat vampire attempting to block him can burn 1 blood to
     * get {@code +1} intercept (repeatable whenever intercept is needed).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder desalleSabbatBlockerIntercept() {
        String actionId = "200337:sabbat_blocker_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name("DeSalle: Sabbat Blocker Burns 1 Blood for +1 Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !CardRequirements.isVampire().test(game, subject)
                            || !CardRequirements.hasSect(Sect.SABBAT).test(game, subject)
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && provider.id().equals(action.actingMinionId())
                            && Optional.of(subject.id()).equals(action.blockingMinionId())
                            && Optional.of(subject.controllerId()).equals(action.impulsePlayerId())
                            && action.stealth() > action.intercept();
                })
                .evaluate((game, av) -> av.subject().ifPresent(blocker -> {
                    if (blocker.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    ActionView action = game.view().mandatoryCurrentAction();
                    StandardGameActions.payBlood(blocker, 1);
                    action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    action.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    /**
     * Builds the prey-unlock marking ability of {@code Donatello Giovanni} ({@code 200366}):
     * during prey's unlock phase, choose a vampire controlled by a Methuselah other than your
     * predator; if it attempts to bleed before your next unlock phase, it moves 1 blood to
     * Donatello.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder donatelloMarkVampire() {
        String actionId = "200366:mark_vampire";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Donatello Giovanni: Mark Vampire During Prey's Unlock Phase")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire controlled by a Methuselah other than your predator")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(donatello -> findDonatelloMarkCandidates(av.game(), donatello.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null
                            && !ctrl.isOusted()
                            && Objects.equals(ctrl.preyId(), game.view().activePlayerId())
                            && !findDonatelloMarkCandidates(game, subject.id()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(donatello -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .ifPresent(targetId -> {
                            donatello.set(Attributes.DONATELLO_MARKED_VAMPIRE, targetId);
                            donatello.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findDonatelloMarkCandidates(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        UUID predatorId = ctrl.predatorId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> !Objects.equals(predatorId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the bleed-attempt blood-transfer trigger of {@code Donatello Giovanni}
     * ({@code 200366}): when the marked vampire attempts to bleed before Donatello's controller's
     * next unlock phase, it moves 1 blood to Donatello.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder donatelloBleedAttemptDrainTrigger() {
        return TriggerDefinitionBuilder.create("200366:bleed_attempt_drain")
                .name("Donatello Giovanni: Marked Vampire Moves 1 Blood to Donatello on Bleed Attempt")
                .onActionDeclared()
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(donatello -> {
                            UUID markedId = donatello.optionalId(Attributes.DONATELLO_MARKED_VAMPIRE).orElse(null);
                            if (markedId == null) {
                                return;
                            }
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action != null
                                    && action.actionKind() == ActionKind.BLEED
                                    && markedId.equals(action.actingMinionId())) {
                                View actor = action.actingMinion();
                                if (actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(actor, 1);
                                    StandardGameActions.gainBloodCapped(donatello, 1);
                                }
                            }
                        }));
    }

    /**
     * Builds the directed enter-combat action of {@code Dorka} ({@code 200370}): enter combat
     * with a ready minion controlled by your predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder dorkaEnterCombatAction() {
        return CryptCardHelpers.enterCombatAction(
                "200370",
                "Dorka: Enter Combat with Predator or Prey's Minion",
                0,
                0,
                (actor, target) -> {
                    if (!isMinion().test(actor.game(), target)) {
                        return false;
                    }
                    PlayerView ctrl = actor.game().view().player(actor.controllerId());
                    if (ctrl == null) {
                        return false;
                    }
                    UUID targetCtrl = target.optionalId(Attributes.CONTROLLER).orElse(null);
                    return Objects.equals(ctrl.predatorId(), targetCtrl)
                            || Objects.equals(ctrl.preyId(), targetCtrl);
                });
    }

    /**
     * Builds the employ-retainer stealth bonus of {@code Dovey Ebfwe} ({@code 200371}): {@code +1}
     * stealth when employing retainers.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier doveyEmployRetainerStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && ActionModifier.isEmployRetainerAction(game, action)
                        ? 1
                        : 0;
            }
        };
    }

    /**
     * Builds the non-locking blocker modifier of {@code Durga Syn} ({@code 200393}): Durga Syn
     * does not lock for blocking an ally or a vampire with capacity 4 or less.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier durgaSynNoLockBlocker() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                if (!source.id().equals(blocker.id())
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isContested()
                        || action == null) {
                    return false;
                }
                View actor = action.actingMinion();
                if (actor == null) {
                    return false;
                }
                if (CardRequirements.isAlly().test(game, actor)) {
                    return true;
                }
                return CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() <= 4;
            }
        };
    }

    /**
     * Builds the first-strike steal-equipment combat ability of {@code Durga Syn} ({@code 200393}):
     * burn 1 blood to strike: steal equipment with first strike.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder durgaSynStealEquipmentStrike() {
        String actionId = "200393:steal_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Durga Syn: Burn 1 Blood to Strike: Steal Equipment (First Strike)")
                .combat(CombatEffectDefinition.builder("200393:steal_equip_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder("200393:steal_equip_strike", StrikeKind.SPECIAL)
                                .allowedRanges(CombatRange.CLOSE)
                                .firstStrike(true)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                        return;
                                    }
                                    UUID equipId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    UUID opponentId = combat.opposingMinionId(striker.id());
                                    if (equipId == null || !game.hasView(equipId)) {
                                        return;
                                    }
                                    View equip = game.getView(equipId);
                                    if (!equip.isInPlay()
                                            || equip.isContested()
                                            || !opponentId.equals(equip.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                        return;
                                    }
                                    detachFromCurrentHost(game, equip);
                                    if (Boolean.parseBoolean(striker.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                            || violatesMinionEquipmentLimit(striker, equip)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, equip);
                                        return;
                                    }
                                    UUID prevCtrlId = equip.optionalId(Attributes.CONTROLLER).orElse(null);
                                    UUID newCtrlId = striker.controllerId();
                                    equip.set(Attributes.CONTROLLER, newCtrlId);
                                    striker.attachView(equip);
                                    game.checkContest(equip);
                                    if (prevCtrlId != null && !prevCtrlId.equals(newCtrlId)) {
                                        PlayerView prevCtrl = game.view().player(prevCtrlId);
                                        if (prevCtrl != null) {
                                            prevCtrl.reconcile();
                                        }
                                    }
                                    PlayerView newCtrl = game.view().player(newCtrlId);
                                    if (newCtrl != null) {
                                        newCtrl.reconcile();
                                    }
                                    game.reconcile();
                                })
                                .build()))
                .variableBloodCost((game, av) -> 1)
                .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentCombat()
                                        .map(c -> c.range() == CombatRange.CLOSE)
                                        .orElse(false)
                                && !LibraryCombatHelpers.opposingCombatantEquipment(game, subject).isEmpty()));
    }
}
