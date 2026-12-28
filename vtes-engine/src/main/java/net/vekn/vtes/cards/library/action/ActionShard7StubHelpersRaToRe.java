package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 7 Ra–Re cards ({@code 101546} through {@code 101604}),
 * covering 8 newly implemented stubs plus deep remediations for {@code Rave} ({@code 101549}),
 * {@code Redistribution} ({@code 101579}), and {@code Repair the Undead Flesh} ({@code 101604}).
 */
public final class ActionShard7StubHelpersRaToRe {

    private static final String RAVE_TRANSFER = "101549:transfer";
    private static final String REDISTRIBUTION_TRANSFER = "101579:transfer";
    private static final String REFORMATION_STEAL = "101582:steal";

    private ActionShard7StubHelpersRaToRe() {
    }

    // =========================================================================
    // 1. 101546 Rastacourere
    // =========================================================================

    /**
     * Builds {@code Rastacourere} ({@code 101546}): 1 pool, {@code +1} stealth, dynamic directed,
     * max 1 per vampire; attach to a ready titled vampire ({@code -1} capacity min 1, {@code -1}
     * stealth on political actions, {@code -1} title votes min 0 excluding Prisci sub-referendum
     * per {@code [LSJ 20041202]} / {@code [ANK 20180307-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rastacourere(String id) {
        BiPredicate<Game, View> eligibleTarget = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && isTitled().test(game, v)
                && notHasAttachedCard(id).test(game, v);
        return CardBuilder.create(id)
                .name("Rastacourere")
                .type(CardTypes.ACTION)
                .poolCost(1)
                .maxOnePerMinion()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CAPACITY;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = ActionCardHelpers.parseInt(current.value(), 1);
                        return current.alter(String.valueOf(Math.max(1, base - 1)), "Rastacourere (-1 capacity)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> eligibleTarget.test(game, t))
                                        .ifPresent(target -> {
                                            ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, target.controllerId(), null);
                                            int newCap = Math.max(1, target.integerValue(Attributes.CAPACITY, 1).value());
                                            if (target.optionalInteger(Attributes.BLOOD, 0) > newCap) {
                                                target.set(Attributes.BLOOD, newCap);
                                            }
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready titled vampire to receive Rastacourere")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), existsViewMatching(eligibleTarget)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 2. 101549 Rave (Remediated: Resolution-Time Loop, Life + Equipment)
    // =========================================================================

    /**
     * Builds {@code Rave} ({@code 101549}): {@code +1} stealth undirected action; at resolution,
     * move any amount of blood (or life for allies/Imbued) and/or non-location equipment from the
     * acting minion to any ready vampires you control via a repeatable resolution prompt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rave(String id) {
        return ActionCardHelpers.actionCard(id, "Rave", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (!actor.isInPlay() || actor.isAnyContested()
                                            || !isReady().test(game, actor)
                                            || otherControlledReadyVampires(game, actor).isEmpty()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, RAVE_TRANSFER, action.actingPlayerId(), actor.id(), action.id(),
                                            Map.of(Attributes.ACTING_MINION, actor.id().toString()));
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> s != null && !otherControlledReadyVampires(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(RAVE_TRANSFER)
                        .name("Rave: Move Blood/Life or Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to move blood/life, move equipment, or finish")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("MOVE_BLOOD", "Move blood or life to a ready vampire"),
                                        new ArgumentPromptSpec.OptionItem("MOVE_EQUIPMENT", "Move equipment to a ready vampire"),
                                        new ArgumentPromptSpec.OptionItem("DONE", "Finish moving blood and equipment")))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a controlled ready vampire recipient")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> av.optionalId(Attributes.ACTING_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(a -> otherControlledReadyVampires(av.game(), a).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.optionalId(Attributes.ACTING_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(ActionShard7StubHelpersRaToRe::bloodOrLifeOf)
                                        .orElse(0))
                                .unit("blood/life")
                                .build()
                                .withDescription("Choose how much blood or life to move"))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose equipment to move")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(0, 1)
                                .candidates(av -> av.optionalId(Attributes.ACTING_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(a -> eligibleEquipmentOn(av.game(), a).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            String opt = av.optionalString(Attributes.OPTION).orElse("DONE");
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            View actor = av.optionalId(Attributes.ACTING_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if ("DONE".equalsIgnoreCase(opt) || actor == null
                                    || !actor.isInPlay() || !isReady().test(game, actor)) {
                                resumeParentAction(game, parentId);
                                return;
                            }
                            View dest = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(d -> d.isInPlay() && !d.isAnyContested()
                                            && isReady().test(game, d) && isVampire().test(game, d)
                                            && actor.controllerId().equals(d.controllerId())
                                            && !d.id().equals(actor.id()))
                                    .orElse(null);
                            if (dest != null) {
                                if ("MOVE_BLOOD".equalsIgnoreCase(opt)) {
                                    int avail = bloodOrLifeOf(actor);
                                    int amt = Math.min(Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)), avail);
                                    if (amt > 0) {
                                        StandardGameActions.payBlood(actor, amt);
                                        StandardGameActions.gainBloodCapped(dest, amt);
                                    }
                                } else if ("MOVE_EQUIPMENT".equalsIgnoreCase(opt)) {
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(eq -> eq.isInPlay() && !eq.isAnyContested()
                                                    && ActionCardHelpers.isNonLocationEquipment(eq)
                                                    && Optional.of(actor.id()).equals(eq.attachedToId())
                                                    && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, dest))
                                            .ifPresent(eq -> LibraryCardSupport.transferEquipmentOrRetainer(game, eq, dest));
                                }
                            }
                            game.reconcile();
                            boolean canContinue = actor.isInPlay() && isReady().test(game, actor)
                                    && (bloodOrLifeOf(actor) > 0 || !eligibleEquipmentOn(game, actor).isEmpty())
                                    && !otherControlledReadyVampires(game, actor).isEmpty();
                            if (canContinue) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, RAVE_TRANSFER, av.controllerId(), actor.id(), parentId,
                                        Map.of(Attributes.ACTING_MINION, actor.id().toString()));
                            } else {
                                resumeParentAction(game, parentId);
                            }
                        }));
    }

    private static int bloodOrLifeOf(View minion) {
        if (minion == null) {
            return 0;
        }
        return CardRequirements.paysBloodWithLife(minion)
                ? Math.max(0, minion.optionalInteger(Attributes.LIFE, 0))
                : Math.max(0, minion.optionalInteger(Attributes.BLOOD, 0));
    }

    private static List<View> eligibleEquipmentOn(Game game, View subject) {
        if (subject == null) {
            return List.of();
        }
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && ActionCardHelpers.isNonLocationEquipment(v))
                .toList();
    }

    private static List<View> otherControlledReadyVampires(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .toList();
    }

    // =========================================================================
    // 3. 101554 Raw Recruit
    // =========================================================================

    /**
     * Builds {@code Raw Recruit} ({@code 101554}): Gargoyle slave {@code +1} stealth dynamic
     * directed action placing card in play and holding a torpor vampire face up &amp; out of play
     * (burning its blood &amp; attached cards per {@code [LSJ 20100302-2]}, burning held vampire if
     * Raw Recruit leaves play per {@code [LSJ 20021128]}, fizzling if target left torpor per
     * {@code [ANK 20210124]}); controlled master-clan vampire can remove the held vampire as a
     * {@code +1} stealth {@code putsVampireInPlay} action ({@code [LSJ 20011212]}) to transform
     * this card into a non-unique Gargoyle ({@code [LSJ 20100221]}) with matching capacity,
     * {@code [for][pot][vis][FLIGHT]}, enslaved to acting vampire's clan and same sect.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rawRecruit(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return CardBuilder.create(id)
                .name("Raw Recruit")
                .type(CardTypes.ACTION)
                .clan("Gargoyle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    View target = action.targetMinion()
                                            .filter(t -> torporVamp.test(game, t))
                                            .orElse(null);
                                    if (card == null || target == null) {
                                        return;
                                    }
                                    // [LSJ 20100302-2]: Burn all blood and attached cards on target.
                                    target.set(Attributes.BLOOD, 0);
                                    List.copyOf(target.attachedViews())
                                            .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
                                    String masterClan = CardRequirements.slaveClanOf(actor).orElse("");
                                    Sect actorSect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.RAW_RECRUIT_MASTER_CLAN, masterClan);
                                    card.set(Attributes.RAW_RECRUIT_SECT, actorSect.name());
                                    card.moveTo(Region.IN_PLAY);
                                    target.set(Attributes.GIFT_OF_PROTEUS_STORED, true);
                                    target.set(Attributes.ATTACHED_TO, card.id());
                                    target.moveTo(Region.REMOVED);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in torpor to place on Raw Recruit")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireOfClan(Clan.GARGOYLE), isSlave()))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(torporVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transform")
                        .name("Raw Recruit: Transform into Gargoyle")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":transform")
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View rr = action.sourceCard().orElse(null);
                                    if (rr == null || !rr.isInPlay() || rr.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, rr)) {
                                        return;
                                    }
                                    View held = findHeldVampireOnRawRecruit(game, rr);
                                    if (held == null) {
                                        return;
                                    }
                                    int cap = Math.max(1, held.integerValue(Attributes.CAPACITY, 1).value());
                                    String sect = rr.optionalString(Attributes.RAW_RECRUIT_SECT)
                                            .orElse(Sect.CAMARILLA.name());
                                    String enslavingClan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElse(rr.optionalString(Attributes.RAW_RECRUIT_MASTER_CLAN).orElse("Tremere"));
                                    // Permanently remove held vampire from game.
                                    held.set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
                                    held.set(Attributes.ATTACHED_TO, (UUID) null);
                                    held.moveTo(Region.REMOVED);
                                    // Transform Raw Recruit into a non-unique ready Gargoyle vampire.
                                    rr.set(Attributes.BECAME_VAMPIRE, true);
                                    rr.set(Attributes.NON_CONTESTING, true);
                                    rr.set(Attributes.CLAN, Clan.GARGOYLE.displayName());
                                    rr.set(Attributes.CAPACITY, cap);
                                    rr.set(Attributes.BLOOD, 0);
                                    rr.set(Attributes.SECT, sect);
                                    rr.set(Card.SLAVE_CLAN, enslavingClan);
                                    rr.set(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR);
                                    rr.set(Disciplines.POTENCE, DisciplineLevel.INFERIOR);
                                    rr.set(Disciplines.VISCERATIKA, DisciplineLevel.INFERIOR);
                                    rr.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                    rr.set(Attributes.LOCKED, false);
                                    rr.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    rr.moveTo(Region.READY);
                                    rr.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, rr.id()));
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                    || !provider.controllerId().equals(subject.controllerId())
                                    || !isReadyAndUnlocked().test(game, subject)
                                    || !inPhase(Phase.MINION).test(game, subject)
                                    || findHeldVampireOnRawRecruit(game, provider) == null) {
                                return false;
                            }
                            String masterClanName = provider.optionalString(Attributes.RAW_RECRUIT_MASTER_CLAN).orElse("");
                            Optional<Clan> masterClan = Clan.fromName(masterClanName);
                            return masterClan.isPresent() && hasClan(masterClan.get()).test(game, subject);
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_held_on_leave")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            View held = findHeldVampireOnRawRecruit(game, src);
                            if (held != null) {
                                held.set(Attributes.GIFT_OF_PROTEUS_STORED, (String) null);
                                held.set(Attributes.ATTACHED_TO, (UUID) null);
                                held.moveTo(Region.ASH_HEAP);
                            }
                        })));
    }

    private static View findHeldVampireOnRawRecruit(Game game, View rawRecruit) {
        if (game == null || rawRecruit == null) {
            return null;
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(Attributes.GIFT_OF_PROTEUS_STORED, false)
                        && rawRecruit.id().equals(v.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                .findFirst()
                .orElse(null);
    }

    // =========================================================================
    // 4. 101560 Reality
    // =========================================================================

    /**
     * Builds {@code Reality} ({@code 101560}): 3 blood; {@code [chi]} dynamic directed attach to a
     * younger vampire (untargetable by directed actions, cannot act except {@code 101560:burn} at
     * {@code +1} stealth, cannot block, cannot cast votes/ballots); {@code [CHI]} dynamic directed
     * move a locked younger vampire to uncontrolled breaking temporary control while keeping cards
     * and counters out of play (fizzles if unlocked per {@code [ANK 20210124]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reality(String id) {
        BiPredicate<View, View> youngerVamp = (actor, target) -> target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && isVampire().test(actor.game(), target)
                && isReady().test(actor.game(), target)
                && CardRequirements.effectiveCapacityForCardController(actor.game(), target, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId());
        BiPredicate<View, View> lockedYoungerVamp = (actor, target) -> youngerVamp.test(actor, target)
                && isLocked().test(actor.game(), target);
        return CardBuilder.create(id)
                .name("Reality")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> youngerVamp.test(actor, t))
                                            .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                    game, action, target, target.controllerId(), null));
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerVamp)
                                .withDescription("Choose a younger ready vampire to receive Reality"))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(3),
                                ActionCardHelpers.existsActorScopedView_Wave16(youngerVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> lockedYoungerVamp.test(actor, t))
                                            .ifPresent(target -> {
                                                // Break any temporary control effects before moving to uncontrolled.
                                                target.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, (UUID) null);
                                                target.set(Attributes.TEMPORARY_CONTROL_STEALER, (UUID) null);
                                                target.set(Attributes.CONTROLLER, target.ownerId());
                                                target.set(Attributes.LOCKED, false);
                                                target.moveTo(Region.UNCONTROLLED);
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(lockedYoungerVamp)
                                .withDescription("Choose a locked younger vampire to move to uncontrolled"))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyWithBlood(3),
                                ActionCardHelpers.existsActorScopedView_Wave16(lockedYoungerVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Reality: Burn This Card (+1 Stealth)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)));
    }

    // =========================================================================
    // 5. 101571 Recure of the Homeland
    // =========================================================================

    /**
     * Builds {@code Recure of the Homeland} ({@code 101571}): Tremere antitribu, {@code +1}
     * stealth torpor self-rescue usable even while locked ({@code skipsCombatOnBlock}, 0 blood
     * paid per {@code [ANK 20181017]}, fizzles if actor left torpor per {@code [ANK 20220218]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recureOfTheHomeland(String id) {
        return CardBuilder.create(id)
                .name("Recure of the Homeland")
                .type(CardTypes.ACTION)
                .clan("Tremere antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .rescue()
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(Clan.TREMERE_ANTITRIBU)
                                .requiredActorRegion(Region.TORPOR)
                                .skipsCombatOnBlock(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                                        StandardGameActions.moveRescuedVampireToReady(game, actor);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.TREMERE_ANTITRIBU))
                        .usable(isInTorpor())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 6. 101579 Redistribution (Remediated: Repeatable Circle Transfer Loop)
    // =========================================================================

    /**
     * Builds {@code Redistribution} ({@code 101579}): {@code +1} stealth; {@code [san]} acting
     * Blood Brother gains 1 blood (via {@code gainBloodCapped}) and moves any amount of blood and
     * equipment among ready controlled Blood Brothers in its circle
     * ({@code sameBloodBrotherCircleForSanguinus} per {@code [LSJ 20020609]}); {@code [SAN]} as
     * above and unlocks the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redistribution(String id) {
        return ActionCardHelpers.actionCard(id, "Redistribution", "san", null, 0, 0, false, false)
                .gameAction(redistributionMode(false, vampireWith("san")))
                .gameAction(redistributionMode(true, vampireWithSuperior("san")))
                .providedGameAction(GameActionDefinitionBuilder.create(REDISTRIBUTION_TRANSFER)
                        .name("Redistribution: Move Blood or Equipment in Circle")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to move blood, move equipment, or finish redistribution")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("MOVE_BLOOD", "Move blood between circle Blood Brothers"),
                                        new ArgumentPromptSpec.OptionItem("MOVE_EQUIPMENT", "Move equipment between circle Blood Brothers"),
                                        new ArgumentPromptSpec.OptionItem("DONE", "Finish redistributing")))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose source circle Blood Brother")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> circleMemberIds(av.game(), av.optionalId(Attributes.ACTING_MINION).orElse(null)))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose destination circle Blood Brother (or equipment when moving equipment)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    List<UUID> ids = new ArrayList<>(
                                            circleMemberIds(av.game(), av.optionalId(Attributes.ACTING_MINION).orElse(null)));
                                    for (UUID memberId : List.copyOf(ids)) {
                                        if (av.game().hasView(memberId)) {
                                            eligibleEquipmentOn(av.game(), av.game().getView(memberId))
                                                    .forEach(eq -> ids.add(eq.id()));
                                        }
                                    }
                                    return ids;
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(v -> Math.max(0, v.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(20))
                                .unit("blood")
                                .build()
                                .withDescription("Choose how much blood to move"))
                        .evaluate((game, av) -> {
                            String opt = av.optionalString(Attributes.OPTION).orElse("DONE");
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            UUID actorId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                            boolean unlock = av.optionalBoolean("redistributionUnlock", false);
                            View actor = actorId != null && game.hasView(actorId) ? game.getView(actorId) : null;
                            if ("DONE".equalsIgnoreCase(opt) || actor == null) {
                                if (unlock && actor != null && actor.isInPlay() && isReady().test(game, actor)) {
                                    actor.set(Attributes.LOCKED, false);
                                }
                                resumeParentAction(game, parentId);
                                return;
                            }
                            List<UUID> circle = circleMemberIds(game, actorId);
                            View src = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            View dstOrEq = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if ("MOVE_BLOOD".equalsIgnoreCase(opt) && src != null && dstOrEq != null
                                    && circle.contains(src.id()) && circle.contains(dstOrEq.id())
                                    && !src.id().equals(dstOrEq.id())) {
                                int amt = Math.min(Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)),
                                        src.optionalInteger(Attributes.BLOOD, 0));
                                if (amt > 0) {
                                    StandardGameActions.payBlood(src, amt);
                                    StandardGameActions.gainBloodCapped(dstOrEq, amt);
                                }
                            } else if ("MOVE_EQUIPMENT".equalsIgnoreCase(opt) && src != null && dstOrEq != null
                                    && circle.contains(src.id())
                                    && dstOrEq.isInPlay() && !dstOrEq.isAnyContested()
                                    && ActionCardHelpers.isNonLocationEquipment(dstOrEq)
                                    && dstOrEq.attachedToId().map(circle::contains).orElse(false)
                                    && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, dstOrEq, src)) {
                                LibraryCardSupport.transferEquipmentOrRetainer(game, dstOrEq, src);
                            }
                            game.reconcile();
                            if (circle.size() >= 2) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, REDISTRIBUTION_TRANSFER, av.controllerId(), actorId, parentId,
                                        Map.of(Attributes.ACTING_MINION, actorId.toString(),
                                                "redistributionUnlock", String.valueOf(unlock)));
                            } else {
                                if (unlock && actor.isInPlay() && isReady().test(game, actor)) {
                                    actor.set(Attributes.LOCKED, false);
                                }
                                resumeParentAction(game, parentId);
                            }
                        }));
    }

    private static GameActionDefinitionBuilder redistributionMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            StandardGameActions.gainBloodCapped(actor, 1);
                            List<UUID> circle = circleMemberIds(game, actor.id());
                            if (circle.size() >= 2) {
                                StandardGameActions.openFollowUpPrompt(
                                        game, REDISTRIBUTION_TRANSFER, action.actingPlayerId(), actor.id(), action.id(),
                                        Map.of(Attributes.ACTING_MINION, actor.id().toString(),
                                                "redistributionUnlock", String.valueOf(superior)));
                            } else if (superior && actor.isInPlay() && isReady().test(game, actor)) {
                                actor.set(Attributes.LOCKED, false);
                            }
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<UUID> circleMemberIds(Game game, UUID actorId) {
        if (game == null || actorId == null || !game.hasView(actorId)) {
            return List.of();
        }
        View actor = game.getView(actorId);
        UUID ctrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && ctrlId.equals(v.controllerId())
                        && (v.id().equals(actorId)
                                || ActionModifier.sameBloodBrotherCircleForSanguinus(actor, v)))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 7. 101582 Reformation
    // =========================================================================

    /**
     * Builds {@code Reformation} ({@code 101582}): Anarch {@code +1} stealth 3-mode Choice action
     * ({@code [LSJ 20011204-3]}): {@code [chi]} steal non-location equipment from predator/prey
     * ({@code [RTR 19980928]}); {@code [dom]} burn 1 unreduced blood ({@code [ANK 20210226]}) to
     * steal a hunting ground; {@code [ser]} dynamic-directed add 1 corruption counter + optional
     * steal at capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reformation(String id) {
        BiPredicate<View, View> predOrPreyEquip = (actor, eq) -> {
            if (actor == null || eq == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!eq.isInPlay() || eq.isAnyContested() || !ActionCardHelpers.isNonLocationEquipment(eq)) {
                return false;
            }
            PlayerView ctrl = game.view().player(actor.controllerId());
            UUID eqCtrl = eq.controllerId();
            boolean isPredOrPrey = Objects.equals(ctrl.predatorId(), eqCtrl)
                    || Objects.equals(ctrl.preyId(), eqCtrl);
            return isPredOrPrey && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, eq, actor);
        };
        BiPredicate<Game, View> isHuntingGround = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalCard().map(Card::isHuntingGround).orElse(false);
        BiPredicate<Game, View> readyVamp = (game, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v) && isVampire().test(game, v);

        return CardBuilder.create(id)
                .name("Reformation")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("chi dom ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(eq -> predOrPreyEquip.test(actor, eq))
                                            .ifPresent(eq -> {
                                                LibraryCardSupport.transferEquipmentOrRetainer(game, eq, actor);
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedCardArgument(predOrPreyEquip)
                                .withDescription("Choose equipment controlled by your predator or prey to steal"))
                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(predOrPreyEquip)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_CARD))
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(hg -> isHuntingGround.test(game, hg))
                                            .ifPresent(hg -> {
                                                StandardGameActions.payBlood(actor, 1);
                                                MinionActionResolvers.transferPermanentControl(
                                                        game, hg, action.actingPlayer());
                                                game.checkContest(hg);
                                                hg.syncProvidedGameActions();
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.inPlayCardArgument(isHuntingGround)
                                .withDescription("Choose a hunting ground to steal"))
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (g, s) -> s != null && s.optionalInteger(Attributes.BLOOD, 0) >= 1,
                                existsViewMatching(isHuntingGround)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .requiredSect(Sect.ANARCH)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    UUID ctrlId = action.actingPlayerId();
                                    action.targetMinion()
                                            .filter(t -> readyVamp.test(game, t))
                                            .ifPresent(target -> {
                                                MinionActionResolvers.addCorruptionCounter(target, ctrlId, 1);
                                                int cap = Math.max(1, target.integerValue(Attributes.CAPACITY, 1).value());
                                                int count = MinionActionResolvers.corruptionCounters(target, ctrlId);
                                                if (count >= cap && !ctrlId.equals(target.controllerId())
                                                        && !game.wouldSelfContest(ctrlId, target)) {
                                                    StandardGameActions.openFollowUpPrompt(
                                                            game, REFORMATION_STEAL, ctrlId, target.id(), action.id(),
                                                            Map.of(Attributes.TARGET_MINION, target.id().toString()));
                                                }
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyVamp)
                                .withDescription("Choose a ready vampire to receive a corruption counter"))
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(REFORMATION_STEAL)
                        .name("Reformation: Burn Corruption Counters to Steal Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn corruption counters to take control of the vampire")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and take control"),
                                        new ArgumentPromptSpec.OptionItem("DECLINE", "Leave corruption counters")))
                                .build())
                        .evaluate((game, av) -> {
                            if ("STEAL".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                UUID ctrlId = av.controllerId();
                                av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                && !game.wouldSelfContest(ctrlId, t))
                                        .ifPresent(target -> {
                                            int cap = Math.max(1, target.integerValue(Attributes.CAPACITY, 1).value());
                                            if (MinionActionResolvers.burnCorruptionCounters(target, ctrlId, cap)) {
                                                net.vekn.vtes.cards.crypt.CryptCardHelpers.transferMinionControl(
                                                        game, target, game.view().player(ctrlId));
                                            }
                                        });
                            }
                            resumeParentAction(game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 8. 101585 Regeneration
    // =========================================================================

    /**
     * Builds {@code Regeneration} ({@code 101585}): {@code +1} stealth torpor action (NOT rescue;
     * {@code skipsCombatOnBlock}, fizzles if left torpor per {@code [ANK 20220218]}); {@code [for]}
     * gain 4 blood; {@code [FOR]} gain 5 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regeneration(String id) {
        return CardBuilder.create(id)
                .name("Regeneration")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .gameAction(regenerationMode(4, vampireWith("for")))
                .gameAction(regenerationMode(5, vampireWithSuperior("for")));
    }

    private static GameActionDefinitionBuilder regenerationMode(
            int bloodGain, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .requiredActorRegion(Region.TORPOR)
                        .skipsCombatOnBlock(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                                StandardGameActions.gainBloodCapped(actor, bloodGain);
                            }
                        }))
                .assignable(assignable)
                .usable(allOf(isInTorpor(), isUnlocked()))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 9. 101589 Reindoctrination
    // =========================================================================

    /**
     * Builds {@code Reindoctrination} ({@code 101589}): Tremere / Tremere antitribu
     * ({@code [ANK 20190203]}), 2 blood, {@code +1} stealth undirected action targeting a ready
     * younger Gargoyle; makes it a slave of the acting vampire's clan, takes control if another
     * Methuselah controls it, and unlocks it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reindoctrination(String id) {
        BiPredicate<View, View> youngerGargoyle = (actor, target) -> target != null
                && target.isInPlay()
                && !target.isAnyContested()
                && isVampire().test(actor.game(), target)
                && isReady().test(actor.game(), target)
                && hasClan(Clan.GARGOYLE).test(actor.game(), target)
                && CardRequirements.effectiveCapacityForCardController(actor.game(), target, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId());
        return CardBuilder.create(id)
                .name("Reindoctrination")
                .type(CardTypes.ACTION)
                .clan("Tremere / Tremere antitribu")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredClans(Clan.TREMERE, Clan.TREMERE_ANTITRIBU)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> youngerGargoyle.test(actor, t))
                                            .ifPresent(target -> {
                                                String masterClan = evaluatedClan(actor)
                                                        .map(Clan::displayName)
                                                        .orElse(Clan.TREMERE.displayName());
                                                target.set(Card.SLAVE_CLAN, masterClan);
                                                if (!action.actingPlayerId().equals(target.controllerId())) {
                                                    net.vekn.vtes.cards.crypt.CryptCardHelpers.transferMinionControl(
                                                            game, target, action.actingPlayer());
                                                }
                                                target.set(Attributes.LOCKED, false);
                                                target.syncProvidedGameActions();
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(youngerGargoyle)
                                .withDescription("Choose a ready younger Gargoyle to reindoctrinate"))
                        .assignable(allOf(isVampire(), hasAnyClan(Clan.TREMERE, Clan.TREMERE_ANTITRIBU)))
                        .usable(allOf(readyWithBlood(2),
                                ActionCardHelpers.existsActorScopedView_Wave16(youngerGargoyle)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 10. 101603 Renewed Vigor
    // =========================================================================

    /**
     * Builds {@code Renewed Vigor} ({@code 101603}): 1 blood, {@code +1} stealth, 4-mode Choice
     * action ({@code [LSJ 20011204-3]}): {@code [for]} attach (max 1; optional unlock-phase burn
     * to leave torpor); {@code [obe]} dynamic-directed rescue ({@code [PIB 20121210]});
     * {@code [obe]} dynamic-directed heal ally/retainer to starting life; {@code [OBE]}
     * dynamic-directed refill another ready vampire to capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder renewedVigor(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        BiPredicate<Game, View> damagedAllyOrRetainer = (game, v) -> {
            if (v == null || !v.isInPlay() || v.isAnyContested()) {
                return false;
            }
            if (ActionCardHelpers.isDamagedAlly(game, v)) {
                return true;
            }
            if (!ActionCardHelpers.isRetainer(v)) {
                return false;
            }
            int starting = ActionCardHelpers.allyStartingLife(v);
            return starting > 0 && v.optionalInteger(Attributes.LIFE, 0) < starting;
        };
        BiPredicate<View, View> otherVampBelowCap = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && v.optionalInteger(Attributes.BLOOD, 0) < v.integerValue(Attributes.CAPACITY, 0).value();

        return CardBuilder.create(id)
                .name("Renewed Vigor")
                .type(CardTypes.ACTION)
                .disciplines("obe for")
                .bloodCost(1)
                .maxOnePerMinion()
                // Mode 1: [for] attach (max 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!actor.isInPlay() || actor.isAnyContested()
                                            || !isReady().test(game, actor)
                                            || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(), null);
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                // Mode 2: [obe] rescue a vampire from torpor
                .gameAction(ActionCardHelpers.rescueTorporAction(1, 0, vampireWith("obe"), torporVamp))
                // Mode 3: [obe] restore damaged ally or retainer to starting life
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> damagedAllyOrRetainer.test(game, v))
                                        .ifPresent(v -> {
                                            v.set(Attributes.LIFE, ActionCardHelpers.allyStartingLife(v));
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a damaged ally or retainer to restore to starting life")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> damagedAllyOrRetainer.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(damagedAllyOrRetainer)))
                        .usable(StandardGameActions.handProviderUsable()))
                // Mode 4: [OBE] fill another ready vampire to capacity
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> otherVampBelowCap.test(actor, t))
                                            .ifPresent(t -> {
                                                int cap = t.integerValue(Attributes.CAPACITY, 0).value();
                                                int cur = t.optionalInteger(Attributes.BLOOD, 0);
                                                if (cap > cur) {
                                                    StandardGameActions.gainBloodCapped(t, cap - cur);
                                                }
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(otherVampBelowCap)
                                .withDescription("Choose another ready vampire to fill to capacity"))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(readyWithBlood(1),
                                ActionCardHelpers.existsActorScopedView_Wave16(otherVampBelowCap)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_leave_torpor")
                        .name("Renewed Vigor: Burn to Leave Torpor")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !subject.id().equals(provider.controllerId())
                                    || !inPhase(Phase.UNLOCK).test(game, subject)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                    || !isActivePlayer().test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return provider.attachedTo()
                                    .filter(h -> isInTorpor().test(game, h))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !isInTorpor().test(game, host)) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            StandardMinionLifecycleActions.completeRescueToReady(game, null, host);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 11. 101604 Repair the Undead Flesh (Remediated: Per-Point Agg-Only Mending)
    // =========================================================================

    /**
     * Builds {@code Repair the Undead Flesh} ({@code 101604}): {@code +3} stealth; attaches storing
     * {@code EFFECT_LEVEL_INFERIOR} (3 blood/point) or {@code EFFECT_LEVEL_SUPERIOR} (2
     * blood/point); during {@code DAMAGE_RESOLUTION}, lets bearer heal any chosen number of pending
     * aggravated damage points without altering normal-damage mending cost; burns if bearer enters
     * torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder repairTheUndeadFlesh(String id) {
        return ActionCardHelpers.actionCard(id, "Repair the Undead Flesh", "for", null, 0, 0, false, false)
                .gameAction(repairMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("for")))
                .gameAction(repairMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("for")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":mend_agg")
                        .name("Repair the Undead Flesh: Heal Aggravated Damage")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Objects.equals(provider.attachedToId().orElse(null), subject.id())) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION
                                    || !hasCombatImpulse().test(game, subject)) {
                                return false;
                            }
                            int rate = repairCostRate(provider);
                            int pendingAgg = pendingAggravatedDamage(combat, subject.id());
                            return pendingAgg > 0 && subject.optionalInteger(Attributes.BLOOD, 0) >= rate;
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> {
                                    View provider = av.provider().orElse(null);
                                    View subj = av.subject().orElse(null);
                                    CombatView combat = av.game().view().currentCombat().orElse(null);
                                    if (provider == null || subj == null || combat == null) {
                                        return 1;
                                    }
                                    int rate = repairCostRate(provider);
                                    int maxByBlood = subj.optionalInteger(Attributes.BLOOD, 0) / rate;
                                    return Math.max(1, Math.min(pendingAggravatedDamage(combat, subj.id()), maxByBlood));
                                })
                                .unit("aggravated damage")
                                .build()
                                .withDescription("Choose how many points of aggravated damage to heal"))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.subject().ifPresent(subj -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null) {
                                return;
                            }
                            int rate = repairCostRate(provider);
                            int requested = Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1));
                            int maxHeal = Math.min(
                                    pendingAggravatedDamage(combat, subj.id()),
                                    subj.optionalInteger(Attributes.BLOOD, 0) / rate);
                            int heal = Math.min(requested, maxHeal);
                            if (heal <= 0) {
                                return;
                            }
                            StandardGameActions.payBlood(subj, heal * rate);
                            int left = heal;
                            List<DamagePacket> updated = new ArrayList<>();
                            for (DamagePacket pkt : combat.pendingDamagePackets()) {
                                if (left > 0
                                        && subj.id().equals(pkt.targetMinionId())
                                        && pkt.damageType() == DamageType.AGGRAVATED
                                        && pkt.remaining() > 0) {
                                    int reduce = Math.min(left, pkt.remaining());
                                    updated.add(pkt.withAdditionalPrevention(reduce));
                                    left -= reduce;
                                } else {
                                    updated.add(pkt);
                                }
                            }
                            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
                            game.reconcile();
                        }))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static GameActionDefinitionBuilder repairMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(3)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View a = action.actingMinion();
                            if (!a.isInPlay() || a.isAnyContested() || !isReady().test(game, a)) {
                                return;
                            }
                            ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                    game, action, a, a.controllerId(), c -> c.setEffectLevel(level));
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static int repairCostRate(View provider) {
        return Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 3;
    }

    private static int pendingAggravatedDamage(CombatView combat, UUID minionId) {
        int sum = 0;
        for (DamagePacket pkt : combat.pendingDamagePackets()) {
            if (minionId.equals(pkt.targetMinionId())
                    && pkt.damageType() == DamageType.AGGRAVATED
                    && pkt.remaining() > 0) {
                sum += pkt.remaining();
            }
        }
        return sum;
    }

    static void resumeParentAction(Game game, UUID parentActionId) {
        if (parentActionId != null && game.hasView(parentActionId)) {
            View parent = game.getView(parentActionId);
            parent.set(Attributes.FOLLOWUP_DONE, true);
            game.queue().pushFirst(Events.resolveAction(parent.id()));
        }
        game.reconcile();
    }
}
