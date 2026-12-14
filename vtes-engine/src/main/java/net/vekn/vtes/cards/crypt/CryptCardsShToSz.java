package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
import net.vekn.vtes.effects.combat.CombatCondition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinition;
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
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsShToSz, 74 cards).
 */
public final class CryptCardsShToSz {

    private CryptCardsShToSz() {
    }

    /**
     * Registers part 1 of CryptCardsShToSz (44 cards: Sha-Ennu through Spleen, Georgio Gutterpunk).
     *
     * @param cards destination card map
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201270")
                        .name("Sha-Ennu (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.REGENT)
                        .disciplines("obf tha ANI AUS CHI VIC")
                        .bleed(3)
                        .actionModifier(shaEnnuCannotBeBlockedByCapAtMost3()));

        add(cards, CardBuilder.create("201271")
                        .name("Shaggydog (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf qui FOR PRO")
                        .blackHand()
                        .combatEffect(shaggydogFirstRoundPress()));

        add(cards, CardBuilder.create("201272")
                        .name("Shahara al-Rashwa (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre OBF SER"));

        add(cards, CardBuilder.create("201273")
                        .name("Shahid (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro OBF POT")
                        .providedGameAction(shahidUnlockHandSize()));

        add(cards, CardBuilder.create("201274")
                        .name("Shalmath (G6)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .gameAction(shalmathUnlockOncePerTurn()));

        add(cards, CardBuilder.create("201275")
                        .name("Shane Grimald (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom pot"));

        add(cards, CardBuilder.create("201276")
                        .name("Shannon Price, the Whisperer (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf"));

        add(cards, CardBuilder.create("201277")
                        .name("Shasa Abu Badr (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel for PRE")
                        .actionModifier(shasaAbuBadrPresenceBleed()));

        add(cards, CardBuilder.create("201278")
                        .name("Shawnda Dorrit (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("obt pot pre CEL"));

        add(cards, CardBuilder.create("201279")
                        .name("Sheela Na Gig (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("vis")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere antitribu")
                        .providedGameAction(sheelaLockForBleed()));

        add(cards, CardBuilder.create("201280")
                        .name("Sheila Mezarin (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("cel for AUS PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201281")
                        .name("Sheldon, Lord of the Clog (G1)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.JUSTICAR)
                        .disciplines("for ANI AUS OBF POT"));

        add(cards, CardBuilder.create("201282")
                        .name("Shemti (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("vic OBF POT PRE SER")
                        .trigger(shemtiDirectedDamageTrigger()));

        add(cards, CardBuilder.create("201283")
                        .name("Sheva Carr (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom")
                        .attributeEffect(shevaCarrStrengthEffect()));

        add(cards, CardBuilder.create("201284")
                        .name("Shiloh Marie, Vengeance (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI FOR PRO")
                        .gameAction(shilohRushYounger())
                        .providedGameAction(shilohUnlockDamage()));

        add(cards, CardBuilder.create("201285")
                        .name("The Siamese (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani pro PRE SPI")
                        .sterile()
                        .bleed(2));

        add(cards, CardBuilder.create("201612")
                        .name("Siarhei Levchenko (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot CEL PRE"));

        add(cards, CardBuilder.create("201286")
                        .name("Sigrid Bekker (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre AUS")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Nosferatu", 1)));

        add(cards, CardBuilder.create("201287")
                        .name("Silas (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom val FOR")
                        .providedGameAction(silasExtraDiscardAction()));

        add(cards, CardBuilder.create("201288")
                        .name("Silvia Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for vic ANI DOM NEC POT")
                        .strength(2)
                        .combatEffect(silviaPressCombatEffect()));

        add(cards, CardBuilder.create("201706")
                        .name("Silvian Popescu (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel PRE")
                        .providedGameAction(silvianUnlockBloodAbility()));

        add(cards, CardBuilder.create("201289")
                        .name("Sir Henry Johnson (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot pre"));

        add(cards, CardBuilder.create("201290")
                        .name("Sir Marriot D'Urban (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus obf ser PRE"));

        add(cards, CardBuilder.create("201291")
                        .name("Sir Ralph Hamilton (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel ser POT PRE")
                        .attributeEffect(ralphYoungerCamarillaStrength())
                        .actionModifier(CryptCardHelpers.defensiveClanBleedAura(1, "Ministry")));

        add(cards, CardBuilder.create("201292")
                        .name("Sir Walter Nash (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Chicago")
                        .disciplines("DOM FOR PRE"));

        add(cards, CardBuilder.create("201293")
                        .name("Sisocharis (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf pre"));

        add(cards, CardBuilder.create("201294")
                        .name("Sister Evelyn (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(3)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom"));

        add(cards, CardBuilder.create("201295")
                        .name("Skidmark (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot FOR OBF")
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "skidmarkDelayedReplacement",
                                "When Skidmark is acting, do not replace played cards until the end of the action")));

        add(cards, CardBuilder.create("201296")
                        .name("Skryta Zyleta (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pot pro CEL")
                        .blackHand());

        add(cards, CardBuilder.create("201297")
                        .name("Skulk (G5)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani OBF"));

        add(cards, CardBuilder.create("201298")
                        .name("Slag (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot")
                        .trigger(CryptCardHelpers.slagReferendumRevealTrigger()));

        add(cards, CardBuilder.create("201299")
                        .name("Smallpox Griet (G3)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("thn ANI CEL OBF POT")
                        .providedGameAction(smallpoxUnlockDamage())
                        .trigger(smallpoxGrietCombatDamageTrigger())
                        .trigger(smallpoxPoxCleanupOnStateCheckTrigger())
                        .trigger(smallpoxPoxCleanupOnLeaveReadyTrigger()));

        add(cards, CardBuilder.create("201300")
                        .name("Smash (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre"));

        add(cards, CardBuilder.create("201301")
                        .name("Smudge the Ignored (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .attributeEffect(smudgeDiablerieStrengthEffect())
                        .trigger(smudgeDiablerieTrigger()));

        add(cards, CardBuilder.create("201302")
                        .name("Sobayifa (G3)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("aus pot pro spi ANI PRE"));

        add(cards, CardBuilder.create("201303")
                        .name("Socrate Cidibe (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani ABO FOR"));

        add(cards, CardBuilder.create("201304")
                        .name("Soldat (G3)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom obf POT PRO")
                        .blackHand()
                        .combatEffect(soldatManeuverEffect())
                        .providedGameAction(soldatBurnEdgeForManeuver()));

        add(cards, CardBuilder.create("201305")
                        .name("Solomon Batanea (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("nec AUS FOR")
                        .providedGameAction(solomonBataneaDrainPreyUncontrolled()));

        add(cards, CardBuilder.create("201306")
                        .name("Sonja Blue (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pot CEL FOR PRE")
                        .gameAction(sonjaBlueRemoveTitleAction())
                        .providedGameAction(sonjaBluePredatorStealAction()));

        add(cards, CardBuilder.create("201307")
                        .name("Sophia Watson (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pro ANI FOR"));

        add(cards, CardBuilder.create("201308")
                        .name("Spider (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani for CEL PRO")
                        .combatEffect(spiderStealWeaponStrike()));

        add(cards, CardBuilder.create("201309")
                        .name("Spider-Killer (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus cel ANI CHI FOR OBF")
                        .stealth(1));

        add(cards, CardBuilder.create("201310")
                        .name("Spiridonas (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Athens")
                        .disciplines("pot pre DOM THA")
                        .gameAction(spiridonasBurnForBleed()));

        add(cards, CardBuilder.create("201311")
                        .name("Spleen, Georgio Gutterpunk (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi"));
    }

    /**
     * Registers part 2 of CryptCardsShToSz (30 cards: Sreelekha through Szechenyi Jolán, Mother of Horrors).
     *
     * @param cards destination card map
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201687")
                        .name("Sreelekha (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ANI FOR OBF PRE")
                        .bleed(2)
                        .attributeEffect(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 1));

        add(cards, CardBuilder.create("201652")
                        .name("Sri Sansa (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus tha DOM")
                        .providedGameAction(sriSansaUnlockTransfer()));

        add(cards, CardBuilder.create("201312")
                        .name("Stanislava (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("ANI CEL DOM FOR PRO")
                        .bleed(3)
                        .actionModifier(CryptCardHelpers.cannotBeBlockedByAllies())
                        .combatModifier(suppressOpposingRetainersInCombat()));

        add(cards, CardBuilder.create("201313")
                        .name("Stavros (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("dem AUS OBF PRE"));

        add(cards, CardBuilder.create("201314")
                        .name("Stefano Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot pre DOM")
                        .gameAction(burnBloodForVote(
                                "201314", "Stefano Giovanni", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201315")
                        .name("Stephen Bateson (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus tha vic")
                        .stealth(1)
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Tremere", 1)));

        add(cards, CardBuilder.create("201316")
                        .name("Stephen Milliner (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pre"));

        add(cards, CardBuilder.create("201317")
                        .name("Steve Booth (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre pro CEL"));

        add(cards, CardBuilder.create("201318")
                        .name("Stick (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI"));

        add(cards, CardBuilder.create("201319")
                        .name("Stravinsky (G2)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Mexico City")
                        .disciplines("pot ANI AUS VIC")
                        .bleed(2)
                        .actionModifier(stravinskyBleedVsYoungerTzimisce()));

        add(cards, CardBuilder.create("201320")
                        .name("Strohmann (G5)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Berlin")
                        .disciplines("dom ANI OBF POT THA")
                        .bleed(2)
                        .costModifier(strohmannAuspexReactionTax()));

        add(cards, CardBuilder.create("201321")
                        .name("Styles Margs (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("ani CEL PRO")
                        .trigger(stylesMargsBloodHuntVotesForTrigger()));

        add(cards, CardBuilder.create("201322")
                        .name("Suhailah (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cairo")
                        .disciplines("pot ser FOR OBF")
                        .bleed(2)
                        .actionModifier(suhailahPreyPrinceOrJusticarStealth()));

        add(cards, CardBuilder.create("201323")
                        .name("Sukainah (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(3)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus qui")
                        .bloodCursed());

        add(cards, CardBuilder.create("201569")
                        .name("Sully (G6)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201324")
                        .name("Sundervere, The Devil Brahmin (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf AUS PRE SER THA")
                        .redList()
                        .bleed(2)
                        .trigger(sundervereBurnPoolOnBurnTrigger())
                        .providedGameAction(sundervereBurnBloodForBleed()));

        add(cards, CardBuilder.create("201325")
                        .name("Sundown (G3)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf pre ANI POT")
                        .providedGameAction(sundownPollingVote()));

        add(cards, CardBuilder.create("201326")
                        .name("Sundown (G3 ADV)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre ANI POT")
                        .advanced()
                        .providedGameAction(sundownAdvMergedAbstain()));

        add(cards, CardBuilder.create("201773")
                        .name("Surapong (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani")
                        .path("Caine"));

        add(cards, CardBuilder.create("201688")
                        .name("Susie Kano (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani dom"));

        add(cards, CardBuilder.create("201327")
                        .name("Sutekh, The Dark God (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(11)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("cel pot NEC OBF PRE SER")
                        .bleed(2)
                        .trigger(sutekhMummyRecruitPoolTrigger())
                        .providedGameAction(sutekhUnlockMoveBlood()));

        add(cards, CardBuilder.create("201774")
                        .name("Suwira (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("pre")
                        .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201328")
                        .name("Suzanne Kadim (G3)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf CEL PRE")
                        .bleed(2));

        add(cards, CardBuilder.create("201570")
                        .name("Sybren van Oosten (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Rotterdam")
                        .disciplines("dom tha FOR PRE")
                        .providedGameAction(sybrenOptionalUnlock()));

        add(cards, CardBuilder.create("201816")
                        .name("Sydnelson (G7)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("S\u00e3o Jo\u00e3o de Meriti")
                        .disciplines("dom FOR PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201816:end_combat")
                                .name("Sydnelson: Lock to End Combat Between Other Methuselahs' Vampires")
                                .use()
                                .allowOutOfTurn()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay()
                                            || provider.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, provider)
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalBoolean(Attributes.LOCKED, false)
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().currentWindow() != GameWindow.COMBAT_BEFORE_RANGE
                                            || game.view().currentGameAction().isPresent()) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                                        return false;
                                    }
                                    View acting = combat.actingMinion();
                                    View defending = combat.defendingMinion();
                                    return acting != null && defending != null
                                            && isVampire().test(game, acting)
                                            && isVampire().test(game, defending)
                                            && !subject.id().equals(acting.controllerId())
                                            && !subject.id().equals(defending.controllerId());
                                })
                                .evaluate((game, actionView) -> actionView.provider()
                                        .filter(sydnelson -> sydnelson.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !sydnelson.isAnyContested()
                                                && !CombatModifier.isPermanentSuppressed(game, sydnelson)
                                                && !sydnelson.optionalBoolean(Attributes.LOCKED, false))
                                        .ifPresent(sydnelson -> game.view().currentCombat()
                                                .filter(combat -> combat.step() == CombatStep.BEFORE_RANGE)
                                                .ifPresent(combat -> {
                                                    sydnelson.set(Attributes.LOCKED, true);
                                                    combat.enterEndOfCombat();
                                                    game.reconcile();
                                                })))));

        add(cards, CardBuilder.create("201329")
                        .name("Sylvester Simms (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani dom pre AUS OBF")
                        .trigger(sylvesterEnterTorporTrigger()));

        add(cards, CardBuilder.create("201330")
                        .name("Sylvie Helgon (G6)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(9)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus vic ANI PRE PRO SPI")
                        .sterile()
                        .providedGameAction(sylvieHelgonDiscardPolAction()));

        add(cards, CardBuilder.create("201331")
                        .name("Synesios (G2)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("obf ser POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .providedGameAction(synesiosOotBonusMasterAction()));

        add(cards, CardBuilder.create("201332")
                        .name("Synner-G (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro CEL OBF")
                        .providedGameAction(synnerGUnlock()));

        add(cards, CardBuilder.create("201333")
                        .name("Szechenyi Jol\u00e1n, Mother of Horrors (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel for pro ANI AUS VIC")
                        .trigger(jolanRecruitEmployUnlockTrigger())
                        .providedGameAction(jolanDiscardUnlock()));
    }

    private static final String JOLAN_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jolanUnlockReady");
    private static final String SMALLPOX_LAST_HAND_ROUND = "smallpoxLastHandRound";
    /** Persistent pox counter attribute placed on minions by {@code Smallpox Griet} ({@code 201299}). */
    public static final String SMALLPOX_POX_COUNTERS = "smallpoxPoxCounters";
    private static final String SUNDOWN_USED_REF = "usedRef:201325";
    /** Direction argument key for {@code Sutekh, The Dark God} ({@code 201327}). */
    public static final String SUTEKH_DIRECTION = "sutekhDirection";
    /** Turn-scoped marker on {@code Synesios} ({@code 201331}) armed as an OOT Master is played. */
    public static final String SYNESIOS_OOT_READY = Attributes.SYNESIOS_OOT_READY;

    /**
     * Builds an innate vampire polling-step ability that burns {@code bloodCost} blood to gain
     * {@code +voteBonus} votes during the polling step of a non-auto-passing political action
     * referendum ({@code [PIB 20150105]} / {@code [LSJ 19980107]}).
     *
     * @param cardId    vampire KRCG card ID
     * @param vampName  vampire display name
     * @param bloodCost blood burned per activation
     * @param voteBonus votes granted
     * @param limit     usage cadence ({@link CryptCardHelpers.UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder burnBloodForVote(
            String cardId, String vampName, int bloodCost, int voteBonus, CryptCardHelpers.UsageLimit limit) {
        String actionId = cardId + ":burn_vote";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + voteBonus + " Vote")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(bloodCost),
                        hasActivePoliticalReferendum(),
                        inReferendumState(ReferendumState.POLLING),
                        CryptCardHelpers.withinUsageLimit(actionId, limit),
                        (game, vamp) -> {
                            if (vamp == null
                                    || vamp.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, vamp)
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && !ref.isBloodHunt()
                                    && ref.state() == ReferendumState.POLLING
                                    && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    && Optional.of(vamp.controllerId()).equals(ref.impulsePlayerId());
                        }))
                .evaluate((game, av) -> av.subject()
                        .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !vamp.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, vamp)
                                && vamp.optionalInteger(Attributes.BLOOD, 0) >= bloodCost)
                        .ifPresent(vamp -> game.view().currentReferendum()
                                .filter(ref -> !ref.isBloodHunt()
                                        && ref.state() == ReferendumState.POLLING
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                .ifPresent(ref -> {
                                    StandardGameActions.payBlood(vamp, bloodCost);
                                    ref.addMinionBonusVotes(vamp.id(), voteBonus);
                                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                    CryptCardHelpers.recordUsage(game, vamp, actionId, limit);
                                })));
    }

private static void clearPoxCountersIfNoReadySmallpox(Game game) {
        boolean smallpoxReady = game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v)
                        && "201299".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!smallpoxReady) {
            game.views()
                    .filter(v -> v.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0)
                    .toList()
                    .forEach(v -> v.set(SMALLPOX_POX_COUNTERS, (String) null));
        }
    }

private static List<UUID> findCombatBlackHandVampires(Game game) {
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        return Stream.of(combat.actingMinionId(), combat.defendingMinionId())
                .filter(id -> id != null && game.hasView(id))
                .map(game::getView)
                .filter(v -> CardRequirements.isVampire().test(game, v)
                        && CardRequirements.isBlackHand().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findNonAbstainingReadyVampires(Game game) {
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherControlledMinistry(Game game, View sutekh, String dir) {
        UUID ctrlId = sutekh.controllerId();
        boolean fromSutekh = !"to_sutekh".equals(dir);
        if (fromSutekh && sutekh.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return List.of();
        }
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(sutekh.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Ministry").test(game, v))
                .filter(v -> fromSutekh || v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static List<UUID> findPoliticalActionCardsInHand(Game game, UUID ctrlId) {
        if (game == null || ctrlId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

private static boolean isMortalOrMageAlly(View v) {
        if (!v.optionalCard().map(Card::isAlly).orElse(false)) {
            return false;
        }
        String sub = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return sub.equalsIgnoreCase("Mortal") || sub.equalsIgnoreCase("Mage");
    }

private static boolean isOtherReadyControlledVampire(Game game, View self, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !v.id().equals(self.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && self.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v);
    }

/**
     * Builds the discard-phase unlock ability of {@code Szechenyi Jolán, Mother of Horrors}
     * ({@code 201333}) after performing a successful recruit or employ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder jolanDiscardUnlock() {
        return GameActionDefinitionBuilder.create("201333:discard_unlock")
                .name("Szechenyi Jolán: Unlock During Discard Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(JOLAN_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.DISCARD
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider()
                        .filter(jolan -> jolan.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !jolan.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, jolan)
                                && jolan.optionalBoolean(Attributes.LOCKED, false)
                                && jolan.optionalBoolean(JOLAN_UNLOCK_READY, false))
                        .ifPresent(jolan -> {
                            jolan.set(JOLAN_UNLOCK_READY, (String) null);
                            jolan.set(Attributes.LOCKED, false);
                        }));
    }

private static TriggerDefinitionBuilder jolanRecruitEmployUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201333:recruit_employ_unlock")
                .name("Szechenyi Jolán: Arm Discard-Phase Unlock After Successful Recruit or Employ")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(jolan -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (CryptCardHelpers.isSuccessful(context) && action != null
                                    && jolan.id().equals(action.actingMinionId())
                                    && ActionModifier.isRecruitOrEmployAction(game, action)) {
                                jolan.set(JOLAN_UNLOCK_READY, true);
                            }
                        }));
    }

/**
     * Builds the conditional {@code +1} strength bonus of {@code Sir Ralph Hamilton}
     * ({@code 201291}) in combat with a younger Camarilla vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect ralphYoungerCamarillaStrength() {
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
                if (host == null || host.isContested() || host.game() == null) {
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
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, opp)
                        || opp.integerValue(Attributes.CAPACITY, 0).value()
                                >= host.integerValue(Attributes.CAPACITY, 0).value()) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Sir Ralph Hamilton (+1 strength vs younger Camarilla)");
            }
        };
    }

/**
     * Builds the round-1 optional press combat effect of {@code Shaggydog} ({@code 201271}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder shaggydogFirstRoundPress() {
        return CombatEffectDefinition.builder("201271:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201271:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1)
                        .build());
    }

/**
     * Builds the once-per-turn unlock ability of {@code Shalmath} ({@code 201274}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shalmathUnlockOncePerTurn() {
        String actionId = "201274:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shalmath: Unlock Once Each Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && !subject.isUsedThisTurn(actionId)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject()
                        .filter(shalmath -> shalmath.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !shalmath.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, shalmath)
                                && shalmath.optionalBoolean(Attributes.LOCKED, false)
                                && !shalmath.isUsedThisTurn(actionId))
                        .ifPresent(shalmath -> {
                            shalmath.set(Attributes.LOCKED, false);
                            shalmath.markUsedThisTurn(actionId);
                        }));
    }

/**
     * Builds the lock-for-bleed ability of {@code Sheela Na Gig} ({@code 201279}): during a bleed
     * action, lock Sheela (even in torpor per {@code [LSJ 20011022]}) to give an acting
     * Tremere antitribu you control +1 bleed ({@code [ANK 20231124]} / {@code [LSJ 19970718]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sheelaLockForBleed() {
        String actionId = "201279:lock_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sheela Na Gig: Lock to Give Acting Tremere antitribu +1 Bleed")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !isPreResolutionBleedState(action.state())
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return provider.controllerId()
                            .equals(actor.optionalId(Attributes.CONTROLLER).orElse(null))
                            && hasClan("Tremere antitribu").test(game, actor);
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sheela -> sheela.isInPlay()
                                && !sheela.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sheela)
                                && !sheela.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(sheela -> game.view().currentAction()
                                .filter(action -> action.actionKind() == ActionKind.BLEED
                                        && isPreResolutionBleedState(action.state()))
                                .ifPresent(action -> {
                                    sheela.set(Attributes.LOCKED, true);
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                                })));
    }

    private static boolean isPreResolutionBleedState(ActionState state) {
        return state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || state == ActionState.MODIFY_ACTION
                || state == ActionState.SELECT_BLOCKERS
                || state == ActionState.BLOCK_ATTEMPT
                || state == ActionState.BLOCKS_DECLINED;
    }

private static TriggerDefinitionBuilder shemtiDirectedDamageTrigger() {
        return TriggerDefinitionBuilder.create("201282:directed_action_damage")
                .name("Shemti: Minion Takes 1 Environmental Damage After Directed Action Against Controller")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v)
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(shemti -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null || !action.isDirected()) {
                                return;
                            }
                            View actor = action.actingMinion();
                            UUID targetPid = ActionModifier.resolveDirectedTargetPlayerId(action);
                            UUID shemtiCtrl = shemti.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (actor != null && targetPid != null && shemtiCtrl != null
                                    && shemtiCtrl.equals(targetPid)) {
                                net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(
                                        game, shemti, actor, 1, false);
                            }
                        }));
    }

/**
     * Builds the {@code +1 strength} vs Lasombra effect of {@code Sheva Carr} ({@code 201283}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect shevaCarrStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Sheva Carr (vs Lasombra)",
                (game, opp) -> hasClan("Lasombra").test(game, opp));
    }

/**
     * Builds the enter-combat action of {@code Shiloh Marie, Vengeance} ({@code 201284}): enter
     * combat with a younger vampire as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shilohRushYounger() {
        return CryptCardHelpers.enterCombatAction(
                "201284", "Shiloh Marie, Vengeance: Enter Combat with Younger Vampire", 0, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

/**
     * Builds the mandatory unlock-phase ability of {@code Shiloh Marie, Vengeance}
     * ({@code 201284}): if ready during your unlock phase, another ready vampire you control takes
     * 1 unpreventable damage.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shilohUnlockDamage() {
        String actionId = "201284:unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shiloh Marie, Vengeance: Deal 1 Unpreventable Damage to Another Controlled Vampire")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(shiloh -> av.game().views()
                                .filter(v -> isOtherReadyControlledVampire(av.game(), shiloh, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && game.views().anyMatch(v -> isOtherReadyControlledVampire(game, provider, v)))
                .evaluate((game, av) -> av.provider()
                        .filter(shiloh -> shiloh.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !shiloh.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, shiloh)
                                && !shiloh.isUsedThisTurn(actionId))
                        .ifPresent(shiloh -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(target -> isOtherReadyControlledVampire(game, shiloh, target))
                                .ifPresent(target -> {
                                    shiloh.markUsedThisTurn(actionId);
                                    CryptCardHelpers.applyOneDamageToMinion(game, target);
                                })));
    }

/**
     * Builds the discard-phase ability of {@code Silas} ({@code 201287}): if ready during
     * controller's discard phase, burn 1 blood to grant +1 discard phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder silasExtraDiscardAction() {
        String actionId = "201287:discard_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silas: Burn 1 Blood for +1 Discard Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && game.view().currentWindow() == GameWindow.DISCARD_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider()
                        .filter(silas -> silas.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !silas.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, silas)
                                && !silas.isUsedThisTurn(actionId)
                                && silas.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .ifPresent(silas -> {
                            StandardGameActions.payBlood(silas, 1);
                            PlayerView ctrl = game.view().player(silas.controllerId());
                            ctrl.set(Attributes.DISCARD_ACTIONS,
                                    ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) + 1);
                            silas.markUsedThisTurn(actionId);
                        }));
    }

/**
     * Builds the once-per-combat optional press of {@code Silvia Giovanni} ({@code 201288}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder silviaPressCombatEffect() {
        return CombatEffectDefinition.builder("201288:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201288:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the ability of {@code Silvian Popescu} ({@code 201706}): during your unlock phase
     * (even if Silvian is in torpor), move 1 blood from a Prince you control to Silvian.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder silvianUnlockBloodAbility() {
        String actionId = "201706:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silvian Popescu: Move 1 Blood from Controlled Prince")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .candidates(av -> av.provider().map(silvian -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> !v.id().equals(silvian.id()))
                                .filter(v -> silvian.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> CardRequirements.hasTitle(Title.PRINCE).test(av.game(), v))
                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                && !v.id().equals(provider.id())
                                && subject.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isVampire().test(game, v)
                                && CardRequirements.hasTitle(Title.PRINCE).test(game, v)
                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                .evaluate((game, av) -> av.provider()
                        .filter(silvian -> silvian.isInPlay()
                                && !silvian.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, silvian)
                                && !silvian.isUsedThisTurn(actionId))
                        .ifPresent(silvian -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(prince -> prince.isInPlay()
                                        && !prince.isAnyContested()
                                        && !prince.id().equals(silvian.id())
                                        && silvian.controllerId().equals(prince.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && isVampire().test(game, prince)
                                        && CardRequirements.hasTitle(Title.PRINCE).test(game, prince)
                                        && prince.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(prince -> {
                                    StandardGameActions.payBlood(prince, 1);
                                    StandardGameActions.gainBloodCapped(silvian, 1);
                                    silvian.markUsedThisTurn(actionId);
                                })));
    }

private static TriggerDefinitionBuilder smallpoxGrietCombatDamageTrigger() {
        return TriggerDefinitionBuilder.create("201299:consecutive_round_hand_damage_pox")
                .name("Smallpox Griet: Place Pox Counter on Consecutive-Round Hand Damage")
                .onCombatDamageInflicted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(smallpox -> {
                            CombatView combat = CryptCardHelpers.resolveCombat(game, context);
                            UUID targetId = context.subjectId();
                            if (combat == null || targetId == null || !game.hasView(targetId)
                                    || !context.isHandDamage()
                                    || !context.inflictorId().filter(smallpox.id()::equals).isPresent()) {
                                return;
                            }
                            View target = game.getView(targetId);
                            int round = combat.round();
                            int lastRound = combat.optionalInteger(
                                    SMALLPOX_LAST_HAND_ROUND, -1);
                            if (lastRound == round - 1) {
                                target.set(SMALLPOX_POX_COUNTERS,
                                        target.optionalInteger(SMALLPOX_POX_COUNTERS, 0) + 1);
                            }
                            combat.set(SMALLPOX_LAST_HAND_ROUND, round);
                        }));
    }

private static TriggerDefinitionBuilder smallpoxPoxCleanupOnLeaveReadyTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_leave_ready")
                .name("Smallpox Griet: Burn Pox Counters When Leaving Ready")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

private static TriggerDefinitionBuilder smallpoxPoxCleanupOnStateCheckTrigger() {
        return TriggerDefinitionBuilder.create("201299:pox_cleanup_state_check")
                .name("Smallpox Griet: Burn Pox Counters When Not Ready")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> clearPoxCountersIfNoReadySmallpox(game));
    }

/**
     * Builds the mandatory unlock-phase environmental damage game action provided by
     * {@code Smallpox Griet} ({@code 201299}): each in-play minion with one or more pox counters
     * takes 1 environmental damage during its controller's unlock phase ({@code [RTR 19970630]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder smallpoxUnlockDamage() {
        String actionId = "201299:pox_unlock_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Smallpox Griet: Take 1 Damage From Pox Counter")
                .use()
                .mandatory()
                .assignable(CardRequirements.isMinion())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.isInPlay()
                        && !subject.isAnyContested()
                        && subject.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0
                        && !subject.isUsedThisTurn(actionId)
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && subject.optionalId(Attributes.CONTROLLER)
                                .filter(ctrlId -> ctrlId.equals(game.view().activePlayerId()))
                                .isPresent())
                .evaluate((game, av) -> av.provider()
                        .filter(smallpox -> smallpox.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !smallpox.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, smallpox))
                        .ifPresent(smallpox -> av.subject()
                                .filter(infected -> infected.isInPlay()
                                        && !infected.isAnyContested()
                                        && infected.optionalInteger(SMALLPOX_POX_COUNTERS, 0) > 0
                                        && !infected.isUsedThisTurn(actionId))
                                .ifPresent(infected -> {
                                    infected.markUsedThisTurn(actionId);
                                    if (CardRequirements.isVampire().test(game, infected)
                                            && infected.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                                        if (!CombatModifier.isImmuneToSourceDamage(game, infected, smallpox)
                                                && infected.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(infected, 1);
                                        }
                                    } else {
                                        net.vekn.vtes.effects.standard.MinionActionResolvers.inflictNonCombatDamage(
                                                game, smallpox, infected, 1, false);
                                    }
                                })));
    }

/**
     * Builds the permanent post-diablerie strength bonus of {@code Smudge the Ignored}
     * ({@code 201301}): +1 strength after diablerizing an older vampire for the first time.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect smudgeDiablerieStrengthEffect() {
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
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isAnyContested()
                        || (host.game() != null && CombatModifier.isPermanentSuppressed(host.game(), host))
                        || !host.optionalBoolean(Attributes.SMUDGE_DIABLERIE_BONUS, false)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength (Smudge diablerie)");
            }
        };
    }

private static TriggerDefinitionBuilder smudgeDiablerieTrigger() {
        return TriggerDefinitionBuilder.create("201301:diablerie_older_strength")
                .name("Smudge the Ignored: +1 Strength After Diablerizing Older Vampire")
                .onDiablerieCompleted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(smudge -> {
                            if (context.victimCapacity() > smudge.integerValue(Attributes.CAPACITY, 0).value()) {
                                smudge.set(Attributes.SMUDGE_DIABLERIE_BONUS, true);
                            }
                        }));
    }

/**
     * Builds the Edge-burning maneuver-granting ability of {@code Soldat} ({@code 201304}): burn
     * The Edge to give any Black Hand vampire in combat an optional maneuver.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder soldatBurnEdgeForManeuver() {
        return GameActionDefinitionBuilder.create("201304:edge_black_hand_maneuver")
                .name("Soldat: Burn The Edge to Give a Black Hand Vampire an Optional Maneuver")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .candidates(av -> findCombatBlackHandVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && (combat.step() == CombatStep.BEFORE_RANGE || combat.step() == CombatStep.DETERMINE_RANGE)
                            && !findCombatBlackHandVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider()
                        .filter(soldat -> soldat.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !soldat.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, soldat))
                        .ifPresent(soldat -> game.view().currentCombat()
                                .filter(combat -> combat.step() == CombatStep.BEFORE_RANGE
                                        || combat.step() == CombatStep.DETERMINE_RANGE)
                                .ifPresent(combat -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .filter(tid -> findCombatBlackHandVampires(game).contains(tid))
                                        .ifPresent(targetId -> {
                                            if (!soldat.controllerId().equals(
                                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                                                return;
                                            }
                                            game.view().clearEdge();
                                            CryptCardHelpers.grantTimedCombatEffectUse(game, combat,
                                                    "201304:maneuver_effect", targetId, soldat.id(), "201304");
                                        }))));
    }

/**
     * Builds the maneuver combat effect definition used by {@code Soldat} ({@code 201304}) when
     * burning The Edge to grant any Black Hand vampire an optional maneuver.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder soldatManeuverEffect() {
        return CombatEffectDefinition.builder("201304:maneuver_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("201304:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .usableWhen((game, combat, minion, source) -> source != null
                                && source.optionalBoolean(CryptCardHelpers.GRANT_ACTIVE_ATTR, false))
                        .build());
    }

/**
     * Builds the once-per-turn bleed boost ability of {@code Spiridonas} ({@code 201310}): burn
     * {@code X+2} blood to get {@code +X} bleed for the current action ({@code [SFC 19960819]} /
     * {@code [ANK 20180719-4]}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder spiridonasBurnForBleed() {
        String actionId = "201310:burn_for_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Spiridonas: Burn X+2 Blood for +X Bleed")
                .use()
                .allowOutOfTurn()
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0) - 2))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, subject)
                                    || subject.isUsedThisTurn(actionId)
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 3
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            GameWindow win = game.view().currentWindow();
                            if (win != GameWindow.ACTION_DECLARATION && win != GameWindow.REACTION_WINDOW) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            return act != null
                                    && subject.id().equals(act.actingMinionId())
                                    && act.actionKind() == net.vekn.vtes.enums.ActionKind.BLEED
                                    && isPreResolutionBleedState(act.state())
                                    && Optional.of(subject.controllerId()).equals(act.impulsePlayerId());
                        }))
                .evaluate((game, av) -> av.subject()
                        .filter(spir -> spir.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !spir.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, spir)
                                && !spir.isUsedThisTurn(actionId))
                        .ifPresent(spir -> game.view().currentAction()
                                .filter(act -> spir.id().equals(act.actingMinionId())
                                        && act.actionKind() == ActionKind.BLEED
                                        && isPreResolutionBleedState(act.state()))
                                .ifPresent(act -> {
                                    int x = av.optionalInteger(Attributes.AMOUNT, 0);
                                    int cost = x + 2;
                                    if (x < 1 || spir.optionalInteger(Attributes.BLOOD, 0) < cost) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(spir, cost);
                                    act.set(Attributes.BLEED_AMOUNT,
                                            act.optionalInteger(Attributes.BLEED_AMOUNT, 0) + x);
                                    spir.markUsedThisTurn(actionId);
                                })));
    }

/**
     * Builds the unlock-phase transfer ability of {@code Sri Sansa} ({@code 201652}): move 1 blood
     * or life between Sri (even in torpor) and a controlled mortal or mage ally (respecting
     * capacity and starting life; burns ally if its last life is moved).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sriSansaUnlockTransfer() {
        String actionId = "201652:unlock_transfer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sri Sansa: Move 1 Blood/Life Between Sri and Controlled Mortal/Mage Ally")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD, EntityType.MINION)
                        .candidates(av -> av.provider().map(sri -> av.game().views()
                                .filter(v -> isSriSansaTargetAlly(sri, v))
                                .filter(v -> canSriTransferToAlly(sri, v) || canSriTransferFromAlly(v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> av.provider().map(sri -> {
                            View chosenAlly = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(av.game()::hasView)
                                    .map(av.game()::getView)
                                    .orElse(null);
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            boolean allowTo = chosenAlly != null
                                    ? canSriTransferToAlly(sri, chosenAlly)
                                    : av.game().views().anyMatch(v -> isSriSansaTargetAlly(sri, v) && canSriTransferToAlly(sri, v));
                            boolean allowFrom = chosenAlly != null
                                    ? canSriTransferFromAlly(chosenAlly)
                                    : av.game().views().anyMatch(v -> isSriSansaTargetAlly(sri, v) && canSriTransferFromAlly(v));
                            if (allowTo) {
                                opts.add(new ArgumentPromptSpec.OptionItem("TO_ALLY", "Move 1 blood to ally as life"));
                            }
                            if (allowFrom) {
                                opts.add(new ArgumentPromptSpec.OptionItem("FROM_ALLY", "Move 1 life from ally as blood"));
                            }
                            return opts;
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isSriSansaTargetAlly(provider, v)
                                && (canSriTransferToAlly(provider, v) || canSriTransferFromAlly(v))))
                .evaluate((game, av) -> av.provider()
                        .filter(sri -> sri.isInPlay()
                                && !sri.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sri)
                                && !sri.isUsedThisTurn(actionId))
                        .ifPresent(sri -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(ally -> isSriSansaTargetAlly(sri, ally))
                                .ifPresent(ally -> {
                                    String dir = av.optionalString(Attributes.OPTION).orElse("TO_ALLY");
                                    if ("FROM_ALLY".equalsIgnoreCase(dir)) {
                                        int life = ally.optionalInteger(Attributes.LIFE, 0);
                                        if (life >= 1) {
                                            int newLife = life - 1;
                                            ally.set(Attributes.LIFE, newLife);
                                            StandardGameActions.gainBloodCapped(sri, 1);
                                            sri.markUsedThisTurn(actionId);
                                            if (newLife <= 0) {
                                                game.queue().push(Events.changeMinionRegion(
                                                        ally.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                            }
                                        }
                                    } else if (canSriTransferToAlly(sri, ally)) {
                                        StandardGameActions.payBlood(sri, 1);
                                        ally.set(Attributes.LIFE, ally.optionalInteger(Attributes.LIFE, 0) + 1);
                                        sri.markUsedThisTurn(actionId);
                                    }
                                })));
    }

    private static boolean isSriSansaTargetAlly(View sri, View v) {
        return v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && sri.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isMortalOrMageAlly(v);
    }

    private static boolean canSriTransferToAlly(View sri, View ally) {
        if (sri.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return false;
        }
        int curLife = ally.optionalInteger(Attributes.LIFE, 0);
        int startLife = ally.optionalInteger(Attributes.STARTING_LIFE)
                .orElseGet(() -> CryptCardHelpers.parseStartingLife(ally.optionalCard().orElse(null)));
        return curLife < startLife;
    }

    private static boolean canSriTransferFromAlly(View ally) {
        return ally.optionalInteger(Attributes.LIFE, 0) >= 1;
    }

private static ActionModifier stravinskyBleedVsYoungerTzimisce() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                int stravCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
                UUID targetPid = targetPlayer.id();
                boolean hasYounger = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasClan("Tzimisce").test(game, v)
                                && v.integerValue(Attributes.CAPACITY, 0).value() < stravCap);
                return hasYounger ? 1 : 0;
            }
        };
    }

/**
     * Builds the Auspex reaction cost surcharge of {@code Strohmann} ({@code 201320}): while
     * Strohmann is acting, reaction cards requiring Auspex {@code [aus]} cost 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier strohmannAuspexReactionTax() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return evaluate(null, context);
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                return evaluate(source, context);
            }

            private CostDelta evaluate(View source, CostContext context) {
                if (context == null || context.game() == null
                        || context.actionType() != GameActionType.REACTION
                        || context.card() == null
                        || context.card().get(Disciplines.AUSPEX) == null) {
                    return CostDelta.ZERO;
                }
                if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                    return CostDelta.ZERO;
                }
                Game game = context.game();
                // For multi-discipline reactions (e.g. Guardian Vigil), check whether the played effect actually requires [aus].
                if (game.view().currentGameAction().isPresent()) {
                    GameActionView activeGa = game.view().currentGameAction().get();
                    String activeCardId = activeGa.definition().cardId()
                            .or(() -> activeGa.provider().flatMap(p -> p.optionalString(Attributes.CARD_ID)))
                            .orElse(null);
                    if (context.card().id().equals(activeCardId)) {
                        List<String> reqDiscs = activeGa.definition().requiredDisciplines();
                        if (!reqDiscs.isEmpty() && reqDiscs.stream().noneMatch(d ->
                                Disciplines.AUSPEX.equalsIgnoreCase(d) || "aus".equalsIgnoreCase(d))) {
                            return CostDelta.ZERO;
                        }
                    }
                }
                View acting = game.view().currentAction()
                        .map(ActionView::actingMinion)
                        .orElse(null);
                if (acting == null || acting.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, acting)) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, source)
                            || !source.id().equals(acting.id())) {
                        return CostDelta.ZERO;
                    }
                } else if (!"201320".equals(acting.optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

private static TriggerDefinitionBuilder stylesMargsBloodHuntVotesForTrigger() {
        return TriggerDefinitionBuilder.create("201321:blood_hunt_votes_for")
                .name("Styles Margs: Blood Hunt Starts With +2 Votes in Favor")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(styles -> {
                            if (context.diableristId().filter(styles.id()::equals).isPresent()) {
                                ReferendumView ref = CryptCardHelpers.resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.addInitialVotesFor(2);
                                }
                            }
                        }));
    }

private static ActionModifier suhailahPreyPrinceOrJusticarStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                PlayerView ctrl = actingMinion.optionalId(Attributes.CONTROLLER)
                        .map(game.view()::player)
                        .orElse(null);
                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                if (prey == null || prey.isOusted()) {
                    return 0;
                }
                boolean preyHasHighTitle = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, v));
                return preyHasHighTitle ? 1 : 0;
            }
        };
    }

/**
     * Builds the {@code [MERGED]} referendum abstention ability of {@code Sundown (ADV)}
     * ({@code 201326}): if Sundown is ready during the polling step of any non-auto-passing
     * referendum ({@code [PIB 20150105]} / {@code [LSJ 19980107]}), discard a political action card
     * (with replacement draw) to force any vampire to abstain.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sundownAdvMergedAbstain() {
        return GameActionDefinitionBuilder.create("201326:merged_abstain")
                .name("Sundown (MERGED): Discard a Political Action Card to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> findPoliticalActionCardsInHand(av.game(), av.controllerId()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findNonAbstainingReadyVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.optionalBoolean(Attributes.MERGED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && Optional.of(subject.id()).equals(ref.impulsePlayerId())
                            && !findPoliticalActionCardsInHand(game, provider.controllerId()).isEmpty()
                            && !findNonAbstainingReadyVampires(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sundown -> sundown.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sundown.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sundown)
                                && sundown.optionalBoolean(Attributes.MERGED, false))
                        .ifPresent(sundown -> game.view().currentReferendum()
                                .filter(ref -> ref.state() == ReferendumState.POLLING
                                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                                .ifPresent(ref -> av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(polCard -> polCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                && sundown.controllerId().equals(polCard.ownerId())
                                                && polCard.optionalCard()
                                                        .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                                                        .orElse(false))
                                        .ifPresent(polCard -> av.optionalId(Attributes.TARGET_MINION)
                                                .filter(game::hasView)
                                                .filter(vampId -> findNonAbstainingReadyVampires(game).contains(vampId))
                                                .ifPresent(vampId -> {
                                                    PlayerView ctrl = game.view().player(sundown.controllerId());
                                                    if (ctrl == null) {
                                                        return;
                                                    }
                                                    String defId = polCard.optionalString(Attributes.CARD_ID).orElse(null);
                                                    StandardGameActions.discardCardFromHandWithoutDraw(
                                                            game, ctrl.id(), polCard.id());
                                                    game.queue().push(new net.vekn.vtes.events.TriggerEvent(
                                                            TriggerContext.cardDiscarded(polCard.id(), ctrl.id())));
                                                    ctrl.enqueueDrawContext(
                                                            net.vekn.vtes.effects.DrawContext.discardReplacement(
                                                                    polCard.id(), defId));
                                                    net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(
                                                            game, ctrl.id());
                                                    ref.cancelMinionVotesAndAbstain(vampId, "Sundown (ADV)");
                                                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                                                })))));
    }

/**
     * Builds the polling vote ability of {@code Sundown} ({@code 201325}): once per referendum,
     * burn 1 blood for {@code +1} vote.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sundownPollingVote() {
        return CryptCardHelpers.pollingBurnBloodForVote(
                "201325:polling_vote",
                "Sundown: Burn 1 Blood for +1 Vote (Once Per Referendum)",
                SUNDOWN_USED_REF,
                false);
    }

private static CombatModifier suppressOpposingRetainersInCombat() {
        return new CombatModifier() {
            @Override
            public boolean suppressesPermanent(Game game, View source, View permanent) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                    return false;
                }
                Card card = permanent.optionalCard().orElse(null);
                if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                    return false;
                }
                UUID hostId = permanent.optionalId(Attributes.ATTACHED_TO).orElse(null);
                if (hostId == null) {
                    return false;
                }
                return game.view().currentCombat()
                        .filter(c -> c.isCombatant(hostId))
                        .map(c -> source.id().equals(c.opposingMinionId(hostId)))
                        .orElse(false);
            }
        };
    }

private static TriggerDefinitionBuilder sutekhMummyRecruitPoolTrigger() {
        return TriggerDefinitionBuilder.create("201327:mummy_recruit_pool")
                .name("Sutekh: Gain 1 Pool After Any Successful Mummy Ally Recruit")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v)
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(sutekh -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null) {
                                return;
                            }
                            Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                                    .or(() -> action.optionalCardId().map(game.cards()::byId))
                                    .orElse(null);
                            if (resolvedCard != null && "Ally".equalsIgnoreCase(resolvedCard.get(Card.TYPE))) {
                                String sub = resolvedCard.get(Card.SUBTYPE);
                                String name = resolvedCard.name();
                                boolean isMummy = (sub != null && sub.toLowerCase(Locale.ROOT).contains("mummy"))
                                        || (name != null && name.toLowerCase(Locale.ROOT).contains("mummy"));
                                if (isMummy) {
                                    sutekh.optionalId(Attributes.CONTROLLER)
                                            .map(game.view()::player)
                                            .filter(p -> !p.isOusted())
                                            .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                                }
                            }
                        }));
    }

/**
     * Builds the unlock-phase blood-movement ability of {@code Sutekh, The Dark God}
     * ({@code 201327}): during controller's unlock phase, move 1 blood between Sutekh and another
     * Ministry vampire you control (ready or torpor).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sutekhUnlockMoveBlood() {
        String actionId = "201327:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sutekh: Move 1 Blood Between Sutekh and Another Ministry")
                .use()
                .argument(OptionChoiceArgument.builder(SUTEKH_DIRECTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose direction to move 1 blood")
                        .options(av -> av.provider().map(s -> {
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            if (!findOtherControlledMinistry(av.game(), s, "from_sutekh").isEmpty()) {
                                opts.add(new ArgumentPromptSpec.OptionItem("from_sutekh", "Move 1 blood from Sutekh"));
                            }
                            if (!findOtherControlledMinistry(av.game(), s, "to_sutekh").isEmpty()) {
                                opts.add(new ArgumentPromptSpec.OptionItem("to_sutekh", "Move 1 blood to Sutekh"));
                            }
                            return opts;
                        }).orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another Ministry vampire you control")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.provider()
                                .map(s -> findOtherControlledMinistry(
                                        av.game(), s, av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh")))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && (!findOtherControlledMinistry(game, provider, "from_sutekh").isEmpty()
                                || !findOtherControlledMinistry(game, provider, "to_sutekh").isEmpty()))
                .evaluate((game, av) -> av.provider()
                        .filter(sutekh -> sutekh.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sutekh.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sutekh)
                                && !sutekh.isUsedThisTurn(actionId))
                        .ifPresent(sutekh -> {
                            String dir = av.optionalString(SUTEKH_DIRECTION).orElse("from_sutekh");
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .filter(tid -> findOtherControlledMinistry(game, sutekh, dir).contains(tid))
                                    .map(game::getView)
                                    .ifPresent(other -> {
                                        if ("to_sutekh".equals(dir)) {
                                            if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(other, 1);
                                                StandardGameActions.gainBloodCapped(sutekh, 1);
                                                sutekh.markUsedThisTurn(actionId);
                                            }
                                        } else if (sutekh.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(sutekh, 1);
                                            StandardGameActions.gainBloodCapped(other, 1);
                                            sutekh.markUsedThisTurn(actionId);
                                        }
                                    });
                        }));
    }

/**
     * Builds the torpor trigger of {@code Sylvester Simms} ({@code 201329}): if Sylvester goes
     * into torpor, each Methuselah burns 1 pool.
     *
     * @return configured {@link TriggerDefinition}
     */
    private static TriggerDefinition sylvesterEnterTorporTrigger() {
        return TriggerDefinitionBuilder.create("201329:torpor_pool_burn")
                .onMinionEnterTorpor()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, ctx) -> trigger.source(game)
                        .filter(v -> !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(ignored -> {
                            if (game.view().players() == null) {
                                return;
                            }
                            for (PlayerView player : game.view().players()) {
                                if (!player.isOusted()) {
                                    StandardGameActions.payPool(game, player, 1);
                                }
                            }
                        }))
                .build();
    }

/**
     * Builds the out-of-turn master bonus ability of {@code Synesios} ({@code 201331}): as
     * controller plays an out-of-turn master card, burn 1 pool to gain {@code +1} master phase
     * action at the start of controller's next master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder synesiosOotBonusMasterAction() {
        return GameActionDefinitionBuilder.create("201331:oot_bonus_master_action")
                .name("Synesios: Burn 1 Pool for +1 Master Action Next Turn")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.optionalBoolean(SYNESIOS_OOT_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider()
                        .filter(syn -> syn.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !syn.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, syn)
                                && syn.optionalBoolean(SYNESIOS_OOT_READY, false))
                        .ifPresent(syn -> {
                            PlayerView ctrl = game.view().player(syn.controllerId());
                            if (ctrl == null || ctrl.pool() < 1) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            ctrl.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN,
                                    ctrl.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0) + 1);
                            syn.set(SYNESIOS_OOT_READY, (String) null);
                        }));
    }

/**
     * Builds the post-equip unlock ability of {@code Synner-G} ({@code 201332}): during the
     * resolve-action ({@link ActionState#POST_ACTION}) step of a successful action in which
     * Synner-G equipped with an electronic equipment from controller's hand (including via
     * non-normal equip effects per {@code [PIB 20150105-2]}), unlock Synner-G.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder synnerGUnlock() {
        String actionId = "201332:equip_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Synner-G: Unlock After Equipping Electronic Equipment From Hand")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.POST_ACTION
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.state() == ActionState.POST_ACTION
                            && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                            && provider.id().equals(action.actingMinionId())
                            && Optional.of(subject.id()).equals(action.impulsePlayerId())
                            && action.optionalBoolean(Attributes.SYNNER_G_ELECTRONIC_EQUIP_FROM_HAND, false);
                })
                .evaluate((game, av) -> av.provider()
                        .filter(synner -> synner.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !synner.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, synner)
                                && synner.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(synner -> {
                            synner.set(Attributes.LOCKED, false);
                            game.reconcile();
                        }));
    }

/**
     * Builds the block restriction of {@code Sha-Ennu} ({@code 201270}): vampires with capacity 3
     * or less cannot block Sha-Ennu.
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier shaEnnuCannotBeBlockedByCapAtMost3() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null
                        && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() <= 3;
            }
        };
    }

/**
     * Builds the other-Methuselah unlock-phase ability of {@code Shahid} ({@code 201273}): lock
     * Shahid (usable in torpor per {@code [LSJ 20011022]}) during another Methuselah's unlock phase
     * to get {@code +X} hand size until end of turn, where {@code X} is the number of ready minions
     * that Methuselah controls.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder shahidUnlockHandSize() {
        String actionId = "201273:unlock_hand_size";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shahid: Lock During Another Methuselah's Unlock Phase for +X Hand Size")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty()
                        && game.view().optionalId(Attributes.ACTIVE_PLAYER)
                                .map(activeId -> !subject.id().equals(activeId))
                                .orElse(false))
                .evaluate((game, av) -> av.provider()
                        .filter(shahid -> shahid.isInPlay()
                                && !shahid.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, shahid)
                                && !shahid.optionalBoolean(Attributes.LOCKED, false)
                                && !shahid.isUsedThisTurn(actionId))
                        .ifPresent(shahid -> {
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            PlayerView ctrl = game.view().player(shahid.controllerId());
                            if (activeId == null || ctrl == null || ctrl.id().equals(activeId)) {
                                return;
                            }
                            int readyMinions = (int) game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isMinion().test(game, v))
                                    .count();
                            shahid.set(Attributes.LOCKED, true);
                            shahid.markUsedThisTurn(actionId);
                            if (readyMinions > 0) {
                                ctrl.set(Attributes.TEMP_HAND_SIZE_EOT,
                                        ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + readyMinions);
                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            }
                        }));
    }

/**
     * Builds the bleed modifier of {@code Shasa Abu Badr} ({@code 201277}): {@code +1} bleed when
     * bleeding with an action card requiring Presence ({@code [pre]}).
     *
     * @return configured {@link ActionModifier}
     */
    private static ActionModifier shasaAbuBadrPresenceBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (action == null || !source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return ActionModifier.actionCardRequiresDiscipline(game, action, Disciplines.PRESENCE) ? 1 : 0;
            }
        };
    }

/**
     * Builds the influence-phase transfer ability of {@code Solomon Batanea} ({@code 201305}):
     * while ready, spend 2 transfers to move 1 blood from prey's uncontrolled vampire to prey's pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder solomonBataneaDrainPreyUncontrolled() {
        return GameActionDefinitionBuilder.create("201305:drain_prey_uncontrolled")
                .name("Solomon Batanea: Spend 2 Transfers to Move 1 Blood from Prey's Uncontrolled Vampire to Prey's Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider().map(sol -> findPreyUncontrolledWithBlood(av.game(), sol))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.INFLUENCE
                            || game.view().currentWindow() != GameWindow.INFLUENCE_PHASE
                            || game.view().currentGameAction().isPresent()
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null
                            && ctrl.transfers() >= 2
                            && !findPreyUncontrolledWithBlood(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sol -> sol.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sol.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sol))
                        .ifPresent(sol -> {
                            PlayerView ctrl = game.view().player(sol.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (ctrl == null || prey == null || prey.isOusted() || ctrl.transfers() < 2) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .filter(tid -> findPreyUncontrolledWithBlood(game, sol).contains(tid))
                                    .map(game::getView)
                                    .ifPresent(target -> {
                                        ctrl.set(Attributes.TRANSFERS, ctrl.transfers() - 2);
                                        target.set(Attributes.BLOOD,
                                                Math.max(0, target.optionalInteger(Attributes.BLOOD, 0) - 1));
                                        prey.set(Attributes.POOL, prey.pool() + 1);
                                        game.reconcile();
                                    });
                        }));
    }

    private static List<UUID> findPreyUncontrolledWithBlood(Game game, View solomon) {
        PlayerView ctrl = game.view().player(solomon.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

/**
     * Builds the directed remove-title action of {@code Sonja Blue} ({@code 201306}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sonjaBlueRemoveTitleAction() {
        String actionId = "201306:remove_title";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sonja Blue: Remove a Vampire's Title")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> isVampire().test(game, v))
                                .ifPresent(target -> {
                                    CryptCardHelpers.removeTitleAndAttachedTitleCards(game, target);
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> CardRequirements.hasAnyActualTitle().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && CardRequirements.hasAnyActualTitle().test(game, v))));
    }

/**
     * Builds the predator-steal ability of {@code Sonja Blue} ({@code 201306}): during controller's
     * prey's discard phase, controller's predator may burn 1 pool to move Sonja to predator's ready
     * region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sonjaBluePredatorStealAction() {
        String actionId = "201306:predator_steal";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Sonja Blue: Predator Burns 1 Pool to Take Control of Sonja")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || game.view().phase() != Phase.DISCARD
                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (ctrl == null || ctrl.isOusted()) {
                        return false;
                    }
                    PlayerView prey = ctrl.prey();
                    PlayerView pred = ctrl.predator();
                    if (prey == null || pred == null || pred.isOusted() || pred.pool() < 1) {
                        return false;
                    }
                    UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                    return prey.id().equals(activeId) && pred.id().equals(subject.id());
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sonja -> sonja.isInPlay()
                                && !sonja.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sonja)
                                && !sonja.isUsedThisTurn(actionId))
                        .ifPresent(sonja -> {
                            PlayerView ctrl = game.view().player(sonja.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            if (pred == null || pred.isOusted() || pred.pool() < 1) {
                                return;
                            }
                            StandardGameActions.payPool(game, pred, 1);
                            sonja.set(Attributes.CONTROLLER, pred.id());
                            if (sonja.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                sonja.moveTo(Region.READY);
                            }
                            sonja.markUsedThisTurn(actionId);
                            sonja.syncProvidedGameActions();
                            game.reconcile();
                        }));
    }

/**
     * Builds the steal-weapon strike of {@code Spider} ({@code 201308}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder spiderStealWeaponStrike() {
        return CombatEffectDefinition.builder("201308:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("201308:steal_weapon", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing != null && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            if (striker.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            opp.attachedViews().stream()
                                    .filter(att -> att.isInPlay() && !att.isAnyContested())
                                    .filter(att -> att.optionalCard()
                                            .map(c -> c.weaponDefinition().isPresent())
                                            .orElse(false))
                                    .findFirst()
                                    .ifPresent(weapon -> {
                                        net.vekn.vtes.cards.library.LibraryCardSupport.transferEquipmentOrRetainer(
                                                game, weapon, striker);
                                        weapon.set(Attributes.STOLEN_EQUIPMENT_ROUND,
                                                combat.id() + ":" + combat.round());
                                        game.reconcile();
                                    });
                        })
                        .build());
    }

/**
     * Builds the burn-pool drawback trigger of {@code Sundervere, The Devil Brahmin} ({@code 201324}):
     * after Sundervere is burned, controller burns 1 pool.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    private static TriggerDefinitionBuilder sundervereBurnPoolOnBurnTrigger() {
        return TriggerDefinitionBuilder.create("201324:burned_burn_pool")
                .name("Sundervere: Controller Burns 1 Pool After Sundervere Is Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> context.previousControllerId()
                        .map(game.view()::player)
                        .filter(p -> !p.isOusted())
                        .ifPresent(ctrl -> StandardGameActions.payPool(game, ctrl, 1)));
    }

/**
     * Builds the bleed-boost ability of {@code Sundervere, The Devil Brahmin} ({@code 201324}):
     * during an action, burn 1 blood to get an additional {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sundervereBurnBloodForBleed() {
        return CryptCardHelpers.oncePerActionBurnBloodForBleed(
                "201324:burn_for_bleed",
                "Sundervere: Burn 1 Blood for +1 Bleed",
                "sundervereBleedAction",
                false);
    }

/**
     * Builds the optional post-referendum unlock ability of {@code Sybren van Oosten}
     * ({@code 201570}): if a referendum he calls passes, controller can unlock him.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sybrenOptionalUnlock() {
        return GameActionDefinitionBuilder.create("201570:unlock")
                .name("Sybren van Oosten: Unlock After Passing Referendum")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(Attributes.SYBREN_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider()
                        .filter(sybren -> sybren.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sybren.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sybren)
                                && sybren.optionalBoolean(Attributes.LOCKED, false)
                                && sybren.optionalBoolean(Attributes.SYBREN_UNLOCK_READY, false))
                        .ifPresent(sybren -> {
                            sybren.set(Attributes.SYBREN_UNLOCK_READY, (String) null);
                            sybren.set(Attributes.LOCKED, false);
                        }));
    }

/**
     * Builds the during-action discard ability of {@code Sylvie Helgon} ({@code 201330}): discard a
     * political action card from hand (with replacement draw) to get {@code +1} stealth when acting
     * or {@code +1} intercept when blocking.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder sylvieHelgonDiscardPolAction() {
        return GameActionDefinitionBuilder.create("201330:discard_pol_stealth_intercept")
                .name("Sylvie Helgon: Discard Political Action Card for +1 Stealth or +1 Intercept")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> findPoliticalActionCardsInHand(av.game(), av.controllerId()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || findPoliticalActionCardsInHand(game, subject.id()).isEmpty()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    boolean actingEligible = provider.id().equals(action.actingMinionId())
                            && isPreResolutionBleedState(action.state());
                    boolean blockingEligible = action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false);
                    return actingEligible || blockingEligible;
                })
                .evaluate((game, av) -> av.provider()
                        .filter(sylvie -> sylvie.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !sylvie.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, sylvie))
                        .ifPresent(sylvie -> game.view().currentAction()
                                .ifPresent(action -> {
                                    boolean actingEligible = sylvie.id().equals(action.actingMinionId())
                                            && isPreResolutionBleedState(action.state());
                                    boolean blockingEligible = action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().map(sylvie.id()::equals).orElse(false);
                                    if (!actingEligible && !blockingEligible) {
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(sylvie.controllerId());
                                    if (ctrl == null) {
                                        return;
                                    }
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                    && ctrl.id().equals(c.ownerId())
                                                    && c.optionalCard()
                                                            .map(card -> "Political Action".equalsIgnoreCase(card.get(Card.TYPE)))
                                                            .orElse(false))
                                            .ifPresent(polCard -> {
                                                String defId = polCard.optionalString(Attributes.CARD_ID).orElse(null);
                                                StandardGameActions.discardCardFromHandWithoutDraw(
                                                        game, ctrl.id(), polCard.id());
                                                game.queue().push(new net.vekn.vtes.events.TriggerEvent(
                                                        TriggerContext.cardDiscarded(polCard.id(), ctrl.id())));
                                                ctrl.enqueueDrawContext(
                                                        net.vekn.vtes.effects.DrawContext.discardReplacement(
                                                                polCard.id(), defId));
                                                net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(
                                                        game, ctrl.id());
                                                if (actingEligible) {
                                                    action.set(Attributes.STEALTH,
                                                            action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                                } else {
                                                    action.set(Attributes.INTERCEPT,
                                                            action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                                }
                                            });
                                })));
    }

}
