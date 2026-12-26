package net.vekn.vtes.effects.standard;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Domain helpers and action builders for Archetype Master cards and post-event archetype hooks.
 */
public final class ArchetypeMasterActions {
    private ArchetypeMasterActions() {
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on any controlled vampire (ready or in torpor) that does not already
     * have an archetype.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster() {
        return archetypeMaster(false, false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on a controlled vampire without an existing archetype.
     *
     * @param readyOnly {@code true} if the target vampire must be in
     *                  {@link Region#READY}
     * @param trifle    {@code true} if the card is a Trifle (refunds 1 master
     *                  action on play)
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster(boolean readyOnly, boolean trifle) {
        return archetypeMaster(readyOnly, trifle, false);
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for an {@code Archetype} Master
     * card
     * placed on a controlled vampire without an existing archetype.
     *
     * @param readyOnly  {@code true} if the target vampire must be in
     *                   {@link Region#READY}
     * @param trifle     {@code true} if the card is a Trifle (refunds 1 master
     *                   action on play)
     * @param sabbatOnly {@code true} if the target vampire must belong to
     *                   {@link Sect#SABBAT}
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder archetypeMaster(boolean readyOnly, boolean trifle, boolean sabbatOnly) {
        BiPredicate<Game, View> baseTarget = readyOnly
                ? allOf(isVampire(), isReady(), hasNoArchetype())
                : allOf(isVampire(), anyOf(isReady(), inRegion(Region.TORPOR)), hasNoArchetype());
        BiPredicate<Game, View> validTarget = sabbatOnly
                ? allOf(baseTarget, hasSect(Sect.SABBAT))
                : baseTarget;
        BiPredicate<Game, View> uncontestedValidTarget = (game, v) -> v != null
                && !v.isAnyContested()
                && validTarget.test(game, v);
        Region[] regions = readyOnly
                ? new Region[]{Region.READY}
                : new Region[]{Region.READY, Region.TORPOR};
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(uncontestedValidTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire you control for this Archetype")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(regions)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> uncontestedValidTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    if (!game.hasView(targetId)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    View targetMinion = game.getView(targetId);
                    if (!actionView.controllerId().equals(targetMinion.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !uncontestedValidTarget.test(game, targetMinion)) {
                        discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    putPlayedMasterInPlay(game, actionView, targetMinion);
                });
    }

    /**
     * Creates a {@link GameActionDefinitionBuilder} for a unique Salubri
     * {@code Archetype}
     * Master card placed on a controlled Salubri vampire without an existing
     * archetype.
     *
     * @param poolCost        pool cost to play the card (0 if free)
     * @param independentOnly {@code true} if the target Salubri must be
     *                        {@link Sect#INDEPENDENT}
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder salubriArchetypeMaster(int poolCost, boolean independentOnly) {
        BiPredicate<Game, View> validTarget = independentOnly
                ? allOf(anyOf(isReady(), isInTorpor()), (g, v) -> !v.isAnyContested(),
                isVampire(), hasClan(Clan.SALUBRI), hasSect(Sect.INDEPENDENT), hasNoArchetype())
                : allOf(anyOf(isReady(), isInTorpor()), (g, v) -> !v.isAnyContested(),
                isVampire(), hasClan(Clan.SALUBRI), hasNoArchetype());
        BiPredicate<Game, View> baseUsable = allOf(
                inPhase(Phase.MASTER),
                controlsMinionMatching(allOf(isReady(), (g, v) -> !v.isAnyContested(), isVampire(), hasClan(Clan.SALUBRI))),
                controlsMinionMatching(validTarget));
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(baseUsable);
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        return builder
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Salubri vampire you control for this Archetype")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID controllerId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> validTarget.test(game, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    View targetMinion = targetId != null && game.hasView(targetId) ? game.getView(targetId) : null;
                    if (targetMinion == null
                            || !actionView.controllerId().equals(targetMinion.optionalId(Attributes.CONTROLLER).orElse(null))
                            || !validTarget.test(game, targetMinion)) {
                        StandardGameActions.discardPlayedMasterCard(game, actionView);
                        return;
                    }
                    StandardGameActions.putPlayedMasterInPlay(game, actionView, targetMinion);
                });
    }

    /**
     * Creates the provided action definition for {@code Saulot's Avenging Fist},
     * allowing the
     * attached Salubri to enter combat with a non-Salubri vampire as a directed
     * action (+1 stealth
     * if targeting a Tremere).
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsAvengingFistRush() {
        return GameActionDefinitionBuilder.create(SAULOTS_AVENGING_FIST_RUSH)
                .name("Enter Combat (Saulot's Avenging Fist)")
                .action(ActionDefinition.builder(SAULOTS_AVENGING_FIST_RUSH)
                        .enterCombat()
                        .directed(true)
                        .requiredClans("Salubri")
                        .baseStealth((game, action) -> action.targetMinion()
                                .map(t -> hasClan(Clan.TREMERE).test(game, t) ? 1 : 0)
                                .orElse(0))
                        .resolveAction((game, action) -> action.targetMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(t -> isReady().test(game, t) && !t.isAnyContested()
                                        && isVampire().test(game, t) && !hasClan(Clan.SALUBRI).test(game, t))
                                .ifPresent(t -> CombatView.createFromAction(game, action, t.id(), false)))
                        .build())
                .assignable(allOf(isVampire(), hasClan(Clan.SALUBRI)))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                        && isReady().test(game, v)
                        && !v.isAnyContested()
                        && !hasClan(Clan.SALUBRI).test(game, v)
                        && !isMinionImmuneToOtherPlayerAction(subject.controllerId(), v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready non-Salubri vampire to enter combat with")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID ctrlId = actionView.controllerId();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v) && !v.isAnyContested())
                                    .filter(v -> !hasClan(Clan.SALUBRI).test(game, v))
                                    .filter(v -> !isMinionImmuneToOtherPlayerAction(ctrlId, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build());
    }

    /**
     * Creates the provided game action definition for
     * {@code Saulot's Guiding Wisdom}, allowing
     * the attached Salubri to lock during any referendum to force a vampire to
     * abstain.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsGuidingWisdomAbstain() {
        return GameActionDefinitionBuilder.create(SAULOTS_GUIDING_WISDOM_ABSTAIN)
                .name("Force Abstain (Saulot's Guiding Wisdom)")
                .use()
                .assignable(allOf(isVampire(), hasClan(Clan.SALUBRI)))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.attachedToId().map(subject.id()::equals).orElse(false)
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isAnyContested()
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView ref = refOpt.get();
                    if (ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || (ref.state() != ReferendumState.PRE_POLLING
                            && ref.state() != ReferendumState.POLLING)) {
                        return false;
                    }
                    return game.views().anyMatch(v -> isVampire().test(game, v)
                            && isReady().test(game, v)
                            && !v.isAnyContested()
                            && !ref.isMinionAbstaining(v.id()));
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire to force to abstain")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            Optional<ReferendumView> refOpt = game.view().currentReferendum();
                            if (refOpt.isEmpty()) {
                                return List.of();
                            }
                            ReferendumView ref = refOpt.get();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v) && !v.isAnyContested())
                                    .filter(v -> !ref.isMinionAbstaining(v.id()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    View actor = actionView.subject().orElse(null);
                    UUID targetId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || actor == null || !isReadyAndUnlocked().test(game, actor)
                            || targetId == null || !game.hasView(targetId)
                            || ref == null || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        return;
                    }
                    actor.set(Attributes.LOCKED, true);
                    ref.cancelMinionVotesAndAbstain(targetId, "Saulot's Guiding Wisdom");
                });
    }

    /**
     * Creates the provided game action definition for
     * {@code Saulot's Guiding Wisdom}, allowing
     * the attached Salubri to lock once per turn before range is determined to end
     * a combat
     * involving another minion controlled by its Methuselah.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsGuidingWisdomEndCombat() {
        return GameActionDefinitionBuilder.create(SAULOTS_GUIDING_WISDOM_END_COMBAT)
                .name("End Combat (Saulot's Guiding Wisdom)")
                .use()
                .assignable(allOf(isVampire(), hasClan(Clan.SALUBRI)))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || !provider.attachedToId().map(subject.id()::equals).orElse(false)
                            || provider.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isAnyContested()
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    Optional<CombatView> combatOpt = game.view().currentCombat();
                    if (combatOpt.isEmpty()) {
                        return false;
                    }
                    CombatView combat = combatOpt.get();
                    if (combat.step() != CombatStep.BEFORE_RANGE) {
                        return false;
                    }
                    UUID selfId = subject.id();
                    if (selfId.equals(combat.actingMinionId()) || selfId.equals(combat.defendingMinionId())) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    return controllerId != null
                            && (controllerId.equals(combat.actingPlayerId())
                            || controllerId.equals(combat.defendingPlayerId()));
                })
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    View actor = actionView.subject().orElse(null);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                            || provider.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                            || actor == null || !isReadyAndUnlocked().test(game, actor)
                            || combat == null || combat.step() != CombatStep.BEFORE_RANGE) {
                        return;
                    }
                    provider.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    actor.set(Attributes.LOCKED, true);
                    combat.enterEndOfCombat();
                });
    }

    /**
     * Creates the provided action definition for {@code Saulot's Healing Touch},
     * allowing the
     * attached Salubri to add 1 blood or life to another ready minion (not to
     * exceed starting life)
     * as a +1 stealth undirected action.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder saulotsHealingTouchHeal() {
        return GameActionDefinitionBuilder.create(SAULOTS_HEALING_TOUCH_HEAL)
                .name("Heal Minion (Saulot's Healing Touch)")
                .action(ActionDefinition.builder(SAULOTS_HEALING_TOUCH_HEAL)
                        .directed(false)
                        .requiredClans("Salubri")
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> isReady().test(game, t) && !t.isAnyContested()
                                        && !t.id().equals(action.actingMinionId()))
                                .ifPresent(target -> {
                                    if (isVampire().test(game, target)) {
                                        gainBloodCapped(target, 1);
                                    } else {
                                        int startingLife = target.optionalCard()
                                                .map(c -> c.get(Card.LIFE))
                                                .map(Conversions::toInteger)
                                                .orElse(0);
                                        int currentLife = target.optionalInteger(Attributes.LIFE, 0);
                                        if (startingLife > 0 && currentLife < startingLife) {
                                            target.set(Attributes.LIFE, currentLife + 1);
                                        }
                                    }
                                }))
                        .build())
                .assignable(allOf(isVampire(), hasClan(Clan.SALUBRI)))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && provider.isInPlay()
                        && !provider.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                        && game.views().anyMatch(v -> !v.id().equals(subject.id())
                        && isMinion().test(game, v)
                        && isReady().test(game, v)
                        && !v.isAnyContested()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready minion to gain 1 blood or life")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID selfId = actionView.subjectId().orElse(null);
                            return game.views()
                                    .filter(v -> !v.id().equals(selfId))
                                    .filter(v -> isMinion().test(game, v))
                                    .filter(v -> isReady().test(game, v) && !v.isAnyContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build());
    }

    /**
     * Creates the provided game action definition for {@code Curmudgeon} allowing
     * its
     * controller to choose a minion controlled by their prey during the prey's
     * unlock phase.
     *
     * @return the configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder curmudgeonChooseTarget() {
        return GameActionDefinitionBuilder.create(CURMUDGEON_CHOOSE_TARGET)
                .name("Choose Curmudgeon Target")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isVampire(),
                        isReady(),
                        inPhase(Phase.UNLOCK),
                        inWindow(GameWindow.UNLOCK_PHASE),
                        (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || subject.isAnyContested()
                            || !provider.attachedToId().map(subject.id()::equals).orElse(false)
                            || provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalId(Attributes.CURMUDGEON_TARGET).isPresent()) {
                        return false;
                    }
                    UUID controllerId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || !isControlledBy(provider, controllerId)) {
                        return false;
                    }
                    PlayerView controller = game.view().player(controllerId);
                    UUID preyId = controller.optionalId(Attributes.PREY).orElse(null);
                    if (preyId == null || !preyId.equals(game.view().activePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && isMinion().test(game, v)
                            && v.isInPlay()
                            && !v.isAnyContested());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire you control for this Archetype")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            PlayerView controller = game.view().player(actionView.controllerId());
                            UUID preyId = controller.optionalId(Attributes.PREY).orElse(null);
                            if (preyId == null) {
                                return List.of();
                            }
                            return game.views()
                                    .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isMinion().test(game, v))
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View card = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "curmudgeonChooseTarget")
                                    .noSuchElement("Provider is missing for Curmudgeon target choice")
                                    .build());
                    UUID targetMinionId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    card.set(Attributes.CURMUDGEON_TARGET, targetMinionId);
                });
    }

    /**
     * Creates the standard game action definition for the {@code Dabbler}
     * post-action prompt
     * letting the controller choose between gaining 1 blood or burning 1 blood to
     * unlock.
     *
     * @return the {@link GameActionDefinition} for the Dabbler choice prompt
     */
    public static GameActionDefinition dabblerChoice() {
        return GameActionDefinitionBuilder.create(DABBLER_CHOICE_ACTION)
                .name("Dabbler")
                .use()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument
                        .builder(Attributes.DABBLER_CHOICE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose how to use Dabbler (or decline)")
                        .options(av -> {
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            opts.add(new ArgumentPromptSpec.OptionItem(
                                    DABBLER_OPTION_GAIN_BLOOD, "Gain 1 blood"));
                            View actor = av.subject().orElse(null);
                            if (actor != null
                                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && actor.optionalBoolean(Attributes.LOCKED, false)
                                    && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                opts.add(new ArgumentPromptSpec.OptionItem(
                                        DABBLER_OPTION_BURN_TO_UNLOCK, "Burn 1 blood to unlock"));
                            }
                            opts.add(new ArgumentPromptSpec.OptionItem("DECLINE", "Decline (do not use Dabbler)"));
                            return opts;
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "dabblerChoice")
                                    .noSuchElement("Subject is missing for Dabbler choice")
                                    .build());
                    String choice = actionView.optionalString(Attributes.DABBLER_CHOICE)
                            .orElse("DECLINE");
                    if ("DECLINE".equals(choice)) {
                        return;
                    }
                    View arch = actionView.provider()
                            .or(() -> findUnusedAttachedArchetype(actor, ARCHETYPE_DABBLER))
                            .orElse(null);
                    if (arch != null) {
                        arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    }
                    if (DABBLER_OPTION_BURN_TO_UNLOCK.equals(choice)
                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && actor.optionalBoolean(Attributes.LOCKED, false)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        payBlood(actor, 1);
                        actor.set(Attributes.LOCKED, false);
                    } else if (DABBLER_OPTION_GAIN_BLOOD.equals(choice)) {
                        gainBloodCapped(actor, 1);
                    }
                })
                .build();
    }

    /**
     * Records any card disciplines printed on {@code sourceCard} onto
     * {@code action}
     * in {@link Attributes#ACTION_DISCIPLINES_USED} for {@code Dabbler}.
     *
     * @param action     the active {@link ActionView}, may be {@code null}
     * @param sourceCard the card view played during the action, may be {@code null}
     */
    public static void recordActionDisciplines(ActionView action, View sourceCard) {
        Objects.requireNonNull(action, "action is null");
        if (sourceCard == null) {
            return;
        }
        Optional<Card> cardOpt = sourceCard.optionalCard();
        if (cardOpt.isEmpty()) {
            return;
        }
        Card card = cardOpt.get();
        Set<String> disciplines = new LinkedHashSet<>();
        String existing = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (!existing.isBlank()) {
            for (String token : existing.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty()) {
                    disciplines.add(trimmed);
                }
            }
        }
        boolean added = false;
        boolean isActionSourceCard = action.optionalId(Attributes.SOURCE_CARD)
                .map(sourceCard.id()::equals)
                .orElse(false);
        List<String> chosen = isActionSourceCard ? action.effectDisciplines() : List.of();
        if (!chosen.isEmpty()) {
            for (String code : chosen) {
                String resolved = code.length() == 3
                        ? net.vekn.vtes.cards.DisciplineHelper.toDiscipline(code)
                        : code;
                if (resolved != null && !resolved.isBlank() && disciplines.add(resolved)) {
                    added = true;
                }
            }
        } else {
            for (String discipline : Disciplines.ALL) {
                if (card.get(discipline) != null && disciplines.add(discipline)) {
                    added = true;
                }
            }
        }
        if (added) {
            action.set(Attributes.ACTION_DISCIPLINES_USED, String.join(",", disciplines));
        }
    }

    /**
     * Records the discipline(s) of a modifier or combat card that was canceled as it was played
     * onto the active {@link ActionView} for {@code Dabbler} ({@code 100485}) per
     * {@code [ANK 20220411]}.
     *
     * @param game            the current game instance
     * @param cancelledAction the canceled {@link GameActionView}
     */
    public static void recordCancelledCardDisciplines(Game game, GameActionView cancelledAction) {
        if (game == null || cancelledAction == null) {
            return;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return;
        }
        UUID subjectId = cancelledAction.subject().map(View::id).orElse(null);
        if (subjectId == null || !subjectId.equals(action.actingMinionId())) {
            return;
        }
        View sourceCard = cancelledAction.provider()
                .filter(v -> v.optionalCard().isPresent())
                .orElse(null);
        recordActionDisciplines(action, sourceCard, cancelledAction.definition().requiredDisciplines());
    }

    /**
     * Records the specific {@code usedDisciplines} (falling back to {@code sourceCard}'s printed
     * disciplines only when {@code usedDisciplines} is empty) on {@code action} for
     * {@code Dabbler} ({@code 100485}).
     *
     * @param action          the active action view
     * @param sourceCard      the played card view, may be {@code null}
     * @param usedDisciplines the discipline codes actually used to play {@code sourceCard}
     */
    public static void recordActionDisciplines(ActionView action, View sourceCard, List<String> usedDisciplines) {
        if (action == null) {
            return;
        }
        Set<String> disciplines = new LinkedHashSet<>();
        String existing = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (!existing.isBlank()) {
            for (String token : existing.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty()) {
                    disciplines.add(trimmed);
                }
            }
        }
        boolean added = false;
        if (usedDisciplines != null && !usedDisciplines.isEmpty()) {
            for (String code : usedDisciplines) {
                String resolved = code.length() == 3
                        ? net.vekn.vtes.cards.DisciplineHelper.toDiscipline(code)
                        : code;
                if (resolved != null && !resolved.isBlank() && disciplines.add(resolved)) {
                    added = true;
                }
            }
        } else if (sourceCard != null) {
            Card card = sourceCard.optionalCard().orElse(null);
            if (card != null) {
                for (String discipline : Disciplines.ALL) {
                    if (card.get(discipline) != null && disciplines.add(discipline)) {
                        added = true;
                    }
                }
            }
        }
        if (added) {
            action.set(Attributes.ACTION_DISCIPLINES_USED, String.join(",", disciplines));
        }
    }

    private static Optional<View> findUnusedAttachedArchetype(View minion, String cardId) {
        if (minion == null || cardId == null || !minion.isInPlay()) {
            return Optional.empty();
        }
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(v.game(), v))
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> !v.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false))
                .findFirst();
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when a minion action
     * resolves
     * successfully ({@code Perfectionist}, {@code Cavalier}, and
     * {@code Capitalist}), and marks
     * {@link Attributes#SUCCEEDED_ACTION_THIS_TURN} for {@code Loner}.
     *
     * @param game    the current game instance
     * @param action  the successfully resolved minion action
     * @param effects attached action effects from {@code action}
     */
    public static void applySuccessfulActionArchetypes(
            Game game, ActionView action, List<ActionEffectView> effects) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        View actor = action.actingMinion();
        if (!actor.isInPlay() || actor.isAnyContested()) {
            return;
        }
        actor.set(Attributes.SUCCEEDED_ACTION_THIS_TURN, true);

        boolean reactionCardPlayed = (effects != null && effects.stream()
                .anyMatch(e -> e.definition().effectKind() == GameActionType.REACTION
                        && e.optionalId(Attributes.SOURCE_CARD).isPresent()))
                || action.optionalString(Attributes.CANCELLED_PLAYED_CARDS)
                .map(raw -> raw.contains("REACTION:"))
                .orElse(false);
        if (!reactionCardPlayed) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_PERFECTIONIST).ifPresent(arch -> {
                if (game.gameActionDefinitions().findById("101388:gain_blood").isPresent()) {
                    openArchetypeOptionalPrompt(game, "101388:gain_blood",
                            action.actingPlayerId(), arch.id(), actor.id());
                } else {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    gainBloodCapped(actor, 1);
                }
            });
        }

        if (action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) >= 1) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_CAVALIER).ifPresent(arch -> {
                if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && actor.optionalBoolean(Attributes.LOCKED, false)
                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    if (game.gameActionDefinitions().findById("100310:unlock_choice").isPresent()) {
                        openArchetypeOptionalPrompt(game, "100310:unlock_choice",
                                action.actingPlayerId(), arch.id(), actor.id());
                    } else {
                        payBlood(actor, 1);
                        actor.set(Attributes.LOCKED, false);
                        arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    }
                }
            });
        }

        if (action.actionKind() == ActionKind.BLEED) {
            UUID actingPlayerId = action.actingPlayerId();
            UUID preyId = game.view().player(actingPlayerId).optionalId(Attributes.PREY).orElse(null);
            boolean bledPreySuccessfully = preyId != null
                    && preyId.equals(action.targetPlayerId().orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1
                    && !action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false);
            if (bledPreySuccessfully) {
                findUnusedAttachedArchetype(actor, ARCHETYPE_CAPITALIST).ifPresent(arch -> {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    gainBloodCapped(actor, 1);
                });
                if (!actor.isAnyContested()
                        && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && "201754".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))) {
                    gainBloodCapped(actor, 1);
                }
            }
            if ("201751".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer();
                if (!actingPlayer.isOusted()) {
                    actingPlayer.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                            actingPlayer.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0) + 1);
                    if (actingPlayer.hand().size() < actingPlayer.effectiveHandSize()) {
                        net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, actingPlayer.id());
                    }
                }
            }
            if (!actor.isAnyContested()
                    && "201801".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer();
                if (!actingPlayer.isOusted()) {
                    actingPlayer.set(Attributes.BONUS_TRANSFERS_THIS_TURN,
                            actingPlayer.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0) + 1);
                }
            }
        }
    }

    /**
     * Applies {@code Archetype} triggers fired when a minion action is blocked
     * before combat
     * begins ({@code Rebel} and {@code Curmudgeon}).
     *
     * @param game    the current game instance
     * @param action  the blocked minion action
     * @param blocker the blocking minion view, may be {@code null}
     */
    public static void applyBlockedActionArchetypes(Game game, ActionView action, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        UUID actingMinionId = action.actingMinionId();
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ARCHETYPE_CURMUDGEON.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> actingMinionId.equals(v.optionalId(Attributes.CURMUDGEON_TARGET).orElse(null)))
                .toList()
                .forEach(arch -> arch.optionalId(Attributes.ATTACHED_TO)
                        .map(game::getView)
                        .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !host.isAnyContested())
                        .ifPresent(host -> {
                            if (game.gameActionDefinitions().findById("100482:lock_choice").isPresent()) {
                                openArchetypeOptionalPrompt(game, "100482:lock_choice",
                                        arch.controllerId(), arch.id(), host.id());
                            } else {
                                arch.set(Attributes.LOCKED, true);
                                gainBloodCapped(host, 1);
                            }
                        }));

        applyRebelBeforeBlock(game, action, blocker);
    }

    /**
     * Applies the {@code Rebel} ({@code 101564}) pre-block blood gain immediately when a block
     * succeeds, before the {@code ACTION_BLOCKED} window opens ({@code [LSJ 20050126]}).
     * Idempotent via {@link Attributes#ARCHETYPE_USED_THIS_TURN} and a per-action guard flag.
     *
     * @param game    the current game instance
     * @param action  the blocked minion action
     * @param blocker the blocking minion view, may be {@code null}
     */
    public static void applyRebelBeforeBlock(Game game, ActionView action, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        if (blocker == null || !blocker.isInPlay() || blocker.isAnyContested()
                || action.optionalBoolean("rebelArchetypeApplied", false)) {
            return;
        }
        View actor = action.actingMinion();
        boolean politicalOrTitled = action.actionKind() == ActionKind.POLITICAL
                || isTitled().test(game, actor);
        if (!politicalOrTitled) {
            return;
        }
        findUnusedAttachedArchetype(blocker, ARCHETYPE_REBEL).ifPresent(arch -> {
            action.set("rebelArchetypeApplied", true);
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(blocker, 1);
        });
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when combat ends
     * ({@code Bravo}, {@code Monster}, and {@code Sociopath}).
     *
     * @param game              the current game instance
     * @param actingMinionId    UUID of the acting combatant
     * @param defendingMinionId UUID of the defending combatant
     * @param action            optional parent action (still
     *                          {@link ActionState#IN_COMBAT} or null)
     */
    public static void applyPostCombatArchetypes(
            Game game, UUID actingMinionId, UUID defendingMinionId, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        View acting = actingMinionId != null ? game.getView(actingMinionId) : null;
        View defending = defendingMinionId != null ? game.getView(defendingMinionId) : null;

        if (action != null
                && action.actionKind() == ActionKind.ENTER_COMBAT
                && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                && acting != null
                && acting.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !acting.isAnyContested()) {
            findUnusedAttachedArchetype(acting, ARCHETYPE_BRAVO).ifPresent(arch -> {
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                gainBloodCapped(acting, 1);
            });
        }

        applyMonsterAfterCombat(game, acting, defending);
        applyMonsterAfterCombat(game, defending, acting);
        applySociopathAfterCombat(acting, defending);
        applySociopathAfterCombat(defending, acting);
    }

    private static void applyMonsterAfterCombat(Game game, View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isAnyContested()
                || !self.optionalBoolean(Attributes.LOCKED, false)
                || self.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return;
        }
        boolean opponentNotReady = opponent == null
                || opponent.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY;
        if (!opponentNotReady) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_MONSTER).ifPresent(arch -> {
            UUID ctrlId = self.controllerId();
            if (game.gameActionDefinitions() != null
                    && game.gameActionDefinitions().findById("101242:unlock").isPresent()) {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        "101242:unlock",
                        ctrlId,
                        ctrlId,
                        null,
                        java.util.Map.of(
                                Attributes.TARGET_MINION, self.id().toString(),
                                Attributes.TARGET_CARD, arch.id().toString()));
            } else {
                payBlood(self, 1);
                self.set(Attributes.LOCKED, false);
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            }
        });
    }

    private static void applySociopathAfterCombat(View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isAnyContested()) {
            return;
        }
        Region opponentRegion = opponent == null
                ? Region.ASH_HEAP
                : opponent.optionalEnum(Attributes.REGION, Region.class, null);
        boolean opponentTorporOrBurned = opponentRegion == Region.TORPOR || opponentRegion == Region.ASH_HEAP;
        if (!opponentTorporOrBurned) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_SOCIOPATH).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(self, 1);
        });
    }

    /**
     * Applies once-per-turn {@code Creep Show} archetype triggers when an opposing
     * minion in combat
     * plays a {@link StrikeKind#DODGE} or {@link StrikeKind#COMBAT_ENDS} strike.
     *
     * @param game               the current game instance
     * @param self               the minion opposing the strike
     * @param opponent           the minion playing the strike
     * @param opponentStrikeKind the resolved strike kind of {@code opponent}
     */
    public static void applyStrikeArchetypes(
            Game game, View self, View opponent, StrikeKind opponentStrikeKind) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(self, "self is null");
        if (!self.isInPlay() || self.isAnyContested()) {
            return;
        }
        if (opponentStrikeKind != StrikeKind.DODGE && opponentStrikeKind != StrikeKind.COMBAT_ENDS) {
            return;
        }
        findUnusedAttachedArchetype(self, ARCHETYPE_CREEP_SHOW).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(self, 1);
        });
    }

    /**
     * Applies once-per-turn {@code Archetype} triggers fired when a referendum
     * resolves
     * ({@code Guru} when the calling vampire's referendum passes, and
     * {@code Traditionalist}
     * when a vampire casts votes or ballots against a referendum that fails).
     *
     * @param game       the current game instance
     * @param referendum the resolved referendum
     * @param outcome    the referendum outcome ({@link ReferendumOutcome#PASSED} or
     *                   {@link ReferendumOutcome#FAILED})
     */
    public static void applyReferendumArchetypes(
            Game game, ReferendumView referendum, ReferendumOutcome outcome) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(outcome, "outcome is null");
        if (outcome == ReferendumOutcome.PASSED && !referendum.isBloodHunt()) {
            referendum.callingMinion()
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !caller.isAnyContested())
                    .ifPresent(caller -> findUnusedAttachedArchetype(caller, ARCHETYPE_GURU).ifPresent(arch -> {
                        arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                        gainBloodCapped(caller, 1);
                    }));
        } else if (outcome == ReferendumOutcome.FAILED) {
            for (UUID minionId : referendum.minionsWhoVotedAgainst()) {
                game.views()
                        .filter(v -> minionId.equals(v.id()))
                        .findFirst()
                        .filter(minion -> minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !minion.isAnyContested())
                        .ifPresent(minion -> findUnusedAttachedArchetype(minion, ARCHETYPE_TRADITIONALIST)
                                .ifPresent(arch -> {
                                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                                    gainBloodCapped(minion, 1);
                                }));
            }
        }
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isAnyContested())
                    .filter(caller -> !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, caller))
                    .filter(caller -> "201570".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> caller.set(Attributes.SYBREN_UNLOCK_READY, true));
            referendum.callingMinion()
                    .filter(caller -> !caller.isAnyContested())
                    .filter(caller -> "201698".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(ignored -> {
                        PlayerView p = referendum.callingPlayer();
                        if (!p.isOusted()) {
                            p.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                                    p.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) + 2);
                            if (p.hand().size() < p.effectiveHandSize()) {
                                game.queue().push(Events.drawToHandsize(p.id()));
                            }
                        }
                    });
        }
        if (outcome == ReferendumOutcome.FAILED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isAnyContested())
                    .filter(caller -> "201799".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> {
                        caller.set(Attributes.LOCKED, true);
                        caller.set(Attributes.STUN_COUNTERS, 1);
                    });
        }
    }

    /**
     * Applies the {@code Loner} archetype trigger at the start of
     * {@code activePlayer}'s
     * {@link Phase#INFLUENCE} if exactly one controlled minion attempted an action
     * this turn,
     * succeeded, and is ready.
     *
     * @param game         the current game instance
     * @param activePlayer the active Methuselah entering {@link Phase#INFLUENCE}
     */
    public static void applyInfluencePhaseArchetypes(Game game, PlayerView activePlayer) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(activePlayer, "activePlayer is null");
        UUID playerId = activePlayer.id();
        List<View> attempted = game.views()
                .filter(View::isInPlay)
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false))
                .toList();
        if (attempted.size() != 1) {
            return;
        }
        View loneMinion = attempted.getFirst();
        if (loneMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || loneMinion.isAnyContested()
                || !loneMinion.optionalBoolean(Attributes.SUCCEEDED_ACTION_THIS_TURN, false)) {
            return;
        }
        findUnusedAttachedArchetype(loneMinion, ARCHETYPE_LONER).ifPresent(arch -> {
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
            gainBloodCapped(loneMinion, 1);
        });
    }

    /**
     * Applies the once-per-turn {@code Dabbler} archetype trigger after an action
     * resolves
     * (successful or not) during which the acting vampire used 3 or more distinct
     * disciplines
     * to play cards.
     *
     * @param game   the current game instance
     * @param action the resolved action
     */
    public static void applyPostActionArchetypes(Game game, ActionView action) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        applyVenceslavaPostAction(game, action);
        String raw = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (raw.isBlank()) {
            return;
        }
        long distinctCount = java.util.Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .count();
        if (distinctCount < 3) {
            return;
        }
        View actor = action.actingMinion();
        if (actor.isInPlay() && !actor.isAnyContested()) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_DABBLER).ifPresent(arch ->
                    openArchetypeOptionalPrompt(game, DABBLER_CHOICE_ACTION,
                            action.actingPlayerId(), arch.id(), actor.id()));
        }
    }

    private static void openArchetypeOptionalPrompt(
            Game game, String actionId, UUID controllerId, UUID providerId, UUID subjectId) {
        if (game == null || actionId == null || controllerId == null || subjectId == null) {
            return;
        }
        UUID promptId = UUID.randomUUID();
        Entity.Builder promptBuilder = Entity.builder()
                .id(promptId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, controllerId)
                .attribute(Attributes.CONTROLLER, controllerId)
                .attribute(Attributes.GAME_ACTION_ID, actionId)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                .attribute(Attributes.SUBJECT, subjectId);
        if (providerId != null) {
            promptBuilder.attribute(Attributes.PROVIDER, providerId);
        }
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> promptBuilder.attribute(Attributes.PARENT, parentId));
        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(parentLogId -> promptBuilder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
        game.registerEntity(promptBuilder.build());
        game.view().set(Attributes.GAME_ACTION, promptId);
        GameActionView promptView = game.getView(promptId, GameActionView.class);
        promptView.initGameAction();
        game.view().recordActionLog(promptView);
    }

    /**
     * Applies {@code Conniver} archetype triggers when {@code victim} loses pool
     * during a turn
     * that is neither the {@code Conniver} controller's turn nor {@code victim}'s
     * turn.
     *
     * @param game   the current game instance
     * @param victim the Methuselah who lost pool
     */
    public static void applyPreyPoolLossArchetypes(Game game, PlayerView victim) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(victim, "victim is null");
        if (game.views().noneMatch(GameView.class::isInstance)) {
            return;
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId == null || activePlayerId.equals(victim.id())) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ARCHETYPE_CONNIVER.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(arch -> {
                    UUID controllerId = arch.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (controllerId == null || activePlayerId.equals(controllerId)) {
                        return;
                    }
                    PlayerView controller = game.view().player(controllerId);
                    if (!victim.id().equals(controller.optionalId(Attributes.PREY).orElse(null))) {
                        return;
                    }
                    arch.optionalId(Attributes.ATTACHED_TO)
                            .map(game::getView)
                            .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !host.isAnyContested())
                            .ifPresent(host -> {
                                if (game.gameActionDefinitions().findById("100407:lock_choice").isPresent()) {
                                    openArchetypeOptionalPrompt(game, "100407:lock_choice",
                                            controllerId, arch.id(), host.id());
                                } else {
                                    arch.set(Attributes.LOCKED, true);
                                    gainBloodCapped(host, 1);
                                }
                            });
                });
    }
}
