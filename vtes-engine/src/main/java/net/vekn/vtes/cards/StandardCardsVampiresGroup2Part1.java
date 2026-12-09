package net.vekn.vtes.cards;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave11AFactories;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.effects.VampireWave11CFactories;
import net.vekn.vtes.effects.VampireWave11DFactories;
import net.vekn.vtes.effects.VampireWave11EFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry shard 1 (parts 1-3) for standard Vampire crypt cards of Group 2.
 */
final class StandardCardsVampiresGroup2Part1 {

    /** Boolean flag on {@code Agaitas} ({@code 200019}) opting to draw the next card replacement from prey's library. */
    static final String AGAITAS_PREY_DRAW_ARMED = "agaitasPreyDrawArmed";

    /** Boolean flag marking a card drawn from prey's library face-up in front of {@code Agaitas}'s controller. */
    static final String AGAITAS_FACE_UP = "agaitasFaceUp";

    private StandardCardsVampiresGroup2Part1() {
    }

    static void registerPart1(Map<String, Card> cards) {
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

        // Agaitas, The Scholar of Antiquities (200019): optional card replacement drawn face-up from prey's library into hand
        add(cards, CardBuilder.create("200019")
                .name("Agaitas, The Scholar of Antiquities (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for AUS NEC")
                .providedGameAction(agaitasArmPreyDraw())
                .providedGameAction(agaitasDrawFromPreyLibrary()));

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

        // Al-Ashrad, Amr of Alamut (ADV) (200036): round-1 [tha] strikes (VampireCombatRules); blood cursed; [MERGED] Banu Haqim Inner Circle (CardRequirements/VampireReferendumRules) +1 bleed (VampireActionRules)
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

        // Arika (200135): prey's unlock phase taxes prey's locations (1 pool or burn) via VampireLifecycleRules; +2 bleed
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
                .bleed(2)
                .gameAction(VampireWave11FFactories.augustusReviveAction()));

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
                .disciplines("pre AUS DOM OBT THA")
                .gameAction(VampireWave11FFactories.ayeleaStealTremereAntiAction()));

        // Aziz, Dammar of Istanbul (200155): status counter on opposing vampire burned in combat; +1 vote per counter (via VampireLifecycleRules/VampireReferendumRules)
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

        // Bajazet al-Nasir (200162): once/combat burn 1 blood for aggravated hand strikes this round
        add(cards, CardBuilder.create("200162")
                .name("Bajazet al-Nasir (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel for pre OBF QUI")
                .bloodCursed()
                .providedGameAction(VampireWave11BFactories.bajazetAggHandStrike()));

        // Barry (200170): +1 strength vs ally or younger vampire (via VampireCombatRules); Sterile
        add(cards, CardBuilder.create("200170")
                .name("Barry (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for pot san vic")
                .sterile());

        // Bartholomew (200172): if unlocked at start of controller's turn, +1 pool (via VampireLifecycleRules)
        add(cards, CardBuilder.create("200172")
                .name("Bartholomew (G2)")
                .type("Vampire")
                .clan("Kiasyd")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obt AUS MYT NEC"));

        // Basil (200173): older vampires get +1 strength in combat with Basil (via VampireCombatRules)
        add(cards, CardBuilder.create("200173")
                .name("Basil (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(1)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf"));

        // Beast, The Leatherface of Detroit (200179): cannot play action cards or have equipment/retainers (via VampireActionRules); D enter combat with any other Methuselah's minion
        add(cards, CardBuilder.create("200179")
                .name("Beast, The Leatherface of Detroit (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani cel OBF POT")
                .strength(2)
                .gameAction(VampireWave11BFactories.beastEnterCombatAny()));

        add(cards, CardBuilder.create("200198")
                .name("Billy (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom for AUS"));

        // Bindusara, Historian of the Kindred (200199): search library for Arcane Library / Elder Library / Fragment of the Book of Nod
        add(cards, CardBuilder.create("200199")
                .name("Bindusara, Historian of the Kindred (G2)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("tha AUS DOM FOR PRE")
                .bleed(2)
                .gameAction(VampireWave11BFactories.bindusaraSearchLibraryMaster()));

        add(cards, CardBuilder.create("200205")
                .name("Blaise (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf vic ANI CEL")
                .strength(2));

        // Blanche Hill (200206): once/turn unlock after successfully hunting; Scarce
        add(cards, CardBuilder.create("200206")
                .name("Blanche Hill (G2)")
                .type("Vampire")
                .clan("Salubri")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus FOR OBE")
                .scarce()
                .providedGameAction(VampireWave11BFactories.blancheHuntUnlock()));

        // Blythe Candeleria (200210): -1 strength vs Malkavian (via VampireCombatRules)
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

        // Bronwen (200220): once/combat strike: dodge
        add(cards, CardBuilder.create("200220")
                .name("Bronwen (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("dom obt CEL POT PRE")
                .combatEffect(VampireWave11BFactories.bronwenDodgeCombatEffect()));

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

        // Cailean (200232): before range, set range for the round and skip Determine Range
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
                .providedGameAction(VampireWave11BFactories.caileanSetRange()));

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

        // Calebros, The Martyr (200235): older Camarilla vampire controlled by another Methuselah may steal Prince of New York title (unblockable by Calebros)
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
                .providedGameAction(VampireWave11BFactories.calebrosStealPrinceTitle()));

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

        // Carlotta Giovanni (200245): +1 stealth action costing 1 blood to exchange 1 card in hand for 1 library card in ash heap
        add(cards, CardBuilder.create("200245")
                .name("Carlotta Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom obf NEC POT")
                .gameAction(VampireWave11BFactories.carlottaExchangeHandAsh()));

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

        // Chas Giovanni Tello (200268): +1 strength vs titled vampire (VampireCombatRules)
        add(cards, CardBuilder.create("200268")
                .name("Chas Giovanni Tello (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("DOM POT")
                .providedGameAction(VampireWave11FFactories.chasCancelAction()));

        // Christanius Lionel, The Mad Chronicler (200272): +1 hand size while ready (via VampireLifecycleRules)
        add(cards, CardBuilder.create("200272")
                .name("Christanius Lionel, The Mad Chronicler (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot ANI OBF"));

        // Christine Boscacci (200273): -1 intercept during bleed actions (via VampireActionRules)
        add(cards, CardBuilder.create("200273")
                .name("Christine Boscacci (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom vic"));

        // Cicatriz (200275): +1 discard phase action while ready (via VampireLifecycleRules)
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

    static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200281")
                .name("Claven (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("aus dem obf"));

        // Constanza Vinti (200289): +2 bleed vs controller of ready Ventrue (via VampireActionRules)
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

        // Cornelius Ottavio (200291): +1 bleed; +1 additional bleed vs controller of ready non-Camarilla vampire (via VampireActionRules)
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

        // Cynthia Ingold (200306): Sabbat; +1 strength in combat with a Camarilla vampire (via VampireCombatRules); Sterile
        add(cards, CardBuilder.create("200306")
                .name("Cynthia Ingold (G2)")
                .type("Vampire")
                .clan("Ahrimane")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani for pre SPI")
                .sterile());

        // Céleste, The Voice of a Secret (200258): +1 bleed vs controller of ready Toreador; -1 intercept during bleed actions (via VampireActionRules)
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

        // Damaskenos, Herald of Leandro (200310): Prince of Cairo / Malkavian Justicar Ministry blood burn (VampireLifecycleRules)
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

        // Danny Larkshill (200318): +1 strength in combat with a younger vampire (via VampireCombatRules)
        add(cards, CardBuilder.create("200318")
                .name("Danny Larkshill (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf obt pot PRE SER"));

        // Darius Styx (200320): D action look at 1 random card from another Methuselah's hand; if equipment or retainer, put on Darius
        add(cards, CardBuilder.create("200320")
                .name("Darius Styx (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(9)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani tha CHI FOR PRO")
                .gameAction(VampireWave11CFactories.dariusLookHandStealAction()));

        add(cards, CardBuilder.create("200323")
                .name("Darrell Boyce, Consul (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("CEL OBF PRO"));

        // Dedefra (200328): Independent; +1 strength in combat with a Camarilla vampire (via VampireCombatRules)
        add(cards, CardBuilder.create("200328")
                .name("Dedefra (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec obf SER"));

        // Delilah Monroe (200331): -1 intercept against older vampires (via VampireActionRules)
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

        // Dominique (ADV) (200358): unlock phase burn controlled location to gain X pool = printed cost; MERGED Anarch Baron of Paris
        add(cards, CardBuilder.create("200358")
                .name("Dominique (G2 ADV)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dom vic AUS FOR")
                .advanced()
                .attributeEffect(VampireWave11CFactories.dominiqueAdvMergedAnarchSect())
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Dominique (ADV) [MERGED: Baron of Paris]"))
                .attributeEffect(VampireWave11CFactories.dominiqueAdvMergedCityParis())
                .providedGameAction(VampireWave11CFactories.dominiqueAdvBurnLocationForPool()));

        // Dominique (200357): D action place vandal counter on a location; burn when counters reach printed cost (or 1 if costless)
        add(cards, CardBuilder.create("200357")
                .name("Dominique (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dom vic AUS FOR")
                .gameAction(VampireWave11CFactories.dominiqueVandalLocationAction()));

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
                .gameAction(VampireWave11FFactories.donatienBleedFailedBleederAction()));

        add(cards, CardBuilder.create("200369")
                .name("Doris McMillon (G2)")
                .type("Vampire")
                .clan("Salubri antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("val"));

        // Dragos (200386): does not burn blood to pay the cost of combat cards he plays
        add(cards, CardBuilder.create("200386")
                .name("Dragos (G2)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic ANI AUS")
                .costModifier(VampireWave11CFactories.dragosCombatCostModifier()));

        // Dylan (ADV) (200395): +1 stealth when bleeding (via VampireActionRules); +1 strength; Red List; Infernal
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

        // Dónal O'Connor (200364): any vampire blocking Dónal burns 1 blood before combat begins (via VampireActionRules)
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

        // Egothha (200405): unlock phase prey burns top library card; if Master, Egothha gains 1 blood (via VampireLifecycleRules)
        add(cards, CardBuilder.create("200405")
                .name("Egothha (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS FOR NEC"));

        // Elisabetta Romano (200412): +1 bleed vs Methuselah controlling a ready Ministry (via VampireActionRules)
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

        // Enzo Giovanni (ADV) (200426): polling step burn 1 blood for +4 votes against; MERGED failed referendum burns 1 prey pool (via VampireReferendumRules)
        add(cards, CardBuilder.create("200426")
                .name("Enzo Giovanni, Pentex Board of Directors (G2 ADV)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pre tha DOM NEC POT")
                .advanced()
                .providedGameAction(VampireWave11CFactories.enzoAdvBurnForAgainstVotes()));

        // Enzo Giovanni, Pentex Board of Directors (200425): +1 intercept vs non-Prince/Justicar/Inner Circle political actions (VampireActionRules)
        add(cards, CardBuilder.create("200425")
                .name("Enzo Giovanni, Pentex Board of Directors (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani pot tha DOM NEC")
                .allowsCrossTableBlock((game, action, minion) ->
                        action != null
                                && action.actionKind() == ActionKind.POLITICAL
                                && action.actingMinion()
                                        .filter(actor -> !minion.controllerId().equals(actor.controllerId()))
                                        .filter(actor -> CardRequirements.isVampire().test(game, actor))
                                        .isPresent()));

        // Erinyi (200433): -1 strength in combat with a Gangrel antitribu (via VampireCombatRules); Flight
        add(cards, CardBuilder.create("200433")
                .name("Erinyi (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(3)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot vis")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR));

        // Ethan Locke (200438): D action steal a Discipline master card from another vampire if Ethan does not possess superior of that Discipline
        add(cards, CardBuilder.create("200438")
                .name("Ethan Locke (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(9)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.ARCHBISHOP)
                .city("Toronto")
                .disciplines("aus cel pot DOM THA")
                .gameAction(VampireWave11CFactories.ethanStealDisciplineAction()));

        // Etrius (200440): +1 stealth D action steal up to 3 blood from a Tremere vampire; +2 bleed
        add(cards, CardBuilder.create("200440")
                .name("Etrius (G2)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("pro AUS DOM OBF THA")
                .bleed(3)
                .gameAction(VampireWave11CFactories.etriusStealBloodTremereAction()));

        add(cards, CardBuilder.create("200446")
                .name("Evangeline (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel pot pre"));

        // Ezmerelda (200450): unlock phase remove Ezmerelda from game to gain 11 pool; +1 bleed
        add(cards, CardBuilder.create("200450")
                .name("Ezmerelda (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(11)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .title(Title.VOTES_2)
                .disciplines("dom tha ANI CHI FOR PRE")
                .bleed(2)
                .providedGameAction(VampireWave11CFactories.ezmereldaRemoveForPool()));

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
                .bloodCursed()
                .providedGameAction(VampireWave11FFactories.fatimaBeforeRangeEquipWeapon()));

        // Ferox, The Rock Lord (ADV) (200465): opposing combatant cannot play [nec]/[tha] (via VampireLifecycleRules); cannot diablerize & MERGED +1 intercept on directed actions (via VampireActionRules); Flight
        add(cards, CardBuilder.create("200465")
                .name("Ferox, The Rock Lord (G2 ADV)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani FOR POT VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .advanced());

        // Ferox, The Rock Lord (200464): D enter combat with Nosferatu; younger vampires burn 1 blood to block & cannot commit diablerie (via VampireActionRules); Flight
        add(cards, CardBuilder.create("200464")
                .name("Ferox, The Rock Lord (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani FOR POT VIS")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
                .gameAction(VampireWave11CFactories.feroxEnterCombatNosferatuAction()));

        // Fida'i (200466): does not unlock as normal (VampireLifecycleRules); unlock by burning 1 blood from a ready controlled Banu Haqim (cap >= 7)
        add(cards, CardBuilder.create("200466")
                .name("Fida'i (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(2)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel qui")
                .bloodCursed()
                .nonUnique()
                .providedGameAction(VampireWave11GFactories.fidaiUnlockByElderBanuHaqim()));

        // Fidus, The Shrunken Beast (200467): +1 stealth on undirected actions (via VampireActionRules); -1 strength; Flight
        add(cards, CardBuilder.create("200467")
                .name("Fidus, The Shrunken Beast (G2)")
                .type("Vampire")
                .clan("Gargoyle")
                .capacity(4)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("for tha vis")
                .discipline(Disciplines.FLIGHT, DisciplineLevel.INFERIOR)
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

        // Franciscus (200477): burned without going into torpor if taking > 3 damage in a single combat (VampireCombatRules)
        add(cards, CardBuilder.create("200477")
                .name("Franciscus (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        // François Villon (200478): +1 stealth D action steal up to 2 blood from a younger vampire; +1 bleed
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
                .bleed(2)
                .gameAction(VampireWave11CFactories.francoisStealBloodYoungerAction()));

        add(cards, CardBuilder.create("200483")
                .name("Frederick the Weak (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre"));

        // Gabrin (200490): [chi] cards cost 1 fewer blood; +1 stealth D action lock an ally or younger vampire
        add(cards, CardBuilder.create("200490")
                .name("Gabrin (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dom for ANI CHI")
                .costModifier(VampireAbilityFactories.selfDisciplineCostMinusOne("200490", "chi", false))
                .gameAction(VampireWave11DFactories.gabrinLockAllyOrYoungerAction()));

        // Gaspare Giovanni (200495): master phase burn 2 blood to move vampire from ash heap to top of crypt; +1 strength
        add(cards, CardBuilder.create("200495")
                .name("Gaspare Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec POT")
                .strength(2)
                .providedGameAction(VampireWave11DFactories.gaspareReturnVampireToCrypt()));

        // Gaël Pilet (200491): intercept capped at 1 (VampireActionRules)
        add(cards, CardBuilder.create("200491")
                .name("Ga\u00ebl Pilet (G2)")
                .type("Vampire")
                .clan("Daughter of Cacophony")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("chi pre FOR MEL"));

        // Genevieve (200501): +1 additional vote during each political action (via VampireReferendumRules)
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

        // Gillespi Giovanni (200518): Independent; +1 bleed vs Methuselah controlling a ready Camarilla vampire (via VampireActionRules)
        add(cards, CardBuilder.create("200518")
                .name("Gillespi Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus DOM NEC POT"));

        // Gillian Krader (200519): cannot perform political actions (via VampireActionRules)
        add(cards, CardBuilder.create("200519")
                .name("Gillian Krader (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(2)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ani dem"));

        // Giotto Verducci (200520): another Methuselah's discard phase discard 1 card & draw up; vampires burn 1 blood to attempt to block (via VampireActionRules); Infernal
        add(cards, CardBuilder.create("200520")
                .name("Giotto Verducci (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("for pot pre DAI OBF")
                .infernal()
                .providedGameAction(VampireWave11DFactories.giottoOtherDiscardCycle()));

        // Gisela Harden, The Winnower (200522): D action costing X blood to burn uncontrolled minion with X blood in prey's uncontrolled region, returning X blood to prey's pool
        add(cards, CardBuilder.create("200522")
                .name("Gisela Harden, The Winnower (G2)")
                .type("Vampire")
                .clan("Harbinger of Skulls")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("aus dem FOR NEC")
                .gameAction(VampireWave11DFactories.giselaBurnUncontrolledAction()));

        add(cards, CardBuilder.create("200525")
                .name("Gloria Giovanni (G2)")
                .type("Vampire")
                .clan("Giovanni")
                .capacity(4)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("nec DOM"));

        // Goratrix (ADV) (200529): D action burn Tremere antitribu; MERGED once/action burn 1 blood for +1 bleed
        add(cards, CardBuilder.create("200529")
                .name("Goratrix (G2 ADV)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("vic ANI AUS DOM THA")
                .advanced()
                .gameAction(VampireWave11DFactories.goratrixAdvBurnTremereAntiAction())
                .providedGameAction(VampireWave11DFactories.goratrixAdvMergedBurnBleed()));

        // Goratrix (200528): ranged strike steal 2 blood; +1 bleed
        add(cards, CardBuilder.create("200528")
                .name("Goratrix (G2)")
                .type("Vampire")
                .clan("Tremere antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("vic ANI AUS DOM THA")
                .bleed(2)
                .combatEffect(VampireWave11DFactories.goratrixRangedStealBloodEffect()));

        // Gratiano (200534): +1 Priscus ballot (VampireReferendumRules)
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

        // Greta Kircher (200540): once/action burn 1 blood to reduce bleed by an ally or younger vampire by 1
        add(cards, CardBuilder.create("200540")
                .name("Greta Kircher (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obf AUS CEL PRE")
                .providedGameAction(VampireWave11DFactories.gretaReduceBleed()));

        add(cards, CardBuilder.create("200544")
                .name("Guido Lucciano (G2)")
                .type("Vampire")
                .clan("Lasombra")
                .capacity(5)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dom obf OBT"));

        // Gustav Mallenhous (200551): D action remove a bishop's or archbishop's title; +1 bleed
        add(cards, CardBuilder.create("200551")
                .name("Gustav Mallenhous (G2)")
                .type("Vampire")
                .clan("Ventrue antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("for obt AUS DOM")
                .bleed(2)
                .gameAction(VampireWave11DFactories.gustavRemoveTitleAction()));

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

        // Haakon Mortensen (200557): unlock phase move 1 blood to uncontrolled Gangrel/Gangrel antitribu; action grant 1 blood to unlocked vampire
        add(cards, CardBuilder.create("200557")
                .name("Haakon Mortensen (G2)")
                .type("Vampire")
                .clan("Gangrel antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("ANI FOR PRO")
                .providedGameAction(VampireWave11DFactories.haakonUnlockMoveBlood())
                .gameAction(VampireWave11DFactories.haakonGrantBloodUnlockedAction()));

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

    static void registerPart3(Map<String, Card> cards) {
        // Hannibal (ADV) (200566): during any Methuselah's minion phase burn 2 blood to unlock
        add(cards, CardBuilder.create("200566")
                .name("Hannibal (G2 ADV)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel dom AUS DEM OBF")
                .advanced()
                .providedGameAction(VampireWave11DFactories.hannibalAdvBurnToUnlock()));

        // Hannibal (200565): D action steal up to 2 blood from a Sabbat vampire
        add(cards, CardBuilder.create("200565")
                .name("Hannibal (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(10)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.CARDINAL)
                .disciplines("cel dom AUS DEM OBF")
                .gameAction(VampireWave11DFactories.hannibalStealBloodSabbatAction()));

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

        // Harrod (200573): unlock phase look at a card in prey's uncontrolled region; +2 bleed
        add(cards, CardBuilder.create("200573")
                .name("Harrod (G2)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(11)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.INNER_CIRCLE)
                .disciplines("aus pre ANI CEL OBF POT")
                .bleed(3)
                .providedGameAction(VampireWave11DFactories.harrodPeekPreyUncontrolled()));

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

        // High Priest Angra Mainyu (200597): prey -1 hand size while ready (via VampireLifecycleRules); burn Edge on non-bleed action for +1 stealth; Infernal
        add(cards, CardBuilder.create("200597")
                .name("High Priest Angra Mainyu (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("dem ser DAI OBF PRE")
                .infernal()
                .providedGameAction(VampireWave11DFactories.angraBurnEdgeForStealth()));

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
                .strength(2)
                .combatEffect(VampireWave11FFactories.howlerCombatEffect()));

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

        // Hugo (200610): -1 intercept against Lasombra and Tzimisce (via VampireActionRules)
        add(cards, CardBuilder.create("200610")
                .name("Hugo (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pre vic POT"));

        // Huitzilopochtli (200611): master phase burn 1 pool for +1 master phase action; Infernal; +1 bleed
        add(cards, CardBuilder.create("200611")
                .name("Huitzilopochtli (G2)")
                .type("Vampire")
                .clan("Baali")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("AUS DAI DOM OBF POT PRE")
                .infernal()
                .bleed(2)
                .providedGameAction(VampireWave11DFactories.huitzilopochtliBurnPoolMasterAction()));

        // Husamettin (200614): after burning a vampire with a contract on them, search library for a Master: Discipline card and put it on him
        add(cards, CardBuilder.create("200614")
                .name("Husamettin (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pre CEL OBF QUI")
                .bloodCursed()
                .providedGameAction(VampireWave11GFactories.husamettinSearchDiscipline()));

        // Ian Forestal (200616): plays Discipline cards as basic; each attached Master: Discipline card gives superior (CardRequirements)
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

        // Idalia, Prophet of Guadalajara (200620): after successful equip action, may unlock in next discard phase
        add(cards, CardBuilder.create("200620")
                .name("Idalia, Prophet of Guadalajara (G2)")
                .type("Vampire")
                .clan("Malkavian antitribu")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("dem AUS")
                .providedGameAction(VampireWave11DFactories.idaliaDiscardUnlock()));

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
                .disciplines("obf pro vic AUS DEM")
                .gameAction(VampireWave11EFactories.imogenExchangeHandAshAction()));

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
                .disciplines("cel pot OBF PRE SER")
                .providedGameAction(VampireWave11EFactories.intisarUnlockPayLock()));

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
                .bleed(2)
                .costModifier(VampireWave11EFactories.ivanAdvEquipmentDiscount())
                .attributeEffect(VampireWave11EFactories.ivanAdvMergedStrength()));

        add(cards, CardBuilder.create("200648")
                .name("Ivan Krenyenko (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("obf ANI CHI FOR POT")
                .strength(2)
                .providedGameAction(VampireWave11EFactories.ivanUnlockSearchEquipment()));

        add(cards, CardBuilder.create("200652")
                .name("Jack (G2)")
                .type("Vampire")
                .clan("Blood Brother")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("cel for pot san")
                .sterile()
                .strength(2)
                .providedGameAction(VampireWave11FFactories.jackLockLocationDiscount())
                .costModifier(VampireWave11FFactories.jackLocationCostModifier()));

        // Jack Dawson (ADV) (200654): burn 1 blood for 1 limited additional strike with weapon used this round; first strike vs werewolves (VampireCombatRules)
        add(cards, CardBuilder.create("200654")
                .name("Jack Dawson (G2 ADV)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec qui thn FOR OBF")
                .advanced()
                .providedGameAction(VampireWave11GFactories.jackDawsonAdvWeaponAdditionalStrike()));

        // Jack Dawson (200653): when moved from uncontrolled to ready, may equip a weapon card from hand paying normal cost
        add(cards, CardBuilder.create("200653")
                .name("Jack Dawson (G2)")
                .type("Vampire")
                .clan("Samedi")
                .capacity(8)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("cel nec qui thn FOR OBF")
                .providedGameAction(VampireWave11GFactories.jackDawsonEquipWeaponOnReady()));

        add(cards, CardBuilder.create("200659")
                .name("Jacko (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("obt CEL POT PRE")
                .gameAction(VampireWave11FFactories.jackoRound1AdditionalStrike()));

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
                .bloodCursed()
                .providedGameAction(VampireWave11FFactories.jalalRematchCombat()));

        // Jan Pieterzoon (ADV) (200670): burn 3 blood to cancel a Gehenna card as played; [MERGED] +3 votes while Independent or Anarch and Gehenna in play (VampireReferendumRules)
        add(cards, CardBuilder.create("200670")
                .name("Jan Pieterzoon (G2 ADV)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pot pre DOM FOR")
                .advanced()
                .providedGameAction(VampireWave11GFactories.janPieterzoonAdvCancelGehenna()));

        // Jan Pieterzoon (200669): while ready, every Methuselah's hand size is reduced by 1 (VampireLifecycleRules)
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
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.BARON, "Javier Montoya (ADV) [MERGED]"))
                .attributeEffect(VampireWave11EFactories.mergedCityEffect(
                        "Barcelona", "Javier Montoya (ADV) [MERGED]"))
                .providedGameAction(VampireWave11EFactories.javierAdvUnlockYoungerAnarch()));

        // Javier Montoya (200680): burns 1 less blood when rescuing a vampire in torpor (VampireLifecycleRules)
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
                .sterile()
                .providedGameAction(VampireWave11EFactories.jerryChicagoCircleMoveBlood()));

        // Jessica (ADV) (200700): +1 stealth on political actions (VampireActionRules); [MERGED] Archbishop of Brussels
        add(cards, CardBuilder.create("200700")
                .name("Jessica (G2 ADV)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(8)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("AUS CEL OBT PRE")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(
                        Title.ARCHBISHOP, "Jessica (ADV) [MERGED]"))
                .attributeEffect(VampireWave11EFactories.mergedCityEffect(
                        "Brussels", "Jessica (ADV) [MERGED]")));

        add(cards, CardBuilder.create("200699")
                .name("Jessica (G2)")
                .type("Vampire")
                .clan("Toreador antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .disciplines("AUS CEL OBT PRE"));

        // Jimmy Dunn (200705): cannot be contested; if a second Jimmy enters play, burn the first Jimmy instead (Game.checkContest / VampireLifecycleRules)
        add(cards, CardBuilder.create("200705")
                .name("Jimmy Dunn (G2)")
                .type("Vampire")
                .clan("Pander")
                .capacity(4)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("for CEL POT"));

        // Joaquina Amaya (200709): +1 stealth during equip actions (VampireActionRules)
        add(cards, CardBuilder.create("200709")
                .name("Joaquina Amaya (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ANI CHI FOR"));

        // Jorge De La Muerte, The Agent (200718): +1 bleed vs Methuselah controlling a ready Sabbat vampire (VampireActionRules)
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
                .disciplines("aus myt DOM OBT")
                .gameAction(VampireWave11EFactories.juliaBleedAnyMethuselahAction())
                .gameAction(VampireAbilityFactories.burnBloodForBleed(
                        "200734", "Julia Prima", 1, 1, UsageLimit.ONCE_PER_ACTION)));

        add(cards, CardBuilder.create("200735")
                .name("Julian Sanders (G2)")
                .type("Vampire")
                .clan("Brujah antitribu")
                .capacity(6)
                .group(2)
                .sect(Sect.SABBAT)
                .disciplines("pot CEL PRE")
                .combatEffect(VampireWave11EFactories.julianOncePerCombatPress()));

        // Julius (200737): if Julius goes into torpor, burn him (VampireLifecycleRules)
        add(cards, CardBuilder.create("200737")
                .name("Julius (G2)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(2)
                .sect(Sect.CAMARILLA)
                .disciplines("qui ser"));

        // Kalinda (200745): +1 bleed delta in VampireActionRules
        add(cards, CardBuilder.create("200745")
                .name("Kalinda (G2)")
                .type("Vampire")
                .clan("Banu Haqim")
                .capacity(6)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("tha CEL OBF")
                .bloodCursed()
                .gameAction(VampireWave11EFactories.kalindaBleedPlusOneAction()));

        // Kanimana Belghazi (200751): +X hand size while ready in VampireLifecycleRules
        add(cards, CardBuilder.create("200751")
                .name("Kanimana Belghazi (G2)")
                .type("Vampire")
                .clan("Nagaraja")
                .capacity(7)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("pro AUS DOM NEC")
                .scarce()
                .gameAction(VampireWave11EFactories.kanimanaAddResearchCounterAction()));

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
                .disciplines("dom for MYT OBT")
                .providedGameAction(VampireWave11EFactories.kassiymUnlockMoveBloodToPander()));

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

        // Kemintiri (ADV) (200770): Red List, +1 stealth; [MERGED] 3 votes titled (VampireReferendumRules) & meets Camarilla/Ventrue/Justicar requirements (CardRequirements)
        add(cards, CardBuilder.create("200770")
                .name("Kemintiri (G2 ADV)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom OBF PRE SER THA")
                .advanced()
                .redList()
                .stealth(1));

        // Kemintiri (200769): +1 bleed & +1 stealth vs controller of a Ventrue (VampireActionRules)
        add(cards, CardBuilder.create("200769")
                .name("Kemintiri (G2)")
                .type("Vampire")
                .clan("Ministry")
                .capacity(10)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("aus dom OBF PRE SER THA")
                .gameAction(VampireWave11EFactories.kemintiriEnterCombatVentrueAction())
                .providedGameAction(VampireAbilityFactories.othersCanEnterCombatAction(
                        "200769", "Kemintiri", "Ventrue")));

        add(cards, CardBuilder.create("200771")
                .name("Kendrick (G2)")
                .type("Vampire")
                .clan("Nosferatu antitribu")
                .capacity(7)
                .group(2)
                .sect(Sect.SABBAT)
                .title(Title.PRISCUS)
                .disciplines("aus obf ANI POT")
                .providedGameAction(VampireWave11EFactories.kendrickMasterPeekDiscardPol()));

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

        // Khalil Ravana (200778): +1 stealth during diablerie actions (VampireActionRules)
        add(cards, CardBuilder.create("200778")
                .name("Khalil Ravana (G2)")
                .type("Vampire")
                .clan("Ravnos")
                .capacity(5)
                .group(2)
                .sect(Sect.INDEPENDENT)
                .disciplines("ani for pre CHI"));

        // Khay'tall, Snake of Eden (200780): +1 stealth on political actions (VampireActionRules); corrupted vampires cannot vote/ballot against his referendums (VampireReferendumRules)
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

        // Klaus van der Veken (200788): cancel the effects of one of your prey's hunting grounds during prey's unlock phase
        add(cards, CardBuilder.create("200788")
                .name("Klaus van der Veken (G2)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(2)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Amsterdam")
                .disciplines("aus obf tha CEL PRE")
                .providedGameAction(VampireWave11GFactories.klausCancelPreyHuntingGround()));
    }


    private static GameActionDefinitionBuilder agaitasArmPreyDraw() {
        return GameActionDefinitionBuilder.create("200019:arm_prey_library_draw")
                .name("Agaitas: Draw Next Replacement Card from Prey's Library")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(agaitas -> {
                    boolean currentlyArmed = agaitas.optionalBoolean(AGAITAS_PREY_DRAW_ARMED, false);
                    agaitas.set(AGAITAS_PREY_DRAW_ARMED, currentlyArmed ? (String) null : Boolean.TRUE.toString());
                }));
    }

    private static GameActionDefinitionBuilder agaitasDrawFromPreyLibrary() {
        return GameActionDefinitionBuilder.create("200019:draw_from_prey_library")
                .name("Agaitas: Draw Replacement Face-Up from Prey's Library")
                .use()
                .replacementDraw()
                .drawCauses(net.vekn.vtes.enums.DrawCause.CARD_PLAY_REPLACEMENT)
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(AGAITAS_PREY_DRAW_ARMED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(agaitas -> {
                    agaitas.set(AGAITAS_PREY_DRAW_ARMED, (String) null);
                    PlayerView ctrl = game.view().player(agaitas.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (ctrl == null || prey == null || prey.isOusted() || prey.library().isEmpty()) {
                        return;
                    }
                    CardView top = prey.library().stream()
                            .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                            .orElse(prey.library().getFirst());
                    int nextHandIndex = ctrl.hand().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                            .max()
                            .orElse(-1) + 1;
                    top.set(Attributes.CONTROLLER, ctrl.id());
                    top.set(AGAITAS_FACE_UP, true);
                    top.moveTo(Region.HAND);
                    top.set(Attributes.INDEX, nextHandIndex);
                    ctrl.reconcile();
                    prey.reconcile();
                }));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
