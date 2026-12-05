package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.NumberRangeArgument;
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

/**
 * Registry helper for standard Action library cards.
 */
final class StandardCardsActions {

        private StandardCardsActions() {
        }

        /**
         * Registers cards into the provided map.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                registerPart1(cards);
                registerPart2(cards);
                registerPart3(cards);
                registerPart4(cards);
                registerPart5(cards);
                registerPart6(cards);
                registerPart7(cards);
                registerPart8(cards);
                registerPart9(cards);
                registerPart10(cards);
                registerPart11(cards);
                registerPart12(cards);
        }

        private static void registerPart1(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100002")
                                .name("419 Operation")
                                .type("Action")
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Osebo")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100004")
                                .name("Abactor")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100006")
                                .name("Abbot")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.actingMinion()
                                                                                                .ifPresent(actor -> {
                                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                                        actor.controllerId());
                                                                                                        card.set(Attributes.LOCKED,
                                                                                                                        false);
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        actor.attachView(
                                                                                                                        card);
                                                                                                        actor.set(Attributes.LOCKED,
                                                                                                                        false);
                                                                                                        actor.reconcile();
                                                                                                }))))
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> subject.attachedViews().stream()
                                                                                .noneMatch(v -> v.isInPlay()
                                                                                                && "100006".equals(v
                                                                                                                .optionalString(Attributes.CARD_ID)
                                                                                                                .orElse(null)))))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100008")
                                .name("Ablative Skin")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100010")
                                .name("Abomination")
                                .type("Action")
                                .capacity(4)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("102309")
                                .name("Abuse of Power")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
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
                                                .assignable(allOf(isVampire(), hasPath("Caine")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100028")
                                .name("Ahrimane Protectorate")
                                .type("Action")
                                .clan("Ahrimane")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100046")
                                .name("Ambush")
                                .type("Action")
                                .combatEffect(CombatEffectDefinition.builder("100046:maneuver")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "100046:maneuver")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100057")
                                .name("Anarch Secession")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100068")
                                .name("Anima Gathering")
                                .type("Action")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100072")
                                .name("Anonymous Freight")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100075")
                                .name("Antithesis")
                                .type("Action")
                                .disciplines("jud")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isImbued(), hasDiscipline("jud")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100079")
                                .name("Aranthebes, The Immortal")
                                .type("Action")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.actingPlayer()
                                                                                                .ifPresent(player -> {
                                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                                        player.id());
                                                                                                        card.set(Attributes.LOCKED,
                                                                                                                        false);
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        player.attachView(
                                                                                                                        card);
                                                                                                        game.checkContest(
                                                                                                                        card);
                                                                                                        player.reconcile();
                                                                                                }))))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("100079:stealth")
                                                .name("Aranthebes, The Immortal: Lock for -1 Stealth to Predator")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                                                                net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED),
                                                                (game, subject) -> {
                                                                        if (!(subject instanceof PlayerView player)
                                                                                        || player.predator() == null) {
                                                                                return false;
                                                                        }
                                                                        return game.view().currentAction()
                                                                                        .map(a -> player.predator().id()
                                                                                                        .equals(a.actingPlayerId()))
                                                                                        .orElse(false);
                                                                }))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject.id().equals(provider.controllerId()))
                                                .evaluate((game, av) -> av.provider().ifPresent(aranthebes -> {
                                                        aranthebes.set(Attributes.LOCKED, true);
                                                        game.view().currentAction().ifPresent(action -> {
                                                                action.set(Attributes.STEALTH,
                                                                                action.optionalInteger(
                                                                                                Attributes.STEALTH, 0)
                                                                                                - 1);
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "-1 stealth from Aranthebes");
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100079:shuffle")
                                                .name("Shuffle Aranthebes, The Immortal into Owner's Library")
                                                .action(ActionDefinition.builder("100079:shuffle")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.optionalId(Attributes.ATTACHED_TO)
                                                                                                        .filter(game::hasView)
                                                                                                        .map(game::getView)
                                                                                                        .ifPresent(host -> host
                                                                                                                        .detachView(card));
                                                                                        card.set(Attributes.ATTACHED_TO,
                                                                                                        (String) null);
                                                                                        card.set(Attributes.LOCKED,
                                                                                                        false);
                                                                                        card.set(Attributes.CONTESTED,
                                                                                                        false);
                                                                                        PlayerView owner = game.view()
                                                                                                        .player(card.ownerId());
                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                        owner.id());
                                                                                        card.set(Attributes.INDEX, owner
                                                                                                        .library()
                                                                                                        .size());
                                                                                        card.moveTo(Region.LIBRARY);
                                                                                        game.reconcile();
                                                                                        owner.shuffle(owner.library());
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "shuffled Aranthebes into library");
                                                                                })))
                                                .assignable(allOf(isVampire(), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null)));

                add(cards, CardBuilder.create("100088")
                                .name("Armor of Terra")
                                .type("Action")
                                .disciplines("vis tha")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vis")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100093")
                                .name("Army of Rats")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(GameActionDefinitionBuilder.create("100093:unlock_burn")
                                                .name("Army of Rats: Prey Burns 1 Pool")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView ctrl
                                                                && !ctrl.isOusted()
                                                                && ctrl.id().equals(provider.controllerId())
                                                                && ctrl.prey() != null
                                                                && !ctrl.prey().isOusted())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        PlayerView prey = actionView.controller()
                                                                                        .as(PlayerView.class).prey();
                                                                        if (prey != null && !prey.isOusted()) {
                                                                                StandardGameActions.payPool(game, prey,
                                                                                                1);
                                                                        }
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(StandardGameActions.burnInPlayCardAction("100093")));

                add(cards, CardBuilder.create("100094")
                                .name("Arson")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100099")
                                .name("Art Scam")
                                .type("Action")
                                .clan("Toreador antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100100")
                                .name("Art's Traumatic Essence")
                                .type("Action")
                                .disciplines("mel aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100109")
                                .name("Atonement")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMaxCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100110")
                                .name("Augur")
                                .type("Action")
                                .disciplines("viz")
                                .convictionCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isImbued(), hasDiscipline("viz")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayConviction(1)))));

                add(cards, CardBuilder.create("102310")
                                .name("Augury of Doom")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        StandardGameActions.putPlayedActionCardInPlay(
                                                                                        game, action);
                                                                        StandardGameActions.checkAuguryOfDoom(game);
                                                                }))
                                                .assignable(allOf(isVampire(), hasPath("Caine")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && StandardGameActions
                                                                                                .countControlledInPlayCopies(
                                                                                                                game,
                                                                                                                subject.controllerId(),
                                                                                                                "102310") == 0)))
                                .providedGameAction(GameActionDefinitionBuilder.create("102310:prey_unlock_burn")
                                                .name("Augury of Doom: Burn Pool per Torpor Vampire")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.isUsedThisTurn()
                                                                        || !(subject instanceof PlayerView activePlayer)
                                                                        || activePlayer.isOusted()) {
                                                                return false;
                                                        }
                                                        PlayerView ctrl = game.view().player(provider.controllerId());
                                                        PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                                        if (prey == null || prey.isOusted()
                                                                        || !prey.id().equals(activePlayer.id())) {
                                                                return false;
                                                        }
                                                        return game.views().anyMatch(v -> prey.id().equals(
                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                        .orElse(null))
                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                        Region.class,
                                                                                        null) == Region.TORPOR
                                                                        && isVampire().test(game, v));
                                                })
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        PlayerView prey = actionView.controller()
                                                                                        .as(PlayerView.class);
                                                                        int torporCount = (int) game.views()
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.TORPOR
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        v))
                                                                                        .count();
                                                                        if (torporCount > 0) {
                                                                                StandardGameActions.payPool(game, prey,
                                                                                                torporCount);
                                                                        }
                                                                        StandardGameActions.checkAuguryOfDoom(game);
                                                                        game.reconcile();
                                                                }))));

                add(cards, CardBuilder.create("100128")
                                .name("Baltimore Purge")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100129")
                                .name("Bamba")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSect(Sect.LAIBON),
                                                                isNonSterile(),
                                                                hasMinCapacity(4)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100134")
                                .name("Barrenness")
                                .type("Action")
                                .disciplines("mal")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100142")
                                .name("Bauble")
                                .type("Action")
                                .disciplines("vic")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100150")
                                .name("Belonging Grants Protection")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.MAGAJI)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100155")
                                .name("Bestow Vigor")
                                .type("Action")
                                .disciplines("for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100159")
                                .name("Big Game")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100162")
                                .name("Biothaumaturgic Experiment")
                                .type("Action")
                                .disciplines("tha")
                                .poolCost(1)
                                .attributeEffect(Attributes.STRENGTH, 1)
                                .combatEffect(CombatEffectDefinition.builder("100162:maneuver")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .maneuverGrant(ManeuverGrant.builder("100162:maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Biothaumaturgic Experiment [tha] (Employ Animal Retainer)")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentInferior))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .regions(Region.HAND)
                                                                .candidates(av -> av.subject()
                                                                                .map(s -> StandardGameActions
                                                                                                .eligibleAnimalRetainersInHand(
                                                                                                                av.game(),
                                                                                                                s, 1))
                                                                                .orElse(List.of()))
                                                                .build())
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayPool(1),
                                                                (game, subject) -> !StandardGameActions
                                                                                .eligibleAnimalRetainersInHand(game,
                                                                                                subject, 1)
                                                                                .isEmpty()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Biothaumaturgic Experiment [THA] (Attach +1 Strength & Maneuver)")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentSuperior))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION)
                                                                .regions(Region.READY)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                                && isMinion().test(av
                                                                                                                .game(),
                                                                                                                v)
                                                                                                && av.controllerId()
                                                                                                                .equals(v.controllerId()))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100167")
                                .name("Black Hand Emissary")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100168")
                                .name("Black Hand Ritual")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100169")
                                .name("Black Metamorphosis")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100173")
                                .name("Blackmail")
                                .type("Action")
                                .disciplines("obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100179")
                                .name("Blessed Audience")
                                .type("Action")
                                .disciplines("mel aus")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100182")
                                .name("Blessing of Chaos")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100185")
                                .name("Blessing of the Name")
                                .type("Action")
                                .clan("Salubri antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Salubri antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReady(), canPayBlood(1)))));

                add(cards, CardBuilder.create("100191")
                                .name("Blithe Acceptance")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100194")
                                .name("Blood Bond")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100197")
                                .name("Blood Clots")
                                .type("Action")
                                .disciplines("qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100200")
                                .name("Blood Feast")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));
        }

        private static void registerPart2(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100202")
                                .name("Blood Hunt")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100213")
                                .name("Blood Tempering")
                                .type("Action")
                                .disciplines("for qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("for", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("for", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100204")
                                .name("Blood of Sandman")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100206")
                                .name("Blood of the Sabbat")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100218")
                                .name("Bloodbath")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100220")
                                .name("Blooding")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100222")
                                .name("Bloodlust")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100225")
                                .name("Bloodwork")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100234")
                                .name("Bond")
                                .type("Action")
                                .disciplines("inn")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isImbued(), hasDiscipline("inn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100240")
                                .name("Border Skirmish")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102247")
                                .name("Break the Bonds")
                                .type("Action")
                                .disciplines("ani obf pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, false)))
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, false, true)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, false)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("ani", "obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, false, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("ani", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("obf", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("ani", "obf", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100253")
                                .name("Brick Laying")
                                .type("Action")
                                .disciplines("pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100256")
                                .name("Brother in Arms")
                                .type("Action")
                                .clan("Salubri antitribu")
                                .capacity(2)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasClan("Salubri antitribu"),
                                                                isNonSterile(),
                                                                hasMinCapacity(3)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100263")
                                .name("Brutal Influence")
                                .type("Action")
                                .disciplines("pot")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100265")
                                .name("Bujo")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100266")
                                .name("Bum's Rush")
                                .type("Action")
                                .combatEffect(CombatEffectDefinition.builder("100266:press")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .pressGrant(PressGrant.builder("press")
                                                                .direction(PressDirection.CONTINUE)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "100266:press")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100280")
                                .name("Call the Great Beast")
                                .type("Action")
                                .clan("Baali")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Baali")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100300")
                                .name("Carrion Coffin")
                                .type("Action")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100305")
                                .name("Cat Burglary")
                                .type("Action")
                                .disciplines("cel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100313")
                                .name("Celestial Harmony")
                                .type("Action")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100316")
                                .name("Chain of Command")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100318")
                                .name("Chair of Hades")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100320")
                                .name("Chameleon")
                                .type("Action")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100330")
                                .name("Charge of the Buffalo")
                                .type("Action")
                                .disciplines("spi for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100334")
                                .name("Charming Lobby")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100336")
                                .name("Cheat the Fates")
                                .type("Action")
                                .disciplines("tem pre")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("102246")
                                .name("Childe of the Revolution")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .putsVampireInPlay()
                                                                .resolveAction(StandardGameActions::resolveChildeOfTheRevolutionAction))
                                                .assignable(allOf(isVampire(), hasTitle(Title.BARON), isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100340")
                                .name("Children of Stone")
                                .type("Action")
                                .disciplines("vis tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vis")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100341")
                                .name("Chill of Oblivion")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100345")
                                .name("Choir")
                                .type("Action")
                                .disciplines("mel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100346")
                                .name("Chronicle of the Lost Tribe")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100353")
                                .name("Clan Impersonation")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100355")
                                .name("Clandestine Contract")
                                .type("Action")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim"),
                                                                hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100357")
                                .name("Cleansing Ritual")
                                .type("Action")
                                .disciplines("obe dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100359")
                                .name("Clio's Kiss")
                                .type("Action")
                                .disciplines("tem dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100360")
                                .name("Cloak of Blood")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100365")
                                .name("Clotho's Gift")
                                .type("Action")
                                .disciplines("tem obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100369")
                                .name("Coagulated Entity")
                                .type("Action")
                                .disciplines("san")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100375")
                                .name("Cold Amber's Hold")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100384")
                                .name("Command the Legion")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static void registerPart3(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100387")
                                .name("Community Justice")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100388")
                                .name("Compel the Spirit")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100390")
                                .name("Computer Hacking")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100391")
                                .name("Conceal")
                                .type("Action")
                                .disciplines("obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_CARD)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .filter(target -> StandardGameActions
                                                                                                .isInPlayEquipment(game,
                                                                                                                target))
                                                                                .ifPresent(target -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                target))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                .entityTypes(EntityType.CARD)
                                                                .candidates(av -> av.game().views()
                                                                                .filter(v -> StandardGameActions
                                                                                                .isInPlayEquipment(av
                                                                                                                .game(),
                                                                                                                v))
                                                                                .map(View::id)
                                                                                .toList())
                                                                .build())
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                existsViewMatching(
                                                                                StandardGameActions::isInPlayEquipment))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_CARD)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .filter(target -> isLocationPermanent()
                                                                                                .test(game, target))
                                                                                .ifPresent(target -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game,
                                                                                                                target))))
                                                .argument(StandardGameActions.anyInPlayLocationTargetArgument(
                                                                Attributes.TARGET_CARD))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                existsViewMatching(isLocationPermanent())))));

                add(cards, CardBuilder.create("100393")
                                .name("Concert Tour")
                                .type("Action")
                                .clan("Daughter of Cacophony")
                                .bloodCost(1)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Daughter of Cacophony")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100395")
                                .name("Concordance")
                                .type("Action")
                                .disciplines("dai ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100396")
                                .name("Condemn the Sins of the Father")
                                .type("Action")
                                .disciplines("qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100397")
                                .name("Condemnation: Betrayed")
                                .type("Action")
                                .disciplines("dai ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100398")
                                .name("Condemnation: Doomed")
                                .type("Action")
                                .disciplines("dai obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100399")
                                .name("Condemnation: Languid")
                                .type("Action")
                                .disciplines("dai pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100400")
                                .name("Condemnation: Mute")
                                .type("Action")
                                .disciplines("dai chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100413")
                                .name("Consecration Rites")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100415")
                                .name("Consignment to Duat")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100416")
                                .name("Constant Revolution")
                                .type("Action")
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
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(GameActionDefinitionBuilder.create("100416:unlock_counter")
                                                .name("Constant Revolution: Add 1 Counter")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && activePlayer.id().equals(provider.controllerId()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        card.set(Attributes.COUNTERS,
                                                                                        card.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) + 1);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100416:resolve_unlock")
                                                .name("Constant Revolution: Burn Random Hand Cards / Burn Pool")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && !activePlayer.id().equals(provider.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(0)
                                                                .max(av -> {
                                                                        PlayerView activePlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        int counters = av.provider()
                                                                                        .map(c -> c.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))
                                                                                        .orElse(0);
                                                                        return Math.min(counters,
                                                                                        activePlayer.hand().size());
                                                                })
                                                                .unit("random hand cards to burn")
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView activePlayer = game.view().player(
                                                                                        actionView.controllerId());
                                                                        int counters = card.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                return;
                                                                        }
                                                                        card.markUsedThisTurn();
                                                                        int chosenCards = actionView.optionalInteger(
                                                                                        Attributes.AMOUNT, 0);
                                                                        var hand = new ArrayList<>(activePlayer.hand());
                                                                        int actualCards = Math.min(
                                                                                        Math.max(0, chosenCards),
                                                                                        Math.min(counters,
                                                                                                        hand.size()));
                                                                        for (int i = 0; i < actualCards; i++) {
                                                                                int idx = ThreadLocalRandom.current()
                                                                                                .nextInt(hand.size());
                                                                                View chosen = hand.remove(idx);
                                                                                chosen.moveTo(Region.ASH_HEAP);
                                                                        }
                                                                        int poolToBurn = counters - actualCards;
                                                                        if (poolToBurn > 0) {
                                                                                StandardGameActions.payPool(game,
                                                                                                activePlayer,
                                                                                                poolToBurn);
                                                                        }
                                                                        activePlayer.reconcile();
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("100416:burn")
                                                .name("Constant Revolution: Burn")
                                                .action(ActionDefinition.builder("100416:burn")
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        action.actingPlayer().ifPresent(
                                                                                        p -> StandardGameActions
                                                                                                        .payPool(game, p,
                                                                                                                        1));
                                                                        action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card.burn(
                                                                                                        Region.ASH_HEAP));
                                                                }))
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && isReadyAndUnlocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && canPayPool(1).test(game, subject))));

                add(cards, CardBuilder.create("100418")
                                .name("Contagion")
                                .type("Action")
                                .disciplines("dai")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100430")
                                .name("Corruption")
                                .type("Action")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100436")
                                .name("Covenant of Blood")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasNotSect(Sect.CAMARILLA),
                                                                hasMinCapacity(8)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100440")
                                .name("Create Gargoyle")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .capacity(2)
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu"),
                                                                isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))));

                add(cards, CardBuilder.create("100441")
                                .name("Creation Rites")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT),
                                                                isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102213")
                                .name("Creeping Sabotage")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .variableBloodCost((game, action) -> StandardGameActions
                                                                                .countControlledInPlayCopies(
                                                                                                game,
                                                                                                action.actingPlayerId(),
                                                                                                "102213"))
                                                                .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && canPayBlood(StandardGameActions
                                                                                                .countControlledInPlayCopies(
                                                                                                                game,
                                                                                                                subject.controllerId(),
                                                                                                                "102213"))
                                                                                                .test(game, subject))))
                                .providedGameAction(GameActionDefinitionBuilder.create("102213:unlock_burn")
                                                .name("Creeping Sabotage: Prey Burns 1 Pool")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView ctrl
                                                                && !ctrl.isOusted()
                                                                && ctrl.id().equals(provider.controllerId())
                                                                && ctrl.prey() != null
                                                                && !ctrl.prey().isOusted())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        PlayerView prey = actionView.controller()
                                                                                        .as(PlayerView.class).prey();
                                                                        if (prey != null && !prey.isOusted()) {
                                                                                StandardGameActions.payPool(game, prey,
                                                                                                1);
                                                                        }
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(StandardGameActions.burnInPlayCardAction("102213")));

                add(cards, CardBuilder.create("100477")
                                .name("Cryptic Mission")
                                .type("Action")
                                .disciplines("tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100479")
                                .name("Cull the Herd")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100486")
                                .name("Daemonic Possession")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("102314")
                                .name("Dance of the Dead")
                                .type("Action")
                                .unique()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.actingPlayer()
                                                                                                .ifPresent(player -> {
                                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                                        player.id());
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        4);
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        player.attachView(
                                                                                                                        card);
                                                                                                        game.checkContest(
                                                                                                                        card);
                                                                                                        player.reconcile();
                                                                                                }))))
                                                .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102314:maneuver")
                                                .name("Dance of the Dead: Burn 1 Counter for 1 Maneuver")
                                                .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                .builder("102314:maneuver_eff")
                                                                .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                .initialUses(1)
                                                                .usableSteps(net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE)
                                                                .maneuverGrant(net.vekn.vtes.effects.ManeuverGrant
                                                                                .builder("maneuver")
                                                                                .direction(net.vekn.vtes.enums.CombatRangeDirection.EITHER)
                                                                                .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && subject.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(
                                                                                                                                                c))
                                                                                                .orElse(false)
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE
                                                                                                                && c.isCombatant(
                                                                                                                                subject.id()))
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                && !provider.isUsedInCombat("102314"))
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        card.markUsedInCombat("102314");
                                                        int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                                                        - 1;
                                                        if (remaining <= 0) {
                                                                card.set(Attributes.COUNTERS, 0);
                                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                        } else {
                                                                card.set(Attributes.COUNTERS, remaining);
                                                        }
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102314:press")
                                                .name("Dance of the Dead: Burn 1 Counter for 1 Press")
                                                .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                .builder("102314:press_eff")
                                                                .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                .initialUses(1)
                                                                .usableSteps(net.vekn.vtes.enums.CombatStep.PRESS)
                                                                .pressGrant(net.vekn.vtes.effects.PressGrant
                                                                                .builder("press")
                                                                                .direction(net.vekn.vtes.enums.PressDirection.EITHER)
                                                                                .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                .build())
                                                                .build())
                                                .assignable(isMinion())
                                                .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && subject.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(
                                                                                                                                                c))
                                                                                                .orElse(false)
                                                                                && game.view().currentCombat()
                                                                                                .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.PRESS
                                                                                                                && c.isCombatant(
                                                                                                                                subject.id()))
                                                                                                .isPresent()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                && !provider.isUsedInCombat("102314"))
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        card.markUsedInCombat("102314");
                                                        int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                                                        - 1;
                                                        if (remaining <= 0) {
                                                                card.set(Attributes.COUNTERS, 0);
                                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                        } else {
                                                                card.set(Attributes.COUNTERS, remaining);
                                                        }
                                                }))));

                add(cards, CardBuilder.create("100494")
                                .name("Dark Mirror of the Mind")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMinCapacity(8)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100509")
                                .name("Death Pact")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100512")
                                .name("Decompose")
                                .type("Action")
                                .disciplines("thn")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100514")
                                .name("Deep Cover Agent")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100515")
                                .name("Deep Song")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveDeepSongSuperiorAction))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100517")
                                .name("Defender of the Haven")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100527")
                                .name("Derange")
                                .type("Action")
                                .clan("Malkavian / Malkavian antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyClan("Malkavian", "Malkavian antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100528")
                                .name("Descent into Darkness")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100530")
                                .name("Despiral")
                                .type("Action")
                                .clan("Ishtarri")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ishtarri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100531")
                                .name("Destructive Secrets")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100552")
                                .name("Disciple of Lazarus")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100556")
                                .name("Dismemberment of Osiris")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100559")
                                .name("Distant Friend")
                                .type("Action")
                                .disciplines("dom pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("dom", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("dom", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100560")
                                .name("Distraction")
                                .type("Action")
                                .disciplines("cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100561")
                                .name("Dive Bomb")
                                .type("Action")
                                .disciplines("fli")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isMinion(), hasDiscipline("fli")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100562")
                                .name("Dive into Madness")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static void registerPart4(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100566")
                                .name("Divine Sign")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100573")
                                .name("Dominate Kine")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                }))
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        action.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(loc -> action
                                                                                                        .actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferPermanentControl(
                                                                                                                                        game,
                                                                                                                                        loc,
                                                                                                                                        player)));
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.stealLocationTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(2),
                                                                (game, subject) -> game != null && subject != null
                                                                                && existsViewMatching(allOf(
                                                                                                isLocationPermanent(),
                                                                                                (g, v) -> !subject
                                                                                                                .controllerId()
                                                                                                                .equals(v.controllerId())))
                                                                                                .test(game, subject)))));

                add(cards, CardBuilder.create("100587")
                                .name("Dream World")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100589")
                                .name("Drink the Blood of Ahriman")
                                .type("Action")
                                .clan("Lasombra")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100592")
                                .name("Dual Form")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100603")
                                .name("Earth-Feeder")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100611")
                                .name("Ecstatic Agony")
                                .type("Action")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100614")
                                .name("Edge Vitiation")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100615")
                                .name("Edged Illusion")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100635")
                                .name("Emergency Powers")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100637")
                                .name("Emergency Rations")
                                .type("Action")
                                .clan("Nagaraja")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nagaraja")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100640")
                                .name("Enchant Kindred")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100642")
                                .name("Enforcer")
                                .type("Action")
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Osebo")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100643")
                                .name("Engling Fury")
                                .type("Action")
                                .disciplines("spi for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100647")
                                .name("Enrage")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102320")
                                .name("Enthrall")
                                .type("Action")
                                .disciplines("obf pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyDiscipline("obf", "pre"),
                                                                hasPath("Cathari")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnySuperiorDiscipline("obf", "pre"),
                                                                hasPath("Cathari")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100650")
                                .name("Enticement")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100652")
                                .name("Entrancement")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(ally -> action.actingPlayer()
                                                                                                .ifPresent(player -> StandardGameActions
                                                                                                                .transferAllyControl(
                                                                                                                                game,
                                                                                                                                ally,
                                                                                                                                player)))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.stealAllyTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasOtherPlayerAlly()))));

                add(cards, CardBuilder.create("100653")
                                .name("Entrenching")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100655")
                                .name("Epiphany")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), not(hasTrait("advanced"))))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100658")
                                .name("Erosion")
                                .type("Action")
                                .disciplines("qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100660")
                                .name("Esbat")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100663")
                                .name("Esprit de Corps")
                                .type("Action")
                                .disciplines("pot pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("pot", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pot", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100666")
                                .name("Eternal Vigilance")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100669")
                                .name("Ex Nihilo")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100673")
                                .name("Exile")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100701")
                                .name("Fantasy World")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100703")
                                .name("Far Mastery")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed((game, action) -> StandardGameActions
                                                                                .isTargetControlledByOtherPlayer(
                                                                                                game, action,
                                                                                                Attributes.TARGET_CARD))
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_CARD)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(retainer -> action
                                                                                                .actingMinion()
                                                                                                .ifPresent(actor -> action
                                                                                                                .actingPlayer()
                                                                                                                .ifPresent(player -> StandardGameActions
                                                                                                                                .transferRetainerControl(
                                                                                                                                                game,
                                                                                                                                                retainer,
                                                                                                                                                actor,
                                                                                                                                                player))))))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.stealRetainerTargetValidator())
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                StandardGameActions.hasRetainerOnAnotherVampire())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(ally -> action.actingPlayer()
                                                                                                .ifPresent(player -> StandardGameActions
                                                                                                                .transferAllyControl(
                                                                                                                                game,
                                                                                                                                ally,
                                                                                                                                player)))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.stealAllyTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                StandardGameActions.hasOtherPlayerAlly()))));

                add(cards, CardBuilder.create("100708")
                                .name("Fatuus Mastery")
                                .type("Action")
                                .disciplines("chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102248")
                                .name("Feast of the Soul's Secrets")
                                .type("Action")
                                .clan("Salubri")
                                .disciplines("dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("dom"),
                                                                hasClan("Salubri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        resolveBleedAction(game, action);
                                                                        if (action.optionalInteger(
                                                                                        Attributes.RESOLVED_BLEED_AMOUNT,
                                                                                        0) >= 1) {
                                                                                action.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .flatMap(id -> game
                                                                                                                .views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(v -> gainBlood(
                                                                                                                v, 2));
                                                                        }
                                                                }))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                .candidates(av -> {
                                                                        View actor = av.subject().orElse(null);
                                                                        if (actor == null) {
                                                                                return List.of();
                                                                        }
                                                                        int actorCap = actor.integerValue(
                                                                                        Attributes.CAPACITY, 0).value();
                                                                        UUID ctrlId = av.controllerId();
                                                                        return av.game().views()
                                                                                        .filter(v -> ctrlId.equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        av.game(),
                                                                                                                        v)
                                                                                                        && (v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                                        || v.optionalEnum(
                                                                                                                                        Attributes.REGION,
                                                                                                                                        Region.class,
                                                                                                                                        null) == Region.TORPOR
                                                                                                                        || v.optionalEnum(
                                                                                                                                        Attributes.REGION,
                                                                                                                                        Region.class,
                                                                                                                                        null) == Region.UNCONTROLLED)
                                                                                                        && v.integerValue(
                                                                                                                        Attributes.CAPACITY,
                                                                                                                        0)
                                                                                                                        .value() < actorCap)
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .selections(0, 1)
                                                                .build())
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("dom"),
                                                                hasClan("Salubri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100712")
                                .name("Fee Stake: Boston")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100713")
                                .name("Fee Stake: Corte")
                                .type("Action")
                                .unique()
                                .attributeEffect(Attributes.TITLE, Title.BARON)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveAttachFeeStakeAction))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(
                                                StandardGameActions.feeStakeBurnPoliticalAction("100713", "Corte")));

                add(cards, CardBuilder.create("100714")
                                .name("Fee Stake: Los Angeles")
                                .type("Action")
                                .unique()
                                .attributeEffect(Attributes.TITLE, Title.BARON)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveAttachFeeStakeAction))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(StandardGameActions.feeStakeBurnPoliticalAction("100714",
                                                "Los Angeles")));

                add(cards, CardBuilder.create("100715")
                                .name("Fee Stake: New York")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100716")
                                .name("Fee Stake: Perth")
                                .type("Action")
                                .unique()
                                .attributeEffect(Attributes.TITLE, Title.BARON)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveAttachFeeStakeAction))
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(
                                                StandardGameActions.feeStakeBurnPoliticalAction("100716", "Perth")));

                add(cards, CardBuilder.create("100717")
                                .name("Fee Stake: Seattle")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100718")
                                .name("Feline Saboteur")
                                .type("Action")
                                .disciplines("ani obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("ani", "obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100725")
                                .name("Field Training")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100726")
                                .name("Fiendish Tongue")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        int dealt = resolveBleedAction(game, action);
                                                                        if (dealt > 0) {
                                                                                action.actingMinion()
                                                                                                .filter(v -> hasClan(
                                                                                                                "Tzimisce")
                                                                                                                .test(game, v))
                                                                                                .ifPresent(v -> v.set(
                                                                                                                Attributes.FIENDISH_TONGUE_UNLOCK_READY,
                                                                                                                true));
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100727")
                                .name("Fifth Tradition: Hospitality")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> StandardGameActions
                                                                                                .gainBloodCapped(target,
                                                                                                                4))))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.otherVampireInPlayTargetValidator())
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                StandardGameActions.hasOtherVampireInPlay()))));
        }

        private static void registerPart5(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100733")
                                .name("Fire Dance")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100735")
                                .name("Fire on the Mountain")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100746")
                                .name("Fleecing the Gaje")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100752")
                                .name("Flurry of Action")
                                .type("Action")
                                .disciplines("cel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100759")
                                .name("Force of Will")
                                .type("Action")
                                .disciplines("for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReady(), isLocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReady(), isLocked(),
                                                                canPayBlood(1)))));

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
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100770")
                                .name("Form of Corruption")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100780")
                                .name("Founders of the Ebony Kingdom")
                                .type("Action")
                                .clan("Guruhi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Guruhi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100795")
                                .name("Frozen Object")
                                .type("Action")
                                .disciplines("tem ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100801")
                                .name("Games of Instinct")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100812")
                                .name("Gather")
                                .type("Action")
                                .clan("Gangrel")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100813")
                                .name("Gear Up")
                                .type("Action")
                                .disciplines("nec pre vic")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vic"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100816")
                                .name("Ghost-Eater")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100827")
                                .name("Gift of Proteus")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100840")
                                .name("Go Anarch")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100841")
                                .name("Goblinism")
                                .type("Action")
                                .disciplines("myt pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        addBloodToUncontrolledTarget(action, 3);
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100846")
                                .name("Gramle")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("100851")
                                .name("Grasp the Ghostly")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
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
                                                .assignable(allOf(isVampire(), hasDiscipline("dai")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100856")
                                .name("Gremlins")
                                .type("Action")
                                .disciplines("myt dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100864")
                                .name("Guard Duty")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100885")
                                .name("Haqim's Law: Leadership")
                                .type("Action")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100886")
                                .name("Harass")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100888")
                                .name("Harmony")
                                .type("Action")
                                .clan("Daughter of Cacophony")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Daughter of Cacophony")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100889")
                                .name("Harvest Rites")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100892")
                                .name("Hatchling")
                                .type("Action")
                                .clan("Gargoyle")
                                .capacity(1)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gargoyle"), isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100893")
                                .name("Haunt")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100896")
                                .name("Haven Hunting")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100901")
                                .name("Healing Touch")
                                .type("Action")
                                .disciplines("obe cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100902")
                                .name("Heart of Darkness")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(2),
                                                                notHasAttachedCard("100904")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 2, 0, 0,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(2),
                                                                notHasAttachedCard("100904")))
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
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3),
                                                                (g, s) -> !StandardGameActions.hasAttachedCard(s,
                                                                                "100913"))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(3)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveAttachHeroicMight(game, action,
                                                                                                true)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3),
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
                                                .usable(allOf(isReady(),
                                                                (g, s) -> g != null && s != null && g.view()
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
                                                                                .orElse(false)))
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
                                                .usable(allOf(isReady(),
                                                                (g, s) -> g != null && s != null && g.view()
                                                                                .currentCombat()
                                                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                                                && c.isCombatant(
                                                                                                                s.id()))
                                                                                .isPresent()))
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
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100931")
                                .name("Hive Mind")
                                .type("Action")
                                .disciplines("san")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100937")
                                .name("Horseshoes")
                                .type("Action")
                                .disciplines("pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100941")
                                .name("Hourglass of the Mind")
                                .type("Action")
                                .disciplines("tem pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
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
                                                .assignable(allOf(isVampire(), hasAllDisciplines("cel", "tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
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
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("aus"),
                                                                hasClan("Salubri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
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
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("aus"),
                                                                hasClan("Salubri")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100952")
                                .name("Illegalism")
                                .type("Action")
                                .disciplines("cel chi pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "chi"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("chi", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "chi", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100955")
                                .name("Illusory Resources")
                                .type("Action")
                                .disciplines("chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100961")
                                .name("Imperial Decree")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100988")
                                .name("Inquisition")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100990")
                                .name("Inside Dirt")
                                .type("Action")
                                .clan("Nosferatu antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101016")
                                .name("Jack of Both Sides")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101021")
                                .name("Jar the Soul")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101028")
                                .name("Judgment: Camarilla Segregation")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101029")
                                .name("Judgment: Death to the Brujah!")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101034")
                                .name("Kaymakli Barrier")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101041")
                                .name("Keystone Kine")
                                .type("Action")
                                .disciplines("cel nec obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "nec"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("nec", "obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "nec", "obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101043")
                                .name("Khabar: Glory")
                                .type("Action")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101045")
                                .name("Khabar: Loyalty")
                                .type("Action")
                                .clan("Banu Haqim")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101046")
                                .name("Khazar's Diary (Endless Night)")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101050")
                                .name("Kindred Intelligence")
                                .type("Action")
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101061")
                                .name("Kiss of Lachesis")
                                .type("Action")
                                .disciplines("tem ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101085")
                                .name("Legacy")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTrait("advanced")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101090")
                                .name("Legend of the Leopard")
                                .type("Action")
                                .clan("Osebo")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Osebo")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101092")
                                .name("Legion")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMinCapacity(8)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101101")
                                .name("Liberty Club Intrigue")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101105")
                                .name("Lifeless Tongues")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("cel"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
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
                                                .assignable(allOf(isVampire(), hasDiscipline("pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101113")
                                .name("Little Mountain Cemetery")
                                .type("Action")
                                .clan("Samedi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Samedi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101118")
                                .name("Lock")
                                .type("Action")
                                .disciplines("def")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isImbued(), hasDiscipline("def")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101119")
                                .name("Loki's Gift")
                                .type("Action")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101123")
                                .name("Lord of Serenity")
                                .type("Action")
                                .disciplines("obe for")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101124")
                                .name("Loss")
                                .type("Action")
                                .disciplines("qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101132")
                                .name("Lunatic Eruption")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101134")
                                .name("Lure of the Serpent")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101138")
                                .name("Madman's Quill")
                                .type("Action")
                                .disciplines("aus dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                subject)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardCardsActions::validateMagicOfTheSmithTarget))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(3)
                                                                .directed(false)
                                                                .resolveAction(StandardCardsActions::resolveMagicOfTheSmith))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                subject)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardCardsActions::validateMagicOfTheSmithTarget)));

                add(cards, CardBuilder.create("101147")
                                .name("Make the Misere")
                                .type("Action")
                                .disciplines("cel obf pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("obf", "pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("cel", "obf", "pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101161")
                                .name("Mantle of the Bestial Majesty")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101166")
                                .name("Mark of Damnation")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));
        }

        private static void registerPart7(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101170")
                                .name("Marked Territory")
                                .type("Action")
                                .clan("Gangrel antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101173")
                                .name("Martial Ritus")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101176")
                                .name("Masai Blood Milk")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101180")
                                .name("Masochism")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101185")
                                .name("Mass Reality")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101200")
                                .name("Memory's Fading Glimpse")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101205")
                                .name("Mesmerize")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101206")
                                .name("Mesu Bedshet")
                                .type("Action")
                                .clan("Ministry")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                existsViewMatching(allOf(isReady(), isVampire(),
                                                                                isUnlocked()))))));

                add(cards, CardBuilder.create("101212")
                                .name("Mind of a Child")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101213")
                                .name("Mind of a Killer")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101220")
                                .name("Minor Curse")
                                .type("Action")
                                .disciplines("mal")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mal")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101241")
                                .name("Monomancy")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101247")
                                .name("Movement of the Slow Body")
                                .type("Action")
                                .disciplines("pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isLocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isLocked()))));

                add(cards, CardBuilder.create("101248")
                                .name("Mozambique Allure")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                anyOf(hasSect(Sect.LAIBON), isNonTitled())))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101255")
                                .name("Muricia's Call")
                                .type("Action")
                                .disciplines("ani spi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("ani", "spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101257")
                                .name("Muse of Flame")
                                .type("Action")
                                .disciplines("ven")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isImbued(), hasDiscipline("ven")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101258")
                                .name("Mustajib")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101280")
                                .name("New Management")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101281")
                                .name("New Moon Sigil")
                                .type("Action")
                                .disciplines("spi")
                                .bloodCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101283")
                                .name("Night Moves")
                                .type("Action")
                                .disciplines("obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101284")
                                .name("Nightmare Curse")
                                .type("Action")
                                .disciplines("aus chi")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101291")
                                .name("No Secrets From the Magaji")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.MAGAJI)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101296")
                                .name("Nose of the Hound")
                                .type("Action")
                                .disciplines("spi aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101297")
                                .name("Nosferatu Bestial")
                                .type("Action")
                                .clan("Nosferatu")
                                .capacity(2)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101301")
                                .name("Nosferatu Performance Art")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101315")
                                .name("Of Noble Blood")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101316")
                                .name("Off Kilter")
                                .type("Action")
                                .clan("Samedi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Samedi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101324")
                                .name("Open War")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.BARON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101327")
                                .name("Oppugnant Night")
                                .type("Action")
                                .clan("Blood Brother")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Blood Brother")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101348")
                                .name("Panacea")
                                .type("Action")
                                .disciplines("obe aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101349")
                                .name("Pandora's Whisper")
                                .type("Action")
                                .disciplines("myt nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101356")
                                .name("Passion")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101357")
                                .name("Patagia: Flaps Allowing Limited Flight")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101375")
                                .name("Patronage")
                                .type("Action")
                                .clan("Toreador antitribu")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Toreador antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101376")
                                .name("Patshiv")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ravnos")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101392")
                                .name("Persistent Echo")
                                .type("Action")
                                .disciplines("mel aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101396")
                                .name("Petra Resonance")
                                .type("Action")
                                .clan("Malkavian")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Malkavian")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"), hasClan("Ravnos")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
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
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasSuperiorDiscipline("pre"),
                                                                hasClan("Ravnos")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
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
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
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
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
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
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101418")
                                .name("Political Struggle")
                                .type("Action")
                                .clan("Lasombra")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Lasombra")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101423")
                                .name("Possession")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101425")
                                .name("Potio Martyrium")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101446")
                                .name("Praetorian Backer")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101474")
                                .name("Precision")
                                .type("Action")
                                .disciplines("cel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101476")
                                .name("Precognizant Mobility")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101481")
                                .name("Pressing Flesh")
                                .type("Action")
                                .disciplines("thn")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101483")))));

                add(cards, CardBuilder.create("101486")
                                .name("Principia Discordia")
                                .type("Action")
                                .disciplines("aus qui ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101488")
                                .name("Priority Shift")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101489")
                                .name("Prison of the Mind")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolvePropagandaSuperiorAction))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101509")
                                .name("Psychic Projection")
                                .type("Action")
                                .disciplines("aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101510")
                                .name("Psychic Veil")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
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
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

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
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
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
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(3)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 3, 0, 0,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(3),
                                                                notHasAttachedCard("101517")))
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
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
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
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2),
                                                                hasYoungerReadyVampire())))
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
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101526")
                                .name("Putrescent Servitude")
                                .type("Action")
                                .disciplines("thn")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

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
                                                                isVampire(),
                                                                hasAnyDiscipline("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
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
                                                                isVampire(),
                                                                hasAnySuperiorDiscipline("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasAllyInAnyAshHeap()))));

                add(cards, CardBuilder.create("101539")
                                .name("Rampage")
                                .type("Action")
                                .disciplines("pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101543")
                                .name("Rapid Healing")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isUnlocked()))));

                add(cards, CardBuilder.create("101546")
                                .name("Rastacourere")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101549")
                                .name("Rave")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101554")
                                .name("Raw Recruit")
                                .type("Action")
                                .clan("Gargoyle")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gargoyle"), hasTrait("slave")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101555")
                                .name("Rayzeel's Song")
                                .type("Action")
                                .disciplines("val ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101560")
                                .name("Reality")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101568")
                                .name("Recruiting Party")
                                .type("Action")
                                .clan("Ventrue antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ventrue antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101570")
                                .name("Recruitment Exercise")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101571")
                                .name("Recure of the Homeland")
                                .type("Action")
                                .clan("Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor()))));

                add(cards, CardBuilder.create("101574")
                                .name("Red List")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101579")
                                .name("Redistribution")
                                .type("Action")
                                .disciplines("san")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101582")
                                .name("Reformation")
                                .type("Action")
                                .disciplines("chi dom ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101585")
                                .name("Regeneration")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isUnlocked()))));
        }

        private static void registerPart9(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101589")
                                .name("Reindoctrination")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101593")
                                .name("Release of the Shackled Soul")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101603")
                                .name("Renewed Vigor")
                                .type("Action")
                                .disciplines("obe for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101604")
                                .name("Repair the Undead Flesh")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101609")
                                .name("Resilient Mind")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101613")
                                .name("Restoration")
                                .type("Action")
                                .disciplines("for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .ifPresent(m -> StandardGameActions
                                                                                                .gainBloodCapped(m,
                                                                                                                2))))
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.actingMinion()
                                                                                .ifPresent(m -> StandardGameActions
                                                                                                .gainBloodCapped(m,
                                                                                                                3))))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101615")
                                .name("Restructure")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101616")
                                .name("Resume the Coil")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isInTorpor(), isUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101617")
                                .name("Resurrection")
                                .type("Action")
                                .disciplines("obe val")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101618")
                                .name("Retain the Quick Blood")
                                .type("Action")
                                .disciplines("cel qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("cel", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101621")
                                .name("Reunion Kamut")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101624")
                                .name("Revelation of Ecstasy")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101625")
                                .name("Revelation of the Sire")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile(), hasNotClan("Caitiff")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101627")
                                .name("Revelations")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        PlayerView prey = action.actingPlayer()
                                                                                        .map(PlayerView::prey)
                                                                                        .filter(p -> !p.isOusted())
                                                                                        .orElse(null);
                                                                        if (prey == null) {
                                                                                return;
                                                                        }
                                                                        action.optionalId(Attributes.TARGET_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.HAND)
                                                                                        .filter(v -> prey.id().equals(v
                                                                                                        .controllerId()))
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.ASH_HEAP);
                                                                                                prey.reconcile();
                                                                                                game.reconcile();
                                                                                        });
                                                                }))
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> {
                                                                        if (subject == null) {
                                                                                return false;
                                                                        }
                                                                        PlayerView prey = game.view()
                                                                                        .player(subject.controllerId())
                                                                                        .prey();
                                                                        return prey != null && !prey.isOusted()
                                                                                        && !prey.hand().isEmpty();
                                                                }))
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                PlayerView prey = actionView.game().view()
                                                                                .player(actionView.controllerId())
                                                                                .prey();
                                                                if (prey == null || prey.isOusted()) {
                                                                        return false;
                                                                }
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.HAND
                                                                                                && prey.id().equals(v
                                                                                                                .controllerId()))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                }))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> {
                                                                        PlayerView prey = action.actingPlayer()
                                                                                        .map(PlayerView::prey)
                                                                                        .filter(p -> !p.isOusted())
                                                                                        .orElse(null);
                                                                        View card = action.optionalId(
                                                                                        Attributes.SOURCE_CARD)
                                                                                        .flatMap(id -> game.views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .orElse(null);
                                                                        if (prey != null && card != null) {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                prey.attachView(card);
                                                                                game.reconcile();
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .providedGameAction(GameActionDefinitionBuilder.create("101627:burn")
                                                .name("Revelations: Burn Card")
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action
                                                                                .optionalId(Attributes.SOURCE_CARD)
                                                                                .or(() -> action.optionalId(
                                                                                                Attributes.TARGET_CARD))
                                                                                .flatMap(id -> game.views().filter(
                                                                                                v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(card -> {
                                                                                        StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card);
                                                                                        game.reconcile();
                                                                                })))
                                                .assignable(isMinion())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && isReadyAndUnlocked().test(game, subject))));

                add(cards, CardBuilder.create("101632")
                                .name("Rewilding")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveRewildingAction))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                StandardGameActions.stealLocationTargetValidator())
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                && existsViewMatching(allOf(
                                                                                                isLocationPermanent(),
                                                                                                (g, v) -> !subject
                                                                                                                .controllerId()
                                                                                                                .equals(v.controllerId())))
                                                                                                .test(game, subject)))));

                add(cards, CardBuilder.create("101634")
                                .name("Riddle Phantastique")
                                .type("Action")
                                .clan("Kiasyd")
                                .bloodCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Kiasyd")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101638")
                                .name("Rise of the Fallen")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isMinion(), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101641")
                                .name("Ritual Challenge")
                                .type("Action")
                                .clan("Gangrel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101652")
                                .name("Root of Vitality")
                                .type("Action")
                                .disciplines("vic")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101657")
                                .name("Rubicon")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isTitled()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101661")
                                .name("Rumble")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101664")
                                .name("Rutor's Hand")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Rutor's Hand [tha]")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveRutorsHand(
                                                                                                game, action, false)))
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101664")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .name("Rutor's Hand [THA]")
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveRutorsHand(
                                                                                                game, action, true)))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                "101664")))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("101664:unlock")
                                                .name("Rutor's Hand: Lock to Unlock Vampire")
                                                .use()
                                                .assignable(isVampire())
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                && subject != null
                                                                && subject.id().equals(
                                                                                provider.attachedToId().orElse(null))
                                                                && isReady().test(game, subject)
                                                                && isLocked().test(game, subject)
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.MINION_PHASE_ACTION
                                                                && subject.controllerId()
                                                                                .equals(game.view().activePlayerId()))
                                                .evaluate((game, av) -> {
                                                        av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                        av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                                        game.reconcile();
                                                })));

                add(cards, CardBuilder.create("101672")
                                .name("Sacrificial Lamb")
                                .type("Action")
                                .disciplines("obf")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101680")
                                .name("Sanguine Instruction")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101688")
                                .name("Scarlet Lore")
                                .type("Action")
                                .disciplines("myt nec")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101690")
                                .name("SchreckNET")
                                .type("Action")
                                .clan("Nosferatu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101698")
                                .name("Scouting Mission")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("101700")
                                .name("Scrounging")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101713")
                                .name("Seeds of Corruption")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(2)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101716")
                                .name("Sense Death")
                                .type("Action")
                                .disciplines("val ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101720")
                                .name("Sense Vitality")
                                .type("Action")
                                .disciplines("val for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("for")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101721")
                                .name("Sensory Deprivation")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101722")
                                .name("Sensory Overload")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101731")
                                .name("Set's Curse")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101746")
                                .name("Shadow Twin")
                                .type("Action")
                                .disciplines("obt")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101739")
                                .name("Shadow of Taint")
                                .type("Action")
                                .disciplines("val dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101740")
                                .name("Shadow of the Beast")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101747")
                                .name("Shadowed Eyes")
                                .type("Action")
                                .disciplines("aus obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101755")
                                .name("Shared Nightmare")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(3)))));

                add(cards, CardBuilder.create("101757")
                                .name("Shatter the Gate")
                                .type("Action")
                                .clan("Baali")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasClan("Baali"),
                                                                isInfernal(),
                                                                hasMinCapacity(9)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static void registerPart10(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101759")
                                .name("Shattering")
                                .type("Action")
                                .disciplines("chi dem pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101761")
                                .name("Shattering Crescendo")
                                .type("Action")
                                .disciplines("mel pro")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101762")
                                .name("Sheepdog")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101763")
                                .name("Shell Break")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101765")
                                .name("Shepherd's Innocence")
                                .type("Action")
                                .disciplines("ani")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101772")
                                .name("Show of Force")
                                .type("Action")
                                .disciplines("pot pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true))
                                                .assignable(allOf(isVampire(), hasAllDisciplines("pot", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true))
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pot", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102295")
                                .name("Shroud of Decay")
                                .type("Action")
                                .disciplines("obl")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveShroudOfDecayInferior))
                                                .assignable(allOf(isVampire(), hasDiscipline("obl")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveShroudOfDecaySuperior))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreySevenAshHeapCards()))));

                add(cards, CardBuilder.create("101777")
                                .name("Sibyl's Tongue")
                                .type("Action")
                                .clan("Malkavian antitribu")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101784")
                                .name("Siphon")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101787")
                                .name("Sires Command, Childer Inherit")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101788")
                                .name("Sixth Tradition: Destruction")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101789")
                                .name("Skaald")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasClan("Gangrel"),
                                                                isNonTitled(),
                                                                hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101796")
                                .name("Skullduggery")
                                .type("Action")
                                .disciplines("obf pre pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101801")
                                .name("Slaughtering the Herd")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(2)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveBleedAction))
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.targetMinion()
                                                                                                .ifPresent(target -> {
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        card.set(Attributes.ACTING_MINION,
                                                                                                                        action.actingMinionId());
                                                                                                        target.attachView(
                                                                                                                        card);
                                                                                                        game.reconcile();
                                                                                                }))))
                                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                .regions(Region.READY, Region.TORPOR)
                                                                .candidates(av -> {
                                                                        PlayerView actorPlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        UUID predId = actorPlayer.predatorId();
                                                                        if (predId == null) {
                                                                                return List.of();
                                                                        }
                                                                        return av.game().views()
                                                                                        .filter(v -> predId.equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> anyOf(isReady(),
                                                                                                        inRegion(Region.TORPOR))
                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList();
                                                                })
                                                                .build())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                canPayBlood(2),
                                                                (game, subject) -> {
                                                                        if (game == null || subject == null) {
                                                                                return false;
                                                                        }
                                                                        UUID predId = game.view()
                                                                                        .player(subject.controllerId())
                                                                                        .predatorId();
                                                                        return predId != null && game.views().anyMatch(
                                                                                        v -> predId.equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        v)
                                                                                                        && anyOf(isReady(),
                                                                                                                        inRegion(Region.TORPOR))
                                                                                                                        .test(game, v));
                                                                }))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("101801:burn_self")
                                                .name("Slaughtering the Herd: Burn 4 Blood to Burn")
                                                .use()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReady(),
                                                                canPayBlood(4)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                .map(subject.id()::equals)
                                                                                .orElse(false))
                                                .evaluate((game, av) -> av.subject().ifPresent(vampire -> {
                                                        StandardGameActions.payBlood(vampire, 4);
                                                        av.provider().ifPresent(card -> {
                                                                vampire.detachView(card);
                                                                card.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                        });
                                                        game.view().appendActionLogDetail(
                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                        .orElse(null),
                                                                        "burned 4 blood to burn Slaughtering the Herd");
                                                })))
                                .trigger(TriggerDefinitionBuilder.create("101801:burn_on_caster_leave_ready")
                                                .name("Slaughtering the Herd: Burn When Acting Vampire Leaves Ready")
                                                .onMinionLeaveReady()
                                                .subjectScope(TriggerSubjectScope.SELF)
                                                .matchSubject(false)
                                                .optional(false)
                                                .effect((game, trigger, context) -> trigger.source(game)
                                                                .ifPresent(card -> {
                                                                        if (!card.isInPlay()) {
                                                                                return;
                                                                        }
                                                                        UUID leftId = context.subjectId();
                                                                        if (leftId != null
                                                                                        && card.optionalId(
                                                                                                        Attributes.ACTING_MINION)
                                                                                                        .map(leftId::equals)
                                                                                                        .orElse(false)) {
                                                                                card.optionalId(Attributes.ATTACHED_TO)
                                                                                                .filter(game::hasView)
                                                                                                .ifPresent(hostId -> game
                                                                                                                .getView(hostId)
                                                                                                                .detachView(card));
                                                                                card.burn(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        }
                                                                }))));

                add(cards, CardBuilder.create("101803")
                                .name("Sleep of Reason")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101806")
                                .name("Sleight of Hand")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101809")
                                .name("Smash and Grab")
                                .type("Action")
                                .disciplines("ani dem pot")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pot"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101819")
                                .name("Social Charm")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        if (resolveBleedAction(game, action) >= 1) {
                                                                                gainActingPlayerPool(action, 1);
                                                                        }
                                                                }))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101826")
                                .name("Song of Pan")
                                .type("Action")
                                .clan("Kiasyd")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Kiasyd")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("101828")
                                .name("Songs of the Distant Vitae")
                                .type("Action")
                                .disciplines("qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101830")
                                .name("Soul Decoration")
                                .type("Action")
                                .disciplines("obf vic")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("obf", "vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("obf", "vic")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101831")
                                .name("Soul Feasting")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101834")
                                .name("Soul Painting")
                                .type("Action")
                                .disciplines("aus pre")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101835")
                                .name("Soul Scan")
                                .type("Action")
                                .disciplines("aus")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101833")
                                .name("Soul of the Earth")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101838")
                                .name("Sowing Dissension")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101844")
                                .name("Speed of Thought")
                                .type("Action")
                                .disciplines("cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101845")
                                .name("Spell of Life")
                                .type("Action")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101848")
                                .name("Spirit Marionette")
                                .type("Action")
                                .disciplines("obe dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102297")
                                .name("Split the Veil")
                                .type("Action")
                                .clan("Hecata")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        card.set(Attributes.COUNTERS,
                                                                                                        2);
                                                                                        game.reconcile();
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "entered play with 2 counters");
                                                                                })))
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102297:burn_counter")
                                                .name("Split the Veil: Burn 1 Counter")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject instanceof PlayerView player
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && player.id().equals(provider.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                && !player.isUsedInRound("102297:2"))
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                        PlayerView player = av.controller().as(PlayerView.class);
                                                        card.markUsedThisTurn();
                                                        if (!player.isUsedInRound("102297:1")) {
                                                                player.markUsedInRound("102297:1");
                                                        } else {
                                                                player.markUsedInRound("102297:2");
                                                        }
                                                        int remaining = Math.max(0,
                                                                        card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                        - 1);
                                                        card.set(Attributes.COUNTERS, remaining);
                                                        if (remaining == 0) {
                                                                card.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                                boolean hasTarget = player.ashHeap().stream()
                                                                                .anyMatch(v -> v.optionalCard()
                                                                                                .map(c -> c.isAlly()
                                                                                                                && StandardGameActions
                                                                                                                                .isWraithOrZombieCard(
                                                                                                                                                c))
                                                                                                .orElse(false));
                                                                if (hasTarget) {
                                                                        StandardGameActions.openFollowUpPrompt(
                                                                                        game,
                                                                                        StandardGameActions.SPLIT_THE_VEIL_RESURRECT,
                                                                                        player.id(),
                                                                                        player.id(),
                                                                                        null);
                                                                }
                                                        }
                                                }))));

                add(cards, CardBuilder.create("101865")
                                .name("Steal the Mind")
                                .type("Action")
                                .disciplines("myt dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101866")
                                .name("Stealing Years")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101895")
                                .name("Sudario Refraction")
                                .type("Action")
                                .clan("Giovanni")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Giovanni")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101897")
                                .name("Summon History")
                                .type("Action")
                                .disciplines("tem")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101898")
                                .name("Summon Soul")
                                .type("Action")
                                .disciplines("nec")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101900")
                                .name("Summon the Abyss")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101901")
                                .name("Summon the Serpent")
                                .type("Action")
                                .clan("Ministry")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ministry")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101903")
                                .name("Sunrise Service")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101911")
                                .name("Suspension of Disbelief")
                                .type("Action")
                                .disciplines("chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101946")
                                .name("Tattoo Signal")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static void registerPart11(Map<String, Card> cards) {
                add(cards, CardBuilder.create("101947")
                                .name("Taunt the Caged Beast")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101954")
                                .name("Temptation")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101964")
                                .name("Thanks for the Donation")
                                .type("Action")
                                .disciplines("dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100030")
                                .name("The Ailing Spirit")
                                .type("Action")
                                .disciplines("obe dom")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100147")
                                .name("The Becoming")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100278")
                                .name("The Call")
                                .type("Action")
                                .disciplines("aus dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("100633")
                                .name("The Embrace")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("100665")
                                .name("The Eternal Mask")
                                .type("Action")
                                .disciplines("ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("100786")
                                .name("The Framing")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("102290")
                                .name("The Gate of Acheron")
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
                                                .assignable(allOf(isVampire(), hasClan("Hecata")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:unlock_counter")
                                                .name("The Gate of Acheron: Add 1 Counter")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && activePlayer.id().equals(provider.controllerId()))
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        card.markUsedThisTurn();
                                                                        card.set(Attributes.COUNTERS,
                                                                                        card.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0) + 1);
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:resolve_unlock")
                                                .name("The Gate of Acheron: Remove Ash Heap Cards / Burn Pool")
                                                .use()
                                                .mandatory()
                                                .assignable(isPlayer())
                                                .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                .currentGameAction().isEmpty()))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && !provider.isUsedThisTurn()
                                                                && subject instanceof PlayerView activePlayer
                                                                && !activePlayer.isOusted()
                                                                && activePlayer.id()
                                                                                .equals(game.view().player(
                                                                                                provider.controllerId())
                                                                                                .preyId())
                                                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                .min(0)
                                                                .max(av -> {
                                                                        PlayerView activePlayer = av.game().view()
                                                                                        .player(av.controllerId());
                                                                        int counters = av.provider()
                                                                                        .map(c -> c.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))
                                                                                        .orElse(0);
                                                                        int libAshCount = (int) av.game().views()
                                                                                        .filter(v -> activePlayer.id()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.OWNER)
                                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP
                                                                                                        && v.optionalCard()
                                                                                                                        .map(c -> !c.isCrypt())
                                                                                                                        .orElse(false))
                                                                                        .count();
                                                                        return Math.min(counters, libAshCount);
                                                                })
                                                                .unit("ash heap library cards to remove")
                                                                .build())
                                                .evaluate((game, actionView) -> actionView.provider()
                                                                .ifPresent(card -> {
                                                                        PlayerView activePlayer = game.view().player(
                                                                                        actionView.controllerId());
                                                                        int counters = card.optionalInteger(
                                                                                        Attributes.COUNTERS, 0);
                                                                        if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                return;
                                                                        }
                                                                        card.markUsedThisTurn();
                                                                        int chosenRemove = actionView.optionalInteger(
                                                                                        Attributes.AMOUNT, 0);
                                                                        List<View> libraryAshHeap = new ArrayList<>(game
                                                                                        .views()
                                                                                        .filter(v -> activePlayer.id()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.OWNER)
                                                                                                                        .orElse(null))
                                                                                                        && v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.ASH_HEAP
                                                                                                        && v.optionalCard()
                                                                                                                        .map(c -> !c.isCrypt())
                                                                                                                        .orElse(false))
                                                                                        .toList());
                                                                        int actualRemove = Math.min(
                                                                                        Math.max(0, chosenRemove),
                                                                                        Math.min(counters,
                                                                                                        libraryAshHeap.size()));
                                                                        for (int i = 0; i < actualRemove; i++) {
                                                                                int idx = ThreadLocalRandom.current()
                                                                                                .nextInt(libraryAshHeap
                                                                                                                .size());
                                                                                View chosen = libraryAshHeap
                                                                                                .remove(idx);
                                                                                chosen.moveTo(Region.REMOVED);
                                                                        }
                                                                        int poolToBurn = counters - actualRemove;
                                                                        if (poolToBurn > 0) {
                                                                                StandardGameActions.payPool(game,
                                                                                                activePlayer,
                                                                                                poolToBurn);
                                                                        }
                                                                        activePlayer.reconcile();
                                                                        game.reconcile();
                                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:add_counter")
                                                .name("The Gate of Acheron: Add 1 Counter")
                                                .action(ActionDefinition.builder("102290:add_counter")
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
                                                .assignable(allOf(isVampire(), hasClan("Hecata"), hasMinCapacity(4)))
                                                .usable((game, provider, subject) -> provider != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && subject != null
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && inPhase(Phase.MINION).test(game, subject)
                                                                && isReadyAndUnlocked().test(game, subject)))
                                .providedGameAction(GameActionDefinitionBuilder.create("102290:burn")
                                                .name("The Gate of Acheron: Burn")
                                                .action(ActionDefinition.builder("102290:burn")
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

                add(cards, CardBuilder.create("100894")
                                .name("The Haunting")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101263")
                                .name("The Name Forgotten")
                                .type("Action")
                                .disciplines("tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101371")
                                .name("The Path of the Scorched Heart")
                                .type("Action")
                                .clan("True Brujah")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("True Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102232")
                                .name("The Platinum Protocol")
                                .type("Action")
                                .disciplines("obf pre pro")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(isVampire(), hasDiscipline("pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("obf", "pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("obf", "pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("pre", "pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolvePlatinumProtocolAction(game,
                                                                                                action, true)))
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAllDisciplines("obf", "pre", "pro"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101422")
                                .name("The Portrait")
                                .type("Action")
                                .clan("Toreador")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Toreador")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101620")
                                .name("The Return to Innocence")
                                .type("Action")
                                .bloodCost(4)
                                .banned()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(4)))));

                add(cards, CardBuilder.create("101863")
                                .name("The Status Perfectus")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101902")
                                .name("The Summoning")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102024")
                                .name("The Trick of the Danya")
                                .type("Action")
                                .disciplines("chi")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102181")
                                .name("The Wildebeest")
                                .type("Action")
                                .clan("Ahrimane")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102193")
                                .name("The World's a Canvas")
                                .type("Action")
                                .disciplines("dom obf vic")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dom"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("vic"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("101971")
                                .name("Thin-Blooded Seer")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile(), hasMaxCapacity(2)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101972")
                                .name("Thing")
                                .type("Action")
                                .clan("Gangrel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                uncontrolledVampireTargetValidator(
                                                                                allOf(isVampire(), hasClan("Gangrel"))))
                                                .assignable(allOf(isVampire(), hasClan("Gangrel")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                hasUncontrolledVampireMatching(allOf(isVampire(),
                                                                                hasClan("Gangrel")))))));

                add(cards, CardBuilder.create("101973")
                                .name("Third Tradition: Progeny")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.JUSTICAR, Title.PRINCE),
                                                                isNonSterile()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("101977")
                                .name("Threading the Path of Orpheus")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Harbinger of Skulls")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101981")
                                .name("Thrones Crumble")
                                .type("Action")
                                .disciplines("ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("101984")
                                .name("Tier of Souls")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveTierOfSoulsAction(game, action,
                                                                                                false)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .preyMinionWithBloodOrLifeTargetValidator())
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveTierOfSoulsAction(game, action,
                                                                                                true)))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions
                                                                                .preyMinionWithBloodOrLifeTargetValidator())
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife(),
                                                                (game, subject) -> !StandardGameActions
                                                                                .hasAttachedCard(subject, "101984"))))
                                .providedGameAction(StandardGameActions.burnInPlayCardAction("101984")));

                add(cards, CardBuilder.create("101997")
                                .name("Total Insanity")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102007")
                                .name("Trainer")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102013")
                                .name("Travelers Obey the Tenets")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.MAGAJI)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102025")
                                .name("Triole's Revenge")
                                .type("Action")
                                .clan("Brujah")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("102045")
                                .name("Truth of Blood")
                                .type("Action")
                                .disciplines("aus qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllDisciplines("aus", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "qui")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102046")
                                .name("Tumnimos")
                                .type("Action")
                                .clan("Ravnos")
                                .capacity(2)
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasClan("Ravnos"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(2)))));

                add(cards, CardBuilder.create("102306")
                                .name("Umbrous Clutch")
                                .type("Action")
                                .disciplines("obl")
                                .combatEffect(CombatEffectDefinition.builder("102306:maneuver")
                                                .duration(CombatEffectDuration.UNTIL_USED)
                                                .initialUses(1)
                                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                .direction(CombatRangeDirection.EITHER)
                                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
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
                                                .assignable(allOf(isVampire(), hasDiscipline("obl")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                "102306:maneuver")))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(isReady())
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102056")
                                .name("Unburdening the Bestial Soul")
                                .type("Action")
                                .disciplines("obe ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("ani")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102063")
                                .name("Under Siege")
                                .type("Action")
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> action.sourceCard()
                                                                                .ifPresent(card -> action.actingPlayer()
                                                                                                .ifPresent(player -> {
                                                                                                        card.set(Attributes.CONTROLLER,
                                                                                                                        player.id());
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        3);
                                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                                        player.attachView(
                                                                                                                        card);
                                                                                                        game.checkContest(
                                                                                                                        card);
                                                                                                        player.reconcile();
                                                                                                }))))
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT), isTitled()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102063:block")
                                                .name("Under Siege: Burn 1 Counter to Unlock and Block with +1 Intercept")
                                                .use()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(
                                                                isReady(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT),
                                                                hasImpulse(),
                                                                not(isActingPlayer()),
                                                                (game, subject) -> {
                                                                        if (game == null || subject == null) {
                                                                                return false;
                                                                        }
                                                                        net.vekn.vtes.views.ActionView action = game
                                                                                        .view().currentAction()
                                                                                        .orElse(null);
                                                                        if (action == null
                                                                                        || action.isUsedInAction(
                                                                                                        "102063")) {
                                                                                return false;
                                                                        }
                                                                        if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
                                                                                return action.blockingMinionId()
                                                                                                .map(subject.id()::equals)
                                                                                                .orElse(false);
                                                                        }
                                                                        UUID ctrlId = subject.controllerId();
                                                                        return !action.hasDeclinedBlocks(ctrlId)
                                                                                        && !action.hasAttemptedBlock(
                                                                                                        subject.id())
                                                                                        && !action.isBlockingForbidden(
                                                                                                        subject)
                                                                                        && (action.currentBlockingPlayerId()
                                                                                                        .map(ctrlId::equals)
                                                                                                        .orElse(false)
                                                                                                        || (action.isCrossTableBlockWindowOpen()
                                                                                                                        && !action.isNormalBlockingPlayer(
                                                                                                                                        ctrlId)));
                                                                }))
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.controllerId()
                                                                                .equals(subject.controllerId())
                                                                && provider.optionalInteger(Attributes.COUNTERS,
                                                                                0) >= 1)
                                                .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject()
                                                                .ifPresent(vamp -> game.view().currentAction()
                                                                                .ifPresent(action -> {
                                                                                        action.markUsedInAction(
                                                                                                        "102063");
                                                                                        int remaining = card
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0)
                                                                                                        - 1;
                                                                                        if (remaining <= 0) {
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                0);
                                                                                                StandardGameActions
                                                                                                                .burnPermanentToAshHeap(
                                                                                                                                game,
                                                                                                                                card);
                                                                                        } else {
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                remaining);
                                                                                        }
                                                                                        vamp.set(Attributes.LOCKED,
                                                                                                        false);
                                                                                        if (action.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS) {
                                                                                                action.declareBlockFromReaction(
                                                                                                                vamp);
                                                                                        }
                                                                                        action.set(Attributes.INTERCEPT,
                                                                                                        action.optionalInteger(
                                                                                                                        Attributes.INTERCEPT,
                                                                                                                        0)
                                                                                                                        + 1);
                                                                                        game.view().appendActionLogDetail(
                                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                        .orElse(null),
                                                                                                        "burned 1 counter from Under Siege (+1 intercept)");
                                                                                }))))));

                add(cards, CardBuilder.create("102067")
                                .name("Undue Influence")
                                .type("Action")
                                .disciplines("chi pre qui")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("chi"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("qui"),
                                                                hasSect(Sect.ANARCH)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102076")
                                .name("Unleash Hell's Fury")
                                .type("Action")
                                .disciplines("dai")
                                .poolCost(2)
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dai"), isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai"),
                                                                isInfernal()))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(2)))));

                add(cards, CardBuilder.create("102082")
                                .name("Unwholesome Bond")
                                .type("Action")
                                .disciplines("san")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102093")
                                .name("Vaticination")
                                .type("Action")
                                .clan("True Brujah")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("True Brujah")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static void registerPart12(Map<String, Card> cards) {
                add(cards, CardBuilder.create("102094")
                                .name("Vaulderie")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102112")
                                .name("Vermin Channel")
                                .type("Action")
                                .clan("Nosferatu antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Nosferatu antitribu")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102118")
                                .name("Victim of Habit")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102122")
                                .name("Violation of Trust")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102125")
                                .name("Visionquest")
                                .type("Action")
                                .clan("Ahrimane")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Ahrimane")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102135")
                                .name("Vulture's Buffet")
                                .type("Action")
                                .disciplines("spi obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("obf")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102145")
                                .name("War Party")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL,
                                                                                Title.PRISCUS, Title.REGENT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102146")
                                .name("Warding the Beast")
                                .type("Action")
                                .disciplines("val pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("pre")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102159")
                                .name("Waters of Duat")
                                .type("Action")
                                .clan("Ministry")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasClan("Ministry"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102160")
                                .name("Wave of Insanity")
                                .type("Action")
                                .disciplines("dem")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102165")
                                .name("Web of Knives Recruit")
                                .type("Action")
                                .clan("Banu Haqim")
                                .capacity(3)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayPool(1)))));

                add(cards, CardBuilder.create("102172")
                                .name("Well-Marked")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102175")
                                .name("Whispers from the Dead")
                                .type("Action")
                                .disciplines("nec")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1))))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102182")
                                .name("Will of the Council")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasTitle(Title.PRIMOGEN)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102187")
                                .name("Wise Spider")
                                .type("Action")
                                .clan("Akunanse")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasClan("Akunanse")))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                                                canPayBlood(1)))));

                add(cards, CardBuilder.create("102206")
                                .name("Zillah's Tears")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasSect(Sect.SABBAT)))
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));

                add(cards, CardBuilder.create("102209")
                                .name("Zip Line")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))));
        }

        private static boolean hasEquippableLibraryEquipment(net.vekn.vtes.Game game,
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

        private static boolean validateMagicOfTheSmithTarget(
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

        private static boolean isEligibleMagicOfTheSmithEquipment(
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

        private static void resolveMagicOfTheSmith(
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

        private static void resolvePreternaturalStrength(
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

        private static boolean hasAttachedCardId(net.vekn.vtes.views.View subject, String cardId) {
                return subject != null && subject.attachedViews().stream()
                                .anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        }

        private static void add(Map<String, Card> cards, CardBuilder builder) {
                Card card = builder.build();
                cards.put(card.id(), card);
        }
}
