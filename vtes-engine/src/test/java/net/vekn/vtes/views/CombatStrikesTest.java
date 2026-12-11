package net.vekn.vtes.views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinitionsRepository;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.ChooseStrikeEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameMessageHandler;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

/**
 * Integration and unit tests for Batch 5: {@link ChooseStrike}, {@link ChooseStrikeEvent},
 * sequential strike declaration, weapon strikes, {@code StrikeRestrictionPredicate},
 * {@code COMBAT_ENDS} &gt; {@code FIRST_STRIKE} &gt; {@code NORMAL_STRIKE} priority,
 * {@code DODGE} vs. retainer/environmental damage, and additional-strike loops.
 */
class CombatStrikesTest {

    private record Fixture(
            Game game,
            PlayerView p1,
            UUID p1ExtId,
            PlayerView p2,
            UUID p2ExtId,
            MinionView actor,
            MinionView defender,
            ActionView parentAction,
            CombatView combat,
            UUID magnumId,
            UUID blurWeaponId) {
    }

    private Fixture createFixture(List<CombatEffectDefinition> extraDefs) {
        WeaponDefinition magnumWeapon = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                "magnum:shot",
                                StrikeKind.WEAPON_STRIKE,
                                2,
                                DamageType.NORMAL,
                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                false))
                .weaponType(WeaponDefinition.WeaponType.RANGED)
                .build();
        Card magnumCard = CardBuilder.create("magnum-card")
                .name(".44 Magnum")
                .type("Equipment")
                .weapon(magnumWeapon)
                .build();

        WeaponDefinition firstStrikeBow = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                "ivory-bow:strike",
                                StrikeKind.WEAPON_STRIKE,
                                1,
                                DamageType.AGGRAVATED,
                                Set.of(CombatRange.CLOSE),
                                true))
                .weaponType(WeaponDefinition.WeaponType.MELEE)
                .build();
        Card bowCard = CardBuilder.create("ivory-bow-card")
                .name("Ivory Bow")
                .type("Equipment")
                .weapon(firstStrikeBow)
                .build();

        Card actorCardDef = CardBuilder.create("test-actor")
                .name("Test Actor")
                .type("Vampire")
                .capacity(6)
                .strength(1)
                .build();
        Card defenderCardDef = CardBuilder.create("test-defender")
                .name("Test Defender")
                .type("Vampire")
                .capacity(6)
                .strength(2)
                .build();

        Cards cards = new CardsRepository(Map.of(
                magnumCard.id(), magnumCard,
                bowCard.id(), bowCard,
                actorCardDef.id(), actorCardDef,
                defenderCardDef.id(), defenderCardDef));

        ActionDefinition bleedAction = ActionDefinition.builder("bleed-strike-test")
                .bleed()
                .build();

        List<CombatEffectDefinition> combatDefs = new ArrayList<>(StandardCards.create().combatEffectDefinitions());
        combatDefs.addAll(extraDefs);

        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(bleedAction)))
                .combatEffectDefinitions(new CombatEffectDefinitionsRepository(combatDefs))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Ext = UUID.randomUUID();
        UUID p2Ext = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity p1E = EntityUtils.player("P1", gameId, p1Ext);
        Entity p2E = EntityUtils.player("P2", gameId, p2Ext);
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
        game.registerEntity(Entity.builder()
                .id(actorId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, actorCardDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());
        game.registerEntity(Entity.builder()
                .id(defenderId)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.CARD_ID, defenderCardDef.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 5)
                .build());

        UUID magnumId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(magnumId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.ATTACHED_TO, actorId)
                .attribute(Attributes.CARD_ID, magnumCard.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        UUID bowId = UUID.randomUUID();
        game.registerEntity(Entity.builder()
                .id(bowId)
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, p2.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.ATTACHED_TO, defenderId)
                .attribute(Attributes.CARD_ID, bowCard.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .build());
        game.reconcile();

        MinionView actor = game.getView(actorId, MinionView.class);
        MinionView defender = game.getView(defenderId, MinionView.class);

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("bleed-strike-test")
                .actionKind(ActionKind.BLEED)
                .actingMinionId(actorId)
                .actingPlayerId(p1.id())
                .build();
        action.set(Attributes.BLOCKING_MINION, defenderId);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.BLOCKED);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        CombatView combat = CombatView.createFromAction(game, action, defenderId, true);
        return new Fixture(game, p1, p1Ext, p2, p2Ext, actor, defender, action, combat, magnumId, bowId);
    }

    private static void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private void passBothPlayers(Fixture f) {
        for (int i = 0; i < 2; i++) {
            UUID holder = f.combat().impulsePlayerId().orElseThrow();
            UUID extId = holder.equals(f.p1().id()) ? f.p1ExtId() : f.p2ExtId();
            f.game().input().receive(extId, PassCombatImpulse.builder()
                    .gameId(f.game().id())
                    .playerId(holder)
                    .build());
            drainEvents(f.game());
        }
    }

    @Test
    void shouldBuildValidateSerializeChooseStrikeMessageAndEventAndRejectInvalidHandlerState() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID weaponId = UUID.randomUUID();

        ChooseStrike weaponStrike = ChooseStrike.builder()
                .gameId(gameId)
                .playerId(playerId)
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(weaponId)
                .firstStrike(true)
                .build();
        assertThat(weaponStrike.gameId()).isEqualTo(gameId);
        assertThat(weaponStrike.playerId()).isEqualTo(playerId);
        assertThat(weaponStrike.kind()).isEqualTo(StrikeKind.WEAPON_STRIKE);
        assertThat(weaponStrike.weaponCardId()).isEqualTo(weaponId);
        assertThat(weaponStrike.firstStrike()).isTrue();
        assertThat(weaponStrike.continueActionAfterCombat()).isFalse();

        assertThatThrownBy(() -> ChooseStrike.builder().gameId(gameId).playerId(playerId)
                .kind(StrikeKind.WEAPON_STRIKE).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("WeaponCardId is required for WEAPON_STRIKE");
        assertThatThrownBy(() -> ChooseStrike.builder().gameId(gameId).playerId(playerId)
                .kind(StrikeKind.HAND_STRIKE).continueActionAfterCombat(true).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("continueActionAfterCombat is only valid for COMBAT_ENDS");
        assertThatThrownBy(() -> new ChooseStrikeEvent(
                playerId, StrikeKind.WEAPON_STRIKE, null, null, null, false, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("WeaponCardId is required for WEAPON_STRIKE");
        assertThatThrownBy(() -> new ChooseStrikeEvent(
                playerId, StrikeKind.DODGE, null, null, null, false, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("continueActionAfterCombat is only valid for COMBAT_ENDS");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).contains("CHOOSE_STRIKE");

        ObjectMapper mapper = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build()
                .objectMapper();
        assertThat(mapper.writeValueAsString(weaponStrike)).contains("CHOOSE_STRIKE");

        Fixture f = createFixture(List.of());
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handleChooseStrike(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        // Rejects wrong combat step (currently BEFORE_RANGE)
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside CHOOSE_STRIKES");

        // Rejects wrong impulse and open CANCEL_WINDOW during CHOOSE_STRIKES
        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());
        assertThatThrownBy(() -> f.game().input().receive(f.p2ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p2().id()).kind(StrikeKind.HAND_STRIKE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold combat impulse");

        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        f.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

        f.game().view().clearCurrentCombat();
        assertThatThrownBy(() -> f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
    }

    @Test
    void shouldResolveCloseHandStrikesWithStrengthBuffSimultaneously() {
        CombatEffectDefinition tornSignpost = CombatEffectDefinition.builder("torn-signpost")
                .duration(CombatEffectDuration.COMBAT)
                .delta(Attributes.STRENGTH, 2, "+2 strength")
                .build();
        Fixture f = createFixture(List.of(tornSignpost));

        CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("torn-signpost")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());

        // Cannot declare NONE when legal hand/weapon strikes exist
        assertThatThrownBy(() -> {
            f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                    .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.NONE).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("legal strike option is available");

        // p1 declares HAND_STRIKE (base 1 + Torn Signpost +2 = 3 normal), then impulse flips to p2
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        assertThat(f.combat().impulsePlayerId()).contains(f.p2().id());
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        // p2 declares HAND_STRIKE (base 2 normal) -> both resolve simultaneously and enter DAMAGE_RESOLUTION
        f.game().input().receive(f.p2ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p2().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        assertThat(f.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(f.combat().returnCombatStep()).contains(CombatStep.GAIN_ADDITIONAL_STRIKE);
        List<DamagePacket> packets = f.combat().pendingDamagePackets();
        assertThat(packets).hasSize(2);
        assertThat(packets.get(0).targetMinionId()).isEqualTo(f.defender().id());
        assertThat(packets.get(0).initialAmount()).isEqualTo(3);
        assertThat(packets.get(0).damageType()).isEqualTo(DamageType.NORMAL);
        assertThat(packets.get(1).targetMinionId()).isEqualTo(f.actor().id());
        assertThat(packets.get(1).initialAmount()).isEqualTo(2);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    @Test
    void shouldEnforceRangeRulesOncePerRoundWeaponsAndLongRangeNoneFallback() {
        Fixture f = createFixture(List.of());
        f.combat().setRange(CombatRange.LONG);
        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());

        // Actor at LONG has .44 Magnum usable, so HAND_STRIKE and NONE are both forbidden
        assertThat(f.combat().legalStrikeCandidates(f.actor().id()))
                .extracting(StrikeCandidate::kind)
                .containsExactly(StrikeKind.WEAPON_STRIKE);
        // Defender at LONG only has melee Ivory Bow (CLOSE only) and no ranged card -> NONE fallback legal
        assertThat(f.combat().legalStrikeCandidates(f.defender().id()))
                .extracting(StrikeCandidate::kind)
                .containsExactly(StrikeKind.NONE);

        assertThatThrownBy(() -> {
            f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                    .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("CLOSE range");

        // p1 fires .44 Magnum at LONG, p2 falls back to StrikeKind.NONE
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id())
                .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(f.magnumId()).build());
        drainEvents(f.game());
        assertThat(f.combat().hasUsedWeaponThisRound(f.magnumId())).isTrue();

        f.game().input().receive(f.p2ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p2().id()).kind(StrikeKind.NONE).build());
        drainEvents(f.game());

        assertThat(f.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(f.combat().pendingDamagePackets()).singleElement().satisfies(p -> {
            assertThat(p.targetMinionId()).isEqualTo(f.defender().id());
            assertThat(p.initialAmount()).isEqualTo(2);
            assertThat(p.sourceCardId()).isEqualTo("magnum-card");
        });

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Give actor an additional strike; reusing .44 Magnum on pass 1 must be rejected (once per round)
        f.combat().addAdditionalStrikes(f.actor().id(), 1);
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(1);
        assertThat(f.combat().legalStrikeCandidates(f.actor().id()))
                .extracting(StrikeCandidate::kind)
                .containsExactly(StrikeKind.NONE);

        assertThatThrownBy(() -> {
            f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                    .gameId(f.game().id()).playerId(f.p1().id())
                    .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(f.magnumId()).build());
            drainEvents(f.game());
        }).isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("already been used to strike this round");
    }

    @Test
    void shouldEnforceImmortalGrappleStrikeRestrictionsAtCloseRange() {
        CombatEffectDefinition immortalGrapple = CombatEffectDefinition.builder("immortal-grapple")
                .duration(CombatEffectDuration.ROUND)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (combat.range() == CombatRange.CLOSE && candidate.kind() != StrikeKind.HAND_STRIKE) {
                        return Optional.of("Immortal Grapple: only hand strikes are allowed at close range");
                    }
                    return Optional.empty();
                })
                .build();
        Fixture f = createFixture(List.of(immortalGrapple));

        CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("immortal-grapple")
                .duration(CombatEffectDuration.ROUND)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        assertThat(f.combat().legalStrikeCandidates(f.actor().id()))
                .extracting(StrikeCandidate::kind)
                .containsExactly(StrikeKind.HAND_STRIKE);
        assertThat(f.combat().legalStrikeCandidates(f.defender().id()))
                .extracting(StrikeCandidate::kind)
                .containsExactly(StrikeKind.HAND_STRIKE);

        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());

        for (ChooseStrike disallowed : List.of(
                ChooseStrike.builder().gameId(f.game().id()).playerId(f.p1().id())
                        .kind(StrikeKind.WEAPON_STRIKE).weaponCardId(f.magnumId()).build(),
                ChooseStrike.builder().gameId(f.game().id()).playerId(f.p1().id())
                        .kind(StrikeKind.DODGE).build(),
                ChooseStrike.builder().gameId(f.game().id()).playerId(f.p1().id())
                        .kind(StrikeKind.COMBAT_ENDS).build())) {
            assertThatThrownBy(() -> {
                f.game().input().receive(f.p1ExtId(), disallowed);
                drainEvents(f.game());
            }).isInstanceOf(EngineInvalidArgumentException.class)
                    .hasMessageContaining("Immortal Grapple");
        }
    }

    @Test
    void shouldResolveCombatEndsBeforeFirstStrikeAndResumeParentActionWithFormOfTheMist() {
        CombatEffectDefinition formOfTheMist = CombatEffectDefinition.builder("form-of-the-mist:pro")
                .duration(CombatEffectDuration.STRIKE)
                .strikeDefinition(StrikeDefinition.builder("form-of-the-mist:strike", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                striker.set(Attributes.BLOOD, striker.optionalInteger(Attributes.BLOOD, 0) - 1))
                        .build())
                .build();
        Fixture f = createFixture(List.of(formOfTheMist));

        CombatEffectView fotmEffect = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("form-of-the-mist:pro")
                .duration(CombatEffectDuration.STRIKE)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());

        // Acting chooses Form of the Mist (COMBAT_ENDS + continueActionAfterCombat)
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id())
                .playerId(f.p1().id())
                .kind(StrikeKind.COMBAT_ENDS)
                .sourceCardId(fotmEffect.id())
                .strikeDefinitionId("form-of-the-mist:pro")
                .continueActionAfterCombat(true)
                .build());
        drainEvents(f.game());

        // Defending declares First Strike Ivory Bow (1 agg) — COMBAT_ENDS must cancel it completely!
        f.game().input().receive(f.p2ExtId(), ChooseStrike.builder()
                .gameId(f.game().id())
                .playerId(f.p2().id())
                .kind(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(f.blurWeaponId())
                .build());
        drainEvents(f.game());

        assertThat(f.combat().step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(f.combat().combatEndedByStrike()).isTrue();
        assertThat(f.combat().continueActionAfterCombat()).isTrue();
        assertThat(f.combat().pendingDamagePackets()).isEmpty();
        assertThat(f.actor().blood()).isEqualTo(4);
        assertThat(f.combat().attachedEffects()).isEmpty();

        // Closing END_OF_COMBAT resumes suspended parent action in SELECT_BLOCKERS!
        passBothPlayers(f);
        assertThat(f.game().view().currentCombat()).isEmpty();
        assertThat(f.parentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);
    }

    @Test
    void shouldResolveFirstStrikeBeforeNormalStrikeAndCancelNormalIfMinionLeavesReady() {
        // Case A: Both survive First Strike -> DAMAGE_RESOLUTION(RESOLVE_STRIKES) -> resumes NORMAL_STRIKE
        CombatEffectDefinition fsNormalDef = CombatEffectDefinition.builder("first-strike-normal")
                .duration(CombatEffectDuration.STRIKE)
                .strikeDefinition(StrikeDefinition.fixedDamage(
                        "first-strike-normal:strike",
                        StrikeKind.SPECIAL,
                        1,
                        DamageType.NORMAL,
                        Set.of(CombatRange.CLOSE),
                        true))
                .build();
        Fixture fA = createFixture(List.of(fsNormalDef));
        CombatEffectView fsNormalEffect = CombatEffectView.builder(fA.game())
                .combatId(fA.combat().id())
                .definitionId("first-strike-normal")
                .duration(CombatEffectDuration.STRIKE)
                .subjectId(fA.defender().id())
                .index(fA.combat().nextEffectSequence())
                .build();
        fA.combat().reconcile();
        fA.combat().setStep(CombatStep.CHOOSE_STRIKES);
        fA.combat().setImpulsePlayer(fA.p1().id());

        fA.game().input().receive(fA.p1ExtId(), ChooseStrike.builder()
                .gameId(fA.game().id()).playerId(fA.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(fA.game());
        fA.game().input().receive(fA.p2ExtId(), ChooseStrike.builder()
                .gameId(fA.game().id()).playerId(fA.p2().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(fsNormalEffect.id())
                .strikeDefinitionId("first-strike-normal").build());
        drainEvents(fA.game());

        // Only First Strike packet exists so far
        assertThat(fA.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(fA.combat().returnCombatStep()).contains(CombatStep.RESOLVE_STRIKES);
        assertThat(fA.combat().pendingDamagePackets()).singleElement().satisfies(p -> {
            assertThat(p.targetMinionId()).isEqualTo(fA.actor().id());
            assertThat(p.damageType()).isEqualTo(DamageType.NORMAL);
        });

        // After First Strike damage window closes, actor mends 1 blood, stays READY, and NORMAL_STRIKE creates actor's hand strike packet
        passBothPlayers(fA);
        assertThat(fA.actor().blood()).isEqualTo(4);
        assertThat(fA.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(fA.combat().returnCombatStep()).contains(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(fA.combat().pendingDamagePackets()).singleElement().satisfies(p ->
                assertThat(p.targetMinionId()).isEqualTo(fA.defender().id()));

        // Case B: First Strike forces opposing minion out of READY -> NORMAL_STRIKE is canceled
        CombatEffectDefinition lethalFirstStrike = CombatEffectDefinition.builder("lethal-first-strike")
                .duration(CombatEffectDuration.STRIKE)
                .strikeDefinition(StrikeDefinition.builder("lethal-fs", StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.CLOSE)
                        .firstStrike(true)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        combat.opposingMinionId(striker.id()),
                                        Region.TORPOR,
                                        RegionChangeCause.AGGRAVATED_DAMAGE)))
                        .build())
                .build();
        Fixture fB = createFixture(List.of(lethalFirstStrike));
        CombatEffectView fsEffect = CombatEffectView.builder(fB.game())
                .combatId(fB.combat().id())
                .definitionId("lethal-first-strike")
                .duration(CombatEffectDuration.STRIKE)
                .subjectId(fB.actor().id())
                .index(fB.combat().nextEffectSequence())
                .build();
        fB.combat().reconcile();

        fB.combat().setStep(CombatStep.CHOOSE_STRIKES);
        fB.combat().setImpulsePlayer(fB.p1().id());
        fB.game().input().receive(fB.p1ExtId(), ChooseStrike.builder()
                .gameId(fB.game().id()).playerId(fB.p1().id())
                .kind(StrikeKind.SPECIAL).sourceCardId(fsEffect.id())
                .strikeDefinitionId("lethal-first-strike").build());
        drainEvents(fB.game());
        fB.game().input().receive(fB.p2ExtId(), ChooseStrike.builder()
                .gameId(fB.game().id()).playerId(fB.p2().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(fB.game());

        // Defender's normal HAND_STRIKE never executed, no damage packets created, and combat jumped to END_OF_ROUND
        assertThat(fB.combat().pendingDamagePackets()).isEmpty();
        assertThat(fB.defender().goingToTorpor()).isTrue();
        assertThat(fB.combat().step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(fB.combat().pressContinues()).isFalse();
    }

    @Test
    void shouldBypassDodgeForRetainerDamageAndExecuteBlurAdditionalStrikeLoop() {
        CombatEffectDefinition murderOfCrows = CombatEffectDefinition.builder("murder-of-crows")
                .duration(CombatEffectDuration.COMBAT)
                .onStrikeResolve((game, combat, effectView) -> {
                    UUID sourceOwner = effectView.subjectId().orElseThrow();
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(sourceOwner))
                            .sourceKind(DamageSourceKind.RETAINER)
                            .sourceEntityId(effectView.id())
                            .damageType(DamageType.NORMAL)
                            .initialAmount(1)
                            .build());
                })
                .build();
        Fixture f = createFixture(List.of(murderOfCrows));
        CombatEffectView crows = CombatEffectView.builder(f.game())
                .combatId(f.combat().id())
                .definitionId("murder-of-crows")
                .duration(CombatEffectDuration.COMBAT)
                .subjectId(f.actor().id())
                .index(f.combat().nextEffectSequence())
                .build();
        f.combat().reconcile();

        // Pass 0: p1 HAND_STRIKE (3->1) vs p2 DODGE, plus Murder of Crows (RETAINER 1N)
        f.combat().setStep(CombatStep.CHOOSE_STRIKES);
        f.combat().setImpulsePlayer(f.p1().id());
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.game().input().receive(f.p2ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p2().id()).kind(StrikeKind.DODGE).build());
        drainEvents(f.game());

        // HAND_STRIKE was avoided by DODGE, but RETAINER damage from Murder of Crows bypassed DODGE!
        assertThat(f.combat().step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(f.combat().pendingDamagePackets()).singleElement().satisfies(p -> {
            assertThat(p.sourceKind()).isEqualTo(DamageSourceKind.RETAINER);
            assertThat(p.targetMinionId()).isEqualTo(f.defender().id());
            assertThat(p.initialAmount()).isEqualTo(1);
        });
        assertThat(f.combat().hasDodged(f.defender().id())).isFalse();

        // Clear packets as mending will in Batch 6, pass DAMAGE_RESOLUTION -> GAIN_ADDITIONAL_STRIKE
        f.combat().clearPendingDamagePackets();
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Simulate playing Blur (+2 additional strikes) -> 2 additional passes where defender gets StrikeKind.NONE
        f.combat().addAdditionalStrikes(f.actor().id(), 2);
        passBothPlayers(f);

        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(1);
        assertThat(f.combat().additionalStrikes(f.actor().id())).isEqualTo(1);
        assertThat(f.combat().defendingDeclaredStrike()).contains(
                net.vekn.vtes.effects.combat.DeclaredStrike.none());
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());

        // Only HAND_STRIKE packet created on pass 1 (Murder of Crows does NOT re-trigger on additional-strike pass)
        assertThat(f.combat().pendingDamagePackets()).singleElement().satisfies(p ->
                assertThat(p.sourceKind()).isEqualTo(DamageSourceKind.MINION));
        f.combat().clearPendingDamagePackets();
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        // Pass 2 executes second additional strike, then moves to PRESS
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(f.combat().strikePass()).isEqualTo(2);
        assertThat(f.combat().additionalStrikes(f.actor().id())).isZero();
        f.game().input().receive(f.p1ExtId(), ChooseStrike.builder()
                .gameId(f.game().id()).playerId(f.p1().id()).kind(StrikeKind.HAND_STRIKE).build());
        drainEvents(f.game());
        f.combat().clearPendingDamagePackets();
        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);

        passBothPlayers(f);
        assertThat(f.combat().step()).isEqualTo(CombatStep.PRESS);
        assertThat(crows.id()).isNotNull();
    }
}
