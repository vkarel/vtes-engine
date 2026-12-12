package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNoArchetype;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_BRAVO;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_CAPITALIST;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_CAVALIER;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_CONNIVER;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_CREEP_SHOW;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_CURMUDGEON;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_DABBLER;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_GURU;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_LONER;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_MONSTER;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_PERFECTIONIST;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_REBEL;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_SOCIOPATH;
import static net.vekn.vtes.effects.standard.StandardGameActions.ARCHETYPE_TRADITIONALIST;
import static net.vekn.vtes.effects.standard.StandardGameActions.BLEED;
import static net.vekn.vtes.effects.standard.StandardGameActions.CURMUDGEON_CHOOSE_TARGET;
import static net.vekn.vtes.effects.standard.StandardGameActions.DABBLER_CHOICE_ACTION;
import static net.vekn.vtes.effects.standard.StandardGameActions.DABBLER_OPTION_BURN_TO_UNLOCK;
import static net.vekn.vtes.effects.standard.StandardGameActions.DABBLER_OPTION_GAIN_BLOOD;
import static net.vekn.vtes.effects.standard.StandardGameActions.READY_MINION_ACTION;
import static net.vekn.vtes.effects.standard.StandardGameActions.SAULOTS_AVENGING_FIST_RUSH;
import static net.vekn.vtes.effects.standard.StandardGameActions.SAULOTS_GUIDING_WISDOM_ABSTAIN;
import static net.vekn.vtes.effects.standard.StandardGameActions.SAULOTS_GUIDING_WISDOM_END_COMBAT;
import static net.vekn.vtes.effects.standard.StandardGameActions.SAULOTS_HEALING_TOUCH_HEAL;
import static net.vekn.vtes.effects.standard.StandardGameActions.applyVenceslavaPostAction;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainBloodCapped;
import static net.vekn.vtes.effects.standard.StandardGameActions.isControlledBy;
import static net.vekn.vtes.effects.standard.StandardGameActions.payBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.payPool;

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
                : allOf(isVampire(), hasNoArchetype());
        BiPredicate<Game, View> validTarget = sabbatOnly
                ? allOf(baseTarget, hasSect(Sect.SABBAT))
                : baseTarget;
        Region[] regions = readyOnly
                ? new Region[] { Region.READY }
                : new Region[] { Region.READY, Region.TORPOR };
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(allOf(inPhase(Phase.MASTER), controlsMinionMatching(validTarget)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(regions)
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
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "archetypeMaster")
                                    .noSuchElement("Subject is missing for archetype master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    targetMinion.attachView(card);
                    card.syncProvidedGameActions();
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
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
                ? allOf(isVampire(), hasClan("Salubri"), hasSect(Sect.INDEPENDENT), hasNoArchetype())
                : allOf(isVampire(), hasClan("Salubri"), hasNoArchetype());
        BiPredicate<Game, View> baseUsable = allOf(
                inPhase(Phase.MASTER),
                controlsMinionMatching(allOf(isReady(), hasClan("Salubri"))),
                controlsMinionMatching(validTarget));
        BiPredicate<Game, View> usable = poolCost > 0
                ? allOf(baseUsable, canPayPool(poolCost))
                : baseUsable;
        return GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(usable)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                    View card = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "salubriArchetypeMaster")
                                    .noSuchElement("Subject is missing for Salubri archetype master action")
                                    .build());
                    View targetMinion = game.getView(actionView.mandatoryId(Attributes.TARGET_MINION));
                    card.moveTo(Region.IN_PLAY);
                    targetMinion.attachView(card);
                    game.checkContest(card);
                    card.syncProvidedGameActions();
                    if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                        card.controller().reconcile();
                    }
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
                        .baseStealth((game, action) -> action.targetMinion()
                                .map(t -> hasClan("Tremere").test(game, t) ? 1 : 0)
                                .orElse(0))
                        .resolveAction((game, action) -> action.targetMinionId()
                                .ifPresent(tId -> CombatView.createFromAction(game, action, tId, false)))
                        .build())
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && game.views().anyMatch(v -> isVampire().test(game, v)
                                && isReady().test(game, v)
                                && !hasClan("Salubri").test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            return game.views()
                                    .filter(v -> isVampire().test(game, v))
                                    .filter(v -> isReady().test(game, v))
                                    .filter(v -> !hasClan("Salubri").test(game, v))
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
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isContested()) {
                        return false;
                    }
                    Optional<ReferendumView> refOpt = game.view().currentReferendum();
                    if (refOpt.isEmpty()) {
                        return false;
                    }
                    ReferendumView ref = refOpt.get();
                    return game.views().anyMatch(v -> isVampire().test(game, v)
                            && isReady().test(game, v)
                            && !ref.isMinionAbstaining(v.id()));
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                                    .filter(v -> isReady().test(game, v))
                                    .filter(v -> !ref.isMinionAbstaining(v.id()))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .evaluate((game, actionView) -> {
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomAbstain")
                                    .noSuchElement("Subject is missing for Guiding Wisdom abstain")
                                    .build());
                    UUID targetId = actionView.mandatoryId(Attributes.TARGET_MINION);
                    actor.set(Attributes.LOCKED, true);
                    game.view().currentReferendum().ifPresent(ref -> ref.cancelMinionVotesAndAbstain(targetId, "Saulot's Guiding Wisdom"));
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
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                            || !isReadyAndUnlocked().test(game, subject)
                            || subject.isContested()) {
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
                    View provider = actionView.provider()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomEndCombat")
                                    .noSuchElement("Provider is missing for Guiding Wisdom end combat")
                                    .build());
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "saulotsGuidingWisdomEndCombat")
                                    .noSuchElement("Subject is missing for Guiding Wisdom end combat")
                                    .build());
                    provider.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    actor.set(Attributes.LOCKED, true);
                    game.view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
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
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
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
                .assignable(allOf(isVampire(), hasClan("Salubri")))
                .usable(READY_MINION_ACTION)
                .usable((game, provider, subject) -> game != null
                        && provider != null
                        && subject != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && game.views().anyMatch(v -> !v.id().equals(subject.id())
                                && isMinion().test(game, v)
                                && isReady().test(game, v)))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(actionView -> {
                            Game game = actionView.game();
                            UUID selfId = actionView.subjectId().orElse(null);
                            return game.views()
                                    .filter(v -> !v.id().equals(selfId))
                                    .filter(v -> isMinion().test(game, v))
                                    .filter(v -> isReady().test(game, v))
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
                .usable(allOf(isVampire(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE)))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isContested()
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
                            && v.isInPlay());
                })
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
                                    .filter(View::isInPlay)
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
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(DABBLER_OPTION_GAIN_BLOOD, DABBLER_OPTION_GAIN_BLOOD),
                                new ArgumentPromptSpec.OptionItem(DABBLER_OPTION_BURN_TO_UNLOCK,
                                        DABBLER_OPTION_BURN_TO_UNLOCK)))
                        .build())
                .evaluate((game, actionView) -> {
                    View actor = actionView.subject()
                            .orElseThrow(() -> TraceContext.of(actionView, "dabblerChoice")
                                    .noSuchElement("Subject is missing for Dabbler choice")
                                    .build());
                    String choice = actionView.optionalString(Attributes.DABBLER_CHOICE)
                            .orElse(DABBLER_OPTION_GAIN_BLOOD);
                    if (DABBLER_OPTION_BURN_TO_UNLOCK.equals(choice)
                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && actor.optionalBoolean(Attributes.LOCKED, false)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        payBlood(actor, 1);
                        actor.set(Attributes.LOCKED, false);
                    } else {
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
        if (action == null || sourceCard == null) {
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
        List<String> chosen = action.effectDisciplines();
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

    private static Optional<View> findUnusedAttachedArchetype(View minion, String cardId) {
        if (minion == null || cardId == null || !minion.isInPlay()) {
            return Optional.empty();
        }
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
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
        Optional<View> actorOpt = action.actingMinion();
        if (actorOpt.isEmpty()) {
            return;
        }
        View actor = actorOpt.get();
        if (!actor.isInPlay() || actor.isContested()) {
            return;
        }
        actor.set(Attributes.SUCCEEDED_ACTION_THIS_TURN, true);

        boolean reactionCardPlayed = effects != null && effects.stream()
                .anyMatch(e -> e.definition().effectKind() == GameActionType.REACTION
                        && e.optionalId(Attributes.SOURCE_CARD).isPresent());
        if (!reactionCardPlayed) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_PERFECTIONIST).ifPresent(arch -> {
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                gainBloodCapped(actor, 1);
            });
        }

        if (action.optionalInteger(Attributes.PAID_BLOOD_COST, 0) >= 1) {
            findUnusedAttachedArchetype(actor, ARCHETYPE_CAVALIER).ifPresent(arch -> {
                if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && actor.optionalBoolean(Attributes.LOCKED, false)
                        && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    payBlood(actor, 1);
                    actor.set(Attributes.LOCKED, false);
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                }
            });
        }

        if (action.actionKind() == ActionKind.BLEED) {
            UUID actingPlayerId = action.actingPlayerId();
            UUID preyId = game.view().player(actingPlayerId).optionalId(Attributes.PREY).orElse(null);
            if (preyId != null && preyId.equals(action.targetPlayerId().orElse(null))) {
                findUnusedAttachedArchetype(actor, ARCHETYPE_CAPITALIST).ifPresent(arch -> {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    gainBloodCapped(actor, 1);
                });
                if ("201754".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                        && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                    gainBloodCapped(actor, 1);
                }
            }
            if ("201751".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer().orElse(null);
                if (actingPlayer != null && !actingPlayer.isOusted()) {
                    actingPlayer.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                            actingPlayer.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0) + 1);
                    if (actingPlayer.hand().size() < actingPlayer.effectiveHandSize()) {
                        game.queue().push(Events.drawToHandsize(actingPlayer.id()));
                    }
                }
            }
            if (!actor.isContested()
                    && "201801".equals(actor.optionalString(Attributes.CARD_ID).orElse(null))
                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) >= 1) {
                PlayerView actingPlayer = action.actingPlayer().orElse(null);
                if (actingPlayer != null && !actingPlayer.isOusted()) {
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
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ARCHETYPE_CURMUDGEON.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> actingMinionId.equals(v.optionalId(Attributes.CURMUDGEON_TARGET).orElse(null)))
                .toList()
                .forEach(arch -> arch.optionalId(Attributes.ATTACHED_TO)
                        .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                        .filter(host -> host.isInPlay() && !host.isContested())
                        .ifPresent(host -> {
                            arch.set(Attributes.LOCKED, true);
                            gainBloodCapped(host, 1);
                        }));

        if (blocker == null || !blocker.isInPlay() || blocker.isContested()) {
            return;
        }
        action.actingMinion()
                .filter(actor -> !actor.isContested())
                .filter(actor -> "201735".equals(actor.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(ignored -> payPool(game, game.view().player(blocker.controllerId()), 1));
        boolean politicalOrTitled = action.actionKind() == ActionKind.POLITICAL
                || action.actingMinion().map(m -> isTitled().test(game, m)).orElse(false);
        if (!politicalOrTitled) {
            return;
        }
        findUnusedAttachedArchetype(blocker, ARCHETYPE_REBEL).ifPresent(arch -> {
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
        if (game == null) {
            return;
        }
        View acting = actingMinionId != null
                ? game.views().filter(v -> actingMinionId.equals(v.id())).findFirst().orElse(null)
                : null;
        View defending = defendingMinionId != null
                ? game.views().filter(v -> defendingMinionId.equals(v.id())).findFirst().orElse(null)
                : null;

        if (action != null
                && action.actionKind() == ActionKind.ENTER_COMBAT
                && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                && acting != null
                && acting.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !acting.isContested()) {
            findUnusedAttachedArchetype(acting, ARCHETYPE_BRAVO).ifPresent(arch -> {
                arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                gainBloodCapped(acting, 1);
            });
        }

        applyMonsterAfterCombat(acting, defending);
        applyMonsterAfterCombat(defending, acting);
        applySociopathAfterCombat(acting, defending);
        applySociopathAfterCombat(defending, acting);
    }

    private static void applyMonsterAfterCombat(View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isContested()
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
            payBlood(self, 1);
            self.set(Attributes.LOCKED, false);
            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
        });
    }

    private static void applySociopathAfterCombat(View self, View opponent) {
        if (self == null
                || self.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || self.isContested()) {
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
        if (game == null || self == null || !self.isInPlay() || self.isContested()) {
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
        if (game == null || referendum == null || outcome == null) {
            return;
        }
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinion()
                    .filter(caller -> caller.isInPlay() && !caller.isContested())
                    .ifPresent(caller -> findUnusedAttachedArchetype(caller, ARCHETYPE_GURU).ifPresent(arch -> {
                        arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                        gainBloodCapped(caller, 1);
                    }));
        } else if (outcome == ReferendumOutcome.FAILED) {
            for (UUID minionId : referendum.minionsWhoVotedAgainst()) {
                game.views()
                        .filter(v -> minionId.equals(v.id()))
                        .findFirst()
                        .filter(minion -> minion.isInPlay() && !minion.isContested())
                        .ifPresent(minion -> findUnusedAttachedArchetype(minion, ARCHETYPE_TRADITIONALIST)
                                .ifPresent(arch -> {
                                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                                    gainBloodCapped(minion, 1);
                                }));
            }
        }
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201570".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> caller.set(Attributes.LOCKED, false));
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201698".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .ifPresent(ignored -> referendum.callingPlayer()
                            .filter(p -> !p.isOusted())
                            .ifPresent(p -> {
                                p.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK,
                                        p.optionalInteger(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0) + 2);
                                if (p.hand().size() < p.effectiveHandSize()) {
                                    game.queue().push(Events.drawToHandsize(p.id()));
                                }
                            }));
        }
        if (outcome == ReferendumOutcome.FAILED) {
            referendum.callingMinion()
                    .filter(caller -> !caller.isContested())
                    .filter(caller -> "201799".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(caller -> caller.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .ifPresent(caller -> {
                        caller.set(Attributes.LOCKED, true);
                        caller.set(Attributes.STUN_COUNTERS,
                                caller.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                    });
        }
        referendum.callingMinion()
                .filter(caller -> !caller.isContested())
                .filter(caller -> "201702".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(ignored -> {
                    for (UUID pid : referendum.playersWhoVotedAgainst()) {
                        payPool(game, game.view().player(pid), 1);
                    }
                });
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
        if (game == null || activePlayer == null) {
            return;
        }
        UUID playerId = activePlayer.id();
        List<View> attempted = game.views()
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false))
                .toList();
        if (attempted.size() != 1) {
            return;
        }
        View loneMinion = attempted.getFirst();
        if (loneMinion.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || loneMinion.isContested()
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
        action.actingMinion()
                .filter(actor -> actor.isInPlay() && !actor.isContested())
                .ifPresent(actor -> findUnusedAttachedArchetype(actor, ARCHETYPE_DABBLER).ifPresent(arch -> {
                    arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && actor.optionalBoolean(Attributes.LOCKED, false)
                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        UUID promptId = UUID.randomUUID();
                        Entity.Builder promptBuilder = Entity.builder()
                                .id(promptId)
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, action.actingPlayerId())
                                .attribute(Attributes.CONTROLLER, action.actingPlayerId())
                                .attribute(Attributes.GAME_ACTION_ID, DABBLER_CHOICE_ACTION)
                                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, 0)
                                .attribute(Attributes.SUBJECT, actor.id());
                        game.view().optionalId(Attributes.GAME_ACTION)
                                .ifPresent(parentId -> promptBuilder.attribute(Attributes.PARENT, parentId));
                        game.view().optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                                .ifPresent(parentLogId -> promptBuilder.attribute(Attributes.PARENT_LOG_ID, parentLogId));
                        game.registerEntity(promptBuilder.build());
                        game.view().set(Attributes.GAME_ACTION, promptId);
                        GameActionView promptView = game.getView(promptId, GameActionView.class);
                        promptView.initGameAction();
                        game.view().recordActionLog(promptView);
                    } else {
                        gainBloodCapped(actor, 1);
                    }
                }));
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
        if (game == null || victim == null || game.views().noneMatch(GameView.class::isInstance)) {
            return;
        }
        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        if (activePlayerId == null || activePlayerId.equals(victim.id())) {
            return;
        }
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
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
                            .flatMap(hostId -> game.views().filter(v -> hostId.equals(v.id())).findFirst())
                            .filter(host -> host.isInPlay() && !host.isContested())
                            .ifPresent(host -> {
                                arch.set(Attributes.LOCKED, true);
                                gainBloodCapped(host, 1);
                            });
                });
    }
}
