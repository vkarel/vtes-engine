package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.vekn.vtes.effects.VampireAbilityFactories;
import net.vekn.vtes.effects.VampireAbilityFactories.UsageLimit;
import net.vekn.vtes.effects.VampireWave8AFactories;
import net.vekn.vtes.effects.VampireWave8BFactories;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;

/**
 * Registry helper for standard Vampire crypt cards of Group 1.
 */
final class StandardCardsVampiresGroup1 {

    private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
            StandardCardsVampiresGroup1::registerPart1,
            StandardCardsVampiresGroup1::registerPart2);

    private StandardCardsVampiresGroup1() {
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
        add(cards, CardBuilder.create("200016")
                .name("Adrianne (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel pot pre")
                .bleed(2));

        add(cards, CardBuilder.create("200022")
                .name("Agrippina (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot OBF"));

        add(cards, CardBuilder.create("200045")
                .name("Aleph (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom AUS"));

        add(cards, CardBuilder.create("200077")
                .name("Anastasia Grey (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pro"));

        add(cards, CardBuilder.create("200083")
                .name("Andreas, The Bard of Crete (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom pro AUS CEL PRE")
                .gameAction(VampireAbilityFactories.burnBloodForIntercept(
                        "200083", "Andreas", 1, 1, UsageLimit.ONCE_PER_TURN)));

        add(cards, CardBuilder.create("200088")
                .name("Angel (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel"));

        add(cards, CardBuilder.create("200095")
                .name("Angus the Unruled (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel for pot ANI PRO")
                .strength(2));

        add(cards, CardBuilder.create("200106")
                .name("Anneke (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("dom AUS CEL PRE")
                .bleed(2)
                .allowsCrossTableBlock((game, action, minion) ->
                        !minion.optionalId(Attributes.CONTROLLER).map(action.actingPlayerId()::equals).orElse(true)
                                && action.actingMinion()
                                        .map(actor -> CardRequirements.isVampire().test(game, actor))
                                        .orElse(false)));

        add(cards, CardBuilder.create("200107")
                .name("Anson (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Seattle")
                .disciplines("aus dom CEL PRE")
                .trigger(VampireWave8AFactories.ansonExtraMasterActionTrigger()));

        add(cards, CardBuilder.create("200120")
                .name("Anvil (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom pre tha CEL POT"));

        add(cards, CardBuilder.create("200126")
                .name("Appolonius (G1 ADV)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(1)
                .sect(Sect.ANARCH)
                .disciplines("dom CEL FOR POT PRE")
                .advanced()
                .attributeEffect(VampireWave8AFactories.appoloniusBleedEffect())
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(Title.BARON, "Baron of London (Merged)"))
                .gameAction(VampireWave8AFactories.appoloniusMergedRush()));

        add(cards, CardBuilder.create("200125")
                .name("Appolonius (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for pot CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200148")
                .name("Astrid Thomas (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus pot DOM THA")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "astridTremereVoteAlign", "Non-abstaining Tremere cast votes and ballots with Astrid at tally")));

        add(cards, CardBuilder.create("200159")
                .name("Badger (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot FOR PRO"));

        add(cards, CardBuilder.create("200174")
                .name("Basilia (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot ANI FOR PRO")
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage()));

        add(cards, CardBuilder.create("200178")
                .name("Bear Paw (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre pro ANI"));

        add(cards, CardBuilder.create("200196")
                .name("Bianca (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre CEL")
                .strength(2));

        add(cards, CardBuilder.create("200201")
                .name("Black Cat (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot pre CEL")
                .costModifier(VampireWave8AFactories.blackCatEquipmentDiscount()));

        add(cards, CardBuilder.create("200217")
                .name("Brazil (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus"));

        add(cards, CardBuilder.create("200240")
                .name("Camille Devereux, The Raven (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani FOR PRO"));

        add(cards, CardBuilder.create("200243")
                .name("Cardano (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Boston")
                .disciplines("ani aus cel DOM FOR THA"));

        add(cards, CardBuilder.create("200253")
                .name("Cassandra, Magus Prime (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pre AUS DOM THA")
                .strength(2));

        add(cards, CardBuilder.create("200271")
                .name("Chester DuBois (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for obf ANI POT"));

        add(cards, CardBuilder.create("200286")
                .name("Colin Flynn (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel"));

        add(cards, CardBuilder.create("200298")
                .name("Courtland Leighton (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for pre"));

        add(cards, CardBuilder.create("200304")
                .name("Crusher (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("for CEL POT PRE")
                .strength(2));

        add(cards, CardBuilder.create("200312")
                .name("Dan Murdock (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf")
                .gameAction(VampireWave8AFactories.danMurdockSearchGiantsBlood()));

        add(cards, CardBuilder.create("200314")
                .name("Dancin' Dana (G1 ADV)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(1)
                .sect(Sect.ANARCH)
                .disciplines("dom obf AUS CEL")
                .advanced()
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "dancinDanaCombatHandSize", "[MERGED] +1 hand size in combat")));

        add(cards, CardBuilder.create("200313")
                .name("Dancin' Dana (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel obf AUS")
                .strength(2));

        add(cards, CardBuilder.create("200330")
                .name("Delilah Easton (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pre"));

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
                .bleed(2));

        add(cards, CardBuilder.create("200343")
                .name("Didi Meyers (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus cel obf DOM"));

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

        add(cards, CardBuilder.create("200354")
                .name("Dollface (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf"));

        add(cards, CardBuilder.create("200362")
                .name("Don Cruez, The Idealist (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("ani dom pro CEL POT PRE")
                .combatEffect(VampireAbilityFactories.oncePerCombatBloodManeuver("200362", 1)));

        add(cards, CardBuilder.create("200368")
                .name("Dorian Strack (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel AUS"));

        add(cards, CardBuilder.create("200375")
                .name("Dr. Jest (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus dom for pre OBF")
                .providedGameAction(VampireWave8AFactories.drJestUnlockDiscard()));

        add(cards, CardBuilder.create("200376")
                .name("Dr. John Casey (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus tha"));

        add(cards, CardBuilder.create("200387")
                .name("Dre, Leader of the Cold Dawn (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot"));

        add(cards, CardBuilder.create("200392")
                .name("Duck (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("obf pot"));

        add(cards, CardBuilder.create("200398")
                .name("Ebanezer Roush (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pro ANI OBF POT")
                .gameAction(VampireWave8AFactories.ebanezerRush()));

        add(cards, CardBuilder.create("200411")
                .name("Eliott Sinclair, Virtuoso Thespian (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel PRE")
                .strength(2));

        add(cards, CardBuilder.create("200419")
                .name("Emerson Bridges (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Washington")
                .disciplines("pot DOM FOR PRE"));

        add(cards, CardBuilder.create("200461")
                .name("Felicia Mostrom (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pre AUS CEL"));

        add(cards, CardBuilder.create("200516")
                .name("Gideon Fontaine (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("PRE"));

        add(cards, CardBuilder.create("200517")
                .name("Gilbert Duane (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Miami")
                .disciplines("AUS DOM OBF"));

        add(cards, CardBuilder.create("200523")
                .name("Gitane St. Claire (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ANI FOR PRO"));

        add(cards, CardBuilder.create("200524")
                .name("Giuliano Vincenzi (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for"));

        add(cards, CardBuilder.create("200539")
                .name("Grendel the Worm-Eaten (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot OBF")
                .providedGameAction(VampireWave8AFactories.grendelPeekCrypt()));

        add(cards, CardBuilder.create("200548")
                .name("Gunther, Beast Lord (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus for pro ANI")
                .gameAction(VampireAbilityFactories.discardPhaseBurnBloodToUnlock("200548", "Gunther", 1)));

        add(cards, CardBuilder.create("200577")
                .name("Hasina Kesi (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot")
                .trigger(VampireWave8AFactories.hasinaEnterTorporTrigger()));

        add(cards, CardBuilder.create("200579")
                .name("Heather Florent, The Opportunist (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom FOR PRE")
                .providedGameAction(VampireWave8AFactories.heatherEdgeBloodAbility()));

        add(cards, CardBuilder.create("200581")
                .name("Hector Sosa (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pre POT"));

        add(cards, CardBuilder.create("200588")
                .name("Helena Casimir (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel for DOM POT PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200623")
                .name("Ignatius (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom tha"));

        add(cards, CardBuilder.create("200625")
                .name("Igo the Hungry (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pre pro")
                .attributeEffect(VampireWave8AFactories.igoNoHuntStealthEffect()));

        add(cards, CardBuilder.create("200684")
                .name("Jazz Wentworth (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom for PRE")
                .gameAction(VampireWave8AFactories.jazzTakeEdgeAction()));

        add(cards, CardBuilder.create("200706")
                .name("Jing Wei (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom tha"));

        add(cards, CardBuilder.create("200739")
                .name("Justine, Elder of Dallas (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf AUS DOM THA")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "justineNoLockSmallBlocker", "Does not lock when blocking vampire capacity < 4")));

        add(cards, CardBuilder.create("200746")
                .name("Kallista, Master Sculptor (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pre pro AUS CEL"));

        add(cards, CardBuilder.create("200789")
                .name("KoKo (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200821")
                .name("Lazarus (G1 ADV)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pot AUS DOM THA")
                .advanced()
                .combatEffect(VampireWave8AFactories.lazarusAdvManeuver())
                .gameAction(VampireWave8AFactories.lazarusAdvMergedPress()));

        add(cards, CardBuilder.create("200820")
                .name("Lazarus (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel pot AUS DOM THA")
                .combatEffect(VampireWave8AFactories.lazarusRangedStrike()));

        add(cards, CardBuilder.create("200869")
                .name("Luccia Paciola (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for pre DOM")
                .strength(2));

        add(cards, CardBuilder.create("200870")
                .name("Lucian (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel tha AUS DOM OBF")
                .combatEffect(VampireWave8AFactories.lucianStealEquipmentStrike()));

        add(cards, CardBuilder.create("200876")
                .name("Lucretia, Cess Queen (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus cel for pot ANI OBF")
                .stealth(1));

        add(cards, CardBuilder.create("200887")
                .name("Lupo (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("pot"));

        add(cards, CardBuilder.create("200892")
                .name("Lydia Van Cuelen (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pre tha")
                .bleed(2));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("200924")
                .name("Mariana Gilbert (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel PRE"));

        add(cards, CardBuilder.create("200929")
                .name("Mariel, Lady Thunder (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus tha DOM OBF")
                .providedGameAction(VampireWave8AFactories.marielEndCombatAbility()));

        add(cards, CardBuilder.create("200945")
                .name("Marty Lechtansi (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani for DOM OBF POT")
                .gameAction(VampireAbilityFactories.oncePerCombatBloodPress("200945", "Marty Lechtansi", 1)));

        add(cards, CardBuilder.create("200951")
                .name("Masika (G1 ADV)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS CEL PRE")
                .advanced()
                .attributeEffect(VampireWave8AFactories.mergedTitleEffect(Title.PRINCE, "Prince of Lisbon (Merged)"))
                .providedGameAction(VampireWave8AFactories.masikaDiscardForIntercept()));

        add(cards, CardBuilder.create("200950")
                .name("Masika (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("AUS CEL PRE")
                .bleed(2));

        add(cards, CardBuilder.create("200973")
                .name("Melissa Barton (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel dom for pre")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "melissaEdgeBurnBlood", "Gains 1 blood whenever any Methuselah burns The Edge for a vote")));

        add(cards, CardBuilder.create("200979")
                .name("Merrill Molitor (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom THA")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "merrillTreatAggAsNormal", "Once each combat, treat 1 aggravated damage as normal")));

        add(cards, CardBuilder.create("200993")
                .name("Miranda Sanova (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("aus obf pot CEL PRE")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "mirandaBrujahInterceptPenalty", "Other Brujah get -1 intercept blocking Miranda")));

        add(cards, CardBuilder.create("201038")
                .name("Natasha Volfchek (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("cel dom pot FOR PRE")
                .bleed(2));

        add(cards, CardBuilder.create("201039")
                .name("Navar McClaren (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "navarCannotBlockOlder", "Cannot block older vampires")));

        add(cards, CardBuilder.create("201059")
                .name("Nik (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "nikBrujahInterceptBonus", "Brujah get +1 intercept blocking Nik")));

        add(cards, CardBuilder.create("201065")
                .name("Normal (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("obf"));

        add(cards, CardBuilder.create("201089")
                .name("Ozmo (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom obf AUS")
                .bleed(2));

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

        add(cards, CardBuilder.create("201188")
                .name("Ricki Van Demsi (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for pro"));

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

        add(cards, CardBuilder.create("201210")
                .name("Rufina Soledad (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for"));

        add(cards, CardBuilder.create("201217")
                .name("Sabine Lafitte (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pot tha")
                .providedGameAction(VampireWave8BFactories.sabineUnlockBloodAbility()));

        add(cards, CardBuilder.create("201230")
                .name("Sammy (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani obf pot"));

        add(cards, CardBuilder.create("201238")
                .name("Sarah Cobbler (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom THA"));

        add(cards, CardBuilder.create("201256")
                .name("Sebastian Marley (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus obf pot ANI")
                .strength(2));

        add(cards, CardBuilder.create("201262")
                .name("Selma the Repugnant (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Cleveland")
                .disciplines("ani for OBF POT")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "selmaNosferatuIntercept", "+1 intercept blocking Nosferatu vampires")));

        add(cards, CardBuilder.create("201281")
                .name("Sheldon, Lord of the Clog (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(9)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("for ANI AUS OBF POT"));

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

        add(cards, CardBuilder.create("201301")
                .name("Smudge the Ignored (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .attributeEffect(VampireWave8BFactories.smudgeDiablerieStrengthEffect()));

        add(cards, CardBuilder.create("201329")
                .name("Sylvester Simms (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("ani dom pre AUS OBF")
                .trigger(VampireWave8BFactories.sylvesterEnterTorporTrigger()));

        add(cards, CardBuilder.create("201347")
                .name("Tatiana Romanov (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Houston")
                .disciplines("cel pre AUS")
                .bleed(2));

        add(cards, CardBuilder.create("201368")
                .name("Thomas Thorne (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani aus cel tha DOM"));

        add(cards, CardBuilder.create("201371")
                .name("Tiberius, The Scandalmonger (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani cel obf pot")
                .providedGameAction(VampireWave8BFactories.tiberiusUnlockPeekPreyLibrary()));

        add(cards, CardBuilder.create("201372")
                .name("Timothy Crowley (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("Dallas")
                .disciplines("ani dom FOR PRE"));

        add(cards, CardBuilder.create("201394")
                .name("Tura Vaughn (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(8)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("dom CEL POT PRE")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "turaBrujahIntercept", "+1 intercept blocking other Brujah")));

        add(cards, CardBuilder.create("201396")
                .name("Tusk, The Talebearer (G1 ADV)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot OBF")
                .advanced()
                .gameAction(VampireWave8BFactories.tuskAdvBurnTopForStealth()));

        add(cards, CardBuilder.create("201395")
                .name("Tusk, The Talebearer (G1)")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani pot OBF")
                .providedGameAction(VampireWave8BFactories.tuskPeekLibrary()));

        add(cards, CardBuilder.create("201404")
                .name("Ulugh Beg, The Watcher (G1)")
                .type("Vampire")
                .clan("Tremere")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("cel for pot AUS DOM THA")
                .attributeEffect(VampireWave8AFactories.passiveAbilityMarker(
                        "ulughExtraDiscardAction", "Grants +1 discard phase action while ready")));

        add(cards, CardBuilder.create("201405")
                .name("Uma Hatch (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(3)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pre"));

        add(cards, CardBuilder.create("201415")
                .name("Uriah Winter (G1)")
                .type("Vampire")
                .clan("Caitiff")
                .capacity(1)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("for pot")
                .trigger(VampireWave8BFactories.uriahUnlockDefectTrigger()));

        add(cards, CardBuilder.create("201450")
                .name("Violette Prentiss (G1)")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("dom PRE"));

        add(cards, CardBuilder.create("201457")
                .name("Vliam Andor (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(2)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani"));

        add(cards, CardBuilder.create("201476")
                .name("Wynn (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRIMOGEN)
                .disciplines("obf pot ANI FOR PRO")
                .gameAction(VampireWave8BFactories.wynnRush()));

        add(cards, CardBuilder.create("201493")
                .name("Yuri, The Talon (G1)")
                .type("Vampire")
                .clan("Brujah")
                .capacity(4)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("cel pot pre"));

        add(cards, CardBuilder.create("201499")
                .name("Zack North (G1 ADV)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(1)
                .sect(Sect.ANARCH)
                .disciplines("for pot ANI PRO")
                .advanced()
                .gameAction(VampireWave8BFactories.zackNorthAdvMergedAggHand()));

        add(cards, CardBuilder.create("201498")
                .name("Zack North (G1)")
                .type("Vampire")
                .clan("Gangrel")
                .capacity(6)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("ani for pot pro")
                .strength(2));

        add(cards, CardBuilder.create("201503")
                .name("Zebulon (G1)")
                .type("Vampire")
                .clan("Malkavian")
                .capacity(5)
                .group(1)
                .sect(Sect.CAMARILLA)
                .disciplines("aus dom pro OBF"));
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
