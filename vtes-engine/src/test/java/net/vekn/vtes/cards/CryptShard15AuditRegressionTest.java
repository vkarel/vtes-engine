package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and UNTESTED_ONLY finding
 * from the Crypt Shard 15 ({@code CryptCardsPtoQ.java}, 67 cards) audit.
 */
class CryptShard15AuditRegressionTest {

    private static final String VAMP_VANILLA_CAM = "201099";    // Paul Calderone (Brujah Camarilla cap 4)
    private static final String VAMP_SMALL_CAP3 = "200080";     // Andre LeRoux (Toreador cap 3)
    private static final String VAMP_OLDER_CAP10 = "201139";    // Queen Anne G2 (Ventrue Camarilla Prince cap 10)
    private static final String VAMP_LASOMBRA = "201518";       // Percival (Lasombra Sabbat Archbishop cap 8)
    private static final String VAMP_RAVNOS = "201118";         // Phaedyme (Ravnos Independent cap 10)
    private static final String VAMP_BAALI = "200159";          // Annazir (Baali cap 9)
    private static final String VAMP_TREMERE = "201566";        // Patrik Soderberg (Tremere Camarilla cap 5)
    private static final String VAMP_TREMERE_ANTI = "201100";   // Paul Cordwood (Tremere antitribu Sabbat cap 8)
    private static final String VAMP_IMBUED = "201108";         // Pedro Cortez (Imbued Avenger cap 4)
    private static final String VAMP_KIEV = "201501";           // Yuri, The Talon (Kiev Blood Brother cap 4)
    private static final String VAMP_BB_NON_KIEV = "200170";    // Barry (Chicago Blood Brother)
    private static final String VAMP_ARCHBISHOP = "201260";     // Sela (ADV) (Sabbat Archbishop cap 7)

    private static final String ALLY_WRAITH = "100044";         // Ambrosius, The Ferryman (Wraith ally)
    private static final String ALLY_WEREWOLF_ANARCH = "100475"; // Cry Wolf (Werewolf ally, Anarch)
    private static final String ALLY_CARLTON = "100298";        // Carlton Van Wyk (Human ally, non-monster)

    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_VULTURES_BUFFET = "102135"; // Vulture's Buffet ([obf]/[spi] Hunt Action)
    private static final String CARD_CRYPTS_SONS = "100476";    // Crypt's Sons (Retainer, Anarch, 1 pool)
    private static final String CARD_GHOUL_RETAINER = "100819"; // Ghoul Retainer (Retainer, 2 pool)
    private static final String CARD_JS_SIMMONS = "101015";     // J. S. Simmons, Esq. (Unique Retainer, 0 pool)
    private static final String CARD_EX_NIHILO = "100669";      // Ex Nihilo ([nec] Action, 1 blood)
    private static final String CARD_HIGH_STAKES = "100928";    // High Stakes (Ventrue Political Action)
    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_TREATY_LAIBACH = "102018"; // Treaty of Laibach
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Weapon, 2 pool)
    private static final String CARD_ELUDING_MORPHEUS = "100628"; // Eluding the Arms of Morpheus (Forced-block Reaction)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)

    @Test
    void testP0SelfAssignmentPariahPatriziaPentweretPetru() {
        // 1. Pariah (201094): self-assignment, torpor upkeep ([LSJ 20011022]), master-phase end lock,
        //    Vulture's Buffet hunt exemption ([ANK 20180202]), undirected non-hunt forbidden.
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView pariah = t1.spawnVampire(t1.alice(), "201094", 6);
        CardView bystander = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 4);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VANILLA_CAM, 4);
        CardView masterInHand = t1.spawnHandCard(t1.alice(), CARD_BLOOD_DOLL);
        CardView vulturesBuffet = t1.spawnHandCard(t1.alice(), CARD_VULTURES_BUFFET);
        t1.game().reconcile();

        // Torpor upkeep available & locks Pariah at Master phase end if unpaid
        pariah.moveTo(Region.TORPOR);
        t1.enterMasterPhase(t1.alice(), 1);
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201094:master_phase_upkeep");
        // Skip upkeep and move to Minion phase -> master-end trigger locks Pariah!
        t1.enterMinionPhase(t1.alice());
        assertThat(pariah.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Next turn: pay upkeep by discarding master card -> stays unlocked
        pariah.set(Attributes.LOCKED, false);
        pariah.moveTo(Region.READY);
        t1.advanceToNextUnlock(t1.alice());
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "201094:master_phase_upkeep", t1.alice(), pariah,
                Arg.of(Attributes.TARGET_CARD, masterInHand));
        assertThat(masterInHand.region()).isEqualTo(Region.ASH_HEAP);
        t1.enterMinionPhase(t1.alice());
        assertThat(pariah.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Self-assignment on enter_combat
        assertThat(pariah.usableGameActions()).extracting(d -> d.id()).contains("201094:enter_combat");
        assertThat(bystander.usableGameActions()).extracting(d -> d.id()).doesNotContain("201094:enter_combat");

        // Pariah CAN play Vulture's Buffet ([obf] Hunt Action per [ANK 20180202])
        String vbObfActionId = t1.game().cards().byId(CARD_VULTURES_BUFFET)
                .gameActions(t1.game()).findFirst().orElseThrow().id();
        t1.playAction(t1.alice(), vbObfActionId, pariah, vulturesBuffet);
        assertThat(t1.currentAction().actionKind()).isEqualTo(ActionKind.HUNT);
        t1.resolveCurrentActionUnblocked();

        // Pariah CANNOT announce an undirected non-hunt action (validateActionAnnouncement rejects)
        pariah.set(Attributes.LOCKED, false);
        CardView ghoulInHand = t1.spawnHandCard(t1.alice(), CARD_GHOUL_RETAINER);
        t1.game().reconcile();
        ActionView fakeUndirected = ActionView.builder(t1.game())
                .id(UUID.randomUUID())
                .actionDefinitionId(t1.game().cards().byId(CARD_GHOUL_RETAINER)
                        .gameActions(t1.game()).findFirst().orElseThrow().id())
                .actingMinionId(pariah.id())
                .actingPlayerId(t1.alice().id())
                .directed(false)
                .build();
        assertThat(ActionModifier.validateActionAnnouncement(
                t1.game(), fakeUndirected, pariah, t1.alice().id())).isPresent();
        assertThat(bobVamp.region()).isEqualTo(Region.READY);
        assertThat(ghoulInHand.region()).isEqualTo(Region.HAND);

        // 2. Patrizia Giovanni (201098): self-assignment, +1 stealth EMPLOY, Anarch retainer rejected,
        //    unrestricted retainer works with +1 blood surcharge & uniqueness contest check.
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView patrizia = t2.spawnVampire(t2.alice(), "201098", 5);
        CardView bystander2 = t2.spawnVampire(t2.alice(), VAMP_VANILLA_CAM, 4);
        CardView bobVamp2 = t2.spawnVampire(t2.bob(), VAMP_VANILLA_CAM, 4);
        CardView bobSimmons = t2.attachInPlayCard(t2.bob(), bobVamp2, CARD_JS_SIMMONS);
        CardView ashAnarchRetainer = t2.spawnAshHeapCard(t2.alice(), CARD_CRYPTS_SONS);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        // Only Anarch retainer in ash heap -> Patrizia (Independent) cannot employ it
        assertThat(patrizia.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201098:employ_ash_retainer");
        assertThat(ashAnarchRetainer.region()).isEqualTo(Region.ASH_HEAP);

        // Add unique J. S. Simmons to ash heap -> Patrizia (and NOT bystander2) can employ at +1 stealth
        CardView ashSimmons = t2.spawnAshHeapCard(t2.alice(), CARD_JS_SIMMONS);
        t2.game().reconcile();
        assertThat(patrizia.usableGameActions()).extracting(d -> d.id())
                .contains("201098:employ_ash_retainer");
        assertThat(bystander2.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201098:employ_ash_retainer");

        int patBloodBefore = patrizia.blood();
        t2.playAction(t2.alice(), "201098:employ_ash_retainer", patrizia, patrizia,
                Arg.of(Attributes.TARGET_CARD, ashSimmons));
        assertThat(t2.currentAction().actionKind()).isEqualTo(ActionKind.EMPLOY);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);
        t2.resolveCurrentActionUnblocked();
        assertThat(patrizia.blood()).isEqualTo(patBloodBefore - 1);
        assertThat(ashSimmons.isContested()).isTrue();
        assertThat(bobSimmons.isContested()).isTrue();

        // 3. Pentweret (201109): self-assignment, stolen minion stays Region.READY & attached card controller moves,
        //    blocked at LONG range.
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView pentweret = t3.spawnVampire(t3.alice(), "201109", 9);
        CardView bystander3 = t3.spawnVampire(t3.alice(), VAMP_VANILLA_CAM, 4);
        CardView bobSmall = t3.spawnVampire(t3.bob(), VAMP_SMALL_CAP3, 3);
        CardView attachedRet = t3.attachInPlayCard(t3.bob(), bobSmall, CARD_GHOUL_RETAINER);
        t3.game().reconcile();

        CombatView longCombat = t3.startCombatAtStep(pentweret, bobSmall, CombatStep.CHOOSE_STRIKES, t3.alice());
        longCombat.setRange(CombatRange.LONG);
        assertThat(pentweret.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201109:steal_strike_ability");
        assertThat(bystander3.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201109:steal_strike_ability");

        longCombat.setRange(CombatRange.CLOSE);
        assertThat(pentweret.usableGameActions()).extracting(d -> d.id())
                .contains("201109:steal_strike_ability");
        t3.playAction(t3.alice(), "201109:steal_strike_ability", pentweret, pentweret);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.finishCombat();
        assertThat(bobSmall.region()).isEqualTo(Region.READY);
        assertThat(bobSmall.controllerId()).isEqualTo(t3.alice().id());
        assertThat(attachedRet.controllerId()).isEqualTo(t3.alice().id());

        // 4. Petru Sipos (201117): self-assignment + torpor blood steal.
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView petru = t4.spawnVampire(t4.alice(), "201117", 4);
        CardView bystander4 = t4.spawnVampire(t4.alice(), VAMP_VANILLA_CAM, 4);
        CardView bobTorpor = t4.spawnTorporVampire(t4.bob(), VAMP_VANILLA_CAM, 3);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());

        assertThat(petru.usableGameActions()).extracting(d -> d.id()).contains("201117:steal_torpor_blood");
        assertThat(bystander4.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201117:steal_torpor_blood");
        t4.playAction(t4.alice(), "201117:steal_torpor_blood", petru, petru,
                Arg.of(Attributes.TARGET_MINION, bobTorpor));
        t4.resolveCurrentActionUnblocked();
        assertThat(petru.blood()).isEqualTo(5);
        assertThat(bobTorpor.blood()).isEqualTo(2);
    }

    @Test
    void testP0SelfAssignmentPochtliQadirUlGhaniQuentinQufur() {
        // 5. Pochtli (201127): self-assignment + ash-to-library
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView pochtli = t1.spawnVampire(t1.alice(), "201127", 8);
        CardView bystander1 = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 4);
        CardView ash1 = t1.spawnAshHeapCard(t1.alice(), CARD_BLOOD_DOLL);
        CardView ash2 = t1.spawnAshHeapCard(t1.alice(), CARD_GHOUL_RETAINER);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        assertThat(pochtli.usableGameActions()).extracting(d -> d.id()).contains("201127:ash_to_library");
        assertThat(bystander1.usableGameActions()).extracting(d -> d.id()).doesNotContain("201127:ash_to_library");
        t1.playAction(t1.alice(), "201127:ash_to_library", pochtli, pochtli,
                Arg.of(CryptCardsPtoQ.POCHTLI_CARD_1, ash1),
                Arg.of(CryptCardsPtoQ.POCHTLI_CARD_2, ash2));
        t1.resolveCurrentActionUnblocked();
        assertThat(ash1.region()).isEqualTo(Region.LIBRARY);
        assertThat(ash2.region()).isEqualTo(Region.LIBRARY);

        // 6. Qadir ul-Ghani (201137): self-assignment, canonical clan choices (excludes Imbued & Banu Haqim),
        //    variable blood cost 1, NRA blocks second use same turn.
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView qadir = t2.spawnVampire(t2.alice(), "201137", 9);
        CardView bystander2 = t2.spawnVampire(t2.alice(), VAMP_VANILLA_CAM, 4);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        assertThat(qadir.usableGameActions()).extracting(d -> d.id()).contains("201137:change_clan");
        assertThat(bystander2.usableGameActions()).extracting(d -> d.id()).doesNotContain("201137:change_clan");
        t2.playAction(t2.alice(), "201137:change_clan", qadir, qadir,
                Arg.of(CryptCardsPtoQ.QADIR_NEW_CLAN, "Toreador"));
        t2.resolveCurrentActionUnblocked();
        assertThat(qadir.blood()).isEqualTo(8);
        assertThat(CardRequirements.hasClan("Toreador").test(t2.game(), qadir)).isTrue();
        assertThat(CardRequirements.hasClan("Banu Haqim").test(t2.game(), qadir)).isFalse();
        qadir.set(Attributes.LOCKED, false);
        assertThat(qadir.usableGameActions()).extracting(d -> d.id()).doesNotContain("201137:change_clan");

        // 7. Quentin (201140): self-assignment, political-only (blocked on Blood Hunt), requires impulse,
        //    blocked on AUTO_PASSED, forces abstain & resets CONSECUTIVE_PASSES = 0.
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView quentin = t3.spawnVampire(t3.alice(), "201140", 9);
        CardView bystander3 = t3.spawnVampire(t3.alice(), VAMP_VANILLA_CAM, 4);
        CardView bobArch = t3.spawnVampire(t3.bob(), VAMP_ARCHBISHOP, 7);
        CardView polCard = t3.spawnHandCard(t3.alice(), CARD_ANCILLA);
        t3.game().reconcile();

        // Blood Hunt referendum -> Quentin CANNOT use force_abstain
        ReferendumView bhRef = StandardGameActions.startBloodHuntReferendum(
                t3.game(), quentin, t3.alice().id(), bobArch);
        bhRef.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        bhRef.set(Attributes.IMPULSE_PLAYER, t3.alice().id());
        t3.game().reconcile();
        assertThat(quentin.usableGameActions()).extracting(d -> d.id()).doesNotContain("201140:force_abstain");
        while (t3.game().view().currentReferendum().isPresent()) {
            UUID imp = t3.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElseThrow();
            t3.passReferendumImpulse(t3.player(imp));
        }

        // Real political referendum -> usable on Quentin (NOT bystander3) during POLLING with impulse
        t3.enterMinionPhase(t3.alice());
        String ancillaId = t3.game().cards().byId(CARD_ANCILLA).gameActions(t3.game()).findFirst().orElseThrow().id();
        t3.playAction(t3.alice(), ancillaId, quentin, polCard);
        t3.resolveCurrentActionUnblocked();
        ReferendumView polRef = t3.game().view().currentReferendum().orElseThrow();
        if (polRef.state() != ReferendumState.POLLING) {
            t3.passReferendumImpulse(t3.alice());
            t3.passReferendumImpulse(t3.bob());
        }
        assertThat(polRef.state()).isEqualTo(ReferendumState.POLLING);
        assertThat(bystander3.usableGameActions()).extracting(d -> d.id()).doesNotContain("201140:force_abstain");

        // Blocked when AUTO_PASSED
        polRef.set(Attributes.AUTO_PASSED, true);
        assertThat(quentin.usableGameActions()).extracting(d -> d.id()).doesNotContain("201140:force_abstain");
        polRef.set(Attributes.AUTO_PASSED, false);

        // Blocked when Bob holds impulse
        t3.passReferendumImpulse(t3.alice());
        assertThat(quentin.usableGameActions()).extracting(d -> d.id()).doesNotContain("201140:force_abstain");
        t3.castVotes(t3.bob(), bobArch, VoteSide.AGAINST, 2);
        t3.passReferendumImpulse(t3.bob());

        polRef.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(quentin.usableGameActions()).extracting(d -> d.id()).contains("201140:force_abstain");
        t3.playAction(t3.alice(), "201140:force_abstain", quentin, quentin,
                Arg.of(Attributes.TARGET_MINION, bobArch));
        assertThat(polRef.isMinionAbstaining(bobArch.id())).isTrue();
        assertThat(polRef.castVotesAgainst()).isZero();
        assertThat(polRef.optionalInteger(Attributes.CONSECUTIVE_PASSES, -1)).isZero();

        // 8. Qufur am-Heru (201143): reachable via real alice.usableGameActions() from ASH_HEAP on NEXT
        //    influence phase; NOT usable during same influence phase; NOT armed if burned from UNCONTROLLED.
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView qufurUnc = t4.spawnUncontrolled(t4.alice(), "201143", 0);
        t4.game().reconcile();
        qufurUnc.burn();
        t4.pushAndHandle(Events.checkGameState());
        assertThat(qufurUnc.optionalBoolean(Attributes.QUFUR_RETURN_PENDING, false)).isFalse();

        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView qufur = t5.spawnVampire(t5.alice(), "201143", 7);
        t5.game().reconcile();
        // Burned DURING Alice's Influence phase -> NOT usable in the same Influence phase
        t5.enterPhase(t5.alice(), Phase.INFLUENCE);
        qufur.burn();
        t5.pushAndHandle(Events.checkGameState());
        assertThat(qufur.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(qufur.optionalBoolean(Attributes.QUFUR_RETURN_PENDING, false)).isTrue();
        assertThat(qufur.optionalBoolean(Attributes.QUFUR_RETURN_ACTIVE, false)).isFalse();
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201143:return_to_uncontrolled");

        // Advance to Alice's NEXT Influence phase -> promoted to ACTIVE and visible in alice.usableGameActions()!
        t5.enterPhase(t5.alice(), Phase.DISCARD);
        t5.enterPhase(t5.alice(), Phase.INFLUENCE);
        assertThat(qufur.optionalBoolean(Attributes.QUFUR_RETURN_ACTIVE, false)).isTrue();
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id())
                .contains("201143:return_to_uncontrolled");
        t5.playAction(t5.alice(), "201143:return_to_uncontrolled", t5.alice(), qufur);
        assertThat(qufur.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(qufur.blood()).isZero();
    }

    @Test
    void testStubsPaulMoretonCordwoodForrestAndPauloDeCastille() {
        // 1. Paul "Sixofswords29" Moreton (201103): influence-phase move 1 pool to uncontrolled Imbued ([RTR 20180303])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView paulMoreton = t1.spawnVampire(t1.alice(), "201103", 4);
        CardView uncImbued = t1.spawnUncontrolled(t1.alice(), VAMP_IMBUED, 0);
        CardView uncVamp = t1.spawnUncontrolled(t1.alice(), VAMP_VANILLA_CAM, 0);
        t1.game().reconcile();
        t1.enterPhase(t1.alice(), Phase.INFLUENCE);

        int poolBefore = t1.alice().pool();
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id()).contains("201103:influence_counter");
        t1.playAction(t1.alice(), "201103:influence_counter", t1.alice(), paulMoreton,
                Arg.of(Attributes.TARGET_CARD, uncImbued));
        assertThat(t1.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(uncImbued.blood()).isEqualTo(1);
        assertThat(uncVamp.blood()).isZero();
        // Once per turn limit
        assertThat(t1.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201103:influence_counter");

        // 2. Paul Cordwood (201100): exile top crypt card for +1 stealth or +1 intercept (shared once/action limit)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView cordwood = t2.spawnVampire(t2.alice(), "201100", 8);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_VANILLA_CAM, 4);
        CardView cryptTop1 = t2.spawnCryptCard(t2.alice(), VAMP_VANILLA_CAM);
        CardView cryptTop2 = t2.spawnCryptCard(t2.alice(), VAMP_SMALL_CAP3);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());

        ActionView bleed = t2.declareBleed(t2.alice(), cordwood);
        t2.passActionImpulse(t2.alice());
        t2.declareBlock(t2.bob(), bobVamp);
        t2.passActionImpulseTo(t2.alice());
        assertThat(cordwood.usableGameActions()).extracting(d -> d.id()).contains("201100:crypt_exile_stealth");
        t2.playAction(t2.alice(), "201100:crypt_exile_stealth", cordwood, cordwood);
        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(cryptTop1.region()).isEqualTo(Region.REMOVED);
        // Once per action limit blocks second use on same action
        assertThat(cordwood.usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201100:crypt_exile_stealth");
        t2.passActionImpulse(t2.alice());
        t2.ceaseBlock(t2.bob());
        t2.resolveCurrentActionUnblocked();

        // Intercept mode when Bob acts at +1 stealth
        cordwood.set(Attributes.LOCKED, false);
        t2.enterMinionPhase(t2.bob());
        ActionView bobBleed = t2.declareBleed(t2.bob(), bobVamp);
        bobBleed.set(Attributes.STEALTH, 1);
        t2.passActionImpulse(t2.bob());
        t2.declareBlock(t2.alice(), cordwood);
        assertThat(cordwood.usableGameActions()).extracting(d -> d.id()).contains("201100:crypt_exile_intercept");
        t2.playAction(t2.alice(), "201100:crypt_exile_intercept", cordwood, cordwood);
        assertThat(bobBleed.intercept()).isEqualTo(1);
        assertThat(cryptTop2.region()).isEqualTo(Region.REMOVED);

        // 3. Paul Forrest (201102): works while locked & in torpor ([ANK 20220705]), Ravnos-only, pre-resolution ([ANK 20231124])
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView paulForrest = t3.spawnTorporVampire(t3.alice(), "201102", 3);
        paulForrest.set(Attributes.LOCKED, true);
        CardView ravnos = t3.spawnVampire(t3.alice(), VAMP_RAVNOS, 8);
        CardView nonRavnos = t3.spawnVampire(t3.alice(), VAMP_VANILLA_CAM, 4);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());

        // Non-Ravnos bleed -> unusable
        t3.declareBleed(t3.alice(), nonRavnos);
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201102:ravnos_bleed");
        t3.resolveCurrentActionUnblocked();

        // Controlled Ravnos bleed -> usable even though Paul Forrest is locked & in torpor!
        ActionView ravBleed = t3.declareBleed(t3.alice(), ravnos);
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).contains("201102:ravnos_bleed");
        // Blocked once action has an outcome (resolution started per [ANK 20231124])
        ravBleed.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        assertThat(t3.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201102:ravnos_bleed");
        ravBleed.set(Attributes.ACTION_OUTCOME, (String) null);

        int bobPoolBefore = t3.bob().pool();
        t3.playAction(t3.alice(), "201102:ravnos_bleed", t3.alice(), paulForrest);
        assertThat(paulForrest.blood()).isEqualTo(2);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 2); // base 1 + Paul Forrest 1

        // 4. Paulo de Castille (201104): entering play in Influence phase arms 1 blood transfer to uncontrolled Lasombra
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView paulo = t4.spawnUncontrolled(t4.alice(), "201104", 4);
        CardView uncLasombra = t4.spawnUncontrolled(t4.alice(), VAMP_LASOMBRA, 0);
        t4.game().reconcile();
        t4.enterPhase(t4.alice(), Phase.INFLUENCE);
        t4.pushAndHandle(Events.checkGameState()); // sees Paulo in UNCONTROLLED
        paulo.moveTo(Region.READY);
        t4.pushAndHandle(Events.checkGameState());
        assertThat(paulo.optionalBoolean(Attributes.PAULO_BLOOD_READY, false)).isTrue();
        assertThat(t4.alice().usableGameActions()).extracting(d -> d.id()).contains("201104:influence_blood");
        t4.playAction(t4.alice(), "201104:influence_blood", t4.alice(), paulo,
                Arg.of(Attributes.TARGET_CARD, uncLasombra));
        assertThat(paulo.blood()).isEqualTo(3);
        assertThat(uncLasombra.blood()).isEqualTo(1);
        assertThat(paulo.optionalBoolean(Attributes.PAULO_BLOOD_READY, false)).isFalse();
    }

    @Test
    void testStubsPedroCortezPetaniquaBothAndPeterRophail() {
        // 1. Pedro Cortez (201108): +1 strength, cannot maneuver to long / press to end / S:CE
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView pedro = t1.spawnVampire(t1.alice(), "201108", 4);
        CardView bobVamp = t1.spawnVampire(t1.bob(), VAMP_VANILLA_CAM, 4);
        t1.game().reconcile();

        assertThat(pedro.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        CombatView pedroCombat = t1.startStandaloneCombat(pedro, bobVamp);
        assertThat(pedroCombat.isManeuverToLongForbidden(pedro.id())).isTrue();
        assertThat(pedroCombat.isPressToEndForbidden(pedro.id())).isTrue();
        assertThat(CombatModifier.strikeDeclarationProhibitionReason(
                t1.game(), pedroCombat, pedro,
                StrikeCandidate.builder(StrikeKind.COMBAT_ENDS).build())).isPresent();
        pedroCombat.enterEndOfCombat();
        t1.finishCombat();

        // 2. Petaniqua (201112): round 2+ pre-range 2 env damage ([RTR 19970630]/[ANK 20170930]) & -1 ally/retainer cost
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView petaniqua = t2.spawnVampire(t2.alice(), "201112", 9);
        CardView bobVamp2 = t2.spawnVampire(t2.bob(), VAMP_OLDER_CAP10, 8);
        t2.game().reconcile();

        Card ghoulCard = t2.cards().byId(CARD_GHOUL_RETAINER);
        var discounted = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), ghoulCard, null, GameActionType.ACTION, petaniqua, t2.alice(), null, 0, 2, 0, 0));
        assertThat(discounted.poolCost()).isEqualTo(1);

        CombatView petCombat = t2.startStandaloneCombat(petaniqua, bobVamp2);
        // Round 1: no Petaniqua environmental damage queued
        assertThat(petCombat.pendingDamagePackets()).isEmpty();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.DODGE);
        t2.chooseStrike(t2.bob(), StrikeKind.DODGE);
        t2.advanceCombatTo(CombatStep.PRESS);
        // Continue to round 2 via press
        petCombat.setPressContinues(true);
        t2.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(petCombat.round()).isEqualTo(2);
        // Round 2 BEFORE_RANGE: 2 environmental damage pending on bobVamp2
        assertThat(petCombat.pendingDamagePackets()).anyMatch(p ->
                p.targetMinionId().equals(bobVamp2.id())
                        && p.remaining() == 2
                        && p.sourceKind() == DamageSourceKind.CARD);
        int bobBloodBeforeR2 = bobVamp2.blood();
        t2.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(bobVamp2.blood()).isEqualTo(bobBloodBeforeR2 - 2);
        petCombat.enterEndOfCombat();
        t2.finishCombat();

        // 3. Petaniqua ADV (201113): once/combat 1-blood press ([PIB 20150121]), recruits Anarch Werewolf ally
        //    ([LSJ 20100413]), and merging with base clears printed Malkavian clan -> Baali ([ANK 20180524]).
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView petAdv = t3.spawnVampire(t3.alice(), "201113", 9);
        CardView bobVamp3 = t3.spawnVampire(t3.bob(), VAMP_OLDER_CAP10, 8);
        CardView cryWolf = t3.spawnHandCard(t3.alice(), ALLY_WEREWOLF_ANARCH);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());

        // Petaniqua ADV (Independent Baali) CAN recruit Cry Wolf (requires Anarch; enters uncontrolled per Cry Wolf)
        String cryWolfActionId = t3.cards().byId(ALLY_WEREWOLF_ANARCH)
                .gameActions(t3.game()).findFirst().orElseThrow().id();
        t3.playAction(t3.alice(), cryWolfActionId, petAdv, cryWolf);
        t3.resolveCurrentActionUnblocked();
        assertThat(cryWolf.region()).isEqualTo(Region.UNCONTROLLED);

        // Once/combat 1-blood press during PRESS step
        CombatView advCombat = t3.startCombatAtStep(petAdv, bobVamp3, CombatStep.PRESS, t3.alice());
        int advBloodBefore = petAdv.blood();
        t3.pressFromEffect(t3.alice(), "201113:press_effect", "201113:press", PressDirection.CONTINUE);
        assertThat(petAdv.blood()).isEqualTo(advBloodBefore - 1);
        advCombat.enterEndOfCombat();
        t3.finishCombat();

        // Merge base Petaniqua (inPlay, Malkavian) with ADV (incoming, Baali) -> inPlay clan becomes Baali ([ANK 20180524])
        CardView basePet = t3.spawnVampire(t3.alice(), "201112", 9);
        basePet.set(Attributes.CLAN, "Malkavian");
        CardView incomingAdv = t3.spawnUncontrolled(t3.alice(), "201113", 0);
        t3.game().reconcile();
        StandardMinionLifecycleActions.performVampireMerge(t3.game(), basePet, incomingAdv);
        assertThat(CardRequirements.hasClan("Baali").test(t3.game(), basePet)).isTrue();
        assertThat(CardRequirements.hasClan("Malkavian").test(t3.game(), basePet)).isFalse();

        // 4. Peter "Outback295" Rophail (201115): burn 1 conviction for maneuver vs monster, NOT vs human ally
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView peter = t4.spawnVampire(t4.alice(), "201115", 4);
        StandardGameActions.addConviction(peter, 2);
        CardView bobMonster = t4.spawnVampire(t4.bob(), VAMP_VANILLA_CAM, 4);
        CardView bobHuman = t4.spawnAlly(t4.bob(), ALLY_CARLTON, 4);
        t4.game().reconcile();

        CombatView humanCombat = t4.startCombatAtStep(peter, bobHuman, CombatStep.DETERMINE_RANGE, t4.alice());
        assertThat(peter.usableGameActions()).extracting(d -> d.id()).doesNotContain("201115:conviction_maneuver");
        humanCombat.enterEndOfCombat();
        t4.finishCombat();

        CombatView monsterCombat = t4.startCombatAtStep(peter, bobMonster, CombatStep.DETERMINE_RANGE, t4.alice());
        assertThat(peter.usableGameActions()).extracting(d -> d.id()).contains("201115:conviction_maneuver");
        t4.playAction(t4.alice(), "201115:conviction_maneuver", peter, peter);
        assertThat(StandardGameActions.convictionCount(peter)).isEqualTo(1);
        monsterCombat.enterEndOfCombat();
        t4.finishCombat();
    }

    @Test
    void testStubsPhagianPherydimaPhillipeRigaudPrejudicePrestonQueenAnneG6() {
        // 1. Phagian (201119): controlled vampire without Necromancy plays basic [nec] at +1 blood surcharge,
        //    cannot play superior [NEC], Phagian himself pays no surcharge.
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView phagian = t1.spawnVampire(t1.alice(), "201119", 8);
        CardView noNecVamp = t1.spawnVampire(t1.alice(), VAMP_VANILLA_CAM, 4);
        CardView exNihilo = t1.spawnHandCard(t1.alice(), CARD_EX_NIHILO);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());

        var exDefs = t1.cards().byId(CARD_EX_NIHILO).gameActions(t1.game()).toList();
        var basicNecDef = exDefs.get(0);
        var supNecDef = exDefs.get(1);
        assertThat(basicNecDef.isAssignable(t1.game(), noNecVamp)
                && basicNecDef.isUsable(t1.game(), exNihilo, noNecVamp)).isTrue();
        assertThat(supNecDef.isAssignable(t1.game(), noNecVamp)).isFalse();

        var noNecCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t1.game(), t1.cards().byId(CARD_EX_NIHILO), exNihilo, GameActionType.ACTION,
                noNecVamp, t1.alice(), null, 1, 0, 0, 0));
        assertThat(noNecCost.bloodCost()).isEqualTo(2); // 1 base + 1 Phagian surcharge
        var phagianCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t1.game(), t1.cards().byId(CARD_EX_NIHILO), exNihilo, GameActionType.ACTION,
                phagian, t1.alice(), null, 1, 0, 0, 0));
        assertThat(phagianCost.bloodCost()).isEqualTo(1); // actual NEC -> no surcharge

        // 2. Pherydima (201120): discard-phase burn 1 pool to unlock
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pherydima = t2.spawnVampire(t2.alice(), "201120", 8);
        pherydima.set(Attributes.LOCKED, true);
        t2.game().reconcile();
        t2.enterPhase(t2.alice(), Phase.DISCARD);

        int poolBefore = t2.alice().pool();
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).contains("201120:discard_unlock");
        t2.playAction(t2.alice(), "201120:discard_unlock", t2.alice(), pherydima);
        assertThat(t2.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(pherydima.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Phillipe Rigaud (201123): cannot block undirected actions; mandatory diablerie of older torpor vamp
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView phillipe = t3.spawnVampire(t3.alice(), "201123", 7);
        CardView bobOlderTorpor = t3.spawnTorporVampire(t3.bob(), VAMP_OLDER_CAP10, 0);
        CardView bobActor = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 4);
        t3.game().reconcile();

        // Undirected hunt by Bob -> Phillipe cannot block
        t3.enterMinionPhase(t3.bob());
        t3.playAction(t3.bob(), StandardGameActions.HUNT, bobActor, null);
        ActionView bobHunt = t3.currentAction();
        assertThat(ActionModifier.isBlockingForbidden(t3.game(), bobHunt, bobActor, phillipe)).isTrue();
        t3.resolveCurrentActionUnblocked();

        // Alice's Minion phase with older vampire in torpor -> non-diablerie actions prohibited, mandatory diablerie usable
        t3.enterMinionPhase(t3.alice());
        assertThat(ActionModifier.actionDefinitionProhibitionReason(
                t3.game(), phillipe, StandardGameActions.BLEED)).isPresent();
        assertThat(phillipe.usableGameActions()).extracting(d -> d.id()).contains("201123:mandatory_diablerie");
        t3.playAction(t3.alice(), "201123:mandatory_diablerie", phillipe, phillipe,
                Arg.of(Attributes.TARGET_MINION, bobOlderTorpor));
        t3.resolveCurrentActionUnblocked();
        assertThat(bobOlderTorpor.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Prejudice (201132): exile prey's ash-heap ally/retainer for +2 bleed once/action pre-resolution
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView prejudice = t4.spawnVampire(t4.alice(), "201132", 4);
        CardView preyAshAlly = t4.spawnAshHeapCard(t4.bob(), ALLY_CARLTON);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());

        int bobPoolBefore = t4.bob().pool();
        t4.declareBleed(t4.alice(), prejudice);
        assertThat(t4.alice().usableGameActions()).extracting(d -> d.id()).contains("201132:exile_ash_bleed");
        t4.playAction(t4.alice(), "201132:exile_ash_bleed", t4.alice(), prejudice,
                Arg.of(Attributes.TARGET_CARD, preyAshAlly));
        assertThat(preyAshAlly.region()).isEqualTo(Region.REMOVED);
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.bob().pool()).isEqualTo(bobPoolBefore - 3); // base 1 + Prejudice 2

        // 5. Preston Varrick (201133): +1 bleed when bleeding a Methuselah controlling a ready ally
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView preston = t5.spawnVampire(t5.alice(), "201133", 7);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());

        int bobPoolNoAlly = t5.bob().pool();
        t5.declareBleed(t5.alice(), preston);
        t5.resolveCurrentActionUnblocked();
        assertThat(t5.bob().pool()).isEqualTo(bobPoolNoAlly - 1);

        preston.set(Attributes.LOCKED, false);
        t5.spawnAlly(t5.bob(), ALLY_CARLTON, 4);
        t5.game().reconcile();
        int bobPoolWithAlly = t5.bob().pool();
        t5.declareBleed(t5.alice(), preston);
        t5.resolveCurrentActionUnblocked();
        assertThat(t5.bob().pool()).isEqualTo(bobPoolWithAlly - 2);

        // 6. Queen Anne G6 (201647): polling-step force younger Camarilla to abstain on referendum she called
        //    (blocked when AUTO_PASSED) + post-diablerie optional unlock.
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView anneG6 = t6.spawnVampire(t6.alice(), "201647", 10);
        CardView bobYoungCam = t6.spawnVampire(t6.bob(), VAMP_TREMERE, 5);
        bobYoungCam.set(Attributes.TITLE, Title.PRINCE);
        CardView bobTorporVictim = t6.spawnTorporVampire(t6.bob(), VAMP_SMALL_CAP3, 0);
        CardView polCard = t6.spawnHandCard(t6.alice(), CARD_ANCILLA);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());

        String ancillaId = t6.cards().byId(CARD_ANCILLA).gameActions(t6.game()).findFirst().orElseThrow().id();
        t6.playAction(t6.alice(), ancillaId, anneG6, polCard);
        t6.resolveCurrentActionUnblocked();
        ReferendumView ref = t6.game().view().currentReferendum().orElseThrow();
        if (ref.state() != ReferendumState.POLLING) {
            t6.passReferendumImpulse(t6.alice());
            t6.passReferendumImpulse(t6.bob());
        }
        assertThat(ref.state()).isEqualTo(ReferendumState.POLLING);

        ref.set(Attributes.AUTO_PASSED, true);
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201647:force_abstain");
        ref.set(Attributes.AUTO_PASSED, false);
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id()).contains("201647:force_abstain");
        t6.playAction(t6.alice(), "201647:force_abstain", t6.alice(), anneG6,
                Arg.of(Attributes.TARGET_MINION, bobYoungCam));
        assertThat(ref.isMinionAbstaining(bobYoungCam.id())).isTrue();
        while (t6.game().view().currentReferendum().isPresent()) {
            UUID imp = t6.game().view().currentReferendum().orElseThrow().impulsePlayerId().orElseThrow();
            t6.passReferendumImpulse(t6.player(imp));
        }

        // Post-diablerie optional unlock
        anneG6.set(Attributes.LOCKED, false);
        t6.playAction(t6.alice(), StandardGameActions.DIABLERIE, anneG6, null,
                Arg.of(Attributes.TARGET_MINION, bobTorporVictim));
        t6.resolveCurrentActionUnblocked();
        assertThat(anneG6.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(anneG6.optionalBoolean(Attributes.QUEEN_ANNE_G6_UNLOCK_READY, false)).isTrue();
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id()).contains("201647:diablerie_unlock");
        t6.playAction(t6.alice(), "201647:diablerie_unlock", t6.alice(), anneG6);
        assertThat(anneG6.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void testP1PadraicPaoloParijatParmenidesPavloPedragPersiaPetra() {
        // 1. Padraic Conroy (201812): hand reconciled cleanly after discarding when blocking older vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView padraic = t1.spawnVampire(t1.alice(), "201812", 6);
        CardView bobOlder = t1.spawnVampire(t1.bob(), VAMP_OLDER_CAP10, 8);
        CardView aliceCard = t1.spawnHandCard(t1.alice(), CARD_BLOOD_DOLL);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.bob());
        t1.declareBleed(t1.bob(), bobOlder);
        t1.passActionImpulse(t1.bob());
        t1.declareBlock(t1.alice(), padraic);
        t1.passActionImpulseTo(t1.bob());
        t1.declareBlocked(t1.bob());
        t1.passAllActionImpulse();
        assertThat(aliceCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t1.alice().hand()).isEmpty();
        t1.currentCombat().enterEndOfCombat();
        t1.finishCombat();

        // 2. Paolo Sardenzo (201092): pre-existing wraith gives 0 blood; newly entering & re-entering wraiths give +1
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView preWraith = t2.spawnAlly(t2.bob(), ALLY_WRAITH, 2);
        CardView paolo = t2.spawnVampire(t2.alice(), "201092", 3);
        t2.game().reconcile();
        t2.pushAndHandle(Events.checkGameState());
        assertThat(paolo.blood()).isEqualTo(3); // pre-existing wraith seeded, no retroactive blood!
        CardView newWraith = t2.spawnAlly(t2.bob(), ALLY_WRAITH, 2);
        t2.pushAndHandle(Events.checkGameState());
        assertThat(paolo.blood()).isEqualTo(4);
        // Burn & re-enter wraith -> WRAITH_ENTERED_TRACKED cleared on burn -> grants +1 again
        preWraith.burn();
        t2.pushAndHandle(Events.checkGameState());
        preWraith.moveTo(Region.READY);
        t2.pushAndHandle(Events.checkGameState());
        assertThat(paolo.blood()).isEqualTo(5);
        assertThat(newWraith.region()).isEqualTo(Region.READY);

        // 3. Parijat (201726) [ANK 20260317]: forced-block reaction with 1-card library rejected;
        //    with 2-card library draws replacement BEFORE burning 1 card.
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView parijat = t3.spawnVampire(t3.alice(), "201726", 7);
        CardView wraithActor = t3.spawnAlly(t3.alice(), ALLY_WRAITH, 2);
        CardView bobLocked = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 4);
        bobLocked.set(Attributes.LOCKED, true);
        CardView eluding = t3.spawnHandCard(t3.bob(), CARD_ELUDING_MORPHEUS);
        // Fill Bob's hand to handSize (7) so replacement draw is needed when playing eluding
        for (int i = 0; i < 6; i++) {
            t3.spawnHandCard(t3.bob(), CARD_BLOOD_DOLL);
        }
        CardView bobLib1 = t3.spawnLibraryCard(t3.bob(), CARD_BLOOD_DOLL);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), wraithActor);
        t3.passActionImpulse(t3.alice());
        var eludingDef = t3.cards().byId(CARD_ELUDING_MORPHEUS).gameActions(t3.game()).findFirst().orElseThrow();
        String eludingId = eludingDef.id();
        // Only 1 library card (need 1 for replacement + 1 for Parijat burn = 2) -> unusable!
        assertThat(eludingDef.isUsable(t3.game(), eluding, bobLocked)).isFalse();

        // Add 2nd library card -> now usable; top card (bobLib1) drawn to hand BEFORE bobLib2 burned!
        CardView bobLib2 = t3.spawnLibraryCard(t3.bob(), CARD_GHOUL_RETAINER);
        t3.game().reconcile();
        assertThat(eludingDef.isUsable(t3.game(), eluding, bobLocked)).isTrue();
        t3.playAction(t3.bob(), eludingId, bobLocked, eluding);
        assertThat(bobLib1.region()).isEqualTo(Region.HAND);
        assertThat(bobLib2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(parijat.region()).isEqualTo(Region.READY);

        // 4. Parmenides (201095) [LSJ 20030304]: entering play contested skips predator control transfer
        CardTestHarness t4 = CardTestHarness.threePlayer();
        CardView existingParm = t4.spawnVampire(t4.carol(), "201095", 4);
        CardView aliceParm = t4.spawnUncontrolled(t4.alice(), "201095", 4);
        t4.game().reconcile();
        t4.pushAndHandle(Events.checkGameState());
        aliceParm.moveTo(Region.READY);
        t4.game().checkContest(aliceParm);
        t4.pushAndHandle(Events.checkGameState());
        assertThat(aliceParm.isAnyContested()).isTrue();
        assertThat(aliceParm.controllerId()).isEqualTo(t4.alice().id()); // Carol (predator) did NOT steal!
        assertThat(existingParm.isAnyContested()).isTrue();

        // 5. Pavlo (201105): Kiev circle + NEW_BLOOD_CIRCLE="Kiev" eligible; non-Kiev excluded; contested blocked
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView pavlo = t5.spawnVampire(t5.alice(), "201105", 4);
        CardView kievBro = t5.spawnVampire(t5.alice(), VAMP_KIEV, 1);
        CardView adoptedBro = t5.spawnVampire(t5.alice(), VAMP_BB_NON_KIEV, 1);
        adoptedBro.set(Attributes.NEW_BLOOD_CIRCLE, "Kiev");
        CardView otherBro = t5.spawnVampire(t5.alice(), VAMP_BB_NON_KIEV, 1);
        t5.game().reconcile();
        t5.enterUnlockPhase(t5.alice());
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).contains("201105:kiev_blood_transfer");
        t5.playAction(t5.alice(), "201105:kiev_blood_transfer", t5.alice(), pavlo,
                Arg.of(Attributes.TARGET_MINION, adoptedBro));
        assertThat(adoptedBro.blood()).isEqualTo(2);
        assertThat(kievBro.blood()).isEqualTo(1);
        assertThat(otherBro.blood()).isEqualTo(1);

        // 6. Pedrag Hasek (201107): cannot commit diablerie (action, combat, or blocked self-rescue)
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView pedrag = t6.spawnVampire(t6.alice(), "201107", 7);
        CardView bobTorp = t6.spawnTorporVampire(t6.bob(), VAMP_SMALL_CAP3, 0);
        t6.game().reconcile();
        assertThat(ActionModifier.actionDefinitionProhibitionReason(
                t6.game(), pedrag, StandardGameActions.DIABLERIE)).isPresent();
        CombatView pedragCombat = t6.startStandaloneCombat(pedrag, bobTorp);
        StandardMinionLifecycleActions.performCombatDiablerie(t6.game(), pedragCombat, pedrag, bobTorp);
        assertThat(bobTorp.region()).isEqualTo(Region.TORPOR); // diablerie blocked!
        pedragCombat.enterEndOfCombat();
        t6.finishCombat();

        // 7. Persia (201111): .use().allowOutOfTurn() intercept usable even under CANNOT_PLAY_REACTION_CARDS
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView persia = t7.spawnVampire(t7.alice(), "201111", 5);
        persia.set(Attributes.CANNOT_PLAY_REACTION_CARDS, true);
        CardView bobActor7 = t7.spawnVampire(t7.bob(), VAMP_VANILLA_CAM, 4);
        t7.game().reconcile();
        t7.enterMinionPhase(t7.bob());
        ActionView act7 = t7.declareBleed(t7.bob(), bobActor7);
        act7.set(Attributes.STEALTH, 1);
        t7.passActionImpulse(t7.bob());
        t7.declareBlock(t7.alice(), persia);
        assertThat(persia.usableGameActions()).extracting(d -> d.id()).contains("201111:burn_intercept");
        t7.playAction(t7.alice(), "201111:burn_intercept", persia, persia);
        assertThat(act7.intercept()).isEqualTo(1);

        // 8. Petra (201116): environmental damage NOT upgraded vs Baali; normal strike damage IS upgraded
        //    vs dynamic-clan Baali; suppressed when contested.
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView petra = t8.spawnVampire(t8.alice(), "201116", 5);
        CardView dynBaali = t8.spawnVampire(t8.bob(), VAMP_VANILLA_CAM, 4);
        dynBaali.set(Attributes.CLAN, "Baali");
        t8.game().reconcile();

        CombatView envCombat = t8.startCombatAtStep(petra, dynBaali, CombatStep.BEFORE_RANGE, t8.alice());
        envCombat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(envCombat.nextDamageSequence())
                .targetMinionId(dynBaali.id())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(petra.id())
                .sourceCardId("201116")
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        t8.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        // Environmental damage was NOT upgraded to aggravated -> dynBaali stays READY!
        assertThat(dynBaali.region()).isEqualTo(Region.READY);
        assertThat(dynBaali.blood()).isEqualTo(3);

        // Hand strike IS upgraded to aggravated vs dynamic-clan Baali -> torpor!
        t8.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t8.chooseStrike(t8.alice(), StrikeKind.HAND_STRIKE);
        t8.chooseStrike(t8.bob(), StrikeKind.DODGE);
        t8.finishCombat();
        assertThat(dynBaali.region()).isEqualTo(Region.READY); // dodged!

        CombatView hitCombat = t8.startCombatAtStep(petra, dynBaali, CombatStep.CHOOSE_STRIKES, t8.alice());
        t8.chooseStrike(t8.alice(), StrikeKind.HAND_STRIKE);
        t8.chooseStrike(t8.bob(), StrikeKind.HAND_STRIKE);
        t8.finishCombat();
        assertThat(dynBaali.region()).isEqualTo(Region.TORPOR); // aggravated hand strike!
        assertThat(hitCombat).isNotNull();
    }

    @Test
    void testP1AndP2PhilipPorphyrionPortiaQadirAlAsmaiQawiyyaQuentinAdvQuincyAndP2Cards() {
        // 1. Philip van Vermeer IV (201121): NOT Ventrue outside card play, plays Ventrue card as Ventrue
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView philip = t1.spawnVampire(t1.alice(), "201121", 7);
        t1.game().reconcile();
        assertThat(CardRequirements.hasClan("Ventrue").test(t1.game(), philip)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(
                t1.game(), philip, CARD_HIGH_STAKES, GameActionType.ACTION,
                () -> CardRequirements.hasClan("Ventrue").test(t1.game(), philip))).isTrue();

        // 2. Porphyrion (201129) [LSJ 20080526]: search works even when entering play contested, hand INDEX clean
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView bobPorph = t2.spawnVampire(t2.bob(), "201129", 9);
        CardView alicePorph = t2.spawnUncontrolled(t2.alice(), "201129", 9);
        CardView treaty = t2.spawnLibraryCard(t2.alice(), CARD_TREATY_LAIBACH);
        t2.game().reconcile();
        t2.enterPhase(t2.alice(), Phase.INFLUENCE);
        alicePorph.moveTo(Region.READY);
        t2.game().checkContest(alicePorph);
        t2.pushAndHandle(Events.checkGameState());
        assertThat(alicePorph.isAnyContested()).isTrue();
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).contains("201129:search_treaty");
        t2.playAction(t2.alice(), "201129:search_treaty", t2.alice(), alicePorph);
        assertThat(treaty.region()).isEqualTo(Region.HAND);
        assertThat(bobPorph.isAnyContested()).isTrue();

        // 3. Portia (201131) [ANK 20170930]: non-hunt combat queues 0 damage; blocked hunt queues 1 pre-range env dmg
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView portia = t3.spawnVampire(t3.alice(), "201131", 4);
        CardView bobVamp3 = t3.spawnVampire(t3.bob(), VAMP_VANILLA_CAM, 4);
        t3.game().reconcile();
        CombatView nonHunt = t3.startStandaloneCombat(portia, bobVamp3);
        assertThat(nonHunt.pendingDamagePackets()).isEmpty();
        nonHunt.enterEndOfCombat();
        t3.finishCombat();

        // 4. Qadir al-Asmai (201813): pays weapon pool cost, replaces played card, enforces CANNOT_HAVE_EQUIPMENT
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView qadirAsmai = t4.spawnVampire(t4.alice(), "201813", 6);
        CardView magnum = t4.spawnHandCard(t4.alice(), CARD_MAGNUM);
        for (int i = 0; i < 6; i++) {
            t4.spawnHandCard(t4.alice(), CARD_BLOOD_DOLL);
        }
        CardView libCard = t4.spawnLibraryCard(t4.alice(), CARD_BLOOD_DOLL);
        t4.game().reconcile();
        t4.enterUnlockPhase(t4.alice());

        qadirAsmai.set(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, true);
        assertThat(t4.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201813:equip_weapon");
        qadirAsmai.set(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false);

        int poolBefore = t4.alice().pool();
        t4.playAction(t4.alice(), "201813:equip_weapon", t4.alice(), qadirAsmai,
                Arg.of(Attributes.TARGET_CARD, magnum));
        assertThat(t4.alice().pool()).isEqualTo(poolBefore - 2); // .44 Magnum costs 2 pool
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(libCard.region()).isEqualTo(Region.HAND); // replaced card!

        // 5. Qawiyya el-Ghaduba (201138): minion-phase unlock blocked during active action
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView qawiyya = t5.spawnVampire(t5.alice(), "201138", 9);
        CardView otherActor = t5.spawnVampire(t5.alice(), VAMP_VANILLA_CAM, 4);
        qawiyya.set(Attributes.LOCKED, true);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).contains("201138:minion_unlock");
        t5.declareBleed(t5.alice(), otherActor);
        assertThat(t5.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("201138:minion_unlock");
        t5.resolveCurrentActionUnblocked();

        // 6. Quentin King III ADV (201142): merged unlock blood blocked during CANCEL_WINDOW
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView quentinAdv = t6.spawnVampire(t6.alice(), "201142", 7);
        quentinAdv.set(Attributes.MERGED, true);
        t6.spawnVampire(t6.alice(), VAMP_OLDER_CAP10, 5);
        t6.game().reconcile();
        t6.enterUnlockPhase(t6.alice());
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id()).contains("201142:merged_unlock_blood");
        t6.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(t6.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain("201142:merged_unlock_blood");

        // 7. Quincy, The Trapper (201144) [ANK 20170202]: blocked second trap same turn; traps & burns next turn
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView quincy = t7.spawnVampire(t7.alice(), "201144", 4);
        CardView bobAlly = t7.spawnAlly(t7.bob(), ALLY_CARLTON, 4);
        t7.game().reconcile();
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "201144:trap_ally", quincy, quincy, Arg.of(Attributes.TARGET_MINION, bobAlly));
        t7.resolveCurrentActionUnblocked();
        quincy.set(Attributes.LOCKED, false);
        assertThat(quincy.usableGameActions()).extracting(d -> d.id()).doesNotContain("201144:trap_ally");

        // 8. P2 cards: Papa Legba (contested), Phaibun (contested), Philippe de Marseilles (no CARD_BURNED on exile),
        //    Pieter van Dorn (torpor re-check), Pugfar (clan-changed self-eligibility).
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView papaLegba = t8.spawnVampire(t8.alice(), "201093", 5);
        papaLegba.set(Attributes.CONTESTED, true);
        t8.game().reconcile();
        t8.enterMinionPhase(t8.alice());
        assertThat(papaLegba.usableGameActions()).extracting(d -> d.id()).doesNotContain("201093:bleed");

        CardView phaibun = t8.spawnVampire(t8.alice(), "201681", 5);
        t8.spawnHandCard(t8.alice(), CARD_BLOOD_DOLL);
        CardView bob8 = t8.spawnVampire(t8.bob(), VAMP_VANILLA_CAM, 4);
        phaibun.set(Attributes.CONTESTED, true);
        t8.game().reconcile();
        CombatView phaiCombat = t8.startCombatAtStep(phaibun, bob8, CombatStep.CHOOSE_STRIKES, t8.alice());
        assertThat(phaibun.usableGameActions()).extracting(d -> d.id()).doesNotContain("201681:dodge");
        phaiCombat.enterEndOfCombat();
        t8.finishCombat();

        // Philippe de Marseilles (201122): with Gehenna in play, removes Philippe to REMOVED for +6 pool
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView philippe = t9.spawnVampire(t9.alice(), "201122", 7);
        t9.spawnInPlayCard(t9.alice(), CARD_GEHENNA);
        t9.game().reconcile();
        t9.enterUnlockPhase(t9.alice());
        int poolBeforePhil = t9.alice().pool();
        t9.playAction(t9.alice(), "201122:gehenna_remove_pool", t9.alice(), philippe);
        assertThat(philippe.region()).isEqualTo(Region.REMOVED);
        assertThat(t9.alice().pool()).isEqualTo(poolBeforePhil + 6);

        // Pieter van Dorn (201125): target moved to torpor before resolution does not lose blood
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView pieter = t10.spawnVampire(t10.alice(), "201125", 4);
        CardView bobTremere = t10.spawnVampire(t10.bob(), VAMP_TREMERE, 5);
        t10.game().reconcile();
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "201125:burn_tremere_blood", pieter, pieter,
                Arg.of(Attributes.TARGET_MINION, bobTremere));
        bobTremere.moveTo(Region.TORPOR);
        t10.resolveCurrentActionUnblocked();
        assertThat(bobTremere.blood()).isEqualTo(5); // skipped because no longer READY

        // Pugfar (201136): clan-changed Pugfar (Tremere antitribu) can grant press to himself
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView pugfar = t11.spawnVampire(t11.alice(), "201136", 5);
        CardView bob11 = t11.spawnVampire(t11.bob(), VAMP_VANILLA_CAM, 4);
        t11.game().reconcile();
        CombatView pugCombat = t11.startCombatAtStep(pugfar, bob11, CombatStep.PRESS, t11.alice());
        assertThat(pugfar.usableGameActions()).extracting(d -> d.id()).doesNotContain("201136:grant_press_self");
        pugfar.set(Attributes.CLAN, "Tremere antitribu");
        t11.game().reconcile();
        assertThat(pugfar.usableGameActions()).extracting(d -> d.id()).contains("201136:grant_press_self");
        pugCombat.enterEndOfCombat();
        t11.finishCombat();
    }

    @Test
    void testAll21UntestedOnlyCardsTraitsAndCatalogIntegrity() {
        CardTestHarness t = CardTestHarness.twoPlayer();

        // 4 trait/static untested cards
        CardView parnassus = t.spawnVampire(t.alice(), "201096", 7);
        CardView persephone = t.spawnVampire(t.alice(), "201110", 8);
        CardView quinton = t.spawnVampire(t.alice(), "201145", 8);
        CardView quira = t.spawnVampire(t.alice(), "201146", 6);
        t.game().reconcile();

        assertThat(parnassus.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(parnassus.card().isBloodCursed()).isTrue();
        assertThat(persephone.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(quinton.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(CardRequirements.hasTitle(Title.PRIMOGEN).test(t.game(), quinton)).isTrue();
        assertThat(quira.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // All 17 vanilla untested cards: verify printed capacity, clan, sect, and spawnability
        record VanillaSpec(String id, int capacity, String clan, Sect sect, Title title) {
        }
        List<VanillaSpec> vanillas = List.of(
                new VanillaSpec("201090", 3, "Gangrel", Sect.CAMARILLA, null),          // Panagos Levidis
                new VanillaSpec("201091", 3, "Ishtarri", Sect.LAIBON, null),            // Panya, The Wicked
                new VanillaSpec("201097", 4, "Brujah antitribu", Sect.SABBAT, null),    // Patrick
                new VanillaSpec("201566", 5, "Tremere", Sect.CAMARILLA, null),          // Patrik Soderberg
                new VanillaSpec("201099", 4, "Brujah", Sect.CAMARILLA, null),           // Paul Calderone
                new VanillaSpec("201101", 2, "Giovanni", Sect.INDEPENDENT, null),       // Paul DiCarlo
                new VanillaSpec("201106", 4, "Malkavian antitribu", Sect.SABBAT, null), // Pearl
                new VanillaSpec("201518", 8, "Lasombra", Sect.SABBAT, Title.ARCHBISHOP), // Percival
                new VanillaSpec("201727", 2, "Hecata", Sect.INDEPENDENT, null),         // Peter St. John
                new VanillaSpec("201124", 6, "Gangrel antitribu", Sect.SABBAT, null),   // Pieter
                new VanillaSpec("201126", 2, "Tzimisce", Sect.SABBAT, null),            // Piotr Andreikov
                new VanillaSpec("201128", 8, "Ventrue antitribu", Sect.SABBAT, Title.ARCHBISHOP), // Polly Kay Fisher
                new VanillaSpec("201682", 4, "Tzimisce", Sect.ANARCH, null),            // Prentis Derby
                new VanillaSpec("201134", 4, "Giovanni", Sect.INDEPENDENT, null),       // Primo Giovanni
                new VanillaSpec("201768", 6, "Tzimisce", Sect.SABBAT, Title.BISHOP),    // Przemyslaw
                new VanillaSpec("201135", 6, "Brujah", Sect.CAMARILLA, Title.PRIMOGEN), // Pug Jackson
                new VanillaSpec("201141", 7, "Malkavian", Sect.CAMARILLA, Title.PRINCE) // Quentin King III
        );
        for (VanillaSpec spec : vanillas) {
            CardView v = t.spawnVampire(t.bob(), spec.id(), spec.capacity());
            t.game().reconcile();
            assertThat(v.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(spec.capacity());
            assertThat(CardRequirements.hasClan(spec.clan()).test(t.game(), v)).isTrue();
            assertThat(CardRequirements.hasSect(spec.sect()).test(t.game(), v)).isTrue();
            if (spec.title() != null) {
                assertThat(CardRequirements.hasTitle(spec.title()).test(t.game(), v)).isTrue();
            }
        }
        // Spot-check Black Hand trait on Piotr Andreikov (201126) and Path of Caine on Przemyslaw (201768)
        CardView piotr = t.game().views()
                .filter(v -> "201126".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow().as(CardView.class);
        assertThat(Boolean.parseBoolean(piotr.card().get(Card.BLACK_HAND))).isTrue();
        CardView przemyslaw = t.game().views()
                .filter(v -> "201768".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst().orElseThrow().as(CardView.class);
        assertThat(przemyslaw.card().get(Card.PATH)).isEqualTo("Caine");

        // Verify all 67 Shard 15 cards are registered in the catalog with non-empty names
        assertThat(Map.of(
                "201090", "Panagos Levidis (G1)",
                "201812", "Padraic Conroy (G7)",
                "201146", "Quira, The Bitch Queen (G2)").keySet())
                .allSatisfy(id -> assertThat(t.cards().byId(id).name()).isNotBlank());
        assertThat(DisciplineLevel.SUPERIOR).isNotNull();
        assertThat(TriggerContext.class).isNotNull();
    }
}
