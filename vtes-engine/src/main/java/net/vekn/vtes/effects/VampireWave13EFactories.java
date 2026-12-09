package net.vekn.vtes.effects;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsEdge;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAwakeForCurrentAction;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinition;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Factory helpers for Wave 13E Group 5 vampire special-text abilities:
 * <ul>
 *   <li>{@code 200030} Aisha az-Zahra: polling burn 1 blood for +1 vote per ready controlled Anarch</li>
 *   <li>{@code 200104} Annazir: D action to burn a location or steal an equipment</li>
 *   <li>{@code 200157} Baba Yaga, the Iron Hag: once/turn unlock after successful recruit/employ;
 *       once/round burn 1 blood for aggravated hand strikes</li>
 *   <li>{@code 200531} Gracetius: while controller has The Edge, can wake</li>
 *   <li>{@code 200754} Karif al Numair: during your turn, lock or unlock another ready Black Hand vampire</li>
 *   <li>{@code 200856} Lord Tremere: {@code [tha]} cards cost 1 fewer blood; minion phase lock/unlock
 *       another ready Tremere or Tremere antitribu</li>
 *   <li>{@code 200956} Matasuntha: after a minion in combat with Matasuntha leaves ready region, gain 1 pool</li>
 *   <li>{@code 200986} Miguel Cordovera: during predator's minion phase, predator may burn 1 pool to
 *       unlock and take control of Miguel until the end of the minion phase</li>
 * </ul>
 */
public final class VampireWave13EFactories {

    /** Serialized referendum UUID on {@code Aisha az-Zahra} enforcing once-per-referendum usage. */
    public static final String AISHA_USED_REF = "aishaUsedRef";

    /** Serialized boolean marker on {@code Baba Yaga} when eligible to unlock after recruiting/employing. */
    public static final String BABA_YAGA_UNLOCK_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("babaYagaUnlockReady");

    /** Serialized combat+round token on {@code Baba Yaga} for aggravated hand strikes this round. */
    public static final String BABA_YAGA_AGG_ROUND = MarkerLifetime.COMBAT_END.key("babaYagaAggRound");

    /** Serialized boolean marker on {@code Matasuntha} when eligible to gain 1 pool after combat. */
    public static final String MATASUNTHA_POOL_READY =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("matasunthaPoolReady");

    /** Serialized UUID attribute on {@code Miguel Cordovera} storing his previous controller while borrowed. */
    public static final String MIGUEL_PREVIOUS_CONTROLLER = "miguelPreviousController";

    private VampireWave13EFactories() {
    }

    /**
     * Builds the polling-step vote boost of {@code Aisha az-Zahra} ({@code 200030}): once per
     * referendum during the polling step (not auto-passing), burn 1 blood (usable while locked)
     * to gain +1 vote for each ready Anarch controlled by Aisha's controller.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder aishaPollingVotes() {
        return GameActionDefinitionBuilder.create("200030:polling_anarch_votes")
                .name("Aisha az-Zahra: Burn 1 Blood for +1 Vote per Ready Anarch You Control")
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
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null
                            || ref.state() != ReferendumState.POLLING
                            || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
                        return false;
                    }
                    return !ref.id().toString().equals(provider.optionalString(AISHA_USED_REF).orElse(null));
                })
                .evaluate((game, av) -> av.provider().ifPresent(aisha -> game.view().currentReferendum()
                        .ifPresent(ref -> {
                            if (aisha.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(aisha, 1);
                                aisha.set(AISHA_USED_REF, ref.id().toString());
                                UUID ctrlId = aisha.controllerId();
                                int readyAnarchs = (int) game.views()
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                        .filter(v -> !v.isContested())
                                        .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .filter(v -> isVampire().test(game, v) && hasSect(Sect.ANARCH).test(game, v))
                                        .count();
                                if (readyAnarchs > 0) {
                                    ref.addMinionBonusVotes(aisha.id(), readyAnarchs);
                                }
                            }
                        })));
    }

    /**
     * Builds the directed action of {@code Annazir} ({@code 200104}): burn a location or steal an
     * equipment (cannot be performed twice in the same turn per ANK 20220615; directed against the
     * Methuselah controlling the location or equipment per LSJ 20090324).
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder annazirBurnLocationOrStealEquipment() {
        String actionId = "200104:burn_loc_or_steal_equip";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Annazir: Burn a Location or Steal an Equipment (D)")
                .action(ActionDefinition.builder(actionId)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(View::isInPlay)
                                .ifPresent(target -> {
                                    boolean isLoc = target.optionalCard().map(Card::isLocation).orElse(false);
                                    if (isLoc) {
                                        target.burn();
                                    } else {
                                        action.actingMinion().ifPresent(annazir -> {
                                            target.attachedToId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(oldHost -> oldHost.detachView(target));
                                            target.set(Attributes.CONTROLLER, annazir.controllerId());
                                            annazir.attachView(target);
                                        });
                                    }
                                    game.reconcile();
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose an in-play location to burn or an equipment to steal")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.IN_PLAY, Region.READY)
                        .candidates(av -> findAnnazirTargets(av.game(), av.subject().map(View::id).orElse(null)))
                        .build())
                .assignable(isVampire())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !subject.isContested()
                                && !findAnnazirTargets(game, subject.id()).isEmpty()));
    }

    private static List<UUID> findAnnazirTargets(Game game, UUID annazirId) {
        return game.views()
                .filter(View::isInPlay)
                .filter(v -> !v.isContested())
                .filter(v -> v.optionalCard().map(c -> {
                    if (c.isLocation()) {
                        return true;
                    }
                    if ("Equipment".equalsIgnoreCase(c.get(Card.TYPE))) {
                        UUID hostId = v.attachedToId().orElse(null);
                        return hostId != null && !hostId.equals(annazirId);
                    }
                    return false;
                }).orElse(false))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the optional once-per-turn unlock ability of {@code Baba Yaga, the Iron Hag}
     * ({@code 200157}): unlock when she successfully recruits an ally or employs a retainer.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder babaYagaRecruitEmployUnlock() {
        String actionId = "200157:recruit_employ_unlock";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Baba Yaga: Unlock After Successful Recruit/Employ")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !provider.isContested()
                        && provider.optionalBoolean(Attributes.LOCKED, false)
                        && provider.optionalBoolean(BABA_YAGA_UNLOCK_READY, false)
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(baba -> {
                    baba.set(Attributes.LOCKED, false);
                    baba.set(BABA_YAGA_UNLOCK_READY, (String) null);
                    baba.markUsedThisTurn(actionId);
                }));
    }

    /**
     * Builds the once-per-round aggravated hand strike activation of {@code Baba Yaga, the Iron Hag}
     * ({@code 200157}): burn 1 blood to make damage from her hand strikes aggravated this round.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder babaYagaAggHandStrike() {
        return GameActionDefinitionBuilder.create("200157:agg_hand_strike")
                .name("Baba Yaga: Burn 1 Blood for Aggravated Hand Strikes This Round")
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
                    if (combat == null
                            || !combat.isCombatant(provider.id())
                            || (combat.step() != CombatStep.BEFORE_STRIKES
                                    && combat.step() != CombatStep.CHOOSE_STRIKES)) {
                        return false;
                    }
                    return combat.attachedEffects().stream().noneMatch(e ->
                            StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE.equals(e.definition().id())
                                    && provider.id().equals(e.subjectId().orElse(null)));
                })
                .evaluate((game, av) -> av.provider().ifPresent(baba -> game.view().currentCombat()
                        .ifPresent(combat -> {
                            if (baba.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(baba, 1);
                                combat.attachEffect(
                                        StandardGameActions.ROUND_AGGRAVATED_HAND_DAMAGE,
                                        baba.id(),
                                        baba.id(),
                                        baba.optionalString(Attributes.CARD_ID).orElse(null));
                            }
                        })));
    }

    /**
     * Builds the Edge-gated wake ability of {@code Gracetius} ({@code 200531}): while controller
     * has The Edge, Gracetius can wake.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder gracetiusWakeWithEdge() {
        return GameActionDefinitionBuilder.create("200531:wake_edge")
                .name("Gracetius: Wake (While You Have The Edge)")
                .reaction(ActionEffectDefinition.reaction().wakesSubject())
                .assignable(isVampire())
                .usable(allOf(
                        isReady(),
                        isLocked(),
                        controlsEdge(),
                        not(isAwakeForCurrentAction()),
                        not(inReferendumState(ReferendumState.POST_REFERENDUM))));
    }

    /**
     * Builds the turn-phase lock/unlock ability of {@code Karif al Numair} ({@code 200754}): once
     * during controller's turn (even while Karif is in torpor per LSJ 20011022), lock or unlock
     * another ready Black Hand vampire.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder karifLockOrUnlockBlackHand() {
        String actionId = "200754:toggle_black_hand";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Karif al Numair: Lock or Unlock Another Ready Black Hand Vampire")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Black Hand vampire to lock or unlock")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(karif -> otherReadyBlackHandVampires(av.game(), karif.id()))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(isPlayer(), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !otherReadyBlackHandVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(karif -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    if (game.hasView(targetId)) {
                        View target = game.getView(targetId);
                        boolean locked = target.optionalBoolean(Attributes.LOCKED, false);
                        target.set(Attributes.LOCKED, !locked);
                    }
                    karif.markUsedThisTurn(actionId);
                }));
    }

    private static List<UUID> otherReadyBlackHandVampires(Game game, UUID selfId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(selfId))
                .filter(v -> isVampire().test(game, v) && isBlackHand().test(game, v))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the Blood Sorcery {@code [tha]} blood-cost discount of {@code Lord Tremere}
     * ({@code 200856}): cards requiring {@code [tha]} cost Lord Tremere 1 fewer blood.
     *
     * @return configured {@link CostModifier}
     */
    public static CostModifier lordTremereThaDiscount() {
        return context -> {
            if (context.payingMinion() == null
                    || context.card() == null
                    || context.payingMinion().isContested()) {
                return CostModifier.CostDelta.ZERO;
            }
            if ("200856".equals(context.payingMinion().optionalString(Attributes.CARD_ID).orElse(null))
                    && context.card().get(Disciplines.THAUMATURGY) != null) {
                return CostModifier.CostDelta.blood(-1);
            }
            return CostModifier.CostDelta.ZERO;
        };
    }

    /**
     * Builds the minion-phase lock/unlock ability of {@code Lord Tremere} ({@code 200856}): once
     * during controller's minion phase (even while in torpor per LSJ 20011022), lock or unlock
     * another ready Tremere or Tremere antitribu.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder lordTremereLockOrUnlock() {
        String actionId = "200856:toggle_tremere";
        return GameActionDefinitionBuilder.create(actionId)
                .name("Lord Tremere: Lock or Unlock Another Ready Tremere or Tremere Antitribu")
                .use()
                .assignable(isPlayer())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another ready Tremere or Tremere antitribu to lock or unlock")
                        .entityTypes(EntityType.MINION)
                        .regions(Region.READY)
                        .candidates(av -> av.provider()
                                .map(lt -> otherReadyTremereVampires(av.game(), lt.id()))
                                .orElse(List.of()))
                        .build())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                .usable((game, provider, subject) -> provider != null
                        && (provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !provider.isContested()
                        && !provider.isUsedThisTurn(actionId)
                        && subject != null
                        && subject.id().equals(provider.controllerId())
                        && !otherReadyTremereVampires(game, provider.id()).isEmpty())
                .evaluate((game, av) -> av.provider().ifPresent(lt -> {
                    UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                    if (game.hasView(targetId)) {
                        View target = game.getView(targetId);
                        boolean locked = target.optionalBoolean(Attributes.LOCKED, false);
                        target.set(Attributes.LOCKED, !locked);
                    }
                    lt.markUsedThisTurn(actionId);
                }));
    }

    private static List<UUID> otherReadyTremereVampires(Game game, UUID selfId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.id().equals(selfId))
                .filter(v -> isVampire().test(game, v)
                        && (hasClan("Tremere").test(game, v) || hasClan("Tremere antitribu").test(game, v)))
                .map(View::id)
                .toList();
    }

    /**
     * Builds the optional pool-gain ability of {@code Matasuntha} ({@code 200956}): after a minion
     * in combat with Matasuntha leaves the ready region, controller may gain 1 pool.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder matasunthaGainPool() {
        return GameActionDefinitionBuilder.create("200956:combat_gain_pool")
                .name("Matasuntha: Gain 1 Pool (Opposing Minion Left Ready Region)")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> provider != null
                        && provider.isInPlay()
                        && !provider.isContested()
                        && provider.optionalBoolean(MATASUNTHA_POOL_READY, false)
                        && subject != null
                        && subject.id().equals(provider.controllerId()))
                .evaluate((game, av) -> av.provider().ifPresent(matasuntha -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                    matasuntha.set(MATASUNTHA_POOL_READY, (String) null);
                }));
    }

    /**
     * Builds the predator borrow ability of {@code Miguel Cordovera} ({@code 200986}): during
     * controller's predator's minion phase, predator can burn 1 pool to unlock and take control of
     * Miguel until the end of the minion phase.
     *
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder miguelPredatorBorrow() {
        return GameActionDefinitionBuilder.create("200986:predator_borrow")
                .name("Miguel Cordovera: Burn 1 Pool to Unlock and Take Control Until End of Minion Phase")
                .use()
                .assignable(isPlayer())
                .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer(), canPayPool(1)))
                .usable((game, provider, subject) -> {
                    if (provider == null
                            || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || provider.isContested()
                            || provider.optionalId(MIGUEL_PREVIOUS_CONTROLLER).isPresent()
                            || subject == null) {
                        return false;
                    }
                    PlayerView currentCtrl = game.view().player(provider.controllerId());
                    return currentCtrl != null
                            && subject.id().equals(currentCtrl.predatorId());
                })
                .evaluate((game, av) -> av.provider().ifPresent(miguel -> {
                    PlayerView predator = game.view().player(av.controllerId());
                    if (predator == null || predator.pool() < 1) {
                        return;
                    }
                    StandardGameActions.payPool(game, predator, 1);
                    miguel.set(MIGUEL_PREVIOUS_CONTROLLER, miguel.controllerId());
                    miguel.set(Attributes.CONTROLLER, predator.id());
                    miguel.set(Attributes.LOCKED, false);
                    game.reconcile();
                }));
    }

    /**
     * Builds the end-of-minion-phase control-return trigger for {@code Miguel Cordovera}
     * ({@code 200986}): restores control to his previous controller when the minion phase ends.
     *
     * @return configured {@link TriggerDefinition}
     */
    public static TriggerDefinition miguelReturnControlTrigger() {
        return TriggerDefinitionBuilder.create("200986:return_control")
                .name("Miguel Cordovera: Return Control at End of Minion Phase")
                .onPhaseEnd(Phase.MINION)
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(View::isInPlay)
                        .ifPresent(miguel -> miguel.optionalId(MIGUEL_PREVIOUS_CONTROLLER).ifPresent(prevCtrl -> {
                            miguel.set(Attributes.CONTROLLER, prevCtrl);
                            miguel.set(MIGUEL_PREVIOUS_CONTROLLER, (UUID) null);
                            game.reconcile();
                        })))
                .build();
    }
}
