package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

class FirstBloodVampiresBatch2ATest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Map<String, Card> cardMap = new HashMap<>();
        StandardCards.create().all().forEach(c -> cardMap.put(c.id(), c));

        cardMap.put("test:put-vamp", CardBuilder.create("test:put-vamp")
                .name("Put Vampire In Play")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .putsVampireInPlay()
                                .directed(false)
                                .resolveAction((g, a) -> {
                                }))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked()))
                        .usable(StandardGameActions.handProviderUsable()))
                .build());

        cardMap.put("test:blood-hunt-pol", CardBuilder.create("test:blood-hunt-pol")
                .name("Test Blood Hunt")
                .type("Political Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .political(ReferendumDefinition.builder("test:blood-hunt-ref"))
                        .assignable(CardRequirements.isVampire())
                        .usable(CardRequirements.allOf(
                                CardRequirements.inPhase(Phase.MINION),
                                CardRequirements.isReadyAndUnlocked()))
                        .usable(StandardGameActions.handProviderUsable()))
                .build());

        cardMap.put("test:press-vamp", CardBuilder.create("test:press-vamp")
                .name("Press Vampire")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(5)
                .combatEffect(CombatEffectDefinition.builder("test:press-vamp:combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("test:press-vamp:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .build());

        CardsRepository cards = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .triggerDefinitions(StandardTriggers.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);

        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        charlesE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        charlesE.set(Attributes.MASTER_ACTIONS, "1");

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                env, game,
                game.getView(aliceE.id(), PlayerView.class), aliceExt,
                game.getView(bobE.id(), PlayerView.class), bobExt,
                game.getView(charlesE.id(), PlayerView.class), charlesExt);
    }

    private MinionView addVampire(Table t, PlayerView owner, String cardId, int blood, Region region) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, Integer.toString(blood))
                .build();
        t.game().registerEntity(e);
        owner.reconcile();
        return t.game().getView(e.id(), MinionView.class);
    }

    private CardView addCard(Table t, PlayerView owner, String cardId, Region region) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, "0")
                .build();
        t.game().registerEntity(e);
        owner.reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private UUID extIdFor(Table t, UUID playerId) {
        if (playerId.equals(t.alice().id())) {
            return t.aliceExt();
        }
        if (playerId.equals(t.bob().id())) {
            return t.bobExt();
        }
        return t.charlesExt();
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(prio));
            drainEvents(game);
        }
    }

    private void send(Table t, PlayerView player, InboundGameMessage msg) {
        t.game().input().receive(extIdFor(t, player.id()), msg);
        drainEvents(t.game());
        passAllCancelPriority(t.game());
    }

    private void passCurrentActionImpulse(Table t) {
        ActionView act = t.game().view().currentAction().orElseThrow();
        UUID imp = act.impulsePlayerId().orElseThrow();
        PlayerView p = t.game().getView(imp, PlayerView.class);
        if (act.state() == ActionState.BLOCK_ATTEMPT && act.blockingMinionId().isPresent()) {
            if (imp.equals(act.actingPlayerId()) && act.intercept() >= act.stealth()) {
                send(t, p, net.vekn.vtes.messages.DeclareBlocked.builder()
                        .gameId(t.game().id()).playerId(imp).build());
                return;
            }
            if (act.canPlayerCeaseBlock(imp)) {
                send(t, p, net.vekn.vtes.messages.CeaseBlock.builder()
                        .gameId(t.game().id()).playerId(imp).build());
                return;
            }
        }
        send(t, p, PassActionImpulse.builder().gameId(t.game().id()).playerId(imp).build());
    }

    @Test
    void gemGhastlyMeetsVentrueCardRequirementOnlyWhileRemainingMalkavianInPlay() {
        Table t = createTable();
        MinionView gem = addVampire(t, t.alice(), "200498", 6, Region.READY);

        assertThat(CardRequirements.meetsClanRequirement("Ventrue").test(t.game(), gem)).isTrue();
        assertThat(CardRequirements.meetsClanRequirement("Malkavian").test(t.game(), gem)).isTrue();
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), gem)).isFalse();
        assertThat(CardRequirements.hasClan("Malkavian").test(t.game(), gem)).isTrue();
        assertThat(CardRequirements.controlsMinionMatching(CardRequirements.meetsClanRequirement("Ventrue"))
                .test(t.game(), t.alice())).isTrue();
    }

    @Test
    void joaoBileCannotBlockTitledWhileUntitledAndGetsStealthPuttingVampiresInPlay() {
        Table t = createTable();
        MinionView joao = addVampire(t, t.bob(), "200707", 5, Region.READY);
        MinionView titled = addVampire(t, t.alice(), "200533", 5, Region.READY); // Prince
        MinionView untitled = addVampire(t, t.alice(), "200144", 5, Region.READY); // untitled

        // Titled vampire bleeds -> untitled João cannot block
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(titled.id()).build());
        passCurrentActionImpulse(t);
        assertThatThrownBy(() -> send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(joao.id()).build()))
                .isInstanceOf(RuntimeException.class);
        send(t, t.bob(), DeclineBlocks.builder().gameId(t.game().id()).playerId(t.bob().id()).build());
        while (t.game().view().currentAction().isPresent()) {
            passCurrentActionImpulse(t);
        }

        // Untitled vampire bleeds -> João CAN block
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(untitled.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(joao.id()).build());
        ActionView act = t.game().view().currentAction().orElseThrow();
        assertThat(act.blockingMinionId()).contains(joao.id());
        act.fail();
        drainEvents(t.game());

        // If João gains a title, he CAN block titled vampires
        titled.set(Attributes.LOCKED, false);
        joao.set(Attributes.TITLE, Title.PRINCE);
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(titled.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(joao.id()).build());
        act = t.game().view().currentAction().orElseThrow();
        assertThat(act.blockingMinionId()).contains(joao.id());
        act.fail();
        drainEvents(t.game());

        // João performing putsVampireInPlay action gets +1 stealth
        MinionView aliceJoao = addVampire(t, t.alice(), "200707", 5, Region.READY);
        CardView putVamp = addCard(t, t.alice(), "test:put-vamp", Region.HAND);
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("test:put-vamp").providerId(putVamp.id()).subjectId(aliceJoao.id()).build());
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
    }

    @Test
    void tylerMcGillCannotBlockNosferatuAndGetsBonusVoteAfterEdgeBurnedAndTroiusCannotVoteAgainstBloodHunt() {
        Table t = createTable();
        MinionView nosferatu = addVampire(t, t.alice(), "200185", 5, Region.READY);
        MinionView tyler = addVampire(t, t.bob(), "201398", 4, Region.READY);
        MinionView troius = addVampire(t, t.bob(), "201388", 8, Region.READY); // Prince (2 votes)
        MinionView caller = addVampire(t, t.alice(), "200533", 5, Region.READY);

        // Tyler cannot block Nosferatu
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(nosferatu.id()).build());
        passCurrentActionImpulse(t);
        assertThatThrownBy(() -> send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(tyler.id()).build()))
                .isInstanceOf(RuntimeException.class);
        send(t, t.bob(), DeclineBlocks.builder().gameId(t.game().id()).playerId(t.bob().id()).build());
        while (t.game().view().currentAction().isPresent()) {
            passCurrentActionImpulse(t);
        }

        // Blood hunt referendum: Alice burns Edge for a vote -> Tyler gains +1 vote; Troius cannot vote AGAINST
        CardView bh = addCard(t, t.alice(), "test:blood-hunt-pol", Region.HAND);
        t.game().view().setEdgeHolder(t.alice().id());
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("test:blood-hunt-pol").providerId(bh.id()).subjectId(caller.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclineBlocks.builder().gameId(t.game().id()).playerId(t.bob().id()).build());
        while (t.game().view().currentReferendum().isEmpty()) {
            passCurrentActionImpulse(t);
        }

        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        ref.setBloodHunt(true);
        while (ref.state() != ReferendumState.POLLING) {
            UUID imp = ref.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassReferendumImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }

        assertThat(ref.availableVotesForMinion(tyler)).isZero();

        // Alice burns Edge for 1 vote -> Tyler now has 1 vote
        send(t, t.alice(), net.vekn.vtes.messages.CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .side(VoteSide.FOR).burnEdge().build());

        assertThat(ref.availableVotesForMinion(tyler)).isEqualTo(1);

        // Pass to Bob: Troius cannot vote AGAINST blood hunt, but CAN vote FOR
        send(t, t.alice(), PassReferendumImpulse.builder().gameId(t.game().id()).playerId(t.alice().id()).build());
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId(StandardGameActions.CAST_VOTES).subjectId(troius.id()).build());
        assertThatThrownBy(() -> send(t, t.bob(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.VOTE_SIDE).value(VoteSide.AGAINST.name()).build()))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void petraDealsAggravatedToBaaliBurnsContinuePressBloodAndHaroldExposesOpponentHandInCombat() {
        Table t = createTable();
        String baaliId = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Baali".equals(c.get(Card.CLAN)))
                .map(Card::id)
                .findFirst()
                .orElseThrow();

        MinionView petra = addVampire(t, t.alice(), "201116", 5, Region.READY);
        MinionView baali = addVampire(t, t.bob(), baaliId, 5, Region.READY);
        MinionView harold = addVampire(t, t.alice(), "200571", 6, Region.READY);
        MinionView pressOpp = addVampire(t, t.bob(), "test:press-vamp", 5, Region.READY);
        CardView bobHandCard = addCard(t, t.bob(), "100046", Region.HAND);

        // Outside combat: Alice does NOT see Bob's hand card
        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate beforeCombat = serializer.project(t.game(), t.alice().id());
        assertThat(beforeCombat.entities().stream().anyMatch(e -> e.id().equals(bobHandCard.id()))).isFalse();

        // Combat 1: Harold Tanner vs Bob's minion -> Alice sees Bob's hand card
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(harold.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(pressOpp.id()).build());
        while (t.game().view().currentCombat().isEmpty()) {
            passCurrentActionImpulse(t);
        }
        ClientGameUpdate duringHaroldCombat = serializer.project(t.game(), t.alice().id());
        assertThat(duringHaroldCombat.entities().stream().anyMatch(e -> e.id().equals(bobHandCard.id()))).isTrue();
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c1 = t.game().view().currentCombat().get();
            if (c1.step() == CombatStep.CHOOSE_STRIKES) {
                send(t, t.alice(), net.vekn.vtes.messages.ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .kind(net.vekn.vtes.enums.StrikeKind.HAND_STRIKE).build());
                send(t, t.bob(), net.vekn.vtes.messages.ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.bob().id())
                        .kind(net.vekn.vtes.enums.StrikeKind.HAND_STRIKE).build());
                continue;
            }
            UUID imp = c1.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassCombatImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }
        harold.set(Attributes.LOCKED, false);
        pressOpp.set(Attributes.LOCKED, false);

        // Combat 2: Petra vs pressOpp (and Baali damage packet check)
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(petra.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(pressOpp.id()).build());
        while (t.game().view().currentCombat().isEmpty()) {
            passCurrentActionImpulse(t);
        }
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        combat.addPendingDamagePacket(new DamagePacket(
                1, baali.id(), DamageSourceKind.MINION, petra.id(), null, DamageType.NORMAL, 2, 0));
        assertThat(combat.pendingDamagePackets().get(0).damageType()).isEqualTo(DamageType.AGGRAVATED);
        combat.clearPendingDamagePackets();

        while (combat.step() != CombatStep.PRESS) {
            if (combat.step() == CombatStep.CHOOSE_STRIKES) {
                send(t, t.alice(), net.vekn.vtes.messages.ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .kind(net.vekn.vtes.enums.StrikeKind.HAND_STRIKE).build());
                send(t, t.bob(), net.vekn.vtes.messages.ChooseStrike.builder()
                        .gameId(t.game().id()).playerId(t.bob().id())
                        .kind(net.vekn.vtes.enums.StrikeKind.HAND_STRIKE).build());
                continue;
            }
            UUID imp = combat.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassCombatImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }
        if (combat.impulsePlayerId().equals(java.util.Optional.of(t.alice().id()))) {
            send(t, t.alice(), PassCombatImpulse.builder().gameId(t.game().id()).playerId(t.alice().id()).build());
        }
        UUID pressSourceId = combat.availablePressGrants(pressOpp.id()).get(0).sourceId();
        int bloodBeforePress = pressOpp.blood();
        send(t, t.bob(), DeclarePress.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .sourceId(pressSourceId).grantId("test:press-vamp:press").direction(PressDirection.CONTINUE).build());
        assertThat(pressOpp.blood()).isEqualTo(bloodBeforePress - 1); // burned 1 blood for continuing combat with Petra
    }
}
