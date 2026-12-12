package net.vekn.vtes.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CancelGameAction;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionLogView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Tests for human-readable game action metadata, argument descriptions,
 * discipline/mode indicators, and game log deduplication.
 */
class GameActionMetadataAndLogTest {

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

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        Entity entity = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        entity.set(Attributes.INDEX, Integer.toString(owner.hand().size()));
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    private static CardView spawnCardInRegion(Table t, PlayerView owner, String cardId, Region region) {
        Entity entity = EntityUtils.card(cardId, region, owner.id(), owner.id());
        entity.set(Attributes.BLOOD, "0");
        t.game().registerEntity(entity);
        t.game().reconcile();
        return t.game().getView(entity.id(), CardView.class);
    }

    @Test
    void dustUpModesHaveHumanReadableLabelsDisciplinesAndDescriptions() {
        Table t = createTable();
        // 201795 Durok is Anarch with ANI, CEL, pro (no pot), let's use 201820 Torque (Anarch, CEL, POT)
        // and test Dust Up static definitions + ClientStateSerializer projection
        Card dustUp = t.env().cards().byId("100597");
        List<GameActionDefinition> defs = dustUp.gameActions(t.game()).toList();
        assertThat(defs).hasSize(3);

        assertThat(defs.get(0).displayLabel()).isEqualTo("Dust Up [ani]");
        assertThat(defs.get(0).requiredDisciplines()).containsExactly("ani");
        assertThat(defs.get(0).effectLevel()).isEqualTo("inferior");
        assertThat(defs.get(0).description()).isEqualTo("Hand strike (+1, undodgeable)");

        assertThat(defs.get(1).displayLabel()).isEqualTo("Dust Up [cel]");
        assertThat(defs.get(1).requiredDisciplines()).containsExactly("cel");
        assertThat(defs.get(1).description()).isEqualTo("Dodge, +1 limited additional strike");

        assertThat(defs.get(2).displayLabel()).isEqualTo("Dust Up [pot]");
        assertThat(defs.get(2).requiredDisciplines()).containsExactly("pot");
        assertThat(defs.get(2).description()).isEqualTo("Hand strike (+2)");

        // Verify Blur and Arms of Ahriman static additional-strike descriptions
        List<GameActionDefinition> blurDefs = t.env().cards().byId("100227").gameActions(t.game()).toList();
        assertThat(blurDefs.get(0).description()).isEqualTo("+1 limited additional strike");
        assertThat(blurDefs.get(0).localizedDescription(t.game(), null).key())
                .isEqualTo("actionDesc.combat.limitedAdditionalStrike");
        assertThat(blurDefs.get(1).description()).isEqualTo("+2 limited additional strikes");
        assertThat(blurDefs.get(1).localizedDescription(t.game(), null).key())
                .isEqualTo("actionDesc.combat.limitedAdditionalStrikeMany");
        assertThat(blurDefs.get(1).localizedDescription(t.game(), null).params())
                .containsEntry("count", 2);

        List<GameActionDefinition> armsDefs = t.env().cards().byId("102275").gameActions(t.game()).toList();
        assertThat(armsDefs.get(1).description()).isEqualTo("Dodge, +1 limited additional strike");

        CardView torque = spawnMinion(t, t.alice(), "201820", 7); // Anarch with CEL, POT
        CardView opp = spawnMinion(t, t.bob(), "201800", 4);
        spawnHandCard(t, t.alice(), "100597");

        CombatView combat = CombatView.createStandalone(t.game(), torque.id(), opp.id());
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.setRange(CombatRange.CLOSE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

        ClientGameUpdate state = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientEntity torqueEntity = state.entities().stream()
                .filter(e -> e.id().equals(torque.id()))
                .findFirst()
                .orElseThrow();

        List<ClientChooseAction> dustUpChoices = torqueEntity.usableGameActions().stream()
                .filter(a -> a.actionId().startsWith("100597"))
                .toList();
        assertThat(dustUpChoices).extracting(ClientChooseAction::label)
                .containsExactlyInAnyOrder("Dust Up [cel]", "Dust Up [pot]");
        assertThat(dustUpChoices).extracting(ClientChooseAction::effectLevel)
                .containsOnly("inferior");

        ClientChooseAction celChoice = dustUpChoices.stream()
                .filter(c -> "Dust Up [cel]".equals(c.label()))
                .findFirst()
                .orElseThrow();
        assertThat(celChoice.description()).isEqualTo("Dodge, +1 limited additional strike");
        assertThat(celChoice.descriptionI18n()).isNotNull();
        assertThat(celChoice.descriptionI18n().parts())
                .extracting(ClientLocalizedText::key)
                .containsExactly("actionDesc.strike.dodge", "actionDesc.combat.limitedAdditionalStrike");

        ClientChooseAction potChoice = dustUpChoices.stream()
                .filter(c -> "Dust Up [pot]".equals(c.label()))
                .findFirst()
                .orElseThrow();
        assertThat(potChoice.description()).isEqualTo("Hand strike for 3");
        assertThat(potChoice.descriptionI18n()).isNotNull();
        assertThat(potChoice.descriptionI18n().key()).isEqualTo("actionDesc.strike.handStrikeFor");
        assertThat(potChoice.descriptionI18n().params()).containsEntry("amount", 3);

        // Extra strength dynamically updates evaluated total
        torque.set(Attributes.STRENGTH, 2);
        ClientGameUpdate boostedState = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientEntity boostedTorque = boostedState.entities().stream()
                .filter(e -> e.id().equals(torque.id()))
                .findFirst()
                .orElseThrow();
        ClientChooseAction boostedPot = boostedTorque.usableGameActions().stream()
                .filter(c -> "Dust Up [pot]".equals(c.label()))
                .findFirst()
                .orElseThrow();
        assertThat(boostedPot.description()).isEqualTo("Hand strike for 4");
        assertThat(boostedPot.descriptionI18n().params()).containsEntry("amount", 4);

        // Verify Dust Up [ani] dynamically shows evaluated total + undodgeable qualifier
        CardView durok = spawnMinion(t, t.alice(), "201795", 7); // Anarch with ANI
        CombatView aniCombat = CombatView.createStandalone(t.game(), durok.id(), opp.id());
        aniCombat.setStep(CombatStep.CHOOSE_STRIKES);
        aniCombat.setRange(CombatRange.CLOSE);
        aniCombat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        ClientLocalizedText aniI18n = defs.get(0).localizedDescription(t.game(), durok);
        assertThat(aniI18n.fallback()).isEqualTo("Hand strike for 2 (undodgeable)");
        assertThat(aniI18n.key()).isEqualTo("actionDesc.withQualifiers");
        assertThat(((ClientLocalizedText) aniI18n.params().get("base")).key())
                .isEqualTo("actionDesc.strike.handStrikeFor");
        assertThat(((ClientLocalizedText) aniI18n.params().get("base")).params())
                .containsEntry("amount", 2);
        assertThat(((ClientLocalizedText) aniI18n.params().get("qualifiers")).key())
                .isEqualTo("actionDesc.qualifier.undodgeable");
    }

    @Test
    void argumentPromptIncludesActionAndArgumentDescriptions() {
        Table t = createTable();
        CardView thomas = spawnMinion(t, t.alice(), "201819", 6);
        spawnMinion(t, t.bob(), "201799", 7); // titled target

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("201819:lock_titled")
                .subjectId(thomas.id())
                .providerId(thomas.id())
                .build());
        t.game().handleAllEvents();

        ClientGameUpdate state = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientArgumentPrompt prompt = state.prompts().argumentPrompt();
        assertThat(prompt).isNotNull();
        assertThat(prompt.actionName()).isEqualTo("Thomas Arturo: Lock a Titled Vampire (+1 Stealth, 1 Blood)");
        assertThat(prompt.actionDescription()).contains("Directed action").contains("+1 stealth");
        assertThat(prompt.argumentName()).isEqualTo(Attributes.TARGET_MINION);
        assertThat(prompt.argumentDescription()).isEqualTo("Choose a ready minion");
    }

    @Test
    void playingCardLogsDisciplineModeWithoutDuplicateBlockOrPayCostEntries() {
        Table t = createTable();
        CardView hellene = spawnMinion(t, t.alice(), "201799", 7); // DOM
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);
        blocker.set(Attributes.INTERCEPT, "1");
        CardView uncontrolled = EntityUtils.card("201800", Region.UNCONTROLLED, t.alice().id(), t.alice().id())
                .get(Attributes.CARD_ID) != null
                ? spawnCardInRegion(t, t.alice(), "201800", Region.UNCONTROLLED)
                : null;
        CardView govern = spawnHandCard(t, t.alice(), "100845"); // Govern the Unaligned [dom/DOM]

        // Play Govern at superior [DOM] (poolCost 0)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100845_2")
                .subjectId(hellene.id())
                .providerId(govern.id())
                .build());
        t.game().handleAllEvents();
        // Provide target (uncontrolled vampire) and pass cancel window
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(uncontrolled.id().toString())
                .build());
        t.game().handleAllEvents();
        UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
        UUID prioExt = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
        t.game().input().receive(prioExt, ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(prio)
                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                .subjectId(prio)
                .build());
        t.game().handleAllEvents();
        prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElse(null);
        if (prio != null && t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            prioExt = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(prioExt, ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .subjectId(prio)
                    .build());
            t.game().handleAllEvents();
        }

        // Verify Govern log entry records [DOM]
        List<ActionLogView> logs = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .toList();
        assertThat(logs).anySatisfy(l -> {
            assertThat(l.gameActionId()).isEqualTo("100845_2");
            assertThat(l.detail()).isPresent();
            assertThat(l.detail().orElseThrow()).contains("[DOM]");
            assertThat(l.detail().orElseThrow()).contains("target: uncontrolled vampire");
        });
        assertThat(logs).noneMatch(l -> "payCost".equals(l.gameActionId())
                || StandardGameActions.PAY_REMAINING_COST.equals(l.gameActionId()));

        // Pass action impulse so Bob can declare block, then Alice declares blocked, then Bob passes
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclareBlocked.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        long blockSucceededCount = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .filter(l -> "block_succeeded".equals(l.gameActionId()))
                .count();
        assertThat(blockSucceededCount).isEqualTo(1);
    }

    @Test
    void cancelDuringArgumentsRollsBackStateAndHidesUnrevealedCardFromOpponents() {
        Table t = createTable();
        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        CardView vampire = spawnMinion(t, t.alice(), "201800", 4);
        CardView bloodDoll = spawnHandCard(t, t.alice(), "100199"); // Blood Doll (Master)

        // Alice plays Blood Doll from hand -> enters GATHERING_ARGUMENTS (target vampire)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100199")
                .subjectId(t.alice().id())
                .providerId(bloodDoll.id())
                .build());
        t.game().handleAllEvents();

        assertThat(bloodDoll.region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(t.alice().masterActions()).isEqualTo(0);
        assertThat(t.game().view().currentGameAction()).isPresent();

        // Alice sees cancellable=true on her argument prompt
        ClientGameUpdate aliceState = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(aliceState.prompts().argumentPrompt()).isNotNull();
        assertThat(aliceState.prompts().argumentPrompt().cancellable()).isTrue();
        assertThat(aliceState.gameAction()).isNotNull();

        // Bob does NOT see the unrevealed card in AS_IS_PLAYED, pending gameAction, or actionLog,
        // and Alice's handCount still reflects 1 card in hand
        ClientGameUpdate bobState = ClientStateSerializer.create().project(t.game(), t.bob().id());
        assertThat(bobState.gameAction()).isNull();
        assertThat(bobState.actionLog()).isNullOrEmpty();
        assertThat(bobState.entities()).noneMatch(e -> e.id().equals(bloodDoll.id()));
        ClientPlayer aliceForBob = bobState.players().stream()
                .filter(p -> p.id().equals(t.alice().id()))
                .findFirst()
                .orElseThrow();
        assertThat(aliceForBob.handCount()).isEqualTo(1);

        // Opponent cannot cancel Alice's action
        assertThatThrownBy(() -> {
            t.game().input().receive(t.bobExt(), CancelGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.bob().id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Alice cancels during GATHERING_ARGUMENTS -> everything rolls back cleanly
        t.game().input().receive(t.aliceExt(), CancelGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .build());
        t.game().handleAllEvents();

        assertThat(bloodDoll.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().masterActions()).isEqualTo(1);
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(t.game().views().filter(ActionLogView.class::isInstance)).isEmpty();

        // Alice can play Blood Doll again and submit target; once in CANCEL_WINDOW, cancel is rejected
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100199")
                .subjectId(t.alice().id())
                .providerId(bloodDoll.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(vampire.id().toString())
                .build());
        t.game().handleAllEvents();

        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), CancelGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void actionReactionAndCarfaxAbbeyChoicesExposeExactDescriptions() {
        Table t = createTable();
        // Tier of Souls (101984): explicit descriptions for [ani] and [ANI]
        Card tierOfSouls = t.env().cards().byId("101984");
        List<GameActionDefinition> tierDefs = tierOfSouls.gameActions(t.game()).toList();
        assertThat(tierDefs).hasSize(2);
        assertThat(tierDefs.get(0).requiredDisciplines()).containsExactly("ani");
        assertThat(tierDefs.get(0).description()).contains("burns 1 blood or life").contains("gains 1 blood");
        assertThat(tierDefs.get(1).requiredDisciplines()).containsExactly("ANI");
        assertThat(tierDefs.get(1).description()).contains("+1 bleed");

        // Spirit's Touch (101850): explicit descriptions for [aus] and [AUS] (including maneuver carryover)
        Card spiritsTouch = t.env().cards().byId("101850");
        List<GameActionDefinition> spiritDefs = spiritsTouch.gameActions(t.game()).toList();
        assertThat(spiritDefs).hasSize(2);
        assertThat(spiritDefs.get(0).requiredDisciplines()).containsExactly("aus");
        assertThat(spiritDefs.get(0).description()).isEqualTo("+1 intercept");
        assertThat(spiritDefs.get(1).requiredDisciplines()).containsExactly("AUS");
        assertThat(spiritDefs.get(1).description()).contains("+1 intercept").contains("maneuver");

        // Carfax Abbey (100297): dynamic description changes when controller controls a ready Baron
        CardView anarch = spawnMinion(t, t.alice(), "201610", 2); // Rayne (Anarch, untitled)
        CardView carfax = spawnCardInRegion(t, t.alice(), "100297", Region.IN_PLAY);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        ClientGameUpdate withoutBaron = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientChooseAction carfaxNoBaron = withoutBaron.players().stream()
                .filter(p -> p.id().equals(t.alice().id()))
                .findFirst()
                .orElseThrow()
                .possibleGameActions().stream()
                .filter(c -> carfax.id().equals(c.providerId()))
                .findFirst()
                .orElseThrow();
        assertThat(carfaxNoBaron.description()).isEqualTo("Anarch gains 1 blood");
        assertThat(anarch.region()).isEqualTo(Region.READY);

        // Spawn Torque (201820: Anarch Baron) -> Carfax Abbey description reflects Baron mode
        spawnMinion(t, t.alice(), "201820", 7);
        t.game().reconcile();
        ClientGameUpdate withBaron = ClientStateSerializer.create().project(t.game(), t.alice().id());
        ClientChooseAction carfaxWithBaron = withBaron.players().stream()
                .filter(p -> p.id().equals(t.alice().id()))
                .findFirst()
                .orElseThrow()
                .possibleGameActions().stream()
                .filter(c -> carfax.id().equals(c.providerId()))
                .findFirst()
                .orElseThrow();
        assertThat(carfaxWithBaron.description()).isEqualTo("(Baron) Two Anarchs gain 1 blood each");
    }

    @Test
    void discardCardLogDisplaysDiscardedCardNameInsteadOfHandCard() {
        Table t = createTable();
        CardView bloodDoll = spawnCardInRegion(t, t.alice(), "100199", Region.HAND);
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setWindow(GameWindow.DISCARD_PHASE);
        t.alice().set(Attributes.DISCARD_ACTIONS, 1);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.DISCARD_CARD)
                .subjectId(t.alice().id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(bloodDoll.id().toString())
                .build());
        t.game().handleAllEvents();

        assertThat(bloodDoll.region()).isEqualTo(Region.ASH_HEAP);
        ActionLogView discardLog = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(ActionLogView.class::cast)
                .filter(log -> StandardGameActions.DISCARD_CARD.equals(log.gameActionId()))
                .findFirst()
                .orElseThrow();
        assertThat(discardLog.detail()).contains("target: Blood Doll");
        assertThat(discardLog.detail().orElse("")).doesNotContain("hand card");

        // Ongoing master/action exposes currentMasterLogId/currentActionLogId while active and clears when concluded
        CardView bloodDoll2 = spawnCardInRegion(t, t.alice(), "100199", Region.HAND);
        CardView aliceVamp = spawnMinion(t, t.alice(), "201610", 3);
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100199")
                .subjectId(t.alice().id())
                .providerId(bloodDoll2.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), net.vekn.vtes.messages.ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(aliceVamp.id().toString())
                .build());
        t.game().handleAllEvents();

        ClientGameUpdate duringMaster = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(duringMaster.game().attributes()).containsKey(Attributes.CURRENT_MASTER_LOG_ID);

        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            UUID prio = t.game().view().priorityPlayerId().orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY)
                    .subjectId(prio)
                    .build());
            t.game().handleAllEvents();
        }

        ClientGameUpdate afterMaster = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(afterMaster.game().attributes()).doesNotContainKey(Attributes.CURRENT_MASTER_LOG_ID);
    }
}
