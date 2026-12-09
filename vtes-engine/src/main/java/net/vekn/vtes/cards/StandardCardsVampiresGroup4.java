package net.vekn.vtes.cards;

import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave13AFactories;
import net.vekn.vtes.effects.VampireWave13BFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActivePoliticalReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Registry helper for standard Vampire crypt cards of Group 4.
 */
final class StandardCardsVampiresGroup4 {

    private StandardCardsVampiresGroup4() {
    }

    static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200002")
                .name("Aaron Bathurst (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for obf pot"));

        add(cards, CardBuilder.create("200006")
                .name("Abebe (G4)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec obf thn"));

        // Abiku (200008): +1 stealth when hunting (VampireActionRules)
        add(cards, CardBuilder.create("200008")
                .name("Abiku (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel obt AUS POT"));

        add(cards, CardBuilder.create("200009")
                .name("Abu Nuwasi (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(3)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel for"));

        // Adana de Sforza (200011): combat cards cost Adana -1 blood
        add(cards, CardBuilder.create("200011")
                .name("Adana de Sforza (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(11)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("aus CEL OBF POT PRE PRO")
                .bleed(3)
                .costModifier(VampireWave13AFactories.adanaCombatDiscount()));

        // Adhiambo (200013): +1 stealth equipping weapon from hand or entering combat (VampireActionRules)
        add(cards, CardBuilder.create("200013")
                .name("Adhiambo (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pot ANI VIC"));

        add(cards, CardBuilder.create("200018")
                .name("Afifa, The Herald (G4)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("dom"));

        add(cards, CardBuilder.create("200023")
                .name("Agru Kabera (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel nec pre FOR")
                .bleed(2));

        add(cards, CardBuilder.create("200026")
                .name("Aimee Laroux (G4)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(2)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre"));

        add(cards, CardBuilder.create("200032")
                .name("Aiyana, The Wolfcatcher (G4)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pre spi")
                .sterile());

        add(cards, CardBuilder.create("200034")
                .name("Aksinya Daclau (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel tha ANI FOR PRE PRO"));

        add(cards, CardBuilder.create("200037")
                .name("Al-Muntaquim, The Avenger (G4)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pre FOR POT TEM")
                .scarce());

        // Alessandro Garcia (200046): +1 strength in combat with a Lasombra
        add(cards, CardBuilder.create("200046")
                .name("Alessandro Garcia (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot pre pro")
                .attributeEffect(VampireWave13AFactories.conditionalOpponentClanStrength(
                        "Alessandro Garcia", "Lasombra")));

        // Alexis Sorokin (200050): once/combat dodge; D steal equipment; +1 bleed vs ready Toreador (VampireActionRules)
        add(cards, CardBuilder.create("200050")
                .name("Alexis Sorokin (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for CEL CHI OBF PRO")
                .redList()
                .providedGameAction(VampireWave13AFactories.alexisSorokinDodge())
                .providedGameAction(VampireWave13AFactories.alexisSorokinStealEquipment()));

        add(cards, CardBuilder.create("200054")
                .name("Alicia Barrows (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Mexico City")
                .disciplines("AUS DEM OBF POT PRE"));

        add(cards, CardBuilder.create("201575")
                .name("Alicia Cortez (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Tampa")
                .disciplines("CEL DOM OBT"));

        add(cards, CardBuilder.create("200059")
                .name("Almodo Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pot"));

        // Amaravati (200065): polling burn 2 blood to give each ready Banu Haqim you control +1 vote
        add(cards, CardBuilder.create("200065")
                .name("Amaravati (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi DOM OBF QUI")
                .bloodCursed()
                .providedGameAction(VampireWave13AFactories.amaravatiBanuHaqimVotes()));

        add(cards, CardBuilder.create("200066")
                .name("Amavi (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(8)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pre pro ABO ANI FOR")
                .bleed(2));

        // Amenophobis (200073): +1 bleed vs Edge holder; draw 1 card & discard down after any successful [ser] action
        add(cards, CardBuilder.create("200073")
                .name("Amenophobis (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom pre OBF SER")
                .providedGameAction(VampireWave13AFactories.amenophobisSerpentisDraw()));

        add(cards, CardBuilder.create("200085")
                .name("Andrew Emory (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus dom pot OBT"));

        add(cards, CardBuilder.create("200086")
                .name("Andrew Stuart (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DOM THA"));

        // Andy (200087): older opposing vampire gets 1 optional press each combat
        add(cards, CardBuilder.create("200087")
                .name("Andy (G4)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("for")
                .providedGameAction(VampireWave13AFactories.andyOlderOpponentPress()));

        add(cards, CardBuilder.create("200099")
                .name("Ankh-sen-Sutekh (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf PRE SER")
                .bleed(2));

        // Antara (200108): Independent; +1 intercept vs Sabbat (VampireActionRules); burns 1 blood after any Gehenna event (VampireLifecycleRules)
        add(cards, CardBuilder.create("200108")
                .name("Antara (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus obf pre CEL FOR QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200109")
                .name("Antoine, The Lost (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel dem OBF"));

        // Antoinette Dubois (200111): Toreador & Toreador antitribu cannot block Antoinette (VampireActionRules)
        add(cards, CardBuilder.create("200111")
                .name("Antoinette Dubois (G4)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for mel PRE")
                .intercept(-1));

        add(cards, CardBuilder.create("200116")
                .name("Antonio d'Erlette (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom for pot THA"));

        // Antón de Concepción (200114): 1 optional maneuver during first round of combat
        add(cards, CardBuilder.create("200114")
                .name("Ant\u00f3n de Concepci\u00f3n (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Chicago")
                .disciplines("aus ANI DOM OBT POT")
                .providedGameAction(VampireWave13AFactories.antonRound1Maneuver()));

        add(cards, CardBuilder.create("200122")
                .name("Apache Jones (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus for obf DEM"));

        add(cards, CardBuilder.create("200129")
                .name("Aredhel (G4)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus FOR VAL")
                .blackHand());

        // Aren, Priest of Eshu (200130): +1 stealth political (VampireActionRules); opposing voters burn 1 blood (VampireReferendumRules)
        add(cards, CardBuilder.create("200130")
                .name("Aren, Priest of Eshu (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani obf POT PRE"));

        // Armin Brenner (200138): +1 pool after a referendum called by Armin passes (VampireReferendumRules)
        add(cards, CardBuilder.create("200138")
                .name("Armin Brenner (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Washington")
                .disciplines("ani obf CEL FOR POT PRE"));

        // Arriette Sylla (200141): -1 bleed if she has no Orun attached (VampireActionRules)
        add(cards, CardBuilder.create("200141")
                .name("Arriette Sylla (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(3)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("POT"));

        // Assad Salhoum (200147): gains 1 blood on successful block before combat begins (VampireActionRules)
        add(cards, CardBuilder.create("200147")
                .name("Assad Salhoum (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dem dom obf"));

        add(cards, CardBuilder.create("200151")
                .name("Axel Von Anders (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pot PRE"));

        // Ayo Igoli (200153): +1 vote per ready titled vampire you control (VampireReferendumRules); discard phase move 2 blood to uncontrolled Laibon
        add(cards, CardBuilder.create("200153")
                .name("Ayo Igoli (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obf tha AUS CEL FOR PRE")
                .providedGameAction(VampireWave13AFactories.ayoDiscardMoveBlood()));

        // Azaneal (200154): actions to put vampires in play cost -1 blood or pool
        add(cards, CardBuilder.create("200154")
                .name("Azaneal (G4)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre tha DAI OBF OBT")
                .infernal()
                .costModifier(VampireWave13AFactories.azanealPutVampireDiscount()));

        add(cards, CardBuilder.create("200158")
                .name("Babalawo Alafin (G4)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani AUS FOR NEC"));

        add(cards, CardBuilder.create("200164")
                .name("Baldesar Rossellini (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for nec DOM POT")
                .strength(2));

        // Baron Dieudonne (200168): minion phase burn 1 blood to unlock after successful action
        add(cards, CardBuilder.create("200168")
                .name("Baron Dieudonne (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Brussels")
                .disciplines("ANI OBF POT PRO")
                .providedGameAction(VampireWave13AFactories.baronDieudonneUnlock()));

        add(cards, CardBuilder.create("200175")
                .name("Basir (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(1)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("qui")
                .bloodCursed());

        // Batsheva (ADV) (200177): +1 strength vs Malkavian; [MERGED] +1 strength (+ bonus vs Malkavian/Tzimisce)
        add(cards, CardBuilder.create("200177")
                .name("Batsheva (G4 ADV)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obt pot ANI PRE")
                .advanced()
                .attributeEffect(VampireWave13AFactories.batshevaAdvStrength()));

        // Batsheva (200176): +1 strength in combat with a Tzimisce
        add(cards, CardBuilder.create("200176")
                .name("Batsheva (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obt pot ANI PRE")
                .attributeEffect(VampireWave13AFactories.conditionalOpponentClanStrength(
                        "Batsheva", "Tzimisce")));

        add(cards, CardBuilder.create("200182")
                .name("Beauregard Krueller (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus dem obf"));

        add(cards, CardBuilder.create("200185")
                .name("Beetleman (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf ANI"));

        // Bela Kardoza (200187): polling burn X blood for +X votes
        add(cards, CardBuilder.create("200187")
                .name("Bela Kardoza (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani dom CEL POT PRE VIC")
                .providedGameAction(VampireWave13AFactories.belaKardozaBurnXVotes()));

        add(cards, CardBuilder.create("200188")
                .name("Belle Equitone (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(2)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ser"));

        add(cards, CardBuilder.create("200189")
                .name("Benedict Giovanni, Agent (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom nec FOR POT"));

        // Bernard, the Scourge (200191): +1 stealth political action to call blood hunt on cap <= 4 vampire
        add(cards, CardBuilder.create("200191")
                .name("Bernard, the Scourge (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pre pro")
                .providedGameAction(VampireWave13AFactories.bernardCallBloodHuntSmall()));

        add(cards, CardBuilder.create("200192")
                .name("Bertrand d'Anjou (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus cel qui")
                .bloodCursed());

        add(cards, CardBuilder.create("200197")
                .name("Bill Butler (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot pro"));

        // Black Annis (200200): D enter combat with predator/prey minion; other non-hunt actions cost +1 blood (VampireActionRules)
        add(cards, CardBuilder.create("200200")
                .name("Black Annis (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani pro OBF POT")
                .stealth(1)
                .strength(2)
                .providedGameAction(VampireAbilityFactories.enterCombatAction(
                        "200200", "Black Annis: Enter Combat with Predator/Prey Minion", 0, 0,
                        (actor, cand) -> {
                            PlayerView ctrl = actor.game().view().player(actor.controllerId());
                            if (ctrl == null) {
                                return false;
                            }
                            UUID candCtrl = cand.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (candCtrl == null) {
                                return false;
                            }
                            boolean isPrey = ctrl.prey() != null && candCtrl.equals(ctrl.prey().id());
                            boolean isPred = ctrl.predator() != null && candCtrl.equals(ctrl.predator().id());
                            return (isPrey || isPred)
                                    && net.vekn.vtes.cards.CardRequirements.isMinion().test(actor.game(), cand);
                        })));

        add(cards, CardBuilder.create("200202")
                .name("Black Lotus (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus obf ser DOM"));

        add(cards, CardBuilder.create("200203")
                .name("Black Wallace (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obt tha DOM POT"));

        add(cards, CardBuilder.create("200207")
                .name("Blister (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf pot"));

        add(cards, CardBuilder.create("200208")
                .name("Bloodfeud (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf"));

        add(cards, CardBuilder.create("200218")
                .name("Brian Thompson (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi for"));

        add(cards, CardBuilder.create("200222")
                .name("Bruce de Guy (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.CARDINAL)
                .disciplines("AUS DOM FOR OBT")
                .bleed(2));

        add(cards, CardBuilder.create("200228")
                .name("Bupe Kuila (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pre OBF POT SER")
                .intercept(1));

        // Cagliostro, The Grand Copht (200231): +1 discard action (VampireLifecycleRules); if blocked & combat occurs, +1 corruption counter on blocker after combat (VampireActionRules/VampireCombatRules)
        add(cards, CardBuilder.create("200231")
                .name("Cagliostro, The Grand Copht (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pot OBF PRE SER"));

        // Callirus (200237): unlock phase burn 1 blood to burn 1 card on him
        add(cards, CardBuilder.create("200237")
                .name("Callirus (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani CHI FOR")
                .providedGameAction(VampireWave13AFactories.callirusUnlockBurnAttached()));

        add(cards, CardBuilder.create("200238")
                .name("Calvin Cleaver (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("for pro"));

        add(cards, CardBuilder.create("200247")
                .name("Carmine Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("ani pre DOM NEC POT PRO"));

        // Caroline Bishops (200250): cannot block non-Camarilla vampires (via VampireActionRules)
        add(cards, CardBuilder.create("200250")
                .name("Caroline Bishops (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot"));

        add(cards, CardBuilder.create("200254")
                .name("Cassandra Langely, The Waif (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(2)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("dem"));

        add(cards, CardBuilder.create("200257")
                .name("Cedric (G4)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pot vis FOR")
                .slave("Tremere"));

        add(cards, CardBuilder.create("200263")
                .name("Cesewayo (G4 ADV)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("ani AUS CEL DOM POT THA")
                .advanced());

        add(cards, CardBuilder.create("200262")
                .name("Cesewayo (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("ani AUS CEL DOM POT THA")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200262", "Cesewayo", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200267")
                .name("Charlie Tyne (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf pro ser"));
    }

    static void registerPart2(Map<String, Card> cards) {
        // Chaundice (200269): twice/combat prevent 2 non-aggravated strike damage; Flight; Tremere antitribu slave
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
                .combatEffect(VampireWave13BFactories.chaundiceCombatEffect().build()));

        add(cards, CardBuilder.create("200283")
                .name("Clifton Derrik (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel"));

        // Conrad Adoula (200288): while acting, reaction cards cost younger vampires +1 blood
        add(cards, CardBuilder.create("200288")
                .name("Conrad Adoula (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani cel DOM OBT POT")
                .costModifier(VampireWave13BFactories.conradAdoulaReactionCostModifier()));

        // Count Germaine (ADV) (200293): Independent; +2 bleed vs titled non-Indep/Anarch; [MERGED] Anarch + 1 press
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
                .attributeEffect(VampireWave13BFactories.countGermaineAdvMergedSect())
                .combatEffect(VampireWave13BFactories.countGermaineAdvPressCombatEffect().build()));

        // Count Germaine (200292): opposing minions cannot use weapons; D enter combat with other player's Toreador
        add(cards, CardBuilder.create("200292")
                .name("Count Germaine (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf CEL FOR POT PRE")
                .combatEffect(VampireWave13BFactories.countGermaineCombatEffect().build())
                .providedGameAction(VampireWave13BFactories.countGermaineEnterCombatToreador()));

        add(cards, CardBuilder.create("200296")
                .name("Count Vladimir Rustovitch (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom pot pro ANI AUS VIC fli")
                .providedGameAction(GameActionDefinitionBuilder.create("200296:extra_draw")
                        .name("Count Vladimir Rustovitch: Draw 1 Additional Card (Discard Down)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !provider.isContested()
                                && provider.optionalBoolean(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(vladimir -> {
                            vladimir.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                            PlayerView player = av.controller().as(PlayerView.class);
                            player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                        }))));

        add(cards, CardBuilder.create("200300")
                .name("Cristobal Ghiberti (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec"));

        // Cybele (200305): unlocked at start of master phase -> +1 master action; D bleed +2 costing 1 blood
        add(cards, CardBuilder.create("200305")
                .name("Cybele (G4)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI DAI OBF PRE SER THA")
                .infernal()
                .trigger(VampireWave13BFactories.cybeleExtraMasterActionTrigger())
                .providedGameAction(VampireWave13BFactories.cybeleBleedAction()));

        // Cyscek (200307): ready after Gehenna event -> gain Edge + caster burns 1 pool (via VampireLifecycleRules)
        add(cards, CardBuilder.create("200307")
                .name("Cyscek (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dem ANI AUS OBF VIC")
                .stealth(1));

        // Céleste Lamontagne (200259): S:CE vs werewolf; +1 intercept vs Camarilla controlling Gehenna
        add(cards, CardBuilder.create("200259")
                .name("C\u00e9leste Lamontagne (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for ANI PRO")
                .combatEffect(VampireWave13BFactories.celesteLamontagneCombatEffect().build()));

        add(cards, CardBuilder.create("200261")
                .name("C\u00e9sar Holfield (G4)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf"));

        // Daliah (200308): after entering combat, gain 1 blood
        add(cards, CardBuilder.create("200308")
                .name("Daliah (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(4)
                .sect(Sect.ANARCH)
                .disciplines("ani aus pot VIC")
                .combatEffect(VampireWave13BFactories.daliahCombatEffect().build()));

        add(cards, CardBuilder.create("200311")
                .name("Dame Hollerton (G4)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("myt DOM OBT"));

        // Darvag, The Butcher of Rus (200325): D burn a location
        add(cards, CardBuilder.create("200325")
                .name("Darvag, The Butcher of Rus (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus pot pro ANI VIC")
                .blackHand()
                .providedGameAction(VampireWave13BFactories.darvagBurnLocationAction()));

        add(cards, CardBuilder.create("200337")
                .name("DeSalle (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("CEL POT PRE")
                .stealth(1));

        add(cards, CardBuilder.create("200333")
                .name("Demdemeh (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus pre ANI CEL FOR VIC"));

        add(cards, CardBuilder.create("200336")
                .name("Denette Stensen (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf"));

        add(cards, CardBuilder.create("200340")
                .name("Devyn (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani chi pre"));

        // Dirk (200347): titled vampires get +1 intercept attempting to block Dirk (via VampireActionRules)
        add(cards, CardBuilder.create("200347")
                .name("Dirk (G4)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

        // Dmitri Borodin (200350): once/combat burn 1 blood prevent all strike damage; action burn 1 blood +1 stealth
        add(cards, CardBuilder.create("200350")
                .name("Dmitri Borodin (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf AUS CEL NEC QUI")
                .bloodCursed()
                .combatEffect(VampireWave13BFactories.dmitriBorodinCombatEffect().build())
                .providedGameAction(VampireAbilityFactories.burnBloodForStealth(
                        "200350", "Dmitri Borodin", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200353")
                .name("Dolie (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(3)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("abo ani"));

        // Dominique Santo Paulo (200359): +1 strength vs Nosferatu or Nosferatu antitribu (via VampireCombatRules)
        add(cards, CardBuilder.create("200359")
                .name("Dominique Santo Paulo (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot pre AUS CEL")
                .blackHand());

        // Don Michael Antonio Giovanni (200363): no S:CE or press to end; +1 strength after round 1
        add(cards, CardBuilder.create("200363")
                .name("Don Michael Antonio Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("DOM NEC POT")
                .combatEffect(VampireWave13BFactories.donMichaelCombatEffect().build()));

        add(cards, CardBuilder.create("200366")
                .name("Donatello Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus pot pre DOM"));

        // Doyle Fincher (200372): discard phase add 1 blood to damaged prey vampire and Doyle
        add(cards, CardBuilder.create("200372")
                .name("Doyle Fincher (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus for obf ANI PRO")
                .bleed(2)
                .providedGameAction(VampireWave13BFactories.doyleFincherDiscardAction()));

        // Dr. John Dee (200377): Ventrue cannot S:CE; polling discard [tha] card for +2 votes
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
                .combatEffect(VampireWave13BFactories.drJohnDeeCombatEffect().build())
                .providedGameAction(VampireWave13BFactories.drJohnDeeDiscardThaForVotes()));

        add(cards, CardBuilder.create("200384")
                .name("Dr. Sutton Gassaway (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus FOR PRO"));

        add(cards, CardBuilder.create("200388")
                .name("Droescher One-Eye (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani vic"));

        // Drusilla Euphemia (200390): D 2-blood action take control of ready Ventrue until end of turn
        add(cards, CardBuilder.create("200390")
                .name("Drusilla Euphemia (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dem vic AUS OBF")
                .providedGameAction(VampireWave13BFactories.drusillaStealVentrueAction()));

        add(cards, CardBuilder.create("200391")
                .name("Duality (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani AUS VIC")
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
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !player.library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(duality -> {
                            duality.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, (String) null);
                            PlayerView player = av.controller().as(PlayerView.class);
                            player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                        }))));

        add(cards, CardBuilder.create("200393")
                .name("Durga Syn (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus dom for CHI OBF THA"));

        // Echo (200399): +1 strength in combat with a Red List minion (via VampireCombatRules)
        add(cards, CardBuilder.create("200399")
                .name("Echo (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom CEL OBF POT"));

        add(cards, CardBuilder.create("200404")
                .name("Effie Lowery (G4)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf ANI SPI")
                .sterile());

        // Elihu (200409): +2 damage with melee weapons; melee weapon strikes undodgeable (via VampireCombatRules)
        add(cards, CardBuilder.create("200409")
                .name("Elihu (G4)")
                .type("Vampire")
                .clan("Baali")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dai for POT PRE")
                .infernal());

        add(cards, CardBuilder.create("200413")
                .name("Elizabeth Conde (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pre CEL FOR"));

        add(cards, CardBuilder.create("200424")
                .name("Enkidu, The Noah (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(11)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for ANI CEL OBF POT PRO")
                .redList()
                .strength(3));

        add(cards, CardBuilder.create("200427")
                .name("Epikasta Rigatos (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("New York")
                .disciplines("cel AUS DOM PRE")
                .recyclePlayedActionToLibrary()
                .providedGameAction(GameActionDefinitionBuilder.create("200427:recycle_action")
                        .name("Epikasta Rigatos: Move Action Card to Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.controllerId().equals(subject.id())
                                && provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD)
                                        .flatMap(cardId -> game.views().filter(v -> cardId.equals(v.id())).findFirst())
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                                        .filter(c -> subject.id().equals(c.ownerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID cardId = provider.optionalId(Attributes.RECYCLABLE_ASH_HEAP_CARD).orElse(null);
                            provider.set(Attributes.RECYCLABLE_ASH_HEAP_CARD, (UUID) null);
                            if (cardId == null) {
                                return;
                            }
                            game.views().filter(v -> cardId.equals(v.id())).findFirst().ifPresent(card -> {
                                if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                    PlayerView owner = game.getView(card.ownerId(), PlayerView.class);
                                    card.moveTo(Region.LIBRARY);
                                    owner.reconcile();
                                    owner.shuffle(owner.library());
                                }
                            });
                        }))));

        add(cards, CardBuilder.create("200429")
                .name("Eric Kressida (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel AUS DOM PRO THA"));

        add(cards, CardBuilder.create("200435")
                .name("Ermenegildo, The Rake (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot DOM OBT")
                .blackHand());

        add(cards, CardBuilder.create("200437")
                .name("Esoara (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus for pot DOM"));

        // Eugene (200441): once each combat strike: dodge
        add(cards, CardBuilder.create("200441")
                .name("Eugene (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS CEL FOR PRE")
                .providedGameAction(VampireWave13BFactories.eugeneDodgeAction()));

        // Eurayle Gelasia Mylonas (200443): unlock a minion as an action (+2 stealth if yours)
        add(cards, CardBuilder.create("200443")
                .name("Eurayle Gelasia Mylonas (G4)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre AUS OBE")
                .scarce()
                .providedGameAction(VampireWave13BFactories.eurayleUnlockMinionAction()));

        add(cards, CardBuilder.create("200445")
                .name("Evan Rogers (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel qui")
                .bloodCursed());

        add(cards, CardBuilder.create("200447")
                .name("Evil Jensen (G4)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("mel nec pot FOR PRE"));

        add(cards, CardBuilder.create("200451")
                .name("Ezra Hawthorne (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(2)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("tha"));

        // Fabrizia Contreraz (200452): Sabbat Archbishop; -2 votes while prey controls no ready Camarilla
        add(cards, CardBuilder.create("200452")
                .name("Fabrizia Contreraz (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Miami")
                .disciplines("dem pot"));

        add(cards, CardBuilder.create("200453")
                .name("Fahd al-Zawba'a (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel for pre"));

        // Fakir al Sidi (200455): polling burn 3 blood before votes/ballots to fail; 1 optional press each combat
        add(cards, CardBuilder.create("200455")
                .name("Fakir al Sidi (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(11)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("abo ANI FOR PRE PRO THA")
                .bleed(2)
                .strength(2)
                .combatEffect(VampireWave13BFactories.fakirAlSidiCombatEffect().build())
                .providedGameAction(VampireWave13BFactories.fakirAlSidiFailReferendum()));

        // Father Juan Carlos (200458): during bleed burn 1 blood for -1 bleed and +1 stealth
        add(cards, CardBuilder.create("200458")
                .name("Father Juan Carlos (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus cel pot tha PRE")
                .providedGameAction(VampireWave13BFactories.fatherJuanCarlosBleedStealth()));

        add(cards, CardBuilder.create("200468")
                .name("Fish (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pre ANI POT"));

        add(cards, CardBuilder.create("200471")
                .name("Florentina Lengauer (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus OBF"));

        add(cards, CardBuilder.create("200472")
                .name("Fode Kourouma (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani aus pre POT"));

        add(cards, CardBuilder.create("200473")
                .name("Foureyes (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pot"));

        // Francis Milliner (200475): +1 strength vs Toreador or Toreador antitribu (via VampireCombatRules)
        add(cards, CardBuilder.create("200475")
                .name("Francis Milliner (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre vic NEC POT"));

        add(cards, CardBuilder.create("200480")
                .name("Frank Litzpar (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani for pot OBF"));

        add(cards, CardBuilder.create("200481")
                .name("Frank Weisshadel (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("dom pot tha"));

        // Frondator (200485): rescuing a vampire from torpor costs 1 fewer blood (via VampireLifecycleRules)
        add(cards, CardBuilder.create("200485")
                .name("Frondator (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom tha AUS"));

        add(cards, CardBuilder.create("200484")
                .name("Fr\u00e8re Marc (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus for PRO THA"));

        add(cards, CardBuilder.create("200488")
                .name("Gabriel de Cambrai (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus cel dem obf pre")
                .blackHand());

        // Ganhuru (200493): prevent 1 non-aggravated damage each combat; +1 pool when bleeding prey if Ubende ready
        add(cards, CardBuilder.create("200493")
                .name("Ganhuru (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel pro FOR PRE")
                .combatEffect(VampireWave13BFactories.ganhuruCombatEffect().build()));

        add(cards, CardBuilder.create("200494")
                .name("Garret (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre"));

        // Gentha Shale (200505): +1 bleed vs Methuselah controlling a ready Ministry (via VampireActionRules)
        add(cards, CardBuilder.create("200505")
                .name("Gentha Shale (G4)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot spi ANI PRE")
                .sterile());

        add(cards, CardBuilder.create("200511")
                .name("Gharston Roland (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani pot CHI"));

        add(cards, CardBuilder.create("200514")
                .name("Giangaleazzo, The Traitor (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Milan")
                .disciplines("dom OBT POT PRE"));

        add(cards, CardBuilder.create("200530")
                .name("Gotsdam, The Tired Warrior (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani AUS DOM FOR PRE")
                .frenzyImmune());

        // Gravitnir (200535): polling burn 1 blood to force acting vampire to abstain
        add(cards, CardBuilder.create("200535")
                .name("Gravitnir (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("AUS CEL DEM OBF VIC")
                .providedGameAction(VampireWave13BFactories.gravitnirForceAbstain()));

        add(cards, CardBuilder.create("200536")
                .name("Greensleeves (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("for pot ANI OBF"));

        add(cards, CardBuilder.create("200542")
                .name("Gualtiero Ghiberti (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot tha DOM NEC"));

        add(cards, CardBuilder.create("200543")
                .name("Guedado (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus obf vic"));

        add(cards, CardBuilder.create("200545")
                .name("Guillaume Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obt CEL DOM NEC POT"));
    }

    static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200546")
                .name("Guillermo Arsuaga (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus for CEL PRE"));

        add(cards, CardBuilder.create("200547")
                .name("Gunnar (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for PRO"));

        add(cards, CardBuilder.create("200549")
                .name("Gustaphe Brunnelle (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf ANI DOM POT")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("200549:enter_combat")
                        .name("Gustaphe Brunnelle: Enter Combat")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                        net.vekn.vtes.enums.EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    if (!(av.controller() instanceof PlayerView ctrl)) {
                                        return java.util.List.of();
                                    }
                                    UUID predId = ctrl.predatorId();
                                    UUID preyId = ctrl.preyId();
                                    return av.game().views()
                                            .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                            == Region.READY
                                                    && CardRequirements.isMinion().test(av.game(), target)
                                                    && (target.controllerId().equals(predId)
                                                            || target.controllerId().equals(preyId)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> {
                                    if (!(subject.controller() instanceof PlayerView ctrl)) {
                                        return false;
                                    }
                                    return game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && CardRequirements.isMinion().test(game, v))
                                            .anyMatch(v -> v.controllerId().equals(ctrl.predatorId())
                                                    || v.controllerId().equals(ctrl.preyId()));
                                }))));

        add(cards, CardBuilder.create("200550")
                .name("Gustav Breidenstein (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(10)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Berlin")
                .disciplines("aus cel pot DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200556")
                .name("Gwyedd (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("tem ANI DEM FOR POT PRO"));

        add(cards, CardBuilder.create("200561")
                .name("Halim Bey (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf tha DOM SER"));

        add(cards, CardBuilder.create("200568")
                .name("Hardestadt (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(11)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("cel pro DOM FOR POT PRE")
                .bleed(2)
                .strength(3));

        add(cards, CardBuilder.create("200571")
                .name("Harold Tanner (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani dom obf POT")
                .openOpponentHandInCombat());

        add(cards, CardBuilder.create("200572")
                .name("Harold Zettler, Pentex Director (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("vic AUS DEM OBF POT")
                .stealth(1));

        add(cards, CardBuilder.create("200576")
                .name("Hasani (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("for ABO"));

        add(cards, CardBuilder.create("200578")
                .name("Hazimel (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(11)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dem ANI AUS CHI FOR POT")
                .bleed(2));

        add(cards, CardBuilder.create("200582")
                .name("Hector Trelane (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec AUS THA"));

        add(cards, CardBuilder.create("200584")
                .name("Hektor (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("for CEL POT PRE QUI"));

        add(cards, CardBuilder.create("200591")
                .name("Herbert Westin (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("pot OBF PRE"));

        add(cards, CardBuilder.create("200592")
                .name("Hermana Hambrienta Mayor (G4)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for pot san"));

        add(cards, CardBuilder.create("200593")
                .name("Hermana Hambrienta Menor (G4)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot san"));

        add(cards, CardBuilder.create("200596")
                .name("Hezekiah Rutledge (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani cel pot PRE"));

        add(cards, CardBuilder.create("200600")
                .name("Homa (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("AUS CEL POT"));

        add(cards, CardBuilder.create("200602")
                .name("Honorine Ateba (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel nec FOR PRE"));

        add(cards, CardBuilder.create("200612")
                .name("Hukros (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("abo cel ANI OBF PRO VIC"));

        add(cards, CardBuilder.create("200613")
                .name("Humo (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf obt ANI POT"));

        add(cards, CardBuilder.create("200618")
                .name("Ibn Khaldun, Scholar (G4)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for POT PRE TEM")
                .scarce());

        add(cards, CardBuilder.create("200619")
                .name("Icarus, The Manchurian (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani for pro OBF POT"));

        add(cards, CardBuilder.create("200621")
                .name("Idrissa (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus CEL"));

        add(cards, CardBuilder.create("200627")
                .name("Ilias cel Frumos (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus vic"));

        add(cards, CardBuilder.create("200636")
                .name("Iniko, The Black Lion (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel ANI OBT POT PRE")
                .stealth(1));

        add(cards, CardBuilder.create("200638")
                .name("Inyanga (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(9)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom nec ANI AUS FOR PRO")
                .intercept(1));

        add(cards, CardBuilder.create("200644")
                .name("Isanwayen (G4)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("DOM MYT OBT"));

        add(cards, CardBuilder.create("200645")
                .name("Ismitta (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus cel pot"));

        add(cards, CardBuilder.create("200646")
                .name("Isouda de Blaise (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus CEL OBF PRE"));

        add(cards, CardBuilder.create("200655")
                .name("Jack Drake (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(4)
                .sect(Sect.ANARCH)
                .disciplines("pre tha CEL POT")
                .strength(2));

        add(cards, CardBuilder.create("200658")
                .name("Jackie (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("DEM"));

        add(cards, CardBuilder.create("200660")
                .name("Jackson Asher (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(2)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("dom"));

        add(cards, CardBuilder.create("200663")
                .name("Jacob Fermor (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani tha PRO"));

        add(cards, CardBuilder.create("200664")
                .name("Jacques Molay (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf val CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("200665")
                .name("Jaggedy Andy (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200671")
                .name("Jane Sims (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani aus pro VIC"));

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

        add(cards, CardBuilder.create("200683")
                .name("Jayne Jonestown (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("PRE")
                .redList());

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

        add(cards, CardBuilder.create("200691")
                .name("Jephta Hester (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus DOM FOR"));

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

        add(cards, CardBuilder.create("200702")
                .name("Jezebelle (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pro"));

        add(cards, CardBuilder.create("200704")
                .name("Jibade el-Bahrawi (G4 ADV)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus CEL DEM FOR PRE")
                .advanced());

        add(cards, CardBuilder.create("200703")
                .name("Jibade el-Bahrawi (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus CEL DEM FOR PRE"));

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

        add(cards, CardBuilder.create("200717")
                .name("Jonathan Gursel (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus pre"));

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

        add(cards, CardBuilder.create("200731")
                .name("Jubal (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("for pot ABO ANI"));

        add(cards, CardBuilder.create("200738")
                .name("Juniper (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani dom pre FOR"));

        add(cards, CardBuilder.create("200740")
                .name("Justine Chen, Innocent (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200743")
                .name("Kai Simmons (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel"));

        add(cards, CardBuilder.create("200747")
                .name("Kamaria (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(3)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus pot"));

        add(cards, CardBuilder.create("200748")
                .name("Kamau Jafari (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obf QUI"));

        add(cards, CardBuilder.create("200750")
                .name("Kamiri wa Itherero (G4 ADV)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pot qui ABO ANI FOR OBF")
                .advanced());

        add(cards, CardBuilder.create("200749")
                .name("Kamiri wa Itherero (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pot qui ABO ANI FOR OBF"));

        add(cards, CardBuilder.create("200759")
                .name("Kashan (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("obt pre CEL OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200763")
                .name("Kateline Nadasdy (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL PRE")
                .gameAction(GameActionDefinitionBuilder.create()
                        .id("200763:force_abstain")
                        .name("Kateline Nadasdy: Force Abstain")
                        .type(GameActionType.USE)
                        .assignable(isVampire())
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasActivePoliticalReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                (game, subject) -> game.view().currentReferendum()
                                        .map(ref -> !ref.hasUsedPollingAbility(subject.id(), "200763:force_abstain")
                                                && game.views()
                                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                && isVampire().test(game, v))
                                                        .filter(v -> game.view().currentAction()
                                                                .map(ActionView::actingMinionId)
                                                                .map(actingId -> !actingId.equals(v.id()))
                                                                .orElse(true))
                                                        .anyMatch(v -> !ref.isForcedToAbstain(v.id())
                                                                && !ref.hasVampireVoted(v.id())))
                                        .orElse(false)))
                        .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                        net.vekn.vtes.enums.EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID actingMinionId = av.game().view().currentAction()
                                            .map(ActionView::actingMinionId)
                                            .orElse(null);
                                    var refOpt = av.game().view().currentReferendum();
                                    if (refOpt.isEmpty()) {
                                        return java.util.List.of();
                                    }
                                    var ref = refOpt.get();
                                    return av.game().views()
                                            .filter(target -> target.optionalEnum(Attributes.REGION, Region.class, null)
                                                            == Region.READY
                                                    && isVampire().test(av.game(), target)
                                                    && !target.id().equals(actingMinionId)
                                                    && !ref.isForcedToAbstain(target.id())
                                                    && !ref.hasVampireVoted(target.id()))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            StandardGameActions.paySubjectBlood(av, 1);
                            UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                            UUID katelineId = av.subjectId().orElseThrow();
                            game.view().currentReferendum().ifPresent(ref -> {
                                ref.forceAbstain(targetId, "Kateline Nadasdy");
                                ref.markPollingAbilityUsed(katelineId, "200763:force_abstain");
                            });
                        })));

        add(cards, CardBuilder.create("200767")
                .name("Keith Moody (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("DOM"));

        add(cards, CardBuilder.create("200772")
                .name("Kenyatta (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel for pre"));

        add(cards, CardBuilder.create("200784")
                .name("Kiradin (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pot CHI DEM FOR"));
    }

    static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200787")
                .name("Klaus Konrecht (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("for pot AUS CEL PRE"));

        add(cards, CardBuilder.create("200790")
                .name("Konrad Fleischer (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("tha ANI AUS DOM FOR"));

        add(cards, CardBuilder.create("200800")
                .name("L'\u00c9puisette (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus cel pro"));

        add(cards, CardBuilder.create("200804")
                .name("Lady Constancia (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("AUS DOM FOR NEC POT"));

        add(cards, CardBuilder.create("200805")
                .name("Lady Zara Slatikov (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ANI AUS OBF VIC"));

        add(cards, CardBuilder.create("200806")
                .name("Laecanus (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obt pre CEL")
                .frenzyImmune());

        add(cards, CardBuilder.create("200807")
                .name("Laika (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("chi obf vic ANI AUS"));

        add(cards, CardBuilder.create("200813")
                .name("Langa (G4)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("for VAL"));

        add(cards, CardBuilder.create("200815")
                .name("Laszlo Mirac (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel obf vic AUS DOM FOR")
                .bleed(2));

        add(cards, CardBuilder.create("200818")
                .name("Layla bint-Nadr (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("qui CEL OBF")
                .bloodCursed());

        add(cards, CardBuilder.create("200822")
                .name("Lazarus James (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("obf tha AUS DEM PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200827")
                .name("Lectora (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus tha"));

        add(cards, CardBuilder.create("200829")
                .name("Leila Monroe (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom obt pre"));

        add(cards, CardBuilder.create("200831")
                .name("Leo Washington (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel pro"));

        add(cards, CardBuilder.create("200833")
                .name("Lernean (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("for pro AUS CEL DOM THA"));

        add(cards, CardBuilder.create("200837")
                .name("Lin Jun (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pre tha"));

        add(cards, CardBuilder.create("200845")
                .name("Little Willie (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for obf pro"));

        add(cards, CardBuilder.create("200847")
                .name("Lizette (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot ANI CEL CHI FOR PRO"));

        add(cards, CardBuilder.create("200851")
                .name("Loonar (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel PRE"));

        add(cards, CardBuilder.create("200852")
                .name("Lord Aaron Wesley Wilkshire (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani obf CEL POT PRE")
                .blackHand());

        add(cards, CardBuilder.create("200857")
                .name("Lord Vauxhall (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("DOM OBT POT THA"));

        add(cards, CardBuilder.create("200859")
                .name("Lorrie Dunsirn (G4)")
                .type("Vampire")
                .clan("Abomination")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for nec POT")
                .scarce()
                .sterile()
                .strength(2));

        add(cards, CardBuilder.create("200860")
                .name("Louhi (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("pro ANI AUS DEM OBF THA"));

        add(cards, CardBuilder.create("200863")
                .name("Louis Fortier (G4 ADV)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(4)
                .sect(Sect.ANARCH)
                .disciplines("aus dom for obf pre")
                .advanced());

        add(cards, CardBuilder.create("200862")
                .name("Louis Fortier (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for obf pre"));

        add(cards, CardBuilder.create("200861")
                .name("Louis de Maisonneuve (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus dom obf FOR"));

        add(cards, CardBuilder.create("200864")
                .name("Luanda Magere (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(8)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("for CEL PRE PRO"));

        add(cards, CardBuilder.create("200866")
                .name("Luc (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dem vic OBF"));

        add(cards, CardBuilder.create("200867")
                .name("Luca Italicus (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Philadelphia")
                .disciplines("tha DOM FOR NEC OBT POT"));

        add(cards, CardBuilder.create("200871")
                .name("Lucian, the Perfect (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(11)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ANI AUS DOM OBF POT PRE")
                .bleed(4));

        add(cards, CardBuilder.create("200877")
                .name("Lucubratio (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Brussels")
                .disciplines("AUS DOM POT PRE THA"));

        add(cards, CardBuilder.create("200878")
                .name("Lucy Markowitz (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom obt"));

        add(cards, CardBuilder.create("200880")
                .name("Lukas (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Toronto")
                .disciplines("pre ser ANI OBF POT"));

        add(cards, CardBuilder.create("200881")
                .name("Luke Fellows (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("CEL OBF PRO"));

        add(cards, CardBuilder.create("200882")
                .name("Lula Burch (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for pro"));

        add(cards, CardBuilder.create("200884")
                .name("Lumumba (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani PRE"));

        add(cards, CardBuilder.create("200890")
                .name("Lutz von Hohenzollern (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(11)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("pot AUS DEM OBF PRE")
                .bleed(3));

        add(cards, CardBuilder.create("200895")
                .name("Macoute (G4)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf thn FOR NEC"));

        add(cards, CardBuilder.create("200900")
                .name("Malabranca (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Rome")
                .disciplines("obf AUS CEL PRE PRO"));

        add(cards, CardBuilder.create("200905")
                .name("Malgorzata (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("pre AUS DOM THA VIC"));

        add(cards, CardBuilder.create("200906")
                .name("Mamadou Keita (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("aus pot pre vic CEL"));

        add(cards, CardBuilder.create("200917")
                .name("Margaret Milliner (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for nec pot pre"));

        add(cards, CardBuilder.create("200918")
                .name("Margarite (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obt")
                .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                        "200918", "Margarite", "Tzimisce")));

        add(cards, CardBuilder.create("200921")
                .name("Marguerite Foccart (G4 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(4)
                .sect(Sect.ANARCH)
                .disciplines("aus pot CEL PRE")
                .advanced());

        add(cards, CardBuilder.create("200920")
                .name("Marguerite Foccart (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot CEL PRE"));

        add(cards, CardBuilder.create("200930")
                .name("Mariel St. John (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom pro AUS FOR"));

        add(cards, CardBuilder.create("200933")
                .name("Marion French (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi"));

        add(cards, CardBuilder.create("200938")
                .name("Marla Kenyon (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ser PRE"));

        add(cards, CardBuilder.create("200941")
                .name("Marta (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus dem"));

        add(cards, CardBuilder.create("200947")
                .name("Mary Johnson (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for pre"));

        add(cards, CardBuilder.create("200953")
                .name("Maskini (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("abo ANI POT PRE SER"));

        add(cards, CardBuilder.create("200954")
                .name("Massassi (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obf AUS CEL POT QUI"));

        add(cards, CardBuilder.create("200955")
                .name("Mata Hari (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus for qui CHI OBF")
                .redList());

        add(cards, CardBuilder.create("200962")
                .name("Matthew Romans (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot AUS OBF OBT"));

        add(cards, CardBuilder.create("200964")
                .name("Maureen, Dark Priestess (G4)")
                .type("Vampire")
                .clan("Baali")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("dom obf DAI PRE")
                .infernal());

        add(cards, CardBuilder.create("200971")
                .name("Melinda Galbraith (G4 ADV)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obt AUS CEL DOM POT PRE")
                .advanced());

        add(cards, CardBuilder.create("200970")
                .name("Melinda Galbraith (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("obt AUS CEL DOM POT PRE"));

        add(cards, CardBuilder.create("200977")
                .name("Meno Ngari (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(2)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("abo"));

        add(cards, CardBuilder.create("200981")
                .name("Michael diCarlo (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf qui CEL"));

        add(cards, CardBuilder.create("200996")
                .name("Misrak (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(2)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200999")
                .name("Mistress Fanchon (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(11)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("AUS CEL DOM OBF THA VIC")
                .bleed(3));

        add(cards, CardBuilder.create("201002")
                .name("Mitru the Hunter (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani for CEL OBF PRO")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("201002", "cel", false)));

        add(cards, CardBuilder.create("201005")
                .name("Monique Kim (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus cel"));

        add(cards, CardBuilder.create("201010")
                .name("Morel (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS DEM OBF"));

        add(cards, CardBuilder.create("201011")
                .name("Morlock (G4)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf FOR NEC THN")
                .blackHand()
                .bleed(2));

        add(cards, CardBuilder.create("201012")
                .name("Morrow the Sage (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel vic OBF PRO")
                .gameAction(VampireAbilityFactories.burnBloodForStealth(
                        "201012", "Morrow the Sage", 2, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201013")
                .name("Mosfair (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel dom tha")
                .blackHand());

        add(cards, CardBuilder.create("201015")
                .name("Mowgli (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani cel FOR PRO"));

        add(cards, CardBuilder.create("201016")
                .name("Mr. Noir (G4)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("for obe")
                .scarce());

        add(cards, CardBuilder.create("201018")
                .name("Mugur Sabau (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(9)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Pittsburgh")
                .disciplines("vic CEL NEC OBF PRO"));
    }

    static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201019")
                .name("Muhandis (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("for qui AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201020")
                .name("Muhsin Samir (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus pot DOM THA"));

        add(cards, CardBuilder.create("201021")
                .name("Mukhtar Bey (G4)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Cairo")
                .disciplines("obf pot FOR PRE QUI"));

        add(cards, CardBuilder.create("201023")
                .name("Muricia (G4)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ANI PRE SPI")
                .sterile()
                .strength(2));

        add(cards, CardBuilder.create("201026")
                .name("Mustafa, The Heir (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Istanbul")
                .disciplines("cel dom FOR PRE")
                .providedGameAction(GameActionDefinitionBuilder.create("201026:force_vote")
                        .name("Mustafa, The Heir: Force Vote")
                        .use()
                        .assignable(vampireOfClan("Toreador"))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || provider.isContested()
                                    || subject == null
                                    || subject.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || subject.isContested()
                                    || !isVampire().test(game, subject)
                                    || !hasClan("Toreador").test(game, subject)
                                    || provider.controllerId().equals(subject.controllerId())
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            int mustafaCap = provider instanceof CardView cv ? cv.capacity()
                                    : provider instanceof MinionView mv ? mv.capacity() : 0;
                            int toreadorCap = subject instanceof CardView cv ? cv.capacity()
                                    : subject instanceof MinionView mv ? mv.capacity() : 0;
                            if (toreadorCap <= mustafaCap) {
                                return false;
                            }
                            return game.view().currentReferendum()
                                    .filter(ref -> ref.state() == ReferendumState.POLLING)
                                    .filter(ref -> !ref.hasUsedPollingAbility(subject.id(), "201026:force_vote"))
                                    .filter(ref -> ref.availableVotesForMinion(provider) > 0
                                            || ref.availableBallotsForMinion(provider) > 0)
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subject -> {
                            StandardGameActions.paySubjectBlood(av, 1);
                            if (provider instanceof CardView cv) {
                                cv.gainBlood(1);
                            } else if (provider instanceof MinionView mv) {
                                mv.gainBlood(1);
                            }
                            game.view().currentReferendum().ifPresent(ref -> {
                                ref.setForcedVoteController(provider.id(), subject.controllerId(), "Mustafa, The Heir");
                                ref.markPollingAbilityUsed(subject.id(), "201026:force_vote");
                            });
                        })))));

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

        add(cards, CardBuilder.create("201041")
                .name("Neel Ramanathan (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for"));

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

        add(cards, CardBuilder.create("201046")
                .name("Neighbor John (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom for AUS")
                .intercept(1));

        add(cards, CardBuilder.create("201050")
                .name("Nestor Kaba (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("abo ani for"));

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

        add(cards, CardBuilder.create("201066")
                .name("Nostoket (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for obt ANI DEM PRO")
                .blackHand());

        add(cards, CardBuilder.create("201068")
                .name("Nunzio Giovanni (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pot"));

        add(cards, CardBuilder.create("201074")
                .name("Old Neddacka (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf"));

        add(cards, CardBuilder.create("201078")
                .name("Olugbenga (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("ani cel OBF QUI"));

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

        add(cards, CardBuilder.create("201086")
                .name("Otieno (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani dom OBT POT"));

        add(cards, CardBuilder.create("201091")
                .name("Panya, The Wicked (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(3)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("201097")
                .name("Patrick (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pre POT"));

        add(cards, CardBuilder.create("201100")
                .name("Paul Cordwood (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf pre AUS DOM THA"));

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

        add(cards, CardBuilder.create("201110")
                .name("Persephone Tar-Anis (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel pot AUS DEM OBF")
                .bleed(2));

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

        add(cards, CardBuilder.create("201119")
                .name("Phagian (G4)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom for AUS NEC THA"));

        add(cards, CardBuilder.create("201120")
                .name("Pherydima (G4)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obt pot DOM MYT NEC"));

        add(cards, CardBuilder.create("201123")
                .name("Phillipe Rigaud (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani aus obt DOM OBF PRO")
                .blackHand());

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

        add(cards, CardBuilder.create("201132")
                .name("Prejudice (G4)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom nec")
                .scarce());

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

        add(cards, CardBuilder.create("201147")
                .name("Rabbat, The Sewer Goddess (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot ANI FOR OBF")
                .redList());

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

        add(cards, CardBuilder.create("201154")
                .name("Rain (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel chi dem pot pre AUS"));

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

        add(cards, CardBuilder.create("201167")
                .name("Rashiel (G4)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for val"));

        add(cards, CardBuilder.create("201172")
                .name("Redbone McCray (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pro AUS PRE"));

        add(cards, CardBuilder.create("201176")
                .name("Reginald Moore (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("PRE"));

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

        add(cards, CardBuilder.create("201183")
                .name("Reverend Djoser Jones (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre ser"));

        add(cards, CardBuilder.create("201185")
                .name("Reza Fatir, The Dark Angel (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf pro CEL QUI")
                .blackHand());

        add(cards, CardBuilder.create("201189")
                .name("Rico Loco (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(2)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("FOR")
                .blackHand());

        add(cards, CardBuilder.create("201192")
                .name("Robert Price (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro"));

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

        add(cards, CardBuilder.create("201197")
                .name("Rodrigo (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot pre qui CEL"));

        add(cards, CardBuilder.create("201203")
                .name("Rosa Hern\u00e1ndez (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI CEL FOR PRO"));

        add(cards, CardBuilder.create("201206")
                .name("Rosemarie (G4)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(3)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("mel FOR"));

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

        add(cards, CardBuilder.create("201220")
                .name("Sahana (G4)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pre pro spi ANI")
                .sterile());
    }

    static void registerPart6(Map<String, Card> cards) {
        add(cards, CardBuilder.create("201221")
                .name("Sahira Siraj (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ser tha"));

        add(cards, CardBuilder.create("201226")
                .name("Salvador Garcia (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(4)
                .sect(Sect.ANARCH)
                .disciplines("pot pro CEL PRE"));

        add(cards, CardBuilder.create("201248")
                .name("Saulot, The Wanderer (G4)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(11)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dai AUS FOR OBE THA VAL")
                .scarce()
                .bleed(2)
                .strength(2));

        add(cards, CardBuilder.create("201250")
                .name("Sayshila (G4)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dem FOR MEL PRE"));

        add(cards, CardBuilder.create("201252")
                .name("Schuyler (G4)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("tha"));

        add(cards, CardBuilder.create("201254")
                .name("Sean Andrews (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel"));

        add(cards, CardBuilder.create("201255")
                .name("Sean Rycek (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dem"));

        add(cards, CardBuilder.create("201263")
                .name("Sennadurek (G4)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom AUS NEC")
                .scarce()
                .blackHand());

        add(cards, CardBuilder.create("201265")
                .name("Seren Sukardi (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre OBF SER THA"));

        add(cards, CardBuilder.create("201268")
                .name("Servius Marius Pustula (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("obf ANI CHI DOM OBT POT"));

        add(cards, CardBuilder.create("201270")
                .name("Sha-Ennu (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(11)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.REGENT)
                .disciplines("obf tha ANI AUS CHI VIC")
                .bleed(3));

        add(cards, CardBuilder.create("201273")
                .name("Shahid (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pro OBF POT"));

        add(cards, CardBuilder.create("201277")
                .name("Shasa Abu Badr (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("cel for PRE"));

        add(cards, CardBuilder.create("201278")
                .name("Shawnda Dorrit (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("obt pot pre CEL"));

        add(cards, CardBuilder.create("201295")
                .name("Skidmark (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("aus pot FOR OBF")
                .attributeEffect(net.vekn.vtes.effects.VampireWave8AFactories.passiveAbilityMarker(
                        "skidmarkDelayedReplacement",
                        "When Skidmark is acting, do not replace played cards until the end of the action")));

        add(cards, CardBuilder.create("201300")
                .name("Smash (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot pre"));

        add(cards, CardBuilder.create("201303")
                .name("Socrate Cidibe (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani ABO FOR"));

        add(cards, CardBuilder.create("201305")
                .name("Solomon Batanea (G4)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("nec AUS FOR"));

        add(cards, CardBuilder.create("201306")
                .name("Sonja Blue (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pot CEL FOR PRE"));

        add(cards, CardBuilder.create("201308")
                .name("Spider (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ani for CEL PRO"));

        add(cards, CardBuilder.create("201313")
                .name("Stavros (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("dem AUS OBF PRE"));

        add(cards, CardBuilder.create("201318")
                .name("Stick (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ANI"));

        add(cards, CardBuilder.create("201324")
                .name("Sundervere, The Devil Brahmin (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf AUS PRE SER THA")
                .redList()
                .bleed(2));

        add(cards, CardBuilder.create("201334")
                .name("T.J. (G4)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel for"));

        add(cards, CardBuilder.create("201339")
                .name("Tangin\u00e9 (G4)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(7)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani nec pot OBF THN"));

        add(cards, CardBuilder.create("201342")
                .name("Tarautas (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("aus nec tha"));

        add(cards, CardBuilder.create("201348")
                .name("Tatiana Stepanova, Alastor (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for obf CHI PRE"));

        add(cards, CardBuilder.create("201349")
                .name("Tatu Sawosa (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(8)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani cel AUS OBF POT")
                .strength(2));

        add(cards, CardBuilder.create("201351")
                .name("Tears, The Dark Pierrot (G4)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel AUS DEM PRE"));

        add(cards, CardBuilder.create("201358")
                .name("Terrifisto (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Detroit")
                .disciplines("cel obt ANI AUS FOR VIC"));

        add(cards, CardBuilder.create("200783")
                .name("The Kikiyaon (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("abo ani FOR"));

        add(cards, CardBuilder.create("201366")
                .name("Thomas De Lutrius (G4)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel pre")
                .trigger(TriggerDefinitionBuilder.create("201366:torpor_burn")
                        .name("Thomas De Lutrius: Torpor Pool Burn")
                        .type(TriggerType.MINION_ENTER_TORPOR)
                        .subjectScope(net.vekn.vtes.triggers.TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, source) -> trigger.subject(game)
                                .map(View::controller)
                                .filter(PlayerView.class::isInstance)
                                .map(PlayerView.class::cast)
                                .ifPresent(ctrl -> StandardGameActions.payPool(game, ctrl, 1)))));

        add(cards, CardBuilder.create("201369")
                .name("Thomasso Ghiberti (G4)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("pot NEC"));

        add(cards, CardBuilder.create("201370")
                .name("Thucimia (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("for pro CEL DEM OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("201374")
                .name("Titus Camille (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("for AUS DOM OBF")
                .strength(2));

        add(cards, CardBuilder.create("201376")
                .name("Toby (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf pre"));

        add(cards, CardBuilder.create("201379")
                .name("Tomaine (G4)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("CEL POT PRE"));

        add(cards, CardBuilder.create("201382")
                .name("Topaz (G4)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for qui OBF POT"));

        add(cards, CardBuilder.create("201387")
                .name("Troglodytia (G4)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(10)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pot AUS FOR NEC THN")
                .strength(2));

        add(cards, CardBuilder.create("201388")
                .name("Troius (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Geneva")
                .disciplines("cel AUS DOM THA")
                .strength(2)
                .cannotVoteAgainstBloodHunt());

        add(cards, CardBuilder.create("201390")
                .name("Tryphosa (G4)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Rome")
                .disciplines("AUS DEM DOM OBF POT"));

        add(cards, CardBuilder.create("201392")
                .name("Tsunda (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("abo ani dem CHI"));

        add(cards, CardBuilder.create("201399")
                .name("Ubende (G4)")
                .type("Vampire")
                .clan("Ishtarri")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("for obf qui CEL PRE"));

        add(cards, CardBuilder.create("201401")
                .name("Uchenna (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(7)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("ABO ANI FOR"));

        add(cards, CardBuilder.create("201402")
                .name("Ugadja (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(10)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("dom for ABO ANI POT PRE"));

        add(cards, CardBuilder.create("201403")
                .name("Ulrike Rothbart (G4)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(3)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("dom for"));

        add(cards, CardBuilder.create("201406")
                .name("Umdava (G4)")
                .type("Vampire")
                .clan("Akunanse")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .title(Title.MAGAJI)
                .disciplines("vic ABO ANI FOR PRE"));

        add(cards, CardBuilder.create("201414")
                .name("Urenna Bunu (G4)")
                .type("Vampire")
                .clan("Guruhi")
                .capacity(4)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("ani pot pre"));

        add(cards, CardBuilder.create("201416")
                .name("Uriel (G4)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ani obe AUS FOR VAL"));

        add(cards, CardBuilder.create("201417")
                .name("Urraca (G4)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pre ANI CEL POT"));

        add(cards, CardBuilder.create("201418")
                .name("Uta Kovacs (G4)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("ser AUS DOM THA"));

        add(cards, CardBuilder.create("201419")
                .name("Uzoma (G4)")
                .type("Vampire")
                .clan("Osebo")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus cel vic POT"));

        add(cards, CardBuilder.create("201422")
                .name("Valerius Maior, Hell's Fool (G4 ADV)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("nec pre AUS DAI DOM THA")
                .advanced()
                .infernal()
                .redList());

        add(cards, CardBuilder.create("201421")
                .name("Valerius Maior, Hell's Fool (G4)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("nec pre AUS DAI DOM THA")
                .infernal()
                .redList());

        add(cards, CardBuilder.create("201426")
                .name("Vardar Vardarian (G4)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pre OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("201431")
                .name("Vassily Taltos (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus cel chi dom for obf"));

        add(cards, CardBuilder.create("201440")
                .name("Victor Pelletier (G4)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(4)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom for PRE"));

        add(cards, CardBuilder.create("201452")
                .name("Virginie, Prodigy (G4)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obt DOM POT")
                .gameAction(VampireAbilityFactories.burnBloodForBleed(
                        "201452", "Virginie, Prodigy", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("201463")
                .name("Wamukota (G4)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("aus ANI CHI FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201467")
                .name("White Lily (G4)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("cel dom for DEM OBF")
                .blackHand());

        add(cards, CardBuilder.create("201479")
                .name("Xendil Charmer (G4)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("obf CEL PRO SER"));

        add(cards, CardBuilder.create("201484")
                .name("Yavu Matebo (G4)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(8)
                .group(4)
                .sect(Sect.INDEPENDENT)
                .disciplines("abo AUS DOM NEC")
                .scarce());

        add(cards, CardBuilder.create("201491")
                .name("Ysador the Foul (G4)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("obt ANI DEM FOR OBF POT"));

        add(cards, CardBuilder.create("201494")
                .name("Yuri Kerezenski (G4)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(4)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus for vic ANI"));

        add(cards, CardBuilder.create("201506")
                .name("Zhenga (G4)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(4)
                .sect(Sect.LAIBON)
                .disciplines("obf pre SER"));

        add(cards, CardBuilder.create("201511")
                .name("Zygodat (G4)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(4)
                .sect(Sect.SABBAT)
                .disciplines("pot AUS NEC"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
