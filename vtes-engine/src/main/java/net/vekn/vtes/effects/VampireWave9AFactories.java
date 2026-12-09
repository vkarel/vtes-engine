package net.vekn.vtes.effects;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Reusable ability factories for Wave 9A Group 5 crypt vampires (first 20 special-text Group 5
 * vampires).
 */
public final class VampireWave9AFactories {

    /** Serialized flag key on {@code Aisata Swanou} while her master-phase return is pending. */
    public static final String AISATA_RETURN_PENDING = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("aisataReturnPending");

    /** Serialized integer attribute key on {@code Andre LeRoux} for his EOT bleed bonus. */
    public static final String ANDRE_LEROUX_BLEED_BONUS = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("andreLeRouxBleedBonus");

    private VampireWave9AFactories() {
    }

    /**
     * Builds the unlock action of {@code Abdelsobek} ({@code 200005}): unlock a vampire or mummy
     * you control as a +1 stealth action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder abdelsobekUnlockAction() {
        String actionId = "200005:unlock_vampire_or_mummy";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Abdelsobek: Unlock a Vampire or Mummy You Control (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isLockedControlledVampireOrMummy(av.game(), actor, v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && game.views()
                                .anyMatch(v -> isLockedControlledVampireOrMummy(game, actor, v))));
    }

    private static boolean isLockedControlledVampireOrMummy(Game game, View actor, View cand) {
        if (cand == null || !cand.isInPlay() || cand.isContested()) {
            return false;
        }
        if (cand.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !cand.optionalBoolean(Attributes.LOCKED, false)
                || cand.id().equals(actor.id())
                || !actor.controllerId().equals(cand.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        return isVampire().test(game, cand) || isSubtype(cand, "Mummy");
    }

    /**
     * Builds step 1 of {@code Aisata Swanou}'s ({@code 200028}) master-phase ability: once per
     * master phase, draw 1 card and schedule a mandatory move of 1 hand card to the ash heap or
     * top of the library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aisataMasterDraw() {
        String actionId = "200028:master_draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aisata Swanou: Draw 1 Card and Return 1 Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && inWindow(GameWindow.MASTER_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && !provider.optionalBoolean(AISATA_RETURN_PENDING, false)
                        && !game.view().player(subject.id()).library().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(aisata -> {
                    PlayerView ctrl = game.view().player(aisata.controllerId());
                    aisata.markUsedThisTurn(actionId);
                    ctrl.drawCard();
                    if (!ctrl.hand().isEmpty()) {
                        aisata.set(AISATA_RETURN_PENDING, true);
                    }
                }));
    }

    /**
     * Builds step 2 (mandatory follow-up) of {@code Aisata Swanou}'s ({@code 200028}) master-phase
     * ability: move a card from hand to either the ash heap or the top of the library.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aisataMasterReturn() {
        String actionId = "200028:master_return";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Aisata Swanou: Move Hand Card to Ash Heap or Top of Library")
                .use()
                .mandatory()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(av -> List.of(
                                new ArgumentPromptSpec.OptionItem("TOP_OF_LIBRARY", "Move to top of library"),
                                new ArgumentPromptSpec.OptionItem("ASH_HEAP", "Move to ash heap")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MASTER).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && provider.optionalBoolean(AISATA_RETURN_PENDING, false)
                        && !game.view().player(subject.id()).hand().isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(aisata -> {
                    aisata.set(AISATA_RETURN_PENDING, (String) null);
                    PlayerView ctrl = game.view().player(aisata.controllerId());
                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(id -> game.getView(id, CardView.class))
                            .ifPresent(card -> {
                                String dest = av.optionalString(Attributes.OPTION).orElse("ASH_HEAP");
                                if ("TOP_OF_LIBRARY".equalsIgnoreCase(dest)) {
                                    moveToTopOfLibrary(ctrl, card);
                                } else {
                                    ctrl.discardCard(card);
                                }
                            });
                }));
    }

    private static void moveToTopOfLibrary(PlayerView ctrl, CardView card) {
        int minIdx = ctrl.library().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .min()
                .orElse(0);
        card.moveTo(Region.LIBRARY);
        card.set(Attributes.INDEX, minIdx - 1);
        ctrl.reconcile();
    }

    /**
     * Builds the dynamic EOT bleed-bonus {@link AttributeEffect} of {@code Andre LeRoux}
     * ({@code 200080}).
     *
     * @return dynamic {@link AttributeEffect} on {@link Attributes#BLEED_AMOUNT}
     */
    public static AttributeEffect andreLeRouxBleedEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.BLEED_AMOUNT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                if (host == null || host.isContested()) {
                    return current;
                }
                int bonus = host.optionalInteger(ANDRE_LEROUX_BLEED_BONUS, 0);
                if (bonus <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null ? Integer.parseInt(current.value()) : 1;
                return (current != null ? current : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + bonus), "+" + bonus + " bleed from Andre LeRoux");
            }
        };
    }

    /**
     * Builds the bleed-reduction ability of {@code Andre LeRoux} ({@code 200080}): if a vampire
     * you control would successfully bleed, reduce the bleed amount by 1 (once per bleed) to give
     * Andre +2 bleed this turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder andreLeRouxReduceForBonus() {
        String actionId = "200080:bleed_boost";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Andre LeRoux: Reduce Bleed by 1 for +2 Bleed This Turn")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || provider.isUsedInAction(actionId)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.actionKind() != ActionKind.BLEED
                            || action.state() != ActionState.BLOCKS_DECLINED
                            || action.bleedAmount() <= 0) {
                        return false;
                    }
                    return action.actingMinion()
                            .filter(actor -> isVampire().test(game, actor))
                            .filter(actor -> provider.controllerId()
                                    .equals(actor.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .isPresent();
                })
                .evaluate((game, av) -> av.provider().ifPresent(andre -> game.view().currentAction()
                        .ifPresent(action -> {
                            andre.markUsedInAction(actionId);
                            action.set(Attributes.BLEED_AMOUNT,
                                    action.optionalInteger(Attributes.BLEED_AMOUNT, 0) - 1);
                            andre.set(ANDRE_LEROUX_BLEED_BONUS,
                                    andre.optionalInteger(ANDRE_LEROUX_BLEED_BONUS, 0) + 2);
                        })));
    }

    /**
     * Builds the equipment pool discount {@link CostModifier} of {@code Anne-Marie Bourgeois,
     * Inconnu Recruiter} ({@code 200105}): equipment cost Anne-Marie -1 pool.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier anneMarieEquipmentDiscount() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200105".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            return isEquipmentCard(ctx.card())
                    ? CostModifier.CostDelta.pool(-1)
                    : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the unlock-werewolf minion-phase ability of {@code Art Morgan} ({@code 200142}):
     * once per turn during your minion phase while Art is ready, unlock a werewolf you control.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder artMorganUnlockWerewolf() {
        String actionId = "200142:unlock_werewolf";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Art Morgan: Unlock a Werewolf You Control")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.provider().map(art -> av.game().views()
                                .filter(v -> isLockedControlledWerewolf(art.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.views().anyMatch(v -> isLockedControlledWerewolf(provider.controllerId(), v)))
                .evaluate((game, av) -> av.provider().ifPresent(art -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ww -> {
                            ww.set(Attributes.LOCKED, false);
                            art.markUsedThisTurn(actionId);
                        })));
    }

    private static boolean isLockedControlledWerewolf(UUID controllerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && v.optionalBoolean(Attributes.LOCKED, false)
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isSubtype(v, "Werewolf");
    }

    /**
     * Builds the cancel-combat-card ability of {@code Asguresh} ({@code 200145}): once per combat,
     * cancel a combat card played by the opposing minion as it is played, and its cost is not paid.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder asgureshCancelCombatCard() {
        String actionId = "200145:cancel_combat_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Asguresh: Cancel Opposing Combat Card")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            || !hasPriority().test(game, subject)
                            || provider.isUsedInCombat(actionId)) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    UUID opposingId = combat.opposingMinionId(provider.id());
                    GameActionView pending = game.view().currentGameAction().orElse(null);
                    if (pending == null || pending.definition().type() != GameActionType.COMBAT) {
                        return false;
                    }
                    boolean byOpposing = pending.subject().map(s -> opposingId.equals(s.id())).orElse(false);
                    boolean isCombatCard = pending.provider()
                            .flatMap(View::optionalCard)
                            .map(c -> {
                                String t = c.get(Card.TYPE);
                                return t != null && t.contains("Combat");
                            })
                            .orElse(false);
                    return byOpposing && isCombatCard;
                })
                .evaluate((game, av) -> av.provider().ifPresent(asguresh -> {
                    asguresh.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

    /**
     * Builds the innate combat effect of {@code Ash Harrison} ({@code 200146}): once each round,
     * if the range is long, Ash may strike for 1R aggravated damage.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder ashHarrisonLongAggravatedStrike() {
        String strikeId = "200146:1r_agg";
        StrikeDefinition base = StrikeDefinition.fixedDamage(
                strikeId, StrikeKind.SPECIAL, 1, DamageType.AGGRAVATED, EnumSet.of(CombatRange.LONG), false);
        StrikeDefinition oncePerRound = StrikeDefinition.builder(strikeId, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.LONG)
                .fixedDamage(1)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    striker.markUsedInCombatRound(strikeId);
                    base.resolver().resolve(game, combat, striker, source, declared, opposing);
                })
                .build();
        return CombatEffectDefinition.builder("200146:combat")
                .duration(CombatEffectDuration.COMBAT)
                .strikeDefinition(oncePerRound)
                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                    if (strikeId.equals(candidate.strikeDefinitionId()) && striker.isUsedInCombatRound(strikeId)) {
                        return Optional.of("Ash Harrison's 1R aggravated strike is usable only once each round");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the directed steal action of {@code Bulscu} ({@code 200226}): if you control the
     * Edge, steal a location or an equipment costing 3 or fewer blood or pool as a Ⓓ action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder bulscuStealAction() {
        String actionId = "200226:steal_loc_or_equip";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Bulscu: Steal Location or Equipment (Cost ≤ 3)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion().orElse(null);
                            PlayerView ctrl = action.actingPlayer().orElse(null);
                            View target = action.targetCard().orElse(null);
                            if (actor == null || ctrl == null || target == null) {
                                return;
                            }
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            if (target.optionalCard().map(VampireWave9AFactories::isEquipmentCard).orElse(false)) {
                                target.set(Attributes.ATTACHED_TO, actor.id());
                                game.reconcile();
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(v -> isBulscuStealTarget(actor.controllerId(), v))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null
                                && actor.controllerId().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                                && game.views().anyMatch(v -> isBulscuStealTarget(actor.controllerId(), v))));
    }

    private static boolean isBulscuStealTarget(UUID actorCtrlId, View v) {
        if (v == null || !v.isInPlay() || v.isContested()) {
            return false;
        }
        if (actorCtrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
            return false;
        }
        Card card = v.optionalCard().orElse(null);
        if (card == null || (!card.isLocation() && !isEquipmentCard(card))) {
            return false;
        }
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return bloodCost + poolCost <= 3;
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
     * Builds the opposing combat-card blood surcharge {@link CostModifier} of
     * {@code Claudio Severino} ({@code 200278}): combat cards cost an opposing vampire an
     * additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier claudioOpposingCombatSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!CardRequirements.isVampire().test(ctx.game(), ctx.payingMinion())) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isCombatCard = ctx.actionType() == GameActionType.COMBAT
                    || (ctx.card().get(Card.TYPE) != null && ctx.card().get(Card.TYPE).contains("Combat"));
            if (!isCombatCard) {
                return CostModifier.CostDelta.ZERO;
            }
            CombatView combat = ctx.game().view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
            if (oppId == null || !ctx.game().hasView(oppId)) {
                return CostModifier.CostDelta.ZERO;
            }
            View opp = ctx.game().getView(oppId);
            boolean isClaudio = !opp.isContested()
                    && opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && "200278".equals(opp.optionalString(Attributes.CARD_ID).orElse(null));
            return isClaudio ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the mandatory unlock-phase pool-burn ability of {@code Claudio Severino}
     * ({@code 200278}): during your unlock phase, burn 1 pool if there are no Gehenna cards in
     * play.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder claudioUnlockBurnPool() {
        String actionId = "200278:unlock_burn_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino: Burn 1 Pool (No Gehenna in Play)")
                .use()
                .mandatory()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && inPhase(Phase.UNLOCK).test(game, subject)
                        && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && !provider.isUsedThisTurn(actionId)
                        && game.view().currentGameAction().isEmpty()
                        && !CardRequirements.hasGehennaEventInPlay().test(game, provider))
                .evaluate((game, av) -> av.provider().ifPresent(claudio -> {
                    claudio.markUsedThisTurn(actionId);
                    StandardGameActions.payPool(game, game.view().player(claudio.controllerId()), 1);
                }));
    }

    /**
     * Builds the discard-phase pool-gain ability of {@code Claudio Severino (ADV)}
     * ({@code 200279}): while Claudio is ready, spend 1 discard phase action to discard a card
     * requiring Blood Sorcery [tha] to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder claudioAdvDiscardThaForPool() {
        String actionId = "200279:discard_tha_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino (ADV): Discard [tha] Card for 1 Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(p -> av.game().view().player(p.controllerId()).hand().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> card.get(Disciplines.BLOOD_SORCERY) != null)
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !inPhase(Phase.DISCARD).test(game, subject)
                            || !isActivePlayer().test(game, subject)) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(subject.id());
                    return ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0) >= 1
                            && ctrl.hand().stream().anyMatch(c -> c.optionalCard()
                                    .map(card -> card.get(Disciplines.BLOOD_SORCERY) != null)
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(claudio -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(id -> game.getView(id, CardView.class))
                        .ifPresent(card -> {
                            PlayerView ctrl = game.view().player(claudio.controllerId());
                            int remaining = ctrl.optionalInteger(Attributes.DISCARD_ACTIONS, 0);
                            if (remaining >= 1) {
                                ctrl.set(Attributes.DISCARD_ACTIONS, remaining - 1);
                                ctrl.discardCard(card);
                                ctrl.set(Attributes.POOL, ctrl.optionalInteger(Attributes.POOL, 0) + 1);
                                if (!ctrl.library().isEmpty()) {
                                    net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                                }
                            }
                        })));
    }

    /**
     * Builds the {@code [MERGED]} stealth ability of {@code Claudio Severino (ADV)}
     * ({@code 200279}): burn 1 blood to get +1 stealth (when merged).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder claudioAdvMergedStealth() {
        String actionId = "200279:merged_stealth";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Claudio Severino (MERGED): Burn 1 Blood for +1 Stealth")
                .use()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        canPayBlood(1),
                        canGainStealth(),
                        (game, subject) -> subject != null
                                && subject.optionalBoolean(Attributes.MERGED, false)
                                && !subject.isUsedInAction(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(claudio -> {
                    StandardGameActions.payBlood(claudio, 1);
                    game.view().currentAction().ifPresent(a -> a.set(
                            Attributes.STEALTH,
                            a.optionalInteger(Attributes.STEALTH, 0) + 1));
                    claudio.markUsedInAction(actionId);
                }));
    }

    /**
     * Builds the ally/retainer blood surcharge {@link CostModifier} of {@code Darlene Killian}
     * ({@code 200322}): allies and retainers cost Darlene 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier darleneAllyRetainerSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.payingMinion().isContested()
                    || !"200322".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean isAllyOrRetainer = ctx.card().isAlly()
                    || "Retainer".equalsIgnoreCase(ctx.card().get(Card.TYPE));
            return isAllyOrRetainer ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the directed burn-location action of {@code Diego Giovanni} ({@code 200344}): burn a
     * location as a Ⓓ action that costs 2 blood.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder diegoBurnLocationAction() {
        String actionId = "200344:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Diego Giovanni: Burn a Location (2 Blood)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, 2));
                            action.targetCard().ifPresent(target -> {
                                target.burn(Region.ASH_HEAP);
                                game.reconcile();
                            });
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject().map(actor -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                                .filter(v -> !actor.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .map(View::id)
                                .toList()).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        canPayBlood(2),
                        (game, actor) -> actor != null && game.views().anyMatch(v ->
                                v.isInPlay()
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && !actor.controllerId()
                                                .equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))));
    }

    /**
     * Builds the innate round-1 optional maneuver combat effect of {@code Federico di Padua}
     * ({@code 200460}): 1 optional maneuver during the first round of combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder federicoFirstRoundManeuver() {
        return CombatEffectDefinition.builder("200460:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200460:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1)
                        .build());
    }

    private static boolean isEquipmentCard(Card card) {
        String type = card != null ? card.get(Card.TYPE) : null;
        return type != null && type.contains("Equipment");
    }

    private static boolean isSubtype(View v, String expected) {
        String sub = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return expected.equalsIgnoreCase(sub);
    }
}
