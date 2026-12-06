package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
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
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;


/**
 * Second shard of standard Ally and Retainer library card registrations (parts 4-5).
 */
final class StandardCardsAlliesAndRetainersPart2 {

        private static final List<Consumer<Map<String, Card>>> PARTS = List.of(
                        StandardCardsAlliesAndRetainersPart2::registerPart4,
                        StandardCardsAlliesAndRetainersPart2::registerPart5);

        private StandardCardsAlliesAndRetainersPart2() {
        }

        /**
         * Registers the second half of standard Ally and Retainer cards.
         *
         * @param cards destination map keyed by card id
         */
        static void register(Map<String, Card> cards) {
                StandardCards.runRegistrars(cards, PARTS);
        }

        private static void registerPart4(Map<String, Card> cards) {
                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101605")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.resplendentProtector("101612"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101628")
                                .name("Revenant")
                                .type("Retainer")
                                .clan("Tzimisce")
                                .bloodCost(1)
                                .attributeEffect(Attributes.INTERCEPT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                null)))
                                                .assignable(vampireOfClan("Tzimisce"))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.robertCarter("101644"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101645")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.romGypsy("101650"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102304")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101665")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101675")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.scapelliMechanic("101687"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102292")
                                .name("Screamer")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.shade("101734"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101737")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.shaman("101750"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101751")
                                .name("Shambling Hordes")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102296")
                                .name("Spectral Servitor")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101853")
                                .name("Spiritual Protector")
                                .type("Retainer")
                                .clan("Giovanni")
                                .bloodCost(3)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfClan("Giovanni"))
                                                .usable(readyWithBlood(3))));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.stoneDog("101873"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.succubus("101892"));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.survivalist("101910"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101914")
                                .name("Swarm")
                                .type("Retainer")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action()
                                                .assignable(vampireOfSect(Sect.LAIBON))
                                                .usable(readyWithBlood(1))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102360")
                                .name("Szlachta Assistant")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .clan("Tzimisce")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 2,
                                                                                                null)))
                                                .assignable(vampireOfClan("Tzimisce"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102360:reduce_cost")
                                                .name("Szlachta Assistant: Reduce Ghoul Ally Cost (-2)")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null
                                                                        || !subject.id().equals(provider.controllerId())
                                                                        || game.view().currentWindow() != GameWindow.PAY_COST) {
                                                                return false;
                                                        }
                                                        GameActionView payCost = CardCostCalculator
                                                                        .findActivePayCostView(game).orElse(null);
                                                        if (payCost == null) {
                                                                return false;
                                                        }
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        UUID payingMinionId = payCost
                                                                        .optionalId(Attributes.COST_PAYING_MINION)
                                                                        .orElse(null);
                                                        if (employerId == null || !employerId.equals(payingMinionId)) {
                                                                return false;
                                                        }
                                                        Card sourceCard = payCost
                                                                        .optionalId(Attributes.COST_SOURCE_CARD)
                                                                        .map(game::getView)
                                                                        .flatMap(View::optionalCard)
                                                                        .orElse(null);
                                                        if (sourceCard == null || !sourceCard.isAlly()
                                                                        || !"Ghoul".equalsIgnoreCase(
                                                                                        sourceCard.get(Card.SUBTYPE))
                                                                        || !"Tzimisce".equalsIgnoreCase(
                                                                                        sourceCard.get(Card.CLAN))) {
                                                                return false;
                                                        }
                                                        return payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING,
                                                                        0) > 0
                                                                        || payCost.optionalInteger(
                                                                                        Attributes.POOL_COST_REMAINING,
                                                                                        0) > 0;
                                                })
                                                .evaluate((game, av) -> {
                                                        View provider = av.provider().orElse(null);
                                                        GameActionView payCost = CardCostCalculator
                                                                        .findActivePayCostView(game).orElse(null);
                                                        if (!(provider instanceof CardView cv) || payCost == null) {
                                                                return;
                                                        }
                                                        int remBlood = payCost.optionalInteger(
                                                                        Attributes.BLOOD_COST_REMAINING, 0);
                                                        int remPool = payCost.optionalInteger(
                                                                        Attributes.POOL_COST_REMAINING, 0);
                                                        int reduceBlood = Math.min(2, remBlood);
                                                        int reducePool = Math.min(2 - reduceBlood, remPool);
                                                        cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                        cv.moveTo(Region.ASH_HEAP);
                                                        CardCostCalculator.reduceRemainingCost(game, reduceBlood,
                                                                        reducePool);
                                                })));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102361")
                                .name("Szlachta Bodyguard")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .clan("Tzimisce")
                                .bloodCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 1, 0, 2,
                                                                                                null)))
                                                .assignable(vampireOfClan("Tzimisce"))
                                                .usable(readyWithBlood(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102361:prevent")
                                                .name("Szlachta Bodyguard: Lock to Prevent 1 Damage")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || provider.optionalBoolean(Attributes.LOCKED,
                                                                                        false)
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        return employerId != null && game.view().currentCombat()
                                                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION)
                                                                        .map(c -> c.pendingDamagePackets().stream()
                                                                                        .anyMatch(p -> p.remaining() > 0
                                                                                                        && !p.unpreventable()
                                                                                                        && employerId.equals(
                                                                                                                        p.targetMinionId())))
                                                                        .orElse(false);
                                                })
                                                .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                        UUID employerId = provider.attachedToId().orElse(null);
                                                        if (employerId == null) {
                                                                return;
                                                        }
                                                        game.view().currentCombat().ifPresent(combat -> {
                                                                DamagePacket targetPkt = combat.pendingDamagePackets()
                                                                                .stream()
                                                                                .filter(p -> p.remaining() > 0
                                                                                                && !p.unpreventable()
                                                                                                && employerId.equals(p
                                                                                                                .targetMinionId()))
                                                                                .findFirst()
                                                                                .orElse(null);
                                                                if (targetPkt != null) {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        combat.applyExternalPrevention(
                                                                                        targetPkt.packetId(), 1);
                                                                }
                                                        });
                                                })))
                                .providedGameAction(GameActionDefinitionBuilder.create("102361:fail_action")
                                                .name("Szlachta Bodyguard: Burn to Fail Directed Action")
                                                .use()
                                                .assignable(isPlayer())
                                                .usable((game, provider, subject) -> {
                                                        if (provider == null || !provider.isInPlay()
                                                                        || provider.isContested()
                                                                        || subject == null || !subject.id().equals(
                                                                                        provider.controllerId())) {
                                                                return false;
                                                        }
                                                        return game.view().currentAction()
                                                                        .filter(ActionView::isDirected)
                                                                        .filter(a -> {
                                                                                ActionState st = a.state();
                                                                                return st == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                                                                || st == ActionState.MODIFY_ACTION
                                                                                                || st == ActionState.SELECT_BLOCKERS
                                                                                                || st == ActionState.BLOCK_ATTEMPT
                                                                                                || st == ActionState.BLOCKS_DECLINED;
                                                                        })
                                                                        .filter(a -> a.targetMinion()
                                                                                        .map(tm -> subject.id().equals(
                                                                                                        tm.controllerId()))
                                                                                        .orElse(false))
                                                                        .isPresent();
                                                })
                                                .evaluate((game, av) -> {
                                                        View provider = av.provider().orElse(null);
                                                        if (!(provider instanceof CardView cv)) {
                                                                return;
                                                        }
                                                        cv.set(Attributes.ATTACHED_TO, (UUID) null);
                                                        cv.moveTo(Region.ASH_HEAP);
                                                        game.view().currentAction().ifPresent(ActionView::failAction);
                                                })));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101930")
                                .name("Talaq, The Immortal")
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
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101937")
                                .name("Tara, The Hollow One")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101943")
                                .name("Tasha Morgan")
                                .type("Retainer")
                                .unique()
                                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                null)))
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101961")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101963")
                                .name("Thadius Zho")
                                .type("Ally")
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
                                                .argumentValidator(Attributes.TARGET_MINION,
                                                                StandardGameActions.minionTargetValidator(isVampire()))
                                                .assignable(isAlly())
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.inPlaySelfProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.theBruisers("100259"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("100822")
                                .name("The Ghouls of Plaza Morer\u00eda")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .clan("Banu Haqim")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(vampireOfClan("Banu Haqim"))
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("101063")
                                .name("The Knights")
                                .type("Ally")
                                .life(2)
                                .strength(2)
                                .bleed(0)
                                .unique()
                                .clan("Brujah")
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(vampireOfClan("Brujah"))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.theSlashers("101799"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102363")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102364")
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
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                .orElse(null);
                                                                if (targetId.equals(selfId)) {
                                                                        return true;
                                                                }
                                                                UUID ctrlId = actionView.subject()
                                                                                .map(View::controllerId)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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
                                                                                0) < StandardCardsAlliesAndRetainers.printedLife(provider)
                                                                && game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && subject.id().equals(v.controllerId())
                                                                                && isVampire().test(game, v)
                                                                                && hasClan("Tzimisce").test(game, v)
                                                                                && v.optionalInteger(Attributes.BLOOD,
                                                                                                0) >= 1))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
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
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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
                                                                                        StandardCardsAlliesAndRetainers.printedLife(vozhd) - vozhd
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
                                                                                int missing = Math.max(0, StandardCardsAlliesAndRetainers.printedLife(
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102267")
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
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID selfId = actionView.provider().map(View::id)
                                                                                .orElse(null);
                                                                if (targetId.equals(selfId)) {
                                                                        return true;
                                                                }
                                                                UUID ctrlId = actionView.subject()
                                                                                .map(View::controllerId).orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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
                                                .argumentValidator(Attributes.TARGET_CARD, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.optionalEnum(
                                                                                                Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.HAND
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && v.optionalCard()
                                                                                                                .map(c -> "Ally".equals(
                                                                                                                                c.get(Card.TYPE))
                                                                                                                                || "Retainer".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                .orElse(false))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102365")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102047")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102048")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102344")
                                .name("Twisted Bloodhound")
                                .type("Retainer")
                                .subtype("Ghoul")
                                .life(3)
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(ActionDefinition.builder()
                                                                .actionKind(ActionKind.EMPLOY)
                                                                .baseStealth(1)
                                                                .directed(false)
                                                                .resolveAction((game, action) -> StandardGameActions
                                                                                .resolveEquipOrEmployAction(
                                                                                                game, action, 0, 1, 3,
                                                                                                null)))
                                                .assignable(allOf(isVampire(), hasPath("Caine")))
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable()))
                                .providedGameAction(GameActionDefinitionBuilder.create("102344:enter_combat")
                                                .name("Twisted Bloodhound: Enter Combat")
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
                                                .assignable(isMinion())
                                                .usable(isReadyAndUnlocked())
                                                .usable((game, provider, subject) -> provider != null
                                                                && subject != null
                                                                && provider.isInPlay()
                                                                && !provider.isContested()
                                                                && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                && subject.id().equals(provider
                                                                                .optionalId(Attributes.ATTACHED_TO)
                                                                                .orElse(null)))));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102053")
                                .name("Tye Cooper")
                                .type("Ally")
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
        }

        private static void registerPart5(Map<String, Card> cards) {
                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102065")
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
                                                .argumentValidator(Attributes.TARGET_MINION, (av, valueStr) -> {
                                                        if (av == null || valueStr == null || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = av.subject().map(View::id).orElse(null);
                                                                return av.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && v.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false)
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && isMinion().test(
                                                                                                                av.game(),
                                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102087")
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
                                                                                                0) < StandardCardsAlliesAndRetainers.printedLife(v)))
                                                .argumentValidator(Attributes.TARGET_MINION, (actionView, valueStr) -> {
                                                        if (actionView == null || valueStr == null
                                                                        || valueStr.isBlank()) {
                                                                return false;
                                                        }
                                                        try {
                                                                UUID targetId = UUID.fromString(valueStr.trim());
                                                                UUID ctrlId = actionView.subject().map(View::id)
                                                                                .orElse(null);
                                                                return actionView.game().views()
                                                                                .filter(v -> targetId.equals(v.id()))
                                                                                .findFirst()
                                                                                .filter(v -> v.isInPlay()
                                                                                                && !v.isContested()
                                                                                                && ctrlId != null
                                                                                                && ctrlId.equals(v
                                                                                                                .controllerId())
                                                                                                && isAlly().test(
                                                                                                                actionView.game(),
                                                                                                                v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.LIFE,
                                                                                                                0) < StandardCardsAlliesAndRetainers.printedLife(
                                                                                                                                v))
                                                                                .isPresent();
                                                        } catch (IllegalArgumentException e) {
                                                                return false;
                                                        }
                                                })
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102245")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102103")
                                .name("Veneficti")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.vengefulSpirit("102107"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102128")
                                .name("Vivienne G\u00e9roux")
                                .type("Ally")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102141")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102144")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102173")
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

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102174")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.wolfCompanion("102191"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102202")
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

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.zombie("102210"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102367")
                                .name("Aaron Fletcher, Silent Investor")
                                .type("Ally")
                                .life(1)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(isMinion())
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, AllyRetainerFactories.caoera("102372"));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102380")
                                .name("Father Anthony")
                                .type("Ally")
                                .life(2)
                                .strength(1)
                                .bleed(0)
                                .unique()
                                .poolCost(1)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                .assignable(isMinion())
                                                .usable(readyWithPool(1))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102382")
                                .name("Iara")
                                .type("Ally")
                                .life(3)
                                .strength(1)
                                .bleed(1)
                                .unique()
                                .clan("Malkavian")
                                .poolCost(2)
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                .assignable(vampireOfClan("Malkavian"))
                                                .usable(readyWithPool(2))
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102386")
                                .name("Mulher de Branco")
                                .type("Ally")
                                .life(1)
                                .strength(0)
                                .bleed(0)
                                .unique()
                                .clan("Hecata")
                                .gameAction(GameActionDefinitionBuilder.create()
                                                .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                .assignable(vampireOfClan("Hecata"))
                                                .usable(isReadyAndUnlocked())
                                                .usable(StandardGameActions.handProviderUsable())));

                StandardCardsAlliesAndRetainers.add(cards, CardBuilder.create("102389")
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
        }

}
