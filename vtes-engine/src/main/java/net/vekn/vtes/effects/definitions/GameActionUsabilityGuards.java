package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Evaluates runtime usability guards and mandatory checks for {@link GameActionDefinitionImpl}.
 */
final class GameActionUsabilityGuards {

    private GameActionUsabilityGuards() {
    }

    /**
     * Tests whether an action defined by {@code config} is usable by {@code subject} in {@code game}.
     *
     * @param config  resolved action configuration
     * @param game    current game instance
     * @param subject acting subject view
     * @return {@code true} if usable
     */
    static boolean isUsable(GameActionConfig config, Game game, View subject) {
        if (subject != null && subject.isInPlay() && CombatModifier.isPermanentSuppressed(game, subject)) {
            return false;
        }
        if (isReactionCardForbiddenForSubject(config, game, subject)) {
            return false;
        }
        if (config.type() == GameActionType.ACTION
                && subject != null
                && TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_ACT)) {
            return false;
        }
        if (subject != null
                && config.cardId().isPresent()
                && !config.inPlayProvidedAbility()
                && TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_CARDS)) {
            return false;
        }
        if (isBannedByDarkInfluences(config, game)) {
            return false;
        }
        if (isBlockedByWouldBeSuccessfulWindow(config, game)) {
            return false;
        }
        if (config.type() == GameActionType.ACTION
                && config.actionDefinition() != null
                && config.actionDefinition().actionKind() == ActionKind.POLITICAL
                && subject != null
                && Boolean.parseBoolean(subject.get(Attributes.CANNOT_PERFORM_POLITICAL_ACTIONS))) {
            return false;
        }
        if (isBlockedByDisciplineRestrictions(config, game, subject)) {
            return false;
        }
        if (config.usability() != null) {
            return CardRequirements.evaluateWithPlayAsVampire(
                    game, subject, config.rawCardId(), config.type(), config.id(),
                    () -> config.usability().test(game, subject));
        }
        return true;
    }

    /**
     * Tests provider-aware usability for {@code definition}.
     *
     * @param config     resolved action configuration
     * @param definition enclosing game action definition
     * @param game       current game instance
     * @param provider   provider entity view
     * @param subject    acting subject view
     * @return {@code true} if usable
     */
    static boolean isUsable(
            GameActionConfig config, GameActionDefinition definition, Game game, View provider, View subject) {
        if (provider != null && provider.isInPlay() && CombatModifier.isPermanentSuppressed(game, provider)) {
            return false;
        }
        if (wouldSelfContestUniqueCardPlay(config, game, provider, subject)) {
            return false;
        }
        if (config.type() == GameActionType.ACTION
                && config.actionDefinition() != null
                && config.actionDefinition().actionKind() == ActionKind.POLITICAL
                && provider != null
                && provider.isInPlay()
                && subject != null
                && GameActionBaselineUsability.isPoliticalActionProhibitedForController(
                game, subject, provider.id().toString())) {
            return false;
        }
        if (!isUsable(config, game, subject)) {
            return false;
        }
        if (config.type() == GameActionType.COMBAT
                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                && !CardCostCalculator.canAffordCombatCardAction(game, provider, subject, definition)) {
            return false;
        }
        return config.providerUsability() == null || config.providerUsability().test(game, provider, subject);
    }

    private static boolean wouldSelfContestUniqueCardPlay(
            GameActionConfig config, Game game, View provider, View subject) {
        if (game == null || subject == null || provider == null
                || config.inPlayProvidedAbility()
                || config.cancelWindow()
                || config.type() == GameActionType.USE
                || config.cardId().isEmpty()
                || provider.isInPlay()
                || provider.isAnyContested()) {
            return false;
        }
        UUID controllerId = subject.controllerId();
        return controllerId != null && game.wouldSelfContest(controllerId, provider);
    }

    /**
     * Tests whether an action defined by {@code config} is mandatory for {@code subject}.
     *
     * @param config  resolved action configuration
     * @param game    current game instance
     * @param subject acting subject view
     * @return {@code true} if mandatory
     */
    static boolean isMandatory(GameActionConfig config, Game game, View subject) {
        if (config.mandatoryPredicate() != null && config.mandatoryPredicate().test(game, subject)) {
            return true;
        }
        // Undying Thirst (102069) [LSJ 20081213-2]: an empty vampire with Undying Thirst
        // may satisfy its mandatory hunt by choosing a diablerie action instead.
        return config.type() == GameActionType.ACTION
                && config.actionDefinition() != null
                && config.actionDefinition().actionKind() == ActionKind.DIABLERIE
                && subject != null
                && subject.optionalInteger(Attributes.BLOOD, 0) <= 0
                && ActionModifier.hasActiveUndyingThirstRestriction(game, subject);
    }

    private static boolean isReactionCardForbiddenForSubject(GameActionConfig config, Game game, View subject) {
        GameActionType actionType = config.type();
        boolean reactionPlay = (actionType == GameActionType.REACTION || actionType == GameActionType.USE)
                && GameActionBaselineUsability.isReactionCardPlay(
                game, config.rawCardId(), actionType, config.reflexAction());
        return reactionPlay
                && subject != null
                && (subject.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()
                || subject.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Attributes.CANNOT_PLAY_REACTION_CARDS)))
                .orElse(false));
    }

    private static boolean isBannedByDarkInfluences(GameActionConfig config, Game game) {
        if (config.type() == GameActionType.USE || config.cardId().isEmpty() || !game.hasView(game.id())) {
            return false;
        }
        String bannedCards = game.view().optionalString(Attributes.DARK_INFLUENCES_BANNED_CARDS).orElse("");
        if (bannedCards.isBlank()) {
            return false;
        }
        String cid = config.cardId().get();
        for (String token : bannedCards.split(",")) {
            if (cid.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBlockedByWouldBeSuccessfulWindow(GameActionConfig config, Game game) {
        GameActionType actionType = config.type();
        if ((actionType != GameActionType.MODIFIER && actionType != GameActionType.REACTION)
                || !game.hasView(game.id())) {
            return false;
        }
        boolean entered = game.view().currentAction()
                .map(a -> a.optionalBoolean(Attributes.WOULD_BE_SUCCESSFUL_PHASE_ENTERED, false))
                .orElse(false);
        if (!entered) {
            return false;
        }
        // [LSJ 20050422]: Once an "about to be / would be successful" effect has been played,
        // earlier-window modifiers/reactions cannot be played afterwards.
        ActionEffectDefinition effectDef = config.actionEffectDefinition();
        return effectDef == null || (!effectDef.isUsablePostAction() && !effectDef.wakesSubject());
    }

    private static boolean isBlockedByDisciplineRestrictions(GameActionConfig config, Game game, View subject) {
        List<String> resolvedDisciplines = config.requiredDisciplines();
        GameActionType actionType = config.type();
        if (subject == null || resolvedDisciplines.isEmpty()
                || (actionType != GameActionType.MODIFIER
                && actionType != GameActionType.COMBAT
                && actionType != GameActionType.REACTION
                && actionType != GameActionType.ACTION)) {
            return false;
        }
        boolean usesDomOrPre = resolvedDisciplines.stream()
                .anyMatch(d -> "dom".equalsIgnoreCase(d) || "pre".equalsIgnoreCase(d));
        if (usesDomOrPre && actionType == GameActionType.REACTION
                && game.view().currentAction()
                .filter(a -> a.optionalBoolean(Attributes.PERFECT_CLARITY_IMMUNE, false))
                .isPresent()) {
            return true;
        }
        if (usesDomOrPre && actionType == GameActionType.COMBAT
                && game.view().currentCombat()
                .filter(c -> c.optionalBoolean(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, false)
                        && c.isCombatant(subject.id())
                        && c.parentAction()
                        .map(a -> !subject.id().equals(a.actingMinionId()))
                        .orElse(false))
                .isPresent()) {
            return true;
        }
        boolean usesChiOrObf = resolvedDisciplines.stream()
                .anyMatch(d -> "chi".equalsIgnoreCase(d) || "obf".equalsIgnoreCase(d));
        if (usesChiOrObf && actionType == GameActionType.COMBAT
                && game.view().currentCombat()
                .filter(c -> c.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION).isPresent()
                        && c.isCombatant(subject.id())
                        && !subject.id().equals(c.optionalId(Attributes.PSEUDO_BLINDNESS_NO_CHI_OBF_MINION).get()))
                .isPresent()) {
            return true;
        }
        boolean requiresSuperior = resolvedDisciplines.stream()
                .anyMatch(d -> d != null && !d.isBlank()
                        && d.equals(d.toUpperCase(Locale.ROOT))
                        && !d.equals(d.toLowerCase(Locale.ROOT)));
        if (requiresSuperior
                && subject.booleanValue(Attributes.CANNOT_PLAY_SUPERIOR_DISCIPLINES, false).value()) {
            return true;
        }
        if (subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isContested()
                && att.optionalBoolean(Attributes.WITHERING_NO_DISCIPLINES, false))) {
            return true;
        }
        return CardRequirements.evaluateWithPlayAsVampire(
                game, subject, config.rawCardId(), actionType,
                () -> resolvedDisciplines.stream()
                        .map(d -> DisciplineHelper.toDiscipline(d.toLowerCase(Locale.ROOT)))
                        .filter(Objects::nonNull)
                        .anyMatch(key -> CardRequirements.isDisciplineUsageForbidden(game, subject, key)));
    }
}
