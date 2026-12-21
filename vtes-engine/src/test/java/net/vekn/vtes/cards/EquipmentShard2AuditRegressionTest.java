package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite for the 8-point VTES rules audit of Equipment Shard 2
 * ({@code EquipmentCardsStoZ.java}: {@code Sacré-Cœur Cathedral, France} {@code 101670}
 * through {@code Zaire River Ferry} {@code 102203}), verifying all systemic engine fixes,
 * all 14 remediated cards, and newly implemented stubs across Slices 1–3.
 */
class EquipmentShard2AuditRegressionTest {

    private static final String VAMP_CAM = "200040";          // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_CAP8 = "200870";         // Lucian (cap 10, allows optional no-strike)
    private static final String VAMP_BRUJAH_A = "200046";     // Brujah antitribu (cap 4)
    private static final String VAMP_RAVNOS = "200050";       // Ravnos (cap 8)
    private static final String VAMP_LASOMBRA = "201734";     // Lasombra (cap 9)
    private static final String VAMP_TREMERE = "200025";      // Tremere (cap 7)
    private static final String VAMP_TREMERE_A = "200044";    // Alejandro Aguirre (Tremere antitribu, cap 5)
    private static final String VAMP_SABBAT_TITLE = "201733"; // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_SMALL = "200076";        // Anarch Convert (cap 1, Anarch)
    private static final String VAMP_SALUBRI = "201663";      // Abaddon (Salubri, cap 8)
    private static final String ALLY_MORTAL = "100297";       // Carlton Van Wyk (Ally)
    private static final String CARD_MAGIC_SMITH = "101143";
    private static final String CARD_RED_QUESTION = "101575";
    private static final String CARD_BLOOD_DOLL = "100215";
    private static final String CARD_DOTB = "100585";      // Drawing Out the Beast ([ani] forbids equipment)

    @Test
    void all43EquipmentShard2CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard2Ids = List.of(
                "101670", "101676", "101677", "101681", "101682", "101685", "101703", "101715",
                "101732", "101733", "101767", "101781", "101785", "101814", "101816", "101832",
                "101846", "101856", "101860", "101872", "101891", "101919", "101920", "102261",
                "101922", "101931", "101932", "101936", "101962", "101985", "102015", "102078",
                "102102", "102114", "102115", "102391", "102162", "102170", "102179", "102184",
                "102192", "102196", "102203");
        assertThat(shard2Ids).hasSize(43);

        for (String id : shard2Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }
        // Key trait checks
        assertThat(t.cards().byId("101670").isUnique()).isTrue();
        assertThat(t.cards().byId("101670").isLocation()).isTrue();
        assertThat(t.cards().byId("101676").isUnique()).isTrue();
        assertThat(t.cards().byId("101676").isLocation()).isTrue();
        assertThat(t.cards().byId("101677").isUnique()).isTrue();
        assertThat(t.cards().byId("101677").isLocation()).isTrue();
        assertThat(t.cards().byId("102184").isUnique()).isTrue();
        assertThat(t.cards().byId("102184").isLocation()).isTrue();
        assertThat(t.cards().byId("102203").isUnique()).isTrue();
        assertThat(t.cards().byId("102203").isLocation()).isTrue();
        assertThat(t.cards().byId("102203").hasSubtype("Haven")).isTrue();
        assertThat(t.cards().byId("101846").weaponDefinition().orElseThrow().oncePerRound()).isTrue();
        assertThat(Boolean.parseBoolean(t.cards().byId("101846").get(Attributes.NOT_GUN))).isTrue();
        assertThat(t.cards().byId("101985").weaponDefinition().orElseThrow().oncePerRound()).isTrue();
        assertThat(Boolean.parseBoolean(t.cards().byId("101985").get(Attributes.NOT_GUN))).isTrue();
        assertThat(Boolean.parseBoolean(t.cards().byId("101860").get(Attributes.NOT_GUN))).isTrue();
        assertThat(Boolean.parseBoolean(t.cards().byId("102162").get(Attributes.NOT_GUN))).isTrue();
        assertThat(t.cards().byId("101872").isVehicle()).isTrue();
        assertThat(t.cards().byId("102078").isVehicle()).isTrue();
        assertThat(t.cards().byId("102391").isUnique()).isTrue();
    }

    @Test
    void stolenPoliceCruiserEquipsAtPlusOneStealthAndRespectsCannotUseEquipment() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_CAM, 5);
        CardView cruiser = t.spawnHandCard(t.alice(), "101872");
        t.enterMinionPhase(t.alice());

        // Equipping Stolen Police Cruiser is a +1 stealth action
        t.playAction(t.alice(), "101872", vamp, cruiser);
        ActionView equipAction = t.game().view().currentAction().orElseThrow();
        assertThat(equipAction.actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(equipAction.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(cruiser.isInPlay()).isTrue();
        assertThat(cruiser.attachedToId()).contains(vamp.id());

        // Once equipped, handProviderUsable() blocks re-equipping from in-play
        vamp.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(cruiser, vamp)).extracting(d -> d.id()).doesNotContain("101872");

        // [RTR 20010711]: CANNOT_HAVE_OR_USE_EQUIPMENT suppresses attached non-location equipment ActionModifiers
        vamp.set(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, true);
        t.declareBleed(t.alice(), vamp);
        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.stealth()).isEqualTo(0);
    }

    @Test
    void sniperRifleRecordsImpulseBlocksInPsycheCombatAndAllowsOptionalNoStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), "200871", 6); // Lucian, the Perfect: allows opposing blocker optional no-strike ([LSJ 20071017])
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM, 6);
        CardView rifle = t.attachInPlayCard(t.bob(), blocker, "101816");
        t.game().reconcile();

        // Combat from a block -> blocking minion with Sniper Rifle sets long range BEFORE_RANGE and passes impulse
        CombatView combat = t.bleedAndBlock(t.alice(), actor, t.bob(), blocker);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), "101816:set_long_range", blocker, rifle);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.isRangeSetThisRound()).isTrue();
        assertThat(combat.impulsePlayerId()).contains(t.alice().id()); // recordImpulsePlay passed impulse!
        assertThat(combat.committedStrikeSource(blocker.id())).contains(rifle.id());

        // [LSJ 20071017]: optionalNoStrike (via Lucian) allowed even while committed to Sniper Rifle
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.legalStrikeCandidates(blocker.id()))
                .anyMatch(c -> c.kind() == StrikeKind.NONE);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        // [LSJ 20010814]: Queued combat from Psyche! is NOT from a block -> SNIPER_RIFLE_ELIGIBLE false
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);
        StandardGameActions.queueNextCombatFromEndOfCombat(t.game(), combat);
        t.passCombatStep(); // finishes current combat and launches queued Psyche! combat
        CombatView nextCombat = t.game().view().currentCombat().orElseThrow();
        assertThat(nextCombat.optionalBoolean(Attributes.SNIPER_RIFLE_ELIGIBLE, false)).isFalse();
    }

    @Test
    void swordOfJudgmentEnforcesBrujahAntitribuBearerGateAndGrantsOptionalAdditionalStrikeAfterHandStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView brujahA = t.spawnVampire(t.alice(), VAMP_BRUJAH_A, 5);
        CardView nonBrujahA = t.spawnVampire(t.alice(), VAMP_CAM, 5);
        CardView opp = t.spawnVampire(t.bob(), VAMP_CAP8, 6);
        CardView sword = t.attachInPlayCard(t.alice(), nonBrujahA, "101919");
        t.game().reconcile();

        // [ANK 20180719-3]: Non-Brujah antitribu bearer cannot strike with Sword of Judgment
        CombatView c1 = t.startCombatAtStep(nonBrujahA, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(c1.legalStrikeCandidates(nonBrujahA.id()))
                .noneMatch(cand -> sword.id().equals(cand.weaponCardId()));
        c1.enterEndOfCombat();
        t.finishCombat();

        // [LSJ 20030213-2]: Brujah antitribu bearer gets optional additional strike even after a hand strike
        nonBrujahA.detachView(sword);
        brujahA.attachView(sword);
        t.game().reconcile();
        CombatView c2 = t.startCombatAtStep(brujahA, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c2.additionalStrikes(brujahA.id())).isZero(); // NOT mandatory!
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice());
        t.playAction(t.alice(), "101919:additional_strike", brujahA, sword);
        assertThat(c2.additionalStrikes(brujahA.id())).isEqualTo(1);
    }

    @Test
    void swordOfTheArchangelCancelRequiresPriorityAndUnlockIsOptionalAndSwordScoped() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView salubri = t.spawnVampire(t.alice(), VAMP_SALUBRI, 6);
        CardView opp = t.spawnVampire(t.bob(), VAMP_CAM, 2);
        CardView sword = t.attachInPlayCard(t.alice(), salubri, "102261");
        CardView grapple = t.spawnHandCard(t.bob(), "100959");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(salubri, opp, CombatStep.BEFORE_RANGE, t.alice());
        // Open cancel window with priority on BOB (not Alice) -> Alice cannot cancel out of priority!
        t.openSyntheticCancelWindow(t.bob(), opp, grapple, "100959", t.bob());
        assertThat(salubri.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("102261:cancel_grapple_or_aim");
        // Pass priority to Alice -> now cancel is usable
        t.game().view().set(Attributes.PRIORITY_PLAYER, t.alice().id());
        assertThat(salubri.usableGameActions()).extracting(d -> d.id())
                .contains("102261:cancel_grapple_or_aim");

        // If opponent burns WITHOUT Sword of the Archangel striking, unlock action is NOT offered
        t.game().view().setWindow(CombatStep.END_OF_COMBAT.window());
        combat.setStep(CombatStep.END_OF_COMBAT);
        opp.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        salubri.set(Attributes.LOCKED, true);
        assertThat(salubri.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("102261:unlock");
    }

    @Test
    void shilmuloTarotLoadsTwoCardsPreContestViaMagicOfTheSmithAndBurnsStoredCardsWhenLeavingPlay() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView rav1 = t.spawnVampire(t.alice(), VAMP_RAVNOS, 5);
        CardView rav2 = t.spawnVampire(t.bob(), VAMP_RAVNOS, 5);
        CardView existingTarot = t.attachInPlayCard(t.bob(), rav2, "101767");
        CardView aliceTarot = t.spawnHandCard(t.alice(), "101767");
        t.alice().set(Attributes.HAND_SIZE, 1); // replace only the played card, leaving lib1 & lib2 in library
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL); // replaces aliceTarot into hand on play
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.enterMinionPhase(t.alice());

        // [ANK 20221028]: Equipping Shilmulo Tarot loads 2 cards BEFORE entering contest!
        t.playAction(t.alice(), "101767", rav1, aliceTarot);
        t.resolveCurrentActionUnblocked();
        assertThat(aliceTarot.isContested()).isTrue();
        assertThat(existingTarot.isContested()).isTrue();
        assertThat(lib1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(lib2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(lib1.attachedToId()).contains(aliceTarot.id());
        assertThat(lib2.attachedToId()).contains(aliceTarot.id());

        // [LSJ 20021128]: Burning Shilmulo Tarot via View.burn() burns stored REMOVED cards to owner's Ash Heap
        aliceTarot.moveTo(Region.IN_PLAY); // simulate winning contest
        aliceTarot.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(lib1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(lib2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // [LSJ 20090506]: Equipping via Magic of the Smith also loads 2 cards onto Shilmulo Tarot!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView smithVamp = t2.spawnVampire(t2.alice(), VAMP_RAVNOS, 5); // Ravnos with [THA]
        smithVamp.set(Disciplines.THAUMATURGY, "SUPERIOR");
        t2.alice().set(Attributes.HAND_SIZE, 1);
        CardView topA = t2.spawnLibraryCard(t2.alice(), CARD_BLOOD_DOLL);
        CardView topB = t2.spawnLibraryCard(t2.alice(), CARD_BLOOD_DOLL);
        CardView topC = t2.spawnLibraryCard(t2.alice(), CARD_BLOOD_DOLL);
        CardView tarotInLib = t2.spawnLibraryCard(t2.alice(), "101767"); // stays in library after Magic of the Smith replaces itself
        CardView magicSmith = t2.spawnHandCard(t2.alice(), CARD_MAGIC_SMITH);
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), CARD_MAGIC_SMITH, smithVamp, magicSmith,
                Arg.of(Attributes.TARGET_CARD, tarotInLib));
        t2.resolveCurrentActionUnblocked();
        assertThat(tarotInLib.attachedViews()).hasSize(2);
        List<CardView> stored = tarotInLib.attachedViews().stream().map(CardView.class::cast).toList();
        assertThat(stored).allMatch(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED);
        // Non-burn leave play (e.g. returned to hand) also burns stored cards per [LSJ 20021128]
        tarotInLib.moveTo(Region.HAND);
        assertThat(stored).allMatch(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP);
        assertThat(List.of(topA, topB, topC)).isNotEmpty();
    }

    @Test
    void unlicensedTaxicabBurnsBeforeActionBlockedUnlessBlockerTitleIsContested() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM, 5);
        CardView prince = t.spawnVampire(t.bob(), VAMP_CAP8, 6);
        prince.set(Attributes.TITLE, Title.PRINCE);
        CardView taxi = t.attachInPlayCard(t.alice(), actor, "102078");
        t.enterMinionPhase(t.alice());

        // Contested Prince title does NOT burn Unlicensed Taxicab
        prince.set(Attributes.CONTESTED_TITLE, true);
        t.declareBleed(t.alice(), actor);
        ActionView a1 = t.game().view().currentAction().orElseThrow();
        t.passActionImpulseTo(t.bob());
        a1.declareBlock(t.bob().id(), prince.id());
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        assertThat(taxi.isInPlay()).isTrue();
        t.passActionImpulse(t.bob());
        t.resolveHandStrikeCombat();
        t.passAllActionImpulse();

        // Uncontested Prince DOES burn Unlicensed Taxicab immediately on block ([ANK 20220116])
        actor.set(Attributes.LOCKED, false);
        prince.set(Attributes.LOCKED, false);
        prince.set(Attributes.CONTESTED_TITLE, false);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        ActionView a2 = t.game().view().currentAction().orElseThrow();
        t.passActionImpulseTo(t.bob());
        a2.declareBlock(t.bob().id(), prince.id());
        t.passActionImpulse(t.bob());
        t.declareBlocked(t.alice());
        t.passActionImpulse(t.bob()); // block succeeds -> burns immediately before ACTION_BLOCKED ([ANK 20220116])
        assertThat(taxi.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void writOfAcceptanceGuardsVampiresSuspendsOffSectTitlesAndObeysRecencyOrdering() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cardinal = t.spawnVampire(t.alice(), VAMP_SABBAT_TITLE, 8); // Printed Sabbat Cardinal
        CardView ally = t.spawnAlly(t.alice(), ALLY_MORTAL, 2);
        CardView writ = t.attachInPlayCard(t.alice(), cardinal, "102196");
        t.game().reconcile();

        // [LSJ 20060904]: Sabbat Cardinal is considered Camarilla; Cardinal title is ignored (not erased!)
        assertThat(cardinal.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);
        assertThat(cardinal.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(cardinal.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // Burning Writ of Acceptance restores Sabbat sect AND the Cardinal title!
        StandardGameActions.burnPermanentToAshHeap(t.game(), writ);
        t.game().reconcile();
        assertThat(cardinal.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        assertThat(cardinal.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.CARDINAL);

        // Ally bearer does NOT become Camarilla (isVampire() guard)
        CardView writ2 = t.attachInPlayCard(t.alice(), ally, "102196");
        t.game().reconcile();
        assertThat(ally.enumValue(Attributes.SECT, Sect.class, null).value()).isNotEqualTo(Sect.CAMARILLA);
        assertThat(writ2.isInPlay()).isTrue();

        // [LSJ 20100811]: Attachment-recency ordering: older Writ attached AFTER newer sect override wins
        CardView vamp = t.spawnVampire(t.alice(), VAMP_CAM, 5);
        CardView olderWrit = t.spawnInPlayCard(t.alice(), "102196"); // created BEFORE newerSabbatOverride
        CardView newerSabbatOverride = t.spawnInPlayCard(t.alice(), CARD_RED_QUESTION);
        newerSabbatOverride.addAttributeEffect(new net.vekn.vtes.effects.AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.SECT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current.alter(Sect.SABBAT.name(), "Sabbat override");
            }
        });
        vamp.attachView(newerSabbatOverride); // attached FIRST -> Sabbat
        assertThat(vamp.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        vamp.attachView(olderWrit);           // attached SECOND -> Camarilla wins by recency!
        assertThat(vamp.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);
    }

    @Test
    void veneficorumMultiClanSiresIndexFingerVampireGuardAndVialOfGarouBloodUseAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView trem = t.spawnVampire(t.alice(), VAMP_TREMERE, 5);
        CardView tremA = t.spawnVampire(t.alice(), VAMP_TREMERE_A, 5);
        CardView nonTrem = t.spawnVampire(t.alice(), VAMP_CAM, 5);
        CardView opp = t.spawnVampire(t.bob(), VAMP_CAP8, 5);
        CardView ally = t.spawnAlly(t.alice(), ALLY_MORTAL, 2);

        // Veneficorum Artum Sanguis (102102): [LSJ 20080604] any opposing Tremere OR Tremere antitribu can rush bearer
        CardView ven = t.attachInPlayCard(t.bob(), opp, "102102");
        t.game().reconcile();
        assertThat(CardRequirements.effectiveDisciplineLevel(opp, Disciplines.THAUMATURGY))
                .isEqualTo(DisciplineLevel.SUPERIOR);
        t.enterMinionPhase(t.alice());
        assertThat(trem.usableGameActions()).extracting(d -> d.id()).contains("102102:rush");
        assertThat(tremA.usableGameActions()).extracting(d -> d.id()).contains("102102:rush");
        assertThat(nonTrem.usableGameActions()).extracting(d -> d.id()).doesNotContain("102102:rush");

        // Sire's Index Finger (101785): protects vampires, NOT allies
        CardView finger = t.attachInPlayCard(t.alice(), ally, "101785");
        t.game().reconcile();
        assertThat(ally.booleanValue(Attributes.FRENZY_IMMUNE, false).value()).isFalse();
        ally.detachView(finger);
        nonTrem.attachView(finger);
        t.game().reconcile();
        assertThat(nonTrem.booleanValue(Attributes.FRENZY_IMMUNE, false).value()).isTrue();

        // Vial of Garou Blood (102115): USE ability, respects isEquipmentForbidden, doesn't record combat card
        CardView garou = t.attachInPlayCard(t.alice(), nonTrem, "102115");
        CombatView combat = t.startCombatAtStep(nonTrem, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.passCombatImpulseTo(t.alice());
        assertThat(nonTrem.usableGameActions()).extracting(d -> d.id()).contains("102115:burn");
        t.playAction(t.alice(), "102115:burn", nonTrem, garou);
        assertThat(garou.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.hasPlayedCombatCardInCombat(nonTrem.id(), "102115")).isFalse();
    }

    @Test
    void slice1And2StubsSanNicolasSealOfVeddarthaShacklesSoulGemSpikeThrowerAndSwordOfNuln() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView las1 = t.spawnVampire(t.alice(), VAMP_LASOMBRA, 6);
        CardView las2 = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 6);
        CardView san1 = t.attachInPlayCard(t.alice(), las1, "101677");
        t.game().checkContest(san1);
        CardView san2 = t.attachInPlayCard(t.bob(), las2, "101677");
        t.game().checkContest(san2);
        // San Nicolás de los Servitas (101677): cannot be contested -> incoming copy burns immediately
        assertThat(san1.isInPlay()).isTrue();
        assertThat(san1.isContested()).isFalse();
        assertThat(san2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Seal of Veddartha (101703): any minion can equip ([LSJ 20030607]); counters grant [dom]/[for] & reset on move
        CardView small = t.spawnVampire(t.alice(), VAMP_SMALL, 1);
        CardView sealInHand = t.spawnHandCard(t.alice(), "101703");
        assertThat(t.cards().byId("101703").gameActions(t.game())
                .anyMatch(d -> d.isAssignable(t.game(), small))).isTrue();
        CardView seal = t.attachInPlayCard(t.alice(), small, "101703");
        seal.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 1);
        assertThat(CardRequirements.effectiveDisciplineLevel(small, Disciplines.DOMINATE))
                .isEqualTo(DisciplineLevel.INFERIOR);
        seal.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 3);
        assertThat(CardRequirements.effectiveDisciplineLevel(small, Disciplines.FORTITUDE))
                .isEqualTo(DisciplineLevel.INFERIOR);
        // Moving Seal to another vampire clears all counters!
        small.detachView(seal);
        las1.attachView(seal);
        assertThat(seal.optionalInteger(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0)).isZero();
        assertThat(sealInHand.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // Soul Gem of Etrius (101832): when bearer burns, draws younger crypt vampire ready at full blood
        CardTestHarness sgT = CardTestHarness.twoPlayer();
        CardView elder = sgT.spawnVampire(sgT.alice(), VAMP_CAP8, 8);
        CardView soulGem = sgT.attachInPlayCard(sgT.alice(), elder, "101832");
        CardView youngerInCrypt = sgT.spawnCryptCard(sgT.alice(), VAMP_SMALL); // cap 1 < cap 8
        sgT.game().reconcile();
        elder.burn(Region.ASH_HEAP);
        sgT.game().handleAllEvents();
        assertThat(elder.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(youngerInCrypt.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.READY);
        assertThat(youngerInCrypt.blood()).isEqualTo(1);
        assertThat(soulGem.isInPlay()).isTrue();
        assertThat(soulGem.attachedToId()).contains(youngerInCrypt.id());

        // Sword of Nuln (101920): 2 blood per point of damage + partial-blood drain ([LSJ 20090901])
        CardTestHarness nulnT = CardTestHarness.twoPlayer();
        CardView trem = nulnT.spawnVampire(nulnT.alice(), VAMP_TREMERE, 5);
        trem.set(Attributes.STRENGTH, 2); // 2 damage -> needs 4 blood to mend; victim has 3 -> burns all 3 & torpors!
        CardView victim = nulnT.spawnVampire(nulnT.bob(), VAMP_CAM, 3);
        CardView nuln = nulnT.attachInPlayCard(nulnT.alice(), trem, "101920");
        CombatView nulnCombat = nulnT.startCombatAtStep(trem, victim, CombatStep.CHOOSE_STRIKES, nulnT.alice());
        nulnT.chooseWeaponStrike(nulnT.alice(), nuln);
        nulnT.chooseStrike(nulnT.bob(), StrikeKind.HAND_STRIKE);
        nulnT.advanceCombatTo(CombatStep.END_OF_COMBAT);
        assertThat(victim.blood()).isZero();
        assertThat(nulnCombat.pendingRegionChange(victim.id()))
                .map(c -> c.targetRegion())
                .contains(Region.TORPOR);

        // Spike-Thrower (101846): long-range 1R sets SKIP_NEXT_UNLOCK on opposing vampire
        CardTestHarness stT = CardTestHarness.twoPlayer();
        CardView stActor = stT.spawnVampire(stT.alice(), VAMP_CAM, 5);
        CardView stTarget = stT.spawnVampire(stT.bob(), VAMP_CAP8, 5);
        CardView spike = stT.attachInPlayCard(stT.alice(), stActor, "101846");
        CombatView stCombat = stT.startCombatAtStep(stActor, stTarget, CombatStep.CHOOSE_STRIKES, stT.alice());
        stCombat.setRange(CombatRange.LONG);
        stT.chooseWeaponStrike(stT.alice(), spike);
        stT.chooseStrike(stT.bob(), StrikeKind.NONE);
        stT.advanceCombatTo(CombatStep.PRESS);
        assertThat(stTarget.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
    }

    @Test
    void slice3StubsVialOfElderVitaeZapathasuraWaxenWinchesterWoodenStakeAndZaireRiverFerry() {
        // 1. Vial of Elder Vitae (102114): burns for +1 temporary Discipline until controller's next unlock
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView vamp = t1.spawnVampire(t1.alice(), VAMP_SMALL, 2);
        CardView vial = t1.attachInPlayCard(t1.alice(), vamp, "102114");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "102114:burn", vamp, vial, Arg.of(Attributes.OPTION, Disciplines.DOMINATE));
        assertThat(vial.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(CardRequirements.effectiveDisciplineLevel(vamp, Disciplines.DOMINATE))
                .isEqualTo(DisciplineLevel.INFERIOR);
        t1.advanceToNextUnlock(t1.alice());
        assertThat(CardRequirements.effectiveDisciplineLevel(vamp, Disciplines.DOMINATE))
                .isEqualTo(DisciplineLevel.NONE);

        // 2. Vial of Zapathasura's Vitae (102391): Ravnos +1 strength & +1 disc, immovable, burn -> bearer torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView rav = t2.spawnVampire(t2.alice(), VAMP_RAVNOS, 5);
        CardView other = t2.spawnVampire(t2.alice(), VAMP_CAM, 5);
        CardView zap = t2.attachInPlayCard(t2.alice(), rav, "102391");
        zap.set(Attributes.VIAL_ZAPATHASURA_DISCIPLINE, Disciplines.OBFUSCATE);
        t2.game().reconcile();
        assertThat(rav.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(CardRequirements.effectiveDisciplineLevel(rav, Disciplines.OBFUSCATE))
                .isNotEqualTo(DisciplineLevel.NONE);
        LibraryCardSupport.transferEquipmentOrRetainer(t2.game(), zap, other);
        assertThat(zap.attachedToId()).contains(rav.id()); // cannot be moved/stolen!
        StandardGameActions.burnPermanentToAshHeap(t2.game(), zap);
        t2.game().handleAllEvents();
        assertThat(rav.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // 3. Waxen Poetica (102162): forbidden against [cel] vampire, allowed against non-[cel] vampire & burns
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor = t3.spawnVampire(t3.alice(), VAMP_CAM, 5);
        CardView celVamp = t3.spawnVampire(t3.bob(), VAMP_CAP8, 5);
        celVamp.set(Disciplines.CELERITY, "INFERIOR");
        CardView wax = t3.attachInPlayCard(t3.alice(), actor, "102162");
        CombatView cWax = t3.startCombatAtStep(actor, celVamp, CombatStep.CHOOSE_STRIKES, t3.alice());
        assertThat(cWax.legalStrikeCandidates(actor.id()))
                .noneMatch(cand -> wax.id().equals(cand.weaponCardId()));

        // 4. Winchester Mansion (102184): [DEM] + burns 1 blood at Master phase end if no master played from hand
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView wmVamp = t4.spawnVampire(t4.alice(), VAMP_CAM, 5);
        t4.attachInPlayCard(t4.alice(), wmVamp, "102184");
        t4.game().reconcile();
        assertThat(CardRequirements.effectiveDisciplineLevel(wmVamp, Disciplines.DEMENTATION))
                .isEqualTo(DisciplineLevel.SUPERIOR);
        t4.enterMasterPhase(t4.alice(), 1);
        t4.game().queue().push(Events.switchPhase());
        t4.game().handleAllEvents();
        assertThat(wmVamp.blood()).isEqualTo(4);

        // 5. Wooden Stake (102192): >1 damage sends opposing vampire to torpor + transfers Stake (or burns if forbidden)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView staker = t5.spawnVampire(t5.alice(), VAMP_CAM, 5);
        staker.set(Attributes.STRENGTH, 2); // 2 damage > 1!
        CardView prey = t5.spawnVampire(t5.bob(), VAMP_CAP8, 6);
        prey.set(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, true); // [LSJ 19980831] Stake burns, NO_UNLOCK_IN_TORPOR stays!
        CardView stake = t5.attachInPlayCard(t5.alice(), staker, "102192");
        t5.startCombatAtStep(staker, prey, CombatStep.CHOOSE_STRIKES, t5.alice());
        t5.chooseWeaponStrike(t5.alice(), stake);
        t5.chooseStrike(t5.bob(), StrikeKind.HAND_STRIKE);
        t5.finishCombat();
        assertThat(prey.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);
        assertThat(prey.optionalInteger(Attributes.NO_UNLOCK_IN_TORPOR, 0)).isGreaterThan(0);
        assertThat(stake.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 6. Zaire River Ferry (102203): lock in AS_THE_ACTION_IS_ANNOUNCED to fail directed action on Lasombra
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView rusher = t6.spawnVampire(t6.alice(), VAMP_CAM, 5);
        CardView lasombra = t6.spawnVampire(t6.bob(), VAMP_LASOMBRA, 5);
        CardView ferry = t6.attachInPlayCard(t6.bob(), lasombra, "102203");
        CardView bumsRush = t6.spawnHandCard(t6.alice(), "100266"); // Bum's Rush
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "100266", rusher, bumsRush, Arg.of(Attributes.TARGET_MINION, lasombra));
        ActionView rushAction = t6.game().view().currentAction().orElseThrow();
        assertThat(rushAction.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t6.passActionImpulseTo(t6.bob());
        t6.playAction(t6.bob(), "102203:fail_action", lasombra, ferry);
        assertThat(ferry.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t6.game().view().currentAction()).isEmpty();
        assertThat(t6.game().view().currentCombat()).isEmpty();
        assertThat(CombatModifier.isPermanentSuppressed(t6.game(), ferry)).isFalse();
    }
}
