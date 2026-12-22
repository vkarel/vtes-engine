package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionContextCondition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawCause;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Factory methods and engine hooks for Equipment Shard 1 Slice 3 ({@code Kaymakli Fragment}
 * {@code 101035} through {@code Ruins of Villers Abbey, Belgium} {@code 101660}): all 23 Slice 3
 * stub implementations and all 14 substantive Slice 3 remediations.
 */
public final class EquipmentShard1StubHelpersKtoR {

    /** TriggerContext metadata key propagating {@link DrawContext#playedByActingMinion()} ({@code [PIB 20110718]}). */
    public static final String META_PLAYED_BY_ACTING_MINION = "playedByActingMinion";
    /** Attribute on {@code Kerrie} storing the host minion UUID while turned face down out of play. */
    public static final String KERRIE_SAVED_HOST_ID = "kerrieSavedHostId";
    /** Attribute on {@code Kerrie} storing the controller UUID while turned face down out of play. */
    public static final String KERRIE_SAVED_CONTROLLER_ID = "kerrieSavedControllerId";
    /** Attribute on {@code Kevlar Vest}'s combat effect locking the chosen {@code GUN}/{@code OTHER} branch. */
    public static final String KEVLAR_MODE = "kevlarPreventionMode";
    /** Attribute on {@code Learjet} counting pending optional extra draws after acting-minion replacements. */
    public static final String LEARJET_PENDING_EXTRA_DRAWS = "learjetPendingExtraDraws";
    /** Boolean flag on an aim card stored face up out of play on {@code Light Intensifying Goggles}. */
    public static final String GOGGLES_STORED_AIM_FLAG = "gogglesStoredAim";
    /** Boolean flag marking an aim card played from {@code Light Intensifying Goggles} for exile after play. */
    public static final String GOGGLES_USED_STORED_AIM = "gogglesUsedStoredAim";
    /** CSV of aim card UUIDs used by bearer eligible to move onto {@code Light Intensifying Goggles}. */
    public static final String GOGGLES_ELIGIBLE_AIM_CARDS = "gogglesEligibleAimCards";
    /** Attribute on {@code Living Wood Staff} storing conviction amount {@code X >= 0} paid on equip. */
    public static final String LIVING_WOOD_STAFF_X = "livingWoodStaffX";
    /** Attribute on {@code Lyndhurst Estate, New York} recording the referendum UUID already boosted. */
    public static final String LYNDHURST_USED_REFERENDUM_ID = "lyndhurstUsedReferendumId";
    /** Boolean flag on a {@code [ser]} card stored face down out of play on {@code Mokolé Blood}. */
    public static final String MOKOLE_BLOOD_STORED_FLAG = "mokoleBloodStored";
    /** Boolean flag on {@code Mokolé Blood} marking that its on-equip load completed. */
    public static final String MOKOLE_BLOOD_LOADED = "mokoleBloodLoaded";
    /** Attribute on {@code Monocle of Clarity} tracking the round in which its unlock-phase question was used. */
    public static final String MONOCLE_USED_ROUND = "monocleUsedRound";
    /** Attribute on {@code Monocle of Clarity} recording the last questioned Methuselah UUID. */
    public static final String MONOCLE_LAST_QUESTION_TARGET = "monocleLastQuestionTarget";
    /** Attribute on {@code Monocle of Clarity} recording the last truthful yes/no answer. */
    public static final String MONOCLE_LAST_ANSWER = "monocleLastAnswer";
    /** Attribute on {@code Palatial Estate} recording the round in which its master-phase blood gain resolved. */
    public static final String PALATIAL_ESTATE_USED_ROUND = "palatialEstateUsedRound";
    /** Attribute on {@code Phased Motion Detector} recording the action UUID for its once-per-action intercept. */
    public static final String PHASED_MOTION_TRIGGERED_ACTION_ID = "phasedMotionTriggeredActionId";
    /** Attribute on {@code Pier 13, Port of Baltimore} recording the round in which its influence equip was used. */
    public static final String PIER13_USED_ROUND = "pier13UsedRound";
    /** Attribute on {@code Poker} recording the active strike damage packet ID. */
    public static final String POKER_STRIKE_PACKET_ID = "pokerStrikePacketId";
    /** Attribute on {@code Poker} recording the combat UUID of the tracked strike packet. */
    public static final String POKER_STRIKE_COMBAT_ID = "pokerStrikeCombatId";
    /** Attribute on {@code Poker} recording the initial damage of the tracked strike packet. */
    public static final String POKER_STRIKE_INITIAL_AMOUNT = "pokerStrikeInitialAmount";
    /** Attribute on {@code Poker} accumulating damage prevented by cards requiring Fortitude. */
    public static final String POKER_FORTITUDE_PREVENTED_AMOUNT = "pokerFortitudePreventedAmount";
    /** Attribute on {@code Polaris Coach} recording the round in which its mandatory unlock upkeep resolved. */
    public static final String POLARIS_UPKEEP_ROUND = "polarisUpkeepRound";
    /** CSV on {@link CombatView} listing minion UUIDs forbidden from {@code [pro]}/{@code [vic]} by {@code Powder of Rigidity}. */
    public static final String POWDER_FORBID_PRO_VIC_MINIONS = "powderForbidProVicMinions";
    /** Attribute on {@code Reliquary: Akunanse Remains} storing the chosen discipline name. */
    public static final String RELIQUARY_AKUNANSE_DISCIPLINE = "reliquaryAkunanseDiscipline";
    /** Attribute on {@code Reliquary: Akunanse Remains} recording the round of the mandatory unlock choice. */
    public static final String RELIQUARY_AKUNANSE_CHOSEN_ROUND = "reliquaryAkunanseChosenRound";
    /** Attribute on {@code Reliquary: Biague} recording the round in which its unlock-phase peek was used. */
    public static final String RELIQUARY_BIAGUE_USED_ROUND = "reliquaryBiagueUsedRound";
    /** Attribute on {@code Reliquary: Biague} recording the target Methuselah UUID for optional hand peek. */
    public static final String RELIQUARY_BIAGUE_REVEALED_PLAYER = "reliquaryBiagueRevealedPlayer";
    /** Boolean flag on {@code Reliquary: Shango Remains} marking {@code +2} hand size active until turn end. */
    public static final String RELIQUARY_SHANGO_HAND_SIZE_ACTIVE = "reliquaryShangoHandSizeActive";
    /** Attribute on {@code Reliquary: Shango Remains} storing the player UUID receiving {@code +2} hand size. */
    public static final String RELIQUARY_SHANGO_HAND_SIZE_PLAYER = "reliquaryShangoHandSizePlayer";
    /** Boolean flag on {@code Ritual Goblet} marking optional unlock ready after rescuing from torpor. */
    public static final String RITUAL_GOBLET_UNLOCK_READY = "ritualGobletUnlockReady";
    /** Attribute on {@code Ruins of Villers Abbey, Belgium} recording the combat UUID already activated. */
    public static final String RUINS_VILLERS_USED_COMBAT_ID = "ruinsVillersUsedCombatId";

    private static final String CARD_AYE = "100120";
    private static final String CARD_ORUN = "101331";
    private static final String CARD_MARTINELLIS_RING = "101174";
    private static final String CARD_LIVING_WOOD_STAFF = "101115";
    private static final String CARD_POKER = "101408";
    private static final String CARD_POLARIS_COACH = "101409";
    private static final String CARD_LIGHT_INTENSIFYING_GOGGLES = "101106";
    private static final String CARD_MOKOLE_BLOOD = "101232";
    private static final String CARD_FORBIDDEN_EQUIP_ALLY = "102326";
    private static final String REACTION_TYPE = "Reaction";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String HAVEN_SUBTYPE = "Haven";
    private static final String MORTAL_SUBTYPE = "Mortal";

    private static final Set<String> ORB_DISCIPLINES = Set.of(
            Disciplines.AUSPEX, Disciplines.CHIMERSTRY, Disciplines.DOMINATE,
            Disciplines.PRESENCE, Disciplines.SERPENTIS);
    private static final Set<String> ORB_DISCIPLINE_CODES = Set.of("aus", "chi", "dom", "pre", "ser");
    private static final Set<String> PMD_DISCIPLINES = Set.of(
            Disciplines.CHIMERSTRY, Disciplines.OBFUSCATE, Disciplines.OBTENEBRATION);
    private static final Set<String> PMD_DISCIPLINE_CODES = Set.of("chi", "obf", "obt");
    private static final Set<String> ALL_DISCIPLINE_KEYS = Set.of(
            Disciplines.ABOMBWE, Disciplines.ANIMALISM, Disciplines.AUSPEX,
            Disciplines.BLOOD_SORCERY, Disciplines.CELERITY, Disciplines.CHIMERSTRY,
            Disciplines.DAIMOINON, Disciplines.DEMENTATION, Disciplines.DOMINATE,
            Disciplines.FORTITUDE, Disciplines.MELPOMINEE, Disciplines.MYTHERCERIA,
            Disciplines.NECROMANCY, Disciplines.OBEAH, Disciplines.OBFUSCATE,
            Disciplines.OBLIVION, Disciplines.OBTENEBRATION, Disciplines.POTENCE,
            Disciplines.PRESENCE, Disciplines.PROTEAN, Disciplines.QUIETUS,
            Disciplines.SANGUINUS, Disciplines.SERPENTIS, Disciplines.SPIRITUS,
            Disciplines.TEMPORIS, Disciplines.THANATOSIS, Disciplines.VALEREN,
            Disciplines.VICISSITUDE, Disciplines.VISCERATIKA,
            Disciplines.DEFENSE, Disciplines.INNOCENCE, Disciplines.JUDGMENT,
            Disciplines.MARTYRDOM, Disciplines.REDEMPTION, Disciplines.VENGEANCE,
            Disciplines.VISION, Disciplines.FLIGHT, Disciplines.MALEFICIA, Disciplines.STRIGA);

    private EquipmentShard1StubHelpersKtoR() {
    }

    /**
     * Builds {@code Kaymakli Fragment} ({@code 101035}): unique, 0 cost; Sabbat draw-5-discard-down
     * action, infernal {@code +1} stealth add-3-blood-to-uncontrolled action, and opposing strike to steal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kaymakliFragment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Kaymakli Fragment", 0, 0, true, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("Kaymakli Fragment: Draw 5 Cards (Discard Down)")
                        .action(ActionDefinition.builder()
                                .baseStealth(0)
                                .directed(false)
                                .requiredSect(Sect.SABBAT)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    int toDraw = Math.min(5, ctrl.library().size());
                                    if (toDraw > 0) {
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                        GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), toDraw);
                                    } else if (ctrl.hand().size() > ctrl.handSize()) {
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(EquipmentCardHelpers::isAttachedReadyUnlockedBearer))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Kaymakli Fragment: Add 3 Blood to Uncontrolled Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                && action.actingPlayerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && v.optionalCard().map(Card::isVampire).orElse(false))
                                        .ifPresent(v -> LibraryCardSupport.addBlood(v, 3))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledVampireIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(allOf(isMinion(), isInfernal()))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && !uncontrolledVampireIds(game, subject.controllerId()).isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_strike")
                        .name("Kaymakli Fragment: Strike to Steal Equipment")
                        .combat(CombatEffectDefinition.builder(id + ":steal_strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":steal_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                return;
                                            }
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            source.optionalId(Attributes.SOURCE_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(f -> f.isInPlay() && !f.isAnyContested()
                                                            && oppId.equals(f.attachedToId().orElse(null)))
                                                    .ifPresent(frag -> {
                                                        if (cannotHoldNonLocationEquipment(striker)) {
                                                            StandardGameActions.burnPermanentToAshHeap(game, frag);
                                                        } else {
                                                            LibraryCardSupport.transferEquipmentOrRetainer(game, frag, striker);
                                                        }
                                                        combat.recordCombatLog("STRIKE", striker.id(), "Stole Kaymakli Fragment");
                                                    });
                                        })
                                        .build()))
                        .assignable(isMinion())
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable((game, provider, subject) -> !cannotHoldNonLocationEquipment(subject)
                                && isOpposingCloseStrikeUsable(game, provider, subject)));
    }

    /**
     * Builds {@code Kduva's Mask} ({@code 101037}): unique, 2 pool, Laibon; {@code +1} bleed,
     * {@code +2} votes, and {@code [aus]} reactions cost {@code +1} blood while this Laibon acts.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kduvasMask(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Kduva's Mask", 2, 0, true, false, false, null, vampireOfSect(Sect.LAIBON), null)
                .sect(Sect.LAIBON)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .attributeEffect(Attributes.VOTES, 2,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext ctx) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (ctx == null || ctx.game() == null || ctx.card() == null
                                || source == null || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(ctx.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        boolean isReaction = ctx.actionType() == GameActionType.REACTION
                                || LibraryCardSupport.hasCardType(ctx.card(), REACTION_TYPE);
                        if (!isReaction || !cardRequiresDiscipline(
                                ctx.card(), ctx.gameActionDefinition(), Disciplines.AUSPEX, "aus")) {
                            return CostDelta.ZERO;
                        }
                        boolean actingHasMask = ctx.game().view().currentAction()
                                .map(ActionView::actingMinion)
                                .filter(actor -> LibraryCardSupport.isAttachedReadyBearer(ctx.game(), source, actor)
                                        && hasSect(Sect.LAIBON).test(ctx.game(), actor))
                                .isPresent();
                        return actingHasMask ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                });
    }

    /**
     * Builds {@code Kerrie} ({@code 101039}): 1 pool, Laibon melee weapon; primary {@code strength+1}
     * close strike or ranged {@code strength} strike (still melee weapon damage per {@code [LSJ 20051220]})
     * turning Kerrie face down out of play until the end of the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kerrie(String id) {
        Objects.requireNonNull(id, "Card id is null");
        ActionEffectDefinition restoreEffect = ActionEffectDefinition.modifier(id + ":restore")
                .onResolution((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(k -> restoreKerrieFromFaceDown(game, k)))
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Kerrie", 1, 0, false, false, false, null, vampireOfSect(Sect.LAIBON), null)
                .sect(Sect.LAIBON)
                .actionEffectDefinition(restoreEffect)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":ranged_strike")
                        .name("Kerrie: Ranged Strike (Strength, Turn Face Down)")
                        .combat(CombatEffectDefinition.builder(id + ":ranged_strike")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onCombatEnd((game, combat, eff) -> {
                                    if (game.view().currentAction().isEmpty()) {
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(k -> restoreKerrieFromFaceDown(game, k));
                                    }
                                })
                                .strikeDefinition(StrikeDefinition.builder(id + ":ranged_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                                        .bonusDamage(0)
                                        .damageType(DamageType.NORMAL)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                resolveKerrieRangedStrike(game, combat, striker, source, opposing, id))
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                        && c.isCombatant(subject.id())
                                        && c.declaredStrike(subject.id()).isEmpty()
                                        && !c.isWeaponForbidden(subject.id())
                                        && !isEquipmentLockedThisRound(c, provider))
                                .isPresent()));
    }

    private static void resolveKerrieRangedStrike(
            Game game, CombatView combat, View striker, View source,
            net.vekn.vtes.effects.combat.DeclaredStrike opposing, String id) {
        View kerrie = source != null
                ? source.optionalId(Attributes.SOURCE_CARD).filter(game::hasView).map(game::getView).orElse(null)
                : null;
        if (opposing.kind() != StrikeKind.DODGE) {
            int meleeBonus = kerrie != null
                    ? kerrie.optionalCard().flatMap(Card::weaponDefinition)
                    .map(w -> CombatModifier.weaponStrikeDamageBonus(game, combat, striker, kerrie, w))
                    .orElse(0)
                    : 0;
            int amount = Math.max(0, combat.effectiveStrength(striker.id()) + meleeBonus);
            if (amount > 0) {
                queueMinionStrikePacket(combat, striker, kerrie, id, DamageType.NORMAL, amount);
            }
        }
        if (kerrie != null && kerrie.isInPlay()) {
            UUID hostId = kerrie.attachedToId().orElse(striker.id());
            UUID ctrlId = kerrie.controllerId();
            if (game.hasView(hostId)) {
                game.getView(hostId).detachView(kerrie);
            }
            kerrie.set(KERRIE_SAVED_HOST_ID, hostId);
            kerrie.set(KERRIE_SAVED_CONTROLLER_ID, ctrlId);
            kerrie.moveTo(Region.REMOVED);
            game.view().currentAction().ifPresent(ongoing -> {
                ActionEffectView.builder(game)
                        .actionId(ongoing.id())
                        .actionEffectDefinitionId(id + ":restore")
                        .effectKind(GameActionType.MODIFIER)
                        .effectPlayerId(ctrlId)
                        .blockAttempt(ongoing.blockAttempt())
                        .index(ongoing.nextEffectSequence())
                        .subjectId(striker.id())
                        .cardId(id)
                        .attribute(Attributes.SOURCE_CARD, kerrie.id())
                        .build();
                ongoing.reconcile();
            });
            game.reconcile();
        }
    }

    private static void restoreKerrieFromFaceDown(Game game, View kerrie) {
        if (kerrie == null || kerrie.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
            return;
        }
        UUID hostId = kerrie.optionalId(KERRIE_SAVED_HOST_ID).orElse(null);
        UUID ctrlId = kerrie.optionalId(KERRIE_SAVED_CONTROLLER_ID).orElse(kerrie.ownerId());
        kerrie.set(KERRIE_SAVED_HOST_ID, (UUID) null);
        kerrie.set(KERRIE_SAVED_CONTROLLER_ID, (UUID) null);
        if (hostId != null && game.hasView(hostId)) {
            View host = game.getView(hostId);
            if (host.isInPlay() && !cannotHoldNonLocationEquipment(host)) {
                kerrie.set(Attributes.CONTROLLER, host.optionalId(Attributes.CONTROLLER).orElse(ctrlId));
                kerrie.moveTo(Region.IN_PLAY);
                host.attachView(kerrie);
                game.reconcile();
                return;
            }
        }
        StandardGameActions.burnPermanentToAshHeap(game, kerrie);
        game.reconcile();
    }

    /**
     * Builds {@code Kevlar Vest} ({@code 101040}): 1 pool, max 1 per minion; native
     * {@link DamagePreventionSpec} preventing 2 gun-strike damage (splittable per {@code [LSJ 20081210]})
     * or 1 damage from any other source once per combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kevlarVest(String id) {
        Objects.requireNonNull(id, "Card id is null");
        CombatEffectDefinition armorEffect = CombatEffectDefinition.builder(id + ":armor")
                .duration(CombatEffectDuration.COMBAT)
                .autoAttachInCombat(true)
                .preventionSpec(DamagePreventionSpec.builder("gun")
                        .amount(2)
                        .duration(CombatEffectDuration.COMBAT)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .packetMatcher((game, combat, packet) -> isGunStrikePacket(game, packet)
                                && !isKevlarModeLockedTo(combat, packet.targetMinionId(), "OTHER"))
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("other")
                        .amount(1)
                        .duration(CombatEffectDuration.COMBAT)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .packetMatcher((game, combat, packet) -> !isGunStrikePacket(game, packet)
                                && !isKevlarModeLockedTo(combat, packet.targetMinionId(), "GUN"))
                        .build())
                .onPreventedPacket((game, combat, eff, packet, preventedAmount) -> {
                    if (preventedAmount > 0 && eff.optionalString(KEVLAR_MODE).orElse("").isBlank()) {
                        eff.set(KEVLAR_MODE, isGunStrikePacket(game, packet) ? "GUN" : "OTHER");
                    }
                })
                .build();

        return simpleSingleEquipBuilder(id, "Kevlar Vest", 1, 0, false, null, isMinion(), null)
                .combatEffect(armorEffect);
    }

    /**
     * Returns {@code true} when {@code packet} is a strike damage packet dealt by a gun
     * ({@link WeaponDefinition.WeaponType#RANGED} without {@link Attributes#NOT_GUN}).
     *
     * @param game   active game
     * @param packet candidate combat damage packet
     * @return {@code true} if {@code packet} came from a gun strike
     */
    public static boolean isGunStrikePacket(Game game, DamagePacket packet) {
        if (game == null || packet == null || packet.sourceKind() != DamageSourceKind.MINION) {
            return false;
        }
        Card weaponCard = resolvePacketWeaponCard(game, packet);
        return weaponCard != null
                && !Boolean.parseBoolean(weaponCard.get(Attributes.NOT_GUN))
                && weaponCard.weaponDefinition()
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                .orElse(false);
    }

    private static boolean isKevlarModeLockedTo(CombatView combat, UUID targetMinionId, String forbiddenMode) {
        return combat != null && targetMinionId != null
                && combat.attachedEffects().stream()
                .filter(e -> "101040:armor".equals(e.definitionId())
                        && Optional.of(targetMinionId).equals(e.subjectId()))
                .anyMatch(e -> forbiddenMode.equals(e.optionalString(KEVLAR_MODE).orElse("")));
    }

    /**
     * Builds {@code Kpist m/45} ({@code 101065}): 3 pool gun ({@code 1R}, once-per-combat maneuver,
     * {@code oncePerRound(false)}) with optional self-weapon additional strike in {@code GAIN_ADDITIONAL_STRIKE}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kpistM45(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Kpist m/45", 3, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL,
                                        EquipmentCardHelpers.BOTH_RANGES, false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .oncePerRound(false)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(EquipmentCardHelpers.optionalSelfWeaponAdditionalStrikeAction(id));
    }

    /**
     * Builds {@code Lambreta} ({@code 102384}): 0 cost vehicle; lock while acting to give current
     * blocker {@code -1} intercept for the current block attempt when intercept {@code >=} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder lambreta(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Lambreta", 0, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":minus_intercept")
                        .name("Lambreta: Lock for -1 Intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT, -1, "Lambreta: -1 intercept",
                                        ActionContextCondition.matchesCurrentBlockAttempt())
                                .onAttach((game, action, effectView) -> {
                                    action.blockingMinionId().ifPresent(bid ->
                                            effectView.set(Attributes.TARGET_MINION, bid));
                                    effectView.set(Attributes.BLOCK_ATTEMPT,
                                            action.optionalInteger(Attributes.BLOCK_ATTEMPT, 0));
                                }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && game.view().currentAction()
                                .filter(a -> subject.id().equals(a.actingMinionId())
                                        && a.blockingMinionId().isPresent()
                                        && a.intercept() >= a.stealth())
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Learjet} ({@code 101080}): 1 pool vehicle; counts optional extra draws after
     * replacing cards played by the acting bearer (including delayed replacements per {@code [PIB 20110718]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder learjet(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return baseVehicleBuilder(id, "Learjet", 1, null)
                .trigger(TriggerDefinitionBuilder.create(id + ":acting_replace_extra_draw")
                        .name("Learjet: Queue Optional Extra Draw After Acting Minion Replaces Card")
                        .onCardPutInHand()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(learjet -> {
                            UUID drawingPlayerId = context.drawingPlayerId().orElse(null);
                            UUID playingMinionId = context.playingMinionId().orElse(null);
                            if (drawingPlayerId == null || playingMinionId == null
                                    || context.drawCause().orElse(null) != DrawCause.CARD_PLAY_REPLACEMENT
                                    || !drawingPlayerId.equals(learjet.controllerId())
                                    || !game.hasView(playingMinionId)) {
                                return;
                            }
                            View bearer = game.getView(playingMinionId);
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, learjet, bearer)) {
                                return;
                            }
                            boolean playedByActing = Boolean.parseBoolean(
                                    context.metadata().get(META_PLAYED_BY_ACTING_MINION))
                                    || game.view().currentAction()
                                    .map(a -> playingMinionId.equals(a.actingMinionId()))
                                    .orElse(false);
                            if (playedByActing) {
                                learjet.set(LEARJET_PENDING_EXTRA_DRAWS,
                                        learjet.optionalInteger(LEARJET_PENDING_EXTRA_DRAWS, 0) + 1);
                                learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, true);
                            }
                        })))
                .trigger(clearAttributeOnPhaseEnd(id + ":clear_phase", Phase.MINION, LEARJET_PENDING_EXTRA_DRAWS))
                .trigger(clearAttributeOnPhaseEnd(id + ":clear_phase_flag", Phase.MINION, Attributes.EXTRA_DRAW_AFTER_REPLACE_READY))
                .trigger(clearAttributeOnTurnEnd(id + ":clear_turn", LEARJET_PENDING_EXTRA_DRAWS))
                .trigger(clearAttributeOnTurnEnd(id + ":clear_turn_flag", Attributes.EXTRA_DRAW_AFTER_REPLACE_READY))
                .trigger(clearAttributeOnLeavePlay(id + ":clear_leave", LEARJET_PENDING_EXTRA_DRAWS))
                .trigger(clearAttributeOnLeavePlay(id + ":clear_leave_flag", Attributes.EXTRA_DRAW_AFTER_REPLACE_READY))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":extra_draw")
                        .name("Learjet: Draw 1 Additional Card (Discard Down)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null && provider != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(LEARJET_PENDING_EXTRA_DRAWS, 0) > 0
                                && !player.library().isEmpty()
                                && LibraryCardSupport.isAttachedReadyBearer(game, provider, provider.attachedTo().orElse(null)))
                        .evaluate((game, av) -> av.provider().ifPresent(learjet -> {
                            int remaining = Math.max(0, learjet.optionalInteger(LEARJET_PENDING_EXTRA_DRAWS, 0) - 1);
                            learjet.set(LEARJET_PENDING_EXTRA_DRAWS, remaining > 0 ? Integer.toString(remaining) : null);
                            learjet.set(Attributes.EXTRA_DRAW_AFTER_REPLACE_READY, remaining > 0 ? "true" : null);
                            PlayerView player = av.controller().as(PlayerView.class);
                            player.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            GameEventHandler.enqueueLibraryDraw(game, player.id(), 1);
                        })));
    }

    /**
     * Builds {@code Leather Jacket} ({@code 101081}): 0 cost, max 1 per minion; unlocks acting minion
     * at end of turn on equip; native {@link DamagePreventionSpec} burns Leather Jacket to prevent
     * all packets from the opposing minion's strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder leatherJacket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        CombatEffectDefinition preventEffect = CombatEffectDefinition.builder(id + ":prevent")
                .duration(CombatEffectDuration.COMBAT)
                .autoAttachInCombat(true)
                .preventionSpec(DamagePreventionSpec.builder("strike")
                        .amount(Integer.MAX_VALUE)
                        .duration(CombatEffectDuration.ROUND)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .packetMatcher((game, combat, packet) -> packet.sourceKind() == DamageSourceKind.MINION
                                && combat.opposingMinionId(packet.targetMinionId()).equals(packet.sourceEntityId()))
                        .build())
                .onPreventedPacket((game, combat, eff, packet, preventedAmount) -> {
                    if (preventedAmount <= 0) {
                        return;
                    }
                    UUID targetId = packet.targetMinionId();
                    UUID oppId = combat.opposingMinionId(targetId);
                    for (DamagePacket other : combat.pendingDamagePackets()) {
                        if (other.remaining() > 0 && !other.unpreventable() && !other.equipmentUnpreventable()
                                && targetId.equals(other.targetMinionId())
                                && other.sourceKind() == DamageSourceKind.MINION
                                && oppId.equals(other.sourceEntityId())) {
                            combat.applyPreDamagePrevention(other.packetId(), other.remaining());
                        }
                    }
                    eff.set(Attributes.USES_REMAINING, 0);
                    eff.sourceCardId().filter(game::hasView).map(game::getView).filter(View::isInPlay)
                            .ifPresent(jacket -> StandardGameActions.burnPermanentToAshHeap(game, jacket));
                })
                .build();

        return simpleSingleEquipBuilder(id, "Leather Jacket", 0, 0, false, null, isMinion(),
                        (game, action) -> action.actingMinion().set(Attributes.UNLOCK_AT_END_OF_TURN, true))
                .combatEffect(preventEffect);
    }

    /**
     * Builds {@code Light Intensifying Goggles} ({@code 101106}): electronic, 0 cost; round-1
     * optional maneuver; stores aim cards used by bearer (even if canceled) face up out of play
     * to be played as if from hand and removed from the game afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder lightIntensifyingGoggles(String id) {
        Objects.requireNonNull(id, "Card id is null");
        CombatEffectDefinition round1Maneuver = CombatEffectDefinition.builder(id + ":maneuver")
                .duration(CombatEffectDuration.ROUND)
                .autoAttachInCombat(true)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                        .build())
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Light Intensifying Goggles", 0, 0, false, false, false, null, isMinion(), null)
                .electronic()
                .combatEffect(round1Maneuver)
                .trigger(TriggerDefinitionBuilder.create(id + ":watch_aim_play")
                        .name("Light Intensifying Goggles: Track Aim Card Used by Bearer")
                        .onGameActionAsPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(goggles -> {
                            GameActionView ga = context.gameActionId()
                                    .filter(game::hasView)
                                    .map(gid -> game.getView(gid, GameActionView.class))
                                    .orElse(null);
                            View bearer = goggles.attachedTo().orElse(null);
                            if (ga == null || !LibraryCardSupport.isAttachedReadyBearer(game, goggles, bearer)
                                    || !ga.subjectId().map(bearer.id()::equals).orElse(false)) {
                                return;
                            }
                            View playedCard = ga.provider().orElse(null);
                            if (playedCard == null || !playedCard.optionalCard().map(Card::isAim).orElse(false)) {
                                return;
                            }
                            if (playedCard.optionalBoolean(GOGGLES_STORED_AIM_FLAG, false)
                                    && goggles.id().equals(playedCard.attachedToId().orElse(null))) {
                                playedCard.set(GOGGLES_STORED_AIM_FLAG, (String) null);
                                playedCard.set(GOGGLES_USED_STORED_AIM, true);
                                playedCard.set(Attributes.ATTACHED_TO, (UUID) null);
                            } else if (!playedCard.optionalBoolean(GOGGLES_USED_STORED_AIM, false)) {
                                appendUuidCsv(goggles, GOGGLES_ELIGIBLE_AIM_CARDS, playedCard.id());
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":exile_played_aim")
                        .name("Light Intensifying Goggles: Exile Played Stored Aim Card")
                        .onCardPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> exileUsedStoredAim(game, context.subjectId())))
                .trigger(TriggerDefinitionBuilder.create(id + ":exile_canceled_aim")
                        .name("Light Intensifying Goggles: Exile Canceled Stored Aim Card")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> exileUsedStoredAim(game, context.subjectId())))
                .trigger(clearAttributeOnTurnEnd(id + ":clear_eligible", GOGGLES_ELIGIBLE_AIM_CARDS))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Light Intensifying Goggles: Burn Stored Aim Cards on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(g -> burnStoredCards(game, g, GOGGLES_STORED_AIM_FLAG))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":store_aim")
                        .name("Light Intensifying Goggles: Move Used Aim Card Onto Goggles")
                        .use()
                        .allowOutOfTurn()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an aim card used by this minion to move onto Light Intensifying Goggles")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.provider()
                                        .map(g -> eligibleStoredAimCandidates(av.game(), g))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null && provider != null
                                && game.view().currentGameAction().isEmpty()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && LibraryCardSupport.isAttachedReadyBearer(game, provider, provider.attachedTo().orElse(null))
                                && !eligibleStoredAimCandidates(game, provider).isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(goggles ->
                                av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                && c.optionalCard().map(Card::isAim).orElse(false))
                                        .ifPresent(aimCard -> {
                                            removeUuidCsv(goggles, GOGGLES_ELIGIBLE_AIM_CARDS, aimCard.id());
                                            aimCard.moveTo(Region.REMOVED);
                                            aimCard.set(Attributes.ATTACHED_TO, goggles.id());
                                            aimCard.set(GOGGLES_STORED_AIM_FLAG, true);
                                            game.reconcile();
                                        }))));
    }

    /**
     * Hook for {@code StandardCardFollowUpActions.handProviderUsable()}: returns {@code true} when
     * {@code provider} is an aim card stored on an active {@code Light Intensifying Goggles} on {@code subject}.
     *
     * @param game     current game instance
     * @param provider candidate aim card view
     * @param subject  candidate playing minion view
     * @return {@code true} when {@code subject} may play {@code provider} as if from hand
     */
    public static boolean isPlayableFromLightIntensifyingGoggles(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.optionalBoolean(GOGGLES_STORED_AIM_FLAG, false)
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
            return false;
        }
        View goggles = provider.attachedToId().filter(game::hasView).map(game::getView)
                .filter(g -> CARD_LIGHT_INTENSIFYING_GOGGLES.equals(g.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
        return LibraryCardSupport.isAttachedReadyBearer(game, goggles, subject)
                && game.view().currentCombat().map(c -> !c.isEquipmentForbidden(subject.id())).orElse(true);
    }

    private static void exileUsedStoredAim(Game game, UUID cardId) {
        if (cardId != null && game.hasView(cardId)) {
            View card = game.getView(cardId);
            if (card.optionalBoolean(GOGGLES_USED_STORED_AIM, false)) {
                card.set(GOGGLES_USED_STORED_AIM, (String) null);
                card.set(Attributes.ATTACHED_TO, (UUID) null);
                card.moveTo(Region.REMOVED);
                game.reconcile();
            }
        }
    }

    private static List<UUID> eligibleStoredAimCandidates(Game game, View goggles) {
        List<UUID> result = new ArrayList<>();
        for (UUID cardId : LibraryCardSupport.parseUuidCsv(
                goggles.optionalString(GOGGLES_ELIGIBLE_AIM_CARDS).orElse(""))) {
            if (game.hasView(cardId)) {
                View card = game.getView(cardId);
                if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                        && card.optionalCard().map(Card::isAim).orElse(false)
                        && !card.optionalBoolean(GOGGLES_USED_STORED_AIM, false)) {
                    result.add(cardId);
                }
            }
        }
        return result;
    }

    /**
     * Builds {@code Living Manse} ({@code 101114}): Tzimisce location, 1 blood, max 1 per vampire;
     * vampire bearer gets {@code +1} bleed and may burn before range to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder livingManse(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return simpleSingleEquipBuilder(
                        id, "Living Manse", 0, 1, true, "Tzimisce", vampireOfClan(Clan.TZIMISCE), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && isVampire().test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Living Manse: Burn to End Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable(allOf(hasActiveCombat(), inCombatStep(CombatStep.BEFORE_RANGE),
                                hasCombatImpulse(), isCombatant()))
                        .usable((game, provider, subject) ->
                                LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                        && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            game.view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Living Wood Staff} ({@code 101115}): unique Avenger melee weapon costing
     * {@code X >= 0} conviction; {@code strength} (non-Imbued) / {@code strength + X} (Imbued);
     * immune to burning from {@code Cleave}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder livingWoodStaff(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(0)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int bonusX = (source != null && isImbued().test(game, striker))
                            ? Math.max(0, source.optionalInteger(LIVING_WOOD_STAFF_X, 0))
                            : 0;
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + bonusX);
                    if (amount > 0) {
                        queueMinionStrikePacket(combat, striker, source, id, DamageType.NORMAL, amount);
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Living Wood Staff")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .unique()
                .clan("Avenger")
                .convictionCost("X")
                .weapon(WeaponDefinition.builder(strike)
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(false))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    int x = Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0));
                                    if (x > 0) {
                                        StandardGameActions.payConviction(action.actingMinion(), x);
                                    }
                                    StandardGameActions.resolveAttachCard(game, action, 0, 0, 0, null);
                                    action.sourceCard().ifPresent(staff -> staff.set(LIVING_WOOD_STAFF_X, x));
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of conviction (X) to spend on Living Wood Staff")
                                .min(0)
                                .max(av -> av.subject().map(StandardGameActions::convictionCount).orElse(0))
                                .unit("conviction")
                                .build())
                        .assignable(allOf(isImbued(), hasClan(Clan.AVENGER)))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Hook for {@code Cleave} ({@code 100358}) and end-of-action cleanup: returns {@code true} when
     * {@code weapon} is {@code Living Wood Staff} ({@code 101115}), which is not burned by Cleave.
     *
     * @param weapon candidate weapon view, may be null
     * @return {@code true} when {@code weapon} should not be burned by {@code Cleave}
     */
    public static boolean isCleaveBurnImmune(View weapon) {
        return weapon != null
                && CARD_LIVING_WOOD_STAFF.equals(weapon.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Builds {@code Local 1111} ({@code 101117}): unique Sabbat location, 2 blood; {@code +1} stealth
     * action (directed at opponent's vampire, undirected at own) adding 2 blood to another ready Sabbat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder local1111(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<View, View> otherReadySabbat = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v);
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Local 1111", 0, 2, true, true, false, null, vampireOfSect(Sect.SABBAT), null)
                .sect(Sect.SABBAT)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Local 1111: Add 2 Blood to Another Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiredSect(Sect.SABBAT)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                && isVampire().test(game, t)
                                                && isReady().test(game, t)
                                                && hasSect(Sect.SABBAT).test(game, t))
                                        .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 2))))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(otherReadySabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && LibraryCardSupport.existsActorScopedView(otherReadySabbat).test(game, subject)));
    }

    /**
     * Builds {@code Lyndhurst Estate, New York} ({@code 101135}): unique location, 3 blood; once per
     * political action, vampire bearer may burn X blood for {@code +X} votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder lyndhurstEstateNewYork(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Lyndhurst Estate, New York", 0, 3, true, true, false, null, isVampire(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Lyndhurst Estate: Burn X Blood for +X Votes")
                        .use()
                        .allowOutOfTurn()
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of blood to burn for additional votes")
                                .min(1)
                                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                                .unit("blood")
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentGameAction().isEmpty()
                                && LibraryCardSupport.referendumVotingWindow().test(game, subject)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentReferendum()
                                .filter(ref -> !ref.id().equals(
                                        provider.optionalId(LYNDHURST_USED_REFERENDUM_ID).orElse(null)))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (provider == null || bearer == null) {
                                return;
                            }
                            game.view().currentReferendum().ifPresent(ref -> {
                                int x = Math.min(Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)),
                                        bearer.optionalInteger(Attributes.BLOOD, 0));
                                if (x > 0) {
                                    StandardGameActions.payBlood(bearer, x);
                                    provider.set(LYNDHURST_USED_REFERENDUM_ID, ref.id());
                                    ref.addMinionBonusVotes(bearer.id(), x);
                                }
                            });
                        }));
    }

    /**
     * Builds {@code Martinelli's Ring} ({@code 101174}): unique, 0 cost; burns existing Malkavian,
     * Malkavian antitribu, {@code [dem]}, or {@code [ser]} cards on bearer and forbids bearer from
     * having or being targeted by such cards ({@code [LSJ 20080212]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder martinellisRing(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiConsumer<Game, View> cleanup = (game, ring) -> {
            if (ring.isInPlay() && !ring.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, ring)) {
                ring.attachedTo()
                        .filter(b -> !b.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value())
                        .ifPresent(b -> burnForbiddenMartinelliAttachments(game, b));
            }
        };
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Martinelli's Ring", 0, 0, true, false, false, null, isMinion(),
                        (game, action) -> burnForbiddenMartinelliAttachments(game, action.actingMinion()))
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_enter")
                        .name("Martinelli's Ring: Burn Forbidden Cards on Bearer")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(r -> cleanup.accept(game, r))))
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_state")
                        .name("Martinelli's Ring: State Check Burn Forbidden Attachments")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(r -> cleanup.accept(game, r))))
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (action == null || source == null) {
                            return Optional.empty();
                        }
                        Card actionCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
                        if (!isForbiddenByMartinellisRing(actionCard)) {
                            return Optional.empty();
                        }
                        View bearer = source.attachedTo().orElse(null);
                        if (!LibraryCardSupport.isAttachedReadyBearer(game, source, bearer)) {
                            return Optional.empty();
                        }
                        boolean targetsBearer = action.targetMinionId().map(bearer.id()::equals).orElse(false)
                                || action.optionalId(Attributes.TARGET).map(bearer.id()::equals).orElse(false)
                                || (action.actingMinionId().equals(bearer.id()) && !action.isDirected());
                        return targetsBearer
                                ? Optional.of("Martinelli's Ring forbids Malkavian, Malkavian antitribu, [dem], or [ser] cards")
                                : Optional.empty();
                    }
                });
    }

    /**
     * Returns {@code true} if {@code card} requires Malkavian, Malkavian antitribu, {@code [dem]}, or {@code [ser]}.
     *
     * @param card candidate static card definition, may be null
     * @return {@code true} when forbidden by {@code Martinelli's Ring}
     */
    public static boolean isForbiddenByMartinellisRing(Card card) {
        if (card == null) {
            return false;
        }
        String clan = card.get(Card.CLAN);
        if (clan != null && !clan.isBlank()) {
            for (String token : clan.split("[,/]")) {
                String trimmed = token.trim();
                if ("Malkavian".equalsIgnoreCase(trimmed) || "Malkavian antitribu".equalsIgnoreCase(trimmed)) {
                    return true;
                }
            }
        }
        return card.get(Disciplines.DEMENTATION) != null || card.get(Disciplines.SERPENTIS) != null;
    }

    /**
     * Hook for attachment validation: returns {@code true} when {@code target} bears an active
     * {@code Martinelli's Ring} ({@code 101174}) and {@code card} is forbidden ({@code [LSJ 20080212]}).
     *
     * @param game   current game instance
     * @param target candidate minion view
     * @param card   candidate card being played on or targeting {@code target}
     * @return {@code true} when {@code Martinelli's Ring} forbids {@code card}
     */
    public static boolean forbidsCardOnBearer(Game game, View target, Card card) {
        return game != null && target != null && isForbiddenByMartinellisRing(card)
                && hasActiveEquipment(game, target, CARD_MARTINELLIS_RING);
    }

    /**
     * Hook for {@link CardRequirements#isBlockedByTargetingImmunity(GameActionView, View)}: returns
     * {@code true} when {@code target} bears an active {@code Martinelli's Ring} and {@code actionView}
     * is backed by a forbidden card or requires {@code [dem]}/{@code [ser]}.
     *
     * @param game       current game instance
     * @param actionView candidate game action being declared or validated
     * @param target     candidate target minion view
     * @return {@code true} when targeting {@code target} is forbidden by {@code Martinelli's Ring}
     */
    public static boolean forbidsGameActionTargetingBearer(Game game, GameActionView actionView, View target) {
        if (game == null || actionView == null || target == null
                || !hasActiveEquipment(game, target, CARD_MARTINELLIS_RING)) {
            return false;
        }
        if (isForbiddenByMartinellisRing(actionView.provider().flatMap(View::optionalCard).orElse(null))) {
            return true;
        }
        return actionView.definition().requiredDisciplines().stream()
                .anyMatch(r -> "dem".equalsIgnoreCase(r) || "ser".equalsIgnoreCase(r)
                        || Disciplines.DEMENTATION.equalsIgnoreCase(r)
                        || Disciplines.SERPENTIS.equalsIgnoreCase(r));
    }

    private static void burnForbiddenMartinelliAttachments(Game game, View bearer) {
        if (game == null || bearer == null || !bearer.isInPlay()) {
            return;
        }
        for (View att : List.copyOf(bearer.attachedViews())) {
            if (att.isInPlay()
                    && !CARD_MARTINELLIS_RING.equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                    && att.optionalCard().map(EquipmentShard1StubHelpersKtoR::isForbiddenByMartinellisRing).orElse(false)) {
                StandardGameActions.burnPermanentToAshHeap(game, att);
            }
        }
    }

    /**
     * Builds {@code Meat Hook} ({@code 101191}): 0 cost melee weapon ({@code oncePerRound(true)});
     * conditional press marked {@code autoAttachInCombat(false)}; opposing {@code [pot]} destroy strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder meatHook(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Meat Hook", 0, 0, false, false, false, null, isMinion(), null)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(1)
                        .autoAttachInCombat(false)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .bonusDamage(1)
                                        .damageType(DamageType.NORMAL)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                            if (amount > 0) {
                                                queueMinionStrikePacket(combat, striker, source, id, DamageType.NORMAL, amount);
                                            }
                                            if (combat.range() == CombatRange.CLOSE && source != null
                                                    && !source.isUsedInCombat(id + ":press")) {
                                                source.markUsedInCombat(id + ":press");
                                                attachCombatEffectView(game, combat, id + ":press",
                                                        CombatEffectDuration.ROUND, 1, striker.id(), source.id(), id);
                                            }
                                        })
                                        .build())
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":destroy")
                        .name("Meat Hook: Destroy Weapon (1 Blood, First Strike)")
                        .disciplines(List.of("pot"))
                        .combat(CombatEffectDefinition.builder(id + ":destroy")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":destroy", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .firstStrike(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                return;
                                            }
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            source.optionalId(Attributes.SOURCE_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(h -> h.isInPlay() && !h.isAnyContested()
                                                            && oppId.equals(h.attachedToId().orElse(null)))
                                                    .ifPresent(hook -> {
                                                        StandardGameActions.burnPermanentToAshHeap(game, hook);
                                                        combat.recordCombatLog("STRIKE", striker.id(), "Destroyed Meat Hook");
                                                    });
                                        })
                                        .build()))
                        .variableBloodCost((game, av) -> 1)
                        .assignable(vampireWith("pot"))
                        .usable(allOf(inCombatRange(CombatRange.CLOSE), canPayBlood(1)))
                        .usable(EquipmentShard1StubHelpersKtoR::isOpposingCloseStrikeUsable));
    }

    /**
     * Builds {@code Mokolé Blood} ({@code 101232}): unique Ministry equipment, 1 pool; on equip
     * searches library (shuffle) and/or ash heap for up to 4 {@code [ser]} cards placed face down
     * out of play before contest ({@code [ANK 20221028]}, {@code [LSJ 20090506]}); Ministry bearer
     * plays them as if from hand; burns when empty.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder mokoleBlood(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Mokol\u00e9 Blood")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .unique()
                .clan("Ministry")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || cannotHoldNonLocationEquipment(actor)) {
                                        if (card != null) {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        }
                                        return;
                                    }
                                    card.moveTo(Region.IN_PLAY);
                                    actor.attachView(card);
                                    action.actingPlayer().reconcile();
                                    triggerMokoleBloodEquipLoad(game, card, action.actingPlayerId(), action.id());
                                }))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":load")
                        .name("Mokol\u00e9 Blood: Choose Up to 4 Serpentis Cards")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose up to 4 cards requiring Serpentis from your library or ash heap")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 4)
                                .candidates(av -> serpentisLibraryAndAshHeapIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView).map(game::getView).or(av::provider)
                                .ifPresent(mokole -> resolveMokoleBloodLoad(game, av, mokole))))
                .trigger(TriggerDefinitionBuilder.create(id + ":play_stored")
                        .name("Mokol\u00e9 Blood: Release Played Stored Card")
                        .onGameActionAsPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(mokole -> {
                            View played = context.gameActionId().filter(game::hasView)
                                    .map(gid -> game.getView(gid, GameActionView.class))
                                    .flatMap(GameActionView::provider)
                                    .orElse(null);
                            if (played != null && played.optionalBoolean(MOKOLE_BLOOD_STORED_FLAG, false)
                                    && mokole.id().equals(played.attachedToId().orElse(null))) {
                                played.set(MOKOLE_BLOOD_STORED_FLAG, (String) null);
                                played.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                played.set(Attributes.ATTACHED_TO, (UUID) null);
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_empty")
                        .name("Mokol\u00e9 Blood: Burn When Empty")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(m -> m.isInPlay() && m.optionalBoolean(MOKOLE_BLOOD_LOADED, false)
                                        && countStoredCards(game, m, MOKOLE_BLOOD_STORED_FLAG) == 0)
                                .ifPresent(m -> StandardGameActions.burnPermanentToAshHeap(game, m))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Mokol\u00e9 Blood: Burn Stored Cards on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(m -> burnStoredCards(game, m, MOKOLE_BLOOD_STORED_FLAG))));
    }

    /**
     * Triggers {@code Mokolé Blood}'s on-equip search for up to 4 {@code [ser]} cards before unique
     * contest resolution ({@code [ANK 20221028]}, {@code [LSJ 20090506]}).
     *
     * @param game     active game
     * @param mokole   the newly equipped {@code Mokolé Blood} card view
     * @param playerId equipping Methuselah UUID
     * @param actionId parent equip {@link ActionView} UUID, may be null
     */
    public static void triggerMokoleBloodEquipLoad(Game game, View mokole, UUID playerId, UUID actionId) {
        if (game == null || mokole == null || playerId == null) {
            return;
        }
        if (serpentisLibraryAndAshHeapIds(game, playerId).isEmpty()) {
            mokole.set(MOKOLE_BLOOD_LOADED, true);
            StandardGameActions.burnPermanentToAshHeap(game, mokole);
            game.reconcile();
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game, CARD_MOKOLE_BLOOD + ":load", playerId, playerId, actionId,
                Map.of(Attributes.TARGET_CARD, mokole.id().toString()));
    }

    /**
     * Hook for {@code StandardCardFollowUpActions.handProviderUsable()}: returns {@code true} when
     * {@code provider} is a {@code [ser]} card stored on an active {@code Mokolé Blood} on a ready Ministry.
     *
     * @param game     current game instance
     * @param provider candidate stored card view
     * @param subject  candidate playing minion view
     * @return {@code true} when {@code subject} may play {@code provider} as if from hand
     */
    public static boolean isPlayableFromMokoleBlood(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.optionalBoolean(MOKOLE_BLOOD_STORED_FLAG, false)
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
            return false;
        }
        View mokole = provider.attachedToId().filter(game::hasView).map(game::getView)
                .filter(m -> CARD_MOKOLE_BLOOD.equals(m.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
        return LibraryCardSupport.isAttachedReadyBearer(game, mokole, subject)
                && hasClan(Clan.MINISTRY).test(game, subject)
                && game.view().currentCombat().map(c -> !c.isEquipmentForbidden(subject.id())).orElse(true);
    }

    private static void resolveMokoleBloodLoad(Game game, GameActionView av, View mokole) {
        PlayerView ctrl = av.controller().as(PlayerView.class);
        int placed = 0;
        for (UUID cid : LibraryCardSupport.parseUuidCsv(av.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
            if (!game.hasView(cid)) {
                continue;
            }
            View c = game.getView(cid);
            Region r = c.optionalEnum(Attributes.REGION, Region.class, null);
            if ((r == Region.LIBRARY || r == Region.ASH_HEAP) && ctrl.id().equals(c.ownerId())
                    && c.optionalCard().map(card -> card.get(Disciplines.SERPENTIS) != null).orElse(false)) {
                c.moveTo(Region.REMOVED);
                c.set(Attributes.ATTACHED_TO, mokole.id());
                c.set(MOKOLE_BLOOD_STORED_FLAG, true);
                c.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                placed++;
            }
        }
        ctrl.reconcile();
        ctrl.shuffle(ctrl.library());
        mokole.set(MOKOLE_BLOOD_LOADED, true);
        if (placed == 0) {
            StandardGameActions.burnPermanentToAshHeap(game, mokole);
        } else {
            game.checkContest(mokole);
        }
        game.reconcile();
    }

    private static List<UUID> serpentisLibraryAndAshHeapIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        PlayerView player = game.view().player(playerId);
        List<UUID> result = new ArrayList<>();
        player.library().stream()
                .filter(c -> c.optionalCard().map(card -> card.get(Disciplines.SERPENTIS) != null).orElse(false))
                .map(View::id).forEach(result::add);
        player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> card.get(Disciplines.SERPENTIS) != null).orElse(false))
                .map(View::id).forEach(result::add);
        return result;
    }

    /**
     * Builds {@code Monocle of Clarity} ({@code 101240}): unique, 0 cost; unlock-phase optional
     * yes/no question ability when bearer is ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder monocleOfClarity(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Monocle of Clarity", 0, 0, true, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":ask")
                        .name("Monocle of Clarity: Ask Yes/No Question")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah to ask a yes-or-no question")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted()).map(View::id).toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose your truthful yes-or-no answer for Monocle of Clarity")
                                .promptedPlayer(av -> av.optionalId(Attributes.TARGET_PLAYER).orElse(av.controllerId()))
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("YES", "Yes"),
                                        new ArgumentPromptSpec.OptionItem("NO", "No")))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) ->
                                isControllerPhaseWindowReady(game, provider, subject, Phase.UNLOCK, GameWindow.UNLOCK_PHASE)
                                        && provider.optionalInteger(MONOCLE_USED_ROUND, -1) != currentRound(game)
                                        && LibraryCardSupport.isAttachedReadyBearer(
                                        game, provider, provider.attachedTo().orElse(null)))
                        .evaluate((game, av) -> av.provider().ifPresent(monocle -> {
                            monocle.set(MONOCLE_USED_ROUND, currentRound(game));
                            av.optionalId(Attributes.TARGET_PLAYER)
                                    .ifPresent(pid -> monocle.set(MONOCLE_LAST_QUESTION_TARGET, pid));
                            String answer = av.optionalString(Attributes.OPTION).orElse("NO");
                            monocle.set(MONOCLE_LAST_ANSWER, answer);
                            game.view().appendCurrentActionLogDetail("Monocle of Clarity answered: " + answer);
                        })));
    }

    /**
     * Builds {@code Mummy's Tongue} ({@code 101252}): 1 pool, unique Ministry equipment; burn during
     * controller's master phase (outside cancel windows and nested actions) to lock a ready vampire
     * and skip its next normal unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder mummysTongue(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> anyReadyVampire = allOf(isVampire(), isReady());
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Mummy's Tongue", 1, 0, true, false, false, Clan.MINISTRY, vampireOfClan(Clan.MINISTRY), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("Mummy's Tongue: Burn to Lock Vampire (Skip Next Unlock)")
                        .use()
                        .argument(LibraryCardSupport.inPlayMinionArgument(anyReadyVampire))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.MASTER
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentGameAction().isEmpty()
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && existsViewMatching(anyReadyVampire).test(game, subject))
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(game, tid))
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, true);
                                        target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Nightstick} ({@code 101287}): 1 pool melee weapon ({@code oncePerRound(true)},
     * per-copy per {@code [ANK 20230316]}); {@code strength+1} strike OR prevent-3-damage strike from
     * next/current hand or melee strike (effective at long range {@code <REVERSAL> [ANK 20260522]},
     * no carryover {@code [ANK 20200318]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder nightstick(String id) {
        Objects.requireNonNull(id, "Card id is null");
        CombatEffectDefinition preventEffect = CombatEffectDefinition.builder(id + ":prevent_effect")
                .duration(CombatEffectDuration.ROUND)
                .initialUses(1)
                .autoAttachInCombat(false)
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(3)
                        .duration(CombatEffectDuration.ROUND)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .packetMatcher(EquipmentShard1StubHelpersKtoR::isOpposingHandOrMeleeStrikePacket)
                        .build())
                .onPreventedPacket((game, combat, eff, packet, preventedAmount) -> {
                    if (preventedAmount > 0) {
                        eff.set(Attributes.USES_REMAINING, 0);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Nightstick", 1, 0, false, false, false, null, isMinion(), null)
                .combatEffect(preventEffect)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prevent_strike")
                        .name("Nightstick: Strike to Prevent 3 Hand/Melee Damage")
                        .combat(CombatEffectDefinition.builder(id + ":prevent_strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, eff) -> eff.sourceCardId()
                                        .ifPresent(combat::markWeaponUsedThisRound))
                                .strikeDefinition(StrikeDefinition.builder(id + ":prevent_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                attachCombatEffectView(game, combat, id + ":prevent_effect",
                                                        CombatEffectDuration.ROUND, 1, striker.id(),
                                                        source != null
                                                                ? source.optionalId(Attributes.SOURCE_CARD).orElse(source.id())
                                                                : null,
                                                        id))
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                        && c.isCombatant(subject.id())
                                        && c.declaredStrike(subject.id()).isEmpty()
                                        && !c.isWeaponForbidden(subject.id())
                                        && !c.hasUsedWeaponThisRound(provider.id())
                                        && !isEquipmentLockedThisRound(c, provider))
                                .isPresent()));
    }

    private static boolean isOpposingHandOrMeleeStrikePacket(Game game, CombatView combat, DamagePacket packet) {
        if (game == null || combat == null || packet == null || packet.sourceKind() != DamageSourceKind.MINION
                || !combat.opposingMinionId(packet.targetMinionId()).equals(packet.sourceEntityId())) {
            return false;
        }
        if (packet.fromHandStrike()) {
            return true;
        }
        Card weaponCard = resolvePacketWeaponCard(game, packet);
        return weaponCard != null && weaponCard.weaponDefinition()
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
    }

    /**
     * Builds {@code Nkishi} ({@code 101289}): unique, 0 cost, Laibon; spend 1 MPA during master
     * phase to search library (shuffle) or ash heap for an {@code Aye} or {@code Orun} and attach it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder nkishi(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Nkishi", 0, 0, true, false, false, null, vampireOfSect(Sect.LAIBON), null)
                .sect(Sect.LAIBON)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fetch_aye_orun")
                        .name("Nkishi: Use MPA to Put Aye or Orun on Bearer")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an Aye or Orun from your library or ash heap")
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> ayeOrOrunLibraryAndAshHeapIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isControllerPhaseWindowReady(game, provider, subject, Phase.MASTER, null)) {
                                return false;
                            }
                            PlayerView player = (PlayerView) subject;
                            View bearer = provider.attachedTo().orElse(null);
                            return player.masterActions() >= 1
                                    && LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer)
                                    && hasSect(Sect.LAIBON).test(game, bearer)
                                    && !ayeOrOrunLibraryAndAshHeapIds(game, player.id()).isEmpty();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(nkishi -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            View bearer = nkishi.attachedTo().orElse(null);
                            if (bearer == null || !bearer.isInPlay() || player.masterActions() < 1) {
                                return;
                            }
                            player.set(Attributes.MASTER_ACTIONS, player.masterActions() - 1);
                            av.optionalId(Attributes.TARGET_CARD).filter(game::hasView).map(game::getView)
                                    .filter(c -> {
                                        Region r = c.optionalEnum(Attributes.REGION, Region.class, null);
                                        String cid = c.optionalString(Attributes.CARD_ID).orElse(null);
                                        return (r == Region.LIBRARY || r == Region.ASH_HEAP)
                                                && player.id().equals(c.ownerId())
                                                && (CARD_AYE.equals(cid) || CARD_ORUN.equals(cid));
                                    })
                                    .ifPresent(chosen -> {
                                        boolean fromLib = chosen.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY;
                                        chosen.set(Attributes.CONTROLLER, player.id());
                                        chosen.moveTo(Region.IN_PLAY);
                                        bearer.attachView(chosen);
                                        chosen.syncProvidedGameActions();
                                        player.reconcile();
                                        if (fromLib) {
                                            player.shuffle(player.library());
                                        }
                                        game.reconcile();
                                    });
                        })));
    }

    private static List<UUID> ayeOrOrunLibraryAndAshHeapIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        PlayerView player = game.view().player(playerId);
        List<UUID> result = new ArrayList<>();
        for (List<CardView> zone : List.of(player.library(), player.ashHeap())) {
            zone.stream().filter(c -> {
                String cid = c.optionalString(Attributes.CARD_ID).orElse(null);
                return CARD_AYE.equals(cid) || CARD_ORUN.equals(cid);
            }).map(View::id).forEach(result::add);
        }
        return result;
    }

    /**
     * Builds {@code Orb of Ulain} ({@code 101328}): unique, 0 cost; ally bearer immune to directed
     * actions requiring {@code [aus]/[chi]/[dom]/[pre]/[ser]} and imposes {@code +1} blood cost on
     * reactions requiring those Disciplines while acting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder orbOfUlain(String id) {
        Objects.requireNonNull(id, "Card id is null");
        AttributeEffect untargetableEffect = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.UNTARGETABLE_BY_DIRECTED_DISCIPLINES;
            }

            @Override
            public boolean test(View host) {
                return host != null && isAlly().test(host.game(), host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                String added = "aus,chi,dom,pre,ser";
                return (current == null || current.value() == null || current.value().isBlank())
                        ? Value.of(added, "Orb of Ulain")
                        : current.alter(current.value() + "," + added, "Orb of Ulain");
            }
        };

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Orb of Ulain", 0, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(untargetableEffect)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (action == null || !action.isDirected() || source == null) {
                            return Optional.empty();
                        }
                        View bearer = source.attachedTo().orElse(null);
                        if (!LibraryCardSupport.isAttachedReadyBearer(game, source, bearer)
                                || !isAlly().test(game, bearer)) {
                            return Optional.empty();
                        }
                        boolean targetsBearer = action.targetMinionId().map(bearer.id()::equals).orElse(false)
                                || action.optionalId(Attributes.TARGET).map(bearer.id()::equals).orElse(false);
                        if (!targetsBearer) {
                            return Optional.empty();
                        }
                        Card actionCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
                        boolean requiresOrb = (actionCard != null
                                && ORB_DISCIPLINES.stream().anyMatch(d -> actionCard.get(d) != null))
                                || csvContainsAnyIgnoreCase(
                                action.optionalString(Attributes.EFFECT_DISCIPLINES).orElse(""), ORB_DISCIPLINE_CODES);
                        return requiresOrb
                                ? Optional.of("Orb of Ulain protects this ally from directed [aus]/[chi]/[dom]/[pre]/[ser] actions")
                                : Optional.empty();
                    }
                })
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext ctx) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (ctx == null || ctx.game() == null || ctx.card() == null
                                || source == null || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(ctx.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        boolean isReaction = ctx.actionType() == GameActionType.REACTION
                                || LibraryCardSupport.hasCardType(ctx.card(), REACTION_TYPE);
                        boolean requiresOrb = ORB_DISCIPLINES.stream().anyMatch(d -> ctx.card().get(d) != null)
                                || (ctx.gameActionDefinition() != null
                                && ctx.gameActionDefinition().requiredDisciplines().stream()
                                .map(s -> s.toLowerCase(Locale.ROOT)).anyMatch(ORB_DISCIPLINE_CODES::contains));
                        if (!isReaction || !requiresOrb) {
                            return CostDelta.ZERO;
                        }
                        boolean actingAllyHasOrb = ctx.game().view().currentAction()
                                .map(ActionView::actingMinion)
                                .filter(actor -> LibraryCardSupport.isAttachedReadyBearer(ctx.game(), source, actor)
                                        && isAlly().test(ctx.game(), actor))
                                .isPresent();
                        return actingAllyHasOrb ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                });
    }

    /**
     * Builds {@code Palatial Estate} ({@code 101345}): unique location, 2 blood; player-ordered
     * mandatory master-phase ability gaining 1 blood on vampire bearer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder palatialEstate(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Palatial Estate", 0, 2, true, true, false, null, isVampire(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":master_blood")
                        .name("Palatial Estate: Gain 1 Blood")
                        .use()
                        .mandatory()
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                isBearerPhaseWindowReady(game, provider, subject, Phase.MASTER, null)
                                        && provider.optionalInteger(PALATIAL_ESTATE_USED_ROUND, -1) != currentRound(game))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(PALATIAL_ESTATE_USED_ROUND, currentRound(game)));
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1));
                        }));
    }

    /**
     * Builds {@code Phased Motion Detector} ({@code 101398}): electronic, 0 cost, max 1 per minion;
     * once per action ({@code [ANK 20230116]}), grants {@code +1} intercept (even if not needed or
     * not blocking yet per {@code [LSJ 20100329]}) when a vampire plays a {@code [chi]/[obf]/[obt]} modifier.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder phasedMotionDetector(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return simpleSingleEquipBuilder(id, "Phased Motion Detector", 0, 0, false, null, isMinion(), null)
                .electronic()
                .trigger(TriggerDefinitionBuilder.create(id + ":watch_modifier")
                        .name("Phased Motion Detector: Trigger +1 Intercept on [chi]/[obf]/[obt] Modifier")
                        .onCardPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(pmd -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            UUID playingId = context.playingMinionId().orElse(null);
                            if (context.gameActionType().orElse(null) != GameActionType.MODIFIER
                                    || action == null || playingId == null || !game.hasView(playingId)
                                    || !isVampire().test(game, game.getView(playingId))
                                    || !LibraryCardSupport.isAttachedReadyBearer(game, pmd, pmd.attachedTo().orElse(null))) {
                                return;
                            }
                            Card playedCard = context.sourceCardDefId().map(game.cards()::byId)
                                    .or(() -> context.subjectId() != null && game.hasView(context.subjectId())
                                            ? game.getView(context.subjectId()).optionalCard()
                                            : Optional.empty())
                                    .orElse(null);
                            boolean matches = playedCard != null
                                    && PMD_DISCIPLINES.stream().anyMatch(d -> playedCard.get(d) != null);
                            if (!matches && context.actionId().isPresent()) {
                                matches = game.gameActionDefinitions().findById(context.actionId().get())
                                        .map(def -> def.requiredDisciplines().stream()
                                                .map(s -> s.toLowerCase(Locale.ROOT)).anyMatch(PMD_DISCIPLINE_CODES::contains))
                                        .orElse(false);
                            }
                            if (matches) {
                                pmd.set(PHASED_MOTION_TRIGGERED_ACTION_ID, action.id());
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_action")
                        .name("Phased Motion Detector: Clear Action Intercept Trigger")
                        .onActionResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(pmd -> pmd.set(PHASED_MOTION_TRIGGERED_ACTION_ID, (UUID) null))))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        return action != null && LibraryCardSupport.isAttachedReadyBearer(game, source, blocker)
                                && action.id().equals(source.optionalId(PHASED_MOTION_TRIGGERED_ACTION_ID).orElse(null))
                                ? 1
                                : 0;
                    }
                });
    }

    /**
     * Builds {@code Pier 13, Port of Baltimore} ({@code 101400}): unique location, 2 blood; during
     * controller's influence phase, unblockable non-action equip of non-location non-unique equipment
     * from hand paying normal costs and requirements.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder pier13PortOfBaltimore(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Pier 13, Port of Baltimore", 0, 2, true, true, false, null, isVampire(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":equip")
                        .name("Pier 13: Equip Non-Location Non-Unique Equipment from Hand")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-location, non-unique equipment card from your hand to equip")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> eligiblePier13HandEquipment(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) ->
                                isBearerPhaseWindowReady(game, provider, subject, Phase.INFLUENCE, null)
                                        && provider.optionalInteger(PIER13_USED_ROUND, -1) != currentRound(game)
                                        && !eligiblePier13HandEquipment(game, subject).isEmpty())
                        .evaluate(EquipmentShard1StubHelpersKtoR::resolvePier13Equip));
    }

    private static void resolvePier13Equip(Game game, GameActionView av) {
        View provider = av.provider().orElse(null);
        View bearer = av.subject().orElse(null);
        UUID equipId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (provider == null || bearer == null || equipId == null || !game.hasView(equipId)) {
            return;
        }
        View equip = game.getView(equipId);
        Card staticCard = equip.optionalCard().orElse(null);
        PlayerView player = av.controller().as(PlayerView.class);
        if (staticCard == null || !isEligiblePier13EquipmentCard(game, bearer, player, equip)) {
            return;
        }
        provider.set(PIER13_USED_ROUND, currentRound(game));
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, staticCard, equip, GameActionType.ACTION, bearer, player, null,
                LibraryCombatHelpers.cardInt(staticCard, Card.BLOOD_COST),
                LibraryCombatHelpers.cardInt(staticCard, Card.POOL_COST), 0, 0,
                LibraryCombatHelpers.cardInt(staticCard, Card.CONVICTION_COST), 0);
        CardCostCalculator.EffectiveCost effective = CardCostCalculator.effectiveCost(ctx);
        if (effective.bloodCost() > 0) {
            StandardGameActions.payBlood(bearer, effective.bloodCost());
        }
        if (effective.poolCost() > 0) {
            StandardGameActions.payPool(game, player, effective.poolCost());
        }
        if (effective.convictionCost() > 0) {
            StandardGameActions.payConviction(bearer, effective.convictionCost());
        }
        equip.set(Attributes.CONTROLLER, player.id());
        equip.moveTo(Region.IN_PLAY);
        bearer.attachView(equip);
        game.checkContest(equip);
        equip.syncProvidedGameActions();
        player.enqueueDrawContext(DrawContext.cardPlayReplacement(equip.id(), staticCard.id(), bearer.id()));
        game.queue().push(Events.drawToHandsize(player.id()));
        player.reconcile();
        game.reconcile();
    }

    private static List<CardView> eligiblePier13HandEquipment(Game game, View bearer) {
        if (game == null || bearer == null || cannotHoldNonLocationEquipment(bearer)) {
            return List.of();
        }
        UUID ctrlId = bearer.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView player = game.view().player(ctrlId);
        return player.hand().stream().filter(cv -> isEligiblePier13EquipmentCard(game, bearer, player, cv)).toList();
    }

    private static boolean isEligiblePier13EquipmentCard(Game game, View bearer, PlayerView player, View cardView) {
        if (cardView.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || !EquipmentCardHelpers.EQUIPMENT_TYPE.equalsIgnoreCase(card.get(Card.TYPE))
                || card.isLocation() || card.isUnique()
                || (Boolean.parseBoolean(card.get(Card.VEHICLE)) && hasAttachedVehicle().test(game, bearer))
                || (card.hasSubtype(HAVEN_SUBTYPE) && hasAttachedHaven(bearer))
                || forbidsCardOnBearer(game, bearer, card)
                || card.gameActions(game).noneMatch(ga -> ga.isAssignable(game, bearer))) {
            return false;
        }
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, cardView, GameActionType.ACTION, bearer, player, null,
                LibraryCombatHelpers.cardInt(card, Card.BLOOD_COST),
                LibraryCombatHelpers.cardInt(card, Card.POOL_COST), 0, 0,
                LibraryCombatHelpers.cardInt(card, Card.CONVICTION_COST), 0);
        return CardCostCalculator.canPayEffectiveCost(ctx);
    }

    /**
     * Builds {@code Poker} ({@code 101408}): 0 cost melee weapon ({@code oncePerRound(false)});
     * {@code strength+1} (aggravated vs Kiasyd); burns after strike resolution if all damage is
     * prevented by card(s) requiring {@code [for]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder poker(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    DamageType dmgType = (opp != null && hasClan(Clan.KIASYD).test(game, opp))
                            ? DamageType.AGGRAVATED : DamageType.NORMAL;
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                    if (amount > 0) {
                        int pktId = queueMinionStrikePacket(combat, striker, source, id, dmgType, amount);
                        if (source != null) {
                            source.set(POKER_STRIKE_PACKET_ID, pktId);
                            source.set(POKER_STRIKE_COMBAT_ID, combat.id());
                            source.set(POKER_STRIKE_INITIAL_AMOUNT, amount);
                            source.set(POKER_FORTITUDE_PREVENTED_AMOUNT, 0);
                        }
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Poker", 0, 0, false, false, false, null, isMinion(), null)
                .combatEffect(CombatEffectDefinition.builder(id + ":for_burn_watch")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .onRoundEnd((game, combat, eff) -> checkPokerBurnAfterDamageResolution(game, combat))
                        .onCombatEnd((game, combat, eff) -> checkPokerBurnAfterDamageResolution(game, combat))
                        .build())
                .weapon(WeaponDefinition.builder(strike)
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(false));
    }

    /**
     * Hook for {@link CombatView#preventDamage(UUID, UUID, String, int, int)}: records Fortitude
     * damage prevention applied to a {@code Poker} ({@code 101408}) strike packet.
     *
     * @param game              active game
     * @param combat            active combat view
     * @param isFortitudeSource {@code true} if the prevention source requires Fortitude ({@code [for]})
     * @param packet            damage packet receiving prevention
     * @param appliedAmount     positive damage points prevented
     */
    public static void recordPokerPrevention(
            Game game, CombatView combat, boolean isFortitudeSource, DamagePacket packet, int appliedAmount) {
        if (game == null || combat == null || !isFortitudeSource || packet == null || appliedAmount <= 0
                || packet.weaponEntityId() == null || !game.hasView(packet.weaponEntityId())) {
            return;
        }
        View weapon = game.getView(packet.weaponEntityId());
        if (weapon.isInPlay()
                && CARD_POKER.equals(weapon.optionalString(Attributes.CARD_ID).orElse(null))
                && combat.id().equals(weapon.optionalId(POKER_STRIKE_COMBAT_ID).orElse(null))
                && packet.packetId() == weapon.optionalInteger(POKER_STRIKE_PACKET_ID, -1)) {
            weapon.set(POKER_FORTITUDE_PREVENTED_AMOUNT,
                    weapon.optionalInteger(POKER_FORTITUDE_PREVENTED_AMOUNT, 0) + appliedAmount);
        }
    }

    /**
     * Hook for {@code CombatView.completeDamageResolution()} (and round/combat end fallback): burns
     * any in-play {@code Poker} ({@code 101408}) whose entire strike damage was prevented by
     * Fortitude ({@code [for]}) card(s).
     *
     * @param game   active game
     * @param combat active combat view
     */
    public static void checkPokerBurnAfterDamageResolution(Game game, CombatView combat) {
        if (game == null || combat == null) {
            return;
        }
        for (View v : game.views().toList()) {
            if (!v.isInPlay() || !CARD_POKER.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    || !combat.id().equals(v.optionalId(POKER_STRIKE_COMBAT_ID).orElse(null))) {
                continue;
            }
            int initial = v.optionalInteger(POKER_STRIKE_INITIAL_AMOUNT, 0);
            int forPrevented = v.optionalInteger(POKER_FORTITUDE_PREVENTED_AMOUNT, 0);
            v.set(POKER_STRIKE_PACKET_ID, (String) null);
            v.set(POKER_STRIKE_COMBAT_ID, (UUID) null);
            v.set(POKER_STRIKE_INITIAL_AMOUNT, (String) null);
            v.set(POKER_FORTITUDE_PREVENTED_AMOUNT, (String) null);
            if (initial > 0 && forPrevented >= initial) {
                StandardGameActions.burnPermanentToAshHeap(game, v);
            }
        }
    }

    /**
     * Builds {@code Polaris Coach} ({@code 101409}): 1 blood Vehicle/Haven (max 1 haven & 1 vehicle);
     * mandatory unlock-phase move 1 blood or burn; burn counter for {@code +1} stealth while acting;
     * forbids blocking or playing reactions during undirected actions or actions not directed at bearer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder polarisCoach(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Polaris Coach")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle()
                .subtype(HAVEN_SUBTYPE)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 1, 0, 0, null)))
                        .assignable(isVampire())
                        .usable(allOf(readyWithBlood(1), not(hasAttachedVehicle()),
                                (game, subject) -> subject != null && !hasAttachedHaven(subject)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":upkeep")
                        .name("Polaris Coach: Move 1 Blood or Burn")
                        .use()
                        .mandatory()
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to move 1 blood to Polaris Coach or burn Polaris Coach")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    if (av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0) >= 1).orElse(false)) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                "MOVE_BLOOD", "Move 1 blood to Polaris Coach"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem("BURN", "Burn Polaris Coach"));
                                    return items;
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null && provider != null && subject != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.view().phase() == Phase.UNLOCK
                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                && game.view().currentGameAction().isEmpty()
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && provider.optionalInteger(POLARIS_UPKEEP_ROUND, -1) != currentRound(game))
                        .evaluate((game, av) -> {
                            View coach = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (coach == null || bearer == null) {
                                return;
                            }
                            coach.set(POLARIS_UPKEEP_ROUND, currentRound(game));
                            if ("MOVE_BLOOD".equals(av.optionalString(Attributes.OPTION).orElse("BURN"))
                                    && bearer.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(bearer, 1);
                                coach.set(Attributes.COUNTERS, coach.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, coach);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Polaris Coach: Burn Counter for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Polaris Coach"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                && game.view().currentAction()
                                .filter(a -> subject.id().equals(a.actingMinionId())).isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(coach -> {
                            int cur = coach.optionalInteger(Attributes.COUNTERS, 0);
                            if (cur > 0) {
                                coach.set(Attributes.COUNTERS, cur - 1);
                            }
                        })))
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return LibraryCardSupport.isAttachedReadyBearer(game, source, candidateBlocker)
                                && isPolarisCoachActionForbidden(game, action, candidateBlocker);
                    }

                    @Override
                    public boolean isReactionCardForbidden(Game game, View source, View subject) {
                        return LibraryCardSupport.isAttachedReadyBearer(game, source, subject)
                                && game.view().currentAction()
                                .map(action -> isPolarisCoachActionForbidden(game, action, subject))
                                .orElse(false);
                    }
                });
    }

    /**
     * Returns {@code true} when {@code action} is undirected or not directed at {@code bearer}.
     *
     * @param game   current game instance
     * @param action ongoing action view, may be null
     * @param bearer vampire bearing {@code Polaris Coach}
     * @return {@code true} when blocking and reaction cards are forbidden
     */
    public static boolean isPolarisCoachActionForbidden(Game game, ActionView action, View bearer) {
        if (action == null || bearer == null) {
            return false;
        }
        if (!action.isDirected()) {
            return true;
        }
        if (action.targetMinionId().map(bearer.id()::equals).orElse(false)
                || action.optionalId(Attributes.TARGET).map(bearer.id()::equals).orElse(false)) {
            return false;
        }
        UUID targetCardId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (targetCardId != null && game != null && game.hasView(targetCardId)) {
            View tc = game.getView(targetCardId);
            if (bearer.id().equals(tc.id()) || bearer.id().equals(tc.attachedToId().orElse(null))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hook for reaction-card usability checks: returns {@code true} when {@code subject} bears an
     * active {@code Polaris Coach} ({@code 101409}) during an undirected or non-self-directed action.
     *
     * @param game    current game instance
     * @param subject candidate reacting vampire view
     * @return {@code true} when reaction cards are forbidden by {@code Polaris Coach}
     */
    public static boolean forbidsPolarisCoachReaction(Game game, View subject) {
        return game != null && subject != null && hasActiveEquipment(game, subject, CARD_POLARIS_COACH)
                && game.view().currentAction()
                .map(action -> isPolarisCoachActionForbidden(game, action, subject))
                .orElse(false);
    }

    /**
     * Builds {@code Powder of Rigidity} ({@code 101427}): 0 cost; unlocks acting minion during next
     * discard phase on equip; burn before range to forbid opponent {@code [pro]}/{@code [vic]} cards
     * and give opposing werewolf {@code -2} strength for combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder powderOfRigidity(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Powder of Rigidity", 0, 0, false, false, false, null, isMinion(),
                        (game, action) -> action.actingMinion().set(Attributes.UNLOCK_AT_END_OF_TURN, true))
                .combatEffect(CombatEffectDefinition.builder(id + ":werewolf_penalty")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(false)
                        .attributeEffect(NumericAttributeEffect.delta(
                                Attributes.STRENGTH, -2, "Powder of Rigidity (-2 strength vs werewolf)"))
                        .build())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Powder of Rigidity: Burn Before Range (Forbid [pro]/[vic] & -2 Strength vs Werewolf)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                        && c.isCombatant(subject.id())
                                        && !c.isEquipmentForbidden(subject.id())
                                        && Optional.of(subject.controllerId()).equals(c.impulsePlayerId()))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            if (provider == null || subject == null) {
                                return;
                            }
                            game.view().currentCombat().ifPresent(combat -> {
                                UUID oppId = combat.opposingMinionId(subject.id());
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                appendUuidCsv(combat, POWDER_FORBID_PRO_VIC_MINIONS, oppId);
                                if (game.hasView(oppId) && CryptCardHelpers.isWerewolf(game.getView(oppId))) {
                                    attachCombatEffectView(game, combat, id + ":werewolf_penalty",
                                            CombatEffectDuration.COMBAT, -1, oppId, null, id);
                                }
                                combat.recordImpulsePlay(subject.controllerId());
                            });
                        }));
    }

    /**
     * Hook for {@link CombatModifier#isDisciplineUsageForbidden(Game, CombatView, View, String)}:
     * returns {@code true} when {@code subject} is affected by {@code Powder of Rigidity} in
     * {@code combat} and {@code disciplineKey} is Protean ({@code [pro]}) or Vicissitude ({@code [vic]}).
     *
     * @param game          active game
     * @param combat        active combat view
     * @param subject       candidate combatant minion view
     * @param disciplineKey full discipline key or 3-letter code
     * @return {@code true} when {@code disciplineKey} is forbidden by {@code Powder of Rigidity}
     */
    public static boolean forbidsPowderOfRigidityDiscipline(
            Game game, CombatView combat, View subject, String disciplineKey) {
        if (game == null || combat == null || subject == null || disciplineKey == null || disciplineKey.isBlank()) {
            return false;
        }
        String norm = disciplineKey.trim().toLowerCase(Locale.ROOT);
        boolean isProOrVic = "pro".equals(norm) || "protean".equals(norm)
                || "vic".equals(norm) || "vicissitude".equals(norm);
        return isProOrVic && LibraryCardSupport.parseUuidCsv(
                combat.optionalString(POWDER_FORBID_PRO_VIC_MINIONS).orElse("")).contains(subject.id());
    }

    /**
     * Builds {@code Reliquary: Akunanse Remains} ({@code 101596}): unique Akunanse, 1 pool;
     * mandatory unlock choice of {@code [abo]/[ani]/[for]} for {@code +1} level until next unlock
     * (Akunanse), {@code +1} bleed, and {@code +1} capacity (Akunanse).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder reliquaryAkunanseRemains(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Reliquary: Akunanse Remains", 1, 0, true, false, false, Clan.AKUNANSE,
                        vampireOfClan(Clan.AKUNANSE), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && hasClan(Clan.AKUNANSE).test(host.game(), host))
                .attributeEffect(Attributes.CAPACITY, 1,
                        host -> host != null && hasClan(Clan.AKUNANSE).test(host.game(), host))
                .attributeEffect(akunanseChosenDisciplineEffect(Disciplines.ABOMBWE))
                .attributeEffect(akunanseChosenDisciplineEffect(Disciplines.ANIMALISM))
                .attributeEffect(akunanseChosenDisciplineEffect(Disciplines.FORTITUDE))
                .trigger(TriggerDefinitionBuilder.create(id + ":reset_unlock")
                        .name("Reliquary: Akunanse Remains: Clear Previous Discipline Choice")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(s -> s.isInPlay() && Objects.equals(context.subjectId(), s.controllerId()))
                                .ifPresent(s -> s.set(RELIQUARY_AKUNANSE_DISCIPLINE, (String) null))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_discipline")
                        .name("Reliquary: Akunanse Remains: Choose Discipline ([abo], [ani], or [for])")
                        .use()
                        .mandatory()
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose Abombwe, Animalism, or Fortitude for Reliquary: Akunanse Remains")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(Disciplines.ABOMBWE, "Abombwe"),
                                        new ArgumentPromptSpec.OptionItem(Disciplines.ANIMALISM, "Animalism"),
                                        new ArgumentPromptSpec.OptionItem(Disciplines.FORTITUDE, "Fortitude")))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) ->
                                isControllerPhaseWindowReady(game, provider, subject, Phase.UNLOCK, GameWindow.UNLOCK_PHASE)
                                        && provider.optionalInteger(RELIQUARY_AKUNANSE_CHOSEN_ROUND, -1) != currentRound(game))
                        .evaluate((game, av) -> av.provider().ifPresent(rel -> {
                            rel.set(RELIQUARY_AKUNANSE_DISCIPLINE,
                                    av.optionalString(Attributes.OPTION).orElse(Disciplines.ABOMBWE));
                            rel.set(RELIQUARY_AKUNANSE_CHOSEN_ROUND, currentRound(game));
                            game.reconcile();
                        })));
    }

    private static AttributeEffect akunanseChosenDisciplineEffect(String disciplineName) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return disciplineName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null
                        || !disciplineName.equals(provider.optionalString(RELIQUARY_AKUNANSE_DISCIPLINE).orElse(null))
                        || !hasClan(Clan.AKUNANSE).test(host.game(), host)) {
                    return current;
                }
                return incrementDisciplineValue(current, "Reliquary: Akunanse Remains");
            }
        };
    }

    /**
     * Builds {@code Reliquary: Biague} ({@code 101597}): 0 cost; unlock-phase peek at top card of
     * any Methuselah's library when bearer is a ready Laibon, revealing if disciplineless and
     * allowing optional 1-blood burn to look at that Methuselah's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder reliquaryBiague(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Reliquary: Biague", 0, 0, false, false, false, null, isMinion(), null)
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_unlock")
                        .name("Reliquary: Biague: Clear Unlock Phase Peek State")
                        .onPhaseEnd(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(rel -> {
                            rel.set(RELIQUARY_BIAGUE_REVEALED_PLAYER, (UUID) null);
                            rel.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                            rel.set(Attributes.PRIVATE_PEEK_HAND_TARGET, (UUID) null);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek_library")
                        .name("Reliquary: Biague: Look at Top Card of a Library")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose top library card to look at")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted() && !p.library().isEmpty())
                                        .map(View::id).toList())
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (!isControllerPhaseWindowReady(game, provider, subject, Phase.UNLOCK, GameWindow.UNLOCK_PHASE)
                                    || provider.optionalInteger(RELIQUARY_BIAGUE_USED_ROUND, -1) == currentRound(game)) {
                                return false;
                            }
                            View bearer = provider.attachedTo().orElse(null);
                            return LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer)
                                    && hasSect(Sect.LAIBON).test(game, bearer)
                                    && game.view().players().stream().anyMatch(p -> !p.isOusted() && !p.library().isEmpty());
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(rel -> {
                            rel.set(RELIQUARY_BIAGUE_USED_ROUND, currentRound(game));
                            av.optionalId(Attributes.TARGET_PLAYER).filter(game::hasView)
                                    .map(pid -> game.view().player(pid))
                                    .filter(t -> !t.library().isEmpty())
                                    .ifPresent(target -> {
                                        CardView top = target.library().getFirst();
                                        top.set(Attributes.PRIVATE_PEEK_VIEWER, av.controllerId());
                                        boolean hasDisc = top.optionalCard()
                                                .map(EquipmentShard1StubHelpersKtoR::requiresAnyDiscipline).orElse(false);
                                        if (!hasDisc) {
                                            game.view().set(Attributes.LAST_REVEALED_CARD, top.id());
                                            rel.set(RELIQUARY_BIAGUE_REVEALED_PLAYER, target.id());
                                            game.view().appendCurrentActionLogDetail("Reliquary: Biague revealed "
                                                    + top.optionalCard().map(Card::name).orElse("card"));
                                        } else {
                                            rel.set(RELIQUARY_BIAGUE_REVEALED_PLAYER, (UUID) null);
                                        }
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":look_hand")
                        .name("Reliquary: Biague: Burn 1 Blood to Look at Hand")
                        .use()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable((game, provider, subject) ->
                                isBearerPhaseWindowReady(game, provider, subject, Phase.UNLOCK, GameWindow.UNLOCK_PHASE)
                                        && provider.optionalId(RELIQUARY_BIAGUE_REVEALED_PLAYER).isPresent()
                                        && canPayBlood(1).test(game, subject))
                        .evaluate((game, av) -> {
                            View rel = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            UUID targetId = rel != null
                                    ? rel.optionalId(RELIQUARY_BIAGUE_REVEALED_PLAYER).orElse(null) : null;
                            if (rel == null || bearer == null || targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            StandardGameActions.payBlood(bearer, 1);
                            rel.set(RELIQUARY_BIAGUE_REVEALED_PLAYER, (UUID) null);
                            rel.set(Attributes.PRIVATE_PEEK_VIEWER, rel.controllerId());
                            rel.set(Attributes.PRIVATE_PEEK_HAND_TARGET, targetId);
                            game.view().player(targetId).hand()
                                    .forEach(c -> c.set(Attributes.PRIVATE_PEEK_VIEWER, rel.controllerId()));
                        }));
    }

    /**
     * Builds {@code Reliquary: Shango Remains} ({@code 101598}): Banu Haqim, 0 cost; on equip
     * remove Banu Haqim from ash heap or pay 1 pool for uncontrolled (or burn); once each player's
     * turn ({@code [ANK 20180719-4]}), outside combat, burn 1 blood for {@code +2} hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder reliquaryShangoRemains(String id) {
        Objects.requireNonNull(id, "Card id is null");
        AttributeEffect turnHandSizeEffect = new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.HAND_SIZE;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || !(host instanceof PlayerView target)
                        || !provider.optionalBoolean(RELIQUARY_SHANGO_HAND_SIZE_ACTIVE, false)
                        || !target.id().equals(provider.optionalId(RELIQUARY_SHANGO_HAND_SIZE_PLAYER).orElse(null))) {
                    return current;
                }
                int base = current != null && current.value() != null && !current.value().isBlank()
                        ? Integer.parseInt(current.value()) : 0;
                return current != null
                        ? current.alter(Integer.toString(base + 2), "Reliquary: Shango Remains (+2 hand size)")
                        : Value.of("2", "Reliquary: Shango Remains (+2 hand size)");
            }
        };

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Reliquary: Shango Remains", 0, 0, false, false, false, Clan.BANU_HAQIM,
                        vampireOfClan(Clan.BANU_HAQIM),
                        (game, action) -> action.sourceCard().filter(View::isInPlay).ifPresent(rel -> {
                            if (eligibleShangoBanuHaqimIds(game, action.actingPlayerId()).isEmpty()) {
                                StandardGameActions.burnPermanentToAshHeap(game, rel);
                                game.reconcile();
                            } else {
                                StandardGameActions.openFollowUpPrompt(
                                        game, id + ":remove_banu_haqim", action.actingPlayerId(),
                                        action.actingPlayerId(), action.id(),
                                        Map.of(Attributes.TARGET_CARD_2, rel.id().toString()));
                            }
                        }))
                .attributeEffect(turnHandSizeEffect)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_banu_haqim")
                        .name("Reliquary: Shango Remains: Remove Banu Haqim or Burn")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Banu Haqim in your ash heap or uncontrolled region to remove from the game")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> eligibleShangoBanuHaqimIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .evaluate(EquipmentShard1StubHelpersKtoR::resolveShangoRemove))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hand_size")
                        .name("Reliquary: Shango Remains: Burn 1 Blood for +2 Hand Size")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentCombat().isEmpty()
                                && game.view().currentGameAction().isEmpty()
                                && canPayBlood(1).test(game, subject)
                                && !provider.isUsedThisTurn(id + ":hand_size"))
                        .evaluate((game, av) -> {
                            View rel = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (rel == null || bearer == null) {
                                return;
                            }
                            StandardGameActions.payBlood(bearer, 1);
                            rel.markUsedThisTurn(id + ":hand_size");
                            rel.set(RELIQUARY_SHANGO_HAND_SIZE_ACTIVE, true);
                            rel.set(RELIQUARY_SHANGO_HAND_SIZE_PLAYER, rel.controllerId());
                            game.reconcile();
                        }))
                .trigger(clearAttributeOnTurnEnd(id + ":clear_turn", RELIQUARY_SHANGO_HAND_SIZE_ACTIVE))
                .trigger(clearAttributeOnLeavePlay(id + ":clear_leave", RELIQUARY_SHANGO_HAND_SIZE_ACTIVE));
    }

    private static void resolveShangoRemove(Game game, GameActionView av) {
        View rel = av.optionalId(Attributes.TARGET_CARD_2).filter(game::hasView).map(game::getView)
                .or(av::provider).orElse(null);
        if (rel == null || !rel.isInPlay()) {
            return;
        }
        PlayerView ctrl = av.controller().as(PlayerView.class);
        View chosen = av.optionalId(Attributes.TARGET_CARD).filter(game::hasView).map(game::getView).orElse(null);
        if (chosen == null || !ctrl.id().equals(chosen.ownerId()) || !hasClan(Clan.BANU_HAQIM).test(game, chosen)) {
            StandardGameActions.burnPermanentToAshHeap(game, rel);
            game.reconcile();
            return;
        }
        Region region = chosen.optionalEnum(Attributes.REGION, Region.class, null);
        if (region == Region.UNCONTROLLED && ctrl.pool() >= 1) {
            StandardGameActions.payPool(game, ctrl, 1);
        } else if (region != Region.ASH_HEAP) {
            StandardGameActions.burnPermanentToAshHeap(game, rel);
            game.reconcile();
            return;
        }
        chosen.set(Attributes.BLOOD, 0);
        chosen.moveTo(Region.REMOVED);
        ctrl.reconcile();
        game.reconcile();
    }

    private static List<UUID> eligibleShangoBanuHaqimIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        PlayerView player = game.view().player(playerId);
        List<UUID> result = new ArrayList<>();
        player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false)
                        && hasClan(Clan.BANU_HAQIM).test(game, c))
                .map(View::id).forEach(result::add);
        if (player.pool() >= 1) {
            player.uncontrolled().stream()
                    .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false)
                            && hasClan(Clan.BANU_HAQIM).test(game, c))
                    .map(View::id).forEach(result::add);
        }
        return result;
    }

    /**
     * Builds {@code Reliquary: Trinket} ({@code 101599}): 1 pool, max 1 per minion; {@code +1} hand
     * size for ready Laibon; {@code +1} stealth action choosing up to 3 hand cards at unblocked
     * resolution to discard and replace via {@link Events#drawToHandsize}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder reliquaryTrinket(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return simpleSingleEquipBuilder(id, "Reliquary: Trinket", 1, 0, false, null, isMinion(), null)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.HAND_SIZE, 1, "Reliquary: Trinket (+1 hand size)",
                        host -> host != null && isReady().test(host.game(), host)
                                && hasSect(Sect.LAIBON).test(host.game(), host)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Reliquary: Trinket: Discard Up to 3 Cards (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredSect(Sect.LAIBON)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!action.optionalBoolean("reliquaryDiscardPromptDone", false)
                                            && !ctrl.hand().isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, id + ":choose_discards", ctrl.id(), ctrl.id(), action.id());
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && !game.view().player(subject.controllerId()).hand().isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_discards")
                        .name("Reliquary: Trinket: Choose Up to 3 Cards to Discard")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose up to 3 cards from your hand to discard and replace")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id).toList())
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = av.controller().as(PlayerView.class);
                            int discarded = 0;
                            for (UUID cardId : LibraryCardSupport.parseUuidCsv(
                                    av.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                if (game.hasView(cardId)) {
                                    View card = game.getView(cardId);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                            && ctrl.id().equals(card.controllerId())) {
                                        card.moveTo(Region.ASH_HEAP);
                                        ctrl.enqueueDrawContext(DrawContext.discardReplacement(
                                                card.id(), card.optionalString(Attributes.CARD_ID).orElse(null)));
                                        discarded++;
                                    }
                                }
                            }
                            ctrl.reconcile();
                            if (discarded > 0) {
                                game.queue().push(Events.drawToHandsize(ctrl.id()));
                            }
                            av.optionalId(Attributes.ACTION).ifPresent(parentId -> {
                                game.views()
                                        .filter(v -> parentId.equals(v.id()))
                                        .filter(ActionView.class::isInstance)
                                        .map(ActionView.class::cast)
                                        .findFirst()
                                        .ifPresent(parent -> parent.set("reliquaryDiscardPromptDone", true));
                                game.queue().push(Events.resolveAction(parentId));
                            });
                        }));
    }

    /**
     * Builds {@code Righteous Blade} ({@code 102359}): Salubri melee weapon ({@code oncePerRound(false)},
     * {@code pressRequiresStrike(true)}) with {@code strength+1} and once-per-combat press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder righteousBlade(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Righteous Blade", 0, 0, false, false, false, Clan.SALUBRI, vampireOfClan(Clan.SALUBRI), null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(false)
                        .pressRequiresStrike(true)
                        .pressGrant(PressGrant.builder(id + ":press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Ritual Goblet} ({@code 102243}): unique, 1 pool; {@code +1} {@code [tha]} for
     * vampire bearer, {@code -1} blood rescue discount regardless of payer ({@code [PIB 20110918]}),
     * and once-per-turn optional unlock after rescuing a vampire from torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder ritualGoblet(String id) {
        Objects.requireNonNull(id, "Card id is null");
        AttributeEffect thaLevelEffect = new AttributeEffect() {
            @Override
            public String attribute() {
                return Disciplines.THAUMATURGY;
            }

            @Override
            public boolean test(View host) {
                return host != null && isVampire().test(host.game(), host);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return incrementDisciplineValue(current, "Ritual Goblet");
            }
        };

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Ritual Goblet", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(thaLevelEffect)
                .rescueCostModifier((game, source, actor, target) ->
                        actor != null && isVampire().test(game, actor)
                                && LibraryCardSupport.isAttachedReadyBearer(game, source, actor) ? -1 : 0)
                .trigger(TriggerDefinitionBuilder.create(id + ":watch_rescue")
                        .name("Ritual Goblet: Enable Optional Unlock After Rescue")
                        .onActionResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(goblet -> {
                            if (context.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            ActionView resolved = context.actionViewId().filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class)).orElse(null);
                            if (resolved != null && resolved.actionKind() == ActionKind.RESCUE
                                    && isVampire().test(game, resolved.actingMinion())
                                    && LibraryCardSupport.isAttachedReadyBearer(game, goblet, resolved.actingMinion())
                                    && !goblet.isUsedThisTurn(id + ":unlock")) {
                                goblet.set(RITUAL_GOBLET_UNLOCK_READY, true);
                            }
                        })))
                .trigger(clearAttributeOnTurnEnd(id + ":clear_turn", RITUAL_GOBLET_UNLOCK_READY))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Ritual Goblet: Unlock After Rescuing Vampire from Torpor")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && provider.optionalBoolean(RITUAL_GOBLET_UNLOCK_READY, false)
                                && !provider.isUsedThisTurn(id + ":unlock")
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            View goblet = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (goblet != null && bearer != null) {
                                bearer.set(Attributes.LOCKED, false);
                                goblet.set(RITUAL_GOBLET_UNLOCK_READY, (String) null);
                                goblet.markUsedThisTurn(id + ":unlock");
                            }
                        }));
    }

    /**
     * Builds {@code Ritual Scalpel} ({@code 101643}): unique Nagaraja with Burn Option, 0 cost;
     * {@code +1} hunt ({@code [RTR 20030519]}) and Nagaraja {@code (D)} action inflicting 1
     * unpreventable damage on a mortal (ally or retainer) to gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder ritualScalpel(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Ritual Scalpel", 0, 0, true, false, true, Clan.NAGARAJA, vampireOfClan(Clan.NAGARAJA), null)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int huntDelta(Game game, ActionView action, View source, View actingMinion) {
                        return LibraryCardSupport.isAttachedReadyBearer(game, source, actingMinion)
                                && hasClan(Clan.NAGARAJA).test(game, actingMinion) ? 1 : 0;
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inflict")
                        .name("Ritual Scalpel: Inflict 1 Unpreventable Damage on Mortal to Gain 2 Blood (D)")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredClan("Nagaraja")
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(target -> isMortalAllyOrRetainer(game, target))
                                        .ifPresent(target -> {
                                            inflictUnpreventableDamageOnMortal(game, target, 1);
                                            StandardGameActions.gainBloodCapped(action.actingMinion(), 2);
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a mortal ally or retainer")
                                .entityTypes(EntityType.MINION, EntityType.PERMANENT, EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isMortalAllyOrRetainer(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .assignable(vampireOfClan(Clan.NAGARAJA))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && game.views().anyMatch(v -> isMortalAllyOrRetainer(game, v))));
    }

    private static boolean isMortalAllyOrRetainer(Game game, View v) {
        if (game == null || v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        if (v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return true;
        }
        Card card = v.optionalCard().orElse(null);
        if (card == null || !MORTAL_SUBTYPE.equalsIgnoreCase(card.get(Card.SUBTYPE))) {
            return false;
        }
        return isAlly().test(game, v) || RETAINER_TYPE.equalsIgnoreCase(card.get(Card.TYPE));
    }

    private static void inflictUnpreventableDamageOnMortal(Game game, View target, int amount) {
        Card card = target.optionalCard().orElse(null);
        if (card != null && RETAINER_TYPE.equalsIgnoreCase(card.get(Card.TYPE))) {
            int next = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, next);
            if (next <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
            game.reconcile();
            return;
        }
        LibraryCardSupport.applyUnpreventableDamage(game, target, amount);
    }

    /**
     * Builds {@code Rowan Ring} ({@code 101655}): unique, 1 pool melee weapon ({@code oncePerRound(false)});
     * sends opposing vampire to torpor, sets {@link Attributes#NO_UNLOCK_IN_TORPOR} directly on the
     * victim ({@code [LSJ 19980831]}), and transfers the Ring (or burns it if victim cannot hold equipment).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder rowanRing(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                    if (opp == null || !isVampire().test(game, opp)) {
                        return;
                    }
                    opp.set(Attributes.NO_UNLOCK_IN_TORPOR, 1);
                    combat.recordPendingRegionChange(
                            new PendingRegionChange(opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    if (source != null) {
                        if (cannotHoldNonLocationEquipment(opp)) {
                            StandardGameActions.burnPermanentToAshHeap(game, source);
                        } else {
                            striker.detachView(source);
                            source.set(Attributes.CONTROLLER, opp.controllerId());
                            opp.attachView(source);
                        }
                        game.reconcile();
                    }
                })
                .build();
        return EquipmentCardHelpers.baseEquipBuilder(id, "Rowan Ring", 1, true, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike)
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .oncePerRound(false));
    }

    /**
     * Builds {@code Ruins of Ceoris} ({@code 101658}): unique Tremere antitribu location, 0 cost;
     * shared once-per-combat optional maneuver OR press for Tremere antitribu bearer.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder ruinsOfCeoris(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Ruins of Ceoris", 0, 0, true, true, false, Clan.TREMERE_ANTITRIBU,
                        vampireOfClan(Clan.TREMERE_ANTITRIBU), null)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .autoAttachInCombat(true)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .usableWhen((game, combat, minion, source) ->
                                        minion != null && hasClan(Clan.TREMERE_ANTITRIBU).test(game, minion))
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .usableWhen((game, combat, minion, source) ->
                                        minion != null && hasClan(Clan.TREMERE_ANTITRIBU).test(game, minion))
                                .build())
                        .build());
    }

    /**
     * Builds {@code Ruins of Villers Abbey, Belgium} ({@code 101660}): unique location, 0 cost;
     * round-1 before-range burn X blood for X optional maneuvers for that combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder ruinsOfVillersAbbeyBelgium(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Ruins of Villers Abbey, Belgium", 0, 0, true, true, false, null, isVampire(), null)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .autoAttachInCombat(false)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_for_maneuvers")
                        .name("Ruins of Villers Abbey: Burn X Blood for X Optional Maneuvers")
                        .use()
                        .allowOutOfTurn()
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of blood to burn for optional maneuvers")
                                .min(1)
                                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                                .unit("blood")
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentGameAction().isEmpty()
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && game.view().currentCombat()
                                .filter(c -> c.round() == 1
                                        && c.step() == CombatStep.BEFORE_RANGE
                                        && c.isCombatant(subject.id())
                                        && Optional.of(subject.controllerId()).equals(c.impulsePlayerId())
                                        && !c.id().equals(provider.optionalId(RUINS_VILLERS_USED_COMBAT_ID).orElse(null)))
                                .isPresent())
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            if (provider == null || bearer == null) {
                                return;
                            }
                            game.view().currentCombat().ifPresent(combat -> {
                                int x = Math.min(Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)),
                                        bearer.optionalInteger(Attributes.BLOOD, 0));
                                if (x <= 0) {
                                    return;
                                }
                                StandardGameActions.payBlood(bearer, x);
                                provider.set(RUINS_VILLERS_USED_COMBAT_ID, combat.id());
                                for (int i = 0; i < x; i++) {
                                    attachCombatEffectView(game, combat, id + ":maneuver",
                                            CombatEffectDuration.COMBAT, 1, bearer.id(), provider.id(), id);
                                }
                                combat.recordImpulsePlay(bearer.controllerId());
                            });
                        }));
    }

    // Shared internal helpers

    private static CardBuilder simpleSingleEquipBuilder(
            String id, String name, int poolCost, int bloodCost, boolean location, String clan,
            BiPredicate<Game, View> assignable, BiConsumer<Game, ActionView> afterEquip) {
        CardBuilder b = CardBuilder.create(id).name(name).type(EquipmentCardHelpers.EQUIPMENT_TYPE);
        if (poolCost > 0) {
            b.poolCost(poolCost);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (location) {
            b.location();
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        BiPredicate<Game, View> costUsable = poolCost > 0 ? readyWithPool(poolCost)
                : (bloodCost > 0 ? readyWithBlood(bloodCost) : isReadyAndUnlocked());
        return b.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.EQUIP)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveAttachCard(game, action, bloodCost, poolCost, 0, null);
                            if (afterEquip != null) {
                                afterEquip.accept(game, action);
                            }
                        }))
                .assignable(assignable)
                .usable(allOf(costUsable, notHasAttachedCard(id)))
                .usable(StandardGameActions.handProviderUsable()));
    }

    private static CardBuilder baseVehicleBuilder(
            String id, String name, int poolCost, BiConsumer<Game, ActionView> onEquipAction) {
        CardBuilder builder = CardBuilder.create(id).name(name)
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE).vehicle();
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
                .usable(allOf(poolCost > 0 ? readyWithPool(poolCost) : isReadyAndUnlocked(),
                        not(hasAttachedVehicle())))
                .usable(StandardGameActions.handProviderUsable()));
    }

    private static int queueMinionStrikePacket(
            CombatView combat, View striker, View weapon, String cardId, DamageType type, int amount) {
        int packetId = combat.nextDamageSequence();
        combat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(packetId)
                .targetMinionId(combat.opposingMinionId(striker.id()))
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(striker.id())
                .sourceCardId(cardId)
                .weaponEntityId(weapon != null ? weapon.id() : null)
                .damageType(type)
                .initialAmount(amount)
                .build());
        return packetId;
    }

    private static void attachCombatEffectView(
            Game game, CombatView combat, String defId, CombatEffectDuration duration,
            int uses, UUID subjectId, UUID sourceCardId, String cardId) {
        CombatEffectView.Builder b = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(defId)
                .duration(duration)
                .usesRemaining(uses)
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .cardId(cardId);
        if (sourceCardId != null) {
            b.sourceCardId(sourceCardId);
        }
        b.build();
        combat.reconcile();
    }

    private static boolean isOpposingCloseStrikeUsable(Game game, View provider, View subject) {
        return provider != null && provider.isInPlay() && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject != null
                && game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                        && c.range() == CombatRange.CLOSE
                        && c.isCombatant(subject.id())
                        && c.declaredStrike(subject.id()).isEmpty()
                        && provider.attachedToId().map(h -> c.opposingMinionId(subject.id()).equals(h)).orElse(false))
                .isPresent();
    }

    private static boolean isControllerPhaseWindowReady(
            Game game, View provider, View subject, Phase phase, GameWindow requiredWindow) {
        return game != null && provider != null
                && provider.isInPlay() && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId())
                && player.id().equals(game.view().activePlayerId())
                && game.view().phase() == phase
                && (requiredWindow == null || game.view().currentWindow() == requiredWindow)
                && game.view().currentGameAction().isEmpty();
    }

    private static boolean isBearerPhaseWindowReady(
            Game game, View provider, View subject, Phase phase, GameWindow requiredWindow) {
        return LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                && game.view().phase() == phase
                && (requiredWindow == null || game.view().currentWindow() == requiredWindow)
                && game.view().currentGameAction().isEmpty()
                && provider.controllerId().equals(game.view().activePlayerId());
    }

    private static TriggerDefinitionBuilder clearAttributeOnPhaseEnd(String id, Phase phase, String attr) {
        return TriggerDefinitionBuilder.create(id)
                .onPhaseEnd(phase).subjectScope(TriggerSubjectScope.SELF).matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(v -> v.set(attr, (String) null)));
    }

    private static TriggerDefinitionBuilder clearAttributeOnTurnEnd(String id, String attr) {
        return TriggerDefinitionBuilder.create(id)
                .onTurnEnd().subjectScope(TriggerSubjectScope.SELF).matchSubject(false)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(v -> v.set(attr, (String) null)));
    }

    private static TriggerDefinitionBuilder clearAttributeOnLeavePlay(String id, String attr) {
        return TriggerDefinitionBuilder.create(id)
                .onCardLeavePlay().subjectScope(TriggerSubjectScope.SELF).matchSubject(true)
                .effect((game, trigger, context) -> trigger.source(game).ifPresent(v -> v.set(attr, (String) null)));
    }

    private static int currentRound(Game game) {
        return game.view().optionalInteger(Attributes.ROUND, 1);
    }

    private static boolean isEquipmentLockedThisRound(CombatView combat, View equip) {
        return combat != null && equip != null
                && (combat.id() + ":" + combat.round())
                .equals(equip.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND).orElse(null));
    }

    private static Card resolvePacketWeaponCard(Game game, DamagePacket packet) {
        if (packet.weaponEntityId() != null && game.hasView(packet.weaponEntityId())) {
            return game.getView(packet.weaponEntityId()).optionalCard().orElse(null);
        }
        return packet.sourceCardId() != null ? game.cards().byId(packet.sourceCardId()) : null;
    }

    private static boolean cannotHoldNonLocationEquipment(View minion) {
        return minion == null
                || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || minion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || CARD_FORBIDDEN_EQUIP_ALLY.equals(minion.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static boolean hasAttachedHaven(View minion) {
        return minion != null && minion.attachedViews().stream()
                .anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                        && v.optionalCard().map(c -> c.hasSubtype(HAVEN_SUBTYPE)).orElse(false));
    }

    private static boolean hasActiveEquipment(Game game, View host, String cardId) {
        if (game == null || host == null || cardId == null || !host.isInPlay() || host.isAnyContested()
                || host.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return false;
        }
        return host.attachedViews().stream()
                .anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean cardRequiresDiscipline(Card card, GameActionDefinition gaDef, String fullDisc, String code) {
        if (card != null && card.get(fullDisc) != null) {
            return true;
        }
        return gaDef != null && gaDef.requiredDisciplines().stream()
                .anyMatch(d -> code.equalsIgnoreCase(d) || fullDisc.equalsIgnoreCase(d));
    }

    private static boolean csvContainsAnyIgnoreCase(String raw, Set<String> targets) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (targets.contains(token.trim().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static boolean requiresAnyDiscipline(Card card) {
        return card != null && ALL_DISCIPLINE_KEYS.stream().anyMatch(key -> card.get(key) != null);
    }

    private static Value<String> incrementDisciplineValue(Value<String> current, String sourceName) {
        DisciplineLevel level = DisciplineLevel.NONE;
        if (current != null && current.value() != null && !current.value().isBlank()) {
            try {
                level = DisciplineLevel.valueOf(current.value().trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                level = DisciplineLevel.NONE;
            }
        }
        DisciplineLevel next = level == DisciplineLevel.NONE ? DisciplineLevel.INFERIOR : DisciplineLevel.SUPERIOR;
        if (next == level && current != null) {
            return current;
        }
        return current != null
                ? current.alter(next.toString(), "+1 level from " + sourceName)
                : Value.of(next.toString(), "+1 level from " + sourceName);
    }

    private static List<UUID> uncontrolledVampireIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        return game.view().player(playerId).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id).toList();
    }

    private static long countStoredCards(Game game, View hostEquipment, String flagAttr) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(flagAttr, false)
                        && hostEquipment.id().equals(v.attachedToId().orElse(null)))
                .count();
    }

    private static void burnStoredCards(Game game, View hostEquipment, String flagAttr) {
        List<View> stored = game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(flagAttr, false)
                        && hostEquipment.id().equals(v.attachedToId().orElse(null)))
                .toList();
        for (View card : stored) {
            card.set(flagAttr, (String) null);
            card.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
            card.set(Attributes.ATTACHED_TO, (UUID) null);
            card.moveTo(Region.ASH_HEAP);
            if (game.hasView(card.ownerId())) {
                game.view().player(card.ownerId()).reconcile();
            }
        }
    }

    private static void appendUuidCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        Set<UUID> existing = new LinkedHashSet<>(
                LibraryCardSupport.parseUuidCsv(target.optionalString(attribute).orElse("")));
        existing.add(id);
        target.set(attribute, existing.stream().map(UUID::toString).collect(Collectors.joining(",")));
    }

    private static void removeUuidCsv(View target, String attribute, UUID id) {
        if (target == null || id == null) {
            return;
        }
        Set<UUID> existing = new LinkedHashSet<>(
                LibraryCardSupport.parseUuidCsv(target.optionalString(attribute).orElse("")));
        existing.remove(id);
        String encoded = existing.stream().map(UUID::toString).collect(Collectors.joining(","));
        target.set(attribute, encoded.isBlank() ? null : encoded);
    }
}
