package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 5 vampire special-text abilities introduced in Wave 9F (the final
 * batch bringing Group 5 to 100% special-text coverage).
 * <p>
 * Covers active abilities and serialized markers for:
 * <ul>
 *   <li>{@code 200133} Arianne, The Conqueror (round &gt; 1 strike: combat ends + 1 post-combat damage)</li>
 *   <li>{@code 200244} Carlak (1 optional press each combat; referendum blood gain in {@link VampireSpecialRules})</li>
 *   <li>{@code 200599} Hiram "Hide" DeVries (actions burning a controlled location cost +1 blood)</li>
 *   <li>{@code 200854} Lord Ephraim Wainwright (search library for duplicate action card to ash heap, then hand on success)</li>
 *   <li>{@code 200858} Lorenzo Detuono (burn 5 blood at end of combat to steal non-ready opposing minion)</li>
 *   <li>{@code 201008} Monty Coven (after burning a titled vampire, become Bishop or Priscus if title &gt;= 3 votes)</li>
 * </ul>
 * Purely passive/hook-driven Wave 9F vampires ({@code 200140} Arnulf Jormungandrsson,
 * {@code 200365} Donald Cargill, {@code 200559} Hafsa, The Watcher, {@code 200560} Hagar Stone,
 * {@code 200641} Iris Bennett, {@code 200672} Janet Langer, {@code 201072} Ogwon,
 * {@code 201177} Reiner Stoschka, {@code 201298} Slag, and {@code 201321} Styles Margs) are routed
 * through {@link VampireSpecialRules} using the serialized attribute keys defined here.
 */
public final class VampireWave9FFactories {

    /** Serialized combat attribute storing opposing minion UUID for Arianne's post-combat 1 damage. */
    public static final String ARIANNE_POST_COMBAT_TARGET = "ariannePostCombatTarget";

    /** Serialized combat attribute storing the round number in which Arianne's S:CE resolved. */
    public static final String ARIANNE_STRIKE_ROUND = "arianneStrikeRound";

    /** Serialized action attribute marking that Arnulf attempted to block the action. */
    public static final String ARNULF_BLOCKED_ACTION = "arnulfBlockedAction";

    /** Serialized vampire attribute marking that Hagar Stone delayed card replacement this turn. */
    public static final String HAGAR_DELAYED_DRAW = "hagarDelayedDraw";

    /** Serialized action attribute storing the blocker controller UUID who looked at Iris's controller's hand. */
    public static final String IRIS_HAND_REVEALED_TO = "irisHandRevealedTo";

    /** Serialized action attribute storing the library copy moved to ash heap by Lord Ephraim Wainwright. */
    public static final String EPHRAIM_STASHED_CARD = "ephraimStashedCard";

    /** Serialized vampire attribute storing the opposing minion UUID eligible for Lorenzo Detuono's steal. */
    public static final String LORENZO_STEAL_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lorenzoStealTarget");

    /** Serialized vampire attribute storing the vote value of a titled vampire recently burned by Monty Coven. */
    public static final String MONTY_PENDING_TITLE_VOTES = "montyPendingTitleVotes";

    /** Serialized vampire attribute storing the UUID of the last referendum replacement card revealed to Slag. */
    public static final String SLAG_LAST_REVEALED_CARD = "slagLastRevealedCard";

    /** Serialized vampire attribute storing the name of the last referendum replacement card revealed to Slag. */
    public static final String SLAG_LAST_REVEALED_NAME = "slagLastRevealedName";

    /** Directed location-targeting action cards that do NOT burn the location (steal/other). */
    private static final Set<String> NON_BURN_LOCATION_ACTION_IDS = Set.of(
            "100573", // Dominate Kine (steal location)
            "101632"  // Rewilding (steal location)
    );

    private VampireWave9FFactories() {
    }

    /**
     * Builds the round &gt; 1 strike ability of {@code Arianne, The Conqueror} ({@code 200133}):
     * on any round after the first, strike to end combat and inflict 1 damage on the opposing
     * minion after combat ends (skipped if combat continues or another combat is queued).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder arianneCombatEndsStrike() {
        String actionId = "200133:strike_ce";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Arianne, The Conqueror: Strike to End Combat and Inflict 1 Post-Combat Damage")
                .combat(CombatEffectDefinition.builder("200133:strike_ce_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200133:strike_ce", StrikeKind.COMBAT_ENDS)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    if (oppId != null) {
                                        combat.set(ARIANNE_POST_COMBAT_TARGET, oppId);
                                        combat.set(ARIANNE_STRIKE_ROUND, combat.round());
                                    }
                                })
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && game.view().currentCombat()
                                        .map(c -> c.round() > 1)
                                        .orElse(false)))
                .evaluate((game, av) -> {
                    // Strike resolution sets ARIANNE_POST_COMBAT_TARGET via StrikeResolver
                });
    }

    /**
     * Builds the once-per-combat optional press combat effect of {@code Carlak} ({@code 200244}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder carlakOptionalPress() {
        return CombatEffectDefinition.builder("200244:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200244:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the passive blood-cost surcharge of {@code Hiram "Hide" DeVries} ({@code 200599}):
     * while Hiram is ready, actions to burn a location you control cost 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier hiramBurnLocationCostModifier() {
        return context -> {
            if (context == null || context.game() == null || context.actionType() != GameActionType.ACTION) {
                return CostModifier.CostDelta.ZERO;
            }
            Game game = context.game();
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || !action.isDirected()) {
                return CostModifier.CostDelta.ZERO;
            }
            View targetLocation = action.targetCard().orElse(null);
            if (targetLocation == null || !CardRequirements.isLocationPermanent().test(game, targetLocation)) {
                return CostModifier.CostDelta.ZERO;
            }
            String actionCardId = action.optionalCardId().orElse(null);
            if (actionCardId != null && NON_BURN_LOCATION_ACTION_IDS.contains(actionCardId)) {
                return CostModifier.CostDelta.ZERO;
            }
            String defId = action.actionDefinitionId();
            if (defId != null && defId.toLowerCase(java.util.Locale.ROOT).contains("steal")) {
                return CostModifier.CostDelta.ZERO;
            }
            UUID locController = targetLocation.optionalId(Attributes.CONTROLLER).orElse(null);
            if (locController == null) {
                return CostModifier.CostDelta.ZERO;
            }
            boolean hiramReady = game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && locController.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "200599".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            return hiramReady ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the library-search ability of {@code Lord Ephraim Wainwright} ({@code 200854}):
     * after Ephraim plays an action card, search your library for another copy of that action card,
     * move it to your ash heap, and shuffle your library; if the action succeeds,
     * {@link VampireSpecialRules#onActionSucceeded} moves it to your hand.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ephraimSearchActionCopy() {
        String actionId = "200854:search_action_copy";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lord Ephraim Wainwright: Search Library for Copy of Action Card")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.provider()
                                .map(ephraim -> findMatchingLibraryCopies(av.game(), ephraim))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findMatchingLibraryCopies(game, provider).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(ephraim -> {
                    ActionView activeAction = game.view().currentAction().orElse(null);
                    UUID copyId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (activeAction == null || copyId == null || !game.hasView(copyId)) {
                        return;
                    }
                    View copy = game.getView(copyId);
                    if (copy.optionalEnum(Attributes.REGION, Region.class, null) != Region.LIBRARY) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(ephraim.controllerId());
                    copy.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                    ctrl.shuffle(ctrl.library());
                    activeAction.set(EPHRAIM_STASHED_CARD, copy.id());
                }));
    }

    private static List<UUID> findMatchingLibraryCopies(Game game, View ephraim) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || !ephraim.id().equals(action.actingMinionId())
                || action.state() == ActionState.RESOLVING
                || action.state() == ActionState.RESOLVED
                || action.optionalId(EPHRAIM_STASHED_CARD).isPresent()) {
            return List.of();
        }
        String actionCardId = action.optionalCardId().orElse(null);
        UUID sourceCardId = action.sourceCardId().orElse(null);
        if (actionCardId == null || sourceCardId == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ephraim.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.library().stream()
                .filter(c -> actionCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(c -> !sourceCardId.equals(c.id()))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the post-combat minion-steal ability of {@code Lorenzo Detuono} ({@code 200858}):
     * if Lorenzo is ready at the end of combat and the opposing minion is not (excluding Amaranth
     * resolution), burn 5 blood to move the opposing minion to your ready region (with 1 life for
     * an ally with no life).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lorenzoStealOpposingMinion() {
        String actionId = "200858:steal_minion";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lorenzo Detuono: Burn 5 Blood to Move Non-Ready Opposing Minion to Your Ready Region")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 5
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    UUID targetId = provider.optionalId(LORENZO_STEAL_TARGET).orElse(null);
                    if (targetId == null || !game.hasView(targetId)) {
                        return false;
                    }
                    View target = game.getView(targetId);
                    Region targetRegion = target.optionalEnum(Attributes.REGION, Region.class, null);
                    return targetRegion != Region.READY
                            && targetRegion != Region.REMOVED
                            && !target.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(lorenzo -> {
                    UUID targetId = lorenzo.optionalId(LORENZO_STEAL_TARGET).orElse(null);
                    lorenzo.set(LORENZO_STEAL_TARGET, (String) null);
                    if (targetId == null || !game.hasView(targetId)
                            || lorenzo.optionalInteger(Attributes.BLOOD, 0) < 5) {
                        return;
                    }
                    View target = game.getView(targetId);
                    StandardGameActions.payBlood(lorenzo, 5);
                    UUID newCtrl = lorenzo.controllerId();
                    target.set(Attributes.CONTROLLER, newCtrl);
                    target.set(Attributes.LOCKED, false);
                    target.moveTo(Region.READY);
                    if (CardRequirements.isAlly().test(game, target)
                            && target.optionalInteger(Attributes.LIFE, 0) <= 0) {
                        target.set(Attributes.LIFE, 1);
                    }
                    game.reconcile();
                }));
    }

    /**
     * Builds the Bishop-claiming ability of {@code Monty Coven} ({@code 201008}): after Monty burns
     * a titled vampire, he can become a Bishop.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder montyBecomeBishop() {
        String actionId = "201008:become_bishop";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Monty Coven: Become a Bishop")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 0)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.BISHOP);
                    monty.set(Attributes.CITY, (String) null);
                }));
    }

    /**
     * Builds the Priscus-claiming ability of {@code Monty Coven} ({@code 201008}): after Monty
     * burns a titled vampire whose title was worth 3 or more votes, he can become a Priscus instead.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder montyBecomePriscus() {
        String actionId = "201008:become_priscus";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Monty Coven: Become a Priscus")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && provider.optionalInteger(MONTY_PENDING_TITLE_VOTES, -1) >= 3)
                .evaluate((game, av) -> av.provider().ifPresent(monty -> {
                    monty.set(MONTY_PENDING_TITLE_VOTES, (String) null);
                    monty.set(Attributes.TITLE, Title.PRISCUS);
                    monty.set(Attributes.CITY, (String) null);
                }));
    }
}
