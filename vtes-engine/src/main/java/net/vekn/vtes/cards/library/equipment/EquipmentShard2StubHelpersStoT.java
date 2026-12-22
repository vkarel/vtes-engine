package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Companion helper catalog for Slices 1 and 2 ({@code 101670}–{@code 101962},
 * {@code Sacré-Cœur Cathedral, France} through {@code The Textbook Damnation}) of Equipment Shard 2
 * ({@link EquipmentCardsStoZ}), providing full implementations for all 15 stubs and all 9 remediated
 * cards as well as shared serializable rules hooks.
 * <p>
 * All mutable per-card state is stored exclusively in serializable {@code Entity} attributes so
 * game state remains round-trip serializable at all times.
 */
public final class EquipmentShard2StubHelpersStoT {

    private EquipmentShard2StubHelpersStoT() {
    }

    // =========================================================================
    // Serializable Entity Attribute Keys
    // =========================================================================

    /**
     * Last known bearer UUID stored on {@code San Nicolás de los Servitas} ({@code 101677}) so
     * burning the location inflicts 2 unpreventable environmental damage even after detach.
     */
    public static final String SAN_NICOLAS_LAST_BEARER = "sanNicolasLastBearer";

    /**
     * Placing vampire UUID stored on {@code Shackles of Enkidu} ({@code 101733}) so its controller
     * dynamically follows that vampire's controller per {@code [RTR 19960708]}.
     */
    public static final String SHACKLES_OF_ENKIDU_PLACER = "shacklesOfEnkiduPlacer";

    /**
     * Combat round in which {@code Spike-Thrower} ({@code 101846}) queued strike damage.
     */
    public static final String SPIKE_THROWER_STRIKE_ROUND = "spikeThrowerStrikeRound";

    /**
     * Strike pass in which {@code Spike-Thrower} ({@code 101846}) queued strike damage.
     */
    public static final String SPIKE_THROWER_STRIKE_PASS = "spikeThrowerStrikePass";

    /**
     * Combat attribute recording the round in which {@code Sword of the Archangel} ({@code 102261})
     * struck.
     */
    public static final String SWORD_ARCHANGEL_STRIKE_ROUND = "swordArchangelStrikeRound";

    /**
     * Combat attribute recording the strike pass in which {@code Sword of the Archangel}
     * ({@code 102261}) struck.
     */
    public static final String SWORD_ARCHANGEL_STRIKE_PASS = "swordArchangelStrikePass";

    /**
     * Combat attribute recording the bearer UUID whose {@code Sword of the Archangel}
     * ({@code 102261}) strike resolution burned the opposing vampire.
     */
    public static final String SWORD_ARCHANGEL_BURNED_OPPONENT = "swordArchangelBurnedOpponent";

    /**
     * Turn round marker stored on {@code Talbot's Chainsaw} ({@code 101931}) ensuring its mandatory
     * unlock-phase weapon damage resolves once per unlock phase.
     */
    public static final String TALBOT_CHAINSAW_UNLOCK_ROUND = "talbotChainsawUnlockRound";

    /**
     * CSV of up to 3 top library card UUIDs stored on {@code Tapestry of Blood} ({@code 101936})
     * awaiting the acting Methuselah's optional burn choice.
     */
    public static final String TAPESTRY_TOP_CARDS = "tapestryTopCards";

    /**
     * Target Methuselah UUID stored on {@code Tapestry of Blood} ({@code 101936}) while the top-3
     * burn follow-up choice is open.
     */
    public static final String TAPESTRY_TARGET_PLAYER = "tapestryTargetPlayer";

    private static final String CARD_SAN_NICOLAS = "101677";
    private static final String CARD_SOUL_GEM_OF_ETRIUS = "101832";
    private static final String CARD_UNLEASH_HELLS_FURY = "102076";
    private static final String CARD_NON_EQUIP_ALLY = "102326";
    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_BRUJAH_ANTI = "Brujah antitribu";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_HARBINGER = "Harbinger of Skulls";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_SALUBRI = "Salubri";
    private static final String CLAN_TREMERE = "Tremere";

    // =========================================================================
    // Public Shared Engine Hooks (Soul Gem of Etrius, Sword of Nuln, San Nicolás)
    // =========================================================================

    /**
     * Returns {@code true} if {@code attached} is {@code Soul Gem of Etrius} ({@code 101832}),
     * which cannot be taken by a diablerizing vampire.
     *
     * @param attached candidate attached view on a diablerized victim, may be null
     * @return {@code true} when diablerie equipment transfer must skip {@code attached}
     */
    public static boolean isDiablerieTransferForbidden(View attached) {
        return attached != null
                && CARD_SOUL_GEM_OF_ETRIUS.equals(attached.optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Returns {@code true} when {@code View#burn(Region)} must leave an attached
     * {@code Soul Gem of Etrius} ({@code 101832}) unburned on a burning vampire so
     * {@link #resolveSoulGemOnVampireBurn(Game, View, Region, UUID, int)} can resolve its crypt-draw
     * effect during {@code handleBurnPermanent} ({@code [LSJ 20000113]}, {@code [LSJ 20010729]}).
     *
     * @param game         active game, may be null
     * @param host         host permanent being burned, may be null
     * @param attached     attached view on {@code host}, may be null
     * @param targetRegion destination burn region, may be null
     * @return {@code true} if burning {@code attached} should be deferred to the Soul Gem resolver
     */
    public static boolean shouldSkipAttachedBurnForSoulGem(
            Game game, View host, View attached, Region targetRegion) {
        if (game == null || host == null || attached == null || targetRegion != Region.ASH_HEAP) {
            return false;
        }
        return CARD_SOUL_GEM_OF_ETRIUS.equals(attached.optionalString(Attributes.CARD_ID).orElse(null))
                && attached.isInPlay()
                && !attached.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, attached)
                && isVampire().test(game, host);
    }

    /**
     * Resolves {@code Soul Gem of Etrius} ({@code 101832}) when its bearing vampire is burned to
     * {@link Region#ASH_HEAP}: draws the top card of the controller's crypt, puts the Gem on a
     * strictly younger vampire (ready at full blood) or Imbued (empty in incapacitated per
     * {@code [LSJ 20060323]}), otherwise moves the drawn card to uncontrolled and burns the Gem;
     * repeats recursively comparing against the newly burned vampire if self-contesting burns it
     * ({@code [RTR 20010711]}, {@code [LSJ 20030918]}, {@code [LSJ 20060620]}, {@code [LSJ 20100527]}).
     *
     * @param game                 active game
     * @param burnedVampire        the vampire being burned
     * @param targetRegion         destination region (triggers only on {@link Region#ASH_HEAP})
     * @param previousControllerId Methuselah controlling the burned vampire
     * @param burnedCapacity       evaluated capacity of the burned vampire
     */
    public static void resolveSoulGemOnVampireBurn(
            Game game,
            View burnedVampire,
            Region targetRegion,
            UUID previousControllerId,
            int burnedCapacity) {
        if (game == null || burnedVampire == null || targetRegion != Region.ASH_HEAP
                || previousControllerId == null || !isVampire().test(game, burnedVampire)) {
            return;
        }
        List<View> soulGems = burnedVampire.attachedViews().stream()
                .filter(v -> CARD_SOUL_GEM_OF_ETRIUS.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.isInPlay() && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v))
                .toList();
        if (soulGems.isEmpty()) {
            return;
        }
        PlayerView ctrl = game.hasView(previousControllerId)
                ? game.view().player(previousControllerId)
                : null;
        for (View gem : soulGems) {
            burnedVampire.detachView(gem);
            if (ctrl == null || ctrl.isOusted()) {
                StandardGameActions.burnPermanentToAshHeap(game, gem);
                continue;
            }
            resolveSingleSoulGemChain(game, ctrl, gem, burnedVampire.id(), burnedCapacity);
        }
    }

    private static void resolveSingleSoulGemChain(
            Game game,
            PlayerView ctrl,
            View gem,
            UUID burnedVampireId,
            int initialCapacity) {
        int currentCapacity = initialCapacity;
        int guard = 0;
        while (guard++ < 100) {
            ctrl.reconcile();
            List<CardView> crypt = ctrl.crypt();
            if (crypt.isEmpty()) {
                StandardGameActions.burnPermanentToAshHeap(game, gem);
                ctrl.reconcile();
                return;
            }
            CardView drawn = crypt.getFirst();
            boolean isDrawnImbued = drawn.optionalCard().map(Card::isImbued).orElse(false);
            int drawnCap = isDrawnImbued
                    ? LibraryCardSupport.startingLifeOf(drawn)
                    : drawn.integerValue(Attributes.CAPACITY, 0).value();

            if (drawnCap >= currentCapacity) {
                drawn.set(Attributes.CONTROLLER, ctrl.id());
                drawn.set(Attributes.INDEX, ctrl.uncontrolled().size());
                drawn.moveTo(Region.UNCONTROLLED);
                StandardGameActions.burnPermanentToAshHeap(game, gem);
                ctrl.reconcile();
                return;
            }

            if (wouldSelfContestUniqueCrypt(game, ctrl.id(), drawn, burnedVampireId)) {
                drawn.set(Attributes.CONTROLLER, ctrl.id());
                drawn.set(Attributes.INDEX, ctrl.ashHeap().size());
                drawn.moveTo(Region.ASH_HEAP);
                currentCapacity = drawnCap;
                ctrl.reconcile();
                continue;
            }

            drawn.set(Attributes.CONTROLLER, ctrl.id());
            drawn.set(Attributes.LOCKED, false);
            gem.set(Attributes.CONTROLLER, ctrl.id());
            if (isDrawnImbued) {
                drawn.set(Attributes.LIFE, 0);
                drawn.moveTo(Region.INCAPACITATED);
            } else {
                drawn.set(Attributes.BLOOD, drawnCap);
                drawn.moveTo(Region.READY);
            }
            drawn.attachView(gem);
            drawn.syncProvidedGameActions();
            gem.syncProvidedGameActions();
            if (!isDrawnImbued) {
                game.checkContest(drawn);
            }
            ctrl.reconcile();
            game.reconcile();
            return;
        }
        StandardGameActions.burnPermanentToAshHeap(game, gem);
        ctrl.reconcile();
    }

    private static boolean wouldSelfContestUniqueCrypt(
            Game game, UUID controllerId, View entering, UUID excludedBurnedId) {
        Card card = entering.optionalCard().orElse(null);
        if (card == null || !card.isUnique()) {
            return false;
        }
        String cardId = card.id();
        return game.views().anyMatch(v -> !v.id().equals(entering.id())
                && !v.id().equals(excludedBurnedId)
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && !v.optionalBoolean(Attributes.NON_CONTESTING, false)
                && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && (v.isInPlay() || v.isAnyContested()));
    }

    /**
     * Computes any remaining partial blood that must be spent when a vampire fails to fully mend
     * damage from {@code Sword of Nuln} ({@code 101920}) at double blood cost ({@code [LSJ 20090901]},
     * {@code [PIB 20130415]}), clearing {@link Attributes#SWORD_NULN_DAMAGE_PENDING} afterward.
     *
     * @param vampireView    damaged vampire view
     * @param effectiveNormal total normal damage (plus aggravated treated as normal) being mended
     * @param mendable       number of damage points already fully mended
     * @param costPerPoint   mending blood cost per point
     * @param remainingBlood blood remaining on {@code vampireView} after full mends
     * @return additional partial blood to burn (and record for {@code Taste of Vitae}), {@code >= 0}
     */
    public static int consumeSwordOfNulnPartialMendBlood(
            View vampireView, int effectiveNormal, int mendable, int costPerPoint, int remainingBlood) {
        if (vampireView == null) {
            return 0;
        }
        boolean pending = vampireView.optionalBoolean(Attributes.SWORD_NULN_DAMAGE_PENDING, false);
        vampireView.set(Attributes.SWORD_NULN_DAMAGE_PENDING, (String) null);
        if (!pending || costPerPoint <= 1 || effectiveNormal <= mendable || remainingBlood <= 0) {
            return 0;
        }
        int needed = (effectiveNormal - mendable) * costPerPoint;
        return Math.min(remainingBlood, needed);
    }

    /**
     * Applies the 2 unpreventable environmental damage burn trigger of
     * {@code San Nicolás de los Servitas} ({@code 101677}) if it has not already fired for this
     * burn, clearing {@link #SAN_NICOLAS_LAST_BEARER} so it cannot trigger twice.
     *
     * @param game             active game
     * @param burnedLocation   the burned {@code San Nicolás de los Servitas} view
     * @param previousBearerId optional bearer UUID captured before detach
     */
    public static void applySanNicolasBurnDamageIfApplicable(
            Game game, View burnedLocation, UUID previousBearerId) {
        if (game == null || burnedLocation == null
                || !CARD_SAN_NICOLAS.equals(burnedLocation.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        UUID trackedBearer = burnedLocation.optionalId(SAN_NICOLAS_LAST_BEARER).orElse(null);
        burnedLocation.set(SAN_NICOLAS_LAST_BEARER, (UUID) null);
        UUID bearerId = trackedBearer != null ? trackedBearer : previousBearerId;
        if (bearerId == null || !game.hasView(bearerId)) {
            return;
        }
        View bearer = game.getView(bearerId);
        if (!bearer.isInPlay() || !vampireOfClan(Clan.LASOMBRA).test(game, bearer)) {
            return;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat != null && combat.isCombatant(bearer.id())) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(bearer.id())
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(burnedLocation.id())
                    .sourceCardId(CARD_SAN_NICOLAS)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(2)
                    .unpreventable(true)
                    .build());
        } else {
            LibraryCardSupport.applyUnpreventableDamage(game, bearer, 2);
        }
    }

    // =========================================================================
    // 24 Card Factory Methods (Slices 1 & 2, Alphabetical)
    // =========================================================================

    /**
     * Builds {@code Sacré-Cœur Cathedral, France} ({@code 101670}): unique location equipment
     * costing 2 blood; any minion may equip it; allies cannot block the vampire bearing it.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sacreCoeurCathedral(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sacr\u00e9-C\u0153ur Cathedral, France", 0, 2, true, true, false, null, isMinion(), null)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return actor != null
                                && candidateBlocker != null
                                && LibraryCardSupport.isAttachedReadyBearer(game, source, actor)
                                && isVampire().test(game, actor)
                                && isAlly().test(game, candidateBlocker);
                    }
                });
    }

    /**
     * Builds {@code San Lorenzo de El Escorial, Spain} ({@code 101676}): unique location equipment
     * costing 1 blood; any minion may equip it; the vampire bearing it may steal up to 2 blood from
     * an uncontrolled minion in their controller's predator's uncontrolled region as a {@code +1}
     * stealth directed action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sanLorenzoDeElEscorial(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "San Lorenzo de El Escorial, Spain", 0, 1, true, true, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_blood")
                        .name("San Lorenzo de El Escorial, Spain: Steal up to 2 Blood from Predator's Uncontrolled Minion")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (!isVampire().test(game, actor)) {
                                        return;
                                    }
                                    PlayerView predator = action.actingPlayer().predator();
                                    if (predator == null || predator.isOusted()) {
                                        return;
                                    }
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null)
                                            != Region.UNCONTROLLED
                                            || !predator.id().equals(target.controllerId())) {
                                        return;
                                    }
                                    int stolen = Math.min(2, target.optionalInteger(Attributes.BLOOD, 0));
                                    if (stolen > 0) {
                                        StandardGameActions.payBlood(target, stolen);
                                        StandardGameActions.gainBloodCapped(actor, stolen);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an uncontrolled minion in your predator's uncontrolled region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> predatorUncontrolledWithBloodIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && !predatorUncontrolledWithBloodIds(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code San Nicolás de los Servitas} ({@code 101677}): unique Lasombra location
     * equipment costing 2 blood; cannot be contested (incoming copy burns in {@code Game.checkContest});
     * directed actions targeting this Lasombra cost 1 additional pool; if burned, inflicts 2
     * unpreventable environmental damage on this Lasombra.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sanNicolasDeLosServitas(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "San Nicol\u00e1s de los Servitas", 0, 2, true, true, false,
                        CLAN_LASOMBRA, vampireOfClan(Clan.LASOMBRA),
                        (game, action) -> action.sourceCard()
                                .filter(View::isInPlay)
                                .ifPresent(loc -> loc.set(SAN_NICOLAS_LAST_BEARER, action.actingMinionId())))
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.actionType() != GameActionType.ACTION
                                || !source.isInPlay() || source.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        View bearer = source.attachedTo().orElse(null);
                        if (bearer == null || !bearer.isInPlay() || bearer.isAnyContested()
                                || !vampireOfClan(Clan.LASOMBRA).test(context.game(), bearer)) {
                            return CostDelta.ZERO;
                        }
                        ActionView action = context.game().view().currentAction().orElse(null);
                        if (action != null && action.isDirected()
                                && action.targetMinionId().filter(bearer.id()::equals).isPresent()) {
                            return CostDelta.pool(1);
                        }
                        return CostDelta.ZERO;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":sync_bearer")
                        .name("San Nicol\u00e1s de los Servitas: Track Bearer")
                        .onStateCheck()
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(loc -> loc.attachedToId()
                                        .ifPresent(bid -> loc.set(SAN_NICOLAS_LAST_BEARER, bid)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_damage")
                        .name("San Nicol\u00e1s de los Servitas: Inflict 2 Unpreventable Environmental Damage on Burn")
                        .onCardBurned()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(loc -> {
                            UUID attachedId = loc.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            applySanNicolasBurnDamageIfApplicable(game, loc, attachedId);
                        })));
    }

    /**
     * Builds {@code The Sargon Fragment} ({@code 101681}): unique equipment costing 1 pool;
     * vampire bearer gets superior Necromancy ({@code [NEC]}) and may move a library card from
     * controller's ash heap to hand as an action costing 1 blood via {@code PAY_COST} (discarding
     * down afterward, with {@code [LSJ 20050228]} same-name fallback).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSargonFragment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Sargon Fragment", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":retrieve")
                        .name("The Sargon Fragment: Move Library Card from Ash Heap to Hand")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .variableBloodCost((game, action) -> 1)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    LibraryCardSupport.retrieveAshHeapLibraryCard(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card in your ash heap to move to your hand")
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> LibraryCardSupport.ashHeapLibraryCardIds(
                                        av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && readyWithBlood(1).test(game, subject)
                                        && !LibraryCardSupport.ashHeapLibraryCardIds(
                                                game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Seal of Veddartha} ({@code 101703}): unique equipment costing 1 pool; any minion
     * may equip it ({@code [LSJ 20030607]}, {@code [ANK 20180801]}); gains 1 counter per controller's
     * unlock phase up to 4 ({@code [LSJ 20070320-2]}); first 2 counters each grant +1 level of
     * {@code [dom]} and next 2 each grant +1 level of {@code [for]} to a vampire bearer; counters
     * reset when moved ({@code View.attachView}); capacity 6+ vampire may bleed at {@code +1} bleed
     * as a directed action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sealOfVeddartha(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Seal of Veddartha", 1, 0, true, false, false, null, isMinion(),
                        (game, action) -> action.sourceCard()
                                .ifPresent(seal -> seal.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0)))
                .attributeEffect(sealDisciplineEffect(Disciplines.DOMINATE, 0, 2))
                .attributeEffect(sealDisciplineEffect(Disciplines.FORTITUDE, 2, 2))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Seal of Veddartha: Bleed (+1 Bleed)")
                        .action(ActionDefinition.builder(id + ":bleed")
                                .bleed()
                                .baseBleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(allOf(isVampire(), hasMinCapacity(6)))
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && hasMinCapacity(6).test(game, subject)))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_counter")
                        .name("Seal of Veddartha: Add Counter During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(seal -> seal.isInPlay() && !seal.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, seal)
                                        && context.subjectId() != null
                                        && context.subjectId().equals(seal.controllerId())
                                        && seal.attachedTo().isPresent())
                                .ifPresent(seal -> {
                                    int cur = seal.optionalInteger(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0);
                                    if (cur <= 3) {
                                        seal.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, cur + 1);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                        .name("Seal of Veddartha: Clear Counters on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(seal -> seal.set(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0))));
    }

    /**
     * Builds {@code Shaal Fragment} ({@code 101732}): unique Harbinger of Skulls equipment with burn
     * option; {@code +2} hand size; any vampire may steal it from a ready uncontested bearer as a
     * directed action (respecting {@link Attributes#CANNOT_HAVE_OR_USE_EQUIPMENT} and {@code 102326}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shaalFragment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Shaal Fragment", 0, 0, true, false, true,
                        CLAN_HARBINGER, vampireOfClan(Clan.HARBINGER_OF_SKULLS), null)
                .attributeEffect(Attributes.HAND_SIZE, 2)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Shaal Fragment: Steal Equipment")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.sourceCard()
                                            .filter(eq -> eq.isInPlay() && !eq.isAnyContested()
                                                    && !CombatModifier.isPermanentSuppressed(game, eq))
                                            .ifPresent(eq -> LibraryCardSupport.transferEquipmentOrRetainer(
                                                    game, eq, actor));
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && !cannotHoldNonLocationEquipment(subject)
                                && !provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && provider.attachedTo()
                                        .filter(bearer -> isReady().test(game, bearer) && !bearer.isAnyContested())
                                        .isPresent()));
    }

    /**
     * Builds {@code Shackles of Enkidu} ({@code 101733}): unique Gangrel equipment costing 2 pool;
     * before range is determined, put on opposing minion (burning if forbidden per
     * {@code [LSJ 19980831]}) while retaining control ({@code [RTR 19960708]}) and end combat;
     * shackled minion does not unlock as normal ({@code [LSJ 20050114]}) and if a vampire burns 2
     * blood during controller's unlock phases ({@code [RTR 19971201]}); any minion may burn it as a
     * directed action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shacklesOfEnkidu(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Shackles of Enkidu", 2, 0, true, false, false,
                        CLAN_GANGREL, vampireOfClan(Clan.GANGREL),
                        (game, action) -> action.sourceCard().ifPresent(shackles -> {
                            shackles.set(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, false);
                            shackles.set(Attributes.SHACKLES_OF_ENKIDU_CONTROLLER, action.actingPlayerId());
                            shackles.set(SHACKLES_OF_ENKIDU_PLACER, (UUID) null);
                        }))
                .attributeEffect(shacklesDoesNotUnlockEffect())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":shackle")
                        .name("Shackles of Enkidu: Place on Opposing Minion and End Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !isVampire().test(game, subject)
                                    || provider.optionalBoolean(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, false)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.BEFORE_RANGE
                                    || !combat.isCombatant(subject.id())
                                    || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    || combat.isEquipmentForbidden(subject.id())
                                    || isEquipmentLockedUntilNextRound(combat, provider)) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            return oppId != null && game.hasView(oppId) && game.getView(oppId).isInPlay();
                        })
                        .evaluate((game, av) -> {
                            View shackles = av.provider().orElse(null);
                            View bearer = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (shackles == null || bearer == null || combat == null) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(bearer.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            UUID ctrlId = bearer.controllerId();
                            shackles.set(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, true);
                            shackles.set(Attributes.SHACKLES_OF_ENKIDU_CONTROLLER, ctrlId);
                            shackles.set(SHACKLES_OF_ENKIDU_PLACER, bearer.id());
                            bearer.detachView(shackles);
                            if (cannotHoldNonLocationEquipment(opp)) {
                                StandardGameActions.burnPermanentToAshHeap(game, shackles);
                            } else {
                                shackles.set(Attributes.CONTROLLER, ctrlId);
                                opp.attachView(shackles);
                                shackles.syncProvidedGameActions();
                            }
                            combat.enterEndOfCombat();
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Shackles of Enkidu: Burn Shackles")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(shackles -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, shackles);
                                            game.reconcile();
                                        })))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null && isReadyAndUnlocked().test(game, subject)))
                .trigger(TriggerDefinitionBuilder.create(id + ":sync_controller")
                        .name("Shackles of Enkidu: Sync Controller to Placing Vampire")
                        .onStateCheck()
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(sh -> sh.isInPlay()
                                        && sh.optionalBoolean(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, false))
                                .ifPresent(sh -> syncShacklesController(game, sh))))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn_blood")
                        .name("Shackles of Enkidu: Shackled Vampire Burns 2 Blood")
                        .onPhaseBegin(Phase.UNLOCK)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(sh -> sh.isInPlay() && !sh.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, sh)
                                        && sh.optionalBoolean(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, false))
                                .ifPresent(sh -> {
                                    syncShacklesController(game, sh);
                                    UUID ctrlId = shacklesControllerId(sh);
                                    if (context.subjectId() == null || !context.subjectId().equals(ctrlId)) {
                                        return;
                                    }
                                    sh.attachedTo()
                                            .filter(host -> host.isInPlay() && isVampire().test(game, host))
                                            .ifPresent(host -> LibraryCardSupport.burnUpToBlood(host, 2));
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_reset")
                        .name("Shackles of Enkidu: Clear Activation State on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(true)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .includeContested()
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(sh -> {
                            sh.set(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, (String) null);
                            sh.set(Attributes.SHACKLES_OF_ENKIDU_CONTROLLER, (UUID) null);
                            sh.set(SHACKLES_OF_ENKIDU_PLACER, (UUID) null);
                        })));
    }

    /**
     * Builds {@code Shilmulo Tarot} ({@code 101767}): unique Ravnos equipment; top 2 library cards
     * are moved face down out of play onto it before contest via
     * {@code StandardCardFollowUpActions.applyPreContestEquipEffects} ({@code [ANK 20221028]},
     * {@code [LSJ 20090506]}); while Ravnos bearer is ready, may draw a stored owned card instead
     * of from library; during controller's unlock phase, may store the top library card.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shilmuloTarot(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Shilmulo Tarot", 0, 0, true, false, false,
                        CLAN_RAVNOS, vampireOfClan(Clan.RAVNOS), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":store")
                        .name("Shilmulo Tarot: Store Top Library Card")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && game.view().phase() == Phase.UNLOCK
                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                && game.view().currentGameAction().isEmpty()
                                && subject.id().equals(game.view().activePlayerId())
                                && provider.attachedTo()
                                        .filter(bearer -> LibraryCardSupport.isAttachedReadyBearer(
                                                game, provider, bearer)
                                                && isVampire().test(game, bearer))
                                        .isPresent()
                                && provider.optionalInteger(Attributes.SHILMULO_TAROT_STORED_ROUND, -1)
                                        != game.view().optionalInteger(Attributes.ROUND, 1)
                                && !game.getView(provider.controllerId(), PlayerView.class).library().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(equipment -> {
                            int round = game.view().optionalInteger(Attributes.ROUND, 1);
                            equipment.set(Attributes.SHILMULO_TAROT_STORED_ROUND, round);
                            PlayerView ctrl = game.getView(equipment.controllerId(), PlayerView.class);
                            ctrl.library().stream().findFirst().ifPresent(card -> {
                                card.moveTo(Region.REMOVED);
                                equipment.attachView(card);
                            });
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("Shilmulo Tarot: Draw Stored Card (or Library)")
                        .use()
                        .optionalLibraryDrawSource()
                        .drawReplacementSelfDeclinable(true)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a stored card from Shilmulo Tarot to draw instead of from your library")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> av.provider()
                                        .map(eq -> shilmuloOwnedStoredCardIds(eq, av.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && !shilmuloOwnedStoredCardIds(provider, subject.id()).isEmpty()
                                && provider.attachedTo()
                                        .filter(bearer -> LibraryCardSupport.isAttachedReadyBearer(
                                                game, provider, bearer)
                                                && vampireOfClan(Clan.RAVNOS).test(game, bearer))
                                        .isPresent())
                        .evaluate((game, av) -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            View provider = av.provider().orElse(null);
                            Optional<UUID> targetOpt = av.optionalId(Attributes.TARGET_CARD);
                            if (provider != null && targetOpt.isPresent() && game.hasView(targetOpt.get())) {
                                View target = game.getView(targetOpt.get());
                                if (target instanceof CardView cv
                                        && player.id().equals(cv.ownerId())
                                        && Optional.of(provider.id()).equals(cv.attachedToId())) {
                                    provider.detachView(cv);
                                    cv.set(Attributes.INDEX, player.hand().size());
                                    cv.moveTo(Region.HAND);
                                    game.reconcile();
                                    return;
                                }
                            }
                            StandardGameActions.declineCurrentDrawReplacement(player, av);
                        }));
    }

    /**
     * Builds {@code The Signet of King Saul} ({@code 101781}): unique equipment costing 1 pool;
     * vampires with capacity 8 or more and {@code Unleash Hell's Fury} ({@code 102076},
     * {@code [ANK 20190501]}) cannot attempt to block the bearer.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSignetOfKingSaul(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Signet of King Saul", 1, 0, true, false, false, null, isMinion(), null)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        if (actor == null || candidateBlocker == null
                                || !LibraryCardSupport.isAttachedReadyBearer(game, source, actor)) {
                            return false;
                        }
                        if (CARD_UNLEASH_HELLS_FURY.equals(
                                candidateBlocker.optionalString(Attributes.CARD_ID).orElse(null))) {
                            return true;
                        }
                        return isVampire().test(game, candidateBlocker)
                                && candidateBlocker.integerValue(Attributes.CAPACITY, 0).value() >= 8;
                    }
                });
    }

    /**
     * Builds {@code Sire's Index Finger} ({@code 101785}): unique equipment; vampire bearer is
     * immune to frenzy cards.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder siresIndexFinger(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sire's Index Finger", 0, 0, true, false, false, null, isMinion(), null)
                .frenzyImmune(v -> v != null && isVampire().test(v.game(), v));
    }

    /**
     * Builds {@code Sniper Rifle} ({@code 101816}): gun costing 2 pool; {@code 2R} long-range-only
     * strike; if the bearer blocks, may set round-1 range to long before range is determined
     * (committing the initial strike to this weapon, recording impulse play, and respecting
     * {@code isRangeSetThisRound()}, contest, suppression, weapon prohibition, and
     * {@code Gift of Bellona}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sniperRifle(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sniper Rifle", 2, 0, false, false, false, null, isMinion(), null)
                .subtype("Weapon")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        2,
                                        DamageType.NORMAL,
                                        EquipmentCardHelpers.LONG_ONLY,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":set_long_range")
                        .name("Sniper Rifle: Set Range to Long")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null
                                    || combat.round() != 1
                                    || combat.step() != CombatStep.BEFORE_RANGE
                                    || combat.isRangeSetThisRound()
                                    || !combat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)
                                    || !subject.id().equals(combat.defendingMinionId())
                                    || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    || combat.isWeaponForbidden(subject.id())
                                    || isEquipmentLockedUntilNextRound(combat, provider)
                                    || isGiftOfBellonaDisabled(combat, provider)) {
                                return false;
                            }
                            String eligible = combat.optionalString(Attributes.SNIPER_RIFLE_ELIGIBLE).orElse("");
                            return Arrays.stream(eligible.split(","))
                                    .map(String::trim)
                                    .anyMatch(provider.id().toString()::equals);
                        })
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            View subject = av.subject().orElseThrow();
                            combat.setRangeBeforeDetermine(
                                    subject.id(), CombatRange.LONG, av.providerId().orElse(null));
                            combat.recordImpulsePlay(subject.controllerId());
                        }));
    }

    /**
     * Builds {@code Soul Gem of Etrius} ({@code 101832}): unique equipment; cannot be taken on
     * diablerie ({@link #isDiablerieTransferForbidden(View)}); when bearing vampire is burned, draws
     * top crypt card via {@link #resolveSoulGemOnVampireBurn(Game, View, Region, UUID, int)}.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder soulGemOfEtrius(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                id, "Soul Gem of Etrius", 0, 0, true, false, false, null, isMinion(), null);
    }

    /**
     * Builds {@code Spike-Thrower} ({@code 101846}): non-gun ranged weapon costing 1 pool;
     * {@code 1R} long-range-only strike usable once per round ({@code [ANK 20230316]}); if any
     * damage from this strike is inflicted on an opposing vampire, sets
     * {@link Attributes#SKIP_NEXT_UNLOCK} on that vampire ({@code [LSJ 20050114]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spikeThrower(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.LONG_ONLY)
                .fixedDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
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
                            .initialAmount(1)
                            .build());
                    if (source != null) {
                        source.set(SPIKE_THROWER_STRIKE_ROUND, combat.round());
                        source.set(SPIKE_THROWER_STRIKE_PASS, combat.strikePass());
                        ensureCombatTrackerAttached(game, combat, id + ":skip_unlock_tracker", striker.id(), source.id(), id);
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Spike-Thrower", 1, 0, false, false, false, null, isMinion(), null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike)
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .oncePerRound(true))
                .combatEffect(CombatEffectDefinition.builder(id + ":skip_unlock_tracker")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHand) -> {
                            UUID bearerId = eff.subjectId().orElse(null);
                            if (bearerId == null || opposingStrikeDamage <= 0
                                    || !victimId.equals(combat.opposingMinionId(bearerId))) {
                                return;
                            }
                            resolveSourceCard(game, eff).ifPresent(weapon -> {
                                if (weapon.optionalInteger(SPIKE_THROWER_STRIKE_ROUND, 0) == combat.round()
                                        && weapon.optionalInteger(SPIKE_THROWER_STRIKE_PASS, -1)
                                        == combat.strikePass()) {
                                    weapon.set(SPIKE_THROWER_STRIKE_ROUND, 0);
                                    weapon.set(SPIKE_THROWER_STRIKE_PASS, -1);
                                    if (game.hasView(victimId)) {
                                        View victim = game.getView(victimId);
                                        if (isVampire().test(game, victim)) {
                                            victim.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                        }
                                    }
                                }
                            });
                        })
                        .onRoundEnd((game, combat, eff) -> resolveSourceCard(game, eff).ifPresent(weapon -> {
                            weapon.set(SPIKE_THROWER_STRIKE_ROUND, 0);
                            weapon.set(SPIKE_THROWER_STRIKE_PASS, -1);
                        }))
                        .onCombatEnd((game, combat, eff) -> resolveSourceCard(game, eff).ifPresent(weapon -> {
                            weapon.set(SPIKE_THROWER_STRIKE_ROUND, 0);
                            weapon.set(SPIKE_THROWER_STRIKE_PASS, -1);
                        })));
    }

    /**
     * Builds {@code Sport Bike} ({@code 101856}): vehicle equipment costing 1 pool; {@code +1}
     * intercept; max 1 vehicle per minion enforced automatically via {@code .vehicle()}.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sportBike(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sport Bike", 1, 0, false, false, false, null, isMinion(), null)
                .vehicle()
                .attributeEffect(Attributes.INTERCEPT, 1);
    }

    /**
     * Builds {@code Starshell Grenade Launcher} ({@code 101860}): non-gun ranged weapon costing 2
     * pool; {@code 1R} aggravated long-range-only strike usable once per combat; bearer may lock
     * while holding action impulse before resolution ({@code [ANK 20200607]}, {@code [LSJ 20020612]},
     * {@code [LSJ 20010702]}) to give the acting minion {@code -1} stealth for the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder starshellGrenadeLauncher(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Starshell Grenade Launcher", 2, 0, false, false, false, null, isMinion(), null)
                .notGun()
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        1,
                                        DamageType.AGGRAVATED,
                                        EquipmentCardHelpers.LONG_ONLY,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .oncePerCombat(true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_stealth")
                        .name("Starshell Grenade Launcher: Lock Bearer for -1 Stealth")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && (action.state() == ActionState.SELECT_BLOCKERS
                                    || action.state() == ActionState.BLOCK_ATTEMPT)
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId());
                        })
                        .evaluate((game, av) -> {
                            View bearer = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (bearer == null || action == null) {
                                return;
                            }
                            bearer.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - 1);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            action.enforceBlockRestrictions();
                        }));
    }

    /**
     * Builds {@code Stolen Police Cruiser} ({@code 101872}): vehicle equipment (0 cost, {@code +1}
     * stealth equip action); Anarch bearer gets {@code +1} bleed and allies / younger vampires get
     * {@code -1} intercept against them; any vampire may burn it as a directed action costing 1 pool
     * to lock the Anarch bearer and set {@link Attributes#SKIP_NEXT_UNLOCK}.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stolenPoliceCruiser(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Stolen Police Cruiser", 0, 0, false, false, false, null, isMinion(), null)
                .vehicle()
                .subtype("Vehicle")
                .actionModifier(LibraryActionModifiers.stolenPoliceCruiserModifier())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Stolen Police Cruiser: Burn Vehicle")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .variablePoolCost((game, action) -> 1)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(cruiser -> {
                                            View host = cruiser.attachedToId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .orElse(null);
                                            StandardGameActions.burnPermanentToAshHeap(game, cruiser);
                                            if (host != null && host.isInPlay()
                                                    && hasSect(Sect.ANARCH).test(game, host)) {
                                                host.set(Attributes.LOCKED, true);
                                                host.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            }
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null && readyWithPool(1).test(game, subject)));
    }

    /**
     * Builds {@code Sword of Judgment} ({@code 101919}): unique Brujah antitribu melee weapon
     * costing 2 pool; usable only by a Brujah antitribu ({@code [ANK 20180719-3]}); deals
     * {@code strength+1} damage and grants 1 optional limited additional strike per round in
     * {@link CombatStep#GAIN_ADDITIONAL_STRIKE} regardless of strike used ({@code [LSJ 20030213-2]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfJudgment(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sword of Judgment", 2, 0, true, false, false,
                        CLAN_BRUJAH_ANTI, vampireOfClan(Clan.BRUJAH_ANTITRIBU), null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .usableBy(vampireOfClan(Clan.BRUJAH_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":additional_strike")
                        .name("Sword of Judgment: Gain 1 Optional Limited Additional Strike")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !vampireOfClan(Clan.BRUJAH_ANTITRIBU).test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null
                                    && combat.step() == CombatStep.GAIN_ADDITIONAL_STRIKE
                                    && combat.isCombatant(subject.id())
                                    && Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    && !combat.isEquipmentForbidden(subject.id())
                                    && !combat.isWeaponForbidden(subject.id())
                                    && !isEquipmentLockedUntilNextRound(combat, provider)
                                    && !isGiftOfBellonaDisabled(combat, provider)
                                    && !combat.hasRoundUsedAction(provider.id() + ":additional_strike")
                                    && combat.canGainLimitedAdditionalStrike(subject.id());
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (provider == null || subject == null || combat == null) {
                                return;
                            }
                            combat.markRoundUsedAction(provider.id() + ":additional_strike");
                            combat.addLimitedAdditionalStrike(subject.id());
                            combat.recordImpulsePlay(subject.controllerId());
                        }));
    }

    /**
     * Builds {@code Sword of Nuln} ({@code 101920}): unique Tremere melee weapon costing 1 pool;
     * {@code strength} normal damage; vampires must spend twice the normal blood to heal damage from
     * its strikes ({@code [LSJ 20090901]}, {@code [LSJ 20031219]}, {@code [PIB 20130415]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfNuln(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String doubleMendDefId = id + ":double_mend";
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(0)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()));
                    if (amount <= 0) {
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
                            .initialAmount(amount)
                            .build());
                    if (oppId != null && game.hasView(oppId)) {
                        View opp = game.getView(oppId);
                        if (isVampire().test(game, opp)) {
                            opp.set(Attributes.SWORD_NULN_DAMAGE_PENDING, true);
                            CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(doubleMendDefId)
                                    .duration(CombatEffectDuration.STRIKE)
                                    .usesRemaining(1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(oppId)
                                    .sourceCardId(source != null ? source.id() : null)
                                    .cardId(id)
                                    .build();
                            combat.reconcile();
                        }
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sword of Nuln", 1, 0, true, false, false,
                        CLAN_TREMERE, vampireOfClan(Clan.TREMERE), null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(doubleMendDefId)
                        .duration(CombatEffectDuration.STRIKE)
                        .mendingBloodCostPerPoint(2))
                .combatEffect(CombatEffectDefinition.builder(id + ":cleanup")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .onRoundEnd((game, combat, eff) -> clearSwordOfNulnPending(game, combat))
                        .onCombatEnd((game, combat, eff) -> clearSwordOfNulnPending(game, combat)));
    }

    /**
     * Builds {@code Sword of the Archangel} ({@code 102261}): unique Salubri melee weapon costing 2
     * pool; {@code strength+1} aggravated strike; once per combat Salubri bearer may burn 1 blood in
     * {@link GameWindow#CANCEL_WINDOW} with priority to cancel an opposing grapple or aim card; once
     * per turn, if the opposing vampire is burned during this weapon's strike resolution and the
     * bearer remains ready, the bearer may unlock in {@link CombatStep#END_OF_COMBAT}.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfTheArchangel(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(1)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                    if (amount <= 0) {
                        return;
                    }
                    combat.set(Attributes.SWORD_ARCHANGEL_STRUCK_BY, striker.id());
                    combat.set(SWORD_ARCHANGEL_STRIKE_ROUND, combat.round());
                    combat.set(SWORD_ARCHANGEL_STRIKE_PASS, combat.strikePass());
                    if (source != null) {
                        ensureCombatTrackerAttached(game, combat, id + ":burn_tracker", striker.id(), source.id(), id);
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .weaponEntityId(source != null ? source.id() : null)
                            .damageType(DamageType.AGGRAVATED)
                            .initialAmount(amount)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sword of the Archangel", 2, 0, true, false, false,
                        CLAN_SALUBRI, vampireOfClan(Clan.SALUBRI), null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(id + ":burn_tracker")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(false)
                        .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHand) -> {
                            UUID bearerId = eff.subjectId().orElse(null);
                            if (bearerId == null
                                    || !bearerId.equals(combat.optionalId(Attributes.SWORD_ARCHANGEL_STRUCK_BY).orElse(null))
                                    || combat.optionalInteger(SWORD_ARCHANGEL_STRIKE_ROUND, -1) != combat.round()
                                    || combat.optionalInteger(SWORD_ARCHANGEL_STRIKE_PASS, -1) != combat.strikePass()
                                    || !victimId.equals(combat.opposingMinionId(bearerId))
                                    || !game.hasView(victimId)) {
                                return;
                            }
                            View victim = game.getView(victimId);
                            boolean burnedVampire = isVampire().test(game, victim)
                                    && (victim.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                    || combat.pendingRegionChange(victimId)
                                            .map(c -> c.targetRegion() == Region.ASH_HEAP)
                                            .orElse(false));
                            if (burnedVampire) {
                                combat.set(SWORD_ARCHANGEL_BURNED_OPPONENT, bearerId);
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_grapple_or_aim")
                        .name("Sword of the Archangel: Cancel Grapple or Aim Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.SALUBRI))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !vampireOfClan(Clan.SALUBRI).test(game, subject)
                                    || !canPayBlood(1).test(game, subject)) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || !combat.isCombatant(subject.id())
                                    || combat.isWeaponForbidden(subject.id())
                                    || isEquipmentLockedUntilNextRound(combat, provider)
                                    || provider.isUsedInCombat("cancel")) {
                                return false;
                            }
                            GameActionView currentGa = game.view().currentGameAction().orElse(null);
                            if (currentGa == null) {
                                return false;
                            }
                            UUID oppId = combat.opposingMinionId(subject.id());
                            if (!oppId.equals(currentGa.subjectId().orElse(null))) {
                                return false;
                            }
                            return LibraryCardSupport.cancelWindowCard(currentGa)
                                    .map(c -> c.isGrapple() || c.isAim())
                                    .orElse(false);
                        })
                        .evaluate((game, actionView) -> {
                            actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            actionView.provider().ifPresent(p -> p.markUsedInCombat("cancel"));
                            actionView.cancelParent();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Sword of the Archangel: Unlock at End of Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !subject.optionalBoolean(Attributes.LOCKED, false)
                                    || provider.isUsedThisTurn("unlock")
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            return combat != null
                                    && combat.step() == CombatStep.END_OF_COMBAT
                                    && combat.isCombatant(subject.id())
                                    && combat.isCombatantReadyAndStaying(subject.id())
                                    && !combat.isEquipmentForbidden(subject.id())
                                    && Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    && Optional.of(subject.id()).equals(
                                            combat.optionalId(SWORD_ARCHANGEL_BURNED_OPPONENT));
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.markUsedThisTurn("unlock"));
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                            game.view().currentCombat().ifPresent(combat ->
                                    av.subject().ifPresent(s -> combat.recordImpulsePlay(s.controllerId())));
                        }));
    }

    /**
     * Builds {@code Sword of Troile} ({@code 101922}): unique Brujah melee weapon costing 3 pool;
     * {@code strength+2} damage; vampire bearer gets superior {@code [POT]} and superior {@code [PRE]};
     * each strike bearer makes at close range must be with this weapon if possible; bearer cannot use
     * maneuvers to go to long range.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfTroile(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Sword of Troile", 3, 0, true, false, false,
                        CLAN_BRUJAH, vampireOfClan(Clan.BRUJAH), null)
                .attributeEffect(Disciplines.POTENCE, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .attributeEffect(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 2, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(id + ":no_long_maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .maneuverToLongForbidden(true))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game, CombatView combat, View source, View striker, StrikeCandidate candidate) {
                        if (combat == null || source == null || striker == null || candidate == null
                                || combat.range() != CombatRange.CLOSE
                                || candidate.kind() == StrikeKind.NONE
                                || !LibraryCardSupport.isAttachedReadyBearer(game, source, striker)) {
                            return Optional.empty();
                        }
                        if (!canStrikeWithSwordOfTroile(combat, striker.id(), source)) {
                            return Optional.empty();
                        }
                        if (candidate.kind() != StrikeKind.WEAPON_STRIKE
                                || !source.id().equals(candidate.weaponCardId())) {
                            return Optional.of("Each close-range strike must be made with Sword of Troile if possible");
                        }
                        return Optional.empty();
                    }
                });
    }

    /**
     * Builds {@code Talbot's Chainsaw} ({@code 101931}): unique non-melee close weapon costing 3
     * pool; {@code 3} damage; mandatory round-1 press to continue combat; prevent 1 damage each
     * combat ({@code [LSJ 19971215]}); mandatory unlock-phase 3 unpreventable weapon damage to a
     * controlled ready minion ({@code [LSJ 20090304-1]}); bearer cannot hunt; bearer may enter combat
     * as a {@code +1} stealth directed action ({@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder talbotsChainsaw(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Talbot's Chainsaw", 3, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Attributes.CANNOT_HUNT, "true")
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.fixedDamage(
                                        id + ":strike",
                                        StrikeKind.WEAPON_STRIKE,
                                        3,
                                        DamageType.NORMAL,
                                        EquipmentCardHelpers.CLOSE_ONLY,
                                        false))
                        .weaponType(WeaponDefinition.WeaponType.OTHER)
                        .pressGrant(PressGrant.builder(id + ":press")
                                .mandatory()
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combatView, minion, source) ->
                                        combatView instanceof CombatView c && c.round() == 1)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(1)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Talbot's Chainsaw: Enter Combat (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .baseStealth(1)
                                .directed(true)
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
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_damage")
                        .name("Talbot's Chainsaw: Inflict 3 Unpreventable Weapon Damage")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isTalbotChainsawUnlockPending(game, provider, subject))
                        .mandatory((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v ->
                                id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        && isTalbotChainsawUnlockPending(game, v, player)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion you control to take 3 unpreventable weapon damage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .candidates(av -> controlledReadyMinionIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(chainsaw -> {
                            chainsaw.set(TALBOT_CHAINSAW_UNLOCK_ROUND,
                                    game.view().optionalInteger(Attributes.ROUND, 1));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(target -> target.isInPlay()
                                            && isReady().test(game, target)
                                            && !CombatModifier.isImmuneToSourceDamage(game, target, chainsaw))
                                    .ifPresent(target -> LibraryCardSupport.applyUnpreventableDamage(game, target, 3));
                        })));
    }

    /**
     * Builds {@code Talith} ({@code 101932}): Ravnos melee weapon (0 cost); {@code strength+1}
     * damage; a Ravnos bearer may use it to {@code strike: burn weapon with first strike} when the
     * opposing minion has a weapon to burn ({@code [RTR 19980928]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder talith(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String burnWeaponId = id + ":burn_weapon";
        StrikeDefinition burnWeaponStrike = StrikeDefinition.builder(burnWeaponId, StrikeKind.SPECIAL)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .firstStrike(true)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    source.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(w -> w.isInPlay() && !w.isAnyContested()
                                    && oppId.equals(w.attachedToId().orElse(null))
                                    && w.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                            .ifPresent(weapon -> {
                                StandardGameActions.burnPermanentToAshHeap(game, weapon);
                                combat.recordCombatLog("STRIKE", striker.id(), "Burned opposing weapon with Talith");
                            });
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Talith", 0, 0, false, false, false,
                        CLAN_RAVNOS, vampireOfClan(Clan.RAVNOS), null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(burnWeaponId)
                        .duration(CombatEffectDuration.STRIKE)
                        .strikeDefinition(burnWeaponStrike))
                .providedGameAction(GameActionDefinitionBuilder.create(burnWeaponId)
                        .name("Talith: Strike: Burn Weapon (First Strike)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an opposing weapon to burn")
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> opposingWeaponIds(av.game(), av.subject().orElse(null)))
                                .build())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !vampireOfClan(Clan.RAVNOS).test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null || combat.step() != CombatStep.CHOOSE_STRIKES
                                    || combat.range() != CombatRange.CLOSE
                                    || !combat.isCombatant(subject.id())
                                    || !Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                    || combat.declaredStrike(subject.id()).isPresent()
                                    || combat.isWeaponForbidden(subject.id())
                                    || isEquipmentLockedUntilNextRound(combat, provider)
                                    || isGiftOfBellonaDisabled(combat, provider)
                                    || opposingWeaponIds(game, subject).isEmpty()) {
                                return false;
                            }
                            if (combat.strikePass() == 0
                                    && combat.committedStrikeSource(subject.id())
                                            .filter(c -> !c.equals(provider.id())).isPresent()) {
                                return false;
                            }
                            StrikeCandidate cand = StrikeCandidate.builder(StrikeKind.SPECIAL)
                                    .weaponCardId(provider.id())
                                    .sourceCardId(provider.id())
                                    .strikeDefinitionId(burnWeaponId)
                                    .firstStrike(true)
                                    .allowedRanges(CombatRange.CLOSE)
                                    .build();
                            return combat.strikeRestrictionReason(subject.id(), cand).isEmpty();
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID targetWeaponId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (provider == null || subject == null || combat == null || targetWeaponId == null) {
                                return;
                            }
                            CombatEffectView eff = CombatEffectView.builder(game)
                                    .combatId(combat.id())
                                    .definitionId(burnWeaponId)
                                    .duration(CombatEffectDuration.STRIKE)
                                    .usesRemaining(1)
                                    .index(combat.nextEffectSequence())
                                    .subjectId(subject.id())
                                    .sourceCardId(provider.id())
                                    .cardId(id)
                                    .build();
                            eff.set(Attributes.TARGET_CARD, targetWeaponId);
                            combat.reconcile();
                            combat.chooseStrike(
                                    subject.controllerId(),
                                    StrikeKind.SPECIAL,
                                    provider.id(),
                                    eff.id(),
                                    burnWeaponId,
                                    true,
                                    false);
                        }));
    }

    /**
     * Builds {@code Tapestry of Blood} ({@code 101936}): unique equipment costing 1 blood; any
     * minion may equip it ({@code [LSJ 20030607]}); vampire bearer may take a {@code +1} stealth
     * action costing 1 blood to look at the top 3 cards of any Methuselah's library, burn up to 1,
     * and unlock at end of turn; bearer gains 1 blood when a Gehenna event is played.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tapestryOfBlood(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Tapestry of Blood", 0, 1, true, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":scry_burn")
                        .name("Tapestry of Blood: Look at Top 3 Library Cards and Burn up to 1 (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> 1)
                                .resolveAction((game, action) -> {
                                    if (!isEquipmentStillAttachedToActor(game, action, id)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                    View tapestry = action.sourceCard().orElse(null);
                                    UUID targetPlayerId = action.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                                    if (tapestry == null || targetPlayerId == null || !game.hasView(targetPlayerId)) {
                                        return;
                                    }
                                    PlayerView targetPlayer = game.view().player(targetPlayerId);
                                    targetPlayer.reconcile();
                                    List<CardView> top3 = targetPlayer.library().stream().limit(3).toList();
                                    if (top3.isEmpty()) {
                                        return;
                                    }
                                    String csv = top3.stream()
                                            .map(c -> c.id().toString())
                                            .reduce((a, b) -> a + "," + b)
                                            .orElse("");
                                    tapestry.set(TAPESTRY_TOP_CARDS, csv);
                                    tapestry.set(TAPESTRY_TARGET_PLAYER, targetPlayerId);
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose library to look at")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> activePlayerIds(av.game()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) ->
                                EquipmentCardHelpers.isAttachedReadyUnlockedBearer(game, provider, subject)
                                        && readyWithBlood(1).test(game, subject)
                                        && !activePlayerIds(game).isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_burn")
                        .name("Tapestry of Blood: Burn up to 1 of Top 3 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isTapestryChoicePending(game, provider, subject))
                        .mandatory((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v ->
                                id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        && isTapestryChoicePending(game, v, player)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose up to 1 of the top 3 library cards to burn")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> av.provider()
                                        .map(t -> tapestryTopCardIds(av.game(), t))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(tapestry -> {
                            UUID targetPlayerId = tapestry.optionalId(TAPESTRY_TARGET_PLAYER).orElse(null);
                            List<UUID> allowed = tapestryTopCardIds(game, tapestry);
                            tapestry.set(TAPESTRY_TOP_CARDS, (String) null);
                            tapestry.set(TAPESTRY_TARGET_PLAYER, (UUID) null);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(allowed::contains)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.LIBRARY)
                                    .ifPresent(card -> {
                                        PlayerView owner = game.view().player(card.ownerId());
                                        card.set(Attributes.INDEX, owner.ashHeap().size());
                                        card.moveTo(Region.ASH_HEAP);
                                        owner.reconcile();
                                    });
                            if (targetPlayerId != null && game.hasView(targetPlayerId)) {
                                game.view().player(targetPlayerId).reconcile();
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":gehenna_blood")
                        .name("Tapestry of Blood: Gain 1 Blood When a Gehenna Event Is Played")
                        .onCardPlayed()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(t -> t.isInPlay() && !t.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, t))
                                .ifPresent(tapestry -> {
                                    Card playedCard = CryptCardHelpers.resolvePlayedCard(game, context);
                                    if (playedCard == null || !playedCard.isGehenna()
                                            || context.gameActionType().orElse(null) != GameActionType.EVENT) {
                                        return;
                                    }
                                    tapestry.attachedTo()
                                            .filter(bearer -> LibraryCardSupport.isAttachedReadyBearer(
                                                    game, tapestry, bearer)
                                                    && isVampire().test(game, bearer))
                                            .ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1));
                                })));
    }

    /**
     * Builds {@code The Textbook Damnation} ({@code 101962}): unique equipment costing 1 pool;
     * vampire bearer gets superior Daimoinon ({@code [DAI]}) and is infernal; cards requiring
     * Daimoinon ({@code [dai]}) cost this vampire {@code -2} blood; if this vampire is locked during
     * controller's master phase, burn this equipment.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theTextbookDamnation(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Textbook Damnation", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.DAIMOINON, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .attributeEffect(Card.INFERNAL, "true",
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
                        boolean requiresDai = cardRequiresDiscipline(
                                context.card(), context.gameActionDefinition(), Disciplines.DAIMOINON, "dai");
                        return requiresDai ? CostDelta.blood(-2) : CostDelta.ZERO;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":master_phase_begin_burn")
                        .name("The Textbook Damnation: Burn if Bearer Locked During Master Phase")
                        .onPhaseBegin(Phase.MASTER)
                        .effect((game, trigger, context) ->
                                trigger.source(game).ifPresent(book -> checkTextbookDamnationMasterBurn(game, book))))
                .trigger(TriggerDefinitionBuilder.create(id + ":master_state_burn")
                        .name("The Textbook Damnation: Burn When Bearer Becomes Locked During Master Phase")
                        .onStateCheck()
                        .effect((game, trigger, context) ->
                                trigger.source(game).ifPresent(book -> checkTextbookDamnationMasterBurn(game, book))));
    }

    // =========================================================================
    // Private Helper Methods
    // =========================================================================

    private static AttributeEffect sealDisciplineEffect(String discipline, int offset, int maxLevels) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return discipline;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null || !provider.isInPlay()
                        || provider.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(host.game(), provider)
                        || !isVampire().test(host.game(), host)
                        || host.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
                    return current;
                }
                int counters = provider.optionalInteger(Attributes.SEAL_OF_VEDDARTHA_COUNTERS, 0);
                int grants = Math.max(0, Math.min(maxLevels, counters - offset));
                if (grants <= 0) {
                    return current;
                }
                Value<String> result = current;
                for (int i = 0; i < grants; i++) {
                    result = incrementDisciplineValue(result, "Seal of Veddartha");
                }
                return result;
            }
        };
    }

    private static AttributeEffect shacklesDoesNotUnlockEffect() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.DOES_NOT_UNLOCK;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (provider == null || host == null || !provider.isInPlay()
                        || provider.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(host.game(), provider)
                        || !provider.optionalBoolean(Attributes.SHACKLES_OF_ENKIDU_ACTIVATED, false)) {
                    return current;
                }
                int base = 0;
                if (current != null && current.value() != null && !current.value().isBlank()) {
                    try {
                        base = Integer.parseInt(current.value().trim());
                    } catch (NumberFormatException ignored) {
                        base = 0;
                    }
                }
                String next = Integer.toString(base + 1);
                return current != null
                        ? current.alter(next, "Does not unlock normally (Shackles of Enkidu)")
                        : Value.of(next, "Does not unlock normally (Shackles of Enkidu)");
            }
        };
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

    private static void syncShacklesController(Game game, View shackles) {
        shackles.optionalId(SHACKLES_OF_ENKIDU_PLACER)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(placer -> {
                    UUID placerCtrl = placer.controllerId();
                    if (placerCtrl != null && !placerCtrl.equals(shacklesControllerId(shackles))) {
                        shackles.set(Attributes.SHACKLES_OF_ENKIDU_CONTROLLER, placerCtrl);
                        shackles.set(Attributes.CONTROLLER, placerCtrl);
                    }
                });
    }

    private static UUID shacklesControllerId(View shackles) {
        return shackles.optionalId(Attributes.SHACKLES_OF_ENKIDU_CONTROLLER)
                .orElseGet(shackles::controllerId);
    }

    private static List<UUID> shilmuloOwnedStoredCardIds(View tarot, UUID playerId) {
        if (tarot == null || playerId == null) {
            return List.of();
        }
        return tarot.attachedViews().stream()
                .filter(v -> v instanceof CardView cv && playerId.equals(cv.ownerId()))
                .map(View::id)
                .toList();
    }

    private static boolean canStrikeWithSwordOfTroile(CombatView combat, UUID strikerId, View sword) {
        if (combat.isWeaponForbidden(strikerId)
                || isEquipmentLockedUntilNextRound(combat, sword)
                || isGiftOfBellonaDisabled(combat, sword)) {
            return false;
        }
        if (combat.strikePass() == 0) {
            Optional<UUID> committed = combat.committedStrikeSource(strikerId);
            if (committed.isPresent() && !sword.id().equals(committed.get())) {
                return false;
            }
        } else {
            String restrictedKey = combat.isActingMinion(strikerId)
                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON;
            Optional<UUID> restricted = combat.optionalId(restrictedKey);
            if (restricted.isPresent() && !sword.id().equals(restricted.get())) {
                return false;
            }
            if (combat.optionalId(Attributes.VALERIUS_THA_ONLY_STRIKE).filter(strikerId::equals).isPresent()) {
                return false;
            }
        }
        return true;
    }

    private static void clearSwordOfNulnPending(Game game, CombatView combat) {
        for (UUID cid : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (cid != null && game.hasView(cid)) {
                game.getView(cid).set(Attributes.SWORD_NULN_DAMAGE_PENDING, (String) null);
            }
        }
    }

    private static boolean isTalbotChainsawUnlockPending(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, provider)
                || !subject.id().equals(provider.controllerId())
                || game.view().phase() != Phase.UNLOCK
                || !subject.id().equals(game.view().activePlayerId())
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        int round = game.view().optionalInteger(Attributes.ROUND, 1);
        if (provider.optionalInteger(TALBOT_CHAINSAW_UNLOCK_ROUND, -1) == round) {
            return false;
        }
        return provider.attachedTo()
                .filter(bearer -> LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer))
                .isPresent()
                && !controlledReadyMinionIds(game, subject.id()).isEmpty();
    }

    private static boolean isTapestryChoicePending(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isAnyContested()
                || !subject.id().equals(provider.controllerId())
                || game.view().currentGameAction().isPresent()) {
            return false;
        }
        return !tapestryTopCardIds(game, provider).isEmpty();
    }

    private static List<UUID> tapestryTopCardIds(Game game, View tapestry) {
        String raw = tapestry.optionalString(TAPESTRY_TOP_CARDS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID cid = UUID.fromString(trimmed);
                if (game.hasView(cid)
                        && game.getView(cid).optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY) {
                    result.add(cid);
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID token
            }
        }
        return result;
    }

    private static void checkTextbookDamnationMasterBurn(Game game, View book) {
        if (game == null || book == null || !book.isInPlay() || book.isAnyContested()
                || CombatModifier.isPermanentSuppressed(game, book)
                || game.view().phase() != Phase.MASTER
                || !book.controllerId().equals(game.view().activePlayerId())) {
            return;
        }
        book.attachedTo()
                .filter(bearer -> bearer.isInPlay()
                        && isVampire().test(game, bearer)
                        && bearer.optionalBoolean(Attributes.LOCKED, false))
                .ifPresent(bearer -> {
                    StandardGameActions.burnPermanentToAshHeap(game, book);
                    game.reconcile();
                });
    }

    private static List<UUID> predatorUncontrolledWithBloodIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null || !game.hasView(controllerId)) {
            return List.of();
        }
        PlayerView predator = game.view().player(controllerId).predator();
        if (predator == null || predator.isOusted() || predator.id().equals(controllerId)) {
            return List.of();
        }
        return predator.uncontrolled().stream()
                .filter(c -> c.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherPlayerReadyMinionIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && !controllerId.equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledReadyMinionIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && controllerId.equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static List<UUID> opposingWeaponIds(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return List.of();
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        if (oppId == null || !game.hasView(oppId)) {
            return List.of();
        }
        return game.getView(oppId).attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .map(View::id)
                .toList();
    }

    private static List<UUID> activePlayerIds(Game game) {
        if (game == null || game.view().players() == null) {
            return List.of();
        }
        return game.view().players().stream()
                .filter(p -> !p.isOusted())
                .map(View::id)
                .toList();
    }

    private static void ensureCombatTrackerAttached(
            Game game,
            CombatView combat,
            String defId,
            UUID subjectId,
            UUID sourceCardId,
            String cardId) {
        boolean alreadyAttached = combat.attachedEffects().stream()
                .anyMatch(e -> defId.equals(e.definitionId())
                        && Optional.of(subjectId).equals(e.subjectId())
                        && Optional.of(sourceCardId).equals(e.sourceCardId()));
        if (!alreadyAttached) {
            CombatEffectView.builder(game)
                    .combatId(combat.id())
                    .definitionId(defId)
                    .duration(CombatEffectDuration.COMBAT)
                    .usesRemaining(-1)
                    .index(combat.nextEffectSequence())
                    .subjectId(subjectId)
                    .sourceCardId(sourceCardId)
                    .cardId(cardId)
                    .build();
            combat.reconcile();
        }
    }

    private static Optional<View> resolveSourceCard(Game game, CombatEffectView eff) {
        return eff.sourceCardId()
                .filter(game::hasView)
                .map(game::getView);
    }

    private static boolean isEquipmentStillAttachedToActor(Game game, ActionView action, String cardId) {
        View actor = action.actingMinion();
        if (actor == null) {
            return false;
        }
        View source = action.sourceCard().orElse(null);
        if (source != null) {
            return LibraryCardSupport.isAttachedReadyBearer(game, source, actor);
        }
        return actor.attachedViews().stream()
                .anyMatch(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && LibraryCardSupport.isAttachedReadyBearer(game, v, actor));
    }

    private static boolean isAttachedTo(View card, View host) {
        return card != null && host != null && card.attachedToId().map(host.id()::equals).orElse(false);
    }

    private static boolean cannotHoldNonLocationEquipment(View minion) {
        return minion == null
                || minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || minion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                || CARD_NON_EQUIP_ALLY.equals(minion.optionalString(Attributes.CARD_ID).orElse(null));
    }

    private static boolean isEquipmentLockedUntilNextRound(CombatView combat, View equip) {
        if (combat == null || equip == null) {
            return false;
        }
        String stamp = combat.id() + ":" + combat.round();
        return stamp.equals(equip.optionalString(Attributes.STOLEN_EQUIPMENT_ROUND).orElse(null));
    }

    private static boolean isGiftOfBellonaDisabled(CombatView combat, View weapon) {
        return combat != null && weapon != null && combat.round() == 1
                && Optional.of(weapon.id()).equals(combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON));
    }

    private static boolean isEquipmentForbiddenInActiveCombat(Game game, UUID minionId) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(minionId) && c.isEquipmentForbidden(minionId))
                .isPresent();
    }

    private static boolean cardRequiresDiscipline(
            Card card, GameActionDefinition gaDef, String fullDisc, String code) {
        if (card != null && card.get(fullDisc) != null) {
            return true;
        }
        return gaDef != null && gaDef.requiredDisciplines().stream()
                .anyMatch(d -> code.equalsIgnoreCase(d) || fullDisc.equalsIgnoreCase(d));
    }
}
