package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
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
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.ToIntBiFunction;

/**
 * Immutable configuration snapshot constructed by {@link GameActionDefinitionBuilder} and shared
 * across {@link GameActionDefinitionImpl}, {@link GameActionBaselineUsability},
 * {@link GameActionUsabilityGuards}, and {@link GameActionEvaluator}.
 */
record GameActionConfig(
        String id,
        Optional<String> cardId,
        String name,
        String description,
        ClientLocalizedText localizedDescription,
        BiFunction<Game, View, String> dynamicDescriptionFn,
        List<String> requiredDisciplines,
        GameActionType type,
        DrawActionRole drawRole,
        boolean drawReplacementMandatory,
        boolean drawReplacementSelfDeclinable,
        Set<DrawCause> drawCauses,
        Phase delayedReplacementUntil,
        String delayedReplacementCondition,
        boolean delayReplacementAfterAction,
        boolean delayReplacementAfterCombat,
        boolean delayReplacementUntilEndOfTurn,
        boolean outOfTurn,
        boolean outOfTurnAllowOwnTurn,
        boolean nonCombatant,
        boolean allowTorporNonCombatant,
        boolean cancelWindow,
        boolean anyCancelSubject,
        boolean endOfCombatReaction,
        boolean beforeRangeCombatReaction,
        boolean usableByLockedMinion,
        boolean reflexAction,
        boolean inPlayProvidedAbility,
        boolean postActionUse,
        boolean preStrikeResolutionUse,
        boolean usableInPayCost,
        boolean allowOutOfPlayProvider,
        boolean hasTargetCardArg,
        ActionDefinition actionDefinition,
        ActionEffectDefinition actionEffectDefinition,
        CombatEffectDefinition combatEffectDefinition,
        List<GameActionArgument> arguments,
        BiConsumer<Game, GameActionView> evaluator,
        BiPredicate<Game, View> assignability,
        BiPredicate<Game, View> usability,
        GameActionDefinitionBuilder.ProviderPredicate providerUsability,
        BiPredicate<Game, View> mandatoryPredicate,
        ToIntBiFunction<Game, GameActionView> variableBloodCostFn,
        int bloodCostDelta,
        ToIntBiFunction<Game, GameActionView> variablePoolCostFn) {

    /**
     * Returns the raw card identifier string if present, or {@code null}.
     *
     * @return card ID or {@code null}
     */
    String rawCardId() {
        return cardId.orElse(null);
    }

    /**
     * Returns {@code true} if the attached action effect is a limited bleed modifier.
     *
     * @return {@code true} for limited bleed modifiers
     */
    boolean isLimitedBleed() {
        return actionEffectDefinition != null && actionEffectDefinition.isLimitedBleed();
    }

    /**
     * Returns a copy of this configuration with the resolved combined usability predicate attached.
     *
     * @param resolvedUsability final usability predicate (baseline + custom + global guards)
     * @return updated configuration record
     */
    GameActionConfig withUsability(BiPredicate<Game, View> resolvedUsability) {
        return new GameActionConfig(
                id, cardId, name, description, localizedDescription, dynamicDescriptionFn,
                requiredDisciplines, type, drawRole, drawReplacementMandatory,
                drawReplacementSelfDeclinable, drawCauses, delayedReplacementUntil,
                delayedReplacementCondition, delayReplacementAfterAction, delayReplacementAfterCombat,
                delayReplacementUntilEndOfTurn, outOfTurn, outOfTurnAllowOwnTurn,
                nonCombatant, allowTorporNonCombatant, cancelWindow, anyCancelSubject,
                endOfCombatReaction, beforeRangeCombatReaction, usableByLockedMinion,
                reflexAction, inPlayProvidedAbility, postActionUse, preStrikeResolutionUse,
                usableInPayCost, allowOutOfPlayProvider, hasTargetCardArg,
                actionDefinition, actionEffectDefinition, combatEffectDefinition,
                arguments, evaluator, assignability, resolvedUsability, providerUsability,
                mandatoryPredicate, variableBloodCostFn, bloodCostDelta, variablePoolCostFn);
    }
}
