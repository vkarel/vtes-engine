package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10C.
 * <p>
 * Covers active abilities, combat effects, cost modifiers, attribute effects, and serialized
 * markers for 20 Group 3 vampires:
 * <ul>
 *   <li>{@code 200651} J. Oswald "Ozzy" Hyde-White (unlock d6: 1-2 = +1 stealth; 5-6 = -1 bleed &amp; +1 strength)</li>
 *   <li>{@code 200661} Jacob, The Glitch (+4 capacity while controlled; predator master action + discard master -> controller discards hand &amp; redraws)</li>
 *   <li>{@code 200679} Jason, The World's Voice (blocker burns 1 blood after combat via card modifiers and triggers; once/action burn 1 blood for +1 bleed)</li>
 *   <li>{@code 200694} Jeremy MacNeil (ADV) (D enter combat with younger vampire of predator/prey; MERGED Baron of Los Angeles)</li>
 *   <li>{@code 200695} Jeremy Talbot (unlock phase: even pool -> +1 blood, odd pool -> -1 blood via card modifiers and triggers)</li>
 *   <li>{@code 200708} Joaquin Murietta (round 1 optional limited additional strike; long-range gun +1 damage via card modifiers and triggers)</li>
 *   <li>{@code 200716} John Paleologus (unlock phase: burn 2 blood to burn 1 pool from prey)</li>
 *   <li>{@code 200726} Joshua Tarnopolski (allies &amp; retainers cost 1 less pool/blood; +2 strength vs Sabbat vampire)</li>
 *   <li>{@code 200742} Kahina the Sorceress (+1 stealth political action: 1 damage to each minion with controller's corruption counters)</li>
 *   <li>{@code 200762} Katarina Kornfeld (+1 stealth if another controlled ready vampire is a prince — via card modifiers and triggers)</li>
 *   <li>{@code 200764} Katherine Stoddard (once/turn while ready: discard [aus] card from hand and draw back up to hand size)</li>
 *   <li>{@code 200766} Kazimir Savostin (if Kazimir blocks, 1 optional press in resulting combat)</li>
 *   <li>{@code 200839} Lisa Noble (-1 strength on round 1 of combat)</li>
 *   <li>{@code 200872} Lucina (+1 strength vs capacity &lt;= 4 vampire; unlock with Edge -> +1 blood via card modifiers and triggers)</li>
 *   <li>{@code 200873} Lucinde, Alastor (D enter combat with ready opponent non-Camarilla vampire; unlock burn Edge -> +1 blood)</li>
 *   <li>{@code 200903} Maldavis (any ready primogen may burn 1 blood from Maldavis as +1 stealth D action; -1 bleed vs ready primogen)</li>
 *   <li>{@code 200904} Maldavis (ADV) (primogen +1 vote in her referendums via card modifiers and triggers; MERGED Baron of Chicago)</li>
 *   <li>{@code 200915} Marcus Vitel (+1 stealth D action burn a retainer; ready prince -> controlled Sabbat +1 bleed vs Camarilla)</li>
 *   <li>{@code 200916} Marcus Vitel (ADV) (any Brujah D enter combat with Marcus; MERGED ready Sabbat -> controlled Sabbat +1 bleed vs Camarilla)</li>
 *   <li>{@code 200927} Marie Faucigny (once/combat burn 1 blood to strike: dodge; non-weapon equipment cost -1 blood/pool)</li>
 * </ul>
 */
public final class VampireWave10CFactories {

    /** Serialized vampire attribute storing Ozzy's current unlock d6 result (1..6). */
    public static final String OZZY_DIE_RESULT = "ozzyDieResult";

    /** Optional serialized test override forcing Ozzy's next unlock d6 roll (1..6). */
    public static final String OZZY_FORCED_ROLL = "ozzyForcedRoll";

    /** Serialized vampire attribute storing the blocking vampire UUID to burn 1 blood after Jason's combat. */
    public static final String JASON_BLOCKER_TO_BURN = "jasonBlockerToBurn";

    /** Serialized vampire attribute storing the action UUID in which Jason used his +1 bleed ability. */
    private static final String JASON_BLEED_ACTION_ID = "jasonBleedActionId";

    private VampireWave10CFactories() {
    }

    /**
     * Builds the conditional {@code +1} strength effect of {@code J. Oswald "Ozzy" Hyde-White}
     * ({@code 200651}), active when his unlock d6 roll is 5 or 6.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect ozzyRollStrengthBonus() {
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
                if (host == null || host.isContested()) {
                    return value;
                }
                int roll = host.optionalInteger(OZZY_DIE_RESULT, 0);
                if (roll != 5 && roll != 6) {
                    return value;
                }
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 1;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 1), "Ozzy Hyde-White (roll 5-6: +1 strength)");
            }
        };
    }

    /**
     * Builds the {@code +4} controlled capacity bonus of {@code Jacob, The Glitch} ({@code 200661}).
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect jacobControlledCapacityBonus() {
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
                int base = value != null && value.value() != null ? Integer.parseInt(value.value()) : 2;
                return (value != null ? value : Value.of(Integer.toString(base)))
                        .alter(Integer.toString(base + 4), "Jacob, The Glitch (+4 capacity while controlled)");
            }
        };
    }

    /**
     * Builds the predator master-phase hand-discard ability provided by {@code Jacob, The Glitch}
     * ({@code 200661}): Jacob's controller's predator can spend a master phase action and discard
     * a master card from hand to force Jacob's controller to discard their hand and draw back up
     * to hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jacobPredatorHandWipe() {
        return GameActionDefinitionBuilder.create("200661:predator_hand_wipe")
                .name("Jacob, The Glitch: Spend Master Action & Discard Master Card to Force Prey to Redraw Hand")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> {
                            PlayerView pred = av.game().view().player(av.controllerId());
                            return pred == null ? List.of() : pred.hand().stream()
                                    .filter(c -> c.optionalCard()
                                            .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                            .orElse(false))
                                    .map(CardView::id)
                                    .toList();
                        })
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !(subject instanceof PlayerView pred)
                            || game.view().phase() != Phase.MASTER
                            || !pred.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || pred.masterActions() < 1) {
                        return false;
                    }
                    PlayerView jacobCtrl = game.view().player(provider.controllerId());
                    if (jacobCtrl == null || jacobCtrl.isOusted()
                            || jacobCtrl.predator() == null
                            || !pred.id().equals(jacobCtrl.predator().id())) {
                        return false;
                    }
                    return pred.hand().stream()
                            .anyMatch(c -> c.optionalCard()
                                    .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                                    .orElse(false));
                })
                .evaluate((game, av) -> av.provider().ifPresent(jacob -> {
                    PlayerView pred = game.view().player(av.controllerId());
                    PlayerView jacobCtrl = game.view().player(jacob.controllerId());
                    UUID discardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (pred == null || jacobCtrl == null || discardId == null || !game.hasView(discardId)) {
                        return;
                    }
                    pred.set(Attributes.MASTER_ACTIONS, Math.max(0, pred.masterActions() - 1));
                    game.getView(discardId).moveTo(Region.ASH_HEAP);
                    pred.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, pred.id());
                    for (CardView card : List.copyOf(jacobCtrl.hand())) {
                        card.moveTo(Region.ASH_HEAP);
                    }
                    jacobCtrl.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, jacobCtrl.id());
                }));
    }

    /**
     * Builds the once-per-action bleed boost of {@code Jason, The World's Voice} ({@code 200679}):
     * during a bleed action he performs before resolution, burn 1 blood for {@code +1} bleed.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jasonBurnBloodForBleed() {
        return GameActionDefinitionBuilder.create("200679:burn_for_bleed")
                .name("Jason, The World's Voice: Burn 1 Blood for +1 Bleed (Once Per Action)")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.actionKind() == ActionKind.BLEED
                            && provider.id().equals(action.actingMinionId())
                            && action.state() != ActionState.RESOLVING
                            && action.state() != ActionState.RESOLVED
                            && !action.id().toString().equals(provider.optionalString(JASON_BLEED_ACTION_ID).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(jason -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (jason.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(jason, 1);
                                jason.set(JASON_BLEED_ACTION_ID, action.id().toString());
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the enter-combat action of {@code Jeremy MacNeil (ADV)} ({@code 200694}): enter
     * combat with a younger vampire controlled by your predator or prey as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jeremyMacNeilEnterCombat() {
        String actionId = "200694:enter_combat_younger";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jeremy MacNeil (ADV): Enter Combat with a Younger Predator or Prey Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(jeremy -> findYoungerNeighborVampires(av.game(), jeremy))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findYoungerNeighborVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findYoungerNeighborVampires(Game game, View jeremy) {
        PlayerView ctrl = game.view().player(jeremy.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        int cap = jeremy.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(jeremy.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < cap)
                .filter(v -> {
                    UUID cid = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return cid != null && !cid.equals(ctrl.id()) && (cid.equals(preyId) || cid.equals(predId));
                })
                .map(View::id)
                .toList();
    }

    /**
     * Builds the round-1 limited additional strike ability of {@code Joaquin Murietta}
     * ({@code 200708}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder joaquinRound1AdditionalStrike() {
        String actionId = "200708:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Joaquin Murietta: Gain 1 Optional Additional Strike (Limited) in Round 1")
                .combat(CombatEffectDefinition.builder("200708:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        hasCombatImpulse(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !subject.isUsedInCombat(actionId)
                                && game.view().currentCombat().map(c -> c.round() == 1).orElse(false)))
                .evaluate((game, av) -> av.subject().ifPresent(j -> j.markUsedInCombat(actionId)));
    }

    /**
     * Builds the unlock-phase pool-burn ability of {@code John Paleologus} ({@code 200716}): if
     * ready during your unlock phase, burn 2 blood to burn 1 pool from your prey.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder johnPaleologusUnlockBurnPreyPool() {
        String actionId = "200716:unlock_burn_prey_pool";
        return GameActionDefinitionBuilder.create(actionId)
                .name("John Paleologus: Burn 2 Blood to Burn 1 Pool from Prey")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 2
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && !provider.isUsedThisTurn(actionId))
                .evaluate((game, av) -> av.provider().ifPresent(john -> {
                    if (john.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                        StandardGameActions.payBlood(john, 2);
                        john.markUsedThisTurn(actionId);
                        PlayerView ctrl = game.view().player(john.controllerId());
                        PlayerView prey = ctrl != null ? ctrl.prey() : null;
                        if (prey != null) {
                            StandardGameActions.payPool(game, prey, 1);
                        }
                    }
                }));
    }

    /**
     * Builds the ally/retainer cost discount of {@code Joshua Tarnopolski} ({@code 200726}):
     * allies and retainers cost Joshua 1 less pool or blood to recruit or employ.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier joshuaAllyRetainerDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200726".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            if (!card.isAlly() && !"Retainer".equalsIgnoreCase(card.get(Card.TYPE))) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the conditional {@code +2} strength bonus of {@code Joshua Tarnopolski}
     * ({@code 200726}) in combat with a Sabbat vampire.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect joshuaSabbatStrengthBonus() {
        return conditionalCombatStrength(
                2,
                "Joshua Tarnopolski (+2 strength vs Sabbat vampire)",
                (game, combat, host, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && CardRequirements.hasSect(Sect.SABBAT).test(game, opp));
    }

    /**
     * Builds the conditional {@code -1} strength penalty of {@code Lisa Noble} ({@code 200839})
     * on the first round of combat.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect lisaNobleRound1StrengthPenalty() {
        return conditionalCombatStrength(
                -1,
                "Lisa Noble (-1 strength round 1)",
                (game, combat, host, opp) -> combat.round() == 1);
    }

    /**
     * Builds the conditional {@code +1} strength bonus of {@code Lucina} ({@code 200872}) in
     * combat with a vampire of capacity 4 or less.
     *
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect lucinaYoungerVampStrengthBonus() {
        return conditionalCombatStrength(
                1,
                "Lucina (+1 strength vs capacity <= 4 vampire)",
                (game, combat, host, opp) -> opp != null
                        && CardRequirements.isVampire().test(game, opp)
                        && opp.integerValue(Attributes.CAPACITY, 0).value() <= 4);
    }

    @FunctionalInterface
    private interface CombatStrengthPredicate {
        boolean test(Game game, CombatView combat, View host, View opponent);
    }

    private static AttributeEffect conditionalCombatStrength(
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
     * Builds the political action of {@code Kahina the Sorceress} ({@code 200742}): +1 stealth
     * political action calling a referendum to inflict 1 damage on each minion who has any of her
     * controller's corruption counters.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kahinaCorruptionReferendum() {
        String actionId = "200742:corruption_ref";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kahina the Sorceress: Call Referendum to Inflict 1 Damage on Corrupted Minions (+1 Stealth)")
                .action(ActionDefinition.builder(actionId).political().baseStealth(1))
                .political(ReferendumDefinition.builder("200742:ref")
                        .resolvePassed((game, ref) -> {
                            UUID callerCtrl = ref.callingPlayerId();
                            game.views()
                                    .filter(View::isInPlay)
                                    .filter(v -> CardRequirements.isMinion().test(game, v))
                                    .filter(v -> StandardGameActions.corruptionCounters(v, callerCtrl) >= 1)
                                    .toList()
                                    .forEach(m -> VampireWave9DFactories.applyOneDamageToMinion(game, m));
                        }))
                .assignable(isVampire())
                .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()));
    }

    /**
     * Builds the once-per-turn Auspex cycling ability of {@code Katherine Stoddard}
     * ({@code 200764}): once during your turn while ready, discard a card requiring Auspex
     * {@code [aus]} from hand and draw back up to hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder katherineDiscardAusToDraw() {
        String actionId = "200764:discard_aus_draw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Katherine Stoddard: Discard [aus] Card from Hand and Draw Back Up")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(k -> findAusHandCards(av.game(), k.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && !provider.isUsedThisTurn(actionId)
                        && !findAusHandCards(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(katherine -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (cardId == null || !game.hasView(cardId)) {
                        return;
                    }
                    katherine.markUsedThisTurn(actionId);
                    PlayerView ctrl = game.view().player(katherine.controllerId());
                    game.getView(cardId).moveTo(Region.ASH_HEAP);
                    if (ctrl != null) {
                        ctrl.reconcile();
                        GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                    }
                }));
    }

    private static List<UUID> findAusHandCards(Game game, UUID playerId) {
        PlayerView ctrl = game.view().player(playerId);
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.AUSPEX) != null
                                && !card.get(Disciplines.AUSPEX).isBlank())
                        .orElse(false))
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the blocker optional press combat effect of {@code Kazimir Savostin} ({@code 200766}):
     * if Kazimir blocks, he gets 1 optional press during the resulting combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder kazimirBlockerPress() {
        return CombatEffectDefinition.builder("200766:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200766:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && minion != null
                                && minion.id().equals(cv.defendingMinionId())
                                && cv.parentActionId().isPresent())
                        .build());
    }

    /**
     * Builds the enter-combat action of {@code Lucinde, Alastor} ({@code 200873}): enter combat
     * with any ready non-Camarilla vampire controlled by another Methuselah as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucindeEnterCombatAction() {
        String actionId = "200873:enter_combat_non_cam";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lucinde, Alastor: Enter Combat with an Opponent's Non-Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(l -> findOpponentNonCamarilla(av.game(), l))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOpponentNonCamarilla(game, actor).isEmpty()));
    }

    private static List<UUID> findOpponentNonCamarilla(Game game, View lucinde) {
        UUID ctrlId = lucinde.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the unlock-phase Edge-burning ability of {@code Lucinde, Alastor} ({@code 200873}):
     * during your unlock phase, burn The Edge to give Lucinde 1 blood from the blood bank.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucindeUnlockBurnEdgeForBlood() {
        return GameActionDefinitionBuilder.create("200873:unlock_burn_edge")
                .name("Lucinde, Alastor: Burn The Edge for +1 Blood")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.UNLOCK
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(lucinde -> {
                    game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                    StandardGameActions.gainBloodCapped(lucinde, 1);
                }));
    }

    /**
     * Builds the vulnerability action provided by {@code Maldavis} ({@code 200903}): any ready
     * primogen can burn 1 blood from Maldavis as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder maldavisPrimogenBurnBlood() {
        String actionId = "200903:primogen_burn_blood";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maldavis: Burn 1 Blood from Maldavis (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(maldavis -> {
                            if (maldavis.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maldavis, 1);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(
                        isVampire(),
                        (game, v) -> v != null && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRIMOGEN))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && "200903".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

    /**
     * Builds the retainer-burning action of {@code Marcus Vitel} ({@code 200915}): burn a retainer
     * as a +1 stealth directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marcusVitelBurnRetainerAction() {
        String actionId = "200915:burn_retainer";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcus Vitel: Burn a Retainer (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(View::isInPlay)
                                .ifPresent(retainer -> retainer.burn(Region.ASH_HEAP))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.game().views()
                                .filter(View::isInPlay)
                                .filter(v -> !v.isContested())
                                .filter(v -> v.optionalCard()
                                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && v.optionalCard()
                                        .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                                        .orElse(false))));
    }

    /**
     * Builds the vulnerability action provided by {@code Marcus Vitel (ADV)} ({@code 200916}): any
     * Brujah can enter combat with Marcus as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marcusAdvBrujahEnterCombat() {
        String actionId = "200916:brujah_enter_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marcus Vitel (ADV): Brujah Enter Combat with Marcus")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .enterCombat()
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.game().views()
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                .filter(v -> !v.isContested())
                                .filter(v -> "200916".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Brujah")))
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> game.views().anyMatch(v ->
                                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                        && !v.isContested()
                                        && "200916".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))));
    }

    /**
     * Builds the once-per-combat dodge ability of {@code Marie Faucigny} ({@code 200927}): burn 1
     * blood to strike: dodge.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marieFaucignyBurnForDodge() {
        String actionId = "200927:dodge_ability";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Marie Faucigny: Burn 1 Blood to Strike: Dodge")
                .combat(CombatEffectDefinition.builder("200927:dodge_effect")
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder("200927:dodge", StrikeKind.DODGE)
                                .allowedRanges(EnumSet.of(CombatRange.CLOSE, CombatRange.LONG))
                                .build()))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isCombatant(),
                        inCombatStep(CombatStep.CHOOSE_STRIKES),
                        canPayBlood(1),
                        (game, subject) -> subject != null && !subject.isUsedInCombat(actionId)))
                .evaluate((game, av) -> av.subject().ifPresent(marie -> {
                    StandardGameActions.payBlood(marie, 1);
                    marie.markUsedInCombat(actionId);
                }));
    }

    /**
     * Builds the non-weapon equipment discount of {@code Marie Faucigny} ({@code 200927}):
     * non-weapon equipment (including equipment locations per LSJ 20080109) cost her 1 less blood
     * or pool to equip.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier marieFaucignyNonWeaponEquipDiscount() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200927".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            String type = card.get(Card.TYPE);
            boolean isEquipment = type != null && type.toLowerCase(java.util.Locale.ROOT).contains("equipment");
            if (!isEquipment || card.weaponDefinition().isPresent()) {
                return CostModifier.CostDelta.ZERO;
            }
            if (context.basePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            if (context.baseBloodCost() > 0) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }
}
