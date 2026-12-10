package net.vekn.vtes.cards.crypt;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10GFactories;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Reusable {@link ActionModifier} factories for announcement validation, lock skipping,
 * announcement failure, blocking restrictions, and block-attempt blood costs attached directly
 * to crypt card definitions.
 */
final class CryptActionModifiers {

    private static final Set<String> JOHANN_FORBIDDEN_CARDS = Set.of("100610", "101023", "102198");

    private CryptActionModifiers() {
    }

    // =========================================================================
    // Phase 1: Announcement Validation, Lock Skipping & Announcement Failure
    // =========================================================================

    static ActionModifier cannotPerformActions(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) ? Optional.of(message) : Optional.empty();
            }
        };
    }

    static ActionModifier cannotPerformActionDefinition(String actionDefId, String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && actionDefId.equals(action.definition().id())
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

    static ActionModifier cannotPerformActionKind(ActionKind kind, String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id()) && action.actionKind() == kind
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

    static ActionModifier pariahNoUndirectedExceptHunt() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && !action.isDirected()
                        && !StandardGameActions.HUNT.equals(action.definition().id())
                        ? Optional.of("Pariah cannot take undirected actions other than hunting")
                        : Optional.empty();
            }
        };
    }

    static ActionModifier marcianaBleedExtraBloodCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && action.actionKind() == ActionKind.BLEED
                        && actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                        ? Optional.of("Bleed actions cost Marciana Giovanni 1 additional blood")
                        : Optional.empty();
            }
        };
    }

    static ActionModifier blackAnnisNonHuntExtraBloodCheck() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && !StandardGameActions.HUNT.equals(action.definition().id())
                        && !"200200:enter_combat".equals(action.definition().id())
                        && actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                        ? Optional.of("Non-hunt actions cost Black Annis 1 additional blood")
                        : Optional.empty();
            }
        };
    }

    static ActionModifier johannForbiddenCards() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return action.targetMinion()
                        .filter(t -> t.id().equals(source.id()))
                        .isPresent()
                        && action.optionalCardId()
                                .map(JOHANN_FORBIDDEN_CARDS::contains)
                                .orElse(false)
                        ? Optional.of("This card cannot target Johann Matheson")
                        : Optional.empty();
            }
        };
    }

    static ActionModifier guardianDirectedRequiresOlderUniqueNosferatu() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return Optional.empty();
                }
                int guardCap = actingMinion.integerValue(Attributes.CAPACITY, 0).value();
                boolean hasOlderUniqueNos = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.id().equals(actingMinion.id())
                                && actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasClan("Nosferatu").test(game, v)
                                && v.optionalCard().map(Card::isUnique).orElse(false)
                                && v.integerValue(Attributes.CAPACITY, 0).value() > guardCap);
                return hasOlderUniqueNos
                        ? Optional.empty()
                        : Optional.of(
                                "The Guardian cannot perform directed actions without a ready unique older Nosferatu");
            }
        };
    }

    static ActionModifier valkyrieDirectedRequiresBrunhilde() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id()) || !action.isDirected()) {
                    return Optional.empty();
                }
                boolean brunhildeReady = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && ("200223".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "200224".equals(v.optionalString(Attributes.CARD_ID).orElse(null))));
                return brunhildeReady
                        ? Optional.empty()
                        : Optional.of("Valkyrie cannot perform directed actions unless Brunhilde is ready");
            }
        };
    }

    static ActionModifier directedTargetExtraPoolCheck(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!action.isDirected()
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()) {
                    return Optional.empty();
                }
                PlayerView actingCtrl = actingMinion.controllerId() != null
                        ? game.view().player(actingMinion.controllerId())
                        : null;
                return actingCtrl == null || actingCtrl.pool() < 1
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

    static ActionModifier directedTargetExtraBloodCheck(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!action.isDirected()
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()) {
                    return Optional.empty();
                }
                return !CardRequirements.isVampire().test(game, actingMinion)
                        || actingMinion.optionalInteger(Attributes.BLOOD, 0) < 1
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

    static ActionModifier marlenaRecruitRule() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source.id().equals(actingMinion.id())
                        && ActionModifier.isRecruitAllyAction(game, action)
                        && actingMinion.optionalBoolean(VampireWave10GFactories.MARLENA_RECRUIT_USED, false)) {
                    return Optional.of("Marlena can perform only 1 recruit ally action each turn");
                }
                return Optional.empty();
            }

            @Override
            public boolean shouldSkipActorLock(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.isRecruitAllyAction(game, action);
            }
        };
    }

    static ActionModifier cannotEmployRetainers(String message) {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.isEmployRetainerAction(game, action)
                        ? Optional.of(message)
                        : Optional.empty();
            }
        };
    }

    static ActionModifier beastRestrictions() {
        return new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id())) {
                    return Optional.empty();
                }
                if (ActionModifier.isEmployRetainerAction(game, action)
                        || action.actionKind() == ActionKind.EQUIP
                        || action.sourceCard().flatMap(View::optionalCard)
                                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)) {
                    return Optional.of("Beast cannot have or use equipment or retainers");
                }
                if (action.sourceCard().flatMap(View::optionalCard)
                        .map(c -> "Action".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false)) {
                    return Optional.of("Beast cannot play action cards");
                }
                return Optional.empty();
            }
        };
    }

    static ActionModifier evanKleinCoinFlip() {
        return new ActionModifier() {
            @Override
            public boolean failsOnAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!action.isDirected()
                        || action.targetMinion().filter(t -> t.id().equals(source.id())).isEmpty()
                        || actingPlayerId.equals(source.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return false;
                }
                String forced = source.optionalString(Attributes.EVAN_KLEIN_FORCED_FLIP).orElse(null);
                return forced != null
                        ? "TAILS".equalsIgnoreCase(forced)
                        : ThreadLocalRandom.current().nextBoolean();
            }
        };
    }

    static ActionModifier lucasSkipBlockLock() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                if (source.id().equals(blocker.id())
                        && blocker.optionalBoolean(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, false)) {
                    blocker.set(VampireWave10GFactories.LUCAS_SKIP_BLOCK_LOCK, (String) null);
                    return true;
                }
                return false;
            }
        };
    }

    static ActionModifier justineSkipBlockLockSmallVampire() {
        return new ActionModifier() {
            @Override
            public boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
                return source.id().equals(blocker.id())
                        && action.actingMinion()
                                .filter(actor -> CardRequirements.isVampire().test(game, actor))
                                .map(actor -> actor.integerValue(Attributes.CAPACITY, 0).value() < 4)
                                .orElse(false);
            }
        };
    }

    // =========================================================================
    // Phase 3: Blocking Restrictions & Block-Attempt Blood Costs
    // =========================================================================

    static ActionModifier cannotBeBlockedByAllies() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isAlly().test(game, candidateBlocker);
            }
        };
    }

    static ActionModifier cannotBeBlockedByAlliesOrCapacityAtMost(int maxCap) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (actor == null || !source.id().equals(actor.id())) {
                    return false;
                }
                return CardRequirements.isAlly().test(game, candidateBlocker)
                        || (CardRequirements.isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() <= maxCap);
            }
        };
    }

    static ActionModifier cannotBeBlockedByCardIds(String... forbiddenCardIds) {
        Set<String> forbidden = Set.of(forbiddenCardIds);
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && candidateBlocker.optionalString(Attributes.CARD_ID)
                                .map(forbidden::contains)
                                .orElse(false);
            }
        };
    }

    static ActionModifier cannotBeBlockedByUncontestedTitle(Title title) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && !candidateBlocker.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        && candidateBlocker.enumValue(Attributes.TITLE, Title.class, null).value() == title;
            }
        };
    }

    static ActionModifier cannotBeBlockedByYoungerClan(String clan) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && CardRequirements.hasClan(clan).test(game, candidateBlocker)
                        && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

    static ActionModifier cannotBeBlockedBySeducedVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && candidateBlocker.optionalInteger(VampireWave12DFactories.MAKARIOS_SEDUCTION_COUNTERS, 0) > 0;
            }
        };
    }

    static ActionModifier cannotBeBlockedByClans(String... clans) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, candidateBlocker)
                        && CardRequirements.hasAnyClan(clans).test(game, candidateBlocker);
            }
        };
    }

    static ActionModifier cannotBlock() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id());
            }
        };
    }

    static ActionModifier cannotBlockActionDefinition(String actionDefId) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && action != null
                        && actionDefId.equals(action.actionDefinitionId());
            }
        };
    }

    static ActionModifier cannotBlockUndirectedActions() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && action != null
                        && !action.isDirected();
            }
        };
    }

    static ActionModifier cannotBlockInfernalVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.isInfernal().test(game, actor);
            }
        };
    }

    static ActionModifier cannotBlockCapacityAtLeast(int minCap) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value() >= minCap;
            }
        };
    }

    static ActionModifier cannotBlockTitle(Title title) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && CardRequirements.hasTitle(title).test(game, actor);
            }
        };
    }

    static ActionModifier cannotBlockNonSectVampires(Sect requiredSect) {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && !CardRequirements.hasSect(requiredSect).test(game, actor);
            }
        };
    }

    static ActionModifier cannotBlockOlderVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > candidateBlocker.integerValue(Attributes.CAPACITY, 0).value();
            }
        };
    }

    static ActionModifier blockAttemptBloodCostFromSect(Sect sect, int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.hasSect(sect).test(game, blocker)
                        ? cost
                        : 0;
            }
        };
    }

    static ActionModifier selfBlockAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) ? cost : 0;
            }
        };
    }

    static ActionModifier selfBlockAttemptBloodCostVsOlder(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id())
                        && actor != null
                        && CardRequirements.isVampire().test(game, actor)
                        && actor.integerValue(Attributes.CAPACITY, 0).value()
                                > blocker.integerValue(Attributes.CAPACITY, 0).value()
                        ? cost
                        : 0;
            }
        };
    }

    static ActionModifier youngerBlockersAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id())
                        && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value()
                        ? cost
                        : 0;
            }
        };
    }

    static ActionModifier allVampireBlockersAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id()) ? cost : 0;
            }
        };
    }

    static ActionModifier calebrosCannotBlockStealTitle() {
        return cannotBlockActionDefinition(VampireWave11BFactories.CALEBROS_STEAL_TITLE_ACTION);
    }

    static ActionModifier cannotBlockCityTitleVampires() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (!source.id().equals(candidateBlocker.id()) || actor == null
                        || !CardRequirements.isVampire().test(game, actor)
                        || actor.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                    return false;
                }
                Title title = actor.enumValue(Attributes.TITLE, Title.class, null).value();
                return title == Title.PRINCE || title == Title.ARCHBISHOP || title == Title.BARON;
            }
        };
    }

    static ActionModifier blockAttemptBloodOrLifeCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodOrLifeCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id()) ? cost : 0;
            }
        };
    }

    static ActionModifier corruptedBlockerBloodOrLifeCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodOrLifeCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (actor == null || action == null || !source.id().equals(actor.id())) {
                    return 0;
                }
                return StandardGameActions.corruptionCounters(candidateBlocker, action.actingPlayerId()) >= 1
                        ? cost
                        : 0;
            }
        };
    }

    static ActionModifier parijatWraithZombieBlockLibraryBurn() {
        return new ActionModifier() {
            @Override
            public int blockAttemptLibraryBurnCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || actor == null) {
                    return 0;
                }
                boolean actingWraithOrZombie = actor.optionalCard()
                        .filter(Card::isAlly)
                        .map(card -> {
                            String subtype = card.get(Card.SUBTYPE);
                            return "Wraith".equalsIgnoreCase(subtype) || "Zombie".equalsIgnoreCase(subtype);
                        })
                        .orElse(false);
                return actingWraithOrZombie ? 1 : 0;
            }
        };
    }
}
