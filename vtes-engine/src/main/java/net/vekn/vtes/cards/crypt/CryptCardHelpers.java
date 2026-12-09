package net.vekn.vtes.cards.crypt;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.VampireWave10AFactories;
import net.vekn.vtes.effects.VampireWave10CFactories;
import net.vekn.vtes.effects.VampireWave10IFactories;
import net.vekn.vtes.effects.VampireWave11BFactories;
import net.vekn.vtes.effects.VampireWave11FFactories;
import net.vekn.vtes.effects.VampireWave11GFactories;
import net.vekn.vtes.effects.VampireWave12CFactories;
import net.vekn.vtes.effects.VampireWave12DFactories;
import net.vekn.vtes.effects.VampireWave12EFactories;
import net.vekn.vtes.effects.VampireWave9FFactories;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;

/**
 * Shared helper methods and attribute keys used by crypt card registrations in
 * {@code net.vekn.vtes.cards.crypt}.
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
                .assignable(CardRequirements.isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null || provider.isContested()
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || subject == null || !provider.controllerId().equals(subject.id())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum()
                            .filter(r -> r.state() == ReferendumState.POLLING)
                            .orElse(null);
                    if (ref == null || ref.hasUsedPollingAbility(provider.id(), actionId)) {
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
                            .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                            .orElse(null);
                    int bonus = 1;
                    if (discarded != null) {
                        boolean isPoliticalCard = discarded.optionalCard()
                                .map(c -> "Political Action".equals(c.get(Card.TYPE)))
                                .orElse(false);
                        if (isPoliticalCard && StandardGameActions.hasInPlayVampire(game, playerId, "201616")) {
                            bonus = 2;
                        }
                        discarded.moveTo(Region.ASH_HEAP);
                    }
                    int totalBonus = bonus;
                    game.view().currentReferendum().ifPresent(ref -> {
                        ref.addPlayerBonusVotes(playerId, totalBonus);
                        ref.markPollingAbilityUsed(provider.id(), actionId);
                    });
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
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attr;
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
        return ctx -> {
            if (ctx == null || ctx.payingMinion() == null || ctx.card() == null
                    || !ctx.payingMinion().isInPlay() || ctx.payingMinion().isContested()
                    || !vampireCardId.equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if ((!"Ally".equals(type) && !"Retainer".equals(type)) || !cardFilter.test(ctx.card())) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    static long readyMinionCount(PlayerView player) {
        if (player == null || player.game() == null) {
            return 0;
        }
        return player.game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && player.id().equals(v.controllerId()))
                .count();
    }

    static long countControlledLocations(PlayerView player) {
        if (player == null || player.game() == null) {
            return 0;
        }
        return player.game().views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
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
        return minion.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return "Wraith".equalsIgnoreCase(sub) || "Zombie".equalsIgnoreCase(sub);
                })
                .orElse(false);
    }

    static boolean isHopeBleedUsable(View provider, View subject, Game game) {
        if (provider == null || !provider.isInPlay() || provider.isContested()
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                || subject == null || !subject.id().equals(provider.controllerId())) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        return action != null
                && action.actionKind() == ActionKind.BLEED
                && provider.id().equals(action.actingMinionId())
                && action.outcome().isEmpty()
                && action.state() != ActionState.IN_COMBAT
                && action.state() != ActionState.POST_BLOCK
                && action.state() != ActionState.POST_ACTION;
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

    static boolean requiresAnyDiscipline(Card card) {
        return card != null && Disciplines.ALL.stream().anyMatch(d -> card.get(d) != null);
    }

    static DamagePacket findOpikunTargetPacket(Game game, CombatView combat, UUID playerId) {
        return combat.pendingDamagePackets().stream()
                .filter(p -> p.remaining() > 0
                        && !p.unpreventable()
                        && p.damageType() == DamageType.NORMAL
                        && p.sourceKind() == DamageSourceKind.MINION)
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
                .map(c -> "Retainer".equals(c.get(Card.TYPE)) && "Animal".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
        if (!isAnimalRetainer) {
            return false;
        }
        return view.optionalId(Attributes.ATTACHED_TO)
                .flatMap(hostId -> game.views().filter(h -> hostId.equals(h.id())).findFirst())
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
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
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
                        .filter(View::isInPlay)
                        .filter(v -> context.subjectId() != null && context.subjectId().equals(v.ownerId()))
                        .filter(v -> v.optionalBoolean(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, false))
                        .ifPresent(parm -> {
                            UUID ownerId = parm.ownerId();
                            parm.set(Attributes.CONTROLLER, ownerId);
                            parm.set(VampireWave12EFactories.PARMENIDES_RETURN_ON_UNLOCK, (String) null);
                            game.view().player(ownerId).reconcile();
                        }));
    }

    static TriggerDefinitionBuilder christopherClearMarkedMinionTrigger() {
        return TriggerDefinitionBuilder.create("200274:clear_marked")
                .name("Christopher Houghton: Clear Previously Marked Minion")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .ifPresent(v -> v.set(VampireWave10AFactories.CHRISTOPHER_MARKED_MINION, (UUID) null)));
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
                            int forced = ozzy.optionalInteger(VampireWave10CFactories.OZZY_FORCED_ROLL, 0);
                            int roll = (forced >= 1 && forced <= 6)
                                    ? forced
                                    : (1 + ThreadLocalRandom.current().nextInt(6));
                            ozzy.set(VampireWave10CFactories.OZZY_DIE_RESULT, roll);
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
                                && !v.isContested())
                        .ifPresent(rosa -> {
                            PlayerView ctrl = game.view().player(rosa.controllerId());
                            boolean hasOtherReadyRegent = ctrl.controlledPermanents().stream()
                                    .anyMatch(other -> !other.id().equals(rosa.id())
                                            && other.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !other.isContested()
                                            && CardRequirements.isVampire().test(game, other)
                                            && !other.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                            && other.enumValue(Attributes.TITLE, Title.class, null).value() == Title.REGENT);
                            if (hasOtherReadyRegent) {
                                StandardGameActions.gainBloodCapped(rosa, 1);
                            }
                        }));
    }

    static TriggerDefinitionBuilder arikaPreyLocationsTaxTrigger() {
        return TriggerDefinitionBuilder.create("200135:prey_locations_tax")
                .name("Arika: Prey Pays 1 Pool or Burns Each Location")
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
                            activePlayer.controlledPermanents().stream()
                                    .filter(View::isInPlay)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                    .toList()
                                    .forEach(loc -> {
                                        boolean preferBurn = loc.optionalBoolean(
                                                VampireWave11BFactories.ARIKA_PREFER_BURN, false);
                                        if (preferBurn || activePlayer.pool() < 1) {
                                            loc.burn(Region.ASH_HEAP);
                                        } else {
                                            StandardGameActions.payPool(game, activePlayer, 1);
                                        }
                                    });
                        }));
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
                            activePlayer.set(VampireWave12DFactories.LEANDRO_CHOICE_PENDING, true);
                        }));
    }

    static TriggerDefinitionBuilder wilhelmContestedTitleSurchargeTrigger() {
        return TriggerDefinitionBuilder.create("201468:contested_title_surcharge")
                .name("Wilhelm Waldburg: Extra Contest Cost for Berlin Prince")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                        .ifPresent(wilhelm -> {
                            if (context.subjectId() == null) {
                                return;
                            }
                            PlayerView activePlayer = game.view().player(context.subjectId());
                            activePlayer.controlledPermanents().stream()
                                    .filter(v -> v.isInPlay() && !v.isContested())
                                    .filter(v -> !v.id().equals(wilhelm.id()))
                                    .filter(v -> v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                                    .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                                            && "Berlin".equalsIgnoreCase(v.optionalString(Attributes.CITY).orElse("").trim()))
                                    .toList()
                                    .forEach(other -> {
                                        if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(other, 1);
                                        } else {
                                            other.set(Attributes.TITLE, (String) null);
                                            other.set(Attributes.CITY, (String) null);
                                            other.set(Attributes.CONTESTED_TITLE, false);
                                        }
                                    });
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
                    if (context.wasContested()
                            || (context.combatOpponentId().isEmpty() && game.view().currentCombat().isEmpty())) {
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
                                VampireWave11FFactories.appendUuidToCsv(
                                        ctrlPlayer, VampireWave11FFactories.AUGUSTUS_BURNED_VAMPIRES, burnedId);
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
                            aziz.set(VampireWave11BFactories.AZIZ_STATUS_COUNTERS,
                                    aziz.optionalInteger(VampireWave11BFactories.AZIZ_STATUS_COUNTERS, 0) + 1);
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
                    trigger.source(game).ifPresent(capuchin -> {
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
                            husamettin.set(VampireWave11GFactories.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT,
                                    husamettin.optionalInteger(
                                            VampireWave11GFactories.HUSAMETTIN_DISCIPLINE_SEARCH_COUNT, 0) + 1);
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
                                && !v.isContested())
                        .ifPresent(mina -> {
                            UUID burnedId = context.subjectId();
                            UUID prevCtrl = context.previousControllerId().orElse(null);
                            UUID minaCtrl = mina.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (burnedId == null || burnedId.equals(mina.id())
                                    || !context.wasVampire()
                                    || prevCtrl == null || minaCtrl == null || minaCtrl.equals(prevCtrl)) {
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
                                && !v.isContested())
                        .ifPresent(monty -> {
                            UUID burnedId = context.subjectId();
                            if (burnedId == null || burnedId.equals(monty.id())
                                    || !context.wasVampire()
                                    || !context.burnerId().filter(monty.id()::equals).isPresent()) {
                                return;
                            }
                            context.titleVotes().ifPresent(votes -> monty.set(
                                    VampireWave9FFactories.MONTY_PENDING_TITLE_VOTES, votes));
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
                                            opp.moveTo(Region.TORPOR);
                                        }
                                    }
                                } else {
                                    int life = opp.optionalInteger(Attributes.LIFE, 0) - 4;
                                    if (life <= 0) {
                                        opp.set(Attributes.LIFE, 0);
                                        opp.burn(Region.ASH_HEAP);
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
                        .ifPresent(qufur -> qufur.set(VampireWave12DFactories.QUFUR_RETURN_ELIGIBLE, true)));
    }

    static TriggerDefinitionBuilder unreCombatBurnCounterTrigger() {
        return TriggerDefinitionBuilder.create("201412:combat_burn_trap_counter")
                .name("Unre: Gain Trap Counter on Opposing Minion Burned in Combat")
                .onCardBurned()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .ifPresent(unre -> {
                            if (!context.wasMinion()
                                    || !context.combatOpponentId().filter(unre.id()::equals).isPresent()) {
                                return;
                            }
                            unre.set(VampireWave12CFactories.UNRE_TRAP_COUNTERS,
                                    unre.optionalInteger(VampireWave12CFactories.UNRE_TRAP_COUNTERS, 0) + 1);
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
                            blackhorse.set(VampireWave10IFactories.BLACKHORSE_LAST_DRAWN, drawnId);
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
                                && !v.isContested())
                        .ifPresent(slag -> {
                            UUID drawnId = context.subjectId();
                            if (drawnId == null || !context.isReplacementDraw()
                                    || game.view().currentReferendum().isEmpty()
                                    || !game.hasView(drawnId)) {
                                return;
                            }
                            View drawn = game.getView(drawnId);
                            String drawnName = drawn.optionalCard().map(Card::name).orElse(drawnId.toString());
                            slag.set(VampireWave9FFactories.SLAG_LAST_REVEALED_CARD, drawnId);
                            slag.set(VampireWave9FFactories.SLAG_LAST_REVEALED_NAME, drawnName);
                            slag.optionalId(Attributes.CONTROLLER).ifPresent(slagCtrl ->
                                    game.view().recordActionStatusLog(
                                            slagCtrl,
                                            slag.id(),
                                            "slag_reveal_replacement",
                                            "Slag: referendum replacement revealed",
                                            drawnName));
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
                                && !v.isContested())
                        .ifPresent(yseult -> {
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            if (drawingPlayerId == null
                                    || !context.isReplacementDraw()
                                    || !drawingPlayerId.equals(yseult.controllerId())) {
                                return;
                            }
                            boolean matchedByContext = context.drawCause().orElse(null) == DrawCause.CARD_PLAY_REPLACEMENT
                                    && context.playingMinionId().filter(yseult.id()::equals).isPresent()
                                    && context.sourceCardDefId()
                                            .map(defId -> game.cards().byId(defId))
                                            .map(card -> card.get(Disciplines.MELPOMINEE))
                                            .filter(mel -> !mel.isBlank())
                                            .isPresent();
                            if (matchedByContext
                                    || yseult.optionalBoolean(VampireWave10IFactories.YSEULT_MEL_PLAYED, false)) {
                                yseult.set(VampireWave10IFactories.YSEULT_MEL_PLAYED, (String) null);
                                yseult.set(VampireWave10IFactories.YSEULT_EXTRA_DRAW_READY, true);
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
                            boolean isCombatCard = context.sourceCardDefId()
                                    .map(defId -> game.cards().byId(defId))
                                    .map(card -> card.get(Card.TYPE))
                                    .filter(type -> type.contains("Combat"))
                                    .isPresent();
                            if (isCombatCard) {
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
                    boolean hadFlag = hagar.optionalBoolean(VampireWave9FFactories.HAGAR_DELAYED_DRAW, false);
                    if (hadFlag) {
                        hagar.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, (String) null);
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
                    boolean hadFlag = hagar.optionalBoolean(VampireWave9FFactories.HAGAR_DELAYED_DRAW, false);
                    if (hadFlag) {
                        hagar.set(VampireWave9FFactories.HAGAR_DELAYED_DRAW, (String) null);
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
                if (provider == null || provider.isContested() || !(host instanceof PlayerView target)) {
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
}
