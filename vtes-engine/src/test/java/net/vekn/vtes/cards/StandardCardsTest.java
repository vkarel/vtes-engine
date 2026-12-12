package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsTest {

    private static Cards standardCards;
    private static GameActionDefinitions cardActionDefs;

    @BeforeAll
    static void initStandardCards() {
        standardCards = StandardCards.create();
        cardActionDefs = StandardGameActions.create(standardCards);
    }

    @Test
    void shouldRegisterTotalStandardCardCount() {
        assertThat(standardCards)
                .extracting("cards", InstanceOfAssertFactories.MAP)
                .hasSize(4212);
        assertThat(StandardGameActions.create().byId("100001").name()).isEqualTo(".44 Magnum");
    }

    @Test
    void shouldRunRegistrarsInOrder() {
        Map<String, Card> cards = new HashMap<>();
        List<String> order = new ArrayList<>();
        StandardCards.runRegistrars(cards, List.of(
                map -> {
                    order.add("first");
                    Card first = CardBuilder.create("test-1").name("First").type("Master").build();
                    map.put(first.id(), first);
                },
                map -> {
                    order.add("second");
                    Card second = CardBuilder.create("test-2").name("Second").type("Action").build();
                    map.put(second.id(), second);
                }));

        assertThat(order).containsExactly("first", "second");
        assertThat(cards).containsOnlyKeys("test-1", "test-2");
    }

    @Test
    void shouldRejectDuplicateCardIdAcrossRegistrars() {
        Map<String, Card> cards = new HashMap<>();
        List<java.util.function.Consumer<Map<String, Card>>> registrars = List.of(
                map -> {
                    Card first = CardBuilder.create("dup-1").name("First").type("Master").build();
                    map.put(first.id(), first);
                },
                map -> {
                    Card duplicate = CardBuilder.create("dup-1").name("Duplicate").type("Master").build();
                    map.put(duplicate.id(), duplicate);
                });

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> StandardCards.runRegistrars(cards, registrars))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dup-1");
    }

    @ParameterizedTest(name = "card {0} ({1}) attributes")
    @CsvSource(
            useHeadersInDisplayName = false,
            nullValues = "NULL",
            value = {
                    // id, name, type, clan, capacity, group, sect, title, city, path, bloodCost, poolCost, convictionCost, burnOption, banned
                    "200001, 'Aabbt Kindred (G2)', Vampire, Ministry, 4, 2, INDEPENDENT, NULL, NULL, NULL, NULL, NULL, NULL, false, false",
                    "201733, 'Aaradhya, The Callous Tyrant (G6)', Vampire, Ventrue, 10, 6, SABBAT, CARDINAL, NULL, 'Power and the Inner Voice', NULL, NULL, NULL, false, false",
                    "100001, '.44 Magnum', Equipment, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, false, false",
                    "100845, 'Govern the Unaligned', Action, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NULL, false, false",
                    "100009, 'Abombwe', Master, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, false",
                    "100020, 'Acrobatics', Combat, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NULL, false, false",
                    "100085, 'Archon Investigation', Master, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, false, false",
                    "100119, 'Awe', 'Action Modifier', NULL, NULL, NULL, NULL, NULL, NULL, NULL, X, NULL, NULL, false, false",
                    "100242, 'Bounty', Master, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, X, NULL, false, false",
                    "101115, 'Living Wood Staff', Equipment, Avenger, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, X, false, false",
                    "100164, 'The Black Beast', Combat, 'Salubri antitribu', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, true, false",
                    "201789, 'Ar\u00edete (G6)', Vampire, Tzimisce, 8, 6, SABBAT, BISHOP, NULL, Caine, NULL, NULL, NULL, false, false",
                    "201791, 'Ca\u00e7ador de Raposas (G7)', Vampire, 'Banu Haqim', 7, 7, SABBAT, ARCHBISHOP, 'Belo Horizonte', Caine, NULL, NULL, NULL, false, false",
                    "102366, 'Porto de Santos', Master, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, false, false",
                    "102391, 'Vial of Zapathasura''s Vitae', Equipment, Ravnos, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, false, false",
                    "101108, 'Lilith''s Blessing', Master, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, false, true"
            })
    void shouldRegisterStandardCardAttributes(
            String id,
            String expectedName,
            String expectedType,
            String expectedClan,
            String expectedCapacity,
            String expectedGroup,
            String expectedSect,
            String expectedTitle,
            String expectedCity,
            String expectedPath,
            String expectedBloodCost,
            String expectedPoolCost,
            String expectedConvictionCost,
            boolean expectedBurnOption,
            boolean expectedBanned) {
        Card card = standardCards.byId(id);
        assertThat(card).isNotNull();
        assertThat(card.name()).isEqualTo(expectedName);
        assertThat(card.get(Card.TYPE)).isEqualTo(expectedType);
        assertThat(card.get(Card.CLAN)).isEqualTo(expectedClan);
        assertThat(card.get(Card.CAPACITY)).isEqualTo(expectedCapacity);
        assertThat(card.get(Card.GROUP)).isEqualTo(expectedGroup);
        assertThat(card.get(Card.SECT)).isEqualTo(expectedSect);
        assertThat(card.get(Card.TITLE)).isEqualTo(expectedTitle);
        assertThat(card.get(Card.CITY)).isEqualTo(expectedCity);
        assertThat(card.get(Card.PATH)).isEqualTo(expectedPath);
        assertThat(card.get(Card.BLOOD_COST)).isEqualTo(expectedBloodCost);
        assertThat(card.get(Card.POOL_COST)).isEqualTo(expectedPoolCost);
        assertThat(card.get(Card.CONVICTION_COST)).isEqualTo(expectedConvictionCost);
        assertThat(card.get(Card.BURN_OPTION)).isEqualTo(expectedBurnOption ? "true" : null);
        assertThat(((CardImpl) card).burnOption()).isEqualTo(expectedBurnOption);
        assertThat(card.isBanned()).isEqualTo(expectedBanned);
    }

    @ParameterizedTest(name = "card {0} should define {1} game action(s)")
    @CsvSource({
            "100020, 2", // Acrobatics: [cel], [CEL]
            "102385, 3", // Meia Lua: [cel][pot] dodge / hand+1, [CEL][POT]
            "102381, 2", // Hálito Negro: [obl] or [tha], [OBL] or [THA]
            "100575, 3", // Donate: modifier/reaction/combat
            "100395, 3", // Concordance: [ser], [dai]+infernal, [DAI]+infernal
            "100878, 4", // Hall of Hades' Court: [dom], [tem] cancel, [TEM] mod/react multiplier
            "100022, 3", // Adhocracy: ani / chi / pot
            "102247, 1"  // Break the Bonds: single multi-discipline action (ani/obf/pre)
    })
    void shouldDefineExpectedGameActionCount(String cardId, int expectedActionCount) {
        assertThat(standardCards.byId(cardId).definedGameActions()).hasSize(expectedActionCount);
    }

    @ParameterizedTest(name = "discipline master {0} -> effects={1}, firstAttr={2}, hasCapacity={3}")
    @CsvSource(
            nullValues = "NULL",
            value = {
                    "100009, 2, NULL, true",  // Abombwe
                    "100070, 2, NULL, true",  // Animalism
                    "100114, 2, NULL, true",  // Auspex
                    "100312, 2, NULL, true",  // Celerity
                    "100342, 2, NULL, true",  // Chimerstry
                    "100521, 2, NULL, true",  // Dementation
                    "100572, 2, NULL, true",  // Dominate
                    "100774, 2, NULL, true",  // Fortitude
                    "101267, 2, NULL, true",  // Necromancy
                    "101310, 2, NULL, true",  // Obfuscate
                    "102277, 2, NULL, true",  // Oblivion
                    "101312, 2, NULL, true",  // Obtenebration
                    "101424, 2, NULL, true",  // Potence
                    "101480, 2, NULL, true",  // Presence
                    "101498, 2, NULL, true",  // Protean
                    "101534, 2, NULL, true",  // Quietus
                    "101728, 2, NULL, true",  // Serpentis
                    "101965, 2, NULL, true",  // Thaumaturgy
                    "102116, 2, NULL, true",  // Vicissitude
                    "101149, 1, Maleficia, false",  // Maleficia (discipline effect only)
                    "101884, 1, Striga, false"      // Striga (discipline effect only)
            })
    void shouldConfigureDisciplineMasterCards(
            String cardId, int expectedEffectCount, String expectedFirstAttr, boolean hasCapacityEffect) {
        GameActionDefinition discDef = cardActionDefs.byId(cardId);
        assertThat(discDef.type()).isEqualTo(GameActionType.MASTER);
        assertThat(discDef.arguments()).hasSize(1);
        assertThat(discDef.arguments().getFirst().name()).isEqualTo(Attributes.TARGET_MINION);

        Card discCard = standardCards.byId(cardId);
        assertThat(discCard.attributeEffects()).hasSize(expectedEffectCount);
        if (expectedFirstAttr != null) {
            assertThat(discCard.attributeEffects().getFirst().attribute()).isEqualTo(expectedFirstAttr);
        }
        if (hasCapacityEffect) {
            assertThat(discCard.attributeEffects().get(1).attribute()).isEqualTo(Attributes.CAPACITY);
        }
    }

    @ParameterizedTest(name = "action {0} ({1}) assignable to {2} -> {3}")
    @CsvSource({
            "100009, MASTER, alice, true",
            "100018, MASTER, alice, true",
            "102018, MASTER, alice, true",
            "102309, ACTION, caineMinion, true",
            "102309, ACTION, princeMinion, false",
            "100001, ACTION, caineMinion, true",
            "100001, ACTION, allyMinion, true",
            "102367, ACTION, caineMinion, true",
            "102385, COMBAT, caineMinion, false",
            "100020, COMBAT, caineMinion, true",
            "100020_2, COMBAT, caineMinion, true",
            "102137, REACTION, princeMinion, true",
            "101886, USE, imbuedMinion, true",
            "101886, USE, caineMinion, false",
            "100322, REACTION, imbuedMinion, false",
            "100395, ACTION, ministryMinion, true",
            "100395, ACTION, caineMinion, false",
            "100395_2, ACTION, caineMinion, false",
            "100878, MODIFIER, princeMinion, true",
            "102383, ACTION, caineMinion, false",
            "101115, ACTION, caineMinion, false",
            "101115, ACTION, imbuedMinion, false"
    })
    void shouldEvaluateCardActionAssignability(
            String actionId, GameActionType expectedType, String subjectKey, boolean expectedAssignable) {
        Fixture fx = Fixture.create();
        GameActionDefinition def = cardActionDefs.byId(actionId);
        assertThat(def.type()).isEqualTo(expectedType);
        assertThat(def.isAssignable(fx.game, fx.subject(subjectKey))).isEqualTo(expectedAssignable);
    }

    @Test
    void shouldEvaluateUsabilityAcrossGameWindows() {
        Fixture fx = Fixture.create();
        Game game = fx.game;
        GameView gameView = fx.gameView;
        PlayerView alice = fx.alice;
        PlayerView bob = fx.bob;

        // Masters: phase + active player + master actions + pool + controlled minion requirement
        GameActionDefinition abombwe = cardActionDefs.byId("100009");
        GameActionDefinition achingBeauty = cardActionDefs.byId("100018");
        GameActionDefinition absolution = cardActionDefs.byId("100012");
        gameView.setActivePlayer(alice.id());
        gameView.setPhase(Phase.MASTER);
        assertThat(abombwe.isUsable(game, alice)).isTrue();
        assertThat(abombwe.isUsable(game, bob)).isFalse();
        alice.set(Attributes.MASTER_ACTIONS, 0);
        assertThat(abombwe.isUsable(game, alice)).isFalse();
        alice.set(Attributes.MASTER_ACTIONS, 1);
        assertThat(achingBeauty.isUsable(game, alice)).isTrue();
        assertThat(achingBeauty.isUsable(game, bob)).isFalse();
        assertThat(absolution.isUsable(game, alice)).isFalse();

        // Out-of-turn master: usable for non-active player holding priority and master action during active blood hunt
        gameView.setActivePlayer(bob.id());
        ReferendumView tempBloodHunt = StandardGameActions.startBloodHuntReferendum(game, fx.princeMinion, bob.id());
        assertThat(absolution.isUsable(game, alice)).isFalse();
        gameView.setPriorityPlayer(alice.id());
        assertThat(absolution.isUsable(game, alice)).isTrue();
        alice.set(Attributes.MASTER_ACTIONS, 0);
        assertThat(absolution.isUsable(game, alice)).isFalse();
        alice.set(Attributes.MASTER_ACTIONS, 1);
        gameView.setPriorityPlayer(null);
        gameView.clearCurrentReferendum();
        game.removeEntity(tempBloodHunt.id());
        gameView.setActivePlayer(alice.id());

        // Minion phase: Actions, Equipment, Allies
        gameView.setPhase(Phase.MINION);
        assertThat(abombwe.isUsable(game, alice)).isFalse();
        assertThat(cardActionDefs.byId("102309").isUsable(game, fx.caineMinion)).isTrue();
        assertThat(cardActionDefs.byId("100001").isUsable(game, fx.allyMinion)).isTrue();
        assertThat(cardActionDefs.byId("102367").isUsable(game, fx.caineMinion)).isTrue();

        // Combat window
        GameActionDefinition acrobatics = cardActionDefs.byId("100020");
        assertThat(acrobatics.isUsable(game, fx.caineMinion)).isFalse();
        CombatView tempCombat = CombatView.builder(game)
                .actingMinionId(fx.caineMinion.id())
                .defendingMinionId(fx.ministryMinion.id())
                .build();
        gameView.setCurrentCombat(tempCombat.id());
        gameView.setWindow(GameWindow.COMBAT_BEFORE_RANGE);
        assertThat(acrobatics.isUsable(game, fx.caineMinion)).isFalse();
        tempCombat.setStep(net.vekn.vtes.enums.CombatStep.GAIN_ADDITIONAL_STRIKE);
        gameView.setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
        assertThat(acrobatics.isUsable(game, fx.caineMinion)).isTrue();
        assertThat(acrobatics.isUsable(game, fx.princeMinion)).isFalse();
        gameView.clearCurrentCombat();
        game.removeEntity(tempCombat.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Reaction window
        GameActionDefinition wake = cardActionDefs.byId("102137");
        assertThat(wake.isUsable(game, fx.princeMinion)).isFalse();
        ActionView reactAction = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(fx.ministryMinion.id())
                .actingPlayerId(bob.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(alice.id()))
                .argument(Attributes.TARGET_PLAYER, alice.id())
                .build();
        gameView.set(Attributes.CURRENT_ACTION, reactAction.id());
        reactAction.set(Attributes.CURRENT_BLOCKING_PLAYER, alice.id());
        reactAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        reactAction.set(Attributes.IMPULSE_PLAYER, alice.id());
        gameView.setWindow(GameWindow.REACTION_WINDOW);
        assertThat(wake.isUsable(game, fx.princeMinion)).isTrue();
        assertThat(wake.isUsable(game, fx.caineMinion)).isFalse();
        gameView.clearCurrentAction();
        game.removeEntity(reactAction.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Action modifier window
        GameActionDefinition hallOfHades = cardActionDefs.byId("100878");
        assertThat(hallOfHades.isUsable(game, fx.princeMinion)).isFalse();
        ActionView modAction = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(fx.princeMinion.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(bob.id()))
                .argument(Attributes.TARGET_PLAYER, bob.id())
                .build();
        gameView.set(Attributes.CURRENT_ACTION, modAction.id());
        modAction.set(Attributes.CURRENT_BLOCKING_PLAYER, bob.id());
        modAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        modAction.set(Attributes.IMPULSE_PLAYER, alice.id());
        gameView.setWindow(GameWindow.ACTION_DECLARATION);
        // Hall of Hades' Court [dom] is only usable during polling of a political action (not on a bleed)
        assertThat(hallOfHades.isUsable(game, fx.princeMinion)).isFalse();
        assertThat(cardActionDefs.byId("100878:multiplier_mod").isUsable(game, fx.princeMinion)).isFalse();
        gameView.clearCurrentAction();
        game.removeEntity(modAction.id());
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        // Multi-clan master requires both clans controlled
        gameView.setPhase(Phase.MASTER);
        assertThat(cardActionDefs.byId("102018").isUsable(game, alice)).isFalse();
    }

    @Test
    void shouldMarkExactGrappleAndAimKeywordCards() {
        List<String> grappleIds = standardCards.all().stream()
                .filter(Card::isGrapple)
                .map(Card::id)
                .toList();
        assertThat(grappleIds).containsExactlyInAnyOrder(
                "102373", // Chave de Braço
                "100850", // Grasp of the Python
                "100959", // Immortal Grapple
                "101209", // Mighty Grapple
                "101771"  // Shoulder Drop
        );

        List<String> aimIds = standardCards.all().stream()
                .filter(Card::isAim)
                .map(Card::id)
                .toList();
        assertThat(aimIds).containsExactlyInAnyOrder(
                "101938", // Target Hand
                "101939", // Target Head
                "101940", // Target Leg
                "101941", // Target Retainer
                "101942"  // Target Vitals
        );
    }

    @Test
    void shouldMatchSubtypesCaseInsensitivelyAndAcrossCommaSeparatedLists() {
        Card multi = CardBuilder.create("sub-multi")
                .name("Test Multi Subtype")
                .type("Master")
                .subtype("Unique, Contract, Location")
                .build();
        Card none = CardBuilder.create("sub-none")
                .name("Test No Subtype")
                .type("Master")
                .build();

        assertThat(multi.hasSubtype("Contract")).isTrue();
        assertThat(multi.hasSubtype("contract")).isTrue();
        assertThat(multi.hasSubtype("  LOCATION  ")).isTrue();
        assertThat(multi.hasSubtype("Unique")).isTrue();
        assertThat(multi.hasSubtype("Animal")).isFalse();
        assertThat(multi.hasSubtype("")).isFalse();
        assertThat(multi.hasSubtype(null)).isFalse();
        assertThat(none.hasSubtype("Contract")).isFalse();
    }

    @Test
    void shouldMarkExactSubtypesCirclesContractsAndLibraryPaths() {
        List<String> animalRetainerIds = standardCards.all().stream()
                .filter(c -> "Retainer".equals(c.get(Card.TYPE)) && c.hasSubtype("Animal"))
                .map(Card::id)
                .toList();
        assertThat(animalRetainerIds).containsExactlyInAnyOrder(
                "100568", "102317", "100593", "100626", "102249", "100956", "101017",
                "101254", "101340", "101545", "101550", "101914", "102191");

        List<String> wraithIds = standardCards.all().stream()
                .filter(c -> c.hasSubtype("Wraith"))
                .map(Card::id)
                .toList();
        assertThat(wraithIds).containsExactlyInAnyOrder(
                "100044", "100254", "100331", "100634", "100719", "102322", "100823",
                "100832", "102327", "101182", "102386", "101264", "101419", "101519",
                "102292", "102296", "101853", "102053", "102107");

        List<String> mageIds = standardCards.all().stream()
                .filter(c -> c.hasSubtype("Mage"))
                .map(Card::id)
                .toList();
        assertThat(mageIds).containsExactlyInAnyOrder(
                "101194", "101272", "101329", "101337", "101750",
                "101930", "101937", "101963", "102103");

        List<String> zombieIds = standardCards.all().stream()
                .filter(c -> c.hasSubtype("Zombie"))
                .map(Card::id)
                .toList();
        assertThat(zombieIds).containsExactlyInAnyOrder(
                "102286", "102293", "102324", "102326",
                "101563", "102304", "101751", "102210");

        List<String> contractIds = standardCards.all().stream()
                .filter(c -> c.hasSubtype("Contract"))
                .map(Card::id)
                .toList();
        assertThat(contractIds).containsExactlyInAnyOrder(
                "100355", "100420", "100546", "100880", "100884", "101487");

        assertThat(standardCards.all().stream().filter(c -> c.hasSubtype("Chicago")).map(Card::id).toList())
                .containsExactlyInAnyOrder("200170", "200697", "200814", "201359", "201378");
        assertThat(standardCards.all().stream().filter(c -> c.hasSubtype("Kiev")).map(Card::id).toList())
                .containsExactlyInAnyOrder("200319", "200497", "200799", "201105", "201459");
        assertThat(standardCards.all().stream().filter(c -> c.hasSubtype("Budapest")).map(Card::id).toList())
                .containsExactlyInAnyOrder("200021", "200370", "200487", "201453", "201508");
        assertThat(standardCards.all().stream().filter(c -> c.hasSubtype("Torrance")).map(Card::id).toList())
                .containsExactlyInAnyOrder("200628", "200652", "200755", "200936", "201389");
        assertThat(standardCards.all().stream().filter(c -> c.hasSubtype("Mexico City")).map(Card::id).toList())
                .containsExactlyInAnyOrder("200592", "200593");

        List<Card> libraryPathCards = standardCards.all().stream()
                .filter(c -> !c.isCrypt() && c.get(Card.PATH) != null)
                .toList();
        assertThat(libraryPathCards).hasSize(38);
        assertThat(libraryPathCards.stream()
                .filter(c -> "Death and the Soul".equals(c.get(Card.PATH)))
                .map(Card::id)
                .toList())
                .containsExactlyInAnyOrder(
                        "102311", "102313", "102314", "102322", "102324", "102325",
                        "102326", "102327", "102332", "102335", "102381");
    }

    @Test
    void shouldMarkExactAnarchRequiringBaronRequiringAndAnarchMakingLibraryCards() {
        // Multi-sect helper behavior
        Card dualSect = standardCards.byId("101567"); // Reckless Agitation (Independent or Anarch)
        assertThat(dualSect.hasSect(Sect.INDEPENDENT)).isTrue();
        assertThat(dualSect.hasSect(Sect.ANARCH)).isTrue();
        assertThat(dualSect.hasSect(Sect.CAMARILLA)).isFalse();
        assertThat(dualSect.hasSect(null)).isFalse();

        // Exactly 91 library cards require an Anarch (82 requiring Anarch + 9 requiring Baron)
        List<Card> requiringAnarch = standardCards.all().stream()
                .filter(Card::requiresAnarch)
                .toList();
        assertThat(requiringAnarch).hasSize(91);
        assertThat(requiringAnarch).noneMatch(Card::isCrypt);

        // Verify the 4 Independent-or-Anarch cards are included
        assertThat(requiringAnarch.stream().map(Card::id).toList())
                .contains("100132", "100387", "100790", "101567");

        // Verify all 9 Baron-requiring cards count as requiring an Anarch (per LSJ 20050128)
        assertThat(requiringAnarch.stream().map(Card::id).toList())
                .contains("102218", "100320", "102246", "100638", "101324",
                        "102230", "101377", "101631", "101915");

        // Exactly 5 library cards make a vampire Anarch (for Powerbase: Los Angeles)
        List<String> makesAnarchIds = standardCards.all().stream()
                .filter(Card::makesAnarch)
                .map(Card::id)
                .toList();
        assertThat(makesAnarchIds).containsExactlyInAnyOrder(
                "100057", // Anarch Secession
                "100798", // Galaric's Legacy
                "100840", // Go Anarch
                "101704", // Seattle Committee
                "102049"  // Twilight Camp
        );

        // Previous false positives and non-qualifying cards must NOT match
        for (String nonQualifying : List.of("100051", "100054", "100807", "100229", "101575", "102196")) {
            Card c = standardCards.byId(nonQualifying);
            assertThat(c.requiresAnarch()).as("requiresAnarch for %s", nonQualifying).isFalse();
            assertThat(c.makesAnarch()).as("makesAnarch for %s", nonQualifying).isFalse();
        }
    }

    private record Fixture(
            Game game,
            GameView gameView,
            PlayerView alice,
            PlayerView bob,
            MinionView caineMinion,
            MinionView princeMinion,
            MinionView ministryMinion,
            View imbuedMinion,
            View allyMinion) {

        View subject(String key) {
            return switch (key) {
                case "alice" -> alice;
                case "bob" -> bob;
                case "caineMinion" -> caineMinion;
                case "princeMinion" -> princeMinion;
                case "ministryMinion" -> ministryMinion;
                case "imbuedMinion" -> imbuedMinion;
                case "allyMinion" -> allyMinion;
                default -> throw new IllegalArgumentException("Unknown subject key: " + key);
            };
        }

        static Fixture create() {
            Card caineVampCard = standardCards.byId("201789");
            Card princeCard = standardCards.byId("200106");
            Card imbuedCard = standardCards.byId("200102");
            Card ministryCard = standardCards.byId("200001");
            Card allyTemplate = CardBuilder.create("a_test").name("Test Ally").type("Ally").build();

            Cards repo = new CardsRepository(Map.of(
                    caineVampCard.id(), caineVampCard,
                    princeCard.id(), princeCard,
                    imbuedCard.id(), imbuedCard,
                    ministryCard.id(), ministryCard,
                    allyTemplate.id(), allyTemplate));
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

            return new Fixture(
                    game,
                    gameView,
                    alice,
                    bob,
                    game.getView(vCaineId, MinionView.class),
                    game.getView(vPrinceId, MinionView.class),
                    game.getView(vMinId, MinionView.class),
                    game.getView(imbId),
                    game.getView(allyId));
        }
    }
}
