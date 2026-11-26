package net.vekn.vtes.cards;

import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsTest {

    @Test
    void shouldRegisterAllStandardCards() {
        Cards cards = StandardCards.create();

        // Total 4212 cards registered
        assertThat(cards).extracting("cards", org.assertj.core.api.InstanceOfAssertFactories.MAP).hasSize(4212);
        Card aabbt = cards.byId("200001");
        assertThat(aabbt).isNotNull();
        assertThat(aabbt.name()).isEqualTo("Aabbt Kindred (G2)");
        assertThat(aabbt.get(Card.TYPE)).isEqualTo("Vampire");
        assertThat(aabbt.get(Card.CLAN)).isEqualTo("Ministry");
        assertThat(aabbt.get(Card.CAPACITY)).isEqualTo("4");
        assertThat(aabbt.get(Card.GROUP)).isEqualTo("2");
        assertThat(aabbt.get(Card.SECT)).isEqualTo("INDEPENDENT");

        Card aaradhya = cards.byId("201733");
        assertThat(aaradhya).isNotNull();
        assertThat(aaradhya.name()).isEqualTo("Aaradhya, The Callous Tyrant (G6)");
        assertThat(aaradhya.get(Card.CLAN)).isEqualTo("Ventrue");
        assertThat(aaradhya.get(Card.TITLE)).isEqualTo("CARDINAL");
        assertThat(aaradhya.get(Card.SECT)).isEqualTo("SABBAT");
        assertThat(aaradhya.get(Card.CAPACITY)).isEqualTo("10");

        Card magnum = cards.byId("100001");
        assertThat(magnum).isNotNull();
        assertThat(magnum.name()).isEqualTo(".44 Magnum");
        assertThat(magnum.get(Card.TYPE)).isEqualTo("Equipment");
        assertThat(magnum.get(Card.POOL_COST)).isEqualTo("2");

        Card govern = cards.byId("100845");
        assertThat(govern).isNotNull();
        assertThat(govern.name()).isEqualTo("Govern the Unaligned");
        assertThat(govern.get(Card.TYPE)).isEqualTo("Action");
        assertThat(govern.get(Card.BLOOD_COST)).isEqualTo("1");
        assertThat(govern.get(Card.POOL_COST)).isNull();

        // Free Card (no cost)
        Card abombwe = cards.byId("100009");
        assertThat(abombwe.name()).isEqualTo("Abombwe");
        assertThat(abombwe.get(Card.BLOOD_COST)).isNull();
        assertThat(abombwe.get(Card.POOL_COST)).isNull();

        // Blood Cost (numeric)
        Card acrobatics = cards.byId("100020");
        assertThat(acrobatics.name()).isEqualTo("Acrobatics");
        assertThat(acrobatics.get(Card.BLOOD_COST)).isEqualTo("1");

        // Pool Cost (numeric)
        Card archon = cards.byId("100085");
        assertThat(archon.name()).isEqualTo("Archon Investigation");
        assertThat(archon.get(Card.POOL_COST)).isEqualTo("3");

        // Variable Blood Cost (X)
        Card awe = cards.byId("100119");
        assertThat(awe.name()).isEqualTo("Awe");
        assertThat(awe.get(Card.BLOOD_COST)).isEqualTo("X");

        // Variable Pool Cost (X)
        Card bounty = cards.byId("100242");
        assertThat(bounty.name()).isEqualTo("Bounty");
        assertThat(bounty.get(Card.POOL_COST)).isEqualTo("X");

        // Conviction Cost (X)
        Card livingWood = cards.byId("101115");
        assertThat(livingWood.name()).isEqualTo("Living Wood Staff");
        assertThat(livingWood.get(Card.CONVICTION_COST)).isEqualTo("X");

        // Burn Option
        Card blackBeast = cards.byId("100164");
        assertThat(blackBeast.name()).isEqualTo("The Black Beast");
        assertThat(blackBeast.get(Card.BURN_OPTION)).isEqualTo("true");
        assertThat(((CardImpl) blackBeast).burnOption()).isTrue();

        assertThat(magnum.get(Card.BURN_OPTION)).isNull();
        assertThat(((CardImpl) magnum).burnOption()).isFalse();

        // New 2026-10-31 cards & path/banned attributes
        Card ariete = cards.byId("201789");
        assertThat(ariete).isNotNull();
        assertThat(ariete.name()).isEqualTo("Ar\u00edete (G6)");
        assertThat(ariete.get(Card.PATH)).isEqualTo("Caine");

        Card cacador = cards.byId("201791");
        assertThat(cacador).isNotNull();
        assertThat(cacador.get(Card.CITY)).isEqualTo("Belo Horizonte");
        assertThat(cacador.get(Card.PATH)).isEqualTo("Caine");

        Card portoDeSantos = cards.byId("102366");
        assertThat(portoDeSantos).isNotNull();
        assertThat(portoDeSantos.name()).isEqualTo("Porto de Santos");

        Card vial = cards.byId("102391");
        assertThat(vial).isNotNull();
        assertThat(vial.get(Card.CLAN)).isEqualTo("Ravnos");
        assertThat(vial.get(Card.POOL_COST)).isEqualTo("1");

        Card bannedMaster = cards.byId("101108");
        assertThat(bannedMaster.isBanned()).isTrue();
    }

    @Test
    void shouldEvaluateAssignableAndUsableOnRegisteredCards() {
        Cards cards = StandardCards.create();

        Card caineVampCard = cards.byId("201789"); // Aríete (G6): Tzimisce, Sabbat, Bishop, Caine, ANI CEL PRO THA
        Card princeCard = cards.byId("200106"); // Anneke (G1): Toreador, Camarilla, Justicar, dom AUS CEL PRE
        Card imbuedCard = cards.byId("200102"); // Anna "Dictatrix11" Suljic: Martyr, mar red viz
        Card ministryCard = cards.byId("200001"); // Aabbt Kindred (G2): Ministry, Independent, pre ser
        Card allyTemplate = CardBuilder.create("a_test").name("Test Ally").type("Ally").build();

        Cards repo = new CardsRepository(Map.of(
                caineVampCard.id(), caineVampCard,
                princeCard.id(), princeCard,
                imbuedCard.id(), imbuedCard,
                ministryCard.id(), ministryCard,
                allyTemplate.id(), allyTemplate));
        GameActionDefinitions cardActionDefs = StandardGameActions.create(cards);
        Environment env = Environment.builder()
                .cards(repo)
                .views(Views.instance())
                .gameActionDefinitions(cardActionDefs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        UUID vCaineId = UUID.randomUUID();
        Entity vCaine = Entity.builder()
                .id(vCaineId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "201789")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.LOCKED, "false")
                .attribute("infernal", "true")
                .build();

        UUID vPrinceId = UUID.randomUUID();
        Entity vPrince = Entity.builder()
                .id(vPrinceId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "200106")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "4")
                .attribute(Attributes.LOCKED, "true")
                .build();

        UUID vMinId = UUID.randomUUID();
        Entity vMin = Entity.builder()
                .id(vMinId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id().toString())
                .attribute(Attributes.CONTROLLER, p2.id().toString())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "2")
                .attribute(Attributes.LOCKED, "false")
                .build();

        UUID imbId = UUID.randomUUID();
        Entity imb = Entity.builder()
                .id(imbId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id().toString())
                .attribute(Attributes.CONTROLLER, p2.id().toString())
                .attribute(Attributes.CARD_ID, "200102")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute("conviction", "2")
                .attribute(Attributes.LOCKED, "false")
                .build();

        UUID allyId = UUID.randomUUID();
        Entity ally = Entity.builder()
                .id(allyId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "a_test")
                .attribute(Card.TYPE, "Ally")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.LOCKED, "false")
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(vCaine)
                .entity(vPrince)
                .entity(vMin)
                .entity(imb)
                .entity(ally)
                .build();
        game.queue().push(Events.gameInit());
        game.handleEvent();

        GameView gameView = game.getView(gameId, GameView.class);
        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        alice.set(Attributes.POOL, 10);
        bob.set(Attributes.POOL, 1);

        MinionView caineMinion = game.getView(vCaineId, MinionView.class);
        MinionView princeMinion = game.getView(vPrinceId, MinionView.class);
        MinionView ministryMinion = game.getView(vMinId, MinionView.class);
        View imbuedMinion = game.getView(imbId);
        View allyMinion = game.getView(allyId);

        // Masters: phase + active player + master actions + pool + controlled minion requirement
        GameActionDefinition abombwe = cardActionDefs.byId("100009");
        GameActionDefinition achingBeauty = cardActionDefs.byId("100018");
        GameActionDefinition absolution = cardActionDefs.byId("100012");
        assertThat(abombwe.type()).isEqualTo(GameActionType.MASTER);
        assertThat(abombwe.isAssignable(game, alice)).isTrue();
        assertThat(achingBeauty.isAssignable(game, alice)).isTrue();
        gameView.setActivePlayer(alice.id());
        gameView.setPhase(Phase.MASTER);
        assertThat(abombwe.isUsable(game, alice)).isTrue();
        assertThat(abombwe.isUsable(game, bob)).isFalse(); // Bob is not active player
        alice.set(Attributes.MASTER_ACTIONS, 0);
        assertThat(abombwe.isUsable(game, alice)).isFalse(); // Alice has 0 master actions
        alice.set(Attributes.MASTER_ACTIONS, 1);
        assertThat(achingBeauty.isUsable(game, alice)).isTrue(); // Alice controls Toreador (vPrince) and has pool 10 >= 2
        assertThat(achingBeauty.isUsable(game, bob)).isFalse(); // Bob lacks Toreador and pool >= 2
        assertThat(absolution.isUsable(game, alice)).isFalse(); // Out-of-turn master unusable for active player

        // Out-of-turn master: usable for non-active player holding priority and master action
        gameView.setActivePlayer(bob.id());
        assertThat(absolution.isUsable(game, alice)).isFalse(); // Alice lacks priority
        gameView.setPriorityPlayer(alice.id());
        assertThat(absolution.isUsable(game, alice)).isTrue(); // out-of-turn Justicar ready controlled by Alice
        alice.set(Attributes.MASTER_ACTIONS, 0);
        assertThat(absolution.isUsable(game, alice)).isFalse(); // Alice has 0 master actions
        alice.set(Attributes.MASTER_ACTIONS, 1);
        gameView.setPriorityPlayer(null);
        gameView.setActivePlayer(alice.id());

        // Minion phase: Actions, Political Actions, Equipment, Allies
        gameView.setPhase(Phase.MINION);
        assertThat(abombwe.isUsable(game, alice)).isFalse();

        GameActionDefinition abuseOfPower = cardActionDefs.byId("102309"); // Path of Caine Action
        assertThat(abuseOfPower.type()).isEqualTo(GameActionType.ACTION);
        assertThat(abuseOfPower.isAssignable(game, caineMinion)).isTrue();
        assertThat(abuseOfPower.isAssignable(game, princeMinion)).isFalse();
        assertThat(abuseOfPower.isUsable(game, caineMinion)).isTrue();

        GameActionDefinition magnum = cardActionDefs.byId("100001"); // Generic equipment
        assertThat(magnum.type()).isEqualTo(GameActionType.ACTION);
        assertThat(magnum.isAssignable(game, caineMinion)).isTrue();
        assertThat(magnum.isAssignable(game, allyMinion)).isTrue();
        assertThat(magnum.isUsable(game, allyMinion)).isTrue();

        GameActionDefinition aaronFletcher = cardActionDefs.byId("102367"); // Generic ally
        assertThat(aaronFletcher.isAssignable(game, caineMinion)).isTrue();
        assertThat(aaronFletcher.isUsable(game, caineMinion)).isTrue();

        // Combat & Reaction
        GameActionDefinition meiaLua = cardActionDefs.byId("102385"); // Combo [cel, pot]
        assertThat(meiaLua.type()).isEqualTo(GameActionType.COMBAT);
        assertThat(meiaLua.isAssignable(game, caineMinion)).isFalse(); // lacks pot
        // Multi-action verification across card categories
        // Inferior + Superior Combat (Acrobatics: [cel], [CEL])
        Card acrobaticsCard = cards.byId("100020");
        assertThat(acrobaticsCard.definedGameActions()).hasSize(2);
        GameActionDefinition acrobatics = cardActionDefs.byId("100020");
        GameActionDefinition acrobaticsSup = cardActionDefs.byId("100020_2");
        assertThat(acrobatics.isAssignable(game, caineMinion)).isTrue();
        assertThat(acrobaticsSup.isAssignable(game, caineMinion)).isTrue(); // Aríete has CEL
        assertThat(acrobatics.isUsable(game, caineMinion)).isFalse(); // no active combat yet

        CombatView tempCombat = CombatView.builder(game)
                .actingMinionId(caineMinion.id())
                .defendingMinionId(ministryMinion.id())
                .build();
        gameView.setCurrentCombat(tempCombat.id());
        gameView.setWindow(GameWindow.COMBAT_BEFORE_RANGE);
        assertThat(acrobatics.isUsable(game, caineMinion)).isTrue();
        assertThat(acrobatics.isUsable(game, princeMinion)).isFalse(); // not in active combat
        gameView.clearCurrentCombat();
        game.removeEntity(tempCombat.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Combo & Choice Inferior/Superior Combat
        assertThat(cards.byId("102385").definedGameActions()).hasSize(2); // Meia Lua: [cel][pot], [CEL][POT]
        assertThat(cards.byId("102381").definedGameActions()).hasSize(2); // Hálito Negro: [obl] or [tha], [OBL] or [THA]

        GameActionDefinition wake = cardActionDefs.byId("102137"); // Only usable by locked vampire
        assertThat(wake.type()).isEqualTo(GameActionType.REACTION);
        assertThat(wake.isAssignable(game, princeMinion)).isTrue();
        assertThat(wake.isUsable(game, princeMinion)).isFalse(); // no active action yet

        ActionView reactAction = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(ministryMinion.id())
                .actingPlayerId(bob.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(java.util.List.of(alice.id()))
                .argument(Attributes.TARGET_PLAYER, alice.id())
                .build();
        gameView.set(Attributes.CURRENT_ACTION, reactAction.id());
        reactAction.set(Attributes.CURRENT_BLOCKING_PLAYER, alice.id());
        reactAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        reactAction.set(Attributes.IMPULSE_PLAYER, alice.id());
        gameView.setWindow(GameWindow.REACTION_WINDOW);
        assertThat(wake.isUsable(game, princeMinion)).isTrue(); // princeMinion is locked
        assertThat(wake.isUsable(game, caineMinion)).isFalse(); // caineMinion is unlocked
        gameView.clearCurrentAction();
        game.removeEntity(reactAction.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Imbued Power & Conviction (including multi-mode Power Donate & Vigilance)
        GameActionDefinition strikeConviction = cardActionDefs.byId("101886");
        GameActionDefinition champion = cardActionDefs.byId("100322"); // [REACTION] [2 CONVICTION]
        assertThat(strikeConviction.type()).isEqualTo(GameActionType.USE);
        assertThat(champion.type()).isEqualTo(GameActionType.REACTION);
        assertThat(strikeConviction.isAssignable(game, imbuedMinion)).isTrue();
        assertThat(strikeConviction.isAssignable(game, caineMinion)).isFalse();
        assertThat(champion.isAssignable(game, imbuedMinion)).isFalse(); // Anna has mar/red/viz, not def
        assertThat(cards.byId("100575").definedGameActions()).hasSize(3); // Donate: modifier/reaction/combat

        // Choice-discipline with per-mode conditional branches
        assertThat(cards.byId("100395").definedGameActions()).hasSize(3); // Concordance: [ser], [dai]+infernal, [DAI]+infernal
        GameActionDefinition concordance = cardActionDefs.byId("100395");
        assertThat(concordance.isAssignable(game, ministryMinion)).isTrue(); // non-infernal with ser
        assertThat(concordance.isAssignable(game, caineMinion)).isFalse(); // lacks ser and dai
        assertThat(cardActionDefs.byId("100395_2").isAssignable(game, caineMinion)).isFalse();

        assertThat(cards.byId("100878").definedGameActions()).hasSize(5); // Hall of Hades' Court
        GameActionDefinition hallOfHades = cardActionDefs.byId("100878"); // [dom] cap 5+
        assertThat(hallOfHades.type()).isEqualTo(GameActionType.MODIFIER);
        assertThat(hallOfHades.isAssignable(game, princeMinion)).isTrue(); // dom + cap 10
        assertThat(hallOfHades.isUsable(game, princeMinion)).isFalse(); // no active action yet

        ActionView modAction = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(princeMinion.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(java.util.List.of(bob.id()))
                .argument(Attributes.TARGET_PLAYER, bob.id())
                .build();
        gameView.set(Attributes.CURRENT_ACTION, modAction.id());
        modAction.set(Attributes.CURRENT_BLOCKING_PLAYER, bob.id());
        modAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        modAction.set(Attributes.IMPULSE_PLAYER, alice.id());
        gameView.setWindow(GameWindow.ACTION_DECLARATION);
        assertThat(hallOfHades.isUsable(game, princeMinion)).isTrue(); // blood >= 1, usable even while locked
        assertThat(cardActionDefs.byId("100878_4").isUsable(game, princeMinion)).isFalse(); // [TEM] requires unlocked
        gameView.clearCurrentAction();
        game.removeEntity(modAction.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Anarch 3-discipline card & 3-discipline combination card
        assertThat(cards.byId("100022").definedGameActions()).hasSize(3); // Adhocracy: ani / chi / pot
        assertThat(cards.byId("102247").definedGameActions()).hasSize(7); // Break the Bonds: 3 singles + 3 pairs + 1 triple

        // Political Action, Imbued Creed Equipment, and Multi-Clan / Path Masters
        GameActionDefinition infoExchange = cardActionDefs.byId("102383"); // Nosferatu Political Action
        assertThat(infoExchange.isAssignable(game, caineMinion)).isFalse();

        GameActionDefinition livingWood = cardActionDefs.byId("101115"); // Avenger Imbued Equipment
        assertThat(livingWood.isAssignable(game, caineMinion)).isFalse();
        assertThat(livingWood.isAssignable(game, imbuedMinion)).isFalse(); // Martyr != Avenger

        GameActionDefinition treaty = cardActionDefs.byId("102018"); // Requires both Ministry and Tremere
        assertThat(treaty.isAssignable(game, alice)).isTrue();
        gameView.setPhase(Phase.MASTER);
        assertThat(treaty.isUsable(game, alice)).isFalse();

        // StandardGameActions.create() exposes card action definitions automatically
        assertThat(StandardGameActions.create().byId("100001").name()).isEqualTo(".44 Magnum");

        // All 19 Discipline Master cards expose targetMinion and define discipline + capacity effects
        for (String discMasterId : java.util.List.of(
                "100009", "100070", "100114", "100312", "100342", "100521", "100572",
                "100774", "101267", "101310", "102277", "101312", "101424", "101480",
                "101498", "101534", "101728", "101965", "102116")) {
            GameActionDefinition discDef = cardActionDefs.byId(discMasterId);
            assertThat(discDef.type()).isEqualTo(GameActionType.MASTER);
            assertThat(discDef.arguments()).hasSize(1);
            assertThat(discDef.arguments().getFirst().name()).isEqualTo(Attributes.TARGET_MINION);
            Card discCard = cards.byId(discMasterId);
            assertThat(discCard.attributeEffects()).hasSize(2);
            assertThat(discCard.attributeEffects().get(1).attribute()).isEqualTo(Attributes.CAPACITY);
        }

        // Maleficia (101149) and Striga (101884) define discipline effect only (no capacity effect)
        Card maleficiaCard = cards.byId("101149");
        assertThat(maleficiaCard.attributeEffects()).hasSize(1);
        assertThat(maleficiaCard.attributeEffects().getFirst().attribute()).isEqualTo(Disciplines.MALEFICIA);
        assertThat(cardActionDefs.byId("101149").arguments()).hasSize(1);

        Card strigaCard = cards.byId("101884");
        assertThat(strigaCard.attributeEffects()).hasSize(1);
        assertThat(strigaCard.attributeEffects().getFirst().attribute()).isEqualTo(Disciplines.STRIGA);
        assertThat(cardActionDefs.byId("101884").arguments()).hasSize(1);
    }
}
