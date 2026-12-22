package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;
import net.vekn.vtes.cards.library.LibraryCardSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Companion helper catalog for Slice 2 ({@code 100422}–{@code 101033}, Cooler through
 * Karavalanisha Vrana) of Equipment Shard 1 ({@link EquipmentCardsAtoR}), providing
 * full implementations for all 17 Slice 2 stubs and all 15 Slice 2 remediated cards.
 */
public final class EquipmentShard1StubHelpersDtoK {

    private EquipmentShard1StubHelpersDtoK() {
    }

    // =========================================================================
    // Serializable Entity Attribute Keys
    // =========================================================================

    /**
     * Boolean flag on {@code Cooler} ({@code 100422}) marking that its initial 4 blood counters
     * were initialized upon entering play.
     */
    public static final String COOLER_INITIALIZED = "coolerInitialized";

    /**
     * Integer count of soul counters stored on {@code The Crimson Sentinel} ({@code 100448}).
     */
    public static final String CRIMSON_SENTINEL_SOUL_COUNTERS = "crimsonSentinelSoulCounters";

    /**
     * Last attached minion UUID tracked on {@code The Crimson Sentinel} ({@code 100448}) so soul
     * counters are removed whenever another minion gains control of it.
     */
    public static final String CRIMSON_SENTINEL_LAST_HOST = "crimsonSentinelLastHost";

    /**
     * Combat round in which {@code The Crimson Sentinel} ({@code 100448}) queued strike damage.
     */
    public static final String CRIMSON_SENTINEL_PACKET_ROUND = "crimsonSentinelPacketRound";

    /**
     * Strike pass in which {@code The Crimson Sentinel} ({@code 100448}) queued strike damage.
     */
    public static final String CRIMSON_SENTINEL_PACKET_PASS = "crimsonSentinelPacketPass";

    /**
     * Combat round in which {@code The Crimson Sentinel} ({@code 100448}) successfully inflicted
     * unprevented combat damage.
     */
    public static final String CRIMSON_SENTINEL_INFLICTED_ROUND = "crimsonSentinelInflictedRound";

    /**
     * Boolean flag on {@code Dagger} ({@code 100487}) marking that its optional second-Dagger
     * fetch prompt is pending after equipping from hand.
     */
    public static final String DAGGER_FETCH_PENDING = "daggerFetchPending";

    /**
     * Boolean flag on {@code Dagger} ({@code 100487}) preventing chained second-Dagger fetches.
     */
    public static final String DAGGER_FETCH_HANDLED = "daggerFetchHandled";

    /**
     * Pending damage packet ID generated by {@code Dagger} ({@code 100487}) awaiting prevention watch.
     */
    public static final String DAGGER_PENDING_PACKET_ID = "daggerPendingPacketId";

    /**
     * Expected unprevented damage amount from {@code Dagger} ({@code 100487}) used to detect
     * prevention during damage resolution.
     */
    public static final String DAGGER_PENDING_INITIAL = "daggerPendingInitial";

    /**
     * Target minion UUID of {@code Dagger} ({@code 100487})'s pending damage packet.
     */
    public static final String DAGGER_PENDING_TARGET = "daggerPendingTarget";

    /**
     * Combat UUID associated with {@code Dagger} ({@code 100487})'s pending damage packet.
     */
    public static final String DAGGER_PENDING_COMBAT_ID = "daggerPendingCombatId";

    /**
     * Host minion UUID to which a thrown {@code Dagger} ({@code 100487}) returns at the end of
     * the action/combat if not burned.
     */
    public static final String DAGGER_THROWN_HOST = "daggerThrownHost";

    /**
     * Entity UUID of the non-location equipment card currently stashed out of play on
     * {@code Delivery Truck} ({@code 100520}).
     */
    public static final String DELIVERY_TRUCK_STORED_CARD = "deliveryTruckStoredCard";

    /**
     * Persistent integer count of capacity reductions inflicted on a vampire by
     * {@code Elixir of Distillation} ({@code 100627}).
     */
    public static final String ELIXIR_CAPACITY_REDUCTION = "elixirCapacityReduction";

    /**
     * Last known bearer minion UUID on {@code Eye of Hazimel} ({@code 100678}) used to inflict
     * 5 unpreventable environmental damage when burned.
     */
    public static final String EYE_OF_HAZIMEL_BEARER = "eyeOfHazimelBearer";

    /**
     * Boolean flag on {@code PlayerView} tracking that the player played or equipped a
     * {@code Flaming Candle} ({@code 100743}) in this game.
     */
    public static final String FLAMING_CANDLE_PLAYED = "flamingCandlePlayed";

    /**
     * Combat attribute recording the opposing vampire UUID to lock and skip next unlock after
     * {@code Flash Grenade} ({@code 100745}) ends combat.
     */
    public static final String FLASH_GRENADE_OPP_TARGET = "flashGrenadeOppTarget";

    /**
     * Combat attribute recording the close-range bearer vampire UUID to lock and skip next unlock
     * after {@code Flash Grenade} ({@code 100745}) ends combat.
     */
    public static final String FLASH_GRENADE_SELF_TARGET = "flashGrenadeSelfTarget";

    /**
     * Combat attribute recording the round in which {@code Garrote} ({@code 100810}) was used.
     */
    public static final String GARROTE_USED_ROUND = "garroteUsedRound";

    /**
     * Combat attribute recording the {@code Garrote} ({@code 100810}) entity UUID used this round.
     */
    public static final String GARROTE_WEAPON_ID = "garroteWeaponId";

    /**
     * Combat attribute recording the bearer minion UUID who struck with {@code Garrote} ({@code 100810}).
     */
    public static final String GARROTE_BEARER_ID = "garroteBearerId";

    /**
     * Target minion UUID chosen on {@code Incriminating Videotape} ({@code 100972}) when equipped.
     */
    public static final String INCRIMINATING_VIDEOTAPE_TARGET = "incriminatingVideotapeTarget";

    /**
     * Entity UUID of the Blood Sorcery card stored face up out of play on {@code Inscription}
     * ({@code 100989}).
     */
    public static final String INSCRIPTION_STORED_CARD = "inscriptionStoredCard";

    /**
     * Last attached minion UUID tracked on {@code Journal of Hrorsh} ({@code 101026}) so its
     * counters are burned whenever it is moved off its host.
     */
    public static final String JOURNAL_OF_HRORSH_LAST_HOST = "journalOfHrorshLastHost";

    private static final String CARD_TRUE_FAITH = "102040";
    private static final String CARD_DAGGER = "100487";
    private static final String CARD_EYE_OF_HAZIMEL = "100678";
    private static final String CARD_MAGIC_OF_THE_SMITH = "101143";
    private static final String CARD_GIFT_OF_BELLONA = "100825";
    private static final String CARD_CONCEALED_WEAPON = "100392";
    private static final String CARD_DISGUISED_WEAPON = "100557";
    private static final String CLAN_KIASYD = "Kiasyd";
    private static final String CLAN_MALKAVIAN_ANTI = "Malkavian antitribu";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_SALUBRI = "Salubri";
    private static final String CLAN_TREMERE = "Tremere";
    private static final String CLAN_TREMERE_ANTI = "Tremere antitribu";
    private static final String SUBTYPE_HAVEN = "Haven";
    private static final String SUBTYPE_WEREWOLF = "Werewolf";

    // =========================================================================
    // Public Shared Hooks (EquipmentCardsAtoR / LibraryActionModifiers)
    // =========================================================================

    /**
     * Builds a standard Vehicle equipment card with {@link ActionKind#EQUIP},
     * {@link StandardGameActions#handProviderUsable()}, and the max-1 vehicle-per-minion rule.
     *
     * @param id            KRCG card identifier, must not be null
     * @param name          printed card name, must not be null
     * @param poolCost      printed pool cost
     * @param onEquipAction optional post-attach callback invoked when standard equip resolves
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder baseVehicleBuilder(
            String id,
            String name,
            int poolCost,
            BiConsumer<Game, ActionView> onEquipAction) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle();
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        return builder.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveAttachCard(game, action, 0, poolCost, 0, null);
                            if (onEquipAction != null) {
                                onEquipAction.accept(game, action);
                            }
                        }))
                .assignable(isMinion())
                .usable(allOf(
                        poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked(),
                        not(hasAttachedVehicle())))
                .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Returns the {@link ActionModifier} enforcing {@code Incriminating Videotape} ({@code 100972}):
     * the chosen prey minion cannot block whichever minion currently possesses this equipment
     * ({@code [TOM 19960114]}).
     *
     * @return {@link ActionModifier} forbidding the chosen minion from blocking the bearer
     */
    public static ActionModifier incriminatingVideotapeModifier() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (game == null || source == null || actor == null || candidateBlocker == null) {
                    return false;
                }
                if (!source.isInPlay() || source.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, source)
                        || !isAttachedTo(source, actor)
                        || actor.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
                    return false;
                }
                return source.optionalId(INCRIMINATING_VIDEOTAPE_TARGET)
                        .map(candidateBlocker.id()::equals)
                        .orElse(false);
            }
        };
    }

    /**
     * Returns the {@code HUNT_RESOLVED} trigger that cleanly burns an attached
     * {@code Enhanced Coagulant} ({@code 102238}) penalty card via
     * {@link StandardGameActions#burnPermanentToAshHeap(Game, View)} after its host vampire
     * successfully hunts.
     *
     * @return configured {@link TriggerDefinitionBuilder}
     */
    public static TriggerDefinitionBuilder enhancedCoagulantHuntCleanupTrigger() {
        return TriggerDefinitionBuilder.create("102238:hunt_cleanup")
                .name("Enhanced Coagulant: Burn Penalty on Host Hunt")
                .onHuntResolved()
                .effect((game, trigger, context) -> {
                    UUID actorId = context.subjectId();
                    if (actorId == null || !game.hasView(actorId)) {
                        return;
                    }
                    View actor = game.getView(actorId);
                    trigger.source(game)
                            .filter(CardView.class::isInstance)
                            .map(CardView.class::cast)
                            .filter(cv -> cv.isInPlay()
                                    && cv.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                                    && isAttachedTo(cv, actor))
                            .ifPresent(cv -> {
                                cv.set(Attributes.COAGULANT_PENALTY, false);
                                StandardGameActions.burnPermanentToAshHeap(game, cv);
                            });
                });
    }

    /**
     * Returns {@code true} if {@code equipment} is an active in-play {@code Eye of Hazimel}
     * ({@code 100678}) attached to a ready bearer, forbidding moving or stealing it.
     *
     * @param game      active game instance, may be null
     * @param equipment candidate equipment view, may be null
     * @return {@code true} when moving or stealing {@code equipment} is forbidden
     */
    public static boolean isProtectedFromMoveOrSteal(Game game, View equipment) {
        if (game == null || equipment == null || !equipment.isInPlay()
                || equipment.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, equipment)) {
            return false;
        }
        if (!CARD_EYE_OF_HAZIMEL.equals(equipment.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        return equipment.attachedTo()
                .filter(bearer -> isReady().test(game, bearer))
                .isPresent();
    }

    // =========================================================================
    // Part A: 17 Slice 2 Stubs
    // =========================================================================

    /**
     * Builds {@code The Crimson Sentinel} ({@code 100448}): unique melee weapon (2 pool);
     * {@code strength+1} damage plus +1 damage per soul counter on it; adds 1 soul counter at the
     * end of any round in which it successfully inflicts combat damage; clears all soul counters
     * if another minion gains control of it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCrimsonSentinel(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (source != null) {
                        syncHostTrackedCounters(source, CRIMSON_SENTINEL_LAST_HOST, CRIMSON_SENTINEL_SOUL_COUNTERS);
                    }
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int souls = source != null ? source.optionalInteger(CRIMSON_SENTINEL_SOUL_COUNTERS, 0) : 0;
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1 + souls);
                    if (amount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(source != null ? source.id() : null)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(amount)
                            .build());
                    if (source != null) {
                        source.set(CRIMSON_SENTINEL_PACKET_ROUND, combat.round());
                        source.set(CRIMSON_SENTINEL_PACKET_PASS, combat.strikePass());
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Crimson Sentinel", 2, 0, true, false, false, null, isMinion(),
                        (game, action) -> action.sourceCard().ifPresent(w -> {
                            w.set(CRIMSON_SENTINEL_SOUL_COUNTERS, 0);
                            w.set(CRIMSON_SENTINEL_LAST_HOST, action.actingMinionId());
                        }))
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(id + ":soul_tracker")
                        .duration(CombatEffectDuration.COMBAT)
                        .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHand) -> {
                            UUID bearerId = eff.subjectId().orElse(null);
                            if (bearerId == null || opposingStrikeDamage <= 0
                                    || !victimId.equals(combat.opposingMinionId(bearerId))) {
                                return;
                            }
                            resolveSourceCard(game, eff).ifPresent(weapon -> {
                                if (weapon.isInPlay() && !weapon.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, weapon)
                                        && weapon.optionalInteger(CRIMSON_SENTINEL_PACKET_ROUND, 0) == combat.round()
                                        && weapon.optionalInteger(CRIMSON_SENTINEL_PACKET_PASS, -1)
                                        == combat.strikePass()) {
                                    weapon.set(CRIMSON_SENTINEL_INFLICTED_ROUND, combat.round());
                                }
                            });
                        })
                        .onRoundEnd((game, combat, eff) -> resolveSourceCard(game, eff).ifPresent(weapon -> {
                            if (weapon.isInPlay() && !weapon.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, weapon)
                                    && weapon.optionalInteger(CRIMSON_SENTINEL_INFLICTED_ROUND, 0) == combat.round()) {
                                weapon.set(CRIMSON_SENTINEL_SOUL_COUNTERS,
                                        weapon.optionalInteger(CRIMSON_SENTINEL_SOUL_COUNTERS, 0) + 1);
                            }
                            weapon.set(CRIMSON_SENTINEL_INFLICTED_ROUND, 0);
                            weapon.set(CRIMSON_SENTINEL_PACKET_ROUND, 0);
                            weapon.set(CRIMSON_SENTINEL_PACKET_PASS, -1);
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":host_change_reset")
                        .name("The Crimson Sentinel: Clear Soul Counters on Control Change")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(weapon ->
                                syncHostTrackedCounters(
                                        weapon, CRIMSON_SENTINEL_LAST_HOST, CRIMSON_SENTINEL_SOUL_COUNTERS))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                        .name("The Crimson Sentinel: Clear Soul Counters on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(weapon -> {
                            weapon.set(CRIMSON_SENTINEL_SOUL_COUNTERS, 0);
                            weapon.set(CRIMSON_SENTINEL_LAST_HOST, (UUID) null);
                            weapon.set(CRIMSON_SENTINEL_INFLICTED_ROUND, 0);
                        })));
    }

    /**
     * Builds {@code The Crusader Sword} ({@code 100474}): unique melee weapon (1 pool); any minion
     * may equip it ({@code [LSJ 20030607]}), but its {@code strength+1} aggravated strike is usable
     * only by a minion with True Faith or an Imbued; opposing vampires cannot use maneuvers to go
     * to close range while the bearer has True Faith or is Imbued.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theCrusaderSword(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Crusader Sword", 1, 0, true, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.AGGRAVATED, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                        if (source != null && source.id().equals(candidate.weaponCardId())
                                && !isTrueFaithOrImbued(game, striker)) {
                            return Optional.of(
                                    "The Crusader Sword is only usable by a minion with True Faith or an Imbued");
                        }
                        return Optional.empty();
                    }

                    @Override
                    public boolean isManeuverToCloseForbidden(
                            Game game, CombatView combat, View source, View minion, View opponent) {
                        return opponent != null
                                && isAttachedTo(source, opponent)
                                && !combat.isEquipmentForbidden(opponent.id())
                                && isTrueFaithOrImbued(game, opponent)
                                && isVampire().test(game, minion);
                    }
                });
    }

    /**
     * Builds {@code Dagger} ({@code 100487}): melee weapon (1 pool); close {@code strength+1} strike
     * or alternate ranged {@code strength} strike putting Dagger out of play until the end of the
     * action; aggravated vs Kiasyd; burns if any damage from it is prevented; allows fetching a
     * second Dagger from hand or ash heap after equipping from hand ({@code [LSJ 20100421]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dagger(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition closeStrike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) ->
                        resolveDaggerStrike(game, combat, striker, source, opposing, 1, false))
                .build();

        StrikeDefinition rangedStrike = StrikeDefinition.builder(id + ":ranged_strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .bonusDamage(0)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    View weapon = source instanceof CombatEffectView cev
                            ? resolveSourceCard(game, cev).orElse(null)
                            : source;
                    resolveDaggerStrike(game, combat, striker, weapon, opposing, 0, true);
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Dagger", 1, 0, false, false, false, null, isMinion(),
                        (game, action) -> action.sourceCard().ifPresent(d -> armDaggerFetchIfEligible(game, d)))
                .weapon(WeaponDefinition.builder(closeStrike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(id + ":ranged_strike")
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeDefinition(rangedStrike)
                        .forbidsStrike((game, combat, eff, striker, candidate) -> {
                            if (!eff.id().equals(candidate.sourceCardId())) {
                                return Optional.empty();
                            }
                            View weapon = resolveSourceCard(game, eff).orElse(null);
                            if (weapon == null || !weapon.isInPlay() || weapon.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, weapon)
                                    || !isAttachedTo(weapon, striker)
                                    || combat.isWeaponForbidden(striker.id())
                                    || isEquipmentLockedUntilNextRound(combat, weapon)) {
                                return Optional.of("Dagger cannot be used for ranged strike");
                            }
                            if (combat.round() == 1 && Optional.of(weapon.id()).equals(
                                    combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON))) {
                                return Optional.of("Dagger is disabled on round 1");
                            }
                            return Optional.empty();
                        })
                        .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHand) ->
                                resolveSourceCard(game, eff).ifPresent(weapon ->
                                        checkDaggerDamageInflicted(game, combat, weapon, victimId, opposingStrikeDamage)))
                        .onRoundEnd((game, combat, eff) -> resolveSourceCard(game, eff).ifPresent(weapon -> {
                            checkDaggerFullPreventionOnRoundEnd(game, combat, weapon);
                            moveThrownDaggerOutOfPlayIfPending(game, weapon);
                        }))
                        .onCombatEnd((game, combat, eff) -> resolveSourceCard(game, eff).ifPresent(weapon -> {
                            checkDaggerFullPreventionOnRoundEnd(game, combat, weapon);
                            returnThrownDaggerIfPending(game, weapon);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fetch_second")
                        .name("Dagger: Put Second Dagger from Hand or Ash Heap on Minion")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || !provider.optionalBoolean(DAGGER_FETCH_PENDING, false)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            View bearer = provider.attachedTo().orElse(null);
                            return bearer != null && bearer.isInPlay()
                                    && !otherDaggerCandidates(game, provider.controllerId(), provider.id()).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a second Dagger from your hand or ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.ASH_HEAP)
                                .candidates(av -> av.provider()
                                        .map(p -> otherDaggerCandidates(av.game(), av.controllerId(), p.id()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(first -> {
                            first.set(DAGGER_FETCH_PENDING, false);
                            first.set(DAGGER_FETCH_HANDLED, true);
                            View bearer = first.attachedTo().orElse(null);
                            UUID secondId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (bearer == null || secondId == null || !game.hasView(secondId)) {
                                return;
                            }
                            View second = game.getView(secondId);
                            Region srcRegion = second.optionalEnum(Attributes.REGION, Region.class, null);
                            if (!CARD_DAGGER.equals(second.optionalString(Attributes.CARD_ID).orElse(null))
                                    || (srcRegion != Region.HAND && srcRegion != Region.ASH_HEAP)) {
                                return;
                            }
                            second.set(DAGGER_FETCH_HANDLED, true);
                            second.set(DAGGER_FETCH_PENDING, false);
                            second.set(Attributes.CONTROLLER, bearer.controllerId());
                            second.moveTo(Region.IN_PLAY);
                            bearer.attachView(second);
                            PlayerView ctrl = game.view().player(first.controllerId());
                            if (srcRegion == Region.HAND) {
                                reindexHand(ctrl);
                            }
                            ctrl.reconcile();
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play_fetch")
                        .name("Dagger: Arm Second Dagger Fetch on Non-Standard Equip")
                        .onCardEnterPlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(d -> {
                            boolean equipContext = game.view().currentAction()
                                    .map(EquipmentShard1StubHelpersDtoK::isEquipActionContext)
                                    .orElse(false)
                                    || game.view().currentCombat().isPresent();
                            if (equipContext) {
                                armDaggerFetchIfEligible(game, d);
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":prevention_state_watch")
                        .name("Dagger: Burn on Damage Prevented")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(weapon ->
                                checkDaggerPreventedInPendingPackets(game, weapon))))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_fetch_on_action_end")
                        .name("Dagger: Clear Fetch Window After Action")
                        .onActionResolved()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(weapon -> {
                            if (weapon.optionalBoolean(DAGGER_FETCH_PENDING, false)) {
                                Optional<ActionView> actionOpt = context.actionViewId()
                                        .filter(game::hasView)
                                        .map(aid -> game.getView(aid, ActionView.class));
                                boolean sameCardAction = actionOpt
                                        .flatMap(ActionView::sourceCard)
                                        .map(sc -> weapon.id().equals(sc.id()))
                                        .orElse(false);
                                if (!sameCardAction) {
                                    weapon.set(DAGGER_FETCH_PENDING, false);
                                }
                            }
                        })));
    }

    /**
     * Builds {@code Delivery Truck} ({@code 100520}): vehicle (0 cost, max 1 vehicle per minion);
     * master-phase ability to place a non-location equipment card from hand out of play on the
     * truck (if none stored); any controlled minion may equip that stored card as a {@code +1}
     * stealth {@link ActionKind#EQUIP} action (requirements and cost apply as normal,
     * {@code [ANK 20180817]} / {@code [LSJ 20100303]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deliveryTruck(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Delivery Truck", 0, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stash")
                        .name("Delivery Truck: Place Equipment from Hand on Truck")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || !subject.id().equals(game.view().activePlayerId())
                                    || game.view().currentWindow() != GameWindow.MASTER_PHASE
                                    || game.view().currentGameAction().isPresent()
                                    || findStoredCard(game, provider, DELIVERY_TRUCK_STORED_CARD).isPresent()) {
                                return false;
                            }
                            return !handNonLocationEquipmentIds(game.view().player(provider.controllerId())).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-location equipment card from your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> handNonLocationEquipmentIds(
                                        av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(truck -> {
                            UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (chosenId == null || !game.hasView(chosenId)
                                    || findStoredCard(game, truck, DELIVERY_TRUCK_STORED_CARD).isPresent()) {
                                return;
                            }
                            View card = game.getView(chosenId);
                            if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                                    || !isNonLocationEquipmentCard(card)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(truck.controllerId());
                            card.moveTo(Region.REMOVED);
                            card.set(Attributes.ATTACHED_TO, truck.id());
                            truck.set(DELIVERY_TRUCK_STORED_CARD, card.id());
                            reindexHand(ctrl);
                            ctrl.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":equip_stored")
                        .name("Delivery Truck: Equip Stored Equipment (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> findTruckStoredCardForAction(game, action)
                                        .flatMap(View::optionalCard)
                                        .map(c -> cardCostInt(c, Card.BLOOD_COST))
                                        .orElse(0))
                                .variablePoolCost((game, action) -> findTruckStoredCardForAction(game, action)
                                        .flatMap(View::optionalCard)
                                        .map(c -> cardCostInt(c, Card.POOL_COST))
                                        .orElse(0))
                                .resolveAction((game, action) -> {
                                    View truck = resolveProviderFromAction(game, action, id).orElse(null);
                                    if (truck == null || !truck.isInPlay() || truck.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, truck)) {
                                        return;
                                    }
                                    View stored = findStoredCard(game, truck, DELIVERY_TRUCK_STORED_CARD).orElse(null);
                                    View actor = action.actingMinion();
                                    if (stored == null || actor == null || !isReady().test(game, actor)) {
                                        return;
                                    }
                                    if (cannotBearEquipment(actor)) {
                                        truck.set(DELIVERY_TRUCK_STORED_CARD, (UUID) null);
                                        StandardGameActions.burnPermanentToAshHeap(game, stored);
                                        return;
                                    }
                                    truck.set(DELIVERY_TRUCK_STORED_CARD, (UUID) null);
                                    stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                    stored.set(Attributes.CONTROLLER, actor.controllerId());
                                    stored.moveTo(Region.IN_PLAY);
                                    actor.attachView(stored);
                                    game.checkContest(stored);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, stored.id()));
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !isReadyAndUnlocked().test(game, subject)
                                    || !Objects.equals(provider.controllerId(), subject.controllerId())
                                    || cannotBearEquipment(subject)) {
                                return false;
                            }
                            View stored = findStoredCard(game, provider, DELIVERY_TRUCK_STORED_CARD).orElse(null);
                            return stored != null && canMinionEquipStoredEquipment(game, subject, stored);
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_burn_stored")
                        .name("Delivery Truck: Burn Stored Card on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(truck ->
                                burnStoredCardOnLeavePlay(game, truck, DELIVERY_TRUCK_STORED_CARD))));
    }

    /**
     * Builds {@code Elixir of Distillation} ({@code 100627}): Anarch non-gun ranged weapon (0 cost);
     * ranged strike burning 1 blood from the opposing vampire and reducing their capacity by 1
     * (minimum 1) until their controller uses a master phase action to lock them; burns after use
     * (not if combat ends before resolution, {@code [LSJ 20001127-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elixirOfDistillation(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        UUID oppId = combat.opposingMinionId(striker.id());
                        if (oppId != null && game.hasView(oppId)) {
                            View opp = game.getView(oppId);
                            if (isVampire().test(game, opp)) {
                                LibraryCardSupport.burnUpToBlood(opp, 1);
                                int currentBaseCap = opp.optionalInteger(
                                        Attributes.CAPACITY,
                                        opp.integerValue(Attributes.CAPACITY, 1).value());
                                if (currentBaseCap > 1) {
                                    opp.set(Attributes.CAPACITY, currentBaseCap - 1);
                                    opp.set(ELIXIR_CAPACITY_REDUCTION,
                                            opp.optionalInteger(ELIXIR_CAPACITY_REDUCTION, 0) + 1);
                                }
                            }
                        }
                    }
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Elixir of Distillation", 0, 0, false, false, false, null,
                        vampireOfSect(Sect.ANARCH), null)
                .sect(Sect.ANARCH)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":clear_capacity_reduction")
                        .name("Elixir of Distillation: Spend Master Phase Action and Lock Vampire to Clear Capacity Reduction")
                        .use()
                        .allowOutOfPlayProvider()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || subject == null || !isReadyAndUnlocked().test(game, subject)
                                    || subject.optionalInteger(ELIXIR_CAPACITY_REDUCTION, 0) <= 0
                                    || game.view().currentWindow() != GameWindow.MASTER_PHASE
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            UUID ctrlId = subject.controllerId();
                            if (!Objects.equals(ctrlId, game.view().activePlayerId())) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            return ctrl != null && ctrl.masterActions() >= 1;
                        })
                        .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                            PlayerView ctrl = game.view().player(vamp.controllerId());
                            int reduction = vamp.optionalInteger(ELIXIR_CAPACITY_REDUCTION, 0);
                            if (ctrl == null || ctrl.masterActions() < 1 || reduction <= 0) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            vamp.set(Attributes.LOCKED, true);
                            int currentCap = vamp.optionalInteger(
                                    Attributes.CAPACITY,
                                    vamp.integerValue(Attributes.CAPACITY, 1).value());
                            vamp.set(Attributes.CAPACITY, currentCap + reduction);
                            vamp.set(ELIXIR_CAPACITY_REDUCTION, 0);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Eye of Hazimel} ({@code 100678}): unique equipment (3 pool); bearer gets
     * {@code +1} bleed, {@code +1} strength, and a directed enter-combat action; vampire bearer
     * gets superior {@code [POT]}, superior {@code [CHI]}, and combat cards cost 1 fewer blood;
     * cannot be moved or stolen while bearer is ready; inflicts 5 unpreventable environmental
     * damage on bearer when burned; mandatory unlock-phase upkeep to burn 1 pool or burn Eye.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyeOfHazimel(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Eye of Hazimel", 3, 0, true, false, false, null, isMinion(),
                        (game, action) -> action.sourceCard()
                                .ifPresent(eye -> eye.set(EYE_OF_HAZIMEL_BEARER, action.actingMinionId())))
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .attributeEffect(Disciplines.CHIMERSTRY, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.card() == null || context.payingMinion() == null
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        View payer = context.payingMinion();
                        if (!isAttachedTo(source, payer)
                                || !isVampire().test(context.game(), payer)
                                || payer.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                                || isEquipmentForbiddenInActiveCombat(context.game(), payer.id())) {
                            return CostDelta.ZERO;
                        }
                        boolean isCombatCard = context.actionType() == GameActionType.COMBAT
                                && LibraryCardSupport.hasCardType(context.card(), "Combat");
                        return isCombatCard ? CostDelta.blood(-1) : CostDelta.ZERO;
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Eye of Hazimel: Enter Combat")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by another Methuselah to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> otherPlayerReadyMinionIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && !otherPlayerReadyMinionIds(game, subject.controllerId()).isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_upkeep")
                        .name("Eye of Hazimel: Burn 1 Pool or Burn Eye of Hazimel")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isEyeOfHazimelUpkeepPending(game, provider, subject))
                        .mandatory((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v ->
                                id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        && isEyeOfHazimelUpkeepPending(game, v, player)))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 pool or burn Eye of Hazimel")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    if (ctrl != null && ctrl.pool() >= 1) {
                                        opts.add(new ArgumentPromptSpec.OptionItem("pay_pool", "Burn 1 pool"));
                                    }
                                    opts.add(new ArgumentPromptSpec.OptionItem("burn_eye", "Burn Eye of Hazimel"));
                                    return opts;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(eye -> {
                            eye.markUsedThisTurn("upkeep");
                            PlayerView ctrl = game.view().player(eye.controllerId());
                            String choice = av.optionalString(Attributes.OPTION).orElse("burn_eye");
                            if ("pay_pool".equals(choice) && ctrl != null && ctrl.pool() >= 1) {
                                LibraryCardSupport.burnPool(game, ctrl, 1);
                            } else {
                                eye.burn();
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":sync_bearer")
                        .name("Eye of Hazimel: Track Bearer")
                        .onStateCheck()
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(eye -> eye.attachedToId()
                                        .ifPresent(bid -> eye.set(EYE_OF_HAZIMEL_BEARER, bid)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_damage")
                        .name("Eye of Hazimel: Inflict 5 Unpreventable Damage on Burn")
                        .onCardBurned()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(eye -> {
                            UUID bearerId = eye.optionalId(Attributes.ATTACHED_TO)
                                    .or(() -> eye.optionalId(EYE_OF_HAZIMEL_BEARER))
                                    .orElse(null);
                            eye.set(EYE_OF_HAZIMEL_BEARER, (UUID) null);
                            if (bearerId == null || !game.hasView(bearerId)) {
                                return;
                            }
                            View bearer = game.getView(bearerId);
                            if (!bearer.isInPlay()) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat != null && combat.isCombatant(bearer.id())) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(bearer.id())
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(eye.id())
                                        .sourceCardId(id)
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(5)
                                        .unpreventable(true)
                                        .build());
                            } else {
                                LibraryCardSupport.applyUnpreventableDamage(game, bearer, 5);
                            }
                        })));
    }

    /**
     * Builds {@code Flash Grenade} ({@code 100745}): non-gun ranged weapon (0 cost);
     * {@code Strike: combat ends}; locks and sets {@link Attributes#SKIP_NEXT_UNLOCK} on the
     * opposing vampire (and the bearer vampire if used at close range) after combat ends unless
     * dodged ({@code [RTR 20041202]}) or another combat is queued ({@code [ANK 20250613]}); burns
     * after strike resolution ({@code [LSJ 20001127-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flashGrenade(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.COMBAT_ENDS)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        UUID oppId = combat.opposingMinionId(striker.id());
                        if (oppId != null && game.hasView(oppId) && isVampire().test(game, game.getView(oppId))) {
                            combat.set(FLASH_GRENADE_OPP_TARGET, oppId);
                        }
                        if (combat.range() == CombatRange.CLOSE && isVampire().test(game, striker)) {
                            combat.set(FLASH_GRENADE_SELF_TARGET, striker.id());
                        }
                    }
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Flash Grenade", 0, 0, false, false, false, null, isMinion(), null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .combatEffect(CombatEffectDefinition.builder(id + ":after_combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onCombatEnd((game, combat, eff) -> {
                            UUID oppTarget = combat.optionalId(FLASH_GRENADE_OPP_TARGET).orElse(null);
                            UUID selfTarget = combat.optionalId(FLASH_GRENADE_SELF_TARGET).orElse(null);
                            combat.set(FLASH_GRENADE_OPP_TARGET, (UUID) null);
                            combat.set(FLASH_GRENADE_SELF_TARGET, (UUID) null);
                            if (game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()) {
                                return;
                            }
                            applyLockAndSkipNextUnlock(game, oppTarget);
                            applyLockAndSkipNextUnlock(game, selfTarget);
                        }));
    }

    /**
     * Builds {@code Foldable Machine Gun} ({@code 100754}): gun ranged weapon (2 pool);
     * {@code 1R} normal damage, 1 optional maneuver each combat usable only in round 2+, and
     * once each round an optional limited additional strike restricted to this gun.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder foldableMachineGun(String id) {
        Objects.requireNonNull(id, "Card id is null");
        WeaponDefinition.Builder weapon = WeaponDefinition.builder(
                        StrikeDefinition.fixedDamage(
                                id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL,
                                EquipmentCardHelpers.BOTH_RANGES, false))
                .weaponType(WeaponDefinition.WeaponType.RANGED)
                .limitedAdditionalStrikeWithSelf(true)
                .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .usableWhen((game, combatView, minion, source) ->
                                combatView instanceof CombatView c && c.round() >= 2)
                        .build());

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Foldable Machine Gun", 2, 0, false, false, false, null, isMinion(), null)
                .weapon(weapon)
                .providedGameAction(EquipmentCardHelpers.optionalSelfWeaponAdditionalStrikeAction(id));
    }

    /**
     * Builds {@code Garrote} ({@code 100810}): melee weapon (1 pool); close-range {@code strength}
     * strike; if the opposing vampire would go to torpor during the strike resolution step of this
     * strike and the bearer remains ready, the bearer may burn Garrote to burn the opposing vampire
     * instead (not diablerie; usable even if the strike was dodged per {@code [ANK 20210612]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder garrote(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(0)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (source != null) {
                        combat.set(GARROTE_USED_ROUND, combat.round());
                        combat.set(GARROTE_WEAPON_ID, source.id());
                        combat.set(GARROTE_BEARER_ID, striker.id());
                    }
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()));
                    if (amount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(source != null ? source.id() : null)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(amount)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Garrote", 1, 0, false, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_vampire")
                        .name("Garrote: Burn Garrote to Burn Opposing Vampire Going to Torpor")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())
                                    || combat.isWeaponForbidden(subject.id())
                                    || combat.optionalInteger(GARROTE_USED_ROUND, 0) != combat.round()
                                    || !Optional.of(provider.id()).equals(combat.optionalId(GARROTE_WEAPON_ID))
                                    || !Optional.of(subject.id()).equals(combat.optionalId(GARROTE_BEARER_ID))
                                    || combat.pendingRegionChange(subject.id()).isPresent()) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            if (oppId == null || !game.hasView(oppId)
                                    || !isVampire().test(game, game.getView(oppId))) {
                                return false;
                            }
                            return combat.pendingRegionChange(oppId)
                                    .map(change -> change.targetRegion() == Region.TORPOR)
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || subject == null || combat == null) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            if (oppId == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            combat.recordPendingRegionChange(new PendingRegionChange(
                                    oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            combat.recordCombatLog("CARD_EFFECT", subject.id(),
                                    "Garrote burned to burn opposing vampire instead of torpor");
                        }));
    }

    /**
     * Builds {@code Gran Madre di Dio, Italy} ({@code 100847}): unique equipment-location (0 cost);
     * when predator or prey puts a minion in play outside the unlock phase, locks that minion and
     * burns 1 blood if it is a younger vampire than the bearer ({@code [LSJ 20080114]} /
     * {@code [RTR 19960112]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder granMadreDiDioItaly(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Gran Madre di Dio, Italy", 0, 0, true, true, false, null, isMinion(), null)
                .trigger(TriggerDefinitionBuilder.create(id + ":lock_entering_minion")
                        .name("Gran Madre di Dio, Italy: Lock Entering Predator/Prey Minion")
                        .onCardEnterPlay()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> {
                            if (game.view().phase() == Phase.UNLOCK) {
                                return;
                            }
                            View location = trigger.source(game)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, v))
                                    .orElse(null);
                            UUID enteringId = context.subjectId();
                            if (location == null || enteringId == null || !game.hasView(enteringId)) {
                                return;
                            }
                            View entering = game.getView(enteringId);
                            if (!entering.isInPlay() || !isMinion().test(game, entering)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(location.controllerId());
                            if (ctrl == null) {
                                return;
                            }
                            UUID predId = ctrl.predator() != null ? ctrl.predator().id() : null;
                            UUID preyId = ctrl.prey() != null ? ctrl.prey().id() : null;
                            UUID enteringCtrlId = entering.optionalId(Attributes.CONTROLLER).orElse(null);
                            if (enteringCtrlId == null
                                    || (!enteringCtrlId.equals(predId) && !enteringCtrlId.equals(preyId))) {
                                return;
                            }
                            entering.set(Attributes.LOCKED, true);
                            View bearer = location.attachedTo().orElse(null);
                            if (bearer != null && isVampire().test(game, bearer)
                                    && LibraryCardSupport.isYoungerVampire(game, entering, bearer)) {
                                LibraryCardSupport.burnUpToBlood(entering, 1);
                            }
                        }));
    }

    /**
     * Builds {@code Highway Haven: RV} ({@code 100930}): Vehicle + Haven (0 cost, max 1 vehicle
     * and max 1 haven per minion); optional press to end combat on round 1; any vampire attempting
     * a directed action at an Anarch bearer does not unlock as normal on their next unlock phase;
     * any werewolf may burn this equipment and enter combat with the bearer as a {@code +1} stealth
     * directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highwayHavenRv(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Highway Haven: RV")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle()
                .subtype(SUBTYPE_HAVEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) ->
                                        StandardGameActions.resolveAttachCard(game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), not(hasAttachedVehicle()), not(hasAttachedHaven())))
                        .usable(StandardGameActions.handProviderUsable()))
                .combatEffect(CombatEffectDefinition.builder(id + ":round1_press")
                        .pressGrant(PressGrant.builder(id + ":round1_press")
                                .direction(PressDirection.END)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combatView, minion, source) ->
                                        combatView instanceof CombatView c && c.round() == 1)
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":anarch_attacker_skip_unlock")
                        .name("Highway Haven: RV — Directed Attacker Skips Next Unlock")
                        .onActionDeclared()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> {
                            View rv = trigger.source(game)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, v))
                                    .orElse(null);
                            if (rv == null) {
                                return;
                            }
                            View bearer = rv.attachedTo().orElse(null);
                            if (bearer == null || !bearer.isInPlay() || bearer.isAnyContested()
                                    || !hasSect(Sect.ANARCH).test(game, bearer)) {
                                return;
                            }
                            ActionView action = context.actionViewId()
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElseGet(() -> game.view().currentAction().orElse(null));
                            if (action == null || !action.isDirected()) {
                                return;
                            }
                            boolean targetsBearer = action.targetMinionId().map(bearer.id()::equals).orElse(false)
                                    || action.optionalId(Attributes.TARGET).map(bearer.id()::equals).orElse(false);
                            View actor = action.actingMinion();
                            if (targetsBearer && actor != null && isVampire().test(game, actor)) {
                                actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":werewolf_attack")
                        .name("Highway Haven: RV — Burn Haven and Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View rv = resolveProviderFromAction(game, action, id).orElse(null);
                                    if (rv == null || !rv.isInPlay() || rv.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, rv)) {
                                        return;
                                    }
                                    View bearer = rv.attachedTo().orElse(null);
                                    StandardGameActions.burnPermanentToAshHeap(game, rv);
                                    if (bearer != null && isReady().test(game, bearer)
                                            && !Objects.equals(action.actingPlayerId(), bearer.controllerId())) {
                                        CombatView.createFromAction(game, action, bearer.id(), false);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the bearer of Highway Haven: RV")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> av.provider()
                                        .flatMap(View::attachedToId)
                                        .map(List::of)
                                        .orElse(List.of()))
                                .build())
                        .assignable((game, subject) -> isMinion().test(game, subject)
                                && subject.optionalCard().map(c -> c.hasSubtype(SUBTYPE_WEREWOLF)).orElse(false))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !isReadyAndUnlocked().test(game, subject)) {
                                return false;
                            }
                            return provider.attachedTo()
                                    .filter(bearer -> isReady().test(game, bearer)
                                            && !Objects.equals(subject.controllerId(), bearer.controllerId()))
                                    .isPresent();
                        }));
    }

    /**
     * Builds {@code Improvised Flamethrower} ({@code 100964}): non-gun ranged weapon (2 pool);
     * {@code 2R} aggravated damage, usable once per combat; if the opposing minion inflicts any
     * damage on the bearer at long range (even if prevented or ignored, {@code [LSJ 20040802]} /
     * {@code [LSJ 20100709]}), burns this weapon and inflicts 2 aggravated non-strike damage on
     * the bearer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder improvisedFlamethrower(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.rangedWeapon(
                        id, "Improvised Flamethrower", 2, 2, DamageType.AGGRAVATED,
                        false, false, true, false, 1, true)
                .combatEffect(CombatEffectDefinition.builder(id + ":long_range_blowback")
                        .duration(CombatEffectDuration.COMBAT)
                        .onDamageQueued((game, combat, eff) -> {
                            if (combat.range() != CombatRange.LONG) {
                                return;
                            }
                            UUID bearerId = eff.subjectId().orElse(null);
                            View weapon = resolveSourceCard(game, eff).orElse(null);
                            if (bearerId == null || weapon == null || !weapon.isInPlay()
                                    || weapon.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, weapon)) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(bearerId);
                            boolean oppInflictedAtLong = combat.pendingDamagePackets().stream()
                                    .anyMatch(p -> bearerId.equals(p.targetMinionId())
                                            && p.initialAmount() > 0
                                            && p.sourceKind() == DamageSourceKind.MINION
                                            && Objects.equals(oppId, p.sourceEntityId()));
                            if (!oppInflictedAtLong) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, weapon);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(bearerId)
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(weapon.id())
                                    .sourceCardId(id)
                                    .damageType(DamageType.AGGRAVATED)
                                    .initialAmount(2)
                                    .build());
                        }));
    }

    /**
     * Builds {@code Incriminating Videotape} ({@code 100972}): equipment (1 pool); on equip chooses
     * a minion controlled by your prey ({@code [LSJ 20090506]}); the chosen minion cannot block the
     * bearer of this equipment even if stolen ({@code [TOM 19960114]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder incriminatingVideotape(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Incriminating Videotape")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .poolCost(1)
                .actionModifier(incriminatingVideotapeModifier())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(game, action, 0, 1, 0, null);
                                    action.sourceCard().ifPresent(tape ->
                                            action.optionalId(Attributes.TARGET_MINION).ifPresent(targetId ->
                                                    tape.set(INCRIMINATING_VIDEOTAPE_TARGET, targetId)));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion your prey controls")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> preyControlledMinionIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(
                                readyWithPool(1),
                                (game, subject) -> !preyControlledMinionIds(game, subject.controllerId()).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Inscription} ({@code 100989}): {@code [tha]}/{@code [THA]} equipment (0 cost);
     * equips on a ready vampire and places a card requiring Blood Sorcery from hand face up out of
     * play on it (acting vampire pays its cost); bearer may burn Inscription to use the basic
     * ({@code [tha]}) or superior ({@code [THA]}) Blood Sorcery ability of the stored card
     * ({@code [ANK 20230822]} / {@code [ANK 20180627-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inscription(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Inscription")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .disciplines("tha")
                .gameAction(inscriptionEquipAction(id, false))
                .gameAction(inscriptionEquipAction(id, true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_combat")
                        .name("Inscription: Burn to Use Inscribed Combat Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                isInscriptionStoredCardUsableInCombat(game, provider, subject))
                        .evaluate((game, av) -> executeInscribedCombatCard(game, av)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_modifier")
                        .name("Inscription: Burn to Use Inscribed Action Modifier")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                isInscriptionStoredCardUsableAsActionEffect(game, provider, subject, GameActionType.MODIFIER))
                        .evaluate((game, av) -> executeInscribedActionEffect(game, av, GameActionType.MODIFIER)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_reaction")
                        .name("Inscription: Burn to Use Inscribed Reaction")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                isInscriptionStoredCardUsableAsActionEffect(game, provider, subject, GameActionType.REACTION))
                        .evaluate((game, av) -> executeInscribedActionEffect(game, av, GameActionType.REACTION)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_action")
                        .name("Inscription: Burn to Perform Inscribed Action")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> executeInscribedAction(game, action, id)))
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                isInscriptionStoredCardUsableAsAction(game, provider, subject)))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_burn_stored")
                        .name("Inscription: Burn Stored Card on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(insc ->
                                burnStoredCardOnLeavePlay(game, insc, INSCRIPTION_STORED_CARD))));
    }

    /**
     * Builds {@code Jar of Skin Eaters} ({@code 101020}): Tremere / Tremere antitribu non-gun
     * weapon (0 cost); bearer may use it only while it has blood on it; {@code 3R} aggravated
     * strike or directed action inflicting 3 aggravated damage on another minion, burning Jar
     * after either use ({@code [LSJ 20001127-2]} / {@code [RTR 19960221]}); enslaved Gargoyle may
     * move 1 blood onto it as a {@code +1} stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder jarOfSkinEaters(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(3)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .weaponEntityId(source != null ? source.id() : null)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(3)
                                .build());
                    }
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Jar of Skin Eaters", 0, 0, false, false, false,
                        CLAN_TREMERE + " / " + CLAN_TREMERE_ANTI,
                        allOf(isVampire(), hasAnyClan(Clan.TREMERE, Clan.TREMERE_ANTITRIBU)), null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                        if (source != null && source.id().equals(candidate.weaponCardId())
                                && isAttachedTo(source, striker)
                                && source.optionalInteger(Attributes.BLOOD, 0) < 1) {
                            return Optional.of("Jar of Skin Eaters requires at least 1 blood on it");
                        }
                        return Optional.empty();
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inflict_damage")
                        .name("Jar of Skin Eaters: Inflict 3 Aggravated Damage and Burn")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View jar = findAttachedEquipmentOnActor(game, action, id).orElse(null);
                                    if (jar == null || jar.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    UUID targetId = action.targetMinionId().orElse(null);
                                    if (targetId != null && game.hasView(targetId)) {
                                        View target = game.getView(targetId);
                                        if (target.isInPlay()) {
                                            if (isVampire().test(game, target)) {
                                                StandardGameActions.applyNonCombatAggravatedDamage(game, target, 3);
                                            } else {
                                                LibraryCardSupport.burnBloodOrLife(game, target, 3);
                                            }
                                        }
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, jar);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready minion to inflict 3 aggravated damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> otherReadyMinionIds(av.game(), av.subject().orElse(null)))
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                                        && !otherReadyMinionIds(game, subject).isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gargoyle_add_blood")
                        .name("Jar of Skin Eaters: Enslaved Gargoyle Moves 1 Blood onto Jar (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View jar = resolveProviderFromAction(game, action, id).orElse(null);
                                    View actor = action.actingMinion();
                                    if (jar == null || !jar.isInPlay() || jar.isAnyContested()
                                            || CombatModifier.isPermanentSuppressed(game, jar)
                                            || actor == null || actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    StandardGameActions.payBlood(actor, 1);
                                    jar.set(Attributes.BLOOD, jar.optionalInteger(Attributes.BLOOD, 0) + 1);
                                }))
                        .assignable(allOf(vampireOfClan(Clan.GARGOYLE), isSlave()))
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !isReadyAndUnlocked().test(game, subject)
                                    || !canPayBlood(1).test(game, subject)) {
                                return false;
                            }
                            Clan masterClan = CardRequirements.slaveClanOf(subject)
                                    .flatMap(Clan::fromName)
                                    .orElse(null);
                            if (masterClan == null) {
                                return false;
                            }
                            return provider.attachedTo()
                                    .filter(bearer -> bearer.isInPlay()
                                            && isVampire().test(game, bearer)
                                            && Objects.equals(subject.controllerId(), bearer.controllerId())
                                            && (hasClan(masterClan).test(game, bearer)
                                            || (masterClan == Clan.TREMERE
                                            && hasClan(Clan.TREMERE_ANTITRIBU).test(game, bearer))))
                                    .isPresent();
                        }));
    }

    /**
     * Builds {@code Joumlon's Axe} ({@code 101025}): unique melee weapon (0 cost);
     * {@code strength+1} damage (aggravated vs Kiasyd); once each combat during
     * {@link GameWindow#CANCEL_WINDOW}, may cancel an opposing grapple card as played without its
     * cost paid, committing the bearer's initial strike this round to Joumlon's Axe.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder joumlonsAxe(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                    if (amount <= 0) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    DamageType type = opp != null && hasClan(Clan.KIASYD).test(game, opp)
                            ? DamageType.AGGRAVATED
                            : DamageType.NORMAL;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(oppId)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(source != null ? source.id() : null)
                            .damageType(type)
                            .initialAmount(amount)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Joumlon's Axe", 0, 0, true, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_grapple")
                        .name("Joumlon's Axe: Cancel Opposing Grapple Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) ->
                                canJoumlonsAxeCancelGrapple(game, provider, subject))
                        .evaluate((game, av) -> {
                            View axe = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (axe == null || subject == null || combat == null) {
                                return;
                            }
                            axe.markUsedInCombat("cancel_grapple");
                            if (combat.strikePass() == 0 && combat.declaredStrike(subject.id()).isEmpty()) {
                                combat.set(combat.isActingMinion(subject.id())
                                                ? Attributes.ACTING_COMMITTED_STRIKE_SOURCE
                                                : Attributes.DEFENDING_COMMITTED_STRIKE_SOURCE,
                                        axe.id());
                            }
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code Journal of Hrorsh} ({@code 101026}): unique Salubri equipment with burn option
     * (0 cost); adds 1 counter after this Salubri performs a successful action (excluding its own
     * equip action per {@code [LSJ 20100207-2]}); burns counters if moved; out-of-action ability to
     * remove the ready Salubri bearer from the game and move the counters to controller's pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder journalOfHrorsh(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Journal of Hrorsh", 0, 0, true, false, true, CLAN_SALUBRI,
                        vampireOfClan(Clan.SALUBRI),
                        (game, action) -> action.sourceCard().ifPresent(j -> {
                            j.set(Attributes.COUNTERS, 0);
                            j.set(JOURNAL_OF_HRORSH_LAST_HOST, action.actingMinionId());
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":action_counter")
                        .name("Journal of Hrorsh: Add Counter on Successful Action")
                        .onActionResolved()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> {
                            if (context.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            View journal = trigger.source(game)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, v))
                                    .orElse(null);
                            if (journal == null) {
                                return;
                            }
                            ActionView action = context.actionViewId()
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElse(null);
                            if (action == null) {
                                return;
                            }
                            // [LSJ 20100207-2]: Equipping Journal of Hrorsh does not put a counter on it
                            if (action.sourceCard().map(sc -> journal.id().equals(sc.id())).orElse(false)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            if (actor != null && isAttachedTo(journal, actor)
                                    && isVampire().test(game, actor)
                                    && hasClan(Clan.SALUBRI).test(game, actor)) {
                                journal.set(Attributes.COUNTERS, journal.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            }
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_counters_on_move")
                        .name("Journal of Hrorsh: Burn Counters When Moved")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(journal ->
                                syncHostTrackedCounters(journal, JOURNAL_OF_HRORSH_LAST_HOST, Attributes.COUNTERS))))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_on_leave_play")
                        .name("Journal of Hrorsh: Clear Counters on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(journal -> {
                            journal.set(Attributes.COUNTERS, 0);
                            journal.set(JOURNAL_OF_HRORSH_LAST_HOST, (UUID) null);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_for_pool")
                        .name("Journal of Hrorsh: Remove Ready Salubri from Game for Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || game.view().currentAction().isPresent()
                                    || game.view().currentCombat().isPresent()
                                    || game.view().currentGameAction().isPresent()
                                    || !notInInterruptWindow().test(game, subject)
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                return false;
                            }
                            return provider.attachedTo()
                                    .filter(bearer -> isReady().test(game, bearer)
                                            && isVampire().test(game, bearer)
                                            && hasClan(Clan.SALUBRI).test(game, bearer)
                                            && !bearer.booleanValue(
                                            Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value())
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(journal -> {
                            View bearer = journal.attachedTo().orElse(null);
                            if (bearer == null || !isReady().test(game, bearer)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(journal.controllerId());
                            int counters = journal.optionalInteger(Attributes.COUNTERS, 0);
                            journal.set(Attributes.COUNTERS, 0);
                            if (ctrl != null && counters > 0) {
                                ctrl.set(Attributes.POOL, ctrl.pool() + counters);
                            }
                            for (View att : List.copyOf(bearer.attachedViews())) {
                                StandardGameActions.burnPermanentToAshHeap(game, att);
                            }
                            bearer.moveTo(Region.REMOVED);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // Part B: 15 Substantive Slice 2 Remediations
    // =========================================================================

    /**
     * Builds {@code Cooler} ({@code 100422}): cost 1 pool; initializes 4 blood counters upon
     * entering play (standard or non-standard); during your unlock phase when bearer is ready,
     * move 1 blood to bearer; burns whenever counters reach 0.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cooler(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Cooler", 1, 0, false, false, false, null, isMinion(),
                        (game, action) -> action.sourceCard().ifPresent(EquipmentShard1StubHelpersDtoK::initCooler))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_play_init")
                        .name("Cooler: Initialize 4 Blood Counters on Enter Play")
                        .onCardEnterPlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(EquipmentShard1StubHelpersDtoK::initCooler)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_empty")
                        .name("Cooler: Burn When Out of Counters")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(c -> c.isInPlay()
                                        && c.optionalBoolean(COOLER_INITIALIZED, false)
                                        && c.optionalInteger(Attributes.BLOOD, 0) <= 0)
                                .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                        .name("Cooler: Reset Initialization on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(c -> {
                            c.set(COOLER_INITIALIZED, false);
                            c.set(Attributes.BLOOD, 0);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Cooler: Move 1 Blood to Bearer")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                && game.view().currentGameAction().isEmpty()
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.isUsedThisTurn()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int counters = card.optionalInteger(Attributes.BLOOD, 0);
                            if (counters <= 0) {
                                return;
                            }
                            card.markUsedThisTurn();
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1));
                            int remaining = counters - 1;
                            card.set(Attributes.BLOOD, remaining);
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        })));
    }

    /**
     * Builds {@code Dartmoor, England} ({@code 100499}): cost 2 blood, unique equipment-location;
     * any minion may equip it; vampire bearer gets {@code +1} stealth on actions requiring
     * Animalism ({@code [ani]}) or Protean ({@code [pro]}) based on {@code action.effectDisciplines()}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dartmoorEngland(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Dartmoor, England", 0, 2, true, true, false, null, isMinion(), null)
                .attributeEffect(
                        Attributes.STEALTH,
                        1,
                        host -> host != null
                                && isVampire().test(host.game(), host)
                                && host.game().view().currentAction()
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .map(a -> ActionModifier.actionCardRequiresDiscipline(
                                        host.game(), a, Disciplines.ANIMALISM)
                                        || ActionModifier.actionCardRequiresDiscipline(
                                        host.game(), a, Disciplines.PROTEAN))
                                .orElse(false));
    }

    /**
     * Builds {@code Drum of Xipe Totec} ({@code 100591}): cost 2 pool, unique equipment; vampire
     * bearer gets superior Celerity ({@code [CEL]}) and 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder drumOfXipeTotec(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Drum of Xipe Totec", 2, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.CELERITY, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combat, minion, source) -> isVampire().test(game, minion))
                                .build()));
    }

    /**
     * Builds {@code Enchanted Marionette} ({@code 100641}): cost 3 pool, unique Malkavian antitribu
     * equipment; Malkavian antitribu vampire bearer gets {@code +1} bleed and {@code +1} stealth
     * during bleed actions ({@code [ANK 20180719-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enchantedMarionette(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Enchanted Marionette", 3, 0, true, false, false, CLAN_MALKAVIAN_ANTI,
                        vampireOfClan(Clan.MALKAVIAN_ANTITRIBU), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null
                                && isVampire().test(host.game(), host)
                                && hasClan(Clan.MALKAVIAN_ANTITRIBU).test(host.game(), host))
                .attributeEffect(Attributes.STEALTH, 1,
                        host -> host != null
                                && isVampire().test(host.game(), host)
                                && hasClan(Clan.MALKAVIAN_ANTITRIBU).test(host.game(), host)
                                && host.game().view().currentAction()
                                .filter(a -> a.actionKind() == ActionKind.BLEED)
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .isPresent());
    }

    /**
     * Builds {@code Enhanced Coagulant} ({@code 102238}): cost 1 pool weapon; cannot strike allies
     * ({@code [ANK 20220818]}); strike deals 3 unpreventable damage and (only if not dodged,
     * {@code [ANK 20220923]}) attaches to the opposing vampire as a typeless penalty adding
     * {@code +1} blood cost per copy on cards requiring a Discipline until that vampire
     * successfully hunts.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder enhancedCoagulant(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Enhanced Coagulant", 1, 0, false, false, false, null, isMinion(), null)
                .subtype("Weapon")
                .trigger(enhancedCoagulantHuntCleanupTrigger())
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                        if (source == null || !source.id().equals(candidate.weaponCardId())) {
                            return Optional.empty();
                        }
                        UUID oppId = combat.opposingMinionId(striker.id());
                        if (oppId != null && game.hasView(oppId) && !isVampire().test(game, game.getView(oppId))) {
                            return Optional.of("Enhanced Coagulant cannot be used against a non-vampire");
                        }
                        return Optional.empty();
                    }
                })
                .weapon(WeaponDefinition.builder(
                        StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CombatRange.CLOSE)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(striker.id());
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.MINION)
                                            .sourceEntityId(striker.id())
                                            .sourceCardId(id)
                                            .weaponEntityId(source != null ? source.id() : null)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(3)
                                            .unpreventable(true)
                                            .build());
                                    if (source != null && oppId != null && game.hasView(oppId)) {
                                        View opposingMinion = game.getView(oppId);
                                        if (isVampire().test(game, opposingMinion)) {
                                            source.attachedTo().ifPresent(oldHost -> oldHost.detachView(source));
                                            source.set(Attributes.CONTROLLER, opposingMinion.controllerId());
                                            source.set(Attributes.COAGULANT_PENALTY, true);
                                            opposingMinion.attachView(source);
                                            game.reconcile();
                                        }
                                    }
                                })
                                .build()))
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.payingMinion() == null || context.card() == null
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)
                                || !source.optionalBoolean(Attributes.COAGULANT_PENALTY, false)
                                || !isAttachedTo(source, context.payingMinion())) {
                            return CostDelta.ZERO;
                        }
                        boolean requiresDiscipline = Disciplines.ALL.stream()
                                .anyMatch(d -> context.card().get(d) != null);
                        return requiresDiscipline ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                });
    }

    /**
     * Builds {@code Flak Jacket} ({@code 100739}): cost 1 pool; prevents 1 normal or aggravated
     * damage from any source once each combat via {@link DamagePreventionSpec}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flakJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Flak Jacket", 1, 0, false, false, false, null, isMinion(), null)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder(id + ":prevent")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Flaming Candle} ({@code 100743}): 0 cost equipment; only one Flaming Candle
     * may be played or equipped in a game (tracked on play/equip without scanning Ash Heap or
     * in-play cards per {@code [LSJ 20060209]}); bearer may burn 1 blood and Flaming Candle as
     * action is announced to make it unblockable by vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flamingCandle(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Flaming Candle")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .onBlocked((game, action, blocker) ->
                                        markFlamingCandlePlayed(game, action.actingPlayer()))
                                .resolveAction((game, action) -> {
                                    markFlamingCandlePlayed(game, action.actingPlayer());
                                    StandardGameActions.resolveAttachCard(game, action, 0, 0, 0, null);
                                }))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && !hasFlamingCandleBeenPlayed(game)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":track_nonstandard_equip")
                        .name("Flaming Candle: Track Non-Standard Equip")
                        .onCardEnterPlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> {
                            boolean equipContext = game.view().currentAction()
                                    .map(EquipmentShard1StubHelpersDtoK::isEquipActionContext)
                                    .orElse(false);
                            if (equipContext) {
                                trigger.source(game).ifPresent(c ->
                                        markFlamingCandlePlayed(game, game.view().player(c.controllerId())));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unblockable")
                        .name("Flaming Candle: Burn for Unblockable by Vampires")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> isVampire().test(game, blocker)))
                        .assignable(isVampire())
                        .usable(allOf(
                                isActingMinion(),
                                inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                                canPayBlood(1)))
                        .usable(LibraryCardSupport::isAttachedReadyBearer)
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(vampire -> {
                                StandardGameActions.payBlood(vampire, 1);
                                av.provider().ifPresent(candle ->
                                        StandardGameActions.burnPermanentToAshHeap(game, candle));
                            });
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "unblockable by vampires");
                        }));
    }

    /**
     * Builds {@code Guarded Rubrics} ({@code 100865}): cost 1 pool, unique equipment requiring a
     * ready Black Hand vampire; bearer may bleed at {@code +2} bleed as a directed action costing
     * 1 blood via {@code PAY_COST}; while bearer is ready, Gehenna cards cost 1 additional pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guardedRubrics(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> blackHandVamp = allOf(isVampire(), isBlackHand());
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Guarded Rubrics", 1, 0, true, false, false, null, blackHandVamp, null)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.card() == null
                                || !Boolean.parseBoolean(context.card().get(Card.GEHENNA))
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        boolean readyBearer = source.attachedTo()
                                .filter(b -> isReady().test(context.game(), b)
                                        && !b.booleanValue(
                                        Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value())
                                .isPresent();
                        return readyBearer ? CostDelta.pool(1) : CostDelta.ZERO;
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Guarded Rubrics: Bleed (+2 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .variableBloodCost((g, a) -> 1)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && readyWithBlood(1).test(game, subject)));
    }

    /**
     * Builds {@code Hand of Conrad} ({@code 100882}): cost 1 pool, unique equipment; vampire
     * bearer gets superior Potence ({@code [POT]}) and may move a vampire from controller's ash
     * heap to uncontrolled region as an action ({@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder handOfConrad(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Hand of Conrad", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_vampire")
                        .name("Hand of Conrad: Move Vampire from Ash Heap to Uncontrolled")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    UUID actingPlayerId = action.actingPlayerId();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.ASH_HEAP
                                                    && Objects.equals(actingPlayerId, vamp.ownerId())
                                                    && vamp.optionalCard().map(Card::isVampire).orElse(false))
                                            .ifPresent(vamp -> {
                                                vamp.set(Attributes.BLOOD, 0);
                                                vamp.set(Attributes.LOCKED, false);
                                                vamp.set(Attributes.CONTROLLER, actingPlayerId);
                                                vamp.moveTo(Region.UNCONTROLLED);
                                                action.actingPlayer().reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire from your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && !ashHeapVampireIds(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Hawg} ({@code 100898}): vehicle (0 cost, max 1 vehicle) granting an optional
     * press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hawg(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Hawg", 0, null)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Heart of Nizchetus} ({@code 100903}): cost 1 pool, unique equipment; once per
     * turn during your unlock phase while bearer is ready, draw up to 3 cards via the unified draw
     * pipeline and then place that many cards from hand on the bottom of your library (clearing
     * pending bottom count if Heart leaves play or becomes contested/suppressed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heartOfNizchetus(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Heart of Nizchetus", 1, 0, true, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("Heart of Nizchetus: Draw up to 3 Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !subject.id().equals(game.view().activePlayerId())
                                    || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                                    || game.view().currentGameAction().isPresent()
                                    || provider.isUsedThisTurn()) {
                                return false;
                            }
                            View bearer = provider.attachedTo().orElse(null);
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer)) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            return ctrl != null
                                    && ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) == 0
                                    && !ctrl.library().isEmpty();
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many cards to draw with Heart of Nizchetus")
                                .min(1)
                                .max(av -> Math.min(3, av.game().view().player(av.controllerId()).library().size()))
                                .unit("cards")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            int requested = Math.min(
                                    av.optionalInteger(Attributes.AMOUNT, 1),
                                    ctrl.library().size());
                            if (requested <= 0) {
                                return;
                            }
                            provider.markUsedThisTurn();
                            ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, requested);
                            GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), requested);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bottom")
                        .name("Heart of Nizchetus: Put Card on Bottom of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || !subject.id().equals(game.view().activePlayerId())
                                    || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            return ctrl != null
                                    && ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0
                                    && !ctrl.hand().isEmpty();
                        })
                        .mandatory((game, subject) -> subject instanceof PlayerView p
                                && p.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0
                                && !p.hand().isEmpty())
                        .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            View card = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                            int nextIndex = ctrl.library().stream()
                                    .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                                    .max()
                                    .orElse(-1) + 1;
                            card.set(Attributes.INDEX, nextIndex);
                            card.moveTo(Region.LIBRARY);
                            int remaining = Math.max(0,
                                    ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) - 1);
                            ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, remaining);
                            reindexHand(ctrl);
                            ctrl.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_pending_on_leave")
                        .name("Heart of Nizchetus: Clear Pending Bottom on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(heart ->
                                clearHeartPendingBottom(game, heart))))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_pending_on_invalid_state")
                        .name("Heart of Nizchetus: Prevent Pending Bottom Soft-Lock")
                        .onStateCheck()
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(heart -> {
                            boolean invalid = !heart.isInPlay()
                                    || heart.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, heart)
                                    || game.view().phase() != Phase.UNLOCK;
                            if (invalid) {
                                clearHeartPendingBottom(game, heart);
                            }
                        })));
    }

    /**
     * Builds {@code Helicopter} ({@code 100909}): cost 3 pool vehicle; locks when equipped
     * (including non-standard equip actions such as {@code Magic of the Smith} per
     * {@code [LSJ 20100119]}); after resolving a successful action, locked bearer may lock
     * Helicopter to unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder helicopter(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Helicopter", 3,
                (game, action) -> action.sourceCard().ifPresent(card -> card.set(Attributes.LOCKED, true)))
                .trigger(TriggerDefinitionBuilder.create(id + ":lock_on_nonstandard_equip")
                        .name("Helicopter: Lock When Equipped via Non-Standard Equip")
                        .onCardEnterPlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, context) -> {
                            boolean equipContext = game.view().currentAction()
                                    .map(EquipmentShard1StubHelpersDtoK::isEquipActionContext)
                                    .orElse(false);
                            if (equipContext) {
                                trigger.source(game).ifPresent(card -> card.set(Attributes.LOCKED, true));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Helicopter: Lock to Unlock After Successful Action")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> action.actingMinion().set(Attributes.LOCKED, false)))
                        .assignable(isMinion())
                        .usable((game, provider, subject) ->
                                LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && subject.optionalBoolean(Attributes.LOCKED, false)
                                        && game.view().currentAction()
                                        .filter(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Inveraray, Scotland} ({@code 101002}): cost 1 blood, unique equipment-location;
     * any minion may equip it; vampire bearer may move 1 blood to this card as an action (max 3)
     * and gets {@code +X} bleed where X is the blood on this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inverarayScotland(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Inveraray, Scotland", 0, 1, true, true, false, null, isMinion(), null)
                .attributeEffect(new AttributeEffect() {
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
                        if (host == null || !isVampire().test(host.game(), host)) {
                            return current;
                        }
                        int bonus = host.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(host.game(), a)
                                        && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                .sum();
                        if (bonus <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + bonus), "Inveraray, Scotland (+" + bonus + " bleed)");
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Inveraray, Scotland: Move 1 Blood to Location")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    findAttachedEquipmentOnActor(game, action, id).ifPresent(loc -> {
                                        int current = loc.optionalInteger(Attributes.BLOOD, 0);
                                        if (current < 3 && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                            StandardGameActions.payBlood(actor, 1);
                                            loc.set(Attributes.BLOOD, current + 1);
                                        }
                                    });
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && readyWithBlood(1).test(game, subject)
                                        && provider.optionalInteger(Attributes.BLOOD, 0) < 3));
    }

    /**
     * Builds {@code IR Goggles} ({@code 101007}): electronic equipment (0 cost) granting 1 optional
     * maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder irGoggles(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "IR Goggles", 0, 0, false, false, false, null, isMinion(), null)
                .electronic()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Karavalanisha Vrana} ({@code 101033}): cost 2 pool, unique Ravnos equipment;
     * bearer may add 2 blood to a younger Ravnos in controller's uncontrolled region as a
     * {@code +1} stealth Ravnos-required action costing 1 blood via {@code PAY_COST}; cards
     * requiring Chimerstry cost this Ravnos 1 fewer blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder karavalanishaVrana(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Karavalanisha Vrana", 2, 0, true, false, false, CLAN_RAVNOS,
                        vampireOfClan(Clan.RAVNOS), null)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.card() == null || context.payingMinion() == null
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        View payer = context.payingMinion();
                        if (!isAttachedTo(source, payer)
                                || !isVampire().test(context.game(), payer)
                                || !hasClan(Clan.RAVNOS).test(context.game(), payer)
                                || payer.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                                || isEquipmentForbiddenInActiveCombat(context.game(), payer.id())
                                || context.card().get(Disciplines.CHIMERSTRY) == null) {
                            return CostDelta.ZERO;
                        }
                        return CostDelta.blood(-1);
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Karavalanisha Vrana: Add 2 Blood to Younger Uncontrolled Ravnos")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(CLAN_RAVNOS)
                                .variableBloodCost((g, a) -> 1)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.UNCONTROLLED
                                                    && Objects.equals(action.actingPlayerId(), unc.controllerId())
                                                    && unc.optionalCard().map(Card::isVampire).orElse(false)
                                                    && hasClan(Clan.RAVNOS).test(game, unc)
                                                    && LibraryCardSupport.isYoungerVampire(game, unc, actor))
                                            .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                    unc.optionalInteger(Attributes.BLOOD, 0) + 2));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger Ravnos in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> LibraryCardSupport.youngerUncontrolledClanIds(
                                        av.game(), av.subject().orElse(null), CLAN_RAVNOS))
                                .build())
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && readyWithBlood(1).test(game, subject)
                                        && !LibraryCardSupport.youngerUncontrolledClanIds(
                                        game, subject, CLAN_RAVNOS).isEmpty()));
    }

    // =========================================================================
    // Private Card-Specific & Shared Helpers
    // =========================================================================

    private static void initCooler(View card) {
        if (card != null && !card.optionalBoolean(COOLER_INITIALIZED, false)) {
            card.set(Attributes.BLOOD, 4);
            card.set(COOLER_INITIALIZED, true);
        }
    }

    private static boolean isAttachedTo(View card, View host) {
        return card != null && host != null
                && card.optionalId(Attributes.ATTACHED_TO).map(host.id()::equals).orElse(false);
    }

    private static Optional<View> resolveSourceCard(Game game, CombatEffectView eff) {
        if (game == null || eff == null) {
            return Optional.empty();
        }
        return eff.sourceCardId().filter(game::hasView).map(game::getView);
    }

    private static void syncHostTrackedCounters(View card, String lastHostAttr, String counterAttr) {
        if (card == null || !card.isInPlay()) {
            return;
        }
        UUID currentHost = card.attachedToId().orElse(null);
        UUID lastHost = card.optionalId(lastHostAttr).orElse(null);
        if (lastHost != null && !Objects.equals(lastHost, currentHost)) {
            card.set(counterAttr, 0);
        }
        card.set(lastHostAttr, currentHost);
    }

    private static boolean isTrueFaithOrImbued(Game game, View minion) {
        if (game == null || minion == null) {
            return false;
        }
        if (isImbued().test(game, minion) || hasTrait("trueFaith").test(game, minion)) {
            return true;
        }
        return minion.attachedViews().stream()
                .anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v)
                        && CARD_TRUE_FAITH.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static BiPredicate<Game, View> hasAttachedHaven() {
        return (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && v.optionalCard().map(c -> c.hasSubtype(SUBTYPE_HAVEN)).orElse(false));
    }

    private static void resolveDaggerStrike(
            Game game,
            CombatView combat,
            View striker,
            View weapon,
            DeclaredStrike opposing,
            int bonusDamage,
            boolean thrownRanged) {
        if (thrownRanged && weapon != null) {
            weapon.set(DAGGER_THROWN_HOST, striker.id());
        }
        if (opposing.kind() == StrikeKind.DODGE) {
            if (thrownRanged && weapon != null) {
                moveThrownDaggerOutOfPlayIfPending(game, weapon);
            }
            return;
        }
        int amount = Math.max(0, combat.effectiveStrength(striker.id()) + bonusDamage);
        if (amount <= 0) {
            if (thrownRanged && weapon != null) {
                moveThrownDaggerOutOfPlayIfPending(game, weapon);
            }
            return;
        }
        UUID oppId = combat.opposingMinionId(striker.id());
        View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
        DamageType type = opp != null && hasClan(Clan.KIASYD).test(game, opp)
                ? DamageType.AGGRAVATED
                : DamageType.NORMAL;
        int packetId = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(packetId)
                .targetMinionId(oppId)
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(striker.id())
                .sourceCardId(CARD_DAGGER)
                .weaponEntityId(weapon != null ? weapon.id() : null)
                .damageType(type)
                .initialAmount(amount)
                .build());
        if (weapon != null) {
            weapon.set(DAGGER_PENDING_PACKET_ID, packetId);
            weapon.set(DAGGER_PENDING_INITIAL, amount);
            weapon.set(DAGGER_PENDING_TARGET, oppId);
            weapon.set(DAGGER_PENDING_COMBAT_ID, combat.id());
        }
    }

    private static void checkDaggerPreventedInPendingPackets(Game game, View weapon) {
        int packetId = weapon.optionalInteger(DAGGER_PENDING_PACKET_ID, -1);
        if (packetId < 0) {
            return;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !Optional.of(combat.id()).equals(weapon.optionalId(DAGGER_PENDING_COMBAT_ID))) {
            return;
        }
        boolean prevented = combat.pendingDamagePackets().stream()
                .anyMatch(p -> p.packetId() == packetId && p.preventedAmount() > 0);
        if (prevented) {
            burnPreventedDagger(game, weapon);
        }
    }

    private static void checkDaggerDamageInflicted(
            Game game, CombatView combat, View weapon, UUID victimId, int opposingStrikeDamage) {
        int expected = weapon.optionalInteger(DAGGER_PENDING_INITIAL, 0);
        if (expected <= 0
                || !Optional.of(combat.id()).equals(weapon.optionalId(DAGGER_PENDING_COMBAT_ID))
                || !Optional.of(victimId).equals(weapon.optionalId(DAGGER_PENDING_TARGET))) {
            return;
        }
        if (opposingStrikeDamage < expected) {
            burnPreventedDagger(game, weapon);
        } else {
            clearDaggerPendingWatch(weapon);
            moveThrownDaggerOutOfPlayIfPending(game, weapon);
        }
    }

    private static void checkDaggerFullPreventionOnRoundEnd(Game game, CombatView combat, View weapon) {
        int expected = weapon.optionalInteger(DAGGER_PENDING_INITIAL, 0);
        if (expected > 0 && Optional.of(combat.id()).equals(weapon.optionalId(DAGGER_PENDING_COMBAT_ID))) {
            burnPreventedDagger(game, weapon);
        }
    }

    private static void burnPreventedDagger(Game game, View weapon) {
        clearDaggerPendingWatch(weapon);
        weapon.set(DAGGER_THROWN_HOST, (UUID) null);
        if (weapon.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            StandardGameActions.burnPermanentToAshHeap(game, weapon);
        }
    }

    private static void clearDaggerPendingWatch(View weapon) {
        weapon.set(DAGGER_PENDING_PACKET_ID, -1);
        weapon.set(DAGGER_PENDING_INITIAL, 0);
        weapon.set(DAGGER_PENDING_TARGET, (UUID) null);
        weapon.set(DAGGER_PENDING_COMBAT_ID, (UUID) null);
    }

    private static void moveThrownDaggerOutOfPlayIfPending(Game game, View weapon) {
        if (weapon == null || weapon.optionalId(DAGGER_THROWN_HOST).isEmpty() || !weapon.isInPlay()) {
            return;
        }
        weapon.attachedTo().ifPresent(host -> {
            host.detachView(weapon);
            host.reconcile();
        });
        weapon.moveTo(Region.REMOVED);
        game.reconcile();
    }

    private static void returnThrownDaggerIfPending(Game game, View weapon) {
        UUID hostId = weapon != null ? weapon.optionalId(DAGGER_THROWN_HOST).orElse(null) : null;
        if (weapon == null || hostId == null) {
            return;
        }
        weapon.set(DAGGER_THROWN_HOST, (UUID) null);
        if (weapon.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
            return;
        }
        if (game.hasView(hostId)) {
            View host = game.getView(hostId);
            if (host.isInPlay()) {
                weapon.set(Attributes.CONTROLLER, host.controllerId());
                weapon.moveTo(Region.IN_PLAY);
                host.attachView(weapon);
                game.reconcile();
                return;
            }
        }
        StandardGameActions.burnPermanentToAshHeap(game, weapon);
    }

    private static void armDaggerFetchIfEligible(Game game, View dagger) {
        if (dagger == null || !dagger.isInPlay()
                || dagger.optionalBoolean(DAGGER_FETCH_HANDLED, false)) {
            return;
        }
        dagger.set(DAGGER_FETCH_HANDLED, true);
        if (!otherDaggerCandidates(game, dagger.controllerId(), dagger.id()).isEmpty()) {
            dagger.set(DAGGER_FETCH_PENDING, true);
        }
    }

    private static List<UUID> otherDaggerCandidates(Game game, UUID playerId, UUID excludeId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (CardView cv : player.hand()) {
            if (!cv.id().equals(excludeId)
                    && CARD_DAGGER.equals(cv.optionalString(Attributes.CARD_ID).orElse(null))) {
                result.add(cv.id());
            }
        }
        for (CardView cv : player.ashHeap()) {
            if (!cv.id().equals(excludeId)
                    && CARD_DAGGER.equals(cv.optionalString(Attributes.CARD_ID).orElse(null))) {
                result.add(cv.id());
            }
        }
        return result;
    }

    private static Optional<View> findStoredCard(Game game, View holder, String attrKey) {
        if (game == null || holder == null) {
            return Optional.empty();
        }
        return holder.optionalId(attrKey)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED);
    }

    private static void burnStoredCardOnLeavePlay(Game game, View holder, String attrKey) {
        findStoredCard(game, holder, attrKey).ifPresent(stored -> {
            holder.set(attrKey, (UUID) null);
            stored.set(Attributes.ATTACHED_TO, (UUID) null);
            StandardGameActions.burnPermanentToAshHeap(game, stored);
        });
    }

    private static boolean isNonLocationEquipmentCard(View view) {
        return view != null && view.optionalCard()
                .map(c -> EquipmentCardHelpers.EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE)) && !c.isLocation())
                .orElse(false);
    }

    private static List<UUID> handNonLocationEquipmentIds(PlayerView player) {
        if (player == null) {
            return List.of();
        }
        return player.hand().stream()
                .filter(EquipmentShard1StubHelpersDtoK::isNonLocationEquipmentCard)
                .map(View::id)
                .toList();
    }

    private static boolean cannotBearEquipment(View minion) {
        return minion == null
                || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || minion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || "102326".equals(minion.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static boolean canMinionEquipStoredEquipment(Game game, View subject, View stored) {
        Card card = stored.optionalCard().orElse(null);
        if (card == null) {
            return false;
        }
        if (card.isVehicle() && hasAttachedVehicle().test(game, subject)) {
            return false;
        }
        if (card.hasSubtype(SUBTYPE_HAVEN) && hasAttachedHaven().test(game, subject)) {
            return false;
        }
        boolean assignable = CardRequirements.evaluateWithPlayAsVampire(
                game, subject, card.id(), GameActionType.ACTION, () -> {
                    List<String> gaIds = card.gameActionIds();
                    if (gaIds.isEmpty()) {
                        return isMinion().test(game, subject);
                    }
                    return gaIds.stream()
                            .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                            .filter(Objects::nonNull)
                            .filter(ga -> ga.type() == GameActionType.ACTION)
                            .anyMatch(ga -> ga.isAssignable(game, subject));
                });
        if (!assignable) {
            return false;
        }
        return canAffordCardCost(game, subject, card, stored, GameActionType.ACTION);
    }

    private static Optional<View> findTruckStoredCardForAction(Game game, ActionView action) {
        return resolveProviderFromAction(game, action, "100520")
                .flatMap(truck -> findStoredCard(game, truck, DELIVERY_TRUCK_STORED_CARD));
    }

    private static GameActionDefinitionBuilder inscriptionEquipAction(String id, boolean superior) {
        String level = superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR;
        BiPredicate<Game, View> discReq = superior ? vampireWithSuperior("tha") : vampireWith("tha");
        return GameActionDefinitionBuilder.create(id + (superior ? ":sup" : ":inf"))
                .name("Inscription [" + (superior ? "THA" : "tha") + "]")
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed((game, action) -> {
                            UUID targetId = action.targetMinionId().orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return false;
                            }
                            return !Objects.equals(
                                    action.actingPlayerId(),
                                    game.getView(targetId).optionalId(Attributes.CONTROLLER).orElse(null));
                        })
                        .variableBloodCost((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .flatMap(View::optionalCard)
                                .map(c -> cardCostInt(c, Card.BLOOD_COST))
                                .orElse(0))
                        .variablePoolCost((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .flatMap(View::optionalCard)
                                .map(c -> cardCostInt(c, Card.POOL_COST))
                                .orElse(0))
                        .resolveAction((game, action) -> {
                            View inscription = action.sourceCard().orElse(null);
                            View targetVamp = action.targetMinionId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isReady().test(game, v) && isVampire().test(game, v))
                                    .orElse(null);
                            View inscribedCard = action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .orElse(null);
                            if (inscription == null || targetVamp == null || inscribedCard == null
                                    || cannotBearEquipment(targetVamp)) {
                                if (inscription != null) {
                                    StandardGameActions.burnPermanentToAshHeap(game, inscription);
                                }
                                return;
                            }
                            inscription.setEffectLevel(level);
                            inscription.set(Attributes.CONTROLLER, targetVamp.controllerId());
                            inscription.moveTo(Region.IN_PLAY);
                            targetVamp.attachView(inscription);
                            inscribedCard.moveTo(Region.REMOVED);
                            inscribedCard.set(Attributes.ATTACHED_TO, inscription.id());
                            inscription.set(INSCRIPTION_STORED_CARD, inscribedCard.id());
                            PlayerView actingPlayer = action.actingPlayer();
                            reindexHand(actingPlayer);
                            actingPlayer.reconcile();
                            if (!Objects.equals(actingPlayer.id(), targetVamp.controllerId())) {
                                game.view().player(targetVamp.controllerId()).reconcile();
                            }
                            game.reconcile();
                            GameEventHandler.enqueueDrawToHandSize(game, actingPlayer.id());
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a ready vampire to receive Inscription")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> readyVampireIds(av.game()))
                        .build())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card requiring Blood Sorcery from your hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .candidates(av -> affordableHandThaCards(av.game(), av.subject().orElse(null)))
                        .build())
                .assignable(discReq)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> !readyVampireIds(game).isEmpty()
                                && !affordableHandThaCards(game, subject).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static List<UUID> readyVampireIds(Game game) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> affordableHandThaCards(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(actor.controllerId());
        if (ctrl == null) {
            return List.of();
        }
        return ctrl.hand().stream()
                .filter(cv -> cv.optionalCard()
                        .filter(c -> c.get(Disciplines.THAUMATURGY) != null
                                && !"100989".equals(c.id()))
                        .map(c -> canAffordCardCost(game, actor, c, cv, GameActionType.ACTION))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static Optional<GameActionDefinition> findInscribedMode(
            Game game, View inscription, View subject, GameActionType expectedType) {
        View stored = findStoredCard(game, inscription, INSCRIPTION_STORED_CARD).orElse(null);
        if (stored == null || stored.optionalCard().isEmpty()) {
            return Optional.empty();
        }
        Card card = stored.optionalCard().get();
        boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(inscription.effectLevel().orElse(null));
        String expectedLevel = superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR;
        DisciplineLevel tempLevel = superior ? DisciplineLevel.SUPERIOR : DisciplineLevel.INFERIOR;
        String prevRaw = subject.get(Disciplines.THAUMATURGY);
        try {
            DisciplineLevel current = CardRequirements.effectiveDisciplineLevel(subject, Disciplines.THAUMATURGY);
            if (current == DisciplineLevel.NONE || (superior && current != DisciplineLevel.SUPERIOR)) {
                subject.set(Disciplines.THAUMATURGY, tempLevel);
            }
            for (String gaId : card.gameActionIds()) {
                GameActionDefinition ga = game.gameActionDefinitions().findById(gaId).orElse(null);
                if (ga == null || ga.type() != expectedType) {
                    continue;
                }
                String gaLevel = ga.effectLevel();
                if (gaLevel != null && !expectedLevel.equals(gaLevel)) {
                    continue;
                }
                if (ga.isAssignable(game, subject)) {
                    return Optional.of(ga);
                }
            }
            return Optional.empty();
        } finally {
            restoreRawAttribute(subject, Disciplines.THAUMATURGY, prevRaw);
        }
    }

    private static boolean isInscriptionStoredCardUsableInCombat(Game game, View provider, View subject) {
        if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())
                || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                || combat.isEquipmentForbidden(subject.id())) {
            return false;
        }
        return findInscribedMode(game, provider, subject, GameActionType.COMBAT)
                .flatMap(GameActionDefinition::combatEffectDefinition)
                .filter(ced -> ced.usableSteps().contains(combat.step()))
                .isPresent();
    }

    private static void executeInscribedCombatCard(Game game, GameActionView av) {
        View inscription = av.provider().orElse(null);
        View subject = av.subject().orElse(null);
        CombatView combat = game.view().currentCombat().orElse(null);
        if (inscription == null || subject == null || combat == null) {
            return;
        }
        View stored = findStoredCard(game, inscription, INSCRIPTION_STORED_CARD).orElse(null);
        GameActionDefinition ga = findInscribedMode(game, inscription, subject, GameActionType.COMBAT).orElse(null);
        CombatEffectDefinition ced = ga != null ? ga.combatEffectDefinition().orElse(null) : null;
        if (stored == null || ced == null) {
            return;
        }
        inscription.set(INSCRIPTION_STORED_CARD, (UUID) null);
        stored.set(Attributes.ATTACHED_TO, (UUID) null);
        StandardGameActions.burnPermanentToAshHeap(game, inscription);
        StandardGameActions.burnPermanentToAshHeap(game, stored);

        CombatEffectView.Builder eb = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(ced.id())
                .duration(ced.duration())
                .usesRemaining(ced.initialUses())
                .index(combat.nextEffectSequence())
                .subjectId(subject.id())
                .sourceCardId(stored.id());
        stored.optionalCard().ifPresent(c -> eb.cardId(c.id()));
        CombatEffectView created = eb.build();
        created.set(Attributes.PLAYED_ROUND, combat.round());
        combat.reconcile();
        ced.onAttach(game, combat, created);
        combat.recordImpulsePlay(subject.controllerId());
    }

    private static boolean isInscriptionStoredCardUsableAsActionEffect(
            Game game, View provider, View subject, GameActionType effectType) {
        if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null) {
            return false;
        }
        if (effectType == GameActionType.MODIFIER && !subject.id().equals(action.actingMinionId())) {
            return false;
        }
        if (effectType == GameActionType.REACTION
                && (game.view().currentWindow() != GameWindow.REACTION_WINDOW
                || !isReadyToReact().test(game, subject))) {
            return false;
        }
        return findInscribedMode(game, provider, subject, effectType)
                .flatMap(ga -> game.actionEffectDefinitions().findById(ga.id()))
                .isPresent();
    }

    private static void executeInscribedActionEffect(Game game, GameActionView av, GameActionType effectType) {
        View inscription = av.provider().orElse(null);
        View subject = av.subject().orElse(null);
        ActionView action = game.view().currentAction().orElse(null);
        if (inscription == null || subject == null || action == null) {
            return;
        }
        View stored = findStoredCard(game, inscription, INSCRIPTION_STORED_CARD).orElse(null);
        GameActionDefinition ga = findInscribedMode(game, inscription, subject, effectType).orElse(null);
        ActionEffectDefinition aed = ga != null
                ? game.actionEffectDefinitions().findById(ga.id()).orElse(null)
                : null;
        if (stored == null || aed == null) {
            return;
        }
        String level = inscription.effectLevel().orElse(Attributes.EFFECT_LEVEL_INFERIOR);
        inscription.set(INSCRIPTION_STORED_CARD, (UUID) null);
        stored.set(Attributes.ATTACHED_TO, (UUID) null);
        StandardGameActions.burnPermanentToAshHeap(game, inscription);
        StandardGameActions.burnPermanentToAshHeap(game, stored);

        ActionEffectView.Builder eb = ActionEffectView.builder(game)
                .actionId(action.id())
                .actionEffectDefinitionId(aed.id())
                .effectKind(effectType)
                .subjectId(subject.id())
                .effectPlayerId(subject.controllerId())
                .effectLevel(level)
                .blockAttempt(action.blockAttempt())
                .index(action.nextEffectSequence())
                .attribute(Attributes.SOURCE_CARD, stored.id());
        stored.optionalCard().ifPresent(c -> eb.cardId(c.id()));
        ActionEffectView created = eb.build();
        action.reconcile();
        aed.onAttach(game, action, created);
    }

    private static boolean isInscriptionStoredCardUsableAsAction(Game game, View provider, View subject) {
        if (!EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)) {
            return false;
        }
        return findInscribedMode(game, provider, subject, GameActionType.ACTION)
                .flatMap(ga -> game.actionDefinitions().findById(ga.id()))
                .isPresent();
    }

    private static void executeInscribedAction(Game game, ActionView action, String id) {
        View inscription = findAttachedEquipmentOnActor(game, action, id).orElse(null);
        View actor = action.actingMinion();
        if (inscription == null || actor == null) {
            return;
        }
        View stored = findStoredCard(game, inscription, INSCRIPTION_STORED_CARD).orElse(null);
        GameActionDefinition ga = findInscribedMode(game, inscription, actor, GameActionType.ACTION).orElse(null);
        ActionDefinition ad = ga != null ? game.actionDefinitions().findById(ga.id()).orElse(null) : null;
        if (stored == null || ad == null) {
            return;
        }
        inscription.set(INSCRIPTION_STORED_CARD, (UUID) null);
        stored.set(Attributes.ATTACHED_TO, (UUID) null);
        StandardGameActions.burnPermanentToAshHeap(game, inscription);
        StandardGameActions.burnPermanentToAshHeap(game, stored);
        ad.resolve(game, action);
    }

    private static boolean canJoumlonsAxeCancelGrapple(Game game, View provider, View subject) {
        if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())
                || combat.isWeaponForbidden(subject.id())
                || provider.isUsedInCombat("cancel_grapple")) {
            return false;
        }
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        if (!Objects.equals(oppId, currentGa.subjectId().orElse(null))) {
            return false;
        }
        boolean isGrapple = LibraryCardSupport.cancelWindowCard(currentGa)
                .map(Card::isGrapple)
                .orElse(false);
        if (!isGrapple) {
            return false;
        }
        if (combat.strikePass() == 0 && combat.declaredStrike(subject.id()).isEmpty()) {
            if (isEquipmentLockedUntilNextRound(combat, provider)) {
                return false;
            }
            if (combat.round() == 1 && Optional.of(provider.id()).equals(
                    combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON))) {
                return false;
            }
            return combat.committedStrikeSource(subject.id())
                    .map(provider.id()::equals)
                    .orElse(true);
        }
        return combat.hasUsedWeaponThisRound(provider.id())
                || combat.declaredStrike(subject.id())
                .map(d -> provider.id().equals(d.weaponCardId()))
                .orElse(false)
                || combat.lastDeclaredWeaponId(subject.id())
                .map(provider.id()::equals)
                .orElse(false);
    }

    private static boolean isEyeOfHazimelUpkeepPending(Game game, View provider, View subject) {
        return game != null && provider != null && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null
                && subject.id().equals(provider.controllerId())
                && subject.id().equals(game.view().activePlayerId())
                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                && game.view().currentGameAction().isEmpty()
                && !provider.isUsedThisTurn("upkeep");
    }

    private static void applyLockAndSkipNextUnlock(Game game, UUID minionId) {
        if (minionId == null || !game.hasView(minionId)) {
            return;
        }
        View minion = game.getView(minionId);
        if (minion.isInPlay() && isVampire().test(game, minion)) {
            minion.set(Attributes.LOCKED, true);
            minion.set(Attributes.SKIP_NEXT_UNLOCK, true);
        }
    }

    private static void markFlamingCandlePlayed(Game game, PlayerView player) {
        if (game != null) {
            game.view().set(Attributes.FLAMING_CANDLE_EQUIPPED, true);
        }
        if (player != null) {
            player.set(FLAMING_CANDLE_PLAYED, true);
        }
    }

    private static boolean hasFlamingCandleBeenPlayed(Game game) {
        if (game.view().optionalBoolean(Attributes.FLAMING_CANDLE_EQUIPPED, false)) {
            return true;
        }
        return game.view().players().stream()
                .anyMatch(p -> p.optionalBoolean(FLAMING_CANDLE_PLAYED, false));
    }

    private static void clearHeartPendingBottom(Game game, View heart) {
        PlayerView ctrl = game.view().player(heart.controllerId());
        if (ctrl != null && ctrl.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0) {
            ctrl.set(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0);
        }
    }

    private static boolean isEquipActionContext(ActionView action) {
        if (action == null) {
            return false;
        }
        if (action.actionKind() == ActionKind.EQUIP) {
            return true;
        }
        String srcCardId = action.sourceCard()
                .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                .orElse(null);
        return CARD_MAGIC_OF_THE_SMITH.equals(srcCardId)
                || CARD_GIFT_OF_BELLONA.equals(srcCardId)
                || CARD_CONCEALED_WEAPON.equals(srcCardId)
                || CARD_DISGUISED_WEAPON.equals(srcCardId);
    }

    private static boolean isEquipmentLockedUntilNextRound(CombatView combat, View equip) {
        if (combat == null || equip == null) {
            return false;
        }
        String stamp = combat.id() + ":" + combat.round();
        return stamp.equals(equip.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND).orElse(null));
    }

    private static boolean isEquipmentForbiddenInActiveCombat(Game game, UUID minionId) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(minionId) && c.isEquipmentForbidden(minionId))
                .isPresent();
    }

    private static boolean isEquipmentStillAttachedToActor(Game game, ActionView action, String cardId) {
        return findAttachedEquipmentOnActor(game, action, cardId).isPresent();
    }

    private static Optional<View> findAttachedEquipmentOnActor(Game game, ActionView action, String cardId) {
        View actor = action.actingMinion();
        if (actor == null || !isReady().test(game, actor)) {
            return Optional.empty();
        }
        Optional<View> directProvider = action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && LibraryCardSupport.isAttachedReadyBearer(game, v, actor));
        if (directProvider.isPresent()) {
            return directProvider;
        }
        return actor.attachedViews().stream()
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && LibraryCardSupport.isAttachedReadyBearer(game, v, actor))
                .findFirst();
    }

    private static Optional<View> resolveProviderFromAction(Game game, ActionView action, String cardId) {
        Optional<View> byAttr = action.optionalId(Attributes.SOURCE_CARD)
                .or(() -> action.optionalId(Attributes.PROVIDER))
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
        if (byAttr.isPresent()) {
            return byAttr;
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst();
    }

    private static List<UUID> preyControlledMinionIds(Game game, UUID playerId) {
        PlayerView player = game.view().player(playerId);
        PlayerView prey = player != null ? player.prey() : null;
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && preyId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherPlayerReadyMinionIds(Game game, UUID actingPlayerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && !Objects.equals(actingPlayerId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherReadyMinionIds(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !v.id().equals(actor.id())
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> ashHeapVampireIds(Game game, UUID playerId) {
        PlayerView player = game.view().player(playerId);
        if (player == null) {
            return List.of();
        }
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id)
                .toList();
    }

    private static int cardCostInt(Card card, String attr) {
        if (card == null) {
            return 0;
        }
        String raw = card.get(attr);
        if (raw == null || raw.isBlank() || "X".equalsIgnoreCase(raw.trim())) {
            return 0;
        }
        return Math.max(0, Conversions.toInteger(raw));
    }

    private static boolean canAffordCardCost(
            Game game, View actor, Card card, View cardView, GameActionType actionType) {
        PlayerView ctrl = game.view().player(actor.controllerId());
        int printedBlood = cardCostInt(card, Card.BLOOD_COST);
        int printedPool = cardCostInt(card, Card.POOL_COST);
        CardCostCalculator.EffectiveCost eff = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                game, card, cardView, actionType, actor, ctrl, null, printedBlood, printedPool, 0, 0));
        if (eff.bloodCost() > 0 && !canPayBlood(eff.bloodCost()).test(game, actor)) {
            return false;
        }
        return eff.poolCost() <= 0 || (ctrl != null && ctrl.pool() >= eff.poolCost());
    }

    private static void reindexHand(PlayerView player) {
        if (player == null) {
            return;
        }
        player.reconcile();
        List<CardView> hand = player.hand();
        for (int i = 0; i < hand.size(); i++) {
            hand.get(i).set(Attributes.INDEX, i);
        }
    }

    private static void restoreRawAttribute(View view, String key, String prevRaw) {
        if (prevRaw == null) {
            view.set(key, (String) null);
        } else {
            view.set(key, prevRaw);
        }
    }
}
