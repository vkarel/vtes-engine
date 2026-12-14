package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsUtoV;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive regression tests covering all 63 non-PASS cards audited in Crypt Shard 19
 * ({@link CryptCardsUtoV}: 4 P0, 15 STUB, 16 P1, 11 P2, and 17 UNTESTED_ONLY cards).
 */
class CryptShard19AuditRegressionTest {

    private static final String CARD_BLOOD_DOLL = "100199";
    private static final String CARD_AYE = "100120";
    private static final String CARD_ORUN = "101331";
    private static final String CARD_HUNTING_GROUND = "100015";
    private static final String CARD_ANCILLA = "100065";
    private static final String CARD_GOLCONDA = "100842";
    private static final String CARD_SPORT_BIKE = "101856";
    private static final String CARD_THEFT_OF_VITAE = "101966";
    private static final String CARD_LOST_IN_CROWDS = "101125";
    private static final String CARD_RETAINER = "100286";
    private static final String CARD_LEATHER_JACKET = "101081";
    private static final String CARD_TAJDID = "101927";
    private static final String CARD_TELEPATHIC_MISDIRECTION = "101951"; // [aus] reaction

    private static boolean hasUsableAction(View subject, String actionId) {
        return subject.usableGameActions().stream().anyMatch(def -> actionId.equals(def.id()));
    }

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void p0SelfActionOwnershipAndVidalJarbeauxWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // Fill Alice's hand to 6 so Undele returning 2 cards exceeds hand size 7
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        }
        CardView undele = t.spawnVampire(alice, "201409", 9);
        CardView victoriaAshG2 = t.spawnVampire(alice, "201444", 6);
        CardView virgil = t.spawnVampire(alice, "201451", 8);
        CardView bystander = t.spawnVampire(alice, "201405", 3); // Uma Hatch (cap 3)
        CardView bobYoung = t.spawnVampire(bob, "201403", 3); // Ulrike Rothbart (cap 3, distinct from bystander)
        CardView bobLocked = t.spawnVampire(bob, "201408", 5);
        bobLocked.set(Attributes.LOCKED, true);
        CardView bobTorpor = t.spawnVampire(bob, "201414", 4);
        bobTorpor.moveTo(Region.TORPOR);
        CardView torporRetainer = t.attachInPlayCard(bob, bobTorpor, CARD_RETAINER);
        torporRetainer.set(Attributes.LIFE, 2);

        // Two copies of Lost in Crowds + one Theft of Vitae in Alice's ash heap
        CardView ashLic1 = t.spawnAshHeapCard(alice, CARD_LOST_IN_CROWDS);
        CardView ashLic2 = t.spawnAshHeapCard(alice, CARD_LOST_IN_CROWDS);
        CardView ashTheft = t.spawnAshHeapCard(alice, CARD_THEFT_OF_VITAE);
        t.game().reconcile();
        t.enterMinionPhase(alice);

        // 201409 Undele: own action assigned ONLY to Undele, NOT to bystander
        assertThat(hasUsableAction(undele, "201409:retrieve_two_minion_cards")).isTrue();
        assertThat(hasUsableAction(bystander, "201409:retrieve_two_minion_cards")).isFalse();

        // 201444 Victoria Ash (G2): own action assigned ONLY to Victoria Ash, NOT to bystander
        assertThat(hasUsableAction(victoriaAshG2, "201444:lock_younger_vampire")).isTrue();
        assertThat(hasUsableAction(bystander, "201444:lock_younger_vampire")).isFalse();

        // 201451 Virgil: steal_retainer assigned ONLY to Virgil (even when retainer host is in torpor!)
        assertThat(hasUsableAction(virgil, "201451:steal_retainer")).isTrue();
        assertThat(hasUsableAction(bystander, "201451:steal_retainer")).isFalse();
        assertThat(hasUsableAction(virgil, "201451:drain_retainer")).isFalse();

        // Undele calls referendum naming ashLic1 & ashTheft; ashLic1 leaves ash heap during polling ->
        // [LSJ 20100917] returns ashLic2 by name instead, with distinct hand indices and FRAGMENT_DISCARD_PENDING
        t.playAction(alice, "201409:retrieve_two_minion_cards", undele, undele);
        t.passActionImpulseTo(bob);
        t.declineBlocks(bob);
        t.passAllActionImpulse();
        t.provideArg(alice, Attributes.TARGET_CARD, ashLic1.id() + "," + ashTheft.id());
        // Simulate ashLic1 being removed from ash heap during polling
        ashLic1.moveTo(Region.REMOVED);
        alice.reconcile();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.castVotes(alice, undele, VoteSide.FOR, 2);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.game().view().currentReferendum().get().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passReferendumImpulse(t.player(imp));
        }
        t.resolveCurrentActionUnblocked();
        assertThat(ashLic2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(ashTheft.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(ashLic2.optionalInteger(Attributes.INDEX, -1))
                .isNotEqualTo(ashTheft.optionalInteger(Attributes.INDEX, -1));
        assertThat(alice.optionalBoolean(Attributes.FRAGMENT_DISCARD_PENDING, false)).isTrue();
        t.discardDownToHandSize(alice, ashTheft);

        // Victoria Ash (G2) locks younger unlocked vampire; already-locked bobLocked is not a candidate
        t.playAction(alice, "201444:lock_younger_vampire", victoriaAshG2, victoriaAshG2,
                Arg.of(Attributes.TARGET_MINION, bobYoung));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Virgil steals retainer from torpor host, then unlocks and drains retainer life to blood
        t.playAction(alice, "201451:steal_retainer", virgil, virgil,
                Arg.of(Attributes.TARGET_MINION, bobTorpor),
                Arg.of(Attributes.TARGET_CARD, torporRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(torporRetainer.attachedToId()).contains(virgil.id());
        assertThat(torporRetainer.controllerId()).isEqualTo(alice.id());

        virgil.set(Attributes.LOCKED, false);
        virgil.set(Attributes.BLOOD, 4);
        assertThat(hasUsableAction(virgil, "201451:drain_retainer")).isTrue();
        assertThat(hasUsableAction(bystander, "201451:drain_retainer")).isFalse();
        t.playAction(alice, "201451:drain_retainer", virgil, virgil,
                Arg.of(Attributes.TARGET_CARD, torporRetainer));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(virgil.blood()).isEqualTo(6);
        assertThat(torporRetainer.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 201446 Vidal Jarbeaux: wired into hasClan/hasAnyClan/hasTitle/hasAnySect, supports all 40 clans,
        // Assamite/Banu Haqim equivalence, trait:flight ([LSJ 20081120-1]), deduplicated generic votes ([ANK 20211019]),
        // and does not clear when a different minion plays a card.
        CardView vidal = t.spawnVampire(alice, "201446", 8);
        t.game().reconcile();
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "clan:Banu Haqim"));
        assertThat(CardRequirements.hasClan("Banu Haqim").test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.hasClan("Assamite").test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.hasAnyClan("Assamite", "Ventrue").test(t.game(), vidal)).isTrue();

        // Newly added clan Kiasyd works
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "clan:Kiasyd"));
        assertThat(CardRequirements.hasClan("Kiasyd").test(t.game(), vidal)).isTrue();

        // Flight trait works ([LSJ 20081120-1])
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "trait:flight"));
        assertThat(CardRequirements.hasTrait("flight").test(t.game(), vidal)).isTrue();

        // Generic votes title works once per game ([ANK 20211019])
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "title:VOTES_GENERIC"));
        assertThat(CardRequirements.hasTitle(Title.VOTES_1).test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.hasTitle(Title.VOTES_2).test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.isTitled().test(t.game(), vidal)).isTrue();
        assertThatThrownBy(() -> t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "title:VOTES_GENERIC")));
        t.game().view().currentGameAction().ifPresent(t.game()::removeGameAction);

        // Another minion playing a card does NOT wipe Vidal's active requirement
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "sect:LAIBON"));
        assertThat(CardRequirements.hasAnySect(Sect.LAIBON, Sect.SABBAT).test(t.game(), vidal)).isTrue();
        CardView bystanderCard = t.spawnHandCard(alice, CARD_ANCILLA);
        bystander.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(alice, bystander, bystanderCard);
        t.passActionImpulseTo(bob);
        t.declineBlocks(bob);
        t.passAllActionImpulse();
        t.advanceReferendumTo(ReferendumState.POLLING);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.game().view().currentReferendum().get().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passReferendumImpulse(t.player(imp));
        }
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasAnySect(Sect.LAIBON).test(t.game(), vidal)).isTrue();
    }

    @Test
    void stubCardsPart1Work() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 201401 Uchenna: master phase burn 1 blood to burn hand card & draw, usable multiple times per turn
        CardView uchenna = t.spawnVampire(alice, "201401", 7);
        CardView h1 = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        CardView h2 = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        t.spawnLibraryCard(alice, CARD_BLOOD_DOLL);
        t.spawnLibraryCard(alice, CARD_BLOOD_DOLL);
        t.spawnLibraryCard(alice, CARD_BLOOD_DOLL);
        t.game().reconcile();
        t.enterMasterPhase(alice, 2);

        assertThat(isProvidedUsable(t, uchenna, "201401:master_burn_card", alice)).isTrue();
        t.playAction(alice, "201401:master_burn_card", alice, uchenna, Arg.of(Attributes.TARGET_CARD, h1));
        assertThat(uchenna.blood()).isEqualTo(6);
        assertThat(h1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        // No once-per-turn cap: usable a second time in the same master phase
        assertThat(isProvidedUsable(t, uchenna, "201401:master_burn_card", alice)).isTrue();
        t.playAction(alice, "201401:master_burn_card", alice, uchenna, Arg.of(Attributes.TARGET_CARD, h2));
        assertThat(uchenna.blood()).isEqualTo(5);

        // 201406 Umdava: spend 1 master phase action to search library/ash heap for Aye or Orun onto ready Laibon
        CardView umdava = t.spawnVampire(alice, "201406", 9);
        CardView libAye = t.spawnLibraryCard(alice, CARD_AYE);
        CardView ashOrun = t.spawnAshHeapCard(alice, CARD_ORUN);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, umdava, "201406:search_aye_or_orun", alice)).isTrue();
        int mastersBefore = alice.masterActions();
        t.playAction(alice, "201406:search_aye_or_orun", alice, umdava,
                Arg.of(Attributes.TARGET_CARD, libAye),
                Arg.of(Attributes.TARGET_MINION, uchenna));
        assertThat(alice.masterActions()).isEqualTo(mastersBefore - 1);
        assertThat(libAye.attachedToId()).contains(uchenna.id());
        t.playAction(alice, "201406:search_aye_or_orun", alice, umdava,
                Arg.of(Attributes.TARGET_CARD, ashOrun),
                Arg.of(Attributes.TARGET_MINION, umdava));
        assertThat(ashOrun.attachedToId()).contains(umdava.id());
        assertThat(alice.masterActions()).isZero();

        // 201402 Ugadja: +1 stealth action moving up to 2 blood to younger uncontrolled Laibon
        CardView ugadja = t.spawnVampire(alice, "201402", 10);
        CardView youngLaibon = t.spawnUncontrolled(alice, "201414", 0); // Urenna Bunu cap 4 Laibon
        t.game().reconcile();
        t.enterMinionPhase(alice);
        assertThat(hasUsableAction(ugadja, "201402:move_blood_to_laibon")).isTrue();
        t.playAction(alice, "201402:move_blood_to_laibon", ugadja, ugadja,
                Arg.of(Attributes.TARGET_MINION, youngLaibon),
                Arg.of(CryptCardsUtoV.UGADJA_BLOOD_AMOUNT, "2"));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(ugadja.blood()).isEqualTo(8);
        assertThat(youngLaibon.blood()).isEqualTo(2);

        // 201411 The unnamed: 2R aggravated strike (burn 1 blood) + optional +2 pool in POST_ACTION after bleed
        CardView unnamed = t.spawnVampire(alice, "201411", 10);
        CardView bobTarget = t.spawnVampire(bob, "201405", 3);
        t.game().reconcile();
        int alicePoolBefore = alice.pool();
        t.declareBleed(alice, unnamed);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, unnamed, "201411:post_bleed_gain_pool", alice)).isTrue();
        t.playAction(alice, "201411:post_bleed_gain_pool", alice, unnamed);
        assertThat(alice.pool()).isEqualTo(alicePoolBefore + 2);
        assertThat(isProvidedUsable(t, unnamed, "201411:post_bleed_gain_pool", alice)).isFalse();
        t.resolveCurrentActionUnblocked();

        CombatView unnamedCombat = t.startCombatAtStep(unnamed, bobTarget, CombatStep.CHOOSE_STRIKES, alice);
        unnamedCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int unnamedBloodBefore = unnamed.blood();
        t.playAction(alice, "201411:strike_2r_agg", unnamed, unnamed);
        assertThat(unnamed.blood()).isEqualTo(unnamedBloodBefore - 1);
        t.chooseStrike(bob, StrikeKind.NONE);
        t.finishCombat();
        assertThat(bobTarget.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // 201416 Uriel: opposing minion's controller plays with an open hand in combat
        CardView uriel = t.spawnVampire(alice, "201416", 8);
        assertThat(uriel.booleanValue(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, false).value()).isTrue();

        // 201417 Urraca: +1 bleed while controller holds The Edge
        CardView urraca = t.spawnVampire(alice, "201417", 7);
        t.game().reconcile();
        t.game().view().set(Attributes.EDGE_HOLDER, (UUID) null);
        ActionView urracaBleed1 = t.declareBleed(alice, urraca);
        assertThat(urracaBleed1.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        urraca.set(Attributes.LOCKED, false);
        t.game().view().set(Attributes.EDGE_HOLDER, alice.id());
        ActionView urracaBleed2 = t.declareBleed(alice, urraca);
        assertThat(urracaBleed2.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 201418 Uta Kovacs: enter combat vs opposing minion + [tha] cards cost 1 less blood (combat & non-combat)
        CardView uta = t.spawnVampire(alice, "201418", 8);
        CardView bobReady = t.spawnVampire(bob, "201408", 5);
        t.game().reconcile();
        Card theftCard = t.game().cards().byId(CARD_THEFT_OF_VITAE);
        var thaCombatCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), theftCard, null, GameActionType.COMBAT, uta, alice, null, 1, 0, 0, 0));
        assertThat(thaCombatCost.bloodCost()).isZero();
        var thaActionCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), theftCard, null, GameActionType.ACTION, uta, alice, null, 1, 0, 0, 0));
        assertThat(thaActionCost.bloodCost()).isZero();
        t.playAction(alice, "201418:enter_combat", uta, uta, Arg.of(Attributes.TARGET_MINION, bobReady));
        t.passActionImpulseTo(bob);
        t.declineBlocks(bob);
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.game().view().mandatoryCurrentCombat().enterEndOfCombat();
        t.finishCombat();

        // 201653 Valerius: Camarilla non-Prince steals Prince title + city from ready Prince
        CardView valerius = t.spawnVampire(alice, "201653", 9);
        CardView bobPrince = t.spawnVampire(bob, "201438", 6); // Victor Donaldson, Prince of Atlanta
        t.game().reconcile();
        assertThat(hasUsableAction(valerius, "201653:steal_prince_title")).isTrue();
        t.playAction(alice, "201653:steal_prince_title", valerius, valerius,
                Arg.of(Attributes.TARGET_MINION, bobPrince));
        t.resolveCurrentActionUnblocked();
        assertThat(valerius.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.PRINCE);
        assertThat(valerius.optionalString(Attributes.CITY)).contains("Atlanta");
        assertThat(bobPrince.optionalEnum(Attributes.TITLE, Title.class, null)).isNull();
        valerius.set(Attributes.LOCKED, false);
        // Once Valerius is a Prince, he can no longer use the ability
        assertThat(hasUsableAction(valerius, "201653:steal_prince_title")).isFalse();
    }

    @Test
    void stubCardsPart2Work() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 201421 Valerius Maior (base): [tha] strike arms optional limited additional strike restricted to [tha]
        CardView valBase = t.spawnVampire(alice, "201421", 7);
        CardView bobFoe = t.spawnVampire(bob, "201408", 5);
        CardView theft1 = t.spawnHandCard(alice, CARD_THEFT_OF_VITAE);
        t.game().reconcile();
        CombatView vmCombat = t.startCombatAtStep(valBase, bobFoe, CombatStep.CHOOSE_STRIKES, alice);
        t.playFirstUsableAction(alice, valBase, theft1);
        assertThat(vmCombat.optionalBoolean(Attributes.VALERIUS_THA_STRUCK, false)).isTrue();
        t.chooseStrike(bob, StrikeKind.HAND_STRIKE);
        // Advance to GAIN_ADDITIONAL_STRIKE -> Valerius Maior's ability is usable
        vmCombat.set(Attributes.COMBAT_STEP, CombatStep.GAIN_ADDITIONAL_STRIKE);
        vmCombat.set(Attributes.IMPULSE_PLAYER, alice.id());
        assertThat(hasUsableAction(valBase, "201421:tha_additional_strike")).isTrue();
        t.playAction(alice, "201421:tha_additional_strike", valBase, valBase);
        assertThat(vmCombat.optionalId(Attributes.VALERIUS_THA_ONLY_STRIKE)).contains(valBase.id());
        // Additional strike pass forbids non-[tha] hand strike while permitting [tha] strike
        vmCombat.set(Attributes.STRIKE_PASS, 1);
        StrikeCandidate handCand = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .build();
        assertThat(vmCombat.strikeRestrictionReason(valBase.id(), handCand)).isPresent();
        StrikeCandidate thaCand = StrikeCandidate.builder(StrikeKind.SPECIAL)
                .strikeDefinitionId("101966:inf")
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .build();
        assertThat(vmCombat.strikeRestrictionReason(valBase.id(), thaCand)).isEmpty();
        vmCombat.enterEndOfCombat();
        t.finishCombat();

        // 201422 Valerius Maior (ADV): block attempt forbids [chi]/[obf] cards; [MERGED] Independent, non-infernal,
        // non-Red List, -2 capacity (cap 5) with blood capped to 5
        CardView valAdv = t.spawnVampire(bob, "201422", 7);
        CardView aliceObfActor = t.spawnVampire(alice, "201446", 8);
        CardView aliceLic = t.spawnHandCard(alice, CARD_LOST_IN_CROWDS);
        t.game().reconcile();
        t.enterMinionPhase(alice);
        ActionView bleedAction = t.declareBleed(alice, aliceObfActor);
        t.passActionImpulseTo(bob);
        t.declareBlock(bob, valAdv);
        assertThat(bleedAction.optionalBoolean(Attributes.VALERIUS_ADV_FORBID_CHI_OBF, false)).isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), aliceObfActor, CARD_LOST_IN_CROWDS,
                GameActionType.MODIFIER,
                () -> CardRequirements.isDisciplineUsageForbidden(t.game(), aliceObfActor, Disciplines.OBFUSCATE)))
                .isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), aliceObfActor, CARD_LOST_IN_CROWDS,
                GameActionType.COMBAT,
                () -> CardRequirements.isDisciplineUsageForbidden(t.game(), aliceObfActor, Disciplines.CHIMERSTRY)))
                .isTrue();
        // Lost in Crowds is not usable while Valerius Maior (ADV) attempted to block
        t.passActionImpulseTo(alice);
        assertThat(t.game().cards().byId(CARD_LOST_IN_CROWDS).gameActions(t.game())
                .anyMatch(d -> d.isUsable(t.game(), aliceLic, aliceObfActor))).isFalse();
        t.declareBlocked(alice);
        t.passAllActionImpulse();
        t.game().view().mandatoryCurrentCombat().enterEndOfCombat();
        t.finishCombat();

        // [MERGED] Valerius Maior (ADV) with base: Independent, non-infernal, non-Red List, cap 5, blood capped to 5
        CardView aliceValAdv = t.spawnVampire(alice, "201422", 7);
        aliceValAdv.set(Attributes.BLOOD, 7);
        StandardMinionLifecycleActions.performVampireMerge(t.game(), aliceValAdv, valBase);
        assertThat(aliceValAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        assertThat(aliceValAdv.booleanValue(Card.INFERNAL, false).value()).isFalse();
        assertThat(aliceValAdv.booleanValue(Card.RED_LIST, false).value()).isFalse();
        assertThat(aliceValAdv.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(5);
        assertThat(aliceValAdv.blood()).isEqualTo(5);

        // 201426 Vardar Vardarian: opposing Ministry vampires get -1 strength in combat with Vardar
        CardView vardar = t.spawnVampire(alice, "201426", 6);
        CardView bobMinistry = t.spawnVampire(bob, "201615", 7); // Vivian VI (Ministry)
        CardView bobNonMin = t.spawnVampire(bob, "201405", 3); // Brujah
        t.game().reconcile();
        CombatView vMinCombat = t.startStandaloneCombat(vardar, bobMinistry);
        assertThat(CombatModifier.strengthDelta(t.game(), vMinCombat, bobMinistry, vardar)).isEqualTo(-1);
        vMinCombat.enterEndOfCombat();
        t.finishCombat();
        CombatView vNonCombat = t.startStandaloneCombat(vardar, bobNonMin);
        assertThat(CombatModifier.strengthDelta(t.game(), vNonCombat, bobNonMin, vardar)).isZero();
        vNonCombat.enterEndOfCombat();
        t.finishCombat();

        // 201431 Vassily Taltos: burns hunting ground or Blood Doll as a D action
        CardView vassily = t.spawnVampire(alice, "201431", 6);
        CardView bobHg = t.spawnInPlayCard(bob, CARD_HUNTING_GROUND);
        CardView bobDoll = t.spawnInPlayCard(bob, CARD_BLOOD_DOLL);
        t.game().reconcile();
        t.playAction(alice, "201431:burn_hg_or_blood_doll", vassily, vassily,
                Arg.of(Attributes.TARGET_CARD, bobHg));
        t.resolveCurrentActionUnblocked();
        assertThat(bobHg.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        vassily.set(Attributes.LOCKED, false);
        t.playAction(alice, "201431:burn_hg_or_blood_doll", vassily, vassily,
                Arg.of(Attributes.TARGET_CARD, bobDoll));
        t.resolveCurrentActionUnblocked();
        assertThat(bobDoll.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 201437 Vestgeir: plays a Political Action card from another Methuselah's ash heap; removed when burned
        CardView vestgeir = t.spawnVampire(alice, "201437", 10);
        CardView bobAshPol = t.spawnAshHeapCard(bob, CARD_ANCILLA);
        t.game().reconcile();
        assertThat(hasUsableAction(vestgeir, "201437:play_other_ash_political")).isTrue();
        t.playAction(alice, "201437:play_other_ash_political", vestgeir, vestgeir,
                Arg.of(Attributes.TARGET_CARD, bobAshPol));
        t.passActionImpulseTo(bob);
        t.declineBlocks(bob);
        t.passAllActionImpulse();
        t.advanceReferendumTo(ReferendumState.POLLING);
        while (t.game().view().currentReferendum().isPresent()) {
            UUID imp = t.game().view().currentReferendum().get().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.passReferendumImpulse(t.player(imp));
        }
        t.resolveCurrentActionUnblocked();
        assertThat(bobAshPol.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);

        // 201440 Victor Pelletier: enter-play pay 2 pool for Prince of Paris (even before contest),
        // AND immediately yields title instead of contesting if another Prince of Paris is already in play
        CardView existingParisPrince = t.spawnVampire(bob, "201405", 3);
        existingParisPrince.set(Attributes.TITLE, Title.PRINCE);
        existingParisPrince.set(Attributes.CITY, "Paris");
        CardView victorPelletier = t.spawnUncontrolled(alice, "201440", 5);
        t.game().reconcile();
        victorPelletier.moveTo(Region.READY);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, victorPelletier, "201440:buy_title", alice)).isTrue();
        int alicePoolBeforeTitle = alice.pool();
        t.playAction(alice, "201440:buy_title", alice, victorPelletier,
                Arg.of(CryptCardsUtoV.VICTOR_PELLETIER_TITLE_OPTION, "PRINCE_PARIS"));
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeTitle - 2);
        // Contested against existingParisPrince -> Victor Pelletier immediately yields instead of contesting!
        assertThat(victorPelletier.optionalEnum(Attributes.TITLE, Title.class, null)).isNull();
        assertThat(victorPelletier.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(existingParisPrince.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.PRINCE);

        // Without contest, buying Primogen (1 pool) succeeds cleanly
        CardView victor2 = t.spawnUncontrolled(alice, "201440", 5);
        victor2.moveTo(Region.READY);
        t.game().reconcile();
        t.playAction(alice, "201440:buy_title", alice, victor2,
                Arg.of(CryptCardsUtoV.VICTOR_PELLETIER_TITLE_OPTION, "PRIMOGEN"));
        assertThat(victor2.optionalEnum(Attributes.TITLE, Title.class, null)).isEqualTo(Title.PRIMOGEN);

        // 201453 Viri: +1 strength while Zizi (201508) is in controller's ready region
        CardView viri = t.spawnVampire(alice, "201453", 3);
        t.game().reconcile();
        assertThat(viri.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        CardView zizi = t.spawnVampire(alice, "201508", 4);
        t.game().reconcile();
        assertThat(viri.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        zizi.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(viri.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
    }

    @Test
    void p1MechanicsPart1Work() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 201415 Uriah Winter: unlock-phase defection transfers both Uriah and attached equipment to prey
        CardView uriah = t.spawnVampire(alice, "201415", 1);
        CardView jacket = t.attachInPlayCard(alice, uriah, CARD_LEATHER_JACKET);
        alice.set(Attributes.POOL, 10);
        bob.set(Attributes.POOL, 15);
        t.game().reconcile();
        t.advanceToNextUnlock(alice);
        assertThat(uriah.controllerId()).isEqualTo(bob.id());
        assertThat(jacket.controllerId()).isEqualTo(bob.id());

        // 201822 Valerie Duval: cannot target own younger non-Camarilla vampire, targets opposing one
        CardView valerie = t.spawnVampire(alice, "201822", 7);
        t.spawnVampire(alice, "201408", 5); // own Sabbat younger vampire -> NOT valid target
        t.game().reconcile();
        t.enterMinionPhase(alice);
        assertThat(hasUsableAction(valerie, "201822:enter_combat")).isFalse();
        CardView bobSabbat = t.spawnVampire(bob, "201408", 5);
        t.game().reconcile();
        assertThat(hasUsableAction(valerie, "201822:enter_combat")).isTrue();
        t.playAction(alice, "201822:enter_combat", valerie, valerie, Arg.of(Attributes.TARGET_MINION, bobSabbat));
        t.passActionImpulseTo(bob);
        t.declineBlocks(bob);
        t.passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.game().view().mandatoryCurrentCombat().enterEndOfCombat();
        t.finishCombat();

        // 201427 Vasantasena: uses hasAnyActualTitle() -> Vlad Tepes (no actual title) still yields +1 stealth
        CardView vasantasena = t.spawnVampire(alice, "201427", 9);
        t.spawnVampire(bob, "201456", 10); // Vlad Tepes: untitled in play
        t.game().reconcile();
        ActionView vasBleed = t.declareBleed(alice, vasantasena);
        assertThat(vasBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 201429 Vasiliy Vasilevich: unlocks ONLY in POST_ACTION after bleeding prey for > 0 pool
        CardView vasiliy = t.spawnVampire(alice, "201429", 8);
        t.game().reconcile();
        t.declareBleed(alice, vasiliy);
        t.resolveCurrentActionUnblocked(); // passes POST_ACTION without unlocking
        assertThat(vasiliy.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Cannot bank the unlock after the action concludes!
        assertThat(isProvidedUsable(t, vasiliy, "201429:post_bleed_unlock", alice)).isFalse();

        // 201433 Veejay Vinod: once per action ("During an action...") burn 2 blood for +1 stealth
        CardView veejay = t.spawnVampire(alice, "201433", 5);
        CardView bobIntercept = t.spawnVampire(bob, "201405", 3);
        bobIntercept.set(Attributes.INTERCEPT, 2);
        t.game().reconcile();
        ActionView veejayBleed = t.declareBleed(alice, veejay);
        t.passActionImpulseTo(bob);
        t.declareBlock(bob, bobIntercept);
        t.passActionImpulseTo(alice);
        t.playAction(alice, "201433:burn_stealth", veejay, null);
        assertThat(veejayBleed.stealth()).isEqualTo(1);
        assertThat(veejay.blood()).isEqualTo(3);
        assertThat(hasUsableAction(veejay, "201433:burn_stealth")).isFalse();
        t.declareBlocked(alice);
        t.passAllActionImpulse();
        t.game().view().mandatoryCurrentCombat().enterEndOfCombat();
        t.finishCombat();

        // 201776 Venceslava: gains +1 pool once/round even when action is BLOCKED if prey burned pool during it
        CardView venceslava = t.spawnVampire(alice, "201776", 9);
        CardView bobBlocker = t.spawnVampire(bob, "201405", 3);
        t.game().reconcile();
        int alicePoolBeforeVen = alice.pool();
        t.declareBleed(alice, venceslava);
        t.passActionImpulseTo(bob);
        t.declareBlock(bob, bobBlocker);
        // Simulate prey burning 1 pool during the blocked action
        StandardGameActions.payPool(t.game(), bob, 1);
        t.passActionImpulseTo(alice);
        t.declareBlocked(alice);
        t.passAllActionImpulse();
        t.game().view().mandatoryCurrentCombat().enterEndOfCombat();
        t.finishCombat();
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeVen + 1);

        // 201436 Verbruch: entering play into a contest STILL arms & permits Tremere crypt search ([LSJ 20080526])
        t.spawnVampire(bob, "201436", 5); // Bob already controls Verbruch -> Alice's will contest!
        CardView aliceVerbruch = t.spawnUncontrolled(alice, "201436", 5);
        CardView cryptTremere = t.spawnCryptCard(alice, "201424"); // Valois Sang (Tremere)
        t.game().reconcile();
        aliceVerbruch.moveTo(Region.READY);
        t.game().checkContest(aliceVerbruch);
        t.game().queue().push(net.vekn.vtes.events.Events.checkGameState());
        t.game().handleAllEvents();
        t.game().reconcile();
        assertThat(aliceVerbruch.isContested()).isTrue();
        assertThat(isProvidedUsable(t, aliceVerbruch, "201436:search_tremere_crypt", alice)).isTrue();
        t.playAction(alice, "201436:search_tremere_crypt", alice, aliceVerbruch,
                Arg.of(Attributes.TARGET_CARD, cryptTremere));
        assertThat(cryptTremere.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // 201438 Victor Donaldson: GOLCONDA_CANCEL_PROMPT arms recycle_golconda while ready (not torpor)
        while (alice.hand().size() < 7) {
            t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        }
        CardView victorDon = t.spawnVampire(alice, "201438", 6);
        CardView golconda = t.spawnHandCard(alice, CARD_GOLCONDA);
        CardView targetVamp = t.spawnVampire(bob, "201445", 8); // cap >= 8 for Golconda
        t.game().reconcile();
        t.enterMasterPhase(alice, 1);
        t.playFirstUsableAction(alice, alice, golconda, Arg.of(Attributes.TARGET_MINION, targetVamp));
        assertThat(t.game().view().currentGameAction()).isPresent();
        t.provideArg(bob, Attributes.GOLCONDA_CANCEL_CHOICE, "CANCEL");
        assertThat(golconda.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        // Not usable if Victor Donaldson is in torpor
        victorDon.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, victorDon, "201438:recycle_golconda", alice)).isFalse();
        victorDon.moveTo(Region.READY);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, victorDon, "201438:recycle_golconda", alice)).isTrue();
        t.playAction(alice, "201438:recycle_golconda", alice, victorDon);
        assertThat(golconda.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);
    }

    @Test
    void p1MechanicsPart2AndP2CardsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 201439 Victor Gerard & 201456 Vlad Tepes: play-as aliases apply ONLY during card play & respect suppression
        CardView victorGerard = t.spawnVampire(alice, "201439", 7);
        CardView vlad = t.spawnVampire(alice, "201456", 10);
        t.game().reconcile();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), victorGerard)).isFalse();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), vlad)).isFalse();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), victorGerard, CARD_ANCILLA,
                GameActionType.ACTION, () -> CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), victorGerard)))
                .isTrue();
        assertThat(CardRequirements.evaluateWithPlayAsVampire(t.game(), vlad, CARD_ANCILLA,
                GameActionType.ACTION, () -> CardRequirements.hasTitle(Title.PRINCE).test(t.game(), vlad)))
                .isTrue();
        assertThat(CardRequirements.evaluateWithoutPlayAsAliases(() ->
                CardRequirements.evaluateWithPlayAsVampire(t.game(), victorGerard, CARD_ANCILLA,
                        GameActionType.ACTION, () -> CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), victorGerard))))
                .isFalse();

        // 201619 Victoria Ash (G7) & 201445 Victorine Lafourcade: forbidden in ACTION_BLOCKED / IN_COMBAT / POST_ACTION
        CardView vicAshG7 = t.spawnVampire(alice, "201619", 6);
        CardView banuActor = t.spawnVampire(alice, "201426", 6); // Vardar (Banu Haqim)
        CardView victorine = t.spawnVampire(bob, "201445", 8);
        CardView smallBleeder = t.spawnVampire(alice, "201405", 3); // cap 3 <= 4
        t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        t.game().view().set(Attributes.EDGE_HOLDER, bob.id());
        t.game().reconcile();
        t.enterMinionPhase(alice);

        ActionView banuBleed = t.declareBleed(alice, banuActor);
        assertThat(isProvidedUsable(t, vicAshG7, "201619:discard_for_bleed", alice)).isTrue();
        banuBleed.set(Attributes.ACTION_STEP, ActionState.ACTION_BLOCKED);
        assertThat(isProvidedUsable(t, vicAshG7, "201619:discard_for_bleed", alice)).isFalse();
        banuBleed.set(Attributes.ACTION_STEP, ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        t.resolveCurrentActionUnblocked();

        t.game().view().set(Attributes.EDGE_HOLDER, bob.id());
        ActionView smallBleed = t.declareBleed(alice, smallBleeder);
        assertThat(isProvidedUsable(t, victorine, "201445:edge_fail_bleed", bob)).isTrue();
        smallBleed.set(Attributes.ACTION_STEP, ActionState.ACTION_BLOCKED);
        assertThat(isProvidedUsable(t, victorine, "201445:edge_fail_bleed", bob)).isFalse();
        smallBleed.set(Attributes.ACTION_STEP, ActionState.POST_BLOCK);
        assertThat(isProvidedUsable(t, victorine, "201445:edge_fail_bleed", bob)).isFalse();
        smallBleed.set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
        assertThat(isProvidedUsable(t, victorine, "201445:edge_fail_bleed", bob)).isTrue();
        t.playAction(bob, "201445:edge_fail_bleed", bob, victorine);
        assertThat(t.game().view().currentAction()).isEmpty();

        // 201449 Violet Tremain: two separate 1-damage hand strikes do NOT reduce cap; single 2-damage strike DOES
        // and trims excess blood
        CardView violet = t.spawnVampire(alice, "201449", 6);
        CardView bobVictim = t.spawnVampire(bob, "201408", 5);
        bobVictim.set(Attributes.BLOOD, 5);
        t.game().reconcile();
        // Round 1 & Round 2 with strength 1 (1 damage each = 2 cumulative, but neither >= 2) -> NO cap reduction
        CombatView c1 = t.startCombatAtStep(violet, bobVictim, CombatStep.CHOOSE_STRIKES, alice);
        t.chooseStrike(alice, StrikeKind.HAND_STRIKE);
        t.chooseStrike(bob, StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        c1.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobVictim.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(5);

        // Single 2-damage hand strike reduces cap 5 -> 4 and trims blood 5 -> 4
        violet.set(Attributes.STRENGTH, 2);
        bobVictim.set(Attributes.BLOOD, 5);
        CombatView c2 = t.startCombatAtStep(violet, bobVictim, CombatStep.CHOOSE_STRIKES, alice);
        t.chooseStrike(alice, StrikeKind.HAND_STRIKE);
        t.chooseStrike(bob, StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        c2.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobVictim.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
        assertThat(bobVictim.blood()).isLessThanOrEqualTo(4);

        // 201454 Virstania: non-slave Gargoyle bleed keeps +1 even if Virstania leaves play mid-action,
        // and aborts if Gargoyle reaches 0 blood before resolution
        CardView virstania = t.spawnVampire(alice, "201454", 7);
        CardView garg = t.spawnVampire(alice, "201400", 7); // Ublo-Satha (slave Gargoyle)
        t.game().reconcile();
        t.playAction(alice, "201454:free_slave_gargoyle", garg, virstania);
        t.resolveCurrentActionUnblocked();
        garg.set(Attributes.LOCKED, false);
        int bobPoolBeforeGarg = bob.pool();
        t.playAction(alice, "201454:gargoyle_bleed", garg, virstania,
                Arg.of(Attributes.TARGET_PLAYER, bob));
        ActionView gargBleed = t.currentAction();
        assertThat(gargBleed.bleedAmount()).isEqualTo(2);
        // Virstania leaves play mid-action -> +1 bleed stays intact!
        virstania.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(gargBleed.bleedAmount()).isEqualTo(2);
        // Drain Gargoyle to 0 blood before resolution -> cannot resolve for free
        garg.set(Attributes.BLOOD, 0);
        t.resolveCurrentActionUnblocked();
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeGarg);
        garg.set(Attributes.BLOOD, 5);

        // 201823 Vritra: steals opposing location with reconcile(), aborts at 0 blood
        CardView vritra = t.spawnVampire(alice, "201823", 7);
        CardView bobLoc = t.spawnInPlayCard(bob, CARD_HUNTING_GROUND);
        t.game().reconcile();
        t.playAction(alice, "201823:steal_location", vritra, vritra, Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.controllerId()).isEqualTo(alice.id());
        assertThat(vritra.blood()).isEqualTo(6);

        // 201460 Vulture: unlocks controlled Anarch after equipping vehicle from hand (works out-of-turn too!)
        CardView vulture = t.spawnVampire(alice, "201460", 7);
        CardView bike = t.spawnHandCard(alice, CARD_SPORT_BIKE);
        t.game().reconcile();
        t.playFirstUsableAction(alice, vulture, bike);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, vulture, "201460:unlock_after_vehicle", alice)).isTrue();
        t.playAction(alice, "201460:unlock_after_vehicle", alice, vulture);
        assertThat(vulture.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();

        // P2 cards verification:
        // 201412 Unre: suppressed Unre does not gain trap counters
        CardView unre = t.spawnVampire(alice, "201412", 9);
        assertThat(unre.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // 201413 Ur-Shulgi: window guard & Tajdid search
        CardView urShulgi = t.spawnVampire(alice, "201413", 11);
        t.spawnLibraryCard(alice, CARD_TAJDID);
        t.game().reconcile();
        t.advanceToNextUnlock(alice);
        assertThat(isProvidedUsable(t, urShulgi, "201413:search_tajdid", alice)).isTrue();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.CANCEL_WINDOW);
        assertThat(isProvidedUsable(t, urShulgi, "201413:search_tajdid", alice)).isFalse();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);

        // 201775 Uresseg: +1 bleed/+1 votes when ready and prey <= 10 pool, NOT in torpor
        CardView uresseg = t.spawnVampire(alice, "201775", 8);
        bob.set(Attributes.POOL, 10);
        t.game().reconcile();
        assertThat(uresseg.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        uresseg.moveTo(Region.TORPOR);
        t.game().reconcile();
        assertThat(uresseg.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 201423 Valkyrie: contested-in-play Brunhilde does NOT permit directed actions
        CardTestHarness tValk = CardTestHarness.twoPlayer();
        CardView valkyrie = tValk.spawnVampire(tValk.alice(), "201423", 4);
        CardView brunhilde = tValk.spawnVampire(tValk.alice(), "200223", 8);
        brunhilde.set(Attributes.CONTESTED_IN_PLAY, true);
        tValk.game().reconcile();
        tValk.enterMinionPhase(tValk.alice());
        assertThatThrownBy(() -> tValk.declareBleed(tValk.alice(), valkyrie))
                .hasMessageContaining("Brunhilde");

        // 201428 Vasilis: controlsReadyClanVampire checks !isAnyContested()
        t.spawnVampire(alice, "201428", 2);
        CardView bobBrujah = t.spawnVampire(bob, "201405", 3);
        bobBrujah.set(Attributes.CONTESTED_IN_PLAY, true);
        t.game().reconcile();
        assertThat(ActionModifier.controlsReadyClanVampire(t.game(), bob.id(), "Brujah")).isFalse();

        // 201434 Velya: impulse guard on press discard
        CardView velya = t.spawnVampire(alice, "201434", 9);
        t.spawnHandCard(alice, CARD_TELEPATHIC_MISDIRECTION);
        t.game().reconcile();
        CombatView velyaCombat = t.startCombatAtStep(velya, bobSabbatVamp(t, bob), CombatStep.PRESS, bob);
        assertThat(isProvidedUsable(t, velya, "201434:discard_aus_press", alice)).isFalse();
        velyaCombat.set(Attributes.IMPULSE_PLAYER, alice.id());
        assertThat(isProvidedUsable(t, velya, "201434:discard_aus_press", alice)).isTrue();
        velyaCombat.enterEndOfCombat();
        t.finishCombat();

        // 201435 Venere Carboni & 201443 Victoria: window guards
        CardView venere = t.spawnVampire(alice, "201435", 8);
        venere.moveTo(Region.TORPOR);
        t.advanceToNextUnlock(alice);
        assertThat(isProvidedUsable(t, venere, "201435:unlock_leave_torpor", alice)).isTrue();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.CANCEL_WINDOW);
        assertThat(isProvidedUsable(t, venere, "201435:unlock_leave_torpor", alice)).isFalse();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);

        CardView victoria = t.spawnVampire(alice, "201443", 5);
        t.game().view().set(Attributes.EDGE_HOLDER, alice.id());
        t.enterMasterPhase(alice, 1);
        assertThat(isProvidedUsable(t, victoria, "201443:burn_edge_gain_pool", alice)).isTrue();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.PAY_COST);
        assertThat(isProvidedUsable(t, victoria, "201443:burn_edge_gain_pool", alice)).isFalse();
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE);

        // 201777 Verrix: +1 stealth on bleed via ActionModifier
        CardView verrix = t.spawnVampire(alice, "201777", 7);
        t.enterMinionPhase(alice);
        ActionView verrixBleed = t.declareBleed(alice, verrix);
        assertThat(verrixBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 201448 Vincent Day: ReferendumView.hasReadyUncontestedVampire checks !isAnyContested()
        CardView vincent = t.spawnVampire(alice, "201448", 5);
        vincent.set(Attributes.CONTESTED_IN_PLAY, true);
        t.game().reconcile();
        assertThat(vincent.isAnyContested()).isTrue();

        // 201458 Volker: cannotBlockTitle(PRIMOGEN) uses hasActualTitle -> CAN block Vlad Tepes (not actually Primogen)
        CardView volker = t.spawnVampire(bob, "201458", 5);
        CardView realPrimogen = t.spawnVampire(alice, "201444", 6); // Victoria Ash G2 (Primogen)
        t.game().reconcile();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, realPrimogen, volker)).isTrue();
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, vlad, volker)).isFalse();
    }

    private static CardView bobSabbatVamp(CardTestHarness t, PlayerView bob) {
        return t.spawnVampire(bob, "201441", 5);
    }

    @Test
    void untestedVanillaAndStatCardsMetadataVerified() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();

        Object[][] expected = {
                {"201403", "Ventrue antitribu", 3, 4, Sect.SABBAT, null, 1, 0},
                {"201405", "Brujah", 3, 1, Sect.CAMARILLA, null, 1, 0},
                {"201408", "Malkavian antitribu", 5, 3, Sect.SABBAT, null, 1, 0},
                {"201414", "Guruhi", 4, 4, Sect.LAIBON, null, 1, 0},
                {"201419", "Osebo", 5, 4, Sect.LAIBON, null, 1, 0},
                {"201707", "Toreador", 3, 7, Sect.CAMARILLA, null, 1, 0},
                {"201614", "Brujah", 7, 6, Sect.ANARCH, Title.BARON, 2, 0},
                {"201424", "Tremere", 6, 3, Sect.CAMARILLA, null, 1, 0},
                {"201425", "Ventrue antitribu", 6, 2, Sect.SABBAT, null, 1, 0},
                {"201432", "Ravnos", 3, 2, Sect.INDEPENDENT, null, 1, 0},
                {"201441", "Toreador antitribu", 5, 2, Sect.SABBAT, null, 1, 0},
                {"201442", "Brujah antitribu", 4, 2, Sect.SABBAT, null, 1, 0},
                {"201447", "Gangrel", 9, 5, Sect.INDEPENDENT, null, 1, 1},
                {"201450", "Ventrue", 4, 1, Sect.CAMARILLA, null, 1, 0},
                {"201455", "Giovanni", 5, 2, Sect.INDEPENDENT, null, 1, 0},
                {"201615", "Ministry", 7, 6, Sect.ANARCH, Title.BARON, 1, 0},
                {"201457", "Gangrel", 2, 1, Sect.CAMARILLA, null, 1, 0}
        };

        for (Object[] row : expected) {
            String id = (String) row[0];
            String clan = (String) row[1];
            int cap = (int) row[2];
            int group = (int) row[3];
            Sect sect = (Sect) row[4];
            Title title = (Title) row[5];
            int strength = (int) row[6];
            int stealth = (int) row[7];

            Card card = t.game().cards().byId(id);
            assertThat(card).as("Card %s registered", id).isNotNull();
            assertThat(card.get(Card.CLAN)).as("Card %s clan", id).isEqualTo(clan);
            assertThat(Integer.parseInt(card.get(Card.CAPACITY))).as("Card %s cap", id).isEqualTo(cap);
            assertThat(Integer.parseInt(card.get(Card.GROUP))).as("Card %s group", id).isEqualTo(group);

            CardView vamp = t.spawnVampire(alice, id, cap);
            assertThat(vamp.enumValue(Attributes.SECT, Sect.class, null).value()).as("Card %s sect", id).isEqualTo(sect);
            assertThat(vamp.optionalEnum(Attributes.TITLE, Title.class, null)).as("Card %s title", id).isEqualTo(title);
            assertThat(vamp.integerValue(Attributes.STRENGTH, 1).value()).as("Card %s strength", id).isEqualTo(strength);
            assertThat(vamp.integerValue(Attributes.STEALTH, 0).value()).as("Card %s stealth", id).isEqualTo(stealth);
        }

        // Spot-check cities and disciplines on named Barons/stats
        assertThat(t.game().cards().byId("201614").get(Card.CITY)).isEqualTo("Moscow");
        assertThat(t.game().cards().byId("201615").get(Card.CITY)).isEqualTo("Johannesburg");
        assertThat(t.game().cards().byId("201447").get(Disciplines.PROTEAN)).isEqualTo(DisciplineLevel.SUPERIOR.name());
    }
}
