package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for the final 19 Group 2 Part 2 vampire special-text abilities (Wave 12E).
 * <p>
 * Covers:
 * <ul>
 *   <li>{@code 200875} Lucita (ADV) (burn 2 blood during her action to cancel reaction by cap &lt;= 5 vampire; MERGED Archbishop of Aragon)</li>
 *   <li>{@code 200960} Matteus, Flesh Sculptor (burn +1 blood to play action cards requiring archbishop/cardinal; burn 1 blood for +1 intercept vs archbishop/cardinal/regent political action)</li>
 *   <li>{@code 201095} Parmenides (on entering play, predator takes control until owner's next unlock phase via {@link VampireLifecycleRules})</li>
 *   <li>{@code 201098} Patrizia Giovanni, Collector of Secrets (employ retainer from controller's ash heap at +1 blood cost)</li>
 *   <li>{@code 201140} Quentin (once/political action burn 1 blood to force a vampire to abstain)</li>
 *   <li>{@code 201344} Tariq, The Silent (-4 capacity while controlled; D enter combat with vampire; no blood hunts)</li>
 *   <li>{@code 201345} Tariq, The Silent (ADV) (-4 capacity while controlled unless MERGED; ranged strike steal 1 blood/life; MERGED Independent)</li>
 *   <li>{@code 201352} Tegyrius, Vizier (any Banu Haqim +1 stealth action put 1 allegiance counter -> considered Camarilla)</li>
 *   <li>{@code 201353} Tegyrius, Vizier (ADV) (while ready, Camarilla Banu Haqim burn 1 blood for +1 vote in polling; MERGED Banu Haqim Justicar)</li>
 *   <li>{@code 200167} The Baron (unlock phase look at hand of each Methuselah controlling a ready Giovanni)</li>
 *   <li>{@code 201363} Theo Bell (ADV) (if Gehenna in play, Justicar/Inner Circle +1 stealth political action to burn Theo; fail/cancel -> torpor)</li>
 *   <li>{@code 201364} Theron (D put 1 derangement counter on vampire; counters &gt;= capacity -> considered Malkavian antitribu)</li>
 *   <li>{@code 201383} Tori Longwood (lock after controller's minion phase if she did not perform an action this turn)</li>
 *   <li>{@code 201448} Vincent Day, Paladin and Paragon (burning The Edge for a vote grants +1 additional vote)</li>
 *   <li>{@code 201449} Violet Tremain (if hand strike inflicts &gt;= 2 damage to opposing vampire, -1 capacity at end of combat)</li>
 *   <li>{@code 201451} Virgil (D steal a retainer; +1 stealth steal all life from attached retainer as blood)</li>
 *   <li>{@code 201460} Vulture (once/turn controlled Anarch unlocks after equipping a vehicle from hand)</li>
 *   <li>{@code 201464} Watenda (once/combat cancel opposing combat card by burning blood equal to its blood/pool cost)</li>
 *   <li>{@code 201468} Wilhelm Waldburg (if title is contested, contesting cost is +1 blood for other vampires)</li>
 * </ul>
 */
public final class VampireWave12EFactories {

    /** Boolean flag on {@code Parmenides} ({@code 201095}) tracking prior uncontrolled state. */
    public static final String PARMENIDES_WAS_UNCONTROLLED = "parmenidesWasUncontrolled";

    /** Boolean flag on {@code Parmenides} ({@code 201095}) marking return to owner on owner's next unlock phase. */
    public static final String PARMENIDES_RETURN_ON_UNLOCK = "parmenidesReturnOnUnlock";

    /** Minion integer counter tracking allegiance counters placed via {@code Tegyrius} ({@code 201352}). */
    public static final String TEGYRIUS_ALLEGIANCE_COUNTERS = "tegyriusAllegianceCounters";

    /** Minion integer counter tracking derangement counters placed by {@code Theron} ({@code 201364}). */
    public static final String THERON_DERANGEMENT_COUNTERS = "theronDerangementCounters";

    /** String attribute on {@code The Baron} ({@code 200167}) recording last revealed Giovanni controllers. */
    public static final String BARON_REVEALED_PLAYERS = "baronRevealedPlayers";

    /** Boolean flag on {@code Tori Longwood} ({@code 201383}) recording whether she acted this turn. */
    public static final String TORI_ACTED_THIS_TURN = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("toriActedThisTurn");

    /** Boolean flag on {@code Tori Longwood} ({@code 201383}) recording whether post-minion lock check already ran. */
    public static final String TORI_POST_MINION_CHECKED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("toriPostMinionChecked");

    /** Combat integer tracking hand-strike damage dealt by {@code Violet Tremain} ({@code 201449}). */
    public static final String VIOLET_HAND_DAMAGE = "violetHandDamage";

    /** Combat UUID attribute recording opposing vampire suffering -1 capacity from {@code Violet Tremain} ({@code 201449}). */
    public static final String VIOLET_CAP_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("violetCapTarget");

    /** Boolean flag on {@code Vulture} ({@code 201460}) tracking once-per-turn Anarch vehicle unlock. */
    public static final String VULTURE_UNLOCK_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("vultureUnlockUsed");

    /** Action attribute storing extra intercept gained by {@code Matteus} ({@code 200960}) for the current action. */
    public static final String MATTEUS_INTERCEPT_BONUS = "matteusInterceptBonus";

    /** Referendum boolean flag recording that {@code Quentin} ({@code 201140}) already used his abstain ability. */
    public static final String QUENTIN_USED_IN_REF = "quentinUsedInRef";

    private VampireWave12EFactories() {
    }

    /**
     * Builds the optional once-per-turn post-action unlock ability of {@code Vulture}
     * ({@code 201460}): in the {@link ActionState#POST_ACTION} step after a controlled Anarch
     * successfully equips with a vehicle from hand, unlock that Anarch.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder vulturePostEquipVehicleUnlock() {
        String actionId = "201460:unlock_after_vehicle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Vulture: Unlock Controlled Anarch After Equipping Vehicle")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalBoolean(VULTURE_UNLOCK_USED, false)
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
                    if (actor == null
                            || actor.isContested()
                            || !actor.optionalBoolean(Attributes.LOCKED, false)
                            || !subject.id().equals(actor.controllerId())
                            || !hasSect(Sect.ANARCH).test(game, actor)) {
                        return false;
                    }
                    Card resolvedCard = action.sourceCard().flatMap(View::optionalCard)
                            .or(() -> action.optionalCardId().map(game.cards()::byId))
                            .orElse(null);
                    return resolvedCard != null && resolvedCard.isVehicle();
                })
                .evaluate((game, av) -> av.provider().ifPresent(vulture -> game.view().currentAction()
                        .flatMap(ActionView::actingMinion)
                        .ifPresent(actor -> {
                            actor.set(Attributes.LOCKED, false);
                            vulture.set(VULTURE_UNLOCK_USED, true);
                            game.reconcile();
                        })));
    }

    /**
     * Builds the reaction-cancellation ability of {@code Lucita (ADV)} ({@code 200875}): during
     * an action Lucita performs, burn 2 blood to cancel a reaction card played by a vampire with
     * capacity 5 or less (its cost is not paid).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucitaAdvCancelReaction() {
        return GameActionDefinitionBuilder.create("200875:cancel_reaction")
                .name("Lucita (ADV): Burn 2 Blood to Cancel Reaction by Cap <= 5 Vampire")
                .use()
                .cancelWindow()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 2
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !subject.id().equals(act.actingMinionId())) {
                                return false;
                            }
                            GameActionView pending = game.view().currentGameAction().orElse(null);
                            if (pending == null) {
                                return false;
                            }
                            boolean isReactionCard = pending.provider()
                                    .flatMap(View::optionalCard)
                                    .map(c -> "Reaction".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false);
                            if (!isReactionCard) {
                                return false;
                            }
                            return pending.subject()
                                    .filter(s -> isVampire().test(game, s)
                                            && s.integerValue(Attributes.CAPACITY, 0).value() <= 5)
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(lucita -> {
                    if (lucita.optionalInteger(Attributes.BLOOD, 0) < 2) {
                        return;
                    }
                    StandardGameActions.payBlood(lucita, 2);
                    av.cancelParent();
                }));
    }

    /**
     * Cost modifier for {@code Matteus, Flesh Sculptor} ({@code 200960}): playing an action card
     * requiring an archbishop or cardinal costs Matteus 1 additional blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier matteusArchbishopCardinalActionSurcharge() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingMinion() == null
                    || ctx.payingMinion().isContested()
                    || !"200960".equals(ctx.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!"Action".equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            String reqTitle = ctx.card().get(Card.TITLE);
            boolean reqArchOrCard = reqTitle != null
                    && (reqTitle.toLowerCase(java.util.Locale.ROOT).contains("archbishop")
                            || reqTitle.toLowerCase(java.util.Locale.ROOT).contains("cardinal"));
            return reqArchOrCard ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the conditional intercept ability of {@code Matteus, Flesh Sculptor} ({@code 200960}):
     * burn 1 blood to get {@code +1} intercept against an archbishop, cardinal, or regent attempting
     * a political action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder matteusBurnBloodForIntercept() {
        return GameActionDefinitionBuilder.create("200960:burn_intercept")
                .name("Matteus: Burn 1 Blood for +1 Intercept vs Archbishop/Cardinal/Regent Political Action")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null
                                    || act.actionKind() != net.vekn.vtes.enums.ActionKind.POLITICAL) {
                                return false;
                            }
                            return act.actingMinion()
                                    .filter(actor -> hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT)
                                            .test(game, actor))
                                    .isPresent();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(matteus -> {
                    ActionView act = game.view().currentAction().orElse(null);
                    if (act == null || matteus.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(matteus, 1);
                    act.set(MATTEUS_INTERCEPT_BONUS,
                            act.optionalInteger(MATTEUS_INTERCEPT_BONUS, 0) + 1);
                }));
    }

    /**
     * Builds the ash-heap retainer employment action of {@code Patrizia Giovanni, Collector of
     * Secrets} ({@code 201098}): employ a retainer from controller's ash heap as an action whose
     * cost is increased by 1 blood (requirements and cost apply as normal).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder patriziaEmployAshRetainer() {
        return GameActionDefinitionBuilder.create("201098:employ_ash_retainer")
                .name("Patrizia Giovanni: Employ Retainer from Ash Heap (+1 Blood Cost)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View patrizia = action.actingMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (patrizia == null || ret == null
                                    || ret.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            Card card = ret.optionalCard().orElse(null);
                            if (card == null) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(patrizia.controllerId());
                            int bloodCost = parseIntSafe(card.get(Card.BLOOD_COST), 0) + 1;
                            int poolCost = parseIntSafe(card.get(Card.POOL_COST), 0);
                            if (patrizia.optionalInteger(Attributes.BLOOD, 0) < bloodCost
                                    || (poolCost > 0 && (ctrl == null || ctrl.pool() < poolCost))) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(patrizia, bloodCost);
                            }
                            if (poolCost > 0 && ctrl != null) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            ret.set(Attributes.CONTROLLER, patrizia.controllerId());
                            int cardLife = parseIntSafe(card.get(Card.LIFE), 0);
                            int baseLife = cardLife > 0 ? cardLife : 1;
                            ret.set(Attributes.LIFE, baseLife);
                            ret.moveTo(Region.IN_PLAY);
                            patrizia.attachView(ret);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(p -> findEmployableAshRetainers(av.game(), p))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findEmployableAshRetainers(game, subject).isEmpty()));
    }

    private static List<UUID> findEmployableAshRetainers(Game game, View patrizia) {
        PlayerView ctrl = game.view().player(patrizia.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int availBlood = patrizia.optionalInteger(Attributes.BLOOD, 0);
        int availPool = ctrl.pool();
        return ctrl.ashHeap().stream()
                .filter(c -> {
                    Card card = c.optionalCard().orElse(null);
                    if (card == null || !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                        return false;
                    }
                    if (availBlood < parseIntSafe(card.get(Card.BLOOD_COST), 0) + 1
                            || availPool < parseIntSafe(card.get(Card.POOL_COST), 0)) {
                        return false;
                    }
                    String clan = card.get(Card.CLAN);
                    if (clan != null && !clan.isBlank() && !hasClan(clan).test(game, patrizia)) {
                        return false;
                    }
                    return true;
                })
                .map(View::id)
                .toList();
    }

    /**
     * Builds the referendum abstention ability of {@code Quentin} ({@code 201140}): once each
     * political action, Quentin may burn 1 blood to force a vampire to abstain (canceling that
     * vampire's votes and ballots).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder quentinForceAbstain() {
        return GameActionDefinitionBuilder.create("201140:force_abstain")
                .name("Quentin: Burn 1 Blood to Force a Vampire to Abstain")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findNonAbstainingReadyVampires(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && !ref.optionalBoolean(QUENTIN_USED_IN_REF, false)
                                    && !findNonAbstainingReadyVampires(game).isEmpty();
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(quentin -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (ref == null || targetId == null || quentin.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(quentin, 1);
                    ref.cancelMinionVotesAndAbstain(targetId, "Quentin");
                    ref.set(QUENTIN_USED_IN_REF, true);
                }));
    }

    private static List<UUID> findNonAbstainingReadyVampires(Game game) {
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isVampire().test(game, v))
                .filter(v -> ref == null || !ref.isMinionAbstaining(v.id()))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code -4} capacity modifier for {@code Tariq, The Silent} ({@code 201344} base
     * and {@code 201345} ADV when not merged): while Tariq is controlled, he gets {@code -4}
     * capacity.
     *
     * @param skipWhenMerged {@code true} for {@code Tariq (ADV)} ({@code 201345}) whose merged text
     *                       removes the capacity penalty
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect tariqCapacityReduction(boolean skipWhenMerged) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.CAPACITY;
            }

            @Override
            public Value<String> alter(Value<String> value) {
                return value;
            }

            @Override
            public Value<String> alter(View host, Value<String> value) {
                if (host == null || host.isContested() || !host.isInPlay()) {
                    return value;
                }
                if (skipWhenMerged && host.optionalBoolean(Attributes.MERGED, false)) {
                    return value;
                }
                int current = parseIntSafe(value != null ? value.value() : null, 0);
                return (value != null ? value : Value.of(Integer.toString(current)))
                        .alter(Integer.toString(Math.max(1, current - 4)),
                                "Tariq, The Silent (-4 capacity while controlled)");
            }
        };
    }

    /**
     * Builds the innate ranged steal-1-blood-or-life combat strike of {@code Tariq, The Silent
     * (ADV)} ({@code 201345}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder tariqAdvRangedStealStrike() {
        return CombatEffectDefinition.builder("201345:combat")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder("201345:steal", StrikeKind.SPECIAL)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opponent = game.getView(oppId);
                            boolean oppAlly = isAlly().test(game, opponent);
                            int available = oppAlly
                                    ? opponent.optionalInteger(Attributes.LIFE, 0)
                                    : opponent.optionalInteger(Attributes.BLOOD, 0);
                            if (available >= 1) {
                                if (oppAlly) {
                                    opponent.set(Attributes.LIFE, available - 1);
                                } else {
                                    StandardGameActions.payBlood(opponent, 1);
                                }
                                StandardGameActions.gainBloodCapped(striker, 1);
                            }
                        })
                        .build());
    }

    /**
     * Builds the global Banu Haqim allegiance action provided by ready {@code Tegyrius, Vizier}
     * ({@code 201352}): any Banu Haqim can put 1 allegiance counter on themselves as a {@code +1}
     * stealth action (making them considered Camarilla).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tegyriusPutAllegianceCounter() {
        return GameActionDefinitionBuilder.create("201352:put_allegiance")
                .name("Tegyrius, Vizier: Put 1 Allegiance Counter on Self (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> actor.set(
                                TEGYRIUS_ALLEGIANCE_COUNTERS,
                                actor.optionalInteger(TEGYRIUS_ALLEGIANCE_COUNTERS, 0) + 1))))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && isReadyAndUnlocked().test(game, subject)
                        && hasClan("Banu Haqim").test(game, subject));
    }

    /**
     * Builds the polling-step vote ability provided by ready {@code Tegyrius, Vizier (ADV)}
     * ({@code 201353}): each Camarilla Banu Haqim can burn 1 blood to get {@code +1} vote during
     * the polling step of any referendum.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tegyriusAdvCamarillaBanuVote() {
        return GameActionDefinitionBuilder.create("201353:camarilla_banu_vote")
                .name("Tegyrius (ADV): Camarilla Banu Haqim Burn 1 Blood for +1 Vote")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !isReady().test(game, subject)
                            || subject.isContested()
                            || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                            || !hasClan("Banu Haqim").test(game, subject)
                            || !hasSect(Sect.CAMARILLA).test(game, subject)) {
                        return false;
                    }
                    return game.view().currentReferendum()
                            .filter(ref -> ref.state() == ReferendumState.POLLING)
                            .isPresent();
                })
                .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null || vamp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(vamp, 1);
                    ref.addMinionBonusVotes(vamp.id(), 1);
                }));
    }

    /**
     * Builds the unlock-phase hand-reveal ability of {@code The Baron} ({@code 200167}): during
     * controller's unlock phase while ready, look at the hand of each Methuselah controlling a
     * ready Giovanni.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theBaronLookAtGiovanniHands() {
        String actionId = "200167:look_at_giovanni_hands";
        return GameActionDefinitionBuilder.create(actionId)
                .name("The Baron: Look at Hand of Each Methuselah Controlling a Ready Giovanni")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.UNLOCK
                        && isActivePlayer().test(game, subject)
                        && !findGiovanniControllers(game).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(baron -> {
                    List<PlayerView> targets = findGiovanniControllers(game);
                    StringBuilder ids = new StringBuilder();
                    for (PlayerView p : targets) {
                        if (!ids.isEmpty()) {
                            ids.append(',');
                        }
                        ids.append(p.id());
                        String handSummary = p.hand().isEmpty()
                                ? "(empty hand)"
                                : String.join(", ", p.hand().stream()
                                        .map(c -> c.optionalCard().map(Card::name).orElse(c.id().toString()))
                                        .toList());
                        game.view().recordActionStatusLog(
                                baron.controllerId(),
                                baron.id(),
                                "200167:hand_reveal",
                                "The Baron: looked at Giovanni controller's hand",
                                handSummary);
                    }
                    baron.set(BARON_REVEALED_PLAYERS, ids.toString());
                    baron.markUsedThisTurn(actionId);
                }));
    }

    private static List<PlayerView> findGiovanniControllers(Game game) {
        if (game.view().players() == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .filter(p -> p.controlledPermanents().stream().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isContested()
                                && isVampire().test(game, v)
                                && hasClan("Giovanni").test(game, v)))
                .toList();
    }

    /**
     * Builds the Gehenna referendum action provided on {@code Theo Bell (ADV)} ({@code 201363}):
     * while any Gehenna card is in play, any justicar or Inner Circle member can call a referendum
     * to burn Theo as a {@code +1} stealth political action; if it fails or is canceled, the acting
     * vampire goes to torpor.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theoBellAdvGehennaBurnReferendum() {
        return GameActionDefinitionBuilder.create("201363:gehenna_burn_referendum")
                .name("Call Referendum to Burn Theo Bell (ADV) (+1 Stealth Political)")
                .action(ActionDefinition.builder().political().baseStealth(1))
                .political(ReferendumDefinition.builder("201363:ref")
                        .resolvePassed((game, ref) -> game.views()
                                .filter(View::isInPlay)
                                .filter(v -> "201363".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .toList()
                                .forEach(View::burn))
                        .resolveFailed((game, ref) -> ref.callingMinionId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(caller -> {
                                    caller.moveTo(Region.TORPOR);
                                    caller.set(Attributes.LOCKED, true);
                                    game.reconcile();
                                })))
                .assignable(isVampire())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && subject != null
                        && isReadyAndUnlocked().test(game, subject)
                        && hasAnyTitle(Title.JUSTICAR, Title.INNER_CIRCLE).test(game, subject)
                        && game.views().anyMatch(v -> v.isInPlay()
                                && v.optionalCard().map(Card::isGehenna).orElse(false)));
    }

    /**
     * Builds the directed derangement-counter action of {@code Theron} ({@code 201364}): put 1
     * derangement counter on a vampire as a {@code Ⓓ} action (when counters {@code >=} capacity,
     * that vampire is considered Malkavian antitribu).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder theronPutDerangementCounter() {
        return GameActionDefinitionBuilder.create("201364:put_derangement")
                .name("Theron: Put 1 Derangement Counter on a Vampire (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(target -> target.set(
                                        THERON_DERANGEMENT_COUNTERS,
                                        target.optionalInteger(THERON_DERANGEMENT_COUNTERS, 0) + 1))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> isVampire().test(av.game(), v))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !subject.isContested()));
    }

    /**
     * Builds the directed retainer-stealing action of {@code Virgil} ({@code 201451}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder virgilStealRetainer() {
        return GameActionDefinitionBuilder.create("201451:steal_retainer")
                .name("Virgil: Steal a Retainer (D)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion().orElse(null);
                            View host = action.targetMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || host == null || ret == null || !ret.isInPlay()) {
                                return;
                            }
                            host.detachView(ret);
                            ret.set(Attributes.CONTROLLER, virgil.controllerId());
                            virgil.attachView(ret);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(v -> findMinionsWithRetainers(av.game(), v.id()))
                                .orElse(List.of()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(av.game()::hasView)
                                .map(av.game()::getView)
                                .map(host -> host.attachedViews().stream()
                                        .filter(View::isInPlay)
                                        .filter(att -> att.optionalCard()
                                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findMinionsWithRetainers(game, subject.id()).isEmpty()));
    }

    private static List<UUID> findMinionsWithRetainers(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested() && !excludeId.equals(v.id()))
                .filter(v -> v.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && att.optionalCard()
                                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                .orElse(false)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the {@code +1} stealth life-steal action of {@code Virgil} ({@code 201451}): steal
     * all of the life from a retainer attached to Virgil (as blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder virgilDrainRetainer() {
        return GameActionDefinitionBuilder.create("201451:drain_retainer")
                .name("Virgil: Steal All Life from Attached Retainer (+1 Stealth)")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> {
                            View virgil = action.actingMinion().orElse(null);
                            View ret = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (virgil == null || ret == null || !ret.isInPlay()
                                    || !virgil.id().equals(ret.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                return;
                            }
                            int life = ret.optionalInteger(Attributes.LIFE, 0);
                            if (life > 0) {
                                ret.set(Attributes.LIFE, 0);
                                StandardGameActions.gainBloodCapped(virgil, life);
                            }
                            ret.burn();
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(v -> findAttachedRetainersWithLife(v))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findAttachedRetainersWithLife(subject).isEmpty()));
    }

    private static List<UUID> findAttachedRetainersWithLife(View host) {
        return host.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(att -> att.optionalInteger(Attributes.LIFE, 0) > 0)
                .filter(att -> att.optionalCard()
                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-combat combat-card cancellation ability of {@code Watenda}
     * ({@code 201464}): cancel the effect of a combat card played by the opposing minion by
     * burning blood equal to its blood or pool cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder watendaCancelCombatCard() {
        String actionId = "201464:cancel_combat_card";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Watenda: Burn Blood Equal to Cost to Cancel Opposing Combat Card")
                .use()
                .cancelWindow()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        (game, subject) -> {
                            if (subject == null || subject.isContested()
                                    || subject.isUsedInCombat(actionId)
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            GameActionView pending = game.view().currentGameAction().orElse(null);
                            if (pending == null || oppId == null
                                    || !pending.subjectId().map(oppId::equals).orElse(false)) {
                                return false;
                            }
                            Card played = pending.provider().flatMap(View::optionalCard).orElse(null);
                            if (played == null || !"Combat".equalsIgnoreCase(played.get(Card.TYPE))) {
                                return false;
                            }
                            int cost = parseIntSafe(played.get(Card.BLOOD_COST), 0)
                                    + parseIntSafe(played.get(Card.POOL_COST), 0);
                            return subject.optionalInteger(Attributes.BLOOD, 0) >= cost;
                        }))
                .evaluate((game, av) -> av.subject().ifPresent(watenda -> {
                    GameActionView pending = av.parent();
                    Card played = pending != null
                            ? pending.provider().flatMap(View::optionalCard).orElse(null)
                            : null;
                    int cost = played != null
                            ? parseIntSafe(played.get(Card.BLOOD_COST), 0)
                                    + parseIntSafe(played.get(Card.POOL_COST), 0)
                            : 0;
                    if (cost > 0) {
                        if (watenda.optionalInteger(Attributes.BLOOD, 0) < cost) {
                            return;
                        }
                        StandardGameActions.payBlood(watenda, cost);
                    }
                    watenda.markUsedInCombat(actionId);
                    av.cancelParent();
                }));
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
