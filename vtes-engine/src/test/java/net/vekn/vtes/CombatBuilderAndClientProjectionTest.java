package net.vekn.vtes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientChooseAction;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Batch 7a: {@link GameActionDefinitionBuilder#combat},
 * {@link CardBuilder} inline combat effect collection, {@link CardRequirements} combat
 * predicates, and {@link ClientStateSerializer} combat/combat-effect projection.
 */
class CombatBuilderAndClientProjectionTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            MinionView bystander,
            View tornSignpostInHand,
            View magnumOnActor) {
    }

    private Fixture createFixture() {
        Card tornSignpostCard = CardBuilder.create("101993-test")
                .name("Torn Signpost")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create("torn-signpost:inf")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .delta(Attributes.STRENGTH, 2, "+2 strength from Torn Signpost"))
                        .assignable(CardRequirements.allOf(
                                CardRequirements.isVampire(),
                                CardRequirements.hasDiscipline("pot"))))
                .build();

        Card directBuilderDefCard = CardBuilder.create("999701")
                .name("Direct Def Combat")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create("direct-combat-def")
                        .combat(CombatEffectDefinition.builder("direct-combat-def")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .build()))
                .build();

        WeaponDefinition magnumWeapon = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                "magnum-shot",
                                StrikeKind.WEAPON_STRIKE,
                                2,
                                DamageType.NORMAL,
                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                false))
                .build();
        Card magnumCard = CardBuilder.create("100001-test")
                .name(".44 Magnum")
                .type("Equipment")
                .weapon(magnumWeapon)
                .build();

        Card actorVamp = CardBuilder.create("200901")
                .name("Actor Potence Vamp")
                .type("Vampire")
                .capacity(5)
                .disciplines("pot")
                .strength(1)
                .build();
        Card defenderVamp = CardBuilder.create("200902")
                .name("Defender Vamp")
                .type("Vampire")
                .capacity(5)
                .strength(1)
                .build();

        Cards base = StandardCards.create();
        Map<String, Card> cardMap = new java.util.HashMap<>();
        cardMap.put(tornSignpostCard.id(), tornSignpostCard);
        cardMap.put(directBuilderDefCard.id(), directBuilderDefCard);
        cardMap.put(magnumCard.id(), magnumCard);
        cardMap.put(actorVamp.id(), actorVamp);
        cardMap.put(defenderVamp.id(), defenderVamp);
        cardMap.put("100104", base.byId("100104"));
        Cards customCards = new CardsRepository(cardMap);

        ActionDefinition rushDef = ActionDefinition.builder("rush-7a").enterCombat().build();
        Environment env = Environment.builder()
                .cards(customCards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(customCards))
                .actionDefinitions(new ActionDefinitionsRepository(List.of(rushDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Ext = UUID.randomUUID();
        UUID p2Ext = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity p1E = EntityUtils.player("P1", gameId, p1Ext);
        Entity p2E = EntityUtils.player("P2", gameId, p2Ext);
        p1E.set(Attributes.POOL, "20");
        p2E.set(Attributes.POOL, "20");
        p1E.set(Attributes.HAND_SIZE, "7");
        p2E.set(Attributes.HAND_SIZE, "7");
        p1E.set(Attributes.PREY, p2E.id().toString());
        p1E.set(Attributes.PREDATOR, p2E.id().toString());
        p2E.set(Attributes.PREY, p1E.id().toString());
        p2E.set(Attributes.PREDATOR, p1E.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(p1E)
                .entity(p2E)
                .build();
        game.reconcile();
        game.view().setActivePlayer(p1E.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        PlayerView p1 = game.getView(p1E.id(), PlayerView.class);
        PlayerView p2 = game.getView(p2E.id(), PlayerView.class);

        UUID actorId = UUID.randomUUID();
        UUID defenderId = UUID.randomUUID();
        UUID bystanderId = UUID.randomUUID();
        UUID tornId = UUID.randomUUID();
        UUID magnumId = UUID.randomUUID();

        game.registerEntity(Entity.builder()
                .id(actorId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, actorVamp.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(defenderId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.CARD_ID, defenderVamp.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(bystanderId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, actorVamp.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(tornId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, tornSignpostCard.id())
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.INDEX, 0)
                .build());
        game.registerEntity(Entity.builder()
                .id(magnumId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.ATTACHED_TO, actorId)
                .attribute(Attributes.CARD_ID, magnumCard.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        // Seed library so draw-to-hand-size after card play is clean
        game.registerEntity(Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, "100104")
                .attribute(Attributes.REGION, Region.LIBRARY)
                .attribute(Attributes.INDEX, 0)
                .build());
        game.reconcile();

        return new Fixture(
                game,
                p1, p1Ext, p2, p2Ext,
                game.getView(actorId, MinionView.class),
                game.getView(defenderId, MinionView.class),
                game.getView(bystanderId, MinionView.class),
                game.getView(tornId),
                game.getView(magnumId));
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID priorityPlayer = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityPlayer));
            drainEvents(game);
        }
    }

    @Test
    void shouldPlayCombatCardFromHandAttachCombatEffectUpdateStrengthAndFlipImpulse() {
        Fixture f = createFixture();
        Card tornCard = f.game().cards().byId("101993-test");
        assertThat(tornCard.definedCombatEffectDefinitions())
                .extracting(CombatEffectDefinition::id)
                .containsExactly("torn-signpost:inf");

        GameActionDefinition tornDef = f.game().gameActionDefinitions().byId("torn-signpost:inf");
        assertThat(tornDef.type()).isEqualTo(GameActionType.COMBAT);
        assertThat(tornDef.isAssignable(f.game(), f.actor())).isTrue();
        assertThat(tornDef.isAssignable(f.game(), f.defender())).isFalse();
        assertThat(tornDef.isUsable(f.game(), f.actor())).isFalse(); // not in combat

        // Enter combat at BEFORE_RANGE -> Torn Signpost still unusable because usableSteps=[BEFORE_STRIKES]
        CombatView combat = CombatView.builder(f.game())
                .actingMinionId(f.actor().id())
                .defendingMinionId(f.defender().id())
                .build();
        f.game().view().setCurrentCombat(combat.id());
        f.game().view().setWindow(GameWindow.COMBAT_BEFORE_RANGE);

        assertThat(tornDef.isUsable(f.game(), f.actor())).isFalse();

        // Advance combat interactively to BEFORE_STRIKES
        for (int s = 0; s < 2; s++) {
            for (int p = 0; p < 2; p++) {
                UUID holder = combat.impulsePlayerId().orElseThrow();
                UUID ext = holder.equals(f.p1().id()) ? f.p1ExtId() : f.p2ExtId();
                f.game().input().receive(ext, PassCombatImpulse.builder()
                        .gameId(f.game().id()).playerId(holder).build());
                drainEvents(f.game());
            }
        }
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(tornDef.isUsable(f.game(), f.actor())).isTrue();
        assertThat(tornDef.isUsable(f.game(), f.bystander())).isFalse();

        // Play Torn Signpost from hand via ChooseGameAction
        f.game().input().receive(f.p1ExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .actionId("torn-signpost:inf")
                .subjectId(f.actor().id())
                .providerId(f.tornSignpostInHand().id())
                .build());
        drainEvents(f.game());
        passAllCancelPriority(f.game());

        assertThat(combat.attachedEffects()).singleElement().satisfies(effect -> {
            assertThat(effect.definitionId()).isEqualTo("torn-signpost:inf");
            assertThat(effect.duration()).isEqualTo(CombatEffectDuration.COMBAT);
            assertThat(effect.subjectId()).contains(f.actor().id());
            assertThat(effect.sourceCardId()).contains(f.tornSignpostInHand().id());
        });
        assertThat(combat.effectiveStrength(f.actor().id())).isEqualTo(3);
        assertThat(f.tornSignpostInHand().region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.impulsePlayerId()).contains(f.p2().id());
    }

    @Test
    void shouldEvaluateAllCombatCardRequirementsPredicatesAccurately() {
        Fixture f = createFixture();
        assertThat(CardRequirements.hasActiveCombat().test(f.game(), f.actor())).isFalse();
        assertThat(CardRequirements.notGoingToTorpor().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.notLeavingReadyRegion().test(f.game(), f.actor())).isTrue();

        CombatView combat = CombatView.builder(f.game())
                .actingMinionId(f.actor().id())
                .defendingMinionId(f.defender().id())
                .build();
        f.game().view().setCurrentCombat(combat.id());
        combat.setStep(CombatStep.DETERMINE_RANGE);
        combat.setRange(CombatRange.LONG);
        combat.setImpulsePlayer(f.p1().id());

        assertThat(CardRequirements.hasActiveCombat().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.inCombatStep(CombatStep.DETERMINE_RANGE, CombatStep.PRESS).test(f.game(), f.actor()))
                .isTrue();
        assertThat(CardRequirements.inCombatStep(CombatStep.BEFORE_STRIKES).test(f.game(), f.actor())).isFalse();
        assertThat(CardRequirements.atCombatRange(CombatRange.LONG).test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.atCombatRange(CombatRange.CLOSE).test(f.game(), f.actor())).isFalse();

        assertThat(CardRequirements.isCombatant().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.isCombatant().test(f.game(), f.bystander())).isFalse();
        assertThat(CardRequirements.isActingCombatant().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.isActingCombatant().test(f.game(), f.defender())).isFalse();
        assertThat(CardRequirements.isDefendingCombatant().test(f.game(), f.defender())).isTrue();
        assertThat(CardRequirements.isDefendingCombatant().test(f.game(), f.actor())).isFalse();

        assertThat(CardRequirements.hasCombatImpulse().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.hasCombatImpulse().test(f.game(), f.defender())).isFalse();

        // At LONG range, actor has .44 Magnum WEAPON_STRIKE while defender only has NONE
        assertThat(CardRequirements.hasPlayableStrikeKind(StrikeKind.WEAPON_STRIKE).test(f.game(), f.actor()))
                .isTrue();
        assertThat(CardRequirements.hasPlayableStrikeKind(StrikeKind.HAND_STRIKE).test(f.game(), f.actor()))
                .isFalse();
        assertThat(CardRequirements.hasPlayableStrikeKind(StrikeKind.NONE).test(f.game(), f.defender()))
                .isTrue();

        // Pending damage packets & source/type filters
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.RETAINER)
                .sourceEntityId(f.actor().id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        assertThat(CardRequirements.hasPendingDamage().test(f.game(), f.defender())).isTrue();
        assertThat(CardRequirements.hasPendingDamage(DamageType.AGGRAVATED).test(f.game(), f.defender())).isTrue();
        assertThat(CardRequirements.hasPendingDamage(DamageType.NORMAL).test(f.game(), f.defender())).isFalse();
        assertThat(CardRequirements.hasOpposingMinionDamage().test(f.game(), f.defender())).isFalse();

        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(combat.nextDamageSequence())
                .targetMinionId(f.defender().id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(f.actor().id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        assertThat(CardRequirements.hasOpposingMinionDamage().test(f.game(), f.defender())).isTrue();

        // Blood lost & torpor markers
        combat.recordBloodLostToDamage(f.defender().id(), 2);
        assertThat(CardRequirements.opposingMinionLostBloodToDamageThisRound().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.opposingMinionLostBloodToDamageThisRound().test(f.game(), f.defender())).isFalse();

        combat.recordPendingRegionChange(
                new PendingRegionChange(f.defender().id(), Region.TORPOR, RegionChangeCause.AGGRAVATED_DAMAGE));
        assertThat(CardRequirements.notGoingToTorpor().test(f.game(), f.defender())).isFalse();
        assertThat(CardRequirements.notLeavingReadyRegion().test(f.game(), f.defender())).isFalse();
        assertThat(CardRequirements.opposingMinionGoingToTorpor().test(f.game(), f.actor())).isTrue();
        assertThat(CardRequirements.opposingMinionGoingToTorpor().test(f.game(), f.defender())).isFalse();
    }

    @Test
    void shouldProjectActiveCombatAndCombatEffectsInAllDirtyAndRemovalDeltas() {
        Fixture f = createFixture();
        ClientStateSerializer serializer = ClientStateSerializer.create();

        CombatView combat = CombatView.builder(f.game())
                .actingMinionId(f.actor().id())
                .defendingMinionId(f.defender().id())
                .build();
        f.game().view().setCurrentCombat(combat.id());
        combat.setStep(CombatStep.BEFORE_STRIKES);
        combat.setRange(CombatRange.LONG);

        CombatEffectView effect = CombatEffectView.builder(f.game())
                .combatId(combat.id())
                .definitionId("torn-signpost:inf")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(f.actor().id())
                .cardId("101993-test")
                .index(combat.nextEffectSequence())
                .build();
        combat.reconcile();

        // ALL projection for actor's controller includes CURRENT_COMBAT, ClientCombat DTO, ClientCombatPrompt,
        // Torn Signpost usable action, and omits flat COMBAT/COMBAT_EFFECT entities
        ClientGameUpdate allP1 = serializer.project(f.game(), f.p1(), ClientSerializationMode.ALL);
        assertThat(allP1.game().attributes())
                .containsEntry(Attributes.CURRENT_COMBAT, combat.id().toString())
                .containsEntry(Attributes.GAME_WINDOW, GameWindow.COMBAT_BEFORE_STRIKES.name());

        Map<UUID, ClientEntity> entitiesById = allP1.entities().stream()
                .collect(java.util.stream.Collectors.toMap(ClientEntity::id, e -> e));
        assertThat(entitiesById).doesNotContainKeys(combat.id(), effect.id());

        assertThat(allP1.combat()).isNotNull();
        assertThat(allP1.combat().id()).isEqualTo(combat.id());
        assertThat(allP1.combat().actingMinionId()).isEqualTo(f.actor().id());
        assertThat(allP1.combat().defendingMinionId()).isEqualTo(f.defender().id());
        assertThat(allP1.combat().step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(allP1.combat().range()).isEqualTo(CombatRange.LONG);
        assertThat(allP1.combat().effects()).hasSize(1);
        assertThat(allP1.combat().effects().getFirst().id()).isEqualTo(effect.id());
        assertThat(allP1.combat().effects().getFirst().definitionId()).isEqualTo("torn-signpost:inf");
        assertThat(allP1.combat().effects().getFirst().cardId()).isEqualTo("101993-test");

        assertThat(allP1.prompts()).isNotNull();
        assertThat(allP1.prompts().combatPrompt()).isNotNull();
        assertThat(allP1.prompts().combatPrompt().canPassImpulse()).isTrue();
        assertThat(allP1.prompts().combatPrompt().step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        assertThat(allP1.prompts().combatPrompt().minionId()).isEqualTo(f.actor().id());

        ClientEntity actorDto = entitiesById.get(f.actor().id());
        assertThat(actorDto.usableGameActions())
                .contains(new ClientChooseAction("torn-signpost:inf", f.actor().id(), f.tornSignpostInHand().id()));
        // Regular ongoing-action declarations are suppressed while combat is active
        assertThat(actorDto.usableGameActions())
                .noneMatch(action -> StandardGameActions.BLEED.equals(action.actionId()));

        // Bystander controlled by p1 is not a combatant -> zero combat cards usable
        assertThat(entitiesById.get(f.bystander().id()).usableGameActions()).isEmpty();

        // Spectators see ClientCombat (and its attached effects) with prompts == null
        ClientGameUpdate spectator = serializer.project(f.game(), (UUID) null, ClientSerializationMode.ALL);
        assertThat(spectator.combat()).isNotNull();
        assertThat(spectator.combat().id()).isEqualTo(combat.id());
        assertThat(spectator.combat().effects()).extracting(e -> e.id()).containsExactly(effect.id());
        assertThat(spectator.prompts()).isNull();

        // DIRTY deletion of combat clears ClientCombat, removes CURRENT_COMBAT attribute, and clears prompts
        f.game().clearDirty();
        f.game().removeEntity(effect.id());
        f.game().removeEntity(combat.id());
        f.game().view().clearCurrentCombat();
        f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

        ClientGameUpdate delta = serializer.project(f.game(), f.p2(), ClientSerializationMode.DIRTY);
        assertThat(delta.combat()).isNull();
        assertThat(delta.game().attributes()).doesNotContainKey(Attributes.CURRENT_COMBAT);
        assertThat(delta.prompts().isEmpty()).isTrue();
    }
}
