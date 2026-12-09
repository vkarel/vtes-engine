package net.vekn.vtes.effects;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAction;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isHuntAction;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isPoliticalAction;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notPlayedLimitedBleedModifier;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 18 Action Modifiers (30 cards in
 * {@code StandardCardsActionModifiers}) and Reactions (22 cards in {@code StandardCardsReactions}).
 */
public final class ModifierReactionWave18Factories {

    private static final String AM_TYPE = "Action Modifier";
    private static final String AM_REACT_TYPE = "Action Modifier / Reaction";
    private static final String AM_COMBAT_TYPE = "Action Modifier / Combat";
    private static final String REACTION_TYPE = "Reaction";
    private static final String COMBAT_REACT_TYPE = "Combat / Reaction";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    private ModifierReactionWave18Factories() {
    }

    // =========================================================================
    // Group 1: 30 Action Modifiers (StandardCardsActionModifiers.java)
    // =========================================================================

    /**
     * Builds {@code Blood Awakening} ({@code 100193}): 1 blood; {@code [qui]} Reaction +1
     * intercept; {@code [QUI]} AM if younger vampire attempts to block, attempt fails and that
     * vampire cannot block this action again.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodAwakening(String id) {
        return CardBuilder.create(id)
                .name("Blood Awakening")
                .type(AM_REACT_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Blood Awakening"))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                blockingMinionIsYoungerVampire())));
    }

    /**
     * Builds {@code Burning Touch} ({@code 100270}): {@code [tha]} Combat strike: 1 damage
     * unpreventable by Fortitude; {@code [val]} AM if blocked blocker burns 1 blood/life before
     * combat; {@code [VAL]} AM bleed +1 (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burningTouch(String id) {
        return CardBuilder.create(id)
                .name("Burning Touch")
                .type(AM_COMBAT_TYPE)
                .disciplines("val tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":tha_strike")
                                .strikeDefinition(StrikeDefinition.builder(id + ":tha_s", StrikeKind.SPECIAL)
                                        .allowedRanges(Set.of(CombatRange.CLOSE))
                                        .damageType(DamageType.NORMAL)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(oppId)
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(1)
                                                        .fortitudeUnpreventable(true)
                                                        .build());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("tha"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onBlocked((game, action, eff) -> action.blockingMinion()
                                        .ifPresent(b -> burnBloodOrLife(game, b, 1))))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Burning Touch")
                                .limitedBleed())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Claiming the Body} ({@code 100352}): 1 blood; ready unlocked Blood Brother
     * of same circle when blocked (before block resolution): {@code [san]} lock blocker and end
     * action; {@code [SAN]} also unlock acting Blood Brother.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder claimingTheBody(String id) {
        BiPredicate<Game, View> sameCircleBB = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            View actor = action != null ? action.actingMinion().orElse(null) : null;
            return actor != null && !actor.id().equals(subject.id())
                    && hasClan("Blood Brother").test(game, actor)
                    && hasClan("Blood Brother").test(game, subject);
        };
        return CardBuilder.create(id)
                .name("Claiming the Body")
                .type(AM_TYPE)
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                hasBlockingMinion(), sameCircleBB)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                hasBlockingMinion(), sameCircleBB)));
    }

    /**
     * Builds {@code Command} ({@code 100380}): {@code [dom]} when an ally attempts to block, the
     * attempt fails, lock the ally, and it cannot block this action again; {@code [DOM]} also
     * attach so the ally does not unlock on its next unlock phase (burns on next unlock).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder command(String id) {
        return CardBuilder.create(id)
                .name("Command")
                .type(AM_TYPE)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> {
                                        b.set(Attributes.LOCKED, true);
                                        b.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), blockingMinionIsAlly())));
    }

    /**
     * Builds {@code Council of Seraphim} ({@code 100433}): Seraph (burn option); when a minion
     * attempts to block, if Sabbat vampire block fails & cannot block again; otherwise -1
     * intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder councilOfSeraphim(String id) {
        return CardBuilder.create(id)
                .name("Council of Seraphim")
                .type(AM_TYPE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.blockingMinion().ifPresent(b -> {
                                    if (vampireOfSect(Sect.SABBAT).test(game, b)) {
                                        action.failCurrentBlock();
                                    } else {
                                        action.set(Attributes.INTERCEPT,
                                                action.optionalInteger(Attributes.INTERCEPT, 0) - 1);
                                    }
                                })))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT))));
    }

    /**
     * Builds {@code CrimethInc.} ({@code 100446}): Anarch, post-action after successful action:
     * {@code [pro]} unlock this Anarch; {@code [qui]} unlock another ready Anarch; {@code [tha]}
     * put in play (minion phase burn 1 pool to unlock a ready Anarch you control).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crimethInc(String id) {
        return CardBuilder.create(id)
                .name("CrimethInc.")
                .type(AM_TYPE)
                .disciplines("pro qui tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(a -> a.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), afterSuccessfulAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), afterSuccessfulAction()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> {
                                            PlayerView ctrl = game.view().player(action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            card.set(Attributes.CONTROLLER, ctrl.id());
                                            card.set(Attributes.ATTACHED_TO, ctrl.id());
                                            game.reconcile();
                                        })))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), afterSuccessfulAction())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_anarch")
                        .name("CrimethInc.: Burn 1 Pool to Unlock Ready Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfSect(Sect.ANARCH).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfSect(Sect.ANARCH).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(vamp -> {
                                    burnPool(game, game.view().player(av.controllerId()), 1);
                                    vamp.set(Attributes.LOCKED, false);
                                })));
    }

    /**
     * Builds {@code Deadly Secrets} ({@code 102376}): Nosferatu; {@code [obf]} bleed +1 (limited);
     * {@code [OBF]} polling step force another vampire to abstain and draw 1 card if referendum
     * passes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deadlySecrets(String id) {
        return CardBuilder.create(id)
                .name("Deadly Secrets")
                .type(AM_TYPE)
                .clan("Nosferatu")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Deadly Secrets")
                                .limitedBleed())
                        .assignable(allOf(vampireWith("obf"), hasClan("Nosferatu")))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Deadly Secrets"))))
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().filter(o -> o == ReferendumOutcome.PASSED).isPresent()) {
                                        ref.action().map(ActionView::actingPlayerId)
                                                .map(pid -> game.view().player(pid))
                                                .ifPresent(PlayerView::drawCard);
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan("Nosferatu")))
                        .usable(allOf(isReady(), isActingMinion(), isPoliticalAction(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

    /**
     * Builds {@code Deed the Heart's Desire} ({@code 100513}): 1 blood, as action is announced;
     * {@code [qui]} chosen younger vampire cannot block this action; {@code [QUI]} also cannot
     * play reaction cards this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deedTheHeartsDesire(String id) {
        return CardBuilder.create(id)
                .name("Deed the Heart's Desire")
                .type(AM_TYPE)
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction()))
                        .argument(youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(v -> TimedMinionRestrictions.apply(
                                                v, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction()))
                        .argument(youngerVampireChoice()));
    }

    /**
     * Builds {@code Devil-Channel: Throat} ({@code 100540}): 1 blood, Reflex/Frenzy; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} AM when non-werewolf ally or younger vampire
     * attempts to block, fail block & forbid; {@code [ABO]} also lock blocking minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder devilChannelThroat(String id) {
        BiPredicate<Game, View> eligibleBlocker = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            View blocker = action != null ? action.blockingMinion().orElse(null) : null;
            if (blocker == null) {
                return false;
            }
            if (isAlly().test(game, blocker)) {
                return !isWerewolf(blocker);
            }
            return isYoungerVampire(game, blocker, subject);
        };
        return CardBuilder.create(id)
                .name("Devil-Channel: Throat")
                .type(AM_TYPE)
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), eligibleBlocker)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                inActionState(ActionState.BLOCK_ATTEMPT), eligibleBlocker)));
    }

    /**
     * Builds {@code Domain of Evernight} ({@code 100571}): {@code [obf]} +1 stealth; {@code [tem]}
     * all combat damage inflicted on vampires is aggravated; {@code [TEM]} post-action after
     * successful action unlock acting vampire (once per turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder domainOfEvernight(String id) {
        return CardBuilder.create(id)
                .name("Domain of Evernight")
                .type(AM_TYPE)
                .disciplines("tem obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Domain of Evernight"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, true)))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(a -> {
                                    a.markUsedThisTurn("domain_evernight:" + id);
                                    a.set(Attributes.LOCKED, false);
                                })))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), isActingMinion(), afterSuccessfulAction(),
                                (game, subject) -> !subject.isUsedThisTurn("domain_evernight:" + id))));
    }

    /**
     * Builds {@code Fae Contortion} ({@code 100689}): Reflex; {@code [myt]} cancel grapple card as
     * played; {@code [obt]} Combat maneuver; {@code [myt]} Combat maneuver; {@code [MYT]} AM +1
     * stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder faeContortion(String id) {
        return CardBuilder.create(id)
                .name("Fae Contortion")
                .type(AM_COMBAT_TYPE)
                .reflex()
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentGameAction()
                                        .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                        .map(c -> c.name().toLowerCase().contains("grapple"))
                                        .orElse(false)))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt_man")
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":myt_man")
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("myt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Fae Contortion"))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Force of Personality} ({@code 100758}): 1 blood; {@code [pre]} Combat strike:
     * combat ends; {@code [PRE]} AM as action is announced: non-zombie allies cannot block and
     * blocking vampires burn 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder forceOfPersonality(String id) {
        return CardBuilder.create(id)
                .name("Force of Personality")
                .type(AM_COMBAT_TYPE)
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> {
                                    if (isAlly().test(game, blocker)) {
                                        return !isZombie(blocker);
                                    }
                                    return isVampire().test(game, blocker)
                                            && blocker.optionalInteger(Attributes.BLOOD, 0) < 1;
                                })
                                .onBlocked((game, action, eff) -> action.blockingMinion()
                                        .filter(b -> isVampire().test(game, b))
                                        .ifPresent(b -> StandardGameActions.payBlood(b, 1))))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Heart's Desire} ({@code 100905}): 1 blood, bleed action; {@code [aus][chi]}
     * +1 bleed (limited) and fail current block by ally or younger vampire; {@code [AUS][CHI]}
     * +2 bleed (limited) and same.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heartsDesire(String id) {
        return CardBuilder.create(id)
                .name("Heart's Desire")
                .type(AM_TYPE)
                .disciplines("aus chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Heart's Desire")
                                .limitedBleed()
                                .onAttach((game, action, eff) -> failIfAllyOrYoungerBlocking(game, action)))
                        .assignable(vampireWithAll("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Heart's Desire")
                                .limitedBleed()
                                .onAttach((game, action, eff) -> failIfAllyOrYoungerBlocking(game, action)))
                        .assignable(vampireWithAllSuperior("aus", "chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Into Thin Air} ({@code 101001}): do not replace until unlock phase;
     * {@code [obf]} +1 stealth; {@code [OBF]} +2 stealth; cannot be played on the same action as
     * Lost in Crowds ({@code 101129}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder intoThinAir(String id) {
        BiPredicate<Game, View> noLostInCrowds = (game, subject) -> game.view().currentAction()
                .map(a -> a.attachedEffects().stream()
                        .noneMatch(e -> "101129".equals(e.optionalString(Attributes.CARD_ID).orElse(null))))
                .orElse(true);
        return CardBuilder.create(id)
                .name("Into Thin Air")
                .type(AM_TYPE)
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Into Thin Air"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth(), noLostInCrowds)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Into Thin Air"))
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth(), noLostInCrowds)));
    }

    /**
     * Builds {@code Knotted Cord} ({@code 101064}): requires infernal vampire; polling step of a
     * political action: force a younger vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder knottedCord(String id) {
        return CardBuilder.create(id)
                .name("Knotted Cord")
                .type(AM_REACT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Knotted Cord")))))
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(allOf(isReady(), isActingMinion(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .argument(youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Knotted Cord")))))
                        .assignable(allOf(isVampire(), isInfernal()))
                        .usable(allOf(isReadyToReact(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .argument(youngerVampireChoice()));
    }

    /**
     * Builds {@code Make an Example} ({@code 101146}): Guruhi; non-acting Guruhi when an acting
     * Laibon you control is blocked (before combat): inflict 2 unpreventable damage on both acting
     * Laibon and blocking minion and end the action without combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder makeAnExample(String id) {
        return CardBuilder.create(id)
                .name("Make an Example")
                .type(AM_TYPE)
                .clan("Guruhi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(a -> applyUnpreventableDamage(game, a, 2));
                                    action.blockingMinion().ifPresent(b -> applyUnpreventableDamage(game, b, 2));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireOfClan("Guruhi"))
                        .usable(allOf(isReady(), hasBlockingMinion(), (game, subject) -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            View actor = action != null ? action.actingMinion().orElse(null) : null;
                            return actor != null
                                    && !actor.id().equals(subject.id())
                                    && Objects.equals(actor.controllerId(), subject.controllerId())
                                    && vampireOfSect(Sect.LAIBON).test(game, actor);
                        })));
    }

    /**
     * Builds {@code Masca} ({@code 101177}): 1 blood; {@code [obf]} +1 stealth; {@code [str]}
     * optional limited additional strike each round of combat this action; {@code [STR]} as
     * {@code [str]} plus +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masca(String id) {
        String addStrikeId = id + ":add_strike";
        CombatEffectDefinition addStrikeDef = CombatEffectDefinition.builder(addStrikeId)
                .duration(CombatEffectDuration.COMBAT)
                .limitedAdditionalStrike(true)
                .build();
        return CardBuilder.create(id)
                .name("Masca")
                .type(AM_TYPE)
                .disciplines("str obf")
                .bloodCost(1)
                .combatEffect(addStrikeDef)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Masca"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, addStrikeId)))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Masca")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, addStrikeId)))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Memory Rift} ({@code 101199}): Anarch, as action is announced: {@code [dem]}
     * chosen titled or younger vampire cannot block; {@code [obf]} +1 stealth; {@code [pre]}
     * strike: combat ends in round 1 if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder memoryRift(String id) {
        String sceId = id + ":r1_sce";
        CombatEffectDefinition sceDef = CombatEffectDefinition.builder(sceId)
                .duration(CombatEffectDuration.ROUND)
                .strikeDefinition(StrikeDefinition.builder(sceId + ":s", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(BOTH_RANGES)
                        .build())
                .build();
        return CardBuilder.create(id)
                .name("Memory Rift")
                .type(AM_TYPE)
                .disciplines("dem obf pre")
                .combatEffect(sceDef)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false)))
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && (isTitled().test(av.game(), v)
                                                            || (actor != null && isYoungerVampire(av.game(), v, actor))))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Memory Rift"))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, sceId)))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Mind of the Wilds} ({@code 101214}): {@code [ani][aus]} if blocked, 1 optional
     * maneuver in round 1 and blocking minion cannot strike: combat ends; {@code [ANI][AUS]} also
     * +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mindOfTheWilds(String id) {
        String manId = id + ":man";
        String noSceId = id + ":no_sce";
        return CardBuilder.create(id)
                .name("Mind of the Wilds")
                .type(AM_TYPE)
                .disciplines("ani aus")
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(noSceId)
                        .duration(CombatEffectDuration.COMBAT)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() == StrikeKind.COMBAT_ENDS
                                        ? Optional.of("Cannot strike: combat ends (Mind of the Wilds)")
                                        : Optional.empty())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, manId))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, noSceId)))
                        .assignable(vampireWithAll("ani", "aus"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mind of the Wilds")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, manId))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, noSceId)))
                        .assignable(vampireWithAllSuperior("ani", "aus"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())));
    }

    /**
     * Builds {@code Mirror's Visage} ({@code 101224}): 1 blood; {@code [chi]} if blocked before
     * block resolution, unlock acting vampire, lock blocker, end action, acting vampire cannot act
     * again this turn; {@code [CHI]} +2 stealth if undirected else +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mirrorsVisage(String id) {
        return CardBuilder.create(id)
                .name("Mirror's Visage")
                .type(AM_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(a -> {
                                        a.set(Attributes.LOCKED, false);
                                        a.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                    });
                                    action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    int bonus = action.isDirected() ? 1 : 2;
                                    action.set(Attributes.STEALTH,
                                            action.optionalInteger(Attributes.STEALTH, 0) + bonus);
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), canGainStealth())));
    }

    /**
     * Builds {@code Nightshades} ({@code 101286}): {@code [obt]} as action is announced, chosen
     * ally or younger vampire gets -1 intercept; {@code [OBT]} usable when a minion attempts to
     * block, -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nightshades(String id) {
        return CardBuilder.create(id)
                .name("Nightshades")
                .type(AM_TYPE)
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Nightshades",
                                        (game, action, eff) -> action.blockingMinionId()
                                                .equals(eff.optionalId(Attributes.TARGET_MINION))))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(allyOrYoungerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Nightshades"))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT))));
    }

    /**
     * Builds {@code Patterns in the Chaos} ({@code 101378}): post-action after successful bleed;
     * {@code [dem]} look at top card of target Methuselah's library; {@code [DEM]} look at target
     * Methuselah's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder patternsInTheChaos(String id) {
        return CardBuilder.create(id)
                .name("Patterns in the Chaos")
                .type(AM_TYPE)
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.targetPlayerId()
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(target -> {
                                            String topId = target.library().isEmpty()
                                                    ? ""
                                                    : target.library().getFirst().id().toString();
                                            action.set(Attributes.OPTION, "lib:" + topId);
                                        })))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), afterSuccessfulAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.targetPlayerId()
                                        .map(pid -> game.view().player(pid))
                                        .ifPresent(target -> {
                                            String handIds = target.hand().stream()
                                                    .map(c -> c.id().toString())
                                                    .reduce((a, b) -> a + "," + b)
                                                    .orElse("");
                                            action.set(Attributes.OPTION, "hand:" + handIds);
                                        })))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), afterSuccessfulAction())));
    }

    /**
     * Builds {@code Predator's Mastery} ({@code 101478}): Reflex; {@code [abo]} cancel frenzy;
     * {@code [abo]} bleed +1 (limited); {@code [ABO]} bleed +1 (limited) and non-mortal allies
     * and vampires with capacity < 5 cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder predatorsMastery(String id) {
        return CardBuilder.create(id)
                .name("Predator's Mastery")
                .type(AM_TYPE)
                .reflex()
                .disciplines("abo")
                .gameAction(reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Predator's Mastery")
                                .limitedBleed())
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Predator's Mastery")
                                .limitedBleed()
                                .forbidsBlock((game, action, eff, blocker) -> {
                                    if (isAlly().test(game, blocker)) {
                                        return !isMortal(blocker);
                                    }
                                    return isVampire().test(game, blocker)
                                            && blocker.integerValue(Attributes.CAPACITY, 0).value() < 5;
                                }))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Psalm of the Damned} ({@code 101505}): {@code [pre]} bleed: burn 1 pool for
     * +1 bleed (limited); {@code [mal]} chosen minion cannot play reaction cards this action;
     * {@code [MAL]} also cannot block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psalmOfTheDamned(String id) {
        return CardBuilder.create(id)
                .name("Psalm of the Damned")
                .type(AM_TYPE)
                .disciplines("mal pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Psalm of the Damned")
                                .limitedBleed()
                                .onAttach((game, action, eff) ->
                                        burnPool(game, game.view().player(action.actingPlayerId()), 1)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(),
                                notPlayedLimitedBleedModifier(),
                                (game, subject) -> game.view().player(subject.controllerId()).pool() >= 1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(m -> TimedMinionRestrictions.apply(
                                                m, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWith("mal"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(anyReadyMinionChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .ifPresent(m -> TimedMinionRestrictions.apply(
                                                m, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                EffectDuration.END_OF_ACTION, action.actingPlayerId(), id))))
                        .assignable(vampireWithSuperior("mal"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))
                        .argument(anyReadyMinionChoice()));
    }

    /**
     * Builds {@code Psychomachia} ({@code 101511}): 1 blood, when ally or younger vampire blocks
     * (before block resolution): {@code [pre]} unlock acting vampire & end action; {@code [dai]}
     * fail block & forbid blocking again; {@code [DAI]} also deal 1 unpreventable environmental
     * damage to blocking minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psychomachia(String id) {
        return CardBuilder.create(id)
                .name("Psychomachia")
                .type(AM_TYPE)
                .disciplines("dai pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinion().ifPresent(b -> applyUnpreventableDamage(game, b, 1));
                                    action.failCurrentBlock();
                                }))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasBlockingMinion(),
                                blockingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Quicksilver Contemplation} ({@code 101533}): 1 blood; {@code [aus]} Reaction
     * +1 intercept; {@code [tem]} Reaction reduce bleed against you by 2; {@code [aus][tem]}
     * polling step force younger vampire to abstain; {@code [AUS][TEM]} AM bleed +2 (unlimited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quicksilverContemplation(String id) {
        return CardBuilder.create(id)
                .name("Quicksilver Contemplation")
                .type(AM_REACT_TYPE)
                .disciplines("aus tem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Quicksilver Contemplation"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Quicksilver Contemplation"))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Quicksilver Contemplation")))))
                        .assignable(vampireWithAll("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .argument(youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Quicksilver Contemplation"))
                        .assignable(vampireWithAllSuperior("aus", "tem"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), isBleedAction())));
    }

    /**
     * Builds {@code Random Patterns} ({@code 101540}): {@code [aus][dem]} Reaction +1 intercept;
     * {@code [AUS][DEM]} AM when a minion attempts to block, blocking minion gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder randomPatterns(String id) {
        return CardBuilder.create(id)
                .name("Random Patterns")
                .type(AM_REACT_TYPE)
                .disciplines("aus dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Random Patterns"))
                        .assignable(vampireWithAll("aus", "dem"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Random Patterns"))
                        .assignable(vampireWithAllSuperior("aus", "dem"))
                        .usable(allOf(isReady(), isActingMinion(), inActionState(ActionState.BLOCK_ATTEMPT))));
    }

    /**
     * Builds {@code Recurring Contemplation} ({@code 101572}): as action is announced, once per
     * turn: {@code [pre]} chosen ally cannot block; {@code [tem]} chosen ally or younger vampire
     * cannot block; {@code [TEM]} also burn 1 blood to lock chosen minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recurringContemplation(String id) {
        BiPredicate<Game, View> oncePerTurn = (game, subject) -> !game.view().isUsedThisTurn("rc:" + id);
        return CardBuilder.create(id)
                .name("Recurring Contemplation")
                .type(AM_TYPE)
                .disciplines("tem pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> game.view().markUsedThisTurn("rc:" + id)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isAlly().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> game.view().markUsedThisTurn("rc:" + id)))
                        .assignable(vampireWith("tem"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(allyOrYoungerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> {
                                    game.view().markUsedThisTurn("rc:" + id);
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                    eff.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(m -> m.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(), hasActiveAction(), oncePerTurn))
                        .argument(allyOrYoungerVampireChoice()));
    }

    /**
     * Builds {@code Repulsion} ({@code 101606}): {@code [pre]} as action is announced, 1 optional
     * maneuver to long if blocked; {@code [obe]} +1 stealth; {@code [OBE]} attach for permanent
     * +1 stealth (burns in torpor, max 1 per vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder repulsion(String id) {
        String longManId = id + ":long_man";
        return CardBuilder.create(id)
                .name("Repulsion")
                .type(AM_TYPE)
                .disciplines("obe pre")
                .attributeEffect(Attributes.STEALTH, 1)
                .combatEffect(CombatEffectDefinition.builder(longManId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.LONG)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, longManId)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Repulsion"))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(cid -> findView(game, cid))
                                                .ifPresent(card -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    card.set(Attributes.CONTROLLER, actor.controllerId());
                                                    card.set(Attributes.ATTACHED_TO, actor.id());
                                                    game.reconcile();
                                                }))))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), isActingMinion(), hasActiveAction(),
                                (game, subject) -> MasterLocationActions.countAttachedCards(subject, id) == 0)));
    }

    /**
     * Builds {@code Sense the Sin} ({@code 101718}): {@code [aus]} Reaction +1 intercept if
     * younger vampire acting; {@code [dai]} Reaction +1 intercept (+2 if acting minion has
     * corruption counters); {@code [DAI]} AM bleed +2 (limited) and minions with corruption
     * counters get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseTheSin(String id) {
        return CardBuilder.create(id)
                .name("Sense the Sin")
                .type(AM_REACT_TYPE)
                .disciplines("dai aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sense the Sin"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), actingMinionIsYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    boolean corrupted = action.actingMinion()
                                            .map(ModifierReactionWave18Factories::hasCorruptionCounters)
                                            .orElse(false);
                                    int bonus = corrupted ? 2 : 1;
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + bonus);
                                }))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Sense the Sin")
                                .limitedBleed()
                                .conditionalDelta(Attributes.INTERCEPT, -1,
                                        "-1 intercept for corrupted blocker from Sense the Sin",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(ModifierReactionWave18Factories::hasCorruptionCounters)
                                                .orElse(false)))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    // =========================================================================
    // Group 2: 22 Reactions (StandardCardsReactions.java)
    // =========================================================================

    /**
     * Builds {@code Aversion} ({@code 100118}): 1 blood; {@code [cel]} reduce bleed against you by
     * 1; {@code [val]} burn X pool to reduce bleed against you by 2X+1; {@code [VAL]} attach to
     * acting minion (-1 bleed when bleeding controller; any minion may burn as +1 stealth Ⓓ).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder aversion(String id) {
        return CardBuilder.create(id)
                .name("Aversion")
                .type(REACTION_TYPE)
                .disciplines("val cel")
                .bloodCost(1)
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
                        UUID actorId = action.actingMinionId();
                        return attachedHost != null && attachedHost.equals(actorId)
                                && Objects.equals(provider.controllerId(), action.targetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 bleed from Aversion");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Aversion"))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID ctrlId = eff.effectPlayerId().orElse(eff.controllerId());
                                    PlayerView ctrl = game.view().player(ctrlId);
                                    int x = Math.min(ctrl.pool(), Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 0)));
                                    if (x > 0) {
                                        burnPool(game, ctrl, x);
                                    }
                                    int reduction = 2 * x + 1;
                                    action.set(Attributes.BLEED_AMOUNT,
                                            action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - reduction);
                                }))
                        .assignable(vampireWith("val"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController()))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.game().view().player(av.controllerId()).pool())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.actingMinion().ifPresent(actor ->
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(cid -> findView(game, cid))
                                                .ifPresent(card -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    card.set(Attributes.CONTROLLER, eff.effectPlayerId().orElse(eff.controllerId()));
                                                    card.set(Attributes.ATTACHED_TO, actor.id());
                                                    game.reconcile();
                                                }))))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(readyToReactWithBlood(1), isBleedAction(), isDirectedAtController(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> a.bleedAmount() >= 1)
                                        .orElse(false))))
                .providedGameAction(burnPermanentDirectedAction(id + ":burn", "Burn Aversion", isMinion(), 1));
    }

    /**
     * Builds {@code Bliss} ({@code 100189}): {@code [dom][pre]} cancel a frenzy card as it is
     * played; {@code [DOM][PRE]} Combat strike: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bliss(String id) {
        return CardBuilder.create(id)
                .name("Bliss")
                .type(COMBAT_REACT_TYPE)
                .disciplines("dom pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWithAll("dom", "pre"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentGameAction()
                                        .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                        .map(Card::isFrenzy)
                                        .orElse(false)))
                        .evaluate((game, av) -> av.cancelParent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWithAllSuperior("dom", "pre"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Bloodstorm of Chorazin} ({@code 100224}): Baali (burn option); when this
     * Baali blocks an ally or younger vampire (before block resolution), lock this Baali, inflict
     * 1 unpreventable damage on acting minion and each retainer on acting minion, and end action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodstormOfChorazin(String id) {
        return CardBuilder.create(id)
                .name("Bloodstorm of Chorazin")
                .type(REACTION_TYPE)
                .clan("Baali")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(actor -> {
                                        applyUnpreventableDamage(game, actor, 1);
                                        for (View att : List.copyOf(actor.attachedViews())) {
                                            if (att.optionalCard().map(c -> hasCardType(c, "Retainer")).orElse(false)) {
                                                int life = att.optionalInteger(Attributes.LIFE, 0);
                                                if (life <= 1) {
                                                    StandardGameActions.burnPermanentToAshHeap(game, att);
                                                } else {
                                                    att.set(Attributes.LIFE, life - 1);
                                                }
                                            }
                                        }
                                    });
                                    action.failFromEffect();
                                }))
                        .assignable(vampireOfClan("Baali"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), actingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Car Bomb} ({@code 100293}): Anarch, as action is announced: lock reacting
     * Anarch; if acting minion has a vehicle, burn vehicle, inflict 2 unpreventable damage, and
     * action fails; otherwise -1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder carBomb(String id) {
        return CardBuilder.create(id)
                .name("Car Bomb")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    View actor = action.actingMinion().orElse(null);
                                    View vehicle = actor == null ? null : actor.attachedViews().stream()
                                            .filter(v -> v.optionalCard()
                                                    .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                                                    .orElse(false))
                                            .findFirst()
                                            .orElse(null);
                                    if (vehicle != null) {
                                        StandardGameActions.burnPermanentToAshHeap(game, vehicle);
                                        applyUnpreventableDamage(game, actor, 2);
                                        action.failFromEffect();
                                    } else {
                                        action.set(Attributes.STEALTH,
                                                action.optionalInteger(Attributes.STEALTH, 0) - 1);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReadyAndUnlocked(), hasActiveAction())));
    }

    /**
     * Builds {@code Conflict of Interests} ({@code 100404}): during a referendum, cancel votes and
     * ballots of a vampire belonging to the same clan as this reacting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conflictOfInterests(String id) {
        return CardBuilder.create(id)
                .name("Conflict of Interests")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Conflict of Interests")))))
                        .assignable(isMinion())
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    String clan = av.subject()
                                            .flatMap(s -> s.optionalString(Attributes.CLAN)
                                                    .or(() -> s.optionalCard().map(c -> c.get(Card.CLAN))))
                                            .orElse("");
                                    if (clan.isBlank()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && isReady().test(av.game(), v)
                                                    && vampireOfClan(clan).test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()));
    }

    /**
     * Builds {@code Confusion of the Eye} ({@code 100406}): {@code [obf]} reduce younger vampire's
     * or ally's bleed against you by 1; {@code [OBF]} during referendum before votes cast, acting
     * vampire cannot cast votes (and if referendum requires a titled vampire, referendum fails).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder confusionOfTheEye(String id) {
        return CardBuilder.create(id)
                .name("Confusion of the Eye")
                .type(REACTION_TYPE)
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Confusion of the Eye"))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController(),
                                actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum().ifPresent(ref -> {
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        ref.cancelMinionVotesAndAbstain(aid, "Confusion of the Eye");
                                    }
                                    boolean titledCaller = action.actingMinion()
                                            .map(a -> isTitled().test(game, a))
                                            .orElse(false);
                                    if (titledCaller) {
                                        ref.failFromEffect();
                                    }
                                })))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING))));
    }

    /**
     * Builds {@code Darksight} ({@code 100498}): 1 blood; {@code [obt]} +1 intercept; {@code [OBT]}
     * +1 intercept and if this vampire blocks, attach to acting minion (-1 stealth when bleeding
     * controller; any minion can burn as +1 stealth action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder darksight(String id) {
        return CardBuilder.create(id)
                .name("Darksight")
                .type(REACTION_TYPE)
                .disciplines("obt")
                .bloodCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        UUID attachedHost = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                        return attachedHost != null
                                && attachedHost.equals(action.actingMinionId())
                                && Objects.equals(provider.controllerId(), action.targetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1), "-1 stealth from Darksight");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Darksight"))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Darksight")
                                .onBlocked((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        action.actingMinion().ifPresent(actor ->
                                                eff.optionalId(Attributes.SOURCE_CARD)
                                                        .flatMap(cid -> findView(game, cid))
                                                        .ifPresent(card -> {
                                                            card.moveTo(Region.IN_PLAY);
                                                            card.set(Attributes.CONTROLLER, eff.effectPlayerId().orElse(eff.controllerId()));
                                                            card.set(Attributes.ATTACHED_TO, actor.id());
                                                            game.reconcile();
                                                        }));
                                    }
                                }))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                .providedGameAction(burnPermanentDirectedAction(id + ":burn", "Burn Darksight", isMinion(), 1));
    }

    /**
     * Builds {@code Faerie Wards} ({@code 100690}): 2 blood, ally or younger vampire taking action
     * directed at you or your card: {@code [aus]} +2 intercept; {@code [myt]} action fails & lock
     * reacting vampire; {@code [MYT]} also acting minion skips next unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder faerieWards(String id) {
        return CardBuilder.create(id)
                .name("Faerie Wards")
                .type(REACTION_TYPE)
                .disciplines("myt aus")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Faerie Wards"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyToReactWithBlood(2), canGainIntercept(),
                                isDirectedAtController(), actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2),
                                isDirectedAtController(), actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.SKIP_NEXT_UNLOCK, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2),
                                isDirectedAtController(), actingMinionIsAllyOrYounger())));
    }

    /**
     * Builds {@code Fillip} ({@code 100729}): vampire (usable by locked vampire), once per turn:
     * chosen younger locked vampire you control can play reactions and block as though unlocked
     * this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fillip(String id) {
        return CardBuilder.create(id)
                .name("Fillip")
                .type(REACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .wakesSubject()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> findView(game, sid))
                                        .ifPresent(s -> s.markUsedThisTurn("fillip:" + id))))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, subject) -> !subject.isUsedThisTurn("fillip:" + id)
                                        && game.views().anyMatch(v -> Objects.equals(subject.controllerId(), v.controllerId())
                                                && isReady().test(game, v)
                                                && isLocked().test(game, v)
                                                && isYoungerVampire(game, v, subject))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View subj = av.subject().orElse(null);
                                    return av.game().views()
                                            .filter(v -> av.controllerId().equals(v.controllerId())
                                                    && isReady().test(av.game(), v)
                                                    && isLocked().test(av.game(), v)
                                                    && subj != null && isYoungerVampire(av.game(), v, subj))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()));
    }

    /**
     * Builds {@code Final Loosening} ({@code 100730}): Anarch: {@code [dem]} polling step +4
     * votes; {@code [for]} if ally is acting, action fails, ally takes 1 environmental damage, and
     * lock this Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder finalLoosening(String id) {
        return CardBuilder.create(id)
                .name("Final Loosening")
                .type(REACTION_TYPE)
                .disciplines("aus dem for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES, 4, "+4 votes from Final Loosening"))
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(),
                                hasActiveReferendum(), inReferendumState(ReferendumState.POLLING))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(ally -> applyUnpreventableDamage(game, ally, 1));
                                    action.failFromEffect();
                                }))
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), hasActiveAction(),
                                (game, subject) -> game.view().currentAction()
                                        .flatMap(ActionView::actingMinion)
                                        .map(a -> isAlly().test(game, a))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Glare of Lies} ({@code 100835}): when a minion is bleeding you:
     * {@code [aus][obe]} look at acting controller's hand; {@code [AUS][OBE]} also reduce bleed by
     * 1 for each Action Modifier card in their hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder glareOfLies(String id) {
        return CardBuilder.create(id)
                .name("Glare of Lies")
                .type(REACTION_TYPE)
                .disciplines("aus obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView actorCtrl = game.view().player(action.actingPlayerId());
                                    String handIds = actorCtrl.hand().stream()
                                            .map(c -> c.id().toString())
                                            .reduce((a, b) -> a + "," + b)
                                            .orElse("");
                                    action.set(Attributes.OPTION, "glare:" + handIds);
                                }))
                        .assignable(vampireWithAll("aus", "obe"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    PlayerView actorCtrl = game.view().player(action.actingPlayerId());
                                    int modsInHand = (int) actorCtrl.hand().stream()
                                            .filter(c -> c.optionalCard()
                                                    .map(card -> hasCardType(card, "Action Modifier"))
                                                    .orElse(false))
                                            .count();
                                    if (modsInHand > 0) {
                                        action.set(Attributes.BLEED_AMOUNT,
                                                action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - modsInHand);
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("aus", "obe"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())));
    }

    /**
     * Builds {@code Guardian Vigil} ({@code 100868}): Anarch: {@code [aus]} +1 intercept;
     * {@code [cel]} 1 optional maneuver during resulting combat if blocked; {@code [for]} does not
     * lock for blocking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guardianVigil(String id) {
        String manId = id + ":man";
        return CardBuilder.create(id)
                .name("Guardian Vigil")
                .type(REACTION_TYPE)
                .disciplines("aus cel for")
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Guardian Vigil")
                                .evenIfNotNeeded())
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, manId)))
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), hasActiveAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onBlocked((game, action, eff) -> {
                                    if (eff.subjectId().equals(action.blockingMinionId())) {
                                        eff.subjectId().flatMap(sid -> findView(game, sid))
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false));
                                    }
                                }))
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyToReact(), hasActiveAction())));
    }

    /**
     * Builds {@code Hide the Heart} ({@code 100920}): {@code [aus]} reduce bleed against you by 1;
     * {@code [val]} once per action, action fails unless acting minion burns 1 blood; {@code [VAL]}
     * reduce bleed against you by 2 (or lock to reduce bleed against any Methuselah by 2).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hideTheHeart(String id) {
        return CardBuilder.create(id)
                .name("Hide the Heart")
                .type(REACTION_TYPE)
                .disciplines("val aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Hide the Heart"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.markUsedThisTurn("hth:" + id);
                                    View actor = action.actingMinion().orElse(null);
                                    if (actor != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(actor, 1);
                                    } else {
                                        action.failFromEffect();
                                    }
                                }))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> !a.isUsedThisTurn("hth:" + id))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Hide the Heart")
                                .onAttach((game, action, eff) -> {
                                    boolean targetedAtUs = Objects.equals(
                                            eff.effectPlayerId().orElse(eff.controllerId()),
                                            action.targetPlayerId().orElse(null));
                                    if (!targetedAtUs) {
                                        eff.subjectId().flatMap(sid -> findView(game, sid))
                                                .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyToReact(), isBleedAction())));
    }

    /**
     * Builds {@code Irregular Protocol} ({@code 101010}): 1 blood; during a referendum, lock
     * reacting vampire to force acting vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder irregularProtocol(String id) {
        return CardBuilder.create(id)
                .name("Irregular Protocol")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        aid, "Irregular Protocol"));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                isPoliticalAction(), hasActiveReferendum())));
    }

    /**
     * Builds {@code Loyalist} ({@code 101130}): Ventrue antitribu; during a referendum (usable by
     * locked vampire), +3 votes against referendum; if acting vampire is Sabbat and referendum
     * fails, move up to 2 blood from acting vampire to this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder loyalist(String id) {
        return CardBuilder.create(id)
                .name("Loyalist")
                .type(REACTION_TYPE)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.VOTES_AGAINST, 3, "+3 votes against from Loyalist")
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().filter(o -> o == ReferendumOutcome.FAILED).isEmpty()) {
                                        return;
                                    }
                                    View actor = ref.action().flatMap(ActionView::actingMinion).orElse(null);
                                    View reactor = eff.subjectId().flatMap(sid -> findView(game, sid)).orElse(null);
                                    if (actor != null && reactor != null && vampireOfSect(Sect.SABBAT).test(game, actor)) {
                                        int move = Math.min(2, actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (move > 0) {
                                            StandardGameActions.payBlood(actor, move);
                                            StandardGameActions.gainBloodCapped(reactor, move);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(allOf(isReady(), isPoliticalAction(), hasActiveReferendum())));
    }

    /**
     * Builds {@code Mental Maze} ({@code 101201}): 1 blood (0 for Ministry); when blocking an ally
     * or younger vampire before block resolution: {@code [obf]} lock reacting vampire & end
     * action; {@code [OBF]} end action without locking.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mentalMaze(String id) {
        return CardBuilder.create(id)
                .name("Mental Maze")
                .type(REACTION_TYPE)
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid)).ifPresent(s -> {
                                        if (!hasClan("Ministry").test(game, s)) {
                                            StandardGameActions.payBlood(s, 1);
                                        }
                                        s.set(Attributes.LOCKED, true);
                                    });
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), actingMinionIsAllyOrYounger(),
                                (game, subject) -> hasClan("Ministry").test(game, subject)
                                        || canPayBlood(1).test(game, subject))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid)).ifPresent(s -> {
                                        if (!hasClan("Ministry").test(game, s)) {
                                            StandardGameActions.payBlood(s, 1);
                                        }
                                    });
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyToReact(), isBlockingMinion(), actingMinionIsAllyOrYounger(),
                                (game, subject) -> hasClan("Ministry").test(game, subject)
                                        || canPayBlood(1).test(game, subject))));
    }

    /**
     * Builds {@code Ministry} ({@code 101218}): 1 blood, Black Hand; +2 intercept (+3 if acting
     * vampire is Sabbat); if this vampire does not block, locks after action resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ministry(String id) {
        return CardBuilder.create(id)
                .name("Ministry")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    boolean sabbatActor = action.actingMinion()
                                            .map(a -> vampireOfSect(Sect.SABBAT).test(game, a))
                                            .orElse(false);
                                    int bonus = sabbatActor ? 3 : 2;
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + bonus);
                                })
                                .onResolution((game, action, eff) -> {
                                    boolean didBlock = action.outcome().filter(o -> o == ActionOutcome.BLOCKED).isPresent()
                                            && eff.subjectId().equals(action.blockingMinionId());
                                    if (!didBlock) {
                                        eff.subjectId().flatMap(sid -> findView(game, sid))
                                                .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .delayReplacementAfterAction()
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(readyToReactWithBlood(1), canGainIntercept())));
    }

    /**
     * Builds {@code Mistaken Identity} ({@code 101227}): 1 blood; if a Ventrue antitribu is
     * hunting, the action fails and the acting vampire goes to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mistakenIdentity(String id) {
        return CardBuilder.create(id)
                .name("Mistaken Identity")
                .type(REACTION_TYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    UUID aid = action.actingMinionId();
                                    if (aid != null) {
                                        game.queue().push(
                                                Events.changeMinionRegion(aid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                    }
                                    action.failFromEffect();
                                }))
                        .assignable(isVampire())
                        .usable(allOf(readyToReactWithBlood(1), isHuntAction(),
                                (game, subject) -> game.view().currentAction()
                                        .flatMap(ActionView::actingMinion)
                                        .map(a -> vampireOfClan("Ventrue antitribu").test(game, a))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Predator's Communion} ({@code 101477}): Reflex; {@code [abo]} cancel frenzy;
     * {@code [abo]} +1 intercept when a vampire is acting; {@code [ABO]} usable by locked vampire
     * when a vampire is acting to unlock this reacting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder predatorsCommunion(String id) {
        BiPredicate<Game, View> vampActing = (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> isVampire().test(game, a))
                .orElse(false);
        return CardBuilder.create(id)
                .name("Predator's Communion")
                .type(REACTION_TYPE)
                .reflex()
                .disciplines("abo")
                .gameAction(reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Predator's Communion"))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), vampActing)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> findView(game, sid))
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), isLocked(), hasActiveAction(), vampActing)));
    }

    /**
     * Builds {@code Pulling Strings} ({@code 101516}): during a referendum: {@code [dom]} force a
     * younger vampire to abstain; {@code [DOM]} force any vampire to abstain.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pullingStrings(String id) {
        return CardBuilder.create(id)
                .name("Pulling Strings")
                .type(REACTION_TYPE)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Pulling Strings")))))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum()))
                        .argument(youngerVampireChoice()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(
                                                        tid, "Pulling Strings")))))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReadyToReact(), isPoliticalAction(), hasActiveReferendum()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

    /**
     * Builds {@code Unseen Hibernation} ({@code 102081}): 1 blood, Reflex; {@code [abo]} cancel
     * frenzy; {@code [abo]} during action directed at this vampire by non-older minion, action
     * fails; {@code [ABO]} same, usable by locked vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unseenHibernation(String id) {
        BiPredicate<Game, View> directedAtSelfByNonOlder = (game, subject) -> {
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || !action.isDirected()) {
                return false;
            }
            boolean targetsSelf = action.optionalId(Attributes.TARGET_MINION)
                    .map(subject.id()::equals)
                    .orElse(false);
            if (!targetsSelf) {
                return false;
            }
            View actor = action.actingMinion().orElse(null);
            if (actor == null) {
                return false;
            }
            return !isVampire().test(game, actor)
                    || actor.integerValue(Attributes.CAPACITY, 0).value()
                            <= subject.integerValue(Attributes.CAPACITY, 0).value();
        };
        return CardBuilder.create(id)
                .name("Unseen Hibernation")
                .type(REACTION_TYPE)
                .reflex()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(reflexCancelFrenzyAction("abo"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(readyToReactWithBlood(1), directedAtSelfByNonOlder)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> action.failFromEffect()))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), directedAtSelfByNonOlder)));
    }

    /**
     * Builds {@code Voice of Madness} ({@code 102129}): 1 blood; when blocking an ally or younger
     * vampire before block resolution: {@code [dem]} lock reacting vampire & end action;
     * {@code [DEM]} also acting minion burns 1 blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder voiceOfMadness(String id) {
        return CardBuilder.create(id)
                .name("Voice of Madness")
                .type(REACTION_TYPE)
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), actingMinionIsAllyOrYounger())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    eff.subjectId().flatMap(sid -> findView(game, sid))
                                            .ifPresent(s -> s.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> burnBloodOrLife(game, a, 1));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyToReactWithBlood(1), isBlockingMinion(), actingMinionIsAllyOrYounger())));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder reflexCancelFrenzyAction(String discipline) {
        return GameActionDefinitionBuilder.create()
                .reaction()
                .assignable(vampireWith(discipline))
                .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                        (game, subject) -> game.view().currentGameAction()
                                .flatMap(ga -> ga.provider().flatMap(View::optionalCard))
                                .map(Card::isFrenzy)
                                .orElse(false)))
                .evaluate((game, av) -> av.cancelParent());
    }

    private static GameActionDefinitionBuilder burnPermanentDirectedAction(
            String actionId, String actionName, BiPredicate<Game, View> actorFilter, int baseStealth) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .baseStealth(baseStealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                .or(() -> action.optionalId(Attributes.PROVIDER))
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .assignable(actorFilter)
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay() && !provider.isContested() && subject != null);
    }

    private static EntityChoiceArgument youngerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && subj != null && isYoungerVampire(av.game(), v, subj))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument allyOrYoungerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && (isAlly().test(av.game(), v)
                                            || (subj != null && isYoungerVampire(av.game(), v, subj))))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument anyReadyMinionChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static BiPredicate<Game, View> afterSuccessfulAction() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .filter(o -> o == ActionOutcome.SUCCESSFUL)
                .isPresent();
    }

    private static BiPredicate<Game, View> blockingMinionIsAlly() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> isAlly().test(game, b))
                .orElse(false);
    }

    private static BiPredicate<Game, View> blockingMinionIsYoungerVampire() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> isYoungerVampire(game, b, subject))
                .orElse(false);
    }

    private static BiPredicate<Game, View> blockingMinionIsAllyOrYounger() {
        return (game, subject) -> game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> isAlly().test(game, b) || isYoungerVampire(game, b, subject))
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

    private static void failIfAllyOrYoungerBlocking(Game game, ActionView action) {
        View actor = action.actingMinion().orElse(null);
        View blocker = action.blockingMinion().orElse(null);
        if (actor != null && blocker != null
                && (isAlly().test(game, blocker) || isYoungerVampire(game, blocker, actor))) {
            action.failCurrentBlock();
        }
    }

    private static boolean isYoungerVampire(Game game, View candidate, View reference) {
        if (candidate == null || reference == null) {
            return false;
        }
        return isVampire().test(game, candidate)
                && candidate.integerValue(Attributes.CAPACITY, 0).value()
                        < reference.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static boolean isWerewolf(View v) {
        return v.optionalCard()
                .map(c -> "Werewolf".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static boolean isZombie(View v) {
        return v.optionalCard()
                .map(c -> "Zombie".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static boolean isMortal(View v) {
        return v.optionalCard()
                .map(c -> "Mortal".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static boolean hasCorruptionCounters(View v) {
        String raw = v.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        return !raw.isBlank() && !"0".equals(raw.trim());
    }

    private static boolean hasCardType(Card c, String expectedType) {
        String type = c.get(Card.TYPE);
        return type != null && type.toLowerCase().contains(expectedType.toLowerCase());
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

    private static Optional<View> findView(Game game, UUID id) {
        return id != null && game.hasView(id) ? Optional.of(game.getView(id)) : Optional.empty();
    }
}
