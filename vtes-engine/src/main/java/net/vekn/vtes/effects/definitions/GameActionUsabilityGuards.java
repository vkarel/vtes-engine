package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.views.ActionView;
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
                && (TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_CARDS)
                || net.vekn.vtes.views.ActionView.isLegionFledglingRestricted(game, subject))) {
            return false;
        }
        if (config.cardId().isPresent()
                && !config.inPlayProvidedAbility()
                && game != null
                && game.hasView(game.id())) {
            String cid = config.cardId().get();
            String playedOnce = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
            if (!playedOnce.isBlank()
                    && java.util.Arrays.asList(playedOnce.split(",")).contains(cid)) {
                return false;
            }
            String playedTurn = game.view().optionalString(Attributes.PLAYED_ONCE_PER_TURN_CARDS).orElse("");
            if (!playedTurn.isBlank()
                    && java.util.Arrays.asList(playedTurn.split(",")).contains(cid)) {
                return false;
            }
        }
        if (isBannedByDarkInfluences(config, game)) {
            return false;
        }
        if (isBlockedByWouldBeSuccessfulWindow(config, game)) {
            return false;
        }
        if (config.type() == GameActionType.ACTION
                && subject != null
                && !"101560:burn".equals(config.id())
                && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101560".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))) {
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
        if (provider != null && provider.isInPlay()
                && config.inPlayProvidedAbility()
                && CardRequirements.isMinionSpecialAbilitiesSuppressed(game, provider)) {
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
        // Spirit Claws (101847) [ANK 20180629]: only the [PRO][SPI] action mode is unique;
        // [pro] / [pro][spi] combat modes are non-unique and playable even with a copy in play.
        if (config.type() == GameActionType.COMBAT && "101847".equals(config.rawCardId())) {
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
        if (subject != null
                && subject.optionalBoolean(Attributes.SPIRIT_MARIONETTE_MANDATORY_BLEED, false)
                && !(CardRequirements.isVampire().test(game, subject)
                && subject.optionalInteger(Attributes.BLOOD, 0) <= 0)) {
            boolean isBleedAction = net.vekn.vtes.effects.standard.StandardGameActions.BLEED.equals(config.id())
                    || (config.actionDefinition() != null
                    && config.actionDefinition().actionKind() == ActionKind.BLEED);
            if (isBleedAction) {
                return true;
            }
        }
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
        if (subject == null
                || (actionType != GameActionType.MODIFIER
                && actionType != GameActionType.COMBAT
                && actionType != GameActionType.REACTION
                && actionType != GameActionType.ACTION)) {
            return false;
        }
        // The Path of the Scorched Heart (101371): while the attached True Brujah is acting or
        // in combat, minions controlled by other Methuselahs cannot play cards requiring [pre].
        if (!config.inPlayProvidedAbility() && isPresenceBlockedByScorchedHeart(game, subject)) {
            boolean cardRequiresPre = resolvedDisciplines.stream()
                    .anyMatch(d -> "pre".equalsIgnoreCase(d) || Disciplines.PRESENCE.equalsIgnoreCase(d));
            if (!cardRequiresPre && config.rawCardId() != null && game != null && resolvedDisciplines.isEmpty()) {
                Card rawCard = findCardOrNull(game, config.rawCardId());
                cardRequiresPre = rawCard != null && rawCard.get(Disciplines.PRESENCE) != null;
            }
            if (cardRequiresPre) {
                return true;
            }
        }
        if (resolvedDisciplines.isEmpty()) {
            // Multi-discipline any-of cards (e.g. The Platinum Protocol) have empty requiredDisciplines;
            // still block if subject is prohibited from playing ANY discipline cards (Withering / 101212).
            if (!config.inPlayProvidedAbility() && config.rawCardId() != null && game != null
                    && isSubjectBlockedFromAllDisciplines(game, subject)) {
                Card rawCard = findCardOrNull(game, config.rawCardId());
                boolean cardHasAnyDisc = rawCard != null && Disciplines.ALL.stream()
                        .anyMatch(d -> rawCard.get(d) != null);
                if (cardHasAnyDisc) {
                    return true;
                }
            }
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
        if (isSubjectBlockedFromAllDisciplines(game, subject)) {
            return true;
        }
        return CardRequirements.evaluateWithPlayAsVampire(
                game, subject, config.rawCardId(), actionType,
                () -> resolvedDisciplines.stream()
                        .map(d -> DisciplineHelper.toDiscipline(d.toLowerCase(Locale.ROOT)))
                        .filter(Objects::nonNull)
                        .anyMatch(key -> CardRequirements.isDisciplineUsageForbidden(game, subject, key)));
    }

    private static Card findCardOrNull(Game game, String cardId) {
        if (game == null || cardId == null || game.cards() == null) {
            return null;
        }
        try {
            return game.cards().byId(cardId);
        } catch (java.util.NoSuchElementException e) {
            return null;
        }
    }

    private static boolean isSubjectBlockedFromAllDisciplines(Game game, View subject) {
        return subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                && (att.optionalBoolean(Attributes.WITHERING_NO_DISCIPLINES, false)
                || "101212".equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
    }

    private static boolean isPresenceBlockedByScorchedHeart(Game game, View subject) {
        if (game == null || subject == null || !game.hasView(game.id())) {
            return false;
        }
        UUID subjectCtrl = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (subjectCtrl == null) {
            return false;
        }
        java.util.function.Predicate<View> hasActiveScorchedHeart = minion -> minion != null
                && minion.isInPlay()
                && !minion.isAnyContested()
                && !subjectCtrl.equals(minion.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.hasClan(Clan.TRUE_BRUJAH).test(game, minion)
                && minion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "101371".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (game.view().currentAction()
                .map(ActionView::actingMinion)
                .filter(hasActiveScorchedHeart)
                .isPresent()) {
            return true;
        }
        return game.view().currentCombat()
                .filter(c -> hasActiveScorchedHeart.test(c.actingMinion())
                        || hasActiveScorchedHeart.test(c.defendingMinion()))
                .isPresent();
    }
}
