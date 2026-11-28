package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsAlliesTest {

    private record Table(
            Cards cards,
            Game game,
            GameActionDefinitions defs,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable() {
        Cards cards = StandardCards.create();
        GameActionDefinitions defs = StandardGameActions.create(cards);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(defs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        charlesE.set(Attributes.MASTER_ACTIONS, "1");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        charlesE.set(Attributes.HAND_SIZE, "7");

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
        drainQueue(game);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                cards,
                game,
                defs,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(charlesE.id(), PlayerView.class),
                charlesExt);
    }

    private static List<Card> allAllies() {
        Map<String, Card> raw = new HashMap<>();
        StandardCardsAlliesAndRetainers.register(raw);
        return raw.values().stream()
                .filter(Card::isAlly)
                .toList();
    }

    private static List<Card> allVampires() {
        Map<String, Card> raw = new HashMap<>();
        StandardCardsVampiresGroup1.register(raw);
        StandardCardsVampiresGroup2.register(raw);
        StandardCardsVampiresGroup3.register(raw);
        StandardCardsVampiresGroup4.register(raw);
        StandardCardsVampiresGroup5.register(raw);
        StandardCardsVampiresGroup6.register(raw);
        StandardCardsVampiresGroup7.register(raw);
        return List.copyOf(raw.values());
    }

    private static String findVampireId(Predicate<Card> filter) {
        return allVampires().stream()
                .filter(Card::isVampire)
                .filter(filter)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No matching vampire found"))
                .id();
    }

    private static View addVampireInRegion(Game game, PlayerView owner, String cardId, Region region, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    private static Entity addUncontrolledVampire(Game game, PlayerView owner, String cardId, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.UNCONTROLLED)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return e;
    }

    private static Entity addCardToRegion(Game game, PlayerView owner, String cardId, Region region, int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, index)
                .build();
        game.registerEntity(card);
        owner.reconcile();
        return card;
    }

    private static Entity addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        return addCardToRegion(game, owner, cardId, Region.HAND, index);
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayerId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayerId));
            game.handleEvent();
        }
    }

    private static void drainQueue(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void passImpulseForCurrentHolder(Game game, Table t) {
        UUID impulse = game.view().currentAction()
                .flatMap(ActionView::impulsePlayerId)
                .orElseThrow();
        UUID extId = impulse.equals(t.alice().id()) ? t.aliceExt()
                : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
        game.input().receive(extId, PassActionImpulse.builder()
                .gameId(game.id()).playerId(impulse).build());
        drainQueue(game);
    }

    private static void resolveUnblockedAction(Table t) {
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()) {
            ActionView action = t.game().view().currentAction().orElseThrow();
            UUID impulse = action.impulsePlayerId().orElseThrow();
            if (action.state() == ActionState.SELECT_BLOCKERS
                    && Optional.of(impulse).equals(action.currentBlockingPlayerId())) {
                UUID extId = impulse.equals(t.alice().id()) ? t.aliceExt()
                        : impulse.equals(t.bob().id()) ? t.bobExt() : t.charlesExt();
                t.game().input().receive(extId, DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(impulse).build());
                drainQueue(t.game());
            } else {
                passImpulseForCurrentHolder(t.game(), t);
            }
        }
    }

    private static void declareAndResolveBleed(Table t, UUID minionId) {
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(minionId).build());
        drainQueue(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedAction(t);
    }

    private static void recruitAlly(Table t, View actor, Entity handCard, String actionId, Integer amountArg) {
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(actionId).providerId(handCard.id()).subjectId(actor.id()).build());
        if (amountArg != null) {
            t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                    .gameId(t.game().id()).playerId(t.alice().id())
                    .argumentName(Attributes.AMOUNT).value(amountArg.toString()).build());
        }
        drainQueue(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedAction(t);
    }

    @Test
    void allAlliesDeclareStatsUniquenessAndRecruitAction() {
        List<Card> allies = allAllies();
        assertThat(allies).hasSize(125);

        long uniqueCount = allies.stream().filter(Card::isUnique).count();
        assertThat(uniqueCount).isGreaterThanOrEqualTo(70);

        for (Card ally : allies) {
            assertThat(ally.get(Card.LIFE))
                    .as("life on %s (%s)", ally.name(), ally.id())
                    .isNotBlank();
            assertThat(ally.get(Card.STRENGTH))
                    .as("strength on %s (%s)", ally.name(), ally.id())
                    .isNotBlank();
            assertThat(ally.get(Card.BLEED))
                    .as("bleed on %s (%s)", ally.name(), ally.id())
                    .isNotBlank();
            assertThat(ally.definedGameActions().stream()
                    .filter(def -> def.type() == GameActionType.ACTION)
                    .toList())
                    .as("recruit action on %s (%s)", ally.name(), ally.id())
                    .isNotEmpty();
        }
    }

    @Test
    void recruitingPoolAndBloodAlliesSetsStatsFaceUpUncontrolledAndAdvancesInInfluence() {
        Table t = createTable();
        String lasombraId = findVampireId(c -> "Lasombra".equals(c.get(Card.CLAN)));
        String hecataId = findVampireId(c -> "Hecata".equals(c.get(Card.CLAN)));
        View lasombra = addVampireInRegion(t.game(), t.alice(), lasombraId, Region.READY, 4);
        View hecata = addVampireInRegion(t.game(), t.alice(), hecataId, Region.READY, 5);
        Entity uncontrolledCrypt = addUncontrolledVampire(t.game(), t.alice(), "200012", 1);

        // Pool-cost ally: 100014 Abyssal Hunter (2 pool, 4 life, 3 str, 0 bleed)
        Entity abyssal = addCardToHand(t.game(), t.alice(), "100014", 0);
        // Blood-cost ally: 102286 Aggressive Corpse (2 blood, 3 life, 2 str, 0 bleed)
        Entity corpse = addCardToHand(t.game(), t.alice(), "102286", 1);
        // Bleed-1 ally: 100033 Akhenaten, The Sun Pharaoh (4 pool, 3 life, 3 str, 1 bleed)
        Entity akhenaten = addCardToHand(t.game(), t.alice(), "100033", 2);

        recruitAlly(t, lasombra, abyssal, "100014", null);
        assertThat(t.alice().pool()).isEqualTo(18);
        View abyssalView = t.game().getView(abyssal.id());
        assertThat(abyssalView.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(abyssalView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(abyssalView.optionalInteger(Attributes.STRENGTH, -1)).isEqualTo(3);
        assertThat(abyssalView.optionalInteger(Attributes.BLEED_AMOUNT, -1)).isZero();

        recruitAlly(t, hecata, corpse, "102286", null);
        assertThat(hecata.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        View corpseView = t.game().getView(corpse.id());
        assertThat(corpseView.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(corpseView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
        assertThat(corpseView.optionalInteger(Attributes.STRENGTH, -1)).isEqualTo(2);

        // Unlock hecata to recruit Akhenaten too
        hecata.set(Attributes.LOCKED, false);
        recruitAlly(t, hecata, akhenaten, "100033", null);
        assertThat(t.alice().pool()).isEqualTo(14);
        assertThat(t.game().getView(akhenaten.id()).region()).isEqualTo(Region.UNCONTROLLED);

        // Bob sees Alice's recruited allies face-up with LIFE, while Alice's uncontrolled crypt remains hidden
        ClientStateSerializer serializer = ClientStateSerializer.create();
        ClientGameUpdate bobUpdate = serializer.project(t.game(), t.bob().id());
        ClientEntity bobAbyssal = bobUpdate.entities().stream()
                .filter(e -> e.id().equals(abyssal.id()))
                .findFirst().orElseThrow();
        assertThat(bobAbyssal.cardId()).isEqualTo("100014");
        assertThat(bobAbyssal.attributes()).containsEntry(Attributes.LIFE, "4");
        ClientEntity bobCrypt = bobUpdate.entities().stream()
                .filter(e -> e.id().equals(uncontrolledCrypt.id()))
                .findFirst().orElseThrow();
        assertThat(bobCrypt.cardId()).isNull();

        // While UNCONTROLLED, allies have no usable actions (cannot bleed, cannot recruit themselves)
        ClientGameUpdate aliceMinionUpdate = serializer.project(t.game(), t.alice().id());
        ClientEntity aliceAbyssal = aliceMinionUpdate.entities().stream()
                .filter(e -> e.id().equals(abyssal.id()))
                .findFirst().orElseThrow();
        assertThat(aliceAbyssal.usableGameActions()).isEmpty();
        assertThat(t.defs().byId("100014").isUsable(t.game(), abyssalView, lasombra)).isFalse();

        // Transition MINION -> INFLUENCE fires INFLUENCE_PHASE_BEGIN_READY_ALLIES -> moves allies to READY
        t.game().queue().push(Events.switchPhase());
        drainQueue(t.game());
        assertThat(t.game().view().phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(abyssalView.region()).isEqualTo(Region.READY);
        assertThat(corpseView.region()).isEqualTo(Region.READY);
        assertThat(t.game().getView(akhenaten.id()).region()).isEqualTo(Region.READY);

        // Switch around back to MINION phase and verify allies bleed with their exact BLEED_AMOUNT (0 and 1)
        t.game().view().setPhase(Phase.MINION);
        drainQueue(t.game());
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        int bobPoolBefore = t.bob().pool();
        declareAndResolveBleed(t, abyssal.id());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);

        declareAndResolveBleed(t, akhenaten.id());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void immediateReadyAlliesEnterReadyDirectlyAndCanBleedImmediately() {
        Table t = createTable();
        String infernalDaiId = findVampireId(c -> c.get(Card.INFERNAL) != null
                && c.get(Disciplines.DAIMOINON) != null);
        String obtId = findVampireId(c -> c.get(Disciplines.OBTENEBRATION) != null);
        String oblId = findVampireId(c -> c.get(Disciplines.OBLIVION) != null);

        View daiVamp = addVampireInRegion(t.game(), t.alice(), infernalDaiId, Region.READY, 4);
        View obtVamp = addVampireInRegion(t.game(), t.alice(), obtId, Region.READY, 4);
        View oblVamp = addVampireInRegion(t.game(), t.alice(), oblId, Region.READY, 4);

        Entity infernalServitor = addCardToHand(t.game(), t.alice(), "100981", 0);
        Entity nocturn = addCardToHand(t.game(), t.alice(), "101293", 1);
        Entity spectralServitor = addCardToHand(t.game(), t.alice(), "102296", 2);

        recruitAlly(t, daiVamp, infernalServitor, "100981", null);
        recruitAlly(t, obtVamp, nocturn, "101293", null);
        recruitAlly(t, oblVamp, spectralServitor, "102296", null);

        assertThat(t.game().getView(infernalServitor.id()).region()).isEqualTo(Region.READY);
        assertThat(t.game().getView(nocturn.id()).region()).isEqualTo(Region.READY);
        assertThat(t.game().getView(spectralServitor.id()).region()).isEqualTo(Region.READY);

        // Infernal Servitor (3 bleed) can immediately bleed Bob during the same Minion phase
        int bobPoolBefore = t.bob().pool();
        declareAndResolveBleed(t, infernalServitor.id());
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
    }

    @Test
    void superiorDisciplineModesAndVariableXBloodCostWorkProperly() {
        Table t = createTable();
        String supNecId = findVampireId(c -> "SUPERIOR".equals(c.get(Disciplines.NECROMANCY)));
        String supAniId = findVampireId(c -> "SUPERIOR".equals(c.get(Disciplines.ANIMALISM)));
        String thnId = findVampireId(c -> c.get(Disciplines.THANATOSIS) != null);

        View necVamp = addVampireInRegion(t.game(), t.alice(), supNecId, Region.READY, 6);
        View aniVamp = addVampireInRegion(t.game(), t.alice(), supAniId, Region.READY, 4);
        View thnVamp = addVampireInRegion(t.game(), t.alice(), thnId, Region.READY, 5);

        Entity shambling = addCardToHand(t.game(), t.alice(), "101751", 0);
        Entity stray = addCardToHand(t.game(), t.alice(), "102065", 1);
        Entity corpse = addCardToHand(t.game(), t.alice(), "101563", 2);

        // Superior Shambling Hordes -> 4 life (instead of 3)
        recruitAlly(t, necVamp, shambling, "101751_2", null);
        View shamblingView = t.game().getView(shambling.id());
        assertThat(shamblingView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(shamblingView.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        // Superior Underbridge Stray -> 2 life, 1 strength (instead of 1 life, 0 strength)
        recruitAlly(t, aniVamp, stray, "102065_2", null);
        View strayView = t.game().getView(stray.id());
        assertThat(strayView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(strayView.optionalInteger(Attributes.STRENGTH, -1)).isEqualTo(1);

        // Variable X blood cost on Reanimated Corpse (X = 3)
        recruitAlly(t, thnVamp, corpse, "101563", 3);
        assertThat(thnVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        View corpseView = t.game().getView(corpse.id());
        assertThat(corpseView.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(corpseView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(corpseView.optionalInteger(Attributes.STRENGTH, -1)).isEqualTo(2);
        assertThat(corpseView.optionalInteger(Attributes.BLEED_AMOUNT, -1)).isEqualTo(2);
    }

    @Test
    void uniqueAllyContestsEvenWhileUncontrolledAndCannotActPreventsBleed() {
        Table t = createTable();
        String vampId = findVampireId(c -> true);
        String tremereId = findVampireId(c -> "Tremere".equals(c.get(Card.CLAN)));
        View aliceVamp = addVampireInRegion(t.game(), t.alice(), vampId, Region.READY, 4);
        View bobVamp = addVampireInRegion(t.game(), t.bob(), vampId, Region.READY, 4);

        // Bob has a unique Akhenaten in UNCONTROLLED
        Entity bobAkhenaten = addCardToRegion(t.game(), t.bob(), "100033", Region.UNCONTROLLED, 0);
        // Alice recruits a second unique Akhenaten -> both become CONTESTED
        Entity aliceAkhenaten = addCardToHand(t.game(), t.alice(), "100033", 0);
        recruitAlly(t, aliceVamp, aliceAkhenaten, "100033", null);
        assertThat(t.game().getView(bobAkhenaten.id()).isContested()).isTrue();
        assertThat(t.game().getView(aliceAkhenaten.id()).isContested()).isTrue();

        // Ponticulus (101419) has cannotAct -> ready copy has no BLEED action
        Entity ponticulus = addCardToRegion(t.game(), t.alice(), "101419", Region.READY, 0);
        View ponticulusView = t.game().getView(ponticulus.id());
        assertThat(ponticulusView.gameActions())
                .noneMatch(def -> StandardGameActions.BLEED.equals(def.id()));
        assertThat(bobVamp.region()).isEqualTo(Region.READY);
        assertThat(tremereId).isNotBlank();
    }

    @Test
    void inPlayAllyEnterCombatGainLifeUnlockHealAndBurnCleanupWork() {
        Table t = createTable();
        String anyVampId = findVampireId(c -> true);
        View bobVamp = addVampireInRegion(t.game(), t.bob(), anyVampId, Region.READY, 5);
        Entity bobAlly = addCardToRegion(t.game(), t.bob(), "100014", Region.READY, 0);
        t.game().getView(bobAlly.id()).set(Attributes.LIFE, 4);

        // High Top (100929): ready in play with intercept 1, enter combat with any minion (even Bob's ready ally!)
        Entity highTop = addCardToRegion(t.game(), t.alice(), "100929", Region.READY, 0);
        CardView highTopView = t.game().getView(highTop.id(), CardView.class);
        highTopView.set(Attributes.LIFE, 2); // damaged from 3 -> 2
        highTopView.set(Attributes.STRENGTH, 1);
        highTopView.set(Attributes.BLEED_AMOUNT, 0);
        highTopView.set(Attributes.INTERCEPT, 1);

        // Hand copy of High Top must NOT expose High Top's enter-combat action
        Entity highTopInHand = addCardToHand(t.game(), t.alice(), "100929", 0);
        View handView = t.game().getView(highTopInHand.id());
        assertThat(t.defs().byId("100929_2").isUsable(t.game(), handView, highTopView)).isFalse();
        assertThat(t.defs().byId("100929_2").isUsable(t.game(), highTopView, highTopView)).isTrue();

        // Enter combat targeting Bob's ready Ally (100014) succeeds
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100929_2").providerId(highTop.id()).subjectId(highTop.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobAlly.id().toString()).build());
        drainQueue(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedAction(t);
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(t.game().view().currentCombat().orElseThrow().defendingMinionId()).isEqualTo(bobAlly.id());

        // Clear combat to test War Ghoul (vampires only) and Rotting Behemoth (costs 1 life)
        UUID combatId = t.game().view().currentCombat().orElseThrow().id();
        t.game().removeEntity(combatId);
        t.game().view().clearCurrentCombat();
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().clearCurrentAction();
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        Entity warGhoul = addCardToRegion(t.game(), t.alice(), "102144", Region.READY, 0);
        View warGhoulView = t.game().getView(warGhoul.id());
        warGhoulView.set(Attributes.LIFE, 5);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102144_2").providerId(warGhoul.id()).subjectId(warGhoul.id()).build());
        var wgArgPrompt = (ArgumentPromptSpec.EntityChoiceSpec) ClientStateSerializer.create()
                .project(t.game(), t.alice().id())
                .prompts().argumentPrompt().spec();
        assertThat(wgArgPrompt.candidateIds()).containsExactly(bobVamp.id());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobVamp.id().toString()).build());
        drainQueue(t.game());
        t.game().view().currentGameAction().ifPresent(ga -> t.game().removeGameAction(ga));
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // Rotting Behemoth (102304) enter combat costs 1 life on success
        Entity behemoth = addCardToRegion(t.game(), t.alice(), "102304", Region.READY, 0);
        CardView behemothView = t.game().getView(behemoth.id(), CardView.class);
        behemothView.set(Attributes.LIFE, 6);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102304_3").providerId(behemoth.id()).subjectId(behemoth.id()).build());
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(bobVamp.id().toString()).build());
        drainQueue(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedAction(t);
        assertThat(behemothView.life()).isEqualTo(5);

        // Clean combat for Ananasi Gain Life & Unlock Heal tests
        t.game().view().currentCombat().ifPresent(c -> t.game().removeEntity(c.id()));
        t.game().view().clearCurrentCombat();
        t.game().view().currentAction().ifPresent(a -> t.game().removeEntity(a.id()));
        t.game().view().clearCurrentAction();
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        // Ananasi Vampirephile (100051) gain 1 life action
        Entity ananasi = addCardToRegion(t.game(), t.alice(), "100051", Region.READY, 0);
        CardView ananasiView = t.game().getView(ananasi.id(), CardView.class);
        ananasiView.set(Attributes.LIFE, 4);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100051_2").providerId(ananasi.id()).subjectId(ananasi.id()).build());
        drainQueue(t.game());
        passAllCancelPriority(t.game());
        drainQueue(t.game());
        resolveUnblockedAction(t);
        assertThat(ananasiView.life()).isEqualTo(5);

        // Transitioning out of Alice's DISCARD starts Bob's UNLOCK: Alice's High Top does NOT heal on opponent's unlock
        highTopView.registerTriggers();
        t.game().view().setPhase(Phase.DISCARD);
        drainQueue(t.game());
        t.game().queue().push(Events.switchPhase());
        drainQueue(t.game());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.bob().id());
        assertThat(highTopView.life()).isEqualTo(2);

        // Charles ends DISCARD -> Alice's UNLOCK begins: High Top heals 2 -> 3 (capped at starting life 3)
        t.game().view().setActivePlayer(t.charles().id());
        t.game().view().setPhase(Phase.DISCARD);
        drainQueue(t.game());
        t.game().queue().push(Events.switchPhase());
        drainQueue(t.game());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(highTopView.life()).isEqualTo(3);

        // Another Alice unlock cycle keeps High Top capped at 3
        t.game().view().setActivePlayer(t.charles().id());
        t.game().view().setPhase(Phase.DISCARD);
        drainQueue(t.game());
        t.game().queue().push(Events.switchPhase());
        drainQueue(t.game());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.alice().id());
        assertThat(highTopView.life()).isEqualTo(3);

        // Burning High Top clears transient attributes
        highTopView.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
        highTopView.burn(Region.ASH_HEAP);
        drainQueue(t.game());
        assertThat(highTopView.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(highTop.get(Attributes.LIFE)).isNull();
        assertThat(highTop.get(Attributes.STRENGTH)).isNull();
        assertThat(highTop.get(Attributes.BLEED_AMOUNT)).isNull();
        assertThat(highTop.get(Attributes.INTERCEPT)).isNull();
        assertThat(highTop.get(Attributes.EFFECT_LEVEL)).isNull();
    }
}
