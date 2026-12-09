package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeCandidate;
import net.vekn.vtes.effects.VampireSpecialRules;
import net.vekn.vtes.effects.VampireWave13BFactories;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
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
 * Integration tests for Wave 13B Group 4 crypt vampires (29 special-text vampires:
 * {@code 200250}, {@code 200259}, {@code 200269}, {@code 200288}, {@code 200292}, {@code 200293},
 * {@code 200305}, {@code 200307}, {@code 200308}, {@code 200325}, {@code 200347}, {@code 200350},
 * {@code 200359}, {@code 200363}, {@code 200372}, {@code 200377}, {@code 200390}, {@code 200399},
 * {@code 200409}, {@code 200441}, {@code 200443}, {@code 200452}, {@code 200455}, {@code 200458},
 * {@code 200475}, {@code 200485}, {@code 200493}, {@code 200505}, {@code 200535}).
 */
class VampireWave13BTest {

    private static final String VAMP_CAM_PRINCE = "200377";     // Dr. John Dee (Camarilla Prince, cap 9)
    private static final String VAMP_VENTRUE = "200647";        // Itzahk Levine (Camarilla Ventrue, cap 3)
    private static final String VAMP_NOSFERATU = "200064";      // Amadeo (Nosferatu, cap 3)
    private static final String VAMP_TOREADOR = "200080";       // Andre LeRoux (Camarilla Toreador, cap 3)
    private static final String VAMP_MINISTRY = "200777";       // Khalil Anvari (Ministry, cap 3)
    private static final String VAMP_LASOMBRA = "200003";       // Aaron Duggan (Sabbat Lasombra, cap 2)
    private static final String VAMP_UBENDE = "201399";         // Ubende (Laibon magaji, cap 7)
    private static final String VAMP_RED_LIST = "200050";       // Alexis Sorokin (Red List, cap 8)

    private static final String CARD_WEREWOLF = "102174";       // Werewolf Pack (Werewolf Ally)
    private static final String CARD_BASTARD_SWORD = "100139";  // Bastard Sword (Melee weapon, 3 dmg)
    private static final String CARD_LOCATION = "100037";       // Alamut (Master Location)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)
    private static final String CARD_THEFT_VITAE = "101966";    // Theft of Vitae ([tha] Combat)
    private static final String CARD_REACTION = "102137";       // Wake with Evening's Freshness (Reaction)
    private static final String CARD_POLITICAL = "100059";      // Anarchist Uprising (Political Action)
    private static final String CARD_FILLER = "100199";         // Blood Doll (Master)

    @Test
    void actionsStealthBleedInterceptCostAndPhaseAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(alice, CARD_FILLER);
            t.spawnHandCard(bob, CARD_FILLER);
        }

        CardView caroline = t.spawnVampire(alice, "200250", 3);
        CardView celeste = t.spawnVampire(alice, "200259", 5);
        CardView conrad = t.spawnVampire(alice, "200288", 8);
        CardView germaineAdv = t.spawnVampire(alice, "200293", 8);
        CardView cybele = t.spawnVampire(alice, "200305", 10);
        CardView cyscek = t.spawnVampire(alice, "200307", 10);
        CardView darvag = t.spawnVampire(alice, "200325", 8);
        CardView dirk = t.spawnVampire(alice, "200347", 1);
        CardView dmitri = t.spawnVampire(alice, "200350", 10);
        CardView doyle = t.spawnVampire(alice, "200372", 5); // below cap 7
        CardView drusilla = t.spawnVampire(alice, "200390", 6);
        CardView eurayle = t.spawnVampire(alice, "200443", 6);
        CardView fatherJuan = t.spawnVampire(alice, "200458", 6);
        CardView frondator = t.spawnVampire(alice, "200485", 5);
        CardView ganhuru = t.spawnVampire(alice, "200493", 7);
        CardView ubende = t.spawnVampire(alice, VAMP_UBENDE, 7);
        CardView gentha = t.spawnVampire(alice, "200505", 6);

        CardView bobPrince = t.spawnVampire(bob, VAMP_CAM_PRINCE, 9);
        CardView bobVentrue = t.spawnVampire(bob, VAMP_VENTRUE, 2); // cap 3, below capacity
        CardView bobSabbat = t.spawnVampire(bob, VAMP_LASOMBRA, 2);
        CardView bobMinistry = t.spawnVampire(bob, VAMP_MINISTRY, 3);
        CardView bobLocation = t.spawnInPlayCard(bob, CARD_LOCATION);
        t.game().reconcile();

        // Printed sect fixes: Caroline Bishops & Céleste Lamontagne are Sabbat; Germaine (ADV) is Independent -> [MERGED] Anarch
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), caroline)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), celeste)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.INDEPENDENT).test(t.game(), germaineAdv)).isTrue();
        germaineAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), germaineAdv)).isTrue();

        // Cybele (200305): unlocked at start of master phase -> +1 master phase action
        alice.set(Attributes.MASTER_ACTIONS, 1);
        t.enterPhase(alice, Phase.MASTER);
        assertThat(alice.masterActions()).isEqualTo(2);

        // Frondator (200485): rescuing a vampire from torpor costs 1 fewer blood
        assertThat(StandardGameActions.effectiveRescueCost(t.game(), frondator, bobVentrue)).isEqualTo(1);

        // Cyscek (200307): ready after any Methuselah plays a Gehenna event -> Alice gains Edge & Bob burns 1 pool
        t.enterDiscardPhase(bob);
        bob.set(Attributes.DISCARD_ACTIONS, 1);
        CardView bobGehenna = t.spawnHandCard(bob, CARD_GEHENNA);
        int bobPoolBeforeGehenna = bob.pool();
        String gehId = t.game().cards().byId(CARD_GEHENNA)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(bob, gehId, bob, bobGehenna);
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).contains(alice.id());
        assertThat(bob.pool()).isEqualTo(bobPoolBeforeGehenna - 1);

        t.enterMinionPhase(bob);

        // Caroline Bishops (200250): cannot block non-Camarilla vampires (Sabbat), CAN block Camarilla vampires
        ActionView sabbatBleed = t.declareBleed(bob, bobSabbat);
        assertThat(VampireSpecialRules.isBlockingForbidden(t.game(), sabbatBleed, bobSabbat, caroline)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Céleste Lamontagne (200259): +1 intercept against Camarilla vampire whose controller controls a Gehenna card
        ActionView camBleed = t.declareBleed(bob, bobVentrue);
        assertThat(VampireSpecialRules.isBlockingForbidden(t.game(), camBleed, bobVentrue, caroline)).isFalse();
        assertThat(VampireSpecialRules.blockerInterceptDelta(t.game(), camBleed, bobVentrue, celeste)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Switch to Alice's minion phase
        t.enterMinionPhase(alice);

        // Conrad Adoula (200288): while acting, reaction cards cost younger vampires +1 blood
        t.declareBleed(alice, conrad);
        Card reactionCard = t.game().cards().byId(CARD_REACTION);
        int youngCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), reactionCard, null, GameActionType.REACTION,
                bobVentrue, bob, null, 0, 0, 0, 0)).bloodCost();
        int olderCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), reactionCard, null, GameActionType.REACTION,
                bobPrince, bob, null, 0, 0, 0, 0)).bloodCost();
        assertThat(youngCost).isEqualTo(1);
        assertThat(olderCost).isZero();
        t.resolveCurrentActionUnblocked();

        // Count Germaine (ADV) (200293): +2 bleed vs Methuselah controlling a titled non-Indep, non-Anarch vampire
        ActionView germBleed = t.declareBleed(alice, germaineAdv);
        assertThat(germBleed.bleedAmount()).isEqualTo(3); // base 1 + 2 = 3
        t.resolveCurrentActionUnblocked();

        // Cybele (200305): 1-blood +2 bleed D action
        int cybBlood = cybele.blood();
        t.playAction(alice, VampireWave13BFactories.CYBELE_BLEED_ACTION, cybele, cybele);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3); // base 1 + 2 = 3
        t.resolveCurrentActionUnblocked();
        assertThat(cybele.blood()).isEqualTo(cybBlood - 1);

        // Darvag, The Butcher of Rus (200325): D burn a location
        t.playAction(alice, "200325:burn_location", darvag, darvag,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLocation));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLocation.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Dirk (200347): titled vampires get +1 intercept when attempting to block Dirk
        ActionView dirkBleed = t.declareBleed(alice, dirk);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), dirkBleed, dirk, bobPrince)).isEqualTo(1);
        assertThat(VampireSpecialRules.actorInterceptDelta(t.game(), dirkBleed, dirk, bobVentrue)).isZero();
        t.resolveCurrentActionUnblocked();

        // Dmitri Borodin (200350): burn 1 blood during action for +1 stealth
        int dmitriBlood = dmitri.blood();
        t.declareBleed(alice, dmitri);
        assertThat(t.currentAction().stealth()).isZero();
        t.passActionImpulseTo(bob);
        t.declareBlock(bob, bobPrince);
        t.passActionImpulseTo(alice);
        t.playAction(alice, "200350:burn_stealth", dmitri, dmitri);
        assertThat(dmitri.blood()).isEqualTo(dmitriBlood - 1);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Father Juan Carlos (200458): during bleed burn 1 blood for -1 bleed and +1 stealth
        int juanBlood = fatherJuan.blood();
        t.declareBleed(alice, fatherJuan);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(1);
        assertThat(t.currentAction().stealth()).isZero();
        t.passActionImpulseTo(bob);
        t.declareBlock(bob, bobPrince);
        t.passActionImpulseTo(alice);
        t.playAction(alice, "200458:bleed_for_stealth", fatherJuan, fatherJuan);
        assertThat(fatherJuan.blood()).isEqualTo(juanBlood - 1);
        assertThat(t.currentAction().bleedAmount()).isZero();
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Gentha Shale (200505): +1 bleed vs Methuselah controlling a ready Ministry
        ActionView genthaBleed = t.declareBleed(alice, gentha);
        assertThat(genthaBleed.bleedAmount()).isEqualTo(2); // base 1 + 1 = 2
        t.resolveCurrentActionUnblocked();

        // Ganhuru (200493): if Ubende is ready, gain 1 pool whenever Ganhuru successfully bleeds prey
        int alicePoolBeforeGanhuru = alice.pool();
        assertThat(ubende.region()).isEqualTo(Region.READY);
        t.declareBleed(alice, ganhuru);
        t.resolveCurrentActionUnblocked();
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeGanhuru + 1);

        // Eurayle Gelasia Mylonas (200443): unlock a minion (+2 stealth if yours)
        doyle.set(Attributes.LOCKED, true);
        t.playAction(alice, VampireWave13BFactories.EURAYLE_UNLOCK_ACTION, eurayle, eurayle,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, doyle));
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(doyle.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Drusilla Euphemia (200390): 2-blood D action steals Bob's ready Ventrue until end of turn
        int drusBlood = drusilla.blood();
        t.playAction(alice, "200390:steal_ventrue", drusilla, drusilla,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVentrue));
        t.resolveCurrentActionUnblocked();
        assertThat(drusilla.blood()).isEqualTo(drusBlood - 2);
        assertThat(bobVentrue.controllerId()).isEqualTo(alice.id());

        // Doyle Fincher (200372): discard phase add 1 blood to damaged prey vampire and Doyle
        bobMinistry.set(Attributes.BLOOD, 1); // cap 3 -> damaged
        t.enterDiscardPhase(alice);
        int doyleBefore = doyle.blood();
        int minBefore = bobMinistry.blood();
        t.playAction(alice, "200372:discard_blood", alice, doyle,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinistry));
        assertThat(doyle.blood()).isEqualTo(doyleBefore + 1);
        assertThat(bobMinistry.blood()).isEqualTo(minBefore + 1);

        // End Alice's turn -> Drusilla's stolen Ventrue returns to Bob!
        t.pushAndHandle(Events.endOfTurn(alice.id()));
        assertThat(bobVentrue.controllerId()).isEqualTo(bob.id());
    }

    @Test
    void combatAbilitiesAndRestrictionsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView celeste = t.spawnVampire(alice, "200259", 5);
        CardView chaundice = t.spawnVampire(alice, "200269", 8);
        CardView germaine = t.spawnVampire(alice, "200292", 8);
        CardView germaineAdv = t.spawnVampire(alice, "200293", 8);
        CardView daliah = t.spawnVampire(alice, "200308", 4); // cap 6
        CardView dmitri = t.spawnVampire(alice, "200350", 10);
        CardView dominique = t.spawnVampire(alice, "200359", 6);
        CardView donMichael = t.spawnVampire(alice, "200363", 7);
        CardView drJohn = t.spawnVampire(alice, "200377", 9);
        CardView echo = t.spawnVampire(alice, "200399", 7);
        CardView elihu = t.spawnVampire(alice, "200409", 6);
        CardView eugene = t.spawnVampire(alice, "200441", 8);
        CardView fakir = t.spawnVampire(alice, "200455", 11);
        CardView francis = t.spawnVampire(alice, "200475", 6);
        CardView ganhuru = t.spawnVampire(alice, "200493", 7);

        CardView bobWolf = t.spawnAlly(bob, CARD_WEREWOLF, 4);
        CardView bobToreador = t.spawnVampire(bob, VAMP_TOREADOR, 3);
        CardView bobNosferatu = t.spawnVampire(bob, VAMP_NOSFERATU, 3);
        CardView bobVentrue = t.spawnVampire(bob, VAMP_VENTRUE, 3);
        CardView bobRedList = t.spawnVampire(bob, VAMP_RED_LIST, 8);
        CardView sword = t.attachInPlayCard(alice, elihu, CARD_BASTARD_SWORD);
        CardView bobSword = t.attachInPlayCard(bob, bobToreador, CARD_BASTARD_SWORD);
        t.game().reconcile();

        // Chaundice (200269): Flight discipline + twice/combat prevent 2 normal strike damage
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), chaundice)).isTrue();
        CombatView chaundCombat = t.startCombatAtStep(chaundice, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(chaundCombat.attachedEffects().stream()
                .flatMap(e -> e.definition().preventionSpecs().stream())
                .filter(s -> s.grantId().startsWith("200269:prevent_"))
                .count()).isEqualTo(2);
        chaundCombat.enterEndOfCombat();
        t.finishCombat();

        // Céleste Lamontagne (200259): S:CE legal vs werewolf, forbidden vs non-werewolf
        CombatView wolfCombat = t.startCombatAtStep(celeste, bobWolf, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(wolfCombat.legalStrikeCandidates(celeste.id()).stream()
                .anyMatch(sc -> sc.kind() == StrikeKind.COMBAT_ENDS)).isTrue();
        wolfCombat.enterEndOfCombat();
        t.finishCombat();

        CombatView nonWolfCombat = t.startCombatAtStep(celeste, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(nonWolfCombat.legalStrikeCandidates(celeste.id()).stream()
                .anyMatch(sc -> sc.kind() == StrikeKind.COMBAT_ENDS)).isTrue(); // S:CE candidate restricted by forbidsStrike
        assertThat(nonWolfCombat.strikeRestrictionReason(celeste.id(),
                StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                        .strikeDefinitionId("200259:werewolf_sce")
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build())).isPresent();
        nonWolfCombat.enterEndOfCombat();
        t.finishCombat();

        // Count Germaine (200292): opposing minion cannot use weapons; D enter combat with Toreador
        t.enterMinionPhase(alice);
        t.playAction(alice, "200292:enter_combat_toreador", germaine, germaine,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobToreador));
        t.resolveCurrentActionUnblocked();
        CombatView germCombat = t.currentCombat();
        assertThat(germCombat.strikeRestrictionReason(bobToreador.id(),
                StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                        .weaponCardId(bobSword.id())
                        .allowedRanges(CombatRange.CLOSE)
                        .build())).isPresent();
        germCombat.enterEndOfCombat();
        t.finishCombat();

        // Count Germaine (ADV) (200293) [MERGED]: 1 optional press each combat
        germaineAdv.set(Attributes.MERGED, true);
        CombatView advCombat = t.startCombatAtStep(germaineAdv, bobToreador, CombatStep.PRESS, alice);
        var advEff = advCombat.attachedEffects().stream()
                .filter(e -> "200293:combat".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.press(alice, advEff.id(), "200293:press", PressDirection.CONTINUE);
        assertThat(advCombat.pressContinues()).isTrue();
        advCombat.enterEndOfCombat();
        t.finishCombat();

        // Daliah (200308): entering combat grants +1 blood
        int dalBefore = daliah.blood();
        CombatView dalCombat = t.startCombatAtStep(daliah, bobToreador, CombatStep.BEFORE_RANGE, alice);
        assertThat(daliah.blood()).isEqualTo(dalBefore + 1);
        dalCombat.enterEndOfCombat();
        t.finishCombat();

        // Dmitri Borodin (200350): once/combat burn 1 blood prevent all strike damage
        CombatView dmitriCombat = t.startCombatAtStep(dmitri, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(dmitriCombat.attachedEffects().stream()
                .flatMap(e -> e.definition().preventionSpecs().stream())
                .anyMatch(s -> "200350:prevent_all".equals(s.grantId()) && s.bloodCost() == 1 && s.amount() >= 99))
                .isTrue();
        dmitriCombat.enterEndOfCombat();
        t.finishCombat();

        // Dominique Santo Paulo (200359): +1 strength vs Nosferatu
        CombatView domCombat = t.startCombatAtStep(dominique, bobNosferatu, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), domCombat, dominique.id())).isEqualTo(1);
        domCombat.enterEndOfCombat();
        t.finishCombat();

        // Don Michael Antonio Giovanni (200363): no S:CE, no press to end, +1 strength after round 1
        CombatView donCombat = t.startCombatAtStep(donMichael, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(donCombat.strikeRestrictionReason(donMichael.id(),
                StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build())).isPresent();
        assertThat(donCombat.isPressToEndForbidden(donMichael.id())).isTrue();
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), donCombat, donMichael.id())).isZero();
        donCombat.set(Attributes.COMBAT_ROUND, 2);
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), donCombat, donMichael.id())).isEqualTo(1);
        donCombat.enterEndOfCombat();
        t.finishCombat();

        // Dr. John Dee (200377): Ventrue in combat with John cannot strike: combat ends
        CombatView johnCombat = t.startCombatAtStep(drJohn, bobVentrue, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(johnCombat.strikeRestrictionReason(bobVentrue.id(),
                StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build())).isPresent();
        johnCombat.enterEndOfCombat();
        t.finishCombat();

        // Echo (200399): +1 strength vs Red List minion
        CombatView echoCombat = t.startCombatAtStep(echo, bobRedList, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), echoCombat, echo.id())).isEqualTo(1);
        echoCombat.enterEndOfCombat();
        t.finishCombat();

        // Elihu (200409): +2 melee weapon damage AND melee weapon strikes cannot be dodged!
        CombatView elihuCombat = t.startCombatAtStep(elihu, bobRedList, CombatStep.CHOOSE_STRIKES, alice);
        int bobRedBlood = bobRedList.blood();
        t.chooseWeaponStrike(alice, sword);
        t.chooseStrike(bob, StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);
        // Bastard Sword (strength 1 + 1 = 2 dmg) + Elihu (+2 dmg) = 4 dmg, ignoring Bob's dodge!
        assertThat(bobRedList.blood()).isEqualTo(bobRedBlood - 4);
        elihuCombat.enterEndOfCombat();
        t.finishCombat();

        // Eugene (200441): once/combat strike: dodge
        CombatView eugCombat = t.startCombatAtStep(eugene, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        t.playAction(alice, "200441:dodge", eugene, eugene);
        assertThat(eugCombat.legalStrikeCandidates(eugene.id()).stream()
                .anyMatch(sc -> sc.kind() == StrikeKind.DODGE)).isTrue();
        eugCombat.enterEndOfCombat();
        t.finishCombat();

        // Fakir al Sidi (200455): 1 optional press each combat
        CombatView fakCombat = t.startCombatAtStep(fakir, bobToreador, CombatStep.PRESS, alice);
        var fakEff = fakCombat.attachedEffects().stream()
                .filter(e -> "200455:combat".equals(e.definition().id()))
                .findFirst().orElseThrow();
        t.press(alice, fakEff.id(), "200455:press", PressDirection.CONTINUE);
        assertThat(fakCombat.pressContinues()).isTrue();
        fakCombat.enterEndOfCombat();
        t.finishCombat();

        // Francis Milliner (200475): +1 strength vs Toreador
        CombatView franCombat = t.startCombatAtStep(francis, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(VampireSpecialRules.handStrikeDamageBonus(t.game(), franCombat, francis.id())).isEqualTo(1);
        franCombat.enterEndOfCombat();
        t.finishCombat();

        // Ganhuru (200493): prevent 1 non-aggravated damage each combat
        CombatView ganCombat = t.startCombatAtStep(ganhuru, bobToreador, CombatStep.CHOOSE_STRIKES, alice);
        assertThat(ganCombat.attachedEffects().stream()
                .flatMap(e -> e.definition().preventionSpecs().stream())
                .anyMatch(s -> "200493:prevent".equals(s.grantId()) && s.amount() == 1))
                .isTrue();
        ganCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void referendumAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(alice, CARD_FILLER);
            t.spawnHandCard(bob, CARD_FILLER);
        }

        CardView fabrizia = t.spawnVampire(alice, "200452", 4);
        CardView drJohn = t.spawnVampire(alice, "200377", 9);
        CardView fakir = t.spawnVampire(bob, "200455", 11);
        CardView gravitnir = t.spawnVampire(bob, "200535", 10);
        t.game().reconcile();

        // Fabrizia Contreraz (200452): Sabbat Archbishop; -2 votes while prey (Bob) controls no ready Camarilla
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), fabrizia)).isTrue();
        assertThat(VampireSpecialRules.minionReferendumVoteBonus(
                t.game(), Mockito.mock(ReferendumView.class), fabrizia)).isEqualTo(-2);
        CardView bobCam = t.spawnVampire(bob, VAMP_TOREADOR, 3);
        t.game().reconcile();
        assertThat(VampireSpecialRules.minionReferendumVoteBonus(
                t.game(), Mockito.mock(ReferendumView.class), fabrizia)).isZero();
        bobCam.burn();

        // Referendum 1: Dr. John Dee discards [tha] card for +2 votes; Gravitnir burns 1 blood to force acting vamp to abstain
        t.enterMinionPhase(alice);
        CardView thaCard = t.spawnHandCard(alice, CARD_THEFT_VITAE);
        CardView pol1 = t.spawnHandCard(alice, CARD_POLITICAL);
        String polId = t.game().cards().byId(CARD_POLITICAL)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, polId, drJohn, pol1);
        t.resolveCurrentActionUnblocked();
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);

        ReferendumView ref1 = t.currentReferendum();
        int johnBaseVotes = ref1.totalVotesForMinion(drJohn);
        t.playAction(alice, "200377:discard_tha_votes", drJohn, drJohn,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, thaCard));
        assertThat(thaCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref1.totalVotesForMinion(drJohn)).isEqualTo(johnBaseVotes + 2);

        // Alice casts votes with Dr. John Dee (2 Prince + 2 discard = 4), then Gravitnir burns 1 blood to force abstain!
        t.castVotes(alice, drJohn, VoteSide.FOR, 4);
        assertThat(ref1.castVotesFor()).isEqualTo(4);
        int gravBlood = gravitnir.blood();
        t.playAction(bob, "200535:force_abstain", gravitnir, gravitnir);
        assertThat(gravitnir.blood()).isEqualTo(gravBlood - 1);
        assertThat(ref1.isMinionAbstaining(drJohn.id())).isTrue();
        assertThat(ref1.castVotesFor()).isZero();

        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.resolveCurrentActionUnblocked();

        // Referendum 2: Fakir al Sidi burns 3 blood before votes/ballots are cast to fail the referendum!
        CardView pol2 = t.spawnHandCard(alice, CARD_POLITICAL);
        t.playAction(alice, polId, fabrizia, pol2);
        t.resolveCurrentActionUnblocked();
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);

        ReferendumView ref2 = t.currentReferendum();
        int fakirBlood = fakir.blood();
        t.playAction(bob, "200455:fail_referendum", fakir, fakir);
        assertThat(fakir.blood()).isEqualTo(fakirBlood - 3);
        assertThat(ref2.outcome()).contains(ReferendumOutcome.FAILED);
    }
}
