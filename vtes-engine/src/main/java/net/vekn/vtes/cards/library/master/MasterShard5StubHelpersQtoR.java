package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Master Shard 5 cards {@code 101534 Quietus} through
 * {@code 101654 Rötschreck} (22 cards, alphabetical).
 */
public final class MasterShard5StubHelpersQtoR {

    private static final String CLAN_BAALI = "Baali";
    private static final String CLAN_CAITIFF = "Caitiff";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_SAMEDI = "Samedi";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";

    private static final String REALM_PREY_TURN = "realmPreyTurn";
    private static final String REALM_PREY_LAST_POOL = "realmPreyLastPool";
    private static final String REALM_PREY_GAINED = "realmPreyGained";
    private static final String REALM_PREY_GRANTED = "realmPreyGranted";
    private static final String REDLINE_PRESS_COMBAT_ID = "redlinePressCombatId";
    private static final String RUINS_COUNTED_INFERNAL = "ruinsCharizelCountedInfernal";

    private MasterShard5StubHelpersQtoR() {
    }

    // =========================================================================
    // #65 — 101534 Quietus
    // =========================================================================

    /**
     * Builds {@code Quietus} ({@code 101534}): Discipline master granting {@code +1} level of
     * Quietus {@code [qui]} and {@code +1} capacity to a vampire without superior Quietus.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quietus(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Quietus")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("qui")
                .gameAction(MasterCardHelpers.disciplineMaster("qui", null));
    }

    // =========================================================================
    // #66 — 101536 The Rack
    // =========================================================================

    /**
     * Builds {@code The Rack} ({@code 101536}): unique location; chooses a ready vampire you
     * control on play or control change ({@code 101536:choose_target}); during controller's unlock
     * phase the chosen vampire (ready or in torpor per {@code [PIB 20150522]} /
     * {@code [LSJ 20010623]}) can gain 2 blood as chosen by that vampire's controller
     * ({@code [ANK 20200130-2]}); stealable as a directed action by another Methuselah's vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theRack(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Rack")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.rackPlay())
                .providedGameAction(StandardGameActions.rackGainBlood())
                .providedGameAction(StandardGameActions.rackSteal())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_target")
                        .name("The Rack: Choose Ready Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control for The Rack")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 1)
                                .candidates(av -> readyControlledVampireIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View rack = av.provider().or(av::subject).orElse(null);
                            if (rack == null || !rack.isInPlay() || rack.isAnyContested()) {
                                return;
                            }
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId != null && game.hasView(targetId)) {
                                View target = game.getView(targetId);
                                if (isReady().test(game, target)
                                        && !target.isAnyContested()
                                        && isVampire().test(game, target)
                                        && av.controllerId().equals(target.controllerId())) {
                                    rack.set(Attributes.TARGET_MINION, targetId);
                                }
                            }
                        }));
    }

    // =========================================================================
    // #67 — 101548 Ravager
    // =========================================================================

    /**
     * Builds {@code Ravager} ({@code 101548}): Kiasyd master; attach to any in-play uncontested
     * Kiasyd (ready or torpor); non-changelings cannot block that Kiasyd's undirected hunt actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ravager(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasClan(Clan.KIASYD).test(game, v);
        return CardBuilder.create(id)
                .name("Ravager")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_KIASYD)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (!isActiveInPlayPermanent(game, source)
                                || action == null
                                || actor == null
                                || candidateBlocker == null) {
                            return false;
                        }
                        if (!source.attachedToId().map(actor.id()::equals).orElse(false)) {
                            return false;
                        }
                        if (action.actionKind() != ActionKind.HUNT || action.definition().isDirected(game, action)) {
                            return false;
                        }
                        return !candidateBlocker.optionalCard()
                                .map(c -> c.hasSubtype("Changeling"))
                                .orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.KIASYD),
                                (game, subject) -> game != null && game.views().anyMatch(v -> validHost.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Kiasyd to receive Ravager")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    // =========================================================================
    // #68 — 101552 Ravnos Cache
    // =========================================================================

    /**
     * Builds {@code Ravnos Cache} ({@code 101552}): Ravnos unique location using counters; move
     * 1 pool + 1 blood bank counter during master phase; minions you control can lock to pay blood
     * or pool costs of equipment they equip ({@code [RTR 19960112]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ravnosCache(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ravnos Cache")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_RAVNOS)
                .usesCounters()
                .survivesZeroCounters()
                .alternateCostSource(StandardGameActions.ravnosCacheAlternateCostSource())
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(Clan.RAVNOS)))))
                .providedGameAction(StandardGameActions.ravnosCacheAddCounters())
                .providedGameAction(StandardGameActions.ravnosCachePayPool())
                .providedGameAction(StandardGameActions.ravnosCachePayBlood());
    }

    // =========================================================================
    // #69 — 101553 Ravnos Carnival
    // =========================================================================

    /**
     * Builds {@code Ravnos Carnival} ({@code 101553}): Ravnos unique location, cost 1 pool; enters
     * with 1 counter per controlled Ravnos; Ravnos you control can spend counters for blood costs
     * of action cards they play ({@code [LSJ 20050408]}, {@code [ANK 20180109]}); burns at 0.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ravnosCarnival(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ravnos Carnival")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_RAVNOS)
                .poolCost(1)
                .usesCounters()
                .alternateCostSource(StandardGameActions.ravnosCarnivalAlternateCostSource())
                .gameAction(StandardGameActions.ravnosCarnivalPlay())
                .providedGameAction(StandardGameActions.ravnosCarnivalPayBlood());
    }

    // =========================================================================
    // #70 — 101562 The Realm of the Black Sun
    // =========================================================================

    /**
     * Builds {@code The Realm of the Black Sun} ({@code 101562}): Ministry unique master; put in
     * play; if your prey gains 1 or more pool during their master phase, you can gain 1 pool; any
     * minion can burn this card as a directed action (titled vampires get {@code -1} stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theRealmOfTheBlackSun(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Realm of the Black Sun")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_MINISTRY)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(Clan.MINISTRY))
                        .evaluate((game, av) -> StandardGameActions.putPlayedMasterInPlay(
                                game, av, game.view().player(av.controllerId()))))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_begin")
                        .name("The Realm of the Black Sun: Snapshot Prey Pool")
                        .onPhaseBegin(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(realm -> isActiveInPlayPermanent(game, realm))
                                .ifPresent(realm -> resetRealmPreyMasterSnapshot(game, realm))))
                .trigger(TriggerDefinitionBuilder.create(id + ":state_check")
                        .name("The Realm of the Black Sun: Track Prey Master Pool Gain")
                        .onStateCheck()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(realm -> isActiveInPlayPermanent(game, realm))
                                .ifPresent(realm -> observeRealmPreyMasterPool(game, realm))))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_end")
                        .name("The Realm of the Black Sun: Gain 1 Pool After Prey Master Phase")
                        .onPhaseEnd(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(realm -> isActiveInPlayPermanent(game, realm))
                                .ifPresent(realm -> {
                                    PlayerView ctrl = game.view().player(realm.controllerId());
                                    PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    boolean preyEndedMaster = context.subjectId() != null
                                            ? prey.id().equals(context.subjectId())
                                            : prey.id().equals(game.view().activePlayerId());
                                    if (!preyEndedMaster) {
                                        return;
                                    }
                                    observeRealmPreyMasterPoolForPrey(game, realm, prey);
                                    if (realm.optionalBoolean(REALM_PREY_GAINED, false)
                                            && !realm.optionalBoolean(REALM_PREY_GRANTED, false)) {
                                        realm.set(REALM_PREY_GRANTED, true);
                                        MasterCardHelpers.gainPool(ctrl, 1);
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("The Realm of the Black Sun: Gain 1 Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.id().equals(provider.controllerId())
                                && isPreyActiveInMasterPhase(game, provider)
                                && provider.optionalBoolean(REALM_PREY_GAINED, false)
                                && !provider.optionalBoolean(REALM_PREY_GRANTED, false))
                        .evaluate((game, av) -> av.provider()
                                .filter(realm -> isActiveInPlayPermanent(game, realm))
                                .ifPresent(realm -> {
                                    if (!isPreyActiveInMasterPhase(game, realm)
                                            || !realm.optionalBoolean(REALM_PREY_GAINED, false)
                                            || realm.optionalBoolean(REALM_PREY_GRANTED, false)) {
                                        return;
                                    }
                                    realm.set(REALM_PREY_GRANTED, true);
                                    PlayerView ctrl = game.view().player(av.controllerId());
                                    if (ctrl != null && !ctrl.isOusted()) {
                                        MasterCardHelpers.gainPool(ctrl, 1);
                                    }
                                })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn The Realm of the Black Sun",
                        isMinion(),
                        0,
                        (game, action) -> isVampire().test(game, action.actingMinion())
                                && isTitled().test(game, action.actingMinion()) ? -1 : 0));
    }

    // =========================================================================
    // #71 — 101564 Rebel
    // =========================================================================

    /**
     * Builds {@code Rebel} ({@code 101564}): Archetype, Trifle; attach to a vampire you control
     * (ready or torpor); once each turn, if they block a titled vampire or a political action,
     * gains 1 blood before block resolution (wired in {@code ActionView.declareBlocked()}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rebel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Rebel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, true));
    }

    // =========================================================================
    // #72 — 101569 Recruitment
    // =========================================================================

    /**
     * Builds {@code Recruitment} ({@code 101569}): cost 2 pool; search your crypt for a vampire,
     * reveal it, place it face down in your uncontrolled region, and shuffle afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder recruitment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.searchCryptToUncontrolledMaster(id, "Recruitment", 2, Card::isVampire, 0);
    }

    // =========================================================================
    // #73 — 101577 Redeem the Lost Soul
    // =========================================================================

    /**
     * Builds {@code Redeem the Lost Soul} ({@code 101577}): choose a vampire in your ash heap,
     * gain {@code floor(capacity / 2)} pool, and remove that vampire from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redeemTheLostSoul(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Redeem the Lost Soul")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && player.ashHeap().stream().anyMatch(v -> isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in your ash heap to remove from the game")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(vamp -> ctrl.ashHeap().stream().anyMatch(c -> c.id().equals(vamp.id()))
                                            && isVampire().test(game, vamp))
                                    .ifPresent(vamp -> {
                                        int gain = vamp.integerValue(Attributes.CAPACITY, 0).value() / 2;
                                        vamp.moveTo(Region.REMOVED);
                                        if (gain > 0 && !ctrl.isOusted()) {
                                            MasterCardHelpers.gainPool(ctrl, gain);
                                        }
                                        ctrl.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // #74 — 101580 Redline
    // =========================================================================

    /**
     * Builds {@code Redline} ({@code 101580}): out-of-turn master playable when a Blood Hunt
     * referendum passes and would burn another Methuselah's vampire; prevents the burn, takes
     * control of that vampire, makes them Independent, grants 1 optional press per combat against
     * a Camarilla vampire and a {@code +1} stealth {@code (D)} enter-combat action against any
     * Camarilla vampire, and burns if the vampire changes sects.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder redline(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Redline")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && findRedlineTargetVampire(game, player.id()).isPresent())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View target = findRedlineTargetVampire(game, ctrl.id()).orElse(null);
                            game.view().set(Attributes.REDLINE_PENDING_VAMP, (UUID) null);
                            game.view().currentReferendum()
                                    .filter(r -> r.isBloodHunt()
                                            && r.optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false))
                                    .ifPresent(r -> r.set(Attributes.BLOOD_HUNT_BURN_PENDING, false));
                            if (target == null || !target.isInPlay() || ctrl.isOusted()
                                    || ctrl.id().equals(target.controllerId())) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.transferPermanentControl(game, target, ctrl);
                            target.set(Attributes.SECT, Sect.INDEPENDENT);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.checkTitleContest(target);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Redline: Optional Press vs Camarilla Vampire")
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(1)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .build())
                        .inPlayProvidedAbility()
                        .assignable(isVampire())
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.PRESS
                                        && c.isCombatant(subject.id())
                                        && isOpposingCamarillaVampire(game, c, subject.id()))
                                .isPresent())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().currentCombat()
                                .map(c -> !c.id().toString().equals(
                                        provider.optionalString(REDLINE_PRESS_COMBAT_ID).orElse("")))
                                .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(redline -> game.view().currentCombat()
                                .ifPresent(c -> redline.set(REDLINE_PRESS_COMBAT_ID, c.id().toString())))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Redline: Enter Combat With Camarilla Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .enterCombat()
                                .directed(true)
                                .baseStealth(1)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !eligibleRedlineRushTargets(game, subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Camarilla vampire to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleRedlineRushTargets(av.game(), av.subject().orElse(null)))
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_sect_change")
                        .name("Redline: Burn If Host Changes Sect")
                        .onStateCheck()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(redline -> {
                                    View host = redline.attachedTo().orElse(null);
                                    if (host == null
                                            || !host.isInPlay()
                                            || host.enumValue(Attributes.SECT, Sect.class).value() != Sect.INDEPENDENT) {
                                        StandardGameActions.burnPermanentToAshHeap(game, redline);
                                    }
                                })));
    }

    // =========================================================================
    // #75 — 101584 Regarhagan's Hold
    // =========================================================================

    /**
     * Builds {@code Regarhagan's Hold} ({@code 101584}): out-of-turn master, cost 2 pool; put in
     * play under another Methuselah's control during their unlock phase (max 1 per Methuselah) and
     * attach a reaction card from their ash heap ({@code [LSJ 20021128]} burned when Hold leaves
     * play); copies of that reaction card cost their vampires {@code +1} blood; controller may
     * spend a master phase action to move 1 pool onto this card, burning it at 2 pool counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regarhagansHold(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Regarhagan's Hold")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(2)
                .usesCounters(Attributes.POOL)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (context == null || context.game() == null || context.card() == null
                                || context.payingMinion() == null || !isActiveInPlayPermanent(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                            return CostDelta.ZERO;
                        }
                        if (!source.controllerId().equals(context.payingMinion().controllerId())
                                || !isVampire().test(context.game(), context.payingMinion())) {
                            return CostDelta.ZERO;
                        }
                        String chosenCardDefId = source.optionalString(Attributes.OPTION).orElse(null);
                        if (chosenCardDefId != null && chosenCardDefId.equals(context.card().id())) {
                            return CostDelta.blood(1);
                        }
                        boolean matchesAttached = source.attachedViews().stream()
                                .anyMatch(att -> context.card().id().equals(
                                        att.optionalString(Attributes.CARD_ID).orElse(null)));
                        return matchesAttached ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction()))
                        .usable(canPayCardPool(2))
                        .usable((game, subject) -> {
                            if (game == null || !(subject instanceof PlayerView self)) {
                                return false;
                            }
                            PlayerView target = game.view().activePlayer();
                            return target != null
                                    && !target.isOusted()
                                    && !target.id().equals(self.id())
                                    && MasterLocationActions.countControlledCardsInPlay(game, target.id(), id) == 0
                                    && !ashHeapReactionCardIds(target).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a reaction card from the active Methuselah's ash heap for Regarhagan's Hold")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> ashHeapReactionCardIds(av.game().view().activePlayer()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView target = game.view().activePlayer();
                            View chosen = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> target != null
                                            && target.ashHeap().stream().anyMatch(a -> a.id().equals(c.id()))
                                            && isReactionCard(c))
                                    .orElse(null);
                            View hold = av.provider()
                                    .filter(v -> v.type() == EntityType.CARD)
                                    .or(() -> av.subject().filter(v -> v.type() == EntityType.CARD))
                                    .orElse(null);
                            if (hold == null
                                    || target == null
                                    || target.isOusted()
                                    || av.controllerId().equals(target.id())
                                    || MasterLocationActions.countControlledCardsInPlay(game, target.id(), id) > 0
                                    || chosen == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            hold.set(Attributes.CONTROLLER, target.id());
                            hold.set(Attributes.LOCKED, false);
                            hold.set(Attributes.POOL, 0);
                            hold.moveTo(Region.IN_PLAY);
                            target.attachView(hold);
                            chosen.set(Attributes.CONTROLLER, target.id());
                            chosen.moveTo(Region.IN_PLAY);
                            hold.attachView(chosen);
                            chosen.optionalString(Attributes.CARD_ID)
                                    .ifPresent(cid -> hold.set(Attributes.OPTION, cid));
                            hold.syncProvidedGameActions();
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_pool")
                        .name("Regarhagan's Hold: Move 1 Pool to Hold")
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(1))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(hold -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, hold)
                                    || ctrl == null
                                    || ctrl.isOusted()
                                    || !ctrl.id().equals(hold.controllerId())
                                    || ctrl.pool() < 1) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            int nextPool = hold.optionalInteger(Attributes.POOL, 0) + 1;
                            hold.set(Attributes.POOL, nextPool);
                            if (nextPool >= 2) {
                                StandardGameActions.burnPermanentToAshHeap(game, hold);
                            }
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_at_two")
                        .name("Regarhagan's Hold: Burn at 2 Pool Counters")
                        .onStateCheck()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(hold -> isActiveInPlayPermanent(game, hold)
                                        && hold.optionalInteger(Attributes.POOL, 0) >= 2)
                                .ifPresent(hold -> StandardGameActions.burnPermanentToAshHeap(game, hold))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Regarhagan's Hold: Burn Attached Reaction Card on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(hold -> {
                                    for (View att : List.copyOf(hold.attachedViews())) {
                                        hold.detachView(att);
                                        att.moveTo(Region.ASH_HEAP);
                                        att.optionalId(Attributes.OWNER)
                                                .filter(game::hasView)
                                                .map(game.view()::player)
                                                .ifPresent(PlayerView::reconcile);
                                    }
                                })));
    }

    // =========================================================================
    // #76 — 101586 Regenerative Blood
    // =========================================================================

    /**
     * Builds {@code Regenerative Blood} ({@code 101586}): Samedi unique master, cost 1 pool, Burn
     * Option ({@code [LSJ 20100203-2]}); attach to a Samedi you control (ready or torpor); heals
     * 2 non-aggravated damage per blood burned (wired in {@code CombatStateSupport}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regenerativeBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasClan(Clan.SAMEDI).test(game, v);
        return CardBuilder.create(id)
                .name("Regenerative Blood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_SAMEDI)
                .poolCost(1)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.SAMEDI),
                                controlsMinionMatching(validHost)))
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Samedi you control to receive Regenerative Blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> av.controllerId().equals(host.controllerId())
                                        && validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    // =========================================================================
    // #77 — 101587 Regent
    // =========================================================================

    /**
     * Builds {@code Regent} ({@code 101587}): unique title master, cost 1 pool; attach to a
     * controlled Sabbat vampire with capacity 8 or more (ready or torpor); transfers to a Sabbat
     * diablerist before blood hunt; provides {@code 101587:enter_combat} requiring Sabbat
     * ({@code [LSJ 20080604]}), disabled while contested ({@code [LSJ 20070808-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder regent(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasSect(Sect.SABBAT).test(game, v)
                && hasMinCapacity(8).test(game, v);
        return CardBuilder.create(id)
                .name("Regent")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .transfersOnDiablerieToSect(Sect.SABBAT)
                .attributeEffect(Attributes.TITLE, Title.REGENT)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(validHost))
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Sabbat vampire with capacity 8 or more you control to become Regent")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && validHost.test(game, v))
                                    .orElse(null);
                            View card = av.provider()
                                    .filter(v -> v.type() == EntityType.CARD)
                                    .or(() -> av.subject().filter(v -> v.type() == EntityType.CARD))
                                    .orElse(null);
                            if (target == null || card == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            card.set(Attributes.CONTROLLER, av.controllerId());
                            card.set(Attributes.LOCKED, false);
                            card.moveTo(Region.IN_PLAY);
                            target.attachView(card);
                            game.checkContest(card);
                            game.checkTitleContest(target);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Regent: Enter Combat With Regent")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .requiredSects(Sect.SABBAT)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedTo()
                                .filter(host -> isReady().test(game, host)
                                        && !host.isAnyContested()
                                        && !host.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                                        && !subject.id().equals(host.id())
                                        && !subject.controllerId().equals(host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedToId)
                                .ifPresent(hostId -> av.set(Attributes.TARGET_MINION, hostId))));
    }

    // =========================================================================
    // #78 — 101601 Remover
    // =========================================================================

    /**
     * Builds {@code Remover} ({@code 101601}): attach to any in-play uncontested Black Hand
     * vampire (ready or torpor, max 1); grants a {@code +1} stealth {@code (D)} action
     * ({@code 101601:lock_card}) to lock any unlocked in-play card (including a minion) controlled
     * by another Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder remover(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && isBlackHand().test(game, v)
                && notHasAttachedCard(id).test(game, v);
        return CardBuilder.create(id)
                .name("Remover")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game != null && game.views().anyMatch(v -> validHost.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Black Hand vampire to receive Remover")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_card")
                        .name("Remover: Lock Any Card (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":lock_card")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.isInPlay() && !c.isAnyContested())
                                        .ifPresent(c -> c.set(Attributes.LOCKED, true)))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !eligibleRemoverTargets(game, subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an unlocked in-play card controlled by another Methuselah to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR, Region.IN_PLAY)
                                .candidates(av -> eligibleRemoverTargets(av.game(), av.subject().orElse(null)))
                                .build()));
    }

    // =========================================================================
    // #79 — 101607 Research
    // =========================================================================

    /**
     * Builds {@code Research} ({@code 101607}): once per game per Methuselah (cancel-safe per
     * {@code [ANK 20190104]}); search your library for up to 3 cards, shuffle your library, and
     * place the chosen cards face down in your {@link Region#RESEARCH} area.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder research(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Research")
                .type(MasterCardHelpers.MASTER_TYPE)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !wasPlayedOncePerGameByPlayer(game, player, id))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose up to 3 cards from your library to place in your research area")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 3)
                                .maxSelections(av -> Math.min(
                                        3, av.game().view().player(av.controllerId()).library().size()))
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            markPlayedOncePerGameByPlayer(ctrl, id);
                            List<UUID> chosenIds = MasterCardHelpers.parseUuidList(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            Set<UUID> moved = new HashSet<>();
                            for (UUID cid : chosenIds) {
                                if (moved.size() >= 3) {
                                    break;
                                }
                                if (!moved.add(cid) || !game.hasView(cid)) {
                                    continue;
                                }
                                View card = game.getView(cid);
                                if (ctrl.library().stream().anyMatch(c -> c.id().equals(cid))) {
                                    card.moveTo(Region.RESEARCH);
                                    card.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                                }
                            }
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.library());
                            ctrl.reconcile();
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // #80 — 102388 Respected Representative
    // =========================================================================

    /**
     * Builds {@code Respected Representative} ({@code 102388}): Title master; add 1 blood to a
     * non-titled, non-Caitiff Camarilla vampire with capacity 4 or more you control (ready or
     * torpor) and attach as Camarilla Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder respectedRepresentative(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && not(isTitled()).test(game, v)
                && v.enumValue(Attributes.TITLE, Title.class).value() == null
                && not(hasClan(Clan.CAITIFF)).test(game, v)
                && hasSect(Sect.CAMARILLA).test(game, v)
                && hasMinCapacity(4).test(game, v);
        return CardBuilder.create(id)
                .name("Respected Representative")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-titled, non-Caitiff Camarilla vampire with capacity 4 or more you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(vamp -> av.controllerId().equals(vamp.controllerId())
                                        && validHost.test(game, vamp))
                                .ifPresentOrElse(
                                        vamp -> {
                                            StandardGameActions.gainBloodCapped(vamp, 1);
                                            StandardGameActions.putPlayedMasterInPlay(game, av, vamp);
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    // =========================================================================
    // #81 — 101619 Retribution
    // =========================================================================

    /**
     * Builds {@code Retribution} ({@code 101619}): once per game per Methuselah (cancel-safe per
     * {@code [ANK 20190104]}); choose a minion who successfully bled you for more than 1 pool
     * since your last turn ({@code [LSJ 20020429]}) and inflict 3 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder retribution(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Retribution")
                .type(MasterCardHelpers.MASTER_TYPE)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !wasPlayedOncePerGameByPlayer(game, player, id)
                                && !eligibleRetributionTargets(game, player).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion who bled you for more than 1 pool since your last turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleRetributionTargets(
                                        av.game(), av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            markPlayedOncePerGameByPlayer(ctrl, id);
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(tid -> eligibleRetributionTargets(game, ctrl).contains(tid))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(target -> MasterCardHelpers.applyUnpreventableDamage(game, target, 3));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #82 — 101647 Rogue
    // =========================================================================

    /**
     * Builds {@code Rogue} ({@code 101647}): Master: trifle; play on a vampire who committed
     * diablerie since your last turn ({@code [LSJ 20020429]}); provides global attached
     * {@code 101647:enter_combat} allowing any ready unlocked vampire to enter combat with that
     * vampire as a {@code (D)} action ({@code +1} stealth if acting vampire has Auspex
     * {@code [aus]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rogue(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Rogue")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !eligibleRogueTargets(game, player).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire who committed diablerie since your last turn for Rogue")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleRogueTargets(
                                        av.game(), av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(tid -> eligibleRogueTargets(game, ctrl).contains(tid))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresentOrElse(
                                            host -> {
                                                StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                                av.provider().ifPresent(View::syncProvidedGameActions);
                                                game.reconcile();
                                            },
                                            () -> StandardGameActions.discardPlayedMasterCard(game, av));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Rogue: Enter Combat With Rogue")
                        .action(ActionDefinition.builder(id + ":enter_combat")
                                .directed(true)
                                .enterCombat()
                                .baseStealth((game, action) -> hasDiscipline(Disciplines.AUSPEX)
                                        .test(game, action.actingMinion()) ? 1 : 0)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && provider.attachedTo()
                                .filter(host -> isReady().test(game, host)
                                        && !host.isAnyContested()
                                        && !subject.id().equals(host.id())
                                        && !subject.controllerId().equals(host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .flatMap(View::attachedToId)
                                .ifPresent(hostId -> av.set(Attributes.TARGET_MINION, hostId))));
    }

    // =========================================================================
    // #83 — 101653 The Rose Foundation
    // =========================================================================

    /**
     * Builds {@code The Rose Foundation} ({@code 101653}): unique location, cost 1 pool; lock this
     * location and burn 1 conviction from a ready Imbued you control to reduce a bleed against you
     * by 1 ({@code 101653:reduce_bleed}) or gain 2 votes in a referendum ({@code 101653:votes}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theRoseFoundation(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Rose Foundation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_bleed")
                        .name("The Rose Foundation: Lock & Burn 1 Conviction to Reduce Bleed by 1")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from The Rose Foundation"))
                        .inPlayProvidedAbility()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && !eligibleRoseFoundationImbued(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Imbued you control to burn 1 conviction for The Rose Foundation")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleRoseFoundationImbued(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isUnlockedActivePermanentControlledBy(game, loc, av.controller())) {
                                return;
                            }
                            View imbued = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(tid -> eligibleRoseFoundationImbued(game, av.controllerId()).contains(tid))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (imbued == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payConviction(imbued, 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("The Rose Foundation: Lock & Burn 1 Conviction for +2 Votes")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && hasReferendumPollingImpulse(game, subject.id())
                                && !eligibleRoseFoundationImbued(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Imbued you control to burn 1 conviction for +2 votes")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleRoseFoundationImbued(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isUnlockedActivePermanentControlledBy(game, loc, av.controller())
                                    || !hasReferendumPollingImpulse(game, av.controllerId())) {
                                return;
                            }
                            View imbued = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(tid -> eligibleRoseFoundationImbued(game, av.controllerId()).contains(tid))
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (imbued == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payConviction(imbued, 1);
                            game.view().currentReferendum()
                                    .ifPresent(ref -> ref.addPlayerBonusVotes(av.controllerId(), 2));
                        })));
    }

    // =========================================================================
    // #84 — 101659 Ruins of Charizel
    // =========================================================================

    /**
     * Builds {@code Ruins of Charizel} ({@code 101659}): Baali unique location; captures pool
     * burned to unlock controlled Infernal minions using their Infernal trait
     * ({@code [LSJ 20050228-2]}); during an action burn X counters to reduce a bleed against you
     * by X; burns all counters during your predator's discard phase (surviving at 0 counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ruinsOfCharizel(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ruins of Charizel")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BAALI)
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(allOf(isReady(), isVampire(), hasClan(Clan.BAALI)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_reset")
                        .name("Ruins of Charizel: Reset Unlock-Phase Infernal Tracker")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(ruins -> ruins.set(RUINS_COUNTED_INFERNAL, (String) null))))
                .trigger(TriggerDefinitionBuilder.create(id + ":infernal_capture")
                        .name("Ruins of Charizel: Capture Infernal Unlock Pool")
                        .onStateCheck()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ruins -> isActiveInPlayPermanent(game, ruins))
                                .ifPresent(ruins -> syncRuinsOfCharizelInfernalCounters(game, ruins))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_end_sync")
                        .name("Ruins of Charizel: Finalize Infernal Unlock Pool Capture")
                        .onPhaseEnd(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ruins -> isActiveInPlayPermanent(game, ruins))
                                .ifPresent(ruins -> syncRuinsOfCharizelInfernalCounters(game, ruins))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_bleed")
                        .name("Ruins of Charizel: Burn X Counters to Reduce Bleed by X")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    int amount = eff.optionalInteger(Attributes.AMOUNT, 0);
                                    if (amount > 0) {
                                        eff.set(Attributes.BLEED_AMOUNT, -amount);
                                    }
                                }))
                        .inPlayProvidedAbility()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many counters to burn from Ruins of Charizel to reduce the bleed")
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> Math.max(1, p.optionalInteger(Attributes.COUNTERS, 0)))
                                        .orElse(1))
                                .unit("counters")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(ruins -> {
                            if (!isActiveInPlayPermanent(game, ruins)
                                    || !av.controllerId().equals(ruins.controllerId())) {
                                av.set(Attributes.AMOUNT, 0);
                                return;
                            }
                            int counters = ruins.optionalInteger(Attributes.COUNTERS, 0);
                            int burn = Math.min(counters, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)));
                            if (burn <= 0) {
                                av.set(Attributes.AMOUNT, 0);
                                return;
                            }
                            ruins.set(Attributes.COUNTERS, counters - burn);
                            av.set(Attributes.AMOUNT, burn);
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":predator_discard_burn")
                        .name("Ruins of Charizel: Burn All Counters During Predator's Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(ruins -> isActiveInPlayPermanent(game, ruins))
                                .ifPresent(ruins -> {
                                    PlayerView ctrl = game.view().player(ruins.controllerId());
                                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                                    if (pred != null
                                            && !pred.isOusted()
                                            && pred.id().equals(context.subjectId())
                                            && ruins.optionalInteger(Attributes.COUNTERS, 0) > 0) {
                                        ruins.set(Attributes.COUNTERS, 0);
                                    }
                                })));
    }

    // =========================================================================
    // #85 — 101662 The Rumor Mill, Tabloid Newspaper
    // =========================================================================

    /**
     * Builds {@code The Rumor Mill, Tabloid Newspaper} ({@code 101662}): unique location, cost 1
     * pool; lock during an action (requiring action impulse per {@code [ANK 20200607]}) to choose
     * a vampire who can burn 1 blood for {@code +1} intercept during that action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theRumorMillTabloidNewspaper(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Rumor Mill, Tabloid Newspaper")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(StandardGameActions.rumorMillChoose())
                .providedGameAction(StandardGameActions.rumorMillIntercept());
    }

    // =========================================================================
    // #86 — 101654 Rötschreck
    // =========================================================================

    /**
     * Builds {@code Rötschreck} ({@code 101654}): out-of-turn Frenzy master playable when an
     * opposing minion attempts to inflict aggravated damage by strike on a vampire; ends combat,
     * attaches to that vampire (who is locked, sent to torpor, and does not unlock as normal),
     * and burns during that vampire's next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rotschreck(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("R\u00f6tschreck")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .frenzy()
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_unlock")
                        .name("R\u00f6tschreck: Burn During Next Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(rotschreck -> rotschreck.attachedTo().ifPresent(host -> {
                                    host.detachView(rotschreck);
                                    rotschreck.moveTo(Region.ASH_HEAP);
                                    host.reconcile();
                                    rotschreck.optionalId(Attributes.OWNER)
                                            .filter(game::hasView)
                                            .map(game.view()::player)
                                            .ifPresent(PlayerView::reconcile);
                                }))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> game != null && game.view().currentCombat()
                                .map(c -> c.isRotschreckTargetEligible(c.actingMinionId())
                                        || c.isRotschreckTargetEligible(c.defendingMinionId()))
                                .orElse(false))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to be sent to torpor by R\u00f6tschreck")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().view().currentCombat()
                                        .map(c -> Stream.of(c.actingMinionId(), c.defendingMinionId())
                                                .filter(c::isRotschreckTargetEligible)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (combat == null
                                    || targetId == null
                                    || !game.hasView(targetId)
                                    || !combat.isRotschreckTargetEligible(targetId)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View target = game.getView(targetId);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            combat.set(Attributes.ROTSCHRECK_PENDING_TARGET, targetId);
                            combat.enterEndOfCombat();
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // Private Helpers
    // =========================================================================

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static List<UUID> readyControlledVampireIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> controllerId.equals(v.controllerId()))
                .filter(v -> isReady().test(game, v) && !v.isAnyContested() && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isPreyActiveInMasterPhase(Game game, View realm) {
        if (game == null || realm == null || game.view().phase() != Phase.MASTER) {
            return false;
        }
        PlayerView ctrl = game.view().player(realm.controllerId());
        PlayerView prey = ctrl != null && !ctrl.isOusted() ? ctrl.prey() : null;
        return prey != null
                && !prey.isOusted()
                && prey.id().equals(game.view().activePlayerId());
    }

    private static void resetRealmPreyMasterSnapshot(Game game, View realm) {
        if (!isPreyActiveInMasterPhase(game, realm)) {
            return;
        }
        PlayerView prey = game.view().player(realm.controllerId()).prey();
        realm.set(REALM_PREY_TURN, game.view().optionalInteger(Attributes.ROUND, 1));
        realm.set(REALM_PREY_LAST_POOL, prey.pool());
        realm.set(REALM_PREY_GAINED, false);
        realm.set(REALM_PREY_GRANTED, false);
    }

    private static void observeRealmPreyMasterPool(Game game, View realm) {
        if (!isPreyActiveInMasterPhase(game, realm)) {
            return;
        }
        observeRealmPreyMasterPoolForPrey(game, realm, game.view().player(realm.controllerId()).prey());
    }

    private static void observeRealmPreyMasterPoolForPrey(Game game, View realm, PlayerView prey) {
        int turn = game.view().optionalInteger(Attributes.ROUND, 1);
        if (realm.optionalInteger(REALM_PREY_TURN, -1) != turn) {
            realm.set(REALM_PREY_TURN, turn);
            realm.set(REALM_PREY_LAST_POOL, prey.pool());
            realm.set(REALM_PREY_GAINED, false);
            realm.set(REALM_PREY_GRANTED, false);
            return;
        }
        int curPool = prey.pool();
        int lastPool = realm.optionalInteger(REALM_PREY_LAST_POOL, curPool);
        if (curPool > lastPool) {
            realm.set(REALM_PREY_GAINED, true);
        }
        realm.set(REALM_PREY_LAST_POOL, curPool);
    }

    private static Optional<View> findRedlineTargetVampire(Game game, UUID playingPlayerId) {
        if (game == null || playingPlayerId == null) {
            return Optional.empty();
        }
        ReferendumView ref = game.view().currentReferendum()
                .filter(r -> r.isBloodHunt() && r.optionalBoolean(Attributes.BLOOD_HUNT_BURN_PENDING, false))
                .orElse(null);
        if (ref == null) {
            return Optional.empty();
        }
        UUID pendingId = game.view().optionalId(Attributes.REDLINE_PENDING_VAMP)
                .or(() -> ref.targetMinion().map(View::id))
                .orElse(null);
        if (pendingId == null || !game.hasView(pendingId)) {
            return Optional.empty();
        }
        View target = game.getView(pendingId);
        if (!target.isInPlay()
                || !isVampire().test(game, target)
                || playingPlayerId.equals(target.controllerId())) {
            return Optional.empty();
        }
        return Optional.of(target);
    }

    private static boolean isOpposingCamarillaVampire(Game game, CombatView combat, UUID subjectId) {
        UUID oppId = combat.opposingMinionId(subjectId);
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View opp = game.getView(oppId);
        return opp.isInPlay()
                && !opp.isAnyContested()
                && isVampire().test(game, opp)
                && hasSect(Sect.CAMARILLA).test(game, opp);
    }

    private static List<UUID> eligibleRedlineRushTargets(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> isReady().test(game, v))
                .filter(v -> isVampire().test(game, v) && hasSect(Sect.CAMARILLA).test(game, v))
                .filter(v -> !v.id().equals(actor.id()) && !actor.controllerId().equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static boolean isReactionCard(View cardView) {
        return cardView != null
                && cardView.optionalCard()
                .map(c -> MasterCardHelpers.hasCardType(c, "Reaction"))
                .orElse(false);
    }

    private static List<UUID> ashHeapReactionCardIds(PlayerView player) {
        if (player == null || player.isOusted()) {
            return List.of();
        }
        return player.ashHeap().stream()
                .filter(MasterShard5StubHelpersQtoR::isReactionCard)
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleRemoverTargets(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        UUID actorCtrlId = actor.controllerId();
        return game.views()
                .filter(v -> v.type() == EntityType.MINION || v.type() == EntityType.CARD)
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return r == Region.READY || r == Region.TORPOR || r == Region.IN_PLAY;
                })
                .filter(v -> !v.id().equals(actor.id()))
                .filter(v -> !actorCtrlId.equals(v.controllerId()))
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .map(View::id)
                .toList();
    }

    private static boolean wasPlayedOncePerGameByPlayer(Game game, PlayerView player, String cardId) {
        if (player == null || cardId == null) {
            return false;
        }
        String played = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (MasterCardHelpers.containsToken(played, "m:" + cardId)) {
            return true;
        }
        String canceled = player.optionalString(Attributes.CANCELED_PLAYED_CARDS).orElse("");
        if (canceled.isBlank()) {
            return false;
        }
        for (String raw : canceled.split(",")) {
            String token = raw.trim();
            if (token.isBlank()) {
                continue;
            }
            if (cardId.equals(token)) {
                return true;
            }
            if (game != null) {
                try {
                    UUID cid = UUID.fromString(token);
                    if (game.hasView(cid) && cardId.equals(
                            game.getView(cid).optionalString(Attributes.CARD_ID).orElse(null))) {
                        return true;
                    }
                } catch (IllegalArgumentException ignored) {
                    // ignore non-UUID tokens
                }
            }
        }
        return false;
    }

    private static void markPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String token = "m:" + cardId;
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!MasterCardHelpers.containsToken(encoded, token)) {
            player.set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

    private static List<UUID> eligibleRetributionTargets(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        List<UUID> recorded = MasterCardHelpers.parseUuidList(
                player.optionalString(Attributes.RECENT_BLEED_GT1_MINIONS).orElse(""));
        return recorded.stream()
                .distinct()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleRogueTargets(Game game, PlayerView player) {
        if (game == null || player == null) {
            return List.of();
        }
        List<UUID> recorded = MasterCardHelpers.parseUuidList(
                player.optionalString(Attributes.RECENT_DIABLERIE_VAMPIRES).orElse(""));
        return recorded.stream()
                .distinct()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleRoseFoundationImbued(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> controllerId.equals(v.controllerId()))
                .filter(v -> isReady().test(game, v)
                        && !v.isAnyContested()
                        && isImbued().test(game, v)
                        && StandardGameActions.convictionCount(v) >= 1)
                .map(View::id)
                .toList();
    }

    private static boolean hasReferendumPollingImpulse(Game game, UUID playerId) {
        return game != null
                && playerId != null
                && game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING
                        && ref.impulsePlayerId().map(playerId::equals).orElse(false))
                .isPresent();
    }

    private static void syncRuinsOfCharizelInfernalCounters(Game game, View ruins) {
        if (game == null
                || ruins == null
                || game.view().phase() != Phase.UNLOCK
                || !ruins.controllerId().equals(game.view().activePlayerId())) {
            return;
        }
        UUID ctrlId = ruins.controllerId();
        String existing = ruins.optionalString(RUINS_COUNTED_INFERNAL).orElse("");
        List<UUID> alreadyCounted = new ArrayList<>(MasterCardHelpers.parseUuidList(existing));
        int added = 0;
        for (View minion : game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> ctrlId.equals(v.controllerId()))
                .filter(v -> isReady().test(game, v) && isMinion().test(game, v))
                .filter(v -> v.isUsedThisTurn(StandardGameActions.INFERNAL_UNLOCK))
                .toList()) {
            if (!alreadyCounted.contains(minion.id())) {
                alreadyCounted.add(minion.id());
                added++;
            }
        }
        if (added > 0) {
            String updatedCsv = alreadyCounted.stream()
                    .map(UUID::toString)
                    .reduce((a, b) -> a + "," + b)
                    .orElse("");
            ruins.set(RUINS_COUNTED_INFERNAL, updatedCsv);
            ruins.set(Attributes.COUNTERS, ruins.optionalInteger(Attributes.COUNTERS, 0) + added);
        }
    }
}
