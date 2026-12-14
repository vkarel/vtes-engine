package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsB;
import net.vekn.vtes.cards.crypt.CryptCardsUtoV;

import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 12E — the final 19 Group 2 Part 2 special-text crypt vampires
 * ({@code 200875}, {@code 200960}, {@code 201095}, {@code 201098}, {@code 201140}, {@code 201344},
 * {@code 201345}, {@code 201352}, {@code 201353}, {@code 200167}, {@code 201363}, {@code 201364},
 * {@code 201383}, {@code 201448}, {@code 201449}, {@code 201451}, {@code 201460}, {@code 201464},
 * {@code 201468}).
 */
class VampireWave12ETest {

    private static final String VAMP_SMALL_CAP = "200003";      // Aaron Duggan (Lasombra, cap 2)
    private static final String VAMP_GIOVANNI = "200425";       // Enzo Giovanni (Giovanni, cap 6)
    private static final String VAMP_ARCHBISHOP = "201260";     // Sela (ADV) (Sabbat Archbishop, cap 7)
    private static final String VAMP_INNER_CIRCLE = "201312";   // Stanislava (Inner Circle, cap 11)
    private static final String VAMP_BANU_IND = "201495";       // Yusuf (Independent Banu Haqim, cap 5)
    private static final String VAMP_THA = "200031";            // Aisling Sturbridge (Tremere, cap 5)

    private static final String CARD_CRYPTS_SONS = "100476";    // Retainer (life 3, pool 1, Anarch)
    private static final String CARD_GHOUL_RETAINER = "100819"; // Retainer (life 2, pool 2, unrestricted)
    private static final String CARD_SPORT_BIKE = "101856";     // Equipment, Vehicle (pool 1)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)
    private static final String CARD_POLITICAL = "100059";      // Anarchist Uprising (Political Action)
    private static final String CARD_WAKE = "102137";           // Wake with Evening's Freshness (Reaction)
    private static final String CARD_BLOOD_FURY = "100201";     // Blood Fury ([tha] Combat, 1 blood)
    private static final String CARD_FILLER = "100199";         // Blood Doll (Master)

    @Test
    void cancellationsRetainersAndActionsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(alice, CARD_FILLER);
            t.spawnHandCard(bob, CARD_FILLER);
        }

        CardView lucitaAdv = t.spawnVampire(alice, "200875", 8);
        CardView matteus = t.spawnVampire(alice, "200960", 10);
        CardView patrizia = t.spawnVampire(alice, "201098", 5);
        CardView theron = t.spawnVampire(alice, "201364", 8);
        CardView virgil = t.spawnVampire(alice, "201451", 8);
        CardView vulture = t.spawnVampire(alice, "201460", 7);
        CardView tori = t.spawnVampire(alice, "201383", 4); // Anarch

        CardView bobSmall = t.spawnVampire(bob, VAMP_SMALL_CAP, 2); // cap 2
        CardView bobArchbishop = t.spawnVampire(bob, VAMP_ARCHBISHOP, 7);
        CardView bobRetainer = t.attachInPlayCard(bob, bobArchbishop, CARD_CRYPTS_SONS);
        bobRetainer.set(Attributes.LIFE, 3);
        CardView aliceAshRetainer = t.spawnAshHeapCard(alice, CARD_GHOUL_RETAINER);
        t.game().reconcile();

        t.enterMinionPhase(alice);

        // Lucita (ADV) (200875): burn 2 blood in CANCEL_WINDOW to cancel reaction by cap <= 5 vampire; MERGED Archbishop of Aragon
        assertThat(CardRequirements.hasTitle(Title.ARCHBISHOP).test(t.game(), lucitaAdv)).isFalse();
        assertThat(lucitaAdv.value(Attributes.CITY, null).value()).isNull();
        lucitaAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasTitle(Title.ARCHBISHOP).test(t.game(), lucitaAdv)).isTrue();
        assertThat(lucitaAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(lucitaAdv.value(Attributes.CITY, null).value()).isEqualTo("Aragon");

        bobSmall.set(Attributes.LOCKED, true);
        t.declareBleed(alice, lucitaAdv);
        t.passActionImpulse(alice);
        CardView wakeCard = t.spawnHandCard(bob, CARD_WAKE);
        String wakeActionId = t.game().cards().byId(CARD_WAKE)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.chooseAction(bob, wakeActionId, bobSmall, wakeCard);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        int lucitaBlood = lucitaAdv.blood();
        t.playAction(alice, "200875:cancel_reaction", lucitaAdv, lucitaAdv);
        assertThat(lucitaAdv.blood()).isEqualTo(lucitaBlood - 2);
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue(); // Wake canceled!
        t.resolveCurrentActionUnblocked();

        // Patrizia Giovanni (201098): employ retainer from ash heap at +1 blood cost
        int patBlood = patrizia.blood();
        int alicePoolBeforePat = alice.pool();
        t.playAction(alice, "201098:employ_ash_retainer", patrizia, patrizia,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceAshRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(patrizia.blood()).isEqualTo(patBlood - 1); // +1 blood surcharge
        assertThat(alice.pool()).isEqualTo(alicePoolBeforePat - 2); // Ghoul Retainer pool cost 2
        assertThat(aliceAshRetainer.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(aliceAshRetainer.optionalId(Attributes.ATTACHED_TO)).contains(patrizia.id());

        // Theron (201364): D put derangement counters on vampire; counters >= capacity -> Malkavian antitribu
        assertThat(CardRequirements.hasClan("Malkavian antitribu").test(t.game(), bobSmall)).isFalse();
        t.playAction(alice, "201364:put_derangement", theron, theron,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasClan("Malkavian antitribu").test(t.game(), bobSmall)).isFalse(); // 1 < 2
        theron.set(Attributes.LOCKED, false);
        t.playAction(alice, "201364:put_derangement", theron, theron,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall));
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasClan("Malkavian antitribu").test(t.game(), bobSmall)).isTrue(); // 2 >= 2

        // Virgil (201451): D steal a retainer; +1 stealth steal all life from attached retainer as blood
        t.playAction(alice, "201451:steal_retainer", virgil, virgil,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobArchbishop),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRetainer.optionalId(Attributes.ATTACHED_TO)).contains(virgil.id());

        virgil.set(Attributes.LOCKED, false);
        virgil.set(Attributes.BLOOD, 4);
        t.playAction(alice, "201451:drain_retainer", virgil, virgil,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobRetainer));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(virgil.blood()).isEqualTo(7); // 4 + 3 life stolen
        assertThat(bobRetainer.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Vulture (201460): once/turn controlled Anarch unlocks after equipping a vehicle from hand
        CardView bike = t.spawnHandCard(alice, CARD_SPORT_BIKE);
        String bikeActionId = t.game().cards().byId(CARD_SPORT_BIKE)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, bikeActionId, tori, bike);
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.POST_ACTION);
        // Optional POST_ACTION unlock: Tori stays locked until controller activates Vulture's ability
        assertThat(tori.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(alice, "201460:unlock_after_vehicle", alice, vulture);
        assertThat(tori.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(vulture.optionalBoolean(CryptCardsUtoV.VULTURE_UNLOCK_USED, false)).isTrue();
        t.passActionImpulse(alice);

        // Matteus, Flesh Sculptor (200960): archbishop/cardinal action card surcharge; burn 1 blood for +1 intercept
        assertThat(CardRequirements.hasTitle(Title.ARCHBISHOP).test(t.game(), matteus)).isFalse();
        Card syntheticArchAction = CardBuilder.create("999960")
                .name("Synthetic Archbishop Action")
                .type("Action")
                .title(Title.ARCHBISHOP)
                .bloodCost(1)
                .build();
        var matteusCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), syntheticArchAction, null, GameActionType.ACTION, matteus, alice, null, 1, 0, 0, 0));
        assertThat(matteusCost.bloodCost()).isEqualTo(2);

        t.enterMinionPhase(bob);
        CardView bobPol = t.spawnHandCard(bob, CARD_POLITICAL);
        String polActionId = t.game().cards().byId(CARD_POLITICAL)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(bob, polActionId, bobArchbishop, bobPol);
        ActionView polAct = t.currentAction();
        polAct.set(Attributes.STEALTH, 1);
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(alice);
        t.declareBlock(alice, matteus);
        t.passActionImpulseTo(alice);
        int matBlood = matteus.blood();
        t.playAction(alice, "200960:burn_intercept", matteus, matteus);
        assertThat(matteus.blood()).isEqualTo(matBlood - 1);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), polAct, bobArchbishop, matteus)).isEqualTo(1);
    }

    @Test
    void referendumsAndPoliticalAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView quentin = t.spawnVampire(alice, "201140", 9);
        CardView tegyrius = t.spawnVampire(alice, "201352", 9);
        CardView yusuf = t.spawnVampire(alice, VAMP_BANU_IND, 5); // Independent Banu Haqim
        CardView vincentDay = t.spawnVampire(alice, "201448", 5);
        CardView stanislava = t.spawnVampire(alice, VAMP_INNER_CIRCLE, 11);

        CardView bobArchbishop = t.spawnVampire(bob, VAMP_ARCHBISHOP, 7);
        CardView bobTheoAdv = t.spawnVampire(bob, "201363", 7);
        t.spawnInPlayCard(alice, CARD_GEHENNA); // Gehenna card in play for Theo Bell (ADV)
        t.game().reconcile();

        t.enterMinionPhase(alice);

        // Tegyrius, Vizier (201352): any Banu Haqim +1 stealth action put 1 allegiance counter -> Camarilla
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), yusuf)).isFalse();
        t.playAction(alice, "201352:put_allegiance", yusuf, tegyrius);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), yusuf)).isTrue();

        // Replace base Tegyrius with Tegyrius (ADV) (201353) to avoid unique contest
        tegyrius.burn();
        t.pushAndHandle(Events.checkGameState());
        CardView tegyriusAdv = t.spawnVampire(alice, "201353", 9);
        tegyriusAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasTitle(Title.JUSTICAR).test(t.game(), tegyriusAdv)).isTrue();
        assertThat(tegyriusAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.JUSTICAR);

        // Theo Bell (ADV) (201363) + Quentin (201140) + Tegyrius (ADV) (201353) + Vincent Day (201448)
        // Stanislava calls +1 stealth Gehenna referendum to burn Theo Bell (ADV)
        t.game().view().set(Attributes.EDGE_HOLDER, alice.id());
        t.playAction(alice, "201363:gehenna_burn_referendum", stanislava, bobTheoAdv);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        // Move to polling if still in terms
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);

        // Tegyrius (ADV): Camarilla Banu Haqim (yusuf) burns 1 blood for +1 vote during polling
        int yusufBlood = yusuf.blood();
        t.playAction(alice, "201353:camarilla_banu_vote", yusuf, tegyriusAdv);
        assertThat(yusuf.blood()).isEqualTo(yusufBlood - 1);
        assertThat(ref.totalVotesForMinion(yusuf)).isEqualTo(1);

        // Vincent Day (201448): burning The Edge for a vote gives 2 votes instead of 1
        assertThat(vincentDay.isInPlay()).isTrue();
        ref.castVotes(alice.id(), null, VoteSide.FOR, 1, true);
        assertThat(ref.castVotesFor()).isEqualTo(2);

        // Bob casts Archbishop's 2 votes AGAINST, passes impulse to Alice, then Quentin burns 1 blood to force Bob's Archbishop to abstain
        t.passReferendumImpulse(alice);
        t.castVotes(bob, bobArchbishop, VoteSide.AGAINST, 2);
        assertThat(ref.castVotesAgainst()).isEqualTo(2);
        t.passReferendumImpulse(bob);
        int quentinBlood = quentin.blood();
        t.playAction(alice, "201140:force_abstain", quentin, quentin,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobArchbishop));
        assertThat(quentin.blood()).isEqualTo(quentinBlood - 1);
        assertThat(ref.isMinionAbstaining(bobArchbishop.id())).isTrue();
        assertThat(ref.castVotesAgainst()).isZero();

        // Resolve referendum (FOR 2 > AGAINST 0) -> Theo Bell (ADV) burns!
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        assertThat(bobTheoAdv.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void combatLifecycleAndPhaseRulesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView parmenides = t.spawnUncontrolled(alice, "201095", 4);
        CardView tariq = t.spawnVampire(alice, "201344", 3);
        CardView theBaron = t.spawnVampire(alice, "200167", 9);
        CardView tori = t.spawnVampire(alice, "201383", 4);
        CardView violet = t.spawnVampire(alice, "201449", 6);
        CardView watenda = t.spawnVampire(alice, "201464", 3);
        CardView wilhelm = t.spawnVampire(alice, "201468", 9);

        CardView bobGiovanni = t.spawnVampire(bob, VAMP_GIOVANNI, 6);
        CardView bobTha = t.spawnVampire(bob, VAMP_THA, 5);
        t.spawnHandCard(bob, CARD_FILLER);
        t.game().reconcile();

        // Parmenides (201095): enters play -> predator (Bob) takes control until Alice's next unlock phase
        t.pushAndHandle(Events.checkGameState()); // sees Parmenides in UNCONTROLLED
        parmenides.moveTo(Region.READY);
        t.pushAndHandle(Events.checkGameState());
        assertThat(parmenides.controllerId()).isEqualTo(bob.id());
        t.enterUnlockPhase(alice);
        assertThat(parmenides.controllerId()).isEqualTo(alice.id());

        // The Baron (200167): unlock phase look at hand of each Methuselah controlling a ready Giovanni
        t.playAction(alice, "200167:look_at_giovanni_hands", alice, theBaron);
        assertThat(theBaron.optionalString(CryptCardsB.BARON_REVEALED_PLAYERS).orElse(""))
                .contains(bob.id().toString());

        // Tariq, The Silent (201344): -4 capacity while controlled (7 -> 3); no blood hunts; D enter combat
        assertThat(tariq.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3);
        assertThat(StandardGameActions.startBloodHuntReferendum(t.game(), tariq, alice.id(), bobGiovanni)).isNull();
        assertThat(t.game().view().currentReferendum()).isEmpty();
        t.enterMinionPhase(alice);
        t.playAction(alice, "201344:enter_combat", tariq, tariq,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobGiovanni));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Merge Tariq (ADV) (201345) with base Tariq (201344): -4 cap unless MERGED; MERGED Independent; ranged steal 1 blood
        CardView tariqAdv = t.spawnVampire(alice, "201345", 3);
        assertThat(tariqAdv.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(3);
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), tariqAdv)).isTrue();
        net.vekn.vtes.effects.standard.StandardMinionLifecycleActions.performVampireMerge(t.game(), tariqAdv, tariq);
        assertThat(tariqAdv.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(7);
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(t.game(), tariqAdv)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), tariqAdv)).isFalse();

        CombatView tariqCombat = t.startCombatAtStep(tariqAdv, bobGiovanni, CombatStep.CHOOSE_STRIKES, alice);
        tariqCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        int tariqBlood = tariqAdv.blood();
        int bobGioBlood = bobGiovanni.blood();
        t.chooseStrikeDefinition(alice, StrikeKind.SPECIAL, "201345:combat");
        t.chooseStrike(bob, StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(tariqAdv.blood()).isEqualTo(tariqBlood + 1);
        assertThat(bobGiovanni.blood()).isEqualTo(bobGioBlood - 1);
        tariqCombat.enterEndOfCombat();
        t.finishCombat();

        // Violet Tremain (201449): hand strike inflicting >= 2 damage reduces opposing vampire capacity by 1 at EOC
        int bobGioCap = bobGiovanni.integerValue(Attributes.CAPACITY, 0).value();
        violet.set(Attributes.STRENGTH, 2);
        CombatView violetCombat = t.startCombatAtStep(violet, bobGiovanni, CombatStep.CHOOSE_STRIKES, alice);
        t.chooseStrike(alice, StrikeKind.HAND_STRIKE);
        t.chooseStrike(bob, StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        violetCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobGiovanni.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(bobGioCap - 1);

        // Watenda (201464): once/combat cancel opposing combat card by burning blood equal to its cost (Blood Fury = 1)
        CombatView watendaCombat = t.startStandaloneCombat(watenda, bobTha);
        watendaCombat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        watendaCombat.set(Attributes.IMPULSE_PLAYER, bob.id());
        CardView bloodFury = t.spawnHandCard(bob, CARD_BLOOD_FURY);
        String furyActionId = t.game().cards().byId(CARD_BLOOD_FURY)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.chooseAction(bob, furyActionId, bobTha, bloodFury);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        int watBlood = watenda.blood();
        t.playAction(alice, "201464:cancel_combat_card", watenda, watenda);
        assertThat(watenda.blood()).isEqualTo(watBlood - 1);
        assertThat(watenda.isUsedInCombat("201464:cancel_combat_card")).isTrue();
        watendaCombat.enterEndOfCombat();
        t.finishCombat();

        // Tori Longwood (201383): after Alice's minion phase ends, lock Tori if she did not act this turn
        assertThat(tori.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.game().view().set(Attributes.ACTIVE_PLAYER, alice.id());
        t.game().view().set(Attributes.PHASE, Phase.MINION);
        t.game().view().fireTriggersNow(
                net.vekn.vtes.triggers.TriggerContext.phaseEnd(Phase.MINION, alice.id()));
        assertThat(tori.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Wilhelm Waldburg (201468): contested Prince of Berlin costs other contender +1 blood to contest (1 + 1 = 2)
        wilhelm.set(Attributes.CONTESTED_TITLE, true);
        bobGiovanni.set(Attributes.TITLE, Title.PRINCE);
        bobGiovanni.set(Attributes.CITY, "Berlin");
        bobGiovanni.set(Attributes.CONTESTED_TITLE, true);
        assertThat(t.game().titleContestBloodCost(bobGiovanni)).isEqualTo(2);
        int bobGioBloodBeforeContest = bobGiovanni.blood();
        t.enterUnlockPhase(bob);
        t.playAction(bob, StandardGameActions.PAY_TITLE_CONTEST, bobGiovanni, null);
        assertThat(bobGiovanni.blood()).isEqualTo(bobGioBloodBeforeContest - 2);
    }
}
