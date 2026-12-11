package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.definitions.ReferendumDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsPoliticalActionsTest {

    private record Setup(
            Environment env,
            Game game,
            Cards cards,
            GameActionDefinitions gaDefs,
            ActionDefinitions actionDefs,
            ReferendumDefinitions refDefs,
            PlayerView alice,
            PlayerView bob,
            PlayerView charles,
            View alicePrince,
            View aliceLasombra,
            View bobYoungerVamp,
            View charlesPresenceVamp,
            View aliceUnlockedReactor) {
    }

    private Setup createSetup() {
        Cards baseCards = StandardCards.create();
        java.util.Map<String, Card> customMap = new java.util.HashMap<>();
        for (String id : List.of(
                "200106", "200001",
                "100065", "100119", "100131", "100157", "100251", "100414",
                "100519", "100700", "100760", "101056", "101109", "101321",
                "101353", "101686", "102131", "102137", "102274")) {
            customMap.put(id, baseCards.byId(id));
        }
        customMap.put("996301", CardBuilder.create("996301")
                .name("Test Lasombra Cap4")
                .type("Vampire")
                .capacity(4)
                .group(1)
                .clan("Lasombra")
                .sect(net.vekn.vtes.enums.Sect.CAMARILLA)
                .disciplines("dom pot")
                .build());
        Cards cards = new CardsRepository(customMap);
        GameActionDefinitions gaDefs = StandardGameActions.create(cards);
        ActionDefinitions actionDefs = StandardGameActions.actionDefinitions(cards);
        ActionEffectDefinitions effectDefs = StandardGameActions.actionEffectDefinitions(cards);
        ReferendumDefinitions refDefs = StandardGameActions.referendumDefinitions(cards);

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(gaDefs)
                .actionDefinitions(actionDefs)
                .actionEffectDefinitions(effectDefs)
                .referendumDefinitions(refDefs)
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId, UUID.randomUUID());
        Entity bobE = EntityUtils.player("Bob", gameId, UUID.randomUUID());
        Entity charlesE = EntityUtils.player("Charles", gameId, UUID.randomUUID());
        for (Entity p : List.of(aliceE, bobE, charlesE)) {
            p.set(Attributes.POOL, "20");
        }
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());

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

        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        PlayerView charles = game.getView(charlesE.id(), PlayerView.class);

        View alicePrince = addVampire(game, alice, "200106", 5);
        View aliceLasombra = addVampire(game, alice, "996301", 4);
        View bobYoungerVamp = addVampire(game, bob, "200001", 3);
        View charlesPresenceVamp = addVampire(game, charles, "200001", 3);
        View aliceUnlockedReactor = addVampire(game, alice, "200106", 2);

        return new Setup(
                env, game, cards, gaDefs, actionDefs, refDefs,
                alice, bob, charles,
                alicePrince, aliceLasombra, bobYoungerVamp, charlesPresenceVamp, aliceUnlockedReactor);
    }

    private static View addVampire(Game game, PlayerView owner, String cardId, int blood) {
        Entity e = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, blood)
                .build();
        game.registerEntity(e);
        owner.reconcile();
        return game.getView(e.id());
    }

    @Test
    void shouldConfigureAll178PoliticalActionCardsAsUndirectedPoliticalActionsWithReferendumDefs() {
        Setup s = createSetup();
        Cards allStdCards = StandardCards.create();
        List<Card> politicalCards = allStdCards.all().stream()
                .filter(c -> "Political Action".equals(c.get(Card.TYPE)))
                .toList();
        GameActionDefinitions stdGaDefs = StandardGameActions.create(allStdCards);
        ActionDefinitions stdActionDefs = StandardGameActions.actionDefinitions(allStdCards);
        ReferendumDefinitions stdRefDefs = StandardGameActions.referendumDefinitions(allStdCards);

        assertThat(politicalCards).hasSize(178);

        for (Card card : politicalCards) {
            assertThat(card.get(Card.TYPE)).isEqualTo("Political Action");
            assertThat(card.gameActionIds()).isNotEmpty();
            for (String gaId : card.gameActionIds()) {
                GameActionDefinition gaDef = stdGaDefs.byId(gaId);
                assertThat(gaDef.type()).isEqualTo(GameActionType.ACTION);

                ActionDefinition actDef = stdActionDefs.byId(gaId);
                assertThat(actDef.actionKind()).isEqualTo(ActionKind.POLITICAL);
                assertThat(actDef.isDirected(s.game(), null)).isFalse();
                assertThat(actDef.referendumDefinitionId()).isPresent();

                String refId = actDef.referendumDefinitionId().orElseThrow();
                ReferendumDefinition refDef = stdRefDefs.byId(refId);
                assertThat(refDef.id()).isEqualTo(refId);

                GameActionDefinition termsDef = stdGaDefs.byId(refDef.termsGameActionId());
                assertThat(termsDef.type()).isEqualTo(GameActionType.REFERENDUM);
            }
        }

        // Verify multi-mode Fanfare for Elysium (100700) and Lily Prelude (101109)
        Card fanfare = allStdCards.byId("100700");
        assertThat(fanfare.gameActionIds()).containsExactly("100700", "100700_2");
        assertThat(stdRefDefs.byId("100700").termsGameActionId()).isEqualTo("100700:terms");
        assertThat(stdRefDefs.byId("100700_2").termsGameActionId()).isEqualTo("100700_2:terms");

        Card lily = allStdCards.byId("101109");
        assertThat(lily.gameActionIds()).containsExactly("101109", "101109_2");
        assertThat(stdRefDefs.byId("101109").termsGameActionId()).isEqualTo("101109:terms");
        assertThat(stdRefDefs.byId("101109_2").termsGameActionId()).isEqualTo("101109_2:terms");
    }

    @Test
    void shouldValidatePoliticalActionTermValidatorsAndUsabilityRequirements() {
        Setup s = createSetup();

        // Kine Resources Contested (101056): sum=4 across >=2 active players
        GameActionDefinition krcTerms = s.gaDefs().byId("101056:terms");
        GameActionView krcGa = GameActionView.builder(s.game())
                .gameActionId("101056:terms")
                .ownerId(s.alice().id())
                .controllerId(s.alice().id())
                .build();
        GameActionArgument krcAlloc = krcTerms.arguments().getFirst();
        assertThat(krcAlloc.validate(krcGa, s.bob().id() + "=2," + s.charles().id() + "=2")).isTrue();
        assertThat(krcAlloc.validate(krcGa, s.bob().id() + "=4")).isFalse();
        assertThat(krcAlloc.validate(krcGa, s.bob().id() + "=2," + s.charles().id() + "=1")).isFalse();

        // Conservative Agitation (100414): sum = activePlayerCount (3) across >=2 players
        GameActionDefinition caTerms = s.gaDefs().byId("100414:terms");
        GameActionArgument caAlloc = caTerms.arguments().getFirst();
        assertThat(caAlloc.validate(krcGa, s.bob().id() + "=2," + s.charles().id() + "=1")).isTrue();
        assertThat(caAlloc.validate(krcGa, s.bob().id() + "=3")).isFalse();
        assertThat(caAlloc.validate(krcGa, s.bob().id() + "=2," + s.charles().id() + "=2")).isFalse();

        // Banishment (100131): younger ready vampire requirement + validator
        GameActionDefinition banDef = s.gaDefs().byId("100131");
        assertThat(banDef.isUsable(s.game(), s.alicePrince())).isTrue(); // cap 10 > cap 4
        assertThat(banDef.isUsable(s.game(), s.aliceLasombra())).isFalse(); // cap 4, no <4 ready vamp
        GameActionView banTermsGa = GameActionView.builder(s.game())
                .gameActionId("100131:terms")
                .ownerId(s.alice().id())
                .controllerId(s.alice().id())
                .attribute(Attributes.ACTING_MINION, s.alicePrince().id())
                .build();
        GameActionArgument banArg = s.gaDefs().byId("100131:terms").arguments().getFirst();
        assertThat(banArg.validate(banTermsGa, s.bobYoungerVamp().id().toString())).isTrue();
        assertThat(banArg.validate(banTermsGa, s.alicePrince().id().toString())).isFalse();

        // Parity Shift (101353): existsOtherPlayerWithMorePool + TARGET_PLAYER + ALLOCATIONS
        GameActionDefinition parityDef = s.gaDefs().byId("101353");
        assertThat(parityDef.isUsable(s.game(), s.alicePrince())).isFalse(); // all 20 pool
        s.bob().set(Attributes.POOL, 25);
        assertThat(parityDef.isUsable(s.game(), s.alicePrince())).isTrue();
        List<GameActionArgument> parityArgs = s.gaDefs().byId("101353:terms").arguments();
        assertThat(parityArgs.get(0).validate(krcGa, s.bob().id().toString())).isTrue();
        assertThat(parityArgs.get(0).validate(krcGa, s.charles().id().toString())).isFalse();
        krcGa.set(Attributes.TARGET_PLAYER, s.bob().id());
        assertThat(parityArgs.get(1).validate(krcGa, s.alice().id() + "=2," + s.charles().id() + "=1")).isTrue();
        assertThat(parityArgs.get(1).validate(krcGa, s.bob().id() + "=3")).isFalse();
    }

    @Test
    void shouldValidatePoliticalModifiersReactionsAndWakePostReferendumRestrictions() {
        Setup s = createSetup();

        // Create active ActionView + ReferendumView in PRE_POLLING
        ActionView action = ActionView.builder(s.game())
                .actionDefinitionId("100065")
                .actingMinionId(s.alicePrince().id())
                .actingPlayerId(s.alice().id())
                .actionKind(ActionKind.POLITICAL)
                .directed(false)
                .blockingOrder(List.of(s.bob().id(), s.charles().id()))
                .build();
        s.game().view().set(Attributes.CURRENT_ACTION, action.id());
        action.set(Attributes.ACTION_STEP, ActionState.REFERENDUM);
        action.set(Attributes.IMPULSE_PLAYER, s.alice().id());

        ReferendumView ref = ReferendumView.builder(s.game())
                .referendumDefinitionId("100065")
                .callingPlayerId(s.alice().id())
                .callingMinionId(s.alicePrince().id())
                .actionId(action.id())
                .build();
        s.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.PRE_POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, s.alice().id());
        s.game().view().setWindow(GameWindow.REFERENDUM_PRE_POLLING);

        // Bribes usable in PRE_POLLING only
        GameActionDefinition bribes = s.gaDefs().byId("100251");
        GameActionDefinition awe = s.gaDefs().byId("100119");
        GameActionDefinition bewitch = s.gaDefs().byId("100157");
        GameActionDefinition scalpelMod = s.gaDefs().byId("101686");
        GameActionDefinition scalpel = s.gaDefs().byId("101686_2");
        GameActionDefinition delaying = s.gaDefs().byId("100519");
        GameActionDefinition voterCapInf = s.gaDefs().byId("102131");
        GameActionDefinition voterCapSup = s.gaDefs().byId("102131_2");
        GameActionDefinition amici = s.gaDefs().byId("102274");
        GameActionDefinition wake = s.gaDefs().byId("102137");

        assertThat(bribes.isUsable(s.game(), s.alicePrince())).isTrue();
        assertThat(awe.isUsable(s.game(), s.alicePrince())).isTrue();
        assertThat(bewitch.isUsable(s.game(), s.alicePrince())).isTrue();
        assertThat(scalpelMod.isUsable(s.game(), s.alicePrince())).isFalse();
        assertThat(delaying.isUsable(s.game(), s.bobYoungerVamp())).isFalse(); // only POLLING
        assertThat(voterCapInf.isUsable(s.game(), s.alicePrince())).isFalse(); // only POST_REFERENDUM

        // In POLLING: Bribes unusable, Delaying Tactics usable, Scalpel Tongue awaits voted vampire
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        s.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        assertThat(bribes.isUsable(s.game(), s.alicePrince())).isFalse();
        ref.set(Attributes.IMPULSE_PLAYER, s.bob().id());
        assertThat(delaying.isUsable(s.game(), s.bobYoungerVamp())).isTrue();
        assertThat(scalpel.isUsable(s.game(), s.bobYoungerVamp())).isFalse();

        // After Charles casts a player/minion vote, check Scalpel Tongue target validator
        s.game().view().setWindow(GameWindow.REFERENDUM_POLLING);
        s.charlesPresenceVamp().set(Attributes.VOTES, 1);
        ref.set(Attributes.IMPULSE_PLAYER, s.charles().id());
        ref.castVotes(s.charles().id(), s.charlesPresenceVamp().id(), VoteSide.AGAINST, 1, false);
        ref.set(Attributes.IMPULSE_PLAYER, s.bob().id());
        assertThat(scalpel.isUsable(s.game(), s.bobYoungerVamp())).isTrue();
        ref.set(Attributes.IMPULSE_PLAYER, s.alice().id());
        assertThat(scalpelMod.isUsable(s.game(), s.alicePrince())).isTrue();
        ref.set(Attributes.IMPULSE_PLAYER, s.bob().id());
        GameActionView dummyGa = GameActionView.builder(s.game())
                .gameActionId("101686_2")
                .ownerId(s.bob().id())
                .controllerId(s.bob().id())
                .build();
        assertThat(scalpel.arguments().getFirst().validate(dummyGa, s.charlesPresenceVamp().id().toString())).isTrue();
        assertThat(scalpel.arguments().getFirst().validate(dummyGa, s.bobYoungerVamp().id().toString())).isFalse();

        // Wake usable during POLLING, blocked during POST_REFERENDUM
        s.bobYoungerVamp().set(Attributes.LOCKED, true);
        assertThat(wake.isUsable(s.game(), s.bobYoungerVamp())).isTrue();

        // POST_REFERENDUM with PASSED by 3
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POST_REFERENDUM);
        ref.set(Attributes.REFERENDUM_OUTCOME, ReferendumOutcome.PASSED);
        ref.set(Attributes.PASSED_BY, 3);
        ref.set(Attributes.IMPULSE_PLAYER, s.alice().id());
        s.game().view().setWindow(GameWindow.REFERENDUM_POST);

        assertThat(voterCapInf.isUsable(s.game(), s.alicePrince())).isTrue();
        assertThat(voterCapSup.arguments().getFirst().validate(dummyGa, "2")).isTrue();
        assertThat(voterCapSup.arguments().getFirst().validate(dummyGa, "3")).isFalse();
        assertThat(delaying.isUsable(s.game(), s.bobYoungerVamp())).isFalse();
        assertThat(wake.isUsable(s.game(), s.bobYoungerVamp())).isFalse();

        // Amici Noctis validator on a Lasombra vampire
        GameActionView amiciGa = GameActionView.builder(s.game())
                .gameActionId("102274")
                .ownerId(s.alice().id())
                .controllerId(s.alice().id())
                .attribute(Attributes.ACTING_MINION, s.aliceLasombra().id())
                .attribute(Attributes.SUBJECT, s.aliceLasombra().id())
                .build();
        // Ready Lasombra = aliceLasombra (max 1) + pool gain untitled (max 1) => total 2 < passedBy 3
        assertThat(amici.arguments().getFirst().validate(
                amiciGa, s.aliceLasombra().id() + "=1," + s.alice().id() + "=1")).isTrue();
        assertThat(amici.arguments().getFirst().validate(
                amiciGa, s.alice().id() + "=2")).isFalse();
    }
}
