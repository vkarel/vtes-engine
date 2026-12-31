package net.vekn.vtes.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Value;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientSerializationProfileTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldProvideStandardProfileDefaultsWithAttachedToAndMinimalZones() {
        ClientSerializationProfile standard = ClientSerializationProfile.standard();

        assertThat(standard.gameAttributes()).containsExactly(
                Attributes.GAME_NAME,
                Attributes.ROUND,
                Attributes.ACTIVE_PLAYER,
                Attributes.PHASE,
                Attributes.GAME_WINDOW,
                Attributes.PRIORITY_PLAYER,
                Attributes.GAME_ACTION,
                Attributes.CURRENT_ACTION,
                Attributes.CURRENT_ACTION_LOG_ID,
                Attributes.CURRENT_MASTER_LOG_ID,
                Attributes.CURRENT_REFERENDUM,
                Attributes.CURRENT_COMBAT,
                Attributes.EDGE_HOLDER,
                Attributes.EDGE_UNLOCK_USED,
                Attributes.WINNER);
        assertThat(standard.playerAttributes()).containsExactly(
                Attributes.PLAYER_NAME,
                Attributes.POOL,
                Attributes.PREDATOR,
                Attributes.PREY,
                Attributes.VICTORY_POINTS,
                Attributes.TRANSFERS,
                Attributes.MASTER_ACTIONS,
                Attributes.DISCARD_ACTIONS,
                Attributes.OUSTED);
        assertThat(standard.playerEvaluatedAttributes())
                .containsEntry(Attributes.HAND_SIZE, "0")
                .containsEntry(Attributes.VOTES, null);
        assertThat(standard.inPlayAttributes())
                .containsKey(Attributes.ATTACHED_TO)
                .containsKey(Attributes.MERGED)
                .containsKey(Attributes.MERGED_CARD_ID)
                .containsKey(Attributes.CORRUPTION_COUNTERS)
                .containsKey(Attributes.STRENGTH)
                .containsKey(Attributes.HUNT_AMOUNT)
                .containsKey(Attributes.VOTES)
                .containsKey(net.vekn.vtes.cards.Card.PATH);
        assertThat(standard.inPlayAttributes().keySet()).containsAll(Disciplines.ALL);
        assertThat(standard.inPlayAttributes().get(Attributes.ATTACHED_TO)).isNull();
        assertThat(standard.minionEvaluatedDefaults())
                .containsEntry(Attributes.BLOOD, "0")
                .containsEntry(Attributes.LOCKED, "false")
                .containsEntry(Attributes.BLEED_AMOUNT, "1")
                .containsEntry(Attributes.STEALTH, "0")
                .containsEntry(Attributes.INTERCEPT, "0")
                .containsEntry(Attributes.STRENGTH, "1")
                .containsEntry(Attributes.HUNT_AMOUNT, "1");
        assertThat(standard.uncontrolledSelfAttributes()).containsExactly(
                Attributes.INDEX, Attributes.BLOOD, Attributes.CAPACITY,
                Attributes.LIFE, Attributes.STRENGTH, Attributes.BLEED_AMOUNT, Attributes.ATTACHED_TO,
                Attributes.EFFECT_LEVEL, Attributes.EFFECT_DISCIPLINES);
        assertThat(standard.uncontrolledOtherAttributes()).containsExactly(
                Attributes.INDEX, Attributes.BLOOD,
                Attributes.LIFE, Attributes.STRENGTH, Attributes.BLEED_AMOUNT, Attributes.ATTACHED_TO,
                Attributes.EFFECT_LEVEL, Attributes.EFFECT_DISCIPLINES);
        assertThat(standard.handAttributes()).isEmpty();
        assertThat(standard.ashHeapAttributes()).containsExactly(Attributes.INDEX);
        assertThat(standard.removedAttributes()).isEmpty();
        assertThat(standard.asIsPlayedAttributes()).containsExactly(Attributes.EFFECT_LEVEL);
    }

    @Test
    void shouldSupportBuilderAndToBuilderCustomizationAndImmutability() {
        Map<String, String> nullableInPlay = new LinkedHashMap<>();
        nullableInPlay.put(Attributes.ATTACHED_TO, null);
        nullableInPlay.put(Attributes.BLEED_AMOUNT, "1");

        ClientSerializationProfile custom = ClientSerializationProfile.standard().toBuilder()
                .gameAttributes(List.of(Attributes.PHASE))
                .gameAttribute("customGameAttr")
                .playerAttributes(List.of(Attributes.PLAYER_NAME))
                .playerAttribute(Attributes.POOL)
                .playerEvaluatedAttributes(Map.of(Attributes.HAND_SIZE, "7"))
                .playerEvaluatedAttribute("customEvalNoDefault")
                .playerEvaluatedAttribute(Attributes.TRANSFERS, "4")
                .inPlayAttributes(nullableInPlay)
                .inPlayAttribute(Attributes.LOCKED)
                .inPlayAttribute(Attributes.STEALTH, "0")
                .minionEvaluatedDefaults(Map.of(Attributes.BLEED_AMOUNT, "2"))
                .minionEvaluatedDefault(Attributes.INTERCEPT, "1")
                .uncontrolledSelfAttributes(List.of(Attributes.BLOOD))
                .uncontrolledSelfAttribute(Attributes.CAPACITY)
                .uncontrolledOtherAttributes(List.of(Attributes.INDEX))
                .uncontrolledOtherAttribute(Attributes.BLOOD)
                .handAttributes(List.of(Attributes.INDEX))
                .handAttribute("customHand")
                .ashHeapAttributes(List.of(Attributes.OWNER))
                .ashHeapAttribute("customAsh")
                .removedAttributes(List.of(Attributes.OWNER))
                .removedAttribute("customRemoved")
                .asIsPlayedAttributes(List.of(Attributes.EFFECT_LEVEL))
                .asIsPlayedAttribute("customAsPlayed")
                .build();

        assertThat(custom.gameAttributes()).containsExactly(Attributes.PHASE, "customGameAttr");
        assertThat(custom.playerAttributes()).containsExactly(Attributes.PLAYER_NAME, Attributes.POOL);
        assertThat(custom.playerEvaluatedAttributes())
                .containsEntry(Attributes.HAND_SIZE, "7")
                .containsEntry("customEvalNoDefault", null)
                .containsEntry(Attributes.TRANSFERS, "4");
        assertThat(custom.inPlayAttributes())
                .containsEntry(Attributes.ATTACHED_TO, null)
                .containsEntry(Attributes.BLEED_AMOUNT, "1")
                .containsEntry(Attributes.LOCKED, null)
                .containsEntry(Attributes.STEALTH, "0");
        assertThat(custom.minionEvaluatedDefaults())
                .containsEntry(Attributes.BLEED_AMOUNT, "2")
                .containsEntry(Attributes.INTERCEPT, "1");
        assertThat(custom.uncontrolledSelfAttributes()).containsExactly(Attributes.BLOOD, Attributes.CAPACITY);
        assertThat(custom.uncontrolledOtherAttributes()).containsExactly(Attributes.INDEX, Attributes.BLOOD);
        assertThat(custom.handAttributes()).containsExactly(Attributes.INDEX, "customHand");
        assertThat(custom.ashHeapAttributes()).containsExactly(Attributes.OWNER, "customAsh");
        assertThat(custom.removedAttributes()).containsExactly(Attributes.OWNER, "customRemoved");
        assertThat(custom.asIsPlayedAttributes()).containsExactly(Attributes.EFFECT_LEVEL, "customAsPlayed");

        assertThatThrownBy(() -> custom.gameAttributes().add("x"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> custom.inPlayAttributes().put("x", "y"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> ClientSerializationProfile.builder().gameAttribute(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldConstructImmutableClientDtosAndOmitNullFieldsInJson() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();

        Value<String> viewValue = Value.of("8", "Entity attribute").alter("9", "+1 hand size");
        ClientValue clientValue = ClientValue.from(viewValue);
        assertThat(clientValue.value()).isEqualTo("9");
        assertThat(clientValue.explanations()).containsExactly("Entity attribute", "+1 hand size");

        List<String> mutableList = new ArrayList<>();
        mutableList.add("Base");
        ClientValue copiedValue = new ClientValue("1", mutableList);
        mutableList.add("Mutated");
        assertThat(copiedValue.explanations()).containsExactly("Base");
        assertThat(new ClientValue("0", null).explanations()).isEmpty();

        ClientChooseAction action = new ClientChooseAction("standard_bleed", minionId, null);
        JsonNode actionJson = MAPPER.readTree(MAPPER.writeValueAsString(action));
        assertThat(actionJson.has("actionId")).isTrue();
        assertThat(actionJson.has("subjectId")).isTrue();
        assertThat(actionJson.has("providerId")).isFalse();

        Map<String, String> gameAttrs = new HashMap<>();
        gameAttrs.put(Attributes.PHASE, "MINION");
        ClientGame clientGame = new ClientGame(gameId, playerId, minionId, gameAttrs);
        gameAttrs.put(Attributes.PHASE, "DISCARD");
        assertThat(clientGame.activePlayerId()).isEqualTo(playerId);
        assertThat(clientGame.impulsePlayerId()).isEqualTo(minionId);
        assertThat(clientGame.attributes()).containsExactlyEntriesOf(Map.of(Attributes.PHASE, "MINION"));
        JsonNode clientGameJson = MAPPER.readTree(MAPPER.writeValueAsString(clientGame));
        assertThat(clientGameJson.get("activePlayerId").asText()).isEqualTo(playerId.toString());
        assertThat(clientGameJson.get("impulsePlayerId").asText()).isEqualTo(minionId.toString());
        ClientGame roundTrippedGame = MAPPER.treeToValue(clientGameJson, ClientGame.class);
        assertThat(roundTrippedGame).isEqualTo(clientGame);

        ClientGame minimalGame = new ClientGame(gameId, null);
        assertThat(minimalGame.activePlayerId()).isNull();
        assertThat(minimalGame.impulsePlayerId()).isNull();
        assertThat(minimalGame.attributes()).isEmpty();
        JsonNode minimalGameJson = MAPPER.readTree(MAPPER.writeValueAsString(minimalGame));
        assertThat(minimalGameJson.has("activePlayerId")).isFalse();
        assertThat(minimalGameJson.has("impulsePlayerId")).isFalse();

        ClientPlayer otherPlayer = new ClientPlayer(
                playerId,
                Map.of(Attributes.PLAYER_NAME, "Bob"),
                Map.of(Attributes.HAND_SIZE, clientValue),
                8,
                55,
                7,
                null);
        JsonNode otherJson = MAPPER.readTree(MAPPER.writeValueAsString(otherPlayer));
        assertThat(otherJson.has("possibleGameActions")).isFalse();
        assertThat(otherJson.get("cryptCount").asInt()).isEqualTo(8);

        ClientEntity handEntity = new ClientEntity(
                UUID.randomUUID(),
                EntityType.CARD,
                Region.HAND,
                playerId,
                "100845",
                null,
                null,
                null);
        JsonNode handJson = MAPPER.readTree(MAPPER.writeValueAsString(handEntity));
        assertThat(handJson.has("attributes")).isFalse();
        assertThat(handJson.has("evaluatedAttributes")).isFalse();
        assertThat(handJson.has("usableGameActions")).isFalse();

        ClientGameUpdate update = new ClientGameUpdate(
                ClientSerializationMode.ALL,
                clientGame,
                List.of(otherPlayer),
                List.of(handEntity),
                List.of());
        JsonNode updateJson = MAPPER.readTree(MAPPER.writeValueAsString(update));
        assertThat(updateJson.get("mode").asText()).isEqualTo("ALL");
        assertThat(updateJson.has("removedEntityIds")).isFalse();

        assertThatThrownBy(() -> ClientValue.from(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientChooseAction(null, minionId, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientGame(null, Map.of())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientPlayer(null, null, null, 0, 0, 0, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientEntity(null, EntityType.CARD, Region.HAND, playerId, null, null, null, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ClientGameUpdate(null, clientGame, null, null, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldConstructAndValidateContextAndPromptDtos() throws Exception {
        UUID playerId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();
        UUID blockerId = UUID.randomUUID();
        UUID cardEntityId = UUID.randomUUID();
        UUID sourceId = UUID.randomUUID();
        UUID combatId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID refId = UUID.randomUUID();
        UUID gameActionId = UUID.randomUUID();

        // ClientPrompts.empty() omits "empty" property and serializes as {}
        ClientPrompts emptyPrompts = ClientPrompts.empty();
        assertThat(emptyPrompts.isEmpty()).isTrue();
        JsonNode emptyPromptsJson = MAPPER.readTree(MAPPER.writeValueAsString(emptyPrompts));
        assertThat(emptyPromptsJson.isObject()).isTrue();
        assertThat(emptyPromptsJson.size()).isZero();

        ClientGameAction gameAction = new ClientGameAction(
                gameActionId, "100845", GameActionType.ACTION, GameActionState.GATHERING_ARGUMENTS,
                playerId, minionId, cardEntityId, null, Attributes.TARGET_PLAYER,
                List.of(Attributes.TARGET_PLAYER), Map.of());
        assertThat(gameAction.arguments()).isNull();
        assertThat(gameAction.remainingArgumentNames()).containsExactly(Attributes.TARGET_PLAYER);

        ClientActionEffect actionEffect = new ClientActionEffect(
                UUID.randomUUID(), "eff-1", GameActionType.MODIFIER, "100100",
                cardEntityId, minionId, playerId, "sup", 0, 0, true, Map.of(Attributes.STEALTH, "1"));
        assertThat(actionEffect.arguments()).containsEntry(Attributes.STEALTH, "1");

        ClientAction action = new ClientAction(
                actionId, "bleed", ActionKind.BLEED, ActionState.SELECT_BLOCKERS, null,
                minionId, playerId, null, null, null, true, UUID.randomUUID(), null, null,
                null, UUID.randomUUID(), 0, List.of(), List.of(), List.of(), playerId, 0,
                1, 0, 2, 1, null, List.of(actionEffect));
        assertThat(action.effects()).containsExactly(actionEffect);
        assertThat(action.arguments()).isNull();

        ClientCastVote vote = new ClientCastVote("MINION", minionId, playerId, VoteSide.FOR, 2);
        ClientCastBallot ballot = new ClientCastBallot(minionId, playerId, VoteSide.AGAINST);
        ClientReferendum ref = new ClientReferendum(
                refId, "kine_resources_contested", ReferendumState.POLLING, null,
                playerId, minionId, actionId, "101040", cardEntityId, null, null,
                playerId, 0, 2, 0, 0, 3, 2, 3, 0, 1, 0, false,
                List.of(), Map.of(), List.of(vote), List.of(ballot));
        assertThat(ref.castVotes()).containsExactly(vote);
        assertThat(ref.castBallots()).containsExactly(ballot);
        assertThat(ref.arguments()).isNull();

        DeclaredStrike domainStrike = DeclaredStrike.builder(StrikeKind.WEAPON_STRIKE)
                .weaponCardId(cardEntityId).firstStrike(true).build();
        ClientDeclaredStrike strikeDto = ClientDeclaredStrike.from(domainStrike);
        assertThat(strikeDto.kind()).isEqualTo(StrikeKind.WEAPON_STRIKE);
        assertThat(strikeDto.firstStrike()).isTrue();

        DamagePacket domainPacket = DamagePacket.builder()
                .packetId(0).targetMinionId(blockerId).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(minionId).damageType(DamageType.NORMAL).initialAmount(3).preventedAmount(1).build();
        ClientDamagePacket packetDto = ClientDamagePacket.from(domainPacket);
        assertThat(packetDto.remaining()).isEqualTo(2);

        PendingRegionChange domainRegionChange = new PendingRegionChange(
                blockerId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE);
        ClientPendingRegionChange regionDto = ClientPendingRegionChange.from(domainRegionChange);
        assertThat(regionDto.targetRegion()).isEqualTo(Region.TORPOR);

        ClientCombatEffect combatEffect = new ClientCombatEffect(
                UUID.randomUUID(), "torn-signpost:inf", CombatEffectDuration.COMBAT,
                0, -1, minionId, cardEntityId, "101993", "inf", null, null, List.of("pot"));
        assertThat(combatEffect.disciplines()).containsExactly("pot");
        ClientCombat combat = new ClientCombat(
                combatId, actionId, minionId, blockerId, playerId, UUID.randomUUID(),
                1, CombatStep.CHOOSE_STRIKES, CombatRange.CLOSE, 0, playerId, 0,
                false, false, false, 4, 1, 0, 0, false, false, null, null,
                strikeDto, null, List.of(packetDto), List.of(regionDto), List.of(combatEffect));
        assertThat(combat.actingStrength()).isEqualTo(4);
        assertThat(combat.pendingDamagePackets()).containsExactly(packetDto);

        StrikeCandidate candidate = StrikeCandidate.builder(StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.LONG, CombatRange.CLOSE).build();
        ClientStrikeOption strikeOpt = ClientStrikeOption.from(candidate);
        assertThat(strikeOpt.allowedRanges()).containsExactly(CombatRange.CLOSE, CombatRange.LONG);

        ClientArgumentPrompt argPrompt = new ClientArgumentPrompt(
                gameActionId, "100845", Attributes.TARGET_PLAYER, List.of(Attributes.TARGET_PLAYER));
        ClientActionPrompt actionPrompt = new ClientActionPrompt(
                actionId, ActionState.SELECT_BLOCKERS, true, false, false, false, List.of());
        ClientReferendumPrompt refPrompt = new ClientReferendumPrompt(
                refId, ReferendumState.POLLING, true, false, 1,
                List.of(new ClientVoteSource(minionId, 2)), List.of());
        ClientCombatPrompt combatPrompt = new ClientCombatPrompt(
                combatId, CombatStep.CHOOSE_STRIKES, minionId, false, false, false,
                List.of(new ClientManeuverOption(sourceId, "man-1", CombatRange.LONG, false, CombatGrantUsage.ONCE_PER_COMBAT)),
                List.of(strikeOpt),
                List.of(new ClientPreventionOption(sourceId, "prev-1", 2, List.of(0),
                        List.of(DamageType.NORMAL), List.of(DamageSourceKind.MINION), CombatGrantUsage.ONCE_PER_COMBAT)),
                List.of(new ClientPressOption(sourceId, "press-1", PressDirection.CONTINUE, true, CombatGrantUsage.ONCE_PER_COMBAT)),
                true);
        assertThat(combatPrompt.strikeCommitted()).isTrue();
        ClientStrikeOption handOpt = new ClientStrikeOption(
                StrikeKind.HAND_STRIKE, null, null, null, false, List.of(CombatRange.CLOSE), 5);
        assertThat(handOpt.damage()).isEqualTo(5);

        ClientPrompts populatedPrompts = new ClientPrompts(argPrompt, actionPrompt, refPrompt, combatPrompt);
        assertThat(populatedPrompts.isEmpty()).isFalse();

        ClientGameUpdate fullUpdate = new ClientGameUpdate(
                ClientSerializationMode.ALL, null, List.of(), List.of(), null,
                gameAction, action, ref, combat, populatedPrompts);
        String json = MAPPER.writeValueAsString(fullUpdate);
        JsonNode root = MAPPER.readTree(json);
        assertThat(root.has("gameAction")).isTrue();
        assertThat(root.has("action")).isTrue();
        assertThat(root.has("referendum")).isTrue();
        assertThat(root.has("combat")).isTrue();
        assertThat(root.get("combat").get("effects").get(0).get("disciplines").get(0).asText())
                .isEqualTo("pot");
        assertThat(root.get("prompts").has("empty")).isFalse();

        assertThatThrownBy(() -> new ClientCastVote("MINION", minionId, playerId, VoteSide.FOR, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientVoteSource(minionId, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientReferendumPrompt(refId, ReferendumState.POLLING, true, false, -1, List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientStrikeOption(StrikeKind.HAND_STRIKE, null, null, null, false, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientPressOption(sourceId, "p", PressDirection.EITHER, false, CombatGrantUsage.UNLIMITED))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientPreventionOption(sourceId, "prev", 0, List.of(), List.of(), List.of(), CombatGrantUsage.UNLIMITED))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClientDamagePacket(0, blockerId, DamageSourceKind.MINION, minionId, null, DamageType.NORMAL, 2, 1, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
