package net.vekn.vtes.cards.library.ally;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryMiscHelpers;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Ally library card registrations (40 cards, alphabetical).
 */
public final class AllyCardsRtoZ {

    private AllyCardsRtoZ() {
    }

    /**
     * Registers part 1 of AllyCardsRtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101537")
                                        .name("Rafastio Ghoul")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101563")
                                        .name("Reanimated Corpse")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(2)
                                        .strength(2)
                                        .bleed(2)
                                        .disciplines("thn")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                        false, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .argument(StandardGameActions
                                                                        .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                        .assignable(vampireWith("thn"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                        false, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .argument(StandardGameActions
                                                                        .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                        .assignable(vampireWithSuperior("thn"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101600")
                                        .name("Remnant of the Endless Storm")
                                        .type("Ally")
                                        .life(5)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(6)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 6, false))
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(readyWithPool(6))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, renegadeGarou("101602"));

        add(cards, CardBuilder.create("101605")
                                        .name("Repo Man")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101645")
                                        .name("Rock Cat")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Gargoyle")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Gargoyle"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, romGypsy("101650"));

        add(cards, CardBuilder.create("102389")
                                        .name("Ron Zertnert, S.A.D. Agent")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102304")
                                        .name("Rotting Behemoth")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(6)
                                        .strength(3)
                                        .bleed(0)
                                        .cannotGainLife()
                                        .clan("Hecata")
                                        .disciplines("obl")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 3, 0, false,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                                .triggerRottingBehemothEnterPlay(
                                                                                                                game,
                                                                                                                behemoth,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(allOf(vampireWith("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 3, 0, false,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                                .triggerRottingBehemothEnterPlay(
                                                                                                                game,
                                                                                                                behemoth,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(allOf(vampireWithSuperior("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 1, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102304:press")
                                                        .name("Rotting Behemoth: Burn 1 Life for 1 Press")
                                                        .combat(CombatEffectDefinition.builder("102304:press_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(PressGrant.builder("press")
                                                                                        .direction(PressDirection.EITHER)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> {
                                                                if (game == null || subject == null) {
                                                                        return false;
                                                                }
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                return combat != null
                                                                                && combat.round() == 1
                                                                                && combat.step() == CombatStep.PRESS
                                                                                && subject.optionalInteger(Attributes.LIFE, 0) >= 1
                                                                                && !subject.isUsedInCombatRound("102304:press");
                                                        })
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                                                                        provider.effectLevel().orElse("")))
                                                        .evaluate((game, av) -> av.subject().ifPresent(behemoth -> {
                                                                behemoth.markUsedInCombatRound("102304:press");
                                                                int life = behemoth.optionalInteger(Attributes.LIFE, 0);
                                                                if (life > 1) {
                                                                        behemoth.set(Attributes.LIFE, life - 1);
                                                                } else {
                                                                        behemoth.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events.changeMinionRegion(
                                                                                        behemoth.id(), Region.ASH_HEAP,
                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("101665")
                                        .name("Saatet-ta")
                                        .type("Ally")
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101675")
                                        .name("Samuel Haight")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(5))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, scapelliMechanic("101687"));

        add(cards, CardBuilder.create("102292")
                                        .name("Screamer")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Hecata")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102292:minus_stealth")
                                                        .name("Screamer: Burn for -1 Stealth")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(
                                                                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        ActionState.MODIFY_ACTION,
                                                                                        ActionState.SELECT_BLOCKERS,
                                                                                        ActionState.BLOCK_ATTEMPT)))
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || provider.region() != Region.READY
                                                                                || provider.isContested()
                                                                                || !(subject instanceof PlayerView ctrl)
                                                                                || !ctrl.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null) {
                                                                        return false;
                                                                }
                                                                UUID actingPlayerId = action.actingPlayerId();
                                                                return ctrl.optionalId(Attributes.PREDATOR)
                                                                                .map(actingPlayerId::equals).orElse(false)
                                                                                || ctrl.optionalId(Attributes.PREY)
                                                                                                .map(actingPlayerId::equals)
                                                                                                .orElse(false);
                                                        })
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> StandardGameActions
                                                                                .burnPermanentToAshHeap(game, p));
                                                                game.view().currentAction().ifPresent(action -> action.set(
                                                                                Attributes.STEALTH,
                                                                                action.optionalInteger(Attributes.STEALTH, 0)
                                                                                                - 1));
                                                                game.reconcile();
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102292:fail_action")
                                                        .name("Screamer: Burn to Fail Action Directed at Your Ally")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                hasActiveAction(),
                                                                hasImpulse(),
                                                                inActionState(ActionState.SELECT_BLOCKERS)))
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || provider.region() != Region.READY
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || !action.isDirected()
                                                                                || action.blockingMinionId().isPresent()
                                                                                || !action.attemptedBlockerIds().isEmpty()
                                                                                || !action.declinedBlockPlayerIds().isEmpty()
                                                                                || action.attachedEffects().stream().anyMatch(
                                                                                                e -> e.effectKind() == GameActionType.REACTION)) {
                                                                        return false;
                                                                }
                                                                return action.targetMinion()
                                                                                .filter(t -> isAlly().test(game, t)
                                                                                                && subject.id().equals(
                                                                                                                t.controllerId()))
                                                                                .isPresent();
                                                        })
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> StandardGameActions
                                                                                .burnPermanentToAshHeap(game, p));
                                                                game.view().currentAction().ifPresent(ActionView::failAction);
                                                                game.reconcile();
                                                        })));

        add(cards, CardBuilder.create("101737")
                                        .name("Shadow Court Satyr")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Gangrel antitribu")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Gangrel antitribu"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101751")
                                        .name("Shambling Hordes")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .disciplines("nec")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(3, 0, false, 4,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, theSlashers("101799"));

        add(cards, CardBuilder.create("102296")
                                        .name("Spectral Servitor")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .disciplines("obl")
                                        .bloodCost(1)
                                        .playNonActionDisciplineCardsAsVampire("obl")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                boolean firstRecruit = action.actingMinion()
                                                                                                .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                                .orElse(false);
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 1, 0, true,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                if (firstRecruit) {
                                                                                        action.actingMinion().ifPresent(
                                                                                                        a -> a.set(Attributes.LOCKED, false));
                                                                                }
                                                                        }))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                boolean firstRecruit = action.actingMinion()
                                                                                                .map(a -> !a.isUsedThisTurn("recruit_ally"))
                                                                                                .orElse(false);
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 1, 0, true,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                if (firstRecruit) {
                                                                                        action.actingMinion().ifPresent(
                                                                                                        a -> a.set(Attributes.LOCKED, false));
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102296:keep")
                                                        .name("Spectral Servitor [OBL]: Burn 1 Pool to Keep")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                canPayPool(1),
                                                                (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.optionalString(Attributes.EFFECT_LEVEL)
                                                                                                        .orElse(null))
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                                StandardGameActions.payPool(game,
                                                                                av.controller().as(PlayerView.class), 1);
                                                                servitor.markUsedThisTurn();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102296:unlock_burn")
                                                        .name("Spectral Servitor: Burn")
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
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(servitor -> {
                                                                servitor.markUsedThisTurn();
                                                                StandardGameActions.burnPermanentToAshHeap(game, servitor);
                                                                game.reconcile();
                                                        }))));

        add(cards, succubus("101892"));

        add(cards, survivalist("101910"));

        add(cards, CardBuilder.create("101930")
                                        .name("Talaq, The Immortal")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101937")
                                        .name("Tara, The Hollow One")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ravnos")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101961")
                                        .name("Terrorists")
                                        .type("Ally")
                                        .life(1)
                                        .strength(2)
                                        .bleed(1)
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101963")
                                        .name("Thadius Zho")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(2)
                                        .unique()
                                        .clan("Tremere")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("101963:combat")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                        "101963:strike",
                                                                        StrikeKind.SPECIAL,
                                                                        2,
                                                                        DamageType.NORMAL,
                                                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                        false))
                                                        .maneuverGrant(ManeuverGrant.builder("101963:maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Tremere"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create("101963:burn_blood")
                                                        .name("Thadius Zho: Burn Blood")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .payBlood(target, 1))))
                                                        .argument(StandardGameActions.minionTargetArgument(isVampire(),
                                                                        Region.READY, Region.TORPOR))
                                                        .assignable(isAlly())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.inPlaySelfProviderUsable())));

        add(cards, CardBuilder.create("102047")
                                        .name("Tunnel Runner")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Akunanse")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Akunanse"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("102048")
                                        .name("Tutu the Doubly Evil One")
                                        .type("Ally")
                                        .life(3)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102053")
                                        .name("Tye Cooper")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(1)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102065")
                                        .name("Underbridge Stray")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .combatEffect(CombatEffectDefinition.builder("102065:press_effect")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .usableSteps(CombatStep.PRESS)
                                                        .pressGrant(PressGrant.builder("102065:press_grant")
                                                                        .direction(PressDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false, 2,
                                                                        1, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102065:press")
                                                        .name("Underbridge Stray: Burn 1 Life for 1 Press")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalInteger(Attributes.LIFE,
                                                                                                0) < 1
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                return combat != null
                                                                                && (subject.id().equals(combat.actingMinion()
                                                                                                .controllerId())
                                                                                                || subject.id().equals(combat
                                                                                                                .defendingMinion()
                                                                                                                .controllerId()));
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                UUID playerId = av.subject().map(View::id).orElse(null);
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                if (playerId == null || combat == null) {
                                                                        return;
                                                                }
                                                                int newLife = provider.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                provider.set(Attributes.LIFE, newLife);
                                                                if (newLife <= 0) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game,
                                                                                        provider);
                                                                }
                                                                View combatant = playerId.equals(
                                                                                combat.actingMinion().controllerId())
                                                                                                ? combat.actingMinion()
                                                                                                : combat.defendingMinion();
                                                                CombatEffectView.builder(game)
                                                                                .combatId(combat.id())
                                                                                .definitionId("102065:press_effect")
                                                                                .duration(CombatEffectDuration.ROUND)
                                                                                .usesRemaining(1)
                                                                                .index(combat.nextEffectSequence())
                                                                                .subjectId(combatant.id())
                                                                                .sourceCardId(provider.id())
                                                                                .cardId("102065")
                                                                                .build();
                                                                combat.reconcile();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102065:unlock")
                                                        .name("Underbridge Stray: Burn to Unlock Controlled Minion")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || !action.isDirected()
                                                                                || !subject.id().equals(
                                                                                                action.targetPlayerId()
                                                                                                                .orElse(null))
                                                                                || provider.id().equals(action
                                                                                                .blockingMinionId()
                                                                                                .orElse(null))) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class, null) == Region.READY
                                                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                                                && subject.id().equals(v.controllerId())
                                                                                && isMinion().test(game, v));
                                                        })
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                UUID ctrlId = av.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && v.optionalBoolean(
                                                                                                                                Attributes.LOCKED,
                                                                                                                                false)
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isMinion().test(
                                                                                                                                av.game(),
                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                                                av.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> target.set(
                                                                                                Attributes.LOCKED, false));
                                                                game.reconcile();
                                                        }))));

        add(cards, CardBuilder.create("102087")
                                        .name("Vagabond Mystic")
                                        .type("Ally")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .cannotBlockVampires()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102087:heal_ally")
                                                        .name("Vagabond Mystic: Lock to Add 1 Life to Ally")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && isAlly().test(game, v)
                                                                                        && v.optionalInteger(Attributes.LIFE,
                                                                                                        0) < LibraryMiscHelpers.printedLife(v)))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isAlly().test(
                                                                                                                                actionView.game(),
                                                                                                                                v)
                                                                                                                && v.optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) < LibraryMiscHelpers
                                                                                                                                                .printedLife(v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider().ifPresent(
                                                                                mystic -> mystic.set(Attributes.LOCKED, true));
                                                                actionView.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> target.set(
                                                                                                Attributes.LIFE,
                                                                                                target.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) + 1));
                                                        })));

        add(cards, CardBuilder.create("102245")
                                        .name("Valerie Diaz, Antigen Commander")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102103")
                                        .name("Veneficti")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(1)
                                        .bleed(2)
                                        .unique()
                                        .stealth(1)
                                        .clan("Baali")
                                        .poolCost(1)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(vampireOfClan("Baali"), isInfernal()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102128")
                                        .name("Vivienne G\u00e9roux")
                                        .type("Ally")
                                        .sect(Sect.ANARCH)
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102363")
                                        .name("The Vozhd of Gravesend")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(
                                                                                                Attributes.FOLLOWUP_DONE,
                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 4, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                vozhd,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102363:prevent")
                                                        .name("The Vozhd of Gravesend: Prevent 1 Damage")
                                                        .combat(CombatEffectDefinition.builder("102363:prevent_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                        .amount(1)
                                                                                        .allowedTypes(DamageType.NORMAL,
                                                                                                        DamageType.AGGRAVATED)
                                                                                        .allowedSources(
                                                                                                        DamageSourceKind.MINION,
                                                                                                        DamageSourceKind.RETAINER,
                                                                                                        DamageSourceKind.CARD)
                                                                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && !subject.isUsedInCombatRound(
                                                                                                        "102363:prevent")
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> av.subject().ifPresent(
                                                                        s -> s.markUsedInCombatRound("102363:prevent"))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102363:cancel_strike")
                                                        .name("The Vozhd of Gravesend: Burn 1 Life to Cancel Strike Card")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                inWindow(GameWindow.CANCEL_WINDOW),
                                                                hasPriority(),
                                                                isReady(),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null
                                                                                                || subject.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) < 1) {
                                                                                        return false;
                                                                                }
                                                                                CombatView combat = game.view().currentCombat()
                                                                                                .orElse(null);
                                                                                if (combat == null
                                                                                                || !combat.isCombatant(subject
                                                                                                                .id())) {
                                                                                        return false;
                                                                                }
                                                                                GameActionView currentGa = game.view()
                                                                                                .currentGameAction()
                                                                                                .orElse(null);
                                                                                if (currentGa == null) {
                                                                                        return false;
                                                                                }
                                                                                UUID oppId = combat.opposingMinionId(subject
                                                                                                .id());
                                                                                if (!oppId.equals(currentGa.subjectId()
                                                                                                .orElse(null))) {
                                                                                        return false;
                                                                                }
                                                                                return currentGa.definition()
                                                                                                .combatEffectDefinition()
                                                                                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                                                                                .isPresent();
                                                                        }))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(vozhd -> {
                                                                        int remaining = vozhd.optionalInteger(Attributes.LIFE,
                                                                                        0) - 1;
                                                                        if (remaining > 0) {
                                                                                vozhd.set(Attributes.LIFE, remaining);
                                                                        } else {
                                                                                vozhd.set(Attributes.LIFE, 0);
                                                                                game.queue().pushFirst(Events
                                                                                                .changeMinionRegion(
                                                                                                                vozhd.id(),
                                                                                                                Region.ASH_HEAP,
                                                                                                                RegionChangeCause.ZERO_LIFE));
                                                                        }
                                                                });
                                                                av.cancelParent();
                                                        })));

        add(cards, CardBuilder.create("102364")
                                        .name("The Vozhd of Juiz de Fora")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .playDisciplineCardsAsVampire("ani", 5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false,
                                                                                                null, null, null, null);
                                                                                UUID burnId = action
                                                                                                .optionalId(Attributes.TARGET_CARD)
                                                                                                .orElse(action.sourceCard()
                                                                                                                .map(View::id)
                                                                                                                .orElse(null));
                                                                                if (burnId != null) {
                                                                                        game.views().filter(v -> burnId
                                                                                                        .equals(v.id()))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(victim -> victim
                                                                                                                        .moveTo(Region.ASH_HEAP));
                                                                                        game.reconcile();
                                                                                }
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                                .orElse(null);
                                                                                UUID ctrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.id().equals(selfId)
                                                                                                                || (v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId != null
                                                                                                                                && ctrlId.equals(v
                                                                                                                                                .controllerId())
                                                                                                                                && v.optionalCard()
                                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                                .orElse(false)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102364:steal_blood")
                                                        .name("The Vozhd of Juiz de Fora: Steal Blood as Life")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && provider.optionalInteger(
                                                                                        Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                        -1) != game.view().optionalInteger(
                                                                                                        Attributes.ROUND, 0)
                                                                        && provider.optionalInteger(Attributes.LIFE,
                                                                                        0) < LibraryMiscHelpers.printedLife(provider)
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Tzimisce").test(game, v)
                                                                                        && v.optionalInteger(Attributes.BLOOD,
                                                                                                        0) >= 1))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isVampire().test(
                                                                                                                                actionView.game(),
                                                                                                                                v)
                                                                                                                && hasClan("Tzimisce")
                                                                                                                                .test(actionView.game(),
                                                                                                                                                v)
                                                                                                                && v.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) >= 1)
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(1)
                                                                        .max(av -> {
                                                                                View vozhd = av.provider().orElse(null);
                                                                                UUID targetId = av
                                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                if (vozhd == null || targetId == null) {
                                                                                        return 0;
                                                                                }
                                                                                View target = av.game().views()
                                                                                                .filter(v -> targetId
                                                                                                                .equals(v.id()))
                                                                                                .findFirst()
                                                                                                .orElse(null);
                                                                                if (target == null) {
                                                                                        return 0;
                                                                                }
                                                                                int missingLife = Math.max(0,
                                                                                                LibraryMiscHelpers.printedLife(vozhd) - vozhd
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0));
                                                                                return Math.min(target.optionalInteger(
                                                                                                Attributes.BLOOD, 0),
                                                                                                missingLife);
                                                                        })
                                                                        .unit("blood")
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                View vozhd = actionView.provider().orElse(null);
                                                                UUID targetId = actionView
                                                                                .optionalId(Attributes.TARGET_MINION)
                                                                                .orElse(null);
                                                                int amount = actionView.optionalInteger(Attributes.AMOUNT, 0);
                                                                if (vozhd == null || targetId == null || amount <= 0) {
                                                                        return;
                                                                }
                                                                game.views().filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .ifPresent(tzimisce -> {
                                                                                        int missing = Math.max(0, LibraryMiscHelpers.printedLife(
                                                                                                        vozhd) - vozhd
                                                                                                                        .optionalInteger(
                                                                                                                                        Attributes.LIFE,
                                                                                                                                        0));
                                                                                        int actual = Math.min(amount, Math.min(
                                                                                                        tzimisce.optionalInteger(
                                                                                                                        Attributes.BLOOD,
                                                                                                                        0),
                                                                                                        missing));
                                                                                        if (actual > 0) {
                                                                                                tzimisce.set(Attributes.BLOOD,
                                                                                                                tzimisce.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) - actual);
                                                                                                vozhd.set(Attributes.LIFE, vozhd
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) + actual);
                                                                                                vozhd.set(Attributes.VOZHD_BLOOD_STEAL_ROUND,
                                                                                                                game.view().optionalInteger(
                                                                                                                                Attributes.ROUND,
                                                                                                                                0));
                                                                                        }
                                                                                });
                                                        })));

        add(cards, CardBuilder.create("102267")
                                        .name("The Vozhd of Sofia")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("102267:combat")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                        "102267:strike",
                                                                        StrikeKind.SPECIAL,
                                                                        3,
                                                                        DamageType.NORMAL,
                                                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                        false)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false, null,
                                                                                                null, null, null);
                                                                                UUID burnId = action.optionalId(
                                                                                                Attributes.TARGET_CARD)
                                                                                                .orElse(action.sourceCard()
                                                                                                                .map(View::id)
                                                                                                                .orElse(null));
                                                                                if (burnId != null) {
                                                                                        game.views().filter(v -> burnId
                                                                                                        .equals(v.id()))
                                                                                                        .findFirst()
                                                                                                        .ifPresent(victim -> victim
                                                                                                                        .moveTo(Region.ASH_HEAP));
                                                                                        game.reconcile();
                                                                                }
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(actionView -> {
                                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                                .orElse(null);
                                                                                UUID ctrlId = actionView.subject()
                                                                                                .map(View::controllerId)
                                                                                                .orElse(null);
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.id().equals(selfId)
                                                                                                                || (v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId != null
                                                                                                                                && ctrlId.equals(v
                                                                                                                                                .controllerId())
                                                                                                                                && v.optionalCard()
                                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                                .orElse(false)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102267:discard_for_life")
                                                        .name("The Vozhd of Sofia: Discard Ally/Retainer for +2 Life")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.HAND
                                                                                        && subject.id().equals(v.controllerId())
                                                                                        && v.optionalCard().map(c -> "Ally"
                                                                                                        .equals(c.get(Card.TYPE))
                                                                                                        || "Retainer".equals(c
                                                                                                                        .get(Card.TYPE)))
                                                                                                        .orElse(false)))
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(actionView -> {
                                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return actionView.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.HAND
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                                c.get(Card.TYPE))
                                                                                                                                                || "Retainer".equals(
                                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(card -> card
                                                                                                .moveTo(Region.ASH_HEAP));
                                                                actionView.provider().ifPresent(sofia -> sofia.set(
                                                                                Attributes.LIFE,
                                                                                sofia.optionalInteger(Attributes.LIFE, 0) + 2));
                                                                game.reconcile();
                                                        })));

        add(cards, CardBuilder.create("102365")
                                        .name("The Vozhd of Szczecin")
                                        .type("Ally")
                                        .subtype("Ghoul")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .unique()
                                        .clan("Tzimisce")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(
                                                                                                Attributes.FOLLOWUP_DONE,
                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 4, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(vozhd -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                vozhd,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102365:prevent")
                                                        .name("The Vozhd of Szczecin: Discard Protean Card to Prevent 2 Damage")
                                                        .combat(CombatEffectDefinition.builder("102365:prevent_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                                        .amount(2)
                                                                                        .allowedTypes(DamageType.NORMAL,
                                                                                                        DamageType.AGGRAVATED)
                                                                                        .allowedSources(
                                                                                                        DamageSourceKind.MINION,
                                                                                                        DamageSourceKind.RETAINER,
                                                                                                        DamageSourceKind.CARD)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> {
                                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                                        return List.of();
                                                                                }
                                                                                return player.hand().stream()
                                                                                                .filter(c -> c.optionalCard()
                                                                                                                .map(card -> card
                                                                                                                                .get(Disciplines.PROTEAN) != null)
                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && !subject.isUsedInCombat(
                                                                                                        "102365:prevent")
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                                                                                        && c.isCombatant(subject
                                                                                                                                        .id()))
                                                                                                        .isPresent()
                                                                                        && game.view().player(subject
                                                                                                        .controllerId()) != null
                                                                                        && game.view().player(subject
                                                                                                        .controllerId())
                                                                                                        .hand()
                                                                                                        .stream()
                                                                                                        .anyMatch(c -> c.optionalCard()
                                                                                                                        .map(card -> card
                                                                                                                                        .get(Disciplines.PROTEAN) != null)
                                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested())
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(
                                                                                s -> s.markUsedInCombat("102365:prevent"));
                                                                av.optionalId(Attributes.TARGET_CARD)
                                                                                .filter(game::hasView)
                                                                                .map(game::getView)
                                                                                .ifPresent(card -> {
                                                                                        card.moveTo(Region.ASH_HEAP);
                                                                                        if (av.controller() instanceof PlayerView player) {
                                                                                                player.reconcile();
                                                                                        }
                                                                                });
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102365:unlock")
                                                        .name("The Vozhd of Szczecin: Burn 1 Blood to Unlock")
                                                        .use()
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                not(isActivePlayer()),
                                                                isReady(),
                                                                canPayBlood(1)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(vozhd -> av.subject()
                                                                        .ifPresent(vamp -> {
                                                                                StandardGameActions.payBlood(vamp, 1);
                                                                                vozhd.set(Attributes.LOCKED, false);
                                                                                game.view().appendActionLogDetail(
                                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                .orElse(null),
                                                                                                "burned 1 blood to unlock The Vozhd of Szczecin");
                                                                        })))));
    }

    /**
     * Registers part 2 of AllyCardsRtoZ (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102141")
                                        .name("Walks-With-Might")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102144")
                                        .name("War Ghoul")
                                        .type("Ally")
                                        .life(5)
                                        .strength(4)
                                        .bleed(0)
                                        .clan("Tzimisce")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("102144:prevent_1")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .initialUses(-1)
                                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                                        .amount(1)
                                                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                                        .allowedSources(
                                                                                        DamageSourceKind.MINION,
                                                                                        DamageSourceKind.RETAINER,
                                                                                        DamageSourceKind.CARD)
                                                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 0, 3, false,
                                                                                                null, null, null, null);
                                                                                action.sourceCard().ifPresent(ghoul -> StandardGameActions
                                                                                                .triggerWarGhoulEnterPlaySacrifice(
                                                                                                                game,
                                                                                                                ghoul,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102144:burn_location")
                                                        .name("War Ghoul: Lock and Burn Self to Burn a Location")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null
                                                                                        && subject != null
                                                                                        && !subject.optionalBoolean(Attributes.LOCKED, false)
                                                                                        && game.view().currentCombat().isEmpty()
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && v.optionalCard()
                                                                                                                        .map(Card::isLocation)
                                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && !provider.isContested()
                                                                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                                                        || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay() && !v.isContested())
                                                                                        .filter(v -> v.optionalCard()
                                                                                                        .map(Card::isLocation)
                                                                                                        .orElse(false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                View targetLoc = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                                                                av.subject().ifPresent(ghoul -> {
                                                                        ghoul.set(Attributes.LOCKED, true);
                                                                        ghoul.burn(Region.ASH_HEAP);
                                                                });
                                                                targetLoc.optionalId(Attributes.ATTACHED_TO)
                                                                                .filter(game::hasView)
                                                                                .ifPresent(hostId -> game.getView(hostId)
                                                                                                .detachView(targetLoc));
                                                                targetLoc.burn(Region.ASH_HEAP);
                                                                game.reconcile();
                                                                String locName = targetLoc.optionalCard().map(Card::name)
                                                                                .orElse("location");
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                "burned " + locName);
                                                        })));

        add(cards, CardBuilder.create("102173")
                                        .name("Wendell Delburton")
                                        .type("Ally")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("102174")
                                        .name("Werewolf Pack")
                                        .type("Ally")
                                        .life(3)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Gangrel")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102202")
                                        .name("Young Bloods")
                                        .type("Ally")
                                        .life(3)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));
    }

/**
     * Builds {@code Renegade Garou} ({@code 101602}): Gangrel, 5 pool, 3L/2S/0B; 1 limited
     * additional strike each round + 1 maneuver/combat + +1 stealth D enter combat + unlock heal 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder renegadeGarou(String id) {
        return AllyCardHelpers.allyBase(id, "Renegade Garou", "Werewolf", 3, 2, 0, false, "Gangrel", 0, 5,
                vampireOfClan("Gangrel"), readyWithPool(5))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_strike")
                        .name("Renegade Garou: Gain Additional Strike (Limited)")
                        .combat(CombatEffectDefinition.builder(id + ":add_strike_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)))
                        .assignable(isAlly())
                        .usable(allOf(isCombatant(), (game, s) -> game.view().currentCombat()
                                .map(c -> c.canGainLimitedAdditionalStrike(s.id()))
                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()))
                .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 1))
                .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1));
    }

/**
     * Builds {@code Rom Gypsy} ({@code 101650}): Ravnos, banned, 3 pool, 2L/0S/0B; 1R strike;
     * 1 maneuver/combat; lock to give a Ravnos you control +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder romGypsy(String id) {
        return AllyCardHelpers.allyBase(id, "Rom Gypsy", "Mortal", 2, 0, 0, false, "Ravnos", 0, 3,
                vampireOfClan("Ravnos"), readyWithPool(3))
                .banned()
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, true, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Rom Gypsy: Lock for Ravnos +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Rom Gypsy"))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(vampireOfClan("Ravnos"), isActingMinion()))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Scapelli, The Family "Mechanic"} ({@code 101687}): Giovanni, unique mortal,
     * 3 pool, 3L/0S/1B; 2R strike; once each combat press to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scapelliMechanic(String id) {
        return AllyCardHelpers.allyBase(id, "Scapelli, The Family \"Mechanic\"", "Mortal", 3, 0, 1, true, "Giovanni", 0, 3,
                vampireOfClan("Giovanni"), readyWithPool(3))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, PressDirection.CONTINUE));
    }

/**
     * Builds {@code Succubus} ({@code 101892}): Tremere antitribu, Demon, 4 pool, 3L/1S/0B;
     * aggravated hand strikes; +1 stealth D action to steal 1 blood or life; once each turn burn 1
     * life for +1 bleed for current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder succubus(String id) {
        return AllyCardHelpers.allyBase(id, "Succubus", "Demon", 3, 1, 0, false, "Tremere antitribu", 0, 4,
                vampireOfClan("Tremere antitribu"), readyWithPool(4))
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .gameAction(AllyCardHelpers.stealBloodOrLifeAction(id + ":steal", "Succubus: Steal 1 Blood/Life (+1 Stealth)", false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Succubus: Burn 1 Life for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Succubus")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(ally -> {
                                    ally.markUsedThisTurn(id + ":bleed");
                                    int rem = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
                                    ally.set(Attributes.LIFE, rem);
                                    if (rem <= 0) {
                                        StandardGameActions.burnPermanentToAshHeap(game, ally);
                                    }
                                })))
                        .assignable(isAlly())
                        .usable(allOf(isAlly(), isActingMinion(),
                                (game, s) -> s.optionalInteger(Attributes.LIFE, 0) >= 1
                                        && !s.isUsedThisTurn(id + ":bleed")
                                        && game.view().currentAction()
                                                .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                                .orElse(false)))
                        .usable(StandardGameActions.inPlaySelfProviderUsable()));
    }

/**
     * Builds {@code Survivalist} ({@code 101910}): Brujah antitribu, 2 pool, 1L/0S/0B; 2R strike;
     * lock to give a Brujah antitribu you control 1 maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder survivalist(String id) {
        return AllyCardHelpers.allyBase(id, "Survivalist", "Mortal", 1, 0, 0, false, "Brujah antitribu", 0, 2,
                vampireOfClan("Brujah antitribu"), readyWithPool(2))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 2, DamageType.NORMAL, false, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":grant_maneuver")
                        .name("Survivalist: Lock for Brujah antitribu 1 Maneuver")
                        .combat(CombatEffectDefinition.builder(id + ":man_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(vampireOfClan("Brujah antitribu"), isCombatant()))
                        .usable(AllyCardHelpers.providerSameControllerAsSubject())
                        .usable(providerUnlocked())
                        .evaluate((game, av) -> av.provider().ifPresent(ally -> ally.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code The Slashers} ({@code 101799}): Brujah, unique mortal, 1 pool, 3L/0S/0B;
     * 1R strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theSlashers(String id) {
        return AllyCardHelpers.allyBase(id, "The Slashers", "Mortal", 3, 0, 0, true, "Brujah", 0, 1,
                vampireOfClan("Brujah"), readyWithPool(1))
                .combatEffect(AllyCardHelpers.allyCombatKit(id, 1, DamageType.NORMAL, false, null));
    }
}
