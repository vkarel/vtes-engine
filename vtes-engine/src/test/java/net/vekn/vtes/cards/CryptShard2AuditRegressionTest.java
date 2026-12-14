package net.vekn.vtes.cards;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite verifying all systemic, P0, stub, P1, P2, and coverage fixes from
 * the Crypt Shard 2 ({@code CryptCardsAmToAz}) 8-point audit.
 */
class CryptShard2AuditRegressionTest {

    private static final String CARD_BLOOD_DOLL = "100199";         // Master
    private static final String CARD_ANCILLA_EMP = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_KRC = "101056";                // Kine Resources Contested (Political Action)
    private static final String CARD_RUTORS_HAND = "101664";        // Rutor's Hand ([tha] action)
    private static final String CARD_THEFT_OF_VITAE = "101966";     // Theft of Vitae ([tha] combat)
    private static final String CARD_MIRROR_WALK = "101223";        // Mirror Walk ([tha] action modifier)
    private static final String CARD_DRAIN_ESSENCE = "100582";      // Drain Essence ([tha] steal blood strike)
    private static final String CARD_THE_EMBRACE = "100633";        // The Embrace (2 blood, putsVampireInPlay)
    private static final String CARD_AGGRESSIVE_CORPSE = "102286";  // Hecata Zombie ally (3 life)
    private static final String CARD_ZOMBIE_RETAINER = "102210";    // Giovanni Zombie retainer (2 life)
    private static final String CARD_NEPHANDUS = "101272";          // Tremere antitribu Mage ally (str 0, bleed 0)
    private static final String CARD_TASHA_MORGAN = "101943";       // Retainer
    private static final String CARD_WEREWOLF_PACK = "102174";      // Gangrel Werewolf ally
    private static final String CARD_BARRENS = "100135";            // The Barrens (Location)
    private static final String CARD_ARCANE_LIB = "100081";         // Arcane Library (Location)
    private static final String CARD_HUNTING_GROUND = "100008";     // Academic Hunting Ground (Location)

    private static final String VAMP_VANILLA_CAP4 = "200002";       // Aaron Bathurst (cap 4)
    private static final String VAMP_VANILLA_CAP2 = "200003";       // Aaron Duggan (cap 2)
    private static final String VAMP_PRISCUS = "200220";            // Bronwen (Sabbat Priscus, cap 10)
    private static final String VAMP_BB_G2 = "200170";              // Barry (Blood Brother, G2)
    private static final String VAMP_TREMERE = "200148";            // Astrid Thomas (Tremere Primogen)
    private static final String VAMP_TREMERE_OTHER = "200128";      // Ardan Lane (Tremere Primogen)
    private static final String VAMP_TREMERE_ANTI = "200116";       // Antonio d'Erlette (Tremere antitribu)
    private static final String VAMP_PRINCE_DC = "200138";          // Armin Brenner (Archbishop of Washington, D.C.)

    private static boolean isProvidedUsable(CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void shard2SelfAbilityReachabilityInvariantAndUntestedNonVanillaStats() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView amaravati = t.spawnVampire(t.alice(), "200065", 8);
        CardView ankou = t.spawnVampire(t.alice(), "200101", 10);
        CardView anton = t.spawnVampire(t.alice(), "200114", 9);
        CardView arcadian = t.spawnVampire(t.alice(), "200127", 8);
        CardView anna = t.spawnVampire(t.alice(), "200102", 6);
        CardView arishat = t.spawnVampire(t.alice(), "200136", 6);
        CardView amavi = t.spawnVampire(t.alice(), "200066", 8);
        CardView ambroginoBase = t.spawnVampire(t.alice(), "200068", 9);
        CardView bystander = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        t.game().reconcile();

        // Every vampire's self-only ability MUST be assigned to itself and NEVER leaked to other vampires
        assertThat(amaravati.gameActions()).extracting(GameActionDefinition::id).contains("200065:banu_votes");
        assertThat(ankou.gameActions()).extracting(GameActionDefinition::id).contains("200101:burn_hunter");
        assertThat(anton.gameActions()).extracting(GameActionDefinition::id).contains("200114:round1_maneuver");
        assertThat(arcadian.gameActions()).extracting(GameActionDefinition::id).contains("200127:special_bleed");
        assertThat(anna.gameActions()).extracting(GameActionDefinition::id).contains("200102:move_blood");
        assertThat(arishat.gameActions()).extracting(GameActionDefinition::id).contains("200136:force_abstain");

        assertThat(bystander.gameActions())
                .extracting(GameActionDefinition::id)
                .doesNotContain("200065:banu_votes", "200101:burn_hunter", "200114:round1_maneuver",
                        "200127:special_bleed", "200102:move_blood", "200136:force_abstain");

        // Untested non-vanilla stats: Amavi (+1 bleed) and Ambrogino base (VOTES_1 + +1 bleed)
        assertThat(amavi.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(ambroginoBase.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(ambroginoBase.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.VOTES_1);
    }

    @Test
    void amaravatiTorporAutoPassOncePerRefAndArishatForceAbstainStub() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView amaravati = t.spawnTorporVampire(t.alice(), "200065", 6);
        CardView arishat = t.spawnTorporVampire(t.alice(), "200136", 4);
        CardView banuReady = t.spawnVampire(t.alice(), "200108", 8); // Antara (Banu Haqim)
        CardView bobPriscus = t.spawnVampire(t.bob(), VAMP_PRISCUS, 10);
        CardView caller = t.spawnVampire(t.alice(), VAMP_TREMERE, 7);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), caller, ancilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();

        // Amaravati (200065) usable from torpor, once per referendum
        GameActionDefinition amarDef = t.game().gameActionDefinitions().byId("200065:banu_votes");
        assertThat(amarDef.isUsable(t.game(), amaravati, amaravati)).isTrue();
        t.playAction(t.alice(), "200065:banu_votes", amaravati, amaravati);
        assertThat(amaravati.blood()).isEqualTo(4);
        assertThat(ref.availableVotesForMinion(banuReady)).isEqualTo(1);
        assertThat(amarDef.isUsable(t.game(), amaravati, amaravati)).isFalse();

        // Bob's Priscus casts a ballot AGAINST; Arishat (200136) in torpor burns 1 blood to force abstain & cancel it
        t.passReferendumImpulse(t.alice());
        t.playAction(t.bob(), StandardGameActions.CAST_BALLOT, bobPriscus, null,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.AGAINST.name()));
        assertThat(ref.castBallots()).hasSize(1);
        GameActionDefinition arishatDef = t.game().gameActionDefinitions().byId("200136:force_abstain");
        assertThat(arishatDef.isUsable(t.game(), arishat, arishat)).isTrue();
        t.playAction(t.alice(), "200136:force_abstain", arishat, arishat,
                Arg.of(Attributes.TARGET_MINION, bobPriscus));
        assertThat(arishat.blood()).isEqualTo(3);
        assertThat(ref.isMinionAbstaining(bobPriscus.id())).isTrue();
        assertThat(ref.castBallots()).isEmpty();
        assertThat(arishatDef.isUsable(t.game(), arishat, arishat)).isFalse();

        // Auto-passing referendum forbids both Amaravati and Arishat
        ref.set(Attributes.AUTO_PASSED, true);
        amaravati.set("usedReferendum:200065:banu_votes", (String) null);
        arishat.set("usedReferendum:200136:force_abstain", (String) null);
        assertThat(amarDef.isUsable(t.game(), amaravati, amaravati)).isFalse();
        assertThat(arishatDef.isUsable(t.game(), arishat, arishat)).isFalse();
    }

    @Test
    void anarchConvertEnterPlayPreContestAndWindowExpiry() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView existingConvert = t.spawnVampire(t.bob(), "200076", 1);
        existingConvert.set(CryptCardsAmToAz.ANARCH_CONVERT_ENTER_PLAY_PENDING, (String) null);
        CardView incomingConvert = t.spawnUncontrolled(t.alice(), "200076", 1);
        CardView keepConvert = t.spawnUncontrolled(t.alice(), "200076", 1);
        CardView target = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP4, 4);
        CardView cryptCard = t.spawnCryptCard(t.alice(), VAMP_VANILLA_CAP2);
        t.game().reconcile();

        // [LSJ 20080526]: Entering play while another Anarch Convert is in play does NOT immediately contest
        incomingConvert.moveTo(Region.READY);
        t.game().checkContest(incomingConvert);
        t.game().reconcile();
        assertThat(incomingConvert.isContested()).isFalse();
        assertThat(existingConvert.isContested()).isFalse();
        assertThat(isProvidedUsable(t, incomingConvert, "200076:convert", t.alice())).isTrue();

        t.playAction(t.alice(), "200076:convert", t.alice(), incomingConvert,
                Arg.of(Attributes.TARGET_MINION, target),
                Arg.of(Attributes.OPTION, "CRYPT"));
        assertThat(target.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(cryptCard.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(incomingConvert.region()).isEqualTo(Region.REMOVED);
        assertThat(existingConvert.isContested()).isFalse();

        // Declining via keep_in_play closes removal window and immediately initiates contest
        keepConvert.moveTo(Region.READY);
        t.game().reconcile();
        t.playAction(t.alice(), "200076:keep_in_play", t.alice(), keepConvert);
        assertThat(isProvidedUsable(t, keepConvert, "200076:convert", t.alice())).isFalse();
        assertThat(keepConvert.isAnyContested()).isTrue();
    }

    @Test
    void andrewStuartOnlyTriggersOnOwnHandPlayedThaCards() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView andrew = t.spawnVampire(t.alice(), "200086", 5);
        CardView otherTha = t.spawnVampire(t.alice(), VAMP_TREMERE_OTHER, 8);
        CardView rutor1 = t.spawnHandCard(t.alice(), CARD_RUTORS_HAND);
        CardView rutor2 = t.spawnHandCard(t.alice(), CARD_RUTORS_HAND);
        CardView aliceTopTha = t.spawnLibraryCard(t.alice(), CARD_THEFT_OF_VITAE);
        CardView bobTopNonTha = t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        }
        t.game().reconcile();
        assertThat(aliceTopTha.region()).isEqualTo(Region.LIBRARY);
        assertThat(bobTopNonTha.region()).isEqualTo(Region.LIBRARY);

        // Another vampire playing Rutor's Hand [tha] MUST NOT trigger Andrew Stuart
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), otherTha, rutor1);
        assertThat(andrew.blood()).isEqualTo(5);
        assertThat(andrew.optionalString(CryptCardsAmToAz.ANDREW_LAST_REVEALED_CARD)).isEmpty();
        t.resolveCurrentActionUnblocked();

        // Andrew Stuart himself playing Rutor's Hand [tha] from hand reveals Alice's top library card ([tha]) -> cancels & burns 1 blood
        t.spawnLibraryCard(t.alice(), CARD_THEFT_OF_VITAE).set(Attributes.INDEX, 0);
        t.alice().reconcile();
        t.playFirstUsableAction(t.alice(), andrew, rutor2);
        assertThat(andrew.optionalString(CryptCardsAmToAz.ANDREW_LAST_REVEALED_CARD)).contains(CARD_THEFT_OF_VITAE);
        assertThat(andrew.blood()).isEqualTo(4);
        assertThat(t.game().view().currentAction()).isEmpty();
    }

    @Test
    void angelicaAllAtOnceMultiDiscardReplacementAndAnnabelleAnnazirOncePerTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bobActor = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        CardView angelica = t.spawnVampire(t.alice(), "200092", 10);
        CardView annabelle = t.spawnVampire(t.alice(), "200103", 9);
        CardView annazir = t.spawnVampire(t.alice(), "200104", 9);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView m1 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        CardView m2 = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.alice(), CARD_KRC);
        }
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_KRC);
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_KRC);
        t.game().reconcile();

        // Angelica (200092): discards 2 Master cards at once for +2 intercept even when stealth == 1 [LSJ 20010111], replaces both, once per action
        t.enterMinionPhase(t.bob());
        ActionView bleed = t.declareBleed(t.bob(), bobActor);
        bleed.set(Attributes.STEALTH, 1);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.alice());
        t.declareBlock(t.alice(), angelica);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "200092:discard_master_intercept", t.alice(), angelica,
                Arg.of(Attributes.TARGET_CARD, m1.id() + "," + m2.id()));
        assertThat(bleed.intercept()).isEqualTo(2);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(lib2.region()).isEqualTo(Region.HAND);
        assertThat(bleed.impulsePlayerId()).contains(t.bob().id());
        assertThat(isProvidedUsable(t, angelica, "200092:discard_master_intercept", t.alice())).isFalse();
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Annabelle G3 (200103): unlocks herself on resolution, MUST NOT repeat in same turn (no infinite loop)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200103:toreador_bleed", annabelle, annabelle);
        t.resolveCurrentActionUnblocked();
        assertThat(annabelle.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("200103:toreador_bleed")
                .isUsable(t.game(), annabelle, annabelle)).isFalse();

        // Annazir (200104): [ANK 20220615] cannot perform his ability twice in the same turn
        t.playAction(t.alice(), "200104:burn_loc_or_steal_equip", annazir, annazir,
                Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIB);
        annazir.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("200104:burn_loc_or_steal_equip")
                .isUsable(t.game(), annazir, annazir)).isFalse();
    }

    @Test
    void angeloWildcardCircleAndRetainerProhibitionAndOncePerTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angelo = t.spawnVampire(t.alice(), "200094", 7);
        CardView barryG2 = t.spawnVampire(t.alice(), VAMP_BB_G2, 5);
        CardView retainer = t.spawnHandCard(t.alice(), CARD_TASHA_MORGAN);
        CardView bobLoc1 = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView bobLoc2 = t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIB);
        t.game().reconcile();

        // Wildcard circle helper treats Angelo (G3) as same circle as Barry (G2) for Sanguinus cards
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(angelo, barryG2)).isTrue();
        assertThat(ActionModifier.sameBloodBrotherCircleForSanguinus(barryG2, angelo)).isTrue();

        // Retainer prohibition rejects BEFORE announcement
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(retainer, angelo)).isEmpty();

        // Burn location is once per turn (Rule 6.2.1)
        t.playAction(t.alice(), "200094:burn_location", angelo, angelo,
                Arg.of(Attributes.TARGET_CARD, bobLoc1));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc1.region()).isEqualTo(Region.ASH_HEAP);
        angelo.set(Attributes.LOCKED, false);
        assertThat(bobLoc2.isInPlay()).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("200094:burn_location")
                .isUsable(t.game(), angelo, angelo)).isFalse();
    }

    @Test
    void annaSuljicAndAshurUballitStubImplementations() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anna = t.spawnVampire(t.alice(), "200102", 6);
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_VANILLA_CAP4, 1);
        CardView ashur = t.spawnVampire(t.alice(), "201741", 10);
        CardView ambrogino = t.spawnVampire(t.alice(), "200068", 9);
        CardView corpse1 = t.spawnHandCard(t.alice(), CARD_AGGRESSIVE_CORPSE);
        CardView zombieRet = t.spawnHandCard(t.alice(), CARD_ZOMBIE_RETAINER);
        CardView corpse2 = t.spawnHandCard(t.alice(), CARD_AGGRESSIVE_CORPSE);
        for (int i = 0; i < 4; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        t.spawnLibraryCard(t.alice(), CARD_KRC);
        t.spawnLibraryCard(t.alice(), CARD_MIRROR_WALK);
        t.spawnLibraryCard(t.alice(), CARD_THE_EMBRACE);
        t.game().reconcile();

        // Anna (200102): unlock phase peeks top 3 privately without leaking to public ActionLogView
        t.enterPhase(t.alice(), Phase.UNLOCK);
        Set<UUID> logsBefore = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(View::id)
                .collect(Collectors.toSet());
        t.playAction(t.alice(), "200102:unlock_peek_top3", t.alice(), anna);
        assertThat(anna.optionalString(CryptCardsAmToAz.ANNA_PEEKED_TOP3)).isPresent();
        assertThat(anna.optionalString(CryptCardsAmToAz.ANNA_PEEKED_TOP3).orElse(""))
                .contains("Kine Resources Contested");
        boolean leaked = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .filter(v -> !logsBefore.contains(v.id()))
                .map(ActionLogView.class::cast)
                .anyMatch(l -> l.detail().orElse("").contains("Kine Resources Contested"));
        assertThat(leaked).isFalse();

        // Anna (200102): +1 stealth action moves 2 blood from bank to any vampire (including torpor), once per turn
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200102:move_blood", anna, anna,
                Arg.of(Attributes.TARGET_MINION, torporVamp));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(torporVamp.blood()).isEqualTo(3);
        anna.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("200102:move_blood")
                .isUsable(t.game(), anna, anna)).isFalse();

        // Ashur-uballit (201741): ready aura grants +1 starting life to Zombie allies (3 -> 4) & retainers (2 -> 3)
        t.playFirstUsableAction(t.alice(), ashur, corpse1);
        t.resolveCurrentActionUnblocked();
        assertThat(corpse1.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        t.playFirstUsableAction(t.alice(), ambrogino, zombieRet);
        t.resolveCurrentActionUnblocked();
        assertThat(zombieRet.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);

        // When Ashur-uballit is in torpor, no starting-life bonus applies
        ashur.moveTo(Region.TORPOR);
        CardView hecata2 = t.spawnVampire(t.alice(), "201741", 10);
        hecata2.set(Attributes.CARD_ID, "200068"); // Giovanni/Hecata? No, let's check corpse2 with a fresh Hecata:
        hecata2.moveTo(Region.REMOVED);
        CardView otherHecata = t.spawnVampire(t.alice(), "201733", 8); // wait: test helper directly for torpor Ashur
        assertThat(otherHecata.isInPlay()).isTrue();
        assertThat(net.vekn.vtes.effects.standard.StandardCardFollowUpActions
                .ashurUballitZombieStartingLifeBonus(t.game(), t.alice().id(), corpse2.card())).isZero();
    }

    @Test
    void arikaInteractiveUnlockSnapshotAndAshHarrisonOncePerRoundViaLegalCandidates() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView arika = t.spawnVampire(t.alice(), "200135", 11);
        CardView ash = t.spawnVampire(t.alice(), "200146", 7);
        CardView bobOpp = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        CardView bobLoc1 = t.spawnInPlayCard(t.bob(), CARD_BARRENS);
        CardView bobLoc2 = t.spawnInPlayCard(t.bob(), CARD_ARCANE_LIB);
        t.game().reconcile();

        // Arika (200135): snapshots locations at start of prey's unlock phase; new location added mid-unlock is unaffected [ANK 20250121]
        t.advanceToNextUnlock(t.bob());
        CardView bobLocLate = t.spawnInPlayCard(t.bob(), CARD_HUNTING_GROUND);
        t.game().reconcile();
        GameActionDefinition arikaTaxDef = t.game().gameActionDefinitions().byId("200135:resolve_location_tax");
        assertThat(arikaTaxDef.isMandatory(t.game(), t.bob())).isTrue();

        int bobPoolBefore = t.bob().pool();
        t.playAction(t.bob(), "200135:resolve_location_tax", t.bob(), arika,
                Arg.of(Attributes.TARGET_CARD, bobLoc1),
                Arg.of(CryptCardHelpers.ARIKA_CHOICE_ARG, "PAY_POOL"));
        t.playAction(t.bob(), "200135:resolve_location_tax", t.bob(), arika,
                Arg.of(Attributes.TARGET_CARD, bobLoc2),
                Arg.of(CryptCardHelpers.ARIKA_CHOICE_ARG, "BURN_LOCATION"));
        assertThat(arikaTaxDef.isMandatory(t.game(), t.bob())).isFalse();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(bobLoc1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bobLoc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLocLate.region()).isEqualTo(Region.IN_PLAY);

        // Ash Harrison (200146): declaring strike via legalStrikeCandidates ("200146:combat") enforces once-per-round
        CombatView combat = t.startCombatAtStep(ash, bobOpp, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.setRange(CombatRange.LONG);
        assertThat(combat.legalStrikeCandidates(ash.id()))
                .anyMatch(c -> "200146:combat".equals(c.strikeDefinitionId()));
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, ash, "200146:combat");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(ash.isUsedInCombatRound("200146:combat")).isTrue();
        assertThat(combat.legalStrikeCandidates(ash.id()))
                .noneMatch(c -> "200146:combat".equals(c.strikeDefinitionId()));
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void arminBrennerCityAndOustTimingAndArenAstridBallotHandling() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView armin = t.spawnVampire(t.alice(), VAMP_PRINCE_DC, 10);
        CardView aren = t.spawnVampire(t.alice(), "200130", 7);
        CardView astrid = t.spawnVampire(t.alice(), VAMP_TREMERE, 7);
        CardView bobTremere = t.spawnVampire(t.bob(), VAMP_TREMERE_OTHER, 8);
        CardView bobPriscus = t.spawnVampire(t.bob(), VAMP_PRISCUS, 10);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        CardView ancilla2 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Armin Brenner (200138): city is "Washington, D.C." and contests another Washington, D.C. city title
        assertThat(armin.card().get(Card.CITY)).isEqualTo("Washington, D.C.");
        CardView rivalDcPrince = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        rivalDcPrince.set(Attributes.TITLE, Title.PRINCE);
        rivalDcPrince.set(Attributes.CITY, "Washington, D.C.");
        t.game().checkTitleContest(rivalDcPrince);
        assertThat(armin.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        // Clear rival so Armin has his uncontested title for the referendum below
        rivalDcPrince.moveTo(Region.REMOVED);
        armin.set(Attributes.CONTESTED_TITLE, false);

        // Aren (200130): Priscus casting a BALLOT against Aren's referendum burns 1 blood
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), aren, ancilla2);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        int priscusBloodBefore = bobPriscus.blood();
        t.passReferendumImpulse(t.alice());
        t.playAction(t.bob(), StandardGameActions.CAST_BALLOT, bobPriscus, null,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.AGAINST.name()));
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.currentReferendum().impulsePlayerId().orElseThrow();
            t.passReferendumImpulse(t.player(imp));
        }
        assertThat(bobPriscus.blood()).isEqualTo(priscusBloodBefore - 1);

        // Astrid Thomas (200148): casting a Priscus ballot (even with 0 votes) aligns Tremere votes with Astrid
        t.enterMinionPhase(t.alice());
        aren.set(Attributes.LOCKED, false);
        CardView ancilla3 = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();
        t.playFirstUsableAction(t.alice(), aren, ancilla3);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView astridRef = t.currentReferendum();
        astrid.set(Attributes.TITLE, Title.PRISCUS);
        t.playAction(t.alice(), StandardGameActions.CAST_BALLOT, astrid, null,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobTremere, VoteSide.AGAINST, 1);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        assertThat(astridRef.effectiveVotesFor()).isGreaterThanOrEqualTo(1);
        assertThat(astridRef.effectiveVotesAgainst()).isZero();
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.currentReferendum().impulsePlayerId().orElseThrow();
            t.passReferendumImpulse(t.player(imp));
        }

        // Armin Brenner (200138) [LSJ 20090115-2]: if passing referendum drops controller to 0 pool, oust happens BEFORE +1 pool
        t.alice().set(Attributes.POOL, 1);
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), armin, ancilla);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(t.alice(), armin, VoteSide.FOR, 2);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.currentReferendum().impulsePlayerId().orElseThrow();
            t.passReferendumImpulse(t.player(imp));
        }
        assertThat(t.alice().isOusted()).isTrue();
    }

    @Test
    void p1AndP2FixesAcrossShard2() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView moncada = t.spawnVampire(t.alice(), "200070", 10);
        CardView amisa = t.spawnVampire(t.alice(), "200074", 8);
        CardView ameliaBrt = t.spawnVampire(t.alice(), "200072", 7);
        CardView bobImbued = t.spawnVampire(t.bob(), "200102", 1);
        bobImbued.set(Attributes.LIFE, 1);
        CardView andre = t.spawnVampire(t.alice(), "200080", 3);
        CardView angelaP = t.spawnTorporVampire(t.alice(), "200091", 5);
        CardView antonioE = t.spawnVampire(t.alice(), "200116", 5);
        CardView anu = t.spawnVampire(t.alice(), "200119", 7);
        CardView appBase = t.spawnVampire(t.alice(), "200125", 10);
        CardView appAdv = t.spawnUncontrolled(t.alice(), "200126", 10);
        CardView ardan = t.spawnVampire(t.alice(), "200128", 8);
        CardView art = t.spawnVampire(t.alice(), "200142", 10);
        CardView werewolfPack = t.spawnAlly(t.alice(), CARD_WEREWOLF_PACK, 3);
        CardView ayelea = t.spawnVampire(t.alice(), "200152", 10);
        CardView bobTremAnti = t.spawnVampire(t.bob(), VAMP_TREMERE_ANTI, 5);
        CardView azaneal = t.spawnVampire(t.alice(), "200154", 1);
        CardView embrace = t.spawnHandCard(t.alice(), CARD_THE_EMBRACE);
        CardView drainEssence = t.spawnHandCard(t.alice(), CARD_DRAIN_ESSENCE);
        CardView nephandus = t.spawnLibraryCard(t.alice(), CARD_NEPHANDUS);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Monçada (200070) [LSJ 20030214-2]: own-controller action targeting Monçada is undirected and costs 0 extra pool
        t.enterMinionPhase(t.alice());
        int alicePool = t.alice().pool();
        t.playAction(t.alice(), "200074:lock_cap8", amisa, amisa, Arg.of(Attributes.TARGET_MINION, moncada));
        assertThat(t.currentAction().isDirected()).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(alicePool);

        // Amelia BRT (200072): 0-life Imbued moves to Region.INCAPACITATED (not ASH_HEAP)
        CombatView ameliaCombat = t.startStandaloneCombat(ameliaBrt, bobImbued);
        ameliaCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);

        // Andre LeRoux (200080) [PIB 20150612]: unusable after Spying Mission diverts bleed
        ActionView divertedBleed = t.declareBleed(t.alice(), antonioE);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        divertedBleed.set(Attributes.SPYING_MISSION_DIVERTED, true);
        assertThat(isProvidedUsable(t, andre, "200080:bleed_boost", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Anu Diptinatpa (200119) [ANK 20231124]: rejected during POST_ACTION
        t.declareBleed(t.alice(), art);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.currentAction().enterPostAction();
        assertThat(isProvidedUsable(t, anu, "200119:bleed_boost", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // Angela Preston (200091) [LSJ 20011022]: usable while unlocked in torpor during influence phase
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        angelaP.set(Attributes.LOCKED, false);
        antonioE.set(Attributes.LOCKED, true);
        assertThat(isProvidedUsable(t, angelaP, "200091:influence_unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "200091:influence_unlock", t.alice(), angelaP,
                Arg.of(Attributes.TARGET_MINION, antonioE));
        assertThat(antonioE.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Antonio d'Erlette (200116): Mage ally stats initialized (Nephandus str 0, bleed 1) & clean library reconcile
        t.alice().set(Attributes.TRANSFERS, 4);
        t.playAction(t.alice(), "200116:search_mage_ally", t.alice(), antonioE,
                Arg.of(Attributes.TARGET_CARD, nephandus));
        assertThat(nephandus.region()).isEqualTo(Region.READY);
        assertThat(nephandus.optionalInteger(Attributes.STRENGTH, -1)).isZero();
        assertThat(nephandus.optionalInteger(Attributes.BLEED_AMOUNT, -1)).isEqualTo(1);
        assertThat(t.alice().library()).doesNotContain(nephandus);

        // Appolonius (200125 + 200126): merged vampire retains base card's optional press in combat
        StandardGameActions.performVampireMerge(t.game(), appBase, appAdv);
        t.game().reconcile();
        CombatView appCombat = t.startStandaloneCombat(appBase, bobTremAnti);
        assertThat(appCombat.attachedEffects())
                .anyMatch(e -> "200125:combat".equals(e.definition().id()));
        appCombat.enterEndOfCombat();
        t.finishCombat();

        // Ardan Lane (200128): steals +1 extra blood with Drain Essence (100582)
        t.enterMinionPhase(t.alice());
        CombatView ardanCombat = t.startCombatAtStep(ardan, bobTremAnti, CombatStep.CHOOSE_STRIKES, t.alice());
        ardanCombat.set(Attributes.COMBAT_ROUND, 2);
        int bobBeforeDrain = bobTremAnti.blood();
        t.playCardAction(t.alice(), drainEssence, 1, ardan);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(bobTremAnti.blood()).isEqualTo(Math.max(0, bobBeforeDrain - 5)); // [THA] 4 + Ardan 1 = 5
        ardanCombat.enterEndOfCombat();
        t.finishCombat();

        // Art Morgan (200142): unlocks Werewolf Pack (102174)
        t.enterMinionPhase(t.alice());
        werewolfPack.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "200142:unlock_werewolf", t.alice(), art,
                Arg.of(Attributes.TARGET_MINION, werewolfPack));
        assertThat(werewolfPack.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Azaneal (200154): with 1 blood, The Embrace (2 blood base, -1 blood discount) is usable via canPayBlood
        assertThat(t.usableActions(embrace, azaneal)).isNotEmpty();

        // Augustus Giovanni (200149): revives vampire burned BEFORE Augustus even entered play
        CardView doomedVamp = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP2, 2);
        doomedVamp.burn(Region.ASH_HEAP);
        t.pushAndHandle(Events.checkGameState());
        CardView augustus = t.spawnVampire(t.alice(), "200149", 10);
        t.game().reconcile();
        assertThat(t.game().gameActionDefinitions().byId("200149:revive_vampire")
                .isUsable(t.game(), augustus, augustus)).isTrue();

        // Ayelea (200152): if original controller is ousted before return, stolen vampire moves to REMOVED
        t.playAction(t.alice(), "200152:steal_tremere_anti", ayelea, ayelea,
                Arg.of(Attributes.TARGET_MINION, bobTremAnti));
        t.resolveCurrentActionUnblocked();
        t.bob().set(Attributes.OUSTED, true);
        net.vekn.vtes.effects.standard.PoliticalReferendumActions.returnEndOfTurnTemporaryControlMinions(t.game());
        net.vekn.vtes.effects.standard.PoliticalReferendumActions.returnEndOfTurnTemporaryControlMinions(t.game());
        assertThat(bobTremAnti.region()).isEqualTo(Region.REMOVED);
    }
}
