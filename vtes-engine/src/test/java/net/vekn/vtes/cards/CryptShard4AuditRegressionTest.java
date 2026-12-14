package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsC;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite verifying all systemic, P0, stub, P1, P2, P3, and coverage fixes from
 * the Crypt Shard 4 ({@code CryptCardsC}) 8-point audit.
 */
class CryptShard4AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Ranged Weapon, maneuver, 2 pool)
    private static final String CARD_GEHENNA_EVENT = "100011";      // Absimiliard's Army (Gehenna Event)
    private static final String CARD_WRAITH_AMBROSIUS = "100044";   // Ambrosius, The Ferryman (Wraith Ally, 2 life)
    private static final String CARD_WEREWOLF_AMBRUS = "100051";    // Ambrus Maropis / werewolf ally
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_AYE = "100120";                // Aye (Laibon Retainer)
    private static final String CARD_BASTARD_SWORD = "100139";      // Bastard Sword (Unrestricted Melee Weapon, 1 pool)
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_BLUR = "100227";               // Blur ([cel] additional strike)
    private static final String CARD_DEFLECTION = "100518";         // Deflection ([dom] Reaction, 1 blood)
    private static final String CARD_GARGOYLE_ALLY = "101645";      // Rock Cat (Gargoyle Ally, 4 pool)
    private static final String CARD_RAVEN_SPY = "101550";          // Raven Spy (Retainer)
    private static final String CARD_THEFT_OF_VITAE = "101966";     // Theft of Vitae ([tha] Combat)
    private static final String CARD_BREAK_THE_BONDS = "102247";    // Break the Bonds (ani/obf/pre Action)
    private static final String CARD_SWORD_ARCHANGEL = "102261";    // Sword of the Archangel (Salubri-only Melee Weapon)
    private static final String CARD_WAR_GHOUL = "102144";          // War Ghoul (Ally)

    private static final String VAMP_ANARCH = "201661";             // "Coach" Tyrone Soros (Anarch, cap 3)
    private static final String VAMP_CAM_CAP4 = "200002";           // Aaron Bathurst (Nosferatu, Camarilla, cap 4)
    private static final String VAMP_PRINCE_CAM = "200107";         // Anson (Toreador, Camarilla Prince, cap 8)
    private static final String VAMP_TOREADOR_CAP3 = "200286";      // Colin Flynn (Toreador, Camarilla, cap 3)
    private static final String VAMP_GANGREL_CAP5 = "200240";       // Camille Devereux (Gangrel, Camarilla, cap 5)
    private static final String VAMP_NOSFERATU_CAP3 = "200276";     // Clarissa Steinburgen (Nosferatu, cap 3)
    private static final String VAMP_SABBAT_CAP2 = "200003";        // Aaron Duggan (Sabbat, cap 2)

    private static boolean isProvidedUsable(CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void p0SelfReachabilityEquipStealthRepeatableAndNra() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView carmen = t.spawnVampire(t.alice(), "200246", 5);
        CardView chavi = t.spawnVampire(t.alice(), "200270", 7);
        CardView claudioAdv = t.spawnVampire(t.alice(), "200279", 9);
        claudioAdv.set(Attributes.MERGED, true);
        CardView germaine = t.spawnVampire(t.alice(), "200292", 8);
        CardView cybele = t.spawnVampire(t.alice(), "200305", 10);
        CardView bystander = t.spawnVampire(t.alice(), VAMP_CAM_CAP4, 4);

        CardView bobToreador = t.spawnVampire(t.bob(), VAMP_TOREADOR_CAP3, 3);
        CardView bobSword = t.attachInPlayCard(t.bob(), bobToreador, CARD_MAGNUM);
        CardView aliceMagnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView aliceTha = t.spawnHandCard(t.alice(), CARD_THEFT_OF_VITAE);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 200246 Carmen: +1 stealth on equip actions for controlled non-Camarilla vampires (.44 Magnum 1 + 1 = 2)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), aliceMagnum.card().gameActionIds().getFirst(), carmen, aliceMagnum);
        assertThat(ActionModifier.isEquipAction(t.game(), t.currentAction())).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 200270 Chavi Oraczko: self-usable via usableGameActions, not leaked to bystander, repeatable ([LSJ 20040617]), resets CONSECUTIVE_PASSES
        ActionView chaviBleed = t.declareBleed(t.alice(), chavi);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobToreador);
        bobToreador.set(Attributes.INTERCEPT, 1);
        t.passActionImpulse(t.bob());
        assertThat(chavi.usableGameActions().stream().anyMatch(d -> "200270:burn_stealth".equals(d.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream().anyMatch(d -> "200270:burn_stealth".equals(d.id()))).isFalse();
        chaviBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(t.alice(), "200270:burn_stealth", chavi, chavi);
        assertThat(chaviBleed.stealth()).isEqualTo(1);
        assertThat(chaviBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        // Repeatable in same action
        t.playAction(t.alice(), "200270:burn_stealth", chavi, chavi);
        assertThat(chaviBleed.stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 200279 Claudio Severino ADV: merged stealth is self-usable, not leaked, repeatable, resets CONSECUTIVE_PASSES
        ActionView claudioBleed = t.declareBleed(t.alice(), claudioAdv);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobToreador);
        t.passActionImpulse(t.bob());
        assertThat(claudioAdv.usableGameActions().stream().anyMatch(d -> "200279:merged_stealth".equals(d.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream().anyMatch(d -> "200279:merged_stealth".equals(d.id()))).isFalse();
        claudioBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(t.alice(), "200279:merged_stealth", claudioAdv, claudioAdv);
        t.playAction(t.alice(), "200279:merged_stealth", claudioAdv, claudioAdv);
        assertThat(claudioBleed.stealth()).isEqualTo(2);
        assertThat(claudioBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();

        // 200292 Count Germaine: self-usable enter combat Toreador (not leaked to bystander), NRA once/turn, opponent weapons forbidden (strikes & maneuvers)
        assertThat(germaine.usableGameActions().stream()
                .anyMatch(d -> "200292:enter_combat_toreador".equals(d.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream()
                .anyMatch(d -> "200292:enter_combat_toreador".equals(d.id()))).isFalse();
        t.playAction(t.alice(), "200292:enter_combat_toreador", germaine, germaine,
                Arg.of(Attributes.TARGET_MINION, bobToreador));
        t.resolveCurrentActionUnblocked();
        CombatView germCombat = t.currentCombat();
        assertThat(germCombat.isWeaponForbidden(bobToreador.id())).isTrue();
        assertThat(germCombat.isWeaponForbidden(germaine.id())).isFalse();
        assertThat(germCombat.legalStrikeCandidates(bobToreador.id()))
                .noneMatch(sc -> sc.kind() == StrikeKind.WEAPON_STRIKE);
        assertThat(bobSword.isInPlay()).isTrue();
        germCombat.enterEndOfCombat();
        t.finishCombat();
        // Rule 6.2.1 NRA prevents repeating same action same turn even if unlocked
        germaine.set(Attributes.LOCKED, false);
        assertThat(germaine.usableGameActions().stream()
                .anyMatch(d -> "200292:enter_combat_toreador".equals(d.id()))).isFalse();

        // 200305 Cybele: self-usable bleed action (not leaked), pays 1 blood via variableBloodCost, NRA / 1-bleed-per-turn enforced
        assertThat(cybele.usableGameActions().stream()
                .anyMatch(d -> CryptCardsC.CYBELE_BLEED_ACTION.equals(d.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream()
                .anyMatch(d -> CryptCardsC.CYBELE_BLEED_ACTION.equals(d.id()))).isFalse();
        int cybeleBlood = cybele.blood();
        t.playAction(t.alice(), CryptCardsC.CYBELE_BLEED_ACTION, cybele, cybele);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(cybele.blood()).isEqualTo(cybeleBlood - 1);
        cybele.set(Attributes.LOCKED, false);
        assertThat(cybele.usableGameActions().stream()
                .anyMatch(d -> CryptCardsC.CYBELE_BLEED_ACTION.equals(d.id()))).isFalse();

        // 200279 Claudio ADV discard [tha] for pool uses discardReplacement draw pipeline
        t.enterDiscardPhase(t.alice());
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "200279:discard_tha_pool", t.alice(), claudioAdv,
                Arg.of(Attributes.TARGET_CARD, aliceTha));
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 1);
        assertThat(aliceTha.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand()).hasSize(1);
    }

    @Test
    void stubCardsCalvinCleaverCarmineGiovanniAndCedricWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView calvin = t.spawnVampire(t.alice(), "200238", 1); // cap 3
        CardView aliceAnarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 1); // cap 3
        CardView bobAnarch = t.spawnVampire(t.bob(), VAMP_ANARCH, 1);
        CardView carmine = t.spawnVampire(t.alice(), "200247", 5);
        CardView bobCedric = t.spawnVampire(t.bob(), "200257", 5);
        CardView aliceWarGhoul = t.spawnAlly(t.alice(), CARD_WAR_GHOUL, 3);
        CardView wraithHand = t.spawnHandCard(t.alice(), CARD_WRAITH_AMBROSIUS);
        t.game().reconcile();

        // 200238 Calvin Cleaver: self +1 stealth add blood to Anarch (undirected for own Anarch, directed for opponent's)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200238:add_blood_to_anarch", calvin, calvin,
                Arg.of(Attributes.TARGET_MINION, aliceAnarch));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(aliceAnarch.blood()).isEqualTo(2);

        // 200238 Calvin Cleaver: provided +1 stealth Anarch adds blood to Calvin, once each player's turn ([ANK 20180719-4])
        t.playAction(t.alice(), "200238:anarch_add_blood_to_calvin", aliceAnarch, calvin);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(calvin.blood()).isEqualTo(2);
        // Second Anarch cannot use it again during Alice's turn
        aliceAnarch.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("200238:anarch_add_blood_to_calvin")
                .isUsable(t.game(), calvin, aliceAnarch)).isFalse();
        // On Bob's turn, Bob's Anarch CAN use it (directed at Alice!)
        t.enterMinionPhase(t.bob());
        calvin.set(Attributes.USED_THIS_TURN, (String) null);
        t.playAction(t.bob(), "200238:anarch_add_blood_to_calvin", bobAnarch, calvin);
        assertThat(t.currentAction().isDirected()).isTrue();
        t.resolveCurrentActionUnblocked();
        assertThat(calvin.blood()).isEqualTo(3);

        // 200247 Carmine Giovanni: Wraiths enter play with +1 starting life AND lock for +1 ally stealth EVEN IN TORPOR ([LSJ 20011022])
        t.enterMinionPhase(t.alice());
        carmine.moveTo(Region.TORPOR);
        t.game().reconcile();
        // Spawn a ready Giovanni vampire to recruit Ambrosius (Wraith, base 2 life -> 3 life)
        CardView aliceGiovanni = t.spawnVampire(t.alice(), "200245", 7);
        t.playAction(t.alice(), wraithHand.card().gameActionIds().getFirst(), aliceGiovanni, wraithHand);
        t.resolveCurrentActionUnblocked();
        assertThat(wraithHand.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(wraithHand.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // Carmine locks from torpor to give acting ally +1 stealth
        t.declareBleed(t.alice(), aliceWarGhoul);
        assertThat(isProvidedUsable(t, carmine, "200247:lock_ally_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "200247:lock_ally_stealth", t.alice(), carmine);
        assertThat(carmine.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 200257 Cedric: has Flight [FLIGHT] AND after blocking directed action, burns 1 blood in POST_ACTION to unlock
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), bobCedric)).isTrue();
        aliceGiovanni.set(Attributes.LOCKED, false);
        bobCedric.set(Attributes.INTERCEPT, 2);
        ActionView bleedAtBob = t.declareBleed(t.alice(), aliceGiovanni);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobCedric);
        t.passActionImpulse(t.bob());
        // Action blocked -> combat starts
        t.passAllActionImpulse();
        assertThat(bobCedric.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobCedric.optionalBoolean(Attributes.CEDRIC_BLOCKED_DIRECTED_ACTION, false)).isTrue();
        t.resolveHandStrikeCombat();
        // After combat, POST_ACTION window opens for Bob to unlock Cedric by burning 1 blood
        assertThat(bleedAtBob.state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, bobCedric, "200257:post_block_unlock", t.bob())).isTrue();
        int cedricBloodBefore = bobCedric.blood();
        t.playAction(t.bob(), "200257:post_block_unlock", t.bob(), bobCedric);
        assertThat(bobCedric.blood()).isEqualTo(cedricBloodBefore - 1);
        assertThat(bobCedric.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passActionImpulse(t.bob());
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void stubCardsCesarCesewayoAdvChunHeiAndCountJocaloWork() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView cesar = t.spawnVampire(t.alice(), "200261", 1);
        CardView cesewayoAdv = t.spawnVampire(t.alice(), "200263", 10);
        CardView aye = t.attachInPlayCard(t.alice(), cesewayoAdv, CARD_AYE);
        CardView chunHei = t.spawnVampire(t.alice(), "201638", 7);
        CardView blurHand = t.spawnHandCard(t.alice(), CARD_BLUR);
        CardView jocalo = t.spawnVampire(t.alice(), "200294", 10);

        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView bobDiscard = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 200261 César Holfield: burns 1 blood at end of controller's minion phase if Gehenna event in play & did not hunt
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA_EVENT);
        t.enterMinionPhase(t.alice());
        t.enterDiscardPhase(t.alice());
        assertThat(cesar.blood()).isZero();
        // If César hunts, he does NOT burn blood at end of minion phase
        cesar.set(Attributes.BLOOD, 1);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, cesar, cesar);
        t.resolveCurrentActionUnblocked();
        int bloodAfterHunt = cesar.blood();
        t.enterDiscardPhase(t.alice());
        assertThat(cesar.blood()).isEqualTo(bloodAfterHunt);

        // 200263 Cesewayo ADV: [MERGED] +2 votes AND lock Aye during action directed at you to unlock
        assertThat(cesewayoAdv.optionalBoolean(Attributes.MERGED, false)).isFalse();
        cesewayoAdv.set(Attributes.MERGED, true);
        t.enterMinionPhase(t.alice());
        CardView polCard = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.playAction(t.alice(), polCard.card().gameActionIds().getFirst(), cesewayoAdv, polCard);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ref.availableVotesForMinion(cesewayoAdv)).isEqualTo(4); // Magaji 2 + Merged 2
        ref.cancel();
        t.pushAndHandle(Events.resolveReferendum(ref.id()));

        cesewayoAdv.set(Attributes.LOCKED, true);
        t.enterMinionPhase(t.bob());
        // In 3-player: Alice -> Bob -> Carol -> Alice; make Carol (Alice's predator) bleed Alice!
        CardView carolVamp = t.spawnVampire(t.carol(), VAMP_CAM_CAP4, 4);
        t.enterMinionPhase(t.carol());
        t.declareBleed(t.carol(), carolVamp);
        assertThat(isProvidedUsable(t, cesewayoAdv, "200263:lock_aye_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200263:lock_aye_unlock", t.alice(), cesewayoAdv,
                Arg.of(Attributes.TARGET_CARD, aye));
        assertThat(aye.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(cesewayoAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();

        // 201638 Chun Hei: burn 1 blood for uncounted additional strike — can STILL play Blur ([cel]) in same round!
        CombatView chunCombat = t.startCombatAtStep(chunHei, bobVamp, CombatStep.GAIN_ADDITIONAL_STRIKE, t.alice());
        int chunBlood = chunHei.blood();
        t.playAction(t.alice(), "201638:additional_strike", chunHei, chunHei);
        assertThat(chunHei.blood()).isEqualTo(chunBlood - 1);
        assertThat(chunCombat.additionalStrikes(chunHei.id())).isEqualTo(1);
        // Blur ([cel]) is STILL playable once impulse returns to Alice because Chun Hei's strike does not count against the limit!
        t.passCombatImpulse(t.bob());
        String blurId = blurHand.card().gameActionIds().getFirst();
        assertThat(t.game().gameActionDefinitions().byId(blurId).isUsable(t.game(), blurHand, chunHei)).isTrue();
        chunCombat.enterEndOfCombat();
        t.finishCombat();

        // 200294 Count Jocalo: +1 hand size (7 -> 8) AND peek prey's hand after discard phase action (logs only count)
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        t.enterDiscardPhase(t.bob());
        t.playAction(t.bob(), StandardGameActions.DISCARD_CARD, t.bob(), t.bob(),
                Arg.of(Attributes.TARGET_CARD, bobDiscard));
        assertThat(isProvidedUsable(t, jocalo, "200294:peek_hand", t.alice())).isTrue();
        t.playAction(t.alice(), "200294:peek_hand", t.alice(), jocalo);
        assertThat(jocalo.optionalId(Attributes.COUNT_JOCALO_LAST_PEEKED_PLAYER)).contains(t.bob().id());
        // Verify log never leaks private card names
        List<ActionLogView> logs = t.game().views()
                .filter(v -> v instanceof ActionLogView)
                .map(ActionLogView.class::cast)
                .toList();
        assertThat(logs).noneMatch(l -> l.detail().orElse("").contains("Blood Doll")
                && l.detail().orElse("").contains("Count Jocalo"));
    }

    @Test
    void p1AndP2CombatAndTriggerFixesCagliostroCaileanCaiqueCapuchinCarlakCarolina() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cagliostro = t.spawnVampire(t.alice(), "200231", 8);
        CardView cailean = t.spawnVampire(t.alice(), "200232", 10);
        CardView caique = t.spawnVampire(t.alice(), "201792", 1);
        CardView capuchin = t.spawnVampire(t.alice(), "200242", 11);
        CardView carlak = t.spawnVampire(t.alice(), "200244", 6); // cap 8
        CardView carolina = t.spawnVampire(t.alice(), "200249", 9);

        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView bobRetainer = t.attachInPlayCard(t.bob(), bobVamp, CARD_RAVEN_SPY);
        CardView bobWeaponOnAlly = t.attachInPlayCard(t.bob(), bobAlly, CARD_BASTARD_SWORD);
        t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();

        // 200231 Cagliostro: does NOT place corruption counter if in torpor when combat ends
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), cagliostro);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobVamp);
        t.passActionImpulse(t.bob());
        t.passAllActionImpulse();
        cagliostro.moveTo(Region.TORPOR);
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(bobVamp.optionalInteger(Attributes.CORRUPTION_COUNTERS, 0)).isZero();

        // 200232 Cailean: cannot use set_range after RANGE_SET_THIS_ROUND is already true ([RTR 19970630]/[ANK 20180720])
        CombatView caiCombat = t.startCombatAtStep(cailean, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(isProvidedUsable(t, cailean, "200232:set_range", t.alice())).isTrue();
        caiCombat.set(Attributes.RANGE_SET_THIS_ROUND, true);
        assertThat(isProvidedUsable(t, cailean, "200232:set_range", t.alice())).isFalse();
        caiCombat.enterEndOfCombat();
        t.finishCombat();

        // 201792 Caique: combat start discards random card and replaces via draw pipeline
        t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        t.game().reconcile();
        int handBefore = t.alice().hand().size();
        int libBefore = t.alice().library().size();
        CombatView caiqueCombat = t.startStandaloneCombat(caique, bobVamp);
        t.game().handleAllEvents();
        assertThat(t.alice().hand().size()).isEqualTo(handBefore);
        assertThat(t.alice().library().size()).isEqualTo(libBefore - 1);
        caiqueCombat.enterEndOfCombat();
        t.finishCombat();

        // 200242 The Capuchin: burning resets counters/sect/title/disciplines/INDEX before returning uncontrolled ([ANK 20200417])
        capuchin.set(Attributes.CORRUPTION_COUNTERS, 2);
        capuchin.set(Attributes.TITLE, Title.PRINCE);
        capuchin.set(Attributes.CITY, "Rome");
        capuchin.set(Disciplines.POTENCE, DisciplineLevel.SUPERIOR);
        capuchin.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        t.game().reconcile();
        assertThat(capuchin.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(capuchin.optionalInteger(Attributes.CORRUPTION_COUNTERS, 0)).isZero();
        assertThat(capuchin.optionalString(Attributes.TITLE)).isEmpty();
        assertThat(capuchin.optionalString(Attributes.CITY)).isEmpty();
        assertThat(capuchin.optionalString(Disciplines.POTENCE)).isEmpty();
        assertThat(capuchin.optionalString(Attributes.INDEX)).isEmpty();

        // 200244 Carlak: onReferendumPreResolve fires BEFORE passed effects (gains blood even if referendum passes/resolves)
        t.enterMinionPhase(t.alice());
        CardView pol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        carlak.set(Attributes.BLOOD, 5);
        t.playAction(t.alice(), pol.card().gameActionIds().getFirst(), carlak, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        bobVamp.set(Attributes.TITLE, Title.PRIMOGEN);
        t.advanceReferendumTo(ReferendumState.POLLING);
        ref.castVotes(t.alice().id(), carlak.id(), VoteSide.FOR, 2, false);
        t.passReferendumImpulse(t.alice());
        ref.castVotes(t.bob().id(), bobVamp.id(), VoteSide.AGAINST, 1, false);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        assertThat(carlak.blood()).isEqualTo(6);

        // 200249 Carolina Vález: immune to ally, retainer, weapon-on-ally, and non-combat source damage ([ANK 20210228])
        CombatView carolinaCombat = t.startCombatAtStep(carolina, bobAlly, CombatStep.DAMAGE_RESOLUTION, t.alice());
        DamagePacket retainerPkt = DamagePacket.builder()
                .packetId(1).targetMinionId(carolina.id())
                .sourceKind(DamageSourceKind.RETAINER).sourceEntityId(bobRetainer.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build();
        DamagePacket allyWeaponPkt = DamagePacket.builder()
                .packetId(2).targetMinionId(carolina.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bobWeaponOnAlly.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build();
        assertThat(CombatModifier.isImmuneToDamage(t.game(), carolinaCombat, retainerPkt, carolina)).isTrue();
        assertThat(CombatModifier.isImmuneToDamage(t.game(), carolinaCombat, allyWeaponPkt, carolina)).isTrue();
        carolinaCombat.enterEndOfCombat();
        t.finishCombat();
        int carolinaBlood = carolina.blood();
        MinionActionResolvers.inflictNonCombatDamage(t.game(), bobAlly, carolina, 2, false);
        MinionActionResolvers.applyNonCombatAggravatedDamage(t.game(), bobRetainer, carolina, 1);
        assertThat(carolina.blood()).isEqualTo(carolinaBlood);
    }

    @Test
    void p1AndP2ActionAndUnlockFixesCalebrosCallirusCarnaCarlottaCasinoCastellanCastiel() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView calebros = t.spawnVampire(t.bob(), "200235", 5);
        CardView alicePrince = t.spawnVampire(t.alice(), VAMP_PRINCE_CAM, 8);
        CardView callirus = t.spawnVampire(t.alice(), "200237", 5);
        CardView carna = t.spawnVampire(t.alice(), "200248", 5);
        CardView carlotta = t.spawnVampire(t.alice(), "200245", 7);
        CardView casino = t.spawnVampire(t.alice(), "200252", 9);
        CardView castellan = t.spawnVampire(t.bob(), "201668", 6);
        CardView castiel = t.spawnVampire(t.alice(), "200255", 6);

        CardView att1 = t.attachInPlayCard(t.alice(), callirus, CARD_BASTARD_SWORD);
        CardView att2 = t.attachInPlayCard(t.alice(), callirus, CARD_MAGNUM);
        CardView ret1 = t.attachInPlayCard(t.alice(), carna, CARD_RAVEN_SPY);
        CardView ret2 = t.attachInPlayCard(t.alice(), carna, CARD_RAVEN_SPY);
        CardView aliceAshLib = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        aliceAshLib.moveTo(Region.ASH_HEAP);
        CardView aliceHand1 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView aliceUncontrolledNos = t.spawnVampire(t.alice(), VAMP_NOSFERATU_CAP3, 0);
        aliceUncontrolledNos.moveTo(Region.UNCONTROLLED);
        CardView salubriOnlySword = t.spawnHandCard(t.alice(), CARD_SWORD_ARCHANGEL);
        t.game().reconcile();

        // 200237 Callirus & 200248 Carna: strictly once per unlock phase
        t.enterUnlockPhase(t.alice());
        assertThat(isProvidedUsable(t, callirus, "200237:unlock_burn_attached", t.alice())).isTrue();
        t.playAction(t.alice(), "200237:unlock_burn_attached", t.alice(), callirus,
                Arg.of(Attributes.TARGET_CARD, att1));
        assertThat(att1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(att2.isInPlay()).isTrue();
        assertThat(isProvidedUsable(t, callirus, "200237:unlock_burn_attached", t.alice())).isFalse();

        assertThat(isProvidedUsable(t, carna, "200248:unlock_burn_retainer", t.alice())).isTrue();
        t.playAction(t.alice(), "200248:unlock_burn_retainer", t.alice(), carna,
                Arg.of(Attributes.TARGET_CARD, ret1));
        assertThat(ret1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ret2.isInPlay()).isTrue();
        assertThat(isProvidedUsable(t, carna, "200248:unlock_burn_retainer", t.alice())).isFalse();

        // 200235 Calebros: older Camarilla steals Prince of New York, triggers title contest if needed, NRA once/turn
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), CryptCardsC.CALEBROS_STEAL_TITLE_ACTION, alicePrince, calebros);
        t.resolveCurrentActionUnblocked();
        assertThat(alicePrince.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(alicePrince.optionalString(Attributes.CITY)).contains("New York");
        assertThat(calebros.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // 200245 Carlotta Giovanni: pays 1 blood via variableBloodCost, NRA once/turn
        int carlottaBlood = carlotta.blood();
        t.playAction(t.alice(), "200245:exchange_hand_ash", carlotta, carlotta,
                Arg.of(Attributes.TARGET_CARD, aliceHand1),
                Arg.of(CryptCardsC.CARLOTTA_ASH_CARD, aliceAshLib));
        t.resolveCurrentActionUnblocked();
        assertThat(carlotta.blood()).isEqualTo(carlottaBlood - 1);
        assertThat(aliceAshLib.region()).isEqualTo(Region.HAND);
        assertThat(aliceHand1.region()).isEqualTo(Region.ASH_HEAP);
        carlotta.set(Attributes.LOCKED, false);
        assertThat(carlotta.usableGameActions().stream()
                .anyMatch(d -> "200245:exchange_hand_ash".equals(d.id()))).isFalse();

        // 200252 Casino Reeds: transfers blood to younger uncontrolled Nosferatu + NRA once/turn
        t.playAction(t.alice(), "200252:transfer_blood", casino, casino,
                Arg.of(Attributes.TARGET_MINION, aliceUncontrolledNos),
                Arg.of(Attributes.AMOUNT, "2"));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceUncontrolledNos.blood()).isEqualTo(2);
        casino.set(Attributes.LOCKED, false);
        assertThat(casino.usableGameActions().stream()
                .anyMatch(d -> "200252:transfer_blood".equals(d.id()))).isFalse();

        // 201668 Castellan: ActionModifier (+1 directed, -1 undirected) ONLY when blocking & READY
        ActionView dirBleed = t.declareBleed(t.alice(), carna);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), dirBleed, carna, castellan)).isEqualTo(1);
        castellan.moveTo(Region.TORPOR);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), dirBleed, carna, castellan)).isZero();
        castellan.moveTo(Region.READY);
        t.resolveCurrentActionUnblocked();
        t.playAction(t.alice(), StandardGameActions.HUNT, callirus, callirus);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), t.currentAction(), callirus, castellan)).isEqualTo(-1);
        t.resolveCurrentActionUnblocked();

        // 200255 Castiel: rejects Salubri-only Sword of the Archangel ([LSJ 20100725])
        CombatView castielCombat = t.startCombatAtStep(castiel, calebros, CombatStep.BEFORE_RANGE, t.alice());
        assertThat(salubriOnlySword.region()).isEqualTo(Region.HAND);
        assertThat(isProvidedUsable(t, castiel, "200255:combat_equip_melee", t.alice())).isFalse();
        castielCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void p1AndP2FixesCelesteChalcedonyChandlerChasChaundiceChristopherClaudioCockRobinConrad() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView celeste = t.spawnVampire(t.alice(), "200259", 5);
        CardView chalcedony = t.spawnVampire(t.alice(), "200264", 7);
        CardView chandler = t.spawnVampire(t.bob(), "200265", 3);
        CardView chas = t.spawnVampire(t.alice(), "200268", 4);
        CardView chaundice = t.spawnVampire(t.alice(), "200269", 8);
        CardView claudioMerged = t.spawnVampire(t.alice(), "200279", 9);
        claudioMerged.set(Attributes.MERGED, true);
        CardView cockRobin = t.spawnVampire(t.alice(), "200284", 10);
        CardView conrad = t.spawnVampire(t.alice(), "200288", 8);

        CardView aliceGangrel = t.spawnVampire(t.alice(), VAMP_GANGREL_CAP5, 5);
        CardView bobWerewolf = t.spawnAlly(t.bob(), CARD_WEREWOLF_AMBRUS, 3);
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP2, 2);
        CardView bobMaster = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView breakTheBonds = t.spawnHandCard(t.alice(), CARD_BREAK_THE_BONDS);
        t.game().reconcile();

        // 200259 Céleste Lamontagne: newly tagged Werewolf ally (100051) recognized by CryptCardHelpers.isWerewolf
        assertThat(CryptCardHelpers.isWerewolf(bobWerewolf)).isTrue();
        CombatView wolfCombat = t.startCombatAtStep(celeste, bobWerewolf, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(wolfCombat.legalStrikeCandidates(celeste.id()))
                .anyMatch(sc -> sc.kind() == StrikeKind.COMBAT_ENDS);
        wolfCombat.enterEndOfCombat();
        t.finishCombat();

        // 200264 Chalcedony: Gargoyle discount applies when READY (including variable cost), NOT in torpor
        Card gargAlly = t.game().cards().byId(CARD_GARGOYLE_ALLY);
        CostModifier.CostContext gargCtx = new CostModifier.CostContext(
                t.game(), gargAlly, null, GameActionType.ACTION, chalcedony, t.alice(), null, 0, 4, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(gargCtx).poolCost()).isEqualTo(3);
        chalcedony.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(gargCtx).poolCost()).isEqualTo(4);
        chalcedony.moveTo(Region.READY);

        // 200265 Chandler Hungerford: ActionModifier +1 intercept vs Gangrel vampires ONLY when READY & blocking
        t.enterMinionPhase(t.alice());
        ActionView gangrelBleed = t.declareBleed(t.alice(), aliceGangrel);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), gangrelBleed, aliceGangrel, chandler)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 200268 Chas Giovanni Tello: cancel only in AS_THE_ACTION_IS_ANNOUNCED & requires masterActions >= 1
        ActionView chasBleed = t.declareBleed(t.alice(), chas);
        t.bob().set(Attributes.MASTER_ACTIONS, 0);
        assertThat(isProvidedUsable(t, chas, "200268:cancel_action", t.bob())).isFalse();
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(isProvidedUsable(t, chas, "200268:cancel_action", t.bob())).isTrue();
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        assertThat(isProvidedUsable(t, chas, "200268:cancel_action", t.bob())).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(bobMaster.region()).isEqualTo(Region.HAND);

        // 200269 Chaundice: prevents up to 4 normal minion strike damage in a single strike ([LSJ 20100708]), rejects aggravated ([LSJ 20040812-2])
        CombatView chaundCombat = t.startCombatAtStep(chaundice, bobYoung, CombatStep.DAMAGE_RESOLUTION, t.alice());
        DamagePacket normal4 = DamagePacket.builder()
                .packetId(1).targetMinionId(chaundice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bobYoung.id())
                .damageType(DamageType.NORMAL).initialAmount(4).build();
        DamagePacket agg2 = DamagePacket.builder()
                .packetId(2).targetMinionId(chaundice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bobYoung.id())
                .damageType(DamageType.AGGRAVATED).initialAmount(2).build();
        List<net.vekn.vtes.effects.combat.DamagePreventionSpec> specs = chaundCombat.attachedEffects().stream()
                .flatMap(e -> e.definition().preventionSpecs().stream())
                .filter(s -> s.grantId().startsWith("200269:prevent_"))
                .toList();
        assertThat(specs).hasSize(2);
        assertThat(specs).allMatch(s -> s.matches(normal4) && !s.matches(agg2));
        chaundCombat.enterEndOfCombat();
        t.finishCombat();

        // 200278 Claudio base cost surcharge does NOT tax in-play permanent combat abilities
        CombatView claudCombat = t.startCombatAtStep(claudioMerged, bobYoung, CombatStep.BEFORE_STRIKES, t.alice());
        Card thaCombat = t.game().cards().byId(CARD_THEFT_OF_VITAE);
        CardView inPlayPerm = t.spawnInPlayCard(t.bob(), CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), thaCombat, inPlayPerm, GameActionType.COMBAT, bobYoung, t.bob(), null, 0, 0, 0, 0)).bloodCost())
                .isZero();
        claudCombat.enterEndOfCombat();
        t.finishCombat();

        // 200284 Cock Robin: Break the Bonds played at [obf] does NOT unlock Cock Robin ([LSJ 20011204-3])
        cockRobin.set(Attributes.SECT, Sect.ANARCH);
        cockRobin.set(Attributes.LOCKED, false);
        String btbId = breakTheBonds.card().gameActionIds().getFirst();
        t.playAction(t.alice(), btbId, cockRobin, breakTheBonds,
                Arg.of(Attributes.EFFECT_DISCIPLINES, "obf"));
        assertThat(ActionModifier.actionCardRequiresDiscipline(t.game(), t.currentAction(), Disciplines.ANIMALISM))
                .isFalse();
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentGameAction().isPresent()) {
            t.provideArg(t.alice(), Attributes.TARGET_MINION, bobYoung);
        }
        assertThat(cockRobin.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 200288 Conrad Adoula: reaction surcharge inactive in torpor and ignores non-REACTION / in-play cards ([PIB 20150924-2])
        Card deflection = t.game().cards().byId(CARD_DEFLECTION);
        t.declareBleed(t.alice(), conrad);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), deflection, null, GameActionType.REACTION, bobYoung, t.bob(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(2);
        // Combo card played as non-REACTION is NOT taxed
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), deflection, null, GameActionType.MODIFIER, bobYoung, t.bob(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        conrad.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), deflection, null, GameActionType.REACTION, bobYoung, t.bob(), null, 1, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void p1AndP2FixesGermaineAdvVladimirZaroffCrusherAndUntestedCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView germaineAdv = t.spawnVampire(t.alice(), "200293", 8);
        CardView vladimir = t.spawnVampire(t.alice(), "200296", 9);
        CardView zaroff = t.spawnVampire(t.alice(), "200297", 4);
        CardView zaroffEquip = t.attachInPlayCard(t.alice(), zaroff, CARD_MAGNUM);
        CardView crusher = t.spawnVampire(t.alice(), "200304", 9);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 200293 Count Germaine ADV: [MERGED] becomes Anarch, but explicit later sect change wins
        germaineAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), germaineAdv)).isTrue();
        germaineAdv.set(Attributes.SECT, Sect.SABBAT);
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), germaineAdv)).isTrue();

        // 200296 Count Vladimir Rustovitch: VLADIMIR_EXTRA_DRAW_READY expires at COMBAT_END
        CombatView vladCombat = t.startCombatAtStep(vladimir, bobVamp, CombatStep.BEFORE_STRIKES, t.alice());
        vladimir.set(Attributes.VLADIMIR_EXTRA_DRAW_READY, true);
        assertThat(isProvidedUsable(t, vladimir, "200296:extra_draw", t.alice())).isTrue();
        vladCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(vladimir.optionalBoolean(Attributes.VLADIMIR_EXTRA_DRAW_READY, false)).isFalse();
        assertThat(isProvidedUsable(t, vladimir, "200296:extra_draw", t.alice())).isFalse();

        // 200297 Count Zaroff: cancels blood hunt & moves to UNCONTROLLED KEEPING attached cards (not burning them!)
        StandardMinionLifecycleActions.startBloodHuntReferendum(t.game(), zaroff, t.alice().id());
        t.advanceReferendumTo(ReferendumState.POLLING);
        int alicePoolBefore = t.alice().pool();
        assertThat(isProvidedUsable(t, zaroff, "200297:cancel_blood_hunt", t.alice())).isTrue();
        t.playAction(t.alice(), "200297:cancel_blood_hunt", t.alice(), zaroff);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(zaroff.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(zaroffEquip.region()).isNotEqualTo(Region.ASH_HEAP);
        assertThat(zaroff.attachedViews()).anyMatch(v -> v.id().equals(zaroffEquip.id()));
        assertThat(t.game().view().currentReferendum()).isEmpty();

        // 200304 Crusher: dodge strike pays 1 blood via variableBloodCost
        CombatView crushCombat = t.startCombatAtStep(crusher, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        int crusherBlood = crusher.blood();
        t.playAction(t.alice(), "200304:dodge", crusher, crusher);
        assertThat(crusher.blood()).isEqualTo(crusherBlood - 1);
        assertThat(crushCombat.legalStrikeCandidates(crusher.id()))
                .anyMatch(sc -> sc.kind() == StrikeKind.DODGE);
        crushCombat.enterEndOfCombat();
        t.finishCombat();

        // UNTESTED_ONLY non-vanilla Shard 4 cards: verify stats, traits, titles, paths
        CardView calebos = t.spawnVampire(t.alice(), "200234", 8);
        CardView claudia = t.spawnVampire(t.alice(), "200277", 2);
        CardView colonel = t.spawnVampire(t.alice(), "200287", 5);
        CardView chrysanthemum = t.spawnVampire(t.alice(), "201542", 5);
        CardView cocoThorn = t.spawnVampire(t.alice(), "201743", 4);
        CardView corine = t.spawnVampire(t.alice(), "200290", 6);
        CardView cyanSin = t.spawnVampire(t.alice(), "201746", 2);
        t.game().reconcile();

        assertThat(calebos.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(calebos.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BISHOP);
        assertThat(CardRequirements.isBlackHand().test(t.game(), claudia)).isTrue();
        assertThat(CardRequirements.isBlackHand().test(t.game(), colonel)).isTrue();
        assertThat(chrysanthemum.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);
        assertThat(cocoThorn.card().get(Card.PATH)).isEqualTo("Cathari");
        assertThat(corine.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(cyanSin.card().get(Card.PATH)).isEqualTo("Cathari");
    }
}
