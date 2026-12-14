package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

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
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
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
import net.vekn.vtes.enums.ReferendumState;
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
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasGehennaEventInPlay;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.parmenidesReturnControlTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsPtoQ, 67 cards).
 */
public final class CryptCardsPtoQ {

    private CryptCardsPtoQ() {
    }

    /**
     * Registers part 1 of CryptCardsPtoQ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201812")
                        .name("Padraic Conroy (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("dom obf AUS")
                        .trigger(padraicBlockOlderCombatStartDiscardTrigger()));

        add(cards, CardBuilder.create("201090")
                        .name("Panagos Levidis (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf"));

        add(cards, CardBuilder.create("201091")
                        .name("Panya, The Wicked (G4)")
                        .type("Vampire")
                        .clan("Ishtarri")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201092")
                        .name("Paolo Sardenzo (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pro NEC POT THA")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Giovanni", 1, false))
                        .trigger(paoloSardenzoWraithBloodTrigger()));

        add(cards, CardBuilder.create("201093")
                        .name("Papa Legba (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi for obt")
                        .gameAction(CryptCardHelpers.burnBloodForBleed(
                                "201093", "Papa Legba", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201094")
                        .name("Pariah (G2)")
                        .type("Vampire")
                        .clan("Abomination")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre OBF PRO")
                        .scarce()
                        .sterile()
                        .strength(2)
                        .actionModifier(pariahNoUndirectedExceptHunt())
                        .trigger(pariahMasterPhaseEndLockTrigger())
                        .providedGameAction(pariahMasterPhaseUpkeep())
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201094", "Pariah: Enter Combat with Any Minion", 0, 0,
                                (actor, cand) -> !actor.id().equals(cand.id())
                                        && isMinion().test(actor.game(), cand))));

        add(cards, CardBuilder.create("201726")
                        .name("Parijat, the Dark Oracle (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DOM FOR OBL")
                        .actionModifier(parijatWraithZombieBlockLibraryBurn()));

        add(cards, CardBuilder.create("201095")
                        .name("Parmenides (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("qui CEL")
                        .bloodCursed()
                        .strength(2)
                        .trigger(parmenidesEnterPlayControlTrigger())
                        .trigger(parmenidesReturnControlTrigger()));

        add(cards, CardBuilder.create("201096")
                        .name("Parnassus (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus tha CEL QUI")
                        .bloodCursed()
                        .strength(2));

        add(cards, CardBuilder.create("201097")
                        .name("Patrick (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pre POT"));

        add(cards, CardBuilder.create("201566")
                        .name("Patrik S\u00f6derberg (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for tha AUS"));

        add(cards, CardBuilder.create("201098")
                        .name("Patrizia Giovanni, Collector of Secrets (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec qui tha")
                        .gameAction(patriziaEmployAshRetainer()));

        add(cards, CardBuilder.create("201103")
                        .name("Paul \"Sixofswords29\" Moreton (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(4)
                        .group(4)
                        .disciplines("def viz")
                        .providedGameAction(paulMoretonInfluenceCounter()));

        add(cards, CardBuilder.create("201099")
                        .name("Paul Calderone (G5)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("201100")
                        .name("Paul Cordwood (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf pre AUS DOM THA")
                        .gameAction(paulCordwoodStealth())
                        .gameAction(paulCordwoodIntercept()));

        add(cards, CardBuilder.create("201101")
                        .name("Paul DiCarlo, The Alpha (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("201102")
                        .name("Paul Forrest, False Prophet (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi for pre")
                        .providedGameAction(paulForrestRavnosBleed()));

        add(cards, CardBuilder.create("201104")
                        .name("Paulo de Castille (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom pot")
                        .trigger(pauloEnterPlayInfluenceTrigger())
                        .providedGameAction(pauloInfluenceBloodTransfer()));

        add(cards, CardBuilder.create("201105")
                        .name("Pavlo (G5)")
                        .type("Vampire")
                        .subtype("Kiev")
                        .clan("Blood Brother")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("pro SAN")
                        .sterile()
                        .providedGameAction(pavloUnlockBloodTransfer()));

        add(cards, CardBuilder.create("201106")
                        .name("Pearl (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS"));

        add(cards, CardBuilder.create("201107")
                        .name("Pedrag Hasek (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus val DOM FOR PRE")
                        .actionModifier(CryptCardHelpers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie")));

        add(cards, CardBuilder.create("201108")
                        .name("Pedro Cortez (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("mar ven")
                        .strength(2)
                        .cannotManeuverToLong()
                        .cannotPressToEnd()
                        .combatModifier(pedroCortezForbidCombatEnds()));

        add(cards, CardBuilder.create("201109")
                        .name("Pentweret (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obe OBF PRE SER")
                        .gameAction(pentweretStealStrike()));

        add(cards, CardBuilder.create("201518")
                        .name("Percival (G5)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Guadalajara")
                        .disciplines("aus dom FOR OBT POT"));

        add(cards, CardBuilder.create("201110")
                        .name("Persephone Tar-Anis (G4)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pot AUS DEM OBF")
                        .bleed(2));

        add(cards, CardBuilder.create("201111")
                        .name("Persia, The Beautiful Statue (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf DEM")
                        .gameAction(CryptCardHelpers.burnBloodForIntercept(
                                "201111", "Persia", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201112")
                        .name("Petaniqua (G4)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("chi AUS DAI DEM OBF THA")
                        .infernal()
                        .redList()
                        .bleed(2)
                        .combatEffect(petaniquaRound2EnvDamage())
                        .costModifier(petaniquaAllyRetainerDiscount()));

        add(cards, CardBuilder.create("201113")
                        .name("Petaniqua (G4 ADV)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi AUS DAI DEM OBF THA")
                        .advanced()
                        .infernal()
                        .redList()
                        .strength(2)
                        .combatEffect(petaniquaAdvPress()));

        add(cards, CardBuilder.create("201115")
                        .name("Peter \"Outback295\" Rophail (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("red ven")
                        .gameAction(peterRophailConvictionManeuver()));

        add(cards, CardBuilder.create("201114")
                        .name("Peter Blaine (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Ventrue", 1)));

        add(cards, CardBuilder.create("201727")
                        .name("Peter St. John (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obl"));

        add(cards, CardBuilder.create("201116")
                        .name("Petra (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus ANI OBF")
                        .aggravatedDamageAgainstClan("Baali")
                        .burnBloodOnOpponentContinuePress(1));

        add(cards, CardBuilder.create("201117")
                        .name("Petru Sipos (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for CHI SER")
                        .gameAction(petruStealTorporBlood()));

        add(cards, CardBuilder.create("201118")
                        .name("Phaedyme (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre tha ANI CHI DEM FOR")
                        .strength(2)
                        .actionModifier(phaedymeBleedCamarillaStealth()));

        add(cards, CardBuilder.create("201119")
                        .name("Phagian (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for AUS NEC THA")
                        .costModifier(phagianNecromancySurcharge()));
    }

    /**
     * Registers part 2 of CryptCardsPtoQ (32 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201681")
                        .name("Phaibun (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ani OBF PRE")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201681:dodge")
                                .name("Phaibun: Discard 1 Card at Random to Strike: Dodge")
                                .combat(CombatEffectDefinition.builder("201681:dodge")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("201681:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game != null && subject != null
                                                && !subject.isAnyContested()
                                                && !subject.isUsedInCombat("201681:dodge")
                                                && !game.view().player(subject.controllerId()).hand().isEmpty()))
                                .evaluate((game, av) -> av.subject().ifPresent(phaibun -> {
                                    phaibun.markUsedInCombat("201681:dodge");
                                    PlayerView ctrl = game.view().player(phaibun.controllerId());
                                    List<CardView> hand = ctrl.hand();
                                    if (!hand.isEmpty()) {
                                        CardView discarded = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                        ctrl.discardCard(discarded);
                                    }
                                }))));

        add(cards, CardBuilder.create("201120")
                        .name("Pherydima (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt pot DOM MYT NEC")
                        .providedGameAction(pherydimaDiscardUnlock()));

        add(cards, CardBuilder.create("201121")
                        .name("Philip van Vermeer IV (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("dom pro AUS DEM OBF")
                        .playAsClan("Ventrue"));

        add(cards, CardBuilder.create("201122")
                        .name("Philippe de Marseilles (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dem pre AUS CEL")
                        .providedGameAction(philippeRemoveForPool()));

        add(cards, CardBuilder.create("201123")
                        .name("Phillipe Rigaud (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus obt DOM OBF PRO")
                        .blackHand()
                        .actionModifier(phillipeRigaudModifiers())
                        .gameAction(phillipeRigaudMandatoryDiablerie()));

        add(cards, CardBuilder.create("201124")
                        .name("Pieter (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for tha OBF PRO"));

        add(cards, CardBuilder.create("201125")
                        .name("Pieter van Dorn (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre tha")
                        .gameAction(pieterBurnTremereBlood()));

        add(cards, CardBuilder.create("201126")
                        .name("Piotr Andreikov (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus")
                        .blackHand());

        add(cards, CardBuilder.create("201127")
                        .name("Pochtli (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom NEC OBF POT")
                        .gameAction(pochtliAshToLibrary()));

        add(cards, CardBuilder.create("201128")
                        .name("Polly Kay Fisher (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("New York")
                        .disciplines("for pot AUS DOM THA"));

        add(cards, CardBuilder.create("201129")
                        .name("Porphyrion (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for CHI OBF PRE SER")
                        .stealth(1)
                        .trigger(porphyrionEnterPlayTrigger())
                        .providedGameAction(porphyrionSearchTreaty()));

        add(cards, CardBuilder.create("201130")
                        .name("Porphyry (G6)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("vis POT")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere")
                        .attributeEffect(porphyryLocationBleedEffect()));

        add(cards, CardBuilder.create("201131")
                        .name("Portia (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre pro")
                        .combatEffect(portiaBlockedHuntDamage())
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, 1)));

        add(cards, CardBuilder.create("201132")
                        .name("Prejudice (G4)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom nec")
                        .scarce()
                        .providedGameAction(prejudiceExileAshBleed()));

        add(cards, CardBuilder.create("201682")
                        .name("Prentis Derby (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani dom pro"));

        add(cards, CardBuilder.create("201133")
                        .name("Preston Varrick (G4)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus nec DOM OBF THA")
                        .actionModifier(prestonBleedVsAlly()));

        add(cards, CardBuilder.create("201134")
                        .name("Primo Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec pot"));

        add(cards, CardBuilder.create("201768")
                        .name("Przemys\u0142aw, War Beast (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel tha ANI PRO")
                        .path("Caine"));

        add(cards, CardBuilder.create("201135")
                        .name("Pug Jackson (G3)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for pre CEL POT"));

        add(cards, CardBuilder.create("201136")
                        .name("Pugfar (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for vis POT")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere antitribu")
                        .gameAction(pugfarGrantSelfPress())
                        .providedGameAction(pugfarGrantTremereAntiPress()));

        add(cards, CardBuilder.create("201813")
                        .name("Qadir al-Asmai (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot CEL PRE")
                        .providedGameAction(qadirAlAsmaiEquipWeapon()));

        add(cards, CardBuilder.create("201137")
                        .name("Qadir ul-Ghani (G2)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec tha CEL OBF QUI")
                        .bloodCursed()
                        .bleed(2)
                        .gameAction(qadirChangeClan()));

        add(cards, CardBuilder.create("201138")
                        .name("Qawiyya el-Ghaduba (G5)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pre FOR POT VAL")
                        .redList()
                        .strength(3)
                        .providedGameAction(qawiyyaMinionPhaseUnlock()));

        add(cards, CardBuilder.create("201139")
                        .name("Queen Anne (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("London")
                        .disciplines("aus obf DOM FOR PRE")
                        .bleed(2)
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Tremere", 1)));

        add(cards, CardBuilder.create("201647")
                        .name("Queen Anne (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("London")
                        .disciplines("aus obf DOM FOR PRE")
                        .bleed(2)
                        .providedGameAction(queenAnneG6ForceAbstain())
                        .trigger(queenAnneG6DiablerieUnlockTrigger())
                        .providedGameAction(queenAnneG6DiablerieUnlock()));

        add(cards, CardBuilder.create("201140")
                        .name("Quentin (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel obt AUS DOM FOR")
                        .gameAction(quentinForceAbstain()));

        add(cards, CardBuilder.create("201141")
                        .name("Quentin King III (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Boston")
                        .disciplines("obf pre AUS DEM"));

        add(cards, CardBuilder.create("201142")
                        .name("Quentin King III (G3 ADV)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS DEM OBF")
                        .advanced()
                        .providedGameAction(quentinAdvMergedUnlockBlood())
                        .providedGameAction(quentinAdvMergedBleed()));

        add(cards, CardBuilder.create("201143")
                        .name("Qufur am-Heru (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel tha OBF PRE SER")
                        .trigger(CryptCardHelpers.qufurBurnedEligibleTrigger())
                        .providedGameAction(qufurReturnToUncontrolled()));

        add(cards, CardBuilder.create("201144")
                        .name("Quincy, The Trapper (G3)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom myt obt")
                        .gameAction(quincyTrapAllyAction()));

        add(cards, CardBuilder.create("201145")
                        .name("Quinton McDonnell (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("ani cel pro FOR")
                        .strength(2));

        add(cards, CardBuilder.create("201146")
                        .name("Quira, The Bitch Queen (G2)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obt tha AUS OBF")
                        .bleed(2));
    }

/** Card ID of {@code Treaty of Laibach} searched by {@code Porphyrion}. */
    private static final String CARD_TREATY_OF_LAIBACH = "102018";

/** Boolean flag on {@code Parmenides} ({@code 201095}) marking return to owner on owner's next unlock phase. */
    public static final String PARMENIDES_RETURN_ON_UNLOCK = "parmenidesReturnOnUnlock";

/** Boolean flag on {@code Parmenides} ({@code 201095}) tracking prior uncontrolled state. */
    private static final String PARMENIDES_WAS_UNCONTROLLED = "parmenidesWasUncontrolled";

/** Argument key storing first ash-heap library card chosen by {@code Pochtli} ({@code 201127}). */
    public static final String POCHTLI_CARD_1 = "pochtliCard1";

/** Argument key storing optional second ash-heap library card chosen by {@code Pochtli} ({@code 201127}). */
    public static final String POCHTLI_CARD_2 = "pochtliCard2";

/** Serialized boolean attribute on {@code Porphyrion} once his enter-play search has been armed. */
    private static final String PORPHYRION_ENTER_PLAY_HANDLED = "porphyrionEnterPlayHandled";

/** Serialized card ID attribute on {@code Porphyrion} recording the revealed Treaty card. */
    public static final String PORPHYRION_REVEALED_CARD = "porphyrionRevealedCard";

/** Serialized boolean attribute on {@code Porphyrion} while his optional Treaty search is available. */
    private static final String PORPHYRION_SEARCH_READY = "porphyrionSearchReady";

/** Choice argument key for {@code Qadir ul-Ghani} ({@code 201137}) new clan selection. */
    public static final String QADIR_NEW_CLAN = "qadirNewClan";

private static final String QUENTIN_BLEED_ACTION = "quentinBleedAction";

/** Referendum boolean flag recording that {@code Quentin} ({@code 201140}) already used his abstain ability. */
    private static final String QUENTIN_USED_IN_REF = "quentinUsedInRef";

/** Boolean flag on {@code Qufur am-Heru} ({@code 201143}) allowing return from ash heap in next influence phase. */
    public static final String QUFUR_RETURN_ELIGIBLE = MarkerLifetime.DISCARD_PHASE_END_OWNER.key("qufurReturnEligible");

/** Serialized ally attribute storing trap counters placed by {@code Quincy, The Trapper} ({@code 201144}). */
    public static final String QUINCY_TRAP_COUNTERS = "quincyTrapCounters";

/** Serialized boolean attribute marking a wraith ally as seen for {@code Paolo Sardenzo}. */
    private static final String WRAITH_ENTERED_TRACKED = "wraithEnteredTracked";

private static List<UUID> findAshHeapLibraryCards(Game game, View actor, UUID excludeId) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(c -> excludeId == null || !excludeId.equals(c.id()))
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findEmployableAshRetainers(Game game, View patrizia) {
        if (patrizia == null || Boolean.parseBoolean(patrizia.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(patrizia.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.ashHeap().stream()
                .filter(c -> resolvePatriziaEmployMode(game, patrizia, ctrl, c).isPresent())
                .map(View::id)
                .toList();
    }

    private record PatriziaEmployMode(String effectLevel, int bloodCost, int poolCost) {
    }

    private static Optional<PatriziaEmployMode> resolvePatriziaEmployMode(
            Game game, View patrizia, PlayerView ctrl, View retView) {
        Card card = retView.optionalCard().orElse(null);
        if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
            return Optional.empty();
        }
        List<GameActionDefinition> employDefs = card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .toList();
        PatriziaEmployMode best = null;
        if (!employDefs.isEmpty()) {
            for (GameActionDefinition def : employDefs) {
                if (!def.isAssignable(game, patrizia)) {
                    continue;
                }
                String level = def.effectLevel();
                int baseBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST) + 1;
                int basePool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                CostModifier.CostContext ctx = new CostModifier.CostContext(
                        game, card, retView, GameActionType.ACTION, patrizia, ctrl, level, baseBlood, basePool, 0, 0);
                if (!CardCostCalculator.canPayEffectiveCost(ctx)) {
                    continue;
                }
                CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(ctx);
                PatriziaEmployMode candidate = new PatriziaEmployMode(level, eff.bloodCost(), eff.poolCost());
                if (best == null || Attributes.EFFECT_LEVEL_SUPERIOR.equals(level)) {
                    best = candidate;
                }
            }
            return Optional.ofNullable(best);
        }
        String clan = card.get(Card.CLAN);
        if (clan != null && !clan.isBlank() && !hasClan(clan).test(game, patrizia)) {
            return Optional.empty();
        }
        int baseBlood = CryptCardHelpers.parseIntSafe(card.get(Card.BLOOD_COST), 0) + 1;
        int basePool = CryptCardHelpers.parseIntSafe(card.get(Card.POOL_COST), 0);
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, retView, GameActionType.ACTION, patrizia, ctrl, null, baseBlood, basePool, 0, 0);
        if (!CardCostCalculator.canPayEffectiveCost(ctx)) {
            return Optional.empty();
        }
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(ctx);
        return Optional.of(new PatriziaEmployMode(null, eff.bloodCost(), eff.poolCost()));
    }

private static List<UUID> findHandMasterCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

private static List<UUID> findNonAbstainingReadyVampires(Game game) {
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPredatorOrPreyAllies(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> {
                    UUID vCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return vCtrl != null && !vCtrl.equals(ctrl.id())
                            && (vCtrl.equals(preyId) || vCtrl.equals(predId));
                })
                .filter(v -> CardRequirements.isAlly().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyOlderVampires(Game game, View ref) {
        int cap = ref.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap)
                .map(View::id)
                .toList();
    }

private static List<UUID> findReadyTremere(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Tremere").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findTorporVampiresWithBlood(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static boolean isOtherReadyKievBrother(Game game, View pavlo, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !v.id().equals(pavlo.id())
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && isVampire().test(game, v)
                && hasClan("Blood Brother").test(game, v)
                && (v.optionalCard().map(c -> c.hasSubtype("Kiev")).orElse(false)
                        || "Kiev".equalsIgnoreCase(v.optionalString(Attributes.NEW_BLOOD_CIRCLE).orElse(""))
                        || ActionModifier.isWildcardBloodBrotherCircle(v));
    }

private static boolean isPentweretTarget(Game game, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        if (isVampire().test(game, v)) {
            return v.integerValue(Attributes.CAPACITY, 0).value() <= 3;
        }
        if (isAlly().test(game, v)) {
            Card c = v.optionalCard().orElse(null);
            if (c == null) {
                return false;
            }
            int total = CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)
                    + CardCostCalculator.parsePrintedCost(c, Card.POOL_COST);
            return total <= 3;
        }
        return false;
    }

private static net.vekn.vtes.triggers.TriggerDefinitionBuilder padraicBlockOlderCombatStartDiscardTrigger() {
        return net.vekn.vtes.triggers.TriggerDefinitionBuilder.create("201812:block_older_discard")
                .name("Padraic Conroy: Controller Discards 1 Random Card When Blocking Older Vampire")
                .onCombatStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                        .ifPresent(padraic -> {
                            if (!context.combatFromBlock()
                                    || !context.defendingMinionId().map(padraic.id()::equals).orElse(false)) {
                                return;
                            }
                            View acting = context.actingMinionId().filter(game::hasView)
                                    .map(game::getView).orElse(null);
                            if (acting == null
                                    || !CardRequirements.isVampire().test(game, acting)
                                    || acting.integerValue(Attributes.CAPACITY, 0).value()
                                            <= padraic.integerValue(Attributes.CAPACITY, 0).value()) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(padraic.controllerId());
                            List<CardView> hand = ctrl.hand();
                            if (!hand.isEmpty()) {
                                CardView chosen = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                ctrl.discardCard(chosen);
                            }
                        }));
    }

private static boolean hasCardSubtypeToken(View v, String expected) {
        String raw = v.optionalString(Card.SUBTYPE)
                .filter(s -> !s.isBlank())
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split("[,/]")) {
            if (expected.equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }

private static TriggerDefinitionBuilder paoloSardenzoWraithBloodTrigger() {
        return TriggerDefinitionBuilder.create("201092:wraith_enter_play_blood")
                .name("Paolo Sardenzo: Gain 1 Blood When Wraith Enters Play")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(paolo -> {
                            List<View> untrackedWraiths = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> !v.optionalBoolean(WRAITH_ENTERED_TRACKED, false))
                                    .filter(v -> hasCardSubtypeToken(v, "Wraith"))
                                    .toList();
                            if (!paolo.optionalBoolean(Attributes.PAOLO_WRAITHS_SEEDED, false)) {
                                paolo.set(Attributes.PAOLO_WRAITHS_SEEDED, true);
                                for (View wraith : untrackedWraiths) {
                                    wraith.set(WRAITH_ENTERED_TRACKED, true);
                                }
                                return;
                            }
                            if (!untrackedWraiths.isEmpty()) {
                                for (View wraith : untrackedWraiths) {
                                    wraith.set(WRAITH_ENTERED_TRACKED, true);
                                }
                                StandardGameActions.gainBloodCapped(paolo, untrackedWraiths.size());
                            }
                        }));
    }

/**
     * Builds the master-phase upkeep ability of {@code Pariah} ({@code 201094}): during
     * controller's master phase (including torpor per {@code [LSJ 20011022]} / {@code [LSJ 20100902-2]}),
     * discard a master card from hand or lock Pariah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pariahMasterPhaseUpkeep() {
        String actionId = "201094:master_phase_upkeep";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pariah: Discard a Master Card or Lock Pariah")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .map(p -> findHandMasterCards(av.game(), p.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(pariah -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(pariah.controllerId());
                    if (cardId != null && game.hasView(cardId) && ctrl != null) {
                        View card = game.getView(cardId);
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
                            ctrl.discardCard(card.id());
                        } else {
                            pariah.set(Attributes.LOCKED, true);
                        }
                    } else {
                        pariah.set(Attributes.LOCKED, true);
                    }
                    pariah.markUsedThisTurn(actionId);
                }));
    }

    private static TriggerDefinitionBuilder pariahMasterPhaseEndLockTrigger() {
        String actionId = "201094:master_phase_upkeep";
        return TriggerDefinitionBuilder.create("201094:master_phase_end_lock")
                .name("Pariah: Lock at Master Phase End If Upkeep Not Paid")
                .onPhaseEnd(Phase.MASTER)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isAnyContested() && !v.isUsedThisTurn(actionId))
                        .ifPresent(pariah -> {
                            pariah.set(Attributes.LOCKED, true);
                            pariah.markUsedThisTurn(actionId);
                        }));
    }

private static ActionModifier pariahNoUndirectedExceptHunt() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && !source.isAnyContested()
                        && !action.isDirected()
                        && action.actionKind() != ActionKind.HUNT
                        && !StandardGameActions.HUNT.equals(action.definition().id())
                        ? Optional.of("Pariah cannot take undirected actions other than hunting")
                        : Optional.empty();
            }
        };
    }

private static ActionModifier parijatWraithZombieBlockLibraryBurn() {
        return new ActionModifier() {
            @Override
            public int blockAttemptLibraryBurnCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || actor == null
                        || !isAlly().test(game, actor)) {
                    return 0;
                }
                boolean actingWraithOrZombie = hasCardSubtypeToken(actor, "Wraith")
                        || hasCardSubtypeToken(actor, "Zombie");
                return actingWraithOrZombie ? 1 : 0;
            }
        };
    }

private static TriggerDefinitionBuilder parmenidesEnterPlayControlTrigger() {
        return TriggerDefinitionBuilder.create("201095:enter_play_predator_control")
                .name("Parmenides: Predator Takes Control on Entering Play From Uncontrolled")
                .onStateCheck()
                .includeUncontrolled()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(parm -> {
                    Region r = parm.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        parm.set(PARMENIDES_WAS_UNCONTROLLED, true);
                    } else if (r == Region.CONTESTED || parm.isAnyContested()) {
                        // [LSJ 20030304]: Entering play contested cancels predator control transfer.
                        if (parm.optionalBoolean(PARMENIDES_WAS_UNCONTROLLED, false)) {
                            parm.set(PARMENIDES_WAS_UNCONTROLLED, (String) null);
                        }
                    } else if (r == Region.READY
                            && parm.optionalBoolean(PARMENIDES_WAS_UNCONTROLLED, false)) {
                        parm.set(PARMENIDES_WAS_UNCONTROLLED, (String) null);
                        PlayerView owner = parm.ownerId() != null ? game.view().player(parm.ownerId()) : null;
                        PlayerView pred = owner != null ? owner.predator() : null;
                        if (pred != null && !pred.isOusted() && !pred.id().equals(owner.id())) {
                            parm.set(Attributes.CONTROLLER, pred.id());
                            parm.set(PARMENIDES_RETURN_ON_UNLOCK, true);
                            owner.reconcile();
                            pred.reconcile();
                            parm.syncProvidedGameActions();
                        }
                    }
                }));
    }

/**
     * Builds the ash-heap retainer employment action of {@code Patrizia Giovanni, Collector of
     * Secrets} ({@code 201098}): employ a retainer from controller's ash heap as a {@code +1}
     * stealth employ action ({@code [TOM 19960130]}) whose cost is increased by 1 blood
     * (requirements, discipline level per {@code [LSJ 20080803]}, and contests apply as normal).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder patriziaEmployAshRetainer() {
        return GameActionDefinitionBuilder.create("201098:employ_ash_retainer")
                .name("Patrizia Giovanni: Employ Retainer from Ash Heap (+1 Stealth, +1 Blood Cost)")
                .action(ActionDefinition.builder("201098:employ_ash_retainer")
                        .actionKind(ActionKind.EMPLOY)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View patrizia = action.actingMinion();
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (patrizia == null || ret == null
                                    || ret.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(patrizia.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            PatriziaEmployMode mode = resolvePatriziaEmployMode(game, patrizia, ctrl, ret).orElse(null);
                            Card card = ret.optionalCard().orElse(null);
                            if (mode == null || card == null) {
                                return;
                            }
                            if (mode.bloodCost() > 0) {
                                StandardGameActions.payBlood(patrizia, mode.bloodCost());
                            }
                            if (mode.poolCost() > 0) {
                                StandardGameActions.payPool(game, ctrl, mode.poolCost());
                            }
                            ret.set(Attributes.CONTROLLER, patrizia.controllerId());
                            if (mode.effectLevel() != null) {
                                ret.set(Attributes.EFFECT_LEVEL, mode.effectLevel());
                            }
                            int baseLife = Attributes.EFFECT_LEVEL_SUPERIOR.equals(mode.effectLevel())
                                    ? CryptCardHelpers.parseIntSafe(card.get(Attributes.SUPERIOR_LIFE),
                                            CryptCardHelpers.parseIntSafe(card.get(Card.LIFE), 1))
                                    : CryptCardHelpers.parseIntSafe(card.get(Card.LIFE), 1);
                            ret.set(Attributes.LIFE, Math.max(1, baseLife));
                            ret.moveTo(Region.IN_PLAY);
                            patrizia.attachView(ret);
                            game.checkContest(ret);
                            ctrl.reconcile();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(p -> findEmployableAshRetainers(av.game(), p))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findEmployableAshRetainers(game, subject).isEmpty()));
    }

/**
     * Builds the unlock-phase transfer ability of {@code Pavlo} ({@code 201105}): during your
     * unlock phase, move 1 blood from Pavlo to a ready Blood Brother of the Kiev circle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pavloUnlockBloodTransfer() {
        String actionId = "201105:kiev_blood_transfer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pavlo: Move 1 Blood to a Ready Kiev Circle Blood Brother")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(pavlo -> av.game().views()
                                .filter(v -> isOtherReadyKievBrother(av.game(), pavlo, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isOtherReadyKievBrother(game, provider, v)))
                .evaluate((game, av) -> av.provider().ifPresent(pavlo -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (pavlo.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || pavlo.isAnyContested()
                                    || pavlo.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !isOtherReadyKievBrother(game, pavlo, target)) {
                                return;
                            }
                            StandardGameActions.payBlood(pavlo, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            pavlo.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the steal-minion combat strike of {@code Pentweret} ({@code 201109}): in combat with
     * an ally costing 3 or fewer blood or pool or a vampire with capacity 3 or less, burn 2 blood
     * to strike: steal that minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pentweretStealStrike() {
        String actionId = "201109:steal_strike_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pentweret: Burn 2 Blood to Strike: Steal Opposing Minion")
                .combat(CombatEffectDefinition.builder("201109:steal_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("201109:steal_minion", StrikeKind.SPECIAL)
                                .allowedRanges(CombatRange.CLOSE)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        View opp = game.getView(oppId);
                                        PlayerView ctrl = game.view().player(striker.controllerId());
                                        if (ctrl != null && isPentweretTarget(game, opp)) {
                                            CryptCardHelpers.transferMinionControl(game, opp, ctrl);
                                        }
                                    }
                                })
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(2),
                        (game, subject) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (subject == null || subject.isAnyContested()
                                    || combat == null
                                    || !combat.isCombatant(subject.id())
                                    || combat.range() != CombatRange.CLOSE
                                    || combat.declaredStrike(subject.id()).isPresent()) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && isPentweretTarget(game, game.getView(oppId));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(pent -> StandardGameActions.payBlood(pent, 2)));
    }

/**
     * Builds the directed action of {@code Petru Sipos} ({@code 201117}): steal 1 blood from a
     * vampire in torpor.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder petruStealTorporBlood() {
        return GameActionDefinitionBuilder.create("201117:steal_torpor_blood")
                .name("Petru Sipos: Steal 1 Blood from a Vampire in Torpor (D)")
                .action(ActionDefinition.builder("201117:steal_torpor_blood")
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View petru = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (petru == null || target == null
                                    || target.isAnyContested()
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                    || target.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(target, 1);
                            StandardGameActions.gainBloodCapped(petru, 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> findTorporVampiresWithBlood(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findTorporVampiresWithBlood(game).isEmpty()));
    }

private static ActionModifier phaedymeBleedCamarillaStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.BLEED) {
                    return 0;
                }
                UUID bleedTargetId = action.effectiveTargetPlayerId().orElse(null);
                if (bleedTargetId == null) {
                    return 0;
                }
                boolean hasCam = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && bleedTargetId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                return hasCam ? 1 : 0;
            }
        };
    }

/**
     * Builds the unlock-phase removal ability of {@code Philippe de Marseilles} ({@code 201122}):
     * if there are any Gehenna cards in play during your unlock phase, remove Philippe from the
     * game to gain 6 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder philippeRemoveForPool() {
        String actionId = "201122:gehenna_remove_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Philippe de Marseilles: Remove from Game for 6 Pool (Gehenna in Play)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && hasGehennaEventInPlay().test(game, provider))
                .evaluate((game, av) -> av.provider().ifPresent(philippe -> {
                    PlayerView ctrl = game.view().player(philippe.controllerId());
                    for (View attached : List.copyOf(philippe.attachedViews())) {
                        attached.burn(Region.ASH_HEAP);
                    }
                    philippe.attachedTo().ifPresent(host -> host.detachView(philippe));
                    philippe.revokeProvidedGameActions();
                    philippe.set(Attributes.BLOOD, 0);
                    philippe.set(Attributes.LOCKED, false);
                    philippe.moveTo(Region.REMOVED);
                    ctrl.set(Attributes.POOL, ctrl.optionalInteger(Attributes.POOL, 0) + 6);
                    ctrl.reconcile();
                    game.reconcile();
                }));
    }

/**
     * Builds the Tremere-burning action of {@code Pieter van Dorn} ({@code 201125}): burn 1 blood
     * from a ready Tremere as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pieterBurnTremereBlood() {
        String actionId = "201125:burn_tremere_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pieter van Dorn: Burn 1 Blood from a Ready Tremere")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(trem -> {
                            if (trem.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !trem.isAnyContested()
                                    && hasClan("Tremere").test(game, trem)
                                    && trem.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(trem, 1);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyTremere(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !findReadyTremere(game).isEmpty()));
    }

/**
     * Builds the {@code +1} stealth action of {@code Pochtli} ({@code 201127}): move up to two
     * library cards from controller's ash heap to controller's library (shuffle afterward).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pochtliAshToLibrary() {
        return GameActionDefinitionBuilder.create("201127:ash_to_library")
                .name("Pochtli: Move Up to 2 Library Cards from Ash Heap to Library (+1 Stealth)")
                .action(ActionDefinition.builder("201127:ash_to_library")
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View pochtli = action.actingMinion();
                            if (pochtli == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(pochtli.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            for (String key : List.of(POCHTLI_CARD_1, POCHTLI_CARD_2)) {
                                action.optionalId(key)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.ASH_HEAP)
                                        .filter(c -> ctrl.id().equals(c.ownerId()))
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .ifPresent(c -> {
                                            c.moveTo(Region.LIBRARY);
                                            c.set(Attributes.INDEX, ctrl.library().size());
                                        });
                            }
                            CryptCardHelpers.shuffleLibrary(ctrl);
                        }))
                .argument(EntityChoiceArgument.builder(POCHTLI_CARD_1)
                        .description("Choose a library card from your ash heap to shuffle into your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(p -> findAshHeapLibraryCards(av.game(), p, null))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(POCHTLI_CARD_2)
                        .description("Choose a second library card from your ash heap to shuffle into your library (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            UUID first = av.optionalId(POCHTLI_CARD_1).orElse(null);
                            return av.subject()
                                    .map(p -> findAshHeapLibraryCards(av.game(), p, first))
                                    .orElse(List.of());
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !findAshHeapLibraryCards(game, subject, null).isEmpty()));
    }

private static TriggerDefinitionBuilder porphyrionEnterPlayTrigger() {
        return TriggerDefinitionBuilder.create("201129:enter_play_search_treaty")
                .name("Porphyrion: Arm Treaty of Laibach Search on Entering Play")
                .onStateCheck()
                .includeContested()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() || v.isAnyContested())
                        .filter(v -> !v.optionalBoolean(PORPHYRION_ENTER_PLAY_HANDLED, false))
                        .ifPresent(p -> {
                            p.set(PORPHYRION_ENTER_PLAY_HANDLED, true);
                            p.set(PORPHYRION_SEARCH_READY, true);
                            p.syncProvidedGameActions();
                        }));
    }

/**
     * Builds the enter-play search ability of {@code Porphyrion} ({@code 201129}): as Porphyrion
     * enters play (even before contest per LSJ 20080526), search controller's library for
     * {@code Treaty of Laibach} ({@code 102018}), reveal it, move it to hand, shuffle library, and
     * enforce hand-size discard.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder porphyrionSearchTreaty() {
        return GameActionDefinitionBuilder.create("201129:search_treaty")
                .name("Porphyrion: Search Library for Treaty of Laibach")
                .use()
                .allowOutOfPlayProvider()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.optionalBoolean(PORPHYRION_SEARCH_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && ctrl.library().stream()
                            .anyMatch(c -> CARD_TREATY_OF_LAIBACH.equals(
                                    c.optionalString(Attributes.CARD_ID).orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(porphyrion -> {
                    porphyrion.set(PORPHYRION_SEARCH_READY, (String) null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    CardView treaty = ctrl.library().stream()
                            .filter(c -> CARD_TREATY_OF_LAIBACH.equals(
                                    c.optionalString(Attributes.CARD_ID).orElse(null)))
                            .findFirst()
                            .orElse(null);
                    if (treaty != null) {
                        porphyrion.set(PORPHYRION_REVEALED_CARD, treaty.id().toString());
                        CryptCardHelpers.moveLibraryCardToHandAndShuffle(ctrl, treaty);
                        if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                            ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                        }
                    } else {
                        CryptCardHelpers.shuffleLibrary(ctrl);
                    }
                }));
    }

/**
     * Builds the conditional bleed bonus of {@code Porphyry} ({@code 201130}): +2 bleed against a
     * Methuselah who controls a location.
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect porphyryLocationBleedEffect() {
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
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID targetPlayerId = action.targetPlayerId().orElse(null);
                if (targetPlayerId == null) {
                    return value;
                }
                boolean controlsLocation = host.game().views()
                        .filter(View::isInPlay)
                        .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .anyMatch(v -> v.optionalCard().map(Card::isLocation).orElse(false));
                if (!controlsLocation) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 2), "+2 bleed vs location controller (Porphyry)");
            }
        };
    }

/**
     * Builds the blocked-hunt pre-range damage combat effect of {@code Portia} ({@code 201131}):
     * whenever her hunt is blocked, she takes 1 environmental damage before range in round 1.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder portiaBlockedHuntDamage() {
        return CombatEffectDefinition.builder("201131:blocked_hunt_dmg")
                .duration(CombatEffectDuration.COMBAT)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(v -> !v.isAnyContested())
                        .ifPresent(portia -> {
                            ActionView act = game.view().currentAction().orElse(null);
                            if (combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                    && act != null
                                    && act.actionKind() == ActionKind.HUNT
                                    && portia.id().equals(act.actingMinionId())) {
                                // [ANK 20170930]: Environmental normal damage before range so
                                // both minions can prevent/pool pre-range damage together.
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(portia.id())
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(portia.id())
                                        .sourceCardId("201131")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .build());
                            }
                        }));
    }

    /**
     * Builds the self-targeted press-grant ability of {@code Pugfar} ({@code 201136}) when Pugfar
     * himself has been clan-changed to {@code Tremere antitribu}.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pugfarGrantSelfPress() {
        return GameActionDefinitionBuilder.create("201136:grant_press_self")
                .name("Pugfar: Burn 1 Blood to Give Self 1 Press (If Tremere antitribu)")
                .combat(CombatEffectDefinition.builder("201136:press_effect_self")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201136:press_self")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> subject != null
                        && !subject.isAnyContested()
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && game.view().currentGameAction().isEmpty()
                        && hasClan("Tremere antitribu").test(game, subject))
                .evaluate((game, av) -> av.subject().ifPresent(pugfar -> StandardGameActions.payBlood(pugfar, 1)));
    }

/**
     * Builds the combat press-grant ability of {@code Pugfar} ({@code 201136}): burn 1 blood
     * from Pugfar to give a Tremere antitribu you control a press.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder pugfarGrantTremereAntiPress() {
        return GameActionDefinitionBuilder.create("201136:grant_press")
                .name("Pugfar: Burn 1 Blood to Give Controlled Tremere antitribu 1 Press")
                .combat(CombatEffectDefinition.builder("201136:press_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("201136:press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isVampire())
                .usable(allOf(isReady(), isCombatant(), hasCombatImpulse(), inCombatStep(CombatStep.PRESS)))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && game.view().currentGameAction().isEmpty()
                        && subject != null
                        && provider.controllerId().equals(subject.optionalId(Attributes.CONTROLLER).orElse(null))
                        && hasClan("Tremere antitribu").test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(pugfar -> StandardGameActions.payBlood(pugfar, 1)));
    }

/**
     * Builds the {@code +1} stealth clan-change action of {@code Qadir ul-Ghani} ({@code 201137}):
     * cost 1 blood; change Qadir's clan to any other vampire clan.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder qadirChangeClan() {
        String actionId = "201137:change_clan";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Qadir ul-Ghani: Change Clan (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .variableBloodCost((game, action) -> 1)
                        .resolveAction((game, action) -> {
                            View qadir = action.actingMinion();
                            String rawClan = action.optionalString(QADIR_NEW_CLAN).orElse(null);
                            if (qadir == null || rawClan == null || rawClan.isBlank()) {
                                return;
                            }
                            String canonical = normalizeVampireClanName(rawClan);
                            qadir.set(Attributes.CLAN, canonical);
                            qadir.markUsedThisTurn(actionId);
                            game.reconcile();
                        }))
                .argument(OptionChoiceArgument.clan(QADIR_NEW_CLAN, av -> {
                    String currentClan = av.subject()
                            .flatMap(s -> s.optionalString(Attributes.CLAN)
                                    .or(() -> s.optionalCard().map(c -> c.get(Card.CLAN))))
                            .orElse("");
                    return java.util.Arrays.stream(Clan.values())
                            .filter(c -> c != Clan.IMBUED)
                            .filter(c -> !CardRequirements.clansMatch(c.displayName(), currentClan))
                            .toList();
                }))
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !subject.isUsedThisTurn(actionId)));
    }

    private static String normalizeVampireClanName(String rawClan) {
        String display = rawClan.trim();
        try {
            display = Clan.valueOf(display).displayName();
        } catch (IllegalArgumentException ignored) {
            // Already a display name
        }
        if ("Assamite".equalsIgnoreCase(display)) {
            return "Banu Haqim";
        }
        if ("Followers of Set".equalsIgnoreCase(display)) {
            return "Ministry";
        }
        if (display.endsWith(" Antitribu")) {
            return display.substring(0, display.length() - " Antitribu".length()) + " antitribu";
        }
        return display;
    }

/**
     * Builds the minion-phase unlock ability of {@code Qawiyya el-Ghaduba} ({@code 201138}):
     * once per minion phase (per ANK 20190207), burn 2 blood to unlock.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder qawiyyaMinionPhaseUnlock() {
        String actionId = "201138:minion_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Qawiyya el-Ghaduba: Burn 2 Blood to Unlock (Once per Minion Phase)")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction().isEmpty()
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentGameAction().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST)
                .evaluate((game, av) -> av.provider().ifPresent(qawiyya -> {
                    if (qawiyya.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    StandardGameActions.payBlood(qawiyya, 2);
                    qawiyya.set(Attributes.LOCKED, false);
                    qawiyya.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the {@code [MERGED]} once-per-action bleed boost of {@code Quentin King III (ADV)}
     * ({@code 201142}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder quentinAdvMergedBleed() {
        return CryptCardHelpers.oncePerActionBurnBloodForBleed(
                "201142:merged_bleed",
                "Quentin King III (MERGED): Burn 1 Blood for +1 Bleed (Once Per Action)",
                QUENTIN_BLEED_ACTION,
                true);
    }

/**
     * Builds the {@code [MERGED]} unlock-phase blood ability of {@code Quentin King III (ADV)}
     * ({@code 201142}): during your unlock phase while ready, move 1 blood from the blood bank to
     * a ready older vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder quentinAdvMergedUnlockBlood() {
        String actionId = "201142:merged_unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Quentin King III (MERGED): Move 1 Blood to a Ready Older Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(q -> findReadyOlderVampires(av.game(), q))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !provider.isUsedThisTurn(actionId)
                        && !findReadyOlderVampires(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(quentin -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(older -> {
                            quentin.markUsedThisTurn(actionId);
                            StandardGameActions.gainBloodCapped(older, 1);
                        })));
    }

/**
     * Builds the referendum abstention ability of {@code Quentin} ({@code 201140}): once each
     * political action, Quentin may burn 1 blood to force a vampire to abstain (canceling that
     * vampire's votes and ballots).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder quentinForceAbstain() {
        return GameActionDefinitionBuilder.create("201140:force_abstain")
                .name("Quentin: Burn 1 Blood to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findNonAbstainingReadyVampires(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.hasActivePoliticalReferendum(),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    && Optional.ofNullable(subject.controllerId()).equals(ref.impulsePlayerId())
                                    && !ref.optionalBoolean(QUENTIN_USED_IN_REF, false)
                                    && !findNonAbstainingReadyVampires(game).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(quentin -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (ref == null || targetId == null || quentin.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(quentin, 1);
                    ref.forceAbstain(targetId, "Quentin");
                    ref.set(QUENTIN_USED_IN_REF, true);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

/**
     * Builds the influence-phase ash-heap revival ability of {@code Qufur am-Heru}
     * ({@code 201143}): if Qufur was burned from play, move him from owner's ash heap to owner's
     * uncontrolled region during owner's next influence phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder qufurReturnToUncontrolled() {
        return GameActionDefinitionBuilder.create("201143:return_to_uncontrolled")
                .name("Qufur am-Heru: Return from Ash Heap to Uncontrolled Region")
                .use()
                .allowOutOfPlayProvider()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && (provider.optionalBoolean(Attributes.QUFUR_RETURN_ACTIVE, false)
                                || provider.optionalBoolean(QUFUR_RETURN_ELIGIBLE, false))
                        && subject != null
                        && subject.id().equals(provider.ownerId())
                        && game.view().phase() == Phase.INFLUENCE
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(qufur -> {
                    qufur.moveTo(Region.UNCONTROLLED);
                    qufur.set(Attributes.BLOOD, 0);
                    qufur.set(Attributes.LOCKED, false);
                    qufur.set(Attributes.CONTROLLER, qufur.ownerId());
                    qufur.set(Attributes.QUFUR_RETURN_ACTIVE, (String) null);
                    qufur.set(Attributes.QUFUR_RETURN_PENDING, (String) null);
                    qufur.set(QUFUR_RETURN_ELIGIBLE, (String) null);
                    game.reconcile();
                }));
    }

/**
     * Builds the two-action ally-burning ability of {@code Quincy, The Trapper} ({@code 201144}):
     * burn an ally controlled by your predator or prey with two +1 stealth directed actions
     * (in two different turns per {@code [ANK 20170202]} / NRA).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder quincyTrapAllyAction() {
        String actionId = "201144:trap_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Quincy, The Trapper: Burn Predator/Prey Ally in Two Actions (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View quincy = action.actingMinion();
                            quincy.markUsedThisTurn(actionId);
                            action.targetMinion()
                                    .filter(ally -> findPredatorOrPreyAllies(game, quincy).contains(ally.id()))
                                    .ifPresent(ally -> {
                                        int count = ally.optionalInteger(QUINCY_TRAP_COUNTERS, 0) + 1;
                                        if (count >= 2) {
                                            ally.set(QUINCY_TRAP_COUNTERS, (String) null);
                                            ally.burn(Region.ASH_HEAP);
                                        } else {
                                            ally.set(QUINCY_TRAP_COUNTERS, count);
                                        }
                                    });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(q -> findPredatorOrPreyAllies(av.game(), q))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !actor.isAnyContested()
                                && !actor.isUsedThisTurn(actionId)
                                && !findPredatorOrPreyAllies(game, actor).isEmpty()));
    }

    /**
     * Builds the once-per-game weapon-equip ability of {@code Qadir al-Asmai} ({@code 201813}):
     * during controller's unlock phase, equip a weapon from hand (paying costs, checking weapon
     * requirements and uniqueness contests, and replacing the played card).
     */
    private static GameActionDefinitionBuilder qadirAlAsmaiEquipWeapon() {
        return GameActionDefinitionBuilder.create("201813:equip_weapon")
                .name("Qadir al-Asmai: Equip Weapon from Hand (Once Per Game)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.optionalBoolean(Attributes.QADIR_EQUIP_USED, false)
                            || Boolean.parseBoolean(provider.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && !findQadirEquippableWeapons(game, provider, ctrl).isEmpty();
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            View qadir = av.provider().orElse(null);
                            UUID ctrlId = av.subject().map(View::id).orElse(null);
                            PlayerView ctrl = ctrlId != null ? av.game().view().player(ctrlId) : null;
                            return qadir != null && ctrl != null
                                    ? findQadirEquippableWeapons(av.game(), qadir, ctrl)
                                    : List.of();
                        })
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(qadir -> {
                    PlayerView ctrl = game.view().player(qadir.controllerId());
                    if (ctrl == null || qadir.optionalBoolean(Attributes.QADIR_EQUIP_USED, false)) {
                        return;
                    }
                    actionView.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(w -> w.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                            .ifPresent(weapon -> {
                                Card card = weapon.optionalCard().orElse(null);
                                if (card == null || !canQadirEquipWeapon(game, qadir, ctrl, weapon)) {
                                    return;
                                }
                                int baseBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                                int basePool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                                CostModifier.CostContext ctx = new CostModifier.CostContext(
                                        game, card, weapon, GameActionType.ACTION, qadir, ctrl, null,
                                        baseBlood, basePool, 0, 0);
                                CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(ctx);
                                if (eff.bloodCost() > 0) {
                                    StandardGameActions.payBlood(qadir, eff.bloodCost());
                                }
                                if (eff.poolCost() > 0) {
                                    StandardGameActions.payPool(game, ctrl, eff.poolCost());
                                }
                                weapon.moveTo(Region.IN_PLAY);
                                qadir.attachView(weapon);
                                qadir.set(Attributes.QADIR_EQUIP_USED, true);
                                game.checkContest(weapon);
                                ctrl.reconcile();
                                GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                game.reconcile();
                            });
                }));
    }

    private static List<UUID> findQadirEquippableWeapons(Game game, View qadir, PlayerView ctrl) {
        return ctrl.hand().stream()
                .filter(w -> canQadirEquipWeapon(game, qadir, ctrl, w))
                .map(View::id)
                .toList();
    }

    private static boolean canQadirEquipWeapon(Game game, View qadir, PlayerView ctrl, View weapon) {
        if (Boolean.parseBoolean(qadir.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))) {
            return false;
        }
        Card card = weapon.optionalCard().orElse(null);
        if (card == null || card.weaponDefinition().isEmpty()) {
            return false;
        }
        List<GameActionDefinition> equipDefs = card.gameActions(game)
                .filter(def -> def.type() == GameActionType.ACTION)
                .toList();
        if (!equipDefs.isEmpty() && equipDefs.stream().noneMatch(def -> def.isAssignable(game, qadir))) {
            return false;
        }
        int baseBlood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int basePool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, weapon, GameActionType.ACTION, qadir, ctrl, null, baseBlood, basePool, 0, 0);
        return CardCostCalculator.canPayEffectiveCost(ctx);
    }

    /**
     * Builds the influence-phase counter transfer ability of {@code Paul "Sixofswords29" Moreton}
     * ({@code 201103}) ({@code [RTR 20180303]}).
     */
    private static GameActionDefinitionBuilder paulMoretonInfluenceCounter() {
        String actionId = "201103:influence_counter";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Paul \"Sixofswords29\" Moreton: Move 1 Pool to Uncontrolled Imbued")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.UNCONTROLLED, EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(ctrl -> findOwnUncontrolledByType(av.game(), ctrl.id(), "Imbued", null))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().activePlayerId())
                            || game.view().phase() != Phase.INFLUENCE
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && ctrl.pool() >= 1
                            && !findOwnUncontrolledByType(game, ctrl.id(), "Imbued", null).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(paul -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            PlayerView ctrl = game.view().player(paul.controllerId());
                            if (ctrl == null || ctrl.pool() < 1
                                    || target.optionalEnum(Attributes.REGION, Region.class, null)
                                            != Region.UNCONTROLLED) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                            paul.markUsedThisTurn(actionId);
                        })));
    }

    private static List<UUID> findOwnUncontrolledByType(Game game, UUID ctrlId, String type, String clan) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> type == null || type.equalsIgnoreCase(v.get(Card.TYPE)))
                .filter(v -> clan == null || hasClan(clan).test(game, v))
                .map(View::id)
                .toList();
    }

    private static final String PAUL_CORDWOOD_LIMIT_KEY = "201100:crypt_exile_mod";

    /**
     * Builds the stealth mode of {@code Paul Cordwood} ({@code 201100}): once each action, remove
     * the top card of controller's crypt from the game for +1 stealth.
     */
    private static GameActionDefinitionBuilder paulCordwoodStealth() {
        return GameActionDefinitionBuilder.create("201100:crypt_exile_stealth")
                .name("Paul Cordwood: Remove Top Crypt Card for +1 Stealth (Once Per Action)")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        CardRequirements.canGainStealth(),
                        CryptCardHelpers.withinUsageLimit(PAUL_CORDWOOD_LIMIT_KEY, UsageLimit.ONCE_PER_ACTION),
                        (game, subject) -> {
                            if (game == null || subject == null || subject.isAnyContested()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null && !ctrl.crypt().isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(paul -> {
                    PlayerView ctrl = game.view().player(paul.controllerId());
                    if (ctrl == null || ctrl.crypt().isEmpty()) {
                        return;
                    }
                    CardView top = ctrl.crypt().getFirst();
                    top.moveTo(Region.REMOVED);
                    ctrl.reconcile();
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(Attributes.STEALTH, a.optionalInteger(Attributes.STEALTH, 0) + 1);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    CryptCardHelpers.recordUsage(game, paul, PAUL_CORDWOOD_LIMIT_KEY, UsageLimit.ONCE_PER_ACTION);
                }));
    }

    /**
     * Builds the intercept mode of {@code Paul Cordwood} ({@code 201100}): once each action,
     * remove the top card of controller's crypt from the game for +1 intercept.
     */
    private static GameActionDefinitionBuilder paulCordwoodIntercept() {
        return GameActionDefinitionBuilder.create("201100:crypt_exile_intercept")
                .name("Paul Cordwood: Remove Top Crypt Card for +1 Intercept (Once Per Action)")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        CardRequirements.isReadyToReact(),
                        CardRequirements.canGainIntercept(),
                        CryptCardHelpers.withinUsageLimit(PAUL_CORDWOOD_LIMIT_KEY, UsageLimit.ONCE_PER_ACTION),
                        (game, subject) -> {
                            if (game == null || subject == null || subject.isAnyContested()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null && !ctrl.crypt().isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(paul -> {
                    PlayerView ctrl = game.view().player(paul.controllerId());
                    if (ctrl == null || ctrl.crypt().isEmpty()) {
                        return;
                    }
                    CardView top = ctrl.crypt().getFirst();
                    top.moveTo(Region.REMOVED);
                    ctrl.reconcile();
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(Attributes.INTERCEPT, a.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    CryptCardHelpers.recordUsage(game, paul, PAUL_CORDWOOD_LIMIT_KEY, UsageLimit.ONCE_PER_ACTION);
                }));
    }

    /**
     * Builds the bleed-boost ability of {@code Paul Forrest, False Prophet} ({@code 201102}):
     * during a bleed action (even while Paul is locked or in torpor per {@code [ANK 20220705]},
     * before Action Resolution per {@code [ANK 20231124]}), burn 1 blood to give the acting
     * controlled Ravnos +1 bleed.
     */
    private static GameActionDefinitionBuilder paulForrestRavnosBleed() {
        String actionId = "201102:ravnos_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Paul Forrest: Burn 1 Blood for +1 Bleed on Acting Controlled Ravnos")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.outcome().isPresent()
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || !CryptCardHelpers.withinUsageLimit(actionId, UsageLimit.ONCE_PER_ACTION)
                                    .test(game, provider)) {
                        return false;
                    }
                    ActionState st = action.state();
                    if (st != ActionState.DECLARED
                            && st != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && st != ActionState.MODIFY_ACTION
                            && st != ActionState.SELECT_BLOCKERS
                            && st != ActionState.BLOCK_ATTEMPT
                            && st != ActionState.BLOCKS_DECLINED) {
                        return false;
                    }
                    View actor = action.actingMinion();
                    return subject.id().equals(actor.controllerId())
                            && isVampire().test(game, actor)
                            && hasClan("Ravnos").test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(paul -> {
                    if (paul.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(paul, 1);
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(Attributes.BLEED_AMOUNT, a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    CryptCardHelpers.recordUsage(game, paul, actionId, UsageLimit.ONCE_PER_ACTION);
                }));
    }

    private static final String PAULO_WAS_UNCONTROLLED = "pauloWasUncontrolled";

    /**
     * Trigger arming {@link Attributes#PAULO_BLOOD_READY} when {@code Paulo de Castille}
     * ({@code 201104}) enters play during controller's influence phase.
     */
    private static TriggerDefinitionBuilder pauloEnterPlayInfluenceTrigger() {
        return TriggerDefinitionBuilder.create("201104:enter_play_arm")
                .name("Paulo de Castille: Arm Influence Blood Transfer on Entering Play")
                .onStateCheck()
                .includeUncontrolled()
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(paulo -> {
                    Region r = paulo.optionalEnum(Attributes.REGION, Region.class, null);
                    if (r == Region.UNCONTROLLED) {
                        paulo.set(PAULO_WAS_UNCONTROLLED, true);
                    } else if (r == Region.READY
                            && !paulo.isAnyContested()
                            && paulo.optionalBoolean(PAULO_WAS_UNCONTROLLED, false)) {
                        paulo.set(PAULO_WAS_UNCONTROLLED, (String) null);
                        if (game.view().phase() == Phase.INFLUENCE
                                && paulo.controllerId().equals(game.view().activePlayerId())) {
                            paulo.set(Attributes.PAULO_BLOOD_READY, true);
                        }
                    } else if (r == Region.CONTESTED || paulo.isAnyContested()) {
                        paulo.set(PAULO_WAS_UNCONTROLLED, (String) null);
                    }
                }));
    }

    /**
     * Builds the influence-phase blood move of {@code Paulo de Castille} ({@code 201104}): after
     * Paulo enters play during controller's influence phase, move 1 blood from Paulo to a Lasombra
     * in controller's uncontrolled region.
     */
    private static GameActionDefinitionBuilder pauloInfluenceBloodTransfer() {
        return GameActionDefinitionBuilder.create("201104:influence_blood")
                .name("Paulo de Castille: Move 1 Blood to Uncontrolled Lasombra")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.UNCONTROLLED, EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.subject()
                                .map(ctrl -> findOwnUncontrolledByType(av.game(), ctrl.id(), "Vampire", "Lasombra"))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.PAULO_BLOOD_READY, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().activePlayerId())
                        && game.view().phase() == Phase.INFLUENCE
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findOwnUncontrolledByType(game, subject.id(), "Vampire", "Lasombra").isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(paulo -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (paulo.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || target.optionalEnum(Attributes.REGION, Region.class, null)
                                            != Region.UNCONTROLLED
                                    || !hasClan("Lasombra").test(game, target)) {
                                return;
                            }
                            StandardGameActions.payBlood(paulo, 1);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                            paulo.set(Attributes.PAULO_BLOOD_READY, (String) null);
                        })));
    }

    /**
     * Builds the strike prohibition modifier of {@code Pedro Cortez} ({@code 201108}): Pedro cannot
     * end combat as a strike.
     */
    private static CombatModifier pedroCortezForbidCombatEnds() {
        return new CombatModifier() {
            @Override
            public Optional<String> strikeDeclarationProhibitionReason(
                    Game game,
                    CombatView combat,
                    View source,
                    View striker,
                    net.vekn.vtes.effects.combat.StrikeCandidate candidate) {
                if (source.id().equals(striker.id())
                        && !source.isAnyContested()
                        && candidate.kind() == StrikeKind.COMBAT_ENDS) {
                    return Optional.of("Pedro Cortez cannot end combat as a strike");
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Builds the combat-duration marker of {@code Petaniqua} ({@code 201112}): on combat rounds
     * 2+, opposing minions take 2 environmental damage before range ({@code [RTR 19970630]},
     * {@code [ANK 20170930]}), dispatched by {@code CombatView.reapplyCombatDurationRoundGrants}.
     */
    private static CombatEffectDefinition.Builder petaniquaRound2EnvDamage() {
        return CombatEffectDefinition.builder("201112:round2_env_damage")
                .duration(CombatEffectDuration.COMBAT);
    }

    /**
     * Builds the ally/retainer cost discount of {@code Petaniqua} ({@code 201112}): allies and
     * retainers cost her -1 blood or pool (active even when merged underneath {@code 201113}).
     */
    private static CostModifier petaniquaAllyRetainerDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isAnyContested()
                        || context.payingMinion() == null
                        || !source.id().equals(context.payingMinion().id())
                        || context.card() == null) {
                    return CostDelta.ZERO;
                }
                String type = context.card().get(Card.TYPE);
                if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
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
     * Builds the once-per-combat press grant of {@code Petaniqua (ADV)} ({@code 201113}): burn 1
     * blood for 1 press during {@link CombatStep#PRESS} ({@code [PIB 20150121]}).
     */
    private static CombatEffectDefinition.Builder petaniquaAdvPress() {
        return CombatEffectDefinition.builder("201113:press_effect")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("201113:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .bloodCost(1)
                        .build());
    }

    /**
     * Builds the maneuver ability of {@code Peter "Outback295" Rophail} ({@code 201115}): while in
     * combat with a monster, burn 1 conviction to get a maneuver during
     * {@link CombatStep#DETERMINE_RANGE}.
     */
    private static GameActionDefinitionBuilder peterRophailConvictionManeuver() {
        return GameActionDefinitionBuilder.create("201115:conviction_maneuver")
                .name("Peter \"Outback295\" Rophail: Burn 1 Conviction for 1 Maneuver vs Monster")
                .combat(CombatEffectDefinition.builder("201115:maneuver_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DETERMINE_RANGE)
                        .maneuverGrant(ManeuverGrant.builder("201115:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .assignable(isMinion())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        inCombatStep(CombatStep.DETERMINE_RANGE),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || StandardGameActions.convictionCount(subject) < 1) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || subject.id().equals(combat.lastManeuverMinionId().orElse(null))) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId)
                                    && CardRequirements.isMonster().test(game, game.getView(oppId));
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(peter -> StandardGameActions.payConviction(peter, 1)));
    }

    /**
     * Builds the +1 blood surcharge of {@code Phagian} ({@code 201119}) when another ready
     * controlled vampire without actual Necromancy plays a card requiring Necromancy using
     * Phagian's ability.
     */
    private static CostModifier phagianNecromancySurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isAnyContested()
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || context.payingMinion() == null
                        || context.card() == null
                        || context.card().isCrypt()
                        || context.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                View payer = context.payingMinion();
                if (!source.controllerId().equals(payer.optionalId(Attributes.CONTROLLER).orElse(null))
                        || !isVampire().test(context.game(), payer)) {
                    return CostDelta.ZERO;
                }
                if (context.card().get(Disciplines.NECROMANCY) == null) {
                    return CostDelta.ZERO;
                }
                if (CardRequirements.hasActualDiscipline(Disciplines.NECROMANCY).test(context.game(), payer)) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(1);
            }
        };
    }

    /**
     * Builds the discard-phase unlock ability of {@code Pherydima} ({@code 201120}): during your
     * discard phase, burn 1 pool to unlock Pherydima.
     */
    private static GameActionDefinitionBuilder pherydimaDiscardUnlock() {
        String actionId = "201120:discard_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Pherydima: Burn 1 Pool to Unlock (Discard Phase)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().activePlayerId())
                            || game.view().phase() != Phase.DISCARD
                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(pherydima -> {
                    PlayerView ctrl = game.view().player(pherydima.controllerId());
                    if (ctrl == null || ctrl.pool() < 1) {
                        return;
                    }
                    StandardGameActions.payPool(game, ctrl, 1);
                    pherydima.set(Attributes.LOCKED, false);
                }));
    }

    private static List<UUID> findOlderTorporVampires(Game game, View actor) {
        int cap = actor.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() > cap)
                .map(View::id)
                .toList();
    }

    private static boolean isPhillipeMandatoryDiablerieCondition(Game game, View subject) {
        return subject != null
                && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !subject.isAnyContested()
                && !subject.optionalBoolean(Attributes.LOCKED, false)
                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                && subject.controllerId().equals(game.view().activePlayerId())
                && game.view().phase() == Phase.MINION
                && !findOlderTorporVampires(game, subject).isEmpty();
    }

    /**
     * Builds the block restriction and mandatory-diablerie enforcement of {@code Phillipe Rigaud}
     * ({@code 201123}) ({@code [LSJ 20050514]}, {@code [ANK 20211010]}).
     */
    private static ActionModifier phillipeRigaudModifiers() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actingMinion, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && !source.isAnyContested()
                        && !action.isDirected();
            }

            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String requestedActionDefId) {
                if (!source.id().equals(actingMinion.id()) || source.isAnyContested() || requestedActionDefId == null) {
                    return Optional.empty();
                }
                if (!isPhillipeMandatoryDiablerieCondition(game, actingMinion)) {
                    return Optional.empty();
                }
                if ("201123:mandatory_diablerie".equals(requestedActionDefId)
                        || StandardGameActions.DIABLERIE.equals(requestedActionDefId)) {
                    return Optional.empty();
                }
                boolean isActionType = game.gameActionDefinitions().findById(requestedActionDefId)
                        .map(d -> d.type() == GameActionType.ACTION)
                        .orElse(false);
                if (isActionType) {
                    return Optional.of("Phillipe Rigaud must attempt to diablerize an older vampire in torpor");
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Builds the mandatory diablerie action of {@code Phillipe Rigaud} ({@code 201123}): while not
     * forced to hunt and an older vampire is in torpor, Phillipe must attempt to diablerize one.
     */
    private static GameActionDefinitionBuilder phillipeRigaudMandatoryDiablerie() {
        String actionId = "201123:mandatory_diablerie";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Phillipe Rigaud: Mandatory Diablerie of Older Vampire in Torpor")
                .action(ActionDefinition.builder(actionId)
                        .actionKind(ActionKind.DIABLERIE)
                        .directed(true)
                        .resolveAction(net.vekn.vtes.effects.standard.StandardMinionLifecycleActions::resolveDiablerieAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(p -> findOlderTorporVampires(av.game(), p))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> isPhillipeMandatoryDiablerieCondition(game, subject)
                                && !subject.isUsedThisTurn(actionId)))
                .mandatory((game, subject) -> isPhillipeMandatoryDiablerieCondition(game, subject)
                        && !subject.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedThisTurn(actionId)));
    }

    private static List<UUID> findPreyAshAlliesOrRetainers(Game game, View prejudice) {
        PlayerView ctrl = game.view().player(prejudice.controllerId());
        if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
            return List.of();
        }
        return ctrl.prey().ashHeap().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Ally".equalsIgnoreCase(card.get(Card.TYPE))
                                || "Retainer".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the bleed-boost ability of {@code Prejudice} ({@code 201132}): once each action before
     * Action Resolution ({@code [ANK 20180514]}, {@code [ANK 20231124]}), remove an ally or
     * retainer in controller's prey's ash heap from the game for +2 bleed.
     */
    private static GameActionDefinitionBuilder prejudiceExileAshBleed() {
        String actionId = "201132:exile_ash_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Prejudice: Remove Ally/Retainer from Prey's Ash Heap for +2 Bleed")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(p -> findPreyAshAlliesOrRetainers(av.game(), p))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || subject == null || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !provider.id().equals(action.actingMinionId())
                            || action.outcome().isPresent()
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())
                            || !CryptCardHelpers.withinUsageLimit(actionId, UsageLimit.ONCE_PER_ACTION)
                                    .test(game, provider)) {
                        return false;
                    }
                    ActionState st = action.state();
                    if (st != ActionState.DECLARED
                            && st != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                            && st != ActionState.MODIFY_ACTION
                            && st != ActionState.SELECT_BLOCKERS
                            && st != ActionState.BLOCK_ATTEMPT
                            && st != ActionState.BLOCKS_DECLINED) {
                        return false;
                    }
                    return !findPreyAshAlliesOrRetainers(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(prejudice -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            UUID cardOwnerId = card.ownerId();
                            card.moveTo(Region.REMOVED);
                            if (cardOwnerId != null && game.hasView(cardOwnerId)) {
                                game.view().player(cardOwnerId).reconcile();
                            }
                            ActionView a = game.view().mandatoryCurrentAction();
                            a.set(Attributes.BLEED_AMOUNT, a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 2);
                            a.set(Attributes.CONSECUTIVE_PASSES, 0);
                            CryptCardHelpers.recordUsage(game, prejudice, actionId, UsageLimit.ONCE_PER_ACTION);
                        })));
    }

    /**
     * Builds the bleed bonus modifier of {@code Preston Varrick} ({@code 201133}): +1 bleed when
     * bleeding a Methuselah who controls a ready ally.
     */
    private static ActionModifier prestonBleedVsAlly() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id()) || source.isAnyContested()) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean controlsReadyAlly = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && isAlly().test(game, v));
                return controlsReadyAlly ? 1 : 0;
            }
        };
    }

    private static List<UUID> findYoungerNonAbstainingCamarillaVampires(Game game, View anne) {
        int anneCap = anne.integerValue(Attributes.CAPACITY, 0).value();
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < anneCap)
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the polling-step force-abstain ability of {@code Queen Anne (G6)} ({@code 201647}):
     * during the polling step of a referendum she called (not auto-passed per {@code [PIB 20150105]}),
     * burn 1 blood to force a younger Camarilla vampire to abstain.
     */
    private static GameActionDefinitionBuilder queenAnneG6ForceAbstain() {
        return GameActionDefinitionBuilder.create("201647:force_abstain")
                .name("Queen Anne (G6): Burn 1 Blood to Force Younger Camarilla Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(anne -> findYoungerNonAbstainingCamarillaVampires(av.game(), anne))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    UUID callerId = ref.action().map(ActionView::actingMinionId)
                            .or(ref::callingMinionId)
                            .orElse(null);
                    return provider.id().equals(callerId)
                            && !findYoungerNonAbstainingCamarillaVampires(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(anne -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || anne.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(anne, 1);
                    ref.forceAbstain(targetId, "Queen Anne (G6)");
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    /**
     * Trigger arming {@link Attributes#QUEEN_ANNE_G6_UNLOCK_READY} when {@code Queen Anne (G6)}
     * ({@code 201647}) completes a diablerie.
     */
    private static TriggerDefinitionBuilder queenAnneG6DiablerieUnlockTrigger() {
        return TriggerDefinitionBuilder.create("201647:diablerie_unlock_arm")
                .name("Queen Anne (G6): Arm Optional Unlock After Diablerie")
                .onDiablerieCompleted()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(anne -> anne.set(Attributes.QUEEN_ANNE_G6_UNLOCK_READY, true)));
    }

    /**
     * Builds the optional post-diablerie unlock ability of {@code Queen Anne (G6)} ({@code 201647}).
     */
    private static GameActionDefinitionBuilder queenAnneG6DiablerieUnlock() {
        return GameActionDefinitionBuilder.create("201647:diablerie_unlock")
                .name("Queen Anne (G6): Unlock After Diablerie")
                .use()
                .allowOutOfTurn()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(Attributes.QUEEN_ANNE_G6_UNLOCK_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(anne -> {
                    anne.set(Attributes.LOCKED, false);
                    anne.set(Attributes.QUEEN_ANNE_G6_UNLOCK_READY, (String) null);
                }));
    }
}
