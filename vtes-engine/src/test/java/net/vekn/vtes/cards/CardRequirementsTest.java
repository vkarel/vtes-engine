package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CardRequirementsTest {

    private Game game;
    private GameView gameView;
    private PlayerView player1;
    private PlayerView player2;
    private MinionView caineVampire;
    private MinionView camarillaPrince;
    private View imbuedView;
    private View allyView;

    @BeforeEach
    void setUp() {
        Card caineCard = CardBuilder.create("v_caine")
                .name("Aríete (G6)")
                .type("Vampire")
                .clan("Tzimisce")
                .capacity(8)
                .group(6)
                .sect(Sect.SABBAT)
                .title(Title.BISHOP)
                .path("Caine")
                .disciplines("ANI CEL PRO tha")
                .build();

        Card princeCard = CardBuilder.create("v_prince")
                .name("Anneke (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .disciplines("dom AUS CEL PRE")
                .build();

        Card imbuedCard = CardBuilder.create("i_martyr")
                .name("Anna Suljic")
                .type("Imbued")
                .clan("Martyr")
                .capacity(6)
                .group(4)
                .disciplines("mar red viz")
                .build();

        Card allyCard = CardBuilder.create("a_carlton")
                .name("Carlton Van Wyk")
                .type("Ally")
                .poolCost(2)
                .build();

        Cards repo = new CardsRepository(Map.of(
                caineCard.id(), caineCard,
                princeCard.id(), princeCard,
                imbuedCard.id(), imbuedCard,
                allyCard.id(), allyCard));
        Environment env = Environment.builder()
                .cards(repo)
                .views(Views.instance())
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        UUID v1Id = UUID.randomUUID();
        Entity v1 = Entity.builder()
                .id(v1Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "v_caine")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.LOCKED, "false")
                .attribute("blackHand", "true")
                .attribute("infernal", "true")
                .build();

        UUID v2Id = UUID.randomUUID();
        Entity v2 = Entity.builder()
                .id(v2Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "v_prince")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "4")
                .attribute(Attributes.LOCKED, "true")
                .attribute("seraph", "true")
                .attribute("redList", "true")
                .attribute("sterile", "true")
                .build();

        UUID imbId = UUID.randomUUID();
        Entity imb = Entity.builder()
                .id(imbId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id().toString())
                .attribute(Attributes.CONTROLLER, p2.id().toString())
                .attribute(Attributes.CARD_ID, "i_martyr")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute("conviction", "2")
                .attribute(Attributes.LOCKED, "false")
                .build();

        UUID allyId = UUID.randomUUID();
        Entity ally = Entity.builder()
                .id(allyId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id().toString())
                .attribute(Attributes.CONTROLLER, p2.id().toString())
                .attribute(Attributes.CARD_ID, "a_carlton")
                .attribute(Card.TYPE, "Ally")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "1")
                .attribute(Attributes.LOCKED, "false")
                .build();

        game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(v1)
                .entity(v2)
                .entity(imb)
                .entity(ally)
                .build();

        game.queue().push(Events.gameInit());
        game.handleEvent();

        gameView = game.getView(gameId, GameView.class);
        player1 = game.getView(p1.id(), PlayerView.class);
        player2 = game.getView(p2.id(), PlayerView.class);
        player1.set(Attributes.POOL, 12);
        player2.set(Attributes.POOL, 3);
        caineVampire = game.getView(v1Id, MinionView.class);
        camarillaPrince = game.getView(v2Id, MinionView.class);
        imbuedView = game.getView(imbId);
        allyView = game.getView(allyId);
    }

    @Test
    void shouldCheckCombinatorsAndEntityTypes() {
        assertThat(CardRequirements.allOf(CardRequirements.isVampire(), CardRequirements.hasSect(Sect.SABBAT))
                .test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.allOf(CardRequirements.isVampire(), CardRequirements.hasSect(Sect.CAMARILLA))
                .test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.anyOf(CardRequirements.isImbued(), CardRequirements.isAlly())
                .test(game, allyView)).isTrue();
        assertThat(CardRequirements.anyOf(CardRequirements.isImbued(), CardRequirements.isAlly())
                .test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.not(CardRequirements.isRedList()).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.not(CardRequirements.isRedList()).test(game, camarillaPrince)).isFalse();

        assertThat(CardRequirements.isPlayer().test(game, player1)).isTrue();
        assertThat(CardRequirements.isPlayer().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.isPlayer().test(game, null)).isFalse();

        assertThat(CardRequirements.isMinion().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isMinion().test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.isMinion().test(game, allyView)).isTrue();
        assertThat(CardRequirements.isMinion().test(game, player1)).isFalse();

        assertThat(CardRequirements.isCrypt().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isCrypt().test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.isCrypt().test(game, allyView)).isFalse();

        assertThat(CardRequirements.isVampire().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isVampire().test(game, imbuedView)).isFalse();
        assertThat(CardRequirements.isImbued().test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.isImbued().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.isAlly().test(game, allyView)).isTrue();
        assertThat(CardRequirements.isAlly().test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.isAlly().test(game, caineVampire)).isFalse();
    }

    @Test
    void shouldCheckControlsMinionMatching() {
        assertThat(CardRequirements.controlsMinionMatching(CardRequirements.hasClan(Clan.TOREADOR))
                .test(game, player1)).isTrue();
        assertThat(CardRequirements.controlsMinionMatching(CardRequirements.hasClan(Clan.TOREADOR))
                .test(game, player2)).isFalse();
        assertThat(CardRequirements.controlsMinionMatching(CardRequirements.hasClan(Clan.TOREADOR))
                .test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.controlsMinionsMatching(2,
                        CardRequirements.allOf(CardRequirements.isReady(), CardRequirements.isVampire()))
                .test(game, player1)).isTrue();
        assertThat(CardRequirements.controlsMinionsMatching(3,
                        CardRequirements.allOf(CardRequirements.isReady(), CardRequirements.isVampire()))
                .test(game, player1)).isFalse();
        assertThat(CardRequirements.controlsMinionsMatching(0, CardRequirements.hasClan(Clan.CAITIFF))
                .test(game, player1)).isTrue();
    }

    @Test
    void shouldCheckDisciplinesClanPathSectTitleAndCapacity() {
        assertThat(CardRequirements.hasDiscipline("ani").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasDiscipline(Disciplines.BLOOD_SORCERY).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("ANI").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("tha").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasAnyDiscipline("obf", "pro").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAnySuperiorDiscipline("obf", "PRO").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAnySuperiorDiscipline("obf", "tha").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasAllDisciplines("ani", "CEL", "tha").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAllDisciplines("ani", "dom").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasAllSuperiorDisciplines("ANI", "CEL").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAllSuperiorDisciplines("ANI", "tha").test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.hasClan(Clan.TZIMISCE).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAnyClan(Clan.GANGREL, Clan.TZIMISCE).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasNotClan(Clan.CAITIFF).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasNotClan(Clan.TZIMISCE).test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.hasPath("Caine").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasPath("Caine").test(game, camarillaPrince)).isFalse();
        assertThat(CardRequirements.hasAnyPath("Cathari", "Caine").test(game, caineVampire)).isTrue();

        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAnySect(Sect.ANARCH, Sect.SABBAT).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasNotSect(Sect.CAMARILLA).test(game, caineVampire)).isTrue();

        assertThat(CardRequirements.hasTitle(Title.BISHOP).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasAnyTitle(Title.PRINCE, Title.BISHOP).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isTitled().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isNonTitled().test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.isNonTitled().test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.hasMinCapacity(8).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasMinCapacity(9).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasMaxCapacity(8).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasMaxCapacity(7).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasMaxCapacity(5).test(game, allyView)).isFalse();
    }

    @Test
    void shouldCheckTraitsPhasesStatesAndCosts() {
        assertThat(CardRequirements.isBlackHand().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isInfernal().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isSeraph().test(game, camarillaPrince)).isTrue();
        assertThat(CardRequirements.isRedList().test(game, camarillaPrince)).isTrue();
        assertThat(CardRequirements.isNonSterile().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isNonSterile().test(game, camarillaPrince)).isFalse();

        gameView.setPhase(Phase.MINION);
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        assertThat(CardRequirements.inPhase(Phase.MINION).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.inAnyPhase(Phase.MASTER, Phase.MINION).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.inPhase(Phase.MASTER).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.inWindow(GameWindow.MINION_PHASE_ACTION).test(game, caineVampire)).isTrue();

        assertThat(CardRequirements.inRegion(Region.READY).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isReady().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isReadyAndUnlocked().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isUnlocked().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isLocked().test(game, camarillaPrince)).isTrue();
        assertThat(CardRequirements.isReadyAndUnlocked().test(game, camarillaPrince)).isFalse();

        caineVampire.set(Attributes.REGION, Region.TORPOR);
        assertThat(CardRequirements.isInTorpor().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isReady().test(game, caineVampire)).isFalse();
        caineVampire.set(Attributes.CONTESTED, true);
        assertThat(CardRequirements.isInTorpor().test(game, caineVampire)).isFalse();

        caineVampire.set(Attributes.REGION, Region.READY);
        caineVampire.set(Attributes.CONTESTED, false);

        assertThat(CardRequirements.canPayBlood(5).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.canPayBlood(6).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.canPayPool(10).test(game, player1)).isTrue();
        assertThat(CardRequirements.canPayPool(10).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.canPayPool(5).test(game, player2)).isFalse();
        assertThat(CardRequirements.canPayConviction(2).test(game, imbuedView)).isTrue();
        assertThat(CardRequirements.canPayConviction(3).test(game, imbuedView)).isFalse();
    }

    @Test
    void shouldSupportPathAndGameActionDefinitionAssignableUsableChaining() {
        game.view().setActivePlayer(player1.id());
        game.view().setPhase(Phase.MINION);

        GameActionDefinition defaultDef = GameActionDefinitionBuilder.create("ga_default").name("Default").build();
        assertThat(defaultDef.isAssignable(game, caineVampire)).isTrue();
        assertThat(defaultDef.isUsable(game, caineVampire)).isTrue();

        Card chainedCard = CardBuilder.create("c_chained")
                .name("Chained")
                .path("Cathari")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(CardRequirements.isVampire())
                        .assignable(v -> "Tzimisce".equals(v.value(Attributes.CLAN).value()))
                        .usable(CardRequirements.isReady())
                        .usable(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 5))
                .build();

        assertThat(chainedCard.get(Card.PATH)).isEqualTo("Cathari");
        assertThat(chainedCard.definedGameActions()).hasSize(1);
        GameActionDefinition def = chainedCard.definedGameActions().getFirst();
        assertThat(def.id()).isEqualTo("c_chained");
        assertThat(def.name()).isEqualTo("Chained");
        assertThat(def.isAssignable(game, caineVampire)).isTrue();
        assertThat(def.isAssignable(game, camarillaPrince)).isFalse();
        assertThat(def.isUsable(game, caineVampire)).isTrue();
        assertThat(def.isUsable(game, camarillaPrince)).isFalse();
    }

    @Test
    void shouldCheckCurrentActionTypeOtherPlayerAndPriority() {
        assertThat(CardRequirements.currentActionType(GameActionType.MASTER).test(game, player1)).isFalse();
        assertThat(CardRequirements.currentActionType(GameActionType.MASTER).test(null, player1)).isFalse();
        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, player2)).isFalse();
        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, null)).isFalse();
        assertThat(CardRequirements.hasPriority().test(game, player2)).isFalse();
        assertThat(CardRequirements.hasPriority().test(game, null)).isFalse();

        player1.set(Attributes.PREY, player2.id());
        player1.set(Attributes.PREDATOR, player2.id());
        gameView.setActivePlayer(player1.id());
        gameView.setPhase(Phase.MASTER);
        GameActionView masterAction = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player1.id())
                .actionId("101893")
                .build());

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(player2.id());

        assertThat(CardRequirements.currentActionType(GameActionType.MASTER).test(game, player1)).isTrue();
        assertThat(CardRequirements.currentActionType(GameActionType.ACTION).test(game, player1)).isFalse();

        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, player1)).isFalse();
        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, player2)).isTrue();
        assertThat(CardRequirements.currentActionByOtherPlayer().test(game, allyView)).isTrue();

        assertThat(CardRequirements.hasPriority().test(game, player1)).isFalse();
        assertThat(CardRequirements.hasPriority().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasPriority().test(game, player2)).isTrue();
        assertThat(CardRequirements.hasPriority().test(game, allyView)).isTrue();

        masterAction.cancel();
        assertThat(CardRequirements.currentActionType(GameActionType.MASTER).test(game, player1)).isFalse();
    }

    @Test
    void shouldCheckActivePlayerAndMasterActions() {
        assertThat(CardRequirements.isActivePlayer().test(null, player1)).isFalse();
        assertThat(CardRequirements.isActivePlayer().test(game, null)).isFalse();
        assertThat(CardRequirements.hasMasterAction().test(null, player1)).isFalse();
        assertThat(CardRequirements.hasMasterAction().test(game, null)).isFalse();

        gameView.setActivePlayer(player1.id());
        assertThat(CardRequirements.isActivePlayer().test(game, player1)).isTrue();
        assertThat(CardRequirements.isActivePlayer().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.isActivePlayer().test(game, player2)).isFalse();
        assertThat(CardRequirements.isActivePlayer().test(game, allyView)).isFalse();

        player1.set(Attributes.MASTER_ACTIONS, 1);
        player2.set(Attributes.MASTER_ACTIONS, 0);
        assertThat(CardRequirements.hasMasterAction().test(game, player1)).isTrue();
        assertThat(CardRequirements.hasMasterAction().test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasMasterAction().test(game, player2)).isFalse();
        assertThat(CardRequirements.hasMasterAction().test(game, allyView)).isFalse();
        assertThat(CardRequirements.hasMasterActions(2).test(game, player1)).isFalse();

        player1.set(Attributes.MASTER_ACTIONS, 2);
        assertThat(CardRequirements.hasMasterActions(2).test(game, player1)).isTrue();
    }

    @Test
    void shouldCheckHasCardsInLibrary() {
        assertThat(CardRequirements.hasCardsInLibrary().test(game, null)).isFalse();
        assertThat(CardRequirements.hasCardsInLibrary().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasCardsInLibrary().test(game, player1)).isFalse();

        Entity libraryCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, player1.id())
                .attribute(Attributes.CONTROLLER, player1.id())
                .attribute(Attributes.CARD_ID, "v_caine")
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, 0)
                .build();
        game.registerEntity(libraryCard);
        player1.reconcile();

        assertThat(CardRequirements.hasCardsInLibrary().test(game, player1)).isTrue();
        assertThat(CardRequirements.hasCardsInLibrary().test(game, player2)).isFalse();
    }

    @Test
    void shouldCheckActionContextRolesImpulseBlockStealthAndInterceptRequirements() {
        assertThat(CardRequirements.hasActiveAction().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.inActionState(ActionState.SELECT_BLOCKERS).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.isBleedAction().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.isDirectedAction().test(game, player2)).isFalse();
        assertThat(CardRequirements.isDirectedAtController().test(game, player2)).isFalse();
        assertThat(CardRequirements.hasImpulse().test(game, player1)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(game, allyView)).isFalse();
        assertThat(CardRequirements.canGainStealth().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.canGainIntercept().test(game, allyView)).isFalse();

        ActionDefinition bleedActionDef = ActionDefinition.builder("req_bleed").bleed().build();
        ActionEffectDefinition modEffectDef = ActionEffectDefinition.modifier("req_mod")
                .evenIfNotNeeded()
                .delta(Attributes.STEALTH, 1, "+1 stealth")
                .build();
        ActionEffectDefinition reactEffectDef = ActionEffectDefinition.reaction("req_react")
                .evenIfNotNeeded()
                .delta(Attributes.INTERCEPT, 1, "+1 intercept")
                .build();
        ActionEffectDefinition forbidEffectDef = ActionEffectDefinition.modifier("req_forbid")
                .forbidsBlock((g, a, e, m) -> m.id().equals(imbuedView.id()))
                .build();

        GameActionDefinition bleedAction = GameActionDefinitionBuilder.create("req_bleed")
                .action(bleedActionDef)
                .build();
        GameActionDefinition modDef = GameActionDefinitionBuilder.create("req_mod")
                .modifier(modEffectDef)
                .cardId("880001")
                .build();
        GameActionDefinition reactDef = GameActionDefinitionBuilder.create("req_react")
                .reaction(reactEffectDef)
                .cardId("880002")
                .build();
        GameActionDefinition forbidDef = GameActionDefinitionBuilder.create("req_forbid")
                .modifier(forbidEffectDef)
                .cardId("880003")
                .build();

        Environment customEnv = Environment.builder()
                .cards(new CardsRepository(Map.of(
                        caineVampire.card().id(), caineVampire.card(),
                        camarillaPrince.card().id(), camarillaPrince.card(),
                        imbuedView.card().id(), imbuedView.card(),
                        allyView.card().id(), allyView.card(),
                        "880001", CardBuilder.create("880001").name("Req Mod").type("Action Modifier").build(),
                        "880002", CardBuilder.create("880002").name("Req React").type("Reaction").build(),
                        "880003", CardBuilder.create("880003").name("Req Forbid").type("Action Modifier").build())))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(
                        List.of(bleedAction, modDef, reactDef, forbidDef)))
                .actionDefinitions(new ActionDefinitionsRepository(List.of(bleedActionDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(
                        List.of(modEffectDef, reactEffectDef, forbidEffectDef)))
                .build();

        Game g = new Game.Builder()
                .environment(customEnv)
                .id(game.id())
                .entities(game.entities())
                .build();
        g.reconcile();
        GameView gv = g.view();
        gv.setActivePlayer(player1.id());
        gv.setPhase(Phase.MINION);
        gv.setWindow(GameWindow.ACTION_DECLARATION);

        ActionView action = ActionView.builder(g)
                .actionDefinitionId("req_bleed")
                .actingMinionId(caineVampire.id())
                .actingPlayerId(player1.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(player2.id()))
                .argument(Attributes.TARGET_PLAYER, player2.id())
                .build();
        gv.set(Attributes.CURRENT_ACTION, action.id());
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, player2.id());
        action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        action.set(Attributes.IMPULSE_PLAYER, player1.id());

        assertThat(CardRequirements.hasActiveAction().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.inActionState(ActionState.SELECT_BLOCKERS).test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.isBleedAction().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.isHuntAction().test(g, caineVampire)).isFalse();
        assertThat(CardRequirements.isPoliticalAction().test(g, caineVampire)).isFalse();
        assertThat(CardRequirements.isRescueAction().test(g, caineVampire)).isFalse();
        assertThat(CardRequirements.isDiablerieAction().test(g, caineVampire)).isFalse();
        assertThat(CardRequirements.isDirectedAction().test(g, player2)).isTrue();
        assertThat(CardRequirements.isUndirectedAction().test(g, player2)).isFalse();
        assertThat(CardRequirements.isDirectedAtController().test(g, player2)).isTrue();
        assertThat(CardRequirements.isDirectedAtController().test(g, allyView)).isTrue();
        assertThat(CardRequirements.isDirectedAtController().test(g, player1)).isFalse();
        assertThat(CardRequirements.isActingMinion().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.isActingMinion().test(g, allyView)).isFalse();
        assertThat(CardRequirements.hasNoBlockingMinion().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.hasBlockingMinion().test(g, caineVampire)).isFalse();
        assertThat(CardRequirements.isCurrentBlockingPlayer().test(g, allyView)).isTrue();
        assertThat(CardRequirements.hasImpulse().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.hasImpulse().test(g, allyView)).isFalse();

        // Modifier baseline usability: usable for acting minion with impulse, not for opponent
        assertThat(modDef.isUsable(g, caineVampire)).isTrue();
        assertThat(modDef.isUsable(g, camarillaPrince)).isFalse();
        assertThat(reactDef.isUsable(g, allyView)).isFalse();

        // Forbid imbuedView from blocking via attached ActionEffectView
        ActionEffectView.builder(g)
                .actionId(action.id())
                .actionEffectDefinitionId("req_forbid")
                .cardId("880003")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(caineVampire.id())
                .index(action.nextEffectSequence())
                .build();
        ActionEffectView.builder(g)
                .actionId(action.id())
                .actionEffectDefinitionId("req_mod")
                .cardId("880001")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(caineVampire.id())
                .index(action.nextEffectSequence())
                .build();
        assertThat(CardRequirements.notPlayedModifierInAction("880001").test(g, caineVampire)).isFalse();
        assertThat(modDef.isUsable(g, caineVampire)).isFalse(); // once-per-action card limit enforced

        // Hand impulse to blocking player (player2): allyView can block, imbuedView cannot (forbidden), locked cannot
        action.passImpulse(player1.id());
        assertThat(CardRequirements.hasImpulse().test(g, allyView)).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(g, allyView)).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(g, imbuedView)).isFalse();
        assertThat(CardRequirements.canDeclareBlock().test(g, camarillaPrince)).isFalse();
        assertThat(reactDef.isUsable(g, allyView)).isTrue();
        assertThat(reactDef.isUsable(g, caineVampire)).isFalse();

        // Declare block with allyView -> stealth (1) > intercept (0), so ally gains impulse
        action.declareBlock(player2.id(), allyView.id());
        assertThat(CardRequirements.isBlockingMinion().test(g, allyView)).isTrue();
        assertThat(CardRequirements.hasBlockingMinion().test(g, caineVampire)).isTrue();
        assertThat(CardRequirements.canGainIntercept().test(g, allyView)).isTrue();
        assertThat(CardRequirements.canGainStealth().test(g, caineVampire)).isFalse();

        // Ally plays reaction granting +1 intercept -> now intercept (1) >= stealth (1)
        ActionEffectView.builder(g)
                .actionId(action.id())
                .actionEffectDefinitionId("req_react")
                .cardId("880002")
                .effectKind(GameActionType.REACTION)
                .subjectId(allyView.id())
                .blockAttempt(action.blockAttempt())
                .index(action.nextEffectSequence())
                .build();
        assertThat(CardRequirements.notPlayedReactionInAction("880002").test(g, allyView)).isFalse();
        assertThat(CardRequirements.notPlayedReactionInAction("880002").test(g, imbuedView)).isTrue();
        assertThat(reactDef.isUsable(g, allyView)).isFalse();
        assertThat(CardRequirements.canGainIntercept().test(g, allyView)).isFalse();

        // Ally passes impulse to Alice: now Alice holds impulse and intercept >= stealth -> canGainStealth is true
        action.passImpulse(player2.id());
        assertThat(CardRequirements.canGainStealth().test(g, caineVampire)).isTrue();

        // While CANCEL_WINDOW or open GAME_ACTION is active, hasImpulse must return false
        gv.setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(CardRequirements.hasImpulse().test(g, caineVampire)).isFalse();
        gv.setWindow(GameWindow.ACTION_DECLARATION);

        // Directed target via TARGET_MINION (instead of TARGET_PLAYER) also matches isDirectedAtController
        action.set(Attributes.TARGET_PLAYER, (String) null);
        action.set(Attributes.TARGET_MINION, allyView.id());
        assertThat(CardRequirements.isDirectedAtController().test(g, player2)).isTrue();
    }

    @Test
    void shouldCheckWakeCrossTableBlockGrantInterceptAndUnlockValidators() {
        Card annekeCard = CardBuilder.create("200106")
                .name("Anneke (G1)")
                .type("Vampire")
                .clan("Toreador")
                .capacity(10)
                .group(1)
                .sect(Sect.CAMARILLA)
                .title(Title.JUSTICAR)
                .disciplines("dom AUS CEL PRE")
                .allowsCrossTableBlock((g, action, minion) ->
                        !minion.optionalId(Attributes.CONTROLLER).map(action.actingPlayerId()::equals).orElse(true)
                                && CardRequirements.isVampire().test(g, action.actingMinion()))
                .build();
        Card normalThirdCard = CardBuilder.create("v_normal3")
                .name("Normal Third")
                .type("Vampire")
                .clan("Nosferatu")
                .capacity(4)
                .disciplines("obf")
                .build();

        ActionDefinition bleedActionDef = ActionDefinition.builder("mp_bleed").bleed().build();
        ActionEffectDefinition wakeDef = ActionEffectDefinition.reaction("mp_wake")
                .wakesSubject()
                .build();
        ActionEffectDefinition interceptDef = ActionEffectDefinition.reaction("mp_intercept")
                .delta(Attributes.INTERCEPT, 1, "+1 intercept")
                .build();

        Environment mpEnv = Environment.builder()
                .cards(new CardsRepository(Map.of(
                        caineVampire.card().id(), caineVampire.card(),
                        camarillaPrince.card().id(), camarillaPrince.card(),
                        imbuedView.card().id(), imbuedView.card(),
                        allyView.card().id(), allyView.card(),
                        annekeCard.id(), annekeCard,
                        normalThirdCard.id(), normalThirdCard)))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        GameActionDefinitionBuilder.create("mp_bleed").action(bleedActionDef).build(),
                        GameActionDefinitionBuilder.create("mp_wake").reaction(wakeDef).build(),
                        GameActionDefinitionBuilder.create("mp_intercept").reaction(interceptDef).build())))
                .actionDefinitions(new ActionDefinitionsRepository(List.of(bleedActionDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(wakeDef, interceptDef)))
                .build();

        Entity p3Entity = EntityUtils.player("Charles", game.id());
        Entity p3AnnekeUnlockedE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p3Entity.id())
                .attribute(Attributes.CONTROLLER, p3Entity.id())
                .attribute(Attributes.CARD_ID, "200106")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .attribute(Attributes.LOCKED, false)
                .build();
        Entity p3NormalLockedE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p3Entity.id())
                .attribute(Attributes.CONTROLLER, p3Entity.id())
                .attribute(Attributes.CARD_ID, "v_normal3")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 4)
                .attribute(Attributes.LOCKED, true)
                .build();

        List<Entity> allEntities = new java.util.ArrayList<>(game.entities().stream().toList());
        allEntities.add(p3Entity);
        allEntities.add(p3AnnekeUnlockedE);
        allEntities.add(p3NormalLockedE);

        Game g = new Game.Builder()
                .environment(mpEnv)
                .id(game.id())
                .entities(allEntities)
                .build();
        g.reconcile();
        g.view().setActivePlayer(player1.id());
        g.view().setPhase(Phase.MINION);
        g.view().setWindow(GameWindow.ACTION_DECLARATION);

        View actor = g.getView(caineVampire.id());
        View bobUnlocked = g.getView(allyView.id());
        View bobLocked = g.getView(imbuedView.id());
        bobLocked.set(Attributes.LOCKED, true);
        View charlesAnneke = g.getView(p3AnnekeUnlockedE.id());
        View charlesNormalLocked = g.getView(p3NormalLockedE.id());

        ActionView action = ActionView.builder(g)
                .actionDefinitionId("mp_bleed")
                .actingMinionId(actor.id())
                .actingPlayerId(player1.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(player2.id()))
                .argument(Attributes.TARGET_PLAYER, player2.id())
                .build();
        g.view().set(Attributes.CURRENT_ACTION, action.id());
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, player2.id());
        action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        action.set(Attributes.IMPULSE_PLAYER, player1.id());

        // isActingPlayer, isReadyToReact, isAwakeForCurrentAction
        assertThat(CardRequirements.isActingPlayer().test(g, actor)).isTrue();
        assertThat(CardRequirements.isActingPlayer().test(g, player1)).isTrue();
        assertThat(CardRequirements.isActingPlayer().test(g, bobUnlocked)).isFalse();

        assertThat(CardRequirements.isReadyToReact().test(g, bobUnlocked)).isTrue();
        assertThat(CardRequirements.isReadyToReact().test(g, bobLocked)).isFalse();
        assertThat(CardRequirements.isAwakeForCurrentAction().test(g, bobLocked)).isFalse();

        // Tier 1: normal blocker Bob passes -> holds impulse; Charles cannot declare block or cross-table block in Tier 1
        action.passImpulse(player1.id());
        assertThat(CardRequirements.canDeclareBlock().test(g, bobUnlocked)).isTrue();
        assertThat(StandardGameActions.canMinionAttemptUnlockBlock(g, bobLocked)).isTrue();
        assertThat(StandardGameActions.canMinionAttemptUnlockBlock(g, bobUnlocked)).isFalse(); // not locked
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, bobUnlocked)).isFalse();
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, charlesAnneke)).isFalse();

        // Wake bobLocked via attached wake effect -> becomes readyToReact and eligible for canDeclareBlock in Tier 1
        ActionEffectView.builder(g)
                .actionId(action.id())
                .actionEffectDefinitionId("mp_wake")
                .effectKind(GameActionType.REACTION)
                .subjectId(bobLocked.id())
                .effectPlayerId(player2.id())
                .index(action.nextEffectSequence())
                .build();
        assertThat(CardRequirements.isAwakeForCurrentAction().test(g, bobLocked)).isTrue();
        assertThat(CardRequirements.isReadyToReact().test(g, bobLocked)).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(g, bobLocked)).isTrue();

        // Enter BLOCK_ATTEMPT with bobUnlocked -> test canGrantIntercept, blockingMinionControlledByController, and target validators
        action.declareBlock(player2.id(), bobUnlocked.id());
        action.set(Attributes.STEALTH, 1);
        assertThat(CardRequirements.canGrantIntercept().test(g, bobLocked)).isTrue();
        assertThat(CardRequirements.canGrantIntercept().test(g, charlesNormalLocked)).isFalse(); // Charles lacks impulse
        assertThat(CardRequirements.blockingMinionControlledByController().test(g, bobLocked)).isTrue();
        assertThat(CardRequirements.blockingMinionControlledByController().test(g, charlesAnneke)).isFalse();

        GameActionView bobReactGa = GameActionView.builder(g)
                .ownerId(player2.id())
                .controllerId(player2.id())
                .gameActionId("mp_intercept")
                .attribute(Attributes.SUBJECT, bobLocked.id())
                .build();
        GameActionView charlesReactGa = GameActionView.builder(g)
                .ownerId(p3Entity.id())
                .controllerId(p3Entity.id())
                .gameActionId("mp_intercept")
                .attribute(Attributes.SUBJECT, charlesNormalLocked.id())
                .build();
        assertThat(StandardGameActions.blockingMinionTargetValidator(true)
                .test(bobReactGa, bobUnlocked.id().toString())).isTrue();
        assertThat(StandardGameActions.blockingMinionTargetValidator(true)
                .test(charlesReactGa, bobUnlocked.id().toString())).isFalse();
        assertThat(StandardGameActions.blockingMinionTargetValidator(false)
                .test(charlesReactGa, bobUnlocked.id().toString())).isTrue();
        assertThat(StandardGameActions.blockingMinionTargetValidator(false)
                .test(charlesReactGa, actor.id().toString())).isFalse();
        g.view().set(Attributes.GAME_ACTION, (UUID) null);

        // Hand impulse to Charles during BLOCK_ATTEMPT -> non-involved player may grant intercept
        action.set(Attributes.IMPULSE_PLAYER, player1.id());
        action.passImpulse(player1.id()); // -> Charles
        assertThat(CardRequirements.canGrantIntercept().test(g, charlesAnneke)).isTrue();
        assertThat(CardRequirements.canGrantIntercept().test(g, actor)).isFalse();

        // Charles passes -> Bob holds impulse with stealth > intercept and ceases block -> returns impulse to Alice; Alice passes -> Bob declines -> Tier-2 cross-table opens (Charles remains, Bob declined)
        action.passImpulse(p3Entity.id());
        assertThat(action.impulsePlayerId()).contains(player2.id());
        action.ceaseBlock(player2.id());
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.impulsePlayerId()).contains(player1.id());
        action.passImpulse(player1.id());
        assertThat(action.impulsePlayerId()).contains(player2.id());
        action.declineBlocks(player2.id());
        assertThat(action.isCrossTableBlockWindowOpen()).isTrue();
        assertThat(action.hasDeclinedBlocks(player2.id())).isTrue();

        // Advance impulse in Tier 2: Alice -> Bob -> Charles
        action.passImpulse(player1.id());
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, bobUnlocked)).isFalse(); // Bob is normal & declined
        action.passImpulse(player2.id());
        assertThat(action.impulsePlayerId()).contains(p3Entity.id());

        // Charles holds impulse in Tier 2:
        assertThat(CardRequirements.canDeclareBlock().test(g, charlesAnneke)).isTrue(); // passive cross-table
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, charlesAnneke)).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(g, charlesNormalLocked)).isFalse();
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, charlesNormalLocked)).isFalse(); // locked without wake
        assertThat(StandardGameActions.canMinionAttemptUnlockBlock(g, charlesNormalLocked)).isFalse();

        // Wake charlesNormalLocked -> cross-table card reaction allowed, passive normal declareBlock still false
        ActionEffectView.builder(g)
                .actionId(action.id())
                .actionEffectDefinitionId("mp_wake")
                .effectKind(GameActionType.REACTION)
                .subjectId(charlesNormalLocked.id())
                .effectPlayerId(p3Entity.id())
                .index(action.nextEffectSequence())
                .build();
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, charlesNormalLocked)).isTrue();
        assertThat(CardRequirements.canDeclareBlock().test(g, charlesNormalLocked)).isFalse();

        // Lock charlesAnneke -> passive unlock-and-block validator accepts Anneke in Tier 2 and rejects non-passive minion
        charlesAnneke.set(Attributes.LOCKED, true);
        GameActionView unlockGa = GameActionView.builder(g)
                .ownerId(p3Entity.id())
                .controllerId(p3Entity.id())
                .gameActionId("mp_wake")
                .build();
        assertThat(StandardGameActions.unlockAndBlockTargetValidator(CardRequirements.isVampire())
                .test(unlockGa, charlesAnneke.id().toString())).isTrue();
        assertThat(StandardGameActions.unlockAndBlockTargetValidator(CardRequirements.isVampire())
                .test(unlockGa, charlesNormalLocked.id().toString())).isFalse();
        g.view().set(Attributes.GAME_ACTION, (UUID) null);

        // Alice (acting player) never passes cross-table checks
        action.set(Attributes.IMPULSE_PLAYER, player1.id());
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, actor)).isFalse();

        // Once Charles declines, Charles cannot use cross-table block even if impulse were set back
        action.set(Attributes.IMPULSE_PLAYER, p3Entity.id());
        action.declineBlocks(p3Entity.id());
        assertThat(action.hasDeclinedBlocks(p3Entity.id())).isTrue();
        action.set(Attributes.IMPULSE_PLAYER, p3Entity.id());
        assertThat(CardRequirements.canDeclareCrossTableBlock().test(g, charlesAnneke)).isFalse();
    }

    @Test
    void shouldEvaluateCompositeVampireImbuedControlAndUsableHelpers() {
        // Vampire discipline / clan / sect / title composites + extractDisciplines preservation
        var vAni = CardRequirements.vampireWith("ani");
        var vSupAni = CardRequirements.vampireWithSuperior("ani");
        assertThat(CardRequirements.extractDisciplines(vAni)).containsExactly("ani");
        assertThat(CardRequirements.extractDisciplines(vSupAni)).containsExactly("ANI");
        assertThat(vAni.test(game, caineVampire)).isTrue();
        assertThat(vAni.test(game, allyView)).isFalse();
        assertThat(vSupAni.test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithSuperior("tha").test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.vampireWithAll("ani", "tha").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithAll("ani", "dom").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.vampireWithAllSuperior("ANI", "CEL").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithAllSuperior("ANI", "tha").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.vampireWithAny("obf", "pro").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithAnySuperior("obf", "PRO").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithAnySuperior("obf", "tha").test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.vampireOfClan(Clan.TZIMISCE).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireOfClan(Clan.TOREADOR).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.vampireOfSect(Sect.SABBAT).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireOfSect(Sect.CAMARILLA).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.vampireWithTitle(Title.BISHOP).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithTitle(Title.PRINCE, Title.BISHOP).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.vampireWithTitle(Title.CARDINAL).test(game, caineVampire)).isFalse();

        var imbMar = CardRequirements.imbuedWith("mar");
        assertThat(CardRequirements.extractDisciplines(imbMar)).containsExactly("mar");
        assertThat(imbMar.test(game, imbuedView)).isTrue();
        assertThat(imbMar.test(game, caineVampire)).isFalse();

        // Player control composites
        assertThat(CardRequirements.controlsReadyClan(Clan.TZIMISCE).test(game, player1)).isTrue();
        assertThat(CardRequirements.controlsReadyClan(Clan.TZIMISCE).test(game, player2)).isFalse();
        assertThat(CardRequirements.controlsReadyVampireOfSect(Sect.SABBAT).test(game, player1)).isTrue();
        assertThat(CardRequirements.controlsReadyVampireOfSect(Sect.ANARCH).test(game, player1)).isFalse();

        // Ready + cost composites
        assertThat(CardRequirements.readyWithBlood(5).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.readyWithBlood(6).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.readyWithBlood(1).test(game, camarillaPrince)).isFalse(); // locked
        int p1Pool = player1.pool();
        assertThat(CardRequirements.readyWithPool(p1Pool).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.readyWithPool(p1Pool + 1).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.readyToReactWithBlood(5).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.readyToReactWithBlood(1).test(game, camarillaPrince)).isFalse(); // locked
    }

    @Test
    void shouldEvaluateProviderPredicateHelpersAndDefaultMasterAssignability() {
        Entity permEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, player1.id())
                .attribute(Attributes.CONTROLLER, player1.id())
                .attribute(Attributes.CARD_ID, "a_carlton")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.LOCKED, false)
                .attribute(Attributes.ATTACHED_TO, caineVampire.id())
                .build();
        game.registerEntity(permEntity);
        View perm = game.getView(permEntity.id());

        assertThat(CardRequirements.providerInPlay().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerUnlocked().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerControlledBySubject().test(game, perm, player1)).isTrue();
        assertThat(CardRequirements.providerControlledBySubject().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerControlledBySubject().test(game, perm, player2)).isFalse();
        assertThat(CardRequirements.providerUnlockedControlledBySubject().test(game, perm, player1)).isTrue();
        assertThat(CardRequirements.providerAttachedToSubject().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerAttachedToSubject().test(game, perm, camarillaPrince)).isFalse();
        assertThat(CardRequirements.providerUnlockedAttachedToSubject().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerNotUsedThisTurn().test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerNotUsedThisTurn("k").test(game, perm, caineVampire)).isTrue();
        assertThat(CardRequirements.providerNotUsedInRound("r").test(game, perm, caineVampire)).isTrue();

        perm.set(Attributes.LOCKED, true);
        assertThat(CardRequirements.providerUnlocked().test(game, perm, caineVampire)).isFalse();
        assertThat(CardRequirements.providerUnlockedControlledBySubject().test(game, perm, player1)).isFalse();
        assertThat(CardRequirements.providerUnlockedAttachedToSubject().test(game, perm, caineVampire)).isFalse();

        perm.markUsedThisTurn();
        perm.markUsedThisTurn("k");
        perm.markUsedInRound("r");
        assertThat(CardRequirements.providerNotUsedThisTurn().test(game, perm, caineVampire)).isFalse();
        assertThat(CardRequirements.providerNotUsedThisTurn("k").test(game, perm, caineVampire)).isFalse();
        assertThat(CardRequirements.providerNotUsedInRound("r").test(game, perm, caineVampire)).isFalse();

        perm.set(Attributes.CONTESTED, true);
        assertThat(CardRequirements.providerInPlay().test(game, perm, caineVampire)).isFalse();

        // MASTER actions default assignability to isPlayer() when omitted
        GameActionDefinition masterDef = GameActionDefinitionBuilder.create("ga_master_default")
                .master()
                .build();
        assertThat(masterDef.isAssignable(game, player1)).isTrue();
        assertThat(masterDef.isAssignable(game, caineVampire)).isFalse();

        GameActionDefinition masterOotDef = GameActionDefinitionBuilder.create("ga_master_oot_default")
                .masterOutOfTurn()
                .build();
        assertThat(masterOotDef.isAssignable(game, player1)).isTrue();
        assertThat(masterOotDef.isAssignable(game, caineVampire)).isFalse();
    }

    @Test
    void shouldEvaluateWindowAndCryptProviderHelpers() {
        gameView.setPhase(Phase.MINION);
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        assertThat(CardRequirements.noActiveGameAction().test(game, player1)).isTrue();
        assertThat(CardRequirements.notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST).test(game, player1))
                .isTrue();
        assertThat(CardRequirements.notInInterruptWindow().test(game, player1)).isTrue();

        gameView.setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(CardRequirements.notInWindow(GameWindow.CANCEL_WINDOW).test(game, player1)).isFalse();
        assertThat(CardRequirements.notInInterruptWindow().test(game, player1)).isFalse();

        gameView.setWindow(GameWindow.PAY_COST);
        assertThat(CardRequirements.notInInterruptWindow().test(game, player1)).isFalse();

        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        assertThat(CardRequirements.notUsedThisTurn("k1").test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.notUsedInRound("r1").test(game, caineVampire)).isTrue();
        caineVampire.markUsedThisTurn("k1");
        caineVampire.markUsedInRound("r1");
        assertThat(CardRequirements.notUsedThisTurn("k1").test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.notUsedInRound("r1").test(game, caineVampire)).isFalse();

        assertThat(CardRequirements.providerReady().test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.providerReadyControlledBySubject().test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.providerReadyControlledBySubject().test(game, caineVampire, player2)).isFalse();
        assertThat(CardRequirements.providerReadyUnlockedControlledBySubject().test(game, caineVampire, player1))
                .isTrue();
        assertThat(CardRequirements.providerReadyUnlockedControlledBySubject().test(game, camarillaPrince, player1))
                .isFalse(); // locked

        assertThat(CardRequirements.hasBlood(5).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasBlood(6).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.providerMatches(CardRequirements.hasBlood(5))
                .test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.providerMatches(CardRequirements.canPayBlood(5))
                .test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.providerMatches(CardRequirements.canPayBlood(6))
                .test(game, caineVampire, player1)).isFalse();
        assertThat(CardRequirements.providerAllOf(
                        CardRequirements.providerReadyControlledBySubject(),
                        CardRequirements.providerMatches(CardRequirements.canPayBlood(5)))
                .test(game, caineVampire, player1)).isTrue();

        CombatView.createStandalone(game, caineVampire.id(), camarillaPrince.id());
        assertThat(CardRequirements.providerNotUsedInCombat("c1").test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.providerNotUsedInCombatRound("cr1").test(game, caineVampire, player1)).isTrue();
        caineVampire.markUsedInCombat("c1");
        caineVampire.markUsedInCombatRound("cr1");
        assertThat(CardRequirements.providerNotUsedInCombat("c1").test(game, caineVampire, player1)).isFalse();
        assertThat(CardRequirements.providerNotUsedInCombatRound("cr1").test(game, caineVampire, player1)).isFalse();

        // Two-player contested-in-play still satisfies providerReady(), while notAnyContested/providerNotAnyContested reject it
        caineVampire.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardRequirements.providerReady().test(game, caineVampire, player1)).isTrue();
        assertThat(CardRequirements.notAnyContested().test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.providerNotAnyContested().test(game, caineVampire, player1)).isFalse();
        caineVampire.set(Attributes.CONTESTED_IN_PLAY, false);

        assertThat(CardRequirements.hasCardsInHand().test(game, player1)).isFalse();
        Entity handCard = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, player1.id())
                .attribute(Attributes.CONTROLLER, player1.id())
                .attribute(Attributes.CARD_ID, "a_carlton")
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 0)
                .build();
        game.registerEntity(handCard);
        game.reconcile();
        assertThat(CardRequirements.hasCardsInHand().test(game, player1)).isTrue();
        assertThat(CardRequirements.isPollingReferendum().test(game, player1)).isFalse();
    }

    @Test
    void shouldResolveAllClansCreedsAliasesAndCardPlayClanMatcher() {
        assertThat(Clan.vampireClans()).hasSize(40);
        assertThat(Clan.imbuedCreeds()).hasSize(7);
        assertThat(Clan.values()).hasSize(47);

        // Legacy VTES/V5 aliases and enum names resolve cleanly via Clan.fromName and Conversions.toEnum
        assertThat(Clan.fromName("Assamite")).contains(Clan.BANU_HAQIM);
        assertThat(Clan.fromName("  banu haqim ")).contains(Clan.BANU_HAQIM);
        assertThat(Clan.fromName("Followers of Set")).contains(Clan.MINISTRY);
        assertThat(Clan.fromName("FOLLOWERS_OF_SET")).contains(Clan.MINISTRY);
        assertThat(Clan.fromName("Blood Brothers")).contains(Clan.BLOOD_BROTHER);
        assertThat(Clan.fromName("Daughters of Cacophony")).contains(Clan.DAUGHTER_OF_CACOPHONY);
        assertThat(Clan.fromName("Harbingers of Skulls")).contains(Clan.HARBINGER_OF_SKULLS);
        assertThat(Clan.fromName("Ahrimanes")).contains(Clan.AHRIMANE);
        assertThat(Clan.fromName("Malkavian Antitribu")).contains(Clan.MALKAVIAN_ANTITRIBU);
        assertThat(Clan.fromName("True Brujah")).contains(Clan.TRUE_BRUJAH);
        assertThat(Clan.fromName("Hecata")).contains(Clan.HECATA);
        assertThat(Clan.fromName("Avenger")).contains(Clan.AVENGER);
        assertThat(Clan.fromName("")).isEmpty();
        assertThat(Clan.fromName(null)).isEmpty();
        assertThat(Clan.fromName("Unknown")).isEmpty();

        assertThat(net.vekn.vtes.utils.Conversions.toEnum("Malkavian antitribu", Clan.class))
                .isEqualTo(Clan.MALKAVIAN_ANTITRIBU);
        assertThat(net.vekn.vtes.utils.Conversions.toEnum("Assamite", Clan.class))
                .isEqualTo(Clan.BANU_HAQIM);

        // hasNotClan normalizes aliases via evaluatedClan
        caineVampire.set(Attributes.CLAN, "Followers of Set");
        assertThat(CardRequirements.evaluatedClan(caineVampire)).contains(Clan.MINISTRY);
        assertThat(CardRequirements.hasClan(Clan.MINISTRY).test(game, caineVampire)).isTrue();
        assertThat(CardRequirements.hasNotClan(Clan.MINISTRY).test(game, caineVampire)).isFalse();
        assertThat(CardRequirements.hasNotClan(Clan.TZIMISCE).test(game, caineVampire)).isTrue();
        caineVampire.set(Attributes.CLAN, "Tzimisce");

        // Declarative CardPlayClanMatcher satisfies hasClan / hasAnyClan / meetsClanRequirement cleanly
        Card customVamp = CardBuilder.create("v_custom_clan_matcher")
                .name("Custom Clan Matcher")
                .type("Vampire")
                .clan(Clan.TOREADOR)
                .capacity(6)
                .group(1)
                .cardPlayClanMatcher((g, subj, reqClan, activePlay) ->
                        reqClan == Clan.VENTRUE && activePlay != null && activePlay.isMinionCardBy(subj))
                .build();
        Card ventrueAction = CardBuilder.create("a_ventrue_only")
                .name("Ventrue Only Action")
                .type("Action")
                .clan(Clan.VENTRUE)
                .build();
        Cards customRepo = new CardsRepository(Map.of(
                customVamp.id(), customVamp,
                ventrueAction.id(), ventrueAction));
        Environment customEnv = Environment.builder()
                .cards(customRepo)
                .views(Views.instance())
                .build();
        UUID customGameId = UUID.randomUUID();
        Entity customGameEntity = EntityUtils.createTestGame(customGameId);
        Entity customPlayer = EntityUtils.player("Alice", customGameId);
        Entity customEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, customPlayer.id())
                .attribute(Attributes.CONTROLLER, customPlayer.id())
                .attribute(Attributes.CARD_ID, "v_custom_clan_matcher")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .build();
        Game customGame = new Game.Builder()
                .environment(customEnv)
                .id(customGameId)
                .entity(customGameEntity)
                .entity(customPlayer)
                .entity(customEntity)
                .build();
        View customView = customGame.getView(customEntity.id());

        // Outside card play: actual clan Toreador only
        assertThat(CardRequirements.hasClan(Clan.TOREADOR).test(customGame, customView)).isTrue();
        assertThat(CardRequirements.hasClan(Clan.VENTRUE).test(customGame, customView)).isFalse();
        assertThat(CardRequirements.hasNotClan(Clan.VENTRUE).test(customGame, customView)).isTrue();

        // During minion card play by customView: CardPlayClanMatcher grants Clan.VENTRUE
        boolean matchedDuringPlay = CardRequirements.evaluateWithPlayAsVampire(
                customGame, customView, ventrueAction.id(), GameActionType.ACTION,
                () -> CardRequirements.hasClan(Clan.VENTRUE).test(customGame, customView)
                        && CardRequirements.hasAnyClan(Clan.BRUJAH, Clan.VENTRUE).test(customGame, customView)
                        && CardRequirements.meetsClanRequirement(Clan.VENTRUE).test(customGame, customView));
        assertThat(matchedDuringPlay).isTrue();
    }
}
