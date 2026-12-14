package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsNtoO;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;
import net.vekn.vtes.cards.crypt.CryptCardsSaToSe;
import net.vekn.vtes.cards.crypt.CryptCardsUtoV;
import net.vekn.vtes.cards.crypt.CryptCardsWtoZ;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 13F Group 5 vampires (final 14 G5 vampires — completes Group 5 to 100%):
 * {@code 201048}, {@code 201083}, {@code 201118}, {@code 201129}, {@code 201138},
 * {@code 201267}, {@code 201315}, {@code 201320}, {@code 200242}, {@code 200385},
 * {@code 201429}, {@code 201446}, {@code 201482}, {@code 201504}.
 */
class VampireWave13FTest {

    private static final String CARD_TREATY_OF_LAIBACH = "102018";
    private static final String CARD_ARCANE_LIBRARY = "100081";
    private static final String CARD_ENHANCED_SENSES = "100644";
    private static final String CARD_BREATH_OF_DRAGON = "100250";
    private static final String CARD_THEFT_OF_VITAE = "101966";
    private static final String CARD_RUTORS_HAND = "101664";
    private static final String CARD_ALLY_CARLTON = "100298";
    private static final String CARD_RAVEN_SPY = "101550";
    private static final String VAMP_CAMARILLA = "200080";  // Andre LeRoux (Camarilla)
    private static final String VAMP_TREMERE = "200253";    // Cassandra, Magus Prime (Tremere)

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return subject.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, subject));
    }

    @Test
    void nergalOndinePhaedymePorphyrionQawiyyaSergeiStephenAndStrohmannWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 1. Nergal (201048): once/turn reduce blood cost of a card he plays by 1 via PAY_COST
        CardView nergal = t.spawnVampire(alice, "201048", 10);
        CardView rutor = t.spawnHandCard(alice, CARD_RUTORS_HAND);
        CostModifier.CostContext nergalCtx = new CostModifier.CostContext(
                t.game(), t.env().cards().byId(CARD_RUTORS_HAND), rutor,
                GameActionType.ACTION, nergal, alice, null, 2, 0, 0, 0);
        assertThat(CryptCardsNtoO.nergalAlternateCostSource().availableBloodContribution(nergalCtx, 0))
                .isEqualTo(1);
        Entity nergalPay = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "2")
                .attribute(Attributes.POOL_COST_REMAINING, "0")
                .attribute(Attributes.COST_PAYING_PLAYER, alice.id())
                .attribute(Attributes.COST_PAYING_MINION, nergal.id())
                .attribute(Attributes.COST_SOURCE_CARD, rutor.id())
                .build();
        t.game().registerEntity(nergalPay);
        t.game().view().set(Attributes.GAME_ACTION, nergalPay.id());
        t.game().view().setWindow(GameWindow.PAY_COST);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, nergal, "201048:reduce_blood_cost", alice)).isTrue();
        t.playAction(alice, "201048:reduce_blood_cost", alice, nergal);
        // Nergal reduced 2 blood -> 1 blood, and PAY_COST auto-paid the remaining 1 blood from Nergal and closed
        assertThat(nergal.blood()).isEqualTo(9);
        assertThat(t.game().hasView(nergalPay.id())).isFalse();
        assertThat(isProvidedUsable(t, nergal, "201048:reduce_blood_cost", alice)).isFalse();
        assertThat(CryptCardsNtoO.nergalAlternateCostSource().availableBloodContribution(nergalCtx, 0))
                .isZero();
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // 2. Ondine "Boudicca" Sinclair (201083): while controller has The Edge, +1 stealth when bleeding
        CardView ondine = t.spawnVampire(alice, "201083", 9);
        t.enterMinionPhase(alice);
        t.game().view().setEdgeHolder(bob.id());
        ActionView ondBleedNoEdge = t.declareBleed(alice, ondine);
        assertThat(ondBleedNoEdge.stealth()).isZero();
        t.game().view().clearCurrentAction();
        t.game().removeEntity(ondBleedNoEdge.id());
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        t.game().view().setEdgeHolder(alice.id());
        ActionView ondBleedEdge = t.declareBleed(alice, ondine);
        assertThat(ondBleedEdge.stealth()).isEqualTo(1);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(ondBleedEdge.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // 3. Phaedyme (201118): Independent; +1 stealth when bleeding Methuselah controlling ready Camarilla vampire
        CardView phaedyme = t.spawnVampire(alice, "201118", 10);
        assertThat(phaedyme.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);
        CardView bobCam = t.spawnVampire(bob, VAMP_CAMARILLA, 3);
        ActionView phBleed = t.declareBleed(alice, phaedyme);
        assertThat(phBleed.stealth()).isEqualTo(1);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(phBleed.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // 4. Porphyrion (201129): on entering play, optional search library for Treaty of Laibach (102018)
        CardView treaty = t.spawnLibraryCard(alice, CARD_TREATY_OF_LAIBACH);
        CardView porphyrion = t.spawnVampire(alice, "201129", 9);
        alice.reconcile();
        t.pushAndHandle(Events.checkGameState());
        assertThat(isProvidedUsable(t, porphyrion, "201129:search_treaty", alice)).isTrue();
        t.playAction(alice, "201129:search_treaty", alice, porphyrion);
        assertThat(treaty.region()).isEqualTo(Region.HAND);
        assertThat(porphyrion.optionalString(CryptCardsPtoQ.PORPHYRION_REVEALED_CARD))
                .contains(treaty.id().toString());
        assertThat(isProvidedUsable(t, porphyrion, "201129:search_treaty", alice)).isFalse();

        // 5. Qawiyya el-Ghaduba (201138): once/minion phase burn 2 blood to unlock
        CardView qawiyya = t.spawnVampire(alice, "201138", 9);
        qawiyya.set(Attributes.LOCKED, true);
        int qBefore = qawiyya.blood();
        assertThat(isProvidedUsable(t, qawiyya, "201138:minion_unlock", alice)).isTrue();
        t.playAction(alice, "201138:minion_unlock", alice, qawiyya);
        assertThat(qawiyya.blood()).isEqualTo(qBefore - 2);
        assertThat(qawiyya.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        qawiyya.set(Attributes.LOCKED, true);
        assertThat(isProvidedUsable(t, qawiyya, "201138:minion_unlock", alice)).isFalse();

        // 6. Sergei Voshkov, The Eye (201267): when blocking, look at acting player's hand & burn 1 blood to discard 1 Action card
        CardView sergei = t.spawnVampire(bob, "201267", 10);
        CardView aliceAction = t.spawnHandCard(alice, CARD_RUTORS_HAND);
        ActionView bleedForSergei = t.declareBleed(alice, porphyrion);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(bob, sergei);
        t.passActionImpulse(bob);
        t.declareBlocked(alice);
        int sergeiBefore = sergei.blood();
        assertThat(isProvidedUsable(t, sergei, "201267:block_discard_action", bob)).isTrue();
        t.playAction(bob, "201267:block_discard_action", bob, sergei,
                Arg.of(Attributes.TARGET_CARD, aliceAction));
        assertThat(sergei.blood()).isEqualTo(sergeiBefore - 1);
        assertThat(aliceAction.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sergei.optionalString(CryptCardsSaToSe.SERGEI_REVEALED_HAND)).isPresent();
        t.game().view().clearCurrentAction();
        t.game().removeEntity(bleedForSergei.id());

        // 7. Stephen Bateson (201315): +1 bleed against Methuselah controlling ready Tremere
        CardView stephen = t.spawnVampire(alice, "201315", 6);
        CardView bobTremere = t.spawnVampire(bob, VAMP_TREMERE, 10);
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        ActionView stBleed = t.declareBleed(alice, stephen);
        assertThat(stBleed.bleedAmount()).isEqualTo(2);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(stBleed.id());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        assertThat(bobTremere.region()).isEqualTo(Region.READY);

        // 8. Strohmann (201320): while acting, reaction cards requiring [aus] cost +1 blood
        CardView strohmann = t.spawnVampire(alice, "201320", 9);
        CardView sensesCard = t.spawnHandCard(bob, CARD_ENHANCED_SENSES);
        ActionView strohAct = t.declareBleed(alice, strohmann);
        CostModifier.CostContext ausReactCtx = new CostModifier.CostContext(
                t.game(), t.env().cards().byId(CARD_ENHANCED_SENSES), sensesCard,
                GameActionType.REACTION, bobCam, bob, null, 0, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(ausReactCtx).bloodCost()).isEqualTo(1);
        t.game().view().clearCurrentAction();
        t.game().removeEntity(strohAct.id());
    }

    @Test
    void capuchinDraconVasiliyVidalXipeAndZeliosWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        // 9. The Capuchin (200242): +2 hand size while ready; if burned -> owner's uncontrolled & +3 transfers next influence phase
        int handBefore = alice.effectiveHandSize();
        CardView capuchin = t.spawnVampire(alice, "200242", 11);
        assertThat(alice.effectiveHandSize()).isEqualTo(handBefore + 2);
        capuchin.burn(Region.ASH_HEAP);
        t.game().handleAllEvents();
        assertThat(capuchin.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(alice.effectiveHandSize()).isEqualTo(handBefore);
        assertThat(alice.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0)).isEqualTo(3);

        // 10. The Dracon (200385): Flight; [vic] -1 blood; +1 dmg and +1 steal on ranged strikes
        CardView dracon = t.spawnVampire(alice, "200385", 11);
        assertThat(dracon.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        CardView breathCard = t.spawnHandCard(alice, CARD_BREATH_OF_DRAGON);
        CostModifier.CostContext vicCtx = new CostModifier.CostContext(
                t.game(), t.env().cards().byId(CARD_BREATH_OF_DRAGON), breathCard,
                GameActionType.COMBAT, dracon, alice, null, 1, 0, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(vicCtx).bloodCost()).isZero();
        CardView bobVamp = t.spawnVampire(bob, VAMP_CAMARILLA, 3);
        CombatView draconCombat = t.startStandaloneCombat(dracon, bobVamp);
        StrikeDefinition rangedStrike = StrikeDefinition.builder("test:ranged", StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .build();
        assertThat(net.vekn.vtes.effects.CombatModifier.effectStrikeDamageBonus(t.game(), draconCombat, dracon, rangedStrike))
                .isEqualTo(1);
        CardView theftCard = t.spawnHandCard(alice, CARD_THEFT_OF_VITAE);
        assertThat(net.vekn.vtes.effects.CombatModifier.stealBloodStrikeBonus(t.game(), dracon, theftCard, CARD_THEFT_OF_VITAE))
                .isEqualTo(1);
        draconCombat.enterEndOfCombat();
        t.finishCombat();

        // 11. Vasiliy Vasilevich (201429): optional unlock in POST_ACTION after successfully bleeding prey
        CardView vasiliy = t.spawnVampire(alice, "201429", 8);
        t.enterMinionPhase(alice);
        t.declareBleed(alice, vasiliy);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(vasiliy.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, vasiliy, "201429:post_bleed_unlock", alice)).isTrue();
        t.playAction(alice, "201429:post_bleed_unlock", alice, vasiliy);
        assertThat(vasiliy.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();

        // 12. Vidal Jarbeaux (201446): once per requirement per game, meet clan/sect/title/non-infernal trait
        CardView vidal = t.spawnVampire(alice, "201446", 8);
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), vidal)).isFalse();
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "clan:Ventrue"));
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), vidal)).isTrue();
        // Claiming a title also satisfies its underlying sect and isTitled
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "title:ARCHBISHOP"));
        assertThat(CardRequirements.isTitled().test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.hasTitle(Title.ARCHBISHOP).test(t.game(), vidal)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), vidal)).isTrue();
        // Claiming a non-infernal trait works; already-used requirement cannot be chosen again
        t.playAction(alice, "201446:claim_requirement", alice, vidal,
                Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "trait:blackHand"));
        assertThat(CardRequirements.isBlackHand().test(t.game(), vidal)).isTrue();
        vidal.set(CryptCardHelpers.VIDAL_ACTIVE_REQUIREMENT, (String) null);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> t.playAction(alice, "201446:claim_requirement",
                alice, vidal, Arg.of(CryptCardsUtoV.VIDAL_CLAIM_OPTION, "trait:blackHand")));
        t.game().view().currentGameAction().ifPresent(t.game()::removeGameAction);
        assertThat(CardRequirements.isBlackHand().test(t.game(), vidal)).isFalse();

        // 13. Xipe Totec (201482): +1 stealth D action costing 1 blood to steal an ally or retainer
        CardView xipe = t.spawnVampire(alice, "201482", 9);
        CardView bobAlly = t.spawnAlly(bob, CARD_ALLY_CARLTON, 3);
        CardView bobRetainer = t.attachInPlayCard(bob, bobVamp, CARD_RAVEN_SPY);
        t.game().reconcile();
        int xipeBefore = xipe.blood();
        t.playAction(alice, "201482:steal_ally_or_retainer", xipe, xipe,
                Arg.of(Attributes.TARGET_CARD, bobAlly));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(xipe.blood()).isEqualTo(xipeBefore - 1);
        assertThat(bobAlly.controllerId()).isEqualTo(alice.id());
        t.advanceToNextUnlock(alice);
        t.enterMinionPhase(alice);
        t.playAction(alice, "201482:steal_ally_or_retainer", xipe, xipe,
                Arg.of(Attributes.TARGET_CARD, bobRetainer));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRetainer.attachedToId()).contains(xipe.id());
        assertThat(bobRetainer.controllerId()).isEqualTo(alice.id());

        // 14. Zelios (201504): while ready, lock Zelios to pay location pool cost with his blood instead
        CardView zelios = t.spawnVampire(alice, "201504", 8);
        CardView arcaneLib = t.spawnHandCard(alice, CARD_ARCANE_LIBRARY);
        t.advanceToNextUnlock(alice);
        t.enterMasterPhase(alice, 1);
        int alicePoolBefore = alice.pool();
        int zeliosBefore = zelios.blood();
        CostModifier.CostContext locCtx = new CostModifier.CostContext(
                t.game(), t.env().cards().byId(CARD_ARCANE_LIBRARY), arcaneLib,
                GameActionType.MASTER, null, alice, null, 0, 2, 0, 0);
        assertThat(CryptCardsWtoZ.zeliosAlternateCostSource().availablePoolContribution(locCtx, 0))
                .isEqualTo(8);
        Entity zeliosPay = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.GAME_ACTION_ID, CardCostCalculator.PAY_COST_ACTION_ID)
                .attribute(Attributes.BLOOD_COST_REMAINING, "0")
                .attribute(Attributes.POOL_COST_REMAINING, "2")
                .attribute(Attributes.COST_PAYING_PLAYER, alice.id())
                .attribute(Attributes.COST_SOURCE_CARD, arcaneLib.id())
                .build();
        t.game().registerEntity(zeliosPay);
        t.game().view().set(Attributes.GAME_ACTION, zeliosPay.id());
        t.game().view().setWindow(GameWindow.PAY_COST);
        t.game().reconcile();
        assertThat(isProvidedUsable(t, zelios, "201504:pay_location_pool", alice)).isTrue();
        t.playAction(alice, "201504:pay_location_pool", alice, zelios);
        assertThat(zelios.blood()).isEqualTo(zeliosBefore - 2);
        assertThat(zelios.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(alice.pool()).isEqualTo(alicePoolBefore);
        assertThat(List.of(Phase.MASTER)).isNotEmpty();
    }
}
