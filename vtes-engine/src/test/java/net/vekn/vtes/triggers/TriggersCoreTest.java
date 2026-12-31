package net.vekn.vtes.triggers;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.exceptions.EngineException;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.TriggerMap;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TriggersCoreTest {

    @Test
    void shouldConstructTriggerContextAndValidateRequiredFields() {
        UUID playerId = UUID.randomUUID();
        TriggerContext begin = TriggerContext.phaseBegin(Phase.UNLOCK, playerId);
        assertThat(begin.type()).isEqualTo(TriggerType.PHASE_BEGIN);
        assertThat(begin.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(begin.subjectId()).isEqualTo(playerId);
        assertThat(begin.metadata()).isEmpty();

        TriggerContext end = TriggerContext.phaseEnd(Phase.MASTER, playerId);
        assertThat(end.type()).isEqualTo(TriggerType.PHASE_END);
        assertThat(end.phase()).isEqualTo(Phase.MASTER);
        assertThat(end.subjectId()).isEqualTo(playerId);

        TriggerContext custom = TriggerContext.of(TriggerType.CARD_ENTER_PLAY, playerId);
        assertThat(custom.type()).isEqualTo(TriggerType.CARD_ENTER_PLAY);
        assertThat(custom.phase()).isNull();

        TriggerContext withMeta = new TriggerContext(
                TriggerType.ACTION_DECLARED, Phase.MINION, playerId, Map.of("key", "val"));
        assertThat(withMeta.metadata()).containsEntry("key", "val");

        assertThatThrownBy(() -> TriggerContext.phaseBegin(null, playerId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> TriggerContext.phaseEnd(null, playerId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new TriggerContext(null, Phase.UNLOCK, playerId, Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldBuildTriggerDefinitionWithDefaultsAndValidation() {
        TriggerFunction noop = (game, trigger, context) -> {
        };
        TriggerDefinition def = TriggerDefinitionBuilder.create("custom_trigger")
                .onPhaseBegin(Phase.MINION)
                .effect(noop)
                .build();

        assertThat(def.id()).isEqualTo("custom_trigger");
        assertThat(def.name()).isEqualTo("custom_trigger");
        assertThat(def.type()).isEqualTo(TriggerType.PHASE_BEGIN);
        assertThat(def.phase()).contains(Phase.MINION);
        assertThat(def.matchSubject()).isTrue();
        assertThat(def.subjectScope()).isEqualTo(TriggerSubjectScope.CONTROLLER);
        assertThat(def.optional()).isFalse();
        assertThat(def.effectLevel()).isEmpty();
        assertThat(def.priority()).isEqualTo(TriggerPriority.AFTER_STANDARD);
        assertThat(def.condition().test(null, null)).isTrue();
        assertThat(def.effect()).isSameAs(noop);

        TriggerDefinition custom = TriggerDefinitionBuilder.create("table_wide")
                .name("Smiling Jack")
                .type(TriggerType.PHASE_END)
                .phase(Phase.DISCARD)
                .matchSubject(false)
                .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                .optional(true)
                .effectLevel("superior")
                .effect(noop)
                .build();

        assertThat(custom.name()).isEqualTo("Smiling Jack");
        assertThat(custom.type()).isEqualTo(TriggerType.PHASE_END);
        assertThat(custom.phase()).contains(Phase.DISCARD);
        assertThat(custom.matchSubject()).isFalse();
        assertThat(custom.subjectScope()).isEqualTo(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER);
        assertThat(custom.optional()).isTrue();
        assertThat(custom.effectLevel()).contains("superior");

        assertThatThrownBy(() -> TriggerDefinitionBuilder.create(" ").onPhaseBegin(Phase.UNLOCK).effect(noop).build())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TriggerDefinitionBuilder.create("no_type").effect(noop).build())
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> TriggerDefinitionBuilder.create("no_effect").onPhaseBegin(Phase.UNLOCK).build())
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldComputeDeterministicTriggerIdsAndResolveLiveViewsSafely() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "100018")
                .attribute(Attributes.INDEX, 0)
                .build();

        Cards cards = StandardCards.create();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(cards).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(card)
                .build();

        TriggerDefinition def = StandardTriggers.unlockPhaseBeginUnlock();
        Trigger t1 = Trigger.create(card.id(), alice.id(), alice.id(), def);
        Trigger t2 = Trigger.create(card.id(), alice.id(), alice.id(), def);
        Trigger t3 = Trigger.create(card.id(), card.id(), alice.id(), def);

        assertThat(t1.id()).isEqualTo(t2.id());
        assertThat(t1.id()).isNotEqualTo(t3.id());
        assertThat(t1.source(game)).map(View::id).contains(card.id());
        assertThat(t1.subject(game)).map(v -> v.as(PlayerView.class).id()).contains(alice.id());
        assertThat(t1.controller(game)).map(View::id).contains(alice.id());

        game.removeEntity(card.id());
        assertThat(t1.source(game)).isEmpty();
        Trigger noController = Trigger.create(alice.id(), alice.id(), null, def);
        assertThat(noController.controller(game)).isEmpty();
    }

    @Test
    void shouldManageTriggersInTriggerMapAndRepository() {
        TriggerDefinition def1 = TriggerDefinitionBuilder.create("def_1")
                .onPhaseBegin(Phase.UNLOCK)
                .effect((g, t, c) -> {
                })
                .build();
        TriggerDefinition def2 = TriggerDefinitionBuilder.create("def_2")
                .onPhaseEnd(Phase.MASTER)
                .effect((g, t, c) -> {
                })
                .build();

        TriggerDefinitions repo = new TriggerDefinitionsRepository(List.of(def1, def2));
        assertThat(repo.byId("def_1")).isSameAs(def1);
        assertThat(repo.findById("def_2")).contains(def2);
        assertThat(repo.findById("missing")).isEmpty();
        assertThat(repo.findById(null)).isEmpty();
        assertThatThrownBy(() -> repo.byId("missing")).isInstanceOf(NoSuchElementException.class);
        assertThat(TriggerDefinitionsRepository.empty().findById("def_1")).isEmpty();

        UUID s1 = UUID.randomUUID();
        UUID s2 = UUID.randomUUID();
        UUID subj1 = UUID.randomUUID();
        UUID subj2 = UUID.randomUUID();
        Trigger t1 = Trigger.create(s1, subj1, subj1, def1);
        Trigger t2 = Trigger.create(s1, subj2, subj1, def2);
        Trigger t3 = Trigger.create(s2, subj1, subj2, def1);

        TriggerMap map = TriggerMap.create();
        assertThat(map.isEmpty()).isTrue();
        map.add(t1);
        map.add(t2);
        map.add(t3);
        assertThat(map.size()).isEqualTo(3);
        assertThat(map.values()).containsExactly(t1, t2, t3);
        assertThat(map.byId(t2.id())).contains(t2);
        assertThat(map.bySource(s1)).containsExactly(t1, t2);
        assertThat(map.bySubject(subj1)).containsExactly(t1, t3);

        map.removeBySource(s1);
        assertThat(map.values()).containsExactly(t3);
        map.removeBySubject(subj1);
        assertThat(map.isEmpty()).isTrue();

        map.add(t1);
        assertThat(map.remove(t1.id())).isTrue();
        assertThat(map.remove(t1.id())).isFalse();
        map.add(t2);
        map.clear();
        assertThat(map.size()).isZero();
    }

    @Test
    void shouldExposeStandardTriggersAndGuardHandleAllEventsLimit() {
        TriggerDefinitions standard = StandardTriggers.create();
        assertThat(standard.byId(StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK)).isNotNull();
        assertThat(standard.byId(StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK).priority())
                .isEqualTo(TriggerPriority.STANDARD);
        assertThat(standard.byId(StandardTriggers.UNLOCK_PHASE_BEGIN_RESET_EDGE)).isNotNull();
        assertThat(standard.byId(StandardTriggers.MASTER_PHASE_END_REFILL).type())
                .isEqualTo(TriggerType.PHASE_END);
        assertThat(standard.byId(StandardTriggers.INFLUENCE_PHASE_BEGIN_TRANSFERS).phase())
                .contains(Phase.INFLUENCE);
        assertThat(Constants.INFLUENCE_TRANSFERS).isEqualTo(4);

        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(EntityUtils.createTestGame(gameId))
                .build();

        assertThatThrownBy(() -> game.handleAllEvents(0))
                .isInstanceOf(EngineInvalidArgumentException.class);

        AtomicInteger counter = new AtomicInteger();
        GameEvent selfRequeuing = (g, h) -> {
            counter.incrementAndGet();
            g.queue().push(new GameEvent() {
                @Override
                public void handle(Game innerGame, net.vekn.vtes.events.GameEventHandler handler) {
                    counter.incrementAndGet();
                }
            });
        };
        game.queue().push(selfRequeuing);
        assertThat(game.handleAllEvents(2)).isEqualTo(2);
        assertThat(counter.get()).isEqualTo(2);

        GameEvent endless = new GameEvent() {
            @Override
            public void handle(Game g, net.vekn.vtes.events.GameEventHandler handler) {
                g.queue().push(this);
            }
        };
        game.queue().push(endless);
        assertThatThrownBy(() -> game.handleAllEvents(5))
                .isInstanceOf(EngineException.class)
                .hasMessageContaining("5");
    }

    @Test
    void shouldOrderMatchingTriggersByPriorityBeforeTurnOrderAndRegistration() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity bob = EntityUtils.player("Bob", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .build();
        game.reconcile();
        game.view().set(Attributes.ACTIVE_PLAYER, alice.id());
        game.view().player(alice.id()).set(Attributes.PREY, bob.id());
        game.view().player(bob.id()).set(Attributes.PREY, alice.id());

        TriggerFunction noop = (g, t, c) -> {
        };
        TriggerDefinition afterDef = TriggerDefinitionBuilder.create("prio_after")
                .onPhaseBegin(Phase.MINION)
                .priority(TriggerPriority.AFTER_STANDARD)
                .effect(noop)
                .build();
        TriggerDefinition stdDef = TriggerDefinitionBuilder.create("prio_standard")
                .onPhaseBegin(Phase.MINION)
                .priority(TriggerPriority.STANDARD)
                .effect(noop)
                .build();
        TriggerDefinition beforeDef = TriggerDefinitionBuilder.create("prio_before")
                .onPhaseBegin(Phase.MINION)
                .priority(TriggerPriority.BEFORE_STANDARD)
                .effect(noop)
                .build();

        // Register in reverse order AND give BEFORE_STANDARD to non-active player Bob to prove priority wins
        Trigger tAfter = Trigger.create(UUID.randomUUID(), alice.id(), alice.id(), afterDef);
        Trigger tStd = Trigger.create(UUID.randomUUID(), alice.id(), alice.id(), stdDef);
        Trigger tBefore = Trigger.create(UUID.randomUUID(), alice.id(), bob.id(), beforeDef);
        game.view().registerTrigger(tAfter);
        game.view().registerTrigger(tStd);
        game.view().registerTrigger(tBefore);

        List<Trigger> ordered = game.view().matchingTriggers(TriggerContext.phaseBegin(Phase.MINION, alice.id()));
        assertThat(ordered).extracting(t -> t.definition().id())
                .containsExactly("prio_before", "prio_standard", "prio_after");
    }

    @Test
    void shouldRevalidateRegistrationAndConditionDuringFireTriggersNow() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity bob = EntityUtils.player("Bob", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .build();
        game.reconcile();
        game.view().set(Attributes.ACTIVE_PLAYER, alice.id());
        game.view().player(alice.id()).set(Attributes.PREY, bob.id());
        game.view().player(bob.id()).set(Attributes.PREY, alice.id());

        List<String> executed = new ArrayList<>();
        UUID secondSourceId = UUID.randomUUID();
        TriggerDefinition secondDef = TriggerDefinitionBuilder.create("second_unregistered")
                .onPhaseBegin(Phase.MINION)
                .effect((g, t, c) -> executed.add("second"))
                .build();
        Trigger secondTrigger = Trigger.create(secondSourceId, alice.id(), alice.id(), secondDef);

        TriggerDefinition firstDef = TriggerDefinitionBuilder.create("first_invalidates")
                .onPhaseBegin(Phase.MINION)
                .priority(TriggerPriority.BEFORE_STANDARD)
                .effect((g, t, c) -> {
                    executed.add("first");
                    g.view().removeTrigger(secondTrigger.id());
                    g.view().set("blockThird", true);
                })
                .build();
        TriggerDefinition thirdDef = TriggerDefinitionBuilder.create("third_condition_fails")
                .onPhaseBegin(Phase.MINION)
                .condition((g, t) -> !g.view().optionalBoolean("blockThird", false))
                .effect((g, t, c) -> executed.add("third"))
                .build();
        TriggerDefinition fourthDef = TriggerDefinitionBuilder.create("fourth_filtered_out")
                .onPhaseBegin(Phase.MINION)
                .priority(TriggerPriority.AFTER_STANDARD)
                .effect((g, t, c) -> executed.add("fourth"))
                .build();

        game.view().registerTrigger(Trigger.create(UUID.randomUUID(), alice.id(), alice.id(), firstDef));
        game.view().registerTrigger(secondTrigger);
        game.view().registerTrigger(Trigger.create(UUID.randomUUID(), alice.id(), alice.id(), thirdDef));
        game.view().registerTrigger(Trigger.create(UUID.randomUUID(), bob.id(), bob.id(), fourthDef));

        game.view().fireTriggersNow(
                TriggerContext.phaseBegin(Phase.MINION, alice.id()),
                t -> !bob.id().equals(t.sourceId()));

        assertThat(executed).containsExactly("first");
    }
}
