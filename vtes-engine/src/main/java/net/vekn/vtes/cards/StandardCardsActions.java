package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Action library cards.
 */
final class StandardCardsActions {

        private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
                        StandardCardsActionsPart1::register,
                        StandardCardsActionsPart2::register,
                        StandardCardsActionsPart3::register);

        private StandardCardsActions() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                StandardCards.runRegistrars(cards, PARTS);
        }

        static boolean hasEquippableLibraryEquipment(net.vekn.vtes.Game game,
                        net.vekn.vtes.views.View subject) {
                if (game == null || subject == null) {
                        return false;
                }
                java.util.UUID ctrlId = subject.controllerId();
                return game.views()
                                .anyMatch(v -> v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                                null) == net.vekn.vtes.enums.Region.LIBRARY
                                                && ctrlId.equals(v.ownerId())
                                                && isEligibleMagicOfTheSmithEquipment(game, subject, v));
        }

        static boolean validateMagicOfTheSmithTarget(
                        net.vekn.vtes.views.GameActionView actionView, String valueStr) {
                if (actionView == null || valueStr == null || valueStr.isBlank()) {
                        return false;
                }
                try {
                        java.util.UUID targetId = java.util.UUID.fromString(valueStr.trim());
                        net.vekn.vtes.views.View subject = actionView.subject().orElse(null);
                        if (subject == null) {
                                return false;
                        }
                        java.util.UUID ctrlId = subject.controllerId();
                        return actionView.game().views()
                                        .filter(v -> targetId.equals(v.id()))
                                        .findFirst()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                                        null) == net.vekn.vtes.enums.Region.LIBRARY
                                                        && ctrlId.equals(v.ownerId())
                                                        && isEligibleMagicOfTheSmithEquipment(actionView.game(),
                                                                        subject, v))
                                        .isPresent();
                } catch (IllegalArgumentException e) {
                        return false;
                }
        }

        static boolean isEligibleMagicOfTheSmithEquipment(
                        net.vekn.vtes.Game game, net.vekn.vtes.views.View subject, net.vekn.vtes.views.View eqView) {
                Card eqCard = eqView.optionalCard().orElse(null);
                if (eqCard == null || !"Equipment".equals(eqCard.get(Card.TYPE))) {
                        return false;
                }
                int bloodCost = net.vekn.vtes.effects.CardCostCalculator.parsePrintedCost(eqCard, Card.BLOOD_COST);
                int poolCost = net.vekn.vtes.effects.CardCostCalculator.parsePrintedCost(eqCard, Card.POOL_COST);
                if (bloodCost > 0 && !canPayBlood(bloodCost).test(game, subject)) {
                        return false;
                }
                if (poolCost > 0 && !canPayPool(poolCost).test(game, subject)) {
                        return false;
                }
                return eqCard.gameActions(game).findAny().isEmpty()
                                || eqCard.gameActions(game).anyMatch(def -> def.isAssignable(game, subject));
        }

        static void resolveMagicOfTheSmith(
                        net.vekn.vtes.Game game, net.vekn.vtes.views.ActionView action) {
                net.vekn.vtes.views.View actor = action.actingMinion().orElse(null);
                net.vekn.vtes.views.PlayerView actorPlayer = action.actingPlayer().orElse(null);
                if (actor == null || actorPlayer == null) {
                        return;
                }
                action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .filter(v -> v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                                null) == net.vekn.vtes.enums.Region.LIBRARY)
                                .ifPresent(eq -> {
                                        Card eqCard = eq.optionalCard().orElse(null);
                                        if (eqCard != null) {
                                                int bloodCost = net.vekn.vtes.effects.CardCostCalculator
                                                                .parsePrintedCost(eqCard, Card.BLOOD_COST);
                                                int poolCost = net.vekn.vtes.effects.CardCostCalculator
                                                                .parsePrintedCost(eqCard, Card.POOL_COST);
                                                if (bloodCost > 0) {
                                                        StandardGameActions.payBlood(actor, bloodCost);
                                                }
                                                if (poolCost > 0) {
                                                        StandardGameActions.payPool(game, actorPlayer, poolCost);
                                                }
                                        }
                                        eq.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                        actor.attachView(eq);
                                        game.checkContest(eq);
                                        actorPlayer.reconcile();
                                        actorPlayer.shuffle(actorPlayer.library());
                                        game.reconcile();
                                });
        }

        static void resolvePreternaturalStrength(
                        net.vekn.vtes.Game game, net.vekn.vtes.views.ActionView action, String level) {
                net.vekn.vtes.views.View actor = action.actingMinion().orElse(null);
                net.vekn.vtes.views.View card = action.optionalId(Attributes.SOURCE_CARD)
                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                .orElse(null);
                if (actor != null && card != null) {
                        card.setEffectLevel(level);
                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                        actor.attachView(card);
                        game.reconcile();
                }
        }

        static GameActionDefinitionBuilder makeTheMisereAction(
                        boolean cel,
                        boolean obf,
                        boolean pot,
                        java.util.function.BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> assignable) {
                ActionDefinition.Builder def = ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                        net.vekn.vtes.views.View target = action.targetMinion().orElse(null);
                                        if (target == null || !isReady().test(game, target)
                                                        || !isLocked().test(game, target)) {
                                                game.view().appendCurrentActionLogDetail(
                                                                "Make the Misere fizzles (target is no longer locked)");
                                                return;
                                        }
                                        StandardGameActions.resolveEnterCombatAction(game, action);
                                });
                if (obf) {
                        def.baseStealth(1);
                }
                if (cel) {
                        def.combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "101147:maneuver"));
                }
                if (pot) {
                        def.combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, "101147:strength"));
                }
                return GameActionDefinitionBuilder.create()
                                .action(def)
                                .assignable(assignable)
                                .usable(allOf(
                                                isReadyAndUnlocked(),
                                                (game, subject) -> subject != null
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && isMinion().test(game, v)
                                                                                && isReady().test(game, v)
                                                                                && isLocked().test(game, v)
                                                                                && !subject.controllerId()
                                                                                                .equals(v.controllerId()))))
                                .argumentValidator(Attributes.TARGET_MINION,
                                                (actionView, valueStr) -> StandardGameActions
                                                                .minionTargetValidator(allOf(isReady(), isLocked()))
                                                                .test(actionView, valueStr)
                                                                && !actionView.controllerId().equals(
                                                                                actionView.game()
                                                                                                .getView(UUID.fromString(
                                                                                                                valueStr.trim()))
                                                                                                .controllerId()));
        }

        static List<UUID> controlledNonCamarillaVampireIds(net.vekn.vtes.Game game, UUID controllerId) {
                if (game == null || controllerId == null) {
                        return List.of();
                }
                return game.views()
                                .filter(v -> v.isInPlay()
                                                && !v.isContested()
                                                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && !hasSect(Sect.CAMARILLA).test(game, v))
                                .map(net.vekn.vtes.views.View::id)
                                .toList();
        }

        static boolean hasAttachedCardId(net.vekn.vtes.views.View subject, String cardId) {
                return subject != null && subject.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }

        static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
