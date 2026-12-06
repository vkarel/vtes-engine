package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;
import static net.vekn.vtes.cards.StandardCardsActions.add;

/**
 * Registry shard (Parts 1-4) for standard Action library cards.
 */
final class StandardCardsActionsPart1 {

        private StandardCardsActionsPart1() {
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
        }

        private static void registerPart1(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100002")
                                .name("419 Operation")
                                .type("Action")
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Osebo"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100004")
                                .name("Abactor")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(allOf(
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
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100010")
                                .name("Abomination")
                                .type("Action")
                                .capacity(4)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isNonSterile()))
                                                .usable(readyWithPool(1))));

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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100028")
                                .name("Ahrimane Protectorate")
                                .type("Action")
                                .clan("Ahrimane")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ahrimane"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100057")
                                .name("Anarch Secession")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100068")
                                .name("Anima Gathering")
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

                add(cards, CardBuilder.create("100072")
                                .name("Anonymous Freight")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100075")
                                .name("Antithesis")
                                .type("Action")
                                .disciplines("jud")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(imbuedWith("jud"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .usable(readyWithPool(1))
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
                                                .usable(providerUnlockedControlledBySubject())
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
                                                .usable(isReadyAndUnlocked())
                                                .usable(providerInPlay())));

                add(cards, CardBuilder.create("100088")
                                .name("Armor of Terra")
                                .type("Action")
                                .disciplines("vis tha")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("vis"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("vis"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100093")
                                .name("Army of Rats")
                                .type("Action")
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100099")
                                .name("Art Scam")
                                .type("Action")
                                .clan("Toreador antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Toreador antitribu"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100100")
                                .name("Art's Traumatic Essence")
                                .type("Action")
                                .disciplines("mel aus")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mel"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100109")
                                .name("Atonement")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMaxCapacity(5)))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100110")
                                .name("Augur")
                                .type("Action")
                                .disciplines("viz")
                                .convictionCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(imbuedWith("viz"))
                                                .usable(allOf(isReadyAndUnlocked(), canPayConviction(1)))));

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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100129")
                                .name("Bamba")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireOfSect(Sect.LAIBON),
                                                        isNonSterile(),
                                                        hasMinCapacity(4)))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100134")
                                .name("Barrenness")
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

                add(cards, CardBuilder.create("100142")
                                .name("Bauble")
                                .type("Action")
                                .disciplines("vic")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("vic"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("vic"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100150")
                                .name("Belonging Grants Protection")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.MAGAJI))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100155")
                                .name("Bestow Vigor")
                                .type("Action")
                                .disciplines("for")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("for"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100159")
                                .name("Big Game")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(vampireWith("tha"))
                                                .usable(allOf(
                                                        readyWithPool(1),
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
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100167")
                                .name("Black Hand Emissary")
                                .type("Action")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("100168")
                                .name("Black Hand Ritual")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100169")
                                .name("Black Metamorphosis")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obt"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obt"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100173")
                                .name("Blackmail")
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

                add(cards, CardBuilder.create("100179")
                                .name("Blessed Audience")
                                .type("Action")
                                .disciplines("mel aus")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mel"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100182")
                                .name("Blessing of Chaos")
                                .type("Action")
                                .disciplines("dem")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100185")
                                .name("Blessing of the Name")
                                .type("Action")
                                .clan("Salubri antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Salubri antitribu"))
                                                .usable(allOf(isReady(), canPayBlood(1)))));

                add(cards, CardBuilder.create("100191")
                                .name("Blithe Acceptance")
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

                add(cards, CardBuilder.create("100194")
                                .name("Blood Bond")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100197")
                                .name("Blood Clots")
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

                add(cards, CardBuilder.create("100200")
                                .name("Blood Feast")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(readyWithBlood(1))));
        }

        private static void registerPart2(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100202")
                                .name("Blood Hunt")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100213")
                                .name("Blood Tempering")
                                .type("Action")
                                .disciplines("for qui")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("for", "qui"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("for", "qui"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100204")
                                .name("Blood of Sandman")
                                .type("Action")
                                .disciplines("tha")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100206")
                                .name("Blood of the Sabbat")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100218")
                                .name("Bloodbath")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100220")
                                .name("Blooding")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100222")
                                .name("Bloodlust")
                                .type("Action")
                                .frenzy()
                                .disciplines("pre")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100225")
                                .name("Bloodwork")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100234")
                                .name("Bond")
                                .type("Action")
                                .disciplines("inn")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(imbuedWith("inn"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100240")
                                .name("Border Skirmish")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> {
                                                                        UUID actingPlayerId = action.actingPlayerId();
                                                                        for (PlayerView other : game.view().players()) {
                                                                                if (other.isOusted()
                                                                                                || other.id().equals(actingPlayerId)) {
                                                                                        continue;
                                                                                }
                                                                                List<CardView> hand = other.hand();
                                                                                if (!hand.isEmpty()) {
                                                                                        CardView chosen = hand.get(
                                                                                                        ThreadLocalRandom.current()
                                                                                                                        .nextInt(hand.size()));
                                                                                        StandardGameActions.discardCardFromHandWithoutDraw(
                                                                                                        game,
                                                                                                        other.id(),
                                                                                                        chosen.id());
                                                                                }
                                                                        }
                                                                        action.actingMinion().ifPresent(
                                                                                        actor -> actor.set(
                                                                                                        Attributes.UNLOCK_AT_END_OF_TURN,
                                                                                                        true));
                                                                }))
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, false)))
                                                .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, false, true)))
                                                .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, false)))
                                                .assignable(allOf(vampireWithAll("ani", "obf"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, false, true)))
                                                .assignable(allOf(vampireWithAll("ani", "pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(0)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, true)))
                                                .assignable(allOf(vampireWithAll("obf", "pre"), hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveBreakTheBondsAction(game,
                                                                                                action, true, true)))
                                                .assignable(allOf(
                                                        vampireWithAll("ani", "obf", "pre"),
                                                        hasSect(Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100253")
                                .name("Brick Laying")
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

                add(cards, CardBuilder.create("100256")
                                .name("Brother in Arms")
                                .type("Action")
                                .clan("Salubri antitribu")
                                .capacity(2)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireOfClan("Salubri antitribu"),
                                                        isNonSterile(),
                                                        hasMinCapacity(3)))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("100263")
                                .name("Brutal Influence")
                                .type("Action")
                                .disciplines("pot")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pot"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pot"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100265")
                                .name("Bujo")
                                .type("Action")
                                .clan("Ravnos")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ravnos"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100280")
                                .name("Call the Great Beast")
                                .type("Action")
                                .clan("Baali")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Baali"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100300")
                                .name("Carrion Coffin")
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

                add(cards, CardBuilder.create("100305")
                                .name("Cat Burglary")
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

                add(cards, CardBuilder.create("100313")
                                .name("Celestial Harmony")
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

                add(cards, CardBuilder.create("100316")
                                .name("Chain of Command")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100318")
                                .name("Chair of Hades")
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

                add(cards, CardBuilder.create("100320")
                                .name("Chameleon")
                                .type("Action")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.BARON))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100330")
                                .name("Charge of the Buffalo")
                                .type("Action")
                                .disciplines("spi for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("spi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("spi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100334")
                                .name("Charming Lobby")
                                .type("Action")
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100336")
                                .name("Cheat the Fates")
                                .type("Action")
                                .disciplines("tem pre")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(readyWithBlood(3)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(readyWithBlood(3))));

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
                                                .assignable(allOf(vampireWithTitle(Title.BARON), isNonSterile()))
                                                .usable(readyWithBlood(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                add(cards, CardBuilder.create("100340")
                                .name("Children of Stone")
                                .type("Action")
                                .disciplines("vis tha")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tha"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("vis"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("vis"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100341")
                                .name("Chill of Oblivion")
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

                add(cards, CardBuilder.create("100345")
                                .name("Choir")
                                .type("Action")
                                .disciplines("mel")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("mel"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("mel"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100346")
                                .name("Chronicle of the Lost Tribe")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isBlackHand()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100353")
                                .name("Clan Impersonation")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100355")
                                .name("Clandestine Contract")
                                .type("Action")
                                .clan("Banu Haqim")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfClan("Banu Haqim"), hasMinCapacity(5)))
                                                .usable(readyWithPool(1))));

                add(cards, CardBuilder.create("100357")
                                .name("Cleansing Ritual")
                                .type("Action")
                                .disciplines("obe dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obe"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obe"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100359")
                                .name("Clio's Kiss")
                                .type("Action")
                                .disciplines("tem dom")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100360")
                                .name("Cloak of Blood")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), hasMinCapacity(6)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100365")
                                .name("Clotho's Gift")
                                .type("Action")
                                .disciplines("tem obf")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("tem"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tem"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100369")
                                .name("Coagulated Entity")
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

                add(cards, CardBuilder.create("100375")
                                .name("Cold Amber's Hold")
                                .type("Action")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100384")
                                .name("Command the Legion")
                                .type("Action")
                                .disciplines("dom")
                                .bloodCost("X")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("dom"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(isReadyAndUnlocked())));
        }

        private static void registerPart3(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100387")
                                .name("Community Justice")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnySect(Sect.INDEPENDENT, Sect.ANARCH)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100388")
                                .name("Compel the Spirit")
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
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(vampireWith("obf"))
                                                .usable(allOf(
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
                                                .assignable(vampireWithSuperior("obf"))
                                                .usable(allOf(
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
                                                .assignable(vampireOfClan("Daughter of Cacophony"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100395")
                                .name("Concordance")
                                .type("Action")
                                .disciplines("dai ser")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100396")
                                .name("Condemn the Sins of the Father")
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

                add(cards, CardBuilder.create("100397")
                                .name("Condemnation: Betrayed")
                                .type("Action")
                                .disciplines("dai ser")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("ser"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100398")
                                .name("Condemnation: Doomed")
                                .type("Action")
                                .disciplines("dai obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obf"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100399")
                                .name("Condemnation: Languid")
                                .type("Action")
                                .disciplines("dai pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100400")
                                .name("Condemnation: Mute")
                                .type("Action")
                                .disciplines("dai chi")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("chi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100413")
                                .name("Consecration Rites")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100415")
                                .name("Consignment to Duat")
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
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(isReadyAndUnlocked()))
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
                                                                .split(
                                                                                av -> av.provider()
                                                                                                .map(c -> c.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0))
                                                                                                .orElse(0),
                                                                                "pool",
                                                                                "cards")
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
                                                .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100430")
                                .name("Corruption")
                                .type("Action")
                                .clan("Ministry")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ministry"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .usable(readyWithBlood(1))));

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
                                                .usable(readyWithPool(2))));

                add(cards, CardBuilder.create("100441")
                                .name("Creation Rites")
                                .type("Action")
                                .capacity(1)
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                        vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                                        isNonSterile()))
                                                .usable(readyWithBlood(1))));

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
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(allOf(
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
                                                .assignable(vampireWith("tha"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("tha"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100479")
                                .name("Cull the Herd")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isVampire())
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100486")
                                .name("Daemonic Possession")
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
                                                .usable(isReadyAndUnlocked())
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
                                                .usable((game, subject) -> game != null && subject != null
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
                                                                                                .isPresent())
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
                                                .usable((game, subject) -> game != null && subject != null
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
                                                                                                .isPresent())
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
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100509")
                                .name("Death Pact")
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

                add(cards, CardBuilder.create("100512")
                                .name("Decompose")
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

                add(cards, CardBuilder.create("100514")
                                .name("Deep Cover Agent")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100515")
                                .name("Deep Song")
                                .type("Action")
                                .frenzy()
                                .disciplines("ani")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction((game, action) -> resolveBleedAction(
                                                                                game, action)))
                                                .assignable(vampireWith("ani"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .directed(true)
                                                                .enterCombat()
                                                                .resolveAction(StandardGameActions::resolveDeepSongSuperiorAction))
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                (actionView, valueStr) -> StandardGameActions
                                                                                .minionTargetValidator(allOf(
                                                                                                isVampire(), isReady(),
                                                                                                canBeAffectedByFrenzy()))
                                                                                .test(actionView, valueStr)
                                                                                && !actionView.controllerId().equals(
                                                                                                actionView.game()
                                                                                                                .getView(UUID.fromString(
                                                                                                                                valueStr.trim()))
                                                                                                                .controllerId()))
                                                .assignable(vampireWithSuperior("ani"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100517")
                                .name("Defender of the Haven")
                                .type("Action")
                                .clan("Tremere / Tremere antitribu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(),
                                                                hasAnyClan("Tremere", "Tremere antitribu")))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100527")
                                .name("Derange")
                                .type("Action")
                                .clan("Malkavian / Malkavian antitribu")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(
                                                                isVampire(),
                                                                hasAnyClan("Malkavian", "Malkavian antitribu")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100528")
                                .name("Descent into Darkness")
                                .type("Action")
                                .disciplines("obt")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("obt"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("obt"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100530")
                                .name("Despiral")
                                .type("Action")
                                .clan("Ishtarri")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Ishtarri"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100531")
                                .name("Destructive Secrets")
                                .type("Action")
                                .clan("Nosferatu")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nosferatu"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100552")
                                .name("Disciple of Lazarus")
                                .type("Action")
                                .clan("Harbinger of Skulls")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100556")
                                .name("Dismemberment of Osiris")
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

                add(cards, CardBuilder.create("100559")
                                .name("Distant Friend")
                                .type("Action")
                                .disciplines("dom pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("dom", "pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("dom", "pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100560")
                                .name("Distraction")
                                .type("Action")
                                .disciplines("cel")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("cel"))
                                                .usable(readyWithBlood(1)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("cel"))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100561")
                                .name("Dive Bomb")
                                .type("Action")
                                .disciplines("fli")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isMinion(), hasDiscipline("fli")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100562")
                                .name("Dive into Madness")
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
        }

        private static void registerPart4(Map<String, Card> cards) {
                add(cards, CardBuilder.create("100566")
                                .name("Divine Sign")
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
                                                .assignable(vampireWith("dom"))
                                                .usable(readyWithBlood(2)))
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
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(
                                                        readyWithBlood(2),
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
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100589")
                                .name("Drink the Blood of Ahriman")
                                .type("Action")
                                .clan("Lasombra")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Lasombra"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100592")
                                .name("Dual Form")
                                .type("Action")
                                .disciplines("pro")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pro"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pro"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100603")
                                .name("Earth-Feeder")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100611")
                                .name("Ecstatic Agony")
                                .type("Action")
                                .disciplines("aus")
                                .combatEffect(CombatEffectDefinition.builder("100611:press")
                                                .duration(CombatEffectDuration.COMBAT)
                                                .pressGrant(PressGrant.builder("100611:press")
                                                                .direction(PressDirection.CONTINUE)
                                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                                                                && minion != null
                                                                                && source != null
                                                                                && Attributes.EFFECT_LEVEL_SUPERIOR
                                                                                                .equals(source.optionalString(
                                                                                                                Attributes.EFFECT_LEVEL)
                                                                                                                .orElse(null))
                                                                                && cv.damageInflictedThisRound(
                                                                                                minion.id()) > 0)
                                                                .build()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardCardsActions
                                                                                .resolvePreternaturalStrength(
                                                                                                game,
                                                                                                action,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                                                .assignable(vampireWith("aus"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardCardsActions
                                                                                .resolvePreternaturalStrength(
                                                                                                game,
                                                                                                action,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                .assignable(vampireWithSuperior("aus"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100614")
                                .name("Edge Vitiation")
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

                add(cards, CardBuilder.create("100615")
                                .name("Edged Illusion")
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

                add(cards, CardBuilder.create("100635")
                                .name("Emergency Powers")
                                .type("Action")
                                .burnOption()
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(isVampire(), isSeraph()))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100637")
                                .name("Emergency Rations")
                                .type("Action")
                                .clan("Nagaraja")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Nagaraja"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game,
                                                                                action) -> addBloodToUncontrolledTarget(
                                                                                                action, 2)))
                                                .argumentValidator(Attributes.TARGET_CARD,
                                                                youngerUncontrolledVampireTargetValidator())
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        hasYoungerUncontrolledVampire()))));

                add(cards, CardBuilder.create("100642")
                                .name("Enforcer")
                                .type("Action")
                                .clan("Osebo")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Osebo"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100643")
                                .name("Engling Fury")
                                .type("Action")
                                .disciplines("spi for")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("for"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("spi"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("spi"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100647")
                                .name("Enrage")
                                .type("Action")
                                .frenzy()
                                .disciplines("pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .bleed(1)
                                                                .directed(true)
                                                                .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                                                .assignable(allOf(
                                                        vampireWithAnySuperior("obf", "pre"),
                                                        hasPath("Cathari")))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100650")
                                .name("Enticement")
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
                                                .assignable(vampireWith("pre"))
                                                .usable(isReadyAndUnlocked()))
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
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(allOf(
                                                        isReadyAndUnlocked(),
                                                        StandardGameActions.hasOtherPlayerAlly()))));

                add(cards, CardBuilder.create("100653")
                                .name("Entrenching")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100655")
                                .name("Epiphany")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(2)
                                                                .directed(false)
                                                                .resolveAction(StandardGameActions::resolveEpiphanyAction))
                                                .assignable(allOf(isVampire(), not(isAdvanced()), not(isMerged())))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100658")
                                .name("Erosion")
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

                add(cards, CardBuilder.create("100660")
                                .name("Esbat")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100663")
                                .name("Esprit de Corps")
                                .type("Action")
                                .disciplines("pot pre")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("pot", "pre"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("pot", "pre"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100666")
                                .name("Eternal Vigilance")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100669")
                                .name("Ex Nihilo")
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

                add(cards, CardBuilder.create("100673")
                                .name("Exile")
                                .type("Action")
                                .disciplines("pre")
                                .bloodCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWith("pre"))
                                                .usable(readyWithBlood(2)))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithSuperior("pre"))
                                                .usable(readyWithBlood(2))));

                add(cards, CardBuilder.create("100701")
                                .name("Fantasy World")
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
                                                .assignable(vampireWith("dom"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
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
                                                .assignable(vampireWithSuperior("dom"))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        StandardGameActions.hasOtherPlayerAlly()))));

                add(cards, CardBuilder.create("100708")
                                .name("Fatuus Mastery")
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
                                                .assignable(allOf(vampireWith("dom"), hasClan("Salubri")))
                                                .usable(readyWithBlood(1)))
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
                                                .assignable(allOf(vampireWithSuperior("dom"), hasClan("Salubri")))
                                                .usable(readyWithBlood(1))));

                add(cards, CardBuilder.create("100712")
                                .name("Fee Stake: Boston")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked()))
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
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked()))
                                .providedGameAction(StandardGameActions.feeStakeBurnPoliticalAction("100714",
                                                "Los Angeles")));

                add(cards, CardBuilder.create("100715")
                                .name("Fee Stake: New York")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked()))
                                .providedGameAction(
                                                StandardGameActions.feeStakeBurnPoliticalAction("100716", "Perth")));

                add(cards, CardBuilder.create("100717")
                                .name("Fee Stake: Seattle")
                                .type("Action")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(allOf(vampireOfSect(Sect.ANARCH), hasMinCapacity(5)))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100718")
                                .name("Feline Saboteur")
                                .type("Action")
                                .disciplines("ani obf")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAll("ani", "obf"))
                                                .usable(isReadyAndUnlocked()))
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireWithAllSuperior("ani", "obf"))
                                                .usable(isReadyAndUnlocked())));

                add(cards, CardBuilder.create("100725")
                                .name("Field Training")
                                .type("Action")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.ANARCH))
                                                .usable(readyWithBlood(1))));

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
                                                .assignable(vampireOfSect(Sect.SABBAT))
                                                .usable(isReadyAndUnlocked())));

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
                                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                .usable(allOf(
                                                        readyWithBlood(1),
                                                        StandardGameActions.hasOtherVampireInPlay()))));
        }

}
