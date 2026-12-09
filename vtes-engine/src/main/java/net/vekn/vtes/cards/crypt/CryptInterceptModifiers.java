package net.vekn.vtes.cards.crypt;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.VampireWave10AFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

/**
 * Reusable {@link ActionModifier} factories for actor-side intercept deltas, blocker-side
 * intercept deltas, target-side intercept auras, and hard intercept caps attached directly to
 * crypt card definitions.
 */
final class CryptInterceptModifiers {

    private CryptInterceptModifiers() {
    }

    // =========================================================================
    // Actor-Side Intercept Deltas (modifying blockers attempting to block source)
    // =========================================================================

    static ActionModifier blockerClanInterceptDelta(String clan, int delta, boolean requireDifferentMinion) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(actor.id())) {
                    return 0;
                }
                if (requireDifferentMinion && actor.id().equals(blocker.id())) {
                    return 0;
                }
                return CardRequirements.hasClan(clan).test(game, blocker) ? delta : 0;
            }
        };
    }

    static ActionModifier rutorTzimisceInterceptPenalty() {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(actor.id()) && "Tzimisce".equals(blocker.get(Card.CLAN)) ? -1 : 0;
            }
        };
    }

    static ActionModifier youngerSectBlockerInterceptDelta(Sect sect, int delta) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, blocker)
                        && CardRequirements.hasSect(sect).test(game, blocker)
                        && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value()
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier alliesOrYoungerBlockersInterceptDelta(int delta) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(actor.id())) {
                    return 0;
                }
                boolean matches = CardRequirements.isAlly().test(game, blocker)
                        || (CardRequirements.isVampire().test(game, blocker)
                                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                        < actor.integerValue(Attributes.CAPACITY, 0).value());
                return matches ? delta : 0;
            }
        };
    }

    static ActionModifier titledBlockersInterceptDelta(int delta) {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, blocker)
                        && CardRequirements.isTitled().test(game, blocker)
                        ? delta
                        : 0;
            }
        };
    }

    // =========================================================================
    // Blocker-Side & Target-Side Intercept Deltas
    // =========================================================================

    static ActionModifier macAlisterOtherTremereAura() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return action.isDirected()
                        && !source.id().equals(blocker.id())
                        && CardRequirements.hasClan("Tremere").test(game, blocker)
                        && action.targetMinion().filter(t -> t.id().equals(source.id())).isPresent()
                        ? 1
                        : 0;
            }
        };
    }

    static ActionModifier interceptOnDirected(int delta, boolean requireMerged) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                if (requireMerged && !blocker.optionalBoolean(Attributes.MERGED, false)) {
                    return 0;
                }
                return delta;
            }
        };
    }

    static ActionModifier interceptOnActionKind(ActionKind kind, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && action.definition().actionKind() == kind ? delta : 0;
            }
        };
    }

    static ActionModifier interceptOnNonActionKind(ActionKind excludedKind, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && action.definition().actionKind() != excludedKind
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier mergedFlatIntercept(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && blocker.optionalBoolean(Attributes.MERGED, false)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier interceptVsTitledVampire(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.isTitled().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier azucenaLasombraCapacityIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || !CardRequirements.hasClan("Lasombra").test(game, actor)) {
                    return 0;
                }
                int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                int blockerCap = blocker.integerValue(Attributes.CAPACITY, 0).value();
                if (actorCap < blockerCap) {
                    return 1;
                }
                return actorCap > blockerCap ? -1 : 0;
            }
        };
    }

    static ActionModifier interceptDirectedAtControlledCardOrMinion(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean directedAtControlled = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .isPresent()
                        || action.targetCard()
                                .filter(t -> ctrlId.equals(t.controllerId()))
                                .isPresent();
                return directedAtControlled ? delta : 0;
            }
        };
    }

    static ActionModifier interceptDirectedAtControlledClan(String clan, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean matches = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .filter(t -> CardRequirements.hasClan(clan).test(game, t))
                        .isPresent();
                return matches ? delta : 0;
            }
        };
    }

    static ActionModifier interceptDirectedAtOtherControlledMinion(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || !action.isDirected()) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                boolean matches = action.targetMinion()
                        .filter(t -> !t.id().equals(blocker.id()) && ctrlId.equals(t.controllerId()))
                        .isPresent();
                return matches ? delta : 0;
            }
        };
    }

    static ActionModifier interceptVsClan(int delta, boolean requireVampire, boolean requireOther, String... clans) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id()) || actor == null) {
                    return 0;
                }
                if (requireOther && actor.id().equals(blocker.id())) {
                    return 0;
                }
                if (requireVampire && !CardRequirements.isVampire().test(game, actor)) {
                    return 0;
                }
                return CardRequirements.hasAnyClan(clans).test(game, actor) ? delta : 0;
            }
        };
    }

    static ActionModifier interceptVsSect(Sect sect, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasSect(sect).test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier interceptVsNonIndependentNonAnarch(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && !CardRequirements.hasSect(Sect.INDEPENDENT).test(game, actor)
                        && !CardRequirements.hasSect(Sect.ANARCH).test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier interceptVsInfernal(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isInfernal().test(game, actor)
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier interceptVsOlderVampire(int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > blocker.integerValue(Attributes.CAPACITY, 0).value()
                        ? delta
                        : 0;
            }
        };
    }

    static ActionModifier christopherMarkedMinionIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && blocker.optionalId(VampireWave10AFactories.CHRISTOPHER_MARKED_MINION)
                                .map(actor.id()::equals)
                                .orElse(false)
                        ? 2
                        : 0;
            }
        };
    }

    static ActionModifier enzoPoliticalNonHighTitleIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || action.definition().actionKind() != ActionKind.POLITICAL) {
                    return 0;
                }
                Title actorTitle = (actor != null && !actor.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        ? actor.enumValue(Attributes.TITLE, Title.class, null).value()
                        : null;
                boolean excludedTitle = actorTitle == Title.PRINCE
                        || actorTitle == Title.JUSTICAR
                        || actorTitle == Title.INNER_CIRCLE;
                return excludedTitle ? 0 : 1;
            }
        };
    }

    static ActionModifier unreTrapCounterIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        ? blocker.optionalInteger(VampireWave12CFactories.UNRE_TRAP_COUNTERS, 0)
                        : 0;
            }
        };
    }

    static ActionModifier matteusActionInterceptBonus() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        ? action.optionalInteger(VampireWave12EFactories.MATTEUS_INTERCEPT_BONUS, 0)
                        : 0;
            }
        };
    }

    static ActionModifier celesteLamontagneGehennaIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                if (!source.id().equals(blocker.id())
                        || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || !CardRequirements.hasSect(Sect.CAMARILLA).test(game, actor)
                        || actor.controllerId() == null) {
                    return 0;
                }
                UUID actorCtrl = actor.controllerId();
                boolean controlsGehenna = game.views().anyMatch(v -> v.isInPlay()
                        && actorCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalCard().map(Card::isGehenna).orElse(false));
                return controlsGehenna ? 1 : 0;
            }
        };
    }

    static ActionModifier maxInterceptCap(int cap) {
        return new ActionModifier() {
            @Override
            public int clampBlockerIntercept(
                    Game game, ActionView action, View source, View blocker, int totalIntercept) {
                return source.id().equals(blocker.id()) ? Math.min(cap, totalIntercept) : totalIntercept;
            }
        };
    }
}
