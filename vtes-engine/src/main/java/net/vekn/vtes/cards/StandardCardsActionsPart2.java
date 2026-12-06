package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;
import static net.vekn.vtes.cards.StandardCardsActions.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.StandardCardsActions.validateMagicOfTheSmithTarget;
import static net.vekn.vtes.cards.StandardCardsActions.resolveMagicOfTheSmith;
import static net.vekn.vtes.cards.StandardCardsActions.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.StandardCardsActions.makeTheMisereAction;
import static net.vekn.vtes.cards.StandardCardsActions.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.StandardCardsActions.hasAttachedCardId;
import static net.vekn.vtes.cards.StandardCardsActions.add;

/**
 * Registry shard (Parts 5-8) for standard Action library cards.
 */
final class StandardCardsActionsPart2 {

        private StandardCardsActionsPart2() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart5(cards);
                registerPart6(cards);
                registerPart7(cards);
                registerPart8(cards);
        }

        private static void registerPart5(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100733")
                                .name("Fire Dance")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100735")
                                .name("Fire on the Mountain")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100746")
                                .name("Fleecing the Gaje")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ravnos"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100747")
                                .name("Fleetness")
                                .type("Action")
                                .disciplines("cel")
                                .bloodCost(1)
                                .combatEffect(CombatEffectDefinition.builder("100747:maneuver")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("cel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "100747:maneuver")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(isReady(),
                                                                                                isLocked()))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWithSuperior("cel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100752")
                                .name("Flurry of Action")
                                .type("Action")
                                .disciplines("cel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("cel"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("cel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100759")
                                .name("Force of Will")
                                .type("Action")
                                .disciplines("for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .locksActingMinion(false)
                                                                .resolveAction(StandardGameActions::resolveBleedAction))
                                                .assignable(vampireWith("for"))
                                                .usable(allOf(isReady(), isLocked(), canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .locksActingMinion(false)
                                                                .resolveAction(StandardGameActions::resolveBleedAction))
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(allOf(isReady(), isLocked(), canPayBlood(1)))));

                add(cards, CardBuilder.create("100768")
                                .name("Forgery")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                action.actingMinion().ifPresent(
                                                                                                actor -> gainBlood(
                                                                                                                actor,
                                                                                                                1));
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100770")
                                .name("Form of Corruption")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100780")
                                .name("Founders of the Ebony Kingdom")
                                .type("Action")
                                .clan("Guruhi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Guruhi"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100782")
                                .name("Fourth Tradition: The Accounting")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 3)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100795")
                                .name("Frozen Object")
                                .type("Action")
                                .disciplines("tem ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100801")
                                .name("Games of Instinct")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100812")
                                .name("Gather")
                                .type("Action")
                                .clan("Gangrel")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("100813")
                                .name("Gear Up")
                                .type("Action")
                                .disciplines("nec pre vic")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100816")
                                .name("Ghost-Eater")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100827")
                                .name("Gift of Proteus")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Gangrel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100840")
                                .name("Go Anarch")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100841")
                                .name("Goblinism")
                                .type("Action")
                                .disciplines("myt pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pot"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100845")
                                .name("Govern the Unaligned")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                }))
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        addBloodToUncontrolledTarget(action, 3);
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100846")
                                .name("Gramle")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("100851")
                                .name("Grasp the Ghostly")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100852")
                                .name("Graverobbing")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        View target = action.targetMinion()
                                                                                        .orElse(null);
                                                                        if (target == null || target.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) != Region.TORPOR) {
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "target no longer in torpor (fizzled)");
                                                                                return;
                                                                        }
                                                                        UUID newCtrlId = action.actingPlayerId();
                                                                        target.set(Attributes.CONTROLLER, newCtrlId);
                                                                        for (View att : List.copyOf(
                                                                                        target.attachedViews())) {
                                                                                att.set(Attributes.CONTROLLER,
                                                                                                newCtrlId);
                                                                        }
                                                                        game.checkContest(target);
                                                                        game.reconcile();
                                                                        String vampName = target.optionalCard()
                                                                                        .map(Card::name)
                                                                                        .orElse("vampire");
                                                                        game.view().appendCurrentActionLogDetail(
                                                                                        "stole " + vampName
                                                                                                        + " from torpor");
                                                                }))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.TORPOR)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR)
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> !av.controllerId().equals(v
                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null)))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(vampireWith("dom"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        (game, subject) -> game != null && subject != null
                                                                                && game.views().anyMatch(v -> v
                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.TORPOR
                                                                                                && isVampire().test(
                                                                                                                game, v)
                                                                                                && !subject.controllerId()
                                                                                                                .equals(v.optionalId(
                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                .orElse(null)))))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (action.optionalBoolean(
                                                                                        Attributes.FOLLOWUP_DONE,
                                                                                        false)) {
                                                                                return;
                                                                        }
                                                                        View target = action.targetMinion()
                                                                                        .orElse(null);
                                                                        if (target == null || target.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) != Region.TORPOR) {
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "target no longer in torpor (fizzled)");
                                                                                return;
                                                                        }
                                                                        UUID newCtrlId = action.actingPlayerId();
                                                                        target.set(Attributes.CONTROLLER, newCtrlId);
                                                                        for (View att : List.copyOf(
                                                                                        target.attachedViews())) {
                                                                                att.set(Attributes.CONTROLLER,
                                                                                                newCtrlId);
                                                                        }
                                                                        game.checkContest(target);
                                                                        game.reconcile();
                                                                        String vampName = target.optionalCard()
                                                                                        .map(Card::name)
                                                                                        .orElse("vampire");
                                                                        game.view().appendCurrentActionLogDetail(
                                                                                        "stole " + vampName
                                                                                                        + " from torpor");
                                                                        action.actingMinion()
                                                                                        .filter(actor -> actor
                                                                                                        .optionalEnum(Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && actor.optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0) >= 2)
                                                                                        .ifPresent(actor -> StandardGameActions
                                                                                                        .openFollowUpPrompt(
                                                                                                                        game,
                                                                                                                        StandardGameActions.GRAVEROBBING_READY,
                                                                                                                        newCtrlId,
                                                                                                                        actor.id(),
                                                                                                                        action.id(),
                                                                                                                        Map.of(Attributes.TARGET_MINION,
                                                                                                                                        target.id().toString())));
                                                                }))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.TORPOR)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR)
                                                                                .filter(v -> isVampire().test(av.game(),
                                                                                                v))
                                                                                .filter(v -> !av.controllerId().equals(v
                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null)))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        (game, subject) -> game != null && subject != null
                                                                                && game.views().anyMatch(v -> v
                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.TORPOR
                                                                                                && isVampire().test(
                                                                                                                game, v)
                                                                                                && !subject.controllerId()
                                                                                                                .equals(v.optionalId(
                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                .orElse(null)))))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100854")
                                .name("Greater Curse")
                                .type("Action")
                                .disciplines("mal dai")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dai"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mal"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mal"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100856")
                                .name("Gremlins")
                                .type("Action")
                                .disciplines("myt dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100864")
                                .name("Guard Duty")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100885")
                                .name("Haqim's Law: Leadership")
                                .type("Action")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100886")
                                .name("Harass")
                                .type("Action")
                                .combatEffect(CombatEffectDefinition.builder("100886:press")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .pressGrant(PressGrant.builder("100886:press")
                                                                .direction(PressDirection.CONTINUE)
                                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "100886:press"))
                                                                .resolveAction((game, action) -> {
                                                                        View target = action.targetMinion().orElse(null);
                                                                        boolean eligible = target != null
                                                                                        && isReady().test(game, target)
                                                                                        && (isLocked().test(game, target)
                                                                                                        || (isVampire().test(game, target)
                                                                                                                        && target.integerValue(
                                                                                                                                        Attributes.BLOOD,
                                                                                                                                        0)
                                                                                                                                        .value() <= 3));
                                                                        if (!eligible) {
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "Harass fizzles (target is no longer locked or a vampire with 3 or fewer blood)");
                                                                                return;
                                                                        }
                                                                        StandardGameActions.resolveEnterCombatAction(
                                                                                        game, action);
                                                                }))
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> subject != null
                                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && isMinion().test(game, v)
                                                                                                && isReady().test(game, v)
                                                                                                && !subject.controllerId()
                                                                                                                .equals(v.controllerId())
                                                                                                && (isLocked().test(game, v)
                                                                                                                || (isVampire().test(game, v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.BLOOD,
                                                                                                                                                0)
                                                                                                                                                .value() <= 3)))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(
                                                                                                isReady(),
                                                                                                (g, v) -> isLocked().test(g, v)
                                                                                                                || (isVampire().test(g, v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.BLOOD,
                                                                                                                                                0)
                                                                                                                                                .value() <= 3)))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))));

                add(cards, CardBuilder.create("100888")
                                .name("Harmony")
                                .type("Action")
                                .clan("Daughter of Cacophony")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Daughter of Cacophony"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100889")
                                .name("Harvest Rites")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100892")
                                .name("Hatchling")
                                .type("Action")
                                .clan("Gargoyle")
                                .capacity(1)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfClan("Gargoyle"), isNonSterile()))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100893")
                                .name("Haunt")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100896")
                                .name("Haven Hunting")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100901")
                                .name("Healing Touch")
                                .type("Action")
                                .disciplines("obe cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("cel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100902")
                                .name("Heart of Darkness")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100904")
                                .name("Heart of the City")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(2)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 2, 0, 0,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(vampireWith("pre"))
                                                .usable(allOf(readyWithBlood(2), notHasAttachedCard("100904")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 2, 0, 0,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(allOf(readyWithBlood(2), notHasAttachedCard("100904")))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100913")
                                .name("Heroic Might")
                                .type("Action")
                                .disciplines("pot")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(3)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveAttachHeroicMight(game, action,
                                                                                                false)))
                                                .assignable(vampireWith("pot"))
                                                .usable(allOf(
                                                        readyWithBlood(3),
                                                        (g, s) -> !StandardGameActions.hasAttachedCard(s,
                                                                                "100913"))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(3)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveAttachHeroicMight(game, action,
                                                                                                true)))
                                                .assignable(vampireWithSuperior("pot"))
                                                .usable(allOf(
                                                        readyWithBlood(3),
                                                        (g, s) -> !StandardGameActions.hasAttachedCard(s,
                                                                                "100913"))))
                                .trigger(TriggerDefinitionBuilder.create("100913:torpor_burn")
                                                .name("Heroic Might (Enter Torpor)")
                                                .type(TriggerType.MINION_ENTER_TORPOR)
                                                .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                .matchSubject(true)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(src -> src.burn(Region.ASH_HEAP))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100913:burn_equipment")
                                                .name("Heroic Might: Burn Equipment")
                                                .combat(CombatEffectDefinition.builder("100913:burn_equipment")
                                                                .duration(CombatEffectDuration.STRIKE)
                                                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                                                .initialUses(1)
                                                                .strikeDefinition(StrikeDefinition
                                                                                .builder("100913:burn_equipment",
                                                                                                StrikeKind.SPECIAL)
                                                                                .allowedRanges(CombatRange.CLOSE)
                                                                                .resolver((game, combat, striker,
                                                                                                source, declared,
                                                                                                opposing) -> {
                                                                                        if (opposing.kind() == StrikeKind.DODGE) {
                                                                                                return;
                                                                                        }
                                                                                        var opponent = game.getView(
                                                                                                        combat.opposingMinionId(
                                                                                                                        striker.id()));
                                                                                        opponent.attachedViews()
                                                                                                        .stream()
                                                                                                        .filter(v -> v.isInPlay()
                                                                                                                        && !v.isContested()
                                                                                                                        && v.optionalCard()
                                                                                                                                        .map(c -> "Equipment"
                                                                                                                                                        .equalsIgnoreCase(
                                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(eq -> {
                                                                                                                eq.set(Attributes.ATTACHED_TO,
                                                                                                                                (String) null);
                                                                                                                eq.optionalId(Attributes.OWNER)
                                                                                                                                .map(ownerId -> game
                                                                                                                                                .view()
                                                                                                                                                .player(ownerId))
                                                                                                                                .ifPresent(owner -> eq
                                                                                                                                                .set(Attributes.INDEX,
                                                                                                                                                                owner.ashHeap().size()));
                                                                                                                eq.moveTo(Region.ASH_HEAP);
                                                                                                                opponent.reconcile();
                                                                                                                eq.optionalId(Attributes.OWNER)
                                                                                                                                .map(ownerId -> game
                                                                                                                                                .view()
                                                                                                                                                .player(ownerId))
                                                                                                                                .ifPresent(PlayerView::reconcile);
                                                                                                        });
                                                                                })
                                                                                .build()))
                                                .assignable(isVampire())
                                                .usable((g, s) -> g != null && s != null && g.view()
                                                                                .currentCombat()
                                                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                                                && c.isCombatant(s.id())
                                                                                                && c.range() == CombatRange.CLOSE)
                                                                                .map(c -> g.getView(c.opposingMinionId(
                                                                                                s.id())))
                                                                                .map(opp -> opp.attachedViews().stream()
                                                                                                .anyMatch(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && v.optionalCard()
                                                                                                                                .map(card -> "Equipment"
                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                                card.get(Card.TYPE)))
                                                                                                                                .orElse(false)))
                                                                                .orElse(false))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && Optional.of(subject.id()).equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO))))
                                .providedGameAction(GameActionDefinitionBuilder.create("100913:2r")
                                                .name("Heroic Might: 2R Damage")
                                                .combat(CombatEffectDefinition.builder("100913:2r")
                                                                .duration(CombatEffectDuration.STRIKE)
                                                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                                                .initialUses(1)
                                                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                                "100913:2r", StrikeKind.SPECIAL, 2,
                                                                                DamageType.NORMAL,
                                                                                java.util.EnumSet.of(CombatRange.CLOSE,
                                                                                                CombatRange.LONG),
                                                                                false)))
                                                .assignable(isVampire())
                                                .usable((g, s) -> g != null && s != null && g.view()
                                                                                .currentCombat()
                                                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                                                && c.isCombatant(
                                                                                                                s.id()))
                                                                                .isPresent())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                provider.optionalString(
                                                                                                Attributes.EFFECT_LEVEL)
                                                                                                .orElse(null))
                                                                && subject != null
                                                                && Optional.of(subject.id()).equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO)))));

                add(cards, CardBuilder.create("100917")
                                .name("Hidden Pathways")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100931")
                                .name("Hive Mind")
                                .type("Action")
                                .disciplines("san")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("san"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("san"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100937")
                                .name("Horseshoes")
                                .type("Action")
                                .disciplines("pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pot"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pot"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100941")
                                .name("Hourglass of the Mind")
                                .type("Action")
                                .disciplines("tem pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pot"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(isReadyAndUnlocked())));
        }

        private static void registerPart6(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102228")
                                .name("Hunter's Mark")
                                .type("Action")
                                .disciplines("cel tha")
                                .combatEffect(CombatEffectDefinition.builder("102228:press")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .pressGrant(PressGrant.builder("press")
                                                                .direction(PressDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .combatEffect(CombatEffectDefinition.builder("102228:no_sce_round1")
                                                .duration(CombatEffectDuration.ROUND)
                                                .initialUses(-1)
                                                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                                        if (combat.round() == 1
                                                                        && candidate.kind() == StrikeKind.COMBAT_ENDS
                                                                        && effect.subjectId().map(striker.id()::equals)
                                                                                        .orElse(false)) {
                                                                return Optional.of(
                                                                                "Hunter's Mark [CEL][THA] forbids Strike: Combat Ends during round 1");
                                                        }
                                                        return Optional.empty();
                                                }))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Hunter's Mark [cel][tha]")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "102228:press")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWithAll("cel", "tha"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Hunter's Mark [CEL][THA]")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "102228:press"))
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.DEFENDING_MINION,
                                                                                "102228:no_sce_round1")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWithAllSuperior("cel", "tha"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102356")
                                .name("Hunting the Beast")
                                .type("Action")
                                .clan("Salubri")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(
                                                                                                isVampire(), isReady()))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(allOf(vampireWith("aus"), hasClan("Salubri")))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction((game, action) -> {
                                                                        action.set(Attributes.EFFECT_LEVEL,
                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                        StandardGameActions.resolveEnterCombatAction(
                                                                                        game, action);
                                                                }))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(
                                                                                                isVampire(), isReady()))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(allOf(vampireWithSuperior("aus"), hasClan("Salubri")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100952")
                                .name("Illegalism")
                                .type("Action")
                                .disciplines("cel chi pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("cel", "chi"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("cel", "pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("chi", "pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireWithAll("cel", "chi", "pre"),
                                                        hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100955")
                                .name("Illusory Resources")
                                .type("Action")
                                .disciplines("chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100961")
                                .name("Imperial Decree")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100988")
                                .name("Inquisition")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100990")
                                .name("Inside Dirt")
                                .type("Action")
                                .clan("Nosferatu antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu antitribu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100999")
                                .name("Intimidation")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101016")
                                .name("Jack of Both Sides")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101021")
                                .name("Jar the Soul")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101028")
                                .name("Judgment: Camarilla Segregation")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                        game.reconcile();
                                                                                })))
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(readyWithBlood(1)))
                                .providedGameAction(GameActionDefinitionBuilder.create("101028:unlock_burn")
                                                .name("Judgment: Camarilla Segregation (Burn 1 Pool)")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()
                                                                                && subject != null
                                                                                && !controlledNonCamarillaVampireIds(
                                                                                                game, subject.id())
                                                                                                .isEmpty()))
                                                .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                provider, subject)
                                                                && providerNotUsedThisTurn("101028:unlock_burn")
                                                                                .test(game, provider, subject))
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(
                                                                        p -> p.markUsedThisTurn("101028:unlock_burn"));
                                                        if (av.controller() instanceof PlayerView player) {
                                                                StandardGameActions.payPool(game, player, 1);
                                                        }
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("101028:burn")
                                                .name("Judgment: Camarilla Segregation (Burn Non-Camarilla Vampire)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.MASTER),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()
                                                                                && subject != null
                                                                                && !controlledNonCamarillaVampireIds(
                                                                                                game, subject.id())
                                                                                                .isEmpty()))
                                                .usable(providerInPlay())
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .candidates(av -> controlledNonCamarillaVampireIds(
                                                                                av.game(), av.controllerId()))
                                                                .build())
                                                .evaluate((game, av) -> {
                                                        net.vekn.vtes.views.View vamp = game.getView(
                                                                        av.mandatoryId(Attributes.TARGET_MINION));
                                                        vamp.burn(net.vekn.vtes.enums.Region.ASH_HEAP);
                                                        av.provider()
                                                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                                                        .ifPresent(card -> StandardGameActions
                                                                                        .burnPermanentToAshHeap(
                                                                                                        game, card));
                                                        game.reconcile();
                                                })));

                add(cards, CardBuilder.create("101029")
                                .name("Judgment: Death to the Brujah!")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101034")
                                .name("Kaymakli Barrier")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101041")
                                .name("Keystone Kine")
                                .type("Action")
                                .disciplines("cel nec obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("cel", "nec"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("cel", "obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithAll("nec", "obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireWithAll("cel", "nec", "obf"),
                                                        hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101043")
                                .name("Khabar: Glory")
                                .type("Action")
                                .clan("Banu Haqim")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .ifPresent(actor -> action.sourceCard()
                                                                                                .ifPresent(card -> {
                                                                                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                                        actor.attachView(card);
                                                                                                        game.checkContest(card);
                                                                                                        actor.set(Attributes.LOCKED,
                                                                                                                        false);
                                                                                                        game.reconcile();
                                                                                                }))))
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null
                                                                                && !game.view().optionalBoolean(
                                                                                                Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN,
                                                                                                false))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101043:unlock_burn")
                                                .name("Khabar: Glory (Burn During Unlock Phase)")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable(providerControlledBySubject())
                                                .evaluate((game, av) -> av.provider()
                                                                .filter(net.vekn.vtes.views.View::isInPlay)
                                                                .ifPresent(card -> {
                                                                        StandardGameActions.burnPermanentToAshHeap(
                                                                                        game, card);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("101045")
                                .name("Khabar: Loyalty")
                                .type("Action")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101046")
                                .name("Khazar's Diary (Endless Night)")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101050")
                                .name("Kindred Intelligence")
                                .type("Action")
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101055")
                                .name("Kindred Spirits")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101061")
                                .name("Kiss of Lachesis")
                                .type("Action")
                                .disciplines("tem ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101083")
                                .name("Leech")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isMinion(),
                                                                isAlly(),
                                                                anyOf(hasTrait("mortal"), hasTrait("ghoul"),
                                                                                hasTrait("mage"))))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101085")
                                .name("Legacy")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(2)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveLegacyAction))
                                                .assignable(allOf(isVampire(), isAdvanced(), not(isMerged())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101089")
                                .name("Legal Manipulations")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                }))
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101090")
                                .name("Legend of the Leopard")
                                .type("Action")
                                .clan("Osebo")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Osebo"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101092")
                                .name("Legion")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMinCapacity(8)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101101")
                                .name("Liberty Club Intrigue")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101105")
                                .name("Lifeless Tongues")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102229")
                                .name("Line Brawl")
                                .type("Action")
                                .disciplines("cel pot pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveStealPoolAction(game, action,
                                                                                                1)))
                                                .argumentValidator(Attributes.TARGET_PLAYER,
                                                                StandardGameActions.otherMethuselahTargetValidator())
                                                .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101113")
                                .name("Little Mountain Cemetery")
                                .type("Action")
                                .clan("Samedi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Samedi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101118")
                                .name("Lock")
                                .type("Action")
                                .disciplines("def")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(imbuedWith("def"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101119")
                                .name("Loki's Gift")
                                .type("Action")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101123")
                                .name("Lord of Serenity")
                                .type("Action")
                                .disciplines("obe for")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101124")
                                .name("Loss")
                                .type("Action")
                                .disciplines("qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("qui"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("qui"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101132")
                                .name("Lunatic Eruption")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101134")
                                .name("Lure of the Serpent")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101138")
                                .name("Madman's Quill")
                                .type("Action")
                                .disciplines("aus dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "dem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "dem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101143")
                                .name("Magic of the Smith")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardCardsActions::resolveMagicOfTheSmith))
                                                .assignable(vampireWith("tha"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                subject)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardCardsActions::validateMagicOfTheSmithTarget))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(3)
                                                                .directed(false)
                                                                .resolveAction(StandardCardsActions::resolveMagicOfTheSmith))
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                subject)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardCardsActions::validateMagicOfTheSmithTarget)));

                add(cards, CardBuilder.create("101147")
                                .name("Make the Misere")
                                .type("Action")
                                .disciplines("cel obf pot")
                                .combatEffect(CombatEffectDefinition.builder("101147:maneuver")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .maneuverGrant(ManeuverGrant.builder("101147:maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .combatEffect(CombatEffectDefinition.builder("101147:strength")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .delta(Attributes.STRENGTH, 1, "Make the Misere [pot] (+1 strength)"))
                                .gameAction(makeTheMisereAction(true, false, false,
                                                allOf(vampireWith("cel"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(false, true, false,
                                                allOf(vampireWith("obf"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(false, false, true,
                                                allOf(vampireWith("pot"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(true, true, false,
                                                allOf(vampireWithAll("cel", "obf"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(true, false, true,
                                                allOf(vampireWithAll("cel", "pot"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(false, true, true,
                                                allOf(vampireWithAll("obf", "pot"), hasSect(Sect.ANARCH))))
                                .gameAction(makeTheMisereAction(true, true, true,
                                                allOf(vampireWithAll("cel", "obf", "pot"), hasSect(Sect.ANARCH)))));

                add(cards, CardBuilder.create("101161")
                                .name("Mantle of the Bestial Majesty")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101166")
                                .name("Mark of Damnation")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(readyWithBlood(1))));
        }

        private static void registerPart7(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101170")
                                .name("Marked Territory")
                                .type("Action")
                                .clan("Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Gangrel antitribu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101173")
                                .name("Martial Ritus")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101176")
                                .name("Masai Blood Milk")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101180")
                                .name("Masochism")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101185")
                                .name("Mass Reality")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101193")
                                .name("Media Influence")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                }))
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        UUID playerId = action.actingPlayerId();
                                                                        game.views()
                                                                                        .filter(v -> v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .map(playerId::equals)
                                                                                                        .orElse(false))
                                                                                        .filter(v -> isVampire()
                                                                                                        .test(game, v)
                                                                                                        && isReadyAndUnlocked()
                                                                                                                        .test(game, v))
                                                                                        .forEach(v -> gainBlood(v, 1));
                                                                }))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101200")
                                .name("Memory's Fading Glimpse")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101205")
                                .name("Mesmerize")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101206")
                                .name("Mesu Bedshet")
                                .type("Action")
                                .clan("Ministry")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101211")
                                .name("Mind Numb")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.targetMinion()
                                                                                .filter(target -> isReady().test(game,
                                                                                                target)
                                                                                                && isVampire().test(
                                                                                                                game,
                                                                                                                target)
                                                                                                && !target.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false))
                                                                                .ifPresent(target -> {
                                                                                        target.set(Attributes.LOCKED,
                                                                                                        true);
                                                                                        target.set(Attributes.STUN_COUNTERS,
                                                                                                        target.optionalInteger(
                                                                                                                        Attributes.STUN_COUNTERS,
                                                                                                                        0)
                                                                                                                        + 1);
                                                                                        game.reconcile();
                                                                                })))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> isReady().test(av.game(),
                                                                                                v)
                                                                                                && isVampire().test(av
                                                                                                                .game(),
                                                                                                                v)
                                                                                                && !v.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(vampireWith("pre"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        existsViewMatching(allOf(isReady(), isVampire(),
                                                                                isUnlocked())))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.targetMinion()
                                                                                .filter(target -> isReady().test(game,
                                                                                                target)
                                                                                                && isVampire().test(
                                                                                                                game,
                                                                                                                target)
                                                                                                && !target.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false))
                                                                                .ifPresent(target -> {
                                                                                        target.set(Attributes.LOCKED,
                                                                                                        true);
                                                                                        target.set(Attributes.STUN_COUNTERS,
                                                                                                        target.optionalInteger(
                                                                                                                        Attributes.STUN_COUNTERS,
                                                                                                                        0)
                                                                                                                        + 1);
                                                                                        game.reconcile();
                                                                                })))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> isReady().test(av.game(),
                                                                                                v)
                                                                                                && isVampire().test(av
                                                                                                                .game(),
                                                                                                                v)
                                                                                                && !v.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        existsViewMatching(allOf(isReady(), isVampire(),
                                                                                isUnlocked()))))));

                add(cards, CardBuilder.create("101212")
                                .name("Mind of a Child")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101213")
                                .name("Mind of a Killer")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101220")
                                .name("Minor Curse")
                                .type("Action")
                                .disciplines("mal")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mal"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mal"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101241")
                                .name("Monomancy")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101247")
                                .name("Movement of the Slow Body")
                                .type("Action")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(allOf(isInTorpor(), isLocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(allOf(isInTorpor(), isLocked()))));

                add(cards, CardBuilder.create("101248")
                                .name("Mozambique Allure")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                anyOf(hasSect(Sect.LAIBON), isNonTitled())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101255")
                                .name("Muricia's Call")
                                .type("Action")
                                .disciplines("ani spi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("ani", "spi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("ani", "spi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101257")
                                .name("Muse of Flame")
                                .type("Action")
                                .disciplines("ven")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(imbuedWith("ven"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101258")
                                .name("Mustajib")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101280")
                                .name("New Management")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101281")
                                .name("New Moon Sigil")
                                .type("Action")
                                .disciplines("spi")
                                .bloodCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("spi"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("spi"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101283")
                                .name("Night Moves")
                                .type("Action")
                                .disciplines("obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101284")
                                .name("Nightmare Curse")
                                .type("Action")
                                .disciplines("aus chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("aus", "chi"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("aus", "chi"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101291")
                                .name("No Secrets From the Magaji")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.MAGAJI))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101296")
                                .name("Nose of the Hound")
                                .type("Action")
                                .disciplines("spi aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("spi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("spi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101297")
                                .name("Nosferatu Bestial")
                                .type("Action")
                                .clan("Nosferatu")
                                .capacity(2)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101301")
                                .name("Nosferatu Performance Art")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101315")
                                .name("Of Noble Blood")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.PRIMOGEN))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101316")
                                .name("Off Kilter")
                                .type("Action")
                                .clan("Samedi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Samedi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101324")
                                .name("Open War")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        game.view().set(Attributes.OPEN_WAR_PLAYED,
                                                                                        true);
                                                                        action.sourceCard().ifPresent(card -> {
                                                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        });
                                                                }))
                                                .assignable(vampireWithTitle(Title.BARON))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null
                                                                                && !game.view().optionalBoolean(
                                                                                                Attributes.OPEN_WAR_PLAYED,
                                                                                                false))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101324:enter_combat")
                                                .name("Open War: Enter Combat")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> subject != null
                                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && isMinion().test(game, v)
                                                                                                && isReady().test(game, v)
                                                                                                && !subject.controllerId()
                                                                                                                .equals(v.controllerId()))))
                                                .usable(providerInPlay())
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId())))
                                .providedGameAction(GameActionDefinitionBuilder.create("101324:burn_location")
                                                .name("Open War: Burn Location")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .variablePoolCost((game, action) -> 2)
                                                                .resolveAction((game, action) -> action.targetCard()
                                                                                .filter(net.vekn.vtes.views.View::isInPlay)
                                                                                .ifPresent(loc -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                loc))))
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(allOf(
                                                                readyWithPool(2),
                                                                (game, subject) -> game != null
                                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && Boolean.parseBoolean(
                                                                                                                v.get(Card.LOCATION)))))
                                                .usable(providerInPlay())
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID id = UUID.fromString(valueStr.trim());
                                                                net.vekn.vtes.views.View v = actionView.game()
                                                                                .getView(id);
                                                                return v != null
                                                                                && v.isInPlay()
                                                                                && !v.isContested()
                                                                                && Boolean.parseBoolean(
                                                                                                v.get(Card.LOCATION));
                                                        } catch (RuntimeException e) {
                                                                return false;
                                                        }
                                                }))
                                .providedGameAction(GameActionDefinitionBuilder.create("101324:add_counter")
                                                .name("Open War: Move 1 Pool Counter")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.MASTER),
                                                                isActivePlayer(),
                                                                hasMasterAction(),
                                                                canPayPool(1),
                                                                (game, subject) -> game != null
                                                                                && game.view().currentGameAction()
                                                                                                .isEmpty()))
                                                .usable(providerInPlay())
                                                .evaluate((game, av) -> av.provider().ifPresent(openWar -> {
                                                        if (!(av.controller() instanceof PlayerView player)) {
                                                                return;
                                                        }
                                                        player.set(Attributes.MASTER_ACTIONS,
                                                                        Math.max(0, player.optionalInteger(
                                                                                        Attributes.MASTER_ACTIONS, 0)
                                                                                        - 1));
                                                        StandardGameActions.payPool(game, player, 1);
                                                        int counters = openWar.optionalInteger(Attributes.COUNTERS, 0)
                                                                        + 1;
                                                        openWar.set(Attributes.COUNTERS, counters);
                                                        if (counters >= 4) {
                                                                StandardGameActions.burnPermanentToAshHeap(game,
                                                                                openWar);
                                                                if (!player.isOusted()) {
                                                                        player.set(Attributes.POOL, player.pool() + 4);
                                                                }
                                                        }
                                                        game.reconcile();
                                                }))));

                add(cards, CardBuilder.create("101327")
                                .name("Oppugnant Night")
                                .type("Action")
                                .clan("Blood Brother")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Blood Brother"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101348")
                                .name("Panacea")
                                .type("Action")
                                .disciplines("obe aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101349")
                                .name("Pandora's Whisper")
                                .type("Action")
                                .disciplines("myt nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("myt"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("myt"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101356")
                                .name("Passion")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101357")
                                .name("Patagia: Flaps Allowing Limited Flight")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101375")
                                .name("Patronage")
                                .type("Action")
                                .clan("Toreador antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Toreador antitribu"))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101376")
                                .name("Patshiv")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ravnos"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101392")
                                .name("Persistent Echo")
                                .type("Action")
                                .disciplines("mel aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101396")
                                .name("Petra Resonance")
                                .type("Action")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Malkavian"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102358")
                                .name("Phantasmagoria")
                                .type("Action")
                                .clan("Ravnos")
                                .disciplines("pre")
                                .bloodCost(1)
                                .attributeEffect(Attributes.STEALTH, -1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed((game, action) -> StandardGameActions
                                                                                .isTargetControlledByOtherPlayer(
                                                                                                game, action,
                                                                                                Attributes.TARGET_MINION))
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePhantasmagoriaAction(game,
                                                                                                action, false)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.attachToAnyMinionTargetValidator())
                                                .assignable(allOf(vampireWith("pre"), hasClan("Ravnos")))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        StandardGameActions.hasAnyReadyMinion())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed((game, action) -> StandardGameActions
                                                                                .isTargetControlledByOtherPlayer(
                                                                                                game, action,
                                                                                                Attributes.TARGET_MINION))
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePhantasmagoriaAction(game,
                                                                                                action, true)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.attachToAnyMinionTargetValidator())
                                                .assignable(allOf(vampireWithSuperior("pre"), hasClan("Ravnos")))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        StandardGameActions.hasAnyReadyMinion())))
                                .providedGameAction(StandardGameActions.burnInPlayCardAction("102358")));
        }

        private static void registerPart8(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101399")
                                .name("Phobia")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("ser"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102333")
                                .name("Pillars Fall")
                                .type("Action")
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(
                                                                                                isVampire(), isReady()))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(allOf(isVampire(), hasPath("Caine")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("102291")
                                .name("Pit of Contemplation")
                                .type("Action")
                                .clan("Hecata")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        card.set(Attributes.COUNTERS,
                                                                                                        1);
                                                                                        game.checkContest(card);
                                                                                        game.reconcile();
                                                                                })))
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable(isReadyAndUnlocked()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102291:add_counter")
                                                .name("Pit of Contemplation: Add 1 Counter")
                                                .action(ActionDefinition.builder("102291:add_counter")
                                                                .baseStealth(1)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested())
                                                                                .ifPresent(card -> card.set(
                                                                                                Attributes.COUNTERS,
                                                                                                card.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0)
                                                                                                                + 1))))
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && isReadyAndUnlocked().test(game, subject)))
                                .providedGameAction(GameActionDefinitionBuilder.create("102291:unlock_banish")
                                                .name("Pit of Contemplation: Burn to Move Vampire to Uncontrolled")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !provider.controllerId().equals(subject.id())
                                                                        || game.view().phase() != Phase.UNLOCK
                                                                        || !isActivePlayer().test(game, subject)) {
                                                                return false;
                                                        }
                                                        int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                                                        if (counters <= 0) {
                                                                return false;
                                                        }
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        UUID predId = ctrl.predatorId();
                                                        UUID preyId = ctrl.preyId();
                                                        return game.views().anyMatch(v -> v.isInPlay()
                                                                        && isVampire().test(game, v)
                                                                        && (predId.equals(v.controllerId()) || preyId
                                                                                        .equals(v.controllerId()))
                                                                        && v.integerValue(Attributes.CAPACITY, 0)
                                                                                        .value() < counters);
                                                })
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                .candidates(av -> av.provider().map(provider -> {
                                                                        int counters = provider.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        PlayerView ctrl = av.game().view().player(
                                                                                        provider.controllerId());
                                                                        UUID predId = ctrl.predatorId();
                                                                        UUID preyId = ctrl.preyId();
                                                                        return av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && isVampire().test(
                                                                                                                        av.game(),
                                                                                                                        v)
                                                                                                        && (predId.equals(
                                                                                                                        v.controllerId())
                                                                                                                        || preyId.equals(
                                                                                                                                        v.controllerId()))
                                                                                                        && v.integerValue(
                                                                                                                        Attributes.CAPACITY,
                                                                                                                        0)
                                                                                                                        .value() < counters)
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                }).orElse(List.of()))
                                                                .selections(1, 1)
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .filter(p -> p.isInPlay() && !p.isContested())
                                                                .ifPresent(provider -> {
                                                                        UUID targetId = actionView.optionalId(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .orElse(null);
                                                                        if (targetId == null) {
                                                                                return;
                                                                        }
                                                                        game.views()
                                                                                        .filter(v -> targetId
                                                                                                        .equals(v.id()))
                                                                                        .findFirst()
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .moveVampireToUncontrolled(
                                                                                                                        game,
                                                                                                                        target));
                                                                        provider.burn(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102291:burn")
                                                .name("Pit of Contemplation: Burn")
                                                .action(ActionDefinition.builder("102291:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .filter(View::isInPlay)
                                                                                .ifPresent(card -> card.burn(
                                                                                                Region.ASH_HEAP))))
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject))));

                add(cards, CardBuilder.create("101407")
                                .name("Poison the Well of Life")
                                .type("Action")
                                .disciplines("qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("qui"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("qui"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101418")
                                .name("Political Struggle")
                                .type("Action")
                                .clan("Lasombra")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Lasombra"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101423")
                                .name("Possession")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("nec"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("nec"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101425")
                                .name("Potio Martyrium")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101446")
                                .name("Praetorian Backer")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101474")
                                .name("Precision")
                                .type("Action")
                                .disciplines("cel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("cel"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("cel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101476")
                                .name("Precognizant Mobility")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("101481")
                                .name("Pressing Flesh")
                                .type("Action")
                                .disciplines("thn")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("thn"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("thn"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101483")
                                .name("Preternatural Strength")
                                .type("Action")
                                .disciplines("pot")
                                .bloodCost(1)
                                .attributeEffect(Attributes.STRENGTH, 1, Attributes.EFFECT_LEVEL_INFERIOR)
                                .attributeEffect(Attributes.STRENGTH, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(2)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> resolvePreternaturalStrength(
                                                                                                game, action,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(vampireWith("pot"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101483"))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(2)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> resolvePreternaturalStrength(
                                                                                                game, action,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("pot"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101483")))));

                add(cards, CardBuilder.create("101486")
                                .name("Principia Discordia")
                                .type("Action")
                                .disciplines("aus qui ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101488")
                                .name("Priority Shift")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101489")
                                .name("Prison of the Mind")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101495")
                                .name("Propaganda")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolvePropagandaSuperiorAction))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("101509")
                                .name("Psychic Projection")
                                .type("Action")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101510")
                                .name("Psychic Veil")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102302")
                                .name("Psychophagia")
                                .type("Action")
                                .clan("Hecata")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .hunt()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        action.actingMinion().ifPresent(actor -> {
                                                                                actor.markUsedThisTurn("102302");
                                                                                action.targetCard()
                                                                                                .filter(c -> c.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.ASH_HEAP)
                                                                                                .ifPresent(ally -> {
                                                                                                        ally.moveTo(Region.REMOVED);
                                                                                                        String mode = action
                                                                                                                        .optionalString(Attributes.OPTION)
                                                                                                                        .orElse("GAIN_3");
                                                                                                        if ("GAIN_2_UNLOCK"
                                                                                                                        .equalsIgnoreCase(
                                                                                                                                        mode)) {
                                                                                                                StandardGameActions
                                                                                                                                .gainBloodCapped(
                                                                                                                                                actor,
                                                                                                                                                2);
                                                                                                                actor.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                                "gained 2 blood and unlocked");
                                                                                                        } else {
                                                                                                                StandardGameActions
                                                                                                                                .gainBloodCapped(
                                                                                                                                                actor,
                                                                                                                                                3);
                                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                                "gained 3 blood");
                                                                                                        }
                                                                                                        game.reconcile();
                                                                                                });
                                                                        });
                                                                }))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.ASH_HEAP)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.ASH_HEAP)
                                                                                .filter(v -> v.optionalCard()
                                                                                                .map(Card::isAlly)
                                                                                                .orElse(false))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .argument(net.vekn.vtes.effects.OptionChoiceArgument.builder(
                                                                Attributes.OPTION,
                                                                net.vekn.vtes.client.ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                .options(List.of(
                                                                                new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                                                                                "GAIN_3",
                                                                                                "Gain 3 blood"),
                                                                                new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                                                                                "GAIN_2_UNLOCK",
                                                                                                "Gain 2 blood and unlock")))
                                                                .build())
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        (game, subject) -> game != null
                                                                                && subject != null
                                                                                && !subject.isUsedThisTurn("102302")
                                                                                && game.views().anyMatch(v -> v
                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.ASH_HEAP
                                                                                                && v.optionalCard().map(
                                                                                                                Card::isAlly)
                                                                                                                .orElse(false))))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101512")
                                .name("Public Enemy")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH),
                                                                not(isRedList())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101513")
                                .name("Public Trust")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                }))
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                addBloodToUncontrolledTarget(action, 1);
                                                                        }
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                uncontrolledVampireTargetValidator(isVampire()))
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        hasUncontrolledVampireMatching(isVampire())))));

                add(cards, CardBuilder.create("101517")
                                .name("Pulse of the Canaille")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(3)
                                .attributeEffect(Attributes.BLEED_AMOUNT, 2, Attributes.EFFECT_LEVEL_SUPERIOR)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false))
                                                .assignable(vampireWith("aus"))
                                                .usable(readyWithBlood(3))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 3, 0, 0,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(allOf(readyWithBlood(3), notHasAttachedCard("101517")))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("101215")
                                .name("Puppet Master")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        View target = action.optionalId(
                                                                                        Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .orElse(null);
                                                                        View card = action.sourceCard().orElse(null);
                                                                        if (target == null || card == null) {
                                                                                return;
                                                                        }
                                                                        card.moveTo(Region.IN_PLAY);
                                                                        card.set(Attributes.CONTROLLER,
                                                                                        action.actingPlayerId());
                                                                        card.set(Attributes.PUPPET_MASTER_ARMED, false);
                                                                        target.attachView(card);
                                                                        target.set(Attributes.LOCKED, true);
                                                                        game.reconcile();
                                                                }))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .youngerReadyVampireTargetValidator())
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(readyWithBlood(2), hasYoungerReadyVampire())))
                                .providedGameAction(GameActionDefinitionBuilder.create("101215:take_control")
                                                .name("Puppet Master: Burn to Unlock and Take Control")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalBoolean(
                                                                                Attributes.PUPPET_MASTER_ARMED, false)
                                                                && subject != null
                                                                && provider.controllerId().equals(subject.id())
                                                                && game.view().phase() == Phase.MINION
                                                                && isActivePlayer().test(game, subject)
                                                                && provider.attachedTo().isPresent())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .filter(p -> p.isInPlay() && !p.isContested())
                                                                .ifPresent(provider -> {
                                                                        View target = provider.attachedTo()
                                                                                        .orElse(null);
                                                                        if (target == null) {
                                                                                return;
                                                                        }
                                                                        UUID newControllerId = actionView
                                                                                        .controllerId();
                                                                        target.detachView(provider);
                                                                        provider.set(Attributes.PUPPET_MASTER_ARMED,
                                                                                        (String) null);
                                                                        provider.moveTo(Region.ASH_HEAP);
                                                                        target.set(Attributes.LOCKED, false);
                                                                        UUID prevControllerId = target.controllerId();
                                                                        if (!newControllerId.equals(prevControllerId)) {
                                                                                target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO,
                                                                                                prevControllerId);
                                                                                target.set(Attributes.CONTROLLER,
                                                                                                newControllerId);
                                                                        }
                                                                        game.checkContest(target);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("101522")
                                .name("Purity of the Beast")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101526")
                                .name("Putrescent Servitude")
                                .type("Action")
                                .disciplines("thn")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("thn"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("thn"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("102335")
                                .name("Putrescent Sustenance")
                                .type("Action")
                                .disciplines("obl tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePutrescentSustenanceAction(game,
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.allyInAnyAshHeapTargetValidator())
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .putrescentBeneficiaryTargetValidator())
                                                .assignable(allOf(
                                                        vampireWithAny("obl", "tha"),
                                                        hasPath("Death and the Soul")))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasAllyInAnyAshHeap())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePutrescentSustenanceAction(game,
                                                                                                action, 3)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.allyInAnyAshHeapTargetValidator())
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .putrescentBeneficiaryTargetValidator())
                                                .assignable(allOf(
                                                        vampireWithAnySuperior("obl", "tha"),
                                                        hasPath("Death and the Soul")))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasAllyInAnyAshHeap()))));

                add(cards, CardBuilder.create("101539")
                                .name("Rampage")
                                .type("Action")
                                .disciplines("pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pot"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101543")
                                .name("Rapid Healing")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .rescue()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .requiredActorRegion(Region.TORPOR)
                                                                .skipsCombatOnBlock(true)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .filter(actor -> actor.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR)
                                                                                .ifPresent(actor -> StandardGameActions
                                                                                                .moveRescuedVampireToReady(
                                                                                                                game,
                                                                                                                actor))))
                                                .assignable(vampireWith("for"))
                                                .usable(allOf(isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .rescue()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .requiredActorRegion(Region.TORPOR)
                                                                .skipsCombatOnBlock(true)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .filter(actor -> actor.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR)
                                                                                .ifPresent(actor -> {
                                                                                        StandardGameActions
                                                                                                        .moveRescuedVampireToReady(
                                                                                                                        game,
                                                                                                                        actor);
                                                                                        StandardGameActions
                                                                                                        .gainBloodCapped(
                                                                                                                        actor,
                                                                                                                        1);
                                                                                })))
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(allOf(isInTorpor(), isUnlocked()))));

                add(cards, CardBuilder.create("101546")
                                .name("Rastacourere")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("101549")
                                .name("Rave")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101554")
                                .name("Raw Recruit")
                                .type("Action")
                                .clan("Gargoyle")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfClan("Gargoyle"), hasTrait("slave")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101555")
                                .name("Rayzeel's Song")
                                .type("Action")
                                .disciplines("val ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("val"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("val"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101560")
                                .name("Reality")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("chi"))
                                                .usable(readyWithBlood(3))));

                add(cards, CardBuilder.create("101568")
                                .name("Recruiting Party")
                                .type("Action")
                                .clan("Ventrue antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ventrue antitribu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101570")
                                .name("Recruitment Exercise")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101571")
                                .name("Recure of the Homeland")
                                .type("Action")
                                .clan("Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Tremere antitribu"))
                                                .usable(isInTorpor())));

                add(cards, CardBuilder.create("101574")
                                .name("Red List")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101579")
                                .name("Redistribution")
                                .type("Action")
                                .disciplines("san")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("san"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("san"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101582")
                                .name("Reformation")
                                .type("Action")
                                .disciplines("chi dom ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("101585")
                                .name("Regeneration")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(allOf(isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(allOf(isInTorpor(), isUnlocked()))));
        }

}
