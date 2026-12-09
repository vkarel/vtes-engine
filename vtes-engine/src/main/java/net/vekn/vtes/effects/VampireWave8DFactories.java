package net.vekn.vtes.effects;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 8D Group 6 (V5) crypt vampires ({@code 200897}–{@code 201626}).
 */
public final class VampireWave8DFactories {

    /** Known Aim combat card IDs searchable by {@code Mikael Birkholm} ({@code 200988}). */
    private static final Set<String> AIM_CARD_IDS = Set.of(
            "101942", // Target Vitals
            "101940", // Target Hand
            "101941", // Target Head
            "100643", // Eye of the Unforgiving Heaven
            "100734"  // Flash Grenade / similar aim cards
    );

    private VampireWave8DFactories() {
    }

    /**
     * Builds the combat leave-ready trigger of {@code Madeleine Giovanni} ({@code 200897}): after
     * a minion in combat with Madeleine leaves the ready region, their controller burns 1 pool.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition madeleineLeaveReadyBurnTrigger() {
        return TriggerDefinitionBuilder.create("200897:leave_ready_burn")
                .onMinionLeaveReady()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(madeleine -> {
                    if (madeleine.isContested()) {
                        return;
                    }
                    UUID leavingId = ctx.subjectId();
                    if (leavingId == null || leavingId.equals(madeleine.id())) {
                        return;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(madeleine.id()) || !combat.isCombatant(leavingId)) {
                        return;
                    }
                    UUID ctrlId = ctx.previousControllerId().orElse(null);
                    if (ctrlId == null && game.hasView(leavingId)) {
                        ctrlId = game.getView(leavingId).optionalId(Attributes.CONTROLLER).orElse(null);
                    }
                    if (ctrlId != null) {
                        PlayerView ctrl = game.view().player(ctrlId);
                        if (ctrl != null) {
                            StandardGameActions.payPool(game, ctrl, 1);
                        }
                    }
                }))
                .build();
    }

    /**
     * Builds the post-combat follow-up ability of {@code Marie-Pierre} ({@code 200928}): lock
     * Marie-Pierre after a combat involving another controlled Samedi to enter combat with the
     * opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mariePierreFollowupCombat() {
        return GameActionDefinitionBuilder.create("200928:followup_combat")
                .name("Marie-Pierre: Lock to Enter Combat with Opposing Minion")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat().isEmpty()
                        && provider.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(opp -> opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(mp -> {
                    UUID oppId = mp.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).orElse(null);
                    mp.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (UUID) null);
                    if (oppId != null && game.hasView(oppId)) {
                        mp.set(Attributes.LOCKED, true);
                        CombatView.createStandalone(game, mp.id(), oppId);
                    }
                }));
    }

    /**
     * Builds the equipment discount of {@code Martino della Passaglia} ({@code 200944}): equipment
     * costs Martino 1 fewer blood or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier martinoEquipmentDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200944".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Equipment".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (ctx.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the Black Hand action of {@code Mateusz Kazimirski, Biker of Blood} ({@code 200959}):
     * if Sabbat and not Black Hand, become Black Hand as a +1 stealth action costing 1 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mateuszBecomeBlackHand() {
        return GameActionDefinitionBuilder.create("200959:become_black_hand")
                .name("Mateusz Kazimirski: Become Black Hand (+1 Stealth, 1 Blood)")
                .action(ActionDefinition.builder("200959:become_black_hand")
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                            StandardGameActions.payBlood(actor, 1);
                            actor.set(Card.BLACK_HAND, "true");
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(1),
                        hasSect(Sect.SABBAT),
                        (game, subject) -> subject != null
                                && !Boolean.parseBoolean(subject.get(Card.BLACK_HAND))));
    }

    /**
     * Builds the master-phase discount activation of {@code Matthew} ({@code 200961}): once during
     * controller's master phase while ready, reduce the cost of a master card played by 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder matthewActivateMasterDiscount() {
        String actionId = "200961:master_discount";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Matthew: Reduce Next Master Card Cost by 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(matthew -> {
                    PlayerView ctrl = game.view().player(matthew.controllerId());
                    ctrl.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, true);
                    matthew.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the master-card {@link CostModifier} paired with {@link #matthewActivateMasterDiscount()}.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier matthewMasterCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.payingPlayer().optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            return ctx.basePoolCost() > 0 ? CostModifier.CostDelta.pool(-1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the gun-aim library search ability of {@code Mikael Birkholm} ({@code 200988}): as
     * Mikael chooses a strike in combat, find the first Aim card in controller's library into hand
     * (and shuffle library).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder mikaelSearchAimAbility() {
        String actionId = "200988:search_aim";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Mikael Birkholm: Find First Aim Card in Library")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> c.step() == CombatStep.BEFORE_STRIKES
                                        || c.step() == CombatStep.CHOOSE_STRIKES)
                                .filter(c -> !(c.id() + ":" + c.round()).equals(
                                        provider.optionalString("usedRound:" + actionId).orElse(null)))
                                .isPresent()
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(mikael -> {
                    PlayerView ctrl = game.view().player(mikael.controllerId());
                    Optional<CardView> aim = ctrl.library().stream()
                            .filter(c -> AIM_CARD_IDS.contains(c.optionalString(Attributes.CARD_ID).orElse("")))
                            .findFirst();
                    aim.ifPresent(card -> {
                        card.set(Attributes.INDEX, ctrl.hand().size());
                        card.moveTo(Region.HAND);
                    });
                    List<CardView> remaining = new ArrayList<>(ctrl.library());
                    Collections.shuffle(remaining);
                    for (int i = 0; i < remaining.size(); i++) {
                        remaining.get(i).set(Attributes.INDEX, i);
                    }
                    ctrl.reconcile();
                    game.view().currentCombat()
                            .ifPresent(c -> mikael.set("usedRound:" + actionId, c.id() + ":" + c.round()));
                }));
    }

    /**
     * Builds the lock-for-hand-size ability of {@code Nitidas} ({@code 201061}): lock Nitidas
     * (even in torpor) to get +1 hand size until the end of the turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nitidasLockForHandSize() {
        return GameActionDefinitionBuilder.create("201061:lock_hand_size")
                .name("Nitidas: Lock for +1 Hand Size Until End of Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(nitidas -> {
                    nitidas.set(Attributes.LOCKED, true);
                    PlayerView ctrl = game.view().player(nitidas.controllerId());
                    ctrl.set(Attributes.HAND_SIZE, ctrl.optionalInteger(Attributes.HAND_SIZE, 7) + 1);
                    ctrl.set(Attributes.TEMP_HAND_SIZE_EOT, ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 1);
                }));
    }

    /**
     * Builds the round-1 optional limited additional strike of {@code Nuriel} ({@code 201069}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder nurielRoundOneAdditionalStrike() {
        String actionId = "201069:add_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Nuriel: Gain 1 Limited Additional Strike (Round 1)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentCombat()
                                .filter(c -> c.round() == 1)
                                .filter(c -> c.isCombatant(provider.id()))
                                .filter(c -> c.canGainLimitedAdditionalStrike(provider.id()))
                                .filter(c -> !c.id().toString().equals(
                                        provider.optionalString("usedCombat:" + actionId).orElse(null)))
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(nuriel -> game.view().currentCombat()
                        .ifPresent(c -> {
                            c.addLimitedAdditionalStrike(nuriel.id());
                            nuriel.set("usedCombat:" + actionId, c.id().toString());
                        })));
    }

    /**
     * Builds the conditional bleed bonus of {@code Porphyry} ({@code 201130}): +2 bleed against a
     * Methuselah who controls a location.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect porphyryLocationBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()) {
                    return value;
                }
                ActionView action = host.game().view().currentAction().orElse(null);
                if (action == null || action.actionKind() != ActionKind.BLEED
                        || !host.id().equals(action.actingMinionId())) {
                    return value;
                }
                UUID targetPlayerId = action.targetPlayerId().orElse(null);
                if (targetPlayerId == null) {
                    return value;
                }
                boolean controlsLocation = host.game().views()
                        .filter(View::isInPlay)
                        .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .anyMatch(v -> v.optionalCard().map(Card::isLocation).orElse(false));
                if (!controlsLocation) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 2), "+2 bleed vs location controller (Porphyry)");
            }
        };
    }

    /**
     * Builds the unlock-phase lock ability of {@code Scout Youngwood} ({@code 201253}): burn 2
     * blood during controller's unlock phase to lock an ally or younger vampire controlled by prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder scoutUnlockLockPreyMinion() {
        String actionId = "201253:unlock_lock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Scout Youngwood: Burn 2 Blood to Lock Prey's Ally or Younger Vampire")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(scout -> {
                            UUID preyId = av.game().view().player(scout.controllerId()).prey().id();
                            int scoutCap = scout.integerValue(Attributes.CAPACITY, 0).value();
                            return av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                                    .filter(v -> preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isAlly().test(av.game(), v)
                                            || (isVampire().test(av.game(), v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < scoutCap))
                                    .map(View::id)
                                    .toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 2
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.UNLOCK).test(game, subject)
                            || !isActivePlayer().test(game, subject)
                            || provider.isUsedThisTurn(actionId)) {
                        return false;
                    }
                    UUID preyId = game.view().player(subject.id()).prey().id();
                    int scoutCap = provider.integerValue(Attributes.CAPACITY, 0).value();
                    return game.views().anyMatch(v ->
                            v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isContested()
                                    && !v.optionalBoolean(Attributes.LOCKED, false)
                                    && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && (isAlly().test(game, v)
                                            || (isVampire().test(game, v)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < scoutCap)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(scout -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            StandardGameActions.payBlood(scout, 2);
                            target.set(Attributes.LOCKED, true);
                            scout.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the reaction-card cost surcharge of {@code Scout Youngwood} ({@code 201253}): reaction
     * cards cost her +1 blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier scoutReactionCostSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"201253".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return ctx.actionType() == GameActionType.REACTION
                    ? CostModifier.CostDelta.blood(1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the bleed-reduction ability of {@code Serenna the White} ({@code 201266}): once each
     * turn while ready, burn 1 blood to reduce a bleed against controller by 2.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder serennaReduceBleed() {
        String actionId = "201266:reduce_bleed";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Serenna the White: Burn 1 Blood to Reduce Bleed by 2")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> a.targetPlayerId().map(subject.id()::equals).orElse(false))
                                .filter(a -> a.state() != ActionState.RESOLVED && a.state() != ActionState.IN_COMBAT)
                                .isPresent())
                .evaluate((game, av) -> av.provider().ifPresent(serenna -> game.view().currentAction()
                        .ifPresent(action -> {
                            StandardGameActions.payBlood(serenna, 1);
                            int cur = action.optionalInteger(Attributes.BLEED_AMOUNT, 0);
                            action.set(Attributes.BLEED_AMOUNT, cur - 2);
                            serenna.markUsedThisTurn(actionId);
                        })));
    }

    /**
     * Builds the once-per-turn unlock ability of {@code Shalmath} ({@code 201274}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder shalmathUnlockOncePerTurn() {
        String actionId = "201274:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Shalmath: Unlock Once Each Turn")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && !subject.isUsedThisTurn(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(shalmath -> {
                    shalmath.set(Attributes.LOCKED, false);
                    shalmath.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the discard-phase ability of {@code Silas} ({@code 201287}): if ready during
     * controller's discard phase, burn 1 blood to grant +1 discard phase action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder silasExtraDiscardAction() {
        String actionId = "201287:discard_action";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Silas: Burn 1 Blood for +1 Discard Phase Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.DISCARD).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(silas -> {
                    StandardGameActions.payBlood(silas, 1);
                    PlayerView ctrl = game.view().player(silas.controllerId());
                    ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) + 1);
                    silas.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the Changeling ally pool discount of {@code Winterlich} ({@code 201471}): while ready,
     * changelings cost controller 1 fewer pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier winterlichChangelingDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null || ctx.game() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Changeling".equalsIgnoreCase(ctx.card().get(Card.SUBTYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID playerId = ctx.payingPlayer().id();
            boolean winterlichReady = ctx.game().views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "201471".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return (winterlichReady && ctx.basePoolCost() > 0)
                    ? CostModifier.CostDelta.pool(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the crypt-reveal ability of {@code Bolesław Gutowski} ({@code 201528}): during an
     * action he performs, burn 1 blood to reveal top card of crypt and shuffle crypt; if it is a
     * copy of Bolesław he gets +1 stealth, otherwise +1 strength until end of turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder boleslawRevealCryptAbility() {
        String actionId = "201528:reveal_crypt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Boles\u0142aw Gutowski: Burn 1 Blood to Reveal Top Crypt Card")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        canPayBlood(1),
                        (game, subject) -> subject != null
                                && subject.isInPlay()
                                && !subject.isContested()
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .filter(a -> a.state() != ActionState.RESOLVED
                                                && a.state() != ActionState.IN_COMBAT)
                                        .filter(a -> !a.id().toString().equals(
                                                subject.optionalString("usedAction:" + actionId).orElse(null)))
                                        .isPresent()
                                && !game.view().player(subject.controllerId()).crypt().isEmpty()))
                .evaluate((game, av) -> av.subject().ifPresent(boleslaw -> {
                    ActionView action = game.view().currentAction().orElse(null);
                    PlayerView ctrl = game.view().player(boleslaw.controllerId());
                    if (action == null || ctrl.crypt().isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(boleslaw, 1);
                    CardView top = ctrl.crypt().getFirst();
                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                    boolean isBoleslaw = "201528".equals(top.optionalString(Attributes.CARD_ID).orElse(null));
                    List<CardView> crypt = new ArrayList<>(ctrl.crypt());
                    Collections.shuffle(crypt);
                    for (int i = 0; i < crypt.size(); i++) {
                        crypt.get(i).set(Attributes.INDEX, i);
                    }
                    ctrl.reconcile();
                    boleslaw.set("usedAction:" + actionId, action.id().toString());
                    if (isBoleslaw) {
                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                    } else {
                        boleslaw.set(Attributes.BOLESLAW_STRENGTH_BONUS, true);
                    }
                }));
    }

    /**
     * Builds the temporary +1 strength effect paired with {@link #boleslawRevealCryptAbility()}.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect boleslawStrengthBonusEffect() {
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
            public Value<String> alter(View provider, View host, Value<String> value) {
                if (host == null || host.isContested()
                        || !host.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)) {
                    return value;
                }
                int cur = Integer.parseInt(value.value());
                return value.alter(String.valueOf(cur + 1), "+1 strength (Boles\u0142aw)");
            }
        };
    }

    /**
     * Builds the post-Anarch-action unlock ability of {@code Aline Gädeke} ({@code 201576}): once
     * each turn during the resolve-action ({@link ActionState#POST_ACTION}) step of a successful
     * action performed by another Anarch vampire controlled by Aline's controller, burn 1 blood to
     * unlock Aline.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alineUnlockAfterAnarchAction() {
        String actionId = "201576:unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aline G\u00e4deke: Burn 1 Blood to Unlock After Controlled Anarch Action")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                        return false;
                    }
                    if (action.state() != ActionState.POST_ACTION
                            && game.view().currentWindow() != GameWindow.POST_ACTION) {
                        return false;
                    }
                    View actor = action.actingMinion().orElse(null);
                    return actor != null
                            && !actor.id().equals(provider.id())
                            && subject.id().equals(actor.controllerId())
                            && isVampire().test(game, actor)
                            && hasSect(Sect.ANARCH).test(game, actor);
                })
                .evaluate((game, av) -> av.provider().ifPresent(aline -> {
                    StandardGameActions.payBlood(aline, 1);
                    aline.set(Attributes.LOCKED, false);
                    aline.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

    /**
     * Builds the influence-phase crypt-remove ability of {@code Gilbert Duane} ({@code 201617}):
     * during controller's influence phase, burn 1 blood to reveal and remove top card of crypt;
     * if it is a Malkavian, make a chosen non-titled controlled vampire Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gilbertInfluenceAnarchAbility() {
        String actionId = "201617:influence_anarch";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Gilbert Duane: Burn 1 Blood to Reveal & Remove Top Crypt Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.CARD)
                        .selections(0, 1)
                        .candidates(av -> av.provider().map(g -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> g.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .filter(v -> isVampire().test(av.game(), v))
                                .filter(v -> !isTitled().test(av.game(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.INFLUENCE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && !game.view().player(subject.id()).crypt().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(gilbert -> {
                    PlayerView ctrl = game.view().player(gilbert.controllerId());
                    if (ctrl.crypt().isEmpty()) {
                        return;
                    }
                    StandardGameActions.payBlood(gilbert, 1);
                    CardView top = ctrl.crypt().getFirst();
                    boolean isMalkavian = top.optionalCard()
                            .map(c -> "Malkavian".equalsIgnoreCase(c.get(Card.CLAN)))
                            .orElse(false);
                    game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                    top.burn(Region.REMOVED);
                    if (isMalkavian) {
                        av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(target -> target.set(Attributes.SECT, Sect.ANARCH));
                    }
                    gilbert.markUsedThisTurn(actionId);
                    game.reconcile();
                }));
    }

    /**
     * Builds the discard-Blood-Sorcery ability of {@code Abraham DuSable} ({@code 201623}): during
     * an action, discard a card requiring Blood Sorcery ({@code tha}) for +1 stealth (if acting)
     * or +1 intercept (if blocking).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder abrahamDiscardThaForStealthOrIntercept() {
        String actionId = "201623:discard_tha";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Abraham DuSable: Discard [tha] Card for +1 Stealth or +1 Intercept")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.provider().map(ab -> av.game().view()
                                .player(ab.controllerId()).hand().stream()
                                .filter(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.THAUMATURGY) != null
                                                && !card.get(Disciplines.THAUMATURGY).isBlank())
                                        .orElse(false))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                .filter(a -> a.blockingMinionId().isPresent())
                                .filter(a -> (provider.id().equals(a.actingMinionId())
                                                && a.intercept() >= a.stealth())
                                        || (a.blockingMinionId().map(provider.id()::equals).orElse(false)
                                                && a.stealth() > a.intercept()))
                                .filter(a -> !a.id().toString().equals(
                                        provider.optionalString("usedAction:" + actionId).orElse(null)))
                                .isPresent()
                        && game.view().player(subject.id()).hand().stream()
                                .anyMatch(c -> c.optionalCard()
                                        .map(card -> card.get(Disciplines.THAUMATURGY) != null
                                                && !card.get(Disciplines.THAUMATURGY).isBlank())
                                        .orElse(false)))
                .evaluate((game, av) -> av.provider().ifPresent(ab -> {
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .ifPresent(card -> {
                                card.moveTo(Region.ASH_HEAP);
                                game.view().player(ab.controllerId()).reconcile();
                            });
                    game.view().currentAction().ifPresent(action -> {
                        if (ab.id().equals(action.actingMinionId())) {
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                        } else {
                            action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                        }
                        ab.set("usedAction:" + actionId, action.id().toString());
                    });
                }));
    }
}
