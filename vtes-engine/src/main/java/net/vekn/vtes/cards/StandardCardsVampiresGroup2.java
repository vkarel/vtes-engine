package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave11AFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Vampire crypt cards of Group 2.
 */
final class StandardCardsVampiresGroup2 {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsVampiresGroup2::registerPart1,
            StandardCardsVampiresGroup2::registerPart2,
            StandardCardsVampiresGroup2::registerPart3,
            StandardCardsVampiresGroup2::registerPart4,
            StandardCardsVampiresGroup2::registerPart5,
            StandardCardsVampiresGroup2::registerPart6);

    private StandardCardsVampiresGroup2() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        StandardCards.runRegistrars(cards, PARTS);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200001")
                .name("Aabbt Kindred (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre ser")
                .nonUnique());

        add(cards, CardBuilder.create("200003")
                .name("Aaron Duggan, Cameron's Toady (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt"));

        add(cards, CardBuilder.create("200004")
                .name("Abd al-Rashid (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf CEL QUI")
                .bloodCursed());

        // Adonai (200014): Sabbat; D action enter combat with another Methuselah's Camarilla vampire; +1 strength vs Tremere (via VampireSpecialRules); +1 bleed
        add(cards, CardBuilder.create("200014")
                .name("Adonai (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for AUS VAL")
                .bleed(2)
                .gameAction(VampireWave11AFactories.adonaiEnterCombatCamarilla()));

        add(cards, CardBuilder.create("200019")
                .name("Agaitas, The Scholar of Antiquities (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for AUS NEC"));

        add(cards, CardBuilder.create("200020")
                .name("Agatha (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf POT"));

        add(cards, CardBuilder.create("200029")
                .name("Aisha (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus ser PRE")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200029", "Aisha", 1, 1, UsageLimit.ONCE_PER_TURN)));

        // Aisling Sturbridge (200031): younger Tremere cannot block Aisling (via VampireSpecialRules)
        add(cards, CardBuilder.create("200031")
                .name("Aisling Sturbridge (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS THA"));

        // Akram (200033): once/turn after combat, if both ready, burn 1 blood to start another combat with opposing minion
        add(cards, CardBuilder.create("200033")
                .name("Akram (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("pot pre CEL QUI")
                .providedGameAction(VampireWave11AFactories.akramRematchCombat()));

        add(cards, CardBuilder.create("200036")
                .name("Al-Ashrad, Amr of Alamut (G2 ADV)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL OBF QUI THA")
                .bloodCursed()
                .advanced());

        // Al-Ashrad, Amr of Alamut (200035): D action costing 2 blood to burn a location requiring a clan; blood cursed; +1 bleed
        add(cards, CardBuilder.create("200035")
                .name("Al-Ashrad, Amr of Alamut (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus obf CEL QUI THA")
                .bloodCursed()
                .bleed(2)
                .gameAction(VampireWave11AFactories.alAshradBurnClanLocation()));

        // Alexandra (200049): once during your turn lock or unlock another ready Toreador; +2 bleed
        add(cards, CardBuilder.create("200049")
                .name("Alexandra (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("dom ANI AUS CEL PRE")
                .bleed(3)
                .providedGameAction(VampireWave11AFactories.alexandraLockOrUnlockToreador()));

        // Alvaro, The Scion of Angelica (200063): after political action resolution, if abstained (even in torpor), gain 2 blood; +1 bleed
        add(cards, CardBuilder.create("200063")
                .name("Alvaro, The Scion of Angelica (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Pittsburgh")
                .disciplines("dom pre OBT POT")
                .bleed(2)
                .providedGameAction(VampireWave11AFactories.alvaroAbstainGainBlood()));

        // Amadeo (200064): +1 hunt
        add(cards, CardBuilder.create("200064")
                .name("Amadeo (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani aus pre OBF POT")
                .attributeEffect(Attributes.HUNT_AMOUNT, 1));

        // Ambrogino Giovanni (ADV) (200069): unlock phase remove 7 cards from ash heap to gain 2 blood; MERGED +1 stealth (via VampireSpecialRules)
        add(cards, CardBuilder.create("200069")
                .name("Ambrogino Giovanni (G2 ADV)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus DOM NEC POT THA")
                .advanced()
                .redList()
                .bleed(2)
                .providedGameAction(VampireWave11AFactories.ambroginoAdvUnlockRemoveAsh()));

        add(cards, CardBuilder.create("200068")
                .name("Ambrogino Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_1)
                .disciplines("aus DOM NEC POT THA")
                .bleed(2));

        // Ambrosio Luis Monçada, Plenipotentiary (200070): cannot block & directed actions cost +1 pool (via VampireSpecialRules); discard phase unlock another Lasombra
        add(cards, CardBuilder.create("200070")
                .name("Ambrosio Luis Mon\u00e7ada, Plenipotentiary (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("aus for DOM OBT POT PRE")
                .providedGameAction(VampireWave11AFactories.moncadaDiscardUnlockLasombra()));

        add(cards, CardBuilder.create("200071")
                .name("Amelia (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("CEL POT PRE")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200071", "Amelia: Enter Combat with Cap <= 3 Vampire (+1 Stealth)", 1, 0,
                        (actor, target) -> isVampire().test(actor.game(), target)
                                && target.integerValue(Attributes.CAPACITY, 0).value() <= 3)));

        // Amisa (200074): D action lock a vampire with capacity 8 or more
        add(cards, CardBuilder.create("200074")
                .name("Amisa (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("pre pro OBF SER")
                .gameAction(VampireWave11AFactories.amisaLockCap8()));

        // Anatole, Prophet of Gehenna (200079): master phase look at & shuffle top 5 cards of library; +1 intercept
        add(cards, CardBuilder.create("200079")
                .name("Anatole, Prophet of Gehenna (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for AUS DEM OBF")
                .intercept(1)
                .providedGameAction(VampireWave11AFactories.anatoleMasterShuffleTop5()));

        // Andrea Giovanni (200082): +1 stealth during actions requiring Necromancy [nec] (via VampireSpecialRules)
        add(cards, CardBuilder.create("200082")
                .name("Andrea Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot vic DOM NEC"));

        add(cards, CardBuilder.create("200084")
                .name("Andrei Puxon (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani cel chi for"));

        // Angela Decker (200090): after burned in combat, controller burns 2 pool (via VampireSpecialRules)
        add(cards, CardBuilder.create("200090")
                .name("Angela Decker (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre"));

        // Angela Preston (200091): influence phase lock to unlock another vampire; +1 blood to attempt to block older vampire (via VampireSpecialRules)
        add(cards, CardBuilder.create("200091")
                .name("Angela Preston (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for MEL PRE")
                .providedGameAction(VampireWave11AFactories.angelaPrestonInfluenceUnlock()));

        // Angelica, The Canonicus (200092): during an action discard Master card(s) for +1 intercept each
        add(cards, CardBuilder.create("200092")
                .name("Angelica, The Canonicus (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel obf DOM OBT POT")
                .providedGameAction(VampireWave11AFactories.angelicaDiscardMasterIntercept()));

        // Anisa Marianna Lopez (200096): D action costing 1 pool to burn a predator/prey vampire with capacity < 4
        add(cards, CardBuilder.create("200096")
                .name("Anisa Marianna Lopez (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus FOR NEC QUI")
                .gameAction(VampireWave11AFactories.anisaBurnSmallVamp()));

        add(cards, CardBuilder.create("200098")
                .name("Anka, Priestess of Thorns (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani chi pro")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200098", "Anka: Enter Combat with Lasombra", 0, 0,
                        (actor, target) -> isVampire().test(actor.game(), target)
                                && hasClan("Lasombra").test(actor.game(), target))));

        // Ankla Hotep (200100): rescuing Ankla from torpor costs -2 blood (via VampireSpecialRules); 1 optional press each combat
        add(cards, CardBuilder.create("200100")
                .name("Ankla Hotep (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro CHI FOR OBF PRE")
                .combatEffect(VampireWave11AFactories.anklaOptionalPressCombatEffect()));

        // Antoinette DuChamp (200112): [cel] action cards and strike cards cost +1 blood
        add(cards, CardBuilder.create("200112")
                .name("Antoinette DuChamp (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre")
                .costModifier(VampireWave11AFactories.antoinetteCelExtraBlood()));

        add(cards, CardBuilder.create("200113")
                .name("Anton (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel obf vic ANI AUS")
                .intercept(1));

        // Antonio Delgado (200117): after his political action passes, may unlock during discard phase
        add(cards, CardBuilder.create("200117")
                .name("Antonio Delgado (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Atlanta")
                .disciplines("tha DOM OBT POT")
                .providedGameAction(VampireWave11AFactories.antonioDiscardUnlock()));

        add(cards, CardBuilder.create("200121")
                .name("Anwar (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel obf qui")
                .bloodCursed());

        add(cards, CardBuilder.create("200135")
                .name("Arika (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("aus cel DOM FOR OBF PRE")
                .bleed(3));

        add(cards, CardBuilder.create("200143")
                .name("Artemis (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus cel for DEM OBF"));

        add(cards, CardBuilder.create("201620")
                .name("Ashlesha (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus chi"));

        add(cards, CardBuilder.create("200149")
                .name("Augustus Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(11)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("cel pre AUS DOM NEC POT")
                .bleed(2));

        // Aurora Van Brande, Paladin (200150): innate strike: 1R damage
        add(cards, CardBuilder.create("200150")
                .name("Aurora Van Brande, Paladin (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom for pot OBT")
                .combatEffect(VampireWave11AFactories.auroraRangedStrike()));

        add(cards, CardBuilder.create("200152")
                .name("Ayelea, The Manipulator (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("pre AUS DOM OBT THA"));

        add(cards, CardBuilder.create("200155")
                .name("Aziz, Dammar of Istanbul (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("ser CEL OBF PRE QUI")
                .bloodCursed()
                .strength(2));

        add(cards, CardBuilder.create("200161")
                .name("Badr al-Budur (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom qui OBF")
                .bloodCursed());

        add(cards, CardBuilder.create("200162")
                .name("Bajazet al-Nasir (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel for pre OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200170")
                .name("Barry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for pot san vic")
                .sterile());

        add(cards, CardBuilder.create("200172")
                .name("Bartholomew (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obt AUS MYT NEC"));

        add(cards, CardBuilder.create("200173")
                .name("Basil (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf"));

        add(cards, CardBuilder.create("200179")
                .name("Beast, The Leatherface of Detroit (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani cel OBF POT")
                .strength(2));

        add(cards, CardBuilder.create("200198")
                .name("Billy (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom for AUS"));

        add(cards, CardBuilder.create("200199")
                .name("Bindusara, Historian of the Kindred (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("tha AUS DOM FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200205")
                .name("Blaise (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf vic ANI CEL")
                .strength(2));

        add(cards, CardBuilder.create("200206")
                .name("Blanche Hill (G2)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus FOR OBE")
                .scarce());

        add(cards, CardBuilder.create("200210")
                .name("Blythe Candeleria (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus THA"));

        add(cards, CardBuilder.create("200215")
                .name("Boy Toy (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem"));

        add(cards, CardBuilder.create("200216")
                .name("Brachah (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for CEL PRE"));

        add(cards, CardBuilder.create("200220")
                .name("Bronwen (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("dom obt CEL POT PRE"));

        add(cards, CardBuilder.create("200221")
                .name("Brooke (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom tha"));

        add(cards, CardBuilder.create("200225")
                .name("Bryan Van Duesen (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus pre DOM THA")
                .bleed(2));

        add(cards, CardBuilder.create("200180")
                .name("B\u00e9atrice L'Angou (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom nec MYT"));

        add(cards, CardBuilder.create("200232")
                .name("Cailean (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Detroit")
                .disciplines("dom ANI OBF POT PRE"));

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
                .disciplines("obf pot ANI"));

        add(cards, CardBuilder.create("200236")
                .name("Caliban (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ANI AUS VIC"));

        add(cards, CardBuilder.create("200239")
                .name("Cameron (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom pot"));

        add(cards, CardBuilder.create("200245")
                .name("Carlotta Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom obf NEC POT"));

        add(cards, CardBuilder.create("200251")
                .name("Carter (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel"));

        add(cards, CardBuilder.create("200260")
                .name("Celine Chevalier (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ser"));

        add(cards, CardBuilder.create("200265")
                .name("Chandler Hungerford (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("PRO")
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.INTERCEPT,
                        1,
                        "Chandler Hungerford",
                        host -> host.isInPlay()
                                && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .flatMap(ActionView::actingMinion)
                                        .filter(actor -> !host.id().equals(actor.id())
                                                && hasClan("Gangrel").test(host.game(), actor))
                                        .isPresent())));

        add(cards, CardBuilder.create("200268")
                .name("Chas Giovanni Tello (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM POT"));

        add(cards, CardBuilder.create("200272")
                .name("Christanius Lionel, The Mad Chronicler (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot ANI OBF"));

        add(cards, CardBuilder.create("200273")
                .name("Christine Boscacci (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom vic"));

        add(cards, CardBuilder.create("200275")
                .name("Cicatriz (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ani obf pot"));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200281")
                .name("Claven (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dem obf"));

        add(cards, CardBuilder.create("200289")
                .name("Constanza Vinti (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Rome")
                .disciplines("CEL DOM POT"));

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
                .bleed(2));

        add(cards, CardBuilder.create("200295")
                .name("Count Ormonde (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom pre ser OBF"));

        add(cards, CardBuilder.create("200301")
                .name("Cristofero Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec pot"));

        add(cards, CardBuilder.create("200306")
                .name("Cynthia Ingold (G2)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pre SPI")
                .sterile());

        add(cards, CardBuilder.create("200258")
                .name("C\u00e9leste, The Voice of a Secret (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("mel pre"));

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
                .disciplines("aus cel pot DOM"));

        add(cards, CardBuilder.create("200315")
                .name("Dani (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani"));

        add(cards, CardBuilder.create("200318")
                .name("Danny Larkshill (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf obt pot PRE SER"));

        add(cards, CardBuilder.create("200320")
                .name("Darius Styx (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani tha CHI FOR PRO"));

        add(cards, CardBuilder.create("200323")
                .name("Darrell Boyce, Consul (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("CEL OBF PRO"));

        add(cards, CardBuilder.create("200328")
                .name("Dedefra (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("nec obf SER"));

        add(cards, CardBuilder.create("200331")
                .name("Delilah Monroe (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pre MEL"));

        add(cards, CardBuilder.create("200339")
                .name("Devin Bisley (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic ANI AUS"));

        add(cards, CardBuilder.create("200352")
                .name("Dodd (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom pre CEL"));

        add(cards, CardBuilder.create("200355")
                .name("Dolphin Black (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("AUS DEM OBF"));

        add(cards, CardBuilder.create("200358")
                .name("Dominique (G2 ADV)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dom vic AUS FOR")
                .advanced());

        add(cards, CardBuilder.create("200357")
                .name("Dominique (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dom vic AUS FOR"));

        add(cards, CardBuilder.create("200367")
                .name("Donatien (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel pot AUS PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200369")
                .name("Doris McMillon (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("val"));

        add(cards, CardBuilder.create("200386")
                .name("Dragos (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic ANI AUS"));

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
                .strength(2));

        add(cards, CardBuilder.create("200394")
                .name("Dylan (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus cel dom for pro")
                .bleed(2));

        add(cards, CardBuilder.create("200364")
                .name("D\u00f3nal O'Connor (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Dublin")
                .disciplines("CEL DOM POT"));

        add(cards, CardBuilder.create("200405")
                .name("Egothha (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS FOR NEC"));

        add(cards, CardBuilder.create("200412")
                .name("Elisabetta Romano (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom pro qui tha"));

        add(cards, CardBuilder.create("200416")
                .name("Ellen Fence, the Tracker (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus CEL OBF PRO")
                .gameAction(VampireAbilityFactories.enterCombatAction(
                        "200416", "Ellen Fence: Enter Combat with Locked Predator/Prey Minion", 0, 0,
                        (actor, target) -> isMinion().test(actor.game(), target)
                                && isLocked().test(actor.game(), target)
                                && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, target))));

        add(cards, CardBuilder.create("200426")
                .name("Enzo Giovanni, Pentex Board of Directors (G2 ADV)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pre tha DOM NEC POT")
                .advanced());

        add(cards, CardBuilder.create("200425")
                .name("Enzo Giovanni, Pentex Board of Directors (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pot tha DOM NEC"));

        add(cards, CardBuilder.create("200433")
                .name("Erinyi (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot vis"));

        add(cards, CardBuilder.create("200438")
                .name("Ethan Locke (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Toronto")
                .disciplines("aus cel pot DOM THA"));

        add(cards, CardBuilder.create("200440")
                .name("Etrius (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("pro AUS DOM OBF THA")
                .bleed(3));

        add(cards, CardBuilder.create("200446")
                .name("Evangeline (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("200450")
                .name("Ezmerelda (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(11)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom tha ANI CHI FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200457")
                .name("Faruq (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pot ANI PRO")
                .combatEffect(CombatEffectDefinition.builder("200457:strength")
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .delta(Attributes.STRENGTH, 1, "+1 strength from Faruq"))
                .gameAction(GameActionDefinitionBuilder.create("200457:enter_combat")
                        .name("Faruq: Enter Combat with a Banu Haqim")
                        .action(ActionDefinition.builder("200457:enter_combat")
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "200457:strength"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(isVampire())
                        .usable((game, subject) -> game != null
                                && subject != null
                                && !subject.isContested()
                                && isReadyAndUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isContested()
                                        && isReady().test(game, v)
                                        && hasClan("Banu Haqim").test(game, v)
                                        && !subject.controllerId().equals(v.controllerId())))
                        .argumentValidator(Attributes.TARGET_MINION,
                                (actionView, valueStr) -> StandardGameActions
                                        .minionTargetValidator(allOf(isReady(), hasClan("Banu Haqim")))
                                        .test(actionView, valueStr)
                                        && !actionView.controllerId().equals(
                                                actionView.game()
                                                        .getView(UUID.fromString(valueStr.trim()))
                                                        .controllerId()))));

        add(cards, CardBuilder.create("200459")
                .name("Fatima al-Faqadi (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for CEL OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200465")
                .name("Ferox, The Rock Lord (G2 ADV)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani FOR POT VIS")
                .advanced());

        add(cards, CardBuilder.create("200464")
                .name("Ferox, The Rock Lord (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani FOR POT VIS"));

        add(cards, CardBuilder.create("200466")
                .name("Fida'i (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel qui")
                .bloodCursed()
                .nonUnique());

        add(cards, CardBuilder.create("200467")
                .name("Fidus, The Shrunken Beast (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(4)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for tha vis")
                .slave("Tremere")
                .strength(0));

        add(cards, CardBuilder.create("200474")
                .name("Francesca Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec pot"));

        add(cards, CardBuilder.create("200476")
                .name("Francisco Domingo de Polonia (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("New York")
                .disciplines("pro DOM OBT POT PRE")
                .gameAction(VampireAbilityFactories.burnBloodForBleed(
                        "200476", "Francisco Domingo de Polonia", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200477")
                .name("Franciscus (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        add(cards, CardBuilder.create("200478")
                .name("Fran\u00e7ois Villon (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Paris")
                .disciplines("chi obf pot AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200483")
                .name("Frederick the Weak (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre"));

        add(cards, CardBuilder.create("200490")
                .name("Gabrin (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for ANI CHI"));

        add(cards, CardBuilder.create("200495")
                .name("Gaspare Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec POT")
                .strength(2));

        add(cards, CardBuilder.create("200491")
                .name("Ga\u00ebl Pilet (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi pre FOR MEL"));

        add(cards, CardBuilder.create("200501")
                .name("Genevieve (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("aus dom ANI FOR PRO"));

        add(cards, CardBuilder.create("200506")
                .name("George Frederick (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("nec obf FOR THN"));

        add(cards, CardBuilder.create("200509")
                .name("Gerard (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for obt"));

        add(cards, CardBuilder.create("200513")
                .name("Ghivran Dalaal, The Dead God (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus chi FOR"));

        add(cards, CardBuilder.create("200518")
                .name("Gillespi Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus DOM NEC POT"));

        add(cards, CardBuilder.create("200519")
                .name("Gillian Krader (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dem"));

        add(cards, CardBuilder.create("200520")
                .name("Giotto Verducci (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot pre DAI OBF")
                .infernal());

        add(cards, CardBuilder.create("200522")
                .name("Gisela Harden, The Winnower (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("aus dem FOR NEC"));

        add(cards, CardBuilder.create("200525")
                .name("Gloria Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec DOM"));

        add(cards, CardBuilder.create("200529")
                .name("Goratrix (G2 ADV)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("vic ANI AUS DOM THA")
                .advanced());

        add(cards, CardBuilder.create("200528")
                .name("Goratrix (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic ANI AUS DOM THA")
                .bleed(2));

        add(cards, CardBuilder.create("200534")
                .name("Gratiano (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("obf pot DOM OBT")
                .bleed(2));

        add(cards, CardBuilder.create("200538")
                .name("Greger Anderssen (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Stockholm")
                .disciplines("dom pro AUS OBF"));

        add(cards, CardBuilder.create("200540")
                .name("Greta Kircher (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS CEL PRE"));

        add(cards, CardBuilder.create("200544")
                .name("Guido Lucciano (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obf OBT"));

        add(cards, CardBuilder.create("200551")
                .name("Gustav Mallenhous (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("for obt AUS DOM")
                .bleed(2));

        add(cards, CardBuilder.create("200554")
                .name("Gwendolyn (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("aus tha CEL FOR POT PRE")
                .bleed(3));

        add(cards, CardBuilder.create("200557")
                .name("Haakon Mortensen (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ANI FOR PRO"));

        add(cards, CardBuilder.create("200558")
                .name("Hadrian Garrick (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pre")
                .strength(2));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200566")
                .name("Hannibal (G2 ADV)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel dom AUS DEM OBF")
                .advanced());

        add(cards, CardBuilder.create("200565")
                .name("Hannibal (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel dom AUS DEM OBF"));

        add(cards, CardBuilder.create("200567")
                .name("Hannigan (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom AUS THA"));

        add(cards, CardBuilder.create("200569")
                .name("Harika Guljan (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200573")
                .name("Harrod (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("aus pre ANI CEL OBF POT")
                .bleed(3));

        add(cards, CardBuilder.create("200583")
                .name("Heinrick Schlempt (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("tha"));

        add(cards, CardBuilder.create("200594")
                .name("Hesha Ruhadze (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani obf pre SER"));

        add(cards, CardBuilder.create("200597")
                .name("High Priest Angra Mainyu (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dem ser DAI OBF PRE")
                .infernal());

        add(cards, CardBuilder.create("200603")
                .name("Horatio (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic"));

        add(cards, CardBuilder.create("200607")
                .name("Howler (G2)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf ANI PRE SPI")
                .sterile()
                .strength(2));

        add(cards, CardBuilder.create("200609")
                .name("Huang, Blood Cultist (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pro")
                .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                        "200609", "Huang, Blood Cultist", "Gangrel antitribu")));

        add(cards, CardBuilder.create("200610")
                .name("Hugo (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre vic POT"));

        add(cards, CardBuilder.create("200611")
                .name("Huitzilopochtli (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DAI DOM OBF POT PRE")
                .infernal()
                .bleed(2));

        add(cards, CardBuilder.create("200614")
                .name("Husamettin (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pre CEL OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200616")
                .name("Ian Forestal (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("AUS DOM THA"));

        add(cards, CardBuilder.create("200617")
                .name("Ian Wallingford (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus CEL PRE"));

        add(cards, CardBuilder.create("200620")
                .name("Idalia, Prophet of Guadalajara (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem AUS"));

        add(cards, CardBuilder.create("200622")
                .name("Ignacio, The Black Priest (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obt pot"));

        add(cards, CardBuilder.create("200626")
                .name("Iliana (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("tha DOM FOR PRO")
                .attributeEffect(Attributes.CONTRACTS_FORBIDDEN, 1));

        add(cards, CardBuilder.create("200628")
                .name("Ilse (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pro POT SAN")
                .sterile());

        add(cards, CardBuilder.create("200631")
                .name("Imogen (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Miami")
                .disciplines("obf pro vic AUS DEM"));

        add(cards, CardBuilder.create("200634")
                .name("Ingrid Rossler (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Geneva")
                .disciplines("dom ANI FOR PRO")
                .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2));

        add(cards, CardBuilder.create("200635")
                .name("Ingrid Russo (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for DOM"));

        add(cards, CardBuilder.create("200637")
                .name("Intisar (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot OBF PRE SER"));

        add(cards, CardBuilder.create("200643")
                .name("Isabel Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot DOM NEC"));

        add(cards, CardBuilder.create("200642")
                .name("Isabel de Leon (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS"));

        add(cards, CardBuilder.create("200647")
                .name("Itzahk Levine (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("200649")
                .name("Ivan Krenyenko (G2 ADV)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI CHI FOR POT")
                .advanced()
                .bleed(2));

        add(cards, CardBuilder.create("200648")
                .name("Ivan Krenyenko (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI CHI FOR POT")
                .strength(2));

        add(cards, CardBuilder.create("200652")
                .name("Jack (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot san")
                .sterile()
                .strength(2));

        add(cards, CardBuilder.create("200654")
                .name("Jack Dawson (G2 ADV)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec qui thn FOR OBF")
                .advanced());

        add(cards, CardBuilder.create("200653")
                .name("Jack Dawson (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec qui thn FOR OBF"));

        add(cards, CardBuilder.create("200659")
                .name("Jacko (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt CEL POT PRE"));

        add(cards, CardBuilder.create("200662")
                .name("Jacob Bragg (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel pot"));

        add(cards, CardBuilder.create("200666")
                .name("Jalal Sayad (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot CEL QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200670")
                .name("Jan Pieterzoon (G2 ADV)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("pot pre DOM FOR")
                .advanced());

        add(cards, CardBuilder.create("200669")
                .name("Jan Pieterzoon (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre DOM FOR")
                .bleed(2));

        add(cards, CardBuilder.create("200681")
                .name("Javier Montoya (G2 ADV)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("ani cel AUS PRE THA")
                .advanced());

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
                .bleed(2));

        add(cards, CardBuilder.create("200697")
                .name("Jerry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot SAN")
                .sterile());

        add(cards, CardBuilder.create("200700")
                .name("Jessica (G2 ADV)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("AUS CEL OBT PRE")
                .advanced());

        add(cards, CardBuilder.create("200699")
                .name("Jessica (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("AUS CEL OBT PRE"));

        add(cards, CardBuilder.create("200705")
                .name("Jimmy Dunn (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for CEL POT"));

        add(cards, CardBuilder.create("200709")
                .name("Joaquina Amaya (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI CHI FOR"));

        add(cards, CardBuilder.create("200718")
                .name("Jorge De La Muerte, The Agent (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel for nec OBF THN"));

        add(cards, CardBuilder.create("200719")
                .name("Josef (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani obf obt"));

        add(cards, CardBuilder.create("200727")
                .name("Jost Werner (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani AUS PRE")
                .stealth(1));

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

        add(cards, CardBuilder.create("200732")
                .name("Judah (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani dom POT"));

        add(cards, CardBuilder.create("200734")
                .name("Julia Prima (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus myt DOM OBT"));

        add(cards, CardBuilder.create("200735")
                .name("Julian Sanders (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot CEL PRE"));

        add(cards, CardBuilder.create("200737")
                .name("Julius (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("qui ser"));

        add(cards, CardBuilder.create("200745")
                .name("Kalinda (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("tha CEL OBF")
                .bloodCursed());

        add(cards, CardBuilder.create("200751")
                .name("Kanimana Belghazi (G2)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro AUS DOM NEC")
                .scarce());

        add(cards, CardBuilder.create("200752")
                .name("Kanya Akhtar (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel")
                .bloodCursed());

        add(cards, CardBuilder.create("200755")
                .name("Karl (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre san FOR POT")
                .sterile());

        add(cards, CardBuilder.create("200760")
                .name("Kassiym Malikhair (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom for MYT OBT"));

        add(cards, CardBuilder.create("200761")
                .name("Katarina (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Glasgow")
                .disciplines("pot pro ANI FOR")
                .attributeEffect(StandardCardsVampiresGroup6.intDeltaEffect(
                        Attributes.BLEED_AMOUNT,
                        1,
                        "Katarina",
                        host -> host.isInPlay()
                                && !host.isContested()
                                && host.game() != null
                                && host.game().view().currentAction()
                                        .filter(a -> a.actionKind() == ActionKind.BLEED
                                                && host.id().equals(a.actingMinionId()))
                                        .flatMap(ActionView::effectiveTargetPlayerId)
                                        .filter(targetPlayerId -> host.game().views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isReady().test(host.game(), v)
                                                && targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && hasClan("Ravnos").test(host.game(), v)))
                                        .isPresent())));

        add(cards, CardBuilder.create("200770")
                .name("Kemintiri (G2 ADV)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom OBF PRE SER THA")
                .advanced()
                .redList()
                .stealth(1));

        add(cards, CardBuilder.create("200769")
                .name("Kemintiri (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom OBF PRE SER THA"));

        add(cards, CardBuilder.create("200771")
                .name("Kendrick (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("aus obf ANI POT"));

        add(cards, CardBuilder.create("200773")
                .name("Kephamos, High Priest of Marrakech (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom obf pre SER")
                .bleed(2));

        add(cards, CardBuilder.create("200774")
                .name("Kervos, The Lieutenant (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus val"));

        add(cards, CardBuilder.create("200777")
                .name("Khalil Anvari (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pre ser"));

        add(cards, CardBuilder.create("200778")
                .name("Khalil Ravana (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for pre CHI"));

        add(cards, CardBuilder.create("200780")
                .name("Khay'tall, Snake of Eden (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus DOM OBF PRE SER"));

        add(cards, CardBuilder.create("200782")
                .name("Kij Dansky (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("obt AUS DOM THA"));

        add(cards, CardBuilder.create("200786")
                .name("Kite (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf pre AUS DEM")
                .intercept(1));

        add(cards, CardBuilder.create("200788")
                .name("Klaus van der Veken (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Amsterdam")
                .disciplines("aus obf tha CEL PRE"));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200791")
                .name("Korah (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ani AUS DEM OBF"));

        add(cards, CardBuilder.create("200792")
                .name("Kostantin, Baro of the Caravan (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom ANI CHI FOR"));

        add(cards, CardBuilder.create("200793")
                .name("Krassimir (G2)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec pre POT TEM")
                .scarce());

        add(cards, CardBuilder.create("200796")
                .name("Kurt Strauss (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus tha DOM"));

        add(cards, CardBuilder.create("200797")
                .name("Kyle Strathcona, Cardinal of Canada (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("for AUS DOM POT PRE"));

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

        add(cards, CardBuilder.create("200811")
                .name("Lambach (G2 ADV)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("pre ANI AUS DOM VIC")
                .advanced());

        add(cards, CardBuilder.create("200810")
                .name("Lambach (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("pre ANI AUS DOM VIC")
                .strength(2));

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

        add(cards, CardBuilder.create("200824")
                .name("Le Dinh Tho (G2)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom NEC")
                .scarce());

        add(cards, CardBuilder.create("200826")
                .name("Leandro (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("cel dom AUS OBF PRE")
                .bleed(3));

        add(cards, CardBuilder.create("200830")
                .name("Lena Rowe (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus obf pre"));

        add(cards, CardBuilder.create("200832")
                .name("Leon (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for"));

        add(cards, CardBuilder.create("200842")
                .name("Lisette Vizquel (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("pro DOM POT"));

        add(cards, CardBuilder.create("200843")
                .name("Lithrac (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for thn OBF"));

        add(cards, CardBuilder.create("200844")
                .name("Little Tailor of Prague (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem ANI AUS VIC")
                .bleed(2));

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

        add(cards, CardBuilder.create("200875")
                .name("Lucita (G2 ADV)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel pot DOM FOR OBT")
                .advanced());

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

        add(cards, CardBuilder.create("200889")
                .name("Luther (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for obt pro ANI"));

        add(cards, CardBuilder.create("200819")
                .name("L\u00e1z\u00e1r Dobrescu (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(3)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for"));

        add(cards, CardBuilder.create("200898")
                .name("Magdelena Schaefer (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(2)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("THA"));

        add(cards, CardBuilder.create("200899")
                .name("Makarios, The Seducer (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS PRE SER")
                .bleed(2));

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
                .bleed(2));

        add(cards, CardBuilder.create("200911")
                .name("March Halcyon (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for"));

        add(cards, CardBuilder.create("200913")
                .name("Marciana Giovanni, Investigator (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom"));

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
                .strength(2));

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

        add(cards, CardBuilder.create("200948")
                .name("Mary the Black (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel obf pot DAI PRE")
                .infernal());

        add(cards, CardBuilder.create("200960")
                .name("Matteus, Flesh Sculptor (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("AUS CEL PRE VIC"));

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

        add(cards, CardBuilder.create("200969")
                .name("Melek (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pre OBF QUI")
                .bloodCursed());

        add(cards, CardBuilder.create("200972")
                .name("Melisande (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("tha AUS CEL DOM PRE"));

        add(cards, CardBuilder.create("200978")
                .name("Mercy, Knight Inquisitor (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel dom pre AUS"));

        add(cards, CardBuilder.create("200980")
                .name("Meshenka (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ANI AUS VIC"));

        add(cards, CardBuilder.create("200989")
                .name("Miller Delmardigan, Teacher of Bahari (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("aus pro CEL PRE")
                .strength(2));

        add(cards, CardBuilder.create("200994")
                .name("Mirembe Kabbada (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("ani PRO SER"));

        add(cards, CardBuilder.create("200995")
                .name("Miriam Benyona (G2)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for obe AUS")
                .scarce());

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

        add(cards, CardBuilder.create("201017")
                .name("Muaziz, Archon of Ulugh Beg (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom for THA"));

        add(cards, CardBuilder.create("201022")
                .name("Murat (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Istanbul")
                .disciplines("ser OBF POT"));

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

        add(cards, CardBuilder.create("201520")
                .name("Nefertiti (G2 ADV)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot DOM OBF PRE SER")
                .advanced());

        add(cards, CardBuilder.create("201042")
                .name("Nefertiti (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel pot DOM OBF PRE SER")
                .bleed(2));

        add(cards, CardBuilder.create("201045")
                .name("Nehsi (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus for OBF PRE PRO SER"));

        add(cards, CardBuilder.create("201047")
                .name("Nepata (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf pre ser"));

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

        add(cards, CardBuilder.create("201060")
                .name("Nikolaus Vermeulen (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Brussels")
                .disciplines("ani for obf POT"));

        add(cards, CardBuilder.create("201067")
                .name("Nu, The Pillar (G2)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus pro POT PRE TEM")
                .scarce());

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

        add(cards, CardBuilder.create("201079")
                .name("Omaya (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pro ANI AUS FOR"));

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

    private static void registerPart5(Map<String, Card> cards) {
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
                .strength(2));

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

        add(cards, CardBuilder.create("201098")
                .name("Patrizia Giovanni, Collector of Secrets (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec qui tha"));

        add(cards, CardBuilder.create("201101")
                .name("Paul DiCarlo, The Alpha (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot"));

        add(cards, CardBuilder.create("201114")
                .name("Peter Blaine (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for"));

        add(cards, CardBuilder.create("201117")
                .name("Petru Sipos (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for CHI SER"));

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

        add(cards, CardBuilder.create("201127")
                .name("Pochtli (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel dom NEC OBF POT"));

        add(cards, CardBuilder.create("201136")
                .name("Pugfar (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus for vis POT")
                .slave("Tremere antitribu"));

        add(cards, CardBuilder.create("201137")
                .name("Qadir ul-Ghani (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec tha CEL OBF QUI")
                .bloodCursed()
                .bleed(2));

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

        add(cards, CardBuilder.create("201140")
                .name("Quentin (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel obt AUS DOM FOR"));

        add(cards, CardBuilder.create("201143")
                .name("Qufur am-Heru (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel tha OBF PRE SER"));

        add(cards, CardBuilder.create("201146")
                .name("Quira, The Bitch Queen (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt tha AUS OBF")
                .bleed(2));

        add(cards, CardBuilder.create("201149")
                .name("Radeyah (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre CEL"));

        add(cards, CardBuilder.create("201152")
                .name("Rafaele Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel obf NEC")
                .bleed(2));

        add(cards, CardBuilder.create("201153")
                .name("Raful al-Zarqa (G2)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom nec obf AUS")
                .scarce());

        add(cards, CardBuilder.create("201157")
                .name("Ramiro (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obt vic"));

        add(cards, CardBuilder.create("201159")
                .name("Ramona (G2 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(4)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for pro")
                .advanced());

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

        add(cards, CardBuilder.create("201171")
                .name("Rebekka, Chantry Elder of Munich (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pot AUS PRE THA"));

        add(cards, CardBuilder.create("201173")
                .name("Reg Driscoll (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus for pre OBF THN")
                .bleed(2));

        add(cards, CardBuilder.create("201174")
                .name("Regilio, The Seeker of Akhenaten (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

        add(cards, CardBuilder.create("201175")
                .name("Regina Giovanni, The Right Hand of Augustus (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("aus for DOM NEC POT"));

        add(cards, CardBuilder.create("201178")
                .name("Remilliard, Devout Crusader (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre AUS"));

        add(cards, CardBuilder.create("201182")
                .name("Reverend Blackwood (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("obf DOM THA"));

        add(cards, CardBuilder.create("201184")
                .name("Rex, The Necronomist (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot pro vic"));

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

        add(cards, CardBuilder.create("201190")
                .name("Rigby, Crusade Vanguard (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus pot CEL PRE"));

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
                .bleed(2));

        add(cards, CardBuilder.create("201228")
                .name("Samantha (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("ani tha CEL OBF PRO"));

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

        add(cards, CardBuilder.create("201236")
                .name("Saqqaf, Keeper of the Grand Temple of Set (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel for OBF PRE SER"));

        add(cards, CardBuilder.create("201237")
                .name("Sarah Brando (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("CEL"));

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
                .advanced());

        add(cards, CardBuilder.create("201242")
                .name("Sarrasine (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus nec ser OBF PRE"));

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
                .advanced());

        add(cards, CardBuilder.create("201244")
                .name("Sascha Vykos, The Angel of Caine (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("ani dom AUS THA VIC"));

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

        add(cards, CardBuilder.create("201286")
                .name("Sigrid Bekker (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre AUS"));

        add(cards, CardBuilder.create("201288")
                .name("Silvia Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for vic ANI DOM NEC POT")
                .strength(2));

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

        add(cards, CardBuilder.create("201310")
                .name("Spiridonas (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Athens")
                .disciplines("pot pre DOM THA"));

        add(cards, CardBuilder.create("201311")
                .name("Spleen, Georgio Gutterpunk (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani chi"));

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

        add(cards, CardBuilder.create("201327")
                .name("Sutekh, The Dark God (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(11)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("cel pot NEC OBF PRE SER")
                .bleed(2));

        add(cards, CardBuilder.create("201331")
                .name("Synesios (G2)")
                .type("Vampire")
                .clan("True Brujah")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("obf ser POT PRE TEM")
                .scarce());
    }

    private static void registerPart6(Map<String, Card> cards) {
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
                .redList());

        add(cards, CardBuilder.create("201344")
                .name("Tariq, The Silent (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel AUS FOR OBF QUI"));

        add(cards, CardBuilder.create("201353")
                .name("Tegyrius, Vizier (G2 ADV)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("AUS CEL FOR PRE QUI")
                .bloodCursed()
                .advanced());

        add(cards, CardBuilder.create("201352")
                .name("Tegyrius, Vizier (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS CEL FOR QUI")
                .bloodCursed()
                .strength(2));

        add(cards, CardBuilder.create("201355")
                .name("Tereza Rostas (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani aus pot CHI FOR"));

        add(cards, CardBuilder.create("201357")
                .name("Terrence (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus vic"));

        add(cards, CardBuilder.create("201359")
                .name("Terry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom san POT")
                .sterile());

        add(cards, CardBuilder.create("200167")
                .name("The Baron (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom FOR NEC OBF THN")
                .bleed(2));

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

        add(cards, CardBuilder.create("201363")
                .name("Theo Bell (G2 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom CEL POT PRE")
                .advanced()
                .strength(2));

        add(cards, CardBuilder.create("201362")
                .name("Theo Bell (G2)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom pre POT"));

        add(cards, CardBuilder.create("201364")
                .name("Theron (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for obt AUS DEM OBF"));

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

        add(cards, CardBuilder.create("201367")
                .name("Thomas Steed, The Angry (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus val"));

        add(cards, CardBuilder.create("201378")
                .name("Tom (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pot san")
                .sterile());

        add(cards, CardBuilder.create("201380")
                .name("Tommy (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani pot"));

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

        add(cards, CardBuilder.create("201400")
                .name("Ublo-Satha (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel FOR POT VIS")
                .slave("Tremere"));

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
                .bleed(2));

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

        add(cards, CardBuilder.create("201427")
                .name("Vasantasena (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom pot AUS DEM OBF")
                .bleed(2));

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

        add(cards, CardBuilder.create("201439")
                .name("Victor Gerard (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(2)
                .sect(Sect.CAMARILLA)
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

        add(cards, CardBuilder.create("201443")
                .name("Victoria (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS"));

        add(cards, CardBuilder.create("201444")
                .name("Victoria Ash (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel dom PRE"));

        add(cards, CardBuilder.create("201448")
                .name("Vincent Day, Paladin and Paragon (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dom for pot tha"));

        add(cards, CardBuilder.create("201449")
                .name("Violet Tremain (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("dom pre tha vic"));

        add(cards, CardBuilder.create("201451")
                .name("Virgil (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("cel AUS DEM OBF"));

        add(cards, CardBuilder.create("201455")
                .name("Vittorio Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for nec pot"));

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

        add(cards, CardBuilder.create("201460")
                .name("Vulture (G2)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(2)
                .sect(Sect.ANARCH)
                .disciplines("for pre ANI POT PRO"));

        add(cards, CardBuilder.create("201464")
                .name("Watenda (G2)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("obf"));

        add(cards, CardBuilder.create("201466")
                .name("Wendy Wade (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani aus"));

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

        add(cards, CardBuilder.create("201473")
                .name("Wolf Valentine (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for VAL"));

        add(cards, CardBuilder.create("201475")
                .name("Wren (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel obf pro"));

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

        add(cards, CardBuilder.create("201488")
                .name("Yong-Sun, Harmonist (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("aus ANI OBF POT THA"));

        add(cards, CardBuilder.create("201490")
                .name("Yorik (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem obf"));

        add(cards, CardBuilder.create("201495")
                .name("Yusuf, Scribe of Alamut (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus obf qui CEL")
                .bloodCursed());

        add(cards, CardBuilder.create("201497")
                .name("Zachary (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for pre CEL OBF PRO"));

        add(cards, CardBuilder.create("201500")
                .name("Zahir, Hand of the Silsila (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("qui tha CEL OBF")
                .bloodCursed());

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
