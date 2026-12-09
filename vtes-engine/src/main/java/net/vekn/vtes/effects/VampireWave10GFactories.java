package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10G.
 * <p>
 * Covers active abilities, combat effects, triggers, and hooks for 18 Group 3 vampires:
 * <ul>
 *   <li>{@code 200439} Étienne Fauberge (directed actions at Étienne cost +1 blood; hand strikes agg vs Baali/Ministry — via card modifiers and triggers)</li>
 *   <li>{@code 200500} General Perfidio Díos (burn 1 blood to unlock &amp; attempt to block action directed at controlled location)</li>
 *   <li>{@code 200504} Genina, The Red Poet (Blood Hunt sends to torpor instead of burn; +1 stealth on diablerie &amp; undirected — via card modifiers and triggers)</li>
 *   <li>{@code 200564} Hanna Redmonds (older opposing vampire gets 1 optional maneuver OR press on round 1)</li>
 *   <li>{@code 200667} Jalan-Aajav (once/round burn 1 blood to treat agg damage as normal; 1 optional press each combat)</li>
 *   <li>{@code 200757} Karsh (D enter combat with locked opponent non-Camarilla vampire; once/round burn 1 blood to treat agg as normal)</li>
 *   <li>{@code 200798} Kyoko Shinsegawa (cannot hunt normally via card modifiers and triggers; +1 stealth D special hunt stealing 1 blood from another ready vampire)</li>
 *   <li>{@code 201622} Len Konopka (+1 transfer when ready at start of influence phase — via {@link Attributes#INFLUENCE_BONUS_TRANSFERS})</li>
 *   <li>{@code 201343} Tarbaby Jack (+1 transfer when ready at start of influence phase — via {@link Attributes#INFLUENCE_BONUS_TRANSFERS})</li>
 *   <li>{@code 200840} Lisandro Giovanni (play cards requiring Samedi or Ventrue antitribu — via {@link Attributes#PLAY_AS_CLAN})</li>
 *   <li>{@code 200868} Lucas Halton (once/turn burn 1 blood instead of locking for a successful block)</li>
 *   <li>{@code 200935} Maris Streck (burn 1 blood for +1 intercept on blocking minion; +1 stealth action to peek/rearrange top 5 library cards)</li>
 *   <li>{@code 200939} Marlena (does not lock on recruit ally action; max 1 recruit ally action/turn — via card modifiers and triggers)</li>
 *   <li>{@code 201144} Quincy, The Trapper (burn predator/prey ally with two +1 stealth D actions)</li>
 *   <li>{@code 201239} Sarah Raines (optional maneuver &amp; optional press vs mage ally)</li>
 *   <li>{@code 201261} Selena (damage from a werewolf is aggravated — via card modifiers and triggers)</li>
 *   <li>{@code 201393} Tupdog ([vis] -1 blood; D enter combat with any minion; non-unique; Flight; end of minion phase burns &amp; brings top crypt card to uncontrolled)</li>
 *   <li>{@code 201454} Virstania, The Great Mother (while ready: slave Gargoyle +1 stealth remove slave &amp; become Independent; non-slave Gargoyle +1 bleed D costing 1 blood)</li>
 * </ul>
 */
public final class VampireWave10GFactories {

    /** Serialized vampire attribute storing combat UUID where agg damage is treated as normal. */
    public static final String AGG_NORMAL_COMBAT = "aggNormalCombat";

    /** Serialized vampire attribute storing combat round number where agg damage is treated as normal. */
    public static final String AGG_NORMAL_ROUND = "aggNormalRound";

    /** Serialized vampire attribute flag marking {@code Lucas Halton} ({@code 200868}) pre-paid block unlock skip. */
    public static final String LUCAS_SKIP_BLOCK_LOCK = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucasSkipBlockLock");

    /** Serialized vampire attribute flag marking {@code Lucas Halton} ({@code 200868}) eligible to burn 1 blood to unlock after blocking. */
    public static final String LUCAS_BLOCK_UNLOCK_READY = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("lucasBlockUnlockReady");

    /** Serialized vampire attribute flag marking {@code Marlena} ({@code 200939}) used her 1 recruit ally action this turn. */
    public static final String MARLENA_RECRUIT_USED = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("marlenaRecruitUsed");

    /** Serialized vampire attribute storing comma-separated top-5 library card IDs peeked by {@code Maris Streck} ({@code 200935}). */
    public static final String MARIS_PEEKED_TOP5 = "marisPeekedTop5";

    /** Serialized ally attribute storing trap counters placed by {@code Quincy, The Trapper} ({@code 201144}). */
    public static final String QUINCY_TRAP_COUNTERS = "quincyTrapCounters";

    /** Serialized vampire attribute flag marking a slave Gargoyle freed by {@code Virstania} ({@code 201454}). */
    public static final String SLAVE_FREED = "slaveFreed";

    /** Action ID for {@code Virstania, The Great Mother}'s ({@code 201454}) non-slave Gargoyle +1 bleed action. */
    public static final String VIRSTANIA_GARGOYLE_BLEED = "201454:gargoyle_bleed";

    private static final String LUCAS_USED_TURN = "200868:block_stay_unlocked";

    private VampireWave10GFactories() {
    }

    /**
     * Builds the location-defense unlock ability of {@code General Perfidio Díos} ({@code 200500}):
     * burn 1 blood to unlock so he can attempt to block an action directed at a controlled location
     * (repeatable during the same action).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder perfidioUnlockToBlockLocation() {
        return GameActionDefinitionBuilder.create("200500:unlock_block_location")
                .name("General Perfidio Díos: Burn 1 Blood to Unlock Against Action Directed at Controlled Location")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(Attributes.LOCKED, false)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !action.isDirected()
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    return action.targetCard()
                            .filter(t -> provider.controllerId().equals(t.optionalId(Attributes.CONTROLLER).orElse(null)))
                            .flatMap(View::optionalCard)
                            .map(Card::isLocation)
                            .orElse(false);
                })
                .evaluate((game, av) -> av.provider().ifPresent(perfidio -> {
                    if (perfidio.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        StandardGameActions.payBlood(perfidio, 1);
                        perfidio.set(Attributes.LOCKED, false);
                    }
                }));
    }

    /**
     * Builds the round-1 opposing-vampire grant of {@code Hanna Redmonds} ({@code 200564}): an
     * older vampire opposing Hanna gets one optional maneuver OR press on the first round of
     * combat.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder hannaOpponentRound1Grant() {
        return CombatEffectDefinition.builder("200564:combat")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .onAttach((game, combat, effect) -> {
                    UUID hannaId = effect.subjectId().orElse(null);
                    if (hannaId == null || !game.hasView(hannaId)) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(hannaId);
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View hanna = game.getView(hannaId);
                    View opp = game.getView(oppId);
                    if (CardRequirements.isVampire().test(game, opp)
                            && opp.integerValue(Attributes.CAPACITY, 0).value()
                                    > hanna.integerValue(Attributes.CAPACITY, 0).value()) {
                        effect.set(Attributes.SUBJECT, oppId);
                        combat.reconcile();
                    } else {
                        effect.set(Attributes.USES_REMAINING, 0);
                    }
                })
                .maneuverGrant(ManeuverGrant.builder("200564:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1
                                && source != null
                                && source.optionalInteger(Attributes.USES_REMAINING, 0) > 0)
                        .build())
                .pressGrant(PressGrant.builder("200564:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                && cv.round() == 1
                                && source != null
                                && source.optionalInteger(Attributes.USES_REMAINING, 0) > 0)
                        .build());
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
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    return combat.attachedEffects().stream().noneMatch(e ->
                            StandardGameActions.ROUND_TREAT_AGGRAVATED_AS_NORMAL.equals(e.definition().id())
                                    && provider.id().equals(e.subjectId().orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(vamp -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (vamp.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(vamp, 1);
                                combat.attachEffect(
                                        StandardGameActions.ROUND_TREAT_AGGRAVATED_AS_NORMAL,
                                        vamp.id(),
                                        vamp.id(),
                                        vamp.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
    }

    /**
     * Builds the once-per-combat optional press combat effect of {@code Jalan-Aajav}
     * ({@code 200667}).
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder jalanOptionalPress() {
        return CombatEffectDefinition.builder("200667:combat")
                .duration(CombatEffectDuration.COMBAT)
                .pressGrant(PressGrant.builder("200667:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build());
    }

    /**
     * Builds the enter-combat directed action of {@code Karsh} ({@code 200757}): enter combat with
     * a locked non-Camarilla vampire controlled by another Methuselah (fizzles if target unlocked
     * before resolution).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder karshEnterCombatLockedNonCamarilla() {
        String actionId = "200757:enter_combat_locked";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karsh: Enter Combat with a Locked Non-Camarilla Vampire")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View target = action.targetMinion().orElse(null);
                            if (target != null
                                    && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && target.optionalBoolean(Attributes.LOCKED, false)) {
                                StandardGameActions.resolveEnterCombatAction(game, action);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(k -> findLockedOpponentNonCamarilla(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findLockedOpponentNonCamarilla(game, actor).isEmpty()));
    }

    private static List<UUID> findLockedOpponentNonCamarilla(Game game, View karsh) {
        UUID ctrlId = karsh.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !CardRequirements.hasSect(Sect.CAMARILLA).test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the special hunt directed action of {@code Kyoko Shinsegawa} ({@code 200798}): steal
     * blood (affected by hunt value) from another ready vampire as a +1 stealth directed hunt
     * action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder kyokoSpecialHuntAction() {
        String actionId = "200798:special_hunt";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Kyoko Shinsegawa: Special Hunt — Steal Blood from Another Ready Vampire (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .hunt()
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(kyoko ->
                                action.targetMinion().ifPresent(target -> {
                                    int huntVal = Math.max(1, 1 + action.optionalInteger(Attributes.HUNT_AMOUNT, 0));
                                    int stolen = Math.min(huntVal, target.optionalInteger(Attributes.BLOOD, 0));
                                    if (stolen > 0) {
                                        StandardGameActions.payBlood(target, stolen);
                                        StandardGameActions.gainBloodCapped(kyoko, stolen);
                                        game.view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.huntBloodGained(
                                                kyoko.id(), action.id(), stolen));
                                    }
                                }))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(k -> findOtherReadyVampires(av.game(), k))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherReadyVampires(game, actor).isEmpty()));
    }

    private static List<UUID> findOtherReadyVampires(Game game, View self) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(self.id()))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the once-per-turn block-unlock ability of {@code Lucas Halton} ({@code 200868}): burn
     * 1 blood instead of locking for a successful block (usable while declaring/resolving the block
     * or immediately before combat in {@link CombatStep#BEFORE_RANGE}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lucasBurnBloodStayUnlocked() {
        return GameActionDefinitionBuilder.create(LUCAS_USED_TURN)
                .name("Lucas Halton: Burn 1 Blood Instead of Locking for Successful Block (Once Per Turn)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(LUCAS_USED_TURN)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    boolean currentlyBlocking = action != null
                            && action.blockingMinionId().map(provider.id()::equals).orElse(false);
                    CombatView combat = game.view().currentCombat().orElse(null);
                    boolean preCombatUnlock = combat != null
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && provider.optionalBoolean(LUCAS_BLOCK_UNLOCK_READY, false)
                            && provider.optionalBoolean(Attributes.LOCKED, false);
                    return currentlyBlocking || preCombatUnlock;
                })
                .evaluate((game, av) -> av.provider().ifPresent(lucas -> {
                    if (lucas.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(lucas, 1);
                    lucas.markUsedThisTurn(LUCAS_USED_TURN);
                    if (lucas.optionalBoolean(LUCAS_BLOCK_UNLOCK_READY, false)) {
                        lucas.set(LUCAS_BLOCK_UNLOCK_READY, (String) null);
                        lucas.set(Attributes.LOCKED, false);
                    } else {
                        lucas.set(LUCAS_SKIP_BLOCK_LOCK, true);
                    }
                }));
    }

    /**
     * Builds the repeatable intercept-granting ability of {@code Maris Streck} ({@code 200935}):
     * burn 1 blood (even while locked) to give a blocking minion {@code +1} intercept.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marisBurnBloodForIntercept() {
        return GameActionDefinitionBuilder.create("200935:burn_for_intercept")
                .name("Maris Streck: Burn 1 Blood to Give Blocking Minion +1 Intercept")
                .use()
                .allowOutOfTurn()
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
                            && action.state() == ActionState.BLOCK_ATTEMPT
                            && action.blockingMinionId().isPresent()
                            && action.stealth() > action.intercept();
                })
                .evaluate((game, av) -> av.provider().ifPresent(maris -> game.view().currentAction()
                        .ifPresent(action -> {
                            if (maris.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(maris, 1);
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            }
                        })));
    }

    /**
     * Builds the library-rearranging action of {@code Maris Streck} ({@code 200935}): +1 stealth
     * undirected action to look at and rearrange the top 5 cards of your library (placing the
     * selected card from the top 5 on top of the library).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marisRearrangeTop5Action() {
        String actionId = "200935:rearrange_top5";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Maris Streck: Look at and Rearrange Top 5 Cards of Library (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(maris -> {
                            PlayerView ctrl = game.view().player(maris.controllerId());
                            if (ctrl == null || ctrl.library().isEmpty()) {
                                return;
                            }
                            List<CardView> lib = new ArrayList<>(ctrl.library());
                            int topCount = Math.min(5, lib.size());
                            List<CardView> topCards = new ArrayList<>(lib.subList(0, topCount));
                            String peeked = topCards.stream()
                                    .map(c -> c.id().toString())
                                    .reduce((a, b) -> a + "," + b)
                                    .orElse("");
                            maris.set(MARIS_PEEKED_TOP5, peeked);
                            UUID chosenTop = action.targetCard().map(View::id).orElse(null);
                            if (chosenTop != null) {
                                int foundIdx = -1;
                                for (int i = 0; i < topCards.size(); i++) {
                                    if (chosenTop.equals(topCards.get(i).id())) {
                                        foundIdx = i;
                                        break;
                                    }
                                }
                                if (foundIdx > 0) {
                                    CardView chosen = topCards.remove(foundIdx);
                                    topCards.addFirst(chosen);
                                    for (int i = 0; i < topCards.size(); i++) {
                                        topCards.get(i).set(Attributes.INDEX, i);
                                    }
                                    ctrl.reconcile();
                                }
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .candidates(av -> av.subject().map(maris -> {
                            PlayerView ctrl = av.game().view().player(maris.controllerId());
                            if (ctrl == null) {
                                return List.<UUID>of();
                            }
                            return ctrl.library().stream().limit(5).map(CardView::id).toList();
                        }).orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> {
                            if (actor == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(actor.controllerId());
                            return ctrl != null && !ctrl.library().isEmpty();
                        }));
    }

    /**
     * Builds the two-action ally-burning ability of {@code Quincy, The Trapper} ({@code 201144}):
     * burn an ally controlled by your predator or prey with two +1 stealth directed actions.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder quincyTrapAllyAction() {
        String actionId = "201144:trap_ally";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Quincy, The Trapper: Burn Predator/Prey Ally in Two Actions (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(View::isInPlay)
                                .ifPresent(ally -> {
                                    int count = ally.optionalInteger(QUINCY_TRAP_COUNTERS, 0) + 1;
                                    if (count >= 2) {
                                        ally.set(QUINCY_TRAP_COUNTERS, (String) null);
                                        ally.burn(Region.ASH_HEAP);
                                    } else {
                                        ally.set(QUINCY_TRAP_COUNTERS, count);
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(q -> findPredatorOrPreyAllies(av.game(), q))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findPredatorOrPreyAllies(game, actor).isEmpty()));
    }

    private static List<UUID> findPredatorOrPreyAllies(Game game, View actor) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
        UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> {
                    UUID vCtrl = v.optionalId(Attributes.CONTROLLER).orElse(null);
                    return vCtrl != null && !vCtrl.equals(ctrl.id())
                            && (vCtrl.equals(preyId) || vCtrl.equals(predId));
                })
                .filter(v -> CardRequirements.isAlly().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the mage-ally combat effect of {@code Sarah Raines} ({@code 201239}): 1 optional
     * maneuver and 1 optional press when in combat with a mage ally.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder sarahVsMageAllyCombat() {
        CombatCondition vsMageAlly = (game, combat, minion, source) -> {
            if (!(combat instanceof CombatView cv) || minion == null) {
                return false;
            }
            UUID oppId = cv.opposingMinionId(minion.id());
            if (oppId == null || !game.hasView(oppId)) {
                return false;
            }
            View opp = game.getView(oppId);
            if (!CardRequirements.isAlly().test(game, opp)) {
                return false;
            }
            return opp.optionalCard().map(c -> {
                String sub = c.get(Card.SUBTYPE);
                if (sub != null && sub.toLowerCase(Locale.ROOT).contains("mage")) {
                    return true;
                }
                String name = c.name();
                return name != null && name.toLowerCase(Locale.ROOT).contains("mage");
            }).orElse(false);
        };
        return CombatEffectDefinition.builder("201239:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("201239:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(vsMageAlly)
                        .build())
                .pressGrant(PressGrant.builder("201239:press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen(vsMageAlly)
                        .build());
    }

    /**
     * Builds the enter-combat directed action of {@code Tupdog} ({@code 201393}): enter combat
     * with any ready minion as a directed action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder tupdogEnterCombatAnyMinion() {
        String actionId = "201393:enter_combat_any";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Tupdog: Enter Combat with Any Ready Minion")
                .action(ActionDefinition.builder(actionId)
                        .enterCombat()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject().map(td -> findOtherReadyMinions(av.game(), td))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> actor != null && !findOtherReadyMinions(game, actor).isEmpty()));
    }

    private static List<UUID> findOtherReadyMinions(Game game, View self) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(self.id()))
                .filter(v -> CardRequirements.isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the end-of-minion-phase burn trigger of {@code Tupdog} ({@code 201393}): after the
     * end of your minion phase, burn Tupdog and move the top card of your crypt to your
     * uncontrolled region.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition tupdogEndMinionPhaseTrigger() {
        return TriggerDefinitionBuilder.create("201393:end_minion_phase")
                .name("Tupdog: Burn at End of Minion Phase & Replace from Crypt")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(tupdog -> {
                            UUID ctrlId = tupdog.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID activeId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                            if (ctrlId == null || !ctrlId.equals(activeId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            tupdog.burn(Region.ASH_HEAP);
                            if (ctrl != null && !ctrl.crypt().isEmpty()) {
                                CardView topCrypt = ctrl.crypt().getFirst();
                                topCrypt.set(Attributes.BLOOD, 0);
                                topCrypt.moveTo(Region.UNCONTROLLED);
                                ctrl.reconcile();
                            }
                        }))
                .build();
    }

    /**
     * Builds the slave-freeing action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}): any ready slave Gargoyle may remove its slave status and become an
     * Independent vampire as a +1 stealth undirected action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder virstaniaFreeSlaveGargoyleAction() {
        String actionId = "201454:free_slave_gargoyle";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Virstania: Slave Gargoyle Removes Slave Status and Becomes Independent (+1 Stealth)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .baseStealth(1)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(garg -> {
                            garg.set(SLAVE_FREED, true);
                            garg.set(Card.SLAVE_CLAN, (String) null);
                            garg.set(Attributes.SECT, Sect.INDEPENDENT);
                            game.reconcile();
                        })))
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && CardRequirements.hasClan("Gargoyle").test(game, subject)
                        && CardRequirements.isSlave().test(game, subject));
    }

    /**
     * Builds the +1 bleed directed action provided by ready {@code Virstania, The Great Mother}
     * ({@code 201454}) to non-slave Gargoyles (costs 1 blood).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder virstaniaNonSlaveGargoyleBleed() {
        return GameActionDefinitionBuilder.create(VIRSTANIA_GARGOYLE_BLEED)
                .name("Virstania: Non-Slave Gargoyle Bleed at +1 Bleed (Costs 1 Blood)")
                .action(ActionDefinition.builder(VIRSTANIA_GARGOYLE_BLEED)
                        .bleed()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.actingMinion().ifPresent(garg -> {
                                if (garg.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                    StandardGameActions.payBlood(garg, 1);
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
                .assignable(allOf(isVampire(), CardRequirements.hasClan("Gargoyle")))
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && inPhase(Phase.MINION).test(game, subject)
                        && isActivePlayer().test(game, subject)
                        && isReadyAndUnlocked().test(game, subject)
                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && CardRequirements.hasClan("Gargoyle").test(game, subject)
                        && !CardRequirements.isSlave().test(game, subject));
    }
}
