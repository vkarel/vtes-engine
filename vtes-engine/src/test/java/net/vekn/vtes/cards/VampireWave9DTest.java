package net.vekn.vtes.cards;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 9D Group 5 crypt vampires (20 special-text Group 5 vampires:
 * {@code 201516}, {@code 200912}, {@code 201092}, {@code 201105}, {@code 201109}, {@code 201519},
 * {@code 201235}, {@code 201282}, {@code 201284}, {@code 201332}, {@code 201336}, {@code 200127},
 * {@code 200968}, {@code 201361}, {@code 201385}, {@code 201409}, {@code 201410}, {@code 201459},
 * {@code 201462}, {@code 201470}, plus {@code 201211} Rusticus Flight trait).
 */
class VampireWave9DTest {

    private static final String ALLY_WRAITH = "100719";        // Felix "Fix" Hessian (Wraith, 2 pool)
    private static final String CARD_HG_UNIQUE = "100015";     // Academic Hunting Ground (unique HG)
    private static final String CARD_BLOOD_DOLL = "100199";    // Blood Doll (Master, 1 pool, targets vamp)
    private static final String CARD_LOCATION = "100037";      // Alamut (Master Location)
    private static final String CARD_IR_GOGGLES = "101007";    // IR Goggles (Electronic Equipment)
    private static final String CARD_MAGNUM = "100001";        // .44 Magnum (Equipment)
    private static final String CARD_POLITICAL = "101053";     // Kine Resources Contested
    private static final String VAMP_KIEV = "200319";          // Danylo (Kiev circle Blood Brother)
    private static final String VAMP_LUDMIJLA = "200879";      // Ludmijla Rakoczy
    private static final String VAMP_GIOVANNI = "200344";      // Diego Giovanni (Giovanni)
    private static final String VAMP_CAP3 = "200080";          // Andre LeRoux (cap 3)
    private static final String VAMP_CAP8 = "200131";          // Ariadne (cap 8)

    @Test
    void ladyVadislavaMarciaPaoloPavloAndPentweretWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vadislava = t.spawnVampire(t.alice(), "201516", 9);
        CardView marcia = t.spawnVampire(t.alice(), "200912", 9);
        CardView paolo = t.spawnVampire(t.alice(), "201092", 4);
        CardView pavlo = t.spawnVampire(t.alice(), "201105", 4);
        CardView kievBro = t.spawnVampire(t.alice(), VAMP_KIEV, 1);
        CardView pentweret = t.spawnVampire(t.alice(), "201109", 9);
        CardView bobCap8 = t.spawnVampire(t.bob(), VAMP_CAP8, 8);
        CardView bobCap3 = t.spawnVampire(t.bob(), VAMP_CAP3, 3);
        CardView bobGio = t.spawnVampire(t.bob(), VAMP_GIOVANNI, 8);
        t.game().reconcile();
        t.pushAndHandle(Events.checkGameState());

        // Paolo Sardenzo: gains 1 blood when a wraith enters play; Giovanni get +1 intercept vs Paolo
        int paoloBloodBefore = paolo.blood();
        t.spawnAlly(t.bob(), ALLY_WRAITH, 2);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(paolo.blood()).isEqualTo(paoloBloodBefore + 1);
        t.enterMinionPhase(t.alice());
        ActionView paoloBleed = t.declareBleed(t.alice(), paolo);
        assertThat(ActionModifier.actorInterceptDelta(t.game(), paoloBleed, paolo, bobGio)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Pavlo: unlock phase moves 1 blood to a ready Kiev circle Blood Brother
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "201105:kiev_blood_transfer", t.alice(), pavlo,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, kievBro));
        assertThat(pavlo.blood()).isEqualTo(3);
        assertThat(kievBro.blood()).isEqualTo(2);

        // Lady Vadislava: burn 1 blood to make hand strikes aggravated this round
        CombatView vadCombat = t.startCombatAtStep(vadislava, bobCap8, CombatStep.BEFORE_STRIKES, t.alice());
        t.playAction(t.alice(), "201516:agg_hand", t.alice(), vadislava);
        assertThat(vadislava.blood()).isEqualTo(8);
        assertThat(vadCombat.handStrikeDamageType(vadislava.id())).isEqualTo(DamageType.AGGRAVATED);
        t.resolveHandStrikeCombat();
        assertThat(bobCap8.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);
        bobCap8.set(Attributes.REGION, Region.READY);
        bobCap8.set(Attributes.BLOOD, 8);

        // Marcia Felicia Licinia: burn 1 blood to strike: dodge (auto-declares dodge strike!)
        t.startCombatAtStep(marcia, bobCap8, CombatStep.CHOOSE_STRIKES, t.alice());
        int marciaBloodBefore = marcia.blood();
        t.playAction(t.alice(), "200912:dodge_ability", marcia, marcia);
        assertThat(marcia.blood()).isEqualTo(marciaBloodBefore - 1);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(marcia.blood()).isEqualTo(marciaBloodBefore - 1);

        // Pentweret: in combat with cap <= 3 vampire, burn 2 blood to strike: steal that minion
        t.startCombatAtStep(pentweret, bobCap3, CombatStep.CHOOSE_STRIKES, t.alice());
        int pentBloodBefore = pentweret.blood();
        t.playAction(t.alice(), "201109:steal_strike_ability", pentweret, pentweret);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(pentweret.blood()).isEqualTo(pentBloodBefore - 3); // 2 blood cost + 1 hand strike
        assertThat(bobCap3.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void rurikSantaleousShemtiShilohAndSynnerGWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView rurik = t.spawnVampire(t.alice(), "201519", 6);
        CardView santaleous = t.spawnVampire(t.alice(), "201235", 9);
        CardView shiloh = t.spawnVampire(t.alice(), "201284", 6);
        CardView synnerG = t.spawnVampire(t.alice(), "201332", 5);
        CardView rusticus = t.spawnVampire(t.alice(), "201211", 4);
        CardView shemti = t.spawnVampire(t.bob(), "201282", 9);
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_CAP3, 3);
        CardView bobMaster = t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        CardView irGoggles = t.spawnHandCard(t.alice(), CARD_IR_GOGGLES);
        t.game().reconcile();

        // Rusticus has Flight
        assertThat(CardRequirements.vampireWith("fli").test(t.game(), rusticus)).isTrue();

        // Rurik Rakoczy: +1 bleed only while Ludmijla is ready + optional press each combat
        assertThat(rurik.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t.spawnVampire(t.bob(), VAMP_LUDMIJLA, 7);
        assertThat(rurik.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        CombatView rurikCombat = t.startCombatAtStep(rurik, bobYoung, CombatStep.PRESS, t.alice());
        t.pressFromEffect(t.alice(), "201519:combat", "201519:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(rurikCombat.round()).isEqualTo(2);
        t.resolveHandStrikeCombat();
        bobYoung.set(Attributes.REGION, Region.READY);
        bobYoung.set(Attributes.BLOOD, 3);

        // Santaleous: +1 bleed per unique hunting ground in play; burn 3 blood to cancel master card
        assertThat(santaleous.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t.spawnInPlayCard(t.bob(), CARD_HG_UNIQUE);
        assertThat(santaleous.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        t.enterMasterPhase(t.bob(), 1);
        t.chooseAction(t.bob(), bobMaster.card().gameActionIds().getFirst(), t.bob(), bobMaster);
        t.provideArg(t.bob(), Attributes.TARGET_MINION, bobYoung.id().toString());
        int santBloodBefore = santaleous.blood();
        t.playAction(t.alice(), "201235:cancel_master", t.alice(), santaleous);
        t.passCancelWindow();
        assertThat(santaleous.blood()).isEqualTo(santBloodBefore - 3);
        assertThat(bobMaster.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Shiloh Marie: mandatory unlock-phase 1 damage to another controlled vampire + rush younger
        t.enterUnlockPhase(t.alice());
        int rurikBloodBefore = rurik.blood();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "201284:unlock_damage", t.alice(), shiloh,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, rurik));
        assertThat(rurik.blood()).isEqualTo(rurikBloodBefore - 1);

        // Shiloh rushes younger vampire; Shemti (ready unlocked) deals 1 environmental damage after resolution!
        t.enterMinionPhase(t.alice());
        int shilohBloodBefore = shiloh.blood();
        t.playAction(t.alice(), "201284:enter_combat", shiloh, shiloh,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobYoung));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();
        assertThat(shiloh.blood()).isLessThan(shilohBloodBefore - 1); // combat hand strike + Shemti 1 dmg
        assertThat(shemti.isInPlay()).isTrue();

        // Synner-G: unlocks optionally during POST_ACTION after equipping with an electronic equipment (IR Goggles)
        t.playAction(t.alice(), irGoggles.card().gameActionIds().getFirst(), synnerG, irGoggles);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(synnerG.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(t.alice(), "201332:equip_unlock", t.alice(), synnerG);
        t.passActionImpulse(t.alice());
        assertThat(synnerG.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Outside POST_ACTION, Synner-G cannot unlock
        synnerG.set(Attributes.LOCKED, true);
        assertThat(t.alice().gameActionEntries().stream()
                .filter(e -> "201332:equip_unlock".equals(e.definition().id()))
                .anyMatch(e -> e.definition().isUsable(t.game(), synnerG, t.alice())))
                .isFalse();
    }

    @Test
    void talbotTheArcadianTheMedicThemistoclesAndToyWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView talbot = t.spawnVampire(t.alice(), "201336", 7);
        CardView arcadian = t.spawnVampire(t.alice(), "200127", 8);
        CardView medic = t.spawnVampire(t.alice(), "200968", 3);
        CardView themistocles = t.spawnVampire(t.alice(), "201361", 8);
        CardView toy = t.spawnVampire(t.alice(), "201385", 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAP8, 8);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        CardView masterInHand = t.spawnHandCard(t.alice(), CARD_LOCATION);
        t.game().reconcile();

        // Toy: cannot act and cannot block
        t.enterMinionPhase(t.alice());
        assertThatThrownBy(() -> t.declareBleed(t.alice(), toy))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, bobVamp, toy)).isTrue();

        // The Medic: burn The Edge during your turn to add 1 blood to controlled Anarch
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200968:burn_edge_blood", t.alice(), medic,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, medic));
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(medic.blood()).isEqualTo(4);

        // The Arcadian: +1 stealth, +1 bleed (2 total) Ⓓ bleed costing 1 blood
        int arcBlood = arcadian.blood();
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "200127:special_bleed", arcadian, arcadian);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(arcadian.blood()).isEqualTo(arcBlood - 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);

        // Themistocles: burn opponent's location as Ⓓ action costing 1 blood
        int themBlood = themistocles.blood();
        t.playAction(t.alice(), "201361:burn_location", themistocles, themistocles,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(themistocles.blood()).isEqualTo(themBlood - 1);
        assertThat(bobLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Talbot: discard a master card to enter combat as +1 stealth Ⓓ action
        t.playAction(t.alice(), "201336:discard_master_rush", talbot, talbot,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, masterInHand),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(masterInHand.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.resolveHandStrikeCombat();
    }

    @Test
    void undeleUnmadaVoloWalkerGrimesAndWilliamThorbeckeWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView undele = t.spawnVampire(t.alice(), "201409", 9);
        CardView unmada = t.spawnVampire(t.alice(), "201410", 10);
        CardView volo = t.spawnVampire(t.alice(), "201459", 2);
        CardView walker = t.spawnVampire(t.alice(), "201462", 1);
        CardView william = t.spawnVampire(t.alice(), "201470", 10);
        CardView ashMinion1 = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView ashMinion2 = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        t.alice().discardCard(ashMinion1);
        t.alice().discardCard(ashMinion2);
        CardView bloodDoll = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Unmada: +1 hand size (7 -> 8) and +1 discard phase action (1 -> 2) while ready
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        // Walker Grimes: master card played by controller targeting Walker costs +1 pool (Blood Doll 0 -> 1)
        t.enterMasterPhase(t.alice(), 1);
        int alicePoolBefore = t.alice().pool();
        t.playMaster(t.alice(), bloodDoll, CardTestHarness.Arg.of(Attributes.TARGET_MINION, walker));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);

        // Volo: -1 stealth when hunting (base 1 - 1 = 0)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, volo, null);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Undele: +1 stealth political action retrieving 2 minion cards from ash heap to hand
        t.playAction(t.alice(), "201409:retrieve_two_minion_cards", undele, undele);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, ashMinion1.id() + "," + ashMinion2.id());
        t.resolveReferendumFor(t.alice(), undele);
        assertThat(ashMinion1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(ashMinion2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);

        // Unmada (+1 discard action -> 2) & William Thorbecke (burn 2 blood to unlock controlled minion)
        t.enterDiscardPhase(t.alice());
        assertThat(t.alice().optionalInteger(Attributes.DISCARD_ACTIONS, 0)).isEqualTo(2);
        int willBlood = william.blood();
        t.playAction(t.alice(), "201470:discard_unlock_minion", t.alice(), william,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, undele));
        assertThat(william.blood()).isEqualTo(willBlood - 2);
        assertThat(undele.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(unmada.isInPlay()).isTrue();
    }
}
