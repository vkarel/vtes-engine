package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.notUsedThisTurn;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;

/**
 * Standalone L-range Master card implementations and audit remediations for
 * {@link MasterCardsItoO} ({@code 101070 The Labyrinth} through {@code 101133 Lupine Assault}).
 * <p>
 * Covers all 20 L-range Master cards (#27–#46 in the Master Shard 4 audit):
 * {@code 101070}, {@code 101074}, {@code 101076}, {@code 101078}, {@code 101084}, {@code 101086},
 * {@code 101091}, {@code 101095}, {@code 101097}, {@code 101100}, {@code 101102}, {@code 101103},
 * {@code 101104}, {@code 101108}, {@code 101110}, {@code 101112}, {@code 101120}, {@code 101121},
 * {@code 101127}, and {@code 101133}.
 */
public final class MasterShard4StubHelpersL {

    private static final String CLAN_HARBINGER = "Harbinger of Skulls";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String LAST_STAND_PENDING_END = "PENDING_TURN_END";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String UNIT_BLOOD = "blood";
    private static final String UNIT_POOL = "pool";

    private MasterShard4StubHelpersL() {
    }

    /**
     * Builds {@code The Labyrinth} ({@code 101070}): Nosferatu, unique location, cost 1 pool;
     * lock to give a Nosferatu you control {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theLabyrinth(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Labyrinth")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_NOSFERATU)
                .poolCost(1)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("The Labyrinth: +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from The Labyrinth"))
                        .inPlayProvidedAbility()
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && Objects.equals(provider.controllerId(), subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isUnlockedActivePermanent(game, p))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Last Stand} ({@code 101074}): unique master, cost 6 pool; when any other
     * Methuselah is ousted, the current turn ends (after the current action is concluded, if any,
     * per {@code [LSJ 20090731]}), this card is burned, and the predator of the ousted Methuselah
     * takes the next turn ({@link Attributes#LAST_STAND_NEXT_PLAYER}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lastStand(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Last Stand")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(6)
                .gameAction(StandardGameActions.locationPlay(6, null))
                .trigger(TriggerDefinitionBuilder.create(id + ":on_player_ousted")
                        .name("Last Stand: End Turn on Other Methuselah Oust")
                        .type(TriggerType.PLAYER_OUSTED)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> handleLastStandPlayerOusted(game, card, context))))
                .trigger(TriggerDefinitionBuilder.create(id + ":on_state_check")
                        .name("Last Stand: Conclude Turn After Active Action")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .filter(card -> LAST_STAND_PENDING_END.equals(
                                        card.optionalString(Attributes.OPTION).orElse("")))
                                .ifPresent(card -> tryConcludeLastStandTurn(game, card))));
    }

    /**
     * Builds {@code Lazarene Inquisitor} ({@code 101076}): Harbinger of Skulls, unique master with
     * burn option; attach to a ready Harbinger of Skulls you control; attached Harbinger can burn
     * up to 2 blood from a ready vampire as a {@code +1} stealth directed action (requiring
     * Harbinger of Skulls per {@code [LSJ 20080604]}); any Sabbat vampire can burn this card as a
     * directed action (broadcast via {@code GLOBAL_ATTACHED_PROVIDED_ACTIONS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lazareneInquisitor(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && vampireOfClan(Clan.HARBINGER_OF_SKULLS).test(game, v);
        BiPredicate<Game, View> validReadyVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v);
        return CardBuilder.create(id)
                .name("Lazarene Inquisitor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_HARBINGER)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.HARBINGER_OF_SKULLS),
                                (game, s) -> s instanceof PlayerView p
                                        && game.views().anyMatch(v -> p.id().equals(v.controllerId())
                                        && validHost.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Harbinger of Skulls you control to receive Lazarene Inquisitor")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> av.controllerId().equals(host.controllerId())
                                        && validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inquire")
                        .name("Lazarene Inquisitor: Burn Up to 2 Blood from Ready Vampire")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiredClans(CLAN_HARBINGER)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findViewSafe(game, tid))
                                        .filter(target -> validReadyVampire.test(game, target))
                                        .ifPresent(target -> {
                                            int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                            int requested = action.optionalInteger(Attributes.AMOUNT, 2);
                                            int burn = Math.min(cur, Math.min(2, Math.max(0, requested)));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(target, burn);
                                            }
                                        })))
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && Objects.equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null), subject.id())
                                && game.views().anyMatch(v -> validReadyVampire.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire to burn up to 2 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validReadyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to burn from the target vampire (0 to 2)")
                                .min(av -> 0)
                                .max(av -> 2)
                                .unit(UNIT_BLOOD)
                                .build()))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Lazarene Inquisitor",
                        vampireOfSect(Sect.SABBAT),
                        0,
                        false,
                        false,
                        null,
                        Sect.SABBAT));
    }

    /**
     * Builds {@code Leadership Vacuum} ({@code 101078}): unique out-of-turn master playable on your
     * own turn; only usable when a ready titled vampire controlled by another Methuselah is burned
     * or sent to torpor; enters play with {@code X} counters where {@code X} is that vampire's
     * unconditional vote count ({@code [ANK 20211009]}, {@code [LSJ 20041025]}), decoupled from
     * counter count via {@link Attributes#LEADERSHIP_VACUUM_FIXED_X} ({@code [ANK 20221024]});
     * burns {@code X} pool during each of that Methuselah's unlock phases, or burns this card if
     * they control a ready titled or capacity 8+ vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leadershipVacuum(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Leadership Vacuum")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .unique()
                .usesCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && findLeadershipVacuumTarget(game, player, null).isPresent()))
                        .evaluate(MasterShard4StubHelpersL::resolveLeadershipVacuumPlay))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_drain")
                        .name("Leadership Vacuum: Burn X Pool or Burn Card During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> resolveLeadershipVacuumUnlock(game, card, context))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_self")
                        .name("Leadership Vacuum: Burn (Controls Ready Titled or Capacity 8+ Vampire)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject instanceof PlayerView active
                                && provider.optionalId(Attributes.TARGET_PLAYER).map(active.id()::equals).orElse(false)
                                && controlsReadyTitledOrCap8Vampire(game, active.id()))
                        .evaluate((game, av) -> av.provider()
                                .filter(card -> isActivePermanent(game, card))
                                .filter(card -> card.optionalId(Attributes.TARGET_PLAYER)
                                        .map(av.controllerId()::equals).orElse(false))
                                .filter(card -> controlsReadyTitledOrCap8Vampire(game, av.controllerId()))
                                .ifPresent(card -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Left for Dead} ({@code 101084}): out-of-turn master; only usable when an ally
     * would be burned in combat; ends combat ({@link CombatView#endCombatViaEndOfRound()}), saves
     * the ally with at least 1 life, locks it, attaches this card with
     * {@link Attributes#SKIP_NORMAL_UNLOCK}, burns the ally if it enters combat, and burns this
     * card during its controller's next unlock phase ({@code [LSJ 20020509]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leftForDead(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Left for Dead")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.SKIP_NORMAL_UNLOCK,
                        "Ally does not unlock as normal (Left for Dead)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && findLeftForDeadTargetAlly(game, player, null).isPresent()))
                        .evaluate(MasterShard4StubHelpersL::resolveLeftForDeadPlay))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_combat")
                        .name("Left for Dead: Burn Ally Entering Combat")
                        .onCombatStart()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> handleLeftForDeadCombatStart(game, card))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_unlock")
                        .name("Left for Dead: Burn During Next Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> handleLeftForDeadUnlock(game, card, context))));
    }

    /**
     * Builds {@code Legacy of Caine} ({@code 101086}): attach to another Methuselah's vampire with
     * capacity above 6; prohibits normal hunting via {@link ActionModifier} (preserving other
     * non-standard hunt actions per {@code [LSJ 20090606]}); provides a once-per-turn directed hunt
     * action stealing {@link ActionView#huntAmount()} blood ({@code [RTR 20180511]}) from another
     * ready vampire ({@code [LSJ 19970224]}), firing hunt triggers ({@code [LSJ 20050720-2]}) and
     * mandatory at 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legacyOfCaine(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String stealActionId = id + ":steal_blood";
        return CardBuilder.create(id)
                .name("Legacy of Caine")
                .type(MasterCardHelpers.MASTER_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (!StandardGameActions.HUNT.equals(actionDefId)
                                || !isActivePermanent(game, source)
                                || actingMinion == null) {
                            return Optional.empty();
                        }
                        if (source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return Optional.of("Cannot hunt as normal (Legacy of Caine)");
                        }
                        return Optional.empty();
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !otherPlayersCapAbove6Vampires(
                                game, MasterCardHelpers.playerIdOf(subject)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity above 6 controlled by another Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> otherPlayersCapAbove6Vampires(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(target -> isOtherPlayerCapAbove6Vampire(game, av.controllerId(), target))
                                .ifPresentOrElse(
                                        target -> StandardGameActions.putPlayedMasterInPlay(game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(stealActionId)
                        .name("Legacy of Caine: Hunt by Stealing Blood from Another Vampire")
                        .action(ActionDefinition.builder(stealActionId)
                                .hunt()
                                .directed(true)
                                .resolveAction((game, action) -> resolveLegacyOfCaineHunt(game, action, stealActionId))
                                .onBlocked((game, action, blocker) -> action.actingMinion()
                                        .markUsedThisTurn(stealActionId)))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                isReadyAndUnlocked(),
                                notUsedThisTurn(stealActionId)))
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && !otherReadyVampires(game, subject.id()).isEmpty())
                        .mandatory((game, actor) -> actor != null && actor.optionalInteger(Attributes.BLOOD, 0) <= 0)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready vampire to steal blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subjectId()
                                        .map(selfId -> otherReadyVampires(av.game(), selfId))
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Legendary Vampire} ({@code 101091}): unique, cost 2 pool; attach to a vampire
     * with capacity 7 or more who entered your ready region during your last influence phase
     * ({@link Attributes#INFLUENCE_READY_TURN} / {@link Attributes#INFLUENCE_READY_PLAYER},
     * rejecting merges per {@code [LSJ 20030519-2]}); grants {@code +2} bleed and {@code +2} votes;
     * any vampire can call a referendum to burn this card as a {@code +1} stealth political action
     * (broadcast via {@code GLOBAL_ATTACHED_PROVIDED_ACTIONS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legendaryVampire(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnId = id + ":burn";
        return CardBuilder.create(id)
                .name("Legendary Vampire")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(2)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.BLEED_AMOUNT, 2, "Legendary Vampire (+2 bleed)"))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.VOTES, 2, "Legendary Vampire (+2 votes)"))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnId + ":ref", 0))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable((game, s) -> s instanceof PlayerView p
                                && !legendaryVampireCandidates(game, p.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity 7 or more who entered your ready region during your last influence phase")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> legendaryVampireCandidates(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(v -> isLegendaryVampireCandidate(game, av.controllerId(), v))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(MasterCardHelpers.referendumBurnMasterAction(
                                burnId, "Call Referendum to Burn Legendary Vampire", isVampire(), false)
                        .usable((game, provider, subject) -> isActivePermanent(game, provider)
                                && subject != null && !subject.isAnyContested()));
    }

    /**
     * Builds {@code Lesser Boon} ({@code 101095}): out-of-turn boon; only usable when a minion you
     * control would successfully block; the action resolves as if unblocked instead
     * ({@code [RTR 20080808]}); attaches to the acting minion, forbidding it from blocking your
     * minions; burns if you block this minion again or when its controller has fewer than 6 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lesserBoon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Lesser Boon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .boon()
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (!isActivePermanent(game, source) || actor == null || candidateBlocker == null) {
                            return false;
                        }
                        if (!source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)) {
                            return false;
                        }
                        UUID creditorId = source.optionalId(Attributes.BOON_CREDITOR)
                                .orElse(source.controllerId());
                        return creditorId != null && creditorId.equals(actor.controllerId());
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && isLesserBoonPlayableBy(game, player)))
                        .evaluate(MasterShard4StubHelpersL::resolveLesserBoonPlay))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_reblock")
                        .name("Lesser Boon: Burn When Controller Blocks Host Again")
                        .onBlockSucceeded()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> handleLesserBoonBlockSucceeded(game, card, context))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_low_pool")
                        .name("Lesser Boon: Burn When Host Controller Has Less Than 6 Pool")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActivePermanent(game, card))
                                .ifPresent(card -> handleLesserBoonLowPoolCheck(game, card))));
    }

    /**
     * Builds {@code Letter from Vienna} ({@code 101097}): lock all ready Tremere.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder letterFromVienna(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Letter from Vienna")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            game.views()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isReady().test(game, v)
                                            && vampireOfClan(Clan.TREMERE).test(game, v))
                                    .toList()
                                    .forEach(v -> {
                                        v.set(Attributes.LOCKED, true);
                                        game.view().currentAction().ifPresent(a -> a.failCurrentBlockIfLocked(v.id()));
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Libertas} ({@code 101100}): requires an Anarch, cost 1 pool; attach to any
     * uncontested Anarch vampire (ready or in torpor); allies cannot block this Anarch; cards
     * requiring Dominate or Presence cost other minions {@code +1} blood while this Anarch is
     * acting, attempting to block, or in combat (handled via {@code CardCostCalculator}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder libertas(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validAnarch = (game, v) -> {
            if (v == null || !v.isInPlay() || v.isAnyContested()) {
                return false;
            }
            Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (region == Region.READY || region == Region.TORPOR)
                    && vampireOfSect(Sect.ANARCH).test(game, v);
        };
        return CardBuilder.create(id)
                .name("Libertas")
                .type(MasterCardHelpers.MASTER_TYPE)
                .sect(Sect.ANARCH)
                .poolCost(1)
                .actionModifier(LibraryActionModifiers.libertasAlliesCannotBlockAnarch())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyVampireOfSect(Sect.ANARCH),
                                (game, s) -> game.views().anyMatch(v -> validAnarch.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Anarch vampire to receive Libertas")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validAnarch.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> validAnarch.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code Library Hunting Ground} ({@code 101102}): Tzimisce, unique location, hunting
     * ground, cost 2 pool; during your unlock phase a ready vampire you control can gain 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder libraryHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Library Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TZIMISCE)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_TZIMISCE, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Life Boon} ({@code 101103}): out-of-turn boon; give enough pool to a Methuselah
     * with no pool to raise them to at least 1 pool ({@code [RTR 19970630]},
     * {@code [ANK 20230817-2]}) and put this card in play; during each of their unlock phases you
     * can steal 1 pool from them; VP interception and fractional {@code 0.5 VP} handling are wired
     * in {@link net.vekn.vtes.views.GameView#oustPlayer}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lifeBoon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String stealActionId = id + ":steal_pool";
        return CardBuilder.create(id)
                .name("Life Boon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .boon()
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView creditor
                                        && !eligibleLifeBoonDebtors(game, creditor).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah with no pool to save with Life Boon")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> eligibleLifeBoonDebtors(
                                        av.game(), av.game().view().player(av.controllerId())))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much pool to give to keep the Methuselah in the game")
                                .min(MasterShard4StubHelpersL::minLifeBoonPoolFor)
                                .max(av -> av.game().view().player(av.controllerId()).pool())
                                .unit(UNIT_POOL)
                                .build())
                        .evaluate(MasterShard4StubHelpersL::resolveLifeBoonPlay))
                .providedGameAction(GameActionDefinitionBuilder.create(stealActionId)
                        .name("Life Boon: Steal 1 Pool from Debtor")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isLifeBoonStealUsable(game, provider, subject, stealActionId))
                        .evaluate((game, av) -> av.provider().ifPresent(boon -> {
                            PlayerView creditor = game.view().player(av.controllerId());
                            if (!isLifeBoonStealUsable(game, boon, creditor, stealActionId)) {
                                return;
                            }
                            PlayerView debtor = game.view().player(boon.mandatoryId(Attributes.BOON_DEBTOR));
                            boon.markUsedThisTurn(stealActionId);
                            StandardGameActions.payPool(game, debtor, 1);
                            MasterCardHelpers.gainPool(creditor, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Life in the City} ({@code 101104}): trifle; add 1 blood to a ready vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lifeInTheCity(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Life in the City")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(StandardGameActions.lifeInTheCityMaster());
    }

    /**
     * Builds {@code Lilith's Blessing} ({@code 101108}): banned master, cost 1 pool; put in play;
     * as a master phase action, lock to optionally search your library for a Master: Discipline
     * card ({@code [ANK 20210304]}) and choose a ready non-Bahari vampire you control with 0 blood
     * to gain that Discipline card (if any), 3 blood, and become Bahari ({@link Attributes#BAHARI}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lilithsBlessing(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Lilith's Blessing")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .banned()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bless")
                        .name("Lilith's Blessing: Lock to Grant Discipline, 3 Blood, and Bahari")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanent(game, provider)
                                && subject instanceof PlayerView ctrl
                                && Objects.equals(provider.controllerId(), ctrl.id())
                                && ctrl.masterActions() >= 1
                                && !lilithsBlessingVampireCandidates(game, ctrl.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready non-Bahari vampire you control with no blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> lilithsBlessingVampireCandidates(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Discipline card from your library (or none to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.libraryMatching(
                                        av.game(), av.controllerId(), Card::isDisciplineMaster))
                                .build())
                        .evaluate(MasterShard4StubHelpersL::resolveLilithsBlessingUse));
    }

    /**
     * Builds {@code The Line} ({@code 101110}): unique location; lock to reduce the blood cost of
     * an action card a vampire you control plays by 1 blood (not locked if canceled as played per
     * {@code [ANK 20230620]}); vampires can steal this location as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theLine(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Line")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .alternateCostSource(StandardGameActions.theLineAlternateCostSource())
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.theLinePayBlood())
                .providedGameAction(StandardGameActions.stealLocationAction(
                        StandardGameActions.THE_LINE_STEAL,
                        "Steal The Line",
                        isVampire(),
                        null));
    }

    /**
     * Builds {@code Liquidation} ({@code 101112}): do not replace until your discard phase; burn 7
     * cards from the top of your library to gain 3 pool (requires at least 7 cards in library at
     * announcement and resolution per {@code [LSJ 20070901]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder liquidation(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Liquidation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .delayedReplacementUntil(Phase.DISCARD)
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && p.library().size() >= 7)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<CardView> lib = List.copyOf(ctrl.library());
                            if (lib.size() >= 7) {
                                for (int i = 0; i < 7; i++) {
                                    lib.get(i).moveTo(Region.ASH_HEAP);
                                }
                                ctrl.reconcile();
                                MasterCardHelpers.gainPool(ctrl, 3);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code London Evening Star, Tabloid Newspaper} ({@code 101120}): unique location, cost
     * 3 pool; controller may lock on their own impulse during {@link ActionState#BLOCK_ATTEMPT}
     * ({@code [ANK 20200607]}) to give any blocking minion {@code +1} intercept for the current
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder londonEveningStar(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("London Evening Star, Tabloid Newspaper")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("London Evening Star: Lock for +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> game != null
                                        && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT
                                                && a.stealth() > a.intercept()
                                                && a.impulsePlayerId().map(subject.id()::equals).orElse(false)
                                                && a.blockingMinion().isPresent())
                                        .isPresent()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanent(game, provider)
                                && subject instanceof PlayerView owner
                                && Objects.equals(provider.controllerId(), owner.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!(av.controller() instanceof PlayerView owner)
                                    || !isUnlockedActivePermanent(game, provider)
                                    || !Objects.equals(provider.controllerId(), owner.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinion().isEmpty()) {
                                return;
                            }
                            provider.set(Attributes.LOCKED, true);
                            action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        })));
    }

    /**
     * Builds {@code Loner} ({@code 101121}): master archetype; delegates to
     * {@link StandardGameActions#archetypeMaster(boolean, boolean, boolean)}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder loner(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Loner")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, false));
    }

    /**
     * Builds {@code The Louvre, Paris} ({@code 101127}): Toreador, unique location; lock at any
     * time ({@code [ANK 20210608]}) to lock a Toreador (or any minion if you control the Prince of
     * Paris, checking both {@link Card#CITY} and {@link Attributes#CITY}); locking a blocking
     * minion fails its block unless woken ({@code [LSJ 20010702]}, {@code [RTR 19941006]}); minions
     * can steal this location as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theLouvreParis(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Louvre, Paris")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TOREADOR)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.TOREADOR)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("The Louvre, Paris: Lock Toreador (or Minion with Prince of Paris)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> {
                            if (!isUnlockedActivePermanent(game, provider)
                                    || !(subject instanceof PlayerView ctrl)
                                    || !Objects.equals(provider.controllerId(), ctrl.id())) {
                                return false;
                            }
                            boolean hasParis = controlsPrinceOfParis(game, ctrl);
                            return !louvreTargets(game, hasParis).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Toreador (or any ready unlocked minion if you control the Prince of Paris) to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    return louvreTargets(av.game(), controlsPrinceOfParis(av.game(), ctrl));
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanent(game, loc)
                                    || !Objects.equals(loc.controllerId(), ctrl.id())) {
                                return;
                            }
                            boolean hasParis = controlsPrinceOfParis(game, ctrl);
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(target -> isLouvreTarget(game, target, hasParis))
                                    .ifPresent(target -> {
                                        loc.set(Attributes.LOCKED, true);
                                        target.set(Attributes.LOCKED, true);
                                        game.view().currentAction()
                                                .ifPresent(action -> action.failCurrentBlockIfLocked(target.id()));
                                    });
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Louvre, Paris", isMinion(), null));
    }

    /**
     * Builds {@code Lupine Assault} ({@code 101133}): cost 1 pool, once per game
     * ({@code [ANK 20190104]}), do not replace until your influence phase; each Methuselah
     * (starting with you, clockwise) discards 5 cards of their choice and then draws back up to
     * their hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lupineAssault(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String discardPromptId = id + ":discard";
        return CardBuilder.create(id)
                .name("Lupine Assault")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .delayedReplacementUntil(Phase.INFLUENCE)
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, s) -> !wasPlayedOncePerGame(game, id))
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            UUID starterId = av.controllerId();
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<UUID> order = clockwiseActivePlayerIds(game, starterId);
                            openNextLupineAssaultDiscard(game, order, discardPromptId);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(discardPromptId)
                        .name("Lupine Assault: Discard 5 Cards and Draw to Hand Size")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 5 cards from your hand to discard for Lupine Assault")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .minSelections(av -> Math.min(5, av.game().view().player(av.controllerId()).hand().size()))
                                .maxSelections(av -> Math.min(5, av.game().view().player(av.controllerId()).hand().size()))
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveLupineAssaultDiscardStep(game, av, discardPromptId)));
    }

    // -------------------------------------------------------------------------
    // Shared Predicate & Lookup Helpers
    // -------------------------------------------------------------------------

    private static boolean isActivePermanent(Game game, View permanent) {
        return permanent != null
                && permanent.isInPlay()
                && !permanent.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, permanent);
    }

    private static boolean isUnlockedActivePermanent(Game game, View permanent) {
        return isActivePermanent(game, permanent)
                && !permanent.optionalBoolean(Attributes.LOCKED, false);
    }

    private static Optional<View> findViewSafe(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static Optional<UUID> parseUuidSafe(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(raw.trim()));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    private static boolean wasPlayedOncePerGame(Game game, String cardId) {
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return !raw.isBlank() && Arrays.asList(raw.split(",")).contains(cardId);
    }

    private static void markPlayedOncePerGame(Game game, String cardId) {
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!Arrays.asList(existing.split(",")).contains(cardId)) {
            game.view().set(
                    Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
    }

    // -------------------------------------------------------------------------
    // Last Stand (101074) Helpers
    // -------------------------------------------------------------------------

    private static void handleLastStandPlayerOusted(Game game, View card, TriggerContext context) {
        if (game.view().currentWindow() == GameWindow.GAME_OVER) {
            return;
        }
        UUID oustedId = context.subjectId();
        if (oustedId != null && oustedId.equals(card.controllerId())) {
            return;
        }
        if (game.view().currentAction().isEmpty()
                && game.view().currentCombat().isEmpty()
                && game.view().currentReferendum().isEmpty()) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
            game.view().nextTurn();
        } else {
            card.set(Attributes.OPTION, LAST_STAND_PENDING_END);
        }
    }

    private static void tryConcludeLastStandTurn(Game game, View card) {
        if (game.view().currentWindow() == GameWindow.GAME_OVER) {
            card.set(Attributes.OPTION, (String) null);
            return;
        }
        if (game.view().currentAction().isEmpty()
                && game.view().currentCombat().isEmpty()
                && game.view().currentReferendum().isEmpty()) {
            card.set(Attributes.OPTION, (String) null);
            StandardGameActions.burnPermanentToAshHeap(game, card);
            game.view().nextTurn();
        }
    }

    // -------------------------------------------------------------------------
    // Leadership Vacuum (101078) Helpers
    // -------------------------------------------------------------------------

    private static Optional<View> findLeadershipVacuumTarget(Game game, PlayerView player, UUID explicitId) {
        if (game == null || player == null || player.isOusted()) {
            return Optional.empty();
        }
        if (explicitId != null) {
            return findViewSafe(game, explicitId)
                    .filter(v -> isEligibleLeadershipVacuumVampire(game, player.id(), v));
        }
        Optional<View> pending = game.view().optionalId(Attributes.LEADERSHIP_VACUUM_TARGET)
                .flatMap(tid -> findViewSafe(game, tid))
                .filter(v -> isEligibleLeadershipVacuumVampire(game, player.id(), v));
        if (pending.isPresent()) {
            return pending;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat != null) {
            Optional<View> burned = combat.optionalId(Attributes.BURNED_MINION_ID)
                    .flatMap(tid -> findViewSafe(game, tid))
                    .filter(v -> isEligibleLeadershipVacuumVampire(game, player.id(), v));
            if (burned.isPresent()) {
                return burned;
            }
            for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
                if (combat.isBeingBurned(combatantId) || combat.isGoingToTorpor(combatantId)) {
                    Optional<View> candidate = findViewSafe(game, combatantId)
                            .filter(v -> isEligibleLeadershipVacuumVampire(game, player.id(), v));
                    if (candidate.isPresent()) {
                        return candidate;
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isEligibleLeadershipVacuumVampire(Game game, UUID playerId, View vampire) {
        if (vampire == null || !isVampire().test(game, vampire)) {
            return false;
        }
        UUID targetOwnerId = resolveAffectedMethuselahId(vampire);
        if (targetOwnerId == null || targetOwnerId.equals(playerId)) {
            return false;
        }
        if (!game.hasView(targetOwnerId) || game.view().player(targetOwnerId).isOusted()) {
            return false;
        }
        if (vampire.id().equals(game.view().optionalId(Attributes.LEADERSHIP_VACUUM_TARGET).orElse(null))
                && game.view().optionalInteger(Attributes.LEADERSHIP_VACUUM_VOTES).isPresent()) {
            return true;
        }
        return isTitled().test(game, vampire)
                || vampire.enumValue(Attributes.TITLE, Title.class, null).value() != null;
    }

    private static UUID resolveAffectedMethuselahId(View vampire) {
        return vampire.optionalId(Attributes.CONTROLLER)
                .or(() -> vampire.optionalId(Attributes.OWNER))
                .orElse(null);
    }

    /**
     * Snapshots a ready titled vampire's identity and unconditional vote count onto
     * {@link GameView} when that vampire is burned or sent to torpor so {@code Leadership Vacuum}
     * ({@code 101078}) can be played both in and outside combat ({@code [ANK 20211009]},
     * {@code [LSJ 20041025]}).
     *
     * @param game    active game
     * @param vampire ready vampire leaving ready for torpor, ash heap, or removed
     */
    public static void recordLeadershipVacuumOpportunity(Game game, View vampire) {
        if (game == null || vampire == null || !isVampire().test(game, vampire)) {
            return;
        }
        boolean titled = isTitled().test(game, vampire)
                || vampire.enumValue(Attributes.TITLE, Title.class, null).value() != null;
        if (!titled) {
            return;
        }
        int votes = computeUnconditionalVotes(game, vampire);
        game.view().set(Attributes.LEADERSHIP_VACUUM_TARGET, vampire.id());
        game.view().set(Attributes.LEADERSHIP_VACUUM_VOTES, votes);
    }

    private static int computeUnconditionalVotes(Game game, View vampire) {
        if (vampire == null || !isVampire().test(game, vampire)) {
            return 0;
        }
        int titleVotes = 0;
        if (!vampire.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && !CardRequirements.hasTwoNoConfidence(vampire)) {
            Title title = vampire.enumValue(Attributes.TITLE, Title.class, null).value();
            if (title != null) {
                titleVotes = title.votes();
            }
        }
        int bonusVotes = vampire.integerValue(Attributes.VOTES, 0).value();
        return Math.max(0, titleVotes + bonusVotes);
    }

    private static void resolveLeadershipVacuumPlay(Game game, GameActionView av) {
        PlayerView controller = game.view().player(av.controllerId());
        UUID explicitId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
        View target = findLeadershipVacuumTarget(game, controller, explicitId).orElse(null);
        if (target == null) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        UUID affectedId = resolveAffectedMethuselahId(target);
        if (affectedId == null || !game.hasView(affectedId) || game.view().player(affectedId).isOusted()) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        int votes;
        if (target.id().equals(game.view().optionalId(Attributes.LEADERSHIP_VACUUM_TARGET).orElse(null))
                && game.view().optionalInteger(Attributes.LEADERSHIP_VACUUM_VOTES).isPresent()) {
            votes = Math.max(0, game.view().optionalInteger(Attributes.LEADERSHIP_VACUUM_VOTES, 0));
        } else {
            votes = computeUnconditionalVotes(game, target);
        }
        game.view().set(Attributes.LEADERSHIP_VACUUM_TARGET, (UUID) null);
        game.view().set(Attributes.LEADERSHIP_VACUUM_VOTES, (String) null);
        StandardGameActions.putPlayedMasterInPlay(game, av, controller);
        av.provider().or(av::subject).ifPresent(card -> {
            card.set(Attributes.TARGET_PLAYER, affectedId);
            card.set(Attributes.LEADERSHIP_VACUUM_FIXED_X, votes);
            if (votes > 0) {
                card.set(Attributes.COUNTERS, votes);
            } else {
                card.set(Attributes.COUNTERS, (String) null);
            }
        });
        game.reconcile();
    }

    private static void resolveLeadershipVacuumUnlock(Game game, View card, TriggerContext context) {
        UUID affectedId = card.optionalId(Attributes.TARGET_PLAYER).orElse(null);
        if (affectedId == null || !affectedId.equals(context.subjectId()) || !game.hasView(affectedId)) {
            return;
        }
        PlayerView affected = game.view().player(affectedId);
        if (affected.isOusted()) {
            return;
        }
        if (controlsReadyTitledOrCap8Vampire(game, affectedId)) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
            game.reconcile();
            return;
        }
        int x = card.optionalInteger(Attributes.LEADERSHIP_VACUUM_FIXED_X, 0);
        if (x > 0) {
            StandardGameActions.payPool(game, affected, x);
            GameEventHandler.enqueueCheckGameState(game);
        }
    }

    private static boolean controlsReadyTitledOrCap8Vampire(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && (hasMinCapacity(8).test(game, v) || isTitled().test(game, v)));
    }

    // -------------------------------------------------------------------------
    // Left for Dead (101084) Helpers
    // -------------------------------------------------------------------------

    private static Optional<View> findLeftForDeadTargetAlly(Game game, PlayerView player, UUID explicitId) {
        if (game == null || player == null || player.isOusted()) {
            return Optional.empty();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return Optional.empty();
        }
        if (explicitId != null) {
            return findViewSafe(game, explicitId)
                    .filter(ally -> isEligibleLeftForDeadAlly(game, combat, player.id(), ally));
        }
        Optional<View> pending = game.view().optionalId(Attributes.LEFT_FOR_DEAD_COMBAT_BURN_PENDING)
                .flatMap(tid -> findViewSafe(game, tid))
                .filter(ally -> isEligibleLeftForDeadAlly(game, combat, player.id(), ally));
        if (pending.isPresent()) {
            return pending;
        }
        for (UUID combatantId : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            Optional<View> candidate = findViewSafe(game, combatantId)
                    .filter(ally -> isEligibleLeftForDeadAlly(game, combat, player.id(), ally));
            if (candidate.isPresent()) {
                return candidate;
            }
        }
        return Optional.empty();
    }

    private static boolean isEligibleLeftForDeadAlly(Game game, CombatView combat, UUID playerId, View ally) {
        if (ally == null || !ally.isInPlay() || ally.isAnyContested()
                || !isAlly().test(game, ally)
                || !playerId.equals(ally.optionalId(Attributes.CONTROLLER).orElse(null))
                || !combat.isCombatant(ally.id())) {
            return false;
        }
        return ally.id().equals(game.view().optionalId(Attributes.LEFT_FOR_DEAD_COMBAT_BURN_PENDING).orElse(null))
                || combat.isBeingBurned(ally.id())
                || ally.optionalInteger(Attributes.LIFE, 0) <= 0;
    }

    private static void resolveLeftForDeadPlay(Game game, GameActionView av) {
        PlayerView controller = game.view().player(av.controllerId());
        CombatView combat = game.view().currentCombat().orElse(null);
        UUID explicitId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
        View ally = combat != null ? findLeftForDeadTargetAlly(game, controller, explicitId).orElse(null) : null;
        if (combat == null || ally == null) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        combat.removePendingRegionChange(ally.id());
        if (ally.id().equals(game.view().optionalId(Attributes.LEFT_FOR_DEAD_COMBAT_BURN_PENDING).orElse(null))) {
            game.view().set(Attributes.LEFT_FOR_DEAD_COMBAT_BURN_PENDING, (UUID) null);
        }
        if (ally.optionalInteger(Attributes.LIFE, 0) <= 0) {
            ally.set(Attributes.LIFE, 1);
        }
        ally.set(Attributes.LOCKED, true);
        StandardGameActions.putPlayedMasterInPlay(game, av, ally);
        combat.endCombatViaEndOfRound();
        game.reconcile();
    }

    private static void handleLeftForDeadCombatStart(Game game, View card) {
        UUID hostId = card.attachedToId().orElse(null);
        if (hostId == null) {
            return;
        }
        boolean inCombat = game.view().currentCombat()
                .filter(c -> c.isCombatant(hostId))
                .isPresent();
        if (inCombat) {
            findViewSafe(game, hostId)
                    .filter(View::isInPlay)
                    .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, host));
        }
    }

    private static void handleLeftForDeadUnlock(Game game, View card, TriggerContext context) {
        UUID hostId = card.attachedToId().orElse(null);
        if (hostId == null || context.subjectId() == null) {
            return;
        }
        findViewSafe(game, hostId)
                .filter(host -> context.subjectId().equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, card));
    }

    // -------------------------------------------------------------------------
    // Legacy of Caine (101086) Helpers
    // -------------------------------------------------------------------------

    private static List<View> otherPlayersCapAbove6Vampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> isOtherPlayerCapAbove6Vampire(game, controllerId, v))
                .toList();
    }

    private static boolean isOtherPlayerCapAbove6Vampire(Game game, UUID controllerId, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (region == Region.READY || region == Region.TORPOR)
                && !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && MasterCardHelpers.capacityOf(v) > 6;
    }

    private static List<UUID> otherReadyVampires(Game game, UUID selfId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !v.id().equals(selfId))
                .map(View::id)
                .toList();
    }

    private static void resolveLegacyOfCaineHunt(Game game, ActionView action, String actionId) {
        View actor = action.actingMinion();
        actor.markUsedThisTurn(actionId);
        int gained = 0;
        View target = action.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> findViewSafe(game, tid))
                .filter(t -> t.isInPlay() && !t.isAnyContested()
                        && isReady().test(game, t)
                        && isVampire().test(game, t)
                        && !t.id().equals(actor.id()))
                .orElse(null);
        if (target != null) {
            int huntAmount = Math.max(0, action.huntAmount());
            int stolen = Math.min(huntAmount, target.optionalInteger(Attributes.BLOOD, 0));
            if (stolen > 0) {
                StandardGameActions.payBlood(target, stolen);
                gained = StandardGameActions.gainBloodCapped(actor, stolen);
                if (gained > 0) {
                    game.view().fireTriggersNow(TriggerContext.huntBloodGained(actor.id(), action.id(), gained));
                }
            }
        }
        game.view().fireTriggersNow(TriggerContext.huntResolved(actor.id(), action.id(), gained));
    }

    // -------------------------------------------------------------------------
    // Legendary Vampire (101091) Helpers
    // -------------------------------------------------------------------------

    private static List<UUID> legendaryVampireCandidates(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> isLegendaryVampireCandidate(game, controllerId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isLegendaryVampireCandidate(Game game, UUID controllerId, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()
                || !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                || !isReady().test(game, v)
                || !isVampire().test(game, v)
                || !hasMinCapacity(7).test(game, v)) {
            return false;
        }
        if (!v.optionalId(Attributes.INFLUENCE_READY_PLAYER).map(controllerId::equals).orElse(false)) {
            return false;
        }
        Integer readyTurn = v.optionalInteger(Attributes.INFLUENCE_READY_TURN).orElse(null);
        if (readyTurn == null || readyTurn <= 0) {
            return false;
        }
        int currentRound = game.view().optionalInteger(Attributes.ROUND, 1);
        int tableSize = Math.max(1, game.view().players().size());
        int diff = currentRound - readyTurn;
        return diff >= 1 && diff <= tableSize;
    }

    // -------------------------------------------------------------------------
    // Lesser Boon (101095) Helpers
    // -------------------------------------------------------------------------

    private static boolean isLesserBoonPlayableBy(Game game, PlayerView player) {
        if (game == null || player == null || player.isOusted()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        ActionState state = action.state();
        if (state != ActionState.BLOCK_ATTEMPT && state != ActionState.ACTION_BLOCKED) {
            return false;
        }
        if (player.id().equals(action.actingPlayerId())) {
            return false;
        }
        if (action.intercept() < action.stealth()) {
            return false;
        }
        return action.blockingMinion()
                .filter(b -> player.id().equals(b.optionalId(Attributes.CONTROLLER).orElse(null)))
                .isPresent();
    }

    private static void resolveLesserBoonPlay(Game game, GameActionView av) {
        PlayerView controller = game.view().player(av.controllerId());
        if (!isLesserBoonPlayableBy(game, controller)) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        ActionView action = game.view().currentAction().orElse(null);
        View actingMinion = action != null ? action.actingMinion() : null;
        if (action == null || actingMinion == null || !actingMinion.isInPlay()) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        StandardGameActions.putPlayedMasterInPlay(game, av, actingMinion);
        av.provider().or(av::subject).ifPresent(card -> card.set(Attributes.BOON_CREDITOR, controller.id()));
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, (UUID) null);
        action.continueAfterBlock();
        GameEventHandler.enqueueCheckGameState(game);
        game.reconcile();
    }

    private static void handleLesserBoonBlockSucceeded(Game game, View card, TriggerContext context) {
        UUID hostId = card.attachedToId().orElse(null);
        if (hostId == null) {
            return;
        }
        UUID creditorId = card.optionalId(Attributes.BOON_CREDITOR).orElse(card.controllerId());
        if (creditorId == null) {
            return;
        }
        ActionView action = context.actionId()
                .flatMap(MasterShard4StubHelpersL::parseUuidSafe)
                .flatMap(aid -> findViewSafe(game, aid))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .or(() -> game.view().currentAction())
                .orElse(null);
        if (action == null || !hostId.equals(action.actingMinionId())) {
            return;
        }
        View blocker = context.blockerId()
                .flatMap(bid -> findViewSafe(game, bid))
                .or(action::blockingMinion)
                .orElse(null);
        if (blocker != null && creditorId.equals(blocker.optionalId(Attributes.CONTROLLER).orElse(null))) {
            StandardGameActions.burnPermanentToAshHeap(game, card);
        }
    }

    private static void handleLesserBoonLowPoolCheck(Game game, View card) {
        UUID hostId = card.attachedToId().orElse(null);
        if (hostId == null) {
            return;
        }
        findViewSafe(game, hostId)
                .flatMap(h -> h.optionalId(Attributes.CONTROLLER))
                .filter(game::hasView)
                .map(cid -> game.view().player(cid))
                .filter(hostCtrl -> hostCtrl.pool() < 6)
                .ifPresent(hostCtrl -> StandardGameActions.burnPermanentToAshHeap(game, card));
    }

    // -------------------------------------------------------------------------
    // Life Boon (101103) Helpers
    // -------------------------------------------------------------------------

    private static List<UUID> eligibleLifeBoonDebtors(Game game, PlayerView creditor) {
        if (game == null || creditor == null || creditor.isOusted()) {
            return List.of();
        }
        UUID pendingOustId = game.view().optionalId(Attributes.LIFE_BOON_PENDING_OUST).orElse(null);
        List<UUID> result = new ArrayList<>();
        for (PlayerView candidate : game.view().players()) {
            if (candidate.isOusted() || candidate.id().equals(creditor.id())) {
                continue;
            }
            boolean zeroOrPending = candidate.pool() <= 0 || candidate.id().equals(pendingOustId);
            int minNeeded = Math.max(1, 1 - candidate.pool());
            if (zeroOrPending && creditor.pool() >= minNeeded) {
                result.add(candidate.id());
            }
        }
        return result;
    }

    private static int minLifeBoonPoolFor(GameActionView av) {
        Game game = av.game();
        return av.optionalId(Attributes.TARGET_PLAYER)
                .filter(game::hasView)
                .map(pid -> game.view().player(pid))
                .map(debtor -> Math.max(1, 1 - debtor.pool()))
                .orElse(1);
    }

    private static void resolveLifeBoonPlay(Game game, GameActionView av) {
        PlayerView creditor = game.view().player(av.controllerId());
        PlayerView debtor = av.optionalId(Attributes.TARGET_PLAYER)
                .filter(game::hasView)
                .map(pid -> game.view().player(pid))
                .orElse(null);
        UUID pendingOustId = game.view().optionalId(Attributes.LIFE_BOON_PENDING_OUST).orElse(null);
        if (creditor == null || creditor.isOusted()
                || debtor == null || debtor.isOusted()
                || debtor.id().equals(creditor.id())
                || (debtor.pool() > 0 && !debtor.id().equals(pendingOustId))) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        int minNeeded = Math.max(1, 1 - debtor.pool());
        int requested = av.optionalInteger(Attributes.AMOUNT, minNeeded);
        int amount = Math.min(creditor.pool(), Math.max(minNeeded, requested));
        if (amount < minNeeded || creditor.pool() < amount) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        StandardGameActions.payPool(game, creditor, amount);
        debtor.set(Attributes.POOL, debtor.pool() + amount);
        if (debtor.id().equals(pendingOustId)) {
            game.view().set(Attributes.LIFE_BOON_PENDING_OUST, (UUID) null);
        }
        StandardGameActions.putPlayedMasterInPlay(game, av, creditor);
        av.provider().or(av::subject).ifPresent(card -> {
            card.set(Attributes.BOON_DEBTOR, debtor.id());
            card.set(Attributes.BOON_CREDITOR, creditor.id());
        });
        GameEventHandler.enqueueCheckGameState(game);
        game.reconcile();
    }

    private static boolean isLifeBoonStealUsable(Game game, View boon, View subject, String stealActionId) {
        if (!isActivePermanent(game, boon) || !(subject instanceof PlayerView creditor) || creditor.isOusted()) {
            return false;
        }
        UUID creditorId = boon.optionalId(Attributes.BOON_CREDITOR).orElse(boon.controllerId());
        if (!creditor.id().equals(creditorId) || boon.isUsedThisTurn(stealActionId)) {
            return false;
        }
        UUID debtorId = boon.optionalId(Attributes.BOON_DEBTOR).orElse(null);
        if (debtorId == null || !debtorId.equals(game.view().activePlayerId()) || !game.hasView(debtorId)) {
            return false;
        }
        PlayerView debtor = game.view().player(debtorId);
        return !debtor.isOusted() && debtor.pool() >= 1;
    }

    // -------------------------------------------------------------------------
    // Lilith's Blessing (101108) Helpers
    // -------------------------------------------------------------------------

    private static List<UUID> lilithsBlessingVampireCandidates(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> isLilithsBlessingTarget(game, controllerId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isLilithsBlessingTarget(Game game, UUID controllerId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && v.optionalInteger(Attributes.BLOOD, 0) == 0
                && !v.booleanValue(Attributes.BAHARI, false).value();
    }

    private static void resolveLilithsBlessingUse(Game game, GameActionView av) {
        View blessing = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isUnlockedActivePermanent(game, blessing)
                || !Objects.equals(blessing.controllerId(), ctrl.id())
                || ctrl.masterActions() < 1) {
            return;
        }
        View target = av.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> findViewSafe(game, tid))
                .filter(v -> isLilithsBlessingTarget(game, ctrl.id(), v))
                .orElse(null);
        if (target == null) {
            return;
        }
        ctrl.set(Attributes.MASTER_ACTIONS, Math.max(0, ctrl.masterActions() - 1));
        blessing.set(Attributes.LOCKED, true);
        av.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                .filter(card -> card.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                        && ctrl.id().equals(card.ownerId())
                        && card.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                .ifPresent(discCard -> {
                    discCard.moveTo(Region.IN_PLAY);
                    discCard.set(Attributes.CONTROLLER, ctrl.id());
                    target.attachView(discCard);
                    discCard.syncProvidedGameActions();
                });
        ctrl.reconcile();
        ctrl.shuffle(ctrl.library());
        StandardGameActions.gainBloodCapped(target, 3);
        target.set(Attributes.BAHARI, true);
        game.reconcile();
    }

    // -------------------------------------------------------------------------
    // The Louvre, Paris (101127) Helpers
    // -------------------------------------------------------------------------

    private static boolean controlsPrinceOfParis(Game game, PlayerView player) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isAnyContested()
                && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && !v.optionalBoolean(Attributes.CONTESTED_TITLE, false)
                && v.enumValue(Attributes.TITLE, Title.class, null).value() == Title.PRINCE
                && "Paris".equalsIgnoreCase(cityOf(v)));
    }

    private static String cityOf(View vampire) {
        return vampire.optionalString(Attributes.CITY)
                .filter(c -> !c.isBlank())
                .orElseGet(() -> vampire.optionalCard().map(c -> c.get(Card.CITY)).orElse(""));
    }

    private static List<UUID> louvreTargets(Game game, boolean hasParis) {
        return game.views()
                .filter(v -> isLouvreTarget(game, v, hasParis))
                .map(View::id)
                .toList();
    }

    private static boolean isLouvreTarget(Game game, View v, boolean hasParis) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReadyAndUnlocked().test(game, v)
                && (hasParis ? isMinion().test(game, v) : vampireOfClan(Clan.TOREADOR).test(game, v));
    }

    // -------------------------------------------------------------------------
    // Lupine Assault (101133) Helpers
    // -------------------------------------------------------------------------

    private static List<UUID> clockwiseActivePlayerIds(Game game, UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && visited.add(cursor) && game.hasView(cursor)) {
            PlayerView p = game.view().player(cursor);
            if (!p.isOusted()) {
                result.add(p.id());
            }
            cursor = p.optionalId(Attributes.PREY).orElse(null);
        }
        for (PlayerView p : game.view().players()) {
            if (visited.add(p.id()) && !p.isOusted()) {
                result.add(p.id());
            }
        }
        return result;
    }

    private static void openNextLupineAssaultDiscard(Game game, List<UUID> queue, String discardPromptId) {
        for (int i = 0; i < queue.size(); i++) {
            UUID pid = queue.get(i);
            if (!game.hasView(pid)) {
                continue;
            }
            PlayerView player = game.view().player(pid);
            if (player.isOusted()) {
                continue;
            }
            if (player.hand().isEmpty()) {
                GameEventHandler.enqueueDrawToHandSize(game, player.id());
                continue;
            }
            String remainingCsv = queue.subList(i + 1, queue.size()).stream()
                    .map(UUID::toString)
                    .collect(Collectors.joining(","));
            StandardGameActions.openFollowUpPrompt(
                    game,
                    discardPromptId,
                    player.id(),
                    player.id(),
                    null,
                    Map.of(Attributes.OPTION, remainingCsv));
            return;
        }
    }

    private static void resolveLupineAssaultDiscardStep(Game game, GameActionView av, String discardPromptId) {
        PlayerView player = game.view().player(av.controllerId());
        if (!player.isOusted()) {
            int toDiscard = Math.min(5, player.hand().size());
            Set<UUID> chosen = new LinkedHashSet<>(
                    MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse("")));
            int discarded = 0;
            for (UUID cid : chosen) {
                if (discarded >= toDiscard) {
                    break;
                }
                CardView card = MasterCardHelpers.findCardView(game, cid)
                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && player.id().equals(c.ownerId()))
                        .orElse(null);
                if (card != null) {
                    player.discardCard(card);
                    discarded++;
                }
            }
            while (discarded < toDiscard && !player.hand().isEmpty()) {
                player.discardCard(player.hand().getFirst());
                discarded++;
            }
            player.reconcile();
            GameEventHandler.enqueueDrawToHandSize(game, player.id());
        }
        List<UUID> remaining = MasterCardHelpers.parseUuidList(av.optionalString(Attributes.OPTION).orElse(""));
        openNextLupineAssaultDiscard(game, remaining, discardPromptId);
        game.reconcile();
    }
}
