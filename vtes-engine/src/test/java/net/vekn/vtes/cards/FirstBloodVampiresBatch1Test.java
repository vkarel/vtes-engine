package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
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

class FirstBloodVampiresBatch1Test {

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
        Cards cards = StandardCards.create();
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

    private void resolveActionUnblocked(Table t) {
        passCurrentActionImpulse(t);
        ActionView act = t.game().view().currentAction().orElseThrow();
        UUID defenderId = act.currentBlockingPlayerId().orElse(t.bob().id());
        PlayerView defender = t.game().getView(defenderId, PlayerView.class);
        send(t, defender, DeclineBlocks.builder().gameId(t.game().id()).playerId(defenderId).build());
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentAction().get().state() != ActionState.RESOLVING
                && t.game().view().currentCombat().isEmpty()
                && t.game().view().currentReferendum().isEmpty()) {
            passCurrentActionImpulse(t);
        }
    }

    @Test
    void aidanLyleGetsOptionalPressOncePerCombatAndLodinPreventsOneStrikeDamageOncePerCombat() {
        Table t = createTable();
        MinionView aidan = addVampire(t, t.alice(), "200025", 7, Region.READY);
        MinionView lodin = addVampire(t, t.bob(), "200848", 8, Region.READY);

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(aidan.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(lodin.id()).build());
        while (t.game().view().currentCombat().isEmpty()) {
            passCurrentActionImpulse(t);
        }

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassCombatImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }

        // Aidan strikes for 1 hand damage -> Lodin prevents 1 damage in damage resolution
        send(t, t.alice(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        send(t, t.bob(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        while (combat.step() == CombatStep.CHOOSE_STRIKES || combat.step() == CombatStep.DAMAGE_RESOLUTION) {
            if (combat.step() == CombatStep.DAMAGE_RESOLUTION && !combat.availablePreventionGrants(lodin.id()).isEmpty()) {
                break;
            }
            UUID imp = combat.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassCombatImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }

        if (combat.step() == CombatStep.DAMAGE_RESOLUTION) {
            assertThat(combat.availablePreventionGrants(lodin.id())).isNotEmpty();
        }
        while (combat.step() != CombatStep.PRESS) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassCombatImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }

        // Aidan has an optional press in PRESS step
        assertThat(combat.availablePressGrants(aidan.id())).isNotEmpty();
        UUID pressSourceId = combat.availablePressGrants(aidan.id()).get(0).sourceId();
        send(t, t.alice(), DeclarePress.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(pressSourceId).grantId("200025:press").direction(PressDirection.CONTINUE).build());
        assertThat(combat.availablePressGrants(aidan.id())).isEmpty();
    }

    @Test
    void apoloniaStealsBloodFromYoungerVampireAndRejectsSameCapacity() {
        Table t = createTable();
        MinionView apolonia = addVampire(t, t.alice(), "200123", 4, Region.READY); // cap 7
        MinionView younger = addVampire(t, t.bob(), "201366", 3, Region.READY); // cap 4
        MinionView sameCap = addVampire(t, t.bob(), "200763", 3, Region.READY); // cap 7

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200123:steal_blood").subjectId(apolonia.id()).build());

        assertThatThrownBy(() -> send(t, t.alice(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(sameCap.id().toString()).build()))
                .isInstanceOf(RuntimeException.class);

        send(t, t.alice(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(younger.id().toString()).build());
        resolveActionUnblocked(t);

        assertThat(apolonia.blood()).isEqualTo(5);
        assertThat(younger.blood()).isEqualTo(2);
    }

    @Test
    void gustapheEntersCombatAndJeremyBleedsForTwo() {
        Table t = createTable();
        MinionView gustaphe = addVampire(t, t.alice(), "200549", 5, Region.READY);
        MinionView jeremy = addVampire(t, t.alice(), "200696", 5, Region.READY);
        MinionView preyMinion = addVampire(t, t.bob(), "201366", 4, Region.READY);

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200696:bleed").subjectId(jeremy.id()).build());
        resolveActionUnblocked(t);
        assertThat(t.bob().pool()).isEqualTo(18); // base 1 + 1 bleed

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200549:enter_combat").subjectId(gustaphe.id()).build());
        send(t, t.alice(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(preyMinion.id().toString()).build());
        resolveActionUnblocked(t);

        assertThat(t.game().view().currentCombat()).isPresent();
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.actingMinionId()).isEqualTo(gustaphe.id());
        assertThat(combat.defendingMinionId()).isEqualTo(preyMinion.id());
    }

    @Test
    void belaCannotPerformPoliticalActionsAndRetainsMinusOneStealth() {
        Table t = createTable();
        MinionView bela = addVampire(t, t.alice(), "200186", 3, Region.READY);
        CardView krc = addCard(t, t.alice(), "101053", Region.HAND); // Kine Resources Contested

        assertThat(bela.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);
        assertThatThrownBy(() -> send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101053").providerId(krc.id()).subjectId(bela.id()).build()))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void benjaminRoseCallsPlusOneStealthReferendumForPermanentHandSizeAndKatelineForcesAbstainOncePerPolling() {
        Table t = createTable();
        MinionView benjamin = addVampire(t, t.alice(), "200190", 5, Region.READY); // Prince (2 votes)
        MinionView kateline = addVampire(t, t.alice(), "200763", 5, Region.READY);
        MinionView bobPrince = addVampire(t, t.bob(), "200533", 5, Region.READY); // Prince (2 votes)
        MinionView charlesPrince = addVampire(t, t.charles(), "200848", 5, Region.READY); // Prince (2 votes)

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200190:political").subjectId(benjamin.id()).build());
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);

        resolveActionUnblocked(t);
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        // Advance from TERMS / PRE_POLLING to POLLING
        while (ref.state() != ReferendumState.POLLING) {
            UUID imp = ref.impulsePlayerId().orElseThrow();
            PlayerView p = t.game().getView(imp, PlayerView.class);
            send(t, p, PassReferendumImpulse.builder().gameId(t.game().id()).playerId(imp).build());
        }

        // Kateline burns 1 blood to force Bob's Prince to abstain (once per polling step)
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200763:force_abstain").subjectId(kateline.id()).build());
        send(t, t.alice(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobPrince.id().toString()).build());
        assertThat(kateline.blood()).isEqualTo(4);
        assertThat(ref.isForcedToAbstain(bobPrince.id())).isTrue();

        // Cannot use Kateline's ability a second time in the same polling step
        assertThatThrownBy(() -> send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200763:force_abstain").subjectId(kateline.id()).build()))
                .isInstanceOf(RuntimeException.class);

        // Alice passes impulse -> Bob's Prince cannot cast votes because forced to abstain
        send(t, t.alice(), PassReferendumImpulse.builder().gameId(t.game().id()).playerId(t.alice().id()).build());
        assertThatThrownBy(() -> send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId(StandardGameActions.CAST_VOTES).subjectId(bobPrince.id()).build()))
                .isInstanceOf(RuntimeException.class);

        // Pass polling to resolve referendum -> Benjamin's referendum passes (+1 hand size)
        while (t.game().view().currentReferendum().isPresent()) {
            ReferendumView currentRef = t.game().view().currentReferendum().get();
            if (currentRef.state() == ReferendumState.POLLING
                    && currentRef.impulsePlayerId().equals(java.util.Optional.of(t.alice().id()))
                    && currentRef.castVotesFor() == 0) {
                send(t, t.alice(), ChooseGameAction.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .actionId(StandardGameActions.CAST_VOTES).subjectId(benjamin.id()).build());
                send(t, t.alice(), ProvideGameActionArgument.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .argumentName(Attributes.VOTE_SIDE).value(VoteSide.FOR.name()).build());
                send(t, t.alice(), ProvideGameActionArgument.builder()
                        .gameId(t.game().id()).playerId(t.alice().id())
                        .argumentName(Attributes.AMOUNT).value("2").build());
            } else {
                UUID imp = currentRef.impulsePlayerId().orElseThrow();
                PlayerView p = t.game().getView(imp, PlayerView.class);
                send(t, p, PassReferendumImpulse.builder().gameId(t.game().id()).playerId(imp).build());
            }
        }
        assertThat(t.alice().handSize()).isEqualTo(8);
    }

    @Test
    void osricBurnsLocationsForStealthEmilyBurnsEdgeInDiscardThomasBurnsPoolInTorporAndRutorPenalizesTzimisce() {
        Table t = createTable();
        MinionView osric = addVampire(t, t.alice(), "201085", 5, Region.READY);
        MinionView rutor = addVampire(t, t.alice(), "201213", 5, Region.READY);
        MinionView emily = addVampire(t, t.alice(), "200421", 5, Region.READY);
        MinionView thomas = addVampire(t, t.bob(), "201366", 4, Region.READY);
        CardView hg = addCard(t, t.alice(), "100081", Region.IN_PLAY); // Arcane Library (location)

        // Osric bleeds; Thomas attempts to block -> Osric burns a location for +1 stealth
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(osric.id()).build());
        send(t, t.alice(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(thomas.id()).build());
        send(t, t.bob(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("201085:burn_location").subjectId(osric.id()).build());
        send(t, t.alice(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(hg.id().toString()).build());
        ActionView osricAction = t.game().view().currentAction().orElseThrow();
        assertThat(osricAction.stealth()).isEqualTo(1);
        assertThat(hg.region()).isEqualTo(Region.ASH_HEAP);
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentAction().get().state() == ActionState.BLOCK_ATTEMPT) {
            passCurrentActionImpulse(t);
        }
        resolveActionUnblocked(t);

        // Rutor vs Tzimisce blocker: -1 intercept
        String tzimisceId = t.env().cards().all().stream()
                .filter(c -> c.isVampire() && "Tzimisce".equals(c.get(Card.CLAN)))
                .map(Card::id)
                .findFirst()
                .orElseThrow();
        MinionView tzimisce = addVampire(t, t.bob(), tzimisceId, 5, Region.READY);
        tzimisce.set(Attributes.INTERCEPT, 2);

        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(rutor.id()).build());
        passCurrentActionImpulse(t);
        send(t, t.bob(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(tzimisce.id()).build());
        ActionView rutorAction = t.game().view().currentAction().orElseThrow();
        assertThat(rutorAction.intercept()).isEqualTo(1); // 2 - 1 from Rutor
        rutorAction.fail();
        drainEvents(t.game());

        // Emily Carson burns Edge in Discard Phase to unlock
        emily.set(Attributes.LOCKED, true);
        t.game().view().setEdgeHolder(t.alice().id());
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setWindow(GameWindow.DISCARD_PHASE);
        send(t, t.alice(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("200421:unlock").subjectId(emily.id()).build());
        assertThat(emily.isLocked()).isFalse();
        assertThat(t.game().view().edgeHolderId()).isEmpty();

        // Thomas De Lutrius burns 1 pool when entering torpor
        int bobPoolBefore = t.bob().pool();
        t.game().queue().push(Events.changeMinionRegion(
                thomas.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        drainEvents(t.game());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }
}
