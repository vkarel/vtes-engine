package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Referendum voting, Edge-burn, and resolution special-text rules delegated from {@link VampireSpecialRules}.
 */
final class VampireReferendumRules {

    private VampireReferendumRules() {
    }

    // =========================================================================
    // Referendum Hooks (ReferendumView)
    // =========================================================================

    /**
     * Tests whether {@code minion} is forbidden from casting votes or ballots in {@code referendum}
     * by a vampire special rule.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots
     */
    static boolean isMinionForbiddenFromVoting(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null) {
            return false;
        }
        // Legba (200828): Ministries controlled by other Methuselahs cannot cast votes or ballots in referendums called by Legba
        Optional<View> callerMinion = referendum.callingMinionId().filter(game::hasView).map(game::getView);
        return callerMinion.isPresent()
                && !callerMinion.get().isContested()
                && "200828".equals(callerMinion.get().optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.hasClan("Ministry").test(game, minion)
                && !referendum.callingPlayerId().equals(minion.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    /**
     * Tests whether {@code minion} is forbidden by a vampire special rule from casting votes or
     * ballots <em>against</em> {@code referendum} ({@code Samira} {@code 201815} vs Prince,
     * {@code Khay'tall, Snake of Eden} {@code 200780} vs vampires with corruption counters).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot cast votes or ballots against {@code referendum}
     */
    static boolean isMinionForbiddenFromVotingAgainst(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null || minion.isContested()) {
            return false;
        }
        Optional<View> callerOpt = referendum.callingMinionId().filter(game::hasView).map(game::getView);
        if (callerOpt.isEmpty()) {
            return false;
        }
        View caller = callerOpt.get();
        // Samira (201815): cannot cast votes or ballots against referendums called by a Prince
        if ("201815".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, caller)
                && !caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && caller.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE) {
            return true;
        }
        // Khay'tall, Snake of Eden (200780): vampires with any corruption counters cannot cast votes or ballots against referendums called by Khay'tall
        return !caller.isContested()
                && "200780".equals(caller.optionalString(Attributes.CARD_ID).orElse(null))
                && CardRequirements.isVampire().test(game, minion)
                && StandardGameActions.totalCorruptionCounters(minion) > 0;
    }

    /**
     * Computes bonus Priscus sub-referendum ballots granted to {@code minion} by vampire special
     * rules ({@code Gratiano} {@code 200534}: {@code +1} ballot).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate Priscus minion view
     * @return bonus ballot count
     */
    static int minionReferendumBallotBonus(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null || minion.isContested()) {
            return 0;
        }
        // Gratiano (200534): +1 ballot
        if ("200534".equals(minion.optionalString(Attributes.CARD_ID).orElse(null))) {
            return 1;
        }
        return 0;
    }

    /**
     * Computes bonus votes granted to {@code minion} in {@code referendum} by vampire special rules.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @return bonus vote count
     */
    static int minionReferendumVoteBonus(Game game, ReferendumView referendum, View minion) {
        if (game == null || referendum == null || minion == null || minion.isContested()) {
            return 0;
        }
        int bonus = 0;
        String cardId = minion.optionalString(Attributes.CARD_ID).orElse(null);
        boolean isCaller = referendum.callingMinionId().map(minion.id()::equals).orElse(false);
        // Imanna (200630): +1 vote in referendums she calls
        if ("200630".equals(cardId) && isCaller) {
            bonus += 1;
        }
        // Eze, The Demon Prince (200448): +1 additional vote
        if ("200448".equals(cardId)) {
            bonus += 1;
        }
        // Genevieve (200501): +1 additional vote during each political action
        if ("200501".equals(cardId) && referendum.actionId().isPresent()) {
            bonus += 1;
        }
        // Carter (201793): +1 vote per other ready controlled Primogen in referendums he calls
        if ("201793".equals(cardId) && isCaller) {
            UUID ctrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
            if (ctrlId != null) {
                bonus += (int) game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.id().equals(minion.id()))
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN)
                        .count();
            }
        }
        // Anastasz di Zagreb (200078): -1 vote from Justicar title if any other Justicar is ready
        if ("200078".equals(cardId)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR) {
            boolean otherJusticarReady = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && !v.id().equals(minion.id())
                            && CardRequirements.isVampire().test(game, v)
                            && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                            && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR);
            if (otherJusticarReady) {
                bonus -= 1;
            }
        }
        // Maldavis (ADV) (200904): Primogen get +1 vote in referendums called by Maldavis
        if (!minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                && referendum.callingMinionId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(caller -> !caller.isContested()
                                && "200904".equals(caller.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            bonus += 1;
        }
        // Karsh (ADV) (200758): +3 votes in blood hunt referendums; [MERGED] Imperator (3 votes)
        if ("200758".equals(cardId)) {
            if (referendum.isBloodHunt()) {
                bonus += 3;
            }
            if (minion.optionalBoolean(Attributes.MERGED, false)) {
                bonus += 3;
            }
        }
        // Mithras (201001): +2 votes
        if ("201001".equals(cardId)) {
            bonus += 2;
        }
        // Aziz, Dammar of Istanbul (200155): +1 vote for each status counter on him
        if ("200155".equals(cardId)) {
            bonus += minion.optionalInteger(VampireWave11BFactories.AZIZ_STATUS_COUNTERS, 0);
        }
        // Jan Pieterzoon (ADV) (200670): [MERGED] while Independent or Anarch and any Gehenna cards are in play, +3 votes
        if ("200670".equals(cardId) && minion.optionalBoolean(Attributes.MERGED, false)) {
            Sect sect = minion.enumValue(Attributes.SECT, Sect.class, null).value();
            if ((sect == Sect.INDEPENDENT || sect == Sect.ANARCH)
                    && game.views().anyMatch(v -> v.isInPlay()
                            && !v.isContested()
                            && v.optionalCard().map(Card::isGehenna).orElse(false))) {
                bonus += 3;
            }
        }
        // Kemintiri (ADV) (200770): [MERGED] 3 votes (titled)
        if ("200770".equals(cardId) && minion.optionalBoolean(Attributes.MERGED, false)) {
            bonus += 3;
        }
        // Al-Ashrad, Amr of Alamut (ADV) (200036): [MERGED] Banu Haqim Inner Circle (4 votes)
        if ("200036".equals(cardId)
                && minion.optionalBoolean(Attributes.MERGED, false)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            bonus += Title.INNER_CIRCLE.votes();
        }
        // Sascha Vykos (ADV) (201245): [MERGED] Sabbat Cardinal (3 votes vs printed Archbishop 2 -> +1 vote)
        if ("201245".equals(cardId)
                && minion.optionalBoolean(Attributes.MERGED, false)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            bonus += 1;
        }
        // Tegyrius, Vizier (ADV) (201353): [MERGED] Banu Haqim Justicar (3 votes)
        if ("201353".equals(cardId)
                && minion.optionalBoolean(Attributes.MERGED, false)
                && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            bonus += Title.JUSTICAR.votes();
        }
        // Ayo Igoli (200153): +1 additional vote for each ready titled vampire controlled by Ayo's controller
        if ("200153".equals(cardId) && minion.controllerId() != null) {
            UUID ctrlId = minion.controllerId();
            bonus += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> CardRequirements.isVampire().test(game, v))
                    .filter(v -> CardRequirements.isTitled().test(game, v))
                    .count();
        }
        // Fabrizia Contreraz (200452): -2 votes while controller's prey controls no ready Camarilla vampires
        if ("200452".equals(cardId) && minion.controllerId() != null) {
            PlayerView ctrl = game.view().player(minion.controllerId());
            UUID preyId = ctrl != null ? ctrl.preyId() : null;
            if (preyId != null) {
                boolean preyHasCamarilla = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                if (!preyHasCamarilla) {
                    bonus -= 2;
                }
            }
        }
        // Molly MacDonald (201704): +1 vote if your prey controls a non-Camarilla vampire
        if ("201704".equals(cardId) && minion.controllerId() != null) {
            PlayerView ctrl = game.view().player(minion.controllerId());
            UUID preyId = ctrl != null ? ctrl.preyId() : null;
            if (preyId != null && game.views().anyMatch(v ->
                    (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                            && !v.isContested()
                            && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && CardRequirements.isVampire().test(game, v)
                            && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA)) {
                bonus += 1;
            }
        }
        // Gerald Windham (200508): while untitled, +1 vote for each ready titled vampire controlled by other Methuselahs
        if ("200508".equals(cardId)
                && minion.controllerId() != null
                && !CardRequirements.isTitled().test(game, minion)) {
            UUID ctrlId = minion.controllerId();
            bonus += (int) game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                    .filter(v -> CardRequirements.isVampire().test(game, v)
                            && CardRequirements.isTitled().test(game, v))
                    .count();
        }
        return bonus;
    }

    /**
     * Fires vampire reactions when any Methuselah burns The Edge for a vote during a referendum.
     *
     * @param game            current game instance
     * @param referendum      active referendum view
     * @param burningPlayerId Methuselah who burned The Edge
     */
    static void onEdgeBurnedForVote(Game game, ReferendumView referendum, UUID burningPlayerId) {
        if (game == null) {
            return;
        }
        // Melissa Barton (200973): gains 1 blood whenever any Methuselah burns The Edge for a vote (even in torpor)
        game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> "200973".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(melissa -> StandardGameActions.gainBloodCapped(melissa, 1));
    }

    /**
     * Returns the ready, uncontested entity UUID of {@code Astrid Thomas} ({@code 200148}) if she
     * is in play and eligible to align Tremere votes at referendum tally.
     *
     * @param game current game instance
     * @return optional UUID of Astrid Thomas
     */
    static Optional<UUID> findActiveAstridThomas(Game game) {
        if (game == null) {
            return Optional.empty();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200148".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(View::id)
                .findFirst();
    }

    /**
     * Computes Methuselah-level bonus votes granted to {@code playerId} in {@code referendum} by
     * vampire special rules (e.g., {@code Ilyana Ravidovich}'s {@code +2} votes for her controller
     * in any Blood Hunt referendum called on her).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param playerId   Methuselah UUID
     * @return bonus vote count
     */
    static int playerReferendumVoteBonus(Game game, ReferendumView referendum, UUID playerId) {
        if (game == null || referendum == null || playerId == null) {
            return 0;
        }
        boolean isBloodHunt = referendum.isBloodHunt()
                || StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(referendum.definition().id());
        // Ilyana Ravidovich (200629) & Lithrac (200843): controller gets +2 votes in any referendum to call a blood hunt on them
        if (isBloodHunt
                && referendum.targetMinion()
                        .filter(t -> !t.isContested())
                        .filter(t -> {
                            String tid = t.optionalString(Attributes.CARD_ID).orElse(null);
                            return "200629".equals(tid) || "200843".equals(tid);
                        })
                        .filter(t -> playerId.equals(t.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .isPresent()) {
            return 2;
        }
        return 0;
    }

    /**
     * Computes bonus votes in favor added to {@code referendum} by vampire special text (e.g.,
     * {@code Styles Margs}'s {@code +2} votes in favor on a Blood Hunt called on him).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @return non-negative extra votes in favor
     */
    static int referendumExtraVotesFor(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return 0;
        }
        boolean isBloodHunt = referendum.isBloodHunt()
                || StandardGameActions.BLOOD_HUNT_REFERENDUM.equals(referendum.definition().id());
        if (isBloodHunt
                && referendum.targetMinion()
                        .filter(t -> !t.isContested())
                        .filter(t -> "201321".equals(t.optionalString(Attributes.CARD_ID).orElse(null)))
                        .isPresent()) {
            return 2;
        }
        return 0;
    }

    /**
     * Computes bonus votes against added to {@code referendum} by vampire special text (e.g.,
     * {@code Enzo Giovanni (ADV)} ({@code 200426}) burning 1 blood for {@code +4} votes against).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @return non-negative extra votes against
     */
    static int referendumExtraVotesAgainst(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return 0;
        }
        return Math.max(0, referendum.optionalInteger(VampireWave11CFactories.ENZO_ADV_AGAINST_VOTES, 0));
    }

    /**
     * Captures ready uncontested {@code Donald Cargill} ({@code 200365}) entities whose controller's
     * predator called {@code referendum}, prior to referendum effects resolving (so Donald still
     * burns 1 blood even if the predator is ousted by the referendum).
     *
     * @param game       current game instance
     * @param referendum resolving referendum view
     * @return list of matching Donald Cargill entity UUIDs
     */
    static List<UUID> findDonaldsForPredatorReferendum(Game game, ReferendumView referendum) {
        if (game == null || referendum == null) {
            return List.of();
        }
        UUID callerId = referendum.callingPlayerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "200365".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> {
                    UUID ctrlId = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    if (ctrlId == null) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(ctrlId);
                    return ctrl != null && !ctrl.isOusted()
                            && ctrl.predator() != null
                            && callerId.equals(ctrl.predator().id());
                })
                .map(View::id)
                .toList();
    }

    /**
     * Fires vampire triggers after a referendum is tallied and its effects have resolved
     * ({@code Carlak} blood gain per Methuselah casting 0 FOR and &gt;= 1 AGAINST, and
     * {@code Donald Cargill} burning 1 blood when a predator's referendum passes).
     *
     * @param game       current game instance
     * @param referendum resolved referendum view
     * @param outcome    resolved referendum outcome
     * @param wasTallied {@code true} if votes were tallied (not auto-passed or forced-failed)
     * @param donaldIds  pre-captured Donald Cargill UUIDs from {@link #findDonaldsForPredatorReferendum}
     */
    static void onReferendumResolved(
            Game game,
            ReferendumView referendum,
            ReferendumOutcome outcome,
            boolean wasTallied,
            List<UUID> donaldIds) {
        if (game == null || referendum == null) {
            return;
        }
        // Carlak (200244): gains 1 blood for each Methuselah casting 0 votes FOR and >= 1 vote AGAINST
        if (wasTallied && game.view().players() != null) {
            int opposingVoters = 0;
            for (PlayerView pv : game.view().players()) {
                int votesFor = referendum.votesCastByPlayer(pv.id(), VoteSide.FOR);
                int votesAgainst = referendum.votesCastByPlayer(pv.id(), VoteSide.AGAINST);
                if (votesFor == 0 && votesAgainst >= 1) {
                    opposingVoters++;
                }
            }
            if (opposingVoters > 0) {
                int gain = opposingVoters;
                game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> "200244".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        .toList()
                        .forEach(carlak -> StandardGameActions.gainBloodCapped(carlak, gain));
            }
        }
        // Donald Cargill (200365): burns 1 blood after a referendum called by your predator passes
        if (outcome == ReferendumOutcome.PASSED && donaldIds != null) {
            for (UUID donaldId : donaldIds) {
                if (!game.hasView(donaldId)) {
                    continue;
                }
                View donald = game.getView(donaldId);
                if (donald.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !donald.isContested()
                        && donald.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(donald, 1);
                }
            }
        }
        // Antonio Delgado (200117) & Armin Brenner (200138): passed political action triggers
        if (outcome == ReferendumOutcome.PASSED) {
            referendum.callingMinionId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .ifPresent(caller -> {
                        String cid = caller.optionalString(Attributes.CARD_ID).orElse(null);
                        if ("200117".equals(cid)) {
                            caller.set(VampireWave11AFactories.ANTONIO_DISCARD_UNLOCK_READY, true);
                        } else if ("200138".equals(cid)) {
                            // Armin Brenner (200138): controller gains 1 pool after a referendum called by Armin passes
                            caller.optionalId(Attributes.CONTROLLER)
                                    .map(game.view()::player)
                                    .filter(p -> !p.isOusted())
                                    .ifPresent(p -> p.set(Attributes.POOL, p.pool() + 1));
                        }
                    });
        }
        // Alvaro, The Scion of Angelica (200063): after political action resolves, if abstained (even in torpor), may gain 2 blood
        game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> "200063".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> referendum.votesCastByMinion(v.id()) == 0
                        && referendum.ballotsCastByMinion(v.id()) == 0)
                .toList()
                .forEach(alvaro -> alvaro.set(VampireWave11AFactories.ALVARO_ABSTAIN_READY, true));
        // Hartmut Stover (200575) & Aren, Priest of Eshu (200130): opposing voters burn 1 blood when tallied
        if (wasTallied) {
            boolean calledByPunisher = referendum.callingMinionId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(v -> !v.isContested()
                            && ("200575".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    || "200130".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))
                    .isPresent();
            if (calledByPunisher) {
                referendum.castVotes().stream()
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
            }
        }
        // Enzo Giovanni (ADV) (200426) [MERGED]: if a referendum fails, controller's prey burns 1 pool
        if (outcome == ReferendumOutcome.FAILED) {
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                    .filter(v -> !v.isContested())
                    .filter(v -> "200426".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .filter(v -> v.optionalBoolean(Attributes.MERGED, false))
                    .toList()
                    .forEach(enzo -> {
                        PlayerView ctrl = game.view().player(enzo.controllerId());
                        PlayerView prey = ctrl != null ? ctrl.prey() : null;
                        if (prey != null && !prey.isOusted() && !prey.id().equals(ctrl.id())) {
                            StandardGameActions.payPool(game, prey, 1);
                        }
                    });
        }
    }

    /**
     * Applies vampire triggers when a referendum is cancelled or fails.
     *
     * @param game       current game instance
     * @param referendum resolved/cancelled referendum view
     */
    static void onReferendumFailedOrCancelled(Game game, ReferendumView referendum) {
        if (game == null || referendum == null || referendum.actionId().isEmpty()) {
            return;
        }
        // Cedrick Calhoun (201626): goes to torpor if referendum of a political action he called fails/is cancelled
        referendum.callingMinionId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> "201626".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .ifPresent(cedrick -> game.queue().push(Events.changeMinionRegion(
                        cedrick.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)));
    }
}
