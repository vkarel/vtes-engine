package net.vekn.vtes.cards.library;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Reusable {@link ActionModifier} and {@code BLOCK_ATTEMPTED} trigger factories attached directly
 * to library card definitions.
 */
public final class LibraryActionModifiers {

    private LibraryActionModifiers() {
    }

    // =========================================================================
    // Stealth Modifiers
    // =========================================================================

    public static ActionModifier attachedStealthOnActionKind(ActionKind kind, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return action.actionKind() == kind
                        && isAttachedTo(source, actingMinion)
                        ? delta
                        : 0;
            }
        };
    }

    public static ActionModifier attachedHuntOrRecruitOrEmployStealth(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                boolean match = action.actionKind() == ActionKind.HUNT
                        || ActionModifier.isRecruitOrEmployAction(game, action);
                return match && isAttachedTo(source, actingMinion) ? delta : 0;
            }
        };
    }

    public static ActionModifier globalClanStealth(String clan, int delta) {
        Clan requiredClan = Clan.fromName(clan)
                .orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + clan));
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return CardRequirements.hasClan(requiredClan).test(game, actingMinion) ? delta : 0;
            }
        };
    }

    public static ActionModifier khabarCommunityStealth() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                int delta = 0;
                if (action.actionKind() == ActionKind.BLEED
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.hasClan(Clan.BANU_HAQIM).test(game, actingMinion)) {
                    delta += 1;
                }
                if ("101042:burn".equals(action.definition().id())
                        && CardRequirements.hasClan(Clan.TREMERE).test(game, actingMinion)) {
                    delta += 1;
                }
                return delta;
            }
        };
    }

    // =========================================================================
    // Intercept Modifiers
    // =========================================================================

    public static ActionModifier communalHavenTempleIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(
                    Game game, ActionView action, View source, View actor, View blocker) {
                if (!CardRequirements.isVampire().test(game, blocker)
                        || !CardRequirements.hasSect(Sect.SABBAT).test(game, blocker)) {
                    return 0;
                }
                UUID ctrlId = blocker.controllerId();
                if (!Objects.equals(ctrlId, source.controllerId())) {
                    return 0;
                }
                if (!action.isDirected()) {
                    return 0;
                }
                boolean directedAtOwnSabbat = action.targetMinion()
                        .filter(t -> ctrlId.equals(t.controllerId()))
                        .filter(t -> CardRequirements.isVampire().test(game, t))
                        .filter(t -> CardRequirements.hasSect(Sect.SABBAT).test(game, t))
                        .isPresent();
                return directedAtOwnSabbat ? 1 : 0;
            }
        };
    }

    public static ActionModifier actionCardBlockerSectIntercept(Sect sect, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return CardRequirements.hasSect(sect).test(game, blocker) ? delta : 0;
            }
        };
    }

    public static ActionModifier abbotDirectedIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return action.isDirected()
                        && isAttachedTo(source, blocker)
                        && Optional.ofNullable(blocker.controllerId()).equals(action.effectiveTargetPlayerId())
                        ? 1
                        : 0;
            }
        };
    }

    public static ActionModifier guardianAngelBleedIntercept() {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return action.actionKind() == ActionKind.BLEED
                        && isAttachedTo(source, blocker)
                        && Optional.ofNullable(blocker.controllerId()).equals(action.effectiveTargetPlayerId())
                        ? 1
                        : 0;
            }
        };
    }

    public static ActionModifier stolenPoliceCruiserModifier() {
        return new ActionModifier() {
            @Override
            public int actorInterceptDelta(
                    Game game, ActionView action, View source, View actor, View blocker) {
                if (!isAttachedTo(source, actor)
                        || !CardRequirements.hasSect(Sect.ANARCH).test(game, actor)) {
                    return 0;
                }
                boolean allyOrYounger = CardRequirements.isAlly().test(game, blocker)
                        || (CardRequirements.isVampire().test(game, blocker)
                        && blocker.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value());
                return allyOrYounger ? -1 : 0;
            }

            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return isAttachedTo(source, actingMinion)
                        && CardRequirements.hasSect(Sect.ANARCH).test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

    // =========================================================================
    // Bleed & Hunt Modifiers
    // =========================================================================

    public static ActionModifier attachedBleedBonus(int delta, boolean preyOnly) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!isAttachedTo(source, actingMinion)) {
                    return 0;
                }
                if (preyOnly) {
                    PlayerView prey = action.actingPlayer().prey();
                    boolean isPrey = targetPlayer != null && prey != null && targetPlayer.id().equals(prey.id());
                    return isPrey ? delta : 0;
                }
                return delta;
            }
        };
    }

    public static ActionModifier codexBleedAndStealthModifier() {
        return net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC.codexBleedAndStealthModifier();
    }

    public static ActionModifier raisingThePortcullisBleed() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!CardRequirements.isVampire().test(game, actingMinion)) {
                    return 0;
                }
                PlayerView ap = action.actingPlayer();
                if (!ap.id().equals(source.controllerId())) {
                    return 0;
                }
                PlayerView prey = ap.prey();
                boolean preyHasTorporVamp = prey != null && !prey.isOusted() && game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v));
                return preyHasTorporVamp ? 1 : 0;
            }
        };
    }

    public static ActionModifier aranthebesDefensiveBleedPenalty() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source.optionalBoolean(Attributes.LOCKED, false)
                        || !CardRequirements.isVampire().test(game, actingMinion)
                        || actingMinion.integerValue(Attributes.CAPACITY, 0).value() > 4) {
                    return 0;
                }
                UUID targetId = action.effectiveTargetPlayerId().orElse(null);
                return targetId != null && targetId.equals(source.controllerId()) ? -1 : 0;
            }
        };
    }

    public static ActionModifier newCarthageBleedBonus() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.hasClan(Clan.BRUJAH).test(game, actingMinion)
                        && CardRequirements.isTitled().test(game, actingMinion)
                        ? 1
                        : 0;
            }
        };
    }

    public static ActionModifier hungryCoyoteHuntBonus() {
        return new ActionModifier() {
            @Override
            public int huntDelta(Game game, ActionView action, View source, View actingMinion) {
                return CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.hasSect(Sect.SABBAT).test(game, actingMinion)
                        && Objects.equals(actingMinion.controllerId(), source.controllerId())
                        ? 1
                        : 0;
            }
        };
    }

    // =========================================================================
    // Blocking Restrictions
    // =========================================================================

    public static ActionModifier attachedHostCannotBlock() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return isAttachedTo(source, candidateBlocker);
            }
        };
    }

    public static ActionModifier grandBallUnblockable() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (action == null || action.actionKind() == ActionKind.BLEED) {
                    return false;
                }
                UUID actorId = action.actingMinionId();
                return actorId != null
                        && actorId.equals(source.optionalId(Attributes.GRAND_BALL_UNBLOCKABLE_VAMPIRE).orElse(null))
                        && actor != null
                        && CardRequirements.evaluateWithoutPlayAsAliases(
                        () -> CardRequirements.hasClan(Clan.TOREADOR).test(game, actor));
            }
        };
    }

    public static ActionModifier actionCardAlliesCannotBlockBleed() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return action != null
                        && source != null
                        && !source.isInPlay()
                        && action.sourceCardId().map(source.id()::equals).orElse(false)
                        && action.actionKind() == ActionKind.BLEED
                        && CardRequirements.isAlly().test(game, candidateBlocker);
            }
        };
    }

    public static ActionModifier libertasAlliesCannotBlockAnarch() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null
                        && isAttachedTo(source, actor)
                        && CardRequirements.hasSect(Sect.ANARCH).test(game, actor)
                        && CardRequirements.isAlly().test(game, candidateBlocker);
            }
        };
    }

    // =========================================================================
    // BLOCK_ATTEMPTED Triggers
    // =========================================================================

    public static TriggerDefinitionBuilder archonBlockAttemptBloodBurnTrigger() {
        return TriggerDefinitionBuilder.create("100084:block_attempt_blood_burn")
                .name("Archon: Blocking Vampire Burns 1 Blood")
                .onBlockAttempted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(archon -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action == null || blocker == null
                                    || !CardRequirements.isVampire().test(game, blocker)) {
                                return;
                            }
                            if (isAttachedTo(archon, action.actingMinion())
                                    && blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(blocker, 1);
                            }
                        }));
    }

    public static TriggerDefinitionBuilder achingBeautyBlockAttemptPoolBurnTrigger() {
        return TriggerDefinitionBuilder.create("100018:block_attempt_pool_burn")
                .name("Aching Beauty: Blocking Controller Burns 1 Pool")
                .onBlockAttempted()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(beauty -> {
                            ActionView action = resolveAction(game, context);
                            View blocker = resolveBlocker(game, context);
                            if (action == null || blocker == null) {
                                return;
                            }
                            if (isAttachedTo(beauty, action.actingMinion())) {
                                UUID ctrlId = blocker.optionalId(Attributes.CONTROLLER).orElse(null);
                                if (ctrlId != null && game.hasView(ctrlId)) {
                                    PlayerView ctrl = game.getView(ctrlId, PlayerView.class);
                                    StandardGameActions.payPool(game, ctrl, 1);
                                }
                            }
                        }));
    }

    private static boolean isAttachedTo(View source, View host) {
        return source != null && host != null
                && source.optionalId(Attributes.ATTACHED_TO).map(host.id()::equals).orElse(false);
    }

    private static ActionView resolveAction(Game game, net.vekn.vtes.triggers.TriggerContext context) {
        return context.actionViewId()
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .orElseGet(() -> game.view().currentAction().orElse(null));
    }

    private static View resolveBlocker(Game game, net.vekn.vtes.triggers.TriggerContext context) {
        return context.blockerId()
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
    }

    public static TriggerDefinitionBuilder phantasmagoriaBlockedBurnTrigger() {
        return TriggerDefinitionBuilder.create("102358:blocked_burn")
                .name("Phantasmagoria [PRE]: Burn 1 Blood/Life When Blocked")
                .onBlockSucceeded()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(src -> src.isInPlay()
                                && !src.isContested()
                                && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                        .ifPresent(src -> {
                            ActionView action = resolveAction(game, context);
                            if (action == null) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor == null || !actor.isInPlay() || !isAttachedTo(src, actor)) {
                                return;
                            }
                            if (CardRequirements.isVampire().test(game, actor)) {
                                int blood = actor.optionalInteger(Attributes.BLOOD, 0);
                                if (blood > 0) {
                                    actor.set(Attributes.BLOOD, blood - 1);
                                }
                            } else if (CardRequirements.isAlly().test(game, actor)) {
                                int life = actor.optionalInteger(Attributes.LIFE, 0);
                                if (life > 0) {
                                    int remaining = life - 1;
                                    actor.set(Attributes.LIFE, remaining);
                                    if (remaining <= 0) {
                                        UUID ownerId = actor.optionalId(Attributes.OWNER).orElse(null);
                                        actor.moveTo(Region.ASH_HEAP);
                                        if (ownerId != null && game.hasView(ownerId)) {
                                            game.getView(ownerId, PlayerView.class).reconcile();
                                        }
                                    }
                                }
                            }
                        }));
    }

    public static TriggerDefinitionBuilder alamutBleedCountersTrigger() {
        return TriggerDefinitionBuilder.create("100037:bleed_counters")
                .name("Alamut: Gain Counters on Banu Haqim Bleed")
                .onBleedResolved()
                .effect((game, trigger, context) -> {
                    int poolLost = context.bleedPoolLost();
                    if (poolLost <= 0) {
                        return;
                    }
                    UUID actorId = context.subjectId();
                    if (actorId == null || !game.hasView(actorId)) {
                        return;
                    }
                    View actor = game.getView(actorId);
                    if (!CardRequirements.isVampire().test(game, actor)
                            || !CardRequirements.hasClan(Clan.BANU_HAQIM).test(game, actor)) {
                        return;
                    }
                    UUID actorCtrlId = actor.controllerId();
                    trigger.source(game)
                            .filter(v -> v.isInPlay()
                                    && !v.isContested()
                                    && Objects.equals(actorCtrlId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .ifPresent(alamut -> alamut.set(
                                    Attributes.COUNTERS,
                                    alamut.optionalInteger(Attributes.COUNTERS, 0) + poolLost));
                });
    }

    public static TriggerDefinitionBuilder anarchFreePressHuntTrigger() {
        return TriggerDefinitionBuilder.create("100052:anarch_hunt_followup")
                .name("The Anarch Free Press: Optional Follow-up on Anarch Hunt")
                .onHuntResolved()
                .effect((game, trigger, context) -> {
                    UUID actorId = context.subjectId();
                    UUID actionId = context.actionViewId().orElse(null);
                    if (actorId == null || actionId == null || !game.hasView(actorId)) {
                        return;
                    }
                    View actor = game.getView(actorId);
                    if (!CardRequirements.hasSect(Sect.ANARCH).test(game, actor)) {
                        return;
                    }
                    UUID controllerId = actor.controllerId();
                    trigger.source(game)
                            .filter(net.vekn.vtes.views.CardView.class::isInstance)
                            .filter(c -> c.isInPlay()
                                    && !c.isContested()
                                    && !c.optionalBoolean(Attributes.LOCKED, false)
                                    && Objects.equals(controllerId, c.controllerId()))
                            .ifPresent(press -> StandardGameActions.openFollowUpPrompt(
                                    game,
                                    StandardGameActions.ANARCH_FREE_PRESS_HUNT,
                                    controllerId,
                                    controllerId,
                                    actionId,
                                    java.util.Map.of(
                                            Attributes.TARGET_CARD, press.id().toString(),
                                            Attributes.TARGET_MINION, actor.id().toString())));
                });
    }

    public static TriggerDefinitionBuilder enhancedCoagulantHuntCleanupTrigger() {
        return net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersDtoK
                .enhancedCoagulantHuntCleanupTrigger();
    }

    // =========================================================================
    // Referendum Modifiers
    // =========================================================================

    public static ReferendumModifier newCarthageVoteModifier() {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!CardRequirements.isVampire().test(game, minion)) {
                    return 0;
                }
                int delta = 0;
                if (CardRequirements.hasClan(Clan.BRUJAH).test(game, minion)
                        && CardRequirements.isTitled().test(game, minion)) {
                    delta += 1;
                }
                if (CardRequirements.hasClan(Clan.VENTRUE).test(game, minion)) {
                    delta -= 1;
                }
                return delta;
            }
        };
    }

    public static ReferendumModifier feeStakeCallerVoteBonus(String... clans) {
        Clan[] requiredClans = java.util.Arrays.stream(clans)
                .map(c -> Clan.fromName(c).orElseThrow(() -> new IllegalArgumentException("Unknown clan: " + c)))
                .toArray(Clan[]::new);
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                if (!referendum.callingMinionId().map(minion.id()::equals).orElse(false)
                        || source.isAnyContested()
                        || minion.isAnyContested()
                        || minion.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                        || !isAttachedTo(source, minion)
                        || !CardRequirements.hasSect(Sect.ANARCH).test(game, minion)) {
                    return 0;
                }
                return CardRequirements.hasAnyClan(requiredClans).test(game, minion) ? 1 : 0;
            }
        };
    }

    // =========================================================================
    // Combat Modifiers
    // =========================================================================

    public static CombatModifier heroicMightStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                if (!isAttachedTo(source, minion)) {
                    return 0;
                }
                boolean sup = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        source.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                return sup ? 2 : 1;
            }
        };
    }

    public static CombatModifier ecstaticAgonyStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return isAttachedTo(source, minion) ? combat.damageInflictedPrevRound(minion.id()) : 0;
            }
        };
    }

    public static CombatModifier gangrelRevelStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return CardRequirements.hasClan(Clan.GANGREL).test(game, minion)
                        && Objects.equals(minion.controllerId(), source.controllerId())
                        ? 1
                        : 0;
            }
        };
    }

    public static CombatModifier brujahDebateStrength() {
        return new CombatModifier() {
            @Override
            public int strengthDelta(Game game, CombatView combat, View source, View minion, View opponent) {
                return CardRequirements.isVampire().test(game, minion)
                        && CardRequirements.hasClan(Clan.BRUJAH).test(game, minion)
                        ? 1
                        : 0;
            }
        };
    }

    public static CombatModifier dogPackNegateCombatEnds() {
        return new CombatModifier() {
            @Override
            public boolean negatesOpposingCombatEnds(
                    Game game, CombatView combat, View source, View strikingMinion, View opposingMinion) {
                return isAttachedTo(source, opposingMinion);
            }
        };
    }

    // =========================================================================
    // Global Hand-Size AttributeEffects
    // =========================================================================

    public static AttributeEffect visitFromTheCapuchinHandSize() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || !(host instanceof PlayerView target)
                        || !target.id().equals(provider.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return current;
                }
                int counters = provider.optionalInteger(Attributes.COUNTERS, 0);
                if (counters == 0) {
                    return current;
                }
                int base = current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return current.alter(Integer.toString(base + counters), "Visit from the Capuchin");
            }
        };
    }

    public static AttributeEffect raptorOpposingHandSizePenalty() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || !(host instanceof PlayerView target)
                        || provider.isAnyContested()
                        || !Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                        provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null))) {
                    return current;
                }
                CombatView combat = provider.game().view().currentCombat().orElse(null);
                if (combat == null) {
                    return current;
                }
                UUID oppMinionId = null;
                if (target.id().equals(combat.actingPlayerId())) {
                    oppMinionId = combat.defendingMinionId();
                } else if (target.id().equals(combat.defendingPlayerId())) {
                    oppMinionId = combat.actingMinionId();
                }
                if (oppMinionId == null
                        || !provider.optionalId(Attributes.ATTACHED_TO).map(oppMinionId::equals).orElse(false)) {
                    return current;
                }
                View oppMinion = provider.game().hasView(oppMinionId)
                        ? provider.game().getView(oppMinionId)
                        : null;
                if (oppMinion == null
                        || oppMinion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                    return current;
                }
                int base = current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 0;
                return current.alter(Integer.toString(base - 1), "Raptor [ANI]");
            }
        };
    }

    /**
     * Global dynamic {@link AttributeEffect} for {@code Nar-Sheptha} ({@code 101264}): while the
     * employing vampire is in combat and Nar-Sheptha is active, uncontested, and unsuppressed,
     * the vampire's controller gets {@code +2} hand size (ceasing immediately if Nar-Sheptha leaves
     * play or is suppressed mid-combat per {@code [ANK 20211022]}).
     *
     * @return global hand-size attribute effect
     */
    public static AttributeEffect narShepthaCombatHandSizeBonus() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || !(host instanceof PlayerView target)
                        || provider.isAnyContested()) {
                    return current;
                }
                Game game = provider.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null) {
                    return current;
                }
                UUID bearerId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                if (bearerId == null || !combat.isCombatant(bearerId) || !game.hasView(bearerId)) {
                    return current;
                }
                View bearer = game.getView(bearerId);
                if (!CardRequirements.isVampire().test(game, bearer)
                        || bearer.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                        || !target.id().equals(bearer.controllerId())) {
                    return current;
                }
                int base = current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value())
                        : 7;
                return current.alter(Integer.toString(base + 2), "Nar-Sheptha");
            }
        };
    }
}
