package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 14 (19 Equipment cards and 35 Minion Action cards).
 */
class EquipmentActionWave14Test {

    // Vampires
    private static final String APPIUS = "200124";        // Lasombra 10 Sabbat Black Hand Seraph DOM OBT POT
    private static final String AREDHEL = "200129";       // Salubri anti 5 Sabbat Black Hand
    private static final String BANJOKO = "200165";       // Lasombra 5 Sabbat Black Hand Seraph
    private static final String ABIKU = "200008";         // Osebo 6 Laibon
    private static final String ABU_NUWASI = "200009";    // Ishtarri 3 Laibon
    private static final String ALEXIS = "200050";        // Ravnos 8 CEL CHI OBF PRO
    private static final String ANDREI = "200084";        // Ravnos 5
    private static final String ADRI = "200015";          // Ravnos 2
    private static final String AMENOPHOBIS = "200073";   // Ministry 7 Camarilla Primogen OBF SER
    private static final String AMISA = "200074";         // Ministry 8 SER titled
    private static final String ALCOAN = "200042";        // Harbinger of Skulls 7 Sabbat NEC
    private static final String AIDAN = "200025";         // Tremere 7 THA
    private static final String ANGELA = "200091";        // Daughter of Cacophony 5
    private static final String AL_ASHRAD = "200035";     // Banu Haqim 9 QUI
    private static final String ABD = "200004";           // Banu Haqim 5 QUI
    private static final String ADISA = "201636";         // Banu Haqim 3
    private static final String THE_BARON = "200167";     // Samedi 9
    private static final String ABEBE = "200006";         // Samedi 4
    private static final String ANGEL_CHAV = "200089";    // Samedi 3
    private static final String ALONSO = "200060";        // Nosferatu 10 ANI OBF
    private static final String AARON = "200002";         // Nosferatu anti 4 Sabbat
    private static final String ARIANNE = "200133";       // Toreador anti 7 Sabbat
    private static final String CARTER = "200251";        // Toreador anti 2 Sabbat
    private static final String ANDRE = "200081";         // Gangrel 6 FOR PRO
    private static final String ADELAIDE = "200012";      // Malkavian 4 Camarilla non-titled
    private static final String BLANCHE = "200206";       // Salubri 6 aus FOR OBE
    private static final String DOVEY = "200371";         // Ahrimanes 7 for PRE SPI
    private static final String ALICIA_B = "200054";      // Malkavian 9 DEM
    private static final String ALICIA_C = "201575";      // Lasombra 8 CEL DOM OBT
    private static final String ALEXA = "201529";         // Ventrue 8 Prince DOM
    private static final String AKRAM = "200033";         // Brujah 8 CEL QUI

    // Helper cards
    private static final String MAGNUM = "100001";
    private static final String BLOOD_DOLL = "100199";
    private static final String ENHANCED_SENSES = "100644";
    private static final String GEHENNA_CARD = "100011";
    private static final String HACKERSPACE = "100876";
    private static final String RAVEN_SPY = "101550";
    private static final String CORPSE = "102286";
    private static final String BRIGITTE = "100254";
    private static final String BONE_SPUR = "100237";

    // Wave 14 Equipment IDs
    private static final String COOLER = "100422";
    private static final String DARTMOOR = "100499";
    private static final String DEER_RIFLE = "100516";
    private static final String DRUM = "100591";
    private static final String GUARDED_RUBRICS = "100865";
    private static final String HAND_OF_CONRAD = "100882";
    private static final String INVERARAY = "101002";
    private static final String IR_GOGGLES = "101007";
    private static final String KARAVALANISHA = "101033";
    private static final String KDUVAS_MASK = "101037";
    private static final String LOCAL_1111 = "101117";
    private static final String MUMMYS_TONGUE = "101252";
    private static final String PALATIAL_ESTATE = "101345";
    private static final String RELIQUARY_TRINKET = "101599";
    private static final String SARGON_FRAGMENT = "101681";
    private static final String SHAAL_FRAGMENT = "101732";
    private static final String VENEFICORUM = "102102";
    private static final String VIAL_GAROU = "102115";
    private static final String WRIT_ACCEPTANCE = "102196";

    // Wave 14 Action IDs
    private static final String BLOODING = "100220";
    private static final String CHRONICLE = "100346";
    private static final String CLEANSING_RITUAL = "100357";
    private static final String CONCERT_TOUR = "100393";
    private static final String CONDEMN_SINS = "100396";
    private static final String DISTRACTION = "100560";
    private static final String ENGLING_FURY = "100643";
    private static final String ESBAT = "100660";
    private static final String FELINE_SABOTEUR = "100718";
    private static final String FLEECING_GAJE = "100746";
    private static final String GO_ANARCH = "100840";
    private static final String HAQIMS_LAW = "100885";
    private static final String INSIDE_DIRT = "100990";
    private static final String KHABAR_LOYALTY = "101045";
    private static final String KINDRED_INTEL = "101050";
    private static final String LEGEND_LEOPARD = "101090";
    private static final String LITTLE_MTN = "101113";
    private static final String LURE_SERPENT = "101134";
    private static final String MESMERIZE = "101205";
    private static final String NEW_MANAGEMENT = "101280";
    private static final String OFF_KILTER = "101316";
    private static final String PANACEA = "101348";
    private static final String PASSION = "101356";
    private static final String PATRONAGE = "101375";
    private static final String PATSHIV = "101376";
    private static final String RITUAL_CHALLENGE = "101641";
    private static final String SUMMON_ABYSS = "101900";
    private static final String TATTOO_SIGNAL = "101946";
    private static final String THREADING_ORPHEUS = "101977";
    private static final String THRONES_CRUMBLE = "101981";
    private static final String TRICK_DANYA = "102024";
    private static final String VERMIN_CHANNEL = "102112";
    private static final String WAVE_INSANITY = "102160";
    private static final String WHISPERS_DEAD = "102175";
    private static final String ZIP_LINE = "102209";

    @Test
    void equipmentUtilityAndCombatWave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), AREDHEL, 3);
        CardView bobVamp = t.spawnVampire(t.bob(), AIDAN, 5);

        // 1. Cooler (100422): equips with 4 blood counters; unlock phase moves 1 blood once/turn; burns at 0
        CardView cooler = t.spawnHandCard(t.alice(), COOLER);
        t.playAction(t.alice(), COOLER, aliceVamp, cooler);
        t.resolveCurrentActionUnblocked();
        assertThat(cooler.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), COOLER + ":move_blood", aliceVamp, cooler);
        assertThat(aliceVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(cooler.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        // Once per unlock phase
        assertThat(t.usableActions(cooler, aliceVamp)).isEmpty();
        // Simulate last counter -> burns Cooler
        cooler.clearUsedThisTurn();
        cooler.set(Attributes.BLOOD, 1);
        t.playAction(t.alice(), COOLER + ":move_blood", aliceVamp, cooler);
        assertThat(cooler.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 2. Writ of Acceptance (102196): bearer is considered Camarilla
        t.enterMinionPhase(t.alice());
        aliceVamp.set(Attributes.LOCKED, false);
        CardView writ = t.attachInPlayCard(t.alice(), aliceVamp, WRIT_ACCEPTANCE);
        assertThat(writ.isInPlay()).isTrue();
        assertThat(aliceVamp.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 3. Drum of Xipe Totec (100591) & IR Goggles (101007) & Deer Rifle (100516)
        CardView drum = t.attachInPlayCard(t.alice(), aliceVamp, DRUM);
        assertThat(aliceVamp.enumValue(Disciplines.CELERITY, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        CardView rifle = t.attachInPlayCard(t.bob(), bobVamp, DEER_RIFLE);
        CardView goggles = t.attachInPlayCard(t.alice(), aliceVamp, IR_GOGGLES);
        assertThat(drum.isInPlay() && rifle.isInPlay() && goggles.isInPlay()).isTrue();
        assertThat(t.game().cards().byId(DEER_RIFLE).weaponDefinition()).isPresent();
        assertThat(t.game().cards().byId(DEER_RIFLE).weaponDefinition().get().maneuverGrants()).hasSize(2);

        // 4. Vial of Garou Blood (102115): burn BEFORE_RANGE -> +1 str, limited add strike in round 1 & 2, equip forbidden
        CardView vial = t.attachInPlayCard(t.alice(), aliceVamp, VIAL_GAROU);
        t.attachInPlayCard(t.alice(), aliceVamp, MAGNUM);
        CombatView combat = t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        int strBefore = combat.effectiveStrength(aliceVamp.id());
        t.playAction(t.alice(), VIAL_GAROU + ":burn", aliceVamp, vial);
        assertThat(vial.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.effectiveStrength(aliceVamp.id())).isEqualTo(strBefore + 1);
        assertThat(combat.additionalStrikes(aliceVamp.id())).isEqualTo(1);
        assertThat(combat.isEquipmentForbidden(aliceVamp.id())).isTrue();

        // Advance into round 2 and verify COMBAT-duration limited additional strike re-applies
        combat.set(Attributes.PRESS_CONTINUES, true);
        combat.startNewRoundFromEndOfCombat();
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.additionalStrikes(aliceVamp.id())).isEqualTo(1);
        assertThat(combat.isEquipmentForbidden(aliceVamp.id())).isTrue();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void equipmentLocationsAndSpecialWave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 6);        // Black Hand Sabbat
        CardView aredhel = t.spawnVampire(t.alice(), AREDHEL, 3);      // Sabbat
        CardView abiku = t.spawnVampire(t.alice(), ABIKU, 4);          // Laibon
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 5);        // Ravnos 8
        CardView adriUnc = t.spawnUncontrolled(t.alice(), ADRI, 0);    // Ravnos 2 uncontrolled
        CardView andre = t.spawnVampire(t.alice(), ANDRE, 4);          // Gangrel PRO
        CardView alcoan = t.spawnVampire(t.alice(), ALCOAN, 4);        // Harbinger of Skulls
        CardView amen = t.spawnVampire(t.alice(), AMENOPHOBIS, 4);     // Ministry
        CardView bobAid = t.spawnVampire(t.bob(), AIDAN, 5);           // Tremere
        CardView bobVamp = t.spawnVampire(t.bob(), ADELAIDE, 4);

        // 1. Guarded Rubrics (100865): D bleed +2 (costs 1 blood) + Gehenna +1 pool cost
        CardView rubrics = t.attachInPlayCard(t.alice(), appius, GUARDED_RUBRICS);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), GUARDED_RUBRICS + ":bleed", appius, rubrics);
        t.resolveCurrentActionUnblocked();
        assertThat(appius.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3); // base 1 + 2 bleed
        Card gehennaCard = t.game().cards().byId(GEHENNA_CARD);
        CardCostCalculator.EffectiveCost gehennaCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), gehennaCard, null, GameActionType.EVENT,
                        null, t.bob(), null, 0, 0, 0, 0));
        assertThat(gehennaCost.poolCost()).isEqualTo(1);

        // 2. Hand of Conrad (100882): superior POT + move vampire from ash heap to uncontrolled
        appius.set(Attributes.LOCKED, false);
        CardView conrad = t.attachInPlayCard(t.alice(), aredhel, HAND_OF_CONRAD);
        assertThat(aredhel.enumValue(Disciplines.POTENCE, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        CardView ashVamp = t.spawnAshHeapCard(t.alice(), CARTER);
        t.playAction(t.alice(), HAND_OF_CONRAD + ":move_vampire", aredhel, conrad,
                Arg.of(Attributes.TARGET_CARD, ashVamp.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(ashVamp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // 3. Inveraray, Scotland (101002): move blood up to 3 -> +X bleed
        CardView inveraray = t.attachInPlayCard(t.alice(), appius, INVERARAY);
        t.playAction(t.alice(), INVERARAY + ":add_blood", appius, inveraray);
        t.resolveCurrentActionUnblocked();
        assertThat(inveraray.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(appius.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isGreaterThanOrEqualTo(1);

        // 4. Dartmoor, England (100499): +1 stealth on [pro] action
        t.attachInPlayCard(t.alice(), andre, DARTMOOR);
        CardView boneSpur = t.spawnHandCard(t.alice(), BONE_SPUR); // dummy card check
        assertThat(boneSpur.isInPlay()).isFalse();
        // Check stealth effect condition directly via an action requiring PRO (or animalism)
        CardView feline = t.spawnHandCard(t.alice(), FELINE_SABOTEUR);
        // Dartmoor checks currentAction sourceCard has ANI or PRO; verify attribute effect registered
        assertThat(t.game().cards().byId(DARTMOOR).attributeEffects()).hasSize(1);
        assertThat(feline).isNotNull();

        // 5. Karavalanisha Vrana (101033): +2 blood to younger unc Ravnos + -1 blood on [chi] cards
        CardView karav = t.attachInPlayCard(t.alice(), alexis, KARAVALANISHA);
        t.playAction(t.alice(), KARAVALANISHA + ":add_blood", alexis, karav,
                Arg.of(Attributes.TARGET_CARD, adriUnc.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(adriUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(alexis.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        Card chiCard = t.game().cards().byId(TRICK_DANYA); // costs 1 blood, requires [chi]
        CardCostCalculator.EffectiveCost chiCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), chiCard, null, GameActionType.ACTION,
                        alexis, t.alice(), null, 1, 0, 0, 0));
        assertThat(chiCost.bloodCost()).isZero();

        // 6. Kduva's Mask (101037): +1 bleed, +2 votes, +1 blood on [aus] reactions while acting
        t.attachInPlayCard(t.alice(), abiku, KDUVAS_MASK);
        assertThat(abiku.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isGreaterThanOrEqualTo(1);
        assertThat(abiku.integerValue(Attributes.VOTES, 0).value()).isEqualTo(2);
        t.playAction(t.alice(), StandardGameActions.BLEED, abiku, null);
        Card ausReact = t.game().cards().byId(ENHANCED_SENSES);
        CardCostCalculator.EffectiveCost reactCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), ausReact, null, GameActionType.REACTION,
                        bobVamp, t.bob(), null, 0, 0, 0, 0));
        assertThat(reactCost.bloodCost()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 7. Reliquary: Trinket (101599): +1 hand size for ready Laibon + discard up to 3 cards
        int handSizeBefore = t.alice().handSize();
        CardView reliquary = t.attachInPlayCard(t.alice(), abiku, RELIQUARY_TRINKET);
        assertThat(t.alice().handSize()).isEqualTo(handSizeBefore + 1);
        CardView d1 = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        CardView d2 = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        abiku.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), RELIQUARY_TRINKET + ":discard", abiku, reliquary);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2, d1.id() + "," + d2.id());
        assertThat(d1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(d2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 8. Local 1111 (101117): +2 blood to another ready Sabbat
        aredhel.set(Attributes.BLOOD, 1);
        appius.set(Attributes.LOCKED, false);
        CardView local = t.attachInPlayCard(t.alice(), appius, LOCAL_1111);
        t.playAction(t.alice(), LOCAL_1111 + ":blood", appius, local,
                Arg.of(Attributes.TARGET_MINION, aredhel.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(aredhel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 9. The Sargon Fragment (101681): superior NEC + retrieve library card from ash heap
        CardView sargon = t.attachInPlayCard(t.alice(), aredhel, SARGON_FRAGMENT);
        assertThat(aredhel.enumValue(Disciplines.NECROMANCY, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        aredhel.set(Attributes.LOCKED, false);
        CardView ashLib = t.spawnAshHeapCard(t.alice(), BLOOD_DOLL);
        t.playAction(t.alice(), SARGON_FRAGMENT + ":retrieve", aredhel, sargon,
                Arg.of(Attributes.TARGET_CARD, ashLib.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(ashLib.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // 10. Shaal Fragment (101732): +2 hand size + any vampire can steal as D action
        int hsBeforeShaal = t.alice().handSize();
        CardView shaal = t.attachInPlayCard(t.alice(), alcoan, SHAAL_FRAGMENT);
        assertThat(t.alice().handSize()).isEqualTo(hsBeforeShaal + 2);
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), SHAAL_FRAGMENT + ":steal", bobVamp, shaal);
        t.resolveCurrentActionUnblocked();
        assertThat(shaal.attachedToId()).contains(bobVamp.id());
        assertThat(t.alice().handSize()).isEqualTo(hsBeforeShaal);

        // 11. Veneficorum Artum Sanguis (102102): superior THA + Tremere can enter combat with bearer
        t.enterMinionPhase(t.bob());
        CardView venef = t.attachInPlayCard(t.alice(), alcoan, VENEFICORUM);
        assertThat(alcoan.enumValue(Disciplines.THAUMATURGY, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        t.playAction(t.bob(), VENEFICORUM + ":rush", bobAid, venef);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.game().view().currentCombat().orElseThrow().enterEndOfCombat();
        t.finishCombat();

        // 12. Palatial Estate (101345) & Mummy's Tongue (101252) in master phase
        alcoan.set(Attributes.BLOOD, 2);
        CardView estate = t.attachInPlayCard(t.alice(), alcoan, PALATIAL_ESTATE);
        CardView tongue = t.attachInPlayCard(t.alice(), amen, MUMMYS_TONGUE);
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), PALATIAL_ESTATE + ":master_blood", alcoan, estate);
        assertThat(alcoan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.playAction(t.alice(), MUMMYS_TONGUE + ":lock", amen, tongue,
                Arg.of(Attributes.TARGET_MINION, bobVamp.id().toString()));
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobVamp.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        assertThat(tongue.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void minionActionsPart1Wave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aaron = t.spawnVampire(t.alice(), AARON, 2);           // Sabbat 4 (not Black Hand)
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 6);         // Black Hand Sabbat 10
        CardView blanche = t.spawnVampire(t.alice(), BLANCHE, 4);       // Salubri 6 OBE
        CardView angela = t.spawnVampire(t.alice(), ANGELA, 2);         // Daughter of Cacophony 5
        CardView alAshrad = t.spawnVampire(t.alice(), AL_ASHRAD, 6);    // Banu Haqim 9 QUI
        CardView akram = t.spawnVampire(t.alice(), AKRAM, 6);           // Brujah 8 CEL
        CardView dovey = t.spawnVampire(t.alice(), DOVEY, 2);           // Ahrimanes 7 SPI
        CardView alonso = t.spawnVampire(t.alice(), ALONSO, 5);         // Nosferatu 10 ANI OBF
        CardView bobMalk = t.spawnVampire(t.bob(), ADELAIDE, 4);        // Malkavian 4

        // 1. Blooding (100220): attach, +1 blood, Black Hand
        CardView blooding = t.spawnHandCard(t.alice(), BLOODING);
        t.playAction(t.alice(), BLOODING, aaron, blooding);
        t.resolveCurrentActionUnblocked();
        assertThat(blooding.attachedToId()).contains(aaron.id());
        assertThat(aaron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(aaron.booleanValue(Card.BLACK_HAND, false).value()).isTrue();

        // 2. Chronicle of the Lost Tribe (100346): +1 hand size, stealable by cap > 4
        int hsBefore = t.alice().handSize();
        CardView chronicle = t.spawnHandCard(t.alice(), CHRONICLE);
        t.playAction(t.alice(), CHRONICLE, appius, chronicle);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().handSize()).isEqualTo(hsBefore + 1);
        CardView bobBig = t.spawnVampire(t.bob(), AIDAN, 4); // cap 7 > 4
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), CHRONICLE + ":steal", bobBig, chronicle);
        t.resolveCurrentActionUnblocked();
        assertThat(chronicle.controllerId()).isEqualTo(t.bob().id());

        // 3. Cleansing Ritual (100357) [OBE]: burn card on younger ready vampire & unlock next discard
        t.enterMinionPhase(t.alice());
        CardView attached = t.attachInPlayCard(t.alice(), aaron, WRIT_ACCEPTANCE);
        CardView cleansing = t.spawnHandCard(t.alice(), CLEANSING_RITUAL);
        t.playCardAction(t.alice(), cleansing, 2, blanche,
                Arg.of(Attributes.TARGET_CARD, attached.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(attached.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(aaron.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isTrue();

        // 4. Concert Tour (100393): attach -> unlock phase fills bearer to capacity and burns
        CardView tour = t.spawnHandCard(t.alice(), CONCERT_TOUR);
        t.playAction(t.alice(), CONCERT_TOUR, angela, tour);
        t.resolveCurrentActionUnblocked();
        assertThat(tour.attachedToId()).contains(angela.id());
        t.enterUnlockPhase(t.alice());
        assertThat(angela.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(tour.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 5. Condemn the Sins of the Father (100396) [QUI]: lock & burn 1 blood on younger Malkavians
        t.enterMinionPhase(t.alice());
        CardView condemn = t.spawnHandCard(t.alice(), CONDEMN_SINS);
        t.playCardAction(t.alice(), condemn, 1, alAshrad,
                Arg.of(Attributes.CLAN, "Malkavian"));
        t.resolveCurrentActionUnblocked();
        assertThat(bobMalk.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobMalk.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 6. Distraction (100560) [cel] draw 5 + [CEL] lock prey minion
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), BLOOD_DOLL);
        }
        for (int i = 0; i < 6; i++) {
            t.spawnLibraryCard(t.alice(), BLOOD_DOLL);
        }
        int handBefore = t.alice().hand().size();
        CardView dist1 = t.spawnHandCard(t.alice(), DISTRACTION);
        t.playCardAction(t.alice(), dist1, 0, akram);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().hand().size()).isGreaterThanOrEqualTo(handBefore + 4);
        t.discardDownToHandSize(t.alice());
        assertThat(t.alice().hand()).hasSize(7);
        akram.set(Attributes.LOCKED, false);
        bobBig.set(Attributes.LOCKED, false);
        CardView dist2 = t.spawnHandCard(t.alice(), DISTRACTION);
        t.playCardAction(t.alice(), dist2, 1, akram,
                Arg.of(Attributes.TARGET_MINION, bobBig.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobBig.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 7. Engling Fury (100643) [SPI]: +2 blood and unlocks
        CardView engling = t.spawnHandCard(t.alice(), ENGLING_FURY);
        t.playCardAction(t.alice(), engling, 2, dovey);
        t.resolveCurrentActionUnblocked();
        assertThat(dovey.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(dovey.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 8. Esbat (100660): 1 blood each to two unlocked Sabbat
        aaron.set(Attributes.LOCKED, false);
        aaron.set(Attributes.BLOOD, 1);
        CardView banjoko = t.spawnVampire(t.alice(), BANJOKO, 1);
        CardView esbat = t.spawnHandCard(t.alice(), ESBAT);
        t.playAction(t.alice(), ESBAT, appius, esbat,
                Arg.of(Attributes.TARGET_MINIONS, aaron.id() + "," + banjoko.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(aaron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(banjoko.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 9. Feline Saboteur (100718) [ANI][OBF]: random discard + burn top 4 library.
        // Bob holds Chronicle of the Lost Tribe (+1 hand size -> 8), so after discarding 1 card
        // (8 -> 7) and burning the top 4 library cards, Bob replaces the discarded card ([ANK 20180725]).
        for (int i = 0; i < 8; i++) {
            t.spawnHandCard(t.bob(), BLOOD_DOLL);
        }
        for (int i = 0; i < 5; i++) {
            t.spawnLibraryCard(t.bob(), BLOOD_DOLL);
        }
        int bobHand = t.bob().hand().size();
        int bobLib = t.bob().library().size();
        CardView feline = t.spawnHandCard(t.alice(), FELINE_SABOTEUR);
        t.playCardAction(t.alice(), feline, 1, alonso,
                Arg.of(Attributes.TARGET_PLAYER, t.bob().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().hand().size()).isEqualTo(bobHand);
        assertThat(t.bob().library().size()).isEqualTo(bobLib - 5);
    }

    @Test
    void minionActionsPart2EconomyAndStealWave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 4);         // Ravnos 8
        CardView adelaide = t.spawnVampire(t.alice(), ADELAIDE, 3);     // Camarilla non-titled 4
        CardView alAshrad = t.spawnVampire(t.alice(), AL_ASHRAD, 4);    // Banu Haqim 9
        CardView adisaUnc = t.spawnUncontrolled(t.alice(), ADISA, 0);   // Banu Haqim 3 unc
        CardView aaron = t.spawnVampire(t.alice(), AARON, 4);           // Nosferatu anti 4
        CardView alonso = t.spawnVampire(t.alice(), ALONSO, 4);         // Nosferatu 10
        CardView abiku = t.spawnVampire(t.alice(), ABIKU, 4);           // Osebo 6
        CardView baron = t.spawnVampire(t.alice(), THE_BARON, 4);       // Samedi 9
        CardView abebeUnc = t.spawnUncontrolled(t.alice(), ABEBE, 0);   // Samedi 4 unc

        CardView bobSmall = t.spawnVampire(t.bob(), ABU_NUWASI, 3);     // cap 3
        CardView bobEquip = t.attachInPlayCard(t.bob(), bobSmall, IR_GOGGLES);
        CardView bobCorpse = t.spawnAlly(t.bob(), CORPSE, 3);

        // 1. Fleecing the Gaje (100746): steal equipment from younger opponent vampire
        CardView fleecing = t.spawnHandCard(t.alice(), FLEECING_GAJE);
        t.playAction(t.alice(), FLEECING_GAJE, alexis, fleecing, Arg.of(Attributes.TARGET_MINION, bobSmall.id().toString()), Arg.of(Attributes.OPTION, bobEquip.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobEquip.attachedToId()).contains(alexis.id());

        // 2. Go Anarch (100840): attach, Anarch sect, unlock
        CardView goAnarch = t.spawnHandCard(t.alice(), GO_ANARCH);
        t.playAction(t.alice(), GO_ANARCH, adelaide, goAnarch);
        t.resolveCurrentActionUnblocked();
        assertThat(adelaide.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(adelaide.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Haqim's Law: Leadership (100885): oldest ready Banu Haqim controller gains 2 pool
        int alicePool = t.alice().pool();
        CardView haqim = t.spawnHandCard(t.alice(), HAQIMS_LAW);
        t.playAction(t.alice(), HAQIMS_LAW, alAshrad, haqim);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePool + 2);

        // 4. Inside Dirt (100990): burn Edge to burn 3 pool from prey
        t.game().view().setEdgeHolder(t.alice().id());
        int bobPool = t.bob().pool();
        CardView inside = t.spawnHandCard(t.alice(), INSIDE_DIRT);
        t.playAction(t.alice(), INSIDE_DIRT, aaron, inside,
                Arg.of(Attributes.TARGET_MINION, t.bob().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().edgeHolderId()).isEmpty();
        assertThat(t.bob().pool()).isEqualTo(bobPool - 3);

        // 5. Khabar: Loyalty (101045): +2 blood to younger unc Banu Haqim
        alAshrad.set(Attributes.LOCKED, false);
        CardView khabar = t.spawnHandCard(t.alice(), KHABAR_LOYALTY);
        t.playAction(t.alice(), KHABAR_LOYALTY, alAshrad, khabar,
                Arg.of(Attributes.TARGET_CARD, adisaUnc.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(adisaUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 6. Kindred Intelligence (101050): top crypt card moves to uncontrolled
        CardView cryptCard = t.spawnCryptCard(t.alice(), ANGEL_CHAV);
        CardView ki = t.spawnHandCard(t.alice(), KINDRED_INTEL);
        t.playAction(t.alice(), KINDRED_INTEL, alonso, ki);
        t.resolveCurrentActionUnblocked();
        assertThat(cryptCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // 7. Legend of the Leopard (101090): steal prey's ally
        CardView legend = t.spawnHandCard(t.alice(), LEGEND_LEOPARD);
        t.playAction(t.alice(), LEGEND_LEOPARD, abiku, legend,
                Arg.of(Attributes.TARGET_MINION, bobCorpse.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobCorpse.controllerId()).isEqualTo(t.alice().id());

        // 8. Little Mountain Cemetery (101113): acting Samedi + younger unc Samedi each +1 blood
        CardView lmc = t.spawnHandCard(t.alice(), LITTLE_MTN);
        t.playAction(t.alice(), LITTLE_MTN, baron, lmc);
        t.resolveCurrentActionUnblocked();
        assertThat(baron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(abebeUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    @Test
    void minionActionsPart2ControlAndUnlockWave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView amen = t.spawnVampire(t.alice(), AMENOPHOBIS, 5);      // SER
        CardView alexa = t.spawnVampire(t.alice(), ALEXA, 5);           // DOM 8
        CardView baron = t.spawnVampire(t.alice(), THE_BARON, 5);       // Samedi
        CardView blanche = t.spawnVampire(t.alice(), BLANCHE, 4);       // OBE 6
        CardView aliciaB = t.spawnVampire(t.alice(), ALICIA_B, 4);      // DEM
        CardView arianne = t.spawnVampire(t.alice(), ARIANNE, 4);       // Toreador anti 7
        CardView carter = t.spawnVampire(t.alice(), CARTER, 2);         // Toreador anti 2
        CardView andrei = t.spawnVampire(t.alice(), ANDREI, 2);         // Ravnos 5
        CardView adri = t.spawnVampire(t.alice(), ADRI, 1);             // Ravnos 2

        CardView bobVamp = t.spawnVampire(t.bob(), ABD, 4);             // cap 5
        CardView bobRet = t.attachInPlayCard(t.bob(), bobVamp, RAVEN_SPY);
        CardView bobEq = t.attachInPlayCard(t.bob(), bobVamp, IR_GOGGLES);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), HACKERSPACE);      // free location
        CardView aliceAlly = t.spawnAlly(t.alice(), BRIGITTE, 1);       // damaged (1/3 life)

        // 1. Lure of the Serpent (101134) [ser]: steal retainer
        CardView lure = t.spawnHandCard(t.alice(), LURE_SERPENT);
        t.playCardAction(t.alice(), lure, 0, amen,
                Arg.of(Attributes.TARGET_CARD, bobRet.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRet.attachedToId()).contains(amen.id());

        // 2. Mesmerize (101205) [DOM]: steal equipment from younger vampire
        CardView mesm = t.spawnHandCard(t.alice(), MESMERIZE);
        t.playCardAction(t.alice(), mesm, 1, alexa,
                Arg.of(Attributes.TARGET_CARD, bobEq.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobEq.attachedToId()).contains(alexa.id());

        // 3. New Management (101280): steal free location
        alexa.set(Attributes.LOCKED, false);
        CardView newMgmt = t.spawnHandCard(t.alice(), NEW_MANAGEMENT);
        t.playAction(t.alice(), NEW_MANAGEMENT, alexa, newMgmt,
                Arg.of(Attributes.TARGET_CARD, bobLoc.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.controllerId()).isEqualTo(t.alice().id());

        // 4. Off Kilter (101316): no Edge -> +1 pool & get Edge; with Edge -> burn Edge for +2 pool
        int pool1 = t.alice().pool();
        CardView ok1 = t.spawnHandCard(t.alice(), OFF_KILTER);
        t.playCardAction(t.alice(), ok1, 0, baron);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(pool1 + 1);
        assertThat(t.game().view().edgeHolderId()).contains(t.alice().id());

        baron.set(Attributes.LOCKED, false);
        CardView ok2 = t.spawnHandCard(t.alice(), OFF_KILTER);
        t.playCardAction(t.alice(), ok2, 1, baron,
                Arg.of(Attributes.OPTION, "burn"));
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(pool1 + 3);
        assertThat(t.game().view().edgeHolderId()).isEmpty();

        // 5. Panacea (101348) [OBE]: heal damaged ally + unlock next discard
        CardView panacea = t.spawnHandCard(t.alice(), PANACEA);
        t.playCardAction(t.alice(), panacea, 2, blanche,
                Arg.of(Attributes.TARGET_MINION, aliceAlly.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(aliceAlly.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isTrue();

        // 6. Passion (101356) [DEM]: +1 stealth lock prey minion
        CardView passion = t.spawnHandCard(t.alice(), PASSION);
        t.playCardAction(t.alice(), passion, 1, aliciaB,
                Arg.of(Attributes.TARGET_MINION, bobVamp.id().toString()));
        ActionView passionAct = t.game().view().currentAction().orElseThrow();
        assertThat(passionAct.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 7. Patronage (101375): unlock younger Toreador antitribu + actor; max 1/turn
        carter.set(Attributes.LOCKED, true);
        CardView pat1 = t.spawnHandCard(t.alice(), PATRONAGE);
        t.playAction(t.alice(), PATRONAGE, arianne, pat1,
                Arg.of(Attributes.TARGET_MINION, carter.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(carter.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(arianne.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        CardView pat2 = t.spawnHandCard(t.alice(), PATRONAGE);
        assertThat(t.usableActions(pat2, arianne)).isEmpty();

        // 8. Patshiv (101376): each ready unlocked Ravnos gains 1 blood
        CardView patshiv = t.spawnHandCard(t.alice(), PATSHIV);
        t.playAction(t.alice(), PATSHIV, andrei, patshiv);
        t.resolveCurrentActionUnblocked();
        // andrei is locked when acting, adri is unlocked -> adri gains 1 blood
        assertThat(adri.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void minionActionsPart3Wave14() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView andre = t.spawnVampire(t.alice(), ANDRE, 4);           // Gangrel
        CardView aliciaC = t.spawnVampire(t.alice(), ALICIA_C, 5);      // Lasombra OBT
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 5);         // Seraph Black Hand
        CardView aredhel = t.spawnVampire(t.alice(), AREDHEL, 3);       // Black Hand
        CardView alcoan = t.spawnVampire(t.alice(), ALCOAN, 5);         // Harbinger of Skulls NEC
        CardView amisa = t.spawnVampire(t.alice(), AMISA, 5);           // SER
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 5);         // CHI
        CardView aaron = t.spawnVampire(t.alice(), AARON, 4);           // Nosferatu anti
        CardView aliciaB = t.spawnVampire(t.alice(), ALICIA_B, 4);      // DEM

        CardView bobPrince = t.spawnVampire(t.bob(), ALEXA, 5);         // Titled Prince
        CardView bobUnc = t.spawnUncontrolled(t.bob(), CARTER, 2);
        CardView bobAlly1 = t.spawnAlly(t.bob(), CORPSE, 3);
        CardView bobAlly2 = t.spawnAlly(t.bob(), CORPSE, 3);

        // 1. Ritual Challenge (101641): attach +1 strength
        int strBefore = andre.integerValue(Attributes.STRENGTH, 1).value();
        CardView rc = t.spawnHandCard(t.alice(), RITUAL_CHALLENGE);
        t.playAction(t.alice(), RITUAL_CHALLENGE, andre, rc);
        t.resolveCurrentActionUnblocked();
        assertThat(rc.attachedToId()).contains(andre.id());
        assertThat(andre.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore + 1);

        // 2. Summon the Abyss (101900) [OBT]: +1 stealth, each prey vampire burns 1 blood
        CardView summon = t.spawnHandCard(t.alice(), SUMMON_ABYSS);
        t.playCardAction(t.alice(), summon, 1, aliciaC);
        t.resolveCurrentActionUnblocked();
        assertThat(bobPrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 3. Tattoo Signal (101946): attach to Seraph -> lock to unlock another Black Hand
        CardView tattoo = t.spawnHandCard(t.alice(), TATTOO_SIGNAL);
        t.playAction(t.alice(), TATTOO_SIGNAL, appius, tattoo);
        t.resolveCurrentActionUnblocked();
        aredhel.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), TATTOO_SIGNAL + ":unlock", appius, tattoo,
                Arg.of(Attributes.TARGET_MINION, aredhel.id().toString()));
        assertThat(aredhel.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(tattoo.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 4. Threading the Path of Orpheus (101977): burn opponent card on own vampire + lock host
        CardView oppCard = t.attachInPlayCard(t.bob(), aredhel, WRIT_ACCEPTANCE);
        CardView orpheus = t.spawnHandCard(t.alice(), THREADING_ORPHEUS);
        t.playAction(t.alice(), THREADING_ORPHEUS, alcoan, orpheus,
                Arg.of(Attributes.TARGET_CARD, oppCard.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(oppCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(aredhel.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 5. Thrones Crumble (101981) [SER]: burn 2 blood from titled vampire + lock
        CardView thrones = t.spawnHandCard(t.alice(), THRONES_CRUMBLE);
        t.playCardAction(t.alice(), thrones, 1, amisa,
                Arg.of(Attributes.TARGET_MINION, bobPrince.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobPrince.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(bobPrince.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 6. The Trick of the Danya (102024) [chi]: move 1 blood from prey's uncontrolled to pool
        int alicePool = t.alice().pool();
        CardView danya = t.spawnHandCard(t.alice(), TRICK_DANYA);
        t.playAction(t.alice(), TRICK_DANYA, alexis, danya, Arg.of(Attributes.TARGET_CARD, bobUnc.id().toString()), Arg.of(Attributes.TARGET_MINION, t.alice().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(alicePool + 1);

        // 7. Vermin Channel (102112): +3 stealth D bleed
        int bobPool = t.bob().pool();
        CardView vermin = t.spawnHandCard(t.alice(), VERMIN_CHANNEL);
        t.playAction(t.alice(), VERMIN_CHANNEL, aaron, vermin);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPool - 1);

        // 8. Wave of Insanity (102160) [DEM]: lock all allies
        CardView wave = t.spawnHandCard(t.alice(), WAVE_INSANITY);
        t.playCardAction(t.alice(), wave, 1, aliciaB);
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobAlly2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 9. Whispers from the Dead (102175) [NEC]: +1 stealth retrieve library card from ash heap
        alcoan.set(Attributes.LOCKED, false);
        CardView ashCard = t.spawnAshHeapCard(t.alice(), BLOOD_DOLL);
        CardView whispers = t.spawnHandCard(t.alice(), WHISPERS_DEAD);
        t.playCardAction(t.alice(), whispers, 1, alcoan,
                Arg.of(Attributes.TARGET_CARD, ashCard.id().toString()));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(ashCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // 10. Zip Line (102209): +2 stealth attach -> burn for +1 stealth modifier
        aaron.set(Attributes.LOCKED, false);
        CardView zip = t.spawnHandCard(t.alice(), ZIP_LINE);
        t.playAction(t.alice(), ZIP_LINE, aaron, zip);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(zip.attachedToId()).contains(aaron.id());
        aaron.set(Attributes.LOCKED, false);
        CardView zipBlocker = t.spawnVampire(t.bob(), "200001", 4);
        t.game().reconcile();
        t.playAction(t.alice(), StandardGameActions.BLEED, aaron, null);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), zipBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), ZIP_LINE + ":stealth", aaron, zip);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        assertThat(zip.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
    }
}
