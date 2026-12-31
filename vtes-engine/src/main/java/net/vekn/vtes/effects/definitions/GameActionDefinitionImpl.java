package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable default implementation of {@link GameActionDefinition}, backed by a
 * {@link GameActionConfig} snapshot and delegating runtime guards and execution to
 * {@link GameActionUsabilityGuards} and {@link GameActionEvaluator}.
 */
final class GameActionDefinitionImpl implements GameActionDefinition {

    private final GameActionConfig config;

    GameActionDefinitionImpl(GameActionConfig config) {
        this.config = config;
    }

    @Override
    public String id() {
        return config.id();
    }

    @Override
    public Optional<String> cardId() {
        return config.cardId();
    }

    @Override
    public Optional<CombatEffectDefinition> combatEffectDefinition() {
        return Optional.ofNullable(config.combatEffectDefinition());
    }

    @Override
    public String name() {
        return config.name();
    }

    @Override
    public String description() {
        return config.description();
    }

    @Override
    public String description(Game game, View subject) {
        ClientLocalizedText loc = localizedDescription(game, subject);
        return loc != null ? loc.fallback() : null;
    }

    @Override
    public ClientLocalizedText localizedDescription(Game game, View subject) {
        if (config.dynamicDescriptionFn() != null && game != null && subject != null) {
            String dynamic = config.dynamicDescriptionFn().apply(game, subject);
            if (dynamic != null && !dynamic.isBlank()) {
                return ClientLocalizedText.literal(dynamic);
            }
        }
        return config.localizedDescription();
    }

    @Override
    public List<String> requiredDisciplines() {
        return config.requiredDisciplines();
    }

    @Override
    public GameActionType type() {
        return config.type();
    }

    @Override
    public DrawActionRole drawRole() {
        return config.drawRole();
    }

    @Override
    public boolean drawReplacementMandatory() {
        return config.drawReplacementMandatory();
    }

    @Override
    public boolean drawReplacementSelfDeclinable() {
        return config.drawReplacementSelfDeclinable();
    }

    @Override
    public Set<DrawCause> drawCauses() {
        return config.drawCauses();
    }

    @Override
    public Phase delayedReplacementUntil() {
        return config.delayedReplacementUntil();
    }

    @Override
    public String delayedReplacementCondition() {
        return config.delayedReplacementCondition();
    }

    @Override
    public boolean delayReplacementAfterAction() {
        return config.delayReplacementAfterAction();
    }

    @Override
    public boolean delayReplacementAfterCombat() {
        return config.delayReplacementAfterCombat();
    }

    @Override
    public boolean delayReplacementUntilEndOfTurn() {
        return config.delayReplacementUntilEndOfTurn();
    }

    @Override
    public boolean isOutOfTurn() {
        return config.outOfTurn();
    }

    @Override
    public boolean isPostActionUse() {
        return config.postActionUse();
    }

    @Override
    public boolean isPreStrikeResolutionUse() {
        return config.preStrikeResolutionUse();
    }

    @Override
    public boolean isUsableInPayCost() {
        return config.usableInPayCost();
    }

    @Override
    public boolean allowOutOfPlayProvider() {
        return config.allowOutOfPlayProvider();
    }

    @Override
    public List<GameActionArgument> arguments() {
        return config.arguments();
    }

    @Override
    public boolean isAssignable(Game game, View subject) {
        return CardRequirements.evaluateWithPlayAsVampire(
                game, subject, config.rawCardId(), config.type(),
                () -> config.assignability() == null || config.assignability().test(game, subject));
    }

    @Override
    public boolean isUsable(Game game, View subject) {
        return GameActionUsabilityGuards.isUsable(config, game, subject);
    }

    @Override
    public boolean isUsable(Game game, View provider, View subject) {
        return GameActionUsabilityGuards.isUsable(config, this, game, provider, subject);
    }

    @Override
    public boolean isMandatory(Game game, View subject) {
        return GameActionUsabilityGuards.isMandatory(config, game, subject);
    }

    @Override
    public int variableBloodCost(Game game, GameActionView actionView) {
        return config.variableBloodCostFn() != null
                ? Math.max(0, config.variableBloodCostFn().applyAsInt(game, actionView))
                : 0;
    }

    @Override
    public int bloodCostDelta() {
        return config.bloodCostDelta();
    }

    @Override
    public int variablePoolCost(Game game, GameActionView actionView) {
        return config.variablePoolCostFn() != null
                ? Math.max(0, config.variablePoolCostFn().applyAsInt(game, actionView))
                : 0;
    }

    @Override
    public void evaluate(Game game, GameActionView actionView) {
        GameActionEvaluator.evaluate(config, game, actionView);
    }
}
