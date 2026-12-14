package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Unit and integration tests for Batch V-1 (14 Crypt Vampires from {@code two-player-allowed-cards.txt}).
 */
class TwoPlayerVampiresBatch1Test {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            PlayerView bob) {
    }

    private static Table createTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, Integer.toString(Constants.HAND_SIZE));
        bobE.set(Attributes.HAND_SIZE, Integer.toString(Constants.HAND_SIZE));
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                game.getView(bobE.id(), PlayerView.class));
    }

    private static Entity registerReadyVampire(Table t, String cardId, PlayerView owner) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, "5");
        t.game().registerEntity(e);
        return e;
    }

    @Test
    void handSizeVampiresGrantBonusOnlyWhenReadyAndUncontested() {
        Table t = createTable();
        Entity andre = registerReadyVampire(t, "200081", t.alice());
        Entity carmelita = registerReadyVampire(t, "201625", t.alice());
        Entity abraham = registerReadyVampire(t, "201634", t.alice());
        t.game().reconcile();

        // 7 + 2 (André) + 1 (Carmelita) + 1 (Abraham) = 11
        assertThat(t.alice().handSize()).isEqualTo(Constants.HAND_SIZE + 4);

        // Moving André to torpor removes his +2
        t.game().getView(andre.id()).moveTo(Region.TORPOR);
        assertThat(t.alice().handSize()).isEqualTo(Constants.HAND_SIZE + 2);

        // Contesting Carmelita removes her +1
        t.game().getView(carmelita.id()).set(Attributes.CONTESTED, true);
        assertThat(t.alice().handSize()).isEqualTo(Constants.HAND_SIZE + 1);

        // Abraham can play cards requiring a Tremere
        assertThat(CardRequirements.meetsClanRequirement("Tremere")
                .test(t.game(), t.game().getView(abraham.id()))).isTrue();
    }

    @Test
    void khinAyeGrantsHandSizeWhenPredatorControlsMoreReadyMinions() {
        Table t = createTable();
        registerReadyVampire(t, "201760", t.alice());
        Entity bob1 = registerReadyVampire(t, "201625", t.bob());
        Entity bob2 = registerReadyVampire(t, "201634", t.bob());
        t.game().reconcile();

        // Bob (predator) has 2 ready minions, Alice has 1 -> +1 hand size
        assertThat(t.alice().handSize()).isEqualTo(Constants.HAND_SIZE + 1);

        // Move one of Bob's vampires to torpor -> 1 vs 1 -> no bonus
        t.game().getView(bob2.id()).moveTo(Region.TORPOR);
        assertThat(t.alice().handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(bob1).isNotNull();
    }

    @Test
    void sakuPihlajamakiGetsOneOptionalManeuverEachCombat() {
        Table t = createTable();
        Entity saku = registerReadyVampire(t, "201658", t.alice());
        Entity defender = registerReadyVampire(t, "201625", t.bob());
        t.game().reconcile();

        CombatView combat = CombatView.createStandalone(t.game(), saku.id(), defender.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(saku.id())).hasSize(1);
    }

    @Test
    void kuyenAndMaddjiReduceAllyAndRetainerCosts() {
        Table t = createTable();
        Entity kuyen = registerReadyVampire(t, "201574", t.alice());
        Entity maddji = registerReadyVampire(t, "201784", t.alice());
        t.game().reconcile();

        Card owl = t.env().cards().byId("101340"); // Animal Retainer, 1 pool
        Card wolf = t.env().cards().byId("102191"); // Animal Retainer, 1 blood
        Card bodyguard = t.env().cards().byId("102361"); // Tzimisce Retainer, 1 blood
        Card sofia = t.env().cards().byId("102267"); // Tzimisce Ally, 3 pool

        var owlCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), owl, null, GameActionType.ACTION,
                t.game().getView(kuyen.id()), t.alice(), null, 0, 1, 0, 0));
        assertThat(owlCost.poolCost()).isEqualTo(0);

        var wolfCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), wolf, null, GameActionType.ACTION,
                t.game().getView(kuyen.id()), t.alice(), null, 1, 0, 0, 0));
        assertThat(wolfCost.bloodCost()).isEqualTo(0);

        var bodyguardCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bodyguard, null, GameActionType.ACTION,
                t.game().getView(maddji.id()), t.alice(), null, 1, 0, 0, 0));
        assertThat(bodyguardCost.bloodCost()).isEqualTo(0);

        var sofiaCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), sofia, null, GameActionType.ACTION,
                t.game().getView(maddji.id()), t.alice(), null, 0, 3, 0, 0));
        assertThat(sofiaCost.poolCost()).isEqualTo(2);
    }

    @Test
    void anxoBranimiraAndDevorahApplyConditionalStatModifiers() {
        Table t = createTable();
        Entity anxo = registerReadyVampire(t, "201740", t.alice());
        Entity branimira = registerReadyVampire(t, "201667", t.alice());
        Entity devorah = registerReadyVampire(t, "201748", t.alice());
        t.game().reconcile();

        View anxoV = t.game().getView(anxo.id());
        View branV = t.game().getView(branimira.id());
        View devV = t.game().getView(devorah.id());

        // Initially no Edge and 20 pool -> base stats
        assertThat(anxoV.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        assertThat(branV.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(0);
        assertThat(devV.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(0);

        // Give Alice the Edge and drop pool to 9 then 5
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.alice().set(Attributes.POOL, 9);
        assertThat(anxoV.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(branV.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(devV.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(0);

        t.alice().set(Attributes.POOL, 5);
        assertThat(devV.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
    }

    @Test
    void neserianUressegHeshaAndDocMartinaApplyConditionalModifiers() {
        Table t = createTable();
        Entity neserian = registerReadyVampire(t, "201678", t.alice());
        Entity uresseg = registerReadyVampire(t, "201775", t.alice());
        Entity hesha = registerReadyVampire(t, "201591", t.alice());
        Entity doc = registerReadyVampire(t, "201670", t.alice());
        t.game().reconcile();

        View nesV = t.game().getView(neserian.id());
        View uresV = t.game().getView(uresseg.id());
        View heshaV = t.game().getView(hesha.id());
        View docV = t.game().getView(doc.id());

        // Neserian: 0 locations -> -1 bleed (0), +0 vote (base 0)
        assertThat(nesV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(0);
        assertThat(nesV.integerValue(Attributes.VOTES, 0).value()).isEqualTo(0);

        // Add 1 location in play -> bleed returns to 1, votes +1
        Entity loc = EntityUtils.card("100620", Region.IN_PLAY, t.alice().id(), t.alice().id());
        t.game().registerEntity(loc);
        t.game().reconcile();
        assertThat(nesV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        assertThat(nesV.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);

        // Üresség: prey (Bob) has 20 pool -> no bonus; at 10 pool -> +1 vote (from 2 base) & +1 bleed
        assertThat(uresV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        t.bob().set(Attributes.POOL, 10);
        assertThat(uresV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(uresV.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);

        // Hesha Ruhadze: attach 1 unique equipment -> +1 bleed
        assertThat(heshaV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
        Entity tarot = EntityUtils.card("101767", Region.IN_PLAY, t.alice().id(), t.alice().id());
        tarot.set(Attributes.ATTACHED_TO, hesha.id().toString());
        t.game().registerEntity(tarot);
        t.game().reconcile();
        assertThat(heshaV.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // Doc Martina: -1 blood cost when rescuing another vampire from torpor (not self or being rescued)
        assertThat(net.vekn.vtes.effects.standard.StandardGameActions.effectiveRescueCost(t.game(), docV, nesV))
                .isEqualTo(1);
        assertThat(net.vekn.vtes.effects.standard.StandardGameActions.effectiveRescueCost(t.game(), docV, docV))
                .isEqualTo(2);
        assertThat(net.vekn.vtes.effects.standard.StandardGameActions.effectiveRescueCost(t.game(), nesV, docV))
                .isEqualTo(2);
    }
}
