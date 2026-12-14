package net.vekn.vtes.cards.crypt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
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
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Shared reusable helper factories, predicates, and markers for crypt card registrations.
 */
public final class CryptCardHelpers {


    /**
     * Boolean flag set on {@code Agaitas} ({@code 200019}) while armed to draw her
     * controller's next card-play replacement from their prey's library.
     */
    public static final String AGAITAS_PREY_DRAW_ARMED = "agaitasPreyDrawArmed";

    /**
     * Boolean flag set on a library card drawn face-up from a prey's library via
     * {@code Agaitas} ({@code 200019}).
     */
    public static final String AGAITAS_FACE_UP = "agaitasFaceUp";

    private CryptCardHelpers() {
    }

    static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }

    static GameActionDefinitionBuilder agaitasArmPreyDraw() {
        return GameActionDefinitionBuilder.create("200019:arm_prey_library_draw")
                .name("Agaitas: Draw Next Replacement Card from Prey's Library")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(agaitas -> {
                    boolean currentlyArmed = agaitas.optionalBoolean(AGAITAS_PREY_DRAW_ARMED, false);
                    agaitas.set(AGAITAS_PREY_DRAW_ARMED, currentlyArmed ? (String) null : Boolean.TRUE.toString());
                }));
    }

    static GameActionDefinitionBuilder agaitasDrawFromPreyLibrary() {
        return GameActionDefinitionBuilder.create("200019:draw_from_prey_library")
                .name("Agaitas: Draw Replacement Face-Up from Prey's Library")
                .use()
                .drawSource()
                .drawCauses(DrawCause.CARD_PLAY_REPLACEMENT)
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(AGAITAS_PREY_DRAW_ARMED, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (ctrl != null && ctrl.activeDrawContext().map(DrawContext::delayed).orElse(false)) {
                        return false;
                    }
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(agaitas -> {
                    agaitas.set(AGAITAS_PREY_DRAW_ARMED, (String) null);
                    PlayerView ctrl = game.view().player(agaitas.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (ctrl == null || prey == null || prey.isOusted() || prey.library().isEmpty()) {
                        return;
                    }
                    CardView top = prey.library().stream()
                            .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                            .orElse(prey.library().getFirst());
                    int nextHandIndex = ctrl.hand().stream()
                            .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                            .max()
                            .orElse(-1) + 1;
                    top.set(Attributes.CONTROLLER, ctrl.id());
                    top.set(AGAITAS_FACE_UP, true);
                    top.moveTo(Region.HAND);
                    top.set(Attributes.INDEX, nextHandIndex);
                    ctrl.reconcile();
                    prey.reconcile();
                }));
    }

    static GameActionDefinitionBuilder pollingDiscardForVote(
            String actionId,
            String name,
            Predicate<Card> cardFilter) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(name)
                .use()
                .allowOutOfTurn()
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                            || subject == null || !provider.controllerId().equals(subject.id())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum()
                            .filter(r -> r.state() == ReferendumState.POLLING)
                            .filter(r -> !r.optionalBoolean(Attributes.AUTO_PASSED, false))
                            .orElse(null);
                    if (ref == null || ref.hasUsedPollingAbility(provider.id(), actionId)) {
                        return false;
                    }
                    if (!Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && subject.id().equals(v.controllerId())
                            && v.optionalCard().map(cardFilter::test).orElse(false));
                })
                .argument(matchingHandCardArgument(cardFilter))
                .evaluate((game, actionView) -> {
                    View provider = actionView.provider().orElse(null);
                    UUID playerId = actionView.subject().map(View::id).orElse(null);
                    if (provider == null || playerId == null) {
                        return;
                    }
                    View discarded = actionView.optionalId(Attributes.TARGET_CARD)
                            .map(game::getView)
                            .orElse(null);
                    int bonus = 1;
                    if (discarded != null) {
                        boolean isPoliticalCard = discarded.optionalCard()
                                .map(c -> "Political Action".equals(c.get(Card.TYPE)))
                                .orElse(false);
                        if (isPoliticalCard && StandardGameActions.hasReadyVampire(game, playerId, "201616")) {
                            bonus = 2;
                        }
                        PlayerView ctrl = game.view().player(playerId);
                        if (ctrl != null && discarded instanceof CardView cv) {
                            String discardedDefId = cv.optionalString(Attributes.CARD_ID).orElse(null);
                            ctrl.discardCard(cv);
                            ctrl.enqueueDrawContext(net.vekn.vtes.effects.DrawContext.discardReplacement(
                                    cv.id(), discardedDefId));
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                        } else {
                            discarded.moveTo(Region.ASH_HEAP);
                        }
                    }
                    int totalBonus = bonus;
                    ReferendumView ref = game.view().mandatoryCurrentReferendum();
                    ref.addMinionBonusVotes(provider.id(), totalBonus);
                    ref.markPollingAbilityUsed(provider.id(), actionId);
                    ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    game.reconcile();
                });
    }

    static EntityChoiceArgument matchingHandCardArgument(Predicate<Card> cardFilter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(actionView -> {
                    UUID ctrlId = actionView.controllerId();
                    return actionView.game().views()
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                    && ctrlId.equals(v.controllerId())
                                    && v.optionalCard().map(cardFilter::test).orElse(false))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    static AttributeEffect intDeltaEffect(
            String attr,
            int delta,
            String reason,
            Predicate<View> condition) {
        return intDeltaEffect(attr, delta, reason, condition, false);
    }

    static AttributeEffect intDeltaEffect(
            String attr,
            int delta,
            String reason,
            Predicate<View> condition,
            boolean activeInTorpor) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attr;
            }

            @Override
            public boolean appliesInTorpor() {
                return activeInTorpor;
            }

            @Override
            public boolean test(View host) {
                return host != null && condition.test(host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current.alter(Integer.toString(parseIntOrZero(current.value()) + delta), reason);
            }
        };
    }

    static CostModifier allyOrRetainerDiscount(String vampireCardId, Predicate<Card> cardFilter) {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return evaluate(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                return evaluate(source, ctx);
            }

            private CostDelta evaluate(View source, CostContext ctx) {
                if (ctx == null || ctx.payingMinion() == null || ctx.card() == null
                        || ctx.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || source.isAnyContested()
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || ctx.payingMinion().isAnyContested()
                        || !vampireCardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if ((!ctx.card().isAlly() && !"Retainer".equalsIgnoreCase(ctx.card().get(Card.TYPE)))
                        || !cardFilter.test(ctx.card())) {
                    return CostDelta.ZERO;
                }
                if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                    return CostDelta.pool(-1);
                }
                if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                    return CostDelta.blood(-1);
                }
                return CostDelta.ZERO;
            }
        };
    }

    static long readyMinionCount(PlayerView player) {
        Objects.requireNonNull(player, "player is null");
        return player.game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && player.id().equals(v.controllerId())
                        && CardRequirements.isMinion().test(player.game(), v))
                .count();
    }

    static long countControlledLocations(PlayerView player) {
        Objects.requireNonNull(player, "player is null");
        return player.game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && player.id().equals(v.controllerId())
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .count();
    }

    static int countUniqueAttachedEquipment(View host) {
        if (host == null) {
            return 0;
        }
        return (int) host.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard()
                        .map(c -> "Equipment".equals(c.get(Card.TYPE)) && c.isUnique())
                        .orElse(false))
                .count();
    }

    static boolean isHecataOrOblivionAlly(Card card) {
        return card != null
                && card.isAlly()
                && ("Hecata".equals(card.get(Card.CLAN)) || card.get(Disciplines.OBLIVION) != null);
    }

    static int parseStartingLife(Card card) {
        return card == null ? 0 : parseIntOrZero(card.get(Card.LIFE));
    }

    static boolean hasMatchingHandCard(Game game, UUID controllerId, Predicate<Card> filter) {
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                && controllerId.equals(v.controllerId())
                && v.optionalCard().map(filter::test).orElse(false));
    }

    static boolean isMatchingHandCard(GameActionView actionView, String valueStr, Predicate<Card> filter) {
        if (actionView == null || valueStr == null || valueStr.isBlank()) {
            return false;
        }
        try {
            UUID targetId = UUID.fromString(valueStr.trim());
            UUID ctrlId = actionView.subject().map(View::id).orElse(null);
            return actionView.game().views()
                    .filter(v -> targetId.equals(v.id()))
                    .findFirst()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                            && ctrlId != null
                            && ctrlId.equals(v.controllerId())
                            && v.optionalCard().map(filter::test).orElse(false))
                    .isPresent();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static int parseIntOrZero(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static boolean isControlledWraithOrZombie(Game game, View minion, UUID controllerId) {
        if (game == null || minion == null || controllerId == null
                || !controllerId.equals(minion.controllerId())
                || !isAlly().test(game, minion)) {
            return false;
        }
        String entitySub = minion.get(Card.SUBTYPE);
        if ("Wraith".equalsIgnoreCase(entitySub) || "Zombie".equalsIgnoreCase(entitySub)) {
            return true;
        }
        return minion.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(sub) || "Zombie".equalsIgnoreCase(sub);
                })
                .orElse(false);
    }

    static boolean isHopeBleedUsable(View provider, View subject, Game game) {
        if (provider == null || game == null || !provider.isInPlay() || provider.isContested()
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                || subject == null || !subject.id().equals(provider.controllerId())
                || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                || game.view().currentGameAction().isPresent()
                || game.view().currentCombat().isPresent()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        return action != null
                && action.actionKind() == ActionKind.BLEED
                && provider.id().equals(action.actingMinionId())
                && action.outcome().isEmpty()
                && action.state() != ActionState.IN_COMBAT
                && action.state() != ActionState.RESOLVING
                && action.state() != ActionState.POST_BLOCK
                && action.state() != ActionState.POST_ACTION
                && action.impulsePlayerId().filter(subject.id()::equals).isPresent()
                && !action.id().toString().equals(provider.optionalString("usedAction:201800:bleed_ability").orElse(null));
    }

    static UUID resolveDirectedTargetPlayer(ActionView action) {
        return action.targetPlayerId()
                .or(() -> action.targetMinion().map(View::controllerId))
                .or(() -> action.targetCard().map(View::controllerId))
                .orElse(null);
    }

    static DamagePacket findEncouradoAggravatedPacket(CombatView combat, UUID minionId) {
        for (DamagePacket packet : combat.pendingDamagePackets()) {
            if (minionId.equals(packet.targetMinionId())
                    && packet.damageType() == DamageType.AGGRAVATED
                    && !packet.unpreventable()
                    && packet.remaining() > 0) {
                return packet;
            }
        }
        return null;
    }

    static boolean hasAnielBurnableTarget(View minion) {
        if (StandardGameActions.totalCorruptionCounters(minion) >= 1) {
            return true;
        }
        return minion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && att.optionalCard().map(CryptCardHelpers::requiresAnyDiscipline).orElse(false));
    }

    private static final java.util.Set<String> NON_VAMPIRE_DISCIPLINES = java.util.Set.of(
            Disciplines.FLIGHT, Disciplines.MALEFICIA, Disciplines.STRIGA,
            Disciplines.DEFENSE, Disciplines.INNOCENCE, Disciplines.JUDGMENT,
            Disciplines.MARTYRDOM, Disciplines.REDEMPTION, Disciplines.VENGEANCE, Disciplines.VISION);

    static boolean requiresAnyDiscipline(Card card) {
        return card != null && Disciplines.ALL.stream()
                .filter(d -> !NON_VAMPIRE_DISCIPLINES.contains(d))
                .anyMatch(d -> card.get(d) != null);
    }

    static DamagePacket findOpikunTargetPacket(Game game, CombatView combat, UUID playerId) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && p.damageType() == DamageType.NORMAL
                        && p.sourceKind() == DamageSourceKind.MINION
                        && p.targetMinionId() != null
                        && combat.isCombatant(p.targetMinionId())
                        && Objects.equals(p.sourceEntityId(), combat.opposingMinionId(p.targetMinionId())))
                .filter(p -> game.views()
                        .filter(v -> p.targetMinionId().equals(v.id()))
                        .findFirst()
                        .filter(v -> playerId.equals(v.controllerId()) && CardRequirements.isVampire().test(game, v))
                        .isPresent())
                .findFirst()
                .orElse(null);
    }

    static boolean isControlledAnimalRetainerOnVampire(Game game, UUID ctrlId, View view) {
        if (view == null || !view.isInPlay() || view.isContested() || !ctrlId.equals(view.controllerId())) {
            return false;
        }
        boolean isAnimalRetainer = view.optionalCard()
                .map(c -> "Retainer".equals(c.get(Card.TYPE)) && c.hasSubtype("Animal"))
                .orElse(false);
        if (!isAnimalRetainer) {
            return false;
        }
        return view.optionalId(Attributes.ATTACHED_TO)
                .map(game::getView)
                .filter(host -> host.isInPlay() && !host.isContested()
                        && ctrlId.equals(host.controllerId())
                        && CardRequirements.isVampire().test(game, host))
                .isPresent();
    }

    static TriggerDefinitionBuilder drJestUnlockEligibilityTrigger() {
        return TriggerDefinitionBuilder.create("200375:unlock_eligibility")
                .name("Dr. Jest: Record Start-of-Turn Unlock Eligibility")
                .onPhaseBegin(Phase.UNLOCK)
                .priority(TriggerPriority.BEFORE_STANDARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(v -> {
                    boolean eligible = !v.isContested()
                            && v.isInPlay()
                            && !v.optionalBoolean(Attributes.LOCKED, false);
                    v.set(Attributes.DR_JEST_ELIGIBLE, eligible ? Boolean.TRUE.toString() : null);
                }));
    }

    static TriggerDefinitionBuilder bartholomewUnlockPoolTrigger() {
        return TriggerDefinitionBuilder.create("200172:unlock_pool")
                .name("Bartholomew: Gain 1 Pool When Unlocked at Start of Turn")
                .onPhaseBegin(Phase.UNLOCK)
                .priority(TriggerPriority.BEFORE_STANDARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && !v.optionalBoolean(Attributes.LOCKED, false))
                        .ifPresent(v -> {
                            PlayerView ctrl = game.view().player(v.controllerId());
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                        }));
    }

    static TriggerDefinitionBuilder parmenidesReturnControlTrigger() {
        return TriggerDefinitionBuilder.create("201095:return_control")
                .name("Parmenides: Return Control on Owner's Unlock Phase")
                .onPhaseBegin(Phase.UNLOCK)
                .priority(TriggerPriority.BEFORE_STANDARD)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED)
                        .filter(v -> context.subjectId() != null && context.subjectId().equals(v.ownerId()))
                        .filter(v -> v.optionalBoolean(CryptCardsPtoQ.PARMENIDES_RETURN_ON_UNLOCK, false))
                        .ifPresent(parm -> {
                            UUID prevCtrlId = parm.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID ownerId = parm.ownerId();
                            parm.set(Attributes.CONTROLLER, ownerId);
                            parm.set(CryptCardsPtoQ.PARMENIDES_RETURN_ON_UNLOCK, (String) null);
                            if (prevCtrlId != null && !prevCtrlId.equals(ownerId) && game.hasView(prevCtrlId)) {
                                game.view().player(prevCtrlId).reconcile();
                            }
                            game.view().player(ownerId).reconcile();
                            parm.syncProvidedGameActions();
                        }));
    }

    static TriggerDefinitionBuilder christopherClearMarkedMinionTrigger() {
        return TriggerDefinitionBuilder.create("200274:clear_marked")
                .name("Christopher Houghton: Clear Previously Marked Minion")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(v -> v.set(CryptCardsC.CHRISTOPHER_MARKED_MINION, (UUID) null)));
    }

    static TriggerDefinitionBuilder danielleDironUnlockBloodTrigger() {
        return TriggerDefinitionBuilder.create("200316:unlock_blood")
                .name("Danielle Diron: Gain 2 Blood When Empty")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && v.optionalInteger(Attributes.BLOOD, 0) == 0)
                        .ifPresent(danielle -> StandardGameActions.gainBloodCapped(danielle, 2)));
    }

    static TriggerDefinitionBuilder ozzyUnlockRollTrigger() {
        return TriggerDefinitionBuilder.create("200651:unlock_roll")
                .name("J. Oswald \"Ozzy\" Hyde-White: Roll d6 on Unlock")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(ozzy -> {
                            int forced = ozzy.optionalInteger(OZZY_FORCED_ROLL, 0);
                            int roll = (forced >= 1 && forced <= 6)
                                    ? forced
                                    : (1 + ThreadLocalRandom.current().nextInt(6));
                            ozzy.set(CryptCardsJ.OZZY_DIE_RESULT, roll);
                        }));
    }

    static GameActionDefinitionBuilder jeremyTalbotUnlockBloodAction() {
        String actionId = "200695:unlock_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jeremy Talbot: Check Pool Parity (+1/-1 Blood)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && Objects.equals(subject.id(), game.view().activePlayerId())
                        && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                        && game.view().currentGameAction().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(jeremy -> {
                    if (jeremy.isUsedThisTurn(actionId)) {
                        return;
                    }
                    jeremy.markUsedThisTurn(actionId);
                    int activePool = game.view().player(jeremy.controllerId()).pool();
                    if (activePool % 2 == 0) {
                        StandardGameActions.gainBloodCapped(jeremy, 1);
                    } else if (jeremy.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(jeremy, 1);
                    }
                }));
    }

    static TriggerDefinitionBuilder jeremyTalbotUnlockBloodTrigger() {
        return TriggerDefinitionBuilder.create("200695:unlock_blood")
                .name("Jeremy Talbot: Even/Odd Pool Blood Adjustment")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(jeremy -> {
                            int activePool = game.view().player(jeremy.controllerId()).pool();
                            if (activePool % 2 == 0) {
                                StandardGameActions.gainBloodCapped(jeremy, 1);
                            } else if (jeremy.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(jeremy, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder lucinaUnlockEdgeBloodTrigger() {
        return TriggerDefinitionBuilder.create("200872:unlock_edge_blood")
                .name("Lucina: Gain 1 Blood While Controlling Edge")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && v.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                        .ifPresent(lucina -> StandardGameActions.gainBloodCapped(lucina, 1)));
    }

    static TriggerDefinitionBuilder rosaMartinezUnlockRegentBloodTrigger() {
        return TriggerDefinitionBuilder.create("201204:unlock_regent_blood")
                .name("Rosa Mart\u00ednez: Gain 1 Blood With Another Ready Regent")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(rosa -> {
                            PlayerView ctrl = game.view().player(rosa.controllerId());
                            boolean hasOtherReadyRegent = ctrl.controlledPermanents().stream()
                                    .anyMatch(other -> !other.id().equals(rosa.id())
                                            && other.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !other.isAnyContested()
                                            && CardRequirements.isVampire().test(game, other)
                                            && !other.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                            && other.enumValue(Attributes.TITLE, Title.class, null).value() == Title.REGENT);
                            if (hasOtherReadyRegent) {
                                StandardGameActions.gainBloodCapped(rosa, 1);
                            }
                        }));
    }

    /**
     * Serialized CSV of in-play location UUIDs snapshotted at the start of Arika's prey's
     * unlock phase ({@code [ANK 20250121]}), awaiting the prey's interactive choice to burn
     * 1 pool or burn each location ({@code [ANK 20200629]}).
     */
    public static final String ARIKA_PENDING_LOCATIONS =
            MarkerLifetime.UNLOCK_PHASE_END.key("arikaPendingLocations");

    /** Argument name for Arika's prey choice ({@code PAY_POOL} or {@code BURN_LOCATION}). */
    public static final String ARIKA_CHOICE_ARG = "arikaChoice";

    static TriggerDefinitionBuilder arikaPreyLocationsTaxTrigger() {
        return TriggerDefinitionBuilder.create("200135:prey_locations_tax")
                .name("Arika: Snapshot Prey Locations for Unlock-Phase Tax")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(arika -> {
                            if (context.subjectId() == null) {
                                return;
                            }
                            PlayerView activePlayer = game.view().player(context.subjectId());
                            PlayerView predator = activePlayer.predator();
                            if (predator == null || predator.isOusted()
                                    || predator.id().equals(activePlayer.id())
                                    || !predator.id().equals(arika.controllerId())) {
                                return;
                            }
                            List<UUID> snapshot = activePlayer.controlledPermanents().stream()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .map(View::id)
                                    .toList();
                            if (snapshot.isEmpty()) {
                                activePlayer.set(ARIKA_PENDING_LOCATIONS, (String) null);
                            } else {
                                activePlayer.set(ARIKA_PENDING_LOCATIONS,
                                        String.join(",", snapshot.stream().map(UUID::toString).toList()));
                            }
                        }));
    }

    static List<UUID> pendingArikaLocations(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        return parseUuidCsv(player.optionalString(ARIKA_PENDING_LOCATIONS).orElse("")).stream()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    static GameActionDefinitionBuilder arikaResolvePreyLocationTax() {
        return GameActionDefinitionBuilder.create("200135:resolve_location_tax")
                .name("Arika: Pay 1 Pool or Burn Location")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> {
                            PlayerView ctrl = av.controller() instanceof PlayerView p ? p : null;
                            return pendingArikaLocations(av.game(), ctrl);
                        })
                        .build())
                .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.builder(
                                ARIKA_CHOICE_ARG,
                                net.vekn.vtes.client.ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 pool to keep the location or burn the location")
                        .options(av -> {
                            PlayerView ctrl = av.controller() instanceof PlayerView p ? p : null;
                            List<net.vekn.vtes.client.ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            if (ctrl != null && ctrl.pool() >= 1) {
                                opts.add(new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                        "PAY_POOL", "Burn 1 pool to keep location"));
                            }
                            opts.add(new net.vekn.vtes.client.ArgumentPromptSpec.OptionItem(
                                    "BURN_LOCATION", "Burn location"));
                            return opts;
                        })
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !(subject instanceof PlayerView activePlayer)
                            || game.view().phase() != Phase.UNLOCK
                            || game.view().currentWindow() != net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE
                            || game.view().currentGameAction().isPresent()
                            || !activePlayer.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))) {
                        return false;
                    }
                    PlayerView predator = activePlayer.predator();
                    return predator != null
                            && !predator.isOusted()
                            && predator.id().equals(provider.controllerId())
                            && !pendingArikaLocations(game, activePlayer).isEmpty();
                })
                .mandatory((game, subject) -> subject instanceof PlayerView activePlayer
                        && game.view().phase() == Phase.UNLOCK
                        && activePlayer.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && !pendingArikaLocations(game, activePlayer).isEmpty())
                .evaluate((game, av) -> {
                    if (!(av.controller() instanceof PlayerView activePlayer)) {
                        return;
                    }
                    UUID locId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    String choice = av.optionalString(ARIKA_CHOICE_ARG).orElse("BURN_LOCATION");
                    if (locId == null || !game.hasView(locId)) {
                        return;
                    }
                    List<UUID> remaining = new ArrayList<>(pendingArikaLocations(game, activePlayer));
                    remaining.remove(locId);
                    activePlayer.set(ARIKA_PENDING_LOCATIONS,
                            remaining.isEmpty()
                                    ? (String) null
                                    : String.join(",", remaining.stream().map(UUID::toString).toList()));
                    View loc = game.getView(locId);
                    if ("PAY_POOL".equals(choice) && activePlayer.pool() >= 1) {
                        StandardGameActions.payPool(game, activePlayer, 1);
                    } else if (loc.isInPlay()) {
                        loc.burn(Region.ASH_HEAP);
                    }
                });
    }

    static TriggerDefinitionBuilder mariannaGiovanniPoolBurnTrigger() {
        return TriggerDefinitionBuilder.create("200925:giovanni_pool_burn")
                .name("Marianna: Other Giovanni Controller Burns 1 Pool")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(marianna -> {
                            if (context.subjectId() == null || context.subjectId().equals(marianna.controllerId())) {
                                return;
                            }
                            PlayerView activePlayer = game.view().player(context.subjectId());
                            boolean activeControlsReadyGiovanni = activePlayer.controlledPermanents().stream()
                                    .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isContested()
                                            && CardRequirements.isVampire().test(game, v)
                                            && CardRequirements.hasClan("Giovanni").test(game, v));
                            if (activeControlsReadyGiovanni && activePlayer.pool() > 0) {
                                StandardGameActions.payPool(game, activePlayer, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder leandroOtherUnlockChoiceTrigger() {
        return TriggerDefinitionBuilder.create("200826:other_unlock_choice")
                .name("Leandro: Other Methuselah Burn Pool or Lose Transfers")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(leandro -> {
                            if (context.subjectId() == null || context.subjectId().equals(leandro.controllerId())) {
                                return;
                            }
                            PlayerView activePlayer = game.view().player(context.subjectId());
                            activePlayer.set(CryptCardsL.LEANDRO_CHOICE_PENDING, true);
                        }));
    }

    static TriggerDefinitionBuilder egothhaPreyLibraryBurnTrigger() {
        return TriggerDefinitionBuilder.create("200405:prey_library_burn")
                .name("Egothha: Prey Burns Top Library Card")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(egothha -> {
                            PlayerView ctrl = game.view().player(egothha.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
                                return;
                            }
                            List<CardView> preyLib = prey.library();
                            if (!preyLib.isEmpty()) {
                                CardView top = preyLib.stream()
                                        .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                                        .orElse(preyLib.getFirst());
                                boolean isMaster = top.optionalCard()
                                        .map(c -> "Master".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false);
                                top.set(Attributes.INDEX, prey.ashHeap().size());
                                top.moveTo(Region.ASH_HEAP);
                                prey.reconcile();
                                if (isMaster) {
                                    StandardGameActions.gainBloodCapped(egothha, 1);
                                }
                            }
                        }));
    }

    static TriggerDefinitionBuilder angelaDeckerBurnedTrigger() {
        return TriggerDefinitionBuilder.create("200090:burned_in_combat_pool_loss")
                .name("Angela Decker: Burn 2 Pool When Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.wasContested() || context.combatOpponentId().isEmpty()) {
                        return;
                    }
                    context.previousControllerId()
                            .map(game.view()::player)
                            .filter(ctrl -> !ctrl.isOusted())
                            .ifPresent(ctrl -> StandardGameActions.payPool(game, ctrl, Math.min(2, ctrl.pool())));
                });
    }

    static TriggerDefinitionBuilder augustusRecordBurnedVampireTrigger() {
        return TriggerDefinitionBuilder.create("200149:record_burned_vampire")
                .name("Augustus Giovanni: Record Controlled Vampire Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(augustus -> {
                            UUID burnedId = context.subjectId();
                            UUID prevCtrl = context.previousControllerId().orElse(null);
                            if (burnedId == null || prevCtrl == null
                                    || context.toRegion().orElse(null) != Region.ASH_HEAP
                                    || !context.wasVampire()
                                    || !prevCtrl.equals(augustus.controllerId())) {
                                return;
                            }
                            PlayerView ctrlPlayer = game.view().player(prevCtrl);
                            if (ctrlPlayer != null) {
                                CryptCardsD.appendUuidToCsv(
                                        ctrlPlayer, CryptCardsAmToAz.AUGUSTUS_BURNED_VAMPIRES, burnedId);
                            }
                        }));
    }

    static TriggerDefinitionBuilder azizCombatBurnCounterTrigger() {
        return TriggerDefinitionBuilder.create("200155:combat_burn_status_counter")
                .name("Aziz: Gain Status Counter on Opposing Vampire Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(aziz -> {
                            if (!context.wasVampire()
                                    || !context.combatOpponentId().filter(aziz.id()::equals).isPresent()) {
                                return;
                            }
                            aziz.set(CryptCardsAmToAz.AZIZ_STATUS_COUNTERS,
                                    aziz.optionalInteger(CryptCardsAmToAz.AZIZ_STATUS_COUNTERS, 0) + 1);
                        }));
    }

    static TriggerDefinitionBuilder capuchinBurnedReturnTrigger() {
        return TriggerDefinitionBuilder.create("200242:burned_return_uncontrolled")
                .name("The Capuchin: Return to Uncontrolled and Grant +3 Transfers")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.toRegion().orElse(null) != Region.ASH_HEAP) {
                        return;
                    }
                    trigger.source(game)
                            .filter(capuchin -> !capuchin.isContested())
                            .ifPresent(capuchin -> {
                                capuchin.set(Attributes.INDEX, (String) null);
                                capuchin.moveTo(Region.UNCONTROLLED);
                                context.previousControllerId()
                                        .map(game.view()::player)
                                        .filter(ctrl -> !ctrl.isOusted())
                                        .ifPresent(ctrl -> ctrl.set(Attributes.BONUS_TRANSFERS_THIS_TURN,
                                                ctrl.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0) + 3));
                            });
                });
    }

    static TriggerDefinitionBuilder husamettinContractBurnTrigger() {
        return TriggerDefinitionBuilder.create("200614:contract_burn_discipline_search")
                .name("Husamettin: Search Library for Master Discipline After Burning Contracted Vampire")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(husamettin -> {
                            UUID burnedId = context.subjectId();
                            if (burnedId == null || burnedId.equals(husamettin.id())
                                    || !context.wasVampire()
                                    || !context.hadContract()
                                    || !context.burnerId().filter(husamettin.id()::equals).isPresent()) {
                                return;
                            }
                            husamettin.set(CryptCardsHtoI.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT,
                                    husamettin.optionalInteger(
                                            CryptCardsHtoI.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0) + 1);
                        }));
    }

    static TriggerDefinitionBuilder minaGrotiusBurnGainBloodTrigger() {
        return TriggerDefinitionBuilder.create("200992:predator_prey_vampire_burned")
                .name("Mina Grotius: Gain 3 Blood When Predator or Prey Vampire Is Burned")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(mina -> {
                            UUID burnedId = context.subjectId();
                            UUID prevCtrl = context.previousControllerId().orElse(null);
                            UUID minaCtrl = mina.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (burnedId == null || burnedId.equals(mina.id())
                                    || !context.wasVampire()
                                    || context.wasContested()
                                    || context.toRegion().orElse(null) != Region.ASH_HEAP
                                    || prevCtrl == null || minaCtrl == null || minaCtrl.equals(prevCtrl)) {
                                return;
                            }
                            Region fromRegion = context.fromRegion().orElse(null);
                            if (fromRegion != null && fromRegion != Region.READY && fromRegion != Region.TORPOR) {
                                return;
                            }
                            PlayerView mp = game.view().player(minaCtrl);
                            if (mp == null || mp.isOusted()) {
                                return;
                            }
                            boolean isPrey = mp.prey() != null && prevCtrl.equals(mp.prey().id());
                            boolean isPred = mp.predator() != null && prevCtrl.equals(mp.predator().id());
                            if (isPrey || isPred) {
                                StandardGameActions.gainBloodCapped(mina, 3);
                            }
                        }));
    }

    static TriggerDefinitionBuilder montyCovenTitledBurnTrigger() {
        return TriggerDefinitionBuilder.create("201008:titled_vampire_burned")
                .name("Monty Coven: Gain Bishop or Priscus Eligibility After Burning Titled Vampire")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested())
                        .ifPresent(monty -> {
                            UUID burnedId = context.subjectId();
                            if (burnedId == null || burnedId.equals(monty.id())
                                    || !context.wasVampire()
                                    || !context.burnerId().filter(monty.id()::equals).isPresent()) {
                                return;
                            }
                            context.titleVotes().ifPresent(votes -> monty.set(
                                    Attributes.MONTY_PENDING_TITLE_VOTES, votes));
                        }));
    }

    static TriggerDefinitionBuilder nakovaCombatBurnDamageTrigger() {
        return TriggerDefinitionBuilder.create("201034:combat_burn_unpreventable_damage")
                .name("Nakova: Inflict 4 Unpreventable Damage When Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (context.wasContested()) {
                        return;
                    }
                    context.combatOpponentId()
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(View::isInPlay)
                            .ifPresent(opp -> {
                                if (CardRequirements.isVampire().test(game, opp)) {
                                    int blood = opp.optionalInteger(Attributes.BLOOD, 0);
                                    if (blood >= 4) {
                                        StandardGameActions.payBlood(opp, 4);
                                    } else {
                                        opp.set(Attributes.BLOOD, 0);
                                        if (opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                            opp.set(Attributes.LOCKED, true);
                                            game.queue().push(Events.changeMinionRegion(
                                                    opp.id(),
                                                    Region.TORPOR,
                                                    net.vekn.vtes.enums.RegionChangeCause.UNMENDED_DAMAGE));
                                        }
                                    }
                                } else {
                                    int life = opp.optionalInteger(Attributes.LIFE, 0) - 4;
                                    if (life <= 0) {
                                        opp.set(Attributes.LIFE, 0);
                                        if (CardRequirements.isImbued().test(game, opp)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    opp.id(),
                                                    Region.INCAPACITATED,
                                                    net.vekn.vtes.enums.RegionChangeCause.ZERO_LIFE));
                                        } else {
                                            opp.burn(Region.ASH_HEAP);
                                        }
                                    } else {
                                        opp.set(Attributes.LIFE, life);
                                    }
                                }
                            });
                });
    }

    static TriggerDefinitionBuilder qufurBurnedEligibleTrigger() {
        return TriggerDefinitionBuilder.create("201143:burned_return_eligible")
                .name("Qufur am-Heru: Mark Eligible to Return to Uncontrolled")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(q -> q.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                        .filter(q -> !context.wasContested()
                                && context.fromRegion()
                                        .map(r -> r == Region.READY || r == Region.TORPOR)
                                        .orElse(false))
                        .ifPresent(qufur -> {
                            qufur.set(Attributes.QUFUR_RETURN_PENDING, true);
                            qufur.set(Attributes.QUFUR_RETURN_ACTIVE, (String) null);
                        }));
    }

    static TriggerDefinitionBuilder unreCombatBurnCounterTrigger() {
        return TriggerDefinitionBuilder.create("201412:combat_burn_trap_counter")
                .name("Unre: Gain Trap Counter on Opposing Minion Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay()
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(unre -> {
                            if (!context.wasMinion()
                                    || !context.combatOpponentId().filter(unre.id()::equals).isPresent()) {
                                return;
                            }
                            unre.set(CryptCardsUtoV.UNRE_TRAP_COUNTERS,
                                    unre.optionalInteger(CryptCardsUtoV.UNRE_TRAP_COUNTERS, 0) + 1);
                        }));
    }

    static TriggerDefinitionBuilder blackhorseCardPutInHandTrigger() {
        return TriggerDefinitionBuilder.create("200204:track_drawn_card")
                .name("Blackhorse Tanner: Track Own-Library Card Drawn Into Hand")
                .onCardPutInHand()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(blackhorse -> {
                            UUID drawnId = context.subjectId();
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            if (drawnId == null || drawingPlayerId == null
                                    || !context.fromOwnLibrary()
                                    || !drawingPlayerId.equals(blackhorse.controllerId())
                                    || blackhorse.isUsedThisTurn("200204:bottom_redraw")) {
                                return;
                            }
                            blackhorse.set(CryptCardsB.BLACKHORSE_LAST_DRAWN, drawnId);
                        }));
    }

    static TriggerDefinitionBuilder slagReferendumRevealTrigger() {
        return TriggerDefinitionBuilder.create("201298:referendum_reveal_replacement")
                .name("Slag: Reveal Referendum Replacement Card")
                .onCardPutInHand()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(slag -> {
                            UUID drawnId = context.subjectId();
                            DrawCause cause = context.drawCause().orElse(null);
                            boolean cardOrDiscardReplacement = cause == DrawCause.CARD_PLAY_REPLACEMENT
                                    || cause == DrawCause.DISCARD_REPLACEMENT;
                            if (drawnId == null || !cardOrDiscardReplacement
                                    || game.view().currentReferendum().isEmpty()
                                    || !game.hasView(drawnId)) {
                                return;
                            }
                            View drawn = game.getView(drawnId);
                            String drawnName = drawn.optionalCard().map(Card::name).orElse(drawnId.toString());
                            slag.set(SLAG_LAST_REVEALED_CARD, drawnId);
                            slag.set(SLAG_LAST_REVEALED_NAME, drawnName);
                            slag.set(Attributes.SLAG_PEEKED_CARD, drawnName);
                            slag.optionalId(Attributes.CONTROLLER).ifPresent(slagCtrl ->
                                    slag.set(Attributes.PRIVATE_PEEK_VIEWER, slagCtrl));
                        }));
    }

    static TriggerDefinitionBuilder yseultMelReplaceTrigger() {
        return TriggerDefinitionBuilder.create("201492:mel_replace_extra_draw")
                .name("Yseult: Unlock Extra Draw After Replacing [mel] Card")
                .onCardPutInHand()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(yseult -> {
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            if (drawingPlayerId == null
                                    || !context.isReplacementDraw()
                                    || !drawingPlayerId.equals(yseult.controllerId())
                                    || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                    || !context.playingMinionId().filter(yseult.id()::equals).isPresent()) {
                                return;
                            }
                            // [LSJ 20011204-3]: Multi-discipline cards only trigger if actually played using [mel].
                            boolean usedMel = false;
                            String usedDiscs = context.usedDisciplines().orElse(null);
                            if (usedDiscs != null && !usedDiscs.isBlank()) {
                                for (String tok : usedDiscs.split(",")) {
                                    String trimmed = tok.trim();
                                    if ("mel".equalsIgnoreCase(trimmed)
                                            || Disciplines.MELPOMINEE.equalsIgnoreCase(trimmed)) {
                                        usedMel = true;
                                        break;
                                    }
                                }
                            } else {
                                Card played = context.sourceCardDefId()
                                        .map(game.cards()::byId)
                                        .orElse(null);
                                if (played != null && played.get(Disciplines.MELPOMINEE) != null
                                        && !played.get(Disciplines.MELPOMINEE).isBlank()) {
                                    long discCount = Disciplines.ALL.stream()
                                            .filter(d -> played.get(d) != null && !played.get(d).isBlank())
                                            .count();
                                    usedMel = discCount == 1;
                                }
                            }
                            if (usedMel) {
                                int pending = yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0);
                                yseult.set(Attributes.YSEULT_EXTRA_DRAWS_PENDING, pending + 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder vladimirCombatReplaceTrigger() {
        return TriggerDefinitionBuilder.create("200296:combat_replace_extra_draw")
                .name("Count Vladimir Rustovitch: Unlock Extra Draw After Replacing Combat Card")
                .onCardPutInHand()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(vladimir -> {
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            if (drawingPlayerId == null
                                    || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                    || !drawingPlayerId.equals(vladimir.controllerId())
                                    || !context.playingMinionId().filter(vladimir.id()::equals).isPresent()) {
                                return;
                            }
                            boolean inCombatWithVladimir = game.view().currentCombat()
                                    .filter(c -> c.isCombatant(vladimir.id()))
                                    .isPresent();
                            boolean isCombatCard = inCombatWithVladimir && context.sourceCardDefId()
                                    .map(defId -> game.cards().byId(defId))
                                    .map(card -> card.get(Card.TYPE))
                                    .filter(type -> type.contains("Combat"))
                                    .isPresent();
                            if (isCombatCard) {
                                vladimir.set(Attributes.VLADIMIR_EXTRA_DRAW_READY, true);
                                vladimir.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder dualityVicissitudeReplaceTrigger() {
        return TriggerDefinitionBuilder.create("200391:vic_replace_extra_draw")
                .name("Duality: Unlock Extra Draw After Replacing [vic] Card")
                .onCardPutInHand()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(duality -> {
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            if (drawingPlayerId == null
                                    || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                    || !drawingPlayerId.equals(duality.controllerId())
                                    || !context.playingMinionId().filter(duality.id()::equals).isPresent()) {
                                return;
                            }
                            boolean isVicCard = context.sourceCardDefId()
                                    .map(defId -> game.cards().byId(defId))
                                    .map(card -> card.get(Disciplines.VICISSITUDE))
                                    .filter(vic -> !vic.isBlank())
                                    .isPresent();
                            if (isVicCard) {
                                duality.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                            }
                        }));
    }

    static TriggerDefinitionBuilder hagarStoneTurnEndReleaseTrigger() {
        return TriggerDefinitionBuilder.create("200560:turn_end_release_delayed")
                .name("Hagar Stone: Release Delayed Replacements at End of Turn")
                .onTurnEnd()
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(hagar -> {
                    UUID endingPlayerId = context.subjectId();
                    if (endingPlayerId == null) {
                        return;
                    }
                    boolean hadFlag = hagar.optionalBoolean(CryptCardsHtoI.HAGAR_DELAYED_DRAW, false);
                    if (hadFlag) {
                        hagar.set(CryptCardsHtoI.HAGAR_DELAYED_DRAW, (String) null);
                    }
                    PlayerView endingPlayer = game.view().player(endingPlayerId);
                    int released = endingPlayer != null ? endingPlayer.releaseDelayedHagarReplacements() : 0;
                    if (hadFlag || released > 0) {
                        net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, endingPlayerId);
                    }
                }));
    }

    static TriggerDefinitionBuilder hagarStoneLeaveReadyReleaseTrigger() {
        return TriggerDefinitionBuilder.create("200560:leave_ready_release_delayed")
                .name("Hagar Stone: Release Delayed Replacements When Leaving Ready")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(hagar -> {
                    boolean hadFlag = hagar.optionalBoolean(CryptCardsHtoI.HAGAR_DELAYED_DRAW, false);
                    if (hadFlag) {
                        hagar.set(CryptCardsHtoI.HAGAR_DELAYED_DRAW, (String) null);
                    }
                    UUID ctrlId = context.previousControllerId()
                            .or(() -> hagar.optionalId(Attributes.CONTROLLER))
                            .orElse(null);
                    if (ctrlId == null) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(ctrlId);
                    int released = ctrl != null ? ctrl.releaseDelayedHagarReplacements() : 0;
                    if (hadFlag || released > 0) {
                        net.vekn.vtes.events.GameEventHandler.enqueueDrawToHandSize(game, ctrlId);
                    }
                }));
    }

    static AttributeEffect globalHandSizeEffect(int delta, String sourceLabel) {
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
                if (provider == null
                        || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || provider.isContested()
                        || !(host instanceof PlayerView)) {
                    return current;
                }
                int base = parseIntOrZero(current.value());
                return current.alter(Integer.toString(base + delta), sourceLabel);
            }
        };
    }

    static AttributeEffect preyHandSizeEffect(int delta, String sourceLabel) {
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
                if (provider == null
                        || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || provider.isContested()
                        || !(host instanceof PlayerView target)) {
                    return current;
                }
                PlayerView predator = target.predator();
                UUID providerCtrl = provider.optionalId(Attributes.CONTROLLER).orElse(null);
                if (predator == null || predator.isOusted() || predator.id().equals(target.id())
                        || !predator.id().equals(providerCtrl)) {
                    return current;
                }
                int base = parseIntOrZero(current.value());
                return current.alter(Integer.toString(base + delta), sourceLabel);
            }
        };
    }

    static AttributeEffect controllerCounterHandSizeEffect(
            String counterAttribute, boolean allowTorpor, String sourceLabel) {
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
                if (provider == null || provider.isAnyContested() || !(host instanceof PlayerView target)) {
                    return current;
                }
                boolean activeRegion = allowTorpor
                        ? provider.isInPlay()
                        : provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                if (!activeRegion || !target.id().equals(provider.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return current;
                }
                int counters = provider.optionalInteger(counterAttribute, 0);
                if (counters == 0) {
                    return current;
                }
                int base = parseIntOrZero(current.value());
                return current.alter(Integer.toString(base + counters), sourceLabel);
            }
        };
    }

    static AttributeEffect beckettAdvGehennaHandSizeEffect() {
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
                if (provider == null
                        || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || provider.isContested()
                        || !(host instanceof PlayerView target)
                        || !target.id().equals(provider.optionalId(Attributes.CONTROLLER).orElse(null))) {
                    return current;
                }
                Game game = provider.game();
                int gehennaCount = (int) game.views()
                        .filter(View::isInPlay)
                        .filter(v -> !v.isContested())
                        .filter(v -> v.optionalCard().map(Card::isGehenna).orElse(false))
                        .count();
                if (gehennaCount == 0) {
                    return current;
                }
                int base = parseIntOrZero(current.value());
                return current.alter(Integer.toString(base + gehennaCount), "Beckett (ADV)");
            }
        };
    }

    /**
     * Shared crypt card helper (CombatStrengthCondition).
     */
@FunctionalInterface
    public interface CombatStrengthCondition {
        boolean test(Game game, CombatView combat, View self, View opposing);
    }

    /**
     * Shared crypt card helper (CombatStrengthPredicate).
     */
@FunctionalInterface
    public interface CombatStrengthPredicate {
        boolean test(Game game, CombatView combat, View host, View opponent);
    }

/**
     * Usage limit cadence for vampire activated abilities.
     */
    public enum UsageLimit {
        /** No usage cap beyond blood/window availability. */
        UNLIMITED,
        /** At most once per action. */
        ONCE_PER_ACTION,
        /** At most once per turn. */
        ONCE_PER_TURN
    }

/** Optional serialized boolean on a location indicating prey prefers burning it over paying 1 pool to {@code Arika}. */
    public static final String ARIKA_PREFER_BURN = "arikaPreferBurn";

    /**
     * Shared crypt card helper (GRANT_ACTIVE_ATTR).
     */
public static final String GRANT_ACTIVE_ATTR = "wave10eGrantActive";

/** Optional serialized test override forcing Ozzy's next unlock d6 roll (1..6). */
    public static final String OZZY_FORCED_ROLL = "ozzyForcedRoll";

/** Argument key for library/crypt card search target in Wave 12D actions. */
    public static final String SEARCH_CARD = "searchCard";

/** Argument key for library card searched by {@code Thomas Steed} / {@code Ur-Shulgi} / {@code Zahir}. */
    public static final String SEARCH_LIBRARY_CARD = "searchLibraryCard";

/** Serialized vampire attribute storing the UUID of the last referendum replacement card revealed to Slag. */
    public static final String SLAG_LAST_REVEALED_CARD = "slagLastRevealedCard";

/** Serialized vampire attribute storing the name of the last referendum replacement card revealed to Slag. */
    public static final String SLAG_LAST_REVEALED_NAME = "slagLastRevealedName";

/** Serialized active requirement token currently claimed by {@code Vidal Jarbeaux} for the next card play. */
    public static final String VIDAL_ACTIVE_REQUIREMENT =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vidalActiveRequirement");

    /**
     * Shared crypt card helper (actionDefBleedBonus).
     */
public static ActionModifier actionDefBleedBonus(String actionDefId, int delta, boolean requireSelf) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (requireSelf && !source.id().equals(actingMinion.id())) {
                    return 0;
                }
                return actionDefId.equals(action.actionDefinitionId()) ? delta : 0;
            }
        };
    }

/**
     * Returns an {@link AttributeEffect} marking a vampire's innate hand strikes as aggravated
     * (evaluated by {@link net.vekn.vtes.views.CombatView#handStrikeDamageType(UUID)}).
     *
     * @return aggravated hand damage attribute effect
     */
    public static AttributeEffect aggravatedHandDamage() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.AGGRAVATED_HAND_DAMAGE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null
                        ? current.alter("true", "Aggravated hand strikes")
                        : Value.of("true", "Aggravated hand strikes");
            }
        };
    }

/**
     * Appends {@code cardId} to a comma-separated UUID list attribute on {@code target}.
     *
     * @param target    entity view owning the attribute
     * @param attribute serialized attribute key
     * @param cardId    entity UUID to append
     */
    public static void appendCardId(View target, String attribute, UUID cardId) {
        if (target == null || attribute == null || cardId == null) {
            return;
        }
        String existing = target.optionalString(attribute).orElse("");
        String idStr = cardId.toString();
        if (existing.isBlank()) {
            target.set(attribute, idStr);
        } else if (!existing.contains(idStr)) {
            target.set(attribute, existing + "," + idStr);
        }
    }

/**
     * Applies 1 point of normal/environmental damage to a vampire or ally outside combat.
     *
     * @param game   current game instance
     * @param minion damaged minion view
     */
    public static void applyOneDamageToMinion(Game game, View minion) {
        if (minion == null || !minion.isInPlay()) {
            return;
        }
        if (isVampire().test(game, minion)) {
            int blood = minion.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= 1) {
                minion.set(Attributes.BLOOD, blood - 1);
            } else if (minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        } else {
            int life = Math.max(0, minion.optionalInteger(Attributes.LIFE, 0) - 1);
            minion.set(Attributes.LIFE, life);
            if (life <= 0) {
                boolean isImbued = minion.optionalCard().map(Card::isImbued).orElse(false);
                game.queue().push(Events.changeMinionRegion(
                        minion.id(), isImbued ? Region.INCAPACITATED : Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        }
    }

    /**
     * Shared crypt card helper (bleedVsTargetWithReadyClan).
     */
public static ActionModifier bleedVsTargetWithReadyClan(String clan, int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.controlsReadyClanVampire(game, targetPlayer.id(), clan)
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (bleedVsTargetWithReadySect).
     */
public static ActionModifier bleedVsTargetWithReadySect(Sect sect, int delta) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                UUID targetPid = targetPlayer.id();
                boolean hasSect = game.views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && targetPid.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && CardRequirements.isVampire().test(game, v)
                                && CardRequirements.hasSect(sect).test(game, v));
                return hasSect ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (blockAttemptBloodOrLifeCost).
     */
public static ActionModifier blockAttemptBloodOrLifeCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodOrLifeCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id()) ? cost : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (blockerClanInterceptDelta).
     */
public static ActionModifier blockerClanInterceptDelta(String clan, int delta, boolean requireDifferentMinion) {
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

/**
     * Builds an innate vampire action-modifier ability that burns {@code bloodCost} blood to gain
     * {@code +bleedBonus} bleed during the current bleed action.
     *
     * @param cardId     vampire KRCG card ID
     * @param vampName   vampire display name
     * @param bloodCost  blood burned per activation
     * @param bleedBonus bleed bonus granted
     * @param limit      usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForBleed(
            String cardId, String vampName, int bloodCost, int bleedBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + bleedBonus + " Bleed")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isActingMinion(),
                        isBleedAction(),
                        canPayBlood(bloodCost),
                        withinUsageLimit(actionId, limit),
                        (game, vamp) -> vamp != null
                                && !vamp.isAnyContested()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentAction()
                                        .filter(a -> a.outcome().isEmpty())
                                        .filter(a -> a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                                || a.state() == ActionState.MODIFY_ACTION
                                                || a.state() == ActionState.SELECT_BLOCKERS
                                                || a.state() == ActionState.BLOCK_ATTEMPT
                                                || a.state() == ActionState.BLOCKS_DECLINED)
                                        .filter(a -> Optional.of(vamp.controllerId()).equals(a.impulsePlayerId()))
                                        .isPresent()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(
                            Attributes.BLEED_AMOUNT,
                            a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + bleedBonus);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

/**
     * Builds an innate vampire reaction ability that burns {@code bloodCost} blood to gain
     * {@code +interceptBonus} intercept for the current action.
     *
     * @param cardId         vampire KRCG card ID
     * @param vampName       vampire display name
     * @param bloodCost      blood burned per activation
     * @param interceptBonus intercept bonus granted
     * @param limit          usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForIntercept(
            String cardId, String vampName, int bloodCost, int interceptBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_intercept";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + interceptBonus + " Intercept")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReadyToReact(),
                        canPayBlood(bloodCost),
                        canGainIntercept(),
                        withinUsageLimit(actionId, limit),
                        (game, subject) -> game != null
                                && subject != null
                                && !subject.isAnyContested()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(
                            Attributes.INTERCEPT,
                            a.optionalInteger(Attributes.INTERCEPT, 0) + interceptBonus);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

    /**
     * Transfers control of an in-play minion ({@code vampire}, {@code ally}, or {@code imbued})
     * to {@code newController} while preserving its current region (e.g. {@link Region#READY} or
     * {@link Region#TORPOR}), moving controller ownership of attached cards belonging to the
     * previous controller, checking uniqueness contests, and reconciling both Methuselahs.
     *
     * @param game          current game instance, must not be null
     * @param minion        in-play minion whose control is transferred, must not be null
     * @param newController Methuselah gaining control, must not be null
     */
    public static void transferMinionControl(Game game, View minion, PlayerView newController) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(minion, "minion is null");
        Objects.requireNonNull(newController, "newController is null");
        UUID prevCtrlId = minion.optionalId(Attributes.CONTROLLER).orElse(null);
        minion.set(Attributes.CONTROLLER, newController.id());
        for (View attached : List.copyOf(minion.attachedViews())) {
            if (attached.isInPlay()
                    && prevCtrlId != null
                    && prevCtrlId.equals(attached.optionalId(Attributes.CONTROLLER).orElse(null))) {
                attached.set(Attributes.CONTROLLER, newController.id());
                game.checkContest(attached);
            }
        }
        game.checkContest(minion);
        if (prevCtrlId != null && !prevCtrlId.equals(newController.id()) && game.hasView(prevCtrlId)) {
            game.view().player(prevCtrlId).reconcile();
        }
        newController.reconcile();
        minion.syncProvidedGameActions();
    }

/**
     * Builds an innate vampire ability that burns {@code bloodCost} blood to gain
     * {@code +stealthBonus} stealth for the current action.
     *
     * @param cardId       vampire KRCG card ID
     * @param vampName     vampire display name
     * @param bloodCost    blood burned per activation
     * @param stealthBonus stealth bonus granted
     * @param limit        usage cadence ({@link UsageLimit})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder burnBloodForStealth(
            String cardId, String vampName, int bloodCost, int stealthBonus, UsageLimit limit) {
        String actionId = cardId + ":burn_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name(vampName + ": Burn " + bloodCost + " Blood for +" + stealthBonus + " Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(bloodCost),
                        canGainStealth(),
                        withinUsageLimit(actionId, limit),
                        (game, subject) -> game != null
                                && subject != null
                                && !subject.isAnyContested()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    StandardGameActions.payBlood(vamp, bloodCost);
                    ActionView a = game.view().mandatoryCurrentAction();
                    a.set(
                            Attributes.STEALTH,
                            a.optionalInteger(Attributes.STEALTH, 0) + stealthBonus);
                    a.set(Attributes.CONSECUTIVE_PASSES, 0);
                    recordUsage(game, vamp, actionId, limit);
                }));
    }

    /**
     * Appends {@code uuid} to a comma-separated UUID attribute on {@code target} if not already present.
     *
     * @param target view holding the CSV attribute
     * @param attr   attribute key
     * @param uuid   UUID to append
     */
    public static void appendUuidToCsv(View target, String attr, UUID uuid) {
        if (target == null || attr == null || uuid == null) {
            return;
        }
        String existing = target.optionalString(attr).orElse("");
        List<UUID> list = new ArrayList<>(parseUuidCsv(existing));
        if (!list.contains(uuid)) {
            list.add(uuid);
            target.set(attr, String.join(",", list.stream().map(UUID::toString).toList()));
        }
    }

    /**
     * Shared crypt card helper (burnOneBloodOrLife).
     */
public static void burnOneBloodOrLife(Game game, View minion) {
        if (CardRequirements.isVampire().test(game, minion)) {
            if (minion.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(minion, 1);
            }
        } else {
            int life = minion.optionalInteger(Attributes.LIFE, 0) - 1;
            if (life <= 0) {
                if (CardRequirements.isImbued().test(game, minion)) {
                    minion.set(Attributes.LIFE, 0);
                    minion.set(Attributes.LOCKED, true);
                    minion.moveTo(Region.INCAPACITATED);
                } else {
                    minion.burn(Region.ASH_HEAP);
                }
            } else {
                minion.set(Attributes.LIFE, life);
            }
        }
    }

    /**
     * Shared crypt card helper (callerVampiresMustBurnBloodToVoteAgainst).
     */
    public static ReferendumModifier callerVampiresMustBurnBloodToVoteAgainst() {
        return new ReferendumModifier() {
            @Override
            public boolean requiresBloodToVoteAgainst(
                    Game game, ReferendumView referendum, View source, View minion) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !source.isContested()
                        && referendum.callingMinionId().map(source.id()::equals).orElse(false)
                        && CardRequirements.isVampire().test(game, minion);
            }
        };
    }

    /**
     * Shared crypt card helper (cannotBeBlockedByAllies).
     */
public static ActionModifier cannotBeBlockedByAllies() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isAlly().test(game, candidateBlocker);
            }
        };
    }

    /**
     * Shared crypt card helper (cannotBlock).
     */
public static ActionModifier cannotBlock() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return source.id().equals(candidateBlocker.id());
            }
        };
    }

    /**
     * Shared crypt card helper (cannotBlockOlderVampires).
     */
public static ActionModifier cannotBlockOlderVampires() {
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

    /**
     * Shared crypt card helper (cannotPerformActionDefinition).
     */
public static ActionModifier cannotPerformActionDefinition(String actionDefId, String message) {
        boolean blocksDiablerie = StandardGameActions.DIABLERIE.equals(actionDefId);
        return new ActionModifier() {
            @Override
            public Optional<String> actionDefinitionProhibitionReason(
                    Game game, View source, View actingMinion, String requestedActionDefId) {
                if (!source.id().equals(actingMinion.id())) {
                    return Optional.empty();
                }
                if (actionDefId.equals(requestedActionDefId)) {
                    return Optional.of(message);
                }
                if (blocksDiablerie && requestedActionDefId != null) {
                    boolean isDiablerieDef = game.actionDefinitions().findById(requestedActionDefId)
                            .map(ad -> ad.actionKind() == ActionKind.DIABLERIE)
                            .orElse(false);
                    if (isDiablerieDef) {
                        return Optional.of(message);
                    }
                }
                return Optional.empty();
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!source.id().equals(actingMinion.id())) {
                    return Optional.empty();
                }
                if (actionDefId.equals(action.definition().id())
                        || (blocksDiablerie && action.actionKind() == ActionKind.DIABLERIE)) {
                    return Optional.of(message);
                }
                return Optional.empty();
            }
        };
    }

    /**
     * Shared crypt card helper (combatStrengthDelta).
     */
public static AttributeEffect combatStrengthDelta(int delta, String reason, CombatStrengthCondition condition) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (host == null || host.isContested()) {
                    return current;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return current;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                View opp = (oppId != null && game.hasView(oppId)) ? game.getView(oppId) : null;
                if (!condition.test(game, combat, host, opp)) {
                    return current;
                }
                int cur = Integer.parseInt(current.value());
                return current.alter(String.valueOf(cur + delta), reason);
            }
        };
    }

    /**
     * Shared crypt card helper (conditionalCombatStrength).
     */
public static AttributeEffect conditionalCombatStrength(
            int delta, String desc, CombatStrengthPredicate predicate) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                if (!predicate.test(game, combat, host, opp)) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(Math.max(0, base + delta)), desc);
            }
        };
    }

/**
     * Builds a conditional {@code +1 strength} {@link AttributeEffect} in combat when the
     * opposing minion matches {@code opponentPredicate} (used by {@code Rathmere},
     * {@code Righteous Endeavor}, and {@code Sheva Carr}).
     *
     * @param description       human-readable bonus explanation
     * @param opponentPredicate predicate tested against {@code (game, opposingMinion)}
     * @return dynamic {@link AttributeEffect} on {@link Attributes#STRENGTH}
     */
    public static AttributeEffect conditionalCombatStrengthBonus(
            String description, BiPredicate<Game, View> opponentPredicate) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isAnyContested() || host.game() == null
                        || CombatModifier.isPermanentSuppressed(host.game(), host)) {
                    return current;
                }
                CombatView combat = host.game().view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return current;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !host.game().hasView(oppId)) {
                    return current;
                }
                View opp = host.game().getView(oppId);
                if (!opponentPredicate.test(host.game(), opp)) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), description);
            }
        };
    }

/**
     * Builds a conditional {@code +1} strength {@link AttributeEffect} in combat with a vampire of
     * {@code targetClan} (used by {@code Alessandro Garcia} {@code 200046} and {@code Batsheva}
     * {@code 200176}).
     *
     * @param vampireName display name for modifier trace
     * @param targetClan  opposing vampire clan name
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect conditionalOpponentClanStrength(String vampireName, String targetClan) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || host.game() == null) {
                    return value;
                }
                Game game = host.game();
                CombatView combat = game.view().currentCombat().orElse(null);
                if (combat == null || !combat.isCombatant(host.id())) {
                    return value;
                }
                UUID oppId = combat.opposingMinionId(host.id());
                if (oppId == null || !game.hasView(oppId)) {
                    return value;
                }
                View opp = game.getView(oppId);
                if (!CardRequirements.isVampire().test(game, opp) || !hasClan(targetClan).test(game, opp)) {
                    return value;
                }
                int base = parseIntSafe(value != null ? value.value() : null, 1);
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), vampireName + " (+1 strength vs " + targetClan + ")");
            }
        };
    }

    /**
     * Shared crypt card helper (controllerBloodHuntBonusVotesTrigger).
     */
public static TriggerDefinitionBuilder controllerBloodHuntBonusVotesTrigger(
            String cardId, String cardName, int bonusVotes) {
        return TriggerDefinitionBuilder.create(cardId + ":blood_hunt_controller_votes")
                .name(cardName + ": Controller Gets +" + bonusVotes + " Votes on Blood Hunt")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(self -> {
                            if (!context.diableristId().filter(self.id()::equals).isPresent()) {
                                return;
                            }
                            UUID ctrlId = self.optionalId(Attributes.CONTROLLER).orElse(null);
                            ReferendumView ref = resolveCandidateReferendum(game, context);
                            if (ctrlId != null && ref != null) {
                                ref.addPlayerBonusVotes(ctrlId, bonusVotes);
                            }
                        }));
    }

    /**
     * Shared crypt card helper (defensiveClanBleedAura).
     */
public static ActionModifier defensiveClanBleedAura(int delta, String... attackerClans) {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && targetPlayer.id().equals(source.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, actingMinion)
                        && CardRequirements.hasAnyClan(attackerClans).test(game, actingMinion)
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (drawTopLibraryCard).
     */
public static void drawTopLibraryCard(PlayerView player) {
        player.reconcile();
        if (player.library().isEmpty()) {
            return;
        }
        CardView top = player.library().stream()
                .min(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)))
                .orElse(player.library().getFirst());
        int nextHandIdx = player.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        top.moveTo(Region.HAND);
        top.set(Attributes.INDEX, nextHandIdx);
        player.reconcile();
    }

/**
     * Builds an innate directed enter-combat action on a vampire targeting any ready minion
     * matching {@code targetPredicate}.
     *
     * @param cardId          vampire KRCG card ID
     * @param actionName      human-readable action name
     * @param bonusStealth    innate stealth bonus on the action (0 or 1)
     * @param bloodCost       blood cost paid by the acting vampire (0 or 1)
     * @param targetPredicate predicate evaluated as {@code (actor, candidateTarget)}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder enterCombatAction(
            String cardId,
            String actionName,
            int bonusStealth,
            int bloodCost,
            BiPredicate<View, View> targetPredicate) {
        Objects.requireNonNull(cardId, "cardId is null");
        Objects.requireNonNull(targetPredicate, "targetPredicate is null");
        String actionId = cardId + ":enter_combat";
        ActionDefinition.Builder actionDef = ActionDefinition.builder(actionId)
                .directed(true)
                .enterCombat()
                .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId))
                .resolveAction((game, action) -> {
                    View actor = action.actingMinion();
                    actor.markUsedThisTurn(actionId);
                    View target = action.targetMinion().orElse(null);
                    if (target == null
                            || !target.isInPlay()
                            || target.isAnyContested()
                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !CardRequirements.isMinion().test(game, target)
                            || !targetPredicate.test(actor, target)) {
                        return;
                    }
                    StandardGameActions.resolveEnterCombatAction(game, action);
                });
        if (bloodCost > 0) {
            actionDef.variableBloodCost((game, action) -> bloodCost);
        }
        if (bonusStealth > 0) {
            actionDef.baseStealth(bonusStealth);
        }
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(actionDef)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return java.util.List.of();
                            }
                            return av.game().views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested())
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                    .filter(v -> !v.id().equals(actor.id()))
                                    .filter(v -> !Objects.equals(actor.controllerId(),
                                            v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> targetPredicate.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire());
        BiPredicate<Game, View> usable = allOf(
                inPhase(Phase.MINION),
                CardRequirements.isActivePlayer(),
                CardRequirements.inWindow(GameWindow.MINION_PHASE_ACTION),
                isReadyAndUnlocked(),
                (game, subject) -> subject != null
                        && !subject.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, subject)
                        && game.view().currentGameAction().isEmpty()
                        && !subject.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && CardRequirements.isMinion().test(game, v)
                        && !v.id().equals(subject.id())
                        && !Objects.equals(subject.controllerId(),
                                v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && targetPredicate.test(subject, v)));
        if (bloodCost > 0) {
            usable = allOf(usable, canPayBlood(bloodCost));
        }
        return builder.usable(usable);
    }

    /**
     * Shared crypt card helper (findHandCardsWithDiscipline).
     */
public static List<UUID> findHandCardsWithDiscipline(Game game, UUID playerId, String disciplineKey) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(disciplineKey) != null && !card.get(disciplineKey).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Shared crypt card helper (findLibraryCardsMatching).
     */
public static List<UUID> findLibraryCardsMatching(
            Game game, UUID playerId, java.util.function.Predicate<CardView> matcher) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(matcher)
                .map(View::id)
                .toList();
    }

    /**
     * Shared crypt card helper (findOtherPlayersReadyByClan).
     */
public static List<UUID> findOtherPlayersReadyByClan(Game game, UUID controllerId, String clan) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !Objects.equals(controllerId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan(clan).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Shared crypt card helper (findRecoverableCardsInAshHeap).
     */
public static List<UUID> findRecoverableCardsInAshHeap(Game game, View provider, String attrKey) {
        String raw = provider.optionalString(attrKey).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        UUID ctrlId = provider.controllerId();
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed);
                if (game.hasView(id)) {
                    View card = game.getView(id);
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrlId.equals(card.optionalId(Attributes.OWNER).orElse(null))) {
                        result.add(id);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Skip malformed token
            }
        }
        return result;
    }

    /**
     * Shared crypt card helper (flatStealth).
     */
public static ActionModifier flatStealth(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (flatVoteBonus).
     */
public static ReferendumModifier flatVoteBonus(int delta) {
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return source.id().equals(minion.id()) ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (forbidBloodHuntWhenDiablerized).
     */
public static TriggerDefinitionBuilder forbidBloodHuntWhenDiablerized(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":no_blood_hunt_when_diablerized")
                .name(cardName + ": No Blood Hunt If Diablerized")
                .onBloodHuntStart()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested())
                        .ifPresent(self -> {
                            if (context.victimId().filter(self.id()::equals).isPresent()) {
                                ReferendumView ref = resolveCandidateReferendum(game, context);
                                if (ref != null) {
                                    ref.cancelBloodHuntStart();
                                }
                            }
                        }));
    }

    /**
     * Shared crypt card helper (grantTimedCombatEffectUse).
     */
public static void grantTimedCombatEffectUse(
            Game game, CombatView combat, String defId, UUID targetId, UUID sourceId, String cardId) {
        CombatEffectView existing = combat.attachedEffects().stream()
                .filter(e -> defId.equals(e.definitionId()))
                .filter(e -> targetId.equals(e.subjectId().orElse(null)))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            existing.set(GRANT_ACTIVE_ATTR, true);
            existing.set(Attributes.USES_REMAINING, 1);
            return;
        }
        CombatEffectDefinition def = game.combatEffectDefinitions().byId(defId);
        CombatEffectView created = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(1)
                .index(combat.nextEffectSequence())
                .subjectId(targetId)
                .sourceCardId(sourceId)
                .cardId(cardId)
                .build();
        created.set(GRANT_ACTIVE_ATTR, true);
        combat.reconcile();
    }

    /**
     * Shared crypt card helper (interceptOnActionKind).
     */
public static ActionModifier interceptOnActionKind(ActionKind kind, int delta) {
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
                return source.id().equals(blocker.id()) && action.actionKind() == kind ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (interceptOnDirected).
     */
public static ActionModifier interceptOnDirected(int delta, boolean requireMerged) {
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

    /**
     * Shared crypt card helper (interceptVsClan).
     */
public static ActionModifier interceptVsClan(int delta, boolean requireVampire, boolean requireOther, String... clans) {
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

    /**
     * Shared crypt card helper (interceptVsSect).
     */
public static ActionModifier interceptVsSect(Sect sect, int delta) {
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

/**
     * Helper predicate checking whether {@code candidate}'s controller is the predator or prey of
     * {@code actor}'s controller.
     *
     * @param actor     acting vampire view
     * @param candidate candidate target minion view
     * @return {@code true} if candidate is controlled by actor's predator or prey
     */
    public static boolean isControlledByPredatorOrPrey(View actor, View candidate) {
        if (actor == null || candidate == null || actor.game() == null) {
            return false;
        }
        UUID actorCtrlId = actor.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID candCtrlId = candidate.optionalId(Attributes.CONTROLLER).orElse(null);
        if (actorCtrlId == null || candCtrlId == null || actorCtrlId.equals(candCtrlId)) {
            return false;
        }
        PlayerView actorCtrl = actor.game().view().player(actorCtrlId);
        UUID preyId = actorCtrl.prey() != null ? actorCtrl.prey().id() : null;
        UUID predId = actorCtrl.predator() != null ? actorCtrl.predator().id() : null;
        return candCtrlId.equals(preyId) || candCtrlId.equals(predId);
    }

    /**
     * Shared crypt card helper (isEquipmentCard).
     */
public static boolean isEquipmentCard(Card card) {
        String type = card != null ? card.get(Card.TYPE) : null;
        return type != null && type.contains("Equipment");
    }

    /**
     * Shared crypt card helper (isSubtype).
     */
public static boolean isSubtype(View v, String expected) {
        String sub = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return expected.equalsIgnoreCase(sub);
    }

    /**
     * Shared crypt card helper (isSuccessful).
     */
public static boolean isSuccessful(TriggerContext context) {
        return context.actionOutcome().orElse(null) == ActionOutcome.SUCCESSFUL;
    }

    /**
     * Shared crypt card helper (isWerewolf).
     */
public static boolean isWerewolf(View minion) {
        if (minion == null) {
            return false;
        }
        String sub = minion.optionalString(Card.SUBTYPE)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        if (sub != null && sub.toLowerCase(Locale.ROOT).contains("werewolf")) {
            return true;
        }
        String name = minion.optionalCard().map(Card::name).orElse("");
        return name != null && name.toLowerCase(Locale.ROOT).contains("werewolf");
    }

    /**
     * Shared crypt card helper (librarySearchToHandAction).
     */
public static GameActionDefinitionBuilder librarySearchToHandAction(
            String actionId,
            String actionName,
            java.util.function.Predicate<CardView> matcher) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(actionName)
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View found = action.optionalId(SEARCH_LIBRARY_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY)
                                    .orElse(null);
                            if (actor == null || found == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            moveLibraryCardToHandAndShuffle(ctrl, found);
                            if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(SEARCH_LIBRARY_CARD)
                        .description("Choose a matching card from your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject()
                                .map(a -> findLibraryCardsMatching(av.game(), a.controllerId(), matcher))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && !findLibraryCardsMatching(game, subject.controllerId(), matcher).isEmpty()));
    }

    /**
     * Shared crypt card helper (meleeWeaponDamageBonus).
     */
public static CombatModifier meleeWeaponDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.weaponType() == WeaponDefinition.WeaponType.MELEE
                        ? delta
                        : 0;
            }
        };
    }

/**
     * Builds a {@code [MERGED]} city {@link AttributeEffect} granting {@code city} on
     * {@link Attributes#CITY} while the advanced vampire is merged and uncontested.
     *
     * @param city the city name associated with the merged Baron, Prince, or Archbishop title
     * @param desc human-readable explanation for the evaluated attribute
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mergedCityEffect(String city, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of("")).alter(city, desc);
            }
        };
    }

/**
     * Builds the {@code [MERGED]} Baron of London title effect for {@code Appolonius} ({@code 200126})
     * or Prince of Lisbon for {@code Masika} ({@code 200951}).
     *
     * @param title merged title granted when {@link Attributes#MERGED} is true
     * @param desc  description label
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect mergedTitleEffect(Title title, String desc) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.TITLE;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return value.alter(title.name(), desc);
            }
        };
    }

    /**
     * Shared crypt card helper (mergedVoteBonus).
     */
public static ReferendumModifier mergedVoteBonus(int delta, boolean requireUncontestedTitle) {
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

    /**
     * Shared crypt card helper (minusOneBloodOrPool).
     */
public static CostModifier.CostDelta minusOneBloodOrPool(CostModifier.CostContext ctx) {
        if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
            return CostModifier.CostDelta.blood(-1);
        }
        if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
            return CostModifier.CostDelta.pool(-1);
        }
        return CostModifier.CostDelta.ZERO;
    }

    /**
     * Shared crypt card helper (moveLibraryCardToHandAndShuffle).
     */
public static void moveLibraryCardToHandAndShuffle(PlayerView ctrl, View card) {
        int nextHandIndex = ctrl.hand().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, -1))
                .max()
                .orElse(-1) + 1;
        card.moveTo(Region.HAND);
        card.set(Attributes.INDEX, nextHandIndex);
        shuffleLibrary(ctrl);
    }

/**
     * Reusable factory for once-per-action "burn 1 blood to get +1 bleed" abilities (used by
     * {@code Mina Grotius}, {@code Quentin King III (ADV) [MERGED]}, and {@code Sébastien Goulet}).
     *
     * @param actionId      unique action identifier
     * @param label         human-readable label
     * @param usedActionKey serialized vampire attribute storing the action UUID once used
     * @param requireMerged {@code true} if gated on {@link Attributes#MERGED}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder oncePerActionBurnBloodForBleed(
            String actionId, String label, String usedActionKey, boolean requireMerged) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || (requireMerged && !provider.optionalBoolean(Attributes.MERGED, false))
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || !provider.id().equals(action.actingMinionId())
                            || action.outcome().isPresent()
                            || (action.state() != ActionState.DECLARED
                                    && action.state() != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    && action.state() != ActionState.MODIFY_ACTION
                                    && action.state() != ActionState.SELECT_BLOCKERS
                                    && action.state() != ActionState.BLOCK_ATTEMPT
                                    && action.state() != ActionState.BLOCKS_DECLINED)
                            || !Optional.of(subject.id()).equals(action.impulsePlayerId())) {
                        return false;
                    }
                    return !action.id().toString().equals(provider.optionalString(usedActionKey).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> {
                    ActionView action = game.view().mandatoryCurrentAction();
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(vamp, 1);
                        vamp.set(usedActionKey, action.id().toString());
                        action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        action.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

    /**
     * Shared crypt card helper (opposingCombatant).
     */
public static View opposingCombatant(Game game, View self, TriggerContext context) {
        UUID actingId = context.actingMinionId().orElse(null);
        UUID defendingId = context.defendingMinionId().orElse(null);
        if (actingId == null || defendingId == null) {
            return null;
        }
        UUID oppId;
        if (self.id().equals(actingId)) {
            oppId = defendingId;
        } else if (self.id().equals(defendingId)) {
            oppId = actingId;
        } else {
            return null;
        }
        return game.hasView(oppId) ? game.getView(oppId) : null;
    }

/**
     * Builds the innate optional press combat effect for vampires that get 1 optional press each
     * combat (e.g. {@code Charles Delmare} {@code 201513}).
     *
     * @param cardId vampire KRCG card ID
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder optionalPressEachCombat(String cardId) {
        return CombatEffectDefinition.builder(cardId + ":combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder(cardId + ":press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

/**
     * Builds a provided directed enter-combat action allowing any vampire of {@code attackerClan}
     * to enter combat with this vampire (e.g. {@code Huang, Blood Cultist}, {@code Margarite}).
     *
     * @param cardId       target vampire's KRCG card ID
     * @param vampName     target vampire's name
     * @param attackerClan clan allowed to rush this vampire
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder othersCanEnterCombatAction(
            String cardId, String vampName, String attackerClan) {
        String actionId = cardId + ":rushed_by_" + attackerClan.toLowerCase().replace(' ', '_');
        return GameActionDefinitionBuilder.create(actionId)
                .name("Enter Combat with " + vampName)
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .requiredClan(attackerClan)
                        .resolveAction((game, action) -> {
                            action.actingMinion().markUsedThisTurn(actionId);
                            UUID targetId = action.optionalId(Attributes.PROVIDER)
                                    .or(() -> action.optionalId(Attributes.SOURCE_CARD))
                                    .orElse(null);
                            if (targetId != null) {
                                action.set(Attributes.TARGET_MINION, targetId);
                            }
                            StandardGameActions.resolveEnterCombatAction(game, action);
                        })
                        .onBlocked((game, action, blocker) -> action.actingMinion().markUsedThisTurn(actionId)))
                .assignable(allOf(isVampire(), hasClan(attackerClan)))
                .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && subject != null
                        && !subject.id().equals(provider.id())
                        && !Objects.equals(subject.controllerId(), provider.controllerId())
                        && !subject.isUsedThisTurn(actionId));
    }

    /**
     * Shared crypt card helper (parseIntSafe).
     */
public static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    /**
     * Shared crypt card helper (parseUuidCsv).
     */
public static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    out.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed tokens
                }
            }
        }
        return out;
    }

    /**
     * Shared crypt card helper (parseUuidList).
     */
public static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        for (String token : raw.split(",")) {
            UUID id = Conversions.toId(token.trim());
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

/**
     * Returns a lightweight marker {@link AttributeEffect} for passive engine-hooked vampires
     * ({@code Dancin' Dana (ADV)}, {@code Justine}, {@code Melissa Barton}) so their special-text
     * implementation is explicitly declared on the {@link Card}.
     *
     * @param attribute marker attribute key (non-colliding informational tag)
     * @param note      human-readable summary
     * @return no-op passive {@link AttributeEffect}
     */
    public static AttributeEffect passiveAbilityMarker(String attribute, String note) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attribute;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }
        };
    }

/**
     * Builds a polling-step ability allowing a ready vampire to burn 1 blood for {@code +1} vote
     * during a non-auto-passing referendum (used by {@code Alfred Benezri (ADV) [MERGED]} and
     * {@code Danielle Diron (ADV)}).
     *
     * @param actionId       unique game action identifier
     * @param label          human-readable action name
     * @param usedRefAttr    serialized vampire attribute storing the referendum UUID once used
     * @param requireMerged  {@code true} if the ability is gated on {@link Attributes#MERGED}
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pollingBurnBloodForVote(
            String actionId, String label, String usedRefAttr, boolean requireMerged) {
        return pollingBurnBloodForVote(actionId, label, usedRefAttr, requireMerged, false);
    }

    /**
     * Builds a polling-step ability allowing a ready vampire to burn 1 blood for {@code +1} vote
     * during a non-auto-passing referendum.
     *
     * @param actionId            unique game action identifier
     * @param label               human-readable action name
     * @param usedRefAttr         serialized vampire attribute storing the referendum UUID once used
     * @param requireMerged       {@code true} if the ability is gated on {@link Attributes#MERGED}
     * @param politicalActionOnly {@code true} if restricted to political action referendums (excluding Blood Hunts)
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder pollingBurnBloodForVote(
            String actionId,
            String label,
            String usedRefAttr,
            boolean requireMerged,
            boolean politicalActionOnly) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, provider)
                            || (requireMerged && !provider.optionalBoolean(Attributes.MERGED, false))
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentWindow() == GameWindow.PAY_COST) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || (politicalActionOnly && ref.isBloodHunt())
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            || !Optional.of(subject.id()).equals(ref.impulsePlayerId())) {
                        return false;
                    }
                    return !ref.id().toString().equals(provider.optionalString(usedRefAttr).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref != null
                            && ref.state() == ReferendumState.POLLING
                            && (!politicalActionOnly || !ref.isBloodHunt())
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !vamp.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, vamp)
                            && vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(vamp, 1);
                        vamp.set(usedRefAttr, ref.id().toString());
                        ref.addMinionBonusVotes(vamp.id(), 1);
                        ref.set(Attributes.CONSECUTIVE_PASSES, 0);
                    }
                }));
    }

/**
     * Builds a once-per-combat prevent-1-damage innate combat effect (used by {@code Omaya}
     * {@code 201079} and {@code Ublo-Satha} {@code 201400}).
     *
     * @param cardId KRCG vampire card ID
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder preventOneDamageEachCombat(String cardId) {
        return CombatEffectDefinition.builder(cardId + ":combat")
                .duration(CombatEffectDuration.COMBAT)
                .preventionSpec(DamagePreventionSpec.builder(cardId + ":prevent")
                        .amount(1)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Shared crypt card helper (punishOpposingVotersTrigger).
     */
public static TriggerDefinitionBuilder punishOpposingVotersTrigger(String cardId, String cardName) {
        return TriggerDefinitionBuilder.create(cardId + ":punish_against_voters")
                .name(cardName + ": Vampires Voting Against Called Referendum Burn 1 Blood")
                .onReferendumResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested())
                        .ifPresent(caller -> {
                            ReferendumView ref = resolveReferendum(game, context);
                            if (ref == null || !context.wasTallied() || ref.isBloodHunt()
                                    || ref.callingMinionId().filter(caller.id()::equals).isEmpty()) {
                                return;
                            }
                            java.util.stream.Stream<UUID> againstVotes = ref.castVotes().stream()
                                    .filter(cv -> cv.side() == VoteSide.AGAINST && cv.sourceId() != null)
                                    .map(ReferendumView.CastVote::sourceId);
                            java.util.stream.Stream<UUID> againstBallots = ref.castBallots().stream()
                                    .filter(cb -> cb.side() == VoteSide.AGAINST && cb.minionId() != null)
                                    .map(ReferendumView.CastBallotEntry::minionId);
                            java.util.stream.Stream.concat(againstVotes, againstBallots)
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

    /**
     * Shared crypt card helper (rangedStrikeDamageBonus).
     */
public static CombatModifier rangedStrikeDamageBonus(int delta) {
        return new CombatModifier() {
            @Override
            public int weaponStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, WeaponDefinition weapon) {
                return source.id().equals(striker.id())
                        && weapon.strike().allowedRanges().contains(CombatRange.LONG)
                        ? delta
                        : 0;
            }

            @Override
            public int effectStrikeDamageDelta(
                    Game game, CombatView combat, View source, View striker, StrikeDefinition strikeDef) {
                return source.id().equals(striker.id())
                        && strikeDef.allowedRanges().contains(CombatRange.LONG)
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (readyOpponentNotReadyFlagTrigger).
     */
    public static TriggerDefinitionBuilder readyOpponentNotReadyFlagTrigger(
            String cardId, String cardName, String flagAttr, boolean requireSelfReady) {
        return readyOpponentNotReadyFlagTrigger(cardId, cardName, flagAttr, requireSelfReady, false);
    }

    /**
     * Shared crypt card helper (readyOpponentNotReadyFlagTrigger) with optional locked requirement.
     *
     * @param cardId            vampire KRCG card ID
     * @param cardName          vampire display name
     * @param flagAttr          attribute key set when opposing minion is no longer ready
     * @param requireSelfReady  {@code true} to require self in {@link Region#READY}
     * @param requireSelfLocked {@code true} to require self to currently be locked
     * @return configured trigger builder
     */
    public static TriggerDefinitionBuilder readyOpponentNotReadyFlagTrigger(
            String cardId, String cardName, String flagAttr, boolean requireSelfReady, boolean requireSelfLocked) {
        return TriggerDefinitionBuilder.create(cardId + ":post_combat_opponent_not_ready")
                .name(cardName + ": Arm Post-Combat Ability When Opposing Minion Leaves Ready")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && (requireSelfReady
                                        ? v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        : v.isInPlay())
                                && (!requireSelfLocked || v.optionalBoolean(Attributes.LOCKED, false)))
                        .ifPresent(self -> {
                            View opp = opposingCombatant(game, self, context);
                            if (opp != null
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                self.set(flagAttr, true);
                            }
                        }));
    }

    /**
     * Removes a vampire's title, burning any attached cards that grant {@link Attributes#TITLE}
     * effects before clearing {@link Attributes#TITLE}, {@link Attributes#CITY}, and
     * {@link Attributes#CONTESTED_TITLE}.
     *
     * @param game   active game instance
     * @param target vampire whose title is removed
     */
    public static void removeTitleAndAttachedTitleCards(Game game, View target) {
        if (game == null || target == null) {
            return;
        }
        target.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.providedAttributeEffects(target).stream()
                                .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> att.burn(Region.ASH_HEAP));
        target.set(Attributes.TITLE, "");
        target.set(Attributes.CITY, "");
        target.set(Attributes.CONTESTED_TITLE, false);
        game.reconcile();
    }

    /**
     * Shared crypt card helper (readyRematchTargetTrigger).
     */
public static TriggerDefinitionBuilder readyRematchTargetTrigger(String cardId, String cardName, String targetAttr) {
        return TriggerDefinitionBuilder.create(cardId + ":post_combat_rematch")
                .name(cardName + ": Arm Rematch Target After Combat")
                .onCombatEnd()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> !v.isContested()
                                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .ifPresent(self -> {
                            View opp = opposingCombatant(game, self, context);
                            if (opp != null
                                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                self.set(targetAttr, opp.id());
                            }
                        }));
    }

    /**
     * Shared crypt card helper (recordBleedTargetPlayerTrigger).
     */
public static TriggerDefinitionBuilder recordBleedTargetPlayerTrigger(
            String cardId, String cardName, String targetAttrKey) {
        return TriggerDefinitionBuilder.create(cardId + ":record_bleed_target")
                .name(cardName + ": Record Bled Methuselah After Successful Bleed")
                .onActionResolved()
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, v))
                        .ifPresent(actor -> {
                            ActionView action = resolveAction(game, context);
                            if (isSuccessful(context) && action != null
                                    && actor.id().equals(action.actingMinionId())
                                    && action.actionKind() == ActionKind.BLEED
                                    && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 0) {
                                action.effectiveTargetPlayerId()
                                        .ifPresent(targetPid -> actor.set(targetAttrKey, targetPid));
                            }
                        }));
    }

    /**
     * Shared crypt card helper (recordUsage).
     */
public static void recordUsage(Game game, View subject, String key, UsageLimit limit) {
        switch (limit) {
            case UNLIMITED -> { }
            case ONCE_PER_TURN -> subject.markUsedThisTurn(key);
            case ONCE_PER_ACTION -> {
                if (game.view().currentReferendum().isPresent()) {
                    subject.set("usedAction:" + key, game.view().currentReferendum().orElseThrow().id().toString());
                } else {
                    game.view().currentAction()
                            .ifPresent(a -> subject.set("usedAction:" + key, a.id().toString()));
                }
            }
        }
    }

    /**
     * Shared crypt card helper (resolveAction).
     */
public static ActionView resolveAction(Game game, TriggerContext context) {
        return context.actionViewId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .orElse(null);
    }

    /**
     * Shared crypt card helper (resolveBlocker).
     */
public static View resolveBlocker(Game game, TriggerContext context) {
        return context.blockerId()
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
    }

    /**
     * Shared crypt card helper (resolveCandidateReferendum).
     */
public static ReferendumView resolveCandidateReferendum(Game game, TriggerContext context) {
        UUID refId = context.subjectId();
        if (refId == null || !game.hasView(refId)) {
            return null;
        }
        return game.getView(refId) instanceof ReferendumView ref ? ref : null;
    }

    /**
     * Shared crypt card helper (resolveCombat).
     */
public static CombatView resolveCombat(Game game, TriggerContext context) {
        UUID combatId = context.combatId().orElse(null);
        if (combatId == null || !game.hasView(combatId)) {
            return null;
        }
        return game.getView(combatId) instanceof CombatView cv ? cv : null;
    }

    /**
     * Shared crypt card helper (resolvePlayedCard).
     */
public static Card resolvePlayedCard(Game game, TriggerContext context) {
        return context.sourceCardDefId()
                .map(defId -> game.cards().byId(defId))
                .orElse(null);
    }

    /**
     * Shared crypt card helper (resolveReferendum).
     */
public static ReferendumView resolveReferendum(Game game, TriggerContext context) {
        UUID refId = context.subjectId();
        if (refId == null || !game.hasView(refId)) {
            return null;
        }
        return game.getView(refId) instanceof ReferendumView ref ? ref : null;
    }

    /**
     * Shared crypt card helper (resolveStrikeCard).
     */
public static Card resolveStrikeCard(Game game, View source, String strikeId) {
        Card card = null;
        if (source != null) {
            card = source.optionalCard()
                    .or(() -> source.optionalString(Attributes.CARD_ID).map(id -> safeCardById(game, id)))
                    .or(() -> source.optionalId(Attributes.SOURCE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .flatMap(View::optionalCard))
                    .orElse(null);
        }
        if (card == null && strikeId != null && !strikeId.isBlank()) {
            int colon = strikeId.indexOf(':');
            String prefix = colon > 0 ? strikeId.substring(0, colon) : strikeId;
            card = safeCardById(game, prefix);
        }
        return card;
    }

/**
     * Reusable factory for once-per-round "burn 1 blood to treat aggravated damage as normal for
     * the current round" (used by {@code Jalan-Aajav} {@code 200667} and {@code Karsh}
     * {@code 200757}).
     *
     * @param actionId unique action identifier
     * @param label    human-readable label
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder roundTreatAggravatedAsNormal(String actionId, String label) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                            || game.view().currentGameAction().isPresent()) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || combat.step() == CombatStep.END_OF_COMBAT) {
                        return false;
                    }
                    if (combat.step() != CombatStep.RESOLVE_STRIKES
                            && combat.impulsePlayerId().filter(subject.id()::equals).isEmpty()) {
                        return false;
                    }
                    return combat.attachedEffects().stream().noneMatch(e ->
                            StandardGameActions.ROUND_TREAT_AGGRAVATED_AS_NORMAL.equals(e.definition().id())
                                    && provider.id().equals(e.subjectId().orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(vamp, 1);
                        combat.attachEffect(
                                StandardGameActions.ROUND_TREAT_AGGRAVATED_AS_NORMAL,
                                vamp.id(),
                                vamp.id(),
                                vamp.optionalString(Attributes.CARD_ID).orElse(null));
                    }
                }));
    }

    /**
     * Reusable factory for once-per-round "burn 1 blood to make hand strike damage aggravated
     * this round" obeying {@code [RTR 19960112]} (usable before strike resolution including after
     * both strikes are chosen, via {@code .preStrikeResolutionUse()}, isolated from combat-card
     * cost modifiers). Used by {@code Janey Pickman} ({@code 200673}) and {@code Jean Lisle}
     * ({@code 200685}).
     *
     * @param actionId unique action identifier
     * @param label    human-readable action label
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder preStrikeAggravatedHandAction(String actionId, String label) {
        return GameActionDefinitionBuilder.create(actionId)
                .name(label)
                .use()
                .allowOutOfTurn()
                .preStrikeResolutionUse()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentGameAction().isPresent()
                            || game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || !Optional.of(subject.id()).equals(combat.impulsePlayerId())) {
                        return false;
                    }
                    boolean validStep = combat.step() == CombatStep.BEFORE_RANGE
                            || combat.step() == CombatStep.DETERMINE_RANGE
                            || combat.step() == CombatStep.BEFORE_STRIKES
                            || combat.step() == CombatStep.CHOOSE_STRIKES
                            || (combat.step() == CombatStep.RESOLVE_STRIKES
                                    && combat.actingDeclaredStrike().isPresent()
                                    && combat.defendingDeclaredStrike().isPresent());
                    if (!validStep) {
                        return false;
                    }
                    return !provider.isUsedInCombatRound(actionId);
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> {
                    CombatView combat = game.view().mandatoryCurrentCombat();
                    if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1
                            && !vamp.isUsedInCombatRound(actionId)) {
                        StandardGameActions.payBlood(vamp, 1);
                        vamp.markUsedInCombatRound(actionId);
                        combat.attachEffect(
                                StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                vamp.id(),
                                vamp.id(),
                                vamp.optionalString(Attributes.CARD_ID).orElse(null));
                    }
                }));
    }

    /**
     * Reusable {@link CostModifier} reducing the pool or blood cost of recruiting an Ally or
     * employing a Retainer by {@code amount} (defaulting to pool when both or pool-only, or blood
     * when blood-only, covering both base and variable costs and excluding in-play permanent
     * activations). Used by {@code Jibade el-Bahrawi} ({@code 200703}) and
     * {@code Joshua Tarnopolski} ({@code 200726}).
     *
     * @param amount positive cost reduction
     * @return configured {@link CostModifier}
     */
    public static CostModifier allyRetainerCostDiscount(int amount) {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                if (source == null || source.isContested() || context.payingMinion() == null
                        || !source.id().equals(context.payingMinion().id())
                        || context.card() == null
                        || context.actionType() != GameActionType.ACTION
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                    return CostDelta.ZERO;
                }
                boolean isAllyOrRetainer = context.card().isAlly()
                        || "Retainer".equalsIgnoreCase(context.card().get(Card.TYPE));
                if (!isAllyOrRetainer) {
                    return CostDelta.ZERO;
                }
                int totalPool = context.basePoolCost() + context.variablePoolCost();
                int totalBlood = context.baseBloodCost() + context.variableBloodCost();
                if (totalPool > 0) {
                    return CostDelta.pool(-amount);
                }
                if (totalBlood > 0) {
                    return CostDelta.blood(-amount);
                }
                return CostDelta.ZERO;
            }
        };
    }

    /**
     * Shared crypt card helper (safeCardById).
     */
public static Card safeCardById(Game game, String id) {
        if (game == null || id == null || id.isBlank()) {
            return null;
        }
        try {
            return game.cards().byId(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

/**
     * Builds a {@link CostModifier} reducing the blood cost of cards requiring {@code disciplineCode}
     * by 1 for the vampire identified by {@code cardId} (optionally restricted to combat cards).
     *
     * @param cardId         vampire KRCG card ID
     * @param disciplineCode 3-letter discipline code (e.g. {@code "pro"})
     * @param combatOnly     {@code true} to apply only to combat cards
     * @return configured {@link CostModifier}
     */
    public static CostModifier selfDisciplineCostMinusOne(
            String cardId, String disciplineCode, boolean combatOnly) {
        String discName = DisciplineHelper.toDiscipline(disciplineCode);
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return evaluate(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                return evaluate(source, ctx);
            }

            private CostDelta evaluate(View source, CostContext ctx) {
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || (ctx.game() != null && CombatModifier.isPermanentSuppressed(ctx.game(), source))
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || (ctx.game() != null && CombatModifier.isPermanentSuppressed(ctx.game(), ctx.payingMinion()))
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !cardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (combatOnly && ctx.actionType() != GameActionType.COMBAT
                        && !"Combat".equalsIgnoreCase(ctx.card().get(net.vekn.vtes.cards.Card.TYPE))) {
                    return CostDelta.ZERO;
                }
                if (ctx.card().get(discName) == null) {
                    return CostDelta.ZERO;
                }
                if (ctx.game() != null) {
                    if (ctx.game().view().currentGameAction().isPresent()) {
                        net.vekn.vtes.views.GameActionView activeGa = ctx.game().view().currentGameAction().get();
                        String activeCardId = activeGa.definition().cardId()
                                .or(() -> activeGa.provider().flatMap(p -> p.optionalString(Attributes.CARD_ID)))
                                .orElse(null);
                        if (ctx.card().id().equals(activeCardId)) {
                            List<String> reqDiscs = activeGa.definition().requiredDisciplines();
                            if (reqDiscs.stream().noneMatch(d -> discName.equalsIgnoreCase(DisciplineHelper.toDiscipline(d))
                                    || discName.equalsIgnoreCase(d))) {
                                return CostDelta.ZERO;
                            }
                        }
                    } else if (ctx.actionType() == GameActionType.ACTION
                            && ctx.game().view().currentAction().isPresent()) {
                        ActionView currentAct = ctx.game().view().currentAction().get();
                        if (ctx.payingMinion().id().equals(currentAct.actingMinionId())) {
                            List<String> reqDiscs = currentAct.effectDisciplines();
                            if (!reqDiscs.isEmpty() && reqDiscs.stream()
                                    .noneMatch(d -> discName.equalsIgnoreCase(DisciplineHelper.toDiscipline(d))
                                            || discName.equalsIgnoreCase(d))) {
                                return CostDelta.ZERO;
                            }
                        }
                    }
                }
                return CostDelta.blood(-1);
            }
        };
    }

    /**
     * Shared crypt card helper: adds {@code bloodDelta} (positive surcharge or negative discount)
     * to cards requiring {@code discName} played by {@code cardId} while ready and uncontested.
     *
     * @param cardId     vampire KRCG card ID
     * @param discName   discipline full name or 3-letter code
     * @param bloodDelta signed blood cost delta
     * @return configured {@link CostModifier}
     */
    public static CostModifier selfDisciplineBloodDelta(String cardId, String discName, int bloodDelta) {
        String canonical = discName.length() == 3 ? DisciplineHelper.toDiscipline(discName) : discName;
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return evaluate(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                return evaluate(source, ctx);
            }

            private CostDelta evaluate(View source, CostContext ctx) {
                if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                        || ctx.actionType() == GameActionType.USE) {
                    return CostDelta.ZERO;
                }
                if (source != null) {
                    if (source.isAnyContested()
                            || source.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || !source.id().equals(ctx.payingMinion().id())) {
                        return CostDelta.ZERO;
                    }
                } else if (ctx.payingMinion().isAnyContested()
                        || ctx.payingMinion().optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                        || !cardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                    return CostDelta.ZERO;
                }
                if (ctx.card().get(canonical) == null) {
                    return CostDelta.ZERO;
                }
                if (ctx.game() != null) {
                    if (ctx.game().view().currentGameAction().isPresent()) {
                        net.vekn.vtes.views.GameActionView activeGa = ctx.game().view().currentGameAction().get();
                        String activeCardId = activeGa.definition().cardId()
                                .or(() -> activeGa.provider().flatMap(p -> p.optionalString(Attributes.CARD_ID)))
                                .orElse(null);
                        if (ctx.card().id().equals(activeCardId)) {
                            List<String> reqDiscs = activeGa.definition().requiredDisciplines();
                            if (reqDiscs.stream().noneMatch(d -> canonical.equalsIgnoreCase(DisciplineHelper.toDiscipline(d))
                                    || canonical.equalsIgnoreCase(d))) {
                                return CostDelta.ZERO;
                            }
                        }
                    } else if (ctx.actionType() == GameActionType.ACTION
                            && ctx.game().view().currentAction().isPresent()) {
                        ActionView currentAct = ctx.game().view().currentAction().get();
                        if (ctx.payingMinion().id().equals(currentAct.actingMinionId())) {
                            List<String> reqDiscs = currentAct.effectDisciplines();
                            if (!reqDiscs.isEmpty() && reqDiscs.stream()
                                    .noneMatch(d -> canonical.equalsIgnoreCase(DisciplineHelper.toDiscipline(d))
                                            || canonical.equalsIgnoreCase(d))) {
                                return CostDelta.ZERO;
                            }
                        }
                    }
                }
                return CostDelta.blood(bloodDelta);
            }
        };
    }

    /**
     * Shared crypt card helper (shuffleLibrary).
     */
public static void shuffleLibrary(PlayerView player) {
        player.reconcile();
        List<CardView> cards = new ArrayList<>(player.library());
        if (cards.size() > 1) {
            Collections.shuffle(cards);
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
        }
    }

    /**
     * Shared crypt card helper (standardHuntStealth).
     */
public static ActionModifier standardHuntStealth(int delta) {
        return stealthOnActionKind(ActionKind.HUNT, delta);
    }

    /**
     * Shared crypt card helper (stealthOnActionDefinition).
     */
public static ActionModifier stealthOnActionDefinition(String actionDefId, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && actionDefId.equals(action.actionDefinitionId())
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (stealthOnActionKind).
     */
public static ActionModifier stealthOnActionKind(ActionKind kind, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id()) && action.actionKind() == kind ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (stealthOnDiscipline).
     */
public static ActionModifier stealthOnDiscipline(String disciplineKey, int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && ActionModifier.actionRequiresDiscipline(game, action, disciplineKey)
                        ? delta
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (stealthOnRecruitOrEmploy).
     */
public static ActionModifier stealthOnRecruitOrEmploy(int delta, boolean strictActionKind) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                if (!source.id().equals(actingMinion.id())) {
                    return 0;
                }
                boolean match = strictActionKind
                        ? (action.actionKind() == ActionKind.EMPLOY || action.actionKind() == ActionKind.RECRUIT)
                        : ActionModifier.isRecruitOrEmployAction(game, action);
                return match ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (stealthOnUndirected).
     */
public static ActionModifier stealthOnUndirected(int delta) {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return source.id().equals(actingMinion.id())
                        && source.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !action.isDirected() ? delta : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (strengthVsCamarillaVampire).
     */
    public static AttributeEffect strengthVsCamarillaVampire(String cardName) {
        return combatStrengthDelta(1, "+1 strength vs Camarilla vampire (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && opp.enumValue(Attributes.SECT, Sect.class, null).value() == Sect.CAMARILLA);
    }

    /**
     * Shared crypt card helper (strengthVsClan).
     */
public static AttributeEffect strengthVsClan(int delta, String cardName, String... clans) {
        String sign = delta > 0 ? "+" + delta : String.valueOf(delta);
        return combatStrengthDelta(delta, sign + " strength (" + cardName + ")",
                (game, combat, self, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.hasAnyClan(clans).test(game, opp));
    }

    private static boolean isVidalActive(View subject) {
        return subject != null
                && !subject.isAnyContested()
                && (subject.game() == null || !CombatModifier.isPermanentSuppressed(subject.game(), subject))
                && "201446".equals(subject.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * any title requirement.
     *
     * @param subject minion view
     * @return {@code true} if Vidal is actively meeting a title
     */
    public static boolean vidalMeetsAnyTitle(View subject) {
        if (!isVidalActive(subject)) {
            return false;
        }
        return subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("").startsWith("title:");
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified clan requirement.
     *
     * @param subject minion view
     * @param clan    required clan name
     * @return {@code true} if Vidal is actively meeting {@code clan}
     */
    public static boolean vidalMeetsClan(View subject, String clan) {
        if (clan == null || !isVidalActive(subject)) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        if (!active.startsWith("clan:")) {
            return false;
        }
        return CardRequirements.clansMatch(active.substring("clan:".length()), clan);
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified sect requirement (directly or via an active title's underlying sect).
     *
     * @param subject minion view
     * @param sect    required sect
     * @return {@code true} if Vidal is actively meeting {@code sect}
     */
    public static boolean vidalMeetsSect(View subject, Sect sect) {
        if (sect == null || !isVidalActive(subject)) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        if (active.equalsIgnoreCase("sect:" + sect.name())) {
            return true;
        }
        if (active.startsWith("title:") && !"title:VOTES_GENERIC".equals(active)) {
            try {
                Title t = Title.valueOf(active.substring("title:".length()));
                return t.sect() == sect;
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }
        return false;
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified title requirement.
     *
     * @param subject minion view
     * @param title   required title
     * @return {@code true} if Vidal is actively meeting {@code title}
     */
    public static boolean vidalMeetsTitle(View subject, Title title) {
        if (title == null || !isVidalActive(subject)) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        if ("title:VOTES_GENERIC".equals(active)) {
            return title == Title.VOTES_1 || title == Title.VOTES_2;
        }
        return ("title:" + title.name()).equals(active);
    }

    /**
     * Tests whether {@code subject} is {@code Vidal Jarbeaux} ({@code 201446}) currently meeting
     * the specified non-infernal vampire trait requirement.
     *
     * @param subject        minion view
     * @param traitAttribute trait attribute key (e.g. {@code "blackHand"}, {@code "redList"})
     * @return {@code true} if Vidal is actively meeting {@code traitAttribute}
     */
    public static boolean vidalMeetsTrait(View subject, String traitAttribute) {
        if (traitAttribute == null || "infernal".equalsIgnoreCase(traitAttribute)
                || !isVidalActive(subject)) {
            return false;
        }
        String active = subject.optionalString(VIDAL_ACTIVE_REQUIREMENT).orElse("");
        if ("trait:slave".equalsIgnoreCase(active)
                && ("slave".equalsIgnoreCase(traitAttribute)
                        || Card.SLAVE_CLAN.equalsIgnoreCase(traitAttribute))) {
            return true;
        }
        return ("trait:" + traitAttribute).equalsIgnoreCase(active);
    }

    /**
     * Shared crypt card helper (withinUsageLimit).
     */
public static BiPredicate<Game, View> withinUsageLimit(String key, UsageLimit limit) {
        return switch (limit) {
            case UNLIMITED -> (game, subject) -> true;
            case ONCE_PER_TURN -> (game, subject) -> subject != null && !subject.isUsedThisTurn(key);
            case ONCE_PER_ACTION -> (game, subject) -> {
                if (game == null || subject == null) {
                    return false;
                }
                String lastUsed = subject.optionalString("usedAction:" + key).orElse(null);
                return game.view().currentReferendum()
                        .map(r -> !r.id().toString().equals(lastUsed))
                        .orElseGet(() -> game.view().currentAction()
                                .map(ActionView::id)
                                .map(id -> !id.toString().equals(lastUsed))
                                .orElse(false));
            };
        };
    }

    /**
     * Shared crypt card helper (youngerBlockersAttemptBloodCost).
     */
public static ActionModifier youngerBlockersAttemptBloodCost(int cost) {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodCost(
                    Game game, ActionView action, View source, View actor, View blocker) {
                return actor != null && source.id().equals(actor.id())
                        && CardRequirements.isVampire().test(game, blocker)
                        && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                < actor.integerValue(Attributes.CAPACITY, 0).value()
                        ? cost
                        : 0;
            }
        };
    }

    /**
     * Shared crypt card helper (youngerSectBlockerInterceptDelta).
     */
public static ActionModifier youngerSectBlockerInterceptDelta(Sect sect, int delta) {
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
}
