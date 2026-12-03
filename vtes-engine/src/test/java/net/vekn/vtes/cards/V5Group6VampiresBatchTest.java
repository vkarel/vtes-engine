package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Tests for Batch V5-2A: remaining 14 active Group 6 V5 vampires
 * (201787, 201788, 201789, 201793, 201795, 201797, 201801, 201802,
 * 201803, 201808, 201809, 201818, 201819, 201823).
 */
class V5Group6VampiresBatchTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt) {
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
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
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
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity entity = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, Integer.toString(blood));
        entity.set(Attributes.LOCKED, "false");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnCard(Table t, PlayerView owner, String cardId, Region region, int index) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(index));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnInPlayPermanent(Table t, PlayerView owner, String cardId) {
        Entity entity = EntityUtils.card(cardId, Region.IN_PLAY, owner.id(), owner.id());
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static void chooseAction(Table t, UUID ext, PlayerView player, String actionId,
            UUID subjectId, UUID providerId) {
        t.game().input().receive(ext, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(subjectId != null ? subjectId : player.id())
                .providerId(providerId)
                .build());
        t.game().handleAllEvents();
    }

    private static void provideArg(Table t, UUID ext, PlayerView player, String argName, String value) {
        t.game().input().receive(ext, ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(player.id())
                .argumentName(argName)
                .value(value)
                .build());
        t.game().handleAllEvents();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            PlayerView pv = prio.equals(t.alice().id()) ? t.alice() : t.bob();
            chooseAction(t, ext, pv, StandardGameActions.PASS_CANCEL_PRIORITY, pv.id(), null);
        }
    }

    private static void passAllActionImpulses(Table t) {
        int guard = 0;
        while (t.game().view().currentAction()
                .filter(a -> a.state() != ActionState.IN_COMBAT
                        && a.state() != ActionState.POST_ACTION
                        && a.state() != ActionState.REFERENDUM)
                .isPresent()
                && t.game().view().currentWindow() != GameWindow.POST_ACTION
                && t.game().view().currentWindow() != GameWindow.REFERENDUM_TERMS
                && guard++ < 15) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                passCancelWindow(t);
                continue;
            }
            UUID impulse = t.game().view().impulsePlayerId().orElse(null);
            if (impulse == null) {
                break;
            }
            UUID ext = impulse.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, PassActionImpulse.builder()
                    .gameId(t.game().id())
                    .playerId(impulse)
                    .build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void addisonPaynePlaysPrinceCard() {
        Table t = createTable();
        CardView addison = spawnMinion(t, t.alice(), "201787", 8);

        assertThat(CardRequirements.hasTitle(Title.PRIMOGEN).test(t.game(), addison)).isTrue();
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), addison)).isTrue();
        assertThat(CardRequirements.hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(t.game(), addison)).isTrue();

        addison.set(Attributes.CONTESTED, true);
        assertThat(CardRequirements.hasTitle(Title.PRINCE).test(t.game(), addison)).isFalse();
    }

    @Test
    void aislingSturbridgePostActionUnlock() {
        Table t = createTable();
        CardView aisling = spawnMinion(t, t.alice(), "201788", 7);
        CardView thaCard1 = spawnCard(t, t.alice(), "101223", Region.HAND, 0); // Mirror Walk [tha]
        CardView thaCard2 = spawnCard(t, t.alice(), "101386", Region.HAND, 1); // Perfect Clarity [tha]

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, aisling.id(), null);
        passAllActionImpulses(t);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        var unlockEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201788:unlock".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        chooseAction(t, t.aliceExt(), t.alice(), unlockEntry.definition().id(),
                t.alice().id(), unlockEntry.providerId());
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, thaCard1.id().toString());

        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(thaCard1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Pass remaining POST_ACTION impulse to close the first bleed action
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Once per turn: cannot use a second time in the same round
        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, aisling.id(), null);
        passAllActionImpulses(t);

        assertThat(t.game().view().currentWindow()).isNotEqualTo(GameWindow.POST_ACTION);
        assertThat(thaCard2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
    }

    @Test
    void arieteEnterCombatNonSabbat() {
        Table t = createTable();
        CardView ariete = spawnMinion(t, t.alice(), "201789", 8);
        CardView nonSabbatTarget = spawnMinion(t, t.bob(), "201795", 7); // Durok (Anarch)
        CardView sabbatTarget = spawnMinion(t, t.bob(), "201808", 7); // Maria Quitéria (Sabbat)

        chooseAction(t, t.aliceExt(), t.alice(), "201789:enter_combat", ariete.id(), null);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201789:enter_combat").orElseThrow()
                .arguments().getFirst();
        assertThat(arg.validate(pending, nonSabbatTarget.id().toString())).isTrue();
        assertThat(arg.validate(pending, sabbatTarget.id().toString())).isFalse();

        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, nonSabbatTarget.id().toString());
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().targetMinionId())
                .contains(nonSabbatTarget.id());
    }

    @Test
    void carterVanderweydenReferendumBonusVotes() {
        Table t = createTable();
        CardView carter = spawnMinion(t, t.alice(), "201793", 7); // Primogen (1 base vote)
        spawnMinion(t, t.alice(), "201787", 8); // Addison Payne (Primogen)
        spawnMinion(t, t.alice(), "201788", 7); // Aisling Sturbridge (Primogen)
        CardView otherCaller = spawnMinion(t, t.alice(), "201801", 5); // Julia Sowinski (Primogen)

        ReferendumView carterCalls = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(carter.id())
                .build();
        assertThat(carterCalls.totalVotesForMinion(carter)).isEqualTo(4);

        ReferendumView juliaCalls = ReferendumView.builder(t.game())
                .referendumDefinitionId("101056")
                .callingPlayerId(t.alice().id())
                .callingMinionId(otherCaller.id())
                .build();
        assertThat(juliaCalls.totalVotesForMinion(carter)).isEqualTo(1);
    }

    @Test
    void durokInterceptDirectedAtOwnCard() {
        Table t = createTable();
        CardView actor = spawnMinion(t, t.alice(), "201801", 5);
        CardView durok = spawnMinion(t, t.bob(), "201795", 7);
        CardView bobsMinion = spawnMinion(t, t.bob(), "201803", 5);

        ActionView directedAtBobMinion = ActionView.builder(t.game())
                .actionDefinitionId("201789:enter_combat")
                .actingMinionId(actor.id())
                .actingPlayerId(t.alice().id())
                .build();
        directedAtBobMinion.set(Attributes.DIRECTED, true);
        directedAtBobMinion.set(Attributes.TARGET_MINION, bobsMinion.id());
        directedAtBobMinion.set(Attributes.BLOCKING_MINION, durok.id());
        assertThat(directedAtBobMinion.intercept()).isEqualTo(1);

        ActionView bleedAtBob = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(actor.id())
                .actingPlayerId(t.alice().id())
                .build();
        bleedAtBob.set(Attributes.DIRECTED, true);
        bleedAtBob.set(Attributes.TARGET_PLAYER, t.bob().id());
        bleedAtBob.set(Attributes.BLOCKING_MINION, durok.id());
        assertThat(bleedAtBob.intercept()).isEqualTo(0);
    }

    @Test
    void elieSansaricqInflictsDamageAddsCorruptionCounter() {
        Table t = createTable();
        CardView elie = spawnMinion(t, t.alice(), "201797", 7);
        CardView victim = spawnMinion(t, t.bob(), "201803", 5);

        CombatView combat = CombatView.builder(t.game())
                .actingMinionId(elie.id())
                .defendingMinionId(victim.id())
                .range(CombatRange.CLOSE)
                .step(CombatStep.RESOLVE_STRIKES)
                .build();

        combat.recordDamageInflicted(victim.id(), 1);
        assertThat(StandardGameActions.corruptionCounters(victim, t.alice().id())).isEqualTo(1);

        combat.recordDamageInflicted(victim.id(), 2);
        assertThat(StandardGameActions.corruptionCounters(victim, t.alice().id())).isEqualTo(1);
    }

    @Test
    void juliaSowinskiSuccessfulBleedGrantsBonusTransfer() {
        Table t = createTable();
        CardView julia = spawnMinion(t, t.alice(), "201801", 5);

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, julia.id(), null);
        passAllActionImpulses(t);

        assertThat(t.alice().optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0)).isEqualTo(1);

        t.game().queue().push(Events.switchPhase(Phase.INFLUENCE));
        t.game().handleAllEvents();

        // Round 1 first player gets 1 base transfer + 1 from Julia = 2
        assertThat(t.alice().optionalInteger(Attributes.TRANSFERS, 0)).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0)).isEqualTo(0);
    }

    @Test
    void kaiserReducesBleedOncePerAction() {
        Table t = createTable();
        CardView bleeder = spawnMinion(t, t.alice(), "201801", 5);
        spawnMinion(t, t.bob(), "201802", 8); // Kaiser
        CardView disc1 = spawnCard(t, t.bob(), "101223", Region.HAND, 0); // Mirror Walk [tha]
        CardView disc2 = spawnCard(t, t.bob(), "101386", Region.HAND, 1); // Perfect Clarity [tha]

        chooseAction(t, t.aliceExt(), t.alice(), StandardGameActions.BLEED, bleeder.id(), null);
        ActionView action = t.game().view().currentAction().orElseThrow();
        action.set(Attributes.BLEED_AMOUNT, 2); // base 1 + 2 = 3

        var reduceEntry = t.bob().gameActionEntries().stream()
                .filter(e -> "201802:reduce_bleed".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(reduceEntry.definition().isUsable(
                t.game(), t.game().getView(reduceEntry.providerId()), t.bob())).isTrue();

        chooseAction(t, t.bobExt(), t.bob(), reduceEntry.definition().id(),
                t.bob().id(), reduceEntry.providerId());
        provideArg(t, t.bobExt(), t.bob(), Attributes.TARGET_CARD, disc1.id().toString());

        assertThat(action.bleedAmount()).isEqualTo(2);
        assertThat(disc1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(reduceEntry.definition().isUsable(
                t.game(), t.game().getView(reduceEntry.providerId()), t.bob())).isFalse();
        assertThat(disc2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
    }

    @Test
    void kaliReducesLocationOrEquipmentPoolCost() {
        Table t = createTable();
        spawnMinion(t, t.alice(), "201803", 5); // Kali
        CardView locationInHand = spawnCard(t, t.alice(), "100632", Region.HAND, 0); // Elysium: Versailles (pool cost 2)
        CardView discardFodder1 = spawnCard(t, t.alice(), "101223", Region.HAND, 1);
        CardView discardFodder2 = spawnCard(t, t.alice(), "101386", Region.HAND, 2);

        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        chooseAction(t, t.aliceExt(), t.alice(), locationInHand.card().gameActionIds().getFirst(),
                t.alice().id(), locationInHand.id());
        passCancelWindow(t);

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        var payBefore = CardCostCalculator.findActivePayCostView(t.game()).orElseThrow();
        assertThat(payBefore.optionalInteger(Attributes.POOL_COST_REMAINING, 0)).isEqualTo(2);

        var kaliEntry = t.alice().gameActionEntries().stream()
                .filter(e -> "201803:reduce_cost".equals(e.definition().id()))
                .findFirst()
                .orElseThrow();
        assertThat(kaliEntry.definition().isUsable(
                t.game(), t.game().getView(kaliEntry.providerId()), t.alice())).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), kaliEntry.definition().id(),
                t.alice().id(), kaliEntry.providerId());

        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(locationInHand.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(kaliEntry.definition().isUsable(
                t.game(), t.game().getView(kaliEntry.providerId()), t.alice())).isFalse();
        long ashCount = java.util.stream.Stream.of(discardFodder1, discardFodder2)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .count();
        assertThat(ashCount).isEqualTo(1);
    }

    @Test
    void mariaQuiteriaLimitedAdditionalStrike() {
        Table t = createTable();
        CardView maria = spawnMinion(t, t.alice(), "201808", 7);
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);

        CombatView combat = CombatView.createStandalone(t.game(), maria.id(), opp.id());
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        var mariaDef = t.game().gameActionDefinitions().findById("201808:additional_strike").orElseThrow();

        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse(); // BEFORE_RANGE
        combat.setStep(CombatStep.BEFORE_STRIKES);
        t.game().view().setWindow(GameWindow.COMBAT_BEFORE_STRIKES);
        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse();

        combat.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
        assertThat(mariaDef.isUsable(t.game(), maria)).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), "201808:additional_strike", maria.id(), maria.id());
        passCancelWindow(t);
        assertThat(combat.additionalStrikes(maria.id())).isEqualTo(1);

        assertThat(mariaDef.isUsable(t.game(), maria)).isFalse();
    }

    @Test
    void melCannotBlockCityTitledVampires() {
        Table t = createTable();
        CardView prince = spawnMinion(t, t.alice(), "201814", 6); // Rey, Prince
        CardView archbishop = spawnMinion(t, t.alice(), "201807", 7); // Marcela, Archbishop
        CardView primogen = spawnMinion(t, t.alice(), "201801", 5); // Julia, Primogen
        CardView untitled = spawnMinion(t, t.alice(), "201795", 7); // Durok, untitled
        CardView mel = spawnMinion(t, t.bob(), "201809", 7); // Mel

        ActionView princeAction = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(prince.id())
                .actingPlayerId(t.alice().id())
                .build();
        princeAction.set(Attributes.TARGET_PLAYER, t.bob().id());
        assertThat(princeAction.isBlockingForbidden(mel)).isTrue();

        ActionView archbishopAction = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(archbishop.id())
                .actingPlayerId(t.alice().id())
                .build();
        archbishopAction.set(Attributes.TARGET_PLAYER, t.bob().id());
        assertThat(archbishopAction.isBlockingForbidden(mel)).isTrue();

        ActionView primogenAction = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(primogen.id())
                .actingPlayerId(t.alice().id())
                .build();
        primogenAction.set(Attributes.TARGET_PLAYER, t.bob().id());
        assertThat(primogenAction.isBlockingForbidden(mel)).isFalse();

        ActionView untitledAction = ActionView.builder(t.game())
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(untitled.id())
                .actingPlayerId(t.alice().id())
                .build();
        untitledAction.set(Attributes.TARGET_PLAYER, t.bob().id());
        assertThat(untitledAction.isBlockingForbidden(mel)).isFalse();
    }

    @Test
    void tharmasBloodManeuver() {
        Table t = createTable();
        CardView tharmas = spawnMinion(t, t.alice(), "201818", 6);
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);

        CombatView combat = CombatView.createStandalone(t.game(), tharmas.id(), opp.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_DETERMINE_RANGE);

        var grants = combat.availableManeuverGrants(tharmas.id());
        var tharmasGrant = grants.stream()
                .filter(g -> "201818:maneuver".equals(g.grant().grantId()))
                .findFirst()
                .orElseThrow();

        int bloodBefore = tharmas.optionalInteger(Attributes.BLOOD, 0);
        combat.declareManeuver(t.alice().id(), tharmasGrant.sourceId(), "201818:maneuver", CombatRange.LONG);
        assertThat(tharmas.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        assertThat(combat.availableManeuverGrants(tharmas.id()))
                .noneMatch(g -> "201818:maneuver".equals(g.grant().grantId()));
    }

    @Test
    void thomasArturoLocksTitledVampire() {
        Table t = createTable();
        CardView thomas = spawnMinion(t, t.alice(), "201819", 6);
        CardView ownTitled = spawnMinion(t, t.alice(), "201801", 5);
        CardView oppUntitled = spawnMinion(t, t.bob(), "201803", 5);
        CardView oppTitled = spawnMinion(t, t.bob(), "201809", 7);

        chooseAction(t, t.aliceExt(), t.alice(), "201819:lock_titled", thomas.id(), null);
        GameActionView pending = t.game().view().currentGameAction().orElseThrow();
        var arg = t.game().gameActionDefinitions().findById("201819:lock_titled").orElseThrow()
                .arguments().getFirst();
        assertThat(arg.validate(pending, ownTitled.id().toString())).isFalse();
        assertThat(arg.validate(pending, oppUntitled.id().toString())).isFalse();
        assertThat(arg.validate(pending, oppTitled.id().toString())).isTrue();

        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_MINION, oppTitled.id().toString());
        passCancelWindow(t);
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);
        passAllActionImpulses(t);

        assertThat(thomas.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(oppTitled.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void vritraStealsLocationWhenOpponentHasMore() {
        Table t = createTable();
        CardView vritra = spawnMinion(t, t.alice(), "201823", 7);
        CardView bobLoc1 = spawnInPlayPermanent(t, t.bob(), "102149"); // Warsaw Station
        CardView aliceLoc = spawnInPlayPermanent(t, t.alice(), "100632"); // Elysium: Palace of Versailles

        var stealDef = t.game().gameActionDefinitions().findById("201823:steal_location").orElseThrow();
        assertThat(stealDef.isUsable(t.game(), vritra)).isFalse();
        assertThat(aliceLoc.controllerId()).isEqualTo(t.alice().id());

        CardView bobLoc2 = spawnInPlayPermanent(t, t.bob(), "100035"); // Al's Army Apparatus (Location)
        assertThat(stealDef.isUsable(t.game(), vritra)).isTrue();

        chooseAction(t, t.aliceExt(), t.alice(), "201823:steal_location", vritra.id(), null);
        provideArg(t, t.aliceExt(), t.alice(), Attributes.TARGET_CARD, bobLoc1.id().toString());
        passCancelWindow(t);
        passAllActionImpulses(t);

        assertThat(vritra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(bobLoc1.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobLoc2.controllerId()).isEqualTo(t.bob().id());
    }
}
