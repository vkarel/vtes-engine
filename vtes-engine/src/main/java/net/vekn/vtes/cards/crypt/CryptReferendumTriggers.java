package net.vekn.vtes.cards.crypt;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave11AFactories;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;

/**
 * Card-specific {@link net.vekn.vtes.triggers.TriggerType#EDGE_BURNED_FOR_VOTE},
 * {@link net.vekn.vtes.triggers.TriggerType#REFERENDUM_PRE_RESOLVE}, and
 * {@link net.vekn.vtes.triggers.TriggerType#REFERENDUM_RESOLVED} trigger factories attached
 * directly to crypt card definitions.
 */
final class CryptReferendumTriggers {

    private static final String DONALD_PREDATOR_REF = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("donaldPredatorRef");

    private CryptReferendumTriggers() {
    }

    private static ReferendumView resolveReferendum(Game game, TriggerContext context) {
        UUID refId = context.subjectId();
        if (refId == null || !game.hasView(refId)) {
            return null;
        }
        return game.getView(refId) instanceof ReferendumView ref ? ref : null;
    }

    static TriggerDefinitionBuilder melissaBartonEdgeBurnTrigger() {
        return TriggerDefinitionBuilder.create("200973:edge_burn_gain_blood")
                .name("Melissa Barton: Gain 1 Blood When Any Methuselah Burns The Edge for a Vote")
                .onEdgeBurnedForVote()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(melissa -> StandardGameActions.gainBloodCapped(melissa, 1)));
    }

    static TriggerDefinitionBuilder carlakReferendumBloodTrigger() {
        return TriggerDefinitionBuilder.create("200244:referendum_against_blood")
                .name("Carlak: Gain 1 Blood per Methuselah Casting Only Votes Against")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(carlak -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref == null || !context.wasTallied() || game.view().players() == null) {
                                return;
                            }
                            int opposingVoters = 0;
                            for (PlayerView pv : game.view().players()) {
                                int votesFor = ref.votesCastByPlayer(pv.id(), VoteSide.FOR);
                                int votesAgainst = ref.votesCastByPlayer(pv.id(), VoteSide.AGAINST);
                                if (votesFor == 0 && votesAgainst >= 1) {
                                    opposingVoters++;
                                }
                            }
                            if (opposingVoters > 0) {
                                StandardGameActions.gainBloodCapped(carlak, opposingVoters);
                            }
                        }));
    }

    static TriggerDefinitionBuilder donaldCargillPreResolveTrigger() {
        return TriggerDefinitionBuilder.create("200365:predator_referendum_pre_resolve")
                .name("Donald Cargill: Track Passing Predator Referendum Before Resolution")
                .onReferendumPreResolve()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(donald -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref == null || context.referendumOutcome().orElse(null) != ReferendumOutcome.PASSED) {
                                return;
                            }
                            UUID ctrlId = donald.optionalId(Attributes.CONTROLLER).orElse(null);
                            PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                            if (ctrl != null && !ctrl.isOusted()
                                    && ctrl.predator() != null
                                    && ref.callingPlayerId().equals(ctrl.predator().id())) {
                                donald.set(DONALD_PREDATOR_REF, ref.id());
                            }
                        }));
    }

    static TriggerDefinitionBuilder donaldCargillPostResolveTrigger() {
        return TriggerDefinitionBuilder.create("200365:predator_referendum_burn_blood")
                .name("Donald Cargill: Burn 1 Blood After Predator's Referendum Passes")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(donald -> {
                            UUID recorded = donald.optionalId(DONALD_PREDATOR_REF).orElse(null);
                            donald.set(DONALD_PREDATOR_REF, (UUID) null);
                            if (recorded != null
                                    && recorded.equals(context.subjectId())
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && donald.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(donald, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder antonioDelgadoPassedTrigger() {
        return TriggerDefinitionBuilder.create("200117:passed_referendum_unlock")
                .name("Antonio Delgado: Arm Discard-Phase Unlock After Calling Passing Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(antonio -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref != null
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && ref.callingMinionId().filter(antonio.id()::equals).isPresent()) {
                                antonio.set(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder arminBrennerPassedPoolTrigger() {
        return TriggerDefinitionBuilder.create("200138:passed_referendum_gain_pool")
                .name("Armin Brenner: Controller Gains 1 Pool After Calling Passing Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(armin -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref != null
                                    && context.referendumOutcome().orElse(null) == ReferendumOutcome.PASSED
                                    && ref.callingMinionId().filter(armin.id()::equals).isPresent()) {
                                armin.optionalId(Attributes.CONTROLLER)
                                        .map(game.view()::player)
                                        .filter(p -> !p.isOusted())
                                        .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                            }
                        }));
    }

    static TriggerDefinitionBuilder alvaroAbstainTrigger() {
        return TriggerDefinitionBuilder.create("200063:referendum_abstain_blood")
                .name("Alvaro: Arm +2 Blood When Abstaining from Referendum")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(alvaro -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            ReferendumOutcome outcome = context.referendumOutcome().orElse(null);
                            if (ref != null
                                    && outcome != ReferendumOutcome.CANCELLED
                                    && ref.votesCastByMinion(alvaro.id()) == 0
                                    && ref.ballotsCastByMinion(alvaro.id()) == 0) {
                                alvaro.set(VampireWave11AFactories.ALVARO_ABSTAIN_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder punishOpposingVotersTrigger(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":punish_against_voters")
                .name(cardName + ": Vampires Voting Against Called Referendum Burn 1 Blood")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(caller -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref == null || !context.wasTallied()
                                    || ref.callingMinionId().filter(caller.id()::equals).isEmpty()) {
                                return;
                            }
                            ref.castVotes().stream()
                                    .filter(cv -> cv.side() == VoteSide.AGAINST && cv.sourceId() != null)
                                    .map(ReferendumView.CastVote::sourceId)
                                    .distinct()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && CardRequirements.isVampire().test(game, v))
                                    .forEach(voter -> {
                                        if (voter.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(voter, 1);
                                        }
                                    });
                        }));
    }

    static TriggerDefinitionBuilder enzoAdvFailedReferendumPreyBurnTrigger() {
        return TriggerDefinitionBuilder.create("200426:merged_failed_ref_prey_burn")
                .name("Enzo Giovanni (ADV) [MERGED]: Prey Burns 1 Pool When Referendum Fails")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && v.optionalBoolean(Attributes.MERGED, false))
                        .ifPresent(enzo -> {
                            if (context.referendumOutcome().orElse(null) != ReferendumOutcome.FAILED) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(enzo.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey != null && !prey.isOusted() && !prey.id().equals(ctrl.id())) {
                                StandardGameActions.payPool(game, prey, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder cedrickCalhounFailedOrCancelledTrigger() {
        return TriggerDefinitionBuilder.create("201626:failed_or_cancelled_ref_torpor")
                .name("Cedrick Calhoun: Go to Torpor If Called Political Referendum Fails or Is Cancelled")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(cedrick -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            ReferendumOutcome outcome = context.referendumOutcome().orElse(null);
                            if (ref != null
                                    && ref.actionId().isPresent()
                                    && (outcome == ReferendumOutcome.FAILED || outcome == ReferendumOutcome.CANCELLED)
                                    && ref.callingMinionId().filter(cedrick.id()::equals).isPresent()) {
                                game.queue().push(Events.changeMinionRegion(
                                        cedrick.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        }));
    }
}
