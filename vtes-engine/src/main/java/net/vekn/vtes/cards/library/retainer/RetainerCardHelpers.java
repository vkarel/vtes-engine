package net.vekn.vtes.cards.library.retainer;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.isMinion;

/**
 * Shared builders, predicates, and attribute effects for standard Retainer library cards.
 */
public final class RetainerCardHelpers {

    /**
     * Library card type string for Retainers.
     */
    public static final String RETAINER_TYPE = "Retainer";

    /**
     * Subtype constant for Animal retainers.
     */
    public static final String SUBTYPE_ANIMAL = "Animal";

    /**
     * Subtype constant for Changeling retainers.
     */
    public static final String SUBTYPE_CHANGELING = "Changeling";

    /**
     * Subtype constant for Demon retainers.
     */
    public static final String SUBTYPE_DEMON = "Demon";

    /**
     * Subtype constant for Gargoyle creature retainers.
     */
    public static final String SUBTYPE_GARGOYLE_CREATURE = "Gargoyle creature";

    /**
     * Subtype constant for Ghoul retainers.
     */
    public static final String SUBTYPE_GHOUL = "Ghoul";

    /**
     * Subtype constant for Mage retainers.
     */
    public static final String SUBTYPE_MAGE = "Mage";

    /**
     * Subtype constant for Mortal retainers.
     */
    public static final String SUBTYPE_MORTAL = "Mortal";

    /**
     * Subtype constant for Wraith retainers.
     */
    public static final String SUBTYPE_WRAITH = "Wraith";

    /**
     * Subtype constant for Zombie retainers.
     */
    public static final String SUBTYPE_ZOMBIE = "Zombie";

    private RetainerCardHelpers() {
    }

    /**
     * Builds a standard employ-retainer action targeting the acting minion itself with
     * {@link ActionKind#EMPLOY}, {@code +1} stealth, undirected, and
     * {@link StandardGameActions#handProviderUsable()}.
     *
     * @param bloodCost   printed blood cost (0 if none)
     * @param poolCost    printed pool cost (0 if none)
     * @param life        starting life of the retainer
     * @param effectLevel discipline effect level ({@link Attributes#EFFECT_LEVEL_INFERIOR},
     *                    {@link Attributes#EFFECT_LEVEL_SUPERIOR}, or {@code null})
     * @param assignable  acting minion assignable predicate
     * @param usable      acting minion usability predicate
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder employRetainerAction(
            int bloodCost,
            int poolCost,
            int life,
            String effectLevel,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EMPLOY)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                game, action, bloodCost, poolCost, life, effectLevel)))
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds an employ-retainer action that may target any ready uncontested minion on the table
     * (e.g., {@code Charnas the Imp}, {@code Ilomba}, {@code Swarm}), enforcing
     * {@link ActionKind#EMPLOY} ({@code [ANK 20230408]}), dynamic directedness when targeting
     * another Methuselah's minion, {@link LibraryCardSupport#canReceiveEquipmentOrRetainer},
     * {@link Attributes#STARTING_LIFE}, {@code checkContest}, and {@link TriggerType#CARD_ENTER_PLAY},
     * without double-paying costs already collected by {@code CardCostCalculator}.
     *
     * @param cardId     KRCG card identifier
     * @param life       starting life
     * @param assignable acting minion assignable predicate
     * @param usable     acting minion usability predicate
     * @param onBlocked  optional pre-window blocked handler ({@code [ANK 20220116]}), may be null
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder employOnAnyMinion(
            String cardId,
            int life,
            BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> usable,
            ActionDefinition.BlockedHandler onBlocked) {
        Objects.requireNonNull(cardId, "cardId is null");
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EMPLOY)
                        .baseStealth(1)
                        .onBlocked(onBlocked)
                        .directed((game, action) -> action != null
                                && action.targetMinion()
                                .map(t -> !action.actingPlayerId().equals(t.controllerId()))
                                .orElse(false))
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().orElseGet(action::actingMinion);
                            View card = action.sourceCard().orElse(null);
                            if (card == null
                                    || target == null
                                    || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()
                                    || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, card, target)) {
                                if (card != null && card.region() != Region.ASH_HEAP && card.region() != Region.REMOVED) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }
                                return;
                            }
                            UUID oldCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID newCtrlId = target.controllerId();
                            card.set(Attributes.CONTROLLER, newCtrlId);
                            card.set(Attributes.LIFE, life);
                            card.set(Attributes.STARTING_LIFE, life);
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.checkContest(card);
                            if (oldCtrlId != null && game.hasView(oldCtrlId)) {
                                game.view().player(oldCtrlId).reconcile();
                            }
                            if (newCtrlId != null && !newCtrlId.equals(oldCtrlId) && game.hasView(newCtrlId)) {
                                game.view().player(newCtrlId).reconcile();
                            }
                            GameEventHandler.dispatchTriggersNow(
                                    game, TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready minion to employ this retainer on")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> eligibleEmployOnAnyMinionTargets(av.game(), av.provider().orElse(null)))
                        .build())
                .assignable(assignable)
                .usable(usable)
                .usable((game, provider, subject) -> provider != null
                        && !eligibleEmployOnAnyMinionTargets(game, provider).isEmpty())
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Computes all ready, uncontested minions on the table that can legally receive {@code card}.
     *
     * @param game the active game
     * @param card the retainer card view, may be null
     * @return list of eligible target minion UUIDs
     */
    public static List<UUID> eligibleEmployOnAnyMinionTargets(Game game, View card) {
        if (game == null || card == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, card, v))
                .map(View::id)
                .toList();
    }

    /**
     * Checks whether {@code retainer} is in play, uncontested, unsuppressed, and attached to a
     * ready, uncontested minion that is allowed to have/use retainers.
     *
     * @param game     current game instance
     * @param retainer retainer view to inspect
     * @return {@code true} if active and attached to a ready eligible host
     */
    public static boolean isActiveReadyRetainer(Game game, View retainer) {
        if (game == null || retainer == null
                || !retainer.isInPlay()
                || retainer.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, retainer)) {
            return false;
        }
        View host = retainer.attachedTo().orElse(null);
        return host != null
                && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !host.isAnyContested()
                && !host.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value();
    }

    /**
     * Builds a passive {@code +1 stealth} {@link AttributeEffect} for actions requiring the given
     * discipline, delegating to {@link ActionModifier#actionRequiresDiscipline} (avoiding false
     * positives on OR-discipline cards played with another discipline) and preserving {@link Value}
     * modifier provenance via {@link Value#alter}.
     *
     * @param disciplineName full discipline name from {@link net.vekn.vtes.cards.Disciplines}
     * @param sourceName     display name of the granting retainer
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect stealthForDisciplineAction(String disciplineName, String sourceName) {
        Objects.requireNonNull(disciplineName, "disciplineName is null");
        Objects.requireNonNull(sourceName, "sourceName is null");
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public boolean test(View host) {
                if (host == null || host.game() == null) {
                    return false;
                }
                Game game = host.game();
                return game.view().currentAction()
                        .filter(a -> host.id().equals(a.actingMinionId()))
                        .map(a -> ActionModifier.actionRequiresDiscipline(game, a, disciplineName))
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return current.alter(Integer.toString(cur + 1), "+1 stealth from " + sourceName);
            }
        };
    }

    /**
     * Builds a passive {@link AttributeEffect} applying {@code delta} to {@code attribute} only
     * when {@code hostCondition} holds on the employing minion (e.g., clan, sect, or vampire check).
     *
     * @param attribute     target attribute key
     * @param delta         integer delta to add
     * @param reason        provenance description
     * @param hostCondition predicate tested on the host minion
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect conditionalHostDelta(
            String attribute, int delta, String reason, BiPredicate<Game, View> hostCondition) {
        Objects.requireNonNull(attribute, "attribute is null");
        Objects.requireNonNull(reason, "reason is null");
        Objects.requireNonNull(hostCondition, "hostCondition is null");
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game() != null && hostCondition.test(host.game(), host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return current.alter(Integer.toString(cur + delta), reason);
            }
        };
    }

    /**
     * Checks whether the player controlling {@code retainer} currently has an eligible prey
     * Methuselah that is not ousted.
     *
     * @param game     current game instance
     * @param retainer retainer view
     * @return optional non-ousted prey {@link PlayerView}
     */
    public static java.util.Optional<PlayerView> activePreyOfController(Game game, View retainer) {
        if (game == null || retainer == null || retainer.controllerId() == null
                || !game.hasView(retainer.controllerId())) {
            return java.util.Optional.empty();
        }
        PlayerView ctrl = game.view().player(retainer.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return java.util.Optional.empty();
        }
        PlayerView prey = ctrl.prey();
        return prey != null && !prey.isOusted()
                ? java.util.Optional.of(prey)
                : java.util.Optional.empty();
    }
}
