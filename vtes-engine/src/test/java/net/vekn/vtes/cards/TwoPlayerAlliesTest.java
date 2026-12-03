package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * End-to-end tests for Batch AER-2 Ally cards in {@code two-player-allowed-cards.txt}.
 */
class TwoPlayerAlliesTest {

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

    private static void passCancelWindowIfOpen(Table t) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 6) {
            UUID priorityId = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElse(null);
            if (priorityId == null) {
                break;
            }
            UUID extId = priorityId.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(extId, ChooseGameAction.builder()
                    .gameId(t.game().id()).playerId(priorityId)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).subjectId(priorityId).build());
            t.game().handleAllEvents();
        }
    }

    private static void resolveUnblockedAction(Table t) {
        passCancelWindowIfOpen(t);
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
    }

    private static Entity createVampire(Table t, String clan, String disc, String path, PlayerView owner) {
        Card card = t.env().cards().all().stream()
                .filter(c -> c.isVampire()
                        && (clan == null || clan.equalsIgnoreCase(c.get(Card.CLAN)))
                        && (disc == null || c.get(disc.toLowerCase()) != null || c.get(disc.toUpperCase()) != null)
                        && (path == null || path.equalsIgnoreCase(c.get(Card.PATH))))
                .findFirst()
                .orElseThrow();
        Entity e = EntityUtils.card(card.id(), Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, "6");
        t.game().registerEntity(e);
        return e;
    }

    private static Entity createReadyAlly(Table t, String cardId, int life, int strength, int bleed, PlayerView owner) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.LIFE, Integer.toString(life));
        e.set(Attributes.STRENGTH, Integer.toString(strength));
        e.set(Attributes.BLEED_AMOUNT, Integer.toString(bleed));
        t.game().registerEntity(e);
        return e;
    }

    @Test
    void politicalAllyHasThreeBleedAndCostsTwoPool() {
        Table t = createTable();
        Entity ventrue = createVampire(t, "Ventrue", null, null, t.alice());
        Entity politicalAlly = EntityUtils.card("101411", Region.HAND, t.alice().id(), t.alice().id());
        t.game().registerEntity(politicalAlly);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101411").subjectId(ventrue.id()).providerId(politicalAlly.id()).build());
        t.game().handleAllEvents();
        resolveUnblockedAction(t);

        assertThat(t.alice().pool()).isEqualTo(18);
        View allyView = t.game().getView(politicalAlly.id());
        assertThat(allyView.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(allyView.optionalInteger(Attributes.BLEED_AMOUNT, 0)).isEqualTo(3);
    }

    @Test
    void doubleDeuceHasStealthAndHealsInUnlockWhenDamaged() {
        Table t = createTable();
        Entity doubleDeuce = createReadyAlly(t, "102220", 2, 1, 1, t.alice());
        doubleDeuce.set(Attributes.STEALTH, "1");
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(doubleDeuce.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(1);
        resolveUnblockedAction(t);
        assertThat(t.bob().pool()).isEqualTo(19);

        // Unlock phase heal trigger: 2 life -> 3 life (max)
        t.game().queue().pushFirst(Events.switchPhase(Phase.UNLOCK));
        t.game().handleAllEvents();
        assertThat(t.game().getView(doubleDeuce.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void fortySeventhStreetRoyalsBurnsToReduceBleedByThree() {
        Table t = createTable();
        Entity bleeder = createVampire(t, null, null, null, t.alice());
        bleeder.set(Attributes.BLEED_AMOUNT, "4");
        Entity royals = createReadyAlly(t, "102217", 2, 1, 0, t.bob());
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(bleeder.id()).build());
        t.game().handleAllEvents();

        // Alice passes impulse so Bob has impulse to react
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Bob burns 47th Street Royals to reduce bleed by 3
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102217:reduce_bleed").subjectId(t.bob().id()).providerId(royals.id()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);

        assertThat(t.game().getView(royals.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);

        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        assertThat(t.bob().pool()).isEqualTo(19);
    }

    @Test
    void cityStarTaxiGrantsRavnosStealthAndCombatManeuverAndOneRStrike() {
        Table t = createTable();
        Entity ravnos = createVampire(t, "Ravnos", null, null, t.alice());
        Entity taxi = createReadyAlly(t, "102234", 2, 0, 0, t.alice());
        Entity defender = createVampire(t, null, null, null, t.bob());
        t.game().reconcile();

        // 1. Lock City Star Taxi to give Ravnos +1 stealth on bleed
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(ravnos.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102234:stealth").subjectId(ravnos.id()).providerId(taxi.id()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);

        assertThat(t.game().getView(taxi.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        resolveUnblockedAction(t);

        // 2. City Star Taxi in combat has 1 optional maneuver and 1R strike
        t.game().getView(taxi.id()).set(Attributes.LOCKED, false);
        CombatView combat = CombatView.createStandalone(t.game(), taxi.id(), defender.id());
        combat.setImpulsePlayer(t.alice().id());

        // BEFORE_RANGE -> DETERMINE_RANGE
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        assertThat(combat.step()).isEqualTo(CombatStep.DETERMINE_RANGE);
        assertThat(combat.availableManeuverGrants(taxi.id())).isNotEmpty();

        // DETERMINE_RANGE -> BEFORE_STRIKES -> CHOOSE_STRIKES
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElse(t.alice().id());
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.SPECIAL).strikeDefinitionId("102234:combat").build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        while (t.game().view().currentCombat().isPresent()
                && combat.step() == CombatStep.DAMAGE_RESOLUTION) {
            UUID imp = combat.impulsePlayerId().orElse(t.bob().id());
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        assertThat(t.game().getView(defender.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void vagabondMysticCannotBlockVampiresAndLocksToHealDamagedAlly() {
        Table t = createTable();
        Entity vampire = createVampire(t, null, null, null, t.alice());
        Entity mystic = createReadyAlly(t, "102087", 2, 0, 0, t.bob());
        Entity damagedRoyals = createReadyAlly(t, "102217", 1, 1, 0, t.bob());
        t.game().reconcile();

        // Vagabond Mystic cannot block a vampire's bleed
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(vampire.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(mystic.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        t.game().input().receive(t.bobExt(), DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Lock Vagabond Mystic to heal damaged ally (+1 life)
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102087:heal_ally").subjectId(t.bob().id()).providerId(mystic.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_MINION).value(damagedRoyals.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(mystic.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().getView(damagedRoyals.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
    }

    @Test
    void heartrenderRemovesItselfToBurnNonWraithNonZombieAllyOrRetainer() {
        Table t = createTable();
        Entity heartrender = createReadyAlly(t, "102327", 1, 1, 1, t.alice());
        Entity bobMortal = createReadyAlly(t, "101411", 1, 0, 3, t.bob());
        Entity bobZombie = createReadyAlly(t, "102293", 1, 1, 1, t.bob());
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102327:burn_ally_or_retainer").subjectId(heartrender.id())
                .providerId(heartrender.id()).build());
        t.game().handleAllEvents();

        // Zombie cannot be targeted
        assertThatThrownBy(() -> {
            t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                    .gameId(t.game().id()).playerId(t.alice().id())
                    .argumentName(Attributes.TARGET_CARD).value(bobZombie.id().toString()).build());
            t.game().handleAllEvents();
        }).isInstanceOf(EngineInvalidArgumentException.class);

        // Mortal ally can be targeted; +1 stealth
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(bobMortal.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindowIfOpen(t);

        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        resolveUnblockedAction(t);

        assertThat(t.game().getView(heartrender.id(), CardView.class).region()).isEqualTo(Region.REMOVED);
        assertThat(t.game().getView(bobMortal.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void boneShamblerCannotHaveEquipmentOrRetainersAndGainsBleedBonuses() {
        Table t = createTable();
        Entity hecata = createVampire(t, "Hecata", null, null, t.alice());
        Entity shambler1 = createReadyAlly(t, "102293", 1, 1, 1, t.alice());
        shambler1.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
        Entity shambler2 = createReadyAlly(t, "102293", 1, 1, 1, t.alice());
        Entity owlInHand = EntityUtils.card("101340", Region.HAND, t.alice().id(), t.alice().id());
        t.game().registerEntity(owlInHand);
        t.game().reconcile();

        // Bone Shambler cannot employ Retainers
        assertThat(t.game().getView(shambler1.id()).usableGameActions())
                .noneMatch(a -> "101340".equals(a.id()));

        // Bone Shambler bleeds, locks another Bone Shambler (+1 bleed), and burns 1 Hecata blood (+1 bleed)
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(shambler1.id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102293:lock_shambler").subjectId(shambler1.id()).providerId(shambler1.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(shambler2.id().toString()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102293:burn_hecata_blood").subjectId(shambler1.id()).providerId(shambler1.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(hecata.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(shambler2.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().getView(hecata.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(3);

        resolveUnblockedAction(t);
        assertThat(t.bob().pool()).isEqualTo(17);
    }

    @Test
    void theVozhdOfSofiaBurnsAllyOrRetainerOnRecruitStrikesForThreeRAndDiscardsInUnlock() {
        Table t = createTable();
        Entity tzimisce = createVampire(t, "Tzimisce", null, null, t.alice());
        Entity fodder = createReadyAlly(t, "101411", 1, 0, 3, t.alice());
        Entity sofia = EntityUtils.card("102267", Region.HAND, t.alice().id(), t.alice().id());
        sofia.set(Attributes.INDEX, "0");
        Entity discardAlly = EntityUtils.card("101411", Region.HAND, t.alice().id(), t.alice().id());
        discardAlly.set(Attributes.INDEX, "1");
        Entity defender = createVampire(t, null, null, null, t.bob());
        t.game().registerEntity(sofia);
        t.game().registerEntity(discardAlly);
        t.game().reconcile();

        // Recruit The Vozhd of Sofia and burn fodder ally
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102267").subjectId(tzimisce.id()).providerId(sofia.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(fodder.id().toString()).build());
        t.game().handleAllEvents();
        resolveUnblockedAction(t);

        assertThat(t.alice().pool()).isEqualTo(17);
        assertThat(t.game().getView(fodder.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(sofia.id(), CardView.class).region()).isEqualTo(Region.UNCONTROLLED);

        // Move Sofia to READY with 2 life remaining and test Unlock discard for +2 life
        t.game().getView(sofia.id()).moveTo(Region.READY);
        t.game().getView(sofia.id()).set(Attributes.LIFE, 2);
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102267:discard_for_life").subjectId(t.alice().id()).providerId(sofia.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(discardAlly.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(discardAlly.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(sofia.id()).optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Combat: Sofia has 3R special strike
        CombatView combat = CombatView.createStandalone(t.game(), sofia.id(), defender.id());
        combat.setImpulsePlayer(t.alice().id());
        while (combat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElse(t.alice().id());
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.SPECIAL).strikeDefinitionId("102267:combat").build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        while (t.game().view().currentCombat().isPresent()
                && combat.step() == CombatStep.DAMAGE_RESOLUTION) {
            UUID imp = combat.impulsePlayerId().orElse(t.bob().id());
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        assertThat(t.game().getView(defender.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void theVozhdOfJuizDeForaBurnsOnRecruitPlaysBasicAniUsingLifeAndStealsBloodOncePerUnlock() {
        Table t = createTable();
        Entity tzimisce = createVampire(t, "Tzimisce", null, null, t.alice());
        Entity fodder = createReadyAlly(t, "101411", 1, 0, 3, t.alice());
        Entity vozhdInHand = EntityUtils.card("102364", Region.HAND, t.alice().id(), t.alice().id());
        vozhdInHand.set(Attributes.INDEX, "0");
        Entity ravenSpy = EntityUtils.card("101550", Region.HAND, t.alice().id(), t.alice().id());
        ravenSpy.set(Attributes.INDEX, "1");
        Entity govern = EntityUtils.card("100856", Region.HAND, t.alice().id(), t.alice().id());
        govern.set(Attributes.INDEX, "2");
        t.game().registerEntity(vozhdInHand);
        t.game().registerEntity(ravenSpy);
        t.game().registerEntity(govern);
        t.game().reconcile();

        // Recruit Vozhd of Juiz de Fora and burn fodder ally
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102364").subjectId(tzimisce.id()).providerId(vozhdInHand.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(fodder.id().toString()).build());
        t.game().handleAllEvents();
        resolveUnblockedAction(t);

        assertThat(t.alice().pool()).isEqualTo(17);
        assertThat(t.game().getView(fodder.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);

        // Move Vozhd to READY (5 life) and verify play-as-vampire rules
        View vozhdView = t.game().getView(vozhdInHand.id());
        vozhdView.moveTo(Region.READY);
        vozhdView.set(Attributes.LOCKED, false);
        t.game().reconcile();

        // Not a vampire outside card play
        assertThat(CardRequirements.isVampire().test(t.game(), vozhdView)).isFalse();
        // Can play basic [ani] Raven Spy, cannot play superior [ANI] Raven Spy or [dom] Govern the Unaligned
        View ravenSpyView = t.game().getView(ravenSpy.id());
        View governView = t.game().getView(govern.id());
        var usableRavenSpyActions = t.env().cards().byId("101550").gameActions(t.game())
                .filter(d -> d.isAssignable(t.game(), vozhdView)
                        && d.isUsable(t.game(), ravenSpyView, vozhdView))
                .toList();
        assertThat(usableRavenSpyActions).hasSize(1);
        assertThat(t.env().cards().byId("100856").gameActions(t.game())
                .anyMatch(d -> d.isAssignable(t.game(), vozhdView)
                        && d.isUsable(t.game(), governView, vozhdView)))
                .isFalse();

        // Play Raven Spy (costs 1 blood -> paid from Vozhd's life: 5 -> 4)
        String ravenSpyActionId = usableRavenSpyActions.getFirst().id();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(ravenSpyActionId).subjectId(vozhdInHand.id()).providerId(ravenSpy.id()).build());
        t.game().handleAllEvents();
        resolveUnblockedAction(t);

        assertThat(t.game().getView(ravenSpy.id()).isInPlay()).isTrue();
        assertThat(vozhdView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);

        // Damage Vozhd further to 2 life and move Tzimisce to TORPOR; test Unlock blood steal once
        vozhdView.set(Attributes.LIFE, 2);
        t.game().getView(tzimisce.id()).moveTo(Region.TORPOR);
        t.game().view().set(Attributes.PHASE, Phase.UNLOCK);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE);
        t.game().reconcile();

        assertThat(t.alice().usableGameActions())
                .extracting(d -> d.id())
                .contains("102364:steal_blood");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102364:steal_blood").subjectId(t.alice().id()).providerId(vozhdInHand.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(tzimisce.id().toString()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("2").build());
        t.game().handleAllEvents();

        assertThat(vozhdView.optionalInteger(Attributes.LIFE, 0)).isEqualTo(4);
        assertThat(t.game().getView(tzimisce.id()).optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Cannot steal blood a second time during the same Unlock phase even though life (4) < 5
        assertThat(t.alice().usableGameActions())
                .extracting(d -> d.id())
                .doesNotContain("102364:steal_blood");
    }
}
