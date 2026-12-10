package net.vekn.vtes.cards.crypt;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Reusable {@link ReferendumModifier} factories attached directly to crypt card definitions.
 */
final class CryptReferendumModifiers {

    private CryptReferendumModifiers() {
    }

    static ReferendumModifier flatVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) ? delta : 0;
            }
        };
    }

    static ReferendumModifier flatBallotBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionBallotBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) ? delta : 0;
            }
        };
    }

    static ReferendumModifier callerVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id())
                        && referendum.callingMinionId().filter(minion.id()::equals).isPresent()
                        ? delta
                        : 0;
            }
        };
    }

    static ReferendumModifier politicalActionVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) && referendum.actionId().isPresent() ? delta : 0;
            }
        };
    }

    static ReferendumModifier mergedVoteBonus(int delta, boolean requireUncontestedTitle) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || !minion.optionalBoolean(Attributes.MERGED, false)) {
                    return 0;
                }
                if (requireUncontestedTitle && minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                    return 0;
                }
                return delta;
            }
        };
    }

    static ReferendumModifier legbaForbidOtherMinistries() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVoting(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && CardRequirements.hasClan("Ministry").test(game, minion)
                        && !referendum.callingPlayerId()
                                .equals(minion.optionalId(Attributes.CONTROLLER).orElse(null));
            }
        };
    }

    static ReferendumModifier samiraForbidAgainstPrince() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVotingAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return false;
                }
                return referendum.callingMinionId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(caller -> CardRequirements.isVampire().test(game, caller)
                                && !caller.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && caller.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                        .isPresent();
            }
        };
    }

    static ReferendumModifier khaytallForbidCorruptedAgainst() {
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVotingAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && CardRequirements.isVampire().test(game, minion)
                        && StandardGameActions.totalCorruptionCounters(minion) > 0;
            }
        };
    }

    static ReferendumModifier carterCallerPrimogenVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || referendum.callingMinionId().filter(minion.id()::equals).isEmpty()) {
                    return 0;
                }
                UUID ctrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
                if (ctrlId == null) {
                    return 0;
                }
                return (int) game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> !v.id().equals(minion.id()))
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN)
                        .count();
            }
        };
    }

    static ReferendumModifier anastaszOtherJusticarPenalty() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        || minion.enumValue(Attributes.TITLE, Title.class, null).value() != Title.JUSTICAR) {
                    return 0;
                }
                boolean otherJusticarReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(minion.id())
                                && CardRequirements.isVampire().test(game, v)
                                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.JUSTICAR);
                return otherJusticarReady ? -1 : 0;
            }
        };
    }

    static ReferendumModifier maldavisAdvPrimogenCallerBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().filter(source.id()::equals).isPresent()
                        && !minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && minion.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN
                        ? 1
                        : 0;
            }
        };
    }

    static ReferendumModifier karshAdvVoteBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return 0;
                }
                int bonus = 0;
                if (referendum.isBloodHunt()) {
                    bonus += 3;
                }
                if (minion.optionalBoolean(Attributes.MERGED, false)) {
                    bonus += 3;
                }
                return bonus;
            }
        };
    }

    static ReferendumModifier azizStatusCounterVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())) {
                    return 0;
                }
                return minion.optionalInteger(VampireWave11BFactories.AZIZ_STATUS_COUNTERS, 0);
            }
        };
    }

    static ReferendumModifier janPieterzoonAdvMergedGehennaVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || !minion.optionalBoolean(Attributes.MERGED, false)) {
                    return 0;
                }
                Sect sect = minion.enumValue(Attributes.SECT, Sect.class, null).value();
                if ((sect == Sect.INDEPENDENT || sect == Sect.ANARCH)
                        && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalCard().map(Card::isGehenna).orElse(false))) {
                    return 3;
                }
                return 0;
            }
        };
    }

    static ReferendumModifier ayoIgoliControllerTitledVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                UUID ctrlId = minion.controllerId();
                return (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v))
                        .filter(v -> CardRequirements.isTitled().test(game, v))
                        .count();
            }
        };
    }

    static ReferendumModifier fabriziaNoCamarillaPreyPenalty() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(minion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return 0;
                }
                boolean preyHasCamarilla = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(Sect.CAMARILLA).test(game, v));
                return preyHasCamarilla ? 0 : -2;
            }
        };
    }

    static ReferendumModifier mollyPreyNonCamarillaBonus() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id()) || minion.controllerId() == null) {
                    return 0;
                }
                PlayerView ctrl = game.view().player(minion.controllerId());
                UUID preyId = ctrl != null ? ctrl.preyId() : null;
                if (preyId == null) {
                    return 0;
                }
                boolean preyHasNonCamarilla = game.views().anyMatch(v ->
                        (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                && !v.isContested()
                                && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && v.enumValue(Attributes.SECT, Sect.class, null).value() != Sect.CAMARILLA);
                return preyHasNonCamarilla ? 1 : 0;
            }
        };
    }

    static ReferendumModifier geraldWindhamUntitledVotes() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!source.id().equals(minion.id())
                        || minion.controllerId() == null
                        || CardRequirements.isTitled().test(game, minion)) {
                    return 0;
                }
                UUID ctrlId = minion.controllerId();
                return (int) game.views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .filter(v -> CardRequirements.isVampire().test(game, v)
                                && CardRequirements.isTitled().test(game, v))
                        .count();
            }
        };
    }

    static ReferendumModifier callerVampiresMustBurnBloodToVoteAgainst() {
        return new ReferendumModifier() {
            @Override
            public boolean requiresBloodToVoteAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                return referendum.callingMinionId().map(source.id()::equals).orElse(false)
                        && CardRequirements.isVampire().test(game, minion);
            }
        };
    }
}
