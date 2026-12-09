package net.vekn.vtes.effects;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.blockingMinionControlledByController;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isHuntAction;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isPoliticalAction;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Reusable card-builder factories for Wave 24 Reaction cards (51 cards in
 * {@code StandardCardsReactions}).
 */
public final class ReactionWave24Factories {

    private static final String REACTION_TYPE = "Reaction";
    private static final String COMBAT_REACT_TYPE = "Combat / Reaction";
    private static final String ACTION_REACT_TYPE = "Action / Reaction";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final String KERRIE_CARD_ID = "101040";
    private static final String ORUN_CARD_ID = "101334";
    private static final String AYE_CARD_ID = "100121";
    private static final Set<String> ALL_DISCIPLINE_KEYS = Set.of(
            "abo", "ani", "aus", "cel", "chi", "dai", "dem", "dom", "for", "mal",
            "mel", "myt", "nec", "obe", "obf", "obl", "obt", "pot", "pre", "pro",
            "qui", "san", "ser", "spi", "str", "tem", "tha", "thn", "val", "vic", "vis");

    private ReactionWave24Factories() {
    }

    /**
     * Builds {@code Bind the Night-Walker} ({@code 100161}): requires a minion with a Kerrie
     * (usable locked); during an action directed at this minion or a card on them by a vampire
     * without Auspex, the action ends unsuccessfully (once per turn per minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bindTheNightWalker(String id) {
        return CardBuilder.create(id)
                .name("Bind the Night-Walker")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.markUsedThisTurn(id));
                                    action.failFromEffect();
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, subject) -> subject != null
                                        && !subject.isUsedThisTurn(id)
                                        && hasAttachedCardId(subject, KERRIE_CARD_ID)
                                        && isDirectedAtMinionOrAttached(game, subject)
                                        && game.view().currentAction()
                                                .flatMap(ActionView::actingMinion)
                                                .map(actor -> isVampire().test(game, actor)
                                                        && !hasDisciplineLevel(actor, "aus", false))
                                                .orElse(false))));
    }

    /**
     * Builds {@code Cardinal Sin: Failure of Mission} ({@code 100295}): 2 blood, ready
     * Archbishop/Cardinal/Regent; when blocking a non-titled Sabbat vampire before block
     * resolution, attach to them (you keep control); other Methuselahs' Sabbat may enter combat
     * with them as a directed action, and any Sabbat may burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cardinalSinFailureOfMission(String id) {
        return CardBuilder.create(id)
                .name("Cardinal Sin: Failure of Mission")
                .type(REACTION_TYPE)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> attachEffectCardTo(game, eff, actor,
                                                eff.effectPlayerId().orElse(eff.controllerId())))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion(),
                                actingMinionMatches(allOf(vampireOfSect(Sect.SABBAT), isNonTitled())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Cardinal Sin: Enter Combat")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View card = action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(cid -> findView(game, cid))
                                            .orElse(null);
                                    UUID hostId = card != null ? card.optionalId(Attributes.ATTACHED_TO).orElse(null) : null;
                                    if (hostId != null) {
                                        action.set(Attributes.TARGET_MINION, hostId);
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> findView(game, hid))
                                        .map(host -> isReady().test(game, host)
                                                && !host.controllerId().equals(subject.controllerId()))
                                        .orElse(false)))
                .providedGameAction(burnPermanentDirectedAction(
                        id + ":burn", "Burn Cardinal Sin: Failure of Mission", vampireOfSect(Sect.SABBAT), 0));
    }

    /**
     * Builds {@code Cardinal Sin: Insubordination} ({@code 100296}): ready
     * Archbishop/Priscus/Cardinal/Regent (usable locked); after combat with a ready non-titled
     * Sabbat vampire, send that opposing vampire to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cardinalSinInsubordination(String id) {
        return CardBuilder.create(id)
                .name("Cardinal Sin: Insubordination")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.PRISCUS, Title.CARDINAL, Title.REGENT))
                        .usable(allOf(isReady(),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                                                && c.isCombatant(subject.id()))
                                        .flatMap(c -> findView(game, c.opposingMinionId(subject.id())))
                                        .map(opp -> isReady().test(game, opp)
                                                && vampireOfSect(Sect.SABBAT).test(game, opp)
                                                && isNonTitled().test(game, opp))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(subj ->
                                    game.view().currentCombat()
                                            .flatMap(c -> findView(game, c.opposingMinionId(subj.id())))
                                            .ifPresent(opp -> sendToTorpor(game, opp)));
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Denial of Aphrodite's Favor} ({@code 100523}): {@code [dom][for]} cancel an
     * action card requiring {@code [pre]} played by a younger vampire (no cost, don't lock);
     * {@code [DOM][FOR]} cancel an action modifier or combat card requiring {@code [pre]} played
     * by a younger vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder denialOfAphroditesFavor(String id) {
        return CardBuilder.create(id)
                .name("Denial of Aphrodite's Favor")
                .type(COMBAT_REACT_TYPE)
                .disciplines("dom for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAll("dom", "for"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, true,
                                        Set.of("Action"), Set.of("pre"))))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.subject().ifPresent(actor -> parent.provider()
                                        .flatMap(View::optionalCard)
                                        .ifPresent(c -> actor.markUsedThisTurn("denied:" + c.id())));
                            }
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAllSuperior("dom", "for"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, true,
                                        Set.of("Action Modifier", "Combat"), Set.of("pre"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Diabolic Lure} ({@code 100542}): {@code [aus]} reduce bleed against you by 1;
     * {@code [dai]} infernal vampire blocks before block resolution: put 4 pact counters on acting
     * minion (if {@code >=} capacity/cost, burn counters and make infernal); {@code [DAI]} same
     * plus acting minion's controller burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder diabolicLure(String id) {
        return CardBuilder.create(id)
                .name("Diabolic Lure")
                .type(REACTION_TYPE)
                .disciplines("aus dai")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Diabolic Lure"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyDiabolicLurePact(game, action, false)))
                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyDiabolicLurePact(game, action, true)))
                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())));
    }

    /**
     * Builds {@code Elder Kindred Network} ({@code 100619}): Ventrue, during a referendum before
     * any votes or ballots are cast; if the referendum fails, the calling Methuselah burns 1 pool
     * plus 1 additional pool per vote difference.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elderKindredNetwork(String id) {
        return CardBuilder.create(id)
                .name("Elder Kindred Network")
                .type(REACTION_TYPE)
                .clan("Ventrue")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.FAILED) {
                                        int diff = Math.max(0, ref.castVotesAgainst() - ref.castVotesFor());
                                        int burn = 1 + diff;
                                        ref.callingPlayer().ifPresent(caller -> burnPool(game, caller, burn));
                                    }
                                }))
                        .assignable(vampireOfClan("Ventrue"))
                        .usable(allOf(isReadyToReact(), beforeAnyVotesOrBallotsCast())));
    }

    /**
     * Builds {@code Ensconced} ({@code 100648}): {@code [vis]} {@code [ACTION]} +1 stealth, put on
     * a location and unlock acting vampire (while ready, controller may burn to fail an action
     * directed at that location and enter combat); {@code [VIS]} {@code [REACTION]} during an
     * action directed at a location, unlock, fail action, and enter combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ensconced(String id) {
        return CardBuilder.create(id)
                .name("Ensconced")
                .type(ACTION_REACT_TYPE)
                .disciplines("vis")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View loc = action.targetCard().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (loc != null && card != null) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ATTACHED_TO, loc.id());
                                        if (actor != null) {
                                            card.set(Attributes.OPTION, actor.id().toString());
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                        game.reconcile();
                                    }
                                }))
                        .argument(locationTargetArgument())
                        .assignable(vampireWith("vis"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyInPlayLocation(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null) {
                                        reactor.set(Attributes.LOCKED, false);
                                    }
                                    if (reactor != null && actor != null) {
                                        queueStandaloneCombat(game, reactor.id(), actor.id());
                                    }
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, s) -> isActionDirectedAtAnyLocation(game))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept_combat")
                        .name("Ensconced: Burn to Fail Action and Enter Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            UUID hostLocId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                            if (hostLocId == null || boundVampId == null) {
                                return false;
                            }
                            boolean boundReady = findView(game, boundVampId)
                                    .map(v -> isReady().test(game, v))
                                    .orElse(false);
                            return boundReady && game.view().currentAction()
                                    .map(a -> hostLocId.equals(a.targetCardId().orElse(null)))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider != null && action != null) {
                                UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                                UUID actorId = action.actingMinionId();
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                if (boundVampId != null && actorId != null) {
                                    queueStandaloneCombat(game, boundVampId, actorId);
                                }
                                action.failFromEffect();
                            }
                        }));
    }

    /**
     * Builds {@code Evil Eye} ({@code 100668}): 1 blood, burn option, do not replace until unlock
     * phase; {@code [mal]} Combat cancel opposing strike card (opposing minion gets no strike);
     * {@code [MAL]} Reaction cancel action card as played and lock acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder evilEye(String id) {
        return CardBuilder.create(id)
                .name("Evil Eye")
                .type(COMBAT_REACT_TYPE)
                .disciplines("mal")
                .bloodCost(1)
                .burnOption()
                .combatEffect(CombatEffectDefinition.builder(id + ":no_strike")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() != StrikeKind.NONE
                                        && eff.subjectId().map(striker.id()::equals).orElse(false)
                                        ? Optional.of("Evil Eye forbids choosing another strike this round")
                                        : Optional.empty())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWith("mal"))
                        .usable(allOf(isReady(), canPayBlood(1), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .isPresent()
                                        && cancelWindowParentIsCombatStrikeByOpponent(game, subject)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(subj -> game.view().currentCombat()
                                    .ifPresent(combat -> findView(game, combat.opposingMinionId(subj.id()))
                                            .ifPresent(opp -> attachCombatEffect(
                                                    game, combat, id + ":no_strike", opp.id()))));
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWithSuperior("mal"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action"), Set.of())))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.subject().ifPresent(actor -> actor.set(Attributes.LOCKED, true));
                            }
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Extortion} ({@code 100675}): 1 blood, usable locked by a vampire who blocked;
     * {@code [ser]} attach to acting minion (must burn +1 blood to unlock; burn Edge to burn all
     * Extortion); {@code [SER]} put in play under acting minion's controller (mandatory unlock
     * burn 1 pool; burn Edge to burn all Extortion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder extortion(String id) {
        return CardBuilder.create(id)
                .name("Extortion")
                .type(REACTION_TYPE)
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> {
                                            attachEffectCardTo(game, eff, actor, actor.controllerId());
                                            eff.optionalId(Attributes.SOURCE_CARD)
                                                    .flatMap(cid -> findView(game, cid))
                                                    .ifPresent(c -> c.set(Attributes.OPTION, "INF"));
                                        })))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    UUID targetCtrl = action.actingPlayerId();
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, targetCtrl);
                                                card.set(Attributes.ATTACHED_TO, targetCtrl);
                                                card.set(Attributes.OPTION, "SUP");
                                                game.reconcile();
                                            });
                                }))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_tax")
                        .name("Extortion: Unlock Phase Penalty")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                                (game, s) -> game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn()
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            provider.markUsedThisTurn();
                            String mode = provider.optionalString(Attributes.OPTION).orElse("INF");
                            if ("SUP".equals(mode)) {
                                burnPool(game, game.view().player(provider.controllerId()), 1);
                            } else {
                                provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> findView(game, hid))
                                        .ifPresent(host -> {
                                            if (isVampire().test(game, host)
                                                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(host, 1);
                                            } else {
                                                host.set(Attributes.LOCKED, true);
                                            }
                                        });
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Extortion: Burn The Edge to Burn All Extortion")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && subject.id().equals(game.view().edgeHolderId().orElse(null)))
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                            List<View> toBurn = game.views()
                                    .filter(v -> v.isInPlay()
                                            && ctrlId.equals(v.controllerId())
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .toList();
                            for (View ext : toBurn) {
                                StandardGameActions.burnPermanentToAshHeap(game, ext);
                            }
                        }));
    }

    /**
     * Builds {@code Familial Bond} ({@code 100699}): 1 blood, Laibon; on action directed at
     * another Laibon you control or bleed against you: +1 intercept; if the action succeeds, this
     * Laibon locks after resolution to enter combat with the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder familialBond(String id) {
        return CardBuilder.create(id)
                .name("Familial Bond")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Familial Bond")
                                .onSuccess((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null && actor != null && isReadyAndUnlocked().test(game, reactor)) {
                                        reactor.set(Attributes.LOCKED, true);
                                        queueStandaloneCombat(game, reactor.id(), actor.id());
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(),
                                (game, subject) -> isBleedAction().and(isDirectedAtController()).test(game, subject)
                                        || isDirectedAtOtherControlledLaibon(game, subject))));
    }

    /**
     * Builds {@code Fast Reaction} ({@code 100705}): after a combat between another blocking
     * minion you control and the acting minion: {@code [aus]} lock this vampire and enter combat
     * with the acting minion (acting minion cannot strike round 1); {@code [AUS]} as above with an
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fastReaction(String id) {
        return CardBuilder.create(id)
                .name("Fast Reaction")
                .type(REACTION_TYPE)
                .disciplines("aus")
                .combatEffect(CombatEffectDefinition.builder(id + ":no_strike_r1")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() != StrikeKind.NONE
                                        && combat.round() == 1
                                        && eff.subjectId().map(striker.id()::equals).orElse(false)
                                        ? Optional.of("Fast Reaction forbids striking in round 1")
                                        : Optional.empty())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyAndUnlocked(), canPlayFastReaction()))
                        .evaluate((game, av) -> {
                            resolveFastReaction(game, av, id, false);
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReadyAndUnlocked(), canPlayFastReaction()))
                        .evaluate((game, av) -> {
                            resolveFastReaction(game, av, id, true);
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Fata Amria} ({@code 100706}): 1 blood; {@code [chi]} Combat undodgeable strike
     * attaching this card to opposing vampire (cannot play superior-discipline cards; may burn
     * during unlock phase instead of unlocking); {@code [CHI]} Reaction attach to acting vampire
     * on successful action directed at you or a card you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fataAmria(String id) {
        return CardBuilder.create(id)
                .name("Fata Amria")
                .type(COMBAT_REACT_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(BOTH_RANGES)
                                        .undodgeable(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            View target = findView(game, combat.opposingMinionId(striker.id())).orElse(null);
                                            if (target != null && isVampire().test(game, target)) {
                                                attachCombatCardTo(game, combat, id, striker.id(), target);
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .filter(a -> isVampire().test(game, a))
                                        .ifPresent(actor -> attachEffectCardTo(game, eff, actor, actor.controllerId()))))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(1), isDirectedAtController())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_instead_unlock")
                        .name("Fata Amria: Burn Instead of Unlocking")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> findView(game, hid))
                                        .map(host -> subject.id().equals(host.controllerId()))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            provider.optionalId(Attributes.ATTACHED_TO)
                                    .flatMap(hid -> findView(game, hid))
                                    .ifPresent(host -> host.set(Attributes.LOCKED, true));
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                        })));
    }

    /**
     * Builds {@code Follow the Blood} ({@code 100757}): Black Hand; when a hunt action succeeds,
     * lock this Black Hand vampire to enter combat with the acting vampire (with an optional
     * maneuver or press).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder followTheBlood(String id) {
        return CardBuilder.create(id)
                .name("Follow the Blood")
                .type(REACTION_TYPE)
                .combatEffect(CombatEffectDefinition.builder(id + ":man_or_press")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onSuccess((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null && actor != null && isReadyAndUnlocked().test(game, reactor)) {
                                        reactor.set(Attributes.LOCKED, true);
                                        queueStandaloneCombat(game, reactor.id(), actor.id());
                                        game.view().currentCombat().ifPresent(c ->
                                                attachCombatEffect(game, c, id + ":man_or_press", reactor.id()));
                                    }
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(), isHuntAction())));
    }

    /**
     * Builds {@code Foul Blood} ({@code 100778}): 1 blood; when a vampire would successfully hunt:
     * {@code [qui]} lock reacting vampire, -1 hunt, and 1 unpreventable environmental damage after
     * resolution; {@code [QUI]} same without locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder foulBlood(String id) {
        return CardBuilder.create(id)
                .name("Foul Blood")
                .type(REACTION_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, -1, "-1 hunt from Foul Blood")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, true)))
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> applyUnpreventableDamage(game, actor, 1))))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), isHuntAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, -1, "-1 hunt from Foul Blood")
                                .onSuccess((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> applyUnpreventableDamage(game, actor, 1))))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(readyToReactWithBlood(1), isHuntAction())));
    }

    /**
     * Builds {@code Hard Case} ({@code 100887}): 1 blood; when blocking an ally or younger
     * vampire: {@code [for]} cancel the resulting combat; {@code [FOR]} as above and destroy a
     * weapon or vehicle on the acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hardCase(String id) {
        return CardBuilder.create(id)
                .name("Hard Case")
                .type(REACTION_TYPE)
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(actor -> actor.attachedViews().stream()
                                            .filter(ReactionWave24Factories::isWeaponOrVehicle)
                                            .findFirst()
                                            .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq)));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), actingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Immaculate Vitae} ({@code 100957}): 2 blood; when another Methuselah's vampire
     * hunts: {@code [qui]} attach to them (cannot block this reacting vampire; burn if enters
     * torpor); {@code [QUI]} as above, and acting vampire gains 0 blood from the hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder immaculateVitae(String id) {
        BiPredicate<Game, View> opponentHunting = (game, subject) -> isHuntAction().test(game, subject)
                && game.view().currentAction()
                        .map(a -> !subject.controllerId().equals(a.actingPlayerId()))
                        .orElse(false);
        return CardBuilder.create(id)
                .name("Immaculate Vitae")
                .type(REACTION_TYPE)
                .disciplines("qui")
                .bloodCost(2)
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .name("Immaculate Vitae: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> {
                            View provider = trigger.source(game).orElse(null);
                            if (provider != null && provider.isInPlay()) {
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onSuccess((game, action, eff) -> attachImmaculateVitae(game, action, eff)))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(2), opponentHunting)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    int cur = action.huntAmount();
                                    if (cur > 0) {
                                        action.set(Attributes.HUNT_AMOUNT,
                                                action.optionalInteger(Attributes.HUNT_AMOUNT, 0) - cur);
                                    }
                                })
                                .onSuccess((game, action, eff) -> attachImmaculateVitae(game, action, eff)))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(readyToReactWithBlood(2), opponentHunting)));
    }

    /**
     * Builds {@code Internal Recursion} ({@code 100998}): 1 blood; before block resolution:
     * {@code [pre]} carryover strike: combat ends (and unlock if acting minion is ally or younger);
     * {@code [tem]} set range on round 1; {@code [TEM]} acting minion does not unlock next unlock
     * phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder internalRecursion(String id) {
        return CardBuilder.create(id)
                .name("Internal Recursion")
                .type(REACTION_TYPE)
                .disciplines("pre tem")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":sce")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(BOTH_RANGES)
                                .build())
                        .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                            View blocker = game.getView(sid);
                            View actor = findView(game, combat.opposingMinionId(sid)).orElse(null);
                            if (actor != null && (isAlly().test(game, actor)
                                    || isYoungerVampire(game, actor, blocker))) {
                                blocker.set(Attributes.LOCKED, false);
                            }
                        }))
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":range")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("set_range")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":sce")))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":range")))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.SKIP_NEXT_UNLOCK, true))))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion())));
    }

    /**
     * Builds {@code Iron Heart} ({@code 101009}): 1 blood; {@code [pot][pre]} cancel an action
     * modifier requiring {@code [pre]} as played; {@code [POT][PRE]} cancel an action modifier
     * requiring {@code [dom]} as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ironHeart(String id) {
        return CardBuilder.create(id)
                .name("Iron Heart")
                .type(REACTION_TYPE)
                .disciplines("pot pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAll("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("pre"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAllSuperior("pot", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("dom"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Legacy of Power} ({@code 101088}): 3 blood, ready Prince/Justicar/Inner
     * Circle; when another vampire you control enters combat, lock this reacting vampire, end
     * combat, and send each vampire involved in that combat to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legacyOfPower(String id) {
        return CardBuilder.create(id)
                .name("Legacy of Power")
                .type(REACTION_TYPE)
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithTitle(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(3),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE
                                                && !c.isCombatant(subject.id()))
                                        .map(c -> isOtherControlledVampireInCombat(game, c, subject))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            game.view().currentCombat().ifPresent(combat -> {
                                View acting = combat.actingMinion();
                                if (acting != null && isVampire().test(game, acting)) {
                                    sendToTorpor(game, acting);
                                }
                                View defending = combat.defendingMinion();
                                if (defending != null && isVampire().test(game, defending)) {
                                    sendToTorpor(game, defending);
                                }
                                combat.enterEndOfCombat();
                            });
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code The Mole} ({@code 101233}): ready Anarch, non-Anarch minion acting;
     * {@code [ani]} locked vampire unlocks and attempts to block; {@code [cel]} +1 intercept if
     * acting minion lacks {@code [cel]}; {@code [dom]} when bled by a younger vampire, lock to
     * fail the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMole(String id) {
        BiPredicate<Game, View> nonAnarchActing = actingMinionMatches(not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("The Mole")
                .type(REACTION_TYPE)
                .disciplines("ani cel dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("ani")))
                        .usable(allOf(StandardGameActions::canMinionAttemptUnlockBlock, nonAnarchActing)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from The Mole"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("cel")))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), nonAnarchActing,
                                actingMinionMatches((g, a) -> !hasDisciplineLevel(a, "cel", false)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("dom")))
                        .usable(allOf(isReadyAndUnlocked(), isBleedAction(), isDirectedAtController(),
                                nonAnarchActing, actingMinionIsYoungerVampire())));
    }

    /**
     * Builds {@code Netwar} ({@code 101275}): Anarch; {@code [aus]} look at acting Methuselah's
     * hand; {@code [chi]} unlock another ready minion you control to attempt to block;
     * {@code [dem]} give another minion you control +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder netwar(String id) {
        return CardBuilder.create(id)
                .name("Netwar")
                .type(REACTION_TYPE)
                .disciplines("aus chi dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView acting = game.view().player(action.actingPlayerId());
                                    game.view().appendCurrentActionLogDetail(
                                            "Netwar revealed " + acting.hand().size() + " hand card(s)");
                                }))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("aus")))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                        .argument(otherControlledReadyMinionChoice(false))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                hasOtherControlledReadyMinion(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Netwar"))
                        .argument(otherControlledReadyMinionChoice(false))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("dem")))
                        .usable(allOf(isReadyToReact(), hasActiveAction(), canGainIntercept(),
                                hasOtherControlledReadyMinion(false))));
    }

    /**
     * Builds {@code Open Dossier} ({@code 101322}): 1 blood; usable by a locked or unlocked
     * vampire chosen for a contract on the acting minion; attempts to block with +2 intercept and
     * gets an optional maneuver in the resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder openDossier(String id) {
        return CardBuilder.create(id)
                .name("Open Dossier")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Open Dossier")
                                .evenIfNotNeeded()
                                .wakesSubject()
                                .requiresBlock()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1), hasActiveAction(),
                                (game, subject) -> isChosenForContractOnActingMinion(game, subject))));
    }

    /**
     * Builds {@code Ophidian Gaze} ({@code 101325}): {@code [pre][ser]} reduce bleed against you
     * by 2; {@code [PRE][SER]} during a political action after blocks are declined, cancel an
     * action modifier card as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ophidianGaze(String id) {
        return CardBuilder.create(id)
                .name("Ophidian Gaze")
                .type(REACTION_TYPE)
                .disciplines("pre ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Ophidian Gaze"))
                        .assignable(vampireWithAll("pre", "ser"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAllSuperior("pre", "ser"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                isPoliticalAction(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of())))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Peacemaker} ({@code 101381}): when blocking an action directed at you or a
     * card you control, before block resolution: {@code [pre]} lock, action continues unblocked,
     * all minions get -1 bleed and -1 strength; {@code [obe]} same + unlock after resolution;
     * {@code [OBE]} same + -2 bleed, -2 strength, and cannot use weapons.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder peacemaker(String id) {
        return CardBuilder.create(id)
                .name("Peacemaker")
                .type(REACTION_TYPE)
                .disciplines("obe pre")
                .combatEffect(CombatEffectDefinition.builder(id + ":str1")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.STRENGTH, -1, "-1 strength from Peacemaker")
                        .build())
                .combatEffect(CombatEffectDefinition.builder(id + ":str2")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .delta(Attributes.STRENGTH, -2, "-2 strength from Peacemaker")
                        .equipmentForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str1"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str1"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                })
                                .onResolution((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Peacemaker")
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":str2"))
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                })
                                .onResolution((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), isDirectedAtController())));
    }

    /**
     * Builds {@code Poison Pill} ({@code 101406}): during a referendum before votes and ballots
     * are cast; if it passes and causes you to lose pool, the acting vampire's controller loses
     * the same amount of pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder poisonPill(String id) {
        return CardBuilder.create(id)
                .name("Poison Pill")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView ctrl = game.view().player(eff.effectPlayerId().orElse(eff.controllerId()));
                                    eff.set(Attributes.AMOUNT, ctrl.pool());
                                })
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        PlayerView ctrl = game.view().player(
                                                eff.effectPlayerId().orElse(eff.controllerId()));
                                        int before = eff.optionalInteger(Attributes.AMOUNT, ctrl.pool());
                                        int lost = Math.max(0, before - ctrl.pool());
                                        if (lost > 0) {
                                            ref.callingPlayer().ifPresent(caller -> burnPool(game, caller, lost));
                                        }
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), beforeAnyVotesOrBallotsCast())));
    }

    /**
     * Builds {@code Power of All} ({@code 101428}): 2 blood, ready Anarch, not during your own
     * turn; lock this Anarch and another unlocked ready Anarch you control to cancel any library
     * card as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder powerOfAll(String id) {
        return CardBuilder.create(id)
                .name("Power of All")
                .type(REACTION_TYPE)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                not(isActivePlayer()),
                                (game, subject) -> hasOtherUnlockedReadyAnarch(game, subject)
                                        && cancelWindowParentIsLibraryCard(game)))
                        .argument(otherUnlockedReadyAnarchChoice())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(other -> other.set(Attributes.LOCKED, true));
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Pseudo-Blindness} ({@code 101506}): 1 blood, blocking vampire; {@code [chi]}
     * cancel action modifier requiring {@code [chi]} or {@code [obf]}; {@code [CHI]} as above, and
     * acting minion cannot use {@code [chi]}/{@code [obf]} cards in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pseudoBlindness(String id) {
        return CardBuilder.create(id)
                .name("Pseudo-Blindness")
                .type(REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion(),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isBlockingMinion(),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            game.view().currentAction().flatMap(ActionView::actingMinion)
                                    .ifPresent(actor -> actor.markUsedInAction(id + ":no_chi_obf"));
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Purification} ({@code 101521}): {@code [qui]} {@code [ACTION]} +1 stealth, add
     * 1 life to an ally below starting life; {@code [QUI]} {@code [REACTION]} during an action
     * requiring {@code [dom]} or {@code [pre]} directed at a minion you control, action fails.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder purification(String id) {
        return CardBuilder.create(id)
                .name("Purification")
                .type(ACTION_REACT_TYPE)
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                                    int cur = ally.optionalInteger(Attributes.LIFE, 0);
                                    int start = startingLifeOf(ally);
                                    if (cur < start) {
                                        ally.set(Attributes.LIFE, cur + 1);
                                    }
                                })))
                        .argument(woundedAllyChoice())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyWoundedAlly(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                (game, subject) -> isActionDirectedAtControlledMinion(game, subject)
                                        && currentActionRequiresAnyDiscipline(game, Set.of("dom", "pre")))));
    }

    /**
     * Builds {@code Revelation of Despair} ({@code 101623}): before block resolution:
     * {@code [ser]} acting minion burns 1 blood or life; {@code [SER]} put 1 corruption counter on
     * acting minion (if {@code >=} capacity/cost, burn counters to steal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revelationOfDespair(String id) {
        return CardBuilder.create(id)
                .name("Revelation of Despair")
                .type(REACTION_TYPE)
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> burnBloodOrLife(game, actor, 1))))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    StandardGameActions.addCorruptionCounter(actor, ctrlId, 1);
                                    int total = corruptionCountersFor(actor, ctrlId);
                                    int threshold = capacityOrCostOf(game, actor);
                                    if (threshold > 0 && total >= threshold) {
                                        clearCorruptionCountersFor(actor, ctrlId);
                                        StandardGameActions.transferPermanentControl(
                                                game, actor, game.view().player(ctrlId));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion())));
    }

    /**
     * Builds {@code Rewind Time} ({@code 101633}): 2 blood; {@code [pre]} reduce bleed against you
     * by 1; {@code [tem]} cancel an action card as played (acting minion does not lock);
     * {@code [TEM]} cancel a non-out-of-turn master card played by another Methuselah and grant
     * them +1 master phase action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rewindTime(String id) {
        return CardBuilder.create(id)
                .name("Rewind Time")
                .type(REACTION_TYPE)
                .disciplines("pre tem")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Rewind Time"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyToReactWithBlood(2), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), canPayBlood(2), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action"), Set.of())))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), canPayBlood(2), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowNonOotMasterByOther(game, subject)))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                PlayerView owner = game.view().player(parent.controllerId());
                                owner.set(Attributes.MASTER_ACTIONS, owner.masterActions() + 1);
                            }
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Salt of Thoth} ({@code 101674}): 2 blood, Tremere (usable locked); cause an
     * action directed at a location you control to fail and attach to that location; burn this
     * attached card to cause another action directed at this location to fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder saltOfThoth(String id) {
        return CardBuilder.create(id)
                .name("Salt of Thoth")
                .type(REACTION_TYPE)
                .clan("Tremere")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.targetCard().ifPresent(loc -> attachEffectCardTo(
                                            game, eff, loc, eff.effectPlayerId().orElse(eff.controllerId())));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireOfClan("Tremere"))
                        .usable(allOf(isReady(), canPayBlood(2), hasActiveAction(),
                                (game, subject) -> isActionDirectedAtControlledLocation(game, subject))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_fail")
                        .name("Salt of Thoth: Burn to Fail Action on Location")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .map(locId -> game.view().currentAction()
                                                .map(a -> locId.equals(a.targetCardId().orElse(null)))
                                                .orElse(false))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.view().currentAction().ifPresent(ActionView::failFromEffect);
                        }));
    }

    /**
     * Builds {@code Savannah Runner} ({@code 101683}): Laibon; {@code [cel]} burn 1 blood for +1
     * intercept; {@code [CEL]} not usable by a blocking Laibon: lock this Laibon (or an Aye on
     * them) to unlock another ready Laibon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder savannahRunner(String id) {
        return CardBuilder.create(id)
                .name("Savannah Runner")
                .type(REACTION_TYPE)
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Savannah Runner")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWith("cel")))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(subj -> {
                                        Optional<View> aye = findUnlockedAttachedByCardId(subj, AYE_CARD_ID);
                                        if (aye.isPresent()) {
                                            aye.get().set(Attributes.LOCKED, true);
                                        } else {
                                            subj.set(Attributes.LOCKED, true);
                                        }
                                    });
                                    eff.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(target -> target.set(Attributes.LOCKED, false));
                                }))
                        .argument(otherReadyLockedLaibonChoice())
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWithSuperior("cel")))
                        .usable(allOf(isReady(), not(isBlockingMinion()), hasActiveAction(),
                                (game, subj) -> (!isLocked().test(game, subj)
                                        || findUnlockedAttachedByCardId(subj, AYE_CARD_ID).isPresent())
                                        && hasOtherReadyLockedLaibon(game, subj))));
    }

    /**
     * Builds {@code Scobax} ({@code 101691}): {@code [pre]} reduce bleed against you by 1;
     * {@code [str]} acting minion gets -1 stealth; {@code [STR]} -1 stealth and acting minion
     * burns 1 blood or life or the action fails.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scobax(String id) {
        return CardBuilder.create(id)
                .name("Scobax")
                .type(REACTION_TYPE)
                .disciplines("pre str")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Scobax"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Scobax"))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.STEALTH, -1, "-1 stealth from Scobax")
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor -> {
                                    int pool = isVampire().test(game, actor)
                                            ? actor.optionalInteger(Attributes.BLOOD, 0)
                                            : actor.optionalInteger(Attributes.LIFE, 0);
                                    if (pool >= 1) {
                                        burnBloodOrLife(game, actor, 1);
                                    } else {
                                        action.failFromEffect();
                                    }
                                })))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReadyToReact(), hasActiveAction())));
    }

    /**
     * Builds {@code Scry the Hearthstone} ({@code 101701}): action directed at you or a card you
     * control: {@code [tha]} +1 intercept; {@code [vis]} +1 intercept + 1 optional maneuver if
     * blocking; {@code [VIS]} cancel an action or action modifier card requiring {@code [chi]} or
     * {@code [obf]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scryTheHearthstone(String id) {
        return CardBuilder.create(id)
                .name("Scry the Hearthstone")
                .type(REACTION_TYPE)
                .disciplines("tha vis")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Scry the Hearthstone"))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Scry the Hearthstone")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReadyToReact(), isDirectedAtController(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action", "Action Modifier"), Set.of("chi", "obf"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Set's Call} ({@code 101730}): before block resolution: {@code [ser]} on an
     * employ retainer action, action succeeds (no combat) and this vampire steals the retainer;
     * {@code [SER]} on a recruit ally action, action succeeds (no combat) and you steal the ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder setsCall(String id) {
        return CardBuilder.create(id)
                .name("Set's Call")
                .type(REACTION_TYPE)
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock())
                                .onSuccess((game, action, eff) -> action.sourceCard().ifPresent(retainer -> {
                                    View reactor = eff.subject().orElse(null);
                                    if (reactor != null && retainer.isInPlay()) {
                                        retainer.set(Attributes.CONTROLLER, reactor.controllerId());
                                        retainer.set(Attributes.ATTACHED_TO, reactor.id());
                                        game.reconcile();
                                    }
                                })))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(),
                                (game, s) -> isCurrentActionSourceType(game, "Retainer"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock())
                                .onSuccess((game, action, eff) -> action.sourceCard().ifPresent(ally -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    if (ally.isInPlay()) {
                                        StandardGameActions.transferPermanentControl(
                                                game, ally, game.view().player(ctrlId));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(),
                                (game, s) -> isCurrentActionSourceType(game, "Ally"))));
    }

    /**
     * Builds {@code Shape Mastery} ({@code 101754}): {@code [pro]} Combat cancel combat card
     * requiring {@code [obt]}/{@code [pro]}/{@code [vic]}; {@code [PRO]} Reaction cancel action
     * modifier card requiring {@code [obt]}/{@code [pro]}/{@code [vic]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shapeMastery(String id) {
        Set<String> discs = Set.of("obt", "pro", "vic");
        return CardBuilder.create(id)
                .name("Shape Mastery")
                .type(COMBAT_REACT_TYPE)
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .isPresent()
                                        && cancelWindowCardMatches(game, subject, false, Set.of("Combat"), discs)))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action Modifier"), discs)))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Shattered Mirror} ({@code 101758}): when blocking an ally or younger vampire
     * bleeding you before block resolution: {@code [dem]} attach to acting minion (max 1, -1 bleed,
     * burn as 1-blood action), lock reacting vampire, and end action; {@code [DEM]} same without
     * locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shatteredMirror(String id) {
        BiPredicate<Game, View> canAttachMirror = allOf(isReadyToReact(), isBlockingMinion(),
                isBleedAction(), isDirectedAtController(), actingMinionIsAllyOrYounger(),
                actingMinionMatches((game, actor) -> !hasAttachedCardId(actor, id)));
        return CardBuilder.create(id)
                .name("Shattered Mirror")
                .type(REACTION_TYPE)
                .disciplines("dem")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        UUID attachedHost = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        return attachedHost != null && attachedHost.equals(action.actingMinionId());
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 bleed from Shattered Mirror");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(actor ->
                                            attachEffectCardTo(game, eff, actor, actor.controllerId()));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(canAttachMirror))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(actor ->
                                            attachEffectCardTo(game, eff, actor, actor.controllerId()));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(canAttachMirror))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Shattered Mirror")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                    action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null))));
    }

    /**
     * Builds {@code Shilmulo Deception} ({@code 101766}): when another minion you control blocks,
     * before block resolution: {@code [chi]} swap this vampire in as the blocking minion;
     * {@code [CHI]} as above, with 1 optional maneuver on round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shilmuloDeception(String id) {
        BiPredicate<Game, View> anotherControlledBlocks = allOf(
                isReadyToReact(), blockingMinionControlledByController(), not(isBlockingMinion()));
        return CardBuilder.create(id)
                .name("Shilmulo Deception")
                .type(REACTION_TYPE)
                .disciplines("chi")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .ifPresent(sid -> action.set(Attributes.BLOCKING_MINION, sid))))
                        .assignable(vampireWith("chi"))
                        .usable(anotherControlledBlocks))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .ifPresent(sid -> action.set(Attributes.BLOCKING_MINION, sid)))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":maneuver")))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(anotherControlledBlocks));
    }

    /**
     * Builds {@code Sins of the Cauchemar} ({@code 101783}): 1 blood; {@code [aus]} +1 intercept;
     * {@code [AUS]} attach to acting vampire (you keep control; this reacting vampire gets +1
     * intercept when attached vampire bleeds you; attached vampire can burn as a directed action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sinsOfTheCauchemar(String id) {
        return CardBuilder.create(id)
                .name("Sins of the Cauchemar")
                .type(REACTION_TYPE)
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sins of the Cauchemar"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .filter(a -> isVampire().test(game, a))
                                        .ifPresent(actor -> {
                                            attachEffectCardTo(game, eff, actor,
                                                    eff.effectPlayerId().orElse(eff.controllerId()));
                                            eff.optionalId(Attributes.SOURCE_CARD)
                                                    .flatMap(cid -> findView(game, cid))
                                                    .ifPresent(c -> eff.subjectId()
                                                            .ifPresent(sid -> c.set(Attributes.OPTION, sid.toString())));
                                        })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction(),
                                actingMinionMatches(isVampire()))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Sins of the Cauchemar: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sins of the Cauchemar"))
                        .assignable(isVampire())
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(), canGainIntercept()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(null))
                                && game.view().currentAction()
                                        .map(a -> a.actingMinionId()
                                                .equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                                        .orElse(false)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Sins of the Cauchemar")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.PROVIDER)
                                        .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null))));
    }

    /**
     * Builds {@code Sound of a Breaking Oath} ({@code 101837}): {@code [aus][dom]} {@code [ACTION]}
     * +1 stealth, attach to a minion you control (if an action to steal them succeeds, burn them
     * instead and inflict 1 unpreventable damage on acting minion); {@code [AUS][DOM]}
     * {@code [REACTION]} play during a steal action on a minion you control to burn them instead
     * and inflict 1 unpreventable damage on acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soundOfABreakingOath(String id) {
        return CardBuilder.create(id)
                .name("Sound of a Breaking Oath")
                .type(ACTION_REACT_TYPE)
                .disciplines("aus dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (target != null && card != null) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ATTACHED_TO, target.id());
                                        game.reconcile();
                                    }
                                }))
                        .argument(controlledReadyMinionChoice())
                        .assignable(vampireWithAll("aus", "dom"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.targetMinion().ifPresent(m -> burnMinionInsteadOfSteal(game, m));
                                    action.actingMinion().ifPresent(a -> applyUnpreventableDamage(game, a, 1));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithAllSuperior("aus", "dom"))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                (game, subject) -> isActionDirectedAtControlledMinion(game, subject))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":trigger_burn")
                        .name("Sound of a Breaking Oath: Burn Minion Instead of Steal")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .map(mid -> game.view().currentAction()
                                                .map(a -> mid.equals(a.targetMinionId().orElse(null)))
                                                .orElse(false))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider != null && action != null) {
                                provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(mid -> findView(game, mid))
                                        .ifPresent(m -> burnMinionInsteadOfSteal(game, m));
                                action.actingMinion().ifPresent(a -> applyUnpreventableDamage(game, a, 1));
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                action.failFromEffect();
                            }
                        }));
    }

    /**
     * Builds {@code Strix} ({@code 101887}): 1 blood, burn option; {@code [str]} +1 intercept (even
     * if not needed) and unlock at end of action if block succeeds; {@code [STR]} when a bleed
     * against you is about to succeed, bleed burns 0 pool (still successful), lock reacting
     * vampire and enter combat with acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder strix(String id) {
        return CardBuilder.create(id)
                .name("Strix")
                .type(REACTION_TYPE)
                .disciplines("str")
                .bloodCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Strix")
                                .evenIfNotNeeded()
                                .onBlocked((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        eff.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                    }
                                }))
                        .assignable(vampireWith("str"))
                        .usable(allOf(readyToReactWithBlood(1), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    StandardGameActions.reduceBleedToZeroOnAttach(game, action, eff);
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null) {
                                        reactor.set(Attributes.LOCKED, true);
                                    }
                                    if (reactor != null && actor != null) {
                                        queueStandaloneCombat(game, reactor.id(), actor.id());
                                    }
                                }))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Summon Spirit Beast} ({@code 101899}): X blood; {@code [ani]} Combat discard X
     * cards; {@code [spi]} Combat/Reaction move X animal retainers from ash heap to this vampire
     * with starting life (burn at end of minion phase); {@code [SPI]} same (burn after your next
     * minion phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonSpiritBeast(String id) {
        return CardBuilder.create(id)
                .name("Summon Spirit Beast")
                .type(COMBAT_REACT_TYPE)
                .disciplines("ani spi")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":discard")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) -> {
                                    int x = Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 0));
                                    PlayerView ctrl = game.view().player(eff.controllerId());
                                    List<CardView> hand = List.copyOf(ctrl.hand());
                                    for (int i = 0; i < Math.min(x, hand.size()); i++) {
                                        hand.get(i).moveTo(Region.ASH_HEAP);
                                    }
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> av.game().view().player(av.controllerId()).hand().size())
                                .unit("cards")
                                .build())
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), (game, s) -> !game.view().player(s.controllerId()).hand().isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> summonAshHeapAnimalRetainers(game, eff)))
                        .argument(ashHeapAnimalRetainerCountArgument())
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReadyToReact(), (game, s) -> countAshHeapAnimalRetainers(game, s) > 0)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> summonAshHeapAnimalRetainers(game, eff)))
                        .argument(ashHeapAnimalRetainerCountArgument())
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReadyToReact(), (game, s) -> countAshHeapAnimalRetainers(game, s) > 0)));
    }

    /**
     * Builds {@code Supernatural Resistance} ({@code 101906}): burn option, Laibon with 3+ Orun;
     * lock an Orun to cancel an action card targeting this Laibon or a strike card requiring a
     * discipline other than {@code [cel]} or {@code [pot]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder supernaturalResistance(String id) {
        return CardBuilder.create(id)
                .name("Supernatural Resistance")
                .type(COMBAT_REACT_TYPE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> countAttachedByCardId(subject, ORUN_CARD_ID) >= 3
                                        && findUnlockedAttachedByCardId(subject, ORUN_CARD_ID).isPresent()
                                        && isCancelWindowValidForSupernaturalResistance(game, subject)))
                        .evaluate((game, av) -> {
                            av.subject().flatMap(s -> findUnlockedAttachedByCardId(s, ORUN_CARD_ID))
                                    .ifPresent(orun -> orun.set(Attributes.LOCKED, true));
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Tainted Vitae} ({@code 101926}): 2 blood, Ministry; when a vampire controlled
     * by your predator hunts: +2 hunt and attach to them (you keep control; attached vampire must
     * burn +1 blood to bleed you).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder taintedVitae(String id) {
        return CardBuilder.create(id)
                .name("Tainted Vitae")
                .type(REACTION_TYPE)
                .clan("Ministry")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.HUNT_AMOUNT, 2, "+2 hunt from Tainted Vitae")
                                .onSuccess((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        attachEffectCardTo(game, eff, actor,
                                                eff.effectPlayerId().orElse(eff.controllerId())))))
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyToReactWithBlood(2), isHuntAction(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actingPlayerId()
                                                .equals(game.view().player(subject.controllerId()).predatorId()))
                                        .orElse(false))))
                .trigger(TriggerDefinitionBuilder.create(id + ":bleed_tax")
                        .name("Tainted Vitae: Bleed Blood Tax")
                        .type(TriggerType.ACTION_DECLARED)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> {
                            View provider = trigger.source(game).orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || !provider.isInPlay() || action == null
                                    || action.actionKind() != ActionKind.BLEED) {
                                return;
                            }
                            if (provider.controllerId().equals(action.targetPlayerId().orElse(null))) {
                                action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 1));
                            }
                        }));
    }

    /**
     * Builds {@code Taking the Skin: Vulture} ({@code 101929}): 1 blood, Skin; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} +1 intercept, attach for Flight (max 1 skin, burn
     * during next unlock phase); {@code [ABO]} same plus 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder takingTheSkinVulture(String id) {
        BiPredicate<Game, View> noSkinAttached = (game, subject) -> subject.attachedViews().stream()
                .noneMatch(v -> v.optionalCard()
                        .map(c -> "Skin".equalsIgnoreCase(c.get(Card.SUBTYPE))
                                || c.name().startsWith("Taking the Skin:"))
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Taking the Skin: Vulture")
                .type(REACTION_TYPE)
                .subtype("Skin")
                .disciplines("abo")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat_maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .gameAction(reflexCancelFrenzyAction("abo", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Taking the Skin: Vulture")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    attachEffectCardTo(game, eff, subj, subj.controllerId());
                                    subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                })))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), noSkinAttached)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Taking the Skin: Vulture")
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    attachEffectCardTo(game, eff, subj, subj.controllerId());
                                    subj.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
                                })))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept(), noSkinAttached)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Taking the Skin: Vulture: Burn During Unlock Phase")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                                (game, s) -> game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p))));
    }

    /**
     * Builds {@code Terra Incognita} ({@code 101959}): ready Laibon (no ready non-Laibon vampires
     * you control); reduce a bleed against you by a non-Laibon predator minion by 1, OR burn 1
     * blood to cancel a bleed-retarget card played by a non-Laibon as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder terraIncognita(String id) {
        BiPredicate<Game, View> onlyLaibonControlled = (game, subject) -> game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && subject.controllerId().equals(v.controllerId()))
                .allMatch(v -> hasSect(Sect.LAIBON).test(game, v));
        return CardBuilder.create(id)
                .name("Terra Incognita")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Terra Incognita"))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyToReact(), onlyLaibonControlled,
                                isBleedAction(), isDirectedAtController(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actingPlayerId()
                                                .equals(game.view().player(subject.controllerId()).predatorId())
                                                && a.actingMinion()
                                                        .map(m -> !hasSect(Sect.LAIBON).test(game, m))
                                                        .orElse(false))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReady(), canPayBlood(1), onlyLaibonControlled,
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowBleedRetargetByNonLaibon(game)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Treachery} ({@code 102014}): during a referendum before votes and ballots are
     * cast: {@code [pre]} if it passes, the caller burns 1 pool; {@code [PRE]} same plus every
     * other Methuselah who cast votes or ballots FOR burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder treachery(String id) {
        return CardBuilder.create(id)
                .name("Treachery")
                .type(REACTION_TYPE)
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        ref.callingPlayer().ifPresent(caller -> burnPool(game, caller, 1));
                                    }
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyToReact(), beforeAnyVotesOrBallotsCast())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        Set<UUID> victims = new LinkedHashSet<>();
                                        victims.add(ref.callingPlayerId());
                                        for (ReferendumView.CastVote v : ref.castVotes()) {
                                            if (v.side() == VoteSide.FOR) {
                                                victims.add(v.playerId());
                                            }
                                        }
                                        for (ReferendumView.CastBallotEntry b : ref.castBallots()) {
                                            if (b.side() == VoteSide.FOR) {
                                                victims.add(b.playerId());
                                            }
                                        }
                                        for (UUID pid : victims) {
                                            burnPool(game, game.view().player(pid), 1);
                                        }
                                    }
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReadyToReact(), beforeAnyVotesOrBallotsCast())));
    }

    /**
     * Builds {@code Treat the Sick Mind} ({@code 102016}): {@code [dem]} {@code [ACTION]} unlock
     * an ally or younger vampire; {@code [obe]} {@code [ACTION]} same at +1 stealth; {@code [OBE]}
     * {@code [REACTION]} cancel a card played by another Methuselah targeting a vampire with
     * {@code [dem]} they don't control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder treatTheSickMind(String id) {
        return CardBuilder.create(id)
                .name("Treat the Sick Mind")
                .type(ACTION_REACT_TYPE)
                .disciplines("dem obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .argument(lockedAllyOrYoungerVampireChoice())
                        .assignable(vampireWith("dem"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                hasLockedAllyOrYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .argument(lockedAllyOrYoungerVampireChoice())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                hasLockedAllyOrYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowTargetingOtherPlayersDemVampire(game, subject)))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            discardPlayedHandCard(game, av);
                        }));
    }

    /**
     * Builds {@code Undying Thirst} ({@code 102069}): Baali, burn option; when this Baali blocks,
     * before block resolution, attach to acting vampire (restricting them to diablerie while any
     * diablerizable vampire is in torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder undyingThirst(String id) {
        return CardBuilder.create(id)
                .name("Undying Thirst")
                .type(REACTION_TYPE)
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .filter(a -> isVampire().test(game, a))
                                        .ifPresent(actor -> {
                                            attachEffectCardTo(game, eff, actor, actor.controllerId());
                                            actor.set(Attributes.OPTION, "undying_thirst");
                                        })))
                        .assignable(vampireOfClan("Baali"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), actingMinionMatches(isVampire()))));
    }

    /**
     * Builds {@code Veiled Sight} ({@code 102098}): 2 blood, blocking vampire; {@code [chi]}
     * reduce acting minion's stealth to 0; {@code [CHI]} as above, plus strike: steal 1 blood or
     * life (becoming blood) in resulting combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder veiledSight(String id) {
        return CardBuilder.create(id)
                .name("Veiled Sight")
                .type(REACTION_TYPE)
                .disciplines("chi")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder(id + ":steal")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .strikeDefinition(StrikeDefinition.builder(id + ":steal_s", StrikeKind.SPECIAL)
                                .allowedRanges(BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    View target = striker != null
                                            ? findView(game, combat.opposingMinionId(striker.id())).orElse(null)
                                            : null;
                                    if (target != null && striker != null) {
                                        stealOneBloodOrLife(game, striker, target);
                                    }
                                })
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":steal")))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(2), isBlockingMinion())));
    }

    /**
     * Builds {@code Vendetta} ({@code 102101}): Brujah antitribu; when a minion bleeds you for 3
     * or more, attach to acting minion: Brujah antitribu get +1 strength in combat with attached
     * minion and may enter combat with them as a directed action; burn if attached minion enters
     * torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vendetta(String id) {
        return CardBuilder.create(id)
                .name("Vendetta")
                .type(REACTION_TYPE)
                .clan("Brujah antitribu")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STRENGTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null) {
                            return false;
                        }
                        Game game = provider.game();
                        if (!vampireOfClan("Brujah antitribu").test(game, host)) {
                            return false;
                        }
                        UUID markedId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        return markedId != null && game.view().currentCombat()
                                .filter(c -> c.isCombatant(host.id()) && c.isCombatant(markedId))
                                .isPresent();
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 strength from Vendetta");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .name("Vendetta: Burn on Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((game, trigger, ctx) -> {
                            View provider = trigger.source(game).orElse(null);
                            if (provider != null && provider.isInPlay()) {
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onSuccess((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        attachEffectCardTo(game, eff, actor,
                                                eff.effectPlayerId().orElse(eff.controllerId())))))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(),
                                (game, s) -> game.view().currentAction()
                                        .map(a -> a.bleedAmount() >= 3)
                                        .orElse(false))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Vendetta: Enter Combat")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    View card = action.optionalId(Attributes.PROVIDER)
                                            .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                            .flatMap(cid -> findView(game, cid))
                                            .orElse(null);
                                    UUID hostId = card != null ? card.optionalId(Attributes.ATTACHED_TO).orElse(null) : null;
                                    if (hostId != null) {
                                        action.set(Attributes.TARGET_MINION, hostId);
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(vampireOfClan("Brujah antitribu"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> findView(game, hid))
                                        .map(host -> isReady().test(game, host)
                                                && !host.controllerId().equals(subject.controllerId()))
                                        .orElse(false)));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static void applyDiabolicLurePact(Game game, ActionView action, boolean burnControllerPool) {
        action.actingMinion().ifPresent(actor -> {
            int counters = actor.optionalInteger(Attributes.COUNTERS, 0) + 4;
            int threshold = capacityOrCostOf(game, actor);
            if (threshold > 0 && counters >= threshold) {
                actor.set(Attributes.COUNTERS, 0);
                actor.set(Card.INFERNAL, "true");
            } else {
                actor.set(Attributes.COUNTERS, counters);
            }
            if (burnControllerPool) {
                burnPool(game, game.view().player(actor.controllerId()), 1);
            }
        });
    }

    private static void attachImmaculateVitae(Game game, ActionView action, ActionEffectView eff) {
        action.actingMinion().ifPresent(actor -> {
            attachEffectCardTo(game, eff, actor, eff.effectPlayerId().orElse(eff.controllerId()));
            eff.subjectId().ifPresent(sid -> actor.set(Attributes.OPTION, "cannot_block:" + sid));
        });
    }

    private static void resolveFastReaction(Game game, GameActionView av, String id, boolean withPress) {
        View reactor = av.subject().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (reactor == null || combat == null) {
            return;
        }
        UUID actingId = combat.actingMinionId();
        reactor.set(Attributes.LOCKED, true);
        CombatView next = CombatView.createStandalone(game, reactor.id(), actingId);
        attachCombatEffect(game, next, id + ":no_strike_r1", actingId);
        if (withPress) {
            attachCombatEffect(game, next, id + ":press", reactor.id());
        }
    }

    private static void attachCombatEffect(Game game, CombatView combat, String defId, UUID subjectId) {
        CombatEffectDefinition def = game.combatEffectDefinitions().byId(defId);
        CombatEffectView promoted = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(def.initialUses())
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .build();
        combat.reconcile();
        def.onAttach(game, combat, promoted);
    }

    private static BiPredicate<Game, View> canPlayFastReaction() {
        return (game, subject) -> game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.END_OF_COMBAT
                        && !c.isCombatant(subject.id())
                        && c.defendingPlayerId().equals(subject.controllerId()))
                .map(CombatView::actingMinion)
                .map(actor -> actor != null && isReady().test(game, actor))
                .orElse(false);
    }

    private static void summonAshHeapAnimalRetainers(Game game, ActionEffectView eff) {
        View subj = eff.subject().orElse(null);
        if (subj == null) {
            return;
        }
        int x = Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 0));
        PlayerView ctrl = game.view().player(subj.controllerId());
        List<CardView> retainers = ctrl.ashHeap().stream()
                .filter(ReactionWave24Factories::isAnimalRetainer)
                .toList();
        for (int i = 0; i < Math.min(x, retainers.size()); i++) {
            CardView r = retainers.get(i);
            r.moveTo(Region.IN_PLAY);
            r.set(Attributes.CONTROLLER, subj.controllerId());
            r.set(Attributes.ATTACHED_TO, subj.id());
            int life = startingLifeOf(r);
            r.set(Attributes.LIFE, Math.max(1, life));
        }
        game.reconcile();
    }

    private static int countAshHeapAnimalRetainers(Game game, View subject) {
        if (subject == null) {
            return 0;
        }
        return (int) game.view().player(subject.controllerId()).ashHeap().stream()
                .filter(ReactionWave24Factories::isAnimalRetainer)
                .count();
    }

    private static boolean isAnimalRetainer(View v) {
        return v.optionalCard()
                .map(c -> hasCardType(c, "Retainer")
                        && ("Animal".equalsIgnoreCase(c.get(Card.SUBTYPE))
                                || c.name().toLowerCase().contains("raven")
                                || c.name().toLowerCase().contains("wolf")
                                || c.name().toLowerCase().contains("owl")
                                || c.name().toLowerCase().contains("hound")
                                || c.name().toLowerCase().contains("murder")))
                .orElse(false);
    }

    private static NumberRangeArgument ashHeapAnimalRetainerCountArgument() {
        return NumberRangeArgument.builder(Attributes.AMOUNT)
                .min(1)
                .max(av -> av.subject().map(s -> countAshHeapAnimalRetainers(av.game(), s)).orElse(0))
                .unit("retainers")
                .build();
    }

    private static void stealOneBloodOrLife(Game game, View striker, View target) {
        if (isVampire().test(game, target)) {
            int cur = target.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= 1) {
                StandardGameActions.payBlood(target, 1);
                StandardGameActions.gainBloodCapped(striker, 1);
            }
        } else {
            int cur = target.optionalInteger(Attributes.LIFE, 0);
            if (cur >= 1) {
                burnBloodOrLife(game, target, 1);
                StandardGameActions.gainBloodCapped(striker, 1);
            }
        }
    }

    private static void reduceActionStealthToZero(ActionView action) {
        int currentStealth = action.stealth();
        if (currentStealth > 0) {
            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
        }
    }

    private static void attachEffectCardTo(Game game, ActionEffectView eff, View host, UUID controllerId) {
        eff.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView(game, cid))
                .ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    card.set(Attributes.CONTROLLER, controllerId);
                    card.set(Attributes.ATTACHED_TO, host.id());
                    game.reconcile();
                });
    }

    private static void attachCombatCardTo(Game game, CombatView combat, String cardId, UUID ownerMinionId, View target) {
        View owner = findView(game, ownerMinionId).orElse(null);
        if (owner == null) {
            return;
        }
        PlayerView ctrl = game.view().player(owner.controllerId());
        ctrl.ashHeap().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    card.set(Attributes.CONTROLLER, target.controllerId());
                    card.set(Attributes.ATTACHED_TO, target.id());
                    game.reconcile();
                });
    }

    private static void queueStandaloneCombat(Game game, UUID actingId, UUID defendingId) {
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, actingId);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, defendingId);
    }

    private static GameActionDefinitionBuilder reflexCancelFrenzyAction(String discipline, int bloodCost) {
        return GameActionDefinitionBuilder.create()
                .use()
                .assignable(vampireWith(discipline))
                .usable(allOf(isReady(), canPayBlood(bloodCost), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                        (game, subject) -> game.view().currentGameAction()
                                .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                .map(Card::isFrenzy)
                                .orElse(false)))
                .evaluate((game, av) -> {
                    av.cancelParent();
                    discardPlayedHandCard(game, av);
                });
    }

    private static void discardPlayedHandCard(Game game, GameActionView av) {
        av.provider().ifPresent(card -> {
            Region region = card.optionalEnum(Attributes.REGION, Region.class, null);
            if (region == Region.HAND || region == Region.AS_IS_PLAYED) {
                card.moveTo(Region.ASH_HEAP);
                game.reconcile();
            }
        });
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId, String actionName, BiPredicate<Game, View> actorFilter, int baseStealth) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .baseStealth(baseStealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.PROVIDER)
                                .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested() && subject != null);
    }

    private static BiPredicate<Game, View> beforeAnyVotesOrBallotsCast() {
        return allOf(hasActiveReferendum(),
                anyOf(inReferendumState(ReferendumState.PRE_POLLING), inReferendumState(ReferendumState.POLLING)),
                (game, s) -> game.view().currentReferendum()
                        .map(r -> r.castVotes().isEmpty() && r.castBallots().isEmpty())
                        .orElse(false));
    }

    private static BiPredicate<Game, View> actingMinionMatches(BiPredicate<Game, View> predicate) {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(actor -> predicate.test(game, actor))
                .orElse(false);
    }

    private static BiPredicate<Game, View> actingMinionIsYoungerVampire() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> isYoungerVampire(game, a, subject))
                .orElse(false);
    }

    private static BiPredicate<Game, View> actingMinionIsAllyOrYounger() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> isAlly().test(game, a) || isYoungerVampire(game, a, subject))
                .orElse(false);
    }

    private static boolean cancelWindowCardMatches(
            Game game, View subject, boolean requireYoungerActor,
            Set<String> allowedTypes, Set<String> requiredAnyDisciplines) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        Card card = cancelWindowCard(parent).orElse(null);
        if (card == null) {
            return false;
        }
        if (requireYoungerActor) {
            View actor = parent.subject().orElse(null);
            if (!isYoungerVampire(game, actor, subject)) {
                return false;
            }
        }
        boolean typeMatch = allowedTypes.isEmpty()
                || allowedTypes.stream().anyMatch(t -> matchesParentCardCategory(parent, card, t));
        if (!typeMatch) {
            return false;
        }
        if (requiredAnyDisciplines.isEmpty()) {
            return true;
        }
        return CardRequirements.gameActionUsesAnyDiscipline(parent, requiredAnyDisciplines);
    }

    private static boolean matchesParentCardCategory(GameActionView parent, Card card, String category) {
        return switch (category) {
            case "Action" -> parent.actionType() == GameActionType.ACTION
                    && parent.provider().flatMap(View::optionalCard).isPresent();
            case "Action Modifier" -> parent.actionType() == GameActionType.MODIFIER;
            case "Combat" -> parent.actionType() == GameActionType.COMBAT;
            case "Reaction" -> parent.actionType() == GameActionType.REACTION;
            case "Master" -> parent.actionType() == GameActionType.MASTER;
            default -> hasCardType(card, category);
        };
    }

    private static boolean cancelWindowParentIsCombatStrikeByOpponent(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null
                || subject.controllerId().equals(parent.controllerId())
                || parent.actionType() != GameActionType.COMBAT) {
            return false;
        }
        return parent.definition().combatEffectDefinition()
                .flatMap(CombatEffectDefinition::strikeDefinition)
                .isPresent();
    }

    private static boolean cancelWindowParentIsLibraryCard(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        return cancelWindowCard(parent)
                .map(c -> !hasCardType(c, "Vampire") && !hasCardType(c, "Imbued"))
                .orElse(false);
    }

    private static boolean isCancelWindowNonOotMasterByOther(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        return cancelWindowCard(parent)
                .map(c -> hasCardType(c, "Master") && !isOutOfTurnMaster(c))
                .orElse(false);
    }

    private static boolean isOutOfTurnMaster(Card c) {
        String sub = c.get(Card.SUBTYPE);
        return sub != null && sub.toLowerCase().contains("out-of-turn");
    }

    private static boolean isCancelWindowValidForSupernaturalResistance(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        Card card = cancelWindowCard(parent).orElse(null);
        if (card == null || !CardRequirements.gameActionUsesAnyDiscipline(parent, ALL_DISCIPLINE_KEYS)) {
            return false;
        }
        if (CardRequirements.gameActionUsesAnyDiscipline(parent, Set.of("cel", "pot"))) {
            return false;
        }
        boolean targetingSelf = hasCardType(card, "Action")
                && subject.id().equals(parent.optionalId(Attributes.TARGET_MINION).orElse(null));
        boolean combatStrike = hasCardType(card, "Combat")
                && game.view().currentCombat().filter(c -> c.isCombatant(subject.id())).isPresent();
        return targetingSelf || combatStrike;
    }

    private static boolean isCancelWindowBleedRetargetByNonLaibon(Game game) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null) {
            return false;
        }
        View actor = parent.subject().orElse(null);
        if (actor != null && hasSect(Sect.LAIBON).test(game, actor)) {
            return false;
        }
        return cancelWindowCard(parent)
                .map(c -> hasCardType(c, "Reaction"))
                .orElse(false);
    }

    private static Optional<Card> cancelWindowCard(GameActionView parent) {
        if (parent == null) {
            return Optional.empty();
        }
        return parent.provider().flatMap(View::optionalCard)
                .or(() -> parent.subject().flatMap(View::optionalCard));
    }

    private static boolean isCancelWindowTargetingOtherPlayersDemVampire(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        View target = parent.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> findView(game, tid))
                .orElse(null);
        return target != null
                && isVampire().test(game, target)
                && hasDisciplineLevel(target, "dem", false)
                && !parent.controllerId().equals(target.controllerId());
    }

    private static boolean isDirectedAtMinionOrAttached(Game game, View subject) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        if (subject.id().equals(action.targetMinionId().orElse(null))) {
            return true;
        }
        UUID targetCardId = action.targetCardId().orElse(null);
        return targetCardId != null && subject.attachedViews().stream().anyMatch(v -> targetCardId.equals(v.id()));
    }

    private static boolean isDirectedAtOtherControlledLaibon(Game game, View subject) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        return action.targetMinion()
                .map(t -> !t.id().equals(subject.id())
                        && subject.controllerId().equals(t.controllerId())
                        && hasSect(Sect.LAIBON).test(game, t))
                .orElse(false);
    }

    private static boolean isActionDirectedAtControlledMinion(Game game, View subject) {
        return game.view().currentAction()
                .flatMap(ActionView::targetMinion)
                .map(t -> subject.controllerId().equals(t.controllerId()))
                .orElse(false);
    }

    private static boolean isActionDirectedAtControlledLocation(Game game, View subject) {
        return game.view().currentAction()
                .flatMap(ActionView::targetCard)
                .map(c -> subject.controllerId().equals(c.controllerId()) && isLocationPermanent().test(game, c))
                .orElse(false);
    }

    private static boolean isActionDirectedAtAnyLocation(Game game) {
        return game.view().currentAction()
                .flatMap(ActionView::targetCard)
                .map(c -> isLocationPermanent().test(game, c))
                .orElse(false);
    }

    private static boolean hasAnyInPlayLocation(Game game) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && isLocationPermanent().test(game, v));
    }

    private static EntityChoiceArgument locationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested() && isLocationPermanent().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static boolean isOtherControlledVampireInCombat(Game game, CombatView combat, View subject) {
        View acting = combat.actingMinion();
        View defending = combat.defendingMinion();
        boolean actingMatch = acting != null && !acting.id().equals(subject.id())
                && subject.controllerId().equals(acting.controllerId()) && isVampire().test(game, acting);
        boolean defMatch = defending != null && !defending.id().equals(subject.id())
                && subject.controllerId().equals(defending.controllerId()) && isVampire().test(game, defending);
        return actingMatch || defMatch;
    }

    private static boolean isChosenForContractOnActingMinion(Game game, View subject) {
        View actor = game.view().currentAction().flatMap(ActionView::actingMinion).orElse(null);
        if (actor == null) {
            return false;
        }
        String sid = subject.id().toString();
        return actor.attachedViews().stream()
                .anyMatch(att -> sid.equals(att.optionalString(Attributes.OPTION).orElse(null)));
    }

    private static boolean hasOtherUnlockedReadyAnarch(Game game, View subject) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReadyAndUnlocked().test(game, v)
                && vampireOfSect(Sect.ANARCH).test(game, v));
    }

    private static EntityChoiceArgument otherUnlockedReadyAnarchChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReadyAndUnlocked().test(av.game(), v)
                                    && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static BiPredicate<Game, View> hasOtherControlledReadyMinion(boolean requireLocked) {
        return (game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReady().test(game, v)
                && isMinion().test(game, v)
                && (!requireLocked || isLocked().test(game, v)));
    }

    private static EntityChoiceArgument otherControlledReadyMinionChoice(boolean requireLocked) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReady().test(av.game(), v)
                                    && isMinion().test(av.game(), v)
                                    && (!requireLocked || isLocked().test(av.game(), v)))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument controlledReadyMinionChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && av.controllerId().equals(v.controllerId())
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static boolean hasOtherReadyLockedLaibon(Game game, View subject) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && !v.id().equals(subject.id())
                && subject.controllerId().equals(v.controllerId())
                && isReady().test(game, v)
                && isLocked().test(game, v)
                && vampireOfSect(Sect.LAIBON).test(game, v));
    }

    private static EntityChoiceArgument otherReadyLockedLaibonChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && subj != null && !v.id().equals(subj.id())
                                    && subj.controllerId().equals(v.controllerId())
                                    && isReady().test(av.game(), v)
                                    && isLocked().test(av.game(), v)
                                    && vampireOfSect(Sect.LAIBON).test(av.game(), v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static boolean hasAnyWoundedAlly(Game game) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && isAlly().test(game, v)
                && v.optionalInteger(Attributes.LIFE, 0) < startingLifeOf(v));
    }

    private static EntityChoiceArgument woundedAllyChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isAlly().test(av.game(), v)
                                && v.optionalInteger(Attributes.LIFE, 0) < startingLifeOf(v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static BiPredicate<Game, View> hasLockedAllyOrYoungerVampire() {
        return (game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && isLocked().test(game, v)
                && (isAlly().test(game, v) || isYoungerVampire(game, v, subject)));
    }

    private static EntityChoiceArgument lockedAllyOrYoungerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && isLocked().test(av.game(), v)
                                    && (isAlly().test(av.game(), v)
                                            || (subj != null && isYoungerVampire(av.game(), v, subj))))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static boolean currentActionRequiresAnyDiscipline(Game game, Set<String> disciplines) {
        return game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> cardRequiresAnyDiscipline(c, disciplines))
                .orElse(false);
    }

    private static boolean isCurrentActionSourceType(Game game, String expectedType) {
        return game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(c -> hasCardType(c, expectedType))
                .orElse(false);
    }

    private static boolean cardRequiresAnyDiscipline(Card card, Set<String> disciplines) {
        for (String d : disciplines) {
            String fullName = DisciplineHelper.toDiscipline(d.toLowerCase());
            String val = fullName != null ? card.get(fullName) : card.get(d);
            if (val != null && !val.isBlank()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasDisciplineLevel(View minion, String disc, boolean superior) {
        String fullName = DisciplineHelper.toDiscipline(disc.toLowerCase());
        String key = fullName != null ? fullName : disc;
        DisciplineLevel lvl = minion.enumValue(key, DisciplineLevel.class).value();
        if (lvl == null) {
            return false;
        }
        return !superior || lvl == DisciplineLevel.SUPERIOR;
    }

    private static boolean hasAttachedCardId(View host, String cardId) {
        return host != null && host.attachedViews().stream()
                .anyMatch(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static int countAttachedByCardId(View host, String cardId) {
        if (host == null) {
            return 0;
        }
        return (int) host.attachedViews().stream()
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static Optional<View> findUnlockedAttachedByCardId(View host, String cardId) {
        if (host == null) {
            return Optional.empty();
        }
        return host.attachedViews().stream()
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .findFirst();
    }

    private static boolean isWeaponOrVehicle(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE))
                        || c.weaponDefinition().isPresent()
                        || "Weapon".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static int startingLifeOf(View v) {
        return v.optionalCard()
                .map(c -> Conversions.toInteger(c.get(Card.LIFE)))
                .orElse(0);
    }

    private static int capacityOrCostOf(Game game, View minion) {
        if (isVampire().test(game, minion)) {
            return minion.integerValue(Attributes.CAPACITY, 0).value();
        }
        return minion.optionalCard()
                .map(c -> {
                    int pool = Conversions.toInteger(c.get(Card.POOL_COST));
                    int blood = Conversions.toInteger(c.get(Card.BLOOD_COST));
                    return Math.max(pool, blood);
                })
                .orElse(1);
    }

    private static boolean isYoungerVampire(Game game, View candidate, View reference) {
        if (candidate == null || reference == null) {
            return false;
        }
        return isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value()
                        < reference.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static boolean hasCardType(Card c, String expectedType) {
        String type = c.get(Card.TYPE);
        if (type == null || expectedType == null) {
            return false;
        }
        for (String token : type.split("/")) {
            if (token.trim().equalsIgnoreCase(expectedType.trim())) {
                return true;
            }
        }
        return false;
    }

    private static void sendToTorpor(Game game, View vampire) {
        game.queue().push(Events.changeMinionRegion(
                vampire.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
    }

    private static void burnMinionInsteadOfSteal(Game game, View minion) {
        game.queue().push(Events.changeMinionRegion(
                minion.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
    }

    private static void burnBloodOrLife(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            int cur = minion.optionalInteger(Attributes.BLOOD, 0);
            int burn = Math.min(cur, amount);
            if (burn > 0) {
                StandardGameActions.payBlood(minion, burn);
            }
        } else {
            int cur = minion.optionalInteger(Attributes.LIFE, 0);
            int next = Math.max(0, cur - amount);
            minion.set(Attributes.LIFE, next);
            if (next == 0) {
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    private static void applyUnpreventableDamage(Game game, View minion, int amount) {
        if (isVampire().test(game, minion)) {
            int cur = minion.optionalInteger(Attributes.BLOOD, 0);
            if (cur >= amount) {
                StandardGameActions.payBlood(minion, amount);
            } else {
                minion.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        } else {
            burnBloodOrLife(game, minion, amount);
        }
    }

    private static void burnPool(Game game, PlayerView player, int amount) {
        if (player != null && amount > 0) {
            int next = Math.max(0, player.pool() - amount);
            player.set(Attributes.POOL, next);
            if (next == 0) {
                game.queue().push(Events.playerOusted(player.id()));
            }
        }
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static int corruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return 0;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(prefix)) {
                return Conversions.toInteger(trimmed.substring(prefix.length()));
            }
        }
        return 0;
    }

    private static void clearCorruptionCountersFor(View minion, UUID playerId) {
        if (minion == null || playerId == null) {
            return;
        }
        String raw = minion.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        String prefix = playerId + ":";
        List<String> kept = new java.util.ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith(prefix)) {
                kept.add(trimmed);
            }
        }
        minion.set(Attributes.CORRUPTION_COUNTERS, kept.isEmpty() ? null : String.join(",", kept));
    }

    private static Optional<View> findView(Game game, UUID id) {
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }

    /**
     * Builds {@code Consume the Dead} ({@code 100417}): Nagaraja, Burn Option; {@code [ACTION]} +1
     * stealth directed action to enter combat with a wraith ally or burn a wraith retainer;
     * {@code [REACTION]} usable during combat by a ready (even locked) Nagaraja when a minion is
     * being burned (not by diablerie) — removes that minion from the game instead and this Nagaraja
     * gains 1 blood (vampire) or X+1 blood (ally of cost X).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder consumeTheDead(String id) {
        BiPredicate<Game, View> isWraithTarget = (game, v) -> v != null && v.isInPlay()
                && isWraithView(v)
                && ((isAlly().test(game, v) && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        || isRetainerCard(v));

        return CardBuilder.create(id)
                .name("Consume the Dead")
                .type("Action / Reaction")
                .clan("Nagaraja")
                .burnOption()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create(id + ":action")
                        .name("Consume the Dead (Enter Combat with Wraith Ally / Burn Wraith Retainer)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(tid -> findView(game, tid))
                                            .orElse(null);
                                    if (actor == null || target == null || !target.isInPlay()) {
                                        return;
                                    }
                                    if (isAlly().test(game, target)) {
                                        CombatView.createStandalone(game, actor.id(), target.id());
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, target);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isWraithTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isVampire(), hasClan("Nagaraja")))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> game.views().anyMatch(v -> isWraithTarget.test(game, v)))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("Consume the Dead (Remove Burned Minion from Game, Gain Blood)")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().view().currentCombat()
                                        .map(c -> List.of(c.actingMinionId(), c.defendingMinionId()).stream()
                                                .filter(c::isBeingBurned)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), hasClan("Nagaraja")))
                        .usable(allOf(isReady(),
                                (BiPredicate<Game, View>) (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                || c.step() == CombatStep.END_OF_ROUND
                                                || c.step() == CombatStep.END_OF_COMBAT)
                                        .map(c -> c.isBeingBurned(c.actingMinionId())
                                                || c.isBeingBurned(c.defendingMinionId()))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            View reactor = av.subject().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .orElse(null);
                            if (combat == null || reactor == null || target == null) {
                                return;
                            }
                            combat.removePendingRegionChange(target.id());
                            combat.recordPendingRegionChange(new PendingRegionChange(
                                    target.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                            int gain = isVampire().test(game, target)
                                    ? 1
                                    : Math.max(0, allyOrRetainerCost(target)) + 1;
                            addBlood(reactor, gain);
                            av.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                            String targetName = target.optionalCard().map(Card::name).orElse("minion");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "removed " + targetName + " from game (+" + gain + " blood)");
                        }));
    }

    /**
     * Builds {@code Ritual of the Bitter Rose} ({@code 101642}): Action Modifier / Combat — each
     * ready vampire you control gains blood from the blood bank equal to the blood on a vampire
     * being burned either by diablerie or while in combat with this minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ritualOfTheBitterRose(String id) {
        return CardBuilder.create(id)
                .name("Ritual of the Bitter Rose")
                .type("Action Modifier / Combat")
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create(id + ":modifier")
                        .name("Ritual of the Bitter Rose (Diablerie)")
                        .modifier(ActionEffectDefinition.modifier())
                        .assignable(isMinion())
                        .usable(allOf(isReady(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.actionKind() == ActionKind.DIABLERIE)
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Ritual of the Bitter Rose (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    if (!combat.isBeingBurned(oppId)) {
                                        return;
                                    }
                                    View opp = game.getView(oppId);
                                    if (!isVampire().test(game, opp)) {
                                        return;
                                    }
                                    int bloodOnBurned = opp.optionalInteger(Attributes.BLOOD, 0);
                                    if (bloodOnBurned <= 0) {
                                        return;
                                    }
                                    UUID ctrlId = combat.controllerOf(sid);
                                    game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    && !v.isContested()
                                                    && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && isVampire().test(game, v))
                                            .forEach(v -> addBlood(v, bloodOnBurned));
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> {
                                    UUID oppId = c.opposingMinionId(subject.id());
                                    View opp = game.getView(oppId);
                                    return isVampire().test(game, opp) && c.isBeingBurned(oppId);
                                })
                                .orElse(false))));
    }

    private static boolean isWraithView(View view) {
        return view.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return sub != null && sub.toLowerCase().contains("wraith");
                })
                .orElse(false);
    }

    private static boolean isRetainerCard(View view) {
        return view.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static void addBlood(View minion, int amount) {
        if (minion != null && amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    private static int allyOrRetainerCost(View view) {
        return view.optionalCard()
                .map(c -> {
                    String rawPool = c.get(Card.POOL_COST);
                    String rawBlood = c.get(Card.BLOOD_COST);
                    int pool = rawPool != null && !rawPool.isBlank() ? Conversions.toInteger(rawPool) : 0;
                    int blood = rawBlood != null && !rawBlood.isBlank() ? Conversions.toInteger(rawBlood) : 0;
                    return Math.max(pool, blood);
                })
                .orElse(0);
    }
}
