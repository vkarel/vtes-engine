package net.vekn.vtes.cards;

import java.util.stream.Stream;

import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameterized and edge-case tests for Wave 1 Political Title referendums:
 * all 9 {@code <Clan> Justicar} cards, all 27 {@code Praxis Seizure: <City>} cards,
 * and all 23 {@code Crusade: <City>} cards.
 */
class PoliticalTitleReferendumsTest {

    // Untitled Camarilla vampires by clan
    private static final String CAM_BANU_HAQIM = "200007";   // Abid bin Haji (cap 7)
    private static final String CAM_BRUJAH = "201635";       // Adelino Da Silva (cap 5)
    private static final String CAM_GANGREL = "200081";      // Andre the Manipulator (cap 6)
    private static final String CAM_LASOMBRA = "201710";     // Azucena (cap 5)
    private static final String CAM_MALKAVIAN = "201634";    // Abraham Mellon (cap 8)
    private static final String CAM_NOSFERATU = "200061";    // Alonzo Guillen (cap 6)
    private static final String CAM_TOREADOR = "200016";     // Adrianne (cap 6)
    private static final String CAM_TREMERE = "201623";      // Abraham DuSable (cap 8)
    private static final String CAM_VENTRUE = "200040";      // Alan Sovereign (cap 6)

    // Untitled Sabbat vampires by clan
    private static final String SAB_VENTRUE_A = "200027";    // Aimery Methuin (cap 7)
    private static final String SAB_TREMERE_A = "200044";    // Alejandro Aguirre (cap 5)
    private static final String SAB_LASOMBRA = "201734";     // Abderrahim (cap 9)
    private static final String SAB_TOREADOR_A = "200133";   // Arianne (cap 7)
    private static final String SAB_GANGREL_A = "200034";    // Aksinya Daclau (cap 9)
    private static final String SAB_MALKAVIAN_A = "200137";  // Aristotle de Laurent (cap 9)
    private static final String SAB_TZIMISCE = "200113";     // Anton (cap 8)
    private static final String SAB_NOSFERATU_A = "200179";  // Beast (cap 7)
    private static final String SAB_BRUJAH_A = "200046";     // Alessandro Garcia (cap 4)

    // Other specific test vampires
    private static final String IND_GIOVANNI = "200010";     // Accorri Giovanni (cap 6)
    private static final String LUCITA_IND = "200874";       // Lucita (Independent)
    private static final String LUCITA_SABBAT = "200875";    // Lucita (ADV, Sabbat)
    private static final String DEMOCRITUS = "200335";       // Printed Ventrue Justicar
    private static final String REBEKAH = "201170";          // Printed Prince of Athens
    private static final String ANTONIO_DELGADO = "200117";  // Printed Archbishop of Atlanta

    static Stream<Arguments> allJusticars() {
        return Stream.of(
                Arguments.of("102268", CAM_BANU_HAQIM, CAM_VENTRUE),
                Arguments.of("100262", CAM_BRUJAH, CAM_VENTRUE),
                Arguments.of("100806", CAM_GANGREL, CAM_VENTRUE),
                Arguments.of("102272", CAM_LASOMBRA, CAM_VENTRUE),
                Arguments.of("101154", CAM_MALKAVIAN, CAM_VENTRUE),
                Arguments.of("101299", CAM_NOSFERATU, CAM_VENTRUE),
                Arguments.of("101990", CAM_TOREADOR, CAM_VENTRUE),
                Arguments.of("102021", CAM_TREMERE, CAM_VENTRUE),
                Arguments.of("102111", CAM_VENTRUE, CAM_BRUJAH));
    }

    @ParameterizedTest
    @MethodSource("allJusticars")
    void clanJusticarGrantsClanBonusVoteAndJusticarTitle(
            String cardId, String sameClanCamId, String otherClanCamId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView candidate = t.spawnVampire(t.alice(), sameClanCamId, 5);
        CardView outsider = t.spawnVampire(t.bob(), otherClanCamId, 5);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), cardId, candidate, card);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, candidate);

        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        assertThat(ref.totalVotesForMinion(candidate)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(outsider)).isEqualTo(0);

        t.resolveReferendumFor(t.alice(), candidate);

        assertThat(card.region()).isEqualTo(Region.IN_PLAY);
        assertThat(candidate.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.JUSTICAR);
        assertThat(t.cards().byId(cardId).isUnique()).isTrue();
    }

    @Test
    void clanJusticarContestsPrintedJusticarOfSameClan() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alan = t.spawnVampire(t.alice(), CAM_VENTRUE, 6);
        CardView democritus = t.spawnVampire(t.bob(), DEMOCRITUS, 10);
        CardView card = t.spawnHandCard(t.alice(), "102111");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "102111", alan, card);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, alan);

        // Pass the referendum with Alan's bonus vote (Bob abstains)
        t.resolveReferendumFor(t.alice(), alan);

        assertThat(alan.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.JUSTICAR);
        assertThat(alan.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(democritus.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }

    static Stream<Arguments> plainPraxisSeizures() {
        return Stream.of(
                Arguments.of("101447", "Amsterdam"),
                Arguments.of("101449", "Atlanta"),
                Arguments.of("101452", "Boston"),
                Arguments.of("101455", "Chicago"),
                Arguments.of("101456", "Cleveland"),
                Arguments.of("101457", "Dallas"),
                Arguments.of("101458", "Dublin"),
                Arguments.of("101459", "Frankfurt"),
                Arguments.of("101462", "Houston"),
                Arguments.of("101464", "London"),
                Arguments.of("101465", "Miami"),
                Arguments.of("101469", "Seattle"),
                Arguments.of("101472", "Washington, D.C."),
                Arguments.of("102307", "York"));
    }

    @ParameterizedTest
    @MethodSource("plainPraxisSeizures")
    void plainPraxisSeizureGrantsPrinceOfCityToCamarillaCaller(String cardId, String expectedCity) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), CAM_VENTRUE, 6);
        CardView sabbat = t.spawnVampire(t.alice(), SAB_LASOMBRA, 7);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        assertThat(t.cards().byId(cardId).isImplemented()).isTrue();
        assertThat(t.game().gameActionDefinitions().byId(cardId).isAssignable(t.game(), sabbat)).isFalse();

        t.playAction(t.alice(), cardId, caller, card);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        assertThat(card.region()).isEqualTo(Region.IN_PLAY);
        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(caller.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(t.cards().byId(cardId).get(Card.CITY)).isEqualTo(expectedCity);
    }

    static Stream<Arguments> clanCapacityPraxisSeizures() {
        return Stream.of(
                Arguments.of("101448", "Athens", CAM_TREMERE, CAM_BRUJAH),
                Arguments.of("101450", "Barcelona", CAM_TREMERE, CAM_BRUJAH),
                Arguments.of("101451", "Berlin", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101453", "Brussels", CAM_NOSFERATU, CAM_BRUJAH),
                Arguments.of("101454", "Cairo", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101460", "Geneva", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101461", "Glasgow", CAM_GANGREL, CAM_BRUJAH),
                Arguments.of("101466", "Monaco", CAM_TOREADOR, CAM_BRUJAH),
                Arguments.of("101467", "Paris", CAM_TOREADOR, CAM_BRUJAH),
                Arguments.of("101468", "Rome", CAM_BRUJAH, CAM_VENTRUE),
                Arguments.of("101470", "Stockholm", CAM_MALKAVIAN, CAM_BRUJAH));
    }

    @ParameterizedTest
    @MethodSource("clanCapacityPraxisSeizures")
    void clanCapacityPraxisSeizureIncreasesCapacityOnlyForMatchingClan(
            String cardId, String expectedCity, String bonusClanVampId, String otherClanVampId) {
        // Matching clan gains +1 capacity
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView matching = t1.spawnVampire(t1.alice(), bonusClanVampId, 5);
        int baseCapMatch = matching.integerValue(Attributes.CAPACITY, 0).value();
        CardView card1 = t1.spawnHandCard(t1.alice(), cardId);
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), cardId, matching, card1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), matching);

        assertThat(matching.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(matching.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(matching.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(baseCapMatch + 1);

        // Non-matching clan gets Prince title without +1 capacity
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView other = t2.spawnVampire(t2.alice(), otherClanVampId, 5);
        int baseCapOther = other.integerValue(Attributes.CAPACITY, 0).value();
        CardView card2 = t2.spawnHandCard(t2.alice(), cardId);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), cardId, other, card2);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), other);

        assertThat(other.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(other.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(other.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(baseCapOther);
    }

    static Stream<Arguments> clanLockVotePraxisSeizures() {
        return Stream.of(
                Arguments.of("101463", "Istanbul", CAM_BANU_HAQIM, CAM_VENTRUE),
                Arguments.of("101471", "Venice", IND_GIOVANNI, CAM_VENTRUE));
    }

    @ParameterizedTest
    @MethodSource("clanLockVotePraxisSeizures")
    void istanbulAndVeniceGrantClanVotesAndLockClanWhenCallerIsOutsider(
            String cardId, String expectedCity, String affectedClanVampId, String outsiderCamId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), outsiderCamId, 6);
        CardView affected = t.spawnVampire(t.bob(), affectedClanVampId, 6);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), cardId, caller, card);
        t.resolveCurrentActionUnblocked();

        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        assertThat(ref.totalVotesForMinion(affected)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(caller)).isEqualTo(0);

        t.resolveReferendumFor(t.alice(), caller);

        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(caller.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(affected.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void praxisSeizureIstanbulDoesNotLockBanuHaqimWhenCallerIsBanuHaqim() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), CAM_BANU_HAQIM, 7);
        CardView otherBanu = t.spawnVampire(t.bob(), CAM_BANU_HAQIM, 7);
        CardView card = t.spawnHandCard(t.alice(), "101463");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101463", caller, card);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(otherBanu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void praxisSeizureAthensContestsPrintedPrinceOfAthens() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), CAM_TREMERE, 8);
        CardView rebekah = t.spawnVampire(t.bob(), REBEKAH, 8);
        CardView card = t.spawnHandCard(t.alice(), "101448");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101448", caller, card);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(rebekah.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }

    static Stream<Arguments> plainCrusades() {
        return Stream.of(
                Arguments.of("100453", "Atlanta"),
                Arguments.of("100457", "Chicago"),
                Arguments.of("100458", "Detroit"),
                Arguments.of("100460", "Frankfurt"),
                Arguments.of("100462", "Houston"),
                Arguments.of("100465", "Mexico City"),
                Arguments.of("100466", "Miami"),
                Arguments.of("100467", "New York"),
                Arguments.of("100468", "Paris"),
                Arguments.of("100469", "Philadelphia"),
                Arguments.of("100470", "Pittsburgh"),
                Arguments.of("100472", "Toronto"));
    }

    @ParameterizedTest
    @MethodSource("plainCrusades")
    void plainCrusadeGrantsArchbishopOfCityToSabbatCaller(String cardId, String expectedCity) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), SAB_LASOMBRA, 7);
        CardView camarilla = t.spawnVampire(t.alice(), CAM_VENTRUE, 6);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        assertThat(t.cards().byId(cardId).isImplemented()).isTrue();
        assertThat(t.game().gameActionDefinitions().byId(cardId).isAssignable(t.game(), camarilla)).isFalse();

        t.playAction(t.alice(), cardId, caller, card);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        assertThat(card.region()).isEqualTo(Region.IN_PLAY);
        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(caller.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(t.cards().byId(cardId).get(Card.CITY)).isEqualTo(expectedCity);
    }

    static Stream<Arguments> clanUnlockCrusades() {
        return Stream.of(
                Arguments.of("100451", "Amsterdam", SAB_VENTRUE_A, SAB_LASOMBRA),
                Arguments.of("100454", "Barcelona", SAB_TREMERE_A, SAB_LASOMBRA),
                Arguments.of("100455", "Berlin", SAB_LASOMBRA, SAB_TZIMISCE),
                Arguments.of("100456", "Brussels", SAB_TOREADOR_A, SAB_LASOMBRA),
                Arguments.of("100459", "Dublin", SAB_GANGREL_A, SAB_LASOMBRA),
                Arguments.of("100461", "Geneva", SAB_MALKAVIAN_A, SAB_LASOMBRA),
                Arguments.of("100463", "Istanbul", SAB_TZIMISCE, SAB_LASOMBRA),
                Arguments.of("100464", "London", SAB_NOSFERATU_A, SAB_LASOMBRA),
                Arguments.of("100471", "Rome", SAB_BRUJAH_A, SAB_LASOMBRA),
                Arguments.of("100473", "Washington, D.C.", SAB_VENTRUE_A, SAB_LASOMBRA));
    }

    @ParameterizedTest
    @MethodSource("clanUnlockCrusades")
    void clanUnlockCrusadeUnlocksMatchingClanDuringNextDiscardPhase(
            String cardId, String expectedCity, String matchingSabbatId, String otherSabbatId) {
        // Matching Sabbat clan unlocks during next discard phase
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView matching = t1.spawnVampire(t1.alice(), matchingSabbatId, 5);
        CardView card1 = t1.spawnHandCard(t1.alice(), cardId);
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), cardId, matching, card1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), matching);

        assertThat(matching.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(matching.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(matching.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(matching.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isTrue();

        t1.game().view().setPhase(Phase.DISCARD);
        assertThat(matching.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Non-matching Sabbat clan stays locked during discard phase
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView other = t2.spawnVampire(t2.alice(), otherSabbatId, 5);
        CardView card2 = t2.spawnHandCard(t2.alice(), cardId);
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), cardId, other, card2);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), other);

        assertThat(other.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(other.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
        assertThat(other.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)).isFalse();
        t2.game().view().setPhase(Phase.DISCARD);
        assertThat(other.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void crusadeAragonAttachesToSabbatLucitaWhenInPlayAndToCallerOtherwise() {
        // Sabbat Lucita in play -> card attaches to Lucita instead of caller
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView caller1 = t1.spawnVampire(t1.alice(), SAB_TZIMISCE, 8);
        CardView lucitaSabbat = t1.spawnVampire(t1.bob(), LUCITA_SABBAT, 8);
        CardView card1 = t1.spawnHandCard(t1.alice(), "100452");
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100452", caller1, card1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), caller1);

        assertThat(lucitaSabbat.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(lucitaSabbat.value(Attributes.CITY, null).value()).isEqualTo("Aragon");
        assertThat(caller1.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(caller1.value(Attributes.CITY, null).value()).isNull();

        // Independent Lucita in play (not Sabbat) -> card attaches to caller
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView caller2 = t2.spawnVampire(t2.alice(), SAB_TZIMISCE, 8);
        CardView lucitaInd = t2.spawnVampire(t2.bob(), LUCITA_IND, 8);
        CardView card2 = t2.spawnHandCard(t2.alice(), "100452");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100452", caller2, card2);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), caller2);

        assertThat(caller2.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(caller2.value(Attributes.CITY, null).value()).isEqualTo("Aragon");
        assertThat(lucitaInd.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(lucitaInd.value(Attributes.CITY, null).value()).isNull();
    }

    @Test
    void crusadeAtlantaContestsPrintedArchbishopOfAtlanta() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), SAB_LASOMBRA, 9);
        CardView antonio = t.spawnVampire(t.bob(), ANTONIO_DELGADO, 9);
        CardView card = t.spawnHandCard(t.alice(), "100453");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100453", caller, card);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        assertThat(caller.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(caller.value(Attributes.CITY, null).value()).isEqualTo("Atlanta");
        assertThat(caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(antonio.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }

    static Stream<Arguments> allFeeStakes() {
        return Stream.of(
                Arguments.of("100712", "Boston"),
                Arguments.of("100713", "Corte"),
                Arguments.of("100714", "Los Angeles"),
                Arguments.of("100715", "New York"),
                Arguments.of("100716", "Perth"),
                Arguments.of("100717", "Seattle"));
    }

    @ParameterizedTest
    @MethodSource("allFeeStakes")
    void feeStakeGrantsBaronTitleAndCityToAnarch(String cardId, String expectedCity) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), "201577", 5); // Aluc (Anarch, cap 5)
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        assertThat(t.cards().byId(cardId).isImplemented()).isTrue();
        assertThat(t.cards().byId(cardId).get(Card.CITY)).isEqualTo(expectedCity);

        t.playAction(t.alice(), cardId, anarch, card);
        t.resolveCurrentActionUnblocked();

        assertThat(card.region()).isEqualTo(Region.IN_PLAY);
        assertThat(anarch.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(anarch.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);
    }

    @Test
    void feeStakeLosAngelesContestsMergedBaronOfLosAngelesAndSecondCopy() {
        // Contesting against merged Jeremy MacNeil (Baron of Los Angeles)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView aluc = t1.spawnVampire(t1.alice(), "201577", 5);
        CardView jeremy = t1.spawnVampire(t1.bob(), "200694", 7);
        jeremy.set(Attributes.MERGED, true);
        CardView feeStakeLa = t1.spawnHandCard(t1.alice(), "100714");
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100714", aluc, feeStakeLa);
        t1.resolveCurrentActionUnblocked();

        assertThat(aluc.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(aluc.value(Attributes.CITY, null).value()).isEqualTo("Los Angeles");
        assertThat(aluc.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(jeremy.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();

        // Contesting against a second Fee Stake: Los Angeles triggers title contest (not card contest)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceAnarch = t2.spawnVampire(t2.alice(), "201577", 5);
        CardView bobAnarch = t2.spawnVampire(t2.bob(), "201577", 5);
        bobAnarch.set(Attributes.CARD_ID, "201635"); // distinct vampire, set Anarch cap 5
        bobAnarch.set(Attributes.SECT, net.vekn.vtes.enums.Sect.ANARCH);
        CardView fs1 = t2.spawnHandCard(t2.alice(), "100714");
        CardView fs2 = t2.spawnHandCard(t2.bob(), "100714");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100714", aliceAnarch, fs1);
        t2.resolveCurrentActionUnblocked();
        assertThat(aliceAnarch.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        t2.enterMinionPhase(t2.bob());
        t2.playAction(t2.bob(), "100714", bobAnarch, fs2);
        t2.resolveCurrentActionUnblocked();

        assertThat(fs1.isContested()).isFalse();
        assertThat(fs2.isContested()).isFalse();
        assertThat(aliceAnarch.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(bobAnarch.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }

    static Stream<Arguments> clanBonusFeeStakes() {
        return Stream.of(
                Arguments.of("100712", "Boston", CAM_TOREADOR, CAM_VENTRUE),
                Arguments.of("100715", "New York", CAM_BRUJAH, CAM_VENTRUE),
                Arguments.of("100717", "Seattle", CAM_GANGREL, CAM_VENTRUE));
    }

    @ParameterizedTest
    @MethodSource("clanBonusFeeStakes")
    void feeStakeBostonNewYorkSeattleGrantBonusVoteToMatchingClanWhenCallingReferendum(
            String feeStakeId, String expectedCity, String matchingVampId, String otherVampId) {
        // Matching clan gets Baron (2) + 1 = 3 votes when calling a referendum
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView matching = t1.spawnVampire(t1.alice(), matchingVampId, 6);
        matching.set(Attributes.SECT, net.vekn.vtes.enums.Sect.ANARCH);
        CardView fs1 = t1.spawnHandCard(t1.alice(), feeStakeId);
        CardView pol1 = t1.spawnHandCard(t1.alice(), "100065"); // Ancilla Empowerment
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), feeStakeId, matching, fs1);
        t1.resolveCurrentActionUnblocked();
        assertThat(matching.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);

        matching.set(Attributes.LOCKED, false);
        t1.playAction(t1.alice(), "100065", matching, pol1);
        t1.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t1.currentReferendum();
        assertThat(ref1).isNotNull();
        assertThat(ref1.totalVotesForMinion(matching)).isEqualTo(3);

        // Non-matching clan gets only Baron (2) votes when calling a referendum
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView other = t2.spawnVampire(t2.alice(), otherVampId, 6);
        other.set(Attributes.SECT, net.vekn.vtes.enums.Sect.ANARCH);
        CardView fs2 = t2.spawnHandCard(t2.alice(), feeStakeId);
        CardView pol2 = t2.spawnHandCard(t2.alice(), "100065");
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), feeStakeId, other, fs2);
        t2.resolveCurrentActionUnblocked();
        assertThat(other.value(Attributes.CITY, null).value()).isEqualTo(expectedCity);

        other.set(Attributes.LOCKED, false);
        t2.playAction(t2.alice(), "100065", other, pol2);
        t2.resolveCurrentActionUnblocked();
        ReferendumView ref2 = t2.currentReferendum();
        assertThat(ref2).isNotNull();
        assertThat(ref2.totalVotesForMinion(other)).isEqualTo(2);
    }

    @Test
    void cityTitlesContestAcrossBaronPrinceAndArchbishopForSameCityOnly() {
        // 1. Baron vs Prince (Boston: Fee Stake: Boston vs Praxis Seizure: Boston) + yield burns Fee Stake
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baron = t1.spawnVampire(t1.alice(), "201577", 5); // Aluc (Anarch, cap 5)
        CardView prince = t1.spawnVampire(t1.bob(), CAM_VENTRUE, 6);
        CardView feeStakeBoston = t1.spawnHandCard(t1.alice(), "100712"); // Fee Stake: Boston
        CardView praxisBoston = t1.spawnHandCard(t1.bob(), "101452");     // Praxis Seizure: Boston
        t1.game().reconcile();

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100712", baron, feeStakeBoston);
        t1.resolveCurrentActionUnblocked();
        assertThat(baron.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), "101452", prince, praxisBoston);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.bob(), prince);

        assertThat(baron.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(baron.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(prince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(t1.game().hasOtherTitleContender(baron)).isTrue();
        assertThat(t1.game().hasOtherTitleContender(prince)).isTrue();

        // Yielding contested Baron title burns Fee Stake: Boston and clears both title and city
        t1.enterUnlockPhase(t1.alice());
        t1.playAction(t1.alice(), net.vekn.vtes.effects.standard.StandardGameActions.YIELD_TITLE_CONTEST, baron, null);
        assertThat(feeStakeBoston.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(baron.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(baron.value(Attributes.CITY, null).value()).isNullOrEmpty();
        assertThat(t1.game().hasOtherTitleContender(prince)).isFalse();

        // 2. Prince vs Archbishop (Atlanta: Praxis Seizure: Atlanta vs printed Archbishop Antonio Delgado)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView princeAtlanta = t2.spawnVampire(t2.alice(), CAM_VENTRUE, 6);
        CardView archbishopAtlanta = t2.spawnVampire(t2.bob(), ANTONIO_DELGADO, 9);
        CardView praxisAtlanta = t2.spawnHandCard(t2.alice(), "101449"); // Praxis Seizure: Atlanta
        t2.game().reconcile();

        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "101449", princeAtlanta, praxisAtlanta);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), princeAtlanta);

        assertThat(princeAtlanta.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(archbishopAtlanta.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(princeAtlanta.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(archbishopAtlanta.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(t2.game().hasOtherTitleContender(princeAtlanta)).isTrue();
        assertThat(t2.game().hasOtherTitleContender(archbishopAtlanta)).isTrue();

        // 3. Baron vs Archbishop (New York: Fee Stake: New York vs Crusade: New York)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView baronNy = t3.spawnVampire(t3.alice(), "201577", 5);
        CardView archbishopNy = t3.spawnVampire(t3.bob(), SAB_LASOMBRA, 7);
        CardView feeStakeNy = t3.spawnHandCard(t3.alice(), "100715"); // Fee Stake: New York
        CardView crusadeNy = t3.spawnHandCard(t3.bob(), "100467");    // Crusade: New York
        t3.game().reconcile();

        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "100715", baronNy, feeStakeNy);
        t3.resolveCurrentActionUnblocked();

        t3.enterMinionPhase(t3.bob());
        t3.playAction(t3.bob(), "100467", archbishopNy, crusadeNy);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.bob(), archbishopNy);

        assertThat(baronNy.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(archbishopNy.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(baronNy.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(archbishopNy.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(t3.game().hasOtherTitleContender(baronNy)).isTrue();
        assertThat(t3.game().hasOtherTitleContender(archbishopNy)).isTrue();

        // 4. Different cities do NOT contest each other (Baron of Boston, Prince of Athens, Archbishop of Atlanta)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView baronDiff = t4.spawnVampire(t4.alice(), "201577", 5);
        CardView princeDiff = t4.spawnVampire(t4.bob(), REBEKAH, 8);          // Prince of Athens
        CardView archbishopDiff = t4.spawnVampire(t4.bob(), ANTONIO_DELGADO, 9); // Archbishop of Atlanta
        CardView feeStakeDiff = t4.spawnHandCard(t4.alice(), "100712");      // Fee Stake: Boston
        t4.game().reconcile();

        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100712", baronDiff, feeStakeDiff);
        t4.resolveCurrentActionUnblocked();

        assertThat(baronDiff.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(princeDiff.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(archbishopDiff.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
    }
}
