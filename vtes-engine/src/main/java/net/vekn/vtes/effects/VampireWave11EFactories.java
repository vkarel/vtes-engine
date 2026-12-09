package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11E.
 * <p>
 * Covers 20 Group 2 vampires:
 * <ul>
 *   <li>{@code 200631} Imogen (+1 stealth D action: exchange 1 random card from prey's or predator's hand for 1 library card from their ash heap)</li>
 *   <li>{@code 200637} Intisar (unlock phase while holding Edge: give another Methuselah 1 pool to lock a minion they control)</li>
 *   <li>{@code 200648} Ivan Krenyenko (unlock phase: search library for a non-location equipment card and move it to hand)</li>
 *   <li>{@code 200649} Ivan Krenyenko (ADV) (equipment costs 2 fewer blood or pool; MERGED +1 strength)</li>
 *   <li>{@code 200669} Jan Pieterzoon (every Methuselah's hand size reduced by 1 while ready — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200680} Javier Montoya (burns 1 less blood when rescuing from torpor — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200681} Javier Montoya (ADV) (minion phase: burn 1 blood to unlock a younger ready Anarch; MERGED Baron of Barcelona)</li>
 *   <li>{@code 200697} Jerry (master phase: move any amount of blood between Blood Brothers in the Chicago Circle)</li>
 *   <li>{@code 200700} Jessica (ADV) (+1 stealth on political actions via {@link VampireActionRules}; MERGED Archbishop of Brussels)</li>
 *   <li>{@code 200709} Joaquina Amaya (+1 stealth during equip actions — via {@link VampireActionRules})</li>
 *   <li>{@code 200718} Jorge De La Muerte, The Agent (+1 bleed vs Methuselah controlling a ready Sabbat vampire — via {@link VampireActionRules})</li>
 *   <li>{@code 200734} Julia Prima (D action bleed any Methuselah; once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 200735} Julian Sanders (1 optional press each combat)</li>
 *   <li>{@code 200737} Julius (if Julius goes into torpor, burn him — via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200745} Kalinda (+1 stealth D action costing 2 blood to bleed at +1 bleed)</li>
 *   <li>{@code 200751} Kanimana Belghazi (+1 stealth action costing 1 blood to add a research counter; while ready, controller's hand size is +X)</li>
 *   <li>{@code 200760} Kassiym Malikhair (unlock phase: move 1 blood from Kassiym to any ready Pander)</li>
 *   <li>{@code 200769} Kemintiri (+1 bleed and +1 stealth vs controller of a Ventrue via {@link VampireActionRules}; Ventrue can enter combat with her; +1 stealth D enter combat with a Ventrue)</li>
 *   <li>{@code 200771} Kendrick (master phase: look at 1 random card from prey's hand; if political action, prey discards it)</li>
 *   <li>{@code 200778} Khalil Ravana (+1 stealth during diablerie actions — via {@link VampireActionRules})</li>
 * </ul>
 */
public final class VampireWave11EFactories {

    /** Optional serialized card UUID on {@code Imogen} ({@code 200631}) for deterministic hand-card selection in tests. */
    public static final String IMOGEN_FORCED_HAND_CARD = "imogenForcedHandCard";

    /** Argument key storing the ash-heap library card UUID chosen by {@code Imogen} ({@code 200631}). */
    public static final String IMOGEN_ASH_CARD = "imogenAshCard";

    /** Optional serialized card UUID on {@code Kendrick} ({@code 200771}) for deterministic hand-card selection in tests. */
    public static final String KENDRICK_FORCED_CARD = "kendrickForcedCard";

    /** Argument key storing the recipient Blood Brother UUID for {@code Jerry} ({@code 200697}). */
    public static final String JERRY_RECIPIENT_MINION = "jerryRecipientMinion";

    /** Action ID for {@code Kalinda}'s ({@code 200745}) +1 bleed, +1 stealth directed bleed action. */
    public static final String KALINDA_BLEED_ACTION = "200745:bleed_plus_one";

    /** Serialized integer counting research counters placed on {@code Kanimana Belghazi} ({@code 200751}). */
    public static final String KANIMANA_RESEARCH_COUNTERS = "kanimanaResearchCounters";

    private static final Set<String> CHICAGO_CIRCLE_IDS = Set.of("200170", "200697", "200814", "201359", "201378");

    private VampireWave11EFactories() {
    }

    /**
     * Builds the {@code +1} stealth directed hand/ash-heap exchange action of {@code Imogen}
     * ({@code 200631}): exchange 1 random card from prey's or predator's hand with 1 library card
     * from that Methuselah's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder imogenExchangeHandAshAction() {
        String actionId = "200631:exchange_hand_ash";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Imogen: Exchange Prey's or Predator's Hand Card with Ash Heap Library Card (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View imogen = action.actingMinion().orElse(null);
                            UUID targetPlayerId = action.targetPlayerId().orElse(null);
                            UUID ashCardId = action.optionalId(IMOGEN_ASH_CARD).orElse(null);
                            if (imogen == null || targetPlayerId == null || ashCardId == null
                                    || !game.hasView(ashCardId)) {
                                return;
                            }
                            View ashCard = game.getView(ashCardId);
                            if (ashCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            PlayerView targetPlayer = game.view().player(targetPlayerId);
                            if (targetPlayer == null || targetPlayer.isOusted() || targetPlayer.hand().isEmpty()) {
                                return;
                            }
                            List<CardView> hand = targetPlayer.hand();
                            CardView handCard = imogen.optionalId(IMOGEN_FORCED_HAND_CARD)
                                    .flatMap(fid -> hand.stream().filter(c -> fid.equals(c.id())).findFirst())
                                    .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                            imogen.set(IMOGEN_FORCED_HAND_CARD, (UUID) null);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, targetPlayer.hand().size());
                            ashCard.moveTo(Region.HAND);
                            targetPlayer.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .description("Choose your predator or prey")
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View imogen = av.subject().orElse(null);
                            if (imogen == null) {
                                return List.of();
                            }
                            return findImogenEligibleNeighbors(av.game(), imogen.controllerId());
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(IMOGEN_ASH_CARD)
                        .description("Choose a library card from that Methuselah's ash heap to return to their hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> {
                            UUID targetPid = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (targetPid != null) {
                                PlayerView tp = av.game().view().player(targetPid);
                                return tp == null ? List.of() : findLibraryCardsInAshHeap(tp);
                            }
                            View imogen = av.subject().orElse(null);
                            if (imogen == null) {
                                return List.of();
                            }
                            List<UUID> all = new ArrayList<>();
                            for (UUID neighborId : findImogenEligibleNeighbors(av.game(), imogen.controllerId())) {
                                PlayerView np = av.game().view().player(neighborId);
                                if (np != null) {
                                    all.addAll(findLibraryCardsInAshHeap(np));
                                }
                            }
                            return all;
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !findImogenEligibleNeighbors(game, subject.controllerId()).isEmpty()));
    }

    private static List<UUID> findImogenEligibleNeighbors(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<PlayerView> neighbors = new ArrayList<>();
        if (ctrl.prey() != null && !ctrl.prey().isOusted() && !ctrl.prey().id().equals(ctrlId)) {
            neighbors.add(ctrl.prey());
        }
        if (ctrl.predator() != null && !ctrl.predator().isOusted()
                && !ctrl.predator().id().equals(ctrlId)
                && neighbors.stream().noneMatch(p -> p.id().equals(ctrl.predator().id()))) {
            neighbors.add(ctrl.predator());
        }
        List<UUID> out = new ArrayList<>();
        for (PlayerView neighbor : neighbors) {
            if (!neighbor.hand().isEmpty() && !findLibraryCardsInAshHeap(neighbor).isEmpty()) {
                out.add(neighbor.id());
            }
        }
        return out;
    }

    private static List<UUID> findLibraryCardsInAshHeap(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase lock ability of {@code Intisar} ({@code 200637}): if ready and
     * controller holds The Edge during controller's unlock phase, give another Methuselah 1 pool
     * to lock a minion they control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder intisarUnlockPayLock() {
        return GameActionDefinitionBuilder.create("200637:unlock_pay_lock")
                .name("Intisar: Give 1 Pool to Lock Another Methuselah's Minion")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View intisar = av.provider().orElse(null);
                            if (intisar == null) {
                                return List.of();
                            }
                            UUID ctrlId = intisar.controllerId();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> CardRequirements.isMinion().test(av.game(), v))
                                    .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || !subject.id().equals(game.view().activePlayerId())
                            || !provider.controllerId().equals(
                                    game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    if (ctrl == null || ctrl.pool() < 1) {
                        return false;
                    }
                    UUID ctrlId = provider.controllerId();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && CardRequirements.isMinion().test(game, v)
                                    && !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(intisar -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    PlayerView ctrl = game.view().player(intisar.controllerId());
                    if (targetId == null || !game.hasView(targetId) || ctrl == null || ctrl.pool() < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    PlayerView targetCtrl = game.view().player(target.controllerId());
                    StandardGameActions.payPool(game, ctrl, 1);
                    if (targetCtrl != null) {
                        targetCtrl.set(Attributes.POOL, targetCtrl.pool() + 1);
                    }
                    target.set(Attributes.LOCKED, true);
                }));
    }

    /**
     * Builds the unlock-phase library search ability of {@code Ivan Krenyenko} ({@code 200648}):
     * search library for a non-location equipment card, reveal it, move it to hand, and shuffle.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ivanUnlockSearchEquipment() {
        String actionId = "200648:unlock_search_equipment";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ivan Krenyenko: Search Library for a Non-Location Equipment Card")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> {
                            View ivan = av.provider().orElse(null);
                            if (ivan == null) {
                                return List.of();
                            }
                            PlayerView ctrl = av.game().view().player(ivan.controllerId());
                            return ctrl == null ? List.of() : findNonLocationEquipmentInLibrary(ctrl);
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.UNLOCK
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !findNonLocationEquipmentInLibrary(ctrl).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ivan -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(ivan.controllerId());
                    if (cardId == null || !game.hasView(cardId) || ctrl == null) {
                        return;
                    }
                    View equip = game.getView(cardId);
                    equip.moveTo(Region.HAND);
                    ivan.markUsedThisTurn(actionId);
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                }));
    }

    private static List<UUID> findNonLocationEquipmentInLibrary(PlayerView ctrl) {
        return ctrl.library().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)) && !card.isLocation())
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the equipment-cost discount {@link CostModifier} of {@code Ivan Krenyenko (ADV)}
     * ({@code 200649}): equipment costs Ivan 2 fewer blood or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier ivanAdvEquipmentDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null || ctx.payingMinion().isContested()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"200649".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            int bloodDiscount = Math.min(2, ctx.baseBloodCost() + ctx.variableBloodCost());
            int poolDiscount = Math.min(2, ctx.basePoolCost() + ctx.variablePoolCost());
            return new CostModifier.CostDelta(-bloodDiscount, -poolDiscount);
        };
    }

    /**
     * Builds the {@code [MERGED]} {@code +1} strength {@link AttributeEffect} of
     * {@code Ivan Krenyenko (ADV)} ({@code 200649}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect ivanAdvMergedStrength() {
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
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                int base = 1;
                if (value != null && value.value() != null && !value.value().isBlank()) {
                    try {
                        base = Integer.parseInt(value.value().trim());
                    } catch (NumberFormatException ignored) {
                        base = 1;
                    }
                }
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Ivan Krenyenko (ADV) [MERGED: +1 strength]");
            }
        };
    }

    /**
     * Builds a {@code [MERGED]} city {@link AttributeEffect} setting {@link Attributes#CITY} to
     * {@code city} when the vampire is merged and uncontested.
     *
     * @param city city name
     * @param desc descriptive reason label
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
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                return (value != null ? value : Value.of("")).alter(city, desc);
            }
        };
    }

    /**
     * Builds the minion-phase unlock ability of {@code Javier Montoya (ADV)} ({@code 200681}):
     * burn 1 blood during controller's minion phase to unlock a younger ready Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder javierAdvUnlockYoungerAnarch() {
        return GameActionDefinitionBuilder.create("200681:unlock_younger_anarch")
                .name("Javier Montoya (ADV): Burn 1 Blood to Unlock a Younger Ready Anarch")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View javier = av.provider().orElse(null);
                            if (javier == null) {
                                return List.of();
                            }
                            return findYoungerLockedAnarchs(av.game(), javier);
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MINION
                        && subject.id().equals(game.view().activePlayerId())
                        && !findYoungerLockedAnarchs(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(javier -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || javier.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(javier, 1);
                    target.set(Attributes.LOCKED, false);
                }));
    }

    private static List<UUID> findYoungerLockedAnarchs(Game game, View javier) {
        int javCap = javier.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> !v.id().equals(javier.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasSect(Sect.ANARCH).test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < javCap)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the master-phase blood-transfer ability of {@code Jerry} ({@code 200697}): move 1
     * blood (repeatable for any amount) from one controlled ready Chicago Circle Blood Brother to
     * another controlled ready Chicago Circle Blood Brother.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jerryChicagoCircleMoveBlood() {
        return GameActionDefinitionBuilder.create("200697:circle_move_blood")
                .name("Jerry (Chicago Circle): Move 1 Blood Between Chicago Circle Blood Brothers")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a Chicago Circle Blood Brother to move 1 blood from")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View jerry = av.provider().orElse(null);
                            if (jerry == null) {
                                return List.of();
                            }
                            return findChicagoCircleMembers(av.game(), jerry.controllerId()).stream()
                                    .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(EntityChoiceArgument.builder(JERRY_RECIPIENT_MINION)
                        .description("Choose a Chicago Circle Blood Brother to receive 1 blood")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View jerry = av.provider().orElse(null);
                            if (jerry == null) {
                                return List.of();
                            }
                            UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            return findChicagoCircleMembers(av.game(), jerry.controllerId()).stream()
                                    .filter(v -> !v.id().equals(srcId))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    List<View> circle = findChicagoCircleMembers(game, provider.controllerId());
                    return circle.size() >= 2
                            && circle.stream().anyMatch(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1);
                })
                .evaluate((game, av) -> {
                    UUID srcId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    UUID dstId = av.optionalId(JERRY_RECIPIENT_MINION).orElse(null);
                    if (srcId == null || dstId == null || srcId.equals(dstId)
                            || !game.hasView(srcId) || !game.hasView(dstId)) {
                        return;
                    }
                    View src = game.getView(srcId);
                    View dst = game.getView(dstId);
                    if (src.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(src, 1);
                        StandardGameActions.gainBloodCapped(dst, 1);
                    }
                });
    }

    private static List<View> findChicagoCircleMembers(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> {
                    String cid = v.optionalString(Attributes.CARD_ID).orElse(null);
                    return (cid != null && CHICAGO_CIRCLE_IDS.contains(cid))
                            || VampireSpecialRules.isWildcardBloodBrotherCircle(v);
                })
                .toList();
    }

    /**
     * Builds the bleed-any-Methuselah directed action of {@code Julia Prima} ({@code 200734}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder juliaBleedAnyMethuselahAction() {
        String actionId = "200734:bleed_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Julia Prima: Bleed Any Methuselah")
                .action(ActionDefinition.builder(actionId)
                        .bleed()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> {
                            View julia = av.subject().orElse(null);
                            if (julia == null) {
                                return List.of();
                            }
                            UUID ctrlId = julia.controllerId();
                            return av.game().view().players().stream()
                                    .filter(p -> !p.isOusted() && !p.id().equals(ctrlId))
                                    .map(PlayerView::id)
                                    .toList();
                        })
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && game.view().players().stream()
                                        .anyMatch(p -> !p.isOusted() && !p.id().equals(subject.controllerId()))));
    }

    /**
     * Builds the innate once-per-combat optional press of {@code Julian Sanders} ({@code 200735}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder julianOncePerCombatPress() {
        return CombatEffectDefinition.builder("200735:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200735:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the {@code +1} stealth, {@code +1} bleed directed action costing 2 blood of
     * {@code Kalinda} ({@code 200745}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kalindaBleedPlusOneAction() {
        return GameActionDefinitionBuilder.create(KALINDA_BLEED_ACTION)
                .name("Kalinda: Bleed with +1 Bleed and +1 Stealth (2 Blood)")
                .action(ActionDefinition.builder(KALINDA_BLEED_ACTION)
                        .bleed()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(kalinda -> {
                                if (kalinda.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                    StandardGameActions.payBlood(kalinda, 2);
                                }
                            });
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject().map(actor -> {
                            PlayerView ctrl = av.game().view().player(actor.controllerId());
                            if (ctrl == null || ctrl.prey() == null || ctrl.prey().isOusted()) {
                                return List.<UUID>of();
                            }
                            return List.of(ctrl.prey().id());
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, subject) -> {
                            if (subject == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted();
                        }));
    }

    /**
     * Builds the {@code +1} stealth research-counter action of {@code Kanimana Belghazi}
     * ({@code 200751}): costs 1 blood to place a research counter on herself.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kanimanaAddResearchCounterAction() {
        String actionId = "200751:add_research";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kanimana Belghazi: Put a Research Counter on Herself (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(kan -> {
                            if (kan.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(kan, 1);
                                kan.set(KANIMANA_RESEARCH_COUNTERS,
                                        kan.optionalInteger(KANIMANA_RESEARCH_COUNTERS, 0) + 1);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1)));
    }

    /**
     * Builds the unlock-phase blood-transfer ability of {@code Kassiym Malikhair}
     * ({@code 200760}): move 1 blood from Kassiym to any ready Pander.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kassiymUnlockMoveBloodToPander() {
        return GameActionDefinitionBuilder.create("200760:unlock_move_blood")
                .name("Kassiym Malikhair: Move 1 Blood to Any Ready Pander")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> {
                            View kassiym = av.provider().orElse(null);
                            if (kassiym == null) {
                                return List.of();
                            }
                            return findReadyPanders(av.game(), kassiym.id());
                        })
                        .build())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && subject.id().equals(game.view().activePlayerId())
                        && !findReadyPanders(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(kassiym -> {
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (targetId == null || !game.hasView(targetId)
                            || kassiym.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(kassiym, 1);
                    StandardGameActions.gainBloodCapped(target, 1);
                }));
    }

    private static List<UUID> findReadyPanders(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(excludeId))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Pander").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code +1} stealth directed enter-combat action of {@code Kemintiri}
     * ({@code 200769}): enter combat with a ready Ventrue controlled by another Methuselah.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kemintiriEnterCombatVentrueAction() {
        return VampireAbilityFactories.enterCombatAction(
                "200769",
                "Kemintiri: Enter Combat with a Ventrue (+1 Stealth)",
                1,
                0,
                (actor, target) -> actor != null
                        && target != null
                        && !actor.controllerId().equals(target.controllerId())
                        && CardRequirements.isVampire().test(actor.game(), target)
                        && CardRequirements.hasClan("Ventrue").test(actor.game(), target));
    }

    /**
     * Builds the master-phase hand-peek ability of {@code Kendrick} ({@code 200771}): if ready
     * during controller's master phase, look at 1 random card from prey's hand; if it is a
     * political action card, prey discards it.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kendrickMasterPeekDiscardPol() {
        String actionId = "200771:master_peek_discard_pol";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kendrick: Look at Random Card in Prey's Hand (Discard if Political Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().phase() != Phase.MASTER
                            || !subject.id().equals(game.view().activePlayerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    return prey != null && !prey.isOusted() && !prey.hand().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(kendrick -> {
                    PlayerView ctrl = game.view().player(kendrick.controllerId());
                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                    if (prey == null || prey.isOusted() || prey.hand().isEmpty()) {
                        return;
                    }
                    List<CardView> hand = prey.hand();
                    CardView picked = kendrick.optionalId(KENDRICK_FORCED_CARD)
                            .flatMap(fid -> hand.stream().filter(c -> fid.equals(c.id())).findFirst())
                            .orElseGet(() -> hand.get(ThreadLocalRandom.current().nextInt(hand.size())));
                    kendrick.set(KENDRICK_FORCED_CARD, (UUID) null);
                    kendrick.markUsedThisTurn(actionId);
                    boolean isPolitical = picked.optionalCard()
                            .map(c -> "Political Action".equalsIgnoreCase(c.get(Card.TYPE)))
                            .orElse(false);
                    if (isPolitical) {
                        picked.moveTo(Region.ASH_HEAP);
                        prey.reconcile();
                    }
                }));
    }
}
