package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations of the F–G Action Shard 3 stubs ({@code Fantasy World},
 * {@code Fatuus Mastery}, {@code Field Training}, {@code Form of Corruption},
 * {@code Founders of the Ebony Kingdom}, {@code The Framing}, {@code Frozen Object},
 * {@code Games of Instinct}, {@code Gather}, {@code Ghost-Eater}, {@code Gift of Proteus},
 * {@code Goblinism}, {@code Gramle}, {@code Grasp the Ghostly}, {@code Greater Curse},
 * {@code Guard Duty}).
 */
public final class ActionShard3StubHelpersFtoG {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionShard3StubHelpersFtoG() {
    }

    // =========================================================================
    // 1. 100701 Fantasy World
    // =========================================================================

    /**
     * Builds {@code Fantasy World} ({@code 100701}): 2 blood, {@code [chi]} D put on a ready minion
     * and lock them (cannot play cards, cannot cast votes or ballots, does not unlock as normal
     * {@code [LSJ 20050114]}; during their unlock phase can burn 1 blood/life to burn this card;
     * burn if they enter combat); {@code [CHI]} +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fantasyWorld(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("Fantasy World")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(2)
                .attributeEffect(ActionShard3StubHelpersE.booleanFlagEffect(
                        Attributes.CANNOT_PLAY_CARDS, "Cannot play cards (Fantasy World)"))
                .attributeEffect(ActionShard3StubHelpersE.booleanFlagEffect(
                        Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, "Cannot cast votes or ballots (Fantasy World)"))
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .gameAction(fantasyWorldPlayMode(0, vampireWith("chi"), readyMinion))
                .gameAction(fantasyWorldPlayMode(1, vampireWithSuperior("chi"), readyMinion))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Fantasy World: Burn 1 Blood/Life to Burn")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                                return false;
                            }
                            if (isVampire().test(game, subject)) {
                                return subject.optionalInteger(Attributes.BLOOD, 0) >= 1;
                            }
                            return subject.optionalInteger(Attributes.LIFE, 0) >= 1;
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View host = av.subject().orElse(null);
                            if (provider == null || host == null || !provider.isInPlay()) {
                                return;
                            }
                            if (isVampire().test(game, host)) {
                                if (host.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                    return;
                                }
                                StandardGameActions.payBlood(host, 1);
                            } else {
                                int life = host.optionalInteger(Attributes.LIFE, 0);
                                if (life < 1) {
                                    return;
                                }
                                int next = life - 1;
                                host.set(Attributes.LIFE, next);
                                if (next <= 0) {
                                    Region dest = isImbued().test(game, host)
                                            ? Region.INCAPACITATED
                                            : Region.ASH_HEAP;
                                    game.queue().push(Events.changeMinionRegion(
                                            host.id(), dest, RegionChangeCause.ZERO_LIFE));
                                }
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_combat")
                        .onCombatStart()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static GameActionDefinitionBuilder fantasyWorldPlayMode(
            int stealth, BiPredicate<Game, View> assignable, BiPredicate<Game, View> readyMinion) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyMinion.test(game, t))
                                .ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    ActionCardHelpers.attachActionCardToView(game, action, target, c -> {
                                    });
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready minion")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> readyMinion.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion)));
    }

    // =========================================================================
    // 2. 100708 Fatuus Mastery
    // =========================================================================

    /**
     * Builds {@code Fatuus Mastery} ({@code 100708}): +1 stealth, {@code [chi]} attach to acting
     * vampire (0 counters; mandatory unlock-phase +1 counter; counters pay blood costs of cards
     * requiring {@code [chi]}); {@code [CHI]} enters play with 1 counter.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fatuusMastery(String id) {
        return CardBuilder.create(id)
                .name("Fatuus Mastery")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .survivesZeroCounters()
                .alternateCostSource(new CostModifier.AlternateCostSource() {
                    @Override
                    public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                        if (context == null || context.payingMinion() == null
                                || !requiresChimerstryContext(context)) {
                            return 0;
                        }
                        return context.payingMinion().attachedViews().stream()
                                .filter(att -> att.isInPlay()
                                        && !att.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(context.game(), att)
                                        && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(att -> att.optionalInteger(Attributes.COUNTERS, 0))
                                .sum();
                    }
                })
                .gameAction(fatuusMasteryPlayMode(0, vampireWith("chi")))
                .gameAction(fatuusMasteryPlayMode(1, vampireWithSuperior("chi")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_counter")
                        .name("Fatuus Mastery: Add 1 Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("unlock_counter")
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn("unlock_counter");
                            card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_blood")
                        .name("Fatuus Mastery: Spend Counter for [chi] Blood Cost")
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                return false;
                            }
                            return CardCostCalculator.findActivePayCostView(game)
                                    .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0)
                                    .filter(pay -> pay.optionalId(Attributes.COST_PAYING_MINION)
                                            .map(mid -> provider.attachedToId().map(mid::equals).orElse(false))
                                            .orElse(false))
                                    .filter(pay -> payCostRequiresChimerstry(game, pay))
                                    .isPresent();
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many Fatuus Mastery counters to spend")
                                .min(av -> 1)
                                .max(av -> {
                                    int counters = av.provider()
                                            .map(p -> p.optionalInteger(Attributes.COUNTERS, 0))
                                            .orElse(0);
                                    int rem = CardCostCalculator.findActivePayCostView(av.game())
                                            .map(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0))
                                            .orElse(0);
                                    return Math.max(1, Math.min(counters, rem));
                                })
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                            int amt = av.optionalInteger(Attributes.AMOUNT, 0);
                            if (amt <= 0 || amt > counters) {
                                return;
                            }
                            provider.set(Attributes.COUNTERS, counters - amt);
                            CardCostCalculator.reduceRemainingCost(game, amt, 0);
                        })));
    }

    private static GameActionDefinitionBuilder fatuusMasteryPlayMode(
            int startingCounters, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> ActionCardHelpers.attachActionCardToView(
                                game, action, action.actingMinion(),
                                c -> c.set(Attributes.COUNTERS, startingCounters))))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(isReadyAndUnlocked());
    }

    private static boolean requiresChimerstryContext(CostModifier.CostContext ctx) {
        if (ctx.gameActionDefinition() != null) {
            List<String> req = ctx.gameActionDefinition().requiredDisciplines();
            if (req != null && !req.isEmpty()) {
                return req.stream().anyMatch(d -> "chi".equalsIgnoreCase(d)
                        || Disciplines.CHIMERSTRY.equalsIgnoreCase(d));
            }
        }
        Card card = ctx.card();
        if (card != null && !card.isCrypt()) {
            return card.get(Disciplines.CHIMERSTRY) != null;
        }
        return false;
    }

    private static boolean payCostRequiresChimerstry(Game game, GameActionView pay) {
        Optional<ActionView> parentAct = pay.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class));
        if (parentAct.isPresent()) {
            List<String> discs = parentAct.get().effectDisciplines();
            if (!discs.isEmpty()) {
                return discs.stream().anyMatch(d -> "chi".equalsIgnoreCase(d)
                        || Disciplines.CHIMERSTRY.equalsIgnoreCase(d));
            }
        }
        Optional<GameActionView> parentGa = pay.optionalId(Attributes.PARENT)
                .filter(game::hasView)
                .map(id -> game.getView(id, GameActionView.class));
        if (parentGa.isPresent()) {
            List<String> req = parentGa.get().definition().requiredDisciplines();
            if (req != null && !req.isEmpty()) {
                return req.stream().anyMatch(d -> "chi".equalsIgnoreCase(d)
                        || Disciplines.CHIMERSTRY.equalsIgnoreCase(d));
            }
        }
        return pay.optionalId(Attributes.COST_SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .flatMap(View::optionalCard)
                .map(c -> !c.isCrypt() && c.get(Disciplines.CHIMERSTRY) != null)
                .orElse(false);
    }

    // =========================================================================
    // 3. 100725 Field Training
    // =========================================================================

    /**
     * Builds {@code Field Training} ({@code 100725}): 1 blood, +1 stealth, requires Anarch with a
     * superior Discipline ({@code [ANK 20180731-2]}); unlock acting vampire, choose a superior
     * Discipline they have, put on another ready non-titled controlled vampire (becomes Anarch,
     * +1 level of chosen Discipline, burns on sect change {@code [LSJ 20100811]}, max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fieldTraining(String id) {
        BiPredicate<View, View> recipientFilter = (actor, v) -> v != null
                && !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isNonTitled().test(actor.game(), v)
                && notHasAttachedCard(id).test(actor.game(), v);

        return CardBuilder.create(id)
                .name("Field Training")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .makesAnarch()
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    String chosenDisc = action.optionalString(Attributes.OPTION).orElse("");
                                    if (actor == null || target == null || chosenDisc.isBlank()
                                            || !recipientFilter.test(actor, target)) {
                                        return;
                                    }
                                    if (actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                    target.set(Attributes.SECT, Sect.ANARCH.name());
                                    ActionCardHelpers.attachActionCardToView(game, action, target, c -> {
                                        c.set(Attributes.FIELD_TRAINING_DISCIPLINE, chosenDisc);
                                        c.set(Attributes.OPTION, "tracked");
                                    });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready non-titled vampire you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> recipientFilter.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a superior Discipline of the acting Anarch")
                                .options(av -> av.subject()
                                        .map(ActionShard3StubHelpersFtoG::superiorDisciplineOptions)
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, actor) -> actor != null
                                        && !superiorDisciplineOptions(actor).isEmpty()
                                        && game.views().anyMatch(v -> recipientFilter.test(actor, v)))));
    }

    private static List<ArgumentPromptSpec.OptionItem> superiorDisciplineOptions(View actor) {
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
        for (String disc : Disciplines.VAMPIRE_DISCIPLINES) {
            DisciplineLevel lvl = actor.enumValue(disc, DisciplineLevel.class, DisciplineLevel.NONE).value();
            if (lvl == DisciplineLevel.SUPERIOR) {
                items.add(new ArgumentPromptSpec.OptionItem(disc, disc));
            }
        }
        items.sort(Comparator.comparing(ArgumentPromptSpec.OptionItem::label));
        return items;
    }

    // =========================================================================
    // 4. 100770 Form of Corruption
    // =========================================================================

    /**
     * Builds {@code Form of Corruption} ({@code 100770}): {@code [ser]} put in play (max 1 per
     * Methuselah); when prey gets the Edge anew, optionally add 1 counter; during your master
     * phase, may burn to steal prey's vampire with blood &lt;= counters; {@code [SER]} prey also
     * burns 1 pool after burning this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder formOfCorruption(String id) {
        return CardBuilder.create(id)
                .name("Form of Corruption")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .survivesZeroCounters()
                .gameAction(formOfCorruptionPlayMode(id, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("ser")))
                .gameAction(formOfCorruptionPlayMode(id, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("ser")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":edge_counter")
                        .name("Form of Corruption: Add 1 Counter")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.optionalBoolean("formOfCorruptionPendingCounter", false)
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .argument(OptionChoiceArgument.yesNo(
                                Attributes.OPTION,
                                "Choose whether to add 1 counter to Form of Corruption",
                                "Add 1 counter",
                                "Decline"))
                        .evaluate((game, av) -> av.provider().ifPresent(foc -> {
                            foc.set("formOfCorruptionPendingCounter", (String) null);
                            if (OptionChoiceArgument.isYes(av.optionalString(Attributes.OPTION).orElse(""))) {
                                foc.set(Attributes.COUNTERS, foc.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Form of Corruption: Burn to Steal Prey's Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !formOfCorruptionStealCandidates(game, provider, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a prey vampire with blood at or below Form of Corruption counters")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.provider()
                                        .map(p -> formOfCorruptionStealCandidates(av.game(), p, av.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (provider == null || target == null || !provider.isInPlay()) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            if (ctrl != null && target.isInPlay() && !target.isAnyContested()) {
                                StandardGameActions.transferPermanentControl(game, target, ctrl);
                            }
                            if (superior && prey != null && !prey.isOusted()) {
                                StandardGameActions.payPool(game, prey, 1);
                                net.vekn.vtes.events.GameEventHandler.enqueueCheckGameState(game);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder formOfCorruptionPlayMode(
            String id, String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                            card.setEffectLevel(level);
                            card.set(Attributes.COUNTERS, 0);
                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                            card.moveTo(Region.IN_PLAY);
                            card.syncProvidedGameActions();
                            action.actingPlayer().reconcile();
                            game.reconcile();
                        })))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(isReadyAndUnlocked(), (game, s) -> s != null && game.views().noneMatch(
                        v -> v.isInPlay() && !v.isAnyContested()
                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && s.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    private static List<UUID> formOfCorruptionStealCandidates(Game game, View foc, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        int counters = foc.optionalInteger(Attributes.COUNTERS, 0);
        return game.views()
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isVampire().test(game, v)
                        && !v.isAnyContested()
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && v.optionalInteger(Attributes.BLOOD, 0) <= counters
                        && !game.wouldSelfContest(ctrlId, v))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 5. 100780 Founders of the Ebony Kingdom
    // =========================================================================

    /**
     * Builds {@code Founders of the Ebony Kingdom} ({@code 100780}): 1 blood, Guruhi, +1 stealth
     * undirected; attach to a younger Laibon in your uncontrolled region (remains in play while
     * uncontrolled, max 1, burns when leaving uncontrolled) and add 4 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder foundersOfTheEbonyKingdom(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor)
                && notHasAttachedCard(id).test(actor.game(), v);

        return CardBuilder.create(id)
                .name("Founders of the Ebony Kingdom")
                .type(CardTypes.ACTION)
                .clan("Guruhi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetCard().orElse(null);
                                    if (actor == null || target == null || !targetFilter.test(actor, target)) {
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, target,
                                            c -> c.set(Attributes.REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED, true));
                                    StandardGameActions.gainBlood(target, 4);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger Laibon in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> targetFilter.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfClan(Clan.GURUHI))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, actor) -> actor != null
                                        && game.views().anyMatch(v -> targetFilter.test(actor, v)))));
    }

    // =========================================================================
    // 6. 100786 The Framing
    // =========================================================================

    /**
     * Builds {@code The Framing} ({@code 100786}): 2 blood, +1 stealth, Anarch, D attach to acting
     * Anarch and choose a ready minion; if blocked, burn this card and redirect blocker into combat
     * with chosen minion (or end with no combat if impossible).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theFraming(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return CardBuilder.create(id)
                .name("The Framing")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View chosen = action.targetMinion().orElse(null);
                                    if (actor == null || chosen == null || !readyMinion.test(game, chosen)) {
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, actor,
                                            c -> c.set(Attributes.FRAMING_CHOSEN_MINION, chosen.id()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to frame")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion))));
    }

    // =========================================================================
    // 7. 100795 Frozen Object
    // =========================================================================

    /**
     * Builds {@code Frozen Object} ({@code 100795}): +1 stealth; {@code [ser]} D choose any
     * Methuselah, peek hand and discard all Equipment cards (normal replacement); {@code [tem]} put
     * on acting vampire (max 1 per Methuselah; burn when blocking a directed action for 2
     * unpreventable damage); {@code [TEM]} put in play (max 1 per Methuselah; burn in
     * {@code POST_ACTION} after a successful bleed against you for 2 unpreventable damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder frozenObject(String id) {
        return CardBuilder.create(id)
                .name("Frozen Object")
                .type(CardTypes.ACTION)
                .disciplines("tem ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(game.view()::player)
                                        .filter(p -> !p.isOusted())
                                        .ifPresent(target -> {
                                            target.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
                                            target.set(Attributes.PRIVATE_PEEK_HAND_TARGET, target.id());
                                            List<CardView> equips = target.hand().stream()
                                                    .filter(c -> c.optionalCard()
                                                            .map(card -> card.get(Card.TYPE) != null
                                                                    && card.get(Card.TYPE).contains(CardTypes.EQUIPMENT))
                                                            .orElse(false))
                                                    .toList();
                                            for (CardView eq : equips) {
                                                eq.moveTo(Region.ASH_HEAP);
                                            }
                                            target.reconcile();
                                            if (!equips.isEmpty() && target.hand().size() < target.effectiveHandSize()) {
                                                game.queue().push(Events.drawToHandsize(target.id()));
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose hand to inspect")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("ser"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.attachActionCardToView(
                                        game, action, action.actingMinion(),
                                        c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR))))
                        .assignable(vampireWith("tem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), notControlsFrozenObject(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.IN_PLAY);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                })))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), notControlsFrozenObject(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":tem_burn")
                        .name("Frozen Object: Burn to Inflict 2 Unpreventable Damage")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.ACTION_BLOCKED
                                        && a.isDirected()
                                        && a.blockingMinionId().map(subject.id()::equals).orElse(false)
                                        && a.impulsePlayerId().map(subject.controllerId()::equals).orElse(false))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || action == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            View actor = action.actingMinion();
                            if (actor != null && actor.isInPlay()) {
                                MinionActionResolvers.inflictNonCombatDamage(game, provider, actor, 2, false);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":tem_sup_burn")
                        .name("Frozen Object: Burn to Inflict 2 Unpreventable Damage")
                        .use()
                        .postActionUse()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.POST_ACTION
                                        && a.actionKind() == ActionKind.BLEED
                                        && a.targetPlayer().map(p -> subject.id().equals(p.id())).orElse(false)
                                        && (a.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0
                                        || a.optionalBoolean(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false))
                                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || action == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            View actor = action.actingMinion();
                            if (actor != null && actor.isInPlay()) {
                                MinionActionResolvers.inflictNonCombatDamage(game, provider, actor, 2, false);
                            }
                        }));
    }

    private static BiPredicate<Game, View> notControlsFrozenObject(String id) {
        return (game, s) -> game != null && s != null && game.views().noneMatch(
                v -> v.isInPlay() && !v.isAnyContested()
                        && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && s.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
    }

    // =========================================================================
    // 8. 100801 Games of Instinct
    // =========================================================================

    /**
     * Builds {@code Games of Instinct} ({@code 100801}): Sabbat D enter combat with an older ready
     * vampire controlled by another Methuselah; at end of combat ({@code [LSJ 20100324]}), if only
     * one combatant is ready, it gains blood equal to the opposing vampire's capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gamesOfInstinct(String id) {
        BiPredicate<View, View> olderEnemyVamp = (actor, v) -> v != null
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && !actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && LibraryCardSupport.capacityOf(v) > LibraryCardSupport.capacityOf(actor);

        return CardBuilder.create(id)
                .name("Games of Instinct")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .combatEffect(CombatEffectDefinition.builder(id + ":post_combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onCombatEnd((game, combat, eff) -> {
                            View acting = game.hasView(combat.actingMinionId())
                                    ? game.getView(combat.actingMinionId())
                                    : null;
                            View defending = game.hasView(combat.defendingMinionId())
                                    ? game.getView(combat.defendingMinionId())
                                    : null;
                            if (acting == null || defending == null) {
                                return;
                            }
                            boolean actReady = acting.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !acting.isAnyContested()
                                    && combat.pendingRegionChange(acting.id()).isEmpty();
                            boolean defReady = defending.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !defending.isAnyContested()
                                    && combat.pendingRegionChange(defending.id()).isEmpty();
                            if (actReady != defReady) {
                                View winner = actReady ? acting : defending;
                                View loser = actReady ? defending : acting;
                                int cap = LibraryCardSupport.capacityOf(loser);
                                if (cap > 0) {
                                    StandardGameActions.gainBloodCapped(winner, cap);
                                }
                            }
                        })
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":post_combat")))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an older ready vampire controlled by another Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> olderEnemyVamp.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, actor) -> actor != null
                                        && game.views().anyMatch(v -> olderEnemyVamp.test(actor, v)))));
    }

    // =========================================================================
    // 9. 100812 Gather
    // =========================================================================

    /**
     * Builds {@code Gather} ({@code 100812}): 1 pool, Gangrel, Unique, +1 stealth undirected; put
     * in play locked and choose a younger Gangrel in your uncontrolled region; during any
     * Methuselah's influence phase ({@code [ANK 20240118]}), lock to bring that Gangrel into your
     * ready region ({@code [LSJ 20030520-1]}) unless it would contest a vampire in play; any
     * vampire can burn as a 1-pool D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gather(String id) {
        BiPredicate<View, View> youngerUncGangrel = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasClan(Clan.GANGREL).test(actor.game(), v)
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);

        return CardBuilder.create(id)
                .name("Gather")
                .type(CardTypes.ACTION)
                .clan("Gangrel")
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View target = action.targetCard().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (target == null || card == null
                                            || !youngerUncGangrel.test(action.actingMinion(), target)) {
                                        return;
                                    }
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.LOCKED, true);
                                    card.set(Attributes.GATHER_TARGET_VAMPIRE, target.id());
                                    card.moveTo(Region.IN_PLAY);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger Gangrel in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> youngerUncGangrel.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithPool(1),
                                (game, actor) -> actor != null
                                        && game.views().anyMatch(v -> youngerUncGangrel.test(actor, v)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bring_out")
                        .name("Gather: Lock to Bring Out Gangrel")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            View tracked = provider.optionalId(Attributes.GATHER_TARGET_VAMPIRE)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            return tracked != null
                                    && tracked.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                    && subject.id().equals(tracked.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && !game.wouldContestAnyInPlay(tracked);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(gather -> {
                            View tracked = gather.optionalId(Attributes.GATHER_TARGET_VAMPIRE)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (tracked == null
                                    || tracked.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || game.wouldContestAnyInPlay(tracked)) {
                                return;
                            }
                            gather.set(Attributes.LOCKED, true);
                            tracked.set(Attributes.LOCKED, false);
                            tracked.moveTo(Region.READY);
                            tracked.syncProvidedGameActions();
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Gather: Burn (1 pool)")
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .variablePoolCost((game, action) -> 1)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && inPhase(Phase.MINION).test(game, subject)
                                && readyWithPool(1).test(game, subject)));
    }

    // =========================================================================
    // 10. 100816 Ghost-Eater
    // =========================================================================

    /**
     * Builds {@code Ghost-Eater} ({@code 100816}): Harbinger of Skulls, +1 stealth undirected hunt
     * action ({@code [RBK action-card-or-card-in-play]}, {@code [LSJ 20020429]},
     * {@code [ANK 20200420-3]}); remove a minion or retainer burned from play since your last turn
     * from any ash heap and gain its capacity/starting life in blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ghostEater(String id) {
        return CardBuilder.create(id)
                .name("Ghost-Eater")
                .type(CardTypes.ACTION)
                .clan("Harbinger of Skulls")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetCard().orElse(null);
                                    if (actor == null || target == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null)
                                            != Region.ASH_HEAP) {
                                        return;
                                    }
                                    int gain = ghostEaterBloodAmount(target);
                                    target.moveTo(Region.REMOVED);
                                    target.optionalId(Attributes.OWNER)
                                            .map(game.view()::player)
                                            .ifPresent(PlayerView::reconcile);
                                    int effectiveGain = actor.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0
                                            ? 0 : gain;
                                    if (effectiveGain > 0) {
                                        StandardGameActions.gainBloodCapped(actor, effectiveGain);
                                        if (isVampire().test(game, actor)) {
                                            game.view().set(Attributes.XTC_HUNT_WINDOW_VAMP, actor.id());
                                        }
                                        game.view().fireTriggersNow(
                                                net.vekn.vtes.triggers.TriggerContext.huntBloodGained(
                                                        actor.id(), action.id(), effectiveGain));
                                    }
                                    game.view().fireTriggersNow(
                                            net.vekn.vtes.triggers.TriggerContext.huntResolved(
                                                    actor.id(), action.id(), effectiveGain));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion or retainer burned from play since your last turn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> ghostEaterCandidates(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && !ghostEaterCandidates(game, s.controllerId()).isEmpty())));
    }

    private static List<UUID> ghostEaterCandidates(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        PlayerView actorPlayer = game.view().player(playerId);
        if (actorPlayer == null) {
            return List.of();
        }
        Set<String> recentIds = new HashSet<>();
        String raw = actorPlayer.optionalString(Attributes.RECENT_BURNED_FROM_PLAY).orElse("");
        if (!raw.isBlank()) {
            for (String tok : raw.split(",")) {
                int colon = tok.indexOf(':');
                if (colon > 0) {
                    recentIds.add(tok.substring(0, colon).trim());
                } else if (!tok.isBlank()) {
                    recentIds.add(tok.trim());
                }
            }
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && v.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)
                        && (recentIds.isEmpty() || recentIds.contains(v.id().toString()))
                        && !raw.isBlank()
                        && v.optionalCard().map(c -> c.isVampire() || c.isAlly() || c.isImbued()
                        || (c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static int ghostEaterBloodAmount(View target) {
        Card c = target.optionalCard().orElse(null);
        if (c == null) {
            return 0;
        }
        if (c.isVampire()) {
            return parseIntSafe(c.get(Card.CAPACITY));
        }
        return parseIntSafe(c.get(Card.LIFE));
    }

    // =========================================================================
    // 11. 100827 Gift of Proteus
    // =========================================================================

    /**
     * Builds {@code Gift of Proteus} ({@code 100827}): Gangrel, +1 stealth undirected (max 1);
     * announce number of {@code [pro]} cards from hand ({@code [PIB 20150428]}), move them face
     * down to {@link Region#REMOVED} on this card so this Gangrel can play them as if from hand
     * ignoring replacement ({@code [LSJ 20081126]}); burn when empty or host leaves play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder giftOfProteus(String id) {
        String chooseCardsId = id + ":choose_cards";
        return CardBuilder.create(id)
                .name("Gift of Proteus")
                .type(CardTypes.ACTION)
                .clan("Gangrel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    int declared = action.optionalInteger(Attributes.AMOUNT, 0);
                                    if (actor == null || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    List<UUID> proInHand = proteanHandCards(game, action.actingPlayerId(),
                                            action.sourceCardId().orElse(null));
                                    int count = Math.min(declared, proInHand.size());
                                    if (count <= 0) {
                                        // 0 cards stored -> burns immediately
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, actor,
                                            c -> c.set(Attributes.GIFT_OF_PROTEUS_DECLARED_COUNT, count));
                                    UUID giftId = action.sourceCardId().orElse(null);
                                    if (giftId != null) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, chooseCardsId,
                                                action.actingPlayerId(), giftId, action.id(),
                                                Map.of(Attributes.AMOUNT, String.valueOf(count)));
                                    }
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many Protean cards from your hand to put on Gift of Proteus")
                                .min(0)
                                .max(av -> proteanHandCards(av.game(), av.controllerId(),
                                        av.provider().map(View::id).orElse(null)).size())
                                .unit("Protean cards")
                                .build())
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseCardsId)
                        .name("Gift of Proteus: Choose Protean Cards to Store")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose Protean cards from your hand to store on Gift of Proteus")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .minSelections(av -> av.optionalInteger(Attributes.AMOUNT, 1))
                                .maxSelections(av -> av.optionalInteger(Attributes.AMOUNT, 1))
                                .candidates(av -> proteanHandCards(av.game(), av.controllerId(), null))
                                .build())
                        .evaluate((game, av) -> {
                            View gift = av.subject().orElse(null);
                            List<UUID> chosen = LibraryCardSupport.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            if (gift != null && gift.isInPlay()) {
                                int stored = 0;
                                for (UUID cid : chosen) {
                                    if (!game.hasView(cid)) {
                                        continue;
                                    }
                                    View card = game.getView(cid);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
                                        card.set(Attributes.GIFT_OF_PROTEUS_STORED, true);
                                        card.set(Attributes.PRIVATE_PEEK_VIEWER, av.controllerId());
                                        card.set(Attributes.ATTACHED_TO, gift.id());
                                        card.moveTo(Region.REMOVED);
                                        stored++;
                                    }
                                }
                                if (stored <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, gift);
                                }
                                game.view().player(av.controllerId()).reconcile();
                                game.reconcile();
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_when_empty")
                        .onStateCheck()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && game.view().currentGameAction().isEmpty()
                                        && game.views().noneMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                                        && src.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null))))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_stored_on_leave")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src ->
                                game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                                && v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                                                && src.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                        .toList()
                                        .forEach(stored -> {
                                            stored.set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
                                            stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                            stored.moveTo(Region.ASH_HEAP);
                                        }))));
    }

    private static List<UUID> proteanHandCards(Game game, UUID playerId, UUID excludeCardId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.view().player(playerId).hand().stream()
                .filter(c -> !c.id().equals(excludeCardId))
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.PROTEAN) != null)
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 12. 100841 Goblinism
    // =========================================================================

    /**
     * Builds {@code Goblinism} ({@code 100841}): {@code [pot]} D burn a location
     * ({@code .burnsLocation()}); {@code [myt]} +1 stealth search library for a location or
     * equipment-location to hand &amp; shuffle (discard down afterward); {@code [MYT]} as
     * {@code [myt]}, and if it is a Haven you may put it on this vampire instead (paying cost).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder goblinism(String id) {
        String searchLocId = id + ":search_location";
        String havenChoiceId = id + ":haven_choice";
        BiPredicate<Game, View> activeLocation = (game, v) -> v != null
                && v.isInPlay() && !v.isAnyContested() && isLocationPermanent().test(game, v);

        return CardBuilder.create(id)
                .name("Goblinism")
                .type(CardTypes.ACTION)
                .disciplines("myt pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(v -> activeLocation.test(game, v))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> activeLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("pot"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(activeLocation))))
                .gameAction(goblinismSearchMode(searchLocId, false, vampireWith("myt")))
                .gameAction(goblinismSearchMode(searchLocId, true, vampireWithSuperior("myt")))
                .providedGameAction(GameActionDefinitionBuilder.create(searchLocId)
                        .name("Goblinism: Search Library for a Location")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location or equipment-location from your library (optional)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .filter(c -> c.optionalCard().map(Card::isLocation).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            ActionView parent = av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElse(null);
                            boolean superior = av.optionalBoolean("goblinismSuperior", false);
                            View chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            boolean openedHavenChoice = false;
                            if (chosen != null && chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY) {
                                boolean isHaven = chosen.optionalCard()
                                        .map(c -> c.hasSubtype(CardSubtypes.HAVEN))
                                        .orElse(false);
                                View actor = parent != null ? parent.actingMinion() : null;
                                if (superior && isHaven && actor != null && actor.isInPlay()
                                        && canPutHavenOnActor(game, chosen, actor, player)) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game, havenChoiceId,
                                            av.controllerId(), actor.id(), parent.id(),
                                            Map.of(Attributes.TARGET_CARD, chosen.id().toString()));
                                    openedHavenChoice = true;
                                } else {
                                    chosen.moveTo(Region.HAND);
                                    player.reconcile();
                                }
                            }
                            player.shuffle(player.library());
                            if (!openedHavenChoice && parent != null) {
                                parent.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().pushFirst(Events.resolveAction(parent.id()));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(havenChoiceId)
                        .name("Goblinism [MYT]: Put Haven on Vampire or Move to Hand")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to put the Haven on this vampire or move it to hand")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("PUT_IN_PLAY", "Put Haven on this vampire"),
                                        new ArgumentPromptSpec.OptionItem("TO_HAND", "Move Haven to hand")))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            View actor = av.subject().orElse(null);
                            View haven = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            String choice = av.optionalString(Attributes.OPTION).orElse("TO_HAND");
                            if (haven != null && actor != null && "PUT_IN_PLAY".equalsIgnoreCase(choice)
                                    && canPutHavenOnActor(game, haven, actor, player)) {
                                int poolCost = parseIntSafe(haven.optionalCard().map(c -> c.get(Card.POOL_COST)).orElse(null));
                                int bloodCost = parseIntSafe(haven.optionalCard().map(c -> c.get(Card.BLOOD_COST)).orElse(null));
                                if (poolCost > 0) {
                                    StandardGameActions.payPool(game, player, poolCost);
                                }
                                if (bloodCost > 0) {
                                    StandardGameActions.payBlood(actor, bloodCost);
                                }
                                haven.set(Attributes.CONTROLLER, player.id());
                                haven.moveTo(Region.IN_PLAY);
                                actor.attachView(haven);
                                game.checkContest(haven);
                                haven.syncProvidedGameActions();
                            } else if (haven != null) {
                                haven.moveTo(Region.HAND);
                            }
                            player.reconcile();
                            game.reconcile();
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                        }));
    }

    private static GameActionDefinitionBuilder goblinismSearchMode(
            String searchLocId, boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game, searchLocId,
                                    action.actingPlayerId(), action.actingPlayerId(), action.id(),
                                    Map.of("goblinismSuperior", String.valueOf(superior)));
                        }))
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(isReadyAndUnlocked());
    }

    private static boolean canPutHavenOnActor(Game game, View haven, View actor, PlayerView player) {
        if (haven == null || actor == null || player == null) {
            return false;
        }
        boolean alreadyHasHaven = actor.attachedViews().stream()
                .anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                        && att.optionalCard().map(c -> c.hasSubtype(CardSubtypes.HAVEN)).orElse(false));
        if (alreadyHasHaven || game.wouldSelfContest(player.id(), haven)) {
            return false;
        }
        int poolCost = parseIntSafe(haven.optionalCard().map(c -> c.get(Card.POOL_COST)).orElse(null));
        int bloodCost = parseIntSafe(haven.optionalCard().map(c -> c.get(Card.BLOOD_COST)).orElse(null));
        return player.pool() >= poolCost && actor.optionalInteger(Attributes.BLOOD, 0) >= bloodCost;
    }

    // =========================================================================
    // 13. 100846 Gramle
    // =========================================================================

    /**
     * Builds {@code Gramle} ({@code 100846}): 1 pool, any minion, +1 stealth undirected, do not
     * replace until after this action ({@code [LSJ 20001120]}, {@code [LSJ 20101021]}); choose a
     * card in play or in any ash heap, search your library or crypt for a card with that name to
     * move to hand or uncontrolled region, and shuffle afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gramle(String id) {
        String searchPromptId = id + ":search";
        BiPredicate<Game, View> inPlayOrAshHeapCard = (game, v) -> {
            if (v == null || v.optionalCard().isEmpty()) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            return reg == Region.ASH_HEAP
                    || ((reg == Region.READY || reg == Region.TORPOR || reg == Region.IN_PLAY)
                    && !v.isAnyContested());
        };

        return CardBuilder.create(id)
                .name("Gramle")
                .type(CardTypes.ACTION)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View refCard = action.targetCard().orElse(null);
                                    String chosenName = refCard != null
                                            ? refCard.optionalCard().map(Card::name).orElse("")
                                            : "";
                                    boolean isCrypt = refCard != null
                                            && refCard.optionalCard().map(Card::isCrypt).orElse(false);
                                    if (chosenName.isBlank()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, searchPromptId,
                                            action.actingPlayerId(), action.actingPlayerId(), action.id(),
                                            Map.of(
                                                    "gramleCardName", chosenName,
                                                    "gramleIsCrypt", String.valueOf(isCrypt)));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card in play or in any ash heap")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY, Region.TORPOR, Region.IN_PLAY, Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> inPlayOrAshHeapCard.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithPool(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(searchPromptId)
                        .name("Gramle: Search Library or Crypt for Matching Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a matching card from your library or crypt (optional)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY, Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> {
                                    String name = av.optionalString("gramleCardName").orElse("");
                                    boolean isCrypt = av.optionalBoolean("gramleIsCrypt", false);
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    List<CardView> pile = isCrypt ? p.crypt() : p.library();
                                    return pile.stream()
                                            .filter(c -> c.optionalCard()
                                                    .map(card -> name.equalsIgnoreCase(card.name()))
                                                    .orElse(false))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView p = game.view().player(av.controllerId());
                            boolean isCrypt = av.optionalBoolean("gramleIsCrypt", false);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(found -> {
                                        found.moveTo(isCrypt ? Region.UNCONTROLLED : Region.HAND);
                                        p.reconcile();
                                    });
                            if (isCrypt) {
                                p.shuffle(p.crypt());
                            } else {
                                p.shuffle(p.library());
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                        }));
    }

    // =========================================================================
    // 14. 100851 Grasp the Ghostly
    // =========================================================================

    /**
     * Builds {@code Grasp the Ghostly} ({@code 100851}): +1 stealth undirected
     * ({@code [LSJ 20010627]}, {@code [ANK 20200420-3]}); {@code [nec]} steal non-unique
     * non-location equipment from another Methuselah's ash heap with 3 pathos counters (inferior if
     * discipline-gated {@code [LSJ 20100204]}); {@code [NEC]} allows unique equipment; mandatory
     * unlock-phase burn 1 pathos counter -> remove at 0 ({@code [LSJ 20060209]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder graspTheGhostly(String id) {
        return CardBuilder.create(id)
                .name("Grasp the Ghostly")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .gameAction(graspTheGhostlyMode(false, vampireWith("nec")))
                .gameAction(graspTheGhostlyMode(true, vampireWithSuperior("nec")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pathos_decay")
                        .name("Grasp the Ghostly: Burn 1 Pathos Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && provider.optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS, 0) > 0
                                && !provider.isUsedThisTurn("100851:pathos")
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(equip -> {
                            equip.markUsedThisTurn("100851:pathos");
                            int rem = equip.optionalInteger(Attributes.GRASP_THE_GHOSTLY_PATHOS, 0) - 1;
                            if (rem <= 0) {
                                equip.set(Attributes.GRASP_THE_GHOSTLY_PATHOS, (String) null);
                                equip.attachedTo().ifPresent(h -> h.detachView(equip));
                                equip.moveTo(Region.REMOVED);
                                game.reconcile();
                            } else {
                                equip.set(Attributes.GRASP_THE_GHOSTLY_PATHOS, rem);
                            }
                        })));
    }

    private static GameActionDefinitionBuilder graspTheGhostlyMode(
            boolean allowUnique, BiPredicate<Game, View> assignable) {
        BiPredicate<View, View> targetFilter = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                && !actor.controllerId().equals(v.optionalId(Attributes.OWNER).orElse(null))
                && v.optionalCard().map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE))
                && !c.isLocation()
                && (allowUnique || !c.isUnique())).orElse(false)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), v, actor);

        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .allowsAshHeapTarget()
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View equip = action.targetCard().orElse(null);
                            if (actor == null || equip == null || !targetFilter.test(actor, equip)) {
                                return;
                            }
                            equip.set(Attributes.CONTROLLER, action.actingPlayerId());
                            equip.set(Attributes.GRASP_THE_GHOSTLY_PATHOS, 3);
                            boolean hasDisc = equip.optionalCard()
                                    .map(c -> Disciplines.VAMPIRE_DISCIPLINES.stream()
                                            .anyMatch(d -> c.get(d) != null))
                                    .orElse(false);
                            if (hasDisc) {
                                equip.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                            }
                            equip.moveTo(Region.IN_PLAY);
                            actor.attachView(equip);
                            game.checkContest(equip);
                            equip.syncProvidedGameActions();
                            action.actingPlayer().reconcile();
                            equip.optionalId(Attributes.OWNER)
                                    .map(game.view()::player)
                                    .ifPresent(PlayerView::reconcile);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an equipment card in another Methuselah's ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> targetFilter.test(actor, v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && game.views().anyMatch(v -> targetFilter.test(actor, v))));
    }

    // =========================================================================
    // 15. 100854 Greater Curse
    // =========================================================================

    /**
     * Builds {@code Greater Curse} ({@code 100854}): 1 blood, +1 stealth; {@code [dai]} D bleed and
     * gain 1 pool; {@code [mal]} D put on an ally or younger vampire (+1 blood/life cost on bleed
     * actions and combat cards, max 1); {@code [MAL]} D put on an ally or any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder greaterCurse(String id) {
        return CardBuilder.create(id)
                .name("Greater Curse")
                .type(CardTypes.ACTION)
                .disciplines("mal dai")
                .bloodCost(1)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.payingMinion() == null
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        if (!source.attachedToId().map(context.payingMinion().id()::equals).orElse(false)) {
                            return CostDelta.ZERO;
                        }
                        if (context.isBleedAction() || context.actionType() == GameActionType.COMBAT) {
                            return CostDelta.blood(1);
                        }
                        return CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null && !ctrl.isOusted()) {
                                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                    }
                                }))
                        .assignable(vampireWith("dai"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(greaterCurseAttachMode(id, true, vampireWith("mal")))
                .gameAction(greaterCurseAttachMode(id, false, vampireWithSuperior("mal")));
    }

    private static GameActionDefinitionBuilder greaterCurseAttachMode(
            String id, boolean requireYoungerVampire, BiPredicate<Game, View> assignable) {
        BiPredicate<View, View> targetFilter = (actor, v) -> v != null
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && notHasAttachedCard(id).test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                || (isVampire().test(actor.game(), v)
                && (!requireYoungerVampire
                || LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor))));

        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetFilter.test(action.actingMinion(), t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> {
                                        }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description(requireYoungerVampire
                                ? "Choose a ready ally or younger vampire"
                                : "Choose a ready ally or vampire")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> targetFilter.test(actor, v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        readyWithBlood(1),
                        (game, actor) -> actor != null
                                && game.views().anyMatch(v -> targetFilter.test(actor, v))));
    }

    // =========================================================================
    // 16. 100864 Guard Duty
    // =========================================================================

    /**
     * Builds {@code Guard Duty} ({@code 100864}): any minion, +2 stealth undirected; put on acting
     * minion and choose a location; when the chosen location (while you control it) is targeted by
     * a directed action, this minion may burn 1 blood (vampires only) or burn Guard Duty to unlock
     * and attempt to block with +1 intercept ({@code [LSJ 20010714-2]}, {@code [ANK 20180623]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guardDuty(String id) {
        BiPredicate<Game, View> activeLocation = (game, v) -> v != null
                && v.isInPlay() && !v.isAnyContested() && isLocationPermanent().test(game, v);

        return CardBuilder.create(id)
                .name("Guard Duty")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View loc = action.targetCard().orElse(null);
                                    if (loc == null || !activeLocation.test(game, loc)) {
                                        return;
                                    }
                                    ActionCardHelpers.attachActionCardToView(game, action, action.actingMinion(),
                                            c -> c.set(Attributes.GUARD_DUTY_LOCATION, loc.id()));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an in-play location to guard")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> activeLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(activeLocation))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_block")
                        .name("Guard Duty: Unlock and Attempt to Block (+1 Intercept)")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .evenIfNotNeeded()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Guard Duty")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(
                                        s -> s.set(Attributes.LOCKED, false))))
                        .usableByLockedMinion()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !provider.attachedToId().map(subject.id()::equals).orElse(false)
                                    || !StandardGameActions.canMinionAttemptUnlockBlock(game, subject)) {
                                return false;
                            }
                            UUID guardedLocId = provider.optionalId(Attributes.GUARD_DUTY_LOCATION).orElse(null);
                            if (guardedLocId == null || !game.hasView(guardedLocId)) {
                                return false;
                            }
                            View loc = game.getView(guardedLocId);
                            if (!loc.isInPlay() || loc.isAnyContested()
                                    || !Objects.equals(provider.controllerId(),
                                    loc.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(a -> a.isDirected()
                                            && a.targetCardId().map(guardedLocId::equals).orElse(false))
                                    .isPresent();
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood or burn Guard Duty")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View host = av.subject().orElse(null);
                                    if (host != null && isVampire().test(av.game(), host)
                                            && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        items.add(new ArgumentPromptSpec.OptionItem("BURN_BLOOD", "Burn 1 blood"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem("BURN_CARD", "Burn Guard Duty"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse("BURN_CARD");
                            View host = av.subject().orElse(null);
                            if ("BURN_BLOOD".equalsIgnoreCase(choice)
                                    && host != null && isVampire().test(game, host)
                                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(host, 1);
                            } else {
                                av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            }
                        }));
    }

    private static int parseIntSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
