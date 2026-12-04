package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for V5 Banu Haqim preconstructed deck ({@code V5A:PBh}):
 * {@code 100162 Biothaumaturgic Experiment}, {@code 102228 Hunter's Mark},
 * {@code 101664 Rutor's Hand}, {@code 100208 Blood Rage}, {@code 100744 Flash},
 * {@code 102226 Haqim's Law: Retribution}, {@code 101171 Market Square}, and
 * {@code 101487 Priority Contract}.
 */
class V5BanuHaqimTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView carol,
            UUID carolExt) {
    }

    private static Table createThreePlayerTable() {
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
        UUID carolExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity carolE = EntityUtils.player("Carol", gameId, carolExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        carolE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        carolE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, carolE.id().toString());
        bobE.set(Attributes.PREY, carolE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        carolE.set(Attributes.PREY, aliceE.id().toString());
        carolE.set(Attributes.PREDATOR, bobE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(carolE)
                .build();
        game.reconcile();

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(carolE.id(), PlayerView.class),
                carolExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.LOCKED, "false");
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId, int index) {
        Entity e = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(index));
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        return spawnHandCard(t, owner, cardId, owner.hand().size());
    }

    private static CardView spawnInPlayCard(Table t, PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.IN_PLAY, owner.id(), owner.id());
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static UUID extFor(Table t, UUID playerId) {
        if (playerId.equals(t.alice().id())) {
            return t.aliceExt();
        }
        return playerId.equals(t.bob().id()) ? t.bobExt() : t.carolExt();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while ((t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                || t.game().view().currentWindow() == GameWindow.PAY_COST)
                && guard++ < 15) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                UUID prio = t.game().view().priorityPlayerId().orElse(null);
                if (prio == null) {
                    break;
                }
                t.game().queue().push(Events.passCancelPriority(prio));
                t.game().handleAllEvents();
            } else if (t.game().view().currentWindow() == GameWindow.PAY_COST) {
                UUID prio = t.game().view().priorityPlayerId().orElse(t.alice().id());
                t.game().input().receive(extFor(t, prio), ChooseGameAction.builder()
                        .gameId(t.game().id())
                        .playerId(prio)
                        .actionId(StandardGameActions.PAY_REMAINING_COST)
                        .subjectId(prio)
                        .build());
                t.game().handleAllEvents();
            }
        }
    }

    private static void passAllActionImpulse(Table t) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()
                && t.game().view().currentGameAction().isEmpty()
                && guard++ < 15) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.currentBlockingPlayerId().map(imp::equals).orElse(false)) {
                t.game().input().receive(extFor(t, imp), DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            } else {
                t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            }
            t.game().handleAllEvents();
            passCancelWindow(t);
        }
    }

    private static void passCombatStep(Table t) {
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        CombatStep initial = combat.step();
        int guard = 0;
        while (t.game().view().currentCombat().isPresent()
                && t.game().view().currentCombat().orElseThrow().step() == initial
                && guard++ < 8) {
            UUID imp = t.game().view().currentCombat().orElseThrow().impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
            passCancelWindow(t);
        }
    }

    private static void advanceCombatToStep(Table t, CombatStep target) {
        int guard = 0;
        while (t.game().view().currentCombat().isPresent()
                && t.game().view().currentCombat().orElseThrow().step() != target
                && guard++ < 25) {
            passCombatStep(t);
        }
        assertThat(t.game().view().currentCombat().orElseThrow().step()).isEqualTo(target);
    }

    @Test
    void allBanuHaqimAndSalubriCardsReportImplemented() {
        Cards cards = StandardCards.create();
        for (String id : List.of(
                "102252", "100162", "102228", "101664",
                "100208", "100744", "102226", "101171", "101487")) {
            Card card = cards.byId(id);
            assertThat(card.isImplemented())
                    .as("Card %s (%s) should report implemented", id, card.name())
                    .isTrue();
        }
    }

    @Test
    void bloodRageDealsFortitudeUnpreventableDamageAndSuppressesOpposingWeapon() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // THA CEL
        CardView target = spawnMinion(t, t.bob(), "201654", 6); // Tegyrius with FOR
        CardView magnum = spawnInPlayCard(t, t.bob(), "100001");
        target.attachView(magnum);
        t.game().reconcile();

        CardView bloodRage = spawnHandCard(t, t.alice(), "100208");
        CardView soak = spawnHandCard(t, t.bob(), "101817"); // Fortitude prevent

        CombatView combat = CombatView.createStandalone(t.game(), farah.id(), target.id());
        advanceCombatToStep(t, CombatStep.CHOOSE_STRIKES);

        // Alice plays Blood Rage [THA] (100208_2): strength (1) + 1 = 2 normal damage, unpreventable by FOR, suppresses opposing weapon
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100208_2")
                .subjectId(farah.id())
                .providerId(bloodRage.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Bob chooses weapon strike with .44 Magnum (2R normal)
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(magnum.id())
                .build());
        t.game().handleAllEvents();

        // Advance to DAMAGE_RESOLUTION: Bob took 2 damage (Fortitude Soak cannot prevent), Alice took 0 from Magnum
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets()).anySatisfy(pkt -> {
            assertThat(pkt.targetMinionId()).isEqualTo(target.id());
            assertThat(pkt.remaining()).isEqualTo(2);
            assertThat(pkt.fortitudeUnpreventable()).isTrue();
        });
        assertThat(combat.pendingDamagePackets())
                .noneMatch(pkt -> pkt.targetMinionId().equals(farah.id()));

        // Bob cannot play Soak (requires Fortitude) to prevent Blood Rage damage
        assertThatThrownBy(() -> {
            t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.bob().id())
                    .actionId("101817")
                    .subjectId(target.id())
                    .providerId(soak.id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void flashGrantsManeuverOrPressAtInferiorAndBothAtSuperior() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // CEL
        CardView opp = spawnMinion(t, t.bob(), "201580", 3); // cel
        CardView flashSup = spawnHandCard(t, t.alice(), "100744");
        CardView flashInfPress = spawnHandCard(t, t.bob(), "100744");

        CombatView combat = CombatView.createStandalone(t.game(), farah.id(), opp.id());
        advanceCombatToStep(t, CombatStep.DETERMINE_RANGE);

        // Alice plays Flash [CEL] (100744_3) -> maneuver to LONG + optional press this round
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100744_3")
                .subjectId(farah.id())
                .providerId(flashSup.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // After playing Flash [CEL], combat impulse passes to Bob; Bob passes back to Alice
        if (combat.impulsePlayerId().map(t.bob().id()::equals).orElse(false)) {
            t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(t.bob().id()).build());
            t.game().handleAllEvents();
        }

        UUID flashSupEffectId = combat.attachedEffects().stream()
                .filter(e -> "100744".equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                        && e.subjectId().map(farah.id()::equals).orElse(false))
                .findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), DeclareManeuver.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(flashSupEffectId)
                .grantId("maneuver")
                .targetRange(CombatRange.LONG)
                .build());
        t.game().handleAllEvents();
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance through strikes (at long range -> both hand strikes miss / skip) to PRESS
        advanceCombatToStep(t, CombatStep.CHOOSE_STRIKES);
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.NONE).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.NONE).build());
        t.game().handleAllEvents();
        advanceCombatToStep(t, CombatStep.PRESS);

        // Alice uses Flash [CEL]'s optional press to CONTINUE
        t.game().input().receive(t.aliceExt(), DeclarePress.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(flashSupEffectId)
                .grantId("press")
                .direction(PressDirection.CONTINUE)
                .build());
        t.game().handleAllEvents();

        // Bob plays Flash [cel] (Press) (100744_2) and presses to END, canceling Alice's press
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100744_2")
                .subjectId(opp.id())
                .providerId(flashInfPress.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        if (combat.impulsePlayerId().map(t.alice().id()::equals).orElse(false)) {
            t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(t.alice().id()).build());
            t.game().handleAllEvents();
        }

        UUID flashInfEffectId = combat.attachedEffects().stream()
                .filter(e -> "100744".equals(e.optionalString(Attributes.CARD_ID).orElse(null))
                        && e.subjectId().map(opp.id()::equals).orElse(false))
                .findFirst().orElseThrow().id();
        t.game().input().receive(t.bobExt(), DeclarePress.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .sourceId(flashInfEffectId)
                .grantId("press")
                .direction(PressDirection.END)
                .build());
        t.game().handleAllEvents();
        passCombatStep(t); // PRESS -> END_OF_ROUND
        if (t.game().view().currentCombat().isPresent()) {
            passCombatStep(t); // END_OF_ROUND -> END_OF_COMBAT
        }
        if (t.game().view().currentCombat().isPresent()) {
            passCombatStep(t); // END_OF_COMBAT -> closed
        }

        // Combat ended because presses canceled out
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void huntersMarkSuperiorForbidsCombatEndsInRound1AndGrantsOptionalPress() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // THA CEL
        CardView target = spawnMinion(t, t.bob(), "201654", 6); // Tegyrius with PRE
        CardView huntersMark = spawnHandCard(t, t.alice(), "102228");
        CardView majesty = spawnHandCard(t, t.bob(), "101144"); // Strike: Combat Ends

        // Alice announces Hunter's Mark [CEL][THA] (102228_2) targeting Bob's vampire
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102228_2")
                .subjectId(farah.id())
                .providerId(huntersMark.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(target.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.round()).isEqualTo(1);
        advanceCombatToStep(t, CombatStep.CHOOSE_STRIKES);

        // Alice declares hand strike
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        // Bob plays Majesty (Strike: Combat Ends) in Round 1 -> forbidden by Hunter's Mark [CEL][THA]!
        assertThatThrownBy(() -> {
            t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.bob().id())
                    .actionId("101144")
                    .subjectId(target.id())
                    .providerId(majesty.id())
                    .build());
            t.game().handleAllEvents();
            passCancelWindow(t);
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Bob declares regular hand strike instead
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        advanceCombatToStep(t, CombatStep.PRESS);

        // Alice uses Hunter's Mark's optional press to CONTINUE to Round 2
        UUID hmPressEffectId = combat.attachedEffects().stream()
                .filter(e -> "102228:press".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), DeclarePress.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(hmPressEffectId)
                .grantId("press")
                .direction(PressDirection.CONTINUE)
                .build());
        t.game().handleAllEvents();
        advanceCombatToStep(t, CombatStep.BEFORE_RANGE);

        assertThat(combat.round()).isEqualTo(2);
        advanceCombatToStep(t, CombatStep.CHOOSE_STRIKES);
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        // In Round 2, Hunter's Mark's round-1 restriction has expired: Bob CAN play Majesty!
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101144")
                .subjectId(target.id())
                .providerId(majesty.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        if (t.game().view().currentCombat().isPresent()) {
            passCombatStep(t); // END_OF_COMBAT -> closed
        }
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void biothaumaturgicExperimentInferiorEmploysAnimalRetainerIgnoringRequirements() {
        Table t = createThreePlayerTable();
        CardView bijou = spawnMinion(t, t.alice(), "201580", 3); // tha cel (NO Animalism)
        CardView exp = spawnHandCard(t, t.alice(), "100162");
        CardView ravenSpy = spawnHandCard(t, t.alice(), "101550"); // Animal retainer requiring ani, costs 1 blood

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100162")
                .subjectId(bijou.id())
                .providerId(exp.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(ravenSpy.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        // 1 pool paid for Biothaumaturgic Experiment, 1 blood paid for Raven Spy; Raven Spy attached with 1 life
        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(bijou.blood()).isEqualTo(2);
        assertThat(ravenSpy.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ravenSpy.attachedToId()).contains(bijou.id());
        assertThat(ravenSpy.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);
        assertThat(exp.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void biothaumaturgicExperimentSuperiorGrantsStrengthAndPerCombatManeuver() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // THA CEL
        CardView bijou = spawnMinion(t, t.alice(), "201580", 3); // target ally/minion controlled by Alice
        CardView opp = spawnMinion(t, t.bob(), "201579", 4);
        CardView exp = spawnHandCard(t, t.alice(), "100162");

        int baseStrength = bijou.integerValue(Attributes.STRENGTH, 1).value();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100162_2")
                .subjectId(farah.id())
                .providerId(exp.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(bijou.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(t.alice().pool()).isEqualTo(19);
        assertThat(exp.region()).isEqualTo(Region.IN_PLAY);
        assertThat(exp.attachedToId()).contains(bijou.id());
        assertThat(bijou.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(baseStrength + 1);

        // Verify once-per-combat maneuver is granted in combat
        CombatView combat = CombatView.createStandalone(t.game(), bijou.id(), opp.id());
        advanceCombatToStep(t, CombatStep.DETERMINE_RANGE);
        UUID bioManeuverEffectId = combat.attachedEffects().stream()
                .filter(e -> "100162:maneuver".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), DeclareManeuver.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .sourceId(bioManeuverEffectId)
                .grantId("100162:maneuver")
                .targetRange(CombatRange.LONG)
                .build());
        t.game().handleAllEvents();
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void rutorsHandAttachesLockedDealsAggravatedAtInferiorAndUnlocksVampireNextTurn() {
        Table t = createThreePlayerTable();
        CardView bijou = spawnMinion(t, t.alice(), "201580", 3); // tha
        CardView hand = spawnHandCard(t, t.alice(), "101664");

        // Inferior [tha]: costs 1 blood, attaches locked, takes 1 unpreventable agg -> 1 more blood burned + torpor
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101664")
                .subjectId(bijou.id())
                .providerId(hand.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(hand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hand.attachedToId()).contains(bijou.id());
        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bijou.blood()).isEqualTo(1); // 3 - 1 cost - 1 agg damage
        assertThat(bijou.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void rutorsHandSuperiorCanBurn3BloodToAvoidDamageAndUnlocksOnNextTurn() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // THA
        CardView hand = spawnHandCard(t, t.alice(), "101664");

        // Superior [THA]: costs 1 blood (6 -> 5), attaches locked, prompts BURN_3_BLOOD vs TAKE_DAMAGE
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101664_2")
                .subjectId(farah.id())
                .providerId(hand.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        // Follow-up decision prompt is active
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.RUTORS_HAND_DECISION);

        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.RUTORS_HAND_CHOICE)
                .value("BURN_3_BLOOD")
                .build());
        t.game().handleAllEvents();

        assertThat(farah.region()).isEqualTo(Region.READY);
        assertThat(farah.blood()).isEqualTo(2); // 6 - 1 cost - 3 burn
        assertThat(farah.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Cannot unlock Farah this turn because Rutor's Hand entered play locked
        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .actionId("101664:unlock")
                    .subjectId(farah.id())
                    .providerId(hand.id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Next turn: Unlock phase unlocks Rutor's Hand (and Farah), then Farah locks during Minion phase
        hand.set(Attributes.LOCKED, false);
        farah.set(Attributes.LOCKED, true);
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        // Lock Rutor's Hand to unlock Farah
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101664:unlock")
                .subjectId(farah.id())
                .providerId(hand.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(hand.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(farah.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void haqimsLawRetributionDiscardsCombatCardForPlusOneBleedOncePerCopyPerAction() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // Banu Haqim
        CardView law1 = spawnHandCard(t, t.alice(), "102226");
        CardView law2 = spawnHandCard(t, t.alice(), "102226");
        CardView combat1 = spawnHandCard(t, t.alice(), "100208"); // Blood Rage (Combat)
        CardView combat2 = spawnHandCard(t, t.alice(), "100744"); // Flash (Combat)

        // Play both copies of Haqim's Law: Retribution in Master phase
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 2);
        t.game().reconcile();

        for (CardView law : List.of(law1, law2)) {
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .actionId("102226")
                    .subjectId(t.alice().id())
                    .providerId(law.id())
                    .build());
            t.game().handleAllEvents();
            passCancelWindow(t);
            assertThat(law.region()).isEqualTo(Region.IN_PLAY);
        }

        // Minion phase: Farah bleeds Bob (base bleed 1)
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(farah.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Use law1 (discard combat1 -> +1 bleed)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102226:bleed")
                .subjectId(farah.id())
                .providerId(law1.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(combat1.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // law1 cannot be used a second time in the same action
        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .actionId("102226:bleed")
                    .subjectId(farah.id())
                    .providerId(law1.id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // law2 CAN be used once in the same action (discard combat2 -> +1 more bleed = total 3)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102226:bleed")
                .subjectId(farah.id())
                .providerId(law2.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(combat2.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        passAllActionImpulse(t);
        assertThat(combat1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(17); // 20 - (1 + 1 + 1)
    }

    @Test
    void marketSquareLocksToGrantBanuHaqimPlusOneIntercept() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201579", 4); // Bob's predator acting
        CardView farah = spawnMinion(t, t.bob(), "201587", 6); // Bob's Banu Haqim
        CardView market = spawnHandCard(t, t.bob(), "101171");

        assertThat(market.card().isUnique()).isTrue();
        assertThat(market.card().isLocation()).isTrue();

        // Bob plays Market Square during Bob's Master phase (1 pool)
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101171")
                .subjectId(t.bob().id())
                .providerId(market.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(market.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.bob().pool()).isEqualTo(19);

        // Alice's Minion phase: Alice takes a +1 stealth action (e.g. Hunt -> 0 stealth, or Ambush; use Bleed + Cloak)
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.alice().id());
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        CardView computerHacking = spawnHandCard(t, t.alice(), "100390");
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100390")
                .subjectId(actor.id())
                .providerId(computerHacking.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Give action +1 stealth so Bob needs intercept
        ActionView action = t.game().view().currentAction().orElseThrow();
        action.set(Attributes.STEALTH, 1);

        // Pass Alice's impulse so Bob can declare block
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Bob declares block with Farah (0 intercept vs 1 stealth)
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(farah.id()).build());
        t.game().handleAllEvents();

        // Ensure Bob holds impulse to lock Market Square for +1 intercept
        if (action.impulsePlayerId().map(t.alice().id()::equals).orElse(false)) {
            t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(t.alice().id()).build());
            t.game().handleAllEvents();
        }

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("101171:intercept")
                .subjectId(farah.id())
                .providerId(market.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(market.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.intercept()).isEqualTo(1);
    }

    @Test
    void priorityContractIsTrifleEnablesRushAndGrants3PoolWhenTargetLeavesReady() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6); // chosen Banu Haqim
        CardView bijou = spawnMinion(t, t.alice(), "201580", 3); // other Banu Haqim (NOT chosen)
        CardView preyMinion = spawnMinion(t, t.bob(), "201579", 4); // Bob is Alice's prey
        CardView contract = spawnHandCard(t, t.alice(), "101487");

        assertThat(contract.card().isUnique()).isTrue();
        assertThat(contract.card().isTrifle()).isTrue();

        // Master phase: play Priority Contract (Trifle -> refunds 1 master action)
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101487")
                .subjectId(t.alice().id())
                .providerId(contract.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION_2)
                .value(farah.id().toString())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(preyMinion.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(contract.region()).isEqualTo(Region.IN_PLAY);
        assertThat(contract.attachedToId()).contains(preyMinion.id());
        assertThat(t.alice().masterActions()).isEqualTo(1); // Trifle refunded master action

        // Minion phase: Bijou (non-chosen Banu Haqim) CANNOT use Priority Contract's rush
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .actionId("101487:enter_combat")
                    .subjectId(bijou.id())
                    .providerId(contract.id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Farah (chosen Banu Haqim) CAN rush preyMinion at +1 stealth!
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101487:enter_combat")
                .subjectId(farah.id())
                .providerId(contract.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        ActionView rush = t.game().view().currentAction().orElseThrow();
        assertThat(rush.stealth()).isEqualTo(1);
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.actingMinionId()).isEqualTo(farah.id());
        assertThat(combat.defendingMinionId()).isEqualTo(preyMinion.id());

        // When preyMinion leaves the ready region (enters torpor), Priority Contract burns & Alice gains +3 pool
        int poolBefore = t.alice().pool();
        t.game().queue().push(Events.changeMinionRegion(
                preyMinion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t.game().handleAllEvents();

        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 3);
    }

    @Test
    void priorityContractGrants3PoolWhenPreyIsOusted() {
        Table t = createThreePlayerTable();
        CardView farah = spawnMinion(t, t.alice(), "201587", 6);
        CardView preyMinion = spawnMinion(t, t.bob(), "201579", 4);
        CardView contract = spawnInPlayCard(t, t.alice(), "101487");
        contract.set(Attributes.PRIORITY_CONTRACT_HUNTER, farah.id());
        preyMinion.attachView(contract);
        t.game().reconcile();

        int poolBefore = t.alice().pool();
        t.game().queue().push(Events.playerOusted(t.bob().id()));
        t.game().handleAllEvents();

        // Alice gains +6 pool for ousting prey PLUS +3 pool from burning Priority Contract = +9 total
        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 9);
    }
}
