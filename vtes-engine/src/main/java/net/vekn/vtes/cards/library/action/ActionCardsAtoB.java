package net.vekn.vtes.cards.library.action;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayConviction;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMaxCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.providerUnlockedControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (58 cards, alphabetical).
 */
public final class ActionCardsAtoB {

    private ActionCardsAtoB() {
    }

    /**
     * Registers part 1 of ActionCardsAtoB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, operation419("100002"));

        add(cards, abactor("100004"));

        add(cards, CardBuilder.create("100006")
                                        .name("Abbot")
                                        .type("Action")
                                        .actionModifier(LibraryActionModifiers.abbotDirectedIntercept())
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
                                        .path("Caine")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .onPostCombat((game, combat, parentAction) -> {
                                                                                View actingVamp = parentAction.actingMinion().orElse(null);
                                                                                View opposingVamp = parentAction.targetMinion().orElse(null);
                                                                                if (actingVamp == null || opposingVamp == null) {
                                                                                        return;
                                                                                }
                                                                                boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                if (actingReady != opposingReady) {
                                                                                        opposingVamp.optionalId(Attributes.CONTROLLER)
                                                                                                        .filter(game::hasView)
                                                                                                        .map(id -> game.getView(id, PlayerView.class))
                                                                                                        .filter(p -> !p.isOusted())
                                                                                                        .ifPresent(oppCtrl -> StandardGameActions.payPool(game, oppCtrl, 1));
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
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

        add(cards, theAilingSpirit("100030"));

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
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, anarchSecession("100057"));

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

        add(cards, anonymousFreight("100072"));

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
                                        .actionModifier(LibraryActionModifiers.aranthebesDefensiveBleedPenalty())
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

        add(cards, arson("100094"));

        add(cards, ActionCardHelpers.gainPoolAction(
                                        "100099", "Art Scam", "Toreador antitribu",
                                        vampireOfClan("Toreador antitribu"), 2));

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
                                        .path("Caine")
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

        add(cards, CardBuilder.create("100147")
                                        .name("The Becoming")
                                        .type("Action")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isNonSterile()))
                                                        .usable(readyWithBlood(2))));

        add(cards, belongingGrantsProtection("100150"));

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

        add(cards, blackHandRitual("100168"));

        add(cards, blackMetamorphosis("100169"));

        add(cards, blackmail("100173"));
    }

    /**
     * Registers part 2 of ActionCardsAtoB (23 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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

        add(cards, blitheAcceptance("100191"));

        add(cards, bloodBond("100194"));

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

        add(cards, bloodFeast("100200"));

        add(cards, ActionCardHelpers.bountyHuntAction(
                                        "100202", "Blood Hunt",
                                        vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                                        List.of(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE),
                                        true));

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

        add(cards, CardBuilder.create("100218")
                                        .name("Bloodbath")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                        .usable(readyWithBlood(1))));

        add(cards, blooding("100220"));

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

        add(cards, bloodwork("100225"));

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
                                        .sect(Sect.ANARCH)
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
                                        .sect(Sect.ANARCH)
                                        .disciplines("ani obf pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(0)
                                                                        .baseBleed((game, action) -> action.effectDisciplines()
                                                                                        .contains("ani") ? 1 : 0)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveBreakTheBondsAction(
                                                                                                        game,
                                                                                                        action,
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("obf"),
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("pre"))))
                                                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline(
                                                                        "ani", "obf", "pre"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("ani", "obf", "pre"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, brickLaying("100253"));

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

        add(cards, brutalInfluence("100263"));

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
                                        .combatEffect(CombatEffectDefinition.builder("100266:maneuver")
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
                                                                                        "100266:maneuver")))
                                                        .delayReplacementAfterAction()
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));
    }

/**
     * Builds {@code Abactor} ({@code 100004}): +1 stealth hunt action at +4 hunt; after
     * successful resolution, calls a blood hunt referendum on the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder abactor(String id) {
        return ActionCardHelpers.actionCard(id, "Abactor", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    ActionCardHelpers.addBloodUpToCapacity(actor, 5);
                                    if (isVampire().test(game, actor)) {
                                        StandardGameActions.startBloodHuntReferendum(game, actor, actor.controllerId());
                                    }
                                })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked()));
    }

private static void addPool(PlayerView player, int amount) {
        if (amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

private static List<View> ailingSpiritTargets(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested() && isReady().test(game, v))
                .filter(v -> hasClan("Malkavian").test(game, v)
                        || hasClan("Malkavian antitribu").test(game, v)
                        || isAlly().test(game, v))
                .toList();
    }

/**
     * Builds {@code Anarch Secession} ({@code 100057}): +1 stealth; ready non-Anarch titled
     * vampire becomes Anarch (if city title, becomes Baron of same city); untitled minions cannot
     * block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anarchSecession(String id) {
        return ActionCardHelpers.actionCard(id, "Anarch Secession", null, null, 0, 0, false, false)
                .makesAnarch()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    actor.set(Attributes.SECT, Sect.ANARCH);
                                    Optional<String> city = Optional.ofNullable(actor.value(Attributes.CITY, null).value())
                                            .filter(s -> !s.isBlank())
                                            .or(() -> actor.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                            .or(() -> actor.optionalCard().map(c -> c.get(Card.CITY))
                                                    .filter(s -> s != null && !s.isBlank()));
                                    if (city.isPresent()) {
                                        actor.set(Attributes.TITLE, Title.BARON);
                                        ActionCardHelpers.attachActionCardToView(game, action, actor, card -> {
                                            card.set(Attributes.TITLE, Title.BARON);
                                            card.set(Attributes.CITY, city.get());
                                        });
                                    }
                                })))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Anonymous Freight} ({@code 100072}): +3 stealth equip action; vampire equips
     * a non-location equipment card from hand (requirements and cost apply as normal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anonymousFreight(String id) {
        return ActionCardHelpers.actionCard(id, "Anonymous Freight", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.equipOrEmployFromHand(game, action, 0, 0)))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !nonLocationEquipmentInHand(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> nonLocationEquipmentInHand(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Arson} ({@code 100094}): do not replace until after action; D burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder arson(String id) {
        return ActionCardHelpers.actionCard(id, "Arson", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .delayReplacementAfterAction()
                        .argument(ActionCardHelpers.inPlayCardArgument(isLocationPermanent()))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent()))));
    }

/**
     * Builds {@code Belonging Grants Protection} ({@code 100150}): +1 stealth, magaji; unlock
     * another ready Laibon OR move 2 blood to a younger Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder belongingGrantsProtection(String id) {
        BiPredicate<View, View> otherLockedLaibon = (actor, target) -> isVampire().test(actor.game(), target)
                && hasSect(Sect.LAIBON).test(actor.game(), target)
                && isLocked().test(actor.game(), target);
        BiPredicate<View, View> youngerUncLaibon = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        return ActionCardHelpers.actionCard(id, "Belonging Grants Protection", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherLockedLaibon))
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherLockedLaibon))))
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(2, vampireWithTitle(Title.MAGAJI), youngerUncLaibon));
    }

/**
     * Builds {@code Black Hand Ritual} ({@code 100168}): +1 stealth, requires ready Black Hand
     * vampire; unlock a younger ready Black Hand vampire OR D burn any Gehenna card in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackHandRitual(String id) {
        BiPredicate<Game, View> bhVamp = allOf(isVampire(), isBlackHand());
        BiPredicate<View, View> youngerLockedBh = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        BiPredicate<Game, View> gehennaInPlay = (game, v) -> v.isInPlay()
                && !v.isContested()
                && v.optionalCard().map(Card::isGehenna).orElse(false);
        return CardBuilder.create(id)
                .name("Black Hand Ritual")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerLockedBh))
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(youngerLockedBh))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .argument(ActionCardHelpers.inPlayCardArgument_Wave16(gehennaInPlay))
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(gehennaInPlay))));
    }

/**
     * Builds {@code Black Metamorphosis} ({@code 100169}): 2 blood, +1 stealth, max 1 per vampire;
     * {@code [obt]} attach for 1 limited additional strike each round; {@code [OBT]} also grants
     * 1 optional press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackMetamorphosis(String id) {
        return ActionCardHelpers.actionCard(id, "Black Metamorphosis", "obt", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":inf_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .limitedAdditionalStrike(true)
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(combat::canGainLimitedAdditionalStrike)
                                .ifPresent(combat::addLimitedAdditionalStrike)))
                .combatEffect(CombatEffectDefinition.builder(id + ":sup_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .limitedAdditionalStrike(true)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .onAttach((game, combat, eff) -> eff.subjectId()
                                .filter(combat::canGainLimitedAdditionalStrike)
                                .ifPresent(combat::addLimitedAdditionalStrike)))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), true))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), true));
    }

/**
     * Builds {@code Blackmail} ({@code 100173}): {@code [obf]} D lock a ready vampire;
     * {@code [OBF]} D put on a ready vampire (cannot block acting vampire; attached vampire may
     * burn 2 blood during unlock phase to burn this card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackmail(String id) {
        return ActionCardHelpers.actionCard(id, "Blackmail", "obf", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(v -> v.set(Attributes.LOCKED, true))))
                        .assignable(vampireWith("obf"))
                        .usable(isReadyAndUnlocked())
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReadyAndUnlocked())
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Blackmail: Burn 2 Blood to Burn Card")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(2)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && game.view().phase() == Phase.UNLOCK
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                        }));
    }

/**
     * Builds {@code Blithe Acceptance} ({@code 100191}): 1 blood; {@code [obf]} attach to acting
     * vampire (+1 stealth; burn if entering combat; max 1); {@code [OBF]} as above, may burn 1
     * blood instead of burning card when entering combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blitheAcceptance(String id) {
        return ActionCardHelpers.actionCard(id, "Blithe Acceptance", "obf", null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, 1, "Blithe Acceptance (+1 stealth)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 1)))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

/**
     * Builds {@code Blood Bond} ({@code 100194}): 2 blood, +1 stealth D action; put this card on
     * any vampire; attached vampire cannot block the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodBond(String id) {
        return ActionCardHelpers.actionCard(id, "Blood Bond", null, null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(isVampire())
                        .usable(readyWithBlood(2))
                        .argument(ActionCardHelpers.readyVampireTargetArg()));
    }

/**
     * Builds {@code Blood Feast} ({@code 100200}): cost 1, +1 stealth, archbishop/priscus/cardinal/regent;
     * each ready Sabbat vampire you control gains 1 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodFeast(String id) {
        return ActionCardHelpers.actionCard(id, "Blood Feast", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    UUID ctrlId = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithBlood(1)));
    }

/**
     * Builds {@code Blooding} ({@code 100220}): +1 stealth, requires ready Sabbat vampire, max 1
     * per vampire; put on acting vampire, gain 1 blood, vampire is Black Hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blooding(String id) {
        return CardBuilder.create(id)
                .name("Blooding")
                .type(ActionCardHelpers.ACTION_TYPE)
                .attributeEffect(booleanTrueEffect(Card.BLACK_HAND, "Black Hand from Blooding"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))));
    }

/**
     * Builds {@code Bloodwork} ({@code 100225}): requires ready Black Hand vampire; D bleed at +1
     * bleed (excess above 2 ignored); +1 stealth if target Methuselah controls a ready Sabbat
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodwork(String id) {
        return CardBuilder.create(id)
                .name("Bloodwork")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .baseStealth((game, action) -> {
                                    UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
                                    if (targetPid == null) {
                                        return 0;
                                    }
                                    boolean hasSabbat = game.views().anyMatch(v -> isVampire().test(game, v)
                                            && isReady().test(game, v)
                                            && hasSect(Sect.SABBAT).test(game, v)
                                            && targetPid.equals(v.controllerId()));
                                    return hasSabbat ? 1 : 0;
                                })
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.capBleedAmount(action, 2);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked()));
    }

private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }

/**
     * Builds {@code Brick Laying} ({@code 100253}): {@code [pot]} D lock an ally or younger
     * vampire; {@code [POT]} as above and inflict 1 damage on that minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brickLaying(String id) {
        BiPredicate<View, View> allyOrYounger = (actor, v) -> isReady().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                        || (isVampire().test(actor.game(), v) && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor)));
        return ActionCardHelpers.actionCard(id, "Brick Laying", "pot", null, 0, false, false)
                .gameAction(brickLayingAction(allyOrYounger, false))
                .gameAction(brickLayingAction(allyOrYounger, true));
    }

private static GameActionDefinitionBuilder brickLayingAction(
            BiPredicate<View, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            target.set(Attributes.LOCKED, true);
                            if (superior) {
                                ActionCardHelpers.inflictDamage(game, target, 1);
                            }
                        })))
                .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter))
                .assignable(superior ? vampireWithSuperior("pot") : vampireWith("pot"))
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)));
    }

/**
     * Builds {@code Brutal Influence} ({@code 100263}): 1 blood; {@code [pot]} D bleed at +1
     * bleed (+X bleed by locking X Orun); {@code [POT]} +1 stealth: lock X Orun to move X blood
     * from blood bank to a younger Laibon in uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brutalInfluence(String id) {
        return ActionCardHelpers.actionCard(id, "Brutal Influence", "pot", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(actor -> {
                                        int locked = ActionCardHelpers.lockAllUnlockedOrun(actor);
                                        if (locked > 0) {
                                            action.set(Attributes.BLEED_AMOUNT,
                                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 1) + locked);
                                        }
                                    });
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("pot"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    int locked = ActionCardHelpers.lockAllUnlockedOrun(actor);
                                    if (locked > 0) {
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                                .ifPresent(unc -> ActionCardHelpers.addBlood(unc, locked));
                                    }
                                })))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> ActionCardHelpers.countUnlockedOrun(s) > 0 && !youngerUncontrolledLaibon(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerUncontrolledLaibon(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

private static List<CardView> nonLocationEquipmentInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    String t = card.get(Card.TYPE);
                    String sub = card.get(Card.SUBTYPE);
                    return t != null && t.contains(ActionCardHelpers.EQUIPMENT_TYPE)
                            && (sub == null || !sub.toLowerCase().contains("location"));
                }).orElse(false))
                .toList();
    }

/**
     * Builds {@code 419 Operation} ({@code 100002}): +1 stealth, Osebo; put in play; during your
     * unlock phase move 1 pool from prey to this card or move all counters from this card to your
     * pool; prey can burn the Edge to take counters and burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder operation419(String id) {
        return ActionCardHelpers.actionCard(id, "419 Operation", null, "Osebo", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":siphon")
                        .name("419 Operation: Move 1 Pool from Prey to Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (game, s) -> game.view().phase() == Phase.UNLOCK))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().player(subject.id()).prey().pool() > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey.pool() > 0) {
                                StandardGameActions.payPool(game, prey, 1);
                                card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect")
                        .name("419 Operation: Collect Pool Counters")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isActivePlayer(), (game, s) -> game.view().phase() == Phase.UNLOCK))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                card.set(Attributes.COUNTERS, (String) null);
                                addPool(game.view().player(av.controllerId()), n);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prey_burn_edge")
                        .name("419 Operation: Burn Edge to Reclaim Pool and Burn Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(game.view().player(provider.controllerId()).prey().id(), subject.id())
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView prey = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                addPool(prey, n);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

/**
     * Builds {@code The Ailing Spirit} ({@code 100030}): {@code [dom]} D bleed +1; {@code [obe]}
     * D bleed +1 (Dementation/mortal/mage get -1 intercept); {@code [OBE]} +1 stealth D take
     * control of a Malkavian, Malkavian antitribu, mortal, or mage until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theAilingSpirit(String id) {
        return ActionCardHelpers.actionCard(id, "The Ailing Spirit", "obe dom", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("obe"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            game.reconcile();
                                        })))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> !ailingSpiritTargets(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> ailingSpiritTargets(av.game()).stream().map(View::id).toList())
                                .build()));
    }

private static List<View> youngerUncontrolledLaibon(Game game, View subject) {
        int cap = ActionCardHelpers.capacityOf_Wave20(subject);
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> vampireOfSect(Sect.LAIBON).test(game, v) && ActionCardHelpers.capacityOf_Wave20(v) < cap)
                .map(v -> (View) v)
                .toList();
    }
}
