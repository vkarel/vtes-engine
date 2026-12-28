package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionTokens;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.BloodBrotherCircle;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 5 N–O cards ({@code 101263} through {@code 101327}), plus
 * the resolution-time follow-up prompt for {@code Off Kilter} ({@code 101316}).
 */
public final class ActionShard5StubHelpersNtoO {

    private static final String OFF_KILTER_BURN_EDGE = "101316:burn_edge";

    private ActionShard5StubHelpersNtoO() {
    }

    // =========================================================================
    // 1. 101263 The Name Forgotten
    // =========================================================================

    /**
     * Builds {@code The Name Forgotten} ({@code 101263}): {@code [tha]} Ⓓ attach to a ready unique
     * vampire (if burned, remove victim from game and purge all same-name copies from every
     * Methuselah's crypt, uncontrolled region, and ash heap, shuffling all crypts per
     * {@code [LSJ 20050611]}); {@code [THA]} as above at {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theNameForgotten(String id) {
        return CardBuilder.create(id)
                .name("The Name Forgotten")
                .type(CardTypes.ACTION)
                .disciplines("tha")
                .gameAction(theNameForgottenMode(0, vampireWith("tha")))
                .gameAction(theNameForgottenMode(1, vampireWithSuperior("tha")));
    }

    private static GameActionDefinitionBuilder theNameForgottenMode(
            int stealth, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> targetPred = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && v.optionalCard().map(Card::isUnique).orElse(false);
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> targetPred.test(game, t))
                                .ifPresent(target -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                        game, action, target, action.actingPlayerId(), null))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready unique vampire")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> targetPred.test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetPred)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 2. 101284 Nightmare Curse
    // =========================================================================

    /**
     * Builds {@code Nightmare Curse} ({@code 101284}): 2 blood; {@code [chi]} Ⓓ unlock acting
     * vampire and lock a ready minion; {@code [aus][chi]} Ⓓ attach to a ready minion, lock it,
     * prevent normal unlock, allow controller to burn 1 pool during unlock phase to unlock, burn
     * when acting vampire leaves ready region; {@code [AUS][CHI]} without the 1-pool unlock option.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nightmareCurse(String id) {
        return CardBuilder.create(id)
                .name("Nightmare Curse")
                .type(CardTypes.ACTION)
                .disciplines("aus chi")
                .bloodCost(2)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.DOES_NOT_UNLOCK, 1, "Nightmare Curse (does not unlock as normal)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    action.targetMinion()
                                            .filter(t -> isReady().test(game, t)
                                                    && isMinion().test(game, t)
                                                    && !t.isAnyContested())
                                            .ifPresent(t -> t.set(Attributes.LOCKED, true));
                                    game.reconcile();
                                }))
                        .argument(ActionCardHelpers.anyReadyMinionArg())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(allOf(isReady(), isMinion()))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(nightmareCurseAttachMode(
                        Attributes.EFFECT_LEVEL_INFERIOR, vampireWithAll("aus", "chi")))
                .gameAction(nightmareCurseAttachMode(
                        Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithAllSuperior("aus", "chi")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_pay")
                        .name("Nightmare Curse: Burn 1 Pool to Unlock")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                canPayPool(1),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                            provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null
                                    && host.isInPlay()
                                    && subject.id().equals(host.controllerId())
                                    && host.optionalBoolean(Attributes.LOCKED, false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()
                                    || !host.optionalBoolean(Attributes.LOCKED, false)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.payPool(game, ctrl, 1);
                            host.set(Attributes.LOCKED, false);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":actor_leaves_ready")
                        .name("Nightmare Curse: Burn When Acting Vampire Leaves Ready Region")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .filter(src -> src.optionalId(Attributes.NIGHTMARE_CURSE_ACTOR_ID)
                                        .map(actorId -> actorId.equals(context.subjectId()))
                                        .orElse(false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static GameActionDefinitionBuilder nightmareCurseAttachMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            UUID actorId = action.actingMinionId();
                            action.targetMinion()
                                    .filter(t -> isReady().test(game, t)
                                            && isMinion().test(game, t)
                                            && !t.isAnyContested())
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, true);
                                        ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, target, action.actingPlayerId(),
                                                c -> {
                                                    c.setEffectLevel(level);
                                                    c.set(Attributes.NIGHTMARE_CURSE_ACTOR_ID, actorId);
                                                });
                                    });
                        }))
                .argument(ActionCardHelpers.anyReadyMinionArg())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(2), existsViewMatching(allOf(isReady(), isMinion()))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 3. 101291 No Secrets From the Magaji
    // =========================================================================

    /**
     * Builds {@code No Secrets From the Magaji} ({@code 101291}): Magaji, {@code +1} stealth, max
     * 1 per vampire; attach and unlock; {@code +1} intercept vs vampires; may attempt to block
     * vampires while locked without wake ({@code [LSJ 20070208]}); burns if block attempt against a
     * vampire fails ({@code [LSJ 20090810]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder noSecretsFromTheMagaji(String id) {
        return CardBuilder.create(id)
                .name("No Secrets From the Magaji")
                .type(CardTypes.ACTION)
                .title(Title.MAGAJI)
                .maxOnePerMinion()
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (game == null || source == null || actor == null || blocker == null) {
                            return 0;
                        }
                        if (!source.attachedToId().map(blocker.id()::equals).orElse(false)) {
                            return 0;
                        }
                        return isVampire().test(game, actor) ? 1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (!isReady().test(game, actor)
                                            || !notHasAttachedCard(id).test(game, actor)) {
                                        return;
                                    }
                                    ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                            game, action, actor, actor.controllerId(), null);
                                    actor.set(Attributes.LOCKED, false);
                                    game.reconcile();
                                }))
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_failed_block")
                        .name("No Secrets From the Magaji: Burn on Failed Block vs Vampire")
                        .onBlockFailed()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    String rawBlockerId = context.metadata().get(TriggerContext.META_BLOCKER_ID);
                                    if (rawBlockerId == null || rawBlockerId.isBlank()) {
                                        return;
                                    }
                                    UUID blockerId;
                                    try {
                                        blockerId = UUID.fromString(rawBlockerId.trim());
                                    } catch (IllegalArgumentException e) {
                                        return;
                                    }
                                    if (!src.attachedToId().map(blockerId::equals).orElse(false)) {
                                        return;
                                    }
                                    ActionView act = game.view().currentAction().orElse(null);
                                    if (act != null && isVampire().test(game, act.actingMinion())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                })));
    }

    // =========================================================================
    // 4. 101296 Nose of the Hound
    // =========================================================================

    /**
     * Builds {@code Nose of the Hound} ({@code 101296}): {@code +1} stealth Ⓓ enter combat;
     * {@code [aus]} locked minion + 1 maneuver; {@code [spi]} locked minion + 2 maneuvers;
     * {@code [SPI]} any ready minion + 2 maneuvers; {@code [aus]}/{@code [spi]} fizzle if target
     * unlocks before resolution ({@code [ANK 20210124]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder noseOfTheHound(String id) {
        return CardBuilder.create(id)
                .name("Nose of the Hound")
                .type(CardTypes.ACTION)
                .disciplines("spi aus")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver_1")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver_1")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver_2")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver_2")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(noseOfTheHoundMode(id, true, 1, vampireWith("aus")))
                .gameAction(noseOfTheHoundMode(id, true, 2, vampireWith("spi")))
                .gameAction(noseOfTheHoundMode(id, false, 2, vampireWithSuperior("spi")));
    }

    private static GameActionDefinitionBuilder noseOfTheHoundMode(
            String id, boolean lockedOnly, int maneuvers, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> targetPred = lockedOnly ? allOf(isReady(), isLocked()) : isReady();
        ActionDefinition.Builder actionBuilder = ActionDefinition.builder()
                .baseStealth(1)
                .directed(true)
                .enterCombat()
                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver_1"))
                .resolveAction((game, action) -> {
                    View target = action.targetMinion().orElse(null);
                    if (target == null
                            || !isReady().test(game, target)
                            || target.isAnyContested()
                            || action.actingPlayerId().equals(target.controllerId())) {
                        return;
                    }
                    if (lockedOnly && !isLocked().test(game, target)) {
                        // [ANK 20210124]: If target is no longer locked at resolution, fizzles cleanly.
                        game.view().appendCurrentActionLogDetail(
                                "Nose of the Hound fizzles (target is no longer locked)");
                        return;
                    }
                    StandardGameActions.resolveEnterCombatAction(game, action);
                });
        if (maneuvers >= 2) {
            actionBuilder.combatCarryover(CombatCarryoverSpec.onEnterCombat(
                    CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver_2"));
        }
        String desc = lockedOnly
                ? "Choose a locked ready minion controlled by another Methuselah"
                : "Choose a ready minion controlled by another Methuselah";
        return GameActionDefinitionBuilder.create()
                .action(actionBuilder)
                .argument(StandardGameActions.otherControllerMinionTargetArgument(targetPred)
                        .withDescription(desc))
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, s) -> s != null && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !s.controllerId().equals(v.controllerId())
                                && isMinion().test(game, v)
                                && targetPred.test(game, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 5. 101297 Nosferatu Bestial
    // =========================================================================

    /**
     * Builds {@code Nosferatu Bestial} ({@code 101297}): 1 pool, Nosferatu, Unique, {@code +1}
     * stealth action putting a 2-capacity unique Nosferatu of the acting vampire's sect with basic
     * {@code [ani]} into play (cannot perform non-hunt actions, cast votes/ballots, or have/use
     * equipment); during unlock phase may employ an Animalism retainer from hand as a non-action
     * ({@code [LSJ 20090115-1]}, {@code [LSJ 20080815]}, {@code [ANK 20201229]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuBestial(String id) {
        return CardBuilder.create(id)
                .name("Nosferatu Bestial")
                .type(CardTypes.ACTION)
                .unique()
                .clan("Nosferatu")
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
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 2);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.CLAN, Clan.NOSFERATU.displayName());
                                    card.set(Attributes.SECT, sect.name());
                                    card.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
                                    card.set(Attributes.CANNOT_PERFORM_NON_HUNT_ACTIONS, true);
                                    card.set(Attributes.CANNOT_CAST_VOTES_OR_BALLOTS, true);
                                    card.set(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, true);
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.READY);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                }))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":employ_retainer")
                        .name("Nosferatu Bestial: Employ Animalism Retainer")
                        .use()
                        .assignable((game, subject) -> subject != null
                                && subject.isInPlay()
                                && subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false))
                        .usable(allOf(
                                isReady(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null
                                        && s != null
                                        && !s.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, s)
                                        && game.view().currentGameAction().isEmpty()
                                        && !eligibleBestialHandRetainers(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an Animalism retainer from your hand to employ")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> eligibleBestialHandRetainers(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(bestial -> {
                            PlayerView ctrl = game.view().player(bestial.controllerId());
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .filter(v -> ctrl.id().equals(v.controllerId()))
                                    .filter(v -> ActionShard5StubHelpersM.isEligibleAnimalismRetainer(
                                            game, bestial, v, GameActionType.USE))
                                    .ifPresent(ret -> {
                                        ActionShard5StubHelpersM.employRetainerOnMinion(
                                                game, ctrl, bestial, ret, 0, GameActionType.USE);
                                        ctrl.drawCard();
                                        ctrl.reconcile();
                                    });
                        })));
    }

    private static List<UUID> eligibleBestialHandRetainers(Game game, View bestial) {
        PlayerView ctrl = game.view().player(bestial.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> ActionShard5StubHelpersM.isEligibleAnimalismRetainer(
                        game, bestial, c, GameActionType.USE))
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 6. 101316 Off Kilter (Resolution-Time Follow-Up Prompt)
    // =========================================================================

    /**
     * Builds {@code Off Kilter} ({@code 101316}): Samedi, {@code +1} stealth undirected single-mode
     * action; gain 1 pool, then if you do not have the Edge gain it, otherwise open a
     * resolution-time choice to burn the Edge for 1 additional pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder offKilter(String id) {
        return ActionCardHelpers.actionCard(id, "Off Kilter", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    ActionCardHelpers.gainPool(ctrl, 1);
                                    if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        game.view().setEdgeHolder(ctrl.id());
                                    } else {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, OFF_KILTER_BURN_EDGE, ctrl.id(), ctrl.id(), action.id());
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.SAMEDI))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(OFF_KILTER_BURN_EDGE)
                        .name("Off Kilter: Burn the Edge for +1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn the Edge to gain 1 additional pool")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OptionTokens.KEEP, "Keep the Edge"),
                                        new ArgumentPromptSpec.OptionItem(OptionTokens.BURN, "Burn the Edge for +1 pool")))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (OptionTokens.BURN.equalsIgnoreCase(
                                    av.optionalString(Attributes.OPTION).orElse(OptionTokens.KEEP))
                                    && game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                game.view().clearEdge();
                                ActionCardHelpers.gainPool(ctrl, 1);
                            }
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(parent -> {
                                        parent.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().pushFirst(Events.resolveAction(parent.id()));
                                    });
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 7. 101327 Oppugnant Night
    // =========================================================================

    /**
     * Builds {@code Oppugnant Night} ({@code 101327}): Blood Brother, {@code +1} stealth, only one
     * played per turn; put in play and unlock acting Blood Brother; each Blood Brother of that
     * circle (including the actor) can enter combat with a minion as a Ⓓ action
     * ({@code [LSJ 20020609]}, {@code [LSJ 20080604]}); burn at end of minion phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder oppugnantNight(String id) {
        return CardBuilder.create(id)
                .name("Oppugnant Night")
                .type(CardTypes.ACTION)
                .clan("Blood Brother")
                .oncePerTurn()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, card -> {
                                        card.set(Attributes.OPPUGNANT_NIGHT_SOURCE_VAMP_ID, actor.id());
                                        resolvePrintedOrChosenCircle(actor)
                                                .ifPresent(circle -> card.set(Attributes.NEW_BLOOD_CIRCLE, circle.displayName()));
                                    });
                                    actor.set(Attributes.LOCKED, false);
                                    action.sourceCard().ifPresent(c -> {
                                        c.syncProvidedGameActions();
                                        game.view().fireTriggersNow(TriggerContext.of(
                                                TriggerType.CARD_ENTER_PLAY, c.id()));
                                    });
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan(Clan.BLOOD_BROTHER))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Oppugnant Night: Enter Combat")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .requiredClan(Clan.BLOOD_BROTHER)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(vampireOfClan(Clan.BLOOD_BROTHER))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && !s.controllerId().equals(v.controllerId())
                                        && isMinion().test(game, v)
                                        && isReady().test(game, v))))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isSameCircleAsOppugnantSource(game, provider, subject))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady())))
                .trigger(TriggerDefinitionBuilder.create(id + ":minion_end_burn")
                        .name("Oppugnant Night: Burn at End of Minion Phase")
                        .onPhaseEnd(Phase.MINION)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static Optional<BloodBrotherCircle> resolvePrintedOrChosenCircle(View vampire) {
        if (vampire == null) {
            return Optional.empty();
        }
        Optional<String> chosen = vampire.optionalString(Attributes.NEW_BLOOD_CIRCLE);
        if (chosen.isPresent()) {
            return BloodBrotherCircle.fromName(chosen.get());
        }
        String subtype = vampire.optionalString(Card.SUBTYPE)
                .orElseGet(() -> vampire.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse(null));
        return BloodBrotherCircle.fromName(subtype);
    }

    private static boolean isSameCircleAsOppugnantSource(Game game, View provider, View candidate) {
        UUID sourceVampId = provider.optionalId(Attributes.OPPUGNANT_NIGHT_SOURCE_VAMP_ID).orElse(null);
        if (sourceVampId == null) {
            return false;
        }
        if (sourceVampId.equals(candidate.id())) {
            return true;
        }
        if (game.hasView(sourceVampId)) {
            View sourceVamp = game.getView(sourceVampId);
            if (ActionModifier.sameBloodBrotherCircleForSanguinus(sourceVamp, candidate)) {
                return true;
            }
        }
        // Fallback if source vampire left play: compare snapshotted circle designation ([LSJ 20020609]).
        Optional<BloodBrotherCircle> snapCircle = provider.optionalString(Attributes.NEW_BLOOD_CIRCLE)
                .flatMap(BloodBrotherCircle::fromName);
        Optional<BloodBrotherCircle> candCircle = resolvePrintedOrChosenCircle(candidate);
        return snapCircle.isPresent() && candCircle.isPresent() && Objects.equals(snapCircle.get(), candCircle.get());
    }
}
