package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.GameActionMap;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerDefinitions;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * Player-level view managing player state including pool, hand, library, crypt,
 * ash heap,
 * victory points, predator/prey relationships, and card drawing.
 */
public class PlayerView extends View {
    private List<CardView> hand;
    private List<CardView> library;
    private List<CardView> ashHeap;
    private List<CardView> crypt;
    private List<CardView> uncontrolled;

    /**
     * Constructs a new player view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the player entity
     */
    public PlayerView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Returns the external client/user identifier associated with this player.
     *
     * @return external player UUID
     */
    public UUID playerExternalId() {
        return mandatoryId(Attributes.PLAYER_EXTERNAL_ID);
    }

    /**
     * Returns the UUID of this player's predator.
     *
     * @return predator player UUID
     */
    public UUID predatorId() {
        return mandatoryId(Attributes.PREDATOR);
    }

    /**
     * Returns the UUID of this player's prey.
     *
     * @return prey player UUID
     */
    public UUID preyId() {
        return mandatoryId(Attributes.PREY);
    }

    /**
     * Resolves and returns the {@link PlayerView} of this player's predator.
     *
     * @return predator player view, or null if unassigned
     */
    public PlayerView predator() {
        return optionalId(Attributes.PREDATOR)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    /**
     * Resolves and returns the {@link PlayerView} of this player's prey.
     *
     * @return prey player view, or null if unassigned
     */
    public PlayerView prey() {
        return optionalId(Attributes.PREY)
                .map(id -> game().getView(id, PlayerView.class))
                .orElse(null);
    }

    /**
     * Computes the official cancel reaction priority order starting from this
     * player:
     * Prey -&gt; Predator -&gt; Grandprey -&gt; Grandpredator.
     *
     * @return unmodifiable list of players in cancel priority order
     */
    public List<PlayerView> cancelOrder() {
        List<PlayerView> order = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        visited.add(id());

        // 1. Prey
        PlayerView pr = prey();
        if (pr != null && visited.add(pr.id())) {
            order.add(pr);
        }

        // 2. Predator
        PlayerView pred = predator();
        if (pred != null && visited.add(pred.id())) {
            order.add(pred);
        }

        // 3. Grandprey (prey of prey)
        if (pr != null) {
            PlayerView grandPrey = pr.prey();
            if (grandPrey != null && visited.add(grandPrey.id())) {
                order.add(grandPrey);
            }
        }

        // 4. Grandpredator (predator of predator)
        if (pred != null) {
            PlayerView grandPred = pred.predator();
            if (grandPred != null && visited.add(grandPred.id())) {
                order.add(grandPred);
            }
        }

        return Collections.unmodifiableList(order);
    }

    /**
     * Returns the player's accumulated victory points.
     *
     * @return victory point count
     */
    public int victoryPoints() {
        return optionalInteger(Attributes.VICTORY_POINTS, 0);
    }

    /**
     * Returns {@code true} if this player has been ousted from the game.
     *
     * @return {@code true} if ousted; {@code false} otherwise
     */
    public boolean isOusted() {
        return optionalBoolean(Attributes.OUSTED, false);
    }

    /**
     * Returns the player's current pool count.
     *
     * @return pool count
     */
    public int pool() {
        return optionalInteger(Attributes.POOL, 0);
    }

    /**
     * Returns the number of transfers available to this player during the influence
     * phase.
     *
     * @return transfers count
     */
    public int transfers() {
        return optionalInteger(Attributes.TRANSFERS, 0);
    }

    /**
     * Returns the player's effective maximum hand size, including active attribute
     * effects.
     *
     * @return effective hand size
     */
    public int handSize() {
        int bellonaCombatBonus = game() != null
                ? game().view().currentCombat()
                .filter(c -> id().equals(c.actingPlayerId()))
                .map(c -> c.optionalInteger(Attributes.GIFT_OF_BELLONA_HAND_BONUS, 0))
                .orElse(0)
                : 0;
        int combatHandBonus = game() != null
                ? game().view().currentCombat()
                .map(c -> c.combatHandSizeBonus(id()))
                .orElse(0)
                : 0;
        // Hourglass of the Mind [TEM] (100941): +1 hand size per counter while attached host is ready.
        int hourglassBonus = game() != null
                ? game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "100941".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.attachedTo()
                        .filter(h -> h.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !h.isAnyContested())
                        .isPresent())
                .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                .sum()
                : 0;
        return Math.max(0, integerValue(Attributes.HAND_SIZE, 0).value()
                + optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0)
                + optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0)
                + optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0)
                + bellonaCombatBonus
                + combatHandBonus
                + hourglassBonus);
    }

    /**
     * Returns extra discard-phase actions granted to this player by ready uncontested permanents
     * via {@link Attributes#EXTRA_DISCARD_PHASE_ACTIONS} attribute effects.
     *
     * @return non-negative extra discard-phase action count
     */
    public int extraDiscardPhaseActions() {
        return Math.max(0, integerValue(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 0).value());
    }

    /**
     * Returns the player's current effective hand size for both drawing up and discarding down,
     * including active {@link Attributes#HAND_SIZE} attribute effects and subtracting active
     * delayed card replacements per VEKN rulings.
     *
     * @return current effective hand size ({@code >= 0})
     */
    public int effectiveHandSize() {
        return Math.max(0, handSize() - delayedReplacementCount());
    }

    /**
     * Collects read-only human-readable explanation lines describing every permanent, temporary,
     * combat, and delayed-replacement modifier currently affecting {@link #effectiveHandSize()}.
     *
     * @return immutable list of explanation lines
     */
    public List<String> effectiveHandSizeExplanations() {
        List<String> explanations = new ArrayList<>(integerValue(Attributes.HAND_SIZE, 0).descriptions());
        int untilUnlock = optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0);
        if (untilUnlock != 0) {
            explanations.add(formatSigned(untilUnlock) + " until unlock");
        }
        int untilDiscard = optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0);
        if (untilDiscard != 0) {
            explanations.add(formatSigned(untilDiscard) + " until discard");
        }
        int untilEot = optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0);
        if (untilEot != 0) {
            explanations.add(formatSigned(untilEot) + " until end of turn");
        }
        if (game() != null) {
            int bellonaBonus = game().view().currentCombat()
                    .filter(c -> id().equals(c.actingPlayerId()))
                    .map(c -> c.optionalInteger(Attributes.GIFT_OF_BELLONA_HAND_BONUS, 0))
                    .orElse(0);
            if (bellonaBonus != 0) {
                explanations.add(formatSigned(bellonaBonus) + " from Gift of Bellona");
            }
            int combatHandBonus = game().view().currentCombat()
                    .map(c -> c.combatHandSizeBonus(id()))
                    .orElse(0);
            if (combatHandBonus != 0) {
                explanations.add(formatSigned(combatHandBonus) + " during combat");
            }
            int hourglassBonus = game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && "100941".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.attachedTo()
                            .filter(h -> h.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !h.isAnyContested())
                            .isPresent())
                    .mapToInt(v -> v.optionalInteger(Attributes.COUNTERS, 0))
                    .sum();
            if (hourglassBonus > 0) {
                explanations.add("+" + hourglassBonus + " from Hourglass of the Mind");
            }
        }
        appendDelayedReplacementExplanations(explanations);
        return List.copyOf(explanations);
    }

    private void appendDelayedReplacementExplanations(List<String> explanations) {
        Map<String, List<DrawContext>> contextsByBucket = parseDelayedDrawContextsByBucket();
        for (Map.Entry<Phase, Integer> entry : parseDelayedReplacements().entrySet()) {
            appendBucketReplacementExplanations(
                    explanations,
                    "PHASE:" + entry.getKey().name(),
                    entry.getValue(),
                    formatDelayedReplacementTimeframe("PHASE:" + entry.getKey().name()),
                    contextsByBucket);
        }
        appendBucketReplacementExplanations(
                explanations,
                "ACTION",
                optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0),
                formatDelayedReplacementTimeframe("ACTION"),
                contextsByBucket);
        appendBucketReplacementExplanations(
                explanations,
                "COMBAT",
                optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0),
                formatDelayedReplacementTimeframe("COMBAT"),
                contextsByBucket);
        appendBucketReplacementExplanations(
                explanations,
                "END_OF_TURN",
                optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0),
                formatDelayedReplacementTimeframe("END_OF_TURN"),
                contextsByBucket);
        appendBucketReplacementExplanations(
                explanations,
                "HAGAR",
                optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0),
                formatDelayedReplacementTimeframe("HAGAR"),
                contextsByBucket);
        for (Map.Entry<String, Integer> entry : parseDelayedConditionReplacements().entrySet()) {
            String bucket = "COND:" + entry.getKey();
            appendBucketReplacementExplanations(
                    explanations,
                    bucket,
                    entry.getValue(),
                    formatDelayedReplacementTimeframe(bucket),
                    contextsByBucket);
        }
    }

    private void appendBucketReplacementExplanations(
            List<String> explanations,
            String bucket,
            int totalCount,
            String timeframe,
            Map<String, List<DrawContext>> contextsByBucket) {
        if (totalCount <= 0) {
            return;
        }
        List<DrawContext> bucketContexts = contextsByBucket.getOrDefault(bucket, List.of());
        int matched = Math.min(totalCount, bucketContexts.size());
        for (int i = 0; i < matched; i++) {
            String cardName = resolveDelayedReplacementCardName(bucketContexts.get(i));
            if (cardName != null && !cardName.isBlank()) {
                explanations.add("-1 from " + cardName + " (delayed replacement " + timeframe + ")");
            } else {
                explanations.add("-1 from delayed replacement (" + timeframe + ")");
            }
        }
        int remaining = totalCount - matched;
        if (remaining > 0) {
            explanations.add("-" + remaining + " from "
                    + (remaining == 1 ? "delayed replacement" : remaining + " delayed replacements")
                    + " (" + timeframe + ")");
        }
    }

    private Map<String, List<DrawContext>> parseDelayedDrawContextsByBucket() {
        Map<String, List<DrawContext>> result = new LinkedHashMap<>();
        String raw = optionalString(Attributes.DELAYED_DRAW_CONTEXTS).orElse("");
        if (raw.isBlank()) {
            return result;
        }
        for (String item : raw.split(";")) {
            int sep = item.indexOf('=');
            if (sep <= 0 || sep >= item.length() - 1) {
                continue;
            }
            String bucket = item.substring(0, sep);
            DrawContext.decode(item.substring(sep + 1))
                    .ifPresent(ctx -> result.computeIfAbsent(bucket, k -> new ArrayList<>()).add(ctx));
        }
        return result;
    }

    private String resolveDelayedReplacementCardName(DrawContext ctx) {
        if (ctx == null || game() == null) {
            return null;
        }
        String defId = ctx.sourceCardDefId();
        if (defId != null && !defId.isBlank() && game().cards() != null) {
            try {
                Card card = game().cards().byId(defId);
                if (card != null && card.name() != null && !card.name().isBlank()) {
                    return card.name();
                }
            } catch (RuntimeException ignored) {
                // fall through to entity lookup
            }
        }
        UUID cardEntityId = ctx.sourceCardId();
        if (cardEntityId != null && game().hasView(cardEntityId)) {
            return game().getView(cardEntityId).optionalCard().map(Card::name).orElse(null);
        }
        return null;
    }

    private static String formatDelayedReplacementTimeframe(String bucket) {
        if (bucket != null && bucket.startsWith("COND:")) {
            String cond = bucket.substring("COND:".length());
            if (cond.startsWith("WHILE_IN_PLAY:")) {
                return "while in play";
            }
            return switch (cond) {
                case "DIABLERIE" -> "until a vampire commits diablerie";
                case "TORPOR_TO_READY" -> "until a vampire leaves torpor";
                case "OUST" -> "until a Methuselah is ousted";
                case "PREY_OUST" -> "until your prey is ousted";
                case "TITLED_TO_TORPOR" -> "until a titled vampire goes to torpor";
                case "HUNT" -> "until a vampire successfully hunts";
                case "LIAISON" -> "until a vampire becomes a liaison";
                default -> "delayed";
            };
        }
        return switch (bucket) {
            case "PHASE:UNLOCK" -> "until next unlock phase";
            case "PHASE:MASTER" -> "until next master phase";
            case "PHASE:MINION" -> "until next minion phase";
            case "PHASE:INFLUENCE" -> "until next influence phase";
            case "PHASE:DISCARD" -> "until discard phase";
            case "ACTION" -> "until end of action";
            case "COMBAT" -> "until end of combat";
            case "END_OF_TURN" -> "until end of turn";
            case "HAGAR" -> "while Hagar Stone is unlocked";
            default -> "delayed";
        };
    }

    /**
     * Collects read-only explanation lines for active modifiers affecting this player's
     * {@link Attributes#MASTER_ACTIONS}.
     *
     * @return immutable list of explanation lines
     */
    public List<String> masterActionExplanations() {
        List<String> explanations = new ArrayList<>();
        if (game() != null) {
            game().views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isAnyContested()
                            && id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && v.optionalCard()
                            .map(c -> Boolean.parseBoolean(c.get(Attributes.TWO_BASE_MASTER_PHASE_ACTIONS)))
                            .orElse(false))
                    .forEach(v -> explanations.add("+1 base master phase action ("
                            + v.optionalCard().map(Card::name).orElse("minion") + ")"));
        }
        int bonusNext = optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
        if (bonusNext > 0) {
            explanations.add("+" + bonusNext + " bonus next master phase");
        }
        int penaltyNext = optionalInteger(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY, 0);
        if (penaltyNext > 0) {
            explanations.add("-" + penaltyNext + " penalty next master phase");
        }
        return List.copyOf(explanations);
    }

    /**
     * Collects read-only explanation lines for active permanents and turn bonuses affecting this
     * player's influence {@link Attributes#TRANSFERS}.
     *
     * @return immutable list of explanation lines
     */
    public List<String> transferExplanations() {
        List<String> explanations = new ArrayList<>();
        if (game() != null) {
            game().views()
                    .filter(v -> !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> {
                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                        return r == Region.READY || r == Region.IN_PLAY;
                    })
                    .forEach(v -> {
                        Value<Integer> bonusVal = v.integerValue(Attributes.INFLUENCE_BONUS_TRANSFERS, 0);
                        int bonus = bonusVal.value();
                        if (bonus != 0) {
                            String cardName = v.optionalCard().map(Card::name).orElse("card");
                            explanations.add(formatSigned(bonus) + " transfer"
                                    + (Math.abs(bonus) == 1 ? "" : "s") + " from " + cardName);
                        }
                    });
        }
        int bonusThisTurn = optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0);
        if (bonusThisTurn != 0) {
            explanations.add(formatSigned(bonusThisTurn) + " transfer"
                    + (Math.abs(bonusThisTurn) == 1 ? "" : "s") + " bonus this turn");
        }
        return List.copyOf(explanations);
    }

    /**
     * Collects read-only explanation lines for active permanents granting extra discard phase
     * actions via {@link Attributes#EXTRA_DISCARD_PHASE_ACTIONS}.
     *
     * @return immutable list of explanation lines
     */
    public List<String> discardActionExplanations() {
        return integerValue(Attributes.EXTRA_DISCARD_PHASE_ACTIONS, 0).descriptions().stream()
                .filter(e -> e != null && !e.isBlank() && !"Entity attribute".equalsIgnoreCase(e.trim()))
                .toList();
    }

    private static String formatSigned(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }

    /**
     * Records one card whose replacement is delayed until the controller's next
     * occurrence of {@code releasePhase}.
     *
     * @param releasePhase the phase at which replacement resumes, must not be null
     */
    public void addDelayedReplacement(Phase releasePhase) {
        addDelayedReplacement(releasePhase, null);
    }

    /**
     * Records one card whose replacement (with optional {@link DrawContext}) is delayed until
     * the controller's next occurrence of {@code releasePhase}.
     *
     * @param releasePhase the phase at which replacement resumes, must not be null
     * @param context      optional draw context to promote on release
     */
    public void addDelayedReplacement(Phase releasePhase, DrawContext context) {
        if (releasePhase == null) {
            return;
        }
        Map<Phase, Integer> counts = parseDelayedReplacements();
        counts.merge(releasePhase, 1, Integer::sum);
        writeDelayedReplacements(counts);
        if (context != null) {
            addDelayedDrawContext("PHASE:" + releasePhase.name(), context);
        }
    }

    /**
     * Removes one pending delayed card replacement for {@code releasePhase} (e.g., when
     * cancelling an action before its arguments are submitted).
     *
     * @param releasePhase the phase whose delayed replacement count should be decremented
     */
    public void removeDelayedReplacement(Phase releasePhase) {
        removeDelayedReplacement(releasePhase, null);
    }

    /**
     * Removes one pending delayed card replacement for {@code releasePhase} and optionally
     * removes the matching delayed {@link DrawContext} for {@code sourceCardId}.
     *
     * @param releasePhase the phase whose delayed replacement count should be decremented
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedReplacement(Phase releasePhase, UUID sourceCardId) {
        if (releasePhase == null) {
            return;
        }
        Map<Phase, Integer> counts = parseDelayedReplacements();
        Integer current = counts.get(releasePhase);
        if (current == null || current <= 0) {
            return;
        }
        if (current == 1) {
            counts.remove(releasePhase);
        } else {
            counts.put(releasePhase, current - 1);
        }
        writeDelayedReplacements(counts);
        if (sourceCardId != null) {
            removeDelayedDrawContext("PHASE:" + releasePhase.name(), sourceCardId);
        }
    }

    /**
     * Returns the total number of pending delayed card replacements across all
     * buckets (phase, action, combat, Hagar Stone, and Nedal). Each unreplaced
     * card acts as a temporary {@code -1} modifier to {@link #effectiveHandSize()}.
     *
     * @return pending delayed replacement count
     */
    public int delayedReplacementCount() {
        int phaseCount = parseDelayedReplacements().values().stream().mapToInt(Integer::intValue).sum();
        int actionCount = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        int combatCount = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        int endOfTurnCount = optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0);
        int hagarCount = optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0);
        int condCount = parseDelayedConditionReplacements().values().stream().mapToInt(Integer::intValue).sum();
        return phaseCount + actionCount + combatCount + endOfTurnCount + hagarCount + condCount;
    }

    /**
     * Records one card whose replacement is delayed until {@code conditionKey} is met
     * (e.g. {@code "DIABLERIE"}, {@code "TORPOR_TO_READY"}, {@code "WHILE_IN_PLAY:<uuid>"}).
     *
     * @param conditionKey non-blank release condition key
     * @param context      optional draw context to promote on release
     */
    public void addDelayedConditionReplacement(String conditionKey, DrawContext context) {
        if (conditionKey == null || conditionKey.isBlank()) {
            return;
        }
        String key = conditionKey.trim();
        Map<String, Integer> counts = parseDelayedConditionReplacements();
        counts.merge(key, 1, Integer::sum);
        writeDelayedConditionReplacements(counts);
        if (context != null) {
            addDelayedDrawContext("COND:" + key, context);
        }
    }

    /**
     * Removes one pending condition-gated delayed replacement (e.g., when a card is canceled as played).
     *
     * @param conditionKey release condition key
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedConditionReplacement(String conditionKey, UUID sourceCardId) {
        if (conditionKey == null || conditionKey.isBlank()) {
            return;
        }
        String key = conditionKey.trim();
        Map<String, Integer> counts = parseDelayedConditionReplacements();
        Integer current = counts.get(key);
        if (current == null || current <= 0) {
            return;
        }
        if (current == 1) {
            counts.remove(key);
        } else {
            counts.put(key, current - 1);
        }
        writeDelayedConditionReplacements(counts);
        if (sourceCardId != null) {
            removeDelayedDrawContext("COND:" + key, sourceCardId);
        }
    }

    /**
     * Releases all pending delayed replacements matching {@code conditionKey}, promoting any
     * associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @param conditionKey release condition key
     * @return number of delayed replacements released
     */
    public int releaseDelayedConditionReplacements(String conditionKey) {
        if (conditionKey == null || conditionKey.isBlank()) {
            return 0;
        }
        String key = conditionKey.trim();
        Map<String, Integer> counts = parseDelayedConditionReplacements();
        Integer released = counts.remove(key);
        if (released == null || released <= 0) {
            return 0;
        }
        writeDelayedConditionReplacements(counts);
        promoteDelayedDrawContexts("COND:" + key);
        return released;
    }

    private Map<String, Integer> parseDelayedConditionReplacements() {
        Map<String, Integer> result = new LinkedHashMap<>();
        String raw = optionalString(Attributes.DELAYED_CONDITION_REPLACEMENTS).orElse("");
        if (raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            int sep = entry.lastIndexOf('=');
            if (sep <= 0 || sep >= entry.length() - 1) {
                continue;
            }
            String key = entry.substring(0, sep).trim();
            try {
                int count = Integer.parseInt(entry.substring(sep + 1).trim());
                if (!key.isBlank() && count > 0) {
                    result.merge(key, count, Integer::sum);
                }
            } catch (NumberFormatException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    private void writeDelayedConditionReplacements(Map<String, Integer> counts) {
        if (counts.isEmpty()) {
            set(Attributes.DELAYED_CONDITION_REPLACEMENTS, (String) null);
            return;
        }
        String joined = counts.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey() + "=" + e.getValue())
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        set(Attributes.DELAYED_CONDITION_REPLACEMENTS, joined.isEmpty() ? null : joined);
    }

    /**
     * Records one card whose replacement is delayed while {@code Hagar Stone} is unlocked
     * during this player's turn (acting as a temporary {@code -1} hand-size modifier until
     * Hagar locks, leaves ready, or the turn ends).
     *
     * @param context optional draw context to promote on release
     */
    public void addDelayedHagarReplacement(DrawContext context) {
        int current = optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0);
        set(Attributes.DELAYED_HAGAR_REPLACEMENTS, current + 1);
        if (context != null) {
            addDelayedDrawContext("HAGAR", context);
        }
    }

    /**
     * Removes one pending Hagar Stone delayed replacement (e.g. when cancelling argument gathering).
     *
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedHagarReplacement(UUID sourceCardId) {
        int current = optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0);
        if (current <= 1) {
            set(Attributes.DELAYED_HAGAR_REPLACEMENTS, (String) null);
        } else {
            set(Attributes.DELAYED_HAGAR_REPLACEMENTS, current - 1);
        }
        if (sourceCardId != null) {
            removeDelayedDrawContext("HAGAR", sourceCardId);
        }
    }

    /**
     * Releases and clears any card replacements delayed by {@code Hagar Stone},
     * promoting any associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @return number of delayed Hagar Stone replacements released
     */
    public int releaseDelayedHagarReplacements() {
        int current = optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_HAGAR_REPLACEMENTS, (String) null);
        promoteDelayedDrawContexts("HAGAR");
        return current;
    }

    /**
     * Records one card whose replacement is delayed until the current minion action ends
     * (e.g. {@code Elder Intervention}).
     */
    public void addDelayedActionReplacement() {
        addDelayedActionReplacement(null);
    }

    /**
     * Records one card whose replacement (with optional {@link DrawContext}) is delayed until
     * the current minion action ends.
     *
     * @param context optional draw context to promote when the action ends
     */
    public void addDelayedActionReplacement(DrawContext context) {
        int current = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        set(Attributes.DELAYED_ACTION_REPLACEMENTS, current + 1);
        if (context != null) {
            addDelayedDrawContext("ACTION", context);
        }
    }

    /**
     * Removes one pending delayed action replacement (e.g. when cancelling argument gathering).
     *
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedActionReplacement(UUID sourceCardId) {
        int current = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        if (current <= 1) {
            set(Attributes.DELAYED_ACTION_REPLACEMENTS, (String) null);
        } else {
            set(Attributes.DELAYED_ACTION_REPLACEMENTS, current - 1);
        }
        if (sourceCardId != null) {
            removeDelayedDrawContext("ACTION", sourceCardId);
        }
    }

    /**
     * Releases and clears any card replacements delayed until the end of the current action,
     * promoting any associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @return number of delayed action replacements released
     */
    public int releaseDelayedActionReplacements() {
        int current = optionalInteger(Attributes.DELAYED_ACTION_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_ACTION_REPLACEMENTS, (String) null);
        if (deferDelayedReplacementsToHagarIfActive("ACTION", current)) {
            return 0;
        }
        promoteDelayedDrawContexts("ACTION");
        return current;
    }

    /**
     * Records one card whose replacement is delayed until the current combat ends
     * (e.g. {@code Fake Out}, {@code Lucky Blow}, {@code Roll}).
     */
    public void addDelayedCombatReplacement() {
        addDelayedCombatReplacement(null);
    }

    /**
     * Records one card whose replacement (with optional {@link DrawContext}) is delayed until
     * the current combat ends.
     *
     * @param context optional draw context to promote when combat ends
     */
    public void addDelayedCombatReplacement(DrawContext context) {
        int current = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        set(Attributes.DELAYED_COMBAT_REPLACEMENTS, current + 1);
        if (context != null) {
            addDelayedDrawContext("COMBAT", context);
        }
    }

    /**
     * Removes one pending delayed combat replacement (e.g. when cancelling argument gathering).
     *
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedCombatReplacement(UUID sourceCardId) {
        int current = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        if (current <= 1) {
            set(Attributes.DELAYED_COMBAT_REPLACEMENTS, (String) null);
        } else {
            set(Attributes.DELAYED_COMBAT_REPLACEMENTS, current - 1);
        }
        if (sourceCardId != null) {
            removeDelayedDrawContext("COMBAT", sourceCardId);
        }
    }

    /**
     * Releases and clears any card replacements delayed until the end of the current combat,
     * promoting any associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @return number of delayed combat replacements released
     */
    public int releaseDelayedCombatReplacements() {
        int current = optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_COMBAT_REPLACEMENTS, (String) null);
        if (deferDelayedReplacementsToHagarIfActive("COMBAT", current)) {
            return 0;
        }
        promoteDelayedDrawContexts("COMBAT");
        return current;
    }

    /**
     * Records one card whose replacement (with optional {@link DrawContext}) is delayed until
     * the end of the current turn (e.g. {@code Sonar}).
     *
     * @param context optional draw context to promote when the current turn ends
     */
    public void addDelayedEndOfTurnReplacement(DrawContext context) {
        int current = optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0);
        set(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, current + 1);
        if (context != null) {
            addDelayedDrawContext("END_OF_TURN", context);
        }
    }

    /**
     * Removes one pending end-of-turn delayed replacement (e.g. when cancelling argument gathering
     * or cancelling a card as played per {@code [LSJ 20080630]}).
     *
     * @param sourceCardId optional card entity UUID whose delayed context should be removed
     */
    public void removeDelayedEndOfTurnReplacement(UUID sourceCardId) {
        int current = optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0);
        if (current <= 1) {
            set(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, (String) null);
        } else {
            set(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, current - 1);
        }
        if (sourceCardId != null) {
            removeDelayedDrawContext("END_OF_TURN", sourceCardId);
        }
    }

    /**
     * Releases and clears any card replacements delayed until after the current turn,
     * promoting any associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @return number of end-of-turn delayed replacements released
     */
    public int releaseDelayedEndOfTurnReplacements() {
        int current = optionalInteger(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, 0);
        if (current <= 0) {
            return 0;
        }
        set(Attributes.DELAYED_END_OF_TURN_REPLACEMENTS, (String) null);
        if (deferDelayedReplacementsToHagarIfActive("END_OF_TURN", current)) {
            return 0;
        }
        promoteDelayedDrawContexts("END_OF_TURN");
        return current;
    }

    /**
     * Releases and clears any delayed card replacements scheduled for {@code phase},
     * promoting any associated delayed {@link DrawContext} entries into the pending draw queue.
     *
     * @param phase the phase being entered, must not be null
     * @return number of delayed replacements released
     */
    public int releaseDelayedReplacements(Phase phase) {
        if (phase == null) {
            return 0;
        }
        Map<Phase, Integer> counts = parseDelayedReplacements();
        Integer released = counts.remove(phase);
        if (released == null || released <= 0) {
            return 0;
        }
        writeDelayedReplacements(counts);
        String bucket = "PHASE:" + phase.name();
        if (deferDelayedReplacementsToHagarIfActive(bucket, released)) {
            return 0;
        }
        promoteDelayedDrawContexts(bucket);
        return released;
    }

    /**
     * Appends a pending {@link DrawContext} to this player's serialized FIFO draw context queue.
     *
     * @param context draw context to enqueue, ignored if null
     */
    public void enqueueDrawContext(DrawContext context) {
        if (context == null) {
            return;
        }
        List<DrawContext> list = DrawContext.decodeList(optionalString(Attributes.PENDING_DRAW_CONTEXTS).orElse(""));
        list.add(context);
        set(Attributes.PENDING_DRAW_CONTEXTS, DrawContext.encodeList(list));
    }

    /**
     * Removes the most recent pending {@link DrawContext} associated with {@code sourceCardId}
     * (used when cancelling a card play during argument gathering).
     *
     * @param sourceCardId card entity UUID to remove, ignored if null
     */
    public void removePendingDrawContextForCard(UUID sourceCardId) {
        if (sourceCardId == null) {
            return;
        }
        List<DrawContext> list = DrawContext.decodeList(optionalString(Attributes.PENDING_DRAW_CONTEXTS).orElse(""));
        for (int i = list.size() - 1; i >= 0; i--) {
            if (sourceCardId.equals(list.get(i).sourceCardId())) {
                list.remove(i);
                set(Attributes.PENDING_DRAW_CONTEXTS, DrawContext.encodeList(list));
                return;
            }
        }
    }

    /**
     * Removes and returns the oldest pending {@link DrawContext} from this player's queue,
     * if any is present.
     *
     * @return the next pending {@link DrawContext}, or empty if none queued
     */
    public Optional<DrawContext> pollPendingDrawContext() {
        List<DrawContext> list = DrawContext.decodeList(optionalString(Attributes.PENDING_DRAW_CONTEXTS).orElse(""));
        if (list.isEmpty()) {
            return Optional.empty();
        }
        DrawContext next = list.removeFirst();
        set(Attributes.PENDING_DRAW_CONTEXTS, DrawContext.encodeList(list));
        return Optional.of(next);
    }

    /**
     * Clears any queued non-direct replacement contexts (for instance when a card was played
     * while above hand size so no hand-size replacement draw occurs).
     */
    public void clearNonDirectDrawContexts() {
        List<DrawContext> list = DrawContext.decodeList(optionalString(Attributes.PENDING_DRAW_CONTEXTS).orElse(""));
        if (list.isEmpty()) {
            return;
        }
        List<DrawContext> remaining = list.stream()
                .filter(c -> c.cause() == DrawCause.DIRECT_LIBRARY_DRAW)
                .toList();
        set(Attributes.PENDING_DRAW_CONTEXTS, DrawContext.encodeList(remaining));
    }

    /**
     * Returns the {@link DrawContext} currently being resolved by the draw replacement pipeline.
     *
     * @return optional active draw context
     */
    public Optional<DrawContext> activeDrawContext() {
        return optionalString(Attributes.ACTIVE_DRAW_CONTEXT).flatMap(DrawContext::decode);
    }

    /**
     * Sets or clears the currently active {@link DrawContext}.
     *
     * @param context draw context to store, or {@code null} to clear
     */
    public void setActiveDrawContext(DrawContext context) {
        set(Attributes.ACTIVE_DRAW_CONTEXT, context != null ? context.encode() : (String) null);
    }

    /**
     * Returns and clears the currently active {@link DrawContext}.
     *
     * @return optional previously active draw context
     */
    public Optional<DrawContext> consumeActiveDrawContext() {
        Optional<DrawContext> current = activeDrawContext();
        set(Attributes.ACTIVE_DRAW_CONTEXT, (String) null);
        return current;
    }

    /**
     * Returns the number of explicit library draws queued through the draw replacement pipeline.
     *
     * @return pending direct library draw count ({@code >= 0})
     */
    public int pendingDirectDraws() {
        return Math.max(0, optionalInteger(Attributes.PENDING_DIRECT_DRAWS, 0));
    }

    /**
     * Adds {@code count} explicit library draws to this player's draw replacement queue.
     *
     * @param count number of cards to draw (ignored if {@code <= 0})
     */
    public void addPendingDirectDraws(int count) {
        if (count <= 0) {
            return;
        }
        set(Attributes.PENDING_DIRECT_DRAWS, pendingDirectDraws() + count);
    }

    /**
     * Decrements the pending direct library draw count by 1 (clearing the attribute at 0).
     */
    public void decrementPendingDirectDraws() {
        int current = pendingDirectDraws();
        if (current <= 1) {
            set(Attributes.PENDING_DIRECT_DRAWS, (String) null);
        } else {
            set(Attributes.PENDING_DIRECT_DRAWS, current - 1);
        }
    }

    /**
     * Clears all pending direct library draws (for example when the library is empty and no
     * replacement draw is available).
     */
    public void clearPendingDirectDraws() {
        set(Attributes.PENDING_DIRECT_DRAWS, (String) null);
    }

    /**
     * Records a replacement option key as declined by this player for the current active draw.
     *
     * @param key canonical replacement key, ignored if null or blank
     */
    public void addDeclinedDrawReplacement(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        String raw = optionalString(Attributes.DECLINED_DRAW_REPLACEMENTS).orElse("");
        if (raw.isBlank()) {
            set(Attributes.DECLINED_DRAW_REPLACEMENTS, key);
            return;
        }
        for (String existing : raw.split(";")) {
            if (key.equals(existing)) {
                return;
            }
        }
        set(Attributes.DECLINED_DRAW_REPLACEMENTS, raw + ";" + key);
    }

    /**
     * Tests whether {@code key} was already declined by this player for the current active draw.
     *
     * @param key canonical replacement key
     * @return {@code true} if declined
     */
    public boolean isDrawReplacementDeclined(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        String raw = optionalString(Attributes.DECLINED_DRAW_REPLACEMENTS).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String existing : raw.split(";")) {
            if (key.equals(existing)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Clears all declined replacement keys once the current draw finishes.
     */
    public void clearDeclinedDrawReplacements() {
        set(Attributes.DECLINED_DRAW_REPLACEMENTS, (String) null);
    }

    private void addDelayedDrawContext(String bucket, DrawContext context) {
        String entry = bucket + "=" + context.encode();
        String raw = optionalString(Attributes.DELAYED_DRAW_CONTEXTS).orElse("");
        set(Attributes.DELAYED_DRAW_CONTEXTS, raw.isBlank() ? entry : raw + ";" + entry);
    }

    private void removeDelayedDrawContext(String bucket, UUID sourceCardId) {
        String raw = optionalString(Attributes.DELAYED_DRAW_CONTEXTS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        List<String> entries = new ArrayList<>(List.of(raw.split(";")));
        String prefix = bucket + "=";
        for (int i = entries.size() - 1; i >= 0; i--) {
            String item = entries.get(i);
            if (item.startsWith(prefix)) {
                Optional<DrawContext> decoded = DrawContext.decode(item.substring(prefix.length()));
                if (decoded.isPresent() && sourceCardId.equals(decoded.get().sourceCardId())) {
                    entries.remove(i);
                    set(Attributes.DELAYED_DRAW_CONTEXTS,
                            entries.isEmpty() ? (String) null : String.join(";", entries));
                    return;
                }
            }
        }
    }

    private boolean deferDelayedReplacementsToHagarIfActive(String fromBucket, int count) {
        if (count <= 0
                || !game().view().optionalId(Attributes.ACTIVE_PLAYER).map(id()::equals).orElse(false)) {
            return false;
        }
        List<View> unlockedHagars = game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "200560".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList();
        if (unlockedHagars.isEmpty()) {
            return false;
        }
        unlockedHagars.forEach(h -> h.set(net.vekn.vtes.cards.crypt.CryptCardsHtoI.HAGAR_DELAYED_DRAW, true));
        int existing = optionalInteger(Attributes.DELAYED_HAGAR_REPLACEMENTS, 0);
        set(Attributes.DELAYED_HAGAR_REPLACEMENTS, existing + count);
        transferDelayedDrawContexts(fromBucket, "HAGAR");
        return true;
    }

    private void transferDelayedDrawContexts(String fromBucket, String toBucket) {
        String raw = optionalString(Attributes.DELAYED_DRAW_CONTEXTS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        String fromPrefix = fromBucket + "=";
        String toPrefix = toBucket + "=";
        List<String> updated = new ArrayList<>();
        for (String item : raw.split(";")) {
            if (item.startsWith(fromPrefix)) {
                updated.add(toPrefix + item.substring(fromPrefix.length()));
            } else if (!item.isBlank()) {
                updated.add(item);
            }
        }
        set(Attributes.DELAYED_DRAW_CONTEXTS, updated.isEmpty() ? (String) null : String.join(";", updated));
    }

    private void promoteDelayedDrawContexts(String bucket) {
        String raw = optionalString(Attributes.DELAYED_DRAW_CONTEXTS).orElse("");
        if (raw.isBlank()) {
            return;
        }
        String prefix = bucket + "=";
        List<String> kept = new ArrayList<>();
        for (String item : raw.split(";")) {
            if (item.startsWith(prefix)) {
                DrawContext.decode(item.substring(prefix.length()))
                        .map(DrawContext::asDelayed)
                        .ifPresent(this::enqueueDrawContext);
            } else if (!item.isBlank()) {
                kept.add(item);
            }
        }
        set(Attributes.DELAYED_DRAW_CONTEXTS, kept.isEmpty() ? (String) null : String.join(";", kept));
    }

    private Map<Phase, Integer> parseDelayedReplacements() {
        Map<Phase, Integer> result = new EnumMap<>(Phase.class);
        String raw = optionalString(Attributes.DELAYED_REPLACEMENTS).orElse("");
        if (raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String[] parts = entry.trim().split("=", 2);
            if (parts.length == 2) {
                try {
                    Phase p = Phase.valueOf(parts[0].trim());
                    int count = Integer.parseInt(parts[1].trim());
                    if (count > 0) {
                        result.merge(p, count, Integer::sum);
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return result;
    }

    private void writeDelayedReplacements(Map<Phase, Integer> counts) {
        if (counts.isEmpty()) {
            set(Attributes.DELAYED_REPLACEMENTS, (String) null);
            return;
        }
        String joined = counts.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey().name() + "=" + e.getValue())
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        set(Attributes.DELAYED_REPLACEMENTS, joined.isEmpty() ? null : joined);
    }

    /**
     * Returns the number of master action counters available to this player.
     *
     * @return master actions count
     */
    public int masterActions() {
        return optionalInteger(Attributes.MASTER_ACTIONS, 0);
    }

    /**
     * Returns the number of discard phase actions available to this player during
     * {@link net.vekn.vtes.enums.Phase#DISCARD}.
     *
     * @return discard actions count
     */
    public int discardActions() {
        return optionalInteger(Attributes.DISCARD_ACTIONS, 0);
    }

    /**
     * Returns the sorted list of cards currently in this player's library.
     *
     * @return list of library card views
     */
    public List<CardView> library() {
        return library != null ? library : fetchLibrary();
    }

    /**
     * Returns the sorted list of cards currently in this player's ash heap (discard
     * pile).
     *
     * @return list of ash heap card views
     */
    public List<CardView> ashHeap() {
        return ashHeap != null ? ashHeap : fetchAshHeap();
    }

    /**
     * Returns the sorted list of cards currently in this player's crypt.
     *
     * @return list of crypt card views
     */
    public List<CardView> crypt() {
        return crypt != null ? crypt : fetchCrypt();
    }

    /**
     * Returns the sorted list of cards currently in this player's uncontrolled
     * region.
     *
     * @return list of uncontrolled card views
     */
    public List<CardView> uncontrolled() {
        return uncontrolled != null ? uncontrolled : fetchUncontrolled();
    }

    /**
     * Returns the list of cards currently in this player's research area ({@link Region#RESEARCH}),
     * e.g. for {@code Development} ({@code 100535}).
     *
     * @return list of research-area card views controlled by this player
     */
    public List<CardView> researchArea() {
        return game().views()
                .filter(CardView.class::isInstance)
                .map(CardView.class::cast)
                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.RESEARCH)
                .filter(c -> id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null)))
                .toList();
    }

    @Override
    protected List<String> intrinsicGameActionIds() {
        return List.of(
                StandardGameActions.DRAW_CARD,
                StandardGameActions.DISCARD_CARD,
                StandardGameActions.INFLUENCE_DRAW_CRYPT,
                StandardGameActions.EDGE_UNLOCK_POOL,
                StandardGameActions.BURN_POLITICAL_CARD_FOR_VOTE,
                StandardGameActions.END_PHASE,
                StandardGameActions.PASS_CANCEL_PRIORITY);
    }

    @Override
    public List<AttributeEffect> allAttributeEffects() {
        List<AttributeEffect> all = new ArrayList<>(super.allAttributeEffects());
        all.addAll(readyMinionHandSizeEffects());
        return Collections.unmodifiableList(all);
    }

    @Override
    protected List<AttributeEffect> extraAttributeEffects() {
        return readyMinionHandSizeEffects();
    }

    private List<AttributeEffect> readyMinionHandSizeEffects() {
        if (game() == null) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>();
        List<View> attached = attachedViews();
        for (View v : game().views().toList()) {
            Region viewRegion = v.optionalEnum(Attributes.REGION, Region.class, null);
            boolean isReady = viewRegion == Region.READY;
            boolean isTorpor = viewRegion == Region.TORPOR;
            if (isReady
                    && !v.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                    && "201268".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && !isOusted()) {
                // Servius Marius Pustula (201268): each Methuselah gets +X hand size,
                // where X is the number of ready vampires with capacity above 7 they control.
                int bigVamps = (int) game().views()
                        .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(m -> !m.isAnyContested())
                        .filter(m -> id().equals(m.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(m -> net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), m))
                        .filter(m -> m.integerValue(Attributes.CAPACITY, 0).value() > 7)
                        .count();
                if (bigVamps > 0) {
                    int bonus = bigVamps;
                    effects.add(new AttributeEffect() {
                        @Override
                        public String attribute() {
                            return Attributes.HAND_SIZE;
                        }

                        @Override
                        public Value<String> alter(Value<String> current) {
                            int base = current != null && current.value() != null
                                    ? Integer.parseInt(current.value())
                                    : 7;
                            return (current != null ? current : Value.of(Integer.toString(base)))
                                    .alter(Integer.toString(base + bonus),
                                            "+" + bonus + " from Servius Marius Pustula");
                        }
                    });
                }
            }
            if (isReady
                    && !v.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                    && "201379".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && !isOusted()) {
                // Tomaine (201379): while Tomaine is ready and your prey controls a ready Sabbat vampire,
                // your prey gets +1 hand size.
                UUID tomaineCtrlId = v.optionalId(Attributes.CONTROLLER).orElse(null);
                PlayerView tomaineCtrl = tomaineCtrlId != null ? game().view().player(tomaineCtrlId) : null;
                PlayerView tomainePrey = tomaineCtrl != null && !tomaineCtrl.isOusted() ? tomaineCtrl.prey() : null;
                if (tomainePrey != null && id().equals(tomainePrey.id())) {
                    boolean preyControlsReadySabbat = game().views()
                            .filter(m -> m.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                            .filter(m -> !m.isAnyContested())
                            .filter(m -> id().equals(m.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .anyMatch(m -> net.vekn.vtes.cards.CardRequirements.isVampire().test(game(), m)
                                    && net.vekn.vtes.cards.CardRequirements.hasSect(net.vekn.vtes.enums.Sect.SABBAT)
                                    .test(game(), m));
                    if (preyControlsReadySabbat) {
                        effects.add(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.HAND_SIZE;
                            }

                            @Override
                            public Value<String> alter(Value<String> current) {
                                int base = current != null && current.value() != null
                                        ? Integer.parseInt(current.value())
                                        : 7;
                                return (current != null ? current : Value.of(Integer.toString(base)))
                                        .alter(Integer.toString(base + 1), "+1 from Tomaine");
                            }
                        });
                    }
                }
            }
            if ((isReady || isTorpor)
                    && !v.isAnyContested()
                    && id().equals(v.controllerId())
                    && !attached.contains(v)) {
                for (AttributeEffect eff : v.providedAttributeEffects(this)) {
                    if ((Attributes.HAND_SIZE.equals(eff.attribute())
                            || Attributes.EXTRA_DISCARD_PHASE_ACTIONS.equals(eff.attribute()))
                            && (isReady || eff.appliesInTorpor())) {
                        effects.add(eff);
                    }
                }
                if (isReady) {
                    for (View att : v.attachedViews()) {
                        if (att.isContested()) {
                            continue;
                        }
                        for (AttributeEffect eff : att.providedAttributeEffects(v)) {
                            if (Attributes.HAND_SIZE.equals(eff.attribute())
                                    && eff.appliesTo(Attributes.HAND_SIZE, att, v)) {
                                effects.add(new AttributeEffect() {
                                    @Override
                                    public String attribute() {
                                        return Attributes.HAND_SIZE;
                                    }

                                    @Override
                                    public Value<String> alter(Value<String> current) {
                                        return eff.alter(v, current);
                                    }

                                    @Override
                                    public Value<String> alter(View host, Value<String> current) {
                                        return eff.alter(v, current);
                                    }
                                });
                            }
                        }
                    }
                }
            }
        }
        return effects;
    }

    @Override
    protected List<GameActionDefinition> dynamicGameActions() {
        if (game() == null || game().gameActionDefinitions() == null) {
            return List.of();
        }
        List<GameActionDefinition> extras = null;
        if (game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            for (String cancelId : List.of(
                    StandardGameActions.TRUE_LOVES_FACE_CANCEL,
                    StandardGameActions.CROCODILES_TONGUE_CANCEL,
                    StandardGameActions.FALSE_RESONANCE_ACTIVATE_CANCEL,
                    StandardGameActions.TARGET_VITALS_CANCEL)) {
                GameActionDefinition cancelDef = game().gameActionDefinitions().findById(cancelId).orElse(null);
                if (cancelDef != null && cancelDef.isUsable(game(), this)) {
                    if (extras == null) {
                        extras = new ArrayList<>();
                    }
                    extras.add(cancelDef);
                }
            }
        }
        if (game().view().currentReferendum().isPresent()) {
            GameActionDefinition emissaryCancel = game().gameActionDefinitions()
                    .findById(StandardGameActions.EMISSARY_CANCEL_VOTES).orElse(null);
            if (emissaryCancel != null && emissaryCancel.isUsable(game(), this)) {
                if (extras == null) {
                    extras = new ArrayList<>();
                }
                extras.add(emissaryCancel);
            }
        }
        if (game().view().phase() == Phase.UNLOCK) {
            GameActionDefinition clotResolve = game().gameActionDefinitions()
                    .findById(StandardGameActions.BLADE_CLOT_RESOLVE).orElse(null);
            if (clotResolve != null && clotResolve.isUsable(game(), this)) {
                if (extras == null) {
                    extras = new ArrayList<>();
                }
                extras.add(clotResolve);
            }
        }
        if (optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0) > 0) {
            for (String threatId : List.of(
                    net.vekn.vtes.effects.standard.PoliticalReferendumActions.SABBAT_THREAT_UNLOCK_BURN,
                    net.vekn.vtes.effects.standard.PoliticalReferendumActions.SABBAT_THREAT_BURN_EDGE)) {
                GameActionDefinition threatDef = game().gameActionDefinitions().findById(threatId).orElse(null);
                if (threatDef != null && threatDef.isUsable(game(), this)) {
                    if (extras == null) {
                        extras = new ArrayList<>();
                    }
                    extras.add(threatDef);
                }
            }
        }
        return extras != null ? extras : List.of();
    }

    /**
     * Returns all non-contested in-play permanents (minions, locations, equipment,
     * etc.)
     * and uncontrolled crypt cards currently controlled by this player.
     *
     * @return unmodifiable list of controlled permanent and uncontrolled card views
     */
    public List<View> controlledPermanents() {
        UUID selfId = id();
        return game().views()
                .filter(v -> Optional.of(selfId).equals(v.optionalId(Attributes.CONTROLLER)))
                .filter(v -> !v.isContested())
                .filter(v -> {
                    EntityType type = v.getEntity().type();
                    if (type != EntityType.CARD && type != EntityType.MINION && type != EntityType.PERMANENT) {
                        return false;
                    }
                    Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return reg == Region.READY
                            || reg == Region.TORPOR
                            || reg == Region.IN_PLAY
                            || reg == Region.UNCONTROLLED;
                })
                .toList();
    }

    /**
     * Returns {@code true} if this non-ousted player currently has at least one
     * usable
     * mandatory game action across their player-level actions, controlled
     * permanents/minions,
     * or hand cards.
     *
     * @return {@code true} if any mandatory game action is currently usable
     */
    public boolean hasMandatoryGameActions() {
        if (isOusted() || game().gameActionDefinitions() == null) {
            return false;
        }
        Game g = game();
        for (GameActionMap.GameActionEntry entry : gameActionEntries()) {
            GameActionDefinition def = entry.definition();
            if (def.drawRole() != DrawActionRole.NONE) {
                continue;
            }
            View provider = resolveProvider(entry.providerId(), this);
            if (def.isMandatory(g, provider, this) && def.isUsable(g, provider, this)) {
                return true;
            }
        }
        List<View> permanents = controlledPermanents();
        for (View perm : permanents) {
            for (GameActionMap.GameActionEntry entry : perm.gameActionEntries()) {
                GameActionDefinition def = entry.definition();
                if (def.drawRole() != DrawActionRole.NONE) {
                    continue;
                }
                View provider = resolveProvider(entry.providerId(), perm);
                if (def.isMandatory(g, provider, perm) && def.isUsable(g, provider, perm)) {
                    return true;
                }
            }
        }
        List<View> contestedViews = game().views()
                .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.CONTROLLER)))
                .filter(View::isContested)
                .toList();
        for (View contested : contestedViews) {
            for (GameActionMap.GameActionEntry entry : contested.gameActionEntries()) {
                GameActionDefinition def = entry.definition();
                if (def.drawRole() != DrawActionRole.NONE) {
                    continue;
                }
                View provider = resolveProvider(entry.providerId(), contested);
                if (def.isMandatory(g, provider, contested) && def.isUsable(g, provider, contested)) {
                    return true;
                }
            }
        }
        for (CardView handCard : fetchHand()) {
            Optional<Card> cardOpt = handCard.optionalCard();
            if (cardOpt.isEmpty()) {
                continue;
            }
            for (GameActionDefinition def : cardOpt.get().gameActions(g).toList()) {
                if (def.isAssignable(g, this)) {
                    if (def.isMandatory(g, handCard, this) && def.isUsable(g, handCard, this)) {
                        return true;
                    }
                } else {
                    for (View perm : permanents) {
                        if (def.isAssignable(g, perm)
                                && def.isMandatory(g, handCard, perm)
                                && def.isUsable(g, handCard, perm)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private View resolveProvider(UUID providerId, View fallback) {
        if (providerId == null || providerId.equals(fallback.id())) {
            return fallback;
        }
        return game().views()
                .filter(v -> providerId.equals(v.id()))
                .findFirst()
                .orElse(fallback);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.PLAYER);
    }

    /**
     * Queries and returns all cards controlled by this player in the specified
     * region, ordered by their {@link Attributes#INDEX}.
     *
     * @param region the target region
     * @return sorted list of cards in {@code region}
     */
    protected List<CardView> fetchRegion(Region region) {
        return game().views().filter(myCardsInRegion(region))
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(CardView::index))
                .toList();
    }

    /**
     * Queries and returns all cards currently residing in this player's hand.
     *
     * @return sorted list of hand cards
     */
    protected List<CardView> fetchHand() {
        return fetchRegion(Region.HAND);
    }

    /**
     * Queries and returns all cards currently residing in this player's library.
     *
     * @return sorted list of library cards
     */
    protected List<CardView> fetchLibrary() {
        return fetchRegion(Region.LIBRARY);
    }

    /**
     * Queries and returns all cards currently residing in this player's ash heap.
     *
     * @return sorted list of ash heap cards
     */
    protected List<CardView> fetchAshHeap() {
        return fetchRegion(Region.ASH_HEAP);
    }

    /**
     * Queries and returns all cards currently residing in this player's crypt.
     *
     * @return sorted list of crypt cards
     */
    protected List<CardView> fetchCrypt() {
        return fetchRegion(Region.CRYPT);
    }

    /**
     * Queries and returns all cards currently residing in this player's
     * uncontrolled region.
     *
     * @return sorted list of uncontrolled cards
     */
    protected List<CardView> fetchUncontrolled() {
        return game().views().filter(myCardsInRegion(Region.UNCONTROLLED))
                .filter(v -> v.optionalId(Attributes.ATTACHED_TO).isEmpty())
                .map(v -> v.as(CardView.class))
                .sorted(Comparator.comparingInt(CardView::index))
                .toList();
    }

    /**
     * Queries all controlled entities (both {@link EntityType#CARD} and {@link EntityType#MINION})
     * currently residing in this player's uncontrolled region (e.g., vampires returned to uncontrolled
     * by {@code Mistrust} or {@code Banishment}).
     *
     * @return list of uncontrolled views
     */
    public List<View> uncontrolledViews() {
        return game().views()
                .filter(v -> id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && (v.type() == EntityType.CARD || v.type() == EntityType.MINION)
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && v.optionalId(Attributes.ATTACHED_TO).isEmpty())
                .toList();
    }

    /**
     * Returns the count of half-victory-points ({@code 0.5 VP} each) accumulated by this Methuselah
     * (e.g., from {@code Life Boon} {@code 101103} per {@code [RTR 19991206]}).
     *
     * @return non-negative count of half victory points
     */
    public int halfVictoryPoints() {
        return Math.max(0, optionalInteger(Attributes.HALF_VICTORY_POINTS, 0));
    }

    /**
     * Returns this Methuselah's total victory points including any {@code 0.5 VP} half-points.
     *
     * @return total victory points
     */
    public double totalVictoryPoints() {
        return victoryPoints() + (0.5 * halfVictoryPoints());
    }

    /**
     * Randomly shuffles the specified list of cards, updating their index
     * attributes.
     *
     * @param cards the cards to shuffle
     */
    public void shuffle(List<CardView> cards) {
        if (cards == null || cards.isEmpty()) {
            return;
        }
        List<CardView> modifiable = new ArrayList<>(cards);
        Collections.shuffle(modifiable);
        IntStream.range(0, modifiable.size()).forEach(i -> modifiable.get(i).set(Attributes.INDEX, i));
        reconcile();
    }

    /**
     * Creates a predicate matching cards controlled by this player in the given
     * region.
     *
     * @param region the target region
     * @return predicate testing matching cards
     */
    protected Predicate<View> myCardsInRegion(Region region) {
        return view -> view.controllerId().equals(id()) && view.type().equals(EntityType.CARD)
                && view.region().equals(region);
    }

    /**
     * Returns the sorted list of cards currently in this player's hand.
     *
     * @return list of hand card views
     */
    public List<CardView> hand() {
        return hand != null ? hand : fetchHand();
    }

    /**
     * Draws the top card from the library into the player's hand and reconciles
     * cached view references.
     *
     * @return an {@link Optional} containing the drawn card view, or empty if the
     * library was empty
     */
    public Optional<CardView> drawCard() {
        List<CardView> currentLibrary = library();
        if (currentLibrary.isEmpty()) {
            return Optional.empty();
        }
        int nextHandIndex = hand().size();
        CardView topCard = currentLibrary.getFirst();
        topCard.set(Attributes.REGION, Region.HAND);
        topCard.set(Attributes.INDEX, nextHandIndex);
        reconcile();
        return Optional.of(topCard);
    }

    /**
     * Discards a card identified by UUID from this player's hand into their ash
     * heap,
     * re-indexing remaining hand cards and reconciling cached view references.
     *
     * @param cardId the UUID of the card in hand to discard, must not be null
     * @return the discarded card view
     * @throws EngineInvalidArgumentException if {@code cardId} is null, is not a
     *                                        card entity,
     *                                        is not controlled by this player, or
     *                                        is not in hand
     * @throws EngineNoSuchElementException   if no card entity exists for
     *                                        {@code cardId}
     */
    public CardView discardCard(UUID cardId) {
        TraceContext.of(this, "discardCard")
                .argument("cardId", cardId)
                .requireNonNull(cardId, "CardId is null");
        return discardCard(game().getView(cardId, CardView.class));
    }

    /**
     * Discards the specified card from this player's hand into their ash heap,
     * re-indexing remaining hand cards contiguously and reconciling cached view
     * references.
     *
     * @param card the card view in hand to discard, must not be null
     * @return the discarded card view
     * @throws EngineInvalidArgumentException if {@code card} is null, is not
     *                                        controlled by
     *                                        this player, or is not currently in
     *                                        {@link Region#HAND}
     */
    public CardView discardCard(CardView card) {
        TraceContext context = TraceContext.of(this, "discardCard")
                .argument("card", card)
                .requireNonNull(card, "Card is null")
                .enter();
        context.require(() -> Optional.of(id()).equals(card.optionalId(Attributes.CONTROLLER)),
                "Card is not controlled by player");
        context.require(() -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND,
                "Card must be in HAND to discard");

        int nextAshHeapIndex = ashHeap().size();
        card.set(Attributes.INDEX, nextAshHeapIndex);
        card.moveTo(Region.ASH_HEAP);

        List<CardView> remainingHand = fetchHand();
        IntStream.range(0, remainingHand.size()).forEach(i -> remainingHand.get(i).set(Attributes.INDEX, i));
        reconcile();
        return context.leave(card);
    }

    /**
     * Draws the top card from the crypt into the player's uncontrolled region and
     * reconciles cached view references.
     *
     * @return an {@link Optional} containing the drawn crypt card view, or empty if
     * the crypt was empty
     */
    public Optional<CardView> drawCryptCard() {
        List<CardView> currentCrypt = crypt();
        if (currentCrypt.isEmpty()) {
            return Optional.empty();
        }
        int nextUncontrolledIndex = uncontrolled().size();
        CardView topCard = currentCrypt.getFirst();
        topCard.set(Attributes.REGION, Region.UNCONTROLLED);
        topCard.set(Attributes.INDEX, nextUncontrolledIndex);
        reconcile();
        return Optional.of(topCard);
    }

    /**
     * Draws the specified number of cards from the crypt into the uncontrolled
     * region.
     *
     * @param count the number of cards to draw
     * @return the list of cards successfully drawn
     */
    public List<CardView> drawCryptCards(int count) {
        List<CardView> drawn = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            drawCryptCard().ifPresent(drawn::add);
        }
        return Collections.unmodifiableList(drawn);
    }

    @Override
    public void registerTriggers() {
        if (game() == null || !game().hasView(game().id())) {
            return;
        }
        GameView gameView = game().view();
        gameView.removeTriggersBySource(id());
        TriggerDefinitions triggerDefs = game().triggerDefinitions();
        if (isOusted() || triggerDefs == null) {
            return;
        }
        for (String defId : List.of(
                StandardTriggers.UNLOCK_PHASE_BEGIN_UNLOCK,
                StandardTriggers.UNLOCK_PHASE_BEGIN_RESET_EDGE,
                StandardTriggers.UNLOCK_PHASE_END_CLEAR_HUNTING_GROUNDS,
                StandardTriggers.MASTER_PHASE_END_REFILL,
                StandardTriggers.INFLUENCE_PHASE_BEGIN_TRANSFERS,
                StandardTriggers.INFLUENCE_PHASE_BEGIN_READY_ALLIES,
                StandardTriggers.DISCARD_PHASE_BEGIN_ACTIONS,
                StandardTriggers.DISCARD_PHASE_END_CLEAR_TEMP_FLAGS)) {
            triggerDefs.findById(defId)
                    .ifPresent(def -> gameView.registerTrigger(Trigger.create(id(), id(), id(), def)));
        }
    }

    @Override
    public void reconcile() {
        super.reconcile();
        hand = fetchHand();
        library = fetchLibrary();
        ashHeap = fetchAshHeap();
        crypt = fetchCrypt();
        uncontrolled = fetchUncontrolled();
    }
}
