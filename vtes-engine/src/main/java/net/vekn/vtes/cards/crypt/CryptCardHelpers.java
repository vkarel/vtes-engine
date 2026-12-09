package net.vekn.vtes.cards.crypt;

import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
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
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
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
                .replacementDraw()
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
}
