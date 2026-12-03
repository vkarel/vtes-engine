package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for the 5 hybrid 2-Player Action Modifier cards:
 * Swallowed by the Night, Form of the Bat, Form of the Cobra, Obedient Flesh, and Swift Cover.
 */
class TwoPlayerActionModifiersHybridTest {

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            View aliceVamp,
            PlayerView bob,
            UUID bobExtId,
            View bobVamp) {
    }

    private TwoPlayerFixture createFixture(String aliceVampId, String bobVampId) {
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of(
                "101014", // Ivory Bow
                "101913", // Swallowed by the Night
                "102217", // 47th Street Royals
                "102223", // Form of the Bat
                "102224", // Form of the Cobra
                "102255", // Obedient Flesh
                "102342", // Swift Cover
                "201664", // DOM + PRO vampire
                "201711", // Braden White
                "201736", // Agnieszka (OBF, PRE, Cathari)
                aliceVampId,
                bobVampId)) {
            cardMap.put(id, standard.byId(id));
        }

        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(repo))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(repo))
                .triggerDefinitions(StandardTriggers.create(repo))
                .views(Views.instance())
                .build();
        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .build();

        GameView gv = game.view();
        gv.set(Attributes.PHASE, Phase.MINION);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);

        Entity aliceEntity = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bobEntity = EntityUtils.player("Bob", UUID.randomUUID());
        game.registerEntity(aliceEntity);
        game.registerEntity(bobEntity);

        PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
        PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
        alice.set(Attributes.POOL, 30);
        bob.set(Attributes.POOL, 30);
        alice.set(Attributes.HAND_SIZE, 7);
        bob.set(Attributes.HAND_SIZE, 7);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        gv.setActivePlayer(alice.id());

        View aliceVamp = createMinion(game, alice, aliceVampId, Region.READY, 4);
        View bobVamp = createMinion(game, bob, bobVampId, Region.READY, 4);
        game.reconcile();

        return new TwoPlayerFixture(game, alice, alice.playerExternalId(), aliceVamp, bob, bob.playerExternalId(), bobVamp);
    }

    private View createMinion(Game game, PlayerView owner, String cardId, Region region, int blood) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private View createAlly(Game game, PlayerView owner, String cardId, Region region, int life) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        e.set(Attributes.LIFE, String.valueOf(life));
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private View createCard(Game game, PlayerView owner, String cardId, Region region) {
        Entity e = EntityUtils.card(cardId, region, owner.id());
        if (region == Region.HAND || region == Region.LIBRARY || region == Region.ASH_HEAP || region == Region.CRYPT) {
            e.set(Attributes.INDEX, String.valueOf(owner.hand().size()));
        }
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private void drain(Game game) {
        int guard = 0;
        while (game.handleEvent() && guard++ < 100) {
            // drain
        }
    }

    private void passAllCancel(Game game) {
        int guard = 0;
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(prio));
            drain(game);
        }
    }

    private void passUntilState(Game game, PlayerView first, PlayerView second, ActionState targetState) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 8; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null || current.state() == targetState) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private void passAllActionImpulse(Game game, PlayerView first, PlayerView second) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 16; i++) {
            ActionView current = game.view().currentAction().orElse(null);
            if (current == null
                    || current.state() == ActionState.IN_COMBAT
                    || current.state() == ActionState.RESOLVED) {
                return;
            }
            UUID impulse = current.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            if (impulse.equals(first.id())) {
                game.input().receive(firstExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(first.id()).build());
            } else {
                game.input().receive(secondExt, PassActionImpulse.builder()
                        .gameId(game.id()).playerId(second.id()).build());
            }
            drain(game);
            passAllCancel(game);
        }
    }

    private List<GameActionDefinition> usableDefinitions(Game game, View provider, View subject) {
        return provider.optionalString(Attributes.CARD_ID)
                .map(game.cards()::byId)
                .map(card -> card.gameActions(game)
                        .filter(def -> def.isAssignable(game, subject) && def.isUsable(game, provider, subject))
                        .toList())
                .orElse(List.of());
    }

    private void startBleed(TwoPlayerFixture f) {
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(f.aliceVamp().id()).build());
        drain(f.game());
        if (f.game().view().currentGameAction().isPresent()) {
            f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .argumentName(Attributes.TARGET_PLAYER).value(f.bob().id().toString()).build());
            drain(f.game());
        }
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
    }

    private void passCombatToStep(Game game, PlayerView first, PlayerView second, CombatStep targetStep) {
        UUID firstExt = UUID.fromString(first.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        UUID secondExt = UUID.fromString(second.mandatoryString(Attributes.PLAYER_EXTERNAL_ID));
        for (int i = 0; i < 16; i++) {
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || combat.step() == targetStep) {
                return;
            }
            UUID impulse = combat.impulsePlayerId().orElse(null);
            if (impulse == null) {
                return;
            }
            UUID extId = impulse.equals(first.id()) ? firstExt : secondExt;
            game.input().receive(extId, PassCombatImpulse.builder()
                    .gameId(game.id()).playerId(impulse).build());
            drain(game);
            passAllCancel(game);
        }
    }

    @Test
    void swallowedByTheNightGrantsStealthOrCombatManeuver() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF)
        View sbtn1 = createCard(f.game(), f.alice(), "101913", Region.HAND);
        View sbtn2 = createCard(f.game(), f.alice(), "101913", Region.HAND);

        startBleed(f);
        List<GameActionDefinition> defs = usableDefinitions(f.game(), sbtn1, f.aliceVamp());
        assertThat(defs).hasSize(1); // [obf] modifier only during action
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(defs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(sbtn1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        // Bob blocks with +1 intercept -> enter combat
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.DETERMINE_RANGE);

        List<GameActionDefinition> combatDefs = usableDefinitions(f.game(), sbtn2, f.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(combatDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(sbtn2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }

        // Use the maneuver granted by Swallowed by the Night to set range LONG
        UUID effectId = combat.attachedEffects().stream()
                .filter(e -> "101913:maneuver".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(effectId).grantId("maneuver").targetRange(CombatRange.LONG).build());
        drain(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void formOfTheBatModifierAndReactionCarryOverManeuverAndForbidEquipment() {
        TwoPlayerFixture f = createFixture("201664", "201664"); // PRO on both
        View bow = createCard(f.game(), f.alice(), "101014", Region.IN_PLAY); // Ivory Bow
        f.aliceVamp().attachView(bow);
        f.game().reconcile();

        View batMod = createCard(f.game(), f.alice(), "102223", Region.HAND);
        View batReact = createCard(f.game(), f.bob(), "102223", Region.HAND);

        startBleed(f);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());

        // Bob plays Form of the Bat [PRO] reaction (+1 intercept)
        List<GameActionDefinition> reactDefs = usableDefinitions(f.game(), batReact, f.bobVamp());
        assertThat(reactDefs).hasSize(1);
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(reactDefs.getFirst().id())
                .subjectId(f.bobVamp().id()).providerId(batReact.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isEqualTo(1);

        // Bob passes to Alice -> Alice plays Form of the Bat [pro] modifier (-1 intercept)
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        List<GameActionDefinition> modDefs = usableDefinitions(f.game(), batMod, f.aliceVamp());
        assertThat(modDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(modDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(batMod.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isZero();

        // Give Bob +1 intercept so block succeeds and combat starts with carryover on both
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        assertThat(combat.isEquipmentForbidden(f.aliceVamp().id())).isTrue();
        assertThat(combat.isEquipmentForbidden(f.bobVamp().id())).isTrue();

        // Both have 1 optional maneuver from Form of the Bat
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.DETERMINE_RANGE);
        UUID aliceBatEffect = combat.attachedEffects().stream()
                .filter(e -> f.aliceVamp().id().equals(e.subjectId().orElse(null))
                        && "102223:combat".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(aliceBatEffect).grantId("maneuver").targetRange(CombatRange.LONG).build());
        drain(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Advance to CHOOSE_STRIKES -> Alice cannot use Ivory Bow (weapon strike forbidden)
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.CHOOSE_STRIKES);
        assertThat(combat.legalStrikeCandidates(f.aliceVamp().id()))
                .noneMatch(c -> c.kind() == StrikeKind.WEAPON_STRIKE);
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(bow.id()).build());
            drain(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void formOfTheCobraStealsBloodInCombatOrGrantsStealthAsAnnounced() {
        TwoPlayerFixture f = createFixture("201664", "201711"); // PRO on Alice
        f.aliceVamp().set(Attributes.BLOOD, 2);
        f.bobVamp().set(Attributes.BLOOD, 4);
        View cobraMod = createCard(f.game(), f.alice(), "102224", Region.HAND);
        View cobraCombat = createCard(f.game(), f.alice(), "102224", Region.HAND);

        startBleed(f);
        // [PRO] modifier is usable in AS_THE_ACTION_IS_ANNOUNCED even before stealth is needed
        assertThat(f.game().view().currentAction().orElseThrow().state())
                .isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        List<GameActionDefinition> modDefs = usableDefinitions(f.game(), cobraMod, f.aliceVamp());
        assertThat(modDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(modDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cobraMod.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        // Bob blocks with +1 intercept
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        // Verify [PRO] modifier is NOT usable in BLOCK_ATTEMPT
        assertThat(usableDefinitions(f.game(), cobraCombat, f.aliceVamp())).isEmpty();

        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.CHOOSE_STRIKES);

        // Alice plays Form of the Cobra [pro] and declares its special strike
        List<GameActionDefinition> combatDefs = usableDefinitions(f.game(), cobraCombat, f.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(combatDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(cobraCombat.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.SPECIAL).strikeDefinitionId("102224:strike").build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());

        // Alice stole 1 blood (2 + 1 = 3) and Bob lost 1 blood (4 - 1 = 3) before damage resolution
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void obedientFleshModifierReducesAllyInterceptAndCombatGrantsStrengthManeuverPreventOncePerRound() {
        TwoPlayerFixture f = createFixture("201664", "201711"); // DOM + PRO on Alice
        View bobAlly = createAlly(f.game(), f.bob(), "102217", Region.READY, 2); // 47th Street Royals
        bobAlly.set(Attributes.INTERCEPT, 1);
        View ofMod = createCard(f.game(), f.alice(), "102255", Region.HAND);
        View ofCombat1 = createCard(f.game(), f.alice(), "102255", Region.HAND);
        View ofCombat2 = createCard(f.game(), f.alice(), "102255", Region.HAND);

        startBleed(f);
        List<GameActionDefinition> modDefs = usableDefinitions(f.game(), ofMod, f.aliceVamp());
        assertThat(modDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(modDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(ofMod.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        // Ally blocks -> ally gets -1 intercept from Obedient Flesh (1 - 1 = 0)
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(bobAlly.id()).build());
        drain(f.game());
        assertThat(f.game().view().currentAction().orElseThrow().intercept()).isZero();

        // Give ally +1 extra intercept so block proceeds to combat
        bobAlly.set(Attributes.INTERCEPT, 2);
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);

        // Play Obedient Flesh [DOM][PRO] in BEFORE_RANGE
        List<GameActionDefinition> combatDefs = usableDefinitions(f.game(), ofCombat1, f.aliceVamp());
        assertThat(combatDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(combatDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(ofCombat1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }

        // Only one Obedient Flesh per round
        assertThat(usableDefinitions(f.game(), ofCombat2, f.aliceVamp())).isEmpty();
        assertThat(combat.effectiveStrength(f.aliceVamp().id())).isEqualTo(2); // base 1 + 1

        // Advance to CHOOSE_STRIKES, both hand strike -> ally deals 1 damage to Alice, Alice prevents 1
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.CHOOSE_STRIKES);
        int bloodBeforeDamage = f.aliceVamp().optionalInteger(Attributes.BLOOD, 0);
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        int packetId = combat.pendingDamagePackets().stream()
                .filter(p -> f.aliceVamp().id().equals(p.targetMinionId()))
                .findFirst()
                .orElseThrow()
                .packetId();
        UUID preventEffectId = combat.attachedEffects().stream()
                .filter(e -> "102255:combat".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        f.game().input().receive(f.aliceExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(preventEffectId).grantId("prevent").packetId(packetId).amount(1).build());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBeforeDamage);
    }

    @Test
    void swiftCoverDodgesInCombatOrGrantsStealth() {
        TwoPlayerFixture f = createFixture("201736", "201711"); // Agnieszka (OBF, Cathari)
        View scStealth = createCard(f.game(), f.alice(), "102342", Region.HAND);
        View scDodge = createCard(f.game(), f.alice(), "102342", Region.HAND);

        startBleed(f);
        List<GameActionDefinition> modDefs = usableDefinitions(f.game(), scStealth, f.aliceVamp());
        assertThat(modDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(modDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(scStealth.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);

        // Bob blocks with +1 intercept
        f.bobVamp().set(Attributes.INTERCEPT, 1);
        passUntilState(f.game(), f.alice(), f.bob(), ActionState.SELECT_BLOCKERS);
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobVamp().id()).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclareBlocked.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drain(f.game());
        passAllActionImpulse(f.game(), f.alice(), f.bob());

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        passCombatToStep(f.game(), f.alice(), f.bob(), CombatStep.CHOOSE_STRIKES);

        int aliceBloodBefore = f.aliceVamp().optionalInteger(Attributes.BLOOD, 0);
        List<GameActionDefinition> dodgeDefs = usableDefinitions(f.game(), scDodge, f.aliceVamp());
        assertThat(dodgeDefs).hasSize(1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(dodgeDefs.getFirst().id())
                .subjectId(f.aliceVamp().id()).providerId(scDodge.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        if (f.bob().id().equals(f.game().view().currentCombat().flatMap(CombatView::impulsePlayerId).orElse(null))) {
            f.game().input().receive(f.bobExtId(), PassCombatImpulse.builder()
                    .gameId(f.game().id()).playerId(f.bob().id()).build());
            drain(f.game());
        }

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.DODGE).build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drain(f.game());

        // Dodge avoided Bob's hand strike -> no damage taken
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(aliceBloodBefore);
    }
}
