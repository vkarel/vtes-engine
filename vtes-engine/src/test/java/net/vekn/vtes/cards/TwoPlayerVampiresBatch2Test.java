package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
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
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Unit and integration tests for Batch V-2 (12 Crypt Vampires from {@code two-player-allowed-cards.txt}).
 */
class TwoPlayerVampiresBatch2Test {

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

    private static Entity registerReadyVampire(Table t, String cardId, PlayerView owner) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, "6");
        t.game().registerEntity(e);
        return e;
    }

    @Test
    void frauSchadelGetsStealthOnRecruitAndEmployOnly() {
        Table t = createTable();
        Entity frau = registerReadyVampire(t, "201752", t.alice());
        Entity ally = EntityUtils.card("102087", Region.HAND, t.alice().id(), t.alice().id());
        ally.set(Attributes.INDEX, "0");
        t.game().registerEntity(ally);
        t.game().reconcile();

        // Recruit ally: 1 base stealth + 1 Frau Schädel = 2
        String recruitId = t.env().cards().byId("102087").gameActions(t.game()).findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(recruitId).subjectId(frau.id()).providerId(ally.id()).build());
        t.game().handleAllEvents();
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, ChooseGameAction.builder()
                    .gameId(t.game().id()).playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).subjectId(prio).build());
            t.game().handleAllEvents();
        }

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.stealth()).isEqualTo(2);
    }

    @Test
    void dowagerOluwafunmilayoAndAzucenaModifyInterceptByActionAndBlocker() {
        Table t = createTable();
        // Bob has Dowager (201545), Oluwafunmilayo (201656), Azucena (201710, cap 5)
        Entity dowager = registerReadyVampire(t, "201545", t.bob());
        Entity oluwa = registerReadyVampire(t, "201656", t.bob());
        Entity azucena = registerReadyVampire(t, "201710", t.bob());
        // Alice has younger Lasombra (cap 3: 201709) and older Lasombra (cap 8: 201716)
        Entity youngLasombra = registerReadyVampire(t, "201709", t.alice());
        Entity oldLasombra = registerReadyVampire(t, "201716", t.alice());
        t.game().reconcile();

        // 1. Directed bleed by youngLasombra -> Dowager gets +1 intercept, Azucena gets +1 intercept
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(youngLasombra.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(dowager.id()).build());
        t.game().handleAllEvents();

        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.intercept()).isEqualTo(1);
        bleed.set(Attributes.BLOCKING_MINION, azucena.id());
        assertThat(bleed.intercept()).isEqualTo(1);

        // Switch actor to older Lasombra (cap 8 > Azucena's cap 5) -> Azucena gets -1 (floored at 0)
        bleed.set(Attributes.ACTING_MINION, oldLasombra.id());
        azucena.set(Attributes.INTERCEPT, "2");
        assertThat(bleed.intercept()).isEqualTo(1);

        // 2. Political action -> Oluwafunmilayo gets +1 intercept, Dowager gets 0 (undirected)
        Entity krc = EntityUtils.card("101053", Region.HAND, t.alice().id(), t.alice().id());
        krc.set(Attributes.INDEX, "0");
        t.game().registerEntity(krc);
        t.game().removeEntity(bleed.id());
        t.game().view().set(Attributes.CURRENT_ACTION, (UUID) null);
        t.game().view().set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();

        String polId = t.env().cards().byId("101053").gameActions(t.game()).findFirst().orElseThrow().id();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(polId).subjectId(oldLasombra.id()).providerId(krc.id()).build());
        t.game().handleAllEvents();
        // Cancel window if open
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID prio = t.game().view().optionalId(Attributes.PRIORITY_PLAYER).orElseThrow();
            UUID ext = prio.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(ext, ChooseGameAction.builder()
                    .gameId(t.game().id()).playerId(prio)
                    .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).subjectId(prio).build());
            t.game().handleAllEvents();
        }
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(oluwa.id()).build());
        t.game().handleAllEvents();

        ActionView pol = t.game().view().currentAction().orElseThrow();
        assertThat(pol.intercept()).isEqualTo(1);
        pol.set(Attributes.BLOCKING_MINION, dowager.id());
        assertThat(pol.intercept()).isEqualTo(0);
    }

    @Test
    void osvaldoGetsPlusOneBleedWhenTargetControlsToreadorOrVentrue() {
        Table t = createTable();
        Entity osvaldo = registerReadyVampire(t, "201767", t.alice());
        Entity brujah = registerReadyVampire(t, "201658", t.bob());
        t.game().reconcile();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(osvaldo.id()).build());
        t.game().handleAllEvents();

        // Bob only controls Brujah -> base bleed 1
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(1);

        // Add a Ventrue controlled by Bob -> +1 bleed (2)
        Entity ventrue = registerReadyVampire(t, "201529", t.bob());
        t.game().reconcile();
        assertThat(t.game().view().currentAction().orElseThrow().bleedAmount()).isEqualTo(2);
        assertThat(brujah).isNotNull();
        assertThat(ventrue).isNotNull();
    }

    @Test
    void kevinJacksonAndRagnarNordstromStrengthAndAlgirdasAndRagnarCostModifiers() {
        Table t = createTable();
        Entity kevin = registerReadyVampire(t, "201629", t.alice()); // Kevin Jackson
        Entity brujah = registerReadyVampire(t, "201658", t.bob()); // Saku (Brujah)
        Entity ragnar = registerReadyVampire(t, "201660", t.alice()); // Ragnar (cap 8)
        Entity algirdas = registerReadyVampire(t, "201738", t.bob()); // Algirdas (cap 7)
        Entity youngVamp = registerReadyVampire(t, "201709", t.bob()); // cap 3
        t.game().reconcile();

        // Kevin vs Brujah: both get +1 strength (base 1 -> 2)
        CombatView kevinCombat = CombatView.createStandalone(t.game(), kevin.id(), brujah.id());
        assertThat(kevinCombat.effectiveStrength(kevin.id())).isEqualTo(2);
        assertThat(kevinCombat.effectiveStrength(brujah.id())).isEqualTo(2);

        // Ragnar vs younger vampire (cap 3 < cap 8): Ragnar gets +1 strength
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(kevinCombat.id());
        CombatView ragnarCombat = CombatView.createStandalone(t.game(), ragnar.id(), youngVamp.id());
        assertThat(ragnarCombat.effectiveStrength(ragnar.id())).isEqualTo(2);

        // Ragnar [pro] blood discount (-1)
        Card proCard = t.env().cards().all().stream()
                .filter(c -> c.get(Disciplines.PROTEAN) != null && c.get(Card.BLOOD_COST) != null)
                .findFirst()
                .orElseThrow();
        var ragnarCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), proCard, null, GameActionType.ACTION,
                t.game().getView(ragnar.id()), t.alice(), null, 1, 0, 0, 0));
        assertThat(ragnarCost.bloodCost()).isEqualTo(0);

        // Algirdas vs younger vampire: strike cards cost opposing younger vampire +1 blood
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(ragnarCombat.id());
        CombatView algirdasCombat = CombatView.createStandalone(t.game(), algirdas.id(), youngVamp.id());
        Card strikeCard = t.env().cards().all().stream()
                .filter(c -> c.definedCombatEffectDefinitions().stream()
                        .anyMatch(d -> d.strikeDefinition().isPresent()))
                .findFirst()
                .orElseThrow();
        var youngStrikeCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), strikeCard, null, GameActionType.COMBAT,
                t.game().getView(youngVamp.id()), t.bob(), null, 0, 0, 0, 0));
        assertThat(youngStrikeCost.bloodCost()).isEqualTo(1);
        assertThat(algirdasCombat).isNotNull();
    }

    @Test
    void noluthandoInflictsPlusOneDamageWithRangedStrikesAtCloseRange() {
        Table t = createTable();
        Entity noluthando = registerReadyVampire(t, "201785", t.alice());
        Entity defender = registerReadyVampire(t, "201625", t.bob());
        // Equip a ranged weapon (100105 Assault Rifle or any weapon with CLOSE+LONG range)
        Card rangedWeapon = t.env().cards().all().stream()
                .filter(c -> "Equipment".equals(c.get(Card.TYPE))
                        && c.weaponDefinition().map(w -> w.strike().allowedRanges().contains(CombatRange.LONG)
                                && w.strike().allowedRanges().contains(CombatRange.CLOSE)).orElse(false))
                .findFirst()
                .orElseThrow();
        Entity weaponE = EntityUtils.card(rangedWeapon.id(), Region.IN_PLAY, t.alice().id(), t.alice().id());
        weaponE.set(Attributes.ATTACHED_TO, noluthando.id().toString());
        t.game().registerEntity(weaponE);
        t.game().reconcile();

        // First measure baseline damage with a non-Noluthando vampire using the same weapon
        Entity otherVamp = registerReadyVampire(t, "201658", t.alice());
        weaponE.set(Attributes.ATTACHED_TO, otherVamp.id().toString());
        t.game().reconcile();
        CombatView baseCombat = CombatView.createStandalone(t.game(), otherVamp.id(), defender.id());
        baseCombat.setImpulsePlayer(t.alice().id());
        while (baseCombat.step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = baseCombat.impulsePlayerId().orElse(t.alice().id());
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt() : t.bobExt();
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(weaponE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        int baseWeaponDmg = baseCombat.pendingDamagePackets().stream()
                .filter(p -> defender.id().equals(p.targetMinionId()))
                .mapToInt(p -> p.initialAmount())
                .findFirst()
                .orElseThrow();

        // Now test Noluthando with the same weapon at CLOSE range
        t.game().view().set(Attributes.CURRENT_COMBAT, (UUID) null);
        t.game().removeEntity(baseCombat.id());
        weaponE.set(Attributes.ATTACHED_TO, noluthando.id().toString());
        t.game().reconcile();

        CombatView combat = CombatView.createStandalone(t.game(), noluthando.id(), defender.id());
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
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(weaponE.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        assertThat(combat.pendingDamagePackets()).anySatisfy(pkt -> {
            assertThat(pkt.targetMinionId()).isEqualTo(defender.id());
            assertThat(pkt.initialAmount()).isEqualTo(baseWeaponDmg + 1);
        });
    }

    @Test
    void alexaYewonAndModiusDiscardInPollingForPlusOneVoteOncePerReferendum() {
        Table t = createTable();
        Entity alexa = registerReadyVampire(t, "201529", t.alice());
        Entity yewon = registerReadyVampire(t, "201716", t.alice());
        Entity modius = registerReadyVampire(t, "201703", t.alice());
        Entity domCard = EntityUtils.card("100856", Region.HAND, t.alice().id(), t.alice().id());
        domCard.set(Attributes.INDEX, "0");
        Entity oblCard = EntityUtils.card("102293", Region.HAND, t.alice().id(), t.alice().id());
        oblCard.set(Attributes.INDEX, "1");
        Entity masterCard = EntityUtils.card("100620", Region.HAND, t.alice().id(), t.alice().id());
        masterCard.set(Attributes.INDEX, "2");
        t.game().registerEntity(domCard);
        t.game().registerEntity(oblCard);
        t.game().registerEntity(masterCard);
        t.game().reconcile();

        ReferendumView ref = ReferendumView.builder(t.game())
                .referendumDefinitionId("101053")
                .callingMinionId(alexa.id())
                .callingPlayerId(t.alice().id())
                .actionId(UUID.randomUUID())
                .build();
        ref.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        ref.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().set(Attributes.CURRENT_REFERENDUM, ref.id());
        t.game().reconcile();

        // Alexa discards [dom]
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("201529:vote").subjectId(t.alice().id()).providerId(alexa.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(domCard.id().toString()).build());
        t.game().handleAllEvents();

        // Yewon discards [obl]
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("201716:vote").subjectId(t.alice().id()).providerId(yewon.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(oblCard.id().toString()).build());
        t.game().handleAllEvents();

        // Modius discards Master
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("201703:vote").subjectId(t.alice().id()).providerId(modius.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(masterCard.id().toString()).build());
        t.game().handleAllEvents();

        assertThat(t.game().getView(domCard.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(oblCard.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().getView(masterCard.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ref.optionalString(Attributes.MINION_BONUS_VOTES))
                .hasValueSatisfying(v -> assertThat(v)
                        .contains(alexa.id() + ":1")
                        .contains(yewon.id() + ":1")
                        .contains(modius.id() + ":1"));
        assertThat(ref.hasUsedPollingAbility(alexa.id(), "201529:vote")).isTrue();
        assertThat(ref.hasUsedPollingAbility(yewon.id(), "201716:vote")).isTrue();
        assertThat(ref.hasUsedPollingAbility(modius.id(), "201703:vote")).isTrue();
    }
}
