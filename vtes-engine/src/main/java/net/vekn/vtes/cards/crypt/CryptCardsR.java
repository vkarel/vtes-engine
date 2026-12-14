package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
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
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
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
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.hasMatchingHandCard;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.matchingHandCardArgument;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.rosaMartinezUnlockRegentBloodTrigger;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsR, 87 cards).
 */
public final class CryptCardsR {

    private CryptCardsR() {
    }

    /**
     * Registers part 1 of CryptCardsR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201147")
                        .name("Rabbat, The Sewer Goddess (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI FOR OBF")
                        .redList()
                        .combatEffect(rabbatTorporOrBurnStrike())
                        .trigger(rabbatHuntPoolTrigger())
                        .providedGameAction(rabbatHuntPoolTransfer())
                        .actionModifier(rabbatRestrictions()));

        add(cards, CardBuilder.create("201148")
                        .name("Rachel Brandywine (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Cleveland")
                        .disciplines("ani AUS DEM OBF PRO")
                        .bleed(2)
                        .trigger(rachelDiscardPhaseTrackTrigger())
                        .providedGameAction(rachelShuffleDiscarded()));

        add(cards, CardBuilder.create("201149")
                        .name("Radeyah (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201149", "Radeyah: Enter Combat with a Ministry", 0, 0,
                                (actor, cand) -> !actor.controllerId().equals(cand.controllerId())
                                        && isVampire().test(actor.game(), cand)
                                        && hasClan("Ministry").test(actor.game(), cand))));

        add(cards, CardBuilder.create("201150")
                        .name("Radu Bistri (G4)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.CARDINAL)
                        .disciplines("ani pre vic AUS DOM")
                        .providedGameAction(raduBistriPurchasePactBlood()));

        add(cards, CardBuilder.create("201151")
                        .name("Rafael de Corazon (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("AUS CEL DOM OBF PRE")
                        .bleed(3)
                        .attributeEffect(Attributes.TITLE_CONTEST_FORCE_YIELD, "true"));

        add(cards, CardBuilder.create("201152")
                        .name("Rafaele Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf NEC")
                        .bleed(2)
                        .gameAction(rafaeleBleedPredator()));

        add(cards, CardBuilder.create("201153")
                        .name("Raful al-Zarqa (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec obf AUS")
                        .scarce()
                        .gameAction(CryptCardHelpers.burnBloodForStealth(
                                "201153", "Raful al-Zarqa", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201660")
                        .name("Ragnar Nordstrom (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot ANI FOR PRO")
                        .combatModifier(ragnarStrengthVsAllyOrYounger())
                        .costModifier(ragnarProteanDiscount()));

        add(cards, CardBuilder.create("201154")
                        .name("Rain (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel chi dem pot pre AUS")
                        .actionModifier(rainStealthVsUntitledMethuselah()));

        add(cards, CardBuilder.create("201155")
                        .name("Rake (G1)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Atlanta")
                        .disciplines("aus cel pot PRE")
                        .attributeEffect(strengthBonusVsClan(
                                "Ventrue", 1, "+1 strength vs Ventrue (Rake)")));

        add(cards, CardBuilder.create("201156")
                        .name("Ramiel DuPre (G1)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus cel dom PRE"));

        add(cards, CardBuilder.create("201157")
                        .name("Ramiro (G2)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom obt vic"));

        add(cards, CardBuilder.create("201158")
                        .name("Ramona (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .providedGameAction(ramonaUnlockMoveBlood()));

        add(cards, CardBuilder.create("201159")
                        .name("Ramona (G2 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .advanced()
                        .providedGameAction(ramonaAdvUnlockMoveBlood())
                        .providedGameAction(ramonaAdvMergedMasterBloodToPool()));

        add(cards, CardBuilder.create("201160")
                        .name("Randall (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("ANI AUS FOR PRO")
                        .providedGameAction(randallPreventOtherDamage()));

        add(cards, CardBuilder.create("201161")
                        .name("Randel, The Coward (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obt"));

        add(cards, CardBuilder.create("201162")
                        .name("Ranjan Rishi, Camarilla Scholar (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for DOM PRE")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Brujah", 1)));

        add(cards, CardBuilder.create("201163")
                        .name("Ransam, The Old Man (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL PRE")
                        .combatModifier(ransamStrengthVsTremere()));

        add(cards, CardBuilder.create("201164")
                        .name("Raphael Catarari (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot tha OBF PRE")
                        .bleed(2)
                        .attributeEffect(raphaelOddBloodNoUnlock())
                        .providedGameAction(raphaelMasterPhaseBloodAdjust()));

        add(cards, CardBuilder.create("201165")
                        .name("Raphaela Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot pre DOM NEC"));

        add(cards, CardBuilder.create("201769")
                        .name("Rasha Tarabzouni (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obl pre DOM POT")
                        .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201166")
                        .name("Rashid Stockton (G5)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obf vic")
                        .blackHand());

        add(cards, CardBuilder.create("201167")
                        .name("Rashiel (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for val"));

        add(cards, CardBuilder.create("201168")
                        .name("Rathmere (G5)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pro FOR")
                        .attributeEffect(rathmereStrengthEffect()));

        add(cards, CardBuilder.create("201610")
                        .name("Rayne (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("201169")
                        .name("Raziya Samater (G2)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot"));

        add(cards, CardBuilder.create("201170")
                        .name("Rebekah (G3)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Athens")
                        .disciplines("AUS CEL DOM OBF QUI")
                        .bloodCursed()
                        .providedGameAction(rebekahPollingDiscardAusForVotes()));

        add(cards, CardBuilder.create("201171")
                        .name("Rebekka, Chantry Elder of Munich (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot AUS PRE THA")
                        .actionModifier(CryptCardHelpers.bleedVsTargetWithReadyClan("Malkavian", 1))
                        .actionModifier(CryptCardHelpers.flatStealth(1)));

        add(cards, CardBuilder.create("201172")
                        .name("Redbone McCray (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pro AUS PRE")
                        .gameAction(redboneEnterCombat()));

        add(cards, CardBuilder.create("201173")
                        .name("Reg Driscoll (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for pre OBF THN")
                        .bleed(2)
                        .trigger(regDriscollEquipMoveTrigger())
                        .providedGameAction(regDriscollMoveEquipment()));

        add(cards, CardBuilder.create("201174")
                        .name("Regilio, The Seeker of Akhenaten (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf"));

        add(cards, CardBuilder.create("201648")
                        .name("Regina Blake (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("AUS PRE")
                        .alternateCostSource(reginaAlternateCostSource())
                        .providedGameAction(reginaPayForLocation()));

        add(cards, CardBuilder.create("201175")
                        .name("Regina Giovanni, The Right Hand of Augustus (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for DOM NEC POT")
                        .costModifier(reginaGiovanniAllyRetainerDiscount()));

        add(cards, CardBuilder.create("201176")
                        .name("Reginald Moore (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("PRE")
                        .combatModifier(reginaldStrengthVsTremere())
                        .actionModifier(reginaldTremereRestrictions()));

        add(cards, CardBuilder.create("201177")
                        .name("Reiner Stoschka (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf AUS DEM THA")
                        .masterDisciplineCardsAreTrifles());
    }

    /**
     * Registers part 2 of CryptCardsR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201178")
                        .name("Remilliard, Devout Crusader (G2)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pre AUS"));

        add(cards, CardBuilder.create("201179")
                        .name("Renenet (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ser OBF PRE"));

        add(cards, CardBuilder.create("201180")
                        .name("Reverend Adams (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus PRE")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, -1))
                        .actionModifier(reverendAdamsOlderBlockerNoLock()));

        add(cards, CardBuilder.create("201181")
                        .name("Reverend Adams (G4 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus PRE")
                        .advanced()
                        .actionModifier(reverendAdamsOlderBlockerNoLock())
                        .providedGameAction(reverendAdamsAdvLookTopX()));

        add(cards, CardBuilder.create("201182")
                        .name("Reverend Blackwood (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf DOM THA")
                        .combatModifier(bloodSorceryStrikeDamageBonus(1)));

        add(cards, CardBuilder.create("201183")
                        .name("Reverend Djoser Jones (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser"));

        add(cards, CardBuilder.create("201184")
                        .name("Rex, The Necronomist (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro vic")
                        .costModifier(rexCombatSurcharge()));

        add(cards, CardBuilder.create("201770")
                        .name("Rexton \"Savage\" Abernathy (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .title(Title.ARCHBISHOP)
                        .city("Geneva")
                        .disciplines("cel DOM POT PRE")
                        .path("Power and the Inner Voice")
                        .actionModifier(cannotBeBlockedByAlliesOrCapacityAtMost(3))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "rextonUnblockableSmall", "Allies and vampires with capacity 3 or less cannot block Rexton")));

        add(cards, CardBuilder.create("201814")
                        .name("Rey, o Mentor (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Juiz de Fora")
                        .disciplines("CEL POT")
                        .strength(2));

        add(cards, CardBuilder.create("201185")
                        .name("Reza Fatir, The Dark Angel (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf pro CEL QUI")
                        .blackHand());

        add(cards, CardBuilder.create("201649")
                        .name("Richard de Worde (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha ANI OBF POT")
                        .trigger(CryptCardHelpers.recordBleedTargetPlayerTrigger(
                                "201649", "Richard de Worde", Attributes.RICHARD_BLEED_TARGET_PLAYER))
                        .providedGameAction(richardPostBleedDiscard()));

        add(cards, CardBuilder.create("201186")
                        .name("Richard Tauber, Ayelea's Puppet (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS")
                        .actionModifier(CryptCardHelpers.interceptVsClan(
                                -1, false, false, "Lasombra", "Tzimisce")));

        add(cards, CardBuilder.create("201187")
                        .name("Richter, The Templar of Du Mont (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for pre CEL POT")
                        .strength(2));

        add(cards, CardBuilder.create("201188")
                        .name("Ricki Van Demsi (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro"));

        add(cards, CardBuilder.create("201189")
                        .name("Rico Loco (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("FOR")
                        .blackHand()
                        .providedGameAction(ricoLocoMasterBombOrDamage())
                        .providedGameAction(ricoLocoUnlockDetonateBomb()));

        add(cards, CardBuilder.create("201190")
                        .name("Rigby, Crusade Vanguard (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot CEL PRE")
                        .trigger(rigbyFailedBlockTrigger())
                        .providedGameAction(rigbyChoosePredatorBishop()));

        add(cards, CardBuilder.create("201191")
                        .name("Righteous Endeavor (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI AUS THA VIC")
                        .actionModifier(interceptVsInfernal(1))
                        .attributeEffect(righteousEndeavorStrengthEffect()));

        add(cards, CardBuilder.create("201715")
                        .name("Rinaldo Albizzi (G6)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pre DOM OBL POT")
                        .intercept(1));

        add(cards, CardBuilder.create("201192")
                        .name("Robert Price (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pro"));

        add(cards, CardBuilder.create("201683")
                        .name("Roberto Rivamonte (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("ANI OBF PRE"));

        add(cards, CardBuilder.create("201193")
                        .name("Robin Withers (G4)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf pre"));

        add(cards, CardBuilder.create("201194")
                        .name("Rocia (G4)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf FOR POT VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .actionModifier(CryptCardHelpers.interceptVsClan(1, false, false, "Tremere", "Tremere antitribu"))
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("201194")));

        add(cards, CardBuilder.create("201195")
                        .name("Roderick Phillips March (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obt tha DOM MYT")
                        .actionModifier(roderickEquipStealthAura()));

        add(cards, CardBuilder.create("201196")
                        .name("Rodolfo (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pro AUS DEM OBF")
                        .bleed(2));

        add(cards, CardBuilder.create("201197")
                        .name("Rodrigo (G4)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pre qui CEL"));

        add(cards, CardBuilder.create("201732")
                        .name("Roger de Camden (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Edinburgh")
                        .disciplines("AUS FOR OBF OBL PRE")
                        .costModifier(rogerHecataOblivionDiscount())
                        .combatEffect(CombatEffectDefinition.builder("201732:maneuver_effect")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("201732:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .providedGameAction(rogerGrantManeuver()));

        add(cards, CardBuilder.create("201198")
                        .name("Roger Farnsworth (G3)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus OBF")
                        .blackHand());

        add(cards, CardBuilder.create("201199")
                        .name("Roland Bishop (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom obf"));

        add(cards, CardBuilder.create("201200")
                        .name("Roland Loussarian (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(3)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre"));

        add(cards, CardBuilder.create("201201")
                        .name("Roman Alexander (G1)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani for pro"));

        add(cards, CardBuilder.create("201202")
                        .name("Roreca Quaid (G1)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("tha"));

        add(cards, CardBuilder.create("201203")
                        .name("Rosa Hern\u00e1ndez (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ANI CEL FOR PRO")
                        .actionModifier(rosaEmployRetainerStealth()));

        add(cards, CardBuilder.create("201204")
                        .name("Rosa Mart\u00ednez (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("AUS CEL FOR PRE")
                        .bleed(2)
                        .trigger(rosaMartinezUnlockRegentBloodTrigger()));

        add(cards, CardBuilder.create("201567")
                        .name("Rosalina Cortez (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("THA"));

        add(cards, CardBuilder.create("201205")
                        .name("The Rose (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(5)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus PRE VIC"));
    }

    /**
     * Registers part 3 of CryptCardsR (17 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201650")
                        .name("Rose Abawi (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf pre")
                        .attributeEffect(roseMithrasBleedEffect()));

        add(cards, CardBuilder.create("201206")
                        .name("Rosemarie (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("mel FOR")
                        .costModifier(rosemarieNonFortitudeCombatSurcharge()));

        add(cards, CardBuilder.create("201651")
                        .name("Rowena (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot FOR PRO")
                        .combatEffect(rowenaCombatEffect()));

        add(cards, CardBuilder.create("201207")
                        .name("Roxanne, Rectrix of the 13th Floor (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot AUS DOM FOR OBF")
                        .gameAction(roxanneRush()));

        add(cards, CardBuilder.create("201684")
                        .name("Roy (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf")
                        .combatModifier(royStrengthVsTitled()));

        add(cards, CardBuilder.create("201208")
                        .name("Royce (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom")
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.BLEED, -1)));

        add(cards, CardBuilder.create("201209")
                        .name("Rudolfo Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("NEC"));

        add(cards, CardBuilder.create("201210")
                        .name("Rufina Soledad (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for"));

        add(cards, CardBuilder.create("201519")
                        .name("Rurik Rakoczy (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("aus ANI VIC")
                        .combatEffect(CryptCardHelpers.optionalPressEachCombat("201519"))
                        .attributeEffect(rurikLudmijlaBleedEffect()));

        add(cards, CardBuilder.create("201611")
                        .name("Ruslan Fedorenko (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(2)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("pro"));

        add(cards, CardBuilder.create("201211")
                        .name("Rusticus (G5)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for VIS")
                        .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                        .slave("Tremere"));

        add(cards, CardBuilder.create("201212")
                        .name("Ruth McGinley (G3)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("aus cel obf DEM")
                        .attributeEffect(Attributes.GUN_FIRST_STRIKE, 1));

        add(cards, CardBuilder.create("201213")
                        .name("Rutor (G5)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pro vic AUS DOM THA")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Tzimisce", -1, false)));

        add(cards, CardBuilder.create("201214")
                        .name("Ruxandra (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus OBF")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Ventrue", -1, false))
                        .providedGameAction(ruxandraMultiDiscard()));

        add(cards, CardBuilder.create("201568")
                        .name("Ryan (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201215")
                        .name("Ryder (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot FOR PRO")
                        .providedGameAction(ryderBeforeRangePeekHand())
                        .actionModifier(ryderInterceptDirected()));

        add(cards, CardBuilder.create("201216")
                        .name("Ryszard (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre pro CEL OBF")
                        .actionModifier(ryszardCannotBlockTitled()));
    }

private static final Set<String> MITHRAS_CARD_IDS = Set.of("201001", "201645");

/** Serialized CSV of card entity UUIDs discarded during controller's discard phase while {@code Rachel Brandywine} ({@code 201148}) is ready. */
    private static final String RACHEL_DISCARDED_CARDS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("rachelDiscardedCards");

private static final String REBEKAH_USED_REF = "usedRef:201170";

/** UUID attribute on {@code Reg Driscoll} ({@code 201173}) tracking just-equipped equipment movable to another minion. */
    public static final String REG_DRISCOLL_EQUIPPED_CARD = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("regDriscollEquippedCard");

    /** Card ID of {@code Eye of Hazimel} (excluded from Reg Driscoll per {@code [LSJ 20020211]}). */
    private static final String CARD_EYE_OF_HAZIMEL = "100678";

    /** Card ID of {@code Purchase Pact} checked by {@code Radu Bistri} ({@code 201150}). */
    private static final String CARD_PURCHASE_PACT = "101520";

    /** Card ID of {@code Bomb} checked by {@code Rico Loco} ({@code 201189}). */
    private static final String CARD_BOMB = "100233";

    /** Choice argument key for {@code Raphael Catarari} ({@code 201164}) blood adjustment. */
    public static final String RAPHAEL_CHOICE = "raphaelChoice";

    /** Choice argument key for {@code Rico Loco} ({@code 201189}) master-phase Bomb or damage option. */
    public static final String RICO_CHOICE = "ricoChoice";

    private static final List<String> NON_THA_DISCIPLINE_MARKERS = List.of(
            ":abo", ":ani", ":aus", ":cel", ":chi", ":dai", ":dem", ":dom", ":for", ":mel",
            ":myt", ":nec", ":obf", ":obl", ":obt", ":pot", ":pre", ":pro", ":qui", ":san",
            ":ser", ":spi", ":tem", ":thn", ":val", ":vic", ":vis");

private static CombatModifier bloodSorceryStrikeDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && isBloodSorceryStrike(game, combat, striker, strikeDef)
                        ? delta
                        : 0;
            }
        };
    }

private static ActionModifier cannotBeBlockedByAlliesOrCapacityAtMost(int maxCap) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (actor == null || !source.id().equals(actor.id())) {
                    return false;
                }
                return CardRequirements.isAlly().test(game, candidateBlocker)
                        || (CardRequirements.isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() <= maxCap);
            }
        };
    }

private static List<UUID> findOtherControlledReadyMinions(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> findOtherControlledReadyEquipmentRecipients(Game game, View actor) {
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .filter(v -> !Boolean.parseBoolean(v.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS)))
                .filter(v -> !Boolean.parseBoolean(v.get(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT)))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOtherReadyControlledGangrel(Game game, View ramona) {
        UUID ctrlId = ramona.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(ramona.id()))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Gangrel").test(game, v))
                .map(View::id)
                .toList();
    }

private static ActionModifier interceptVsInfernal(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isInfernal().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

private static boolean isBloodSorceryStrike(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        Card src = null;
        String chosenDefId = strikeDef != null ? strikeDef.id() : null;
        if (combat != null) {
            DeclaredStrike declared = combat.declaredStrike(striker.id()).orElse(null);
            if (declared != null) {
                src = declared.optionalSourceCardId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .flatMap(View::optionalCard)
                        .orElse(null);
                if (chosenDefId == null) {
                    chosenDefId = declared.optionalStrikeDefinitionId().orElse(null);
                }
            }
        }
        if (src == null && chosenDefId != null) {
            int colon = chosenDefId.indexOf(':');
            if (colon > 0) {
                src = CryptCardHelpers.safeCardById(game, chosenDefId.substring(0, colon));
            }
        }
        if (src == null || src.get(Disciplines.BLOOD_SORCERY) == null
                || src.get(Disciplines.BLOOD_SORCERY).isBlank()) {
            return false;
        }
        if (chosenDefId != null) {
            String lower = chosenDefId.toLowerCase();
            for (String other : NON_THA_DISCIPLINE_MARKERS) {
                if (lower.contains(other) && !lower.contains(":tha")) {
                    return false;
                }
            }
        }
        return true;
    }

private static TriggerDefinitionBuilder rachelDiscardPhaseTrackTrigger() {
        return TriggerDefinitionBuilder.create("201148:track_discard_phase_cards")
                .name("Rachel Brandywine: Track Cards Discarded During Discard Phase")
                .onCardDiscarded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(rachel -> {
                            UUID discardedId = context.subjectId();
                            UUID playerId = context.actingPlayerId().orElse(null);
                            if (discardedId == null || playerId == null
                                    || game.view().phase() != Phase.DISCARD
                                    || !playerId.equals(rachel.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || !playerId.equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                                return;
                            }
                            CryptCardHelpers.appendCardId(
                                    rachel, RACHEL_DISCARDED_CARDS, discardedId);
                        }));
    }

/**
     * Builds the discard-phase library-return ability of {@code Rachel Brandywine} ({@code 201148}):
     * if Rachel is ready at the end of controller's discard phase ({@code [RTR 20030519]}), place
     * cards discarded during that discard phase back into controller's library and shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rachelShuffleDiscarded() {
        String actionId = "201148:shuffle_discarded";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Rachel Brandywine: Shuffle Cards Discarded This Discard Phase into Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.DISCARD
                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    // [RTR 20030519]: Occurs at the end of discard phase after discards/redraws finish.
                    boolean redrawsComplete = ctrl.library().isEmpty() || ctrl.hand().size() >= ctrl.handSize();
                    return redrawsComplete
                            && !CryptCardHelpers.findRecoverableCardsInAshHeap(game, provider, RACHEL_DISCARDED_CARDS)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(rachel -> {
                    if (rachel.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || rachel.isAnyContested()
                            || rachel.isUsedThisTurn(actionId)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(rachel.controllerId());
                    if (ctrl == null) {
                        return;
                    }
                    List<UUID> toReturn = CryptCardHelpers.findRecoverableCardsInAshHeap(game, rachel, RACHEL_DISCARDED_CARDS);
                    int nextIdx = ctrl.library().size();
                    for (UUID id : toReturn) {
                        View card = game.getView(id);
                        card.set(Attributes.INDEX, nextIdx++);
                        card.moveTo(Region.LIBRARY);
                    }
                    rachel.set(RACHEL_DISCARDED_CARDS, (String) null);
                    rachel.markUsedThisTurn(actionId);
                    ctrl.set(Attributes.DISCARD_ACTIONS, 0);
                    ctrl.reconcile();
                    if (!toReturn.isEmpty()) {
                        ctrl.shuffle(ctrl.library());
                        ctrl.reconcile();
                    }
                }));
    }

/**
     * Builds the directed bleed-predator action of {@code Rafaele Giovanni} ({@code 201152}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rafaeleBleedPredator() {
        return GameActionDefinitionBuilder.create("201152:bleed_predator")
                .name("Rafaele Giovanni: Bleed Your Predator (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .bleed(0)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(r -> {
                                    PlayerView ctrl = av.game().view().player(r.controllerId());
                                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                                    return (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id()))
                                            ? List.of(pred.id())
                                            : List.<UUID>of();
                                })
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        inWindow(GameWindow.MINION_PHASE_ACTION),
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (subject == null || subject.isAnyContested()
                                    || subject.isUsedThisTurn("bleed_action")
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id());
                        }));
    }

private static CombatModifier ragnarStrengthVsAllyOrYounger() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                boolean oppAlly = CardRequirements.isAlly().test(game, opponent);
                boolean oppYounger = CardRequirements.isVampire().test(game, opponent)
                        && opponent.integerValue(Attributes.CAPACITY, 0).value()
                                < minion.integerValue(Attributes.CAPACITY, 0).value();
                return oppAlly || oppYounger ? 1 : 0;
            }
        };
    }

    private static CostModifier ragnarProteanDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.payingMinion() == null || ctx.card() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.actionType() == GameActionType.USE
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())
                        || ctx.card().get(Disciplines.PROTEAN) == null) {
                    return CostDelta.ZERO;
                }
                return CostDelta.blood(-1);
            }
        };
    }

    private static GameActionDefinitionBuilder ramonaUnlockMoveBlood() {
        String actionId = "201158:move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona: Move 1 Blood from a Controlled Ready Gangrel")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && isReady().test(game, provider)
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject instanceof PlayerView player
                        && provider.controllerId().equals(player.id())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && player.id().equals(game.view().activePlayerId())
                        && !provider.isUsedThisTurn(actionId)
                        && findOtherReadyControlledGangrelWithBlood(game, provider).stream().findAny().isPresent())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(p -> findOtherReadyControlledGangrelWithBlood(av.game(), p))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, actionView) -> actionView.provider().ifPresent(ramona -> {
                    if (ramona.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || ramona.isAnyContested()
                            || ramona.isUsedThisTurn(actionId)) {
                        return;
                    }
                    UUID donorId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (donorId == null || !game.hasView(donorId)) {
                        return;
                    }
                    View donor = game.getView(donorId);
                    if (donor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || donor.isAnyContested()
                            || donor.id().equals(ramona.id())
                            || !ramona.controllerId().equals(donor.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !isVampire().test(game, donor)
                            || !hasClan("Gangrel").test(game, donor)
                            || donor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(donor, 1);
                    StandardGameActions.gainBloodCapped(ramona, 1);
                    ramona.markUsedThisTurn(actionId);
                }));
    }

    private static List<UUID> findOtherReadyControlledGangrelWithBlood(Game game, View ramona) {
        return findOtherReadyControlledGangrel(game, ramona).stream()
                .filter(id -> game.getView(id).optionalInteger(Attributes.BLOOD, 0) >= 1)
                .toList();
    }

/**
     * Builds the {@code [MERGED]} master-phase ability of {@code Ramona (ADV)} ({@code 201159}):
     * move 1 blood from Ramona to controller's pool during controller's master phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ramonaAdvMergedMasterBloodToPool() {
        String actionId = "201159:merged_master_blood_to_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV) [MERGED]: Move 1 Blood to Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> {
                    if (ramona.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || ramona.isAnyContested()
                            || !ramona.optionalBoolean(Attributes.MERGED, false)
                            || ramona.isUsedThisTurn(actionId)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(ramona.controllerId());
                    if (ctrl != null && ramona.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(ramona, 1);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        ramona.markUsedThisTurn(actionId);
                    }
                }));
    }

/**
     * Builds the unlock-phase ability of {@code Ramona (ADV)} ({@code 201159}): move 1 blood from
     * Ramona to any ready Gangrel controlled by her controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ramonaAdvUnlockMoveBlood() {
        String actionId = "201159:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ramona (ADV): Move 1 Blood to a Ready Controlled Gangrel")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(r -> findOtherReadyControlledGangrel(av.game(), r))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && isActivePlayer().test(game, subject)
                        && !findOtherReadyControlledGangrel(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ramona -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (ramona.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || ramona.isAnyContested()
                                    || ramona.isUsedThisTurn(actionId)
                                    || ramona.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()
                                    || !ramona.controllerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                    || !isVampire().test(game, target)
                                    || !hasClan("Gangrel").test(game, target)) {
                                return;
                            }
                            StandardGameActions.payBlood(ramona, 1);
                            StandardGameActions.gainBloodCapped(target, 1);
                            ramona.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the {@code +1 strength} vs Sabbat vampire effect of {@code Rathmere}
     * ({@code 201168}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect rathmereStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Rathmere (vs Sabbat vampire)",
                (game, opp) -> isVampire().test(game, opp) && hasSect(Sect.SABBAT).test(game, opp));
    }

/**
     * Builds the polling-step Auspex-discard vote ability of {@code Rebekah} ({@code 201170}):
     * once per non-auto-passing referendum (even while locked per {@code [ANK 20220705]}), discard
     * a card requiring Auspex {@code [aus]} (with immediate replacement draw) to get {@code +2}
     * votes.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder rebekahPollingDiscardAusForVotes() {
        return GameActionDefinitionBuilder.create("201170:polling_aus_votes")
                .name("Rebekah: Discard [aus] Card for +2 Votes (Once Per Referendum)")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(r -> CryptCardHelpers.findHandCardsWithDiscipline(av.game(), r.controllerId(), Disciplines.AUSPEX))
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
                            && !ref.id().toString().equals(provider.optionalString(REBEKAH_USED_REF).orElse(null))
                            && !CryptCardHelpers.findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.AUSPEX)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(rebekah -> {
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    if (ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || ref.id().toString().equals(rebekah.optionalString(REBEKAH_USED_REF).orElse(null))) {
                        return;
                    }
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    CardView card = game.getView(cardId, CardView.class);
                    PlayerView ctrl = game.view().player(rebekah.controllerId());
                    if (ctrl == null
                            || card.region() != Region.HAND
                            || !ctrl.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))
                            || card.optionalCard().map(c -> c.get(Disciplines.AUSPEX)).orElse(null) == null) {
                        return;
                    }
                    StandardGameActions.discardCardFromHandWithoutDraw(game, ctrl.id(), card.id());
                    ctrl.enqueueDrawContext(DrawContext.discardReplacement(
                            card.id(), card.optionalString(Attributes.CARD_ID).orElse(null)));
                    GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    rebekah.set(REBEKAH_USED_REF, ref.id().toString());
                    ref.addMinionBonusVotes(rebekah.id(), 2);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder regDriscollEquipMoveTrigger() {
        return TriggerDefinitionBuilder.create("201173:record_equipped_card")
                .name("Reg Driscoll: Record Newly Equipped Card for Optional Move")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(reg -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (!CryptCardHelpers.isSuccessful(context) || action == null
                                    || !reg.id().equals(action.actingMinionId())) {
                                return;
                            }
                            View srcView = action.sourceCard().orElse(null);
                            Card srcCard = srcView != null ? srcView.optionalCard().orElse(null) : null;
                            // [LSJ 20020211] [LSJ 20060221]: Exclude Eye of Hazimel & location-equipment (e.g. Palatial Estate).
                            if (srcView != null && srcCard != null
                                    && "Equipment".equalsIgnoreCase(srcCard.get(Card.TYPE))
                                    && !CARD_EYE_OF_HAZIMEL.equals(srcCard.id())
                                    && !srcCard.isLocation()
                                    && srcView.isInPlay()
                                    && reg.id().equals(srcView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                reg.set(REG_DRISCOLL_EQUIPPED_CARD, srcView.id());
                            }
                        }));
    }

/**
     * Builds the post-equip transfer ability of {@code Reg Driscoll} ({@code 201173}): after Reg
     * performs a successful equip action, move the equipment to any ready minion you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder regDriscollMoveEquipment() {
        return GameActionDefinitionBuilder.create("201173:move_equipment")
                .name("Reg Driscoll: Move Equipped Equipment to Another Ready Minion")
                .use()
                .postActionUse()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(reg -> findOtherControlledReadyEquipmentRecipients(av.game(), reg))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalId(REG_DRISCOLL_EQUIPPED_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(eq -> eq.isInPlay()
                                        && provider.id().equals(eq.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                .isPresent()
                        && !findOtherControlledReadyEquipmentRecipients(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(reg -> {
                    UUID eqId = reg.optionalId(REG_DRISCOLL_EQUIPPED_CARD).orElse(null);
                    UUID destId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (eqId == null || destId == null || !game.hasView(eqId) || !game.hasView(destId)) {
                        return;
                    }
                    View eq = game.getView(eqId);
                    View dest = game.getView(destId);
                    if (!eq.isInPlay()
                            || !reg.id().equals(eq.optionalId(Attributes.ATTACHED_TO).orElse(null))
                            || !findOtherControlledReadyEquipmentRecipients(game, reg).contains(destId)) {
                        return;
                    }
                    reg.detachView(eq);
                    dest.attachView(eq);
                    reg.set(REG_DRISCOLL_EQUIPPED_CARD, (UUID) null);
                    game.reconcile();
                }));
    }

/**
     * Cost modifier for {@code Regina Giovanni, The Right Hand of Augustus} ({@code 201175}):
     * allies and retainers cost Regina 1 fewer blood or pool.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier reginaGiovanniAllyRetainerDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !source.id().equals(ctx.payingMinion().id())) {
                    return CostDelta.ZERO;
                }
                String type = ctx.card().get(Card.TYPE);
                if (!"Ally".equalsIgnoreCase(type) && !"Retainer".equalsIgnoreCase(type)) {
                    return CostDelta.ZERO;
                }
                return CryptCardHelpers.minusOneBloodOrPool(ctx);
            }
        };
    }

/**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Regina Blake} ({@code 201648}):
     * while Regina is in play (including torpor per {@code [LSJ 20011022]}) and uncontested with at
     * least 1 blood, controller may use 1 of Regina's blood toward the blood or pool cost of any
     * location card (including equipment-locations like {@code Palatial Estate} per {@code [LSJ 20080107]}).
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource reginaAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return canReginaContribute(context) ? 1 : 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return canReginaContribute(context) ? 1 : 0;
            }

            private boolean canReginaContribute(CostModifier.CostContext context) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || context.card() == null || !context.card().isLocation()) {
                    return false;
                }
                UUID payerId = context.payingPlayer().id();
                return context.game().views().anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(context.game(), v)
                        && payerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "201648".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1);
            }
        };
    }

/**
     * Builds the {@code PAY_COST} location blood-payment ability of {@code Regina Blake}
     * ({@code 201648}): pay 1 of Regina's blood (even in torpor) toward the blood or pool cost of
     * a location card currently being paid for.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder reginaPayForLocation() {
        return GameActionDefinitionBuilder.create("201648:pay_location_blood")
                .name("Regina Blake: Use 1 Blood Toward Location Card Cost")
                .use()
                .usableInPayCost()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> !pay.id().toString().equals(
                                    provider.optionalString(Attributes.REGINA_PAY_COST_ID).orElse(null)))
                            .filter(pay -> subject.id().equals(
                                    pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                            .filter(pay -> pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0
                                    || pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard)
                            .filter(Card::isLocation)
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(regina -> CardCostCalculator
                        .findActivePayCostView(game)
                        .ifPresent(pay -> {
                            if (regina.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || pay.id().toString().equals(
                                            regina.optionalString(Attributes.REGINA_PAY_COST_ID).orElse(null))) {
                                return;
                            }
                            int remPool = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                            int remBlood = pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
                            if (remPool > 0) {
                                StandardGameActions.payBlood(regina, 1);
                                regina.set(Attributes.REGINA_PAY_COST_ID, pay.id().toString());
                                CardCostCalculator.reduceRemainingCost(game, 0, 1);
                            } else if (remBlood > 0) {
                                StandardGameActions.payBlood(regina, 1);
                                regina.set(Attributes.REGINA_PAY_COST_ID, pay.id().toString());
                                CardCostCalculator.reduceRemainingCost(game, 1, 0);
                            }
                        })));
    }

/**
     * Cost modifier for {@code Rex, The Necronomist} ({@code 201184}): combat cards cost Rex
     * {@code +1} blood (including combo cards when played as Combat per {@code [PIB 20150924-2]}).
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier rexCombatSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !source.id().equals(ctx.payingMinion().id())
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                boolean isCombatPlay = ctx.actionType() == GameActionType.COMBAT
                        || (ctx.actionType() == null && "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
                return isCombatPlay ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

/**
     * Builds the post-bleed hand-peek and optional discard ability of {@code Richard de Worde}
     * ({@code 201649}): after Richard successfully bleeds, look at target Methuselah's hand, then
     * optionally burn 1 blood to discard 1 card from it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder richardPostBleedDiscard() {
        return GameActionDefinitionBuilder.create("201649:discard_hand_card")
                .name("Richard de Worde: Look at Target's Hand & Optionally Burn 1 Blood to Discard 1 Card")
                .use()
                .postActionUse()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .filter(r -> r.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .flatMap(r -> r.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER))
                                .map(pid -> av.game().view().player(pid))
                                .filter(p -> p != null && !p.isOusted())
                                .map(p -> p.hand().stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && provider.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER)
                                .map(game.view()::player)
                                .filter(p -> p != null && !p.isOusted())
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(richard -> {
                    UUID targetPid = richard.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).orElse(null);
                    richard.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (UUID) null);
                    if (targetPid == null) {
                        return;
                    }
                    PlayerView targetPlayer = game.view().player(targetPid);
                    if (targetPlayer == null || targetPlayer.isOusted()) {
                        return;
                    }
                    List<CardView> targetHand = targetPlayer.hand();
                    targetHand.forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, richard.controllerId()));
                    if (!targetHand.isEmpty()) {
                        game.view().set(Attributes.LAST_REVEALED_CARD, targetHand.getFirst().id());
                    }
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .filter(card -> card.region() == Region.HAND
                                    && targetPid.equals(card.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .ifPresent(card -> {
                                if (richard.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                    return;
                                }
                                StandardGameActions.payBlood(richard, 1);
                                targetPlayer.discardCard(card);
                            });
                }));
    }

    private static List<UUID> findPredatorEligibleBishops(Game game, View rigby) {
        PlayerView rigbyCtrl = rigby.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .orElse(null);
        PlayerView pred = rigbyCtrl != null ? rigbyCtrl.predator() : null;
        if (pred == null || pred.isOusted() || pred.id().equals(rigbyCtrl.id())) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> pred.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasTitle(Title.BISHOP).test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) < v.integerValue(Attributes.CAPACITY, 0).value())
                .map(View::id)
                .toList();
    }

private static TriggerDefinitionBuilder rigbyFailedBlockTrigger() {
        return TriggerDefinitionBuilder.create("201190:failed_block_sabbat_blood")
                .name("Rigby: Move 1 Blood to Predator's Bishop on Failed Block vs Sabbat")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(rigby -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            if (action == null || context.blockerId().filter(rigby.id()::equals).isEmpty()) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor == null || actor.isAnyContested()
                                    || rigby.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !CardRequirements.isVampire().test(game, actor)
                                    || !CardRequirements.hasSect(Sect.SABBAT).test(game, actor)) {
                                return;
                            }
                            List<UUID> bishops = findPredatorEligibleBishops(game, rigby);
                            if (bishops.size() == 1) {
                                View bishop = game.getView(bishops.getFirst());
                                StandardGameActions.payBlood(rigby, 1);
                                StandardGameActions.gainBloodCapped(bishop, 1);
                            } else if (bishops.size() > 1) {
                                rigby.set(Attributes.RIGBY_PENDING_BLOOD, true);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder rigbyChoosePredatorBishop() {
        return GameActionDefinitionBuilder.create("201190:choose_predator_bishop")
                .name("Rigby: Choose Predator's Ready Bishop to Receive 1 Blood")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(r -> findPredatorEligibleBishops(av.game(), r))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.RIGBY_PENDING_BLOOD, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && !findPredatorEligibleBishops(game, provider).isEmpty())
                .mandatory(true)
                .evaluate((game, av) -> av.provider().ifPresent(rigby -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(bishop -> {
                            rigby.set(Attributes.RIGBY_PENDING_BLOOD, (String) null);
                            if (rigby.optionalInteger(Attributes.BLOOD, 0) >= 1
                                    && findPredatorEligibleBishops(game, rigby).contains(bishop.id())) {
                                StandardGameActions.payBlood(rigby, 1);
                                StandardGameActions.gainBloodCapped(bishop, 1);
                            }
                        })));
    }

/**
     * Builds the {@code +1 strength} vs infernal minion effect of {@code Righteous Endeavor}
     * ({@code 201191}).
     *
     * @return dynamic strength {@link AttributeEffect}
     */
    private static AttributeEffect righteousEndeavorStrengthEffect() {
        return CryptCardHelpers.conditionalCombatStrengthBonus(
                "+1 strength from Righteous Endeavor (vs infernal minion)",
                (game, opp) -> isInfernal().test(game, opp));
    }

/**
     * Builds the Mithras bleed bonus of {@code Rose Abawi} ({@code 201650}): +1 bleed while
     * controller controls Mithras ({@code 201001} or {@code 201645}).
     *
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect roseMithrasBleedEffect() {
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
                if (host == null || host.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return value;
                }
                UUID ctrlId = host.controllerId();
                boolean controlsMithras = host.game().views().anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && MITHRAS_CARD_IDS.contains(v.optionalString(Attributes.CARD_ID).orElse("")));
                if (!controlsMithras) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 bleed while controlling Mithras (Rose Abawi)");
            }
        };
    }

/**
     * Builds the innate combat effects of {@code Rowena} ({@code 201651}): prevent 1
     * non-aggravated damage each round, plus strike: combat ends against a werewolf.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder rowenaCombatEffect() {
        return CombatEffectDefinition.builder("201651:combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder("201651:prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .strikeDefinition(StrikeDefinition.builder("201651:werewolf_sce", StrikeKind.COMBAT_ENDS)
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
                    boolean matchesRowenaSce = Objects.equals(effect.id(), candidate.sourceCardId())
                            || "201651:combat".equals(candidate.strikeDefinitionId())
                            || "201651:werewolf_sce".equals(candidate.strikeDefinitionId());
                    if (!matchesRowenaSce) {
                        return Optional.empty();
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId == null || !game.hasView(oppId)
                            || !CryptCardHelpers.isWerewolf(game.getView(oppId))) {
                        return Optional.of("Rowena can only strike: combat ends against a werewolf");
                    }
                    return Optional.empty();
                });
    }

/**
     * Builds the enter-combat action of {@code Roxanne, Rectrix of the 13th Floor} ({@code 201207}):
     * +1 stealth Ⓓ enter combat with a vampire of capacity below 4 controlled by predator or prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder roxanneRush() {
        return CryptCardHelpers.enterCombatAction(
                "201207", "Roxanne: Enter Combat with Young Vampire (+1 Stealth)", 1, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value() < 4
                        && CryptCardHelpers.isControlledByPredatorOrPrey(actor, cand));
    }

private static CombatModifier royStrengthVsTitled() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!source.id().equals(minion.id()) || opponent == null) {
                    return 0;
                }
                return CardRequirements.isVampire().test(game, opponent)
                        && CardRequirements.isTitled().test(game, opponent)
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the conditional {@code +1 bleed} {@link AttributeEffect} of {@code Rurik Rakoczy}
     * ({@code 201519}): while {@code Ludmijla Rakoczy} ({@code 200879}) is ready, Rurik gets
     * +1 bleed.
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    private static AttributeEffect rurikLudmijlaBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isAnyContested() || host.game() == null
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return current;
                }
                boolean ludmijlaReady = host.game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && "200879".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                if (!ludmijlaReady) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "+1 bleed from Rurik Rakoczy (Ludmijla ready)");
            }
        };
    }

/**
     * Builds the discard-phase multi-discard ability of {@code Ruxandra} ({@code 201214}): spend
     * 1 discard phase action and lock Ruxandra (even in torpor) to discard any number of cards at
     * once ({@code [LSJ 19981005]}, {@code [ANK 20230404]}) and replace them.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ruxandraMultiDiscard() {
        String actionId = "201214:multi_discard";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ruxandra: Lock and Spend Discard Action to Discard Any Number of Cards")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(1, 99)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.DISCARD).test(game, subject)
                            || game.view().currentWindow() != GameWindow.DISCARD_PHASE
                            || game.view().currentGameAction().isPresent()
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1 && !ctrl.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ruxandra -> {
                    if (!ruxandra.isInPlay()
                            || ruxandra.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, ruxandra)
                            || ruxandra.optionalBoolean(Attributes.LOCKED, false)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(ruxandra.controllerId());
                    int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                    if (remaining < 1) {
                        return;
                    }
                    List<UUID> chosenIds = CryptCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    List<CardView> toDiscard = new ArrayList<>();
                    for (UUID cid : chosenIds) {
                        if (game.hasView(cid)) {
                            CardView card = game.getView(cid, CardView.class);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && ctrl.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                toDiscard.add(card);
                            }
                        }
                    }
                    if (!toDiscard.isEmpty()) {
                        ruxandra.set(Attributes.LOCKED, true);
                        ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                        for (CardView card : toDiscard) {
                            String cardDefId = card.optionalString(Attributes.CARD_ID).orElse(null);
                            ctrl.discardCard(card);
                            ctrl.enqueueDrawContext(DrawContext.discardReplacement(card.id(), cardDefId));
                            game.view().fireTriggersNow(TriggerContext.cardDiscarded(card.id(), ctrl.id()));
                        }
                        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    }
                }));
    }

/**
     * Builds a reusable conditional combat strength bonus against opposing vampires of a given
     * clan (used by {@code Rake} {@code 201155} for +1 strength vs Ventrue).
     *
     * @param targetClan opposing vampire clan name (e.g. {@code "Ventrue"})
     * @param bonus      strength delta
     * @param desc       human-readable modifier label
     * @return configured {@link AttributeEffect}
     */
    private static AttributeEffect strengthBonusVsClan(String targetClan, int bonus, String desc) {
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
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return value;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return value;
                }
                View opp = host.game().getView(oppId);
                if (!isVampire().test(host.game(), opp) || !hasClan(targetClan).test(host.game(), opp)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + bonus), desc);
            }
        };
    }

    private static CostModifier rogerHecataOblivionDiscount() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.payingMinion() == null || ctx.card() == null
                        || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !source.id().equals(ctx.payingMinion().id())
                        || ctx.actionType() == GameActionType.USE
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                boolean matches = CardRequirements.clansMatch("Hecata", ctx.card().get(Card.CLAN))
                        || ctx.card().get(Disciplines.OBLIVION) != null;
                return matches ? CostDelta.blood(-1) : CostDelta.ZERO;
            }
        };
    }

    private static GameActionDefinitionBuilder rogerGrantManeuver() {
        String actionId = "201732:grant_maneuver";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Roger de Camden: Discard [obl] for 1 Maneuver")
                .use()
                .allowOutOfTurn()
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || (combat.step() != CombatStep.BEFORE_RANGE && combat.step() != CombatStep.DETERMINE_RANGE)
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    boolean controlsCombatant = subject.id().equals(combat.actingMinion().controllerId())
                            || subject.id().equals(combat.defendingMinion().controllerId());
                    return controlsCombatant && hasMatchingHandCard(game, subject.id(),
                            card -> card.get(Disciplines.OBLIVION) != null);
                })
                .argument(matchingHandCardArgument(card -> card.get(Disciplines.OBLIVION) != null))
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (provider == null || playerId == null || combat == null
                            || provider.isUsedThisTurn(actionId)) {
                        return;
                    }
                    PlayerView player = game.view().player(playerId);
                    UUID cardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (player == null || cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    CardView card = game.getView(cardId, CardView.class);
                    if (card.region() != Region.HAND
                            || !playerId.equals(card.optionalId(Attributes.CONTROLLER).orElse(null))
                            || card.optionalCard().map(c -> c.get(Disciplines.OBLIVION)).orElse(null) == null) {
                        return;
                    }
                    StandardGameActions.discardCardFromHandWithoutDraw(game, playerId, card.id());
                    player.enqueueDrawContext(DrawContext.discardReplacement(
                            card.id(), card.optionalString(Attributes.CARD_ID).orElse(null)));
                    GameEventHandler.enqueueDrawToHandSize(game, playerId);
                    provider.markUsedThisTurn(actionId);
                    View combatant = playerId.equals(combat.actingMinion().controllerId())
                            ? combat.actingMinion()
                            : combat.defendingMinion();
                    CombatEffectView.builder(game)
                            .combatId(combat.id())
                            .definitionId("201732:maneuver_effect")
                            .duration(CombatEffectDuration.ROUND)
                            .usesRemaining(1)
                            .index(combat.nextEffectSequence())
                            .subjectId(combatant.id())
                            .sourceCardId(provider.id())
                            .cardId("201732")
                            .build();
                    combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                    combat.reconcile();
                    game.reconcile();
                });
    }

    // =========================================================================
    // Shard 16 Newly Implemented STUB Abilities (17 cards + Redbone McCray)
    // =========================================================================

    private static CombatEffectDefinition.Builder rabbatTorporOrBurnStrike() {
        return CombatEffectDefinition.builder("201147:strike_effect")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(StrikeDefinition.builder("201147:torpor_or_burn", StrikeKind.SPECIAL)
                        .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (!opp.isInPlay()) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, opp)) {
                                // [LSJ 20090622-2]: Sending a vampire to torpor as a strike marks it wounded.
                                opp.set(Attributes.LOCKED, true);
                                opp.moveTo(Region.TORPOR);
                            } else if (CardRequirements.isAlly().test(game, opp)) {
                                opp.burn(Region.ASH_HEAP);
                            }
                        })
                        .build());
    }

    private static TriggerDefinitionBuilder rabbatHuntPoolTrigger() {
        return TriggerDefinitionBuilder.create("201147:hunt_pool_arm")
                .name("Rabbat: Arm Optional Hunt Blood-to-Pool Transfer")
                .onHuntResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(rabbat -> {
                            if (rabbat.id().equals(context.subjectId())) {
                                rabbat.set(Attributes.RABBAT_HUNT_POOL_READY, true);
                                rabbat.set("rabbatLastHuntBlood", context.huntBloodGained());
                            }
                        }));
    }

    private static GameActionDefinitionBuilder rabbatHuntPoolTransfer() {
        return GameActionDefinitionBuilder.create("201147:hunt_blood_to_pool")
                .name("Rabbat: Put 1 Hunt Blood on Your Pool Instead")
                .use()
                .postActionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && provider.optionalBoolean(Attributes.RABBAT_HUNT_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(rabbat -> {
                    if (!rabbat.optionalBoolean(Attributes.RABBAT_HUNT_POOL_READY, false)) {
                        return;
                    }
                    int gained = rabbat.optionalInteger("rabbatLastHuntBlood", 0);
                    rabbat.set(Attributes.RABBAT_HUNT_POOL_READY, (String) null);
                    rabbat.set("rabbatLastHuntBlood", (String) null);
                    PlayerView ctrl = game.view().player(rabbat.controllerId());
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    // [LSJ 20050331]: If Rabbat gained blood, redirect 1 of it to pool; even if at
                    // full capacity (0 net blood room), she still puts 1 blood on controller's pool.
                    if (gained > 0 && rabbat.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(rabbat, 1);
                    }
                    ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                }));
    }

    private static ActionModifier rabbatRestrictions() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) && action.isDirected()
                        ? Optional.of("Rabbat cannot take directed actions")
                        : Optional.empty();
            }

            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (!source.id().equals(candidateBlocker.id())) {
                    return false;
                }
                if (action == null || !action.isDirected()) {
                    return true;
                }
                if (action.targetMinionId().filter(source.id()::equals).isPresent()) {
                    return false;
                }
                boolean targetsAttachedCard = action.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .flatMap(v -> v.optionalId(Attributes.ATTACHED_TO))
                        .filter(source.id()::equals)
                        .isPresent();
                return !targetsAttachedCard;
            }
        };
    }

    private static GameActionDefinitionBuilder raduBistriPurchasePactBlood() {
        String actionId = "201150:purchase_pact_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Radu Bistri: Gain 1 Blood While Purchase Pact Is in Play")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().activePlayerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentWindow() != GameWindow.PAY_COST
                        && game.view().currentGameAction().isEmpty()
                        && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && CARD_PURCHASE_PACT.equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                .evaluate((game, av) -> av.provider().ifPresent(radu -> {
                    if (radu.isUsedThisTurn(actionId)) {
                        return;
                    }
                    StandardGameActions.gainBloodCapped(radu, 1);
                    radu.markUsedThisTurn(actionId);
                }));
    }

    private static ActionModifier rainStealthVsUntitledMethuselah() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action == null || !action.isDirected()) {
                    return 0;
                }
                UUID targetPid = CryptCardHelpers.resolveDirectedTargetPlayer(action);
                if (targetPid == null) {
                    return 0;
                }
                boolean controlsReadyTitled = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v));
                return controlsReadyTitled ? 0 : 1;
            }
        };
    }

    private static Optional<DamagePacket> findRandallPreventablePacket(CombatView combat, View randall) {
        if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
            return Optional.empty();
        }
        return combat.pendingDamagePackets().stream()
                // [LSJ 20040812-2] [PIB 20130327]: Strictly non-aggravated damage only.
                .filter(p -> p.damageType() == DamageType.NORMAL)
                .filter(p -> p.remaining() > 0 && !p.unpreventable())
                .filter(p -> !randall.id().equals(p.targetMinionId()))
                .findFirst();
    }

    private static GameActionDefinitionBuilder randallPreventOtherDamage() {
        String actionId = "201160:prevent_other_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Randall: Burn 1 Blood to Prevent 1 Non-Aggravated Damage on Another Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MINION
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return findRandallPreventablePacket(combat, provider).isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(randall -> {
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || randall.optionalInteger(Attributes.BLOOD, 0) < 1
                            || randall.isUsedThisTurn(actionId)) {
                        return;
                    }
                    findRandallPreventablePacket(combat, randall).ifPresent(pkt -> {
                        StandardGameActions.payBlood(randall, 1);
                        randall.markUsedThisTurn(actionId);
                        combat.applyExternalPrevention(pkt.packetId(), 1);
                    });
                }));
    }

    private static CombatModifier ransamStrengthVsTremere() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return source.id().equals(minion.id())
                        && opponent != null
                        && CardRequirements.isVampire().test(game, opponent)
                        && hasClan("Tremere").test(game, opponent)
                        ? 1
                        : 0;
            }
        };
    }

    private static AttributeEffect raphaelOddBloodNoUnlock() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.DOES_NOT_UNLOCK;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return value;
                }
                // [LSJ 20060911]: Does not unlock as normal if blood is odd at start of unlock phase.
                if (host.optionalInteger(Attributes.BLOOD, 0) % 2 == 1) {
                    return value.alter("1", "Odd blood prevents normal unlock (Raphael Catarari)");
                }
                return value;
            }
        };
    }

    private static GameActionDefinitionBuilder raphaelMasterPhaseBloodAdjust() {
        return GameActionDefinitionBuilder.create("201164:master_blood_adjust")
                .name("Raphael Catarari: Spend Master Action to Move 1 Blood from Pool or Burn 1 Blood")
                .use()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(RAPHAEL_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Move 1 blood from pool to Raphael or burn 1 blood from Raphael")
                        .options(av -> {
                            View raphael = av.provider().orElse(null);
                            PlayerView ctrl = raphael != null ? av.game().view().player(raphael.controllerId()) : null;
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            if (ctrl != null && ctrl.pool() >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem("add", "Move 1 blood from pool to Raphael"));
                            }
                            if (raphael != null && raphael.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem("burn", "Burn 1 blood from Raphael"));
                            }
                            return opts;
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().activePlayerId())
                            || game.view().phase() != Phase.MASTER
                            || game.view().currentWindow() != GameWindow.MASTER_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null
                            && ctrl.masterActions() >= 1
                            && (ctrl.pool() >= 1 || provider.optionalInteger(Attributes.BLOOD, 0) >= 1);
                })
                .evaluate((game, av) -> av.provider().ifPresent(raphael -> {
                    PlayerView ctrl = game.view().player(raphael.controllerId());
                    if (ctrl == null || ctrl.masterActions() < 1) {
                        return;
                    }
                    String choice = av.optionalString(RAPHAEL_CHOICE).orElse("");
                    if ("add".equals(choice) && ctrl.pool() >= 1) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                        StandardGameActions.payPool(game, ctrl, 1);
                        StandardGameActions.gainBloodCapped(raphael, 1);
                    } else if ("burn".equals(choice) && raphael.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                        StandardGameActions.payBlood(raphael, 1);
                    }
                }));
    }

    private static GameActionDefinitionBuilder redboneEnterCombat() {
        return CryptCardHelpers.enterCombatAction(
                "201172", "Redbone McCray: Enter Combat with Younger Camarilla Vampire", 0, 0,
                (actor, cand) -> isVampire().test(actor.game(), cand)
                        && hasSect(Sect.CAMARILLA).test(actor.game(), cand)
                        && cand.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value());
    }

    private static CombatModifier reginaldStrengthVsTremere() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return source.id().equals(minion.id())
                        && opponent != null
                        && CardRequirements.isVampire().test(game, opponent)
                        && hasAnyClan("Tremere", "Tremere antitribu").test(game, opponent)
                        ? 1
                        : 0;
            }
        };
    }

    private static ActionModifier reginaldTremereRestrictions() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && hasAnyClan("Tremere", "Tremere antitribu").test(game, actor);
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || action.actionKind() != ActionKind.ENTER_COMBAT) {
                    return Optional.empty();
                }
                View target = action.targetMinion().orElse(null);
                if (target != null
                        && CardRequirements.isVampire().test(game, target)
                        && hasAnyClan("Tremere", "Tremere antitribu").test(game, target)) {
                    return Optional.of("Reginald Moore cannot enter combat with a Tremere or Tremere antitribu");
                }
                return Optional.empty();
            }
        };
    }

    private static ActionModifier reverendAdamsOlderBlockerNoLock() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                return action != null
                        && source.id().equals(action.actingMinionId())
                        && blocker != null
                        && CardRequirements.isVampire().test(game, blocker)
                        && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                > source.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

    private static int countGehennaCardsInPlay(Game game) {
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    private static GameActionDefinitionBuilder reverendAdamsAdvLookTopX() {
        String actionId = "201181:look_top_gehenna";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Reverend Adams (ADV): Look at Top X Library Cards (X = Gehenna in Play)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().activePlayerId())
                            || game.view().phase() != Phase.MASTER
                            || game.view().currentWindow() != GameWindow.MASTER_PHASE
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl != null && !ctrl.library().isEmpty() && countGehennaCardsInPlay(game) > 0;
                })
                .evaluate((game, av) -> av.provider().ifPresent(adams -> {
                    if (adams.isUsedThisTurn(actionId)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(adams.controllerId());
                    int x = countGehennaCardsInPlay(game);
                    if (ctrl == null || x <= 0 || ctrl.library().isEmpty()) {
                        return;
                    }
                    List<CardView> top = ctrl.library().stream().limit(x).toList();
                    top.forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id()));
                    String csv = top.stream().map(c -> c.id().toString()).collect(Collectors.joining(","));
                    adams.set(Attributes.REVEREND_ADAMS_ADV_PEEKED, csv);
                    adams.markUsedThisTurn(actionId);
                }));
    }

    private static List<UUID> findControllerHandOrAshBombs(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (CardView c : ctrl.hand()) {
            if (CARD_BOMB.equals(c.optionalString(Attributes.CARD_ID).orElse(null))) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.ashHeap()) {
            if (CARD_BOMB.equals(c.optionalString(Attributes.CARD_ID).orElse(null))) {
                out.add(c.id());
            }
        }
        return out;
    }

    private static Optional<View> findAttachedBomb(View rico) {
        return rico.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> CARD_BOMB.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst();
    }

    private static GameActionDefinitionBuilder ricoLocoMasterBombOrDamage() {
        String actionId = "201189:master_bomb_or_damage";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Rico Loco: Equip Bomb from Hand/Ash Heap (No Cost) or Take 1 Damage")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .map(r -> findControllerHandOrAshBombs(av.game(), r.controllerId()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().activePlayerId())
                        && game.view().phase() == Phase.MASTER
                        && game.view().currentWindow() == GameWindow.MASTER_PHASE
                        && game.view().currentGameAction().isEmpty())
                .mandatory(true)
                .evaluate((game, av) -> av.provider().ifPresent(rico -> {
                    if (rico.isUsedThisTurn(actionId)) {
                        return;
                    }
                    rico.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(rico.controllerId());
                    UUID bombId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (bombId != null && game.hasView(bombId) && ctrl != null
                            && findControllerHandOrAshBombs(game, ctrl.id()).contains(bombId)) {
                        View bomb = game.getView(bombId);
                        bomb.moveTo(Region.IN_PLAY);
                        rico.attachView(bomb);
                        ctrl.reconcile();
                        bomb.syncProvidedGameActions();
                        game.reconcile();
                    } else {
                        // [RTR 19970630]: Environmental damage.
                        MinionActionResolvers.inflictNonCombatDamage(game, rico, rico, 1, false);
                    }
                }));
    }

    private static GameActionDefinitionBuilder ricoLocoUnlockDetonateBomb() {
        String actionId = "201189:unlock_detonate_bomb";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Rico Loco: Burn Attached Bomb and Deal 2 Damage to Another Controlled Minion")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, 1)
                        .candidates(av -> av.provider()
                                .map(r -> findOtherControlledReadyMinions(av.game(), r))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, provider)
                        && !provider.isUsedThisTurn(actionId)
                        && findAttachedBomb(provider).isPresent()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().activePlayerId())
                        && game.view().phase() == Phase.UNLOCK
                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                        && game.view().currentGameAction().isEmpty())
                .mandatory(true)
                .evaluate((game, av) -> av.provider().ifPresent(rico -> {
                    if (rico.isUsedThisTurn(actionId)) {
                        return;
                    }
                    View bomb = findAttachedBomb(rico).orElse(null);
                    if (bomb == null) {
                        return;
                    }
                    rico.markUsedThisTurn(actionId);
                    bomb.burn(Region.ASH_HEAP);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    List<UUID> others = findOtherControlledReadyMinions(game, rico);
                    if (targetId != null && others.contains(targetId)) {
                        MinionActionResolvers.inflictNonCombatDamage(game, rico, game.getView(targetId), 2, false);
                    } else if (others.size() == 1) {
                        MinionActionResolvers.inflictNonCombatDamage(game, rico, game.getView(others.getFirst()), 2, false);
                    }
                    game.reconcile();
                }));
    }

    private static ActionModifier rosaEmployRetainerStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id()) || action == null) {
                    return 0;
                }
                boolean isEmploy = action.actionKind() == ActionKind.EMPLOY
                        || action.sourceCard().flatMap(View::optionalCard)
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false);
                return isEmploy ? 1 : 0;
            }
        };
    }

    private static ActionModifier roderickEquipStealthAura() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && actingMinion != null
                        && source.controllerId().equals(actingMinion.controllerId())
                        && action != null
                        && action.actionKind() == ActionKind.EQUIP
                        ? 1
                        : 0;
            }
        };
    }

    private static CostModifier rosemarieNonFortitudeCombatSurcharge() {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        || !source.id().equals(ctx.payingMinion().id())
                        || (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                boolean isCombatPlay = ctx.actionType() == GameActionType.COMBAT
                        || (ctx.actionType() == null && "Combat".equalsIgnoreCase(ctx.card().get(Card.TYPE)));
                if (!isCombatPlay) {
                    return CostDelta.ZERO;
                }
                boolean requiresFortitude = ctx.card().get(Disciplines.FORTITUDE) != null
                        && !ctx.card().get(Disciplines.FORTITUDE).isBlank();
                return requiresFortitude ? CostDelta.ZERO : CostDelta.blood(1);
            }
        };
    }

    private static GameActionDefinitionBuilder ryderBeforeRangePeekHand() {
        String actionId = "201215:peek_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ryder: Before Range (Round 1) Look at Opposing Controller's Hand")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.isUsedInCombat(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.round() == 1
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id())
                            && Optional.of(subject.id()).equals(combat.impulsePlayerId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(ryder -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    ryder.markUsedInCombat(actionId);
                    UUID oppId = combat.opposingMinionId(ryder.id());
                    if (oppId != null && game.hasView(oppId)) {
                        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                        if (oppCtrl != null) {
                            List<CardView> hand = oppCtrl.hand();
                            hand.forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, ryder.controllerId()));
                            String csv = hand.stream().map(c -> c.id().toString()).collect(Collectors.joining(","));
                            ryder.set(Attributes.RYDER_PEEKED_HAND, csv);
                        }
                    }
                    combat.set(Attributes.CONSECUTIVE_PASSES, 0);
                }));
    }

    private static ActionModifier ryderInterceptDirected() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && action != null && action.isDirected() ? 1 : 0;
            }
        };
    }

    private static ActionModifier ryszardCannotBlockTitled() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.isTitled().test(game, actor);
            }
        };
    }
}
