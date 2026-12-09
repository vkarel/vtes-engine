package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave12AFactories;
import net.vekn.vtes.effects.VampireWave12BFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry shard 2 (parts 4-6) for standard Vampire crypt cards of Group 2.
 */
final class StandardCardsVampiresGroup2Part2 {

    private StandardCardsVampiresGroup2Part2() {
    }

    static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200791")
                .name("Korah (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ani AUS DEM OBF"));

        // Kostantin, Baro of the Caravan (200792): +1 stealth D action to steal an equipment
        add(cards, CardBuilder.create("200792")
                .name("Kostantin, Baro of the Caravan (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom ANI CHI FOR")
                .providedGameAction(VampireWave12AFactories.kostantinStealEquipment()));

        // Krassimir (200793): once/turn unlock & end blocked action; cannot use [cel] cards (VampireLifecycleRules)
        add(cards, CardBuilder.create("200793")
                .name("Krassimir (G2)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec pre POT TEM")
                .scarce()
                .providedGameAction(VampireWave12DFactories.krassimirEscapeBlock()));

        add(cards, CardBuilder.create("200796")
                .name("Kurt Strauss (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus tha DOM"));

        // Kyle Strathcona, Cardinal of Canada (200797): unlock phase move 1 blood to another controlled Sabbat vampire
        add(cards, CardBuilder.create("200797")
                .name("Kyle Strathcona, Cardinal of Canada (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("for AUS DOM POT PRE")
                .providedGameAction(VampireWave12AFactories.kyleUnlockMoveBlood()));

        add(cards, CardBuilder.create("200802")
                .name("Lachlan, Noddist (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Chicago")
                .disciplines("dom AUS CEL PRE"));

        add(cards, CardBuilder.create("200809")
                .name("Lalitha (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ser"));

        // Lambach (ADV) (200811): +1 stealth search library for Eye of Hazimel & equip free; [MERGED] optional POST_ACTION unlock after putting vampire in play
        add(cards, CardBuilder.create("200811")
                .name("Lambach (G2 ADV)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("pre ANI AUS DOM VIC")
                .advanced()
                .providedGameAction(VampireWave12DFactories.lambachAdvSearchEyeOfHazimel())
                .providedGameAction(VampireWave12DFactories.lambachAdvMergedPostActionUnlock()));

        // Lambach (200810): once/combat burn 1 blood for aggravated hand strikes this round (VampireCombatRules); +1 strength
        add(cards, CardBuilder.create("200810")
                .name("Lambach (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("pre ANI AUS DOM VIC")
                .strength(2)
                .providedGameAction(VampireWave12AFactories.lambachAggHandStrike()));

        add(cards, CardBuilder.create("200814")
                .name("Larry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem for pot SAN")
                .sterile()
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200814", "Larry", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200817")
                .name("Laurent de Valois (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani dom obf"));

        add(cards, CardBuilder.create("200823")
                .name("Lazverinus, Thrall of Lambach (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Houston")
                .disciplines("pro AUS DOM FOR POT")
                .strength(3));

        // Le Dinh Tho (200824): +1 stealth D discard 1 card from another Methuselah's hand; -1 stealth hunting (VampireActionRules)
        add(cards, CardBuilder.create("200824")
                .name("Le Dinh Tho (G2)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom NEC")
                .scarce()
                .providedGameAction(VampireWave12DFactories.leDinhThoDiscardHandCard()));

        // Leandro (200826): other Methuselah's unlock phase burn 1 pool or lose transfers next influence phase
        add(cards, CardBuilder.create("200826")
                .name("Leandro (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("cel dom AUS OBF PRE")
                .bleed(3)
                .providedGameAction(VampireWave12DFactories.leandroUnlockChoice()));

        // Lena Rowe (200830): cannot receive any title (VampireLifecycleRules)
        add(cards, CardBuilder.create("200830")
                .name("Lena Rowe (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus obf pre"));

        // Leon (200832): Gangrel antitribu get -1 intercept against Leon (VampireActionRules)
        add(cards, CardBuilder.create("200832")
                .name("Leon (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for"));

        // Lisette Vizquel (200842): +1 intercept during diablerie actions (VampireActionRules)
        add(cards, CardBuilder.create("200842")
                .name("Lisette Vizquel (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pro DOM POT"));

        // Lithrac (200843): +2 controller votes in Blood Hunt against Lithrac (VampireReferendumRules); +1 stealth entering combat (VampireActionRules)
        add(cards, CardBuilder.create("200843")
                .name("Lithrac (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for thn OBF"));

        // Little Tailor of Prague (200844): allies and retainers requiring Tzimisce or [vic] cost -1 blood or pool
        add(cards, CardBuilder.create("200844")
                .name("Little Tailor of Prague (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem ANI AUS VIC")
                .bleed(2)
                .costModifier(VampireWave12CFactories.littleTailorCostModifier()));

        add(cards, CardBuilder.create("200849")
                .name("Lolita (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pre"));

        add(cards, CardBuilder.create("200850")
                .name("Lolita Houston (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus VIC"));

        // Lucita (ADV) (200875): burn 2 blood during her action to cancel reaction by cap <= 5 vampire; [MERGED] Archbishop of Aragon
        add(cards, CardBuilder.create("200875")
                .name("Lucita (G2 ADV)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel pot DOM FOR OBT")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.ARCHBISHOP, "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                .attributeEffect(VampireWave8AFactories.mergedCityEffect(
                        "Aragon", "Lucita (ADV) [MERGED: Archbishop of Aragon]"))
                .providedGameAction(VampireWave12EFactories.lucitaAdvCancelReaction()));

        // Lucita (200874): younger Sabbat vampires get -1 intercept against Lucita (VampireActionRules)
        add(cards, CardBuilder.create("200874")
                .name("Lucita (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot DOM FOR OBT"));

        add(cards, CardBuilder.create("200883")
                .name("Luma, Stone Beauty (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot vis FOR")
                .slave("Tremere"));

        // Luther (200889): +1 bleed vs controller of a ready Pander (VampireActionRules)
        add(cards, CardBuilder.create("200889")
                .name("Luther (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for obt pro ANI"));

        // Lázár Dobrescu (200819): D action move 1 blood from prey's uncontrolled crypt card to own uncontrolled vampire
        add(cards, CardBuilder.create("200819")
                .name("L\u00e1z\u00e1r Dobrescu (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for")
                .providedGameAction(VampireWave12AFactories.lazarMoveUncontrolledBlood()));

        // Magdelena Schaefer (200898): strike cards requiring [tha] cost +1 blood
        add(cards, CardBuilder.create("200898")
                .name("Magdelena Schaefer (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(2)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("THA")
                .costModifier(VampireWave12CFactories.magdelenaThaStrikeSurcharge()));

        // Makarios, The Seducer (200899): D put seduction counter on prey's Ventrue/Brujah; burn as action; seduced cannot block (VampireActionRules)
        add(cards, CardBuilder.create("200899")
                .name("Makarios, The Seducer (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS PRE SER")
                .bleed(2)
                .providedGameAction(VampireWave12DFactories.makariosPutSeductionCounter())
                .providedGameAction(VampireWave12DFactories.makariosBurnSeductionCounter()));

        // Marcellus (200910): while ready, political actions cost Nosferatu +1 blood
        add(cards, CardBuilder.create("200910")
                .name("Marcellus (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Monaco")
                .disciplines("pro AUS CEL")
                .bleed(2)
                .costModifier(VampireWave12CFactories.marcellusNosferatuPoliticalSurcharge()));

        // March Halcyon (200911): no Blood Hunt if diablerized (VampireLifecycleRules)
        add(cards, CardBuilder.create("200911")
                .name("March Halcyon (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for"));

        // Marciana Giovanni, Investigator (200913): Independent; bleed costs +1 blood (VampireActionRules); lock to allow non-Sabbat vampire burn 1 blood for +1 intercept
        add(cards, CardBuilder.create("200913")
                .name("Marciana Giovanni, Investigator (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom")
                .providedGameAction(VampireWave12DFactories.marcianaGrantIntercept())
                .providedGameAction(VampireWave12DFactories.marcianaUseIntercept()));

        // Marconius (200914): [myt] cards cost -1 blood; +1 strength
        add(cards, CardBuilder.create("200914")
                .name("Marconius (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Strasbourg")
                .disciplines("pot DOM MYT OBT")
                .strength(2)
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200914", "myt", false)));

        // Marianna (200925): other Methuselahs controlling ready Giovanni burn 1 pool at unlock (VampireLifecycleRules); +1 strength vs Giovanni (VampireCombatRules)
        add(cards, CardBuilder.create("200925")
                .name("Marianna (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus nec DOM POT THA"));

        add(cards, CardBuilder.create("200932")
                .name("Mario Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pot"));

        // Mark (200936): +1 intercept attempting to block bleed actions (VampireActionRules); Sterile
        add(cards, CardBuilder.create("200936")
                .name("Mark (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("for obf pot SAN")
                .sterile());

        add(cards, CardBuilder.create("200940")
                .name("Marlene, The Infernalist (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem for tha AUS DOM"));

        // Mary the Black (200948): once/round burn 1 blood for aggravated hand strikes that round (VampireCombatRules); Infernal
        add(cards, CardBuilder.create("200948")
                .name("Mary the Black (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel obf pot DAI PRE")
                .infernal()
                .providedGameAction(VampireWave12AFactories.maryTheBlackAggHandStrike()));

        // Matteus, Flesh Sculptor (200960): burn +1 blood to play action cards requiring archbishop/cardinal (CardRequirements); burn 1 blood for +1 intercept vs archbishop/cardinal/regent political action
        add(cards, CardBuilder.create("200960")
                .name("Matteus, Flesh Sculptor (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("AUS CEL PRE VIC")
                .costModifier(VampireWave12EFactories.matteusArchbishopCardinalActionSurcharge())
                .providedGameAction(VampireWave12EFactories.matteusBurnBloodForIntercept()));

        // Matthias (200963): while ready, Baali and Ministries get -1 bleed against controller (VampireActionRules); Scarce; +1 intercept
        add(cards, CardBuilder.create("200963")
                .name("Matthias (G2)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec AUS FOR OBE")
                .scarce()
                .intercept(1));

        add(cards, CardBuilder.create("200965")
                .name("Max Lowell (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel obf"));

        // Melek (200969): once/combat Strike: dodge; blood cursed
        add(cards, CardBuilder.create("200969")
                .name("Melek (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pre OBF QUI")
                .bloodCursed()
                .combatEffect(VampireWave12AFactories.melekDodgeCombatEffect()));

        // Melisande (200972): round 1 optional limited additional strike
        add(cards, CardBuilder.create("200972")
                .name("Melisande (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("tha AUS CEL DOM PRE")
                .providedGameAction(VampireWave12AFactories.melisandeRound1AdditionalStrike()));

        add(cards, CardBuilder.create("200978")
                .name("Mercy, Knight Inquisitor (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel dom pre AUS"));

        // Meshenka (200980): [vic] cards cost -1 blood
        add(cards, CardBuilder.create("200980")
                .name("Meshenka (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ANI AUS VIC")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200980", "vic", false)));

        // Miller Delmardigan, Teacher of Bahari (200989): [cel] cards cost -1 blood; +1 strength
        add(cards, CardBuilder.create("200989")
                .name("Miller Delmardigan, Teacher of Bahari (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus pro CEL PRE")
                .strength(2)
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200989", "cel", false)));

        add(cards, CardBuilder.create("200994")
                .name("Mirembe Kabbada (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani PRO SER"));

        // Miriam Benyona (200995): rescuing from torpor costs -1 blood (VampireLifecycleRules); unlock phase move 1 blood to a ready vampire; Scarce
        add(cards, CardBuilder.create("200995")
                .name("Miriam Benyona (G2)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for obe AUS")
                .scarce()
                .providedGameAction(VampireWave12AFactories.miriamUnlockMoveBlood()));

        // Mitchell, The Headhunter (201000): rescuing Mitchell from torpor costs +1 blood (VampireLifecycleRules)
        add(cards, CardBuilder.create("201000")
                .name("Mitchell, The Headhunter (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt pot"));

        add(cards, CardBuilder.create("201004")
                .name("Monique (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus for pro"));

        // Muaziz, Archon of Ulugh Beg (201017): no Blood Hunt (VampireLifecycleRules); +1 stealth on each action (VampireActionRules)
        add(cards, CardBuilder.create("201017")
                .name("Muaziz, Archon of Ulugh Beg (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for THA"));

        // Murat (201022): combat cards requiring [ser] cost Ministries +1 blood when in combat with Murat
        add(cards, CardBuilder.create("201022")
                .name("Murat (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Istanbul")
                .disciplines("ser OBF POT")
                .costModifier(VampireWave12CFactories.muratSerpentisCombatSurcharge()));

        add(cards, CardBuilder.create("201024")
                .name("Muriel Foucade (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus DEM")
                .strength(2));

        add(cards, CardBuilder.create("201025")
                .name("Muse (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for mel")
                .intercept(-1));

        add(cards, CardBuilder.create("201027")
                .name("Mustafa Rahman (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(2)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom"));

        // Nakova, Advocate of Golconda (201034): if burned in combat, opposing minion takes 4 unpreventable damage (VampireLifecycleRules)
        add(cards, CardBuilder.create("201034")
                .name("Nakova, Advocate of Golconda (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pot FOR"));

        add(cards, CardBuilder.create("201037")
                .name("Natalia (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi dom for ANI")
                .bleed(2));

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

        add(cards, CardBuilder.create("201047")
                .name("Nepata (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pre ser"));

        // Nettie Hale (201051): +1 stealth employing retainers and recruiting allies (VampireActionRules); Sterile
        add(cards, CardBuilder.create("201051")
                .name("Nettie Hale (G2)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani cel pre pro spi")
                .sterile());

        add(cards, CardBuilder.create("201058")
                .name("Nigel the Shunned (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf ANI POT"));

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
                .providedGameAction(VampireWave12BFactories.nuMinionPhaseUnlock()));

        add(cards, CardBuilder.create("201071")
                .name("Obsidian (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot VIS"));

        add(cards, CardBuilder.create("201073")
                .name("Ohanna (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(2)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom"));

        add(cards, CardBuilder.create("201077")
                .name("Olivia (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("vic OBF POT"));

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

        add(cards, CardBuilder.create("201088")
                .name("Ox, Viceroy of the Hollows (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ANI OBF POT"));

        add(cards, CardBuilder.create("201090")
                .name("Panagos Levidis (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf"));
    }

    static void registerPart5(Map<String, Card> cards) {
        // Pariah (201094): master phase discard master or lock; no undirected actions except hunt (VampireActionRules); D enter combat with any minion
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
                .providedGameAction(VampireWave12DFactories.pariahMasterPhaseUpkeep())
                .providedGameAction(VampireAbilityFactories.enterCombatAction(
                        "201094", "Pariah: Enter Combat with Any Minion", 0, 0,
                        (actor, cand) -> !actor.id().equals(cand.id())
                                && isMinion().test(actor.game(), cand))));

        // Parmenides (201095): on entering play, predator takes control until owner's next unlock phase (VampireLifecycleRules)
        add(cards, CardBuilder.create("201095")
                .name("Parmenides (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("qui CEL")
                .bloodCursed()
                .strength(2));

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

        add(cards, CardBuilder.create("201101")
                .name("Paul DiCarlo, The Alpha (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot"));

        // Peter Blaine (201114): +1 bleed vs controller of ready Ventrue (VampireActionRules)
        add(cards, CardBuilder.create("201114")
                .name("Peter Blaine (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for"));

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

        // Philip van Vermeer IV (201121): plays cards requiring Ventrue as if Ventrue (CardRequirements)
        add(cards, CardBuilder.create("201121")
                .name("Philip van Vermeer IV (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("dom pro AUS DEM OBF"));

        add(cards, CardBuilder.create("201124")
                .name("Pieter (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for tha OBF PRO"));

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

        // Qufur am-Heru (201143): if burned from play (VampireLifecycleRules), return from ash heap to uncontrolled in next influence phase
        add(cards, CardBuilder.create("201143")
                .name("Qufur am-Heru (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel tha OBF PRE SER")
                .providedGameAction(VampireWave12DFactories.qufurReturnToUncontrolled()));

        add(cards, CardBuilder.create("201146")
                .name("Quira, The Bitch Queen (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt tha AUS OBF")
                .bleed(2));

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

        // Ranjan Rishi, Camarilla Scholar (201162): +1 bleed vs controller of ready Brujah (VampireActionRules)
        add(cards, CardBuilder.create("201162")
                .name("Ranjan Rishi, Camarilla Scholar (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for DOM PRE"));

        add(cards, CardBuilder.create("201169")
                .name("Raziya Samater (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot"));

        // Rebekka, Chantry Elder of Munich (201171): +1 stealth on each action & +1 bleed vs controller of ready Malkavian (VampireActionRules)
        add(cards, CardBuilder.create("201171")
                .name("Rebekka, Chantry Elder of Munich (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pot AUS PRE THA"));

        // Reg Driscoll (201173): after successful equip (VampireActionRules), move equipment to any controlled ready minion
        add(cards, CardBuilder.create("201173")
                .name("Reg Driscoll (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for pre OBF THN")
                .bleed(2)
                .providedGameAction(VampireWave12DFactories.regDriscollMoveEquipment()));

        add(cards, CardBuilder.create("201174")
                .name("Regilio, The Seeker of Akhenaten (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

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

        add(cards, CardBuilder.create("201178")
                .name("Remilliard, Devout Crusader (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre AUS"));

        // Reverend Blackwood (201182): damaging strikes requiring [tha] inflict +1 damage (VampireCombatRules)
        add(cards, CardBuilder.create("201182")
                .name("Reverend Blackwood (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf DOM THA"));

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

        // Richard Tauber, Ayelea's Puppet (201186): -1 intercept vs Lasombra and Tzimisce (VampireActionRules)
        add(cards, CardBuilder.create("201186")
                .name("Richard Tauber, Ayelea's Puppet (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("tha AUS"));

        add(cards, CardBuilder.create("201187")
                .name("Richter, The Templar of Du Mont (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pre CEL POT")
                .strength(2));

        // Rigby, Crusade Vanguard (201190): failed block vs Sabbat vampire moves 1 blood to predator's bishop (VampireActionRules)
        add(cards, CardBuilder.create("201190")
                .name("Rigby, Crusade Vanguard (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus pot CEL PRE"));

        // Royce (201208): -1 stealth when bleeding (VampireActionRules)
        add(cards, CardBuilder.create("201208")
                .name("Royce (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom"));

        add(cards, CardBuilder.create("201209")
                .name("Rudolfo Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("NEC"));

        add(cards, CardBuilder.create("201219")
                .name("Sadie (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pro"));

        add(cards, CardBuilder.create("201224")
                .name("Salbatore Bokkengro (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pro CHI"));

        // Salinger (201225): D action enter combat with a Lasombra or Tzimisce; +1 bleed
        add(cards, CardBuilder.create("201225")
                .name("Salinger (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Philadelphia")
                .disciplines("tha CEL POT PRE")
                .bleed(2)
                .providedGameAction(VampireAbilityFactories.enterCombatAction(
                        "201225", "Salinger: Enter Combat with a Lasombra or Tzimisce", 0, 0,
                        (actor, cand) -> isVampire().test(actor.game(), cand)
                                && (hasClan("Lasombra").test(actor.game(), cand)
                                        || hasClan("Tzimisce").test(actor.game(), cand)))));

        // Samantha (201228): hand strikes aggravated; +1 intercept against Lasombra (VampireActionRules)
        add(cards, CardBuilder.create("201228")
                .name("Samantha (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ani tha CEL OBF PRO")
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        // Samat Ramal-Ra, Archon (201229): no Blood Hunt (VampireLifecycleRules)
        add(cards, CardBuilder.create("201229")
                .name("Samat Ramal-Ra, Archon (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pre ser tha OBF"));

        add(cards, CardBuilder.create("201231")
                .name("Samson (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom"));

        // Saqqaf (201236): once/turn gain 1 pool after successful [ser] action (VampireActionRules)
        add(cards, CardBuilder.create("201236")
                .name("Saqqaf, Keeper of the Grand Temple of Set (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel for OBF PRE SER"));

        // Sarah Brando (201237): -1 stealth on actions directed at controller of ready bishop or archbishop (VampireActionRules)
        add(cards, CardBuilder.create("201237")
                .name("Sarah Brando (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("CEL"));

        // Sargon (201240): controller gains the Edge after successful action (VampireActionRules); Infernal; +1 strength
        add(cards, CardBuilder.create("201240")
                .name("Sargon (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dai obf pre")
                .infernal()
                .strength(2));

        add(cards, CardBuilder.create("201241")
                .name("Sarisha Veliku (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi dom ANI FOR"));

        // Sarrasine (ADV) (201243): [MERGED] unlock phase put 1 corruption counter on prey's minion
        add(cards, CardBuilder.create("201243")
                .name("Sarrasine (G2 ADV)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Sydney")
                .disciplines("aus nec OBF PRE SER")
                .advanced()
                .providedGameAction(VampireWave12DFactories.sarrasineAdvMergedCorruption()));

        // Sarrasine (201242): master phase burn the Edge for +1 master phase action
        add(cards, CardBuilder.create("201242")
                .name("Sarrasine (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus nec ser OBF PRE")
                .providedGameAction(VampireWave12BFactories.sarrasineBurnEdgeMasterAction()));

        // Sascha Vykos (ADV) (201245): draw 1 card after another Methuselah plays a master; [MERGED] Sabbat Cardinal (CardRequirements/VampireReferendumRules)
        add(cards, CardBuilder.create("201245")
                .name("Sascha Vykos, The Angel of Caine (G2 ADV)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Washington")
                .disciplines("ani dom AUS THA VIC")
                .advanced()
                .providedGameAction(VampireWave12DFactories.saschaAdvDrawAfterMaster()));

        // Sascha Vykos (201244): once/turn after opposing vampire in combat goes to torpor (VampireCombatRules), +2 hand size until EOT
        add(cards, CardBuilder.create("201244")
                .name("Sascha Vykos, The Angel of Caine (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ani dom AUS THA VIC")
                .providedGameAction(VampireWave12DFactories.saschaTorporHandSize()));

        add(cards, CardBuilder.create("201246")
                .name("Sasha Miklos (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi"));

        add(cards, CardBuilder.create("201249")
                .name("Saxum, Master of Slaves (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre FOR VIS")
                .slave("Tremere"));

        // Sela (ADV) (201260): +1 stealth during actions directed at controller of a ready bishop (VampireActionRules)
        add(cards, CardBuilder.create("201260")
                .name("Sela (G2 ADV)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Rome")
                .disciplines("cel obt POT PRE")
                .advanced());

        // Sela (201259): after becoming an archbishop, each ready bishop controlled by prey burns 1 blood (VampireLifecycleRules)
        add(cards, CardBuilder.create("201259")
                .name("Sela (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel obt POT PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201264")
                .name("Sennuwy, The Promoter (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi for"));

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

        add(cards, CardBuilder.create("201280")
                .name("Sheila Mezarin (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel for AUS PRE")
                .bleed(2));

        // Sigrid Bekker (201286): +1 bleed vs controller of ready Nosferatu (VampireActionRules)
        add(cards, CardBuilder.create("201286")
                .name("Sigrid Bekker (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre AUS"));

        // Silvia Giovanni (201288): 1 optional press each combat; +1 strength
        add(cards, CardBuilder.create("201288")
                .name("Silvia Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for vic ANI DOM NEC POT")
                .strength(2)
                .combatEffect(VampireWave12BFactories.silviaPressCombatEffect()));

        add(cards, CardBuilder.create("201290")
                .name("Sir Marriot D'Urban (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus obf ser PRE"));

        add(cards, CardBuilder.create("201309")
                .name("Spider-Killer (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus cel ANI CHI FOR OBF")
                .stealth(1));

        // Spiridonas (201310): once/turn burn X+2 blood for +X bleed on current action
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
                .providedGameAction(VampireWave12CFactories.spiridonasBurnForBleed()));

        // Spleen, Georgio Gutterpunk (201311): if blocked by an older vampire, burns 1 blood before block resolution (VampireActionRules)
        add(cards, CardBuilder.create("201311")
                .name("Spleen, Georgio Gutterpunk (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi"));

        // Stanislava (201312): retainers on opposing combatant lose abilities (VampireCombatRules); allies cannot block her (VampireActionRules)
        add(cards, CardBuilder.create("201312")
                .name("Stanislava (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("ANI CEL DOM FOR PRO")
                .bleed(3));

        add(cards, CardBuilder.create("201314")
                .name("Stefano Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pot pre DOM")
                .gameAction(VampireAbilityFactories.burnBloodForVote(
                        "201314", "Stefano Giovanni", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        // Stravinsky (201319): +1 additional bleed vs controller of a younger ready Tzimisce (VampireActionRules)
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
                .bleed(2));

        // Suhailah (201322): +1 stealth on each action if prey controls a ready prince or justicar (VampireActionRules)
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
                .bleed(2));

        // Sutekh, The Dark God (201327): +1 pool after any successful mummy ally recruit (VampireActionRules); unlock phase move 1 blood between Sutekh & another Ministry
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
                .providedGameAction(VampireWave12DFactories.sutekhUnlockMoveBlood()));

        // Synesios (201331): burn 1 pool after playing an OOT master for +1 master action next turn; cannot use [cel] cards (VampireLifecycleRules)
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
                .providedGameAction(VampireWave12CFactories.synesiosOotBonusMasterAction()));
    }

    static void registerPart6(Map<String, Card> cards) {
        // Talley, The Hound (201337): +1 intercept during actions directed at another controlled minion (VampireActionRules)
        add(cards, CardBuilder.create("201337")
                .name("Talley, The Hound (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom OBT POT"));

        add(cards, CardBuilder.create("201340")
                .name("Tansu Bekir (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel OBF")
                .bloodCursed());

        // Tariq, The Silent (ADV) (201345): -4 capacity while controlled unless MERGED; ranged strike steal 1 blood/life; [MERGED] Independent (CardRequirements)
        add(cards, CardBuilder.create("201345")
                .name("Tariq, The Silent (G2 ADV)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel AUS FOR OBF QUI")
                .advanced()
                .blackHand()
                .redList()
                .attributeEffect(VampireWave12EFactories.tariqCapacityReduction(true))
                .combatEffect(VampireWave12EFactories.tariqAdvRangedStealStrike()));

        // Tariq, The Silent (201344): -4 capacity while controlled; D enter combat with a vampire; no blood hunts (VampireLifecycleRules)
        add(cards, CardBuilder.create("201344")
                .name("Tariq, The Silent (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel AUS FOR OBF QUI")
                .attributeEffect(VampireWave12EFactories.tariqCapacityReduction(false))
                .providedGameAction(VampireAbilityFactories.enterCombatAction(
                        "201344", "Tariq: Enter Combat with a Vampire", 0, 0,
                        (actor, cand) -> !actor.id().equals(cand.id())
                                && isVampire().test(actor.game(), cand))));

        // Tegyrius, Vizier (ADV) (201353): Camarilla Banu Haqim burn 1 blood for +1 vote in polling; [MERGED] Banu Haqim Justicar (CardRequirements/VampireReferendumRules)
        add(cards, CardBuilder.create("201353")
                .name("Tegyrius, Vizier (G2 ADV)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL FOR PRE QUI")
                .bloodCursed()
                .advanced()
                .providedGameAction(VampireWave12EFactories.tegyriusAdvCamarillaBanuVote()));

        // Tegyrius, Vizier (201352): any Banu Haqim +1 stealth action put 1 allegiance counter -> Camarilla (CardRequirements)
        add(cards, CardBuilder.create("201352")
                .name("Tegyrius, Vizier (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS CEL FOR QUI")
                .bloodCursed()
                .strength(2)
                .providedGameAction(VampireWave12EFactories.tegyriusPutAllegianceCounter()));

        // Tereza Rostas (201355): D action (2 blood): steal the Edge
        add(cards, CardBuilder.create("201355")
                .name("Tereza Rostas (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus pot CHI FOR")
                .providedGameAction(VampireWave12CFactories.terezaStealEdge()));

        add(cards, CardBuilder.create("201357")
                .name("Terrence (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus vic"));

        // Terry (201359): once/combat burn 1 blood for a press
        add(cards, CardBuilder.create("201359")
                .name("Terry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom san POT")
                .sterile()
                .providedGameAction(VampireWave12DFactories.terryCombatPress()));

        // The Baron (200167): unlock phase look at hand of each Methuselah controlling a ready Giovanni
        add(cards, CardBuilder.create("200167")
                .name("The Baron (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom FOR NEC OBF THN")
                .bleed(2)
                .providedGameAction(VampireWave12EFactories.theBaronLookAtGiovanniHands()));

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

        add(cards, CardBuilder.create("201360")
                .name("Thelonius (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom tha"));

        // Theo Bell (ADV) (201363): if Gehenna in play, Justicar/Inner Circle +1 stealth political action to burn Theo
        add(cards, CardBuilder.create("201363")
                .name("Theo Bell (G2 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom CEL POT PRE")
                .advanced()
                .strength(2)
                .providedGameAction(VampireWave12EFactories.theoBellAdvGehennaBurnReferendum()));

        // Theo Bell (201362): D action enter combat with any ready minion controlled by another Methuselah; no Blood Hunt while controlling a ready prince or justicar (VampireLifecycleRules)
        add(cards, CardBuilder.create("201362")
                .name("Theo Bell (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom pre POT")
                .providedGameAction(VampireAbilityFactories.enterCombatAction(
                        "201362", "Theo Bell: Enter Combat with Any Ready Minion", 0, 0,
                        (actor, cand) -> !actor.controllerId().equals(cand.controllerId())
                                && isMinion().test(actor.game(), cand))));

        // Theron (201364): D put 1 derangement counter on vampire; counters >= capacity -> Malkavian antitribu (CardRequirements)
        add(cards, CardBuilder.create("201364")
                .name("Theron (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for obt AUS DEM OBF")
                .providedGameAction(VampireWave12EFactories.theronPutDerangementCounter()));

        add(cards, CardBuilder.create("201365")
                .name("Thetmes, Caliph of Alamut (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom pot CEL OBF QUI")
                .bloodCursed()
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        // Thomas Steed, The Angry (201367): +1 stealth action search library for melee weapon to hand
        add(cards, CardBuilder.create("201367")
                .name("Thomas Steed, The Angry (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus val")
                .providedGameAction(VampireWave12CFactories.thomasSteedSearchMeleeWeapon()));

        // Tom (201378): cards requiring [san] cost +1 blood
        add(cards, CardBuilder.create("201378")
                .name("Tom (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pot san")
                .sterile()
                .costModifier(VampireWave12DFactories.tomSanguinusSurcharge()));

        add(cards, CardBuilder.create("201380")
                .name("Tommy (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani pot"));

        // Tori Longwood (201383): lock after controller's minion phase if she did not act this turn (VampireActionRules/VampireLifecycleRules)
        add(cards, CardBuilder.create("201383")
                .name("Tori Longwood (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(4)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("cel pot pre pro"));

        add(cards, CardBuilder.create("201389")
                .name("Truman (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom pot FOR SAN")
                .sterile());

        add(cards, CardBuilder.create("201391")
                .name("Tsigane (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus chi")
                .banned());

        // Ublo-Satha (201400): prevent 1 damage each combat; Brujah get +1 bleed vs controller (VampireActionRules); Flight
        add(cards, CardBuilder.create("201400")
                .name("Ublo-Satha (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel FOR POT VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .slave("Tremere")
                .combatEffect(VampireWave12BFactories.preventOneDamageEachCombat("201400")));

        // Unre, Keeper of Golgotha (201412): +1 trap counter when opposing minion burned in combat (VampireLifecycleRules); +1 intercept per trap counter (VampireActionRules)
        add(cards, CardBuilder.create("201412")
                .name("Unre, Keeper of Golgotha (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom ser thn AUS FOR NEC")
                .bleed(2));

        // Ur-Shulgi, The Shepherd (201413): unlock phase search library for Tajdid to hand
        add(cards, CardBuilder.create("201413")
                .name("Ur-Shulgi, The Shepherd (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(11)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus CEL DOM OBF QUI THA")
                .bloodCursed()
                .bleed(2)
                .providedGameAction(VampireWave12CFactories.urShulgiSearchTajdid()));

        // Vaclav Petalengro (201420): +1 intercept against Gangrel (VampireActionRules)
        add(cards, CardBuilder.create("201420")
                .name("Vaclav Petalengro (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot ANI CHI"));

        add(cards, CardBuilder.create("201425")
                .name("Vanessa (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus pre DOM FOR"));

        // Vasantasena (201427): +1 stealth bleeding a Methuselah controlling no ready titled vampire (VampireActionRules)
        add(cards, CardBuilder.create("201427")
                .name("Vasantasena (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom pot AUS DEM OBF")
                .bleed(2));

        // Vasilis, The Traitor of Don Cruez (201428): while ready, all Giovanni get +1 bleed vs controller of ready Brujah (VampireActionRules)
        add(cards, CardBuilder.create("201428")
                .name("Vasilis, The Traitor of Don Cruez (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        add(cards, CardBuilder.create("201432")
                .name("Vedel Esbreno (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi for"));

        // Victor Gerard (201439): Anarch; plays cards requiring Camarilla (and while Baron, Prince) (CardRequirements)
        add(cards, CardBuilder.create("201439")
                .name("Victor Gerard (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("cel dom for obf AUS PRE"));

        add(cards, CardBuilder.create("201441")
                .name("Victor Revell, Loyalist (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dem pre CEL"));

        add(cards, CardBuilder.create("201442")
                .name("Victor Tolliver (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot CEL"));

        // Victoria (201443): master phase burn the Edge to gain 2 pool
        add(cards, CardBuilder.create("201443")
                .name("Victoria (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS")
                .providedGameAction(VampireWave12BFactories.victoriaBurnEdgeGainPool()));

        // Victoria Ash (201444): +1 stealth D action to lock a younger ready vampire
        add(cards, CardBuilder.create("201444")
                .name("Victoria Ash (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel dom PRE")
                .providedGameAction(VampireWave12BFactories.victoriaAshLockYoungerVampire()));

        // Vincent Day, Paladin and Paragon (201448): burning The Edge for a vote grants +1 additional vote (ReferendumView)
        add(cards, CardBuilder.create("201448")
                .name("Vincent Day, Paladin and Paragon (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for pot tha"));

        // Violet Tremain (201449): hand strike inflicting >= 2 damage to opposing vampire gives -1 capacity at end of combat (VampireCombatRules)
        add(cards, CardBuilder.create("201449")
                .name("Violet Tremain (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom pre tha vic"));

        // Virgil (201451): D steal a retainer; +1 stealth steal all life from attached retainer as blood
        add(cards, CardBuilder.create("201451")
                .name("Virgil (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel AUS DEM OBF")
                .providedGameAction(VampireWave12EFactories.virgilStealRetainer())
                .providedGameAction(VampireWave12EFactories.virgilDrainRetainer()));

        add(cards, CardBuilder.create("201455")
                .name("Vittorio Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for nec pot"));

        // Volker, The Puppet Prince (201458): cannot attempt to block primogen (VampireActionRules)
        add(cards, CardBuilder.create("201458")
                .name("Volker, The Puppet Prince (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Frankfurt")
                .disciplines("pot CEL"));

        // Vulture (201460): once/turn optional POST_ACTION unlock for controlled Anarch after equipping a vehicle from hand
        add(cards, CardBuilder.create("201460")
                .name("Vulture (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("for pre ANI POT PRO")
                .providedGameAction(VampireWave12EFactories.vulturePostEquipVehicleUnlock()));

        // Watenda (201464): once/combat cancel opposing combat card by burning blood equal to its blood/pool cost
        add(cards, CardBuilder.create("201464")
                .name("Watenda (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("obf")
                .providedGameAction(VampireWave12EFactories.watendaCancelCombatCard()));

        add(cards, CardBuilder.create("201466")
                .name("Wendy Wade (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus"));

        // Wilhelm Waldburg (201468): if title is contested, contesting cost is +1 blood for other vampires (VampireLifecycleRules)
        add(cards, CardBuilder.create("201468")
                .name("Wilhelm Waldburg (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Berlin")
                .disciplines("aus cel DOM FOR PRE"));

        // Wolf Valentine (201473): 1 optional press to continue combat vs Tremere
        add(cards, CardBuilder.create("201473")
                .name("Wolf Valentine (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for VAL")
                .providedGameAction(VampireWave12CFactories.wolfValentineTremerePress()));

        add(cards, CardBuilder.create("201475")
                .name("Wren (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pro"));

        // Yong-Sun, Harmonist (ADV) (201489): +X bleed where X = vampires in target Methuselah's ash heap (VampireActionRules)
        add(cards, CardBuilder.create("201489")
                .name("Yong-Sun, Harmonist (G2 ADV)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("aus ANI OBF POT THA")
                .advanced());

        // Yong-Sun, Harmonist (201488): D action burn top card of prey's crypt
        add(cards, CardBuilder.create("201488")
                .name("Yong-Sun, Harmonist (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("aus ANI OBF POT THA")
                .providedGameAction(VampireWave12CFactories.yongSunBurnPreyCrypt()));

        add(cards, CardBuilder.create("201490")
                .name("Yorik (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem obf"));

        // Yusuf, Scribe of Alamut (201495): after successful equip of Banu Haqim equipment (VampireActionRules), unlock during discard phase
        add(cards, CardBuilder.create("201495")
                .name("Yusuf, Scribe of Alamut (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus obf qui CEL")
                .bloodCursed()
                .providedGameAction(VampireWave12CFactories.yusufDiscardUnlock()));

        add(cards, CardBuilder.create("201497")
                .name("Zachary (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pre CEL OBF PRO"));

        // Zahir, Hand of the Silsila (201500): +1 stealth action search library for a contract card to hand
        add(cards, CardBuilder.create("201500")
                .name("Zahir, Hand of the Silsila (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("qui tha CEL OBF")
                .bloodCursed()
                .providedGameAction(VampireWave12CFactories.zahirSearchContract()));

        // Zöe (201509): does not get +1 stealth when hunting (VampireActionRules)
        add(cards, CardBuilder.create("201509")
                .name("Z\u00f6e (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS"));
    }


    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
