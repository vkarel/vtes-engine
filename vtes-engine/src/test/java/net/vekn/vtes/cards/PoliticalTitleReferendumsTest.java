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
        assertThat(t.cards().byId(cardId).get(Card.CITY)).isEqualTo(expectedCity);
    }

    static Stream<Arguments> clanCapacityPraxisSeizures() {
        return Stream.of(
                Arguments.of("101448", CAM_TREMERE, CAM_BRUJAH),
                Arguments.of("101450", CAM_TREMERE, CAM_BRUJAH),
                Arguments.of("101451", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101453", CAM_NOSFERATU, CAM_BRUJAH),
                Arguments.of("101454", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101460", CAM_VENTRUE, CAM_BRUJAH),
                Arguments.of("101461", CAM_GANGREL, CAM_BRUJAH),
                Arguments.of("101466", CAM_TOREADOR, CAM_BRUJAH),
                Arguments.of("101467", CAM_TOREADOR, CAM_BRUJAH),
                Arguments.of("101468", CAM_BRUJAH, CAM_VENTRUE),
                Arguments.of("101470", CAM_MALKAVIAN, CAM_BRUJAH));
    }

    @ParameterizedTest
    @MethodSource("clanCapacityPraxisSeizures")
    void clanCapacityPraxisSeizureIncreasesCapacityOnlyForMatchingClan(
            String cardId, String bonusClanVampId, String otherClanVampId) {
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
        assertThat(other.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(baseCapOther);
    }

    static Stream<Arguments> clanLockVotePraxisSeizures() {
        return Stream.of(
                Arguments.of("101463", CAM_BANU_HAQIM, CAM_VENTRUE),
                Arguments.of("101471", IND_GIOVANNI, CAM_VENTRUE));
    }

    @ParameterizedTest
    @MethodSource("clanLockVotePraxisSeizures")
    void istanbulAndVeniceGrantClanVotesAndLockClanWhenCallerIsOutsider(
            String cardId, String affectedClanVampId, String outsiderCamId) {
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
        assertThat(t.cards().byId(cardId).get(Card.CITY)).isEqualTo(expectedCity);
    }

    static Stream<Arguments> clanUnlockCrusades() {
        return Stream.of(
                Arguments.of("100451", SAB_VENTRUE_A, SAB_LASOMBRA),
                Arguments.of("100454", SAB_TREMERE_A, SAB_LASOMBRA),
                Arguments.of("100455", SAB_LASOMBRA, SAB_TZIMISCE),
                Arguments.of("100456", SAB_TOREADOR_A, SAB_LASOMBRA),
                Arguments.of("100459", SAB_GANGREL_A, SAB_LASOMBRA),
                Arguments.of("100461", SAB_MALKAVIAN_A, SAB_LASOMBRA),
                Arguments.of("100463", SAB_TZIMISCE, SAB_LASOMBRA),
                Arguments.of("100464", SAB_NOSFERATU_A, SAB_LASOMBRA),
                Arguments.of("100471", SAB_BRUJAH_A, SAB_LASOMBRA),
                Arguments.of("100473", SAB_VENTRUE_A, SAB_LASOMBRA));
    }

    @ParameterizedTest
    @MethodSource("clanUnlockCrusades")
    void clanUnlockCrusadeUnlocksMatchingClanDuringNextDiscardPhase(
            String cardId, String matchingSabbatId, String otherSabbatId) {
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
        assertThat(caller1.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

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
        assertThat(lucitaInd.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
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
        assertThat(caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(antonio.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }
}
