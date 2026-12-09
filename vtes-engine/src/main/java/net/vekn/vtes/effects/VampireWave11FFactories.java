package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.hasCombatImpulse;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isCombatant;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Group 2 vampire special-text abilities introduced in Wave 11F.
 * <p>
 * Covers 14 Group 2 Part 1 vampires:
 * <ul>
 *   <li>{@code 200149} Augustus Giovanni (revive controlled vampire burned since last turn from ash heap to ready with 0 blood for 1 pool)</li>
 *   <li>{@code 200152} Ayelea, The Manipulator (D action: gain control of a Tremere antitribu until end of controller's next turn)</li>
 *   <li>{@code 200268} Chas Giovanni Tello (+1 str vs titled vampire via {@link VampireCombatRules}; other Methuselah discards master card out-of-turn to fail announced action)</li>
 *   <li>{@code 200310} Damaskenos, Herald of the Sun (becomes Prince of Cairo -> ready Ministry burn 1 blood; Malkavian Justicar -> ready Ministry burn 2 blood via {@link VampireLifecycleRules})</li>
 *   <li>{@code 200367} Donatien (D action: bleed any Methuselah who attempted an unsuccessful bleed since last turn)</li>
 *   <li>{@code 200425} Enzo Giovanni, Pentex Board of Directors (cross-table block political actions; +1 intercept vs political actions not by Prince/Justicar/Inner Circle via {@link VampireActionRules})</li>
 *   <li>{@code 200459} Fatima al-Faqadi (once/combat before range: equip a weapon from hand paying normal cost)</li>
 *   <li>{@code 200491} Gaël Pilet (intercept capped at 1 via {@link VampireActionRules})</li>
 *   <li>{@code 200534} Gratiano (+1 Priscus ballot via {@link VampireReferendumRules})</li>
 *   <li>{@code 200607} Howler (1 optional maneuver each combat; cannot use weapons)</li>
 *   <li>{@code 200652} Jack (master phase: lock to reduce next Master location cost by 1 pool)</li>
 *   <li>{@code 200659} Jacko (first round of each combat: 1 optional additional strike not counting against the limit)</li>
 *   <li>{@code 200666} Jalal Sayad (once/turn after combat ends: burn 1 blood to start a new combat with opposing minion)</li>
 *   <li>{@code 200780} Khay'tall, Snake of Eden (+1 stealth on political actions via {@link VampireActionRules}; vampires with corruption counters cannot vote/ballot against his referendums via {@link VampireReferendumRules})</li>
 * </ul>
 */
public final class VampireWave11FFactories {

    /** Player CSV attribute recording controlled vampire entity UUIDs burned since controller's last turn ({@code Augustus Giovanni} {@code 200149}). */
    public static final String AUGUSTUS_BURNED_VAMPIRES = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("augustusBurnedVampires");

    /** Argument key storing the ash-heap vampire UUID revived by {@code Augustus Giovanni} ({@code 200149}). */
    public static final String AUGUSTUS_TARGET_VAMPIRE = "augustusTargetVampire";

    /** Minion attribute storing the original controller UUID before {@code Ayelea, The Manipulator} ({@code 200152}) stole it. */
    public static final String AYELEA_ORIGINAL_CONTROLLER = "ayeleaOriginalController";

    /** Minion integer attribute counting remaining end-of-turn steps before returning control stolen by {@code Ayelea} ({@code 200152}). */
    public static final String AYELEA_RETURN_TURNS = "ayeleaReturnTurns";

    /** Boolean flag on {@code Damaskenos} ({@code 200310}) recording that his Prince-of-Cairo blood burn has fired. */
    public static final String DAMASKENOS_PRINCE_CAIRO_FIRED = "damaskenosPrinceCairoFired";

    /** Boolean flag on {@code Damaskenos} ({@code 200310}) recording that his Malkavian-Justicar blood burn has fired. */
    public static final String DAMASKENOS_JUSTICAR_FIRED = "damaskenosJusticarFired";

    /** Minion CSV attribute on {@code Donatien} ({@code 200367}) recording Methuselah UUIDs who attempted an unsuccessful bleed since controller's last turn. */
    public static final String DONATIEN_FAILED_BLEEDERS = MarkerLifetime.DISCARD_PHASE_END_ACTIVE.key("donatienFailedBleeders");

    /** Minion attribute recording the combat UUID in which {@code Fatima al-Faqadi} ({@code 200459}) already equipped a weapon. */
    public static final String FATIMA_EQUIP_COMBAT_ID = "fatimaEquipCombatId";

    /** Player boolean flag granting a 1-pool Master location discount from locking {@code Jack} ({@code 200652}). */
    public static final String JACK_LOCATION_DISCOUNT = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jackLocationDiscount");

    /** Minion attribute recording the opposing minion UUID for {@code Jalal Sayad}'s ({@code 200666}) post-combat rematch. */
    public static final String JALAL_REMATCH_TARGET = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("jalalRematchTarget");

    private VampireWave11FFactories() {
    }

    /**
     * Builds the undirected vampire-revival action of {@code Augustus Giovanni} ({@code 200149}):
     * if a controlled vampire has been burned since controller's last turn, move it from
     * controller's ash heap to the ready region (with 0 blood) as an action costing 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder augustusReviveAction() {
        String actionId = "200149:revive_vampire";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Augustus Giovanni: Move Recently Burned Vampire from Ash Heap to Ready (1 Pool)")
                .action(ActionDefinition.builder(actionId)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View aug = action.actingMinion().orElse(null);
                            UUID targetId = action.optionalId(AUGUSTUS_TARGET_VAMPIRE).orElse(null);
                            if (aug == null || targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(aug.controllerId());
                            if (ctrl == null || ctrl.pool() < 1) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            target.set(Attributes.BLOOD, 0);
                            target.set(Attributes.LOCKED, false);
                            target.set(Attributes.CONTROLLER, ctrl.id());
                            target.moveTo(Region.READY);
                            removeUuidFromCsv(ctrl, AUGUSTUS_BURNED_VAMPIRES, targetId);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(AUGUSTUS_TARGET_VAMPIRE)
                        .description("Choose a burned vampire from ash heap to return to play")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.subject()
                                .map(s -> findAugustusRevivableVampires(av.game(), s.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> {
                            if (subject == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            return ctrl != null
                                    && ctrl.pool() >= 1
                                    && !findAugustusRevivableVampires(game, subject.controllerId()).isEmpty();
                        }));
    }

    private static List<UUID> findAugustusRevivableVampires(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        List<UUID> recorded = parseUuidCsv(ctrl.optionalString(AUGUSTUS_BURNED_VAMPIRES).orElse(""));
        List<UUID> out = new ArrayList<>();
        for (UUID id : recorded) {
            if (!game.hasView(id)) {
                continue;
            }
            View v = game.getView(id);
            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                    && ctrlId.equals(v.optionalId(Attributes.OWNER).orElse(null))
                    && v.optionalCard().map(Card::isVampire).orElse(false)) {
                out.add(id);
            }
        }
        return out;
    }

    /**
     * Builds the directed control-stealing action of {@code Ayelea, The Manipulator}
     * ({@code 200152}): give controller control of a {@code Tremere antitribu} until the end of
     * controller's next turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder ayeleaStealTremereAntiAction() {
        String actionId = "200152:steal_tremere_anti";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Ayelea: Take Control of a Tremere antitribu Until End of Next Turn")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View ayelea = action.actingMinion().orElse(null);
                            View target = action.targetMinion().orElse(null);
                            if (ayelea == null || target == null || !target.isInPlay() || target.isContested()) {
                                return;
                            }
                            UUID newCtrl = ayelea.controllerId();
                            UUID oldCtrl = target.controllerId();
                            if (newCtrl == null || newCtrl.equals(oldCtrl)) {
                                return;
                            }
                            if (target.optionalId(AYELEA_ORIGINAL_CONTROLLER).isEmpty()) {
                                target.set(AYELEA_ORIGINAL_CONTROLLER, oldCtrl);
                            }
                            target.set(AYELEA_RETURN_TURNS, 2);
                            target.set(Attributes.CONTROLLER, newCtrl);
                            game.reconcile();
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> av.subject()
                                .map(s -> findStealableTremereAntitribu(av.game(), s.controllerId()))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !findStealableTremereAntitribu(game, subject.controllerId()).isEmpty()));
    }

    private static List<UUID> findStealableTremereAntitribu(Game game, UUID ctrlId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> !ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> CardRequirements.isVampire().test(game, v))
                .filter(v -> CardRequirements.hasClan("Tremere antitribu").test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the out-of-turn action-cancellation ability provided by {@code Chas Giovanni Tello}
     * ({@code 200268}): as Chas announces an action, any other Methuselah can discard 1 master
     * card as an out-of-turn master to have the action fail.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder chasCancelAction() {
        return GameActionDefinitionBuilder.create("200268:cancel_action")
                .name("Chas Giovanni Tello: Discard Master Card Out-of-Turn to Fail Action")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.subject()
                                .map(s -> findMasterCardsInHand(av.game(), s.id()))
                                .orElse(List.of()))
                        .build())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || subject == null
                            || subject.id().equals(provider.controllerId())) {
                        return false;
                    }
                    PlayerView p = game.view().player(subject.id());
                    if (p == null || p.isOusted() || p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    if (action == null
                            || !provider.id().equals(action.actingMinionId())
                            || action.state() == ActionState.RESOLVING
                            || action.state() == ActionState.RESOLVED) {
                        return false;
                    }
                    return !findMasterCardsInHand(game, subject.id()).isEmpty();
                })
                .evaluate((game, av) -> {
                    UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    View sub = av.subject().orElse(null);
                    ActionView action = game.view().currentAction().orElse(null);
                    if (cardId == null || !game.hasView(cardId) || sub == null || action == null) {
                        return;
                    }
                    PlayerView p = game.view().player(sub.id());
                    View masterCard = game.getView(cardId);
                    if (p == null || masterCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
                        return;
                    }
                    masterCard.moveTo(Region.ASH_HEAP);
                    p.set(Attributes.OUT_OF_TURN_MASTER_USED, true);
                    p.reconcile();
                    action.failAction();
                });
    }

    private static List<UUID> findMasterCardsInHand(Game game, UUID playerId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> "Master".equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the retaliatory directed bleed action of {@code Donatien} ({@code 200367}): bleed any
     * Methuselah who has attempted an unsuccessful bleeding action since controller's last turn.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder donatienBleedFailedBleederAction() {
        String actionId = "200367:bleed_failed_bleeder";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Donatien: Bleed a Methuselah Who Attempted an Unsuccessful Bleed")
                .action(ActionDefinition.builder(actionId)
                        .bleed()
                        .directed(true)
                        .resolveAction(StandardGameActions::resolveBleedAction))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                        .entityTypes(EntityType.PLAYER)
                        .candidates(av -> av.subject()
                                .map(d -> findDonatienTargets(av.game(), d))
                                .orElse(List.of()))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        inPhase(Phase.MINION),
                        isActivePlayer(),
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null && !findDonatienTargets(game, subject).isEmpty()));
    }

    private static List<UUID> findDonatienTargets(Game game, View donatien) {
        UUID ctrlId = donatien.controllerId();
        List<UUID> recorded = parseUuidCsv(donatien.optionalString(DONATIEN_FAILED_BLEEDERS).orElse(""));
        List<UUID> out = new ArrayList<>();
        for (UUID pid : recorded) {
            if (pid.equals(ctrlId)) {
                continue;
            }
            PlayerView p = game.view().player(pid);
            if (p != null && !p.isOusted()) {
                out.add(pid);
            }
        }
        return out;
    }

    /**
     * Builds the once-per-combat before-range weapon-equipping ability of {@code Fatima al-Faqadi}
     * ({@code 200459}): equip a weapon card from hand paying its normal cost.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder fatimaBeforeRangeEquipWeapon() {
        return GameActionDefinitionBuilder.create("200459:combat_equip_weapon")
                .name("Fatima al-Faqadi: Equip Weapon from Hand Before Range")
                .use()
                .allowOutOfTurn()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> av.provider()
                                .map(f -> findAffordableWeaponsInHand(av.game(), f))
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
                    if (combat == null
                            || combat.step() != CombatStep.BEFORE_RANGE
                            || !combat.isCombatant(provider.id())) {
                        return false;
                    }
                    if (combat.id().toString().equals(provider.optionalString(FATIMA_EQUIP_COMBAT_ID).orElse(null))) {
                        return false;
                    }
                    return !findAffordableWeaponsInHand(game, provider).isEmpty();
                })
                .evaluate((game, av) -> av.provider().ifPresent(fatima -> av.optionalId(Attributes.TARGET_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(weapon -> {
                            PlayerView ctrl = game.view().player(fatima.controllerId());
                            Card def = weapon.optionalCard().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (ctrl == null || def == null || combat == null) {
                                return;
                            }
                            int bloodCost = CardCostCalculator.parsePrintedCost(def, Card.BLOOD_COST);
                            int poolCost = CardCostCalculator.parsePrintedCost(def, Card.POOL_COST);
                            if (fatima.optionalInteger(Attributes.BLOOD, 0) < bloodCost || ctrl.pool() < poolCost) {
                                return;
                            }
                            if (bloodCost > 0) {
                                StandardGameActions.payBlood(fatima, bloodCost);
                            }
                            if (poolCost > 0) {
                                StandardGameActions.payPool(game, ctrl, poolCost);
                            }
                            weapon.moveTo(Region.READY);
                            fatima.attachView(weapon);
                            fatima.set(FATIMA_EQUIP_COMBAT_ID, combat.id().toString());
                            game.reconcile();
                        })));
    }

    private static List<UUID> findAffordableWeaponsInHand(Game game, View fatima) {
        PlayerView ctrl = game.view().player(fatima.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        int blood = fatima.optionalInteger(Attributes.BLOOD, 0);
        int pool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> card.weaponDefinition().isPresent()
                        && CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST) <= blood
                        && CardCostCalculator.parsePrintedCost(card, Card.POOL_COST) <= pool).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the innate combat effect of {@code Howler} ({@code 200607}): 1 optional maneuver each
     * combat, and she cannot use weapons.
     *
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder howlerCombatEffect() {
        return CombatEffectDefinition.builder("200607:combat")
                .duration(CombatEffectDuration.COMBAT)
                .maneuverGrant(ManeuverGrant.builder("200607:maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .forbidsStrike((game, combat, effectView, striker, candidate) -> {
                    if (striker != null && candidate != null && candidate.kind() == StrikeKind.WEAPON_STRIKE) {
                        return Optional.of("Howler cannot use weapons");
                    }
                    return Optional.empty();
                });
    }

    /**
     * Builds the master-phase lock-for-location-discount ability of {@code Jack} ({@code 200652}):
     * lock Jack during controller's master phase to reduce the cost of the next Master: location
     * played this turn by 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jackLockLocationDiscount() {
        return GameActionDefinitionBuilder.create("200652:lock_location_discount")
                .name("Jack: Lock to Reduce Next Master Location Cost by 1 Pool")
                .use()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && game.view().phase() == Phase.MASTER
                        && subject.id().equals(game.view().activePlayerId())
                        && !game.view().player(subject.id()).optionalBoolean(JACK_LOCATION_DISCOUNT, false))
                .evaluate((game, av) -> av.provider().ifPresent(jack -> {
                    jack.set(Attributes.LOCKED, true);
                    PlayerView ctrl = game.view().player(jack.controllerId());
                    if (ctrl != null) {
                        ctrl.set(JACK_LOCATION_DISCOUNT, true);
                    }
                }));
    }

    /**
     * Builds the Master-location pool {@link CostModifier} paired with
     * {@link #jackLockLocationDiscount()} for {@code Jack} ({@code 200652}).
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier jackLocationCostModifier() {
        return ctx -> {
            if (ctx == null || ctx.card() == null || ctx.payingPlayer() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            if (!ctx.card().isLocation()
                    || !"Master".equalsIgnoreCase(ctx.card().get(Card.TYPE))
                    || !ctx.payingPlayer().optionalBoolean(JACK_LOCATION_DISCOUNT, false)) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                return CostModifier.CostDelta.pool(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the round-1 unlimited additional strike ability of {@code Jacko} ({@code 200659}):
     * during the first round of each combat, 1 optional additional strike not counting against the
     * additional-strike limit.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jackoRound1AdditionalStrike() {
        String actionId = "200659:round1_additional_strike";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jacko: Gain 1 Optional Additional Strike (Not Counting Against Limit) in Round 1")
                .combat(CombatEffectDefinition.builder("200659:add_strike_effect")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(
                                CombatStep.BEFORE_RANGE,
                                CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(false)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                            if (!combat.isAdditionalStrikesForbidden(s)) {
                                combat.addAdditionalStrikes(s, 1);
                            }
                        })))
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
     * Builds the post-combat rematch ability of {@code Jalal Sayad} ({@code 200666}): once each
     * turn after combat ends, burn 1 blood to start a new combat with the opposing minion.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder jalalRematchCombat() {
        String actionId = "200666:rematch_combat";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Jalal Sayad: Burn 1 Blood to Start a New Combat with Opposing Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.isUsedThisTurn(actionId)
                            || provider.optionalInteger(Attributes.BLOOD, 0) < 1
                            || subject == null
                            || !subject.id().equals(provider.controllerId())
                            || game.view().currentCombat().isPresent()) {
                        return false;
                    }
                    UUID oppId = provider.optionalId(JALAL_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    return opp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !opp.isContested();
                })
                .evaluate((game, av) -> av.provider().ifPresent(jalal -> {
                    UUID oppId = jalal.optionalId(JALAL_REMATCH_TARGET).orElse(null);
                    if (oppId == null || !game.hasView(oppId) || jalal.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || opp.isContested()) {
                        return;
                    }
                    StandardGameActions.payBlood(jalal, 1);
                    jalal.markUsedThisTurn(actionId);
                    jalal.set(JALAL_REMATCH_TARGET, (UUID) null);
                    CombatView.createStandalone(game, jalal.id(), opp.id());
                }));
    }

    /**
     * Appends {@code id} to a serialized CSV attribute on {@code target} if not already present.
     *
     * @param target    entity view holding the CSV attribute
     * @param attribute serialized attribute key
     * @param id        UUID to append
     */
    public static void appendUuidToCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        String token = id.toString();
        String cur = target.optionalString(attribute).orElse("");
        if (!cur.contains(token)) {
            target.set(attribute, cur.isEmpty() ? token : cur + "," + token);
        }
    }

    private static void removeUuidFromCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        List<UUID> remaining = parseUuidCsv(target.optionalString(attribute).orElse("")).stream()
                .filter(u -> !u.equals(id))
                .toList();
        target.set(attribute, remaining.isEmpty()
                ? null
                : String.join(",", remaining.stream().map(UUID::toString).toList()));
    }

    private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> out = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    out.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed tokens
                }
            }
        }
        return out;
    }
}
