package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;

/**
 * End-to-end tests for the remaining 2-Player allowed Political Action cards.
 */
class TwoPlayerPoliticalActionsTest {

    private record Setup(CardTestHarness t, CardView aliceVamp, CardView bobVamp) {
    }

    private static Setup createSetup(String aliceVampId, String bobVampId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.alice().set(Attributes.POOL, 30);
        t.bob().set(Attributes.POOL, 30);
        CardView aliceVamp = t.spawnVampire(t.alice(), aliceVampId, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), bobVampId, 4);
        return new Setup(t, aliceVamp, bobVamp);
    }

    @Test
    void anarchSalonGivesReadyAnarchsOneBloodAndControllersOnePool() {
        Setup s = createSetup("201664", "201576"); // Adrino (Anarch Baron, 2 votes), Aline (Anarch)
        s.aliceVamp().set(Attributes.BLOOD, 2);
        s.bobVamp().set(Attributes.BLOOD, 2);
        s.bobVamp().set(Attributes.CONTESTED, true); // Contested Anarch must not gain blood or grant pool
        CardView salon = s.t().spawnHandCard(s.t().alice(), "100056");

        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), salon)
                .passAllActionImpulse()
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());

        assertThat(s.aliceVamp().blood()).isEqualTo(3);
        assertThat(s.bobVamp().blood()).isEqualTo(2);
        assertThat(s.t().alice().pool()).isEqualTo(31);
        assertThat(s.t().bob().pool()).isEqualTo(30);
    }

    @Test
    void cardinalBenedictionBlocksNonSabbatVotesAndGrantsCardinalTitle() {
        Setup s = createSetup("201733", "201702"); // Aaradhya (Sabbat Cardinal), Marcos (Camarilla Prince)
        s.bobVamp().set(Attributes.TITLE, Title.PRISCUS.name()); // verify ballots also blocked for non-Sabbat
        CardView targetSabbat = s.t().spawnVampire(s.t().alice(), "201734", 4); // cap 9
        targetSabbat.set(Attributes.TITLE, Title.BISHOP.name()); // existing title will be replaced
        CardView cb = s.t().spawnHandCard(s.t().alice(), "100294");

        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), cb)
                .passAllActionImpulse()
                .provideArg(s.t().alice(), Attributes.TARGET_MINION, targetSabbat);

        ReferendumView ref = s.t().currentReferendum();
        assertThat(ref.totalVotesForMinion(s.bobVamp())).isZero();
        assertThat(ref.totalBallotsForMinion(s.bobVamp())).isZero();
        assertThat(ref.totalVotesForMinion(s.aliceVamp())).isGreaterThanOrEqualTo(3);
        ref.prohibitVoterSect(Sect.INDEPENDENT);
        assertThat(ref.isMinionEligibleToVote(s.aliceVamp())).isTrue();

        s.t().resolveReferendumFor(s.t().alice(), s.aliceVamp());

        assertThat(cb.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cb.attachedToId()).contains(targetSabbat.id());
        assertThat(targetSabbat.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.CARDINAL);
    }

    @Test
    void disputedTerritoryTransfersLocationControl() {
        Setup s = createSetup("201702", "201711"); // Marcos (Prince, 2 votes)
        CardView bobLoc = s.t().attachInPlayCard(s.t().bob(), s.t().bob(), "100135");
        CardView contestedLoc = s.t().attachInPlayCard(s.t().bob(), s.t().bob(), "100135");
        contestedLoc.set(Attributes.CONTESTED, true);
        CardView dt = s.t().spawnHandCard(s.t().alice(), "100557");

        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), dt).passAllActionImpulse();

        assertThatThrownBy(() -> s.t().provideArg(s.t().alice(), Attributes.TARGET_CARD, contestedLoc))
                .isInstanceOf(RuntimeException.class);

        s.t().provideArg(s.t().alice(), Attributes.TARGET_CARD, bobLoc)
                .provideArg(s.t().alice(), Attributes.TARGET_PLAYER, s.t().alice())
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());
        assertThat(bobLoc.controllerId()).isEqualTo(s.t().alice().id());
    }

    @Test
    void domainChallengeBurnsOnePoolPerLockedMinion() {
        Setup s = createSetup("201702", "201711"); // Marcos (Prince, 2 votes)
        s.t().spawnTorporVampire(s.t().bob(), "201711", 0); // Locked in torpor counts
        CardView aliceContestedLocked = s.t().spawnVampire(s.t().alice(), "201711", 4);
        aliceContestedLocked.set(Attributes.LOCKED, true);
        aliceContestedLocked.set(Attributes.CONTESTED, true); // Contested does not count
        s.bobVamp().set(Attributes.LOCKED, true); // Bob: 2 locked, Alice: 1 (Marcos)
        CardView dc = s.t().spawnHandCard(s.t().alice(), "100570");

        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), dc)
                .passAllActionImpulse()
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());

        assertThat(s.t().alice().pool()).isEqualTo(29);
        assertThat(s.t().bob().pool()).isEqualTo(28);
    }

    @Test
    void revolutionaryCouncilLocksAnarchsAndBurnsAllocatedTargets() {
        Setup s = createSetup("201664", "201711"); // Adrino (Anarch Baron, 2 votes)
        CardView aliceAnarch2 = s.t().spawnVampire(s.t().alice(), "201576", 4);
        CardView aliceAnarch3 = s.t().spawnVampire(s.t().alice(), "201576", 4);
        CardView bobLoc = s.t().attachInPlayCard(s.t().bob(), s.t().bob(), "100135");
        CardView bobEquip = s.t().attachInPlayCard(s.t().bob(), s.bobVamp(), "100001");
        CardView rc = s.t().spawnHandCard(s.t().alice(), "101631");

        // X = 2 ready unlocked Anarchs -> 2X = 4 points (2 pool to Bob, 1 bobLoc, 1 bobEquip)
        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), rc)
                .passAllActionImpulse()
                .provideArg(s.t().alice(), Attributes.TARGET_MINIONS, aliceAnarch2.id() + "," + aliceAnarch3.id())
                .provideArg(s.t().alice(), Attributes.ALLOCATIONS,
                        s.t().bob().id() + "=2," + bobLoc.id() + "=1," + bobEquip.id() + "=1")
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());

        assertThat(aliceAnarch2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(s.t().bob().pool()).isEqualTo(28);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobEquip.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(s.bobVamp().attachedViews()).doesNotContain(bobEquip);

        // X = 0 ("NONE", "NONE") is legal even when Baron is the only Anarch
        Setup sZero = createSetup("201664", "201711");
        CardView rcZero = sZero.t().spawnHandCard(sZero.t().alice(), "101631");
        sZero.t().playFirstUsableAction(sZero.t().alice(), sZero.aliceVamp(), rcZero)
                .passAllActionImpulse()
                .provideArg(sZero.t().alice(), Attributes.TARGET_MINIONS, "NONE")
                .provideArg(sZero.t().alice(), Attributes.ALLOCATIONS, "NONE")
                .resolveReferendumFor(sZero.t().alice(), sZero.aliceVamp());
        assertThat(sZero.t().bob().pool()).isEqualTo(30);
    }

    @Test
    void coldWarBurnsPoolAndOrLocationDependingOnTitle() {
        Setup s = createSetup("201733", "201711"); // Aaradhya (Sabbat Cardinal)
        CardView bobLoc = s.t().attachInPlayCard(s.t().bob(), s.t().bob(), "100135");
        CardView contestedLoc = s.t().attachInPlayCard(s.t().bob(), s.t().bob(), "100135");
        contestedLoc.set(Attributes.CONTESTED, true);
        CardView cw = s.t().spawnHandCard(s.t().alice(), "102312");

        // Cardinal can choose both a Methuselah and a non-contested location
        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), cw)
                .passAllActionImpulse()
                .provideArg(s.t().alice(), Attributes.TARGET_PLAYER, s.t().bob());

        assertThatThrownBy(() -> s.t().provideArg(s.t().alice(), Attributes.TARGET_CARD, contestedLoc))
                .isInstanceOf(RuntimeException.class);

        s.t().provideArg(s.t().alice(), Attributes.TARGET_CARD, bobLoc)
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());

        assertThat(s.t().bob().pool()).isEqualTo(27);
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Non-Cardinal/Regent titled Sabbat (Bishop) chooses only location (TARGET_PLAYER = NONE)
        Setup s2 = createSetup("201734", "201711");
        s2.aliceVamp().set(Attributes.TITLE, Title.BISHOP.name());
        CardView bobLoc2 = s2.t().attachInPlayCard(s2.t().bob(), s2.t().bob(), "100135");
        CardView cw2 = s2.t().spawnHandCard(s2.t().alice(), "102312");

        s2.t().playFirstUsableAction(s2.t().alice(), s2.aliceVamp(), cw2)
                .passAllActionImpulse()
                .provideArg(s2.t().alice(), Attributes.TARGET_PLAYER, "NONE")
                .provideArg(s2.t().alice(), Attributes.TARGET_CARD, bobLoc2);

        assertThat(s2.t().currentReferendum().targetPlayerId()).isEmpty();
        s2.t().resolveReferendumFor(s2.t().alice(), s2.aliceVamp());
        assertThat(bobLoc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(s2.t().bob().pool()).isEqualTo(30);
    }

    @Test
    void empiresFallBurnsOneOrFourPoolBasedOnCapEightVampire() {
        Setup s = createSetup("201733", "201734"); // Alice Cardinal (cap 10), Bob (cap 9)
        CardView ef = s.t().spawnHandCard(s.t().alice(), "102318");

        s.t().playFirstUsableAction(s.t().alice(), s.aliceVamp(), ef)
                .passAllActionImpulse()
                .provideArg(s.t().alice(), Attributes.TARGET_PLAYERS, s.t().bob())
                .resolveReferendumFor(s.t().alice(), s.aliceVamp());

        // Bob controls cap 9 ready vampire -> 1 + 3 = 4 pool burned
        assertThat(s.t().bob().pool()).isEqualTo(26);

        // Contested cap 8+ vampire does not trigger +3 pool burn
        Setup s2 = createSetup("201733", "201734");
        s2.bobVamp().set(Attributes.CONTESTED, true);
        CardView ef2 = s2.t().spawnHandCard(s2.t().alice(), "102318");

        s2.t().playFirstUsableAction(s2.t().alice(), s2.aliceVamp(), ef2)
                .passAllActionImpulse()
                .provideArg(s2.t().alice(), Attributes.TARGET_PLAYERS, s2.t().bob())
                .resolveReferendumFor(s2.t().alice(), s2.aliceVamp());
        assertThat(s2.t().bob().pool()).isEqualTo(29);
    }
}
