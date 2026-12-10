package net.vekn.vtes.cards.crypt;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireWave10DFactories;
import net.vekn.vtes.effects.VampireWave10FFactories;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave12AFactories;
import net.vekn.vtes.effects.VampireWave12BFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave13DFactories;
import net.vekn.vtes.effects.VampireWave13FFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8BFactories;
import net.vekn.vtes.effects.VampireWave8DFactories;
import net.vekn.vtes.effects.VampireWave8EFactories;
import net.vekn.vtes.effects.VampireWave9AFactories;
import net.vekn.vtes.effects.VampireWave9CFactories;
import net.vekn.vtes.effects.VampireWave9DFactories;
import net.vekn.vtes.effects.VampireWave9EFactories;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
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
 * Crypt cards (Vampires & Imbued) sorted N–R (ignoring leading "The ").
 */
public final class CryptCardsNtoR {

    private CryptCardsNtoR() {
    }

    /**
     * Registers part 1 of CryptCardsNtoR (60 cards).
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

        // Nahir (201030): master phase action + 1 pool -> +1 research counter (+1 hand size each, even in torpor); +1 bleed
                add(cards, CardBuilder.create("201030")
                        .name("Nahir (G3)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(10)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("tha ANI DOM OBT POT")
                        .bleed(2)
                        .providedGameAction(VampireWave10FFactories.nahirMasterResearchCounter())
                        .attributeEffect(CryptCardHelpers.controllerCounterHandSizeEffect(
                                VampireWave10FFactories.NAHIR_RESEARCH_COUNTERS, true, "Nahir")));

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

        // Nakova, Advocate of Golconda (201034): if burned in combat, opposing minion takes 4 unpreventable damage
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
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.POLITICAL, 1)));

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
                        .gameAction(VampireAbilityFactories.enterCombatAction(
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
                        .actionModifier(CryptActionModifiers.cannotBlockOlderVampires())
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "navarCannotBlockOlder", "Cannot block older vampires")));

        add(cards, CardBuilder.create("201607")
                        .name("Nayarana (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel THA"));

        // Nedal, The Careless (201040): combat cards Nedal plays are not replaced until controller's next unlock phase
                add(cards, CardBuilder.create("201040")
                        .name("Nedal, The Careless (G3)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel nec")
                        .trigger(CryptCardPlayedTriggers.nedalCombatCardDelayTrigger()));

        add(cards, CardBuilder.create("201041")
                        .name("Neel Ramanathan (G4)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for"));

        // Nefertiti (ADV) (201520): +1 stealth search crypt for Aabbt Kindred to uncontrolled; [MERGED] unlock during minion phase
                add(cards, CardBuilder.create("201520")
                        .name("Nefertiti (G2 ADV)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM OBF PRE SER")
                        .advanced()
                        .providedGameAction(VampireWave12DFactories.nefertitiAdvSearchAabbtKindred())
                        .providedGameAction(VampireWave12DFactories.nefertitiAdvMergedUnlock()));

        // Nefertiti (201042): +1 stealth D action (1 blood): put 1 corruption counter on prey's minion
                add(cards, CardBuilder.create("201042")
                        .name("Nefertiti (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel pot DOM OBF PRE SER")
                        .bleed(2)
                        .providedGameAction(VampireWave12CFactories.nefertitiCorruptionAction()));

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

        // Nehsi (201045): 2 votes (titled); 1 optional maneuver each combat
                add(cards, CardBuilder.create("201045")
                        .name("Nehsi (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for OBF PRE PRO SER")
                        .combatEffect(VampireWave12AFactories.nehsiManeuverCombatEffect()));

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
                        .costModifier(VampireWave9CFactories.nergalReactionSurcharge())
                        .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                                "201049", "Nergal (ADV)", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        // Nergal (201048): once/turn reduce blood cost of played card by 1; Infernal; +2 bleed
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
                        .alternateCostSource(VampireWave13FFactories.nergalAlternateCostSource())
                        .providedGameAction(VampireWave13FFactories.nergalPayBlood()));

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

        // Nettie Hale (201051): +1 stealth employing retainers and recruiting allies (VampireActionRules); Sterile
                add(cards, CardBuilder.create("201051")
                        .name("Nettie Hale (G2)")
                        .type("Vampire")
                        .clan("Ahrimane")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("ani cel pre pro spi")
                        .sterile()
                        .actionModifier(CryptBleedStealthModifiers.stealthOnRecruitOrEmploy(1, true)));

        // New Blood (201052): on entering play during influence phase, choose circle and draw 1 crypt card; Sterile
        add(cards, CardBuilder.create("201052")
                        .name("New Blood (ANY)")
                        .type("Vampire")
                        .clan("Blood Brother")
                        .capacity(2)
                        .group("ANY")
                        .sect(Sect.SABBAT)
                        .disciplines("san")
                        .sterile()
                        .trigger(CryptStateCheckTriggers.newBloodEnterPlayCircleTrigger())
                        .providedGameAction(VampireWave13DFactories.newBloodChooseCircle()));

        add(cards, CardBuilder.create("201053")
                        .name("Ngozi Ekwensu (G5)")
                        .type("Vampire")
                        .clan("Guruhi")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .title(Title.MAGAJI)
                        .disciplines("cel ANI POT PRE VIC")
                        .providedGameAction(VampireWave9EFactories.ngoziLockOrunAggravated()));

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
                        .actionModifier(CryptInterceptModifiers.blockerClanInterceptDelta("Brujah", 1, false))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                                "nikBrujahInterceptBonus", "Brujah get +1 intercept blocking Nik")));

        add(cards, CardBuilder.create("201564")
                        .name("Nik Sikko (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(3)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre"));

        // Nikolaus Vermeulen (201060): unlock phase move 1 blood to an uncontrolled Nosferatu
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
                        .providedGameAction(VampireWave12AFactories.nikolausUnlockMoveBlood()));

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
                        .providedGameAction(VampireWave8DFactories.nitidasLockForHandSize()));

        add(cards, CardBuilder.create("201062")
                        .name("Nizzam al-Latif (G5)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("dem ANI CEL OBF QUI")
                        .blackHand()
                        .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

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

        // Nu, The Pillar (201067): minion phase burn 1 blood to unlock; cannot use [cel] cards (VampireLifecycleRules); Scarce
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
                        .providedGameAction(VampireWave12BFactories.nuMinionPhaseUnlock()));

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
                        .combatModifier(CryptCombatEffects.meleeWeaponDamageBonus(1))
                        .providedGameAction(VampireWave8DFactories.nurielRoundOneAdditionalStrike()));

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

        // Obaluaye (201070): +1 hunt stealth (via VampireSpecialRules) & 4+ Salubri burn
                add(cards, CardBuilder.create("201070")
                        .name("Obaluaye (G5)")
                        .type("Vampire")
                        .clan("Salubri")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.LAIBON)
                        .disciplines("abo aus obe FOR")
                        .scarce()
                        .trigger(CryptStateCheckTriggers.obaluayeClanLimitTrigger())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.HUNT, 1)));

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

        // Ogwon (201072): failing ally or younger vampire blockers burn 1 blood/life
                add(cards, CardBuilder.create("201072")
                        .name("Ogwon (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for OBF PRE SER")
                        .trigger(CryptActionTriggers.ogwonFailedBlockerBurnTrigger()));

        add(cards, CardBuilder.create("201073")
                        .name("Ohanna (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(2)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom"));
    }

    /**
     * Registers part 2 of CryptCardsNtoR (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201618")
                        .name("Okulos (G7)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(7)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani pot OBF")
                        .gameAction(VampireWave8AFactories.okulosDrawAbility()));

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

        // Olga Triminov (201075): Black Hand vampires can steal Olga as a D action costing 1 pool
                add(cards, CardBuilder.create("201075")
                        .name("Olga Triminov (G3)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("vic")
                        .providedGameAction(VampireWave10DFactories.olgaBlackHandStealAction()));

        // Oliver Thrace (201076): opposing vampires cannot S:CE; once/action burn [tha] card from hand for +1 bleed
                add(cards, CardBuilder.create("201076")
                        .name("Oliver Thrace (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(9)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("nec obf pot AUS DOM THA")
                        .combatEffect(VampireWave10DFactories.oliverForbidsOpposingSce())
                        .providedGameAction(VampireWave10DFactories.oliverBurnThaForBleed()));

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
                        .actionModifier(CryptInterceptModifiers.interceptOnActionKind(ActionKind.POLITICAL, 1)));

        // Omaya (201079): prevent 1 damage each combat
                add(cards, CardBuilder.create("201079")
                        .name("Omaya (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pro ANI AUS FOR")
                        .combatEffect(VampireWave12BFactories.preventOneDamageEachCombat("201079")));

        add(cards, CardBuilder.create("201080")
                        .name("Omer (G6)")
                        .type("Vampire")
                        .clan("Banu Haqim")
                        .capacity(5)
                        .group(6)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("obf CEL QUI")
                        .bloodCursed());

        add(cards, CardBuilder.create("201081")
                        .name("Omme Enberbenight (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("cel dom MYT OBT")
                        .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201081", "myt", false)));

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
                        .actionModifier(CryptBleedStealthModifiers.ondineBleedWithEdgeStealth()));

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
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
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
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithInPlayClans(1, "Toreador", "Ventrue")));

        add(cards, CardBuilder.create("201086")
                        .name("Otieno (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.LAIBON)
                        .disciplines("ani dom OBT POT"));

        // Owain Evans, The Wanderer (201087): during any Methuselah's unlock phase while ready, move 1 blood to a vampire they control
                add(cards, CardBuilder.create("201087")
                        .name("Owain Evans, The Wanderer (G3)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(8)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("cel pre AUS DOM FOR")
                        .providedGameAction(VampireWave10DFactories.owainAnyUnlockBlood()));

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

        add(cards, CardBuilder.create("201812")
                        .name("Padraic Conroy (G7)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(4)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("dom obf AUS")
                        .trigger(CryptCombatEffects.padraicBlockOlderCombatStartDiscardTrigger()));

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

        // Paolo Sardenzo (201092): +1 blood on wraith entering play; Giovanni +1 intercept
                add(cards, CardBuilder.create("201092")
                        .name("Paolo Sardenzo (G5)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom pro NEC POT THA")
                        .actionModifier(CryptInterceptModifiers.blockerClanInterceptDelta("Giovanni", 1, false))
                        .trigger(CryptStateCheckTriggers.paoloSardenzoWraithBloodTrigger()));

        add(cards, CardBuilder.create("201093")
                        .name("Papa Legba (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani chi for obt")
                        .gameAction(VampireAbilityFactories.burnBloodForBleed(
                                "201093", "Papa Legba", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        // Pariah (201094): master phase discard master or lock; no undirected actions except hunt; D enter combat with any minion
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
                        .actionModifier(CryptActionModifiers.pariahNoUndirectedExceptHunt())
                        .providedGameAction(VampireWave12DFactories.pariahMasterPhaseUpkeep())
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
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
                        .actionModifier(CryptActionModifiers.parijatWraithZombieBlockLibraryBurn()));

        // Parmenides (201095): on entering play, predator takes control until owner's next unlock phase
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
                        .trigger(CryptStateCheckTriggers.parmenidesEnterPlayControlTrigger())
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

        // Patrizia Giovanni, Collector of Secrets (201098): employ retainer from ash heap at +1 blood cost
                add(cards, CardBuilder.create("201098")
                        .name("Patrizia Giovanni, Collector of Secrets (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("nec qui tha")
                        .providedGameAction(VampireWave12EFactories.patriziaEmployAshRetainer()));

        add(cards, CardBuilder.create("201103")
                        .name("Paul \"Sixofswords29\" Moreton (G4)")
                        .type("Imbued")
                        .clan("Visionary")
                        .capacity(4)
                        .group(4)
                        .disciplines("def viz"));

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
                        .disciplines("obf pre AUS DOM THA"));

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
                        .disciplines("chi for pre"));

        add(cards, CardBuilder.create("201104")
                        .name("Paulo de Castille (G4)")
                        .type("Vampire")
                        .clan("Lasombra")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani dom pot"));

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
                        .providedGameAction(VampireWave9DFactories.pavloUnlockBloodTransfer()));

        add(cards, CardBuilder.create("201106")
                        .name("Pearl (G5)")
                        .type("Vampire")
                        .clan("Malkavian antitribu")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .disciplines("obf AUS"));

        // Pedrag Hasek (201107): cannot commit diablerie
                add(cards, CardBuilder.create("201107")
                        .name("Pedrag Hasek (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus val DOM FOR PRE")
                        .actionModifier(CryptActionModifiers.cannotPerformActionDefinition(
                                StandardGameActions.DIABLERIE, "This vampire cannot commit diablerie")));

        add(cards, CardBuilder.create("201108")
                        .name("Pedro Cortez (G4)")
                        .type("Imbued")
                        .clan("Avenger")
                        .capacity(4)
                        .group(4)
                        .disciplines("mar ven"));

        add(cards, CardBuilder.create("201109")
                        .name("Pentweret (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for obe OBF PRE SER")
                        .providedGameAction(VampireWave9DFactories.pentweretStealStrike()));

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
                        .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                                "201111", "Persia", 1, 1, UsageLimit.ONCE_PER_ACTION)));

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
                        .strength(2));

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
                        .bleed(2));

        add(cards, CardBuilder.create("201115")
                        .name("Peter \"Outback295\" Rophail (G4)")
                        .type("Imbued")
                        .clan("Redeemer")
                        .capacity(4)
                        .group(4)
                        .disciplines("red ven"));

        // Peter Blaine (201114): +1 bleed vs controller of ready Ventrue (VampireActionRules)
                add(cards, CardBuilder.create("201114")
                        .name("Peter Blaine (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus dom for")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Ventrue", 1)));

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

        // Petru Sipos (201117): D action steal 1 blood from a vampire in torpor
                add(cards, CardBuilder.create("201117")
                        .name("Petru Sipos (G2)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("ani for CHI SER")
                        .providedGameAction(VampireWave12BFactories.petruStealTorporBlood()));

        // Phaedyme (201118): Independent; +1 stealth bleeding Methuselah controlling ready Camarilla vampire; +1 strength
        add(cards, CardBuilder.create("201118")
                        .name("Phaedyme (G5)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(10)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre tha ANI CHI DEM FOR")
                        .strength(2)
                        .actionModifier(CryptBleedStealthModifiers.phaedymeBleedCamarillaStealth()));

        add(cards, CardBuilder.create("201119")
                        .name("Phagian (G4)")
                        .type("Vampire")
                        .clan("Harbinger of Skulls")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for AUS NEC THA"));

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
                                                && !subject.isContested()
                                                && !subject.isUsedInCombat("201681:dodge")
                                                && !game.view().player(subject.controllerId()).hand().isEmpty()))
                                .evaluate((game, av) -> av.subject().ifPresent(phaibun -> {
                                    phaibun.markUsedInCombat("201681:dodge");
                                    PlayerView ctrl = game.view().player(phaibun.controllerId());
                                    List<CardView> hand = ctrl.hand();
                                    if (!hand.isEmpty()) {
                                        CardView discarded = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                        discarded.set(Attributes.INDEX, ctrl.ashHeap().size());
                                        discarded.moveTo(Region.ASH_HEAP);
                                        ctrl.reconcile();
                                    }
                                }))));
    }

    /**
     * Registers part 3 of CryptCardsNtoR (60 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201120")
                        .name("Pherydima (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obt pot DOM MYT NEC"));

        // Philip van Vermeer IV (201121): plays cards requiring Ventrue as if Ventrue (CardRequirements)
                add(cards, CardBuilder.create("201121")
                        .name("Philip van Vermeer IV (G2)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.ANARCH)
                        .disciplines("dom pro AUS DEM OBF"));

        add(cards, CardBuilder.create("201122")
                        .name("Philippe de Marseilles (G5)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("dem pre AUS CEL")
                        .providedGameAction(VampireWave9CFactories.philippeRemoveForPool()));

        add(cards, CardBuilder.create("201123")
                        .name("Phillipe Rigaud (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("ani aus obt DOM OBF PRO")
                        .blackHand());

        add(cards, CardBuilder.create("201124")
                        .name("Pieter (G2)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("for tha OBF PRO"));

        // Pieter van Dorn (201125): D action: burn 1 blood from a ready Tremere
                add(cards, CardBuilder.create("201125")
                        .name("Pieter van Dorn (G3)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("dom pre tha")
                        .gameAction(VampireWave10DFactories.pieterBurnTremereBlood()));

        add(cards, CardBuilder.create("201126")
                        .name("Piotr Andreikov (G3)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(2)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("aus")
                        .blackHand());

        // Pochtli (201127): +1 stealth action move up to 2 library cards from ash heap to library and shuffle
                add(cards, CardBuilder.create("201127")
                        .name("Pochtli (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel dom NEC OBF POT")
                        .providedGameAction(VampireWave12CFactories.pochtliAshToLibrary()));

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

        // Porphyrion (201129): on entering play, search library for Treaty of Laibach (102018); +1 stealth
        add(cards, CardBuilder.create("201129")
                        .name("Porphyrion (G5)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(9)
                        .group(5)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("for CHI OBF PRE SER")
                        .stealth(1)
                        .trigger(CryptStateCheckTriggers.porphyrionEnterPlayTrigger())
                        .providedGameAction(VampireWave13FFactories.porphyrionSearchTreaty()));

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
                        .attributeEffect(VampireWave8DFactories.porphyryLocationBleedEffect()));

        // Portia (201131): +1 hunt stealth via VampireSpecialRules
                add(cards, CardBuilder.create("201131")
                        .name("Portia (G5)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pre pro")
                        .combatEffect(VampireWave9EFactories.portiaBlockedHuntDamage())
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.HUNT, 1)));

        add(cards, CardBuilder.create("201132")
                        .name("Prejudice (G4)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus dom nec")
                        .scarce());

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
                        .disciplines("aus nec DOM OBF THA"));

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

        // Pugfar (201136): Flight; burn 1 blood to give controlled Tremere antitribu a press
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
                        .providedGameAction(VampireWave12DFactories.pugfarGrantTremereAntiPress()));

        add(cards, CardBuilder.create("201813")
                        .name("Qadir al-Asmai (G7)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(7)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus pot CEL PRE")
                        .providedGameAction(GameActionDefinitionBuilder.create("201813:equip_weapon")
                                .name("Qadir al-Asmai: Equip Weapon from Hand (Once Per Game)")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || provider.optionalBoolean(Attributes.QADIR_EQUIP_USED, false)
                                            || subject == null || !subject.id().equals(provider.controllerId())
                                            || game.view().phase() != Phase.UNLOCK
                                            || !isActivePlayer().test(game, subject)) {
                                        return false;
                                    }
                                    return game.view().player(subject.id()).hand().stream()
                                            .anyMatch(c -> c.optionalCard()
                                                    .flatMap(Card::weaponDefinition)
                                                    .isPresent());
                                })
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(EntityType.CARD)
                                        .regions(Region.HAND)
                                        .candidates(av -> {
                                            UUID ctrlId = av.subject().map(View::id).orElse(null);
                                            if (ctrlId == null) {
                                                return List.of();
                                            }
                                            return av.game().views()
                                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                            && ctrlId.equals(v.controllerId())
                                                            && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(qadir ->
                                        actionView.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(weapon -> {
                                                    weapon.moveTo(Region.IN_PLAY);
                                                    qadir.attachView(weapon);
                                                    qadir.set(Attributes.QADIR_EQUIP_USED, true);
                                                    game.reconcile();
                                                })))));

        // Qadir ul-Ghani (201137): +1 stealth 1-blood action change clan to any other clan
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
                        .providedGameAction(VampireWave12DFactories.qadirChangeClan()));

        // Qawiyya el-Ghaduba (201138): once/minion phase burn 2 blood to unlock; Red List; +2 strength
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
                        .providedGameAction(VampireWave13FFactories.qawiyyaMinionPhaseUnlock()));

        // Queen Anne (201139): +1 additional bleed vs controller of ready Tremere (VampireActionRules)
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
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Tremere", 1)));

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
                        .bleed(2));

        // Quentin (201140): once/political action burn 1 blood to force a vampire to abstain
                add(cards, CardBuilder.create("201140")
                        .name("Quentin (G2)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(9)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("cel obt AUS DOM FOR")
                        .providedGameAction(VampireWave12EFactories.quentinForceAbstain()));

        // Quentin King III (ADV) (201142): MERGED unlock move 1 blood to ready older vampire; once/action burn 1 blood for +1 bleed
                add(cards, CardBuilder.create("201142")
                        .name("Quentin King III (G3 ADV)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(3)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pre AUS DEM OBF")
                        .advanced()
                        .providedGameAction(VampireWave10DFactories.quentinAdvMergedUnlockBlood())
                        .providedGameAction(VampireWave10DFactories.quentinAdvMergedBleed()));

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

        // Qufur am-Heru (201143): if burned from play, return from ash heap to uncontrolled in next influence phase
                add(cards, CardBuilder.create("201143")
                        .name("Qufur am-Heru (G2)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(7)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel tha OBF PRE SER")
                        .trigger(CryptCardHelpers.qufurBurnedEligibleTrigger())
                        .providedGameAction(VampireWave12DFactories.qufurReturnToUncontrolled()));

        // Quincy, The Trapper (201144): burn predator/prey ally with two +1 stealth D actions
                add(cards, CardBuilder.create("201144")
                        .name("Quincy, The Trapper (G3)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(4)
                        .group(3)
                        .sect(Sect.SABBAT)
                        .disciplines("dom myt obt")
                        .gameAction(VampireWave10GFactories.quincyTrapAllyAction()));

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

        add(cards, CardBuilder.create("201147")
                        .name("Rabbat, The Sewer Goddess (G4)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pot ANI FOR OBF")
                        .redList());

        // Rachel Brandywine (201148): end of discard phase shuffle discarded cards back into library; +1 bleed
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
                        .trigger(CryptCardPlayedTriggers.rachelDiscardPhaseTrackTrigger())
                        .providedGameAction(VampireWave10IFactories.rachelShuffleDiscarded()));

        // Radeyah (201149): D action enter combat with any Ministry controlled by another Methuselah
                add(cards, CardBuilder.create("201149")
                        .name("Radeyah (G2)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot pre CEL")
                        .providedGameAction(VampireAbilityFactories.enterCombatAction(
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
                        .disciplines("ani pre vic AUS DOM"));

        add(cards, CardBuilder.create("201151")
                        .name("Rafael de Corazon (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(11)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.INNER_CIRCLE)
                        .disciplines("AUS CEL DOM OBF PRE")
                        .bleed(3));

        // Rafaele Giovanni (201152): D action bleed your predator
                add(cards, CardBuilder.create("201152")
                        .name("Rafaele Giovanni (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("cel obf NEC")
                        .bleed(2)
                        .providedGameAction(VampireWave12CFactories.rafaeleBleedPredator()));

        // Raful al-Zarqa (201153): once/action burn 1 blood for +1 stealth; Scarce
                add(cards, CardBuilder.create("201153")
                        .name("Raful al-Zarqa (G2)")
                        .type("Vampire")
                        .clan("Nagaraja")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("dom nec obf AUS")
                        .scarce()
                        .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                                "201153", "Raful al-Zarqa", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201660")
                        .name("Ragnar Nordstrom (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(6)
                        .sect(Sect.ANARCH)
                        .disciplines("cel pot ANI FOR PRO")
                        .combatModifier(CryptCombatEffects.ragnarStrengthVsAllyOrYounger())
                        .costModifier(ctx -> {
                            if (ctx == null || ctx.payingMinion() == null || ctx.card() == null
                                    || !ctx.payingMinion().isInPlay() || ctx.payingMinion().isContested()
                                    || !"201660".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                                    || ctx.card().get(Disciplines.PROTEAN) == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            return ctx.baseBloodCost() + ctx.variableBloodCost() > 0
                                    ? CostModifier.CostDelta.blood(-1)
                                    : CostModifier.CostDelta.ZERO;
                        }));

        add(cards, CardBuilder.create("201154")
                        .name("Rain (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel chi dem pot pre AUS"));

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
                        .attributeEffect(VampireWave8BFactories.strengthBonusVsClan(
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

        // Ramona (ADV) (201159): unlock phase move 1 blood to ready controlled Gangrel; [MERGED] master phase move 1 blood to pool
                add(cards, CardBuilder.create("201159")
                        .name("Ramona (G2 ADV)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .advanced()
                        .providedGameAction(VampireWave12BFactories.ramonaAdvUnlockMoveBlood())
                        .providedGameAction(VampireWave12BFactories.ramonaAdvMergedMasterBloodToPool()));

        add(cards, CardBuilder.create("201158")
                        .name("Ramona (G2)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for pro")
                        .providedGameAction(GameActionDefinitionBuilder.create("201158:move_blood")
                                .name("Ramona: Move 1 Blood from a Controlled Ready Gangrel")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> game != null
                                        && provider != null
                                        && isReady().test(game, provider)
                                        && !provider.isContested()
                                        && subject instanceof PlayerView player
                                        && provider.controllerId().equals(player.id())
                                        && game.view().phase() == Phase.UNLOCK
                                        && player.id().equals(game.view().activePlayerId())
                                        && !provider.isUsedThisTurn("201158:move_blood")
                                        && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && !v.id().equals(provider.id())
                                                && isReady().test(game, v)
                                                && hasClan("Gangrel").test(game, v)
                                                && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                        .regions(Region.READY)
                                        .candidates(av -> av.provider()
                                                .map(provider -> av.game().views()
                                                        .filter(v -> v.isInPlay()
                                                                && !v.isContested()
                                                                && !v.id().equals(provider.id())
                                                                && isReady().test(av.game(), v)
                                                                && hasClan("Gangrel").test(av.game(), v)
                                                                && av.controllerId().equals(
                                                                        v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                                        .map(View::id)
                                                        .toList())
                                                .orElse(List.of()))
                                        .build())
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(ramona -> {
                                    UUID donorId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (donorId == null || !game.hasView(donorId)) {
                                        return;
                                    }
                                    View donor = game.getView(donorId);
                                    int donorBlood = donor.optionalInteger(Attributes.BLOOD, 0);
                                    if (donorBlood <= 0) {
                                        return;
                                    }
                                    donor.set(Attributes.BLOOD, donorBlood - 1);
                                    StandardGameActions.gainBloodCapped(ramona, 1);
                                    ramona.markUsedThisTurn("201158:move_blood");
                                }))));

        add(cards, CardBuilder.create("201160")
                        .name("Randall (G4)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(8)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_1)
                        .disciplines("ANI AUS FOR PRO"));

        add(cards, CardBuilder.create("201161")
                        .name("Randel, The Coward (G4)")
                        .type("Vampire")
                        .clan("Ventrue antitribu")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("dom for obt"));

        // Ranjan Rishi, Camarilla Scholar (201162): +1 bleed vs controller of ready Brujah (VampireActionRules)
                add(cards, CardBuilder.create("201162")
                        .name("Ranjan Rishi, Camarilla Scholar (G2)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("for DOM PRE")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Brujah", 1)));

        add(cards, CardBuilder.create("201163")
                        .name("Ransam, The Old Man (G4)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus dom CEL PRE"));

        add(cards, CardBuilder.create("201164")
                        .name("Raphael Catarari (G4)")
                        .type("Vampire")
                        .clan("Nosferatu antitribu")
                        .capacity(5)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot tha OBF PRE")
                        .bleed(2));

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
                        .attributeEffect(VampireWave9CFactories.rathmereStrengthEffect()));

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

        // Rebekah (201170): polling step discard [aus] card from hand for +2 votes (once/referendum); Blood cursed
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
                        .providedGameAction(VampireWave10DFactories.rebekahPollingDiscardAusForVotes()));

        // Rebekka, Chantry Elder of Munich (201171): +1 stealth on each action & +1 bleed vs controller of ready Malkavian (VampireActionRules)
                add(cards, CardBuilder.create("201171")
                        .name("Rebekka, Chantry Elder of Munich (G2)")
                        .type("Vampire")
                        .clan("Tremere")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.CAMARILLA)
                        .disciplines("pot AUS PRE THA")
                        .actionModifier(CryptBleedStealthModifiers.bleedVsTargetWithReadyClan("Malkavian", 1))
                        .actionModifier(CryptBleedStealthModifiers.flatStealth(1)));

        add(cards, CardBuilder.create("201172")
                        .name("Redbone McCray (G4)")
                        .type("Vampire")
                        .clan("Toreador antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("cel pro AUS PRE"));
    }

    /**
     * Registers part 4 of CryptCardsNtoR (58 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        // Reg Driscoll (201173): after successful equip, move equipment to any controlled ready minion
                add(cards, CardBuilder.create("201173")
                        .name("Reg Driscoll (G2)")
                        .type("Vampire")
                        .clan("Samedi")
                        .capacity(8)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus for pre OBF THN")
                        .bleed(2)
                        .trigger(CryptActionTriggers.regDriscollEquipMoveTrigger())
                        .providedGameAction(VampireWave12DFactories.regDriscollMoveEquipment()));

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
                        .providedGameAction(VampireWave8EFactories.reginaPayForLocation())
                        .costModifier(VampireWave8EFactories.reginaLocationCostModifier()));

        // Regina Giovanni (201175): allies and retainers cost Regina -1 blood or pool
                add(cards, CardBuilder.create("201175")
                        .name("Regina Giovanni, The Right Hand of Augustus (G2)")
                        .type("Vampire")
                        .clan("Giovanni")
                        .capacity(10)
                        .group(2)
                        .sect(Sect.INDEPENDENT)
                        .title(Title.VOTES_2)
                        .disciplines("aus for DOM NEC POT")
                        .costModifier(VampireWave12CFactories.reginaGiovanniAllyRetainerDiscount()));

        add(cards, CardBuilder.create("201176")
                        .name("Reginald Moore (G4)")
                        .type("Vampire")
                        .clan("Brujah")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("PRE"));

        // Reiner Stoschka (201177): master discipline cards treated as trifles while ready via VampireSpecialRules
                add(cards, CardBuilder.create("201177")
                        .name("Reiner Stoschka (G5)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(7)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("obf AUS DEM THA")
                        .masterDisciplineCardsAreTrifles());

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

        add(cards, CardBuilder.create("201181")
                        .name("Reverend Adams (G4 ADV)")
                        .type("Vampire")
                        .clan("Ventrue")
                        .capacity(4)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus PRE")
                        .advanced());

        add(cards, CardBuilder.create("201180")
                        .name("Reverend Adams (G4)")
                        .type("Vampire")
                        .clan("Caitiff")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("aus PRE"));

                add(cards, CardBuilder.create("201182")
                        .name("Reverend Blackwood (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(6)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("obf DOM THA")
                        .combatModifier(CryptCombatEffects.bloodSorceryStrikeDamageBonus(1)));

        add(cards, CardBuilder.create("201183")
                        .name("Reverend Djoser Jones (G4)")
                        .type("Vampire")
                        .clan("Ministry")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.INDEPENDENT)
                        .disciplines("pre ser"));

        // Rex, The Necronomist (201184): combat cards cost Rex +1 blood
                add(cards, CardBuilder.create("201184")
                        .name("Rex, The Necronomist (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(3)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("pot pro vic")
                        .costModifier(VampireWave12CFactories.rexCombatSurcharge()));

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
                        .actionModifier(CryptActionModifiers.cannotBeBlockedByAlliesOrCapacityAtMost(3))
                        .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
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
                        .trigger(CryptActionTriggers.recordBleedTargetPlayerTrigger(
                                "201649", "Richard de Worde", Attributes.RICHARD_BLEED_TARGET_PLAYER))
                        .providedGameAction(VampireWave8EFactories.richardPostBleedDiscard()));

        // Richard Tauber, Ayelea's Puppet (201186): -1 intercept vs Lasombra and Tzimisce
                add(cards, CardBuilder.create("201186")
                        .name("Richard Tauber, Ayelea's Puppet (G2)")
                        .type("Vampire")
                        .clan("Tremere antitribu")
                        .capacity(4)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("tha AUS")
                        .actionModifier(CryptInterceptModifiers.interceptVsClan(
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
                        .blackHand());

        // Rigby, Crusade Vanguard (201190): failed block vs Sabbat vampire moves 1 blood to predator's bishop
                add(cards, CardBuilder.create("201190")
                        .name("Rigby, Crusade Vanguard (G2)")
                        .type("Vampire")
                        .clan("Brujah antitribu")
                        .capacity(5)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("aus pot CEL PRE")
                        .trigger(CryptActionTriggers.rigbyFailedBlockTrigger()));

        // Righteous Endeavor (201191): +1 intercept vs infernal minions
                add(cards, CardBuilder.create("201191")
                        .name("Righteous Endeavor (G5)")
                        .type("Vampire")
                        .clan("Tzimisce")
                        .capacity(8)
                        .group(5)
                        .sect(Sect.SABBAT)
                        .title(Title.PRISCUS)
                        .disciplines("ANI AUS THA VIC")
                        .actionModifier(CryptInterceptModifiers.interceptVsInfernal(1))
                        .attributeEffect(VampireWave9CFactories.righteousEndeavorStrengthEffect()));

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
                        .disciplines("obf FOR POT VIS"));

        add(cards, CardBuilder.create("201195")
                        .name("Roderick Phillips March (G4)")
                        .type("Vampire")
                        .clan("Kiasyd")
                        .capacity(7)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .disciplines("cel obt tha DOM MYT"));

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
                        .costModifier(ctx -> ctx != null
                                && ctx.payingMinion() != null
                                && !ctx.payingMinion().isContested()
                                && "201732".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                                && ctx.card() != null
                                && ("Hecata".equals(ctx.card().get(Card.CLAN))
                                        || ctx.card().get(Disciplines.OBLIVION) != null)
                                ? CostModifier.CostDelta.blood(-1)
                                : CostModifier.CostDelta.ZERO)
                        .combatEffect(CombatEffectDefinition.builder("201732:maneuver_effect")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("201732:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .providedGameAction(GameActionDefinitionBuilder.create("201732:grant_maneuver")
                                .name("Roger de Camden: Discard [obl] for 1 Maneuver")
                                .use()
                                .assignable(CardRequirements.isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || provider.isContested()
                                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || subject == null || !provider.controllerId().equals(subject.id())) {
                                        return false;
                                    }
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    if (provider.optionalInteger(Attributes.ROGER_MANEUVER_ROUND, -1) == round) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (combat == null) {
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
                                    if (provider == null || playerId == null || combat == null) {
                                        return;
                                    }
                                    actionView.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                            .ifPresent(card -> card.moveTo(Region.ASH_HEAP));
                                    int round = game.view().optionalInteger(Attributes.ROUND, 0);
                                    provider.set(Attributes.ROGER_MANEUVER_ROUND, round);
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
                                    combat.reconcile();
                                    game.reconcile();
                                })));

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
                        .disciplines("ANI CEL FOR PRO"));

        // Rosa Martínez (201204): unlock phase if another ready controlled vampire is a Regent, +1 blood (via VampireSpecialRules); +1 bleed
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

        add(cards, CardBuilder.create("201650")
                        .name("Rose Abawi (G6)")
                        .type("Vampire")
                        .clan("Toreador")
                        .capacity(4)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("aus obf pre")
                        .attributeEffect(VampireWave8EFactories.roseMithrasBleedEffect()));

        add(cards, CardBuilder.create("201206")
                        .name("Rosemarie (G4)")
                        .type("Vampire")
                        .clan("Daughter of Cacophony")
                        .capacity(3)
                        .group(4)
                        .sect(Sect.CAMARILLA)
                        .disciplines("mel FOR"));

        add(cards, CardBuilder.create("201651")
                        .name("Rowena (G6)")
                        .type("Vampire")
                        .clan("Gangrel")
                        .capacity(7)
                        .group(6)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani pot FOR PRO")
                        .combatEffect(VampireWave8EFactories.rowenaCombatEffect()));

        add(cards, CardBuilder.create("201207")
                        .name("Roxanne, Rectrix of the 13th Floor (G1)")
                        .type("Vampire")
                        .clan("Malkavian")
                        .capacity(9)
                        .group(1)
                        .sect(Sect.CAMARILLA)
                        .title(Title.PRIMOGEN)
                        .disciplines("pot AUS DOM FOR OBF")
                        .gameAction(VampireWave8BFactories.roxanneRush()));

        add(cards, CardBuilder.create("201684")
                        .name("Roy (G7)")
                        .type("Vampire")
                        .clan("Ravnos")
                        .capacity(2)
                        .group(7)
                        .sect(Sect.ANARCH)
                        .disciplines("obf")
                        .combatModifier(CryptCombatEffects.royStrengthVsTitled()));

        // Royce (201208): -1 stealth when bleeding (VampireActionRules)
                add(cards, CardBuilder.create("201208")
                        .name("Royce (G2)")
                        .type("Vampire")
                        .clan("Pander")
                        .capacity(1)
                        .group(2)
                        .sect(Sect.SABBAT)
                        .disciplines("dom")
                        .actionModifier(CryptBleedStealthModifiers.stealthOnActionKind(ActionKind.BLEED, -1)));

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
                        .combatEffect(VampireWave9AFactories.optionalPressEachCombat("201519"))
                        .attributeEffect(VampireWave9DFactories.rurikLudmijlaBleedEffect()));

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
                        .actionModifier(CryptInterceptModifiers.rutorTzimisceInterceptPenalty()));

        // Ruxandra (201214): Ventrue -1 intercept
                add(cards, CardBuilder.create("201214")
                        .name("Ruxandra (G5)")
                        .type("Vampire")
                        .clan("Nosferatu")
                        .capacity(5)
                        .group(5)
                        .sect(Sect.CAMARILLA)
                        .disciplines("ani aus OBF")
                        .actionModifier(CryptInterceptModifiers.blockerClanInterceptDelta("Ventrue", -1, false))
                        .providedGameAction(VampireWave9CFactories.ruxandraMultiDiscard()));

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
                        .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("201216")
                        .name("Ryszard (G4)")
                        .type("Vampire")
                        .clan("Gangrel antitribu")
                        .capacity(6)
                        .group(4)
                        .sect(Sect.SABBAT)
                        .title(Title.BISHOP)
                        .disciplines("pre pro CEL OBF"));
    }
}
