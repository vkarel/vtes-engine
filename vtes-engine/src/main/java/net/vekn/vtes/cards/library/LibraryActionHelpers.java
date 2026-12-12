package net.vekn.vtes.cards.library;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Action library cards.
 */
public final class LibraryActionHelpers {

        private LibraryActionHelpers() {
        }

        public static boolean hasEquippableLibraryEquipment(net.vekn.vtes.Game game,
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

        public static boolean validateMagicOfTheSmithTarget(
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

        public static net.vekn.vtes.effects.arguments.EntityChoiceArgument magicOfTheSmithTargetArgument() {
                return net.vekn.vtes.effects.arguments.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an equipment card from your library")
                                .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                .regions(net.vekn.vtes.enums.Region.LIBRARY)
                                .candidates(actionView -> {
                                        net.vekn.vtes.views.View subject = actionView.subject().orElse(null);
                                        if (subject == null) {
                                                return List.of();
                                        }
                                        UUID ctrlId = actionView.controllerId();
                                        return actionView.game().views()
                                                        .filter(v -> v.optionalEnum(Attributes.REGION,
                                                                        net.vekn.vtes.enums.Region.class,
                                                                        null) == net.vekn.vtes.enums.Region.LIBRARY
                                                                        && ctrlId.equals(v.ownerId())
                                                                        && isEligibleMagicOfTheSmithEquipment(
                                                                                        actionView.game(),
                                                                                        subject, v))
                                                        .map(net.vekn.vtes.views.View::id)
                                                        .toList();
                                })
                                .build();
        }

        public static boolean isEligibleMagicOfTheSmithEquipment(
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

        public static void resolveMagicOfTheSmith(
                        net.vekn.vtes.Game game, net.vekn.vtes.views.ActionView action) {
                java.util.Objects.requireNonNull(game, "game is null");
                java.util.Objects.requireNonNull(action, "action is null");
                net.vekn.vtes.views.View actor = action.actingMinion();
                net.vekn.vtes.views.PlayerView actorPlayer = action.actingPlayer();
                action.optionalId(Attributes.TARGET_CARD)
                                .map(game::getView)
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

        public static void resolvePreternaturalStrength(
                        net.vekn.vtes.Game game, net.vekn.vtes.views.ActionView action, String level) {
                java.util.Objects.requireNonNull(game, "game is null");
                java.util.Objects.requireNonNull(action, "action is null");
                net.vekn.vtes.views.View actor = action.actingMinion();
                net.vekn.vtes.views.View card = action.optionalId(Attributes.SOURCE_CARD)
                                .map(game::getView)
                                .orElse(null);
                if (card != null) {
                        card.setEffectLevel(level);
                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                        actor.attachView(card);
                        game.reconcile();
                }
        }

        public static GameActionDefinitionBuilder makeTheMisereAction() {
                ActionDefinition.Builder def = ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .baseStealth((game, action) -> action.effectDisciplines().contains("obf") ? 1 : 0)
                                .combatCarryovers((game, action) -> {
                                        List<CombatCarryoverSpec> specs = new java.util.ArrayList<>();
                                        if (action.effectDisciplines().contains("cel")) {
                                                specs.add(CombatCarryoverSpec.onEnterCombat(
                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                "101147:maneuver"));
                                        }
                                        if (action.effectDisciplines().contains("pot")) {
                                                specs.add(CombatCarryoverSpec.onEnterCombat(
                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                "101147:strength"));
                                        }
                                        return specs;
                                })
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
                return GameActionDefinitionBuilder.create()
                                .action(def)
                                .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline("cel", "obf", "pot"))
                                .assignable(allOf(vampireWithAny("cel", "obf", "pot"), hasSect(Sect.ANARCH)))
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
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                allOf(isReady(), isLocked()))
                                                .withDescription("Choose a locked ready minion controlled by another Methuselah"));
        }

        public static List<UUID> controlledNonCamarillaVampireIds(net.vekn.vtes.Game game, UUID controllerId) {
                java.util.Objects.requireNonNull(game, "game is null");
                java.util.Objects.requireNonNull(controllerId, "controllerId is null");
                return game.views()
                                .filter(v -> v.isInPlay()
                                                && !v.isContested()
                                                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && isVampire().test(game, v)
                                                && !hasSect(Sect.CAMARILLA).test(game, v))
                                .map(net.vekn.vtes.views.View::id)
                                .toList();
        }

        public static boolean hasAttachedCardId(net.vekn.vtes.views.View subject, String cardId) {
                return subject != null && subject.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }

        public static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
