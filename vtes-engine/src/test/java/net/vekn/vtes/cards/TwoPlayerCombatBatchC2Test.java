package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end integration tests for Combat Batch C2 cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerCombatBatchC2Test {

    private record Fixture(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId) {
    }

    private Fixture createStandardFixture() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExtId);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExtId);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);

        for (int i = 0; i < 6; i++) {
            addLibraryCard(game, alice.id(), "100567", i);
            addLibraryCard(game, bob.id(), "100567", i);
        }
        game.reconcile();
        return new Fixture(env, game, alice, aliceExtId, bob, bobExtId);
    }

    private static MinionView addVampire(
            Game game,
            PlayerView controller,
            int capacity,
            int blood,
            Sect sect,
            String path,
            Map<String, DisciplineLevel> disciplines) {
        Entity.Builder builder = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.CAPACITY, capacity)
                .attribute(Attributes.BLOOD, blood);
        if (sect != null) {
            builder.attribute(Attributes.SECT, sect.name());
        }
        if (path != null) {
            builder.attribute(Card.PATH, path);
        }
        for (Map.Entry<String, DisciplineLevel> entry : disciplines.entrySet()) {
            builder.attribute(entry.getKey(), entry.getValue());
        }
        Entity entity = builder.build();
        game.registerEntity(entity);
        game.reconcile();
        return game.getView(entity.id(), MinionView.class);
    }

    private static View addEquippedWeapon(Game game, PlayerView controller, MinionView bearer, String cardId) {
        Entity weapon = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.ATTACHED_TO, bearer.id())
                .build();
        game.registerEntity(weapon);
        game.reconcile();
        return game.getView(weapon.id());
    }

    private static View addHandCard(Game game, PlayerView controller, String cardId, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, controller.id())
                .attribute(Attributes.CONTROLLER, controller.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static void addLibraryCard(Game game, UUID ownerId, String cardId, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, ownerId)
                .attribute(Attributes.CONTROLLER, ownerId)
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // Drain all queued events
        }
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    private static UUID extIdFor(Fixture f, UUID playerId) {
        return f.alice().id().equals(playerId) ? f.aliceExtId() : f.bobExtId();
    }

    private static CombatView startRushCombat(Fixture f, MinionView actor, MinionView defender, int handIndex) {
        View bumsRush = addHandCard(f.game(), f.alice(), "100266", handIndex);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("100266")
                .subjectId(actor.id())
                .providerId(bumsRush.id())
                .build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(defender.id().toString())
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), DeclineBlocks.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.alice().id()).build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id()).playerId(f.bob().id()).build());
        drainEvents(f.game());
        return f.game().view().currentCombat().orElseThrow();
    }

    private static void passCombatImpulse(Fixture f, CombatView combat) {
        UUID holder = combat.impulsePlayerId().orElseThrow();
        f.game().input().receive(extIdFor(f, holder), PassCombatImpulse.builder()
                .gameId(f.game().id())
                .playerId(holder)
                .build());
        drainEvents(f.game());
    }

    private static void passBothCombatImpulses(Fixture f, CombatView combat) {
        passCombatImpulse(f, combat);
        passCombatImpulse(f, combat);
    }

    private static void ensureImpulse(Fixture f, CombatView combat, UUID targetPlayerId) {
        if (!targetPlayerId.equals(combat.impulsePlayerId().orElse(null))) {
            passCombatImpulse(f, combat);
        }
    }

    private static void playCombatCard(
            Fixture f,
            PlayerView player,
            MinionView combatant,
            View handCard,
            String actionId) {
        f.game().input().receive(extIdFor(f, player.id()), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(player.id())
                .actionId(actionId)
                .subjectId(combatant.id())
                .providerId(handCard.id())
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());
    }

    @Test
    void diversionCoversLimitedAdditionalStrikePreventionAndRangedStealWithManeuver() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 4, Sect.ANARCH, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.INFERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR,
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        View aliceDivTha = addHandCard(f.game(), f.alice(), "100563", 0);
        View aliceDivCel = addHandCard(f.game(), f.alice(), "100563", 1);
        View bobDivFor = addHandCard(f.game(), f.bob(), "100563", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);

        // Alice plays [cel] Diversion -> 1 limited additional strike
        playCombatCard(f, f.alice(), aliceActor, aliceDivCel, "100563");
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);

        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE

        // Alice plays [tha] Diversion and maneuvers to LONG range
        ensureImpulse(f, combat, f.alice().id());
        playCombatCard(f, f.alice(), aliceActor, aliceDivTha, "100563_3");
        CombatEffectView thaEffect = combat.attachedEffects().stream()
                .filter(e -> "100563:tha".equals(e.definitionId()))
                .findFirst()
                .orElseThrow();
        ensureImpulse(f, combat, f.alice().id());
        f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(thaEffect.id()).grantId("maneuver").targetRange(CombatRange.LONG).build());
        drainEvents(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        // Pass 0: Alice steals 1 blood at LONG range (4 -> 5, Bob 5 -> 4)
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(thaEffect.id()).strikeDefinitionId("100563:tha").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.NONE).build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(5);
        assertThat(bobDefender.blood()).isEqualTo(4);

        // Test [for] Diversion prevention (2 damage) in a fresh close-range strike (Bob has 0 additional strikes -> already NONE)
        combat.setRange(CombatRange.CLOSE);
        passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        ensureImpulse(f, combat, f.bob().id());
        playCombatCard(f, f.bob(), bobDefender, bobDivFor, "100563_2");
        CombatEffectView forEffect = combat.attachedEffects().stream()
                .filter(e -> "100563_2".equals(e.definitionId()))
                .findFirst()
                .orElseThrow();
        int bobPacket = combat.pendingDamagePackets().stream()
                .filter(p -> bobDefender.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow().packetId();
        ensureImpulse(f, combat, f.bob().id());
        f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .sourceId(forEffect.id()).grantId("prevent").packetId(bobPacket).amount(1).build());
        drainEvents(f.game());
        passBothCombatImpulses(f, combat);
        assertThat(bobDefender.blood()).isEqualTo(4);
    }

    @Test
    void dustUpCoversUndodgeableHandStrikeDodgeWithAdditionalStrikeAndPotenceStrike() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.INFERIOR,
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, Sect.ANARCH, null, Map.of(
                Disciplines.POTENCE, DisciplineLevel.INFERIOR));

        View aliceDustAni = addHandCard(f.game(), f.alice(), "100597", 0);
        View bobDodge = addHandCard(f.game(), f.bob(), "100567", 0);
        View bobDustPot = addHandCard(f.game(), f.bob(), "100597", 1);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        // Alice plays [ani] Dust Up -> hand strike +1 (2N), cannot be dodged
        playCombatCard(f, f.alice(), aliceActor, aliceDustAni, "100597");
        CombatEffectView aniEffect = combat.attachedEffects().stream()
                .filter(e -> "100597".equals(e.definitionId())).findFirst().orElseThrow();
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).sourceCardId(aniEffect.id()).strikeDefinitionId("100597:ani").build());
        drainEvents(f.game());

        // Bob plays Dodge, but [ani] Dust Up cannot be dodged -> Bob still takes 2 damage
        playCombatCard(f, f.bob(), bobDefender, bobDodge, "100567");
        CombatEffectView dodgeEffect = combat.attachedEffects().stream()
                .filter(e -> "100567".equals(e.definitionId())).findFirst().orElseThrow();
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.DODGE).sourceCardId(dodgeEffect.id()).strikeDefinitionId("100567").build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        passBothCombatImpulses(f, combat);
        assertThat(bobDefender.blood()).isEqualTo(3);

        // Also verify [pot] Dust Up (+2 hand strike) and [cel] Dust Up (dodge + 1 limited additional strike) in Round 2
        combat.setPressContinues(true);
        passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> PRESS
        passBothCombatImpulses(f, combat); // PRESS -> END_OF_ROUND
        passBothCombatImpulses(f, combat); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        View aliceDustCel = addHandCard(f.game(), f.alice(), "100597", 2);
        playCombatCard(f, f.alice(), aliceActor, aliceDustCel, "100597_2");
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        CombatEffectView celEffect = combat.attachedEffects().stream()
                .filter(e -> "100597_2".equals(e.definitionId())).findFirst().orElseThrow();
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.DODGE).sourceCardId(celEffect.id()).strikeDefinitionId("100597:dodge").build());
        drainEvents(f.game());

        playCombatCard(f, f.bob(), bobDefender, bobDustPot, "100597_3");
        CombatEffectView potEffect = combat.attachedEffects().stream()
                .filter(e -> "100597_3".equals(e.definitionId())).findFirst().orElseThrow();
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).sourceCardId(potEffect.id()).strikeDefinitionId("100597:pot").build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(5); // Dodged Bob's [pot] strike
        assertThat(combat.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    @Test
    void bloodFuryRequiresCloseRangeBlocksFortitudePreventionAndSuppressesOpposingWeaponDamage() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 6, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));
        View magnum = addEquippedWeapon(f.game(), f.bob(), bobDefender, "100001"); // .44 Magnum (2R)

        View bloodFury = addHandCard(f.game(), f.alice(), "100201", 0);
        View skinOfSteel = addHandCard(f.game(), f.bob(), "101792", 0); // [for] Prevent 1

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        combat.setRange(CombatRange.LONG);
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        // Not usable at LONG range
        assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, bloodFury, "100201_2"))
                .isInstanceOf(EngineInvalidArgumentException.class);

        combat.setRange(CombatRange.CLOSE);
        playCombatCard(f, f.alice(), aliceActor, bloodFury, "100201_2"); // costs 1 blood -> 4 left
        assertThat(aliceActor.blood()).isEqualTo(4);
        CombatEffectView furyEffect = combat.attachedEffects().stream()
                .filter(e -> "100201_2".equals(e.definitionId())).findFirst().orElseThrow();

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.HAND_STRIKE).sourceCardId(furyEffect.id()).strikeDefinitionId("100201:sup").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(magnum.id()).build());
        drainEvents(f.game());

        // Bob's .44 Magnum inflicted 0 damage; Alice's 3N damage cannot be prevented by Skin of Steel ([for])
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(combat.pendingDamagePackets()).hasSize(1);
        ensureImpulse(f, combat, f.bob().id());
        playCombatCard(f, f.bob(), bobDefender, skinOfSteel, "101792");
        CombatEffectView skinEffect = combat.attachedEffects().stream()
                .filter(e -> "101792".equals(e.definitionId())).findFirst().orElseThrow();
        int packetId = combat.pendingDamagePackets().getFirst().packetId();

        ensureImpulse(f, combat, f.bob().id());
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .sourceId(skinEffect.id()).grantId("prevent").packetId(packetId).amount(1).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);

        passBothCombatImpulses(f, combat);
        assertThat(aliceActor.blood()).isEqualTo(4); // Weapon damage suppressed
        assertThat(bobDefender.blood()).isEqualTo(2); // 6 - 1 (Skin of Steel) - 3N unprevented
    }

    @Test
    void soulBurnDealsRangedUnpreventableByFortitudeAndSuppressesOpposingWeaponDamage() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.FORTITUDE, DisciplineLevel.INFERIOR));
        View magnum = addEquippedWeapon(f.game(), f.bob(), bobDefender, "100001");

        View soulBurn = addHandCard(f.game(), f.alice(), "101829", 0);
        View skinOfSteel = addHandCard(f.game(), f.bob(), "101792", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        combat.setRange(CombatRange.LONG);
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        playCombatCard(f, f.alice(), aliceActor, soulBurn, "101829_2"); // costs 1 blood -> 4 left
        CombatEffectView burnEffect = combat.attachedEffects().stream()
                .filter(e -> "101829_2".equals(e.definitionId())).findFirst().orElseThrow();

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(burnEffect.id()).strikeDefinitionId("101829:sup").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(magnum.id()).build());
        drainEvents(f.game());

        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        ensureImpulse(f, combat, f.bob().id());
        playCombatCard(f, f.bob(), bobDefender, skinOfSteel, "101792");
        CombatEffectView skinEffect = combat.attachedEffects().stream()
                .filter(e -> "101792".equals(e.definitionId())).findFirst().orElseThrow();
        int packetId = combat.pendingDamagePackets().getFirst().packetId();

        ensureImpulse(f, combat, f.bob().id());
        assertThatThrownBy(() -> {
            f.game().input().receive(f.bobExtId(), PreventDamage.builder()
                    .gameId(f.game().id()).playerId(f.bob().id())
                    .sourceId(skinEffect.id()).grantId("prevent").packetId(packetId).amount(1).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);

        passBothCombatImpulses(f, combat);
        assertThat(aliceActor.blood()).isEqualTo(4); // No weapon damage
        assertThat(bobDefender.blood()).isEqualTo(2); // 5 - 1 (Skin of Steel) - 2R
    }

    @Test
    void danceWithTheDevilGrantsCloseManeuverAndPaidExtraCloseManeuverAtSuperior() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, "Caine", Map.of(
                Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        View bobPursuit = addHandCard(f.game(), f.bob(), "101523", 0);
        View aliceDance = addHandCard(f.game(), f.alice(), "102315", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE

        // Alice plays [OBF] Dance with the Devil, Bob maneuvers to LONG
        playCombatCard(f, f.alice(), aliceActor, aliceDance, "102315_2");
        CombatEffectView danceEffect = combat.attachedEffects().stream()
                .filter(e -> "102315_2".equals(e.definitionId())).findFirst().orElseThrow();
        playCombatCard(f, f.bob(), bobDefender, bobPursuit, "101523");
        CombatEffectView pursuitEffect = combat.attachedEffects().stream()
                .filter(e -> "101523".equals(e.definitionId())).findFirst().orElseThrow();
        ensureImpulse(f, combat, f.bob().id());
        f.game().input().receive(f.bobExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .sourceId(pursuitEffect.id()).grantId("maneuver").targetRange(CombatRange.LONG).build());
        drainEvents(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        // Alice uses paid extra_maneuver (burns 1 blood -> 4 left) to return to CLOSE
        ensureImpulse(f, combat, f.alice().id());
        f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(danceEffect.id()).grantId("extra_maneuver").targetRange(CombatRange.CLOSE).build());
        drainEvents(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(aliceActor.blood()).isEqualTo(4);
    }

    @Test
    void mythicFormAppliesCombatStrengthPreventionRoundOneManeuverAndOncePerRoundAggStrike() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 7, null, null, Map.of(
                Disciplines.PROTEAN, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 7, null, null, Map.of());

        View mythic1 = addHandCard(f.game(), f.alice(), "101262", 0);
        View mythic2 = addHandCard(f.game(), f.alice(), "101262", 1);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 2);

        // Play Mythic Form [PRO] in Round 1 BEFORE_RANGE (costs 3 blood -> 4 left, +1 strength -> 2)
        playCombatCard(f, f.alice(), aliceActor, mythic1, "101262_2");
        assertThat(aliceActor.blood()).isEqualTo(4);
        assertThat(combat.effectiveStrength(aliceActor.id())).isEqualTo(2);

        // Second Mythic Form in the same combat is illegal
        ensureImpulse(f, combat, f.alice().id()); // Bob passed -> consecutivePasses = 1
        assertThatThrownBy(() -> playCombatCard(f, f.alice(), aliceActor, mythic2, "101262"))
                .isInstanceOf(EngineInvalidArgumentException.class);

        CombatEffectView mythicEffect = combat.attachedEffects().stream()
                .filter(e -> "101262_2".equals(e.definitionId())).findFirst().orElseThrow();

        passCombatImpulse(f, combat); // Alice passes -> consecutivePasses = 2 -> DETERMINE_RANGE
        // Round 1 maneuver works
        ensureImpulse(f, combat, f.alice().id());
        f.game().input().receive(f.aliceExtId(), DeclareManeuver.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .sourceId(mythicEffect.id()).grantId("maneuver").targetRange(CombatRange.LONG).build());
        drainEvents(f.game());
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        // Use 2R aggravated strike from Mythic Form [PRO]
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(mythicEffect.id()).strikeDefinitionId("101262:strike").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.NONE).build());
        drainEvents(f.game());
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        passBothCombatImpulses(f, combat); // DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> PRESS
        passBothCombatImpulses(f, combat); // PRESS -> END_OF_ROUND completes and sends Bob to torpor
        assertThat(bobDefender.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void voraciousVerminDodgesAndGrantsAdditionalRangedBurnWeaponStrike() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of(
                Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of());
        View magnum = addEquippedWeapon(f.game(), f.bob(), bobDefender, "100001");
        View vermin = addHandCard(f.game(), f.alice(), "102266", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        combat.setRange(CombatRange.LONG);
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        playCombatCard(f, f.alice(), aliceActor, vermin, "102266_2");
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        CombatEffectView dodgeEffect = combat.attachedEffects().stream()
                .filter(e -> "102266_2".equals(e.definitionId())).findFirst().orElseThrow();
        CombatEffectView burnEffect = combat.attachedEffects().stream()
                .filter(e -> "102266:burn_weapon".equals(e.definitionId())).findFirst().orElseThrow();

        // Pass 0: Alice dodges Bob's .44 Magnum shot
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.DODGE).sourceCardId(dodgeEffect.id()).strikeDefinitionId("102266:dodge_sup").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(magnum.id()).build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(5);

        // Pass 1: Alice's additional strike burns Bob's .44 Magnum (Bob has 0 additional strikes -> already NONE)
        passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(burnEffect.id()).strikeDefinitionId("102266:burn_weapon").build());
        drainEvents(f.game());
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void windDanceDodgesAndGrantsLimitedAdditionalDodgeStrikeAtSuperior() {
        Fixture f = createStandardFixture();
        MinionView aliceActor = addVampire(f.game(), f.alice(), 7, 5, null, null, Map.of(
                Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR));
        MinionView bobDefender = addVampire(f.game(), f.bob(), 7, 5, null, null, Map.of(
                Disciplines.CELERITY, DisciplineLevel.INFERIOR));
        View blur = addHandCard(f.game(), f.bob(), "100227", 0);
        View windDance = addHandCard(f.game(), f.alice(), "102185", 0);

        CombatView combat = startRushCombat(f, aliceActor, bobDefender, 1);
        ensureImpulse(f, combat, f.bob().id());
        playCombatCard(f, f.bob(), bobDefender, blur, "100227"); // Bob gets 1 additional strike

        passBothCombatImpulses(f, combat); // BEFORE_RANGE -> DETERMINE_RANGE
        passBothCombatImpulses(f, combat); // DETERMINE_RANGE -> BEFORE_STRIKES
        passBothCombatImpulses(f, combat); // BEFORE_STRIKES -> CHOOSE_STRIKES

        playCombatCard(f, f.alice(), aliceActor, windDance, "102185_2");
        assertThat(combat.additionalStrikes(aliceActor.id())).isEqualTo(1);
        CombatEffectView windEffect = combat.attachedEffects().stream()
                .filter(e -> "102185_2".equals(e.definitionId())).findFirst().orElseThrow();

        // Pass 0: Alice dodges Bob's first hand strike
        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.DODGE).sourceCardId(windEffect.id()).strikeDefinitionId("102185:dodge_sup").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        // Pass 1: Alice's additional strike must be DODGE, dodging Bob's second hand strike too
        passBothCombatImpulses(f, combat); // GAIN_ADDITIONAL_STRIKE -> CHOOSE_STRIKES (pass 1)
        assertThatThrownBy(() -> {
            f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                    .gameId(f.game().id()).playerId(f.alice().id())
                    .kind(StrikeKind.HAND_STRIKE).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class);

        f.game().input().receive(f.aliceExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .kind(StrikeKind.DODGE).sourceCardId(windEffect.id()).strikeDefinitionId("102185:dodge_sup").build());
        drainEvents(f.game());
        f.game().input().receive(f.bobExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        assertThat(aliceActor.blood()).isEqualTo(5); // Dodged both strikes
    }
}
