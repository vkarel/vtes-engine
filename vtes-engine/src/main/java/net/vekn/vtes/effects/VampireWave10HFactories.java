package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAwakeForCurrentAction;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 3 vampire special-text abilities introduced in Wave 10H.
 * <p>
 * Covers active abilities, cost modifiers, and attribute effects for 15 Group 3 vampires:
 * <ul>
 *   <li>{@code 200040} Alan Sovereign (+1 blood counter on played investment cards — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200041} Alan Sovereign (ADV) (pay equip pool cost from controlled investments; MERGED master phase move 1 counter from any investment to pool)</li>
 *   <li>{@code 200094} Angelo (wildcard Blood Brother circle; D action burn location; cannot have/use retainers via {@link VampireSpecialRules})</li>
 *   <li>{@code 200128} Ardan Lane (+1 blood stolen on [tha] blood-stealing strikes — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200255} Castiel (before range without melee weapon: equip melee weapon from hand)</li>
 *   <li>{@code 200417} Ellison Humboldt (Princes cannot block via {@link VampireSpecialRules}; once/referendum burn 1 blood to force a ready Prince's votes/ballots)</li>
 *   <li>{@code 200434} Erlik (as enters play, distribute up to 5 blood to uncontrolled Harbingers of Skulls; +1 hand size via {@link VampireSpecialRules})</li>
 *   <li>{@code 200470} Fleurdumal (when blocked, burn 1 blood before combat for open opponent hand during combat)</li>
 *   <li>{@code 200575} Hartmut Stover (vampires voting against his referendum burn 1 blood via {@link VampireSpecialRules}; discard phase burn Edge for +1 pool)</li>
 *   <li>{@code 200586} Helena (locked &amp; ready: burn 1 blood to wake for blocking / [aus] reactions)</li>
 *   <li>{@code 200587} Helena (ADV) (no blood cost for [aus]/[dom] reactions; MERGED immune to demon damage &amp; +1 level [dai]/[obt])</li>
 *   <li>{@code 200639} Ira Rivers (+1 intercept vs political actions via {@link VampireSpecialRules}; on playing [aus] card, draw 1 extra card &amp; discard down)</li>
 *   <li>{@code 200677} Jara Drory (unlock phase: burn 1 blood to swap random card in predator's hand with card in predator's ash heap)</li>
 *   <li>{@code 200698} Jesse Menks (unlocks when controller plays a Gehenna card — via {@link VampireSpecialRules})</li>
 *   <li>{@code 200909} Marcel de Breau (after a Gehenna event is played, if controller has The Edge, gain 1 pool)</li>
 * </ul>
 */
public final class VampireWave10HFactories {

    /** Serialized vampire attribute counting blood already distributed by {@code Erlik} ({@code 200434}). */
    public static final String ERLIK_DISTRIBUTED_TOTAL = "erlikDistributedTotal";

    /** Serialized vampire attribute flag granting {@code Ira Rivers} ({@code 200639}) an optional draw/discard. */
    public static final String IRA_EXTRA_DRAW_READY = "iraExtraDrawReady";

    /** Optional deterministic test override storing the chosen predator hand card UUID for {@code Jara Drory} ({@code 200677}). */
    public static final String JARA_FORCED_HAND_CARD = "jaraForcedHandCard";

    /** Serialized vampire attribute flag granting {@code Marcel de Breau} ({@code 200909}) a +1 pool trigger after a Gehenna event. */
    public static final String MARCEL_POOL_READY = "marcelPoolReady";

    private static final String ELLISON_USED_REF = "usedRef:200417";
    private static final String FLEURDUMAL_USED_COMBAT = "fleurdumalUsedCombat";

    private VampireWave10HFactories() {
    }

    /**
     * Builds the investment-equip-funding ability of {@code Alan Sovereign (ADV)} ({@code 200041}):
     * while Alan is ready during an equip action by a controlled minion, move 1 counter from a
     * controlled investment card to your pool to help pay the pool cost of equipping.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alanAdvEquipFromInvestment() {
        return GameActionDefinitionBuilder.create("200041:equip_from_investment")
                .name("Alan Sovereign (ADV): Move 1 Counter from Controlled Investment Card for Equip Pool Cost")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> av.provider()
                                .map(a -> findInvestmentsWithBlood(av.game(), a.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    boolean isEquip = action.actionKind() == ActionKind.EQUIP
                            || action.sourceCard().flatMap(View::optionalCard)
                                    .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                                    .orElse(false);
                    View actor = action.actingMinion().orElse(null);
                    return isEquip
                            && actor != null
                            && provider.controllerId().equals(actor.controllerId())
                            && !findInvestmentsWithBlood(game, provider.controllerId()).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(alan -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(inv -> {
                            int blood = inv.optionalInteger(Attributes.BLOOD, 0);
                            PlayerView ctrl = game.view().player(alan.controllerId());
                            if (blood >= 1 && ctrl != null) {
                                inv.set(Attributes.BLOOD, blood - 1);
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            }
                        })));
    }

    /**
     * Builds the {@code [MERGED]} master-phase investment withdrawal ability of {@code Alan
     * Sovereign (ADV)} ({@code 200041}): during your master phase while Alan is ready, move 1
     * counter from any investment card in play to your pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder alanAdvMergedMasterWithdraw() {
        String actionId = "200041:merged_master_withdraw";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Alan Sovereign (MERGED): Move 1 Counter from Any Investment Card to Your Pool")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findInvestmentsWithBlood(av.game(), null))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.MERGED, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && game.view().phase() == Phase.MASTER
                        && !findInvestmentsWithBlood(game, null).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(alan -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(inv -> {
                            int blood = inv.optionalInteger(Attributes.BLOOD, 0);
                            PlayerView ctrl = game.view().player(alan.controllerId());
                            if (blood >= 1 && ctrl != null) {
                                inv.set(Attributes.BLOOD, blood - 1);
                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                alan.markUsedThisTurn(actionId);
                            }
                        })));
    }

    private static List<UUID> findInvestmentsWithBlood(Game game, UUID controllerFilter) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> controllerFilter == null
                        || controllerFilter.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.optionalCard().map(Card::isInvestment).orElse(false))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the location-burning directed action of {@code Angelo} ({@code 200094}).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder angeloBurnLocationAction() {
        String actionId = "200094:burn_location";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Angelo: Burn a Location")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(View::isInPlay)
                                .ifPresent(loc -> loc.burn(Region.ASH_HEAP))))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findInPlayLocations(av.game()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, actor) -> !findInPlayLocations(game).isEmpty()));
    }

    private static List<UUID> findInPlayLocations(Game game) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the pre-range melee-weapon equipping ability of {@code Castiel} ({@code 200255}):
     * if Castiel is in combat and does not have a melee weapon before range is determined, equip a
     * melee weapon from your hand (normal printed cost applies).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder castielCombatEquipMelee() {
        return GameActionDefinitionBuilder.create("200255:combat_equip_melee")
                .name("Castiel: Equip Melee Weapon from Hand Before Range")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider().map(c -> findAffordableMeleeWeapons(av.game(), c))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && combat.isCombatant(provider.id())
                            && !hasAttachedMeleeWeapon(provider)
                            && !findAffordableMeleeWeapons(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(castiel -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(castiel.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            if (ctrl == null || def == null) {
                                return;
                            }
                            int bloodCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
                            int poolCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
                            if (castiel.optionalInteger(Attributes.BLOOD, 0) < bloodCost
                                    || ctrl.pool() < poolCost) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(castiel, bloodCost);
                            }
                            if (poolCost > 0) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            weapon.moveTo(Region.READY);
                            castiel.attachView(weapon);
                            game.reconcile();
                        })));
    }

    private static boolean hasAttachedMeleeWeapon(View minion) {
        return minion.attachedViews().stream()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .anyMatch(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false));
    }

    private static List<UUID> findAffordableMeleeWeapons(Game game, View castiel) {
        PlayerView ctrl = game.view().player(castiel.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int availBlood = castiel.optionalInteger(Attributes.BLOOD, 0);
        int availPool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard()
                        .filter(card -> "Equipment".equalsIgnoreCase(card.get(Card.TYPE)))
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .filter(c -> {
                    Card card = c.card();
                    return CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST) <= availBlood
                            && CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) <= availPool;
                })
                .map(CardView::id)
                .toList();
    }

    /**
     * Builds the referendum vote-forcing ability of {@code Ellison Humboldt} ({@code 200417}):
     * once per non-auto-passing referendum (even while locked or in torpor), burn 1 blood to force
     * a ready prince to cast votes and ballots as Ellison's controller chooses.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ellisonForcePrinceVotes() {
        return GameActionDefinitionBuilder.create("200417:force_prince_votes")
                .name("Ellison Humboldt: Burn 1 Blood to Force a Ready Prince's Votes and Ballots")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> findReadyPrinces(av.game()))
                        .build())
                .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || !provider.isInPlay()
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    return ref != null
                            && ref.state() == ReferendumState.POLLING
                            && !ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                            && !ref.id().toString().equals(provider.optionalString(ELLISON_USED_REF).orElse(null))
                            && !findReadyPrinces(game).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ellison -> game.view().currentReferendum()
                        .ifPresent(ref -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .ifPresent(princeId -> {
                                    if (ellison.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    VoteSide side = av.optionalString(Attributes.VOTE_SIDE)
                                            .map(VoteSide::valueOf)
                                            .orElse(VoteSide.FOR);
                                    StandardGameActions.payBlood(ellison, 1);
                                    ellison.set(ELLISON_USED_REF, ref.id().toString());
                                    ref.forceMinionVotesAndBallots(princeId, side);
                                }))));
    }

    private static List<UUID> findReadyPrinces(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> !v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                .filter(v -> v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE)
                .map(View::id)
                .toList();
    }

    /**
     * Builds the enter-play blood distribution ability of {@code Erlik} ({@code 200434}): as Erlik
     * enters play, distribute up to 5 blood from him to any of your uncontrolled Harbingers of
     * Skulls.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder erlikEnterPlayDistribute() {
        return GameActionDefinitionBuilder.create("200434:enter_play_distribute")
                .name("Erlik: Distribute Up to 5 Blood to Uncontrolled Harbingers of Skulls")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.UNCONTROLLED)
                        .candidates(av -> av.provider()
                                .map(e -> findUncontrolledHarbingers(av.game(), e.controllerId()))
                                .orElse(List.of()))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(1)
                        .max(av -> av.provider()
                                .map(e -> Math.min(
                                        5 - e.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0),
                                        e.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && provider.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0) < 5
                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !findUncontrolledHarbingers(game, provider.controllerId()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(erlik -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(target -> {
                            int remaining = 5 - erlik.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0);
                            int requested = av.optionalString(Attributes.AMOUNT).map(Integer::parseInt).orElse(1);
                            int moved = Math.min(Math.min(remaining, Math.max(0, requested)),
                                    erlik.optionalInteger(Attributes.BLOOD, 0));
                            if (moved > 0) {
                                StandardGameActions.payBlood(erlik, moved);
                                target.set(Attributes.BLOOD, target.optionalInteger(Attributes.BLOOD, 0) + moved);
                                erlik.set(ERLIK_DISTRIBUTED_TOTAL,
                                        erlik.optionalInteger(ERLIK_DISTRIBUTED_TOTAL, 0) + moved);
                            }
                        })));
    }

    private static List<UUID> findUncontrolledHarbingers(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        || ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Harbinger of Skulls").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the open-hand pre-combat ability of {@code Fleurdumal} ({@code 200470}): if blocked,
     * burn 1 blood before combat to force the opposing minion's controller to play with an open
     * hand during the resulting combat.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fleurdumalOpenHand() {
        return GameActionDefinitionBuilder.create("200470:open_hand_combat")
                .name("Fleurdumal: Burn 1 Blood Before Combat for Opposing Controller Open Hand")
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
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null
                            && combat.step() == CombatStep.BEFORE_RANGE
                            && provider.id().equals(combat.actingMinionId())
                            && !combat.id().toString().equals(provider.optionalString(FLEURDUMAL_USED_COMBAT).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(fleur -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (fleur.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(fleur, 1);
                                fleur.set(FLEURDUMAL_USED_COMBAT, combat.id().toString());
                                combat.set(Attributes.OPEN_OPPONENT_HAND_IN_COMBAT, true);
                            }
                        })));
    }

    /**
     * Builds the discard-phase Edge-burning ability of {@code Hartmut Stover} ({@code 200575}):
     * during your discard phase, burn The Edge to gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder hartmutDiscardEdgeForPool() {
        return GameActionDefinitionBuilder.create("200575:discard_edge_pool")
                .name("Hartmut Stover: Burn The Edge During Discard Phase to Gain 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))
                        && game.view().phase() == Phase.DISCARD)
                .evaluate((game, av) -> av.provider().ifPresent(hartmut -> {
                    PlayerView ctrl = game.view().player(hartmut.controllerId());
                    if (ctrl != null && ctrl.id().equals(
                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        game.view().set(Attributes.EDGE_HOLDER, (UUID) null);
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                }));
    }

    /**
     * Builds the wake ability of {@code Helena} ({@code 200586}): if locked and ready, burn 1 blood
     * to attempt to block and/or play reaction cards requiring Auspex {@code [aus]} as if unlocked
     * for the remainder of the action.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder helenaWakeForAus() {
        return GameActionDefinitionBuilder.create("200586:wake_aus")
                .name("Helena: Burn 1 Blood to Block / Play [aus] Reactions as if Unlocked")
                .reaction(ActionEffectDefinition.reaction()
                        .wakesSubject()
                        .onAttach((game, action, eff) -> eff.subject().ifPresent(helena -> {
                            if (helena.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(helena, 1);
                            }
                        })))
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isLocked(),
                        canPayBlood(1),
                        not(isAwakeForCurrentAction()),
                        not(inReferendumState(ReferendumState.POST_REFERENDUM))));
    }

    /**
     * Builds the zero-blood reaction cost modifier of {@code Helena (ADV)} ({@code 200587}): pays
     * no blood costs for reaction cards requiring Auspex {@code [aus]} or Dominate {@code [dom]}.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier helenaAdvFreeAusDomReactions() {
        return context -> {
            if (context == null || context.card() == null || context.payingMinion() == null
                    || context.payingMinion().isContested()
                    || !"200587".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    || context.actionType() != GameActionType.REACTION) {
                return CostModifier.CostDelta.ZERO;
            }
            Card card = context.card();
            boolean hasAus = card.get(Disciplines.AUSPEX) != null && !card.get(Disciplines.AUSPEX).isBlank();
            boolean hasDom = card.get(Disciplines.DOMINATE) != null && !card.get(Disciplines.DOMINATE).isBlank();
            int totalBlood = context.baseBloodCost() + context.variableBloodCost();
            if ((hasAus || hasDom) && totalBlood > 0) {
                return CostModifier.CostDelta.blood(-totalBlood);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds a {@code [MERGED]} +1 discipline level {@link AttributeEffect} for {@code Helena
     * (ADV)} ({@code 200587}) on {@code disciplineKey} ({@code NONE -> INFERIOR -> SUPERIOR}).
     *
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @param description   human-readable effect description
     * @return configured {@link AttributeEffect}
     */
    public static AttributeEffect helenaAdvMergedDisciplinePlusOne(String disciplineKey, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineKey;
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
                String cur = value != null ? value.value() : null;
                DisciplineLevel currentLevel = cur == null || cur.isBlank()
                        ? DisciplineLevel.NONE
                        : DisciplineLevel.valueOf(cur);
                DisciplineLevel upgraded = switch (currentLevel) {
                    case NONE -> DisciplineLevel.INFERIOR;
                    case INFERIOR, SUPERIOR -> DisciplineLevel.SUPERIOR;
                };
                return (value != null ? value : Value.of(currentLevel.toString()))
                        .alter(upgraded.toString(), description);
            }
        };
    }

    /**
     * Builds the extra-draw ability of {@code Ira Rivers} ({@code 200639}): after Ira plays a card
     * requiring Auspex {@code [aus]}, draw 1 additional card from your library and discard down to
     * hand size.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder iraAusExtraDraw() {
        return GameActionDefinitionBuilder.create("200639:aus_extra_draw")
                .name("Ira Rivers: Draw 1 Additional Card and Discard Down to Hand Size")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || !provider.optionalBoolean(IRA_EXTRA_DRAW_READY, false)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    return ctrl != null && !ctrl.library().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(ira -> {
                    ira.set(IRA_EXTRA_DRAW_READY, (String) null);
                    PlayerView ctrl = game.view().player(ira.controllerId());
                    if (ctrl == null || ctrl.library().isEmpty()) {
                        return;
                    }
                    ctrl.drawCard();
                    ctrl.reconcile();
                    while (ctrl.hand().size() > ctrl.effectiveHandSize() && !ctrl.hand().isEmpty()) {
                        ctrl.hand().getFirst().moveTo(Region.ASH_HEAP);
                        ctrl.reconcile();
                    }
                }));
    }

    /**
     * Builds the unlock-phase predator hand/ash-heap swap ability of {@code Jara Drory}
     * ({@code 200677}): during your unlock phase, look at 1 card at random from your predator's
     * hand and burn 1 blood to exchange it with a chosen card from your predator's ash heap.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jaraUnlockSwapPredatorCard() {
        String actionId = "200677:unlock_swap_predator";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jara Drory: Burn 1 Blood to Exchange Random Card in Predator's Hand with Predator's Ash Heap")
                .use()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.provider()
                                .map(j -> findPredatorAshHeapCards(av.game(), j.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || provider.isUsedThisTurn(actionId)
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || !subject.id().equals(game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null))
                            || game.view().phase() != Phase.UNLOCK) {
                        return false;
                    }
                    PlayerView ctrl = game.view().player(provider.controllerId());
                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                    return pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())
                            && !pred.hand().isEmpty() && !pred.ashHeap().isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jara -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(ashCard -> {
                            PlayerView ctrl = game.view().player(jara.controllerId());
                            PlayerView pred = ctrl != null ? ctrl.predator() : null;
                            if (pred == null || pred.hand().isEmpty() || jara.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            List<CardView> predHand = pred.hand();
                            UUID forcedId = jara.optionalId(JARA_FORCED_HAND_CARD).orElse(null);
                            CardView handCard = predHand.stream()
                                    .filter(c -> forcedId != null && forcedId.equals(c.id()))
                                    .findFirst()
                                    .orElseGet(() -> predHand.get(ThreadLocalRandom.current().nextInt(predHand.size())));
                            StandardGameActions.payBlood(jara, 1);
                            jara.markUsedThisTurn(actionId);
                            handCard.moveTo(Region.ASH_HEAP);
                            ashCard.set(Attributes.INDEX, pred.hand().size());
                            ashCard.moveTo(Region.HAND);
                            pred.reconcile();
                        })));
    }

    private static List<UUID> findPredatorAshHeapCards(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        PlayerView pred = ctrl != null ? ctrl.predator() : null;
        if (pred == null || pred.isOusted() || pred.id().equals(ctrlId)) {
            return List.of();
        }
        return pred.ashHeap().stream().map(CardView::id).toList();
    }

    /**
     * Builds the Gehenna-event pool-gain ability of {@code Marcel de Breau} ({@code 200909}):
     * after a Gehenna event is played, if you hold The Edge, gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder marcelGehennaPool() {
        return GameActionDefinitionBuilder.create("200909:gehenna_edge_pool")
                .name("Marcel de Breau: Gain 1 Pool After Gehenna Event (Requires The Edge)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(MARCEL_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && subject.id().equals(game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null)))
                .evaluate((game, av) -> av.provider().ifPresent(marcel -> {
                    marcel.set(MARCEL_POOL_READY, (String) null);
                    PlayerView ctrl = game.view().player(marcel.controllerId());
                    if (ctrl != null && ctrl.id().equals(
                            game.view().optionalId(Attributes.EDGE_HOLDER).orElse(null))) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                }));
    }
}
