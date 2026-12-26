package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionTokens;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for the 29 previously stubbed Action cards in {@link ActionCardsAtoB}
 * ({@code Ablative Skin} {@code 100008} through {@code Bujo} {@code 100265}).
 */
public final class ActionShard1StubHelpers {

    private ActionShard1StubHelpers() {
    }

    private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }

    private static String encodeUuidCsv(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (UUID id : ids) {
            if (!sb.isEmpty()) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    private static boolean csvContainsId(String csv, UUID id) {
        if (csv == null || csv.isBlank() || id == null) {
            return false;
        }
        String target = id.toString();
        for (String token : csv.split(",")) {
            if (target.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasSubtypeToken(View v, String token) {
        if (v == null || token == null) {
            return false;
        }
        String sub = v.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse(null);
        return sub != null && sub.toLowerCase(Locale.ROOT).contains(token.toLowerCase(Locale.ROOT));
    }

    private static void resumeParentActionAfterFollowUp(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .ifPresent(action -> {
                    action.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().pushFirst(Events.resolveAction(action.id()));
                });
    }

    private static void burnOneBloodOrLife(Game game, View minion) {
        if (minion == null || !minion.isInPlay()) {
            return;
        }
        if (isAlly().test(game, minion) || isImbued().test(game, minion)) {
            int life = minion.optionalInteger(Attributes.LIFE, 0);
            if (life > 1) {
                minion.set(Attributes.LIFE, life - 1);
            } else {
                minion.set(Attributes.LIFE, 0);
                Region dest = isImbued().test(game, minion) ? Region.INCAPACITATED : Region.ASH_HEAP;
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), dest, RegionChangeCause.ZERO_LIFE));
            }
        } else if (minion.optionalInteger(Attributes.BLOOD, 0) > 0) {
            StandardGameActions.payBlood(minion, 1);
        }
    }

    // =========================================================================
    // #4 — 100008 Ablative Skin
    // =========================================================================

    /**
     * Builds {@code Ablative Skin} ({@code 100008}): +1 stealth action; {@code [for]} attach to
     * acting vampire with 3 ablative counters (remove counters in combat to prevent non-aggravated
     * damage; burn at 0 counters); {@code [FOR]} may also prevent aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ablativeSkin(String id) {
        String infPrevId = id + ":inf_prevent";
        String supPrevId = id + ":sup_prevent";
        CombatEffectDefinition.PreventionCallback deductCounters = (game, combat, effectView, packet, prevented) -> {
            if (prevented <= 0) {
                return;
            }
            effectView.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .ifPresent(card -> {
                        int rem = card.optionalInteger(Attributes.COUNTERS, 0) - prevented;
                        if (rem <= 0) {
                            card.set(Attributes.COUNTERS, 0);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        } else {
                            card.set(Attributes.COUNTERS, rem);
                        }
                    });
        };

        return CardBuilder.create(id)
                .name("Ablative Skin")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .usesCounters()
                .combatEffect(CombatEffectDefinition.builder(infPrevId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                        .preventionSpec(DamagePreventionSpec.builder(infPrevId)
                                .amount(3)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(
                                        DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.UNLIMITED)
                                .build())
                        .onPreventedPacket(deductCounters))
                .combatEffect(CombatEffectDefinition.builder(supPrevId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .preventionSpec(DamagePreventionSpec.builder(supPrevId)
                                .amount(3)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.UNLIMITED)
                                .build())
                        .onPreventedPacket(deductCounters))
                .gameAction(ablativeSkinAttachAction(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("for")))
                .gameAction(ablativeSkinAttachAction(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("for")));
    }

    private static GameActionDefinitionBuilder ablativeSkinAttachAction(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> ActionCardHelpers.attachActionCardToView(
                                game, action, action.actingMinion(), card -> {
                                    card.setEffectLevel(level);
                                    card.set(Attributes.COUNTERS, 3);
                                })))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #5 — 100010 Abomination
    // =========================================================================

    /**
     * Builds {@code Abomination} ({@code 100010}): +1 stealth, 1 pool, requires ready non-sterile
     * vampire; burn a ready unlocked werewolf ally you control to enter play as a unique
     * Independent 4-capacity Abomination with {@code [PRO]}, {@code +1} strength, 1 limited
     * additional strike each round, 1 optional maneuver each combat, and a {@code (D)} enter-combat
     * action; move up to 4 blood from acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder abomination(String id) {
        BiPredicate<Game, View> controlledReadyUnlockedWerewolf = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && !v.optionalBoolean(Attributes.LOCKED, false)
                && isAlly().test(game, v)
                && hasSubtypeToken(v, "werewolf");

        return CardBuilder.create(id)
                .name("Abomination")
                .type(CardTypes.ACTION)
                .unique()
                .capacity(4)
                .poolCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    View werewolf = action.targetMinion().orElse(null);
                                    if (card == null || actor == null || werewolf == null
                                            || !controlledReadyUnlockedWerewolf.test(game, werewolf)
                                            || !Objects.equals(actor.controllerId(), werewolf.controllerId())) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, werewolf);
                                    int requestedBlood = Math.max(0, Math.min(4,
                                            action.optionalInteger(Attributes.AMOUNT, 0)));
                                    int moved = Math.min(requestedBlood, actor.optionalInteger(Attributes.BLOOD, 0));
                                    if (moved > 0) {
                                        StandardGameActions.payBlood(actor, moved);
                                    }
                                    card.set(Attributes.CONTROLLER, actor.controllerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 4);
                                    card.set(Attributes.BLOOD, moved);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, Sect.INDEPENDENT.name());
                                    card.set(Attributes.CLAN, Clan.ABOMINATION.displayName());
                                    card.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR);
                                    card.set(Attributes.STRENGTH, 2);
                                    card.moveTo(Region.READY);
                                    card.syncProvidedGameActions();
                                    game.checkContest(card);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked werewolf ally you control to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> Objects.equals(av.controllerId(), v.controllerId())
                                                && controlledReadyUnlockedWerewolf.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood (0 to 4) to move from the acting vampire")
                                .min(0)
                                .max(4)
                                .unit("blood")
                                .build())
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(allOf(
                                readyWithPool(1),
                                (game, actor) -> actor != null && game.views().anyMatch(v ->
                                        Objects.equals(actor.controllerId(), v.controllerId())
                                                && controlledReadyUnlockedWerewolf.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Abomination: Enter Combat with Ready Minion")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                        && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isReady().test(game, v)
                                        && isMinion().test(game, v)
                                        && !Objects.equals(subject.controllerId(), v.controllerId())))));
    }

    // =========================================================================
    // #7 — 100028 Ahrimane Protectorate
    // =========================================================================

    /**
     * Builds {@code Ahrimane Protectorate} ({@code 100028}): Unique, Ahrimane, +1 stealth; put in
     * play and acting Ahrimane may burn 1 blood to unlock at end of action; burn to cause an action
     * directed at an ally or location you control to fail; burn during an action against you to
     * give an Ahrimane you control +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ahrimaneProtectorate(String id) {
        String unlockPromptId = id + ":unlock_prompt";
        GameActionDefinition unlockPrompt = GameActionDefinitionBuilder.create(unlockPromptId)
                .name("Ahrimane Protectorate: Optionally Burn 1 Blood to Unlock")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether this Ahrimane burns 1 blood to unlock")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.YES, "Burn 1 blood to unlock"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.NO, "Stay locked")))
                        .build())
                .evaluate((game, av) -> {
                    if (OptionTokens.YES.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OptionTokens.NO))) {
                        av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(actor -> isReady().test(game, actor)
                                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(actor -> {
                                    StandardGameActions.payBlood(actor, 1);
                                    actor.set(Attributes.LOCKED, false);
                                });
                    }
                    game.reconcile();
                    resumeParentActionAfterFollowUp(game, av);
                })
                .build();

        return CardBuilder.create(id)
                .name("Ahrimane Protectorate")
                .type(CardTypes.ACTION)
                .clan("Ahrimane")
                .unique()
                .providedGameAction(unlockPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                    View actor = action.actingMinion();
                                    if (actor != null && isReady().test(game, actor)
                                            && actor.optionalBoolean(Attributes.LOCKED, false)
                                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                unlockPromptId,
                                                action.actingPlayerId(),
                                                action.actingPlayerId(),
                                                action.id(),
                                                Map.of(Attributes.TARGET_MINION, actor.id().toString()));
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.AHRIMANE))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Ahrimane Protectorate: Burn to Fail Action Against Your Ally or Location")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                notInInterruptWindow(),
                                hasImpulse(),
                                inActionState(
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.MODIFY_ACTION,
                                        ActionState.SELECT_BLOCKERS,
                                        ActionState.BLOCK_ATTEMPT,
                                        ActionState.BLOCKS_DECLINED)))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !(subject instanceof PlayerView ctrl)
                                    || !ctrl.id().equals(provider.controllerId())) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(ActionView::isDirected)
                                    .map(act -> {
                                        View target = act.targetMinion()
                                                .or(act::targetCard)
                                                .orElse(null);
                                        if (target == null || !ctrl.id().equals(target.controllerId())) {
                                            return false;
                                        }
                                        return isAlly().test(game, target)
                                                || target.optionalCard().map(Card::isLocation).orElse(false);
                                    })
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentAction().ifPresent(ActionView::failFromEffect);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Ahrimane Protectorate: Burn for +1 Intercept to Ahrimane")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                notInInterruptWindow(),
                                hasImpulse()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !(subject instanceof PlayerView ctrl)
                                    || !ctrl.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !act.isDirected()
                                    || !Optional.of(ctrl.id()).equals(act.effectiveTargetPlayerId())
                                    || act.stealth() <= act.intercept()) {
                                return false;
                            }
                            return act.blockingMinion()
                                    .filter(b -> ctrl.id().equals(b.controllerId())
                                            && vampireOfClan(Clan.AHRIMANE).test(game, b))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentAction().ifPresent(act -> {
                                act.set(Attributes.INTERCEPT, act.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                act.resetBlockAttemptPasses();
                            });
                        }));
    }

    // =========================================================================
    // #11 — 100068 Anima Gathering
    // =========================================================================

    /**
     * Builds {@code Anima Gathering} ({@code 100068}): +1 stealth, {@code [aus]} attach to acting
     * vampire and choose another minion you control (+2 intercept; {@code [AUS]} also +1 bleed);
     * burn this card if host unlocks while in play; during your unlock phase you may choose not to
     * unlock this minion as normal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder animaGathering(String id) {
        String unlockChoiceId = id + ":unlock_choice";
        return CardBuilder.create(id)
                .name("Anima Gathering")
                .type(CardTypes.ACTION)
                .disciplines("aus")
                .attributeEffect(booleanTrueEffect(
                        Attributes.SKIP_NORMAL_UNLOCK, "Anima Gathering (optional unlock choice)"))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (source == null || blocker == null) {
                            return 0;
                        }
                        return Optional.of(blocker.id()).equals(source.optionalId(Attributes.ANIMA_GATHERING_TARGET))
                                ? 2
                                : 0;
                    }

                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (source == null || actingMinion == null) {
                            return 0;
                        }
                        boolean isSup = Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                source.effectLevel().orElse(null));
                        return isSup && Optional.of(actingMinion.id())
                                .equals(source.optionalId(Attributes.ANIMA_GATHERING_TARGET))
                                ? 1
                                : 0;
                    }
                })
                .gameAction(animaGatheringPlayAction(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("aus")))
                .gameAction(animaGatheringPlayAction(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("aus")))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockChoiceId)
                        .name("Anima Gathering: Choose Whether to Unlock Host as Normal")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn(unlockChoiceId)
                                    || !(subject instanceof PlayerView ctrl)) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null
                                    && host.isInPlay()
                                    && ctrl.id().equals(host.controllerId())
                                    && host.optionalBoolean(Attributes.LOCKED, false);
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to unlock this minion as normal (burning Anima Gathering) or keep it locked")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OptionTokens.KEEP, "Keep locked (do not unlock as normal)"),
                                        new ArgumentPromptSpec.OptionItem(OptionTokens.UNLOCK, "Unlock as normal (burn Anima Gathering)")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(unlockChoiceId);
                            String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.KEEP);
                            if (OptionTokens.UNLOCK.equalsIgnoreCase(choice)) {
                                card.attachedTo()
                                        .filter(View::isInPlay)
                                        .ifPresent(host -> host.set(Attributes.LOCKED, false));
                            }
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder animaGatheringPlayAction(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(chosen ->
                                ActionCardHelpers.attachActionCardToView(game, action, action.actingMinion(), card -> {
                                    card.setEffectLevel(level);
                                    card.set(Attributes.ANIMA_GATHERING_TARGET, chosen.id());
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another minion you control to receive Anima Gathering's bonuses")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && !v.id().equals(actor.id())
                                                && Objects.equals(actor.controllerId(), v.controllerId())
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !v.id().equals(actor.id())
                                && Objects.equals(actor.controllerId(), v.controllerId())
                                && isMinion().test(game, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #13 — 100075 Antithesis
    // =========================================================================

    /**
     * Builds {@code Antithesis} ({@code 100075}): {@code [jud]} Imbued, +3 stealth {@code (D)}
     * action; attach to a non-Sabbat vampire with capacity &lt; 8; attached vampire cannot hunt
     * (if they must hunt, they lock and go to torpor instead); burn during attached vampire's
     * discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder antithesis(String id) {
        return CardBuilder.create(id)
                .name("Antithesis")
                .type(CardTypes.ACTION)
                .disciplines("jud")
                .attributeEffect(booleanTrueEffect(Attributes.CANNOT_HUNT, "Antithesis (cannot hunt)"))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":mandatory_hunt_torpor")
                        .name("Antithesis: Must Hunt -> Lock and Enter Torpor")
                        .use()
                        .mandatory()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && game.view().currentAction().isEmpty()
                                        && game.view().currentGameAction().isEmpty()
                                        && subject != null
                                        && (subject.optionalInteger(Attributes.BLOOD, 0) == 0
                                        && subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                                && !att.isAnyContested()
                                                && att.booleanValue(Attributes.MANDATORY_HUNT_ATTACHED, false).value())
                                        || subject.attachedViews().stream().anyMatch(att -> att.isInPlay()
                                                && !att.isAnyContested()
                                                && att.booleanValue(Attributes.MANDATORY_HUNT_ATTACHED, false).value()))))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.subject()
                                .filter(v -> isReady().test(game, v))
                                .ifPresent(v -> {
                                    v.set(Attributes.LOCKED, true);
                                    game.queue().push(Events.changeMinionRegion(
                                            v.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .name("Antithesis: Burn During Host's Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> src.attachedTo()
                                        .filter(host -> Objects.equals(host.controllerId(), game.view().activePlayerId()))
                                        .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, src)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target, null))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-Sabbat vampire with capacity less than 8")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v)
                                                && !hasSect(Sect.SABBAT).test(av.game(), v)
                                                && CardRequirements.effectiveCapacityForCardController(
                                                        av.game(), v, av.controllerId()) < 8)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(imbuedWith("jud"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && !hasSect(Sect.SABBAT).test(game, v)
                                        && CardRequirements.effectiveCapacityForCardController(
                                                game, v, actor.controllerId()) < 8)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #15 — 100088 Armor of Terra
    // =========================================================================

    /**
     * Builds {@code Armor of Terra} ({@code 100088}): 1 blood, +1 stealth; {@code [tha]} attach to
     * a slave Gargoyle you control (treats aggravated damage as normal; burn if entering torpor;
     * max 1); {@code [vis]} attach to acting Gargoyle; {@code [VIS]} also prevent 1 damage each
     * combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armorOfTerra(String id) {
        String infEffId = id + ":inf_eff";
        String supEffId = id + ":sup_eff";
        BiPredicate<Game, View> eligibleSlaveGargoyle = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.GARGOYLE).test(game, v)
                && isSlave().test(game, v)
                && notHasAttachedCard(id).test(game, v);

        return CardBuilder.create(id)
                .name("Armor of Terra")
                .type(CardTypes.ACTION)
                .disciplines("vis tha")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(infEffId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                        .treatStrikeAggravatedAsNormal(true))
                .combatEffect(CombatEffectDefinition.builder(supEffId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .treatStrikeAggravatedAsNormal(true)
                        .preventionSpec(DamagePreventionSpec.builder(supEffId)
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":burn_on_torpor")
                        .name("Armor of Terra: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Armor of Terra [tha] (Attach to Slave Gargoyle)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> eligibleSlaveGargoyle.test(game, t))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                                game, action, t,
                                                c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a slave Gargoyle you control without Armor of Terra")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> Objects.equals(av.controllerId(), v.controllerId())
                                                && eligibleSlaveGargoyle.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, actor) -> actor != null && game.views().anyMatch(v ->
                                        Objects.equals(actor.controllerId(), v.controllerId())
                                                && eligibleSlaveGargoyle.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        allOf(vampireOfClan(Clan.GARGOYLE), vampireWith("vis")), true))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        allOf(vampireOfClan(Clan.GARGOYLE), vampireWithSuperior("vis")), true));
    }

    // =========================================================================
    // #19 — 100100 Art's Traumatic Essence
    // =========================================================================

    /**
     * Builds {@code Art's Traumatic Essence} ({@code 100100}): +1 stealth {@code (D)} action;
     * {@code [aus]} lock an unlocked minion; {@code [mel]} lock an unlocked minion and burn 1 blood
     * or life; {@code [MEL]} attach to a ready unlocked minion (max 1) and lock them — attached
     * minion burns 1 blood/life on action announcement or block attempt, and during their master
     * phase can lock and burn 1 pool to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder artsTraumaticEssence(String id) {
        BiPredicate<Game, View> readyUnlockedMinion = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isMinion().test(game, v)
                && !v.optionalBoolean(Attributes.LOCKED, false);
        BiPredicate<Game, View> readyUnlockedWithoutAte = allOf(readyUnlockedMinion, notHasAttachedCard(id));

        return CardBuilder.create(id)
                .name("Art's Traumatic Essence")
                .type(CardTypes.ACTION)
                .disciplines("mel aus")
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockAttemptBloodOrLifeCost(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return source != null && candidateBlocker != null
                                && source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":on_announce")
                        .name("Art's Traumatic Essence: Burn 1 Blood or Life on Action Announcement")
                        .onActionDeclared()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .flatMap(View::attachedTo)
                                .ifPresent(host -> game.view().currentAction()
                                        .filter(act -> host.id().equals(act.actingMinionId()))
                                        .ifPresent(act -> burnOneBloodOrLife(game, host)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_master")
                        .name("Art's Traumatic Essence: Lock and Burn 1 Pool to Burn")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                canPayPool(1),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable(providerAttachedToSubject())
                        .evaluate((game, av) -> av.subject().ifPresent(host -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    PlayerView ctrl = game.view().player(host.controllerId());
                                    if (ctrl.pool() >= 1 && !host.optionalBoolean(Attributes.LOCKED, false)) {
                                        host.set(Attributes.LOCKED, true);
                                        StandardGameActions.payPool(game, ctrl, 1);
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                        game.reconcile();
                                    }
                                }))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Art's Traumatic Essence [aus] (Lock Unlocked Minion)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyUnlockedMinion.test(game, t))
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Art's Traumatic Essence [mel] (Lock and Burn 1 Blood/Life)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyUnlockedMinion.test(game, t))
                                        .ifPresent(t -> {
                                            t.set(Attributes.LOCKED, true);
                                            burnOneBloodOrLife(game, t);
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedMinion))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Art's Traumatic Essence [MEL] (Attach and Lock)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyUnlockedWithoutAte.test(game, t))
                                        .ifPresent(t -> {
                                            t.set(Attributes.LOCKED, true);
                                            ActionCardHelpers.attachActionCardToView(game, action, t, null);
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyUnlockedWithoutAte))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyUnlockedWithoutAte)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #20 — 100109 Atonement
    // =========================================================================

    /**
     * Builds {@code Atonement} ({@code 100109}): 2 blood, +1 stealth, requires vampire cap &lt;= 5;
     * attach to acting vampire (+1 intercept; does not lock for blocking a vampire the same age or
     * younger); any vampire can burn as a {@code (D)} action (Ministry gets -1 stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder atonement(String id) {
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("Atonement")
                .type(CardTypes.ACTION)
                .bloodCost(2)
                .attributeEffect(Attributes.INTERCEPT, 1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean shouldSkipBlockerLock(
                            Game game, ActionView action, View source, View blocker) {
                        if (source == null || blocker == null || action == null
                                || !source.attachedToId().map(blocker.id()::equals).orElse(false)) {
                            return false;
                        }
                        View actor = action.actingMinion();
                        return actor != null
                                && isVampire().test(game, actor)
                                && ActionCardHelpers.capacityOf(actor) <= ActionCardHelpers.capacityOf(blocker);
                    }

                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action != null && source != null && actingMinion != null
                                && burnActionId.equals(action.definition().id())
                                && action.optionalId(Attributes.PROVIDER)
                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                .map(source.id()::equals).orElse(false)
                                && hasClan(Clan.MINISTRY).test(game, actingMinion)) {
                            return -1;
                        }
                        return 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(allOf(isVampire(), hasMaxCapacity(5)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Burn Atonement")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .evaluate((game, av) -> av.provider().ifPresent(prov ->
                                game.view().currentAction().ifPresent(act -> {
                                    act.set(Attributes.TARGET_CARD, prov.id());
                                    if (prov.controllerId() != null) {
                                        act.set(Attributes.TARGET_PLAYER, prov.controllerId());
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay()));
    }

    // =========================================================================
    // #21 — 100110 Augur
    // =========================================================================

    /**
     * Builds {@code Augur} ({@code 100110}): {@code [viz]} Imbued, 1 conviction, +1 stealth; look
     * at predator's hand, prey's hand, and top 3 cards of your library; acting Imbued unlocks at
     * end of action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder augur(String id) {
        return CardBuilder.create(id)
                .name("Augur")
                .type(CardTypes.ACTION)
                .disciplines("viz")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView caller = action.actingPlayer();
                                    UUID callerId = caller.id();
                                    if (caller.predator() != null && !caller.predator().isOusted()) {
                                        caller.predator().hand().forEach(
                                                c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, callerId));
                                    }
                                    if (caller.prey() != null && !caller.prey().isOusted()) {
                                        caller.prey().hand().forEach(
                                                c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, callerId));
                                    }
                                    List<CardView> lib = caller.library();
                                    for (int i = 0; i < Math.min(3, lib.size()); i++) {
                                        lib.get(i).set(Attributes.PRIVATE_PEEK_VIEWER, callerId);
                                    }
                                    View actor = action.actingMinion();
                                    if (actor != null && isReady().test(game, actor)) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(imbuedWith("viz"))
                        .usable(allOf(isReadyAndUnlocked(), canPayConviction(1))));
    }

    // =========================================================================
    // #23 — 100128 Baltimore Purge
    // =========================================================================

    /**
     * Builds {@code Baltimore Purge} ({@code 100128}): requires vampire (+1 stealth if Ravnos);
     * attach to acting vampire; during your unlock phase, burn this card and each other Methuselah
     * chooses a ready vampire they control not older than host (or you choose if you control a
     * ready Lasombra), then host and all chosen vampires enter torpor simultaneously.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder baltimorePurge(String id) {
        String choosePromptId = id + ":choose_vampire";
        GameActionDefinition choosePrompt = GameActionDefinitionBuilder.create(choosePromptId)
                .name("Baltimore Purge: Choose Ready Vampire to Enter Torpor")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire of eligible capacity to go to torpor")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            UUID ownerPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(av.controllerId());
                            int maxCap = av.game().view().optionalInteger(Attributes.BALTIMORE_PURGE_MAX_CAP, 0);
                            return baltimoreEligibleVampires(av.game(), ownerPid, maxCap).stream()
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .ifPresent(vid -> appendBaltimoreTorporTarget(game, vid));
                    advanceBaltimorePurgeQueue(game, choosePromptId);
                })
                .build();

        return CardBuilder.create(id)
                .name("Baltimore Purge")
                .type(CardTypes.ACTION)
                .providedGameAction(choosePrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth((game, action) -> hasClan(Clan.RAVNOS)
                                        .test(game, action.actingMinion()) ? 1 : 0)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_purge")
                        .name("Baltimore Purge: Burn and Send Vampires to Torpor")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView ctrl
                                && provider.attachedTo()
                                .map(host -> ctrl.id().equals(host.controllerId()))
                                .orElse(false))
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    View host = card.attachedTo().orElse(null);
                                    PlayerView ctrl = game.view().player(av.controllerId());
                                    int maxCap = host != null ? ActionCardHelpers.capacityOf(host) : 0;
                                    StandardGameActions.burnPermanentToAshHeap(game, card);

                                    game.view().set(Attributes.BALTIMORE_PURGE_TORPOR_TARGETS, (String) null);
                                    if (host != null && isReady().test(game, host)) {
                                        appendBaltimoreTorporTarget(game, host.id());
                                    }
                                    game.view().set(Attributes.BALTIMORE_PURGE_MAX_CAP, maxCap);
                                    boolean hasReadyLasombra = game.views().anyMatch(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && isReady().test(game, v)
                                            && isVampire().test(game, v)
                                            && hasClan(Clan.LASOMBRA).test(game, v)
                                            && ctrl.id().equals(v.controllerId()));
                                    game.view().set(Attributes.BALTIMORE_PURGE_CHOOSER,
                                            hasReadyLasombra ? ctrl.id() : null);

                                    List<UUID> promptQueue = new ArrayList<>();
                                    PlayerView cur = ctrl.prey();
                                    Set<UUID> visited = new HashSet<>();
                                    visited.add(ctrl.id());
                                    while (cur != null && visited.add(cur.id())) {
                                        if (!cur.isOusted()) {
                                            List<View> elig = baltimoreEligibleVampires(game, cur.id(), maxCap);
                                            if (elig.size() == 1) {
                                                appendBaltimoreTorporTarget(game, elig.getFirst().id());
                                            } else if (elig.size() > 1) {
                                                promptQueue.add(cur.id());
                                            }
                                        }
                                        cur = cur.prey();
                                    }
                                    game.view().set(Attributes.BALTIMORE_PURGE_QUEUE,
                                            promptQueue.isEmpty() ? null : encodeUuidCsv(promptQueue));
                                    advanceBaltimorePurgeQueue(game, choosePromptId);
                                })));
    }

    private static List<View> baltimoreEligibleVampires(Game game, UUID playerId, int maxCap) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && playerId.equals(v.controllerId())
                        && ActionCardHelpers.capacityOf(v) <= maxCap)
                .toList();
    }

    private static void appendBaltimoreTorporTarget(Game game, UUID vampId) {
        List<UUID> list = new ArrayList<>(ActionCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.BALTIMORE_PURGE_TORPOR_TARGETS).orElse("")));
        if (!list.contains(vampId)) {
            list.add(vampId);
            game.view().set(Attributes.BALTIMORE_PURGE_TORPOR_TARGETS, encodeUuidCsv(list));
        }
    }

    private static void advanceBaltimorePurgeQueue(Game game, String promptId) {
        List<UUID> queue = new ArrayList<>(ActionCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.BALTIMORE_PURGE_QUEUE).orElse("")));
        int maxCap = game.view().optionalInteger(Attributes.BALTIMORE_PURGE_MAX_CAP, 0);
        UUID overrideChooser = game.view().optionalId(Attributes.BALTIMORE_PURGE_CHOOSER).orElse(null);
        while (!queue.isEmpty()) {
            UUID targetPid = queue.removeFirst();
            game.view().set(Attributes.BALTIMORE_PURGE_QUEUE,
                    queue.isEmpty() ? null : encodeUuidCsv(queue));
            List<View> elig = baltimoreEligibleVampires(game, targetPid, maxCap);
            if (elig.isEmpty()) {
                continue;
            }
            if (elig.size() == 1) {
                appendBaltimoreTorporTarget(game, elig.getFirst().id());
                continue;
            }
            UUID chooserId = overrideChooser != null ? overrideChooser : targetPid;
            StandardGameActions.openFollowUpPrompt(
                    game,
                    promptId,
                    chooserId,
                    chooserId,
                    null,
                    Map.of(Attributes.TARGET_PLAYER, targetPid.toString()));
            return;
        }
        // All choices collected -> send all recorded ready vampires to torpor simultaneously ([LSJ 20050111]).
        List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                game.view().optionalString(Attributes.BALTIMORE_PURGE_TORPOR_TARGETS).orElse(""));
        game.view().set(Attributes.BALTIMORE_PURGE_TORPOR_TARGETS, (String) null);
        game.view().set(Attributes.BALTIMORE_PURGE_MAX_CAP, (String) null);
        game.view().set(Attributes.BALTIMORE_PURGE_CHOOSER, (UUID) null);
        for (UUID vid : targets) {
            if (game.hasView(vid)) {
                View v = game.getView(vid);
                if (isReady().test(game, v)) {
                    game.queue().push(Events.changeMinionRegion(
                            vid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                }
            }
        }
    }

    // =========================================================================
    // #24 — 100129 Bamba
    // =========================================================================

    /**
     * Builds {@code Bamba} ({@code 100129}): 1 blood, +1 stealth, requires non-sterile Laibon cap
     * &gt;= 4; enters play as a 1-capacity non-unique Laibon of the same clan (cannot act this
     * turn); if acting Laibon is a Magaji, optionally search library/hand/ash heap for 1 Master:
     * Discipline card to play on this vampire (paying normal cost) and optionally move 1 blood from
     * that Magaji to this Laibon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bamba(String id) {
        String magajiPromptId = id + ":magaji_setup";
        GameActionDefinition magajiPrompt = GameActionDefinitionBuilder.create(magajiPromptId)
                .name("Bamba: Magaji Optional Discipline Card and Blood Transfer")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 1 Master: Discipline card from your library, hand, or ash heap")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY, Region.HAND, Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            return av.game().views()
                                    .filter(v -> ctrl.id().equals(v.controllerId()))
                                    .filter(v -> {
                                        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                                        return r == Region.LIBRARY || r == Region.HAND || r == Region.ASH_HEAP;
                                    })
                                    .filter(StandardGameActions::isDisciplineCard)
                                    .filter(v -> v.optionalCard()
                                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST) <= ctrl.pool())
                                            .orElse(false))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to move 1 blood from the acting Magaji to Bamba")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.YES, "Move 1 blood to Bamba"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.NO, "Do not move blood")))
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View bamba = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    View magaji = av.optionalId(Attributes.ACTING_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (bamba != null && bamba.isInPlay()) {
                        av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(StandardGameActions::isDisciplineCard)
                                .ifPresent(disc -> {
                                    Region prevReg = disc.optionalEnum(Attributes.REGION, Region.class, null);
                                    int poolCost = disc.optionalCard()
                                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                            .orElse(0);
                                    if (ctrl.pool() >= poolCost) {
                                        if (poolCost > 0) {
                                            StandardGameActions.payPool(game, ctrl, poolCost);
                                        }
                                        disc.set(Attributes.CONTROLLER, ctrl.id());
                                        disc.set(Attributes.LOCKED, false);
                                        disc.moveTo(Region.IN_PLAY);
                                        bamba.attachView(disc);
                                        disc.syncProvidedGameActions();
                                        ctrl.reconcile();
                                        if (prevReg == Region.LIBRARY) {
                                            ctrl.shuffle(ctrl.library());
                                        } else if (prevReg == Region.HAND) {
                                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                        }
                                    }
                                });
                        game.reconcile();
                        if (OptionTokens.YES.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OptionTokens.NO))
                                && magaji != null && magaji.isInPlay()
                                && magaji.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                            StandardGameActions.payBlood(magaji, 1);
                            StandardGameActions.gainBloodCapped(bamba, 1);
                        }
                    }
                    game.reconcile();
                    resumeParentActionAfterFollowUp(game, av);
                })
                .build();

        return CardBuilder.create(id)
                .name("Bamba")
                .type(CardTypes.ACTION)
                .capacity(1)
                .bloodCost(1)
                .providedGameAction(magajiPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String clan = actor.get(Card.CLAN);
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, Sect.LAIBON.name());
                                    if (clan != null && !clan.isBlank()) {
                                        card.set(Attributes.CLAN, clan);
                                    }
                                    card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    card.moveTo(Region.READY);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();

                                    if (vampireWithTitle(Title.MAGAJI).test(game, actor)) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                magajiPromptId,
                                                action.actingPlayerId(),
                                                action.actingPlayerId(),
                                                action.id(),
                                                Map.of(
                                                        Attributes.TARGET_MINION, card.id().toString(),
                                                        Attributes.ACTING_MINION, actor.id().toString()));
                                    }
                                }))
                        .assignable(allOf(
                                vampireOfSect(Sect.LAIBON),
                                isNonSterile(),
                                hasMinCapacity(4)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #25 — 100134 Barrenness
    // =========================================================================

    /**
     * Builds {@code Barrenness} ({@code 100134}): +1 stealth {@code (D)} action, burn option;
     * {@code [mal]} attach to a vampire (sterile, -2 capacity to minimum of 1) and unlock acting
     * vampire; {@code [MAL]} burn a vampire whose capacity is 1 (factoring Orun before min-1 clamp
     * per {@code [ANK 20180719-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder barrenness(String id) {
        AttributeEffect minOneMinusTwoCap = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                if (current == null || current.value() == null) {
                    return current;
                }
                try {
                    int val = Integer.parseInt(current.value().trim());
                    return current.alter(Integer.toString(Math.max(1, val - 2)), "Barrenness (-2 capacity, min 1)");
                } catch (NumberFormatException ignored) {
                    return current;
                }
            }
        };

        return CardBuilder.create(id)
                .name("Barrenness")
                .type(CardTypes.ACTION)
                .disciplines("mal")
                .burnOption()
                .attributeEffect(booleanTrueEffect(Card.STERILE, "Barrenness (sterile)"))
                .attributeEffect(minOneMinusTwoCap)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Barrenness [mal] (Attach Sterile & -2 Capacity)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.targetMinion()
                                            .filter(t -> t.isInPlay() && isVampire().test(game, t))
                                            .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                                    game, action, t, null));
                                    View actor = action.actingMinion();
                                    if (actor != null && isReady().test(game, actor)) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to receive Barrenness")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("mal"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isVampire())))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Barrenness [MAL] (Burn Capacity 1 Vampire)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> t.isInPlay()
                                                && isVampire().test(game, t)
                                                && effectiveBarrennessCapacity(game, t, action.actingPlayerId()) == 1)
                                        .ifPresent(t -> game.queue().push(Events.changeMinionRegion(
                                                t.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity 1 to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v)
                                                && effectiveBarrennessCapacity(av.game(), v, av.controllerId()) == 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("mal"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && effectiveBarrennessCapacity(game, v, actor.controllerId()) == 1))));
    }

    private static int effectiveBarrennessCapacity(Game game, View vampire, UUID actingControllerId) {
        // [ANK 20180719-1]: Add Orun (+2 per Orun against opponent on Laibon) and subtract capacity
        // modifiers (such as Barrenness -2) before clamping to minimum of 1.
        int basePrinted = vampire.optionalInteger(Attributes.CAPACITY,
                vampire.optionalCard()
                        .map(c -> ActionCardHelpers.parseInt(c.get(Card.CAPACITY), 0))
                        .orElse(0));
        long barrennessCount = vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "100134".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        if (barrennessCount == 0) {
            return CardRequirements.effectiveCapacityForCardController(game, vampire, actingControllerId);
        }
        int otherCapDelta = vampire.integerValue(Attributes.CAPACITY, basePrinted).value()
                - Math.max(1, basePrinted - (int) (2 * barrennessCount));
        int orunBonus = 0;
        if (actingControllerId != null
                && !Objects.equals(actingControllerId, vampire.controllerId())
                && hasSect(Sect.LAIBON).test(game, vampire)) {
            int oruns = (int) vampire.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, att)
                            && "101331".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
            orunBonus = 2 * oruns;
        }
        return Math.max(1, basePrinted - (int) (2 * barrennessCount) + otherCapDelta + orunBonus);
    }

    // =========================================================================
    // #26 — 100142 Bauble
    // =========================================================================

    /**
     * Builds {@code Bauble} ({@code 100142}): 2 blood, +1 stealth; {@code [vic]} attach to acting
     * vampire (cannot act, block, or vote), search library for a non-unique non-location equipment
     * card and put on another minion you control; controller can burn Bauble and that equipment
     * during unlock phase or after that minion leaves controlled region ({@code [VIC]} at any time).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bauble(String id) {
        String searchPromptId = id + ":search_equip";
        GameActionDefinition searchPrompt = GameActionDefinitionBuilder.create(searchPromptId)
                .name("Bauble: Search Library for Non-Unique Non-Location Equipment")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 1 non-unique non-location equipment card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                .filter(ActionShard1StubHelpers::isNonUniqueNonLocationEquipment)
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View recipient = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    View bauble = av.optionalId(Attributes.SOURCE_CARD)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(eq -> recipient != null && recipient.isInPlay()
                                    && eq.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                    && isNonUniqueNonLocationEquipment(eq))
                            .ifPresent(eq -> {
                                eq.set(Attributes.CONTROLLER, recipient.controllerId());
                                eq.moveTo(Region.IN_PLAY);
                                recipient.attachView(eq);
                                eq.syncProvidedGameActions();
                                if (bauble != null && bauble.isInPlay()) {
                                    bauble.set(Attributes.BAUBLE_EQUIPMENT, eq.id());
                                    bauble.set(Attributes.BAUBLE_EQUIPPED_MINION, recipient.id());
                                }
                            });
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                    game.reconcile();
                    resumeParentActionAfterFollowUp(game, av);
                })
                .build();

        return CardBuilder.create(id)
                .name("Bauble")
                .type(CardTypes.ACTION)
                .disciplines("vic")
                .bloodCost(2)
                .attributeEffect(booleanTrueEffect(Attributes.CANNOT_ACT, "Bauble (cannot act)"))
                .attributeEffect(booleanTrueEffect(Attributes.CANNOT_BLOCK, "Bauble (cannot block)"))
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public boolean isMinionForbiddenFromVoting(
                            Game game, ReferendumView referendum, View source, View minion) {
                        return source != null && minion != null
                                && source.attachedToId().map(minion.id()::equals).orElse(false);
                    }
                })
                .providedGameAction(searchPrompt)
                .gameAction(baublePlayAction(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("vic"), searchPromptId))
                .gameAction(baublePlayAction(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("vic"), searchPromptId))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_pair")
                        .name("Bauble: Burn Bauble and Chosen Equipment")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !game.view().currentGameAction().isEmpty()
                                    || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                    || game.view().currentWindow() == GameWindow.PAY_COST
                                    || !(subject instanceof PlayerView ctrl)
                                    || !ctrl.id().equals(provider.controllerId())) {
                                return false;
                            }
                            // [RTR 20080808]: Cannot be burned if target equipment is not in play.
                            View eq = provider.optionalId(Attributes.BAUBLE_EQUIPMENT)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (eq == null || !eq.isInPlay()) {
                                return false;
                            }
                            boolean isSup = Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                    provider.effectLevel().orElse(null));
                            if (isSup) {
                                return true;
                            }
                            boolean inOwnUnlock = game.view().phase() == Phase.UNLOCK
                                    && ctrl.id().equals(game.view().activePlayerId());
                            boolean minionLeft = provider.optionalBoolean(Attributes.BAUBLE_LEFT_CONTROLLED, false)
                                    || provider.optionalId(Attributes.BAUBLE_EQUIPPED_MINION)
                                    .map(mid -> !game.hasView(mid)
                                            || !game.getView(mid).isInPlay()
                                            || !ctrl.id().equals(game.getView(mid).controllerId()))
                                    .orElse(false);
                            return inOwnUnlock || minionLeft;
                        })
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(bauble -> {
                                    View eq = bauble.optionalId(Attributes.BAUBLE_EQUIPMENT)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (eq == null || !eq.isInPlay()) {
                                        return;
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, bauble);
                                    StandardGameActions.burnPermanentToAshHeap(game, eq);
                                    game.reconcile();
                                })));
    }

    private static boolean isNonUniqueNonLocationEquipment(View v) {
        return v != null && v.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE))
                        && !c.isUnique()
                        && !c.isLocation())
                .orElse(false);
    }

    private static GameActionDefinitionBuilder baublePlayAction(
            String level, BiPredicate<Game, View> assignable, String searchPromptId) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            View recipient = action.targetMinion().orElse(null);
                            ActionCardHelpers.attachActionCardToView(
                                    game, action, action.actingMinion(), card -> card.setEffectLevel(level));
                            View bauble = action.sourceCard().orElse(null);
                            PlayerView ctrl = action.actingPlayer();
                            if (recipient != null && recipient.isInPlay() && bauble != null) {
                                boolean anyInLib = ctrl.library().stream()
                                        .anyMatch(ActionShard1StubHelpers::isNonUniqueNonLocationEquipment);
                                if (anyInLib) {
                                    StandardGameActions.openFollowUpPrompt(
                                            game,
                                            searchPromptId,
                                            ctrl.id(),
                                            ctrl.id(),
                                            action.id(),
                                            Map.of(
                                                    Attributes.TARGET_MINION, recipient.id().toString(),
                                                    Attributes.SOURCE_CARD, bauble.id().toString()));
                                } else {
                                    ctrl.shuffle(ctrl.library());
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready minion you control to receive the equipment")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && !v.id().equals(actor.id())
                                                && Objects.equals(actor.controllerId(), v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        readyWithBlood(2),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !v.id().equals(actor.id())
                                && Objects.equals(actor.controllerId(), v.controllerId())
                                && isReady().test(game, v)
                                && isMinion().test(game, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #27 — 100147 The Becoming
    // =========================================================================

    /**
     * Builds {@code The Becoming} ({@code 100147}): 2 blood, +1 stealth, requires non-sterile
     * vampire; enters play as a 0-capacity non-unique vampire of same clan and sect (cannot act
     * this turn); put up to 3 Master: Discipline cards from hand onto it and move up to 1 blood
     * from acting vampire; burn if it has no capacity-increasing Discipline cards (becomes
     * 1-capacity if moved to uncontrolled per {@code [LSJ 20090625]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBecoming(String id) {
        String setupPromptId = id + ":setup";
        GameActionDefinition setupPrompt = GameActionDefinitionBuilder.create(setupPromptId)
                .name("The Becoming: Attach Up to 3 Discipline Cards and Move Up to 1 Blood")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to 3 Master: Discipline cards from your hand to put on this vampire")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 3)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose how much blood (0 or 1) to move from the acting vampire")
                        .min(0)
                        .max(1)
                        .unit("blood")
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    View newVamp = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    View actor = av.optionalId(Attributes.ACTING_MINION)
                            .filter(game::hasView).map(game::getView).orElse(null);
                    if (newVamp == null || !newVamp.isInPlay()) {
                        return;
                    }
                    List<UUID> discIds = ActionCardHelpers.parseUuidCsv(
                            av.optionalString(Attributes.TARGET_CARD).orElse(""));
                    boolean movedFromHand = false;
                    for (UUID cid : discIds) {
                        if (!game.hasView(cid)) {
                            continue;
                        }
                        View dc = game.getView(cid);
                        if (dc.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && ctrl.id().equals(dc.controllerId())
                                && dc.optionalCard().map(Card::isDisciplineMaster).orElse(false)) {
                            dc.set(Attributes.CONTROLLER, ctrl.id());
                            dc.set(Attributes.LOCKED, false);
                            dc.moveTo(Region.IN_PLAY);
                            newVamp.attachView(dc);
                            dc.syncProvidedGameActions();
                            movedFromHand = true;
                        }
                    }
                    ctrl.reconcile();
                    game.reconcile();
                    int moveBlood = Math.max(0, Math.min(1, av.optionalInteger(Attributes.AMOUNT, 0)));
                    if (moveBlood > 0 && actor != null && actor.isInPlay()
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(actor, 1);
                        StandardGameActions.gainBloodCapped(newVamp, 1);
                    }
                    if (movedFromHand) {
                        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    }
                    if (newVamp.integerValue(Attributes.CAPACITY, 0).value() <= 0) {
                        newVamp.burn(Region.ASH_HEAP);
                        game.reconcile();
                    }
                    resumeParentActionAfterFollowUp(game, av);
                })
                .build();

        return CardBuilder.create(id)
                .name("The Becoming")
                .type(CardTypes.ACTION)
                .bloodCost(2)
                .providedGameAction(setupPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String clan = actor.get(Card.CLAN);
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 0);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, sect.name());
                                    if (clan != null && !clan.isBlank()) {
                                        card.set(Attributes.CLAN, clan);
                                    }
                                    card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    card.moveTo(Region.READY);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();

                                    boolean hasDiscInHand = action.actingPlayer().hand().stream()
                                            .anyMatch(c -> c.optionalCard().map(Card::isDisciplineMaster).orElse(false));
                                    if (hasDiscInHand) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                setupPromptId,
                                                action.actingPlayerId(),
                                                action.actingPlayerId(),
                                                action.id(),
                                                Map.of(
                                                        Attributes.TARGET_MINION, card.id().toString(),
                                                        Attributes.ACTING_MINION, actor.id().toString()));
                                    } else {
                                        card.burn(Region.ASH_HEAP);
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #29 — 100155 Bestow Vigor
    // =========================================================================

    /**
     * Builds {@code Bestow Vigor} ({@code 100155}): 1 blood, +1 stealth; {@code [for]} play on a
     * vampire you control and unlock acting vampire (minion may play combat cards requiring
     * Fortitude as a vampire with basic {@code [for]}; burn at the end of your next turn);
     * {@code [FOR]} play on an ally you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bestowVigor(String id) {
        return CardBuilder.create(id)
                .name("Bestow Vigor")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .bloodCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":turn_end_burn")
                        .name("Bestow Vigor: Burn at End of Controller's Next Turn")
                        .onTurnEnd()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    if (Objects.equals(card.controllerId(), game.view().activePlayerId())) {
                                        int rem = card.optionalInteger(Attributes.BESTOW_VIGOR_REMAINING_TURNS, 1) - 1;
                                        if (rem <= 0) {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        } else {
                                            card.set(Attributes.BESTOW_VIGOR_REMAINING_TURNS, rem);
                                        }
                                    }
                                })))
                .gameAction(bestowVigorAction(vampireWith("for"), isVampire(), "vampire"))
                .gameAction(bestowVigorAction(vampireWithSuperior("for"), isAlly(), "ally"));
    }

    private static GameActionDefinitionBuilder bestowVigorAction(
            BiPredicate<Game, View> assignable, BiPredicate<Game, View> targetType, String label) {
        return GameActionDefinitionBuilder.create()
                .name("Bestow Vigor (Attach to Controlled " + label + ")")
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            int initialTurns = Objects.equals(action.actingPlayerId(), game.view().activePlayerId())
                                    ? 2
                                    : 1;
                            action.targetMinion()
                                    .filter(t -> t.isInPlay()
                                            && Objects.equals(action.actingPlayerId(), t.controllerId())
                                            && targetType.test(game, t))
                                    .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                            game, action, t,
                                            c -> c.set(Attributes.BESTOW_VIGOR_REMAINING_TURNS, initialTurns)));
                            View actor = action.actingMinion();
                            if (actor != null && isReady().test(game, actor)) {
                                actor.set(Attributes.LOCKED, false);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a " + label + " you control to receive Bestow Vigor")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && Objects.equals(av.controllerId(), v.controllerId())
                                        && targetType.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        readyWithBlood(1),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && Objects.equals(actor.controllerId(), v.controllerId())
                                && targetType.test(game, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #30 — 100159 Big Game
    // =========================================================================

    /**
     * Builds {@code Big Game} ({@code 100159}): do not replace until after this action; {@code (D)}
     * enter combat with a ready minion controlled by another Methuselah; if that minion is Red
     * List, acting minion gets an optional maneuver or press in that combat and unlocks at end of
     * action if still ready ({@code [ANK 20180518]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bigGame(String id) {
        String redListBonusId = id + ":red_list_bonus";
        return CardBuilder.create(id)
                .name("Big Game")
                .type(CardTypes.ACTION)
                .combatEffect(CombatEffectDefinition.builder(redListBonusId)
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .combatCarryovers((game, action) -> {
                                    boolean targetRedList = action.targetMinion()
                                            .map(t -> isRedList().test(game, t))
                                            .orElse(false);
                                    if (targetRedList) {
                                        action.set("bigGameRedListUnlock", true);
                                        return List.of(CombatCarryoverSpec.onEnterCombat(
                                                CombatCarryoverSpec.Target.ACTING_MINION, redListBonusId));
                                    }
                                    return List.of();
                                })
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .onPostCombat((game, combat, parentAction) -> {
                                    if (parentAction.optionalBoolean("bigGameRedListUnlock", false)) {
                                        View actor = parentAction.actingMinion();
                                        if (actor != null
                                                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                    }
                                }))
                        .delayReplacementAfterAction()
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked()));
    }

    // =========================================================================
    // #32 — 100167 Black Hand Emissary
    // =========================================================================

    /**
     * Builds {@code Black Hand Emissary} ({@code 100167}): Unique, 1 pool, +1 stealth, requires
     * ready Seraph; put on a ready Black Hand vampire (+X votes where X is ready Black Hand
     * vampires you control); any Seraph may move this card to a ready Black Hand vampire as a +1
     * stealth {@code (D)} action directed at the controller of this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackHandEmissary(String id) {
        BiPredicate<Game, View> readyBhVampire = allOf(isReady(), isVampire(), isBlackHand());
        String moveActionId = id + ":move";
        return CardBuilder.create(id)
                .name("Black Hand Emissary")
                .type(CardTypes.ACTION)
                .unique()
                .poolCost(1)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (source == null || minion == null
                                || !source.attachedToId().map(minion.id()::equals).orElse(false)
                                || !readyBhVampire.test(game, minion)) {
                            return 0;
                        }
                        UUID cardCtrlId = source.controllerId();
                        return (int) game.views()
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && Objects.equals(cardCtrlId, v.controllerId())
                                        && readyBhVampire.test(game, v))
                                .count();
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyBhVampire.test(game, t))
                                        .ifPresent(t -> action.sourceCard().ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            t.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.checkContest(card);
                                            game.reconcile();
                                        }))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyBhVampire))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(readyWithPool(1), existsViewMatching(readyBhVampire)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(moveActionId)
                        .name("Black Hand Emissary: Move to Ready Black Hand Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(moveActionId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View card = ActionCardHelpers.findActionSource(game, action).orElse(null);
                                    View dest = action.targetMinion().orElse(null);
                                    if (card != null && card.isInPlay() && dest != null
                                            && readyBhVampire.test(game, dest)) {
                                        dest.attachView(card);
                                        card.syncProvidedGameActions();
                                        game.reconcile();
                                    }
                                }))
                        .evaluate((game, av) -> av.provider().ifPresent(prov ->
                                game.view().currentAction().ifPresent(act -> {
                                    if (prov.controllerId() != null) {
                                        act.set(Attributes.TARGET_PLAYER, prov.controllerId());
                                    }
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyBhVampire))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyBhVampire)))
                        .usable(providerInPlay()));
    }

    // =========================================================================
    // #36 — 100179 Blessed Audience
    // =========================================================================

    /**
     * Builds {@code Blessed Audience} ({@code 100179}): {@code [aus]} {@code (D)} lock X-1 allies
     * or younger vampires controlled by predator and/or prey (where X is acting vampire's
     * capacity); {@code [mel]} as {@code [aus]} with +1 stealth; {@code [MEL]} as {@code [mel]},
     * and acting vampire may pay +1 blood per +1 effective capacity boost chosen on announcement.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessedAudience(String id) {
        return CardBuilder.create(id)
                .name("Blessed Audience")
                .type(CardTypes.ACTION)
                .disciplines("mel aus")
                .bloodCost("X")
                .gameAction(blessedAudienceAction(vampireWith("aus"), 0, false))
                .gameAction(blessedAudienceAction(vampireWith("mel"), 1, false))
                .gameAction(blessedAudienceAction(vampireWithSuperior("mel"), 1, true));
    }

    private static List<View> blessedAudienceEligibleMinions(Game game, View actor, int capBoost) {
        if (game == null || actor == null || actor.controllerId() == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        UUID predId = ctrl.predator() != null && !ctrl.predator().isOusted() ? ctrl.predator().id() : null;
        UUID preyId = ctrl.prey() != null && !ctrl.prey().isOusted() ? ctrl.prey().id() : null;
        int effectiveActorCap = ActionCardHelpers.capacityOf(actor) + Math.max(0, capBoost);
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && (Objects.equals(v.controllerId(), predId) || Objects.equals(v.controllerId(), preyId))
                        && (isAlly().test(game, v)
                        || (isVampire().test(game, v)
                        && CardRequirements.effectiveCapacityForCardController(game, v, ctrl.id()) < effectiveActorCap)))
                .toList();
    }

    private static GameActionDefinitionBuilder blessedAudienceAction(
            BiPredicate<Game, View> assignable, int stealth, boolean superiorBoost) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            for (UUID tid : targets) {
                                if (game.hasView(tid)) {
                                    View t = game.getView(tid);
                                    if (isReady().test(game, t)) {
                                        t.set(Attributes.LOCKED, true);
                                    }
                                }
                            }
                        }))
                .assignable(assignable);
        if (superiorBoost) {
            b.variableBloodCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                    .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                            .description("Choose extra blood to burn for +1 capacity per blood")
                            .min(0)
                            .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                            .unit("blood")
                            .build());
        } else {
            b.variableBloodCost((game, av) -> 0);
        }
        b.argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .description("Choose up to X-1 allies or younger vampires controlled by your predator and/or prey")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 15)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    int boost = superiorBoost ? av.optionalInteger(Attributes.AMOUNT, 0) : 0;
                    return blessedAudienceEligibleMinions(av.game(), actor, boost).stream()
                            .map(View::id)
                            .toList();
                })
                .validator((av, chosen) -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return false;
                    }
                    int boost = superiorBoost ? av.optionalInteger(Attributes.AMOUNT, 0) : 0;
                    int maxTargets = Math.max(0, ActionCardHelpers.capacityOf(actor) + boost - 1);
                    return !chosen.isEmpty() && chosen.size() <= maxTargets;
                })
                .build())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            int maxBoost = superiorBoost ? actor.optionalInteger(Attributes.BLOOD, 0) : 0;
                            int maxTargets = ActionCardHelpers.capacityOf(actor) + maxBoost - 1;
                            return maxTargets >= 1
                                    && !blessedAudienceEligibleMinions(game, actor, maxBoost).isEmpty();
                        }));
        return b;
    }

    // =========================================================================
    // #37 — 100182 Blessing of Chaos
    // =========================================================================

    /**
     * Builds {@code Blessing of Chaos} ({@code 100182}): 1 blood, +1 stealth; {@code [dem]} attach
     * to acting vampire (opposing vampires in combat cannot play {@code dem}/{@code chi}/{@code dom}/{@code pre}
     * cards; if host attempts to block, acting vampire cannot play {@code dem}/{@code chi}/{@code dom}/{@code pre}
     * modifiers until end of action per {@code [LSJ 20080818]}); {@code [DEM]} minions also cannot
     * perform {@code dem}/{@code chi}/{@code dom}/{@code pre} actions directed at host.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingOfChaos(String id) {
        return CardBuilder.create(id)
                .name("Blessing of Chaos")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .bloodCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (action == null || source == null || !action.isDirected()
                                || !Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(source.effectLevel().orElse(null))) {
                            return Optional.empty();
                        }
                        UUID hostId = source.attachedToId().orElse(null);
                        if (hostId == null || !Optional.of(hostId).equals(action.targetMinionId())) {
                            return Optional.empty();
                        }
                        boolean reqChaosDisc = action.optionalCardId()
                                .map(cid -> {
                                    try {
                                        Card c = game.cards().byId(cid);
                                        return c != null && (c.get(Disciplines.DEMENTATION) != null
                                                || c.get(Disciplines.CHIMERSTRY) != null
                                                || c.get(Disciplines.DOMINATE) != null
                                                || c.get(Disciplines.PRESENCE) != null);
                                    } catch (RuntimeException ignored) {
                                        return false;
                                    }
                                })
                                .orElse(false);
                        return reqChaosDisc
                                ? Optional.of("Blessing of Chaos [DEM]: cannot direct dem/chi/dom/pre actions at host")
                                : Optional.empty();
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":on_block_attempt")
                        .name("Blessing of Chaos: Lock Out Acting Vampire Modifiers on Block Attempt")
                        .onBlockAttempted()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .flatMap(View::attachedToId)
                                .filter(hostId -> Objects.equals(hostId, ctx.blockerId()))
                                .ifPresent(hostId -> game.view().currentAction()
                                        .ifPresent(act -> act.set(Attributes.BLESSING_OF_CHAOS_BLOCKED_ACTOR, true)))))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("dem"), false))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 1, 1, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("dem"), false));
    }

    // =========================================================================
    // #38 — 100185 Blessing of the Name
    // =========================================================================

    /**
     * Builds {@code Blessing of the Name} ({@code 100185}): 1 blood, +1 stealth, usable by a locked
     * Salubri antitribu (max 1 controlled in play); put in play, choose acting vampire and up to 2
     * other minions you control -> chosen minions unlock and get +1 intercept and +1 melee weapon
     * damage while this card is in play; during your unlock phase, burn this card and lock the
     * chosen minions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingOfTheName(String id) {
        return CardBuilder.create(id)
                .name("Blessing of the Name")
                .type(CardTypes.ACTION)
                .clan("Salubri antitribu")
                .bloodCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (source == null || blocker == null) {
                            return 0;
                        }
                        return csvContainsId(
                                source.optionalString(Attributes.BLESSING_OF_THE_NAME_MINIONS).orElse(null),
                                blocker.id())
                                ? 1
                                : 0;
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public int weaponStrikeDamageDelta(
                            Game game,
                            CombatView combat,
                            View source,
                            View striker,
                            View weaponView,
                            WeaponDefinition weapon) {
                        if (source == null || striker == null || weapon == null
                                || weapon.weaponType() != WeaponDefinition.WeaponType.MELEE) {
                            return 0;
                        }
                        return csvContainsId(
                                source.optionalString(Attributes.BLESSING_OF_THE_NAME_MINIONS).orElse(null),
                                striker.id())
                                ? 1
                                : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .usableByLockedMinion()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    List<UUID> chosen = new ArrayList<>();
                                    if (actor != null) {
                                        chosen.add(actor.id());
                                    }
                                    for (UUID mid : ActionCardHelpers.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        if (!chosen.contains(mid)) {
                                            chosen.add(mid);
                                        }
                                    }
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                            card -> card.set(Attributes.BLESSING_OF_THE_NAME_MINIONS, encodeUuidCsv(chosen)));
                                    for (UUID mid : chosen) {
                                        if (game.hasView(mid)) {
                                            View m = game.getView(mid);
                                            if (m.isInPlay()) {
                                                m.set(Attributes.LOCKED, false);
                                            }
                                        }
                                    }
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose up to 2 other minions you control to unlock and bless")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .selections(0, 2)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isAnyContested()
                                                        && !v.id().equals(actor.id())
                                                        && Objects.equals(actor.controllerId(), v.controllerId())
                                                        && isMinion().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfClan(Clan.SALUBRI_ANTITRIBU))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, actor) -> actor != null
                                        && StandardGameActions.countControlledInPlayCopies(
                                                game, actor.controllerId(), id) == 0))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Blessing of the Name: Burn and Lock Chosen Minions")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView ctrl
                                && ctrl.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(View::isInPlay)
                                .ifPresent(card -> {
                                    List<UUID> chosen = ActionCardHelpers.parseUuidCsv(
                                            card.optionalString(Attributes.BLESSING_OF_THE_NAME_MINIONS).orElse(""));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    for (UUID mid : chosen) {
                                        if (game.hasView(mid)) {
                                            View m = game.getView(mid);
                                            if (m.isInPlay() && Objects.equals(av.controllerId(), m.controllerId())) {
                                                m.set(Attributes.LOCKED, true);
                                            }
                                        }
                                    }
                                    game.reconcile();
                                })));
    }

    // =========================================================================
    // #41 — 100197 Blood Clots
    // =========================================================================

    /**
     * Builds {@code Blood Clots} ({@code 100197}): 1 blood, +1 stealth {@code (D)} action;
     * {@code [qui]} attach to a minion controlled by another Methuselah (cannot gain blood or
     * life; any minion can burn this card as an action); {@code [QUI]} burning this card also burns
     * 1 blood or life from the attached minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodClots(String id) {
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("Blood Clots")
                .type(CardTypes.ACTION)
                .disciplines("qui")
                .bloodCost(1)
                .attributeEffect(booleanTrueEffect(Attributes.CANNOT_GAIN_LIFE, "Blood Clots (cannot gain life)"))
                .gameAction(bloodClotsPlayAction(Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("qui")))
                .gameAction(bloodClotsPlayAction(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("qui")))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Burn Blood Clots")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            boolean isSup = Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                                    card.effectLevel().orElse(null));
                                            View host = card.attachedTo().orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            if (isSup && host != null && host.isInPlay()) {
                                                burnOneBloodOrLife(game, host);
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay()));
    }

    private static GameActionDefinitionBuilder bloodClotsPlayAction(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> t.isInPlay() && !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                        game, action, t, c -> c.setEffectLevel(level)))))
                .argument(StandardGameActions.otherControllerMinionTargetArgument(isMinion()))
                .assignable(assignable)
                .usable(allOf(
                        readyWithBlood(1),
                        (game, actor) -> actor != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && isMinion().test(game, v)
                                && !Objects.equals(actor.controllerId(), v.controllerId()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #44 — 100204 Blood of Sandman
    // =========================================================================

    /**
     * Builds {@code Blood of Sandman} ({@code 100204}): 2 blood; {@code [tha]} +1 stealth {@code (D)}
     * burn an ally; {@code [THA]} +6 stealth {@code (D)} attach to a ready locked younger vampire
     * (reaction cards played by attached vampire while locked are canceled as played with cost
     * still paid; burn if attached vampire is in torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodOfSandman(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isReady(), isAlly());
        return CardBuilder.create(id)
                .name("Blood of Sandman")
                .type(CardTypes.ACTION)
                .disciplines("tha")
                .bloodCost(2)
                .trigger(TriggerDefinitionBuilder.create(id + ":cancel_locked_reaction")
                        .name("Blood of Sandman: Cancel Reaction Played While Locked")
                        .onGameActionAsPlayed()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .flatMap(View::attachedTo)
                                .filter(host -> host.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(host -> {
                                    UUID gaId = ctx.subjectId();
                                    if (gaId != null && game.hasView(gaId)
                                            && game.getView(gaId) instanceof GameActionView ga
                                            && ga.definition().type() == GameActionType.REACTION
                                            && ga.subjectId().map(host.id()::equals).orElse(false)
                                            && ga.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()) {
                                        ga.set(Attributes.COST_STILL_PAID, true);
                                        ga.cancel();
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":burn_on_torpor")
                        .name("Blood of Sandman: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Blood of Sandman [tha] (Burn Ally)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> readyAlly.test(game, t))
                                        .ifPresent(t -> game.queue().push(Events.changeMinionRegion(
                                                t.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT)))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(readyAlly))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Blood of Sandman [THA] (Attach to Ready Locked Younger Vampire)")
                        .action(ActionDefinition.builder()
                                .baseStealth(6)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        // [ANK 20210124]: Fizzles if target is unlocked on resolution.
                                        .filter(t -> isReady().test(game, t)
                                                && isVampire().test(game, t)
                                                && t.optionalBoolean(Attributes.LOCKED, false))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                                game, action, t, null))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready locked younger vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> ActionCardHelpers.youngerReadyVampires(av.game(), actor).stream()
                                                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(
                                readyWithBlood(2),
                                (game, actor) -> actor != null
                                        && ActionCardHelpers.youngerReadyVampires(game, actor).stream()
                                        .anyMatch(v -> v.optionalBoolean(Attributes.LOCKED, false))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #45 — 100206 Blood of the Sabbat
    // =========================================================================

    /**
     * Builds {@code Blood of the Sabbat} ({@code 100206}): 1 blood, +1 stealth, requires ready
     * Archbishop/Priscus/Cardinal/Regent; put on a Sabbat vampire other than acting vampire (max 1;
     * {@code (D)} if controlled by another Methuselah); attached vampire gains 1 blood after each
     * successful directed action they perform.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodOfTheSabbat(String id) {
        BiPredicate<View, View> eligibleTarget = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v)
                && notHasAttachedCard(id).test(actor.game(), v);

        return CardBuilder.create(id)
                .name("Blood of the Sabbat")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":on_directed_success")
                        .name("Blood of the Sabbat: Gain 1 Blood After Successful Directed Action")
                        .onActionResolved()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> {
                            if (ctx.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            UUID actId = ctx.subjectId();
                            if (actId == null || !game.hasView(actId)
                                    || !(game.getView(actId) instanceof ActionView resolved)
                                    || !resolved.isDirected()) {
                                return;
                            }
                            trigger.source(game)
                                    .filter(src -> src.isInPlay() && !src.isAnyContested())
                                    .flatMap(View::attachedTo)
                                    .filter(host -> host.isInPlay() && host.id().equals(resolved.actingMinionId()))
                                    .ifPresent(host -> StandardGameActions.gainBloodCapped(host, 1));
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && action.targetMinion()
                                        .map(t -> !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> eligibleTarget.test(action.actingMinion(), t))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(
                                                game, action, t, null))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another Sabbat vampire without Blood of the Sabbat")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> eligibleTarget.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, actor) -> actor != null
                                        && game.views().anyMatch(v -> eligibleTarget.test(actor, v))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #46 — 100213 Blood Tempering
    // =========================================================================

    /**
     * Builds {@code Blood Tempering} ({@code 100213}): 1 blood, +1 stealth; {@code [for][qui]} put
     * on an equipment (max 1; melee weapon inflicts +1 damage each strike; equipment preventing
     * damage in combat can prevent 1 additional point); {@code [FOR][QUI]} also unlock acting
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodTempering(String id) {
        BiPredicate<Game, View> eligibleEquip = (game, v) -> ActionCardHelpers.isEquipment_ActionWave14(v)
                && notHasAttachedCard(id).test(game, v);

        return CardBuilder.create(id)
                .name("Blood Tempering")
                .type(CardTypes.ACTION)
                .disciplines("for qui")
                .bloodCost(1)
                .combatModifier(new CombatModifier() {
                    @Override
                    public int weaponStrikeDamageDelta(
                            Game game,
                            CombatView combat,
                            View source,
                            View striker,
                            View weaponView,
                            WeaponDefinition weapon) {
                        if (source == null || weaponView == null || weapon == null
                                || weapon.weaponType() != WeaponDefinition.WeaponType.MELEE) {
                            return 0;
                        }
                        return source.attachedToId().map(weaponView.id()::equals).orElse(false) ? 1 : 0;
                    }
                })
                .gameAction(bloodTemperingAction(eligibleEquip, vampireWithAll("for", "qui"), false))
                .gameAction(bloodTemperingAction(eligibleEquip, vampireWithAllSuperior("for", "qui"), true));
    }

    private static GameActionDefinitionBuilder bloodTemperingAction(
            BiPredicate<Game, View> eligibleEquip, BiPredicate<Game, View> assignable, boolean unlockActor) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed((game, action) -> action != null && action.targetCard()
                                .map(t -> !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                .orElse(false))
                        .resolveAction((game, action) -> {
                            action.targetCard()
                                    .filter(eq -> eligibleEquip.test(game, eq))
                                    .ifPresent(eq -> ActionCardHelpers.attachActionCardToView(
                                            game, action, eq, null));
                            if (unlockActor) {
                                View actor = action.actingMinion();
                                if (actor != null && isReady().test(game, actor)) {
                                    actor.set(Attributes.LOCKED, false);
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play equipment without Blood Tempering")
                        .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.game().views()
                                .filter(v -> eligibleEquip.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(eligibleEquip)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #47 — 100218 Bloodbath
    // =========================================================================

    /**
     * Builds {@code Bloodbath} ({@code 100218}): 1 blood, +1 stealth, requires ready
     * Archbishop/Priscus/Cardinal/Regent; move 2 blood from bank to a ready Sabbat vampire with
     * capacity &gt; 4 (max 1) and put this card on them (+1 vote unless they have a title per
     * {@code [LSJ 19970224]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodbath(String id) {
        BiPredicate<Game, View> eligibleSabbat = allOf(
                isReady(), isVampire(), hasSect(Sect.SABBAT), hasMinCapacity(5), notHasAttachedCard(id));
        return CardBuilder.create(id)
                .name("Bloodbath")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (source == null || minion == null
                                || !source.attachedToId().map(minion.id()::equals).orElse(false)
                                || !isReady().test(game, minion)) {
                            return 0;
                        }
                        return isTitled().test(game, minion) ? 0 : 1;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && action.targetMinion()
                                        .map(t -> !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> eligibleSabbat.test(game, t))
                                        .ifPresent(t -> {
                                            StandardGameActions.gainBloodCapped(t, 2);
                                            ActionCardHelpers.attachActionCardToView(game, action, t, null);
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(eligibleSabbat))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(eligibleSabbat)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // #49 — 100222 Bloodlust
    // =========================================================================

    /**
     * Builds {@code Bloodlust} ({@code 100222}): Frenzy, {@code [pre]} X blood, +1 stealth; choose
     * X minions ({@code [PRE]} X+1 minions) and put in play -> each chosen minion gets 1 optional
     * press each combat and may enter combat with any minion as a {@code (D)} action; burn at end
     * of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodlust(String id) {
        String pressDefId = id + ":press_eff";
        return CardBuilder.create(id)
                .name("Bloodlust")
                .type(CardTypes.ACTION)
                .frenzy()
                .disciplines("pre")
                .bloodCost("X")
                .combatEffect(CombatEffectDefinition.builder(pressDefId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(false)
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_press")
                        .name("Bloodlust: Grant Optional Press to Chosen Minions")
                        .onCombatStart()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> game.view().currentCombat().ifPresent(combat -> {
                                    String csv = src.optionalString(Attributes.BLOODLUST_MINIONS).orElse(null);
                                    for (UUID cid : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
                                        if (cid != null && csvContainsId(csv, cid)) {
                                            CombatEffectView promoted = CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId(pressDefId)
                                                    .duration(CombatEffectDuration.COMBAT)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(cid)
                                                    .sourceCardId(src.id())
                                                    .cardId(id)
                                                    .build();
                                            combat.attachView(promoted);
                                        }
                                    }
                                }))))
                .trigger(TriggerDefinitionBuilder.create(id + ":eot_burn")
                        .name("Bloodlust: Burn at End of Turn")
                        .onTurnEnd()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Bloodlust: Enter Combat with Minion")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && csvContainsId(
                                provider.optionalString(Attributes.BLOODLUST_MINIONS).orElse(null),
                                subject.id())))
                .gameAction(bloodlustPlayAction(vampireWith("pre"), false))
                .gameAction(bloodlustPlayAction(vampireWithSuperior("pre"), true));
    }

    private static GameActionDefinitionBuilder bloodlustPlayAction(
            BiPredicate<Game, View> assignable, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed((game, action) -> action != null && game != null
                                && ActionCardHelpers.parseUuidCsv(
                                action.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                .stream()
                                .filter(game::hasView)
                                .map(game::getView)
                                .anyMatch(m -> !Objects.equals(action.actingPlayerId(), m.controllerId())))
                        .resolveAction((game, action) -> {
                            List<UUID> chosen = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            ActionCardHelpers.putActionCardInPlayOnController(game, action,
                                    card -> card.set(Attributes.BLOODLUST_MINIONS, encodeUuidCsv(chosen)));
                        }))
                .variableBloodCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose X blood to burn for Bloodlust")
                        .min(superior ? 0 : 1)
                        .max(av -> av.subject().map(s -> {
                            int blood = s.optionalInteger(Attributes.BLOOD, 0);
                            int inPlayMinions = (int) av.game().views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isReady().test(av.game(), v) && isMinion().test(av.game(), v))
                                    .count();
                            return Math.min(blood, Math.max(0, superior ? inPlayMinions - 1 : inPlayMinions));
                        }).orElse(0))
                        .unit("blood")
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description("Choose the exact number of ready minions for Bloodlust")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 15)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isReady().test(av.game(), v)
                                        && isMinion().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .validator((av, chosen) -> {
                            int x = av.optionalInteger(Attributes.AMOUNT, 0);
                            int expected = superior ? x + 1 : x;
                            return expected >= 1 && chosen.size() == expected;
                        })
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && !CardRequirements.isFrenzyImmune().test(game, actor)
                                && (superior || actor.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                && game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                                && isReady().test(game, v) && isMinion().test(game, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // #51 — 100234 Bond
    // =========================================================================

    /**
     * Builds {@code Bond} ({@code 100234}): {@code [inn]} Imbued, +1 stealth; move an incapacitated
     * Imbued to their controller's ready region with 1 life (capped at starting life per
     * {@code [LSJ 20091118]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bond(String id) {
        BiPredicate<Game, View> incapImbued = (game, v) -> v != null
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.INCAPACITATED
                && isImbued().test(game, v);

        return CardBuilder.create(id)
                .name("Bond")
                .type(CardTypes.ACTION)
                .disciplines("inn")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && action.targetMinion()
                                        .map(t -> !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> incapImbued.test(game, t))
                                        .ifPresent(imbued -> {
                                            imbued.moveTo(Region.READY);
                                            int startingLife = imbued.integerValue(Attributes.CAPACITY, 1).value();
                                            int currentLife = imbued.optionalInteger(Attributes.LIFE, 0);
                                            int nextLife = startingLife > 0
                                                    ? Math.min(startingLife, Math.max(1, currentLife + 1))
                                                    : Math.max(1, currentLife + 1);
                                            imbued.set(Attributes.LIFE, nextLife);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an incapacitated Imbued to move to the ready region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.INCAPACITATED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> incapImbued.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(imbuedWith("inn"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, actor) -> game.views().anyMatch(v -> incapImbued.test(game, v)))));
    }

    // =========================================================================
    // #55 — 100256 Brother in Arms
    // =========================================================================

    /**
     * Builds {@code Brother in Arms} ({@code 100256}): 1 pool, Salubri antitribu, +1 stealth,
     * requires ready non-sterile Salubri antitribu with capacity &gt; 2; enters play as a
     * 2-capacity non-unique Salubri antitribu of same sect with basic {@code [val]}, moves 1 blood
     * from acting vampire, cannot act this turn; during your unlock phase, if you control more
     * ready Brothers in Arms than ready unique Salubri antitribu, burn the excess.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brotherInArms(String id) {
        String unlockExcessId = id + ":unlock_excess";
        return CardBuilder.create(id)
                .name("Brother in Arms")
                .type(CardTypes.ACTION)
                .clan("Salubri antitribu")
                .capacity(2)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.SABBAT).value();
                                    int moved = actor.optionalInteger(Attributes.BLOOD, 0) >= 1 ? 1 : 0;
                                    if (moved > 0) {
                                        StandardGameActions.payBlood(actor, 1);
                                    }
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 2);
                                    card.set(Attributes.BLOOD, moved);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, sect.name());
                                    card.set(Attributes.CLAN, Clan.SALUBRI_ANTITRIBU.displayName());
                                    card.set(Disciplines.VALEREN, DisciplineLevel.INFERIOR);
                                    card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    card.moveTo(Region.READY);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .assignable(allOf(
                                vampireOfClan(Clan.SALUBRI_ANTITRIBU),
                                isNonSterile(),
                                hasMinCapacity(3)))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockExcessId)
                        .name("Brother in Arms: Burn Excess Ready Brother in Arms")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                    || !isReady().test(game, provider)
                                    || !(subject instanceof PlayerView ctrl)
                                    || !ctrl.id().equals(provider.controllerId())) {
                                return false;
                            }
                            return countReadyBrothersInArms(game, ctrl.id())
                                    > countReadyUniqueSalubriAntitribu(game, ctrl.id());
                        })
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isReady().test(game, p))
                                .ifPresent(p -> {
                                    p.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                })));
    }

    private static long countReadyBrothersInArms(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> Objects.equals(ctrlId, v.controllerId())
                        && isReady().test(game, v)
                        && "100256".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.optionalBoolean(Attributes.BECAME_VAMPIRE, false))
                .count();
    }

    private static long countReadyUniqueSalubriAntitribu(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> Objects.equals(ctrlId, v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && hasClan(Clan.SALUBRI_ANTITRIBU).test(game, v)
                        && v.optionalCard().map(c -> c.isCrypt() || c.isUnique()).orElse(false))
                .count();
    }

    // =========================================================================
    // #57 — 100265 Bujo
    // =========================================================================

    /**
     * Builds {@code Bujo} ({@code 100265}): Ravnos, +1 stealth political action; choose a political
     * action card in another Methuselah's ash heap that this Ravnos meets the requirements to play
     * (excluding cards locked out by once-per-game/cancel rules per {@code [LSJ 20050308]}), remove
     * it from the game, call its referendum, and give acting Ravnos +3 votes (without the chosen
     * card's inherent +1 vote per {@code [LSJ 20080219]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bujo(String id) {
        return CardBuilder.create(id)
                .name("Bujo")
                .type(CardTypes.ACTION)
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    // Handled via ActionView.startReferendum -> startBujoReferendum
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an eligible political action card in another Methuselah's ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(ravnos -> eligibleBujoPoliticalCards(av.game(), ravnos).stream()
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, ravnos) -> !eligibleBujoPoliticalCards(game, ravnos).isEmpty())));
    }

    private static List<View> eligibleBujoPoliticalCards(Game game, View ravnos) {
        if (game == null || ravnos == null || ravnos.controllerId() == null) {
            return List.of();
        }
        UUID callerPid = ravnos.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(v -> {
                    UUID ownerPid = v.optionalId(Attributes.OWNER).orElse(v.controllerId());
                    return ownerPid != null && !ownerPid.equals(callerPid)
                            && game.hasView(ownerPid) && !game.view().player(ownerPid).isOusted();
                })
                .filter(v -> matchingBujoReferendumDefinition(game, ravnos, v).isPresent())
                .toList();
    }

    private static Optional<ReferendumDefinition> matchingBujoReferendumDefinition(
            Game game, View ravnos, View ashCardView) {
        Card polCard = ashCardView.optionalCard().orElse(null);
        if (polCard == null || !CardTypes.POLITICAL_ACTION.equals(polCard.get(Card.TYPE))) {
            return Optional.empty();
        }
        String polId = polCard.id();
        // [LSJ 20050308]: Cannot choose a Political action that cannot be played anymore.
        if (Boolean.parseBoolean(polCard.get(Attributes.ONCE_PER_GAME))) {
            String playedCsv = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
            if (Arrays.asList(playedCsv.split(",")).contains(polId)
                    || game.view().optionalBoolean("playedOnce:" + polId, false)
                    || game.view().optionalBoolean("played_once_" + polId, false)) {
                return Optional.empty();
            }
        }
        if ("102099".equals(polId) && game.view().optionalBoolean(Attributes.VELES_HUNT_LOCKED, false)) {
            return Optional.empty();
        }
        PlayerView caller = game.view().player(ravnos.controllerId());
        int poolCost = CardCostCalculator.parsePrintedCost(polCard, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(polCard, Card.BLOOD_COST);
        if (caller.pool() < poolCost || ravnos.optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
            return Optional.empty();
        }
        List<ReferendumDefinition> refDefs = polCard.definedReferendumDefinitions();
        if (refDefs.isEmpty()) {
            return Optional.empty();
        }
        // Check that at least one political GameAction on the card is assignable & usable by this Ravnos
        List<GameActionDefinition> polActions = polCard.definedGameActions().stream()
                .filter(ga -> ga.type() == GameActionType.ACTION)
                .toList();
        ReferendumDefinition chosenRef = null;
        for (int i = 0; i < polActions.size(); i++) {
            GameActionDefinition ga = polActions.get(i);
            if (ga.isAssignable(game, ravnos) && matchesBujoActionUsability(game, ravnos, polCard, ga)) {
                String refId = game.actionDefinitions().findById(ga.id())
                        .flatMap(ActionDefinition::referendumDefinitionId)
                        .orElse(ga.id());
                chosenRef = game.referendumDefinitions().findById(refId)
                        .orElse(i < refDefs.size() ? refDefs.get(i) : refDefs.getFirst());
            }
        }
        return Optional.ofNullable(chosenRef);
    }

    private static boolean matchesBujoActionUsability(
            Game game, View ravnos, Card polCard, GameActionDefinition ga) {
        // Temporarily test usability while outside an ongoing action (or if already in startReferendum, check terms/requirements)
        if (game.view().currentAction().isEmpty() && game.view().currentGameAction().isEmpty()) {
            return ga.isUsable(game, ravnos);
        }
        return ga.isAssignable(game, ravnos);
    }

    /**
     * Invoked by {@link ActionView} when an unblocked {@code Bujo} ({@code 100265}) action enters
     * referendum resolution: removes the chosen ash-heap political action card from the game, pays
     * any printed cost of that political card, and starts its referendum terms.
     *
     * @param game   active game
     * @param action resolving {@code Bujo} action view
     */
    public static void startBujoReferendum(Game game, ActionView action) {
        View targetCard = action.targetCard().orElse(null);
        View ravnos = action.actingMinion();
        if (targetCard == null || ravnos == null
                || targetCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
            action.set(Attributes.POST_ACTION_DONE, false);
            game.queue().pushFirst(Events.resolveAction(action.id()));
            return;
        }
        ReferendumDefinition refDef = matchingBujoReferendumDefinition(game, ravnos, targetCard).orElse(null);
        if (refDef == null) {
            action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
            game.queue().pushFirst(Events.resolveAction(action.id()));
            return;
        }
        Card polCard = targetCard.optionalCard().orElseThrow();
        int poolCost = CardCostCalculator.parsePrintedCost(polCard, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(polCard, Card.BLOOD_COST);
        if (poolCost > 0) {
            StandardGameActions.payPool(game, action.actingPlayer(), poolCost);
        }
        if (bloodCost > 0) {
            StandardGameActions.payBlood(ravnos, bloodCost);
        }
        if (Boolean.parseBoolean(polCard.get(Attributes.ONCE_PER_GAME))) {
            String prev = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
            game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    prev.isBlank() ? polCard.id() : prev + "," + polCard.id());
        }
        targetCard.moveTo(Region.REMOVED);
        game.reconcile();

        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        action.set(Attributes.ACTION_STEP, ActionState.REFERENDUM);
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        action.set(Attributes.BLOCKING_MINION, (UUID) null);
        action.set(Attributes.IMPULSE_PLAYER, (UUID) null);
        action.set(Attributes.CONSECUTIVE_PASSES, 0);
        game.view().startReferendumTerms(
                refDef.termsGameActionId(),
                action.actingPlayerId(),
                action.actingMinionId(),
                action.id(),
                action.sourceCardId().orElse(null));
    }
}
