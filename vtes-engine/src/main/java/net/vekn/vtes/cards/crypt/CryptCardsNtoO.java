package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.cards.crypt.CryptCardHelpers.UsageLimit;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.add;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.countControlledLocations;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.findEncouradoAggravatedPacket;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.findOpikunTargetPacket;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.intDeltaEffect;
import static net.vekn.vtes.cards.crypt.CryptCardHelpers.resolveDirectedTargetPlayer;

/**
 * Standard crypt card registrations and co-located vampire abilities (CryptCardsNtoO, 84 cards).
 */
public final class CryptCardsNtoO {

    private CryptCardsNtoO() {
    }

    /**
     * Registers part 1 of CryptCardsNtoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201765")
                        .name("Nadezhda (G6)")
                        .type("Vampire")
                        .clan("Hecata")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("aus obl")
                        .path("Death and the Soul"));

        add(cards, CardBuilder.create("201029")
                        .name("Nadima (G3)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus FOR PRO SER")
                        .intercept(1));

        add(cards, CardBuilder.create("201030")
                        .name("Nahir (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("tha ANI DOM OBT POT")
                        .bleed(2)
                        .providedGameAction(nahirMasterResearchCounter())
                        .attributeEffect(CryptCardHelpers.controllerCounterHandSizeEffect(
                                NAHIR_RESEARCH_COUNTERS, true, "Nahir")));

        add(cards, CardBuilder.create("201031")
                        .name("Nahum Enosh (G6)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(10)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pre AUS OBE OBF VAL")
                        .scarce()
                        .bleed(2));

        add(cards, CardBuilder.create("201032")
                        .name("Nails (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani obf pro POT")
                        .blackHand());

        add(cards, CardBuilder.create("201033")
                        .name("Nakhthorheb (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("OBF PRE SER")
                        .strength(2));

        add(cards, CardBuilder.create("201034")
                        .name("Nakova, Advocate of Golconda (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot FOR")
                        .trigger(CryptCardHelpers.nakovaCombatBurnDamageTrigger()));

        add(cards, CardBuilder.create("201035")
                        .name("Nana Buruku (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ANI POT PRE"));

        add(cards, CardBuilder.create("201036")
                        .name("Nangila Were (G4)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("obf ser ANI POT PRE"));

        add(cards, CardBuilder.create("201562")
                        .name("Naomi Stewart (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom FOR PRE"));

        add(cards, CardBuilder.create("201563")
                        .name("Nassir (G6)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus THA"));

        add(cards, CardBuilder.create("201037")
                        .name("Natalia (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("chi dom for ANI")
                        .bleed(2));

        add(cards, CardBuilder.create("201038")
                        .name("Natasha Volfchek (G1)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("cel dom pot FOR PRE")
                        .bleed(2)
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("201606")
                        .name("Nathan Turner (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("ani PRO"));

        add(cards, CardBuilder.create("201632")
                        .name("Nathaniel Bordruff (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani DOM OBF POT")
                        .gameAction(CryptCardHelpers.enterCombatAction(
                                "201632", "Nathaniel Bordruff: Enter Combat with Locked Vampire", 0, 0,
                                (actor, target) -> isVampire().test(actor.game(), target)
                                        && isLocked().test(actor.game(), target))));

        add(cards, CardBuilder.create("201039")
                        .name("Navar McClaren (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani")
                        .actionModifier(CryptCardHelpers.cannotBlockOlderVampires())
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "navarCannotBlockOlder", "Cannot block older vampires")));

        add(cards, CardBuilder.create("201607")
                        .name("Nayarana (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel THA"));

        add(cards, CardBuilder.create("201040")
                        .name("Nedal, The Careless (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel nec")
                        .trigger(nedalCombatCardDelayTrigger()));

        add(cards, CardBuilder.create("201041")
                        .name("Neel Ramanathan (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for"));

        add(cards, CardBuilder.create("201042")
                        .name("Nefertiti (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM OBF PRE SER")
                        .bleed(2)
                        .providedGameAction(nefertitiCorruptionAction()));

        add(cards, CardBuilder.create("201520")
                        .name("Nefertiti (G2 ADV)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM OBF PRE SER")
                        .advanced()
                        .providedGameAction(nefertitiAdvSearchAabbtKindred())
                        .providedGameAction(nefertitiAdvMergedUnlock()));

        add(cards, CardBuilder.create("201043")
                        .name("Neferu (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("dom nec OBF PRE SER THA"));

        add(cards, CardBuilder.create("201044")
                        .name("Nehemiah (G4)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("obt POT PRE SER TEM")
                        .scarce());

        add(cards, CardBuilder.create("201045")
                        .name("Nehsi (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for OBF PRE PRO SER")
                        .combatEffect(nehsiManeuverCombatEffect()));

        add(cards, CardBuilder.create("201046")
                        .name("Neighbor John (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for AUS")
                        .intercept(1));

        add(cards, CardBuilder.create("201047")
                        .name("Nepata (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf pre ser"));

        add(cards, CardBuilder.create("201048")
                        .name("Nergal (G5)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DAI FOR OBF PRE THA")
                        .infernal()
                        .bleed(3)
                        .alternateCostSource(nergalAlternateCostSource())
                        .providedGameAction(nergalPayBlood()));

        add(cards, CardBuilder.create("201049")
                        .name("Nergal (G5 ADV)")
                        .type("Vampire")
                        .clan("Baali")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("AUS DAI FOR OBF PRE THA")
                        .advanced()
                        .infernal()
                        .costModifier(nergalReactionSurcharge())
                        .providedGameAction(CryptCardHelpers.burnBloodForStealth(
                                "201049", "Nergal (ADV)", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201678")
                        .name("Neserian (G6)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pro ANI DOM")
                        .attributeEffect(intDeltaEffect(Attributes.BLEED_AMOUNT, -1, "Neserian",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && countControlledLocations(p) == 0))
                        .attributeEffect(intDeltaEffect(Attributes.VOTES, 1, "Neserian",
                                host -> host.isInPlay() && !host.isContested()
                                        && host.controller() instanceof PlayerView p
                                        && countControlledLocations(p) >= 1)));

        add(cards, CardBuilder.create("201050")
                        .name("Nestor Kaba (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("abo ani for"));

        add(cards, CardBuilder.create("201051")
                        .name("Nettie Hale (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel pre pro spi")
                        .sterile()
                        .actionModifier(CryptCardHelpers.stealthOnRecruitOrEmploy(1, true)));

        add(cards, CardBuilder.create("201052")
                        .name("New Blood (ANY)")
                        .type("Vampire")
                        .clan("Blood Brother")
                        .capacity(2)
                        .group("ANY")
                        .sect(Sect.SABBAT)
                        .disciplines("san")
                        .sterile()
                        .trigger(newBloodEnterPlayCircleTrigger())
                        .providedGameAction(newBloodChooseCircle()));

        add(cards, CardBuilder.create("201053")
                        .name("Ngozi Ekwensu (G5)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("cel ANI POT PRE VIC")
                        .providedGameAction(ngoziLockOrunAggravated()));

        add(cards, CardBuilder.create("201054")
                        .name("Nichodemus (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(2)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot"));

        add(cards, CardBuilder.create("201055")
                        .name("Nicholas Chang (G3)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus"));
    }

    /**
     * Registers part 2 of CryptCardsNtoO (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201056")
                        .name("Nickolai, The Survivor (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom pot pre tha vic"));

        add(cards, CardBuilder.create("201057")
                        .name("Nicomedes (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus for nec vic")
                        .blackHand());

        add(cards, CardBuilder.create("201058")
                        .name("Nigel the Shunned (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("obf ANI POT"));

        add(cards, CardBuilder.create("201059")
                        .name("Nik (G1)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel")
                        .actionModifier(CryptCardHelpers.blockerClanInterceptDelta("Brujah", 1, false))
                        .attributeEffect(CryptCardHelpers.passiveAbilityMarker(
                                "nikBrujahInterceptBonus", "Brujah get +1 intercept blocking Nik")));

        add(cards, CardBuilder.create("201564")
                        .name("Nik Sikko (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        add(cards, CardBuilder.create("201060")
                        .name("Nikolaus Vermeulen (G2)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Brussels")
                        .disciplines("ani for obf POT")
                        .providedGameAction(nikolausUnlockMoveBlood()));

        add(cards, CardBuilder.create("201705")
                        .name("Nikolaus Vermeulen (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Brussels")
                        .disciplines("for obf ANI POT")
                        .providedGameAction(GameActionDefinitionBuilder.create("201705:burn_edge_influence")
                                .name("Nikolaus Vermeulen: Burn Edge for +1 Blood to Uncontrolled Nosferatu")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.controllerId().equals(subject.id())
                                        && subject.id().equals(game.view().activePlayerId())
                                        && game.view().phase() == Phase.INFLUENCE
                                        && game.view().hasEdge(subject.id())
                                        && game.views().anyMatch(v ->
                                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                && subject.id().equals(v.controllerId())
                                                && CardRequirements.hasClan("Nosferatu").test(game, v)))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.UNCONTROLLED)
                                        .candidates(actionView -> {
                                            UUID ctrlId = actionView.subject().map(View::id).orElse(null);
                                            if (ctrlId == null) {
                                                return List.of();
                                            }
                                            return actionView.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                            && ctrlId.equals(v.controllerId())
                                                            && CardRequirements.hasClan("Nosferatu").test(actionView.game(), v))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .evaluate((game, actionView) -> {
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    if (playerId == null || !game.view().hasEdge(playerId)) {
                                        return;
                                    }
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(target -> {
                                                game.view().clearEdge();
                                                StandardGameActions.gainBlood(target, 1);
                                            });
                                })));

        add(cards, CardBuilder.create("201061")
                        .name("Nitidas (G6)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom myt obt pre")
                        .providedGameAction(nitidasLockForHandSize()));

        add(cards, CardBuilder.create("201062")
                        .name("Nizzam al-Latif (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI CEL OBF QUI")
                        .blackHand()
                        .attributeEffect(CryptCardHelpers.aggravatedHandDamage()));

        add(cards, CardBuilder.create("201063")
                        .name("Nkechi (G4)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus for val"));

        add(cards, CardBuilder.create("201064")
                        .name("Nkule Galadima (G4)")
                        .type("Vampire")
                        .clan("Akunanse")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani aus pre ABO FOR"));

        add(cards, CardBuilder.create("201785")
                        .name("Noluthando (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(8)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("aus cel ANI OBF PRE"));

        add(cards, CardBuilder.create("201608")
                        .name("Nonu Dis (G6)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("for OBF PRE PRO")
                        .bleed(2));

        add(cards, CardBuilder.create("201065")
                        .name("Normal (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("201066")
                        .name("Nostoket (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("for obt ANI DEM PRO")
                        .blackHand());

        add(cards, CardBuilder.create("201067")
                        .name("Nu, The Pillar (G2)")
                        .type("Vampire")
                        .clan("True Brujah")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani aus pro POT PRE TEM")
                        .scarce()
                        .forbiddenDiscipline(Disciplines.CELERITY)
                        .providedGameAction(nuMinionPhaseUnlock()));

        add(cards, CardBuilder.create("201068")
                        .name("Nunzio Giovanni (G4)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec pot"));

        add(cards, CardBuilder.create("201069")
                        .name("Nuriel (G6)")
                        .type("Vampire")
                        .clan("Salubri antitribu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("cel dom AUS FOR VAL")
                        .combatModifier(CryptCardHelpers.meleeWeaponDamageBonus(1))
                        .providedGameAction(nurielRoundOneAdditionalStrike()));

        add(cards, CardBuilder.create("201810")
                        .name("O Encourado (G7)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("for ANI OBF POT")
                        .providedGameAction(GameActionDefinitionBuilder.create("201810:prevent_aggravated")
                                .name("O Encourado: Prevent 1 Aggravated Damage")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !provider.controllerId().equals(subject.id())) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                        return false;
                                    }
                                    String roundKey = combat.id() + ":" + combat.round();
                                    if (roundKey.equals(provider.optionalString(Attributes.ENCOURADO_PREVENT_ROUND).orElse(null))) {
                                        return false;
                                    }
                                    return findEncouradoAggravatedPacket(combat, provider.id()) != null;
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(encourado ->
                                        game.view().currentCombat().ifPresent(combat -> {
                                            DamagePacket packet = findEncouradoAggravatedPacket(combat, encourado.id());
                                            if (packet != null) {
                                                encourado.set(Attributes.ENCOURADO_PREVENT_ROUND,
                                                        combat.id() + ":" + combat.round());
                                                combat.applyExternalPrevention(packet.packetId(), 1);
                                            }
                                        })))));

        add(cards, CardBuilder.create("201811")
                        .name("O Grande Arquiteto (G7)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(7)
                        .sect(Sect.SABBAT)
                        .path("Cathari")
                        .disciplines("CEL FOR PRE PRO")
                        .providedGameAction(GameActionDefinitionBuilder.create("201811:corruption")
                                .name("O Grande Arquiteto: Place 1 Corruption Counter")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.ARQUITETO_CORRUPTION_ROUND, -1) == round) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null
                                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                                            || !action.isDirected()
                                            || !provider.id().equals(action.actingMinionId())) {
                                        return false;
                                    }
                                    if (action.state() != ActionState.POST_ACTION
                                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                                        return false;
                                    }
                                    UUID targetPlayerId = resolveDirectedTargetPlayer(action);
                                    if (targetPlayerId == null) {
                                        return false;
                                    }
                                    return game.views().anyMatch(v -> !v.isContested()
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isMinion().test(game, v));
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> {
                                            ActionView action = av.game().view().currentAction().orElse(null);
                                            UUID targetPlayerId = action != null ? resolveDirectedTargetPlayer(action) : null;
                                            if (targetPlayerId == null) {
                                                return List.of();
                                            }
                                            return av.game().views()
                                                    .filter(target -> !target.isContested()
                                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                            && targetPlayerId.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                                            && isMinion().test(av.game(), target))
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(arquiteto -> {
                                    actionView.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(target -> StandardGameActions.addCorruptionCounter(
                                                    target, arquiteto.controllerId(), 1));
                                    arquiteto.set(Attributes.ARQUITETO_CORRUPTION_ROUND,
                                            game.view().optionalInteger(Attributes.ROUND, 0));
                                }))));

        add(cards, CardBuilder.create("201070")
                        .name("Obaluaye (G5)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .disciplines("abo aus obe FOR")
                        .scarce()
                        .trigger(obaluayeClanLimitTrigger())
                        .actionModifier(CryptCardHelpers.stealthOnActionKind(ActionKind.HUNT, 1)));

        add(cards, CardBuilder.create("201071")
                        .name("Obsidian (G2)")
                        .type("Vampire")
                        .clan("Gargoyle")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for pot VIS"));

        add(cards, CardBuilder.create("201609")
                        .name("Octane (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("CEL POT PRE"));

        add(cards, CardBuilder.create("201072")
                        .name("Ogwon (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for OBF PRE SER")
                        .trigger(ogwonFailedBlockerBurnTrigger()));

        add(cards, CardBuilder.create("201073")
                        .name("Ohanna (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));

        add(cards, CardBuilder.create("201618")
                        .name("Okulos (G7)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot OBF")
                        .gameAction(okulosDrawAbility()));

        add(cards, CardBuilder.create("201074")
                        .name("Old Neddacka (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(2)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("obf"));

        add(cards, CardBuilder.create("201679")
                        .name("Oleg Kaprizov (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf pre"));

        add(cards, CardBuilder.create("201075")
                        .name("Olga Triminov (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("vic")
                        .providedGameAction(olgaBlackHandStealAction()));

        add(cards, CardBuilder.create("201076")
                        .name("Oliver Thrace (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec obf pot AUS DOM THA")
                        .combatEffect(oliverForbidsOpposingSce())
                        .providedGameAction(oliverBurnThaForBleed()));

        add(cards, CardBuilder.create("201077")
                        .name("Olivia (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("vic OBF POT"));

        add(cards, CardBuilder.create("201078")
                        .name("Olugbenga (G4)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("ani cel OBF QUI"));

        add(cards, CardBuilder.create("201656")
                        .name("Oluwafunmilayo (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRINCE)
                        .city("Lagos")
                        .disciplines("AUS CEL OBF THA")
                        .actionModifier(CryptCardHelpers.interceptOnActionKind(ActionKind.POLITICAL, 1)));

        add(cards, CardBuilder.create("201079")
                        .name("Omaya (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pro ANI AUS FOR")
                        .combatEffect(CryptCardHelpers.preventOneDamageEachCombat("201079")));

        add(cards, CardBuilder.create("201080")
                        .name("Omer (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf CEL QUI")
                        .bloodCursed());
    }

    /**
     * Registers part 3 of CryptCardsNtoO (14 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201081")
                        .name("Omme Enberbenight (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("cel dom MYT OBT")
                        .costModifier(CryptCardHelpers.selfDisciplineCostMinusOne("201081", "myt", false)));

        add(cards, CardBuilder.create("201082")
                        .name("Onaedo (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("aus pot DOM OBT"));

        add(cards, CardBuilder.create("201083")
                        .name("Ondine \"Boudicca\" Sinclair (G5)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obt AUS CEL PRE PRO")
                        .blackHand()
                        .strength(2)
                        .actionModifier(ondineBleedWithEdgeStealth()));

        add(cards, CardBuilder.create("201766")
                        .name("Onkabetse, Arriviste (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot pre")
                        .path("Power and the Inner Voice"));

        add(cards, CardBuilder.create("201680")
                        .name("Opikun (G7)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom FOR")
                        .providedGameAction(GameActionDefinitionBuilder.create("201680:prevent_damage")
                                .name("Opikun: Burn 1 Blood to Prevent up to 2 Non-Aggravated Damage")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                                            || subject == null || !provider.controllerId().equals(subject.id())) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION
                                            || combat.id().equals(provider.optionalId(Attributes.OPIKUN_PREVENT_COMBAT_ID).orElse(null))) {
                                        return false;
                                    }
                                    return findOpikunTargetPacket(game, combat, subject.id()) != null;
                                })
                                .evaluate((game, actionView) -> {
                                    View provider = actionView.provider().orElse(null);
                                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (provider == null || playerId == null || combat == null
                                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    DamagePacket packet = findOpikunTargetPacket(game, combat, playerId);
                                    if (packet != null) {
                                        StandardGameActions.payBlood(provider, 1);
                                        provider.set(Attributes.OPIKUN_PREVENT_COMBAT_ID, combat.id());
                                        combat.applyExternalPrevention(packet.packetId(), 2);
                                    }
                                })));

        add(cards, CardBuilder.create("201084")
                        .name("Orlando Oriundus (G4)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(9)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf AUS DOM THA")
                        .bleed(2));

        add(cards, CardBuilder.create("201565")
                        .name("Oshri Dahan (G6)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom for pre"));

        add(cards, CardBuilder.create("201646")
                        .name("Oskar Anasov (G6)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pot ANI OBF")
                        .stealth(1));

        add(cards, CardBuilder.create("201085")
                        .name("Osric Vladislav (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel AUS DEM OBF")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .id("201085:burn_location")
                                .name("Osric Vladislav: Burn Location (+1 Stealth)")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Osric Vladislav"))
                                .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .candidates(av -> av.game().views()
                                                .filter(CardView.class::isInstance)
                                                .map(CardView.class::cast)
                                                .filter(cv -> cv.region() == Region.IN_PLAY
                                                        && av.controllerId().equals(cv.controllerId())
                                                        && cv.optionalCard()
                                                                .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                                .orElse(false))
                                                .map(View::id)
                                                .toList())
                                        .build())
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game.view().currentAction()
                                                .map(ActionView::actingMinionId)
                                                .map(subject.id()::equals)
                                                .orElse(false),
                                        (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                                .map(ctrlId -> game.views().anyMatch(v ->
                                                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.IN_PLAY
                                                        && ctrlId.equals(v.controllerId())
                                                        && v.optionalCard()
                                                                .map(c -> Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                                .orElse(false)))
                                                .orElse(false)))
                                .evaluate((game, av) -> {
                                    UUID targetId = av.mandatoryId(Attributes.TARGET_CARD);
                                    CardView loc = game.getView(targetId, CardView.class);
                                    loc.moveTo(Region.ASH_HEAP);
                                    if (av.controller() instanceof PlayerView pv) {
                                        pv.reconcile();
                                    }
                                })));

        add(cards, CardBuilder.create("201767")
                        .name("Osvaldo K\u00fchnemann (G6)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(6)
                        .group(6)
                        .sect(Sect.SABBAT)
                        .disciplines("for pot CEL PRE")
                        .path("Cathari")
                        .actionModifier(bleedVsTargetWithInPlayClans(1, "Toreador", "Ventrue")));

        add(cards, CardBuilder.create("201086")
                        .name("Otieno (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani dom OBT POT"));

        add(cards, CardBuilder.create("201087")
                        .name("Owain Evans, The Wanderer (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre AUS DOM FOR")
                        .providedGameAction(owainAnyUnlockBlood()));

        add(cards, CardBuilder.create("201088")
                        .name("Ox, Viceroy of the Hollows (G2)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ANI OBF POT"));

        add(cards, CardBuilder.create("201089")
                        .name("Ozmo (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(6)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom obf AUS")
                        .bleed(2));
    }

/** KRCG card ID for {@code Aabbt Kindred} ({@code Nefertiti (ADV)} {@code 201520}). */
    private static final String CARD_AABBT_KINDRED = "200001";

/** Serialized vampire attribute storing research counters on {@code Nahir} ({@code 201030}). */
    private static final String NAHIR_RESEARCH_COUNTERS = "nahirResearchCounters";

private static final String NERGAL_PAY_ACTION_ID = "201048:reduce_blood_cost";

/** Serialized string attribute storing the Blood Brother circle chosen for {@code New Blood}. */
    public static final String NEW_BLOOD_CIRCLE = "newBloodCircle";

/** Serialized boolean attribute on {@code New Blood} while its mandatory circle choice &amp; crypt draw is pending. */
    private static final String NEW_BLOOD_CIRCLE_PENDING = "newBloodCirclePending";

/** Serialized boolean attribute on {@code New Blood} once its influence-phase enter-play trigger has been armed. */
    private static final String NEW_BLOOD_ENTER_PLAY_HANDLED = "newBloodEnterPlayHandled";

private static final String OLIVER_BLEED_ACTION = "oliverBleedAction";

private static ActionModifier bleedVsTargetWithInPlayClans(int delta, String... clans) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasClan = game.views().anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && targetPid.equals(v.controllerId())
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasAnyClan(clans).test(game, v));
                return hasClan ? delta : 0;
            }
        };
    }

private static List<UUID> findActivePlayerVampires(Game game) {
        UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activeId == null) {
            return List.of();
        }
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> activeId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findCryptCardsById(Game game, UUID playerId, String cardId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.crypt().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .toList();
    }

private static List<UUID> findOwnUncontrolledNosferatu(Game game, View nik) {
        UUID ctrlId = nik.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> hasClan("Nosferatu").test(game, v))
                .map(View::id)
                .toList();
    }

private static List<UUID> findPreyReadyMinions(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

private static View findUnlockedAttachedOrun(View ngozi) {
        return ngozi.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> v.optionalCard()
                        .map(c -> "101331".equals(c.id())
                                || (c.name() != null && c.name().equalsIgnoreCase("Orun")))
                        .orElse(false))
                .findFirst()
                .orElse(null);
    }

/**
     * Builds the master-phase research counter ability of {@code Nahir} ({@code 201030}): while
     * Nahir is ready, spend a master phase action and burn 1 pool to put 1 research counter on her.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nahirMasterResearchCounter() {
        return GameActionDefinitionBuilder.create("201030:master_research_counter")
                .name("Nahir: Master Phase Action + 1 Pool to Add 1 Research Counter")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.MASTER) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && ctrl.masterActions() >= 1 && ctrl.pool() >= 1;
                })
                .evaluate((game, av) -> av.provider().ifPresent(nahir -> {
                    PlayerView ctrl = game.view().player(nahir.controllerId());
                    if (ctrl == null || ctrl.masterActions() < 1 || ctrl.pool() < 1) {
                        return;
                    }
                    ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                    StandardGameActions.payPool(game, ctrl, 1);
                    nahir.set(NAHIR_RESEARCH_COUNTERS, nahir.optionalInteger(NAHIR_RESEARCH_COUNTERS, 0) + 1);
                }));
    }

private static TriggerDefinitionBuilder nedalCombatCardDelayTrigger() {
        return TriggerDefinitionBuilder.create("201040:delay_combat_card_draws")
                .name("Nedal, The Careless: Delay Combat Card Replacements")
                .onCardPlayed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(nedal -> {
                            if (context.gameActionType().orElse(null) != GameActionType.COMBAT
                                    || !context.playingMinionId().filter(nedal.id()::equals).isPresent()) {
                                return;
                            }
                            context.actingPlayerId()
                                    .map(game.view()::player)
                                    .ifPresent(ctrl -> ctrl.addDelayedReplacement(Phase.UNLOCK));
                        }));
    }

/**
     * Builds the {@code [MERGED]} minion-phase unlock ability of {@code Nefertiti (ADV)}
     * ({@code 201520}): once during controller's minion phase, unlock Nefertiti.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nefertitiAdvMergedUnlock() {
        String actionId = "201520:merged_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nefertiti (ADV MERGED): Unlock During Minion Phase")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && isActivePlayer().test(game, subject))
                .evaluate((game, av) -> av.provider().ifPresent(nef -> {
                    nef.set(Attributes.LOCKED, false);
                    nef.markUsedThisTurn(actionId);
                }));
    }

/**
     * Builds the {@code +1} stealth crypt-search action of {@code Nefertiti (ADV)}
     * ({@code 201520}): search crypt for {@code Aabbt Kindred} ({@code 200001}), shuffle, reveal,
     * and move it to controller's uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nefertitiAdvSearchAabbtKindred() {
        return GameActionDefinitionBuilder.create("201520:search_aabbt_kindred")
                .name("Nefertiti (ADV): Search Crypt for Aabbt Kindred (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View nef = action.actingMinion().orElse(null);
                            View aabbt = action.optionalId(CryptCardHelpers.SEARCH_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (nef == null || aabbt == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(nef.controllerId());
                            aabbt.moveTo(Region.UNCONTROLLED);
                            aabbt.set(Attributes.BLOOD, 0);
                            if (ctrl != null) {
                                shuffleCrypt(ctrl);
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(CryptCardHelpers.SEARCH_CARD)
                        .description("Choose an Aabbt Kindred card from your crypt")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.CRYPT)
                        .candidates(av -> av.subject()
                                .map(n -> findCryptCardsById(av.game(), n.controllerId(), CARD_AABBT_KINDRED))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findCryptCardsById(game, subject.controllerId(), CARD_AABBT_KINDRED).isEmpty()));
    }

/**
     * Builds the {@code +1} stealth directed action of {@code Nefertiti} ({@code 201042}): cost 1
     * blood; put 1 corruption counter on a minion controlled by your prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nefertitiCorruptionAction() {
        return GameActionDefinitionBuilder.create("201042:put_corruption_counter")
                .name("Nefertiti: Put 1 Corruption Counter on Prey's Minion (+1 Stealth D, 1 Blood)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View nefertiti = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (nefertiti == null || target == null || !target.isInPlay()
                                    || nefertiti.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(nefertiti, 1);
                            StandardGameActions.addCorruptionCounter(target, nefertiti.controllerId(), 1);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(n -> findPreyReadyMinions(av.game(), n))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && !findPreyReadyMinions(game, subject).isEmpty()));
    }

/**
     * Builds the once-per-combat optional maneuver of {@code Nehsi} ({@code 201045}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder nehsiManeuverCombatEffect() {
        return CombatEffectDefinition.builder("201045:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201045:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds the {@link CostModifier.AlternateCostSource} for {@code Nergal} ({@code 201048}):
     * once each turn, Nergal can reduce the cost of a card he plays by 1 blood.
     *
     * @return configured {@link CostModifier.AlternateCostSource}
     */
    public static CostModifier.AlternateCostSource nergalAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (context == null || context.payingMinion() == null || context.sourceCardView() == null
                        || context.sourceCardView().isInPlay()) {
                    return 0;
                }
                View minion = context.payingMinion();
                if (!minion.isContested()
                        && "201048".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))
                        && !minion.isUsedThisTurn(NERGAL_PAY_ACTION_ID)) {
                    return 1;
                }
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }
        };
    }

/**
     * Builds the {@code PAY_COST} blood-reduction action for {@code Nergal} ({@code 201048}):
     * once each turn, reduce the remaining blood cost of a card Nergal is playing by 1.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nergalPayBlood() {
        return GameActionDefinitionBuilder.create(NERGAL_PAY_ACTION_ID)
                .name("Nergal: Reduce Blood Cost of Played Card by 1 (Once Each Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.isUsedThisTurn(NERGAL_PAY_ACTION_ID)
                            || subject == null
                            || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    return CardCostCalculator.findActivePayCostView(game)
                            .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                            .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                    .map(provider.id()::equals)
                                    .orElse(false))
                            .flatMap(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD))
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(src -> !src.isInPlay())
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(nergal -> {
                    nergal.markUsedThisTurn(NERGAL_PAY_ACTION_ID);
                    CardCostCalculator.reduceRemainingCost(game, 1, 0);
                }));
    }

/**
     * Builds the reaction blood surcharge {@link CostModifier} of {@code Nergal (ADV)}
     * ({@code 201049}): while Nergal is acting, reaction cards cost +1 blood.
     *
     * @return configured {@link CostModifier}
     */
    private static CostModifier nergalReactionSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.actionType() != GameActionType.REACTION) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean nergalActing = ctx.game().view().currentAction()
                    .flatMap(ActionView::actingMinion)
                    .filter(actor -> !actor.isContested())
                    .filter(actor -> "201049".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                    .isPresent();
            return nergalActing ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

/**
     * Builds the mandatory enter-play circle choice and crypt draw of {@code New Blood}
     * ({@code 201052}): as New Blood enters play during controller's influence phase, choose any
     * Blood Brother circle (or a unique circle of one) and draw 1 card from controller's crypt.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder newBloodChooseCircle() {
        return GameActionDefinitionBuilder.create("201052:choose_circle")
                .name("New Blood: Choose Circle and Draw 1 Crypt Card")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .argument(OptionChoiceArgument.builder(NEW_BLOOD_CIRCLE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a circle for New Blood")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("Budapest", "Budapest Circle"),
                                new ArgumentPromptSpec.OptionItem("Chicago", "Chicago Circle"),
                                new ArgumentPromptSpec.OptionItem("Kiev", "Kiev Circle"),
                                new ArgumentPromptSpec.OptionItem("Mexico City", "Mexico City Circle"),
                                new ArgumentPromptSpec.OptionItem("Torrance", "Torrance Circle"),
                                new ArgumentPromptSpec.OptionItem("Unique", "Unique Circle of One")))
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(NEW_BLOOD_CIRCLE_PENDING, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(newBlood -> {
                    String circle = av.optionalString(NEW_BLOOD_CIRCLE).orElse("Unique");
                    newBlood.set(NEW_BLOOD_CIRCLE, circle);
                    if (!"Unique".equalsIgnoreCase(circle)) {
                        newBlood.set(Card.SUBTYPE, circle);
                    }
                    newBlood.set(NEW_BLOOD_CIRCLE_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null) {
                        ctrl.drawCryptCard();
                    }
                    game.reconcile();
                }));
    }

private static TriggerDefinitionBuilder newBloodEnterPlayCircleTrigger() {
        return TriggerDefinitionBuilder.create("201052:enter_play_circle")
                .name("New Blood: Arm Circle Choice on Entering Play in Influence Phase")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(NEW_BLOOD_ENTER_PLAY_HANDLED, false))
                        .ifPresent(nb -> {
                            if (game.view().phase() != Phase.INFLUENCE) {
                                return;
                            }
                            UUID activeId = game.view().activePlayerId();
                            if (activeId != null && activeId.equals(nb.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                nb.set(NEW_BLOOD_ENTER_PLAY_HANDLED, true);
                                nb.set(NEW_BLOOD_CIRCLE_PENDING, true);
                            }
                        }));
    }

/**
     * Builds the once-per-combat Orun-lock ability of {@code Ngozi Ekwensu} ({@code 201053}):
     * lock an Orun attached to Ngozi to make damage from her hand strikes aggravated for the
     * current round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder ngoziLockOrunAggravated() {
        String actionId = "201053:lock_orun_agg";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ngozi Ekwensu: Lock Attached Orun for Aggravated Hand Strikes This Round")
                .combat(CombatEffectDefinition.builder("201053:agg_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES,
                                CombatStep.RESOLVE_STRIKES)
                        .aggravatedHandDamage(true))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isUsedInCombat(actionId)
                                && findUnlockedAttachedOrun(subject) != null))
                .evaluate((game, av) -> av.subject().ifPresent(ngozi -> {
                    View orun = findUnlockedAttachedOrun(ngozi);
                    if (orun != null) {
                        orun.set(Attributes.LOCKED, true);
                        ngozi.markUsedInCombat(actionId);
                    }
                }));
    }

/**
     * Builds the unlock-phase ability of {@code Nikolaus Vermeulen} ({@code 201060}): during
     * controller's unlock phase, move 1 blood from Nikolaus to any Nosferatu in controller's
     * uncontrolled region.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nikolausUnlockMoveBlood() {
        String actionId = "201060:unlock_move_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nikolaus Vermeulen: Move 1 Blood to an Uncontrolled Nosferatu")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(nik -> findOwnUncontrolledNosferatu(av.game(), nik))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findOwnUncontrolledNosferatu(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(nik -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            if (nik.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(nik, 1);
                            target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + 1);
                            nik.markUsedThisTurn(actionId);
                        })));
    }

/**
     * Builds the lock-for-hand-size ability of {@code Nitidas} ({@code 201061}): lock Nitidas
     * (even in torpor) to get +1 hand size until the end of the turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nitidasLockForHandSize() {
        return GameActionDefinitionBuilder.create("201061:lock_hand_size")
                .name("Nitidas: Lock for +1 Hand Size Until End of Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(nitidas -> {
                    nitidas.set(Attributes.LOCKED, true);
                    PlayerView ctrl = game.view().player(nitidas.controllerId());
                    ctrl.set(Attributes.TEMP_HAND_SIZE_EOT, ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 1);
                }));
    }

/**
     * Builds the minion-phase unlock ability of {@code Nu, The Pillar} ({@code 201067}): during
     * controller's minion phase, burn 1 blood to unlock Nu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nuMinionPhaseUnlock() {
        return GameActionDefinitionBuilder.create("201067:minion_phase_unlock")
                .name("Nu, The Pillar: Burn 1 Blood to Unlock")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && isActivePlayer().test(game, subject)
                        && game.view().currentAction().isEmpty()
                        && game.view().currentCombat().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(nu -> {
                    if (nu.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(nu, 1);
                        nu.set(Attributes.LOCKED, false);
                    }
                }));
    }

/**
     * Builds the round-1 optional limited additional strike of {@code Nuriel} ({@code 201069}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder nurielRoundOneAdditionalStrike() {
        String actionId = "201069:add_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nuriel: Gain 1 Limited Additional Strike (Round 1)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.round() == 1)
                                .filter(c -> c.step() == CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .filter(c -> subject.id().equals(c.impulsePlayerId().orElse(null)))
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> c.canGainLimitedAdditionalStrike(provider.id()))
                                .filter(c -> !c.id().toString().equals(
                                        provider.optionalString("usedCombat:" + actionId).orElse(null)))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(nuriel -> game.view().currentCombat()
                        .ifPresent(c -> {
                            c.addLimitedAdditionalStrike(nuriel.id());
                            nuriel.set("usedCombat:" + actionId, c.id().toString());
                        })));
    }

private static TriggerDefinitionBuilder obaluayeClanLimitTrigger() {
        return TriggerDefinitionBuilder.create("201070:salubri_limit")
                .name("Obaluaye: Burn If Controller Controls 4+ Salubri")
                .onStateCheck()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ob -> {
                            UUID ctrlId = ob.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (ctrlId == null) {
                                return;
                            }
                            long count = game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> CardRequirements.isVampire().test(game, v))
                                    .filter(v -> CardRequirements.hasClan("Salubri").test(game, v))
                                    .count();
                            if (count >= 4) {
                                ob.burn(Region.ASH_HEAP);
                            }
                        }));
    }

private static TriggerDefinitionBuilder ogwonFailedBlockerBurnTrigger() {
        return TriggerDefinitionBuilder.create("201072:failed_blocker_burn")
                .name("Ogwon: Failing Ally or Younger Vampire Blocker Burns 1 Blood or Life")
                .onBlockFailed()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(ogwon -> {
                            ActionView action = CryptCardHelpers.resolveAction(game, context);
                            View blocker = CryptCardHelpers.resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !ogwon.id().equals(action.actingMinionId())) {
                                return;
                            }
                            boolean isAlly = CardRequirements.isAlly().test(game, blocker);
                            boolean isYoungerVamp = CardRequirements.isVampire().test(game, blocker)
                                    && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                            < ogwon.integerValue(Attributes.CAPACITY, 0).value();
                            if (isAlly || isYoungerVamp) {
                                CryptCardHelpers.burnOneBloodOrLife(game, blocker);
                            }
                        }));
    }

/**
     * Builds the ability of {@code Okulos} ({@code 201618}): once each turn, burn 1 blood to
     * draw 1 card (discarding down afterward if over maximum hand size).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder okulosDrawAbility() {
        String actionId = "201618:draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Okulos: Burn 1 Blood to Draw 1 Card")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && !subject.isUsedThisTurn(actionId)
                                && !game.view().player(subject.controllerId()).library().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, 1);
                    vamp.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(vamp.controllerId());
                    List<CardView> lib = ctrl.library();
                    if (!lib.isEmpty()) {
                        CardView top = lib.getFirst();
                        top.set(Attributes.INDEX, ctrl.hand().size());
                        top.moveTo(Region.HAND);
                        ctrl.reconcile();
                    }
                }));
    }

/**
     * Builds the vulnerability action provided by {@code Olga Triminov} ({@code 201075}): Black
     * Hand vampires can steal Olga as a directed action costing 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder olgaBlackHandStealAction() {
        String actionId = "201075:black_hand_steal";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Olga Triminov: Black Hand Steal Olga (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            View olga = action.targetMinion().orElse(null);
                            PlayerView actorCtrl = game.view().player(actor.controllerId());
                            if (olga != null && actorCtrl != null && actorCtrl.pool() >= 1) {
                                StandardGameActions.payPool(game, actorCtrl, 1);
                                olga.set(Attributes.CONTROLLER, actorCtrl.id());
                                game.reconcile();
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> "201075".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.isBlackHand()))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && ctrl.pool() >= 1
                                    && game.views().anyMatch(v ->
                                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && !v.isContested()
                                                    && !actor.controllerId().equals(
                                                            v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && "201075".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                        }));
    }

/**
     * Builds the once-per-action bleed boost of {@code Oliver Thrace} ({@code 201076}): burn a
     * card requiring Blood Sorcery {@code [tha]} from hand to get {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder oliverBurnThaForBleed() {
        return GameActionDefinitionBuilder.create("201076:burn_tha_bleed")
                .name("Oliver Thrace: Burn [tha] Card from Hand for +1 Bleed (Once Per Action)")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(oliver -> CryptCardHelpers.findHandCardsWithDiscipline(
                                        av.game(), oliver.controllerId(), Disciplines.BLOOD_SORCERY))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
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
                            && !action.id().toString().equals(provider.optionalString(OLIVER_BLEED_ACTION).orElse(null))
                            && !CryptCardHelpers.findHandCardsWithDiscipline(game, provider.controllerId(), Disciplines.BLOOD_SORCERY)
                                    .isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(oliver -> game.view().currentAction()
                        .ifPresent(action -> {
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(oliver.controllerId());
                            game.getView(cardId).moveTo(Region.ASH_HEAP);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            oliver.set(OLIVER_BLEED_ACTION, action.id().toString());
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        })));
    }

/**
     * Builds the anti-S:CE combat effect of {@code Oliver Thrace} ({@code 201076}): vampires
     * opposing Oliver in combat may not end combat as a strike.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    private static CombatEffectDefinition.Builder oliverForbidsOpposingSce() {
        return CombatEffectDefinition.builder("201076:combat")
                .duration(CombatEffectDuration.COMBAT)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (candidate.kind() != StrikeKind.COMBAT_ENDS
                            || striker == null
                            || !CardRequirements.isVampire().test(game, striker)) {
                        return Optional.empty();
                    }
                    UUID oliverId = effect.subjectId().orElse(null);
                    if (oliverId != null && !oliverId.equals(striker.id())) {
                        return Optional.of("Vampires opposing Oliver Thrace cannot strike: combat ends");
                    }
                    return Optional.empty();
                });
    }

private static ActionModifier ondineBleedWithEdgeStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.BLEED
                        && actingMinion.controllerId() != null
                        && actingMinion.controllerId().equals(game.view().edgeHolderId().orElse(null))
                        ? 1
                        : 0;
            }
        };
    }

/**
     * Builds the unlock-phase blood-granting ability of {@code Owain Evans, The Wanderer}
     * ({@code 201087}): during any Methuselah's unlock phase while Owain is ready, move 1 blood
     * from the blood bank to a vampire that Methuselah controls (once per unlock phase).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    private static GameActionDefinitionBuilder owainAnyUnlockBlood() {
        String actionId = "201087:unlock_give_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Owain Evans: Move 1 Blood to a Vampire Controlled by Active Methuselah")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> findActivePlayerVampires(av.game()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId)
                        && !findActivePlayerVampires(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(owain -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(vamp -> {
                            owain.markUsedThisTurn(actionId);
                            StandardGameActions.gainBloodCapped(vamp, 1);
                        })));
    }

private static void shuffleCrypt(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.crypt());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }
}
